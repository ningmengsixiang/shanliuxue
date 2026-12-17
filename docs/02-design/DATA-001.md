---
project_id: shanliuxue
doc_id: DATA-001
doc_type: DATA
spec_version: 1.0.0
status: 已冻结
owner: 架构/数据
updated_at: 2026-12-17
changelog:
  - 0.1.0 | 2026-12-17 | 初始数据模型入口：汇总 TDD V1.1 的 95 张逻辑表并登记物理映射缺口
  - 0.1.0 | 2026-12-17 | 补齐 95 行逻辑→物理映射（REUSE 10 / NEW_SLX 85）、系统表重名处置提案、schema_version 0.1.0 草稿、关键 PII/保留规则与 base/full 迁移回滚模板；未执行 DDL
  - 1.0.0 | 2026-12-17 | 用户回复「继续」确认采纳假设；冻结 1.0.0 基线
---

# 数据模型与迁移 DATA-001

> **状态：草稿（未冻结）**。本稿的 **schema_version 为 0.1.0（候选）**，不是已落库版本。本轮只做映射与迁移设计，**没有执行任何 DDL**，没有改动模板 SQL（base/full 仍为原样，库内没有 slx_* 表）。
>
> **字段语义真源**：TDD V1.1 §4（95 张逻辑表）；本文件不重写字段、枚举、状态机。**工程覆盖**：整体规范 §3.2 的 D-01–D-12 与 SDD-001；命名/租户/迁移以 D-04、D-07、D-10 为准。**映射明细**：[DATA-001-mapping.csv](DATA-001-mapping.csv)；**读法**：[DATA-001-README.md](DATA-001-README.md)。

## 1. 范围、权威与冲突处理

- 本文件是 95 张逻辑表的数据字典**入口**：字段级定义仍读 TDD V1.1 §4.2–§4.11 与 §4.12–§4.13；逐表物理落点读映射 CSV。
- 已确认的工程覆盖：D-04（保留模板租户机制及业务表 tenant_id，平台租户 000000）、D-07（base/full 双层 SQL，不用 Flyway）、D-09（敏感字段三列模型）、D-10（系统表沿用 sys_*，闪留学业务表 slx_*）、D-03/D-08（RBAC 落 sys_menu.perms 与 sys_role_menu）。TDD §4.1 的「首期不设 tenant_id」被 D-04 覆盖，不改写为逻辑字段语义。
- **本稿的映射和扩列均为评审用提案，不是已确认决策**。CLAR-007（95 表到物理表/tenant）、CLAR-011（sys_* 重名）与 CLAR-017（权限码前缀）在 CLAR-REG-001 仍为「未决」，不因本文件写成「已确认」。
- 未关闭上述澄清前，不得据此开始实现或宣称 GAP-001-08 已关闭；本稿只提供可复核的映射依据。

## 2. 模板事实与模板表清点（只读）

2026-12-17 只读核对，未执行 SQL：

- `shanliuxue-admin/backend/script/sql/base/ry_vue_5.X.sql` 有 56 个 `CREATE TABLE`；`full/ry_vue_5.X.sql` 有 101 个；`full − base = 45`，全部为 Flowable 的 `act_*` / `flw_*`；base 的表集合是 full 的子集。
- 两个文件均 **没有 `slx_*` 产品表**；模板也没有 `sys_permission`、`sys_dict`、`sys_file`、`sys_admin_user`、`sys_operation_log`、`sys_login_log`、`sys_export_task`、`sys_approval`、`sys_sensitive_access_log` 等表。被点名的五个逻辑名里，字面同名的模板表只有 **`sys_role`** 与 **`sys_config`**；`sys_permission` 的模板承载是 `sys_menu`（+ `sys_role_menu`），`sys_dict` 是 `sys_dict_type`/`sys_dict_data`，`sys_file` 是 `sys_oss`（对象存储）。
- 本稿实际引用的可复用模板表池：`sys_user`、`sys_role`、`sys_user_role`、`sys_role_menu`、`sys_menu`、`sys_oper_log`、`sys_logininfor`、`sys_dict_type`、`sys_dict_data`、`sys_config`；辅助仍用模板：`sys_oss`、`sys_tenant`、`sys_tenant_package`、Flowable `act_*`/`flw_*`。
- 模板表保留原主键名（如 `sys_user.user_id`、`sys_role.role_id`、`sys_menu.menu_id`、`sys_oper_log.oper_id`），不为了「像 TDD」而再加一个 `id` 列。

