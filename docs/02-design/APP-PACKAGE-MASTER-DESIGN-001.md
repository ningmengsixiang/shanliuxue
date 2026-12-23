---
project_id: shanliuxue
doc_id: APP-PACKAGE-MASTER-DESIGN-001
doc_type: GAP
spec_version: 0.1.0
status: 草稿
owner: 架构组（AI 起草，待架构 owner / 移动端负责人确认）
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-23 | 初始草稿：移动端整体包总体设计总图。基于 PR #45（三端原生 SDD/TDD/UI/PDD/DATA/API-002 2.0.0），对齐并行 PR #46 API-001 1.2.0、PR #47 RBAC 1.2.0、PR #48 DDL-002 0.2.0/DATA-001 1.2.0、PR #43 验收 2.0.0，并承接 A8/A9/B2/B4/B6/B7/C1–C3 等决策。本文件是跨 Agent 协作的汇总视图，不替代 SDD-002-app 的详细设计；未执行任何实现、测试与 EVD。
---

# 移动端整体包总体设计 APP-PACKAGE-MASTER-DESIGN-001

> **状态：草稿（0.1.0）。** 本文件是「移动端整体包」的**总图与切片协调文档**，不是已冻结基线，也不是验收证据。文中所有「待锁定 / 待评审 / 待合并」项在 CR 与对应 PR 合并前不得视为已实现或已批准。
>
> **与 SDD-002-app 的关系**：`SDD-002-app.md` 2.0.0 是三端原生的详细架构（分层、工程结构、网络、存储、适配器、CI）；本文件只做**跨端、跨后端、跨切片的总体对齐**，凡细节冲突以冻结/最新批准的 SDD、API、DATA、BDD 为准。本文件不修改任何基线文档。
>
> **并行 PR 状态（2026-12-23）**：#45（本图基线）、#43 验收、#46 API-001、#47 RBAC、#48 DDL 均为 **OPEN 未合并**；#44 前端依赖修复**已合并 main**。引用其版本与数字时均标注 PR 号，合并后以 main 实际文件为准。

---

## 1. 目标、范围与边界

### 1.1 目标

为「闪留学」移动端整体包提供一份统一蓝图，使 iOS / Android / HarmonyOS 三端、`ruoyi-shlx-app` 适配层、管理端依赖的权限/审计/导出能力、数据与设计系统、测试验收与发布流水线在同一套契约和切片节奏下推进：

1. **三端全部原生**：iOS = Swift + UIKit；Android = Kotlin + Jetpack Compose（SDD-002 2.0.0 §2.2 已拍板，附与 View 体系对比）；HarmonyOS = ArkTS + ArkUI，Stage 模型。**撤销 Flutter 单代码库假设**（ADR-013 v2，CLAR-001 修订、CLAR-018）。
2. **共享后端契约**：三端统一经 `/api/app/*` 访问；新增独立后端模块 **`ruoyi-shlx-app`**（决策 B2）承载 App 适配层，复用既有领域服务，不复制事实表、不直接跨模块写库。
3. **合规与安全基线可落地**：A8 敏感操作二次验证与短时 `X-Sensitive-Token`、C1 数据保留期、C2 年龄门禁与青少年模式、C3 字段级掩码/敏感令牌/导出审批水印。
4. **可开发、可测试、可验收**：三端工程脚手架与登录闭环优先；9 个 P0 缺页/缺态（B4）以组件级低保真直接实现、设计后审；第三方能力全部适配器化并提供 mock/沙箱（B7）；依赖版本经 B6 评审锁定。
5. **切片化交付**：I1 收尾（A8/A9/B2）→ 三端脚手架与登录 → 核心浏览 → 交互/个人中心/客服 → 交易/考试/AI/支付等复杂域 → 验收与发布，每片有 REQ/SC 覆盖、DoD、产物与证据要求。

### 1.2 总体架构（逻辑视图）

```text
┌──────────────────────────── 移动端三端（全部原生，无共享 UI 代码）────────────────────────────┐
│ iOS Swift+UIKit/MVVM-C  │  Android Kotlin+Jetpack Compose/MVI+单 Activity  │  HarmonyOS ArkTS+ArkUI Stage │
│  统一分层：presentation / domain / data / platform（见 SDD-002 §3.1）                          │
│  公共层：Network(拦截器/单飞刷新/重试) · SecureStorage · Push · Analytics · Adapters · DesignSys │
└───────────────────────────────────┬───────────────────────────────────────────────────────────┘
                                    │ HTTPS；统一头 X-Platform/X-App-Version/X-Device-Id/
                                    │ X-Os-Version/X-Request-Id/Idempotency-Key；Bearer accessToken
                                    │ 路径：服务器 /api + OpenAPI /app/**  ⇒  完整 /api/app/**
                                    ▼
┌────────────────────────  后端（RuoYi-Vue-Plus 多模块，JDK/Spring Boot 以仓库现状为准）────────────────┐
│  ruoyi-admin（启动/鉴权/Filter）                                                                   │
│  └─ ruoyi-modules/ruoyi-shlx-app（B2 新增独立模块；App Controller 适配层 /api/app/**）【待建】      │
│        ├─ App 鉴权/设备/同意/版本配置（bootstrap）                                                 │
│        ├─ 复用 ruoyi-business 等领域 service（院校/专业/案例/讲座/社区/订单/考试/AI/翻译…）        │
│        └─ 敏感操作：/shlx/auth/otp/send|verify → 5min X-Sensitive-Token；无令牌敏感字段 40103       │
│  既有：ruoyi-system（用户/角色/菜单/字典/审计）、ruoyi-business、ruoyi-flowable、ruoyi-job 等       │
└───────────────────────────────────┬───────────────────────────────────────────────────────────┘
                                    │
              MySQL（84 张 NEW_SLX + 8 张 slx_app_*，DDL-002 0.2.0）/ Redis / OSS / 第三方适配器
```

- **契约唯一真源**：App 侧 [API-002-app.yaml](../02-design/API-002-app.yaml) 2.0.0（138 paths / 155 ops / 155 个 `x-api-id`，本版仅清 Flutter 措辞、加客户端头扩展，未增删 operation）；管理端/鉴权侧 [API-001.yaml](../02-design/API-001.yaml) 1.2.0（PR #46，209 paths / 283 ops）。
- **共享的是契约、token、错误码、BDD 口径，不是代码**：不引入 Flutter/RN/KMP 共享 UI（ADR-013 v2）。

### 1.3 范围与不做什么

**在范围内**：

- 三端 App 的页面、交互、本地存储、推送、第三方适配、App 专用后端适配层；
- 与 App 强相关的账号/实名/年龄/同意/隐私、内容浏览与 UGC、收藏关注选校等用户数据、订单与客服入口（售后 Tab 按 B5 删除）；
- 支撑 App 的最小管理端能力：审计日志查询（A9）、导出申请/审批/水印骨架（A9）、RBAC 与数据范围（PR #47）、字典与业务表（PR #48）。

