# turing-single-admin（单租户基础框架）

无业务的纯框架工程，可直接在此之上开发业务模块。

- `backend/`：RuoYi-Vue 3.9.2（Spring Boot 多模块，Gitee 官方源码，未做业务改动）
- `frontend/`：Vben Admin 5.7.0 monorepo（antd 版），保留品牌布局与系统管理页面，剥离全部业务代码

## 前端 frontend

- 主应用：`apps/base-web`（包名 `base-web`）
- 品牌与页面模板：`packages/@base/theme`（品牌色/设计 Token）、`packages/@base/ui-kit`（BasePage / BaseSearchTablePage 等封装）
- 内容区统一白底卡片、无页面标题，页面级操作放内容区左上角（全局 UI 规范见 `frontend/docs/UI规范.md` 与仓库根 `AGENTS.md`）
- 已内置页面：登录、工作台首页、系统管理（用户/角色/菜单/部门/岗位/字典/参数/通知）、系统监控（在线用户/操作日志/登录日志/服务监控/缓存/定时任务）、**流程管理**（流程模型 + bpmn-js 在线设计器、流程定义、流程实例、待办/已办任务）
- 流程引擎：后端 `ruoyi-flowable` 模块（Flowable 8.0，支持 Spring Boot 4），启动时自动建 ACT_* 表；接口前缀 `/flow/**`，权限标识 `flow:*`

## 编辑/详情形态约定（详见 frontend/docs/UI规范.md）

- **简单编辑/详情 → 弹窗（antd Modal）**，按字段数归档 `wrap-class-name="base-modal-sm|md|lg"`：sm（≤6 字段，1 列，640px）/ md（7–14 字段，2 列，1040px）/ lg（15–27 字段，3 列，clamp(1280px, 90vw, 1680px)，固定 80vh）；不再手写 `:width`
- 表单网格用标准类 `base-form-grid-1/2/3/4`，整行字段（textarea/富文本）加 `base-col-span-full`；表单控件一律与 Input 同宽（全局 CSS + adapter 已保证）
- 弹窗标题与底部按钮固定，只滚动中间内容区（全局 CSS 已实现）；`Modal.confirm` 与 `wrap-class-name="base-modal-raw"` 豁免
- 角色编辑为「表单 + 权限树」双栏宽弹窗（lg 档豁免自定义网格）；字典数据管理为 lg 弹窗内含表格
- **≥28 字段，或业务需通过浏览器地址（URL）访问，或数据量大到弹窗承载不适 → 独立详情页**（4 列表单 `base-form-grid-4`）；其余尽量用弹窗；流程设计器为整页
- 快捷审批 → 抽屉（Drawer，宽度走全局规则）
- 接口模式：`accessMode: 'backend'`，菜单由后端下发；开发代理 `/api → http://localhost:8080`

```bash
cd frontend
pnpm install
pnpm dev        # 等价于 turbo dev；只起主应用可用 pnpm --filter=base-web dev
pnpm build
```

## 后端 backend

```bash
cd backend
# 1. 准备 MySQL(5.7+/8) 与 Redis
# 2. 导入 sql/base/ry_20261117.sql(基础库, 生产用) 或 sql/full/ry_20261117.sql(全量库, 基础 + 全部演示数据); Quartz 表与定制菜单已并入主脚本
# 3. 修改 ruoyi-admin/src/main/resources/application-druid.yml 数据源、application.yml Redis 配置
mvn spring-boot:run -pl ruoyi-admin
```

默认账号：admin / admin123

## 说明

- 登录页与主界面视觉沿用原项目定制（玫瑰红品牌色、header-sidebar-nav 布局、无标签栏），品牌名统一为「单租户管理平台」，可在 `apps/base-web/.env` 的 `VITE_APP_TITLE` 与 `src/preferences.ts` 中修改
- 登录页插画 `apps/base-web/public/home/login-hero.webp` 与 Logo `public/home/logo.png` 为占位资源，请按新业务替换
- 与多租户项目（`../turing-tenant-admin`）共享 UI 基建，改动需按仓库根 AGENTS.md 同步规则双侧落地
