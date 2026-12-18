---
project_id: shanliuxue
doc_id: DATA-001-DDL-002
doc_type: DATA-DDL
spec_version: 0.1.0
status: 草稿
owner: 架构
updated_at: 2026-12-18
changelog:
  - 0.1.0 | 2026-12-18 | 补齐剩余 84 张 NEW_SLX CREATE TABLE 与 6 张 REUSE_TEMPLATE_EXTEND ALTER TABLE 未执行草案
---

# DATA-001 DDL 增补 002：剩余 84 张 NEW_SLX 建表 + 6 张模板扩列（未执行草案）

> **状态：草稿，未执行。** 本文件只是 DDL 文档草案：**没有在 `shanliuxue_admin` 或任何已有库执行**，**没有修改** `shanliuxue-admin/backend/script/sql/base/ry_vue_5.X.sql` 与 `full/ry_vue_5.X.sql`，也没有修改 [DATA-001.md](DATA-001.md) 1.0.0 冻结原文或 [DATA-001-mapping.csv](DATA-001-mapping.csv)。所有字段类型、索引与扩列都待评审，**不得当作已批准 schema 或已落库事实**。
>
> 与 [DATA-001-DDL-001.md](DATA-001-DDL-001.md) 的关系：DDL-001 只记录已落库的 `slx_appointment` 与 `sys_role` 扩列；本文件覆盖**剩余**对象，不重复 001。

## 1. 范围与计数

| 对象 | 数量 | 本文件处理 |
|---|---:|---|
| NEW_SLX：全部 85 张 `slx_*` 的剩余 | **84** | §4 的 `CREATE TABLE` 草案（排除已在 DDL-001 的 `slx_appointment`） |
| REUSE_TEMPLATE_EXTEND：7 张的剩余 | **6** | §5 的 `ALTER TABLE` 草案（排除已在 DDL-001 的 `sys_role`） |
| 已由 DDL-001 记录 | 2 | `slx_appointment`、`sys_role`，本文件不重复 |
| REUSE_TEMPLATE（无结构变更） | 3 | `sys_user_role`、`sys_role_menu`、`sys_menu`，不重复 DDL |
| **合计** | **95** | 84 + 6 + 2 + 3 = 95，与 mapping CSV 行数一致 |

- 物理表名**全部**取 [DATA-001-mapping.csv](DATA-001-mapping.csv) 的 `physical_table` 列，未改名、未新增表。84 张 NEW_SLX 全部为 `slx_*`；6 张 EXTEND 全部沿用模板表。
- 6 张 EXTEND 的对应：`sys_admin_user`→`sys_user`、`sys_operation_log`→`sys_oper_log`、`sys_login_log`→`sys_logininfor`、`sys_dict`→`sys_dict_type`、`sys_dict_item`→`sys_dict_data`、`sys_config`→`sys_config`。
- NEW_SLX 主键：83 张 `id` 单列主键（TDD §4.1 `BIGINT UNSIGNED`）；`slx_league_university` 按 TDD 用复合主键 `PRIMARY KEY (league_id, university_id)`（TDD 未给该表 `id` 列，故不硬加）。
- 84 张 CREATE TABLE 草案共 **1327** 个列定义、**138** 条非主键索引（29 条 UNIQUE + 109 条 KEY）；逐表 83 个单列 PRIMARY KEY + 1 个复合 PK。列定义 = TDD §4 字段（重命名的 4 个审核字段不重复）+ 每表 6 列模板/租户列。
- 未覆盖/不在本文件：`sys_role` 的 `biz_data_scope`/`is_builtin` 扩列见 DDL-001；`sys_user_role`/`sys_role_menu`/`sys_menu` 为 REUSE_TEMPLATE，结构不改；`sys_oss`、`sys_tenant`、`sys_tenant_package`、Flowable `act_*`/`flw_*` 是配套能力，不在 95 张内。

## 2. 来源与转换规则

- **字段/索引真源**：根目录 TDD V1.1 §4.2–§4.11 的「关键字段」与「索引与约束」列；按逻辑表逐表解析，字段顺序与 TDD 一致。**不是**按 `note` 摘录拼字段（DATA-001-README：`note` 不是完整字段清单）。
- **物理名**：只认 mapping CSV `physical_table`（如 `app_user`→`slx_app_user`）；不再造第二个 `slx_*` 名。
- **模板/租户列（每张 NEW_SLX 都补）**：`tenant_id VARCHAR(20) NOT NULL DEFAULT '000000'`（按 CSV 的 `tenant_strategy` 原句和 D-04；放在 `id` 之后），以及 `create_dept BIGINT`、`create_by BIGINT`、`create_time DATETIME(3)`、`update_by BIGINT`、`update_time DATETIME(3)`（DATA-001 §5 的模板 BaseEntity 列）。
- **审核字段改名**：TDD 的 `created_at`→`create_time`、`updated_at`→`update_time`、`created_by`→`create_by`、`updated_by`→`update_by`（DATA-001 §5）。**索引列也同步改名**（如 TDD `KEY(operator_id, created_at)`→`KEY idx_operator_id_create_time (operator_id, create_time)`）。
- **主键**：`id BIGINT UNSIGNED NOT NULL`（TDD §4.1）；已有 TDD `PK(...)` 的 `league_university` 用 TDD 复合主键，不加 `id`。
- **索引**：TDD 的 `UNIQUE(...)`→`UNIQUE KEY uk_<列名>`；`KEY(...)`→`KEY idx_<列名>`。索引名按列名确定式生成（表内唯一、≤64 字符）；TDD 没有的索引不新增（不加 tenant_id 前缀索引、不补 FK）。`UNIQUE`/`KEY` 的列名同审核字段改名。
- **空值与默认值**：TDD §4 没有给可空性，本草案除 `id`、`tenant_id` 外**不臆造 NOT NULL / DEFAULT**（均按可空；tenant_id 的唯一默认值来自 CSV `tenant_strategy`）；不加数据库外键（沿用模板「逻辑关联 + 索引」约定）。
- **引擎/字符集**：统一 `ENGINE=InnoDB DEFAULT CHARSET=utf8mb4`；排序规则写 TDD §4.1 的 `utf8mb4_0900_ai_ci`（与 DDL-001 已用 `utf8mb4_general_ci` 的差异见 §7）。
- **表注释**：`COMMENT='TDD: <logical_table>'`（DATA-001 §5 / D-10 可追溯）；`CREATE TABLE IF NOT EXISTS` 只是草稿保护，不代表可重放迁移脚本。
- **不写 del_flag**：TDD §4.1 只说「逻辑删除只用于用户可删除的对象（如草稿）」，未逐表标注；本草案不擅自判定哪些表可逻辑删除（见 §7）。
- **不写 D-09 缺口列**：`lead.phone_hash`、`student_certification.id_no_hash`、`teacher_certification.id_no_hash`、`remittance_account.bank_account_hash` 等 TDD §4 缺失的 HMAC 列**没有**在本稿新增（TDD 未列，不擅造字段）；唯一例外是 `sys_user.phone_hash`，那是 DATA-001 §4.1 / mapping note 已明确建议补的 EXTEND 列。

## 3. 类型推断（全部标「草案」，不是评审结论）

TDD §4 的 84 张 NEW_SLX 共 926 个字段；其中 **102 个字段名 / 380 处**没有在 TDD §4 写类型（`id` 83 处、`created_at` 54 处、`updated_at` 26 处可由 TDD §4.1 约定补齐；其余 **99 个字段名 / 217 处**按下列命名规则保守推断）。它们是**草案推断**、不是已评审的数据字典。

| 推断规则 | 推断类型 |
|---|---|
| `id` | `BIGINT UNSIGNED NOT NULL`（TDD §4.1 明示，非推断） |
| 其余 `*_id` | `BIGINT` |
| `*_by` | `BIGINT` |
| `*_at`、`*_until`、`valid_start`、`valid_end` | `DATETIME(3)` |
| `created_at` / `updated_at` | `DATETIME(3)`（TDD §4.1，物理名改名） |
| `*_name`/`*_type`/`*_status`/`*_code` 类等缩写字段（本稿实际出现） | `VARCHAR(100)` 命名规则；具体专名按上下文或同名字段收紧（见下表） |

**专名覆盖（本稿实际出现的无类型字段，按推断类型分组；括号内为出现次数）**：

