# 闪留学（shanliuxue）文档体系总入口

- **project_id**：`shanliuxue` ｜ **上游仓库**：https://github.com/ningmengsixiang/shanliuxue ｜ **初始 main 提交**：`65e579c`
- **当前基线状态（2026-12-23）**：1.0.0 冻结基线已经 CR 批准后分批升版——App 技术与设计基线 **2.0.0**（三端全部原生）、API-001 **1.2.0**、DATA-001 **1.2.0** / DDL-002 **0.2.0**、PRD-001-app / PRD-002-admin / US-003-app **1.1.0**、BDD-002 / TC-003 / TC-004 **2.0.0**、TDD-001 **1.0.1**、PERMISSION-MAP-001 **0.2.0**、CONST-001 **1.0.1**、CLAR-REG-001 **0.2.0**、SDD-001 **1.1.0**。逐项见 `docs/00-governance/CR-REG-001.md`（CR-003..CR-010）。
- **版本记录**：0.1.0｜2026-12-17｜建立文档体系并补齐覆盖 ｜ 1.0.0｜2026-12-17｜用户「继续」确认假设并冻结 ｜ 2.0.0｜2026-12-23｜用户拍板 20 条建议 +「移动端三端全部原生」，撤销 Flutter 假设；CR 升版回写
- **当前结论**：**开发已获用户授权（READINESS-003 §0）；自主验收仍未就绪**（MATRIX 194 行：通过 2 / 未执行 192；三端工程与 `ruoyi-shlx-app` 未建；无 EVD）→ 先读 [READINESS-003](00-governance/READINESS-003.md)（§0 最新）
- **状态**：按 CR 后基线继续实现（I1 收尾 + 三端原生 + B2 适配层）；不得在补齐执行类缺口（实现、测试、EVD、CI）前宣称验收通过或自主验证通过。

## 1. 先看哪几份

| 顺序 | 文档 | 为什么看 |
|---|---|---|
| 1 | [`../AGENTS.md`](../AGENTS.md) | 仓库级 AI 强制约定（入口与停止规则） |
| 2 | [READINESS-003](00-governance/READINESS-003.md) | 当前就绪度（§0 2026-12-23 复评：开发放行、验收未就绪） |
| 3 | [CR-REG-001](00-governance/CR-REG-001.md) | 已批 CR-001..CR-010 与待决事项（Q-TD-02、C1 法务等） |
| 4 | [CONST-001](00-governance/CONST-001.md) | 不可违反的红线、质量底线、非目标（1.0.1） |
| 5 | [CLAR-REG-001](00-governance/CLAR-REG-001.md) / [CLAR-CORRIGENDA-001](00-governance/CLAR-CORRIGENDA-001.md) | 澄清 17 条 + CLAR-018（三端原生 + Compose 拍板）/ CLAR-019（B4/B5/B6/B7/C2/C3） |
| 6 | [PERMISSION-MAP-001](00-governance/PERMISSION-MAP-001.md) | RBAC 2.0：9 canonical 角色、131 F 点、10 M / 55 C、381 授权、biz_data_scope |

## 2. 全量索引（新体系）

### 00-governance（治理与工作产物）

