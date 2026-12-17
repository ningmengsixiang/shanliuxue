---
project_id: shanliuxue
doc_id: SDD-002
doc_type: SDD
spec_version: 1.0.0
status: 已冻结
owner: 架构
updated_at: 2026-12-17
changelog:
  - 0.1.0 | 2026-12-17 | 初始 App 端 SDD 草稿：ADR-013「Flutter 单代码库」为建议假设；含架构、REQ 映射、状态/导航/缓存、认证隐私、内容安全、降级、测试构建环境
  - 1.0.0 | 2026-12-17 | 用户回复「继续」确认采纳假设；冻结 1.0.0 基线
---

# 系统设计 SDD-002（App 端）

> **草稿；未冻结；未实现、未测试、未验收。** 本文件不是功能实现或验收依据。
>
> **技术栈为建议假设**：App 端目前没有工程/技术栈（CLAR-001）。本文采用 **Flutter 单代码库（iOS/Android）+ Dart + Riverpod + go_router + Dio**，并配以 Drift / flutter_secure_storage 等候选依赖；该建议写入 **ADR-013**，状态为「建议假设（待用户确认）」。在用户确认且 PRD/BDD 冻结前不得开始实现（AGENTS.md §0）。
>
> **文件范围**：本轮只新建 `SDD-002-app.md`、`API-002-app.yaml`、`DATA-002-app.md`（及 `APP-TECH-README.md`）；未改 CLAR-REG-001 / IDREG-001 / README / MATRIX。CLAR-001 假设登记、ADR-013 索引与 MATRIX api_id 由主线回写。

## 1. 依据、边界与假设

### 1.1 输入（同名 spec_version 0.1.0，未冻结）

| 输入 | 用途 |
|---|---|
| `docs/01-requirements/PRD-001-app.md` §8–9 | 85 条 REQ-APP-001..085、NFR-APP-001..006 |
| `闪留学App产品需求文档PRD_V1.2.md` §3/§6/§7/§9 | 原文字段、权限、状态、非功能；Q1–Q30 已定 |
| `docs/03-quality/bdd-app/BDD-002-*.feature` | 85 个 SC（SC-090..174），验收真源 |
| `docs/03-quality/TC-003-app.md` / `TC-004-app-nfr.md` | TC-104..188、TC-189..194（未执行） |
| `docs/02-design/SDD-001.md`（含 ADR-001..012） | 管理端与共享领域基线；D-01–D-12 |
| `docs/02-design/UI-001.md` + `ShanliuxueDesignSystem/AI_SPEC/design-tokens.json` v2.0.0 + `AI_CODING_RULES.md` | Token/组件；CLAR-010 未裁 |
| `docs/02-design/DATA-001.md` / `API-001.yaml` | 95 张 TDD 逻辑表；管理端 API-001 契约（已有 282 ops；字段级 schema 待补） |
| `docs/00-governance/CLAR-REG-001.md` | CLAR-001/009/014/015/017 等未决项 |
| `闪留学 AI 开发测试验收整体规范.md` §3.2 | D-01–D-12 |

### 1.2 明确标注的假设（全部为「建议假设（待用户确认）」）

| 假设 | 内容 | 影响 |
|---|---|---|
| A-APP-01 | 采用 Flutter 单代码库，构建 iOS/Android 双端；Dart + Riverpod + go_router + Dio | 技术栈 / 构建 / 测试（CLAR-001） |
| A-APP-02 | 新建独立仓库 `shanliuxue-app/`（仓库名与包名未定）；不在本轮创建 | VCS / CI |
| A-APP-03 | App API 由现有 `ruoyi-admin` 单体提供，新增 App 适配层，路径前缀 `/api/app/...`；不新建独立 BFF/部署单元 | API-002 / 后端 |
| A-APP-04 | App 端使用消费端账号 `app_user` + Bearer access/refresh 会话；**不复用**管理端 `sys_user` / Sa-Token 会话 | 认证 |
| A-APP-05 | 响应信封暂按 CLAR-009 的 A 建议：`{code,msg,data}`、成功 `code=200`；App 列表用游标结构 `{items,nextCursor,hasMore,total}`（待确认） | API-002 |
| A-APP-06 | iOS 13+ / Android 8+、首屏 2s、审核 1 个工作日等仍是 PRD 【建议值】（CLAR-014），不作硬门槛 | NFR / 测试 |
| A-APP-07 | TDD 95 张逻辑表缺少若干 App 对象（关注、收藏、选校、翻译历史、播放进度、签到、设备、同意记录）；DATA-002 §6 列缺口，不臆造物理表 | DATA-002 / DATA-001 后续 |
| A-APP-08 | 上传走对象存储签名 URL；App 不持第三方密钥；AI/翻译/OCR 一律服务端代理 | 安全 |
| A-APP-09 | 首期仅 iOS/Android（PRD 范围）；设计系统的 HarmonyOS 实现不在本期 | 范围 |
| A-APP-10 | 不改变 PRD V1.2 Q1–Q30 的已定业务规则；本 SDD 只做技术落点，不新增业务规则 | 范围 |

### 1.3 未决与不得臆断的事项

- CLAR-001（App 技术栈/仓库）**未关闭**；本 SDD 的建议版不是裁决。
- CLAR-009（信封成功码/分页）、CLAR-014（NFR 阈值）、CLAR-015（验收环境/方式）、CLAR-017（权限码前缀）未决。
- 设计 Token 冲突 CLAR-010 未裁；实现前以裁决结果为准，不得抄文本冲突值。
- GAP-001-11（无 App 工程）、GAP-001-19（缺设计稿）、GAP-001-22（PIA/未成年人策略）仍开放。
- 遇到冲突：停 → 记 CLAR（由主线写回 CLAR-REG-001）→ 不自行改 BDD 或数据。