- **BIGINT（*_id）**（127 处）：aggregate_id×1, appellant_id×1, applicant_id×3, appointment_id×1, approver_id×2, assignee_id×1, auth_proof_file_id×1, author_id×3, author_teacher_id×1, avatar_file_id×1, biz_id×6, board_id×1, confirm_file_id×1, content_id×2, coupon_id×1, cover_file_id×7, education_file_id×1, faculty_id×2, file_id×2, first_reviewer_id×1, goods_id×1, handler_id×2, id_back_file_id×1, id_front_file_id×1, institution_id×1, lead_id×1, league_id×1, logo_file_id×2, major_id×2, operator_id×9, order_id×5, parent_id×1, post_id×1, proof_file_id×2, published_version_id×1, publisher_logo_file_id×1, qr_file_id×1, record_id×1, reply_to_user_id×1, reporter_id×1, result_band_id×1, reviewer_id×7, rule_version_id×1, service_qr_file_id×1, session_id×1, source_id×2, target_id×1, task_id×1, teacher_id×2, template_id×1, test_id×3, topic_id×1, university_id×13, used_order_id×1, user_id×15, video_file_id×1
- **id（TDD §4.1 主键约定）**（83 处）：id×83
- **created_at / updated_at（TDD §4.1 时间约定）**（80 处）：created_at×54, updated_at×26
- **DATETIME(3)（*_at / *_until / valid_*）**（58 处）：approved_at×2, banned_until×1, certified_at×1, closed_at×1, completed_at×1, confirmed_at×2, contacted_at×1, converted_at×1, deletion_apply_at×1, deletion_effective_at×1, delivered_at×1, effective_at×2, end_at×3, expires_at×1, finished_at×1, first_reviewed_at×1, handled_at×1, last_login_at×1, muted_until×1, next_follow_at×1, paid_at×2, pay_expire_at×1, publish_at×1, published_at×6, read_at×1, received_at×1, reviewed_at×7, rewarded_at×1, schedule_at×1, sent_at×3, start_at×3, submitted_at×1, used_at×1, valid_end×2, valid_start×2
- **BIGINT（*_by）**（29 处）：approved_by×1, confirmed_by×2, created_by×13, published_by×3, updated_by×10
- **VARCHAR(45)（专名推断）**（1 处）：ip×1
- **VARCHAR(50)（专名推断）**（1 处）：biz_type×1
- **VARCHAR(64)（专名推断）**（1 处）：request_id×1

> 以上字段名可按「字段名 × 次数」回查。`request_id` 是例外（虽然以 `_id` 结尾，仍按 TDD 同名 `VARCHAR(64)`）；`ip` 按 TDD 同名 `VARCHAR(45)`；`biz_type` 按 TDD 同名可取 `VARCHAR(50)`（TDD 同名字段有 32/50 两种长度，取较大）。其余 `*_type`、`*_status` 等出现在 TDD 已带类型的字段中，未给类型的只有这些 99 个名字。

## 4. NEW_SLX：84 张 CREATE TABLE 草案

> 下面每一张都来自 `DATA-001-mapping.csv` 的 NEW_SLX 行（physical_table 不变）与 TDD §4 的逐表字段/索引；**全部未执行**。§4.1 用于核对覆盖数量；§4.2 起按 TDD 域分组放 SQL。

### 4.1 覆盖核对表（84 张）

| # | logical_table | physical_table | 列数 | 非PK索引 | 命名推断字段数 |
|---:|---|---|---:|---:|---:|
| 1 | `sys_sensitive_access_log` | `slx_sensitive_access_log` | 15 | 2 | 5 |
| 2 | `sys_export_task` | `slx_export_task` | 20 | 2 | 5 |
| 3 | `sys_approval` | `slx_approval` | 17 | 2 | 4 |
| 4 | `sys_file` | `slx_file` | 15 | 1 | 2 |
| 5 | `app_user` | `slx_app_user` | 30 | 4 | 6 |
| 6 | `user_status_log` | `slx_user_status_log` | 13 | 1 | 4 |
| 7 | `student_certification` | `slx_student_certification` | 20 | 2 | 5 |
| 8 | `teacher_certification` | `slx_teacher_certification` | 26 | 2 | 4 |
| 9 | `teacher_profile` | `slx_teacher_profile` | 24 | 2 | 2 |
| 10 | `teacher_profile_change` | `slx_teacher_profile_change` | 15 | 2 | 3 |
| 11 | `offer_wall_item` | `slx_offer_wall_item` | 17 | 2 | 5 |
| 12 | `content_source` | `slx_content_source` | 15 | 1 | 2 |
| 13 | `university` | `slx_university` | 24 | 3 | 6 |
| 14 | `university_admission_profile` | `slx_university_admission_profile` | 28 | 1 | 1 |
| 15 | `university_ranking` | `slx_university_ranking` | 14 | 2 | 1 |
| 16 | `university_media` | `slx_university_media` | 12 | 1 | 3 |
| 17 | `faculty` | `slx_faculty` | 13 | 1 | 1 |
| 18 | `faculty_major` | `slx_faculty_major` | 13 | 2 | 2 |
| 19 | `university_program` | `slx_university_program` | 17 | 2 | 2 |
| 20 | `league` | `slx_league` | 13 | 1 | 1 |
| 21 | `league_university` | `slx_league_university` | 9 | 0 | 2 |
| 22 | `major` | `slx_major` | 17 | 2 | 2 |
| 23 | `major_career` | `slx_major_career` | 15 | 1 | 1 |
| 24 | `ranking_board` | `slx_ranking_board` | 18 | 2 | 1 |
| 25 | `ranking_board_item` | `slx_ranking_board_item` | 12 | 3 | 2 |
| 26 | `global_case` | `slx_global_case` | 22 | 2 | 5 |
| 27 | `enrollment_project` | `slx_enrollment_project` | 23 | 2 | 3 |
| 28 | `institution` | `slx_institution` | 11 | 1 | 1 |
| 29 | `credit_project` | `slx_credit_project` | 15 | 1 | 1 |
| 30 | `credit_intro_page` | `slx_credit_intro_page` | 11 | 1 | 1 |
| 31 | `service_plan` | `slx_service_plan` | 18 | 1 | 0 |
| 32 | `lecture` | `slx_lecture` | 18 | 2 | 3 |
| 33 | `topic` | `slx_topic` | 16 | 2 | 1 |
| 34 | `hot_search` | `slx_hot_search` | 13 | 1 | 2 |
| 35 | `ugc_hot_spot` | `slx_ugc_hot_spot` | 12 | 1 | 1 |
| 36 | `rate_hot_university` | `slx_rate_hot_university` | 10 | 1 | 1 |
| 37 | `content_version` | `slx_content_version` | 13 | 2 | 2 |
| 38 | `post` | `slx_post` | 26 | 4 | 2 |
| 39 | `comment` | `slx_comment` | 16 | 3 | 4 |
| 40 | `discussion` | `slx_discussion` | 16 | 2 | 2 |
| 41 | `report` | `slx_report` | 17 | 2 | 4 |
| 42 | `appeal` | `slx_appeal` | 15 | 2 | 4 |
| 43 | `sensitive_word` | `slx_sensitive_word` | 11 | 2 | 1 |
| 44 | `post_review_log` | `slx_post_review_log` | 14 | 1 | 2 |
| 45 | `rate_rule_version` | `slx_rate_rule_version` | 13 | 2 | 3 |
| 46 | `rate_test_record` | `slx_rate_test_record` | 20 | 3 | 3 |
| 47 | `other_test` | `slx_other_test` | 12 | 1 | 0 |
| 48 | `other_test_question` | `slx_other_test_question` | 11 | 1 | 1 |
| 49 | `other_test_result_band` | `slx_other_test_result_band` | 14 | 1 | 1 |
| 50 | `other_test_record` | `slx_other_test_record` | 12 | 2 | 3 |
| 51 | `ai_config` | `slx_ai_config` | 9 | 1 | 1 |
| 52 | `ai_session` | `slx_ai_session` | 12 | 1 | 1 |
| 53 | `ai_message` | `slx_ai_message` | 12 | 1 | 1 |
| 54 | `ai_usage_daily` | `slx_ai_usage_daily` | 15 | 2 | 0 |
| 55 | `appointment_log` | `slx_appointment_log` | 12 | 1 | 2 |
| 56 | `lead` | `slx_lead` | 18 | 2 | 4 |
| 57 | `lead_follow` | `slx_lead_follow` | 11 | 1 | 3 |
| 58 | `goods` | `slx_goods` | 22 | 2 | 4 |
| 59 | `order` | `slx_order` | 26 | 4 | 8 |
| 60 | `order_item` | `slx_order_item` | 15 | 2 | 3 |
| 61 | `order_delivery` | `slx_order_delivery` | 14 | 1 | 2 |
| 62 | `order_status_log` | `slx_order_status_log` | 14 | 1 | 2 |
| 63 | `payment_record` | `slx_payment_record` | 15 | 2 | 2 |
| 64 | `after_sale_ticket` | `slx_after_sale_ticket` | 15 | 3 | 3 |
| 65 | `coupon_template` | `slx_coupon_template` | 24 | 1 | 5 |
| 66 | `coupon_instance` | `slx_coupon_instance` | 15 | 2 | 6 |
| 67 | `points_ledger` | `slx_points_ledger` | 15 | 2 | 3 |
| 68 | `points_adjustment` | `slx_points_adjustment` | 15 | 2 | 4 |
| 69 | `points_rule` | `slx_points_rule` | 14 | 1 | 1 |
| 70 | `user_task_progress` | `slx_user_task_progress` | 13 | 1 | 2 |
| 71 | `remittance_account` | `slx_remittance_account` | 19 | 1 | 4 |
| 72 | `remittance_record` | `slx_remittance_record` | 22 | 2 | 7 |
| 73 | `remittance_review_log` | `slx_remittance_review_log` | 11 | 1 | 2 |
| 74 | `message_template` | `slx_message_template` | 15 | 2 | 1 |
| 75 | `message_record` | `slx_message_record` | 17 | 2 | 3 |
| 76 | `push_task` | `slx_push_task` | 18 | 1 | 3 |
| 77 | `push_send_log` | `slx_push_send_log` | 12 | 2 | 3 |
| 78 | `customer_service_config` | `slx_customer_service_config` | 13 | 0 | 2 |
| 79 | `agreement` | `slx_agreement` | 14 | 1 | 3 |
| 80 | `app_config_version` | `slx_app_config_version` | 16 | 2 | 4 |
| 81 | `feature_switch` | `slx_feature_switch` | 11 | 1 | 1 |
| 82 | `outbox_event` | `slx_outbox_event` | 14 | 1 | 2 |
| 83 | `metric_def` | `slx_metric_def` | 16 | 1 | 2 |
| 84 | `metric_daily` | `slx_metric_daily` | 12 | 1 | 0 |

