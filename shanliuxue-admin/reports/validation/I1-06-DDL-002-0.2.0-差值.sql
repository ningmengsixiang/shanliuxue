-- =====================================================================
-- I1-06 DDL-002 0.2.0 差值：84 张 NEW_SLX + 8 张 slx_app_* + RF-03 枚举种子
-- 依据：DATA-001-DDL-002 0.2.0（R-01..R-13/F-01/F-02）、DATA-001 1.2.0、
--       DDL-REVIEW-001、ENUM-001（RF-03）、B3 数据侧（用户 2026-12-23 批准）。
-- 目标：MySQL 8.0；可重复执行（CREATE IF NOT EXISTS / information_schema 守卫 /
--       NOT EXISTS 种子），二次执行应为 no-op。
-- 不含：sys_user（I1-04/PR#36）、sys_oper_log（I1-05/PR#41）的扩列与索引，
--       这两张表由对应 PR 落库；sys_menu/sys_role/sys_role_menu 由 RBAC 负责。
-- 执行：/opt/homebrew/opt/mysql@8.0/bin/mysql -h127.0.0.1 -uroot -proot ^
--        --default-character-set=utf8mb4 shanliuxue_admin < 本文件
-- =====================================================================


-- ---------------------------------------------------------------------
-- R-10 执行前查重（三条；sys_user/sys_dict_data 已由 I1-04/I1-03 落库，
-- 此处保留完整预检；任一返回非 0 行必须停止，不得自动删改数据）。
-- ---------------------------------------------------------------------
SELECT tenant_id, user_name, COUNT(*) AS c
  FROM sys_user GROUP BY tenant_id, user_name HAVING c > 1;
SELECT tenant_id, config_key, COUNT(*) AS c
  FROM sys_config GROUP BY tenant_id, config_key HAVING c > 1;
SELECT tenant_id, dict_type, dict_value, COUNT(*) AS c
  FROM sys_dict_data GROUP BY tenant_id, dict_type, dict_value HAVING c > 1;


-- ---------------------------------------------------------------------
-- 一、84 张 NEW_SLX（DDL-002 0.2.0；R-03 tenant 前缀唯一键、R-05 general_ci、R-06 四个 HMAC 列）
-- ---------------------------------------------------------------------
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: sys_sensitive_access_log';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: sys_export_task';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: sys_approval';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: sys_file';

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
  UNIQUE KEY uk_phone_hash (tenant_id, phone_hash),
  KEY idx_identity (identity),
  KEY idx_status (status),
  KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: app_user';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: user_status_log';

