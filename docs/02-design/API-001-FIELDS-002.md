---
project_id: shanliuxue
doc_id: API-001-FIELDS-002
doc_type: API-FIELDS
spec_version: 1.2.0
status: 已批准
owner: 架构
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-18 | 第二批字段级契约增补：用户 5 + 系统管理 31 + 认证审核 10 = 46 个 operation（含 3 个 API-001 x-extension 候选）；未改冻结 API-001 原文，待 CR-002 并入
  - 1.2.0 | 2026-12-23 | 随 API-001 1.2.0（CR 授权）：审计日志物理表统一为 `sys_oper_log`（§2.20/§2.9/§2.10 等，依据 DDL-REVIEW-001 R-07、DATA-001-DDL-002 §5.2），修正 logId/createdAt/success/operatorName/ip 等来源列；RF-06 采纳证件有效期与导出 rejected/progressPercent（§2.27/§2.29/§2.23/§6.8）；导出申请/下载权限改制说明。
---

# API-001 字段级契约增补 002：用户、系统管理与认证审核

> 配合 [API-001.yaml](API-001.yaml) 1.0.0 使用的字段级补充草案。冻结基线原文未改；待 [CR-002](../00-governance/CR-REG-001.md) 批准后并入 API-001 下一版。本文状态为「草稿」，不是冻结事实。
>
> 覆盖 **46/282** 个 operation：用户管理 5 + 系统管理 31 + 认证审核 10。其中 `API-USER-CANCELLATION-LIST`、`API-SYS-EXPORT-TASK-CREATE`、`API-SYS-DICT-ITEM-CREATE` 是 API-001 已标 `x-extension` 的候选。Auth/Dashboard 的 9 个 operation 见 [API-001-FIELDS-001.md](API-001-FIELDS-001.md)，本文件不重复、不修改。

## 1. 通用约定（本批）

- **引用简称**：TDD = [《闪留学运营管理端技术方案与开发规格 TDD V1.1》](../../闪留学运营管理端技术方案与开发规格_TDD_V1.1.md) §4 / §5.2；PRD = [PRD-002-admin.md](../01-requirements/PRD-002-admin.md) 的 REQ-ADM-###；DATA-001 = [DATA-001.md](DATA-001.md)。带「设计建议」的字段是补齐提案，不是冻结口径。
- **响应包络**：非列表 operation 用 API-001 的 `R<T>` `{code,msg,data}`；列表用 `TableDataInfo` `{code,msg,rows,total}`（无 `data` 层）。下文列表的「响应 data 字段」指 `rows[]` 的元素；`total` 是总条数；包络与错误体不重复列（见 API-001 `R`、`TableDataInfo`、`ErrorResponse`）。
- **必填列**：请求表的「必填」= 调用方必须提交；响应表的「必填」= 该键必有。`T\|null` 可返回 null，非必填字段可缺省；未列字段不要依赖。
- **ID / 时间 / 金额**：ID 一律 string（底层 BIGINT 不直接出 number）；时间用带时区的 ISO 8601 date-time 字符串；仅日期用 `YYYY-MM-DD`。金额（本批 `UserOrderItem` / `UserRemittanceItem` 内）为 number、按字段说明币种、最多 2 位小数（TDD §4.1 `DECIMAL(12,2)`）；积分 integer；比率用 0–100 的 number。
- **分页 / 排序**：所有 `-LIST` operation 沿用 API-001 `PageQuery`：`page`（≥1，默认 1）、`pageSize`（1–100，默认 20）、`sortBy`、`sortOrder`（asc / desc）；各 op 另列筛选。未列 `sortBy` 允许值时，建议只接受 `createdAt`（默认倒序，设计建议）；不在白名单的 `sortBy` 返回参数错误（设计建议）。
- **请求头**：所有 operation 均需登录并校验标题括号内的权限：`Authorization: Bearer <accessToken>`（`x-login-required=true`）。状态变更类写接口必带 `X-Idempotency-Key`（TDD §5.1）；`X-Request-Id` 可选；查看 S2–S4 明文 / 影像是敏感访问，须带由 `/auth/otp/verify` 取得的 `X-Sensitive-Token`（DATA-001 §6.1），未授权只回掩码或返回 40103（SC-002）。
- **敏感与日志**：列表默认脱敏（NFR-007）；`beforeJson` / `afterJson` / `diffJson` / `queryJson` / `fieldsJson` 写入 / 回显前必须脱敏（DATA-001 §6.1）。操作日志、登录日志、敏感访问日志不提供改 / 删接口（REQ-ADM-077、DATA-001 §6.2）。
- **枚举**：优先引用 TDD §4.13 的实际枚举；`sys_*` 的 `status` / `action` 等 TDD 未给枚举的，本文件在字段说明中标「设计建议」，并汇总到 §9，不当作已冻结。
- **OTP scene**：本批敏感查看的 OTP scene 名（`user_detail_sensitive`、`student_cert_detail`、`teacher_cert_detail`）为设计建议；`/auth/otp/verify` 的 scene 取值仍待敏感操作契约登记。

## 2. 共享对象

> 本节每个对象对应「响应 data 字段表」。表格的「必填」= 响应中的键必有；`string\|null` 表示可为 null。列表 `rows[]` 使用所指对象。

### 2.1 UserListItem（API-USER-LIST 的 rows[]）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId` | string | 是 | `app_user.id`，对外字符串 |
| `nickname` | string | 是 | `app_user.nickname`，≤50 |
| `avatarUrl` | string\|null | 否 | `app_user.avatar_file_id` 的访问 URL；签名 URL 为设计建议 |
| `phoneMasked` | string\|null | 否 | `app_user.phone_mask`；列表只回掩码（REQ-ADM-003、NFR-007、SC-002） |
| `identity` | string | 是 | `app_user.identity`：`high_school` / `college` / `international` / `working` / `other` / `educator`（TDD §4.13） |
| `certStatus` | string | 是 | `app_user.cert_status`：`pending` / `approved` / `rejected`（TDD §4.13） |
| `pointsBalance` | integer | 是 | `app_user.points_balance` 可用积分 |
| `registerChannel` | string\|null | 否 | `app_user.register_channel`，≤50；注册渠道筛选依据（REQ-ADM-003） |
| `status` | string | 是 | `app_user.status`：`normal` / `muted` / `banned`（TDD §4.13） |
| `mutedUntil` | string(date-time)\|null | 否 | `app_user.muted_until`；仅禁言时有值 |
| `bannedUntil` | string(date-time)\|null | 否 | `app_user.banned_until`；`status=banned` 且为 null 表示永久封禁（设计建议） |
| `lastLoginAt` | string(date-time)\|null | 否 | `app_user.last_login_at` |
| `createdAt` | string(date-time) | 是 | `app_user.created_at` 注册时间（REQ-ADM-003） |

### 2.2 UserProfile（用户详情 360 的基本资料，app_user 主字段）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId` | string | 是 | `app_user.id` |
| `nickname` | string | 是 | `app_user.nickname`，≤50 |
| `avatarUrl` | string\|null | 否 | `app_user.avatar_file_id` 的访问 URL（设计建议） |
| `phoneMasked` | string\|null | 否 | `app_user.phone_mask` |
| `phone` | string\|null | 否 | 完整手机号；仅有效 `X-Sensitive-Token`（scene 设计建议 `user_detail_sensitive`）时返回，否则缺省或 40103（SC-002、DATA-001 §6.1） |
| `email` | string\|null | 否 | `app_user.email`，≤100；按 S2 敏感处理，授权后返回（设计建议） |
| `signature` | string\|null | 否 | `app_user.signature`，≤255 |
| `identity` | string | 是 | TDD §4.13 六值（同 §2.1 `identity`） |
| `status` | string | 是 | `app_user.status`：`normal` / `muted` / `banned` |
| `certStatus` | string | 是 | `pending` / `approved` / `rejected`（TDD §4.13） |
| `pointsBalance` | integer | 是 | `app_user.points_balance` |
| `pointsFrozen` | integer | 是 | `app_user.points_frozen` 冻结积分 |
| `aiQuotaTotal` | integer | 是 | `app_user.ai_quota_total` |
| `aiQuotaUsed` | integer | 是 | `app_user.ai_quota_used` |
| `paymentPasswordSet` | boolean | 是 | `app_user.payment_password_set` |
| `recommendSwitch` | boolean | 是 | `app_user.recommend_switch` |
| `registerChannel` | string\|null | 否 | `app_user.register_channel`，≤50 |
| `mutedUntil` | string(date-time)\|null | 否 | `app_user.muted_until` |
| `bannedUntil` | string(date-time)\|null | 否 | `app_user.banned_until` |
| `lastLoginAt` | string(date-time)\|null | 否 | `app_user.last_login_at` |
| `deletionStatus` | string\|null | 否 | `app_user.deletion_status`（TDD 未枚举，原值） |
| `deletionApplyAt` | string(date-time)\|null | 否 | `app_user.deletion_apply_at` |
| `deletionEffectiveAt` | string(date-time)\|null | 否 | `app_user.deletion_effective_at` |
| `createdAt` | string(date-time) | 是 | `app_user.created_at` |
| `updatedAt` | string(date-time) | 是 | `app_user.updated_at` |

### 2.3 IdentityHistoryItem（设计建议；PRD 要求、TDD 无对应表）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `changedAt` | string(date-time) | 是 | 身份切换时间（设计建议） |
| `fromIdentity` | string\|null | 否 | 切换前身份（TDD §4.13 六值） |
| `toIdentity` | string | 是 | 切换后身份（TDD §4.13 六值） |
| `source` | string\|null | 否 | 切换来源（设计建议；不造枚举） |
| `operatorId` | string\|null | 否 | 后台操作人 ID（设计建议） |

### 2.4 UserAppointmentItem（用户详情 360 的预约记录摘要）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `appointmentId` | string | 是 | `appointment.id` |
| `teacherId` | string | 是 | `appointment.teacher_id` |
| `teacherName` | string\|null | 否 | 教师姓名（设计建议派生） |
| `expectedTime` | string(date-time)\|null | 否 | `appointment.expected_time` |
| `status` | string | 是 | `appointment.status`：`pending` / `accepted` / `completed` / `rejected` / `cancelled` / `closed`（TDD §4.13） |
| `submittedAt` | string(date-time) | 是 | `appointment.submitted_at` |
| `source` | string\|null | 否 | `appointment.source`（TDD 未枚举，原值） |

