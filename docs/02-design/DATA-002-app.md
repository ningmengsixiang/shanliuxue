---
project_id: shanliuxue
doc_id: DATA-002
doc_type: DATA
spec_version: 1.0.0
schema_version: 0.1.0
status: 已冻结
owner: 架构/数据
updated_at: 2026-12-17
changelog:
  - 0.1.0 | 2026-12-17 | 初始 App 数据模型草稿：App 对象、TDD 逻辑表关系、数据获取契约、缓存/清理、PII/保留与 TDD 缺表登记
  - 1.0.0 | 2026-12-17 | 用户回复「继续」确认采纳假设；冻结 1.0.0 基线
---

# App 数据模型 DATA-002（草稿）

> **状态：草稿，未冻结，未落库。** `schema_version: 0.1.0` 是本文件的文档/逻辑契约候选版本，**不是已执行的 DDL 版本**。TDD 的 95 张逻辑表尚未映射到 `slx_*` 物理表（CLAR-007/011），本文件不提供可执行 DDL。
>
> App 技术栈为「建议假设（待用户确认）」（ADR-013 / CLAR-001）。App 客户端没有独立数据库真源：**服务端为唯一真源**，本地只有可丢弃缓存与少量本地数据。
>
> 输入：`PRD-001-app.md`、App PRD V1.2 §6/§7/§9、`DATA-001.md`（TDD 逻辑表）、`SDD-002-app.md`、`API-002-app.yaml`、`UI-001.md`。

## 1. 范围与建模约定

- 本文描述 **App 端数据对象（视图/DTO）**、其与 TDD 逻辑表的关系、获取/缓存/清理规则。**不定义**数据库物理表、索引、DDL —— 那些属 DATA-001 / DBA 迁移（CLAR-007/011）。
- `app_user`、`post` 等使用 DATA-001 的 **TDD 逻辑名**，不声称它们是已落库物理名；未来物理名为 `slx_*`（D-10），需逐表映射。
- 主键统一用 **字符串**（服务端 ID，可能是雪花 ID）——客户端不得假定为数值；金额用十进制字符串，禁止浮点运算；时间用 ISO-8601 UTC。
- 缺失值用 `null` / 缺省字段表达，UI 显示「—」；**不得用 0、占位排名或假数据替代**（NFR-APP-006）。
- 枚举使用稳定英文码，中文仅做显示映射；未知枚举降级「其他」并上报，不崩溃。身份枚举见 §3.1。
- 敏感数据沿用 S1–S4：S1 公开、S2 个人一般、S3 个人敏感、S4 资金与风控（管理端 PRD §3.2）。**S2–S4 默认脱敏**。

## 2. schema_version 与版本规则

| 版本字段 | 值（候选） | 说明 |
|---|---|---|
| 本文 `spec_version` / `schema_version` | `0.1.0` | 逻辑数据契约版本；与全体系同 `spec_version`；**未冻结、未落库** |
| API 契约版本 | `API-002` 的 `x-spec-version: 0.1.0` | 与本文同版；接口变化需同步 |
| 客户端本地 DB schema | `app_db_schema_version: 1` | 仅本地缓存库；建议用 Drift 的 `schemaVersion=1`；升级需迁移/清缓存 |
| 服务端物理 schema | 未定（`schema_version` 待 DATA-001 落） | 依赖 CLAR-007/011；不得引用本文件当 DDL |

规则：
1. 数据契约变更：先改 DATA-002/API-002 → 评审 → 升版本；重大变更走 CR（CR 模板缺，GAP-001-24）。
2. App 本地 DB 升级：只增表/列或做迁移；**迁移失败只能丢弃缓存，不能丢用户草稿**（无法迁移时提示用户导出）。
3. 响应可带 `schemaVersion`/`revision`（见 §5）；客户端不因未知字段/未知枚举崩溃。
4. 不使用本文件的 `schema_version` 当数据库 migration 号或去执行 SQL。

## 3. App 数据对象（客户端视图）

### 3.1 身份与枚举

