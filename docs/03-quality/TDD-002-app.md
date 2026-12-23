---
project_id: shanliuxue
doc_id: TDD-002
doc_type: TDD
spec_version: 2.0.0
status: 已冻结
owner: 测试
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-17 | 新建 App 测试设计：85 SC、TC-104..188、NFR-APP 6 条；技术栈假设见 SDD-002/ADR-013
  - 1.0.0 | 2026-12-17 | 用户回复「继续」确认采纳假设；冻结 1.0.0 基线
  - 2.0.0 | 2026-12-23 | 随三端原生决策（ADR-013 v2）重写测试金字塔：iOS XCTest/XCUITest、Android JUnit5+MockK+Turbine+Compose UI Test、HarmonyOS Hypium/ohosTest；新增三端共享契约测试（API-002 JSON schema/错误码）、鸿蒙设备矩阵、适配器 mock/沙箱与三端 CI 步骤；同步 B4/B5/C2/C3 测试要点。TC/BDD/MATRIX 的用例内容变更由 acceptance agent 经 CR 办理，本文件不改用例编号与场景语义。
---

# 测试设计 TDD-002（App · 三端原生）

> 配套：PRD-001-app、BDD-002-*.feature（SC-090–174）、TC-003-app.md（TC-104–188）、NFR-APP 001..006 与 TC-004。
>
> **执行状态**：三端 App 工程、CI、测试环境与隔离数据均未建立（CLAR-015 执行前置）；本文件是冻结的测试设计，**不是已执行报告**，无 EVD、无覆盖率结果。

## 1. 策略

- 风险驱动；核心场景优先；以 SC 为验收真源，TC 定义如何证明；测试与 PRD/SDD 保持同一 spec_version。
- 先测：登录/年龄门禁与身份路由、授权与实名（学生 OCR+人工、老师活体）、录取率报告、AI 内容安全、支付/订单/积分、汇款凭证、隐私/掩码/敏感令牌与注销。
- 断言业务状态与用户可见文案，不只断言页面能打开；三端对同一 SC 的行为、错误码、文案与状态必须一致。
- 自动化优先级：**各端单元/组件测试 → 契约测试 → 端到端 UI 测试（真机/模拟器）**；外部服务一律 mock/沙箱（B7），不得依赖真实第三方数据。
- 三端不共享测试代码，但共享：SC/TC 编号、API-002 契约与 JSON 夹具、错误码/枚举、测试账号与种子口径、EVD 格式。

## 2. 三端测试金字塔

| 层 | iOS（Swift/UIKit） | Android（Kotlin/Compose） | HarmonyOS（ArkTS/ArkUI） | 通过标准 |
|---|---|---|---|---|
| L0 静态/格式 | SwiftLint、SwiftFormat、`xcodebuild` 编译警告治理 | ktlint/detekt、Gradle 依赖分析、`lint` | hvigor 构建 + ArkTS 静态检查（DevEco CodeLinter） | 0 error；规则在工程初始化时锁定并经评审，不得整体降级 |
| L1 单元/领域 | XCTest：校验器、金额/积分/额度、状态机、年龄门禁/监护人判定、错误码映射、缓存键/TTL | JUnit5 + MockK：同口径；协程用 `runTest`，状态流用 Turbine 断言 | Hypium 单元测试（`@ohos/hypium`）：同口径纯逻辑（校验、状态机、映射） | 核心逻辑有正负用例；三端对同一输入/预期一致 |
| L2 组件/UI 状态 | XCTest UI 或快照（按工程选型）：加载/空/错误/无网络/禁用/审核中/已下架/年龄拦截等 | Compose UI Test（`createComposeRule`）+ 状态断言；必要时 Robolectric | ohosTest 组件测试：ArkUI 组件状态、文案、点击 | 关键页面与全部必备状态有测试；不要求逐像素快照，但 token 引用不得硬编码 |
| L3 契约 | 基于 API-002 生成的 DTO/请求校验；mock server（如 WireMock/等价方案） | 同左（Retrofit mock + 契约夹具） | 同左（http mock/夹具） | 字段、类型、枚举、错误码、分页结构、`X-*` 头一致；契约破坏性变更在 CI 拦截 |
| L4 集成/E2E | XCUITest 真机/模拟器：登录→身份→首页→院校→测试→预约→汇款；社区；商城；AI/翻译；老师「我的学生」 | AndroidX Test/Espresso 或 Compose UI Test 驱动的端到端（真机/模拟器） | ohosTest 真机/模拟器：同主流程子集（按鸿蒙能力与适配器可用性） | P0 主流程通过，截图/日志留证；失败保留 EVD |
| L5 专项 | 安全（令牌存储/防截屏/日志脱敏）、隐私（同意前无 SDK 初始化）、a11y、性能/弱网/离线、推送、升级兼容 | 同左 + 厂商通道/多机型 | 同左 + Push Kit/鸿蒙权限与兼容 | 对应 TC-189..194 与 NFR-APP-001..006；未实测不得宣称达标 |
| L6 验收 | PO/UAT + 真实测试环境；证据入 MATRIX/EVD | 同左 | 同左 | 核心 SC 全绿才可验收 |

> 三端 E2E 不必在首版实现完全相同的自动化覆盖：P0 核心路径在 iOS/Android 必须自动化；HarmonyOS 按其工程成熟度先覆盖单元/契约与关键人工验收，自动化范围在执行计划中明确并由测试负责人评审。**不得因此降低 SC 验收要求**——未自动化部分须有可复现手工步骤与 EVD。

## 3. 契约测试（三端共用）

