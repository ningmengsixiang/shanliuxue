---
name: fork-project
description: 从 turing-base-admin 标准项目派生独立业务项目：复制多租户或单租户项目主体，按矩阵改写外层文档（AGENTS/README/wiki/skills/lefthook），替换品牌、前端根包名与配置并验证。当用户要求基于标准项目新建业务项目、复制单租户/多租户项目出去、开新工程时使用。
---

# 派生业务项目

## 概述

标准项目是派生基线：项目主体全量复制，外层资产复制为**改写底稿**（不是成品），产出一个只含单个项目的独立工程。单租户与多租户派生**流程相同**，差异全部集中在 `wiki/标准项目/派生项目.md`「项目差异速查」；约束以根 `AGENTS.md`「派生业务项目」为准。

- 在原 monorepo 内直接加业务功能：不走本流程，用 `/new-feature`。
- 派生后再开发业务功能：用改写后的 `/new-feature`（本项目内）。

## 第 1 步：复制

确定派生主体（多租户 `turing-tenant-admin` / 单租户 `turing-single-admin`），新项目根直接放 `backend/`、`frontend/`：

```bash
NEW=/path/to/new-project
PROJECT=turing-tenant-admin        # 或 turing-single-admin
mkdir -p "$NEW"
# 项目主体（提层）
cp -R "$PROJECT/backend" "$PROJECT/frontend" "$NEW"/
# 外层资产：仅作改写底稿
cp AGENTS.md README.md lefthook.yml "$NEW"/
cp -R wiki .qoder "$NEW"/
```

- 不复制另一项目目录、老仓库归档内容。
- `.git`：默认不复制（新项目独立 `git init`）；继承历史可复制，但历史含双项目内容仅作只读。

## 第 2 步：外层资产改写

先按 `wiki/标准项目/派生项目.md`「wiki 页面归属」机械处置 wiki：**整删 `wiki/标准项目/` 目录**（「本地库即全量库」条款随之改写为「业务演示数据只入全量库 SQL」），保留 `wiki/通用/` 并改写为单项目版，新建 `项目说明.md` / `数据维护.md` / `业务模块.md`。再严格按「通用处置」1–6 项逐项执行其余资产：摘除标准项目资产 → 重写项目身份 → 新建业务 wiki 页 → 改写工程配置 → 改写 skills → 确认保留项。项目相关取值（哪侧范式、端口/库/配置位置/`.env` 原值）一律查「项目差异速查」，本 skill 不重复。

## 第 3 步：残留清查

```bash
cd "$NEW"
# 通用残留（含项目身份：前端根包名 / .env 命名空间原值）
rg -n --glob '!{node_modules,target,dist,.git}' \
  -e 'turing-base-admin' -e 'sync-check' -e '同步规则' -e '派生业务项目' \
  -e '标准项目/' -e '演示数据' -e '双侧落库' -e '本地库即' \
  -e 'turing-multi-admin' -e 'turing-single-admin' -e 'turing-multi-web' .
# 派生多租户：查单租户残留
rg -n --glob '!{node_modules,target,dist,.git}' \
  -e 'turing-single-admin' -e '单租户' -e '5777' -e 'ry-vue' .
# 派生单租户：查多租户残留
rg -n --glob '!{node_modules,target,dist,.git}' \
  -e 'turing-tenant-admin' -e '多租户' -e '5778' -e 'ry-plus' -e 'SnailJob' -e 'sys_tenant' .
```

- 文档与配置应零命中；代码注释与只读历史中的命中逐项说明保留原因。
- 检查 wiki 相对链接无死链（被删页面不得再被引用）。

## 第 4 步：验证与初始化

1. `cd frontend && pnpm install && pnpm lint && pnpm check:type`。
2. 建库并导入 SQL（目录见差异表），按新端口启动后端与前端（端口见差异表）。
3. 跑改写后的 `/start-acceptance`，冒烟到登录页。
4. `git init` + 首次提交（如 `feat: 从标准项目派生<业务名>`）；之后业务开发走本项目 `/new-feature`。

## 完工自检

- [ ] 新项目只含一个项目主体（无另一项目目录）
- [ ] 标准项目资产已删除（`wiki/标准项目/` 整目录 / sync-check / fork-project / 两项目对照 / 「本地库即全量库」条款已改写）
- [ ] 业务项目 wiki 已建立（项目说明 / 数据维护 / 业务模块），根 AGENTS 含「业务演示数据只入全量库 SQL」规则
- [ ] 品牌名、前端根包名（`frontend/package.json`）、库名、端口、缓存命名空间已替换为业务项目值
- [ ] 残留 grep 零命中（文档与配置），wiki 无死链
- [ ] 单项目 lint、typecheck、启动冒烟通过

## 资源

- `wiki/标准项目/派生项目.md`：复制范围、「wiki 页面归属」、「项目差异速查」（唯一差异来源）、「通用处置」、数据维护规则、派生后关系
- `wiki/通用/业务开发指南.md`：派生后的业务开发范式
- `.qoder/skills/new-feature`：业务功能开发流程
- `.qoder/skills/start-acceptance`：启动验收（派生时需改写为单项目版）