### 2.5 UserOrderItem（用户详情 360 的订单记录摘要）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `orderId` | string | 是 | `order.id` |
| `orderNo` | string | 是 | `order.order_no`，≤32 |
| `goodsName` | string\|null | 否 | 商品名（`order_item.goods_name`；多商品取首件，设计建议） |
| `payableAmount` | number | 是 | `order.payable_amount`；人民币元，2 位小数 |
| `paidAmount` | number | 是 | `order.paid_amount`；人民币元，2 位小数 |
| `pointsAmount` | integer | 是 | `order.points_amount` |
| `payChannel` | string\|null | 否 | `wechat` / `alipay` / `points`（TDD §4.13 `order.pay_channel`） |
| `status` | string | 是 | TDD §4.13 `order.status` 六值 |
| `createdAt` | string(date-time) | 是 | `order.created_at` |

### 2.6 UserPointsLedgerItem（用户详情 360 的积分流水摘要）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `ledgerId` | string | 是 | `points_ledger.id` |
| `changeType` | string | 是 | `sign_in` / `task` / `exchange` / `adjust` / `freeze` / `unfreeze`（TDD §4.13） |
| `changeAmount` | integer | 是 | `points_ledger.change_amount`，可为负 |
| `balanceAfter` | integer | 是 | `points_ledger.balance_after` |
| `bizType` | string\|null | 否 | `points_ledger.biz_type` |
| `bizId` | string\|null | 否 | `points_ledger.biz_id` |
| `remark` | string\|null | 否 | `points_ledger.remark`，≤255 |
| `createdAt` | string(date-time) | 是 | `points_ledger.created_at` |

### 2.7 UserRemittanceItem（用户详情 360 的汇款记录摘要）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `remittanceId` | string | 是 | `remittance_record.id` |
| `amount` | number | 是 | `remittance_record.amount`；由 `currency` 标币种，最多 2 位小数 |
| `currency` | string | 是 | `remittance_record.currency`，≤10 |
| `status` | string | 是 | `pending` / `pending_recheck` / `confirmed` / `rejected`（TDD §4.13） |
| `submittedAt` | string(date-time) | 是 | `remittance_record.submitted_at` |

### 2.8 LoginDeviceItem（最近登录设备）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `ip` | string\|null | 否 | 最近登录日志 `sys_login_log.ip` |
| `userAgent` | string\|null | 否 | `sys_login_log.user_agent`（设备 / UA） |
| `loginAt` | string(date-time) | 是 | 最近成功登录的 `created_at` |
| `success` | boolean | 是 | 是否登录成功；由 `result` 适配（设计建议） |

### 2.9 UserDetail360（API-USER-GET 响应 data）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `profile` | UserProfile | 是 | 基本资料，见 §2.2 |
| `identityHistory` | IdentityHistoryItem[] | 是 | 身份切换记录（REQ-ADM-004；TDD 无表，字段见 §2.3，设计建议） |
| `studentCertifications` | StudentCertListItem[] | 是 | 学生实名认证记录（§2.26）；无记录为 [] |
| `teacherCertifications` | TeacherCertListItem[] | 是 | 教师入驻认证记录（§2.28）；无记录为 [] |
| `teacherProfile` | TeacherProfileSnapshot\|null | 否 | 当前教师对外资料（§2.30）；非教师为 null |
| `appointments` | UserAppointmentItem[] | 是 | 预约记录（§2.4） |
| `orders` | UserOrderItem[] | 是 | 订单记录（§2.5） |
| `pointsLedger` | UserPointsLedgerItem[] | 是 | 积分流水（§2.6） |
| `remittances` | UserRemittanceItem[] | 是 | 汇款记录（§2.7） |
| `collectionCount` | integer | 是 | 收藏数量（REQ-ADM-004；TDD 无表，派生字段为设计建议） |
| `schoolSelectionCount` | integer | 是 | 选校数量（REQ-ADM-004；设计建议，同前） |
| `followingCount` | integer | 是 | 关注数（REQ-ADM-004；设计建议） |
| `followerCount` | integer | 是 | 粉丝数（REQ-ADM-004；设计建议） |
| `recentLogin` | LoginDeviceItem\|null | 否 | 最近登录设备（§2.8；可由 `sys_login_log` 派生） |
| `recentOperationLogs` | AuditLogItem[] | 是 | 最近后台操作记录（§2.20）；无记录为 [] |
| `generatedAt` | string(date-time) | 是 | 聚合时间（设计建议） |

### 2.10 UserLogItem（API-USER-LOGS-LIST 的 rows[]；状态日志 + 操作日志合并视图）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `logId` | string | 是 | 日志主键（`user_status_log.id` 或 `sys_oper_log.oper_id`；1.2.0 物理表修正，见 §2.20） |
| `logType` | string | 是 | `status_change`（用户状态变更） / `admin_operation`（后台操作）；设计建议（TDD 无统一日志表） |
| `action` | string | 是 | 动作编码（TDD `action` VARCHAR(16)） |
| `reason` | string\|null | 否 | 状态变更理由 `user_status_log.reason`，≤255 |
| `fromStatus` | string\|null | 否 | 变更前状态（设计建议，TDD `user_status_log` 无此列） |
| `toStatus` | string\|null | 否 | 变更后状态（设计建议，同上） |
| `startAt` | string(date-time)\|null | 否 | `user_status_log.start_at` |
| `endAt` | string(date-time)\|null | 否 | `user_status_log.end_at` |
| `operatorId` | string | 是 | `operator_id` |
| `operatorName` | string\|null | 否 | `operator_name`（操作日志有；状态日志为派生设计建议） |
| `module` | string\|null | 否 | 操作日志 `module` |
| `bizType` | string\|null | 否 | 操作日志 `biz_type` |
| `bizId` | string\|null | 否 | 操作日志 `biz_id` |
| `permissionCode` | string\|null | 否 | 操作日志 `permission_code` |
| `requestId` | string\|null | 否 | 操作日志 `request_id`，≤64 |
| `ip` | string\|null | 否 | 操作日志或登录日志 IP |
| `userAgent` | string\|null | 否 | 操作日志 `user_agent` |
| `beforeJson` | object\|null | 否 | 脱敏后的变更前 JSON |
| `afterJson` | object\|null | 否 | 脱敏后的变更后 JSON |
| `diffJson` | object\|null | 否 | 脱敏后的 diff JSON |
| `success` | boolean\|null | 否 | 操作结果，由 `sys_oper_log.status` 适配（0=成功、1=异常；R-08，旧稿 `result` 列未采纳） |
| `errorMsg` | string\|null | 否 | `sys_oper_log.error_msg` |
| `durationMs` | integer\|null | 否 | `sys_oper_log.duration_ms` |
| `createdAt` | string(date-time) | 是 | 日志时间 |

### 2.11 CancellationItem（API-USER-CANCELLATION-LIST 的 rows[]）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId` | string | 是 | `app_user.id` |
| `nickname` | string | 是 | `app_user.nickname` |
| `phoneMasked` | string\|null | 否 | `app_user.phone_mask` |
| `deletionStatus` | string | 是 | `app_user.deletion_status`；设计建议取值 `pending` / `completed` / `cancelled`（TDD 未枚举） |
| `appliedAt` | string(date-time)\|null | 否 | `app_user.deletion_apply_at` 申请时间 |
| `effectiveAt` | string(date-time)\|null | 否 | `app_user.deletion_effective_at` 生效时间 |
| `coolingRemainingDays` | integer | 是 | 冷静期剩余天数；按 `max(0, ceil((effectiveAt-now)/86400))` 计算（REQ-ADM-006；算法为设计建议） |
| `createdAt` | string(date-time) | 是 | `app_user.created_at` 注册时间 |

### 2.12 RoleBrief（角色引用）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `roleId` | string | 是 | `sys_role.id` |
| `roleCode` | string | 是 | `sys_role.code`，≤50 |
| `roleName` | string | 是 | `sys_role.name`，≤50 |

### 2.13 SysUserItem（API-SYS-USER-LIST 的 rows[]）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId` | string | 是 | `sys_admin_user.id`（物理 `sys_user.user_id`） |
| `username` | string | 是 | 账号，≤50；`sys_admin_user.username`，全局唯一 |
| `realName` | string | 是 | 姓名，≤50 |
| `phoneMasked` | string\|null | 否 | 手机号掩码 `phone_mask` |
| `email` | string\|null | 否 | 邮箱，≤100 |
| `status` | string | 是 | 账号状态；`sys_admin_user.status`；TDD 未枚举 → 设计建议 `enabled` / `disabled` |
| `mfaEnabled` | boolean | 是 | `mfa_enabled`，是否开启二次验证 |
| `roles` | RoleBrief[] | 是 | 绑定角色（§2.12）；无角色为 [] |
| `lastLoginAt` | string(date-time)\|null | 否 | `last_login_at` |
| `createdAt` | string(date-time) | 是 | `created_at` |
| `updatedAt` | string(date-time) | 是 | `updated_at` |

### 2.14 SysUserDetail（详情 / 创建 / 更新响应）

在 §2.13 `SysUserItem` 的全部字段上增加：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `roleIds` | string[] | 是 | 绑定角色 ID 列表，与 `roles` 一致 |
| `sessionVersion` | integer | 是 | `session_version`；停用后自增加一（SC-046） |
| `phone` | string\|null | 否 | 完整手机号；仅有效 `X-Sensitive-Token` 时返回（设计建议） |

### 2.15 RoleItem（API-SYS-ROLE-LIST 的 rows[]）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `roleId` | string | 是 | `sys_role.id` |
| `roleCode` | string | 是 | `sys_role.code`，≤50，唯一（物理 `role_key`，DATA-001 §4.1） |
| `roleName` | string | 是 | `sys_role.name`，≤50（物理 `role_name`） |
| `description` | string\|null | 否 | `sys_role.description`，≤255（物理 `remark`） |
| `dataScope` | string | 是 | `ALL` / `CONTENT` / `FINANCE` / `ASSIGNED` / `SELF`（DATA-001 §4.1 业务五档） |
| `isBuiltin` | boolean | 是 | `is_builtin`；内置角色不可删除（REQ-ADM-075） |
| `status` | string | 是 | `sys_role.status`；TDD 未枚举 → 设计建议 `enabled` / `disabled` |
| `permissionCount` | integer | 否 | 权限点数量（派生，设计建议） |
| `userCount` | integer | 否 | 使用该角色的账号数（派生，设计建议） |
| `createdAt` | string(date-time) | 是 | `created_at` |
| `updatedAt` | string(date-time) | 是 | `updated_at` |

### 2.16 RoleDetail（API-SYS-ROLE-GET / CREATE / UPDATE 响应）

在 §2.15 `RoleItem` 全部字段上增加：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `permissionCodes` | string[] | 是 | 该角色全部权限码，去重；`sys_role_permission.permission_code` 或 `sys_role_menu`→`sys_menu.perms`（≤80） |

