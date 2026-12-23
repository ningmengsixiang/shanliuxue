---
project_id: shanliuxue
doc_id: DATA-001
doc_type: DATA
spec_version: 1.2.0
status: 已冻结
owner: 架构/数据
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-17 | 初始数据模型入口：汇总 TDD V1.1 的 95 张逻辑表并登记物理映射缺口
  - 0.1.0 | 2026-12-17 | 补齐 95 行逻辑→物理映射（REUSE 10 / NEW_SLX 85）、系统表重名处置提案、schema_version 0.1.0 草稿、关键 PII/保留规则与 base/full 迁移回滚模板；未执行 DDL
  - 1.0.0 | 2026-12-17 | 用户回复「继续」确认采纳假设；冻结 1.0.0 基线
  - 1.2.0 | 2026-12-23 | 经用户批准（A6/B3/C1/C6 数据侧，视为 CR 授权）：回写 DDL-REVIEW-001 R-01..R-13 与 F-01/F-02 裁决；84 NEW_SLX 定稿由 I1-06 落 base/full 与本地/隔离验证，R-07 六张 EXTEND 中 sys_logininfor/sys_config 由 I1-06 落、sys_role/sys_dict 已在 I1-01/I1-03、sys_user/sys_oper_log 随 I1-04/PR#36 与 I1-05/PR#41（I1-06 不重复）；新增 B3 八张 slx_app_* 表（mapping CSV 追加 8 行）；C1 默认保留期（验证码2分钟/翻译30天/AI会话180天/日志18个月/财务≥5年/导出24h/备份30天）与同意记录落库；RF-03 枚举 27 类型 111 项入字典种子。生产 DBA 发布与 MATRIX 验收仍待完成
---

# 数据模型与迁移 DATA-001

> **状态：1.2.0 已冻结（2026-12-23，用户批准 A6/B3/C1/C6 数据侧）。** 1.0.0 的 95 表映射与工程约定继续有效；1.2.0 按 [DDL-REVIEW-001](../00-governance/DDL-REVIEW-001.md) R-01..R-13、F-01/F-02 与 B3/C1/C6 增补回写。DDL-002 0.2.0 定稿 84 张 NEW_SLX、R-07 六张 EXTEND 的裁决与 B3 八表；其中 **I1-06 本次向 `base/full` 追加 84 张 NEW_SLX、B3 八表，以及 `sys_logininfor`、`sys_config` 两张 EXTEND**；其余四张 EXTEND 已由/将由各自切片落地：`sys_role`（I1-01，已在本基线）、`sys_dict_type`/`sys_dict_data`（I1-03，已在本基线）、`sys_user`（I1-04/PR#36）、`sys_oper_log`（I1-05/PR#41），I1-06 不重复这两个 PR 的块。I1-06 差值脚本在本地 `shanliuxue_admin`（二次幂等）与 base/full 隔离临时库 fresh import 验证通过（见 [DATA-001-DDL-002](DATA-001-DDL-002.md) §6）。**这是本地/隔离库结构验证，不是生产 DBA 发布，也不是 MATRIX 验收通过或 EVD 关闭。**
>
> **字段语义真源**：TDD V1.1 §4（95 张逻辑表）；B3 新增八表的字段依据 PRD-001/API-002 与 DATA-002 APP-DATA-GAP-01..08（见 §3.1）。**工程覆盖**：整体规范 §3.2 的 D-01–D-12 与 SDD-001；命名/租户/迁移以 D-04、D-07、D-10 为准。**映射明细**：[DATA-001-mapping.csv](DATA-001-mapping.csv)（TDD 95 行 + 1.2.0 B3 追加 8 行）；**读法**：[DATA-001-README.md](DATA-001-README.md)；**DDL 文本**：[DATA-001-DDL-002.md](DATA-001-DDL-002.md)。

## 1. 范围、权威与冲突处理