## 3. 映射摘要（95 行）

逐表结果见 [DATA-001-mapping.csv](DATA-001-mapping.csv)（表头固定为 `logical_table,domain,physical_table,mapping_type,tenant_strategy,note`，95 条数据行；逻辑表顺序与 TDD §4 一致，无缺号、无重名、物理表名也无重复）。

| 域（TDD §4） | 逻辑表 | REUSE_TEMPLATE | REUSE_TEMPLATE_EXTEND | NEW_SLX |
|---|---:|---:|---:|---:|
| 系统与权限（§4.2） | 14 | 3 | 7 | 4 |
| 用户与认证（§4.3） | 7 | 0 | 0 | 7 |
| 内容（§4.4） | 26 | 0 | 0 | 26 |
| 社区（§4.5） | 7 | 0 | 0 | 7 |
| 测试与智能（§4.6） | 10 | 0 | 0 | 10 |
| 预约与线索（§4.7） | 4 | 0 | 0 | 4 |
| 交易与增长（§4.8） | 13 | 0 | 0 | 13 |
| 财务（§4.9） | 3 | 0 | 0 | 3 |
| 消息与配置（§4.10） | 9 | 0 | 0 | 9 |
| 数据（§4.11） | 2 | 0 | 0 | 2 |
| **合计** | **95** | **3** | **7** | **85** |

- **REUSE 合计 10**（`REUSE_TEMPLATE` 3 + `REUSE_TEMPLATE_EXTEND` 7），**NEW_SLX 85**；没有 RENAME/MERGE 等其他类型。95 张逻辑表各占一行，对应 95 个不重复的物理表名。
- 85 张 NEW_SLX 全部是 `slx_*` 前缀；10 张 REUSE 全部指向现有模板表；**没有新建任何 `sys_*` 表**。系统域 4 张无模板承载的表（`slx_sensitive_access_log`、`slx_export_task`、`slx_approval`、`slx_file`）按 NEW_SLX 新建。
- `mapping_type` 口径：**REUSE_TEMPLATE** = 复用模板表，字段/主键/枚举经映射即可（不新增业务列）；**REUSE_TEMPLATE_EXTEND** = 复用模板表，但需评审后用 ALTER 补业务列或扩列型；**NEW_SLX** = 新建 `slx_*` 表。10 张复用表的详情见下节，95 行的 `note` 记关键映射/风险。

## 4. 系统表复用与重名处置（提案，待评审）

原则：能不改表就不改表；模板表能承载的走字段映射，容量/枚举承载不足的才列为 EXTEND 扩列，且必须评审。**禁止为了名称对齐覆盖模板表，也禁止同时写模板表与同名 `slx_` 双轨。**

### 4.1 五个重点对象（明确方案）

