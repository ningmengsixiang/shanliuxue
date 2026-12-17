# 闪留学运营管理端 技术方案与开发规格（TDD）V1.1

> **文档版本**：V1.1
> **编写日期**：2026年12月16日
> **对应 PRD**：《闪留学运营管理端产品需求文档（PRD）V1.1》
> **配套文档**：《闪留学运营管理端 BDD 验收与 AI 自主开发校验规范 V1.1》  
> **变更说明**：V1.1 对齐 PRD V1.1 已定稿的 Q01～Q13 决策，补充数据源登记、AI 成本、汇款 SLA 与账户确认、指标口径版本、数据留存等落点，见第十章
> **读者**：架构、前端、后端、测试、运维、数据
> **用途**：把 PRD 的业务规则转成数据模型、接口契约与实现约束，作为 AI 开发代理的输入规格

## 一、文档说明

### 1.1 目的

PRD 回答"做什么"，本文回答"数据结构长什么样、接口怎么定、状态怎么流转、安全与性能怎么保证"。所有接口以本文为准，前端与后端不得各自约定字段名。

### 1.2 依据与冲突处理

- 业务规则的最终依据是《闪留学运营管理端产品需求文档（PRD）V1.1》，其中引用的 App 规则来自《闪留学 App 产品需求文档（PRD）V1.2》。
- 数据结构、接口命名、状态枚举以本文为准。PRD 与本文冲突时，先看是否属于业务规则；属于业务规则的以 PRD 为准并提变更单，属于实现细节的以本文为准。
- 任何偏离规格的实现都要在提交说明中写明原因，并由评审代理确认。

### 1.3 交付物清单

| 交付物 | 位置 | 说明 |
|-|-|-|
| 数据库结构 | `admin-api/**/db/migration/V*.sql` | Flyway 迁移脚本，禁止手工改线上表 |
| 接口契约 | `docs/admin/openapi_admin_v1.yaml` | 由本文第五章生成，CI 校验与实现一致 |
| 后端服务 | `admin-api/` | 模块化单体，一套服务同时承载 App 与管理端领域逻辑 |
| 管理端前端 | `admin-web/` | Vue 3 + Vben Admin + Arco Design Vue |
| BDD 用例 | `tests/bdd/admin/*.feature` | 与 BDD 文档一致，P0 用例必须全部通过 |
| 初始化数据 | `V2__seed_base.sql` | 角色、权限、字典、系统参数、初始管理员 |
| 校验报告 | `reports/validation/*.md` | 每个迭代由校验脚本生成 |

### 1.4 术语

BFF、草稿态、发布快照、幂等键、Outbox、二次验证令牌、数据范围、脱敏规则、审批单、权限码。

## 二、总体架构

### 2.1 分层架构

| 层 | 组成 | 职责 |
|-|-|-|
| 客户端 | `admin-web`（Vue 3 + TypeScript + Vben Admin 5 + Arco Design Vue + ECharts） | 后台页面、表格、审核工作台、配置预览、看板 |
| 接入层 | Nginx + WAF + `admin-bff`（`/admin-api/v1`） | TLS、限流、JWT 校验、权限拦截、请求日志、审计切面、参数校验 |
| 应用层 | 14 个业务模块（模块化单体） | 领域逻辑、状态机、事务、领域事件 |
| 基础层 | 权限、审计、导出、审批、文件、字典、消息、任务调度 | 跨模块公共能力 |
| 数据层 | MySQL 8.0 主从、Redis 7、对象存储私有桶、RocketMQ、XXL-Job | 持久化、缓存、异步、文件、调度 |
| 外部 | 微信支付、支付宝、短信、推送、OCR 与活体、第三方在线客服、第三方翻译 | 通过防腐层接入 |

App 端与管理端共用领域服务与数据库，对外暴露两套 API：`/api/v1`（App）与 `/admin-api/v1`（管理端）。管理端写入的发布快照是 App 端的唯一数据来源，避免两套库同步。

### 2.2 技术选型

| 领域 | 选型 | 说明 |
|-|-|-|
| 前端框架 | Vue 3.4+、TypeScript 5、Vite 5 | 与 Vben Admin 5 配套 |
| 前端组件 | Vben Admin 5、Arco Design Vue、Pinia、Vue Router、ECharts 5 | 用户画像中已明确偏好 Arco Design 与 Vben Admin |
| 后端框架 | Java 17、Spring Boot 3.2、Spring Security + JWT、MyBatis-Plus 3.5、MapStruct、Validation | 模块化单体，后续可按域拆分 |
| 数据库 | MySQL 8.0（utf8mb4） | 主从分离，报表读从库 |
| 缓存 | Redis 7 | 会话、权限、配置、幂等键、分布式锁 |
| 消息 | RocketMQ 5 | 领域事件、审计日志、导出任务 |
| 调度 | XXL-Job 2.4 | 超时取消、自动收货、SLA 扫描、数据聚合 |
| 文件 | 对象存储私有桶（OSS） | 签名 URL、水印预览 |
| 搜索 | MySQL 全文与索引（首期），Elasticsearch 8（P1） | 院校、专业、帖子检索 |
| 可观测 | Prometheus + Grafana + SkyWalking + Loki | 指标、链路、日志 |
| CI/CD | GitLab CI 或 GitHub Actions、SonarQube、Flyway、Testcontainers、JUnit 5、REST Assured、Cucumber、Playwright | 质量门禁见 BDD 文档第五章 |

### 2.3 模块划分

| 模块 | 代码包 | 职责 | 对应需求 |
|-|-|-|-|
| 认证 | `adm-auth` | 登录、会话、刷新令牌、二次验证 | 通用 |
| 系统 | `adm-system` | 后台账号、角色、权限、字典、参数、操作日志、导出中心、审批中心 | M15 |
| 用户 | `adm-user` | 用户列表、详情、状态、注销 | M02 |
| 认证审核 | `adm-cert` | 学生实名、教师入驻、教师资料变更、offer 墙 | M03 |
| 内容 | `adm-content` | 院校、院系、专业、排名、联盟、案例、招生项目、学分转化、服务方案、讲座、话题与热词 | M04 |
| 社区 | `adm-ugc` | 帖子、评论、讨论、敏感词、举报、申诉、精选与城市 | M05 |
| 测试与智能 | `adm-exam` | 规则版本、模拟与回归、测试记录、其他测试、AI 配置与会话、翻译配置 | M06 |
| 预约与线索 | `adm-crm` | 预约、改派、SLA、留资线索 | M07 |
| 交易 | `adm-trade` | 商品、订单、虚拟发货、售后工单、对账 | M08、M09 |
| 增长 | `adm-growth` | 优惠券、积分规则、积分调整与流水 | M10 |
| 财务 | `adm-finance` | 收款账户、汇款审核与复核、统计 | M11 |
| 消息 | `adm-message` | 消息模板、推送任务、消息记录、客服配置、协议版本 | M12 |
| 配置 | `adm-config` | 首页、搜索、开关、邀请活动、关于我们、发布与回滚 | M13 |
| 数据 | `adm-analytics` | 看板、指标口径、聚合、导出 | M14 |
| 公共 | `adm-common` | 文件、脱敏、审计、事件、导出、审批、字典 | 通用 |

模块依赖只允许向下依赖 `adm-common` 与 `adm-system` 提供的接口；跨模块读取通过服务接口，写操作通过领域事件或服务调用，禁止跨模块直接改表。

### 2.4 环境与部署

| 环境 | 用途 | 数据 | 访问 |
|-|-|-|-|
| dev | 开发自测 | 测试数据 | 内网 |
| test | 集成测试与 BDD 执行 | 脱敏测试数据 | 内网 |
| staging | 预发验收 | 生产同构脱敏数据 | 白名单 |
| prod | 生产 | 真实数据 | 白名单 + 堡垒机 + MFA |

- 构建产物：`admin-web` 静态资源部署到 CDN，`admin-api` 镜像部署 2 个以上实例，`admin-worker` 独立部署。
- 数据库变更使用 Flyway，遵循"先扩后删"：新增列可空并带默认值，发版后再清理旧列；迁移脚本需能在测试库空库与生产快照上各跑一次。
- 配置项放 Nacos，敏感配置（数据库密码、第三方密钥）放 KMS 或密钥管理服务，不进代码仓库。
- 发布方式为滚动更新，上线后自动跑冒烟用例（`@smoke` 标签）。

### 2.5 App 与管理端的数据关系

- **内容类**：`university`、`major`、`ranking_board`、`global_case`、`enrollment_project`、`lecture` 等主表保存编辑中的草稿；发布时把完整对象写入 `content_version`，`is_current = 1` 的快照供 App 读取；下线把 `is_current` 置 0。
- **配置类**：`app_config_version` 保存每次发布的配置快照，App 按 `config_type + identity_scope` 读取当前生效版本；发布时写入 `effective_at`，到点自动生效。
- **交易与用户类**：App 与管理端共用同一组表（`app_user`、`appointment`、`order`、`remittance_record` 等），通过领域服务写入，管理端不直接拼 SQL 改状态。
- **缓存**：App 侧读缓存 key 带版本号；管理端发布后通过 Redis 发布订阅或 MQ 发送失效消息，1 分钟内全量生效。

## 三、关键设计

### 3.1 草稿、发布与版本

1. 内容对象的状态为 `draft`、`published`、`offline`。首次创建为 `draft`。
2. 发布时执行必填校验与业务校验（如费用最小值不大于最大值、排名同一来源同一年份不重复），写入新的 `content_version`（`version_no` 等于当前版本号加一），并把旧版本 `is_current` 置 0、新版本置 1，主表状态改为 `published`。
3. 已发布对象被再次编辑时，主表字段变化，`content_version` 当前快照不变，App 继续展示已发布版本；重新发布后才替换快照。
4. 下线时主表状态改为 `offline`，同时把当前 `content_version` 的 `is_current` 置 0；App 读取不到返回"内容不存在或已下线"。
5. 回滚：取历史版本的 `snapshot_json` 新建版本，`version_no` 继续递增；不修改历史记录。
6. 配置类使用 `app_config_version` 表，`status` 为 `draft`、`published`、`archived`，每个 `config_type + identity_scope` 同一时刻只有一个 `published` 版本。

缓存键：

| 键 | 内容 | TTL | 失效 |
|-|-|-|-|
| `cfg:home:{identity}` | 首页生效配置 JSON | 5 分钟 | 发布事件删除 |
| `cfg:search` | 搜索热词与热点 | 10 分钟 | 发布事件删除 |
| `cfg:switch` | 开关配置 | 5 分钟 | 发布事件删除 |
| `content:university:{id}` | 院校已发布快照 | 10 分钟 | 发布或下线事件删除 |
| `content:major:{id}` | 专业已发布快照 | 10 分钟 | 发布或下线事件删除 |
| `rule:rate:current` | 当前生效规则版本 ID | 10 分钟 | 规则发布事件删除 |
| `content:home:list:{identity}` | 首页聚合数据 | 1 分钟 | 自然过期 |