- 本文件是 95 张逻辑表的数据字典**入口**：字段级定义仍读 TDD V1.1 §4.2–§4.11 与 §4.12–§4.13；逐表物理落点读映射 CSV。
- 已确认的工程覆盖：D-04（保留模板租户机制及业务表 tenant_id，平台租户 000000）、D-07（base/full 双层 SQL，不用 Flyway）、D-09（敏感字段三列模型）、D-10（系统表沿用 sys_*，闪留学业务表 slx_*）、D-03/D-08（RBAC 落 sys_menu.perms 与 sys_role_menu）。TDD §4.1 的「首期不设 tenant_id」被 D-04 覆盖，不改写为逻辑字段语义。
- **1.2.0 状态更新**：CLAR-007（95 表到物理表/tenant）、CLAR-011（sys_* 重名）已经 CLAR-REG-001 于 2026-12-17 全部确认；DDL-REVIEW-001 R-01..R-13 于 2026-12-20 裁决、2026-12-23 经用户批准。CLAR-017（权限码前缀）属 RBAC/权限切片，不在数据侧本批范围。
- **1.2.0 进展**：CLAR-007/011 等已关闭，DDL-REVIEW-001 裁决经用户 2026-12-23 批准，I1-06 已完成本地与隔离库结构验证；但**生产 DBA 发布、备份/回滚演练与 MATRIX 执行证据仍未完成，不得宣称验收通过或 GAP-001-08 已关闭**。CLAR-017（权限码前缀）仍归 RBAC 切片。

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

### 3.1 1.2.0 增补：App B3 八张业务表（TDD 95 表之外）

B3 数据侧（用户 2026-12-23 批准）补齐 App 端缺的 8 个业务域，物理表统一 `slx_app_*`、带 `tenant_id` 与模板审计列；字段为 B3 描述 + PRD-001/API-002/DATA-002 推理，完整 DDL 见 [DATA-001-DDL-002 §4.12](DATA-001-DDL-002.md)，映射追加见 CSV 末 8 行。

| # | 物理表 | 业务域 | 关键约束/说明 |
|---:|---|---|---|
| 1 | `slx_app_follow` | 关注（用户/老师/话题等） | `uk_follower_target(tenant_id,follower_id,target_type,target_id)` |
| 2 | `slx_app_interaction` | 收藏/点赞（多态） | `action_type=FAVORITE/LIKE`；收藏快照标题/副标题/封面文件；`uk_user_action_target` |
| 3 | `slx_app_school_choice` | 我的选校 | `tier=SPRINT/CORE/SAFETY`（RF-15/API-002 MatchTier）；上限 20 由服务层校验；`uk_user_university` |
| 4 | `slx_app_translation_history` | 翻译历史 | C1 默认保留 30 天，`expire_at` 到期清理；支持单删/清空；`idx_user_create_time` |
| 5 | `slx_app_lecture_progress` | 讲座播放进度 | `uk_user_lecture`；记录 position_seconds/completed/last_played_at |
| 6 | `slx_app_checkin` | 签到 | 同日唯一 `uk_user_checkin_date`；连续天数/奖励积分由服务层计算 |
| 7 | `slx_app_device_token` | 设备推送 token | `uk_push_token(tenant_id,push_token)`；平台 IOS/ANDROID、设备标识/版本/状态 |
| 8 | `slx_app_consent` | 协议同意记录（C1） | `uk_user_agreement_version`；记录协议版本、同意时间、IP/UA，长期可追溯 |

- **仅本地、不落库**：搜索历史、帖子草稿（DATA-002 APP-DATA-GAP-04 与 B3 明确）。
- **收藏/点赞建模说明**：B3 原始口径为「收藏/点赞」一个功能组，DATA-002 GAP-02 允许「互动关系表」，故 1.2.0 合并为多态表 `slx_app_interaction`（`action_type` 区分）。若 native/API 切片要求收藏、点赞物理分表，另立 CR 拆为 `slx_app_favorite`/`slx_app_like` 并迁移。
- **选校命名说明**：B3 的 `choice/preference` 按「我的选校」落为 `slx_app_school_choice`（含 tier 与排序）；若后续独立的用户偏好设置（preference）需要单独建模，另立表。