- **`sys_role` → 复用 `sys_role`（REUSE_TEMPLATE_EXTEND）**。`code→role_key`、`name→role_name`、`description→remark`；模板 status 的 0/1 在库内按模板语义、VO 还原 TDD 枚举；**新增 `biz_data_scope VARCHAR(20)` 存 TDD 的 `ALL/CONTENT/FINANCE/ASSIGNED/SELF`**，并补 `is_builtin`。模板 `data_scope` 的 char(1)（1–6）仍只服务模板 @DataScope，**不拿它承载业务五档**。不建 `slx_role`。
- **`sys_permission` → 复用 `sys_menu`（REUSE_TEMPLATE）**。权限点用 `menu_type='F'` 的按钮菜单行承载：`code→perms`（应用/种子保证唯一，非 DB 主键）、`name→menu_name`、`parent_code→parent_id`（先建 code→menu_id 映射）、`sort→order_num`、`type→menu_type`；`module` 可由菜单父链派生，不落新列。**`sys_role_permission` 同时映射到 `sys_role_menu`**；不建 `sys_permission`。权限码前缀 CLAR-017 未决，选定前不得生成两套 `sys_menu.perms` 种子。
- **`sys_dict` → 复用 `sys_dict_type`；`sys_dict_item` → 复用 `sys_dict_data`（均 REUSE_TEMPLATE_EXTEND）**。`code→dict_type`、`name→dict_name`；`dict_id→dict_type`（字符串关联）、`item_key→dict_value`、`item_value→dict_label`、`sort→dict_sort`；补 `status`、`ext_json`（模板无）。字典仍走模板 `sys_dict_type`/`sys_dict_data`，**不建 `sys_dict`，避免与模板字典缓存/租户同步双轨**。
- **`sys_config` → 复用 `sys_config`（REUSE_TEMPLATE_EXTEND）**。`config_key` 使用 `slx.*` 业务命名空间，`description→remark`；模板 `config_value` 现为 varchar(500)，**需评审后扩为 JSON/TEXT** 以承载 TDD JSON 语义；`config_type` 按模板 Y/N。高结构配置（首页配置、AI 配置）仍落 `slx_app_config_version` / `slx_ai_config`，不塞 `sys_config`；不建 `slx_config`。
- **`sys_file` → 新建 `slx_file`（NEW_SLX），`sys_oss` 保留为对象存储元数据**。模板无 `sys_file`，不得同名新建。`slx_file` 记 `biz_type`、`biz_id`、`file_name`、`mime`、`size`、`sha256`、`is_private`、`created_by`、`created_at`；`oss_id` 指向 `sys_oss.oss_id`。私有桶/签名 URL/水印/访问日志用模板 OSS 能力；`sys_oss` 不替代业务文件登记。

### 4.2 其余复用对象

| 逻辑表 → 物理表 | 类型 | 关键映射 |
|---|---|---|
| `sys_admin_user` → `sys_user` | REUSE_TEMPLATE_EXTEND | `username→user_name`、`real_name→nick_name`、`password_hash→password`、`last_login_at→login_date`；补 `phone_cipher/phone_hash/phone_mask`、`mfa_enabled`、`session_version`；停写明文 `phonenumber`（D-09） |
| `sys_admin_user_role` → `sys_user_role` | REUSE_TEMPLATE | 复用 PK(user_id, role_id)，`user_id` 指 `sys_user.user_id`；无 tenant_id，经父表限定 |
| `sys_role_permission` → `sys_role_menu` | REUSE_TEMPLATE | `permission_code` 经 `sys_menu.perms` 解析后写 (role_id, menu_id)；不建原表 |
| `sys_operation_log` → `sys_oper_log` | REUSE_TEMPLATE_EXTEND | 补 `operator_id`、`biz_type`、`biz_id`、`permission_code`、`request_id`、`before_json`、`after_json`、`diff_json`、`duration_ms`；`oper_name/oper_time/cost_time` 等承接原字段；仅追加 |
| `sys_login_log` → `sys_logininfor` | REUSE_TEMPLATE_EXTEND | 补 `user_id`；`username→user_name`、`ip→ipaddr`、`user_agent→browser+os`、`fail_reason→msg`、`created_at→login_time`；result 按模板 0 成功/1 失败适配 |

> 以上 10 张复用中，7 张 EXTEND 的新增列/扩列都属于待评审设计，当前 SQL 中不存在。若评审拒绝扩列，应改选新建 `slx_` 表并重新评审，不可默默落库。

## 5. 物理化命名与模板列约定

