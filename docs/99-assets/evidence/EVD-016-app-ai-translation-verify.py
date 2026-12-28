#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""EVD-016：闪留学 App AI 小闪（S13，6 op）+ 翻译（S14，6 op）全链路验证脚本。"""
import base64, json, subprocess, sys, time, urllib.error, urllib.parse, urllib.request, uuid
import pymysql

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:8086"
TENANT = "000000"
AGREEMENTS = ["9000000000000000001", "9000000000000000002"]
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


def call(method, path, body=None, token=None, headers=None):
    url = BASE + urllib.parse.quote(path, safe="/?&=%:")
    data = None if body is None else json.dumps(body, ensure_ascii=False).encode("utf-8")
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header("Content-Type", "application/json")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    for k, v in (headers or {}).items():
        req.add_header(k, v)
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            raw = resp.read(); st = resp.status
    except urllib.error.HTTPError as e:
        raw = e.read(); st = e.code
    try:
        return json.loads(raw.decode("utf-8"))
    except Exception:
        return {"httpStatus": st, "raw": raw[:300].decode("utf-8", "replace")}


def check(name, cond, detail=""):
    STEP[0] += 1
    print(f"[{STEP[0]:02d}] {'PASS' if cond else 'FAIL'} {name}" + (f" | {detail}" if detail else ""))
    if not cond:
        FAILS.append(name)


def brief(v, n=240):
    s = json.dumps(v, ensure_ascii=False, default=str)
    return s if len(s) <= n else s[:n] + "…"


def send_code(phone):
    r = call("POST", "/app/auth/sms-codes", {"phone": phone, "scene": "LOGIN"})
    if r.get("code") == 42901:
        redis_cli("DEL", "shlx:app:sms:limit:" + phone)
        r = call("POST", "/app/auth/sms-codes", {"phone": phone, "scene": "LOGIN"})
    return r


def new_user(phone):
    send_code(phone)
    r = call("POST", "/app/auth/sms-login", {"phone": phone, "code": "123456", "agreementVersionIds": AGREEMENTS})
    assert r.get("code") == 200, brief(r)
    uid = int(r["data"]["user"]["userId"])
    TEST_USERS.append(uid)
    return uid, r["data"]["tokens"]["accessToken"]


def upload_purpose(tk, purpose, ctype="image/png"):
    r = call("POST", "/app/files/upload-url", {"purpose": purpose, "contentType": ctype, "fileSize": len(PNG), "fileName": "EVD016.png"}, token=tk)
    d = r.get("data") or {}
    fid = d.get("fileId")
    if not fid:
        return None, r
    FILE_IDS.append(fid)
    q = {k: v[0] for k, v in urllib.parse.parse_qs(urllib.parse.urlparse(d.get("uploadUrl") or "").query).items()}
    put_url = BASE + f"/app/files/{fid}/content?expires={q.get('expires')}&sig={q.get('sig')}"
    req = urllib.request.Request(put_url, data=PNG, method="PUT")
    req.add_header("Content-Type", ctype)
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            put = {"httpStatus": resp.status}
    except urllib.error.HTTPError as e:
        put = {"httpStatus": e.code, "raw": e.read().decode("utf-8", "replace")[:200]}
    comp = call("POST", f"/app/files/{fid}/complete", {}, token=tk)
    return fid, {"upload": put, "complete": comp}


def snap():
    return {
        "u": dbq("select count(*) c from slx_app_user")[0]["c"],
        "s": dbq("select count(*) c from slx_ai_session")[0]["c"],
        "m": dbq("select count(*) c from slx_ai_message")[0]["c"],
        "t": dbq("select count(*) c from slx_app_translation_history")[0]["c"],
        "f": dbq("select count(*) c from slx_file")[0]["c"],
        "w": dbq("select count(*) c from slx_sensitive_word")[0]["c"],
    }


