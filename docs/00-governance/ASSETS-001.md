---
project_id: shanliuxue
doc_id: ASSETS-001
doc_type: ASSETS
spec_version: 1.0.0
status: 已冻结
owner: 设计/技术
updated_at: 2026-12-17
changelog:
  - 0.1.0 | 2026-12-17 | 初始资产登记：设计系统、模板、规格包、技能、证据与清单
  - 1.0.0 | 2026-12-17 | 用户回复「继续」确认采纳假设；冻结 1.0.0 基线
---

# 资产清单 ASSETS-001

| 资产 | 类型 | 位置 | 复用方式 | 负责人 | 版本 |
|---|---|---|---|---|---|
| 品牌规范 | 规范 | `闪留学品牌规范.md` | 产品/UI/文案评审引用；新页面按此走查 | 品牌/产品 | V1.0 |
| 设计规范 | 规范 | `闪留学设计规范.md` | App Web UI 的组件/状态/无障碍走查；Token 值以 CLAR-010 最终裁决为准 | 设计 | V1.0 |
| 设计 Token JSON | Token | `ShanliuxueDesignSystem/AI_SPEC/design-tokens.json` | 机读 Token 候选唯一来源（v2.0.0）；生成各端 token | 设计 | 2.0.0 |
| 组件登记 JSON | 结构化组件 Schema | `ShanliuxueDesignSystem/AI_SPEC/components-registry.json` | 17 个 `SLX*` 组件；生成 UI 前检索复用 | 设计/前端 | schema 1.0.0 |
| AI Coding Rules | 规范 | `ShanliuxueDesignSystem/AI_SPEC/AI_CODING_RULES.md` | 三端原生生成硬约束、导入模板、页面配方 | 设计/前端 | 未标版 |
| 设计系统说明 | 规范 | `ShanliuxueDesignSystem/README.md` | iOS UIKit 组件说明/Token 说明（与 JSON 冲突时参见 CLAR-010） | 设计 | 未标版 |
| 跨端映射 | 规范 | `ShanliuxueDesignSystem/CROSS_PLATFORM_SPEC.md` | iOS/Android/HarmonyOS token 与组件名对照 | 设计 | 未标版 |
| 设计系统参考实现 | 代码资产 | `ShanliuxueDesignSystem/Sources/**`、`Android/**`、`HarmonyOS/**` | 原生生成时作为组件/Token 参考；不是 App 工程 | 设计/前端 | 2.0.0 对应 |
| 设计系统预览 | 展示 | `ShanliuxueDesignSystem/DesignSystemShowcase.html` | 浏览器预览 Token/组件 | 设计 | 未标版 |
| 设计系统 AI 索引 | 索引 | `ShanliuxueDesignSystem/llms.txt` | AI 读取入口 | 设计 | 未标版 |
| 设计稿 | 设计资产 | `闪留学 设计搞/`（160 张；见 `docs/99-assets/DESIGN-ASSET-INDEX.csv`） | 页面级视觉/状态依据；不能替代需求文本 | 设计 | 2026-12 快照 |
| 设计稿 OCR 文字清单 | 参考数据 | `设计稿文字清单.md` | 检索设计稿文字线索；**非需求真源**，有 OCR 噪声 | 设计 | 未标版 |
| 管理端 UI 规范 | 规范 | `shanliuxue-admin/wiki/通用/UI规范.md`；`frontend/docs/UI规范.md` | 管理端布局/控件/弹窗/菜单图标强制规则 | 技术/设计 | 仓库当前版 |
| 管理端工程约束 | rule | `shanliuxue-admin/AGENTS.md` | 管理端 AI/开发者入口：模板铁律、数据规范、验收 | 技术负责人 | 仓库当前版 |
| 管理端 wiki | 知识 | `shanliuxue-admin/wiki/**`（10 文件） | 架构/环境/业务开发/审批范式 | 技术负责人 | 仓库当前版 |
| 管理端 skills | 技能 | `shanliuxue-admin/.qoder/skills/new-feature/SKILL.md`、`start-acceptance/SKILL.md` | 新增业务功能/启动冒烟按此执行 | 技术负责人 | 仓库当前版 |
| 管理端模板基线 | 上游工程 | `turing-base-admin-main-.../`（371 docs 类文件） | 只作参考；不是本项目基线；派生来源 | 技术负责人 | 模板快照 |
| 管理端机器规格种子 | 机器资产 | `admin_spec/openapi_admin_v1.yaml`、`bdd/*.feature`、`rbac/permission_matrix.csv`、`traceability.csv` | 只读 legacy；后续由 API-001/BDD-001/MATRIX-001 取代 | 技术/测试 | 种子，无版本头 |
| 权限矩阵 | 机器资产 | `admin_spec/rbac/permission_matrix.csv` | 9 角色×35 功能；落 `sys_role`/`sys_menu` 的输入 | 技术/安全 | 未标版 |
| I0 验证报告+截图 | 证据 | `shanliuxue-admin/reports/validation/I0-派生工程初始化.md` 及 assets/*.png | 只能作为历史自述证据；还没 EVD 号 | 测试/技术 | 2026-12-17 |
| 文档源清单 | 工作资产 | `docs/99-assets/SOURCE-MANIFEST.csv`（642 行） | 哈希/来源审计、去重；不含 160 图 | 文档治理 | 0.1.0 本轮生成 |
| 设计稿索引 | 工作资产 | `docs/99-assets/DESIGN-ASSET-INDEX.csv`（160 行） | 设计资产清单 | 文档治理 | 0.1.0 本轮生成 |
| BDD/TC/Matrix 迁移草稿 | 验收资产 | `docs/03-quality/` | 后续评审的起点；不可直接声称冻结/通过 | 测试 | 0.1.0 草稿 |

## 可复用提示/模板

- 任务卡模板：整体规范 §11.1；本体系 `SUBMIT-001` 的 PR 模板。
- 验证报告模板：整体规范 §11.3；`ACCEPT-001` 验收结论模板。
- 门禁脚本（**尚未创建**）：计划在 `scripts/ai-gates/`，条目清单见整体规范 §8.2（check_residual / check_sql_parity / check_traceability / check_secrets / check_openapi / check_sensitive_ui / smoke_admin）。这是 GAP-001-10。

## 资产使用边界

- 设计系统参考代码是「设计组件参考」，不是 App 业务实现；不得据此宣称 App 可运行。
- 模板文档/代码属上游：不修改 @core/@effects，不把上游内默认示例当业务需求。
- 源文档通过 SHA-256 固定快照；后续更新须走版本与 changelog。