## 2. 技术栈与 ADR-013（建议假设，待用户确认）

### 2.1 选型表

| 层 | 建议选型（候选依赖，未获依赖批准） | 约束 / 说明 |
|---|---|---|
| 语言 / UI | Flutter 3.x stable、Dart 3.x；Material 3 基础 + 自建 SLX 组件 | 单代码库 iOS/Android；不混入设计系统原生 Swift/Kotlin 参考源码 |
| 状态管理 | flutter_riverpod（Notifier / AsyncNotifier；无代码生成的 family） | 见 §5；禁止把业务状态放全局可变单例 |
| 导航 | go_router + StatefulShellRoute.indexedStack | 见 §6；声明式路由、深链、守卫 |
| 网络 | Dio + Interceptor（鉴权、刷新单飞、`X-Request-Id`、幂等键、日志脱敏） | 只有 core/network 接触 Dio |
| 模型 | freezed + json_serializable（build_runner） | 只读 DTO 映射为领域实体；禁用 `dynamic` 透传 UI |
| 本地缓存 | Drift(SQLite) + flutter_secure_storage + shared_preferences | 缓存可丢；Token 仅安全存储；见 §7 / DATA-002 |
| 图片/媒体 | cached_network_image（或等效，需依赖评审）；第三方播放器薄封装 | 缓存上限/清理；播放器供应商待定（Q27 只定「复用第三方」） |
| 原生能力 | permission_handler、share_plus、url_launcher、image_picker 等候选 | 相机/相册/麦克风只在场景中申请；同意前不初始化第三方 SDK |
| 测试 | flutter_test、integration_test、golden、mocktail；可选 Patrol（系统权限弹窗） | 见 §11；测试 ID 回链 SC/TC |
| 质量 | flutter analyze、dart format、very_good_analysis（候选） | 0 error；lint 规则在工程建立时评审 |
| 观测 | 结构化日志 + 崩溃上报（Sentry 或等效，候选）+ 埋点通道 | 同意隐私政策后才初始化；字段白名单、去标识化 |
| 推送 | APNs / FCM，服务端出站；设备 token 登记（MSG-005/006） | 服务端每日推送上限 3 条（REQ-APP-057），客户端只展示 |
| 构建 | Flutter flavors：dev / staging / prod；`--dart-define-from-file` | 见 §12；签名/密钥不入库 |

> 以上包名只是建议候选，**未新增任何依赖**；实现前必须按 SDD-001 §7 / 依赖基线做依赖评审并锁定版本。不得仅凭此表声称可以自动开发。

### 2.2 ADR-013：App 端技术栈、工程边界与消费端会话（建议假设）

- **状态**：建议假设（待用户确认）——不是已定 ADR。对应 CLAR-001；日期 2026-12-17。
- **背景**：App PRD V1.2 要求 iOS/Android 双端；设计系统分别给 iOS/Android/HarmonyOS 的参考实现但没有 App 工程；CLAR-001 未决。需要先给出可评审的推荐，不自行冻结。
- **决策（建议）**：
  1. 采用 **Flutter 3.x 单代码库**产出 iOS/Android 两份发布包；Dart 3.x。
  2. 新建独立工程 **`shanliuxue-app/`**（名称待定），与 `shanliuxue-admin/` 平级；不复用管理端前端 monorepo。
  3. App API 统一前缀 **`/api/app/*`**，由现有 Spring Boot 单体提供 App 适配层；领域服务与发布快照与管理端共享，不复制业务数据（见 §3.2）。
  4. App 会话独立于管理端（`app_user` + Bearer access/refresh）；管理端 Sa-Token 不能访问 App 接口，App 令牌不能访问管理端。
  5. 采用 Riverpod + go_router + Dio；本地用 Drift 缓存、flutter_secure_storage 存令牌（候选）。
- **备选与放弃理由**：

| 备选 | 优点 | 缺点 | 结论 |
|---|---|---|---|
| 原生双端 Swift/Kotlin | 平台体验与原生 SDK 最顺；可直接复用设计系统参考代码 | 两套工程/两套测试，维护成本最高；当前无团队/工程基数 | 暂不选 |
| React Native | JS 生态大、可复用 Web 经验 | 原生桥接与构建链复杂度、类型/性能一致性需额外约束；设计系统需重写 | 暂不选 |
| Flutter（建议） | 一套代码双端、widget 自绘一致、类型安全、集成测试成熟；易复刻设计 token | 原生 SDK（活体、一键登录、支付、播放器）需 platform channel；包体积与性能需实测；Dart 学习成本 | **建议假设，待确认** |
| HarmonyOS 一起做 | 设计系统已有 ArkTS 参考 | PRD 范围只 iOS/Android；多端成本高 | 本期不做，另行评估 |

- **后果**：① 需要为活体、一键登录、支付、播放器、推送等原生 SDK 写薄插件壳并做边界测试；② 设计系统参考代码（Swift/Kotlin）不能直接复用，需要按 `design-tokens.json` 建 Flutter Token 层（CLAR-010 裁决前不得将冲突值写死）；③ Flutter/Dart 与插件版本必须锁定，依赖评审走 SDD-001 §7；④ 包体/启动性能须按 NFR-APP-001 的（未确认）阈值实测。
- **重新评估触发条件**：一键登录/活体/支付任一原生 SDK 在 Flutter 无法满足安全或合规要求；或用户选择其他方案。**确认前不实现。**

## 3. 架构

### 3.1 分层与依赖