CREATE TABLE IF NOT EXISTS slx_student_certification (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT,
  real_name VARCHAR(50),
  id_no_cipher VARBINARY(256),
  id_no_mask VARCHAR(24),
  id_no_hash CHAR(64) NULL COMMENT 'D-09 HMAC 检索列（DDL-REVIEW-001 R-06）',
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
  KEY idx_status_create_time (status, create_time),
  KEY idx_id_no_hash (id_no_hash)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: student_certification';

CREATE TABLE IF NOT EXISTS slx_teacher_certification (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT,
  status VARCHAR(16),
  real_name VARCHAR(50),
  id_no_cipher VARBINARY(256),
  id_no_mask VARCHAR(24),
  id_no_hash CHAR(64) NULL COMMENT 'D-09 HMAC 检索列（DDL-REVIEW-001 R-06）',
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
  KEY idx_status_create_time (status, create_time),
  KEY idx_id_no_hash (id_no_hash)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: teacher_certification';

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
  response_rate DECIMAL(5 ,2),
  avg_response_seconds INT,
  certified_at DATETIME(3),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_id (tenant_id, user_id),
  KEY idx_city (city)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: teacher_profile';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: teacher_profile_change';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: offer_wall_item';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: content_source';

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
  UNIQUE KEY uk_country_code_en_name (tenant_id, country_code, en_name),
  KEY idx_status_country_code (status, country_code),
  KEY idx_cn_name (cn_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: university';

CREATE TABLE IF NOT EXISTS slx_university_admission_profile (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  university_id BIGINT,
  stage VARCHAR(16),
  intro_rich MEDIUMTEXT,
  admission_rate_min DECIMAL(5 ,2),
  admission_rate_max DECIMAL(5 ,2),
  deadline_text VARCHAR(255),
  term_text VARCHAR(255),
  total_cost_min_usd DECIMAL(10 ,2),
  total_cost_max_usd DECIMAL(10 ,2),
  application_fee_usd DECIMAL(10 ,2),
  tuition_min_usd DECIMAL(10 ,2),
  tuition_max_usd DECIMAL(10 ,2),
  accommodation_min_usd DECIMAL(10 ,2),
  accommodation_max_usd DECIMAL(10 ,2),
  living_min_usd DECIMAL(10 ,2),
  living_max_usd DECIMAL(10 ,2),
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
  UNIQUE KEY uk_university_id_stage (tenant_id, university_id, stage)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: university_admission_profile';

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
  UNIQUE KEY uk_university_id_source_scope_year (tenant_id, university_id, source, scope, year),
  KEY idx_source_year_rank_no (source, year, rank_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: university_ranking';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: university_media';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: faculty';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: faculty_major';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: university_program';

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
  UNIQUE KEY uk_name (tenant_id, name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: league';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: league_university';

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
  UNIQUE KEY uk_en_name (tenant_id, en_name),
  KEY idx_category_code (category_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: major';

CREATE TABLE IF NOT EXISTS slx_major_career (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  major_id BIGINT,
  job_name VARCHAR(100),
  job_en_name VARCHAR(150),
  avg_salary_usd DECIMAL(10 ,2),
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: major_career';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: ranking_board';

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
  UNIQUE KEY uk_board_id_rank_no (tenant_id, board_id, rank_no),
  KEY idx_board_id (board_id),
  KEY idx_university_id (university_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: ranking_board_item';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: global_case';

CREATE TABLE IF NOT EXISTS slx_enrollment_project (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  name VARCHAR(200),
  university_id BIGINT,
  institution_id BIGINT,
  major_tags JSON,
  duration VARCHAR(50),
  tuition_text VARCHAR(100),
  admission_rate_min DECIMAL(5 ,2),
  admission_rate_max DECIMAL(5 ,2),
  deadline_text VARCHAR(255),
  term_text VARCHAR(255),
  intro_rich MEDIUMTEXT,
  total_cost_min_usd DECIMAL(10 ,2),
  total_cost_max_usd DECIMAL(10 ,2),
  application_fee_usd DECIMAL(10 ,2),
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: enrollment_project';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: institution';

CREATE TABLE IF NOT EXISTS slx_credit_project (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  name VARCHAR(200),
  university_id BIGINT,
  nature VARCHAR(16),
  service_fee_cny DECIMAL(10 ,2),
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: credit_project';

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
  UNIQUE KEY uk_code (tenant_id, code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: credit_intro_page';

CREATE TABLE IF NOT EXISTS slx_service_plan (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  name VARCHAR(200),
  country_code VARCHAR(10),
  apply_stage VARCHAR(20),
  target_audience VARCHAR(255),
  included_services JSON,
  price_min DECIMAL(10 ,2),
  price_max DECIMAL(10 ,2),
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: service_plan';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: lecture';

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
  UNIQUE KEY uk_name (tenant_id, name),
  KEY idx_status_sort (status, sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: topic';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: hot_search';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: ugc_hot_spot';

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
  UNIQUE KEY uk_university_id (tenant_id, university_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: rate_hot_university';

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
  UNIQUE KEY uk_biz_type_biz_id_version_no (tenant_id, biz_type, biz_id, version_no),
  KEY idx_biz_type_biz_id_is_current (biz_type, biz_id, is_current)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: content_version';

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
  machine_score DECIMAL(5 ,2),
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: post';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: comment';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: discussion';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: report';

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
  UNIQUE KEY uk_content_type_content_id (tenant_id, content_type, content_id),
  KEY idx_status_create_time (status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: appeal';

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
  UNIQUE KEY uk_word (tenant_id, word),
  KEY idx_level_status (level, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: sensitive_word';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: post_review_log';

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
  UNIQUE KEY uk_version_no (tenant_id, version_no),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: rate_rule_version';

CREATE TABLE IF NOT EXISTS slx_rate_test_record (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT,
  university_id BIGINT,
  project_stage VARCHAR(16),
  academic_type VARCHAR(20),
  academic_score DECIMAL(6 ,2),
  language_type VARCHAR(16),
  language_score DECIMAL(6 ,2),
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: rate_test_record';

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
  UNIQUE KEY uk_code (tenant_id, code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: other_test';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: other_test_question';

CREATE TABLE IF NOT EXISTS slx_other_test_result_band (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  test_id BIGINT,
  min_score DECIMAL(6 ,2),
  max_score DECIMAL(6 ,2),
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: other_test_result_band';

CREATE TABLE IF NOT EXISTS slx_other_test_record (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT,
  test_id BIGINT,
  answers_json JSON,
  score DECIMAL(6 ,2),
  result_band_id BIGINT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id_create_time (user_id, create_time),
  KEY idx_test_id (test_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: other_test_record';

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
  UNIQUE KEY uk_config_key (tenant_id, config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: ai_config';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: ai_session';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: ai_message';

CREATE TABLE IF NOT EXISTS slx_ai_usage_daily (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  stat_date DATE,
  scene VARCHAR(20),
  model VARCHAR(64),
  request_count INT,
  input_chars INT,
  output_chars INT,
  cost_amount DECIMAL(12 ,2),
  alert_sent TINYINT,
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_stat_date_scene_model (tenant_id, stat_date, scene, model),
  KEY idx_stat_date (stat_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: ai_usage_daily';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: appointment_log';

CREATE TABLE IF NOT EXISTS slx_lead (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  name VARCHAR(50),
  phone_cipher VARBINARY(256),
  phone_mask VARCHAR(20),
  phone_hash CHAR(64) NULL COMMENT 'D-09 HMAC 检索列（DDL-REVIEW-001 R-06）',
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
  KEY idx_assignee_id (assignee_id),
  KEY idx_phone_hash (phone_hash)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: lead';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: lead_follow';

CREATE TABLE IF NOT EXISTS slx_goods (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  name VARCHAR(200),
  tag_codes JSON,
  cover_file_id BIGINT,
  detail_rich MEDIUMTEXT,
  points_price INT,
  cash_price DECIMAL(10 ,2),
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: goods';

CREATE TABLE IF NOT EXISTS slx_order (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  order_no VARCHAR(32),
  user_id BIGINT,
  goods_amount DECIMAL(12 ,2),
  freight_amount DECIMAL(12 ,2),
  coupon_discount DECIMAL(12 ,2),
  payable_amount DECIMAL(12 ,2),
  paid_amount DECIMAL(12 ,2),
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
  UNIQUE KEY uk_order_no (tenant_id, order_no),
  KEY idx_user_id_create_time (user_id, create_time),
  KEY idx_status_pay_expire_at (status, pay_expire_at),
  KEY idx_status_delivered_at (status, delivered_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: order';

CREATE TABLE IF NOT EXISTS slx_order_item (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  order_id BIGINT,
  goods_id BIGINT,
  goods_name VARCHAR(200),
  cover_file_id BIGINT,
  unit_price DECIMAL(10 ,2),
  points_price INT,
  quantity INT,
  amount DECIMAL(12 ,2),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_order_id (order_id),
  KEY idx_goods_id (goods_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: order_item';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: order_delivery';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: order_status_log';

CREATE TABLE IF NOT EXISTS slx_payment_record (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  order_id BIGINT,
  channel VARCHAR(16),
  transaction_no VARCHAR(64),
  amount DECIMAL(12 ,2),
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
  UNIQUE KEY uk_channel_transaction_no (tenant_id, channel, transaction_no),
  KEY idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: payment_record';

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
  UNIQUE KEY uk_ticket_no (tenant_id, ticket_no),
  KEY idx_status (status),
  KEY idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: after_sale_ticket';

CREATE TABLE IF NOT EXISTS slx_coupon_template (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  name VARCHAR(100),
  face_value DECIMAL(10 ,2),
  threshold DECIMAL(10 ,2),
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: coupon_template';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: coupon_instance';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: points_ledger';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: points_adjustment';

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
  UNIQUE KEY uk_rule_type_rule_key (tenant_id, rule_type, rule_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: points_rule';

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
  UNIQUE KEY uk_user_id_task_key_stat_date (tenant_id, user_id, task_key, stat_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: user_task_progress';

CREATE TABLE IF NOT EXISTS slx_remittance_account (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  payee_name VARCHAR(100),
  bank_name VARCHAR(100),
  bank_account_cipher VARBINARY(256),
  bank_account_mask VARCHAR(32),
  bank_account_hash CHAR(64) NULL COMMENT 'D-09 HMAC 检索列（DDL-REVIEW-001 R-06）',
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
  KEY idx_status_sort (status, sort),
  KEY idx_bank_account_hash (bank_account_hash)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: remittance_account';

CREATE TABLE IF NOT EXISTS slx_remittance_record (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT,
  amount DECIMAL(12 ,2),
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: remittance_record';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: remittance_review_log';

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
  UNIQUE KEY uk_code (tenant_id, code),
  KEY idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: message_template';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: message_record';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: push_task';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: push_send_log';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: customer_service_config';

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
  UNIQUE KEY uk_type_version (tenant_id, type, version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: agreement';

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
  UNIQUE KEY uk_config_type_identity_scope_version_no (tenant_id, config_type, identity_scope, version_no),
  KEY idx_config_type_identity_scope_status (config_type, identity_scope, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: app_config_version';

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
  UNIQUE KEY uk_switch_key (tenant_id, switch_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: feature_switch';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: outbox_event';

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
  UNIQUE KEY uk_metric_key_version (tenant_id, metric_key, version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: metric_def';

CREATE TABLE IF NOT EXISTS slx_metric_daily (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  metric_key VARCHAR(64),
  stat_date DATE,
  dim_hash CHAR(64),
  dimension_json JSON,
  value DECIMAL(18 ,4),
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_metric_key_stat_date_dim_hash (tenant_id, metric_key, stat_date, dim_hash)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='TDD: metric_daily';

-- ---------------------------------------------------------------------
-- 二、8 张 App B3 业务表（关注/收藏点赞/选校/翻译历史/讲座进度/签到/设备token/同意记录）
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS slx_app_follow (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  follower_id BIGINT COMMENT '关注者 App 用户ID（slx_app_user.id）',
  target_type VARCHAR(32) COMMENT '被关注对象类型（USER/TEACHER/TOPIC 等，应用层枚举）',
  target_id BIGINT COMMENT '被关注对象ID',
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_follower_target (tenant_id, follower_id, target_type, target_id),
  KEY idx_target_type_target_id (tenant_id, target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='B3: App 用户关注关系（DATA-002 APP-DATA-GAP-01；关注用户/老师/话题等）';

CREATE TABLE IF NOT EXISTS slx_app_interaction (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT COMMENT '操作用户 App ID（slx_app_user.id）',
  action_type VARCHAR(16) COMMENT '互动类型：FAVORITE 收藏 / LIKE 点赞（应用层枚举）',
  target_type VARCHAR(32) COMMENT '对象类型（收藏：university/major/case/teacher/post/topic；点赞：case/post/comment 等）',
  target_id BIGINT COMMENT '对象ID',
  target_title VARCHAR(200) COMMENT '收藏快照标题（仅 FAVORITE；点赞为空）',
  target_subtitle VARCHAR(255) COMMENT '收藏快照副标题/摘要（仅 FAVORITE）',
  target_cover_file_id BIGINT COMMENT '收藏快照封面文件ID（slx_file.id，私有桶；仅 FAVORITE）',
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_action_target (tenant_id, user_id, action_type, target_type, target_id),
  KEY idx_target_type_target_id (tenant_id, target_type, target_id),
  KEY idx_user_action (tenant_id, user_id, action_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='B3: App 收藏/点赞互动关系（DATA-002 APP-DATA-GAP-02；action_type=FAVORITE/LIKE 多态关系）';

CREATE TABLE IF NOT EXISTS slx_app_school_choice (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT COMMENT '用户 App ID（slx_app_user.id）',
  university_id BIGINT COMMENT '院校ID（slx_university.id）',
  tier VARCHAR(16) COMMENT '选校档位：SPRINT 冲刺/CORE 核心/SAFETY 保底（RF-15/API-002 MatchTier）',
  sort_no INT COMMENT '列表排序号（可选）',
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_university (tenant_id, user_id, university_id),
  KEY idx_user_tier (tenant_id, user_id, tier)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='B3: App 我的选校（DATA-002 APP-DATA-GAP-03；上限20由服务层校验，tier=SPRINT/CORE/SAFETY）';

CREATE TABLE IF NOT EXISTS slx_app_translation_history (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT COMMENT '用户 App ID（slx_app_user.id）',
  source_text TEXT COMMENT '原文',
  translated_text TEXT COMMENT '译文',
  source_lang VARCHAR(16) COMMENT '源语言码（可空，自动检测时为空）',
  target_lang VARCHAR(16) COMMENT '目标语言码',
  detected_lang VARCHAR(16) COMMENT '检测到的源语言',
  scene VARCHAR(50) COMMENT '翻译场景（应用层枚举）',
  source_type VARCHAR(16) COMMENT '来源类型：TEXT 文本 / OCR 图片',
  ocr_file_id BIGINT COMMENT 'OCR 来源文件ID（slx_file.id，可空）',
  expire_at DATETIME(3) COMMENT '过期时间（创建时间+30天，到期清理）',
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_create_time (tenant_id, user_id, create_time),
  KEY idx_expire_at (expire_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='B3: App 翻译历史（DATA-002 APP-DATA-GAP-04；C1 默认保留30天，支持单删/清空）';

CREATE TABLE IF NOT EXISTS slx_app_lecture_progress (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT COMMENT '用户 App ID（slx_app_user.id）',
  lecture_id BIGINT COMMENT '讲座ID（slx_lecture.id）',
  position_seconds INT COMMENT '播放位置（秒）',
  completed TINYINT COMMENT '是否已看完（0否 1是）',
  last_played_at DATETIME(3) COMMENT '最近播放时间',
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_lecture (tenant_id, user_id, lecture_id),
  KEY idx_lecture_id (lecture_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='B3: App 讲座播放进度（DATA-002 APP-DATA-GAP-05）';

CREATE TABLE IF NOT EXISTS slx_app_checkin (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT COMMENT '用户 App ID（slx_app_user.id）',
  checkin_date DATE COMMENT '签到日期（按用户时区，服务端落库）',
  consecutive_days INT COMMENT '签到时连续天数',
  awarded_points INT COMMENT '本次发放积分（0 表示无奖励/重复签到）',
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_checkin_date (tenant_id, user_id, checkin_date),
  KEY idx_user_date (tenant_id, user_id, checkin_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='B3: App 签到记录（DATA-002 APP-DATA-GAP-06；同日唯一，连续天数与奖励由服务层计算）';

CREATE TABLE IF NOT EXISTS slx_app_device_token (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT COMMENT '绑定用户 App ID（未登录时可空）',
  platform VARCHAR(16) COMMENT '平台：IOS/ANDROID（API-002 DeviceRegisterRequest）',
  push_token VARCHAR(255) COMMENT '推送 token',
  device_id VARCHAR(64) COMMENT '客户端设备标识',
  device_model VARCHAR(100) COMMENT '设备型号',
  app_version VARCHAR(50) COMMENT 'App 版本',
  status VARCHAR(16) COMMENT '状态：ACTIVE 有效 / INVALID 已失效（应用层维护）',
  last_active_at DATETIME(3) COMMENT '最近活跃时间',
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_push_token (tenant_id, push_token),
  KEY idx_user_id (tenant_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='B3: App 设备推送 token（DATA-002 APP-DATA-GAP-07；登出/注销解绑或置失效）';

CREATE TABLE IF NOT EXISTS slx_app_consent (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000' COMMENT '租户编号',
  user_id BIGINT COMMENT '用户 App ID（slx_app_user.id）',
  agreement_id BIGINT COMMENT '协议ID（slx_agreement.id，可空）',
  agreement_type VARCHAR(50) COMMENT '协议类型（user_agreement/privacy_policy 等）',
  agreement_version VARCHAR(32) COMMENT '协议版本号（冗余）',
  agreement_version_id BIGINT COMMENT '协议版本ID（API ConsentRequest.agreementVersionIds）',
  consent_status VARCHAR(16) COMMENT '同意状态（AGREED；撤回由服务层另记，应用层枚举）',
  consented_at DATETIME(3) COMMENT '同意时间',
  client_ip VARCHAR(45) COMMENT '同意时客户端 IP',
  user_agent VARCHAR(255) COMMENT '同意时 User-Agent',
  create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
  create_by BIGINT DEFAULT NULL COMMENT '创建者',
  create_time DATETIME(3) DEFAULT NULL COMMENT '创建时间',
  update_by BIGINT DEFAULT NULL COMMENT '更新者',
  update_time DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_agreement_version (tenant_id, user_id, agreement_version_id),
  KEY idx_user_id (tenant_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='B3/C1: App 用户协议同意记录（DATA-002 APP-DATA-GAP-08；同意版本可追溯，长期留存）';

-- ---------------------------------------------------------------------
-- 三、剩余 2 个 EXTEND（sys_logininfor、sys_config）
-- ---------------------------------------------------------------------

-- I1-06 EXTEND：sys_logininfor 补 user_id（DDL-REVIEW-001 R-07.3；R-02 先 NULL）
SET @has_logininfor_user_id = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_logininfor' AND COLUMN_NAME = 'user_id'
);
SET @ddl = IF(@has_logininfor_user_id = 0,
  'ALTER TABLE sys_logininfor ADD COLUMN user_id BIGINT NULL COMMENT ''TDD sys_login_log.user_id（I1-06/R-07.3）'' AFTER user_name',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_logininfor_idx = (
  SELECT COUNT(*) FROM information_schema.STATISTICS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_logininfor' AND INDEX_NAME = 'idx_sys_logininfor_un_lt'
);
SET @ddl = IF(@has_logininfor_idx = 0,
  'ALTER TABLE sys_logininfor ADD KEY idx_sys_logininfor_un_lt (user_name, login_time)',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- I1-06 EXTEND：sys_config 租户内 config_key 唯一（R-07.6/R-10）。
-- 执行前必须确认 R-10 预检（见脚本顶部）返回 0 行；本块仅在索引不存在时创建。
SET @has_config_uk = (
  SELECT COUNT(*) FROM information_schema.STATISTICS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_config' AND INDEX_NAME = 'uk_sys_config_config_key'
);
SET @ddl = IF(@has_config_uk = 0,
  'ALTER TABLE sys_config ADD UNIQUE KEY uk_sys_config_config_key (tenant_id, config_key)',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;


-- ---------------------------------------------------------------------
-- 四、RF-03 枚举字典种子（ENUM-001：22 TDD + 5 增补；tenant 000000；幂等）
-- ---------------------------------------------------------------------
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9101, '000000', 'App 身份枚举', 'slx_identity', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_identity');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9102, '000000', '用户状态（TDD user.status）', 'slx_user_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_user_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9103, '000000', '认证状态', 'slx_cert_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_cert_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9104, '000000', '内容状态', 'slx_content_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_content_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9105, '000000', '内容审核状态', 'slx_review_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_review_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9106, '000000', '举报状态', 'slx_report_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_report_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9107, '000000', '申诉状态', 'slx_appeal_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_appeal_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9108, '000000', '敏感词处置级别', 'slx_sensitive_word_level', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_sensitive_word_level');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9109, '000000', '预约状态', 'slx_appointment_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_appointment_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9110, '000000', '订单状态', 'slx_order_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_order_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9111, '000000', '订单支付渠道', 'slx_order_pay_channel', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_order_pay_channel');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9112, '000000', '商品状态', 'slx_goods_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_goods_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9113, '000000', '优惠券模板状态', 'slx_coupon_template_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_coupon_template_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9114, '000000', '用户优惠券状态', 'slx_coupon_instance_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_coupon_instance_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9115, '000000', '积分变动类型', 'slx_points_change_type', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_points_change_type');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9116, '000000', '汇款状态', 'slx_remittance_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_remittance_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9117, '000000', '线索状态', 'slx_lead_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_lead_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9118, '000000', '测评规则版本状态', 'slx_rate_rule_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_rate_rule_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9119, '000000', '推送任务状态', 'slx_push_task_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_push_task_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9120, '000000', '导出任务状态', 'slx_export_task_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_export_task_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9121, '000000', '审批状态', 'slx_approval_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_approval_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9122, '000000', '售后工单状态', 'slx_after_sale_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_after_sale_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9123, '000000', '启用/停用状态（RF-03 增补）', 'slx_enabled_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_enabled_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9124, '000000', '用户状态操作（RF-03 增补）', 'slx_user_status_action', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_user_status_action');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9125, '000000', '老师资料变更状态（RF-03 增补）', 'slx_teacher_profile_change_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_teacher_profile_change_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9126, '000000', 'Offer墙状态（RF-03 增补）', 'slx_offer_wall_status', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_offer_wall_status');
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark, status) SELECT 9127, '000000', '权限类型（RF-03 增补）', 'slx_permission_type', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE tenant_id='000000' AND dict_type='slx_permission_type');

INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91001, '000000', 1, '高中生', 'high_school', 'slx_identity', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_identity' AND dict_value='high_school');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91002, '000000', 2, '大学生', 'college', 'slx_identity', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_identity' AND dict_value='college');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91003, '000000', 3, '留学生', 'international', 'slx_identity', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_identity' AND dict_value='international');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91004, '000000', 4, '在职人员', 'working', 'slx_identity', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_identity' AND dict_value='working');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91005, '000000', 5, '其他', 'other', 'slx_identity', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_identity' AND dict_value='other');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91006, '000000', 6, '教育从业者', 'educator', 'slx_identity', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_identity' AND dict_value='educator');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91007, '000000', 1, '正常', 'normal', 'slx_user_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_user_status' AND dict_value='normal');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91008, '000000', 2, '禁言', 'muted', 'slx_user_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_user_status' AND dict_value='muted');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91009, '000000', 3, '封禁', 'banned', 'slx_user_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_user_status' AND dict_value='banned');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91010, '000000', 1, '待审核', 'pending', 'slx_cert_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_cert_status' AND dict_value='pending');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91011, '000000', 2, '已通过', 'approved', 'slx_cert_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_cert_status' AND dict_value='approved');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91012, '000000', 3, '已驳回', 'rejected', 'slx_cert_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_cert_status' AND dict_value='rejected');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91013, '000000', 1, '草稿', 'draft', 'slx_content_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_content_status' AND dict_value='draft');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91014, '000000', 2, '已发布', 'published', 'slx_content_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_content_status' AND dict_value='published');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91015, '000000', 3, '已下线', 'offline', 'slx_content_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_content_status' AND dict_value='offline');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91016, '000000', 1, '机审待处理', 'machine_pending', 'slx_review_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_review_status' AND dict_value='machine_pending');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91017, '000000', 2, '通过', 'passed', 'slx_review_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_review_status' AND dict_value='passed');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91018, '000000', 3, '疑似', 'suspected', 'slx_review_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_review_status' AND dict_value='suspected');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91019, '000000', 4, '人工通过', 'manual_passed', 'slx_review_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_review_status' AND dict_value='manual_passed');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91020, '000000', 5, '已下架', 'taken_down', 'slx_review_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_review_status' AND dict_value='taken_down');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91021, '000000', 6, '申诉中', 'appealing', 'slx_review_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_review_status' AND dict_value='appealing');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91022, '000000', 7, '已恢复', 'restored', 'slx_review_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_review_status' AND dict_value='restored');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91023, '000000', 1, '待处理', 'pending', 'slx_report_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_report_status' AND dict_value='pending');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91024, '000000', 2, '成立', 'valid', 'slx_report_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_report_status' AND dict_value='valid');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91025, '000000', 3, '不成立', 'invalid', 'slx_report_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_report_status' AND dict_value='invalid');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91026, '000000', 1, '待处理', 'pending', 'slx_appeal_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_appeal_status' AND dict_value='pending');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91027, '000000', 2, '申诉通过', 'approved', 'slx_appeal_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_appeal_status' AND dict_value='approved');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91028, '000000', 3, '申诉驳回', 'rejected', 'slx_appeal_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_appeal_status' AND dict_value='rejected');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91029, '000000', 1, '拦截', 'block', 'slx_sensitive_word_level', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_sensitive_word_level' AND dict_value='block');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91030, '000000', 2, '送审', 'review', 'slx_sensitive_word_level', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_sensitive_word_level' AND dict_value='review');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91031, '000000', 3, '替换', 'replace', 'slx_sensitive_word_level', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_sensitive_word_level' AND dict_value='replace');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91032, '000000', 1, '待处理', 'pending', 'slx_appointment_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_appointment_status' AND dict_value='pending');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91033, '000000', 2, '已接受', 'accepted', 'slx_appointment_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_appointment_status' AND dict_value='accepted');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91034, '000000', 3, '已完成', 'completed', 'slx_appointment_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_appointment_status' AND dict_value='completed');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91035, '000000', 4, '已拒绝', 'rejected', 'slx_appointment_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_appointment_status' AND dict_value='rejected');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91036, '000000', 5, '已取消', 'cancelled', 'slx_appointment_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_appointment_status' AND dict_value='cancelled');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91037, '000000', 6, '已关闭', 'closed', 'slx_appointment_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_appointment_status' AND dict_value='closed');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91038, '000000', 1, '待支付', 'pending_payment', 'slx_order_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_order_status' AND dict_value='pending_payment');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91039, '000000', 2, '待发货', 'pending_delivery', 'slx_order_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_order_status' AND dict_value='pending_delivery');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91040, '000000', 3, '待收货', 'pending_receipt', 'slx_order_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_order_status' AND dict_value='pending_receipt');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91041, '000000', 4, '待评价', 'pending_review', 'slx_order_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_order_status' AND dict_value='pending_review');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91042, '000000', 5, '已完成', 'completed', 'slx_order_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_order_status' AND dict_value='completed');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91043, '000000', 6, '已取消', 'cancelled', 'slx_order_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_order_status' AND dict_value='cancelled');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91044, '000000', 1, '微信', 'wechat', 'slx_order_pay_channel', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_order_pay_channel' AND dict_value='wechat');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91045, '000000', 2, '支付宝', 'alipay', 'slx_order_pay_channel', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_order_pay_channel' AND dict_value='alipay');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91046, '000000', 3, '积分', 'points', 'slx_order_pay_channel', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_order_pay_channel' AND dict_value='points');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91047, '000000', 1, '草稿', 'draft', 'slx_goods_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_goods_status' AND dict_value='draft');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91048, '000000', 2, '定时上架', 'scheduled', 'slx_goods_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_goods_status' AND dict_value='scheduled');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91049, '000000', 3, '在售', 'on_shelf', 'slx_goods_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_goods_status' AND dict_value='on_shelf');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91050, '000000', 4, '已下架', 'off_shelf', 'slx_goods_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_goods_status' AND dict_value='off_shelf');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91051, '000000', 1, '草稿', 'draft', 'slx_coupon_template_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_coupon_template_status' AND dict_value='draft');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91052, '000000', 2, '生效中', 'active', 'slx_coupon_template_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_coupon_template_status' AND dict_value='active');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91053, '000000', 3, '已停用', 'stopped', 'slx_coupon_template_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_coupon_template_status' AND dict_value='stopped');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91054, '000000', 4, '已过期', 'expired', 'slx_coupon_template_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_coupon_template_status' AND dict_value='expired');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91055, '000000', 1, '未使用', 'unused', 'slx_coupon_instance_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_coupon_instance_status' AND dict_value='unused');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91056, '000000', 2, '已使用', 'used', 'slx_coupon_instance_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_coupon_instance_status' AND dict_value='used');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91057, '000000', 3, '已过期', 'expired', 'slx_coupon_instance_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_coupon_instance_status' AND dict_value='expired');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91058, '000000', 4, '已撤销', 'revoked', 'slx_coupon_instance_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_coupon_instance_status' AND dict_value='revoked');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91059, '000000', 1, '签到', 'sign_in', 'slx_points_change_type', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_points_change_type' AND dict_value='sign_in');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91060, '000000', 2, '任务', 'task', 'slx_points_change_type', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_points_change_type' AND dict_value='task');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91061, '000000', 3, '兑换', 'exchange', 'slx_points_change_type', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_points_change_type' AND dict_value='exchange');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91062, '000000', 4, '调整', 'adjust', 'slx_points_change_type', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_points_change_type' AND dict_value='adjust');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91063, '000000', 5, '冻结', 'freeze', 'slx_points_change_type', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_points_change_type' AND dict_value='freeze');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91064, '000000', 6, '解冻', 'unfreeze', 'slx_points_change_type', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_points_change_type' AND dict_value='unfreeze');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91065, '000000', 1, '待确认', 'pending', 'slx_remittance_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_remittance_status' AND dict_value='pending');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91066, '000000', 2, '待复核', 'pending_recheck', 'slx_remittance_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_remittance_status' AND dict_value='pending_recheck');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91067, '000000', 3, '已确认', 'confirmed', 'slx_remittance_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_remittance_status' AND dict_value='confirmed');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91068, '000000', 4, '已驳回', 'rejected', 'slx_remittance_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_remittance_status' AND dict_value='rejected');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91069, '000000', 1, '待跟进', 'pending', 'slx_lead_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_lead_status' AND dict_value='pending');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91070, '000000', 2, '已联系', 'contacted', 'slx_lead_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_lead_status' AND dict_value='contacted');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91071, '000000', 3, '已转化', 'converted', 'slx_lead_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_lead_status' AND dict_value='converted');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91072, '000000', 4, '无效', 'invalid', 'slx_lead_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_lead_status' AND dict_value='invalid');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91073, '000000', 1, '草稿', 'draft', 'slx_rate_rule_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_rate_rule_status' AND dict_value='draft');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91074, '000000', 2, '回归中', 'regression', 'slx_rate_rule_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_rate_rule_status' AND dict_value='regression');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91075, '000000', 3, '已发布', 'published', 'slx_rate_rule_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_rate_rule_status' AND dict_value='published');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91076, '000000', 4, '已归档', 'archived', 'slx_rate_rule_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_rate_rule_status' AND dict_value='archived');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91077, '000000', 1, '草稿', 'draft', 'slx_push_task_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_push_task_status' AND dict_value='draft');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91078, '000000', 2, '待发送', 'scheduled', 'slx_push_task_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_push_task_status' AND dict_value='scheduled');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91079, '000000', 3, '发送中', 'sending', 'slx_push_task_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_push_task_status' AND dict_value='sending');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91080, '000000', 4, '已发送', 'sent', 'slx_push_task_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_push_task_status' AND dict_value='sent');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91081, '000000', 5, '已取消', 'cancelled', 'slx_push_task_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_push_task_status' AND dict_value='cancelled');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91082, '000000', 6, '部分失败', 'partial_failed', 'slx_push_task_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_push_task_status' AND dict_value='partial_failed');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91083, '000000', 1, '待审批', 'pending_approval', 'slx_export_task_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_export_task_status' AND dict_value='pending_approval');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91084, '000000', 2, '排队中', 'queued', 'slx_export_task_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_export_task_status' AND dict_value='queued');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91085, '000000', 3, '处理中', 'processing', 'slx_export_task_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_export_task_status' AND dict_value='processing');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91086, '000000', 4, '成功', 'success', 'slx_export_task_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_export_task_status' AND dict_value='success');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91087, '000000', 5, '失败', 'failed', 'slx_export_task_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_export_task_status' AND dict_value='failed');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91088, '000000', 6, '已过期', 'expired', 'slx_export_task_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_export_task_status' AND dict_value='expired');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91089, '000000', 1, '待审批', 'pending', 'slx_approval_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_approval_status' AND dict_value='pending');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91090, '000000', 2, '已通过', 'approved', 'slx_approval_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_approval_status' AND dict_value='approved');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91091, '000000', 3, '已驳回', 'rejected', 'slx_approval_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_approval_status' AND dict_value='rejected');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91092, '000000', 1, '待处理', 'pending', 'slx_after_sale_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_after_sale_status' AND dict_value='pending');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91093, '000000', 2, '处理中', 'processing', 'slx_after_sale_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_after_sale_status' AND dict_value='processing');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91094, '000000', 3, '已解决', 'resolved', 'slx_after_sale_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_after_sale_status' AND dict_value='resolved');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91095, '000000', 4, '已关闭', 'closed', 'slx_after_sale_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_after_sale_status' AND dict_value='closed');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91096, '000000', 1, '启用', 'enabled', 'slx_enabled_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_enabled_status' AND dict_value='enabled');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91097, '000000', 2, '停用', 'disabled', 'slx_enabled_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_enabled_status' AND dict_value='disabled');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91098, '000000', 1, '禁言', 'mute', 'slx_user_status_action', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_user_status_action' AND dict_value='mute');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91099, '000000', 2, '封禁', 'ban', 'slx_user_status_action', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_user_status_action' AND dict_value='ban');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91100, '000000', 3, '解除禁言', 'unmute', 'slx_user_status_action', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_user_status_action' AND dict_value='unmute');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91101, '000000', 4, '解除封禁', 'unban', 'slx_user_status_action', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_user_status_action' AND dict_value='unban');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91102, '000000', 1, '待审核', 'pending', 'slx_teacher_profile_change_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_teacher_profile_change_status' AND dict_value='pending');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91103, '000000', 2, '已通过', 'approved', 'slx_teacher_profile_change_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_teacher_profile_change_status' AND dict_value='approved');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91104, '000000', 3, '已驳回', 'rejected', 'slx_teacher_profile_change_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_teacher_profile_change_status' AND dict_value='rejected');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91105, '000000', 1, '待审核', 'pending', 'slx_offer_wall_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_offer_wall_status' AND dict_value='pending');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91106, '000000', 2, '已通过', 'approved', 'slx_offer_wall_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_offer_wall_status' AND dict_value='approved');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91107, '000000', 3, '已驳回', 'rejected', 'slx_offer_wall_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_offer_wall_status' AND dict_value='rejected');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91108, '000000', 4, '已移除', 'removed', 'slx_offer_wall_status', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_offer_wall_status' AND dict_value='removed');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91109, '000000', 1, '菜单', 'menu', 'slx_permission_type', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_permission_type' AND dict_value='menu');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91110, '000000', 2, '按钮', 'button', 'slx_permission_type', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_permission_type' AND dict_value='button');
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark, status, ext_json) SELECT 91111, '000000', 3, '接口', 'api', 'slx_permission_type', '', 'default', 'N', 103, 1, sysdate(), null, null, 'RF-03/ENUM-001（I1-06）', 'enabled', null WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE tenant_id='000000' AND dict_type='slx_permission_type' AND dict_value='api');

-- ---------------------------------------------------------------------
-- 核验（执行后人工留存输出）
-- ---------------------------------------------------------------------
SELECT COUNT(*) AS slx_table_count FROM information_schema.tables
 WHERE table_schema = DATABASE() AND table_name LIKE 'slx_%';
SELECT table_name, table_collation FROM information_schema.tables
 WHERE table_schema = DATABASE() AND table_name LIKE 'slx_%'
   AND table_collation <> 'utf8mb4_general_ci';
SELECT TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX, COLUMN_NAME
  FROM information_schema.STATISTICS
 WHERE TABLE_SCHEMA = DATABASE() AND INDEX_NAME LIKE 'uk_%'
   AND TABLE_NAME LIKE 'slx_%' AND SEQ_IN_INDEX = 1
   AND COLUMN_NAME <> 'tenant_id';
-- 预期：上面查询 0 行（所有 slx 唯一键首列为 tenant_id）。
SELECT dict_type, COUNT(*) AS item_count FROM sys_dict_data
 WHERE tenant_id='000000' AND dict_type LIKE 'slx_%' GROUP BY dict_type ORDER BY dict_type;