- 新建 `slx_*`：主键按 TDD §4.1 的 `id BIGINT UNSIGNED`（应用雪花 ID）；保留 TDD §4 的全部字段、索引与唯一约束（仅字段名按模板约定适配）；表注释写明 `COMMENT 'TDD: <logical_table>'`（D-10）。
- 新建 `slx_*` 统一补模板 `TenantEntity/BaseEntity` 列：`tenant_id VARCHAR(20) NOT NULL DEFAULT '000000'`、`create_dept`、`create_by`、`create_time`、`update_by`、`update_time`；只有 TDD 允许用户逻辑删除的对象才加 `del_flag CHAR(1) DEFAULT '0'`（审核/财务/订单类不删除，用状态流转）。
- TDD 逻辑字段 `created_at/updated_at/created_by/updated_by` 在物理列分别落 `create_time/update_time/create_by/update_by`（模板自动填充列）；**逻辑字典/对外 DTO 仍维持 TDD 字段名，语义不变**。复用模板表的原字段名和原主键优先，不做无谓改列。
- 新建表统一 InnoDB + utf8mb4。状态：新建 `slx_*` 存 TDD §4.13 英文编码；复用模板表的 `char(1)` 状态原样存模板值，在 VO/转换层还原 TDD 枚举。复合主键按 TDD（如 `slx_league_university` 的 PK(league_id, university_id)）。
- **tenant 策略**：85 张 NEW_SLX 全部带 `tenant_id`（平台统一 `000000`，业务租户拦截器不得绕过）；7 张复用模板表沿用模板 `tenant_id`；`sys_user_role`/`sys_role_menu` 无独立 tenant_id，经父表限定；`sys_menu` 是全局菜单（无 tenant_id，经 `sys_tenant_package.menu_ids` 授权）。`institution` 只做业务字段/二维码归属，不做机构级租户隔离（D-04）。
- 索引/唯一键：TDD §4 的索引与唯一性约束不改；新增 `tenant_id` 后是否把 `tenant_id` 置入唯一键前缀，按 D-04 在多租户评审中确认。外键约束默认沿用模板的「逻辑关联 + 索引」风格，是否加 DB 外键由 DBA 评审。

## 6. 关键 PII 字段与保留规则

> 完整敏感级、二次验证与导出条件见 PRD V1.1 §3.2–3.3、§9.2 与 TDD §3.3、§7.2；以下是落 DDL/映射时必须覆盖的关键项。

### 6.1 关键 PII 字段（含 D-09 缺口）

| 逻辑→物理 | 关键字段 | 级别/规则 |
|---|---|---|
| `app_user → slx_app_user` | `phone_cipher`、`phone_hash`、`phone_mask` | S2，三列齐全；`UNIQUE(phone_hash)` |
| `sys_admin_user → sys_user` | `phone_cipher`、`phone_mask`；TDD 缺 `phone_hash` | S2；D-09 要求 HMAC 列，建议补 `phone_hash`；`phonenumber` 明文停写 |
| `lead → slx_lead` | `phone_cipher`、`phone_mask`；TDD 缺 `phone_hash` | S2；补哈希的检索方案待评审，不存明文 |
| `student_certification → slx_student_certification` | `real_name`、`id_no_cipher`、`id_no_mask`；TDD 缺 `id_no_hash` | S3；补哈希；`id_front_file_id`/`id_back_file_id`、`ocr_result_json` 按敏感处理 |
| `teacher_certification → slx_teacher_certification` | `real_name`、`id_no_cipher`、`id_no_mask`；TDD 缺 `id_no_hash` | S3；`id_files_json`、`live_result_json`、`education_file_id` 按敏感处理 |
| `remittance_account → slx_remittance_account` | `bank_account_cipher`、`bank_account_mask`；TDD 缺 `bank_account_hash` | S3；补哈希；`confirm_file_id` 私有 |
| `teacher_profile → slx_teacher_profile` 等 | `real_name`、`email`、`city`、教育经历、简介等 | S2；列表/导出按敏感级脱敏，最小必要 |

- **三列模型**：手机号/证件号/银行卡号一律密文 `VARBINARY(256)` + HMAC `CHAR(64)`（检索）+ 掩码 `VARCHAR(20/24/32)` 展示；禁止在日志、异常、URL、测试数据中出现明文（D-09）。TDD 当前对 5 处缺 HMAC 列（上表已标注），这是 **D-09 与字段字典的缺口**：本轮不改 TDD 原文，评审后补字段再落 DDL，不能声称已合规。
- **文件**：`student_certification` 的证件正反面、`teacher_certification` 的证件/学历/活体材料、`offer_wall_item.proof_file_id`、`content_source.auth_proof_file_id`、`remittance_record.proof_file_id`、`remittance_account.confirm_file_id`、`report.evidence_files` 等一律私有桶；存 `slx_file.is_private=1`，只发 5 分钟签名 URL，预览叠「登录人+时间」水印，访问写 `slx_sensitive_access_log`（TDD §3.3）。
- **密码**：`sys_admin_user.password_hash → sys_user.password` 用 bcrypt，不存明文，不在日志回显；`app_user` 的 `phone_cipher` 与 `deletion_*` 字段按 TDD §4.3 保留。
- **派生敏感内容**：`ai_message.content_masked` 只存脱敏后文本；`sys_operation_log.before_json/after_json/diff_json`、`sys_export_task.query_json/fields_json` 写入前必须脱敏（S2+）；`sys_sensitive_access_log.fields/reason/request_id` 只记录必要字段，禁止复制明文。
- 查看 S2–S4 明文须二次验证 + 留痕（不通过时仅返回掩码）；含 S2 及以上字段的导出须审批、水印、24h 有效、≤5 万行；高中生等未成年人数据默认不展示完整信息（PRD §9.2）。