### 3.2 认证与鉴权

- **登录**：`POST /admin-api/v1/auth/login`，入参为账号、密码、可选验证码。密码使用 bcrypt（cost 10）校验；连续失败 5 次锁定 15 分钟。
- **令牌**：access_token 为 RS256 签名的 JWT，有效期 30 分钟；refresh_token 有效期 7 天，刷新时轮换。Redis 保存 `auth:session:{userId} = sessionVersion`，JWT 载荷包含 `sessionVersion`，不一致即失效。停用账号时 `session_version` 加一，旧令牌立即失效。
- **二次验证**：`POST /auth/otp/send`（场景、业务对象）发送短信或邮箱验证码；`POST /auth/otp/verify` 返回 `sensitive_token`（有效期 15 分钟，绑定场景与用户，放请求头 `X-Sensitive-Token`）。查看证件、查看银行卡明文、导出敏感数据、修改关键配置时必须携带。
- **权限校验**：接口使用 `@PreAuthorize("@perm.has('cert:teacher:review')")`；角色与权限点缓存在 Redis，权限变更后主动失效。数据范围通过 `@DataScope` 解析为 SQL 条件。
- **幂等**：状态变更类接口要求请求头 `X-Idempotency-Key`，服务端用 Redis 的 `SET NX` 缓存 24 小时；重复请求返回首次结果。
- **并发控制**：状态表带 `version` 字段或使用 `UPDATE ... WHERE id = ? AND status = ?` 判断影响行数，影响行数为 0 时返回 `40901 STATE_CONFLICT`。

### 3.3 审计与敏感数据

- **操作审计**：写接口统一加 `@Audit(module, action, bizType, bizIdExpr)`；切面记录操作人、对象、变更前后（字段级 diff，敏感字段脱敏）、IP、UA、请求 ID、耗时与结果；通过 MQ 异步写入 `sys_operation_log`，发送失败落本地补偿表。
- **敏感访问日志**：带 `@SensitiveAccess(scene)` 的接口在通过二次验证后放行，并写入 `sys_sensitive_access_log`，记录查看人、对象、场景、字段、时间与请求 ID。
- **脱敏规则**：手机号保留前 3 后 4（`138****1234`）；姓名保留首字（`张*`）；证件号保留前 3 后 4；银行卡号保留后 4；邮箱保留首字母与域名（`a***@example.com`）。脱敏在序列化层统一实现，默认所有响应都走脱敏，只有显式标注且通过二次验证的接口返回明文。
- **加密**：手机号、证件号、银行卡号使用 AES-256-GCM 加密，密文前缀带密钥版本（`v1:`）；精确检索使用 HMAC-SHA256 哈希列（`phone_hash`），密钥放 KMS。日志与埋点严禁打印明文。
- **文件**：证件、证书、凭证、offer 截图等私有文件只存对象存储私有桶，不返回公网地址；预览时生成 5 分钟有效的签名 URL，并通过图片处理参数叠加"当前登录人姓名 + 时间"水印。
- **导出**：`sys_export_task` 异步生成；含 S2 及以上字段的导出必须先审批；文件带水印、加密压缩，下载链接 24 小时过期；每次下载写审计日志。
- **日志不可篡改**：`sys_operation_log`、`sys_sensitive_access_log`、`sys_login_log` 不提供更新与删除接口，数据库应用账号对这三张表只授予 `INSERT` 与 `SELECT`。

### 3.4 状态机与领域事件

- 全部状态流转集中在 `StateMachine` 枚举与 `TransitionService` 中实现，禁止在 Controller 里直接改状态字段。
- 状态变化与领域事件在同一事务内写入 `outbox_event` 表，由后台任务转发到 RocketMQ，保证业务提交与消息发送一致。
- 管理端的审核、发布、改派、补发等动作写入对应的日志表：`review_log`、`order_status_log`、`appointment_log`、`remittance_review_log`、`post_review_log`。

### 3.5 异步任务与定时调度

| 任务 | 建议周期 | 说明 |
|-|-|-|
| 待付款订单超时取消 | 每 1 分钟 | 超过 15 分钟的待付款订单置为已取消 |
| 自动确认收货 | 每小时 | 待收货超过 7 天置为待评价 |
| 待评价自动完成 | 每日 02:00 | 待评价超过 15 天置为已完成 |
| 预约 SLA 扫描 | 每 5 分钟 | 标记 24 小时与 48 小时超时，写入待办 |
| 推送任务调度 | 每 1 分钟 | 扫描到点的定时任务并发送 |
| 导出任务执行 | 每 30 秒 | 消费排队中的导出任务 |
| 规则回归执行 | 事件触发 | 规则版本提交回归后异步执行用例 |
| 每日指标聚合 | 每日 03:00 | 汇总前一日指标到 `metric_daily` |
| 注销到期执行 | 每日 03:30 | 冷静期到期账号执行删除或匿名化 |
| 导出文件清理 | 每日 04:00 | 过期文件删除并标记任务过期 |

### 3.6 第三方集成

- **支付**：回调验签后按 `out_trade_no` 幂等处理；订单状态机校验通过才更新；支付流水写 `payment_record`。
- **短信与推送**：短信验证码 1 分钟 1 条，同一手机号每日不超过 10 条；推送按频控规则过滤，发送结果写 `push_send_log`。
- **OCR 与活体**：只保存识别结果与通过状态，原始影像按认证用途存储并设置访问权限。
- **在线客服**：后台只保存入口地址与二维码，不自建会话。
- **翻译**：调用第三方翻译与 OCR 接口，密钥只读展示，不落到前端。

### 3.7 错误响应结构

所有接口返回统一结构：

```json
{ "code": 0, "message": "ok", "request_id": "req_01HZX...", "data": {} }
```

失败时 `code` 为非 0 的业务错误码，`message` 为可直接展示的中文说明，`request_id` 便于排查。分页响应 `data` 为 `{ "list": [], "page": 1, "page_size": 20, "total": 0 }`。
## 四、数据模型与数据字典

### 4.1 建模约定

- 所有表使用 InnoDB，字符集 `utf8mb4`，排序规则 `utf8mb4_0900_ai_ci`。
- 主键统一 `id BIGINT UNSIGNED`，应用侧雪花 ID 生成；业务编号单独设唯一索引（如 `order_no`）。
- 所有表带 `created_at DATETIME(3)`、`updated_at DATETIME(3)`；需要溯源的表带 `created_by`、`updated_by`。
- 枚举值用 `VARCHAR(20)` 存英文编码，中文名在前端字典中映射，不把中文写入状态字段。
- 金额用 `DECIMAL(12,2)`，积分用 `INT`，比率用 `DECIMAL(5,2)`。
- 手机号、证件号、银行卡号使用 `VARBINARY(256)` 存密文，另设 `VARCHAR(64)` 的 HMAC 哈希列用于精确检索，另设 `VARCHAR(20)` 掩码列用于展示。
- 逻辑删除只用于用户可删除的对象（如草稿）；审核、财务、订单类记录不删除，用状态流转。
- 所有涉及发布的对象带 `published_version_id` 或独立的版本表。
- 首期按平台单租户部署，所有表不设 `tenant_id`；`institution` 仅作为招生项目字段与客服二维码归属（【已定 Q09】）。

### 4.2 系统与权限域

| 表 | 关键字段 | 索引与约束 |
|-|-|-|
| `sys_admin_user` | id, username VARCHAR(50), real_name VARCHAR(50), phone_cipher VARBINARY(256), phone_mask VARCHAR(20), email VARCHAR(100), password_hash VARCHAR(100), status VARCHAR(16), mfa_enabled TINYINT, session_version INT, last_login_at, created_at, updated_at | UNIQUE(username)；KEY(status) |
| `sys_role` | id, code VARCHAR(50), name VARCHAR(50), description VARCHAR(255), data_scope VARCHAR(20), is_builtin TINYINT, status VARCHAR(16), created_at, updated_at | UNIQUE(code) |
| `sys_admin_user_role` | user_id, role_id | PK(user_id, role_id) |
| `sys_role_permission` | role_id, permission_code VARCHAR(80) | PK(role_id, permission_code) |
| `sys_permission` | code VARCHAR(80) PK, name VARCHAR(100), module VARCHAR(50), type VARCHAR(16), parent_code VARCHAR(80), sort INT | KEY(module) |
| `sys_operation_log` | id, operator_id, operator_name, module, action, biz_type, biz_id, permission_code, request_method, request_path, request_id VARCHAR(64), before_json JSON, after_json JSON, diff_json JSON, ip VARCHAR(45), user_agent VARCHAR(255), result TINYINT, error_msg VARCHAR(500), duration_ms INT, created_at | KEY(biz_type, biz_id)；KEY(operator_id, created_at)；KEY(created_at) |
| `sys_sensitive_access_log` | id, operator_id, scene VARCHAR(40), biz_type, biz_id, fields VARCHAR(255), reason VARCHAR(255), request_id, ip, created_at | KEY(operator_id, created_at)；KEY(biz_type, biz_id) |
| `sys_login_log` | id, username, user_id, ip, user_agent, result TINYINT, fail_reason VARCHAR(100), created_at | KEY(username, created_at) |
| `sys_dict` | id, code VARCHAR(50), name VARCHAR(100), status VARCHAR(16), created_at, updated_at | UNIQUE(code) |
| `sys_dict_item` | id, dict_id, item_key VARCHAR(50), item_value VARCHAR(100), sort INT, status VARCHAR(16), ext_json JSON | UNIQUE(dict_id, item_key) |
| `sys_export_task` | id, module VARCHAR(50), query_json JSON, fields_json JSON, status VARCHAR(24), total_rows INT, file_id, file_name VARCHAR(200), expires_at, approver_id, download_count INT, applicant_id, remark VARCHAR(255), created_at, finished_at | KEY(applicant_id, created_at)；KEY(status) |
| `sys_approval` | id, biz_type VARCHAR(32), biz_id, title VARCHAR(200), applicant_id, approver_role VARCHAR(50), status VARCHAR(16), payload_json JSON, result_remark VARCHAR(500), approved_by, approved_at, created_at | KEY(status, approver_role)；KEY(biz_type, biz_id) |
| `sys_config` | id, config_key VARCHAR(100), config_value JSON, description VARCHAR(255), updated_by, updated_at | UNIQUE(config_key) |
| `sys_file` | id, biz_type VARCHAR(50), biz_id, file_name VARCHAR(200), oss_key VARCHAR(255), mime VARCHAR(100), size BIGINT, sha256 CHAR(64), is_private TINYINT, created_by, created_at | KEY(biz_type, biz_id) |

