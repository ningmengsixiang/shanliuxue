# I1-05 操作日志（审计留痕）后端切片（WIP）

- 日期：2026-12-23
- 对应：I1-05 操作日志（审计留痕）/ REQ-ADM-077（ADM-M15-04）/ SC-044 / TC-044 / API-SYS-AUDIT-LOG-LIST
- 基线：`c1e4c95`（`feat/i1-04-admin-user`，I1-04 后台账号接口）
- 分支：`feat/i1-05-audit-log`（独立 git worktree，仅在该 worktree 内改动与提交）
- 状态：**数据层（12 列 + 2 索引，幂等差值脚本，base/full 同步）、领域/切面/异步落库与脱敏、只读查询接口、契约+集成测试均已完成并真实跑通；新增 Shlx 契约测试已入 CI；文档门禁全绿。未做前端审计页、login-logs / sensitive-access-logs / export-tasks / approval；未登记 EVD、未改冻结基线与 MATRIX。**

> 说明：本切片只做后端查询与留痕闭环。TC-044 的 HTTP 级验收/EVD 由主控统一安排，本报告的集成测试通过 `MockHttpServletRequest` 直接调用 Controller 代理 + 真实 MySQL/Redis 完成，不等同于带网关/真实 HTTP 的 EVD。

## 1. 实现范围

### 1.1 数据层（按 DDL-REVIEW-001 R-07~R-10 采纳）

`sys_oper_log` 在模板既有 18 列（含 `title/business_type/oper_name/status/oper_time/cost_time` 等）基础上新增 12 列，全部 `NULL`（不设业务 DEFAULT，R-02/R-12）：

| 列 | 类型 | 来源/口径 |
| --- | --- | --- |
| `operator_id` | BIGINT NULL | 登录用户 `userId`；未登录/上下文异常时留空 |
| `module` | VARCHAR(50) NULL | `@Log.title()` |
| `action` | VARCHAR(20) NULL | `@Log.businessType().name()`（枚举名，如 `INSERT/UPDATE`） |
| `biz_type` | VARCHAR(50) NULL | 业务对象类型，如 `sys_user/sys_dict_type/sys_dict_data/sys_config` |
| `biz_id` | BIGINT NULL | 业务对象 ID；批量/无单一对象（如系统参数批量更新）为 NULL |
| `permission_code` | VARCHAR(80) NULL | 目标方法 `@SaCheckPermission` 的首个权限码 |
| `request_id` | VARCHAR(64) NULL | 请求头 `X-Request-Id`，截断 64 |
| `before_json` | JSON NULL | 变更前快照（写前脱敏） |
| `after_json` | JSON NULL | 变更后快照（写前脱敏） |
| `diff_json` | JSON NULL | 字段级差异 `{字段:{before,after}}`（写前脱敏） |
| `user_agent` | VARCHAR(255) NULL | 请求头 `User-Agent`，截断 255 |
| `duration_ms` | INT NULL | 本次请求耗时毫秒；旧事件/非 Shlx 链路缺省时由 `cost_time` 兜底 |

索引：

- `idx_sys_oper_log_bt_bi (biz_type, biz_id)`
- `idx_sys_oper_log_oi_ot (operator_id, oper_time)`

模板列与既有索引全部保留（R-07：不以 `module/action` 替换 `title/business_type`）。

### 1.2 领域层 / 切面 / 异步落库

- `SysOperLog` 实体、`SysOperLogBo`、`SysOperLogVo` 各增加上述 12 个字段映射（JSON 列以 String 承载，VO 不额外加 Excel 导出注解）。
- `OperLogEvent` 增加 12 字段；`SysOperLogServiceImpl.recordOper`（`@EventListener` 异步）在 `durationMs` 为空时回退 `costTime`，随后走既有 `insertOperlog`。
- `LogAspect` 在成功/异常共用的 `handleLog` 中调用新增 `fillAuditExtension`：
  - `operator_id`←`LoginHelper.getUserId()`（异常吞掉，不影响模板主流程）；
  - `module`←`@Log.title`、`action`←`businessType.name()`；
  - `permission_code`←目标方法反射读取 `@SaCheckPermission.value()[0]`（截断 80）；
  - `request_id`/`user_agent`←请求头（截断 64/255）；
  - `duration_ms`←`StopWatch` 耗时；
  - `biz_type/biz_id/before/after/diff`←`AuditLogContext`；
  - 业务上下文未给 `bizId` 时，回退解析 Spring MVC 路径变量 `id`（或首个纯数字路径变量）。
  - `finally` 中无论成功失败 `AuditLogContext.clear()`，避免线程池复用串号。
