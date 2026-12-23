-- I1-04 后台账号 DDL 差值
-- 依据：DATA-001-DDL-002 §5.1；DDL-REVIEW-001 R-03 / R-06 / R-07 / R-08 / R-10。
-- 目标：MySQL 8.0 的 shanliuxue_admin；可重复执行（列/索引已存在或长度已足够时 no-op）。
-- 先查重复：下面查询返回 0 行才允许执行 ADD UNIQUE KEY；不要自动删改冲突数据。
SELECT tenant_id, user_name, COUNT(*) AS c
  FROM sys_user
 GROUP BY tenant_id, user_name
HAVING c > 1;

-- R-08：三列扩长（保留 NOT NULL / DEFAULT 属性；在加唯一键之前执行）。
SET @need_widen_user_name = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'user_name'
     AND CHARACTER_MAXIMUM_LENGTH < 50
);
SET @ddl = IF(@need_widen_user_name = 1,
  'ALTER TABLE sys_user MODIFY COLUMN user_name VARCHAR(50) NOT NULL COMMENT ''用户账号''',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @need_widen_nick_name = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'nick_name'
     AND CHARACTER_MAXIMUM_LENGTH < 50
);
SET @ddl = IF(@need_widen_nick_name = 1,
  'ALTER TABLE sys_user MODIFY COLUMN nick_name VARCHAR(50) NOT NULL COMMENT ''用户昵称''',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @need_widen_email = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'email'
     AND CHARACTER_MAXIMUM_LENGTH < 100
);
SET @ddl = IF(@need_widen_email = 1,
  'ALTER TABLE sys_user MODIFY COLUMN email VARCHAR(100) DEFAULT '''' COMMENT ''用户邮箱''',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- R-07：5 个扩列（一律先 NULL，不设业务 DEFAULT）。
SET @has_phone_cipher = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'phone_cipher'
);
SET @ddl = IF(@has_phone_cipher = 0,
  'ALTER TABLE sys_user ADD COLUMN phone_cipher VARBINARY(256) NULL COMMENT ''TDD sys_admin_user.phone_cipher''',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_phone_hash = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'phone_hash'
);
SET @ddl = IF(@has_phone_hash = 0,
  'ALTER TABLE sys_user ADD COLUMN phone_hash CHAR(64) NULL COMMENT ''D-09 HMAC 列（DDL-REVIEW-001 R-06）''',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_phone_mask = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'phone_mask'
);
SET @ddl = IF(@has_phone_mask = 0,
  'ALTER TABLE sys_user ADD COLUMN phone_mask VARCHAR(20) NULL COMMENT ''TDD sys_admin_user.phone_mask''',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_mfa_enabled = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'mfa_enabled'
);
SET @ddl = IF(@has_mfa_enabled = 0,
  'ALTER TABLE sys_user ADD COLUMN mfa_enabled TINYINT NULL COMMENT ''TDD sys_admin_user.mfa_enabled''',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_session_version = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'session_version'
);
SET @ddl = IF(@has_session_version = 0,
  'ALTER TABLE sys_user ADD COLUMN session_version INT NULL COMMENT ''TDD sys_admin_user.session_version''',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- R-03 / R-07 / R-10：唯一键带 tenant_id 前缀；两个普通索引。
SET @has_user_name_uk = (
  SELECT COUNT(*) FROM information_schema.STATISTICS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' AND INDEX_NAME = 'uk_sys_user_user_name'
);
SET @ddl = IF(@has_user_name_uk = 0,
  'ALTER TABLE sys_user ADD UNIQUE KEY uk_sys_user_user_name (tenant_id, user_name)',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_status_idx = (
  SELECT COUNT(*) FROM information_schema.STATISTICS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' AND INDEX_NAME = 'idx_sys_user_status'
);
SET @ddl = IF(@has_status_idx = 0,
  'ALTER TABLE sys_user ADD KEY idx_sys_user_status (status)',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_phone_hash_idx = (
  SELECT COUNT(*) FROM information_schema.STATISTICS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' AND INDEX_NAME = 'idx_sys_user_phone_hash'
);
SET @ddl = IF(@has_phone_hash_idx = 0,
  'ALTER TABLE sys_user ADD KEY idx_sys_user_phone_hash (phone_hash)',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 核验：列定义 / 索引列顺序。
SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT
  FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user'
   AND COLUMN_NAME IN ('user_name','nick_name','email','phone_cipher','phone_hash','phone_mask','mfa_enabled','session_version')
 ORDER BY ORDINAL_POSITION;
SELECT INDEX_NAME, SEQ_IN_INDEX, COLUMN_NAME, NON_UNIQUE
  FROM information_schema.STATISTICS
 WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user'
   AND INDEX_NAME IN ('uk_sys_user_user_name','idx_sys_user_status','idx_sys_user_phone_hash')
 ORDER BY INDEX_NAME, SEQ_IN_INDEX;