**明确不在本包**：

- **PC 管理端的完整业务实现与运营流程**（归各 ADM 切片；本图只列 App 依赖的后端/权限/审计/导出契约）；
- **飞书（Feishu）等内部协同端、Web 官网/营销页**；
- **商户/老师独立端的完整改造**（老师端在 App 内的页面按 PDD/PRD 范围；独立教师工作台另立包）；
- 生产发布、DBA 生产变更、供应商合同与商务采购（属上线前置，见 §10）；
- 任何未在冻结 PRD/BDD/API 中出现的新功能；新需求走 CR，不在实现期私自扩范围。

---

## 2. 工程结构与模块拆分

### 2.1 三端仓库与目录约定

与 [SDD-002-app.md](../02-design/SDD-002-app.md) 2.0.0 §3 保持一致（详细目录树见该节）。**当前仓库尚未建立三端工程**（截至本稿无 App 代码、无 EVD），下列为目标结构，目录名/仓库归属待 B6 与架构评审最终确认：

```text
shanliuxue-app/
├── ios/            # Swift + UIKit；SPM 本地模块；MVVM-C + Coordinator
├── android/        # Kotlin + Jetpack Compose；Gradle 多模块 + Version Catalog；单 Activity + Navigation；Hilt
├── harmonyos/      # ArkTS + ArkUI Stage；hvigor/ohpm；EntryAbility + Navigation/NavPathStack；HAR 模块
└── docs/           # 本包级工程说明（可与 docs/02-design 双向引用）
```

- 若主控决定三端分仓（`shanliuxue-ios` / `shanliuxue-android` / `shanliuxue-harmony`），目录内分层与模块边界不变；**仓库形态属待锁定项**，需在 B6/工程初始化切片中由架构 owner 拍板并回写 SDD-002 §3。
- 每端统一四层语义：`presentation / domain / data / platform`；依赖方向 `presentation → domain ← data → platform`。
- 每个业务域一个 feature 模块（iOS SPM target / Android Gradle module / HarmonyOS HAR），跨域只经 `core/contracts`（路由、事件、接口）。
- 公共层三端对齐：
  - **Network**：Base URL 与 `/api` 代理；公共头（见 §3.2）；`40102` 单飞刷新；统一错误映射；超时/重试/幂等；请求/响应日志（脱敏）。
  - **SecureStorage**：iOS Keychain、Android EncryptedSharedPreferences/Keystore、HarmonyOS HUKS；本地业务库 GRDB / Room / relationalStore（见 §4.2）。
  - **Push**：APNs / 各厂商通道（华为/小米/OPPO/vivo 等，具体清单待 B7）/ 华为 Push Kit；`slx_app_device_token` 上报与失效。
  - **Analytics/埋点**、**Security**（脱敏、截图防护、root/越狱检测策略待安全评审）、**Adapters**（见 §6）。
  - **DesignSystem**：消费 `ShanliuxueDesignSystem` v2.0.0 token 与组件（见 §5）。

### 2.2 业务模块与页面拆分

沿用 SDD-002 §4 的 **21 个业务模块 / 85 个 App REQ（REQ-APP-001..085）/ 85 个 SC**（精确模块↔REQ 编号表以 SDD-002 §4 与 PR #43 合入后的 BDD-002 2.0.0 为准，本图不新造编号）：

> 启动/账号、首页、院校库、排名、专业、案例、招生项目、名师预约、学分转化、服务方案、讲座、录取率测试、其他测试、搜索、AI 小闪、翻译、圈子、消息、我的、商城（订单/售后）、老师端。

**B4 九个 P0 缺页/缺态（组件级低保真先行 + 直接实现，设计后审）**，清单与 [UI-001.md](../02-design/UI-001.md) 2.0.0 §6、[PDD-001.md](../02-design/PDD-001.md) 2.0.0 §4 一致：

| 编号 | 缺页/缺态 | 处理口径 |
|---|---|---|
| DT-GAP-01 | 我的学生（老师端） | 低保真 + 直接实现；列表掩码与权限按 C3 |
| DT-GAP-04 | 客服入口 | 替代已删除的售后 Tab；接入客服适配器（B7） |
| DT-GAP-06 | 老师实名活体 | 老师保留活体（B5）；学生不做活体 |
| DT-GAP-07 | 协议未勾选 | 注册/登录/敏感动作前置校验与阻断态 |
| DT-GAP-08 | 草稿箱 | 帖子/反馈等草稿仅本地（DATA-002 2.0.0） |
| DT-GAP-09 | 举报理由 | UGC 举报原因单选/多选 + 补充说明 |
| DT-GAP-10 | 注销账号 | 注销流程、冷静期/数据处置提示（C1） |
| DT-GAP-11 | 驳回重提 | 实名/入驻资料驳回原因与重新提交 |
| DT-GAP-13 | 登录异常 | 验证码/风控/账号停用等错误态与重试 |

**B5 口径修正（冻结基线）**：

- **删除 App 售后 Tab**，售后/问题统一走「客服」入口（工单/在线客服/留言）；订单与售后状态仍在「我的-订单」内按既有契约展示，不新增独立售后 Tab。
- **学生实名 = OCR + 人工审核，不做活体**；**老师实名保留活体**。旧稿中「学生活体」文案按冻结 PRD/BDD 修正（验收侧 PR #43 已回写，合并后以其为准）。
- 旧稿与冻结基线冲突的文案，以冻结 PRD/BDD/UI/PDD 为准；本图不保留互相矛盾的双口径。

### 2.3 导航与状态

- 三端统一导航语义：底部 Tab 与 `NavPathStack`/Coordinator 路由表；路由只传 ID 与安全参数，禁止把完整敏感对象序列化进路由（C3）。
- 每屏穷举五态：加载 / 空 / 错误（含 `40101/40102/40301/40103` 映射）/ 离线缓存 / 禁用或未开放（青少年模式、版本不支持）。
- 关键页面路由三端命名映射见 PDD-001 2.0.0 §1.4；本图不重复全表。

---

## 3. 与后端契约的对应（B2 / A8 / 错误码）

### 3.1 分层与路径映射

```text
App 调用：  GET /api/app/universities?...
                  │  （服务器 context-path=/api；OpenAPI 内路径为 /app/universities）
                  ▼
ruoyi-admin 统一 Filter/鉴权（Sa-Token、加密、租户、X-Request-Id）
                  ▼
ruoyi-modules/ruoyi-shlx-app（B2 新增；App 专用 Controller/Service/DTO 适配层）
                  ├─ 只做 App 侧字段裁剪、掩码、分页游标、版本/平台兼容、幂等与 App 权限
                  ├─ 复用 ruoyi-business / ruoyi-system 等领域 service 与 Mapper
                  └─ 不直接操作其他模块私有表、不复制事实表、不绕过审计与数据权限
```