- 身份 `identity`：`HIGH_SCHOOL`（高中生）、`UNDERGRADUATE`（大学生）、`OVERSEAS_STUDENT`（留学生）、`EMPLOYED`（在职人员）、`OTHER`（其他）、`EDUCATOR`（教育从业者）。**仅为 API 英文码建议**，显示中文按 Q1；「研究生」并入大学生。
- 其他建议枚举：`studentCertStatus = NONE|PENDING|APPROVED|REJECTED`；`teacherCertStatus = NONE|DRAFT|PENDING|APPROVED|REJECTED`；`appointmentStatus = PENDING|ACCEPTED|REJECTED|COMPLETED|CANCELLED`；`orderStatus = PENDING_PAYMENT|PENDING_SHIPMENT|PENDING_RECEIPT|PENDING_REVIEW|COMPLETED`；`contentStatus = PUBLISHED|UNDER_REVIEW|REMOVED|APPEAL_PENDING|RESTORED`；`matchTier = SPRINT|CORE|SAFETY`（冲刺/核心/保底）。
- 以上枚举全部列于 API-002 `components.schemas` 的 `x-enum-labels`；以服务端返回为准。

### 3.2 对象清单（逻辑视图）

| App 对象 | 关键字段（摘要） | 来源（TDD 逻辑表 / API） |
|---|---|---|
| AuthSession | accessToken、refreshToken、expiresAt、userId、identity | 无独立 TDD 表（服务端会话，建议 Redis）；AUTH-* |
| UserProfile / MeSummary | userId、昵称、头像、签名、邮箱（脱敏回显）、身份、关注/粉丝数、认证状态、积分概览 | `app_user`、`student_certification`、`teacher_profile`；ME-001/010 |
| Agreement / Consent | 协议 code、类型、版本、生效时间、正文；同意版本 ID、时间 | `agreement`(+ 缺用户同意表，见 §6) |
| HomeSnapshot | identity、blocks[]（type/title/order/可见/items/更多）、banner | `app_config_version` + 各内容表；HOME-001 |
| University | id、中英文名、缩写、Logo、地区、世界/区域排名、浏览量；详情含排名三源（year/rank/source）、媒体、招生面板、院系计数 | `university` `university_ranking` `university_media` `university_admission_profile`；UNIV-001/002 |
| Faculty / UniversityProgram | 院系名、专业数、学士/硕士/博士项目、项目名、学制、学费 | `faculty` `faculty_major` `university_program`；UNIV-003/004 |
| League | 联盟名、简介、成员院校（按后台顺序） | `league` `league_university`；UNIV-005/006 |
| RankingBoard | 榜名、机构、年份、简介、院校总数、排名条目 | `ranking_board` `ranking_board_item`；RANK-001/002 |
| Major | 中英文名、门类、学科、简介、分支、课程、就业、岗位薪资（含来源/年份） | `major` `major_career`；MAJOR-001/002 |
| GlobalCase | 标题、标签、点赞、作者（认证老师）、意向、背景、故事、深度分析 | `global_case`；CASE-001/002 |
| EnrollmentProject | 项目、院校、专业标签、学制、学费、录取率、截止时间、学期、简介 | `enrollment_project` `institution`；PROGRAM-001..003 |
| TeacherProfile | 姓名、头像、认证徽章、城市、标签、擅长阶段/国家/业务、关注/粉丝、offer 墙、动态 | `teacher_profile` `offer_wall_item` `app_user`；TEACHER-001/002 |
| OfferWallItem | 院校、offer 数、录取年份、截图（经审核后展示）、审核状态/驳回原因 | `offer_wall_item`；TCH-008..010 |
| Appointment | 预约 ID、学生、老师、12 项表单字段、状态、响应时间、驳回原因 | `appointment` `appointment_log`；APPT-001..005 |
| StudentCertification | 姓名、证件号（仅掩码）、有效期、证件影像 fileId、状态、驳回原因 | `student_certification`；CERT-001..003 |
| TeacherCertification | 实名+学历（证书、编号、发证时间）、活体结果（仅状态）、审核状态 | `teacher_certification`；TCH-005..007 |
| CreditProject | 项目/院校/性质/服务费（RMB）/地区/简介 | `credit_project` `credit_intro_page`；CT-001/002 |
| ServicePlan | 名称、适用人群、包含服务、价格区间、国家、申请阶段 | `service_plan`；PLAN-001/002 |
| Lecture / LectureProgress | 标题、封面、时长、播放量、发布日期、简介、相关院校/老师；播放位置 | `lecture`（进度缺表，§6）；LECTURE-001..003 |
| RateTestRecord | 院校、申请项目、四项成绩、学术 B1–B5、语言 L1–L10、档位、意见/建议、名师推荐、免责声明、规则版本 | `rate_test_record` `rate_rule_version`；RATE-001..005 |
| OtherTestRecord | 类型、得分、结果文案、建议；题目/选项 | `other_test*` `other_test_record`；OTHER-001..004 |
| CommunityPost / Comment | 作者、标题、正文、图集、分类、话题、@、地点、时间、地区、点赞/评论/收藏数、内容状态 | `post` `comment` `discussion`；COMM-001..013 |
| Topic | 话题名、简介、浏览/动态数、关注、排序 | `topic`；COMM-009/010 |
| Message | 类型（系统/预约/订单兑换/互动）、标题、副标题、时间、已读 | `message_record`；MSG-001..004 |
| UnreadSummary | total、byType、是否有未读 | `message_record` 汇总；MSG-002 |
| PointsAccount / PointsLedger | balance（余额）、available（可用）、frozen、pending、连续签到、任务 | `points_ledger` `points_rule` `user_task_progress`（签到/任务缺表，§6）；POINTS-* |
| SchoolListItem | universityId、tier（冲刺/核心/保底）、最近排名、N 人选择 | 缺表（§6）；SCHOOL-001..005 |
| CollectionItem | 类型（六类）、目标 ID、标题/摘要图；收藏时间 | 缺表（§6）；ME-007..009 |
| Goods / Cart / Order / Coupon | 商品、积分价/现金价、库存/已兑换；购物车；订单金额构成、状态机、倒计时；券（面额/门槛/有效期/状态） | `goods` `order*` `payment_record` `coupon_instance`；MALL/CART/ORDER/COUPON |
| RemittanceRecord | 收款账户（脱敏）、金额、币种、汇款时间、凭证 fileId、状态、驳回原因 | `remittance_record` `remittance_account`；REMIT-001..004 |
| AiSession / AiMessage | 会话、消息、角色、内容、免责声明；quota 用量 | `ai_session` `ai_message` `ai_usage_daily`；AI-* |
| TranslationRecord | 原文/译文、语言对、场景、OCR 来源、时间 | **无 TDD 表（§6）**；TRANS-* |
| InvitationConfig / AboutInfo | 活动文案、面额、规则、有效期；关于我们、协议入口 | `app_config_version` `agreement`；INVITE-001、ABOUT-001 |
| Local: SearchHistory | keyword、scope、时间 | 仅本地 Drift，不上传 |
| Local: PostDraft | 标题、正文、分类、话题、图片 fileId、地点 | 仅本地 Drift，不上传（建议） |
| Local: DeviceRegistration | platform、pushToken、appVersion | 服务端需设备表（§6）；MSG-005/006 |

