---
name: sync-check
description: turing-base-admin 两项目共享基建同步体检：共享文件 diff、iconMap 一致性、UI 规范同源比对、sys_menu 菜单图标查重、双项目 lint+typecheck。改完共享基建（components.css/theme/adapter/模板/menu iconMap/eslint.config.mjs）后、定期巡检或用户要求同步检查/漂移检查时使用。
---

# 同步体检

## 概述

按根 `AGENTS.md`「AI 同步规则」与 `wiki/标准项目/同步规则.md` 的共享清单，验证两项目基建无漂移并输出清单。约束本身以根 AGENTS.md 为准，本 skill 承载执行流程。

## 体检流程

1. **文件漂移**：运行 `bash .qoder/skills/sync-check/scripts/drift-check.sh`（自动定位仓库根）。逐项输出 PASS/DRIFT：components.css（剔除多租户独有的 BaseServiceFrame 尾段）、theme、adapter、eslint.config.mjs（组件选型边界规则）、BasePage/types、四个模板、menu.ts iconMap 段落、UI 规范第 0–6/8–9 节（single↔tenant↔wiki）。
2. **组件边界**：业务视图（`views/_core` 除外）不得 import `@vben/common-ui` / `@vben-core`（`frontend/eslint.config.mjs` 已强制，lint 报错即为违规）；`pnpm lint` 全绿即通过。
3. **菜单图标查重**（需 MySQL 在运行；中文务必加 `--default-character-set=utf8mb4`）：

   ```bash
   MYSQL="D:/dev/mysql/mysql-8.0.42-winx64/bin/mysql.exe"
   for db in ry-vue ry-plus; do
     "$MYSQL" -h127.0.0.1 -uruoyi -p'RuoYi@2026' --default-character-set=utf8mb4 "$db" -e \
       "SELECT icon, COUNT(*) c FROM sys_menu WHERE menu_type IN ('M','C') AND visible='0' AND icon<>'' GROUP BY icon HAVING c>1"
   done
   ```

   两库均应返回空。改过图标时确认 DB `sys_menu`、后端种子 SQL、iconMap 三处同步，且新图标名已登记 iconMap（未登记会落默认 folder）。
4. **质量门禁**：两项目 frontend 分别 `pnpm lint && pnpm check:type`，全绿才算通过。
5. **AGENTS 防膨胀**：脚本末尾输出各 AGENTS 行数；根超过约 150 行时，先把细则/先例/清单下沉 wiki、步骤下沉 skill，再继续追加（见根 AGENTS「文档与能力分层」）。
6. **输出报告**：漂移项 + 图标重复项 + 门禁结果 + AGENTS 行数；无问题则明确「无漂移」。

## 同步操作流程（发现漂移或改动共享文件时）

1. 读根 `AGENTS.md` + 目标项目 `AGENTS.md`，确认改动是否落在共享清单。
2. 在 A 项目实施改动。
3. 对照清单将等效改动落到 B 项目（「已知合理差异」段落跳过）。
4. 两项目分别 `pnpm lint && pnpm check:type`；有失败先修复。
5. 涉及 UI 行为变化时，用浏览器实测两项目对应页面（弹窗档位/宽度/白底等，可配合 `/start-acceptance`）。
6. 一次提交包含两侧改动（scope 分别标注 `single` / `tenant`）；若登记了新差异，同步更新 `wiki/标准项目/同步规则.md` 与根 AGENTS.md。

## 资源

- `scripts/drift-check.sh`：共享文件比对脚本，退出码非 0 即存在漂移。