- **未扩展 `@Log` 注解**（任务允许的二选一）：采用「`ruoyi-common-log` 提供审计上下文 ThreadLocal，由 Shlx 业务服务在写前后写入快照」方案；`@Log(excludeParamNames)` 与既有 `@Log` 行为不变，其他模块日志仍按原逻辑落库（新扩展字段对它们多为 NULL，`operator_id/module/action/request_id/UA/duration` 由切面通用采集）。

### 1.3 快照写入点（覆盖现有 Shlx 写接口）

`AuditLogContext.record(bizType, bizId, before, after)` 由以下服务在写前读旧值、写后读新值并落快照：

- 后台账号 `ShlxSysUserService`：创建（before=null）、更新、停用/状态变更、重置密码；
- 字典 `ShlxSysDictService`：字典类型新增/修改、字典数据新增/修改；
- 系统参数 `ShlxSystemParamService.updateAll`：批量更新，`biz_type=sys_config`、`biz_id=null`（无单一对象 ID，见边界）。

账号快照口径：

- 不包含明文/密文密码字段（`userAuditSnapshot` 显式剔除 `password` 等）；手机号取业务侧掩码 `phoneMasked`，邮箱业务侧掩码（如 `z***@domain`），不回传明文。
- 字典/参数快照复用各自的 `readExtJson`（扩展 JSON 同样经过递归脱敏）。

### 1.4 脱敏与不可变（DATA-001 §6.1 / §6.2）

- 新增 `AuditLogContext`：递归遍历 Map/List；键名（小写包含匹配）命中 `password/passwd/pwd/secret/token/apikey/api_key/phone/mobile/tel/idcard/id_no/idno/cert_no/certno/bank/cardno/card_no/account_no/email/mail` 且值为非空、未含 `*` 的字符串时替换为 `***`；已掩码值（如 `138****5678`）与空串保留，避免二次掩码丢可读性。
- 脱敏发生在**写入前**（`record` 内），`before/after/diff` 均为脱敏后的 JSON；`@Log(excludeParamNames)` 继续对模板入参日志生效，是第一道防线，本类是最后一道防线。
- 本切片**不提供任何新增/修改/删除/清空日志的接口或 Service 方法**；新增 Controller 仅 `GET`。模板自带的 `/monitor/operlog` 删除/清空端点未在本切片移除（见边界 6）。

### 1.5 查询接口（API-SYS-AUDIT-LOG-LIST）

`ShlxSysAuditLogController`：

- `GET /shlx/sys/audit-logs`，类/方法级 `@SaCheckPermission("sys:audit:view")`（菜单 3034，I1-02 已种子化）；
- 返回 `R<TableDataInfo<ShlxAuditLogItemVo>>` 语义的 `TableDataInfo`（`rows` + `total`）；
- `ShlxAuditLogItemVo` 为 §2.20 的 **20 个字段**：`logId, operatorId, operatorName, module, action, bizType, bizId, permissionCode, requestMethod, requestPath, requestId, beforeJson, afterJson, diffJson, ip, userAgent, success, errorMsg, durationMs, createdAt`；ID 类字段（`logId/operatorId/bizId`）按契约以 **String** 返回，JSON 快照以 `Map` 返回。

查询参数（§6.1 + 分页/排序）：`operatorId, operatorName, module, action, bizType, bizId, permissionCode, requestId, success, createdAtFrom, createdAtTo, keyword, page, pageSize, sortBy, sortOrder`。

实现口径：

- 精确匹配：`module/action/bizType/permissionCode/requestId`；`operatorId/bizId` 按 Long 解析后精确匹配。
- 模糊：`operatorName` 对 `oper_name`；`keyword` 对 `oper_name/request_id/biz_type/oper_url` 模糊，并对 `CAST(biz_id AS CHAR)` 模糊（对应文档“操作人/对象/请求 ID”，`oper_url` 为请求路径补充）。
- `success` 由模板 `status` 映射：`status=0 → true`，其余（1=失败）→ `false`；同时接受 `true/false/1/0`。
- 时间：`createdAtFrom/createdAtTo` 支持 ISO-8601 带偏移、`LocalDateTime`、`yyyy-MM-dd HH:mm:ss`、`yyyy-MM-dd`（按系统时区），**含边界**；底层列 `oper_time`。
- 分页：`page` 默认 1；`pageSize` 默认 20、范围 1–100；排序白名单 `createdAt/operatorId/module/action/bizType/bizId/permissionCode/requestId/durationMs/logId`（兼容 snake_case 键），默认 `oper_time DESC, oper_id DESC` 稳定兜底；非法 `page/pageSize/sortBy/sortOrder/数字 ID/success/日期` 统一抛 `ServiceException(..., 40001)`。
- 查询在 `DataPermissionHelper.ignore(...)` 内执行（与 I1-04 账号服务一致），访问控制由 `@SaCheckPermission` 承担。

