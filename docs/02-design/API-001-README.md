---
project_id: shanliuxue
doc_id: API-001-README
doc_type: README
spec_version: 1.2.0
status: 已冻结
owner: 架构
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-17 | 新建：API-001 管理端契约的覆盖、假设、待确认与校验说明
  - 1.0.0 | 2026-12-17 | 用户回复「继续」确认采纳假设；冻结 1.0.0 基线
  - 1.1.0 | 2026-12-20 | RF-01/02 等裁决回写（见 API-001.yaml x-changelog）
  - 1.2.0 | 2026-12-23 | 用户 2026-12-23 批准 A7/A4/C6 回写（CR 授权）：新增公开 `GET /auth/code`；登录字段/加密体/snake_case 响应与 40101/40102/40301 错误语义；审计表统一 `sys_oper_log`（FIELDS-002 §2.20）；A4 权限改制（导出拆 `sys:export:apply`/`sys:export:approve`、嵌套只读改 view、6 个登录/公开写接口例外保持 null）；RF-06/12/16/17 字段增补与 RF-19 五个扩展纳入正式范围。op 282→283、path 208→209。
---

# API-001 管理端 API 契约说明（1.2.0）

> 本文件是 [API-001.yaml](API-001.yaml) 的配套说明。1.2.0 已经用户 2026-12-23 批准（A7/A4/C6，视为 CR 授权）并冻结；**契约冻结不等于实现/验收通过**，后端真实错误码、加密落地与 TC-045/TC-055 前置仍有独立缺口（见 §5、§7）。

## 1. 交付物

| 文件 | 作用 |
|---|---|
| [API-001.yaml](API-001.yaml) | OpenAPI 3.1.0：**209 条 path、283 个 operation、283 个唯一 `x-api-id`**；`info.spec_version=1.2.0` |
| [API-INDEX-001.csv](API-INDEX-001.csv) | 89 条管理端 SC 的 `bdd_id,req_id,sc_id,api_id,x-method,x-path,note` 候选映射（89 行，1.2.0 未新增 SC 映射） |
| [API-001-FIELD-MAP.csv](API-001-FIELD-MAP.csv) | 283 行 `api_id,method,path,field_doc_id,field_doc_path`，每个 op 指向 FIELDS 字段文档（1.2.0 新增 `API-AUTH-CODE` 行） |
| [API-001-FIELDS-001..008.md](API-001-FIELDS-001.md) | 283/283 operation 字段级契约（1.2.0 修订 001/002/005/006/007） |
| 本文件 | 覆盖、1.2.0 变更、权限改制映射、假设、待确认与校验记录 |

输入依据：`docs/02-design/SDD-001.md`、`docs/00-governance/CLAR-REG-001.md`、`docs/01-requirements/PRD-002-admin.md`、`docs/03-quality/bdd/BDD-001-*.feature`、`docs/03-quality/MATRIX.csv`、`闪留学运营管理端技术方案与开发规格_TDD_V1.1.md` §5、`admin_spec/openapi_admin_v1.yaml`（legacy seed，只读）、`admin_spec/traceability.csv`。**未修改 `docs/03-quality/MATRIX.csv`，也未修改根目录 md、`admin_spec/` 或 `shanliuxue-admin/`。**

## 2. 覆盖

| 指标 | 数值 |
|---|---:|---|
| TDD §5.2 接口清单行（含合并写法，剔除表头/分隔行） | 147 |
| 由 §5.2 解析展开的 operation | 277 |
| 显式 `x-extension: true` 的缺口补充 operation（含 1.2.0 新增验证码） | 6 |
| API-001.yaml operation 总数 | **283** |
| 唯一 `x-api-id` 数 | **283** |
| path 数 | **209** |
| 方法分布（1.2.0 实测） | GET 130 / POST 103 / PUT 48 / DELETE 3（新增 `GET /auth/code`） |
| 非空唯一 `x-permission` 码 | **131**（1.1.0 基线为 130；导出拆分新增 `sys:export:apply`，详见 §7） |
| `x-permission: null` operation | **10**（4 个公开 `security: []` + 6 个“登录即可”，详见 §7.3） |
| API-INDEX 行数 / 覆盖 SC | 89 / **89（100%）** |
| API-INDEX 引用的唯一 api_id | 79（均存在于 YAML） |
| method/path 与 YAML 不一致的映射 | 0 |
| 空 api_id 的 SC | 0 |

