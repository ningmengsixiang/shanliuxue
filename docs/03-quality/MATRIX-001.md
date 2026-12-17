---
project_id: shanliuxue
doc_id: MATRIX-001
doc_type: MATRIX
spec_version: 1.0.0
status: 已冻结
owner: 测试
updated_at: 2026-12-17
changelog:
  - 0.1.0 | 2026-12-17 | 初建 51 行草稿（未执行）
  - 0.1.0 | 2026-12-17 | 补齐至 194 行：ADM 80 REQ + App 85 REQ 全覆盖，NFR 20 条；仍全部未执行、未冻结
  - 1.0.0 | 2026-12-17 | 用户回复「继续」确认采纳假设；冻结 1.0.0 基线
---

# 验收矩阵 MATRIX-001

> 数据文件：[MATRIX.csv](MATRIX.csv)（13 列，194 行）。**草稿，未冻结**。这是追溯中枢的种子，不是「已验收」。

## 当前状态

| 项 | 值 |
|---|---|
| 当前 spec_version | 0.1.0（草稿） |
| 行数 | 194 = 管理端 BDD 89 + App BDD 85 + 管理端 NFR 14 + App NFR 6 |
| 覆盖 REQ | 165 / 165（REQ-ADM 80 + REQ-APP 85） |
| 覆盖 SC | 174 / 174（SC-001–089 ADM；SC-090–174 App） |
| 覆盖 TC | 194 / 194（TC-001–089 ADM；090–103 ADM NFR；104–188 App；189–194 App NFR） |
| core=是 | 170（管理端 85 + App 85） |
| core=否 | 24（4 条管理端 P1 多场景 + 20 条 NFR 行） |
| result | 全部「未执行」194；无 `evd_id` / `executor` / `executed_at` |
| api_id | 当前空；待 API-001/API-002 契约与 x-api-id 回链 |
| 未覆盖 REQ / NFR | 0 / 0（`check_coverage.py --stage docs` 通过） |
| 证据 | EVD 0 条；ACCEPT 未执行 |

## 列定义（13 列）

`req_id | us_id | sc_id | api_id | tc_id | priority | core | result | evd_id | spec_version | executor | executed_at | failure_reason`

- `req_id`：REQ-ADM-### / REQ-APP-### / NFR-### / NFR-APP-###；`us_id`：REQ 行为 US-101..180 / US-APP-001..085（存在）；NFR 行为空。
- `sc_id`：SC-###（NFR 行为空）；`tc_id`：TC-###；`api_id`：待补（API-001/002 的 x-api-id）。
- `priority`：P0/P1（ADM 取原 traceability/PRD 推断；App 取 PRD §11 优先级）；`core`：REQ 行均「是」，NFR 行「否」。
- `result`：全部「未执行」；通过/失败后须 `evd_id`+`executor`+`executed_at`；失败必填 `failure_reason`。
- 同一 `(req,sc,tc,spec_version)` 唯一；跨版本复验只能新增版本行，不覆盖旧行。

## 校验结果

```bash
python3 docs/03-quality/check_matrix.py docs/03-quality/MATRIX.csv --docs docs --stage draft --version 0.1.0
# 通过：194 行，0 个警告
python3 docs/03-quality/check_matrix.py docs/03-quality/MATRIX.csv --docs docs --stage frozen --version 0.1.0
# 通过：194 行，0 个警告（仅结构；不是验收通过）
python3 docs/03-quality/check_coverage.py --stage docs
# PASS(docs): 165 REQ、20 NFR、174 SC 全覆盖，核心标记/一致性通过
```

- `frozen` 结构通过**不代表可验收**：脚本不查 result 是否真的通过、不查 EVD 内容，也不替代 `check_coverage.py`。
- `check_coverage.py --stage accept` 当前仍会 FAIL（194 行未执行、194 行无 evd、api 未绑定）。这是预期：文档补齐 ≠ 测试执行。

## 追溯链

- 管理端：`BDD-001-*.feature`（SC-001–089）↔ `TC-001-admin.md` / `TC-002-nfr.md` ↔ `PRD-002-admin.md` / `US-002-admin-atomic.md`；旧 51 条仍可追至 `admin_spec/traceability.csv`（legacy）。
- App：`bdd-app/BDD-002-*.feature`（SC-090–174）↔ `TC-003-app.md` / `TC-004-app-nfr.md` ↔ `PRD-001-app.md` / `US-003-app.md`。
- 映射：`docs/00-governance/IDREG-001.md`；API 回链：`docs/02-design/API-INDEX-001.csv`（待子任务产出）。

## 状态流转与后续

1. 评审 194 条 TC 与 core 规则；确认批次：本轮新增为草稿补充。
2. 执行后写 result/evd_id/executor/executed_at；失败写 failure_reason 并引 `DIFF-001-xx`。
3. `DIFF-001` P0=0；核心行全通过；才可由用户确认升版冻结。**当前不满足**。