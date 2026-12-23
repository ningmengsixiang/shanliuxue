-- I1-05 操作日志（审计留痕）DDL 差值
-- 依据：DATA-001-DDL-002 §5.2（sys_operation_log -> sys_oper_log）；DDL-REVIEW-001 R-07（12 列 + 2 索引全部采纳，
--       模板 title/business_type 等列保留，不以 module/action 替换）；DATA-001 §6.1（快照写入前脱敏）、§6.2（不可变、无删除/修改接口）。
-- 目标：MySQL 8.0 的 shanliuxue_admin；可重复执行（列/索引已存在时 no-op）。
-- 说明：新增列一律 NULL，不设业务 DEFAULT（DDL-REVIEW-001 R-02/R-12）；JSON 列仅存脱敏后快照。
-- 执行：/opt/homebrew/opt/mysql@8.0/bin/mysql -h127.0.0.1 -uroot -proot --default-character-set=utf8mb4 shanliuxue_admin < 本文件

-- ------------------------------------------------------------------ 12 个扩列
-- 顺序与 DATA-001-DDL-002 §5.2 一致；AFTER 链保证列顺序与 base/full 建表段一致。

SET @has_operator_id = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_oper_log' AND COLUMN_NAME = 'operator_id'
);
SET @ddl = IF(@has_operator_id = 0,
  'ALTER TABLE sys_oper_log ADD COLUMN operator_id BIGINT NULL COMMENT ''操作人用户ID（登录用户 userId）'' AFTER cost_time',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_module = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_oper_log' AND COLUMN_NAME = 'module'
);
SET @ddl = IF(@has_module = 0,
  'ALTER TABLE sys_oper_log ADD COLUMN module VARCHAR(50) NULL COMMENT ''操作模块（@Log.title）'' AFTER operator_id',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_action = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_oper_log' AND COLUMN_NAME = 'action'
);
SET @ddl = IF(@has_action = 0,
  'ALTER TABLE sys_oper_log ADD COLUMN action VARCHAR(20) NULL COMMENT ''动作枚举名（@Log.businessType.name）'' AFTER module',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_biz_type = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_oper_log' AND COLUMN_NAME = 'biz_type'
);
SET @ddl = IF(@has_biz_type = 0,
  'ALTER TABLE sys_oper_log ADD COLUMN biz_type VARCHAR(50) NULL COMMENT ''业务对象类型（如 sys_user/sys_dict_type/sys_config）'' AFTER action',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_biz_id = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_oper_log' AND COLUMN_NAME = 'biz_id'
);
SET @ddl = IF(@has_biz_id = 0,
  'ALTER TABLE sys_oper_log ADD COLUMN biz_id BIGINT NULL COMMENT ''业务对象ID'' AFTER biz_type',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_permission_code = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_oper_log' AND COLUMN_NAME = 'permission_code'
);
SET @ddl = IF(@has_permission_code = 0,
  'ALTER TABLE sys_oper_log ADD COLUMN permission_code VARCHAR(80) NULL COMMENT ''目标方法权限码（@SaCheckPermission）'' AFTER biz_id',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_request_id = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_oper_log' AND COLUMN_NAME = 'request_id'
);
SET @ddl = IF(@has_request_id = 0,
  'ALTER TABLE sys_oper_log ADD COLUMN request_id VARCHAR(64) NULL COMMENT ''请求ID（X-Request-Id，截断64）'' AFTER permission_code',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_before_json = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_oper_log' AND COLUMN_NAME = 'before_json'
);
SET @ddl = IF(@has_before_json = 0,
  'ALTER TABLE sys_oper_log ADD COLUMN before_json JSON NULL COMMENT ''变更前快照（写入前脱敏，DATA-001 §6.1）'' AFTER request_id',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_after_json = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_oper_log' AND COLUMN_NAME = 'after_json'
);
SET @ddl = IF(@has_after_json = 0,
  'ALTER TABLE sys_oper_log ADD COLUMN after_json JSON NULL COMMENT ''变更后快照（写入前脱敏，DATA-001 §6.1）'' AFTER before_json',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_diff_json = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_oper_log' AND COLUMN_NAME = 'diff_json'
);
SET @ddl = IF(@has_diff_json = 0,
  'ALTER TABLE sys_oper_log ADD COLUMN diff_json JSON NULL COMMENT ''字段级变更差异（写入前脱敏，DATA-001 §6.1）'' AFTER after_json',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_user_agent = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_oper_log' AND COLUMN_NAME = 'user_agent'
);
SET @ddl = IF(@has_user_agent = 0,
  'ALTER TABLE sys_oper_log ADD COLUMN user_agent VARCHAR(255) NULL COMMENT ''User-Agent（截断255）'' AFTER diff_json',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_duration_ms = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_oper_log' AND COLUMN_NAME = 'duration_ms'
);
SET @ddl = IF(@has_duration_ms = 0,
  'ALTER TABLE sys_oper_log ADD COLUMN duration_ms INT NULL COMMENT ''耗时毫秒（@Log 计时）'' AFTER user_agent',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ------------------------------------------------------------------ 2 个索引
-- R-07：(biz_type, biz_id) 按业务对象回溯；(operator_id, oper_time) 按操作人时间线。
-- 模板既有 idx_sys_oper_log_ot (oper_time) 保留，不重复加时间单列索引（DDL-002 §5.2 说明）。

SET @has_bt_bi_idx = (
  SELECT COUNT(*) FROM information_schema.STATISTICS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_oper_log' AND INDEX_NAME = 'idx_sys_oper_log_bt_bi'
);
SET @ddl = IF(@has_bt_bi_idx = 0,
  'ALTER TABLE sys_oper_log ADD KEY idx_sys_oper_log_bt_bi (biz_type, biz_id)',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_oi_ot_idx = (
  SELECT COUNT(*) FROM information_schema.STATISTICS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_oper_log' AND INDEX_NAME = 'idx_sys_oper_log_oi_ot'
);
SET @ddl = IF(@has_oi_ot_idx = 0,
  'ALTER TABLE sys_oper_log ADD KEY idx_sys_oper_log_oi_ot (operator_id, oper_time)',
  'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ------------------------------------------------------------------ 核验
SELECT ORDINAL_POSITION, COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_COMMENT
  FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_oper_log'
   AND COLUMN_NAME IN ('operator_id','module','action','biz_type','biz_id','permission_code',
                       'request_id','before_json','after_json','diff_json','user_agent','duration_ms')
 ORDER BY ORDINAL_POSITION;

SELECT INDEX_NAME, SEQ_IN_INDEX, COLUMN_NAME, NON_UNIQUE
  FROM information_schema.STATISTICS
 WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_oper_log'
   AND INDEX_NAME IN ('idx_sys_oper_log_bt_bi','idx_sys_oper_log_oi_ot')
 ORDER BY INDEX_NAME, SEQ_IN_INDEX;
