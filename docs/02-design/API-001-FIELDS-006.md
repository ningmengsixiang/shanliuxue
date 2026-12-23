---
project_id: shanliuxue
doc_id: API-001-FIELDS-006
doc_type: API-FIELDS
spec_version: 1.2.0
status: 已批准
owner: 架构
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-18 | 新建：42 个 operation 字段级契约增补（商品 8、订单/售后/对账 10、优惠券 8、积分 6、汇款/收款账户 10）；未改冻结 API-001 基线
  - 1.2.0 | 2026-12-23 | 随 API-001 1.2.0（CR 授权）：售后 `records` 按 RF-16 裁决采纳为 API 扩展（物理 `after_sale_record` 子表随 DATA-001 1.2.0 落库，落库前可由 `sys_oper_log` 按 biz_type 聚合）；操作日志来源表名统一为 `sys_oper_log`。
---

# API-001 字段级契约增补 006：交易、增长与财务

> 配合 [API-001.yaml](API-001.yaml) 1.0.0 使用的字段级补充草案。冻结基线原文不改；待 CR-002 批准后并入 API-001 下一版。格式沿用 [API-001-FIELDS-001.md](API-001-FIELDS-001.md)。
>
> 范围：42 个 operation（覆盖清单见 §4）。商品 8、订单/售后/对账 10、优惠券 8、积分 6、汇款与收款账户 10。

依据文档：[PRD-002-admin.md](../../docs/01-requirements/PRD-002-admin.md)、[TDD V1.1](../../闪留学运营管理端技术方案与开发规格_TDD_V1.1.md) 的 §4 数据字典与 §5.2 接口表、[DATA-001.md](DATA-001.md)。后文 `TDD §4.8` 等未写文件名的引用均指该 V1.1 文件。

## 1. 通用约定（本批）

- 响应包络沿用 API-001：单对象用 `R<T>`（`code`、`msg`、`data`），成功 `code` 暂按 API-001 的 200（CLAR-009 已确认）；列表用 API-001 `PageSuccess` 的 `TableDataInfo { code, msg, rows, total }`。列表段落的「响应 data」字段表描述 `rows[]` 元素与 `rows/total` 分页外层。
- JSON 字段 lowerCamelCase；ID 一律 string；`string(date-time)` 为带时区 ISO 8601；`string(date)` 为 `YYYY-MM-DD`；日期边界按 Asia/Shanghai。
- `Money` = string：人民币元金额，固定 2 位小数的十进制字符串（例 `"98.00"`，避免浮点误差），对应 TDD §4.1 的 DECIMAL(10,2) / DECIMAL(12,2)。积分是 integer；比率用 0–1 的 number（说明中写明口径）。
- 「必填」列：`是` = 必有该键/必传；`否` = 可选；`条件` = 由同行说明给条件。类型写 `string｜null`（全角竖线）表示可为 null。
- 全部列表共用 API-001 已有 `PageQuery`：`page`（integer，≥1，默认 1，否）、`pageSize`（integer，1–100，默认 20，否）、`sortBy`（string，否）、`sortOrder`（string，`asc`/`desc`，否）。各列表只追加本接口的筛选参数与 `sortBy` 建议取值；筛选项之间为 AND。
- 状态变更写接口（本批全部 POST/PUT/DELETE）均按 TDD §5.1 必带 `X-Idempotency-Key`；`X-Request-Id` 可选；查看完整银行卡账号还要 `X-Sensitive-Token`（TDD §5.1，由 `/shlx/auth/otp/verify` 取得，复用 FIELDS-001 §2.3 的 OtpScene 约定）。
- 路径参数 `{id}` 为 string 的资源 ID（API-001 参数类型为 int64 时对外统一以 string 表示）；非 `id` 的路径参数在对应 operation 中说明。
- 错误响应统一走 API-001 `ErrorResponse` 与 TDD §5.4 错误码（40002 业务校验失败、40103 需要二次验证、40401 对象不存在、40901 状态冲突、40902 并发修改、40903 重复提交、42201 业务规则不满足等），下文不逐条重复。
- **「设计建议」= 本文补充、尚未被 TDD/PRD 冻结**；凡必填、枚举、长度有文档依据者已引 TDD/PRD 依据。TDD §4.13 未列枚举的字段（如 `delivery_type`、`valid_type`、`acquire_channel`、`points_rule.rule_type`、`points_adjustment.status`、`remittance_account.status`）在本文只给候选编码并标注设计建议，不作为冻结事实。

## 2. 共享对象

### 2.1 UserBrief（响应嵌入）

