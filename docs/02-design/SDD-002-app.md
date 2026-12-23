---
project_id: shanliuxue
doc_id: SDD-002
doc_type: SDD
spec_version: 2.0.0
status: 已冻结
owner: 架构
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-17 | 初始 App 端 SDD 草稿：ADR-013「Flutter 单代码库」为建议假设；含架构、REQ 映射、状态/导航/缓存、认证隐私、内容安全、降级、测试构建环境
  - 1.0.0 | 2026-12-17 | 用户回复「继续」确认采纳假设；冻结 1.0.0 基线
  - 2.0.0 | 2026-12-23 | 用户新决策（CLAR-001 修订 / ADR-013 v2）：撤销 Flutter 单代码库假设，改为三端原生——iOS Swift+UIKit、Android Kotlin+Jetpack Compose（本版拍板 UI 体系）、HarmonyOS ArkTS+ArkUI Stage 模型；新增三端分层与工程结构、网络/安全存储/推送/埋点/缓存、第三方适配器+Mock/沙箱矩阵（B7）、依赖候选与版本策略（B6）、三端构建发布 CI；同步 B4（9 个 P0 缺页/缺态组件级低保真+直接实现）、B5（售后走客服；学生实名 OCR+人工、老师保留活体）、C2（年龄门禁）、C3（敏感字段掩码+X-Sensitive-Token+留痕/导出水印）。CR 登记由主控在 CR-REG-001 办理。
---

# 系统设计 SDD-002（App 端 · 三端原生）

> **版本说明**：2.0.0 依据用户 2026-12-23 新决策整体修订。1.0.0 中「Flutter 单代码库（Dart/Riverpod/go_router/Dio/Drift）」的技术选型**已撤销**；业务模块、REQ/SC 映射、接口契约与数据规则（§4、§7.1、§8–§10）继续有效，技术落点按本版三端原生实现。
>
> **实现状态**：截至本版，三端工程均未创建、无依赖安装、无 CI、无 EVD；本文件是冻结的架构设计，不是实现或验收证据。CR 登记由主控在 CR-REG-001 统一办理。
>
> **文件范围**：本文件只覆盖 App 端架构。管理端见 `SDD-001.md`；接口见 `API-002-app.yaml`；本地/服务端数据见 `DATA-002-app.md` 与 `DATA-001-DDL-002.md`；测试见 `TDD-002-app.md`；页面与路由见 `PDD-001.md`、`UI-001.md`。

## 1. 依据、边界与决策

### 1.1 输入

| 输入 | 用途 |
|---|---|
| `docs/01-requirements/PRD-001-app.md` §8–9 | 85 条 REQ-APP-001..085、NFR-APP-001..006 |
| `闪留学App产品需求文档PRD_V1.2.md` §3/§6/§7/§9 | 原文字段、权限、状态、非功能；Q1–Q30 已定 |
| `docs/03-quality/bdd-app/BDD-002-*.feature` | 85 个 SC（SC-090..174），验收真源 |
| `docs/03-quality/TC-003-app.md` / `TC-004-app-nfr.md` | TC-104..188、TC-189..194（未执行） |
| `docs/02-design/SDD-001.md`（含 ADR-001..012） | 管理端与共享领域基线；D-01–D-12 |
| `docs/02-design/UI-001.md` 2.0.0 + `ShanliuxueDesignSystem/AI_SPEC/design-tokens.json` v2.0.0 + `AI_CODING_RULES.md` | 三端 Token/组件；CLAR-010 已确认 JSON 为唯一真源（见 `DESIGN-TOKEN-DECISION-001.md`） |
| `docs/02-design/DATA-002-app.md` 2.0.0 / `DATA-001-DDL-002.md`（0.2.0 计划） | App 数据对象、8 类 `slx_app_*` 表 |
| `docs/02-design/API-002-app.yaml` 2.0.0 | 155 ops / 138 paths、`x-api-id` 不变；三端统一 `/api/app/*` |
| `docs/00-governance/CLAR-REG-001.md`（CLAR-001 修订、CLAR-018/019） | 三端原生与 B4–C3 决策登记 |
| `docs/00-governance/DESIGN-TRACE-001.md` §3 | B4：9 个 P0 缺页/缺态清单（DT-GAP-01/04/06/07/08/09/10/11/13） |
| 闪留学 AI 开发测试验收整体规范 §3.2 | D-01–D-12 |

### 1.2 现行架构决策（2026-12-23 用户拍板；替代 1.0.0 的 A-APP-01/A-APP-09）

| 编号 | 决策 | 影响 |
|---|---|---|
| D-APP-01 | **三端全部原生**：iOS = Swift + UIKit；Android = Kotlin + Jetpack Compose（本版拍板，见 §2.2）；HarmonyOS = ArkTS + ArkUI，Stage 模型（最低兼容 API/机型在 B6 依赖评审与 DevEco 版本锁定）。撤销 Flutter 单代码库假设。 | 三端工程、CI、测试、依赖、发布；ADR-013 v2 |
| D-APP-02 | 三端共享的是**契约**而非代码：OpenAPI `API-002`、design-tokens v2.0.0、错误码/枚举、BDD 场景与验收口径；不引入跨端代码框架（不使用 Flutter/RN/KMP 共享 UI 等）。 | 无共享业务代码模块；契约 diff 门禁 |
| D-APP-03 | 新建独立 App 仓库（建议单仓三目录 `ios/`、`android/`、`harmonyos/`，名称 `shanliuxue-app/` 待建仓评审），与 `shanliuxue-admin/` 平级；是否 mono-repo 由架构评审最终确认，**不影响三端技术选型**。 | VCS/CI |
| D-APP-04 | App API 由现有 Spring Boot 单体提供 App 适配层，统一前缀 `/api/app/*`；不新建独立 BFF/部署单元；消费端 `app_user` + Bearer access/refresh 会话，不复用管理端 `sys_user`/Sa-Token。 | API-002 / 后端 |
| D-APP-05 | 响应信封按 CLAR-009 已确认：`{code,msg,data}`、成功 `code=200`；App 列表游标 `{items,nextCursor,hasMore,total}`。 | API-002 |
| D-APP-06 | **B4**：9 个 P0 缺页/缺态（含「我的学生」）不卡开发：按冻结 REQ/PDD + design-tokens v2.0.0 先出**组件级低保真稿**并直接实现，设计后审；低保真不得替代 REQ/SC 验收口径。 | UI-001/PDD-001 2.0.0；设计后审记录 |
| D-APP-07 | **B5**：删除 App 售后 Tab，售后走客服（Q13）；学生实名 = OCR + 人工审核，**不做活体**；老师实名保留活体（第三方 SDK）。旧稿文案按冻结基线修正。 | UI/PDD/SDD 认证流程；REQ/SC 文案变更由 acceptance/契约 agent 走 CR，本文件不擅改 BDD |
| D-APP-08 | **B6**：第三方与基础依赖按三端原生栈重新映射候选包并在依赖评审中锁定版本（§13）；未锁定前不得引入。 | 依赖基线/CI |
| D-APP-09 | **B7**：短信、一键登录、活体、支付、推送、OSS、AI、翻译、OCR、内容安全、客服等第三方，开发期一律走**可替换适配器 + mock/沙箱**（§12），不得把供应商 SDK 直接散落在业务代码。 | 网络/平台层；测试 |
| D-APP-10 | **C2**：年龄门禁 ≥14 岁；14–18 岁默认关闭个性化推荐与营销，敏感动作（预约/汇款/交易等）需监护人同意；<14 岁不开放。客户端只执行服务端下发的年龄与 `minorPolicy`，不自行放宽。 | 登录/注册/启动守卫、埋点、推送 |
| D-APP-11 | **C3**：列表/详情敏感字段默认掩码（手机号、证件号、银行卡等）；完整值仅超管及对应审核/财务角色经 `X-Sensitive-Token` 二次授权查看并留痕；导出需审批 + 水印 + 24h 过期。App 端首期不提供明文查看入口。 | API-002、DATA-002、管理端（API-001/DDL agent 同步） |
| D-APP-12 | 不改变 PRD V1.2 Q1–Q30 已定业务规则；本 SDD 只做技术落点。B4–C3 中涉及 REQ/SC/API 字段/DDL 的变更，由对应 agent 走 CR/契约/DDL 流程。 | 范围边界 |

### 1.3 仍需执行的前置（非 CLAR 未决）

