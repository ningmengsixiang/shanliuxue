---
name: new-feature
description: 在 shanliuxue-admin 上开发业务功能（业务表 + 后端 CRUD + 菜单权限 + ui-kit 前端页面）。当用户要求新增业务模块、业务功能、CRUD 页面，或按 PRD/TDD/BDD 落地需求时使用。
---

# 业务功能开发（闪留学运营管理端）

## 概述

本工程为独立业务工程，业务直接叠加在模板框架上。约束见根 `AGENTS.md`；模板 API、范式路径与后端写法见 `wiki/通用/业务开发指南.md`；UI 细则见 `wiki/通用/UI规范.md`。本 skill 只编排执行顺序与检查点。

开工前必读：根 `AGENTS.md` → `wiki/通用/业务开发指南.md` → 对应 PRD/TDD/BDD 与《闪留学 AI 开发测试验收整体规范》→ 《闪留学设计规范》。

## 第 0 步：定范围与选型

1. 从需求编号出发（如 `ADM-M03-02`）拉取 BDD 用例、接口语义、数据字典与敏感级，确认 DoR（见 AI 开发测试验收整体规范）。
2. 需求建模：实体名、字段清单（字段数决定弹窗档位）、状态/枚举（是否走字典）、导入导出、树形、快捷审批、是否走审批流程。
3. 交互容器（细则见 UI 规范）：
   - ≤6 字段 → `base-modal-sm` + `base-form-grid-1`；7–14 → `md` + `grid-2`；15–27 → `lg` + `grid-3`；
   - ≥28 字段、需 URL 访问或数据量大 → 独立详情页（`BasePage` + `base-form-grid-4`）；
   - 快捷审批 → Drawer。
4. 定位复刻对象（读历史功能，整段复刻后裁剪）：
   - 列表页：`views/system/post`（sm 弹窗）、`views/system/notice`、`views/system/dept`（md 弹窗）；lg 弹窗 `views/system/tenant`；独立详情页 `views/tool/gen/editTable`；树表 `views/demo/tree`。
   - 后端：`SysPost` 家族（`domain / bo / vo / mapper / service / controller`）。
   - 前端公共能力：`@base/ui-kit` 模板与 `BaseStatusTag`、`api/system/dict.ts`、`api/core/menu.ts` 的 `iconMap`。
5. 复刻决策：整文件复刻 → 重命名包/类/权限串/表名 → 删除不需要的字段/按钮/接口；保持模板用法与注解结构。

## 第 1 步：数据、菜单与字典（先行落库）

1. 建表：含 `tenant_id`、`create_dept`、`create_by`、`create_time`、`update_by`、`update_time`、`del_flag`、`remark`（按需）；状态/枚举用英文编码，金额/积分/时间类型按 TDD 约定。
2. `sys_menu`：目录（M）+ 菜单（C）+ 按钮（F：查询/新增/修改/删除/导出/业务动作）；`component` 与 `views/` 路径一致；图标贴合语义且不重复，新增图标登记 `iconMap`。
3. SQL 落位：DDL、菜单、角色授权、字典同时追加 `backend/script/sql/base/ry_vue_5.X.sql` 与 `full/ry_vue_5.X.sql`；菜单追加进 `sys_tenant_package.menu_ids`；演示数据只入 `full`。
4. 字典写 `sys_dict_type` / `sys_dict_data`（`tenant_id = '000000'`）。
5. 执行到本地库（`shanliuxue_admin`）；业务演示数据只落 `full` SQL，不写 `base`。

## 第 2 步：后端