```text
┌──────────────────── App（Flutter 单代码库）────────────────────┐
│ presentation  页面/壳层、SLX 组件、路由；无业务计算              │
│ application   Riverpod Notifier/AsyncNotifier、页面控制器        │
│ domain        实体、repository 接口、校验/展示策略（纯 Dart）    │
│ data          repository 实现、remote datasource、local DAO、映射 │
│ platform      安全存储、权限、深链、推送、分享、相机/文件          │
└───────────────────────────────────────────────────────────────┘
        │ Dio HTTPS  /api/app/*                  │ 签名 URL 直传
        ▼                                         ▼
  现有 ruoyi-admin 单体                        私有对象存储
  App 适配层（/api/app） → 共享领域服务 → 发布快照 / MySQL / Redis
```

- 依赖方向：`presentation → application → domain ← data → platform`。`data` 不得把 DTO 泄漏给 UI；UI 不 import Dio / 数据库。
- 每个功能一个 feature 目录：`features/<feature>/{data,domain,application,presentation}`；跨 feature 只能经 `core/contracts` 或路由，不互相 import presentation。
- 建议工程结构（未创建）：`lib/app/{bootstrap,router,theme,flavors}/`、`lib/core/{network,storage,error,analytics,flags}/`、`lib/design_system/{tokens,components}/`、`lib/features/...`、`test/`、`integration_test/`、`tool/`。
- DTO 由 API-002 生成（建议 openapi-generator 的 dart-dio，或手写严格类型）并在 CI 做契约 diff；API 变更必须先改契约。
- 设计 token 层只读 `design-tokens.json` v2.0.0 的候选值并转 Dart 常量；CLAR-010 裁决前不得引用规范文本冲突值（圆角 sm、spacing md、阴影）。

### 3.2 后端边界与共享领域服务（与 API-001 的关系）

- **共享**：内容发布快照（`content_version`）、配置快照（`app_config_version`，按 config_type/identity_scope）、审核（学生/教师认证、帖子、offer 墙）、预约、录取率规则与记录、订单/支付/积分/优惠券、消息、文件（签名 URL）都由现有领域服务负责；App 只经适配层读写。
- **App 适配层（建议）**：在 `ruoyi-admin` 现有单体新增 App controller 包，路径 `/api/app/**`；复用领域 service，不直接 SQL 其他模块，不复制事实表。是否新建 `ruoyi-shlx-app` 模块待架构评审（**未定**）。
- **只读**：App 只能看到已发布/有效的快照，已下线不可见；草稿、审核中未发布内容不能返回。App 不能调用 `/api/shlx/**` 管理端接口。
- **差异**：API-001 是管理端契约（282 ops / 282 x-api-id），使用 `/api/shlx/<域>/<实体>` + admin RBAC；API-002 是消费端契约（`/api/app/*` + `x-access` + bearer）。两者响应都待 CLAR-009；App 列表为游标（待确认）。
- **一致性**：管理端发布 → 快照 → App 读；管理端审核回写 → App 状态/消息；配置发布后 1 分钟内 App 生效（SDD-001 §4，实现方式：bootstrap 缓存 TTL ≤60s + 前台刷新）。
- **不共享**：管理端会话、RBAC 权限码、管理端导出/审批表；App 不建一套新的领域数据。

### 3.3 冷启动 / 关键数据流

1. 启动 → 读安全存储的 refresh/access token → 并发 `CONFIG-001` bootstrap（超时短、可失败）→ 登录态/身份/开关/协议版本/未读数确定 → 路由到登录、身份选择或对应端壳层。
2. 阅读类：provider → repository → 先查本地缓存（若新鲜）→ 否则调用 API → 写缓存 → 更新 UI；离线用 stale + 「上次更新」提示。
3. 写入类：表单本地校验 → 提交（幂等键）→ 服务端权威响应 → invalidate 相关 provider → 显示结果；失败保留输入，不伪成功。
4. 内容/配置发布：管理端发布快照 → App 下次 bootstrap/列表拉取得到新版本（不实时推内容）。
5. 认证/审核：提交 → 状态 PENDING；审核结果由服务端回写 + 消息；App 收到消息或进入页面时刷新状态。

## 4. 模块 → REQ 映射（21 模块 / 85 REQ / 85 SC）

> 逐 REQ 的 `x-api-id` 回链见 `API-002-app.yaml` 顶层 `x-requirement-coverage`；本表为模块级概览。SC 编号来自 BDD-002（SC-090..174）。NFR-APP-001..006 见 §10–§12 及 TC-004（TC-189..194）。