> 所有「字段字典」以 PRD V1.2 §6 与 API-002 schema 为准；本表只列 App 需要的摘要，不是全字段表。

## 4. 与 TDD 逻辑表的关系（DATA-001 的 95 张）

### 4.1 直接用于 App 的 TDD 逻辑表

| 域 | TDD 逻辑表（DATA-001 名） | App 使用方式（读 / 写） | 备注 |
|---|---|---|---|
| 用户认证 | `app_user` | R 本人资料/公开主页；W 资料字段（ME-002） | 不含管理端 `sys_user` |
| 用户认证 | `user_status_log` | 仅服务端；App 看到状态结果 | 封禁提示 |
| 用户认证 | `student_certification` | R 状态/驳回；W 提交（CERT-002/003） | 证件影像不返回明文 |
| 用户认证 | `teacher_certification` | R/W 老师端提交 | 活体仅状态 |
| 用户认证 | `teacher_profile` | R 公开主页；W 本人资料 | 变更审核中显示旧资料 |
| 用户认证 | `teacher_profile_change` | 不直读；审核通过后覆盖公开资料 | 审核中旧资料仍对外 |
| 用户认证 | `offer_wall_item` | R 已通过条目；W 提交（TCH-009） | 驳回原因仅本人 |
| 内容 | `university` `university_admission_profile` `university_ranking` `university_media` | R 详情（含三源排名） | 缺失为 null →「—」；含来源/年份 |
| 内容 | `faculty` `faculty_major` `university_program` | R | 学历项目 Tab |
| 内容 | `league` `league_university` | R | 成员顺序按后台配置 |
| 内容 | `major` `major_career` | R | 岗位薪资须有来源、年份 |
| 内容 | `ranking_board` `ranking_board_item` | R | 同院校多榜分别存储 |
| 内容 | `global_case` | R；点赞/关注由互动关系表或计数 | 学生只读 |
| 内容 | `enrollment_project` `institution` | R | 客服二维码只取机构公开配置 |
| 内容 | `credit_project` `credit_intro_page` | R | 服务费 RMB，不含学费 |
| 内容 | `service_plan` | R | 内容未就绪时入口隐藏 |
| 内容 | `lecture` | R | 播放进度见 §6 |
| 内容 | `topic` | R | 关注关系见 §6 |
| 内容 | `hot_search` `ugc_hot_spot` `rate_hot_university` | R | 运营配置生效时间 |
| 内容 | `content_version` | 仅服务端解析当前发布快照；App 只读结果 | 草稿不可见 |
| 内容 | `content_source` | 仅服务端；不在 App 展示 | 未授权数据不可导入（管理端） |
| 社区 | `post` `comment` `discussion` | R；W 发布/评论/讨论 | 先发后审；讨论按院校过滤 |
| 社区 | `report` `appeal` | W 举报/申诉；R 仅本人状态 | 7 天申诉 |
| 社区 | `sensitive_word` `post_review_log` | 不向 App 返回 | 服务端审核；管理端看 |
| 测试与 AI | `rate_test_record` | R 本人；W 提交 | 规则版本存记录 |
| 测试与 AI | `rate_rule_version` | 仅服务端计算；App 只取表单配置 | 不返回阈值/内部规则 |
| 测试与 AI | `other_test` `other_test_question` `other_test_result_band` `other_test_record` | R 题目/结果；W 提交 | 配置未就绪不开放 |
| 测试与 AI | `ai_config` | 服务端；App 只取开关/公开提示词 | 管理端配置 |
| 测试与 AI | `ai_session` `ai_message` `ai_usage_daily` | R 本人会话；W 发送/删除 | 额度服务端计费 |
| 预约线索 | `appointment` `appointment_log` | R/W 预约；老师端处理 | 学生改期=重新提交 |
| 预约线索 | `lead` `lead_follow` | W 留资（LEAD-001）；R 后续咨询记录 | 来源=学分转化/方案 |
| 交易增长 | `goods` | R 商品 | 只虚拟商品首期 |
| 交易增长 | `order` `order_item` `order_delivery` `order_status_log` `payment_record` | R 本人订单；W 创建/支付/取消/确认/评价 | 金额服务端算，状态下发 |
| 交易增长 | `after_sale_ticket` | App 不直接读；首期售后走客服 | Q13 |
| 交易增长 | `coupon_template` `coupon_instance` | R 本人券；W 领取 | 每单 1 张，不叠加 |
| 交易增长 | `points_ledger` `points_adjustment` `points_rule` `user_task_progress` | R 本人积分/任务；W 签到/领奖 | 签到记录缺表 §6 |
| 财务 | `remittance_account` | R 脱敏后的启用默认账户；无 → 40401 | 不返回内部账户 ID |
| 财务 | `remittance_record` | R 本人；W 提交（REMIT-002） | 状态/驳回原因 |
| 财务 | `remittance_review_log` | 不向 App 返回 | 仅管理端 |
| 消息配置 | `message_record` | R 本人；W 已读 | 客服不进消息中心 |
| 消息配置 | `agreement` | R 当前生效版本/正文 | 协议版本只读 |
| 消息配置 | `app_config_version` `feature_switch` | R bootstrap | 发布后 ≤1 分钟生效目标 |
| 消息配置 | `customer_service_config` | 服务端提供客服二维码/第三方入口；App 不读原始配置 | 首期第三方客服 |
| 消息配置 | `message_template` `push_task` `push_send_log` `outbox_event` | 不向 App 返回 | 仅服务端 |
| 数据 | `metric_def` `metric_daily` | 不向 App 返回 | 管理端看板 |
| 系统 | `sys_*`（模板系统表） | App 不直接访问 | App 文件用签名 URL |

