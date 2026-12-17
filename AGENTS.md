# AGENTS.md（闪留学 · 仓库根级 AI 指令）

> 本文件与 `docs/README.md` 是根级入口。进入 `shanliuxue-admin/` 工作时，**还必须遵守 `shanliuxue-admin/AGENTS.md`**（更具体的工程规则）；如两者与新 `docs/` 冲突，按 §0 停止并记 CLAR。

## 0. 当前状态（先看）

- 文档体系版本：**`1.0.0` 已冻结**（用户 2026-12-17 回复「继续」确认；见 `docs/00-governance/FREEZE-001.md`）。165 REQ / 174 SC / 194 TC / 194 行 MATRIX 文档已齐（`check_coverage.py --stage docs` PASS）；`--stage accept` FAIL（194 未执行、0 EVD）。工作产物仍 0.1.0 草稿。
- 就绪度：**文档 1.0.0 已冻结，可开始 I1 实现；自主验证仍未就绪**（READINESS-002 15.0/20；无实现、无 EVD、无 CI）。
- **允许**：文档 1.0.0 冻结后按 ROADMAP 开始 I1 实现（先补 CI/测试环境/数据）。**禁止**在补齐执行类缺口（实现、测试、EVD、CI）前宣称验收通过或自主验证通过。
- 冻结后不得直接改基线文档：所有变更走 CR；AI 不得自行升 MAJOR 或开始自动合并。
- 发现冲突或口径不明：停止，登记 `CLAR-REG-001`（CLAR-xxx），给出选项与影响，不自行臆断。

## 1. 必读顺序

1. `docs/README.md` — 文档总索引与权威顺序
2. `docs/00-governance/READINESS-002.md`（当前复评）+ GAP-001 + CLAR-REG-001 — 当前阻断与待确认
3. `docs/00-governance/CONST-001.md` — 不可违反的产品约束
4. 与任务相关的：`docs/01-requirements/PRD-001-app.md` / `PRD-002-admin.md` → `docs/03-quality/bdd*/BDD-00*-*.feature` → `docs/03-quality/TC-001-admin.md` / `TC-003-app.md` → `docs/03-quality/MATRIX.csv` → 相关 `docs/02-design/SDD-001.md` / `SDD-002-app.md` / `DATA-001.md` / `DATA-002-app.md` / `API-001.yaml` / `API-002-app.yaml` / `UI-001.md` / `PDD-001.md`
5. `shanliuxue-admin/AGENTS.md`、`wiki/`、`.qoder/skills/new-feature/SKILL.md`（做管理端时）

## 2. 规格驱动开发规则（最短版）

- **先有 ID 再动手**：任务必须回链 `REQ-ADM-###`（legacy `ADM-Mxx-yy`）与 `SC-###`；找不到 ID / 版本不一致 / 契约与场景不符 → 停止并提问。
- **上下文包**：开发前至少要有 CONST + 冻结 PRD + 本任务 SC 全文 + 相关接口片段 + 任务 DoD（US/TK）+（有界面）对应 PDD/UI。逐 REQ 的 US-101–180 / US-APP-001–085 已建（US-002/US-003）；1.0.0 已冻结，可按切片派发。
- **先契约后实现**：先改/确认 API-001/API-002、DATA-001/DATA-002、BDD/TC，再实现；不得先写代码后补测试。
- **不得修改**：`@core` / `@effects` / 上游模板；不得新增未批准依赖/共享包；不得改已冻结的 BDD 场景/证据使其变绿。
- **冲突优先级**：用户确认的冻结基线 > BDD 场景 > API 契约 > DATA schema > SDD > PDD/UI > PRD 正文；只用来定位该改哪份文档，不让 AI 自裁。
- **旧文冲突**：TDD V1.1 的工程/选型章节已按《整体规范》D-01–D-12 失效（参见 SDD-001 §1）。旧 TDD 名称是「技术方案」，`TDD-001` / `TDD-002` 是新的「测试设计」。
- **门禁编号**：本 `docs/README` 的 G1–G7 = 全链路门禁；整体规范 G0–G8 = EG0–EG8；BDD 规范 G1–G12 = BG1–BG12（见 docs/README §4）。

## 3. 验收与提交

- 验收按 `docs/03-quality/MATRIX.csv` 逐条执行：核心场景全绿才可通过；每条通过/失败必须有 `evd_id` + `executor` + `executed_at`；失败证据保留。
- 证据规范见 `TDD-001.md` 与 MATRIX-001：EVD 必须含 commit、环境、时间、执行人、步骤/命令、预期实际、路径；不得伪造。
- 提交按 `SUBMIT-001.md`：`<type>(<scope>): <中文摘要> [REQ-ADM-###] [ADM-Mxx-yy]`，PR 必填 `spec_version`、覆盖 REQ/SC、证据、影响面/回滚。
- **默认只创建 PR，不自动合并**；`SUBMIT-001` 没有赋予任何当前自动合并授权。
- 失败处理：先改规格并升版本（CR）→ 改实现/用例；禁止只改测试变绿；禁止删除失败 SC/证据。
- 不要声称「已通过 / 已验收 / 可自主」除非有可复现证据且 READINESS 已更新。

## 4. 文档 / 版本

- 当前 `spec_version: 1.0.0`（基线已冻结）；所有新文档头必须含 `project_id/doc_id/doc_type/spec_version/status/owner/updated_at/changelog`。
- 工作产物（PROFILE/PACKAGE/.../SELFCHECK/DIFF）独立版本，初始 0.1.0，不参与「所有基线文档同版」约束。
- 修改文档须追加 `changelog` 行并更新 `updated_at`；重大变更走 CR（模板见 docs/00-governance/CR-REG-001.md）。
- 原文与副本：根目录原稿是真源，`shanliuxue-admin/docs/` 是重复快照；不要再引用副本。

## 5. 文件/目录导航

- 当前文档总入口：`docs/README.md`
- 治理：`docs/00-governance/` ｜ 需求：`docs/01-requirements/` ｜ 设计：`docs/02-design/` ｜ 质量：`docs/03-quality/` ｜ 交付：`docs/04-delivery/` ｜ 资产：`docs/99-assets/`
- 管理端工程：`shanliuxue-admin/`（AGENTS、wiki、skills）；其技术与 UI 规则仍在其 wiki/AGENTS 有效，但选型以 SDD-001 与 D-01–D-12 为准。
- 原始规格：`admin_spec/` 为 legacy 种子，`admin_spec/openapi_admin_v1.yaml`、旧 feature 不再作为完整契约真源（被 API-001 / BDD-001 的 1.0.0 冻结基线替代）。

## 6. 版本记录

| 版本 | 日期 | 说明 |
|---|---|---|
| 0.1.0 | 2026-12-17 | 初次建立仓库根级 AI 指令：入口、当前状态、停止规则、闭环与提交约束 |
| 1.0.0 | 2026-12-17 | 用户「继续」确认冻结；更新状态与规范版本 |