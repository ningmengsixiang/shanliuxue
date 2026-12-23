---
project_id: shanliuxue
doc_id: PERMISSION-MAP-001
doc_type: GAP
spec_version: 0.2.0
status: 草稿
owner: 安全设计（架构/后端）
updated_at: 2026-12-23
changelog:
  - 0.2.0 | 2026-12-23 | 用户批准 A3/A4/A5（CR 授权）：role_key 采用已落库 canonical 9 码并作废旧 PRD 码；130 个 x-permission 全建 F 点并按功能域授权（导出拆分后 131 个 F、381 条 role_menu、10 M/55 C 隐藏菜单）；biz_data_scope 9 角色落库（A5）；sys:role:edit 超管/系统管理员可编辑+服务层硬校验规则；新增 final_perm/final_menu/final_grant CSV 记录、幂等差额 DDL 与 MySQL 验证；§8 逐条标注拍板
  - 0.1.0 | 2026-12-20 | 按 PRE-05 建立 9 角色×35 功能级 seed→130 个 x-permission→282 operation/菜单候选→负向用例候选的权限地图；逐项标明只读冲突、通配符、孤码、API-only 与待确认
---

# 权限映射 PERMISSION-MAP-001（PRE-05）

> 对应 [PRE-DEV-001](PRE-DEV-001.md) PRE-05，[GAP-001](GAP-001.md) GAP-001-20。**0.2.0：A3/A4/A5 已经 2026-12-23 批准并回写种子/文档（见 §10）；但服务层鉴权、字段级授权与 TC/EVD 仍未实现/未执行，本文不代表验收通过。** 0.1.0 的推导与待确认项作为历史依据保留。

> ⚠️ **不得把 35 条功能级权限（或本文的 130 个接口权限码）说成“已全部按钮级实现”。** 本文能提供的是文档级权限地图与待确认缺口；不是实现、不是授权已经生效、不是验收通过。

> ✅ **2026-12-23 已批准回写（A3/A4/A5，视为 CR 授权）**：canonical 角色码、131 个 F 权限点与 381 条授权、9 个 `biz_data_scope` 已在 base/full SQL 与本地/临时库验证（见 §10）。**但服务层 `@SaCheckPermission` 硬校验、`sys:role:edit` 超管保护、字段级授权与 TC/EVD 仍属后续切片，本版不等于验收通过。**

## 0. 先读结论

> **1.2.0 回写结论（2026-12-23 用户批准 A3/A4/A5；详见 §10）**
>
> - **角色码（A3）**：9 个角色 canonical `role_key` 采用已落库值——`superadmin / operation_lead / content_operator / content_auditor / certification_auditor / finance / customer_service / data_analyst / system_admin`；PRD V1.1 旧码（`super_admin / ops_lead / content_editor / moderator / cert_reviewer / support / analyst / sys_admin`，`finance` 同名）作废，PRD-002 v1.1.0 已回写映射。
> - **权限点（A4）**：API-001 非空 `x-permission` 去重 **130** 个；导出申请/审批拆分新增 `sys:export:apply`，最终建 **131** 个 F 点（`menu_id 3001–3131`），并按 PERMISSION-MAP 候选建 **10 个 M（3200–3209）+55 个 C（3210–3264）** 隐藏菜单（前端组件未实现，`visible=1/component=null/perms=''`）。6 个非 GET `x-permission:null` 写接口按例外不建码。
> - **授权（A4）**：`sys_role_menu` 共 **381** 条（超管 131、运营负责人 119、内容运营 33、内容审核 15、认证审核 11、财务 12、客服 14、数据分析 34、系统管理员 12）；18 处只读冲突已改 view 码，数据分析无任何写码（仅 `analytics:export`、`sys:export:apply` 自助例外）；原 I1-02 的 127 条语义保留/扩展（`user:status:review` 因无 API 挂点不建点）。
> - **数据范围（A5）**：`sys_role` 新增 `biz_data_scope`，9 角色赋值 `ALL / ALL（不含系统账号）/ CONTENT / COMMUNITY / CERT / FINANCE / ASSIGNED / ALL_READONLY / SYSTEM`；列 `varchar(32)` 带枚举注释，幂等差额脚本 `reports/validation/RBAC-biz-data-scope-DDL.sql`。
> - **角色编辑规则**：`sys:role:edit` 超管与系统管理员均可编辑；**服务层硬校验“只有超管能改动超管角色/授予超管角色”**（实现归后续切片）。
> - **验证**：本地 `shanliuxue_admin` 与临时库 fresh import base/full 均为 131 F / 10 M / 55 C / 381 授权 / 9 scope，种子块与差额脚本二次执行幂等；`check_slx_rbac.py` 与 `run_all.sh` 全绿。MySQL 执行明细见 §10.7。
>
> 以下 0.1.0 历史推导（130 码、18 冲突、79 API-only、通配展开等）保留作为依据；其“待确认”状态已在 §8.1 逐条标注。

**已实算的硬事实（2026-12-20，从源文件抽取，不是实现探测）**

- 9 个角色；35 条 seed 功能权限；9×35=315 格中 **127 格非「—」**。I1-02 已在 base/full SQL 落 35 个 F 型权限点（`menu_id` 3001–3035，挂在隐藏分组 3000）+ 127 条 `sys_role_menu`；`check_slx_rbac.py` 复跑 PASS（9/35/127）。
- API-001 共 **282** 个 operation（`129 GET / 102 POST / 48 PUT / 3 DELETE`）；**273** 个有非空 `x-permission`，去重 **130** 个权限码；**9** 个 `x-permission: null` = 3 个公开（`security: []`）+ 6 个仅登录（`bearerAuth`）。
- `非 GET = 153`；其中 **147** 个有 x-permission（76 个权限码），**6** 个是 null（2 公开、4 仅登录）。即字面“每个写接口都有权限码”是 147/153；另 6 个是 API-001 ASM-API-04 的契约例外，待确认是否接受（PM-OPEN-10）。
- 35 条 seed 中：**32** 条是 API 的 x-permission 原码；2 条通配符（`content:*:edit`、`content:*:publish`）不是 API 码，展开为 **19** 个具体码；1 条 `user:status:review` 在 API-001 **没有挂点**。
- **79** 个 API x-permission 在 35 条 seed 中完全无对应行（API-only，无角色授权依据）。所以算上文案来源仅 51/130（32 精确 + 19 展开候选）；这 51 个也不等于已授权。
- 按现有 I1-02 `sys_role_menu` 存在性直接读，**18 个「只读」role_grant 单元**会落到含写 operation 的 seed 码（17 个确切码 + 1 个 `content:*:edit` 通配展开）；必须按 §4.5 改 view 替代，不能直接当 API 授权。
- **负向用例是候选**：每个 operation 生成 `NEG-<x-api-id>`（共 282 个），其中 147 个受保护写 op 用 NR-01（40301），6 个 null 写用 NR-02/03。未执行、未进 MATRIX、未新增 EVD。

**先要人拍板的三组（完整表见 §8）**：① 等级语义 / 只读冲突 / 通配与孤码（PM-OPEN-02/04/05/06）；② 79 个 API-only 权限的角色归属与 130 个 `sys_menu.perms` 落点（PM-OPEN-03/12）；③ 数据范围、角色码、`sys:role:edit` / `sys:export:approve` 的口径冲突（PM-OPEN-01/07/08/09）。

## 1. 来源与计数口径

| 来源 | 本表取用 |
| --- | --- |
| [permission_matrix.csv](../../admin_spec/rbac/permission_matrix.csv) | 9 角色×35 功能级 seed；角色名与等级原样（全权/审核/编辑/只读/—）；不改写。 |
| [API-001.yaml](../02-design/API-001.yaml) · [API-001-README](../02-design/API-001-README.md) | 282 operation 的 `x-api-id`、`x-permission`、method/path、summary、tag、security/x-login-required；ASM-API-04 的 null 语义。 |
| [BDD-001-auth-rbac.feature](../03-quality/bdd/BDD-001-auth-rbac.feature) · [TC-001-admin.md](../03-quality/TC-001-admin.md) | SC-001/002/045/046/088/089 及其 TC；无权限 40301、缺 X-Sensitive-Token 40103、停用 40101、自审自批分离等。 |
| [MATRIX.csv](../03-quality/MATRIX.csv) | SC↔api_id↔TC 的追溯（194 行，当前 193 未执行、仅 TC-089/EVD-001 通过）；本表不改 MATRIX。 |
| [PRD V1.1](../../闪留学运营管理端PRD_V1.1.md) §3.1/§4.1/§8 · [PRD-002-admin](../01-requirements/PRD-002-admin.md) | 角色定义、PRD 角色码、默认数据范围、菜单树（候选菜单名）、等级符号含义（全权=查看+操作）；PRD-002 为编号入口。 |
| [base SQL](../../shanliuxue-admin/backend/script/sql/base/ry_vue_5.X.sql) · [full SQL](../../shanliuxue-admin/backend/script/sql/full/ry_vue_5.X.sql) · [I1-02 报告](../../shanliuxue-admin/reports/validation/I1-02-九角色权限种子-WIP.md) | I1-02 的 9 角色、35 F 型权限点、127 sys_role_menu；`biz_data_scope=NULL`、data_scope 值。 |
| [check_slx_rbac.py](../../scripts/ai-gates/check_slx_rbac.py) · [check_docs_structure.py](../../scripts/ai-gates/check_docs_structure.py) | 复跑 seed 一致性与文档结构/链接门禁。前者的判据只是“非— 的授权集合与矩阵一致”，不包含 API 权限码映射。 |
| [SDD-001](../02-design/SDD-001.md) · [DATA-001](../02-design/DATA-001.md) · [CLAR-REG-001](CLAR-REG-001.md) · [CONST-001](CONST-001.md) | RBAC 落 `sys_menu.perms` / `sys_role_menu`；权限服务端校验；CLAR-017 已确认沿用原权限码、不加 `shlx:` 前缀。 |