### 6.2 保留与不可变规则

| 数据 | 最低保留 | 规则（来源） |
|---|---|---|
| 操作日志 `sys_operation_log → sys_oper_log`、敏感访问日志 `sys_sensitive_access_log → slx_sensitive_access_log` | ≥18 个月 | 不可删改；应用库账号仅 INSERT/SELECT；不提供更新/删除接口（TDD §3.3、§7.2；PRD §9.2） |
| 登录日志 `sys_login_log → sys_logininfor` | TDD §3.3 要求不提供更新/删除；**未单列保留期** | 建议按审计日志 ≥18 个月管理（待确认）；应用账号仅 INSERT/SELECT |
| 汇款、订单、支付流水、对账与财务导出 | ≥5 年 | 对应 `slx_remittance_*`、`slx_order*`、`slx_payment_record`、财务相关 `slx_export_task` 等；到期归档，不物理删除（TDD §7.2；PRD §9.2、Q11） |
| 导出文件/下载 | 24 小时有效 | 过期清理只删文件，不删操作日志、敏感访问日志与财务记录；下载记审计；≤5 万行、带水印、S2+ 先审批（TDD §3.3、§7.2） |
| 备份 | 每日全量保留 30 天 + binlog；季度恢复演练 | RPO≤15 分钟、RTO≤2 小时（TDD §7.4；SDD-001 §6） |

- 到期处理 = 归档/保留，不是物理删除审计或财务记录；数据清理任务只删过期导出文件。日志/异常/URL 禁明文，异常处理器不得回显敏感参数。
- 备份文件/快照的存放与访问同样按 S3/S4 管理；不得把演示数据（full）中的虚构信息当真实 PII，也不得写入真实 PII。

## 7. schema_version 0.1.0、迁移步骤与回滚模板

### 7.1 版本状态

| 项 | 值 |
|---|---|
| `schema_version` | **0.1.0（草稿，候选）** |
| 状态 | 草稿、未冻结、**未落库** |
| 事实基线 | base 56 / full 101 张模板表；两文件均无 `slx_*`；本轮未改 SQL |
| 可执行 DDL | 无（本文件不是 DDL；未生成、未执行） |
| 映射校验 | CSV 95 行、逻辑/物理表唯一、与 TDD §4 清单一一对应（§7.5） |

`schema_version 0.1.0` 是本映射/数据字典候选的版本，不是 MySQL 已应用版本，也不是 Flyway 版本号（D-07 明确不用 Flyway V*.sql）。未评审、未执行前不得声称已落库。

### 7.2 迁移步骤（模板，未执行）

1. **冻结变更包**：评审并关闭 CLAR-007/011（映射/重名）、CLAR-017（权限码前缀，至少决定权限种子）；登记 `[CR-ID]`、`[CHANGE-ID]`、`[DBA]`、`[EVD-ID]`。确认 7 张 EXTEND 的扩列或改选方案。
2. **生成 DDL/DML 变更块**：按映射 CSV 的 85 行 NEW_SLX 建表；按 7 张 EXTEND 扩展模板表；**DDL、菜单、字典、角色授权、租户套餐同步种子同时追加到 `backend/script/sql/base/ry_vue_5.X.sql` 与 `full/ry_vue_5.X.sql`**（相同内容）；必须数据两文件同步，**业务演示数据只进 full**；不新增另一个 SQL 文件、不使用 Flyway、不在运行期改表。
3. **空库/快照 dry-run**：在空库导入 base 验证可执行，再在快照库（预构造）执行同一变更块；比较结构、行数、约束与种子差异。验证失败即停止，不带病上线。
4. **DBA 发布**：发布前做一致性备份（记录 binlog/快照起点与校验值）；在维护窗口由 DBA 执行与 base/full 同内容的增量块；执行后记录退出码/影响行数；**禁止个人账号直连生产**。
5. **验证与留证**：校验 85 张新 `slx_*` 表、95 个物理目标存在、模板表未减少；校验管理员登录、菜单/权限、关键读路径与回滚可用；把命令输出、截图与时间写 `[EVD-ID]`，结论不得只写「已通过」。未完成以上步骤前，GAP-001-08 仍未关闭。