- **B2 决策**：新增**独立 Maven 模块 `ruoyi-shlx-app`** 承载 `/api/app/*` 适配层。注意：[SDD-002-app.md](../02-design/SDD-002-app.md) 2.0.0 §3.1/§15 中仍写「在 ruoyi-admin 单体新增 App controller 包，是否新建模块待架构评审（未定）」；**该「待定」已被 B2 拍板为独立模块**，需架构/后端 owner 在后续 CR 中回写 SDD-002（本 PR 按分工不改 SDD-002）。
- 模块在 Maven 聚合中的具体位置（建议 `ruoyi-modules/ruoyi-shlx-app`，与 `ruoyi-business` 平级）、`artifactId`、是否独立启动/独立数据源，**待后端架构评审锁定**；约束是：App 适配层可独立演进、不把 App DTO 污染管理端契约。
- 管理端接口（`/shlx/**`、`/system/**` 等）与 App 接口（`/api/app/**`）**分离鉴权与权限模型**：App 用户使用 App 登录态（会员/学生/老师），管理端使用 RBAC 角色与 `x-permission`；二者不复用同一套功能权限点。

### 3.2 App 契约规模与公共头（API-002 2.0.0）

[API-002-app.yaml](../02-design/API-002-app.yaml) 2.0.0：**138 paths / 155 operations / 155 个 `x-api-id` 唯一**，`servers=[{url:/api}]`，路径形如 `/app/auth/sms-login`，拼为 `/api/app/auth/sms-login`。接口按域分布（实测前缀，节选）：`/app/me`、`/app/teacher`、`/app/community`、`/app/auth`、`/app/orders`、`/app/universities`、`/app/rate-tests`、`/app/translations`、`/app/appointments`、`/app/messages`、`/app/ai` 等。

公共请求头（`info.x-client-headers`，PR #45 已写入）：

| 头 | 必填 | 说明 |
|---|---|---|
| `Authorization: Bearer <accessToken>` | 登录接口除外 | access token 过期按 `40102` 单飞刷新；不长期存明文。 |
| `X-Platform` | 是 | `ios` / `android` / `harmonyos`；灰度、推送通道、兼容策略，**不作为鉴权依据**。 |
| `X-App-Version` | 是 | 语义化版本+build；服务端 bootstrap 下发最低版本/强制升级。 |
| `X-Device-Id` | 否 | 仅在用户同意隐私政策后采集；不得含手机号/证件号；未同意可不发。 |
| `X-Os-Version` | 否 | 系统版本，兼容与问题定位。 |
| `X-Request-Id` | 是 | 客户端生成 UUID，响应回显，关联日志/EVD。 |
| `Idempotency-Key` | 写操作建议 | 下单/支付/预约/发帖等；建议服务端窗口 24h（最终以服务端配置为准）。 |
| `X-Sensitive-Token` | **App 不持有/不发送** | 仅管理端完整敏感值查看/导出由服务端签发；App 端敏感字段按 C3 掩码或拒绝。 |

> 任务背景中提到的 `X-Client-Id`：**当前 API-002 2.0.0 未定义该头**（客户端标识以 `X-Platform`+`X-Device-Id` 表达）。若后端 A8/风控需要独立 client id，应由 contract agent 在 API-002 下一版经 CR 增补，本图不臆造。

### 3.3 与 API-001 1.2.0（PR #46）的对齐

PR #46（[API-001.yaml](../02-design/API-001.yaml) 1.2.0，**已冻结、PR 未合并**）实测：**209 paths / 283 ops / 283 个唯一 `x-api-id`**。与本包相关的已确认项：

- **图形验证码公开**：`GET /shlx/auth/code`，`x-api-id=API-AUTH-CODE`（无需登录）。
- **敏感操作二次验证（A8）**：
  - `POST /shlx/auth/otp/send`（`API-AUTH-OTP-SEND`）发送验证码；
  - `POST /shlx/auth/otp/verify`（`API-AUTH-OTP-VERIFY`）校验并签发敏感令牌。
  - 决策口径：短信通道抽象、开发环境固定验证码（见 §6）；`verify` 成功后签发 **5 分钟有效**的 `X-Sensitive-Token`（具体 token 形态/存储/吊销以 API-001-FIELDS 与后端实现为准）；敏感查看/导出无有效令牌时返回 **`40103`**，且未授权字段只回掩码。
  - 注意：该 OTP 体系当前挂在管理端 `/shlx/auth`；**App 端是否复用同一套 OTP 端点与令牌、或在 `ruoyi-shlx-app` 内提供 `/api/app/auth/otp/*` 适配，属 B2/A8 落地时需 contract+后端确认的适配问题**。App 侧短信登录本身已有 `/app/auth/sms-codes`、`/app/auth/sms-login`；二者不要混用：登录验证码与敏感操作二次验证是两类凭证。
- **错误码（目标态，后端实现待完成）**：

| 码 | 含义（API-001 1.2.0） | App 处理 |
|---|---|---|
| `40101` | 未登录或令牌无效（无令牌/被吊销/账号停用/被踢） | 清会话、回登录页；区分停用提示。 |
| `40102` | 令牌过期 | 单飞刷新 access token 后重试；刷新失败回登录。 |
| `40301` | 已登录但无权限 | 无权限态/联系客服；不反复重试。 |
| `40103` | 敏感操作缺少有效 `X-Sensitive-Token`（或敏感字段未授权） | 引导二次验证；字段保持掩码；不自行伪造令牌。 |

- **审计表统一为 `sys_oper_log`**：PR #46 明确审计落统一操作日志（含 `request_id`、`permission_code`、`before_json/after_json` 等扩展列，见 DATA-001 1.2.0 / PR #41 后端切片）。App 适配层的敏感操作（导出、敏感查看、注销、实名等）必须带 `X-Request-Id` 与操作上下文，便于留痕。
- **导出权限拆分**：`sys:export:apply`（申请）/ `sys:export:approve`（审批），列表仍用 `sys:export:view`；PR #46 实测唯一非空 `x-permission` 共 **131** 个（1.1.0 为 130，净增 `sys:export:apply`；完整清单见 PR #46 `API-001-README.md` §7.5，合并后以仓库文件为准）。
- **App 不直接使用管理端权限点**：`x-permission`/`@SaCheckPermission` 是管理端 RBAC；App 端鉴权为会员身份 + 资源归属 + 敏感令牌/二次验证。`ruoyi-shlx-app` 不得把管理端权限码当作 App 登录态判断。

### 3.4 鉴权与敏感操作时序（目标）