### 4.2 不进入 App 的 TDD 表

`sys_*` 管理端账号/权限/菜单/日志/导出/审批；`content_source`；`sensitive_word`；`post_review_log`；`remittance_review_log`；`metric_*`；`outbox_event`；`push_task` `push_send_log`；`message_template`；以及管理端审批/数据看板等全部管理表。App 不调用 `/api/shlx/**`。

### 4.3 TDD 95 表缺口（App 需要但无逻辑表，需主线补 DATA-001）

| 缺口候选 | App 对象/需求 | 现状与说明 | 建议 |
|---|---|---|---|
| APP-DATA-GAP-01 | 用户/话题/老师 **关注关系**（REQ-APP-025/050/054/082/059） | 95 表无 follow 表；仅有 `lead_follow`（线索跟进，不同语义） | 新增逻辑表（如 user_follow/topic_follow）并做 `slx_*` 映射；不要复用 lead_follow |
| APP-DATA-GAP-02 | **收藏（六类）**与用户级互动（点赞）（REQ-APP-061/052/021） | 无 favorite/user_reaction 表；内容表只有计数，无法判断本人是否已赞/已收藏 | 新增互动关系表或唯一键表 |
| APP-DATA-GAP-03 | **我的选校**（REQ-APP-062/015） | 无 user_school_list 表；tier（冲刺/核心/保底）、上限 20、对比 | 新增选校表（user_id+university_id 唯一，tier，时间） |
| APP-DATA-GAP-04 | **翻译历史**（REQ-APP-049） | 无 translation_record 表；PRD 定服务端保留 30 天、可单删/清空 | 新增翻译记录表（30 天清理作业） |
| APP-DATA-GAP-05 | **讲座播放进度**（REQ-APP-033） | 无 lecture_progress 表 | 新增（user_id+lecture_id 唯一，position、updated_at） |
| APP-DATA-GAP-06 | **签到/连续天数**（REQ-APP-060） | 无 checkin 表；`user_task_progress` 无连续签到语义 | 新增签到记录或补字段；不要硬塞 task |
| APP-DATA-GAP-07 | **设备推送 token**（REQ-APP-057） | 无 device/push token 表 | 新增 device 表；登出/注销解绑 |
| APP-DATA-GAP-08 | **同意记录**（REQ-APP-002/065） | `agreement` 仅协议版本，未含用户同意回执 | 新增 user_consent（user+version+time） |
| APP-DATA-GAP-09 | 搜索历史（REQ-APP-041/054） | PRD 未要求服务端；建议**仅本地** | 本地 Drift，按用户隔离，登出清 |
| APP-DATA-GAP-10 | 帖子草稿（REQ-APP-053） | PRD 未要求跨端；建议**仅本地**（不上传未审内容） | 本地 Drift；登录用户；登出提示 |
| APP-DATA-GAP-11 | 用户级内容点赞/关注状态、举报/申诉状态读取 | 无关系/状态表；报告返回仅靠消息 | 补关系表或返回字段；与 01/02 合并 |