## 4. 系统表复用与重名处置（1.2.0 已裁决/分批落地）

原则：能不改表就不改表；模板表能承载的走字段映射，容量/枚举承载不足的才列为 EXTEND 扩列，且必须评审。**禁止为了名称对齐覆盖模板表，也禁止同时写模板表与同名 `slx_` 双轨。**

### 4.1 五个重点对象（明确方案）

- **`sys_role` → 复用 `sys_role`（REUSE_TEMPLATE_EXTEND）**。`code→role_key`、`name→role_name`、`description→remark`；模板 status 的 0/1 在库内按模板语义、VO 还原 TDD 枚举；**新增 `biz_data_scope VARCHAR(20)` 存 TDD 的 `ALL/CONTENT/FINANCE/ASSIGNED/SELF`**，并补 `is_builtin`。模板 `data_scope` 的 char(1)（1–6）仍只服务模板 @DataScope，**不拿它承载业务五档**。不建 `slx_role`。
- **`sys_permission` → 复用 `sys_menu`（REUSE_TEMPLATE）**。权限点用 `menu_type='F'` 的按钮菜单行承载：`code→perms`（应用/种子保证唯一，非 DB 主键）、`name→menu_name`、`parent_code→parent_id`（先建 code→menu_id 映射）、`sort→order_num`、`type→menu_type`；`module` 可由菜单父链派生，不落新列。**`sys_role_permission` 同时映射到 `sys_role_menu`**；不建 `sys_permission`。权限码前缀 CLAR-017 未决，选定前不得生成两套 `sys_menu.perms` 种子。
- **`sys_dict` → 复用 `sys_dict_type`；`sys_dict_item` → 复用 `sys_dict_data`（均 REUSE_TEMPLATE_EXTEND，R-07.4/R-07.5/R-13 已定稿）**。`code→dict_type`、`name→dict_name`；`dict_id→dict_type`、`item_key→dict_value`、`item_value→dict_label`、`sort→dict_sort`。**`sys_dict_type` 只补 `status VARCHAR(16)`，不加 `ext_json`；`sys_dict_data` 补 `status`、`ext_json JSON`，并加租户内唯一键 `uk_sys_dict_data_dv(tenant_id,dict_type,dict_value)`**（R-03/R-10）。I1-03 已合并落地。字典仍走模板表，**不建 `sys_dict`**。
- **`sys_config` → 复用 `sys_config`（REUSE_TEMPLATE_EXTEND，R-07.6/R-09/R-10）**。`config_key` 使用 `slx.*` 命名空间，`description→remark`；**R-09 已驳回把 `config_value` 改为 JSON：保持 `varchar(500) DEFAULT ''`，不清洗、不 TRUNCATE、不改旧值**（旧种子含非 JSON 值，MODIFY 会 ERROR 3140）；`slx.*` 简单参数落此表，JSON 文本由应用层校验，高结构配置仍落 `slx_app_config_version`/`slx_ai_config`。新增租户内唯一键 `uk_sys_config_config_key(tenant_id,config_key)`（执行前 R-10 查重 0 行）；I1-06 落地。不建 `slx_config`。
- **`sys_file` → 新建 `slx_file`（NEW_SLX），`sys_oss` 保留为对象存储元数据**。模板无 `sys_file`，不得同名新建。`slx_file` 记 `biz_type`、`biz_id`、`file_name`、`mime`、`size`、`sha256`、`is_private`、`created_by`、`created_at`；`oss_id` 指向 `sys_oss.oss_id`。私有桶/签名 URL/水印/访问日志用模板 OSS 能力；`sys_oss` 不替代业务文件登记。

### 4.2 其余复用对象

