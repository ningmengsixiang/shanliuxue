# AGENTS.md（闪留学运营管理端）

> 闪留学运营管理端是独立业务工程，派生自图灵软件工厂多租户标准项目（RuoYi-Vue-Plus 5.6.2 + Vben Admin 5.7）。**修改代码前先读本文件、对应 wiki 与任务相关规范。**

## 项目身份

| 项 | 值 |
| --- | --- |
| 项目名 | 闪留学运营管理端（shanliuxue-admin） |
| 前端根包名 | `shanliuxue-admin` |
| 后端框架 | RuoYi-Vue-Plus 5.6.2（Java 17 + Spring Boot 3.5 + Sa-Token + MyBatis-Plus） |
| 前端框架 | Vben Admin 5.7 monorepo（pnpm + turbo，antd + vxe-table，应用 `apps/base-web`） |
| 端口 | 后端 8085、前端 dev 5778、Spring Boot Admin 9090、SnailJob 8800 |
| 数据库 / 缓存 | MySQL `shanliuxue_admin`；Redis database 2 |
| 流程与调度 | Flowable（`ruoyi-flowable`）、SnailJob（`ruoyi-snailjob-server`） |
| 业务口径 | 首期平台统一租户运营；保留模板 `tenant_id` 机制，平台统一使用租户 `000000`，机构只作业务字段与二维码归属，不做机构级隔离（PRD V1.1 Q09） |

## 上游基线（禁止修改）

- 禁止修改 `frontend/packages/@core`、`frontend/packages/effects` 等 Vben 基线源码。
- 定制只走 `frontend/packages/@base/theme`（品牌 token 与全局 CSS）、`frontend/packages/@base/ui-kit`（页面基座与组件样式）、`frontend/apps/base-web/src/adapter`（应用适配层）。
- 颜色不写裸色值，一律经 `--base-*` CSS 变量或 `@base/theme` 常量；品牌规范见根目录《闪留学品牌规范.md》，Web 设计规范见《闪留学设计规范.md》。

## 前端铁律

1. **内容区统一白底、无页面标题**：浅色内容区是白色圆角卡片，页面内区块铺在白底上；不渲染页面级标题；页面级操作放内容区左上角 `.base-action-bar`，统计胶囊放 `#extra` 右侧。
2. **控件同宽**：表单控件（Select/TreeSelect/Cascader/DatePicker/InputNumber 等）与 Input 同宽 100%，`textarea` 除外；由 adapter 与 `@base/theme` 全局 CSS 保证，不在页面手写宽度。
3. **交互容器**：简单编辑/详情用弹窗，按字段数选 `wrapClassName="base-modal-sm|md|lg"`：sm（≤6 字段，1 列，640px）/ md（7–14 字段，2 列，1040px）/ lg（15–27 字段，3 列，clamp(1280px, 90vw, 1680px)）；快捷审批用 Drawer；≥28 字段、需 URL 直达或数据量大用独立详情页（4 列表单 `base-form-grid-4`）。弹窗标题与底部按钮固定，只滚动内容区。
4. **表单网格**：用 `base-form-grid-1/2/3/4`，整行字段加 `base-col-span-full`，不手写 grid 列数。
5. **详情入口**：列表主名称列做超链接，链接列固定为首个数据列；操作列不得为空，按权限收敛为「处理 / 编辑 / 查看 / 删除」，提交、撤回、审批等流程动作收进详情页。
6. **组件边界**：业务页面只使用 antd + `@base/ui-kit` 模板 + vxe-table Grid；`views/_core` 外禁止引用 `@vben/common-ui` 与 `@vben-core/**`（eslint 强制）。
7. **状态与脱敏**：状态列统一用 `BaseStatusTag`；列表默认脱敏，S2/S3/S4 字段查看明文走二次验证并写入敏感访问日志；导出含敏感字段走审批，文件带水印、24 小时有效、单次 ≤5 万行。
8. **流程状态展示**：走审批流程的单据，审批中必须显示当前节点（并行节点以「、」连接），流程结束/终止才显示终态。

## 业务开发（强制）

