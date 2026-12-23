# AGENTS.md（闪留学 · 仓库根级 AI 指令）

> 本文件与 `docs/README.md` 是根级入口。进入 `shanliuxue-admin/` 工作时，**还必须遵守 `shanliuxue-admin/AGENTS.md`**（更具体的工程规则）；如两者与新 `docs/` 冲突，按 §0 停止并记 CLAR。

## 0. 当前状态（先看）

- **2026-12-23 变更**：用户已拍板 20 条建议（A1–A8、B2–B7、C1–C6）并确定**移动端三端全部原生**（iOS Swift+UIKit / Android Kotlin+Jetpack Compose / HarmonyOS ArkTS+ArkUI Stage），**撤销 Flutter 假设**。所有基线已按 CR 升版（见 `docs/00-governance/CR-REG-001.md` 的 CR-003..CR-010）。
- **当前基线版本**：
  - App 技术与设计基线 **2.0.0**：SDD-002-app、TDD-002-app、UI-001、PDD-001、APP-TECH-README、DATA-002-app、API-002-app.yaml（138 paths / 155 ops）。
  - API-001 **1.2.0**（209 paths / 283 ops，公开 `GET /auth/code`，非空唯一 `x-permission` 131）；DATA-001 **1.2.0**，DDL-002 **0.2.0**（84 NEW_SLX + 8 `slx_app_*`，已落 base/full SQL + 差值脚本）。
  - PRD-001-app / PRD-002-admin / US-003-app **1.1.0**；BDD-002（21 features）/ TC-003 / TC-004 **2.0.0**；TDD-001 **1.0.1**。
  - PERMISSION-MAP-001 **0.2.0**（9 canonical 角色、131 F 点 / 10 M / 55 C、381 授权、`sys_role.biz_data_scope`）；CONST-001 **1.0.1**；CLAR-REG-001 **0.2.0**（CLAR-018/019）。
- **就绪度**：**开发已获用户授权**（READINESS-003 §0）；**自主验收仍未就绪**——MATRIX 194 行仍为 通过 2 / 未执行 192，三端工程与 `ruoyi-shlx-app` 未建、无 EVD。
- **允许**：按 CR 后的基线继续实现（I1 收尾 A8 OTP + X-Sensitive-Token、A9 审计日志前端页与导出申请/审批/水印骨架、B2 新模块 `ruoyi-shlx-app`、三端原生工程与页面）。**禁止**在补齐执行类缺口（实现、测试、EVD、CI）前宣称验收通过或自主验证通过。
- 冻结后不得直接改基线文档：所有变更走 CR；AI 不得自行升 MAJOR（除非用户明确授权）或绕过 CI 合并。
- 发现冲突或口径不明：停止，登记 `CLAR-REG-001`（CLAR-xxx），给出选项与影响，不自行臆断。
- **合并授权**：用户 2026-12-23 授权——`#36 → #40 → #41` 验证 CI 后合入 main；此后 PR 仍可自主提交，**CI 全绿且证据齐后可自主合并**。

## 1. 必读顺序

1. `docs/README.md` — 文档总索引与权威顺序
2. `docs/00-governance/READINESS-003.md`（当前入口，§0 最新）+ `CR-REG-001.md` + `CLAR-REG-001.md` — 当前状态、已批 CR 与待确认
3. `docs/00-governance/CONST-001.md` — 不可违反的产品约束
4. 与任务相关的：`docs/01-requirements/PRD-001-app.md` / `PRD-002-admin.md` → `docs/03-quality/bdd*/BDD-00*-*.feature` → `docs/03-quality/TC-001-admin.md` / `TC-003-app.md` → `docs/03-quality/MATRIX.csv` → 相关 `docs/02-design/SDD-001.md` / `SDD-002-app.md` / `DATA-001.md` / `DATA-002-app.md` / `API-001.yaml` / `API-002-app.yaml` / `UI-001.md` / `PDD-001.md` / `APP-PACKAGE-MASTER-DESIGN-001.md`
5. 做 App 时：`docs/02-design/SDD-002-app.md` §2（三端原生）、`API-002-app.yaml`（x-client-headers）、`PERMISSION-MAP-001.md`（权限/数据范围）；做管理端时：`shanliuxue-admin/AGENTS.md`、`wiki/`、`.qoder/skills/new-feature/SKILL.md`

## 2. 规格驱动开发规则（最短版）