### 2.17 PermissionNode（API-SYS-PERMISSION-LIST 的 rows[] / children）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `permissionCode` | string | 是 | `sys_permission.code`，≤80 |
| `name` | string | 是 | `sys_permission.name`，≤100 |
| `module` | string | 是 | `sys_permission.module`，≤50 |
| `type` | string | 是 | `sys_permission.type`，≤16；PRD-075 说权限点覆盖菜单 / 按钮 / 接口；设计建议枚举 `menu` / `button` / `api` |
| `parentCode` | string\|null | 否 | `parent_code`；根节点为 null |
| `sort` | integer | 是 | `sort` 排序值 |
| `children` | PermissionNode[] | 是 | 子节点；无子节点为 [] |

### 2.18 DictTypeItem（API-SYS-DICT-LIST / CREATE / UPDATE 的响应对象）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `dictId` | string | 是 | `sys_dict.id` |
| `code` | string | 是 | `sys_dict.code`，≤50，唯一（物理 `dict_type`） |
| `name` | string | 是 | `sys_dict.name`，≤100（物理 `dict_name`） |
| `status` | string | 是 | `sys_dict.status`；TDD 未枚举 → 设计建议 `enabled` / `disabled` |
| `remark` | string\|null | 否 | 备注，≤255（模板可承载，设计建议） |
| `itemCount` | integer | 否 | 字典项数量（派生，设计建议） |
| `createdAt` | string(date-time) | 是 | `sys_dict.created_at` |
| `updatedAt` | string(date-time) | 是 | `sys_dict.updated_at` |

### 2.19 DictItemDetail（API-SYS-DICT-ITEM-* 响应）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `dictItemId` | string | 是 | `sys_dict_item.id` |
| `dictId` | string | 是 | 所属字典类型 ID |
| `dictCode` | string | 是 | 所属字典类型 code（派生，设计建议） |
| `dictName` | string\|null | 否 | 所属字典类型 name（派生，设计建议） |
| `itemKey` | string | 是 | `item_key`，≤50；同 dict 内唯一 |
| `itemValue` | string | 是 | `item_value`，≤100 |
| `sort` | integer | 是 | `sort` 排序值 |
| `status` | string | 是 | `sys_dict_item.status`；设计建议 `enabled` / `disabled`（TDD 未枚举） |
| `extJson` | object\|null | 否 | `ext_json` 扩展 JSON；不得含明文 PII |
| `createdAt` | string(date-time) | 是 | `created_at` |
| `updatedAt` | string(date-time) | 是 | `updated_at` |

### 2.20 AuditLogItem（API-SYS-AUDIT-LOG-LIST 的 rows[]；也被 §2.9 引用）

> **1.2.0 物理表修正（2026-12-23，依据 DDL-REVIEW-001 R-07 与 DATA-001-DDL-002 §5.2）**：TDD 旧名 `sys_operation_log` 对应物理模板表 **`sys_oper_log`**（REUSE_TEMPLATE_EXTEND，不新建表）。下表来源列名已按模板真实列与 R-07 采纳的 12 个扩列修正；`success` 由 `status` 映射（**0=成功、1=异常**，R-08：`sys_oper_log.status int(1)` 保持模板语义，不沿用 TDD 未落地的 `result` 列）。

| 字段 | 类型 | 必填 | 说明（物理列 `sys_oper_log`） |
|---|---|---|---|
| `logId` | string | 是 | `oper_id`（模板主键，即 TDD `id`） |
| `operatorId` | string\|null | 否 | `operator_id`（R-07 新增扩列；模板另有 `oper_id` 主键，勿混淆） |
| `operatorName` | string | 是 | `oper_name`（模板列，即 TDD `operator_name`） |
| `module` | string\|null | 否 | `module`（R-07 新增扩列；评审前不用模板 `title` 替代） |
| `action` | string\|null | 否 | `action`（R-07 新增扩列；不用 `business_type` 替代） |
| `bizType` | string\|null | 否 | `biz_type`（R-07 新增扩列） |
| `bizId` | string\|null | 否 | `biz_id`（R-07 新增扩列） |
| `permissionCode` | string\|null | 否 | `permission_code`（R-07 新增扩列） |
| `requestMethod` | string\|null | 否 | `request_method`（模板列） |
| `requestPath` | string\|null | 否 | `oper_url`（模板列，即 TDD `request_path`） |
| `requestId` | string\|null | 否 | `request_id`（R-07 新增扩列），≤64 |
| `beforeJson` | object\|null | 否 | `before_json`（R-07 新增扩列；脱敏后的变更前，DATA-001 §6.1） |
| `afterJson` | object\|null | 否 | `after_json`（R-07 新增扩列；脱敏后的变更后） |
| `diffJson` | object\|null | 否 | `diff_json`（R-07 新增扩列；脱敏后的 diff） |
| `ip` | string\|null | 否 | `oper_ip`（模板列，即 TDD `ip`），≤45 |
| `userAgent` | string\|null | 否 | `user_agent`（R-07 新增扩列），≤255 |
| `success` | boolean | 是 | 由 `status` 适配：`status=0`（正常）→ `true`，`status=1`（异常）→ `false`（R-08；旧稿 `result` 列未采纳，TDD `result` 0/1 方向与登录日志一致） |
| `errorMsg` | string\|null | 否 | `error_msg`（模板列），≤500 |
| `durationMs` | integer\|null | 否 | `duration_ms`（R-07 新增扩列） |
| `createdAt` | string(date-time) | 是 | `oper_time`（模板列，即 TDD `created_at`；索引 `idx_sys_oper_log_ot` 承接） |

### 2.21 LoginLogItem（API-SYS-LOGIN-LOG-LIST 的 rows[]）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `logId` | string | 是 | `sys_login_log.id` |
| `username` | string | 是 | `username` |
| `userId` | string\|null | 否 | `user_id`；账号可能已不存在 |
| `ip` | string\|null | 否 | `ip` |
| `userAgent` | string\|null | 否 | `user_agent` |
| `success` | boolean | 是 | 是否登录成功；`sys_login_log.result` 经 DATA-001 §4.2 模板 0 成功 / 1 失败适配后还原为布尔（布尔方向为设计建议） |
| `failReason` | string\|null | 否 | `fail_reason`，≤100 |
| `createdAt` | string(date-time) | 是 | `created_at` |

### 2.22 SensitiveAccessLogItem（API-SYS-SENSITIVE-ACCESS-LOG-LIST 的 rows[]）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `logId` | string | 是 | `sys_sensitive_access_log.id` |
| `operatorId` | string | 是 | `operator_id` |
| `operatorName` | string\|null | 否 | 操作人姓名（派生，设计建议） |
| `scene` | string | 是 | `scene`，≤40 |
| `bizType` | string\|null | 否 | `biz_type` |
| `bizId` | string\|null | 否 | `biz_id` |
| `fields` | string | 是 | `fields`，≤255；字段名清单，不返回明文字段值 |
| `reason` | string\|null | 否 | `reason`，≤255 |
| `requestId` | string\|null | 否 | `request_id` |
| `ip` | string\|null | 否 | `ip` |
| `createdAt` | string(date-time) | 是 | `created_at` |

### 2.23 ExportTaskItem（API-SYS-EXPORT-TASK-LIST 的 rows[]）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `taskId` | string | 是 | `sys_export_task.id` |
| `module` | string | 是 | `module`，≤50 |
| `queryJson` | object | 是 | `query_json`；查询条件（已脱敏） |
| `fieldsJson` | string[] | 是 | `fields_json` 的列名数组（数组化输出） |
| `status` | string | 是 | `pending_approval` / `queued` / `processing` / `success` / `failed` / `rejected` / `expired`（TDD §4.13；`rejected` 为 RF-06 1.2.0 采纳的审批驳回态，见 §6.8） |
| `totalRows` | integer | 是 | `total_rows` |
| `progressPercent` | integer\|null | 否 | 进度 0–100；RF-06 已采纳（2026-12-20 裁决），1.2.0 纳入 API；物理列 `progress_percent TINYINT` 随 DATA-001 1.2.0/DDL CR 落库（RF-ADDENDUM A-02）。落库前可由任务状态/已处理行数派生，但不得伪造精确值。 |
| `fileId` | string\|null | 否 | `file_id` |
| `fileName` | string\|null | 否 | `file_name`，≤200 |
| `expiresAt` | string(date-time)\|null | 否 | `expires_at` |
| `approverId` | string\|null | 否 | `approver_id` |
| `applicantId` | string | 是 | `applicant_id` |
| `applicantName` | string\|null | 否 | 申请人姓名（派生，设计建议） |
| `downloadCount` | integer | 是 | `download_count` |
| `remark` | string\|null | 否 | `remark`，≤255 |
| `createdAt` | string(date-time) | 是 | `created_at` |
| `finishedAt` | string(date-time)\|null | 否 | `finished_at` |

### 2.24 ApprovalItem（API-SYS-APPROVAL-LIST 的 rows[]）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `approvalId` | string | 是 | `sys_approval.id` |
| `bizType` | string | 是 | `biz_type`，≤32 |
| `bizId` | string | 是 | `biz_id` |
| `title` | string | 是 | `title`，≤200 |
| `applicantId` | string | 是 | `applicant_id` |
| `applicantName` | string\|null | 否 | 申请人姓名（派生，设计建议） |
| `approverRole` | string | 是 | `approver_role`，≤50 |
| `status` | string | 是 | `pending` / `approved` / `rejected`（TDD §4.13） |
| `payloadJson` | object | 是 | `payload_json` 申请详情（已脱敏） |
| `resultRemark` | string\|null | 否 | `result_remark`，≤500 |
| `approvedBy` | string\|null | 否 | `approved_by` |
| `approvedAt` | string(date-time)\|null | 否 | `approved_at` |
| `createdAt` | string(date-time) | 是 | `created_at` |

### 2.25 ParamItem（API-SYS-PARAM-GET 的 items[]）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `configId` | string | 是 | `sys_config.id` |
| `paramKey` | string | 是 | `config_key`，≤100；建议 `slx.*` 命名空间（DATA-001 §4.1） |
| `paramValue` | any | 是 | `config_value` JSON：number / string / boolean / object / array |
| `description` | string\|null | 否 | `description`，≤255 |
| `updatedBy` | string\|null | 否 | `updated_by` |
| `updatedAt` | string(date-time) | 是 | `updated_at` |