### 4.3 用户与认证域

| 表 | 关键字段 | 索引与约束 |
|-|-|-|
| `app_user` | id, phone_cipher VARBINARY(256), phone_hash CHAR(64), phone_mask VARCHAR(20), nickname VARCHAR(50), avatar_file_id, email VARCHAR(100), signature VARCHAR(255), identity VARCHAR(20), status VARCHAR(16), muted_until, banned_until, cert_status VARCHAR(16), points_balance INT, points_frozen INT, ai_quota_total INT, ai_quota_used INT, payment_password_set TINYINT, recommend_switch TINYINT, register_channel VARCHAR(50), last_login_at, deletion_status VARCHAR(16), deletion_apply_at, deletion_effective_at, created_at, updated_at | UNIQUE(phone_hash)；KEY(identity)；KEY(status)；KEY(created_at) |
| `user_status_log` | id, user_id, action VARCHAR(16), reason VARCHAR(255), start_at, end_at, operator_id, created_at | KEY(user_id, created_at) |
| `student_certification` | id, user_id, real_name VARCHAR(50), id_no_cipher VARBINARY(256), id_no_mask VARCHAR(24), id_front_file_id, id_back_file_id, ocr_result_json JSON, status VARCHAR(16), reject_code VARCHAR(50), reject_reason VARCHAR(255), reviewer_id, reviewed_at, attempt_no INT, created_at | KEY(user_id)；KEY(status, created_at) |
| `teacher_certification` | id, user_id, status VARCHAR(16), real_name VARCHAR(50), id_no_cipher VARBINARY(256), id_no_mask VARCHAR(24), id_files_json JSON, live_result_json JSON, realname_status VARCHAR(16), education_cert_no VARCHAR(64), education_file_id, school VARCHAR(100), degree VARCHAR(50), issue_date DATE, education_status VARCHAR(16), reject_code VARCHAR(50), reject_reason VARCHAR(255), reviewer_id, reviewed_at, attempt_no INT, created_at | KEY(user_id)；KEY(status, created_at) |
| `teacher_profile` | id, user_id, real_name VARCHAR(50), city VARCHAR(50), email VARCHAR(100), education_experience TEXT, work_start_year SMALLINT, title_codes JSON, expert_stages JSON, expert_countries JSON, expert_universities JSON, expert_business JSON, intro TEXT, tag_codes JSON, booking_enabled TINYINT, response_rate DECIMAL(5,2), avg_response_seconds INT, certified_at, updated_at | UNIQUE(user_id)；KEY(city) |
| `teacher_profile_change` | id, teacher_id, changed_fields JSON, before_json JSON, after_json JSON, status VARCHAR(16), reject_reason VARCHAR(255), reviewer_id, reviewed_at, created_at | KEY(status, created_at)；KEY(teacher_id) |
| `offer_wall_item` | id, teacher_id, university_id, university_name VARCHAR(150), offer_count INT, admission_year SMALLINT, proof_file_id, status VARCHAR(16), reject_reason VARCHAR(255), reviewer_id, reviewed_at, created_at | KEY(teacher_id, status)；KEY(status, created_at) |

### 4.4 内容域

| 表 | 关键字段 | 索引与约束 |
|-|-|-|
| `content_source` | id, name VARCHAR(100), scope VARCHAR(30), auth_status VARCHAR(16), auth_proof_file_id, update_frequency VARCHAR(50), owner_name VARCHAR(50), enabled TINYINT, remark VARCHAR(255), created_by, created_at, updated_at | KEY(scope, enabled) |
| `university` | id, cn_name VARCHAR(150), en_name VARCHAR(150), abbreviation VARCHAR(30), aliases VARCHAR(255), logo_file_id, cover_file_id, country_code VARCHAR(10), region_code VARCHAR(20), province VARCHAR(50), city VARCHAR(50), intro_rich MEDIUMTEXT, league_ids JSON, browse_count BIGINT, status VARCHAR(16), published_version_id, sort_weight INT, source_id, created_by, updated_by, created_at, updated_at | UNIQUE(country_code, en_name)；KEY(status, country_code)；KEY(cn_name) |
| `university_admission_profile` | id, university_id, stage VARCHAR(16), intro_rich MEDIUMTEXT, admission_rate_min DECIMAL(5,2), admission_rate_max DECIMAL(5,2), deadline_text VARCHAR(255), term_text VARCHAR(255), total_cost_min_usd DECIMAL(10,2), total_cost_max_usd DECIMAL(10,2), application_fee_usd DECIMAL(10,2), tuition_min_usd DECIMAL(10,2), tuition_max_usd DECIMAL(10,2), accommodation_min_usd DECIMAL(10,2), accommodation_max_usd DECIMAL(10,2), living_min_usd DECIMAL(10,2), living_max_usd DECIMAL(10,2), exam_requirement_rich MEDIUMTEXT, materials_rich MEDIUMTEXT, process_rich MEDIUMTEXT, source_note VARCHAR(255), data_updated_at DATE | UNIQUE(university_id, stage) |
| `university_ranking` | id, university_id, source VARCHAR(16), source_id BIGINT, scope VARCHAR(16), region_name VARCHAR(50), rank_no INT, year SMALLINT, updated_at | UNIQUE(university_id, source, scope, year)；KEY(source, year, rank_no) |
| `university_media` | id, university_id, media_type VARCHAR(16), file_id, cover_file_id, sort INT, created_at | KEY(university_id, sort) |
| `faculty` | id, university_id, name VARCHAR(150), en_name VARCHAR(150), intro_rich TEXT, sort INT, status VARCHAR(16) | KEY(university_id, sort) |
| `faculty_major` | id, faculty_id, major_id, major_name VARCHAR(150), degree_level VARCHAR(20), program_names JSON, sort INT | KEY(faculty_id)；KEY(major_id) |
| `university_program` | id, university_id, faculty_id, name VARCHAR(150), degree_level VARCHAR(20), duration VARCHAR(50), tuition_text VARCHAR(100), tag_codes JSON, intro_rich TEXT, sort INT, status VARCHAR(16) | KEY(university_id)；KEY(faculty_id) |
| `league` | id, name VARCHAR(100), en_name VARCHAR(150), intro_rich TEXT, logo_file_id, sort INT, status VARCHAR(16) | UNIQUE(name) |
| `league_university` | league_id, university_id, sort INT | PK(league_id, university_id) |
| `major` | id, cn_name VARCHAR(100), en_name VARCHAR(150), category_code VARCHAR(20), discipline_code VARCHAR(20), definition_rich MEDIUMTEXT, branches_json JSON, courses_json JSON, employment_rich MEDIUMTEXT, status VARCHAR(16), sort INT, created_by, updated_by, created_at, updated_at | UNIQUE(en_name)；KEY(category_code) |
| `major_career` | id, major_id, job_name VARCHAR(100), job_en_name VARCHAR(150), avg_salary_usd DECIMAL(10,2), salary_year SMALLINT, source VARCHAR(255), source_id BIGINT, sort INT | KEY(major_id) |
| `ranking_board` | id, name VARCHAR(200), publisher VARCHAR(100), publisher_logo_file_id, year SMALLINT, category VARCHAR(20), scope VARCHAR(20), intro_rich TEXT, source VARCHAR(255), source_id BIGINT, status VARCHAR(16), sort INT, created_at, updated_at | KEY(status)；KEY(year) |
| `ranking_board_item` | id, board_id, university_id, university_name VARCHAR(150), rank_no INT, match_status VARCHAR(16) | UNIQUE(board_id, rank_no)；KEY(board_id)；KEY(university_id) |
| `global_case` | id, title VARCHAR(200), cover_file_id, tag_codes JSON, author_teacher_id, source VARCHAR(16), apply_info_json JSON, background_info_json JSON, story_rich MEDIUMTEXT, analysis_rich MEDIUMTEXT, status VARCHAR(16), reject_reason VARCHAR(255), reviewer_id, published_at, like_count INT, favorite_count INT, created_by, created_at, updated_at | KEY(status, created_at)；KEY(author_teacher_id) |
| `enrollment_project` | id, name VARCHAR(200), university_id, institution_id, major_tags JSON, duration VARCHAR(50), tuition_text VARCHAR(100), admission_rate_min DECIMAL(5,2), admission_rate_max DECIMAL(5,2), deadline_text VARCHAR(255), term_text VARCHAR(255), intro_rich MEDIUMTEXT, total_cost_min_usd DECIMAL(10,2), total_cost_max_usd DECIMAL(10,2), application_fee_usd DECIMAL(10,2), status VARCHAR(16), sort INT, created_by, created_at, updated_at | KEY(university_id)；KEY(status, sort) |
| `institution` | id, name VARCHAR(100), service_qr_file_id, contact_name VARCHAR(50), status VARCHAR(16) | KEY(status) |
| `credit_project` | id, name VARCHAR(200), university_id, nature VARCHAR(16), service_fee_cny DECIMAL(10,2), country_code VARCHAR(10), intro_rich MEDIUMTEXT, status VARCHAR(16), sort INT | KEY(status, sort) |
| `credit_intro_page` | id, code VARCHAR(32), title VARCHAR(200), content_rich MEDIUMTEXT, status VARCHAR(16), updated_by, updated_at | UNIQUE(code) |
| `service_plan` | id, name VARCHAR(200), country_code VARCHAR(10), apply_stage VARCHAR(20), target_audience VARCHAR(255), included_services JSON, price_min DECIMAL(10,2), price_max DECIMAL(10,2), price_unit VARCHAR(20), intro_rich MEDIUMTEXT, status VARCHAR(16), sort INT | KEY(status, sort) |
| `lecture` | id, title VARCHAR(200), cover_file_id, duration_seconds INT, play_count INT, published_at, intro_rich TEXT, video_file_id, university_ids JSON, teacher_ids JSON, status VARCHAR(16), sort INT, created_at, updated_at | KEY(status, sort)；KEY(published_at) |
| `topic` | id, name VARCHAR(100), description VARCHAR(500), cover_file_id, browse_count BIGINT, post_count INT, is_official TINYINT, is_recommended TINYINT, sort INT, status VARCHAR(16), created_at | UNIQUE(name)；KEY(status, sort) |
| `hot_search` | id, scene VARCHAR(20), keyword VARCHAR(100), sort INT, status VARCHAR(16), start_at, end_at | KEY(scene, sort) |
| `ugc_hot_spot` | id, title VARCHAR(200), heat_value VARCHAR(30), topic_id, sort INT, status VARCHAR(16) | KEY(sort) |
| `rate_hot_university` | id, university_id, sort INT, status VARCHAR(16) | UNIQUE(university_id) |
| `content_version` | id, biz_type VARCHAR(32), biz_id, version_no INT, snapshot_json JSON, is_current TINYINT, created_by, created_at, remark VARCHAR(255) | UNIQUE(biz_type, biz_id, version_no)；KEY(biz_type, biz_id, is_current) |

