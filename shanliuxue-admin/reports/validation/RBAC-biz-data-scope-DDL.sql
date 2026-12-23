-- ============================================================================
-- RBAC 1.2.0 A5：sys_role.biz_data_scope 差额 DDL（幂等）
-- 日期：2026-12-23（用户 2026-12-23 批准 A3/A4/A5，视为 CR 授权）
-- 依据：PERMISSION-MAP-001.md v0.2.0 §0/§10、PRD-002-admin.md v1.1.0 §5.1、
--       原始 PRD V1.1 §3.1/§3.2。
-- 适用：已存在 I1-02 种子的 MySQL 8.0 库（如本地 shanliuxue_admin）。
--       全新库无需本脚本：base/full ry_vue_5.X.sql 建表段已含该列并直接赋值。
-- 幂等：列不存在则 ADD；存在则 MODIFY 到 varchar(32) 与统一注释；9 个角色
--       用 UPDATE 重复执行结果一致。可重复执行。
-- 说明：
--   ALL                 全部业务数据；运营负责人 operation_lead 的 ALL 不含系统账号
--                       （系统账号/后台用户的可见性由 sys:user:view 等功能权限与
--                        服务层过滤共同控制，本列不另设枚举值）。
--   CONTENT             内容线（内容运营）
--   COMMUNITY           社区内容（内容审核员）
--   CERT                认证材料（认证审核员）
--   FINANCE             资金与订单（财务）
--   ASSIGNED            本人跟进或负责的数据（客服）
--   ALL_READONLY        聚合数据、只读（数据分析）
--   SYSTEM              系统配置，不含业务敏感数据（系统管理员）
--   超级管理员 role_id=1 = ALL。
-- 执行：
--   /opt/homebrew/opt/mysql@8.0/bin/mysql -h127.0.0.1 -uroot -proot \
--     --default-character-set=utf8mb4 shanliuxue_admin < RBAC-biz-data-scope-DDL.sql
-- ============================================================================

-- 1) 列不存在则新增（MySQL 8.0 不支持 ADD COLUMN IF NOT EXISTS，用 information_schema 守卫）
SET @has_biz_data_scope = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_role'
     AND COLUMN_NAME = 'biz_data_scope'
);
SET @ddl_biz = IF(@has_biz_data_scope = 0,
  'ALTER TABLE sys_role ADD COLUMN biz_data_scope varchar(32) DEFAULT NULL COMMENT ''业务数据范围：ALL=全部（运营负责人 ALL 不含系统账号）/CONTENT=内容线/COMMUNITY=社区内容/CERT=认证材料/FINANCE=资金订单/ASSIGNED=本人跟进或负责/ALL_READONLY=聚合只读/SYSTEM=系统配置（A5，2026-12-23）''',
  'SELECT 1');
PREPARE stmt_biz FROM @ddl_biz; EXECUTE stmt_biz; DEALLOCATE PREPARE stmt_biz;

-- 2) 统一类型/注释（旧库为 varchar(20) NULL 且注释为“待确认”）
ALTER TABLE sys_role
  MODIFY COLUMN biz_data_scope varchar(32) DEFAULT NULL
  COMMENT '业务数据范围：ALL=全部（运营负责人 ALL 不含系统账号）/CONTENT=内容线/COMMUNITY=社区内容/CERT=认证材料/FINANCE=资金订单/ASSIGNED=本人跟进或负责/ALL_READONLY=聚合只读/SYSTEM=系统配置（A5，2026-12-23）';

-- 3) is_builtin 兜底（I1-02 已加；缺失时补齐）
SET @has_is_builtin = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_role'
     AND COLUMN_NAME = 'is_builtin'
);
SET @ddl_builtin = IF(@has_is_builtin = 0,
  'ALTER TABLE sys_role ADD COLUMN is_builtin tinyint(1) NOT NULL DEFAULT 0 COMMENT ''是否内置角色（1是 0否）''',
  'SELECT 1');
PREPARE stmt_builtin FROM @ddl_builtin; EXECUTE stmt_builtin; DEALLOCATE PREPARE stmt_builtin;

-- 4) 9 个 SHLX 角色赋值（canonical role_key；幂等）
UPDATE sys_role SET biz_data_scope='ALL',          is_builtin=1 WHERE role_id=1   AND role_key='superadmin';
UPDATE sys_role SET biz_data_scope='ALL',          is_builtin=1 WHERE role_id=101 AND role_key='operation_lead';
UPDATE sys_role SET biz_data_scope='CONTENT',      is_builtin=1 WHERE role_id=102 AND role_key='content_operator';
UPDATE sys_role SET biz_data_scope='COMMUNITY',     is_builtin=1 WHERE role_id=103 AND role_key='content_auditor';
UPDATE sys_role SET biz_data_scope='CERT',         is_builtin=1 WHERE role_id=104 AND role_key='certification_auditor';
UPDATE sys_role SET biz_data_scope='FINANCE',      is_builtin=1 WHERE role_id=105 AND role_key='finance';
UPDATE sys_role SET biz_data_scope='ASSIGNED',     is_builtin=1 WHERE role_id=106 AND role_key='customer_service';
UPDATE sys_role SET biz_data_scope='ALL_READONLY', is_builtin=1 WHERE role_id=107 AND role_key='data_analyst';
UPDATE sys_role SET biz_data_scope='SYSTEM',       is_builtin=1 WHERE role_id=108 AND role_key='system_admin';

-- 5) 验证（期望 9 行，biz_data_scope 非空；role_id/role_key/scope）
SELECT role_id, role_name, role_key, biz_data_scope, is_builtin
  FROM sys_role
 WHERE role_id IN (1,101,102,103,104,105,106,107,108)
 ORDER BY role_id;
