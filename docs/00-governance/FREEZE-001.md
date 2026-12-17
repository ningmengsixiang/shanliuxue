---
project_id: shanliuxue
doc_id: FREEZE-001
doc_type: FREEZE
spec_version: 1.0.0
status: 已冻结
owner: 文档治理
updated_at: 2026-12-17
changelog:
  - 1.0.0 | 2026-12-17 | 首次冻结：用户回复「继续」确认采纳假设；基线升 1.0.0
---

# 基线冻结记录 FREEZE-001

- **冻结日期**：2026-12-17
- **确认方式**：用户在本会话上一轮提示「是否接受这些文档假设并正式冻结 1.0.0」后回复「继续」；据此视为确认采纳本轮假设并冻结。
- **冻结版本**：`spec_version: 1.0.0`（文档基线；执行/证据仍是另一阶段，未通过验收）。
- **冻结范围**：29 份基线 md（见下）：CONST、PRD-001/002、US-001/002/003、SDD-001/002、DATA-001/002、UI-001、PDD-001、TC-001..004、TDD-001/002、MATRIX-001、SUBMIT/ACCEPT/REL/OPS-001、ROADMAP/RISK/ASSETS-001，及 3 个辅助 README；36 个 `.feature`（status 已冻结）；API-001/002（x-status: 已冻结）；MATRIX.csv 的 spec_version=1.0.0。
- **假设确认**：CLAR-REG-001 的 17 条全部按上一轮建议确认（13 条原假设 + CLAR-014 阈值按原文含建议值、CLAR-016 管理员名单作为上线前业务方前置项）。
- **文档边界**：冻结的是文档基线，不表示实现/测试/验收已通过：`check_coverage.py --stage accept` 仍 FAIL（194 行未执行、0 EVD）；DIFF-001 的 20 条执行差距仍开放。
- **冻结后的变更**：只能走 `CR-REG-001`（先批准，再升版本/改矩阵）；不得直接改冻结文档。
- **下一步**：按 ROADMAP-001 进入 I1（基础设施与权限）；以 US-002 的小切片任务为输入，按 SUBMIT/验收门禁执行。

## 1. 冻结的基线文档（doc_id）

CONST-001, PRD-001, PRD-002, US-001, US-002, US-003, SDD-001, SDD-002, DATA-001, DATA-002, UI-001, PDD-001, TC-001, TC-002, TC-003, TC-004, TDD-001, TDD-002, MATRIX-001, SUBMIT-001, ACCEPT-001, REL-001, OPS-001, ROADMAP-001, RISK-001, ASSETS-001, API-001-README, DATA-001-README, APP-TECH-README；API-001.yaml、API-002-app.yaml；BDD-001/BDD-002 的全部 36 个 feature 文件。

## 2. 未随冻结的工作产物（仍 0.1.0 草稿）

PROFILE-001、PACKAGE-001、STANDARDS-001、INV-001、GAP-001、MIG-001、IDREG-001、READINESS-001、READINESS-002、SELFCHECK-001、DIFF-001、CLAR-REG-001（登记册）、CR-REG-001。它们独立版本、持续更新。

## 3. 冻结后的校验

- `check_matrix.py --stage frozen --docs docs --version 1.0.0` → 应通过 194 行（结构）。
- `check_coverage.py --stage docs` → PASS；`--stage accept` → 仍 FAIL（未执行/无 EVD）。
- 冻结不等于可自主：READINESS-002 15.0/20；仍低于 16 的试点阈值。