### 4.5 社区域

| 表 | 关键字段 | 索引与约束 |
|-|-|-|
| `post` | id, author_id, title VARCHAR(200), content MEDIUMTEXT, images_json JSON, category_code VARCHAR(32), topic_ids JSON, mention_user_ids JSON, location_json JSON, city_code VARCHAR(20), status VARCHAR(20), review_status VARCHAR(20), machine_score DECIMAL(5,2), machine_result_json JSON, like_count INT, comment_count INT, favorite_count INT, browse_count INT, is_featured TINYINT, published_at, created_at, updated_at | KEY(author_id, created_at)；KEY(review_status, created_at)；KEY(city_code, published_at)；KEY(is_featured) |
| `comment` | id, post_id, author_id, parent_id, reply_to_user_id, content TEXT, images_json JSON, like_count INT, status VARCHAR(20), review_status VARCHAR(20), created_at | KEY(post_id, created_at)；KEY(review_status); KEY(author_id) |
| `discussion` | id, university_id, author_id, title VARCHAR(200), content MEDIUMTEXT, category_code VARCHAR(32), like_count INT, comment_count INT, status VARCHAR(20), review_status VARCHAR(20), created_at | KEY(university_id, created_at)；KEY(review_status) |
| `report` | id, reporter_id, target_type VARCHAR(20), target_id, reason_code VARCHAR(32), description VARCHAR(500), evidence_files JSON, status VARCHAR(16), handler_id, handle_remark VARCHAR(255), handled_at, created_at | KEY(status, created_at)；KEY(target_type, target_id) |
| `appeal` | id, content_type VARCHAR(20), content_id, appellant_id, reason VARCHAR(500), status VARCHAR(16), reviewer_id, review_remark VARCHAR(255), reviewed_at, created_at | UNIQUE(content_type, content_id)；KEY(status, created_at) |
| `sensitive_word` | id, word VARCHAR(100), level VARCHAR(16), category VARCHAR(32), status VARCHAR(16), created_by, created_at, updated_at | UNIQUE(word)；KEY(level, status) |
| `post_review_log` | id, content_type VARCHAR(20), content_id, stage VARCHAR(16), action VARCHAR(16), reason_code VARCHAR(32), remark VARCHAR(255), operator_id, created_at | KEY(content_type, content_id) |

### 4.6 测试与智能域

| 表 | 关键字段 | 索引与约束 |
|-|-|-|
| `rate_rule_version` | id, version_no VARCHAR(20), status VARCHAR(16), config_json JSON, note VARCHAR(255), published_by, published_at, created_by, created_at | UNIQUE(version_no)；KEY(status) |
| `rate_test_record` | id, user_id, university_id, project_stage VARCHAR(16), academic_type VARCHAR(20), academic_score DECIMAL(6,2), language_type VARCHAR(16), language_score DECIMAL(6,2), budget_code VARCHAR(20), academic_grade VARCHAR(4), language_level VARCHAR(4), match_category VARCHAR(16), rule_version_id, report_json JSON, created_at | KEY(user_id, created_at)；KEY(rule_version_id)；KEY(university_id) |
| `other_test` | id, code VARCHAR(32), name VARCHAR(100), description VARCHAR(255), status VARCHAR(16), sort INT | UNIQUE(code) |
| `other_test_question` | id, test_id, seq INT, title VARCHAR(500), options_json JSON | KEY(test_id, seq) |
| `other_test_result_band` | id, test_id, min_score DECIMAL(6,2), max_score DECIMAL(6,2), result_title VARCHAR(100), result_text_rich TEXT, advice_rich TEXT, sort INT | KEY(test_id) |
| `other_test_record` | id, user_id, test_id, answers_json JSON, score DECIMAL(6,2), result_band_id, created_at | KEY(user_id, created_at)；KEY(test_id) |
| `ai_config` | id, config_key VARCHAR(64), config_value JSON, updated_by, updated_at | UNIQUE(config_key) |
| `ai_session` | id, user_id, title VARCHAR(200), message_count INT, total_chars INT, sensitive_hit_count INT, created_at, updated_at | KEY(user_id, updated_at) |
| `ai_message` | id, session_id, role VARCHAR(16), content_masked TEXT, char_count INT, sensitive_hit TINYINT, created_at | KEY(session_id, created_at) |
| `ai_usage_daily` | id, stat_date DATE, scene VARCHAR(20), model VARCHAR(64), request_count INT, input_chars INT, output_chars INT, cost_amount DECIMAL(12,2), alert_sent TINYINT, created_at, updated_at | UNIQUE(stat_date, scene, model)；KEY(stat_date) |
### 4.7 预约与线索域

| 表 | 关键字段 | 索引与约束 |
|-|-|-|
| `appointment` | id, student_id, teacher_id, identity_type VARCHAR(16), school_name VARCHAR(100), grade VARCHAR(50), language_score_text VARCHAR(50), academic_score_text VARCHAR(50), school_score DECIMAL(6,2), target_countries JSON, degree VARCHAR(50), target_universities JSON, major VARCHAR(100), budget VARCHAR(50), expected_time DATETIME, expected_slot VARCHAR(20), status VARCHAR(16), source VARCHAR(20), submitted_at, first_response_at, accepted_at, completed_at, reason VARCHAR(255), reassign_count INT, created_at, updated_at | KEY(teacher_id, status)；KEY(student_id, created_at)；KEY(status, submitted_at) |
| `appointment_log` | id, appointment_id, action VARCHAR(20), operator_type VARCHAR(16), operator_id, remark VARCHAR(255), created_at | KEY(appointment_id) |
| `lead` | id, name VARCHAR(50), phone_cipher VARBINARY(256), phone_mask VARCHAR(20), target_university VARCHAR(150), source VARCHAR(20), source_id, remark VARCHAR(500), status VARCHAR(16), assignee_id, contacted_at, converted_at, created_at, updated_at | KEY(status, created_at)；KEY(assignee_id) |
| `lead_follow` | id, lead_id, operator_id, content VARCHAR(500), next_follow_at, created_at | KEY(lead_id) |

### 4.8 交易与增长域

| 表 | 关键字段 | 索引与约束 |
|-|-|-|
| `goods` | id, name VARCHAR(200), tag_codes JSON, cover_file_id, detail_rich MEDIUMTEXT, points_price INT, cash_price DECIMAL(10,2), virtual_goods TINYINT, delivery_type VARCHAR(16), delivery_payload TEXT, stock INT, sold_count INT, limit_per_user INT, status VARCHAR(16), publish_at, sort_weight INT, created_by, updated_by, created_at, updated_at | KEY(status, sort_weight)；KEY(publish_at) |
| `order` | id, order_no VARCHAR(32), user_id, goods_amount DECIMAL(12,2), freight_amount DECIMAL(12,2), coupon_discount DECIMAL(12,2), payable_amount DECIMAL(12,2), paid_amount DECIMAL(12,2), pay_channel VARCHAR(16), coupon_id, points_amount INT, status VARCHAR(20), pay_expire_at, paid_at, delivered_at, received_at, reviewed_at, completed_at, cancel_reason VARCHAR(255), remark VARCHAR(500), created_at, updated_at | UNIQUE(order_no)；KEY(user_id, created_at)；KEY(status, pay_expire_at)；KEY(status, delivered_at) |
| `order_item` | id, order_id, goods_id, goods_name VARCHAR(200), cover_file_id, unit_price DECIMAL(10,2), points_price INT, quantity INT, amount DECIMAL(12,2) | KEY(order_id)；KEY(goods_id) |
| `order_delivery` | id, order_id, delivery_type VARCHAR(16), delivery_payload_snapshot TEXT, status VARCHAR(16), fail_reason VARCHAR(255), operator_type VARCHAR(16), operator_id, created_at | KEY(order_id) |
| `order_status_log` | id, order_id, from_status VARCHAR(20), to_status VARCHAR(20), action VARCHAR(32), operator_type VARCHAR(16), operator_id, remark VARCHAR(255), created_at | KEY(order_id) |
| `payment_record` | id, order_id, channel VARCHAR(16), transaction_no VARCHAR(64), amount DECIMAL(12,2), points INT, status VARCHAR(16), paid_at, raw_json JSON, created_at | UNIQUE(channel, transaction_no)；KEY(order_id) |
| `after_sale_ticket` | id, ticket_no VARCHAR(32), order_id, type VARCHAR(32), description VARCHAR(500), status VARCHAR(16), handler_id, result VARCHAR(500), created_at, closed_at | UNIQUE(ticket_no)；KEY(status)；KEY(order_id) |
| `coupon_template` | id, name VARCHAR(100), face_value DECIMAL(10,2), threshold DECIMAL(10,2), valid_type VARCHAR(16), valid_start, valid_end, valid_days INT, total_qty INT, issued_qty INT, per_user_limit INT, applicable_scope VARCHAR(16), applicable_ids JSON, acquire_channel VARCHAR(16), points_cost INT, status VARCHAR(16), start_at, end_at, created_by, created_at | KEY(status, start_at) |
| `coupon_instance` | id, template_id, user_id, status VARCHAR(16), valid_start, valid_end, used_order_id, used_at, source VARCHAR(20), created_at | KEY(user_id, status)；KEY(template_id) |
| `points_ledger` | id, user_id, change_type VARCHAR(16), change_amount INT, balance_after INT, biz_type VARCHAR(32), biz_id, remark VARCHAR(255), operator_id, created_at | KEY(user_id, created_at)；KEY(biz_type, biz_id) |
| `points_adjustment` | id, user_id, amount INT, reason VARCHAR(255), status VARCHAR(16), applicant_id, approver_id, approved_at, reject_reason VARCHAR(255), created_at | KEY(status, created_at)；KEY(user_id) |
| `points_rule` | id, rule_type VARCHAR(16), rule_key VARCHAR(32), name VARCHAR(100), reward_points INT, daily_limit INT, config_json JSON, status VARCHAR(16), updated_by, updated_at | UNIQUE(rule_type, rule_key) |
| `user_task_progress` | id, user_id, task_key VARCHAR(32), progress INT, completed TINYINT, rewarded_at, stat_date DATE, created_at | UNIQUE(user_id, task_key, stat_date) |

### 4.9 财务域