| 模块（PRD §） | REQ-APP | SC | 主要 API 组（API-002） | 主要 DATA 对象 |
|---|---|---|---|---|
| 启动与账号（§4.1） | 001–005 | 090–094 | AUTH-001..008, CONFIG-001, LEGAL-001..003, ME-003 | AuthSession, UserProfile, AgreementVersion |
| 首页（§4.2） | 006–008 | 095–097 | HOME-001, CONFIG-001, MSG-002 | HomeSnapshot, HomeBlock, UnreadSummary |
| 院校库（§4.3） | 009–015 | 098–104 | UNIV-001..008, SCHOOL-001..005, ME-007..009, TEACHER-001, RATE-001 | University, RankingSource, Faculty, UniversityMedia, SchoolListItem |
| 排名大全（§4.4） | 016–017 | 105–106 | RANK-001..002 | RankingBoard, RankingBoardItem |
| 专业库（§4.5） | 018–019 | 107–108 | MAJOR-001..002 | Major, MajorCareer |
| 全球案例（§4.6） | 020–021 | 109–110 | CASE-001..003, TEACHER-003 | GlobalCase |
| 招生项目（§4.7） | 022–023 | 111–112 | PROGRAM-001..003 | EnrollmentProject, Institution, ServiceQr |
| 名师预约（§4.8） | 024–028 | 113–117 | TEACHER-001..003, APPT-001..005, CERT-001..002 | TeacherProfile, Appointment, StudentCertification |
| 学分转化（§4.9） | 029–030 | 118–119 | CT-001..002, LEAD-001, PROGRAM-003 | CreditProject, Lead |
| 服务方案（§4.10） | 031 | 120 | PLAN-001..002, LEAD-001 | ServicePlan |
| 科研讲座（§4.11） | 032–033 | 121–122 | LECTURE-001..003 | Lecture, LectureProgress |
| 录取率测试（§4.12） | 034–038 | 123–127 | RATE-001..005 | RateFormConfig, RateTestRecord, RateRuleVersion |
| 其他测试（§4.13） | 039–040 | 128–129 | OTHER-001..004 | OtherTest, OtherTestQuestion, OtherTestRecord |
| 综合搜索（§4.14） | 041–042 | 130–131 | SEARCH-001..002 | HotSearch, local SearchHistory |
| AI小闪（§4.15） | 043–046 | 132–135 | AI-001..006, CONFIG-001 | AiSession, AiMessage, AiUsage |
| 翻译（§4.16） | 047–049 | 136–138 | TRANS-001..006 | TranslationRecord（TDD 缺表，§6） |
| 圈子（§4.17） | 050–055 | 139–144 | COMM-001..013, UNIV-007, SEARCH-001 | Post, Comment, Topic, Report, Appeal |
| 消息（§4.18） | 056–057 | 145–146 | MSG-001..006 | MessageRecord, UnreadSummary, Device |
| 我的（§4.19） | 058–070 | 147–159 | ME-001..014, SCHOOL-001..005, POINTS-001..004, CERT-001..003, REMIT-001..004, INVITE-001, ABOUT-001 | UserProfile, Collection, SchoolListItem, PointsLedger, StudentCertification, RemittanceRecord |
| 商城（§4.20） | 071–078 | 160–167 | MALL-001..003, CART-001..004, ORDER-001..008, COUPON-001..002, MSG-001, SEARCH-001 | Goods, Cart, Order, Coupon, PointsLedger, Footprint |
| 老师端（§4.21） | 079–085 | 168–174 | TCH-001..015, TEACHER-002..003, COMM-003 | TeacherProfile, TeacherCertification, OfferWallItem, Appointment |

### 4.1 关键流程串（用于实现切片）

| 流程 | 路径（REQ/SC 见上表） |
|---|---|
| 登录 → 身份路由 | AUTH-004/002/003 → CONFIG-001 → (新用户) ME-003 → 学生壳 5 Tab / 老师壳 4 Tab |
| 录取率测试 → 预约 | RATE-001 → RATE-002 → RATE-003 → RATE-004 → TEACHER-002 → APPT-001 → APPT-002 → APPT-003 |
| 院校决策 → 咨询 | SEARCH-001 → UNIV-002 → SCHOOL-002 → SCHOOL-005 → TEACHER-001 → APPT-002 |
| 老师入驻 | ME-003 → TCH-001 → TCH-002/003/004 → TCH-006/007 → 管理端审核 → TCH-001 状态刷新 |
| UGC | COMM-003 → COMM-002（审核中）→ COMM-004/007 → COMM-012/013（举报/申诉） |
| 商城 | MALL-001 → MALL-002 → ORDER-001 → ORDER-002 → ORDER-003 → ORDER-004/005 → ORDER-006/007/008 |
| 汇款凭证 | REMIT-001 → REMIT-002 → REMIT-003 → 管理端审核 → 回写/消息 |
| 译文历史 | TRANS-001 → TRANS-002/003 → TRANS-004 → TRANS-005/006 |

## 5. 状态管理（Riverpod）

- 根容器 `ProviderScope`；全局只保留少量长生命周期 provider：`sessionController`（AsyncNotifier）、`bootstrap`、`featureFlags`、`unreadSummary`、`connectivity`。
- 页面数据用 `AsyncNotifierProvider.autoDispose.family`（列表/详情），以「实体 + 参数」为 key；页面离开自动释放，缓存由 repository 负责而不是 provider 全局持有。
- 状态类型用 freezed 的 sealed/union：`SessionState = Guest | Authenticating | IdentityRequired | LoggedIn(user) | Suspended`。UI 必须穷举处理，不得用 if 隐式分支。
- **身份上下文**来自服务端当前身份（`ME-003` 成功后从 bootstrap 重新取）。切换身份：先确认 → 调接口 → 成功后重建路由壳层（§6）→ 让 per-identity provider 失效；**不清空账号数据**（学生专属数据在老师版不显示，反之亦然）。scope 见 §7。
- **变更后刷新**：写操作成功后 `ref.invalidate` 相关 family；跨页需一致的对象（未读数、积分、预约状态）用共享 provider 或回到前台时重取。
- **乐观更新**只允许：点赞、关注、收藏、加入选校等可回滚动作；失败回滚到旧值 + 提示。**禁止**对订单/支付/积分/优惠券/预约状态做乐观推进（以服务端为准）。
- **并发与防抖**：搜索防抖 300ms（REQ-APP-042），并丢弃过期响应（请求序号/取消令牌）；提交按钮进入 submitting 后禁用，带 `Idempotency-Key`。列表分页按 cursor 串行加载。
- **错误建模**：`AppError { kind: network|timeout|auth|forbidden|notFound|conflict|validation|rateLimit|featureDisabled|thirdParty|server|unknown, code?, message, fieldErrors? }`；UI 文案来自错误码映射而不是直接展示后端 msg。
- **本地持久化**仅保存序列化 DTO 缓存 + 必要的本地草稿；不把 provider 对象持久化；敏感令牌只在 `flutter_secure_storage`。

