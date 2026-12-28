---
project_id: shanliuxue
doc_id: EVD-015
doc_type: EVD
spec_version: 1.0.0
status: 已记录
owner: 验证执行
updated_at: 2026-12-28
changelog:
  - 1.0.0 | 2026-12-28 | 首次登记第十二切片 S12：App 商城/购物车/订单/优惠券 17 个 op（MALL-001..003、CART-001..004、ORDER-001..008、COUPON-001..002）接口层全链路验证证据
evd_id: EVD-015
tc_id: TC-174..TC-182（MALL/CART/ORDER/COUPON 接口层补充验证；非三端 UI 验收，MATRIX 对应行仍为「未执行」）
sc_id: SC-160..SC-170
req_id: REQ-APP-071..080
commit: 42b2b97fe8b04fa5527dafd9e9c3852ecfa51ecf + 2026-12-28 工作区未提交改动
environment: local macOS arm64; OpenJDK 21.0.11; MySQL 8 shanliuxue_admin (租户 000000); Redis 127.0.0.1:6379 db2; API base http://127.0.0.1:8086
executed_at: 2026-12-29T00:20:00+08:00
executor: lead (AI)
steps: |
  1. 代码：新建 AppMallService / AppMallController（MALL-001..003、CART-001..004、COUPON-001..002）与 AppOrderService / AppOrderController（ORDER-001..008）
  2. DDL/种子：新增 slx_cart_item、slx_goods_footprint、slx_order_review（已写入 full SQL 并建表）；种子新增 4 个商品（3 在售 1 下架）与 4 个优惠券模板（3 生效 1 停用）
  3. 构建与启动：mvn -q -f shanliuxue-admin/backend/pom.xml -DskipTests -pl ruoyi-admin -am package；java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8086（/app/bootstrap 200）
  4. 运行：PYTHONPATH=/tmp/pylib python3 docs/99-assets/evidence/EVD-015-app-mall-order-verify.py http://127.0.0.1:8086
  5. 复核数据库：slx_order / slx_order_item / slx_order_status_log / slx_payment_record / slx_cart_item / slx_goods_footprint / slx_order_review / slx_coupon_instance / slx_coupon_template / slx_points_ledger / slx_goods / slx_app_user
expected: |
  T1 MALL-001..003：未登录 401；首页仅返回在售商品（按 sort 排序），返回 tags/pointsPrice/cashPrice(Money)/exchangedCount/inStock、待收货数、可用券数、banners；商品详情含 detail/isVirtual/returnable/stock/gallery，下架或非法 ID 404；浏览详情写足迹（去重、重复浏览置顶），足迹按时间倒序游标分页，仅本人。
  T2 COUPON-001..002：未登录 401；我的优惠券按 UNUSED/USED/EXPIRED 过滤与游标分页（status 非法 400）；领取模板须 active、在可领时段、未领完、未超每人限领；RELATIVE 按 valid_days 计算、FIXED 按模板固定有效期；已停用 400、不存在 404；同模板可被不同用户独立领取。
  T3 CART-001..004：未登录 401；购物车返回 items（itemId/goodsId/name/quantity/pointsPrice/cashPrice/selected/stock）、selectedTotal(Money)/selectedPoints；加购校验数量 1-99 与库存，重复加购合并数量；修改数量/选中（数量 0、selected 非布尔 400；他人条目 404）；删除条目返回最新购物车，重复删除 404。
  T4 ORDER-001 预览：未登录 401；source 仅 DIRECT/CART、payChannel 仅 WECHAT/ALIPAY/POINTS；商品须在售且库存足够；金额服务端计算 实付=商品总价+运费−券抵扣；券须本人未使用、未过期、达门槛，抵扣不超过商品总价；积分预览返回 payable=0、pointsTotal、payablePoints、availablePoints；积分兑换不允许使用优惠券（400）。
  T5 ORDER-002 创建：未登录 401、缺 Idempotency-Key 400；积分不足 42213 且不生成订单、不扣积分；现金订单 PENDING_PAYMENT 且 payDeadlineAt≈+15min；券核销绑定订单、库存扣减、清空 CART 条目；同幂等键重试返回同订单；积分订单立即扣积分、写积分台账（change_type=exchange，余额不足即回滚）、写 POINTS 支付流水、销量增加、状态 PENDING_RECEIPT（虚拟）/PENDING_SHIPMENT（实物）。
  T6 ORDER-003 支付：缺幂等键 400、他人订单 404；仅 pending_payment 可支付，超时/已支付/已取消/积分订单返回 400；支付后写 payment_record(success)、paid_amount/paid_at、销量+1、状态 PENDING_RECEIPT（全部虚拟）或 PENDING_SHIPMENT（含实物）；同幂等键重试幂等返回 success。
  T7 ORDER-004 列表/ORDER-005 详情：仅本人订单；状态 Tab 支持 待付款/待发货/待收货/待评价/已完成/已取消/全部 与英文枚举（非法 400）；total/items/nextCursor/hasMore 分页；详情返回 items、goodsTotal/shippingFee/couponDiscount/payable、payChannel/couponInstanceId、canCancel/canPay/canConfirm/canEvaluate/reviewed。
  T8 ORDER-006 取消/ORDER-007 确认/ORDER-008 评价：仅 pending_payment 可取消，取消回滚库存并把券退回 unused；仅 pending_receipt 可确认收货→pending_review 写 received_at；仅 pending_review 且未评价可评价（rating 1-5、content≤500、anonymous），写 slx_order_review，订单→completed，reviewed_at/completed_at 写入，不可重复评价。
  T9 清理：删除测试用户及其订单/明细/日志/支付/购物车/足迹/优惠券/积分台账；恢复商品库存销量与模板已领数；DB 计数回到基线。
