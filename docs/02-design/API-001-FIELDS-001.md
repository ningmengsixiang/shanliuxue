---
project_id: shanliuxue
doc_id: API-001-FIELDS-001
doc_type: API-FIELDS
spec_version: 1.0.0
status: 已批准
owner: 架构
updated_at: 2026-12-18
changelog:
  - 0.1.0 | 2026-12-18 | 首批字段级契约增补：Auth 6 + Dashboard 3（9 个 operation）；未改冻结 API-001 原文，待 CR-002 并入
---

# API-001 字段级契约增补 001：Auth 与 Dashboard

> 配合 [API-001.yaml](API-001.yaml) 1.0.0 使用的字段级补充草案。冻结基线原文不改；待 [CR-002](../../docs/00-governance/CR-REG-001.md) 批准后并入 API-001 下一版。
> 范围：**API-AUTH-LOGIN、API-AUTH-REFRESH、API-AUTH-LOGOUT、API-AUTH-ME、API-AUTH-OTP-SEND、API-AUTH-OTP-VERIFY、API-DASHBOARD-TODOS、API-DASHBOARD-OVERVIEW、API-DASHBOARD-FUNNEL**（9/282）。

## 1. 通用约定（本批）

- 响应包络沿用 API-001 的 `R<T>`：`code` 成功为 `200`、`msg` 文本、`data` 为下列 payload；`data` 可为 `null`。
- JSON 字段使用 lowerCamelCase；时间用带时区的 ISO 8601 字符串；ID 对外用 string（避免 JS 精度损失；内部 int64）。
- 未列 `nullable` 的字段不出现在响应中或为 `null` 时，按可选处理；`required` 表示响应必有该键。
- 请求头沿用 API-001：登录后 `Authorization: Bearer <accessToken>`，状态变更类写接口带 `X-Idempotency-Key`；敏感请求带 `X-Sensitive-Token`。

## 2. 共享对象

### 2.1 AuthTokenPair（响应）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `accessToken` | string | 是 | 访问令牌；TDD §2.1 规定 JWT RS256，30 分钟 |
| `refreshToken` | string | 是 | 刷新令牌；7 天；刷新时轮换，旧 refresh 失效 |
| `tokenType` | string（固定 `Bearer`） | 是 | Authorization 头前缀 |
| `expiresIn` | integer | 是 | accessToken 剩余秒数（30 分钟=1800） |
| `refreshExpiresIn` | integer | 是 | refreshToken 剩余秒数（7 天=604800） |

### 2.2 AdminMe（响应，用于 `/auth/me` 及登录可选项）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId` | string | 是 | `sys_admin_user.id` |
| `username` | string | 是 | 后台账号，≤50 |
| `realName` | string | 是 | 姓名，≤50 |
| `phoneMasked` | string\|null | 否 | 手机号掩码（不返回明文；明文只可走二次验证后接口） |
| `email` | string\|null | 否 | 邮箱 |
| `status` | string | 是 | 账号状态；使用 `sys_admin_user.status` 原值 |
| `mfaEnabled` | boolean | 是 | 是否开启二次验证（`mfa_enabled`） |
| `roles` | AdminRoleRef[] | 是 | 当前账号角色（若为空数组=未授权） |
| `permissionCodes` | string[] | 是 | 该账号全部权限码（去重；来自角色→sys_role_menu→sys_menu.perms） |

`AdminRoleRef`：`roleId` string（必填）、`roleCode` string（必填，`sys_role.role_key`）、`roleName` string（必填）。

### 2.3 OtpScene 约定

`scene` 为调用场景的稳定字符串（≤64），`/auth/otp/send` 与 `/auth/otp/verify` 必须同值；`bizType` + `bizId` 绑定业务对象。服务端把 token 绑定 userId+scene（TDD §2.1：15 分钟）。本批不新增固定枚举表，允许值由后续敏感操作契约逐项登记。

## 3. 逐 operation 字段

### 3.1 API-AUTH-LOGIN — POST /shlx/auth/login（公开）

**请求体（application/json，required）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `username` | string | 是 | 后台账号，1–50 |
| `password` | string | 是 | 密码明文只在 TLS 请求体传输；writeOnly，不写日志/审计 |
| `captchaCode` | string | 否 | 开启登录验证码时必填 |
| `captchaUuid` | string | 否 | 与 captchaCode 配对；验证码机制以实际模板配置为准 |
| `mfaCode` | string | 否 | 账号 `mfaEnabled=true` 时必填的二次验证码 |

**响应 data**：`AuthTokenPair`。error default 沿用 API-001 ErrorResponse（401xx 登录/令牌类，403xx 权限类；具体错误码见 TDD §5.4）。