| 状态域 | 承载 | 来源 | 失效/刷新 |
|---|---|---|---|
| 会话 | `sessionController`（AsyncNotifier） | AUTH-*、CONFIG-001 | 登录/登出/401 刷新失败/切换身份 |
| 开关/协议版本 | `bootstrap` | CONFIG-001、LEGAL-001 | 前台恢复 + ≤60s TTL |
| 未读 | `unreadSummary` | MSG-002 | 读操作后刷新/收到消息 |
| 列表/详情 | autoDispose family | 各域 API | 参数变化、写后 invalidate |
| 表单 | 页面内 `FormController` | 本页 | 提交/离开（草稿另存） |
| 搜索 | 页面内（debounce） | SEARCH-001 | 300ms；不跨页保留除本地历史 |
| 额度 | `aiQuota` | AI-001/AI-005 | 发送后/进入首页 |

## 6. 导航（go_router）

- **路由树（建议）**：`/splash`；`/auth/login`、`/auth/sms`、`/auth/password`、`/auth/reset`；`/onboarding/identity`；学生壳 `/student/{home,ai,community,translate,me}`（5 Tab）；老师壳 `/teacher/{community,ai,students,me}`（4 Tab）；共享详情 `.../university/:id`、`.../teacher/:id`、`.../case/:id`、`.../major/:id`、`.../program/:id`、`.../post/:id`、`.../topic/:id`、`.../lecture/:id`、`.../rate-test/...` 等。
- 壳层用 `StatefulShellRoute.indexedStack` 保留 5/4 个 Tab 的各自导航栈；从详情返回恢复对应 Tab。
- **守卫顺序**（只做 UX 提示，服务端必须再次校验）：
  1. `not authenticated`：浏览公开内容允许（游客）；进受保护路由 → `/auth/login?redirect=...`。
  2. `needsIdentity`（首次登录）：→ `/onboarding/identity`；未选时按钮置灰（REQ-APP-004）。
  3. 角色不匹配（学生访问老师专属、老师访问学生专属）→ 回本端首页/无权限页，不显示内容。
  4. 需实名（预约提交、汇款提交、查询敏感信息）→ 引导实名认证（REQ-APP-028、069）。
  5. 老师未认证 → 认证引导页；审核中可进首页但功能受限（REQ-APP-079）。
  6. 功能开关关闭（AI/翻译/商城/服务方案/邀请等）→ 入口隐藏；深链进入显示“功能未开放”或 404，不展示空白页。
  7. 已下架/不存在的内容 → 统一 notFound 页（说明已下线/未发布），不伪造内容。
- **切换身份**：确认后刷新 session → 替换 route 到新壳层根，清空旧栈（避免跨端保留页面）；数据不删，scope 重新挂载。
- **深链**：仅白名单 scheme/host；参数只传 ID，不传手机号/证件号/金额；无效链接落地 notFound；需要登录的链接带 `redirect` 原样返回（仅站内路径）。
- **返回**：登录成功后按 `redirect` 回原页面；没有 redirect 则按身份进入壳层；不重复 push 相同详情。

## 7. 数据、缓存与离线

### 7.1 数据源与接口契约

- 唯一真源是服务端（复用共享领域服务/发布快照）；客户端**不得**自行计算金额、积分、优惠、排名、录取率或申请资格。
- 拉取契约见 `API-002-app.yaml` 的 `x-conventions` / `x-data-contract`：ID 字符串、时间 ISO-8601 UTC、`Money` 为十进制字符串 + 币种；缺失为 null，UI 显示「—」（NFR-APP-006）；分页游标 `{items,nextCursor,hasMore,total}`；`serverTime` 用于倒计时。
- 仅已发布内容/有效配置可读；管理端草稿不得下发。列表顺序、推荐、搜索仅服务端计算；客户端不重排业务结果（只允许本地展示过滤）。
- 未知字段忽略、未知枚举降级为「其他」并上报，不能崩溃；接口破坏性变更须升版本/契约评审。
- 每次响应带 `requestId`；写操作带 `Idempotency-Key`，服务端幂等窗口 24h（建议）或按业务定义。

### 7.2 缓存策略（建议值，需评审）

| 数据 | 存储 | TTL/失效 | 离线 |
|---|---|---|---|
| bootstrap/开关/协议版本 | 内存 + 轻量 key-value | ≤60s；前台恢复/发布后刷新 | 用上次快照，提示非最新 |
| 首页/列表/详情（公开内容） | Drift | 首页 5min、列表 15min、详情 60min；`revision` 变即失效 | 只读可看 stale |
| 热门搜索/热点 | Drift | 10min | 只读 |
| 用户专属（我的摘要、积分、预约、订单、消息） | Drift（按 user+identity scope） | 30s–2min；写后 invalidate | 显示上次值 + 时间，禁写 |
| AI 会话/消息 | 内存 | 不落盘 | 不缓存 |
| 翻译历史 | 内存（可选 Drift 24h） | 5min；服务端保留 30 天 | 不保证 |
| 实名/汇款凭证等敏感 | 不缓存（`no-store`） | 页面退出即清 | 不缓存 |
| 搜索历史 | 本地 Drift（按用户） | 用户清空/登出清 | 可读 |
| 帖子草稿 | 本地 Drift（按用户） | 用户删除/登出清 | 可读；不上传 |
| 图片 | 图片缓存库 | 7 天、总容量上限 200MB、LRU | 可看已缓存 |

