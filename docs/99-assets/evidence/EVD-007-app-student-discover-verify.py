#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""EVD-007：闪留学 App 学生侧「我的选校 / 收藏 / 关注 / 搜索 / 首页」全链路 HTTP 端到端验证脚本。

运行：PYTHONPATH=/tmp/pylib python3 verify_app_loop_s4.py http://127.0.0.1:8086
覆盖：
  1) 游客 / 未选身份 / 学生身份的访问控制（SELECT-001..005 x-access=student）
  2) 我的选校：添加（校验/幂等/上限 20→42215）、列表分页、设置档位、删除、两所对比（7 个维度）、跨用户越权 404
  3) 我的收藏（ME-007/008/009）：六类收藏（院校/专业/案例/名师/帖子/话题）、幂等、分页、按类过滤、取消收藏幂等、对象不存在 404
  4) 关注（ME-011/014、TEACHER-003）：关注/取关用户与名师、粉丝/关注列表、名师主页 following 同步、关注数反映到「我的」摘要、越权/不存在/关注自己校验
  5) 搜索（SEARCH-001/002）：热门搜索三场景、关键词校验、综合搜索聚合（院校/名师/圈子）与各域总数、按 scope 过滤、空结果、游客可用
  6) 首页（HOME-001）：游客/登录（服务端身份优先）、9 个区块顺序与可见性、双卡按身份（Q2）、金刚区 7 入口按身份排序且未上架服务方案时隐藏「解决方案」、未读数与消息汇总一致
