#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""EVD-010：闪留学 App 内容消费闭环（服务方案 PLAN-001/002、科研讲座 LECTURE-001..003、
全球案例 CASE-001..003、招生项目 PROGRAM-001..003，共 11 个 op）全链路 HTTP 验证脚本。

运行：PYTHONPATH=/tmp/pylib python3 verify_content_library_s7.py http://127.0.0.1:8086
覆盖：
  1) 服务方案：管理端新建（AU/MASTER、US/BACHELOR 两份）→ 草稿对 App 不可见 → 发布后 App PLAN-001 列表/筛选/分页、
     PLAN-002 详情（audience/services/priceRange/includedServices/intro/audienceDetail）→ 下线后列表不可见且详情 404
  2) 科研讲座：LECTURE-001 列表（种子 1 条）；LECTURE-002 详情（相关院校 2、相关老师 1、recommendations、
     playbackType=RECORDED、streamUrl=null、viewCount+1 且 DB play_count+1）；LECTURE-003 进度保存（未登录 401、
     缺参/负数/非整数/超时长 400、upsert 幂等、completed 默认与显式值、已登录详情 progressSeconds 回显）；
     管理端发布第二场讲座后列表 total=2 且详情 recommendations 含新讲座
  3) 全球案例：CASE-001 列表/筛选（keyword、stage、country、majorDirection，apply_info_json/background_info_json 口径）；
     CASE-002 详情（author=TeacherSummary、applicationIntention/background、liked/followed、relatedCases）；
     CASE-003 点赞/取消点赞（未登录 401、缺参/非法 400、不存在 404、幂等、like_count 同步增减、与关注老师联动 followed）
  4) 招生项目：PROGRAM-001 列表/筛选（keyword、stage、country、universityRank=20/15/top100/非法 400）/分页；
     PROGRAM-002 详情（Money 金额字符串 USD、acceptanceRate=admission_rate_max、serviceQrAvailable 随机构二维码变化）；
     PROGRAM-003 客服二维码（未配置 404 → 管理端上传二维码并绑定机构 → 200 且二维码可直读字节一致 →
     机构停用/未配置时回退全局客服配置 slx_customer_service_config → 机构配置优先）