- 三端工程、CI、签名证书、测试环境与隔离数据尚未创建（GAP-001-11 / CLAR-015 执行项）。
- 8 类 App 服务端表（关注、收藏/点赞、选校、翻译历史、讲座播放进度、签到、设备推送 token、同意记录）的物理 DDL 由 DDL agent 在 `DATA-001-DDL-002.md` 0.2.0 增补；本文件与 DATA-002 只引用其表类目与契约。
- 第三方供应商合同、沙箱与合规（PIA）仍待法务/DPO；适配器可先以 mock 开发，不得宣称合规通过。
- 发现规格冲突：停止实现 → 登记/更新 CLAR（由主控）→ 经 CR 改规格；不得改测试使场景变绿。

## 2. 技术栈与 ADR-013 v2（三端原生，已确认）

### 2.1 三端选型总表

| 层 | iOS | Android | HarmonyOS | 共享/说明 |
|---|---|---|---|---|
| 语言/UI | Swift 5.9+；**UIKit**（本决策不主用 SwiftUI） | Kotlin 2.x；**Jetpack Compose**（见 §2.2） | ArkTS；**ArkUI 声明式**，Stage 模型（`EntryAbility`） | 设计系统三端组件映射见 `CROSS_PLATFORM_SPEC.md` |
| 架构模式 | MVVM + Coordinator（`UIViewController` 生命周期） | 单 Activity + Navigation Compose；MVVM/MVI 状态单向流 | Stage 模型；`EntryAbility` + `Navigation`/`NavPathStack`；ViewModel + 状态装饰器 | 状态机/守卫/错误模型语义一致（§5） |
| 异步 | async/await + Combine（仅 UI 绑定） | Kotlin Coroutines + Flow/StateFlow | Promise/async-await + ArkUI 状态管理（`@ObservedV2`/`@Trace` 等，按锁定 SDK 版本） | 取消、重试、单飞刷新语义一致 |
| 网络 | URLSession 封装（候选 Alamofire） | Retrofit2 + OkHttp + kotlinx.serialization/Moshi（候选 Ktor） | `@ohos.net.http` 或候选网络库（ohpm） | 仅 network 层接触请求/响应；统一头、错误码、幂等键（§7、§8） |
| 依赖注入 | 组装根/容器（候选 Factory/原生手动注入） | Hilt | 手动组装/候选 DI（ohpm） | 不引入跨端 DI 框架 |
| 本地存储 | Keychain（令牌）+ SQLite（候选 GRDB.swift）/缓存 | EncryptedSharedPreferences（Keystore）+ Room（SQLite） | HUKS（密钥）+ `relationalStore`（SQLite）/偏好 | 见 §7.2；敏感数据不进明文缓存 |
| 图片 | Kingfisher（候选） | Coil（候选） | 图片库（ohpm 候选） | 统一缓存上限/LRU |
| 推送 | APNs（`UNUserNotificationCenter`） | FCM + 厂商通道（华为/小米/OPPO/vivo 等，按集成评审） | 华为 Push Kit（`@kit.PushKit`） | 适配器统一 `PushProvider`（§12） |
| 原生能力 | 相机/相册/麦克风/定位/分享/跳转（系统框架或候选库） | 对应 AndroidX/系统 API | 对应 Kit（相机/相册/分享/位置等） | 场景化申请权限；同意前不初始化 SDK |
| 测试 | XCTest + XCTest UI（见 TDD-002） | JUnit5 + MockK + Turbine + Compose UI Test（Robolectric 按需） | Hypium + ohosTest（`@ohos/hypium`） | 契约测试共用 API-002 schema/JSON Kit |
| 质量 | SwiftLint、SwiftFormat、`xcodebuild` | ktlint/detekt、Gradle 依赖分析 | hvigor 检查、ArkTS 静态检查（DevEco） | 0 error；规则在工程建立时评审锁定 |
| 观测 | 日志/崩溃/埋点（候选 Sentry 等），同意后初始化 | 同左 | 同左 | 字段白名单、去标识化 |
| 构建发布 | Xcode Cloud 或 Fastlane + TestFlight | Gradle flavors + 签名 + Play 内测/正式 | hvigor/DevEco + AGC 签名与内测 | 见 §14 |

> 以上均为**候选**，未新增任何依赖；具体坐标、版本与锁文件在 B6 依赖评审中确定（§13），并与 PIA 第三方清单一致。

### 2.2 Android UI 体系拍板：Jetpack Compose（备选 View 对比）

**结论（2026-12-23 用户授权 SDD 拍板）**：Android 端采用 **Jetpack Compose** 作为唯一声明式 UI 体系，配合 Material 3 基础主题与自建 `SLX*` 组件；不采用 XML View 体系作为新页面主实现。既有设计系统 `Android/components/SLXComponents.kt` 等已是 Compose 实现，方向一致。

| 维度 | Compose（选定） | View/XML（备选） |
|---|---|---|
| 与设计系统契合 | 直接以 `SLXColor`/`SLXTypography`/`SLXSpacing`/`SLXRadius`/`SLXShadow` 构建 `ShanliuxueTheme` 与 `SLX*` 组件；状态（加载/空/错误/禁用）以状态驱动，与 UI-001/PDD 状态矩阵一一对应 | 需自定义 View、XML 样式与大量 `findViewById`/Binding，状态切换样板多，token 映射易漂移 |
| 导航/状态 | 单 Activity + Navigation Compose；`StateFlow` 驱动，与 MVI/单向数据流自然结合 | 多 Fragment/Activity 或 Jetpack Navigation + ViewBinding，跨页状态与返回栈维护成本更高 |
| 开发效率 | 声明式、预览、动画/手势统一；B4 低保真稿可快速落成组件级页面并直接实现 | 页面代码更长，组件复用与改版成本高 |
| 风险与代价 | 学习与团队经验；部分复杂列表/老 SDK 需互操作；需锁定 Compose BOM 与 Kotlin 版本、控制重组性能 | 成熟稳定、存量资料多；但与三端组件映射、AI 生成代码的一致性较差 |
| 缓解 | ① 以 `components-registry.json` 为组件真源；② 复杂原生控件（如部分第三方 SDK 内嵌页）允许 `AndroidView` 互操作并隔离在 platform 层；③ 性能（重组、图片、长列表）纳入 TC-004 真机验证；④ B6 锁定 Kotlin/Compose BOM 版本 | 仅作为个别必须复用的遗留 SDK 页面的兜底，不用于新页面 |

### 2.3 ADR-013 v2：三端原生、工程边界与消费端会话

- **状态**：**已确认（2026-12-23，用户新决策；CLAR-001 修订、CLAR-018）**。本版替代 ADR-013 v1（2026-12-17 的 Flutter 单代码库结论）；v1 原文保留在 1.0.0 冻结快照与 git 历史中，不删除。
- **背景**：用户 2026-12-23 明确「移动端三端全部原生」，并要求撤销 Flutter 假设、同步全套文档。设计系统 `ShanliuxueDesignSystem` 已提供 iOS/Android/HarmonyOS 三端 token 与组件参考实现（`design-tokens.json` v2.0.0，组件注册表 17 项、三端文件路径齐备），三端原生可直接复用其设计契约。
- **决策**：
  1. iOS = Swift + UIKit（MVVM-C + Coordinator）；Android = Kotlin + Jetpack Compose（单 Activity + Navigation、Hilt、Retrofit/OkHttp）；HarmonyOS = ArkTS + ArkUI Stage 模型（`EntryAbility`、`Navigation`/`NavPathStack`、ohpm）。
  2. 建议新建独立 App 仓库 `shanliuxue-app/`（单仓三目录为建议，待建仓评审），与管理端平级；不与 `shanliuxue-admin/` 混仓。
  3. App API 统一前缀 `/api/app/*`，由现有 Spring Boot 单体提供 App 适配层；领域服务、发布快照、审核与交易事实与管理端共享，不复制业务数据（§3.4）。
  4. App 会话独立：`app_user` + Bearer access/refresh；管理端 Sa-Token 不能访问 App 接口，App 令牌不能访问管理端。令牌按端安全存储（§8.1）。
  5. 三端不共享业务代码，共享：OpenAPI 契约、token/组件、错误码、枚举、BDD 与测试数据口径；第三方能力经适配器隔离（§12）。
- **备选与放弃理由（v2 复评）**：