| 文档 | 类型 | 作用摘要 | 状态 |
|---|---|---|---|
| [PROFILE-001](00-governance/PROFILE-001.md) | 画像 | 目标/用户/架构/红线/阶段 | 草稿 |
| [PACKAGE-001](00-governance/PACKAGE-001.md) | 清单 | 23 类文档级别、实际产出、缺口说明 | 草稿 |
| [STANDARDS-001](00-governance/STANDARDS-001.md) | 规范 | 适用标准、官方出处、校验方式（0.2.0，含 HarmonyOS 行） | 草稿 |
| [INV-001](00-governance/INV-001.md) | 盘点 | 642 文档类文件 +2 skill +160 图；版本谱系/重复/冲突 | 草稿 |
| [GAP-001](00-governance/GAP-001.md) | 差距 | 30 条初评及复评状态（文档类已闭；执行类未闭） | 草稿 |
| [MIG-001](00-governance/MIG-001.md) | 迁移 | 旧→新映射，M0–M5 | 草稿 |
| [IDREG-001](00-governance/IDREG-001.md) | 编号 | REQ-ADM/APP、SC/TC 001–174、NFR、US/TK、API 的映射 | 草稿 |
| [READINESS-001](00-governance/READINESS-001.md) / [002](00-governance/READINESS-002.md) | 初评/复评 | 历史快照（6.0/20、15.0/20） | 草稿 |
| [READINESS-003](00-governance/READINESS-003.md) | 就绪度 | 当前入口（0.2.0，§0 2026-12-23 复评） | 草稿 |
| [CONST-001](00-governance/CONST-001.md) | 约束 | 产品约束、红线、质量底线、非目标（1.0.1） | 已冻结 |
| [CLAR-REG-001](00-governance/CLAR-REG-001.md) | 澄清 | 17 条 + CLAR-018/019（三端原生、B4–B7/C2/C3） | 草稿 |
| [CLAR-CORRIGENDA-001](00-governance/CLAR-CORRIGENDA-001.md) | 纠偏 | 历史引文保留 + 废止横幅 + §10 覆盖表（0.2.0） | 草稿 |
| [FREEZE-001](00-governance/FREEZE-001.md) | 冻结 | 1.0.0 冻结记录（已被 CR 升版取代） | 已冻结 |
| [ROADMAP-001](00-governance/ROADMAP-001.md) | 路线图 | D0 + I1–I7 的入场/出场条件 | 已冻结 |
| [RISK-001](00-governance/RISK-001.md) | 风险 | 20 条风险与缓解/责任人 | 已冻结 |
| [ASSETS-001](00-governance/ASSETS-001.md) | 资产 | 设计系统/规范/模板/skill/证据资产 | 已冻结 |
| [SELFCHECK-001](00-governance/SELFCHECK-001.md) | 自检 | 初检 + 补齐复检 | 草稿 |
| [CR-REG-001](00-governance/CR-REG-001.md) | 变更 | CR-001..CR-010（0.2.0，2026-12-23） | 草稿 |
| [PERMISSION-MAP-001](00-governance/PERMISSION-MAP-001.md) + [.csv](00-governance/PERMISSION-MAP-001.csv) | 权限 | 角色/权限点/菜单/授权映射（0.2.0：131 F/10 M/55 C/381 授权） | 草稿 |
| [PIA-001](00-governance/PIA-001.md) | 隐私 | C1 保留期、C2 年龄门禁、C3 掩码与敏感访问（0.2.0，法务待签） | 草稿 |
| [DDL-REVIEW-001](00-governance/DDL-REVIEW-001.md) | 评审 | R-01..R-13 全批 + F-01/F-02 裁决 | 草稿 |
| [API-FIELDS-REVIEW-001](00-governance/API-FIELDS-REVIEW-001.md) / [RF-RESOLUTIONS-001](00-governance/RF-RESOLUTIONS-001.md) / [RF-ADDENDUM-001](00-governance/RF-ADDENDUM-001.md) | 评审 | RF-01..19 裁决与增补 | 草稿 |
| [DESIGN-TOKEN-DECISION-001](02-design/DESIGN-TOKEN-DECISION-001.md) | 设计决策 | token 冲突裁决（0.2.0，三端） | 草稿 |
| [PRE-DEV-001](00-governance/PRE-DEV-001.md) / [DOC-COMPLETE-001](00-governance/DOC-COMPLETE-001.md) / [CONTRACT-GAPS-001](00-governance/CONTRACT-GAPS-001.md) | 开发前评估 | 前置文档清单与缺口 | 草稿 |

### 01-requirements（需求）

| 文档 | 内容 | 版本/状态 |
|---|---|---|
| [PRD-001-app.md](01-requirements/PRD-001-app.md) | App REQ-APP-001..085 + NFR-APP-001..006（Q13/Q15、售后走客服、学生 OCR+人工、老师活体、§13 口径回写） | 1.1.0 已冻结 |
| [PRD-002-admin.md](01-requirements/PRD-002-admin.md) | 管理端 REQ-ADM-001..080 + NFR-001..014；§5.1 canonical 角色码与 biz_data_scope | 1.1.0 已冻结 |
| [US-001-admin.md](01-requirements/US-001-admin.md) | 15 个模块级 Epic（保留历史） | 已冻结 |
| [US-002-admin-atomic.md](01-requirements/US-002-admin-atomic.md) | US/TK-101..180：逐 REQ 故事与候选任务（80 条） | 已冻结 |
| [US-003-app.md](01-requirements/US-003-app.md) | US-APP/TK-APP-001..085（三端原生同步） | 1.1.0 已冻结 |