### 2.26 StudentCertListItem（API-STUDENT-CERT-LIST 的 rows[]）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `certId` | string | 是 | `student_certification.id` |
| `userId` | string | 是 | `user_id` |
| `userNickname` | string\|null | 否 | 用户昵称（派生 `app_user.nickname`） |
| `userAvatarUrl` | string\|null | 否 | 用户头像 URL（派生，设计建议） |
| `realNameMasked` | string\|null | 否 | 姓名掩码（由 `real_name` 派生；REQ-ADM-007 要求列表掩码） |
| `idNoMasked` | string\|null | 否 | `id_no_mask` |
| `status` | string | 是 | `pending` / `approved` / `rejected`（TDD §4.13） |
| `attemptNo` | integer | 是 | `attempt_no` 提交次数（REQ-ADM-007） |
| `submittedAt` | string(date-time) | 是 | `created_at`（提交时间） |
| `reviewedAt` | string(date-time)\|null | 否 | `reviewed_at` |
| `rejectCode` | string\|null | 否 | `reject_code`，≤50（驳回原因模板 code，来自字典） |
| `rejectReason` | string\|null | 否 | `reject_reason`，≤255 |
| `reviewerId` | string\|null | 否 | `reviewer_id` |

### 2.27 StudentCertDetail（API-STUDENT-CERT-GET 响应 data）

在 §2.26 `StudentCertListItem` 全部字段上增加：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `realName` | string\|null | 否 | 完整姓名（OCR 回填）；需 `X-Sensitive-Token`，未授权可缺省或 40103 |
| `idNo` | string\|null | 否 | 完整证件号；同上 |
| `idValidFrom` | string(date)\|null | 否 | 证件有效期起；RF-06 已采纳（2026-12-20 裁决），1.2.0 纳入 API；物理列 `id_valid_from DATE` 随 DATA-001 1.2.0/DDL CR 落库（当前 DDL 草案未含，见 RF-ADDENDUM A-01）。 |
| `idValidUntil` | string(date)\|null | 否 | 证件有效期止；RF-06 已采纳，物理列 `id_valid_until DATE` 随 DATA-001 1.2.0 落库。 |
| `idFrontFileId` | string\|null | 否 | 身份证正面文件 ID `id_front_file_id` |
| `idBackFileId` | string\|null | 否 | `id_back_file_id` |
| `idFrontUrl` | string\|null | 否 | 正面带水印签名 URL（5 分钟；DATA-001 §6.1；设计建议） |
| `idBackUrl` | string\|null | 否 | 反面带水印签名 URL（同上） |
| `ocrResultJson` | object\|null | 否 | `ocr_result_json`（OCR 回填结果，按敏感级） |
| `reviewerName` | string\|null | 否 | 审核人姓名（派生，设计建议） |

### 2.28 TeacherCertListItem（API-TEACHER-CERT-LIST 的 rows[]）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `certId` | string | 是 | `teacher_certification.id` |
| `userId` | string | 是 | `user_id` |
| `userNickname` | string\|null | 否 | 用户昵称（派生） |
| `userAvatarUrl` | string\|null | 否 | 用户头像 URL（派生，设计建议） |
| `realNameMasked` | string\|null | 否 | 姓名掩码（由 `real_name` 派生） |
| `idNoMasked` | string\|null | 否 | `id_no_mask` |
| `realnameStatus` | string | 是 | `realname_status`：`pending` / `approved` / `rejected`（TDD §4.13） |
| `educationStatus` | string | 是 | `education_status`：同上 |
| `school` | string\|null | 否 | `school`，≤100 |
| `degree` | string\|null | 否 | `degree`，≤50 |
| `issueDate` | string(date)\|null | 否 | `issue_date` 发证时间 |
| `attemptNo` | integer | 是 | `attempt_no` |
| `status` | string | 是 | 总体审核状态：`pending` / `approved` / `rejected` |
| `rejectCode` | string\|null | 否 | `reject_code`，≤50 |
| `rejectReason` | string\|null | 否 | `reject_reason`，≤255 |
| `submittedAt` | string(date-time) | 是 | `created_at` |
| `reviewedAt` | string(date-time)\|null | 否 | `reviewed_at` |
| `reviewerId` | string\|null | 否 | `reviewer_id` |

### 2.29 TeacherCertDetail（API-TEACHER-CERT-GET 响应 data）

在 §2.28 `TeacherCertListItem` 全部字段上增加：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `profile` | TeacherProfileSnapshot\|null | 否 | 教师对外资料，见 §2.30 |
| `realName` | string\|null | 否 | 完整姓名；需 `X-Sensitive-Token`，未授权可缺省或 40103 |
| `idNo` | string\|null | 否 | 完整证件号；同上 |
| `idValidFrom` | string(date)\|null | 否 | 证件有效期起；RF-06 已采纳，1.2.0 纳入 API；物理列 `id_valid_from DATE` 随 DATA-001 1.2.0 落库（RF-ADDENDUM A-01）。 |
| `idValidUntil` | string(date)\|null | 否 | 证件有效期止；RF-06 已采纳，物理列 `id_valid_until DATE` 随 DATA-001 1.2.0 落库。 |
| `idFrontFileId` | string\|null | 否 | 身份证正面文件 ID（由 `id_files_json` 拆出，设计建议） |
| `idBackFileId` | string\|null | 否 | 身份证反面文件 ID（同上） |
| `idFrontUrl` | string\|null | 否 | 正面带水印签名 URL（设计建议） |
| `idBackUrl` | string\|null | 否 | 反面带水印签名 URL（设计建议） |
| `liveResultJson` | object\|null | 否 | `live_result_json` 活体结果 |
| `educationCertNo` | string\|null | 否 | `education_cert_no`，≤64 |
| `educationFileId` | string\|null | 否 | `education_file_id` |
| `educationFileUrl` | string\|null | 否 | 学历证书带水印签名 URL（设计建议） |
| `reviewerName` | string\|null | 否 | 审核人姓名（派生，设计建议） |

### 2.30 TeacherProfileSnapshot（TeacherCertDetail.profile）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `teacherProfileId` | string | 是 | `teacher_profile.id` |
| `userId` | string | 是 | `teacher_profile.user_id` |
| `avatarUrl` | string\|null | 否 | 头像 URL（由 app_user 派生，设计建议） |
| `realName` | string\|null | 否 | `teacher_profile.real_name`，≤50 |
| `city` | string\|null | 否 | `city`，≤50 |
| `email` | string\|null | 否 | `email`，≤100；按 S2 处理 |
| `educationExperience` | string\|null | 否 | `education_experience` |
| `workStartYear` | integer\|null | 否 | `work_start_year` |
| `titleCodes` | string[] | 是 | `title_codes` JSON；无值为 [] |
| `expertStages` | string[] | 是 | `expert_stages` JSON；无值为 [] |
| `expertCountries` | string[] | 是 | `expert_countries` JSON；无值为 [] |
| `expertUniversities` | string[] | 是 | `expert_universities` JSON；无值为 [] |
| `expertBusiness` | string[] | 是 | `expert_business` JSON；无值为 [] |
| `intro` | string\|null | 否 | `intro` |
| `tagCodes` | string[] | 是 | `tag_codes` JSON；无值为 [] |
| `bookingEnabled` | boolean | 是 | `booking_enabled` |
| `responseRate` | number\|null | 否 | `response_rate`（TDD `DECIMAL(5,2)`；设计建议按 0–100 百分数） |
| `avgResponseSeconds` | integer\|null | 否 | `avg_response_seconds` |
| `certifiedAt` | string(date-time)\|null | 否 | `certified_at` |
| `updatedAt` | string(date-time) | 是 | `teacher_profile.updated_at` |

### 2.31 TeacherChangeItem（API-TEACHER-CHANGE-LIST 的 rows[]）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `changeId` | string | 是 | `teacher_profile_change.id` |
| `teacherId` | string | 是 | `teacher_id` |
| `teacherName` | string\|null | 否 | 教师姓名（派生自 `teacher_profile.real_name`，设计建议） |
| `changedFields` | string[] | 是 | `changed_fields` JSON：变更字段名数组 |
| `beforeJson` | object | 是 | `before_json` 变更前快照 |
| `afterJson` | object | 是 | `after_json` 变更后快照 |
| `status` | string | 是 | `teacher_profile_change.status`；TDD 未枚举 → 设计建议 `pending` / `approved` / `rejected` |
| `rejectReason` | string\|null | 否 | `reject_reason`，≤255 |
| `reviewerId` | string\|null | 否 | `reviewer_id` |
| `reviewedAt` | string(date-time)\|null | 否 | `reviewed_at` |
| `createdAt` | string(date-time) | 是 | `created_at` |

### 2.32 OfferItem（API-OFFER-LIST 的 rows[]）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `offerId` | string | 是 | `offer_wall_item.id` |
| `teacherId` | string | 是 | `teacher_id` |
| `teacherName` | string\|null | 否 | 教师姓名（派生，设计建议） |
| `universityId` | string\|null | 否 | `university_id` |
| `universityName` | string | 是 | `university_name`，≤150 |
| `offerCount` | integer | 是 | `offer_count` |
| `admissionYear` | integer | 是 | `admission_year` |
| `proofFileId` | string\|null | 否 | `proof_file_id` 凭证截图文件 ID |
| `proofFileUrl` | string\|null | 否 | 带水印签名 URL（设计建议） |
| `status` | string | 是 | `offer_wall_item.status`；TDD 未枚举 → 设计建议 `pending` / `approved` / `rejected` / `removed` |
| `rejectReason` | string\|null | 否 | `reject_reason`，≤255 |
| `reviewerId` | string\|null | 否 | `reviewer_id` |
| `reviewedAt` | string(date-time)\|null | 否 | `reviewed_at` |
| `createdAt` | string(date-time) | 是 | `created_at`（提交时间） |

## 3. 用户管理（5 个 operation）

### 3.1 API-USER-LIST — GET /shlx/users（user:view，需登录）

**用途**：用户列表（筛选、搜索、分页）。依据：TDD §5.2、REQ-ADM-003、SC-002。