订单、积分、汇款列表/详情的用户摘要；不返回手机号明文。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId` | string | 是 | 用户 ID（app_user.id） |
| `nickname` | string | 是 | 昵称（app_user.nickname，VARCHAR(50)） |
| `phoneMasked` | string｜null | 否 | 手机号掩码（app_user.phone_mask）；不返回明文 |

### 2.2 商品对象与写入请求

**GoodsListItem**（`API-GOODS-LIST` 的 `rows[]` 元素；来源 TDD §4.8 `goods`、§4.13 `goods.status`；PRD REQ-ADM-043～045）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 商品 ID |
| `name` | string | 是 | 商品名称，≤200（TDD `goods.name VARCHAR(200)`；REQ-ADM-043） |
| `tagCodes` | string[] | 是 | 标签码数组，无标签为 `[]`（TDD `tag_codes JSON`；REQ-ADM-043） |
| `coverFileId` | string｜null | 否 | 封面文件 ID（TDD `cover_file_id`） |
| `pointsPrice` | integer｜null | 否 | 积分价；与 `cashPrice` 至少一项 >0（REQ-ADM-043、SC-070） |
| `cashPrice` | Money｜null | 否 | 现金价，≥0（TDD DECIMAL(10,2)） |
| `virtualGoods` | boolean | 是 | 固定 true（REQ-ADM-043「虚拟商品固定为是」） |
| `deliveryType` | string｜null | 否 | 交付方式；候选编码见下方表（设计建议） |
| `stock` | integer｜null | 否 | 库存；null = 不限（REQ-ADM-043「留空表示不限」） |
| `soldCount` | integer | 是 | 销量，只读（`sold_count`） |
| `limitPerUser` | integer｜null | 否 | 每人限购（`limit_per_user`） |
| `status` | string | 是 | `draft`/`scheduled`/`on_shelf`/`off_shelf`（TDD §4.13 `goods.status`） |
| `publishAt` | string(date-time)｜null | 否 | 定时/实际上架时间（`publish_at`） |
| `sortWeight` | integer | 是 | 排序权重（`sort_weight`） |
| `createdAt` | string(date-time) | 是 | 创建时间（`created_at`） |
| `updatedAt` | string(date-time) | 是 | 更新时间（`updated_at`） |

**GoodsDetail**（在 `GoodsListItem` 全部字段基础上追加；`API-GOODS-CREATE`/GET/UPDATE 的响应 data）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `detailRich` | string｜null | 否 | 富文本商品详情（TDD `detail_rich MEDIUMTEXT`） |
| `deliveryPayload` | object｜null | 否 | 虚拟交付载荷；结构见下表（设计建议） |
| `createdBy` | string｜null | 否 | 创建人 ID（`created_by`） |
| `updatedBy` | string｜null | 否 | 最后更新人 ID（`updated_by`） |

**GoodsWriteRequest**（`API-GOODS-CREATE` 与 `API-GOODS-UPDATE` 共用请求体；TDD §4.8 `goods`、PRD REQ-ADM-043～045）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `name` | string | 是 | 1–200（TDD `goods.name VARCHAR(200)`） |
| `tagCodes` | string[] | 否 | 标签码数组 |
| `coverFileId` | string｜null | 否 | 封面文件 ID；上架前必须齐全（REQ-ADM-044） |
| `detailRich` | string｜null | 否 | 商品详情富文本 |
| `pointsPrice` | integer｜null | 否 | 积分价，≥0；与 `cashPrice` 至少一项 >0（REQ-ADM-043、SC-070） |
| `cashPrice` | Money｜null | 否 | 现金价，≥0，TDD DECIMAL(10,2) |
| `virtualGoods` | boolean | 否 | 必须为 true（可省略，服务端固定 true；传 false → 40002；REQ-ADM-043） |
| `deliveryType` | string｜null | 否 | 交付方式候选编码（设计建议）；上架前必填（REQ-ADM-044） |
| `deliveryPayload` | object｜null | 否 | 交付配置；上架前按类型必填（REQ-ADM-045） |
| `stock` | integer｜null | 否 | ≥0；null = 不限（REQ-ADM-043） |
| `limitPerUser` | integer｜null | 否 | 每人限购，≥1；null = 不限（设计建议） |
| `sortWeight` | integer | 否 | 排序权重；缺省 0（设计建议） |

**GoodsDeliveryType 与 deliveryPayload（设计建议）**：TDD §4.13 未给 `delivery_type` 枚举，`delivery_payload TEXT` 未给 JSON 结构；REQ-ADM-045 只列「链接、兑换码、课程入口」三类。本稿候选编码如下，均属设计建议：

| `deliveryType` | PRD 名称 | `deliveryPayload` 建议结构 |
|---|---|---|
| `link` | 链接 | `{ "url": string }` |
| `redeem_code` | 兑换码 | `{ "codes": string[] }`（至少 1 个） |
| `course_entry` | 课程入口 | `{ "courseId": string, "entryUrl": string }` |

### 2.3 订单对象

**OrderItem**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 订单项 ID |
| `goodsId` | string | 是 | 商品 ID |
| `goodsName` | string | 是 | 下单时商品名（`goods_name`） |
| `coverFileId` | string｜null | 否 | 封面文件 ID |
| `unitPrice` | Money | 是 | 单价（`unit_price`，DECIMAL(10,2)） |
| `pointsPrice` | integer｜null | 否 | 积分价（`points_price`） |
| `quantity` | integer | 是 | 数量 |
| `amount` | Money | 是 | 行金额（`amount`，DECIMAL(12,2)） |

**OrderListItem**（`API-ORDER-LIST` 的 `rows[]` 元素；来源 TDD §4.8 `order`/`order_item`、§4.13 订单枚举；PRD REQ-ADM-046）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 订单 ID |
| `orderNo` | string | 是 | 订单号（`order_no`，UNIQUE，VARCHAR(32)） |
| `user` | UserBrief | 是 | 下单用户（§2.1） |
| `itemCount` | integer | 是 | 商品件数合计（设计建议，取 `order_item.quantity` 之和） |
| `items` | OrderItem[] | 是 | 订单项列表 |
| `payableAmount` | Money | 是 | 应付金额（`payable_amount`） |
| `paidAmount` | Money | 是 | 实付金额（`paid_amount`） |
| `pointsAmount` | integer | 是 | 积分支付数量（`points_amount`，无则 0） |
| `payChannel` | string｜null | 否 | `wechat`/`alipay`/`points`（TDD §4.13 `order.pay_channel`） |
| `status` | string | 是 | `pending_payment`/`pending_delivery`/`pending_receipt`/`pending_review`/`completed`/`cancelled`（TDD §4.13） |
| `createdAt` | string(date-time) | 是 | 下单时间 |

**OrderDetail**（在 `OrderListItem` 全部字段基础上追加；`API-ORDER-GET` 的响应 data）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `goodsAmount` | Money | 是 | 商品总价（`goods_amount`） |
| `freightAmount` | Money | 是 | 运费（`freight_amount`） |
| `couponDiscount` | Money | 是 | 优惠券抵扣（`coupon_discount`） |
| `couponId` | string｜null | 否 | 使用的优惠券实例 ID（`coupon_id`） |
| `payExpireAt` | string(date-time)｜null | 否 | 支付截止时间（`pay_expire_at`） |
| `paidAt` | string(date-time)｜null | 否 | 支付时间 |
| `deliveredAt` | string(date-time)｜null | 否 | 发货/交付时间 |
| `receivedAt` | string(date-time)｜null | 否 | 确认收货时间 |
| `reviewedAt` | string(date-time)｜null | 否 | 评价时间 |
| `completedAt` | string(date-time)｜null | 否 | 完成时间 |
| `cancelReason` | string｜null | 否 | 取消原因（`cancel_reason`） |
| `remark` | string｜null | 否 | 内部备注，仅后台可见（REQ-ADM-048；`remark VARCHAR(500)`） |
| `updatedAt` | string(date-time) | 是 | 更新时间 |
| `paymentRecords` | PaymentRecord[] | 是 | 支付流水 |
| `deliveries` | OrderDelivery[] | 是 | 交付记录 |
| `statusLogs` | OrderStatusLog[] | 是 | 状态日志 |

**PaymentRecord**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 支付流水 ID |
| `channel` | string | 是 | `wechat`/`alipay`/`points`（TDD §4.13 `order.pay_channel`） |
| `transactionNo` | string | 是 | 渠道流水号（`transaction_no`，UNIQUE(channel, transaction_no)） |
| `amount` | Money | 是 | 支付金额（`amount`） |
| `points` | integer｜null | 否 | 本次积分支付数量（`points`） |
| `status` | string | 是 | 支付流水状态；TDD §4 未给枚举，原值返回 |
| `paidAt` | string(date-time)｜null | 否 | 支付时间 |
| `createdAt` | string(date-time) | 是 | 创建时间 |

**OrderDelivery**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 交付记录 ID |
| `deliveryType` | string | 是 | 交付方式（同 §2.2 候选编码，设计建议） |
| `deliveryPayloadSnapshot` | string｜null | 否 | 发货时的交付内容快照（TDD `delivery_payload_snapshot TEXT`） |
| `status` | string | 是 | TDD §4 未给枚举，原值返回 |
| `failReason` | string｜null | 否 | 失败原因（`fail_reason`） |
| `operatorType` | string｜null | 否 | 操作者类型（`operator_type`） |
| `operatorId` | string｜null | 否 | 操作者 ID（`operator_id`） |
| `createdAt` | string(date-time) | 是 | 发放/补发时间 |

**OrderStatusLog**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 日志 ID |
| `fromStatus` | string｜null | 否 | 原状态（`from_status`） |
| `toStatus` | string | 是 | 新状态（`to_status`） |
| `action` | string | 是 | 动作（`action`） |
| `operatorType` | string｜null | 否 | 操作者类型 |
| `operatorId` | string｜null | 否 | 操作者 ID |
| `remark` | string｜null | 否 | 备注 |
| `createdAt` | string(date-time) | 是 | 发生时间 |

### 2.4 售后对象

**AfterSaleTicket**（`API-AFTER-SALE-LIST` 的 `rows[]` 元素，也用于 GET/UPDATE；来源 TDD §4.8 `after_sale_ticket`、§4.13）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 工单 ID |
| `ticketNo` | string | 是 | 工单号（`ticket_no`，UNIQUE，VARCHAR(32)） |
| `orderId` | string | 是 | 订单 ID |
| `orderNo` | string | 是 | 关联订单号（设计建议：列表展示） |
| `userId` | string｜null | 否 | 关联订单的下单用户 ID（设计建议） |
| `type` | string | 是 | 工单类型：PRD REQ-ADM-049 的「商品未收到 / 链接失效 / 其他」；候选编码 `goods_not_received`/`link_invalid`/`other`（设计建议） |
| `description` | string | 是 | 问题描述，≤500（TDD `description VARCHAR(500)`） |
| `status` | string | 是 | `pending`/`processing`/`resolved`/`closed`（TDD §4.13 `after_sale_ticket.status`） |
| `handlerId` | string｜null | 否 | 处理人 ID（`handler_id`） |
| `result` | string｜null | 否 | 处理结果，≤500（TDD `result VARCHAR(500)`） |
| `createdAt` | string(date-time) | 是 | 登记时间 |
| `closedAt` | string(date-time)｜null | 否 | 关闭时间（`closed_at`） |

**AfterSaleRecord（RF-16 已采纳的 API 扩展；1.2.0）**：PRD REQ-049 要求「处理记录」，TDD §4.8 无处理记录子表。RF-16（2026-12-20 裁决）采纳 `records` 作为 `API-AFTER-SALE-GET` 响应扩展；物理 `after_sale_record` 子表为 1.2.0 数据候选（RF-ADDENDUM A-04），**DATA-001/DDL 落库前**可由审计表 `sys_oper_log` 按 `biz_type='after_sale_ticket'`、`biz_id` 聚合返回，不伪造独立表数据。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 处理记录 ID（或操作日志 ID） |
| `action` | string | 是 | 动作/状态 |
| `remark` | string｜null | 否 | 处理说明 |
| `operatorId` | string｜null | 否 | 操作人 ID |
| `createdAt` | string(date-time) | 是 | 处理时间 |

### 2.5 订单对账对象

**OrderReconciliationDay**（`API-ORDER-RECONCILIATION-GET` 的 `items[]` 元素）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `statDate` | string(date) | 是 | 统计日（Asia/Shanghai） |
| `paidOrderCount` | integer | 是 | 支付成功笔数（REQ-ADM-050） |
| `paidAmount` | Money | 是 | 支付成功金额 |
| `pointsOrderCount` | integer | 是 | 积分兑换笔数 |
| `pointsConsumed` | integer | 是 | 积分消耗数量 |
| `cancelledCount` | integer | 是 | 取消数量（含超时取消） |
| `closedCount` | integer | 是 | 后台关闭数量 |

`OrderReconciliationTotals`：字段同 `OrderReconciliationDay`，去掉 `statDate`，为区间合计（设计建议）。各计数字段之和应与明细一致（BDD SC-073）。

### 2.6 优惠券对象与写入请求

**CouponTemplate**（`API-COUPON-TEMPLATE-LIST` 的 `rows[]` 元素及 CREATE/GET/UPDATE 响应；来源 TDD §4.8 `coupon_template`、§4.13 状态）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 模板 ID |
| `name` | string | 是 | 名称，≤100（TDD `name VARCHAR(100)`） |
| `faceValue` | Money | 是 | 面额（`face_value`，DECIMAL(10,2)） |
| `threshold` | Money｜null | 否 | 使用门槛（`threshold`，满 X 元可用） |
| `validType` | string | 是 | 有效期类型：`fixed`（固定日期）/`after_claim`（领取后 N 天）；TDD 未给枚举，候选编码为设计建议 |
| `validStart` | string(date-time)｜null | 否 | 固定有效期开始（`valid_start`）；`validType=fixed` 时必填 |
| `validEnd` | string(date-time)｜null | 否 | 固定有效期结束（`valid_end`）；`validType=fixed` 时必填 |
| `validDays` | integer｜null | 否 | 领取后有效天数（`valid_days`）；`validType=after_claim` 时必填 |
| `totalQty` | integer | 是 | 发放总量（`total_qty`） |
| `issuedQty` | integer | 是 | 已发放数量，只读（`issued_qty`） |
| `perUserLimit` | integer | 是 | 每人限领（`per_user_limit`） |
| `applicableScope` | string | 是 | 适用范围：`all`/`goods`/`tag`（PRD 三类；候选编码为设计建议） |
| `applicableIds` | string[] | 是 | 适用商品/标签 ID；`applicableScope=all` 时为空数组（`applicable_ids JSON`） |
| `acquireChannel` | string | 是 | 发放渠道，PRD 四类；候选编码 `newcomer`/`activity`/`points_exchange`/`directed`（设计建议） |
| `pointsCost` | integer｜null | 否 | 兑换所需积分（`points_cost`）；`acquireChannel=points_exchange` 时必填 |
| `status` | string | 是 | `draft`/`active`/`stopped`/`expired`（TDD §4.13） |
| `startAt` | string(date-time)｜null | 否 | 活动开始时间（`start_at`） |
| `endAt` | string(date-time)｜null | 否 | 活动结束时间（`end_at`） |
| `createdBy` | string｜null | 否 | 创建人 ID |
| `createdAt` | string(date-time) | 是 | 创建时间 |
| `updatedAt` | string(date-time)｜null | 否 | 更新时间（TDD §4.1 通用约定；行内未列） |

**CouponTemplateWriteRequest**（`API-COUPON-TEMPLATE-CREATE` 与 UPDATE 共用）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `name` | string | 是 | 名称，1–100（TDD `name VARCHAR(100)`） |
| `faceValue` | Money | 是 | 面额，>0（REQ-ADM-051） |
| `threshold` | Money｜null | 否 | 使用门槛（满 X 元可用） |
| `validType` | string | 是 | `fixed`/`after_claim`（设计建议编码） |
| `validStart` | string(date-time)｜null | 条件 | `validType=fixed` 时必填 |
| `validEnd` | string(date-time)｜null | 条件 | `validType=fixed` 时必填 |
| `validDays` | integer｜null | 条件 | `validType=after_claim` 时必填，≥1 |
| `totalQty` | integer | 是 | 发放总量，≥1（`total_qty`） |
| `perUserLimit` | integer | 是 | 每人限领，≥1（`per_user_limit`） |
| `applicableScope` | string | 是 | `all`/`goods`/`tag`（设计建议编码） |
| `applicableIds` | string[] | 条件 | `applicableScope` 非 `all` 时必填 |
| `acquireChannel` | string | 是 | 同 CouponTemplate 的 `acquireChannel`（设计建议编码） |
| `pointsCost` | integer｜null | 条件 | `acquireChannel=points_exchange` 时必填，≥0 |
| `startAt` | string(date-time)｜null | 否 | 活动开始时间 |
| `endAt` | string(date-time)｜null | 否 | 活动结束时间 |

**CouponGrantRecipient（请求）** 与 **CouponGrantResultItem（响应）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId`（请求） | string | 条件 | 用户 ID；与 `phone` 至少给一个 |
| `phone`（请求） | string | 条件 | 手机号明文，仅请求内使用并由服务端 HMAC 匹配（app_user.phone_hash）；不得写日志 |
| `index`（响应） | integer | 是 | 请求 `recipients` 数组下标（0 起） |
| `success`（响应） | boolean | 是 | 该条是否发放成功 |
| `userId`（响应） | string｜null | 否 | 匹配到的用户 ID |
| `phoneMasked`（响应） | string｜null | 否 | 手机号掩码 |
| `couponInstanceId`（响应） | string｜null | 否 | 发放成功的优惠券实例 ID |
| `errorCode`（响应） | integer｜null | 否 | 失败时的 TDD §5.4 错误码 |
| `message`（响应） | string｜null | 否 | 失败原因/提示 |

