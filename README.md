# 闪留学 v2.0

> 文档总入口：**[docs/README.md](docs/README.md)** ｜ AI 约束：**[AGENTS.md](AGENTS.md)** ｜ 当前评估：**[READINESS-002](docs/00-governance/READINESS-002.md)** ｜ 1.0.0 已冻结，仍不可放行

本仓库（https://github.com/ningmengsixiang/shanliuxue）包含：

- **统一文档体系** `docs/`：165 条 REQ（管理端 80 + App 85）、174 条 BDD 场景、194 条 TC、194 行验收矩阵、API-001/002 契约、95 张逻辑表映射、US/TK、TDD、交付规范与治理记录。**1.0.0 已冻结（2026-12-17）。**
- **原始规格**：`闪留学App产品需求文档PRD_V1.2.md`、`闪留学运营管理端PRD_V1.1.md`、`…TDD_V1.1.md`、`…BDD…V1.1.md`、`闪留学 AI 开发测试验收整体规范.md`、品牌规范、设计规范、`设计稿文字清单.md`；`admin_spec/`。
- **设计与工程**：`ShanliuxueDesignSystem/`、`闪留学 设计搞/`（160 张）、`shanliuxue-admin/`（已派生管理端工程）、上游模板 `turing-base-admin-main-…/`。

## 现状（一句话）

文档基线 1.0.0 已冻结；文档覆盖 100%（`check_coverage.py --stage docs` PASS）。**仍未达到 AI 自主验证条件**：无实现、无执行证据、无 CI/gate（复评 15.0/20）。**冻结不等于已验收。**

## 快速进入

| 想去哪 | 入口 |
|---|---|
| 文档总索引 | [docs/README.md](docs/README.md) |
| AI 约束与停止规则 | [AGENTS.md](AGENTS.md) |
| 当前就绪度（复评） | [docs/00-governance/READINESS-002.md](docs/00-governance/READINESS-002.md) |
| 1.0.0 冻结记录 | [docs/00-governance/FREEZE-001.md](docs/00-governance/FREEZE-001.md) |
| 初评（历史） | [docs/00-governance/READINESS-001.md](docs/00-governance/READINESS-001.md) |
| 差距与澄清 | [GAP-001](docs/00-governance/GAP-001.md)、[CLAR-REG-001](docs/00-governance/CLAR-REG-001.md) |
| 管理端 | [PRD-002](docs/01-requirements/PRD-002-admin.md) / [BDD-001](docs/03-quality/bdd/) / [MATRIX-001](docs/03-quality/MATRIX-001.md) / [API-001](docs/02-design/API-001-README.md) |
| App | [PRD-001](docs/01-requirements/PRD-001-app.md) / [BDD-002](docs/03-quality/bdd-app/) / [SDD-002](docs/02-design/SDD-002-app.md) / [API-002](docs/02-design/API-002-app.yaml) |
| 管理端工程 | [shanliuxue-admin/README.md](shanliuxue-admin/README.md) / [AGENTS.md](shanliuxue-admin/AGENTS.md) |

## 文档版本

| 版本 | 日期 | 说明 |
|---|---|---|
| 0.1.0 | 2026-12-17 | 初建统一文档体系（初评 6.0/20） |
| 0.1.0 | 2026-12-17 | 补齐全部 REQ/BDD/TC/API/DATA/US/TK；复评 15.0/20；未冻结 |
| 1.0.0 | 2026-12-17 | 用户回复「继续」确认 17 条 CLAR；冻结基线 1.0.0，开始 I1 |