- 真源：`docs/02-design/API-002-app.yaml` 2.0.0（155 ops / 138 paths、`x-api-id` 不变）。
- 共享夹具：从 OpenAPI schema 生成合法/非法请求与响应 JSON（含游标分页、`Money`、时间、错误信封、未知枚举/未知字段）；三端各自校验 DTO 反序列化、默认值与错误映射。
- 必测头：`Authorization: Bearer <token>`、`X-Platform`（`ios`/`android`/`harmonyos`）、`X-App-Version`、`X-Device-Id`、`X-Request-Id`；写操作 `Idempotency-Key`；敏感明文场景（管理端）`X-Sensitive-Token`（C3，App 端不应持有/发送该令牌）。
- 负向：40101/40102 刷新单飞、40301/40302、40401、40901–40903、42210–42217、42901、50201/50401；字段级错误 `details[]` 就地展示。
- CI 门禁：`scripts/ai-gates/check_openapi.py` 必须 PASS；API 契约变更先经 contract agent 改 API-002 与 `API-INDEX-002.csv`，再更新生成代码/夹具。

## 4. 矩阵摘要与新增决策测试点

- 85 条 App BDD 场景（SC-090..174）对应 85 条 TC-104..188；另 NFR-APP 6 条 TC-189..194。TC 正文与 MATRIX 的修改由 acceptance agent 按 CR 办理；本文件只规定三端实现与执行方式。
- 必须覆盖的异常态：未登录/游客、未实名、未认证老师、协议未勾选拦截（高亮+不发请求）、网络断开、空数据、加载失败、无权限、审批驳回与重提、额度耗尽、积分不足、支付超时、收款账户未配置、AI 总开关关闭、内容审核中/已下架、**年龄门禁（<14 拦截；14–18 个性化/营销关闭与敏感动作监护人同意）**、**售后入口不存在且客服可达（B5）**、**学生实名无活体步骤/老师活体成功失败取消（B5）**、**掩码展示与无明文入口（C3）**。
- 测试数据全部虚构；禁止真实身份证/银行卡/手机号；测试账号与测试库隔离；时间用注入时钟（24h 幂等、7 天申诉、30 天翻译、15 分钟支付倒计时、7 天注销冷静期）。

## 5. 覆盖率与质量阈值

- 沿用 1.0.0 草案目标（CLAR-014 确认的是 NFR 阈值；覆盖率为工程目标，评审后锁定）：领域/状态机/校验逻辑行覆盖 ≥80%，整体 ≥70%；P0 场景 100% 通过、核心场景全绿；无 S0/S1/S2 缺陷。
- 覆盖率报告三端分别产出（`xcresult`/JaCoCo 或等价/Hypium 报告），CI 汇总；不得为凑覆盖率写无断言测试。
- 视觉：组件级低保真/设计走查（B4 后审）不要求像素快照全量通过，但 token 引用与关键状态（默认/按压/禁用/加载/空/错误）应有自动化或可复现截图证据。

## 6. 设备矩阵与环境

| 端 | 最低/覆盖 | 建议设备（执行时按实际采购/云测调整） |
|---|---|---|
| iOS | 最低系统版本在 B6 依赖评审锁定（1.0.0 基线建议 iOS 13+，未实测不得宣称达标） | 至少 1 台小屏（375 宽基准）+ 1 台大屏/Pro Max；覆盖深色/动态字号/锁屏与弱网 |
| Android | 最低 API 等级在 B6 锁定（基线建议 Android 8+） | 至少 1 台主流厂商全屏机 + 1 台低端/小屏；覆盖厂商推送通道、刘海/手势导航、不同密度 |
| HarmonyOS | 兼容 API/机型在 DevEco/AGC 与 B6 锁定（Stage 模型） | 至少 1 台鸿蒙真机（或模拟器）验证 `EntryAbility`、`Navigation`、推送与权限；无真机时明确手工/云测计划与缺口 |

- 后端：测试环境 + API-002 mock 或联调环境；登录验证码仅测试环境固定（B7），不连生产；沙箱第三方（短信/一键登录/活体/支付/推送/OSS）。
- 证据：截图/录屏（敏感信息打码）、各端测试报告、CI 日志、EVD（commit、环境、时间、执行人、步骤/命令、预期实际、路径）；失败证据保留，不得写「应该通过」。

## 7. CI 步骤（三端）

1. 安装依赖并校验锁文件（SPM `Package.resolved` / Gradle 版本目录+锁 / ohpm lock）。
2. 格式化与静态检查（SwiftFormat+SwiftLint；ktlint/detekt；hvigor/ArkTS 检查）。
3. 单元/组件测试 + 覆盖率；契约测试（含 `check_openapi.py` 与 API-INDEX 一致性）。
4. 构建 debug 包（三端）；release 构建前扫描：无固定验证码/明文密钥/mock 支付残留。
5. 签名与内测上传（TestFlight / Play 内部测试 / AGC 内测）；产物与构建号留档。
6. 可选：真机云测（截图/崩溃/性能），结果回写 EVD/MATRIX。

## 8. 未满足与边界

- 三端工程、CI、签名、测试环境、隔离数据与鸿蒙真机均未建立；本设计不构成可执行测试或已通过证据。
- B4 九个 P0 缺页/缺态先以组件级低保真实现，设计后审；若后审要求变更，按 CR 改 UI/PDD/实现，不回改已冻结 SC 语义。
- B5/C2/C3 涉及的 REQ/SC/TC 措辞与新接口字段，由 acceptance/contract/DDL agent 经 CR 同步；本文件不替代 TC-003/TC-004/MATRIX 的正式变更。
- 第三方沙箱与厂商 SDK 可用性（尤其鸿蒙活体/支付/一键登录）若无法满足，按 B7 适配器降级并登记风险，不得用假数据宣称端到端通过。
