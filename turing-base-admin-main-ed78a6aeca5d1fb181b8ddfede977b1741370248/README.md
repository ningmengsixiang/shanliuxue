# turing-base-admin（图灵标准项目）

两套基于 RuoYi 的标准系统合库维护，共用同一套前端定制铁律与 UI 规范，由 AI 按根 `AGENTS.md` 的同步规则保持一致。

| 目录 | 项目 | 技术栈 | 端口（后端 / 前端） |
| --- | --- | --- | --- |
| `turing-single-admin/` | 单租户管理平台 | RuoYi-Vue 3.9.2（Spring Boot 4.1）+ Vben Admin 5.7 | 8080 / 5777 |
| `turing-tenant-admin/` | 多租户管理平台 | RuoYi-Vue-Plus 5.6.2（Spring Boot 3.5）+ Vben Admin 5.7 | 8085 / 5778 |

## 快速开始

```bash
# 单租户
cd turing-single-admin/frontend && pnpm install && pnpm -F base-web dev
# 多租户（后端本机约定 8085）
cd turing-tenant-admin/frontend && pnpm install
VITE_API_TARGET=http://localhost:8085 pnpm -F base-web dev
```

后端启动与数据库初始化见各项目 README 与 `wiki/通用/开发环境.md`。默认账号：admin / admin123。

## 文档导航

- **根 `AGENTS.md`**：通用定制铁律、UI 规范、AI 同步规则、提交约定（AI 必读）
- 各项目 `AGENTS.md`：项目结构、后端要点、特有页面与差异
- `wiki/`：[首页](wiki/首页.md)。`通用/`（派生时保留改写）：[架构](wiki/通用/架构总览.md) · [业务开发指南](wiki/通用/业务开发指南.md) · [UI 规范](wiki/通用/UI规范.md) · [开发环境](wiki/通用/开发环境.md)；`标准项目/`（派生时整删）：[派生项目](wiki/标准项目/派生项目.md) · [同步规则](wiki/标准项目/同步规则.md) · [演示数据规范](wiki/标准项目/演示数据规范.md) · [单租户](wiki/标准项目/单租户项目.md) · [多租户](wiki/标准项目/多租户项目.md)
- 各项目 `frontend/docs/UI规范.md`：UI 规范权威文本（与 wiki/通用/UI规范.md 同源）
- `.qoder/skills/`：项目 skill——`/new-feature`（业务功能开发）、`/fork-project`（派生独立业务项目）、`/start-acceptance`（启动两项目供验收）、`/sync-check`（共享基建同步体检）；rule / wiki / skill 分层边界见根 AGENTS.md

## 工程约定

- Conventional Commits，scope：`single` / `tenant` / `root`
- 根 `lefthook.yml`：pre-commit 按改动所属项目分别执行 lint + typecheck（`pnpm lint`、`pnpm check:type`）
- 共享 UI 基建文件改动必须两项目同步，清单见根 AGENTS.md 与 `wiki/标准项目/同步规则.md`

## 历史归档

老仓库已停止使用，仅作历史归档：

- 单租户：https://codeup.aliyun.com/69002a73bff721b95e4d7dcd/turing-single-admin
- 多租户：https://codeup.aliyun.com/69002a73bff721b95e4d7dcd/tenant-hub