**计数口径**：`protected` = `x-permission` 非 null；`write` = method ≠ GET；`null` = 字面 `x-permission: null`；`public` = `security: []` 且 `x-login-required: false`；`login-only` = 有 bearerAuth、`x-login-required: true`。所有数都是对 API-001.yaml 的静态抽取，不是运行时证明。

## 2. 角色（9 个）

| role_id | 角色 | role_key（I1-02 SQL） | PRD V1.1 §3.1 角色码 | seed 非—行数 | PRD 默认业务数据范围 |
| --- | --- | --- | --- | --- | --- |
| 1 | 超级管理员 | `superadmin` | `super_admin` | 35 | 全部 |
| 101 | 运营负责人 | `operation_lead` | `ops_lead` | 31 | 全部业务数据，不含系统账号 |
| 102 | 内容运营 | `content_operator` | `content_editor` | 5 | 内容线 |
| 103 | 内容审核员 | `content_auditor` | `moderator` | 8 | 社区内容 |
| 104 | 认证审核员 | `certification_auditor` | `cert_reviewer` | 7 | 认证材料 |
| 105 | 财务 | `finance` | `finance` | 8 | 资金与订单 |
| 106 | 客服 | `customer_service` | `support` | 8 | 自己跟进的数据 |
| 107 | 数据分析 | `data_analyst` | `analyst` | 20 | 聚合数据，只读 |
| 108 | 系统管理员 | `system_admin` | `sys_admin` | 5 | 系统配置，不含业务敏感数据 |

- **角色码已裁决（A3，2026-12-23）**：canonical 采用已落库 `role_key`（见上表第 3 列）；PRD V1.1 §3.1 旧码（第 4 列）作废，仅保留为历史映射。CSV `role_key_sql`/`role_key_prd` 两列继续保留以便追溯；PRD-002-admin v1.1.0 已新增 canonical 映射小节。
- **数据范围已落（A5，2026-12-23）**：`sys_role.biz_data_scope` 已按 PRD §3.1 赋值（见 §10.4）；运营负责人 `ALL` 注释明确“不含系统账号”，系统账号可见性由 `sys:user:view` 等功能权限与服务层过滤共同控制，不另设枚举。`data_scope` 仍为 RuoYi 模板值，不与业务范围混用；DATA-001 Q-04 若仍需调整由 DDL/数据代理线处理。
- **多角色并集/职责分离**：PRD §3.1 注“一人可兼多角色，权限取并集”，且同一业务申请人与审批人不得同一账号。后者不是权限码可解决（SC-088）；不可用“给了审批码”代替业务校验。

## 3. 权限层次与不可越过的口径

### 3.1 三层不是同一层

```text
permission_matrix.csv（35 功能级；315 格；127 非—）   ← 业务级 seed；不是按钮级真实全集
        │ I1-02 sys_menu F 点 3001–3035（隐藏分组 3000）+ sys_role_menu 127 条
        ▼        只做“非— → 授权”的存在性映射，不区分全权/审核/编辑/只读
API-001 x-permission（130 码；273/282 个 op 非空）      ← 接口级契约鉴权的唯一 key
        ▼
@SaCheckPermission（实现尚未完成；本文不声称生效）
```

- 35 条 seed 是**功能级业务权限**；130 个 `x-permission` 是**接口级**。二者只有 32 个非通配同名；不能用 `permission_matrix.csv` 代替 API 需要的全部 x-permission，也不能说“35 个已全部按钮级实现”。
- I1-02 当前只落了 35 个 F 型“权限点”行（`sys_menu` 3001–3035 隐藏分组）；**没有**页面菜单 M/C、没有 `sys_menu` 路由、没有产品业务接口；I1-02 报告明说 SC-001/SC-045 未执行、`biz_data_scope` 仍 NULL。
- API-001 的 130 个 `x-permission` 与 35 个 seed 码不是同一集合。CSV `api_perm` 显示每个码的 seed 来源；`api_op` 显示每个接口的 `x-permission`。**未经确认不得直接把现有 127 条 role_menu 当 API 授权。**

### 3.2 `x-permission` 与 `null` 的语义

`CLAR-017` 已确认：`x-permission` 原样沿用 `content:…` / `cert:…` 等，**不加 `shlx:` 前缀**（API-001 ASM-API-04）。API 说 `security: []` 且 `x-permission: null` = 公开；`bearerAuth` 且 `x-permission: null` = **登录即可**；非空 = 需该权限（无权限 40301）。

| api_id | method + path | x-login-required | 分类 |
| --- | --- | --- | --- |
| `API-AUTH-LOGIN` | `POST /shlx/auth/login` | false | 公开 |
| `API-AUTH-REFRESH` | `POST /shlx/auth/refresh` | false | 公开 |
| `API-AUTH-LOGOUT` | `POST /shlx/auth/logout` | true | 仅登录 |
| `API-AUTH-ME` | `GET /shlx/auth/me` | true | 仅登录 |
| `API-AUTH-OTP-SEND` | `POST /shlx/auth/otp/send` | true | 仅登录 |
| `API-AUTH-OTP-VERIFY` | `POST /shlx/auth/otp/verify` | true | 仅登录 |
| `API-FILE-UPLOAD-TOKEN` | `POST /shlx/files/upload-token` | true | 仅登录 |
| `API-FILE-PREVIEW` | `GET /shlx/files/{id}/preview` | true | 仅登录 |
| `API-REMITTANCE-ACCOUNT-APP-CONFIG-GET` | `GET /shlx/remittance-accounts/app-config` | false | 公开 |

- null 的 9 个中 3 个公开（API-AUTH-LOGIN、API-AUTH-REFRESH、API-REMITTANCE-ACCOUNT-APP-CONFIG-GET），6 个仅登录（API-AUTH-LOGOUT、API-AUTH-ME、API-AUTH-OTP-SEND、API-AUTH-OTP-VERIFY、API-FILE-UPLOAD-TOKEN、API-FILE-PREVIEW）。
- **6 个非 GET 的 null 写**：API-AUTH-LOGIN、API-AUTH-REFRESH（公开），API-AUTH-LOGOUT、API-AUTH-OTP-SEND、API-AUTH-OTP-VERIFY、API-FILE-UPLOAD-TOKEN（仅登录）。这是 API-001 的显式契约，不是漏码；若按 GAP-001-20 的“每个写接口有权限码”字面，需接受这 6 个例外或升版补码（PM-OPEN-10；`API-FILE-UPLOAD-TOKEN` 值得安全评审）。其余 **147/147** 受保护写 op 均已有非空 x-permission。

## 4. seed 35 → API 130 对账

### 4.1 9 角色×35 功能权限：原表（不改写）