```sql
-- [未执行迁移模板] DATA-001 / schema_version 0.1.0
-- [ ] 内由变更单填写；本块不是可重放证据，也不代表已执行。
-- 前置：[CR-ID]、[DBA]、[目标库 shanliuxue_admin]、[备份与校验值]、[维护窗口]
-- 1) 新建 85 张 slx_*：逐表由映射 CSV 的 NEW_SLX 行 + TDD §4 生成；
--    COMMENT 'TDD: <logical_table>'，含 tenant_id 与模板审计列（见 §5），字段/索引按 TDD §4。
--    仅示意（省略号不是可执行 SQL）：
--    CREATE TABLE slx_app_user (... TDD app_user 的全部字段/索引 ...);
--    CREATE TABLE slx_order (... TDD order 的全部字段/索引 ...);
-- 2) 仅对评审通过的 7 张 REUSE_TEMPLATE_EXTEND 表扩列（先 NULL/default，后回填；不 DROP 模板列）：
--    ALTER TABLE sys_user ADD COLUMN phone_cipher VARBINARY(256) NULL
--      COMMENT 'TDD sys_admin_user.phone_cipher（D-09）';
--    ALTER TABLE sys_role ADD COLUMN biz_data_scope VARCHAR(20) NULL
--      COMMENT 'TDD sys_role.data_scope（业务五档，待评审）';
-- 3) 必选种子（base/full 同内容）：sys_menu（含 F 型权限点，perms 按 CLAR-017 唯一）、
--    sys_role_menu、sys_dict_type/sys_dict_data、sys_config（slx.* 键）、9 个内置角色等；
--    新菜单追加进 sys_tenant_package.menu_ids 并同步套餐。
-- 4) full 专属：slx_* 演示数据与演示流程/任务；不得写进 base。
-- 5) 提交前在 base/full 两文件同步同一块；生产由 DBA 执行同内容增量块。
```

### 7.3 迁移后验证（验收清单）

- 映射 CSV 能解析为 95 行；logical_table 与 TDD §4 清单集合/顺序一致；physical_table 无重复；`mapping_type` 仅上述三种且计数 3/7/85。
- 数据库存在 85 张新 `slx_*` 表且全部 NEW_SLX 目标存在；95 个映射目标均存在；不得删除/覆盖任何模板表（base 56 / full 101 的原始模板表仍是子集）。
- base 外键/索引/字段/注释与 full 结构一致；full 仅多演示数据；`sys_menu.perms`（CLAR-017 定稿后）、`sys_role_menu`、`sys_tenant_package.menu_ids` 同步；缺失/孤儿授权为 0。
- 管理员登录、退出、菜单访问、至少一条受保护接口的 403/200 正负向路径通过；关键读路径（院校/配置等）可用；回滚脚本验证可恢复。
- 以上均为待执行检查；本轮只做文档级校验（§7.5），没有数据库执行结果。

### 7.4 回滚模板（未执行；与迁移同版本）

原则：优先整库/表级快照恢复；**不得以 DELETE 审计或财务记录作为回滚**；已产生财务/订单数据时不得 DROP 新表，只能快照恢复。

```sql
-- [未执行回滚模板] DATA-001 / schema_version 0.1.0
-- 触发：[迁移失败 / 发布后 P0 / CR-ID]；须 [DBA + 变更负责人] 批准；先停写并保留现场。
-- R1（未上线，或仅结构变更、无业务数据）：
--   a. 按依赖逆序 DROP 本变更新建的 slx_*（只限 change manifest 的 85 张；不得 DROP sys_* 模板表）。
--   b. 按 manifest 的 menu_id：撤 sys_role_menu → 撤 sys_menu 的 F 型行；
--      撤 sys_dict_type/sys_dict_data、sys_config 新增键；恢复 sys_tenant_package.menu_ids 原值。
--   c. 仅在确认无数据依赖时 ALTER TABLE ... DROP COLUMN 本变更新增列；否则走 R2。
--   d. 从 base 与 full 两个文件同步删除同一变更块；复核二者结构一致（base ⊆ full，full 仅演示差）。
-- R2（已上线或可能已有业务数据）：
--   用 [发布前备份文件/快照] 恢复受影响 schema 并记录 RPO/RTO/EVD；
--   不把 DELETE 操作日志、敏感访问日志、订单、支付或汇款记录当回滚；保留备份与恢复输出。
-- 回滚后验证：表数/种子数/权限菜单与变更前快照一致；admin 登录、受保护接口、抽样业务查询正常；
--   否则保持停服并升级 [负责人]。
```

