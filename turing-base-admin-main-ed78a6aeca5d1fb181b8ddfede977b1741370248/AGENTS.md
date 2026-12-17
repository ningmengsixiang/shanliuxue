# AGENTS.md（通用）

图灵标准项目 monorepo：两套基于 RuoYi 的标准系统共用同一套前端定制铁律与 UI 规范，由 AI 按本文件规则同步维护。**修改任一项目前先读本文件与对应项目级 AGENTS.md。**

## 仓库结构

| 目录 | 项目 | 后端 | 端口（后端 / 前端 dev） | 数据库 |
| --- | --- | --- | --- | --- |
| `turing-single-admin/` | 单租户管理平台 | RuoYi-Vue 3.9.2（Java 17 + Spring Boot 4.1） | 8080 / 5777 | MySQL `ry-vue` |
| `turing-tenant-admin/` | 多租户管理平台 | RuoYi-Vue-Plus 5.6.2（Java 17 + Spring Boot 3.5） | 8085 / 5778 | MySQL `ry-plus` |
| `wiki/` | 项目 Wiki：`通用/`（派生时保留改写）与 `标准项目/`（派生时整删） | — | — | — |

两项目前端均为 Vben Admin 5.7 monorepo（pnpm + turbo），业务应用 `apps/base-web`，`accessMode: 'backend'` 菜单由后端下发。老仓库（Codeup `turing-single-admin` / `tenant-hub`）已归档，不再使用。

## 前端定制铁律（两项目一致）

- **禁止修改** `frontend/packages/@core`、`frontend/packages/effects` 等 vben 基线源码。
- 定制一律走：`frontend/packages/@base/ui-kit`（组件封装 + 全局组件样式）、`frontend/packages/@base/theme`（品牌 token + 全局 CSS）、`apps/base-web/src/adapter`（应用适配层）。
- 颜色不写裸色值，一律经 `--base-*` CSS 变量或 `@base/theme` 常量。

## 核心 UI 规范（两项目强制一致，详见各项目 frontend/docs/UI规范.md 与 wiki/通用/UI规范.md）

1. **内容区统一白底、无页面标题**：浅色模式内容区（main）为白色圆角卡片，页面内所有区块铺在白底上，禁止半透玻璃卡片透出渐变底色；所有内容区不渲染页面级标题（模板已移除 `title` prop），页面级操作放内容区左上角 `.base-action-bar`，统计胶囊经 `#extra` 与操作按钮渲染在同一行右侧。
2. **控件同宽**：表单内所有控件（Select/TreeSelect/Cascader/DatePicker/InputNumber 等）与 Input 同宽（100%）、宽度不随内容变化；textarea 除外。已由 adapter 注册样式 + `@base/theme` 全局 CSS 保证，页面不要再手写宽度。
3. **交互容器选型**：
   - 简单编辑/详情 → **弹窗**（antd Modal），按字段数归档 `wrapClassName="base-modal-sm|md|lg"`：
     | 档位 | 字段数 | 列数 | 宽度 | 高度 |
     | --- | --- | --- | --- | --- |
     | sm | ≤6 | 1 列 | 640px | 自适应，上限 80vh |
     | md | 7–14 | 2 列 | 1040px | 自适应，上限 80vh |
     | lg | 15–27 | 3 列 | clamp(1280px, 90vw, 1680px) | 固定 80vh |
   - 快捷审批 → **抽屉**（Drawer）。
   - 少量记录的关联分配（如用户分配角色）→ **弹窗**（lg 档，摘要 + 勾选表格）。
   - ≥28 字段，或业务需通过浏览器地址（URL）访问，或数据量大到弹窗承载不适 → **独立详情页**：4 列表单（`base-form-grid-4`），操作按钮放左上角，内容区滚动；其余尽量用弹窗（分步编辑、树表联动等交互形态不是判据）。
