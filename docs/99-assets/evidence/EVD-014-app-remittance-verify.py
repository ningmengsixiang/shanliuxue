#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""EVD-014：闪留学 App 汇款（第十一切片 S11，4 个 op）全链路验证脚本。

覆盖：REMIT-001 汇款指引/收款账户（已实名学生门槛 40311/40312、无启用默认账户 40401）、
REMIT-002 提交汇款凭证（Idempotency-Key 幂等、金额/币种/时间/凭证文件校验、≥5 万双人复核标记）、
REMIT-003 我的汇款记录（range 过滤、游标分页、仅本人）、REMIT-004 记录详情（状态映射/驳回原因/凭证签名 URL）。
运行：PYTHONPATH=/tmp/pylib python3 verify_s11.py http://127.0.0.1:8086
"""
import base64
import json
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

import pymysql

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:8086"
TENANT = "000000"
AGREEMENTS = ["9000000000000000001", "9000000000000000002"]
ACCOUNT_ID = 9000000000000002701
BACKEND_DIR = "/Users/wanzhanpinjingli/Desktop/shanliuxue_v2.0/shanliuxue-admin/backend"
STORAGE_DIR = BACKEND_DIR + "/data/shlx-files"
PNG = base64.b64decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/p9sAAAAASUVORK5CYII=")

FAILS = []
STEP = [0]
TEST_USERS = []
FILE_IDS = []

conn = pymysql.connect(host="127.0.0.1", port=3306, user="ruoyi", password="RuoYi@2026",
                       database="shanliuxue_admin", autocommit=True, charset="utf8mb4")


def dbq(sql, args=None):
    with conn.cursor(pymysql.cursors.DictCursor) as cur:
        cur.execute(sql, args or ())
        return cur.fetchall()


def dbex(sql, args=None):
    with conn.cursor() as cur:
        cur.execute(sql, args or ())
        return cur.rowcount


def redis_cli(*args):
    return subprocess.run(["redis-cli", "-a", "ruoyi123", "-n", "2", "--no-auth-warning", *args],
                          capture_output=True, text=True).stdout.strip()


def http_raw(method, path, data=None, headers=None):
    url = path if path.startswith("http") else BASE + urllib.parse.quote(path, safe="/?&=%:")
    req = urllib.request.Request(url, data=data, method=method)
    for k, v in (headers or {}).items():
        req.add_header(k, v)
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            return resp.status, resp.read()
    except urllib.error.HTTPError as e:
        return e.code, e.read()


def call(method, path, body=None, token=None, headers=None, raw_body=None):
    data = raw_body if raw_body is not None else (
        None if body is None else json.dumps(body, ensure_ascii=False).encode("utf-8"))
    hd = {"Content-Type": "application/json"}
    if token:
        hd["Authorization"] = "Bearer " + token
    hd.update(headers or {})
    st, raw = http_raw(method, path, data=data, headers=hd)
    try:
        return json.loads(raw.decode("utf-8"))
    except Exception:
        return {"httpStatus": st, "raw": raw[:400].decode("utf-8", "replace")}


def check(name, cond, detail=""):
    STEP[0] += 1
    tag = "PASS" if cond else "FAIL"
    print(f"[{STEP[0]:02d}] {tag} {name}" + (f" | {detail}" if detail else ""))
    if not cond:
        FAILS.append(name)


def brief(v, n=260):
    s = json.dumps(v, ensure_ascii=False, default=str)
    return s if len(s) <= n else s[:n] + "…"


def send_code(phone, scene):
    r = call("POST", "/app/auth/sms-codes", {"phone": phone, "scene": scene})
    if r.get("code") == 42901:
        redis_cli("DEL", "shlx:app:sms:limit:" + phone)
        r = call("POST", "/app/auth/sms-codes", {"phone": phone, "scene": scene})
    return r


def sms_login(phone):
    send_code(phone, "LOGIN")
    return call("POST", "/app/auth/sms-login", {"phone": phone, "code": "123456", "agreementVersionIds": AGREEMENTS})


def new_user(phone, approved=True):
    r = sms_login(phone)
    assert r.get("code") == 200, brief(r)
    tk = r["data"]["tokens"]["accessToken"]
    uid = int(r["data"]["user"]["userId"])
    TEST_USERS.append(uid)
    if approved:
        dbex("update slx_app_user set identity='undergraduate', cert_status='APPROVED' where id=%s", (uid,))
    return uid, tk


def counts():
    return {
        "user": dbq("select count(*) c from slx_app_user")[0]["c"],
        "remit": dbq("select count(*) c from slx_remittance_record")[0]["c"],
        "account": dbq("select count(*) c from slx_remittance_account")[0]["c"],
        "file": dbq("select count(*) c from slx_file")[0]["c"],
    }


def cleanup():
    for uid in TEST_USERS:
        for table in ["slx_app_consent", "slx_app_checkin", "slx_points_ledger", "slx_user_task_progress",
                      "slx_app_device_token", "slx_user_status_log", "slx_app_interaction", "slx_app_school_choice",
                      "slx_rate_test_record", "slx_other_test_record"]:
            try:
                dbex(f"delete from {table} where user_id = %s", (uid,))
                dbex(f"delete from {table} where user_id = %s", (uid,))
            except Exception:
                pass
        rows = dbq("select id, oss_key from slx_file where create_by = %s", (uid,))
        for row in rows:
            try:
                import os
                p = os.path.join(STORAGE_DIR, row["oss_key"] or "")
                if row["oss_key"] and os.path.exists(p):
                    os.remove(p)
            except Exception:
                pass
        dbex("delete from slx_file where create_by = %s", (uid,))
        dbex("delete from slx_remittance_review_log where record_id in (select id from slx_remittance_record where user_id = %s)", (uid,))
        dbex("delete from slx_remittance_record where user_id = %s", (uid,))
        dbex("delete from slx_app_user where id = %s", (uid,))
    keys = subprocess.run(["redis-cli", "-a", "ruoyi123", "-n", "2", "--no-auth-warning", "--scan",
                           "--pattern", "shlx:app:remit:idem:*"], capture_output=True, text=True).stdout.split()
    for k in keys:
        redis_cli("DEL", k)
    dbex("update slx_remittance_account set status='active', is_default=1, payee_name='闪留学教育咨询有限公司', "
         "bank_name='中国工商银行杭州分行', bank_account_mask='6222 **** **** 5678', currency='CNY', "
         "remark_required='请备注“学生姓名+汇款编号”' where id=%s", (ACCOUNT_ID,))


def main():
    print(f"== EVD-014 App 汇款 S11（4 个 op）自验 BASE={BASE} ==")
    base = counts()
    print("清理前基线:", base)
    acc_before = dbq("select * from slx_remittance_account where id=%s", (ACCOUNT_ID,))[0]

    ts = str(int(time.time()))[-8:]
    phone1 = "134" + ts
    r = sms_login(phone1)
    assert r.get("code") == 200, brief(r)
    tk1 = r["data"]["tokens"]["accessToken"]
    uid1 = int(r["data"]["user"]["userId"])
    TEST_USERS.append(uid1)
    time.sleep(1.05)
    uid2, tk2 = new_user("133" + ts, approved=True)
    print(f"测试用户1 uid={uid1}；测试用户2 uid={uid2}")

    # ================================================================ REMIT-001 门槛
    print("\n---- 1. REMIT-001 汇款指引与实名/身份门槛 ----")
    r = call("GET", "/app/remittance/overview")
    check("REMIT-001 未登录返回 401", r.get("code") == 401, brief(r, 100))
    r = call("GET", "/app/remittance/overview", token=tk1)
    check("REMIT-001 未选择学生身份返回 40311", r.get("code") == 40311, brief(r, 100))
    r = call("PUT", "/app/me/identity", {"identity": "undergraduate", "confirm": True}, token=tk1)
    assert r.get("code") == 200, brief(r)
    r = call("GET", "/app/remittance/overview", token=tk1)
    check("REMIT-001 已选学生身份但未实名返回 40312", r.get("code") == 40312, brief(r, 100))
    r = call("GET", "/app/remittance/overview", token=tk2)
    check("REMIT-001 已实名学生可访问（进入下一步校验）", r.get("code") == 200, brief(r, 120))

    dbex("update slx_app_user set cert_status='APPROVED' where id=%s", (uid1,))
    r = call("GET", "/app/remittance/overview", token=tk1)
    d = r.get("data") or {}
    acct = d.get("account") or {}
    check("REMIT-001 已实名学生返回 overview：enabled=true、account.accountName/bankName/accountNoMasked/note 齐全、不泄露完整账号",
          r.get("code") == 200 and d.get("enabled") is True
          and acct.get("accountName") == "闪留学教育咨询有限公司" and acct.get("bankName") == "中国工商银行杭州分行"
          and acct.get("accountNoMasked") == "6222 **** **** 5678" and acct.get("note") == "请备注“学生姓名+汇款编号”"
          and acct.get("currency") == "CNY" and "accountNo" not in acct and "bankAccount" not in acct,
          brief(d, 360))
    check("REMIT-001 commonPayers=[]、instructions 含线下汇款与满 5 万双人复核提示、不代扣款",
          d.get("commonPayers") == [] and isinstance(d.get("instructions"), str)
          and "线下汇款" in d["instructions"] and "5 万" in d["instructions"] and "不代扣款" in d["instructions"],
          brief(d.get("instructions"), 220))

    # 未配置启用默认收款账户 → 40401
    dbex("update slx_remittance_account set status='inactive' where id=%s", (ACCOUNT_ID,))
    r = call("GET", "/app/remittance/overview", token=tk1)
    check("REMIT-001 无启用账户（status=inactive）返回 40401 且不返回 account",
          r.get("code") == 40401 and r.get("data") is None, brief(r, 120))
    dbex("update slx_remittance_account set status='active', is_default=0 where id=%s", (ACCOUNT_ID,))
    r = call("GET", "/app/remittance/overview", token=tk1)
    check("REMIT-001 启用但非默认（is_default=0）仍返回 40401", r.get("code") == 40401, brief(r, 120))
    dbex("update slx_remittance_account set is_default=1 where id=%s", (ACCOUNT_ID,))
    r = call("GET", "/app/remittance/overview", token=tk1)
    check("REMIT-001 恢复默认启用账户后可访问", r.get("code") == 200 and (r.get("data") or {}).get("enabled") is True)

    # ================================================================ 上传汇款凭证
    print("\n---- 2. 上传汇款凭证（FILE-001/002 + 签名直传）----")
    r = call("POST", "/app/files/upload-url", {"purpose": "REMITTANCE_PROOF", "contentType": "image/png",
                                               "fileSize": len(PNG), "fileName": "EVD014-proof.png"}, token=tk1)
    d = r.get("data") or {}
    proof_fid = d.get("fileId")
    FILE_IDS.append(proof_fid)
    upload_url = d.get("uploadUrl") or ""
    q = {k: v[0] for k, v in urllib.parse.parse_qs(urllib.parse.urlparse(upload_url).query).items()}
    check("FILE-001 申请 REMITTANCE_PROOF 上传凭证成功（返回 uploadUrl + expires + sig）",
          r.get("code") == 200 and str(proof_fid).isdigit() and "expires" in q and "sig" in q, brief(d, 200))
    r = call("PUT", f"/app/files/{proof_fid}/content?expires={q.get('expires')}&sig={q.get('sig')}",
             raw_body=PNG, headers={"Content-Type": "image/png"})
    check("签名直传凭证成功", r.get("code") == 200 and (r.get("data") or {}).get("size") == len(PNG), brief(r, 160))
    r = call("POST", f"/app/files/{proof_fid}/complete", {}, token=tk1)
    check("FILE-002 确认上传凭证 READY", r.get("code") == 200 and (r.get("data") or {}).get("status") == "READY")
    row = dbq("select biz_type, is_private, sha256 from slx_file where id=%s", (int(proof_fid),))[0]
    check("凭证 slx_file：biz_type=REMITTANCE_PROOF、is_private=1、sha256 已写",
          row["biz_type"] == "REMITTANCE_PROOF" and row["is_private"] == 1 and row["sha256"] is not None)

    # ================================================================ REMIT-002 提交凭证
    print("\n---- 3. REMIT-002 提交汇款凭证 ----")
    valid_body = {"amount": "1000.50", "currency": "CNY", "remittedAt": "2026-12-28T10:30:00+08:00",
                  "proofFileId": str(proof_fid), "remark": "EVD-014 首笔汇款"}
    r = call("POST", "/app/remittance/records", valid_body)
    check("REMIT-002 未登录返回 401", r.get("code") == 401, brief(r, 100))
    r = call("POST", "/app/remittance/records", valid_body, token=tk1)
    check("REMIT-002 缺少 Idempotency-Key 返回 400", r.get("code") == 400, brief(r, 100))
    key1 = "evd014-key1-" + str(uid1)
    hd = lambda k: {"Idempotency-Key": k}
    r = call("POST", "/app/remittance/records", {**valid_body, "amount": None}, token=tk1, headers=hd(key1))
    check("REMIT-002 缺少金额返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/remittance/records", {**valid_body, "amount": "abc"}, token=tk1, headers=hd(key1))
    check("REMIT-002 金额非法返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/remittance/records", {**valid_body, "amount": "0"}, token=tk1, headers=hd(key1))
    check("REMIT-002 金额为 0 返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/remittance/records", {**valid_body, "amount": "1.234"}, token=tk1, headers=hd(key1))
    check("REMIT-002 金额超过两位小数返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/remittance/records", {**valid_body, "currency": "USD"}, token=tk1, headers=hd(key1))
    check("REMIT-002 非 CNY 币种返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/remittance/records", {**valid_body, "remittedAt": "not-a-date"}, token=tk1, headers=hd(key1))
    check("REMIT-002 汇款时间格式非法返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/remittance/records", {**valid_body, "remittedAt": "2099-01-01T00:00:00+08:00"}, token=tk1, headers=hd(key1))
    check("REMIT-002 汇款时间晚于当前返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/remittance/records", {**valid_body, "proofFileId": "999999"}, token=tk1, headers=hd(key1))
    check("REMIT-002 凭证文件不存在返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/remittance/records", valid_body, token=tk2, headers=hd("evd014-x-" + str(uid2)))
    check("REMIT-002 使用他人凭证文件返回 400", r.get("code") == 400, brief(r, 100))

    r = call("POST", "/app/remittance/records", valid_body, token=tk1, headers=hd(key1))
    d = r.get("data") or {}
    rec1 = d.get("recordId")
    money = d.get("amount") or {}
    check("REMIT-002 提交成功：recordId/Money{amount=1000.50,currency=CNY}/remittedAt/submittedAt/status=PENDING/rejectReason=null",
          r.get("code") == 200 and bool(rec1) and money == {"amount": "1000.50", "currency": "CNY"}
          and d.get("remittedAt", "").startswith("2026-12-28T10:30")
          and d.get("submittedAt") and d.get("status") == "PENDING" and d.get("rejectReason") is None,
          brief(d, 300))
    check("REMIT-002 返回 proofFileUrl 为短时签名 URL（含 expires/sig）",
          "/app/files/" in (d.get("proofFileUrl") or "") and "expires=" in d["proofFileUrl"] and "sig=" in d["proofFileUrl"],
          brief(d.get("proofFileUrl"), 180))
    row = dbq("select * from slx_remittance_record where id=%s", (int(rec1),))[0]
    check("REMIT-002 落库：status=pending、amount=1000.50、currency=CNY、proof_file_id、recheck_required=0、review_round=0、sla_due_at 非空、user_id",
          row["status"] == "pending" and str(row["amount"]) == "1000.50" and row["currency"] == "CNY"
          and row["proof_file_id"] == int(proof_fid) and row["recheck_required"] == 0
          and row["review_round"] == 0 and row["sla_due_at"] is not None and row["user_id"] == uid1,
          brief(str(row)[:300], 320))
    r = call("POST", "/app/remittance/records", valid_body, token=tk1, headers=hd(key1))
    d2 = r.get("data") or {}
    n_row = dbq("select count(*) c from slx_remittance_record where user_id=%s", (uid1,))[0]["c"]
    check("REMIT-002 同一 Idempotency-Key 重试幂等：返回相同 recordId、DB 仅 1 条",
          r.get("code") == 200 and d2.get("recordId") == rec1 and n_row == 1, brief(d2, 120))

    key2 = "evd014-key2-" + str(uid1)
    r = call("POST", "/app/remittance/records", {**valid_body, "amount": "50000", "remittedAt": "2026-12-28T11:00:00+08:00",
                                                 "remark": None}, token=tk1, headers=hd(key2))
    d = r.get("data") or {}
    rec2 = d.get("recordId")
    row2 = dbq("select recheck_required, amount from slx_remittance_record where id=%s", (int(rec2),))[0] if rec2 else {}
    check("REMIT-002 金额 50000 → Money 50000.00、recheck_required=1（≥5 万双人复核）",
          r.get("code") == 200 and (d.get("amount") or {}).get("amount") == "50000.00" and row2.get("recheck_required") == 1,
          brief(d, 180))
    key3 = "evd014-key3-" + str(uid1)
    r = call("POST", "/app/remittance/records", {**valid_body, "amount": "49999.99", "remittedAt": "2026-12-27T09:00:00+08:00"},
             token=tk1, headers=hd(key3))
    d = r.get("data") or {}
    rec3 = d.get("recordId")
    row3 = dbq("select recheck_required from slx_remittance_record where id=%s", (int(rec3),))[0] if rec3 else {}
    check("REMIT-002 金额 49999.99 → recheck_required=0（未达阈值）",
          r.get("code") == 200 and row3.get("recheck_required") == 0, brief(d, 180))

    # ================================================================ REMIT-003 我的记录
    print("\n---- 4. REMIT-003 我的汇款记录 ----")
    r = call("GET", "/app/remittance/records")
    check("REMIT-003 未登录返回 401", r.get("code") == 401, brief(r, 100))
    dbex("update slx_app_user set identity='educator' where id=%s", (uid2,))
    r = call("GET", "/app/remittance/records", token=tk2)
    check("REMIT-003 老师身份返回 40311", r.get("code") == 40311, brief(r, 100))
    dbex("update slx_app_user set identity='undergraduate' where id=%s", (uid2,))
    r = call("GET", "/app/remittance/records", token=tk2)
    check("REMIT-003 用户2 无记录返回 items=[]、hasMore=false、nextCursor=null",
          r.get("code") == 200 and (r.get("data") or {}).get("items") == [] and (r.get("data") or {}).get("hasMore") is False
          and (r.get("data") or {}).get("nextCursor") is None, brief(r.get("data"), 120))
    r = call("GET", "/app/remittance/records", token=tk1)
    d = r.get("data") or {}
    items = d.get("items") or []
    check("REMIT-003 用户1 全部记录 3 条，按提交时间倒序（rec3→rec2→rec1），hasMore=false",
          r.get("code") == 200 and [i.get("recordId") for i in items] == [rec3, rec2, rec1] and d.get("hasMore") is False)
    r = call("GET", "/app/remittance/records?limit=2", token=tk1)
    d = r.get("data") or {}
    check("REMIT-003 limit=2 分页：首两条 [rec3,rec2]、hasMore=true、nextCursor=2",
          r.get("code") == 200 and [i.get("recordId") for i in (d.get("items") or [])] == [rec3, rec2]
          and d.get("hasMore") is True and d.get("nextCursor") == "2", brief(d, 220))
    r = call("GET", "/app/remittance/records?cursor=2&limit=2", token=tk1)
    d = r.get("data") or {}
    check("REMIT-003 第二页 cursor=2：返回 [rec1]、hasMore=false、nextCursor=null",
          r.get("code") == 200 and [i.get("recordId") for i in (d.get("items") or [])] == [rec1]
          and d.get("hasMore") is False and d.get("nextCursor") is None, brief(d, 160))
    r = call("GET", "/app/remittance/records?range=7d", token=tk1)
    check("REMIT-003 range=7d 返回 3 条", r.get("code") == 200 and len((r.get("data") or {}).get("items") or []) == 3)
    r = call("GET", "/app/remittance/records?range=all", token=tk1)
    check("REMIT-003 range=all 返回 3 条", r.get("code") == 200 and len((r.get("data") or {}).get("items") or []) == 3)
    r = call("GET", "/app/remittance/records?range=bad", token=tk1)
    check("REMIT-003 非法 range 返回 400", r.get("code") == 400 and "range" in (r.get("msg") or ""), brief(r, 100))
    r = call("GET", "/app/remittance/records?cursor=abc", token=tk1)
    check("REMIT-003 非法 cursor 返回 400", r.get("code") == 400, brief(r, 100))

    # ================================================================ REMIT-004 详情与状态
    print("\n---- 5. REMIT-004 汇款记录详情与状态 ----")
    r = call("GET", f"/app/remittance/records/{rec1}")
    check("REMIT-004 未登录返回 401", r.get("code") == 401, brief(r, 100))
    r = call("GET", f"/app/remittance/records/{rec1}", token=tk2)
    check("REMIT-004 查看他人记录返回 404", r.get("code") == 404, brief(r, 100))
    r = call("GET", "/app/remittance/records/999999", token=tk1)
    check("REMIT-004 记录不存在返回 404", r.get("code") == 404, brief(r, 100))
    r = call("GET", "/app/remittance/records/abc", token=tk1)
    check("REMIT-004 记录 id 非法返回 404", r.get("code") == 404, brief(r, 100))
    r = call("GET", f"/app/remittance/records/{rec1}", token=tk1)
    d = r.get("data") or {}
    check("REMIT-004 本人详情返回完整 RemittanceRecord：recordId/amount/remittedAt/submittedAt/status=PENDING/rejectReason/proofFileUrl",
          r.get("code") == 200 and d.get("recordId") == rec1 and (d.get("amount") or {}).get("amount") == "1000.50"
          and d.get("status") == "PENDING" and d.get("rejectReason") is None and d.get("proofFileUrl"), brief(d, 260))
    dbex("update slx_remittance_record set status='rejected', reject_reason='凭证模糊无法辨认' where id=%s", (int(rec1),))
    r = call("GET", f"/app/remittance/records/{rec1}", token=tk1)
    d = r.get("data") or {}
    check("REMIT-004 DB rejected → status=REJECTED 且 rejectReason=凭证模糊无法辨认",
          r.get("code") == 200 and d.get("status") == "REJECTED" and d.get("rejectReason") == "凭证模糊无法辨认", brief(d, 200))
    dbex("update slx_remittance_record set status='confirmed', reject_reason=null where id=%s", (int(rec1),))
    r = call("GET", f"/app/remittance/records/{rec1}", token=tk1)
    d = r.get("data") or {}
    check("REMIT-004 DB confirmed → status=SUCCESS、rejectReason=null",
          r.get("code") == 200 and d.get("status") == "SUCCESS" and d.get("rejectReason") is None, brief(d, 200))
    dbex("update slx_remittance_record set status='pending_recheck' where id=%s", (int(rec2),))
    r = call("GET", f"/app/remittance/records/{rec2}", token=tk1)
    check("REMIT-004 DB pending_recheck → App status=PENDING", r.get("code") == 200 and (r.get("data") or {}).get("status") == "PENDING")

    # ================================================================ overview commonPayers
    print("\n---- 6. overview commonPayers 回显 ----")
    r = call("GET", "/app/remittance/overview", token=tk1)
    d = r.get("data") or {}
    payers = d.get("commonPayers") or []
    check("REMIT-001 已有汇款记录后 commonPayers 返回最近 3 条（amount/currency/lastRemittedAt）",
          r.get("code") == 200 and len(payers) == 3 and all("amount" in p and p.get("currency") == "CNY" and "lastRemittedAt" in p for p in payers),
          brief(payers, 260))

    # ================================================================ 清理
    print("\n---- 清理测试数据并复核基线 ----")
    cleanup()
    after = counts()
    acc_after = dbq("select payee_name, bank_name, bank_account_mask, currency, remark_required, status, is_default from slx_remittance_account where id=%s", (ACCOUNT_ID,))[0]
    acc_ok = all(acc_after[k] == acc_before[k] for k in ["payee_name", "bank_name", "bank_account_mask", "currency", "remark_required", "status", "is_default"])
    print("清理后基线:", after, "收款账户已恢复:", acc_ok)
    check("清理后 DB 基线恢复（user/remit/account/file 计数一致）且默认收款账户字段恢复",
          after == base and acc_ok, brief({"before": base, "after": after, "accountRestored": acc_ok}, 360))
    print(f"\n== 结果：{STEP[0] - len(FAILS)}/{STEP[0]} 通过，失败 {len(FAILS)} 项 ==")
    if FAILS:
        for f in FAILS:
            print("  FAIL:", f)
        sys.exit(1)


if __name__ == "__main__":
    try:
        main()
    except Exception:
        try:
            cleanup()
        finally:
            raise
    finally:
        conn.close()