### 7.5 本轮文档级校验（不是数据库验证）

本轮（2026-12-17）只读校验：CSV 解析 95 行；logical_table 集合与 TDD §4 的 95 表完全一致（按原序）；logical 去重 95、physical 去重 95、空值 0；`mapping_type` 计数 REUSE_TEMPLATE 3 / REUSE_TEMPLATE_EXTEND 7 / NEW_SLX 85；所有 NEW_SLX 为 `slx_*`，所有 REUSE 指向模板表；模板 SQL 只读计数 base 56 / full 101，模板无 `slx_*`。**未执行任何 DDL、未动模板 SQL、未做数据库 dry-run。**

## 8. 仍存疑项（评审待办）

| 编号 | 存疑项 | 现状与建议 |
|---|---|---|
| Q-01 | CLAR-007 / CLAR-011（映射、重名） | 仍「未决」；本稿是提案，7 张 EXTEND 的新增列须架构评审；不得在评审前建表 |
| Q-02 | CLAR-017 权限码前缀 | 仍「未决」；`sys_menu.perms` 只能选一套码，决定后才能生成权限种子；否则阻塞 sys_permission→sys_menu 落库 |
| Q-03 | D-09 三列模型缺口 | `sys_admin_user.phone_hash`、`lead.phone_hash`、student/teacher 的 `id_no_hash`、`remittance_account.bank_account_hash` 在 TDD §4 缺列；建议评审后补字段，不改变原字段语义 |
| Q-04 | 业务数据范围 vs 模板 data_scope | TDD 五档 `ALL/CONTENT/FINANCE/ASSIGNED/SELF` vs 模板 char(1) 的 1–6；建议 `sys_role.biz_data_scope` 扩列，模板列保持 @DataScope 语义；待确认 |
| Q-05 | `sys_config.config_value` 类型 | TDD JSON vs 模板 varchar(500)；建议扩 JSON/TEXT 或明确 JSON 编码与长度上限；未评审不得 ALTER |
| Q-06 | 登录日志保留期 / sys_approval 与 Flowable 的关联（如 `process_instance_id`） | TDD §3.3 只写登录日志不可改删，未单列期限（建议 ≥18 个月）；TDD sys_approval 没有流程实例字段，需确认与 `act_*`/`flow_*` 的关联方式 |
| Q-07 | `sys_file → slx_file` 与 `sys_oss` | 建议 slx_file.oss_id → sys_oss.oss_id（私有桶）；OSS 上传返回的 id/url 与 @base 文件接口的对接待确认 |
| Q-08 | 唯一键与 tenant_id | 85 张 NEW_SLX 已留 tenant_id；TDD 原唯一键是否加 tenant_id 前缀由 D-04 多租户评审确认 |

## 9. 引用与入口

- 逻辑字典：[TDD V1.1](../../闪留学运营管理端技术方案与开发规格_TDD_V1.1.md) §4.1–§4.13、§7.2、§8；整体规范 §3.2 的 D-01–D-12。
- 统一工程入口：[SDD-001.md](SDD-001.md)；澄清：[CLAR-REG-001.md](../00-governance/CLAR-REG-001.md)（CLAR-007/011/017）。
- 模板事实：`shanliuxue-admin/backend/script/sql/base/ry_vue_5.X.sql`、`.../full/ry_vue_5.X.sql`；`shanliuxue-admin/AGENTS.md`、`wiki/数据维护.md`、`wiki/通用/架构总览.md`。
- 本文件配套：[DATA-001-mapping.csv](DATA-001-mapping.csv) · [DATA-001-README.md](DATA-001-README.md)。