| seed 权限码 | 功能 | 超级管理员 | 运营负责人 | 内容运营 | 内容审核员 | 认证审核员 | 财务 | 客服 | 数据分析 | 系统管理员 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `dashboard:view` | 工作台 | 全权 | 全权 | 全权 | 全权 | 全权 | 全权 | 全权 | 全权 | 只读 |
| `user:view` | 用户查看 | 全权 | 全权 | 只读 | 只读 | 只读 | 只读 | 只读 | 只读 | — |
| `user:status` | 禁言与临时封禁 | 全权 | 全权 | — | 全权 | — | — | — | — | — |
| `user:status:review` | 永久封禁复核 | 全权 | 审核 | — | — | — | — | — | — | — |
| `cert:student:review` | 学生实名审核 | 全权 | 审核 | — | — | 全权 | — | — | — | — |
| `cert:teacher:review` | 教师入驻审核 | 全权 | 审核 | — | — | 全权 | — | — | — | — |
| `cert:change:review` | 教师资料变更审核 | 全权 | 审核 | — | — | 全权 | — | — | — | — |
| `cert:offer:review` | offer 墙审核 | 全权 | 审核 | — | — | 全权 | — | — | — | — |
| `content:*:edit` | 内容编辑 | 全权 | 全权 | 编辑 | — | — | — | — | 只读 | — |
| `content:*:publish` | 内容发布终审 | 全权 | 全权 | — | — | — | — | — | — | — |
| `ugc:post:moderate` | 社区内容审核 | 全权 | 审核 | — | 全权 | — | — | — | 只读 | — |
| `ugc:report:handle` | 举报处理 | 全权 | 审核 | — | 全权 | — | — | — | 只读 | — |
| `ugc:appeal:review` | 申诉复核 | 全权 | 审核 | — | 全权 | — | — | — | 只读 | — |
| `ugc:sensitive:edit` | 敏感词库 | 全权 | 全权 | — | 全权 | — | — | — | — | — |
| `exam:rule:publish` | 规则配置与发布 | 全权 | 审核 | — | — | — | — | — | 只读 | — |
| `exam:other:edit` | 其他测试题库 | 全权 | 审核 | 编辑 | — | — | — | — | 只读 | — |
| `exam:ai:edit` | AI 与翻译配置 | 全权 | 全权 | — | — | — | — | — | 只读 | — |
| `crm:appointment:update` | 预约查看与改派 | 全权 | 全权 | — | — | — | — | 全权 | 只读 | — |
| `crm:lead:update` | 留资线索 | 全权 | 全权 | — | — | — | — | 全权 | 只读 | — |
| `trade:goods:edit` | 商品管理 | 全权 | 全权 | — | — | — | — | — | 只读 | — |
| `trade:order:ship` | 订单查看与补发 | 全权 | 全权 | — | — | — | 只读 | 全权 | 只读 | — |
| `trade:aftersale:edit` | 售后工单 | 全权 | 全权 | — | — | — | 只读 | 全权 | 只读 | — |
| `growth:coupon:edit` | 优惠券 | 全权 | 全权 | — | — | — | — | — | 只读 | — |
| `growth:points:adjust` | 积分调整发起 | 全权 | 全权 | — | — | — | — | 全权 | — | — |
| `growth:points:approve` | 积分调整审批 | 全权 | 审核 | — | — | — | — | — | — | — |
| `finance:remittance:review` | 汇款审核 | 全权 | — | — | — | — | 全权 | — | 只读 | — |
| `finance:remittance:recheck` | 汇款复核 | 全权 | — | — | — | — | 全权 | — | 只读 | — |
| `message:push:edit` | 消息模板与推送 | 全权 | 全权 | — | — | — | — | — | — | — |
| `config:home:publish` | App 配置编辑与发布 | 全权 | 全权 | — | — | — | — | — | — | — |
| `analytics:view` | 数据看板 | 全权 | 全权 | 只读 | 只读 | 只读 | 只读 | 只读 | 全权 | — |
| `sys:export:approve` | 导出含敏感字段数据 | 全权 | 审核 | — | — | — | 编辑 | — | 编辑 | — |
| `sys:user:edit` | 后台账号管理 | 全权 | — | — | — | — | — | — | — | 全权 |
| `sys:role:edit` | 角色与权限 | 全权 | — | — | — | — | — | — | — | 编辑 |
| `sys:audit:view` | 操作日志 | 全权 | 只读 | — | — | — | — | — | 只读 | 全权 |
| `sys:param:edit` | 系统参数 | 全权 | 只读 | — | — | — | — | — | — | 全权 |

全部 315 格的独立长表在 CSV `record_type=role_grant`（含 `seed_level` 原值）。原表无 `seed_function` 以外的解释，没有改 `—` 或等级。

### 4.2 35 条 seed 的接口展开与操作计数

| # | seed 权限码 | 类型 | API 权限码（展开） | op 总 / 写 | 菜单候选 |
| --- | --- | --- | --- | --- | --- |
| 1 | `dashboard:view` | EXACT | `dashboard:view` | 3 / 0 | 工作台 / 首页 |
| 2 | `user:view` | EXACT | `user:view` | 4 / 0 | 用户与认证 / 用户管理 |
| 3 | `user:status` | EXACT | `user:status` | 1 / 1 | 用户与认证 / 用户管理 |
| 4 | `user:status:review` | NO_API | — | 0 / 0 | — |
| 5 | `cert:student:review` | EXACT | `cert:student:review` | 1 / 1 | 用户与认证 / 学生实名 |
| 6 | `cert:teacher:review` | EXACT | `cert:teacher:review` | 1 / 1 | 用户与认证 / 教师入驻 |
| 7 | `cert:change:review` | EXACT | `cert:change:review` | 1 / 1 | 用户与认证 / 教师资料变更 |
| 8 | `cert:offer:review` | EXACT | `cert:offer:review` | 1 / 1 | 用户与认证 / offer 墙 |
| 9 | `content:*:edit` | WILDCARD | 12 个 → §4.3 | 34 / 34 | 内容中心 / 多页（见 CSV） |
| 10 | `content:*:publish` | WILDCARD | 7 个 → §4.3 | 13 / 13 | 内容中心 / 多页（见 CSV） |
| 11 | `ugc:post:moderate` | EXACT | `ugc:post:moderate` | 2 / 2 | 社区治理 / 帖子审核 |
| 12 | `ugc:report:handle` | EXACT | `ugc:report:handle` | 1 / 1 | 社区治理 / 举报处理 |
| 13 | `ugc:appeal:review` | EXACT | `ugc:appeal:review` | 1 / 1 | 社区治理 / 申诉复核 |
| 14 | `ugc:sensitive:edit` | EXACT | `ugc:sensitive:edit` | 4 / 4 | 社区治理 / 敏感词库 |
| 15 | `exam:rule:publish` | EXACT | `exam:rule:publish` | 2 / 2 | 测试与智能 / 录取率规则 |
| 16 | `exam:other:edit` | EXACT | `exam:other:edit` | 6 / 4 | 测试与智能 / 其他测试 |
| 17 | `exam:ai:edit` | EXACT | `exam:ai:edit` | 1 / 1 | 测试与智能 / AI 小闪 |
| 18 | `crm:appointment:update` | EXACT | `crm:appointment:update` | 3 / 3 | 服务转化 / 预约管理 |
| 19 | `crm:lead:update` | EXACT | `crm:lead:update` | 3 / 3 | 服务转化 / 留资线索 |
| 20 | `trade:goods:edit` | EXACT | `trade:goods:edit` | 3 / 3 | 交易中心 / 商品管理 |
| 21 | `trade:order:ship` | EXACT | `trade:order:ship` | 1 / 1 | 交易中心 / 订单管理 |
| 22 | `trade:aftersale:edit` | EXACT | `trade:aftersale:edit` | 2 / 2 | 交易中心 / 售后工单 |
| 23 | `growth:coupon:edit` | EXACT | `growth:coupon:edit` | 2 / 2 | 交易中心 / 优惠券 |
| 24 | `growth:points:adjust` | EXACT | `growth:points:adjust` | 1 / 1 | 交易中心 / 积分管理 |
| 25 | `growth:points:approve` | EXACT | `growth:points:approve` | 1 / 1 | 交易中心 / 积分管理 |
| 26 | `finance:remittance:review` | EXACT | `finance:remittance:review` | 1 / 1 | 交易中心 / 汇款审核 |
| 27 | `finance:remittance:recheck` | EXACT | `finance:remittance:recheck` | 1 / 1 | 交易中心 / 汇款审核 |
| 28 | `message:push:edit` | EXACT | `message:push:edit` | 3 / 3 | 触达与配置 / 推送任务 |
| 29 | `config:home:publish` | EXACT | `config:home:publish` | 2 / 2 | 触达与配置 / 首页配置 |
| 30 | `analytics:view` | EXACT | `analytics:view` | 9 / 0 | 数据看板 / 运营总览与专题看板 |
| 31 | `sys:export:approve` | EXACT | `sys:export:approve` | 2 / 2 | 系统管理 / 导出中心 |
| 32 | `sys:user:edit` | EXACT | `sys:user:edit` | 4 / 4 | 系统管理 / 后台账号 |
| 33 | `sys:role:edit` | EXACT | `sys:role:edit` | 3 / 3 | 系统管理 / 角色权限 |
| 34 | `sys:audit:view` | EXACT | `sys:audit:view` | 3 / 0 | 系统管理 / 操作日志 |
| 35 | `sys:param:edit` | EXACT | `sys:param:edit` | 1 / 1 | 系统管理 / 系统参数 |

类型：`EXACT` 32 个（seed 原码可在 API 找到）；`WILDCARD` 2 个（19 个具体 API 码）；`NO_API` 1 个。**对账不是授权**：对应 seed 等级（§4.1/CSV role_grant）仍有语义冲突 §4.5。

### 4.3 2 个通配符的 19 个展开（A4 已裁决：展开为具体码）

> **2026-12-23 拍板（PM-OPEN-04）**：`content:*:edit`、`content:*:publish` 不保留通配 `perms`，按下列 19 个具体码建 F 点并授权；通配字符串不得作为运行时权限值。

