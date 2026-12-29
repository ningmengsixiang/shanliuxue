#!/usr/bin/env python3
"""闪留学 v2.0 三端共享 /app/** 契约角色穿测（学生 + 老师 + H5 入口快照）。

用法：python3 shanliuxue-app/tests/roleplay_e2e.py [base_url]
要求：后端 ruoyi-admin 已在 base_url（默认 http://127.0.0.1:8086）运行，且已加载演示数据。
"""
import json
import sys
import time
import urllib.error
import urllib.request

BASE = (sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:8086").rstrip("/")
CLIENT_ID = "e5cd7e4891bf95d1d19206ce24a7b32e"
RESULTS = []


def call(method, path, body=None, token=None, timeout=15):
    headers = {"clientid": CLIENT_ID, "Accept": "application/json"}
    data = None
    if body is not None:
        headers["Content-Type"] = "application/json"
        data = json.dumps(body, ensure_ascii=False).encode("utf-8")
    if token:
        headers["Authorization"] = "Bearer " + token
    req = urllib.request.Request(BASE + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=timeout) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        raw = e.read().decode("utf-8", errors="replace")
        try:
            return json.loads(raw)
        except Exception:
            return {"code": e.code, "msg": raw[:200], "data": None}


def check(name, cond, detail=""):
    RESULTS.append((name, bool(cond), detail))
    print(("PASS" if cond else "FAIL") + " | " + name + ((" | " + str(detail)[:180]) if detail else ""))
    return bool(cond)


def login(phone):
    call("POST", "/app/auth/sms-codes", {"phone": phone, "scene": "LOGIN"})
    agreements = call("GET", "/app/agreements")
    raw = agreements.get("data")
    items = raw if isinstance(raw, list) else (raw or {}).get("items", []) if isinstance(raw, dict) else []
    ids = []
    for item in items:
        aid = item.get("agreementVersionId") or item.get("agreementId") or item.get("id")
        if aid:
            ids.append(str(aid))
    if not ids:
        ids = ["9000000000000000001", "9000000000000000002"]
    r = call("POST", "/app/auth/sms-login", {"phone": phone, "code": "123456", "agreementVersionIds": ids})
    assert r.get("code") == 200, "login failed for %s: %s" % (phone, r)
    return r["data"]["tokens"]["accessToken"], r["data"]["user"]


def items(data):
    if isinstance(data, dict):
        return data.get("items") or data.get("list") or []
    return data if isinstance(data, list) else []


def step_student():
    print("\n=== 角色一：学生 13800000002（林同学） ===")
    token, user = login("13800000002")
    check("学生登录返回 token/用户", bool(token) and user.get("nickname") == "林同学", user.get("nickname"))

    boot = call("GET", "/app/bootstrap", token=token)
    bd = boot.get("data") or {}
    check("bootstrap 返回登录态/用户/未读", boot.get("code") == 200 and bd.get("loggedIn") is True and isinstance(bd.get("unread"), dict), bd.get("unread"))

    home = call("GET", "/app/home", token=token)
    check("首页 /app/home 返回 blocks", home.get("code") == 200 and isinstance((home.get("data") or {}).get("blocks"), list), len((home.get("data") or {}).get("blocks") or []))

    unis = call("GET", "/app/universities?limit=50", token=token)
    ulist = items(unis.get("data"))
    check("院校列表返回种子院校", unis.get("code") == 200 and len(ulist) >= 4, "count=%d" % len(ulist))
    uni = ulist[0]
    uid = uni["universityId"]

    detail = call("GET", "/app/universities/%s" % uid, token=token)
    dd = detail.get("data") or {}
    check("院校详情含简介与招生要求", detail.get("code") == 200 and bool(dd.get("nameZh")) and isinstance(dd.get("admission"), dict), dd.get("nameZh"))

    favs = call("GET", "/app/me/collections?kind=university&limit=100", token=token)
    fav_items = items(favs.get("data"))
    existed = any((f.get("targetId") == uid or f.get("universityId") == uid) for f in fav_items)
    if existed:
        call("DELETE", "/app/me/collections/university/%s" % uid, token=token)
    add_fav = call("PUT", "/app/me/collections/university/%s" % uid, {}, token=token)
    check("收藏院校成功", add_fav.get("code") == 200, add_fav.get("msg"))
    favs2 = call("GET", "/app/me/collections?kind=university&limit=100", token=token)
    has_fav = any((f.get("targetId") == uid or f.get("universityId") == uid) for f in items(favs2.get("data")))
    check("收藏列表可查到刚收藏院校", has_fav)
    del_fav = call("DELETE", "/app/me/collections/university/%s" % uid, token=token)
    check("取消收藏成功", del_fav.get("code") == 200, del_fav.get("msg"))
    favs3 = call("GET", "/app/me/collections?kind=university&limit=100", token=token)
    gone = not any((f.get("targetId") == uid or f.get("universityId") == uid) for f in items(favs3.get("data")))
    check("取消收藏后列表不再包含", gone)

    # 选校清单：确保首次加入可成功；若已存在则验证存在并清理
    sl0 = call("GET", "/app/me/school-list", token=token)
    sl0_items = items(sl0.get("data"))
    existing_item = next((s for s in sl0_items if s.get("universityId") == uid), None)
    created_item_id = existing_item.get("itemId") if existing_item else None
    if existing_item is None:
        added = call("POST", "/app/me/school-list", {"universityId": uid}, token=token)
        check("加入选校清单成功", added.get("code") == 200, added.get("msg"))
        ad = added.get("data") or {}
        created_item_id = ad.get("itemId") or ad.get("id")
    else:
        check("选校清单已含目标院校（幂等通过）", True, existing_item.get("itemId"))
    sl1 = call("GET", "/app/me/school-list", token=token)
    in_list = next((s for s in items(sl1.get("data")) if s.get("universityId") == uid), None)
    check("选校清单可查到目标院校", in_list is not None)
    if in_list and not created_item_id:
        created_item_id = in_list.get("itemId")
    if created_item_id:
        d = call("DELETE", "/app/me/school-list/%s" % created_item_id, token=token)
        check("清理测试选校项成功", d.get("code") == 200, d.get("msg"))

    majors = call("GET", "/app/majors?limit=50", token=token)
    check("专业列表返回数据", majors.get("code") == 200 and len(items(majors.get("data"))) >= 4, "count=%d" % len(items(majors.get("data"))))
    teachers = call("GET", "/app/teachers?limit=50", token=token)
    check("名师列表返回数据", teachers.get("code") == 200 and len(items(teachers.get("data"))) >= 2, "count=%d" % len(items(teachers.get("data"))))

    posts = call("GET", "/app/community/posts?limit=50", token=token)
    plist = items(posts.get("data"))
    check("圈子帖子列表返回数据", posts.get("code") == 200 and len(plist) >= 2, "count=%d" % len(plist))
    post = plist[0]
    pid = post["postId"]
    original_liked = bool(post.get("liked"))
    original_count = post.get("likeCount", 0)
    react = call("PUT", "/app/community/posts/%s/reaction" % pid, {"liked": not original_liked}, token=token)
    check("帖子点赞/取消点赞接口成功", react.get("code") == 200, react.get("msg"))
    posts2 = call("GET", "/app/community/posts?limit=50", token=token)
    p2 = next((p for p in items(posts2.get("data")) if p.get("postId") == pid), {})
    check("点赞状态已持久化", bool(p2.get("liked")) == (not original_liked), "liked=%s count=%s" % (p2.get("liked"), p2.get("likeCount")))
    call("PUT", "/app/community/posts/%s/reaction" % pid, {"liked": original_liked}, token=token)
    posts3 = call("GET", "/app/community/posts?limit=50", token=token)
    p3 = next((p for p in items(posts3.get("data")) if p.get("postId") == pid), {})
    check("恢复点赞初始状态", bool(p3.get("liked")) == original_liked and p3.get("likeCount") == original_count, "liked=%s count=%s" % (p3.get("liked"), p3.get("likeCount")))

    pd = call("GET", "/app/community/posts/%s" % pid, token=token)
    check("帖子详情可读取", pd.get("code") == 200 and bool((pd.get("data") or {}).get("title")), (pd.get("data") or {}).get("title"))
    pc = call("GET", "/app/community/posts/%s/comments?limit=50" % pid, token=token)
    check("帖子评论列表可读取", pc.get("code") == 200 and isinstance(items(pc.get("data")), list), "count=%d" % len(items(pc.get("data"))))

    msgs = call("GET", "/app/messages?limit=50", token=token)
    mlist = items(msgs.get("data"))
    check("消息中心返回消息", msgs.get("code") == 200 and len(mlist) >= 1, "count=%d" % len(mlist))

    summary = call("GET", "/app/me/summary", token=token)
    sd = summary.get("data") or {}
    check("我的页 summary 返回积分/未读/功能开关", summary.get("code") == 200 and isinstance(sd.get("points"), dict) and isinstance(sd.get("features"), dict) and isinstance(sd.get("user"), dict), "points=%s unread=%s" % ((sd.get("points") or {}).get("available"), sd.get("unreadCount")))

    orders = call("GET", "/app/orders?limit=10", token=token)
    check("我的订单接口可访问", orders.get("code") == 200, "count=%d" % len(items(orders.get("data"))))
    return token


def step_teacher():
    print("\n=== 角色二：老师 13900000001（陈立） ===")
    token, user = login("13900000001")
    check("老师登录返回 token/教育从业者身份", bool(token) and user.get("identity") == "EDUCATOR", (user.get("nickname"), user.get("identity")))
    boot = call("GET", "/app/bootstrap", token=token)
    bd = boot.get("data") or {}
    check("老师 bootstrap 身份为 EDUCATOR", boot.get("code") == 200 and (bd.get("user") or {}).get("identity") == "EDUCATOR")
    ov = call("GET", "/app/teacher/overview", token=token)
    od = ov.get("data") or {}
    check("老师工作台 overview 返回认证与统计", ov.get("code") == 200 and "teacherCertStatus" in od and "pendingStudentCount" in od, "cert=%s pending=%s offers=%s" % (od.get("teacherCertStatus"), od.get("pendingStudentCount"), od.get("offerCount")))
    st = call("GET", "/app/teacher/students?limit=20", token=token)
    check("老师「我的学生」列表可访问", st.get("code") == 200 and isinstance(items(st.get("data")), list), "count=%d" % len(items(st.get("data"))))
    home = call("GET", "/app/home", token=token)
    check("老师首页可访问", home.get("code") == 200)


def step_cross_platform_snapshot():
    print("\n=== 附：H5 静态入口快照（若 5199 已启动） ===")
    try:
        with urllib.request.urlopen("http://127.0.0.1:5199/index.html", timeout=5) as r:
            html = r.read().decode("utf-8", errors="replace")
        check("H5 静态入口 index.html 可访问", r.status == 200 and "闪留学" in html, "bytes=%d" % len(html))
    except Exception as e:
        check("H5 静态入口 index.html 可访问（跳过失败）", False, str(e))


def main():
    step_student()
    step_teacher()
    step_cross_platform_snapshot()
    passed = sum(1 for _, ok, _ in RESULTS if ok)
    total = len(RESULTS)
    print("\n=== 角色穿测汇总：%d/%d PASS ===" % (passed, total))
    failed = [n for n, ok, _ in RESULTS if not ok]
    if failed:
        print("FAILED:", failed)
        sys.exit(1)


if __name__ == "__main__":
    main()
