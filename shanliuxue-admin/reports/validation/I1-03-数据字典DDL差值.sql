-- I1-03 数据字典 DDL 差值
-- 依据：DATA-001-DDL-002 §5.4-5.5；DDL-REVIEW-001 R-03 / R-10 / R-13。
-- 目标：MySQL 8.0 的 shanliuxue_admin；可重复执行（列/索引已存在时 no-op）。
-- 先查重复：下面查询返回 0 行才允许执行 ADD UNIQUE KEY；不要自动删改冲突数据。
SELECT tenant_id, dict_type, dict_value, COUNT(*) AS c
  FROM sys_dict_data
 GROUP BY tenant_id, dict_type, dict_value
HAVING c > 1;

SET @has_type_status = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_dict_type' AND COLUMN_NAME = 'status'
);
SET @ddl = IF(@has_type_status = 0,
  'ALTER TABLE sys_dict_type ADD COLUMN status VARCHAR(16) NULL COMMENT ''状态：enabled/disabled（I1-03）''',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_data_status = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_dict_data' AND COLUMN_NAME = 'status'
);
SET @ddl = IF(@has_data_status = 0,
  'ALTER TABLE sys_dict_data ADD COLUMN status VARCHAR(16) NULL COMMENT ''状态：enabled/disabled（I1-03）''',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_data_ext_json = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_dict_data' AND COLUMN_NAME = 'ext_json'
);
SET @ddl = IF(@has_data_ext_json = 0,
  'ALTER TABLE sys_dict_data ADD COLUMN ext_json JSON NULL COMMENT ''扩展 JSON（I1-03）''',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_dict_dv_uk = (
  SELECT COUNT(*) FROM information_schema.STATISTICS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_dict_data' AND INDEX_NAME = 'uk_sys_dict_data_dv'
);
SET @ddl = IF(@has_dict_dv_uk = 0,
  'ALTER TABLE sys_dict_data ADD UNIQUE KEY uk_sys_dict_data_dv (tenant_id, dict_type, dict_value)',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 核验：列定义 / 索引列顺序。
SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT
  FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = DATABASE() AND ((TABLE_NAME = 'sys_dict_type' AND COLUMN_NAME = 'status')
    OR (TABLE_NAME = 'sys_dict_data' AND COLUMN_NAME IN ('status','ext_json')))
 ORDER BY TABLE_NAME, COLUMN_NAME;
SELECT INDEX_NAME, SEQ_IN_INDEX, COLUMN_NAME, NON_UNIQUE
  FROM information_schema.STATISTICS
 WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_dict_data' AND INDEX_NAME = 'uk_sys_dict_data_dv'
 ORDER BY SEQ_IN_INDEX;