## 2. DDL 差值与本地验证

差值脚本（可重复执行，`information_schema` 判定列/索引存在即 no-op，逐列 `AFTER` 链保证列序）：

- `shanliuxue-admin/reports/validation/I1-05-操作日志DDL差值.sql`

同步建表段（base/full 必须一致）：

- `shanliuxue-admin/backend/script/sql/base/ry_vue_5.X.sql`：`sys_oper_log` 建表增加 12 列与 2 索引；
- `shanliuxue-admin/backend/script/sql/full/ry_vue_5.X.sql`：同一建表段同步；并把 `sys_oper_log` 的单行位置 `INSERT` 改为**显式 18 个原始列名**（新增 12 列默认 NULL），避免加列后 `Column count doesn't match`（1136）。

本地 MySQL 8.0（`-h127.0.0.1 -uroot -proot --default-character-set=utf8mb4 shanliuxue_admin`，仅改 `sys_oper_log` 结构，不动其他表/数据）：

- 对已存在旧表的 `shanliuxue_admin` **连续执行 2 次差值脚本，exit 均为 0**：首次补齐 12 列（`ORDINAL_POSITION` 19–30）与 2 个索引，第二次全部 no-op（输出 `SELECT 1`）。
- 列终态核验：`operator_id bigint`、`module varchar(50)`、`action varchar(20)`、`biz_type varchar(50)`、`biz_id bigint`、`permission_code varchar(80)`、`request_id varchar(64)`、`before_json/after_json/diff_json json`、`user_agent varchar(255)`、`duration_ms int`；索引 `idx_sys_oper_log_bt_bi(biz_type,biz_id)`、`idx_sys_oper_log_oi_ot(operator_id,oper_time)`。

空库 fresh import + 差值（临时库，验证后已 DROP）：

- 新建 `slx_i105_base` / `slx_i105_full`：`base/ry_vue_5.X.sql` 与 `full/ry_vue_5.X.sql` 导入均 exit 0、无 error；
- 导入后 `sys_oper_log`：base 0 行、full 66 行（显式列名 INSERT 成功）；两库均为 **30 列、2 个新索引**；
- 对两个临时库再跑差值脚本，exit 0（建表已含新列，全部 no-op）；
- 验证结束 `DROP DATABASE slx_i105_base/slx_i105_full` 完成。

## 3. 测试（真实执行结果）

JDK17：`JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home`。
Maven 离线：`mvn -o -Duser.home=/tmp/slx-i1-04-home -Dmaven.repo.local=/tmp/slx-m2-links/repository -pl ruoyi-admin -am -DskipTests=false ...`（`-am` 联动构建 ruoyi-common/ruoyi-system；必须显式 `-DskipTests=false`，否则测试被静默跳过）。

### 3.1 新增审计测试

`-Dtest=ShlxSysAuditLogContractTest,ShlxSysAuditLogIntegrationTest`，**exit 0；Tests run: 6, Failures: 0, Errors: 0**。

- `ShlxSysAuditLogContractTest`（3 例，纯契约/反射，不连库）：
  1. `listEndpointExposesExpectedPathAndPermission`：`GET /shlx/sys/audit-logs` 且方法带 `@SaCheckPermission("sys:audit:view")`；
  2. `noWriteOrDeleteOrUpdateEndpointsExist`：控制器不存在任何 POST/PUT/DELETE/PATCH 写、改、删、清空日志端点；
  3. `auditLogItemHasAllTwentyContractFields`：`ShlxAuditLogItemVo` 含 §2.20 全部 20 个字段。