### 2.7 积分对象

**PointsRule**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 规则 ID |
| `ruleType` | string | 是 | 规则类型；候选 `checkin`/`task`（设计建议；TDD `rule_type VARCHAR(16)` 未给枚举） |
| `ruleKey` | string | 是 | 规则键，≤32（`rule_key VARCHAR(32)`） |
| `name` | string | 是 | 名称，≤100 |
| `rewardPoints` | integer | 是 | 奖励积分（`reward_points`） |
| `dailyLimit` | integer | 是 | 每日上限/次数（`daily_limit`） |
| `configJson` | object｜null | 否 | 判定参数等（`config_json JSON`，如浏览 15 秒） |
| `status` | string | 是 | 状态；TDD 未给枚举，原值返回 |
| `updatedBy` | string｜null | 否 | 更新人 ID |
| `updatedAt` | string(date-time)｜null | 否 | 更新时间 |

**PointsRuleWriteItem**（`API-POINTS-RULE-UPDATE` 的 `items[]` 元素）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 否 | 已有规则 ID（省略表示新建） |
| `ruleType` | string | 是 | 同 PointsRule |
| `ruleKey` | string | 是 | ≤32 |
| `name` | string | 是 | ≤100 |
| `rewardPoints` | integer | 是 | ≥0 |
| `dailyLimit` | integer | 是 | ≥0 |
| `configJson` | object｜null | 否 | 判定参数 |
| `status` | string | 否 | 启停状态；原值 |

**PointsRuleConfig**（`API-POINTS-RULE-GET`/UPDATE 的响应 data）：`{ items: PointsRule[], updatedAt: string(date-time)｜null }`。

**PointsLedgerItem**（`API-POINTS-LEDGER-LIST` 的 `rows[]` 元素）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 流水 ID |
| `user` | UserBrief | 是 | 用户摘要（§2.1） |
| `changeType` | string | 是 | `sign_in`/`task`/`exchange`/`adjust`/`freeze`/`unfreeze`（TDD §4.13） |
| `changeAmount` | integer | 是 | 变动值，正为增、负为减（`change_amount`） |
| `balanceAfter` | integer | 是 | 变动后余额（`balance_after`） |
| `bizType` | string｜null | 否 | 业务类型（`biz_type`） |
| `bizId` | string｜null | 否 | 关联业务单号（`biz_id`） |
| `remark` | string｜null | 否 | 备注，≤255 |
| `operatorId` | string｜null | 否 | 操作人 ID |
| `createdAt` | string(date-time) | 是 | 发生时间 |

**PointsAdjustment**（`API-POINTS-ADJUSTMENT-CREATE` 响应、LIST 行、DECISION 响应）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 调整单 ID |
| `user` | UserBrief | 是 | 用户摘要（§2.1） |
| `amount` | integer | 是 | 调整积分，正为增加、负为扣减（`amount`） |
| `reason` | string | 是 | 申请原因，≤255（`reason`；REQ-ADM-054 必填） |
| `status` | string | 是 | 候选 `pending`/`approved`/`rejected`（设计建议；TDD §4.13 未列） |
| `applicantId` | string | 是 | 申请人 ID（`applicant_id`） |
| `approverId` | string｜null | 否 | 审批人 ID（`approver_id`） |
| `approvedAt` | string(date-time)｜null | 否 | 审批时间（`approved_at`） |
| `rejectReason` | string｜null | 否 | 驳回原因，≤255（`reject_reason`） |
| `createdAt` | string(date-time) | 是 | 发起时间 |
| `approvalRequired` | boolean | 是 | 是否需运营负责人审批：|amount| ≥1000（REQ-ADM-054）；设计建议计算字段 |