- `content:*:edit` → 12 个：`content:case:edit`、`content:credit:edit`、`content:faculty:edit`、`content:hot:edit`、`content:league:edit`、`content:lecture:edit`、`content:major:edit`、`content:plan:edit`、`content:project:edit`、`content:ranking:edit`、`content:source:edit`、`content:university:edit`
- `content:*:publish` → 7 个：`content:credit:publish`、`content:lecture:publish`、`content:major:publish`、`content:plan:publish`、`content:project:publish`、`content:ranking:publish`、`content:university:publish`
- 通配符字符串不是 API-001 里的任何 x-permission 值，不能在运行时直接匹配；若直接用现有 sys_menu.perms，则 ops-lead 等内容角色得不到相应权限。建议改为上述具体码（需改 seed/菜单授权的 CR）；另外 `content:university:import`、`content:university:export` 等并不属于两条通配符，仍为 API-only。
- 1 个没有 API 挂点的 seed：`user:status:review`（0 个 operation 的 x-permission）。`API-USER-STATUS-UPDATE` 只要求 `user:status`（禁言/封禁/解除共用）。“永久封禁复核”无独立后端挂点，不能落地为权限（PM-OPEN-05）。

### 4.4 API-only：79 个 x-permission 在 35 seed 中无对应行（A4 已裁决：全量建点+按域授权）

> **2026-12-23 拍板（PM-OPEN-03/12）**：130 个 API 码（导出拆分后 131）全部建 F 点；原 79 个 API-only 码按 PRD §3.1 角色功能域、§8.1/§8.2 菜单与 Q11 审批口径补授权（机读结果 `record_type=final_grant`，汇总见 §10.3）。字段级敏感授权（PM-OPEN-13）仍不在本次范围。

这些码在 API-001 是有效契约（有 operation 使用），但 `permission_matrix.csv` 没有角色级依据。**未授给任何角色、也没有默认拒绝之外的所有权判断**；需用户/架构逐域确认（PM-OPEN-03）。其中 PRD V1.1 §8.2 还有 3 个 seed 没有的“系统权限”功能（数据字典、导出中心、审批中心），对应的 5 个码是 `sys:dict:view`、`sys:dict:edit`、`sys:export:view`、`sys:approval:view`、`sys:approval:approve`；其余 74 个也待确认。

<details><summary>79 个 API-only 权限码（点击展开）</summary>

```text
analytics:export
cert:change:view
cert:offer:view
cert:student:view
cert:teacher:view
config:about:edit
config:about:view
config:home:edit
config:home:view
config:invite:edit
config:invite:view
config:search:edit
config:search:view
config:switch:edit
config:switch:view
content:case:review
content:case:view
content:credit:view
content:faculty:view
content:hot:view
content:league:view
content:lecture:view
content:major:view
content:plan:view
content:project:view
content:ranking:view
content:source:view
content:university:export
content:university:import
content:university:view
crm:appointment:view
crm:lead:view
exam:ai:view
exam:other:publish
exam:other:view
exam:record:view
exam:rule:edit
exam:rule:view
exam:translation:edit
exam:translation:view
finance:account:edit
finance:account:view
finance:remittance:view
growth:coupon:grant
growth:coupon:publish
growth:coupon:view
growth:points:edit
growth:points:view
message:agreement:edit
message:agreement:view
message:cs:edit
message:cs:view
message:push:view
message:record:view
message:template:edit
message:template:view
sys:approval:approve
sys:approval:view
sys:dict:edit
sys:dict:view
sys:export:view
sys:param:view
sys:role:view
sys:user:view
trade:aftersale:view
trade:goods:publish
trade:goods:view
trade:order:update
trade:order:view
ugc:appeal:view
ugc:city:edit
ugc:comment:moderate
ugc:discussion:moderate
ugc:post:feature
ugc:post:view
ugc:report:view
ugc:sensitive:view
ugc:topic:edit
ugc:topic:view
```
</details>

### 4.5 「只读」等种子等级不能直接当 API 授权：18 个冲突（A4 已裁决：只读改 view）

> **2026-12-23 拍板（PM-OPEN-02）**：18 处只读单元统一授予对应 view 码；只读角色（尤其数据分析 107）不得持有任何写码，门禁 `check_slx_rbac.py` 强制该不变式（仅放行 `analytics:export` 与 `sys:export:apply` 两个自助动作）。下表保留作为替换依据。

`permission_matrix.csv` 有等级，但 I1-02 的 `sys_role_menu` 只按“非—即授码”落库。若之后拿这些确切 `sys_menu.perms` 给 `@SaCheckPermission` 判：**17 个只读单元的 exact seed 码**在 API-001 上存在写 op（另 1 个 `content:*:edit` 的只读格展开成 12 个写码）会冲突。下表是候选 view 替代（API-001 中现成存在，待确认；确认后才可回写种子/CR）。

| 只读 seed 码 | 只读角色 | 写范围 | 候选只读替代（待确认） |
| --- | --- | --- | --- |
| `content:*:edit` | 数据分析 | 12 码 / 34 写 op | `content:case:view`、`content:credit:view`、`content:faculty:view`、`content:hot:view`、`content:league:view`、`content:lecture:view`、`content:major:view`、`content:plan:view`、`content:project:view`、`content:ranking:view`、`content:source:view`、`content:university:view` |
| `ugc:post:moderate` | 数据分析 | 1 码 / 2 写 op | `ugc:post:view` |
| `ugc:report:handle` | 数据分析 | 1 码 / 1 写 op | `ugc:report:view` |
| `ugc:appeal:review` | 数据分析 | 1 码 / 1 写 op | `ugc:appeal:view` |
| `exam:rule:publish` | 数据分析 | 1 码 / 2 写 op | `exam:rule:view` |
| `exam:other:edit` | 数据分析 | 1 码 / 4 写 op | `exam:other:view` |
| `exam:ai:edit` | 数据分析 | 1 码 / 1 写 op | `exam:ai:view` |
| `crm:appointment:update` | 数据分析 | 1 码 / 3 写 op | `crm:appointment:view` |
| `crm:lead:update` | 数据分析 | 1 码 / 3 写 op | `crm:lead:view` |
| `trade:goods:edit` | 数据分析 | 1 码 / 3 写 op | `trade:goods:view` |
| `trade:order:ship` | 财务、数据分析 | 1 码 / 1 写 op | `trade:order:view` |
| `trade:aftersale:edit` | 财务、数据分析 | 1 码 / 2 写 op | `trade:aftersale:view` |
| `growth:coupon:edit` | 数据分析 | 1 码 / 2 写 op | `growth:coupon:view` |
| `finance:remittance:review` | 数据分析 | 1 码 / 1 写 op | `finance:remittance:view` |
| `finance:remittance:recheck` | 数据分析 | 1 码 / 1 写 op | `finance:remittance:view` |
| `sys:param:edit` | 运营负责人 | 1 码 / 1 写 op | `sys:param:view` |

- 另有等级判读无法用单码表达：`审核`（如运营负责人 `cert:teacher:review`）只需 review，但同角色要能看列表还需 API-only 的 `cert:teacher:view`；`编辑` 如内容运营 `exam:other:edit` 对应 4 个写 op（create/update 等），「编辑」是否可全部做未定义。**等级不是 `sys_role_menu` 可表达的粒度**。
- 特别项：`sys:param:edit` 的 只读→运营负责人；`sys:export:approve` 的 编辑→财务/数据分析；`sys:role:edit` 的 编辑→系统管理员；`content:*:publish` 的 —→内容运营（SC-045 Given）——见 §6/§8。
- 全部冲突已写入 CSV `record_type=role_grant` 且 `mapping_status=semantic_conflict_readonly_as_write`（18 行），`notes` 带候选 view 码。

## 5. API 130 → 菜单候选与接口

菜单字段是**候选路径**，来自 PRD V1.1 §4.1 的菜单结构与 API tag/资源前缀，未分配 `menu_id`、未建 M/C 菜单、未生成 R 路由。`api_perm` 的 `menu_l1/menu_l2/menu_basis` 与 `api_op` 同名列是唯一机读菜单依据。

| 一级菜单 | API 权限码数 | operation 数 | 写 operation 数 |
| --- | --- | --- | --- |
| 工作台 | 1 | 3 | 0 |
| 用户与认证 | 10 | 15 | 5 |
| 内容中心 | 34 | 80 | 50 |
| 社区治理 | 14 | 26 | 15 |
| 测试与智能 | 11 | 28 | 14 |
| 服务转化 | 4 | 10 | 6 |
| 交易中心 | 21 | 41 | 24 |
| 触达与配置 | 20 | 29 | 16 |
| 数据看板 | 2 | 10 | 1 |
| 系统管理 | 13 | 31 | 16 |
| **合计（非 null）** | 130 | 273 | 147 |