- 合计：84 张；1327 列；138 条非主键索引；217 个命名推断字段（TDD §4.1 约定补齐的 id/created_at/updated_at 不计入）。

### 4.2 系统与权限（4 张）

```sql
-- [未执行草案] TDD §4: sys_sensitive_access_log → slx_sensitive_access_log (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_sensitive_access_log (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  operator_id BIGINT,
  scene VARCHAR(40),
  biz_type VARCHAR(50),
  biz_id BIGINT,
  fields VARCHAR(255),
  reason VARCHAR(255),
  request_id VARCHAR(64),
  ip VARCHAR(45),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_operator_id_create_time (operator_id, create_time),
  KEY idx_biz_type_biz_id (biz_type, biz_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: sys_sensitive_access_log';

-- [未执行草案] TDD §4: sys_export_task → slx_export_task (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_export_task (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  module VARCHAR(50),
  query_json JSON,
  fields_json JSON,
  status VARCHAR(24),
  total_rows INT,
  file_id BIGINT,
  file_name VARCHAR(200),
  expires_at DATETIME(3),
  approver_id BIGINT,
  download_count INT,
  applicant_id BIGINT,
  remark VARCHAR(255),
  finished_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_applicant_id_create_time (applicant_id, create_time),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: sys_export_task';

-- [未执行草案] TDD §4: sys_approval → slx_approval (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_approval (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  biz_type VARCHAR(32),
  biz_id BIGINT,
  title VARCHAR(200),
  applicant_id BIGINT,
  approver_role VARCHAR(50),
  status VARCHAR(16),
  payload_json JSON,
  result_remark VARCHAR(500),
  approved_by BIGINT,
  approved_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status_approver_role (status, approver_role),
  KEY idx_biz_type_biz_id (biz_type, biz_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: sys_approval';

-- [未执行草案] TDD §4: sys_file → slx_file (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_file (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  biz_type VARCHAR(50),
  biz_id BIGINT,
  file_name VARCHAR(200),
  oss_key VARCHAR(255),
  mime VARCHAR(100),
  size BIGINT,
  sha256 CHAR(64),
  is_private TINYINT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_biz_type_biz_id (biz_type, biz_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: sys_file';

```

### 4.3 用户与认证（7 张）

```sql
-- [未执行草案] TDD §4: app_user → slx_app_user (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_app_user (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  phone_cipher VARBINARY(256),
  phone_hash CHAR(64),
  phone_mask VARCHAR(20),
  nickname VARCHAR(50),
  avatar_file_id BIGINT,
  email VARCHAR(100),
  signature VARCHAR(255),
  identity VARCHAR(20),
  status VARCHAR(16),
  muted_until DATETIME(3),
  banned_until DATETIME(3),
  cert_status VARCHAR(16),
  points_balance INT,
  points_frozen INT,
  ai_quota_total INT,
  ai_quota_used INT,
  payment_password_set TINYINT,
  recommend_switch TINYINT,
  register_channel VARCHAR(50),
  last_login_at DATETIME(3),
  deletion_status VARCHAR(16),
  deletion_apply_at DATETIME(3),
  deletion_effective_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_phone_hash (phone_hash),
  KEY idx_identity (identity),
  KEY idx_status (status),
  KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: app_user';

-- [未执行草案] TDD §4: user_status_log → slx_user_status_log (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_user_status_log (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT,
  action VARCHAR(16),
  reason VARCHAR(255),
  start_at DATETIME(3),
  end_at DATETIME(3),
  operator_id BIGINT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id_create_time (user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: user_status_log';

-- [未执行草案] TDD §4: student_certification → slx_student_certification (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_student_certification (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT,
  real_name VARCHAR(50),
  id_no_cipher VARBINARY(256),
  id_no_mask VARCHAR(24),
  id_front_file_id BIGINT,
  id_back_file_id BIGINT,
  ocr_result_json JSON,
  status VARCHAR(16),
  reject_code VARCHAR(50),
  reject_reason VARCHAR(255),
  reviewer_id BIGINT,
  reviewed_at DATETIME(3),
  attempt_no INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_status_create_time (status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: student_certification';

-- [未执行草案] TDD §4: teacher_certification → slx_teacher_certification (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_teacher_certification (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT,
  status VARCHAR(16),
  real_name VARCHAR(50),
  id_no_cipher VARBINARY(256),
  id_no_mask VARCHAR(24),
  id_files_json JSON,
  live_result_json JSON,
  realname_status VARCHAR(16),
  education_cert_no VARCHAR(64),
  education_file_id BIGINT,
  school VARCHAR(100),
  degree VARCHAR(50),
  issue_date DATE,
  education_status VARCHAR(16),
  reject_code VARCHAR(50),
  reject_reason VARCHAR(255),
  reviewer_id BIGINT,
  reviewed_at DATETIME(3),
  attempt_no INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_status_create_time (status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: teacher_certification';

-- [未执行草案] TDD §4: teacher_profile → slx_teacher_profile (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_teacher_profile (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT,
  real_name VARCHAR(50),
  city VARCHAR(50),
  email VARCHAR(100),
  education_experience TEXT,
  work_start_year SMALLINT,
  title_codes JSON,
  expert_stages JSON,
  expert_countries JSON,
  expert_universities JSON,
  expert_business JSON,
  intro TEXT,
  tag_codes JSON,
  booking_enabled TINYINT,
  response_rate DECIMAL(5,2),
  avg_response_seconds INT,
  certified_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_id (user_id),
  KEY idx_city (city)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: teacher_profile';

-- [未执行草案] TDD §4: teacher_profile_change → slx_teacher_profile_change (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_teacher_profile_change (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  teacher_id BIGINT,
  changed_fields JSON,
  before_json JSON,
  after_json JSON,
  status VARCHAR(16),
  reject_reason VARCHAR(255),
  reviewer_id BIGINT,
  reviewed_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status_create_time (status, create_time),
  KEY idx_teacher_id (teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: teacher_profile_change';

-- [未执行草案] TDD §4: offer_wall_item → slx_offer_wall_item (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_offer_wall_item (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  teacher_id BIGINT,
  university_id BIGINT,
  university_name VARCHAR(150),
  offer_count INT,
  admission_year SMALLINT,
  proof_file_id BIGINT,
  status VARCHAR(16),
  reject_reason VARCHAR(255),
  reviewer_id BIGINT,
  reviewed_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_teacher_id_status (teacher_id, status),
  KEY idx_status_create_time (status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: offer_wall_item';

```

### 4.4 内容（26 张）