### 2.8 汇款与收款账户对象

**RemittanceAccount**（`API-REMITTANCE-ACCOUNT-LIST` 的 `rows[]` 元素，及 CREATE/GET/UPDATE 响应）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 收款账户 ID |
| `payeeName` | string | 是 | 收款主体（`payee_name`，≤100） |
| `bankName` | string | 是 | 开户行（`bank_name`，≤100） |
| `bankAccountMasked` | string | 是 | 银行账号掩码（`bank_account_mask`，≤32）；列表只返回掩码 |
| `bankAccount` | string｜null | 否 | 完整银行账号；仅 GET 带有效 `X-Sensitive-Token` 时返回（PRD REQ-ADM-056、TDD §3.3）；查看写敏感访问日志 |
| `currency` | string | 是 | 币种（`currency`，VARCHAR(10)） |
| `remarkRequired` | string｜null | 否 | 汇款备注要求文本（TDD `remark_required VARCHAR(255)`） |
| `confirmFileId` | string｜null | 否 | 确认依据文件 ID（`confirm_file_id`）；启用时必填（TDD §10 Q03） |
| `confirmedBy` | string｜null | 否 | 确认人 ID |
| `confirmedAt` | string(date-time)｜null | 否 | 确认时间 |
| `isDefault` | boolean | 是 | 是否默认（`is_default`）；同时只允许一个默认启用账户（REQ-ADM-056） |
| `status` | string | 是 | 状态；Q03 明确 `active` 可见，候选 `active`/`inactive`（设计建议，§4.13 未列） |
| `sort` | integer | 是 | 排序（`sort`） |
| `updatedBy` | string｜null | 否 | 更新人 ID |
| `updatedAt` | string(date-time)｜null | 否 | 更新时间 |

**RemittanceAccountWriteRequest**（`API-REMITTANCE-ACCOUNT-CREATE` 与 UPDATE 共用；UPDATE 时所有字段可选，未传=不修改）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `payeeName` | string | 是 | 1–100 |
| `bankName` | string | 是 | 1–100 |
| `bankAccount` | string | 条件 | 完整银行账号，创建时必填；writeOnly，请求内明文不得写日志/回显 |
| `currency` | string | 是 | 币种，如 `CNY`（VARCHAR(10)） |
| `remarkRequired` | string｜null | 否 | 汇款备注要求，≤255 |
| `confirmFileId` | string｜null | 条件 | 启用（`status=active`）时必填（Q03） |
| `isDefault` | boolean | 否 | 是否默认；为 true 时服务端取消其它账户默认（REQ-ADM-056） |
| `status` | string | 否 | 候选 `active`/`inactive`（设计建议） |
| `sort` | integer | 否 | 排序值 |

**RemittanceRecordListItem**（`API-REMITTANCE-LIST` 的 `rows[]` 元素；来源 TDD §4.9 `remittance_record`、§4.13 状态、PRD REQ-ADM-057）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 汇款单 ID（PRD 的「汇款单号」；TDD 无独立 `record_no` 列，见 §5） |
| `userId` | string | 是 | 用户 ID |
| `user` | UserBrief | 是 | 用户摘要（§2.1） |
| `amount` | Money | 是 | 汇款金额（`amount`，DECIMAL(12,2)） |
| `currency` | string | 是 | 币种 |
| `remitTime` | string(date-time)｜null | 否 | 汇款时间（`remit_time`） |
| `submittedAt` | string(date-time) | 是 | 提交时间（`submitted_at`） |
| `status` | string | 是 | `pending`/`pending_recheck`/`confirmed`/`rejected`（TDD §4.13） |
| `recheckRequired` | boolean | 是 | 是否需要复核（`recheck_required`）；金额达 5 万元为 true（Q01） |
| `slaDueAt` | string(date-time)｜null | 否 | 审核时限（`sla_due_at`，按工作日历，Q01） |
| `slaOverdue` | boolean | 是 | 是否超过 SLA（设计建议计算字段：now > sla_due_at 且未终态） |
| `createdAt` | string(date-time) | 是 | 创建时间 |

**RemittanceRecordDetail**（在 `RemittanceRecordListItem` 全部字段基础上追加；`API-REMITTANCE-GET` 的响应 data）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `proofFileId` | string｜null | 否 | 汇款凭证文件 ID（`proof_file_id`）；预览走文件接口水印（TDD §3.3） |
| `rejectReason` | string｜null | 否 | 驳回原因（`reject_reason`） |
| `firstReviewerId` | string｜null | 否 | 初审人 ID（`first_reviewer_id`） |
| `firstReviewedAt` | string(date-time)｜null | 否 | 初审时间 |
| `reviewerId` | string｜null | 否 | 复核人 ID（`reviewer_id`） |
| `reviewedAt` | string(date-time)｜null | 否 | 复核时间（`reviewed_at`） |
| `reviewRound` | integer | 是 | 审核轮次（`review_round`） |
| `reviewLogs` | RemittanceReviewLog[] | 是 | 审核日志 |

**RemittanceReviewLog**：`id`（string，是）、`action`（string，是）、`remark`（string｜null，否）、`operatorId`（string｜null，否）、`createdAt`（string(date-time)，是）。

**RemittanceDailyStat**（`API-REMITTANCE-STATISTICS-GET` 的 `items[]` 元素；REQ-ADM-058、BDD SC-076）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `statDate` | string(date) | 是 | 统计日；建议按 `submitted_at` 的 Asia/Shanghai 日期归日（设计建议） |
| `submittedCount` | integer | 是 | 提交笔数 |
| `submittedAmount` | Money | 是 | 提交金额 |
| `approvedCount` | integer | 是 | 审核通过笔数 |
| `approvedAmount` | Money | 是 | 审核通过金额 |
| `rejectedCount` | integer | 是 | 驳回笔数 |
| `rejectRate` | number | 是 | 驳回率，0–1：rejectedCount/(approvedCount+rejectedCount)，分母 0 记 0（设计建议口径） |
| `avgReviewDurationMinutes` | number｜null | 否 | 平均审核时长（分钟，submittedAt→最终 reviewedAt）；无已审样本为 null |

`RemittanceStatisticsTotals`：字段同 `RemittanceDailyStat` 去掉 `statDate`（设计建议）。

## 3. 逐 operation 字段

### 3.1 API-GOODS-LIST — GET /shlx/goods（trade:goods:view，需登录）

**依据**：TDD §4.8 `goods`、§4.13 `goods.status`、§5.2 交易行；PRD-002 REQ-ADM-043～045。

**请求参数（查询参数）**（叠加 §1 的 `PageQuery`）

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 商品名称模糊搜索（设计建议） |
| `status` | string | 否 | `draft`/`scheduled`/`on_shelf`/`off_shelf`（TDD §4.13） |
| `deliveryType` | string | 否 | 交付方式候选编码（§2.2，设计建议） |
| `tagCode` | string | 否 | 标签码 |
| `publishAtFrom` / `publishAtTo` | string(date-time) | 否 | 上架时间区间（含端点） |
| `createdAtFrom` / `createdAtTo` | string(date-time) | 否 | 创建时间区间 |

**`sortBy` 可选值**（设计建议）：`sortWeight`（默认）、`createdAt`、`publishAt`、`soldCount`；`sortOrder` 默认 `desc`。

**响应 data**：`TableDataInfo`（API-001 `PageSuccess`）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `rows` | GoodsListItem[] | 是 | 行数据，字段见 §2.2 |
| `total` | integer | 是 | 总条数 |

返回全部状态（含草稿、定时）；App 只展示 `on_shelf`。

### 3.2 API-GOODS-CREATE — POST /shlx/goods（trade:goods:edit，需登录）

**请求头**：`X-Idempotency-Key` 必带（TDD §5.1）。

**请求体**：`GoodsWriteRequest`（§2.2，字段表见该节；`name` 必填、价格至少一项 >0、`virtualGoods` 只能为 true）。

**响应 data**：`GoodsDetail`（§2.2，字段表见该节）。新建后 `status=draft`，`id` 由服务端生成。

### 3.3 API-GOODS-GET — GET /shlx/goods/{id}（trade:goods:view，需登录）

**请求参数（路径参数）**：`id`（string，必填，商品 ID）。

**响应 data**：`GoodsDetail`（§2.2，字段表见该节），含 `deliveryPayload`。

### 3.4 API-GOODS-UPDATE — PUT /shlx/goods/{id}（trade:goods:edit，需登录）

**请求头**：`X-Idempotency-Key` 必带（TDD §5.1）。**请求参数（路径参数）**：`id`（string，必填）。

**请求体**：`GoodsWriteRequest`（§2.2，字段表同 CREATE）。

**响应 data**：`GoodsDetail`（§2.2）。