- 每个 operation 都有 `x-api-id`、`summary`、`tags`、`security`、`x-permission` 和唯一 `operationId`。
- 10 个 `x-permission: null` 的 operation 中，4 个 `security: []` 为公开（`API-AUTH-CODE`、`API-AUTH-LOGIN`、`API-AUTH-REFRESH`、`API-REMITTANCE-ACCOUNT-APP-CONFIG-GET`），其余 6 个为“登录即可”（`API-AUTH-LOGOUT`、`API-AUTH-ME`、`API-AUTH-OTP-SEND`、`API-AUTH-OTP-VERIFY`、`API-FILE-UPLOAD-TOKEN`、`API-FILE-PREVIEW`）。其中**用户指定接受例外的 6 个写/认证接口**为：`API-AUTH-LOGIN`、`API-AUTH-REFRESH`、`API-AUTH-LOGOUT`、`API-AUTH-OTP-SEND`、`API-AUTH-OTP-VERIFY`、`API-FILE-UPLOAD-TOKEN`（保持 null，见 §7.3）。
- 所有 89 条 SC 都有至少一条候选映射；不确定项写在 CSV 的 `note` 列。可多操作覆盖的场景，`note` 给出关联 operation；主映射只取一条以保证 `api_id` 可直接回链唯一 `x-api-id`。
- RF-19 裁决（2026-12-20）后，5 个历史扩展操作已在 1.2.0 标注 `x-extension-status: 已纳入正式范围`：`API-USER-CANCELLATION-LIST`、`API-GOODS-DELETE`、`API-SYS-DICT-ITEM-CREATE`、`API-SYS-EXPORT-TASK-CREATE`、`API-REMITTANCE-ACCOUNT-APP-CONFIG-GET`；1.2.0 新增的 `API-AUTH-CODE` 同为公开扩展 op（见 §4）。

## 3. 契约约定

- `openapi: 3.1.0`；`info.x-doc-id: API-001`、`info.spec_version / x-spec-version: 1.2.0`、`info.x-status: 已冻结`（1.2.0 经 2026-12-23 CR 授权）。
- `servers[0].url: /api`（前端代理前缀）；所有 path 为 `/shlx/...`，取自 TDD §5.2 相对路径。operation 的 `x-tdd-method` 与 `x-tdd-path` 保留 TDD 原值，便于回溯；扩展 operation 用 `x-extension` 标注，RF-19 采纳后以 `x-extension-status` 标记“已纳入正式范围”。
- `x-permission`：1.0.0 基线按 TDD §5.2 原样复制（含 `content:...` 等 legacy 前缀）；1.2.0 按 A4 裁决做导出拆分与嵌套只读修正（见 §7）。公开或“登录即可”为 `null`，由 `security` 区分（`[]` = 公开，`bearerAuth` = 需登录）。
- `x-api-id` 规则：`API-<大写资源>-<动作>`，全文唯一；`API-INDEX-001.csv` 的 `api_id` 只引用存在的 `x-api-id`。
- 通用 schema：`R`（`R<T>` 包络）、`TableDataInfo`、`ErrorResponse`、`DraftObject`、`PageQuery`、`ErrorCode`；通用 response：`RSuccess`、`PageSuccess`、`ErrorResponse`、`FileDownloadSuccess`。
- 每个 operation 都有 `200` 成功响应和 `default` 错误响应；列表（`x-api-id` 以 `-LIST` 结尾）引用 `PageSuccess` 并附 `page/pageSize/sortBy/sortOrder` 查询参数。写方法带通用 `DraftObject` 请求体（`required: false`，字段待完善），读方法无请求体。
- `x-assumptions` 共 10 条（ASM-API-01..10），与下文及 YAML `info.x-assumptions` 一致。

## 4. 关键假设（待确认）