| 表 | 关键字段 | 索引与约束 |
|-|-|-|
| `remittance_account` | id, payee_name VARCHAR(100), bank_name VARCHAR(100), bank_account_cipher VARBINARY(256), bank_account_mask VARCHAR(32), currency VARCHAR(10), remark_required VARCHAR(255), confirm_file_id, confirmed_by, confirmed_at, is_default TINYINT, status VARCHAR(16), sort INT, updated_by, updated_at | KEY(status, sort) |
| `remittance_record` | id, user_id, amount DECIMAL(12,2), currency VARCHAR(10), remit_time DATETIME, proof_file_id, status VARCHAR(20), reject_reason VARCHAR(255), recheck_required TINYINT, first_reviewer_id, first_reviewed_at, reviewer_id, reviewed_at, review_round INT, sla_due_at DATETIME, submitted_at, created_at | KEY(status, submitted_at)；KEY(user_id, created_at) |
| `remittance_review_log` | id, record_id, action VARCHAR(20), remark VARCHAR(255), operator_id, created_at | KEY(record_id) |

### 4.10 消息与配置域

| 表 | 关键字段 | 索引与约束 |
|-|-|-|
| `message_template` | id, code VARCHAR(50), category VARCHAR(20), title_tpl VARCHAR(200), sub_title_tpl VARCHAR(200), content_tpl TEXT, variables_json JSON, channels JSON, status VARCHAR(16), updated_by, updated_at | UNIQUE(code)；KEY(category) |
| `message_record` | id, user_id, template_code VARCHAR(50), category VARCHAR(20), title VARCHAR(200), sub_title VARCHAR(200), content TEXT, biz_type VARCHAR(32), biz_id, is_read TINYINT, read_at, created_at | KEY(user_id, created_at)；KEY(biz_type, biz_id) |
| `push_task` | id, title VARCHAR(200), content TEXT, target_type VARCHAR(16), target_json JSON, link_type VARCHAR(20), link_value VARCHAR(255), schedule_at, status VARCHAR(16), sent_count INT, failed_count INT, created_by, created_at, sent_at | KEY(status, schedule_at) |
| `push_send_log` | id, task_id, user_id, status VARCHAR(16), error_msg VARCHAR(255), sent_at | KEY(task_id)；KEY(user_id) |
| `customer_service_config` | id, channel VARCHAR(20), entry_url VARCHAR(255), qr_file_id, phone VARCHAR(30), work_hours VARCHAR(100), status VARCHAR(16), updated_by, updated_at | — |
| `agreement` | id, type VARCHAR(20), version VARCHAR(20), content_rich MEDIUMTEXT, effective_at, status VARCHAR(16), published_by, published_at, created_at | UNIQUE(type, version) |
| `app_config_version` | id, config_type VARCHAR(20), identity_scope VARCHAR(20), version_no INT, status VARCHAR(16), config_json JSON, change_summary VARCHAR(500), effective_at, published_by, published_at, created_by, created_at | UNIQUE(config_type, identity_scope, version_no)；KEY(config_type, identity_scope, status) |
| `feature_switch` | id, switch_key VARCHAR(50), name VARCHAR(100), enabled TINYINT, identity_scope JSON, updated_by, updated_at | UNIQUE(switch_key) |
| `outbox_event` | id, event_type VARCHAR(64), aggregate_type VARCHAR(32), aggregate_id, payload_json JSON, status VARCHAR(16), retry_count INT, created_at, sent_at | KEY(status, created_at) |

### 4.11 数据域

| 表 | 关键字段 | 索引与约束 |
|-|-|-|
| `metric_def` | id, metric_key VARCHAR(64), name VARCHAR(100), formula VARCHAR(500), source_tables VARCHAR(255), granularity VARCHAR(20), owner VARCHAR(50), version VARCHAR(20), confirmed_by, confirmed_at, updated_at | UNIQUE(metric_key, version) |
| `metric_daily` | id, metric_key VARCHAR(64), stat_date DATE, dim_hash CHAR(64), dimension_json JSON, value DECIMAL(18,4), updated_at | UNIQUE(metric_key, stat_date, dim_hash) |

### 4.12 关键 JSON 结构

**rate_rule_version.config_json**

```json
{
  "fields": {
    "bachelor": {"academic": ["gaokao_750", "avg_100"], "language": ["toefl", "ielts", "none"], "budget": ["lt10", "10to20", "20to30", "gt30"]},
    "master": {"academic": ["avg_100", "gpa_4"], "language": ["toefl", "ielts", "none"], "budget": ["lt10", "10to20", "20to30", "gt30"]}
  },
  "academic_grades": {
    "bachelor": {"gaokao_750": [{"grade": "B1", "min": 0, "max": 400}, {"grade": "B2", "min": 401, "max": 480}]},
    "master": {"avg_100": [{"grade": "B1", "min": 0, "max": 60}]}
  },
  "language_levels": {
    "toefl": [{"level": "L1", "min": 0, "max": 39}, {"level": "L2", "min": 40, "max": 49}],
    "ielts": [{"level": "L1", "min": 0, "max": 4.0}, {"level": "L2", "min": 4.5, "max": 4.5}],
    "none": {"level": "L1"}
  },
  "match_matrix": [
    {"academic": "B3", "language": "L6", "admission_rate_min": 0, "admission_rate_max": 10, "category": "reach"},
    {"academic": "B3", "language": "L6", "admission_rate_min": 10, "admission_rate_max": 30, "category": "target"},
    {"academic": "B3", "language": "L6", "admission_rate_min": 30, "admission_rate_max": 100, "category": "safety"}
  ],
  "templates": {"result": "...", "advice": "...", "disclaimer": "仅供初步评估，不构成录取承诺"}
}
```

说明：上面数值为结构示例，具体阈值由运营在后台配置并经回归后发布；配置校验要求每个申请项目下 B1–B5 分数段连续覆盖 0 到满分，L1–L10 同样连续覆盖。

**app_config_version.config_json（首页）**

```json
{
  "banners": [{"id": "b1", "image_file_id": 101, "title": "考虫 CPA 公开直播课", "link_type": "url", "link_value": "https://example.com", "sort": 1, "start_at": "2026-12-16T00:00:00+08:00", "end_at": "2026-12-31T23:59:59+08:00"}],
  "kingkong": [{"key": "rate_test", "name": "录取率测试", "icon_file_id": 201, "sort": 1, "visible": true, "link": "/rate-test"}, {"key": "ranking", "name": "排名大全", "icon_file_id": 202, "sort": 2, "visible": true, "link": "/rankings"}],
  "blocks": [
    {"key": "hot_ranking", "visible": true, "limit": 3, "source": "auto"},
    {"key": "hot_university", "visible": true, "limit": 3, "source": "manual", "ids": [1, 2, 3]},
    {"key": "recommend_case", "visible": true, "limit": 2, "source": "auto"},
    {"key": "lecture", "visible": true, "limit": 4, "source": "auto"}
  ]
}
```

### 4.13 枚举字典

| 枚举 | 取值 | 说明 |
|-|-|-|
| 身份 `identity` | `high_school`、`college`、`international`、`working`、`other`、`educator` | 对应高中生、大学生、留学生、在职人员、其他、教育从业者 |
| 用户状态 `user.status` | `normal`、`muted`、`banned` | 禁言到期自动恢复 |
| 认证状态 `cert.status` | `pending`、`approved`、`rejected` | 驳回可重提 |
| 内容状态 `content.status` | `draft`、`published`、`offline` | 发布与下线均生成版本 |
| 审核状态 `review.status` | `machine_pending`、`passed`、`suspected`、`manual_passed`、`taken_down`、`appealing`、`restored` | 对应 7.2 内容审核状态 |
| 举报状态 `report.status` | `pending`、`valid`、`invalid` | 成立联动下架 |
| 申诉状态 `appeal.status` | `pending`、`approved`、`rejected` | 已恢复 / 维持下架 |
| 敏感词等级 `sensitive_word.level` | `block`、`review`、`replace` | 拦截 / 送审 / 替换 |
| 预约状态 `appointment.status` | `pending`、`accepted`、`completed`、`rejected`、`cancelled`、`closed` | 已关闭仅后台操作 |
| 订单状态 `order.status` | `pending_payment`、`pending_delivery`、`pending_receipt`、`pending_review`、`completed`、`cancelled` | 与 App 状态机一致 |
| 支付方式 `order.pay_channel` | `wechat`、`alipay`、`points` | 积分兑换为 points |
| 商品状态 `goods.status` | `draft`、`scheduled`、`on_shelf`、`off_shelf` | — |
| 优惠券模板状态 `coupon_template.status` | `draft`、`active`、`stopped`、`expired` | — |
| 优惠券实例状态 `coupon_instance.status` | `unused`、`used`、`expired`、`revoked` | 已使用不可回收 |
| 积分变动 `points_ledger.change_type` | `sign_in`、`task`、`exchange`、`adjust`、`freeze`、`unfreeze` | — |
| 汇款状态 `remittance_record.status` | `pending`、`pending_recheck`、`confirmed`、`rejected` | 待确认 / 待复核 / 汇款成功 / 已驳回 |
| 线索状态 `lead.status` | `pending`、`contacted`、`converted`、`invalid` | — |
| 规则版本状态 `rate_rule_version.status` | `draft`、`regression`、`published`、`archived` | 回归中不可发布 |
| 推送任务状态 `push_task.status` | `draft`、`scheduled`、`sending`、`sent`、`cancelled`、`partial_failed` | — |
| 导出任务状态 `sys_export_task.status` | `pending_approval`、`queued`、`processing`、`success`、`failed`、`expired` | — |
| 审批单状态 `sys_approval.status` | `pending`、`approved`、`rejected` | 申请人与审批人分离 |
| 售后工单状态 `after_sale_ticket.status` | `pending`、`processing`、`resolved`、`closed` | — |
## 五、API 接口规格

### 5.1 通用约定

- 基础路径：`/admin-api/v1`。所有接口只接受 HTTPS。
- 请求头：`Authorization: Bearer <access_token>`；`X-Request-Id`（调用方生成，便于日志追踪）；状态变更类接口必须带 `X-Idempotency-Key`；敏感接口带 `X-Sensitive-Token`。
- 请求体为 JSON，字段使用小驼峰；时间使用 ISO 8601（如 `2026-12-16T10:00:00+08:00`）；分页参数 `page` 从 1 开始，`pageSize` 最大 100。
- 响应结构：`{ "code": 0, "message": "ok", "request_id": "...", "data": {} }`；分页数据为 `{ "list": [], "page": 1, "pageSize": 20, "total": 0 }`。
- 列表接口统一支持 `sortBy`、`sortOrder`（asc 或 desc）；导出类接口使用同一套筛选参数。
- 权限码写在接口清单中，未标注"登录即可"的接口均校验权限码。
- 错误码见 5.4；HTTP 状态码统一为 200，业务结果看 `code`（文件下载、导出下载除外）。

