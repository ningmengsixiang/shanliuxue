#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""EVD-008：闪留学管理端内容运营后台（服务方案 / 科研讲座 / 话题 / 搜索热词，19 个 op）→ App 端可见性 全链路 HTTP 验证脚本。

运行：PYTHONPATH=/tmp/pylib python3 verify_content_ops_s5.py http://127.0.0.1:8086
覆盖：
  1) 未登录管理端访问 /shlx/service-plans → 401；admin 加密登录
  2) 服务方案 API-SERVICE-PLAN-LIST/CREATE/GET/UPDATE/PUBLISH/OFFLINE（6 op）：字段校验、区间校验 40002、草稿态、发布写 content_version（版本号递增、is_current 切换）、
     并发 expectedUpdatedAt 40902、下线后 App 首页金刚区「解决方案」入口消失/出现
  3) 科研讲座 API-LECTURE-LIST/CREATE/GET/UPDATE/PUBLISH/OFFLINE（6 op）：院校/老师 JSON 过滤、发布时间筛选、发布自动补 published_at、App 首页科研讲座区块随发布/下线变化
  4) 话题 API-TOPIC-LIST/CREATE/GET/UPDATE/RECOMMEND（5 op）：name 唯一 40903、推荐/取消推荐/置顶(sort 极值)/取消置顶/停用/启用
  5) 搜索热词 API-HOT-SEARCH-GET/UPDATE（2 op）：全量覆盖保存、enabled↔published / disabled↔offline 映射、生效时间窗、并发 expectedUpdatedAt、App 热搜与首页热词联动；结束后恢复原始 8 条
结尾清理本次自验创建的服务方案/讲座/话题与 content_version 测试行，并复核数据库。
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

import pymysql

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
U_MELB = "9000000000000000101"
T_CHEN = "9000000000000000201"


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


def app_get(path):
    return call("GET", path, headers={"clientid": CLIENT_ID})


def db():
    return pymysql.connect(host="127.0.0.1", port=3306, user="ruoyi", password="RuoYi@2026",
                           database="shanliuxue_admin", autocommit=True)


def dbq(sql, args=None):
    with conn.cursor(pymysql.cursors.DictCursor) as cur:
        cur.execute(sql, args or ())
        return cur.fetchall()


def home_block(block_id, identity=None):
    path = "/app/home" + ("?identity=" + identity if identity else "")
    r = app_get(path)
    d = r.get("data") or {}
    for b in d.get("blocks") or []:
        if b.get("blockId") == block_id:
            return b
    return {}


def hot(scene=None, token=None):
    return call("GET", "/app/search/hot" + ("?scene=" + scene if scene else ""), token=token)


conn = None