### 3.5 API-GOODS-DELETE — DELETE /shlx/goods/{id}（trade:goods:edit，需登录）

**请求头**：`X-Idempotency-Key` 必带（TDD §5.1）。**请求参数（路径参数）**：`id`（string，必填）。

**请求体**：无。

**响应 data**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 已删除商品 ID |
| `deleted` | boolean | 是 | 固定 true（设计建议） |

仅 `status=draft` 可删（API-001 operation description；PRD REQ-ADM-043）；其它状态返回 40901。该 operation 为 API-001 `x-extension`。

### 3.6 API-GOODS-PUBLISH — POST /shlx/goods/{id}/publish（trade:goods:publish，需登录）

**请求头**：`X-Idempotency-Key` 必带（TDD §5.1）。**请求参数（路径参数）**：`id`（string，必填）。

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `publishMode` | string | 是 | `IMMEDIATE`（立即）或 `SCHEDULED`（定时）；语义来自 TDD §5.2「立即或定时」，取值编码为设计建议 |
| `publishAt` | string(date-time) | 条件 | `publishMode=SCHEDULED` 时必填，需晚于当前时间（设计建议）；写入 `goods.publish_at` |

**响应 data**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 商品 ID |
| `status` | string | 是 | 立即上架=`on_shelf`；定时=`scheduled`（TDD §4.13） |
| `publishAt` | string(date-time)｜null | 否 | 上架/计划时间 |
| `updatedAt` | string(date-time) | 是 | 更新时间 |

上架前校验名称、封面、价格（至少一项 >0）与交付配置齐全，否则 40002（REQ-ADM-044、BDD SC-028/SC-070）；状态不允许时 40901（TDD §5.4）。

### 3.7 API-GOODS-OFFLINE — POST /shlx/goods/{id}/offline（trade:goods:publish，需登录）

**请求头**：`X-Idempotency-Key` 必带。**请求参数（路径参数）**：`id`（string，必填）。

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `reason` | string | 否 | 下架原因，≤255（设计建议）；写操作日志 |

**响应 data**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 商品 ID |
| `status` | string | 是 | `off_shelf` |
| `updatedAt` | string(date-time) | 是 | 更新时间 |

下架后 App 不可见，已生成订单不受影响（REQ-ADM-044）。

### 3.8 API-GOODS-SORT — POST /shlx/goods/{id}/sort（trade:goods:publish，需登录）

**请求头**：`X-Idempotency-Key` 必带。**请求参数（路径参数）**：`id`（string，必填）。

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `sortWeight` | integer | 是 | 新的排序权重（TDD `goods.sort_weight`；REQ-ADM-044） |

**响应 data**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 商品 ID |
| `sortWeight` | integer | 是 | 调整后的排序权重 |
| `updatedAt` | string(date-time) | 是 | 更新时间 |

### 3.9 API-ORDER-LIST — GET /shlx/orders（trade:order:view，需登录）

**依据**：TDD §4.8 `order`/`order_item`/`order_delivery`/`payment_record`、§4.13 `order.status`/`order.pay_channel`；PRD REQ-ADM-046～048。

**请求参数（查询参数）**（叠加 §1 的 `PageQuery`）

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 订单号或用户昵称模糊搜索（设计建议） |
| `orderNo` | string | 否 | 订单号精确匹配 |
| `status` | string | 否 | 六态：`pending_payment`/`pending_delivery`/`pending_receipt`/`pending_review`/`completed`/`cancelled`（TDD §4.13） |
| `payChannel` | string | 否 | `wechat`/`alipay`/`points`（TDD §4.13） |
| `userId` | string | 否 | 下单用户 ID |
| `createdAtFrom` / `createdAtTo` | string(date-time) | 否 | 下单时间区间 |
| `paidAtFrom` / `paidAtTo` | string(date-time) | 否 | 支付时间区间 |
| `payableAmountMin` / `payableAmountMax` | Money | 否 | 应付金额区间（设计建议） |
| `hasAfterSale` | boolean | 否 | 是否已登记售后工单（设计建议） |

**`sortBy` 可选值**（设计建议）：`createdAt`（默认）、`paidAt`、`payableAmount`、`updatedAt`。

**响应 data**：`TableDataInfo`；`rows[]` 为 `OrderListItem`（§2.3），`total` 为总条数。

### 3.10 API-ORDER-GET — GET /shlx/orders/{id}（trade:order:view，需登录）

**请求参数（路径参数）**：`id`（string，必填，订单 ID）。

**响应 data**：`OrderDetail`（§2.3，字段表见该节）。金额恒等式 `paidAmount = goodsAmount + freightAmount − couponDiscount`（BDD SC-029）。

### 3.11 API-ORDER-SHIP — POST /shlx/orders/{id}/ship（trade:order:ship，需登录）

**请求头**：`X-Idempotency-Key` 必带。**请求参数（路径参数）**：`id`（string，必填，订单 ID）。

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `reason` | string | 否 | 发货/补发原因，≤255；TDD §5.3 示例带该字段（建议补发时必填，设计建议） |
| `deliveryPayload` | object | 否 | 补发时重新指定的交付内容（设计建议）；不传按原交付配置重试 |

**响应 data**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `orderId` | string | 是 | 订单 ID（TDD §5.3 示例字段，按本文约定为 string） |
| `status` | string | 是 | 成功后 `pending_receipt`（BDD SC-030） |
| `deliveryId` | string | 是 | 新增的 order_delivery.id（TDD §5.3 示例字段） |

仅待发货（`pending_delivery`）可补发；成功新增一条 `order_delivery` 记录并写 `order_status_log`，失败保留 `pending_delivery` 并进入异常待办（REQ-ADM-047、BDD SC-030）。

### 3.12 API-ORDER-CLOSE — POST /shlx/orders/{id}/close（trade:order:update，需登录）

**请求头**：`X-Idempotency-Key` 必带。**请求参数（路径参数）**：`id`（string，必填，订单 ID）。

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `reason` | string | 是 | 关闭原因，1–255，必填（PRD REQ-ADM-048；`order.cancel_reason VARCHAR(255)`） |

**响应 data**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `orderId` | string | 是 | 订单 ID |
| `status` | string | 是 | `cancelled` |
| `cancelReason` | string | 是 | 关闭原因（`cancel_reason`） |
| `updatedAt` | string(date-time) | 是 | 更新时间 |

仅 `pending_payment` 可关闭；已支付订单不得后台直接关闭，需走售后工单（REQ-ADM-048）。

### 3.13 API-ORDER-REMARK — POST /shlx/orders/{id}/remark（trade:order:update，需登录）

**请求头**：`X-Idempotency-Key` 必带。**请求参数（路径参数）**：`id`（string，必填，订单 ID）。

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `remark` | string | 是 | 内部备注，1–500（TDD `order.remark VARCHAR(500)`；REQ-ADM-048） |

**响应 data**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `orderId` | string | 是 | 订单 ID |
| `remark` | string | 是 | 最新的内部备注 |
| `updatedAt` | string(date-time) | 是 | 更新时间 |

内部备注仅后台可见，不对 App 返回（REQ-ADM-048）。

### 3.14 API-AFTER-SALE-LIST — GET /shlx/after-sales（trade:aftersale:view，需登录）

**依据**：TDD §4.8 `after_sale_ticket`、§4.13 `after_sale_ticket.status`；PRD REQ-ADM-049。

**请求参数（查询参数）**（叠加 §1 的 `PageQuery`）

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 工单号/订单号模糊（设计建议） |
| `status` | string | 否 | `pending`/`processing`/`resolved`/`closed`（TDD §4.13） |
| `type` | string | 否 | 工单类型（候选编码见 §2.4，设计建议） |
| `orderId` | string | 否 | 订单 ID |
| `userId` | string | 否 | 下单用户 ID |
| `handlerId` | string | 否 | 处理人 ID |
| `createdAtFrom` / `createdAtTo` | string(date-time) | 否 | 登记时间区间 |

**`sortBy` 可选值**（设计建议）：`createdAt`（默认）、`closedAt`。

**响应 data**：`TableDataInfo`；`rows[]` 为 `AfterSaleTicket`（§2.4），`total` 为总条数。

### 3.15 API-AFTER-SALE-CREATE — POST /shlx/after-sales（trade:aftersale:edit，需登录）

**请求头**：`X-Idempotency-Key` 必带（TDD §5.1）。

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `orderId` | string | 是 | 订单 ID（PRD REQ-ADM-049「订单号」） |
| `type` | string | 是 | 类型：PRD 三类「商品未收到 / 链接失效 / 其他」；候选编码 `goods_not_received`/`link_invalid`/`other`（设计建议） |
| `description` | string | 是 | 问题描述，1–500（TDD `description VARCHAR(500)`） |