- 以上 273 个受保护 op 全在 10 个一级菜单内；此外有 9 个 null op（认证/文件/App 汇款配置），在 CSV 中 `menu_l1` 为 `—（非菜单）` 或标候选，不计入上表。
- **PRD §4.1 未单列的候选二级页（7 个 API 码）**：`content:faculty:view/edit` → 内容中心 / 院校库（院系）；`content:source:view/edit` → 内容中心 / 院校库（数据源登记）；`finance:account:view/edit` → 交易中心 / 汇款审核（收款账户）；`message:record:view` → 触达与配置 / 消息记录。均标 `menu_basis=候选（PRD V1.1 §4.1 未单列）`，不得当已批准菜单。
- 现有 `sys_menu` 只有：3000 隐藏分组（`闪留学权限点`）+ 3001–3035 的 35 个 F 型行；没有实际页面 M/C。故「角色→权限码→菜单→接口」的菜单段仍是候选，不可冒称已落库（PM-OPEN-11/12）。
- **2026-12-23 已落库（A4，PM-OPEN-11/12）**：旧 3000–3035 区段整体重写为 10 个 M（3200–3209）+55 个 C（3210–3264）+131 个 F（3001–3131）；M/C 依据本章候选菜单生成，因前端组件/路由未实现，统一 `visible='1'`（隐藏）、`component=NULL`、`perms=''`，仅 F 携带精确权限码。菜单名与父子关系机读见 `record_type=final_menu`。
- 全量 130 码的 `api_ids`、`op_count`、`write_count`、`menu_*` 在 CSV `record_type=api_perm`；全量 282 个接口在 `record_type=api_op`（`path` 为 API-001 的 path，不含 server 前缀 `/api`）。

## 6. 样本关键端点（明确到 method/path/permission/负向）

| SC / TC | API-ID / method path | x-permission | seed 角色等级（非—） | 裁读 / 未决 |
| --- | --- | --- | --- | --- |
| SC-001 / TC-001 | `API-TEACHER-CERT-REVIEW`<br>`POST /shlx/certifications/teachers/{id}/review` | `cert:teacher:review` | 超级管理员:全权；运营负责人:审核；认证审核员:全权 | 内容运营调用→40301（TC-001）。要打开审核列表/详情还需 `cert:teacher:view`（seed 无、API-only）；否则审不了。 |
| SC-002 / TC-002 | `API-USER-LIST`<br>`GET /shlx/users` | `user:view` | 超级管理员、运营负责人:全权；内容运营/内容审核员/认证审核员/财务/客服/数据分析:只读；系统管理员:— | 列表手机号默认掩码；未带 X-Sensitive-Token 读完整手机号→40103（TC-002）。user:view 不等于敏感明文权限。 |
| SC-045 / TC-045 | `API-SYS-ROLE-PERMISSIONS-UPDATE`<br>`PUT /shlx/sys/roles/{id}/permissions` | `sys:role:edit` | 超级管理员:全权；系统管理员:编辑 | **冲突**：BDD Given 的“去掉内容运营的内容发布终审”假定内容运营曾持有 content:*:publish，但 seed 该格 = —；且没有“提交发布”接口。需先裁（PM-OPEN-06）；同时 PRD §3.3 写仅超管、§8.2 写系统管理员◐、seed 又给编辑（PM-OPEN-08）。 |
| SC-046 / TC-046 | `API-SYS-USER-DISABLE`<br>`POST /shlx/sys/users/{id}/disable` | `sys:user:edit` | 超级管理员:全权；系统管理员:全权 | 系统管理员停用后，原 token→40101 且 session_version+1（TC-046）。该码仅超管/系统管理员全权。 |
| SC-088 / TC-088 | `API-SYS-APPROVAL-DECISION`<br>`POST /shlx/sys/approvals/{id}/decision` | `sys:approval:approve` | seed 无此码；PRD §8.2 审批中心：超级管理员●、运营负责人▲（另 sys:approval:view 也 API-only） | 申请人与审批人相同要**业务拒绝**（不是 40301）；权限码本身不阻止多角色账号自审。sys:approval:approve 的角色归属待确认。 |
| SC-089 / TC-089 | `API-SYS-PARAM-UPDATE`<br>`PUT /shlx/sys/params` | `sys:param:edit` | 超级管理员:全权；运营负责人:只读；系统管理员:全权 | **冲突**：I1-02 已把 sys:param:edit 以“只读”授给运营负责人（role_id 101）；若 @SaCheckPermission 用它，运营负责人也能 PUT→违反 SC-089。候选：只读改用 sys:param:view（API-only）。 |
| SC-055 / TC-055 | `API-USER-STATUS-UPDATE`<br>`POST /shlx/users/{id}/status` | `user:status` | 超级管理员:全权；运营负责人:全权；内容审核员:全权 | 永久封禁复核的 seed 码 user:status:review 在 API 无挂点；API 只用 user:status 一个码覆盖禁言/封禁/解除。需要独立复核时另议。 |
| SC-043 / SC-049 / TC-043 / TC-049 | `API-SYS-EXPORT-TASK-APPROVE`<br>`POST /shlx/sys/export-tasks/{id}/approve` | `sys:export:approve` | 超级管理员:全权；运营负责人:审核；财务:编辑；数据分析:编辑 | seed 把审批码给 财务、数据分析 等级=编辑（运营负责人 审核、超管 全权）。同码不能区分“申请导出”与“审批”；财务/数据分析是否可审批待裁。 |
| SC-047 / TC-047 | `API-REMITTANCE-ACCOUNT-APP-CONFIG-GET`<br>`GET /shlx/remittance-accounts/app-config` | `null（公开）` | — | 无启用默认账户→40401（SC-047），不是 40301；无 x-permission，不能套 RBAC 负向。 |
| （无 SC 主映射） | `API-FILE-UPLOAD-TOKEN`<br>`POST /shlx/files/upload-token` | `null（仅登录）` | — | 6 个非 GET null 写之一：任何登录账号可拿直传凭证。按 ASM-API-04 是契约例外；若安全评审不接受，需 API 版本补权限（PM-OPEN-10）。 |

**SC-002 敏感边界**：BDD-001 说“未携带二次验证令牌请求完整手机号→40103”；这是 `X-Sensitive-Token` 的字段级二次验证，不是 x-permission 的 40301。它不能代替 user:view，也不能用 40301 反推。字段级敏感清单需按 API-001-FIELDS 正文另抽（本表不声称已完成）。

## 7. 负向用例基线（候选，未执行）

机读：每个 `api_op` 行都有 `neg_case_id=NEG-<x-api-id>`、`neg_rule`、`neg_case`（共 282 个唯一 ID）。**这些是待执行的设计候选；不是新 TC 基线、不改冻结 TC/MATRIX、没有 EVD。**

| rule | 适用 op 数 | 前置 | 操作 | 期望 |
| --- | --- | --- | --- | --- |
| NR-01 | 273 个受保护 op（147 写 + 126 读） | 已登录、账号启用但**不具备该 x-permission**（测试账号不要用超级管理员） | 带有效 token 调该 `method path`（写请求按契约带 X-Idempotency-Key） | 返回 40301；不得返回空数据/正常数据；写后数据无变化 |
| NR-02 | 6 个仅登录 null op | 未带 token 或过期/失效 token | 调该 op | 40101（过期 40102）；不要求 x-permission |
| NR-03 | 3 个公开 null op | 按公开接口的非法入参（login=错误凭据、refresh=重放、app-config=无默认账户） | 按字段契约调用 | 按契约拒绝（40401 等）；**不得断言 40301** |

**与冻结用例的锚点（不改写它们）**：
- SC-001/TC-001：内容运营调用教师入驻审核→40301，页面提示无权限（`NEG-API-TEACHER-CERT-REVIEW`）。
- SC-045/TC-045：权限撤销后立即生效→40301 + 权限缓存失效（`NEG-API-SYS-ROLE-PERMISSIONS-UPDATE`）；但其 Given 与 seed 冲突（§6 / PM-OPEN-06），先裁后执行。
- SC-046/TC-046：停用账号的旧 token→40101 + session_version+1（`NEG-API-SYS-USER-DISABLE`）。
- SC-002/TC-002：缺 X-Sensitive-Token 读完整手机号→40103（`API-USER-LIST` / `API-USER-GET`，不是 40301）。
- SC-088/TC-088：同一账号自申自批→业务拒绝，不是 40301（`NEG-API-SYS-APPROVAL-DECISION`）；另一有审批权限账号通过。
- SC-089/TC-089：非有权限账号不能改系统参数→40301；当前 seed 的“只读 sys:param:edit”冲突见 §6。

**已覆盖判定**：147/147 个受保护写 op 都有 NR-01 的 `NEG-<api-id>`（同码多 op 仍各自一条）；153/153 个非 GET op 都落了一个负向 ID（6 个 null 写用 NR-02/03）。但执行状态仍为 0：MATRIX 的 194 行未被本表改动，除既有 TC-089/EVD-001 外未新增通过结果。**不得把候选负向覆盖写成“每写接口有无权限测试已通过”。**

## 8. 未决 / 待确认点（不得默默升级为已定）