```sql
-- [未执行草案] TDD §4: content_source → slx_content_source (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_content_source (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  name VARCHAR(100),
  scope VARCHAR(30),
  auth_status VARCHAR(16),
  auth_proof_file_id BIGINT,
  update_frequency VARCHAR(50),
  owner_name VARCHAR(50),
  enabled TINYINT,
  remark VARCHAR(255),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_scope_enabled (scope, enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: content_source';

-- [未执行草案] TDD §4: university → slx_university (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_university (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  cn_name VARCHAR(150),
  en_name VARCHAR(150),
  abbreviation VARCHAR(30),
  aliases VARCHAR(255),
  logo_file_id BIGINT,
  cover_file_id BIGINT,
  country_code VARCHAR(10),
  region_code VARCHAR(20),
  province VARCHAR(50),
  city VARCHAR(50),
  intro_rich MEDIUMTEXT,
  league_ids JSON,
  browse_count BIGINT,
  status VARCHAR(16),
  published_version_id BIGINT,
  sort_weight INT,
  source_id BIGINT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_country_code_en_name (country_code, en_name),
  KEY idx_status_country_code (status, country_code),
  KEY idx_cn_name (cn_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: university';

-- [未执行草案] TDD §4: university_admission_profile → slx_university_admission_profile (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_university_admission_profile (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  university_id BIGINT,
  stage VARCHAR(16),
  intro_rich MEDIUMTEXT,
  admission_rate_min DECIMAL(5,2),
  admission_rate_max DECIMAL(5,2),
  deadline_text VARCHAR(255),
  term_text VARCHAR(255),
  total_cost_min_usd DECIMAL(10,2),
  total_cost_max_usd DECIMAL(10,2),
  application_fee_usd DECIMAL(10,2),
  tuition_min_usd DECIMAL(10,2),
  tuition_max_usd DECIMAL(10,2),
  accommodation_min_usd DECIMAL(10,2),
  accommodation_max_usd DECIMAL(10,2),
  living_min_usd DECIMAL(10,2),
  living_max_usd DECIMAL(10,2),
  exam_requirement_rich MEDIUMTEXT,
  materials_rich MEDIUMTEXT,
  process_rich MEDIUMTEXT,
  source_note VARCHAR(255),
  data_updated_at DATE,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_university_id_stage (university_id, stage)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: university_admission_profile';

-- [未执行草案] TDD §4: university_ranking → slx_university_ranking (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_university_ranking (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  university_id BIGINT,
  source VARCHAR(16),
  source_id BIGINT,
  scope VARCHAR(16),
  region_name VARCHAR(50),
  rank_no INT,
  year SMALLINT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_university_id_source_scope_year (university_id, source, scope, year),
  KEY idx_source_year_rank_no (source, year, rank_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: university_ranking';

-- [未执行草案] TDD §4: university_media → slx_university_media (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_university_media (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  university_id BIGINT,
  media_type VARCHAR(16),
  file_id BIGINT,
  cover_file_id BIGINT,
  sort INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_university_id_sort (university_id, sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: university_media';

-- [未执行草案] TDD §4: faculty → slx_faculty (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_faculty (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  university_id BIGINT,
  name VARCHAR(150),
  en_name VARCHAR(150),
  intro_rich TEXT,
  sort INT,
  status VARCHAR(16),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_university_id_sort (university_id, sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: faculty';

-- [未执行草案] TDD §4: faculty_major → slx_faculty_major (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_faculty_major (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  faculty_id BIGINT,
  major_id BIGINT,
  major_name VARCHAR(150),
  degree_level VARCHAR(20),
  program_names JSON,
  sort INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_faculty_id (faculty_id),
  KEY idx_major_id (major_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: faculty_major';

-- [未执行草案] TDD §4: university_program → slx_university_program (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_university_program (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  university_id BIGINT,
  faculty_id BIGINT,
  name VARCHAR(150),
  degree_level VARCHAR(20),
  duration VARCHAR(50),
  tuition_text VARCHAR(100),
  tag_codes JSON,
  intro_rich TEXT,
  sort INT,
  status VARCHAR(16),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_university_id (university_id),
  KEY idx_faculty_id (faculty_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: university_program';

-- [未执行草案] TDD §4: league → slx_league (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_league (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  name VARCHAR(100),
  en_name VARCHAR(150),
  intro_rich TEXT,
  logo_file_id BIGINT,
  sort INT,
  status VARCHAR(16),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: league';

-- [未执行草案] TDD §4: league_university → slx_league_university (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_league_university (
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  league_id BIGINT,
  university_id BIGINT,
  sort INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (league_id, university_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: league_university';

-- [未执行草案] TDD §4: major → slx_major (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_major (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  cn_name VARCHAR(100),
  en_name VARCHAR(150),
  category_code VARCHAR(20),
  discipline_code VARCHAR(20),
  definition_rich MEDIUMTEXT,
  branches_json JSON,
  courses_json JSON,
  employment_rich MEDIUMTEXT,
  status VARCHAR(16),
  sort INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_en_name (en_name),
  KEY idx_category_code (category_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: major';

-- [未执行草案] TDD §4: major_career → slx_major_career (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_major_career (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  major_id BIGINT,
  job_name VARCHAR(100),
  job_en_name VARCHAR(150),
  avg_salary_usd DECIMAL(10,2),
  salary_year SMALLINT,
  source VARCHAR(255),
  source_id BIGINT,
  sort INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_major_id (major_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: major_career';

-- [未执行草案] TDD §4: ranking_board → slx_ranking_board (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_ranking_board (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  name VARCHAR(200),
  publisher VARCHAR(100),
  publisher_logo_file_id BIGINT,
  year SMALLINT,
  category VARCHAR(20),
  scope VARCHAR(20),
  intro_rich TEXT,
  source VARCHAR(255),
  source_id BIGINT,
  status VARCHAR(16),
  sort INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status (status),
  KEY idx_year (year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: ranking_board';

-- [未执行草案] TDD §4: ranking_board_item → slx_ranking_board_item (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_ranking_board_item (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  board_id BIGINT,
  university_id BIGINT,
  university_name VARCHAR(150),
  rank_no INT,
  match_status VARCHAR(16),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_board_id_rank_no (board_id, rank_no),
  KEY idx_board_id (board_id),
  KEY idx_university_id (university_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: ranking_board_item';

-- [未执行草案] TDD §4: global_case → slx_global_case (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_global_case (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  title VARCHAR(200),
  cover_file_id BIGINT,
  tag_codes JSON,
  author_teacher_id BIGINT,
  source VARCHAR(16),
  apply_info_json JSON,
  background_info_json JSON,
  story_rich MEDIUMTEXT,
  analysis_rich MEDIUMTEXT,
  status VARCHAR(16),
  reject_reason VARCHAR(255),
  reviewer_id BIGINT,
  published_at DATETIME(3),
  like_count INT,
  favorite_count INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status_create_time (status, create_time),
  KEY idx_author_teacher_id (author_teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: global_case';

-- [未执行草案] TDD §4: enrollment_project → slx_enrollment_project (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_enrollment_project (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  name VARCHAR(200),
  university_id BIGINT,
  institution_id BIGINT,
  major_tags JSON,
  duration VARCHAR(50),
  tuition_text VARCHAR(100),
  admission_rate_min DECIMAL(5,2),
  admission_rate_max DECIMAL(5,2),
  deadline_text VARCHAR(255),
  term_text VARCHAR(255),
  intro_rich MEDIUMTEXT,
  total_cost_min_usd DECIMAL(10,2),
  total_cost_max_usd DECIMAL(10,2),
  application_fee_usd DECIMAL(10,2),
  status VARCHAR(16),
  sort INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_university_id (university_id),
  KEY idx_status_sort (status, sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: enrollment_project';

-- [未执行草案] TDD §4: institution → slx_institution (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_institution (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  name VARCHAR(100),
  service_qr_file_id BIGINT,
  contact_name VARCHAR(50),
  status VARCHAR(16),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: institution';

-- [未执行草案] TDD §4: credit_project → slx_credit_project (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_credit_project (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  name VARCHAR(200),
  university_id BIGINT,
  nature VARCHAR(16),
  service_fee_cny DECIMAL(10,2),
  country_code VARCHAR(10),
  intro_rich MEDIUMTEXT,
  status VARCHAR(16),
  sort INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status_sort (status, sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: credit_project';

-- [未执行草案] TDD §4: credit_intro_page → slx_credit_intro_page (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_credit_intro_page (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  code VARCHAR(32),
  title VARCHAR(200),
  content_rich MEDIUMTEXT,
  status VARCHAR(16),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: credit_intro_page';

-- [未执行草案] TDD §4: service_plan → slx_service_plan (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_service_plan (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  name VARCHAR(200),
  country_code VARCHAR(10),
  apply_stage VARCHAR(20),
  target_audience VARCHAR(255),
  included_services JSON,
  price_min DECIMAL(10,2),
  price_max DECIMAL(10,2),
  price_unit VARCHAR(20),
  intro_rich MEDIUMTEXT,
  status VARCHAR(16),
  sort INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status_sort (status, sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: service_plan';

-- [未执行草案] TDD §4: lecture → slx_lecture (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_lecture (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  title VARCHAR(200),
  cover_file_id BIGINT,
  duration_seconds INT,
  play_count INT,
  published_at DATETIME(3),
  intro_rich TEXT,
  video_file_id BIGINT,
  university_ids JSON,
  teacher_ids JSON,
  status VARCHAR(16),
  sort INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status_sort (status, sort),
  KEY idx_published_at (published_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: lecture';

-- [未执行草案] TDD §4: topic → slx_topic (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_topic (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  name VARCHAR(100),
  description VARCHAR(500),
  cover_file_id BIGINT,
  browse_count BIGINT,
  post_count INT,
  is_official TINYINT,
  is_recommended TINYINT,
  sort INT,
  status VARCHAR(16),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_name (name),
  KEY idx_status_sort (status, sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: topic';

-- [未执行草案] TDD §4: hot_search → slx_hot_search (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_hot_search (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  scene VARCHAR(20),
  keyword VARCHAR(100),
  sort INT,
  status VARCHAR(16),
  start_at DATETIME(3),
  end_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_scene_sort (scene, sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: hot_search';

-- [未执行草案] TDD §4: ugc_hot_spot → slx_ugc_hot_spot (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_ugc_hot_spot (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  title VARCHAR(200),
  heat_value VARCHAR(30),
  topic_id BIGINT,
  sort INT,
  status VARCHAR(16),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: ugc_hot_spot';

-- [未执行草案] TDD §4: rate_hot_university → slx_rate_hot_university (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_rate_hot_university (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  university_id BIGINT,
  sort INT,
  status VARCHAR(16),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_university_id (university_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: rate_hot_university';

-- [未执行草案] TDD §4: content_version → slx_content_version (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_content_version (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  biz_type VARCHAR(32),
  biz_id BIGINT,
  version_no INT,
  snapshot_json JSON,
  is_current TINYINT,
  remark VARCHAR(255),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_biz_type_biz_id_version_no (biz_type, biz_id, version_no),
  KEY idx_biz_type_biz_id_is_current (biz_type, biz_id, is_current)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: content_version';

```

### 4.5 社区（7 张）