| 备选 | 优点 | 缺点 | 结论 |
|---|---|---|---|
| Flutter 单代码库（v1 选择） | 一套 Dart 代码、双端 widget 一致、集成测试成熟 | 与已建成的三端原生设计系统参考实现方向不一致；鸿蒙无官方成熟支持，需额外方案；原生 SDK（活体/一键登录/支付/推送）仍需 channel 壳；用户 2026-12-23 明确撤销 | **撤销（ADR-013 v1 被 v2 替代）** |
| React Native / 其他跨端 | JS 生态、可复用 Web 经验 | 同 Flutter 的原生桥接与鸿蒙适配问题；设计系统需重写 | 不选 |
| 仅 iOS/Android 双端、鸿蒙延期 | 成本低 | 与用户「三端全部原生」决策冲突；设计系统已含 HarmonyOS 映射，延期会造成契约与组件漂移 | 不选；HarmonyOS 与 iOS/Android 同批契约，实现可按切片排期，但架构、接口、测试与发布通道按三端预留 |
| 三端原生（本版） | 平台能力与第三方 SDK 接入最顺；直接复用三端设计系统；推送/活体/支付/安全存储等合规能力成熟；鸿蒙为国内合规与渠道要求 | 三套工程、三套测试与发布流程，维护成本最高；需统一契约与自动化来控制不一致 | **已确认（2026-12-23）** |

- **后果**：① 三端各自的网络层、安全存储、推送、适配器与 CI 必须建立并保持契约一致；② 依赖评审（B6）按三端包生态分别锁定；③ 设计系统参考代码（尤其 Android 缺 `SLXShadow`、`hairline` 0.5 等，见 `DESIGN-TOKEN-DECISION-001.md` §5.2）需在实现前修正；④ 包体积、启动、性能与鸿蒙兼容性按 NFR-APP-001 在代表机型实测；⑤ 任何端不得硬编码 token/密钥，不得在同意隐私政策前初始化第三方 SDK。
- **重新评估触发条件**：某端原生 SDK 无法满足安全/合规要求且适配器无法隔离；或用户再次变更技术决策。变更须走 CLAR/CR 并升 MAJOR。

## 3. 架构

### 3.1 分层与依赖方向

三端采用一致的分层语义（具体框架见 §2.1、§5）：

```text
┌──────────────────── 各端 App（iOS / Android / HarmonyOS）────────────────────┐
│ presentation  页面/壳层、SLX 组件、导航；无业务计算                              │
│ domain        实体、repository 接口、校验/展示策略（纯逻辑，平台无关语义）        │
│ data          repository 实现、remote datasource、local DAO/存储、DTO 映射       │
│ platform      安全存储、权限、推送、深链、分享、相机/文件、第三方适配器            │
└──────────────────────────────────────────────────────────────────────────────┘
        │ 统一 HTTPS /api/app/*（X-Platform/X-App-Version/X-Request-Id/…）
        ▼
  现有 ruoyi-admin 单体：App 适配层（/api/app）→ 共享领域服务 → 发布快照/MySQL/Redis
```

- 依赖方向：`presentation → domain ← data → platform`。`data` 不得把 DTO 泄漏给 UI；UI 不直接接触网络库、数据库或第三方 SDK。
- 每个功能一个 feature 模块（iOS 为 SPM local target / Android Gradle module / HarmonyOS HAR 模块）：`features/<feature>/{presentation,domain,data}`；跨 feature 只经 `core/contracts`（路由、事件、接口）或导航，不互相 import 页面实现。
- 模块划分以现有 21 个业务模块为准（§4）：启动/账号、首页、院校库、排名、专业、案例、招生项目、名师预约、学分转化、服务方案、讲座、录取率测试、其他测试、搜索、AI 小闪、翻译、圈子、消息、我的、商城、老师端。
- DTO 以 `API-002-app.yaml` 为契约生成或手写严格类型（三端各自生成/维护），CI 做契约 diff；API 变更先改契约（contract agent），本文件不反向改接口。
- Token 层只读取 `design-tokens.json` v2.0.0 的值并落到各端资源/常量：iOS `SLXColor` 等（`Sources/SLXTokens.swift` + `Assets.xcassets`）、Android `SLXColor`/Material3 Theme + `colors.xml`、HarmonyOS `$r('app.color.*')` 与 `SLXColor` 等（见 `CROSS_PLATFORM_SPEC.md`）。

### 3.2 各端工程结构（建议）

**iOS（Swift + UIKit，SPM 本地模块）**

```text
shanliuxue-app/ios/
├── App/                         # AppDelegate/SceneDelegate、入口、flavors、权限/推送注册
├── Features/                    # 21 个业务模块（或按域聚合）
│   └── <feature>/
│       ├── Presentation/        # VC、ViewModel、Cell、Coordinator
│       ├── Domain/              # Entity、Repository 协议、校验
│       └── Data/                 # API、DTO、本地存储、Repository 实现
├── Core/
│   ├── Network/                  # URLSession/Alamofire、拦截器、重试、单飞刷新、X-* 头
│   ├── Storage/                  # Keychain、GRDB/缓存、加密
│   ├── DesignSystem/             # 镜像 ShanliuxueDesignSystem/Sources
│   ├── Analytics/  Push/  Security/  Adapters/   # 第三方适配器
│   └── Routing/                  # Coordinator 协议、路由表、深链
└── Resources/                    # Assets.xcassets、本地化、配置
```

- 导航：每 Tab 一个 `Coordinator`，`NavigationController` 管理 push；跨 Tab 切换替换根 Coordinator；路由只传 ID 与安全参数（§6）。
- 状态：ViewModel 输出 `State`/`Effect`（async/await + Combine），UI 穷举加载/空/错误/离线/禁用等状态。

**Android（Kotlin + Compose，Gradle 多模块 + Hilt）**

```text
shanliuxue-app/android/
├── app/                          # Application、单 Activity、NavHost、flavors、签名
├── core/
│   ├── network/                  # Retrofit/OkHttp、拦截器、Token 刷新、错误映射
│   ├── database/                # Room、DAO、加密
│   ├── datastore/                # DataStore 偏好/同意状态
│   ├── designsystem/             # ShanliuxueTheme、SLX* Compose 组件
│   ├── common/  analytics/ push/ security/ adapters/
└── feature/<feature>/            # UI（Composable）、ViewModel、domain、data
```

- 单 Activity + `Navigation Compose`；底部 5/4 Tab 用 `NavigationBar` + 各自 NavHost（保留各 Tab 回退栈）。
- Hilt 提供 Repository/DataSource/适配器；ViewModel 用 `StateFlow`/`SharedFlow`；列表分页与防抖在 ViewModel 内处理。
- `libs.versions.toml` 统一锁定 Kotlin、Compose BOM、Hilt、Retrofit、Room、Coil 等版本（B6）。

**HarmonyOS（ArkTS + ArkUI Stage，ohpm + hvigor）**

```text
shanliuxue-app/harmonyos/
├── entry/                        # EntryAbility、Ability 生命周期、首页/壳层 Navigation
├── features/<feature>/           # HAR 模块：页面、ViewModel、数据
├── common/
│   ├── network/                  # http 封装、请求头、刷新、错误码
│   ├── storage/                  # HUKS、relationalStore、偏好
│   ├── designsystem/              # SLX* ArkUI 组件、$r 资源
│   └── adapters/                 # 推送/Push Kit、支付、登录、OCR/活体等适配
└── oh-package.json5 / hvigorfile.ts
```

- Stage 模型：`EntryAbility` 承载窗口与 `Navigation`/`NavPathStack`；页面通过路由名 + 参数跳转，参数只允许安全标量（§6）。
- 状态：按锁定 SDK 使用 `@ObservedV2`/`@Trace` 或 `@State`/`@Prop`/`@Link`/`AppStorage` 等；跨页面共享的会话/未读/开关放应用级状态容器。
- 资源：颜色/字号/间距等优先走 `resources/base/element/color.json`、`string.json`，页面用 `$r('app.color.*')` 引用；`SLXColor` 常量与 JSON 同名映射。

### 3.3 三端共享契约（不共享代码）

| 契约 | 真源 | 三端落地 |
|---|---|---|
| HTTP 接口 | `API-002-app.yaml` 2.0.0（155 ops / 138 paths，`x-api-id` 不变） | 各自生成/手写 DTO 与 API 接口；CI 契约校验 |
| 设计 Token | `design-tokens.json` v2.0.0（`meta.version`） | iOS `SLX*`+Assets；Android Compose Theme+`colors.xml`；HarmonyOS `$r`+`SLX*` |
| 错误码/枚举 | API-002 `x-error-codes`、`x-enum-labels` | 统一错误模型与文案映射；未知枚举降级「其他」 |
| 验收场景 | BDD-002 SC-090..174、TC-104..188、TC-189..194 | 三端测试均回链 SC/TC（TDD-002 2.0.0） |
| 数据规则 | DATA-002 2.0.0、DATA-001-DDL-002 0.2.0 | 本地缓存/加密/清理/掩码一致 |
| 隐私同意 | 协议版本 + 服务端同意记录（`slx_app_consent` 等） | 同意前不初始化 SDK、不采集标识、不个性化推荐（C2） |

