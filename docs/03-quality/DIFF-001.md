---
project_id: shanliuxue
doc_id: DIFF-001
doc_type: DIFF
spec_version: 0.1.0
status: 草稿
owner: 测试
updated_at: 2026-12-17
changelog:
  - 0.1.0 | 2026-12-17 | 初始 20 条（文档补齐前）
  - 0.1.0 | 2026-12-17 | 文档补齐后重算：文档类 P0 已闭，剩余为执行/实现差距；仍 P0 未清零
---

# 对照缺口清单 DIFF-001（补齐后重算）

- 对照版本：spec 0.1.0（草稿）/ `shanliuxue-admin` HEAD `7431c93` / App 无工程。
- 范围：PRD-001/002、BDD-001/002、MATRIX-001、API-001/002、DATA-001/002、SDD-001/002 vs 实际仓库。
- 生成时间：2026-12-17（补齐轮）

## 已关闭（文档补齐）

- 原缺失：38 REQ 无 BDD、14 BDD 无 feature、51 条只有 TC 缺失、App 无 REQ/BDD/TC、US/TK 仅模块级、API 仍空骨架、95 逻辑表无映射。
- 本轮已全部补到 0.1.0 草稿：165 REQ、174 SC、194 TC、194 MATRIX 行；`check_coverage --stage docs` PASS；API-001/002 通过 OpenAPI 校验；95 表映射 95 行。

## 开放差距（全是执行/实现/确认阶段）