4. **弹窗结构**：标题与底部按钮固定，只滚动中间内容区（全局 CSS 已实现）。
5. **表单网格**：用标准类 `base-form-grid-1/2/3/4`，整行字段（textarea/富文本）加 `base-col-span-full`；不要手写 grid 列数。
6. **豁免**：`Modal.confirm/info/success` 不受尺寸规则影响；特殊弹窗用 `wrapClassName="base-modal-raw"` 整窗豁免；复杂双栏布局（如角色编辑的基本信息+权限树）可保留自定义网格，需在代码注释说明。
7. **组件选型边界**：业务页面可视层只有一套设计语言——antd（控件/弹窗/提示，主题经 ConfigProvider + `--base-*` 注入）+ `@base/ui-kit` 页面模板 + vxe-table Grid（经 `@vben/plugins` 适配，与 antd token 对齐）。`views/_core` 之外的业务代码禁止引用 `@vben/common-ui` 组件（VbenButton/VbenInput/useVbenModal/useVbenDrawer 等）与 `@vben-core/**`——shadcn 风格不吃品牌 token，混入即破坏白底卡片/控件同宽/弹窗分档；已由 `frontend/eslint.config.mjs` 的 `no-restricted-imports` 强制，选型细则见 UI规范第 9 节。
8. **详情入口走名称超链接，操作列导航化**：列表行详情入口统一放主名称列（流程名称/单据标题等）超链接，点击打开详情弹窗或跳转详情页；链接列固定为首个数据列（序号/勾选列之后）；操作列不得为空，按权限收敛为「处理」（本人待办→任务详情）、「编辑」（本人草稿/退回单→详情页再编辑）、「查看」（其余兜底）、「删除」（仅草稿本人/管理员）；提交、撤回、重新提交、审批等直接执行流程的动作一律收进详情页，禁止放列表行；列宽贴合实际按钮数。

## 派生业务项目（强制）

- **流程入口**：从标准项目复制派生独立业务项目（新仓库/新目录）必须按 skill `fork-project` 执行；复制范围与外层资产处置矩阵见 `wiki/标准项目/派生项目.md`。
- **只复制选中主体**：派生时复制选中标准项目的 `backend`、`frontend` 到新项目根（多租户 `turing-tenant-admin` / 单租户 `turing-single-admin`），另一项目内容一律不带。外层文档（根 AGENTS、README、lefthook、wiki、skills）复制为**改写底稿**，必须按矩阵逐项改写，禁止原样保留。
- **派生即单项目**：新项目文档只描述自身；`wiki/标准项目/` 整目录（同步规则 / 派生项目 / 演示数据规范 / 两项目说明页）与 `sync-check`、`fork-project` skill 必须删除，「本地库即全量库」约束随之改写为「业务演示数据只入全量库 SQL」（SQL 目录约定，见 `wiki/标准项目/派生项目.md`）；品牌名、前端根包名（`frontend/package.json` 的 `name`）、数据库名、端口、缓存命名空间按新项目替换。
- **验证**：派生完成后执行改写后的 `/start-acceptance` 与前端 `pnpm lint && pnpm check:type`，并 grep 清查另一项目名、端口与特有术语的残留。

## 业务功能开发（强制）