- 缓存键：`scope|entity|id|paramsHash`；`scope = anon` 或 `u:<userId>:<identity>`。切换身份不清共享公开缓存，但把上一身份的用户专属数据隐藏（按 scope 隔离）；登出时清除全部用户 scope 数据、搜索历史、草稿（隐私优先），清前提示未发布草稿会丢失。
- 失效：登出/注销完成/401 失败/账号被停用/`app_db_schema` 升级/用户点清理缓存/缓存过期/LRU。
- 本地数据库 `app_db_schema_version: 1`（候选）；升级先备份/迁移，失败则丢弃缓存表（不丢草稿除非无法读）。缓存不可被当作权威数据提交给服务端。
- 不设「离线写入队列」：离线时不允许提交订单/支付/预约/发帖；草稿只本地保存。恢复网络后用户手动重试。

### 7.3 离线 / 失败 / 降级

| 情况 | 客户端行为 | 备注 |
|---|---|---|
| 无网络/超时 | 有缓存 → 只读 + 「上次更新」；无缓存 → 整页异常 + 刷新（REQ-APP-008） | 不显示假数据 |
| 首屏加载失败 | 整页异常态 + 重新加载；重试重新请求 | REQ-APP-008 |
| 局部区块失败 | 保留已成功内容，区块内重试 | 不整页清空 |
| GET 超时/5xx | 最多 2 次指数退避 + jitter（仅幂等 GET） | 写请求不自动重放，除非带幂等键且受控 |
| 401/40102 | 单飞刷新一次；失败登出并回登录页 | 不无限重试 |
| 403/40301 | 显示无权限/身份不符，返回可访问页 | 不登出 |
| 40302（功能未开放） | 隐藏入口；深链显示未开放 | 候选错误码 |
| 40401 | 内容已下线/不存在（含未配置汇款入口） | 不展示空白页 |
| 40901/40902/40903 | 刷新状态 + 提示重试；重复提交被幂等拒绝 | 见错误码表 |
| 42201/422xx | 字段/业务错误就地提示 | 不丢弃已填内容 |
| 42901 | 退避冷却并提示 | 禁止连点 |
| 50201/50401 | 第三方失败/超时提示 + 重试；AI 失败不扣额度 | 不编造结果 |
| 开关关闭 | 入口隐藏；接口拒绝（40302） | 老师端 AI 同口径 |
| 图片失败 | 占位图 + 点击重试 | |
| 推送失败 | 站内消息兜底 | 服务端每日 ≤3 条 |
| 弱网 | 降级图片尺寸、分页大小变小；仍可读 | NFR-APP-001 建议值待确认 |

## 8. 认证、权限与隐私

### 8.1 认证流程

1. 登录入口：一键登录（运营商）/ 手机号验证码 / 账号密码。验证码重发 60s、5 分钟有效为【建议值】，以后端为准；一键登录失败或不支持 → 引导手机号登录（REQ-001）。
2. **协议**：用户协议/隐私政策默认不勾选；未勾选点登录**不发请求**，提示「请先阅读并同意用户协议与隐私政策」并滚动高亮协议区（REQ-002）。同意文本版本来自 `LEGAL-001/002`，登录请求带 `agreementVersionIds`，服务端记同意（`LEGAL-003` 或登录内）。
3. 验证码登录未注册手机号 → 自动创建账号（服务端）；返回 `isNewUser=true` → `/onboarding/identity` 六选一；确认调 `ME-003`。
4. 找回密码：注册手机号+验证码 → 新密码 6–16 位（支持数字与符号）→ 确认一致 → 直接登录（AUTH-005）。
5. 会话：短时 access token + 可轮换 refresh token，Bearer 传输；只存 `flutter_secure_storage`（iOS Keychain / Android Keystore）；内存中不打印。access 过期走单飞刷新（AUTH-006）；refresh 失效/被吊销 → 清会话回登录。登出（AUTH-007）吊销服务端会话并清本地用户缓存。
6. 注销：二次确认 → `ME-006` 进入 7 天冷静期；冷静期内再次登录自动撤销注销（服务端）；到期删除或匿名化个人信息与认证影像；订单/积分按财务要求留存。App 在冷静期登录时显示取消提示。

### 8.2 权限边界（PRD §3.5 落地）

| 能力 | 游客 | 学生（未实名） | 学生（已实名） | 老师（未认证） | 老师（已认证） |
|---|---|---|---|---|---|
| 浏览院校/专业/案例/讲座/圈子 | 允许 | 允许 | 允许 | 允许 | 允许 |
| 录取率测试、其他测试 | 禁止 | 允许 | 允许 | 禁止 | 允许 |
| 发布动态/评论/点赞/收藏 | 禁止 | 允许 | 允许 | 允许 | 允许 |
| 预约名师咨询 | 禁止 | 需先实名 | 允许 | 不适用 | 不适用 |
| 商城下单/积分兑换 | 禁止 | 允许 | 允许 | 禁止 | 允许 |
| 提交汇款凭证 | 禁止 | 需先实名 | 允许 | 不适用 | 不适用 |
| 查看教师专属内容、我的学生 | 不适用 | 不适用 | 不适用 | 禁止（引导认证） | 允许 |

- 客户端守卫仅 UX；**服务端每个接口按 `x-access` 再校验**（API-002）。无权限返回 40301；功能关闭用 40302；未实名用 42211（候选）等。
- 权限是「身份+认证状态+归属」的组合：`appointment` 仅学生本人与其目标老师可见；订单/汇款仅本人；帖子作者可申诉；不可靠改 URL 参数越权。

### 8.3 隐私与敏感数据（S1–S4）