**查询参数**（除 API-001 `PageQuery` 的 page / pageSize / sortBy / sortOrder 外）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId` | string | 否 | 用户 ID 精确匹配（REQ-ADM-003 搜索） |
| `nickname` | string | 否 | 昵称模糊搜索（REQ-ADM-003 搜索） |
| `phone` | string | 否 | 手机号精确搜索；服务端转 HMAC 与 `phone_hash` 比较，不回显、不写日志（REQ-ADM-003、NFR-007） |
| `identity` | string | 否 | `high_school` / `college` / `international` / `working` / `other` / `educator`（TDD §4.13） |
| `certStatus` | string | 否 | `pending` / `approved` / `rejected`（TDD §4.13） |
| `status` | string | 否 | `normal` / `muted` / `banned`（TDD §4.13 `user.status`） |
| `registerChannel` | string | 否 | 注册渠道（`app_user.register_channel`）；取值来自字典（设计建议） |
| `createdAtFrom` | string(date-time) | 否 | 注册时间起（含） |
| `createdAtTo` | string(date-time) | 否 | 注册时间止（含） |

`sortBy` 设计建议白名单：`createdAt`（默认倒序）、`lastLoginAt`、`pointsBalance`。

**请求体**：无。

**响应 data（`TableDataInfo.rows[]`）**：`UserListItem`（§2.1）；`total` 为符合条件的总条数。

### 3.2 API-USER-GET — GET /shlx/users/{id}（user:view，需登录）

**路径参数**：`id` string 是 — `app_user.id`。

**查询参数**：无。**请求体**：无。

**响应 data**：`UserDetail360`（§2.9，含全部顶层字段与嵌套对象）。

**依据**：REQ-ADM-004、SC-054。只读汇总，不提供积分修改入口。`profile.phone` / `profile.email` 等 S2 明文需 `X-Sensitive-Token`（scene 设计建议 `user_detail_sensitive`），未授权只回掩码或 40103，访问应写 `sys_sensitive_access_log`（DATA-001 §6.1）。

### 3.3 API-USER-STATUS-UPDATE — POST /shlx/users/{id}/status（user:status，需登录）

**路径参数**：`id` string 是 — 用户 ID。写接口：`X-Idempotency-Key` 必带（§1）。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `action` | string | 是 | 设计建议：`mute`（禁言） / `ban`（封禁） / `unmute`（解除禁言） / `unban`（解除封禁）；TDD `user_status_log.action` 未枚举 |
| `durationDays` | integer | 否 | `action=mute` 时必填，只能 1 / 7 / 30（REQ-ADM-005，到期自动解除） |
| `bannedUntil` | string(date-time) | 否 | `action=ban` 时可选：临时封禁到期时间；不传=永久封禁（设计建议，对应 PRD-005 的“临时 / 永久”） |
| `reason` | string | 是 | 理由必填（REQ-ADM-005），≤255（TDD `user_status_log.reason`） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId` | string | 是 | 用户 ID |
| `status` | string | 是 | 变更后 `app_user.status`：`normal` / `muted` / `banned` |
| `mutedUntil` | string(date-time)\|null | 否 | `app_user.muted_until` |
| `bannedUntil` | string(date-time)\|null | 否 | `app_user.banned_until` |
| `statusLogId` | string | 是 | 新建 `user_status_log.id`（设计建议字段名） |
| `updatedAt` | string(date-time) | 是 | 状态更新时间（设计建议） |

所有变更写 `user_status_log` 与操作日志表 `sys_oper_log`（REQ-ADM-005；1.2.0 由 TDD 旧名 `sys_operation_log` 统一为物理表 `sys_oper_log`，依据 DDL-REVIEW R-07）；解除时 `end_at` 写当前时间（设计建议）。

### 3.4 API-USER-LOGS-LIST — GET /shlx/users/{id}/logs（user:view，需登录）

**路径参数**：`id` string 是 — 用户 ID。

**查询参数**（除 `PageQuery` 外；TDD §5.2 未给具体筛选，以下均为设计建议）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `logType` | string | 否 | `status_change`（用户状态变更） / `admin_operation`（后台操作记录） |
| `action` | string | 否 | 动作编码 |
| `operatorId` | string | 否 | 操作人 ID |
| `success` | boolean | 否 | 操作结果（`admin_operation` 时有意义） |
| `createdAtFrom` | string(date-time) | 否 | 起（含） |
| `createdAtTo` | string(date-time) | 否 | 止（含） |

**请求体**：无。

**响应 data（`TableDataInfo.rows[]`）**：`UserLogItem`（§2.10）。状态变更来自 `user_status_log`（按 `user_id`），后台操作来自 `sys_oper_log`（建议按 `biz_type='app_user'` 且 `biz_id` 聚合；1.2.0 物理表名修正）；合并视图的 `logType` / `fromStatus` / `toStatus` 为设计建议。

### 3.5 API-USER-CANCELLATION-LIST — GET /shlx/users/cancellations（user:view，需登录）

**查询参数**（除 `PageQuery` 外；均为设计建议）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 用户 ID / 昵称模糊 |
| `deletionStatus` | string | 否 | 设计建议 `pending` / `completed` / `cancelled`（TDD 未枚举 `app_user.deletion_status`） |
| `appliedAtFrom` | string(date-time) | 否 | 申请时间起 |
| `appliedAtTo` | string(date-time) | 否 | 申请时间止 |
| `effectiveAtFrom` | string(date-time) | 否 | 生效时间起 |
| `effectiveAtTo` | string(date-time) | 否 | 生效时间止 |

**请求体**：无。

**响应 data（`TableDataInfo.rows[]`）**：`CancellationItem`（§2.11）。

依据：REQ-ADM-006、SC-056、API-001 x-extension（PRD 有要求、TDD §5.2 无接口）。只读，无手工恢复接口。`coolingRemainingDays` 按 `effectiveAt` 与当前时间取 `max(0, ceil((effectiveAt-now)/86400))`（设计建议算法）。冷静期内用户登录会自动撤销注销（登录侧实现），撤销后不再在待注销列表显示。

## 4. 后台账号、角色与权限（12 个 operation）

### 4.1 API-SYS-USER-LIST — GET /shlx/sys/users（sys:user:view，需登录）

**查询参数**（除 `PageQuery` 外）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 账号 / 姓名模糊（设计建议） |
| `status` | string | 否 | 设计建议 `enabled` / `disabled`（TDD 未枚举 `sys_admin_user.status`） |
| `roleId` | string | 否 | 按绑定角色筛选（设计建议，经 `sys_admin_user_role`） |
| `mfaEnabled` | boolean | 否 | 是否开启二次验证 |
| `createdAtFrom` | string(date-time) | 否 | 创建时间起（含） |
| `createdAtTo` | string(date-time) | 否 | 创建时间止（含） |

**请求体**：无。

**响应 data（`TableDataInfo.rows[]`）**：`SysUserItem`（§2.13）；不回传密码哈希。

### 4.2 API-SYS-USER-CREATE — POST /shlx/sys/users（sys:user:edit，需登录）

写接口：`X-Idempotency-Key` 必带（§1）。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `username` | string | 是 | 账号，1–50，唯一（TDD `sys_admin_user.username`；UNIQUE(username)） |
| `realName` | string | 是 | 姓名，1–50 |
| `phone` | string | 否 | 手机号，≤20（设计建议）；明文入参由服务端加密并生成掩码，不写日志（D-09） |
| `email` | string | 否 | 邮箱，≤100 |
| `roleIds` | string[] | 是 | 绑定角色 ID，至少 1 个（设计建议）；角色须存在，落 `sys_admin_user_role` |
| `mfaEnabled` | boolean | 否 | 是否开启二次验证，默认 false |
| `status` | string | 否 | 设计建议 `enabled` / `disabled`，默认 `enabled` |
| `initialPassword` | string | 否 | 初始密码（writeOnly；不传由系统生成并安全通知，设计建议）；bcrypt 存储（NFR-006） |

**响应 data**：`SysUserDetail`（§2.14）。

### 4.3 API-SYS-USER-GET — GET /shlx/sys/users/{id}（sys:user:view，需登录）

**路径参数**：`id` string 是 — `sys_admin_user.id`。

**查询参数**：无。**请求体**：无。

**响应 data**：`SysUserDetail`（§2.14，含 `roleIds`、`roles`、`sessionVersion`）。完整 `phone` 仅带 `X-Sensitive-Token` 时返回（设计建议）。

### 4.4 API-SYS-USER-UPDATE — PUT /shlx/sys/users/{id}（sys:user:edit，需登录）

**路径参数**：`id` string 是 — 后台账号 ID。写接口：`X-Idempotency-Key` 必带。整体保存：`realName` 必传，其余省略视为不变（设计建议）。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `username` | string | 否 | 1–50；若传须全局唯一（设计建议） |
| `realName` | string | 是 | 姓名，1–50 |
| `phone` | string | 否 | 完整手机号，≤20（设计建议）；写入加密列 |
| `email` | string | 否 | 邮箱，≤100 |
| `roleIds` | string[] | 否 | 若传则全量覆盖 `sys_admin_user_role`；空数组=清空（设计建议） |
| `mfaEnabled` | boolean | 否 | 是否开启二次验证 |
| `status` | string | 否 | 设计建议 `enabled` / `disabled`；停用建议走 `/disable` 以便留痕 |

**响应 data**：`SysUserDetail`（§2.14）。

### 4.5 API-SYS-USER-DISABLE — POST /shlx/sys/users/{id}/disable（sys:user:edit，需登录）

**路径参数**：`id` string 是 — 后台账号 ID。写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `reason` | string | 否 | 停用原因，≤255（设计建议，记操作日志） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId` | string | 是 | 后台账号 ID |
| `status` | string | 是 | 停用后状态（设计建议 `disabled`） |
| `sessionVersion` | integer | 是 | 增一后的 `session_version`（SC-046） |
| `disabledAt` | string(date-time) | 是 | 停用时间（设计建议） |

停用后旧令牌立即失效（40101）且 `session_version` 加一（REQ-ADM-074、SC-046）。

### 4.6 API-SYS-USER-RESET-PASSWORD — POST /shlx/sys/users/{id}/reset-password（sys:user:edit，需登录）

**路径参数**：`id` string 是 — 后台账号 ID。写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `newPassword` | string | 是 | 新密码，writeOnly；设计建议 8–64 位，bcrypt 存储（NFR-006） |
| `forceChangeOnNextLogin` | boolean | 否 | 下次登录强制改密，默认 true（设计建议） |
| `reason` | string | 否 | 重置原因，≤255（设计建议） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId` | string | 是 | 后台账号 ID |
| `resetAt` | string(date-time) | 是 | 重置时间（设计建议） |
| `sessionVersion` | integer | 是 | 重置后自增（设计建议，参考 REQ-ADM-074 停用使令牌失效的口径） |
| `forceChangeOnNextLogin` | boolean | 是 | 是否下次登录强制改密 |

不返回密码明文；不得把密码写日志 / 审计（NFR-006、DATA-001 §6.1）。

### 4.7 API-SYS-ROLE-LIST — GET /shlx/sys/roles（sys:role:view，需登录）

**查询参数**（除 `PageQuery` 外）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 角色名 / 角色码模糊（设计建议） |
| `status` | string | 否 | 设计建议 `enabled` / `disabled`（`sys_role.status` 未枚举） |
| `dataScope` | string | 否 | `ALL` / `CONTENT` / `FINANCE` / `ASSIGNED` / `SELF`（DATA-001 §4.1） |
| `isBuiltin` | boolean | 否 | 是否内置角色（REQ-ADM-075） |

**请求体**：无。

**响应 data（`TableDataInfo.rows[]`）**：`RoleItem`（§2.15）。

### 4.8 API-SYS-ROLE-CREATE — POST /shlx/sys/roles（sys:role:edit，需登录）

