# 闪留学（shanliuxue）文档体系总入口

- **project_id**：`shanliuxue` ｜ **上游仓库**：https://github.com/ningmengsixiang/shanliuxue ｜ **main 初始提交**：`65e579c`
- **当前文档基线版本**：`1.0.0`（**已冻结**，2026-12-17；冻结记录 [FREEZE-001](00-governance/FREEZE-001.md)）
- **版本记录**：0.1.0｜2026-12-17｜建立文档体系并补齐覆盖；**1.0.0｜2026-12-17｜用户回复「继续」确认假设并冻结**
- **当前结论**：**文档基线 1.0.0 已冻结（`check_coverage.py --stage docs` PASS）；AI 自主开发/验证仍未放行（15.0/20，无实现、无 EVD）** → 先读 [READINESS-002](00-governance/READINESS-002.md)；初评见 [READINESS-001](00-governance/READINESS-001.md)
- **状态**：用户 2026-12-17 回复「继续」确认冻结；现在可以按 ROADMAP 开始 I1 的实现（仍不得宣称验收通过/自动合并）。

## 1. 先看哪几份

| 顺序 | 文档 | 为什么看 |
|---|---|---|
| 1 | [`../AGENTS.md`](../AGENTS.md) | 仓库级 AI 强制约定（入口与停止规则） |
| 2 | [READINESS-002](00-governance/READINESS-002.md) | 补齐后复评：文档全覆盖、剩余阻断、评分 15.0/20 |
| 3 | [CONST-001](00-governance/CONST-001.md) | 不可违反的红线、质量底线、非目标 |
| 4 | [GAP-001](00-governance/GAP-001.md) / [CLAR-REG-001](00-governance/CLAR-REG-001.md) | 缺口复评（文档类已闭）与 17 条澄清（假设/未决） |
| 5 | [INV-001](00-governance/INV-001.md) / [PACKAGE-001](00-governance/PACKAGE-001.md) / [MIG-001](00-governance/MIG-001.md) | 存量盘点、文档包、迁移路线 |

## 2. 全量索引（新体系）

### 00-governance（治理与工作产物）

| 文档 | 类型 | 作用摘要 | 状态 |
|---|---|---|---|
| [PROFILE-001](00-governance/PROFILE-001.md) | 画像 | 目标/用户/架构/红线/阶段 | 草稿 |
| [PACKAGE-001](00-governance/PACKAGE-001.md) | 清单 | 23 类文档级别、实际产出、缺口说明 | 草稿 |
| [STANDARDS-001](00-governance/STANDARDS-001.md) | 规范 | 适用标准、官方出处、校验方式 | 草稿 |
| [INV-001](00-governance/INV-001.md) | 盘点 | 642 文档类文件 +2 skill +160 图；版本谱系/重复/冲突（含 GitHub 远端记录） | 草稿 |
| [GAP-001](00-governance/GAP-001.md) | 差距 | 30 条初评及复评状态（文档类已闭；执行类未闭） | 草稿 |
| [MIG-001](00-governance/MIG-001.md) | 迁移 | 旧→新映射，M0–M5 | 草稿 |
| [IDREG-001](00-governance/IDREG-001.md) | 编号 | REQ-ADM/APP、SC/TC 001–174、NFR、US/TK、API 的映射 | 草稿 |
| [READINESS-001](00-governance/READINESS-001.md) | 初评 | 补齐前 6.0/20（历史） | 草稿 |
| [READINESS-002](00-governance/READINESS-002.md) | 复评 | 补齐后 15.0/20；文档覆盖已齐；仍不可放行 | 草稿 |
| [CONST-001](00-governance/CONST-001.md) | 约束 | 产品约束、红线、质量底线、非目标 | 已冻结 |
| [CLAR-REG-001](00-governance/CLAR-REG-001.md) | 澄清 | 17 条全部已确认（用户 2026-12-17） | 草稿 |
| [FREEZE-001](00-governance/FREEZE-001.md) | 冻结 | 1.0.0 冻结记录、范围、确认 | 已冻结 |
| [ROADMAP-001](00-governance/ROADMAP-001.md) | 路线图 | D0 + I1–I7 的入场/出场条件 | 已冻结 |
| [RISK-001](00-governance/RISK-001.md) | 风险 | 20 条风险与缓解/责任人 | 已冻结 |
| [ASSETS-001](00-governance/ASSETS-001.md) | 资产 | 设计系统/规范/模板/skill/证据资产 | 已冻结 |
| [SELFCHECK-001](00-governance/SELFCHECK-001.md) | 自检 | 初检 + 补齐复检（文档条件通过;L3 未通过） | 草稿 |
| [CR-REG-001](00-governance/CR-REG-001.md) | 变更 | 变更请求模板与空登记册 | 草稿 |

### 01-requirements（需求）