### 3.4 后端边界与共享领域服务

- **共享**：内容发布快照（`content_version`）、配置快照（`app_config_version`）、审核（学生/教师认证、帖子、offer 墙）、预约、录取率规则与记录、订单/支付/积分/优惠券、消息、文件（签名 URL）均由现有领域服务负责；三端只经适配层读写。
- **App 适配层**：在 `ruoyi-admin` 单体新增 App controller 包，路径 `/api/app/**`；复用领域 service，不直接 SQL 其他模块，不复制事实表。是否新建 `ruoyi-shlx-app` 模块待架构评审（未定）。
- **只读**：App 只能看到已发布/有效快照；草稿、审核中未发布内容不返回；App 不能调用 `/api/shlx/**` 管理端接口。
- **一致性**：管理端发布 → 快照 → App 读；管理端审核回写 → App 状态/消息；配置发布后 1 分钟内 App 生效（bootstrap 缓存 TTL ≤60s + 前台刷新）。
- **API-001 事实**：管理端契约已为 282 ops / 208 paths（1.1.0，字段级补充已覆盖）；`API-002` 仍为 155 ops，本版仅做客户端适配措辞与平台头补充，**不改 operation/x-api-id 数量**。

### 3.5 冷启动 / 关键数据流

1. 启动 → 安全存储读 refresh/access token → 并发 bootstrap（`CONFIG-001`，短超时、可失败）→ 登录态/身份/开关/协议版本/年龄门禁与 `minorPolicy`/未读数确定 → 路由到登录、身份选择或对应端壳层。
2. 阅读类：repository 先查新鲜缓存，否则请求 API → 写缓存 → 更新 UI；离线用 stale + 「上次更新」提示。
3. 写入类：表单本地校验 → 带 `Idempotency-Key` 提交 → 服务端权威响应 → 失效相关缓存 → 显示结果；失败保留输入，不伪成功。
4. 内容/配置发布：管理端发布快照 → App 下次 bootstrap/列表拉取得到新版本。
5. 认证/审核：提交 → PENDING；审核结果由服务端回写 + 消息；学生实名走 OCR+人工（B5），老师实名含活体；App 进页面或收消息时刷新。

## 4. 模块 → REQ 映射（21 模块 / 85 REQ / 85 SC）

> 逐 REQ 的 `x-api-id` 回链见 `API-002-app.yaml` 顶层 `x-requirement-coverage`；本表为模块级概览。SC 编号来自 BDD-002（SC-090..174）。NFR-APP-001..006 见 §10 与 TC-004（TC-189..194）。

| 模块（PRD §） | REQ-APP | SC | 主要 API 组（API-002） | 主要 DATA 对象 |
|---|---|---|---|---|
| 启动与账号（§4.1） | 001–005 | 090–094 | AUTH-001..008, CONFIG-001, LEGAL-001..003, ME-003 | AuthSession, UserProfile, AgreementVersion, AgeGate/Consent |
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
| 翻译（§4.16） | 047–049 | 136–138 | TRANS-001..006 | TranslationRecord |
| 圈子（§4.17） | 050–055 | 139–144 | COMM-001..013, UNIV-007, SEARCH-001 | Post, Comment, Topic, Report, Appeal |
| 消息（§4.18） | 056–057 | 145–146 | MSG-001..006 | MessageRecord, UnreadSummary, DevicePushToken |
| 我的（§4.19） | 058–070 | 147–159 | ME-001..014, SCHOOL-001..005, POINTS-001..004, CERT-001..003, REMIT-001..004, INVITE-001, ABOUT-001 | UserProfile, Collection, SchoolListItem, PointsLedger, StudentCertification, RemittanceRecord |
| 商城（§4.20） | 071–078 | 160–167 | MALL-001..003, CART-001..004, ORDER-001..008, COUPON-001..002, MSG-001, SEARCH-001 | Goods, Cart, Order, Coupon, PointsLedger, Footprint；**售后不走 App Tab（B5）** |
| 老师端（§4.21） | 079–085 | 168–174 | TCH-001..015, TEACHER-002..003, COMM-003 | TeacherProfile, TeacherCertification（含活体）, OfferWallItem, Appointment, MyStudent |

### 4.1 关键流程串（用于实现切片）

| 流程 | 路径（REQ/SC 见上表） |
|---|---|
| 登录 → 年龄门禁 → 身份路由 | AUTH-004/002/003 → 年龄/协议/监护人校验（C2）→ CONFIG-001 → (新用户) ME-003 → 学生壳 5 Tab / 老师壳 4 Tab |
| 录取率测试 → 预约 | RATE-001 → RATE-002 → RATE-003 → RATE-004 → TEACHER-002 → APPT-001 → APPT-002 → APPT-003 |
| 院校决策 → 咨询 | SEARCH-001 → UNIV-002 → SCHOOL-002 → SCHOOL-005 → TEACHER-001 → APPT-002 |
| 老师入驻（含活体） | ME-003 → TCH-001 → TCH-002/003/004 → 活体适配器（B5）→ TCH-006/007 → 管理端审核 → TCH-001 状态刷新/驳回重提 |
| 学生实名（OCR+人工） | 触发场景（预约/汇款）→ OCR 适配器（B7）→ 提交人工审核 → 状态回写；**无活体步骤**（B5） |
| UGC | COMM-003 → COMM-002（审核中）→ COMM-004/007 → COMM-012/013（举报/申诉） |
| 商城 | MALL-001 → MALL-002 → ORDER-001 → ORDER-002 → ORDER-003 → ORDER-004/005 → ORDER-006/007/008；售后入口仅客服（B5） |
| 汇款凭证 | REMIT-001 → REMIT-002 → REMIT-003 → 管理端审核 → 回写/消息 |
| 译文历史 | TRANS-001 → TRANS-002/003 → TRANS-004 → TRANS-005/006 |

## 5. 状态管理（三端一致的状态语义）

- 全局只保留少量长生命周期状态：会话、bootstrap/开关、未读数、网络连通性、年龄/minorPolicy。页面数据按「实体 + 参数」自动释放，缓存由 repository 负责，不由全局状态持有。
- 会话状态机统一为 `Guest | Authenticating | IdentityRequired | AgeGated | LoggedIn(user) | Suspended`；UI 必须穷举处理，不得用隐式 if 分支。年龄门禁与监护人同意（C2）作为独立前置态，未通过不得进入受保护功能。
- **身份上下文**来自服务端当前身份（`ME-003` 成功后从 bootstrap 重取）。切换身份：先确认 → 调接口 → 成功后重建路由壳层 → 失效 per-identity 数据；**不清空账号数据**（学生专属数据在老师版不显示，反之亦然）。
- **变更后刷新**：写操作成功后失效相关列表/详情；跨页一致对象（未读数、积分、预约状态）用共享状态或回前台重取。
- **乐观更新**只允许点赞、关注、收藏、加入选校等可回滚动作，失败回滚 + 提示；禁止对订单/支付/积分/优惠券/预约状态做乐观推进（以服务端为准）。
- **并发与防抖**：搜索防抖 300ms 并丢弃过期响应（请求序号/取消）；提交按钮 submitting 禁用并带 `Idempotency-Key`；游标分页串行加载。
- **错误建模**：`AppError { kind: network|timeout|auth|forbidden|notFound|conflict|validation|rateLimit|featureDisabled|ageRestricted|guardianConsentRequired|thirdParty|server|unknown, code?, message, fieldErrors? }`；UI 文案来自错误码映射，不直接展示后端 msg。
- 平台实现：

| 端 | 状态承载 | 典型写法 |
|---|---|---|
| iOS | ViewModel（`@MainActor`）+ `async/await`，必要时 Combine 绑定 | `@Published var state: ScreenState`；Coordinator 处理导航副作用 |
| Android | ViewModel + `StateFlow`/`SharedFlow`，协程 | `uiState: StateFlow<UiState>`；一次性事件用 SharedFlow；Hilt 注入 |
| HarmonyOS | ViewModel（按 SDK 版本用 `@ObservedV2`/`@Trace` 或 `@State`/`@Observed`）+ `@Watch`/`@Monitor` | 应用级 `AppStorage`/`LocalStorage` 仅放会话与开关；页面状态随路由销毁 |

