# AGENTS.md — turing-single-admin（单租户管理平台）

> 通用定制铁律、UI 规范、AI 同步规则与提交约定见**仓库根 AGENTS.md**；完整文档见 `wiki/`。本文件只记录本项目特有信息。
> **防膨胀**：本文件只留项目级事实与约束——通用规则落根 AGENTS，细则/先例落 wiki，步骤流程落 skill（见根 AGENTS「文档与能力分层」）；篇幅增长时先把细节下沉再继续追加。

## 项目结构

| 目录 | 说明 |
| --- | --- |
| `backend/` | RuoYi-Vue 3.9.2 后端（Java 17 + Spring Boot 4.1，端口 8080，MySQL `ry-vue` + Redis **db 1**，含 ruoyi-flowable 流程模块） |
| `frontend/` | Vben Admin 5.7 monorepo 前端（pnpm + turbo），业务应用 `apps/base-web`（dev 端口 5777） |

前端开发：`cd frontend && pnpm -F base-web dev`；代理 `/api` → `http://localhost:8080`。

## 后端要点

- 模块：ruoyi-admin / ruoyi-framework / ruoyi-system / ruoyi-common / ruoyi-quartz / ruoyi-generator / **ruoyi-flowable**（Flowable 8.0，启动自动建 ACT_* 表，接口前缀 `/flow/**`，权限标识 `flow:*`）。
- 初始化 SQL：直接导入 `backend/sql/base/ry_20261117.sql`（基础数据库，生产使用）或 `backend/sql/full/ry_20261117.sql`（全量数据库，基础 + 全部演示数据）；Quartz 表与定制菜单已并入主脚本，无需附加脚本。
- 数据源配置 `ruoyi-admin/src/main/resources/application-druid.yml`，Redis 在 `application.yml`（database 1）。
- 登录验证码开关：`sys_config` 表 `sys.account.captchaEnabled`，缓存于 Redis db 1 键 `sys_config:sys.account.captchaEnabled`（改库后需删缓存）。
- 新增业务模块：按根 AGENTS「业务功能开发」与 skill `/new-feature` 执行；范式见 `wiki/通用/业务开发指南.md`。

## 内置页面

登录、工作台首页、系统管理（用户/角色/菜单/部门/岗位/字典/参数/通知）、系统监控（在线用户/操作日志/登录日志/服务监控/缓存/**Quartz 定时任务**）、流程管理（流程模型 + bpmn-js 在线设计器、流程定义、流程实例、待办/已办/已发/抄送/消息/统一任务详情）、**采购管理**（采购申请审批演示，后续流程业务标准范式）。

## 与多租户项目的差异（同步时注意）

- 无租户/租户套餐/客户端/OSS/代码生成/demo 页面；无 `BaseServiceFrame.vue`。
- 定时任务用 Quartz（`monitor/job`），多租户用 SnailJob。
- 流程工作台与采购审批前端与多租户同构（统一任务详情页），后端按各自框架实现（本项目中 `ruoyi-flowable` + `ruoyi-admin` 域层，RuoYi 注解体系）。
- 后端为 RuoYi-Vue（非 Plus），无 SnailJob/Sa-Token 等 Plus 组件。