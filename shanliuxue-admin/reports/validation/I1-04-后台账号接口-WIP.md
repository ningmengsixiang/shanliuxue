# I1-04 后台账号接口（WIP）

- 日期：2026-12-22
- 对应：I1-04 后台账号接口 / REQ-ADM-074（ADM-M15-01）/ US-174 / SC-046 / TC-046
- 基线：`de78f65`（main，PR #35 合并后）
- 分支：`feat/i1-04-admin-user`
- 状态：**后端 6 个 operation 已实现并通过本地契约/集成测试（8 例）与 TC-046 HTTP 验收（EVD-003，22 项断言全 PASS）；前端后台账号页面尚未接入；二次验证/X-Sensitive-Token、角色权限页（US-175）不在本切片。**

## 1. 已实现接口（6 个 operation）

| API ID | method path | 权限 | 写保护 |
| --- | --- | --- | --- |
| API-SYS-USER-LIST | GET /shlx/sys/users | sys:user:view | — |
| API-SYS-USER-CREATE | POST /shlx/sys/users | sys:user:edit | @RepeatSubmit + @Log（排除 initialPassword、phone） |
| API-SYS-USER-GET | GET /shlx/sys/users/{id} | sys:user:view | — |
| API-SYS-USER-UPDATE | PUT /shlx/sys/users/{id} | sys:user:edit | @RepeatSubmit + @Log（排除 phone） |
| API-SYS-USER-DISABLE | POST /shlx/sys/users/{id}/disable | sys:user:edit | @RepeatSubmit + @Log |
| API-SYS-USER-RESET-PASSWORD | POST /shlx/sys/users/{id}/reset-password | sys:user:edit | @RepeatSubmit + @Log（排除 newPassword） |

实现文件：
- `shanliuxue-admin/backend/ruoyi-modules/ruoyi-system/src/main/java/org/dromara/system/controller/system/ShlxSysUserController.java`
- `.../service/ShlxSysUserService.java`、`ShlxPhoneCrypto.java`
- `.../domain/bo/ShlxSysUserCreateBo.java`、`ShlxSysUserUpdateBo.java`、`ShlxSysUserDisableBo.java`、`ShlxSysUserResetPasswordBo.java`
- `.../domain/vo/ShlxRoleBriefVo.java`、`ShlxSysUserItemVo.java`、`ShlxSysUserDetailVo.java`、`ShlxSysUserDisableVo.java`、`ShlxSysUserResetPasswordVo.java`
- `.../domain/SysUser.java`（扩展 5 列映射）

跨切片共用改动（本切片一并落地）：
- `ruoyi-common/ruoyi-common-satoken/.../SaTokenExceptionHandler.java`：登录/权限异常码对齐 API-001 `x-error-codes` —— 40101 未登录或令牌无效、40102 令牌过期（NotLoginException.TOKEN_TIMEOUT）、40301 无权限（原模板 401/403）。
- `shanliuxue-admin/frontend/apps/base-web/src/api/request.ts`：业务码 401/40101/40102 视为需重新认证（兼容旧 401；未跑前端 typecheck）。