| 条目 | type | id | 严重度 | 证据 | 建议动作 | 负责人 | 状态 |
|---|---|---|---|---|---|---|---|
| DIFF-001-01 | missing-impl | REQ-ADM-001..080 | P0 | `shanliuxue-admin/backend/ruoyi-modules` 无 `ruoyi-shlx-*`；无 `views/shlx` 产品页 | 按 ROADMAP I1–I7 切片实现并补测试 | 技术负责人 | 开放 |
| DIFF-001-02 | missing-impl | REQ-APP-001..085 | P0 | 无 App 工程（Flutter 为 SDD-002 假设）；无任何 App 代码 | 确认 ADR-013 后建 `shanliuxue-app` 工程；按 SC 实现 | 技术负责人/产品 | 开放 |
| DIFF-001-03 | missing-impl | API-001 / API-002 的 437 个 operation 级能力 | P0 | API-001 282 ops / API-002 155 ops 只在契约，无实现 | 按 P0 先实现并做契约测试 | 架构/后端 | 开放 |
| DIFF-001-04 | missing-impl | 执行类：TC-001..194 | P0 | MATRIX 194 行 result=未执行，evd_id=空 | 建测试环境/数据并执行 TC；写 EVD | 测试 | 开放 |
| DIFF-001-05 | missing-spec | API 字段级 request/response、筛选、required headers | P0 | API-001/002 的 request/response 多为 DraftObject/通用包装；x-schema-status=待完善；筛选字段/敏感头未逐接口 | 以 TDD §4 + DATA-001/002 补齐并评审 | 架构/后端 | 开放 |
| DIFF-001-06 | missing-spec | 95 表物理映射确认与可执行 DDL/回滚 | P0 | 映射提案已出（REUSE10+NEW85）无 DDL；7 张 EXTEND 待审；APP-DATA-GAP-01..11 未建模 | 架构确认映射；输出 schema_version DDL、空库/快照演练与回滚 | 架构 | 开放 |
| DIFF-001-07 | missing-spec | 权限码前缀与 sys_menu.perms 落库映射 | P0 | CLAR-017 未决；permission_matrix 35 项未落 sys_menu/sys_role_menu；x-permission 原样用旧前缀 | 统一前缀；生成菜单/角色种子；CI 校验负向用例 | 架构/后端 | 开放 |
| DIFF-001-08 | missing-impl | 产品级自动化测试、gate 脚本、CI | P0 | 无 scripts/ai-gates；无 admin CI 配置；无产品 E2E；仅模板单测 | 按 TDD-001/002 建 L1–L4 与 gate 脚本、CI | 测试/运维 | 开放 |
| DIFF-001-09 | missing-impl | EVD / ACCEPT / 证据链 | P0 | EVD 0 条；ACCEPT-001 仅模板；I0 只有自述报告 | 每次执行写 EVD；验收签 ACCEPT | 测试 | 开放 |
| DIFF-001-10 | mismatch | 旧 TDD V1.1 工程章节与实际模板规范 | P0 | 旧 TDD 仍在库且未标废；SDD-001 已写统一口径；无正式 CR | 对旧 TDD 走 CR 标废旧工程章节（不直接改历史结论） | 架构负责人 | 开放 |
| DIFF-001-11 | missing-spec | App 测试环境/账号/数据与验收方式 | P0 | SDD-002/TDD-002 写了假设；没有工程与种子 | CLAR-015 确认；建 App 测试工程与种子 | 测试/技术 | 开放 |
| DIFF-001-12 | missing-impl | 产品实现/业务基线 CI 门禁 | P0 | GATE 11–G18 未接 CI；自动合并未授权 | 按 SUBMIT-001 建门禁与批准流 | 技术负责人 | 开放 |
| DIFF-001-13 | missing-spec | 设计 Token 仲裁与设计稿缺页 | P1 | CLAR-010 假设 JSON 为真源；GAP-001-19 缺设计稿；PDD 逐页明细缺 | 设计负责人裁决并回写；补关键缺页 | 设计负责人 | 开放 |
| DIFF-001-14 | missing-spec | 权限/角色/审计/敏感字段实现的专项证据 | P1 | S2–S4 专项、9×35 权限、双人复核、留痕尚无执行证据 | 按 NFR TC 与 L5 专项执行取证 | 安全/测试 | 开放 |
| DIFF-001-15 | missing-spec | PIA / 未成年人 / 数据出境 | P1 | 无 PIA 文件；PIPL 仅原则 | 补 PIA 表与法务评审；绑定 NFR-APP-003 | 法务/安全 | 开放 |
| DIFF-001-16 | missing-spec | 测试数据/账号/初始化脚本 | P1 | 无种子/账号/隔离脚本；PRD 有要求但未落地 | 按 TDD-001/002 §6 建测试数据资产 | 测试/运维 | 开放 |
| DIFF-001-17 | missing-impl | 性能基线、监控、联调/发布演练 | P1 | 无性能脚本/监控配置/演练记录 | I1/I7 前补基线脚本、监控与恢复演练 | 运维/测试 | 开放 |
| DIFF-001-18 | missing-spec | 设计稿→REQ/SC 映射、逐页 PDD | P1 | PDD-001 只有核心状态矩阵；GAP-001-27 开放 | 补齐页面映射与详情 | 产品/设计 | 开放 |
| DIFF-001-19 | missing-spec | CLAR 假设确认与最终冻结 | P1 | CLAR-014/016 未决；13 条假设待确认；全部 status=草稿 | 用户评审确认并冻结 1.0.0（或 CR 修订） | 产品负责人 | 开放 |
| DIFF-001-20 | missing-impl | 产品实现、UAT、发布 | P1 | 同 ROADMAP I1–I7；无 UAT/发布记录 | 完成 I1–I7 与 UAT 后再做发布 | 项目负责人 | 开放 |

**结论：P0 未清零（G5 未通过）；文档类缺口的 P0 已清零。当前不得进入验收，不得声称实现存在/已通过。**

## P0 总结（开放条目）

- DIFF-001-01..12 为 P0：实现 0、App 工程 0、API 实现 0、TC 全部未执行、字段级 schema/DDL 待补、权限映射未落、CI/gate 未建、EVD/ACCEPT 空、旧 TDD 未标废（需 CR）、App 测试环境未建。
- 关闭方式：按 ROADMAP I1–I7 实现并通过 TC，补 EVD；不要用文档完成代替实现。
