#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""EVD-011：闪留学 App 账户/协议/积分/设备补齐（第八切片 S8，19 个 op）全链路 HTTP 验证脚本。

覆盖：
  AUTH-003 账号密码登录、AUTH-004 一键登录（开发模拟适配器）、AUTH-005 忘记密码重置并登录、
  AUTH-008 修改登录密码；LEGAL-001/002/003 协议列表/详情/同意留痕；ABOUT-001 关于我们；
  ME-006 注销申请（7 天冷静期 + 登录自动撤销）；ME-010 他人主页；ME-012 设置/修改支付密码；
  ME-013 支付密码找回；POINTS-001 积分概览；POINTS-002 每日签到（同日不重复发放）；
  POINTS-003 每日任务领取（未完成拒绝 / 当日已领取不重复发放）；POINTS-004 积分流水（游标分页/类型筛选）；
  MSG-005 注册推送设备 / MSG-006 解绑设备；INVITE-001 邀请配置（未配置不开放 / 已配置生效 / 过期关闭 / 开关关闭）。

运行：PYTHONPATH=/tmp/pylib python3 verify_app_account_points_s8.py http://127.0.0.1:8086
结尾按本次创建的 userId 精确清理全部测试数据并复核 DB 基线。
"""
import json
import subprocess
import sys
import time
import urllib.error
import urllib.request

import pymysql

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:8086"
TENANT = "000000"
AGREEMENT_USER = "9000000000000000001"
AGREEMENT_PRIVACY = "9000000000000000002"
SEED_USER_LIN = "9000000000000000301"
SEED_TEACHER_CHEN = "9000000000000000201"
SEED_UNIV_MELB = "9000000000000000101"
TEMP_INVITE_CONFIG_ID = 9000000000000009991
TEMP_SWITCH_INVITE_ID = 9000000000000009992

FAILS = []
STEP = [0]
TEST_USERS = []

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


def call(method, path, body=None, token=None, headers=None):
    url = BASE + path
    data = None if body is None else json.dumps(body, ensure_ascii=False).encode("utf-8")
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header("Content-Type", "application/json")
    req.add_header("clientid", "e5cd7e4891bf95d1d19206ce24a7b32e")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    for k, v in (headers or {}).items():
        req.add_header(k, v)
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            raw = resp.read()
    except urllib.error.HTTPError as e:
        raw = e.read()
    try:
        return json.loads(raw.decode("utf-8"))
    except Exception:
        return {"raw": raw[:400].decode("utf-8", "replace")}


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
    return call("POST", "/app/auth/sms-login", {"phone": phone, "code": "123456",
                                                "agreementVersionIds": [AGREEMENT_USER, AGREEMENT_PRIVACY]})


def counts():
    return {
        "user": dbq("select count(*) c from slx_app_user")[0]["c"],
        "consent": dbq("select count(*) c from slx_app_consent")[0]["c"],
        "checkin": dbq("select count(*) c from slx_app_checkin")[0]["c"],
        "ledger": dbq("select count(*) c from slx_points_ledger")[0]["c"],
        "task": dbq("select count(*) c from slx_user_task_progress")[0]["c"],
        "device": dbq("select count(*) c from slx_app_device_token")[0]["c"],
        "status_log": dbq("select count(*) c from slx_user_status_log")[0]["c"],
        "config": dbq("select count(*) c from slx_app_config_version")[0]["c"],
        "switch": dbq("select count(*) c from slx_feature_switch")[0]["c"],
    }


def cleanup():
    for uid in TEST_USERS:
        for table in ["slx_app_consent", "slx_app_checkin", "slx_points_ledger", "slx_user_task_progress",
                      "slx_app_device_token", "slx_user_status_log", "slx_app_follow", "slx_app_interaction",
                      "slx_app_school_choice"]:
            dbex(f"delete from {table} where user_id = %s", (uid,)) if table not in ("slx_app_follow",) else \
                dbex("delete from slx_app_follow where follower_id = %s or target_id = %s", (uid, uid))
        dbex("delete from slx_app_user where id = %s", (uid,))
    dbex("delete from slx_app_config_version where id = %s", (TEMP_INVITE_CONFIG_ID,))
    dbex("delete from slx_feature_switch where id = %s", (TEMP_SWITCH_INVITE_ID,))


def main():
    print(f"== EVD-011 App 账户/协议/积分/设备（S8）自验 BASE={BASE} ==")
    base_counts = counts()
    print("清理前基线:", base_counts)

    phone = "139" + str(int(time.time()))[-8:]
    r = sms_login(phone)
    assert r.get("code") == 200, brief(r)
    d = r["data"]
    tk = d["tokens"]["accessToken"]
    uid = int(d["user"]["userId"])
    TEST_USERS.append(uid)
    print(f"测试用户 phone={phone} userId={uid}")

    # ================================================================ LEGAL-001 / LEGAL-002 / ABOUT-001
    print("\n---- 1. 协议与关于我们（LEGAL-001/002、ABOUT-001）----")
    r = call("GET", "/app/agreements")
    items = (r.get("data") or {}).get("items") or []
    check("LEGAL-001 游客拉取协议列表：200 且含用户协议/隐私政策两条",
          r.get("code") == 200 and len(items) == 2 and [i["type"] for i in items] == ["USER_AGREEMENT", "PRIVACY_POLICY"],
          brief(items, 300))
    check("LEGAL-001 协议摘要字段齐全（agreementCode/version/title/effectiveAt）",
          all(i.get("agreementCode") and i.get("version") and i.get("title") and i.get("effectiveAt") for i in items))
    r = call("GET", f"/app/agreements/{AGREEMENT_USER}")
    dd = r.get("data") or {}
    check("LEGAL-002 协议详情：contentMarkdown 含协议正文、type=USER_AGREEMENT",
          r.get("code") == 200 and dd.get("type") == "USER_AGREEMENT" and "用户服务协议" in (dd.get("contentMarkdown") or ""),
          brief(dd, 220))
    r = call("GET", "/app/agreements/999999999")
    check("LEGAL-002 不存在协议返回 404", r.get("code") == 404, brief(r, 100))
    r = call("GET", "/app/agreements/abc")
    check("LEGAL-002 非法 agreementCode 返回 404", r.get("code") == 404, brief(r, 100))

    r = call("GET", "/app/about")
    ab = r.get("data") or {}
    check("ABOUT-001 关于我们：版本号/版本码/客服电话/工作时间/协议列表",
          r.get("code") == 200 and ab.get("versionName") == "1.0.0" and ab.get("versionCode") == 10000
          and ab.get("customerServicePhone") == "400-000-0000" and ab.get("workingHours")
          and len(ab.get("agreements") or []) == 2, brief(ab, 280))

    # ================================================================ LEGAL-003
    print("\n---- 2. 协议同意留痕（LEGAL-003）----")
    r = call("POST", "/app/agreements/consents", {"agreementVersionIds": [AGREEMENT_PRIVACY]})
    check("LEGAL-003 未登录返回 401", r.get("code") == 401, brief(r, 100))
    r = call("POST", "/app/agreements/consents", {"agreementVersionIds": []}, token=tk)
    check("LEGAL-003 空协议列表返回 400(40023)", r.get("code") == 40023, brief(r, 100))
    r = call("POST", "/app/agreements/consents", {"agreementVersionIds": ["123456789"]}, token=tk)
    check("LEGAL-003 不存在的协议版本返回 400(40024)", r.get("code") == 40024, brief(r, 100))
    before_consent = dbq("select count(*) c from slx_app_consent where user_id = %s and agreement_version_id = %s",
                         (uid, int(AGREEMENT_PRIVACY)))[0]["c"]
    r = call("POST", "/app/agreements/consents", {"agreementVersionIds": [AGREEMENT_PRIVACY]}, token=tk)
    after = dbq("select consent_status, agreement_type, agreement_version from slx_app_consent "
                "where user_id = %s and agreement_version_id = %s", (uid, int(AGREEMENT_PRIVACY)))
    check("LEGAL-003 登录态记录协议同意并落库 slx_app_consent(AGREED)",
          r.get("code") == 200 and (r.get("data") or {}).get("success") is True
          and after and after[0]["consent_status"] == "AGREED" and after[0]["agreement_type"] == "privacy_policy",
          brief({"resp": r.get("data"), "db": after}, 220))
    r = call("POST", "/app/agreements/consents", {"agreementVersionIds": [AGREEMENT_PRIVACY]}, token=tk)
    after2 = dbq("select count(*) c from slx_app_consent where user_id = %s and agreement_version_id = %s",
                 (uid, int(AGREEMENT_PRIVACY)))[0]["c"]
    check("LEGAL-003 重复同意幂等（slx_app_consent 不新增行）",
          r.get("code") == 200 and before_consent <= after2 <= before_consent + 1, brief({"count": after2}))

    # ================================================================ AUTH-005 / AUTH-003 / AUTH-008
    print("\n---- 3. 密码体系（AUTH-003/005/008）----")
    r = call("POST", "/app/auth/password-login", {"account": phone, "password": "pass1234"})
    check("AUTH-003 未设置密码账号密码登录 → 40031", r.get("code") == 40031, brief(r, 120))
    r = call("POST", "/app/auth/password-login", {"account": "13900000000", "password": "pass1234"})
    check("AUTH-003 未注册手机号 → 40030", r.get("code") == 40030, brief(r, 120))
    r = call("POST", "/app/auth/password-login", {"account": "abc", "password": "pass1234"})
    check("AUTH-003 非法账号 → 40030", r.get("code") == 40030, brief(r, 120))

    r = call("POST", "/app/auth/password-reset", {"phone": phone, "code": "123456",
                                                  "newPassword": "pass1234", "confirmPassword": "pass1234"})
    check("AUTH-005 未发验证码 → 40021", r.get("code") == 40021, brief(r, 120))
    send_code(phone, "RESET")
    r = call("POST", "/app/auth/password-reset", {"phone": phone, "code": "000000",
                                                  "newPassword": "pass1234", "confirmPassword": "pass1234"})
    check("AUTH-005 验证码错误 → 40022", r.get("code") == 40022, brief(r, 120))
    r = call("POST", "/app/auth/password-reset", {"phone": phone, "code": "123456",
                                                  "newPassword": "pass1234", "confirmPassword": "pass9999"})
    check("AUTH-005 两次密码不一致 → 400", r.get("code") == 400, brief(r, 120))
    r = call("POST", "/app/auth/password-reset", {"phone": phone, "code": "123456",
                                                  "newPassword": "123", "confirmPassword": "123"})
    check("AUTH-005 新密码长度不足 6 位 → 400", r.get("code") == 400, brief(r, 120))
    r = call("POST", "/app/auth/password-reset", {"phone": phone, "code": "123456",
                                                  "newPassword": "pass1234", "confirmPassword": "pass1234"})
    rd = r.get("data") or {}
    check("AUTH-005 重置密码成功并直接登录（返回 tokens/user/isNewUser=false）",
          r.get("code") == 200 and rd.get("tokens", {}).get("accessToken") and rd.get("user", {}).get("userId") == str(uid)
          and rd.get("isNewUser") is False, brief(rd, 200))
    pw_row = dbq("select login_password_hash from slx_app_user where id = %s", (uid,))[0]
    check("AUTH-005 密码以 PBKDF2 哈希落库（非明文）",
          (pw_row["login_password_hash"] or "").startswith("pbkdf2$") and "pass1234" not in (pw_row["login_password_hash"] or ""))

    unknown_phone = "139" + str(int(time.time()) + 77)[-8:]
    send_code(unknown_phone, "RESET")
    r = call("POST", "/app/auth/password-reset", {"phone": unknown_phone, "code": "123456",
                                                  "newPassword": "pass1234", "confirmPassword": "pass1234"})
    check("AUTH-005 未注册手机号重置 → 40025", r.get("code") == 40025, brief(r, 120))

    r = call("POST", "/app/auth/password-login", {"account": phone, "password": "wrongpass"})
    check("AUTH-003 密码错误 → 40030", r.get("code") == 40030, brief(r, 120))
    r = call("POST", "/app/auth/password-login", {"account": phone, "password": "pass1234"})
    pl = r.get("data") or {}
    check("AUTH-003 账号密码登录成功（无需协议参数，返回令牌与用户摘要）",
          r.get("code") == 200 and pl.get("tokens", {}).get("accessToken") and pl.get("user", {}).get("userId") == str(uid)
          and pl.get("isNewUser") is False and pl.get("needsIdentitySelection") is True, brief(pl, 220))
    tk = pl["tokens"]["accessToken"]
    r = call("POST", "/app/auth/password-login", {"account": phone, "password": "pass1234",
                                                  "agreementVersionIds": [AGREEMENT_USER]})
    check("AUTH-003 带协议参数登录并留存同意",
          r.get("code") == 200 and dbq("select count(*) c from slx_app_consent where user_id = %s and agreement_version_id = %s",
                                       (uid, int(AGREEMENT_USER)))[0]["c"] >= 1, brief(r.get("code")))

    r = call("PUT", "/app/me/password", {"oldPassword": "pass1234", "newPassword": "pass5678"})
    check("AUTH-008 未登录修改密码 → 401", r.get("code") == 401, brief(r, 100))
    r = call("PUT", "/app/me/password", {"oldPassword": "badold11", "newPassword": "pass5678"}, token=tk)
    check("AUTH-008 原密码错误 → 40030", r.get("code") == 40030, brief(r, 100))
    r = call("PUT", "/app/me/password", {"oldPassword": "pass1234", "newPassword": "pass1234"}, token=tk)
    check("AUTH-008 新密码与原密码相同 → 400", r.get("code") == 400, brief(r, 100))
    r = call("PUT", "/app/me/password", {"oldPassword": "pass1234", "newPassword": "123"}, token=tk)
    check("AUTH-008 新密码长度不足 → 400", r.get("code") == 400, brief(r, 100))
    r = call("PUT", "/app/me/password", {"oldPassword": "pass1234", "newPassword": "pass5678"}, token=tk)
    check("AUTH-008 修改登录密码成功（success=true）",
          r.get("code") == 200 and (r.get("data") or {}).get("success") is True, brief(r.get("data"), 120))
    r_old = call("POST", "/app/auth/password-login", {"account": phone, "password": "pass1234"})
    check("AUTH-008 修改后旧密码不可登录 → 40030", r_old.get("code") == 40030, brief(r_old, 100))
    r_new = call("POST", "/app/auth/password-login", {"account": phone, "password": "pass5678"})
    check("AUTH-008 修改后新密码可登录", r_new.get("code") == 200, brief(r_new.get("code")))
    tk = (r_new.get("data") or {}).get("tokens", {}).get("accessToken") or tk

    # ================================================================ AUTH-004 one-click
    print("\n---- 4. 一键登录（AUTH-004，开发模拟适配器）----")
    phone2 = "137" + str(int(time.time()))[-8:]
    r = call("POST", "/app/auth/one-click-login", {"carrierToken": "mock-" + phone2})
    check("AUTH-004 缺少协议同意 → 40023", r.get("code") == 40023, brief(r, 120))
    r = call("POST", "/app/auth/one-click-login", {"carrierToken": "bad-token",
                                                   "agreementVersionIds": [AGREEMENT_USER, AGREEMENT_PRIVACY]})
    check("AUTH-004 无效凭证 → 40032", r.get("code") == 40032, brief(r, 120))
    r = call("POST", "/app/auth/one-click-login", {"carrierToken": "mock-" + phone2,
                                                   "agreementVersionIds": [AGREEMENT_USER, AGREEMENT_PRIVACY]})
    oc = r.get("data") or {}
    uid2 = int(oc.get("user", {}).get("userId") or 0) if oc.get("user") else 0
    if uid2:
        TEST_USERS.append(uid2)
    check("AUTH-004 mock 凭证一键登录（新号自动建号，isNewUser=true，协议留痕）",
          r.get("code") == 200 and oc.get("isNewUser") is True and uid2 > 0 and oc.get("tokens", {}).get("accessToken")
          and dbq("select count(*) c from slx_app_consent where user_id = %s", (uid2,))[0]["c"] >= 2, brief(oc, 200))
    r = call("POST", "/app/auth/one-click-login", {"carrierToken": "mock-" + phone2,
                                                   "agreementVersionIds": [AGREEMENT_USER, AGREEMENT_PRIVACY]})
    oc2 = r.get("data") or {}
    check("AUTH-004 同手机号再次一键登录 isNewUser=false", r.get("code") == 200 and oc2.get("isNewUser") is False
          and (oc2.get("user") or {}).get("userId") == str(uid2), brief(oc2.get("user"), 120))
    redis_tok = "evd011-" + str(int(time.time()))
    redis_cli("SET", "shlx:app:oneclick:" + redis_tok, phone2)
    r = call("POST", "/app/auth/one-click-login", {"carrierToken": redis_tok,
                                                   "agreementVersionIds": [AGREEMENT_USER, AGREEMENT_PRIVACY]})
    check("AUTH-004 Redis 一次性凭证一键登录（映射手机号，消费后失效）",
          r.get("code") == 200 and ((r.get("data") or {}).get("user") or {}).get("userId") == str(uid2)
          and redis_cli("GET", "shlx:app:oneclick:" + redis_tok) == "", brief(r.get("data", {}).get("user"), 120))
    tk2 = (r.get("data") or {}).get("tokens", {}).get("accessToken")

    # ================================================================ ME-006 deletion
    print("\n---- 5. 账号注销申请与冷静期撤销（ME-006）----")
    r = call("POST", "/app/me/deletion", {"confirm": True}, token=None)
    check("ME-006 未登录 → 401", r.get("code") == 401, brief(r, 100))
    r = call("POST", "/app/me/deletion", {"confirm": False}, token=tk)
    check("ME-006 未二次确认 → 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/me/deletion", {"confirm": True, "reason": "EVD-011 联调测试注销"}, token=tk)
    dl = r.get("data") or {}
    row = dbq("select deletion_status, deletion_apply_at, deletion_effective_at from slx_app_user where id = %s", (uid,))[0]
    check("ME-006 注销申请成功（coolingOffDays=7，scheduledDeletionAt 返回，DB deletion_status=pending）",
          r.get("code") == 200 and dl.get("coolingOffDays") == 7 and dl.get("scheduledDeletionAt")
          and row["deletion_status"] == "pending" and row["deletion_effective_at"] is not None, brief({"resp": dl, "db": row}, 240))
    r = call("GET", "/app/bootstrap", token=tk)
    check("ME-006 注销冷静期内 bootstrap.hasPendingDeletion=true",
          r.get("code") == 200 and (r.get("data") or {}).get("hasPendingDeletion") is True, brief((r.get("data") or {}).get("hasPendingDeletion")))
    r = call("POST", "/app/auth/password-login", {"account": phone, "password": "pass5678"})
    row2 = dbq("select deletion_status, deletion_apply_at, deletion_effective_at from slx_app_user where id = %s", (uid,))[0]
    check("ME-006 冷静期内再次登录自动撤销注销（deletion_status=none，时间字段清空）",
          r.get("code") == 200 and row2["deletion_status"] == "none" and row2["deletion_apply_at"] is None
          and row2["deletion_effective_at"] is None, brief(row2, 160))
    tk = (r.get("data") or {}).get("tokens", {}).get("accessToken") or tk
    r = call("GET", "/app/bootstrap", token=tk)
    check("ME-006 撤销后 bootstrap.hasPendingDeletion=false",
          r.get("code") == 200 and (r.get("data") or {}).get("hasPendingDeletion") is False)
    slog = dbq("select action, reason, start_at, end_at from slx_user_status_log where user_id = %s", (uid,))
    check("ME-006 注销申请写入 slx_user_status_log(DELETION_APPLY + 冷静期起止)",
          len(slog) == 1 and slog[0]["action"] == "DELETION_APPLY" and slog[0]["start_at"] and slog[0]["end_at"], brief(slog, 180))

    # ================================================================ ME-010 public profile
    print("\n---- 6. 他人主页（ME-010）----")
    r = call("GET", f"/app/users/{SEED_USER_LIN}")
    pp = r.get("data") or {}
    check("ME-010 游客查看他人主页：200 且返回昵称/动态列表（种子林同学 2 条帖子）",
          r.get("code") == 200 and pp.get("nickname") == "林同学" and len(pp.get("posts") or []) >= 2
          and pp.get("phoneMasked") is None and pp.get("isFollowing") is False, brief(pp, 240))
    post0 = (pp.get("posts") or [{}])[0]
    check("ME-010 动态摘要字段：postId/authorName/contentStatus=published/topicTags 非空",
          post0.get("postId") and post0.get("authorName") == "林同学" and post0.get("contentStatus") == "PUBLISHED"
          and isinstance(post0.get("topicTags"), list) and len(post0.get("topicTags")) >= 1, brief(post0, 240))
    check("ME-010 archived 为对象（identity/joinedAt）", isinstance(pp.get("archived"), dict) and "joinedAt" in pp.get("archived"))
    r = call("GET", "/app/users/999999999")
    check("ME-010 不存在用户 → 404", r.get("code") == 404, brief(r, 100))
    r = call("GET", "/app/users/abc")
    check("ME-010 非法 userId → 404", r.get("code") == 404, brief(r, 100))
    r = call("PUT", f"/app/users/{SEED_USER_LIN}/follow", {"following": True}, token=tk)
    check("ME-014 关注种子用户（准备 isFollowing 断言）", r.get("code") == 200, brief(r, 120))
    r = call("GET", f"/app/users/{SEED_USER_LIN}", token=tk)
    pp2 = r.get("data") or {}
    check("ME-010 登录态查看已关注用户 isFollowing=true，回显 liked/favorited 布尔",
          r.get("code") == 200 and pp2.get("isFollowing") is True
          and isinstance((pp2.get("posts") or [{}])[0].get("liked"), bool), brief({k: pp2.get(k) for k in ("isFollowing",)}, 120))
    r = call("GET", f"/app/users/{uid}", token=tk)
    pp3 = r.get("data") or {}
    check("ME-010 查看自己主页复用 UserSummary（手机号掩码非空）",
          r.get("code") == 200 and pp3.get("phoneMasked") and pp3.get("userId") == str(uid), brief(pp3, 160))

    # ================================================================ ME-012 / ME-013 payment password
    print("\n---- 7. 支付密码设置/修改/找回（ME-012、ME-013）----")
    r = call("PUT", "/app/me/payment-password", {"newPassword": "123456", "confirmPassword": "123456"})
    check("ME-012 未登录 → 401", r.get("code") == 401, brief(r, 100))
    r = call("PUT", "/app/me/payment-password", {"newPassword": "12345", "confirmPassword": "12345"}, token=tk)
    check("ME-012 支付密码非 6 位数字 → 400", r.get("code") == 400, brief(r, 100))
    r = call("PUT", "/app/me/payment-password", {"newPassword": "123456", "confirmPassword": "654321"}, token=tk)
    check("ME-012 两次输入不一致 → 400", r.get("code") == 400, brief(r, 100))
    r = call("PUT", "/app/me/payment-password", {"newPassword": "123456", "confirmPassword": "123456"}, token=tk)
    prow = dbq("select payment_password_set, payment_password_hash from slx_app_user where id = %s", (uid,))[0]
    check("ME-012 首次设置支付密码成功（payment_password_set=1，哈希落库）",
          r.get("code") == 200 and (r.get("data") or {}).get("success") is True and prow["payment_password_set"] == 1
          and (prow["payment_password_hash"] or "").startswith("pbkdf2$"), brief(r.get("data"), 120))
    r = call("GET", "/app/me/settings", token=tk)
    check("ME-012 设置后 /app/me/settings.paymentPasswordSet=true",
          r.get("code") == 200 and (r.get("data") or {}).get("paymentPasswordSet") is True)
    r = call("PUT", "/app/me/payment-password", {"newPassword": "654321", "confirmPassword": "654321"}, token=tk)
    check("ME-012 已设置后无原密码修改 → 400", r.get("code") == 400, brief(r, 100))
    r = call("PUT", "/app/me/payment-password", {"oldPassword": "000000", "newPassword": "654321", "confirmPassword": "654321"}, token=tk)
    check("ME-012 原支付密码错误 → 40030", r.get("code") == 40030, brief(r, 100))
    r = call("PUT", "/app/me/payment-password", {"oldPassword": "123456", "newPassword": "123456", "confirmPassword": "123456"}, token=tk)
    check("ME-012 新支付密码与原密码相同 → 400", r.get("code") == 400, brief(r, 100))
    r = call("PUT", "/app/me/payment-password", {"oldPassword": "123456", "newPassword": "654321", "confirmPassword": "654321"}, token=tk)
    check("ME-012 校验原密码后修改成功", r.get("code") == 200 and (r.get("data") or {}).get("success") is True, brief(r.get("data"), 120))

    r = call("POST", "/app/me/payment-password/reset", {"phone": "13900000000", "code": "123456",
                                                        "newPassword": "111111", "confirmPassword": "111111"}, token=tk)
    check("ME-013 手机号与当前账号不一致 → 400", r.get("code") == 400, brief(r, 100))
    send_code(phone, "PAY_RESET")
    r = call("POST", "/app/me/payment-password/reset", {"phone": phone, "code": "000000",
                                                        "newPassword": "111111", "confirmPassword": "111111"}, token=tk)
    check("ME-013 短信验证码错误 → 40022", r.get("code") == 40022, brief(r, 100))
    r = call("POST", "/app/me/payment-password/reset", {"phone": phone, "code": "123456",
                                                        "newPassword": "111111", "confirmPassword": "111111"}, token=tk)
    check("ME-013 支付密码找回成功（success=true）", r.get("code") == 200 and (r.get("data") or {}).get("success") is True,
          brief(r.get("data"), 120))
    r = call("PUT", "/app/me/payment-password", {"oldPassword": "654321", "newPassword": "222222", "confirmPassword": "222222"}, token=tk)
    check("ME-013 找回后旧支付密码失效 → 40030", r.get("code") == 40030, brief(r, 100))
    r = call("PUT", "/app/me/payment-password", {"oldPassword": "111111", "newPassword": "222222", "confirmPassword": "222222"}, token=tk)
    check("ME-013 找回后的新支付密码可修改成功", r.get("code") == 200, brief(r.get("data"), 120))

    # ================================================================ POINTS-001
    print("\n---- 8. 积分概览与签到（POINTS-001、POINTS-002）----")
    r = call("GET", "/app/me/points")
    check("POINTS-001 未登录 → 401", r.get("code") == 401, brief(r, 100))
    r = call("GET", "/app/me/points", token=tk)
    ps = r.get("data") or {}
    rewards = ps.get("checkinRewards") or []
    check("POINTS-001 初始积分：balance=0/available=0/frozen=0/pending=0/todayCheckedIn=false",
          r.get("code") == 200 and ps.get("balance") == 0 and ps.get("available") == 0 and ps.get("frozen") == 0
          and ps.get("pending") == 0 and ps.get("todayCheckedIn") is False and ps.get("consecutiveCheckinDays") == 0, brief(ps, 220))
    check("POINTS-001 7 日签到奖励 +1/+1/+3/+6/+8/+10/+20 且今日为第 1 天(TODAY)",
          [x.get("points") for x in rewards] == [1, 1, 3, 6, 8, 10, 20]
          and [x.get("state") for x in rewards] == ["TODAY", "PENDING", "PENDING", "PENDING", "PENDING", "PENDING", "PENDING"],
          brief(rewards, 300))
    tasks = ps.get("tasks") or []
    check("POINTS-001 每日任务 3 项（favorite/follow_teacher/school_choice），初始 progress=0 未完成未领取",
          [t.get("taskId") for t in tasks] == ["favorite", "follow_teacher", "school_choice"]
          and all(t.get("progress") == 0 and t.get("completed") is False and t.get("claimed") is False for t in tasks)
          and [t.get("rewardPoints") for t in tasks] == [1, 1, 2], brief(tasks, 320))
    r = call("GET", "/app/me/summary", token=tk)
    sm_points = (r.get("data") or {}).get("points") or {}
    check("ME-001 我的首页聚合 points 同步 7 日奖励与任务",
          len(sm_points.get("checkinRewards") or []) == 7 and len(sm_points.get("tasks") or []) == 3, brief(sm_points, 160))

    r = call("POST", "/app/me/checkins")
    check("POINTS-002 未登录签到 → 401", r.get("code") == 401, brief(r, 100))
    r = call("POST", "/app/me/checkins", token=tk)
    ck = r.get("data") or {}
    check("POINTS-002 首次签到成功：+1 积分，连续 1 天，余额 1",
          r.get("code") == 200 and ck.get("success") is True and ck.get("awardedPoints") == 1
          and ck.get("consecutiveCheckinDays") == 1 and ck.get("balance") == 1, brief(ck, 160))
    ck_db = dbq("select consecutive_days, awarded_points from slx_app_checkin where user_id = %s", (uid,))
    l1 = dbq("select change_type, change_amount, balance_after, remark from slx_points_ledger where user_id = %s", (uid,))
    check("POINTS-002 签到落库 slx_app_checkin 并写 slx_points_ledger(sign_in,+1,balance_after=1)",
          len(ck_db) == 1 and ck_db[0]["consecutive_days"] == 1 and ck_db[0]["awarded_points"] == 1
          and len(l1) == 1 and l1[0]["change_type"] == "sign_in" and l1[0]["change_amount"] == 1 and l1[0]["balance_after"] == 1,
          brief({"checkin": ck_db, "ledger": l1}, 240))
    r = call("POST", "/app/me/checkins", token=tk)
    ck2 = r.get("data") or {}
    check("POINTS-002 同日重复签到不重复发放（success=false，awardedPoints=0，DB 仅 1 行）",
          r.get("code") == 200 and ck2.get("success") is False and ck2.get("awardedPoints") == 0 and ck2.get("balance") == 1
          and dbq("select count(*) c from slx_app_checkin where user_id = %s", (uid,))[0]["c"] == 1
          and dbq("select count(*) c from slx_points_ledger where user_id = %s", (uid,))[0]["c"] == 1, brief(ck2, 160))
    r = call("GET", "/app/me/points", token=tk)
    ps2 = r.get("data") or {}
    check("POINTS-001 签到后：todayCheckedIn=true，连续 1 天，第 1 天 CLAIMED，第 2 天 PENDING",
          ps2.get("todayCheckedIn") is True and ps2.get("consecutiveCheckinDays") == 1 and ps2.get("balance") == 1
          and [(x["day"], x["state"]) for x in ps2.get("checkinRewards")][:2] == [(1, "CLAIMED"), (2, "PENDING")],
          brief({"todayCheckedIn": ps2.get("todayCheckedIn"), "rewards": ps2.get("checkinRewards")}, 240))

    # ================================================================ POINTS-003
    print("\n---- 9. 每日任务领取（POINTS-003）----")
    r = call("POST", "/app/me/tasks/favorite/claim", token=tk)
    check("POINTS-003 任务未完成领取 → 400", r.get("code") == 400, brief(r, 120))
    r = call("POST", "/app/me/tasks/not_a_task/claim", token=tk)
    check("POINTS-003 不存在任务 → 404", r.get("code") == 404, brief(r, 120))
    # 真实完成三个任务：收藏院校 / 选校 / 关注名师
    r = call("PUT", f"/app/me/collections/university/{SEED_UNIV_MELB}", token=tk)
    check("前置 ME-008 收藏墨尔本大学成功", r.get("code") == 200, brief(r, 120))
    r = call("PUT", "/app/me/identity", {"identity": "HIGH_SCHOOL", "confirm": True}, token=tk)
    check("前置 ME-003 身份选择为 HIGH_SCHOOL（选校功能要求学生身份）", r.get("code") == 200, brief(r, 120))
    r = call("POST", "/app/me/school-list", {"universityId": SEED_UNIV_MELB, "tier": "CORE"}, token=tk)
    check("前置 SCHOOL-002 添加选校成功", r.get("code") == 200, brief(r, 120))
    r = call("PUT", f"/app/teachers/{SEED_TEACHER_CHEN}/follow", {"following": True}, token=tk)
    check("前置 TEACHER-003 关注名师成功", r.get("code") == 200, brief(r, 120))

    r = call("GET", "/app/me/points", token=tk)
    tasks = (r.get("data") or {}).get("tasks") or []
    check("POINTS-001 三个任务均显示 completed=true progress=1/1 且未领取",
          all(t["completed"] is True and t["progress"] == 1 and t["claimed"] is False for t in tasks), brief(tasks, 320))
    r = call("POST", "/app/me/tasks/favorite/claim", token=tk)
    cl = r.get("data") or {}
    check("POINTS-003 领取 favorite 任务：success=true +1（余额 2）",
          r.get("code") == 200 and cl.get("success") is True and cl.get("awardedPoints") == 1
          and dbq("select points_balance from slx_app_user where id = %s", (uid,))[0]["points_balance"] == 2, brief(cl, 140))
    r = call("POST", "/app/me/tasks/favorite/claim", token=tk)
    cl2 = r.get("data") or {}
    check("POINTS-003 同任务当日重复领取不重复发放（success=false，+0，余额仍 2）",
          r.get("code") == 200 and cl2.get("success") is False and cl2.get("awardedPoints") == 0
          and dbq("select points_balance from slx_app_user where id = %s", (uid,))[0]["points_balance"] == 2, brief(cl2, 140))
    r = call("POST", "/app/me/tasks/school_choice/claim", token=tk)
    cl3 = r.get("data") or {}
    check("POINTS-003 领取 school_choice 任务：+2（余额 4）",
          r.get("code") == 200 and cl3.get("success") is True and cl3.get("awardedPoints") == 2
          and dbq("select points_balance from slx_app_user where id = %s", (uid,))[0]["points_balance"] == 4, brief(cl3, 140))
    r = call("POST", "/app/me/tasks/follow_teacher/claim", token=tk)
    cl4 = r.get("data") or {}
    check("POINTS-003 领取 follow_teacher 任务：+1（余额 5）",
          r.get("code") == 200 and cl4.get("success") is True and cl4.get("awardedPoints") == 1
          and dbq("select points_balance from slx_app_user where id = %s", (uid,))[0]["points_balance"] == 5, brief(cl4, 140))
    prog = dbq("select task_key, completed, rewarded_at from slx_user_task_progress where user_id = %s order by task_key", (uid,))
    check("POINTS-003 任务进度落库 slx_user_task_progress（3 行，completed=1 且 rewarded_at 非空）",
          len(prog) == 3 and all(p["completed"] == 1 and p["rewarded_at"] is not None for p in prog), brief(prog, 240))

    # ================================================================ POINTS-004
    print("\n---- 10. 积分流水（POINTS-004）----")
    r = call("GET", "/app/me/points/ledger")
    check("POINTS-004 未登录 → 401", r.get("code") == 401, brief(r, 100))
    r = call("GET", "/app/me/points/ledger?limit=10", token=tk)
    lp = r.get("data") or {}
    items = lp.get("items") or []
    check("POINTS-004 默认按时间倒序返回 4 条流水且 hasMore=false/nextCursor=null",
          r.get("code") == 200 and len(items) == 4 and lp.get("hasMore") is False and lp.get("nextCursor") is None
          and [(i["type"], i["change"], i["balanceAfter"]) for i in items]
          == [("task", 1, 5), ("task", 2, 4), ("task", 1, 2), ("sign_in", 1, 1)],
          brief([(i["type"], i["change"], i["balanceAfter"]) for i in items], 200))
    check("POINTS-004 流水条目字段：ledgerId/createdAt/reference/status",
          all(i.get("ledgerId") and i.get("createdAt") and i.get("reference") and "status" in i for i in items), brief(items[0], 240))
    r = call("GET", "/app/me/points/ledger?type=sign_in", token=tk)
    lp2 = r.get("data") or {}
    check("POINTS-004 type=sign_in 过滤仅 1 条签到流水",
          r.get("code") == 200 and len(lp2.get("items") or []) == 1 and lp2["items"][0]["type"] == "sign_in", brief(lp2, 200))
    r = call("GET", "/app/me/points/ledger?limit=2", token=tk)
    lp3 = r.get("data") or {}
    cur = lp3.get("nextCursor")
    check("POINTS-004 游标分页第 1 页：limit=2 → 2 条 + hasMore=true + nextCursor=第 2 条 ledgerId",
          r.get("code") == 200 and len(lp3.get("items") or []) == 2 and lp3.get("hasMore") is True
          and cur == lp3["items"][-1]["ledgerId"], brief({"nextCursor": cur, "hasMore": lp3.get("hasMore")}))
    r = call("GET", f"/app/me/points/ledger?limit=2&cursor={cur}", token=tk)
    lp4 = r.get("data") or {}
    check("POINTS-004 游标分页第 2 页：返回剩余 2 条且 hasMore=false",
          r.get("code") == 200 and len(lp4.get("items") or []) == 2 and lp4.get("hasMore") is False
          and [i["type"] for i in lp4["items"]] == ["task", "sign_in"], brief(lp4, 200))

    # ================================================================ MSG-005 / MSG-006
    print("\n---- 11. 推送设备（MSG-005、MSG-006）----")
    push_token = "evd011-push-" + str(int(time.time()))
    r = call("POST", "/app/devices", {"platform": "IOS", "pushToken": push_token, "appVersion": "1.0.0"})
    check("MSG-005 未登录注册设备 → 401", r.get("code") == 401, brief(r, 100))
    r = call("POST", "/app/devices", {"platform": "WINDOWS", "pushToken": push_token}, token=tk)
    check("MSG-005 非法 platform → 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/devices", {"platform": "IOS", "pushToken": ""}, token=tk)
    check("MSG-005 缺少 pushToken → 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/devices", {"platform": "ios", "pushToken": push_token, "appVersion": "1.0.0",
                                      "deviceModel": "iPhone 15"}, token=tk)
    dev = r.get("data") or {}
    dev_id = dev.get("deviceId")
    drow = dbq("select user_id, platform, status, device_model from slx_app_device_token where push_token = %s", (push_token,))
    check("MSG-005 注册设备成功：返回 deviceId/platform=IOS，DB 落库 ACTIVE",
          r.get("code") == 200 and dev_id and dev.get("platform") == "IOS" and dev.get("createdAt")
          and len(drow) == 1 and drow[0]["user_id"] == uid and drow[0]["status"] == "ACTIVE", brief({"resp": dev, "db": drow}, 220))
    r = call("POST", "/app/devices", {"platform": "IOS", "pushToken": push_token, "appVersion": "1.0.1",
                                      "deviceModel": "iPhone 15 Pro"}, token=tk)
    dev2 = r.get("data") or {}
    check("MSG-005 同 pushToken 幂等刷新（deviceId 不变，DB 仍 1 行，appVersion/deviceModel 更新）",
          r.get("code") == 200 and dev2.get("deviceId") == dev_id
          and dbq("select count(*) c from slx_app_device_token where push_token = %s", (push_token,))[0]["c"] == 1
          and dbq("select app_version, device_model from slx_app_device_token where push_token = %s", (push_token,))[0]["app_version"] == "1.0.1",
          brief(dev2, 160))
    r = call("DELETE", f"/app/devices/{dev_id}", token=tk2)
    check("MSG-006 非本人设备解绑 → 404", r.get("code") == 404, brief(r, 100))
    r = call("DELETE", "/app/devices/999999", token=tk)
    check("MSG-006 不存在设备 → 404", r.get("code") == 404, brief(r, 100))
    r = call("DELETE", f"/app/devices/{dev_id}", token=tk)
    check("MSG-006 解绑本人设备成功（success=true，DB status=INVALID）",
          r.get("code") == 200 and (r.get("data") or {}).get("success") is True
          and dbq("select status from slx_app_device_token where id = %s", (dev_id,))[0]["status"] == "INVALID", brief(r.get("data"), 120))

    # ================================================================ INVITE-001
    print("\n---- 12. 邀请好友配置（INVITE-001）----")
    r = call("GET", "/app/invitations/config")
    check("INVITE-001 未登录 → 401", r.get("code") == 401, brief(r, 100))
    r = call("GET", "/app/invitations/config", token=tk)
    iv = r.get("data") or {}
    check("INVITE-001 未配置时 enabled=false（其余字段返回空结构）",
          r.get("code") == 200 and iv.get("enabled") is False and iv.get("rules") == [] and iv.get("couponAmount") is None,
          brief(iv, 200))
    dbex("delete from slx_app_config_version where id = %s", (TEMP_INVITE_CONFIG_ID,))
    invite_json = json.dumps({"enabled": True, "startAt": "2026-01-01T00:00:00+08:00", "endAt": "2027-12-31T23:59:59+08:00",
                              "couponAmount": 50, "cashbackText": "邀请好友注册并完成身份选择，返现 20 元",
                              "rules": "规则一：邀请新用户注册\n规则二：新用户完成身份选择后发放"}, ensure_ascii=False)
    dbex("""insert into slx_app_config_version (id, tenant_id, config_type, identity_scope, version_no, status, config_json,
            change_summary, effective_at, published_by, published_at, create_time, update_time)
            values (%s, %s, 'invite', null, 99, 'published', %s, 'EVD-011 临时配置', now(3), 1, now(3), now(3), now(3))""",
         (TEMP_INVITE_CONFIG_ID, TENANT, invite_json))
    r = call("GET", "/app/invitations/config", token=tk)
    iv2 = r.get("data") or {}
    check("INVITE-001 已配置且在活动期内：enabled=true，couponAmount=50.00，description=cashbackText，rules=2 条",
          r.get("code") == 200 and iv2.get("enabled") is True and iv2.get("title") == "邀请好友"
          and iv2.get("couponAmount") == "50.00" and "返现 20 元" in (iv2.get("description") or "")
          and iv2.get("rules") == ["规则一：邀请新用户注册", "规则二：新用户完成身份选择后发放"]
          and iv2.get("expiresAt") is not None, brief(iv2, 320))
    dbex("update slx_app_config_version set config_json = %s where id = %s",
         (json.dumps({"enabled": True, "startAt": "2025-01-01T00:00:00+08:00", "endAt": "2025-12-31T23:59:59+08:00",
                      "couponAmount": 50, "cashbackText": "已过期活动", "rules": "规则"}, ensure_ascii=False), TEMP_INVITE_CONFIG_ID))
    r = call("GET", "/app/invitations/config", token=tk)
    iv3 = r.get("data") or {}
    check("INVITE-001 活动过期自动关闭：enabled=false", r.get("code") == 200 and iv3.get("enabled") is False, brief(iv3, 160))
    dbex("update slx_app_config_version set config_json = %s where id = %s",
         (json.dumps({"enabled": True, "startAt": "2026-01-01T00:00:00+08:00", "endAt": "2027-12-31T23:59:59+08:00",
                      "couponAmount": 50, "cashbackText": "有效活动", "rules": "规则"}, ensure_ascii=False), TEMP_INVITE_CONFIG_ID))
    dbex("delete from slx_feature_switch where id = %s", (TEMP_SWITCH_INVITE_ID,))
    dbex("""insert into slx_feature_switch (id, tenant_id, switch_key, name, enabled, identity_scope, create_time, update_time)
            values (%s, %s, 'invite_friend', '邀请好友', 0, null, now(3), now(3))""", (TEMP_SWITCH_INVITE_ID, TENANT))
    r = call("GET", "/app/invitations/config", token=tk)
    iv4 = r.get("data") or {}
    check("INVITE-001 功能开关 invite_friend 关闭时强制 enabled=false",
          r.get("code") == 200 and iv4.get("enabled") is False, brief(iv4, 160))

    # ================================================================ 清理与基线复核
    print("\n---- 清理测试数据并复核基线 ----")
    cleanup()
    after_counts = counts()
    print("清理后基线:", after_counts)
    check("清理后 DB 基线恢复（user/consent/checkin/ledger/task/device/status_log/config/switch 与清理前一致）",
          after_counts == base_counts, brief({"before": base_counts, "after": after_counts}, 400))

    print(f"\n== 结果：{STEP[0] - len(FAILS)}/{STEP[0]} 通过，失败 {len(FAILS)} 项 ==")
    if FAILS:
        for f in FAILS:
            print("  FAIL:", f)
        sys.exit(1)


if __name__ == "__main__":
    try:
        main()
    except Exception:
        cleanup()
        raise
    finally:
        conn.close()