```sql
-- [未执行草案] TDD §4: post → slx_post (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_post (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  author_id BIGINT,
  title VARCHAR(200),
  content MEDIUMTEXT,
  images_json JSON,
  category_code VARCHAR(32),
  topic_ids JSON,
  mention_user_ids JSON,
  location_json JSON,
  city_code VARCHAR(20),
  status VARCHAR(20),
  review_status VARCHAR(20),
  machine_score DECIMAL(5,2),
  machine_result_json JSON,
  like_count INT,
  comment_count INT,
  favorite_count INT,
  browse_count INT,
  is_featured TINYINT,
  published_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_author_id_create_time (author_id, create_time),
  KEY idx_review_status_create_time (review_status, create_time),
  KEY idx_city_code_published_at (city_code, published_at),
  KEY idx_is_featured (is_featured)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: post';

-- [未执行草案] TDD §4: comment → slx_comment (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_comment (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  post_id BIGINT,
  author_id BIGINT,
  parent_id BIGINT,
  reply_to_user_id BIGINT,
  content TEXT,
  images_json JSON,
  like_count INT,
  status VARCHAR(20),
  review_status VARCHAR(20),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_post_id_create_time (post_id, create_time),
  KEY idx_review_status (review_status),
  KEY idx_author_id (author_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: comment';

-- [未执行草案] TDD §4: discussion → slx_discussion (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_discussion (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  university_id BIGINT,
  author_id BIGINT,
  title VARCHAR(200),
  content MEDIUMTEXT,
  category_code VARCHAR(32),
  like_count INT,
  comment_count INT,
  status VARCHAR(20),
  review_status VARCHAR(20),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_university_id_create_time (university_id, create_time),
  KEY idx_review_status (review_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: discussion';

-- [未执行草案] TDD §4: report → slx_report (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_report (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  reporter_id BIGINT,
  target_type VARCHAR(20),
  target_id BIGINT,
  reason_code VARCHAR(32),
  description VARCHAR(500),
  evidence_files JSON,
  status VARCHAR(16),
  handler_id BIGINT,
  handle_remark VARCHAR(255),
  handled_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status_create_time (status, create_time),
  KEY idx_target_type_target_id (target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: report';

-- [未执行草案] TDD §4: appeal → slx_appeal (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_appeal (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  content_type VARCHAR(20),
  content_id BIGINT,
  appellant_id BIGINT,
  reason VARCHAR(500),
  status VARCHAR(16),
  reviewer_id BIGINT,
  review_remark VARCHAR(255),
  reviewed_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_content_type_content_id (content_type, content_id),
  KEY idx_status_create_time (status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: appeal';

-- [未执行草案] TDD §4: sensitive_word → slx_sensitive_word (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_sensitive_word (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  word VARCHAR(100),
  level VARCHAR(16),
  category VARCHAR(32),
  status VARCHAR(16),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_word (word),
  KEY idx_level_status (level, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: sensitive_word';

-- [未执行草案] TDD §4: post_review_log → slx_post_review_log (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_post_review_log (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  content_type VARCHAR(20),
  content_id BIGINT,
  stage VARCHAR(16),
  action VARCHAR(16),
  reason_code VARCHAR(32),
  remark VARCHAR(255),
  operator_id BIGINT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_content_type_content_id (content_type, content_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: post_review_log';

```

### 4.6 测试与智能（10 张）

```sql
-- [未执行草案] TDD §4: rate_rule_version → slx_rate_rule_version (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_rate_rule_version (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  version_no VARCHAR(20),
  status VARCHAR(16),
  config_json JSON,
  note VARCHAR(255),
  published_by BIGINT,
  published_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_version_no (version_no),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: rate_rule_version';

-- [未执行草案] TDD §4: rate_test_record → slx_rate_test_record (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_rate_test_record (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT,
  university_id BIGINT,
  project_stage VARCHAR(16),
  academic_type VARCHAR(20),
  academic_score DECIMAL(6,2),
  language_type VARCHAR(16),
  language_score DECIMAL(6,2),
  budget_code VARCHAR(20),
  academic_grade VARCHAR(4),
  language_level VARCHAR(4),
  match_category VARCHAR(16),
  rule_version_id BIGINT,
  report_json JSON,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id_create_time (user_id, create_time),
  KEY idx_rule_version_id (rule_version_id),
  KEY idx_university_id (university_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: rate_test_record';

-- [未执行草案] TDD §4: other_test → slx_other_test (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_other_test (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  code VARCHAR(32),
  name VARCHAR(100),
  description VARCHAR(255),
  status VARCHAR(16),
  sort INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: other_test';

-- [未执行草案] TDD §4: other_test_question → slx_other_test_question (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_other_test_question (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  test_id BIGINT,
  seq INT,
  title VARCHAR(500),
  options_json JSON,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_test_id_seq (test_id, seq)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: other_test_question';

-- [未执行草案] TDD §4: other_test_result_band → slx_other_test_result_band (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_other_test_result_band (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  test_id BIGINT,
  min_score DECIMAL(6,2),
  max_score DECIMAL(6,2),
  result_title VARCHAR(100),
  result_text_rich TEXT,
  advice_rich TEXT,
  sort INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_test_id (test_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: other_test_result_band';

-- [未执行草案] TDD §4: other_test_record → slx_other_test_record (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_other_test_record (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT,
  test_id BIGINT,
  answers_json JSON,
  score DECIMAL(6,2),
  result_band_id BIGINT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id_create_time (user_id, create_time),
  KEY idx_test_id (test_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: other_test_record';

-- [未执行草案] TDD §4: ai_config → slx_ai_config (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_ai_config (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  config_key VARCHAR(64),
  config_value JSON,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: ai_config';

-- [未执行草案] TDD §4: ai_session → slx_ai_session (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_ai_session (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT,
  title VARCHAR(200),
  message_count INT,
  total_chars INT,
  sensitive_hit_count INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id_update_time (user_id, update_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: ai_session';

-- [未执行草案] TDD §4: ai_message → slx_ai_message (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_ai_message (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  session_id BIGINT,
  role VARCHAR(16),
  content_masked TEXT,
  char_count INT,
  sensitive_hit TINYINT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_session_id_create_time (session_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: ai_message';

-- [未执行草案] TDD §4: ai_usage_daily → slx_ai_usage_daily (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_ai_usage_daily (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  stat_date DATE,
  scene VARCHAR(20),
  model VARCHAR(64),
  request_count INT,
  input_chars INT,
  output_chars INT,
  cost_amount DECIMAL(12,2),
  alert_sent TINYINT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_stat_date_scene_model (stat_date, scene, model),
  KEY idx_stat_date (stat_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: ai_usage_daily';

```

### 4.7 预约与线索（3 张）

```sql
-- [未执行草案] TDD §4: appointment_log → slx_appointment_log (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_appointment_log (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  appointment_id BIGINT,
  action VARCHAR(20),
  operator_type VARCHAR(16),
  operator_id BIGINT,
  remark VARCHAR(255),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_appointment_id (appointment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: appointment_log';

-- [未执行草案] TDD §4: lead → slx_lead (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_lead (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  name VARCHAR(50),
  phone_cipher VARBINARY(256),
  phone_mask VARCHAR(20),
  target_university VARCHAR(150),
  source VARCHAR(20),
  source_id BIGINT,
  remark VARCHAR(500),
  status VARCHAR(16),
  assignee_id BIGINT,
  contacted_at DATETIME(3),
  converted_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status_create_time (status, create_time),
  KEY idx_assignee_id (assignee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: lead';

-- [未执行草案] TDD §4: lead_follow → slx_lead_follow (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_lead_follow (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  lead_id BIGINT,
  operator_id BIGINT,
  content VARCHAR(500),
  next_follow_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_lead_id (lead_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: lead_follow';

```

### 4.8 交易与增长（13 张）