1. **路径**：按 D-08 以 `/api` 为 server，将 TDD 相对路径前加 `/shlx` 得暂定物理路径（如 `/api/shlx/universities/{id}`）。本轮没有进一步拆为 `/shlx/<域>/<实体>` 两级；最终域段需架构确认。
2. **合并写法**：顿号并列项逐项展开；省略前缀的后缀接回主路径（如 `/admissions/{stage}` → `/universities/{id}/admissions/{stage}`，`/faculties/{id}` → `/universities/{id}/faculties/{facultyId}`）。collection/detail 的 GET/POST/PUT 按常见 CRUD 展开为列表/详情/创建/更新，且只展开 TDD 行出现过的方法。
3. **响应**：采用 D-08 的 `R<T> {code,msg,data}` 与 `TableDataInfo {code,msg,rows,total}`；**成功 code 暂按 200**（CLAR-009 未决；旧 TDD 为 0）。不使用 legacy 的 `/admin-api/v1` 与 `{code:0,message,request_id,data}/{list,page,pageSize,total}`。`requestId` 为可选兼容占位。
4. **权限码**：`x-permission` 原样保留 TDD §5.2 文案，不擅自加 `shlx:` 前缀（CLAR-017 未决）。
5. **分页/排序**：列表附加 `page`（≥1，默认 1）、`pageSize`（≤100，默认 20）、`sortBy`、`sortOrder`（asc/desc）；筛选与搜索字段待补。
6. **Schema**：所有 operation `x-schema-status: 待完善`，request/response 引用通用占位；字段名、必填、长度、枚举和嵌套结构待 TDD §4 + DATA-001 补全。
7. **错误**：`default` 引用 `ErrorResponse`；错误码沿用 TDD §5.4（40001…70002）。HTTP 状态码/是否以 HTTP 200 承载业务错误的最终口径见 CLAR-009。
8. **参数**：`{id}`、`{facultyId}` 暂定 integer(int64)；`{stage}` 暂定 `bachelor|master`（依据 TDD §4.12 示例）；`{identity}` 取 TDD §4.13 六值；`{code}` 为字符串（枚举待确认）。`X-Request-Id`、`X-Idempotency-Key`、`X-Sensitive-Token` 只在 `components.parameters` 声明，未逐接口强制引用。
9. **扩展操作**：见 §2 的 5 个 `x-extension`。
10. **追溯**：`bdd_id` 沿用 feature 注释的 legacy `BDD-ADM-###`；SC→API 为候选主映射。

## 5. 待确认与仍缺项

| 项 | 当前状态 / 待办 |
|---|---|
| 请求/响应逐字段 schema | ❌ 仍为 `DraftObject` / `R` / `TableDataInfo` 通用占位；须按 TDD §4 + DATA-001 补字段、必填、长度、枚举（GAP-001-06）。 |
| 成功码与分页 | ⚠ CLAR-009 未决；本文暂按 D-08 的 `code=200` 与 `rows/total`。 |
| 权限码前缀 | ⚠ CLAR-017 未决；`x-permission` 用 TDD 原文，未统一成 `shlx:` 或 `content:`。 |
| 字段/枚举与物理表映射 | ⚠ CLAR-007/011 未决；仅保留 TDD 已给枚举/语义。 |
| 查询筛选字段 | ⚠ 只给了 page/pageSize/sortBy/sortOrder；列表筛选、搜索参数待补。 |
| 必带请求头 | ⚠ TDD §5.1 的 X-Request-Id / X-Idempotency-Key / X-Sensitive-Token 只在 components 声明，未逐接口设为 required。 |
| 订单 15 分钟自动取消（SC-031） | ⚠ 由定时任务实现，TDD §5.2 无 HTTP operation；SC 暂映射到人工 `API-ORDER-CLOSE`，自动任务契约待补（原 traceability api_hint 为 XXL-Job orderTimeoutCancel）。 |
| 公告发布/关闭（SC-053） | ⚠ TDD §5.2 无公告接口；SC 暂映射概览 `API-DASHBOARD-OVERVIEW`。 |
| App 侧接口 | ⚠ 不在本管理端契约范围；仅补了 BDD SC-047 需要的 `API-REMITTANCE-ACCOUNT-APP-CONFIG-GET` 扩展占位。 |
| 指标口径发布/冻结（SC-086） | ⚠ 无接口，暂映射 `API-METRIC-DEFINITION-LIST`。 |
| 扩展操作（RF-19） | ✅ 5 个历史 `x-extension` 经 RF-19 裁决纳入正式范围，已标 `x-extension-status`；1.2.0 新增 `API-AUTH-CODE` 同为公开扩展 op。 |
| 登录加密/错误码与后端实现差异 | ⚠ 1.2.0 按真实后端（RuoYi-Vue-Plus 风格）回写加密流程与 snake_case 响应；但后端当前 `SaTokenExceptionHandler`/`GlobalExceptionHandler` 实际返回 **401/403**，尚无 `40101/40102/40301` 业务码。契约按 TDD V1.1 §5.4 冻结语义登记目标码，并在 YAML `x-auth-contract.error_code_alignment` 标注“待后端对齐”，**未谎称已实现**。 |
| 审计表物理名 | ✅ API 字段文档统一为物理表 `sys_oper_log`（依据 DDL-REVIEW-001 R-07、DATA-001-DDL-002 §5.2）；DATA-001/SDD-001/mapping CSV 仍含旧名 `sys_operation_log`，属被禁改文件，待独立 DATA/SDD CR。 |
| TC-045/TC-055 前置 | ⚠ 用户要求“按冻结矩阵改 CR”，但本任务禁止改 TC/MATRIX/BDD；未在本 PR 修改，需独立测试 CR 处理（见 §8 未决）。 |
| 自动化/实现验证 | ❌ 本任务只交契约文档与门禁；无实现、无 TC 执行、无 EVD；MATRIX 的 api_id 未改（按任务要求）。 |