- **先有 ID 再动手**：任务必须回链 `REQ-ADM-###`（legacy `ADM-Mxx-yy`）/ `REQ-APP-###` 与 `SC-###`；找不到 ID / 版本不一致 / 契约与场景不符 → 停止并提问。
- **上下文包**：开发前至少要有 CONST + 当前版本 PRD + 本任务 SC 全文 + 相关接口片段 + 任务 DoD（US/TK）+（有界面）对应 PDD/UI。逐 REQ 的 US-101–180 / US-APP-001–085 已建（US-002/US-003）。
- **先契约后实现**：先改/确认 API-001/API-002、DATA-001/DATA-002、BDD/TC，再实现；不得先写代码后补测试。
- **不得修改**：`@core` / `@effects` / 上游模板；不得新增未批准依赖/共享包；不得改已冻结的 BDD 场景/证据使其变绿。
- **冲突优先级**：用户确认的冻结基线 > BDD 场景 > API 契约 > DATA schema > SDD > PDD/UI > PRD 正文；只用来定位该改哪份文档，不让 AI 自裁。
- **旧文冲突**：TDD V1.1 的工程/选型章节已按《整体规范》D-01–D-12 失效（参见 SDD-001 §1）。旧 TDD 名称是「技术方案」，`TDD-001` / `TDD-002` 是新的「测试设计」。
- **门禁编号**：本 `docs/README` 的 G1–G7 = 全链路门禁；整体规范 G0–G8 = EG0–EG8；BDD 规范 G1–G12 = BG1–BG12。
- **文档门禁**：改任何文档/API/SQL 后，在 worktree 根运行 `bash scripts/ai-gates/run_all.sh`（需 `PYTHONPATH` 指向含 `pyyaml`、`openapi-spec-validator` 的目录）必须 `ALL DOC GATES PASS`；基线文档 spec_version 允许经 CR 升版（semver，status 仍须 `已冻结`）。

## 3. 验收与提交

- 验收按 `docs/03-quality/MATRIX.csv` 逐条执行：核心场景全绿才可通过；每条通过/失败必须有 `evd_id` + `executor` + `executed_at`；失败证据保留。
- 证据规范见 `TDD-001.md` 与 MATRIX-001：EVD 必须含 commit、环境、时间、执行人、步骤/命令、预期实际、路径；不得伪造。
- 提交按 `SUBMIT-001.md`：`<type>(<scope>): <中文摘要> [REQ-ADM-###] [REQ-APP-###] [SC-###]`，PR 必填 `spec_version`、覆盖 REQ/SC、证据、影响面/回滚。
- **默认只创建 PR，不自动合并**；但用户 2026-12-23 授权：`#36 → #40 → #41` 按序验证 CI 后合入 main，之后 PR CI 全绿且证据齐可自主合并。
- 失败处理：先改规格并升版本（CR）→ 改实现/用例；禁止只改测试变绿；禁止删除失败 SC/证据。
- 不要声称「已通过 / 已验收 / 可自主」除非有可复现证据且 READINESS 已更新。

## 4. 文档 / 版本

- 当前各文档 `spec_version` 见 `docs/README.md`（非统一 1.0.0：App 基线 2.0.0，API-001 1.2.0，DATA-001 1.2.0，PRD 1.1.0，BDD/TC 2.0.0，TDD-001 1.0.1，CONST-001 1.0.1，PERMISSION-MAP-001 0.2.0，CLAR-REG-001 0.2.0）；所有新文档头必须含 `project_id/doc_id/doc_type/spec_version/status/owner/updated_at/changelog`。
- 工作产物（PROFILE/PACKAGE/.../SELFCHECK/DIFF）独立版本，初始 0.1.0，不参与「所有基线文档同版」约束。
- 修改文档须追加 `changelog` 行并更新 `updated_at`；重大变更走 CR（模板见 docs/00-governance/CR-REG-001.md）。
- 原文与副本：根目录原稿是真源，`shanliuxue-admin/docs/` 是重复快照；不要再引用副本。根《闪留学品牌规范.md》《闪留学设计规范.md》已 V1.1，token 以 `design-tokens v2.0.0` / UI-001 2.0.0 为准。

## 5. 文件/目录导航

- 当前文档总入口：`docs/README.md`
- 治理：`docs/00-governance/` ｜ 需求：`docs/01-requirements/` ｜ 设计：`docs/02-design/` ｜ 质量：`docs/03-quality/` ｜ 交付：`docs/04-delivery/` ｜ 资产：`docs/99-assets/`
- 管理端工程：`shanliuxue-admin/`（AGENTS、wiki、skills）；其技术与 UI 规则仍在其 wiki/AGENTS 有效，但选型以 SDD-001 与 D-01–D-12 为准。
- 移动端整体包：`docs/02-design/APP-PACKAGE-MASTER-DESIGN-001.md`（总图与里程碑）→ `SDD-002-app.md`（三端原生详细设计）→ 三端工程目录（见该文档 §2）。
- 校验与报告：`scripts/ai-gates/`（`run_all.sh`、`check_docs_structure.py`、`check_slx_rbac.py`、`check_api_field_supplements.py` 等）；`shanliuxue-admin/reports/validation/`（`I1-06-DDL-002-0.2.0-差值.sql`、`RBAC-biz-data-scope-DDL.sql` 等）。
- 原始规格：`admin_spec/` 为 legacy 种子，`admin_spec/openapi_admin_v1.yaml`、旧 feature 不再作为完整契约真源（被 API-001 / BDD-001 基线替代）。

## 6. 版本记录

| 版本 | 日期 | 说明 |
|---|---|---|
| 0.1.0 | 2026-12-17 | 初次建立仓库根级 AI 指令：入口、当前状态、停止规则、闭环与提交约束 |
| 1.0.0 | 2026-12-17 | 用户「继续」确认冻结；更新状态与规范版本 |
| 2.0.0 | 2026-12-23 | 三端原生 + 20 条拍板回写：基线版本、就绪度（开发放行/验收未就绪）、合并授权、App 入口 |