```sql
-- [未执行草案] TDD §4: goods → slx_goods (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_goods (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  name VARCHAR(200),
  tag_codes JSON,
  cover_file_id BIGINT,
  detail_rich MEDIUMTEXT,
  points_price INT,
  cash_price DECIMAL(10,2),
  virtual_goods TINYINT,
  delivery_type VARCHAR(16),
  delivery_payload TEXT,
  stock INT,
  sold_count INT,
  limit_per_user INT,
  status VARCHAR(16),
  publish_at DATETIME(3),
  sort_weight INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status_sort_weight (status, sort_weight),
  KEY idx_publish_at (publish_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: goods';

-- [未执行草案] TDD §4: order → slx_order (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_order (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  order_no VARCHAR(32),
  user_id BIGINT,
  goods_amount DECIMAL(12,2),
  freight_amount DECIMAL(12,2),
  coupon_discount DECIMAL(12,2),
  payable_amount DECIMAL(12,2),
  paid_amount DECIMAL(12,2),
  pay_channel VARCHAR(16),
  coupon_id BIGINT,
  points_amount INT,
  status VARCHAR(20),
  pay_expire_at DATETIME(3),
  paid_at DATETIME(3),
  delivered_at DATETIME(3),
  received_at DATETIME(3),
  reviewed_at DATETIME(3),
  completed_at DATETIME(3),
  cancel_reason VARCHAR(255),
  remark VARCHAR(500),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_user_id_create_time (user_id, create_time),
  KEY idx_status_pay_expire_at (status, pay_expire_at),
  KEY idx_status_delivered_at (status, delivered_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: order';

-- [未执行草案] TDD §4: order_item → slx_order_item (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_order_item (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  order_id BIGINT,
  goods_id BIGINT,
  goods_name VARCHAR(200),
  cover_file_id BIGINT,
  unit_price DECIMAL(10,2),
  points_price INT,
  quantity INT,
  amount DECIMAL(12,2),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_order_id (order_id),
  KEY idx_goods_id (goods_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: order_item';

-- [未执行草案] TDD §4: order_delivery → slx_order_delivery (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_order_delivery (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  order_id BIGINT,
  delivery_type VARCHAR(16),
  delivery_payload_snapshot TEXT,
  status VARCHAR(16),
  fail_reason VARCHAR(255),
  operator_type VARCHAR(16),
  operator_id BIGINT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: order_delivery';

-- [未执行草案] TDD §4: order_status_log → slx_order_status_log (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_order_status_log (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  order_id BIGINT,
  from_status VARCHAR(20),
  to_status VARCHAR(20),
  action VARCHAR(32),
  operator_type VARCHAR(16),
  operator_id BIGINT,
  remark VARCHAR(255),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: order_status_log';

-- [未执行草案] TDD §4: payment_record → slx_payment_record (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_payment_record (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  order_id BIGINT,
  channel VARCHAR(16),
  transaction_no VARCHAR(64),
  amount DECIMAL(12,2),
  points INT,
  status VARCHAR(16),
  paid_at DATETIME(3),
  raw_json JSON,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_channel_transaction_no (channel, transaction_no),
  KEY idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: payment_record';

-- [未执行草案] TDD §4: after_sale_ticket → slx_after_sale_ticket (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_after_sale_ticket (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  ticket_no VARCHAR(32),
  order_id BIGINT,
  type VARCHAR(32),
  description VARCHAR(500),
  status VARCHAR(16),
  handler_id BIGINT,
  result VARCHAR(500),
  closed_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_ticket_no (ticket_no),
  KEY idx_status (status),
  KEY idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: after_sale_ticket';

-- [未执行草案] TDD §4: coupon_template → slx_coupon_template (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_coupon_template (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  name VARCHAR(100),
  face_value DECIMAL(10,2),
  threshold DECIMAL(10,2),
  valid_type VARCHAR(16),
  valid_start DATETIME(3),
  valid_end DATETIME(3),
  valid_days INT,
  total_qty INT,
  issued_qty INT,
  per_user_limit INT,
  applicable_scope VARCHAR(16),
  applicable_ids JSON,
  acquire_channel VARCHAR(16),
  points_cost INT,
  status VARCHAR(16),
  start_at DATETIME(3),
  end_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status_start_at (status, start_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: coupon_template';

-- [未执行草案] TDD §4: coupon_instance → slx_coupon_instance (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_coupon_instance (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  template_id BIGINT,
  user_id BIGINT,
  status VARCHAR(16),
  valid_start DATETIME(3),
  valid_end DATETIME(3),
  used_order_id BIGINT,
  used_at DATETIME(3),
  source VARCHAR(20),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id_status (user_id, status),
  KEY idx_template_id (template_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: coupon_instance';

-- [未执行草案] TDD §4: points_ledger → slx_points_ledger (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_points_ledger (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT,
  change_type VARCHAR(16),
  change_amount INT,
  balance_after INT,
  biz_type VARCHAR(32),
  biz_id BIGINT,
  remark VARCHAR(255),
  operator_id BIGINT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id_create_time (user_id, create_time),
  KEY idx_biz_type_biz_id (biz_type, biz_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: points_ledger';

-- [未执行草案] TDD §4: points_adjustment → slx_points_adjustment (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_points_adjustment (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT,
  amount INT,
  reason VARCHAR(255),
  status VARCHAR(16),
  applicant_id BIGINT,
  approver_id BIGINT,
  approved_at DATETIME(3),
  reject_reason VARCHAR(255),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status_create_time (status, create_time),
  KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: points_adjustment';

-- [未执行草案] TDD §4: points_rule → slx_points_rule (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_points_rule (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  rule_type VARCHAR(16),
  rule_key VARCHAR(32),
  name VARCHAR(100),
  reward_points INT,
  daily_limit INT,
  config_json JSON,
  status VARCHAR(16),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_rule_type_rule_key (rule_type, rule_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: points_rule';

-- [未执行草案] TDD §4: user_task_progress → slx_user_task_progress (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_user_task_progress (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT,
  task_key VARCHAR(32),
  progress INT,
  completed TINYINT,
  rewarded_at DATETIME(3),
  stat_date DATE,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_id_task_key_stat_date (user_id, task_key, stat_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: user_task_progress';

```

### 4.9 财务（3 张）

```sql
-- [未执行草案] TDD §4: remittance_account → slx_remittance_account (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_remittance_account (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  payee_name VARCHAR(100),
  bank_name VARCHAR(100),
  bank_account_cipher VARBINARY(256),
  bank_account_mask VARCHAR(32),
  currency VARCHAR(10),
  remark_required VARCHAR(255),
  confirm_file_id BIGINT,
  confirmed_by BIGINT,
  confirmed_at DATETIME(3),
  is_default TINYINT,
  status VARCHAR(16),
  sort INT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status_sort (status, sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: remittance_account';

-- [未执行草案] TDD §4: remittance_record → slx_remittance_record (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_remittance_record (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT,
  amount DECIMAL(12,2),
  currency VARCHAR(10),
  remit_time DATETIME,
  proof_file_id BIGINT,
  status VARCHAR(20),
  reject_reason VARCHAR(255),
  recheck_required TINYINT,
  first_reviewer_id BIGINT,
  first_reviewed_at DATETIME(3),
  reviewer_id BIGINT,
  reviewed_at DATETIME(3),
  review_round INT,
  sla_due_at DATETIME,
  submitted_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status_submitted_at (status, submitted_at),
  KEY idx_user_id_create_time (user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: remittance_record';

-- [未执行草案] TDD §4: remittance_review_log → slx_remittance_review_log (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_remittance_review_log (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  record_id BIGINT,
  action VARCHAR(20),
  remark VARCHAR(255),
  operator_id BIGINT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_record_id (record_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: remittance_review_log';

```

### 4.10 消息与配置（9 张）

```sql
-- [未执行草案] TDD §4: message_template → slx_message_template (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_message_template (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  code VARCHAR(50),
  category VARCHAR(20),
  title_tpl VARCHAR(200),
  sub_title_tpl VARCHAR(200),
  content_tpl TEXT,
  variables_json JSON,
  channels JSON,
  status VARCHAR(16),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_code (code),
  KEY idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: message_template';

-- [未执行草案] TDD §4: message_record → slx_message_record (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_message_record (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT,
  template_code VARCHAR(50),
  category VARCHAR(20),
  title VARCHAR(200),
  sub_title VARCHAR(200),
  content TEXT,
  biz_type VARCHAR(32),
  biz_id BIGINT,
  is_read TINYINT,
  read_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id_create_time (user_id, create_time),
  KEY idx_biz_type_biz_id (biz_type, biz_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: message_record';

-- [未执行草案] TDD §4: push_task → slx_push_task (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_push_task (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  title VARCHAR(200),
  content TEXT,
  target_type VARCHAR(16),
  target_json JSON,
  link_type VARCHAR(20),
  link_value VARCHAR(255),
  schedule_at DATETIME(3),
  status VARCHAR(16),
  sent_count INT,
  failed_count INT,
  sent_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status_schedule_at (status, schedule_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: push_task';

-- [未执行草案] TDD §4: push_send_log → slx_push_send_log (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_push_send_log (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  task_id BIGINT,
  user_id BIGINT,
  status VARCHAR(16),
  error_msg VARCHAR(255),
  sent_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_task_id (task_id),
  KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: push_send_log';

-- [未执行草案] TDD §4: customer_service_config → slx_customer_service_config (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_customer_service_config (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  channel VARCHAR(20),
  entry_url VARCHAR(255),
  qr_file_id BIGINT,
  phone VARCHAR(30),
  work_hours VARCHAR(100),
  status VARCHAR(16),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: customer_service_config';

-- [未执行草案] TDD §4: agreement → slx_agreement (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_agreement (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  type VARCHAR(20),
  version VARCHAR(20),
  content_rich MEDIUMTEXT,
  effective_at DATETIME(3),
  status VARCHAR(16),
  published_by BIGINT,
  published_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_type_version (type, version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: agreement';

-- [未执行草案] TDD §4: app_config_version → slx_app_config_version (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_app_config_version (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  config_type VARCHAR(20),
  identity_scope VARCHAR(20),
  version_no INT,
  status VARCHAR(16),
  config_json JSON,
  change_summary VARCHAR(500),
  effective_at DATETIME(3),
  published_by BIGINT,
  published_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_config_type_identity_scope_version_no (config_type, identity_scope, version_no),
  KEY idx_config_type_identity_scope_status (config_type, identity_scope, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: app_config_version';

-- [未执行草案] TDD §4: feature_switch → slx_feature_switch (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_feature_switch (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  switch_key VARCHAR(50),
  name VARCHAR(100),
  enabled TINYINT,
  identity_scope JSON,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_switch_key (switch_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: feature_switch';

-- [未执行草案] TDD §4: outbox_event → slx_outbox_event (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_outbox_event (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  event_type VARCHAR(64),
  aggregate_type VARCHAR(32),
  aggregate_id BIGINT,
  payload_json JSON,
  status VARCHAR(16),
  retry_count INT,
  sent_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status_create_time (status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: outbox_event';

```

### 4.11 数据（2 张）

```sql
-- [未执行草案] TDD §4: metric_def → slx_metric_def (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_metric_def (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  metric_key VARCHAR(64),
  name VARCHAR(100),
  formula VARCHAR(500),
  source_tables VARCHAR(255),
  granularity VARCHAR(20),
  owner VARCHAR(50),
  version VARCHAR(20),
  confirmed_by BIGINT,
  confirmed_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_metric_key_version (metric_key, version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: metric_def';

-- [未执行草案] TDD §4: metric_daily → slx_metric_daily (NEW_SLX)
CREATE TABLE IF NOT EXISTS slx_metric_daily (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  metric_key VARCHAR(64),
  stat_date DATE,
  dim_hash CHAR(64),
  dimension_json JSON,
  value DECIMAL(18,4),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_metric_key_stat_date_dim_hash (metric_key, stat_date, dim_hash)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='TDD: metric_daily';

```