未契约化/待补的接口候选：订单超时任务、公告管理、App 端接口、指标口径版本发布与审批、部分列表筛选参数、RF-17 的 search/switches/invite/about 发布与版本接口（B-03 候选，本版不新增 op）。另：`GET /dashboard/funnel` 与 `GET /analytics/*` 存在语义重叠，以 TDD §5.2 原样保留，是否合并待评审。

## 6. 1.2.0 契约回写明细（2026-12-23，用户 A7/C6 批准）

### 6.1 公开验证码与登录加密契约（A7）

- **新增 `GET /shlx/auth/code`**：`x-api-id=API-AUTH-CODE`、`operationId=apiAuthCode`、`tags=[auth]`、`security=[]`、`x-permission=null`、`x-extension=true`，并标 `x-extension-status=已纳入正式范围（RF-19 同类）`。返回 `CaptchaResponse{captchaEnabled, uuid, img}`（`img` 为 Base64 图片），字段以后端 `CaptchaVo` 为准；字段级说明见 FIELDS-001 §3.10。
- **`POST /shlx/auth/login`（API-AUTH-LOGIN）**：
  - 明文 JSON 字段（`PasswordLoginBody`）：`tenantId`、`username`、`password`、`code`、`uuid`、`clientId`、`grantType`（后端实际无 `mfaCode`/`captchaCode`/`captchaUuid`，旧 FIELDS 设计字段已更正）。
  - 请求头 `encrypt-key`：RSA 公钥加密随机 AES 密钥（Base64）；请求体为 AES-128-ECB/PKCS5Padding 加密后的 Base64 密文（`@ApiEncrypt`，`CryptoFilter` 仅在带 `encrypt-key` 头时解密；缺头且接口要求加密时后端抛 403「没有访问权限，请联系管理员授权」）。流程与示例见 YAML `x-auth-contract.encryption` 与 FIELDS-001 §3.1。
  - 响应 `LoginResponse` 用 Jackson `@JsonProperty` 输出 **snake_case**：`access_token`、`refresh_token`、`expire_in`、`refresh_expire_in`、`client_id`、`scope`、`openid`（当前 `PasswordAuthStrategy` 实际仅回填 `access_token/expire_in/client_id`，其余可能为 null，已在契约标注）。
- 错误语义（YAML `x-error-codes` 与 `x-auth-contract.error_code_alignment`）：
  - `40101` 令牌无效/已过期或未登录（TDD V1.1 §5.4：未登录或令牌无效，含无令牌/已吊销）；
  - `40102` 令牌过期；
  - `40301` 无权限访问。
  - **实现缺口（如实记录，未谎称已落地）**：后端 `SaTokenExceptionHandler` 当前对 `NotLoginException` 回 `code=401`「认证失败，无法访问系统资源」，对 `NotPermissionException/NotRoleException` 回 `code=403`「没有访问权限，请联系管理员授权」；`40101/40102/40301` 需后端在异常处理/登录策略对齐，属独立实现任务。

### 6.2 审计表统一为 `sys_oper_log`（A7，FIELDS-002 §2.20）

FIELDS-002 §2.20 来源表由旧名 `sys_operation_log` 改为物理表 **`sys_oper_log`**（依据 DDL-REVIEW-001 R-07、DATA-001-DDL-002 §5.2）。核心列映射：

| API 字段（camelCase） | 物理列（snake_case） | 说明 |
|---|---|---|
| `logId` | `oper_id` | 主键 |
| `operatorName` | `oper_name` | 操作人姓名 |
| `ip` | `oper_ip` | 操作 IP |
| `createdAt` | `oper_time` | 操作时间 |
| `success` | `status` | **0=成功、1=异常**（R-08 保持 `int(1)`；旧 TDD `result` 列未采纳），由 `status` 映射布尔 |

另同步：`requestMethod=request_method`、`requestPath=oper_url`、`errorMsg=error_msg`、`durationMs=duration_ms`；`operator_id/module/action/biz_type/biz_id/permission_code/request_id/before_json/after_json/diff_json/user_agent` 为 R-07 新增扩列。FIELDS-002 §2.9/§2.10 及叙述、FIELDS-006 相关段落一并更正。

> 禁改文件仍含旧表名：`DATA-001.md`、`DATA-001-DDL-002.md`、`DATA-001-mapping.csv`、`SDD-001.md` 中仍出现 `sys_operation_log`；本 PR 按范围未改，建议随后续 DATA/SDD CR 统一。

### 6.3 RF（C6）落实