- **流程入口**：新增业务模块/业务页面一律按 skill `new-feature`（`/new-feature`）执行；范式页面、模板 API、两套后端对照见 `wiki/通用/业务开发指南.md`。
- **范式复刻、先搜后写**：新功能先定位同构历史功能（列表页 `views/system/post`/`notice`，多租户 `system/tenant`），整段复刻其前后端结构后按需求裁剪；页面骨架只用 `@base/ui-kit` 模板（BaseSearchTablePage / BaseListPage / BaseCardPage / BasePage）+ antd + vxe-table；API 并入既有 `api/<域>.ts` 域文件；已有组件、工具、字典、图标一律复用，禁止自造请求封装/公共组件/全局样式。
- **不走代码生成器**：两项目生成器（`ruoyi-generator` / `tool:gen`）产物不符合本仓库规范（前端 Element Plus 风格、后端仍需重写、菜单 SQL 需并入种子），业务开发不使用，一律参照历史功能复刻。
- **后端分项目范式**（禁止混用）：单租户用 `@PreAuthorize("@ss.hasPermi(...)")` + `@Log` + `startPage()/getDataTable()`，domain extends `BaseEntity`，Web 层放 `ruoyi-admin`、其余放 `ruoyi-system`；多租户用 `@SaCheckPermission` + BO/VO + `BaseMapperPlus`，domain extends `TenantEntity`（租户隔离交框架），新模块放 `ruoyi-modules`（仿 demo，三处 pom 接线）。
- **落库闭环**：业务表 DDL 与菜单/字典等必须数据同时追加基础库（`sql/base/`，生产使用）与全量库（`sql/full/`，含演示数据）两份主脚本，业务/演示数据只追加全量库；菜单与授权同样写入两份主脚本，不新增其他 SQL 文件；`sys_menu.component` 必须与 `views/` 文件路径一致（否则路由被丢弃）；新图标名登记两项目 `iconMap`；多租户菜单追加进 `sys_tenant_package.menu_ids` 并「同步套餐」，字典以 000000 租户为母版并「同步租户字典」。
- **流程业务状态展示**：走审批流程的业务单据，列表状态列在「审批中」时必须显示当前流程节点（如「部门经理审批」，并行节点以「、」连接），流程结束/终止才显示终态；任务详情运行中同样显示实例当前节点，禁止只显示笼统「审批中 / 运行中」。接入方式见 `wiki/通用/审批流程方案.md` 第 2.7 节。
- **不引入多余代码**：不新增依赖、不新建共享包、不留无使用方的字段/接口/配置；演示数据按「演示数据规范」拟真。确需新增后端依赖时，必须按 `wiki/通用/依赖版本基线.md` 选 Boot 世代坐标（单租户 Boot 4 / 多租户 Boot 3，禁止跨世代混用），并按其校验流程验证。
- **验收**：测试方式按开工前用户所选（见「验收与自动化」）执行；浏览器实测时覆盖完整 CRUD 与权限（多租户加测租户隔离）；改动项目通过 `pnpm lint && pnpm check:type`；登录态验收用 `/start-acceptance`。

## 菜单图标规范（强制）

- **贴合语义**：图标必须表达菜单业务含义（待办=inbox、已办=check-check、日志=scroll-text、租户=building 类、监控=gauge 等），禁止用 edit/list/form/guide 等通用图标敷衍语义。
- **尽量不重复**：同一项目内可见菜单（M/C 目录与页面）图标不得重复；新增菜单先查 `sys_menu` 现有图标与 iconMap，冲突时换语义更准的图标。
- **统一映射**：RuoYi 图标名 → iconify（lucide）一律经 `frontend/apps/base-web/src/api/core/menu.ts` 的 `iconMap`；未注册的名字会落默认 folder 图标，**新增图标名必须同时登记 iconMap**。
- **双侧一致**：iconMap 基线两项目逐字一致（列入共享同步清单）；同语义菜单跨项目使用同一图标名。
- **落地同步**：改图标需同时更新数据库 `sys_menu` 与后端种子 SQL（`backend/sql/` 或 `backend/script/sql/`），保证新装环境一致。

## 演示数据规范（强制）