| ID | 待确认 | 证据 | 建议确认人 |
| --- | --- | --- | --- |
| PM-OPEN-01 | 角色码冲突：PRD §3.1 与 I1-02 的 role_key 9 中仅 finance 相同（8 个不同） | §2；CSV role_key_sql / role_key_prd 两列都保留 | 架构 / 用户；先选 canonical 再改种子 <br>**【2026-12-23 已拍板 A3】** canonical role_key 用已落库 9 码；PRD V1.1 旧码作废，PRD-002 v1.1.0 已回写。 |
| PM-OPEN-02 | 等级语义 + 18 个只读冲突：不能把 18 个只读格直接当 API 授权；17 exact 冲突 + 1 通配只读 | §4.5 候选 view 替代表；CSV semantic_conflict_readonly_as_write | 用户 / 产品 / 架构；批准 view 替换后才可回写 seed <br>**【2026-12-23 已拍板 A4】** 18 处只读冲突改 view 码；只读角色不持写码（门禁强制）。 |
| PM-OPEN-03 | 79 个 API-only x-permission 无角色归属（含 view/export/审批等）；PRD §8.2 只补充了 5 个系统权限码 | §4.4 全清单；CSV api_only_unseeded | 用户 / 架构逐域决定；未定前默认拒绝 <br>**【2026-12-23 已拍板 A4】** 131 个 F 点全建，79 个 API-only 按功能域/PRD §8/Q11 补授权（final_grant）。字段级 PM-OPEN-13 仍开放。 |
| PM-OPEN-04 | 2 个 seed 通配符不是 x-permission，展开 19 个具体码；30 个等价码未进 sys_menu.perms | §4.3；CSV wildcard_pending | 架构 / 用户：明确用具体 19 码替换通配符 <br>**【2026-12-23 已拍板 A4】** 2 个通配按 19 个具体码展开，不保留通配 perms。 |
| PM-OPEN-05 | user:status:review 在 API 无挂点；API-USER-STATUS-UPDATE 仅 user:status | §4.3；CSV no_api_match | 用户 / 架构：新增复核端点和权限，或并入流程 <br>**【仍开放】** 无 API 挂点，本版不建 `user:status:review` F 点；待新增独立复核端点/权限或并入现有 `user:status` 流程（实现切片再裁）。 |
| PM-OPEN-06 | SC-045 Given 与 seed 冲突：内容运营在 seed 的 content:*:publish=—，无“提交发布”接口 | §6 第 3 行；BDD-001 / TC-001；seed 第 11 行 | 产品 / 测试：重定前置或补提交发布设计 <br>**【仍开放】** SC-045 Given 与“提交发布”接口缺失的冲突未在本版解决；不改冻结 BDD/TC/MATRIX，待产品/测试重定前置。`sys:role:edit` 的角色编辑规则已由 PM-OPEN-08 单独拍板。 |
| PM-OPEN-07 | 数据范围未落：biz_data_scope 全 NULL、data_scope=1；PRD §3.1 的默认数据范围（全部/内容线/…）未种 | §2；DATA-001 Q-04；I1-02 报告 | 产品 / 架构：确认逐角色 biz_data_scope 后落种子 <br>**【2026-12-23 已拍板 A5】** 9 角色 `biz_data_scope` 落库（§10.4），运营 ALL 不含系统账号以列注释+服务层过滤体现。 |
| PM-OPEN-08 | sys:role:edit 口径三处不同：PRD §3.3 写仅超管；§8.2 系统管理员◐；seed 系统管理员=编辑。“不可授超管”需业务校验 | §6 第 3 行；PRD §8.2；seed sys:role:edit | 用户 / 产品：选定；权限码不能替代限制 <br>**【2026-12-23 已拍板】** 超管与系统管理员均可编辑角色（`sys:role:edit`）；**服务层硬校验：只有超管能改动超管角色、授予超管角色**。种子/文档已落，服务层实现归后续切片（SC-045 等仍按既有 BDD 执行）。 |
| PM-OPEN-09 | sys:export:approve 是审批/驳回码，但 seed 以编辑授给财务、数据分析；同码难分申请人与审批人 | §6 第 8 行；CSV sys:export:approve 的 role_grant notes | 财务 / 产品 / 架构：拆申请与审批码或加业务校验 <br>**【2026-12-23 已拍板 A4】** 导出拆 `sys:export:apply`（创建申请）与 `sys:export:approve`（审批），`sys:export:view` 仅保留 GET 查询；按 Q11，财务/数据分析不再持 `sys:export:approve`，改为 apply+view，运营负责人审批、运营自申请转超管。 |
| PM-OPEN-10 | 6 个非 GET 的 x-permission:null（2 公开 + 4 仅登录）是否接受；“每个写接口有权限码”字面为 147/153 | §3.2；CSV contract_login_only / contract_public | 架构 / 安全：接受 ASM-API-04 例外，或升版补码 <br>**【2026-12-23 已拍板 A4】** 接受 6 个非 GET `x-permission:null` 写接口的契约例外（login/refresh/logout/otp-send/otp-verify/upload-token），不建权限点；安全评审仍可在后续切片补强。 |
| PM-OPEN-11 | 菜单只是候选：无 M/C 页面菜单；7 个码在 PRD §4.1 未单列（院系/数据源/收款账户/消息记录） | §5；CSV menu_basis=候选（…未单列） | 架构：确定菜单、component 与 menu_id <br>**【2026-12-23 已拍板 A4】** 按 PERMISSION-MAP 候选建 10 M+55 C 菜单；前端组件未实现前隐藏（visible=1/component=null），路由与页面实现归后续切片。 |
| PM-OPEN-12 | 现有 sys_menu 只有 35 个 F 点；130 个 x-permission 未成 sys_menu.perms：79 API-only、19 通配展开、仅 32 exact 命名 | §3.1、§4.2；I1-02 SQL；CSV api_perm | 架构 / 后端：建 130 权限点并入角色授权（需 CR） <br>**【2026-12-23 已拍板 A4】** 130 个 API 码 + 导出 apply = 131 个 F 点全部建 `sys_menu` 并完成角色授权（381 条）；机读 `final_perm/final_menu/final_grant`。 |
| PM-OPEN-13 | S2–S4 字段级/未成年人合规：谁可看完整手机号、证件、银行卡、导出；缺逐角色字段白名单 | PRD §3.2/§9.2；PRE-07；本表只有功能权限 | 法务 / 安全：确认字段级授权、X-Sensitive-Token、保留/导出 <br>**【仍开放】** 字段级/未成年人合规与逐字段白名单、X-Sensitive-Token 策略，需法务/安全确认，不在本权限点回写范围。 |
| PM-OPEN-14 | CLAR-016 的后台管理员名单、角色分配、各审批人名单未给（上线前置，不阻断本文） | PRD-002 / CLAR-REG-001 CLAR-016 | 用户 / 业务负责人 <br>**【仍开放】** 上线前管理员/审批人名单（CLAR-016）未给，不阻断本版种子。 |
| PM-OPEN-15 | 零实现/零 EVD：MATRIX 194 行中仅既有 TC-089 通过（EVD-001）；本文不改 MATRIX、无新增执行 | MATRIX.csv；§7；本文为候选 | 测试 / 实现：实现后再逐条执行 <br>**【仍开放】** 零实现/零 EVD：本版仅种子、文档与门禁；TC/BDD/MATRIX 未改，未执行验收，不得宣称验收通过。 |

**最优先（用户/法务一侧）**：PM-OPEN-13 需法务确认；PM-OPEN-01、02、04、06、08 需用户/产品裁决。其余由架构实现；任何确认前都不得把候选写成已定。

## 9. CSV 用法与复算

主文件：[PERMISSION-MAP-001.csv](PERMISSION-MAP-001.csv)（UTF-8、首行表头、RFC4180 引号；一行一个 `record_id`；空字段=不适用）。它只有一个混合 schema，用 `record_type` 过滤；**不是**5 个有相同列的扁平表。

| record_type | 行数 | 用来做什么 |
| --- | --- | --- |
| role | 9 | 角色、role_id、role_key_sql/role_key_prd、seed 非—数量与数据范围 notes |
| seed_perm | 35 | seed 35 行的功能、展开 api_perm_codes、op/write 计数、菜单候选、负向锚点 |
| role_grant | 315 | 9×35 全部格：role_name+seed_perm_code→seed_level 原值；mapping_status / notes；包含 — 格 |
| api_perm | 130 | 每个 x-permission：api_ids、op_count/write_count、菜单候选、来源、代表负向用例、mapping_status |
| api_op | 282 | 每个 operation：api_id、method、path、summary、x-permission、api_perm_code、menu_*、负向用例（NEG-<api-id>） |
| final_perm | 131 | **1.2.0 最终 F 权限码**：130 个 API 非空去重码 + `sys:export:apply`；`record_id=FP-###` |
| final_menu | 65 | **1.2.0 菜单**：10 M +55 C（`record_id=MENU-<menu_id>`，含 parent/type/visible） |
| final_grant | 381 | **1.2.0 角色授权**：9 角色×最终码；`record_id=FG-####`，含 role_id/api_perm_code/menu_id/grant_source |