**响应 data**：`AfterSaleTicket`（§2.4，字段表见该节）。`ticketNo` 服务端生成，初始 `status=pending`。

登记工单不改变订单金额与状态（REQ-ADM-049、BDD SC-072）。

### 3.16 API-AFTER-SALE-GET — GET /shlx/after-sales/{id}（trade:aftersale:view，需登录）

**请求参数（路径参数）**：`id`（string，必填，工单 ID）。

**响应 data**：`AfterSaleTicket`（§2.4）＋设计建议扩展字段 `records: AfterSaleRecord[]`（§2.4；处理记录，是否落库待确认）。

### 3.17 API-AFTER-SALE-UPDATE — PUT /shlx/after-sales/{id}（trade:aftersale:edit，需登录）

**请求头**：`X-Idempotency-Key` 必带。**请求参数（路径参数）**：`id`（string，必填，工单 ID）。

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `status` | string | 是 | `pending`/`processing`/`resolved`/`closed`（TDD §4.13）；建议只允许 pending→processing→resolved→closed（设计建议） |
| `result` | string｜null | 否 | 处理结果，≤500（TDD `result VARCHAR(500)`） |
| `remark` | string｜null | 否 | 本次处理说明，≤255（设计建议） |

**响应 data**：`AfterSaleTicket`（§2.4）。处理人取当前登录管理员（`handler_id`）。

### 3.18 API-ORDER-RECONCILIATION-GET — GET /shlx/orders/reconciliation（trade:order:view，需登录）

**依据**：TDD §5.2「GET /orders/reconciliation 按日对账汇总」；PRD REQ-ADM-050；BDD SC-073。

**请求参数（查询参数）**

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `dateFrom` | string(date) | 是 | 起始日（Asia/Shanghai，含当天） |
| `dateTo` | string(date) | 是 | 结束日（含当天），`dateFrom` ≤ `dateTo`；建议区间 ≤31 天（设计建议） |
| `currency` | string | 否 | 币种，默认 CNY |
| `payChannel` | string | 否 | 可选筛选（设计建议） |

**响应 data**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `dateFrom` | string(date) | 是 | 起始日 |
| `dateTo` | string(date) | 是 | 结束日 |
| `items` | OrderReconciliationDay[] | 是 | 按日汇总，字段见 §2.5；按 `statDate` 升序 |
| `totals` | OrderReconciliationTotals | 是 | 区间合计（同 §2.5） |
| `generatedAt` | string(date-time) | 是 | 本次聚合时间 |

按日汇总支付成功笔数与金额、积分兑换笔数与积分消耗、取消与关闭数量（REQ-ADM-050、BDD SC-073）。导出走导出中心并需审批，不在本接口返回文件。

### 3.19 API-COUPON-TEMPLATE-LIST — GET /shlx/coupon-templates（growth:coupon:view，需登录）

**依据**：TDD §4.8 `coupon_template`、§4.13 `coupon_template.status`；PRD REQ-ADM-051、REQ-ADM-052。

**请求参数（查询参数）**（叠加 §1 的 `PageQuery`）

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 模板名称模糊（设计建议） |
| `status` | string | 否 | `draft`/`active`/`stopped`/`expired`（TDD §4.13） |
| `acquireChannel` | string | 否 | 发放渠道（候选编码见 §2.6，设计建议） |
| `applicableScope` | string | 否 | `all`/`goods`/`tag`（设计建议编码） |
| `validType` | string | 否 | `fixed`/`after_claim`（设计建议编码） |
| `startAtFrom` / `startAtTo` | string(date-time) | 否 | 活动开始时间区间 |
| `createdAtFrom` / `createdAtTo` | string(date-time) | 否 | 创建时间区间 |

**`sortBy` 可选值**（设计建议）：`createdAt`（默认）、`startAt`、`endAt`。

**响应 data**：`TableDataInfo`；`rows[]` 为 `CouponTemplate`（§2.6），`total` 为总条数。

### 3.20 API-COUPON-TEMPLATE-CREATE — POST /shlx/coupon-templates（growth:coupon:edit，需登录）

**请求头**：`X-Idempotency-Key` 必带（TDD §5.1）。

**请求体**：`CouponTemplateWriteRequest`（§2.6，字段表见该节）。

**响应 data**：`CouponTemplate`（§2.6）。新建后 `status=draft`、`issuedQty=0`。

### 3.21 API-COUPON-TEMPLATE-GET — GET /shlx/coupon-templates/{id}（growth:coupon:view，需登录）

**请求参数（路径参数）**：`id`（string，必填，优惠券模板 ID）。

**响应 data**：`CouponTemplate`（§2.6，字段表见该节）。

### 3.22 API-COUPON-TEMPLATE-UPDATE — PUT /shlx/coupon-templates/{id}（growth:coupon:edit，需登录）

**请求头**：`X-Idempotency-Key` 必带。**请求参数（路径参数）**：`id`（string，必填）。

**请求体**：`CouponTemplateWriteRequest`（§2.6，字段表同 CREATE）。

**响应 data**：`CouponTemplate`（§2.6）。

### 3.23 API-COUPON-TEMPLATE-PUBLISH — POST /shlx/coupon-templates/{id}/publish（growth:coupon:publish，需登录）

**请求头**：`X-Idempotency-Key` 必带。**请求参数（路径参数）**：`id`（string，必填，优惠券模板 ID）。

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `effectiveAt` | string(date-time)｜null | 否 | 期望生效时间；不传=立即（设计建议） |
| `remark` | string｜null | 否 | 操作备注，≤255（设计建议） |

**响应 data**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 模板 ID |
| `status` | string | 是 | `active` |
| `effectiveAt` | string(date-time)｜null | 否 | 生效时间 |

草稿→生效中（PRD §7.7）。停用后不再发放，已领取的券按原有效期（PRD §7.7）。

### 3.24 API-COUPON-TEMPLATE-STOP — POST /shlx/coupon-templates/{id}/stop（growth:coupon:publish，需登录）

**请求头**：`X-Idempotency-Key` 必带。**请求参数（路径参数）**：`id`（string，必填，优惠券模板 ID）。

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `reason` | string｜null | 否 | 停用原因，≤255（设计建议） |

**响应 data**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 模板 ID |
| `status` | string | 是 | `stopped` |

停用后不再发放，已领取的券按原有效期（PRD §7.7）。

### 3.25 API-COUPON-GRANT — POST /shlx/coupons/grant（growth:coupon:grant，需登录）

**请求头**：`X-Idempotency-Key` 必带（TDD §5.1）。

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `templateId` | string | 是 | 优惠券模板 ID |
| `recipients` | CouponGrantRecipient[] | 是 | 批量名单；每项字段见 §2.6（`userId` 与 `phone` 至少给一个）；重复行去重并提示（TDD §8.2） |
| `quantity` | integer | 否 | 每用户本次发放张数，默认 1（设计建议） |
| `remark` | string | 否 | 发放备注，≤255（设计建议） |

**响应 data**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `total` | integer | 是 | 去重后处理总数（设计建议） |
| `successCount` | integer | 是 | 成功数 |
| `failureCount` | integer | 是 | 失败数 |
| `results` | CouponGrantResultItem[] | 是 | 逐条发放结果，字段见 §2.6（PRD REQ-ADM-052） |

### 3.26 API-COUPON-REVOKE — POST /shlx/coupons/{id}/revoke（growth:coupon:grant，需登录）

**请求头**：`X-Idempotency-Key` 必带。**请求参数（路径参数）**：`id`（string，必填，**优惠券实例 ID**，不是模板 ID）。

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `reason` | string | 是 | 回收原因，1–255，必填（PRD REQ-ADM-052；BDD SC-074） |

**响应 data**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `couponInstanceId` | string | 是 | 优惠券实例 ID |
| `status` | string | 是 | `revoked`（TDD §4.13） |

仅 `unused` 可回收；已使用不可回收（REQ-ADM-052、BDD SC-074）。

### 3.27 API-POINTS-RULE-GET — GET /shlx/points/rules（growth:points:view，需登录）

**依据**：TDD §4.8 `points_rule`；PRD REQ-ADM-053。

**请求参数**：无（无查询参数、无请求体）。

**响应 data**：`PointsRuleConfig`（§2.7）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `items` | PointsRule[] | 是 | 积分规则行（含 7 日签到与每日任务），字段见 §2.7 |
| `updatedAt` | string(date-time)｜null | 否 | 最近更新时间 |

### 3.28 API-POINTS-RULE-UPDATE — PUT /shlx/points/rules（growth:points:edit，需登录）

**请求头**：`X-Idempotency-Key` 必带。

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `items` | PointsRuleWriteItem[] | 是 | 全量覆盖保存的规则列表，每项字段见 §2.7 |