## 6. 导航（三端路由与守卫）

- **路由树（语义一致）**：`/splash`；`/auth/login`、`/auth/sms`、`/auth/password`、`/auth/reset`；`/onboarding/identity`；学生壳 `/student/{home,ai,community,translate,me}`（5 Tab）；老师壳 `/teacher/{community,ai,students,me}`（4 Tab）；共享详情 `university/:id`、`teacher/:id`、`case/:id`、`major/:id`、`program/:id`、`post/:id`、`topic/:id`、`lecture/:id`、`rate-test/...` 等。完整三端路由命名映射见 `PDD-001.md` 2.0.0。
- 壳层保留各 Tab 各自导航栈；从详情返回恢复对应 Tab。iOS 用每 Tab Coordinator；Android 用 `Navigation Compose` 嵌套 NavHost；HarmonyOS 用 `Navigation` + 各 Tab `NavPathStack`。
- **守卫顺序**（仅 UX 提示，服务端必须再校验）：
  1. 未登录：公开内容可浏览（游客）；进受保护路由 → 登录页并带 `redirect`。
  2. 年龄门禁（C2）：<14 不开放；14–18 未完成监护人同意/敏感动作校验时拦截对应功能并说明。
  3. 首次登录未选身份 → 身份选择页；未选时按钮置灰（REQ-APP-004）。
  4. 角色不匹配 → 回本端首页/无权限页，不显示他人数据。
  5. 需实名（预约、汇款）→ 引导实名；学生走 OCR+人工（B5），老师走实名+学历+活体。
  6. 老师未认证 → 认证引导；审核中可进首页但功能受限（REQ-APP-079）。
  7. 功能开关关闭（AI/翻译/商城/服务方案/邀请等）→ 入口隐藏；深链进入显示「功能未开放」或 404，不展示空白页。
  8. 已下架/不存在 → 统一 notFound 页（说明已下线/未发布），不伪造内容。
- **切换身份**：确认后刷新会话 → 替换路由到新壳层根并清空旧栈；数据不删，scope 重新挂载。
- **深链**：仅白名单 scheme/host；参数只传 ID，不传手机号/证件号/金额；无效链接落地 notFound；需登录的链接带仅站内路径的 `redirect`。
- **返回**：登录成功按 `redirect` 回原页面；无 redirect 按身份进壳层；不重复压栈相同详情。

## 7. 数据、缓存与离线

### 7.1 数据源与接口契约

- 唯一真源是服务端；客户端不得自行计算金额、积分、优惠、排名、录取率或申请资格。
- 拉取契约见 `API-002-app.yaml` 的 `x-conventions`/`x-data-contract`：ID 字符串、时间 ISO-8601 UTC、`Money` 十进制字符串 + 币种；缺失为 null，UI 显示「—」（NFR-APP-006）；分页游标 `{items,nextCursor,hasMore,total}`；`serverTime` 用于倒计时。
- 仅已发布内容/有效配置可读；列表顺序、推荐、搜索仅服务端计算；未知字段忽略、未知枚举降级「其他」并上报，不崩溃。
- 每次响应带 `requestId`；写操作带 `Idempotency-Key`，服务端幂等窗口 24h（建议）或按业务定义。
- **字段级可见（C3）**：App 列表/详情默认掩码（如 `138****1234`、证件号仅首尾）；App 不提供明文查看入口。完整值查看仅限超管与对应审核/财务，且必须带 `X-Sensitive-Token`（短时授权令牌）并写敏感访问留痕；导出走审批、水印、24h 过期。客户端不得缓存明文（见 §7.2、§8.3）。

### 7.2 本地存储分层（三端原生映射）

| 数据 | iOS | Android | HarmonyOS | 加密/清理 |
|---|---|---|---|---|
| access/refresh token、设备标识 | Keychain（`kSecAttrAccessibleWhenUnlocked` 等） | EncryptedSharedPreferences（Android Keystore + AES） | HUKS 密钥 + 加密偏好/安全存储 | 登出/注销/刷新失败即删；不打日志 |
| 公开内容/用户视图缓存（key/scope/payload/revision/TTL） | SQLite（候选 GRDB.swift） | Room（SQLite） | `relationalStore`（RDB） | 仅存非 S3/S4 明文；TTL/LRU/登出清理 |
| 搜索历史 | 本地 SQLite/偏好（按用户） | Room | relationalStore/偏好 | 用户清空/登出清；**仅本地、不上传** |
| 帖子草稿 | 本地 SQLite/文件（按用户） | Room | relationalStore/文件 | 用户删除/登出清（清前提示）；**仅本地、不上传** |
| 非敏感 UI 偏好（语言、显示设置） | UserDefaults | DataStore | `preferences` | 可保留 |
| 图片缓存 | Kingfisher 磁盘缓存 | Coil 磁盘缓存 | 图片库缓存 | 7 天/总容量 200MB LRU（建议值，评审锁定） |
| 内存态（AI 会话/翻译当前结果） | 内存 | 内存 | 内存 | 退出页面/进程结束即清 |

- 缓存键：`scope|entity|id|paramsHash`；`scope = anon` 或 `u:<userId>:<identity>`。切换身份不删公开缓存，但用户专属数据按 scope 隔离；登出清当前用户全部 scope、搜索历史、草稿（草稿清前提示）。
- 失效触发：登出/注销完成/401 刷新失败/账号停用/本地 DB schema 升级/手动清缓存/过期/LRU。
- 本地 DB schema 版本从 1 起（三端各自迁移）；迁移失败优先删可重建的缓存表，**不得丢草稿**（先备份/提示导出）。
- 不设离线写入队列：离线不允许提交订单/支付/预约/发帖；草稿仅本地，恢复后用户手动重试。
- 本地表字段意图见 `DATA-002-app.md` §6.4（`cache_entries`、`search_history`、`post_drafts`、`meta`），三端实现可按各自 ORM 调整表结构，但字段语义与隔离规则不变。

### 7.3 离线 / 失败 / 降级

| 情况 | 客户端行为 |
|---|---|
| 无网络/超时 | 有缓存 → 只读 + 「上次更新」；无缓存 → 整页异常 + 刷新（REQ-APP-008） |
| 首屏加载失败 | 整页异常态 + 重新加载；重试重新请求 |
| 局部区块失败 | 保留已成功内容，区块内重试 |
| GET 超时/5xx | 最多 2 次指数退避 + jitter（仅幂等 GET）；写请求不自动重放，除非带幂等键且受控 |
| 401/40102 | 单飞刷新一次；失败登出回登录页；三端共享同一刷新锁（避免并发多次刷新） |
| 403/40301 | 无权限/身份不符，返回可访问页；不登出 |
| 40302 | 功能未开放：隐藏入口；深链显示未开放 |
| 40401 | 内容已下线/不存在（含未配置汇款入口）；不展示空白页 |
| 40901/40902/40903 | 刷新状态 + 提示重试；重复提交被幂等拒绝 |
| 42201/422xx | 字段/业务错误就地提示，不丢已填内容；`42211` 引导实名；`42212` 引导老师认证；`42213` 积分不足等 |
| 42901 | 退避冷却 + 提示，禁止连点 |
| 50201/50401 | 第三方失败/超时 + 重试；AI 失败不扣额度 |
| 年龄/监护人拦截（C2） | 按服务端 `minorPolicy`/错误码展示门禁页；不提供绕过入口 |
| 开关关闭 | 入口隐藏；接口拒绝（40302） |
| 图片失败 | 占位图 + 点击重试 |
| 推送失败 | 站内消息兜底；服务端每日推送上限 3 条（REQ-APP-057） |
| 弱网 | 降级图片尺寸、分页变小；仍可读 |

### 7.4 服务端 8 类 App 表（DDL 引用）

以下 8 类对象由 DDL agent 在 **`DATA-001-DDL-002.md` 0.2.0** 增补 `slx_app_*` 物理表（当前 0.1.0 草案仅含既有 84 张 NEW_SLX；本文件不写 DDL、不臆造字段）：

1. 关注关系（用户/话题/老师）；2. 收藏与点赞/用户互动；3. 我的选校（含 tier、上限 20）；4. 翻译历史（服务端保留 30 天）；5. 讲座播放进度；6. 签到/连续天数；7. 设备推送 token（平台、token、appVersion、解绑）；8. 用户同意记录（协议版本、时间、撤回/未成年人监护人同意）。

