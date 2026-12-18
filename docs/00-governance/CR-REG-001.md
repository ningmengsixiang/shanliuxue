---
project_id: shanliuxue
doc_id: CR-REG-001
doc_type: CR
spec_version: 0.1.0
status: 草稿
owner: 文档治理
updated_at: 2026-12-18
changelog:
  - 0.1.0 | 2026-12-17 | 建立变更请求登记册模板；当前无 CR（未冻结，无变更）
  - 0.1.1 | 2026-12-18 | 补登 CR-001、CR-002 待批（此前 CR-001 仅写入说明未入表）
  - 0.1.2 | 2026-12-18 | 用户授权继续完成；CR-001/CR-002 标记已批准；字段级增补文档状态→已批准
---

# 变更请求登记册 CR-REG-001

- `CR-001` 已批准（实现先行）：I1-01 为 SC-089 给 `slx_appointment` 追加 `response_sla_hours`、`response_due_at` 两列。需把实施列回写 DATA-001 并升版。
- `CR-002` 已批准（用户 2026-12-18 授权）：API-001 字段级增补 001–008 已补齐 282/282 operation；API-001 原文仍保留 1.0.0 冻结，正式回写下一版及处理 RF-01..19 另见台账。

| cr_id | 日期 | 提议人 | 从版本 → 到版本 | 类型 | 变更摘要 | 影响（REQ/SC/API/DATA） | 回归范围 | 回滚 | 审批 | 状态 |
|---|---|---|---|---|---|---|---|---|---|---|
| CR-001 | 2026-12-17 | lead/AI | 1.0.0 → 1.1.0（拟） | MINOR（追加字段） | `slx_appointment` 新增 `response_sla_hours`、`response_due_at`，用于提交时固化预约响应 SLA | REQ-ADM-080、SC-089、DATA-001、TC-089 | TC-089 | 删除两列或保留旧 SLA 计算（不回溯） | 用户授权 I1 实施（2026-12-18） | 已批准（实现已落，DATA回写待） |
| CR-002 | 2026-12-18 | lead/AI | 1.0.0 → 1.1.0（拟） | MINOR（字段级细化） | API-001 字段级契约增补 001–008（282/282 operation）；补请求/响应/查询字段、类型、必填与来源 | API-001、SDD-001、API-001-README、API-INDEX-001 | API-001 全 282 op；SC-001/052/053/084 | 删除 API-001-FIELDS-001..008，保留 API-001 1.0.0 原样 | 用户 2026-12-18「继续直到完成，目标是完整的开发文档」授权 | 已批准（增补已批准，原文回写待） |

## CR 模板

```yaml
cr_id: CR-001
date: 2026-12-17
spec_version_from: 1.0.0
spec_version_to: 1.1.0
change_type: MINOR   # MAJOR / MINOR / PATCH
reason: ""
affected: [REQ-..., SC-..., API-..., DATA-...]
impact_analysis: ""
regression_scope: [SC-...]
rollback_plan: ""
approver: ""
status: 待批   # 待批 / 已批准 / 已拒绝 / 已实施
```

## 规则

- 变更前：影响分析 → 用户/负责人批准 → 改文档 + 升版本 + changelog → 更新矩阵（新增版本行，不覆盖历史）→ 实现 → 回归 → 证据。
- 禁止只改代码或只改用例不升版本；不得绕过 CR 修改冻结文档。
- 旧 TDD V1.1 的工程章节标废与 App 栈确认等，若涉及已冻结基线，应立 CR 并引用 CLAR。