```text
登录：  验证码/短信/一键登录 → accessToken（+refreshToken）→ 拉取 /app/me、同意状态、配置
普通请求：Authorization + 公共头；40102 → 单飞刷新 → 原请求重试
敏感动作（查看完整手机号/证件、导出、注销、实名提交等）：
        业务要求二次验证 → POST /shlx/auth/otp/send（或 App 适配端点）
        → 用户输入 → otp/verify → 得 5min X-Sensitive-Token
        → 后续敏感请求携带；过期/无效 → 40103 → 重新验证
字段展示：列表/默认视图一律掩码；完整值仅在“超管+对应审核/财务”等授权场景，
        经 X-Sensitive-Token 与留痕返回（C3）；导出需申请+审批+水印，文件 24h 失效（C3/C1）。
```

> 上述时序中 OTP 端点的 App 适配路径、token 签发主体（ruoyi-system 还是 shlx-app）、5 分钟窗口的服务端配置，**待 A8 后端实现与 contract 确认**；文档不声称已实现。

---

## 4. 数据模型与本地存储

### 4.1 八张 App 业务表（DDL-002 0.2.0 / DATA-001 1.2.0，PR #48）

PR #48 已在 `base/full` 增量脚本与差值 SQL（`shanliuxue-admin/reports/validation/I1-06-DDL-002-0.2.0-差值.sql`，合并后路径为准）落 **84 张 NEW_SLX + 8 张 `slx_app_*`**；`DATA-001` 1.2.0 已冻结、`DATA-001-DDL-002` 0.2.0 已冻结。以下列名为差值脚本实测（公共审计列 `create_dept/create_by/create_time/update_by/update_time` 各表均有，下不重复列出）：

| 表 | 用途 | 业务列（不含公共审计列） |
|---|---|---|
| `slx_app_follow` | 关注 | `id, tenant_id, follower_id, target_type, target_id` |
| `slx_app_interaction` | 收藏/点赞等多态互动（`action_type` + `target_type`） | `id, tenant_id, user_id, action_type, target_type, target_id, target_title, target_subtitle, target_cover_file_id` |
| `slx_app_school_choice` | 选校/志愿收藏 | `id, tenant_id, user_id, university_id, tier, sort_no` |
| `slx_app_translation_history` | 翻译历史（C1 保留 30 天，`expire_at` 到期清理） | `id, tenant_id, user_id, source_text, translated_text, source_lang, target_lang, detected_lang, scene, source_type, ocr_file_id, expire_at` |
| `slx_app_lecture_progress` | 讲座播放进度 | `id, tenant_id, user_id, lecture_id, position_seconds, completed, last_played_at` |
| `slx_app_checkin` | 签到 | `id, tenant_id, user_id, checkin_date, consecutive_days, awarded_points` |
| `slx_app_device_token` | 设备推送 token | `id, tenant_id, user_id, platform, push_token, device_id, device_model, app_version, status, last_active_at` |
| `slx_app_consent` | 协议/隐私同意记录（C1，长期可追溯） | `id, tenant_id, user_id, agreement_id, agreement_type, agreement_version, agreement_version_id, consent_status, consented_at, client_ip, user_agent` |

- 另有 `slx_app_user`（App 会员扩展）与 `slx_app_config_version`（配置版本）在差值脚本中创建；它们属于账号/配置域，字段以 DDL-002 0.2.0 与 DATA-001 1.2.0 为准。
- 搜索历史、帖子草稿、未提交表单等**仅本地存储**，不上服务端（DATA-002-app 2.0.0）；翻译历史服务端留存且有 `expire_at`，与本地缓存区分。
- 索引、唯一约束（如 `slx_app_consent` 的 `uk_user_agreement_version`、翻译 `idx_user_create_time`）与多租户 `tenant_id` 以 DDL 为准；本图不复制完整 DDL。
- **字段级敏感模型**：手机号/证件等遵循三列模型（明文不落库、`*_cipher` 加密、`*_hash` 索引、`*_mask` 展示，D-09）；App 端只收掩码或经授权的受控明文。

### 4.2 三端本地存储映射（DATA-002-app 2.0.0）

| 数据类别 | iOS | Android | HarmonyOS |
|---|---|---|---|
| 令牌/密钥/设备标识 | Keychain（`Security`） | EncryptedSharedPreferences + Keystore | HUKS + 加密偏好 |
| 业务缓存/进度/收藏快照 | GRDB（SQLite） | Room + SQLite | relationalStore（`@ohos.data.relationalStore`） |
| 同意状态/设置/草稿 | UserDefaults（敏感项入 Keychain） | DataStore（加密） | preferences（敏感项入 HUKS） |
| 文件/图片缓存 | 沙盒 `Caches` | `cacheDir` | 应用缓存目录 |

- 离线策略：内容快照只读、按 `content_version/app_config_version` 校验；写操作（发帖、签到、预约等）离线队列需幂等键与冲突处理，**本期可先做只读离线 + 弱网重试，写队列是否上线按切片评估**（避免过度设计，待 B 决策）。
- 本地库迁移：三端均需版本化 migration；升级失败降级为清缓存并提示（不删除已登录凭证）。

### 4.3 保留期、年龄与隐私（C1/C2/C3）

- **C1 保留期（DATA-001 1.2.0 已批准）**：验证码 **2 分钟**、翻译历史 **30 天**、AI 会话 **180 天**、操作日志 **18 个月**、财务记录 **≥5 年**、导出文件 **24 小时**、备份 **30 天**；同意记录长期留存。清理任务（定时作业）与到期处理由后端/运维实现，本图只引用口径。
- **C2 年龄门禁**：
  - **≥14 岁**可注册使用；**<14 不开放**；
  - **14–18 岁默认关闭个性化推荐与营销推送**，敏感动作（支付、实名、公开 UGC 等，具体清单以法务/PRD 为准）需**监护人同意**；
  - 年龄采集、监护人同意凭证、未成年人模式开关与服务端校验的字段/接口，由 contract/DDL 侧经 CR 增补（当前 API-002 2.0.0 未新增年龄字段，**不得在客户端伪造**）。
- **C3 字段级可见**：列表/普通视图掩码（如手机号 `138****0000`，具体掩码规则以字段契约为准）；完整值仅超管 + 对应审核/财务等授权角色，且需 `X-Sensitive-Token`（A8）+ `sys_oper_log` 留痕；导出需申请-审批、水印、24h 失效。App 不持有 `X-Sensitive-Token`，也不提供绕过掩码的入口。
- **B5 实名**：学生 OCR + 人工（无活体）、老师活体；OCR/活体适配器与审核状态机见 §6 与 PDD/TC。

---

## 5. 设计体系落地

- 唯一 token 真源：`ShanliuxueDesignSystem/AI_SPEC/design-tokens.json` **v2.0.0**（`meta.version=2.0.0`）；组件注册表 17 个组件；[UI-001.md](../02-design/UI-001.md) 2.0.0 与 `CROSS_PLATFORM_SPEC.md` §4 给出三端资源落地。
- 三端映射（实现细节以设计系统仓库与 UI-001 为准）：

