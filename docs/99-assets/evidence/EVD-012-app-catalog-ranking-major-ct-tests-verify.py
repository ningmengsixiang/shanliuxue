#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""EVD-012：闪留学 App 院校/联盟/院系/排名/专业/学分转化/录取率测试/其他测试（第九切片 S9，19 个 op）全链路验证脚本。

覆盖：
  UNIV-003 院系列表（院系/专业/本硕博项目数，stage 筛选）、UNIV-004 院系详情（本硕博项目）、
  UNIV-005 联盟列表、UNIV-006 联盟详情（成员顺序）、UNIV-007 院校讨论（归属/综合与最新排序/分页）、
  UNIV-008 院校关联名师（分页）；RANK-001 排名榜单列表（搜索/类型/年份/分页）、RANK-002 榜单详情（名次/简介/分页）；
  MAJOR-001 专业列表（搜索/门类/学科/分页）、MAJOR-002 专业详情（定义/分支/课程/就业/岗位薪资及授权来源）；
  CT-001 学分转化项目列表（国家/专业/排序/分页）、CT-002 项目详情（含 serviceQrAvailable）；
  LEAD-001 提交留资（幂等键、手机号加密脱敏、来源解析、目标院校回填）；
  RATE-001 录取率测试入口（参与人数/滚动播报/大家都在测）、RATE-005 脱敏分享（不含姓名与成绩明细）；
  OTHER-001 其他测试列表（开关与配置门槛）、OTHER-002 题目（不暴露分值）、OTHER-003 提交答题出结果并落库、
  OTHER-004 历史结果（仅本人）。