- **拟真命名**：内置租户/公司/部门/角色/用户/岗位/公告必须像真实企业数据——沿用「图灵软件工厂」「山东图灵软件技术有限责任公司」「图灵 / 库克 / 黄仁勋 / 马斯克」等人设；禁止出现「测试部门」「测试员」「XXX有限公司」「若依」「疯狂的狮子」「test / test1」「example」等测试或上游痕迹。
- **账号统一**：内置账号统一 admin / admin123（演示人员同密码），不得以 test 类账号充数。
- **基础库 / 全量库双份**：每项目 SQL 目录固定两层——`sql/base/`（基础数据库，结构 + 必须数据，生产使用）与 `sql/full/`（全量数据库，基础 + 全部演示数据，与本地/测试库等价）；模块附加脚本（Quartz / SnailJob / 定制菜单 / 流程）已并入两份主脚本，一套库只导一个文件。建表与菜单/字典/权限/内置组织账号等必须数据同时入 `base/` 与 `full/`；一切演示数据——业务表演示行、演示定时任务（`sys_job` / `sj_job` 定义）、演示流程等——只入 `full/`，不新增其他 SQL 文件。**全量库为本地库完整副本、零排除项**（含 Flowable 引擎表 `ACT_*`/`FLW_*` 与运行期日志 `sys_oper_log`/`sys_logininfor` 的结构与数据）。
- **本地库即全量库**：标准项目本地数据库与全量库 SQL 必须等价——任何本地数据改动（含新增的演示/业务数据）必须复刻进全量库 SQL（`sql/full/` 主脚本）；禁止只改库不落 SQL，换机器/重装环境以全量库为基线。本条派生时改写为「业务演示数据只入全量库 SQL」；完整数据清单见 `wiki/标准项目/演示数据规范.md`。

## 验收与自动化（强制）

- **测试方式先问用户（三选一）**：开发/改动类任务接到后、动手前，先让用户选择验收方式——① AI 无头浏览器自测；② AI 完成后给出测试用例、用户自测；③ 完成后完全由用户自测。**禁止不询问就默认开无头浏览器自测**；用户已在任务中指明方式的，按指定方式执行。
- **常驻服务 detached 启动（强制）**：后端、前端 dev 等长驻进程一律 `(cd <目录> && nohup <命令> > <日志> 2>&1 < /dev/null &)` 脱离启动，禁止用受限时管理的后台任务（默认 10 分钟即被终止，表现为「服务自动停了」）；启动后以 `pgrep` + 端口探针确认存活，验收结束后按端口找 PID 停止。详见 skill `start-acceptance`。
- 执行需要登录后验证的任务（如 `/start-acceptance`）时，可临时关闭系统验证码；任务结束必须恢复开启并清理相关缓存，操作步骤见 skill `start-acceptance`。

## AI 同步规则（强制）

两项目共享同一套 UI 基建。**改动下列共享文件时，必须在同一任务内把等效改动同步到另一项目**（除非属于「已知合理差异」），并分别通过两项目的 lint 与类型检查：

| 共享文件（各项目内相对路径） | 说明 |
| --- | --- |
| `frontend/packages/@base/ui-kit/src/styles/components.css` | 弹窗分档 / 表单网格 / 白底卡片等全局组件样式 |
| `frontend/packages/@base/theme/src/index.css` | 品牌 token、控件等宽、内容区白底全局 CSS |
| `frontend/apps/base-web/src/adapter/component/index.ts` | 组件注册 + 等宽样式注入 |
| `frontend/eslint.config.mjs` | 组件选型边界 lint（业务视图禁 `@vben/common-ui` / `@vben-core`） |
| `frontend/apps/base-web/src/api/core/menu.ts` 的 `iconMap` 段落 | 菜单图标名 → iconify 映射（其余路由转换逻辑各自维护） |
| `frontend/packages/@base/ui-kit/src/components/BasePage.vue`、`components/types.ts` | 页面基座（无 title prop） |
| `frontend/packages/@base/ui-kit/src/templates/`（BaseSearchTablePage / BaseListPage / BaseCardPage / types.ts） | 页面模板 |
| `frontend/apps/base-web/src/components/UserPickerModal.vue` + `api/system.ts` 的 `getUserPickerApi` 段落 | 通用选人弹窗（机构树 + 人员过滤/搜索）与配套接口（后端 `GET /system/user/picker` 双侧各实现） |
| `frontend/docs/UI规范.md` | UI 规范文档（第 7 节迁移对照表允许各自维护） |