| 文档 | 内容 | 状态 |
|---|---|---|
| [PRD-001-app.md](01-requirements/PRD-001-app.md) | App REQ-APP-001..085 + NFR-APP-001..006（85 条，21 模块） | 已冻结 |
| [PRD-002-admin.md](01-requirements/PRD-002-admin.md) | 管理端 REQ-ADM-001..080 全表 + NFR-001..014 | 已冻结 |
| [US-001-admin.md](01-requirements/US-001-admin.md) | 15 个模块级 Epic（保留历史，不再作矩阵 us_id） | 已冻结 |
| [US-002-admin-atomic.md](01-requirements/US-002-admin-atomic.md) | US/TK-101..180：逐 REQ 故事与候选任务（80 条） | 已冻结 |
| [US-003-app.md](01-requirements/US-003-app.md) | US-APP/TK-APP-001..085：85 条 App 故事与任务 | 已冻结 |

### 02-design（设计）

| 文档 | 内容 | 状态 |
|---|---|---|
| [SDD-001.md](02-design/SDD-001.md) | 管理端 + 共享领域基线（D-01–D-12 / ADR-001–012） | 已冻结 |
| [SDD-002-app.md](02-design/SDD-002-app.md) | App 架构（ADR-013：Flutter 假设）；模块/状态/安全/降级/测试 | 已冻结 |
| [DATA-001.md](02-design/DATA-001.md) + [DATA-001-mapping.csv](02-design/DATA-001-mapping.csv) | 95 逻辑表 → 物理表映射、建模约定、迁移/回滚（无 DDL） | 已冻结 |
| [DATA-001-README.md](02-design/DATA-001-README.md) | 映射读法/校验/存疑 | 已冻结 |
| [DATA-002-app.md](02-design/DATA-002-app.md) | App 数据对象、与 95 表关系、缓存、PII、缺表 | 已冻结 |
| [API-001.yaml](02-design/API-001.yaml) | 管理端 OpenAPI 3.1：208 paths / 282 ops / 282 x-api-id（字段级 schema 待补） | 已冻结 |
| [API-001-README.md](02-design/API-001-README.md) + [API-INDEX-001.csv](02-design/API-INDEX-001.csv) | API-001 覆盖/假设 + 89 SC api_id 映射 | 已冻结 |
| [API-002-app.yaml](02-design/API-002-app.yaml) | App OpenAPI 3.1：138 paths / 155 ops / 155 x-api-id | 已冻结 |
| [API-INDEX-002.csv](02-design/API-INDEX-002.csv) + [APP-TECH-README.md](02-design/APP-TECH-README.md) | App 85 SC 主映射 + App 技术说明 | 已冻结 |
| [UI-001.md](02-design/UI-001.md) | App + Web 设计规范统一入口、Token 冲突登记 | 已冻结 |
| [PDD-001.md](02-design/PDD-001.md) | 信息架构、关键路径、核心页面状态矩阵 | 已冻结 |

### 03-quality（质量与验收）

| 文档 | 内容 | 状态 |
|---|---|---|
| [bdd/BDD-001-*.feature](03-quality/bdd/) | 14 个文件、89 SC（SC-001–089，管理端），`# doc_id: BDD-001` | 已冻结 |
| [bdd-app/BDD-002-*.feature](03-quality/bdd-app/) | 21 个文件、85 SC（SC-090–174），`# doc_id: BDD-002` | 已冻结 |
| [TC-001-admin.md](03-quality/TC-001-admin.md) | TC-001–089 管理端验收用例 | 已冻结 |
| [TC-002-nfr.md](03-quality/TC-002-nfr.md) | TC-090–103 管理端 NFR | 已冻结 |
| [TC-003-app.md](03-quality/TC-003-app.md) | TC-104–188 App 验收用例 | 已冻结 |
| [TC-004-app-nfr.md](03-quality/TC-004-app-nfr.md) | TC-189–194 App NFR | 已冻结 |
| [MATRIX-001.md](03-quality/MATRIX-001.md) + [MATRIX.csv](03-quality/MATRIX.csv) | 13 列 194 行；REQ 165 + NFR 20；全未执行 | 已冻结 |
| [TDD-001.md](03-quality/TDD-001.md) / [TDD-002-app.md](03-quality/TDD-002-app.md) | 管理端/App 测试设计 | 已冻结 |
| [DIFF-001.md](03-quality/DIFF-001.md) | 规格↔实现差集（20 条开放，P0 未清零） | 草稿 |
| [check_matrix.py](03-quality/check_matrix.py) | 矩阵结构/悬挂校验（skill 脚本） | 工具 |
| [check_coverage.py](03-quality/check_coverage.py) | 全量覆盖审计（docs / accept 两档）；当前 docs PASS / accept FAIL | 工具 |

### 04-delivery（提交与交付）