| 逻辑表 → 物理表 | 类型 | 关键映射 |
|---|---|---|
| `sys_admin_user` → `sys_user` | REUSE_TEMPLATE_EXTEND（R-07.1/R-08/R-06，I1-04/PR#36 落地） | `username→user_name`、`real_name→nick_name`、`password_hash→password`、`last_login_at→login_date`；补 `phone_cipher/phone_hash/phone_mask`（`phone_hash` 普通索引）、`mfa_enabled`、`session_version`；R-08 扩 `user_name/nick_name→varchar(50)`、`email→varchar(100)`（保留 NOT NULL/DEFAULT）；停写明文 `phonenumber`（D-09）。**I1-06 不重复本块** |
| `sys_admin_user_role` → `sys_user_role` | REUSE_TEMPLATE | 复用 PK(user_id, role_id)，`user_id` 指 `sys_user.user_id`；无 tenant_id，经父表限定 |
| `sys_role_permission` → `sys_role_menu` | REUSE_TEMPLATE | `permission_code` 经 `sys_menu.perms` 解析后写 (role_id, menu_id)；不建原表 |
| `sys_operation_log` → `sys_oper_log` | REUSE_TEMPLATE_EXTEND（R-07.2，I1-05/PR#41 落地） | 补 12 列：`operator_id/module/action/biz_type/biz_id/permission_code/request_id/before_json/after_json/diff_json/user_agent/duration_ms`，及 `(biz_type,biz_id)`、`(operator_id,oper_time)` 两索引；模板 `title/business_type` 保留不替换；仅追加 |
| `sys_login_log` → `sys_logininfor` | REUSE_TEMPLATE_EXTEND（R-07.3，I1-06 落地） | 补 `user_id BIGINT NULL` 与 `idx_sys_logininfor_un_lt(user_name,login_time)`；`username→user_name`、`ip→ipaddr`、`user_agent` 按 `browser+os` 有损落法（原串不入库）、`fail_reason→msg`、`created_at→login_time`；`status` char(1) 按 0 成功/1 失败，VO 映射 `result` |

> 7 张 EXTEND 已按 DDL-REVIEW-001 R-07..R-10/R-13 定稿并分批落地：`sys_role`（I1-01）、`sys_user`（I1-04/PR#36，含 R-08 三列扩容与 phone_hash 索引）、`sys_oper_log`（I1-05/PR#41）、`sys_dict_type`/`sys_dict_data`（I1-03）、`sys_logininfor`/`sys_config`（I1-06）。并发 PR 各自修改 base/full 的对应 CREATE 或追加幂等块，I1-06 不重复 sys_user/sys_oper_log 块。

## 5. 物理化命名与模板列约定

- 新建 `slx_*`：主键按 TDD §4.1 的 `id BIGINT UNSIGNED`（应用雪花 ID）；保留 TDD §4 的全部字段、索引与唯一约束（仅字段名按模板约定适配）；表注释写明 `COMMENT 'TDD: <logical_table>'`（D-10）。
- 新建 `slx_*` 统一补模板 `TenantEntity/BaseEntity` 列：`tenant_id VARCHAR(20) NOT NULL DEFAULT '000000'`、`create_dept`、`create_by`、`create_time`、`update_by`、`update_time`。**R-02：仅主键与 `tenant_id` 为 NOT NULL，其余列可空且无业务 DEFAULT**（状态初始值由服务层显式写入）。**R-04：本批 84 张 NEW_SLX 不新增 `del_flag`**（`sys_user` 既有列保留不动）；用户可删对象用状态/删除状态字段，审核/财务/订单/日志不删除。
- TDD 逻辑字段 `created_at/updated_at/created_by/updated_by` 在物理列分别落 `create_time/update_time/create_by/update_by`（模板自动填充列）；**逻辑字典/对外 DTO 仍维持 TDD 字段名，语义不变**。复用模板表的原字段名和原主键优先，不做无谓改列。
- 新建表统一 `ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci`（R-05；不采用 TDD 草案的 `utf8mb4_0900_ai_ci`，与 DDL-001/开发库一致）。状态：新建 `slx_*` 存 TDD §4.13 英文编码，**不用 MySQL ENUM/CHECK（R-12），枚举由应用层与 RF-03 字典种子负责**；复用模板表的 `char(1)` 状态原样存模板值，在 VO/转换层还原 TDD 枚举（R-08：`sys_user.status`、`sys_logininfor.status` 不改类型）。复合主键按 TDD（如 `slx_league_university` 的 PK(league_id, university_id)）。
- **tenant 策略**：85 张 NEW_SLX 与 1.2.0 B3 八张 `slx_app_*` 全部带 `tenant_id`（平台统一 `000000`，业务租户拦截器不得绕过）；7 张复用模板表沿用模板 `tenant_id`；`sys_user_role`/`sys_role_menu` 无独立 tenant_id，经父表限定；`sys_menu` 是全局菜单（无 tenant_id，经 `sys_tenant_package.menu_ids` 授权）。`institution` 只做业务字段/二维码归属，不做机构级租户隔离（D-04）。
- 索引/唯一键（R-03/R-11）：TDD §4 的索引与唯一性约束保留，**29 个 NEW_SLX UNIQUE 第一列统一前置 `tenant_id`**（`(tenant_id, 原列…)`，清单见 DDL-REVIEW-001 附录 A），3 个 EXTEND 新唯一键同样前置（`sys_user`/`sys_config`/`sys_dict_data`）；普通 KEY 与主键不变、不新增仅含 tenant_id 的冗余索引，索引名沿用 `uk_*`/`idx_*`（表内唯一、长度 ≤64）。**不加数据库外键**，沿用「逻辑关联 + 索引」；若后续要加 FK 须另立 CR。D-09 哈希列各配普通索引（R-06）。