运行：PYTHONPATH=/tmp/pylib python3 verify_s9.py http://127.0.0.1:8086
结尾按本次创建的 userId / 临时 ID 精确清理并复核 DB 基线。
"""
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
AGREEMENT_USER = "9000000000000000001"
AGREEMENT_PRIVACY = "9000000000000000002"
SEED_UNIV_MELB = "9000000000000000101"
SEED_UNIV_SYD = "9000000000000000102"
SEED_UNIV_HKU = "9000000000000000103"
SEED_UNIV_COLUMBIA = "9000000000000000104"
TEMP_POST_ID = 9000000000000009994
TEMP_TEST_ID = 9000000000000009993

FAILS = []
STEP = [0]
TEST_USERS = []
OTHER_TEST_SWITCH_BEFORE = [None]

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
        "lead": dbq("select count(*) c from slx_lead")[0]["c"],
        "rate_record": dbq("select count(*) c from slx_rate_test_record")[0]["c"],
        "other_record": dbq("select count(*) c from slx_other_test_record")[0]["c"],
        "other_test": dbq("select count(*) c from slx_other_test")[0]["c"],
        "other_question": dbq("select count(*) c from slx_other_test_question")[0]["c"],
        "other_band": dbq("select count(*) c from slx_other_test_result_band")[0]["c"],
        "post": dbq("select count(*) c from slx_post")[0]["c"],
        "switch": dbq("select count(*) c from slx_feature_switch")[0]["c"],
        "other_test_on": dbq("select enabled from slx_feature_switch where switch_key = 'other_test'")[0]["enabled"],
    }


def cleanup():
    for uid in TEST_USERS:
        for table in ["slx_app_consent", "slx_app_checkin", "slx_points_ledger", "slx_user_task_progress",
                      "slx_app_device_token", "slx_user_status_log", "slx_app_interaction", "slx_app_school_choice",
                      "slx_rate_test_record", "slx_other_test_record"]:
            dbex(f"delete from {table} where user_id = %s", (uid,))
        dbex("delete from slx_app_follow where follower_id = %s or target_id = %s", (uid, uid))
        dbex("delete from slx_post where author_id = %s", (uid,))
        dbex("delete from slx_lead where create_by = %s", (uid,))
        dbex("delete from slx_app_user where id = %s", (uid,))
    dbex("delete from slx_post where id = %s", (TEMP_POST_ID,))
    dbex("delete from slx_other_test where id = %s", (TEMP_TEST_ID,))
    if OTHER_TEST_SWITCH_BEFORE[0] is not None:
        dbex("update slx_feature_switch set enabled = %s where tenant_id = %s and switch_key = 'other_test'",
             (OTHER_TEST_SWITCH_BEFORE[0], TENANT))
    # 清理本次 Redis 幂等键
    keys = subprocess.run(["redis-cli", "-a", "ruoyi123", "-n", "2", "--no-auth-warning", "--scan",
                           "--pattern", "shlx:app:lead:idem:*"], capture_output=True, text=True).stdout.split()
    for k in keys:
        redis_cli("DEL", k)


def main():
    print(f"== EVD-012 App 院校/排名/专业/学分转化/测试（S9）自验 BASE={BASE} ==")
    base_counts = counts()
    print("清理前基线:", base_counts)
    sw = dbq("select enabled from slx_feature_switch where tenant_id = %s and switch_key = 'other_test'", (TENANT,))
    OTHER_TEST_SWITCH_BEFORE[0] = sw[0]["enabled"] if sw else None

    phone = "139" + str(int(time.time()))[-8:]
    r = sms_login(phone)
    assert r.get("code") == 200, brief(r)
    d = r["data"]
    tk = d["tokens"]["accessToken"]
    uid = int(d["user"]["userId"])
    TEST_USERS.append(uid)
    r = call("PUT", "/app/me/identity", {"identity": "undergraduate", "confirm": True}, token=tk)
    check("前置：新用户短信登录并选择学生身份（undergraduate）", r.get("code") == 200 and (r.get("data") or {}).get("identity") == "UNDERGRADUATE", brief(r.get("data"), 120))
    print(f"测试用户 phone={phone} userId={uid}")

    # ================================================================ UNIV-003 / UNIV-004
    print("\n---- 1. 院系列表与详情（UNIV-003/004）----")
    r = call("GET", f"/app/universities/{SEED_UNIV_MELB}/faculties")
    d = r.get("data") or {}
    facs = d.get("items") or []
    counts_ = d.get("counts") or {}
    edu_ok = len(facs) == 2 and facs[0].get("facultyId") == "9000000000000001511" and facs[0].get("nameZh") == "教育学院" \
        and facs[0].get("majorCount") == 1 and facs[0].get("bachelorProgramCount") == 1 \
        and facs[0].get("masterProgramCount") == 1 and facs[0].get("doctorateProgramCount") == 1
    check("UNIV-003 墨尔本大学院系列表：2 个院系，教育学院本硕博项目数 1/1/1、专业数 1", r.get("code") == 200 and edu_ok, brief(facs, 320))
    cs = facs[1] if len(facs) > 1 else {}
    check("UNIV-003 计算机学院：majorCount=1、硕士项目 1、本科/博士 0、nameEn 非空",
          cs.get("nameZh") == "计算机与信息系统学院" and cs.get("nameEn") == "School of Computing and Information Systems"
          and cs.get("majorCount") == 1 and cs.get("masterProgramCount") == 1
          and cs.get("bachelorProgramCount") == 0 and cs.get("doctorateProgramCount") == 0, brief(cs, 220))
    check("UNIV-003 院校汇总 counts：facultyCount=2、majorCount=2、本科 1 / 硕士 2 / 博士 1",
          counts_ == {"facultyCount": 2, "majorCount": 2, "bachelorProgramCount": 1, "masterProgramCount": 2, "doctorateProgramCount": 1},
          brief(counts_, 160))
    r = call("GET", f"/app/universities/{SEED_UNIV_MELB}/faculties?stage=master")
    check("UNIV-003 stage=master 返回 2 个院系", r.get("code") == 200 and len((r.get("data") or {}).get("items") or []) == 2)
    r = call("GET", f"/app/universities/{SEED_UNIV_MELB}/faculties?stage=bachelor")
    its = (r.get("data") or {}).get("items") or []
    check("UNIV-003 stage=bachelor 仅返回有本科项目的教育学院",
          r.get("code") == 200 and len(its) == 1 and its[0].get("nameZh") == "教育学院", brief(its, 160))
    r = call("GET", f"/app/universities/{SEED_UNIV_MELB}/faculties?stage=phd")
    check("UNIV-003 非法 stage 返回 400", r.get("code") == 400, brief(r, 100))
    r = call("GET", "/app/universities/999999/faculties")
    check("UNIV-003 不存在院校返回 404", r.get("code") == 404, brief(r, 100))
    r = call("GET", "/app/universities/abc/faculties")
    check("UNIV-003 非法院校 id 返回 404", r.get("code") == 404, brief(r, 100))

    r = call("GET", "/app/faculties/9000000000000001511")
    d = r.get("data") or {}
    progs = d.get("programs") or []
    levels = sorted([p.get("degreeLevel") for p in progs])
    check("UNIV-004 教育学院详情：名称/英文名/简介/院校/数量统计",
          r.get("code") == 200 and d.get("nameZh") == "教育学院" and d.get("nameEn") == "Faculty of Education"
          and d.get("intro") and d.get("universityId") == SEED_UNIV_MELB and d.get("universityName") == "墨尔本大学"
          and (d.get("counts") or {}).get("bachelorProgramCount") == 1
          and (d.get("counts") or {}).get("masterProgramCount") == 1
          and (d.get("counts") or {}).get("doctorateProgramCount") == 1, brief(d, 260))
    check("UNIV-004 项目列表含本科/硕士/博士 3 个项目（按 degreeLevel）",
          len(progs) == 3 and levels == ["bachelor", "doctorate", "master"], brief(levels, 100))
    master = next((p for p in progs if p.get("degreeLevel") == "master"), {})
    check("UNIV-004 硕士项目字段：名称/院校/标签/学制/学费（非 USD/CNY 文本原样透出 tuitionText，tuition=null）",
          master.get("programId") == "9000000000000001301" and master.get("name") == "Master of Education"
          and master.get("universityName") == "墨尔本大学" and master.get("tags") == ["教育"]
          and master.get("duration") == "2 年" and master.get("tuition") is None
          and master.get("tuitionText") == "约 4 万澳元/年（示例）", brief(master, 260))
    r = call("GET", "/app/faculties/999999")
    check("UNIV-004 不存在院系返回 404", r.get("code") == 404, brief(r, 100))
    r = call("GET", "/app/faculties/abc")
    check("UNIV-004 非法院系 id 返回 404", r.get("code") == 404, brief(r, 100))

    # ================================================================ UNIV-005 / UNIV-006
    print("\n---- 2. 院校联盟列表与详情（UNIV-005/006）----")
    r = call("GET", "/app/leagues")
    items = (r.get("data") or {}).get("items") or []
    check("UNIV-005 联盟列表固定三个入口且顺序正确（常春藤/罗素/U15）",
          r.get("code") == 200 and [i.get("nameZh") for i in items] == ["常春藤联盟", "罗素大学集团", "U15 大学联盟"]
          and all(i.get("nameEn") and i.get("intro") for i in items), brief(items, 320))
    check("UNIV-005 成员数与配置一致（1/2/1），logoUrl 为空时返回 null",
          [i.get("memberCount") for i in items] == [1, 2, 1] and all(i.get("logoUrl") is None for i in items))
    r = call("GET", "/app/leagues/9000000000000001402")
    d = r.get("data") or {}
    members = d.get("members") or []
    check("UNIV-006 罗素大学集团详情：名称/简介/成员数 2", r.get("code") == 200 and d.get("nameZh") == "罗素大学集团" and d.get("memberCount") == 2 and d.get("intro"), brief(d, 220))
    check("UNIV-006 成员院校按配置 sort 升序（墨尔本大学 → 悉尼大学）",
          [m.get("nameZh") for m in members] == ["墨尔本大学", "悉尼大学"]
          and all(m.get("universityId") and m.get("nameEn") for m in members), brief(members, 280))
    r = call("GET", "/app/leagues/999999")
    check("UNIV-006 不存在联盟返回 404", r.get("code") == 404, brief(r, 100))

    # ================================================================ UNIV-007
    print("\n---- 3. 院校讨论（UNIV-007）----")
    dbex("""insert into slx_post (id, tenant_id, author_id, title, content, category_code, topic_ids, status, review_status,
            like_count, comment_count, favorite_count, browse_count, is_featured, university_id, published_at, create_time, update_time)
            values (%s, %s, %s, %s, %s, 'PREPARE', '[9000000000000001701]', 'published', 'approved', 0, 0, 0, 0, 0, %s, now(3), now(3), now(3))""",
         (TEMP_POST_ID, TENANT, uid, "EVD-012 临时讨论帖", "用于院校讨论排序与分页验证的临时帖子", 9000000000000000101))
    r = call("GET", f"/app/universities/{SEED_UNIV_MELB}/discussions")
    d = r.get("data") or {}
    items = d.get("items") or []
    check("UNIV-007 墨尔本大学讨论：2 条已发布过审帖子，综合排序置顶高赞帖",
          r.get("code") == 200 and d.get("total") == 2 and len(items) == 2
          and items[0].get("postId") == "9000000000000001751" and items[1].get("postId") == str(TEMP_POST_ID), brief(items, 300))
    first = items[0] if items else {}
    check("UNIV-007 讨论摘要字段：authorName/头像/点赞/评论/分类/话题标签/时间/liked/favorited",
          first.get("authorName") == "林同学" and first.get("likeCount") == 12 and first.get("commentCount") == 3
          and first.get("category") == "PREPARE" and first.get("topicTags") == ["澳洲留学"]
          and first.get("contentStatus") == "PUBLISHED" and first.get("publishedAt")
          and first.get("liked") is False and first.get("favorited") is False, brief(first, 300))
    r = call("GET", f"/app/universities/{SEED_UNIV_MELB}/discussions?sort=最新&limit=1")
    d = r.get("data") or {}
    items = d.get("items") or []
    check("UNIV-007 sort=最新 + limit=1：首条为最新临时帖，hasMore=true, nextCursor=1",
          r.get("code") == 200 and len(items) == 1 and items[0].get("postId") == str(TEMP_POST_ID)
          and d.get("hasMore") is True and d.get("nextCursor") == "1" and d.get("total") == 2, brief(d, 240))
    r = call("GET", f"/app/universities/{SEED_UNIV_MELB}/discussions?sort=latest&limit=1&cursor=1")
    d = r.get("data") or {}
    items = d.get("items") or []
    check("UNIV-007 第二页：剩余 1 条（seed 帖），hasMore=false, nextCursor=null",
          r.get("code") == 200 and len(items) == 1 and items[0].get("postId") == "9000000000000001751"
          and d.get("hasMore") is False and d.get("nextCursor") is None, brief(d, 200))
    r = call("GET", f"/app/universities/{SEED_UNIV_HKU}/discussions")
    d = r.get("data") or {}
    check("UNIV-007 香港大学暂无讨论：items=[]、total=0、hasMore=false",
          r.get("code") == 200 and d.get("items") == [] and d.get("total") == 0 and d.get("hasMore") is False, brief(d, 120))
    r = call("GET", "/app/universities/999999/discussions")
    check("UNIV-007 不存在院校返回 404", r.get("code") == 404, brief(r, 100))

    # ================================================================ UNIV-008
    print("\n---- 4. 院校关联名师（UNIV-008）----")
    r = call("GET", f"/app/universities/{SEED_UNIV_MELB}/teachers")
    d = r.get("data") or {}
    items = d.get("items") or []
    ids = [i.get("teacherId") for i in items]
    chen = next((i for i in items if i.get("teacherId") == "9000000000000000201"), {})
    check("UNIV-008 墨尔本大学关联名师：包含陈立（认证通过、擅长院校匹配）",
          r.get("code") == 200 and "9000000000000000201" in ids and chen.get("name") == "陈立"
          and chen.get("verified") is True and chen.get("city") and isinstance(chen.get("tags"), list), brief(items, 320))
    check("UNIV-008 名师摘要字段：followerCount/expertiseCountries/expertiseBusiness 齐全",
          isinstance(chen.get("followerCount"), int) and chen.get("expertiseCountries") == ["AU", "HK"]
          and chen.get("expertiseBusiness") == ["留学规划", "选校定位"], brief(chen, 260))
    total_hku = ((call("GET", f"/app/universities/{SEED_UNIV_HKU}/teachers").get("data") or {}).get("total"))
    r = call("GET", f"/app/universities/{SEED_UNIV_HKU}/teachers?limit=1")
    d = r.get("data") or {}
    check("UNIV-008 limit=1 分页（香港大学 2 位名师）：items=1、hasMore=true、nextCursor=1",
          r.get("code") == 200 and len(d.get("items") or []) == 1 and d.get("hasMore") is True and d.get("nextCursor") == "1"
          and d.get("total") == total_hku and total_hku >= 2, brief(d, 200))
    r = call("GET", f"/app/universities/{SEED_UNIV_COLUMBIA}/teachers")
    ids = [i.get("teacherId") for i in ((r.get("data") or {}).get("items") or [])]
    check("UNIV-008 哥伦比亚大学关联名师包含周岚（9000000000000000202）", r.get("code") == 200 and "9000000000000000202" in ids, brief(ids, 120))
    r = call("GET", "/app/universities/999999/teachers")
    check("UNIV-008 不存在院校返回 404", r.get("code") == 404, brief(r, 100))

    # ================================================================ RANK-001 / RANK-002
    print("\n---- 5. 排名榜单列表与详情（RANK-001/002）----")
    r = call("GET", "/app/ranking-boards")
    d = r.get("data") or {}
    items = d.get("items") or []
    b1 = next((i for i in items if i.get("boardId") == "9000000000000001901"), {})
    check("RANK-001 榜单列表：200 且含世界大学排名榜（boardId 1901，QS，2026，已匹配院校数 4）",
          r.get("code") == 200 and d.get("total") == 2 and b1.get("name") == "2026 QS 世界大学排名（示例）"
          and b1.get("institutionName") == "QS" and b1.get("year") == 2026 and b1.get("universityCount") == 4
          and b1.get("institutionLogoUrl") is None, brief(items, 320))
    r = call("GET", "/app/ranking-boards?keyword=QS")
    check("RANK-001 keyword=QS 命中 2 个榜单", r.get("code") == 200 and len((r.get("data") or {}).get("items") or []) == 2)
    r = call("GET", "/app/ranking-boards?keyword=不存在的榜单")
    check("RANK-001 keyword 无匹配返回 0 条", r.get("code") == 200 and (r.get("data") or {}).get("items") == [] and r["data"].get("total") == 0)
    r = call("GET", "/app/ranking-boards?type=世界")
    its = (r.get("data") or {}).get("items") or []
    check("RANK-001 type=世界（scope=WORLD）仅返回世界榜 1901", r.get("code") == 200 and [i.get("boardId") for i in its] == ["9000000000000001901"], brief(its, 200))
    r = call("GET", "/app/ranking-boards?type=大学")
    its = (r.get("data") or {}).get("items") or []
    check("RANK-001 type=大学（category=university）仅返回亚洲大学榜 1902", r.get("code") == 200 and [i.get("boardId") for i in its] == ["9000000000000001902"], brief(its, 200))
    r = call("GET", "/app/ranking-boards?type=综合排名&year=2026")
    its = (r.get("data") or {}).get("items") or []
    check("RANK-001 type=综合排名 + year=2026 返回 1901", r.get("code") == 200 and [i.get("boardId") for i in its] == ["9000000000000001901"])
    r = call("GET", "/app/ranking-boards?year=2025")
    check("RANK-001 year=2025 无榜单", r.get("code") == 200 and (r.get("data") or {}).get("items") == [])
    r = call("GET", "/app/ranking-boards?limit=1")
    d = r.get("data") or {}
    check("RANK-001 limit=1 分页：hasMore=true、nextCursor=1、total=2",
          r.get("code") == 200 and len(d.get("items") or []) == 1 and d.get("hasMore") is True and d.get("nextCursor") == "1" and d.get("total") == 2, brief(d, 200))

    r = call("GET", "/app/ranking-boards/9000000000000001901")
    d = r.get("data") or {}
    items = d.get("items") or []
    intro = d.get("intro") or {}
    check("RANK-002 榜单详情：名称/机构/年份/院校数/简介对象（introRich/source/category/scope）",
          r.get("code") == 200 and d.get("name") == "2026 QS 世界大学排名（示例）" and d.get("institutionName") == "QS"
          and d.get("year") == 2026 and d.get("universityCount") == 4 and "QS 世界大学排名" in (intro.get("introRich") or "")
          and intro.get("category") == "comprehensive" and intro.get("scope") == "WORLD" and intro.get("publisher") == "QS", brief(d, 320))
    check("RANK-002 名次列表按 rank 升序：13 墨尔本 / 17 香港 / 18 悉尼 / 34 哥伦比亚，含英文名与国家",
          [(i.get("rank"), i.get("nameZh")) for i in items] == [(13, "墨尔本大学"), (17, "香港大学"), (18, "悉尼大学"), (34, "哥伦比亚大学")]
          and items[0].get("universityId") == SEED_UNIV_MELB and items[0].get("nameEn") == "The University of Melbourne"
          and items[0].get("country") == "AU", brief(items, 420))
    r = call("GET", "/app/ranking-boards/9000000000000001901?limit=2")
    d = r.get("data") or {}
    check("RANK-002 limit=2 分页：items=2、hasMore=true、nextCursor=2、total=4",
          r.get("code") == 200 and [i.get("rank") for i in (d.get("items") or [])] == [13, 17]
          and d.get("hasMore") is True and d.get("nextCursor") == "2" and d.get("total") == 4, brief(d, 200))
    r = call("GET", "/app/ranking-boards/9000000000000001901?limit=2&cursor=2")
    d = r.get("data") or {}
    check("RANK-002 第二页：items rank [18,34]、hasMore=false、nextCursor=null",
          r.get("code") == 200 and [i.get("rank") for i in (d.get("items") or [])] == [18, 34]
          and d.get("hasMore") is False and d.get("nextCursor") is None, brief(d, 160))
    r = call("GET", "/app/ranking-boards/999999")
    check("RANK-002 不存在榜单返回 404", r.get("code") == 404, brief(r, 100))
    r = call("GET", "/app/ranking-boards/abc")
    check("RANK-002 非法榜单 id 返回 404", r.get("code") == 404, brief(r, 100))

    # ================================================================ MAJOR-001 / MAJOR-002
    print("\n---- 6. 专业列表与详情（MAJOR-001/002）----")
    r = call("GET", "/app/majors")
    d = r.get("data") or {}
    items = d.get("items") or []
    check("MAJOR-001 专业列表：4 个已发布专业按 sort 升序（教育学/计算机科学/商学/数据科学）",
          r.get("code") == 200 and d.get("total") == 4 and [i.get("nameZh") for i in items] == ["教育学", "计算机科学", "商学", "数据科学"]
          and items[0].get("nameEn") == "Education" and items[0].get("category") == "EDUCATION" and items[0].get("discipline") == "EDU", brief(items, 320))
    r = call("GET", "/app/majors?keyword=教育")
    its = (r.get("data") or {}).get("items") or []
    check("MAJOR-001 keyword=教育 命中教育学", r.get("code") == 200 and [i.get("nameZh") for i in its] == ["教育学"])
    r = call("GET", "/app/majors?keyword=Computer")
    its = (r.get("data") or {}).get("items") or []
    check("MAJOR-001 keyword=Computer 命中计算机科学（英文名匹配）", r.get("code") == 200 and [i.get("nameZh") for i in its] == ["计算机科学"])
    r = call("GET", "/app/majors?category=COMPUTER")
    its = (r.get("data") or {}).get("items") or []
    check("MAJOR-001 category=COMPUTER 命中计算机科学+数据科学", r.get("code") == 200 and [i.get("nameZh") for i in its] == ["计算机科学", "数据科学"])
    r = call("GET", "/app/majors?discipline=edu")
    its = (r.get("data") or {}).get("items") or []
    check("MAJOR-001 discipline=edu 命中教育学", r.get("code") == 200 and [i.get("nameZh") for i in its] == ["教育学"])
    r = call("GET", "/app/majors?limit=2")
    d = r.get("data") or {}
    check("MAJOR-001 limit=2 分页：items=2、hasMore=true、nextCursor=2",
          r.get("code") == 200 and len(d.get("items") or []) == 2 and d.get("hasMore") is True and d.get("nextCursor") == "2" and d.get("total") == 4)

    r = call("GET", "/app/majors/9000000000000001601")
    d = r.get("data") or {}
    careers = d.get("careers") or []
    check("MAJOR-002 教育学详情：定义/分支/经典课程/就业形势",
          r.get("code") == 200 and d.get("nameZh") == "教育学" and d.get("nameEn") == "Education"
          and "一级学科" in (d.get("definition") or "") and len(d.get("branches") or []) == 2
          and len(d.get("classicCourses") or []) == 3 and "教育管理" in (d.get("employment") or ""), brief(d, 320))
    c0 = careers[0] if careers else {}
    salary = c0.get("averageSalary") or {}
    check("MAJOR-002 岗位薪资：title/titleEn/averageSalary(USD 两位小数, sourceName/sourceYear)/sourceName/sourceYear",
          len(careers) == 1 and c0.get("title") == "教育管理专员" and c0.get("titleEn") == "Education Administrator"
          and salary.get("amount") == "58000.00" and salary.get("currency") == "USD"
          and salary.get("sourceName") == "QS 毕业生薪资报告（示例）" and salary.get("sourceYear") == 2026
          and c0.get("sourceName") == "QS 毕业生薪资报告（示例）" and c0.get("sourceYear") == 2026, brief(careers, 360))
    r = call("GET", "/app/majors/9000000000000001602")
    d = r.get("data") or {}
    c = (d.get("careers") or [{}])[0]
    check("MAJOR-002 计算机科学详情：薪资 98000.00 USD、分支/课程非空",
          r.get("code") == 200 and (c.get("averageSalary") or {}).get("amount") == "98000.00"
          and len(d.get("branches") or []) == 2 and len(d.get("classicCourses") or []) == 3, brief(c, 220))
    r = call("GET", "/app/majors/999999")
    check("MAJOR-002 不存在专业返回 404", r.get("code") == 404, brief(r, 100))
    r = call("GET", "/app/majors/abc")
    check("MAJOR-002 非法专业 id 返回 404", r.get("code") == 404, brief(r, 100))

    # ================================================================ CT-001 / CT-002
    print("\n---- 7. 学分转化（CT-001/002）----")
    r = call("GET", "/app/credit-transfer/projects")
    d = r.get("data") or {}
    items = d.get("items") or []
    p1 = items[0] if items else {}
    check("CT-001 学分转化项目列表：3 个项目、按 sort 升序、公立/私立与 CNY 服务费",
          r.get("code") == 200 and d.get("total") == 3 and [i.get("projectId") for i in items] == ["9000000000000002441", "9000000000000002442", "9000000000000002443"]
          and p1.get("name") == "墨尔本大学教育学学分转化项目" and p1.get("universityName") == "墨尔本大学"
          and p1.get("ownership") == "PUBLIC" and (p1.get("serviceFee") or {}).get("amount") == "19800.00"
          and (p1.get("serviceFee") or {}).get("currency") == "CNY" and p1.get("country") == "AU" and p1.get("region") == "AU"
          and items[2].get("ownership") == "PRIVATE", brief(items, 360))
    r = call("GET", "/app/credit-transfer/projects?country=us")
    its = (r.get("data") or {}).get("items") or []
    check("CT-001 country=us 命中哥伦比亚大学项目（PRIVATE，29800.00 CNY）",
          r.get("code") == 200 and [i.get("projectId") for i in its] == ["9000000000000002443"]
          and its[0].get("serviceFee", {}).get("amount") == "29800.00" and its[0].get("serviceFee", {}).get("currency") == "CNY")
    r = call("GET", "/app/credit-transfer/projects?country=AU")
    check("CT-001 country=AU 命中 2 个澳洲项目", r.get("code") == 200 and len((r.get("data") or {}).get("items") or []) == 2)
    r = call("GET", "/app/credit-transfer/projects?major=教育")
    its = (r.get("data") or {}).get("items") or []
    check("CT-001 major=教育 命中墨尔本教育学项目", r.get("code") == 200 and [i.get("projectId") for i in its] == ["9000000000000002441"], brief(its, 160))
    r = call("GET", "/app/credit-transfer/projects?sort=fee_asc")
    its = (r.get("data") or {}).get("items") or []
    check("CT-001 sort=fee_asc 服务费升序（16800 → 19800 → 29800）",
          r.get("code") == 200 and [i.get("serviceFee", {}).get("amount") for i in its] == ["16800.00", "19800.00", "29800.00"], brief(its, 200))
    r = call("GET", "/app/credit-transfer/projects?sort=fee_desc")
    its = (r.get("data") or {}).get("items") or []
    check("CT-001 sort=fee_desc 服务费降序（29800 → 19800 → 16800）",
          r.get("code") == 200 and [i.get("serviceFee", {}).get("amount") for i in its] == ["29800.00", "19800.00", "16800.00"])
    r = call("GET", "/app/credit-transfer/projects?limit=2")
    d = r.get("data") or {}
    check("CT-001 limit=2 分页：items=2、hasMore=true、nextCursor=2",
          r.get("code") == 200 and len(d.get("items") or []) == 2 and d.get("hasMore") is True and d.get("nextCursor") == "2")

    r = call("GET", "/app/credit-transfer/projects/9000000000000002441")
    d = r.get("data") or {}
    check("CT-002 项目详情：名称/简介/院校 id/serviceQrAvailable 布尔（默认无二维码=false）",
          r.get("code") == 200 and d.get("projectId") == "9000000000000002441" and "教育背景" in (d.get("intro") or "")
          and d.get("universityId") == SEED_UNIV_MELB and d.get("serviceQrAvailable") is False, brief(d, 260))
    r = call("GET", "/app/credit-transfer/projects/999999")
    check("CT-002 不存在项目返回 404", r.get("code") == 404, brief(r, 100))
    r = call("GET", "/app/credit-transfer/projects/abc")
    check("CT-002 非法项目 id 返回 404", r.get("code") == 404, brief(r, 100))

    # ================================================================ LEAD-001
    print("\n---- 8. 留资提交（LEAD-001）----")
    lead_body = {"name": "EVD-012 测试留资", "phone": "13800138000", "sourceType": "CREDIT_TRANSFER",
                 "sourceId": "9000000000000002441", "note": "想了解学分转化"}
    r = call("POST", "/app/leads", lead_body, headers={"Idempotency-Key": "evd012-nokey"})
    check("LEAD-001 未登录返回 401", r.get("code") == 401, brief(r, 100))
    r = call("POST", "/app/leads", lead_body, token=tk)
    check("LEAD-001 缺少 Idempotency-Key 返回 400", r.get("code") == 400, brief(r, 100))
    key1 = "evd012-lead-" + str(uid)
    r = call("POST", "/app/leads", {**lead_body, "phone": "12345"}, token=tk, headers={"Idempotency-Key": key1})
    check("LEAD-001 手机号格式错误返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/leads", {**lead_body, "name": ""}, token=tk, headers={"Idempotency-Key": key1})
    check("LEAD-001 姓名缺失返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/leads", {**lead_body, "sourceType": "UNKNOWN"}, token=tk, headers={"Idempotency-Key": key1})
    check("LEAD-001 来源类型不合法返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/leads", {**lead_body, "sourceId": "999999"}, token=tk, headers={"Idempotency-Key": key1})
    check("LEAD-001 学分转化项目不存在返回 400", r.get("code") == 400, brief(r, 100))

    r = call("POST", "/app/leads", lead_body, token=tk, headers={"Idempotency-Key": key1})
    d = r.get("data") or {}
    lead_id = d.get("leadId")
    check("LEAD-001 学分转化留资成功：返回 leadId + success=true", r.get("code") == 200 and bool(lead_id) and d.get("success") is True, brief(d, 160))
    row = dbq("select * from slx_lead where id = %s", (int(lead_id),))[0] if lead_id and lead_id.isdigit() else {}
    cipher = row.get("phone_cipher")
    hash_ok = isinstance(row.get("phone_hash"), str) and len(row.get("phone_hash")) == 64
    check("LEAD-001 留资落库：姓名/手机号掩码 138****8000/密文+指纹/来源 credit_project/来源 id/目标院校回填墨尔本大学/状态 pending",
          row.get("name") == "EVD-012 测试留资" and row.get("phone_mask") == "138****8000" and hash_ok
          and isinstance(cipher, (bytes, bytearray)) and len(cipher) > 12 and row.get("phone_cipher") != b"13800138000"
          and row.get("source") == "credit_project" and row.get("source_id") == 9000000000000002441
          and row.get("target_university") == "墨尔本大学" and row.get("remark") == "想了解学分转化"
          and row.get("status") == "pending" and row.get("create_by") == uid, brief({k: str(v)[:40] for k, v in row.items()}, 360))
    r = call("POST", "/app/leads", lead_body, token=tk, headers={"Idempotency-Key": key1})
    d2 = r.get("data") or {}
    n_leads = dbq("select count(*) c from slx_lead where create_by = %s", (uid,))[0]["c"]
    check("LEAD-001 同一 Idempotency-Key 重试幂等：返回相同 leadId，DB 仍 1 条",
          r.get("code") == 200 and d2.get("leadId") == lead_id and d2.get("success") is True and n_leads == 1, brief(d2, 120))
    r = call("POST", "/app/leads", {"name": "EVD-012 招生留资", "phone": "13900139000", "sourceType": "ENROLLMENT_PROJECT",
                                     "sourceId": "9000000000000002001", "targetUniversityName": "自定义目标大学"},
             token=tk, headers={"Idempotency-Key": key1 + "-b"})
    d3 = r.get("data") or {}
    row3 = dbq("select * from slx_lead where id = %s", (int(d3["leadId"]),))[0] if d3.get("leadId") and d3["leadId"].isdigit() else {}
    check("LEAD-001 新幂等键提交招生项目留资：生成新记录，source=enrollment_project_cs，target_university=自定义目标大学，掩码 139****9000",
          r.get("code") == 200 and d3.get("leadId") and d3.get("leadId") != lead_id
          and row3.get("source") == "enrollment_project_cs" and row3.get("target_university") == "自定义目标大学"
          and row3.get("phone_mask") == "139****9000", brief(row3, 200))

    # ================================================================ RATE-001 / RATE-005
    print("\n---- 9. 录取率测试入口与脱敏分享（RATE-001/005）----")
    r = call("GET", "/app/rate-tests/entry")
    d = r.get("data") or {}
    hot = d.get("hotUniversities") or []
    ticker = d.get("tickerItems") or []
    check("RATE-001 入口（游客可读）：参与人数≥1、滚动播报非空、免责声明非空",
          r.get("code") == 200 and isinstance(d.get("participantCount"), int) and d.get("participantCount") >= 1
          and len(ticker) >= 1 and all(isinstance(t, str) and len(t) > 0 for t in ticker) and d.get("disclaimer"), brief(d, 260))
    check("RATE-001 大家都在测：4 所已配置院校按 sort 升序（墨尔本/香港/悉尼/哥伦比亚）",
          [u.get("universityId") for u in hot] == [SEED_UNIV_MELB, SEED_UNIV_HKU, SEED_UNIV_SYD, SEED_UNIV_COLUMBIA]
          and all(u.get("nameZh") and u.get("country") for u in hot), brief(hot, 260))
    check("RATE-001 滚动播报不含用户姓名/手机号/成绩明细（仅院校名+档位文案）",
          all("同学" in t and "档位" in t for t in ticker) and not any(phone[7:] in t for t in ticker), brief(ticker, 260))

    rate_body = {"universityId": SEED_UNIV_MELB, "applicationStage": "MASTER",
                 "academic": {"type": "undergraduateAvg", "value": 85},
                 "language": {"type": "IELTS", "value": 6.5}, "budgetRange": "20-30万/年"}
    r = call("POST", "/app/rate-tests", rate_body, token=tk)
    rd = r.get("data") or {}
    record_id = rd.get("recordId")
    check("前置：提交录取率测试生成本人报告记录", r.get("code") == 200 and bool(record_id) and rd.get("matchTier") in ("SPRINT", "CORE", "SAFETY"), brief(rd, 160))

    r = call("GET", f"/app/rate-tests/records/{record_id}/share")
    check("RATE-005 未登录查看分享内容返回 401", r.get("code") == 401, brief(r, 100))
    r = call("GET", f"/app/rate-tests/records/{record_id}/share", token=tk)
    d = r.get("data") or {}
    check("RATE-005 本人分享：recordId/universityName=墨尔本大学/matchTier/summary/shareText/disclaimer/createdAt 齐全",
          r.get("code") == 200 and d.get("recordId") == record_id and d.get("universityName") == "墨尔本大学"
          and d.get("matchTier") in ("SPRINT", "CORE", "SAFETY") and "档位" in (d.get("summary") or "")
          and "墨尔本大学" in (d.get("shareText") or "") and "不构成录取承诺" in (d.get("shareText") or "")
          and d.get("disclaimer") and d.get("createdAt"), brief(d, 320))
    txt = json.dumps({k: v for k, v in d.items() if k not in ("recordId", "createdAt")}, ensure_ascii=False)
    check("RATE-005 分享内容脱敏：不含姓名、手机号、学术成绩 85、语言成绩 6.5 或档位等级代码（B4/L6）",
          "EVD-012" not in txt and phone not in txt and "85" not in txt and "6.5" not in txt
          and "B4" not in txt and "L6" not in txt and d.get("summary") != rd.get("evaluation"), brief(txt, 260))

    phone2 = "137" + str(int(time.time()))[-8:]
    r2 = sms_login(phone2)
    assert r2.get("code") == 200, brief(r2)
    tk2 = r2["data"]["tokens"]["accessToken"]
    uid2 = int(r2["data"]["user"]["userId"])
    TEST_USERS.append(uid2)
    call("PUT", "/app/me/identity", {"identity": "undergraduate", "confirm": True}, token=tk2)
    r = call("GET", f"/app/rate-tests/records/{record_id}/share", token=tk2)
    check("RATE-005 其他学生查看他人报告分享返回 403", r.get("code") == 403, brief(r, 100))
    r = call("GET", "/app/rate-tests/records/999999/share", token=tk)
    check("RATE-005 不存在报告返回 404", r.get("code") == 404, brief(r, 100))
    r = call("GET", "/app/rate-tests/records/abc/share", token=tk)
    check("RATE-005 非法报告 id 返回失败（非 200）", r.get("code") != 200, brief(r, 100))

    # 非学生身份（老师）调用 RATE-005 / OTHER 受限接口 → 40311
    call("PUT", "/app/me/identity", {"identity": "educator", "confirm": True}, token=tk)
    r = call("GET", f"/app/rate-tests/records/{record_id}/share", token=tk)
    check("RATE-005 非学生身份（educator）返回 40311（仅学生可用）", r.get("code") == 40311, brief(r, 100))
    call("PUT", "/app/me/identity", {"identity": "undergraduate", "confirm": True}, token=tk)

    # ================================================================ OTHER-001..004
    print("\n---- 10. 其他测试（OTHER-001..004）----")
    r = call("GET", "/app/other-tests")
    check("OTHER-001 未登录返回 401", r.get("code") == 401, brief(r, 100))
    r = call("GET", "/app/other-tests", token=tk)
    items = (r.get("data") or {}).get("items") or []
    check("OTHER-001 学生拉取列表：学历提升评估 + 移民评估 两套，均 enabled=true（开关开启且题目/区间已配置）",
          r.get("code") == 200 and [(i.get("name"), i.get("enabled")) for i in items] == [("学历提升评估", True), ("移民评估", True)]
          and items[0].get("testId") == "9000000000000002501" and items[1].get("testId") == "9000000000000002502"
          and items[0].get("description"), brief(items, 260))

    r = call("GET", "/app/other-tests/9000000000000002501/questions", token=tk)
    d = r.get("data") or {}
    qs = d.get("questions") or []
    check("OTHER-002 学历提升评估题目：testId + 3 题按 order 1/2/3 返回",
          r.get("code") == 200 and d.get("testId") == "9000000000000002501" and [q.get("order") for q in qs] == [1, 2, 3]
          and qs[0].get("title") == "你目前的最高学历是？" and all(q.get("questionId") for q in qs), brief(qs, 260))
    opts = (qs[0].get("options") or []) if qs else []
    check("OTHER-002 选项返回 optionId + label（4 个选项），且不暴露分值 score",
          len(opts) == 4 and opts[0].get("optionId") == "q1_a" and opts[0].get("label") == "高中及以下"
          and all("score" not in o for o in opts), brief(opts, 220))
    r = call("GET", "/app/other-tests/999999/questions", token=tk)
    check("OTHER-002 不存在测试返回 404", r.get("code") == 404, brief(r, 100))
    r = call("GET", "/app/other-tests/abc/questions", token=tk)
    check("OTHER-002 非法测试 id 返回 404", r.get("code") == 404, brief(r, 100))

    r = call("POST", "/app/other-tests/9000000000000002501/submissions", {"answers": []}, token=tk)
    check("OTHER-003 空答案返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/other-tests/9000000000000002501/submissions",
             {"answers": [{"questionId": "9000000000000002511", "optionId": "q1_a"}]}, token=tk)
    check("OTHER-003 未完成全部题目返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/other-tests/9000000000000002501/submissions",
             {"answers": [{"questionId": "9000000000000002511", "optionId": "bad"}, {"questionId": "9000000000000002512", "optionId": "q2_a"},
                          {"questionId": "9000000000000002513", "optionId": "q3_a"}]}, token=tk)
    check("OTHER-003 选项不属于题目返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/other-tests/9000000000000002501/submissions",
             {"answers": [{"questionId": "999", "optionId": "q1_a"}]}, token=tk)
    check("OTHER-003 未知题目返回 400", r.get("code") == 400, brief(r, 100))

    high_body = {"answers": [{"questionId": "9000000000000002511", "optionId": "q1_d"},
                             {"questionId": "9000000000000002512", "optionId": "q2_d"},
                             {"questionId": "9000000000000002513", "optionId": "q3_d"}]}
    r = call("POST", "/app/other-tests/9000000000000002501/submissions", high_body, token=tk)
    high = r.get("data") or {}
    check("OTHER-003 提交满档答案（3+3+3=9 分）：命中「优势明显」区间，otherSuggestions 3 条，otherTests 含另一套测试（不含当前测试）",
          r.get("code") == 200 and high.get("testId") == "9000000000000002501" and high.get("score") == 9
          and high.get("resultTitle") == "优势明显" and "综合条件较好" in (high.get("resultText") or "")
          and len(high.get("otherSuggestions") or []) == 3 and len(high.get("otherTests") or []) == 1
          and high["otherTests"][0].get("testId") == "9000000000000002502" and high.get("createdAt"), brief(high, 320))
    high_id = high.get("recordId")
    row = dbq("select * from slx_other_test_record where id = %s", (int(high_id),))[0] if high_id else {}
    ans_json = row.get("answers_json")
    if isinstance(ans_json, str):
        try:
            ans_json = json.loads(ans_json)
        except Exception:
            pass
    check("OTHER-003 答题记录落库：user_id/test_id/score=9/result_band_id=2533/answers_json 3 条",
          row.get("user_id") == uid and row.get("test_id") == 9000000000000002501 and float(row.get("score")) == 9.0
          and row.get("result_band_id") == 9000000000000002533 and isinstance(ans_json, list) and len(ans_json) == 3, brief(row, 260))

    r = call("POST", "/app/other-tests/9000000000000002501/submissions",
             {"answers": [{"questionId": "9000000000000002511", "optionId": "q1_a"},
                          {"questionId": "9000000000000002512", "optionId": "q2_a"},
                          {"questionId": "9000000000000002513", "optionId": "q3_a"}]}, token=tk)
    low = r.get("data") or {}
    check("OTHER-003 提交低档答案（0 分）：命中「起步阶段」区间", r.get("code") == 200 and low.get("score") == 0 and low.get("resultTitle") == "起步阶段", brief(low, 180))
    r = call("POST", "/app/other-tests/9000000000000002501/submissions",
             {"answers": [{"questionId": "9000000000000002511", "optionId": "q1_c"},
                          {"questionId": "9000000000000002512", "optionId": "q2_b"},
                          {"questionId": "9000000000000002513", "optionId": "q3_b"}]}, token=tk)
    mid = r.get("data") or {}
    check("OTHER-003 中间答案（2+1+1=4 分）：命中「进阶阶段」区间", r.get("code") == 200 and mid.get("score") == 4 and mid.get("resultTitle") == "进阶阶段", brief(mid, 180))

    r = call("GET", f"/app/other-tests/records/{high_id}", token=tk)
    d = r.get("data") or {}
    check("OTHER-004 历史结果仅本人可查：返回与提交一致的得分/标题/建议/其他测评",
          r.get("code") == 200 and d.get("recordId") == high_id and d.get("score") == 9 and d.get("resultTitle") == "优势明显"
          and len(d.get("otherSuggestions") or []) == 3 and len(d.get("otherTests") or []) == 1 and d.get("createdAt"), brief(d, 280))
    r = call("GET", f"/app/other-tests/records/{high_id}", token=tk2)
    check("OTHER-004 他人查看测试记录返回 404", r.get("code") == 404, brief(r, 100))
    r = call("GET", "/app/other-tests/records/999999", token=tk)
    check("OTHER-004 不存在记录返回 404", r.get("code") == 404, brief(r, 100))

    # 配置门槛 1：功能开关关闭 → 列表 enabled=false，题目/提交 404
    dbex("update slx_feature_switch set enabled = 0 where tenant_id = %s and switch_key = 'other_test'", (TENANT,))
    r = call("GET", "/app/other-tests", token=tk)
    its = (r.get("data") or {}).get("items") or []
    check("OTHER-001 功能开关 other_test 关闭：列表仍返回但 enabled=false",
          r.get("code") == 200 and len(its) == 2 and all(i.get("enabled") is False for i in its), brief(its, 180))
    r = call("GET", "/app/other-tests/9000000000000002501/questions", token=tk)
    check("OTHER-002 功能开关关闭时取题返回 404（模块不开放）", r.get("code") == 404, brief(r, 100))
    r = call("POST", "/app/other-tests/9000000000000002501/submissions", high_body, token=tk)
    check("OTHER-003 功能开关关闭时提交返回 404", r.get("code") == 404, brief(r, 100))
    r = call("GET", f"/app/other-tests/records/{high_id}", token=tk)
    check("OTHER-004 功能开关关闭后历史结果仍可查看（200）", r.get("code") == 200, brief(r, 100))
    dbex("update slx_feature_switch set enabled = 1 where tenant_id = %s and switch_key = 'other_test'", (TENANT,))

    # 配置门槛 2：已发布但无题目/无区间 → 列表 enabled=false，取题 404
    dbex("""replace into slx_other_test (id, tenant_id, code, name, description, status, sort, create_time, update_time)
            values (%s, %s, 'evd012_incomplete', 'EVD-012 未配题测试', '临时测试（未配置题目）', 'published', 99, now(3), now(3))""",
         (TEMP_TEST_ID, TENANT))
    r = call("GET", "/app/other-tests", token=tk)
    its = (r.get("data") or {}).get("items") or []
    tmp = next((i for i in its if i.get("testId") == str(TEMP_TEST_ID)), {})
    check("OTHER-001 已发布但未配置题目/区间的测试：列表 enabled=false", r.get("code") == 200 and tmp.get("enabled") is False, brief(tmp, 120))
    r = call("GET", f"/app/other-tests/{TEMP_TEST_ID}/questions", token=tk)
    check("OTHER-002 未配置题目/区间的测试取题返回 404（配置上线前不开放）", r.get("code") == 404, brief(r, 100))

    # 非学生身份访问 OTHER 列表
    call("PUT", "/app/me/identity", {"identity": "educator", "confirm": True}, token=tk)
    r = call("GET", "/app/other-tests", token=tk)
    check("OTHER-001 非学生身份（educator）返回 40311", r.get("code") == 40311, brief(r, 100))
    call("PUT", "/app/me/identity", {"identity": "undergraduate", "confirm": True}, token=tk)

    # ================================================================ 清理与基线复核
    print("\n---- 清理测试数据并复核基线 ----")
    cleanup()
    after_counts = counts()
    print("清理后基线:", after_counts)
    check("清理后 DB 基线恢复（user/lead/rate_record/other_record/other_test/题目/区间/post/switch/开关状态 与清理前一致）",
          after_counts == base_counts, brief({"before": base_counts, "after": after_counts}, 420))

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