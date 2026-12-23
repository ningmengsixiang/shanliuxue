# I1-04 前端后台账号页接入（WIP）

- 日期：2026-12-23
- 对应：I1-04 后台账号接口前端收尾 / REQ-ADM-074（ADM-M15-01）/ US-174 / SC-046 / TC-046
- 切片：`feat/i1-04-admin-user`（**本次仅改工作区，未执行 git commit/branch/push/checkout，由主控统一提交**）
- 后端基线：`I1-04-后台账号接口-WIP.md`（6 个 operation 已实现并通过契约/集成测试与 TC-046 HTTP 验收）
- 前端基线：Vben Admin 5.7 monorepo，应用 `apps/base-web`（pnpm 10 / Node 22）

## 1. 改动文件

| 文件（绝对路径） | 改动 |
| --- | --- |
| `/Users/wanzichanpinjingli/Desktop/shanliuxue_v2.0/shanliuxue-admin/frontend/apps/base-web/src/api/system-admin.ts` | 末尾新增「后台账号」类型与 6 个接口函数（+180 行）。 |
| `/Users/wanzichanpinjingli/Desktop/shanliuxue_v2.0/shanliuxue-admin/frontend/apps/base-web/src/views/system/user/index.vue` | 整页由模板 `/system/user` 改造为 `/shlx/sys/users` 后台账号页（727 行，含列表/筛选/详情/新增/编辑/停用/重置密码）。 |
| `/Users/wanzichanpinjingli/Desktop/shanliuxue_v2.0/shanliuxue-admin/frontend/apps/base-web/src/api/system-admin.test.ts` | 新增最小 vitest 单测 6 例（147 行），mock `#/api/request`，校验 URL、参数映射与响应解包。 |

未改：后端、`docs/` 冻结基线、`packages/@core`、`packages/@effects`、`package.json`、lockfile、任何依赖；未新增依赖。

## 2. 接口与字段对照

### 2.1 类型（以 `ShlxSysUser*` BO/VO 与 API-001-FIELDS-002 §2.12–2.14、§4.1–4.6 为准）

- `ShlxRoleBrief`：`roleId/roleCode/roleName`（均 string，roleCode/roleName 可空）。
- `ShlxSysUserItem`：`userId`(string)、`username`、`realName`、`phoneMasked`(可空)、`email`(可空)、`status`(`enabled`/`disabled`)、`mfaEnabled`(boolean)、`roles: ShlxRoleBrief[]`、`lastLoginAt`、`createdAt`、`updatedAt`。
- `ShlxSysUserDetail extends ShlxSysUserItem`：`roleIds: string[]`、`sessionVersion?: number`、`phone?: null`（本切片恒 null）。
- 请求体：
  - 创建 `ShlxSysUserCreatePayload`：`username/realName` 必填，`phone/email/roleIds/mfaEnabled/status/initialPassword` 可选；`roleIds` 为 `string[]`（至少 1 个，前端强校验）。
  - 更新 `ShlxSysUserUpdatePayload`：`realName` 必填；`username/phone/email/roleIds/mfaEnabled/status` 可选；`roleIds` 传则全量覆盖；`phone=''` 表示清空手机号，省略表示不变。
  - 停用 `ShlxSysUserDisablePayload`：`reason?`（≤255）。
  - 重置密码 `ShlxSysUserResetPasswordPayload`：`newPassword` 必填（8–64）、`forceChangeOnNextLogin?`、`reason?`（≤255）。
- 响应：列表 `TableDataInfo`（`rows/total`）；详情/创建/更新/停用/重置均为 `R<T>`，取 `data`。停用结果含 `userId/status/sessionVersion/disabledAt`；重置结果含 `userId/resetAt/sessionVersion/forceChangeOnNextLogin`。

### 2.2 函数与 HTTP 映射

| 前端函数 | method + path | 权限码 |
| --- | --- | --- |
| `getShlxUserListApi(page, formValues)` | GET `/shlx/sys/users` | `sys:user:view` |
| `getShlxUserDetailApi(userId)` | GET `/shlx/sys/users/{id}` | `sys:user:view` |
| `createShlxUserApi(data)` | POST `/shlx/sys/users` | `sys:user:edit` |
| `updateShlxUserApi(userId, data)` | PUT `/shlx/sys/users/{id}` | `sys:user:edit` |
| `disableShlxUserApi(userId, data?)` | POST `/shlx/sys/users/{id}/disable` | `sys:user:edit` |
| `resetShlxUserPasswordApi(userId, data)` | POST `/shlx/sys/users/{id}/reset-password` | `sys:user:edit` |

