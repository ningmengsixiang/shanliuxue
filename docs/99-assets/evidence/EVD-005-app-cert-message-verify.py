#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""EVD-005：闪留学 App 实名认证—管理端审核—预约—站内信 全链路 HTTP 端到端验证脚本（S6–S10）。

运行：python3 verify_app_loop_s2.py http://127.0.0.1:8086
覆盖：
  1) 新号登录 → 身份选择/切换（ME-003）→ 资料编辑（ME-002）→ 设置（ME-004/005）→ 我的聚合（ME-001）
  2) 学生实名认证：状态（CERT-001）→ OCR 未接入提示（CERT-003）→ 提交（CERT-002，含幂等重放）→ 驳回 → 重提
  3) 管理端：加密登录 admin → 学生实名列表/详情/审核驳回/审核通过（API-STUDENT-CERT-LIST/GET/REVIEW）→ 重复审核 40901
  4) 审核通过后预约名师（APPT-002）→ 老师端消息/接受/完成，学生取消，老师拒绝
  5) 消息中心：列表/未读汇总/单条已读/全部已读/越权读取 404（MSG-001..004），预约状态变化写站内信
输出：逐步断言结果；任意失败退出码 1。
"""
import base64
import json
import random
import string
import subprocess
import sys
import urllib.error
import urllib.parse
import urllib.request
from datetime import datetime, timedelta, timezone

from cryptography.hazmat.primitives import padding as sympadding
from cryptography.hazmat.primitives import serialization
from cryptography.hazmat.primitives.asymmetric import padding as asympadding
from cryptography.hazmat.primitives.ciphers import Cipher, algorithms, modes

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:8086"
CN = timezone(timedelta(hours=8))
FAILS = []
STEP = [0]
ADMIN = {"token": None}
REQ_PUB = ("MFwwDQYJKoZIhvcNAQEBBQADSwAwSAJBAKoR8mX0rGKLqzcWmOzbfj64K8ZIgOdHnzkXSOVOZbFu/TJhZ7rFAN"
           "+eaGkl3C4buccQd/EjEsj9ir7ijT7h96MCAwEAAQ==")
CLIENT_ID = "e5cd7e4891bf95d1d19206ce24a7b32e"
ID_MASK = "110" + "*" * 11 + "751X"


def call(method, path, body=None, token=None, headers=None, raw_body=None):
    url = BASE + path
    if raw_body is not None:
        data = raw_body
    else:
        data = None if body is None else json.dumps(body, ensure_ascii=False).encode("utf-8")
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header("Content-Type", "application/json")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    for k, v in (headers or {}).items():
        req.add_header(k, v)
    try:
        with urllib.request.urlopen(req, timeout=20) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        raw = e.read().decode("utf-8", "replace")
        try:
            return json.loads(raw)
        except Exception:
            return {"httpStatus": e.code, "raw": raw}


def check(name, cond, detail=""):
    STEP[0] += 1
    tag = "PASS" if cond else "FAIL"
    print(f"[{STEP[0]:02d}] {tag} {name}" + (f" | {detail}" if detail else ""))
    if not cond:
        FAILS.append(name)


def brief(v, n=240):
    s = json.dumps(v, ensure_ascii=False)
    return s if len(s) <= n else s[:n] + "…"


def login(phone):
    r = call("POST", "/app/auth/sms-codes", {"phone": phone, "scene": "LOGIN"})
    assert r.get("code") in (200, 42901), r
    r = call("POST", "/app/auth/sms-login", {"phone": phone, "code": "123456",
                                              "agreementVersionIds": ["9000000000000000001", "9000000000000000002"]})
    assert r.get("code") == 200, r
    return r["data"]


# ---------------------------------------------------------------- 管理端加密登录

def _aes_encrypt(plain, key):
    padder = sympadding.PKCS7(128).padder()
    data = padder.update(plain.encode("utf-8")) + padder.finalize()
    c = Cipher(algorithms.AES(key.encode("utf-8")), modes.ECB()).encryptor()
    return base64.b64encode(c.update(data) + c.finalize()).decode()


def _rsa_encrypt(text):
    pub = serialization.load_der_public_key(base64.b64decode(REQ_PUB))
    return base64.b64encode(pub.encrypt(text.encode("utf-8"), asympadding.PKCS1v15())).decode()


def _redis_get(key):
    out = subprocess.run(["redis-cli", "-a", "ruoyi123", "-n", "2", "--no-auth-warning", "GET", key],
                         capture_output=True, text=True).stdout.strip()
    if out.startswith('"') and out.endswith('"'):
        out = out[1:-1]
    return out or None


def admin_login():
    r = call("GET", "/auth/code")
    d = r.get("data") or {}
    captcha = "0000"
    if d.get("captchaEnabled"):
        val = _redis_get("global:captcha_codes:" + str(d.get("uuid")))
        assert val, "captcha not found in redis"
        captcha = val
    aes_key = "".join(random.choice(string.ascii_letters + string.digits) for _ in range(32))
    payload = {"tenantId": "000000", "username": "admin", "password": "admin123", "code": captcha,
               "uuid": d.get("uuid"), "clientId": CLIENT_ID, "grantType": "password"}
    enc_key = _rsa_encrypt(base64.b64encode(aes_key.encode()).decode())
    body = _aes_encrypt(json.dumps(payload, ensure_ascii=False), aes_key)
    return call("POST", "/auth/login", raw_body=body.encode(),
                headers={"encrypt-key": enc_key, "clientid": CLIENT_ID})


def admin_call(method, path, body=None):
    return call(method, path, body=body, token=ADMIN["token"], headers={"clientid": CLIENT_ID})


def main():
    print(f"== EVD-005 App 实名认证→管理端审核→预约→站内信 全链路验证 @ {datetime.now(CN).isoformat()} base={BASE} ==")

    # ---------------------------------------------------------------- 1. 新号登录 + 我的/身份
    print("\n--- S6 新号登录 → 身份选择 → 资料/设置/我的聚合 ---")
    phone = "1380000" + "".join(str(random.randint(0, 9)) for _ in range(4))
    print("新用户手机号(随机):", phone)
    nu = login(phone)
    tk = nu["tokens"]["accessToken"]
    uid = nu["user"]["userId"]
    check("新号登录成功 isNewUser=true，identity=null，cert=NONE",
          nu["isNewUser"] is True and nu["user"]["identity"] is None and nu["user"]["studentCertStatus"] == "NONE", brief(nu["user"], 180))

    r = call("GET", "/app/me/summary", token=tk)
    d = r["data"]
    check("GET /app/me/summary：未选身份/未实名/未读 0/积分 0",
          r.get("code") == 200 and d["user"]["userId"] == uid and d["user"]["identity"] is None
          and d["studentCertStatus"] == "NONE" and d["unreadCount"] == 0 and d["points"]["balance"] == 0
          and d["points"]["available"] == 0 and d["points"]["todayCheckedIn"] is False, brief(d, 260))
    check("summary.features 返回 6 个功能开关", set((d.get("features") or {}).keys()) == {"rate_test", "teacher_booking", "ai_qa", "community", "other_test", "credit_conversion"}, brief(d.get("features")))

    r = call("PUT", "/app/me/identity", {"identity": "UNDERGRADUATE", "confirm": False}, token=tk)
    check("PUT /app/me/identity confirm=false 被拒（400）", r.get("code") == 400 and "确认" in str(r.get("msg")), brief(r, 120))
    r = call("PUT", "/app/me/identity", {"identity": "ALIEN", "confirm": True}, token=tk)
    check("PUT /app/me/identity 非法枚举被拒（400）", r.get("code") == 400, brief(r, 120))
    r = call("PUT", "/app/me/identity", {"identity": "UNDERGRADUATE", "confirm": True}, token=tk)
    check("首次选择身份 UNDERGRADUATE 成功", r.get("code") == 200 and r["data"]["identity"] == "UNDERGRADUATE", brief(r.get("data"), 160))
    r = call("PUT", "/app/me/identity", {"identity": "EDUCATOR", "confirm": True}, token=tk)
    check("切换身份 EDUCATOR 成功（切换不清数据）", r.get("code") == 200 and r["data"]["identity"] == "EDUCATOR" and r["data"]["studentCertStatus"] == "NONE", brief(r.get("data"), 160))
    r = call("PUT", "/app/me/identity", {"identity": "UNDERGRADUATE", "confirm": True}, token=tk)
    check("切回 UNDERGRADUATE 成功", r.get("code") == 200 and r["data"]["identity"] == "UNDERGRADUATE", brief(r.get("data"), 120))

    r = call("PATCH", "/app/me", {"nickname": "猛爷测试号", "bio": "目标：澳洲硕士", "email": "mengye@example.com"}, token=tk)
    u = r.get("data") or {}
    check("PATCH /app/me 改昵称/签名/邮箱成功且邮箱掩码 m***@example.com",
          r.get("code") == 200 and u.get("nickname") == "猛爷测试号" and u.get("bio") == "目标：澳洲硕士"
          and u.get("emailMasked") == "m***@example.com", brief(u, 220))
    r = call("PATCH", "/app/me", {"nickname": ""}, token=tk)
    check("PATCH /app/me 空昵称被拒（400）", r.get("code") == 400, brief(r, 100))
    r = call("PATCH", "/app/me", {"nickname": "x" * 33}, token=tk)
    check("PATCH /app/me 昵称>32 被拒（400）", r.get("code") == 400, brief(r, 100))
    r = call("PATCH", "/app/me", {"email": "not-an-email"}, token=tk)
    check("PATCH /app/me 非法邮箱被拒（400）", r.get("code") == 400, brief(r, 100))

    r = call("GET", "/app/me/settings", token=tk)
    s = r["data"]
    check("GET /app/me/settings 默认：个性化开/记住登录开/未设支付密码/手机掩码",
          r.get("code") == 200 and s["personalizationEnabled"] is True and s["rememberLogin"] is True
          and s["paymentPasswordSet"] is False and s["phoneMasked"] == login_mask(phone) and s["email"] == "mengye@example.com", brief(s, 200))
    r = call("PATCH", "/app/me/settings", {"personalizationEnabled": False, "rememberLogin": False}, token=tk)
    check("PATCH /app/me/settings 关闭个性化推荐/记住登录生效",
          r.get("code") == 200 and r["data"]["personalizationEnabled"] is False and r["data"]["rememberLogin"] is False, brief(r.get("data"), 160))
    r = call("GET", "/app/me/settings", token=tk)
    check("重新 GET /app/me/settings 读回 false/false",
          r["data"]["personalizationEnabled"] is False and r["data"]["rememberLogin"] is False, brief(r.get("data"), 160))
    r = call("PATCH", "/app/me/settings", {"personalizationEnabled": True, "rememberLogin": True}, token=tk)

    # ---------------------------------------------------------------- 2. 学生实名认证（App 侧）
    print("\n--- S7 学生实名认证：OCR 未接入 → 提交 → 幂等 → 待审核 ---")
    r = call("GET", "/app/certifications/student", token=tk)
    check("GET /app/certifications/student 初始 NONE", r.get("code") == 200 and r["data"]["status"] == "NONE", brief(r.get("data")))

    r = call("POST", "/app/certifications/student/ocr", {"fileId": "1001", "side": "FRONT"}, token=tk)
    check("POST /app/certifications/student/ocr 未接入返回明确错误（50301，不伪造识别结果）",
          r.get("code") == 50301 and "OCR" in str(r.get("msg")), brief(r, 120))
    r = call("POST", "/app/certifications/student/ocr", {"fileId": "1001", "side": "SIDE"}, token=tk)
    check("OCR side 非法被拒（400）", r.get("code") == 400, brief(r, 100))

    cert_body = {"name": "王小明", "idNumber": "11010119900307751X", "validFrom": "2020-01-01", "validUntil": "2030-01-01",
                 "frontFileId": "1001", "backFileId": "1002", "ocrConfirmed": True}
    r = call("POST", "/app/certifications/student", dict(cert_body), token=tk)
    check("缺少 Idempotency-Key 请求头被拒（400）", r.get("code") == 400 and "Idempotency-Key" in str(r.get("msg")), brief(r, 120))
    bad = dict(cert_body, ocrConfirmed=False)
    r = call("POST", "/app/certifications/student", bad, token=tk, headers={"Idempotency-Key": "k-ocr-false"})
    check("ocrConfirmed=false 被拒（400）", r.get("code") == 400 and "OCR" in str(r.get("msg")), brief(r, 120))
    bad = dict(cert_body, idNumber="12345")
    r = call("POST", "/app/certifications/student", bad, token=tk, headers={"Idempotency-Key": "k-bad-id"})
    check("证件号格式非法被拒（400）", r.get("code") == 400, brief(r, 120))

    r = call("POST", "/app/certifications/student", cert_body, token=tk, headers={"Idempotency-Key": "k-submit-1"})
    check("提交实名认证成功 status=PENDING 且有 submittedAt",
          r.get("code") == 200 and r["data"]["status"] == "PENDING" and bool(r["data"].get("submittedAt")), brief(r.get("data"), 160))
    submitted_at = (r.get("data") or {}).get("submittedAt")

    r2 = call("POST", "/app/certifications/student", cert_body, token=tk, headers={"Idempotency-Key": "k-submit-1"})
    check("同一 Idempotency-Key 重放返回首次结果（submittedAt 一致）",
          r2.get("code") == 200 and r2["data"]["status"] == "PENDING" and r2["data"]["submittedAt"] == submitted_at, brief(r2.get("data"), 160))
    r = call("POST", "/app/certifications/student", cert_body, token=tk, headers={"Idempotency-Key": "k-submit-dup"})
    check("审核中重复提交（不同 key）被拒（400）", r.get("code") == 400 and "审核中" in str(r.get("msg")), brief(r, 120))

    r = call("GET", "/app/certifications/student", token=tk)
    d = r["data"]
    check("GET 认证状态 PENDING + 姓名掩码 王** + 证件号掩码 110***********751X",
          r.get("code") == 200 and d["status"] == "PENDING" and d["submittedAt"] == submitted_at
          and d["nameMasked"] == "王**" and d["idNoMasked"] == ID_MASK, brief(d, 220))

    r = call("GET", "/app/messages", token=tk)
    items = (r.get("data") or {}).get("items") or []
    check("站内信：提交实名后生成 1 条 SYSTEM 未读消息「实名认证已提交」",
          r.get("code") == 200 and len(items) == 1 and items[0]["type"] == "SYSTEM" and items[0]["title"] == "实名认证已提交"
          and items[0]["read"] is False and items[0]["relatedType"] == "STUDENT_CERT", brief(items, 220))
    r = call("GET", "/app/messages/unread-summary", token=tk)
    check("未读汇总 total=1 / byType.SYSTEM=1 / hasUnread=true",
          r.get("code") == 200 and r["data"]["total"] == 1 and r["data"]["byType"].get("SYSTEM") == 1 and r["data"]["hasUnread"] is True, brief(r.get("data"), 160))

    # 未审核通过前，预约仍被实名门禁拦截
    appt_body = {"teacherId": "9000000000000000201", "identity": "STUDENT", "grade": "大四", "languageScore": "IELTS 6.5",
                 "academicScore": "均分 85", "schoolScore": "85", "targetCountries": ["AU"], "degree": "MASTER", "major": "教育学",
                 "budget": "30万", "expectedConsultAt": (datetime.now(CN) + timedelta(days=2)).strftime("%Y-%m-%dT15:00:00+08:00")}
    r = call("POST", "/app/appointments", appt_body, token=tk)
    check("审核中（未通过）预约仍被实名门禁拦截（40312）", r.get("code") == 40312, brief(r, 120))

    # ---------------------------------------------------------------- 3. 管理端审核
    print("\n--- S8 管理端：加密登录 → 学生实名列表/详情 → 驳回 → App 重提 → 通过 ---")
    r = admin_login()
    ADMIN["token"] = (r.get("data") or {}).get("access_token")
    check("管理端 admin 加密登录成功（验证码+加密体）", r.get("code") == 200 and bool(ADMIN["token"]), brief(r.get("msg"), 60))

    r = admin_call("GET", "/shlx/certifications/students?status=pending&userId=" + uid)
    rows = (r.get("rows") or []) if isinstance(r, dict) else []
    cert_id = rows[0]["certId"] if rows else None
    check("管理端待审核列表（userId 过滤）返回 1 条：pending/attemptNo=1/掩码姓名/idNoMasked/无明文",
          r.get("code") == 200 and r.get("total") == 1 and bool(rows) and rows[0]["status"] == "pending"
          and rows[0]["attemptNo"] == 1 and rows[0]["realNameMasked"] == "王**" and rows[0]["idNoMasked"] == ID_MASK
          and rows[0]["userNickname"] == "猛爷测试号" and "realName" not in rows[0], brief(rows[:1], 260))

    r = admin_call("GET", "/shlx/certifications/students/" + str(cert_id))
    d = r.get("data") or {}
    check("管理端详情：未带敏感令牌只回掩码（realName/idNo 为 null），含 ocrResultJson/idFrontFileId",
          r.get("code") == 200 and d.get("certId") == str(cert_id) and d.get("realName") is None and d.get("idNo") is None
          and d.get("idNoMasked") == ID_MASK and d.get("idFrontFileId") == "1001"
          and isinstance(d.get("ocrResultJson"), dict) and d["ocrResultJson"].get("validUntil") == "2030-01-01", brief(d, 280))

    r = admin_call("POST", f"/shlx/certifications/students/{cert_id}/review", {"action": "reject"})
    check("管理端驳回缺少 rejectCode/rejectReason 被拒（40001）", r.get("code") == 40001, brief(r, 120))
    r = admin_call("POST", f"/shlx/certifications/students/{cert_id}/review",
                   {"action": "reject", "rejectCode": "PHOTO_BLUR", "rejectReason": "身份证照片不清晰"})
    d = r.get("data") or {}
    check("管理端驳回成功：status=rejected，userCertStatus=rejected，返回 reviewerId/reviewedAt",
          r.get("code") == 200 and d.get("status") == "rejected" and d.get("userCertStatus") == "rejected"
          and d.get("rejectCode") == "PHOTO_BLUR" and d.get("rejectReason") == "身份证照片不清晰" and bool(d.get("reviewerId")), brief(d, 240))

    r = call("GET", "/app/certifications/student", token=tk)
    d = r["data"]
    check("App 状态变为 REJECTED 且展示驳回原因", d["status"] == "REJECTED" and d["rejectReason"] == "身份证照片不清晰", brief(d, 200))
    r = call("GET", "/app/messages?type=SYSTEM&limit=10", token=tk)
    titles = [m["title"] for m in (r.get("data") or {}).get("items", [])]
    check("App 收到「实名认证已驳回」站内信（SYSTEM，未读 2 条）", "实名认证已驳回" in titles and len(titles) == 2, brief(titles))
    r = call("GET", "/app/messages/unread-summary", token=tk)
    check("未读汇总 total=2", r["data"]["total"] == 2, brief(r["data"]))

    r = call("POST", "/app/certifications/student", cert_body, token=tk, headers={"Idempotency-Key": "k-submit-2"})
    check("驳回后重新提交成功（attempt_no 递增）", r.get("code") == 200 and r["data"]["status"] == "PENDING", brief(r.get("data"), 120))
    r = admin_call("GET", "/shlx/certifications/students?status=pending&userId=" + uid)
    rows = (r.get("rows") or [])
    cert_id2 = rows[0]["certId"] if rows else None
    check("重提后生成新记录 attemptNo=2 且与首次 certId 不同",
          r.get("code") == 200 and r.get("total") == 1 and rows and rows[0]["attemptNo"] == 2 and str(cert_id2) != str(cert_id), brief(rows[:1], 200))

    r = admin_call("POST", f"/shlx/certifications/students/{cert_id2}/review", {"action": "approve"})
    d = r.get("data") or {}
    check("管理端审核通过：status=approved，userCertStatus=approved",
          r.get("code") == 200 and d.get("status") == "approved" and d.get("userCertStatus") == "approved", brief(d, 200))
    r = admin_call("POST", f"/shlx/certifications/students/{cert_id2}/review", {"action": "reject", "rejectCode": "X", "rejectReason": "Y"})
    check("同一认证已审后再次审核被拒（40901）", r.get("code") == 40901, brief(r, 120))

    r = call("GET", "/app/certifications/student", token=tk)
    d = r["data"]
    check("App 状态变为 APPROVED 且有 reviewedAt", d["status"] == "APPROVED" and bool(d.get("reviewedAt")), brief(d, 200))
    r = call("GET", "/app/me/summary", token=tk)
    d = r["data"]
    check("我的聚合：studentCertStatus=APPROVED，unreadCount=4（提交/驳回/重提/通过）",
          d["studentCertStatus"] == "APPROVED" and d["unreadCount"] == 4 and d["user"]["studentCertStatus"] == "APPROVED", brief({k: d.get(k) for k in ["unreadCount", "studentCertStatus"]}))
    r = call("GET", "/app/messages", token=tk)
    titles = [m["title"] for m in r["data"]["items"]]
    check("消息中心含「实名认证已通过」共 4 条", "实名认证已通过" in titles and len(titles) == 4 and r["data"]["total"] == 4, brief(titles))

    # ---------------------------------------------------------------- 4. 预约 → 老师端 → 站内信
    print("\n--- S9 审核通过后预约 → 老师端接受/完成/拒绝 → 学生取消 → 站内信 ---")
    r = call("POST", "/app/appointments", appt_body, token=tk)
    check("实名通过后提交预约成功（pending）", r.get("code") == 200 and r["data"]["status"] == "PENDING", brief(r.get("data"), 160))
    appt_a = r["data"]["appointmentId"]
    appt_b = call("POST", "/app/appointments", appt_body, token=tk)["data"]["appointmentId"]
    appt_c = call("POST", "/app/appointments", appt_body, token=tk)["data"]["appointmentId"]
    check("再提交两条预约（取消/拒绝用例）", appt_a != appt_b and appt_b != appt_c, f"{appt_a},{appt_b},{appt_c}")

    teacher = login("13900000001")
    tt = teacher["tokens"]["accessToken"]
    teacher_id = teacher["user"]["userId"]
    r = call("GET", "/app/messages?type=APPOINTMENT&limit=50", token=tt)
    items = (r.get("data") or {}).get("items") or []
    related = {m["relatedId"] for m in items if m["title"] == "新的预约申请" and not m["read"]}
    check("老师收到 3 条「新的预约申请」站内信（APPOINTMENT 类，relatedId=预约 ID）",
          appt_a in related and appt_b in related and appt_c in related, brief(list(related), 140))

    r = call("POST", f"/app/teacher/students/{appt_a}/accept", token=tt)
    check("老师接受预约 A", r.get("code") == 200 and r["data"]["status"] == "ACCEPTED", brief(r.get("msg"), 80))
    r = call("POST", f"/app/teacher/students/{appt_a}/complete", token=tt)
    check("老师完成预约 A", r.get("code") == 200 and r["data"]["status"] == "COMPLETED", brief(r.get("msg"), 80))
    r = call("POST", f"/app/appointments/{appt_b}/cancel", token=tk)
    check("学生取消预约 B（pending 可取消）", r.get("code") == 200 and r["data"]["status"] == "CANCELLED", brief(r.get("msg"), 80))
    r = call("POST", f"/app/teacher/students/{appt_c}/reject", {"reason": "名额已满"}, token=tt)
    check("老师拒绝预约 C", r.get("code") == 200 and r["data"]["status"] == "REJECTED", brief(r.get("msg"), 80))

    r = call("GET", "/app/messages?type=APPOINTMENT&limit=50", token=tt)
    items = (r.get("data") or {}).get("items") or []
    cancel_items = [m for m in items if m["title"] == "学生取消了预约" and m["relatedId"] == appt_b]
    check("老师收到「学生取消了预约」站内信（relatedId=预约 B）", len(cancel_items) == 1 and cancel_items[0]["read"] is False, brief(cancel_items[:1], 180))

    r = call("GET", "/app/messages?type=APPOINTMENT&limit=50", token=tk)
    items = (r.get("data") or {}).get("items") or []
    by_title = {}
    for m in items:
        by_title.setdefault(m["title"], []).append(m)
    ok = ("老师已接受预约" in by_title and by_title["老师已接受预约"][0]["relatedId"] == appt_a
          and "咨询已完成" in by_title and by_title["咨询已完成"][0]["relatedId"] == appt_a
          and "老师未接受预约" in by_title and by_title["老师未接受预约"][0]["relatedId"] == appt_c
          and "名额已满" in (by_title["老师未接受预约"][0].get("body") or ""))
    check("学生收到 3 条预约站内信：已接受/已完成（A）、未接受+拒绝原因（C）", ok, brief([m["title"] for m in items], 140))

    # ---------------------------------------------------------------- 5. 消息已读/未读
    print("\n--- S10 消息已读 / 全部已读 / 越权 ---")
    r = call("GET", "/app/messages/unread-summary", token=tk)
    us = r["data"]
    check("学生未读汇总：APPOINTMENT=3，SYSTEM=4，total=7，hasUnread=true",
          us["total"] == 7 and us["byType"].get("APPOINTMENT") == 3 and us["byType"].get("SYSTEM") == 4 and us["hasUnread"] is True, brief(us, 200))

    first_msg_id = by_title["老师已接受预约"][0]["messageId"]
    r = call("POST", f"/app/messages/{first_msg_id}/read", token=tk)
    check("单条标记已读成功（success=true）", r.get("code") == 200 and r["data"]["success"] is True, brief(r.get("data")))
    r = call("GET", "/app/messages/unread-summary", token=tk)
    check("单条已读后未读 total=6，APPOINTMENT=2", r["data"]["total"] == 6 and r["data"]["byType"].get("APPOINTMENT") == 2, brief(r["data"], 160))

    teacher_msg_id = cancel_items[0]["messageId"]
    r = call("POST", f"/app/messages/{teacher_msg_id}/read", token=tk)
    check("学生读取老师消息被拒（404，越权隔离）", r.get("code") == 404, brief(r, 100))
    r = call("POST", "/app/messages/999999999/read", token=tk)
    check("不存在的消息标记已读返回 404", r.get("code") == 404, brief(r, 100))

    r = call("POST", "/app/messages/read-all?type=APPOINTMENT", token=tk)
    check("按类型全部已读（APPOINTMENT）成功", r.get("code") == 200 and r["data"]["success"] is True, brief(r.get("data"), 120))
    r = call("GET", "/app/messages/unread-summary", token=tk)
    check("按类型已读后只剩 SYSTEM=4", r["data"]["total"] == 4 and "APPOINTMENT" not in r["data"]["byType"] and r["data"]["byType"].get("SYSTEM") == 4, brief(r["data"], 160))
    r = call("POST", "/app/messages/read-all", token=tk)
    check("全部标为已读成功", r.get("code") == 200 and r["data"]["success"] is True, brief(r.get("data"), 120))
    r = call("GET", "/app/messages/unread-summary", token=tk)
    check("全部已读后未读 total=0 hasUnread=false", r["data"]["total"] == 0 and r["data"]["hasUnread"] is False, brief(r["data"], 120))
    r = call("GET", "/app/me/summary", token=tk)
    check("我的聚合 unreadCount 同步为 0", r["data"]["unreadCount"] == 0, brief({k: r["data"].get(k) for k in ["unreadCount"]}))
    r = call("GET", "/app/messages?type=INVALID", token=tk)
    check("非法消息类型被拒（400）", r.get("code") == 400, brief(r, 100))
    r = call("GET", "/app/messages?type=APPOINTMENT&limit=1", token=tk)
    d = r["data"]
    check("分页：limit=1 返回 1 条 hasMore=true nextCursor=1 total=3",
          len(d["items"]) == 1 and d["hasMore"] is True and d["nextCursor"] == "1" and d["total"] == 3, brief({k: d.get(k) for k in ["hasMore", "nextCursor", "total"]}))
    r = call("GET", "/app/messages", token=None)
    check("未登录访问消息列表返回 401", r.get("code") == 401, brief(r, 100))

    print("\n== 汇总：断言 %d 条，失败 %d 条 ==" % (STEP[0], len(FAILS)))
    if FAILS:
        for f in FAILS:
            print("FAILED:", f)
        sys.exit(1)
    print("ALL PASS")


def login_mask(phone):
    return phone[:3] + "****" + phone[-4:]


if __name__ == "__main__":
    main()