**响应 data**：`PointsRuleConfig`（§2.7，同 GET）。

连续 7 日签到默认 +1、+1、+3、+6、+8、+10、+20；每日任务含任务键、名称、奖励、每日次数与判定参数（REQ-ADM-053）；同一任务当日不重复发放、每日上限（BDD SC-075）。

### 3.29 API-POINTS-LEDGER-LIST — GET /shlx/points/ledger（growth:points:view，需登录）

**依据**：TDD §4.8 `points_ledger`、§4.13 `points_ledger.change_type`；PRD REQ-ADM-055。

**请求参数（查询参数）**（叠加 §1 的 `PageQuery`）

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId` | string | 否 | 用户 ID |
| `changeType` | string | 否 | `sign_in`/`task`/`exchange`/`adjust`/`freeze`/`unfreeze`（TDD §4.13） |
| `bizType` | string | 否 | 业务类型 |
| `bizId` | string | 否 | 关联业务单号 |
| `createdAtFrom` / `createdAtTo` | string(date-time) | 否 | 时间区间 |
| `userKeyword` | string | 否 | 用户昵称/手机号模糊（设计建议） |

**`sortBy` 可选值**（设计建议）：`createdAt`（默认）。

**响应 data**：`TableDataInfo`；`rows[]` 为 `PointsLedgerItem`（§2.7），`total` 为总条数。

### 3.30 API-POINTS-ADJUSTMENT-CREATE — POST /shlx/points/adjustments（growth:points:adjust，需登录）

**请求头**：`X-Idempotency-Key` 必带（TDD §5.1）。

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId` | string | 是 | 用户 ID |
| `amount` | integer | 是 | 调整积分，正为增加、负为扣减，不可为 0（PRD REQ-ADM-054） |
| `reason` | string | 是 | 原因，1–255，必填（PRD REQ-ADM-054；TDD `reason VARCHAR(255)`） |

**响应 data**：`PointsAdjustment`（§2.7）。

|amount| ≥1000 需运营负责人审批，申请人与审批人不得相同；生成待审批单时余额不变，通过后才写流水并站内信（REQ-ADM-054、BDD SC-033）。

### 3.31 API-POINTS-ADJUSTMENT-LIST — GET /shlx/points/adjustments（growth:points:view，需登录）

**请求参数（查询参数）**（叠加 §1 的 `PageQuery`）

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `status` | string | 否 | 候选 `pending`/`approved`/`rejected`（设计建议，§4.13 未列） |
| `userId` | string | 否 | 用户 ID |
| `applicantId` | string | 否 | 申请人 ID |
| `approverId` | string | 否 | 审批人 ID |
| `createdAtFrom` / `createdAtTo` | string(date-time) | 否 | 发起时间区间 |

**`sortBy` 可选值**（设计建议）：`createdAt`（默认）、`approvedAt`。

**响应 data**：`TableDataInfo`；`rows[]` 为 `PointsAdjustment`（§2.7），`total` 为总条数。

### 3.32 API-POINTS-ADJUSTMENT-DECISION — POST /shlx/points/adjustments/{id}/decision（growth:points:approve，需登录）

**请求头**：`X-Idempotency-Key` 必带。**请求参数（路径参数）**：`id`（string，必填，积分调整单 ID）。

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `action` | string | 是 | `APPROVE` / `REJECT`（沿用 TDD §5.3 的 action 大小写口径） |
| `rejectReason` | string | 条件 | `action=REJECT` 时必填，≤255（TDD `reject_reason`） |
| `remark` | string | 否 | 审批备注，≤255 |

**响应 data**：`PointsAdjustment`（§2.7）。

申请人不得审批自己的申请（REQ-ADM-054）；通过后写入积分流水并站内信通知用户（BDD SC-033）。

### 3.33 API-REMITTANCE-ACCOUNT-LIST — GET /shlx/remittance-accounts（finance:account:view，需登录）

**依据**：TDD §4.9 `remittance_account`；PRD REQ-ADM-056；TDD §10 Q03。

**请求参数（查询参数）**（叠加 §1 的 `PageQuery`）

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 收款主体/开户行模糊（设计建议） |
| `status` | string | 否 | 状态；候选 `active`/`inactive`（设计建议） |
| `currency` | string | 否 | 币种 |
| `isDefault` | boolean | 否 | 是否默认账户 |

**`sortBy` 可选值**（设计建议）：`sort`（默认）、`updatedAt`。

**响应 data**：`TableDataInfo`；`rows[]` 为 `RemittanceAccount`（§2.8），`total` 为总条数。列表只返回 `bankAccountMasked`，不返回完整账号。

### 3.34 API-REMITTANCE-ACCOUNT-CREATE — POST /shlx/remittance-accounts（finance:account:edit，需登录）

**请求头**：`X-Idempotency-Key` 必带（TDD §5.1）。

**请求体**：`RemittanceAccountWriteRequest`（§2.8，字段表见该节）。

**响应 data**：`RemittanceAccount`（§2.8）。新建响应不回显完整账号，只返回掩码。

启用须关联 `confirmFileId`（Q03）；同时只允许一个默认启用账户（REQ-ADM-056）。

### 3.35 API-REMITTANCE-ACCOUNT-GET — GET /shlx/remittance-accounts/{id}（finance:account:view，需登录）

**请求参数（路径参数）**：`id`（string，必填，收款账户 ID）。

**请求头**：查看完整银行账号需带有效 `X-Sensitive-Token`（PRD REQ-ADM-056、TDD §5.1）；不带时只返回掩码。

**响应 data**：`RemittanceAccount`（§2.8）。带有效 token 时 `bankAccount` 返回完整账号并写敏感访问日志；否则该字段为 null。

### 3.36 API-REMITTANCE-ACCOUNT-UPDATE — PUT /shlx/remittance-accounts/{id}（finance:account:edit，需登录）

**请求头**：`X-Idempotency-Key` 必带。**请求参数（路径参数）**：`id`（string，必填）。

**请求体**：`RemittanceAccountWriteRequest`（§2.8，字段表见该节；UPDATE 时所有字段可选，未传=不修改）。

**响应 data**：`RemittanceAccount`（§2.8）。

### 3.37 API-REMITTANCE-LIST — GET /shlx/remittances（finance:remittance:view，需登录）

**依据**：TDD §4.9 `remittance_record`、§4.13 `remittance_record.status`；PRD REQ-ADM-057；TDD §10 Q01。

**请求参数（查询参数）**（叠加 §1 的 `PageQuery`）

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 汇款单号/用户昵称/手机号模糊（设计建议） |
| `status` | string | 否 | `pending`/`pending_recheck`/`confirmed`/`rejected`（TDD §4.13） |
| `userId` | string | 否 | 用户 ID |
| `amountMin` / `amountMax` | Money | 否 | 汇款金额区间（设计建议） |
| `submittedAtFrom` / `submittedAtTo` | string(date-time) | 否 | 提交时间区间 |
| `remitTimeFrom` / `remitTimeTo` | string(date-time) | 否 | 汇款时间区间（设计建议） |
| `recheckRequired` | boolean | 否 | 是否需复核 |
| `overdue` | boolean | 否 | 是否 SLA 超时（设计建议；对应 `sla_due_at`） |

**`sortBy` 可选值**（设计建议）：`submittedAt`（默认）、`remitTime`、`amount`、`reviewedAt`。

**响应 data**：`TableDataInfo`；`rows[]` 为 `RemittanceRecordListItem`（§2.8），`total` 为总条数。

### 3.38 API-REMITTANCE-GET — GET /shlx/remittances/{id}（finance:remittance:view，需登录）

**请求参数（路径参数）**：`id`（string，必填，汇款单 ID）。

**响应 data**：`RemittanceRecordDetail`（§2.8，字段表见该节）。凭证文件预览走 `/shlx/files/{id}/preview` 的水印与敏感访问控制（TDD §3.3）。

### 3.39 API-REMITTANCE-REVIEW — POST /shlx/remittances/{id}/review（finance:remittance:review，需登录）

**请求头**：`X-Idempotency-Key` 必带；按 TDD §5.1 敏感操作带 `X-Sensitive-Token`。**请求参数（路径参数）**：`id`（string，必填，汇款单 ID）。

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `action` | string | 是 | `APPROVE` / `REJECT`（TDD §5.3 `action` 口径） |
| `rejectReason` | string | 条件 | `action=REJECT` 时必填，≤255（TDD `reject_reason`；PRD REQ-ADM-057 驳回原因必填） |
| `remark` | string | 否 | 审核备注，≤255（TDD `remittance_review_log.remark`） |

