---
project_id: shanliuxue
doc_id: API-001-FIELDS-001
doc_type: API-FIELDS
spec_version: 1.2.0
status: 已批准
owner: 架构
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-18 | 首批字段级契约增补：Auth 6 + Dashboard 3（9 个 operation）；未改冻结 API-001 原文，待 CR-002 并入
  - 1.2.0 | 2026-12-23 | 随 API-001 1.2.0（用户 2026-12-23 CR 授权）：新增 API-AUTH-CODE 验证码 op（§3.10）；按后端 AuthController/PasswordAuthStrategy/ApiEncrypt 校准 API-AUTH-LOGIN 请求字段（tenantId/username/password/code/uuid/clientId/grantType）、encrypt-key 加密流程与 snake_case 响应（§2.1/§3.1）；原 captchaCode/captchaUuid/expiresIn 等设计建议字段以真实实现为准更正。
---

# API-001 字段级契约增补 001：Auth 与 Dashboard

> 配合 [API-001.yaml](API-001.yaml) 1.0.0 使用的字段级补充草案。冻结基线原文不改；待 [CR-002](../../docs/00-governance/CR-REG-001.md) 批准后并入 API-001 下一版。
> 范围：**API-AUTH-CODE、API-AUTH-LOGIN、API-AUTH-REFRESH、API-AUTH-LOGOUT、API-AUTH-ME、API-AUTH-OTP-SEND、API-AUTH-OTP-VERIFY、API-DASHBOARD-TODOS、API-DASHBOARD-OVERVIEW、API-DASHBOARD-FUNNEL**（10/283）。

> **1.2.0 口径更正（2026-12-23，以后端真实实现为准）**：登录请求体为 `tenantId/username/password/code/uuid/clientId/grantType`（`code/uuid` 即图形验证码，不是旧稿的 `captchaCode/captchaUuid`；`mfaCode` 在当前 `PasswordLoginBody` 中不存在，未实现 MFA 前不作为已交付字段）；登录响应 `LoginVo` 经 `@JsonProperty` 输出 **snake_case**（`access_token/refresh_token/expire_in/refresh_expire_in/client_id/scope/openid`）。本文件其余资源仍按 lowerCamel，认证令牌响应是经后端注解的例外。

## 1. 通用约定（本批）

- 响应包络沿用 API-001 的 `R<T>`：`code` 成功为 `200`、`msg` 文本、`data` 为下列 payload；`data` 可为 `null`。
- JSON 字段使用 lowerCamelCase；时间用带时区的 ISO 8601 字符串；ID 对外用 string（避免 JS 精度损失；内部 int64）。
- 未列 `nullable` 的字段不出现在响应中或为 `null` 时，按可选处理；`required` 表示响应必有该键。
- 请求头沿用 API-001：登录后 `Authorization: Bearer <accessToken>`，状态变更类写接口带 `X-Idempotency-Key`；敏感请求带 `X-Sensitive-Token`。

## 2. 共享对象

### 2.1 AuthTokenPair（登录响应 data；1.2.0 按后端 LoginVo 改为 snake_case）

> 后端 `org.dromara.web.domain.vo.LoginVo` 字段经 `@JsonProperty` 输出为下列 snake_case。password 登录策略当前仅写入 `access_token/expire_in/client_id`；`refresh_token/refresh_expire_in/scope/openid` 在该策略下可能为 `null`，前端不得假设恒非空。TDD §2.1 的 JWT RS256/30 分钟/7 天等为目标口径，实际有效期以 `sys_client`/Sa-Token 配置与 `expire_in` 为准。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `access_token` | string | 是 | 访问令牌（Sa-Token）；后续请求放 `Authorization: Bearer <access_token>` |
| `refresh_token` | string\|null | 否 | 刷新令牌；password 策略当前可能为 null |
| `expire_in` | integer(int64) | 是 | access_token 剩余有效期（秒），来自 `StpUtil.getTokenTimeout()` |
| `refresh_expire_in` | integer(int64)\|null | 否 | refresh_token 剩余有效期（秒）；可能为 null |
| `client_id` | string | 否 | 客户端 ID |
| `scope` | string\|null | 否 | 令牌权限范围；可能为 null |
| `openid` | string\|null | 否 | 第三方登录 openid；账号密码登录为 null |

> 旧稿 lowerCamel 名称（`accessToken/refreshToken/expiresIn/refreshExpiresIn/tokenType`）为 1.0.0 设计建议，1.2.0 以后端真实序列化字段为准；`tokenType` 后端不返回，固定由前端按 Bearer 处理。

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

### 3.1 API-AUTH-LOGIN — POST /shlx/auth/login（公开；1.2.0 按后端实现校准）

**请求头**：`encrypt-key: <RSA 加密的 Base64(AES 密钥)>`（`@ApiEncrypt` 强制；缺失时 CryptoFilter 以 403「没有访问权限，请联系管理员授权」拒绝）。