| Token 类别 | iOS | Android | HarmonyOS |
|---|---|---|---|
| 颜色 | `SLXColor` 常量 + `Assets.xcassets` 颜色集 | Material3 `ColorScheme` + 自定义 `SLX*` 主题 + `res/values/colors.xml` | `$r('app.color.*')` 资源 + `SLXColor` 常量/主题 |
| 字号/字重 | `UIFont`/`SLXFont` 常量（注意动态字体与无障碍） | `Typography`/`TextStyle` | `$r('app.float.*')`/`fontSize` 资源 |
| 间距/圆角/阴影 | 常量（如 `SLXSpacing`） | `Dimension`/`Dp` 常量、`Shape` | `$r('app.float.*')` |
| 组件 | UIKit 封装 `SLXButton/SLXCard/...` | Compose `SLX*` Composable（Material3 为底） | ArkUI `@Component` 封装 + 资源引用 |

- **组件负责人分工（建议，待主控/设计 owner 确认）**：设计侧维护 token 与组件规范/低保真（B4 九页）；三端各设组件落地 owner，保证同名组件三端行为一致；PR 中不得绕过 token 硬编码色值/字号（CI 静态检查可后续加规则，B6 切片）。
- 无障碍：字号缩放、对比度、最小点击区域、焦点/读屏（iOS VoiceOver、Android TalkBack、HarmonyOS 屏幕朗读）；STANDARDS-001 0.2.0 已补鸿蒙无障碍口径。
- 根《闪留学设计规范.md》V1.1 已声明：与 token v2.0.0 冲突的旧数值（spacing/radius/阴影等）废止，以 JSON + UI-001 2.0.0 为准；旧稿逐处替换随设计后审完成。

---

## 6. 第三方适配器与 Mock/沙箱矩阵（B7）

所有外部能力经**可替换适配器接口**接入，业务层只依赖接口；开发/测试环境默认 mock 或沙箱，生产前置条件（合同、资质、密钥、合规评估）未完成不得硬编码真实密钥或默认走生产。适配器清单与 SDD-002 §12 一致，下表为总体视图：

| 能力 | 适配器接口（建议） | 开发/测试 mock 与开关 | 沙箱/生产前置 |
|---|---|---|---|
| 短信（登录/OTP） | `SmsSender` | 开发环境固定验证码/日志输出（TEST-DATA D-TD-08：验证码默认开启，仅允许本机启动参数临时关闭并恢复）；不真实群发 | 短信签名/模板审核、通道合同、频控与成本；A8 二次验证 |
| 一键登录 | `OneTapAuth`（运营商） | mock 返回固定手机号（合成号段 `199000000xx`，D-TD-07） | 运营商认证资质、包名/Bundle ID/签名绑定 |
| 活体（仅老师） | `LivenessProvider` | mock 通过/驳回/超时三态；学生不接活体（B5） | 人脸核验供应商合同、个人信息保护评估、留存策略 |
| 支付（订单/积分等） | `PaymentGateway`（下单/回调/查单/退款） | 沙箱支付 + 固定回调；幂等键与重复回调测试 | 商户号、签约、支付合规与财务对账（I5）；金额十进制字符串 |
| 推送 | `PushProvider`（APNs/厂商/Huawei Push Kit） | 本地日志/模拟 token；设备 token 上报 mock | 各平台开发者账号、证书/密钥、厂商通道资质 |
| 对象存储 OSS | `ObjectStorage`（上传/签名 URL） | 本地 MinIO/桩存储；私有桶+签名 URL | 云账号、Bucket 策略、KMS、水印与访问日志 |
| AI（小闪/内容生成） | `AiChatProvider` | 录制响应/固定回复；成本与超时 mock | 模型合同/备案/内容安全、成本告警（I6） |
| 翻译 | `TranslateProvider` | 固定译文/离线词典；历史 30 天清理 | 翻译服务合同、语种合规、数据出境评估（如涉及） |
| OCR（学生实名） | `OcrProvider` | 样例图片+固定识别结果；人工审核队列 mock | OCR 资质、证件信息加密与最小化、人工审核 SLA |
| 内容安全（文本/图片） | `ContentSafetyProvider` | 本地词库/固定风险标签 | 审核服务资质、误杀申诉与人工复核闭环 |
| 客服（替代售后 Tab，B5） | `CustomerServiceProvider`（工单/IM/留言） | 本地工单桩/固定话术；跳转客服页（DT-GAP-04） | 客服 SaaS 合同、坐席/工单 SLA、会话留存与隐私 |

- 适配器实现放在各端 `platform/adapters` 与后端对应 module；**密钥只在服务端/CI Secret**，禁止入库或进客户端包。
- 每个适配器至少有：接口契约、mock 开关、沙箱配置、失败降级（如推送失败不影响主流程、AI 不可用回固定引导）、切换说明。

---

## 7. 依赖、构建与流水线（B6）

### 7.1 依赖策略（不臆造版本）

- 三端版本统一由各自版本目录管理：iOS SPM `Package.resolved` / `Package.swift`；Android `gradle/libs.versions.toml`；HarmonyOS `oh-package.json5` + `oh-package-lock.json5`。
- **具体版本号在 B6 依赖评审中锁定**：候选类别如下（仅列用途，不代表已选定/已验证）：
  - iOS：网络（URLSession 为主，Alamofire 候选）、数据库 GRDB、Keychain、日志、图片加载、推送/厂商 SDK、支付/一键登录/活体/OCR 等厂商 SDK。
  - Android：Kotlin、Jetpack Compose BOM/Material3、Navigation、Hilt、Retrofit/OkHttp、Room、DataStore、Coil、厂商推送、支付/认证 SDK。
  - HarmonyOS：ArkUI/ArkTS 基础能力、http、relationalStore、push kit、支付/认证/OCR 等 ohpm 包。
  - 后端：`ruoyi-shlx-app` 复用的 Spring Boot/MyBatis/Sa-Token/Redis 等版本跟随 RuoYi-Vue-Plus 基线；**不新增未批准依赖**（AGENTS 约束）。
- 锁定原则：最低支持系统版本、编译 SDK、混淆/体积、许可证（尤其 GPL/AGPL 类）、安全公告（依赖审计）、鸿蒙兼容性、国内厂商 SDK 合规；评审结果回填 SDD-002 §13 与 B6 记录。**本稿不写死任何未经核实的版本号**。
- 前端仓库已在 PR #44 修复依赖审计：pnpm overrides `axios→1.21.0`、`es-toolkit→1.53.1`、`domutils→4.1.0`，并带 `patches/domutils@4.1.0.patch`（已合 main）。App 三端与后端的依赖审计在各自 CI 中接入。

### 7.2 CI 与发布

- 现有 GitHub Actions（`.github/workflows/`）：
  - `code-quality.yml`：`backend-compile-unit-tests`、`frontend-typecheck-unit-tests`、`dependency-review`（PR #44 相关）；
  - `codeql.yml`：代码扫描；
  - `docs-gates.yml`：文档门禁（`run_all.sh`）。
