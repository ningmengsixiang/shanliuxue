---
project_id: shanliuxue
doc_id: APP-TECH-README
doc_type: README
spec_version: 2.0.0
status: 已冻结
owner: 前端/架构
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-17 | 初版技术选型（Flutter 假设）、代码生成与 App 工程脚手架说明
  - 1.0.0 | 2026-12-17 | 随文档基线冻结
  - 2.0.0 | 2026-12-23 | 撤销 Flutter 单代码库假设（ADR-013 v2），改为 iOS Swift+UIKit / Android Kotlin+Compose / HarmonyOS ArkTS+ArkUI Stage 三端原生；重写仓库结构、代码生成、依赖锁与 CI 说明；B6/B7 落位。三端工程尚未创建，本文件是目标约定。
---

# 闪留学 App 三端原生工程说明（APP-TECH-README）

> 本文件是 App 工程的**目标脚手架与协作约定**，不是已存在的工程 README。截至 2026-12-23 三端仓库/工程/CI 尚未初始化（CLAR-015 执行项）。技术选型以 `SDD-002-app.md` 2.0.0 / ADR-013 v2 为准；接口以 `API-002-app.yaml` 2.0.0 为准；设计以 `ShanliuxueDesignSystem` v2.0.0 与 `UI-001.md` 2.0.0 为准。

## 1. 技术栈（2026-12-23 确认）

| 端 | 语言/UI | 架构与导航 | 网络/存储/DI（候选，B6 锁定） |
|---|---|---|---|
| iOS | Swift + UIKit（不主用 SwiftUI） | MVVM + Coordinator；SPM 本地模块 | URLSession/Alamofire；Keychain + GRDB/Core Data；手动组装/候选 DI |
| Android | Kotlin + Jetpack Compose（Material3 + SLX 主题） | 单 Activity + Navigation Compose；MVVM/MVI；Hilt | Retrofit+OkHttp、kotlinx.serialization/Moshi；Room、DataStore、EncryptedSharedPreferences |
| HarmonyOS | ArkTS + ArkUI（Stage 模型，`EntryAbility`） | `Navigation`/`NavPathStack`；ViewModel + 状态装饰器；ohpm/HAR 模块 | `@ohos.net.http` 或评审通过的网络库；HUKS、relationalStore、preferences |

- 三端**不共享业务代码**；共享 OpenAPI 契约、design tokens、错误码/枚举、BDD 与测试数据口径。
- 第三方能力（短信/一键登录/活体/支付/推送/OSS/AI/翻译/OCR/内容安全/客服）一律经适配器接口 + mock/沙箱（B7），详见 SDD-002 §12。
- 依赖版本在 B6 依赖评审中锁定（SPM `Package.resolved`、Gradle version catalog + 锁、ohpm lock），未评审不得新增。

## 2. 建议仓库结构（单仓三目录，待建仓评审确认）

```text
shanliuxue-app/
├── ios/                 # Xcode 工程；Features/*、Core/*、Resources/
├── android/             # Gradle 多模块；app、core/*、feature/*
├── harmonyos/           # hvigor 工程；entry、features/*、common/*
├── contracts/           # 可选：API-002 副本/生成脚本（真源仍在 docs/02-design）
├── design-tokens/       # 可选：design-tokens.json 与三端生成脚本（真源 ShanliuxueDesignSystem）
├── docs/                # 工程内说明（链接到仓库根 docs/）
└── README.md            # 本文件的工程内副本（初始化时落位）
```

- 是否采用 monorepo 或三个独立仓库，由架构评审最终决定；无论哪种，三端目录边界与模块命名保持一致。
- 不与 `shanliuxue-admin/` 混仓；管理端规则见其 `AGENTS.md`。

## 3. 契约与代码生成