**响应 data**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 汇款单 ID |
| `status` | string | 是 | 通过→`pending_recheck`（金额≥5 万）或 `confirmed`；驳回→`rejected`（TDD §4.13、Q01） |
| `recheckRequired` | boolean | 是 | 是否进入复核（`recheck_required`） |
| `reviewRound` | integer | 是 | 审核轮次（`review_round`） |

单笔达到 5 万元进入待复核（Q01、BDD SC-036）；驳回原因回写 App 并站内信（REQ-ADM-057）。

### 3.40 API-REMITTANCE-RECHECK — POST /shlx/remittances/{id}/recheck（finance:remittance:recheck，需登录）

**请求头**：`X-Idempotency-Key` 必带；敏感操作带 `X-Sensitive-Token`。**请求参数（路径参数）**：`id`（string，必填，汇款单 ID）。

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `action` | string | 是 | `APPROVE` / `REJECT` |
| `rejectReason` | string | 条件 | `action=REJECT` 时必填，≤255 |
| `remark` | string | 否 | 复核备注，≤255 |

**响应 data**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 汇款单 ID |
| `status` | string | 是 | `confirmed` / `rejected` |
| `reviewedAt` | string(date-time) | 是 | 复核时间 |

仅 `pending_recheck` 可复核；复核人不得与初审人相同（TDD §10 Q01、BDD SC-036）。

### 3.41 API-REMITTANCE-STATISTICS-GET — GET /shlx/remittances/statistics（finance:remittance:view，需登录）

**依据**：TDD §5.2「GET /remittances/statistics 汇款统计」；PRD REQ-ADM-058；BDD SC-076。

**请求参数（查询参数）**

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `dateFrom` | string(date) | 是 | 起始日（Asia/Shanghai，含当天） |
| `dateTo` | string(date) | 是 | 结束日（含当天） |
| `currency` | string | 否 | 币种，默认 CNY（设计建议） |

**响应 data**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `dateFrom` | string(date) | 是 | 起始日 |
| `dateTo` | string(date) | 是 | 结束日 |
| `items` | RemittanceDailyStat[] | 是 | 按日统计，字段见 §2.8 |
| `totals` | RemittanceStatisticsTotals | 是 | 区间合计（同 §2.8） |
| `generatedAt` | string(date-time) | 是 | 聚合时间 |

含提交笔数与金额、通过笔数与金额、驳回率、平均审核时长（REQ-ADM-058）；导出需审批、水印且下载链接 24 小时有效（BDD SC-076）。

### 3.42 API-REMITTANCE-ACCOUNT-APP-CONFIG-GET — GET /shlx/remittance-accounts/app-config（公开，无需登录）

**依据**：API-001 `x-extension`（SC-047）；TDD §10 Q03；API-002-app 的 `RemittanceOverview` 字段命名。无权限码、无需登录（`security: []`）。

**请求参数**：无（无查询参数、无请求体）。

**响应 data**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `enabled` | boolean | 是 | 是否可展示汇款入口；无启用默认账户时整个接口返回 40401（operation description、Q03） |
| `account` | object｜null | 是 | 启用且默认的账户（`status=active AND is_default=1`；Q03） |
| `account.accountName` | string | 是 | 收款主体（`payee_name`） |
| `account.bankName` | string | 是 | 开户行（`bank_name`） |
| `account.accountNoMasked` | string | 是 | 掩码账号（`bank_account_mask`） |
| `account.currency` | string | 是 | 币种 |
| `account.note` | string｜null | 否 | 汇款备注要求（`remark_required`） |

无启用默认账户时按 TDD §5.4 返回 40401，App 隐藏汇款入口（BDD SC-047）。字段与 API-002-app `RemittanceOverview` 对齐，不泄露完整账号。

## 4. 覆盖清单（42/42）

| 节 | x-api-id |
|---|---|
| 3.1 | `API-GOODS-LIST` |
| 3.2 | `API-GOODS-CREATE` |
| 3.3 | `API-GOODS-GET` |
| 3.4 | `API-GOODS-UPDATE` |
| 3.5 | `API-GOODS-DELETE` |
| 3.6 | `API-GOODS-PUBLISH` |
| 3.7 | `API-GOODS-OFFLINE` |
| 3.8 | `API-GOODS-SORT` |
| 3.9 | `API-ORDER-LIST` |
| 3.10 | `API-ORDER-GET` |
| 3.11 | `API-ORDER-SHIP` |
| 3.12 | `API-ORDER-CLOSE` |
| 3.13 | `API-ORDER-REMARK` |
| 3.14 | `API-AFTER-SALE-LIST` |
| 3.15 | `API-AFTER-SALE-CREATE` |
| 3.16 | `API-AFTER-SALE-GET` |
| 3.17 | `API-AFTER-SALE-UPDATE` |
| 3.18 | `API-ORDER-RECONCILIATION-GET` |
| 3.19 | `API-COUPON-TEMPLATE-LIST` |
| 3.20 | `API-COUPON-TEMPLATE-CREATE` |
| 3.21 | `API-COUPON-TEMPLATE-GET` |
| 3.22 | `API-COUPON-TEMPLATE-UPDATE` |
| 3.23 | `API-COUPON-TEMPLATE-PUBLISH` |
| 3.24 | `API-COUPON-TEMPLATE-STOP` |
| 3.25 | `API-COUPON-GRANT` |
| 3.26 | `API-COUPON-REVOKE` |
| 3.27 | `API-POINTS-RULE-GET` |
| 3.28 | `API-POINTS-RULE-UPDATE` |
| 3.29 | `API-POINTS-LEDGER-LIST` |
| 3.30 | `API-POINTS-ADJUSTMENT-CREATE` |
| 3.31 | `API-POINTS-ADJUSTMENT-LIST` |
| 3.32 | `API-POINTS-ADJUSTMENT-DECISION` |
| 3.33 | `API-REMITTANCE-ACCOUNT-LIST` |
| 3.34 | `API-REMITTANCE-ACCOUNT-CREATE` |
| 3.35 | `API-REMITTANCE-ACCOUNT-GET` |
| 3.36 | `API-REMITTANCE-ACCOUNT-UPDATE` |
| 3.37 | `API-REMITTANCE-LIST` |
| 3.38 | `API-REMITTANCE-GET` |
| 3.39 | `API-REMITTANCE-REVIEW` |
| 3.40 | `API-REMITTANCE-RECHECK` |
| 3.41 | `API-REMITTANCE-STATISTICS-GET` |
| 3.42 | `API-REMITTANCE-ACCOUNT-APP-CONFIG-GET` |

## 5. 遗留问题与待确认（均为设计建议，不阻塞本批）

- **枚举缺口**：TDD §4.13 未给 `goods.delivery_type`、`coupon_template.valid_type` / `applicable_scope` / `acquire_channel`、`points_rule.rule_type`（及 `status`）、`points_adjustment.status`、`remittance_account.status` 的取值。本文用候选编码并标「设计建议」；落库前需确认，未当作冻结事实。
- **汇款单号**：PRD REQ-ADM-057 列表写「汇款单号」，但 TDD §4.9 `remittance_record` 无 `record_no` 列。本文用 `id`（string）作为汇款单号，需确认是否补业务编号。
- **售后处理记录**：PRD REQ-ADM-049 要「处理记录」，TDD §4.8 `after_sale_ticket` 无处理记录子表。RF-16 已裁决：`API-AFTER-SALE-GET` 返回 `records`（见 §2.4）；物理 `after_sale_record` 子表列入 1.2.0 DATA 增补（RF-ADDENDUM A-04），落库前由 `sys_oper_log` 聚合。
- **设计建议的包装/限额**：列表 `total` 分页外层沿用 API-001 `TableDataInfo`；部分筛选参数、`sortBy` 可选值、`itemCount`/`slaOverdue`/`approvalRequired` 等计算字段、每批 `recipients` 数量上限、`deliveryPayload` 结构与 `validType` 等候选编码均为设计建议。
- **x-extension**：`API-GOODS-DELETE` 与 `API-REMITTANCE-ACCOUNT-APP-CONFIG-GET` 在 API-001 中为 `x-extension: true`（非 TDD §5.2 原文行）。后者字段命名对齐 API-002-app `RemittanceOverview`（`accountName`/`bankName`/`accountNoMasked`/`note`），并加 `currency`。
- **未确认**：本批不改 `API-001.yaml`（1.0.0 冻结基线），未新增 canonical schema；并入需 CR-002。TDD §4.1 称所有表有 `created_at/updated_at`，个别表行未列 `updated_at`，本文按通用约定补为可选。

## 6. 自检

`PYTHONPATH=/tmp/slx-api-validation python3 scripts/ai-gates/check_api_field_supplements.py`：本文件 42 个 `### N.M API-...` 标题，`x-api-id` 全部存在于 API-001.yaml，无重复；覆盖数 42。