- 搜索历史、帖子草稿**仅本地**（§7.2），不进服务端表。
- 字段、索引、保留期与 `DATA-002-app.md` 2.0.0 保持一致；DDL 评审/CR 由 DDL agent 与主控办理。

## 8. 认证、权限、隐私与未成年人

### 8.1 认证流程与令牌安全

1. 登录入口：一键登录（运营商适配器，B7）/ 手机号验证码 / 账号密码。验证码重发 60s、5 分钟有效为建议值，以后端为准；一键登录失败或不支持 → 引导手机号登录（REQ-001）。
2. **协议**：用户协议/隐私政策默认不勾选；未勾选点登录**不发请求**，提示并滚动高亮协议区（REQ-002；DT-GAP-07 组件级低保真直接实现）。同意文本版本来自 `LEGAL-001/002`，登录带 `agreementVersionIds`，服务端记同意（`slx_app_consent`）。
3. 验证码登录未注册手机号 → 自动建号（服务端）；`isNewUser=true` → 身份选择六选一；确认调 `ME-003`。
4. 找回密码：注册手机号 + 验证码 → 新密码 6–16 位 → 确认一致 → 直接登录（AUTH-005）。
5. 会话：短时 access token + 可轮换 refresh token，Bearer 传输。**仅存平台安全存储**：iOS Keychain；Android Keystore + EncryptedSharedPreferences；HarmonyOS HUKS 加密存储。内存与日志不打印令牌；access 过期走单飞刷新（AUTH-006）；refresh 失效/吊销 → 清会话回登录。登出（AUTH-007）吊销服务端会话并清本地用户缓存。
6. 注销：二次确认（DT-GAP-10）→ `ME-006` 进入 7 天冷静期；冷静期内再次登录自动撤销注销；到期删除/匿名化个人信息与认证影像；订单/积分按财务要求留存。

### 8.2 权限边界

| 能力 | 游客 | 学生（未实名） | 学生（已实名） | 老师（未认证） | 老师（已认证） |
|---|---|---|---|---|---|
| 浏览院校/专业/案例/讲座/圈子 | 允许 | 允许 | 允许 | 允许 | 允许 |
| 录取率测试、其他测试 | 禁止 | 允许 | 允许 | 禁止 | 允许 |
| 发布动态/评论/点赞/收藏 | 禁止 | 允许 | 允许 | 允许 | 允许 |
| 预约名师咨询 | 禁止 | 需先实名（OCR+人工） | 允许 | 不适用 | 不适用 |
| 商城下单/积分兑换 | 禁止 | 允许（未成年人受限，见 C2） | 允许 | 禁止 | 允许 |
| 提交汇款凭证 | 禁止 | 需先实名 | 允许 | 不适用 | 不适用 |
| 查看教师专属内容、我的学生 | 不适用 | 不适用 | 不适用 | 禁止（引导认证） | 允许 |

- 客户端守卫仅 UX；服务端按 `x-access` 与身份+认证状态+对象归属再校验（API-002）。无权限 40301；功能关闭 40302；未实名 42211；老师未认证 42212。
- 权限是「身份 + 认证状态 + 归属」组合；不可改 URL 参数越权。

### 8.3 隐私、敏感数据、未成年人（C2/C3）

- 敏感分级 S1–S4 沿用管理端 PRD；**S2–S4 默认掩码**。日志、异常栈、URL、埋点、本地缓存不得出现明文手机号/证件号/银行卡号/密钥。
- 身份证影像、证书、汇款凭证只走短时签名 URL；不长期缓存、不进系统相册（仅用户主动选取）、不写日志；`purpose` 受限，完成即用。
- **C3 字段级可见**：App 端列表/详情只拿到掩码值；明文查看是管理端能力（超管 + 对应审核/财务），需 `X-Sensitive-Token`（服务端签发的短时授权）+ 敏感访问留痕；导出需审批、水印、24h 过期、下载日志。App 不实现明文查看入口，也不缓存明文。
- 防窥：实名/汇款/支付页尽力启用系统防截屏——iOS 检测截屏并加模糊遮罩（`UIScreen.capturedDidChangeNotification` + 遮罩）；Android `FLAG_SECURE`；HarmonyOS 窗口隐私模式（`setWindowPrivacyMode(true)`，以锁定 SDK API 为准）。不以此宣称绝对安全。
- 权限按场景申请（相机/相册/麦克风/通知/定位）；拒绝后给设置引导，不阻断公开浏览。
- **同意前不初始化第三方 SDK、不采集设备标识、不做个性化推荐**。
- **C2 年龄门禁与青少年模式（2026-12-23 拍板）**：
  1. 注册/登录流程接入年龄采集与门禁：**≥14 岁**方可开放（具体采集方式与监护人同意流程由产品/法务在 CR 与 PIA 中定稿；本版先定客户端执行口径）。
  2. **14–18 岁**：默认关闭个性化推荐与营销推送/营销内容；敏感动作（预约、汇款、交易/支付、查看或提交敏感信息等）需监护人同意；客户端按服务端 `minorPolicy` 与监护人同意状态拦截，不自行放宽。
  3. **<14 岁**：不开放（注册/登录/内容访问均拒绝并给适龄提示；具体数据删除/监护人申诉流程待法务）。
  4. 年龄、监护人同意、策略版本写入同意记录（`slx_app_consent` 类目，见 §7.4）；策略由服务端下发，客户端不内置可绕过的本地开关。
- **B5 实名口径**：学生实名 = 身份证 OCR + 人工审核，**不做活体检测**；老师实名 = 身份证 OCR + 学历 + **活体**（第三方适配器，B7）。老师活体 SDK 调用与回调经 `LivenessAdapter`，失败/取消/重试/授权态在 UI-001/PDD 组件级低保真中覆盖；学生端不得出现活体入口与文案（旧稿修正）。
- 账号注销：7 天冷静期 + 删除/匿名化；订单/积分/审计按财务与法规留存；注销完成清本地缓存、令牌、搜索历史与草稿。
- 不向外部模型发送实名证件、银行卡、手机号等 S2–S4；AI/翻译请求前服务端脱敏。
- 本地日志/崩溃上报只含 requestId/错误码/匿名设备信息；上架前扫描硬编码密钥。

## 9. AI / 翻译 / 内容安全

### 9.1 AI 小闪

- App 不直连模型供应商；只调 `AI-001..006`，密钥、prompt、模型选型在服务端。初始额度 8000 字符、与身份无关（REQ-044）；按输入+输出字符合计，**回答完成后一次性扣减**（以服务端 `quotaAfter` 为准，客户端不预扣）。
- 额度耗尽：停止回答，引导完成积分任务或兑换额度（不做付费购买）；错误候选 42210；并发原子校验/扣减由服务端保证。
- 流式（如启用 SSE）：最终事件必须带 `messageId`、`usage`、`quotaAfter`；断线以 `AI-004` 重取，不重复扣费；未实现前按完整响应。
- 内容安全：输入/输出过敏感词与违规过滤；输出带免责声明（不构成录取承诺与专业建议），元数据 `disclaimer` 不隐藏；C2 未成年人策略生效（默认无个性化营销）。
- 用户可删除会话（AI-006）：先本地移除再服务端删除，失败回滚/提示；总开关关闭 → 隐藏入口 + 40302。
- 失败：50201/50401 显示重试，不损耗额度（服务端判定）；生成中可中断（若支持）；不编造输出。

### 9.2 翻译

- `TRANS-001` 取语言/场景配置；首期中英互译；`TRANS-002` 文本、`TRANS-003` 图片 OCR（先 `FILE-001` 上传取 fileId）。
- 结果显示原文/译文，复制、朗读、输入翻译；语音识别/播报走原生能力或供应商适配器（B7，需依赖评审），按场景申请麦克风。
- 历史服务端保存 30 天（REQ-049）；`TRANS-004` 列表/时间筛选、`TRANS-005` 单删、`TRANS-006` 清空；删除后清本地缓存。
- 第三方失败/超时明确失败，不显示假译文；超长文本由服务端限流（42901）。

### 9.3 UGC 内容安全