- **RF-19**：5 个历史 `x-extension`（`API-USER-CANCELLATION-LIST`、`API-GOODS-DELETE`、`API-SYS-DICT-ITEM-CREATE`、`API-SYS-EXPORT-TASK-CREATE`、`API-REMITTANCE-ACCOUNT-APP-CONFIG-GET`）在 YAML 加 `x-extension-status: 已纳入正式范围（RF-19，2026-12-20 裁决；API-001 1.2.0 回写）`。
- **RF-06**：证件有效期 `idValidFrom/idValidUntil`（学生 §2.27、教师 §2.29）、导出进度 `ExportTaskItem.progressPercent`、导出状态新增 `rejected` 及驳回说明，在 FIELDS-002 标注采纳；物理列随 DATA-001 1.2.0。
- **RF-16**：售后 `after_sale_record` 子表/records 字段在 FIELDS-006 标注采纳（物理表为 DATA 候选 A-04）。
- **RF-17**：`message_record.channel`、`message_template.publishedAt`、`app_config_version.updatedAt`、`push_task.filteredCount/estimatedReachCount/pushCategory` 及 `home/{identity}` 的 `default/all` 约定、`scheduled` 态在 FIELDS-007 标注采纳（A-05/A-06）；search/switches/invite/about 的发布/版本接口仍为 B-03 候选，**本版不新增 op**，不伪称草稿发布链路已实现。
- **RF-12**：`rate_rule_regression_run/rate_rule_base_config/translation_config/city_config` 四表在 FIELDS-005 标注为 DATA-001 1.2.0 候选（A-03）；`rate_rule_version.updatedAt` 按裁决以 `createdAt` 兜底，不新造列。
- **RF-03**（枚举入字典种子）：属种子/字典侧，不在本 API YAML 改动范围；保持原枚举契约，落地由 RBAC/字典 CR 承接。
- 无法在 API 侧判定或属后端/数据/测试的 RF 项（如 RF-09 批量、RF-14 指标发布等新增接口）维持原 backlog，未编造实现。治理文档 `RF-RESOLUTIONS-001.md`、`RF-ADDENDUM-001.md`、`API-FIELDS-REVIEW-001.md` 已追加 2026-12-23 采纳注记（不改原裁决）。

## 7. A4 权限改制与最终唯一码集合

### 7.1 导出拆分（用户明确）

| x-api-id | 方法/路径 | 改制前 | 改制后 | 依据 |
|---|---|---|---|---|
| `API-SYS-EXPORT-TASK-CREATE` | POST `/shlx/sys/export-tasks` | `sys:export:view` | **`sys:export:apply`** | 导出申请/创建任务 |
| `API-SYS-EXPORT-TASK-DOWNLOAD` | GET `/shlx/sys/export-tasks/{id}/download` | `sys:export:view` | **`sys:export:approve`** | 导出审批/下载类（与 approve/reject 同码） |

- `API-SYS-EXPORT-TASK-APPROVE` / `API-SYS-EXPORT-TASK-REJECT` 本就是 `sys:export:approve`；导出任务列表 `API-SYS-EXPORT-TASK-LIST` 保留 `sys:export:view`。
- 影响：`sys:export:apply` 为**新增**唯一码；`sys:export:view` 仍被列表使用、`sys:export:approve` 已存在，故无码被删除。唯一非空码由 1.1.0 的 **130** 变为 **131**（见 §7.5 说明，与用户口径 130 的差异原因）。

### 7.2 只读冲突：18 个 role_grant 单元的 view 替代

`PERMISSION-MAP-001.md` §4.5 登记 **18 个只读角色授权冲突单元**（17 个确切 seed 码 + 1 个 `content:*:edit` 通配格展开为 12 个具体码）。这些冲突的**授权替换发生在角色种子/`sys_role_menu` 侧**（RBAC agent 按 §4.5 落库），API 契约侧的职责是确保每个资源的 GET 列表/详情挂载对应 `*:view`、且 view 码真实存在。核验结果：除两个嵌套读接口误挂编辑码外，其余 GET 均已正确使用 view 码。

| §4.5 只读 seed 码 | 候选 view 替代（API 已存在并挂载于 GET） |
|---|---|
| `content:*:edit`（通配，展开 12 码） | `content:case:view`、`content:credit:view`、`content:faculty:view`、`content:hot:view`、`content:league:view`、`content:lecture:view`、`content:major:view`、`content:plan:view`、`content:project:view`、`content:ranking:view`、`content:source:view`、`content:university:view` |
| `ugc:post:moderate` | `ugc:post:view` |
| `ugc:report:handle` | `ugc:report:view` |
| `ugc:appeal:review` | `ugc:appeal:view` |
| `exam:rule:publish` | `exam:rule:view` |
| `exam:other:edit` | `exam:other:view` |
| `exam:ai:edit` | `exam:ai:view` |
| `crm:appointment:update` | `crm:appointment:view` |
| `crm:lead:update` | `crm:lead:view` |
| `trade:goods:edit` | `trade:goods:view` |
| `trade:order:ship` | `trade:order:view` |
| `trade:aftersale:edit` | `trade:aftersale:view` |
| `growth:coupon:edit` | `growth:coupon:view` |
| `finance:remittance:review` | `finance:remittance:view` |
| `finance:remittance:recheck` | `finance:remittance:view` |
| `sys:param:edit` | `sys:param:view` |

