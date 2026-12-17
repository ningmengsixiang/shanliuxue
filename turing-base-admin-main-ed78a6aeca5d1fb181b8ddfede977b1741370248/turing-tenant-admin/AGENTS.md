# AGENTS.md — turing-tenant-admin（多租户管理平台）

> 通用定制铁律、UI 规范、AI 同步规则与提交约定见**仓库根 AGENTS.md**；完整文档见 `wiki/`。本文件只记录本项目特有信息。
> **防膨胀**：本文件只留项目级事实与约束——通用规则落根 AGENTS，细则/先例落 wiki，步骤流程落 skill（见根 AGENTS「文档与能力分层」）；篇幅增长时先把细节下沉再继续追加。

## 项目结构

| 目录 | 说明 |
| --- | --- |
| `backend/` | RuoYi-Vue-Plus 5.6.2 后端（Java 17 + Spring Boot 3.5，本机约定端口 **8085**，MySQL `ry-plus` + Redis） |
| `frontend/` | Vben Admin 5.7 monorepo 前端（pnpm + turbo），业务应用 `apps/base-web`（dev 端口 5778） |

前端开发：`cd frontend && pnpm -F base-web dev`；代理 `/api` 默认 → `http://localhost:8082`，本机用 `VITE_API_TARGET=http://localhost:8085` 覆盖。后端 application.yml 默认 8080，本机启动加 `--server.port=8085`。

## 后端要点

- 模块：ruoyi-admin / ruoyi-common / ruoyi-modules（ruoyi-system / ruoyi-generator / ruoyi-job / ruoyi-demo / **ruoyi-flowable** / **ruoyi-business**）/ ruoyi-extend（**ruoyi-monitor-admin** Spring Boot Admin，端口 9090；**ruoyi-snailjob-server**，端口 8800）。
- 初始化 SQL：直接导入 `backend/script/sql/base/ry_vue_5.X.sql`（基础数据库，生产使用）或 `backend/script/sql/full/ry_vue_5.X.sql`（全量数据库，基础 + 全部演示数据）；SnailJob、定制菜单与 Flowable 菜单已并入主脚本，无需附加脚本。
- 数据源/Redis 配置在 `ruoyi-admin/src/main/resources/application-dev.yml`。
- 前端 iframe 监控页地址由 `.env` 的 `VITE_MONITOR_ADMIN_URL`（9090/admin）与 `VITE_SNAILJOB_URL`（8800/snail-job）控制。
- 新增业务模块：按根 AGENTS「业务功能开发」与 skill `/new-feature` 执行；新模块放 `ruoyi-modules`（仿 `ruoyi-demo`，三处 pom 接线），范式见 `wiki/通用/业务开发指南.md`。
- 流程业务按采购标准：走审批流程的业务以采购审批为范式（`ruoyi-business` 的 `PurchaseRequest*` 家族 + `purchase_approval` BPMN + 前端 `views/business/purchase/**`），业务页签 / FlowTabValidator、节点配置、当前节点展示与演示数据规则见根 AGENTS 与《审批流程方案》。

## 内置页面

登录、工作台首页、系统管理（用户/角色/菜单/部门/岗位/字典/参数/通知 + **租户/租户套餐/客户端/OSS**）、系统监控（在线用户/操作日志/登录日志/缓存/**Admin 监控**/**SnailJob**）、**代码生成**（tool/gen）、**示例**（demo）、流程管理（模型/定义/实例/待办/已办/已发/抄送/消息/统一任务详情）、**采购管理**（采购申请审批演示）。

## 与单租户项目的差异（同步时注意）

- 独有 `BaseServiceFrame.vue`（iframe 服务页基座）与租户/客户端/OSS/代码生成/demo 页面。
- 定时任务用 SnailJob（`monitor/snailjob`），单租户用 Quartz（`monitor/job`）。
- 后端为 RuoYi-Vue-Plus（Sa-Token、多租户 sys_tenant、SnailJob 等），与单租户 RuoYi-Vue 接口/权限标识不完全相同，页面 API 层各自维护；审批流程后端在 `ruoyi-modules/ruoyi-flowable` + `ruoyi-business`，前端与 BPMN 与单租户同构。