---
project_id: shanliuxue
doc_id: SUBMIT-001
doc_type: SUBMIT
spec_version: 1.0.0
status: 已冻结
owner: 技术
updated_at: 2026-12-17
changelog:
  - 0.1.0 | 2026-12-17 | 初始提交规范：合并整体规范 §5.3/§8 与 admin AGENTS 的提交约定
  - 1.0.0 | 2026-12-17 | 用户回复「继续」确认采纳假设；冻结 1.0.0 基线
---

# 提交规范 SUBMIT-001

> 当前 **未授权自动提交/自动合并**。AI 只能在门禁全部通过且用户确认后创建提交与 PR；不能自行合并。

## 1. 提交信息

`<type>(<scope>): <中文摘要> [REQ-ADM-###] [ADM-Mxx-yy]`

- type：`feat` / `fix` / `refactor` / `test` / `docs` / `chore`；scope：`admin` / `backend` / `frontend` / `docs`（沿用 `shanliuxue-admin/AGENTS.md`）。
- **必填**：`spec_version`（正文）、覆盖的 `REQ`/`SC`（正文或用 `Refs:` 行）、证据/影响/回滚（PR 正文）。
- 旧的 `[ADM-Mxx-yy]` 允许作为 legacy 别名与 `[REQ-ADM-###]` 并存（CLAR-003 确认前）；不得只写 legacy 而不写规范号。
- 破坏性变更：`BREAKING CHANGE:` + 按 SemVer 升 MAJOR；禁止无版本改冻结规格。
- 示例：`feat(admin): 教师入驻审核通过回写 [REQ-ADM-023] [ADM-M03-02]`，正文 `spec_version: 1.0.0; SC-003, SC-004`。

## 2. 分支

- 功能：`feat/<REQ-ADM-###>-<简述>`；缺陷：`fix/<REQ-ID>-<简述>`；文档：`docs/<序号>-<简述>`。
- 一个 PR 聚焦一个可评审切片（建议 1–3 个 REQ，≤5）；不夹带无关格式化/重排。
- 默认在分支/PR 工作；禁止直接向主干推送（除非用户明确授权）。

## 3. PR 必填正文

- [ ] `spec_version`：填写，与当前基线一致；不是最新版必须说明理由。
- [ ] 覆盖 `REQ/SC`：列出；无 REQ 的改动不得进主分支（文档/基建除外）。
- [ ] 变更范围与明确不做项。
- [ ] 测试与契约证据：命令、结果摘要、EVD 链接；列举新增/修改的测试；不允许只贴「已自测通过」。
- [ ] 契约变更：API-001/OpenAPI diff、兼容性/版本判定。
- [ ] 数据迁移：DDL/DML 脚本、base/full 双写、回滚说明。
- [ ] 安全/权限/敏感数据影响：S2–S4 脱敏、二次验证、审计、导出。
- [ ] 影响面、依赖与回滚说明。
- [ ] 独立评审（姓名/代理）与独立测试（姓名/代理）结果；不把自测等同独立验证。
- [ ] 未修改 `@core` / `@effects` / 未新增未批准依赖 / 无残留模板词 / 无硬编码密钥。

## 4. CI 检查项（要求，当前未全部落地）

1. 范围检查：REQ 编号、路径白名单、禁止改 `@core/@effects`。
2. 前端 `pnpm install --frozen-lockfile && pnpm lint && pnpm check:type && pnpm test:unit`。
3. 后端 `mvn -B -DskipTests compile`（有产品测试后 `mvn -B verify`）。
4. 静态安全扫描（密钥、明文 PII、危险日志、依赖变更）。
5. SQL 双写一致性（base/full 的 DDL/菜单/字典），演示数据只进 full。
6. OpenAPI 校验/契约 diff（API-001 3.1、x-api-id 存在、与实现一致）。
7. 单元/接口测试 + P0 BDD 子集。
8. Playwright 核心冒烟（登录→权限→本切片主流程）。
9. 文档与矩阵联动：`check_matrix.py` + 版本一致性 + 链接检查。

**当前状态**：`scripts/ai-gates/` 未建立；admin 仓库无专属 CI 配置（GAP-001-10）。在建立之前，任何「CI 全绿」不能声称；需要在 PR 正文写「未配置」。

## 5. 自动提交 / 自动合并许可

- 默认：**只允许创建提交候选与 PR（由用户确认后）**；不自动合并。
- 自动合并只有：用户事先明确授权 + 所有核心验收 & CI 全绿 + 独立评审通过 + 无 P0/P1 缺陷 + 文档版本一致。当前 **没有** 该授权。
- 自动提交必须携带 spec 编号、测试证据、影响面/回滚；不得将未通过门禁的代码入主干。

## 6. 失败与禁止

- 失败时：先改规格并升版本（CR），再改实现/用例；禁止「只改测试变绿」或删除失败 SC/EVD。
- 禁止：修改/删除 BDD 场景、伪造证据、绕过权限/审计、打印敏感明文、提交密钥、直改生产库、悄悄改冻结文档。
- 违反任一 → 阻断合并并登记事件；回滚走 REL-001。