actual: |
  102 条断言全部 PASS（exit=0），明细见日志 [01]–[102]。
  关键结果：
  - MALL：首页 3 个在售商品（4001/4002/4003，4004 下架不出现）；详情字段完整、4004 与 abc 均 404；浏览 3 个商品并重复浏览 4002 后足迹倒序 [4002,4003,4001]，limit=2 首页 nextCursor=2 第二页 [4001]，用户2 空、非法 cursor 400。
  - COUPON：领取满100减20/满200减50/立减10元券成功，模板 issued_qty 1→3（两用户各领 5001），超限领/停用/不存在/非法 status 分别 400/400/404/400；limit=1 分页 nextCursor=1。
  - CART：加购 4002×2 → 119.80/1600 分；重复加购合并 3 件 → 179.70；加 4003×2 → 257.70/3000 分；超库存 400；改数量 1 → 137.90/1400 分；取消选中 → 59.90/800 分；他人修改/删除 404；重复删除 404。
  - ORDER 预览：4001×1 → 199.00/500 分；用满减券 → 20.00/179.00；未达门槛/超库存/他人券 400；POINTS 4001×2 → payable 0.00、pointsTotal 1000、payablePoints 1000。
  - ORDER 创建/支付/取消：缺键 400；积分不足 42213 不落库不扣分；现金单 179.00 PENDING_PAYMENT、券绑定订单、幂等重试同单；支付后虚拟单 PENDING_RECEIPT、payment_record 1 条 179.00、销量 12→13、幂等重试成功、二次支付 400；CART 单 88.90 清购物车、库存 50→49 & 3→2，取消后恢复 50/3 且券退回 unused；实物单支付后 PENDING_SHIPMENT 不可确认；虚拟单确认收货→PENDING_REVIEW→评价 rating=5 匿名写表→COMPLETED，重复评价 400；已支付/已取消不可取消、已取消不可支付。
  - 积分兑换：4001×2 POINTS → PENDING_RECEIPT、payable 0.00、points_amount 1000、余额 2000→1000、台账 -1000 balance_after=1000、POINTS 流水 amount 0/points 1000、销量 13→15；POINTS+券 400；积分单再支付 400。
  - 列表分页：total=4，limit=2 首页 2 条 nextCursor=2，第二页 2 条 hasMore=false；待收货 1、待发货 1、completed 1、已取消 1；首页角标 pendingReceiptCount=1、couponCount=2（满200减50 + 退回立减10）。
  - 清理后基线：user 18 及全部订单/购物车/足迹/优惠券/积分台账计数回到 0，商品库存销量与模板已领数恢复。
  - 自验中修复：POINTS+优惠券原仅跳过用券未拒绝（导致多生成 1 单并级联失败），已改为 quote 阶段直接 400「积分兑换不支持使用优惠券」；测试期望 137.80→137.90（实际计算正确）与 couponCount=2 修正后 102/102。
result: |
  接口层自验 PASS（102/102 断言）。范围仅接口/DB 层，不代表三端原生 UI 验收；MATRIX.csv 对应行未改，仍为「未执行」，不宣称自主验收通过。
artifacts:
  - docs/99-assets/evidence/EVD-015-App商城购物车订单优惠券闭环.md
  - docs/99-assets/evidence/EVD-015-TC-app-mall-order-verification.log
  - docs/99-assets/evidence/EVD-015-app-mall-order-verify.py
---

# EVD-015 · App 商城/购物车/订单/优惠券（S12，17 个 op）接口层自验