字段/口径：
- 模板 `status`：`'0'`↔enabled、`'1'`↔disabled；`mfa_enabled`/`session_version` 存量 NULL 分别读作 false / 0。
- 列表 `SysUserItem`：userId(string)、username、realName←nick_name、phoneMasked、email、status、mfaEnabled、roles[]（roleId/roleCode/roleName，按 roleId 升序）、lastLoginAt←login_date、createdAt、updatedAt。
- 列表参数：keyword（username/nick_name 模糊）、status、roleId、mfaEnabled、createdAtFrom/To(ISO 8601)、page（默认 1）、pageSize（1–100 默认 20）、sortBy/sortOrder；sortBy 白名单 createdAt/updatedAt/username/realName/lastLoginAt/userId（另容 snake_case），默认 createdAt 倒序；非法参数 → 40001。
- 详情 `SysUserDetail`：SysUserItem 字段 + roleIds(string[]) + sessionVersion(int)；`phone` 恒为 null（见边界 5.1）。
- 创建：username 唯一（tenant 内）、realName 必填、roleIds 至少 1 个且须存在（不存在→40001）；status 默认 enabled、mfaEnabled 默认 false、sessionVersion=0；initialPassword 不传则 SecureRandom 生成 16 位但不返回也不通知（只入库 bcrypt）。
- 手机号：新写入只写 `phone_cipher`(AES-256-GCM，IV12+密文+tag)、`phone_hash`(HMAC-SHA256 64hex)、`phone_mask`(3+****+4)，`phonenumber` 写空串；存量明文 `phonenumber` 不迁移，读时现算掩码。
- 更新：realName 必传；其余字段 null=不变；roleIds 传则全量覆盖（空数组=清空）；phone 传空串=清空三列。PUT 把 status 置为 disabled 时与 /disable 同口径（session_version+1 并注销会话）。
- 停用：status→'1'、`session_version=coalesce(session_version,0)+1`、`StpUtil.logout("sys_user:"+userId)`；重复停用幂等（不再自增）；禁止停用超级管理员（user_id=1）与当前登录账号（仅登录态下判断）。
- 重置密码：BCrypt 写入新密码、`session_version+1`、注销全部会话；`forceChangeOnNextLogin` 仅回显（见边界 5.2）。
- ServiceException 错误码：40001 参数 / 40002 业务（如 username 已存在）/ 40401 不存在；路径 id 非数字 → 40001。
- 数据权限：service 内对 userMapper/userRoleMapper/roleMapper 的访问统一包 `DataPermissionHelper.ignore(...)`（与模板 SysProfileController 写法一致），访问控制由 `@SaCheckPermission` 承担。

## 2. DDL 差值（按 DDL-REVIEW-001 R-03/R-06/R-07/R-08/R-10）

- `sys_user` 扩 5 列（全部 NULL）：`phone_cipher VARBINARY(256)`、`phone_hash CHAR(64)`、`phone_mask VARCHAR(20)`、`mfa_enabled TINYINT`、`session_version INT`。
- 扩长 3 列：`user_name` 30→50、`nick_name` 30→50、`email` 50→100。
- 索引：`UNIQUE uk_sys_user_user_name (tenant_id, user_name)`、`KEY idx_sys_user_status (status)`、`KEY idx_sys_user_phone_hash (phone_hash)`。
- 本地预检（变更前）：sys_user 9 行，`(tenant_id, user_name)` 重复 0 行，可加唯一键。
- 可重复执行差值脚本：`shanliuxue-admin/reports/validation/I1-04-后台账号DDL差值.sql`（information_schema 判定列/索引，存在即 no-op）。
  - 本地 `shanliuxue_admin`：连续执行 2 次均 exit 0；终态 8 列定义与 3 个索引正确。
  - 空库 fresh import：base/full 各按 drop→create→import 两轮，均 exit 0；导入后 sys_user 9 行、user_name/nick_name/email 已扩长、5 新列存在；对临时库再跑差值脚本 exit 0；临时库已 DROP。
- 同步 `backend/script/sql/base/ry_vue_5.X.sql` 与 `full/ry_vue_5.X.sql`：sys_user 建表加列/索引；9 条 `insert into sys_user values(` 改为显式列名（新增列留 NULL）。
- 手机号密钥：`shlx.phone-crypto.key` 仅放 `application-dev.yml`（`${SHLX_PHONE_CRYPTO_KEY:...}` 本机样例，注释标明非生产密钥）；`application-prod.yml` 无默认值，prod 必须通过环境变量 `SHLX_PHONE_CRYPTO_KEY` 注入，缺失时 `ShlxPhoneCrypto` 启动即失败（fail-fast）。

## 3. 测试与本地验证

JDK：OpenJDK 17.0.19（JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home）。
Maven 离线：`-Duser.home=/tmp/slx-i1-04-home -Dmaven.repo.local=/tmp/slx-m2-links/repository`。

1) I1-04 测试（exit 0；Contract 2 + Integration 6 = 8，Failures 0 / Errors 0）：
`mvn -o ... -DskipTests=false -Dtest=ShlxSysUserIntegrationTest,ShlxSysUserContractTest -Dsurefire.failIfNoSpecifiedTests=false test`