- **待新增/扩展（切片实现，非本 PR）**：
  - iOS：Xcode Cloud 或 Fastlane + 签名/证书/TestFlight；构建、单元测试、UI 测试、覆盖率、依赖扫描。
  - Android：Gradle 构建、Lint、单元/Compose UI 测试、签名、内部测试轨道/Play 发布。
  - HarmonyOS：hvigor 构建、ohosTest、签名与 AGC 发布；DevEco 命令行环境。
  - 后端：`ruoyi-shlx-app` 编译、单测、契约测试（OpenAPI diff/校验）、API 字段补充检查、迁移/幂等脚本验证。
- 契约门禁：API-002/API-001 变更必须通过 `check_openapi.py`、`check_api_field_supplements.py`、API-INDEX 一致性；operation/x-api-id 数量变化需经 contract agent 与 CR。
- 分支与 PR：默认只建 PR、**不自动合并**（SUBMIT-001）；CI 全绿、门禁通过、EVD 齐备且评审批准后方可合并；提交信息按 `type(scope): 中文摘要 [REQ-APP-###] [SC-###]`。

---

## 8. 测试与验收

### 8.1 测试金字塔（详见 TDD-002-app 2.0.0）

| 层 | iOS | Android | HarmonyOS |
|---|---|---|---|
| 单元/领域 | XCTest（ViewModel/Repository/校验/掩码/状态机） | JUnit 5 + MockK + Turbine（StateFlow） | Hypium（`@ohos/hypium`） |
| UI/组件 | XCUITest | Compose UI Test / Robolectric 候选 | ohosTest/ArkUI 测试（能力随 DevEco 版本，待锁定） |
| 契约/集成 | 共用 API-002 schema/JSON kit；mock 服务；错误码与头校验 | 同左 | 同左 |
| 端到端/真机 | 真机矩阵（机型/系统版本待 B6/设备采购锁定） | 同左 | 华为真机 + 厂商通道验证（待锁定） |

- 覆盖率目标、阈值与门禁口径以 TDD-002-app 2.0.0 为准；**当前无任何 App 测试执行与 EVD**，不得宣称通过。

### 8.2 BDD / TC / MATRIX / EVD

- PR #43（**OPEN**）：`PRD-001-app` 1.1.0、`US-003-app` 1.1.0、BDD 场景升 2.0.0（任务口径：**21 个 feature / 85 个 SC**）、`TC-003-app`、`TC-004-app-nfr` 升 2.0.0；合并后以仓库实际 feature 数与 SC tag 为准（本分支基线门禁为 36 feature/174 SC，属合并前旧态）。
- MATRIX：当前 194 行（本 PR 分支实测：未执行 192、通过 2，与基线一致）；验收 agent 负责按 PR #43 结果更新状态、`evd_id/executor/executed_at`，**本图不修改 MATRIX**。
- EVD：每条通过/失败必须有可复现证据（commit、环境、时间、执行人、步骤/命令、预期/实际、路径），规范见 [TDD-001.md](../03-quality/TDD-001.md) 1.0.1 与 MATRIX-001；**无 EVD 不得标记通过，不得删除失败 SC/证据**。
- 测试数据（TEST-DATA-001，D-TD-01..11）：专用库 `shanliuxue_admin_test`（并行 runner 用 `_<runner>` 后缀）、主租户 `000000`、边界租户 `900001`（不进 base/full）、合成手机号 `199000000xx` 段、`@example.invalid` 邮箱、本地 QA 口令 `admin123`（BCrypt，仅本地）、验证码默认开启（仅本机临时关闭并恢复）、初始数据为 base+QA 种子（**不导 full 演示数据**）、可逆开关快照/恢复、整库重建清理；D-TD-11 明确**本轮未执行 DDL/seed/登录/TC**，MATRIX 不得改为通过。
- 真机/云测矩阵：iOS 机型与系统、Android 机型/厂商通道、HarmonyOS 机型与 API 版本均**待锁定**（依赖 B6 与设备资源）；至少覆盖各端最低支持版本、弱网、深色/大字体、推送到达与权限拒绝。

---

## 9. 里程碑与切片计划

> 以下为**建议切片**，用于多 Agent 并行与依赖编排；具体排期、人力与日期由主控/项目管理确认。每片的精确 REQ/SC 编号以 SDD-002 §4 与 BDD-002 2.0.0 为准；本图不新造 REQ/SC 号。当前 ROADMAP-001 的 I1–I7 为管理端主线路径，App 切片与 I1 收尾并行，不改变管理端里程碑定义。

### 切片 0：I1 收尾（后端/管理端合规底座，App 强依赖）

| 项 | 内容 | 依赖/来源 | DoD（建议） | 验收方式 |
|---|---|---|---|---|
| A8 二次验证 | OTP 发送/校验、5min `X-Sensitive-Token`、无令牌 `40103`、短信抽象与固定码 | PR #46 API-001 1.2.0；后端实现（未完成） | 接口+服务层+负向用例；token 过期/错误/重放被拒；审计落 `sys_oper_log` | 契约测试+TC/EVD；MATRIX 对应行 |
| A9-审计前端页 | 操作日志查询页（含 request_id/前后值/权限） | PR #41（feat/i1-05-audit-log，OPEN）后端；PR #46 字段 | 列表/筛选/详情/权限控制可用；无权限不可见 | 前端单测+E2E/截图 EVD |
| A9-导出骨架 | 导出申请/审批/水印/24h 失效骨架；`sys:export:apply/approve/view` | PR #46 权限拆分；PR #47 131 F/381 授权；后端审批流 | 申请-审批-下载全链路；水印与过期生效；越权拒绝 | 契约+审批流 EVD |
| B2 App 适配层脚手架 | 新建 `ruoyi-shlx-app` 模块；统一 `/api/app` 路由、鉴权/租户/异常/日志；首个只读端点（建议 bootstrap/配置或验证码） | B2 决策；SDD-002 回写 | 模块可构建、启动、契约校验通过；首个端点有测试 | 后端单测/契约测试/EVD |

> 并行：RBAC/DDL 已在 PR #47/#48 提供 9 角色、131 权限点、`biz_data_scope`、84+8 表与 RF-03 字典；合并与部署到测试环境后，App 登录/权限/数据切片才能联调。

### 切片 1：三端脚手架 + 登录闭环

- 范围：三端工程初始化（目录/网络/安全存储/设计系统接入/路由壳）、短信验证码登录、密码登录、一键登录适配器（mock）、token 刷新、设备 token 上报、隐私同意与年龄门禁前置（C2）、版本升级提示。
- REQ/SC：账号/登录/启动域（REQ-APP 对应段，精确映射见 SDD-002 §4）；BDD-002 登录/注册/同意相关 SC。
- DoD：三端均可构建运行；登录/刷新/登出/`40101/40102` 处理有 EVD；mock 适配器可切换；同意记录落 `slx_app_consent`；无真实密钥入库。
- 依赖：B2 首个端点与 `/app/auth/*`、PR #43 验收用例、测试环境与 D-TD 数据。

