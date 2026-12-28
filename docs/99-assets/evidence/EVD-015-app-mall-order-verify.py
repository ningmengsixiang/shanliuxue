#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""EVD-015：闪留学 App 商城/购物车/订单/优惠券（第十二切片 S12，17 个 op）全链路验证脚本。"""
import json, subprocess, sys, time, urllib.error, urllib.parse, urllib.request
import pymysql

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:8086"
TENANT = "000000"
AGREEMENTS = ["9000000000000000001", "9000000000000000002"]
G1, G2, G3, G4 = "9000000000000004001", "9000000000000004002", "9000000000000004003", "9000000000000004004"
T1, T2, T3, T4 = "9000000000000005001", "9000000000000005002", "9000000000000005003", "9000000000000005004"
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
            raw = resp.read()
            st = resp.status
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


def brief(v, n=260):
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


def snap_goods():
    return {r["id"]: (r["stock"], r["sold_count"]) for r in dbq("select id, stock, sold_count from slx_goods")}


def restore_goods(s):
    for gid, (stock, sold) in s.items():
        dbex("update slx_goods set stock=%s, sold_count=%s where id=%s", (stock, sold, gid))


def base_counts():
    return {
        "order": dbq("select count(*) c from slx_order")[0]["c"],
        "item": dbq("select count(*) c from slx_order_item")[0]["c"],
        "log": dbq("select count(*) c from slx_order_status_log")[0]["c"],
        "pay": dbq("select count(*) c from slx_payment_record")[0]["c"],
        "cart": dbq("select count(*) c from slx_cart_item")[0]["c"],
        "fp": dbq("select count(*) c from slx_goods_footprint")[0]["c"],
        "review": dbq("select count(*) c from slx_order_review")[0]["c"],
        "ci": dbq("select count(*) c from slx_coupon_instance")[0]["c"],
        "ledger": dbq("select count(*) c from slx_points_ledger")[0]["c"],
        "user": dbq("select count(*) c from slx_app_user")[0]["c"],
    }


def cleanup(goods_snap, tpl_snap):
    for uid in TEST_USERS:
        oids = [r["id"] for r in dbq("select id from slx_order where user_id=%s", (uid,))]
        for oid in oids:
            dbex("delete from slx_order_status_log where order_id=%s", (oid,))
            dbex("delete from slx_payment_record where order_id=%s", (oid,))
            dbex("delete from slx_order_item where order_id=%s", (oid,))
            dbex("delete from slx_order_review where order_id=%s", (oid,))
        dbex("delete from slx_order where user_id=%s", (uid,))
        dbex("delete from slx_cart_item where user_id=%s", (uid,))
        dbex("delete from slx_goods_footprint where user_id=%s", (uid,))
        dbex("delete from slx_coupon_instance where user_id=%s", (uid,))
        dbex("delete from slx_points_ledger where user_id=%s", (uid,))
        for t in ["slx_app_consent", "slx_app_checkin", "slx_user_task_progress", "slx_app_device_token", "slx_user_status_log"]:
            try:
                dbex(f"delete from {t} where user_id=%s", (uid,))
            except Exception:
                pass
        dbex("delete from slx_app_user where id=%s", (uid,))
    restore_goods(goods_snap)
    for tid, issued in tpl_snap.items():
        dbex("update slx_coupon_template set issued_qty=%s where id=%s", (issued, tid))
    for pat in ["shlx:app:order:idem:*", "shlx:app:order:pay:idem:*"]:
        keys = subprocess.run(["redis-cli", "-a", "ruoyi123", "-n", "2", "--no-auth-warning", "--scan", "--pattern", pat],
                              capture_output=True, text=True).stdout.split()
        for k in keys:
            redis_cli("DEL", k)