## 6. 关键 PII 字段与保留规则

> 完整敏感级、二次验证与导出条件见 PRD V1.1 §3.2–3.3、§9.2 与 TDD §3.3、§7.2；以下是落 DDL/映射时必须覆盖的关键项。

### 6.1 关键 PII 字段（含 D-09 缺口）

| 逻辑→物理 | 关键字段 | 级别/规则 |
|---|---|---|
| `app_user → slx_app_user` | `phone_cipher`、`phone_hash`、`phone_mask` | S2，三列齐全；`UNIQUE(phone_hash)` |
| `sys_admin_user → sys_user` | `phone_cipher`、`phone_mask`、`phone_hash` | S2；**R-06 已补 `phone_hash CHAR(64) NULL` + 普通索引（I1-04/PR#36 落地）**；`phonenumber` 明文停写不删 |
| `lead → slx_lead` | `phone_cipher`、`phone_mask`、`phone_hash` | S2；**R-06 已补 `phone_hash CHAR(64) NULL` + `idx_phone_hash`（I1-06）**；不存明文 |
| `student_certification → slx_student_certification` | `real_name`、`id_no_cipher`、`id_no_mask`、`id_no_hash` | S3；**R-06 已补 `id_no_hash` + `idx_id_no_hash`（I1-06）**；证件文件/`ocr_result_json` 按敏感处理 |
| `teacher_certification → slx_teacher_certification` | `real_name`、`id_no_cipher`、`id_no_mask`、`id_no_hash` | S3；**R-06 已补 `id_no_hash` + `idx_id_no_hash`（I1-06）**；`id_files_json`/`live_result_json`/`education_file_id` 按敏感处理 |
| `remittance_account → slx_remittance_account` | `bank_account_cipher`、`bank_account_mask`、`bank_account_hash` | S3；**R-06 已补 `bank_account_hash` + `idx_bank_account_hash`（I1-06）**；`confirm_file_id` 私有 |
| `teacher_profile → slx_teacher_profile` 等 | `real_name`、`email`、`city`、教育经历、简介等 | S2；列表/导出按敏感级脱敏，最小必要 |