def main():
    global conn
    print(f"== EVD-008 管理端内容运营后台（服务方案/科研讲座/话题/搜索热词 19 op）→ App 可见性 全链路验证 @ {datetime.now(CN).isoformat()} base={BASE} ==")
    conn = db()
    created = {"service_plan": [], "lecture": [], "topic": []}

    # 预清理：删除上一轮异常中断可能残留的 EVD008 测试数据
    for t, col in (("slx_service_plan", "name"), ("slx_lecture", "title"), ("slx_topic", "name")):
        for row in dbq(f"select id from {t} where tenant_id='000000' and {col} like 'EVD008%%'"):
            dbq("delete from slx_content_version where tenant_id='000000' and biz_id=%s", (row["id"],))
            dbq(f"delete from {t} where id=%s", (row["id"],))

    # ---------------------------------------------------------------- T0 登录与门禁
    print("\n--- T0 未登录门禁 → admin 加密登录 ---")
    r = call("GET", "/shlx/service-plans")
    check("未登录访问 /shlx/service-plans 被拒（401 / 40101）", r.get("code") in (401, 40101), brief(r, 100))
    r = admin_login()
    ADMIN["token"] = (r.get("data") or {}).get("access_token")
    check("管理端 admin 加密登录成功", r.get("code") == 200 and bool(ADMIN["token"]), brief(r.get("msg"), 60))

    # ---------------------------------------------------------------- T1 服务方案
    print("\n--- T1 服务方案：列表 → 参数校验 → 新建/详情/编辑 → 发布/版本/并发 → App 首页「解决方案」入口联动 → 下线 ---")
    r = admin_call("GET", "/shlx/service-plans?keyword=EVD008")
    check("SERVICE-PLAN-LIST 初始无 EVD008 数据（rows=[] total=0）", r.get("code") == 200 and (r.get("rows") or []) == [] and r.get("total") == 0, brief(r, 120))

    r = admin_call("POST", "/shlx/service-plans", {"priceMin": "100"})
    check("SERVICE-PLAN-CREATE 缺方案名被拒（40001）", r.get("code") == 40001 and "方案名" in str(r.get("msg")), brief(r, 120))
    r = admin_call("POST", "/shlx/service-plans", {"name": "EVD008-区间非法（示例）", "priceMin": "300", "priceMax": "200"})
    check("SERVICE-PLAN-CREATE 价格上限小于下限被拒（40002）", r.get("code") == 40002 and "下限" in str(r.get("msg")), brief(r, 120))
    r = admin_call("POST", "/shlx/service-plans", {"name": "EVD008-金额非法（示例）", "priceMin": "abc"})
    check("SERVICE-PLAN-CREATE 非数字金额被拒（40001）", r.get("code") == 40001, brief(r, 100))
    r = admin_call("POST", "/shlx/service-plans", {"name": "EVD008-小数超限（示例）", "priceMin": "1.234"})
    check("SERVICE-PLAN-CREATE 金额超过 2 位小数被拒（40001）", r.get("code") == 40001 and "2 位小数" in str(r.get("msg")), brief(r, 120))
    r = admin_call("POST", "/shlx/service-plans", {"name": "EVD008-sort非法（示例）", "sort": "x"})
    check("SERVICE-PLAN-CREATE sort 非整数被拒（40001）", r.get("code") == 40001, brief(r, 100))

    sp_body = {"name": "EVD008-英澳硕士直通计划（示例）", "countryCode": "AU", "applyStage": "MASTER",
               "targetAudience": "大三/大四在读及毕业生", "includedServices": ["选校定位", "文书精修", "网申递交"],
               "priceMin": "19800", "priceMax": "39800", "priceUnit": "CNY/方案", "introRich": "含 6 所院校申请与文书服务（示例）", "sort": -5}
    r = admin_call("POST", "/shlx/service-plans", sp_body)
    d = r.get("data") or {}
    sp_id = d.get("id")
    sp_u1 = d.get("updatedAt")
    if sp_id:
        created["service_plan"].append(int(sp_id))
    check("SERVICE-PLAN-CREATE 新建成功 status=draft、返回 id/updatedAt", r.get("code") == 200 and sp_id and d.get("status") == "draft" and bool(sp_u1), brief(d, 140))

    r = admin_call("GET", f"/shlx/service-plans/{sp_id}")
    d = r.get("data") or {}
    check("SERVICE-PLAN-GET 详情字段齐全：名称/国家/阶段/人群/包含服务 3 项/价格 19800.00-39800.00/单位/排序 -5/时间",
          r.get("code") == 200 and d.get("name") == sp_body["name"] and d.get("countryCode") == "AU" and d.get("applyStage") == "MASTER"
          and d.get("targetAudience") == sp_body["targetAudience"] and d.get("includedServices") == sp_body["includedServices"]
          and d.get("priceMin") == "19800.00" and d.get("priceMax") == "39800.00" and d.get("priceUnit") == "CNY/方案"
          and d.get("sort") == -5 and d.get("status") == "draft" and d.get("priceUnit") and bool(d.get("createdAt"))
          and d.get("introRich") == sp_body["introRich"], brief(d, 320))
    r = admin_call("GET", "/shlx/service-plans/999")
    check("SERVICE-PLAN-GET 不存在返回 40401", r.get("code") == 40401, brief(r, 100))

    r = admin_call("GET", "/shlx/service-plans?keyword=EVD008")
    rows = r.get("rows") or []
    check("SERVICE-PLAN-LIST keyword=EVD008 命中 1 条且为新建方案", r.get("code") == 200 and r.get("total") == 1 and rows and rows[0].get("id") == sp_id, brief(rows, 140))
    r = admin_call("GET", "/shlx/service-plans?keyword=EVD008&countryCode=US")
    check("SERVICE-PLAN-LIST countryCode=US 过滤后 0 条", r.get("code") == 200 and r.get("total") == 0, brief(r, 100))
    r = admin_call("GET", "/shlx/service-plans?keyword=EVD008&status=draft&applyStage=MASTER&sortBy=createdAt&sortOrder=desc")
    check("SERVICE-PLAN-LIST status=draft + applyStage=MASTER + sortBy=createdAt 命中 1 条", r.get("code") == 200 and r.get("total") == 1, brief(r, 100))
    r = admin_call("GET", "/shlx/service-plans?status=bogus")
    check("SERVICE-PLAN-LIST 非法 status 被拒（40001）", r.get("code") == 40001, brief(r, 100))
    r = admin_call("GET", "/shlx/service-plans?sortBy=bogus")
    check("SERVICE-PLAN-LIST 非法 sortBy 被拒（40001）", r.get("code") == 40001, brief(r, 100))
    r = admin_call("GET", "/shlx/service-plans?pageSize=0")
    check("SERVICE-PLAN-LIST pageSize=0 被拒（40001）", r.get("code") == 40001, brief(r, 100))

    sp_body2 = dict(sp_body)
    sp_body2.update({"name": "EVD008-英澳硕士直通计划（更新）", "includedServices": ["选校定位", "文书精修", "网申递交", "签证指导"],
                     "priceMin": "20000", "priceMax": "42000", "introRich": "含 6 所院校申请与文书服务（更新）", "sort": -6})
    r = admin_call("PUT", f"/shlx/service-plans/{sp_id}", sp_body2)
    d = r.get("data") or {}
    sp_u2 = d.get("updatedAt")
    check("SERVICE-PLAN-UPDATE 编辑成功（保留 draft、updatedAt 前进）", r.get("code") == 200 and d.get("id") == sp_id and d.get("status") == "draft" and bool(sp_u2) and sp_u2 != sp_u1, brief(d, 120))
    r = admin_call("GET", f"/shlx/service-plans/{sp_id}")
    d = r.get("data") or {}
    check("SERVICE-PLAN-GET 编辑后：名称/4 项服务/20000.00-42000.00/排序 -6 生效", d.get("name") == sp_body2["name"] and d.get("includedServices") == sp_body2["includedServices"]
          and d.get("priceMin") == "20000.00" and d.get("priceMax") == "42000.00" and d.get("sort") == -6, brief(d, 200))
    r = admin_call("PUT", f"/shlx/service-plans/{sp_id}", dict(sp_body2, priceMin="50000", priceMax="100"))
    check("SERVICE-PLAN-UPDATE 价格上限小于下限被拒（40002）", r.get("code") == 40002, brief(r, 100))
    r = admin_call("PUT", f"/shlx/service-plans/{sp_id}", {"priceMin": "1"})
    check("SERVICE-PLAN-UPDATE 缺方案名被拒（40001）", r.get("code") == 40001, brief(r, 100))
    r = admin_call("PUT", "/shlx/service-plans/999", sp_body2)
    check("SERVICE-PLAN-UPDATE 不存在返回 40401", r.get("code") == 40401, brief(r, 100))

    kk = home_block("kingkong", "HIGH_SCHOOL")
    ids = [i.get("entryId") for i in kk.get("items", [])]
    check("发布前 App 首页金刚区 6 个入口（无已上架服务方案 → 隐藏 solutions）", ids == ["universities", "rankings", "cases", "majors", "lectures", "ai"], brief(ids, 120))

    r = admin_call("POST", f"/shlx/service-plans/{sp_id}/publish", {"expectedUpdatedAt": sp_u1, "remark": "首次发布"})
    check("SERVICE-PLAN-PUBLISH 携带过期 expectedUpdatedAt 被拒（40902）", r.get("code") == 40902, brief(r, 120))
    r = admin_call("POST", f"/shlx/service-plans/{sp_id}/publish", {"expectedUpdatedAt": sp_u2, "remark": "首次发布"})
    d = r.get("data") or {}
    sp_ver1 = d.get("versionId")
    sp_u3 = d.get("updatedAt")
    check("SERVICE-PLAN-PUBLISH 首次发布成功：status=published、versionNo=1、返回 versionId/updatedAt",
          r.get("code") == 200 and d.get("status") == "published" and d.get("versionNo") == 1 and d.get("versionId") and bool(sp_u3) and sp_u3 != sp_u2, brief(d, 160))
    r = admin_call("POST", f"/shlx/service-plans/{sp_id}/publish", {"remark": "修订价格后重新发布"})
    d = r.get("data") or {}
    sp_ver2 = d.get("versionId")
    sp_u4 = d.get("updatedAt")
    check("SERVICE-PLAN-PUBLISH 再次发布：versionNo=2、新 versionId、updatedAt 前进",
          r.get("code") == 200 and d.get("versionNo") == 2 and sp_ver2 and sp_ver2 != sp_ver1 and bool(sp_u4) and sp_u4 != sp_u3, brief(d, 160))
    r = admin_call("GET", f"/shlx/service-plans/{sp_id}")
    check("SERVICE-PLAN-GET 发布后 status=published", (r.get("data") or {}).get("status") == "published", brief(r.get("data"), 80))
    vers = dbq("select version_no, is_current, remark, snapshot_json from slx_content_version where tenant_id='000000' and biz_type='service_plan' and biz_id=%s order by version_no", (int(sp_id),))
    check("DB content_version：service_plan 2 个版本（v1 is_current=0、v2 is_current=1，remark 落库，快照含方案名）",
          len(vers) == 2 and vers[0]["version_no"] == 1 and vers[0]["is_current"] == 0 and vers[1]["version_no"] == 2 and vers[1]["is_current"] == 1
          and vers[0]["remark"] == "首次发布" and sp_body2["name"] in str(vers[1]["snapshot_json"]), brief(vers[1]["snapshot_json"], 160))

    kk = home_block("kingkong", "HIGH_SCHOOL")
    ids = [i.get("entryId") for i in kk.get("items", [])]
    sol = [i for i in kk.get("items", []) if i.get("entryId") == "solutions"]
    check("发布后 App 首页金刚区 7 个入口，solutions「解决方案」按身份顺序出现在 lectures 之后、ai 之前（order=6）",
          ids == ["universities", "rankings", "cases", "majors", "lectures", "solutions", "ai"] and bool(sol) and sol[0].get("title") == "解决方案"
          and sol[0].get("order") == 6 and sol[0].get("target"), brief(ids, 140))

    r = admin_call("POST", f"/shlx/service-plans/{sp_id}/offline", {"expectedUpdatedAt": sp_u3, "remark": "下线测试"})
    check("SERVICE-PLAN-OFFLINE 携带过期 expectedUpdatedAt 被拒（40902）", r.get("code") == 40902, brief(r, 120))
    r = admin_call("POST", f"/shlx/service-plans/{sp_id}/offline", {"expectedUpdatedAt": sp_u4, "remark": "下线测试"})
    d = r.get("data") or {}
    check("SERVICE-PLAN-OFFLINE 下线成功：status=offline、updatedAt 返回", r.get("code") == 200 and d.get("status") == "offline" and d.get("id") == sp_id and bool(d.get("updatedAt")), brief(d, 120))
    r = admin_call("GET", f"/shlx/service-plans/{sp_id}")
    check("SERVICE-PLAN-GET 下线后 status=offline", (r.get("data") or {}).get("status") == "offline", brief(r.get("data"), 80))
    kk = home_block("kingkong", "HIGH_SCHOOL")
    ids = [i.get("entryId") for i in kk.get("items", [])]
    check("下线后 App 首页金刚区回到 6 个入口（solutions 再次隐藏）", ids == ["universities", "rankings", "cases", "majors", "lectures", "ai"], brief(ids, 120))
    vers = dbq("select is_current from slx_content_version where tenant_id='000000' and biz_type='service_plan' and biz_id=%s", (int(sp_id),))
    check("DB content_version：下线后 service_plan 版本均 is_current=0", len(vers) == 2 and all(v["is_current"] == 0 for v in vers), brief(vers, 80))
    r = admin_call("POST", f"/shlx/service-plans/{sp_id}/offline", {"remark": "再次下线"})
    check("SERVICE-PLAN-OFFLINE 对非 published 对象再次下线被拒（40901）", r.get("code") == 40901, brief(r, 120))
    r = admin_call("POST", f"/shlx/service-plans/{sp_id}/publish", {"remark": "下线后重新发布"})
    d = r.get("data") or {}
    check("SERVICE-PLAN-PUBLISH 下线后可重新发布：versionNo=3", r.get("code") == 200 and d.get("versionNo") == 3 and d.get("status") == "published", brief(d, 120))
    kk = home_block("kingkong", "HIGH_SCHOOL")
    check("重新发布后 App 首页金刚区再次出现 solutions（7 个入口）", [i.get("entryId") for i in kk.get("items", [])] == ["universities", "rankings", "cases", "majors", "lectures", "solutions", "ai"], brief([i.get("entryId") for i in kk.get("items", [])], 120))
    r = admin_call("GET", "/shlx/service-plans?keyword=EVD008&status=published")
    check("SERVICE-PLAN-LIST status=published 过滤命中 1 条", r.get("code") == 200 and r.get("total") == 1, brief(r, 100))

    # ---------------------------------------------------------------- T2 科研讲座
    print("\n--- T2 科研讲座：参数校验 → 新建/详情/编辑 → 发布（写版本/补 published_at）→ App 首页科研讲座联动 → 下线 ---")
    r = admin_call("POST", "/shlx/lectures", {"title": "EVD008-缺时长（示例）"})
    check("LECTURE-CREATE 缺 durationSeconds 被拒（40001）", r.get("code") == 40001 and "时长" in str(r.get("msg")), brief(r, 120))
    r = admin_call("POST", "/shlx/lectures", {"title": "EVD008-时长负数（示例）", "durationSeconds": -1})
    check("LECTURE-CREATE 时长为负被拒（40001）", r.get("code") == 40001, brief(r, 100))
    r = admin_call("POST", "/shlx/lectures", {"title": "EVD008-非法日期（示例）", "durationSeconds": 60, "publishedAt": "2026-13-99"})
    check("LECTURE-CREATE 非法 publishedAt 被拒（40001）", r.get("code") == 40001, brief(r, 100))
    r = admin_call("POST", "/shlx/lectures", {"title": "EVD008-非法院校（示例）", "durationSeconds": 60, "universityIds": ["abc"]})
    check("LECTURE-CREATE 非法 universityIds 被拒（40001）", r.get("code") == 40001, brief(r, 100))
    r = admin_call("POST", "/shlx/lectures", {"title": "EVD008-播放量负数（示例）", "durationSeconds": 60, "playCount": -5})
    check("LECTURE-CREATE 播放量为负被拒（40001）", r.get("code") == 40001, brief(r, 100))

    lec_body = {"title": "EVD008-澳洲硕士申请讲座（示例）", "durationSeconds": 2700, "playCount": 15,
                "introRich": "院校特点、专业选择与申请时间线（示例）", "universityIds": [U_MELB], "teacherIds": [T_CHEN], "sort": -3}
    r = admin_call("POST", "/shlx/lectures", lec_body)
    d = r.get("data") or {}
    lec1 = d.get("id")
    lec_u1 = d.get("updatedAt")
    if lec1:
        created["lecture"].append(int(lec1))
    check("LECTURE-CREATE 新建讲座成功 status=draft", r.get("code") == 200 and lec1 and d.get("status") == "draft" and bool(lec_u1), brief(d, 140))
    r = admin_call("GET", f"/shlx/lectures/{lec1}")
    d = r.get("data") or {}
    check("LECTURE-GET 详情字段齐全：标题/时长 2700/播放 15/简介/院校[墨尔本]/老师[陈立]/排序 -3/publishedAt=null/status=draft",
          r.get("code") == 200 and d.get("title") == lec_body["title"] and d.get("durationSeconds") == 2700 and d.get("playCount") == 15
          and d.get("introRich") == lec_body["introRich"] and d.get("universityIds") == [U_MELB] and d.get("teacherIds") == [T_CHEN]
          and d.get("sort") == -3 and d.get("publishedAt") is None and d.get("status") == "draft" and d.get("coverFileId") is None, brief(d, 300))
    r = admin_call("GET", "/shlx/lectures/999")
    check("LECTURE-GET 不存在返回 40401", r.get("code") == 40401, brief(r, 100))

    r = admin_call("GET", "/shlx/lectures?keyword=EVD008")
    check("LECTURE-LIST keyword=EVD008 命中 1 条", r.get("code") == 200 and r.get("total") == 1 and (r.get("rows") or [{}])[0].get("id") == lec1, brief(r.get("rows"), 140))
    r = admin_call("GET", f"/shlx/lectures?keyword=EVD008&universityId={U_MELB}")
    check("LECTURE-LIST universityId=墨尔本大学（JSON 数组包含）命中 1 条", r.get("code") == 200 and r.get("total") == 1, brief(r, 100))
    r = admin_call("GET", f"/shlx/lectures?keyword=EVD008&universityId={T_CHEN}")
    check("LECTURE-LIST 用老师 ID 做 universityId 过滤命中 0 条（院校/老师 JSON 列隔离）", r.get("code") == 200 and r.get("total") == 0, brief(r, 100))
    r = admin_call("GET", f"/shlx/lectures?keyword=EVD008&teacherId={T_CHEN}")
    check("LECTURE-LIST teacherId=陈立 命中 1 条", r.get("code") == 200 and r.get("total") == 1, brief(r, 100))
    r = admin_call("GET", "/shlx/lectures?keyword=EVD008&status=draft&sortBy=playCount&sortOrder=desc")
    check("LECTURE-LIST status=draft + sortBy=playCount 命中 1 条", r.get("code") == 200 and r.get("total") == 1, brief(r, 100))
    r = admin_call("GET", "/shlx/lectures?status=bogus")
    check("LECTURE-LIST 非法 status 被拒（40001）", r.get("code") == 40001, brief(r, 100))
    r = admin_call("GET", "/shlx/lectures?sortBy=bogus")
    check("LECTURE-LIST 非法 sortBy 被拒（40001）", r.get("code") == 40001, brief(r, 100))

    lec_body2 = dict(lec_body, title="EVD008-澳洲硕士申请讲座（更新）", durationSeconds=3000, playCount=20,
                     publishedAt="2026-12-20T10:00:00+08:00", sort=-4)
    r = admin_call("PUT", f"/shlx/lectures/{lec1}", lec_body2)
    d = r.get("data") or {}
    lec_u2 = d.get("updatedAt")
    check("LECTURE-UPDATE 编辑成功（保留 draft、updatedAt 前进）", r.get("code") == 200 and d.get("status") == "draft" and bool(lec_u2) and lec_u2 != lec_u1, brief(d, 120))
    r = admin_call("GET", f"/shlx/lectures/{lec1}")
    d = r.get("data") or {}
    check("LECTURE-GET 编辑后：标题/时长 3000/播放 20/publishedAt=2026-12-20T10:00:00+08:00/排序 -4",
          d.get("title") == lec_body2["title"] and d.get("durationSeconds") == 3000 and d.get("playCount") == 20
          and d.get("publishedAt") == "2026-12-20T10:00:00+08:00" and d.get("sort") == -4, brief(d, 240))
    r = admin_call("PUT", "/shlx/lectures/999", lec_body2)
    check("LECTURE-UPDATE 不存在返回 40401", r.get("code") == 40401, brief(r, 100))

    lblock = home_block("lectures")
    titles = [i.get("title") for i in lblock.get("items", [])]
    check("发布前 App 首页科研讲座仅种子 1 条（不含 EVD008）", len(titles) == 1 and "澳洲八大申请全解析" in titles, brief(titles, 120))

    r = admin_call("POST", f"/shlx/lectures/{lec1}/publish", {"expectedUpdatedAt": lec_u1, "remark": "首发"})
    check("LECTURE-PUBLISH 携带过期 expectedUpdatedAt 被拒（40902）", r.get("code") == 40902, brief(r, 120))
    r = admin_call("POST", f"/shlx/lectures/{lec1}/publish", {"expectedUpdatedAt": lec_u2, "remark": "首发"})
    d = r.get("data") or {}
    lec_u3 = d.get("updatedAt")
    check("LECTURE-PUBLISH 发布成功：status=published、versionNo=1、返回 versionId/updatedAt",
          r.get("code") == 200 and d.get("status") == "published" and d.get("versionNo") == 1 and d.get("versionId") and bool(lec_u3), brief(d, 160))
    r = admin_call("GET", f"/shlx/lectures/{lec1}")
    d = r.get("data") or {}
    check("LECTURE-GET 发布后 status=published、publishedAt 保留显式值", d.get("status") == "published" and d.get("publishedAt") == "2026-12-20T10:00:00+08:00", brief(d, 100))

    lblock = home_block("lectures")
    items = lblock.get("items", [])
    first = items[0] if items else {}
    check("发布后 App 首页科研讲座区块：新讲座排第 1（sort -4）、lectureId/时长 3000/播放 20/publishedAt 与后台一致",
          len(items) == 2 and first.get("lectureId") == lec1 and first.get("title") == lec_body2["title"] and first.get("coverUrl") is None
          and first.get("durationSeconds") == 3000 and first.get("playCount") == 20 and first.get("publishedAt") == "2026-12-20T10:00:00+08:00", brief(items, 260))

    lec2_body = {"title": "EVD008-澳洲留学签证讲座（示例）", "durationSeconds": 600, "sort": -5, "universityIds": [U_MELB]}
    r = admin_call("POST", "/shlx/lectures", lec2_body)
    d = r.get("data") or {}
    lec2 = d.get("id")
    if lec2:
        created["lecture"].append(int(lec2))
    check("LECTURE-CREATE 新建讲座二（未传 publishedAt）status=draft", r.get("code") == 200 and lec2 and d.get("status") == "draft", brief(d, 120))
    r = admin_call("POST", f"/shlx/lectures/{lec2}/publish", {"remark": "讲座二首发"})
    d = r.get("data") or {}
    check("LECTURE-PUBLISH 讲座二发布成功 versionNo=1", r.get("code") == 200 and d.get("versionNo") == 1, brief(d, 120))
    r = admin_call("GET", f"/shlx/lectures/{lec2}")
    d = r.get("data") or {}
    pa2 = d.get("publishedAt")
    today = datetime.now(CN).strftime("%Y-%m-%d")
    check("LECTURE-GET 讲座二发布时自动补 published_at=今天（2026-12-27）", d.get("status") == "published" and pa2 and pa2.startswith(today), brief(pa2, 60))
    lblock = home_block("lectures")
    items = lblock.get("items", [])
    check("App 首页科研讲座 3 条：讲座二(-5) → 讲座一(-4) → 种子讲座(1)",
          [i.get("lectureId") for i in items] == [lec2, lec1, "9000000000000001801"], brief([i.get("title") for i in items], 180))

    q = urllib.parse.urlencode({"keyword": "EVD008", "publishedFrom": "2026-12-19T00:00:00+08:00", "publishedTo": "2026-12-21T00:00:00+08:00"})
    r = admin_call("GET", "/shlx/lectures?" + q)
    check("LECTURE-LIST publishedFrom/publishedTo 时间窗过滤：仅讲座一（2026-12-20）命中 1 条", r.get("code") == 200 and r.get("total") == 1 and (r.get("rows") or [{}])[0].get("id") == lec1, brief(r.get("rows"), 140))

    r = admin_call("POST", f"/shlx/lectures/{lec2}/offline", {"remark": "讲座二下线"})
    check("LECTURE-OFFLINE 讲座二下线成功 status=offline", r.get("code") == 200 and (r.get("data") or {}).get("status") == "offline", brief(r.get("data"), 100))
    lblock = home_block("lectures")
    items = lblock.get("items", [])
    check("下线后 App 首页科研讲座回到 2 条：[讲座一, 种子讲座]", [i.get("lectureId") for i in items] == [lec1, "9000000000000001801"], brief([i.get("title") for i in items], 160))
    vers = dbq("select version_no, is_current from slx_content_version where tenant_id='000000' and biz_type='lecture' and biz_id=%s", (int(lec2),))
    check("DB content_version：讲座二下线后 is_current=0", len(vers) == 1 and vers[0]["is_current"] == 0, brief(vers, 80))
    r = admin_call("POST", f"/shlx/lectures/{lec2}/offline", {"remark": "再次下线"})
    check("LECTURE-OFFLINE 非 published 再次下线被拒（40901）", r.get("code") == 40901, brief(r, 120))

    # ---------------------------------------------------------------- T3 话题
    print("\n--- T3 话题：参数校验 → 新建/重名 40903/详情/编辑 → 推荐/置顶/停用/启用（recommend 动作） ---")
    r = admin_call("POST", "/shlx/topics", {"description": "缺话题名（示例）"})
    check("TOPIC-CREATE 缺话题名被拒（40001）", r.get("code") == 40001 and "话题名" in str(r.get("msg")), brief(r, 120))
    r = admin_call("POST", "/shlx/topics", {"name": "EVD008-超长简介（示例）", "description": "长" * 501})
    check("TOPIC-CREATE 简介超过 500 字被拒（40001）", r.get("code") == 40001, brief(r, 100))

    t_body = {"name": "EVD008-澳洲留学问答（示例）", "description": "澳洲留学常见问题讨论（示例）", "isOfficial": True, "isRecommended": False, "sort": 90}
    r = admin_call("POST", "/shlx/topics", t_body)
    d = r.get("data") or {}
    topic_id = d.get("id")
    topic_u1 = d.get("updatedAt")
    if topic_id:
        created["topic"].append(int(topic_id))
    check("TOPIC-CREATE 新建话题成功 status=draft", r.get("code") == 200 and topic_id and d.get("status") == "draft" and bool(topic_u1), brief(d, 120))
    r = admin_call("POST", "/shlx/topics", dict(t_body, description="重名但简介不同（示例）"))
    check("TOPIC-CREATE 话题名重复被拒（40903）", r.get("code") == 40903 and "已存在" in str(r.get("msg")), brief(r, 120))
    r = admin_call("GET", f"/shlx/topics/{topic_id}")
    d = r.get("data") or {}
    check("TOPIC-GET 详情字段：名称/简介/官方话题 true/推荐 false/排序 90/浏览 0/帖子 0/status=draft/coverFileId=null",
          r.get("code") == 200 and d.get("name") == t_body["name"] and d.get("description") == t_body["description"]
          and d.get("isOfficial") is True and d.get("isRecommended") is False and d.get("sort") == 90
          and d.get("browseCount") == 0 and d.get("postCount") == 0 and d.get("status") == "draft" and d.get("coverFileId") is None, brief(d, 300))
    r = admin_call("GET", "/shlx/topics/999")
    check("TOPIC-GET 不存在返回 40401", r.get("code") == 40401, brief(r, 100))

    r = admin_call("GET", "/shlx/topics?keyword=EVD008")
    check("TOPIC-LIST keyword=EVD008 命中 1 条", r.get("code") == 200 and r.get("total") == 1 and (r.get("rows") or [{}])[0].get("id") == topic_id, brief(r.get("rows"), 120))
    r = admin_call("GET", "/shlx/topics?keyword=EVD008&isOfficial=true&status=draft&sortBy=sort&sortOrder=asc")
    check("TOPIC-LIST isOfficial=true + status=draft + sortBy=sort 命中 1 条", r.get("code") == 200 and r.get("total") == 1, brief(r, 100))
    r = admin_call("GET", "/shlx/topics?keyword=EVD008&isRecommended=true")
    check("TOPIC-LIST isRecommended=true 过滤暂命中 0 条", r.get("code") == 200 and r.get("total") == 0, brief(r, 100))
    r = admin_call("GET", "/shlx/topics?status=bogus")
    check("TOPIC-LIST 非法 status 被拒（40001）", r.get("code") == 40001, brief(r, 100))
    r = admin_call("GET", "/shlx/topics?sortBy=bogus")
    check("TOPIC-LIST 非法 sortBy 被拒（40001）", r.get("code") == 40001, brief(r, 100))

    t_body2 = dict(t_body, name="EVD008-澳洲留学问答（更新）", isRecommended=True, sort=80)
    r = admin_call("PUT", f"/shlx/topics/{topic_id}", t_body2)
    d = r.get("data") or {}
    topic_u2 = d.get("updatedAt")
    check("TOPIC-UPDATE 编辑成功（保留 draft、updatedAt 前进）", r.get("code") == 200 and d.get("status") == "draft" and bool(topic_u2) and topic_u2 != topic_u1, brief(d, 120))
    r = admin_call("GET", f"/shlx/topics/{topic_id}")
    d = r.get("data") or {}
    check("TOPIC-GET 编辑后：名称更新/推荐 true/排序 80", d.get("name") == t_body2["name"] and d.get("isRecommended") is True and d.get("sort") == 80, brief(d, 160))
    r = admin_call("PUT", f"/shlx/topics/{topic_id}", dict(t_body2, name="澳洲留学"))
    check("TOPIC-UPDATE 改名为已存在话题（种子「澳洲留学」）被拒（40903）", r.get("code") == 40903, brief(r, 120))
    r = admin_call("PUT", "/shlx/topics/999", t_body2)
    check("TOPIC-UPDATE 不存在返回 40401", r.get("code") == 40401, brief(r, 100))

    r = admin_call("POST", f"/shlx/topics/{topic_id}/recommend", {"action": "bogus"})
    check("TOPIC-RECOMMEND 非法 action 被拒（40001）", r.get("code") == 40001, brief(r, 100))
    r = admin_call("POST", f"/shlx/topics/{topic_id}/recommend", {"action": "enable", "expectedUpdatedAt": topic_u1})
    check("TOPIC-RECOMMEND 携带过期 expectedUpdatedAt 被拒（40902）", r.get("code") == 40902, brief(r, 120))
    r = admin_call("POST", f"/shlx/topics/{topic_id}/recommend", {"action": "enable", "remark": "上架话题"})
    d = r.get("data") or {}
    check("TOPIC-RECOMMEND action=enable → status=published", r.get("code") == 200 and d.get("status") == "published" and d.get("id") == topic_id, brief(d, 120))
    r = admin_call("POST", f"/shlx/topics/{topic_id}/recommend", {"action": "recommend", "sort": 5})
    d = r.get("data") or {}
    check("TOPIC-RECOMMEND action=recommend&sort=5 → isRecommended=true、sort=5", r.get("code") == 200 and d.get("isRecommended") is True and d.get("sort") == 5, brief(d, 120))
    r = admin_call("POST", f"/shlx/topics/{topic_id}/recommend", {"action": "unrecommend"})
    d = r.get("data") or {}
    check("TOPIC-RECOMMEND action=unrecommend → isRecommended=false", r.get("code") == 200 and d.get("isRecommended") is False, brief(d, 120))
    r = admin_call("POST", f"/shlx/topics/{topic_id}/recommend", {"action": "top"})
    d = r.get("data") or {}
    check("TOPIC-RECOMMEND action=top → sort=当前最小 sort-1 = 0（极值置顶语义）", r.get("code") == 200 and d.get("sort") == 0, brief(d, 120))
    r = admin_call("POST", f"/shlx/topics/{topic_id}/recommend", {"action": "untop"})
    d = r.get("data") or {}
    check("TOPIC-RECOMMEND action=untop → sort=当前最大 sort+1 = 3", r.get("code") == 200 and d.get("sort") == 3, brief(d, 120))
    r = admin_call("POST", f"/shlx/topics/{topic_id}/recommend", {"action": "disable", "remark": "停用测试"})
    d = r.get("data") or {}
    check("TOPIC-RECOMMEND action=disable → status=offline", r.get("code") == 200 and d.get("status") == "offline", brief(d, 120))
    r = admin_call("POST", f"/shlx/topics/{topic_id}/recommend", {"action": "enable", "remark": "恢复启用"})
    d = r.get("data") or {}
    check("TOPIC-RECOMMEND action=enable → status 恢复 published", r.get("code") == 200 and d.get("status") == "published", brief(d, 120))
    r = admin_call("GET", "/shlx/topics?keyword=EVD008&status=published")
    check("TOPIC-LIST status=published 命中 1 条", r.get("code") == 200 and r.get("total") == 1, brief(r, 100))

    # ---------------------------------------------------------------- T4 搜索热词
    print("\n--- T4 搜索热词：读取配置 → 校验 → 全量覆盖保存（新增/改序/删除/停用/时间窗）→ App 热搜与首页热词联动 → 恢复原配置 ---")
    r = admin_call("GET", "/shlx/hot-searches")
    cfg = r.get("data") or {}
    orig_items = cfg.get("items") or []
    orig_updated = cfg.get("updatedAt")
    scenes = {}
    for it in orig_items:
        scenes.setdefault(it.get("scene"), []).append(it.get("keyword"))
    check("HOT-SEARCH-GET 返回 8 条（global 5 / community 2 / mall 1），status 映射 enabled、带 updatedAt",
          r.get("code") == 200 and len(orig_items) == 8 and scenes.get("global") == ["墨尔本大学", "悉尼大学", "香港大学", "哥伦比亚大学", "教育学硕士"]
          and scenes.get("community") == ["澳洲留学", "申请经验"] and scenes.get("mall") == ["留学礼包"] and bool(orig_updated)
          and all(i.get("status") == "enabled" for i in orig_items) and all(i.get("heat", None) is None for i in orig_items), brief(scenes, 160))
    r = admin_call("GET", "/shlx/hot-searches?scene=global")
    check("HOT-SEARCH-GET scene=global 过滤返回 5 条", r.get("code") == 200 and len((r.get("data") or {}).get("items", [])) == 5, brief(r.get("data"), 120))
    r = admin_call("GET", "/shlx/hot-searches?scene=bogus")
    check("HOT-SEARCH-GET 非法 scene 被拒（40001）", r.get("code") == 40001, brief(r, 100))

    minimal_orig = [{"id": i["id"], "scene": i["scene"], "keyword": i["keyword"], "sort": i["sort"], "status": i["status"],
                     "startAt": i["startAt"], "endAt": i["endAt"]} for i in orig_items]
    r = admin_call("PUT", "/shlx/hot-searches", {})
    check("HOT-SEARCH-UPDATE 缺 items 被拒（40001）", r.get("code") == 40001 and "items" in str(r.get("msg")), brief(r, 120))
    r = admin_call("PUT", "/shlx/hot-searches", {"items": [{"scene": "bogus", "keyword": "x"}]})
    check("HOT-SEARCH-UPDATE 非法 scene 被拒（40001）", r.get("code") == 40001, brief(r, 100))
    r = admin_call("PUT", "/shlx/hot-searches", {"items": [{"scene": "global"}]})
    check("HOT-SEARCH-UPDATE 缺 keyword 被拒（40001）", r.get("code") == 40001, brief(r, 100))
    r = admin_call("PUT", "/shlx/hot-searches", {"items": [{"id": "999", "scene": "global", "keyword": "x"}]})
    check("HOT-SEARCH-UPDATE 不存在的 id 被拒（40401）", r.get("code") == 40401, brief(r, 100))
    r = admin_call("PUT", "/shlx/hot-searches", {"items": [{"scene": "global", "keyword": "x", "status": "bogus"}]})
    check("HOT-SEARCH-UPDATE 非法 status 被拒（40001）", r.get("code") == 40001, brief(r, 100))
    r = admin_call("PUT", "/shlx/hot-searches", {"items": [{"scene": "global", "keyword": "x", "startAt": "2026-12-31T00:00:00+08:00", "endAt": "2026-12-01T00:00:00+08:00"}]})
    check("HOT-SEARCH-UPDATE 生效开始晚于结束被拒（40001）", r.get("code") == 40001 and "晚于" in str(r.get("msg")), brief(r, 120))
    r = admin_call("PUT", "/shlx/hot-searches", {"items": [{"id": orig_items[0]["id"], "scene": "global", "keyword": "a"}, {"id": orig_items[0]["id"], "scene": "global", "keyword": "b"}]})
    check("HOT-SEARCH-UPDATE items 内 id 重复被拒（40001）", r.get("code") == 40001 and "重复" in str(r.get("msg")), brief(r, 120))
    r = admin_call("PUT", "/shlx/hot-searches", {"items": minimal_orig, "expectedUpdatedAt": "2020-01-01T00:00:00+08:00"})
    check("HOT-SEARCH-UPDATE 携带过期 expectedUpdatedAt 被拒（40902）", r.get("code") == 40902, brief(r, 120))

    # 新配置：墨尔本大学(1501) 停用；新增 4 条（新加坡正常 sort1 / 已过期 / 未开始 / 待删除 community sort9）；mall 礼包停用；其余保留
    melb_id = "9000000000000001501"
    mall_id = [i["id"] for i in minimal_orig if i["scene"] == "mall"][0]
    new_items = []
    for i in minimal_orig:
        if i["id"] == melb_id or i["id"] == mall_id:
            new_items.append(dict(i, status="disabled"))
        else:
            new_items.append(dict(i))
    new_items += [
        {"scene": "global", "keyword": "新加坡国立大学（示例）", "sort": 1, "status": "enabled"},
        {"scene": "global", "keyword": "已过期热词（示例）", "sort": 0, "status": "enabled", "startAt": None, "endAt": "2026-12-01T00:00:00+08:00"},
        {"scene": "global", "keyword": "未开始热词（示例）", "sort": 0, "status": "enabled", "startAt": "2027-01-01T00:00:00+08:00", "endAt": None},
        {"scene": "community", "keyword": "待删除热词（示例）", "sort": 9, "status": "enabled"},
    ]
    r = admin_call("PUT", "/shlx/hot-searches", {"items": new_items, "expectedUpdatedAt": orig_updated})
    cfg2 = r.get("data") or {}
    items2 = cfg2.get("items") or []
    u2 = cfg2.get("updatedAt")
    new_ids = {i["keyword"]: i["id"] for i in items2}
    statuses = {i["keyword"]: i["status"] for i in items2}
    check("HOT-SEARCH-UPDATE 全量覆盖保存成功：12 条（8+4），新热词获得 id，墨尔本大学/留学礼包 mapped disabled，updatedAt 更新",
          r.get("code") == 200 and len(items2) == 12 and new_ids.get("新加坡国立大学（示例）") and new_ids.get("已过期热词（示例）")
          and new_ids.get("未开始热词（示例）") and new_ids.get("待删除热词（示例）")
          and statuses.get("墨尔本大学") == "disabled" and statuses.get("留学礼包") == "disabled" and statuses.get("悉尼大学") == "enabled"
          and bool(u2) and u2 != orig_updated, brief([(i["scene"], i["keyword"], i["sort"], i["status"]) for i in items2], 320))
    rows = dbq("select scene, keyword, sort, status from slx_hot_search where tenant_id='000000' order by scene, sort, id")
    check("DB slx_hot_search：库存 12 条、enabled 落 published、disabled 落 offline",
          len(rows) == 12 and all(x["status"] == "offline" for x in rows if x["keyword"] in ("墨尔本大学", "留学礼包"))
          and all(x["status"] == "published" for x in rows if x["keyword"] not in ("墨尔本大学", "留学礼包")), brief([(x["keyword"], x["status"]) for x in rows], 220))

    r = hot("global")
    kws = [i.get("keyword") for i in (r.get("data") or {}).get("items", [])]
    check("App /app/search/hot?scene=global：按 sort 返回 5 个生效热词（新词第 1；停用/已过期/未开始 均不出现）",
          r.get("code") == 200 and kws == ["新加坡国立大学（示例）", "悉尼大学", "香港大学", "哥伦比亚大学", "教育学硕士"]
          and all(i.get("kind") == "global" and i.get("heat") is None for i in r["data"]["items"]), brief(kws, 160))
    r = hot("mall")
    check("App /app/search/hot?scene=mall：停用后返回空列表", r.get("code") == 200 and (r.get("data") or {}).get("items") == [], brief(r.get("data"), 100))
    r = hot("community")
    kws = [i.get("keyword") for i in (r.get("data") or {}).get("items", [])]
    check("App /app/search/hot?scene=community：原 2 条 + 新增待删除热词（sort 9 排最后）", r.get("code") == 200 and kws == ["澳洲留学", "申请经验", "待删除热词（示例）"], brief(kws, 120))
    sb = home_block("search")
    hk = (sb.get("items") or [{}])[0]
    check("App /app/home 搜索区 hotKeywords 与后台新配置一致（5 个）",
          hk.get("hotKeywords") == ["新加坡国立大学（示例）", "悉尼大学", "香港大学", "哥伦比亚大学", "教育学硕士"], brief(hk, 160))

    # 删除「待删除热词」并携带 updatedAt 做并发校验（成功）：其余 11 条 id 不变
    del_id = new_ids["待删除热词（示例）"]
    items_b = [{"id": i["id"], "scene": i["scene"], "keyword": i["keyword"], "sort": i["sort"], "status": i["status"],
                "startAt": i["startAt"], "endAt": i["endAt"]} for i in items2 if i["keyword"] != "待删除热词（示例）"]
    r = admin_call("PUT", "/shlx/hot-searches", {"items": items_b, "expectedUpdatedAt": u2})
    items3 = (r.get("data") or {}).get("items") or []
    u3 = (r.get("data") or {}).get("updatedAt")
    check("HOT-SEARCH-UPDATE 携带最新 expectedUpdatedAt 保存通过：删除待删除热词后 11 条、其余 id 不变、updatedAt 前进",
          r.get("code") == 200 and len(items3) == 11 and all(i["id"] != del_id for i in items3)
          and sorted(i["id"] for i in items3) == sorted(i["id"] for i in items2 if i["id"] != del_id) and bool(u3) and u3 != u2, brief(len(items3), 20))
    rows = dbq("select count(*) c from slx_hot_search where tenant_id='000000'")
    check("DB slx_hot_search：全量覆盖删除后剩 11 条（待删除热词行已物理删除）", rows[0]["c"] == 11, brief(rows, 60))
    r = hot("community")
    kws = [i.get("keyword") for i in (r.get("data") or {}).get("items", [])]
    check("App /app/search/hot?scene=community 待删除热词移除后回到 2 条", kws == ["澳洲留学", "申请经验"], brief(kws, 80))

    # 恢复原始 8 条配置（保留原 id）
    r = admin_call("PUT", "/shlx/hot-searches", {"items": minimal_orig, "expectedUpdatedAt": u3, "remark": "EVD008 自验后恢复"})
    items4 = (r.get("data") or {}).get("items") or []
    check("HOT-SEARCH-UPDATE 恢复原始 8 条配置成功（id 与原始一致）", r.get("code") == 200 and len(items4) == 8
          and sorted(i["id"] for i in items4) == sorted(i["id"] for i in minimal_orig) and all(i["status"] == "enabled" for i in items4), brief(len(items4), 20))
    r = hot("global")
    kws = [i.get("keyword") for i in (r.get("data") or {}).get("items", [])]
    check("恢复后 App /app/search/hot?scene=global 回到种子 5 词", kws == ["墨尔本大学", "悉尼大学", "香港大学", "哥伦比亚大学", "教育学硕士"], brief(kws, 120))
    r = hot("mall")
    check("恢复后 App /app/search/hot?scene=mall 恢复 1 条（留学礼包）", [i.get("keyword") for i in (r.get("data") or {}).get("items", [])] == ["留学礼包"], brief(r.get("data"), 100))
    hk = (home_block("search").get("items") or [{}])[0]
    check("恢复后 App /app/home 搜索区 hotKeywords 回到种子 5 词", hk.get("hotKeywords") == ["墨尔本大学", "悉尼大学", "香港大学", "哥伦比亚大学", "教育学硕士"], brief(hk, 120))
    r = admin_call("PUT", "/shlx/hot-searches", {"items": minimal_orig, "expectedUpdatedAt": orig_updated, "remark": "stale"})
    check("恢复后携带旧 expectedUpdatedAt 保存被拒（40902 并发保护）", r.get("code") == 40902, brief(r, 120))

    # ---------------------------------------------------------------- 清理测试数据
    with conn.cursor() as cur:
        for bid in created["service_plan"]:
            cur.execute("delete from slx_content_version where tenant_id='000000' and biz_type='service_plan' and biz_id=%s", (bid,))
            cur.execute("delete from slx_service_plan where id=%s", (bid,))
        for bid in created["lecture"]:
            cur.execute("delete from slx_content_version where tenant_id='000000' and biz_type='lecture' and biz_id=%s", (bid,))
            cur.execute("delete from slx_lecture where id=%s", (bid,))
        for bid in created["topic"]:
            cur.execute("delete from slx_topic where id=%s", (bid,))

    kk = home_block("kingkong", "HIGH_SCHOOL")
    check("清理测试数据后 App 首页金刚区回到 6 个入口（测试服务方案已删除）", [i.get("entryId") for i in kk.get("items", [])] == ["universities", "rankings", "cases", "majors", "lectures", "ai"], brief([i.get("entryId") for i in kk.get("items", [])], 120))
    lblock = home_block("lectures")
    check("清理测试数据后 App 首页科研讲座回到种子 1 条", [i.get("lectureId") for i in lblock.get("items", [])] == ["9000000000000001801"], brief([i.get("title") for i in lblock.get("items", [])], 120))

    sp_c = dbq("select count(*) c from slx_service_plan where tenant_id='000000'")[0]["c"]
    le_c = dbq("select count(*) c from slx_lecture where tenant_id='000000'")[0]["c"]
    to_c = dbq("select count(*) c from slx_topic where tenant_id='000000'")[0]["c"]
    hs_c = dbq("select count(*) c from slx_hot_search where tenant_id='000000'")[0]["c"]
    cv_c = dbq("select count(*) c from slx_content_version where tenant_id='000000'")[0]["c"]
    check("DB 复核（清理后基线）：服务方案 0、科研讲座 1、话题 2、搜索热词 8、content_version 0",
          sp_c == 0 and le_c == 1 and to_c == 2 and hs_c == 8 and cv_c == 0, f"sp={sp_c} lecture={le_c} topic={to_c} hot={hs_c} cv={cv_c}")
    residual = dbq("select (select count(*) from slx_service_plan where name like 'EVD008%%') a, (select count(*) from slx_lecture where title like 'EVD008%%') b, (select count(*) from slx_topic where name like 'EVD008%%') c, (select count(*) from slx_hot_search where keyword like '%%示例%%') d")[0]
    check("DB 复核：无 EVD008 前缀行、无「示例」热词残留", residual["a"] == 0 and residual["b"] == 0 and residual["c"] == 0 and residual["d"] == 0, brief(residual, 100))
    hs_status = dbq("select count(*) c from slx_hot_search where tenant_id='000000' and status='published'")[0]["c"]
    check("DB 复核：搜索热词 8 条全部 status=published（与种子一致）", hs_status == 8, f"published={hs_status}")

    print("\n== 汇总：断言 %d 条，失败 %d 条 ==" % (STEP[0], len(FAILS)))
    if FAILS:
        for f in FAILS:
            print("FAILED:", f)
        sys.exit(1)
    print("ALL PASS")


if __name__ == "__main__":
    main()