- 敏感字段分级沿用管理端 PRD §3.2：S2 手机号/学校/年级/预约资料、S3 证件号/证件影像/学历证书/活体结果/定位、S4 汇款金额/支付流水。**S2–S4 默认脱敏**；日志、异常栈、URL、埋点、本地缓存不得出现明文。
- 身份证影像、证书、汇款凭证只走签名 URL，短时有效；App 不长期缓存、不进相册（只从相册选取需授权）、不写日志。上传用 `purpose` 受限文件，完成即用；仅认证用途。
- 需求类防窥：实名/汇款/支付页尝试启用系统防截屏（Android FLAG_SECURE；iOS detect + 遮罩，尽力而为）；不以此宣称绝对安全。
- 权限按场景申请（相机/相册/麦克风/通知）；拒绝后给出设置引导，不阻断公开浏览。
- **同意前**不初始化第三方 SDK/不采集设备标识/不做个性化推荐。`ME-005` 个性化推荐开关关闭后不得使用偏好特征；埋点去标识化（pseudonymous user key）。
- **未成年人**：高中生身份按「未成年人保护策略」处理（PRD 未定细则，待法务/产品；GAP-001-22）；客户端只执行服务端下发的 `minorPolicy`，不能自定宽松策略；默认保守、不展示交易/营销入口，见 §13。
- **账号注销**：7 天冷静期 + 删除/匿名化（按 PRD）；保留的订单/积分/审计按财务与法规。注销完成后清本地缓存、Token、搜索历史和草稿。
- 不对外部模型发送实名证件、银行卡、手机号等 S2–S4 字段；AI/翻译请求前服务端做脱敏。
- 本地日志/崩溃上报：只含 requestId/错误码/匿名设备信息；上架前扫描硬编码密钥。

## 9. AI / 翻译 / 内容安全

### 9.1 AI 小闪

- App 不直连模型供应商；只调 `AI-001..006`，密钥、prompt、模型选型在服务端。初始额度 8000 字符、与身份无关（REQ-044）；按输入+输出字符合计，**回答完成后一次性扣减**（以服务端 `quotaAfter` 为准，客户端不预扣）。
- 额度耗尽：停止回答，引导完成积分任务或兑换额度（不做付费购买）；错误候选 42210；服务端并发请求需原子校验/扣减，防超用。
- **流式**：若启用 SSE/stream，最终事件必须带 `messageId`、`usage`、`quotaAfter`；断线后以 `AI-004` 重取消息，不重复扣费。未实现前按完整响应。
- 内容安全：输入与输出均过敏感词/违规过滤（不得承诺录取、保证成功率）；输出带免责声明（不构成录取承诺与专业建议），元数据返回 `disclaimer`，UI 不隐藏。未成年人策略生效（§8.3）。
- 用户可删除会话（AI-006）：先本地移除，再服务端删除；失败回滚/提示。老师/学生功能同口径；总开关关闭 → 隐藏入口 + 接口 40302（REQ-046）。
- 失败：第三方 50201/50401 → 显示重试，不损耗额度（服务端判定）；生成中可中断（若支持）；不编造输出。

### 9.2 翻译

- `TRANS-001` 取语言/场景配置；首期中英互译（可交换），语种以供应商支持为准；`TRANS-002` 文本、`TRANS-003` 图片 OCR；图片先 `FILE-001` 上传取 fileId。
- 结果显示原文/译文，复制、朗读、输入翻译；语音识别/播报由客户端原生能力或供应商 SDK（须依赖评审），按场景申请麦克风权限。
- 历史服务端保存 30 天（REQ-049）；`TRANS-004` 列表/时间筛选，`TRANS-005` 单条删、`TRANS-006` 清空；删除后客户端缓存也要清。
- 第三方失败/超时：明确失败，不显示假译文；对超长文本由服务端限流（42901）。

### 9.3 UGC 内容安全

- 状态（建议映射）：`PUBLISHED`（已发布，先发后审）、`UNDER_REVIEW`（审核中，可显示「审核中」）、`REMOVED`（已下架）、`APPEAL_PENDING`、`RESTORED`；草稿仅本地（不上传）。
- 发布成功后立即进入可见流（先发后审），作者在帖子/评论上看到审核中状态；违规自动下架 → 消息通知作者 → 7 天内可申诉（`COMM-013`），人工复核。
- 举报：他人主页分享面板 + 帖子详情；理由枚举：垃圾广告/虚假信息/侵权/骚扰/其他（`COMM-012`），后台受理 → 结果消息。
- 举报/申诉对象与权限：仅相关作者可申诉；处理状态以服务端为准。审核状态与内容文案不自行推断（例如 removed 只显示原因）。
- 所有 UGC 写接口服务端都要再审核/敏感词校验；不同端（学生/老师）同一规则。

## 10. 非功能策略（NFR-APP-001..006）

| NFR | 设计策略 | 验证/说明 |
|---|---|---|
| 001 兼容与性能 | 列表分页/图片懒加载/长图分块或压缩；首屏骨架；热点 TTL；不阻塞启动的 bootstrap 用短超时 + 缓存 | iOS 13+/Android 8+、2s 均为建议值（CLAR-014），不得当硬门槛；真机测 |
| 002 安全 | TLS、token 安全存储、敏感字段不入日志、签名 URL、S3/S4 脱敏、访问留痕 | TC-190；服务端负责加密与审计 |
| 003 隐私 | 协议入口、个性化开关、未成年人策略、注销入口与删除规则 | TC-191；PIA 未做（GAP-001-22） |
| 004 内容安全 | AI 输入/输出过滤、免责声明、审核/举报/申诉 | TC-192 |
| 005 埋点 | 至少 8 类事件：首页曝光/点击、搜索、详情浏览、录取率、预约提交、圈子、商城、积分；参数口径待业务确认 | TC-193；同意前不采集、去标识化 |
| 006 币种/来源 | 院校/项目费用 USD、预算/交易 RMB、标注币种与汇率日期；排名/录取率/费用/薪资标来源与年份；缺失「—」 | TC-194；数值由服务端给，客户端不重算 |

