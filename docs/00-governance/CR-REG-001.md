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
---

# 变更请求登记册 CR-REG-001

- `CR-001` 待批：I1-01 实现为 SC-089 给 `slx_appointment` 追加 `response_sla_hours`、`response_due_at` 两列（1.0.0 基线 DATA-001 尚无该字段）；需批准后回写 DATA-001 并升版。实现先行，尚未改冻结文档。

| cr_id | 日期 | 提议人 | 从版本 → 到版本 | 类型 | 变更摘要 | 影响（REQ/SC/API/DATA） | 回归范围 | 回滚 | 审批 | 状态 |
|---|---|---|---|---|---|---|---|---|---|---|
| — | — | — | — | — | 暂无 | — | — | — | — | — |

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