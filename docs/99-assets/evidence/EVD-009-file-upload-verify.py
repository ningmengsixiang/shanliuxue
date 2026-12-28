#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""EVD-009：闪留学「文件上传闭环」全链路 HTTP 验证脚本（App FILE-001/002 + 管理端 FILE-UPLOAD-TOKEN / FILE-PREVIEW + 业务 URL 解析）。

运行：PYTHONPATH=/tmp/pylib python3 verify_file_upload_s6.py http://127.0.0.1:8086
覆盖：
  1) App POST /app/files/upload-url（FILE-001）：未登录 401；purpose 缺省/非法 40001；contentType/fileSize 缺省 40001；
     类型不允许 40002；超用途上限 40002；合法返回 fileId/uploadUrl(PUT + expires + sig)/method/headers/expiresAt
  2) App PUT /app/files/{id}/content（签名直传）：无签名/改签名/过期 40002；Content-Type 不一致 40002；
     实际字节小于声明 40002（不落盘）；实际字节大于声明 40002；成功返回 size 与 sha256
  3) App POST /app/files/{id}/complete（FILE-002）：未上传 40002；checksum 非法 40001；checksum 不符 40002；
     正确 READY 且重复 complete 幂等；非本人 fileId 40401
  4) App GET /app/files/{id}/content：公开文件（AVATAR）无签名 200 字节一致；私有文件（STUDENT_CERT_FRONT）
     无签名/伪造签名 40301，有效 GET 签名 200 字节一致；已完成后再次 PUT 40901
  5) 业务 URL 解析：AVATAR 完成 → PATCH /app/me 绑头像 → /app/me/summary user.avatarUrl 回显公开 URL 且可直读；
     老师 avatar_file_id（陈立 9000000000000000201）→ /app/teachers 列表 avatarUrl 回显；
     私有 OFFER_PROOF 绑定到已通过的 offer（9000000000000001201）→ /app/teachers/{陈立} offers[].imageUrl 为带签名 URL 且可读
  6) 管理端 POST /shlx/files/upload-token：未登录 401/40101；缺 fileName 40001；类型不支持 70002；超 500MB 70001；
     合法返回 uploadUrl 携带 &sha256=；uploadUrl 直传 PUT 成功；声明 sha256 与实际不符 40002 且不落盘
  7) 管理端 GET /shlx/files/{id}/preview：不存在 40401；未上传 40002；私有文件缺/错 X-Sensitive-Token 40103；
     redis 注入会话令牌（键 000000:shlx:sensitive_token:<tok>，即 RedisUtils 在 000000 租户上下文下的实际键）后 200 返回 previewUrl/expiresAt/watermarkText/expiresInSeconds=300，写 slx_sensitive_access_log（scene=FILE_PREVIEW）；
     previewUrl 直读图片带水印（字节与原始不同）；公开文件预览无需令牌
  8) 管理端上传的公开文件绑定 slx_lecture.cover_file_id / slx_global_case.cover_file_id → /app/home 科研讲座与推荐案例 coverUrl 回显