### 02-design（设计）

| 文档 | 内容 | 版本/状态 |
|---|---|---|
| [SDD-001.md](02-design/SDD-001.md) | 管理端 + 共享领域基线（D-01–D-12 / ADR-001–013；ADR-013 = 三端原生） | 1.1.0 已冻结 |
| [SDD-002-app.md](02-design/SDD-002-app.md) | App 三端原生架构（iOS Swift+UIKit / Android Kotlin+Jetpack Compose / HarmonyOS ArkTS+ArkUI Stage；B2 `/api/app/*` 适配层；B4–B7；三端 CI） | 2.0.0 已冻结 |
| [APP-PACKAGE-MASTER-DESIGN-001.md](02-design/APP-PACKAGE-MASTER-DESIGN-001.md) | 移动端整体包总体设计（总图、模块、契约映射、流水线、里程碑与切片） | 0.1.0 草稿 |
| [DATA-001.md](02-design/DATA-001.md) + [mapping.csv](02-design/DATA-001-mapping.csv) | 95 → 103 行逻辑表映射（84 NEW_SLX + 8 `slx_app_*` + 6 EXTEND），C1 保留期 | 1.2.0 已冻结 |
| [DATA-001-DDL-001.md](02-design/DATA-001-DDL-001.md) / [DATA-001-DDL-002.md](02-design/DATA-001-DDL-002.md) | DDL：`slx_appointment` / 84+8 表完整 DDL（0.2.0 已执行并验库） | 0.2.0 已冻结 |
| [DATA-001-README.md](02-design/DATA-001-README.md) | 映射读法/校验/验证状态 | 已冻结 |
| [DATA-002-app.md](02-design/DATA-002-app.md) | App 数据对象、缓存、PII、缺表（schema 0.2.0） | 2.0.0 已冻结 |
| [API-001.yaml](02-design/API-001.yaml) | 管理端 OpenAPI 3.1：**209 paths / 283 ops**；`GET /auth/code`；错误码 40101/40102/40301；非空唯一 x-permission 131 | 1.2.0 已冻结 |
| [API-001-README.md](02-design/API-001-README.md) + [API-INDEX-001.csv](02-design/API-INDEX-001.csv) | API-001 覆盖/§7.5 权限码清单 + 89 SC 映射 | 1.2.0 已冻结 |
| [API-002-app.yaml](02-design/API-002-app.yaml) | App OpenAPI 3.1：138 paths / 155 ops / 155 x-api-id（x-client-headers 三端） | 2.0.0 已冻结 |
| [API-INDEX-002.csv](02-design/API-INDEX-002.csv) + [APP-TECH-README.md](02-design/APP-TECH-README.md) | App 85 SC 映射 + 技术说明 | 2.0.0 已冻结 |
| [UI-001.md](02-design/UI-001.md) | 三端设计规范统一入口、token 映射、组件清单、B4 低保真清单 | 2.0.0 已冻结 |
| [PDD-001.md](02-design/PDD-001.md) | 信息架构、关键路径、三端路由映射、页面状态矩阵 | 2.0.0 已冻结 |
| [ENUM-001.md](02-design/ENUM-001.md) | RF-03 枚举字典（27 类型 / 111 项） | 已冻结 |

### 03-quality（质量与验收）

