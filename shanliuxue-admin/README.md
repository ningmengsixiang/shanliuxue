# 闪留学运营管理端（shanliuxue-admin）

闪留学运营管理端独立业务工程，基于图灵软件工厂多租户模板（RuoYi-Vue-Plus 5.6.2 + Vben Admin 5.7）派生，承载运营后台、审核工作台、配置中心、数据看板与系统管理。

## 技术栈

- **后端**：RuoYi-Vue-Plus 5.6.2，Java 17 + Spring Boot 3.5，Sa-Token 认证，MyBatis-Plus，Flowable 流程引擎，SnailJob 调度；端口 **8085**；MySQL `shanliuxue_admin` + Redis（database 2）。
- **前端**：Vben Admin 5.7 monorepo（pnpm + turbo，antd + vxe-table），主应用 `apps/base-web`；开发端口 **5778**；接口前缀 `/api`，代理到 `http://localhost:8085`。

## 快速开始

```bash
# 1. 建库并导入初始化 SQL（基础库用于生产，全量库含演示数据）
mysql -h127.0.0.1 -uroot -proot -e "CREATE DATABASE IF NOT EXISTS shanliuxue_admin DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;"
mysql -h127.0.0.1 -uroot -proot --default-character-set=utf8mb4 shanliuxue_admin < backend/script/sql/full/ry_vue_5.X.sql

# 2. 启动后端
cd backend
mvn -q package -DskipTests
java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8085

# 3. 启动前端
cd frontend
pnpm install
VITE_API_TARGET=http://localhost:8085 pnpm -F base-web dev
```

默认账号：租户号 `000000`，账号 `admin`，密码 `admin123`。

## 文档导航

- **根 `AGENTS.md`**：AI 与开发者的强制约束、UI 铁律、业务开发与提交规则（必读）。
- **`wiki/`**：`项目说明`、`数据维护`、`业务模块` 台账，以及 `通用/` 下的架构总览、业务开发指南、UI 规范、开发环境、审批流程方案。
- **`.qoder/skills/`**：`new-feature`（业务功能开发流程）、`start-acceptance`（启动与验收）。
- **规范文档**：项目根目录《闪留学品牌规范.md》《闪留学设计规范.md》《闪留学 AI 开发测试验收整体规范.md》。
- **需求规格**：上级目录《闪留学运营管理端PRD_V1.1.md》《闪留学运营管理端技术方案与开发规格_TDD_V1.1.md》《闪留学运营管理端BDD验收与AI自主开发校验规范_V1.1.md》与 `admin_spec/` 机器可读规格包。

## 已内置能力

登录、工作台、系统管理（用户/角色/菜单/部门/岗位/字典/参数/通知/租户/租户套餐/客户端/OSS）、系统监控（在线用户/操作日志/登录日志/缓存/Admin 监控/SnailJob）、代码生成（仅保留上游页面，业务开发不使用）、示例、流程管理（模型/定义/实例/待办/已办）、采购审批演示。

## 派生后定制

- 品牌：闪留学电光黄 + 墨黑，主题 token 位于 `frontend/packages/@base/theme`，应用标题与命名空间位于 `frontend/apps/base-web/.env`，登录文案位于 `src/locales/langs/zh-CN/page.json`。
- 页面结构：业务页面放 `frontend/apps/base-web/src/views/<域>/<实体>/`；接口并入 `src/api/<域>.ts`；组件统一使用 `@base/ui-kit` 模板 + antd + vxe-table。
- 新增业务模块按 `/new-feature` 执行并登记 `wiki/业务模块.md`。