**请求体**：原始 HTTP body 为 AES-128-ECB 加密后 Base64 的密文（`Content-Type: application/json`）；解密后的明文 JSON 字段如下（对应后端 `PasswordLoginBody` 继承 `LoginBody`）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `tenantId` | string | 否 | 租户 ID；为空时由租户上下文/默认租户处理。 |
| `username` | string | 是 | 后台账号，2–30（`@Length`）。 |
| `password` | string | 是 | 密码，5–30；明文只存在于加密请求体与 TLS 通道，不写日志/审计。 |
| `code` | string | 条件必填 | 图形验证码；`captchaEnabled=true` 时必填，与 `uuid` 配对，Redis 一次性消费（错误/过期分别抛 CaptchaException/CaptchaExpireException）。 |
| `uuid` | string | 条件必填 | 验证码唯一标识，来自 `GET /auth/code`。 |
| `clientId` | string | 是 | 客户端 ID（`@NotBlank`），须存在于 `sys_client` 且状态正常、`grantType` 在其授权范围内。 |
| `grantType` | string | 是 | 授权类型；密码登录为 `password`（`@NotBlank`）。 |

> 旧稿 `captchaCode/captchaUuid/mfaCode` 与当前后端不一致：验证码字段为 `code/uuid`；`mfaCode` 在 `PasswordLoginBody` 中不存在，MFA 二次验证未在当前登录链路实现，不作为已交付字段（若后续启用需另立契约）。

**加密流程（与 `CryptoFilter`/`DecryptRequestBodyWrapper` 一致）**：

1. 客户端生成 16 字节随机 AES 密钥（AES-128）。
2. 对 AES 密钥先 Base64，再用服务端 RSA 公钥（`api-decrypt.publicKey`，前端加密公钥见 `application.yml` 注释）按 RSA/ECB/PKCS1Padding 加密，结果 Base64 放入请求头 `encrypt-key`。
3. 将上表 JSON 用 AES/ECB/PKCS5Padding 加密（Hutool `SecureUtil.aes`，密文 Base64）作为请求体。
4. 服务端用 RSA 私钥解密 `encrypt-key` 并 Base64 解码得到 AES 密钥，再解密 body，交给 `AuthController.login`。
5. 解密失败、密钥长度非法或缺少 `encrypt-key` 的处理以后端过滤器/全局异常为准（当前缺头为 403 业务码、`ServiceException`）。

**响应 data**：`AuthTokenPair`（§2.1，snake_case）；外层为 `R<LoginVo>`，成功 `code=200`。

**错误语义**：`40101` 未登录/令牌无效（无令牌、吊销、停用、被踢）、`40102` 令牌过期、`40301` 无权限；**当前后端实际由 `SaTokenExceptionHandler` 回 `code=401/403` 与通用 msg，40101/40102/40301 业务码细分待后端异常映射 CR**（见 API-001 `info.x-auth-contract.error_code_alignment`）。验证码错误/过期当前为业务异常（登录失败日志），目标码 40104。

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

### 3.10 API-AUTH-CODE — GET /shlx/auth/code（公开；1.2.0 新增 x-extension）

> 后端 `CaptchaController#getCode`（`@SaIgnore`，无权限码、无需登录）。TDD §5.2 未列，1.2.0 按真实实现补为公开扩展 op（`x-extension=true`，已纳入正式范围）。

**查询参数**：无。

**响应 data（`CaptchaVo`）**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `captchaEnabled` | boolean | 是 | 是否开启验证码；`false` 时 `uuid/img` 为 `null`，前端应隐藏验证码输入。 |
| `uuid` | string\|null | 否 | 验证码唯一标识；登录时作为 `uuid` 回传，Redis key 为 `captcha_codes:<uuid>`（具体前缀以 `GlobalConstants.CAPTCHA_CODE_KEY` 为准）。 |
| `img` | string\|null | 否 | 验证码图片 Base64（后端 `captcha.getImageBase64()`；是否含 `data:image/...;base64,` 前缀以实际输出为准）。 |

**约束**：验证码一次性使用（登录校验后删除），有效期由 `Constants.CAPTCHA_EXPIRATION` 决定；同一 IP 限流（`@RateLimiter(time=60,count=10)`，仅开启验证码时的 `getCodeImpl` 生效）。该接口不写操作日志、不要求 `encrypt-key`（GET 无请求体）。

## 4. 实现约束 / 验收提示

- 所有错误响应仍用 `ErrorResponse`，HTTP 200 承载业务错误的口径以 API-001/CLAR-009 的确认结果为准。
- 本批 10 个 operation（1.2.0 新增 API-AUTH-CODE）在 API-001 的 `x-schema-status` 为 `已补充（见 x-field-contract-doc）`，并引用本文件定义的 components。
- 未确认的字段枚举（如 sys_admin_user.status）不在此臆造；统一引用 TDD §4 / DATA-001 的实际列语义。