- `ShlxSysAuditLogIntegrationTest`（3 例，`@SpringBootTest` 真实 MySQL；`@BeforeEach TenantHelper.setDynamic("000000")`，`@AfterEach` 按 `request_id LIKE 'IT-I105-%'` 清理日志并物理删除测试账号/角色关联）：
  1. `filtersPaginationSortSuccessMappingAndJsonSnapshots`：6 行构造数据的 keyword/分页/精确过滤/姓名模糊/success 映射/时间含边界/排序白名单/字段适配/JSON 快照与手机号掩码；
  2. `invalidParametersThrow40001`：page、pageSize、非数字、非法排序字段/方向、非数字 operatorId/bizId、非法 success、非法日期均抛 `ServiceException` 且 code=40001；
  3. `logAspectCapturesRequestPermissionSnapshotAndMasks`：真实 Controller 代理 + `@Log` 切面 + 异步事件；创建/更新链路断言 `operator_id=1`、`module/action/permission_code/request_id/user_agent(截断 255)/biz_type/biz_id/status/duration_ms` 落库，`after_json` 含用户名且手机号为 `139****5678`、无明文手机号与初始密码，`before/after/diff` 真实反映改名。

测试基建备注（供后续切片复用）：`oper_id` 非自增，原生插入需显式给雪花风格 ID；测试线程需显式绑定 Sa-Token 上下文（`SaManager.setSaTokenContext(new SaTokenContextForThreadLocal())` 并 `setContext(SaRequestForServlet, SaResponseForServlet, SaStorageForServlet)`），`LoginUser` 必须 `setUserType(UserType.SYS_USER.getUserType())` 且 `setMenuPermission(Set.of("*"))`；第二次请求复用同一 `MockHttpServletRequest/Session` 并携带登录 token，避免新 mock 请求丢失登录态导致切面在 `LoginHelper` 处中断。

### 3.2 既有 Shlx 回归（无回归）

10 个测试类一次跑，**exit 0；Tests run: 32, Failures: 0, Errors: 0, Skipped: 0**：

| 测试类 | 例数 |
| --- | --- |
| ShlxSysAuditLogIntegrationTest | 3 |
| ShlxSysAuditLogContractTest | 3 |
| ShlxSysUserIntegrationTest | 6 |
| ShlxSysUserContractTest | 2 |
| ShlxSysDictIntegrationTest | 5 |
| ShlxSysDictContractTest | 1 |
| ShlxSystemParamServiceTest | 5 |
| ShlxAppointmentIntegrationTest | 1 |
| ShlxAppointmentServiceTest | 2 |
| ShlxAppointmentSlaServiceTest | 4 |

### 3.3 CI 清单

`.github/workflows/code-quality.yml` 的 “Unit tests for I1 slices” 已追加 `ShlxSysAuditLogContractTest`（集成测试不入 CI，与现状一致）。

### 3.4 文档门禁

`PYTHONPATH=/tmp/slx-api-validation bash scripts/ai-gates/run_all.sh`：

- 直接用默认 `python3`（本机为 3.14）时，末尾 openapi 校验因第三方编译扩展 `rpds` 仅提供 cpython-39 版本而报 `missing validator deps: No module named 'rpds.rpds'`；这是**校验环境解释器版本不匹配**，与本切片无关（本切片未改 `docs/` 与 API-001）。
- 改用系统自带 `/usr/bin/python3`（3.9.6，可加载 `/tmp/slx-api-validation` 的 `rpds/openapi_spec_validator/yaml`）：`PATH="/usr/bin:$PATH" PYTHONPATH=/tmp/slx-api-validation bash scripts/ai-gates/run_all.sh` **exit 0，ALL DOC GATES PASS**（matrix 194 行、coverage、结构、I1-01/I1-02 种子、282 个 API 字段补充、OpenAPI 282/155 operations 与索引回链均通过）。

## 4. 字段口径与契约/文档缺口（需主控/CR 知悉）

