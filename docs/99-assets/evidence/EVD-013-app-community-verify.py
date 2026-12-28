#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""EVD-013：闪留学 App 社区（第十切片 S10，13 个 op）全链路验证脚本。

覆盖：COMM-001 帖子流（发现/关注/城市/话题/院校）、COMM-002 详情（含评论首屏）、COMM-003 发布（幂等+先发后审）、
COMM-004 编辑（仅作者）、COMM-005 评论列表（含楼中楼）、COMM-006 发表评论/回复（@、图片）、COMM-007 点赞/收藏/关注作者、
COMM-008 城市、COMM-009 话题页（排序/分页）、COMM-010 关注话题、COMM-011 热点、COMM-012 举报、COMM-013 下架申诉（7 天）。
运行：PYTHONPATH=/tmp/pylib python3 verify_s10.py http://127.0.0.1:8086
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
TOPIC_AU = 9000000000000001701
TOPIC_EXP = 9000000000000001702
SEED_POST1 = "9000000000000001751"
SEED_POST2 = "9000000000000001752"
SEED_USER_LIN = 9000000000000000301

FAILS = []
STEP = [0]
TEST_USERS = []
CREATED_POSTS = []
CREATED_COMMENTS = []
TOPIC_BEFORE = {}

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
        return {"raw": raw[:300].decode("utf-8", "replace")}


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
    t = dbq("select browse_count, post_count from slx_topic where id = %s", (TOPIC_AU,))[0]
    return {
        "user": dbq("select count(*) c from slx_app_user")[0]["c"],
        "post": dbq("select count(*) c from slx_post")[0]["c"],
        "comment": dbq("select count(*) c from slx_comment")[0]["c"],
        "report": dbq("select count(*) c from slx_report")[0]["c"],
        "appeal": dbq("select count(*) c from slx_appeal")[0]["c"],
        "topic_browse": t["browse_count"],
        "topic_post": t["post_count"],
        "hot_spot": dbq("select count(*) c from slx_ugc_hot_spot")[0]["c"],
    }


def cleanup():
    for uid in TEST_USERS:
        for table in ["slx_app_consent", "slx_app_checkin", "slx_points_ledger", "slx_user_task_progress",
                      "slx_app_device_token", "slx_user_status_log", "slx_app_interaction", "slx_app_school_choice",
                      "slx_rate_test_record", "slx_other_test_record"]:
            try:
                dbex(f"delete from {table} where user_id = %s", (uid,))
            except Exception:
                pass
        dbex("delete from slx_report where reporter_id = %s", (uid,))
        dbex("delete from slx_appeal where appellant_id = %s", (uid,))
        dbex("delete from slx_app_follow where follower_id = %s or target_id = %s", (uid, uid))
        dbex("delete from slx_comment where author_id = %s", (uid,))
        dbex("delete from slx_post where author_id = %s", (uid,))
        dbex("delete from slx_app_user where id = %s", (uid,))
    for pid in CREATED_POSTS:
        dbex("delete from slx_comment where post_id = %s", (pid,))
        dbex("delete from slx_appeal where content_type = 'POST' and content_id = %s", (pid,))
        dbex("delete from slx_post where id = %s", (pid,))
    if TOPIC_BEFORE:
        dbex("update slx_topic set browse_count = %s, post_count = %s where id = %s",
             (TOPIC_BEFORE["browse_count"], TOPIC_BEFORE["post_count"], TOPIC_AU))
        dbex("update slx_topic set browse_count = %s, post_count = %s where id = %s",
             (TOPIC_BEFORE["b2"], TOPIC_BEFORE["p2"], TOPIC_EXP))
    keys = subprocess.run(["redis-cli", "-a", "ruoyi123", "-n", "2", "--no-auth-warning", "--scan",
                           "--pattern", "shlx:app:post:idem:*"], capture_output=True, text=True).stdout.split()
    for k in keys:
        redis_cli("DEL", k)