def main():
    print(f"== EVD-015 App 商城/购物车/订单/优惠券 S12（17 个 op）自验 BASE={BASE} ==")
    goods_snap = snap_goods()
    tpl_snap = {r["id"]: r["issued_qty"] for r in dbq("select id, issued_qty from slx_coupon_template")}
    before = base_counts()
    print("清理前基线:", before)
    ts = str(int(time.time()))[-8:]
    uid1, tk1 = new_user("132" + ts)
    time.sleep(1.05)
    uid2, tk2 = new_user("131" + ts)
    dbex("update slx_app_user set points_balance=2000 where id=%s", (uid1,))
    dbex("update slx_app_user set points_balance=100 where id=%s", (uid2,))
    print(f"测试用户1 uid={uid1}；测试用户2 uid={uid2}")

    # ================= MALL =================
    print("\n---- 1. MALL-001..003 商城首页/详情/足迹 ----")
    r = call("GET", "/app/mall/home")
    check("MALL-001 未登录返回 401", r.get("code") == 401, brief(r, 80))
    r = call("GET", "/app/mall/home", token=tk1)
    d = r.get("data") or {}
    pg = d.get("popularGoods") or []
    check("MALL-001 首页返回在售商品 3 条（下架商品不出现），按 sort 排序", r.get("code") == 200 and len(pg) == 3 and pg[0].get("goodsId") == G1 and all(x.get("goodsId") != G4 for x in pg), brief(d, 300))
    check("MALL-001 商品摘要字段完整（tags/pointsPrice/cashPrice/exchangedCount/inStock）", pg and pg[0].get("tags") == ["热门", "虚拟"] and pg[0].get("pointsPrice") == 500 and pg[0].get("cashPrice", {}).get("amount") == "199.00" and pg[0].get("cashPrice", {}).get("currency") == "CNY" and pg[0].get("exchangedCount") == 12 and pg[0].get("inStock") is True, brief(pg[0] if pg else {}, 300))
    check("MALL-001 couponCount=0、pendingReceiptCount=0、banners=[]", d.get("couponCount") == 0 and d.get("pendingReceiptCount") == 0 and d.get("banners") == [], brief(d, 200))
    r = call("GET", f"/app/mall/goods/{G1}", token=tk1)
    d = r.get("data") or {}
    check("MALL-002 商品详情（虚拟商品：isVirtual=true、returnable=false、stock=null、detail/gallery 字段存在）", r.get("code") == 200 and d.get("goodsId") == G1 and d.get("isVirtual") is True and d.get("returnable") is False and d.get("stock") is None and "detail" in d and d.get("gallery") == [] and d.get("cashPrice", {}).get("amount") == "199.00", brief(d, 300))
    r = call("GET", f"/app/mall/goods/{G4}", token=tk1)
    check("MALL-002 已下架商品返回 404", r.get("code") == 404, brief(r, 80))
    r = call("GET", "/app/mall/goods/abc", token=tk1)
    check("MALL-002 非法商品 ID 返回 404", r.get("code") == 404, brief(r, 80))
    r = call("GET", "/app/mall/footprints", token=tk1)
    d = r.get("data") or {}
    check("MALL-003 浏览详情后生成足迹（1 条 4001）", r.get("code") == 200 and len(d.get("items") or []) == 1 and d["items"][0]["goodsId"] == G1 and d.get("hasMore") is False, brief(d, 200))
    call("GET", f"/app/mall/goods/{G2}", token=tk1)
    time.sleep(1.1)
    call("GET", f"/app/mall/goods/{G3}", token=tk1)
    call("GET", f"/app/mall/goods/{G2}", token=tk1)
    r = call("GET", "/app/mall/footprints?limit=2", token=tk1)
    d = r.get("data") or {}
    check("MALL-003 足迹倒序去重（重复浏览 4002 置顶，共 3 条；limit=2 首页 [4002,4003]，hasMore=true，nextCursor=2）", r.get("code") == 200 and [x["goodsId"] for x in d.get("items", [])] == [G2, G3] and d.get("hasMore") is True and d.get("nextCursor") == "2", brief(d, 260))
    r = call("GET", "/app/mall/footprints?cursor=2&limit=2", token=tk1)
    d = r.get("data") or {}
    check("MALL-003 足迹第二页 [4001]、hasMore=false、nextCursor=null", r.get("code") == 200 and [x["goodsId"] for x in d.get("items", [])] == [G1] and d.get("hasMore") is False and d.get("nextCursor") is None, brief(d, 200))
    r = call("GET", "/app/mall/footprints", token=tk2)
    check("MALL-003 用户2 足迹为空（仅本人）", r.get("code") == 200 and (r.get("data") or {}).get("items") == [], brief(r, 120))
    r = call("GET", "/app/mall/footprints?cursor=bad", token=tk1)
    check("MALL-003 非法 cursor 返回 400", r.get("code") == 400, brief(r, 80))

    # ================= COUPON =================
    print("\n---- 2. COUPON-001..002 优惠券 ----")
    r = call("GET", "/app/coupons")
    check("COUPON-001 未登录返回 401", r.get("code") == 401, brief(r, 80))
    r = call("GET", "/app/coupons", token=tk1)
    check("COUPON-001 初始优惠券为空 total=0", r.get("code") == 200 and (r.get("data") or {}).get("total") == 0 and r["data"]["items"] == [], brief(r, 120))
    r = call("POST", f"/app/coupons/{T1}/claim")
    check("COUPON-002 未登录返回 401", r.get("code") == 401, brief(r, 80))
    r = call("POST", f"/app/coupons/{T1}/claim", token=tk1)
    d = r.get("data") or {}
    check("COUPON-002 领取满100减20成功（UNUSED/20.00/门槛100.00/有效期）", r.get("code") == 200 and d.get("status") == "UNUSED" and d.get("name") == "满100减20" and d.get("amount", {}).get("amount") == "20.00" and d.get("threshold", {}).get("amount") == "100.00" and d.get("validFrom") and d.get("validUntil") and d.get("applicableType") == "ALL", brief(d, 300))
    c1 = d.get("couponInstanceId")
    check("COUPON-002 模板已领数 +1（1）", dbq("select issued_qty from slx_coupon_template where id=%s", (T1,))[0]["issued_qty"] == 1, "")
    r = call("POST", f"/app/coupons/{T1}/claim", token=tk1)
    check("COUPON-002 超过每人限领返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", f"/app/coupons/{T4}/claim", token=tk1)
    check("COUPON-002 已停用模板返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/coupons/999999/claim", token=tk1)
    check("COUPON-002 不存在模板返回 404", r.get("code") == 404, brief(r, 100))
    r = call("POST", f"/app/coupons/{T2}/claim", token=tk1)
    d = r.get("data") or {}
    check("COUPON-002 领取满200减50（FIXED 固定有效期）", r.get("code") == 200 and d.get("amount", {}).get("amount") == "50.00" and d.get("validFrom") and d.get("validUntil"), brief(d, 200))
    r = call("POST", f"/app/coupons/{T3}/claim", token=tk1)
    check("COUPON-002 领取立减10元券", r.get("code") == 200, brief(r, 100))
    r = call("GET", "/app/coupons", token=tk1)
    d = r.get("data") or {}
    check("COUPON-001 我的优惠券 total=3，全部 UNUSED（倒序）", r.get("code") == 200 and d.get("total") == 3 and len(d.get("items", [])) == 3 and all(x["status"] == "UNUSED" for x in d["items"]), brief(d, 260))
    c3 = next(x["couponInstanceId"] for x in d["items"] if x["name"] == "立减10元券")
    r = call("GET", "/app/coupons?status=USED", token=tk1)
    check("COUPON-001 status=USED 返回空", r.get("code") == 200 and (r.get("data") or {}).get("total") == 0, brief(r, 100))
    r = call("GET", "/app/coupons?status=BAD", token=tk1)
    check("COUPON-001 非法 status 返回 400", r.get("code") == 400, brief(r, 80))
    r = call("GET", "/app/coupons?limit=1", token=tk1)
    d = r.get("data") or {}
    check("COUPON-001 limit=1 分页 hasMore=true nextCursor=1", r.get("code") == 200 and len(d.get("items", [])) == 1 and d.get("hasMore") is True and d.get("nextCursor") == "1", brief(d, 180))
    r = call("POST", f"/app/coupons/{T1}/claim", token=tk2)
    check("COUPON-002 用户2 可独立领取同模板（issued_qty=2）", r.get("code") == 200 and dbq("select issued_qty from slx_coupon_template where id=%s", (T1,))[0]["issued_qty"] == 2, brief(r, 120))

    # ================= CART =================
    print("\n---- 3. CART-001..004 购物车 ----")
    r = call("GET", "/app/cart")
    check("CART-001 未登录返回 401", r.get("code") == 401, brief(r, 80))
    r = call("GET", "/app/cart", token=tk1)
    d = r.get("data") or {}
    check("CART-001 初始购物车为空（selectedTotal=null、selectedPoints=null）", r.get("code") == 200 and d.get("items") == [] and d.get("selectedTotal") is None and d.get("selectedPoints") is None, brief(d, 160))
    r = call("POST", "/app/cart/items", {"goodsId": G2, "quantity": 1})
    check("CART-002 未登录返回 401", r.get("code") == 401, brief(r, 80))
    r = call("POST", "/app/cart/items", {"goodsId": G2}, token=tk1)
    check("CART-002 缺数量返回 400", r.get("code") == 400, brief(r, 80))
    r = call("POST", "/app/cart/items", {"goodsId": G2, "quantity": 0}, token=tk1)
    check("CART-002 数量 0 返回 400", r.get("code") == 400, brief(r, 80))
    r = call("POST", "/app/cart/items", {"goodsId": G4, "quantity": 1}, token=tk1)
    check("CART-002 下架商品返回 404", r.get("code") == 404, brief(r, 80))
    r = call("POST", "/app/cart/items", {"goodsId": G2, "quantity": 2}, token=tk1)
    d = r.get("data") or {}
    it = (d.get("items") or [{}])[0]
    check("CART-002 加入 4002×2：items=1、quantity=2、selected=true、cashPrice=59.90、selectedTotal=119.80、selectedPoints=1600", r.get("code") == 200 and len(d.get("items", [])) == 1 and it.get("quantity") == 2 and it.get("selected") is True and it.get("cashPrice", {}).get("amount") == "59.90" and d.get("selectedTotal", {}).get("amount") == "119.80" and d.get("selectedPoints") == 1600, brief(d, 320))
    item1 = it.get("itemId")
    r = call("POST", "/app/cart/items", {"goodsId": G2, "quantity": 1}, token=tk1)
    d = r.get("data") or {}
    check("CART-002 重复加购 4002 合并数量为 3（selectedTotal=179.70）", r.get("code") == 200 and len(d.get("items", [])) == 1 and d["items"][0]["quantity"] == 3 and d.get("selectedTotal", {}).get("amount") == "179.70", brief(d, 200))
    r = call("POST", "/app/cart/items", {"goodsId": G3, "quantity": 2}, token=tk1)
    d = r.get("data") or {}
    check("CART-002 加入 4003×2：items=2、selectedTotal=257.70、selectedPoints=3000", r.get("code") == 200 and len(d.get("items", [])) == 2 and d.get("selectedTotal", {}).get("amount") == "257.70" and d.get("selectedPoints") == 3000, brief(d, 260))
    item2 = [x for x in d["items"] if x["goodsId"] == G3][0]["itemId"]
    r = call("POST", "/app/cart/items", {"goodsId": G3, "quantity": 2}, token=tk1)
    check("CART-002 超库存（4003 库存 3，2+2>3）返回 400", r.get("code") == 400, brief(r, 100))
    r = call("PATCH", f"/app/cart/items/{item1}", {"quantity": 1}, token=tk1)
    d = r.get("data") or {}
    check("CART-003 修改 item1 数量为 1 → selectedTotal=137.90、selectedPoints=1400", r.get("code") == 200 and d.get("selectedTotal", {}).get("amount") == "137.90" and d.get("selectedPoints") == 1400, brief(d, 180))
    r = call("PATCH", f"/app/cart/items/{item2}", {"selected": False}, token=tk1)
    d = r.get("data") or {}
    check("CART-003 取消选中 item2 → 仅 item1 计入 selectedTotal=59.90、selectedCount=1", r.get("code") == 200 and d.get("selectedTotal", {}).get("amount") == "59.90" and d.get("selectedPoints") == 800 and d.get("selectedCount") == 1, brief(d, 180))
    r = call("PATCH", f"/app/cart/items/{item1}", {"quantity": 0}, token=tk1)
    check("CART-003 数量 0 返回 400", r.get("code") == 400, brief(r, 80))
    r = call("PATCH", f"/app/cart/items/{item1}", {"selected": "yes"}, token=tk1)
    check("CART-003 selected 非布尔返回 400", r.get("code") == 400, brief(r, 80))
    r = call("PATCH", f"/app/cart/items/{item1}", {"selected": True}, token=tk2)
    check("CART-003 修改他人条目返回 404", r.get("code") == 404, brief(r, 80))
    r = call("DELETE", f"/app/cart/items/{item1}", token=tk2)
    check("CART-004 删除他人条目返回 404", r.get("code") == 404, brief(r, 80))
    r = call("PATCH", f"/app/cart/items/{item2}", {"selected": True, "quantity": 2}, token=tk1)
    d = r.get("data") or {}
    check("CART-003 恢复 item2 选中并设数量 2 → selectedTotal=137.90、selectedPoints=1400", r.get("code") == 200 and d.get("selectedTotal", {}).get("amount") == "137.90" and d.get("selectedPoints") == 1400, brief(d, 180))
    call("DELETE", f"/app/cart/items/{item2}", token=tk1)
    r = call("DELETE", f"/app/cart/items/{item2}", token=tk1)
    check("CART-004 重复删除返回 404", r.get("code") == 404, brief(r, 80))

    # ================= ORDER preview =================
    print("\n---- 4. ORDER-001 确认订单预览 ----")
    r = call("POST", "/app/orders/preview", {"source": "DIRECT", "items": [{"goodsId": G1, "quantity": 1}], "payChannel": "WECHAT"})
    check("ORDER-001 未登录返回 401", r.get("code") == 401, brief(r, 80))
    r = call("POST", "/app/orders/preview", {"source": "DIRECT", "payChannel": "WECHAT"}, token=tk1)
    check("ORDER-001 DIRECT 缺 items 返回 400", r.get("code") == 400, brief(r, 80))
    r = call("POST", "/app/orders/preview", {"source": "DIRECT", "items": [{"goodsId": G4, "quantity": 1}], "payChannel": "WECHAT"}, token=tk1)
    check("ORDER-001 下架商品返回 404", r.get("code") == 404, brief(r, 80))
    r = call("POST", "/app/orders/preview", {"source": "BAD", "payChannel": "WECHAT"}, token=tk1)
    check("ORDER-001 非法 source 返回 400", r.get("code") == 400, brief(r, 80))
    r = call("POST", "/app/orders/preview", {"source": "DIRECT", "items": [{"goodsId": G1, "quantity": 1}], "payChannel": "CASH"}, token=tk1)
    check("ORDER-001 非法 payChannel 返回 400", r.get("code") == 400, brief(r, 80))
    r = call("POST", "/app/orders/preview", {"source": "DIRECT", "items": [{"goodsId": G1, "quantity": 1}], "payChannel": "WECHAT"}, token=tk1)
    d = r.get("data") or {}
    check("ORDER-001 预览 4001×1 WECHAT：goodsTotal=199.00、shipping=0.00、discount=0.00、payable=199.00、pointsTotal=500、availablePoints=2000、paymentOptions 含 POINTS", r.get("code") == 200 and d.get("goodsTotal", {}).get("amount") == "199.00" and d.get("shippingFee", {}).get("amount") == "0.00" and d.get("couponDiscount", {}).get("amount") == "0.00" and d.get("payable", {}).get("amount") == "199.00" and d.get("pointsTotal") == 500 and d.get("availablePoints") == 2000 and "POINTS" in (d.get("paymentOptions") or []) and d.get("payablePoints") is None and len(d.get("items") or []) == 1, brief(d, 360))
    r = call("POST", "/app/orders/preview", {"source": "DIRECT", "items": [{"goodsId": G1, "quantity": 1}], "couponInstanceId": c1, "payChannel": "ALIPAY"}, token=tk1)
    d = r.get("data") or {}
    check("ORDER-001 使用满100减20券：couponDiscount=20.00、payable=179.00", r.get("code") == 200 and d.get("couponDiscount", {}).get("amount") == "20.00" and d.get("payable", {}).get("amount") == "179.00", brief(d, 220))
    r = call("POST", "/app/orders/preview", {"source": "DIRECT", "items": [{"goodsId": G3, "quantity": 1}], "couponInstanceId": c1, "payChannel": "WECHAT"}, token=tk1)
    check("ORDER-001 未达券门槛（39<100）返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/orders/preview", {"source": "DIRECT", "items": [{"goodsId": G3, "quantity": 4}], "payChannel": "WECHAT"}, token=tk1)
    check("ORDER-001 超库存（4003 库存 3）返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", "/app/orders/preview", {"source": "DIRECT", "items": [{"goodsId": G1, "quantity": 2}], "payChannel": "POINTS"}, token=tk1)
    d = r.get("data") or {}
    check("ORDER-001 POINTS 预览：payable=0.00、pointsTotal=1000、payablePoints=1000、availablePoints=2000", r.get("code") == 200 and d.get("payable", {}).get("amount") == "0.00" and d.get("pointsTotal") == 1000 and d.get("payablePoints") == 1000 and d.get("availablePoints") == 2000, brief(d, 260))
    r = call("POST", "/app/orders/preview", {"source": "DIRECT", "items": [{"goodsId": G1, "quantity": 1}], "couponInstanceId": c1, "payChannel": "WECHAT"}, token=tk2)
    check("ORDER-001 使用他人优惠券返回 400", r.get("code") == 400, brief(r, 100))

    # ================= ORDER create / pay / cancel / confirm / evaluate =================
    print("\n---- 5. ORDER-002..008 创建/列表/详情/支付/取消/确认/评价 ----")
    r = call("POST", "/app/orders", {"source": "DIRECT", "items": [{"goodsId": G1, "quantity": 1}], "payChannel": "WECHAT"}, headers={"Idempotency-Key": "nk-noauth"})
    check("ORDER-002 未登录返回 401", r.get("code") == 401, brief(r, 80))
    r = call("POST", "/app/orders", {"source": "DIRECT", "items": [{"goodsId": G1, "quantity": 1}], "payChannel": "WECHAT"}, token=tk1)
    check("ORDER-002 缺 Idempotency-Key 返回 400", r.get("code") == 400, brief(r, 80))
    r = call("POST", "/app/orders", {"source": "DIRECT", "items": [{"goodsId": G1, "quantity": 5}], "payChannel": "POINTS"}, token=tk1, headers={"Idempotency-Key": "s12-k0"})
    check("ORDER-002 积分不足（2500>2000）返回 42213 且不生成订单", r.get("code") == 42213 and dbq("select count(*) c from slx_order where user_id=%s", (uid1,))[0]["c"] == 0 and dbq("select points_balance from slx_app_user where id=%s", (uid1,))[0]["points_balance"] == 2000, brief(r, 100))
    r = call("POST", "/app/orders", {"source": "DIRECT", "items": [{"goodsId": G1, "quantity": 1}], "couponInstanceId": c1, "payChannel": "WECHAT"}, token=tk1, headers={"Idempotency-Key": "s12-k1"})
    d = r.get("data") or {}
    o1 = d.get("orderId")
    check("ORDER-002 创建现金订单：PENDING_PAYMENT、payable=179.00、couponDiscount=20.00、goodsTotal=199.00、15 分钟倒计时", r.get("code") == 200 and d.get("status") == "PENDING_PAYMENT" and d.get("payable", {}).get("amount") == "179.00" and d.get("couponDiscount", {}).get("amount") == "20.00" and d.get("goodsTotal", {}).get("amount") == "199.00" and d.get("payDeadlineAt") and d.get("canPay") is True and d.get("canCancel") is True and d.get("canConfirm") is False and d.get("canEvaluate") is False and d.get("reviewed") is False and str(d.get("orderNo", "")).startswith("SLX"), brief(d, 360))
    orow = dbq("select * from slx_order where id=%s", (o1,))[0]
    cirow = dbq("select * from slx_coupon_instance where id=%s", (c1,))[0]
    check("ORDER-002 DB：订单 pending_payment、优惠券已核销绑定订单、无支付流水", orow["status"] == "pending_payment" and orow["payable_amount"] == 179.00 and orow["pay_channel"] == "WECHAT" and cirow["status"] == "used" and int(cirow["used_order_id"]) == int(o1) and dbq("select count(*) c from slx_payment_record where order_id=%s", (o1,))[0]["c"] == 0, brief(orow, 200))
    r = call("POST", "/app/orders", {"source": "DIRECT", "items": [{"goodsId": G1, "quantity": 1}], "couponInstanceId": c1, "payChannel": "WECHAT"}, token=tk1, headers={"Idempotency-Key": "s12-k1"})
    check("ORDER-002 同幂等键重试返回同订单且 DB 仍 1 条", r.get("code") == 200 and (r.get("data") or {}).get("orderId") == o1 and dbq("select count(*) c from slx_order where user_id=%s", (uid1,))[0]["c"] == 1, brief(r, 120))
    r = call("GET", f"/app/orders/{o1}", token=tk2)
    check("ORDER-005 查看他人订单返回 404", r.get("code") == 404, brief(r, 80))
    r = call("GET", "/app/orders", token=tk1)
    d = r.get("data") or {}
    check("ORDER-004 我的订单列表：total=1、PENDING_PAYMENT、itemCount=1、goodsPreview=1", r.get("code") == 200 and d.get("total") == 1 and len(d.get("items", [])) == 1 and d["items"][0]["status"] == "PENDING_PAYMENT" and d["items"][0]["itemCount"] == 1 and len(d["items"][0].get("goodsPreview", [])) == 1 and d["items"][0]["payable"]["amount"] == "179.00", brief(d, 320))
    r = call("GET", "/app/orders?status=" + urllib.parse.quote("待付款"), token=tk1)
    check("ORDER-004 状态 Tab「待付款」过滤命中 1 条", r.get("code") == 200 and (r.get("data") or {}).get("total") == 1, brief(r, 100))
    r = call("GET", "/app/orders?status=" + urllib.parse.quote("待发货"), token=tk1)
    check("ORDER-004 状态 Tab「待发货」为空", r.get("code") == 200 and (r.get("data") or {}).get("total") == 0, brief(r, 100))
    r = call("GET", "/app/orders?status=BAD", token=tk1)
    check("ORDER-004 非法 status 返回 400", r.get("code") == 400, brief(r, 80))
    r = call("POST", f"/app/orders/{o1}/pay", token=tk1)
    check("ORDER-003 缺 Idempotency-Key 返回 400", r.get("code") == 400, brief(r, 80))
    r = call("POST", f"/app/orders/{o1}/pay", token=tk2, headers={"Idempotency-Key": "s12-p0"})
    check("ORDER-003 支付他人订单返回 404", r.get("code") == 404, brief(r, 80))
    r = call("POST", f"/app/orders/{o1}/pay", token=tk1, headers={"Idempotency-Key": "s12-p1"})
    d = r.get("data") or {}
    od = d.get("order") or {}
    check("ORDER-003 支付成功（虚拟商品）：success=true、status=PENDING_RECEIPT、paymentParams mock/channel/tradeNo", r.get("code") == 200 and d.get("success") is True and od.get("status") == "PENDING_RECEIPT" and od.get("canConfirm") is True and (d.get("paymentParams") or {}).get("channel") == "WECHAT" and (d.get("paymentParams") or {}).get("mock") is True and (d.get("paymentParams") or {}).get("tradeNo"), brief(d, 320))
    pr = dbq("select * from slx_payment_record where order_id=%s", (o1,))
    orow = dbq("select * from slx_order where id=%s", (o1,))[0]
    check("ORDER-003 DB：paid_amount=179.00、paid_at 非空、payment_record 1 条 success、销量 12→13", orow["status"] == "pending_receipt" and orow["paid_amount"] == 179.00 and orow["paid_at"] is not None and len(pr) == 1 and pr[0]["status"] == "success" and pr[0]["amount"] == 179.00 and dbq("select sold_count from slx_goods where id=%s", (G1,))[0]["sold_count"] == 13, brief(pr, 180))
    r = call("POST", f"/app/orders/{o1}/pay", token=tk1, headers={"Idempotency-Key": "s12-p2"})
    check("ORDER-003 已支付订单再次支付（新幂等键）返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", f"/app/orders/{o1}/pay", token=tk1, headers={"Idempotency-Key": "s12-p1"})
    check("ORDER-003 同幂等键重试支付幂等返回 success=true", r.get("code") == 200 and (r.get("data") or {}).get("success") is True and (r.get("data") or {}).get("order", {}).get("orderId") == o1, brief(r, 120))
    r = call("POST", f"/app/orders/{o1}/cancel", token=tk1)
    check("ORDER-006 已支付订单不可取消（400）", r.get("code") == 400, brief(r, 100))

    # CART checkout -> cancel rollback
    call("POST", "/app/cart/items", {"goodsId": G3, "quantity": 1}, token=tk1)
    r = call("POST", "/app/orders/preview", {"source": "CART", "couponInstanceId": c3, "payChannel": "ALIPAY"}, token=tk1)
    d = r.get("data") or {}
    check("ORDER-001 CART 预览（选中 4002/4003 + 立减10）：goodsTotal=98.90、discount=10.00、payable=88.90、pointsTotal=1100", r.get("code") == 200 and d.get("goodsTotal", {}).get("amount") == "98.90" and d.get("couponDiscount", {}).get("amount") == "10.00" and d.get("payable", {}).get("amount") == "88.90" and d.get("pointsTotal") == 1100, brief(d, 280))
    r = call("POST", "/app/orders", {"source": "CART", "couponInstanceId": c3, "payChannel": "ALIPAY"}, token=tk1, headers={"Idempotency-Key": "s12-k3"})
    d = r.get("data") or {}
    o2 = d.get("orderId")
    check("ORDER-002 CART 下单成功：payable=88.90、items=2、购物车清空、库存 50→49 与 3→2", r.get("code") == 200 and d.get("status") == "PENDING_PAYMENT" and d.get("payable", {}).get("amount") == "88.90" and len(d.get("items", [])) == 2 and dbq("select count(*) c from slx_cart_item where user_id=%s", (uid1,))[0]["c"] == 0 and dbq("select stock from slx_goods where id=%s", (G2,))[0]["stock"] == 49 and dbq("select stock from slx_goods where id=%s", (G3,))[0]["stock"] == 2, brief(d, 320))
    r = call("POST", f"/app/orders/{o2}/cancel", token=tk1)
    orow = dbq("select * from slx_order where id=%s", (o2,))[0]
    cirow = dbq("select * from slx_coupon_instance where id=%s", (c3,))[0]
    check("ORDER-006 取消待付款订单成功：status=cancelled、库存回滚 50/3、优惠券退回 unused", r.get("code") == 200 and (r.get("data") or {}).get("success") is True and orow["status"] == "cancelled" and dbq("select stock from slx_goods where id=%s", (G2,))[0]["stock"] == 50 and dbq("select stock from slx_goods where id=%s", (G3,))[0]["stock"] == 3 and cirow["status"] == "unused" and cirow["used_order_id"] is None, brief(r, 140))
    r = call("POST", f"/app/orders/{o2}/cancel", token=tk1)
    check("ORDER-006 重复取消返回 400", r.get("code") == 400, brief(r, 80))
    r = call("POST", f"/app/orders/{o2}/pay", token=tk1, headers={"Idempotency-Key": "s12-p3"})
    check("ORDER-003 已取消订单不可支付（400）", r.get("code") == 400, brief(r, 80))
    r = call("GET", "/app/orders?status=" + urllib.parse.quote("已取消"), token=tk1)
    check("ORDER-004 状态 Tab「已取消」命中 1 条", r.get("code") == 200 and (r.get("data") or {}).get("total") == 1, brief(r, 100))

    # physical goods pay -> pending_shipment
    r = call("POST", "/app/orders", {"source": "DIRECT", "items": [{"goodsId": G2, "quantity": 1}], "payChannel": "WECHAT"}, token=tk1, headers={"Idempotency-Key": "s12-k4"})
    o3 = (r.get("data") or {}).get("orderId")
    check("ORDER-002 实物商品下单成功（4002×1，payable=59.90）", r.get("code") == 200 and (r.get("data") or {}).get("payable", {}).get("amount") == "59.90" and (r.get("data") or {}).get("status") == "PENDING_PAYMENT", brief(r, 160))
    r = call("POST", f"/app/orders/{o3}/pay", token=tk1, headers={"Idempotency-Key": "s12-p4"})
    od = (r.get("data") or {}).get("order") or {}
    check("ORDER-003 实物订单支付后进入 PENDING_SHIPMENT（不可直接确认收货）", r.get("code") == 200 and od.get("status") == "PENDING_SHIPMENT" and od.get("canConfirm") is False, brief(od, 160))
    r = call("POST", f"/app/orders/{o3}/confirm", token=tk1)
    check("ORDER-007 待发货订单确认收货返回 400", r.get("code") == 400, brief(r, 80))

    # confirm + evaluate on o1 (pending_receipt)
    r = call("POST", f"/app/orders/{o1}/confirm", token=tk2)
    check("ORDER-007 确认他人订单返回 404", r.get("code") == 404, brief(r, 80))
    r = call("POST", f"/app/orders/{o1}/confirm", token=tk1)
    orow = dbq("select * from slx_order where id=%s", (o1,))[0]
    check("ORDER-007 确认收货成功：status=pending_review、received_at 非空", r.get("code") == 200 and (r.get("data") or {}).get("success") is True and orow["status"] == "pending_review" and orow["received_at"] is not None, brief(r, 120))
    r = call("GET", f"/app/orders/{o1}", token=tk1)
    d = r.get("data") or {}
    check("ORDER-005 详情：PENDING_REVIEW、canEvaluate=true、canConfirm=false", r.get("code") == 200 and d.get("status") == "PENDING_REVIEW" and d.get("canEvaluate") is True and d.get("canConfirm") is False and d.get("reviewed") is False, brief(d, 180))
    r = call("POST", f"/app/orders/{o1}/evaluate", {"rating": 0}, token=tk1)
    check("ORDER-008 评分 0 返回 400", r.get("code") == 400, brief(r, 80))
    r = call("POST", f"/app/orders/{o1}/evaluate", {"rating": 6}, token=tk1)
    check("ORDER-008 评分 6 返回 400", r.get("code") == 400, brief(r, 80))
    r = call("POST", f"/app/orders/{o1}/evaluate", {"rating": 5, "content": "非常满意", "anonymous": True}, token=tk1)
    rev = dbq("select * from slx_order_review where order_id=%s", (o1,))
    orow = dbq("select * from slx_order where id=%s", (o1,))[0]
    check("ORDER-008 评价成功：completed、reviewed_at 非空、写 slx_order_review（rating=5/匿名=1）", r.get("code") == 200 and (r.get("data") or {}).get("success") is True and orow["status"] == "completed" and orow["reviewed_at"] is not None and len(rev) == 1 and rev[0]["rating"] == 5 and rev[0]["content"] == "非常满意" and rev[0]["anonymous"] == 1, brief(r, 120))
    r = call("POST", f"/app/orders/{o1}/evaluate", {"rating": 4}, token=tk1)
    check("ORDER-008 重复评价返回 400", r.get("code") == 400, brief(r, 80))
    r = call("GET", f"/app/orders/{o1}", token=tk1)
    d = r.get("data") or {}
    check("ORDER-005 评价后详情：COMPLETED、reviewed=true、canEvaluate=false", r.get("code") == 200 and d.get("status") == "COMPLETED" and d.get("reviewed") is True and d.get("canEvaluate") is False, brief(d, 160))

    # POINTS order
    print("\n---- 6. 积分兑换下单 ----")
    r = call("POST", "/app/orders", {"source": "DIRECT", "items": [{"goodsId": G1, "quantity": 2}], "payChannel": "POINTS"}, token=tk1, headers={"Idempotency-Key": "s12-k6"})
    d = r.get("data") or {}
    op = d.get("orderId")
    orow = dbq("select * from slx_order where id=%s", (op,))[0]
    led = dbq("select * from slx_points_ledger where biz_id=%s and user_id=%s", (op, uid1))
    pay = dbq("select * from slx_payment_record where order_id=%s", (op,))
    check("ORDER-002 积分兑换成功：PENDING_RECEIPT、payable=0.00、points_amount=1000、pay_channel=POINTS", r.get("code") == 200 and d.get("status") == "PENDING_RECEIPT" and d.get("payable", {}).get("amount") == "0.00" and orow["points_amount"] == 1000 and orow["pay_channel"] == "POINTS" and orow["paid_at"] is not None, brief(d, 260))
    check("积分兑换原子扣减：余额 2000→1000、台账 -1000 balance_after=1000、payment_record POINTS/1000、销量 13→15", dbq("select points_balance from slx_app_user where id=%s", (uid1,))[0]["points_balance"] == 1000 and len(led) == 1 and led[0]["change_amount"] == -1000 and led[0]["balance_after"] == 1000 and len(pay) == 1 and pay[0]["channel"] == "POINTS" and pay[0]["points"] == 1000 and pay[0]["amount"] == 0.00 and dbq("select sold_count from slx_goods where id=%s", (G1,))[0]["sold_count"] == 15, brief(led, 200))
    r = call("POST", "/app/orders", {"source": "DIRECT", "items": [{"goodsId": G1, "quantity": 1}], "couponInstanceId": c1, "payChannel": "POINTS"}, token=tk1, headers={"Idempotency-Key": "s12-k7"})
    check("ORDER-002 积分兑换使用优惠券返回 400", r.get("code") == 400, brief(r, 100))
    r = call("POST", f"/app/orders/{op}/pay", token=tk1, headers={"Idempotency-Key": "s12-p6"})
    check("ORDER-003 积分订单无需再次支付（400）", r.get("code") == 400, brief(r, 80))

    # pagination + status filters
    r = call("GET", "/app/orders?limit=2", token=tk1)
    d = r.get("data") or {}
    check("ORDER-004 订单列表分页 limit=2：total=4、首页 2 条、hasMore=true、nextCursor=2", r.get("code") == 200 and d.get("total") == 4 and len(d.get("items", [])) == 2 and d.get("hasMore") is True and d.get("nextCursor") == "2", brief(d, 240))
    r = call("GET", "/app/orders?cursor=2&limit=2", token=tk1)
    d = r.get("data") or {}
    check("ORDER-004 订单列表第二页 2 条、hasMore=false、nextCursor=null", r.get("code") == 200 and len(d.get("items", [])) == 2 and d.get("hasMore") is False and d.get("nextCursor") is None, brief(d, 200))
    r = call("GET", "/app/orders?status=" + urllib.parse.quote("待收货"), token=tk1)
    check("ORDER-004 状态 Tab「待收货」命中 1 条（积分兑换虚拟订单）", r.get("code") == 200 and (r.get("data") or {}).get("total") == 1, brief(r, 120))
    r = call("GET", "/app/orders?status=" + urllib.parse.quote("待发货"), token=tk1)
    check("ORDER-004 状态 Tab「待发货」命中 1 条（实物已支付订单）", r.get("code") == 200 and (r.get("data") or {}).get("total") == 1, brief(r, 120))
    r = call("GET", "/app/orders?status=completed", token=tk1)
    check("ORDER-004 状态过滤 completed 命中 1 条", r.get("code") == 200 and (r.get("data") or {}).get("total") == 1, brief(r, 100))
    r = call("GET", "/app/mall/home", token=tk1)
    d = r.get("data") or {}
    check("MALL-001 首页角标：pendingReceiptCount=1（积分虚拟订单待收货）、couponCount=2（满200减50 + 取消退回的立减券）", r.get("code") == 200 and d.get("pendingReceiptCount") == 1 and d.get("couponCount") == 2, brief(d, 200))

    print("\n---- 7. 清理测试数据并复核基线 ----")
    cleanup(goods_snap, tpl_snap)
    after = base_counts()
    check("清理后 DB 基线恢复（订单/明细/日志/支付/购物车/足迹/评价/优惠券/积分台账/user 计数一致）且商品库存销量、券已领数恢复", after == before and snap_goods() == goods_snap and {r["id"]: r["issued_qty"] for r in dbq("select id, issued_qty from slx_coupon_template")} == tpl_snap, f"before={before} after={after}")
    print(f"\n== 结果：{STEP[0] - len(FAILS)}/{STEP[0]} 通过，失败 {len(FAILS)} 项 ==")
    if FAILS:
        print("失败项：", FAILS)
        sys.exit(1)


if __name__ == "__main__":
    main()