- **三列模型（1.2.0 物理列已补齐）**：手机号/证件号/银行卡号一律密文 `VARBINARY(256)` + HMAC `CHAR(64)`（检索）+ 掩码 `VARCHAR(20/24/32)` 展示；禁止在日志、异常、URL、测试数据中出现明文（D-09）。R-06 已为 `sys_user`、`slx_lead`、`slx_student_certification`、`slx_teacher_certification`、`slx_remittance_account` 补 HMAC 列与普通索引（均不设 UNIQUE：重试/重复提交是正常业务，精确查重另走受控流程）。**仍未关闭的合规项**：哈希密钥管理与轮换、是否允许跨账号精确检索/查重、哈希留存周期、PIA 与出境评估等，待产品/法务确认（DDL-REVIEW-001 §5.2）；补列不等于已完成 D-09 全部合规要求。
- **文件**：`student_certification` 的证件正反面、`teacher_certification` 的证件/学历/活体材料、`offer_wall_item.proof_file_id`、`content_source.auth_proof_file_id`、`remittance_record.proof_file_id`、`remittance_account.confirm_file_id`、`report.evidence_files` 等一律私有桶；存 `slx_file.is_private=1`，只发 5 分钟签名 URL，预览叠「登录人+时间」水印，访问写 `slx_sensitive_access_log`（TDD §3.3）。
- **密码**：`sys_admin_user.password_hash → sys_user.password` 用 bcrypt，不存明文，不在日志回显；`app_user` 的 `phone_cipher` 与 `deletion_*` 字段按 TDD §4.3 保留。
- **派生敏感内容**：`ai_message.content_masked` 只存脱敏后文本；`sys_operation_log.before_json/after_json/diff_json`、`sys_export_task.query_json/fields_json` 写入前必须脱敏（S2+）；`sys_sensitive_access_log.fields/reason/request_id` 只记录必要字段，禁止复制明文。
- 查看 S2–S4 明文须二次验证 + 留痕（不通过时仅返回掩码）；含 S2 及以上字段的导出须审批、水印、24h 有效、≤5 万行；高中生等未成年人数据默认不展示完整信息（PRD §9.2）。

### 6.2 保留与不可变规则

| 数据 | 最低保留 | 规则（来源） |
|---|---|---|
| 操作日志 `sys_operation_log → sys_oper_log`、敏感访问日志 `sys_sensitive_access_log → slx_sensitive_access_log` | ≥18 个月 | 不可删改；应用库账号仅 INSERT/SELECT；不提供更新/删除接口（TDD §3.3、§7.2；PRD §9.2） |
| 登录日志 `sys_login_log → sys_logininfor` | **≥18 个月（C1 默认值，2026-12-23 批准）** | 不提供更新/删除；应用账号仅 INSERT/SELECT；到期归档，正式口径以法务为准 |
| 验证码（短信/邮箱） | **2 分钟（C1 默认）** | 优先 Redis/短时令牌，不长期落业务库；若落库须到期清理，禁止存明文验证码 |
| 翻译历史 `slx_app_translation_history` | **30 天（C1 默认）** | `expire_at=创建时间+30 天`，定时清理；用户可单删/清空 |
| AI 会话/消息 `slx_ai_session`/`slx_ai_message` | **180 天（C1 默认）** | 到期归档或清理；脱敏文本与审计要求不变；正式期限经法务/产品确认后可经 CR 调整 |
| 同意记录 `slx_app_consent` | **长期可追溯（C1 要求落库）** | 不随普通账号删除物理清除；账号注销时按合规要求匿名化/留存；具体年限待法务确认 |
| 汇款、订单、支付流水、对账与财务导出 | ≥5 年 | 对应 `slx_remittance_*`、`slx_order*`、`slx_payment_record`、财务相关 `slx_export_task` 等；到期归档，不物理删除（TDD §7.2；PRD §9.2、Q11） |
| 导出文件/下载 | 24 小时有效 | 过期清理只删文件，不删操作日志、敏感访问日志与财务记录；下载记审计；≤5 万行、带水印、S2+ 先审批（TDD §3.3、§7.2） |
| 备份 | 每日全量保留 30 天 + binlog；季度恢复演练 | RPO≤15 分钟、RTO≤2 小时（TDD §7.4；SDD-001 §6） |