- 新功能一律按 `.qoder/skills/new-feature/SKILL.md` 执行；先定位同构历史功能（列表页 `views/system/post`、`views/system/notice`，多租户 `views/system/tenant` 等）整段复刻后裁剪。
- **不使用代码生成器**，不新增依赖、不新建共享包、不留无使用方字段/接口/配置。
- 后端：新业务模块放 `backend/ruoyi-modules/`（仿 `ruoyi-demo`，三处 pom 接线）；权限用 `@SaCheckPermission`，写操作加 `@Log` 与 `@RepeatSubmit`；domain extends `TenantEntity`，BO/VO + `BaseMapperPlus`；跨模块不直接改表。
- 数据落库闭环：DDL、菜单、字典、角色授权等必须数据同时追加 `backend/script/sql/base/ry_vue_5.X.sql` 与 `full/ry_vue_5.X.sql`；业务演示数据只入 `full/`；新菜单追加进 `sys_tenant_package.menu_ids` 并同步套餐；`sys_menu.component` 必须与 `views/` 路径一致；新图标名登记 `iconMap`。
- 需求与验收口径以 `docs/` 当前基线为准：`docs/01-requirements/PRD-002-admin.md` 1.1.0、`docs/02-design/SDD-001.md` 1.1.0、`docs/02-design/API-001.yaml` 1.2.0、`docs/02-design/DATA-001.md` 1.2.0、`docs/03-quality/BDD-001-*.feature`、`docs/03-quality/TC-001-admin.md`、`docs/03-quality/MATRIX.csv`；`docs/00-governance/` 下的 READINESS-003、CR-REG-001、PERMISSION-MAP-001 为准；提交说明必须携带需求编号，如 `feat(admin): 教师入驻审核 [REQ-ADM-###] [SC-###]`。
- **RBAC（2026-12-23 拍板）**：角色码 canonical 为 `superadmin / operation_lead / content_operator / content_auditor / certification_auditor / finance / customer_service / data_analyst / system_admin`（PRD legacy 旧码作废）；权限点以 `PERMISSION-MAP-001.md` 2.0 为准（131 个 F 点 = API-001 1.2.0 唯一非空 `x-permission` + `sys:export:apply`）；`sys_role.biz_data_scope` 限定行级数据范围；`sys:role:edit` 超管+系统管理员可编辑，服务层硬校验仅超管可改动超管/授予超管角色；`@SaCheckPermission` 必须与权限点逐一对应。
- **App 适配层（B2）**：App 专用接口 `/api/app/*` 在新增独立模块 `backend/ruoyi-modules/ruoyi-shlx-app` 承载（三处 pom 接线同 `ruoyi-demo` 范式），复用共享领域服务，不直接改其他模块的表；接口契约 `docs/02-design/API-002-app.yaml` 2.0.0，架构见 `docs/02-design/SDD-002-app.md` 2.0.0 与 `docs/02-design/APP-PACKAGE-MASTER-DESIGN-001.md`。
- **移动端三端全部原生**（iOS Swift+UIKit / Android Kotlin+Jetpack Compose / HarmonyOS ArkTS+ArkUI Stage）——Flutter 假设已撤销；App 不使用本工程前端栈（Vben）。
- 流程类业务参照 `ruoyi-business` 采购审批范式，接入 Flowable；待审批、审批记录与当前节点展示按 `wiki/通用/审批流程方案.md` 执行。

## 数据与演示规范

- 基础库 `sql/base/` 只含结构、配置种子与必须数据；全量库 `sql/full/` 是基础库 + 全部演示数据，二者结构/菜单/字典必须一致。
- 演示数据拟真命名（闪留学业务语境），禁止出现 `test`、`测试部门`、`XXX有限公司` 等痕迹；内置账号统一 `admin / admin123`（租户号 `000000`）。
- 业务演示数据只写全量库 SQL，运行期日常变更不回写 SQL；详细规则见 `wiki/数据维护.md`。

## 菜单图标

- 图标必须贴合业务语义（审核=shield-check、订单=receipt-text、汇款=landmark、看板=chart-no-axes-combined 等），禁止通用图标敷衍；同一项目可见菜单图标不得重复；新增图标名必须同步到 `frontend/apps/base-web/src/api/core/menu.ts` 的 `iconMap` 与种子 SQL。

## 验收与自动化

- 开发/改动类任务开始前，先让用户选择验收方式：① AI 无头浏览器自测；② AI 给出用例由用户自测；③ 完成后用户自测。用户已指定方式的，按指定方式执行。
- 常驻服务用 detached 启动：`(cd <目录> && nohup <命令> > <日志> 2>&1 < /dev/null &)`，用 `pgrep` 与端口探针确认存活，验收后按端口停进程。详见 `.qoder/skills/start-acceptance/SKILL.md`。
- 合并前必须通过 `pnpm lint && pnpm check:type` 与任务相关测试；依赖审计门禁必须为 0 漏洞（`pnpm audit --audit-level=high --registry=https://registry.npmjs.org`）；AI 开发的门禁、证据与报告要求见《闪留学 AI 开发测试验收整体规范》与 `scripts/ai-gates/run_all.sh`（`PYTHONPATH` 需含 pyyaml、openapi-spec-validator，结果必须 `ALL DOC GATES PASS`）。

## 文档与能力分层

| 层 | 位置 | 承载内容 |
| --- | --- | --- |
| rule | 本 `AGENTS.md` | 必须/禁止的声明式约束 |
| wiki | `wiki/` | 架构、环境、业务开发指南、UI 规范、审批流程方案 |
| skill | `.qoder/skills/` | `new-feature`、`start-acceptance` 操作流程 |
| 规范 | 项目根/`docs/` | 品牌规范、设计规范、AI 开发测试验收整体规范 |

- 文档内容与文件名用中文（`AGENTS.md`、`README.md` 文件名例外）；文档超过约 150 行时把细则沉入 wiki，不把过程记录写进 rule。

## 提交约定

- Conventional Commits：`feat:` / `fix:` / `docs:` / `refactor:`，scope 用 `admin`、`backend`、`frontend`、`docs`；例：`feat(admin): 新增院校库列表 [ADM-M04-01]`。
- 不得跳过 pre-commit 的 lint 与类型检查；不提交密钥、明文敏感数据或本地环境密码。

## 环境速查

- 本机：macOS，JDK 17+（本机为 JBR 21，需验证兼容）、Maven 3.9、Node 22、pnpm 10、MySQL 8、Redis 7；开发库 `shanliuxue_admin`，本机账号见 `wiki/通用/开发环境.md`。
- 默认登录：租户号 `000000`，账号 `admin`，密码 `admin123`。