### 5.2 接口清单

**认证与工作台**

| 方法 | 路径 | 说明 | 权限码 |
|-|-|-|-|
| POST | `/auth/login` | 账号密码登录，返回 access_token 与 refresh_token | 公开 |
| POST | `/auth/refresh` | 使用 refresh_token 换取新令牌（轮换） | 公开 |
| POST | `/auth/logout` | 退出登录，当前会话失效 | 登录即可 |
| GET | `/auth/me` | 当前账号、角色与权限码 | 登录即可 |
| POST | `/auth/otp/send` | 发送敏感操作验证码 | 登录即可 |
| POST | `/auth/otp/verify` | 校验验证码并返回 sensitive_token | 登录即可 |
| GET | `/dashboard/todos` | 角色化待办汇总 | `dashboard:view` |
| GET | `/dashboard/overview` | 概览指标 | `dashboard:view` |
| GET | `/dashboard/funnel` | 转化漏斗 | `dashboard:view` |

**用户管理**

| 方法 | 路径 | 说明 | 权限码 |
|-|-|-|-|
| GET | `/users` | 用户列表（筛选、搜索、分页） | `user:view` |
| GET | `/users/{id}` | 用户详情 360 | `user:view` |
| POST | `/users/{id}/status` | 禁言、封禁、解除 | `user:status` |
| GET | `/users/{id}/logs` | 用户状态变更与后台操作记录 | `user:view` |

**认证审核**

| 方法 | 路径 | 说明 | 权限码 |
|-|-|-|-|
| GET | `/certifications/students` | 学生实名审核列表 | `cert:student:view` |
| GET | `/certifications/students/{id}` | 学生实名详情（含影像） | `cert:student:view` |
| POST | `/certifications/students/{id}/review` | 学生实名通过或驳回 | `cert:student:review` |
| GET | `/certifications/teachers` | 教师入驻审核列表 | `cert:teacher:view` |
| GET | `/certifications/teachers/{id}` | 教师入驻详情（资料、实名、学历） | `cert:teacher:view` |
| POST | `/certifications/teachers/{id}/review` | 教师入驻通过或驳回 | `cert:teacher:review` |
| GET | `/certifications/teacher-changes` | 教师资料变更列表 | `cert:change:view` |
| POST | `/certifications/teacher-changes/{id}/review` | 资料变更通过或驳回 | `cert:change:review` |
| GET | `/offers` | offer 墙审核列表 | `cert:offer:view` |
| POST | `/offers/{id}/review` | offer 墙通过、驳回或下架 | `cert:offer:review` |

**内容中心**

| 方法 | 路径 | 说明 | 权限码 |
|-|-|-|-|
| GET | `/universities`、`/universities/{id}` | 院校列表与详情（含草稿） | `content:university:view` |
| POST | `/universities`、PUT `/universities/{id}` | 新建或编辑院校草稿 | `content:university:edit` |
| POST | `/universities/{id}/publish`、`/offline` | 发布或下线院校 | `content:university:publish` |
| GET、POST、PUT | `/content-sources`、`/content-sources/{id}` | 数据源登记与授权（scope、授权证明、更新频率、启用） | `content:source:view`、`content:source:edit` |
| POST | `/universities/import`、`/export` | 批量导入（须携带已授权 `source_id`）与导出院校 | `content:university:import`、`content:university:export` |
| PUT | `/universities/{id}/rankings` | 保存三源排名（可空） | `content:university:edit` |
| GET、PUT | `/universities/{id}/admissions`、`/admissions/{stage}` | 查询与保存本科或研究生招生面板 | `content:university:view`、`edit` |
| GET、POST、PUT、DELETE | `/universities/{id}/faculties`、`/faculties/{id}` | 院系列表、新建、修改、删除 | `content:faculty:view`、`edit` |
| GET、POST、PUT | `/leagues`、`/leagues/{id}` | 院校联盟管理 | `content:league:view`、`edit` |
| GET | `/majors`、`/majors/{id}` | 专业列表与详情 | `content:major:view` |
| POST、PUT | `/majors`、`/majors/{id}` | 新建或编辑专业 | `content:major:edit` |
| PUT | `/majors/{id}/careers` | 覆盖保存岗位与薪资列表 | `content:major:edit` |
| POST | `/majors/{id}/publish`、`/offline` | 专业发布或下线 | `content:major:publish` |
| GET | `/ranking-boards`、`/ranking-boards/{id}`、`/ranking-boards/{id}/items` | 榜单列表、详情与条目 | `content:ranking:view` |
| POST、PUT | `/ranking-boards`、`/ranking-boards/{id}` | 新建或编辑榜单 | `content:ranking:edit` |
| POST | `/ranking-boards/{id}/items/import` | 批量导入榜单条目（校验来源授权，返回匹配失败清单） | `content:ranking:edit` |
| POST | `/ranking-boards/{id}/publish` | 发布榜单 | `content:ranking:publish` |
| GET | `/cases`、`/cases/{id}` | 案例列表与详情 | `content:case:view` |
| POST、PUT | `/cases`、`/cases/{id}` | 创建或编辑案例 | `content:case:edit` |
| POST | `/cases/{id}/review` | 案例通过、驳回或下架 | `content:case:review` |
| GET | `/enrollment-projects`、`/enrollment-projects/{id}` | 招生项目列表与详情 | `content:project:view` |
| POST、PUT | `/enrollment-projects`、`/enrollment-projects/{id}` | 新建或编辑招生项目 | `content:project:edit` |
| POST | `/enrollment-projects/{id}/publish`、`/offline` | 发布或下线招生项目 | `content:project:publish` |
| GET、POST、PUT | `/institutions`、`/institutions/{id}` | 机构与客服二维码管理 | `content:project:view`、`edit` |
| GET、POST、PUT | `/credit-projects`、`/credit-projects/{id}` | 学分转化项目 | `content:credit:view`、`edit` |
| GET、PUT | `/credit-intro-pages/{code}` | 学分转化入口说明页 | `content:credit:view`、`edit` |
| POST | `/credit-projects/{id}/publish`、`/offline` | 发布或下线学分转化项目 | `content:credit:publish` |
| GET、POST、PUT | `/service-plans`、`/service-plans/{id}` | 服务方案管理 | `content:plan:view`、`edit` |
| POST | `/service-plans/{id}/publish`、`/offline` | 发布或下线服务方案 | `content:plan:publish` |
| GET、POST、PUT | `/lectures`、`/lectures/{id}` | 科研讲座管理 | `content:lecture:view`、`edit` |
| POST | `/lectures/{id}/publish`、`/offline` | 发布或下线讲座 | `content:lecture:publish` |
| GET、POST、PUT | `/topics`、`/topics/{id}` | 话题管理 | `ugc:topic:view`、`edit` |
| POST | `/topics/{id}/recommend` | 话题推荐、置顶、停用 | `ugc:topic:edit` |
| GET、PUT | `/hot-searches`、`/ugc-hot-spots`、`/rate-hot-universities` | 搜索热词、闪留学热点、大家都在测配置 | `content:hot:view`、`edit` |
| POST | `/files/upload-token` | 获取文件直传凭证 | 登录即可 |
| GET | `/files/{id}/preview` | 生成带水印的预览地址（敏感文件需二次验证） | 登录即可 |

**社区治理**

| 方法 | 路径 | 说明 | 权限码 |
|-|-|-|-|
| GET | `/posts`、`/posts/{id}` | 帖子审核列表与详情 | `ugc:post:view` |
| POST | `/posts/{id}/moderate`、`/posts/batch-moderate` | 帖子通过、下架、恢复（单条或批量） | `ugc:post:moderate` |
| POST | `/posts/{id}/feature` | 加精与取消加精 | `ugc:post:feature` |
| GET | `/comments`、POST `/comments/{id}/moderate` | 评论列表与处置 | `ugc:comment:moderate` |
| GET | `/discussions`、POST `/discussions/{id}/moderate` | 院校讨论列表与处置 | `ugc:discussion:moderate` |
| GET、POST、PUT、DELETE | `/sensitive-words`、`/sensitive-words/{id}` | 敏感词增删改查 | `ugc:sensitive:view`、`edit` |
| POST | `/sensitive-words/import` | 敏感词批量导入 | `ugc:sensitive:edit` |
| GET | `/reports`、`/reports/{id}` | 举报单列表与详情 | `ugc:report:view` |
| POST | `/reports/{id}/handle` | 举报成立或不成立，可联动处置 | `ugc:report:handle` |
| GET | `/appeals`、POST `/appeals/{id}/review` | 申诉列表与复核 | `ugc:appeal:view`、`review` |
| PUT | `/ugc/city-config` | 城市分发配置 | `ugc:city:edit` |

**测试与智能**

| 方法 | 路径 | 说明 | 权限码 |
|-|-|-|-|
| GET、POST | `/rate-rules/versions` | 规则版本列表、新建草稿 | `exam:rule:view`、`edit` |
| GET、PUT | `/rate-rules/versions/{id}` | 版本详情、保存草稿 | `exam:rule:view`、`edit` |
| POST | `/rate-rules/versions/{id}/simulate` | 模拟器，不落库 | `exam:rule:edit` |
| POST | `/rate-rules/versions/{id}/regression` | 触发回归用例集 | `exam:rule:edit` |
| POST | `/rate-rules/versions/{id}/publish` | 发布（回归未通过返回 40901） | `exam:rule:publish` |
| POST | `/rate-rules/versions/{id}/rollback` | 基于该历史版本生成新版本 | `exam:rule:publish` |
| GET、PUT | `/rate-rules/base-config` | 表单字段与满分配置 | `exam:rule:view`、`edit` |
| GET | `/rate-tests/records`、`/rate-tests/records/{id}` | 测试记录与报告 | `exam:record:view` |
| GET、POST、PUT | `/other-tests`、`/other-tests/{id}` | 其他测试管理 | `exam:other:view`、`edit` |
| GET、PUT | `/other-tests/{id}/questions`、`/bands` | 题目与结果区间覆盖保存 | `exam:other:edit` |
| POST | `/other-tests/{id}/publish` | 发布其他测试 | `exam:other:publish` |
| GET、PUT | `/ai/config` | AI 小闪配置（额度、提示词、模型参数、日成本告警阈值） | `exam:ai:view`、`edit` |
| GET | `/ai/usage/daily` | AI 日成本统计（按日期、场景） | `exam:ai:view` |
| GET | `/ai/sessions`、`/ai/sessions/{id}` | AI 会话审计 | `exam:ai:view` |
| GET、PUT | `/translation/config` | 翻译配置 | `exam:translation:view`、`edit` |

**预约与线索**