- 到期处理 = 归档/保留，不是物理删除审计或财务记录；数据清理任务按上表默认值执行（验证码 2 分钟、翻译 30 天、AI 会话 180 天、导出文件 24 小时），审计日志与财务记录不物理删除。
- **C1 数据侧默认保留期（2026-12-23 批准）**：验证码 2 分钟；翻译历史 30 天；AI 会话 180 天；操作日志/敏感访问日志 18 个月；财务（汇款/订单/支付/对账/财务导出）≥5 年；导出文件 24 小时；备份每日全量保留 30 天 + binlog。法律/行业另有更长要求时从其规定，调整走 CR。同意记录必须落库（`slx_app_consent`），留存年限与注销匿名化口径待法务确认。
- 备份文件/快照的存放与访问同样按 S3/S4 管理；不得把演示数据（full）中的虚构信息当真实 PII，也不得写入真实 PII。

## 7. 版本状态、迁移步骤与回滚模板（1.2.0）

### 7.1 版本状态

| 项 | 值 |
|---|---|
| 数据模型版本 | **DATA-001 1.2.0（已冻结）**；DDL 文本 **DDL-002 0.2.0**；差值脚本 **I1-06** |
| 状态 | 1.2.0 已经 DDL-REVIEW-001 裁决 + 用户 2026-12-23 批准；84 NEW_SLX + 6 EXTEND（分批）+ B3 八表已写入 base/full，本地与隔离临时库验证通过；**生产 DBA 发布、备份/回滚演练、MATRIX 执行证据仍待完成** |
| 事实基线 | 本分支 base/full 已含 I1-01（appointment+sys_role 扩列）、I1-02（角色/权限种子）、I1-03（字典 status/ext_json）与本次 I1-06；`sys_user`/`sys_oper_log` 扩列分别在 I1-04/PR#36、I1-05/PR#41 分支，**不在本 PR diff**。本地 `shanliuxue_admin` 因已应用 I1-04/05 结构，现有 93 张 `slx_*`（84 NEW + 已落库 appointment + 8 张 B3）；fresh import 本分支 base/full 时 `sys_user`/`sys_oper_log` 尚无 PR#36/#41 新增列，属预期 |
| 可执行 DDL | `shanliuxue-admin/reports/validation/I1-06-DDL-002-0.2.0-差值.sql`（幂等）；base/full 末尾同内容块；`sys_user`/`sys_oper_log` 分别由 I1-04/PR#36、I1-05/PR#41 处理，I1-06 不重复 |
| 映射校验 | CSV 原始 95 行 + 1.2.0 B3 追加 8 行；DDL 84 表共 1331 列、非主键索引 142（29 UK + 113 KEY）；RF-03 字典 27 类型/111 数据项（§7.5、DDL-002 §6） |

1.2.0 是数据模型/DDL 增量版本，不是 Flyway 版本号（D-07 明确不用 Flyway V*.sql）。本地库与隔离空库验证成功，不等于生产已发布或验收通过。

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

**1.2.0 结构与本地验证（2026-12-23，I1-06）**：84 张 NEW_SLX 机械落实 R-03（29 个 UNIQUE 前置 `tenant_id`）、R-05（84/84 `utf8mb4_general_ci`）、R-06（4 个 HMAC 列+普通索引），共 1331 列、非 PK 索引 142；新增 B3 八表；RF-03 字典 27 类型/111 项（`dict_id` 9101–9127、`dict_code` 91001–91111，`tenant_id='000000'`）。本地 `shanliuxue_admin` 首跑与二次幂等执行均退出码 0（slx 表 93、`slx_app_*` 8、字典 27/111、`sys_logininfor.user_id` 与 `sys_config` 租户 UK 存在、违规 UK 首列/非 general_ci 计数为 0）；`slx_i106_base_test`、`slx_i106_full_test` 分别 fresh import base/full 均 exit 0（93 表、111 字典、config UK），再跑差值脚本为 no-op，随后两个临时库均 DROP。完整命令与输出摘要见 [DDL-002 §6](DATA-001-DDL-002.md)。**本轮为本地/隔离库验证，未登记 MATRIX EVD，生产发布仍待 DBA。**

## 8. 仍存疑项（评审待办）