> 这些缺口只是登记，**没有**在 DATA-001 中改表，也没有建任何物理表。主线需把它们写回 DATA-001/GAP 并评审。

## 5. 数据获取契约（App ↔ API-002）

1. **真源**：服务端为唯一真源；金额、积分、优惠、排名、录取率、收费、可购资格等全部服务端计算，客户端只展示。
2. **只读已发布**：列表/详情只返回已发布快照（`content_version` 解析后），不返回草稿；管理端下线后 App 下次拉取不可见（本地缓存过期/版本不匹配即清）。
3. **契约字段**：`GET /app/bootstrap` 返回 `serverTime`、`session`、`featureSwitches`、身份、协议版本、未读摘要；App 以它作为启动上下文。
4. **分页**：`{items, nextCursor, hasMore, total?}` 游标；`nextCursor` 不透明；`limit` 上限由服务端定。列表稳定排序，禁止客户端重排（服务端给 order）。
5. **`Money`**：`{amount: string, currency: 'USD'|'CNY', exchangeRateDate?: date, source?: string, sourceYear?: number}`；美元费用需标汇率日期（PRD §9.5），RMB 表示预算/交易。缺失金额为 `null`，不得 0 填充。
6. **`SourceMeta`**：`sourceName` / `sourceYear` / `updatedAt?`；排名/录取率/薪资/费用等外部数据必须带来源与年份。
7. **缺失值**：null/缺省 → UI 固定显示「—」；不得用占位排名/默认 0。
8. **时间**：ISO-8601 UTC；`serverTime` 校准；倒计时（订单 15 分钟、申诉 7 天、翻译 30 天）以服务端时间为准，不依赖本机时钟。
9. **版本 / 缓存**：列表/详情返回 `revision`（或 ETag）与 `updatedAt`；当 revision 变化使缓存失效；`app_config_version` 按 identity_scope 取。
10. **写操作**：写接口请求带 `Idempotency-Key`；服务端幂等窗口（建议 24h）。成功后返回最新状态/版本；失败语义见 API-002 `x-error-codes`。
11. **敏感**：服务端返回掩码（`phoneMasked` 等）；证件号/银行卡号/预留手机号不以明文出现在 App 列表与普通接口；需要查看明文时走对应单独授权（本 App 首期不提供查看明文）。
12. **文件**：`FILE-001` 取一次签名上传 URL（短时），上传后 `FILE-002` 确认；只把 fileId 传给业务接口；服务端校验文件类型/大小/归属/用途。
13. **不可变**：不要让客户端传 `price`、`discount`、`points`、`tier` 等由服务端计算的决策字段；客户端传选择与输入（如优惠券ID、数量）即可。
14. **错误**：统一的 ErrorEnvelope（见 API-002）；`40101` 需登录、`40102` 刷新、`40301` 无权限、`40401` 未找到/未发布（含未配置汇款）、`40901–40903` 状态/并发/重复、`422xx` 业务规则、`42901` 限流、`50201/50401` 第三方。客户端按 `code` 处理，不直接用后端 `msg`。