本版在 API 侧实际修正的“GET 误挂写码”共 **2** 个（其余只读资源的 GET 原本就是 view，无需改）：

| x-api-id | 方法/路径 | 改制前 | 改制后 |
|---|---|---|---|
| `API-OTHER-TEST-QUESTION-GET` | GET `/shlx/other-tests/{id}/questions` | `exam:other:edit` | `exam:other:view` |
| `API-OTHER-TEST-BAND-GET` | GET `/shlx/other-tests/{id}/bands` | `exam:other:edit` | `exam:other:view` |

> 说明：`API-COMMENT-LIST`（`ugc:comment:moderate`）、`API-DISCUSSION-LIST`（`ugc:discussion:moderate`）是审核队列列表，§4.5 未将其列入 18 个冲突，且无对应独立 view 码；本版保持不变，如需“只读审核查看”码由后续 RBAC/权限 CR 决定，不擅自新增。

### 7.3 6 个 `x-permission: null` 写/认证接口（接受例外，保持 null）

| x-api-id | 方法/路径 | security | 例外原因 |
|---|---|---|---|
| `API-AUTH-LOGIN` | POST `/shlx/auth/login` | `[]` 公开 | 登录前无令牌；A7 加密登录 |
| `API-AUTH-REFRESH` | POST `/shlx/auth/refresh` | `[]` 公开 | 刷新令牌（令牌本身即凭证） |
| `API-AUTH-LOGOUT` | POST `/shlx/auth/logout` | bearerAuth | 登录即可（令牌注销） |
| `API-AUTH-OTP-SEND` | POST `/shlx/auth/otp/send` | bearerAuth | 登录即可（当前用户发送 OTP） |
| `API-AUTH-OTP-VERIFY` | POST `/shlx/auth/otp/verify` | bearerAuth | 登录即可（当前用户校验 OTP） |
| `API-FILE-UPLOAD-TOKEN` | POST `/shlx/files/upload-token` | bearerAuth | 登录即可（获取上传凭证，非业务写权限） |

另有 4 个 null 读/公开接口不在“6 个写接口”口径内，一并登记：`API-AUTH-CODE`、`API-REMITTANCE-ACCOUNT-APP-CONFIG-GET`（均 `security:[]`）、`API-AUTH-ME`、`API-FILE-PREVIEW`（均 bearerAuth）。全量 null 共 10 个。

### 7.4 通配符

`PERMISSION-MAP-001.md` §4.3 的 2 个通配 seed 码（`content:*:edit`、`content:*:publish`）**不是 API 值**。1.0.0 基线 YAML 中已无任何 `*` 形式的 `x-permission`（本版脚本复核为 0），19 个展开具体码已挂载：`content:{case,credit,faculty,hot,league,lecture,major,plan,project,ranking,source,university}:edit`（12）与 `content:{credit,lecture,major,plan,project,ranking,university}:publish`（7）。通配→具体的角色种子替换由 RBAC 侧执行，本 PR 无 API 改动。

### 7.5 最终唯一非空 `x-permission` 码：131 个（完整清单）

> 计数口径：对 283 个 operation 的 `x-permission` 去重、剔除 null。1.1.0/HEAD 实测为 **130**；本版仅净增 `sys:export:apply`（导出拆分），未删除任何码，故为 **131**。用户口径“130 个全建 sys_menu F 权限点”对应导出拆分前的 130；**RBAC 种子侧需同步新增 `sys:export:apply` 权限点**，并以本清单作为两端一致性基线。若主控/RBAC 判定导出申请应复用既有 `sys:export:view`（不新增码），则回退该改动后为 130；此为唯一数量差异来源，未凑数。

