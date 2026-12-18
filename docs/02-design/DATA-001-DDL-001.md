---
project_id: shanliuxue
doc_id: DATA-001-DDL-001
doc_type: DATA-DDL
spec_version: 0.1.0
status: 草稿
owner: 架构
updated_at: 2026-12-18
changelog:
  - 0.1.0 | 2026-12-18 | 记录 I1 已实际应用的 DDL：slx_appointment 建表 + sys_role 两列；不替代 1.0.0 DATA-001 冻结原文
---

# DATA-001 DDL 增补 001：I1 已应用的两张表

> 配合 [DATA-001.md](DATA-001.md) 的已落库增补记录。1.0.0 冻结原文中「无 DDL/未落库」是冻结时点的状态；本文件只登记 2026-12-18 已进入 `base/full` SQL 并已应用到本地库的 DDL。对已冻结 DATA-001 的正式回写仍待 CR-001。

## 范围与状态

| 对象 | 变更 | 状态 | 引用 |
|---|---|---|---|
| `slx_appointment` | 新建（33 列，预约 SLA 快照字段） | 本地 DB 已建；base/full 已写入 | CR-001 / REQ-ADM-080 / SC-089 |
| `sys_role` | 新增 `biz_data_scope VARCHAR(20)`、`is_builtin TINYINT(1) NOT NULL DEFAULT 0` | 本地 DB 已应用；base/full 已写入 | REQ-ADM-075 / I1-02 |

- 正式迁移源：`shanliuxue-admin/backend/script/sql/base/ry_vue_5.X.sql` 与 `full/ry_vue_5.X.sql`（两块相同）。
- 本地落库验证：base 全量空库导入 exit 0；查询 slx_appointment 存在、sys_role is_builtin=1 共 9 行。
- 仍未落：DATA-001 的其它 NEW_SLX 表（85 张中仅 slx_appointment 已建）和 7 张 EXTEND 的其余 6 张；本文件不代表整份 DATA-001 已执行。

## slx_appointment（已执行 DDL，摘自已提交 SQL）

```sql
-- I1-01 预约提交 + 响应 SLA 快照（REQ-ADM-080 / SC-089；映射自 DATA-001-mapping slx_appointment）
create table if not exists slx_appointment (
  id bigint not null auto_increment comment '主键',
  tenant_id varchar(20) not null default '000000' comment '租户编号',
  student_id bigint not null comment '学生用户ID',
  teacher_id bigint not null comment '老师用户ID',
  identity_type varchar(16) default null comment '学生/家长',
  school_name varchar(100) default null,
  grade varchar(50) default null,
  language_score_text varchar(50) default null,
  academic_score_text varchar(50) default null,
  school_score decimal(6,2) default null,
  target_countries json default null,
  degree varchar(50) default null,
  target_universities json default null,
  major varchar(100) default null,
  budget varchar(50) default null,
  expected_time datetime default null,
  expected_slot varchar(20) default null,
  status varchar(16) not null default 'pending' comment 'pending/accepted/completed/rejected/cancelled/closed',
  source varchar(20) default null,
  submitted_at datetime not null comment '提交时间',
  first_response_at datetime default null,
  accepted_at datetime default null,
  completed_at datetime default null,
  reason varchar(255) default null,
  reassign_count int not null default 0,
  response_sla_hours int default null comment '提交时快照的响应 SLA 小时（不回溯）',
  response_due_at datetime default null comment '提交时计算的应响应时间（不回溯）',
  create_dept bigint default null, create_by bigint default null, create_time datetime default null,
  update_by bigint default null, update_time datetime default null,
  primary key (id),
  key idx_slx_appt_teacher_status (teacher_id, status),
  key idx_slx_appt_student_created (student_id, create_time),
  key idx_slx_appt_status_submitted (status, submitted_at)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_general_ci comment='闪留学-名师预约';
```

## sys_role 扩列（已执行 DDL，摘自已提交 SQL）

```sql
-- 第 9 个内置角色为既有 '超级管理员'（role_id=1，superadmin），保留其原行并将 is_builtin 置 1。
update sys_role set is_builtin = 1 where role_id = 1;
```

## 关联

- [DATA-001.md](DATA-001.md)（字段语义真源，1.0.0 冻结）
- [DATA-001-mapping.csv](DATA-001-mapping.csv)（95 行映射）
- [CR-REG-001](../00-governance/CR-REG-001.md) 的 CR-001