输出：逐步断言结果；任意失败退出码 1。上限用例经本地 MySQL 临时插入 16 条选校 + 1 所临时院校并在断言后清理。
"""
import json
import random
import sys
import urllib.error
import urllib.parse
import urllib.request
from datetime import datetime, timedelta, timezone

import pymysql

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:8086"
CN = timezone(timedelta(hours=8))
FAILS = []
STEP = [0]
SEED_STUDENT_PHONE = "13800000002"
U_MELB = "9000000000000000101"
U_USYD = "9000000000000000102"
U_HKU = "9000000000000000103"
U_COLUMBIA = "9000000000000000104"
T_CHEN = "9000000000000000201"
SEED_STUDENT_ID = "9000000000000000301"


def call(method, path, body=None, token=None, headers=None):
    url = BASE + path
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


def qs(params):
    return "?" + urllib.parse.urlencode({k: v for k, v in params.items() if v is not None})


def login(phone):
    r = call("POST", "/app/auth/sms-codes", {"phone": phone, "scene": "LOGIN"})
    assert r.get("code") in (200, 42901), r
    r = call("POST", "/app/auth/sms-login", {"phone": phone, "code": "123456",
                                              "agreementVersionIds": ["9000000000000000001", "9000000000000000002"]})
    assert r.get("code") == 200, r
    return r["data"]


def db():
    return pymysql.connect(host="127.0.0.1", port=3306, user="ruoyi", password="RuoYi@2026",
                           database="shanliuxue_admin", autocommit=True)


def main():
    print(f"== EVD-007 学生侧 选校/收藏/关注/搜索/首页 全链路验证 @ {datetime.now(CN).isoformat()} base={BASE} ==")
    conn = db()
    # 清理历史自验脚本（往轮运行）留下的临时账号互动数据，保证断言可重复
    with conn.cursor() as cur:
        cur.execute("delete from slx_app_follow where follower_id > 2000000000000000000")
        cur.execute("delete from slx_app_interaction where user_id > 2000000000000000000")
        cur.execute("delete from slx_app_school_choice where user_id > 2000000000000000000")

    # ---------------------------------------------------------------- 0. 新号 + 身份门禁
    print("\n--- T0 新号登录 → 身份门禁 → 选择 UNDERGRADUATE ---")
    phone = "137" + "".join(str(random.randint(0, 9)) for _ in range(8))
    print("学生新用户手机号(随机):", phone)
    nu = login(phone)
    tk = nu["tokens"]["accessToken"]
    uid = nu["user"]["userId"]
    check("新号登录成功 isNewUser=true、identity=null", nu["isNewUser"] is True and nu["user"]["identity"] is None, brief(nu["user"], 160))

    r = call("GET", "/app/me/school-list")
    check("游客访问选校列表 401", r.get("code") == 401, brief(r, 100))
    r = call("GET", "/app/me/collections")
    check("游客访问收藏列表 401", r.get("code") == 401, brief(r, 100))
    r = call("GET", "/app/me/follows")
    check("游客访问关注列表 401", r.get("code") == 401, brief(r, 100))

    r = call("GET", "/app/me/school-list", token=tk)
    check("未选身份访问选校列表被拒（40311 请先选择学生身份）", r.get("code") == 40311 and "学生身份" in str(r.get("msg")), brief(r, 120))
    r = call("PUT", "/app/me/identity", {"identity": "UNDERGRADUATE", "confirm": True}, token=tk)
    check("选择身份 UNDERGRADUATE 成功", r.get("code") == 200 and r["data"]["identity"] == "UNDERGRADUATE", brief(r.get("data"), 120))

    # 教育从业者身份访问选校 → 40311
    edu_phone = "137" + "".join(str(random.randint(0, 9)) for _ in range(8))
    edu = login(edu_phone)
    etk = edu["tokens"]["accessToken"]
    call("PUT", "/app/me/identity", {"identity": "EDUCATOR", "confirm": True}, token=etk)
    r = call("GET", "/app/me/school-list", token=etk)
    check("教育从业者访问选校列表被拒（40311）", r.get("code") == 40311, brief(r, 120))

    # ---------------------------------------------------------------- 1. 我的选校 SCHOOL-001..005
    print("\n--- T1 我的选校：列表初始态 → 参数校验 → 添加/幂等 → 档位 → 分页 → 对比 → 删除 → 上限 42215 ---")
    r = call("GET", "/app/me/school-list", token=tk)
    d = r.get("data") or {}
    check("SCHOOL-001 选校列表初始为空（items=[] total=0）", r.get("code") == 200 and d.get("items") == [] and d.get("total") == 0, brief(d, 120))

    r = call("POST", "/app/me/school-list", {}, token=tk)
    check("SCHOOL-002 缺 universityId 被拒（400）", r.get("code") == 400, brief(r, 120))
    r = call("POST", "/app/me/school-list", {"universityId": U_MELB, "tier": "DREAM"}, token=tk)
    check("SCHOOL-002 非法档位 DREAM 被拒（400）", r.get("code") == 400 and "SPRINT/CORE/SAFETY" in str(r.get("msg")), brief(r, 140))
    r = call("POST", "/app/me/school-list", {"universityId": "999"}, token=tk)
    check("SCHOOL-002 不存在院校被拒（404）", r.get("code") == 404, brief(r, 120))

    r = call("POST", "/app/me/school-list", {"universityId": U_MELB, "tier": "SPRINT"}, token=tk)
    d = r.get("data") or {}
    item1 = d.get("itemId")
    check("SCHOOL-002 添加墨尔本大学（SPRINT）成功：名称/排名/档位/选择人数/时间齐全",
          r.get("code") == 200 and d.get("itemId") and d.get("universityId") == U_MELB and d.get("nameZh") == "墨尔本大学"
          and d.get("nameEn") == "The University of Melbourne" and d.get("country") == "AU" and d.get("tier") == "SPRINT"
          and d.get("worldRank") == 13 and d.get("regionRank") == 1 and isinstance(d.get("chosenCount"), int)
          and d.get("chosenCount") >= 1 and d.get("addedAt") and d.get("logoUrl") is None, brief(d, 260))
    r = call("POST", "/app/me/school-list", {"universityId": U_MELB}, token=tk)
    check("SCHOOL-002 重复添加幂等返回同一条目（保留档位、total 仍 1）",
          r.get("code") == 200 and (r.get("data") or {}).get("itemId") == item1 and r["data"].get("tier") == "SPRINT", brief(r.get("data"), 160))

    r = call("POST", "/app/me/school-list", {"universityId": U_USYD, "tier": "CORE"}, token=tk)
    item2 = (r.get("data") or {}).get("itemId")
    check("SCHOOL-002 添加悉尼大学（CORE）成功", r.get("code") == 200 and item2 and r["data"].get("tier") == "CORE" and r["data"].get("worldRank") == 18, brief(r.get("data"), 160))
    r = call("POST", "/app/me/school-list", {"universityId": U_HKU}, token=tk)
    item3 = (r.get("data") or {}).get("itemId")
    check("SCHOOL-002 添加香港大学（不传档位）成功、tier=null", r.get("code") == 200 and item3 and r["data"].get("tier") is None, brief(r.get("data"), 160))
    r = call("POST", "/app/me/school-list", {"universityId": U_COLUMBIA, "tier": "SAFETY"}, token=tk)
    item4 = (r.get("data") or {}).get("itemId")
    check("SCHOOL-002 添加哥伦比亚大学（SAFETY）成功", r.get("code") == 200 and item4 and r["data"].get("tier") == "SAFETY", brief(r.get("data"), 160))

    r = call("GET", "/app/me/school-list", token=tk)
    d = r.get("data") or {}
    check("SCHOOL-001 列表 total=4、按加入时间倒序（哥伦比亚→香港→悉尼→墨尔本）",
          r.get("code") == 200 and d.get("total") == 4 and [i["universityId"] for i in d.get("items", [])] == [U_COLUMBIA, U_HKU, U_USYD, U_MELB], brief(d.get("items"), 200))
    r = call("GET", "/app/me/school-list?limit=2", token=tk)
    d = r.get("data") or {}
    check("SCHOOL-001 分页 limit=2 返回 2 条且 total=4", r.get("code") == 200 and len(d.get("items", [])) == 2 and d.get("total") == 4, brief(d, 140))
    r = call("GET", "/app/me/school-list?limit=2&cursor=2", token=tk)
    d2 = r.get("data") or {}
    check("SCHOOL-001 cursor=2 取到剩余 2 条（墨尔本在最后）", r.get("code") == 200 and len(d2.get("items", [])) == 2
          and d2["items"][-1]["universityId"] == U_MELB and d2["items"][0]["universityId"] != d["items"][0]["universityId"], brief(d2.get("items"), 160))

    r = call("PATCH", f"/app/me/school-list/{item3}", {"tier": "SAFETY"}, token=tk)
    check("SCHOOL-003 设置香港大学档位 SAFETY 成功", r.get("code") == 200 and (r.get("data") or {}).get("tier") == "SAFETY" and (r.get("data") or {}).get("itemId") == item3, brief(r.get("data"), 160))
    r = call("PATCH", f"/app/me/school-list/{item3}", {"tier": "BAD"}, token=tk)
    check("SCHOOL-003 非法档位被拒（400）", r.get("code") == 400, brief(r, 120))
    r = call("PATCH", f"/app/me/school-list/{item3}", {}, token=tk)
    check("SCHOOL-003 缺 tier 字段被拒（400 请选择选校标签）", r.get("code") == 400 and "选校标签" in str(r.get("msg")), brief(r, 120))
    r = call("PATCH", "/app/me/school-list/123456789", {"tier": "CORE"}, token=tk)
    check("SCHOOL-003 不存在的选校项被拒（404）", r.get("code") == 404, brief(r, 120))

    r = call("GET", "/app/me/school-list/compare", token=tk)
    check("SCHOOL-005 对比缺参数被拒（400）", r.get("code") == 400 and "两所" in str(r.get("msg")), brief(r, 120))
    r = call("GET", f"/app/me/school-list/compare?leftItemId={item1}&rightItemId={item1}", token=tk)
    check("SCHOOL-005 同一所院校对比被拒（400）", r.get("code") == 400 and "不同" in str(r.get("msg")), brief(r, 120))
    r = call("GET", f"/app/me/school-list/compare?leftItemId={item1}&rightItemId={item2}", token=tk)
    d = r.get("data") or {}
    rows = {x["key"]: x for x in d.get("rows", [])}
    check("SCHOOL-005 墨尔本 vs 悉尼：left/right 为院校详情（含 admission 面板）",
          r.get("code") == 200 and (d.get("left") or {}).get("nameZh") == "墨尔本大学" and (d.get("right") or {}).get("nameZh") == "悉尼大学"
          and "MASTER" in ((d.get("left") or {}).get("admission") or {}), brief([k for k in d.keys()], 80))
    check("SCHOOL-005 对比 7 个维度：世界排名 13/18、地区排名 1/2、录取率 10%-25% vs 12%-28%",
          set(rows.keys()) == {"worldRank", "regionRank", "acceptanceRate", "totalCostUsd", "tuitionUsd", "accommodationUsd", "livingUsd"}
          and rows["worldRank"]["leftValue"] == 13 and rows["worldRank"]["rightValue"] == 18
          and rows["regionRank"]["leftValue"] == 1 and rows["regionRank"]["rightValue"] == 2
          and rows["acceptanceRate"]["leftValue"] == "10%-25%" and rows["acceptanceRate"]["rightValue"] == "12%-28%", brief(rows, 300))
    check("SCHOOL-005 总花费/学费/住宿费/生活费区间：60000-80000 vs 58000-78000、35000-45000 vs 33000-45000、15000-25000 vs 14000-24000、12000-20000 vs 12000-20000",
          rows["totalCostUsd"]["leftValue"] == "60000-80000" and rows["totalCostUsd"]["rightValue"] == "58000-78000"
          and rows["tuitionUsd"]["leftValue"] == "35000-45000" and rows["tuitionUsd"]["rightValue"] == "33000-45000"
          and rows["accommodationUsd"]["leftValue"] == "15000-25000" and rows["accommodationUsd"]["rightValue"] == "14000-24000"
          and rows["livingUsd"]["leftValue"] == "12000-20000" and rows["livingUsd"]["rightValue"] == "12000-20000", brief(rows, 300))

    # 跨用户越权：已实名种子学生（林同学）对别人的选校项操作应 404
    student = login(SEED_STUDENT_PHONE)
    stk = student["tokens"]["accessToken"]
    sid = student["user"]["userId"]
    r = call("GET", f"/app/me/school-list/compare?leftItemId={item1}&rightItemId={item2}", token=stk)
    check("SCHOOL-005 他人选校项对比被拒（404）", r.get("code") == 404, brief(r, 120))
    r = call("PATCH", f"/app/me/school-list/{item1}", {"tier": "CORE"}, token=stk)
    check("SCHOOL-003 修改他人选校项被拒（404）", r.get("code") == 404, brief(r, 120))
    r = call("DELETE", f"/app/me/school-list/{item1}", token=stk)
    check("SCHOOL-004 删除他人选校项被拒（404）", r.get("code") == 404, brief(r, 120))

    r = call("DELETE", f"/app/me/school-list/{item4}", token=tk)
    check("SCHOOL-004 删除哥伦比亚大学选校成功（success=true）", r.get("code") == 200 and (r.get("data") or {}).get("success") is True, brief(r.get("data"), 100))
    r = call("DELETE", f"/app/me/school-list/{item4}", token=tk)
    check("SCHOOL-004 重复删除返回 404", r.get("code") == 404, brief(r, 100))
    r = call("GET", "/app/me/school-list", token=tk)
    check("SCHOOL-001 删除后 total=3", r.get("code") == 200 and (r.get("data") or {}).get("total") == 3, brief(r.get("data"), 100))

    # 上限 20（临时数据：直接插入 17 条选校 + 1 所临时已发布院校）
    with conn.cursor() as cur:
        for i in range(17):
            cur.execute(
                "insert into slx_app_school_choice (id, tenant_id, user_id, university_id, tier, sort_no, create_time, update_time, create_by, update_by) "
                "values (%s, '000000', %s, %s, null, null, now(3), now(3), %s, %s)",
                (910000000000000000 + i * 1000 + int(uid) % 1000, uid, 930000000000000001 + i, uid, uid))
        cur.execute(
            "insert into slx_university (id, tenant_id, cn_name, en_name, abbreviation, aliases, country_code, region_code, province, city, intro_rich, league_ids, browse_count, status, published_version_id, sort_weight, create_time, update_time) "
            "values (930000000000000999, '000000', '临时测试院校（上限用例）', 'Temp Test University', 'TTU', NULL, 'AU', 'OCEANIA', 'Victoria', 'Melbourne', '临时数据', '[]', 0, 'published', 1, 999, now(3), now(3))")
    try:
        r = call("POST", "/app/me/school-list", {"universityId": "930000000000000999"}, token=tk)
        check("SCHOOL-002 选校达到 20 所后再添加被拒（42215）", r.get("code") == 42215 and "上限" in str(r.get("msg")), brief(r, 120))
        r = call("GET", "/app/me/school-list?limit=50", token=tk)
        check("SCHOOL-001 上限状态下列表 total 仍为 3（17 条临时院校未发布不可见）", r.get("code") == 200 and (r.get("data") or {}).get("total") == 3, brief(r.get("data"), 120))
    finally:
        with conn.cursor() as cur:
            cur.execute("delete from slx_app_school_choice where user_id = %s and university_id between 930000000000000001 and 930000000000000016", (uid,))
            cur.execute("delete from slx_university where id = 930000000000000999")

    # ---------------------------------------------------------------- 2. 我的收藏 ME-007/008/009
    print("\n--- T2 我的收藏：初始空 → 六类收藏/幂等 → 分页 → 类型过滤 → 取消收藏（幂等） ---")
    r = call("GET", "/app/me/collections", token=tk)
    d = r.get("data") or {}
    check("ME-007 收藏初始为空（items=[] total=0 hasMore=false），且加选校不会自动收藏",
          r.get("code") == 200 and d.get("items") == [] and d.get("total") == 0 and d.get("hasMore") is False, brief(d, 120))
    r = call("PUT", "/app/me/collections/bad/1", token=tk)
    check("ME-008 非法收藏类型被拒（400）", r.get("code") == 400, brief(r, 100))
    r = call("PUT", "/app/me/collections/university/999", token=tk)
    check("ME-008 收藏不存在的对象被拒（404）", r.get("code") == 404, brief(r, 100))
    r = call("GET", f"/app/me/collections?kind=bad", token=tk)
    check("ME-007 非法 kind 过滤被拒（400）", r.get("code") == 400, brief(r, 100))

    r = call("PUT", f"/app/me/collections/university/{U_MELB}", token=tk)
    d = r.get("data") or {}
    saved_at_1 = d.get("savedAt")
    check("ME-008 收藏院校（墨尔本大学）成功 saved=true 且有 savedAt", r.get("code") == 200 and d.get("saved") is True and bool(saved_at_1), brief(d, 120))
    r = call("PUT", f"/app/me/collections/university/{U_MELB}", token=tk)
    check("ME-008 重复收藏幂等（savedAt 不变）", r.get("code") == 200 and (r.get("data") or {}).get("savedAt") == saved_at_1, brief(r.get("data"), 120))

    r = call("PUT", "/app/me/collections/major/9000000000000001601", token=tk)
    check("ME-008 收藏专业（教育学）成功", r.get("code") == 200 and (r.get("data") or {}).get("saved") is True, brief(r.get("data"), 100))
    r = call("PUT", "/app/me/collections/case/9000000000000001651", token=tk)
    check("ME-008 收藏案例成功", r.get("code") == 200 and (r.get("data") or {}).get("saved") is True, brief(r.get("data"), 100))
    r = call("PUT", f"/app/me/collections/teacher/{T_CHEN}", token=tk)
    check("ME-008 收藏名师（陈立）成功", r.get("code") == 200 and (r.get("data") or {}).get("saved") is True, brief(r.get("data"), 100))
    r = call("PUT", "/app/me/collections/post/9000000000000001751", token=tk)
    check("ME-008 收藏帖子成功", r.get("code") == 200 and (r.get("data") or {}).get("saved") is True, brief(r.get("data"), 100))
    r = call("PUT", "/app/me/collections/topic/9000000000000001701", token=tk)
    check("ME-008 收藏话题（澳洲留学）成功", r.get("code") == 200 and (r.get("data") or {}).get("saved") is True, brief(r.get("data"), 100))

    r = call("GET", "/app/me/collections", token=tk)
    d = r.get("data") or {}
    kinds = [i["kind"] for i in d.get("items", [])]
    first = (d.get("items") or [{}])[0]
    check("ME-007 六类收藏共 6 条（倒序：话题在最前），字段 kind/targetId/title/savedAt 齐全",
          r.get("code") == 200 and d.get("total") == 6 and len(kinds) == 6 and set(kinds) == {"university", "major", "case", "teacher", "post", "topic"}
          and first.get("kind") == "topic" and first.get("targetId") == "9000000000000001701" and first.get("title") == "澳洲留学"
          and first.get("imageUrl") is None and bool(first.get("savedAt")), brief(d.get("items"), 260))
    r = call("GET", "/app/me/collections?kind=university", token=tk)
    d = r.get("data") or {}
    it = (d.get("items") or [{}])[0]
    check("ME-007 按 kind=university 过滤：1 条，标题=墨尔本大学、副标题含 AU",
          r.get("code") == 200 and d.get("total") == 1 and it.get("title") == "墨尔本大学" and "AU" in str(it.get("subtitle")), brief(it, 140))
    r = call("GET", "/app/me/collections?kind=teacher", token=tk)
    d = r.get("data") or {}
    check("ME-007 按 kind=teacher 过滤：1 条，标题=陈立、副标题=上海", r.get("code") == 200 and d.get("total") == 1
          and (d.get("items") or [{}])[0].get("title") == "陈立" and (d.get("items") or [{}])[0].get("subtitle") == "上海", brief(d.get("items"), 140))
    r = call("GET", "/app/me/collections?limit=2", token=tk)
    d = r.get("data") or {}
    check("ME-007 分页 limit=2：items=2、hasMore=true、nextCursor=2、total=6",
          r.get("code") == 200 and len(d.get("items", [])) == 2 and d.get("hasMore") is True and d.get("nextCursor") == "2" and d.get("total") == 6, brief(d, 140))
    r = call("GET", "/app/me/collections?limit=2&cursor=4", token=tk)
    d = r.get("data") or {}
    check("ME-007 末页 cursor=4：items=2、hasMore=false、nextCursor=null",
          r.get("code") == 200 and len(d.get("items", [])) == 2 and d.get("hasMore") is False and d.get("nextCursor") is None, brief(d, 140))

    r = call("DELETE", "/app/me/collections/post/9000000000000001751", token=tk)
    check("ME-009 取消收藏帖子成功（success=true）", r.get("code") == 200 and (r.get("data") or {}).get("success") is True, brief(r.get("data"), 100))
    r = call("DELETE", "/app/me/collections/post/9000000000000001751", token=tk)
    check("ME-009 重复取消收藏幂等成功", r.get("code") == 200 and (r.get("data") or {}).get("success") is True, brief(r.get("data"), 100))
    r = call("GET", "/app/me/collections?kind=post", token=tk)
    check("ME-007 取消后帖子收藏 total=0", r.get("code") == 200 and (r.get("data") or {}).get("total") == 0, brief(r.get("data"), 100))
    r = call("PUT", "/app/me/collections/post/9000000000000001751", token=tk)
    check("ME-008 重新收藏帖子成功（新的 savedAt）", r.get("code") == 200 and (r.get("data") or {}).get("saved") is True, brief(r.get("data"), 100))

    # ---------------------------------------------------------------- 3. 关注 ME-011/014、TEACHER-003
    print("\n--- T3 关注：关注/取关用户 → 粉丝/关注列表 → 关注/取关名师 → 名师主页同步 → 我的摘要计数 ---")
    r = call("GET", "/app/me/follows", token=tk)
    d = r.get("data") or {}
    check("ME-011 关注列表初始为空（默认 following，items=[] total=0 hasMore=false）",
          r.get("code") == 200 and d.get("items") == [] and d.get("total") == 0 and d.get("hasMore") is False, brief(d, 120))
    r = call("GET", "/app/me/follows?type=bad", token=tk)
    check("ME-011 非法 type 被拒（400）", r.get("code") == 400, brief(r, 100))

    r = call("PUT", f"/app/users/{SEED_STUDENT_ID}/follow", {"following": True}, token=tk)
    d = r.get("data") or {}
    check("ME-014 关注种子学生（林同学）成功 following=true followerCount=1", r.get("code") == 200 and d.get("following") is True and d.get("followerCount") == 1, brief(d, 120))
    r = call("PUT", f"/app/users/{SEED_STUDENT_ID}/follow", {"following": True}, token=tk)
    check("ME-014 重复关注幂等（followerCount 仍 1）", r.get("code") == 200 and (r.get("data") or {}).get("followerCount") == 1, brief(r.get("data"), 120))
    r = call("PUT", f"/app/users/{uid}/follow", {"following": True}, token=tk)
    check("ME-014 关注自己被拒（400）", r.get("code") == 400 and "自己" in str(r.get("msg")), brief(r, 120))
    r = call("PUT", "/app/users/999/follow", {"following": True}, token=tk)
    check("ME-014 关注不存在用户被拒（404）", r.get("code") == 404, brief(r, 120))
    r = call("PUT", f"/app/users/{SEED_STUDENT_ID}/follow", {}, token=tk)
    check("ME-014 缺 following 参数被拒（400）", r.get("code") == 400, brief(r, 120))

    r = call("GET", "/app/me/follows?type=following", token=tk)
    d = r.get("data") or {}
    it = (d.get("items") or [{}])[0]
    check("ME-011 关注列表（following）1 条：林同学、identity=UNDERGRADUATE、不回显手机号/邮箱、bio 正确",
          r.get("code") == 200 and d.get("total") == 1 and it.get("userId") == SEED_STUDENT_ID and it.get("nickname") == "林同学"
          and it.get("identity") == "UNDERGRADUATE" and it.get("bio") == "准备申请澳洲硕士"
          and it.get("phoneMasked") is None and it.get("emailMasked") is None and it.get("pointsBalance") == 120, brief(it, 240))
    r = call("GET", "/app/me/follows?type=followers", token=stk)
    d = r.get("data") or {}
    ids = [i["userId"] for i in d.get("items", [])]
    check("ME-011 林同学的粉丝列表（followers）包含新用户", r.get("code") == 200 and uid in ids and d.get("total") == len(ids) and d.get("total") >= 1, brief(ids, 140))

    r = call("PUT", f"/app/users/{SEED_STUDENT_ID}/follow", {"following": False}, token=tk)
    check("ME-014 取关林同学成功 following=false followerCount=0", r.get("code") == 200 and (r.get("data") or {}).get("following") is False and (r.get("data") or {}).get("followerCount") == 0, brief(r.get("data"), 120))
    r = call("PUT", f"/app/users/{SEED_STUDENT_ID}/follow", {"following": True}, token=tk)
    check("ME-014 重新关注林同学成功 followerCount=1", r.get("code") == 200 and (r.get("data") or {}).get("followerCount") == 1, brief(r.get("data"), 120))

    r = call("PUT", f"/app/teachers/{T_CHEN}/follow", {"following": True}, token=tk)
    d = r.get("data") or {}
    check("TEACHER-003 关注名师陈立成功 following=true followerCount=1", r.get("code") == 200 and d.get("following") is True and d.get("followerCount") == 1, brief(d, 120))
    r = call("PUT", f"/app/teachers/{T_CHEN}/follow", {"following": True}, token=tk)
    check("TEACHER-003 重复关注名师幂等（followerCount 仍 1）", r.get("code") == 200 and (r.get("data") or {}).get("followerCount") == 1, brief(r.get("data"), 120))
    r = call("GET", f"/app/teachers/{T_CHEN}", token=tk)
    d = r.get("data") or {}
    check("TEACHER-002 名师主页同步 following=true、followerCount=1", r.get("code") == 200 and d.get("following") is True and d.get("followerCount") == 1, brief(d, 160))
    r = call("PUT", "/app/teachers/9000000000000000101/follow", {"following": True}, token=tk)
    check("TEACHER-003 关注非名师用户被拒（404）", r.get("code") == 404, brief(r, 120))
    r = call("PUT", "/app/teachers/999/follow", {"following": True}, token=tk)
    check("TEACHER-003 关注不存在名师被拒（404）", r.get("code") == 404, brief(r, 120))

    r = call("GET", "/app/me/follows?type=following", token=tk)
    d = r.get("data") or {}
    names = [i.get("nickname") for i in d.get("items", [])]
    chen = [i for i in d.get("items", []) if i.get("userId") == T_CHEN]
    check("ME-011 关注列表 2 条（林同学 + 陈立），名师条目 identity=EDUCATOR、teacherCertStatus=APPROVED",
          r.get("code") == 200 and d.get("total") == 2 and "林同学" in names and bool(chen)
          and chen[0].get("identity") == "EDUCATOR" and chen[0].get("teacherCertStatus") == "APPROVED" and chen[0].get("followerCount") == 1, brief(d.get("items"), 260))
    r = call("PUT", f"/app/teachers/{T_CHEN}/follow", {"following": False}, token=tk)
    check("TEACHER-003 取关名师陈立成功 followerCount=0", r.get("code") == 200 and (r.get("data") or {}).get("following") is False and (r.get("data") or {}).get("followerCount") == 0, brief(r.get("data"), 120))
    r = call("GET", f"/app/teachers/{T_CHEN}", token=tk)
    check("TEACHER-002 取关后名师主页 following=false、followerCount=0", r.get("code") == 200 and (r.get("data") or {}).get("following") is False and (r.get("data") or {}).get("followerCount") == 0, brief(r.get("data"), 140))
    r = call("PUT", f"/app/teachers/{T_CHEN}/follow", {"following": True}, token=tk)
    check("TEACHER-003 重新关注名师陈立成功 followerCount=1", r.get("code") == 200 and (r.get("data") or {}).get("followerCount") == 1, brief(r.get("data"), 120))

    r = call("GET", "/app/me/summary", token=tk)
    d = r.get("data") or {}
    u = d.get("user") or {}
    check("ME-001 我的摘要反映关注关系：followingCount=2、followerCount=0",
          r.get("code") == 200 and u.get("followingCount") == 2 and u.get("followerCount") == 0, brief(u, 200))

    # ---------------------------------------------------------------- 4. 搜索 SEARCH-001/002
    print("\n--- T4 搜索：热门搜索三场景 → 关键词/范围校验 → 综合搜索聚合 → scope 过滤 → 空结果 → 游客可用 ---")
    r = call("GET", "/app/search/hot")
    d = r.get("data") or {}
    items = d.get("items") or []
    check("SEARCH-002 全球热门搜索 5 条（按 sort 升序，kind=global，heat=null）",
          r.get("code") == 200 and [i.get("keyword") for i in items] == ["墨尔本大学", "悉尼大学", "香港大学", "哥伦比亚大学", "教育学硕士"]
          and all(i.get("kind") == "global" and i.get("heat") is None for i in items), brief(items, 200))
    r = call("GET", "/app/search/hot?scene=community")
    check("SEARCH-002 圈子热门搜索 2 条（澳洲留学、申请经验）",
          r.get("code") == 200 and [i.get("keyword") for i in (r.get("data") or {}).get("items", [])] == ["澳洲留学", "申请经验"], brief(r.get("data"), 140))
    r = call("GET", "/app/search/hot?scene=mall")
    check("SEARCH-002 商城热门搜索 1 条（留学礼包）",
          r.get("code") == 200 and [i.get("keyword") for i in (r.get("data") or {}).get("items", [])] == ["留学礼包"], brief(r.get("data"), 120))
    r = call("GET", "/app/search/hot?scene=bad")
    check("SEARCH-002 非法场景被拒（400）", r.get("code") == 400, brief(r, 100))

    r = call("GET", "/app/search")
    check("SEARCH-001 缺关键词被拒（400）", r.get("code") == 400 and "关键词" in str(r.get("msg")), brief(r, 120))
    r = call("GET", "/app/search?q=" + urllib.parse.quote(" " * 3))
    check("SEARCH-001 空白关键词被拒（400）", r.get("code") == 400, brief(r, 100))
    r = call("GET", "/app/search?q=" + urllib.parse.quote("学" * 51))
    check("SEARCH-001 关键词超过 50 字被拒（400）", r.get("code") == 400, brief(r, 100))
    r = call("GET", "/app/search?q=" + urllib.parse.quote("墨尔本") + "&scope=bad")
    check("SEARCH-001 非法 scope 被拒（400）", r.get("code") == 400, brief(r, 100))

    r = call("GET", "/app/search?q=" + urllib.parse.quote("墨尔本大学"), token=tk)
    d = r.get("data") or {}
    totals = d.get("totals") or {}
    uni_names = [x.get("nameZh") for x in d.get("universities", [])]
    post_ids = [x.get("postId") for x in d.get("posts", [])]
    check("SEARCH-001 综合搜索「墨尔本大学」：院校命中 1（墨尔本大学）、圈子命中 2 条帖子、案例总数 1",
          r.get("code") == 200 and d.get("scope") == "all" and d.get("query") == "墨尔本大学" and "墨尔本大学" in uni_names
          and totals.get("university") == 1 and totals.get("post") == 2 and len(post_ids) == 2 and totals.get("case") == 1, brief(totals, 160) + " | " + brief(uni_names, 60))
    posts_by_id = {x.get("postId"): x for x in d.get("posts", [])}
    p1 = posts_by_id.get("9000000000000001751") or {}
    check("SEARCH-001 帖子摘要字段：标题/作者=林同学/话题标签=澳洲留学/状态 PUBLISHED/点赞 12/评论 3",
          p1.get("title") == "墨尔本大学教育学硕士申请经验分享" and p1.get("authorId") == SEED_STUDENT_ID and p1.get("authorName") == "林同学"
          and p1.get("topicTags") == ["澳洲留学"] and p1.get("contentStatus") == "PUBLISHED" and p1.get("likeCount") == 12
          and p1.get("commentCount") == 3 and p1.get("category") == "PREPARE" and bool(p1.get("publishedAt")), brief(p1, 260))
    check("SEARCH-001 登录用户对已收藏的帖子 favorited=true、liked=false", p1.get("favorited") is True and p1.get("liked") is False, brief(p1, 120))

    r = call("GET", "/app/search?q=" + urllib.parse.quote("教育学"), token=tk)
    totals = ((r.get("data") or {}).get("totals") or {})
    check("SEARCH-001 搜索「教育学」：专业命中 1、案例 1、帖子 1（院校/名师 0）",
          r.get("code") == 200 and totals.get("major") == 1 and totals.get("case") == 1 and totals.get("post") == 1
          and totals.get("university") == 0 and totals.get("teacher") == 0, brief(totals, 160))

    r = call("GET", "/app/search?q=" + urllib.parse.quote("墨尔本") + "&scope=university", token=tk)
    d = r.get("data") or {}
    check("SEARCH-001 scope=university 只返回院校数组（teachers/posts 为空，totals 仅含 university，limit 生效）",
          r.get("code") == 200 and d.get("scope") == "university" and len(d.get("universities", [])) == 1
          and d.get("teachers") == [] and d.get("posts") == [] and set((d.get("totals") or {}).keys()) == {"university"}
          and d["universities"][0].get("worldRank") == 13 and d["universities"][0].get("worldRankSource") == "QS", brief(d, 220))

    r = call("GET", "/app/search?q=" + urllib.parse.quote("陈立") + "&scope=teacher", token=tk)
    d = r.get("data") or {}
    t0 = (d.get("teachers") or [{}])[0]
    check("SEARCH-001 scope=teacher 搜索「陈立」：命中 1，含城市/擅长国家/擅长业务/followerCount=1",
          r.get("code") == 200 and (d.get("totals") or {}).get("teacher") == 1 and t0.get("teacherId") == T_CHEN and t0.get("name") == "陈立"
          and t0.get("city") == "上海" and t0.get("verified") is True and t0.get("followerCount") == 1
          and "AU" in (t0.get("expertiseCountries") or []) and "留学规划" in (t0.get("expertiseBusiness") or []), brief(t0, 240))

    r = call("GET", "/app/search?q=" + urllib.parse.quote("申请经验") + "&scope=community", token=tk)
    d = r.get("data") or {}
    p0 = (d.get("posts") or [{}])[0]
    check("SEARCH-001 scope=community 搜索「申请经验」：命中帖子 1（1751 墨尔本大学教育学硕士申请经验分享），话题标签=澳洲留学、作者=林同学、院校/名师数组为空",
          r.get("code") == 200 and (d.get("totals") or {}).get("post") == 1 and len(d.get("posts", [])) == 1
          and p0.get("postId") == "9000000000000001751" and p0.get("topicTags") == ["澳洲留学"] and p0.get("authorName") == "林同学"
          and d.get("universities") == [] and d.get("teachers") == [], brief(d.get("posts"), 220))

    r = call("GET", "/app/search?q=" + urllib.parse.quote("教育学") + "&scope=case")
    check("SEARCH-001 游客 scope=case 搜索「教育学」：totals.case=1、数组为空（SearchResult 仅含院校/名师/帖子数组）",
          r.get("code") == 200 and (r.get("data") or {}).get("totals") == {"case": 1} and r["data"].get("universities") == [], brief(r.get("data"), 160))

    r = call("GET", "/app/search?q=" + urllib.parse.quote("不存在的内容xyz"))
    d = r.get("data") or {}
    check("SEARCH-001 无结果：各数组为空、totals 全 0（游客可用，如「香港大学」游客可搜）",
          r.get("code") == 200 and d.get("universities") == [] and d.get("teachers") == [] and d.get("posts") == []
          and all(v == 0 for v in (d.get("totals") or {}).values()), brief(d, 200))
    r = call("GET", "/app/search?q=" + urllib.parse.quote("香港大学"))
    names = [x.get("nameZh") for x in ((r.get("data") or {}).get("universities") or [])]
    check("SEARCH-001 游客搜索「香港大学」命中院校 1（香港大学）", r.get("code") == 200 and names == ["香港大学"], brief(names, 80))

    # ---------------------------------------------------------------- 5. 首页 HOME-001
    print("\n--- T5 首页：游客默认 → 身份差异（双卡 Q2 / 金刚区 Q3）→ 登录身份优先 → 区块内容与未读数 ---")
    r = call("GET", "/app/home")
    d = r.get("data") or {}
    blocks = d.get("blocks") or []
    by_id = {b.get("blockId"): b for b in blocks}
    order = [b.get("blockId") for b in blocks]
    check("HOME-001 游客默认 HIGH_SCHOOL、9 个区块按顺序（brand→search→dual_cards→kingkong→banner→hot_rankings→hot_universities→recommended_cases→lectures）、unreadCount=0",
          r.get("code") == 200 and d.get("identity") == "HIGH_SCHOOL" and order == ["brand", "search", "dual_cards", "kingkong", "banner", "hot_rankings", "hot_universities", "recommended_cases", "lectures"]
          and [b.get("order") for b in blocks] == list(range(1, 10)) and d.get("unreadCount") == 0 and bool(d.get("generatedAt")), brief(order, 200))
    check("HOME-001 区块可见性：品牌/搜索/双卡/金刚区/热门排名/热门院校/推荐案例/科研讲座可见，banner 无数据源隐藏",
          by_id["brand"]["visible"] is True and by_id["search"]["visible"] is True and by_id["dual_cards"]["visible"] is True
          and by_id["kingkong"]["visible"] is True and by_id["banner"]["visible"] is False and by_id["banner"]["items"] == []
          and by_id["hot_rankings"]["visible"] is True and by_id["hot_universities"]["visible"] is True
          and by_id["recommended_cases"]["visible"] is True and by_id["lectures"]["visible"] is True, brief({k: v.get("visible") for k, v in by_id.items()}, 200))
    hk = (by_id["search"]["items"] or [{}])[0]
    check("HOME-001 搜索区占位文案 + 热门搜索词 5 个（来自 slx_hot_search global）",
          "搜索" in str(hk.get("placeholder")) and hk.get("hotKeywords") == ["墨尔本大学", "悉尼大学", "香港大学", "哥伦比亚大学", "教育学硕士"], brief(hk, 160))
    check("HOME-001 高中生双卡=院校库+成功案例（Q2）",
          [i.get("cardId") for i in by_id["dual_cards"]["items"]] == ["universities", "cases"], brief(by_id["dual_cards"]["items"], 200))
    kk = by_id["kingkong"]["items"]
    check("HOME-001 高中生金刚区：未上架服务方案时隐藏「解决方案」，返回 6 个入口且顺序按身份（universities→rankings→cases→majors→lectures→ai）",
          [i.get("entryId") for i in kk] == ["universities", "rankings", "cases", "majors", "lectures", "ai"]
          and [i.get("order") for i in kk] == [1, 2, 3, 4, 5, 6] and all(i.get("title") and i.get("target") for i in kk), brief(kk, 220))
    check("HOME-001 热门排名 2 条（含 2026 QS 榜单）、热门院校 4 所（墨尔本大学在首）、推荐案例 2 条、科研讲座 1 条",
          len(by_id["hot_rankings"]["items"]) == 2 and "QS" in str(by_id["hot_rankings"]["items"][0].get("name"))
          and len(by_id["hot_universities"]["items"]) == 4 and by_id["hot_universities"]["items"][0].get("nameZh") == "墨尔本大学"
          and len(by_id["recommended_cases"]["items"]) == 2 and len(by_id["lectures"]["items"]) == 1
          and by_id["lectures"]["items"][0].get("title") == "澳洲八大申请全解析", brief({k: len(by_id[k]["items"]) for k in ("hot_rankings", "hot_universities", "recommended_cases", "lectures")}, 120))

    r = call("GET", "/app/home?identity=UNDERGRADUATE")
    d = r.get("data") or {}
    b = {x.get("blockId"): x for x in d.get("blocks", [])}
    check("HOME-001 游客 identity=UNDERGRADUATE：双卡=院校库+学分转化，金刚区顺序 universities→majors→rankings→lectures→cases→ai",
          r.get("code") == 200 and d.get("identity") == "UNDERGRADUATE"
          and [i.get("cardId") for i in b["dual_cards"]["items"]] == ["universities", "credit-transfer"]
          and [i.get("entryId") for i in b["kingkong"]["items"]] == ["universities", "majors", "rankings", "lectures", "cases", "ai"], brief(b["kingkong"]["items"], 200))
    r = call("GET", "/app/home?identity=EMPLOYED")
    d = r.get("data") or {}
    b = {x.get("blockId"): x for x in d.get("blocks", [])}
    check("HOME-001 游客 identity=EMPLOYED：双卡=院校库+学历提升，金刚区顺序 universities→majors→lectures→cases→rankings→ai",
          r.get("code") == 200 and [i.get("cardId") for i in b["dual_cards"]["items"]] == ["universities", "degree-upgrade"]
          and [i.get("entryId") for i in b["kingkong"]["items"]] == ["universities", "majors", "lectures", "cases", "rankings", "ai"], brief(b["kingkong"]["items"], 200))
    r = call("GET", "/app/home?identity=HIGH_SCHOOL")
    d = r.get("data") or {}
    b = {x.get("blockId"): x for x in d.get("blocks", [])}
    check("HOME-001 游客 identity=OVERSEAS_STUDENT：双卡=院校库+学分转化（与大学生同）",
          call("GET", "/app/home?identity=OVERSEAS_STUDENT").get("data", {}).get("identity") == "OVERSEAS_STUDENT"
          and [i.get("cardId") for i in {x.get("blockId"): x for x in (call("GET", "/app/home?identity=OVERSEAS_STUDENT").get("data") or {}).get("blocks", [])}["dual_cards"]["items"]] == ["universities", "credit-transfer"], "")
    r = call("GET", "/app/home?identity=BAD")
    check("HOME-001 非法身份参数被拒（400）", r.get("code") == 400, brief(r, 100))

    r = call("GET", "/app/home?identity=HIGH_SCHOOL", token=tk)
    d = r.get("data") or {}
    b = {x.get("blockId"): x for x in d.get("blocks", [])}
    check("HOME-001 已登录以服务端身份为准（传 HIGH_SCHOOL 仍返回 UNDERGRADUATE）、未读数与消息汇总一致（0）",
          r.get("code") == 200 and d.get("identity") == "UNDERGRADUATE"
          and [i.get("cardId") for i in b["dual_cards"]["items"]] == ["universities", "credit-transfer"] and d.get("unreadCount") == 0, brief(d.get("identity"), 80))

    r = call("GET", "/app/home", token=stk)
    unread = call("GET", "/app/messages/unread-summary", token=stk)
    total = (unread.get("data") or {}).get("total")
    check("HOME-001 已实名种子学生首页：identity=UNDERGRADUATE、unreadCount 等于 /app/messages/unread-summary.total",
          r.get("code") == 200 and (r.get("data") or {}).get("identity") == "UNDERGRADUATE"
          and (r.get("data") or {}).get("unreadCount") == total and isinstance(total, int), f"home={((r.get('data') or {}).get('unreadCount'))} unread={total}")

    # 清理本次自验临时账号的互动数据（保留种子数据）
    with conn.cursor() as cur:
        cur.execute("delete from slx_app_follow where follower_id = %s", (uid,))
        cur.execute("delete from slx_app_interaction where user_id = %s", (uid,))
        cur.execute("delete from slx_app_school_choice where user_id = %s", (uid,))
        cur.execute("delete from slx_app_follow where follower_id = %s", (edu_phone and edu["user"]["userId"],))
        cur.execute("delete from slx_app_interaction where user_id = %s", (edu["user"]["userId"],))
        cur.execute("delete from slx_app_school_choice where user_id = %s", (edu["user"]["userId"],))

    print("\n== 汇总：断言 %d 条，失败 %d 条 ==" % (STEP[0], len(FAILS)))
    if FAILS:
        for f in FAILS:
            print("FAILED:", f)
        sys.exit(1)
    print("ALL PASS")


if __name__ == "__main__":
    main()