```text
analytics:export
analytics:view
cert:change:review
cert:change:view
cert:offer:review
cert:offer:view
cert:student:review
cert:student:view
cert:teacher:review
cert:teacher:view
config:about:edit
config:about:view
config:home:edit
config:home:publish
config:home:view
config:invite:edit
config:invite:view
config:search:edit
config:search:view
config:switch:edit
config:switch:view
content:case:edit
content:case:review
content:case:view
content:credit:edit
content:credit:publish
content:credit:view
content:faculty:edit
content:faculty:view
content:hot:edit
content:hot:view
content:league:edit
content:league:view
content:lecture:edit
content:lecture:publish
content:lecture:view
content:major:edit
content:major:publish
content:major:view
content:plan:edit
content:plan:publish
content:plan:view
content:project:edit
content:project:publish
content:project:view
content:ranking:edit
content:ranking:publish
content:ranking:view
content:source:edit
content:source:view
content:university:export
content:university:import
content:university:publish
content:university:view
crm:appointment:update
crm:appointment:view
crm:lead:update
crm:lead:view
dashboard:view
exam:ai:edit
exam:ai:view
exam:other:edit
exam:other:publish
exam:other:view
exam:record:view
exam:rule:edit
exam:rule:publish
exam:rule:view
exam:translation:edit
exam:translation:view
finance:account:edit
finance:account:view
finance:remittance:recheck
finance:remittance:review
finance:remittance:view
growth:coupon:edit
growth:coupon:grant
growth:coupon:publish
growth:coupon:view
growth:points:adjust
growth:points:approve
growth:points:edit
growth:points:view
message:agreement:edit
message:agreement:view
message:cs:edit
message:cs:view
message:push:edit
message:push:view
message:record:view
message:template:edit
message:template:view
sys:approval:approve
sys:approval:view
sys:audit:view
sys:dict:edit
sys:dict:view
sys:export:apply
sys:export:approve
sys:export:view
sys:param:edit
sys:param:view
sys:role:edit
sys:role:view
sys:user:edit
sys:user:view
trade:aftersale:edit
trade:aftersale:view
trade:goods:edit
trade:goods:publish
trade:goods:view
trade:order:ship
trade:order:update
trade:order:view
ugc:appeal:review
ugc:appeal:view
ugc:city:edit
ugc:comment:moderate
ugc:discussion:moderate
ugc:post:feature
ugc:post:moderate
ugc:post:view
ugc:report:handle
ugc:report:view
ugc:sensitive:edit
ugc:sensitive:view
ugc:topic:edit
ugc:topic:view
user:status
user:view
```

## 8. 校验与未决项

### 8.1 门禁（2026-12-23，worktree 根执行）

命令（依赖目录按主控给定注入，不入仓库）：

```bash
PYTHONPATH="<agent>/pydeps" bash scripts/ai-gates/run_all.sh
```

真实结果：**exit 0，`ALL DOC GATES PASS`**。关键输出：

```text
== matrix (draft structural) ==
通过：194 行，0 个警告
== coverage docs ==
全部 REQ: 165（ADM 80 + APP 85）；矩阵覆盖 REQ: 165；缺: 0
全部 NFR: 20；矩阵覆盖 NFR: 20；缺: 0
feature files: 36；SC tags: 174；scenarios: 174；矩阵 SC: 174
矩阵行: 194；result={'未执行': 192, '通过': 2}；没有 evd_id 的行: 192；没有 api_id 的行: 20
缺核心行的 REQ: 0
PASS(docs): 全量 REQ/NFR 覆盖、核心标记、SC/TC 一致性通过
== docs structure ==
md=79 baseline_frozen_docs=29 work_docs=48 features=36 scenarios=174 SCtags=174
PASS: frontmatter / frozen status / links / feature headers
== I1-01 system config seeds ==
PASS: 12 SHLX sys_config seeds in base/full
== I1-02 RBAC seeds ==
PASS: 9 SHLX roles, 35 permission points, 127 role_menu grants (base/full identical)
== API field supplements ==
PASS: 283 API-001 operations covered by field-level supplements (283/283), pointers + FIELD-MAP verified
== openapi ==
docs/02-design/API-001.yaml: openapi=3.1.0 paths=209 ops=283 unique_xapiid=283
docs/02-design/API-002-app.yaml: openapi=3.1.0 paths=138 ops=155 unique_xapiid=155
docs/02-design/API-INDEX-001.csv: rows=89 missing_refs=0
docs/02-design/API-INDEX-002.csv: rows=85 missing_refs=0
PASS: OpenAPI valid + x-api-id + index refs
ALL DOC GATES PASS
```

其中冻结矩阵由 `docs/03-quality/check_matrix.py docs/03-quality/MATRIX.csv --docs docs --stage frozen --version 1.0.0` 执行，194 行结构校验通过（本 PR 未改 MATRIX/TC/BDD）。