## 5. REUSE_TEMPLATE_EXTEND：6 张 ALTER TABLE 草案

> 以下是 **待评审的扩列/改列草案**，都不在当前 SQL、也未执行。共同约定：沿用模板表已有主键（不改名）、已有 `tenant_id`、模板列长度和语义优先；模板已承接的 TDD 字段不重复建列（映射见每小节）。所有新增列都先可空（`NULL`），回填后再评审 NOT NULL。

### 5.1 sys_admin_user → sys_user

TDD `sys_admin_user` 字段（13）：id, username, real_name, phone_cipher, phone_mask, email, password_hash, status, mfa_enabled, session_version, last_login_at, created_at, updated_at。

| TDD 字段 | 承接 |
|---|---|
| id / username / real_name / email / password_hash / status / last_login_at / created_at / updated_at | 模板既有：`user_id` / `user_name` / `nick_name` / `email` / `password` / `status` / `login_date` / `create_time` / `update_time`；`status` 用模板 char(1) 经 VO 还原 TDD 枚举 |
| phone_cipher、phone_mask、mfa_enabled、session_version | **新增**（mapping note 的扩列） |
| phone_hash | **新增**（DATA-001 §4.1 明示的 D-09 建议列，TDD 原文缺；待评审） |
| 索引 | `UNIQUE(username)`→`UNIQUE(user_name)`；`KEY(status)`→`KEY(status)`（模板还没有这两个索引，均待评审） |

```sql
-- [未执行草案] REUSE_TEMPLATE_EXTEND: sys_admin_user -> sys_user
ALTER TABLE sys_user
  ADD COLUMN phone_cipher VARBINARY(256) NULL COMMENT 'TDD sys_admin_user.phone_cipher',
  ADD COLUMN phone_hash CHAR(64) NULL COMMENT 'DATA-001 §4.1 建议的 D-09 HMAC 列（TDD 缺，待评审）',
  ADD COLUMN phone_mask VARCHAR(20) NULL COMMENT 'TDD sys_admin_user.phone_mask',
  ADD COLUMN mfa_enabled TINYINT NULL COMMENT 'TDD sys_admin_user.mfa_enabled',
  ADD COLUMN session_version INT NULL COMMENT 'TDD sys_admin_user.session_version',
  ADD UNIQUE KEY uk_sys_user_user_name (user_name),
  ADD KEY idx_sys_user_status (status);
```

**未写**：模板 `user_name VARCHAR(30)`/`nick_name VARCHAR(30)`/`email VARCHAR(50)` 小于 TDD 的 `VARCHAR(50)`/`VARCHAR(50)`/`VARCHAR(100)`，是否 `MODIFY` 扩长待评审；`phonenumber` 明文列停写（D-09）但本稿不删模板列。

### 5.2 sys_operation_log → sys_oper_log

TDD 的 20 字段需逐一有落点；模板已承接 `oper_id`(id)、`oper_name`(operator_name)、`request_method`、`oper_url`(request_path)、`oper_ip`(ip)、`error_msg`、`status`(result: 0 正常/1 异常)、`oper_time`(created_at)。mapping note 指定的新增 9 列为 `operator_id、biz_type、biz_id、permission_code、request_id、before_json、after_json、diff_json、duration_ms`。

TDD 还有 3 个字段在模板无直接列，本草案按「逐字段闭合」另提议新增：`module`、`action`、`user_agent`（其中 `module` 若评审同意可改用模板 `title`，`action` 可改走 `business_type` 的编码适配；本稿不擅自用这两列代替 TDD 原字段名）。

```sql
-- [未执行草案] REUSE_TEMPLATE_EXTEND: sys_operation_log -> sys_oper_log
ALTER TABLE sys_oper_log
  ADD COLUMN operator_id BIGINT NULL COMMENT 'TDD sys_operation_log.operator_id',
  ADD COLUMN module VARCHAR(50) NULL COMMENT 'TDD sys_operation_log.module（草案推断）',
  ADD COLUMN action VARCHAR(20) NULL COMMENT 'TDD sys_operation_log.action（草案推断）',
  ADD COLUMN biz_type VARCHAR(50) NULL COMMENT 'TDD sys_operation_log.biz_type（草案推断）',
  ADD COLUMN biz_id BIGINT NULL COMMENT 'TDD sys_operation_log.biz_id',
  ADD COLUMN permission_code VARCHAR(80) NULL COMMENT 'TDD sys_operation_log.permission_code（草案推断）',
  ADD COLUMN request_id VARCHAR(64) NULL COMMENT 'TDD sys_operation_log.request_id',
  ADD COLUMN before_json JSON NULL COMMENT 'TDD sys_operation_log.before_json（脱敏后）',
  ADD COLUMN after_json JSON NULL COMMENT 'TDD sys_operation_log.after_json（脱敏后）',
  ADD COLUMN diff_json JSON NULL COMMENT 'TDD sys_operation_log.diff_json（脱敏后）',
  ADD COLUMN user_agent VARCHAR(255) NULL COMMENT 'TDD sys_operation_log.user_agent',
  ADD COLUMN duration_ms INT NULL COMMENT 'TDD sys_operation_log.duration_ms',
  ADD KEY idx_sys_oper_log_bt_bi (biz_type, biz_id),
  ADD KEY idx_sys_oper_log_oi_ot (operator_id, oper_time);
-- TDD KEY(created_at) 已由模板既有 idx_sys_oper_log_ot (oper_time) 承接，不重复加索引
```

> 仅追加，不删改模板列；不提供 UPDATE/DELETE（≥18 个月、只 INSERT/SELECT 的审计约定见 DATA-001 §6.2）。JSON 写入前必须脱敏。

### 5.3 sys_login_log → sys_logininfor

| TDD 字段 | 承接 |
|---|---|
| id / username / ip / fail_reason / created_at | 模板 `info_id` / `user_name` / `ipaddr` / `msg` / `login_time` |
| user_agent | 模板 `browser` + `os` 两列承接（mapping note） |
| result | 模板 `status` char(1)：0 成功 / 1 失败（mapping note） |
| user_id | **新增**（mapping note），并补 TDD `KEY(username, created_at)` → `(user_name, login_time)` |

```sql
-- [未执行草案] REUSE_TEMPLATE_EXTEND: sys_login_log -> sys_logininfor
ALTER TABLE sys_logininfor
  ADD COLUMN user_id BIGINT NULL COMMENT 'TDD sys_login_log.user_id',
  ADD KEY idx_sys_logininfor_un_lt (user_name, login_time);
```

### 5.4 sys_dict → sys_dict_type

TDD `sys_dict`：id, code, name, status, created_at, updated_at。模板承接 `dict_id`(id)、`dict_type`(code)、`dict_name`(name)、`create_time`、`update_time`；**新增 `status VARCHAR(16)`**（mapping note）。模板已有 `UNIQUE(tenant_id, dict_type)`，按 mapping note「字典唯一性按租户校验」沿用，不再另加全局 UNIQUE(code)（D-04 待评审）。

```sql
-- [未执行草案] REUSE_TEMPLATE_EXTEND: sys_dict -> sys_dict_type
ALTER TABLE sys_dict_type
  ADD COLUMN status VARCHAR(16) NULL COMMENT 'TDD sys_dict.status（草案推断）';
```

`ext_json` 不在 TDD `sys_dict` 字段中、mapping note 也未列，本稿不加；只给 `sys_dict_item` 加 `ext_json`（见 5.5）。

### 5.5 sys_dict_item → sys_dict_data

| TDD 字段 | 承接 |
|---|---|
| id / dict_id / item_key / item_value / sort | 模板 `dict_code` / `dict_type` / `dict_value` / `dict_label` / `dict_sort` |
| status、ext_json | **新增**（mapping note） |
| UNIQUE(dict_id, item_key) | 新增 `UNIQUE KEY uk_sys_dict_data_dv (dict_type, dict_value)` 对等（mapping note；执行前需查既有重复数据） |

```sql
-- [未执行草案] REUSE_TEMPLATE_EXTEND: sys_dict_item -> sys_dict_data
ALTER TABLE sys_dict_data
  ADD COLUMN status VARCHAR(16) NULL COMMENT 'TDD sys_dict_item.status（草案推断）',
  ADD COLUMN ext_json JSON NULL COMMENT 'TDD sys_dict_item.ext_json',
  ADD UNIQUE KEY uk_sys_dict_data_dv (dict_type, dict_value);
```

### 5.6 sys_config → sys_config

TDD `sys_config`：id, config_key, config_value JSON, description, updated_by, updated_at。模板承接 `config_id`(id)、`config_key`、`remark`(description)、`update_by`、`update_time`；`config_value` 模板为 `VARCHAR(500)`，TDD 为 JSON → 草案按 mapping note 建议 `MODIFY` 为 `JSON`，**必须评审后才可执行**，历史值必须先校验/清洗为合法 JSON。TDD `UNIQUE(config_key)` 模板没有，本稿按字面补 `UNIQUE KEY uk_sys_config_config_key (config_key)`（也需先查重复）。