- `ShlxSysUserContractTest`（2 例）：6 个 operation 的路径/HTTP 方法/权限码；写操作 @RepeatSubmit+@Log 且日志注解排除敏感入参。
- `ShlxSysUserIntegrationTest`（6 例，@SpringBootTest 真实 MySQL，@BeforeEach TenantHelper.setDynamic("000000")，finally 物理清理 sys_user_role+sys_user）：
  - listMapsLegacyRowsAndSupportsFilters：存量行映射与掩码、keyword/status/roleId/mfaEnabled 过滤。
  - createEncryptsPhoneStoresRolesAndRejectsDuplicates：创建落加密列、角色绑定、重名 40002。
  - updateAppliesPartialPatchOverwritesRolesAndDisables：局部更新、角色覆盖、PUT 停用同口径。
  - disableBumpsSessionVersionAndIsIdempotent：停用版本+1、重复停用幂等、超管禁停。
  - resetPasswordUpdatesBcryptAndBumpsSessionVersion：重置密码 bcrypt 生效、版本+1。
  - phoneCryptoRoundTripsAndMasks：AES-GCM 往返、HMAC 长度、掩码规则。

2) 既有 Shlx 回归（exit 0；6 个测试类 18 例全过，Failures 0 / Errors 0）：
`-Dtest=ShlxAppointmentIntegrationTest,ShlxAppointmentServiceTest,ShlxAppointmentSlaServiceTest,ShlxSystemParamServiceTest,ShlxSysDictIntegrationTest,ShlxSysDictContractTest`

3) 打包：`mvn -o ... -DskipTests package` 成功，`ruoyi-admin/target/ruoyi-admin.jar`（171,843,383 字节）在 8085 启动成功。

## 4. TC-046 HTTP 验收（EVD-003）

- 场景（BDD-ADM-046 / SC-046）：Given 系统管理员已停用某后台账号 → When 该账号使用原令牌调用任意接口 → Then 返回 40101，And 该账号的 session_version 已加一。
- 脚本：`node /tmp/tc046_verify.mjs`（`/auth/code` → Redis db2 验证码 → RSA+AES 加密 `/auth/login`）。
- 结果：**22 项断言全 PASS，0 FAIL**，日志见 `docs/99-assets/evidence/EVD-003-TC-046-verification.log`。
  - admin 创建临时账号 tci104_mxy757o6（roleIds=[102]，mobile 13812345678）→ phoneMasked=138****5678、phone=null、status=enabled、sessionVersion=0；DB：phone_cipher 39 字节、phone_hash 为 64hex、phone_mask、password `$2a$`。
  - 新账号登录，GET /system/user/getInfo → 200；admin POST /shlx/sys/users/{id}/disable → status=disabled、sessionVersion=1、disabledAt；DB：status='1'、session_version 0→1。
  - 原令牌再调 GET /system/user/getInfo → **code=40101 未登录或令牌无效**。
  - 再次停用幂等（sessionVersion 保持 1）；停用账号重新登录被拒；重置密码后 sessionVersion 1→2。
  - 清理：物理删除临时账号及 sys_user_role，残留 0 行；sys_user 恢复 9 行。

## 5. 边界与未做项

1. **X-Sensitive-Token 二次验证未接入**：`GET /shlx/sys/users/{id}` 的 `phone` 恒返回 null，手机号只回掩码 phoneMasked；完整手机号读取待后续敏感访问切片。
2. `forceChangeOnNextLogin` 无获批库列（DDL-REVIEW-001 未列），仅回显，不落库、不强制改密。
3. `@Validated` 触发的请求体校验走模板 GlobalExceptionHandler，返回 code=500 而非 40001（既有边界，同 I1-03）。
4. `sys:user:view` / `sys:user:edit` 未在 sys_menu 种子（PERMISSION-MAP api_only_unseeded）；本轮仅用 admin 超管验证，非超管 40301 负向未验证。
5. 前端后台账号页面未改造（`views/system/user/index.vue` 仍调模板 `/system/user`）；本切片只改了 `request.ts` 的 40101/40102 兼容，未跑 `pnpm check:type`。
6. 存量明文 `phonenumber` 不回填加密，不改数据；新写入不写 `phonenumber`。
7. 本切片无删除账号接口（6 个 operation 之外的类型不实现）。
8. 未改冻结基线文档；未新增未批准依赖。