> 门禁脚本维护说明（**超出任务列举的 docs 白名单，需评审知悉**）：`scripts/ai-gates/check_api_field_supplements.py` 原将期望 op 数硬编码为 282（docstring、`x-field-contracts.coverage` 断言、FIELD-MAP 行数断言三处）。新增 `API-AUTH-CODE` 后必须改为 283，否则门禁无法通过。本次将期望值改为由实际解析的 ops 数派生（并额外校验 `info.x-api-id-count`、`x-field-contracts.total`），**未放宽任何一致性校验**（仍强制 coverage=total=实际 op 数、FIELD-MAP 行数与 api_id 集合完全相等、每 op 有 FIELDS 标题与指针）。该脚本不在用户“只改这些文件”清单内，若要求严格仅改 docs，需另行决定：要么接受此必要脚本修复，要么放弃新增 op（与 A7 冲突）。

### 8.2 未完成 / 存疑（不编造、不越权改）

1. **40101/40102/40301 后端未实现**：当前 `SaTokenExceptionHandler`/`GlobalExceptionHandler` 仍回 401/403 与中文 msg；契约已登记目标码与对齐缺口，需后端异常处理 CR。
2. **TC-045/TC-055 前置与冻结矩阵**：用户要求按冻结矩阵改，但本任务明确禁止改 `TC-*`/`MATRIX.csv`/BDD；未改，需独立测试 CR（建议连同 `check_matrix.py` 冻结 1.0.0 校验一起走）。
3. **旧审计表名在禁改文件中仍存在**：`DATA-001.md`、`DATA-001-DDL-002.md`、`DATA-001-mapping.csv`、`SDD-001.md` 仍写 `sys_operation_log`；本 PR 只修 FIELDS-002/006 与 YAML 口径，DATA/SDD 需后续 CR（R-07 已要求物理表 `sys_oper_log`）。
4. **权限数量 130 vs 131**：导出拆分新增 `sys:export:apply`；需 RBAC 种子侧（另一 agent）同步建 F 权限点并按角色授权，两端最终集合以 §7.5 的 131 码为准；若评审决定不拆 apply，应回退本 PR 的两处导出改制并回到 130。
5. **18 个只读冲突的角色种子替换**：API 侧 view 码已齐备且 GET 已挂载；`sys_role_menu`/`permission_matrix.csv` 的只读格改授 view 属 RBAC 种子与 `PERMISSION-MAP-001`（禁改）范围，由 RBAC agent 落地。
6. **API-INDEX 未加验证码行**：`API-INDEX-001.csv` 是 SC→API 映射（89 行），当前无验证码 SC；无冻结 SC 依据时不臆造映射，故保持 89 行。`API-AUTH-CODE` 已通过 `API-001-FIELD-MAP.csv` 与 FIELDS-001 §3.10 覆盖。
7. **RF-03 字典种子、RF-09/14/17 新增接口、RF-12/16/17 物理表/新表**：属字典/后端/DATA 范围，本 API PR 仅做字段与裁决采纳标注，未新增未裁决 op、未改 DATA。
8. **加密实现细节**：RSA 公钥/私钥与 `encrypt-key` 头名、AES-128-ECB/PKCS5Padding、Base64 均按 `application.yml` 与 `CryptoFilter`/`DecryptRequestBodyWrapper` 真实代码记录；私钥不外贴，需在安全配置中管理。

## 9. 校验（历史，2026-12-17，1.0.0 基线）

> 以下为 1.0.0 冻结时的手工校验记录（208 path / 282 op）；1.2.0 的门禁结果见 §8.1。

依赖安装（临时目录，不入仓库）：

```bash
python3 -m pip install -q --target /tmp/slx-api-validation pyyaml openapi-spec-validator
```

OpenAPI 3.1 schema 校验命令：

```bash
PYTHONPATH=/tmp/slx-api-validation python3 - <<'PY'
import yaml
from openapi_spec_validator import validate
d = yaml.safe_load(open("docs/02-design/API-001.yaml", encoding="utf-8"))
validate(d)
print("OK: OpenAPI 3.1.0 schema valid")
print("paths=%d operations=%d" % (len(d["paths"]), sum(1 for item in d["paths"].values() for k in item if k in ("get","post","put","delete","patch","head","options","trace"))))
PY
```

结果：`OK: OpenAPI 3.1.0 schema valid`；`paths=208 operations=282`（exit 0）。

附加结构检查（同次执行）：282 个 operation 均有 `summary/tags/security/x-permission/operationId`，282 个 `x-api-id` 唯一且匹配 `API-<大写资源>-<动作>`；CSV 89 行、89 个 SC、无空 api_id、79 个引用 api_id 全部存在、method/path 与 YAML 0 不一致。结果：`ALL REQUIREMENTS OK: operations=282 unique x-api-id=282 paths=208` / `COVERAGE OK 89/89`。