```sql
-- [未执行草案] REUSE_TEMPLATE_EXTEND: sys_config -> sys_config
-- 注意：config_value 从 varchar(500) 改 JSON 属旧数据可能失败/丢失的改列，必须单独评审、预检、备份。
ALTER TABLE sys_config
  MODIFY COLUMN config_value JSON NULL COMMENT 'TDD sys_config.config_value（JSON；待评审扩列）',
  ADD UNIQUE KEY uk_sys_config_config_key (config_key);
```

## 6. 语法验证（临时空库；不涉及 shanliuxue_admin）

**结论**：84 条 `CREATE TABLE` 在本机隔离的 MySQL 8.0.46 临时空库全部成功；6 个 ALTER 中 5 个直接成功，`sys_config.config_value` 的 `MODIFY ... JSON` 在模板既有数据上失败（ERROR 3140，数据转换失败，不是语法错误），清空该临时表后语法通过。**这仅证明草案 SQL 语法/结构可建表，不证明可以整包原地执行**。

### 6.1 环境与步骤

- 环境：macOS 本机单独 `mysqld` 8.0.46，`--datadir=/tmp/ddl_work/mysql_data`、`--socket=/tmp/ddl_work/mysql.sock`、`--skip-networking`（**未用** 3306 的 `shanliuxue_admin` 实例）；`root` 空密码仅本地 socket。
- 临时库 `slx_ddl_verify_tmp`：`CREATE DATABASE ... CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci`；用完 `DROP DATABASE slx_ddl_verify_tmp` 并关停该 mysqld。**没有连接/修改 `shanliuxue_admin`、`sdgy-plus`，没有改 base/full SQL。**
- 从本文 §4 的 10 个 sql 块用正则抽出 84 条 `CREATE TABLE...;`（确认 84/84），用 `mysql ... slx_ddl_verify_tmp < ...` 连续执行，exit 0。
- 在同一临时库导入 `shanliuxue-admin/backend/script/sql/base/ry_vue_5.X.sql`（base 模板结构 + 种子数据），再执行本文 §5 抽出的 6 个 ALTER block。

### 6.2 结果

| 检查 | 结果 |
|---|---|
| 84 CREATE | exit 0、0 条错误；临时库中 `slx_*` 84 张（`information_schema.tables`；导入 base 后还含 DDL-001 的 `slx_appointment`） |
| 列 | `information_schema.columns` 对 84 张 NEW_SLX = **1327** 列，与 §4.1 合计一致；逐表列名、类型与 TDD §4 + 推断规则生成期望逐项比较 **0 差异**（`slx_league_university.league_id`/`university_id` 是复合 PK 列，MySQL 自动为 NOT NULL，属主键语义） |
| 索引 | `information_schema.statistics` 中非 PRIMARY 索引 distinct `(table_name,index_name)` = **138**（与 29 UNIQUE + 109 KEY 预期一致）；无索引名冲突；索引列名同比映射（created_at→create_time 等） |
| 引擎/字符集 | 84/84 `InnoDB`，`utf8mb4_0900_ai_ci` |
| 6 ALTER | §5.1–§5.5 的 5 个 block 成功（sys_user 5 列；sys_oper_log 12 列；sys_logininfor 1 列；sys_dict_type 1 列；sys_dict_data 2 列） |
| sys_config ALTER | **失败（数据非语法）**：`ERROR 3140 (22032) Invalid JSON text: "Invalid value." at position 0 in value for column '#sql-...config_value'`；base 种子 `sys_config` 17 行，`json_valid(config_value)=0` 的 3 行为 `skin-blue` / `123456` / `theme-dark`。在**临时库** `TRUNCATE TABLE sys_config` 后重试：exit 0，`config_value` 变为 `json NULL`，并新增 `uk_sys_config_config_key`。→ 语法可执行，但**必须先评审并清洗旧数据**（或改 TEXT 方案）；不能在现有数据上原样执行。 |
| 清理 | 已 `DROP DATABASE slx_ddl_verify_tmp`；隔离 mysqld 已 shutdown |

**没有验证**：在 `shanliuxue_admin` 或真实快照上的迁移、回滚、数据清洗影响、权限种子；也没有验证逐表 84 个 `IF NOT EXISTS` 重跑（非目标）。以上临时库结果只是文档级 syntax dry-run 证据，**不是 GAP-001-08 关闭或验收证据**。

## 7. 不确定项与待评审点

1. **类型推断未评审**：99 个字段名 / 217 处按 §3 规则推断（另有 163 处由 TDD §4.1 约定补齐）；均需架构/数据评审，不能当作正式数据字典。
2. **可空性未定**：TDD §4 未给 NOT NULL；本稿除主键与 tenant_id 外全可空，且未给业务默认值。
3. **tenant_id 是否进唯一键前缀未定**：D-04 / CLAR-007 / CLAR-011 未决；本稿保留 TDD 原唯一键，不把 tenant_id 加进 UNIQUE。
4. **del_flag 未加**：TDD §4.1 只有原则没逐表清单，本稿不臆造；若评审确定可逻辑删除对象（草稿类），再逐表加 `del_flag CHAR(1) DEFAULT '0'`。
5. **排序规则冲突**：TDD §4.1 为 `utf8mb4_0900_ai_ci`，DDL-001 已执行的 `slx_appointment` 用 `utf8mb4_general_ci`；本稿按 TDD 写 0900，需 CR 统一（或统一改 general_ci）。
6. **D-09 缺列未补**：除 mapping 明示的 `sys_user.phone_hash` 外，`lead.phone_hash`、`student_certification.id_no_hash`、`teacher_certification.id_no_hash`、`remittance_account.bank_account_hash` 等 TDD 缺失列未写入（见 DATA-001 §6.1/Q-03）；需评审后补。
7. **6 张 EXTEND 扩列均未评审**：模板列名/语义映射、`status`/`ext_json` 等新增列，及 5.2 额外提议的 `module`/`action`/`user_agent`（DATA-001 §4.1 未逐项列出）需架构确认；若不同意扩列，应改选新建 `slx_*` 表重新评审。
8. **EXTEND 模板列长度/类型缺口未改**：`sys_user.user_name` 30 vs TDD 50、`nick_name` 30 vs 50、`email` 50 vs 100；`sys_user.status` char(1) vs TDD VARCHAR(16)；`sys_logininfor.status` char(1) vs TDD result TINYINT 等，本稿用 VO 适配/保持模板类型，是否 `MODIFY` 待评审。
9. **sys_config.config_value 改 JSON 有旧数据风险**：需先检查/清洗（模板默认 '' 不是合法 JSON），并评审是否改 TEXT 代替；`UNIQUE(config_key)` 也需先查重。§6.2 已在临时库复现：base 种子 17 行中 3 行非法 JSON（ERROR 3140），清空后才通过。
10. **EXTEND 新 UNIQUE 需先查重**：`sys_user.user_name`、`sys_config.config_key`、`sys_dict_data(dict_type, dict_value)` 模板当前没有这些唯一索引；历史数据是否有重复、能否加唯一约束要先预检。
11. **索引命名与数据库外键**：本稿 `uk_*`/`idx_*` 名按列名自动生成（仅草案，可在评审时统一改名）；不加 DB 外键，沿用模板「逻辑关联 + 索引」。
12. **TDD 枚举/默认值未写**：本稿只转字段/索引，没有写 enum CHECK、状态默认值或 JSON CHECK（TDD §4 未给），由 API/业务层与后续种子处理。
13. **`sys_dict` 是否要 ext_json**：DATA-001 §4.1 的概述提到 ext_json，但 TDD §4 的 `sys_dict` 无该字段、mapping note 仅列 status；本稿只在 `sys_dict_item` 加 ext_json，待 CR 对齐。

## 8. 后续落库建议（未执行）

1. 先走 CR 评审（CR-REG-001 格式）并关闭 CLAR-007/011/017 相关未决；确认本稿 §7 的不确定项及 6 张 EXTEND 的扩列。
2. 评审通过后**分表/分批**将确认的块同步追加到 `base/ry_vue_5.X.sql` 与 `full/ry_vue_5.X.sql`（D-07：不用 Flyway）；seed/菜单/字典同步，base 与 full 同内容，业务演示数据只进 full。
3. 先在**新建的临时空库**做 dry-run，再按 DBA 变更单在维护窗口执行；执行前记录备份/校验值，执行后记录 exit code 与表数（详见 DATA-001 §7）。
4. 验证：85 张 `slx_*` 全存在（含 DDL-001 的 `slx_appointment`）；95 个映射目标存在；模板表未减；索引/字段与 TDD 一致；回滚脚本可用。
5. 在此之前，GAP-001-08 不能宣称关闭，本文件不是验收证据。

## 9. 引用

- [DATA-001.md](DATA-001.md)（1.0.0 冻结，数据字典入口、§4–§8 未决项）
- [DATA-001-mapping.csv](DATA-001-mapping.csv)（95 行映射，physical_table 唯一真源）
- [DATA-001-DDL-001.md](DATA-001-DDL-001.md)（已执行：`slx_appointment`、`sys_role`）
- TDD V1.1《闪留学运营管理端技术方案与开发规格》§4.1–§4.13（字段/索引/枚举）
- `shanliuxue-admin/backend/script/sql/base|full/ry_vue_5.X.sql`（只读模板事实，未修改）
