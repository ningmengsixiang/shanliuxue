---
project_id: shanliuxue
doc_id: READINESS-003
doc_type: READINESS
spec_version: 0.1.0
status: 草稿
owner: 文档治理
updated_at: 2026-12-22
changelog:
  - 0.1.0 | 2026-12-20 | 用户要求开发前全量补齐：重评当前状态；取代 READINESS-002 旧快照作为入口；仍不可恢复开发
  - 0.1.1 | 2026-12-22 | 后记：I1-03/I1-04 切片落地；新增 TC-087/EVD-002、TC-046/EVD-003 通过（3/194）
---

# 开发前就绪度重评 READINESS-003（当前入口）

> READINESS-002 是 2026-12-17 的历史快照，其分数与计数不再作为当前结论。**当前入口以本文件和 [PRE-DEV-001](PRE-DEV-001.md) 为准。**

## 1. 结论

- 用户 2026-12-20 指示：**暂停开发，先把没有的全部补全，再开发**。
- 当前状态：**文档性缺口已补齐到可评审；仍待用户/法务确认，未恢复开发**。PRE-DEV-001 的 10 项交付已产出；RF-01..19 有裁决，1.2.0 延后项在 RF-ADDENDUM-001。
- 已有实现切片（I1-01 系统参数/预约 SLA、I1-02 角色权限种子、I1-03 数据字典、I1-04 后台账号）保留；其余产品开发不再进行。

## 2. 已具备的事实

- 文档覆盖：165 REQ / 174 SC / 194 TC / 194 行 MATRIX，`check_coverage --stage docs` PASS。
- API-001 v1.1.0：282/282 operation 字段增补指针 + FIELD-MAP + x-required-headers（148 写 operation）；API-002 155 op；OpenAPI 门禁 PASS。
- 数据 DDL 文档：DDL-001（已应用 slx_appointment/sys_role）+ DDL-002（剩余 84 NEW_SLX + 6 EXTEND 草案）；全 95 表映射；尚无完整正式迁移。
- 治理：`scripts/ai-gates/run_all.sh` ALL DOC GATES PASS；CI docs-gates success。
- 已通过验收：TC-089 / EVD-001、TC-087 / EVD-002、TC-046 / EVD-003 共 3 条；191 条未执行（必须开发后实测，不属于前置）。
- 新增前置文档：DDL-REVIEW-001、CLAR-CORRIGENDA-001、DESIGN-TOKEN-DECISION-001、PERMISSION-MAP-001、TEST-DATA-001、PIA-001、DESIGN-TRACE-001、RELEASE-READINESS-001、CONTRACT-GAPS-001。

## 3. 尚未关闭（恢复开发前必须处理）

- PRE-01 RF-03 枚举字典、RF-04 敏感头逐 op、RF-06/12/16/17 等 1.2.0 数据增补。
- 需用户/产品确认：角色码（PRD legacy vs I1-02 seed）、数据范围、权限只读冲突、设计缺页、x-extension 等。
- 需法务/DPO 确认：PIA-001 / 未成年人 / 出境 / 保留期。
- 需架构确认：DDL-REVIEW-001 的 R-01..R-13 以及 F-01/F-02 发现（appointment id 类型/列数文档差）。
- App 工程未建、191 TC/EVD、性能实测、正式 DB 迁移等，只能开发阶段后补。

## 4. 判定

文档性前置已补齐；按用户「全部补齐后再开发」标准，仍需用户/必要负责人对 RF/DDL/法务确认项签认后才能恢复开发。

## 5. 后记（2026-12-22）

- 用户 2026-12-22 指示「继续」后按 I1 切片推进：I1-03 数据字典（REQ-ADM-076，PR #32–#35，已合并）、I1-04 后台账号（REQ-ADM-074，`feat/i1-04-admin-user`，PR 待评审）。
- 新增通过验收：TC-087 / EVD-002（数据字典维护与停用）、TC-046 / EVD-003（停用账号后原令牌返回 40101 且 session_version 加一）。
- I1 门禁剩余：BDD-ADM-001/002/044 等基础门禁、权限负向（40301）用例、审计留痕、二次验证 / X-Sensitive-Token、前端后台账号页接入（见 `shanliuxue-admin/reports/validation/I1-04-后台账号接口-WIP.md` §5）。
- 本文件 §1–§4 为 2026-12-20 快照结论，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。