1. 新业务模块放 `backend/ruoyi-modules/ruoyi-shlx-<域>`（仿 `ruoyi-demo`）；三处 pom 接线：`backend/pom.xml`（dependencyManagement）、`ruoyi-modules/pom.xml`（modules）、`ruoyi-admin/pom.xml`（dependencies）。
2. 写法（照 `SysPostController` 家族）：
   - domain `@TableName` + extends `TenantEntity`；BO extends `BaseEntity` + `@AutoMapper` 校验；VO implements Serializable；
   - Mapper extends `BaseMapperPlus<Entity, Vo>` + LambdaQueryWrapper；
   - Controller extends `BaseController`，`@SaCheckPermission("shlx:xxx:yyy")` + `@Log` + `@RepeatSubmit`；分页入参 `PageQuery`，返回 `TableDataInfo.build(page)`；
   - 状态机用条件更新/乐观锁，冲突返回业务错误码；敏感字段脱敏、二次验证、访问日志按 PRD 与设计规范接入。
3. 走审批流程的业务：按 `ruoyi-business` 采购审批范式，业务表含流程字段、Flowable BPMN、监听器回写、当前节点批量展示（见 `wiki/通用/审批流程方案.md`）。
4. 每个写接口补齐权限负向、脱敏、审计断言所需的测试落点；不得输出明文敏感数据到日志。

## 第 3 步：前端

1. API：在 `apps/base-web/src/api/<域>.ts` 追加接口与类型，统一 `import { requestClient } from '#/api/request'`；列表返回 `{ items, total }`，空参数用 `|| undefined` 清洗。
2. 页面：`apps/base-web/src/views/<模块>/<实体>/index.vue`：
   - `<BaseSearchTablePage :form-options="formOptions" :grid-options="gridOptions">`，类型来自 `#/adapter/form` 与 `#/adapter/vxe-table`；
   - grid：`height:'auto'`、`keepSource:true`、`pagerConfig:{}`、`toolbarConfig:{custom:true,refresh:true}`，`proxyConfig.ajax.query: async ({ page }, formValues) => ...`；
   - `#actions` 放页面级操作；状态列用 `BaseStatusTag`；审批中显示当前节点（`currentNodeName`）；列表默认脱敏；
   - 主名称列超链接进入详情；操作列按权限收敛。
3. 弹窗：antd `Modal`（禁用 `useVbenModal`），`v-model:open` + `wrap-class-name="base-modal-sm|md|lg"` + `Form layout="vertical"` + `base-form-grid-1/2/3`；删除用 `Modal.confirm`。
4. 独立详情页：`BasePage` + `base-form-grid-4`，操作按钮放左上 `.base-action-bar`。
5. 字典：`getDictsApi(dictType)` 转 options，不写死可维护枚举。
6. 路由由后端下发，不新增前端路由文件；隐藏详情页也需 `sys_menu` 记录。

## 第 4 步：验收与完工登记

1. 测试方式按开工前用户三选一执行（AI 无头浏览器自测 / 输出用例由用户自测 / 用户自测）。
2. 所有方式均执行：`cd frontend && pnpm lint && pnpm check:type`；后端 `mvn -q -DskipTests compile`；相关单测与 BDD 用例。
3. 敏感、权限、导出、状态机等变更按 AI 开发测试验收整体规范补齐证据与 Validation Report。
4. 完工后在 `wiki/业务模块.md` 登记一行（模块 / 需求编号 / 业务表 / 菜单路径 / 页面路径 / 状态）。

## 完工自检

- [ ] 未新增 npm / maven 依赖（确需新增已按依赖版本基线验证）
- [ ] 未新建重复组件、工具、请求封装
- [ ] 无未使用字段、接口、菜单、按钮、配置
- [ ] 复刻残留清理干净（旧类名、权限串、接口路径、菜单 component）
- [ ] 流程业务审批中显示当前节点，结束/终止显示终态
- [ ] SQL 已同时更新 base/full 并落本地库；演示数据拟真、图标已登记 iconMap
- [ ] 已通过 lint、typecheck 与对应验证，更新 `wiki/业务模块.md`

## 资源

- `wiki/通用/业务开发指南.md`
- `wiki/通用/开发环境.md`
- `wiki/通用/UI规范.md`
- `wiki/通用/审批流程方案.md`
- 《闪留学 AI 开发测试验收整体规范.md》