### 3.2 API-AUTH-REFRESH — POST /shlx/auth/refresh（公开）

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `refreshToken` | string | 是 | 登录/上次刷新返回的 refresh_token |

**响应 data**：新的 `AuthTokenPair`（轮换：旧 refreshToken 立即失效）。

### 3.3 API-AUTH-LOGOUT — POST /shlx/auth/logout（登录即可）

**请求体**：无（空对象或省略）。**响应 data**：`null`。当前会话立即失效（TDD：当前会话失效，调用后 accessToken 不能再用）。

### 3.4 API-AUTH-ME — GET /shlx/auth/me（登录即可）

**响应 data**：`AdminMe`（§2.2）。

### 3.5 API-AUTH-OTP-SEND — POST /shlx/auth/otp/send（登录即可）

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `scene` | string | 是 | 场景，1–64；verify 必须一致 |
| `bizType` | string | 否 | 业务对象类型（≤50） |
| `bizId` | string | 否 | 业务对象 ID |
| `channel` | string | 否 | `sms` 或 `email`；不传按账号绑定 |

**响应 data**：`{ sent: boolean, maskedReceiver: string|null, expiresInSeconds: integer }`。`maskedReceiver` 只返回掩码，不回传明文手机号/邮箱。

### 3.6 API-AUTH-OTP-VERIFY — POST /shlx/auth/otp/verify（登录即可）

**请求体**：`scene`（string，必填）、`code`（string，必填，数字验证码）、`bizType`（string，否）、`bizId`（string，否）。

**响应 data**：`{ sensitiveToken: string, expiresInSeconds: integer, scene: string }`。`sensitiveToken` 有效期 900 秒，绑定当前 userId+scene，放 `X-Sensitive-Token` 头使用；一次验证可覆盖同一 scene 的后续敏感请求，跨场景/跨用户无效。

### 3.7 API-DASHBOARD-TODOS — GET /shlx/dashboard/todos（dashboard:view）

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `items` | TodoItem[] | 是 | 按角色返回的待办卡片（只返回 count>0 的卡片；无待办可为空数组） |
| `generatedAt` | string(date-time) | 是 | 本次聚合时间 |

`TodoItem`：`key`（string，必填；取自 `pending_certifications / suspected_content / pending_reports / pending_appeals / overdue_appointments / pending_remittances / shipment_exceptions / pending_approvals`）、`label`（string，必填）、`count`（integer≥0，必填）、`targetPath`（string，必填，前端跳转路径）、`query`（object<string,string>，可选，预置筛选参数）。数量必须与对应列表待处理总数一致（REQ-ADM-001）。

### 3.8 API-DASHBOARD-OVERVIEW — GET /shlx/dashboard/overview（dashboard:view）

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `todayNewUsers` | integer≥0 | 是 | 今日新增用户数 |
| `todayAppointments` | integer≥0 | 是 | 今日预约提交数 |
| `todayOrders` | integer≥0 | 是 | 今日订单数 |
| `pendingTodoTotal` | integer≥0 | 是 | 待办总数 |
| `pendingRemittanceCount` | integer≥0 | 是 | 待确认汇款数 |
| `announcement` | object\|null | 否 | 有效公告：`{ id:string, title:string, content:string, publishedAt:date-time }`；无公告为 null（REQ-ADM-002） |
| `generatedAt` | string(date-time) | 是 | 聚合时间 |

### 3.9 API-DASHBOARD-FUNNEL — GET /shlx/dashboard/funnel（dashboard:view）

**查询参数**：`dateFrom`（string(date-time)，否；默认近 7 天起点）、`dateTo`（string(date-time)，否；默认当前时间）、`identity`（string，否；TDD §4.13 identity 六值之一）。时间范围按 Asia/Shanghai 解释。

**响应 data**：`{ dateFrom, dateTo, identity:string|null, stages: FunnelStage[] }`。
`FunnelStage`：`key`（string，必填，固定顺序：`rate_test_completed → report_viewed → teacher_profile_viewed → appointment_submitted → teacher_responded → completed`）、`label`（string，必填）、`count`（integer≥0，必填）、`conversionFromPrevious`（number\|null，0–1；首阶段 null）。

## 4. 实现约束 / 验收提示

- 所有错误响应仍用 `ErrorResponse`，HTTP 200 承载业务错误的口径以 API-001/CLAR-009 的确认结果为准。
- 本批 9 个 operation 在 API-001 的 `x-schema-status` 原为 `待完善`；并入时将一并改为 `已完成` 并引用本文件定义的 components。
- 未确认的字段枚举（如 sys_admin_user.status）不在此臆造；统一引用 TDD §4 / DATA-001 的实际列语义。