| 文档 | 内容 | 版本/状态 |
|---|---|---|
| [bdd/BDD-001-*.feature](03-quality/bdd/) | 14 个文件、89 SC（SC-001–089，管理端） | 已冻结 |
| [bdd-app/BDD-002-*.feature](03-quality/bdd-app/) | 21 个文件、85 SC（SC-090–174），三端原生同步 | 2.0.0 已冻结 |
| [TC-001-admin.md](03-quality/TC-001-admin.md) / [TC-002-nfr.md](03-quality/TC-002-nfr.md) | TC-001–089 / TC-090–103 | 已冻结 |
| [TC-003-app.md](03-quality/TC-003-app.md) / [TC-004-app-nfr.md](03-quality/TC-004-app-nfr.md) | TC-104–188 / TC-189–194（执行方式三端化） | 2.0.0 已冻结 |
| [MATRIX-001.md](03-quality/MATRIX-001.md) + [MATRIX.csv](03-quality/MATRIX.csv) | 194 行；**通过 2（TC-089/TC-087）/ 未执行 192** | 已冻结 |
| [TDD-001.md](03-quality/TDD-001.md) / [TDD-002-app.md](03-quality/TDD-002-app.md) | 管理端测试设计（1.0.1）/ App 三端测试设计（2.0.0） | 已冻结 |
| [DIFF-001.md](03-quality/DIFF-001.md) | 规格↔实现差集 | 草稿 |
| [check_matrix.py](03-quality/check_matrix.py) / [check_coverage.py](03-quality/check_coverage.py) | 矩阵/覆盖校验工具（docs PASS / accept FAIL） | 工具 |

### 04-delivery（提交与交付）

| 文档 | 内容 | 状态 |
|---|---|---|
| [SUBMIT-001.md](04-delivery/SUBMIT-001.md) | 提交信息、PR、CI、合并规范（2026-12-23 用户授权 CI 全绿且证据齐后可自主合并） | 已冻结 |
| [ACCEPT-001.md](04-delivery/ACCEPT-001.md) / [REL-001.md](04-delivery/REL-001.md) / [OPS-001.md](04-delivery/OPS-001.md) | 验收结论/发布回滚/运营监控模板 | 已冻结 |
| [TEST-DATA-001.md](04-delivery/TEST-DATA-001.md) | D-TD-01..11 测试数据约定（`shanliuxue_admin_test`、租户 900001 等） | 草稿 |
| [RELEASE-READINESS-001.md](04-delivery/RELEASE-READINESS-001.md) | 上线前门禁 CLN-01..09 | 草稿 |

### 99-assets（盘点/资产/证据）

- [SOURCE-MANIFEST.csv](99-assets/SOURCE-MANIFEST.csv)（642 行）、[DESIGN-ASSET-INDEX.csv](99-assets/DESIGN-ASSET-INDEX.csv)（160 行）
- [evidence/README.md](99-assets/evidence/README.md)：EVD 命名与字段；当前 EVD-001..EVD-003（TC-089 / TC-087 / TC-046）

## 3. 当前状态（2026-12-23 升版后）

1. **基线升版已完成并经 CR 登记**：CR-003（App 技术基线 2.0.0，三端原生）、CR-004（API-001 1.2.0：209 paths/283 ops，非空唯一 x-permission 131）、CR-005（RBAC 1.2.0 / PERMISSION-MAP 0.2.0：131 F/10 M/55 C，381 授权，biz_data_scope）、CR-006（DATA-001 1.2.0 / DDL-002 0.2.0：84 NEW_SLX + 8 `slx_app_*`，base/full + 差值脚本验库通过）、CR-007（App 验收三端同步：PRD 1.1.0、BDD/TC 2.0.0）、CR-008（门禁 semver 化）、CR-009（前端依赖修复 + domutils patch）、CR-010（I1-04/I1-05 实现）。
2. **已实现并合入**：I1-01 系统参数/预约 SLA、I1-02 角色权限种子（131/381）、I1-03 字典、I1-04 后台账号（后端+前端）、I1-05 操作日志查询与留痕字段扩展；门禁 `scripts/ai-gates/run_all.sh` ALL DOC GATES PASS。
3. **未就绪**：MATRIX 通过 2 / 未执行 192（EVD 仅 TC-089/TC-087 及 I1-05 报告记录）；三端工程（iOS/Android/HarmonyOS）未建；B2 `ruoyi-shlx-app` 未建；A8 OTP+`X-Sensitive-Token`、A9 审计日志前端页、导出申请/审批/水印骨架未实现；`accept` FAIL。**不得宣称验收通过/自主验证通过。**