列表查询参数映射（与后端 controller 一致）：`page`（取自 `currentPage`）、`pageSize`、`sortBy`、`sortOrder`（取自 vxe `sort.order`，沿用 `views/system/dict` 先例）、`keyword`、`status`、`roleId`、`mfaEnabled`。注意 `mfaEnabled=false` 是有效筛选值，显式判断 `true/false` 后才传，避免被 `|| undefined` 吞掉。`createdAtFrom/createdAtTo` 后端支持但本切片筛选 UI 未暴露（任务仅要求 keyword/status/roleId/mfaEnabled）。

## 3. 页面能力

- 列表列（顺序）：序号、**账号（首个数据列，超链接，点击查看详情）**、姓名、手机号掩码 `phoneMasked`、邮箱、角色（`roles` 渲染为 antd `Tag`）、状态（`BaseStatusTag`：启用 positive / 停用 risk）、二次验证（已开启 positive / 未开启 neutral）、最近登录、创建时间、操作。
- 筛选：关键字（账号/姓名）、状态、角色（`roleId` 下拉）、二次验证（布尔）。
- 详情：`base-modal-md` + `Descriptions`，含账号/姓名/掩码手机号/邮箱/角色/状态/二次验证/最近登录/创建/更新时间/会话版本；`phone` 恒不展示明文。
- 新增：`base-modal-md`、`base-form-grid-2`，字段为账号、姓名、手机号、邮箱、角色多选、二次验证开关、状态、初始密码（选填，8–64；留空由系统生成，当前版本不回显）。
- 编辑：`base-modal-md`，账号禁用；角色多选（`roleIds` 全量覆盖，保存时始终提交数组）；手机号不回显明文，留空=不变，提供「清空已绑定手机号（掩码）/撤销清空」，清空时提交 `phone:''`；状态只读展示（停用走专用接口以留痕并注销会话）。
- 停用：`Modal.confirm` 二次确认（提示旧登录态立即失效），成功后刷新列表。超级管理员 `userId==='1'` 与当前登录账号隐藏停用按钮（后端同样禁止）。
- 重置密码：`base-modal-sm`，新密码/确认密码（8–64 位，与 BO 一致；旧模板 5–20 位校验已废弃）、「下次登录强制改密」开关（默认开）、重置原因（选填）。
- 权限收敛：`useAccessStore().accessCodes`，`*:*:*` 超管通配；查看/账号链接受 `sys:user:view` 控制，新增/编辑/停用/重置受 `sys:user:edit` 控制；操作列在无权限时至少保留「查看」或 `-`，不会为空。
- 角色下拉：沿用 `getRoleOptionselectApi()`（GET `/system/role/optionselect`，模板既有接口），`roleId` 由 number 转 string 以匹配新契约；**未新增任何后端接口**。
- 已移除的模板能力：部门、岗位、性别、删除（单条/批量）、批量重置密码、批量分配角色、模板 `authRole` 单独授权弹窗（角色改为编辑表单内多选全量覆盖）。

## 4. 前端铁律落实

- 内容区由 `BaseSearchTablePage`/`BasePage` 统一白底卡片，无页面级标题；页面操作在 `#actions`。
- 状态/二次验证均用 `BaseStatusTag`（语义色，无裸色值）；空值用 `var(--base-muted)`。
- 弹窗按字段数选尺寸：新增/编辑/详情 `base-modal-md`（7–11 字段，2 列），重置密码 `base-modal-sm`（4 字段，1 列）；表单用 `base-form-grid-*`，重置原因按先例置于网格外整行。
- 控件宽度由全局样式保证，页面不手写宽度；业务页仅使用 antd + `@base/ui-kit` + vxe Grid；未引用 `@vben/common-ui`/`@vben-core/**`（`@vben/stores` 与 `views/flowable` 既有写法一致）。
- 未改 `@core`/`@effects`，未加依赖。

## 5. 测试真实结果（2026-12-23，frontend 根目录）