| 编号 | 存疑项 | 现状与建议 |
|---|---|---|
| Q-01 | CLAR-007 / CLAR-011（映射、重名） | **1.2.0 关闭**：17 条澄清已全部确认，DDL-REVIEW-001 R-01..R-13 裁决，用户 2026-12-23 批准；6 张 EXTEND 分批落地（§4.2、DDL-002 §5） |
| Q-02 | CLAR-017 权限码前缀 | 仍「未决」；`sys_menu.perms` 只能选一套码，决定后才能生成权限种子；否则阻塞 sys_permission→sys_menu 落库 |
| Q-03 | D-09 三列模型缺口 | **物理列已补（R-06，1.2.0）**：5 个 HMAC 列+普通索引（`sys_user` 随 I1-04，其余 4 个随 I1-06）。密钥轮换/跨账号检索/留存周期/PIA 仍待产品法务确认（DDL-REVIEW-001 §5.2） |
| Q-04 | 业务数据范围 vs 模板 data_scope | TDD 五档 `ALL/CONTENT/FINANCE/ASSIGNED/SELF` vs 模板 char(1) 的 1–6；建议 `sys_role.biz_data_scope` 扩列，模板列保持 @DataScope 语义；待确认 |
| Q-05 | `sys_config.config_value` 类型 | **R-09 驳回改 JSON（1.2.0）**：保持 `varchar(500)`，不做清洗/TRUNCATE；JSON 结构由应用校验，复杂配置走 `slx_app_config_version`/`slx_ai_config`。若未来确需 JSON 列须另立 CR 并给旧值迁移/清洗方案 |
| Q-06 | 登录日志保留期 / sys_approval 与 Flowable 的关联 | 保留期 **C1 默认 ≥18 个月（1.2.0）**；`sys_approval` 与 Flowable `process_instance_id` 的关联方式仍待设计确认，不阻塞本批 DDL |
| Q-07 | `sys_file → slx_file` 与 `sys_oss` | 建议 slx_file.oss_id → sys_oss.oss_id（私有桶）；OSS 上传返回的 id/url 与 @base 文件接口的对接待确认 |
| Q-08 | 唯一键与 tenant_id | **R-03/R-10 已裁决（1.2.0）**：29 个 NEW_SLX UNIQUE 及 `sys_user`/`sys_config`/`sys_dict_data` 三个 EXTEND 新 UK 全部 `tenant_id` 前置；R-10 预检三个复用表查重均 0 行后创建 |

## 9. 引用与入口

- 逻辑字典：[TDD V1.1](../../闪留学运营管理端技术方案与开发规格_TDD_V1.1.md) §4.1–§4.13、§7.2、§8；整体规范 §3.2 的 D-01–D-12。
- 统一工程入口：[SDD-001.md](SDD-001.md)；澄清：[CLAR-REG-001.md](../00-governance/CLAR-REG-001.md)（CLAR-007/011/017）。
- 模板事实：`shanliuxue-admin/backend/script/sql/base/ry_vue_5.X.sql`、`.../full/ry_vue_5.X.sql`；`shanliuxue-admin/AGENTS.md`、`wiki/数据维护.md`、`wiki/通用/架构总览.md`。
- 本文件配套：[DATA-001-mapping.csv](DATA-001-mapping.csv) · [DATA-001-README.md](DATA-001-README.md)。
- 1.2.0 裁决与 DDL：[DDL-REVIEW-001.md](../00-governance/DDL-REVIEW-001.md)（R-01..R-13、F-01/F-02）、[DATA-001-DDL-002.md](DATA-001-DDL-002.md)（0.2.0 终版）、[DATA-001-DDL-001.md](DATA-001-DDL-001.md)（已落库的 `slx_appointment`/`sys_role`）。
- 枚举种子：[ENUM-001.md](ENUM-001.md)（RF-03）；App 数据缺口：[DATA-002-app.md](DATA-002-app.md)（APP-DATA-GAP-01..08）。
- 执行脚本：`shanliuxue-admin/reports/validation/I1-06-DDL-002-0.2.0-差值.sql`；并发 PR：I1-04/#36（`sys_user`）、I1-05/#41（`sys_oper_log`）。