1. 接口真源：`docs/02-design/API-002-app.yaml`（2.0.0，155 ops / 138 paths，`x-api-id` 不变）。
2. 三端各自生成或维护 DTO 与 API 接口；生成器/校验脚本在工程初始化时选型并锁定（如 OpenAPI Generator 对应 generator，或手写严格类型 + 契约测试）。
3. CI 执行 `scripts/ai-gates/check_openapi.py` 与 API-INDEX 一致性检查；契约变更由 contract agent 先改 YAML/INDEX，再生成，禁止手改生成产物。
4. 公共请求头：`Authorization`、`X-Platform`、`X-App-Version`、`X-Device-Id`（同意后）、`X-Os-Version`、`X-Request-Id`、写操作 `Idempotency-Key`；详见 `info.x-client-headers`。
5. 错误处理统一映射 `x-error-codes`；未知枚举降级「其他」；不在 UI 直显后端 `msg`。

## 4. 设计系统接入

- 真源：`ShanliuxueDesignSystem/AI_SPEC/design-tokens.json`（`meta.version=2.0.0`）、`components-registry.json`、`CROSS_PLATFORM_SPEC.md`。
- iOS：`Sources/SLX*.swift` 与 `Assets.xcassets`；Android：`Android/components/*.kt` + `colors.xml`/`theme`；HarmonyOS：`HarmonyOS/components/*.ets` + `resources`。
- 页面只允许引用 token 与 `SLX*` 组件；不得硬编码颜色/字号/间距/圆角/阴影。已知缺口（Android shadow、hairline=0.5；iOS pill）在初始化时修正。
- 新增组件先改 `components-registry.json` 与三端实现，再在页面使用；B4 九个 P0 缺页允许组件级低保真先行、设计后审（UI-001 §6）。

## 5. 本地数据与安全

- 令牌：iOS Keychain / Android EncryptedSharedPreferences（Keystore）/ HarmonyOS HUKS；禁止日志、崩溃栈、URL 中出现。
- 缓存：GRDB/Room/relationalStore；`cache_entries`、搜索历史、帖子草稿等按 `scope` 隔离；登出清理（草稿清前提示）。
- 搜索历史与草稿**仅本地**；8 类服务端 `slx_app_*` 表见 `DATA-002-app.md` 2.0.0 与 `DATA-001-DDL-002.md` 0.2.0。
- 实名：学生 OCR+人工（无活体），老师 OCR+学历+活体；敏感字段掩码，App 无明文查看入口（C3）。
- 同意前不初始化第三方 SDK、不采集设备标识、不做个性化推荐；未成年人策略（C2）由服务端下发。

## 6. 构建、签名与 CI（目标）

| 端 | 构建 | 签名/发布 | 测试 |
|---|---|---|---|
| iOS | Xcode Cloud 或 Fastlane；dev/staging/prod 配置 | 自动签名+描述文件（CI 安全存储）；TestFlight | XCTest/XCUITest，覆盖率报告 |
| Android | Gradle flavors + `libs.versions.toml` | keystore 走 CI secret；Play 内测/国内渠道另定 | JUnit5+MockK+Turbine+Compose UI Test |
| HarmonyOS | hvigor/DevEco；多环境配置 | AGC 证书/Profile 与内测 | Hypium/ohosTest |

- 公共 CI：依赖锁校验 → 静态检查 → 单测/覆盖率 → 契约检查 → 构建 → 内测上传；release 扫描固定验证码/明文密钥/mock 支付残留。
- 测试环境：dev 可使用固定验证码与 mock/沙箱；staging 隔离数据；prod 不允许 mock 通道。

## 7. 提交与分支

- 分支与提交遵守 `SUBMIT-001.md`：`<type>(<scope>): <中文摘要> [REQ-APP-###] [SC-###]`；PR 标注 spec_version、覆盖 REQ/SC、证据、影响面/回滚。
- 当前工作分支：`docs/native-3platform-architecture`（文档改造）；工程初始化后的分支策略由建仓评审确定。
- 默认只创建 PR，不自动合并；CR 登记由主控在 CR-REG-001 办理。

## 8. 尚未完成

- 三端工程、仓库、CI、签名、测试环境、隔离账号、真机/鸿蒙设备矩阵均未建立。
- B6 依赖版本清单与许可证/PIA 第三方评审未完成；B7 供应商合同与沙箱未完成。
- 本 README 不代表任何可运行代码或验收通过；证据须按 `TDD-002-app.md` 2.0.0 与 MATRIX/EVD 规范产生。
