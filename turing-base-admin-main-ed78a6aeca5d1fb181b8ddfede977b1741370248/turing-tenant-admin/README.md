# turing-tenant-admin（多租户基础框架）

无业务的纯框架工程，可直接在此之上开发业务模块。通用规范见仓库根 `AGENTS.md` 与 `wiki/`。

- `backend/`：RuoYi-Vue-Plus 5.6.2（Spring Boot 3.5 多模块，含 ruoyi-flowable 流程模块与 SnailJob/Admin 监控扩展）
- `frontend/`：Vben Admin 5.7.0 monorepo（antd 版），保留品牌布局与系统管理页面，剥离全部业务代码

## 前端 frontend

- 主应用：`apps/base-web`（包名 `base-web`）
- 品牌与页面模板：`packages/@base/theme`（品牌色/设计 Token）、`packages/@base/ui-kit`（BasePage / BaseSearchTablePage / BaseServiceFrame 等封装）
- 内容区统一白底卡片、无页面标题，页面级操作放内容区左上角（全局 UI 规范见 `frontend/docs/UI规范.md` 与仓库根 `AGENTS.md`）
- 已内置页面：登录、工作台首页、系统管理（用户/角色/菜单/部门/岗位/字典/参数/通知/**租户/租户套餐/客户端/OSS**）、系统监控（在线用户/操作日志/登录日志/缓存/**Admin 监控/SnailJob**）、**代码生成**（tool/gen）、示例（demo）、**流程管理**（流程模型 + bpmn-js 在线设计器、流程定义、流程实例、待办/已办任务）
- 流程引擎：后端 `ruoyi-modules/ruoyi-flowable`（Flowable，支持多租户），接口前缀 `/flow/**`，权限标识 `flow:*`
- iframe 监控页地址：`.env` 的 `VITE_MONITOR_ADMIN_URL`（默认 9090/admin）、`VITE_SNAILJOB_URL`（默认 8800/snail-job）

## 编辑/详情形态约定（详见 frontend/docs/UI规范.md）

- **简单编辑/详情 → 弹窗（antd Modal）**，按字段数归档 `wrap-class-name="base-modal-sm|md|lg"`：sm（≤6 字段，1 列，640px）/ md（7–14 字段，2 列，1040px）/ lg（15–27 字段，3 列，clamp(1280px, 90vw, 1680px)，固定 80vh）；不再手写 `:width`
- 表单网格用标准类 `base-form-grid-1/2/3/4`，整行字段（textarea/富文本）加 `base-col-span-full`；表单控件一律与 Input 同宽（全局 CSS + adapter 已保证）
- 弹窗标题与底部按钮固定，只滚动中间内容区（全局 CSS 已实现）；`Modal.confirm` 与 `wrap-class-name="base-modal-raw"` 豁免
- **≥28 字段，或业务需通过浏览器地址（URL）访问，或数据量大到弹窗承载不适 → 独立详情页**（4 列表单 `base-form-grid-4`）；其余尽量用弹窗；流程设计器为整页
- 快捷审批 → 抽屉（Drawer，宽度走全局规则）
- 接口模式：`accessMode: 'backend'`，菜单由后端下发；开发代理 `/api` 默认 → `http://localhost:8082`，本机用 `VITE_API_TARGET` 覆盖为 8085

```bash
cd frontend
pnpm install
VITE_API_TARGET=http://localhost:8085 pnpm -F base-web dev   # dev 端口 5778
pnpm build
```

## 后端 backend

```bash
cd backend
# 1. 准备 MySQL(5.7+/8) 与 Redis
# 2. 导入 script/sql/base/ry_vue_5.X.sql(基础库, 生产用) 或 script/sql/full/ry_vue_5.X.sql(全量库, 基础 + 全部演示数据); SnailJob、定制菜单与 Flowable 菜单已并入主脚本
# 3. 修改 ruoyi-admin/src/main/resources/application-dev.yml 数据源与 Redis 配置
mvn spring-boot:run -pl ruoyi-admin -Dspring-boot.run.arguments=--server.port=8085
```

默认账号：admin / admin123

## 说明

- 登录页与主界面视觉沿用原项目定制（玫瑰红品牌色、header-sidebar-nav 布局、无标签栏），品牌名统一为「图灵软件工厂多租户平台」，可在 `apps/base-web/.env` 的 `VITE_APP_TITLE` 与 `src/preferences.ts` 中修改
- 与单租户项目（`../turing-single-admin`）共享 UI 基建，改动需按仓库根 AGENTS.md 同步规则双侧落地