## 4. 权威顺序与术语

1. 用户确认的基线（经 CR 升版）> 2. BDD 场景（验收真源）> 3. 接口契约（API-001/API-002）> 4. DATA schema > 5. SDD（001/002）> 6. PDD/UI > 7. PRD 正文。

- 冲突时先按权威顺序定位「该改哪份文档」，仍须停止并回 `CLAR-REG-001`；已冻结文档不可直接改，必须立 CR 并升版。
- 原稿（根目录 `闪留学*`）仍为业务内容真源；`shanliuxue-admin/docs/` 是重复快照（非真源）。根《闪留学品牌规范.md》《闪留学设计规范.md》V1.1：token 以 `design-tokens v2.0.0` / UI-001 2.0.0 为准。
- **术语**：旧《闪留学运营管理端技术方案与开发规格（TDD）V1.1》= 技术设计；本体系 `TDD-001`/`TDD-002` 是测试设计。
- **门禁**：本 README 的 G1–G7 = 全链路门禁；《整体规范》G0–G8 = EG0–EG8；BDD V1.1 G1–G12 = BG1–BG12。
- **已拍板关键假设**：App = 三端全部原生（iOS Swift+UIKit / Android Kotlin+Jetpack Compose / HarmonyOS ArkTS+ArkUI Stage，撤销 Flutter）；角色码 canonical 9 个；权限 131 F 点；`/api/app/*` 独立模块 `ruoyi-shlx-app`；8 张 `slx_app_*` 表；C2 年龄门禁 ≥14（14–18 默认关个性化推荐与营销，<14 不开放）；C3 列表掩码 + `X-Sensitive-Token` + 导出审批/水印/24h。

## 5. 四段闭环的最少上下文

| 环节 | 最少输入 | 现在具备？ |
|---|---|---|
| 开发 | CONST + 当前版本 PRD 的 REQ + 本任务 SC 全文 + API 片段 + US/TK + 审计/UI 规则 + DoD | 具备（基线已升版；`APP-PACKAGE-MASTER-DESIGN-001` 提供总图） |
| 对照 | 同 spec_version 的 PRD/BDD/API/SDD/任务 | 具备 |
| 验收 | MATRIX + BDD + TC + TDD + EVD 规则 | 列齐；result 多数未执行、EVD 仅 3 条 |
| 提交 | REQ/SC、测试与契约结果、PR 模板、CI | CI 已建（docs-gates/backend/frontend/dependency-review/CodeQL）；合并授权见 AGENTS §0 |

## 6. 校验（2026-12-23 实跑）

- `scripts/ai-gates/run_all.sh` → **ALL DOC GATES PASS**（含 docs-structure、coverage、matrix frozen、openapi-001/002、slx-rbac、slx-config、api-field-supplements、I1-01/I1-02/I1-03）。
- OpenAPI：API-001 **209 paths / 283 ops**；API-002 **138 paths / 155 ops**；x-api-id 全部唯一；API-INDEX 89 + 85 全覆盖。
- RBAC：种子 131 F（3001–3131）/ 10 M（3200–3209）/ 55 C（3210–3264）/ 381 授权；base 与 full 种子块字节一致；本地库 + 临时库 fresh import 验库通过。
- DDL：84 + 8 表；差值脚本幂等；`shanliuxue_admin` 已落 93 张 `slx_*`（含 8 `slx_app_*`）与字典 27/111。
- `check_coverage.py --stage docs` PASS；`--stage accept` FAIL（未执行、无 EVD）。

## 7. 版本记录

| 版本 | 日期 | 说明 |
|---|---|---|
| 0.1.0 | 2026-12-17 | 初建：六层文档（初评 6.0/20） |
| 1.0.0 | 2026-12-17 | 用户「继续」确认，冻结 29 份基线文档、36 feature、API-001/002、MATRIX 为 1.0.0 |
| 2.0.0 | 2026-12-23 | 三端全部原生 + 20 条拍板回写：全量版本表、READINESS-003 §0、CR-003..010、RBAC 131/381、DDL 84+8、新文档索引 |