- 状态：`PUBLISHED`（先发后审）、`UNDER_REVIEW`、`REMOVED`、`APPEAL_PENDING`、`RESTORED`；草稿仅本地。
- 发布成功即进入可见流（先发后审），作者可见审核中；违规自动下架 → 消息通知 → 7 天内可申诉（`COMM-013`），人工复核。
- 举报：分享面板 + 帖子详情；理由枚举 垃圾广告/虚假信息/侵权/骚扰/其他（`COMM-012`，枚举落 REQ/SC 的变更由 acceptance/契约流程处理）。
- 所有 UGC 写接口服务端再审核/敏感词校验；学生/老师同一规则。

## 10. 非功能策略（NFR-APP-001..006）

| NFR | 设计策略 | 验证/说明 |
|---|---|---|
| 001 兼容与性能 | 列表分页/图片懒加载/长图压缩；首屏骨架；热点 TTL；bootstrap 不阻塞启动；三端分别按最低系统版本与代表机型验证（iOS/Android/HarmonyOS 最低版本在依赖评审锁定，1.0.0 基线的 iOS 13+/Android 8+ 为建议阈值，见 CLAR-014） | 真机性能测试；未实测不得宣称达标；鸿蒙设备矩阵纳入 TDD-002 |
| 002 安全 | TLS、令牌安全存储、敏感字段不入日志、签名 URL、S3/S4 脱敏、`X-Sensitive-Token` 与留痕（C3） | TC-190；服务端负责加密与审计 |
| 003 隐私 | 协议入口、个性化开关、C2 年龄/青少年模式、注销入口与删除规则、同意记录 | TC-191；PIA 仍待法务/DPO（GAP-001-22） |
| 004 内容安全 | AI 输入/输出过滤、免责声明、审核/举报/申诉 | TC-192 |
| 005 埋点 | 至少 8 类事件（首页曝光/点击、搜索、详情浏览、录取率、预约提交、圈子、商城、积分）；同意前不采集、去标识化；C2 未成年人默认不做营销画像 | TC-193；口径待业务确认 |
| 006 币种/来源 | 院校/项目费用 USD、预算/交易 RMB，标注币种与汇率日期；排名/录取率/费用/薪资标来源与年份；缺失「—」 | TC-194；数值服务端给，客户端不重算 |

## 11. 测试与验收策略（摘要；详见 TDD-002 2.0.0）

- 三端测试金字塔：iOS XCTest/XCUITest；Android JUnit5 + MockK + Turbine + Compose UI Test；HarmonyOS Hypium/ohosTest；共享契约测试（API-002 schema、JSON kit、错误码/枚举）。
- 每条 SC 对应 TC-104..188；测试名/标签带 `SC-###`；不得改 BDD Given/When/Then 语义。NFR 由 TC-189..194 验证。
- 先以 fake repository 做单元/组件测试，再做真机/模拟器集成；外部服务用 mock/沙箱（B7）。测试数据全部虚构，禁止真实证件/银行卡/手机号。
- 覆盖目标（沿用 1.0.0 未确认阈值）：领域逻辑行覆盖 ≥80%、整体 ≥70%；P0 场景 100% 通过、核心场景全绿才可验收；每条结果入 MATRIX 并带 EVD。**当前无执行结果。**
- 性能测量记录设备、OS/API 版本、鸿蒙版本、构建/commit；不得以未实测的「2s」宣称达标。
- DoD：REQ/SC 对应；契约同步；无硬编码 token/密钥；权限与错误有正负用例；DOC/changelog；测试通过证据；依赖经评审锁定。

## 12. 第三方适配器与 Mock/沙箱矩阵（B7）

原则：业务代码只依赖内部接口（如 `SmsProvider`、`OneTapLoginProvider`、`LivenessProvider`、`PaymentProvider`、`PushProvider`、`OssUploader`、`AiProvider`、`TranslateProvider`、`OcrProvider`、`ContentSafetyProvider`、`CustomerServiceProvider`）；供应商 SDK 与密钥只在 platform/adapter 层和服务端。开发期默认 mock/沙箱，密钥不进客户端与仓库。

| 能力 | 适配器 | 开发 mock/沙箱 | 生产接入 | 备注 |
|---|---|---|---|---|
| 短信验证码 | `SmsProvider`（服务端代理） | 固定验证码（如测试号 `123456`）+ 日志输出（仅 dev/staging）；可由后端配置开关 | 阿里云/腾讯云等（B6/采购） | 客户端不持短信密钥；频控/有效期服务端 |
| 一键登录 | `OneTapLoginProvider` | 模拟器/沙箱返回 mock token 与运营商号；失败走手机号登录 | 运营商认证 SDK（三端分别集成） | 同意前不初始化；含《认证服务条款》 |
| 学生 OCR | `OcrProvider`（服务端代理） | 测试图片 + 固定识别结果；失败/模糊/非身份证态 | OCR 供应商（服务端调用） | 学生实名**无活体**（B5） |
| 老师活体 | `LivenessProvider` | mock 通过/失败/取消/超时/重试回调 | 活体 SDK（三端原生）；结果只回状态 | 老师保留活体；生物信息合规走 PIA |
| 支付（微信/支付宝） | `PaymentProvider` | 沙箱环境/后端模拟支付回调；不产生真实扣款 | 微信/支付宝 SDK + 服务端下单/回调 | 客户端不持支付密钥；支付超时/取消/失败态齐全 |
| 推送 | `PushProvider` | 本地通知模拟（无厂商通道也可验证 UI） | APNs；FCM + 国内厂商通道；华为 Push Kit | device token 登记 `slx_app_device_token`；登出/注销解绑 |
| 对象存储/上传 | `OssUploader`（签名 URL） | 本地 mock 上传/固定 fileId | OSS（服务端签名） | 仅短时 URL；不长期缓存证件影像 |
| AI 大模型 | `AiProvider`（服务端代理） | 固定回复/流式帧/额度耗尽脚本 | 模型供应商（服务端） | 客户端无模型密钥；内容安全服务端 |
| 翻译 | `TranslateProvider`（服务端代理） | 固定译文/超时/超长限流 | 翻译供应商（服务端） | 语音能力另评 |
| 内容安全 | `ContentSafetyProvider`（服务端） | 词表 mock 拦截 | 第三方审核（服务端） | 客户端只展示审核状态 |
| 客服 | `CustomerServiceProvider`（B5：售后走客服） | 客服二维码/跳转占位；第三方 SDK 未接时展示配置的二维码/电话 | 企业微信/第三方客服 SDK（Q16） | 客服消息不进消息中心；不自建 IM |

- Mock 开关由构建 flavor/服务端配置控制；**release 包不得保留固定验证码、日志明文或 mock 支付通道**（CI 扫描 + 构建配置评审）。
- 每个适配器必须有：成功、失败、取消、超时、权限拒绝、版本不支持的用例（TDD-002）。

## 13. 依赖候选与版本策略（B6）

> 以下是**候选映射与锁定策略**，不是已批准依赖，也未执行安装。实际坐标、版本与许可证在依赖评审（B6）中确定，并写入各端锁文件与 `DATA-001`/PIA 第三方清单；不得在评审前引入。版本号以评审当日的最新稳定版为准，禁止未经评审的 major 跳跃与浮动版本。

### 13.1 iOS（SPM 为主，必要时 CocoaPods 仅用于无 SPM 的厂商 SDK）

| 用途 | 候选 | 版本策略 |
|---|---|---|
| 网络 | Alamofire（或原生 URLSession 封装） | 锁定 minor/patch；`Package.resolved` 入库；major 升级走评审 |
| 本地数据库 | GRDB.swift（或 Core Data） | 同上；schema 迁移版本化 |
| 图片缓存 | Kingfisher | 锁版本；缓存容量/清理参数评审 |
| 安全存储 | 原生 Keychain（必要时 KeychainAccess 薄封装） | 优先系统框架，减少三方 |
| 厂商 SDK：一键登录/活体/支付/推送 | 各厂商官方 iOS SDK | 按厂商发布说明锁版本与最低系统；合规（PIA/隐私清单）同步 |
| 测试 | XCTest、XCUITest（系统自带） | 随 Xcode 版本；CI 固定 Xcode 版本 |
| 质量 | SwiftLint、SwiftFormat | 锁版本；规则在工程初始化评审 |

### 13.2 Android（Gradle 版本目录 + 锁文件）