| 文档 | 内容 | 状态 |
|---|---|---|
| [SUBMIT-001.md](04-delivery/SUBMIT-001.md) | 提交信息、PR、CI、自动合并许可（未授权） | 已冻结 |
| [ACCEPT-001.md](04-delivery/ACCEPT-001.md) | 验收结论模板（未使用） | 已冻结 |
| [REL-001.md](04-delivery/REL-001.md) | 发布/回滚/迁移/监控模板（未发布） | 已冻结 |
| [OPS-001.md](04-delivery/OPS-001.md) | 指标/埋点/SLA/告警/运营机制（未实测） | 已冻结 |

### 99-assets（盘点/资产/证据）

- [SOURCE-MANIFEST.csv](99-assets/SOURCE-MANIFEST.csv)（642 行）、[DESIGN-ASSET-INDEX.csv](99-assets/DESIGN-ASSET-INDEX.csv)（160 行）
- [evidence/README.md](99-assets/evidence/README.md)：EVD 命名与字段；当前 0 条 EVD（未执行无法有证据）

## 3. 当前状态（1.0.0 冻结后）

1. **文档基线 1.0.0 已冻结**（2026-12-17，[FREEZE-001](00-governance/FREEZE-001.md)）：29 份基线 md + 36 feature + API-001/002 + MATRIX 全部 status=已冻结、spec_version=1.0.0；CLAR 17 条已确认。工作产物仍 0.1.0 草稿（独立版本）。
2. **覆盖数据**：165 REQ = ADM 80 + App 85；174 SC；194 TC；194 MATRIX 行。所有结果仍 `未执行`、`EVD=0`。
3. **仍未就绪**：READINESS-002 = 15.0/20（75%），低于 16 试点阈值；无产品实现、App 工程未建、CI/gate 未建、API 字段级 schema 与 DDL 未落、`accept` FAIL。可以开始 I1 实现，但不得声称可自主开发/验收。

## 4. 权威顺序与术语

1. 用户确认的冻结基线 > 2. BDD 场景（验收真源）> 3. 接口契约（API-001/API-002）> 4. DATA schema > 5. SDD（001/002）> 6. PDD/UI > 7. PRD 正文。

- 当前无冻结基线：权威顺序只在发现冲突时用来定位「该改哪份文档」，冲突仍须停止并回 `CLAR-REG-001`。
- 原稿（根目录 `闪留学*`）仍为业务内容真源；`shanliuxue-admin/docs/` 是重复快照（非真源）。
- **术语**：旧《闪留学运营管理端技术方案与开发规格（TDD）V1.1》= 技术设计（不是测试设计）；本体系的 `TDD-001` / `TDD-002` 是测试设计。
- **门禁**：本 README 的 G1–G7 = 全链路门禁；《整体规范》G0–G8 = EG0–EG8；BDD V1.1 G1–G12 = BG1–BG12。
- 本轮采用的关键假设（Flutter、成功码 200、权限码前缀原样、JSON Token 等）见 CLAR-REG-001 与 SDD-002/API README，均未视为已确认。

## 5. 四段闭环的最少上下文（文档条件）

| 环节 | 最少输入 | 现在具备？ |
|---|---|---|
| 开发 | CONST + 相关 PRD 的 REQ + 本任务 SC 全文 + API 片段 + US/TK + 审计/UI 规则 + DoD | 文档 1.0.0 已冻结；API 字段级 schema 仍待补 |
| 对照 | 同 spec_version 的 PRD/BDD/API/SDD/任务 | 文档齐；1.0.0 已冻结 |
| 验收 | MATRIX + BDD + TC + TDD + EVD 规则 | 列齐；result 全未执行、无 EVD |
| 提交 | REQ/SC、测试与契约结果、PR 模板 | SUBMIT 规范齐；CI/gate 未建、未授权 |

## 6. 校验（本轮实跑）

- `check_matrix.py --stage draft` → **通过 194 行，0 警告**；`--stage frozen` 结构亦通过（**仅结构，不代表验收**）。
- `check_coverage.py --stage docs` → **PASS**（165 REQ / 20 NFR / 174 SC 全覆盖，核心标记 0 缺）。
- `check_coverage.py --stage accept` → **FAIL**（194 未执行、194 无 evd；20 个 NFR 行无 api_id 是允许的）。
- OpenAPI 校验：API-001 208 paths/282 ops；API-002 138 paths/155 ops；均通过 openapi-spec-validator；282+155 x-api-id 唯一；API-INDEX 89+85 全覆盖。
- 详见 [SELFCHECK-001](00-governance/SELFCHECK-001.md) 与 [READINESS-002](00-governance/READINESS-002.md)。

## 7. 版本记录

| 版本 | 日期 | 说明 |
|---|---|---|
| 0.1.0 | 2026-12-17 | 初建：治理/需求/设计/质量/交付/资产六层（初评 6.0/20） |
| 0.1.0 | 2026-12-17 | 补齐：All REQ BDD/TC/US/TK、API 001/002、95 表映射、App 文档、复评 15.0/20；未冻结 |
| 1.0.0 | 2026-12-17 | 用户「继续」确认全部 17 条 CLAR 假设，冻结 29 份基线文档、36 feature、API-001/002、MATRIX 为 1.0.0 |