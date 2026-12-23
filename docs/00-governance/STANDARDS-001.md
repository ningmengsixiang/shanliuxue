---
project_id: shanliuxue
doc_id: STANDARDS-001
doc_type: STANDARDS
spec_version: 0.2.0
status: 草稿
owner: 架构/质量
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-17 | 初始草稿：全链路文档基线重建
  - 0.2.0 | 2026-12-23 | 随三端原生决策补 HarmonyOS 无障碍/ArkUI 官方规范与三端平台口径；CLAR-010 Token 真源状态更新为已确认；不新增外部标准结论。
---
# 适用规范表 STANDARDS-001

> 核查日期：2026-12-17。只绑定本项目实际涉及的规范；未核到官方出处的，不进入必遵表。标准以官方现行文本为准。

| 规范名称 | 类型 | 版本 | 适用部分 | 官方出处 | 校验方式 |
|---|---|---|---|---|---|
| WCAG 2.2 | 正式标准 | 2.2（AA 为项目建议目标） | App 不直接宣称；运营管理端 Web 的对比度/键盘/语义/缩放 | https://www.w3.org/TR/WCAG22/ | 设计走查 + axe/人工核对；不得无证据宣称合规 |
| WAI-ARIA / ARIA Authoring Practices | 官方规范 | 以官方最新版为准 | Web 组件语义、键盘 | https://www.w3.org/WAI/ARIA/apg/ | 组件评审、键盘走查 |
| Apple HIG（Accessibility） | 官方规范 | 以官方最新版为准 | iOS 触控热区、动态字体、减少动态 | https://developer.apple.com/design/human-interface-guidelines/accessibility | 设计走查 + 真机/模拟器抽检 |
| Android Accessibility | 官方规范 | 以官方最新版为准 | TalkBack、焦点、字号/对比度；Jetpack Compose 语义节点 | https://developer.android.com/guide/topics/ui/accessibility | 设计走查 + 设备抽检 |
| HarmonyOS 无障碍 / ArkUI 开发规范 | 官方规范 | 以 DevEco/ArkUI 最新版为准 | 鸿蒙无障碍属性、焦点、字号/对比度、Stage 模型与 ArkUI 组件 | https://developer.huawei.com/consumer/cn/doc/harmonyos-guides/accessibility-overview | 设计走查 + 鸿蒙真机/模拟器抽检 |
| OpenAPI Specification | 官方规范 | 3.1.x（目标；现有 3.0.3 legacy 需迁移） | HTTP 接口契约 | https://spec.openapis.org/oas/latest.html | OpenAPI validator / lint；CI 校验 |
| JSON Schema | 官方规范 | 2020-12 | 字段校验、接口 schema | https://json-schema.org/specification | schema 校验器 |
| HTTP Semantics RFC 9110 | 正式标准 | RFC 9110 | 方法、状态码、语义 | https://www.rfc-editor.org/rfc/rfc9110 | 契约评审 + 接口测试 |
| Problem Details RFC 9457 | 正式标准 | RFC 9457 | 错误体（若采用 Problem Details，须与项目 R<T> 统一后再启用） | https://www.rfc-editor.org/rfc/rfc9457 | 契约示例检查 |
| OAuth 2.0 RFC 6749 + OIDC Core 1.0 | 正式标准 | 现行 | 第三方登录/令牌（如后续接入） | https://www.rfc-editor.org/rfc/rfc6749 ；https://openid.net/specs/openid-connect-core-1_0.html | 安全测试 + 契约核对 |
| OWASP ASVS / OWASP Top 10 | 通行约定/官方项目 | 以官方最新版为准 | 认证、会话、输入、权限、加密、敏感数据 | https://owasp.org/www-project-application-security-verification-standard/ ；https://owasp.org/www-project-top-ten/ | 检查表、扫描与安全评审 |
| Conventional Commits | 通行约定 | 1.0.0 | 提交信息 | https://www.conventionalcommits.org/ | commitlint / pre-commit |
| Semantic Versioning | 通行约定 | 2.0.0 | 文档与产品版本 | https://semver.org/ | 版本一致性检查 |
| RFC 2119 / RFC 8174 | 正式标准 | 现行 | 规格措辞 MUST/SHOULD/MAY | https://www.rfc-editor.org/rfc/rfc2119 ；https://www.rfc-editor.org/rfc/rfc8174 | 规格评审 |
| Gherkin（Cucumber） | 官方规范 | 以官方最新版为准 | BDD `.feature` | https://cucumber.io/docs/gherkin/ | Gherkin parser |
| ISO/IEC/IEEE 29148 | 正式标准 | 以现行版为准（需核） | 需求质量与追溯 | https://www.iso.org/standard/72089.html | 需求评审检查表 |
| ISO/IEC 25010 | 正式标准 | 以现行版为准 | 非功能需求分类 | https://www.iso.org/standard/78176.html | NFR 清单对照 |
| ISO/IEC/IEEE 29119 | 正式标准 | 以现行版为准 | 测试过程与文档 | https://www.iso.org/committee/45144.html | 测试设计对照 |
| ISO 8601 | 正式标准 | 现行 | 时间字段、日志 | https://www.iso.org/iso-8601-date-and-time-format.html | 数据格式检查 |
| OpenTelemetry | 官方规范 | 以官方最新版为准 | 指标、日志、追踪（若接入） | https://opentelemetry.io/docs/specs/ | 配置与埋点检查 |
| 个人信息保护法（PIPL） | 法律 | 现行（2021-11-01 施行，后续修正以官方为准） | 收集、告知、存储、出境、删除 | 全国人大官网 http://www.npc.gov.cn/ （现行文本） | 隐私影响评估 + 法务评审；不得无证据宣称合规 |
| GB/T 35273 | 国家标准 | 现行版（以国家标准全文公开系统为准） | 个人信息安全规范 | https://www.samr.gov.cn/ / https://openstd.samr.gov.cn/ | 合规评审清单 |
| GDPR | 法律 | 现行 | 若涉及欧盟用户/数据 | https://eur-lex.europa.eu/eli/reg/2016/679/oj | 隐私影响评估（如适用） |
| 等保 / GB/T 22239 | 国家标准 | 现行（如适用） | 安全建设与定级 | 国家标准全文公开系统 | 定级备案/测评（如适用） |
| Ant Design 指南 | 设计体系 | 5.x（以项目锁定版本为准） | 管理端组件、表单、无障碍语义 | https://ant.design/docs/spec/introduce-cn | 组件与 token 对照 |
| Vben Admin 官方文档 | 设计/工程体系 | 5.7（项目基线） | 管理端应用框架与适配层 | https://doc.vben.pro/ | 代码评审、模板约束检查 |
| 闪留学品牌规范 / 设计规范 / 设计 Token JSON | 项目规范（非外部标准） | 品牌/设计 V1.1、Token v2.0.0（CLAR-010 已确认） | 品牌、视觉、组件、Token；三端原生（iOS/Android/HarmonyOS）资源映射 | 本地 `闪留学品牌规范.md`、`闪留学设计规范.md`、`ShanliuxueDesignSystem/AI_SPEC/design-tokens.json`、`CROSS_PLATFORM_SPEC.md` | 设计走查；唯一机读真源为 design-tokens.json v2.0.0（DESIGN-TOKEN-DECISION-001 0.2.0） |

## 绑定说明

- **Web 界面**：WCAG 2.2 AA 作为建议目标，尚未有审计证据，不得对外声称「符合 WCAG」。
- **原生 App（三端）**：不直接引用 WCAG；iOS 遵循 Apple HIG、Android 遵循 Android Accessibility、HarmonyOS 遵循鸿蒙无障碍/ArkUI 规范。技术栈为 iOS Swift+UIKit、Android Kotlin+Jetpack Compose、HarmonyOS ArkTS+ArkUI（ADR-013 v2，2026-12-23）；未审计不得宣称合规。
- **HTTP API**：目标 OpenAPI 3.1；当前 `admin_spec/openapi_admin_v1.yaml` 是 OpenAPI 3.0.3 种子，未冻结。
- **安全**：OWASP ASVS 的级别与条款须在 SDD 评审时确定；本次只绑定「适用部分」，不编造检测结论。
- **PIPL/GDPR**：仅列适用方向；数据出境与个人信息影响评估在 P1 补齐（GAP-001）。
- 本表不是合规认证报告。