### 5.1 敏感字段与不返回项

- 不向客户端返回：密码哈希、支付密码哈希、证件 OCR 原文/原图 URL（仅 fileId 与短时签名 URL 用于上传/查看）、活体原结果、完整证件号/银行卡号/预留手机号、审核内部日志、`sensitive_word` 等。
- 例如实名认证：列表只给 `studentCertStatus`、`rejectReason`；详情只给 `nameMasked`、`idNoMasked`、`validUntil` 等。

## 6. 本地缓存与清理（建议）

### 6.1 本地存储分层

| 存储 | 内容 | 加密 | 清理 |
|---|---|---|---|
| flutter_secure_storage | accessToken、refreshToken、deviceId | Keychain/Keystore | 登出/注销/刷新失败 |
| Drift(SQLite) `cache_entries` | 公开内容/用户视图缓存：key、scope、payload(json)、etag/revision、fetched_at、expires_at、schema_version | 应用沙箱（敏感字段不得进入；不存 S3/S4 明文） | TTL/LRU/登出/清缓存 |
| Drift `search_history` | keyword、scope、time | 同用户沙箱 | 用户删除/清空/登出 |
| Drift `post_drafts` | 本地草稿（未上传） | 沙箱 | 用户删除/登出提示；注销清 |
| Drift `meta` | `app_db_schema_version`、last bootstrap revision | — | 升级迁移 |
| shared_preferences | 非敏感 UI 偏好（语言、显示设置） | 否 | 清缓存/卸载 |
| 图片缓存 | 图片（cached_network_image 默认目录） | 沙箱 | 7天后/LRU 200MB |
| 内存 | AI 会话/翻译当前结果等 | — | 退出页面/进程结束 |

### 6.2 缓存键与隔离

- 键：`<scope>|<entity>|<id>|<paramsHash>`；scope = `anon` 或 `u:<userId>:<identity>`。
- 切换身份：不删数据，但用新 scope，切换后旧身份专属视图不可见（满足 REQ-APP-005「学生专属数据在老师版不展示」）；不清理公开内容缓存。
- 登出：**清除当前用户全部 scope 缓存、搜索历史、草稿**（草稿清前提示）；公开内容缓存可保留（无用户信息）。
- 注销完成/账号停用：清所有本地数据与令牌，回登录页。

### 6.3 清理规则与容量

| 触发 | 动作 |
|---|---|
| TTL 到期 / revision 不匹配 | 删对应缓存；请求失败保留 stale 并标 `stale` |
| 手动「清缓存」 | 删 caches（含图片），保留登录态（如用户想保留）与草稿；界面给确认 |
| 缓存总容量 > 200MB | 按 fetched_at LRU 淘汰（图片优先） |
| `app_db_schema_version` 升级 | 运行迁移；失败则删缓存库重建，不删 user draft（先备份/提示） |
| 取数 401 且刷新失败 | 清会话相关缓存与令牌 |
| 拿到 403/409/422 | 不用旧缓存覆盖服务端最新状态；刷新相关数据 |
| 服务端数据被删除 | 以服务端 404 为准，删本地对应缓存 |
| 30 天翻译历史到期 | 服务端清；App 收到 404 后清本地 |