同步流程：改 A 项目 → 对照清单逐文件同步 B 项目 → 两项目分别 `pnpm lint && pnpm check:type` → 一次提交内包含两侧改动（scope 分别标注）。新增共享能力（如新模板/新全局类）同样双侧落地。

**已知合理差异（不需要同步）**：

- 多租户独有：`BaseServiceFrame.vue`（iframe 服务监控页）、租户/租户套餐/客户端/OSS/代码生成/demo 页面、`monitor/admin`、`monitor/snailjob`。
- 单租户独有：`monitor/job`（Quartz 定时任务）；多租户用 SnailJob。
- 流程工作台（`views/flowable/**`、`store/flow-badge.ts`、`api/flowable.ts`）与采购审批演示模块（`views/business/purchase/**`、`api/purchase.ts`）为两项目共享同构基线，改动需双侧同步；后端按各自框架分别实现（单租户 RuoYi 注解体系，多租户 Sa-Token + BO/VO + `ruoyi-business`）。
- 后端框架、端口、数据库、SQL 脚本、菜单数据各自独立。
- 品牌文案（`VITE_APP_TITLE` 等）各自独立。

完整清单与操作细节见 `wiki/标准项目/同步规则.md`。

## 文档规范（强制）

- 所有文档类文件（不涉及代码的说明、规范、Wiki 等）**内容与文件名一律使用中文**，如 `wiki/通用/架构总览.md`、`frontend/docs/UI规范.md`；新建文档直接按中文命名，引用文档时使用中文文件名。
- 例外：`AGENTS.md`、`README.md` 为 AI 工具与代码平台约定识别的文件名，保留英文命名，内容仍用中文。
- 代码、配置、组件/目录命名不受此条约束。

## 文档与能力分层（强制）

| 层 | 位置 | 承载内容 | 加载方式 |
| --- | --- | --- | --- |
| rule | 根 / 各项目 `AGENTS.md` | 声明式约束（铁律、规范、同步义务、提交约定） | 每次会话自动加载 |
| wiki | `wiki/通用/`、`wiki/标准项目/` | 声明式知识（架构、环境事实、项目说明、规范同源文本）；通用/ 派生时保留改写，标准项目/ 派生时整删 | 按需查阅 |
| skill | `.qoder/skills/` | 命令式流程（怎么做：步骤、命令、脚本） | 场景触发或 `/名称` 调用 |
| 项目 docs | 各项目 `frontend/docs/` | 随子项目走的权威规范文本（受 lint 管理） | 按需查阅 |

- 归位判据：**「必须/禁止」的约束落 rule；「是什么」的事实落 wiki；「怎么做」的步骤流程落 skill**，三者不混写。wiki 引用流程时只留 skill 指针，不重复步骤。
- **防膨胀**：根 AGENTS 只留「判据级」约束（必须/禁止 + 一句解释），细则、先例、清单沉 wiki，步骤沉 skill。根 AGENTS 超过约 150 行时先把细节下沉再继续追加；`/sync-check` 顺带报告各 AGENTS 行数。
- 现有项目 skill：`new-feature`（业务功能开发流程）、`fork-project`（派生独立业务项目）、`start-acceptance`（启动两项目供验收）、`sync-check`（共享基建同步体检，含漂移比对脚本）。新增可复用流程优先落 skill。
- 上游 vben / RuoYi 自带的 README 与 docs 属基线文件，不改不迁移。

## 提交约定

- Conventional Commits：`feat:` / `fix:` / `docs:` / `refactor:` 等；跨项目改动 scope 用 `single` / `tenant`，仓库级用 `root`（如 `feat(root): ...`、`fix(single): ...`）。
- 根 `lefthook.yml` pre-commit 按改动所属项目分别执行 `pnpm lint` 与 `pnpm check:type`，**不得跳过钩子**。
- 共享基建改动必须两项目同提交同步（见上）。

## 环境速查

MySQL / Redis / JDK 本机路径与账号见 `wiki/通用/开发环境.md`（源信息在 `D:\code\本地环境信息.md`）。默认账号均为 admin / admin123。