## 1. 范围

| op | 接口 | 说明 |
|---|---|---|
| MALL-001 | `GET /app/mall/home` | 商城首页（在售商品/累计兑换、待收货数、可用券数、banners） |
| MALL-002 | `GET /app/mall/goods/{goodsId}` | 商品详情（虚拟/退换/库存/详情/图集），记录足迹 |
| MALL-003 | `GET /app/mall/footprints` | 我的足迹（时间倒序、去重、游标分页） |
| CART-001 | `GET /app/cart` | 购物车（选中合计现金/积分） |
| CART-002 | `POST /app/cart/items` | 加购/重复加购合并数量，校验库存 |
| CART-003 | `PATCH /app/cart/items/{itemId}` | 数量/选中修改 |
| CART-004 | `DELETE /app/cart/items/{itemId}` | 移除条目 |
| ORDER-001 | `POST /app/orders/preview` | 确认订单预览（服务端算价、券/积分试算） |
| ORDER-002 | `POST /app/orders` | 创建订单（Idempotency-Key 24h；现金/积分；积分不足 42213） |
| ORDER-003 | `POST /app/orders/{orderId}/pay` | 支付（WECHAT/ALIPAY 模拟成功；幂等） |
| ORDER-004 | `GET /app/orders` | 我的订单（状态 Tab + 游标分页） |
| ORDER-005 | `GET /app/orders/{orderId}` | 订单详情（状态机/倒计时/操作位） |
| ORDER-006 | `POST /app/orders/{orderId}/cancel` | 取消待付款（回滚库存/券） |
| ORDER-007 | `POST /app/orders/{orderId}/confirm` | 确认收货（待收货→待评价） |
| ORDER-008 | `POST /app/orders/{orderId}/evaluate` | 评价（待评价→已完成，写 slx_order_review） |
| COUPON-001 | `GET /app/coupons` | 我的优惠券（UNUSED/USED/EXPIRED） |
| COUPON-002 | `POST /app/coupons/{couponId}/claim` | 领取优惠券（模板 ID；限领/库存/有效期） |

## 2. 口径与实现决策

- 金额服务端计算：`实付 = 商品总价 + 运费(暂 0) − 优惠券抵扣（不超过商品总价）`，Money 统一 `CNY` + 两位小数字符串。
- 支付：`WECHAT/ALIPAY` 为**模拟支付成功**（写 payment_record、返回 `paymentParams{mock:true,channel,tradeNo}`；真实支付渠道待后续接入）；`POINTS` 创建时原子扣积分（不足 42213 且不落单）、写积分台账 `change_type=exchange`、立即置已支付并按虚拟/实物进入 `PENDING_RECEIPT`/`PENDING_SHIPMENT`。
- 状态机：`PENDING_PAYMENT → PENDING_SHIPMENT(含实物) / PENDING_RECEIPT(全虚拟) → PENDING_REVIEW → COMPLETED`；`PENDING_PAYMENT → cancelled`（回滚库存与优惠券）。待付款 `pay_expire_at=now+15min`。
- 新增物理表（原 DATA-002 未给字段级 DDL）：`slx_cart_item`、`slx_goods_footprint`、`slx_order_review`；已写入 `script/sql/full/ry_vue_5.X.sql` 并建表，待后续 CR 回写 DATA-002/DDL-002。
- 种子：商品 9000000000000004001..004（3 在售 1 下架，价格 199/59.9/39，积分 500/800/300）、优惠券模板 9000000000000005001..004（满100减20、满200减50 固定期、立减10、停用测试），写入 `shlx_app_seed.sql` 并入库。

## 3. 自验过程与修复

- 首轮 93/102：1 处产品缺陷（POINTS+优惠券未拒绝，导致额外生成 1 单并级联列表/角标断言失败）+ 测试脚本 2 处期望值笔误（137.80 应为 137.90；检查前置重复加购导致 CART 数量不符）。修复产品缺陷（quote 阶段直接 400）并修正脚本后 **102/102 PASS**。
- 清理后基线一致：user 18，order/item/log/pay/cart/fp/review/ci/ledger 均 0；商品库存销量与模板 issued_qty 恢复。

## 4. 未覆盖 / 待办

- 三端原生 UI 未建，MATRIX 对应行保持「未执行」。
- 管理端商城域（商品/订单发货/售后/优惠券模板/积分规则等，API-001 商城/交易/售后域）未实现；运费规则、真实微信/支付宝回调和退款、订单超时自动关单任务未做。
- 待继续：S13 AI 小闪（6 op）、S14 翻译（6 op）；管理端 236 op。