1. **日志表与冻结字段名不一致（R-07 采纳模板表的必然结果）**：冻结 `API-001-FIELDS-002 §2.20` 写的是 `logId←sys_operation_log.id`、`createdAt←created_at`、`success←result`、`operatorName←operator_name`、`ip←ip`；而 DDL-REVIEW-001 R-07 采纳的是模板表 `sys_oper_log`（主键 `oper_id`、时间 `oper_time`、状态 `status`、操作人 `oper_name`、IP `oper_ip`、错误 `error_msg`）。本切片按**已批准的 R-07 物理表**适配：`logId=oper_id`、`createdAt=oper_time`、`success=(status==0)`、`operatorName=oper_name`、`ip=oper_ip`。冻结文档未改，建议后续由主控决定是否走 CR 把 §2.20 的来源列更新为 `sys_oper_log`，或在确需独立 `sys_operation_log` 时另行评审（当前无此表）。
2. **`durationMs` 缺省**：`duration_ms` 为新增列，历史/非 Shlx 事件可能为 NULL，服务端回退模板 `cost_time`，再缺省为 `0`（§2.20 标必填 integer）。
3. **批量对象无单一 `bizId`**：系统参数批量更新（`updateAll`）无单个业务 ID，`biz_type=sys_config`、`biz_id=null`；此类记录只能按 `biz_type`/操作人/时间检索。
4. **历史行新增列均为 NULL**：I1-05 上线前的 `sys_oper_log` 行 `operator_id/module/action/biz_*/permission_code/request_id/快照/user_agent/duration_ms` 为空；`operatorName` 仍取 `oper_name`（模板登录名），不保证是真实姓名。
5. **keyword 语义为设计解释**：文档写“操作人/对象/请求 ID 模糊”，实现覆盖 `oper_name`、`request_id`、`biz_type`、`biz_id`（CAST）与 `oper_url`；`module/action/bizType/permissionCode` 等按精确匹配（§6.1 未注明模糊）。若产品要求这些维度也模糊，需 CR 调整。
6. **时间参数格式**：同时接受带偏移 ISO、本地日期时间、`yyyy-MM-dd HH:mm:ss`、纯日期；纯日期按当天 00:00（系统时区）起算。文档仅写 date-time，是否接受纯日期属宽松兼容。
7. **路径变量回退 `bizId`**：业务上下文未写入时（如参数校验失败、404 前异常），切面尝试从路径 `{id}` 解析；对非数字路径（如 `/users/me`）不强行赋值。
8. **敏感值类型限制**：脱敏按“敏感键名 + 字符串值”生效；若证件号/卡号以数值类型落快照（当前业务快照均为字符串），不会被 `***` 替换。业务侧已对手机号/邮箱做掩码且不放入密码。

## 5. 边界与未做项

1. **模板删除/清空端点保留**：`/monitor/operlog` 的删除、清空等模板写端点未在本切片移除（属模板既有行为，移除或加权限需独立安全评审/CR）；新增 Shlx 审计控制器严格只读，且契约测试断言不存在任何写/删/改端点。
2. 不做 `login-logs`、`sensitive-access-logs`、`export-tasks`、`approval`；不做审计日志导出（§6.1 提到的“导出仅超管/审计角色”未实现，等导出任务切片）。
3. 不做前端审计日志页面（`views/.../audit`）与筛选交互；本切片仅后端接口与测试。
4. 未做日志保留期（≥18 个月）的定时清理/归档策略；当前只增不删。
5. 仅覆盖现有 Shlx 写接口（账号/字典/参数）的 before/after/diff 快照；预约等其他 Shlx 模块未接入 `AuditLogContext`，其操作仍有通用字段（operator/module/action/权限/请求 ID/UA/耗时），但无业务快照，`bizId` 依赖路径变量回退。
6. 未改 `docs/` 1.0.0 冻结基线、未改 `MATRIX.csv`/EVD；未新增 Maven 依赖或共享包；未改 `@core`/`@effects`/上游模板（`ruoyi-common-log` 内的新增类与切面增强属于本切片允许的业务扩展，未改既有 `Log` 注解与其他模块行为）。
7. 未 push、未改 git 全局配置；提交仅在本 worktree 本地完成。

## 6. 改动文件清单（相对仓库根）

数据/脚本：

- `shanliuxue-admin/reports/validation/I1-05-操作日志DDL差值.sql`（新增，幂等差值）
- `shanliuxue-admin/backend/script/sql/base/ry_vue_5.X.sql`（sys_oper_log 建表段）
- `shanliuxue-admin/backend/script/sql/full/ry_vue_5.X.sql`（建表段 + oper_log 显式列名 INSERT）

公共日志：

- `shanliuxue-admin/backend/ruoyi-common/ruoyi-common-log/src/main/java/org/dromara/common/log/context/AuditLogContext.java`（新增）
- `shanliuxue-admin/backend/ruoyi-common/ruoyi-common-log/src/main/java/org/dromara/common/log/event/OperLogEvent.java`
- `shanliuxue-admin/backend/ruoyi-common/ruoyi-common-log/src/main/java/org/dromara/common/log/aspect/LogAspect.java`

系统模块：