结尾清理：删除本次 slx_file 记录、磁盘文件、slx_sensitive_access_log 测试行、redis 注入令牌，恢复 lecture/global_case/offer/teacher 原值并复核基线。
"""
import base64
import hashlib
import hmac
import json
import random
import string
import struct
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
import zlib

import pymysql
from cryptography.hazmat.primitives import padding as sympadding
from cryptography.hazmat.primitives import serialization
from cryptography.hazmat.primitives.asymmetric import padding as asympadding
from cryptography.hazmat.primitives.ciphers import Cipher, algorithms, modes

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:8086"
CLIENT_ID = "e5cd7e4891bf95d1d19206ce24a7b32e"
REQ_PUB = ("MFwwDQYJKoZIhvcNAQEBBQADSwAwSAJBAKoR8mX0rGKLqzcWmOzbfj64K8ZIgOdHnzkXSOVOZbFu/TJhZ7rFAN"
           "+eaGkl3C4buccQd/EjEsj9ir7ijT7h96MCAwEAAQ==")
FILE_SIGN_SECRET = "shanliuxue-dev-file-sign-secret-2026"
BACKEND_DIR = "/Users/wanzichanpinjingli/Desktop/shanliuxue_v2.0/shanliuxue-admin/backend"
STORAGE_DIR = BACKEND_DIR + "/data/shlx-files"

FAILS = []
STEP = [0]
ADMIN = {"token": None}
T_CHEN = 9000000000000000201
OFFER_1201 = 9000000000000001201
LECTURE_ID = 9000000000000001801
CASE_ID = 9000000000000001651
CREATED_FILE_IDS = []
CREATED_REDIS_KEYS = []
LOG_MAX_ID = [0]
TEST_USERS = []

conn = pymysql.connect(host="127.0.0.1", port=3306, user="ruoyi", password="RuoYi@2026",
                       database="shanliuxue_admin", autocommit=True)


def dbq(sql, args=None):
    with conn.cursor(pymysql.cursors.DictCursor) as cur:
        cur.execute(sql, args or ())
        return cur.fetchall()


def dbex(sql, args=None):
    with conn.cursor() as cur:
        cur.execute(sql, args or ())
        return cur.rowcount


def http_raw(method, url_or_path, data=None, headers=None):
    url = url_or_path if url_or_path.startswith("http") else BASE + url_or_path
    req = urllib.request.Request(url, data=data, method=method)
    for k, v in (headers or {}).items():
        req.add_header(k, v)
    for attempt in range(2):
        try:
            with urllib.request.urlopen(req, timeout=30) as resp:
                return resp.status, resp.headers, resp.read()
        except urllib.error.HTTPError as e:
            return e.code, e.headers, e.read()
        except ConnectionResetError:
            if attempt == 1:
                raise
            import time as _t; _t.sleep(0.2)


def call(method, path, body=None, token=None, headers=None, raw_body=None):
    data = raw_body if raw_body is not None else (
        None if body is None else json.dumps(body, ensure_ascii=False).encode("utf-8"))
    hd = {"Content-Type": "application/json", "Connection": "close"}
    if token:
        hd["Authorization"] = "Bearer " + token
    hd.update(headers or {})
    st, _, raw = http_raw(method, path, data=data, headers=hd)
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
    s = json.dumps(v, ensure_ascii=False)
    return s if len(s) <= n else s[:n] + "…"


# ---------------------------------------------------------------- 图片 / 签名工具

def make_png(w, h, rgb, seed=0):
    rows = bytearray()
    for y in range(h):
        rows.append(0)
        for x in range(w):
            rows.append((rgb[0] + (x * 3 + seed) % 60) % 256)
            rows.append((rgb[1] + (y * 2 + seed) % 40) % 256)
            rows.append(rgb[2])

    def chunk(tag, data):
        c = struct.pack(">I", len(data)) + tag + data
        return c + struct.pack(">I", zlib.crc32(tag + data) & 0xffffffff)

    ihdr = struct.pack(">IIBBBBB", w, h, 8, 2, 0, 0, 0)
    return b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr) + chunk(b"IDAT", zlib.compress(bytes(rows), 6)) + chunk(b"IEND", b"")


def sign(method, file_id, expires):
    return hmac.new(FILE_SIGN_SECRET.encode("utf-8"), f"{method}|{file_id}|{expires}".encode("utf-8"),
                    hashlib.sha256).hexdigest()


def q_of(path):
    u = urllib.parse.urlparse(path)
    return {k: v[0] for k, v in urllib.parse.parse_qs(u.query).items()}


# ---------------------------------------------------------------- 登录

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


def _redis(cmd):
    return subprocess.run(["redis-cli", "-a", "ruoyi123", "-n", "2", "--no-auth-warning"] + cmd,
                          capture_output=True, text=True).stdout.strip()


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


def login(phone):
    r = call("POST", "/app/auth/sms-codes", {"phone": phone, "scene": "LOGIN"})
    assert r.get("code") in (200, 42901), r
    r = call("POST", "/app/auth/sms-login", {"phone": phone, "code": "123456",
                                              "agreementVersionIds": ["9000000000000000001", "9000000000000000002"]})
    assert r.get("code") == 200, r
    return r["data"]


def admin_call(method, path, body=None):
    return call(method, path, body=body, token=ADMIN["token"], headers={"clientid": CLIENT_ID})


def app_call(method, path, body=None, token=None):
    return call(method, path, body=body, token=token, headers={"clientid": CLIENT_ID})


# ---------------------------------------------------------------- 测试主流程

def main():
    LOG_MAX_ID[0] = dbq("select coalesce(max(id), 0) as m from slx_sensitive_access_log")[0]["m"]
    # 清理上一轮残留（若中途失败）
    for row in dbq("select id, oss_key from slx_file where file_name like 'EVD009%%'"):
        _remove_file_row(row)
    print(f"== EVD-009 文件上传闭环自验 BASE={BASE} ==")

    # ---------- 登录
    phone = "139" + str(int(time.time()))[-8:]
    nu = login(phone)
    tk = nu["tokens"]["accessToken"]
    uid = int(nu["user"]["userId"])
    TEST_USERS.append(uid)
    print(f"App 测试用户 {phone} userId={uid}")
    r = admin_login()
    ADMIN["token"] = (r.get("data") or {}).get("access_token")
    assert ADMIN["token"], f"admin login failed: {brief(r)}"
    print(f"管理端 admin 登录成功，userId={dbq('select user_id from sys_user where user_name=%s', ('admin',))[0]['user_id']}")

    admin_id = int(dbq("select user_id from sys_user where user_name=%s", ("admin",))[0]["user_id"])
    png = make_png(96, 72, (40, 110, 200), seed=3)       # 1) 头像 / 封面用图
    png2 = make_png(80, 60, (200, 90, 60), seed=7)       # 2) 私有证件用图
    png3 = make_png(72, 72, (60, 170, 90), seed=11)      # 3) 管理端封面上传用图
    sha = lambda b: hashlib.sha256(b).hexdigest()

    # ================================================================ 1. App FILE-001 上传凭证
    print("\n---- 1. App FILE-001 获取上传凭证（POST /app/files/upload-url）----")
    r = app_call("POST", "/app/files/upload-url", {"purpose": "AVATAR", "contentType": "image/png", "fileSize": len(png)})
    check("FILE-001 未登录返回 401", r.get("code") == 401, brief(r, 120))

    r = app_call("POST", "/app/files/upload-url", {"contentType": "image/png", "fileSize": 100}, tk)
    check("FILE-001 缺 purpose 返回 40001", r.get("code") == 40001, brief(r, 120))
    r = app_call("POST", "/app/files/upload-url", {"purpose": "BAD_PURPOSE", "contentType": "image/png", "fileSize": 100}, tk)
    check("FILE-001 非法 purpose 返回 40001", r.get("code") == 40001, brief(r, 120))
    r = app_call("POST", "/app/files/upload-url", {"purpose": "AVATAR", "fileSize": 100}, tk)
    check("FILE-001 缺 contentType 返回 40001", r.get("code") == 40001, brief(r, 120))
    r = app_call("POST", "/app/files/upload-url", {"purpose": "AVATAR", "contentType": "image/png"}, tk)
    check("FILE-001 缺 fileSize 返回 40001", r.get("code") == 40001, brief(r, 120))
    r = app_call("POST", "/app/files/upload-url", {"purpose": "STUDENT_CERT_FRONT", "contentType": "application/pdf", "fileSize": 1000}, tk)
    check("FILE-001 STUDENT_CERT_FRONT 传 application/pdf 返回 40002", r.get("code") == 40002, brief(r, 140))
    r = app_call("POST", "/app/files/upload-url", {"purpose": "AVATAR", "contentType": "image/png", "fileSize": 3 * 1024 * 1024}, tk)
    check("FILE-001 AVATAR 超 2MB 上限返回 40002", r.get("code") == 40002, brief(r, 140))

    r = app_call("POST", "/app/files/upload-url", {"purpose": "AVATAR", "contentType": "image/png",
                                                   "fileSize": len(png), "fileName": "EVD009-avatar.png"}, tk)
    d = r.get("data") or {}
    avatar_fid = d.get("fileId")
    CREATED_FILE_IDS.append(avatar_fid)
    q = q_of(d.get("uploadUrl", ""))
    check("FILE-001 合法申请返回 fileId/uploadUrl(PUT, expires+sig)/method=PUT/headers.Content-Type/expiresAt",
          r.get("code") == 200 and str(avatar_fid).isdigit()
          and str(avatar_fid) in d.get("uploadUrl", "") and "/app/files/" in d.get("uploadUrl", "")
          and "expires" in q and "sig" in q and d.get("method") == "PUT"
          and (d.get("headers") or {}).get("Content-Type") == "image/png" and d.get("expiresAt"),
          brief(d, 260))
    row = dbq("select id, is_private, sha256, mime, size, biz_type from slx_file where id=%s", (avatar_fid,))[0]
    check("FILE-001 落库 slx_file：AVATAR is_private=0、sha256 为空（未上传）、mime/size 与申请一致",
          row["is_private"] == 0 and row["sha256"] is None and row["mime"] == "image/png" and row["size"] == len(png),
          str(row))

    # ================================================================ 2. App 签名直传 PUT
    print("\n---- 2. App 签名直传（PUT /app/files/{id}/content）----")
    r = call("PUT", f"/app/files/{avatar_fid}/content", raw_body=png, headers={"Content-Type": "image/png"})
    check("PUT 无 expires/sig 返回 40002", r.get("code") == 40002, brief(r, 120))
    bad = dict(q)
    bad["sig"] = "0" * 64
    r = call("PUT", f"/app/files/{avatar_fid}/content?expires={bad['expires']}&sig={bad['sig']}",
             raw_body=png, headers={"Content-Type": "image/png"})
    check("PUT 伪造 sig 返回 40002", r.get("code") == 40002, brief(r, 120))
    exp_past = int(time.time()) - 5
    r = call("PUT", f"/app/files/{avatar_fid}/content?expires={exp_past}&sig={sign('PUT', avatar_fid, exp_past)}",
             raw_body=png, headers={"Content-Type": "image/png"})
    check("PUT 过期签名返回 40002", r.get("code") == 40002, brief(r, 120))
    r = call("PUT", f"/app/files/{avatar_fid}/content?expires={q['expires']}&sig={q['sig']}",
             raw_body=png, headers={"Content-Type": "image/jpeg"})
    check("PUT Content-Type 与申请不一致（image/jpeg）返回 40002", r.get("code") == 40002, brief(r, 140))

    # 声明大小不符：新开一张票声明 len+16，实际传 len
    r2 = app_call("POST", "/app/files/upload-url", {"purpose": "AVATAR", "contentType": "image/png",
                                                    "fileSize": len(png) + 16, "fileName": "EVD009-size-mismatch.png"}, tk)
    fid_sz = (r2.get("data") or {}).get("fileId")
    CREATED_FILE_IDS.append(fid_sz)
    q2 = q_of((r2.get("data") or {}).get("uploadUrl", ""))
    r = call("PUT", f"/app/files/{fid_sz}/content?expires={q2['expires']}&sig={q2['sig']}",
             raw_body=png, headers={"Content-Type": "image/png"})
    row = dbq("select sha256, oss_key from slx_file where id=%s", (fid_sz,))[0]
    import os
    check("PUT 实际字节少于声明返回 40002，未落盘且 sha256 仍为空",
          r.get("code") == 40002 and row["sha256"] is None and not os.path.exists(os.path.join(STORAGE_DIR, row["oss_key"])),
          brief(r, 140))
    # 实际超过声明
    r3 = app_call("POST", "/app/files/upload-url", {"purpose": "AVATAR", "contentType": "image/png",
                                                    "fileSize": 10, "fileName": "EVD009-size-over.png"}, tk)
    fid_over = (r3.get("data") or {}).get("fileId")
    CREATED_FILE_IDS.append(fid_over)
    q3 = q_of((r3.get("data") or {}).get("uploadUrl", ""))
    r = call("PUT", f"/app/files/{fid_over}/content?expires={q3['expires']}&sig={q3['sig']}",
             raw_body=png, headers={"Content-Type": "image/png"})
    check("PUT 实际字节超过声明返回 40002（流式截断，不落盘）", r.get("code") == 40002 and "超过声明" in str(r.get("msg", "")), brief(r, 140))

    # ================================================================ 3. complete
    print("\n---- 3. App FILE-002 确认上传（POST /app/files/{id}/complete）----")
    r = app_call("POST", f"/app/files/{avatar_fid}/complete", {"checksum": sha(png)}, tk)
    check("未 PUT 即 complete 返回 40002（文件尚未上传完成）", r.get("code") == 40002, brief(r, 120))

    r = call("PUT", f"/app/files/{avatar_fid}/content?expires={q['expires']}&sig={q['sig']}",
             raw_body=png, headers={"Content-Type": "image/png"})
    d = r.get("data") or {}
    check("PUT 合法签名直传成功：返回 size 与 sha256 与实际一致",
          r.get("code") == 200 and d.get("size") == len(png) and d.get("sha256") == sha(png), brief(r, 200))
    row = dbq("select sha256 from slx_file where id=%s", (avatar_fid,))[0]
    check("直传成功后 slx_file.sha256 已写入", row["sha256"] == sha(png), str(row))

    r = call("PUT", f"/app/files/{avatar_fid}/content?expires={q['expires']}&sig={q['sig']}",
             raw_body=png, headers={"Content-Type": "image/png"})
    check("已完成文件再次 PUT 返回 40901（不可覆盖）", r.get("code") == 40901, brief(r, 120))

    r = app_call("POST", f"/app/files/{avatar_fid}/complete", {"checksum": "abc"}, tk)
    check("complete checksum 格式非法返回 40001", r.get("code") == 40001, brief(r, 120))
    r = app_call("POST", f"/app/files/{avatar_fid}/complete", {"checksum": "f" * 64}, tk)
    check("complete checksum 不符返回 40002", r.get("code") == 40002, brief(r, 120))
    r = app_call("POST", f"/app/files/{avatar_fid}/complete", {"checksum": sha(png)}, tk)
    check("complete 正确 checksum 返回 READY", r.get("code") == 200 and (r.get("data") or {}).get("status") == "READY", brief(r, 160))
    r = app_call("POST", f"/app/files/{avatar_fid}/complete", None, tk)
    check("重复 complete 幂等返回 READY", r.get("code") == 200 and (r.get("data") or {}).get("status") == "READY", brief(r, 160))

    r = app_call("POST", "/app/files/999000111222333/complete", {}, tk)
    check("complete 不存在 fileId 返回 40401", r.get("code") == 40401, brief(r, 120))

    # ================================================================ 4. 读取与私有文件
    print("\n---- 4. App 文件读取与私有文件保护（GET /app/files/{id}/content）----")
    st, hd, body = http_raw("GET", f"/app/files/{avatar_fid}/content")
    check("公开文件（AVATAR）无签名直读 200 且字节一致",
          st == 200 and body == png and "image/png" in str(hd.get("Content-Type")), f"status={st} len={len(body)}")

    r = app_call("POST", "/app/files/upload-url", {"purpose": "STUDENT_CERT_FRONT", "contentType": "image/png",
                                                   "fileSize": len(png2), "fileName": "EVD009-cert.png"}, tk)
    cert_fid = (r.get("data") or {}).get("fileId")
    CREATED_FILE_IDS.append(cert_fid)
    qc = q_of((r.get("data") or {}).get("uploadUrl", ""))
    row = dbq("select is_private from slx_file where id=%s", (cert_fid,))[0]
    check("STUDENT_CERT_FRONT 落库 is_private=1（敏感用途）", row["is_private"] == 1, str(row))
    r = call("PUT", f"/app/files/{cert_fid}/content?expires={qc['expires']}&sig={qc['sig']}",
             raw_body=png2, headers={"Content-Type": "image/png"})
    check("私有证件签名 PUT 成功", r.get("code") == 200 and (r.get("data") or {}).get("sha256") == sha(png2), brief(r, 140))
    r = app_call("POST", f"/app/files/{cert_fid}/complete", {"checksum": sha(png2)}, tk)
    check("私有证件 complete READY", r.get("code") == 200 and (r.get("data") or {}).get("status") == "READY", brief(r, 120))

    r = call("GET", f"/app/files/{cert_fid}/content")
    check("私有文件无签名 GET 返回 40301", r.get("code") == 40301, brief(r, 120))
    exp_bad = str(int(time.time()) + 300)
    r = call("GET", f"/app/files/{cert_fid}/content?expires={exp_bad}&sig={'0' * 64}")
    check("私有文件伪造签名 GET 返回 40301", r.get("code") == 40301, brief(r, 120))
    exp_ok = str(int(time.time()) + 300)
    sig_ok = sign("GET", cert_fid, int(exp_ok))
    st, hd, body = http_raw("GET", f"/app/files/{cert_fid}/content?expires={exp_ok}&sig={sig_ok}")
    check("私有文件有效 GET 签名直读 200 且字节一致",
          st == 200 and body == png2, f"status={st} len={len(body)}")

    # 他人 complete：用管理员无关的新 App 用户
    phone_b = "138" + str(int(time.time()))[-8:]
    nb = login(phone_b)
    TEST_USERS.append(int(nb["user"]["userId"]))
    tkb = nb["tokens"]["accessToken"]
    r = app_call("POST", f"/app/files/{avatar_fid}/complete", {}, tkb)
    check("他人 fileId complete 返回 40401", r.get("code") == 40401, brief(r, 120))

    # ================================================================ 5. 业务 URL 解析
    print("\n---- 5. App 业务 URL 解析（头像 / 名师头像 / offer 凭证）----")
    r = app_call("PATCH", "/app/me", {"avatarFileId": avatar_fid}, tk)
    av = (r.get("data") or {}).get("avatarUrl")
    expect_avatar = f"{BASE}/app/files/{avatar_fid}/content"
    check("PATCH /app/me 绑定头像后返回 UserSummary.avatarUrl 为公开直读 URL",
          r.get("code") == 200 and av == expect_avatar, f"avatarUrl={av}")
    r = app_call("GET", "/app/me/summary", None, tk)
    av2 = ((r.get("data") or {}).get("user") or {}).get("avatarUrl")
    check("GET /app/me/summary user.avatarUrl 回显头像公开 URL", av2 == expect_avatar, f"avatarUrl={av2}")
    st, _, body = http_raw("GET", av2 or "")
    check("avatarUrl 直接 GET 200 且字节一致", st == 200 and body == png, f"status={st} len={len(body)}")

    dbex("update slx_app_user set avatar_file_id=%s where id=%s", (avatar_fid, T_CHEN))
    try:
        r = app_call("GET", "/app/teachers?keyword=%E9%99%88%E7%AB%8B&limit=10", None, tk)
        items = (r.get("data") or {}).get("items") or []
        titem = next((i for i in items if str(i.get("teacherId")) == str(T_CHEN)), None)
        check("GET /app/teachers 列表：陈立 avatarUrl 回显公开 URL",
              titem is not None and titem.get("avatarUrl") == expect_avatar,
              f"avatarUrl={titem.get('avatarUrl') if titem else None}")

        # 私有 offer 凭证
        r = app_call("POST", "/app/files/upload-url", {"purpose": "OFFER_PROOF", "contentType": "image/png",
                                                       "fileSize": len(png2), "fileName": "EVD009-offer.png"}, tk)
        off_fid = (r.get("data") or {}).get("fileId")
        CREATED_FILE_IDS.append(off_fid)
        qo = q_of((r.get("data") or {}).get("uploadUrl", ""))
        call("PUT", f"/app/files/{off_fid}/content?expires={qo['expires']}&sig={qo['sig']}", raw_body=png2,
             headers={"Content-Type": "image/png"})
        r = app_call("POST", f"/app/files/{off_fid}/complete", {"checksum": sha(png2)}, tk)
        check("OFFER_PROOF 上传 + complete READY", r.get("code") == 200 and (r.get("data") or {}).get("status") == "READY", brief(r, 120))
        dbex("update slx_offer_wall_item set proof_file_id=%s where id=%s", (off_fid, OFFER_1201))
        try:
            r = app_call("GET", f"/app/teachers/{T_CHEN}", None, tk)
            offers = (r.get("data") or {}).get("offers") or []
            oitem = next((o for o in offers if str(o.get("offerId")) == str(OFFER_1201)), None)
            img = oitem.get("imageUrl") if oitem else None
            check("GET /app/teachers/{陈立} offers[].imageUrl 为带 expires+sig 的签名 URL",
                  img is not None and f"/app/files/{off_fid}/content?" in img and "expires=" in img and "sig=" in img, str(img))
            st, _, body = http_raw("GET", img or "")
            check("offer 凭证签名 URL 直读 200 且字节一致", st == 200 and body == png2, f"status={st} len={len(body)}")
        finally:
            dbex("update slx_offer_wall_item set proof_file_id=null where id=%s", (OFFER_1201,))
    finally:
        dbex("update slx_app_user set avatar_file_id=null where id=%s", (T_CHEN,))

    # ================================================================ 6. 管理端上传凭证 + 直传
    print("\n---- 6. 管理端 FILE-UPLOAD-TOKEN（POST /shlx/files/upload-token）----")
    r = call("POST", "/shlx/files/upload-token", {"fileName": "x.png", "contentType": "image/png", "fileSize": 100},
             headers={"clientid": CLIENT_ID})
    check("管理端 upload-token 未登录被拒（401/40101）", r.get("code") in (401, 40101), brief(r, 120))
    r = admin_call("POST", "/shlx/files/upload-token", {"contentType": "image/png", "fileSize": 100})
    check("管理端 upload-token 缺 fileName 返回 40001", r.get("code") == 40001, brief(r, 120))
    r = admin_call("POST", "/shlx/files/upload-token", {"fileName": "a.exe", "contentType": "application/x-msdownload", "fileSize": 100})
    check("管理端 upload-token 类型不支持返回 70002", r.get("code") == 70002, brief(r, 140))
    r = admin_call("POST", "/shlx/files/upload-token", {"fileName": "big.mp4", "contentType": "video/mp4", "fileSize": 600000000})
    check("管理端 upload-token 超 500MB 返回 70001", r.get("code") == 70001, brief(r, 140))
    r = admin_call("POST", "/shlx/files/upload-token", {"fileName": "bad.png", "contentType": "image/png",
                                                        "fileSize": 100, "sha256": "xyz"})
    check("管理端 upload-token 非法 sha256 返回 40001", r.get("code") == 40001, brief(r, 120))

    r = admin_call("POST", "/shlx/files/upload-token", {"fileName": "EVD009-lecture-cover.png", "contentType": "image/png",
                                                         "fileSize": len(png3), "sha256": sha(png3), "bizType": "lecture"})
    d = r.get("data") or {}
    lec_fid = d.get("fileId")
    CREATED_FILE_IDS.append(lec_fid)
    ql = q_of(d.get("uploadUrl", ""))
    check("管理端 upload-token 合法返回 fileId/uploadUrl(含 &sha256=)/method=PUT/headers/expiresAt",
          r.get("code") == 200 and d.get("method") == "PUT" and "&sha256=" + sha(png3) in d.get("uploadUrl", "")
          and "/shlx/files/" in d.get("uploadUrl", "") and (d.get("headers") or {}).get("Content-Type") == "image/png"
          and d.get("expiresAt"), brief(d, 280))
    st, _, raw = http_raw("PUT", d.get("uploadUrl"), data=png3, headers={"Content-Type": "image/png"})
    r = json.loads(raw.decode())
    check("管理端 uploadUrl 直传成功：sha256 与声明一致",
          r.get("code") == 200 and (r.get("data") or {}).get("sha256") == sha(png3) and (r.get("data") or {}).get("size") == len(png3),
          brief(r, 180))

    # sha256 与声明不符
    r = admin_call("POST", "/shlx/files/upload-token", {"fileName": "EVD009-badsha.png", "contentType": "image/png",
                                                         "fileSize": len(png3), "sha256": "0" * 64, "bizType": "lecture"})
    d2 = r.get("data") or {}
    badsha_fid = d2.get("fileId")
    CREATED_FILE_IDS.append(badsha_fid)
    st, _, raw = http_raw("PUT", d2.get("uploadUrl"), data=png3, headers={"Content-Type": "image/png"})
    r = json.loads(raw.decode())
    row = dbq("select sha256, oss_key from slx_file where id=%s", (badsha_fid,))[0]
    import os
    check("管理端直传 sha256 与声明不符返回 40002 且不落盘",
          r.get("code") == 40002 and row["sha256"] is None and not os.path.exists(os.path.join(STORAGE_DIR, row["oss_key"])),
          brief(r, 140))

    # ================================================================ 7. 管理端预览 + 敏感访问日志 + 水印
    print("\n---- 7. 管理端 FILE-PREVIEW（GET /shlx/files/{id}/preview）----")
    r = admin_call("GET", "/shlx/files/999000111222333/preview")
    check("preview 不存在文件返回 40401", r.get("code") == 40401, brief(r, 120))
    r = admin_call("GET", f"/shlx/files/{badsha_fid}/preview")
    check("preview 未上传完成的文件返回 40002", r.get("code") == 40002, brief(r, 120))

    # 公开文件（讲座封面）：无需敏感令牌
    r = admin_call("GET", f"/shlx/files/{lec_fid}/preview")
    dp = r.get("data") or {}
    check("公开文件 preview 无需 X-Sensitive-Token 返回 200：isPrivate=false、previewUrl 带 expires/sig/wm、expiresInSeconds=300",
          r.get("code") == 200 and dp.get("isPrivate") is False and "/shlx/files/" in dp.get("previewUrl", "")
          and "wm=" in dp.get("previewUrl", "") and "expires=" in dp.get("previewUrl", "")
          and "sig=" in dp.get("previewUrl", "") and dp.get("expiresInSeconds") == 300
          and str(dp.get("watermarkText", "")).startswith("admin "), brief(dp, 300))
    st, hd, wm_body = http_raw("GET", dp.get("previewUrl"))
    check("公开文件 previewUrl 直读 200 图片带水印（字节与原始不同）",
          st == 200 and len(wm_body) > 0 and wm_body != png3 and "image/png" in str(hd.get("Content-Type")),
          f"status={st} orig={len(png3)} wm={len(wm_body)}")
    log_cnt_public = dbq("select count(*) c from slx_sensitive_access_log where biz_id=%s", (lec_fid,))[0]["c"]
    check("公开文件预览不写敏感访问日志", log_cnt_public == 0, f"cnt={log_cnt_public}")

    # 私有文件（管理端上传 isPrivate=true）
    r = admin_call("POST", "/shlx/files/upload-token", {"fileName": "EVD009-private-proof.png", "contentType": "image/png",
                                                         "fileSize": len(png2), "isPrivate": True, "bizType": "offer", "purpose": "OFFER_PROOF"})
    d3 = r.get("data") or {}
    priv_fid = d3.get("fileId")
    CREATED_FILE_IDS.append(priv_fid)
    st, _, raw = http_raw("PUT", d3.get("uploadUrl"), data=png2, headers={"Content-Type": "image/png"})
    check("管理端私有文件直传成功", json.loads(raw.decode()).get("code") == 200, raw[:120].decode("utf-8", "replace"))

    r = admin_call("GET", f"/shlx/files/{priv_fid}/preview")
    check("私有文件无 X-Sensitive-Token 返回 40103", r.get("code") == 40103, brief(r, 120))
    r = call("GET", f"/shlx/files/{priv_fid}/preview", token=ADMIN["token"],
             headers={"clientid": CLIENT_ID, "X-Sensitive-Token": "not-a-real-token"})
    check("私有文件错误 X-Sensitive-Token 返回 40103", r.get("code") == 40103, brief(r, 120))

    tok = "evd009tok" + str(int(time.time()))
    CREATED_REDIS_KEYS.append("000000:shlx:sensitive_token:" + tok)
    _redis(["SETEX", "000000:shlx:sensitive_token:" + tok, "600", str(admin_id)])
    r = call("GET", f"/shlx/files/{priv_fid}/preview", token=ADMIN["token"],
             headers={"clientid": CLIENT_ID, "X-Sensitive-Token": tok})
    dpp = r.get("data") or {}
    check("注入 redis 会话令牌后带 X-Sensitive-Token 返回 200：isPrivate=true、watermarkText=admin+时间、expiresInSeconds=300",
          r.get("code") == 200 and dpp.get("isPrivate") is True and dpp.get("expiresInSeconds") == 300
          and str(dpp.get("watermarkText", "")).startswith("admin ")
          and dpp.get("fileName") == "EVD009-private-proof.png" and dpp.get("mime") == "image/png"
          and f"/shlx/files/{priv_fid}/content?" in dpp.get("previewUrl", "") and dpp.get("expiresAt"),
          brief(dpp, 300))
    logs = dbq("select operator_id, scene, biz_type, biz_id, fields, reason, ip, create_by from slx_sensitive_access_log "
               "where id > %s and biz_id = %s", (LOG_MAX_ID[0], priv_fid))
    check("私有文件预览写 slx_sensitive_access_log：scene=FILE_PREVIEW、biz_type=slx_file、operator_id=create_by=admin、ip 非空",
          len(logs) == 1 and logs[0]["scene"] == "FILE_PREVIEW" and logs[0]["biz_type"] == "slx_file"
          and int(logs[0]["operator_id"]) == admin_id and int(logs[0]["create_by"]) == admin_id and logs[0]["ip"],
          str(logs[0]) if logs else "no log")
    st, hd, wm_body = http_raw("GET", dpp.get("previewUrl"))
    check("私有文件 previewUrl 直读 200 图片带水印（字节与原始不同且非空）",
          st == 200 and len(wm_body) > 0 and wm_body != png2, f"status={st} orig={len(png2)} wm={len(wm_body)}")
    tampered = dpp.get("previewUrl", "").replace("sig=" + q_of(dpp.get("previewUrl", "")).get("sig", "x"),
                                                  "sig=" + "0" * 64)
    r = call("GET", tampered)
    check("私有文件 previewUrl 篡改签名返回 40301", r.get("code") == 40301, brief(r, 120))

    # ================================================================ 8. 管理端上传 → App 业务回显
    print("\n---- 8. 管理端上传封面 → App /app/home 回显（lecture.cover_file_id / global_case.cover_file_id）----")
    expect_admin_url = f"{BASE}/app/files/{lec_fid}/content"  # AppFileUrlResolver 统一用 /app/files 公开直读路径
    dbex("update slx_lecture set cover_file_id=%s where id=%s", (lec_fid, LECTURE_ID))
    dbex("update slx_global_case set cover_file_id=%s where id=%s", (lec_fid, CASE_ID))
    try:
        r = app_call("GET", "/app/home", None, tk)
        blocks = {b.get("blockId"): b for b in ((r.get("data") or {}).get("blocks") or [])}
        lec_items = (blocks.get("lectures") or {}).get("items") or []
        litem = next((i for i in lec_items if str(i.get("lectureId")) == str(LECTURE_ID)), None)
        check("/app/home lectures[].coverUrl 回显管理端上传封面的 App 公开直读 URL",
              litem is not None and litem.get("coverUrl") == expect_admin_url,
              f"coverUrl={litem.get('coverUrl') if litem else None}")
        case_items = (blocks.get("recommended_cases") or {}).get("items") or []
        citem = next((i for i in case_items if str(i.get("caseId")) == str(CASE_ID)), None)
        check("/app/home recommended_cases[].coverUrl 回显管理端上传封面的 App 公开直读 URL",
              citem is not None and citem.get("coverUrl") == expect_admin_url,
              f"coverUrl={citem.get('coverUrl') if citem else None}")
        st, _, body = http_raw("GET", expect_admin_url)
        check("管理端上传的公开封面经 App 直读 URL 200 且字节一致（无需令牌）",
              st == 200 and body == png3, f"status={st} len={len(body)}")
    finally:
        dbex("update slx_lecture set cover_file_id=null where id=%s", (LECTURE_ID,))
        dbex("update slx_global_case set cover_file_id=null where id=%s", (CASE_ID,))
    r = app_call("GET", "/app/home", None, tk)
    blocks = {b.get("blockId"): b for b in ((r.get("data") or {}).get("blocks") or [])}
    litem = next((i for i in (blocks.get("lectures") or {}).get("items") or [] if str(i.get("lectureId")) == str(LECTURE_ID)), None)
    check("恢复 cover_file_id=null 后 /app/home coverUrl 回到 null", litem is not None and litem.get("coverUrl") is None,
          f"coverUrl={litem.get('coverUrl') if litem else None}")

    # ================================================================ 汇总
    print(f"\n== EVD-009 断言合计 {STEP[0]} 条，FAIL={len(FAILS)} ==")
    for f in FAILS:
        print("  FAILED:", f)


def _remove_file_row(row):
    dbex("delete from slx_file where id=%s", (row["id"],))
    try:
        import os
        p = os.path.join(STORAGE_DIR, row["oss_key"])
        if os.path.exists(p):
            os.remove(p)
    except Exception:
        pass


def cleanup():
    try:
        for fid in CREATED_FILE_IDS:
            if fid is None:
                continue
            rows = dbq("select id, oss_key from slx_file where id=%s", (int(fid),))
            for row in rows:
                _remove_file_row(row)
        dbex("delete from slx_file where file_name like 'EVD009%%'")
        dbex("delete from slx_sensitive_access_log where id > %s", (LOG_MAX_ID[0],))
        for k in CREATED_REDIS_KEYS:
            _redis(["DEL", k])
        dbex("update slx_lecture set cover_file_id=null where id=%s", (LECTURE_ID,))
        dbex("update slx_global_case set cover_file_id=null where id=%s", (CASE_ID,))
        dbex("update slx_offer_wall_item set proof_file_id=null where id=%s", (OFFER_1201,))
        dbex("update slx_app_user set avatar_file_id=null where id=%s", (T_CHEN,))
        for t_uid in TEST_USERS:
            dbex("delete from slx_app_user where id=%s", (t_uid,))
        print("\n---- 清理后数据库基线复核 ----")
        print("slx_file 剩余:", dbq("select count(*) c from slx_file")[0]["c"])
        print("slx_sensitive_access_log 剩余:", dbq("select count(*) c from slx_sensitive_access_log")[0]["c"])
        print("slx_lecture cover_file_id:", dbq("select cover_file_id from slx_lecture where id=%s", (LECTURE_ID,))[0]["cover_file_id"])
        print("slx_global_case cover_file_id:", dbq("select cover_file_id from slx_global_case where id=%s", (CASE_ID,))[0]["cover_file_id"])
        print("offer 1201 proof_file_id:", dbq("select proof_file_id from slx_offer_wall_item where id=%s", (OFFER_1201,))[0]["proof_file_id"])
        print("teacher 陈立 avatar_file_id:", dbq("select avatar_file_id from slx_app_user where id=%s", (T_CHEN,))[0]["avatar_file_id"])
    except Exception as e:
        print("cleanup error:", e)


if __name__ == "__main__":
    try:
        main()
    finally:
        cleanup()
    sys.exit(1 if FAILS else 0)