| 用途 | 候选 | 版本策略 |
|---|---|---|
| 语言/UI | Kotlin、Jetpack Compose BOM、Material3 | BOM 统一管理；Kotlin 与 Compose 编译器兼容矩阵锁定；`libs.versions.toml` 入库 |
| 导航 | Navigation Compose | 随 Compose BOM/独立版本锁定 |
| 网络 | Retrofit2 + OkHttp + kotlinx.serialization（或 Moshi） | 锁版本；禁止同时引入多套网络栈 |
| 异步 | Kotlin Coroutines/Flow | 与 Kotlin 版本对齐 |
| DI | Hilt（Dagger） | 锁版本；KSP 版本与 Kotlin 匹配 |
| 本地存储 | Room、DataStore、AndroidX Security（EncryptedSharedPreferences） | Room schema 导出与迁移测试；加密库锁版本 |
| 图片 | Coil | 锁版本 |
| 推送 | FCM；华为 HMS Push Kit 及其他厂商通道 | 按机型/厂商适配；SDK 版本与 PIA 同步 |
| 第三方：登录/活体/支付/客服 | 各厂商 Android SDK（AAR） | 固定版本、校验哈希/仓库；不允许动态下载未知插件 |
| 测试 | JUnit5、MockK、Turbine、Compose UI Test、Robolectric（按需） | 锁版本；测试依赖不进 release |
| 质量 | ktlint、detekt、dependency-analysis-gradle-plugin | 规则与阈值评审后开启 |

### 13.3 HarmonyOS（ohpm）

| 用途 | 候选 | 版本策略 |
|---|---|---|
| 基础能力 | ArkTS/ArkUI、Stage 模型、`@kit.*` 系统 Kit（网络、关系型数据库、HUKS、推送、文件、分享、相机等） | 随 DevEco/API 版本锁定；最低兼容 API 在评审确定 |
| 网络 | `@ohos.net.http` 或 ohpm 网络库（如选型） | 优先系统能力；三方库需评审许可证/维护状态 |
| 本地存储 | `@ohos.data.relationalStore`、`@ohos.data.preferences`、HUKS | 锁 API 版本；加密方案评审 |
| 图片/缓存 | ohpm 图片库（如选型） | 锁版本与缓存策略 |
| 推送 | `@kit.PushKit`（华为推送） | 设备 token 登记/解绑 |
| 第三方：登录/活体/支付/客服/OCR | 厂商 HarmonyOS 版 SDK（若提供；无则服务端代理或 H5/适配兜底） | 无鸿蒙原生 SDK 的能力在 B7 适配器中降级，不得阻塞主流程；替代方案需评审 |
| 测试 | `@ohos/hypium`、ohosTest | 随 DevEco 版本；真机/模拟器矩阵 |
| 质量 | hvigor 检查、ArkTS 静态检查 | CI 固定 DevEco/hvigor 版本 |

- 三端共同要求：① 依赖许可证（MIT/Apache-2.0 等）与商用合规；② 不引入与 `@core`/上游模板冲突的包（管理端规则不变）；③ 锁文件（`Package.resolved`、`gradle.lockfile`/版本目录、ohpm lock）入库；④ 升级有 changelog、回归与安全扫描；⑤ 第三方 SDK 初始化时机与隐私同意一致（B7/PIA）。

## 14. 构建、发布与 CI

| 环境 | 用途 | 数据/配置 | 说明 |
|---|---|---|---|
| dev | 本地开发/单测/组件测试 | 隔离测试数据；mock/沙箱第三方 | 仅 debug 允许 cleartext 与固定验证码；不得连生产 |
| staging | 联调/验收预演 | 隔离库、第三方沙箱、真实测试推送 | 不发生产短信/推送；配置由环境注入 |
| prod | 发布 | 生产数据、正式供应商 | 密钥走 CI secret/构建机，不入库、不写进包 |

- **iOS**：Xcode Cloud 或 Fastlane + GitHub Actions（候选）；`xcconfig`/环境配置注入 API base、flavor；自动签名 + 描述文件；上传 TestFlight 内测；版本号/构建号与服务端 `minSupportedVersion` 对齐；强制更新策略由服务端下发。
- **Android**：Gradle flavors（dev/staging/prod）+ `buildConfigField`/`local.properties` 注入；keystore 与密钥放 CI secret；构建 AAB/APK，上传 Google Play 内测（国内渠道按发布计划另定）；版本号 `versionName/versionCode` 规范统一。
- **HarmonyOS**：hvigor 多目标/多环境（或 `buildProfile` 配置）；DevEco 签名（证书/Profile 走 AGC 与 CI 安全存储）；上传 AppGallery Connect 内测/正式；兼容 API 与设备覆盖在发布说明列明。
- **CI 公共步骤（建议）**：依赖安装与锁文件校验 → 格式化/静态检查（SwiftLint/ktlint/detekt/hvigor）→ 单元/组件测试（覆盖率报告）→ 契约校验（`check_openapi.py` 等门禁）→ 三端构建 → 签名与内测上传；失败保留日志/截图 EVD。
- **发布回滚**：功能开关中心关闭入口最快；服务端保持旧版 API 兼容（只增不破）；不做短时间强制升级；回滚按发布/热修流程（REL-001 待建）。
- **当前事实**：三端工程、CI、签名、测试环境均不存在；本 §14 是目标流程，不是已执行能力。

## 15. 后续待办与边界（需主控/各 agent 协同）

| 事项 | 说明 | 责任/动作 |
|---|---|---|
| CR 登记 | 本版为 MAJOR 变更（1.0.0→2.0.0），CR 由主控在 `CR-REG-001` 登记并关联用户 2026-12-23 决策；本文件不改 CR-REG | 主控 |
| CLAR 写回 | CLAR-001 已在 CLAR-REG 修订为三端原生；新增 CLAR-018（三端技术栈/ADR-013 v2）、CLAR-019（B4/B5/B6/B7/C2/C3 批量决策） | 本任务已写 CLAR-REG；主控复核 |
| API 契约 | API-002 2.0.0 仅清 Flutter 措辞、补平台/设备头扩展；155 ops/x-api-id 不变；若需新增字段（年龄、监护人、sensitive token、平台头）由 contract agent 评估并同步 API-INDEX-002 | contract agent |
| 数据 DDL | 8 类 `slx_app_*` 表在 `DATA-001-DDL-002.md` 0.2.0 增补；DATA-002 2.0.0 只引用类目与本地存储映射 | ddl agent |
| REQ/SC/TC/MATRIX | B5 售后 Tab/学生活体、C2 年龄门禁、C3 字段授权等涉及 REQ/SC/TC 与矩阵的变更，由 acceptance agent 走 CR；本文件不改 BDD/TC/MATRIX | acceptance agent |
| B4 设计后审 | 9 个 P0 缺页/缺态先出组件级低保真并直接实现；设计负责人后审，偏差回写 UI/PDD | 设计/前端 |
| 依赖评审 B6 | 三端候选包与版本在工程初始化时评审锁定，补 PIA 第三方清单 | 架构/安全/法务 |
| 第三方 B7 | 适配器 + mock/沙箱先行；生产供应商合同、沙箱、合规与数据出境待法务/DPO | 架构/采购/法务 |
| 工程与 CI | 建 `shanliuxue-app` 三端工程、签名、CI、测试环境与隔离账号（CLAR-015 执行项） | 前端/DevOps |
| README/AGENTS | 文档总入口与根级 AI 指令中 Flutter/双端措辞需主控同步（本任务不改 docs/README、AGENTS.md） | 主控 |
| 其他残留 | DIFF-001、PACKAGE-001、READINESS-002、IDREG-001、PRD-001-app、US-003 等文件仍有 Flutter 历史表述；本任务不修改，建议主控统一安排 CR/读时纠偏 | 主控/各 owner |

## 16. ADR 记录

| ADR | 状态 | 决策 |
|---|---|---|
| ADR-001..012 | 已定（见 SDD-001 §10） | 管理端/共享基线，D-01–D-12，不改 |
| **ADR-013 v1** | 已被 v2 替代（历史保留） | 2026-12-17：Flutter 单代码库 iOS/Android + Dart/Riverpod/go_router/Dio（1.0.0 冻结原文） |
| **ADR-013 v2** | **已确认（2026-12-23，CLAR-001 修订/CLAR-018）** | 三端原生：iOS Swift+UIKit（MVVM-C）；Android Kotlin+Jetpack Compose（单 Activity/Navigation/Hilt/Retrofit）；HarmonyOS ArkTS+ArkUI Stage；共享契约而非代码；建议独立 `shanliuxue-app` 仓库；`/api/app/*` 适配层；消费端 Bearer 会话；第三方适配器+mock（B7）、依赖锁版本（B6）。见 §2.3 |

> 本版冻结的是架构与契约口径；三端工程、依赖、CI、测试与 EVD 仍属未执行项，不得宣称已实现或验收通过。