1. `pnpm lint`（`vsh lint`：oxfmt --check + oxlint）
   - 首次失败：`system-admin.ts`、`user/index.vue` 格式不符；测试文件 `import(first)`（`vi.mock` 位于静态 import 之间）；页面一处 `unicorn/no-nested-ternary`。
   - 处理：`oxfmt` 格式化；import 置顶（`vi.mock` 置于 import 后，Vitest 提升执行）；手机号 payload 改为显式分支变量。
   - 复跑最终输出：`All matched files use the correct format. Finished in 2075ms on 1113 files`；`Found 0 warnings and 0 errors. Finished in 4.2s on 681 files with 226 rules`。**exit 0**。
2. `pnpm check:type`（`turbo run typecheck`）
   - 首次 `base-web` 报 1 个 `TS6133 'roleNames' is declared but its value is never read`（角色改用 Tag 渲染后遗留），删除后复跑。
   - 最终：`base-web:typecheck` 成功，`Tasks: 1 successful, 1 total`，**exit 0**。
3. `pnpm test:unit`（`vitest run --dom`）
   - 最终：`Test Files 36 passed (36)`、`Tests 315 passed (315)`，`Duration 3.33s`，**exit 0**。其中新增 `apps/base-web/src/api/system-admin.test.ts` 6 例全过（列表参数含 `mfaEnabled=false` 保留、详情/创建/更新/停用/重置 URL 与载荷）。
   - 日志中的 StorageManager 前缀、`use-sortable` mock 提升 warning 均为既有测试输出，与本次改动无关。

> 说明：未做需要真实后端的联调/浏览器自测（按任务约定由主控在集成验证阶段执行）；前端单测仅 mock 请求层，不构成接口联调证据。

## 6. 已知边界与发现

1. **完整手机号不可见**：`GET /shlx/sys/users/{id}` 的 `phone` 恒为 `null`，列表/详情只回掩码；X-Sensitive-Token 二次验证与敏感访问日志未接入（后端 WIP 边界 5.1）。编辑手机号时无法回显原值，故采用「留空不变 + 显式清空」交互；若用户输入新号则覆盖。
2. **`forceChangeOnNextLogin` 不落库/不强制**：重置弹窗可提交该字段（默认 true），后端当前仅回显，无获批库列、不真正强制下次改密（后端 WIP 边界 5.2）。UI 已如实提交，待后续切片落地强制逻辑。
3. **停用原因未暴露录入框**：后端 `/disable` 支持可选 `reason`（≤255，记操作日志），本切片按「二次确认」最小交互仅传 `{}`；如后续要求留痕原因，可在确认弹窗加文本域。
4. **权限码未种菜单**：`sys:user:view`/`sys:user:edit` 尚未写入 `sys_menu` 种子（后端 WIP 边界 5.4，PERMISSION-MAP api_only_unseeded）。前端按 `accessCodes` + 超管 `*:*:*` 收敛按钮；非超管账号的按钮显隐与 40301 负向未做真实登录验证。
5. **模板旧 API 保留未删**：`api/system.ts` 中 `getUserListApi/getUserDetailApi/addUserApi/updateUserApi/resetUserPwdApi/deleteUserApi` 等，以及 `api/system-admin.ts` 中 `getUserAuthRoleApi/updateUserAuthRoleApi` 等，改造后本页已不再引用；为避免影响其他模板页面/后续角色授权切片，本次未删除这些导出（删除属独立清理）。
6. **无删除/部门/岗位/批量接口**：后端 6 个 operation 之外的能力本切片不实现，页面已移除对应入口；「角色权限页（US-175）」不在本切片。
7. **创建初始密码不回显**：不传 `initialPassword` 时后端随机生成 16 位且不返回、不通知；前端仅在用户主动填写时提交，并在占位符提示「留空由系统生成」，未伪造展示密码。
8. **排序参数**：沿用字典页 `sortBy`/`sortOrder`（vxe `sort.order`）映射；可排序列为账号、姓名、最近登录、创建时间（后端白名单内）。
9. 列表时间字段按 ISO 字符串用 dayjs 格式化为 `YYYY-MM-DD HH:mm:ss`；后端返回的 `createdAt` 等为 date-time。

## 7. 提交与证据

- 工作区改动 3 个文件（2 改 1 新增），未提交；建议提交信息：`feat(admin): 后台账号页接入 /shlx/sys/users [REQ-ADM-074] [ADM-M15-01]`（具体以主控提交规范为准）。
- 本次无 EVD/HTTP 联调证据；前端门禁真实输出见 §5。集成验证（真实后端 6 接口、权限负向、停用失效 40101）沿用后端 EVD-003 并由主控在集成阶段补充。