def cleanup(base, word, ai_cfg_ids=()):
    for uid in TEST_USERS:
        for sid in [r["id"] for r in dbq("select id from slx_ai_session where user_id=%s", (uid,))]:
            dbex("delete from slx_ai_message where session_id=%s", (sid,))
        dbex("delete from slx_ai_session where user_id=%s", (uid,))
        dbex("delete from slx_app_translation_history where user_id=%s", (uid,))
        dbex("delete from slx_file where create_by=%s", (uid,))
        dbex("delete from slx_app_user where id=%s", (uid,))
    if word:
        dbex("delete from slx_sensitive_word where id=%s", (word,))
    for k in redis_cli("KEYS", "shlx:app:ai:idem:*").splitlines():
        if k.strip():
            redis_cli("DEL", k.strip())
    dbex("update slx_ai_config set config_value='true' where tenant_id=%s and config_key='ai_enabled'", (TENANT,))


def main():
    s0 = snap()
    stamp = str(int(time.time()))[-4:]
    p1 = "138" + stamp + "0001"
    p2 = "138" + stamp + "0002"
    uid1, tk1 = new_user(p1)
    uid2, tk2 = new_user(p2)
    time.sleep(1.1)

    print("==== 1. 鉴权 ====")
    r = call("GET", "/app/ai/home")
    check("AI-001 未登录返回 401", r.get("code") == 401, brief(r, 100))
    r = call("GET", "/app/translations/config")
    check("TRANS-001 未登录返回 401", r.get("code") == 401, brief(r, 100))

    print("\n==== 2. AI-001 首页 ====")
    r = call("GET", "/app/ai/home", token=tk1)
    d = r.get("data") or {}
    check("AI-001 首页 200 且 enabled=true", r.get("code") == 200 and d.get("enabled") is True, brief(r, 120))
    check("AI-001 初始额度 8000/剩余 8000（新用户自动初始化）", d.get("quotaTotal") == 8000 and d.get("quotaRemaining") == 8000, brief({"t": d.get("quotaTotal"), "r": d.get("quotaRemaining")}))
    check("AI-001 quickPrompts 4 条 + guessedQuestions 3 条", len(d.get("quickPrompts") or []) == 4 and len(d.get("guessedQuestions") or []) == 3)
    rec = d.get("recommendedUniversities") or []
    check("AI-001 recommendedUniversities 返回 3 所 published 院校（含字段）", len(rec) == 3 and rec[0].get("nameZh") == "墨尔本大学" and rec[0].get("nameEn") and rec[0].get("country") == "AU" and "universityId" in rec[0], brief(rec[:1], 180))
    check("AI-001 disclaimer 含免责声明（不构成录取承诺与专业建议）", "不构成录取承诺" in (d.get("disclaimer") or "") and "专业建议" in (d.get("disclaimer") or ""), d.get("disclaimer"))
    urow = dbq("select ai_quota_total, ai_quota_used from slx_app_user where id=%s", (uid1,))[0]
    check("AI-001 初始化落库 ai_quota_total=8000 used=0", urow["ai_quota_total"] == 8000 and urow["ai_quota_used"] == 0, str(urow))

    print("\n==== 3. AI-002/003 会话 ====")
    r = call("GET", "/app/ai/sessions", token=tk1)
    check("AI-002 新用户会话列表为空 hasMore=false", r.get("code") == 200 and r["data"]["items"] == [] and r["data"]["hasMore"] is False)
    r = call("POST", "/app/ai/sessions", {}, token=tk1)
    s1 = (r.get("data") or {}).get("sessionId")
    check("AI-003 新建会话（不传 title 默认「新对话」）", r.get("code") == 200 and r["data"]["title"] == "新对话" and s1, brief(r, 150))
    r = call("POST", "/app/ai/sessions", {"title": "x" * 201}, token=tk1)
    check("AI-003 标题超 200 字返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/ai/sessions", {"title": "英国硕士申请"}, token=tk1)
    s2 = (r.get("data") or {}).get("sessionId")
    check("AI-003 新建带标题会话成功", r.get("code") == 200 and r["data"]["title"] == "英国硕士申请" and s2, brief(r, 120))
    r = call("GET", "/app/ai/sessions?limit=1", token=tk1)
    d = r.get("data") or {}
    check("AI-002 limit=1 分页 hasMore=true 且返回 nextCursor", r.get("code") == 200 and len(d.get("items") or []) == 1 and d.get("hasMore") is True and d.get("nextCursor") == "1", brief(d, 160))
    r = call("GET", f"/app/ai/sessions?limit=1&cursor={d.get('nextCursor')}", token=tk1)
    check("AI-002 翻页取到第 2 条会话", r.get("code") == 200 and len(r["data"]["items"]) == 1 and r["data"]["hasMore"] is False)
    check("AI-002 列表项含 sessionId/title/lastMessageAt/messageCount", all(k in (r["data"]["items"][0]) for k in ["sessionId", "title", "lastMessageAt", "messageCount"]), brief(r["data"]["items"][0], 150))
    r = call("GET", "/app/ai/sessions", token=tk2)
    check("AI-002 其他用户看不到当前用户会话（空列表隔离）", r.get("code") == 200 and r["data"]["items"] == [])

    print("\n==== 4. AI-005 发送与额度扣减 ====")
    content = "英国硕士申请时间线是怎么安排的？"
    r = call("POST", f"/app/ai/sessions/{s1}/messages", {"content": content}, token=tk1)
    check("AI-005 缺少 Idempotency-Key 返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", f"/app/ai/sessions/{s1}/messages", {"content": "   "}, token=tk1, headers={"Idempotency-Key": "k-e-" + stamp})
    check("AI-005 空内容返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", f"/app/ai/sessions/{s1}/messages", {"content": "x" * 2001}, token=tk1, headers={"Idempotency-Key": "k-l-" + stamp})
    check("AI-005 内容超 2000 字返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", f"/app/ai/sessions/{s1}/messages", {"content": "hi", "capability": "BAD"}, token=tk1, headers={"Idempotency-Key": "k-c-" + stamp})
    check("AI-005 capability 非法返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", f"/app/ai/sessions/{s1}/messages", {"content": "看图", "capability": "PHOTO"}, token=tk1, headers={"Idempotency-Key": "k-p-" + stamp})
    check("AI-005 PHOTO 缺少 imageFileId 返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/ai/sessions/123456789/messages", {"content": "hi"}, token=tk1, headers={"Idempotency-Key": "k-n-" + stamp})
    check("AI-005 不存在的会话返回 404", r.get("code") == 404, brief(r, 100))
    r = call("POST", f"/app/ai/sessions/{s1}/messages", {"content": "hi"}, token=tk2, headers={"Idempotency-Key": "k-o-" + stamp})
    check("AI-005 他人会话返回 404（越权隔离）", r.get("code") == 404, brief(r, 100))

    key1 = "evd016-ai-" + uuid.uuid4().hex[:10]
    r = call("POST", f"/app/ai/sessions/{s1}/messages", {"content": content}, token=tk1, headers={"Idempotency-Key": key1})
    d = r.get("data") or {}
    msgs = d.get("messages") or []
    check("AI-005 发送成功返回 2 条消息（USER+ASSISTANT）", r.get("code") == 200 and len(msgs) == 2 and msgs[0]["role"] == "USER" and msgs[1]["role"] == "ASSISTANT", brief(r, 160))
    check("AI-005 用户消息内容回显且无 disclaimer", msgs and msgs[0]["content"] == content and msgs[0].get("disclaimer") is None)
    asst = msgs[1] if len(msgs) > 1 else {}
    check("AI-005 助手消息带免责声明 disclaimer", "不构成录取承诺" in (asst.get("disclaimer") or ""), brief(asst.get("disclaimer"), 80))
    in_len = len(content)
    out_len = len(asst.get("content") or "")
    usage = asst.get("usage") or {}
    check("AI-005 usage 记录输入/输出字数与内容长度一致", usage.get("inputChars") == in_len and usage.get("outputChars") == out_len and out_len > 0, brief(usage))
    ded = d.get("quotaDeducted")
    check("AI-005 额度一次性扣减 = 输入+输出字符数", ded == in_len + out_len, f"deducted={ded} in={in_len} out={out_len}")
    check("AI-005 quotaRemaining = 8000 - quotaDeducted 且 assistant.quotaAfter 一致", d.get("quotaRemaining") == 8000 - ded and asst.get("quotaAfter") == 8000 - ded, brief({"rem": d.get("quotaRemaining"), "after": asst.get("quotaAfter")}))
    urow = dbq("select ai_quota_used from slx_app_user where id=%s", (uid1,))[0]
    check("AI-005 扣减落库 slx_app_user.ai_quota_used 与 quotaDeducted 一致", urow["ai_quota_used"] == ded, f"db={urow['ai_quota_used']} ded={ded}")
    srow = dbq("select title, message_count, total_chars from slx_ai_session where id=%s", (s1,))[0]
    check("AI-005 会话 message_count=2 / total_chars=扣减字数 / 默认标题自动更新", srow["message_count"] == 2 and srow["total_chars"] == ded and srow["title"] != "新对话", str(srow)[:160])
    check("AI-005 默认标题取自首条提问前 20 字", srow["title"] == content[:20], srow["title"])

    r2 = call("POST", f"/app/ai/sessions/{s1}/messages", {"content": content}, token=tk1, headers={"Idempotency-Key": key1})
    d2 = r2.get("data") or {}
    m2 = d2.get("messages") or []
    check("AI-005 相同 Idempotency-Key 重试幂等（返回相同 messageId、不重复扣额）",
          r2.get("code") == 200 and len(m2) == 2 and m2[0]["messageId"] == msgs[0]["messageId"] and m2[1]["messageId"] == msgs[1]["messageId"]
          and d2.get("quotaDeducted") == ded and d2.get("quotaRemaining") == 8000 - ded, brief(d2, 140))
    mc = dbq("select count(*) c from slx_ai_message where session_id=%s", (s1,))[0]["c"]
    check("AI-005 幂等重试不新增消息（DB 仍 2 条）", mc == 2, f"count={mc}")

    print("\n==== 5. AI-004 消息列表 ====")
    r = call("GET", f"/app/ai/sessions/{s1}/messages", token=tk1)
    d = r.get("data") or {}
    check("AI-004 消息列表 200 返回 2 条 + quotaRemaining", r.get("code") == 200 and len(d.get("items") or []) == 2 and d.get("quotaRemaining") == 8000 - ded and d.get("hasMore") is False, brief(d, 160))
    check("AI-004 消息字段 messageId/sessionId/role/content/createdAt 齐全", all(all(k in it for k in ["messageId", "sessionId", "role", "content", "createdAt"]) for it in d["items"]), brief(d["items"][0], 140))
    r = call("GET", f"/app/ai/sessions/{s1}/messages?limit=1", token=tk1)
    d = r.get("data") or {}
    check("AI-004 limit=1 分页 hasMore=true nextCursor=1", r.get("code") == 200 and len(d.get("items") or []) == 1 and d.get("hasMore") is True and d.get("nextCursor") == "1", brief(d, 140))
    r = call("GET", f"/app/ai/sessions/{s1}/messages?limit=1&cursor=1", token=tk1)
    check("AI-004 翻页取到第 2 条（ASSISTANT）", r.get("code") == 200 and len(r["data"]["items"]) == 1 and r["data"]["items"][0]["role"] == "ASSISTANT")
    r = call("GET", f"/app/ai/sessions/{s1}/messages", token=tk2)
    check("AI-004 他人会话消息返回 404", r.get("code") == 404, brief(r, 100))

    print("\n==== 6. 敏感词、图片提问、额度耗尽、开关 ====")
    wid = 9000000000000009901
    dbex("delete from slx_sensitive_word where id=%s", (wid,))
    dbex("insert into slx_sensitive_word (id, tenant_id, word, level, category, status, create_time, update_time) values (%s,%s,'敏感测试词XYZ','high','TEST','enabled',now(3),now(3))", (wid, TENANT))
    r = call("POST", f"/app/ai/sessions/{s1}/messages", {"content": "这里有敏感测试词XYZ"}, token=tk1, headers={"Idempotency-Key": "evd016-sens-" + stamp})
    check("AI-005 输入含敏感词返回 400 且不扣额度", r.get("code") == 400 and dbq("select ai_quota_used from slx_app_user where id=%s", (uid1,))[0]["ai_quota_used"] == ded and dbq("select count(*) c from slx_ai_message where session_id=%s", (s1,))[0]["c"] == 2, brief(r, 100))
    dbex("delete from slx_sensitive_word where id=%s", (wid,))
    fid1, up1 = upload_purpose(tk1, "AI_IMAGE")
    check("FILE-001/002 上传 AI_IMAGE 测试图片成功", fid1 is not None and (up1["complete"].get("code") == 200 if up1 else False), brief(up1, 140))
    r = call("POST", f"/app/ai/sessions/{s1}/messages", {"content": "请分析这张图片", "capability": "PHOTO", "imageFileId": fid1}, token=tk1, headers={"Idempotency-Key": "evd016-photo-" + stamp})
    d = r.get("data") or {}
    pm = d.get("messages") or []
    check("AI-005 PHOTO 模式带 imageFileId 发送成功且助手回复识别图片", r.get("code") == 200 and len(pm) == 2 and "图片" in pm[1]["content"], brief(pm[1:2], 200))
    ded2 = d.get("quotaDeducted")
    check("AI-005 第二次消息累计扣额（quotaRemaining = 8000 - 两次合计）", ded2 == len("请分析这张图片") + len(pm[1]["content"]) and d.get("quotaRemaining") == 8000 - ded - ded2, brief({"ded2": ded2, "rem": d.get("quotaRemaining")}))
    before_total = dbq("select ai_quota_used from slx_app_user where id=%s", (uid1,))[0]["ai_quota_used"]
    r = call("POST", f"/app/ai/sessions/{s1}/messages", {"content": "hi", "capability": "PHOTO", "imageFileId": 999999999}, token=tk1, headers={"Idempotency-Key": "evd016-badfile-" + stamp})
    check("AI-005 PHOTO 传不存在的 imageFileId 返回 400", r.get("code") == 400 and dbq("select ai_quota_used from slx_app_user where id=%s", (uid1,))[0]["ai_quota_used"] == before_total, brief(r, 100))

    # 额度耗尽：把 used 调到 total-5，再发一条（需要字符数 > 5）→ 42210，不落消息不扣额度
    dbex("update slx_app_user set ai_quota_used = ai_quota_total - 5 where id=%s", (uid1,))
    mc_before = dbq("select count(*) c from slx_ai_message where session_id=%s", (s1,))[0]["c"]
    r = call("POST", f"/app/ai/sessions/{s1}/messages", {"content": "这条消息会超出剩余额度"}, token=tk1, headers={"Idempotency-Key": "evd016-nofund-" + stamp})
    check("AI-005 额度不足返回 42210", r.get("code") == 42210, brief(r, 120))
    urow = dbq("select ai_quota_used, ai_quota_total from slx_app_user where id=%s", (uid1,))[0]
    check("AI-005 额度不足时不扣额度、不落消息", urow["ai_quota_used"] == urow["ai_quota_total"] - 5 and dbq("select count(*) c from slx_ai_message where session_id=%s", (s1,))[0]["c"] == mc_before, str(urow))
    dbex("update slx_app_user set ai_quota_used = %s where id=%s", (before_total, uid1,))

    dbex("update slx_ai_config set config_value='false' where tenant_id=%s and config_key='ai_enabled'", (TENANT,))
    r_home = call("GET", "/app/ai/home", token=tk1)
    r_ses = call("GET", "/app/ai/sessions", token=tk1)
    r_new = call("POST", "/app/ai/sessions", {}, token=tk1)
    r_msg = call("GET", f"/app/ai/sessions/{s1}/messages", token=tk1)
    r_send = call("POST", f"/app/ai/sessions/{s1}/messages", {"content": "hi"}, token=tk1, headers={"Idempotency-Key": "evd016-off-" + stamp})
    check("AI-001..005 总开关关闭全部返回 40302", all(x.get("code") == 40302 for x in [r_home, r_ses, r_new, r_msg, r_send]), str([r_home.get("code"), r_ses.get("code"), r_new.get("code"), r_msg.get("code"), r_send.get("code")]))
    dbex("update slx_ai_config set config_value='true' where tenant_id=%s and config_key='ai_enabled'", (TENANT,))
    r = call("GET", "/app/ai/home", token=tk1)
    check("AI-001 开关恢复后首页可访问", r.get("code") == 200 and r["data"]["enabled"] is True)

    print("\n==== 7. AI-006 删除会话 ====")
    r = call("DELETE", f"/app/ai/sessions/{s1}", token=tk2)
    check("AI-006 他人删除会话返回 404", r.get("code") == 404, brief(r, 100))
    r = call("DELETE", f"/app/ai/sessions/{s1}", token=tk1)
    check("AI-006 本人删除会话成功 success=true", r.get("code") == 200 and (r.get("data") or {}).get("success") is True, brief(r, 120))
    check("AI-006 删除后 DB 会话与消息均已清除", dbq("select count(*) c from slx_ai_session where id=%s", (s1,))[0]["c"] == 0 and dbq("select count(*) c from slx_ai_message where session_id=%s", (s1,))[0]["c"] == 0)
    r = call("GET", f"/app/ai/sessions/{s1}/messages", token=tk1)
    check("AI-006 删除后访问消息列表返回 404", r.get("code") == 404)
    r = call("DELETE", f"/app/ai/sessions/{s1}", token=tk1)
    check("AI-006 重复删除返回 404", r.get("code") == 404)

    print("\n==== 8. TRANS-001 配置与 TRANS-002 文本翻译 ====")
    r = call("GET", "/app/translations/config", token=tk1)
    d = r.get("data") or {}
    check("TRANS-001 返回语言 zh/en、两对互译、3 场景、textMaxLength=2000",
          r.get("code") == 200 and [x["code"] for x in d.get("languages") or []] == ["zh", "en"]
          and {"from": "zh", "to": "en"} in (d.get("pairs") or []) and {"from": "en", "to": "zh"} in (d.get("pairs") or [])
          and len(d.get("scenes") or []) == 3 and d.get("textMaxLength") == 2000, brief(d, 220))
    r = call("POST", "/app/translations", {"text": "你好", "targetLang": "en"}, token=tk1)
    d = r.get("data") or {}
    t1 = d.get("translationId")
    check("TRANS-002 中→英（auto 识别 zh）译文 Hello", r.get("code") == 200 and d.get("translatedText") == "Hello" and d.get("sourceLang") == "zh" and d.get("targetLang") == "en" and d.get("detectedLang") == "zh" and d.get("scene") == "GENERAL", brief(d, 200))
    check("TRANS-002 返回 translationId/sourceText/createdAt/canSpeak=false", bool(t1) and d.get("sourceText") == "你好" and d.get("createdAt") and d.get("canSpeak") is False)
    hrow = dbq("select * from slx_app_translation_history where id=%s", (int(t1),))[0]
    check("TRANS-002 历史落库 source_type=TEXT、expire_at≈30 天后", hrow["source_type"] == "TEXT" and hrow["user_id"] == uid1 and (hrow["expire_at"] - hrow["create_time"]).days == 30, str((hrow["source_type"], hrow["expire_at"], hrow["create_time"])))
    r = call("POST", "/app/translations", {"text": "我想申请留学", "targetLang": "en", "scene": "APPLICATION"}, token=tk1)
    d = r.get("data") or {}
    t2 = d.get("translationId")
    check("TRANS-002 auto 中文→英（scene=APPLICATION）命中词典译文", r.get("code") == 200 and d.get("translatedText") == "I want to apply to study abroad" and d.get("scene") == "APPLICATION" and d.get("detectedLang") == "zh", brief(d, 180))
    r = call("POST", "/app/translations", {"text": "Hello", "targetLang": "zh"}, token=tk1)
    d = r.get("data") or {}
    t3 = d.get("translationId")
    check("TRANS-002 auto 英文→中译文 你好（detectedLang=en）", r.get("code") == 200 and d.get("translatedText") == "你好" and d.get("sourceLang") == "en" and d.get("detectedLang") == "en", brief(d, 160))
    r = call("POST", "/app/translations", {"text": "hello world", "sourceLang": "en", "targetLang": "zh", "scene": "DOCUMENT"}, token=tk1)
    check("TRANS-002 指定源语言 en→zh 未命中词典返回 Mock 模板译文", r.get("code") == 200 and r["data"]["translatedText"] == "[Mock ZH] hello world" and r["data"]["scene"] == "DOCUMENT", brief(r.get("data"), 140))
    r = call("POST", "/app/translations", {"text": "  ", "targetLang": "en"}, token=tk1)
    check("TRANS-002 空文本返回 400", r.get("code") == 400)
    r = call("POST", "/app/translations", {"text": "hi", "targetLang": "fr"}, token=tk1)
    check("TRANS-002 targetLang 非 zh/en 返回 400", r.get("code") == 400)
    r = call("POST", "/app/translations", {"text": "你好", "sourceLang": "zh", "targetLang": "zh"}, token=tk1)
    check("TRANS-002 源语言=目标语言返回 400", r.get("code") == 400)
    r = call("POST", "/app/translations", {"text": "a" * 2001, "targetLang": "en"}, token=tk1)
    check("TRANS-002 超长文本（2001 字）返回 42901 限流", r.get("code") == 42901, brief(r, 100))
    r = call("POST", "/app/translations", {"text": "hi", "targetLang": "en", "scene": "NOPE"}, token=tk1)
    check("TRANS-002 scene 非法返回 400", r.get("code") == 400)
    r = call("POST", "/app/translations", {"text": "a" * 2000, "targetLang": "en"}, token=tk1)
    check("TRANS-002 恰好 2000 字可正常翻译（边界）", r.get("code") == 200 and len(r["data"]["translatedText"]) > 0)

    print("\n==== 9. TRANS-003 图片 OCR 翻译 ====")
    fid2, up2 = upload_purpose(tk1, "TRANSLATE_IMAGE")
    check("FILE-001/002 上传 TRANSLATE_IMAGE 测试图片成功", fid2 is not None and up2 and up2["complete"].get("code") == 200, brief(up2, 120))
    r = call("POST", "/app/translations/ocr", {"fileId": fid2, "targetLang": "zh", "scene": "DOCUMENT"}, token=tk1)
    d = r.get("data") or {}
    t4 = d.get("translationId")
    check("TRANS-003 OCR 英→中返回示例译文（Mock OcrProvider）", r.get("code") == 200 and d.get("translatedText") == "这是一段用于申请文书的示例 OCR 文本。" and d.get("sourceLang") == "en" and d.get("targetLang") == "zh" and d.get("detectedLang") == "en" and d.get("scene") == "DOCUMENT", brief(d, 200))
    orow = dbq("select * from slx_app_translation_history where id=%s", (int(t4),))[0]
    check("TRANS-003 历史落库 source_type=OCR 且记录 ocr_file_id", orow["source_type"] == "OCR" and str(orow["ocr_file_id"]) == str(fid2), str((orow["source_type"], orow["ocr_file_id"])))
    r = call("POST", "/app/translations/ocr", {"targetLang": "zh"}, token=tk1)
    check("TRANS-003 缺少 fileId 返回 400", r.get("code") == 400)
    r = call("POST", "/app/translations/ocr", {"fileId": 999999999, "targetLang": "zh"}, token=tk1)
    check("TRANS-003 不存在/未上传的 fileId 返回 400", r.get("code") == 400)
    fid3, _ = upload_purpose(tk2, "TRANSLATE_IMAGE")
    r = call("POST", "/app/translations/ocr", {"fileId": fid3, "targetLang": "zh"}, token=tk1)
    check("TRANS-003 他人文件 fileId 返回 400（归属校验）", r.get("code") == 400, brief(r, 100))
    fid4, _ = upload_purpose(tk1, "TRANSLATE_IMAGE")
    r = call("POST", "/app/translations/ocr", {"fileId": fid4, "sourceLang": "zh", "targetLang": "zh"}, token=tk1)
    check("TRANS-003 OCR 源语言=目标语言返回 400", r.get("code") == 400)

    print("\n==== 10. TRANS-004 历史 ====")
    r = call("GET", "/app/translations/history", token=tk1)
    d = r.get("data") or {}
    items = d.get("items") or []
    check("TRANS-004 历史按时间倒序返回全部 6 条（含 total=6）", r.get("code") == 200 and len(items) == 6 and d.get("total") == 6 and d.get("hasMore") is False, brief({"len": len(items), "total": d.get("total")}), )
    check("TRANS-004 历史项字段齐全（translationId/translatedText/canSpeak 等）", all(all(k in it for k in ["translationId", "sourceText", "translatedText", "targetLang", "createdAt", "canSpeak"]) for it in items))
    check("TRANS-004 最新一条为 OCR 记录", items and items[0].get("translationId") == t4, brief(items[:1], 160))
    r = call("GET", "/app/translations/history?range=3d", token=tk1)
    check("TRANS-004 range=3d 返回 6 条", r.get("code") == 200 and r["data"]["total"] == 6)
    r = call("GET", "/app/translations/history?range=7d", token=tk1)
    check("TRANS-004 range=7d 返回 6 条", r.get("code") == 200 and r["data"]["total"] == 6)
    r = call("GET", "/app/translations/history?range=xx", token=tk1)
    check("TRANS-004 range 非法返回 400", r.get("code") == 400)
    r = call("GET", "/app/translations/history?limit=2", token=tk1)
    d = r.get("data") or {}
    check("TRANS-004 limit=2 分页 hasMore=true nextCursor=2", r.get("code") == 200 and len(d.get("items") or []) == 2 and d.get("hasMore") is True and d.get("nextCursor") == "2" and d.get("total") == 6, brief(d, 140))
    r = call("GET", "/app/translations/history?limit=2&cursor=2", token=tk1)
    check("TRANS-004 第二页返回 2 条且不与第一页重复", r.get("code") == 200 and len(r["data"]["items"]) == 2 and all(x["translationId"] != d["items"][0]["translationId"] for x in r["data"]["items"]))
    dbex("update slx_app_translation_history set expire_at = now() - interval 1 day where id=%s", (int(t1),))
    r = call("GET", "/app/translations/history", token=tk1)
    check("TRANS-004 超过 30 天保留期（expire_at 过期）记录不再返回", r.get("code") == 200 and r["data"]["total"] == 5 and all(x["translationId"] != t1 for x in r["data"]["items"]), brief({"total": r["data"].get("total")}))
    r = call("GET", "/app/translations/history", token=tk2)
    check("TRANS-004 历史按用户隔离（user2 为空）", r.get("code") == 200 and r["data"]["total"] == 0 and r["data"]["items"] == [])

    print("\n==== 11. TRANS-005/006 删除与清空 ====")
    r = call("DELETE", f"/app/translations/{t2}", token=tk2)
    check("TRANS-005 他人删除记录返回 404", r.get("code") == 404)
    r = call("DELETE", f"/app/translations/{t2}", token=tk1)
    check("TRANS-005 本人删除单条成功 success=true", r.get("code") == 200 and (r.get("data") or {}).get("success") is True)
    check("TRANS-005 删除后 DB 记录已移除", dbq("select count(*) c from slx_app_translation_history where id=%s", (int(t2),))[0]["c"] == 0)
    r = call("DELETE", f"/app/translations/{t2}", token=tk1)
    check("TRANS-005 重复删除返回 404", r.get("code") == 404)
    r = call("DELETE", "/app/translations/notanid", token=tk1)
    check("TRANS-005 非法 translationId 返回 404", r.get("code") == 404)
    r = call("DELETE", "/app/translations/history", token=tk1)
    check("TRANS-006 清空历史成功 success=true", r.get("code") == 200 and (r.get("data") or {}).get("success") is True, brief(r, 120))
    check("TRANS-006 清空后 DB 该用户历史为 0", dbq("select count(*) c from slx_app_translation_history where user_id=%s", (uid1,))[0]["c"] == 0)
    r = call("GET", "/app/translations/history", token=tk1)
    check("TRANS-006 清空后历史列表为空 total=0", r.get("code") == 200 and r["data"]["total"] == 0 and r["data"]["items"] == [])

    print("\n==== 12. 清理与基线恢复 ====")
    cleanup(s0, None)
    s1n = snap()
    ok = all(s1n[k] == s0[k] for k in s0)
    check("清理后基线恢复：user/session/message/translation/file/sensitive_word 计数与初始一致", ok, f"before={s0} after={s1n}")


if __name__ == "__main__":
    try:
        main()
    except Exception as e:
        import traceback
        traceback.print_exc()
        FAILS.append("EXCEPTION: " + repr(e))
        try:
            cleanup({}, None)
        except Exception:
            pass
    print(f"\n===== SUMMARY: {STEP[0] - len(FAILS)}/{STEP[0]} PASS, {len(FAILS)} FAIL =====")
    if FAILS:
        print("FAILS:", FAILS)
    sys.exit(1 if FAILS else 0)