| 方法 | 路径 | 说明 | 权限码 |
|-|-|-|-|
| GET | `/appointments`、`/appointments/{id}` | 预约列表与详情 | `crm:appointment:view` |
| POST | `/appointments/{id}/reassign` | 改派老师 | `crm:appointment:update` |
| POST | `/appointments/{id}/close` | 关闭预约 | `crm:appointment:update` |
| POST | `/appointments/{id}/remind` | 催办老师 | `crm:appointment:update` |
| GET | `/leads`、`/leads/{id}` | 留资线索列表与详情 | `crm:lead:view` |
| POST | `/leads/{id}/assign` | 分配跟进人 | `crm:lead:update` |
| POST | `/leads/{id}/follow` | 添加跟进记录 | `crm:lead:update` |
| POST | `/leads/{id}/status` | 更新线索状态 | `crm:lead:update` |

**交易**

| 方法 | 路径 | 说明 | 权限码 |
|-|-|-|-|
| GET | `/goods`、`/goods/{id}` | 商品列表与详情 | `trade:goods:view` |
| POST、PUT | `/goods`、`/goods/{id}` | 新建或编辑商品 | `trade:goods:edit` |
| POST | `/goods/{id}/publish`、`/offline`、`/sort` | 上架（立即或定时）、下架、调整排序 | `trade:goods:publish` |
| GET | `/orders`、`/orders/{id}` | 订单列表与详情 | `trade:order:view` |
| POST | `/orders/{id}/ship` | 虚拟发货或补发 | `trade:order:ship` |
| POST | `/orders/{id}/close` | 关闭待付款订单 | `trade:order:update` |
| POST | `/orders/{id}/remark` | 添加内部备注 | `trade:order:update` |
| GET、POST、PUT | `/after-sales`、`/after-sales/{id}` | 售后工单 | `trade:aftersale:view`、`edit` |
| GET | `/orders/reconciliation` | 按日对账汇总 | `trade:order:view` |

**增长**

| 方法 | 路径 | 说明 | 权限码 |
|-|-|-|-|
| GET、POST | `/coupon-templates` | 优惠券模板列表与新建 | `growth:coupon:view`、`edit` |
| GET、PUT | `/coupon-templates/{id}` | 模板详情与编辑 | `growth:coupon:view`、`edit` |
| POST | `/coupon-templates/{id}/publish`、`/stop` | 生效或停用 | `growth:coupon:publish` |
| POST | `/coupons/grant` | 定向发放 | `growth:coupon:grant` |
| POST | `/coupons/{id}/revoke` | 回收未使用券 | `growth:coupon:grant` |
| GET、PUT | `/points/rules` | 积分规则查询与保存 | `growth:points:view`、`edit` |
| GET | `/points/ledger` | 积分流水 | `growth:points:view` |
| POST | `/points/adjustments`、GET `/points/adjustments` | 发起调整、调整单列表 | `growth:points:adjust`、`view` |
| POST | `/points/adjustments/{id}/decision` | 审批通过或驳回 | `growth:points:approve` |

**财务**

| 方法 | 路径 | 说明 | 权限码 |
|-|-|-|-|
| GET、POST、PUT | `/remittance-accounts`、`/remittance-accounts/{id}` | 收款账户管理 | `finance:account:view`、`edit` |
| GET | `/remittances`、`/remittances/{id}` | 汇款单列表与详情 | `finance:remittance:view` |
| POST | `/remittances/{id}/review` | 初审通过或驳回 | `finance:remittance:review` |
| POST | `/remittances/{id}/recheck` | 复核通过或驳回（金额达标时） | `finance:remittance:recheck` |
| GET | `/remittances/statistics` | 汇款统计 | `finance:remittance:view` |

**消息与客服**

| 方法 | 路径 | 说明 | 权限码 |
|-|-|-|-|
| GET、POST、PUT | `/message-templates`、`/message-templates/{id}` | 消息模板 | `message:template:view`、`edit` |
| POST | `/message-templates/{id}/publish` | 模板发布 | `message:template:edit` |
| GET、POST | `/push-tasks`、`/push-tasks/{id}` | 推送任务列表与新建 | `message:push:view`、`edit` |
| POST | `/push-tasks/{id}/send`、`/cancel` | 立即发送、取消 | `message:push:edit` |
| GET | `/message-records` | 消息记录 | `message:record:view` |
| GET、PUT | `/customer-service/config` | 客服配置 | `message:cs:view`、`edit` |
| GET、POST | `/agreements`、POST `/agreements/{id}/publish` | 协议版本与发布 | `message:agreement:view`、`edit` |

**App 配置**

| 方法 | 路径 | 说明 | 权限码 |
|-|-|-|-|
| GET、PUT | `/app-config/home/{identity}` | 首页配置草稿查询、保存 | `config:home:view`、`edit` |
| POST | `/app-config/home/{identity}/publish` | 发布（立即或定时） | `config:home:publish` |
| GET | `/app-config/home/{identity}/versions` | 版本列表 | `config:home:view` |
| POST | `/app-config/home/{identity}/rollback` | 回滚到指定版本 | `config:home:publish` |
| GET、PUT | `/app-config/search` | 搜索与热词配置 | `config:search:view`、`edit` |
| GET、PUT | `/app-config/switches` | 开关中心 | `config:switch:view`、`edit` |
| GET、PUT | `/app-config/invite` | 邀请活动 | `config:invite:view`、`edit` |
| GET、PUT | `/app-config/about` | 版本与关于我们 | `config:about:view`、`edit` |

**数据看板**

| 方法 | 路径 | 说明 | 权限码 |
|-|-|-|-|
| GET | `/analytics/overview`、`/analytics/users`、`/analytics/content` | 总览、用户、内容看板 | `analytics:view` |
| GET | `/analytics/appointments`、`/analytics/trade`、`/analytics/community` | 预约、交易、社区看板 | `analytics:view` |
| GET | `/analytics/remittance`、`/analytics/teachers` | 汇款、老师看板 | `analytics:view` |
| GET | `/analytics/metric-definitions` | 指标口径 | `analytics:view` |
| POST | `/analytics/exports` | 创建看板导出任务 | `analytics:export` |

**系统管理**

| 方法 | 路径 | 说明 | 权限码 |
|-|-|-|-|
| GET、POST、PUT | `/sys/users`、`/sys/users/{id}` | 后台账号 | `sys:user:view`、`edit` |
| POST | `/sys/users/{id}/disable`、`/reset-password` | 停用账号、重置密码 | `sys:user:edit` |
| GET、POST、PUT | `/sys/roles`、`/sys/roles/{id}` | 角色管理 | `sys:role:view`、`edit` |
| PUT | `/sys/roles/{id}/permissions` | 配置角色权限 | `sys:role:edit` |
| GET | `/sys/permissions` | 权限点树 | `sys:role:view` |
| GET、POST、PUT | `/sys/dicts`、`/sys/dicts/{id}`、`/sys/dict-items/{id}` | 数据字典与字典项 | `sys:dict:view`、`edit` |
| GET | `/sys/audit-logs`、`/sys/login-logs`、`/sys/sensitive-access-logs` | 操作日志、登录日志、敏感访问日志 | `sys:audit:view` |
| GET | `/sys/export-tasks`、`/sys/export-tasks/{id}/download` | 导出任务与下载 | `sys:export:view` |
| POST | `/sys/export-tasks/{id}/approve`、`/reject` | 导出审批 | `sys:export:approve` |
| GET | `/sys/approvals`、POST `/sys/approvals/{id}/decision` | 审批中心 | `sys:approval:view`、`approve` |
| GET、PUT | `/sys/params` | 系统参数 | `sys:param:view`、`edit` |

### 5.3 关键接口示例

**1. 教师入驻审核**

`POST /admin-api/v1/certifications/teachers/1001/review`

请求头：`X-Idempotency-Key: 8f1c...`、`X-Sensitive-Token: st_...`

```json
{ "action": "REJECT", "rejectCode": "EDU_CERT_MISMATCH", "remark": "学历证书编号与学信网信息不一致，请重新上传" }
```

响应：

```json
{ "code": 0, "message": "ok", "request_id": "req_01HZY...", "data": { "id": 1001, "status": "rejected" } }
```

**2. 首页配置发布**

`POST /admin-api/v1/app-config/home/college/publish`

```json
{ "versionId": 12, "publishMode": "SCHEDULED", "effectiveAt": "2026-12-17T00:00:00+08:00" }
```

响应：`{ "code": 0, "message": "ok", "request_id": "...", "data": { "versionNo": 5, "status": "scheduled" } }`

**3. 订单补发**

`POST /admin-api/v1/orders/202612160001/ship`

```json
{ "reason": "自动发货失败，补发兑换码" }
```

响应：`{ "code": 0, "message": "ok", "request_id": "...", "data": { "orderId": 202612160001, "status": "pending_receipt", "deliveryId": 9001 } }`

### 5.4 错误码

| 错误码 | 含义 | 典型场景 |
|-|-|-|
| 0 | 成功 | — |
| 40001 | 参数格式错误 | 缺少必填字段、类型不合法 |
| 40002 | 业务校验失败 | 费用下限大于上限、排名重复、状态字段不合法 |
| 40101 | 未登录或令牌无效 | 无令牌、令牌被吊销 |
| 40102 | 令牌过期 | access_token 过期需刷新 |
| 40103 | 需要二次验证 | 查看敏感明文未带 sensitive_token |
| 40104 | 验证码错误或过期 | 二次验证码不匹配 |
| 40301 | 无权限 | 角色没有该权限码 |
| 40401 | 对象不存在 | 对象已删除或未发布 |
| 40901 | 状态冲突 | 规则未过回归就发布、订单状态不允许发货 |
| 40902 | 并发修改 | 版本号或状态在提交前已变化 |
| 40903 | 重复提交 | 幂等键重复、同名校验失败 |
| 42201 | 业务规则不满足 | 积分不足、商品已下架、优惠券不可用 |
| 42901 | 请求过于频繁 | 登录、验证码、接口限流 |
| 50001 | 系统内部错误 | 未预期异常 |
| 50201 | 第三方服务错误 | 支付、OCR、推送返回错误 |
| 50401 | 第三方超时 | 第三方接口超时 |
| 60001 | 导出超出限制 | 超过 5 万行或并发导出超限 |
| 60002 | 导出需要审批 | 含敏感字段但未审批 |
| 70001 | 文件过大 | 超过 500MB |
| 70002 | 文件类型不支持 | 非允许的扩展名 |

## 六、领域事件