结尾清理：恢复 case 1651/1652 JSON 与 like_count、lecture play_count、删除测试进度/互动/关注/测试用户/服务方案/讲座及
content_version/机构二维码绑定与全局客服配置/上传的 slx_file 与磁盘文件，复核 DB 基线。
"""
import base64
import hashlib
import json
import os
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
TENANT = "000000"
CLIENT_ID = "e5cd7e4891bf95d1d19206ce24a7b32e"
REQ_PUB = ("MFwwDQYJKoZIhvcNAQEBBQADSwAwSAJBAKoR8mX0rGKLqzcWmOzbfj64K8ZIgOdHnzkXSOVOZbFu/TJhZ7rFAN"
           "+eaGkl3C4buccQd/EjEsj9ir7ijT7h96MCAwEAAQ==")
BACKEND_DIR = "/Users/wanzichanpinjingli/Desktop/shanliuxue_v2.0/shanliuxue-admin/backend"
STORAGE_DIR = BACKEND_DIR + "/data/shlx-files"

LECTURE_ID = 9000000000000001801
CASE_1 = 9000000000000001651
CASE_2 = 9000000000000001652
U_MELB = "9000000000000000101"
U_SYD = "9000000000000000102"
T_CHEN = "9000000000000000201"
PROJECT_1 = "9000000000000002001"
PROJECT_2 = "9000000000000002002"
INSTITUTION = 9000000000000002101
SEED_LECTURE_PLAY = 128
CASE_1_LIKES = 12

FAILS = []
STEP = [0]
ADMIN = {"token": None}
TEST_USERS = []
CREATED_PLANS = []
CREATED_LECTURES = []
CREATED_FILES = []
CREATED_CONFIG_IDS = []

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


def http_raw(method, url_or_path, data=None, headers=None):
    url = url_or_path if url_or_path.startswith("http") else BASE + url_or_path
    req = urllib.request.Request(url, data=data, method=method)
    for k, v in (headers or {}).items():
        req.add_header(k, v)
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            return resp.status, resp.headers, resp.read()
    except urllib.error.HTTPError as e:
        return e.code, e.headers, e.read()


def call(method, path, body=None, token=None, headers=None, raw_body=None):
    data = raw_body if raw_body is not None else (None if body is None else json.dumps(body, ensure_ascii=False).encode("utf-8"))
    hd = {"Content-Type": "application/json"}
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
    s = json.dumps(v, ensure_ascii=False, default=str)
    return s if len(s) <= n else s[:n] + "…"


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
    return call("POST", "/auth/login", raw_body=body.encode(), headers={"encrypt-key": enc_key, "clientid": CLIENT_ID})


def login(phone):
    r = call("POST", "/app/auth/sms-codes", {"phone": phone, "scene": "LOGIN"})
    assert r.get("code") in (200, 42901), r
    r = call("POST", "/app/auth/sms-login", {"phone": phone, "code": "123456",
                                              "agreementVersionIds": ["9000000000000000001", "9000000000000000002"]})
    assert r.get("code") == 200, r
    return r["data"]


def admin_call(method, path, body=None):
    return call(method, path, body=body, token=ADMIN["token"], headers={"clientid": CLIENT_ID})


def app_guest(method, path):
    return call(method, path, headers={"clientid": CLIENT_ID})


def app_call(method, path, body=None, token=None):
    return call(method, path, body=body, token=token, headers={"clientid": CLIENT_ID})


def case_by_id(items, case_id):
    for it in items or []:
        if it.get("caseId") == str(case_id):
            return it
    return None


def main():
    print(f"== EVD-010 App 内容消费闭环自验 BASE={BASE} ==")
    print("基线: service_plan=", dbq("select count(*) c from slx_service_plan")[0]["c"],
          "lecture=", dbq("select count(*) c from slx_lecture")[0]["c"],
          "global_case=", dbq("select count(*) c from slx_global_case")[0]["c"],
          "enrollment_project=", dbq("select count(*) c from slx_enrollment_project")[0]["c"],
          "institution=", dbq("select count(*) c from slx_institution")[0]["c"])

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
    print("管理端 admin 登录成功")

    # ================================================================ 1. 服务方案 PLAN-001/002
    print("\n---- 1. 服务方案 PLAN-001 / PLAN-002（管理端发布 → App 可见 → 下线不可见）----")
    r = app_guest("GET", "/app/service-plans")
    check("PLAN-001 基线（无已发布方案）：游客访问 200，total=0 items=[]",
          r.get("code") == 200 and r["data"]["total"] == 0 and r["data"]["items"] == [], brief(r.get("data"), 160))
    r = app_guest("GET", "/app/service-plans/999999999")
    check("PLAN-002 不存在方案返回 404", r.get("code") == 404, brief(r, 120))
    r = app_guest("GET", "/app/service-plans/abc")
    check("PLAN-002 非法 planId 返回 404", r.get("code") == 404, brief(r, 120))

    body_a = {"name": "EVD010-英澳硕士直通计划（示例）", "countryCode": "AU", "applyStage": "MASTER",
              "targetAudience": "大三/大四在读及毕业生", "includedServices": ["选校定位", "文书精修", "网申递交"],
              "priceMin": "19800", "priceMax": "39800", "priceUnit": "元",
              "introRich": "含 6 所院校申请与文书服务（示例）", "sort": -5}
    body_b = {"name": "EVD010-美本早规划计划（示例）", "countryCode": "US", "applyStage": "BACHELOR",
              "targetAudience": "高一至高三学生", "includedServices": ["选校定位", "背景提升"],
              "priceMin": "9800", "priceUnit": "元", "introRich": "美本早规划服务（示例）", "sort": -4}
    r = admin_call("POST", "/shlx/service-plans", body_a)
    da = r.get("data") or {}
    plan_a = da.get("id")
    if plan_a:
        CREATED_PLANS.append(int(plan_a))
    check("管理端 SERVICE-PLAN-CREATE 方案A 新建成功（draft）", r.get("code") == 200 and plan_a and da.get("status") == "draft", brief(da, 140))
    r = admin_call("POST", "/shlx/service-plans", body_b)
    db_ = r.get("data") or {}
    plan_b = db_.get("id")
    if plan_b:
        CREATED_PLANS.append(int(plan_b))
    check("管理端 SERVICE-PLAN-CREATE 方案B 新建成功（draft）", r.get("code") == 200 and plan_b and db_.get("status") == "draft", brief(db_, 140))

    r = app_guest("GET", "/app/service-plans")
    check("PLAN-001 草稿态对 App 不可见（total=0）", r.get("code") == 200 and r["data"]["total"] == 0, brief(r.get("data"), 120))

    r = admin_call("POST", f"/shlx/service-plans/{plan_a}/publish", {"expectedUpdatedAt": da.get("updatedAt"), "remark": "EVD010 发布A"})
    check("管理端 SERVICE-PLAN-PUBLISH 方案A 发布成功", r.get("code") == 200 and (r.get("data") or {}).get("status") == "published", brief(r, 140))

    r = app_guest("GET", "/app/service-plans")
    items = (r.get("data") or {}).get("items") or []
    check("PLAN-001 发布 A 后列表 total=1、hasMore=false、nextCursor=null、total 字段=1",
          r.get("code") == 200 and r["data"]["total"] == 1 and r["data"]["hasMore"] is False
          and r["data"]["nextCursor"] is None and len(items) == 1, brief(r.get("data"), 200))
    it = items[0] if items else {}
    check("PLAN-001 列表项字段：planId/name/audience/services 3 项/priceRange=19800-39800 元/country=AU/stage=MASTER",
          it.get("planId") == str(plan_a) and it.get("name") == body_a["name"] and it.get("audience") == body_a["targetAudience"]
          and it.get("services") == body_a["includedServices"] and it.get("priceRange") == "19800-39800 元"
          and it.get("country") == "AU" and it.get("stage") == "MASTER", brief(it, 300))

    r = app_guest("GET", f"/app/service-plans/{plan_a}")
    d = r.get("data") or {}
    check("PLAN-002 详情字段齐全：planId/name/audience/services/priceRange/country/stage/intro/includedServices/audienceDetail",
          r.get("code") == 200 and d.get("planId") == str(plan_a) and d.get("name") == body_a["name"]
          and d.get("audience") == body_a["targetAudience"] and d.get("services") == body_a["includedServices"]
          and d.get("includedServices") == body_a["includedServices"] and d.get("priceRange") == "19800-39800 元"
          and d.get("country") == "AU" and d.get("stage") == "MASTER" and d.get("intro") == body_a["introRich"]
          and d.get("audienceDetail") == body_a["targetAudience"], brief(d, 360))

    r = admin_call("POST", f"/shlx/service-plans/{plan_b}/publish", {"expectedUpdatedAt": db_.get("updatedAt"), "remark": "EVD010 发布B"})
    check("管理端 SERVICE-PLAN-PUBLISH 方案B 发布成功", r.get("code") == 200 and (r.get("data") or {}).get("status") == "published", brief(r, 120))

    r = app_guest("GET", "/app/service-plans")
    items = (r.get("data") or {}).get("items") or []
    check("PLAN-001 两条已发布：按 sort 升序 A(-5) 在前 B(-4) 在后，total=2；仅下限 9800 → priceRange=9800起 元",
          r.get("code") == 200 and r["data"]["total"] == 2 and len(items) == 2
          and items[0].get("planId") == str(plan_a) and items[1].get("planId") == str(plan_b)
          and items[1].get("priceRange") == "9800起 元", brief(items, 320))

    r = app_guest("GET", "/app/service-plans?country=AU")
    d = r.get("data") or {}
    check("PLAN-001 筛选 country=AU 命中 1 条 A", r.get("code") == 200 and d.get("total") == 1 and (d.get("items") or [{}])[0].get("planId") == str(plan_a), brief(d, 160))
    r = app_guest("GET", "/app/service-plans?country=US")
    d = r.get("data") or {}
    check("PLAN-001 筛选 country=US 命中 1 条 B", r.get("code") == 200 and d.get("total") == 1 and (d.get("items") or [{}])[0].get("planId") == str(plan_b), brief(d, 160))
    r = app_guest("GET", "/app/service-plans?stage=master")
    d = r.get("data") or {}
    check("PLAN-001 筛选 stage=master（大小写不敏感）命中 1 条 A", r.get("code") == 200 and d.get("total") == 1 and (d.get("items") or [{}])[0].get("planId") == str(plan_a), brief(d, 160))
    r = app_guest("GET", "/app/service-plans?country=AU&stage=BACHELOR")
    d = r.get("data") or {}
    check("PLAN-001 组合筛选 country=AU&stage=BACHELOR 命中 0 条", r.get("code") == 200 and d.get("total") == 0, brief(d, 120))
    r = app_guest("GET", "/app/service-plans?limit=1")
    d = r.get("data") or {}
    check("PLAN-001 分页 limit=1：hasMore=true、nextCursor=1、items=1（A）",
          r.get("code") == 200 and d.get("hasMore") is True and d.get("nextCursor") == "1" and len(d.get("items") or []) == 1
          and d["items"][0].get("planId") == str(plan_a), brief(d, 200))
    r = app_guest("GET", "/app/service-plans?limit=1&cursor=1")
    d = r.get("data") or {}
    check("PLAN-001 分页 cursor=1&limit=1：hasMore=false、items=1（B）",
          r.get("code") == 200 and d.get("hasMore") is False and d.get("nextCursor") is None and len(d.get("items") or []) == 1
          and d["items"][0].get("planId") == str(plan_b), brief(d, 200))

    # 下线后 App 不可见
    ra = admin_call("GET", f"/shlx/service-plans/{plan_a}")
    rb = admin_call("GET", f"/shlx/service-plans/{plan_b}")
    r = admin_call("POST", f"/shlx/service-plans/{plan_a}/offline", {"expectedUpdatedAt": (ra.get("data") or {}).get("updatedAt"), "remark": "EVD010 下线A"})
    check("管理端 SERVICE-PLAN-OFFLINE 方案A 下线成功", r.get("code") == 200 and (r.get("data") or {}).get("status") == "offline", brief(r, 120))
    r = admin_call("POST", f"/shlx/service-plans/{plan_b}/offline", {"expectedUpdatedAt": (rb.get("data") or {}).get("updatedAt"), "remark": "EVD010 下线B"})
    check("管理端 SERVICE-PLAN-OFFLINE 方案B 下线成功", r.get("code") == 200 and (r.get("data") or {}).get("status") == "offline", brief(r, 120))
    r = app_guest("GET", "/app/service-plans")
    check("PLAN-001 全部下线后 App 列表 total=0", r.get("code") == 200 and (r.get("data") or {}).get("total") == 0, brief(r.get("data"), 120))
    r = app_guest("GET", f"/app/service-plans/{plan_a}")
    check("PLAN-002 已下线方案详情返回 404", r.get("code") == 404, brief(r, 120))

    # ================================================================ 2. 科研讲座 LECTURE-001/002/003
    print("\n---- 2. 科研讲座 LECTURE-001 / LECTURE-002 / LECTURE-003 ----")
    r = app_guest("GET", "/app/lectures")
    d = r.get("data") or {}
    items = d.get("items") or []
    check("LECTURE-001 种子讲座列表：total=1、lectureId=1801、title=澳洲八大申请全解析、durationSeconds=3600、viewCount=128、coverUrl=null、publishedAt 非空",
          r.get("code") == 200 and d.get("total") == 1 and len(items) == 1 and items[0].get("lectureId") == str(LECTURE_ID)
          and items[0].get("title") == "澳洲八大申请全解析" and items[0].get("durationSeconds") == 3600
          and items[0].get("viewCount") == 128 and items[0].get("coverUrl") is None and bool(items[0].get("publishedAt")),
          brief(items, 320))

    r = app_guest("GET", f"/app/lectures/{LECTURE_ID}")
    d = r.get("data") or {}
    ru = d.get("relatedUniversities") or []
    rt = d.get("relatedTeachers") or []
    check("LECTURE-002 游客详情基础字段：title/coverUrl=null/durationSeconds=3600/intro=示例文案/playbackType=RECORDED/streamUrl=null/progressSeconds=0",
          r.get("code") == 200 and d.get("lectureId") == str(LECTURE_ID) and d.get("title") == "澳洲八大申请全解析"
          and d.get("coverUrl") is None and d.get("durationSeconds") == 3600
          and d.get("intro") == "院校特点、专业选择与申请时间线（示例数据）" and d.get("playbackType") == "RECORDED"
          and d.get("streamUrl") is None and d.get("progressSeconds") == 0, brief({k: d.get(k) for k in ("lectureId", "intro", "playbackType", "streamUrl", "progressSeconds")}, 300))
    check("LECTURE-002 详情访问 viewCount=129 且 DB play_count=129（浏览计数 +1）",
          d.get("viewCount") == 129 and dbq("select play_count from slx_lecture where id=%s", (LECTURE_ID,))[0]["play_count"] == 129,
          f"viewCount={d.get('viewCount')}")
    check("LECTURE-002 relatedUniversities：2 所（墨尔本大学 101 / 悉尼大学 102），含 UniversitySummary 字段",
          len(ru) == 2 and ru[0].get("universityId") == U_MELB and ru[0].get("nameZh") == "墨尔本大学"
          and ru[0].get("country") == "AU" and ru[0].get("worldRank") == 13 and ru[0].get("worldRankSource") == "QS"
          and ru[1].get("universityId") == U_SYD and ru[1].get("nameZh") == "悉尼大学", brief(ru, 300))
    check("LECTURE-002 relatedTeachers：1 位（陈立 0201，verified=true，followerCount 为数字），recommendations=[]",
          len(rt) == 1 and rt[0].get("teacherId") == T_CHEN and rt[0].get("name") == "陈立" and rt[0].get("verified") is True
          and isinstance(rt[0].get("followerCount"), int) and d.get("recommendations") == [], brief(rt, 260))

    r = app_guest("GET", "/app/lectures/999999999")
    check("LECTURE-002 不存在讲座返回 404", r.get("code") == 404, brief(r, 120))
    r = app_guest("GET", "/app/lectures/abc")
    check("LECTURE-002 非法 lectureId 返回 404", r.get("code") == 404, brief(r, 120))

    r = app_call("PUT", f"/app/lectures/{LECTURE_ID}/progress", {"positionSeconds": 120})
    check("LECTURE-003 未登录保存进度返回 401", r.get("code") == 401, brief(r, 120))
    r = app_call("PUT", f"/app/lectures/{LECTURE_ID}/progress", {}, token=tk)
    check("LECTURE-003 缺 positionSeconds 返回 400", r.get("code") == 400, brief(r, 120))
    r = app_call("PUT", f"/app/lectures/{LECTURE_ID}/progress", {"positionSeconds": -1}, token=tk)
    check("LECTURE-003 positionSeconds=-1 返回 400", r.get("code") == 400, brief(r, 120))
    r = app_call("PUT", f"/app/lectures/{LECTURE_ID}/progress", {"positionSeconds": "abc"}, token=tk)
    check("LECTURE-003 positionSeconds 非整数返回 400", r.get("code") == 400, brief(r, 120))
    r = app_call("PUT", f"/app/lectures/{LECTURE_ID}/progress", {"positionSeconds": 3601}, token=tk)
    check("LECTURE-003 positionSeconds 超过讲座时长（3601 > 3600）返回 400", r.get("code") == 400, brief(r, 140))
    r = app_call("PUT", "/app/lectures/999999999/progress", {"positionSeconds": 10}, token=tk)
    check("LECTURE-003 不存在讲座返回 404", r.get("code") == 404, brief(r, 120))

    r = app_call("PUT", f"/app/lectures/{LECTURE_ID}/progress", {"positionSeconds": 120}, token=tk)
    row = dbq("select position_seconds, completed, user_id, lecture_id from slx_app_lecture_progress where lecture_id=%s", (LECTURE_ID,))
    check("LECTURE-003 首次保存 120 成功（success=true/message）：DB 落 1 行 position=120 completed=0（未传 completed 且未看完 → 0）",
          r.get("code") == 200 and (r.get("data") or {}).get("success") is True and bool((r.get("data") or {}).get("message"))
          and len(row) == 1 and row[0]["position_seconds"] == 120 and row[0]["completed"] == 0 and row[0]["user_id"] == uid,
          brief(r.get("data"), 160))
    r = app_call("PUT", f"/app/lectures/{LECTURE_ID}/progress", {"positionSeconds": 120}, token=tk)
    row = dbq("select count(*) c from slx_app_lecture_progress where lecture_id=%s and user_id=%s", (LECTURE_ID, uid))
    check("LECTURE-003 重复保存同一进度幂等（仍 1 行；200）", r.get("code") == 200 and row[0]["c"] == 1, brief(r, 120))
    r = app_call("PUT", f"/app/lectures/{LECTURE_ID}/progress", {"positionSeconds": 3600, "completed": True}, token=tk)
    row = dbq("select position_seconds, completed from slx_app_lecture_progress where lecture_id=%s and user_id=%s", (LECTURE_ID, uid))
    check("LECTURE-003 看完整（position=3600 completed=true）：upsert 同一行 position=3600 completed=1",
          r.get("code") == 200 and len(row) == 1 and row[0]["position_seconds"] == 3600 and row[0]["completed"] == 1,
          brief(row, 160))
    r = app_call("PUT", f"/app/lectures/{LECTURE_ID}/progress", {"positionSeconds": 1800, "completed": False}, token=tk)
    row = dbq("select position_seconds, completed, last_played_at from slx_app_lecture_progress where lecture_id=%s and user_id=%s", (LECTURE_ID, uid))
    check("LECTURE-003 回退到 1800 completed=false：同一行更新为 1800/0 且 last_played_at 非空",
          r.get("code") == 200 and len(row) == 1 and row[0]["position_seconds"] == 1800 and row[0]["completed"] == 0
          and row[0]["last_played_at"] is not None, brief(row, 180))

    r = app_call("GET", f"/app/lectures/{LECTURE_ID}", token=tk)
    d = r.get("data") or {}
    check("LECTURE-002 已登录详情回显本人进度 progressSeconds=1800 且 viewCount=130",
          r.get("code") == 200 and d.get("progressSeconds") == 1800 and d.get("viewCount") == 130, brief({k: d.get(k) for k in ("progressSeconds", "viewCount")}, 120))

    # 管理端发布第二场讲座 → 列表 total=2 / recommendations
    lec_body = {"title": "EVD010-澳洲硕士申请讲座（示例）", "durationSeconds": 2700, "playCount": 15,
                "introRich": "院校特点、专业选择与申请时间线（示例）", "universityIds": [int(U_MELB)],
                "teacherIds": [int(T_CHEN)], "sort": 2}
    r = admin_call("POST", "/shlx/lectures", lec_body)
    dl = r.get("data") or {}
    lec_new = dl.get("id")
    if lec_new:
        CREATED_LECTURES.append(int(lec_new))
    check("管理端 LECTURE-CREATE 新建第二场讲座（draft）", r.get("code") == 200 and lec_new and dl.get("status") == "draft", brief(dl, 140))
    r = admin_call("POST", f"/shlx/lectures/{lec_new}/publish", {"expectedUpdatedAt": dl.get("updatedAt"), "remark": "EVD010"})
    check("管理端 LECTURE-PUBLISH 第二场讲座发布成功", r.get("code") == 200 and (r.get("data") or {}).get("status") == "published", brief(r, 120))

    r = app_guest("GET", "/app/lectures")
    d = r.get("data") or {}
    items = d.get("items") or []
    check("LECTURE-001 发布第二场后列表 total=2、sort 升序（种子 sort=1 → EVD010 sort=2）",
          r.get("code") == 200 and d.get("total") == 2 and len(items) == 2
          and items[0].get("lectureId") == str(LECTURE_ID) and items[1].get("lectureId") == str(lec_new), brief(items, 240))
    r = app_call("GET", f"/app/lectures/{LECTURE_ID}", token=tk)
    d = r.get("data") or {}
    recs = d.get("recommendations") or []
    check("LECTURE-002 recommendations 含其他已发布讲座（第二场），不含自身",
          len(recs) == 1 and recs[0].get("lectureId") == str(lec_new) and recs[0].get("title") == lec_body["title"], brief(recs, 200))

    # ================================================================ 3. 全球案例 CASE-001/002/003
    print("\n---- 3. 全球案例 CASE-001 / CASE-002 / CASE-003 ----")
    r = app_guest("GET", "/app/cases")
    d = r.get("data") or {}
    items = d.get("items") or []
    c1 = case_by_id(items, CASE_1) or {}
    c2 = case_by_id(items, CASE_2) or {}
    check("CASE-001 基线列表 total=2，含 1651/1652 两篇已发布案例",
          r.get("code") == 200 and d.get("total") == 2 and len(items) == 2 and bool(c1) and bool(c2), brief(items, 200))
    check("CASE-001 1651 列表项：title/tags 2 项/likeCount=12/gpa=null/ielts=null/authorName=陈立/authorCertified=true",
          c1.get("title") == "双非背景获录墨尔本大学教育学硕士" and c1.get("tags") == ["澳洲留学", "教育学"]
          and c1.get("likeCount") == 12 and c1.get("gpa") is None and c1.get("ielts") is None
          and c1.get("admissionUniversityName") is None and c1.get("admissionStage") is None
          and c1.get("authorName") == "陈立" and c1.get("authorCertified") is True, brief(c1, 300))
    check("CASE-001 1652 列表项：authorName=周岚/authorCertified=true/likeCount=8",
          c2.get("authorName") == "周岚" and c2.get("authorCertified") is True and c2.get("likeCount") == 8, brief(c2, 200))

    r = app_guest("GET", "/app/cases?keyword=" + urllib.parse.quote("墨尔本"))
    d = r.get("data") or {}
    check("CASE-001 keyword=墨尔本 命中 1 条（1651）", r.get("code") == 200 and d.get("total") == 1
          and (d.get("items") or [{}])[0].get("caseId") == str(CASE_1), brief(d, 160))
    r = app_guest("GET", "/app/cases?keyword=" + urllib.parse.quote("不存在的关键词xyz"))
    d = r.get("data") or {}
    check("CASE-001 keyword 无命中 total=0", r.get("code") == 200 and d.get("total") == 0, brief(d, 120))

    # 临时写入 apply_info_json / background_info_json（测试筛选与展示字段口径；结尾恢复为 NULL）
    dbex("update slx_global_case set apply_info_json=%s, background_info_json=%s where id=%s",
         (json.dumps({"applyStage": "master", "targetCountries": ["AU"], "targetMajor": "教育学", "universityName": "墨尔本大学"}, ensure_ascii=False),
          json.dumps({"gpa": "3.4/4", "ielts": "7.0"}, ensure_ascii=False), CASE_1))
    dbex("update slx_global_case set apply_info_json=%s, background_info_json=%s where id=%s",
         (json.dumps({"applyStage": "master", "targetCountries": ["HK"], "targetMajor": "计算机", "universityName": "香港大学"}, ensure_ascii=False),
          json.dumps({"gpa": "85/100", "ielts": "6.5"}, ensure_ascii=False), CASE_2))

    r = app_guest("GET", "/app/cases?stage=master")
    check("CASE-001 stage=master 命中 2 条（applyStage 口径）", r.get("code") == 200 and (r.get("data") or {}).get("total") == 2, brief(r.get("data"), 120))
    r = app_guest("GET", "/app/cases?stage=bachelor")
    check("CASE-001 stage=bachelor 命中 0 条", r.get("code") == 200 and (r.get("data") or {}).get("total") == 0, brief(r.get("data"), 120))
    r = app_guest("GET", "/app/cases?country=AU")
    d = r.get("data") or {}
    check("CASE-001 country=AU 命中 1 条（1651，targetCountries 数组包含）",
          r.get("code") == 200 and d.get("total") == 1 and (d.get("items") or [{}])[0].get("caseId") == str(CASE_1), brief(d, 160))
    r = app_guest("GET", "/app/cases?country=HK")
    d = r.get("data") or {}
    check("CASE-001 country=HK 命中 1 条（1652）",
          r.get("code") == 200 and d.get("total") == 1 and (d.get("items") or [{}])[0].get("caseId") == str(CASE_2), brief(d, 160))
    r = app_guest("GET", "/app/cases?majorDirection=" + urllib.parse.quote("计算机"))
    d = r.get("data") or {}
    check("CASE-001 majorDirection=计算机 命中 1 条（1652 tag_codes 包含）",
          r.get("code") == 200 and d.get("total") == 1 and (d.get("items") or [{}])[0].get("caseId") == str(CASE_2), brief(d, 160))
    r = app_guest("GET", "/app/cases?majorDirection=" + urllib.parse.quote("教育学"))
    d = r.get("data") or {}
    check("CASE-001 majorDirection=教育学 命中 1 条（1651）",
          r.get("code") == 200 and d.get("total") == 1 and (d.get("items") or [{}])[0].get("caseId") == str(CASE_1), brief(d, 160))
    r = app_guest("GET", "/app/cases?stage=master&country=HK&majorDirection=" + urllib.parse.quote("计算机"))
    d = r.get("data") or {}
    check("CASE-001 组合筛选 stage=master&country=HK&majorDirection=计算机 命中 1652",
          r.get("code") == 200 and d.get("total") == 1 and (d.get("items") or [{}])[0].get("caseId") == str(CASE_2), brief(d, 160))

    r = app_guest("GET", "/app/cases?keyword=" + urllib.parse.quote("墨尔本"))
    it = ((r.get("data") or {}).get("items") or [{}])[0]
    check("CASE-001 写入 JSON 后 1651 卡片展示 gpa=3.4/4、ielts=7.0、admissionUniversityName=墨尔本大学、admissionStage=master",
          it.get("gpa") == "3.4/4" and it.get("ielts") == "7.0" and it.get("admissionUniversityName") == "墨尔本大学"
          and it.get("admissionStage") == "master", brief(it, 300))

    r = app_guest("GET", f"/app/cases/{CASE_1}")
    d = r.get("data") or {}
    author = d.get("author") or {}
    related = d.get("relatedCases") or []
    check("CASE-002 游客详情基础字段：caseId/title/tags/likeCount=12/gpa=3.4/4/ielts=7.0/admissionUniversityName=墨尔本大学/admissionStage=master/authorName=陈立/authorCertified=true",
          r.get("code") == 200 and d.get("caseId") == str(CASE_1) and d.get("title") == "双非背景获录墨尔本大学教育学硕士"
          and d.get("tags") == ["澳洲留学", "教育学"] and d.get("likeCount") == 12 and d.get("gpa") == "3.4/4" and d.get("ielts") == "7.0"
          and d.get("admissionUniversityName") == "墨尔本大学" and d.get("admissionStage") == "master"
          and d.get("authorName") == "陈立" and d.get("authorCertified") is True, brief(d, 320))
    check("CASE-002 author=TeacherSummary（teacherId=0201 陈立 verified=true）+ story/analysis 文本",
          author.get("teacherId") == T_CHEN and author.get("name") == "陈立" and author.get("verified") is True
          and d.get("story") == "从选校定位到文书打磨的完整申请经历（示例数据）"
          and d.get("analysis") == "背景提升与时间规划要点（示例数据）", brief(author, 240))
    check("CASE-002 applicationIntention / background 原样回显 JSON 对象",
          d.get("applicationIntention") == {"applyStage": "master", "targetCountries": ["AU"], "targetMajor": "教育学", "universityName": "墨尔本大学"}
          and d.get("background") == {"gpa": "3.4/4", "ielts": "7.0"}, brief({"ai": d.get("applicationIntention"), "bg": d.get("background")}, 300))
    check("CASE-002 游客：liked=false、followed=false；relatedCases=1 条（1652）",
          d.get("liked") is False and d.get("followed") is False and len(related) == 1 and related[0].get("caseId") == str(CASE_2),
          brief({"liked": d.get("liked"), "followed": d.get("followed"), "related": related}, 260))

    r = app_guest("GET", "/app/cases/999999999")
    check("CASE-002 不存在案例返回 404", r.get("code") == 404, brief(r, 120))
    r = app_guest("GET", "/app/cases/abc")
    check("CASE-002 非法 caseId 返回 404", r.get("code") == 404, brief(r, 120))

    r = app_call("GET", f"/app/cases/{CASE_1}", token=tk)
    d = r.get("data") or {}
    check("CASE-002 已登录未互动：liked=false、followed=false", r.get("code") == 200 and d.get("liked") is False and d.get("followed") is False, brief({k: d.get(k) for k in ("liked", "followed")}, 100))

    r = app_call("PUT", f"/app/cases/{CASE_1}/like", {"liked": True})
    check("CASE-003 未登录点赞返回 401", r.get("code") == 401, brief(r, 120))
    r = app_call("PUT", f"/app/cases/{CASE_1}/like", {}, token=tk)
    check("CASE-003 缺 liked 参数返回 400", r.get("code") == 400, brief(r, 120))
    r = app_call("PUT", f"/app/cases/{CASE_1}/like", {"liked": "maybe"}, token=tk)
    check("CASE-003 liked 参数非法返回 400", r.get("code") == 400, brief(r, 120))
    r = app_call("PUT", "/app/cases/999999999/like", {"liked": True}, token=tk)
    check("CASE-003 不存在案例返回 404", r.get("code") == 404, brief(r, 120))

    r = app_call("PUT", f"/app/cases/{CASE_1}/like", {"liked": True}, token=tk)
    lc = dbq("select like_count from slx_global_case where id=%s", (CASE_1,))[0]["like_count"]
    inter = dbq("select action_type, target_type, target_id, target_title from slx_app_interaction where user_id=%s and target_type='case' and target_id=%s", (uid, CASE_1))
    check("CASE-003 点赞成功：{liked:true, likeCount:13}，DB like_count=13，slx_app_interaction 新增 LIKE/case 行（title=案例标题）",
          r.get("code") == 200 and (r.get("data") or {}).get("liked") is True and (r.get("data") or {}).get("likeCount") == 13
          and lc == 13 and len(inter) == 1 and inter[0]["action_type"] == "LIKE" and inter[0]["target_type"] == "case"
          and inter[0]["target_title"] == "双非背景获录墨尔本大学教育学硕士", brief({"r": r.get("data"), "inter": inter}, 240))
    r = app_call("PUT", f"/app/cases/{CASE_1}/like", {"liked": True}, token=tk)
    lc = dbq("select like_count from slx_global_case where id=%s", (CASE_1,))[0]["like_count"]
    n = dbq("select count(*) c from slx_app_interaction where user_id=%s and target_type='case' and target_id=%s", (uid, CASE_1))[0]["c"]
    check("CASE-003 重复点赞幂等：likeCount 仍 13、DB like_count=13、互动仍 1 行",
          r.get("code") == 200 and (r.get("data") or {}).get("likeCount") == 13 and lc == 13 and n == 1, brief(r.get("data"), 120))

    r = app_call("GET", f"/app/cases/{CASE_1}", token=tk)
    d = r.get("data") or {}
    check("CASE-002 点赞后已登录详情 liked=true、likeCount=13", d.get("liked") is True and d.get("likeCount") == 13, brief({k: d.get(k) for k in ("liked", "likeCount")}, 100))

    r = app_call("PUT", f"/app/teachers/{T_CHEN}/follow", {"following": True}, token=tk)
    check("联动：关注案例作者陈立（TEACHER-003）成功", r.get("code") == 200 and (r.get("data") or {}).get("following") is True, brief(r.get("data"), 120))
    r = app_call("GET", f"/app/cases/{CASE_1}", token=tk)
    d = r.get("data") or {}
    check("CASE-002 关注作者后已登录详情 followed=true", d.get("followed") is True, brief({k: d.get(k) for k in ("liked", "followed")}, 100))

    r = app_call("PUT", f"/app/cases/{CASE_1}/like", {"liked": False}, token=tk)
    lc = dbq("select like_count from slx_global_case where id=%s", (CASE_1,))[0]["like_count"]
    n = dbq("select count(*) c from slx_app_interaction where user_id=%s and target_type='case' and target_id=%s", (uid, CASE_1))[0]["c"]
    check("CASE-003 取消点赞：{liked:false, likeCount:12}，DB like_count=12、互动行删除",
          r.get("code") == 200 and (r.get("data") or {}).get("liked") is False and (r.get("data") or {}).get("likeCount") == 12
          and lc == 12 and n == 0, brief(r.get("data"), 140))
    r = app_call("PUT", f"/app/cases/{CASE_1}/like", {"liked": False}, token=tk)
    lc = dbq("select like_count from slx_global_case where id=%s", (CASE_1,))[0]["like_count"]
    check("CASE-003 重复取消点赞幂等：likeCount 仍 12、DB like_count=12", r.get("code") == 200 and (r.get("data") or {}).get("likeCount") == 12 and lc == 12, brief(r.get("data"), 120))

    r = app_call("GET", f"/app/cases/{CASE_1}", token=tk)
    d = r.get("data") or {}
    check("CASE-002 取消点赞后 liked=false、followed 仍 true", d.get("liked") is False and d.get("followed") is True, brief({k: d.get(k) for k in ("liked", "followed")}, 100))
    r = app_call("PUT", f"/app/teachers/{T_CHEN}/follow", {"following": False}, token=tk)
    r = app_call("GET", f"/app/cases/{CASE_1}", token=tk)
    d = r.get("data") or {}
    check("取关老师后 CASE-002 followed=false", d.get("followed") is False, brief({k: d.get(k) for k in ("liked", "followed")}, 100))

    # ================================================================ 4. 招生项目 PROGRAM-001/002/003
    print("\n---- 4. 招生项目 PROGRAM-001 / PROGRAM-002 / PROGRAM-003 ----")
    r = app_guest("GET", "/app/enrollment-projects")
    d = r.get("data") or {}
    items = d.get("items") or []
    p1 = items[0] if items else {}
    p2 = items[1] if len(items) > 1 else {}
    check("PROGRAM-001 列表 total=2、sort 升序：2001 墨尔本大学教育学硕士项目 / 2002 悉尼大学信息技术硕士项目",
          r.get("code") == 200 and d.get("total") == 2 and len(items) == 2
          and p1.get("projectId") == PROJECT_1 and p1.get("name") == "墨尔本大学教育学硕士项目"
          and p2.get("projectId") == PROJECT_2 and p2.get("name") == "悉尼大学信息技术硕士项目", brief(items, 320))
    check("PROGRAM-001 卡片字段：universityNameZh/En、tags 2 项、duration=2 年、tuition=Money{68000 USD}",
          p1.get("universityNameZh") == "墨尔本大学" and p1.get("universityNameEn") == "The University of Melbourne"
          and p1.get("tags") == ["教育学", "硕士"] and p1.get("duration") == "2 年"
          and p1.get("tuition") == {"amount": "68000", "currency": "USD", "exchangeRateDate": None, "sourceName": None, "sourceYear": None},
          brief(p1, 300))

    r = app_guest("GET", "/app/enrollment-projects?keyword=" + urllib.parse.quote("墨尔本"))
    d = r.get("data") or {}
    check("PROGRAM-001 keyword=墨尔本（命中院校中文名）1 条 → 2001", r.get("code") == 200 and d.get("total") == 1 and (d.get("items") or [{}])[0].get("projectId") == PROJECT_1, brief(d, 140))
    r = app_guest("GET", "/app/enrollment-projects?keyword=" + urllib.parse.quote("信息技术"))
    d = r.get("data") or {}
    check("PROGRAM-001 keyword=信息技术 1 条 → 2002", r.get("code") == 200 and d.get("total") == 1 and (d.get("items") or [{}])[0].get("projectId") == PROJECT_2, brief(d, 140))
    r = app_guest("GET", "/app/enrollment-projects?stage=" + urllib.parse.quote("硕士"))
    d = r.get("data") or {}
    check("PROGRAM-001 stage=硕士 命中 2 条（major_tags 口径）", r.get("code") == 200 and d.get("total") == 2, brief(d, 100))
    r = app_guest("GET", "/app/enrollment-projects?stage=" + urllib.parse.quote("计算机"))
    d = r.get("data") or {}
    check("PROGRAM-001 stage=计算机 命中 1 条 → 2002", r.get("code") == 200 and d.get("total") == 1 and (d.get("items") or [{}])[0].get("projectId") == PROJECT_2, brief(d, 140))
    r = app_guest("GET", "/app/enrollment-projects?stage=" + urllib.parse.quote("博士"))
    d = r.get("data") or {}
    check("PROGRAM-001 stage=博士 命中 0 条", r.get("code") == 200 and d.get("total") == 0, brief(d, 100))
    r = app_guest("GET", "/app/enrollment-projects?country=AU")
    d = r.get("data") or {}
    check("PROGRAM-001 country=AU 命中 2 条", r.get("code") == 200 and d.get("total") == 2, brief(d, 100))
    r = app_guest("GET", "/app/enrollment-projects?country=US")
    d = r.get("data") or {}
    check("PROGRAM-001 country=US 命中 0 条", r.get("code") == 200 and d.get("total") == 0, brief(d, 100))
    r = app_guest("GET", "/app/enrollment-projects?universityRank=20")
    d = r.get("data") or {}
    check("PROGRAM-001 universityRank=20 命中 2 条（101 rank 13 / 102 rank 18）", r.get("code") == 200 and d.get("total") == 2, brief(d, 120))
    r = app_guest("GET", "/app/enrollment-projects?universityRank=15")
    d = r.get("data") or {}
    check("PROGRAM-001 universityRank=15 命中 1 条 → 2001（墨尔本 13 ≤ 15）", r.get("code") == 200 and d.get("total") == 1 and (d.get("items") or [{}])[0].get("projectId") == PROJECT_1, brief(d, 140))
    r = app_guest("GET", "/app/enrollment-projects?universityRank=top100")
    d = r.get("data") or {}
    check("PROGRAM-001 universityRank=top100 命中 2 条", r.get("code") == 200 and d.get("total") == 2, brief(d, 100))
    r = app_guest("GET", "/app/enrollment-projects?universityRank=abc")
    check("PROGRAM-001 universityRank 非法返回 400", r.get("code") == 400, brief(r, 120))
    r = app_guest("GET", "/app/enrollment-projects?limit=1")
    d = r.get("data") or {}
    check("PROGRAM-001 分页 limit=1：hasMore=true、nextCursor=1、items=1（2001）",
          r.get("code") == 200 and d.get("hasMore") is True and d.get("nextCursor") == "1"
          and (d.get("items") or [{}])[0].get("projectId") == PROJECT_1, brief(d, 180))
    r = app_guest("GET", "/app/enrollment-projects?limit=1&cursor=1")
    d = r.get("data") or {}
    check("PROGRAM-001 分页 cursor=1&limit=1：hasMore=false、items=1（2002）",
          r.get("code") == 200 and d.get("hasMore") is False and (d.get("items") or [{}])[0].get("projectId") == PROJECT_2, brief(d, 180))

    r = app_guest("GET", f"/app/enrollment-projects/{PROJECT_1}")
    d = r.get("data") or {}
    check("PROGRAM-002 详情字段齐全：projectId/name/universityId=0101/tags/duration/tuition/acceptanceRate=0.6/"
          "applicationDeadline=2026-10-31/applicationTerm=2026 秋季/majorIntro/totalCost{68000 USD}/applicationFee{100 USD}",
          r.get("code") == 200 and d.get("projectId") == PROJECT_1 and d.get("name") == "墨尔本大学教育学硕士项目"
          and d.get("universityNameZh") == "墨尔本大学" and d.get("universityId") == U_MELB
          and d.get("tags") == ["教育学", "硕士"] and d.get("duration") == "2 年"
          and (d.get("tuition") or {}).get("amount") == "68000" and (d.get("tuition") or {}).get("currency") == "USD"
          and abs(float(d.get("acceptanceRate")) - 0.6) < 1e-9 and d.get("applicationDeadline") == "2026-10-31"
          and d.get("applicationTerm") == "2026 秋季" and d.get("majorIntro") == "面向教育从业者的教育学硕士项目（示例数据）"
          and (d.get("totalCost") or {}).get("amount") == "68000" and (d.get("totalCost") or {}).get("currency") == "USD"
          and (d.get("applicationFee") or {}).get("amount") == "100" and (d.get("applicationFee") or {}).get("currency") == "USD", brief(d, 420))
    check("PROGRAM-002 机构未配置二维码时 serviceQrAvailable=false", d.get("serviceQrAvailable") is False, brief(d.get("serviceQrAvailable"), 40))

    r = app_guest("GET", "/app/enrollment-projects/999999999")
    check("PROGRAM-002 不存在项目返回 404", r.get("code") == 404, brief(r, 120))
    r = app_guest("GET", "/app/enrollment-projects/abc")
    check("PROGRAM-002 非法 projectId 返回 404", r.get("code") == 404, brief(r, 120))
    r = app_guest("GET", f"/app/enrollment-projects/{PROJECT_1}/service-qr")
    check("PROGRAM-003 机构/全局均未配置二维码返回 404（暂未配置客服二维码）",
          r.get("code") == 404 and "二维码" in str(r.get("msg", "")), brief(r, 120))

    # 管理端上传二维码 → 绑定机构
    qr_png = make_png(96, 96, (30, 160, 120), seed=21)
    qr_sha = hashlib.sha256(qr_png).hexdigest()
    r = admin_call("POST", "/shlx/files/upload-token", {"fileName": "EVD010-qr.png", "contentType": "image/png",
                                                         "fileSize": len(qr_png), "sha256": qr_sha, "bizType": "institution"})
    d = r.get("data") or {}
    qr_fid = d.get("fileId")
    if qr_fid:
        CREATED_FILES.append(qr_fid)
    check("管理端上传二维码：upload-token 返回 fileId/uploadUrl(PUT)", r.get("code") == 200 and qr_fid and d.get("method") == "PUT", brief(d, 200))
    st, _, raw = http_raw("PUT", d.get("uploadUrl"), data=qr_png, headers={"Content-Type": "image/png"})
    rr = json.loads(raw.decode())
    check("二维码直传成功：sha256 与 size 一致", rr.get("code") == 200 and (rr.get("data") or {}).get("sha256") == qr_sha
          and (rr.get("data") or {}).get("size") == len(qr_png), brief(rr, 160))

    dbex("update slx_institution set service_qr_file_id=%s where id=%s", (int(qr_fid), INSTITUTION))
    r = app_guest("GET", f"/app/enrollment-projects/{PROJECT_1}")
    check("绑定机构二维码后 PROGRAM-002 serviceQrAvailable=true", (r.get("data") or {}).get("serviceQrAvailable") is True, brief(r.get("data"), 80))
    r = app_guest("GET", f"/app/enrollment-projects/{PROJECT_1}/service-qr")
    d = r.get("data") or {}
    expect_qr_url = f"{BASE}/app/files/{qr_fid}/content"
    check("PROGRAM-003 返回机构客服二维码：qrImageUrl=/app/files/{id}/content、institutionName=闪留学示例服务中心、institutionLogoUrl=null、expiresAt=null",
          r.get("code") == 200 and d.get("qrImageUrl") == expect_qr_url and d.get("institutionName") == "闪留学示例服务中心"
          and d.get("institutionLogoUrl") is None and d.get("expiresAt") is None, brief(d, 240))
    st, _, img = http_raw("GET", d.get("qrImageUrl"))
    check("PROGRAM-003 qrImageUrl 可直读：200 且字节与上传二维码一致", st == 200 and img == qr_png, f"status={st} len={len(img)}")

    # 机构未配置 → 回退全局客服配置；机构配置优先；机构停用 → 回退全局
    dbex("update slx_institution set service_qr_file_id=null where id=%s", (INSTITUTION,))
    cfg_id = int(time.time() * 1000000)
    CREATED_CONFIG_IDS.append(cfg_id)
    dbex("insert into slx_customer_service_config (id, tenant_id, channel, entry_url, qr_file_id, phone, work_hours, status, create_time, update_time) "
         "values (%s, %s, 'wecom', null, %s, null, null, 'enabled', now(3), now(3))", (cfg_id, TENANT, int(qr_fid)))
    r = app_guest("GET", f"/app/enrollment-projects/{PROJECT_1}")
    check("机构未配置二维码时回退全局客服配置：PROGRAM-002 serviceQrAvailable=true", (r.get("data") or {}).get("serviceQrAvailable") is True, brief(r.get("data"), 80))
    r = app_guest("GET", f"/app/enrollment-projects/{PROJECT_1}/service-qr")
    d = r.get("data") or {}
    check("PROGRAM-003 回退全局客服配置：200，qrImageUrl 相同、institutionName=null",
          r.get("code") == 200 and d.get("qrImageUrl") == expect_qr_url and d.get("institutionName") is None, brief(d, 200))

    dbex("update slx_institution set service_qr_file_id=%s where id=%s", (int(qr_fid), INSTITUTION))
    r = app_guest("GET", f"/app/enrollment-projects/{PROJECT_1}/service-qr")
    d = r.get("data") or {}
    check("机构配置存在时优先于全局配置（institutionName=闪留学示例服务中心）", r.get("code") == 200 and d.get("institutionName") == "闪留学示例服务中心", brief(d, 160))

    dbex("update slx_institution set status='disabled' where id=%s", (INSTITUTION,))
    r = app_guest("GET", f"/app/enrollment-projects/{PROJECT_1}/service-qr")
    d = r.get("data") or {}
    check("机构 status=disabled 时回退全局客服配置（institutionName=null）", r.get("code") == 200 and d.get("institutionName") is None
          and d.get("qrImageUrl") == expect_qr_url, brief(d, 200))
    dbex("update slx_institution set status='enabled', service_qr_file_id=%s where id=%s", (int(qr_fid), INSTITUTION))
    dbex("delete from slx_customer_service_config where id=%s", (cfg_id,))
    CREATED_CONFIG_IDS.clear()
    r = app_guest("GET", f"/app/enrollment-projects/{PROJECT_1}/service-qr")
    d = r.get("data") or {}
    check("删除全局配置后恢复仅机构配置：200 institutionName=闪留学示例服务中心", r.get("code") == 200 and d.get("institutionName") == "闪留学示例服务中心", brief(d, 160))
    r = app_guest("GET", f"/app/enrollment-projects/{PROJECT_2}/service-qr")
    d = r.get("data") or {}
    check("PROGRAM-003 同机构项目 2002 同样返回机构二维码（institutionName=闪留学示例服务中心）", r.get("code") == 200 and d.get("qrImageUrl") == expect_qr_url
          and d.get("institutionName") == "闪留学示例服务中心", brief(d, 180))


def cleanup():
    try:
        # 案例 JSON 与点赞数恢复
        dbex("update slx_global_case set apply_info_json=null, background_info_json=null where id in (%s, %s)", (CASE_1, CASE_2))
        dbex("update slx_global_case set like_count=%s where id=%s", (CASE_1_LIKES, CASE_1))
        # 讲座播放量恢复 + 进度清理
        dbex("update slx_lecture set play_count=%s where id=%s", (SEED_LECTURE_PLAY, LECTURE_ID))
        dbex("delete from slx_app_lecture_progress where lecture_id=%s", (LECTURE_ID,))
        for u in TEST_USERS:
            dbex("delete from slx_app_lecture_progress where user_id=%s", (u,))
            dbex("delete from slx_app_interaction where user_id=%s", (u,))
            dbex("delete from slx_app_follow where follower_id=%s or (target_type='USER' and target_id=%s)", (u, u))
            dbex("delete from slx_app_consent where user_id=%s", (u,))
            dbex("delete from slx_app_user where id=%s", (u,))
        # 管理端创建的讲座/方案及版本
        for bid in CREATED_LECTURES:
            dbex("delete from slx_content_version where tenant_id=%s and biz_type='lecture' and biz_id=%s", (TENANT, bid))
            dbex("delete from slx_lecture where id=%s", (bid,))
        for bid in CREATED_PLANS:
            dbex("delete from slx_content_version where tenant_id=%s and biz_type='service_plan' and biz_id=%s", (TENANT, bid))
            dbex("delete from slx_service_plan where id=%s", (bid,))
        # 机构二维码绑定、全局客服配置、上传文件
        dbex("update slx_institution set service_qr_file_id=null, status='enabled' where id=%s", (INSTITUTION,))
        for cid in CREATED_CONFIG_IDS:
            dbex("delete from slx_customer_service_config where id=%s", (cid,))
        for fid in CREATED_FILES:
            if not fid:
                continue
            for row in dbq("select id, oss_key from slx_file where id=%s", (int(fid),)):
                path = os.path.join(STORAGE_DIR, row["oss_key"])
                if os.path.exists(path):
                    os.remove(path)
                dbex("delete from slx_file where id=%s", (row["id"],))
        print("\n---- 清理后数据库基线复核 ----")
        print("slx_service_plan:", dbq("select count(*) c from slx_service_plan")[0]["c"])
        print("slx_lecture:", [(r["id"], r["play_count"], r["status"]) for r in dbq("select id, play_count, status from slx_lecture")])
        print("slx_app_lecture_progress:", dbq("select count(*) c from slx_app_lecture_progress")[0]["c"])
        print("slx_global_case 1651:", dbq("select like_count, apply_info_json, background_info_json from slx_global_case where id=%s", (CASE_1,))[0])
        print("slx_global_case 1652:", dbq("select like_count, apply_info_json, background_info_json from slx_global_case where id=%s", (CASE_2,))[0])
        print("slx_enrollment_project:", dbq("select count(*) c from slx_enrollment_project")[0]["c"],
              "slx_institution:", dbq("select service_qr_file_id, status from slx_institution where id=%s", (INSTITUTION,))[0])
        print("slx_customer_service_config:", dbq("select count(*) c from slx_customer_service_config")[0]["c"])
        print("slx_file:", dbq("select count(*) c from slx_file")[0]["c"])
        print("slx_app_interaction:", dbq("select count(*) c from slx_app_interaction")[0]["c"])
        print("slx_app_follow:", dbq("select count(*) c from slx_app_follow")[0]["c"])
        print("测试用户残留:", dbq("select count(*) c from slx_app_user where id in (%s)" % (",".join([str(u) for u in TEST_USERS]) or "0"))[0]["c"])
    except Exception as e:
        print("cleanup error:", e)


if __name__ == "__main__":
    try:
        main()
    finally:
        cleanup()
    print(f"\n== EVD-010 断言合计 {STEP[0]} 条，FAIL={len(FAILS)} ==")
    if FAILS:
        print("FAILED:", FAILS)
    sys.exit(1 if FAILS else 0)