### 6.4 本地缓存 DD 草案（**非可执行 DDL**，仅字段意图，待 CLAR-007 映射）

```text
cache_entries(key TEXT PK, scope TEXT, entity TEXT, payload TEXT, revision TEXT,
              fetched_at TEXT, expires_at TEXT, schema_version INT)
search_history(id INTEGER PK, user_id TEXT, scope TEXT, keyword TEXT, created_at TEXT)
post_drafts(id INTEGER PK, user_id TEXT, local_uuid TEXT UNIQUE, payload TEXT, updated_at TEXT)
meta(key TEXT PK, value TEXT)
```

> 这些是 App **本地**缓存表（不属于后端 TDD 95 表），不上传服务端；草稿/历史按用户隔离。

## 7. PII、保留与删除

| 数据 | 级别 | App 是否缓存 | 保留（服务端） | 删除/清理 |
|---|---|---|---|---|
| 手机号（脱敏显示） | S2 | 否（仅内存/会话） | 按账号；修改手机号需验证 | 注销删/匿名化 |
| 昵称、头像、学校、年级、目标国家、预约表单 | S2 | 仅业务必要字段 | 约取决于业务；预约资料本人与目标老师可见 | 注销/删除请求；超过期限匿名化 |
| 身份证号、证件影像、学历证书、活体结果 | S3 | **不缓存** | 仅认证用途；期限待法务/PIA 确认（GAP-001-22） | 审核完/注销后删除；不得再用于其他目的 |
| 银行卡号、预留手机号（汇款指引） | S3 | 不缓存 | 仅用于汇款指引/审核 | 注销删；财务记录按法定留存 |
| 汇款金额、支付流水 | S4 | 仅订单/汇款本人的必要状态 | **≥5 年**（SDD-001 §5，财务记录） | 到期按法务归档；不随注销立刻删 |
| 订单、积分流水、优惠券、支付记录 | S4 | 缓存有 TTL | 财务 ≥5 年 | 注销后留存（匿名化展示） |
| 审计/审核日志 | 管理端 | 不返回 | ≥18 个月（SDD-001 §5） | 不删 |
| 翻译历史 | S2 | 可选缓存 24h | **30 天**（REQ-APP-049） | 到期清；支持单条删/清空 |
| AI 会话消息 | S2 | 内存 | 未定（待法务；用户可删） | 用户删除会话 → 服务端删/匿名；注销清 |
| 搜索历史 | S2 | 仅本地 | 本地保留至清空 / 登出 | 单条删/清空/登出 |
| 推送 token / device | S2 | 服务端 | 至注销或换 token | 注销清 |
| 埋点事件 | 去标识化 | 否 | 待业务口径（PRD §9.4 无时长） | 按留存策略；不得含 PII |
| 草稿 | S2 | 仅本地 | 直到用户删/登出 | 不上传 |

- **注销**：进入 7 天冷静期 → 到期按法规删除或匿名化个人信息与认证影像；订单/积分按财务要求留存（REQ-APP-067 / SDD-001）。删除动作须有审计。
- **未成年人**：高中生涉及未成年人，具体收集/展示/交易限制待产品法务策略（GAP-001-22）；App 只执行服务端 `minorPolicy`，不自行放宽。
- **PIA 未做**（GAP-001-22）：本表为建议，需法务/安全评审后才可作为合规依据。
- 不向外部模型/翻译供应商发送实名证件、银行卡、手机号等 S2–S4；发送前服务端做脱敏（SDD-002 §8.3）。

## 8. 未决与后续

- `schema_version 0.1.0` 仅候选；未落库、未 DDL。物理 `slx_*` 映射（CLAR-007/011）仍是 DATA-001 的阻断。
- §4.3 的 11 项缺口未写回 DATA-001；需主线补逻辑表并评审。
- 保留期限中标注「待法务/PIA」的项，不得声称已合规。
- 本地缓存 TTL/容量为建议值（非 PRD 硬约束），需评审。
- CLAR-001（App 技术栈）未关闭，故本地存储选型（Drift 等）也是建议。