### 切片 2：核心浏览与内容

- 范围：首页/搜索/大学/专业/排名/案例/讲座/资讯列表与详情、内容快照与版本、空/错/离线态、图片/视频基础能力；B4 中与浏览相关的缺态（如搜索无结果、加载失败）。
- DoD：三端列表/详情一致；分页游标、缓存、降级与埋点可用；契约测试通过；对应 BDD SC 有 EVD。
- 依赖：内容发布/快照接口（I3 管理端）、OSS 与 CDN。

### 切片 3：个人中心、互动、客服与 P0 缺页

- 范围：我的、收藏/点赞（`slx_app_interaction`）、关注（`slx_app_follow`）、选校（`slx_app_school_choice`）、翻译历史（`slx_app_translation_history`）、讲座进度（`slx_app_lecture_progress`）、签到（`slx_app_checkin`）、消息、订单入口；**客服替代售后 Tab（B5/DT-GAP-04）**；B4 九缺页（含「我的学生」DT-GAP-01、协议未勾选 DT-GAP-07、草稿箱 DT-GAP-08、举报 DT-GAP-09、注销 DT-GAP-10、驳回重提 DT-GAP-11、登录异常 DT-GAP-13；老师活体 DT-GAP-06）。
- DoD：掩码与权限符合 C3；学生无活体、老师有活体；注销/同意/保留期行为可验证；低保真经设计后审（可先实现）；EVD 齐。
- 依赖：客服/活体/OCR 适配器 mock→沙箱；订单/老师域接口；PR #43 TC。

### 切片 4：交易、考试、AI/翻译与复杂域

- 范围：订单/支付/退款（售后走客服）、预约、录取率测试/其他测试、AI 小闪、翻译（含 OCR）、社区 UGC 与内容安全；支付/推送/AI/翻译/内容安全从 mock 切沙箱。
- DoD：金额恒等式、幂等、回调与对账（财务口径）；UGC 审核/举报/申诉；AI 降级与成本；三端契约与真机 EVD。
- 依赖：I4/I5/I6 管理端能力、财务/法务评审、供应商沙箱与合同。

### 切片 5：验收、灰度与发布

- 范围：MATRIX 全量执行与 EVD、真机矩阵与性能/弱网/无障碍、隐私合规/安全扫描、灰度与上架材料（应用市场资质、隐私清单、SDK 目录）、上线检查单（CLN）。
- DoD：核心场景全绿且证据齐；遗留风险有书面豁免；发布包可复现构建；回滚方案与监控/告警就绪。
- 依赖：I1–I6 完成、生产 DBA 变更与备份、法务/安全签字、CLN 清理完成。

> 切片顺序可按业务价值与依赖调整，但 **B2 适配层、A8 敏感令牌、C1/C2/C3 合规能力不得晚于依赖它们的业务切片**；B4 缺页允许在设计后审的前提下与切片 1–3 并行实现。

---

## 10. 风险、未决项与上线门禁

### 10.1 主要风险与未决项

| 编号/主题 | 内容 | 状态/责任 |
|---|---|---|
| A8 实现 | OTP 二次验证、5min token、40103、短信通道与固定码；App 侧端点形态待确认 | 后端+contract；PR #46 契约已冻结，实现未完成 |
| A9 前端 | 审计日志页、导出申请/审批/水印骨架依赖 PR #41 与导出权限（PR #46/#47） | 管理端前端；进行中/待合并 |
| B2 模块 | `ruoyi-shlx-app` 独立模块位置、是否独立启动/数据源、与 `ruoyi-admin` 边界；SDD-002 §3/§15 待回写 | 架构/后端；本图已记录决策，SDD 回写待 CR |
| B4 设计 | 9 个 P0 缺页仅组件级低保真，设计后审可能产生返工；设计资源与排期待确认 | 设计+三端；先实现后审 |
| B6 依赖 | 三端+后端依赖版本、许可证、鸿蒙兼容、厂商 SDK 合规均未锁定 | 架构/安全；待评审 |
| B7 供应商 | 短信/一键登录/活体/支付/推送/OSS/AI/翻译/OCR/内容安全/客服的合同、资质、沙箱、密钥未齐 | 商务/法务/安全；上线硬前置 |
| C1 保留期 | 清理任务、导出 24h、备份 30 天、财务 ≥5 年等需调度与运维落地；同意记录长期留存 | 后端/DBA/运维 |
| C2 年龄/监护人 | 年龄字段、监护人同意、14–18 推荐/营销关闭与敏感动作拦截的接口/字段/法务文本未定；当前 API-002 无新增字段 | contract+法务+产品；PIA-001 0.2.0 法务未确认 |
| C3 敏感访问 | 掩码规则、`X-Sensitive-Token` 签发/吊销/限流、导出审批水印与留痕；App 不持令牌 | 后端+安全+contract；待实现 |
| Q-TD-02 | 角色权限变更测试数据存在前提冲突（TEST-DATA-001 §9：content_operator 改权限与基线/缓存口径） | 测试/验收；执行前需按 CR 结论收敛 |
| PM-OPEN-05 | `user:status:review` 在 API 无挂点（API-USER-STATUS-UPDATE 仅 `user:status`），永久封禁复核缺端点/权限；PR #47 已标注 | 产品/架构；新增端点或并入现有流程，待决策 |
| 并行 PR 合并 | #43/#45/#46/#47/#48 尚未合并；本图引用的版本/数字以合并后 main 为准；若 CR 结论变化需回改 | 主控/各 agent |
| 无 EVD | 当前无三端代码、无测试执行、无生产验证；MATRIX 仍为未执行/少量通过 | 全体；不得宣称验收通过 |
| 真机与上架 | 鸿蒙真机/厂商通道、应用市场资质、隐私清单、上架审核周期未知 | 移动端/运维/商务 |

### 10.2 上线前模板清理门禁（CLN-01..09，来自 RELEASE-READINESS-001）

生产发布前需确认以下 RuoYi 模板演示数据/菜单/账号清理或书面豁免（完整表见 [RELEASE-READINESS-001.md](../04-delivery/RELEASE-READINESS-001.md)）：