写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `code` | string | 是 | 角色码，≤50，唯一（TDD `sys_role.code`） |
| `name` | string | 是 | 角色名，≤50 |
| `description` | string | 否 | 描述，≤255 |
| `dataScope` | string | 是 | `ALL` / `CONTENT` / `FINANCE` / `ASSIGNED` / `SELF`（DATA-001 §4.1） |
| `status` | string | 否 | 设计建议 `enabled` / `disabled` |
| `permissionCodes` | string[] | 否 | 权限码集合（须存在于 `sys_permission`）；不传为空（设计建议） |

**响应 data**：`RoleDetail`（§2.16）。`isBuiltin` 由服务端设为 false，不能由客户端指定（设计建议）。

### 4.9 API-SYS-ROLE-GET — GET /shlx/sys/roles/{id}（sys:role:view，需登录）

**路径参数**：`id` string 是 — 角色 ID。

**查询参数**：无。**请求体**：无。

**响应 data**：`RoleDetail`（§2.16）。

### 4.10 API-SYS-ROLE-UPDATE — PUT /shlx/sys/roles/{id}（sys:role:edit，需登录）

**路径参数**：`id` string 是 — 角色 ID。写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `name` | string | 是 | 角色名，≤50 |
| `description` | string | 否 | 描述，≤255 |
| `dataScope` | string | 是 | `ALL` / `CONTENT` / `FINANCE` / `ASSIGNED` / `SELF` |
| `status` | string | 否 | 设计建议 `enabled` / `disabled` |

`code` 为权限关联业务码，建议创建后不可改；权限码不在本接口改，走 `/permissions`（设计建议）。**响应 data**：`RoleDetail`（§2.16）。

### 4.11 API-SYS-ROLE-PERMISSIONS-UPDATE — PUT /shlx/sys/roles/{id}/permissions（sys:role:edit，需登录）

**路径参数**：`id` string 是 — 角色 ID。写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `permissionCodes` | string[] | 是 | 全量覆盖的权限码集合（≤80 字符 / 个，须在 `sys_permission` 存在）；空数组=清空（设计建议） |
| `dataScope` | string | 否 | `ALL` / `CONTENT` / `FINANCE` / `ASSIGNED` / `SELF`；不传=不变（设计建议） |
| `reason` | string | 否 | 变更说明，≤255（设计建议） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `roleId` | string | 是 | 角色 ID |
| `permissionCodes` | string[] | 是 | 保存后的全量权限码（去重） |
| `dataScope` | string | 是 | 保存后的数据范围 |
| `permissionCount` | integer | 是 | 去重后的权限码数量 |
| `updatedAt` | string(date-time) | 是 | 更新时间 |

权限变更必须立即失效权限缓存并生效（SC-045）。

### 4.12 API-SYS-PERMISSION-LIST — GET /shlx/sys/permissions（sys:role:view，需登录）

**查询参数**（除 `PageQuery` 外）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `module` | string | 否 | 模块 code，精确（设计建议） |
| `type` | string | 否 | 设计建议 `menu` / `button` / `api`（`sys_permission.type` 未枚举；PRD-075 说覆盖菜单/按钮/接口） |
| `parentCode` | string | 否 | 父权限点 code（设计建议） |
| `keyword` | string | 否 | 权限码 / 名称模糊（设计建议） |

**请求体**：无。

**响应 data（`TableDataInfo.rows[]`）**：根节点 `PermissionNode`（§2.17），`children` 递归完整子树；`total` 建议为根节点总数。API-001 该 operation 仍声明 PageSuccess / PageQuery，本文件按此对齐（按根节点分页为设计建议）。

## 5. 数据字典与系统参数（9 个 operation）

### 5.1 API-SYS-DICT-LIST — GET /shlx/sys/dicts（sys:dict:view，需登录）

**查询参数**（除 `PageQuery` 外）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 字典 code / 名称模糊（设计建议） |
| `status` | string | 否 | 设计建议 `enabled` / `disabled`（`sys_dict.status` 未枚举） |

**请求体**：无。

**响应 data（`TableDataInfo.rows[]`）**：`DictTypeItem`（§2.18）。

### 5.2 API-SYS-DICT-CREATE — POST /shlx/sys/dicts（sys:dict:edit，需登录）

写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `code` | string | 是 | 字典类型 code，1–50，唯一（TDD `sys_dict.code`；UNIQUE(code)） |
| `name` | string | 是 | 字典类型名，1–100（TDD `sys_dict.name`） |
| `status` | string | 否 | 设计建议 `enabled` / `disabled`，默认 enabled |
| `remark` | string | 否 | 备注，≤255（设计建议） |

**响应 data**：`DictTypeItem`（§2.18）。

### 5.3 API-SYS-DICT-GET — GET /shlx/sys/dicts/{id}（sys:dict:view，需登录）

**路径参数**：`id` string 是 — 字典类型 ID。

**查询参数**：无。**请求体**：无。

**响应 data**：`DictTypeItem`（§2.18）的全部字段，另加：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `items` | DictItemDetail[] | 是 | 该字典类型下全部字典项，按 `sort` 升序（设计建议）；字段见 §2.19 |

### 5.4 API-SYS-DICT-UPDATE — PUT /shlx/sys/dicts/{id}（sys:dict:edit，需登录）

**路径参数**：`id` string 是 — 字典类型 ID。写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `name` | string | 是 | 字典类型名，1–100 |
| `status` | string | 否 | 设计建议 `enabled` / `disabled` |
| `remark` | string | 否 | 备注，≤255（设计建议） |

`code` 建议创建后不可改（设计建议）。**响应 data**：`DictTypeItem`（§2.18）。

### 5.5 API-SYS-DICT-ITEM-GET — GET /shlx/sys/dict-items/{id}（sys:dict:view，需登录）

**路径参数**：`id` string 是 — 字典项 ID。

**查询参数**：无。**请求体**：无。

**响应 data**：`DictItemDetail`（§2.19）。

### 5.6 API-SYS-DICT-ITEM-UPDATE — PUT /shlx/sys/dict-items/{id}（sys:dict:edit，需登录）

**路径参数**：`id` string 是 — 字典项 ID。写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `itemKey` | string | 是 | 字典项 key，≤50；同 dict 内唯一 |
| `itemValue` | string | 是 | 字典项展示值，≤100 |
| `sort` | integer | 否 | 排序值，默认 0（设计建议） |
| `status` | string | 否 | 设计建议 `enabled` / `disabled` |
| `extJson` | object | 否 | 扩展 JSON（结构由字典约定；不得含明文 PII） |

`dictId` 不允许修改（设计建议）。**响应 data**：`DictItemDetail`（§2.19）。

### 5.7 API-SYS-DICT-ITEM-CREATE — POST /shlx/sys/dict-items（sys:dict:edit，需登录）

API-001 x-extension（PRD-076 有要求、TDD §5.2 未列）；写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `dictId` | string | 是 | 所属字典类型 ID（`sys_dict_item.dict_id`） |
| `itemKey` | string | 是 | 字典项 key，≤50；`UNIQUE(dict_id, item_key)` |
| `itemValue` | string | 是 | 字典项展示值，≤100 |
| `sort` | integer | 否 | 排序值，默认 0（设计建议） |
| `status` | string | 否 | 设计建议 `enabled` / `disabled`，默认 enabled |
| `extJson` | object | 否 | 扩展 JSON（结构由字典约定） |

**响应 data**：`DictItemDetail`（§2.19）。

### 5.8 API-SYS-PARAM-GET — GET /shlx/sys/params（sys:param:view，需登录）