| 事件 | 产生方 | 消费方 | 关键载荷 |
|-|-|-|-|
| `cert.student.reviewed` | 认证审核 | 用户服务、消息服务 | certId、userId、result |
| `cert.teacher.reviewed` | 认证审核 | 用户服务、名师主页、消息服务 | certId、userId、result |
| `cert.offer.reviewed` | 认证审核 | 名师主页、消息服务 | offerId、teacherId、result |
| `content.published` | 内容管理 | 缓存、搜索索引 | bizType、bizId、versionId |
| `content.offline` | 内容管理 | 缓存、搜索索引 | bizType、bizId |
| `ugc.post.taken_down` | 社区治理 | 消息服务、看板 | postId、reasonCode |
| `report.created` | App 社区 | 待办中心 | reportId、target |
| `appeal.reviewed` | 社区治理 | 消息服务、缓存 | appealId、result |
| `appointment.submitted` | App 预约 | 老师通知、SLA 任务 | appointmentId、teacherId |
| `appointment.reassigned` | 预约管理 | 消息服务 | appointmentId、fromTeacher、toTeacher |
| `order.paid` | 支付回调 | 交易、虚拟发货 | orderId、channel、amount |
| `order.delivery_failed` | 交易 | 待办中心、告警 | orderId、reason |
| `points.adjusted` | 增长 | 消息服务 | userId、amount、operator |
| `remittance.reviewed` | 财务 | 消息服务、看板 | recordId、result |
| `config.published` | 配置中心 | 缓存失效 | configType、identity、versionNo |
| `rule.published` | 测试规则 | 缓存失效 | versionId |
| `push.task.scheduled` | 消息 | 推送调度 | taskId、scheduleAt |

事件统一经 `outbox_event` 表写入并投递 RocketMQ；消费端必须幂等（以事件 ID 去重）。

## 七、非功能实现要点

### 7.1 性能

- 大表（`sys_operation_log`、`post`、`order`、`rate_test_record`、`metric_daily`）按 `created_at` 建索引并按月归档或分区。
- 列表深度分页限制 1000 页；导出使用游标分批查询，避免 `OFFSET` 过大。
- 院校、专业、配置等读多写少的数据走 Redis；命中率与耗时应纳入监控。
- 看板查询从只读从库取数，聚合数据来自 `metric_daily`；大范围查询超过 2 秒的超时中断并提示缩小日期范围。
- 图片列表使用缩略图参数；导出任务限制并发数为 3。

### 7.2 安全

- 所有查询使用参数化 SQL，禁止字符串拼接；富文本入库前做 XSS 白名单过滤（仅允许安全标签）。
- 越权测试纳入自动化：每个接口至少准备一条"无权限角色访问应返回 40301"的负向用例。
- 登录接口与 OTP 接口按 IP 与账号双维度限流；账号密码错误信息不区分"账号不存在"与"密码错误"。
- 敏感字段的日志、埋点、错误信息必须脱敏；全局异常处理器过滤参数回显。
- 依赖漏洞扫描与镜像扫描纳入 CI；高危漏洞阻断合并。
- 数据留存：操作日志、敏感访问日志不少于 18 个月；汇款、订单、支付流水、对账与财务导出记录不少于 5 年；到期归档，不物理删除（【已定 Q11】）。

### 7.3 可观测

- 每个请求带 `request_id`，日志、链路、审计三条线可用 `request_id` 串起来。
- 关键指标：接口耗时 P95、错误率、队列积压、导出任务耗时、定时任务失败次数、第三方调用成功率。
- 告警：5xx 错误率超过 1%、支付回调失败、自动发货失败率上升、SLA 扫描任务未运行、数据库主从延迟超过 10 秒。

### 7.4 备份与容灾

- MySQL 每日全量备份并保留 30 天，binlog 实时归档；对象存储开启版本与跨区备份（P1）。
- 每季度执行一次恢复演练，记录恢复耗时与数据完整性。
- 配置与密钥纳入变更审计，禁止个人账号直连生产数据库。

## 八、初始化、数据迁移与导入

### 8.1 初始化数据

`V2__seed_base.sql` 写入：

- 9 个内置角色与权限点全量映射；初始超级管理员账号（首次登录强制改密）；其他管理员按业务方名单通过 8.2 模板导入，角色分配与审批人名单同步初始化（【已定 Q10】）。
- 数据字典：身份、国家与地区、专业门类与学科、标签、驳回原因模板、举报理由、任务键。
- 系统参数：预约响应 24 小时、升级 48 小时、支付超时 15 分钟、自动收货 7 天、评价超时 15 天、推送上限 3 条、导出 5 万行、登录锁定 5 次 15 分钟、汇款复核阈值 50000 元、汇款审核时限 1 个工作日、AI 日成本告警阈值、财务记录留存 5 年。
- 积分默认规则：7 日签到奖励与 6 个每日任务（与 App PRD 4.19.3 一致）。
- 7 个功能开关初始状态：服务方案关闭（无内容），其余按上线范围开启。

### 8.2 批量导入模板

| 模板 | 列 | 校验 |
|-|-|-|
| 管理员名单导入 | 账号、姓名、手机号、邮箱、角色编码 | 角色存在；账号唯一；初始密码随机并强制改密 |
| 数据源登记导入 | 来源名称、适用范围、授权状态、授权证明文件、更新频率、负责人 | 适用范围在院校 / 排名 / 专业 / 薪资四类内；授权状态为已确认时必须上传授权证明 |
| 院校导入 | 中文名、英文名、缩写、别名、国家代码、省市、简介、Logo URL、source_id | 中英文名必填；同国家内英文名唯一；国家代码在字典内；source_id 须指向已确认且启用的数据源 |
| 排名条目导入 | 榜单 ID、院校名、名次、source_id | 名次为正整数且不重复；院校名匹配失败进入待匹配清单；source_id 须已授权 |
| 专业导入 | 中文名、英文名、门类、学科、定义 | 门类与学科在字典内；英文名唯一 |
| 岗位薪资导入 | 专业英文名、岗位名、英文名、平均年薪、年份、来源、source_id | 专业存在；年薪为正数；source_id 须已授权 |
| 优惠券定向发放 | 用户 ID 或手机号 | 账号存在且未注销；重复行去重并提示 |
| 敏感词导入 | 词、等级、分类 | 等级在三类内；重复词覆盖并提示 |

### 8.3 与 App 的联调顺序

1. 管理端发布院校、专业、榜单、配置的读接口就绪后，App 侧先用测试数据联调展示。
2. 认证、预约、订单、汇款回写按下发事件联调，保证两端状态一致。
3. 上线前执行全量 BDD 冒烟与关键链路演练（发布 → App 可见 → 下单 → 补发 → 看板）。

## 九、里程碑与交付

| 里程碑 | 内容 | 出口标准 | 建议周期 |
|-|-|-|-|
| M1 规格冻结 | PRD、TDD、BDD 评审通过，OpenAPI 骨架生成 | 需求 ID 与 BDD 用例一一对应 | 2 天 |
| M2 基础骨架 | 登录、RBAC、审计、导出中心、审批中心、文件服务 | 鉴权与审计用例通过 | 3 天 |
| M3 P0 模块 | 用户、认证、内容、社区、测试规则、预约、商品订单、优惠券积分、汇款、消息、首页配置、看板总览 | P0 的 BDD 用例全部通过 | 10 天 |
| M4 P1 模块 | 资料变更、联盟、学分转化、服务方案、讲座、线索、售后、对账、专题看板、版本回滚 | P1 用例通过，回归无新增失败 | 5 天 |
| M5 联调与上线 | 与 App 联调、灰度、数据初始化、演练 | 冒烟与关键链路通过，监控与告警就绪 | 3 天 |

周期为建议值，按人力与 AI 代理并行度调整；无论周期如何压缩，M1 与 P0 的 BDD 门禁不可跳过。

## 十、V1.1 已定决策的工程落点

本章逐条对应 PRD V1.1 第十三章 ADM-Q01～Q13，作为开发与验收的补充依据。

| 决策 | 工程落点 |
|-|-|
| Q01 汇款 SLA 与双人复核 | `sys_config` 增加 `remittance_review_sla_workdays=1`、`remittance_recheck_threshold=50000`；`remittance_record.sla_due_at` 按工作日历计算；定时任务 `remittanceSlaScan` 扫描超时记录进入待办并标红；复核接口校验复核人不得等于初审人；金额达到阈值时 `recheck_required=1` |
| Q02 银行流水核验 | 首期只保留人工审核字段，不做银企直连；二期评估渠道对账文件时在 `remittance_record` 扩展核验状态与对账批次号 |
| Q03 收款账户与资金合规 | `remittance_account` 必须关联 `confirm_file_id` 才能启用；对外只读取 `status=active` 且 `is_default=1` 的账户；无可用账户时 App 汇款配置接口返回 40401、首页汇款入口隐藏 |
| Q04 数据来源与授权 | 新增 `content_source` 表；`university`、`university_ranking`、`major_career`、`ranking_board` 增加 `source_id`；批量导入校验来源为已确认且启用，否则返回 40002；人工录入未绑定来源时 `source_note` 必填 |
| Q05 案例发布 | `global_case.source` 枚举为 `teacher_lead`、`ops_entry`；不提供老师端发布接口；运营创建时选择来源并可关联 `author_teacher_id` |
| Q06 举报时效口径 | 举报处理时效只写入 `metric_def` 作为内部考核指标；App 接口与客服话术模板不输出时限字段 |
| Q07 敏感词来源 | 机审调用第三方内容安全服务，命中结果写入 `post_review_log`（`stage=machine`）；自建 `sensitive_word` 作为业务词补充，拦截等级优先于送审与替换 |
| Q08 指标口径版本 | `metric_def` 增加 `version`、`confirmed_by`、`confirmed_at`，主键改为 `(metric_key, version)`；看板接口返回 `metric_version`；口径变更新增版本行，不改历史行 |
| Q09 单租户 | 所有表不设 `tenant_id`；`institution` 保持现有字段；数据范围不含机构维度 |
| Q10 管理员名单 | `V2__seed_base.sql` 只建超级管理员；其余账号按 8.2 管理员名单模板导入，角色与审批人名单同步初始化 |
| Q11 导出审批与留存 | 导出审批校验：申请人为运营负责人时审批人只能为超级管理员；数据清理任务只删除过期导出文件，不删除操作日志、敏感访问日志与财务记录；保留期分别不少于 18 个月与 5 年 |
| Q12 消息供应商 | `sys_config` 增加短信与推送供应商参数（签名、模板 ID、预算上限）；未配置时 `push_task` 发送校验失败并降级为站内信；密钥只在配置中心加密存储、只读展示 |
| Q13 AI 成本告警 | 新增 `ai_usage_daily` 表与每日成本汇总任务；当日成本达到 `ai_daily_cost_alert` 时向运营负责人与系统管理员发送站内信与短信，`alert_sent=1`；不自动修改 `feature_switch`，由运营手动关闭 AI 总开关 |
