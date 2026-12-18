---
project_id: shanliuxue
doc_id: DOC-COMPLETE-001
doc_type: GAP
spec_version: 0.1.0
status: 草稿
owner: 文档治理
updated_at: 2026-12-18
changelog:
  - 0.1.0 | 2026-12-18 | 用户明确「目标是完整的开发文档」：建立文档补齐进度台账与完成标准；API 字段级增补进行中
---

# 完整开发文档补齐台账 DOC-COMPLETE-001

> 目标：把 1.0.0 冻结基线中仍为占位的文档细节补到「可开发、可验证」。本文是工作台账（0.1.0），不修改冻结基线。

## 1. 已满足

- 165 REQ / 174 SC / 194 TC / 194 行 MATRIX 全量覆盖；`check_coverage.py --stage docs` PASS。
- 29 份基线 md + 36 个 feature + OpenAPI 001/002 已冻结 1.0.0；结构、链接、x-api-id、API-INDEX 回链门禁 PASS。
- `docs/03-quality/MATRIX.csv` TC-089 通过，EVD-001 已登记；其余 193 条为执行阶段待办，不属于本轮「补齐文档」的先行条件。

## 2. 仍属文档缺口（本轮关闭对象）

| # | 缺口 | 现状（2026-12-18） | 关闭标准 |
|---|---|---|---|
| 1 | API-001 字段级 request/response/query 字段、必填、类型、枚举 | 282/282 operation 的 `x-schema-status=待完善`；153 个请求体引用 `DraftObject`；887 处占位文案。已写 Auth+Dashboard 9 op 增补（[API-001-FIELDS-001](../02-design/API-001-FIELDS-001.md)） | 全 282 op 有字段级增补（草案，待 CR-002 批准后并入）；`check_api_field_supplements.py` 覆盖 282/282；增补和 API-001 的 x-api-id/path 一致 |
| 2 | 列表筛选/搜索参数、必带请求头（X-Idempotency-Key / X-Sensitive-Token）逐接口化 | 只有 page/pageSize/sortBy/sortOrder 和通用 components 参数，未逐接口绑定 | 字段级增补中逐 op 列出；状态变更类强制幂等键、敏感类强制 sensitive token 的规则可机器检查 |
| 3 | 数据模型可执行 DDL 文档 | DATA-001 1.0.0 写明「无 DDL/未落库」；I1 已落 2 张扩列 + slx_appointment 1 张表（实现先于文档，CR-001 待批） | 逐表 85 个 NEW_SLX 的 DDL 草案/字段约束可审阅；7 个 EXTEND 的 ALTER 有变更记录；不与 1.0.0 原文混淆（通过增补+CR） |
| 4 | 文档内陈旧「0 EVD / 194 未执行」快照 | READINESS-002 / GAP-001 已有 12-18 的后记，但正文仍为 12-17 快照 | 阅读入口注明历史快照；当前数据以 MATRIX 和 DOC-COMPLETE 为准 |

## 3. 明确不是本轮文档补齐的前置

- 193 条未执行 TC 的 EVD、产品功能实现、App 工程、CI 产品测试、PIA/法务确认、设计稿补齐：属于执行/业务依赖，不能用「文档补齐」名义宣称通过。
- 冻结基线原文不改；所有规范变更先登记 CR-REG-001，待批准后升版回写。

## 4. 进度日志

- 2026-12-18：立本台账；完成 Auth+Dashboard 9 op 的字段级契约增补 001；`check_api_field_supplements.py` 报告 9/282；CR-002 待批。
- 2026-12-18：登记 [DATA-001-DDL-001](../02-design/DATA-001-DDL-001.md)，记录已应用 slx_appointment 建表 + sys_role 扩列（仍待 CR-001 回写 DATA-001）；其余 84 张 NEW_SLX 待补。