def main():
    print(f"== EVD-013 App 社区（S10 13 个 op）自验 BASE={BASE} ==")
    base = counts()
    print("清理前基线:", base)
    for tid in (TOPIC_AU, TOPIC_EXP):
        r = dbq("select browse_count, post_count from slx_topic where id = %s", (tid,))[0]
        if tid == TOPIC_AU:
            TOPIC_BEFORE["browse_count"], TOPIC_BEFORE["post_count"] = r["browse_count"], r["post_count"]
        else:
            TOPIC_BEFORE["b2"], TOPIC_BEFORE["p2"] = r["browse_count"], r["post_count"]

    # 两个测试用户
    phone1 = "136" + str(int(time.time()))[-8:]
    r = sms_login(phone1)
    assert r.get("code") == 200, brief(r)
    tk1 = r["data"]["tokens"]["accessToken"]
    uid1 = int(r["data"]["user"]["userId"])
    nick1 = r["data"]["user"].get("nickname")
    TEST_USERS.append(uid1)
    time.sleep(1.05)
    phone2 = "135" + str(int(time.time()))[-8:]
    r = sms_login(phone2)
    assert r.get("code") == 200, brief(r)
    tk2 = r["data"]["tokens"]["accessToken"]
    uid2 = int(r["data"]["user"]["userId"])
    nick2 = r["data"]["user"].get("nickname")
    TEST_USERS.append(uid2)
    print(f"测试用户1 uid={uid1} nick={nick1}；测试用户2 uid={uid2} nick={nick2}")

    # ============================================================ COMM-008 / COMM-011
    print("\n---- 1. 城市 / 热点（COMM-008/011）----")
    r = call("GET", "/app/community/cities")
    d = r.get("data") or {}
    cities = d.get("cities") or []
    check("COMM-008 城市定位页（游客）：热门城市 7 个、字母索引 23 城含拼音、currentCity=null",
          r.get("code") == 200 and d.get("currentCity") is None and len(d.get("hotCities") or []) == 7
          and ("北京" in d.get("hotCities")) and ("墨尔本" in d.get("hotCities"))
          and len(cities) == 23 and cities[0] == {"name": "北京", "pinyin": "beijing"}
          and any(c.get("name") == "墨尔本" and c.get("pinyin") == "melbourne" for c in cities), brief(d, 260))
    r = call("GET", "/app/community/hot")
    d = r.get("data") or {}
    spots = d.get("hotSpots") or []
    check("COMM-011 热点与热搜（游客）：hotSearches 含热搜词（含墨尔本/悉尼/香港/哥伦比亚等）；hotSpots 3 条（title/heat/topicId）",
          r.get("code") == 200 and len(d.get("hotSearches") or []) >= 4
          and {"墨尔本大学", "悉尼大学", "香港大学", "哥伦比亚大学"}.issubset(set(d.get("hotSearches") or []))
          and len(spots) == 3 and spots[0] == {"title": "澳洲留学申请季开启", "heat": "98.6万", "topicId": str(TOPIC_AU)}
          and spots[1]["topicId"] == str(TOPIC_EXP), brief(d, 320))

    # ============================================================ COMM-001
    print("\n---- 2. 帖子流（COMM-001）----")
    r = call("GET", "/app/community/posts")
    d = r.get("data") or {}
    items = d.get("items") or []
    check("COMM-001 圈子发现（游客）：2 条种子帖按综合排序（1751 置顶，1752 次之），total=2",
          r.get("code") == 200 and d.get("total") == 2 and [i.get("postId") for i in items] == [SEED_POST1, SEED_POST2], brief(items, 260))
    p1 = items[0] if items else {}
    check("COMM-001 帖子摘要字段：title/authorName=林同学/likeCount=12/commentCount=3/favoriteCount=2/category=PREPARE/topicTags=[澳洲留学]/contentStatus=PUBLISHED/liked=false",
          p1.get("title") == "墨尔本大学教育学硕士申请经验分享" and p1.get("authorId") == str(SEED_USER_LIN)
          and p1.get("authorName") == "林同学" and p1.get("likeCount") == 12 and p1.get("commentCount") == 3
          and p1.get("favoriteCount") == 2 and p1.get("category") == "PREPARE" and p1.get("topicTags") == ["澳洲留学"]
          and p1.get("contentStatus") == "PUBLISHED" and p1.get("liked") is False and p1.get("favorited") is False
          and p1.get("publishedAt"), brief(p1, 320))
    r = call("GET", "/app/community/posts?limit=1")
    d = r.get("data") or {}
    check("COMM-001 limit=1 分页：items=1、hasMore=true、nextCursor=1、total=2",
          r.get("code") == 200 and len(d.get("items") or []) == 1 and d.get("hasMore") is True and d.get("nextCursor") == "1" and d.get("total") == 2)
    r = call("GET", "/app/community/posts?cursor=1&limit=1")
    d = r.get("data") or {}
    check("COMM-001 第二页：1752、hasMore=false、nextCursor=null",
          r.get("code") == 200 and [i.get("postId") for i in (d.get("items") or [])] == [SEED_POST2]
          and d.get("hasMore") is False and d.get("nextCursor") is None)
    r = call("GET", f"/app/community/posts?tab=university&universityId={9000000000000000101}")
    d = r.get("data") or {}
    check("COMM-001 tab=university&universityId=101 仅返回墨尔本大学帖 1751",
          r.get("code") == 200 and [i.get("postId") for i in (d.get("items") or [])] == [SEED_POST1] and d.get("total") == 1)
    r = call("GET", "/app/community/posts?tab=university&universityId=999999")
    check("COMM-001 院校不存在返回 404", r.get("code") == 404, brief(r, 100))
    r = call("GET", "/app/community/posts?tab=invalid")
    check("COMM-001 非法 tab 返回 400", r.get("code") == 400, brief(r, 100))

    # ============================================================ COMM-002
    print("\n---- 3. 帖子详情（COMM-002）----")
    r = call("GET", f"/app/community/posts/{SEED_POST1}")
    d = r.get("data") or {}
    check("COMM-002 帖子详情（游客）：正文/空图集/空 @/locationName=null/universityId=101/removedReason=null/canAppeal=false/评论首屏=[]",
          r.get("code") == 200 and "从语言考试到递交申请" in (d.get("body") or "") and d.get("images") == []
          and d.get("mentions") == [] and d.get("locationName") is None and d.get("universityId") == "9000000000000000101"
          and d.get("removedReason") is None and d.get("canAppeal") is False and d.get("comments") == []
          and d.get("topicTags") == ["澳洲留学"], brief(d, 320))
    r = call("GET", "/app/community/posts/999999")
    check("COMM-002 帖子不存在返回 404", r.get("code") == 404, brief(r, 100))
    r = call("GET", "/app/community/posts/abc")
    check("COMM-002 非法帖子 id 返回 404", r.get("code") == 404, brief(r, 100))

    # ============================================================ COMM-003
    print("\n---- 4. 发布帖子（COMM-003）----")
    post_body = {"title": "EVD-013 社区发帖测试", "body": "这是一条用于社区发布验证的帖子正文",
                 "category": "留学准备", "topicIds": [str(TOPIC_AU)], "imageFileIds": [],
                 "locationName": "墨尔本", "universityId": "9000000000000000101", "mentionedUserIds": [str(uid2)]}
    r = call("POST", "/app/community/posts", post_body, headers={"Idempotency-Key": "evd013-x"})
    check("COMM-003 未登录返回 401", r.get("code") == 401, brief(r, 100))
    r = call("POST", "/app/community/posts", post_body, token=tk1)
    check("COMM-003 缺少 Idempotency-Key 返回 400", r.get("code") == 400, brief(r, 100))
    key1 = "evd013-post-" + str(uid1)
    r = call("POST", "/app/community/posts", {**post_body, "title": ""}, token=tk1, headers={"Idempotency-Key": key1})
    check("COMM-003 标题为空返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/community/posts", {**post_body, "category": "不存在分类"}, token=tk1, headers={"Idempotency-Key": key1})
    check("COMM-003 分类不合法返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/community/posts", {**post_body, "topicIds": ["999999"]}, token=tk1, headers={"Idempotency-Key": key1})
    check("COMM-003 话题不存在返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/community/posts", {**post_body, "universityId": "999999"}, token=tk1, headers={"Idempotency-Key": key1})
    check("COMM-003 院校不存在返回 400", r.get("code") == 400, brief(r, 100))

    r = call("POST", "/app/community/posts", post_body, token=tk1, headers={"Idempotency-Key": key1})
    d = r.get("data") or {}
    post_id = d.get("postId")
    if post_id:
        CREATED_POSTS.append(int(post_id))
    check("COMM-003 发布成功（先发后审）：返回 postId、contentStatus=UNDER_REVIEW、category=PREPARE、locationName=墨尔本、region=墨尔本、universityId=101、topicTags=[澳洲留学]、mentions 1 个",
          r.get("code") == 200 and bool(post_id) and d.get("contentStatus") == "UNDER_REVIEW" and d.get("category") == "PREPARE"
          and d.get("locationName") == "墨尔本" and d.get("region") == "墨尔本"
          and d.get("universityId") == "9000000000000000101" and d.get("topicTags") == ["澳洲留学"]
          and d.get("mentions") == [str(uid2)] and d.get("authorId") == str(uid1) and d.get("publishedAt")
          and d.get("images") == [] and d.get("liked") is False, brief(d, 320))
    row = dbq("select * from slx_post where id = %s", (int(post_id),))[0] if post_id else {}
    check("COMM-003 落库：status=published / review_status=pending / topic_ids / mention_user_ids / location_json / city_code / university_id",
          row.get("status") == "published" and row.get("review_status") == "pending"
          and "9000000000000001701" in str(row.get("topic_ids")) and str(uid2) in str(row.get("mention_user_ids"))
          and "墨尔本" in str(row.get("location_json")) and row.get("city_code") == "墨尔本"
          and row.get("university_id") == 9000000000000000101 and row.get("author_id") == uid1, brief(str(row)[:300], 320))
    r = call("POST", "/app/community/posts", post_body, token=tk1, headers={"Idempotency-Key": key1})
    d2 = r.get("data") or {}
    n_same = dbq("select count(*) c from slx_post where title = %s", ("EVD-013 社区发帖测试",))[0]["c"]
    check("COMM-003 同一 Idempotency-Key 重试幂等：返回相同 postId，DB 仍 1 条",
          r.get("code") == 200 and d2.get("postId") == post_id and n_same == 1, brief(d2, 120))
    check("COMM-003 话题 post_count 递增 +1", dbq("select post_count from slx_topic where id = %s", (TOPIC_AU,))[0]["post_count"] == TOPIC_BEFORE["post_count"] + 1)

    r = call("GET", "/app/community/posts?tab=city&city=墨尔本")
    d = r.get("data") or {}
    check("COMM-001 tab=city&city=墨尔本 命中新帖 1 条", r.get("code") == 200 and [i.get("postId") for i in (d.get("items") or [])] == [post_id], brief(d, 200))
    r = call("GET", f"/app/community/posts?tab=topic&topicId={TOPIC_AU}")
    d = r.get("data") or {}
    check("COMM-001 tab=topic 命中 2 条（1751 + 新帖，按时间倒序）",
          r.get("code") == 200 and [i.get("postId") for i in (d.get("items") or [])] == [post_id, SEED_POST1] and d.get("total") == 2, brief(d, 200))
    r = call("GET", "/app/community/posts?tab=topic")
    check("COMM-001 tab=topic 缺 topicId 返回 400", r.get("code") == 400, brief(r, 100))
    r = call("GET", "/app/community/posts?tab=follow", token=tk2)
    check("COMM-001 tab=follow（未关注）返回空", r.get("code") == 200 and (r.get("data") or {}).get("items") == [], brief(r.get("data"), 120))

    # ============================================================ COMM-004
    print("\n---- 5. 编辑帖子（COMM-004）----")
    r = call("PATCH", "/app/community/posts/999999", {"title": "x"}, token=tk1)
    check("COMM-004 帖子不存在返回 404", r.get("code") == 404, brief(r, 100))
    r = call("PATCH", f"/app/community/posts/{post_id}", {"title": "越权编辑"}, token=tk2)
    check("COMM-004 非作者编辑返回 403", r.get("code") == 403, brief(r, 100))
    r = call("PATCH", f"/app/community/posts/{post_id}", {"category": "不存在"}, token=tk1)
    check("COMM-004 分类不合法返回 400", r.get("code") == 400, brief(r, 100))
    r = call("PATCH", f"/app/community/posts/{post_id}", {"title": "EVD-013 社区发帖测试（已编辑）", "body": "编辑后的正文",
                                                          "category": "相关专业", "locationName": "悉尼"}, token=tk1)
    d = r.get("data") or {}
    check("COMM-004 作者编辑成功：标题/正文/分类 MAJOR/地点 悉尼 更新，未传 topicIds 保持原话题",
          r.get("code") == 200 and d.get("title") == "EVD-013 社区发帖测试（已编辑）" and d.get("body") == "编辑后的正文"
          and d.get("category") == "MAJOR" and d.get("locationName") == "悉尼" and d.get("region") == "悉尼"
          and d.get("topicTags") == ["澳洲留学"], brief(d, 260))

    # ============================================================ COMM-005 / COMM-006
    print("\n---- 6. 评论列表与发表评论（COMM-005/006）----")
    r = call("GET", f"/app/community/posts/{post_id}/comments")
    d = r.get("data") or {}
    check("COMM-005 新帖评论列表为空：items=[]、total=0、hasMore=false", r.get("code") == 200 and d.get("items") == [] and d.get("total") == 0 and d.get("hasMore") is False)
    r = call("POST", f"/app/community/posts/{post_id}/comments", {"content": "x"})
    check("COMM-006 未登录返回 401", r.get("code") == 401, brief(r, 100))
    r = call("POST", f"/app/community/posts/{post_id}/comments", {"content": ""}, token=tk2)
    check("COMM-006 空内容返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/community/posts/999999/comments", {"content": "x"}, token=tk2)
    check("COMM-006 帖子不存在返回 404", r.get("code") == 404, brief(r, 100))
    r = call("POST", f"/app/community/posts/{post_id}/comments", {"content": "回复不存在", "parentCommentId": "999999"}, token=tk2)
    check("COMM-006 回复的评论不存在返回 400", r.get("code") == 400, brief(r, 100))

    r = call("POST", f"/app/community/posts/{post_id}/comments", {"content": "这是一条一级评论"}, token=tk2)
    d = r.get("data") or {}
    c1 = d.get("commentId")
    if c1:
        CREATED_COMMENTS.append(int(c1))
    check("COMM-006 发表一级评论：返回 commentId/postId/authorName/内容/images=[]/likeCount=0/liked=false/contentStatus=UNDER_REVIEW/replies=[]",
          r.get("code") == 200 and bool(c1) and d.get("postId") == post_id and d.get("authorName") == nick2
          and d.get("content") == "这是一条一级评论" and d.get("parentCommentId") is None and d.get("images") == []
          and d.get("likeCount") == 0 and d.get("liked") is False and d.get("contentStatus") == "UNDER_REVIEW"
          and d.get("createdAt"), brief(d, 280))
    r = call("POST", f"/app/community/posts/{post_id}/comments", {"content": "作者回复一级评论", "parentCommentId": c1}, token=tk1)
    d = r.get("data") or {}
    c2 = d.get("commentId")
    if c2:
        CREATED_COMMENTS.append(int(c2))
    check("COMM-006 作者回复一级评论：parentCommentId=c1、replyToUserId=uid2、replyToName=nick2",
          r.get("code") == 200 and bool(c2) and d.get("parentCommentId") == c1
          and d.get("replyToUserId") == str(uid2) and d.get("replyToName") == nick2, brief(d, 220))
    r = call("POST", f"/app/community/posts/{post_id}/comments", {"content": "回复楼中楼", "parentCommentId": c2}, token=tk2)
    d = r.get("data") or {}
    if d.get("commentId"):
        CREATED_COMMENTS.append(int(d["commentId"]))
    check("COMM-006 回复楼中楼：parentCommentId 归并到根评论 c1、replyToUserId=uid1（被回复者）",
          r.get("code") == 200 and d.get("parentCommentId") == c1 and d.get("replyToUserId") == str(uid1)
          and d.get("replyToName") == nick1, brief(d, 220))
    r = call("GET", f"/app/community/posts/{post_id}/comments")
    d = r.get("data") or {}
    items = d.get("items") or []
    reps = (items[0].get("replies") or []) if items else []
    check("COMM-005 评论列表：1 条一级评论、total=1、replies 2 条按时间顺序（作者回复 → 回复楼中楼）",
          r.get("code") == 200 and d.get("total") == 1 and len(items) == 1 and len(reps) == 2
          and reps[0].get("authorId") == str(uid1) and reps[1].get("authorId") == str(uid2)
          and reps[1].get("replyToName") == nick1, brief(items, 360))
    r = call("GET", f"/app/community/posts/{post_id}")
    d = r.get("data") or {}
    check("COMM-002 帖子详情评论首屏：comments 1 条含 2 条楼中楼；commentCount=3 与 DB 一致",
          r.get("code") == 200 and len(d.get("comments") or []) == 1
          and len(d["comments"][0].get("replies") or []) == 2 and d.get("commentCount") == 3
          and dbq("select comment_count from slx_post where id = %s", (int(post_id),))[0]["comment_count"] == 3, brief(d, 220))

    # ============================================================ COMM-007
    print("\n---- 7. 点赞/收藏/关注作者（COMM-007）----")
    r = call("PUT", f"/app/community/posts/{post_id}/reaction", {"liked": True})
    check("COMM-007 未登录返回 401", r.get("code") == 401, brief(r, 100))
    r = call("PUT", "/app/community/posts/999999/reaction", {"liked": True}, token=tk1)
    check("COMM-007 帖子不存在返回 404", r.get("code") == 404, brief(r, 100))
    r = call("PUT", f"/app/community/posts/{post_id}/reaction", {"liked": True, "favorited": True, "followingAuthor": True}, token=tk2)
    d = r.get("data") or {}
    check("COMM-007 用户2点赞+收藏+关注作者：liked/favorited/followingAuthor=true、likeCount=1、favoriteCount=1",
          r.get("code") == 200 and d.get("liked") is True and d.get("favorited") is True and d.get("followingAuthor") is True
          and d.get("likeCount") == 1 and d.get("favoriteCount") == 1, brief(d, 160))
    r = call("PUT", f"/app/community/posts/{post_id}/reaction", {"liked": True}, token=tk2)
    d = r.get("data") or {}
    check("COMM-007 重复点赞幂等：likeCount 仍 1、favorited 仍 true", r.get("code") == 200 and d.get("likeCount") == 1 and d.get("favorited") is True, brief(d, 120))
    r = call("GET", f"/app/community/posts/{post_id}", token=tk2)
    check("COMM-002 登录态详情回显 liked=true、favorited=true", r.get("code") == 200 and (r.get("data") or {}).get("liked") is True and (r.get("data") or {}).get("favorited") is True)
    r = call("PUT", f"/app/community/posts/{post_id}/reaction", {"liked": True}, token=tk1)
    d = r.get("data") or {}
    check("COMM-007 作者点赞：likeCount=2", r.get("code") == 200 and d.get("liked") is True and d.get("likeCount") == 2, brief(d, 120))
    r = call("PUT", f"/app/community/posts/{post_id}/reaction", {"liked": False, "favorited": False, "followingAuthor": False}, token=tk2)
    d = r.get("data") or {}
    check("COMM-007 用户2取消点赞/收藏/关注：liked/favorited/followingAuthor=false、likeCount=1、favoriteCount=0",
          r.get("code") == 200 and d.get("liked") is False and d.get("favorited") is False and d.get("followingAuthor") is False
          and d.get("likeCount") == 1 and d.get("favoriteCount") == 0, brief(d, 160))

    # ============================================================ COMM-009 / COMM-010
    print("\n---- 8. 话题页与关注话题（COMM-009/010）----")
    r = call("PUT", f"/app/community/topics/{TOPIC_AU}/follow", {"following": True}, token=tk2)
    d = r.get("data") or {}
    check("COMM-010 用户2关注话题：following=true、followerCount=1", r.get("code") == 200 and d.get("following") is True and d.get("followerCount") == 1, brief(d, 120))
    r = call("PUT", f"/app/community/topics/{TOPIC_AU}/follow", {"following": True}, token=tk2)
    check("COMM-010 重复关注幂等：followerCount 仍 1", r.get("code") == 200 and (r.get("data") or {}).get("followerCount") == 1)
    r = call("GET", "/app/community/posts?tab=follow", token=tk2)
    d = r.get("data") or {}
    check("COMM-001 tab=follow（已关注话题 1701）：返回 2 条（新帖 + 1751）",
          r.get("code") == 200 and [i.get("postId") for i in (d.get("items") or [])] == [post_id, SEED_POST1] and d.get("total") == 2, brief(d, 200))

    r = call("GET", f"/app/community/topics/{TOPIC_AU}")
    d = r.get("data") or {}
    posts = d.get("posts") or []
    check("COMM-009 话题页（游客）：name=澳洲留学、intro 非空、viewCount=原+1、postCount=2、followCount=1、following=false、posts 2 条（综合排序：1751 先）",
          r.get("code") == 200 and d.get("topicId") == str(TOPIC_AU) and d.get("name") == "澳洲留学" and d.get("intro")
          and d.get("viewCount") == TOPIC_BEFORE["browse_count"] + 1 and d.get("postCount") == 2 and d.get("followCount") == 1
          and d.get("following") is False and [p.get("postId") for p in posts] == [SEED_POST1, post_id], brief(d, 300))
    r = call("GET", f"/app/community/topics/{TOPIC_AU}?sort=最新")
    d = r.get("data") or {}
    check("COMM-009 sort=最新：新帖在 1751 之前", r.get("code") == 200 and [p.get("postId") for p in (d.get("posts") or [])] == [post_id, SEED_POST1], brief(d, 160))
    r = call("GET", f"/app/community/topics/{TOPIC_AU}?sort=最热&limit=1")
    d = r.get("data") or {}
    check("COMM-009 sort=最热&limit=1：首条 1751（12 赞）、hasMore=true、nextCursor=1",
          r.get("code") == 200 and [p.get("postId") for p in (d.get("posts") or [])] == [SEED_POST1]
          and d.get("hasMore") is True and d.get("nextCursor") == "1" and d.get("total") == 2, brief(d, 200))
    r = call("GET", f"/app/community/topics/{TOPIC_AU}", token=tk2)
    check("COMM-009 登录态：following=true", r.get("code") == 200 and (r.get("data") or {}).get("following") is True)
    r = call("GET", "/app/community/topics/999999")
    check("COMM-009 话题不存在返回 404", r.get("code") == 404, brief(r, 100))
    r = call("PUT", f"/app/community/topics/{TOPIC_AU}/follow", {"following": True})
    check("COMM-010 未登录返回 401", r.get("code") == 401, brief(r, 100))
    r = call("PUT", f"/app/community/topics/{TOPIC_AU}/follow", {}, token=tk2)
    check("COMM-010 缺少 following 返回 400", r.get("code") == 400, brief(r, 100))
    r = call("PUT", "/app/community/topics/999999/follow", {"following": True}, token=tk2)
    check("COMM-010 话题不存在返回 404", r.get("code") == 404, brief(r, 100))
    r = call("PUT", f"/app/community/topics/{TOPIC_AU}/follow", {"following": False}, token=tk2)
    d = r.get("data") or {}
    check("COMM-010 取关话题：following=false、followerCount=0", r.get("code") == 200 and d.get("following") is False and d.get("followerCount") == 0)

    # ============================================================ COMM-012
    print("\n---- 9. 举报（COMM-012）----")
    r = call("POST", "/app/community/reports", {"targetType": "POST", "targetId": SEED_POST1, "reason": "SPAM"})
    check("COMM-012 未登录返回 401", r.get("code") == 401, brief(r, 100))
    r = call("POST", "/app/community/reports", {"targetType": "BAD", "targetId": SEED_POST1, "reason": "SPAM"}, token=tk1)
    check("COMM-012 非法对象类型返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/community/reports", {"targetType": "POST", "targetId": SEED_POST1, "reason": "BAD"}, token=tk1)
    check("COMM-012 非法原因返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/community/reports", {"targetType": "POST", "targetId": "999999", "reason": "SPAM"}, token=tk1)
    check("COMM-012 举报对象不存在返回 404", r.get("code") == 404, brief(r, 100))
    r = call("POST", "/app/community/reports", {"targetType": "POST", "targetId": SEED_POST1, "reason": "SPAM", "detail": "疑似广告"}, token=tk1)
    d = r.get("data") or {}
    rep1 = d.get("reportId")
    check("COMM-012 举报帖子成功：返回 reportId + success=true，落库 pending",
          r.get("code") == 200 and bool(rep1) and d.get("success") is True
          and dbq("select status, description from slx_report where id = %s", (int(rep1),))[0] == {"status": "pending", "description": "疑似广告"}, brief(d, 120))
    r = call("POST", "/app/community/reports", {"targetType": "POST", "targetId": SEED_POST1, "reason": "SPAM"}, token=tk1)
    check("COMM-012 同一对象重复举报幂等：返回相同 reportId", r.get("code") == 200 and (r.get("data") or {}).get("reportId") == rep1)
    r = call("POST", "/app/community/reports", {"targetType": "COMMENT", "targetId": c1, "reason": "HARASSMENT"}, token=tk1)
    check("COMM-012 举报评论成功", r.get("code") == 200 and bool((r.get("data") or {}).get("reportId")) and (r.get("data") or {}).get("reportId") != rep1)
    r = call("POST", "/app/community/reports", {"targetType": "USER", "targetId": str(uid2), "reason": "OTHER"}, token=tk1)
    check("COMM-012 举报用户成功", r.get("code") == 200 and bool((r.get("data") or {}).get("reportId")))
    r = call("POST", "/app/community/reports", {"targetType": "TOPIC", "targetId": str(TOPIC_AU), "reason": "FALSE_INFO"}, token=tk1)
    check("COMM-012 举报话题成功", r.get("code") == 200 and bool((r.get("data") or {}).get("reportId")))

    # ============================================================ COMM-013
    print("\n---- 10. 下架申诉（COMM-013）----")
    r = call("POST", "/app/community/appeals", {"targetType": "POST", "targetId": post_id, "reason": "x"})
    check("COMM-013 未登录返回 401", r.get("code") == 401, brief(r, 100))
    r = call("POST", "/app/community/appeals", {"targetType": "USER", "targetId": post_id, "reason": "x"}, token=tk1)
    check("COMM-013 非法对象类型返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/community/appeals", {"targetType": "POST", "targetId": post_id, "reason": " "}, token=tk1)
    check("COMM-013 申诉理由为空返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/community/appeals", {"targetType": "POST", "targetId": "999999", "reason": "x"}, token=tk1)
    check("COMM-013 申诉内容不存在返回 404", r.get("code") == 404, brief(r, 100))
    r = call("POST", "/app/community/appeals", {"targetType": "POST", "targetId": post_id, "reason": "未下架测试"}, token=tk1)
    check("COMM-013 未下架帖子申诉返回 400（当前状态无需申诉）", r.get("code") == 400 and "无需申诉" in (r.get("msg") or ""), brief(r, 100))
    dbex("update slx_post set status = 'removed', machine_result_json = %s, update_time = now(3) where id = %s",
         (json.dumps({"reason": "包含违规广告"}, ensure_ascii=False), int(post_id)))
    r = call("POST", "/app/community/appeals", {"targetType": "POST", "targetId": post_id, "reason": "非作者申诉"}, token=tk2)
    check("COMM-013 非作者申诉返回 403", r.get("code") == 403, brief(r, 100))
    r = call("GET", f"/app/community/posts/{post_id}", token=tk1)
    d = r.get("data") or {}
    check("COMM-002 作者查看已下架帖：contentStatus=REMOVED、removedReason=包含违规广告、canAppeal=true、appealDeadlineAt 非空",
          r.get("code") == 200 and d.get("contentStatus") == "REMOVED" and d.get("removedReason") == "包含违规广告"
          and d.get("canAppeal") is True and d.get("appealDeadlineAt"), brief(d, 220))
    r = call("GET", f"/app/community/posts/{post_id}", token=tk2)
    check("COMM-002 他人查看已下架帖返回 404", r.get("code") == 404, brief(r, 100))
    r = call("POST", "/app/community/appeals", {"targetType": "POST", "targetId": post_id, "reason": "内容为正常经验分享，申请复核"}, token=tk1)
    d = r.get("data") or {}
    ap1 = d.get("appealId")
    check("COMM-013 作者申诉成功：返回 appealId + success=true，slx_appeal 落库 pending，帖子状态 appeal_pending",
          r.get("code") == 200 and bool(ap1) and d.get("success") is True
          and dbq("select status from slx_appeal where id = %s", (int(ap1),))[0]["status"] == "pending"
          and dbq("select status from slx_post where id = %s", (int(post_id),))[0]["status"] == "appeal_pending", brief(d, 120))
    r = call("POST", "/app/community/appeals", {"targetType": "POST", "targetId": post_id, "reason": "再次申诉"}, token=tk1)
    check("COMM-013 申诉中再次申诉返回 400（已有申诉正在处理中）", r.get("code") == 400 and "已有申诉" in (r.get("msg") or ""), brief(r, 100))
    r = call("GET", f"/app/community/posts/{post_id}", token=tk1)
    check("COMM-002 申诉中详情：contentStatus=APPEAL_PENDING、canAppeal=false",
          r.get("code") == 200 and (r.get("data") or {}).get("contentStatus") == "APPEAL_PENDING" and (r.get("data") or {}).get("canAppeal") is False)

    # 超期申诉：临时再发一帖并置为 8 天前下架
    r = call("POST", "/app/community/posts", {**post_body, "title": "EVD-013 超期申诉帖", "topicIds": []},
             token=tk1, headers={"Idempotency-Key": key1 + "-exp"})
    exp_id = (r.get("data") or {}).get("postId")
    if exp_id:
        CREATED_POSTS.append(int(exp_id))
    dbex("update slx_post set status = 'removed', update_time = date_sub(now(3), interval 8 day) where id = %s", (int(exp_id),))
    r = call("POST", "/app/community/appeals", {"targetType": "POST", "targetId": exp_id, "reason": "超期申诉"}, token=tk1)
    check("COMM-013 下架超过 7 天申诉返回 400（已超过 7 天申诉期限）", r.get("code") == 400 and "7 天" in (r.get("msg") or ""), brief(r, 100))

    # ============================================================ 清理与基线
    print("\n---- 清理测试数据并复核基线 ----")
    cleanup()
    after = counts()
    print("清理后基线:", after)
    check("清理后 DB 基线恢复（user/post/comment/report/appeal/话题浏览与帖子计数/热点 与清理前一致）",
          after == base, brief({"before": base, "after": after}, 420))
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