常用列：`record_id`（唯一）、`api_perm_code`（API-001 的 x-permission 原码）、`api_id`（x-api-id）、`seed_perm_code`、`api_perm_codes`/`api_ids`（竖线 `|` 分隔）、`op_count`/`write_count`、`menu_l1`/`menu_l2`/`menu_basis`、`neg_case_id`/`neg_rule`/`neg_case`、`existing_trace`（SC/TC 竖线）、`mapping_status`、`notes`。

只读过滤例：`record_type = api_op AND mapping_status = contract_protected` → 273 个受保护 op；再看 `write` 列得 147。`record_type = api_perm AND mapping_status = api_only_unseeded` → 79。`record_type = role_grant AND mapping_status = semantic_conflict_readonly_as_write` → 18。`record_type = api_op` 中每个 `neg_case_id` 唯一，共 282。

**复算/验证（1.2.0）**：`PYTHONPATH=<pydeps> python3 scripts/ai-gates/check_slx_rbac.py` → PASS：9 角色 canonical+scope、131 F perms（130 API+export:apply）、10 M/55 C、381 role_menu（各角色点数见 §10.3）、数据分析只读不变式、租户套餐同步、base/full 块一致。`bash scripts/ai-gates/run_all.sh` 全绿（详见 §10.8）。

改动限制（1.2.0 已获 2026-12-23 CR 授权）：本版按 A3/A4/A5 仅改 [PERMISSION-MAP-001.md](PERMISSION-MAP-001.md)/[.csv](PERMISSION-MAP-001.csv)、`scripts/ai-gates/check_slx_rbac.py`、base/full `ry_vue_5.X.sql` 的 SHLX RBAC 种子区、PRD-002-admin，并新增幂等差额脚本；未改 API-001（contract agent 线）、CR-REG-001/READINESS-003/README/AGENTS/DATA-*/PRD-001/TC/BDD/MATRIX/API-002。`permission_matrix.csv` 保留为 0.1.0 历史依据，不回改；旧 35 F/127 授权的语义由 final_* 记录承接。


## 10. 1.2.0 回写落地（A3/A4/A5，2026-12-23 用户批准）

> 本节是 0.2.0 的落地记录。机读明细：CSV `final_perm`（131）、`final_menu`（65）、`final_grant`（381）；SQL：base/full `ry_vue_5.X.sql` 尾部 `-- SLX RBAC 1.2.0` 块（两文件逐字节一致）；差额 DDL：[RBAC-biz-data-scope-DDL.sql](../../shanliuxue-admin/reports/validation/RBAC-biz-data-scope-DDL.sql)。

### 10.1 范围与版本

- 授权依据：用户 2026-12-23 拍板 A3（canonical 角色码）、A4（130 权限点/只读 view/通配展开/导出拆分/sys:role:edit/6 个 null 例外/候选菜单）、A5（biz_data_scope）。
- 文档版本：PERMISSION-MAP-001 0.1.0→**0.2.0**；PRD-002-admin 1.0.0→**1.1.0**（status 保持“已冻结”，变更走本次已授权 CR；PRD 旧角色码作废以 canonical 映射回写）。
- 不包含：API-001.yaml 本体（contract agent 同步导出拆分）、DATA-* 与业务新表 DDL（ddl agent）、sys_oper_log/sys_user 块（PR #36/#41）、TC/BDD/MATRIX/PRD-001/API-002。

### 10.2 最终权限码集合：130 基线 + 导出申请 = 131

从当前 API-001.yaml 静态抽取非空 `x-permission`：282 operation 中 273 个非空、去重 **130** 个；9 个 `null`（3 公开 + 6 仅登录）。套用 A4：

1. **18 处只读冲突改 view**：候选 view 码均已在 130 集合内（`sys:user:view`、`sys:param:view`、`trade:order:view` 等），不新增码。
2. **2 个通配展开**：`content:*:edit`→12、`content:*:publish`→7，共 19 个具体码，均在 130 内，不保留通配。
3. **导出拆分新增 1 码**：原 `sys:export:view` 同时挂 GET 查询与 POST 创建导出申请；按 A4 拆为 `sys:export:apply`（POST 创建申请）与 `sys:export:approve`（审批），`sys:export:view` 仅保留 GET。**因此最终 F 点为 131（130 + `sys:export:apply`），而非恰好 130。**
   - contract agent 会在 API-001 同步把 POST `/sys/export-tasks` 的 `x-permission` 改为 `sys:export:apply`；合并后 API 非空去重将变为 131，门禁以“API 130 + 规则增量 apply”推导，二者一致、不重复计数。
4. **6 个 null 写接口不建码**：`auth/login`、`auth/refresh`（公开）与 `auth/logout`、`auth/otp/send`、`auth/otp/verify`、`files/upload-token`（仅登录）。
5. `user:status:review` 无 API 挂点（PM-OPEN-05 仍开放），本版不建 F 点。

<details><summary>最终 131 个 F 权限码（点击展开；与 CSV final_perm 一致）</summary>

- `analytics:export`
- `analytics:view`
- `cert:change:review`
- `cert:change:view`
- `cert:offer:review`
- `cert:offer:view`
- `cert:student:review`
- `cert:student:view`
- `cert:teacher:review`
- `cert:teacher:view`
- `config:about:edit`
- `config:about:view`
- `config:home:edit`
- `config:home:publish`
- `config:home:view`
- `config:invite:edit`
- `config:invite:view`
- `config:search:edit`
- `config:search:view`
- `config:switch:edit`
- `config:switch:view`
- `content:case:edit`
- `content:case:review`
- `content:case:view`
- `content:credit:edit`
- `content:credit:publish`
- `content:credit:view`
- `content:faculty:edit`
- `content:faculty:view`
- `content:hot:edit`
- `content:hot:view`
- `content:league:edit`
- `content:league:view`
- `content:lecture:edit`
- `content:lecture:publish`
- `content:lecture:view`
- `content:major:edit`
- `content:major:publish`
- `content:major:view`
- `content:plan:edit`
- `content:plan:publish`
- `content:plan:view`
- `content:project:edit`
- `content:project:publish`
- `content:project:view`
- `content:ranking:edit`
- `content:ranking:publish`
- `content:ranking:view`
- `content:source:edit`
- `content:source:view`
- `content:university:edit`
- `content:university:export`
- `content:university:import`
- `content:university:publish`
- `content:university:view`
- `crm:appointment:update`
- `crm:appointment:view`
- `crm:lead:update`
- `crm:lead:view`
- `dashboard:view`
- `exam:ai:edit`
- `exam:ai:view`
- `exam:other:edit`
- `exam:other:publish`
- `exam:other:view`
- `exam:record:view`
- `exam:rule:edit`
- `exam:rule:publish`
- `exam:rule:view`
- `exam:translation:edit`
- `exam:translation:view`
- `finance:account:edit`
- `finance:account:view`
- `finance:remittance:recheck`
- `finance:remittance:review`
- `finance:remittance:view`
- `growth:coupon:edit`
- `growth:coupon:grant`
- `growth:coupon:publish`
- `growth:coupon:view`
- `growth:points:adjust`
- `growth:points:approve`
- `growth:points:edit`
- `growth:points:view`
- `message:agreement:edit`
- `message:agreement:view`
- `message:cs:edit`
- `message:cs:view`
- `message:push:edit`
- `message:push:view`
- `message:record:view`
- `message:template:edit`
- `message:template:view`
- `sys:approval:approve`
- `sys:approval:view`
- `sys:audit:view`
- `sys:dict:edit`
- `sys:dict:view`
- `sys:export:apply`
- `sys:export:approve`
- `sys:export:view`
- `sys:param:edit`
- `sys:param:view`
- `sys:role:edit`
- `sys:role:view`
- `sys:user:edit`
- `sys:user:view`
- `trade:aftersale:edit`
- `trade:aftersale:view`
- `trade:goods:edit`
- `trade:goods:publish`
- `trade:goods:view`
- `trade:order:ship`
- `trade:order:update`
- `trade:order:view`
- `ugc:appeal:review`
- `ugc:appeal:view`
- `ugc:city:edit`
- `ugc:comment:moderate`
- `ugc:discussion:moderate`
- `ugc:post:feature`
- `ugc:post:moderate`
- `ugc:post:view`
- `ugc:report:handle`
- `ugc:report:view`
- `ugc:sensitive:edit`
- `ugc:sensitive:view`
- `ugc:topic:edit`
- `ugc:topic:view`
- `user:status`
- `user:view`

</details>

### 10.3 角色授权汇总（381 条 sys_role_menu）

