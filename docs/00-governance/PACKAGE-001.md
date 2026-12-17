---
project_id: shanliuxue
doc_id: PACKAGE-001
doc_type: PACKAGE
spec_version: 0.1.0
status: 草稿
owner: 文档治理
updated_at: 2026-12-17
changelog:
  - 0.1.0 | 2026-12-17 | 初始草稿：全链路文档基线重建
  - 0.1.0 | 2026-12-17 | 补齐复评：文档全量产出；全部草稿未冻结
---

# 文档包清单 PACKAGE-001

> 级别为项目判断，不是组织强制。**状态：0.1.0 草稿全部建齐；未冻结。** 复评见 [READINESS-002](../00-governance/READINESS-002.md)。

| 文档 | 级别 | 为什么出 | 产出阶段 | 本轮状态 |
|---|---|---|---|---|
| CONST-001 产品约束 | 必出 | 红线与否决项 | P1 | ✅ 已建草稿 |
| CLAR-REG-001 澄清记录 | 必出 | 未确认项可追踪 | P0–P1 | ✅ 已建：17 条（已确认 2、假设 13、未决 2） |
| PRD-001 App 需求 | 必出 | App 需求基线 | P1 | ✅ 85 REQ + NFR-APP-001..006 |
| PRD-002 Admin 需求 | 必出 | 管理端需求基线 | P1 | ✅ 80 REQ + NFR-001..014 |
| US-001/002/003 | 必出 | 故事与可派发任务 | P2 | ✅ US-101–180（ADM 逐 REQ）、US-APP-001–085；模块 Epics 保留 |
| BDD-001/002 | 必出 | 验收真源 | P2 | ✅ 174 SC（ADM 89 + App 85）全 feature；待评审 |
| MATRIX-001 + MATRIX.csv | 必出 | 追溯中枢 | P4 | ✅ 13 列 194 行；全部 未执行；未冻结 |
| TC-001/002/003/004 | 必出 | 验收用例（先于实现） | P4 | ✅ 194 条（ADM 89 + ADM NFR 14 + App 85 + App NFR 6）草稿 |
| ACCEPT-001 | 必出 | 每轮验收结论 | P5 | ✅ 模板，未使用（无验收发生） |
| SUBMIT-001 | 必出 | 提交与 CI 门禁 | P5 | ✅ 草稿（自动合并未授权） |
| PDD-001 | 必出（有界面） | 页面与状态矩阵 | P2 | ✅ 信息架构+关键路径+核心状态矩阵；逐页明细待补 |
| UI-001 | 必出（有界面） | UX/UI 规范 | P2 | ✅ Token/组件/无障碍入口；Token 冲突=假设 |
| SDD-001 / SDD-002 | 必出（多模块/安全） | 管理端+App 架构 | P3 | ✅ SDD-001（D-01–D-12） + SDD-002（Flutter 假设 ADR-013） |
| API-001 / API-002 | 必出（有 API） | 机器可校验契约 | P3 | ✅ API-001 282 ops / API-002 155 ops；字段级 schema 与筛选参数待补 |
| DATA-001 / DATA-002 | 必出（有持久化） | 逻辑→物理映射与数据模型 | P3 | ✅ 95 表映射（10 REUSE+85 NEW_SLX）+ App 数据对象；无 DDL |
| TDD-001 / TDD-002 | 必出（自主验收） | 测试设计 | P4 | ✅ 管理端 + App 测试设计；无实际测试/CI |
| REL-001 | 必出（上线） | 发布/回滚 | P5 | ✅ 模板，未发布 |
| OPS-001 | 必出（上线） | 指标/SLA/告警 | P5 | ✅ 模板，未实测 |
| ROADMAP-001 | 建议 | 里程碑与退出条件 | P5 | ✅ D0 + I1–I7 |
| RISK-001 | 建议 | 风险登记 | P5 | ✅ 20 条 |
| ASSETS-001 | 建议 | 资产/复用 | P5 | ✅ |
| CR-REG-001 | 工作产物 | 冻结后变更 | P5 | ✅ 模板（当前无 CR） |
| INV-001 / PROFILE-001 / STANDARDS-001 / GAP-001 / MIG-001 / IDREG-001 / READINESS-001/002 / SELFCHECK-001 | 工作产物 | 文档治理 | P0–P5 | ✅ 均有 |
| CHARTER-001 / MRD-001 / BRD-001 | 本轮可缓 | 商业立项，非开发/验收必需 | — | 未出（不编造组织章程） |

## 缺口/未完成的文档级说明

- 逐字段 schema（API-001/002）、完整筛选参数与 X-Idempotency-Key/X-Sensitive-Token 的逐接口强制未补完（README、x-assumptions 已标）。
- 95 表映射是提案，尚无 DDL/迁移执行与回滚演练；7 张 EXTEND / 3 张 REUSE 待架构确认；APP-DATA-GAP-01..11 登记 App 缺表。
- 设计稿缺页（GAP-001-19）与设计稿→REQ/SC 映射（GAP-001-27）未做；PDD 只有核心页面状态矩阵。
- 全部为 0.1.0 草稿，无用户冻结；没有执行证据。

## 裁剪与合并

- 原 `闪留学 AI 开发测试验收整体规范` 拆入 CONST/SDD/TDD/SUBMIT/OPS；原 TDD V1.1 = 技术方案 → SDD-001/DATA-001/API 来源；原 BDD V1.1 51 条 → BDD-001 89 条（含新增）/ MATRIX-001。
- 原 App PRD → PRD-001 85 条；原管理端 PRD → PRD-002 80 条。
- 原 `admin_spec` 保留为 legacy seed；`admin_spec/openapi_admin_v1.yaml` 不作为冻结契约。