**查询参数**（设计建议；无页码参数，API-001 此处是 RSuccess）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keys` | string | 否 | 逗号分隔的 `config_key` 列表，按需取 |
| `keyword` | string | 否 | 键名 / 描述模糊 |

**请求体**：无。

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `items` | ParamItem[] | 是 | 系统参数列表，字段见 §2.25；未过滤时返回全部 |

依据：REQ-ADM-080、SC-089。PRD-080 的参数范围（语义 / 值为 1.0.0 文本）：预约响应时限 24 小时、预约超时升级 48 小时、订单支付超时 15 分钟、自动确认收货 7 天、每日推送上限 3 条、登录失败锁定 5 次并锁定 15 分钟、导出单次上限 5 万行、汇款复核阈值 5 万元、汇款审核时限 1 个工作日、AI 日成本告警阈值。具体 `paramKey` 名称尚未冻结（DATA-001 §4.1 只约束 `slx.*` 命名空间）；实施前须冻结键名与 JSON 值类型（设计建议）。

### 5.9 API-SYS-PARAM-UPDATE — PUT /shlx/sys/params（sys:param:edit，需登录）

写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `items` | ParamUpdateItem[] | 是 | 至少 1 项；逐项 upsert `sys_config` |

`ParamUpdateItem`：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `paramKey` | string | 是 | `config_key`，≤100；须为已登记参数键 |
| `paramValue` | any | 是 | 保存为 `config_value` JSON；类型由该参数定义 |
| `description` | string | 否 | 描述，≤255 |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `updatedCount` | integer | 是 | 更新的参数条数 |
| `items` | ParamItem[] | 是 | 更新后的参数（§2.25） |

新阈值只对新计算生效，旧数据不回溯（REQ-ADM-080、SC-089）。

## 6. 审计日志、导出与审批（10 个 operation）

### 6.1 API-SYS-AUDIT-LOG-LIST — GET /shlx/sys/audit-logs（sys:audit:view，需登录）

**查询参数**（除 `PageQuery` 外）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `operatorId` | string | 否 | 操作人 ID |
| `operatorName` | string | 否 | 操作人姓名模糊（设计建议） |
| `module` | string | 否 | 模块 |
| `action` | string | 否 | 动作 |
| `bizType` | string | 否 | 业务类型 |
| `bizId` | string | 否 | 业务对象 ID |
| `permissionCode` | string | 否 | 权限码 |
| `requestId` | string | 否 | 请求 ID |
| `success` | boolean | 否 | 结果（`result` 映射） |
| `createdAtFrom` | string(date-time) | 否 | 起（含） |
| `createdAtTo` | string(date-time) | 否 | 止（含） |
| `keyword` | string | 否 | 操作人 / 对象 / 请求 ID 模糊（设计建议） |

**请求体**：无。

**响应 data（`TableDataInfo.rows[]`）**：`AuditLogItem`（§2.20）。日志不可改删，保留 ≥18 个月（REQ-ADM-077、DATA-001 §6.2）；导出仅超级管理员与审计角色（REQ-ADM-077）。

### 6.2 API-SYS-LOGIN-LOG-LIST — GET /shlx/sys/login-logs（sys:audit:view，需登录）

**查询参数**（除 `PageQuery` 外）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `username` | string | 否 | 登录账号 |
| `userId` | string | 否 | 账号 ID |
| `success` | boolean | 否 | 是否登录成功 |
| `ip` | string | 否 | IP 精确 |
| `createdAtFrom` | string(date-time) | 否 | 起（含） |
| `createdAtTo` | string(date-time) | 否 | 止（含） |
| `keyword` | string | 否 | 账号 / IP 模糊（设计建议） |

**请求体**：无。

**响应 data（`TableDataInfo.rows[]`）**：`LoginLogItem`（§2.21）。登录日志不可改删（DATA-001 §6.2）。

### 6.3 API-SYS-SENSITIVE-ACCESS-LOG-LIST — GET /shlx/sys/sensitive-access-logs（sys:audit:view，需登录）

**查询参数**（除 `PageQuery` 外）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `operatorId` | string | 否 | 操作人 ID |
| `scene` | string | 否 | 场景，≤40 |
| `bizType` | string | 否 | 业务类型 |
| `bizId` | string | 否 | 业务对象 ID |
| `requestId` | string | 否 | 请求 ID |
| `createdAtFrom` | string(date-time) | 否 | 起（含） |
| `createdAtTo` | string(date-time) | 否 | 止（含） |

**请求体**：无。

**响应 data（`TableDataInfo.rows[]`）**：`SensitiveAccessLogItem`（§2.22）。只记字段名等元数据，不得复制明文 PII（DATA-001 §6.1）。

### 6.4 API-SYS-EXPORT-TASK-LIST — GET /shlx/sys/export-tasks（sys:export:view，需登录）

**查询参数**（除 `PageQuery` 外）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `module` | string | 否 | 导出模块 |
| `status` | string | 否 | `pending_approval` / `queued` / `processing` / `success` / `failed` / `expired`（TDD §4.13） |
| `applicantId` | string | 否 | 申请人 ID |
| `approverId` | string | 否 | 审批人 ID |
| `createdAtFrom` | string(date-time) | 否 | 起（含） |
| `createdAtTo` | string(date-time) | 否 | 止（含） |
| `keyword` | string | 否 | 模块 / 文件名模糊（设计建议） |

**请求体**：无。

**响应 data（`TableDataInfo.rows[]`）**：`ExportTaskItem`（§2.23）。

### 6.5 API-SYS-EXPORT-TASK-CREATE — POST /shlx/sys/export-tasks（sys:export:view，需登录）

API-001 x-extension（REQ-ADM-078 有要求、TDD §5.2 未列）；写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `module` | string | 是 | 导出模块，≤50（TDD `sys_export_task.module`） |
| `queryJson` | object | 是 | 导出筛选条件（对应所导出列表的筛选参数）；写入前须脱敏（DATA-001 §6.1） |
| `fieldsJson` | string[] | 是 | 导出列名数组，非空（设计建议）；是否含 S2+ 字段由服务端按敏感级判定 |
| `remark` | string | 否 | 备注，≤255 |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `taskId` | string | 是 | 新建 `sys_export_task.id` |
| `status` | string | 是 | `pending_approval`（含敏感字段）或 `queued`（无需审批） |
| `requiresApproval` | boolean | 是 | 是否进入审批 |
| `approvalId` | string\|null | 否 | 需审批时新建的 `sys_approval.id`（设计建议字段） |
| `createdAt` | string(date-time) | 是 | 创建时间（设计建议） |

含 S2 及以上字段的导出由运营负责人审批；运营负责人本人申请时由超级管理员审批（PRD-078、SC-049）。单次导出 ≤5 万行、异步、10 分钟内完成（NFR-003）。

### 6.6 API-SYS-EXPORT-TASK-DOWNLOAD — GET /shlx/sys/export-tasks/{id}/download（sys:export:view，需登录）

**路径参数**：`id` string 是 — 导出任务 ID。

**查询参数**：无。**请求体**：无。

**响应 data（文件流，API-001 `FileDownloadSuccess`，非 `R<T>` JSON 包络）**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `file` | binary | 是 | 导出文件流，`application/octet-stream`；带水印与操作人标识（REQ-ADM-078） |
| `Content-Disposition` | string | 是 | `attachment; filename*=UTF-8''<fileName>` |
| `Content-Type` | string | 是 | 导出文件 MIME（设计建议，例如 xlsx） |
| `Content-Length` | integer | 否 | 文件字节数 |

下载链接 24 小时有效（按 `expires_at` 校验）；成功下载使 `download_count` 加一，并记日志 / 敏感访问日志（REQ-078、SC-043）。过期或未审批通过不得下载。

### 6.7 API-SYS-EXPORT-TASK-APPROVE — POST /shlx/sys/export-tasks/{id}/approve（sys:export:approve，需登录）

**路径参数**：`id` string 是 — 导出任务 ID。写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `remark` | string | 否 | 审批意见，≤500（设计建议，对应 sys_approval.result_remark） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `taskId` | string | 是 | 导出任务 ID |
| `status` | string | 是 | 建议变为 `queued`（设计建议；TDD 导出状态枚举） |
| `approverId` | string | 是 | 审批人 ID |
| `approvedAt` | string(date-time) | 是 | 审批时间 |
| `expiresAt` | string(date-time)\|null | 否 | 文件过期时间（`expires_at`） |

申请人不得自批（PRD-079、SC-088）；运营负责人本人申请的敏感导出须由超级管理员审批（PRD-078、SC-049）。

### 6.8 API-SYS-EXPORT-TASK-REJECT — POST /shlx/sys/export-tasks/{id}/reject（sys:export:approve，需登录）

**路径参数**：`id` string 是 — 导出任务 ID。写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `rejectReason` | string | 是 | 驳回原因，≤500（设计建议，对应 sys_approval.result_remark） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `taskId` | string | 是 | 导出任务 ID |
| `status` | string | 是 | 驳回后的状态 `rejected`；RF-06 已采纳（2026-12-20 裁决）：`sys_export_task.status` 允许 `rejected`，1.2.0 随 DATA-001/DDL 增补落库（RF-ADDENDUM A-02）；旧稿「写 failed」的建议作废，前端按 `rejected` 处理。 |
| `approverId` | string | 是 | 审批人 ID |
| `rejectedAt` | string(date-time) | 是 | 驳回时间 |
| `rejectReason` | string | 是 | 驳回原因 |

### 6.9 API-SYS-APPROVAL-LIST — GET /shlx/sys/approvals（sys:approval:view，需登录）

**查询参数**（除 `PageQuery` 外）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `bizType` | string | 否 | 业务类型（积分调整 / 敏感导出 / 永久封禁等） |
| `status` | string | 否 | `pending` / `approved` / `rejected`（TDD §4.13） |
| `approverRole` | string | 否 | 审批角色 |
| `applicantId` | string | 否 | 申请人 ID |
| `keyword` | string | 否 | 标题模糊（设计建议） |
| `createdAtFrom` | string(date-time) | 否 | 起（含） |
| `createdAtTo` | string(date-time) | 否 | 止（含） |

**请求体**：无。

**响应 data（`TableDataInfo.rows[]`）**：`ApprovalItem`（§2.24）。

### 6.10 API-SYS-APPROVAL-DECISION — POST /shlx/sys/approvals/{id}/decision（sys:approval:approve，需登录）

**路径参数**：`id` string 是 — 审批单 ID。写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `action` | string | 是 | `approve`（通过） / `reject`（驳回） |
| `remark` | string | 否 | 审批意见；`action=reject` 时必填（设计建议），≤500 |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `approvalId` | string | 是 | 审批单 ID |
| `status` | string | 是 | `approved` / `rejected`（TDD §4.13） |
| `approvedBy` | string | 是 | 审批人 ID |
| `approvedAt` | string(date-time) | 是 | 审批时间 |
| `resultRemark` | string\|null | 否 | 审批意见（`sys_approval.result_remark`） |

申请人与审批人不得相同（PRD-079、SC-088）；违规须拒绝并留痕。

## 7. 认证与审核（8 个 operation）

### 7.1 API-STUDENT-CERT-LIST — GET /shlx/certifications/students（cert:student:view，需登录）

**查询参数**（除 `PageQuery` 外）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `status` | string | 否 | `pending` / `approved` / `rejected`（TDD §4.13 `cert.status`） |
| `userId` | string | 否 | 用户 ID 精确 |
| `keyword` | string | 否 | 用户昵称 / 姓名模糊（设计建议） |
| `submittedAtFrom` | string(date-time) | 否 | 提交时间起（含） |
| `submittedAtTo` | string(date-time) | 否 | 提交时间止（含） |
| `rejectCode` | string | 否 | 驳回原因 code（设计建议） |

**请求体**：无。

**响应 data（`TableDataInfo.rows[]`）**：`StudentCertListItem`（§2.26）。

### 7.2 API-STUDENT-CERT-GET — GET /shlx/certifications/students/{id}（cert:student:view，需登录）

**路径参数**：`id` string 是 — 学生实名认证 ID（`student_certification.id`）。

**查询参数**：无。**请求体**：无。

**响应 data**：`StudentCertDetail`（§2.27）。

敏感查看：`realName` / `idNo` / `idFrontUrl` / `idBackUrl` / `ocrResultJson` 需 `X-Sensitive-Token`（scene 设计建议 `student_cert_detail`），未授权只回掩码或 40103；影像 URL 5 分钟有效并带水印，访问写 `sys_sensitive_access_log`（DATA-001 §6.1、NFR-008）。

### 7.3 API-STUDENT-CERT-REVIEW — POST /shlx/certifications/students/{id}/review（cert:student:review，需登录）

**路径参数**：`id` string 是 — 学生实名认证 ID。写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `action` | string | 是 | `approve`（通过） / `reject`（驳回） |
| `rejectCode` | string | 否 | `action=reject` 时必填；驳回原因模板 code，来自字典（PRD-007、TDD `reject_code`，≤50） |
| `rejectReason` | string | 否 | `action=reject` 时必填；补充说明，≤255（TDD `reject_reason`） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `certId` | string | 是 | 学生实名认证 ID |
| `status` | string | 是 | `approved` / `rejected` |
| `reviewedAt` | string(date-time) | 是 | 审核时间 |
| `reviewerId` | string | 是 | 审核人 ID |
| `rejectCode` | string\|null | 否 | 驳回原因 code |
| `rejectReason` | string\|null | 否 | 驳回说明 |
| `userCertStatus` | string | 是 | 同步后的 `app_user.cert_status`（REQ-ADM-007、SC-005） |

通过后同步用户实名认证状态，App 展示实名标识（SC-005）；驳回后可重提（TDD §4.13 `cert.status`）且 `attempt_no` 相应变化。

### 7.4 API-TEACHER-CERT-LIST — GET /shlx/certifications/teachers（cert:teacher:view，需登录）

**查询参数**（除 `PageQuery` 外）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `status` | string | 否 | 总体审核状态 `pending` / `approved` / `rejected` |
| `realnameStatus` | string | 否 | 实名状态 `pending` / `approved` / `rejected` |
| `educationStatus` | string | 否 | 学历状态 `pending` / `approved` / `rejected` |
| `userId` | string | 否 | 用户 ID 精确 |
| `keyword` | string | 否 | 用户昵称 / 姓名模糊（设计建议） |
| `submittedAtFrom` | string(date-time) | 否 | 提交时间起（含） |
| `submittedAtTo` | string(date-time) | 否 | 提交时间止（含） |

**请求体**：无。

**响应 data（`TableDataInfo.rows[]`）**：`TeacherCertListItem`（§2.28）。

### 7.5 API-TEACHER-CERT-GET — GET /shlx/certifications/teachers/{id}（cert:teacher:view，需登录）

**路径参数**：`id` string 是 — 教师入驻认证 ID（`teacher_certification.id`）。

**查询参数**：无。**请求体**：无。

**响应 data**：`TeacherCertDetail`（§2.29），其中 `profile` 见 §2.30。

敏感查看：`realName` / `idNo` / 身份证与学历影像等需 `X-Sensitive-Token`（scene 设计建议 `teacher_cert_detail`），未授权只回掩码或 40103；影像 URL 5 分钟有效并带水印（DATA-001 §6.1、NFR-008）。

### 7.6 API-TEACHER-CERT-REVIEW — POST /shlx/certifications/teachers/{id}/review（cert:teacher:review，需登录）

**路径参数**：`id` string 是 — 教师入驻认证 ID。写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `action` | string | 是 | `approve`（通过） / `reject`（驳回） |
| `rejectCode` | string | 否 | `action=reject` 时必填；驳回原因模板 code，来自字典（PRD-008、TDD `reject_code`，≤50） |
| `rejectReason` | string | 否 | `action=reject` 时必填；说明，≤255（TDD `reject_reason`） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `certId` | string | 是 | 教师入驻认证 ID |
| `status` | string | 是 | 总体状态 `approved` / `rejected` |
| `realnameStatus` | string | 是 | 实名状态 |
| `educationStatus` | string | 是 | 学历状态 |
| `rejectCode` | string\|null | 否 | 驳回原因 code |
| `rejectReason` | string\|null | 否 | 驳回说明 |
| `reviewedAt` | string(date-time) | 是 | 审核时间 |
| `reviewerId` | string | 是 | 审核人 ID |
| `teacherProfileId` | string\|null | 否 | 通过后生成的名师主页 `teacher_profile.id`（REQ-ADM-008） |
| `userCertStatus` | string | 是 | 同步后的 `app_user.cert_status` |

通过后生成名师主页并开放教师端全部功能；驳回必须选择原因并填写说明，老师修改后可重提（REQ-ADM-008、SC-003、SC-004）。

### 7.7 API-TEACHER-CHANGE-LIST — GET /shlx/certifications/teacher-changes（cert:change:view，需登录）

**查询参数**（除 `PageQuery` 外）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `status` | string | 否 | 设计建议 `pending` / `approved` / `rejected`（TDD 未枚举 `teacher_profile_change.status`） |
| `teacherId` | string | 否 | 教师 ID |
| `keyword` | string | 否 | 教师姓名模糊（设计建议） |
| `createdAtFrom` | string(date-time) | 否 | 提交时间起（含） |
| `createdAtTo` | string(date-time) | 否 | 提交时间止（含） |

**请求体**：无。

**响应 data（`TableDataInfo.rows[]`）**：`TeacherChangeItem`（§2.31），含 `beforeJson` / `afterJson` / `changedFields` 供变更前后对比（REQ-ADM-009）。

### 7.8 API-TEACHER-CHANGE-REVIEW — POST /shlx/certifications/teacher-changes/{id}/review（cert:change:review，需登录）

**路径参数**：`id` string 是 — 教师资料变更单 ID（`teacher_profile_change.id`）。写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `action` | string | 是 | `approve`（通过） / `reject`（驳回） |
| `rejectReason` | string | 否 | `action=reject` 时必填；驳回原因，≤255（TDD `reject_reason`） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `changeId` | string | 是 | 变更单 ID |
| `status` | string | 是 | 设计建议 `approved` / `rejected` |
| `reviewerId` | string | 是 | 审核人 ID |
| `reviewedAt` | string(date-time) | 是 | 审核时间 |
| `rejectReason` | string\|null | 否 | 驳回原因 |
| `appliedAt` | string(date-time)\|null | 否 | 通过后资料生效时间（设计建议） |

通过后应用 `after_json`；驳回保留原资料，未审核期间 App 展示旧资料（REQ-ADM-009、SC-006）。

## 8. Offer 墙审核（2 个 operation）

### 8.1 API-OFFER-LIST — GET /shlx/offers（cert:offer:view，需登录）

**查询参数**（除 `PageQuery` 外）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `status` | string | 否 | 设计建议 `pending` / `approved` / `rejected` / `removed`（TDD 未枚举 `offer_wall_item.status`） |
| `teacherId` | string | 否 | 教师 ID |
| `universityId` | string | 否 | 院校 ID |
| `admissionYear` | integer | 否 | 录取年份 |
| `keyword` | string | 否 | 教师 / 院校名称模糊（设计建议） |
| `submittedAtFrom` | string(date-time) | 否 | 提交时间起（含） |
| `submittedAtTo` | string(date-time) | 否 | 提交时间止（含） |

**请求体**：无。

**响应 data（`TableDataInfo.rows[]`）**：`OfferItem`（§2.32）。

### 8.2 API-OFFER-REVIEW — POST /shlx/offers/{id}/review（cert:offer:review，需登录）

**路径参数**：`id` string 是 — offer 墙条目 ID（`offer_wall_item.id`）。写接口：`X-Idempotency-Key` 必带。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `action` | string | 是 | `approve`（通过） / `reject`（驳回） / `remove`（下架） |
| `rejectReason` | string | 否 | `action=reject` 或 `remove` 时必填；原因，≤255（TDD `reject_reason`） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `offerId` | string | 是 | offer 墙条目 ID |
| `status` | string | 是 | 设计建议 `approved` / `rejected` / `removed` |
| `reviewerId` | string | 是 | 审核人 ID |
| `reviewedAt` | string(date-time) | 是 | 审核时间 |
| `rejectReason` | string\|null | 否 | 驳回 / 下架原因 |

依据：REQ-ADM-010、SC-007。通过后在老师主页展示；驳回需填写原因；已通过条目发现造假可下架并通知老师。建议合法流转：`pending → approved / rejected`、`approved → removed`（设计建议；TDD 未定义状态机）。

## 9. 设计建议与未决缺口（提交评审）

以下项在 TDD §4 / §4.13 或现有 1.0.0 基线中无明确依据，本文件已在相应字段标「设计建议」。合并 CR-002 前需架构 / 产品确认；未确认前不得当冻结事实引用。未改 API-001 / TDD / DATA 原文。

| 编号 | 未决项 | 本文件处理 / 建议 |
|---|---|---|
| G-01 | `sys_admin_user.status`、`sys_role.status`、`sys_dict.status`、`sys_dict_item.status` 无 TDD §4.13 枚举 | 统一设计建议 `enabled` / `disabled` |
| G-02 | `user_status_log.action` 无枚举 | 设计建议 `mute` / `ban` / `unmute` / `unban` |
| G-03 | `teacher_profile_change.status` 无枚举 | 设计建议 `pending` / `approved` / `rejected` |
| G-04 | `offer_wall_item.status` 无枚举 | 设计建议 `pending` / `approved` / `rejected` / `removed` |
| G-05 | `sys_permission.type` 无枚举 | PRD-075 仅说覆盖菜单 / 按钮 / 接口；设计建议 `menu` / `button` / `api` |
| G-06 | `sys_export_task.status` 无 `rejected`，但存在 `API-SYS-EXPORT-TASK-REJECT` | 驳回响应建议写 `failed`；是否新增 `rejected` 待评审 |
| G-07 | PRD-078 要导出「进度」，TDD `sys_export_task` 无进度列 | `ExportTaskItem.progressPercent` 为设计建议（由状态 / 进度派生），需补列或补派生口径 |
| G-08 | PRD-007 / 008 要展示证件「有效期限」，TDD §4.3 两张认证表无有效期列；API-002 提交有 validFrom / validUntil | 详情 `idValidFrom` / `idValidUntil` 标设计建议；需补列 |
| G-09 | REQ-ADM-004 / SC-054 的 360 需要身份切换记录、收藏与选校数量、关注与粉丝数、最近登录设备；TDD §4 无这些表 / 列（登录设备只能由 sys_login_log 派生） | §2.3、§2.9 相关字段均为设计建议，需补数据来源；`recentLogin` 建议取 sys_login_log |
| G-10 | 敏感查看的 OTP scene 名未在 FIELDS-001 中登记 | 建议 `user_detail_sensitive` / `student_cert_detail` / `teacher_cert_detail`（设计建议） |
| G-11 | `API-SYS-PERMISSION-LIST` 是「权限点树」但 API-001 声明 PageSuccess + PageQuery | 本文件按根节点分页 + `children` 递归子树解释（设计建议）；需确认树不分页或按根节点分页 |
| G-12 | 导出审批的 `approvalId` / `rejectReason` 在 sys_export_task 无列；sys_export_task 只有 remark | 建议用 `sys_approval.biz_type='export'` 关联并返回 `approvalId`；驳回原因落审批单 `result_remark`（设计建议） |
| G-13 | 用户详情、认证详情的完整手机号 / 姓名 / 证件号 / 影像需二次验证 | 按 DATA-001 §6.1 标 `X-Sensitive-Token`；scene 待登记；未授权只回掩码或 40103（SC-002） |
| G-14 | `sys_admin_user.phone_hash` 在 TDD §4.2 缺列（DATA-001 §6.1 已记） | 本批未把手机号做 `sys_admin_user` 精确筛选；不建议用掩码搜索；补列后另定 |
| G-15 | `sys_export_task` / `sys_approval` 没有申请人姓名、审核人姓名等展示字段 | `applicantName` / `reviewerName` / `operatorName` 等派生字段已在对应共享对象中标「设计建议」 |
| G-16 | 旧稿 `sys_operation_log.result` 与 `sys_login_log.result` 的 0/1 方向 TDD 未统一 | 1.2.0 据 DDL-REVIEW R-07/R-08 关闭：操作日志物理表为 `sys_oper_log`，`status int(1)` 保持模板语义（0=正常/成功、1=异常/失败），VO 统一映射 `success` boolean；登录日志为 `sys_logininfor.status`（0 成功/1 失败，DATA-001 §4.2）。 |