| role_id | 角色 | canonical role_key | biz_data_scope | F 授权数 | 功能域要点 |
| --- | --- | --- | --- | ---: | --- |
| 1 | 超级管理员 | `superadmin` | ALL | 131 | 全量 131 点（含系统域与全部业务域） |
| 101 | 运营负责人 | `operation_lead` | ALL（不含系统账号） | 119 | 几乎全业务域 + sys:approval/export/dict/param/audit 只读；无 user/role/dict 写 |
| 102 | 内容运营 | `content_operator` | CONTENT | 33 | 内容编辑/发布/导入导出、院校与考试配置、话题；无社区审核与系统写 |
| 103 | 内容审核员 | `content_auditor` | COMMUNITY | 15 | 社区审核/举报/申诉/敏感词 + 用户状态处置 |
| 104 | 认证审核员 | `certification_auditor` | CERT | 11 | 学生/教师/变更/offer 四类认证审核 + 对应 view |
| 105 | 财务 | `finance` | FINANCE | 12 | 收款账户/汇款审与复核/订单售后只读/导出申请；无导出审批 |
| 106 | 客服 | `customer_service` | ASSIGNED | 14 | CRM 线索预约、订单发货/更新、售后、积分调整；无审批/财务写 |
| 107 | 数据分析 | `data_analyst` | ALL_READONLY | 34 | 全业务 view 只读 + 自助 analytics:export/sys:export:apply；无任何写码 |
| 108 | 系统管理员 | `system_admin` | SYSTEM | 12 | 用户/角色/参数/字典的 edit+view、审计、导出申请与 view、工作台 |
| **合计** |  |  |  | **381** | 超管 131 全量；数据分析 34 全只读+2 自助；系统管理员 12 仅系统域 |

- 授权以 `permission_matrix.csv` 35×9 等级为骨架：全权=写动作+view、审核=review 动作+view、编辑=edit 动作+view、只读=仅 view、—=无；再按 PRD §3.1/§8.1/§8.2 与 Q11 补全 79 个 API-only/生命周期码。
- 导出特例（Q11）：`sys:export:approve` 仅超管/运营负责人（运营审批；运营自申请转超管）；财务、数据分析旧“编辑=可审批”语义移除，改为 `sys:export:apply`+`sys:export:view`。
- 数据分析只读不变式由门禁强制：除 `analytics:export`（脱敏报表自助导出）与 `sys:export:apply`（导出申请）外无任何写/审批/状态码。
- 旧 I1-02 的 127 条授权语义已保留或扩展（`user:status:review` 因无端点跳过）；机读逐码对照见 CSV `final_grant`（381 行，含 `grant_source`：seed_level/readonly_view/wildcard_expand/api_only/export_split）。

### 10.4 A5 数据范围落库（biz_data_scope）

`syst_role` 新增列（base/full 建表段与差额脚本一致）：

```sql
biz_data_scope varchar(32) DEFAULT NULL
  COMMENT '业务数据范围：ALL=全部（运营负责人 ALL 不含系统账号）/CONTENT=内容线/COMMUNITY=社区内容/CERT=认证材料/FINANCE=资金订单/ASSIGNED=本人跟进或负责/ALL_READONLY=聚合只读/SYSTEM=系统配置（A5，2026-12-23）'
```

| role_id | role_key | biz_data_scope | 说明 |
| --- | --- | --- | --- |
| 1 | superadmin | `ALL` | 超管全部 |
| 101 | operation_lead | `ALL` | **不含系统账号**：后台用户/系统账号的可见性由 `sys:user:view` 等功能权限与服务层过滤共同控制，不另设枚举值 |
| 102 | content_operator | `CONTENT` | 内容线 |
| 103 | content_auditor | `COMMUNITY` | 社区内容 |
| 104 | certification_auditor | `CERT` | 认证材料 |
| 105 | finance | `FINANCE` | 资金与订单 |
| 106 | customer_service | `ASSIGNED` | 本人跟进/负责 |
| 107 | data_analyst | `ALL_READONLY` | 聚合数据只读 |
| 108 | system_admin | `SYSTEM` | 系统配置，不含业务敏感数据 |

- 同时补 `is_builtin tinyint(1) NOT NULL DEFAULT 0`（9 个 SHLX 角色=1）。
- 存量库执行幂等差额：[RBAC-biz-data-scope-DDL.sql](../../shanliuxue-admin/reports/validation/RBAC-biz-data-scope-DDL.sql)（`information_schema` 守卫 ADD + 无条件 MODIFY 注释 + 9 角色 UPDATE，可重复执行）。
- RuoYi 模板原 `data_scope`（部门数据范围）保留不动，与业务 `biz_data_scope` 分层。

### 10.5 `sys:role:edit` 规则（PM-OPEN-08，2026-12-23 拍板）

- 超管（`superadmin`）与系统管理员（`system_admin`）**均可编辑角色**（功能码 `sys:role:edit`，种子均授）。
- **服务层硬校验（实现归后续切片）**：只有超管能改动超管角色（role_id=1/`superadmin`），也只有超管能把超管角色授予其他账号；系统管理员可管理普通业务角色，但不得改/授超管。
- 该约束是服务端业务规则，**不能仅靠菜单/权限码表达**；SC-045 等冻结 BDD 的执行与角色编辑接口的服务层实现留在实现切片，本版不声称已生效。

### 10.6 菜单与租户套餐

- M 10 个：`menu_id 3200–3209`（对应 10 个一级域）；C 55 个：`3210–3264`；F 131 个：`3001–3131`，F 的 `parent_id` 均指向对应 C，C 指向 M。
- M/C 依据 PERMISSION-MAP 候选菜单生成；前端页面/组件未实现，统一 `visible='1'`（侧边栏隐藏）、`component=NULL`、`path` 保留候选、`perms=''`；F 行 `perms` 精确等于最终码，`menu_type='F'`。
- 每个菜单 id 经 `FIND_IN_SET` 守卫同步进 `sys_tenant_package.menu_ids`（base/full 一致）；旧 3000–3035 隐藏分组与旧 role_menu 在块内先 `DELETE ... WHERE menu_id BETWEEN 3000 AND 3299` 再插入，保证可重复执行。

### 10.7 MySQL 真实验证（2026-12-23）

客户端：`/opt/homebrew/opt/mysql@8.0/bin/mysql -h127.0.0.1 -uroot -proot --default-character-set=utf8mb4`。

1. **本地存量库 `shanliuxue_admin`**：改写前 9 角色 `biz_data_scope` 全 NULL、菜单 36（3000–3035）、SHLX role_menu 92（101–108）。
   - 执行 `RBAC-biz-data-scope-DDL.sql` 两次：首次 ADD 列（旧 `varchar(20)`→`varchar(32)`）+ 赋值，第二次 no-op；9 行 scope 正确、`is_builtin=1`。
   - 执行 base 尾部 RBAC 1.2.0 块两次：第二次结果不变；`sys_menu` 3000–3299 = F131/M10/C55，F 去重码 131，SHLX role_menu（含 role 1）381 行、无 `(role_id,menu_id)` 重复。
   - 数据分析写码违规查询 = 0（`perms` 非 `:view` 且不在 `analytics:export`/`sys:export:apply`/`%:export` 自助白名单）。
   - 备注：本地 role_id=1 另有 39 行范围外历史模板菜单（`2001–2079` 流程/业务），非本次种子（base/full 仅给模板 role 3 播种），按“不动无关块”保留；它们不影响 SHLX 权限集合。
2. **临时库 fresh import**：`slx_fresh_base`（57 表）与 `slx_fresh_full`（102 表）分别整库导入，退出码 0、无 ERROR；两库均为 F131/M10/C55、381 授权、9 scope、列存在；对 fresh 库再执行差额 DDL 无 ERROR（no-op）。验证后两临时库已 `DROP DATABASE`。

### 10.8 门禁结果

- `PYTHONPATH="<agent>/pydeps" python3 scripts/ai-gates/check_slx_rbac.py`：

```text
PASS: 9 roles canonical+scope, 131 F perms (130 API + export:apply), 10 M/55 C menus,
381 role_menu grants (superadmin=131, operation_lead=119, content_operator=33,
content_auditor=15, certification_auditor=11, finance=12, customer_service=14,
data_analyst=34, system_admin=12), analyst readonly invariant, tenant package, base/full identical
```

- `bash scripts/ai-gates/run_all.sh`：matrix/coverage/docs-structure/slx-config/**slx-rbac**/api-field-supplements/openapi 全部 PASS，`ALL DOC GATES PASS`。

### 10.9 未完成 / 冲突 / 后续切片

- **契约对账**：`sys:export:apply` 的 API-001 改制由 contract agent 同步；本版按已批规则前向包含。若合并后 API 码集合与本地推导有差异，以规则文档+API 合并结果为准并由门禁复算。
- **PM-OPEN-05**：`user:status:review` 无端点，未建点；**PM-OPEN-06**：SC-045 提交发布前置冲突未解决；**PM-OPEN-13/14/15**：字段级授权、管理员名单、TC/EVD 执行仍开放。
- **服务层未实现**：`@SaCheckPermission`、`sys:role:edit` 超管硬校验、`biz_data_scope` 行级过滤、菜单前端路由/组件均为后续实现切片；本版不代表运行时授权生效或验收通过。
- **旧模板角色**：base/full 中 RuoYi 模板角色 3–11（含 `data_scope` 等）与 `sys_oper_log`/`sys_user` 块未在本次改动范围；新业务表 DDL 由 ddl agent 负责。
- **授权为文档/种子级**：381 条是菜单-角色关联，实际生效还需后端鉴权、缓存失效与 EVD；不得据此宣称 SC/TC 通过。
