---
project_id: shanliuxue
doc_id: TDD-002
doc_type: TDD
spec_version: 1.0.0
status: 已冻结
owner: 测试
updated_at: 2026-12-17
changelog:
  - 0.1.0 | 2026-12-17 | 新建 App 测试设计：85 SC、TC-104..188、NFR-APP 6 条；技术栈假设见 SDD-002/ADR-013
  - 1.0.0 | 2026-12-17 | 用户回复「继续」确认采纳假设；冻结 1.0.0 基线
---

# 测试设计 TDD-002（App）

> 配套：PRD-001-app、BDD-002-*.feature（SC-090–174）、TC-003-app.md（TC-104–188）、NFR-APP 001..006 与 TC-004。**草稿；App 工程尚未建立（CLAR-001）。**

## 1. 策略

- 风险驱动；核心场景优先；以 SC 为验收真源，TC 定义如何证明；测试与 PRD 保持同一 spec_version。
- 先测：登录/身份、授权与实名、录取率报告、AI 内容安全、支付/订单/积分、汇款凭证、隐私与注销。
- 断言业务状态与用户可见文案，不只断言页面能打开。
- 自动化优先级：Dart 单测 → Widget 测试 → integration_test（真机/模拟器）；对 API 做契约测试。

## 2. 分层（基于 SDD-002 建议的 Flutter 假设）

| 层 | 范围 | 工具 | 通过标准 |
|---|---|---|---|
| 静态 | dart format / flutter analyze | `dart format --set-exit-if-changed .`、`flutter analyze` | 0 error；无 `analysis_options` 降级 |
| 单元 | 状态机、分数/额度/积分算法、表单校验、字典映射 | `flutter test`（纯 Dart） | 核心逻辑有正负用例 |
| Widget | 页面状态（加载/空/错误/禁用）、a11y Semantics、文案 | flutter_test WidgetTester | 关键页面与状态均有测试 |
| Golden | Token/排版/主要组件视觉 | golden_toolkit / flutter test --update-goldens | 设计 token 与截图基线；无未审变化 |
| 契约 | App API-002 与后端返回 | mock server + contract schema | 字段/错误码/认证一致 |
| 集成 E2E | 登录→身份→首页→院校→测试→预约→汇款；社区；商城；AI/翻译 | flutter integration_test / 真机 or Chrome | P0 主流程通过，截图/日志留证 |
| 专项 | 安全、隐私、a11y、性能、离线、弱网 | 人工/自动化混合 | NFR-APP-001..006 |
| 验收 | PO/UAT | 演示 + 证据 | 签认 |

## 3. 矩阵摘要

- 85 条 App BDD 场景（SC-090..174）对应 85 条 TC-104..188；另 NFR-APP 6 条 TC-189..194。
- 必须覆盖的异常态：未登录/游客、未实名、未认证老师、协议未勾选、网络断开、空数据、加载失败、无权限、审批驳回、额度耗尽、积分不足、支付超时、收款账户未配置、AI 总开关关闭、内容审核中/已下架。
- 测试数据全部虚构；禁止真实身份证/银行卡/手机号；测试账号与测试库隔离（TDD-001 §6 同样适用于 App）。

## 4. 通过阈值

- 所有 P0 App SC 100% 通过；核心场景全绿；P1 无新增失败或有 PO 书面接受。
- App 单元/逻辑层覆盖率 ≥70%（首年建议），关键状态机 ≥80%；golden 无未审差异。
- 无 S0/S1/S2；无真实 PII 泄漏；无硬编码密钥；关键路径有可重放 EVD。
- 验收用例不可在实现后补写；若无法执行，必须写明手工步骤与证据要求。

## 5. 环境与证据

- 设备：iOS 13+ / Android 8+（建议值，待确认）；至少一台 iPhone + 一台 Android 全屏机；屏幕 375×812 基准 + 大屏/小屏。
- 后端：测试环境 + `API-002` mock 或联调环境；登录验证码取自测试环境；不连接生产。
- 证据：截图/录屏（敏感信息打码）、`flutter test` 报告、integration_test 日志、EVD 格式（同 TDD-001 §7）。

## 6. 未满足

- App 工程、CI、测试数据与环境尚不存在（CLAR-001/015）；本设计为草稿，未评审；不得据此宣已通过。