## 11. 测试与验收策略

- **分层（对齐 TDD-001）**：L0 静态（`dart format --set-exit-if-changed`、`flutter analyze`）→ L1 单元（校验器、金额/积分展示、状态机、provider 逻辑）→ L2 契约（API-002 校验、生成客户端、权限/错误码负向）→ L3 BDD（SC-090..174）→ L4 E2E 真机/模拟器 → L5 专项（NFR、无障碍、性能、安全）→ L6 验收。
- **BDD 映射**：每条 SC 对应 1 条 TC（TC-104..188）；测试名/标签带 `SC-###`；不得改 BDD 的 Given/When/Then 语义。NFR 由 TC-189..194 验证。
- 先用本地 fake repository 做 widget 测试；集成测试走真实测试后端（隔离库），外部服务用 sandbox/mock（SMS、AI、OCR、支付、一键登录）。不得使用真实个人信息。
- **覆盖目标（沿用 TDD-001 草稿，未确认）**：领域逻辑行覆盖 ≥80%、整体 ≥70%；P0 场景 100% 通过、核心场景全绿才可验收；每条结果入 MATRIX 并带 EVD。**当前无任何执行结果。**
- **性能测量**：冷启动到首屏可交互（耗时定义待评审）在代表机型测；不得以「2s」为已确认门槛。记录设备、OS、构建/ commit。
- **测试数据**：隔离测试账号（学生未实名/已实名、老师未认证/已认证）、隔离内容；幂等种子；时间用注入时钟（24h 响应、7 天申诉、30 天翻译、15 分钟支付倒计时）。
- **证据**：EVD 需 commit、环境、时间、执行人、步骤/命令、预期/实际、截图或日志；失败证据保留；不得写「应该通过」。
- **完成定义（DoD，草案）**：REQ/SC 对应；契约同步；无硬编码 token/密钥；权限与错误有正负用例；DOC/变更记录；测试通过证据；未引入未批准依赖。

## 12. 环境、构建与 CI（建议）

| 环境 | 用途 | 数据 | API base | 备注 |
|---|---|---|---|---|
| dev | 本地开发/单测/集成 | 隔离测试数据 | `--dart-define API_BASE_URL`（如 `http://localhost:8085/api` 占位） | 仅 debug 可 cleartext；不得连生产数据 |
| staging | 联调/验收预演 | 隔离库、sandbox 第三方 | 由环境配置注入 | 不发生产推送/SMS |
| prod | 发布 | 生产 | 由签名配置注入 | 不得把密钥写入仓库/app 包 |

- 建议目录：`lib/app/flavors/` 按 `dev/staging/prod` 入口；配置由 `--dart-define-from-file=env/<env>.json` 注入（file 不含签名密钥；密钥走 CI secret）。
- 建议 CI 步骤（未建）：`flutter pub get` → `dart run build_runner build --delete-conflicting-outputs` → `dart format --set-exit-if-changed .` → `flutter analyze` → `flutter test --coverage` → 契约校验 → `flutter build apk --flavor prod` / `flutter build ipa --flavor prod` → 签名上传测试渠道。
- 发布版本：`pubspec.yaml` 的 version + build number；发布前确认 `minSupportedVersion`（服务端下发）与强制更新策略。
- **环境/工程事实**：当前没有 App 仓库、没有 CI、没有签名证书、没有测试环境；这些均为待办，不是已实现。CLAR-015 仍未决。
- **回滚**：开关中心关闭入口最快；服务端兼容旧版 API（只增不破）；短时间不可强制升级；回滚计划按 REL-001（未建）。

## 13. 未决与下一步（需主线写回，不在本文件改 CLAR-REG）

| 事项 | 说明 | 建议动作 |
|---|---|---|
| CLAR-001 | App 技术栈/仓库：本文按 Flutter 单代码库建议假设 | 用户确认后写回 CLAR-REG；ADR-013 升为已定 |
| CLAR-009 | 成功码 200 vs 0、分页结构未定 | 统一裁决后批量替换 API-002 信封/页结构 |
| CLAR-014 | 平台版本/首屏 2s/审核 1 个工作日等建议值 | 确认阈值后才作 Pass 判据 |
| CLAR-015 | 验收方式/账号/环境 | 建 App 工程后补 |
| API 前缀与分页 | `/api/app/*` 为新增建议（D-08 未写）；App 游标分页 vs TableDataInfo | 架构/后端评审；在 API-002 `x-gaps` 已记 |
| TDD 95 表缺表 | 关注、收藏、选校、翻译历史、播放进度、签到、设备、同意记录等无逻辑表 | 主线补 DATA-001/新逻辑表并映射 `slx_*`（勿直接建表） |
| GAP-001-19 | 设计稿缺页（我的学生、服务方案等） | 按 PRD Q18 等补稿；未补不宣称通过 |
| GAP-001-22 | PIA/未成年人具体策略未定 | 法务+产品补，客户端按服务端策略 |
| GAP-001-11 | 无 App 工程/最小冒烟 | 先确认 ADR-013，再建工程 |
| HarmonyOS | 设计系统有参考实现但 PRD 未含 | 另期评审，不纳入本期 |

## 14. ADR 记录

| ADR | 状态 | 决策 |
|---|---|---|
| ADR-001..012 | 已定（见 SDD-001 §10） | 管理端/共享基线，D-01–D-12，不改 |
| **ADR-013** | **建议假设（待用户确认）** | App 以 Flutter 单代码库 iOS/Android 为建议技术栈；新建 `shanliuxue-app/`；`/api/app/*` 适配层；消费端独立 Bearer 会话（见 §2.2） |

> 确认 ADR-013 之前，任何 App 代码实现、依赖安装或自动验收均不应开始。