- **CLN-01** 测试菜单子树（根 `5` + `1500–1511` + `1520–1536`，30 行，路径含 `demo/*`）；
- **CLN-02** 采购管理演示子树（`2060`、`2061`、`2063–2067` 等 7 行及 full 演示单据）；
- **CLN-03** `PLUS官网` 外链菜单（`menu_id=4`）；
- **CLN-04** 模板角色 `role_id 3–11`（9 个，勿与 SHLX 101–108 混淆）；
- **CLN-05** 模板演示账号 `user_id 2–9`，且 `admin` 必须更换 `admin123` 演示口令；
- **CLN-06** 模板部门 `sys_dept 101–109`；
- **CLN-07** 模板岗位/用户岗位；
- **CLN-08** 模板租户 `sys_tenant id=2 / 100001`；
- **CLN-09** 模板公告 `sys_notice 1、2`。
- 另见 **CLN-12**：系统/流程模板菜单（根 `1/2/3/6`、`2001/2022` 等）不得与演示数据一并误删，是否生产开放需安全评审。

### 10.3 决策与澄清指针

- **CLAR-018**：三端原生 + Android Compose 拍板；**CLAR-019**：B4/B5/B6/B7/C2/C3 批量决策；CLAR-001 已修订为三端原生、ADR-013 v2。见 [CLAR-REG-001.md](../00-governance/CLAR-REG-001.md) 0.2.0。
- **A8/A9/B2** 与 **C1–C6**：用户 2026-12-23 批准口径（C1 数据侧、C2 年龄、C3 敏感、B2 模块、B4–B7 等）；CR 登记由主控在 CR-REG-001 办理，本文件不替代 CR。
- **Q-TD-02 / PM-OPEN-05**：见 [TEST-DATA-001.md](../04-delivery/TEST-DATA-001.md) 与 PERMISSION-MAP-001 0.2.0。
- 法务/PIA：[PIA-001.md](../00-governance/PIA-001.md) 0.2.0 仍为草稿，法务确认与 DPA/监护人同意文案未完成。

---

## 11. 附录：文档索引与版本基线

| 文档 | 版本/状态（本分支） | 作用 |
|---|---|---|
| [SDD-002-app.md](../02-design/SDD-002-app.md) | 2.0.0 / 已冻结（PR #45） | 三端详细架构、工程结构、适配器、依赖与 CI（B2 模块位置待回写） |
| [TDD-002-app.md](../03-quality/TDD-002-app.md) | 2.0.0 / 已冻结（PR #45） | 三端测试金字塔、契约测试、设备矩阵 |
| [UI-001.md](../02-design/UI-001.md) | 2.0.0 / 已冻结（PR #45） | 三端组件映射、B4/B5/C2/C3 交互 |
| [PDD-001.md](../02-design/PDD-001.md) | 2.0.0 / 已冻结（PR #45） | 页面/三端路由映射、缺页清单 |
| [DATA-002-app.md](../02-design/DATA-002-app.md) | 2.0.0（schema 0.2.0）/ 已冻结（PR #45） | 本地存储、8 表引用、C1/C2/C3/B5 |
| [API-002-app.yaml](../02-design/API-002-app.yaml) | 2.0.0 / 已冻结（PR #45） | App 契约：138 paths/155 ops、客户端头 |
| [APP-TECH-README.md](../02-design/APP-TECH-README.md) | 2.0.0 / 已冻结（PR #45） | 工程脚手架与代码生成说明 |
| [DESIGN-TOKEN-DECISION-001.md](../02-design/DESIGN-TOKEN-DECISION-001.md) | 0.2.0 / 草稿 | token 唯一真源与 Flutter 生成路径撤销 |
| [CLAR-REG-001.md](../00-governance/CLAR-REG-001.md) | 0.2.0 / 工作文档 | CLAR-001 修订、CLAR-018/019 |
| [CLAR-CORRIGENDA-001.md](../00-governance/CLAR-CORRIGENDA-001.md) | 0.2.0 / 工作文档 | Flutter 旧断言废止与覆盖表 |
| [CONST-001.md](../00-governance/CONST-001.md) | 1.0.1 / 已冻结（PR #45） | R-03/R-08 等约束最小补充 |
| [PIA-001.md](../00-governance/PIA-001.md) | 0.2.0 / 草稿 | 隐私影响评估回填（法务待确认） |
| [STANDARDS-001.md](../00-governance/STANDARDS-001.md) | 0.2.0 / 工作文档 | 无障碍与三端标准 |
| [API-001.yaml](../02-design/API-001.yaml) | 本分支为 1.1.0；**PR #46 升 1.2.0（209/283、OTP/错误码/审计/131 权限）** | 管理端与鉴权契约 |
| [API-001-README.md](../02-design/API-001-README.md) | PR #46 新增 §7.5 131 码清单 | 权限与导出拆分说明 |
| [PERMISSION-MAP-001.md](../00-governance/PERMISSION-MAP-001.md) | 本分支 0.1.0；**PR #47 升 0.2.0**（9 角色/131 F/381 授权/biz_data_scope） | RBAC 权威映射 |
| [DATA-001.md](../02-design/DATA-001.md) | **PR #48 升 1.2.0 / 已冻结**（C1 保留期、8 表、RF-03） | 数据模型与保留规则 |
| [DATA-001-DDL-002.md](../02-design/DATA-001-DDL-002.md) | **PR #48 升 0.2.0 / 已冻结**（84 NEW_SLX+8 slx_app_*） | 物理 DDL 与幂等脚本 |
| `shanliuxue-admin/reports/validation/I1-06-DDL-002-0.2.0-差值.sql` | PR #48 新增（合并后存在） | 84+8 表差值脚本（本稿以代码路径引用，非链接） |
| [PRD-001-app.md](../01-requirements/PRD-001-app.md) | **PR #43 升 1.1.0** | App 需求基线 |
| [TDD-001.md](../03-quality/TDD-001.md) | **PR #43 升 1.0.1**（D-TD-01..11） | 测试设计与固定数据 |
| BDD-002（`docs/03-quality/bdd/`）、[TC-003-app.md](../03-quality/TC-003-app.md)、[TC-004-app-nfr.md](../03-quality/TC-004-app-nfr.md)、MATRIX.csv | **PR #43 升 2.0.0**（任务口径 21 feature/85 SC；TC 2.0.0） | 验收场景与用例 |
| [ROADMAP-001.md](../00-governance/ROADMAP-001.md) | 当前 I1–I7 里程碑 | 管理端主线路线 |
| [RELEASE-READINESS-001.md](../04-delivery/RELEASE-READINESS-001.md) | 当前版本 | CLN-01..09/12 上线清理 |
| [TEST-DATA-001.md](../04-delivery/TEST-DATA-001.md) | D-TD-01..11 | 测试环境与数据 |
| [ShanliuxueDesignSystem/](../../ShanliuxueDesignSystem/README.md) | token v2.0.0、17 组件、三端资源 | 设计系统真源 |

> 本文件未改 `docs/README.md`、`AGENTS.md`、IDREG、CR-REG、PRD、BDD/TC/MATRIX、API-001、DATA-001/DDL。建议主控在合并本图时统一完成：README 索引与 IDREG 登记、SDD-002 B2 模块回写、PR #43/#46/#47/#48 合并后的版本数字复核。