- `.../ruoyi-system/.../domain/SysOperLog.java`
- `.../ruoyi-system/.../domain/bo/SysOperLogBo.java`
- `.../ruoyi-system/.../domain/vo/SysOperLogVo.java`
- `.../ruoyi-system/.../domain/vo/ShlxAuditLogItemVo.java`（新增）
- `.../ruoyi-system/.../service/ShlxSysAuditLogService.java`（新增）
- `.../ruoyi-system/.../service/impl/SysOperLogServiceImpl.java`
- `.../ruoyi-system/.../service/ShlxSysUserService.java`
- `.../ruoyi-system/.../service/ShlxSysDictService.java`
- `.../ruoyi-system/.../service/ShlxSystemParamService.java`
- `.../ruoyi-system/.../controller/system/ShlxSysAuditLogController.java`（新增）

测试/CI：

- `shanliuxue-admin/backend/ruoyi-admin/src/test/java/org/dromara/test/ShlxSysAuditLogContractTest.java`（新增）
- `shanliuxue-admin/backend/ruoyi-admin/src/test/java/org/dromara/test/ShlxSysAuditLogIntegrationTest.java`（新增）
- `.github/workflows/code-quality.yml`（CI 追加契约测试）

报告：

- `shanliuxue-admin/reports/validation/I1-05-操作日志-WIP.md`（本文件）

## 7. HTTP 验收记录（2026-12-23，主控集成验证）

- 环境：合并 `feat/i1-04-admin-user-frontend` + `feat/i1-05-audit-log` 后 `mvn -o -DskipTests package` 打包（`ruoyi-admin.jar`），JDK17，`--server.port=8085`，MySQL `shanliuxue_admin`（已执行差值脚本）+ Redis db2。
- 脚本与日志：`shanliuxue-admin/reports/validation/assets/I1-05-操作日志HTTP验收-i105_verify.mjs`、`.../I1-05-操作日志HTTP验收-verify.log`。
- 结果：**57 项断言 PASS，0 FAIL**（`exit 0`）：
  - 账号创建/更新/停用（带 `X-Request-Id: IT-I105-<suffix>-create|update|disable`）后查询 `GET /shlx/sys/audit-logs`：`operatorId=1`、`operatorName=admin`、`module=后台账号|后台账号-停用`、`action=INSERT|UPDATE`、`permissionCode=sys:user:edit`、`requestMethod/requestPath`、`requestId` 与请求头一致、`bizType=sys_user`、`bizId=userId`、`ip`、`userAgent`、`success=true`、`durationMs`、`createdAt` 均已落库并回显。
  - `beforeJson/afterJson/diffJson` 真实反映变更（更新：realName `审计临时A`→`审计临时A改` 且 diffJson 同值；停用：status `enabled`→`disabled`）；快照含掩码手机号 `138****5678`，**无明文手机号、无明文初始密码**。
  - 过滤/分页/排序：`keyword+action=UPDATE+success=true` → 2 行；`module=后台账号` 精确匹配 → INSERT+UPDATE 2 行；`pageSize=2` 分页 total≥3；`sortBy=createdAt&sortOrder=asc` 顺序正确；`pageSize=1000`、`sortBy=evil`、`success=maybe`、`createdAtFrom=not-a-date` 均返回 40001。
  - 只读约束：`POST/PUT/DELETE/PATCH /shlx/sys/audit-logs` 均 405（无写/删/改端点）。
  - DB 核对：`sys_oper_log` 行 operator_id=1、module=后台账号、action=UPDATE、biz_type=sys_user、biz_id=userId、permission_code=sys:user:edit、status=0、after_json.real_name=审计临时A改。
  - 权限负向（40301）：内容运营（role 102）`GET /shlx/sys/audit-logs`、`GET/POST /shlx/sys/users` 均 40301；运营负责人（role 101）`GET /shlx/sys/audit-logs` 200（只读授权生效）、`DELETE` 被拒。
  - 权限映射缺口观察（PM-OPEN-03，未擅改种子）：系统管理员（role 108）`GET /shlx/sys/audit-logs` 200；`GET /shlx/sys/users`、`GET /shlx/sys/params` 返回 40301（种子只有 `sys:user:edit`/`sys:param:edit`，缺 `sys:user:view`/`sys:param:view`）。
  - 清理：临时账号（4 个）物理删除、临时审计日志行（`request_id LIKE 'IT-I105-%'` 及对应 biz_id）删除；残留 0。
- **未登记 EVD、未改 MATRIX**：TC-044 前置「运营通过了一个教师入驻审核」属 I2（教师入驻审核接口未实现）；本记录是等价能力验证，TC-044 保持「未执行」，待 I2 接口就绪后按原场景补跑并生成 EVD。
- 未做：前端审计日志页面、浏览器 UI 截图。
