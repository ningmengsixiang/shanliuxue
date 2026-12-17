-- ============================================================
-- 基础数据库(生产使用): 表结构 + 必须数据(菜单/字典/参数/权限/内置部门/角色/账号/公告)
-- 不含演示/业务数据; 演示/业务数据仅在 全量数据库 (full/ry_20261117.sql) 中
-- 导入方式(在 backend/sql 目录执行): 直接导入本文件; Quartz 表与定制菜单已并入
-- ============================================================

-- ----------------------------
-- 1、部门表
-- ----------------------------
drop table if exists sys_dept;
create table sys_dept (
  dept_id           bigint(20)      not null auto_increment    comment '部门id',
  parent_id         bigint(20)      default 0                  comment '父部门id',
  ancestors         varchar(50)     default ''                 comment '祖级列表',
  dept_name         varchar(30)     default ''                 comment '部门名称',
  order_num         int(4)          default 0                  comment '显示顺序',
  leader            varchar(20)     default null               comment '负责人',
  phone             varchar(11)     default null               comment '联系电话',
  email             varchar(50)     default null               comment '邮箱',
  status            char(1)         default '0'                comment '部门状态（0正常 1停用）',
  del_flag          char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time 	    datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  primary key (dept_id)
) engine=innodb auto_increment=200 comment = '部门表';

-- ----------------------------
-- 初始化-部门表数据
-- ----------------------------
insert into sys_dept values(100,  0,   '0',          '山东图灵软件技术有限责任公司', 0, '图灵', '18605316888', 'contact@turingfactory.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(101,  100, '0,100',      '济南总部',   1, '库克', '18605317766', 'jinan@turingfactory.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(102,  100, '0,100',      '青岛分公司', 2, '马斯克', '18653208899', 'qingdao@turingfactory.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(103,  101, '0,100,101',  '平台研发部', 1, '黄仁勋', '18605317711', 'rnd@turingfactory.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(104,  101, '0,100,101',  '产品事业部', 2, '库克', '18605317722', 'product@turingfactory.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(105,  101, '0,100,101',  '质量保障部', 3, '黄仁勋', '18605317733', 'qa@turingfactory.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(106,  101, '0,100,101',  '财务部',     4, '', '18605317744', 'finance@turingfactory.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(107,  101, '0,100,101',  '运维保障部', 5, '', '18605317755', 'ops@turingfactory.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(108,  102, '0,100,102',  '交付服务部', 1, '', '18653208811', 'delivery@turingfactory.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(109,  102, '0,100,102',  '综合管理部', 2, '', '18653208822', 'admin@turingfactory.com', '0', '0', 'admin', sysdate(), '', null);


-- ----------------------------
-- 2、用户信息表
-- ----------------------------
drop table if exists sys_user;
create table sys_user (
  user_id           bigint(20)      not null auto_increment    comment '用户ID',
  dept_id           bigint(20)      default null               comment '部门ID',
  user_name         varchar(30)     not null                   comment '用户账号',
  nick_name         varchar(30)     not null                   comment '用户昵称',
  user_type         varchar(2)      default '00'               comment '用户类型（00系统用户）',
  email             varchar(50)     default ''                 comment '用户邮箱',
  phonenumber       varchar(11)     default ''                 comment '手机号码',
  sex               char(1)         default '0'                comment '用户性别（0男 1女 2未知）',
  avatar            varchar(100)    default ''                 comment '头像地址',
  password          varchar(100)    default ''                 comment '密码',
  status            char(1)         default '0'                comment '账号状态（0正常 1停用）',
  del_flag          char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  login_ip          varchar(128)    default ''                 comment '最后登录IP',
  login_date        datetime                                   comment '最后登录时间',
  pwd_update_date   datetime                                   comment '密码最后更新时间',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default null               comment '备注',
  primary key (user_id)
) engine=innodb auto_increment=100 comment = '用户信息表';

-- ----------------------------
-- 初始化-用户信息表数据
-- ----------------------------
insert into sys_user values(1,  103, 'admin',  '图灵',   '00', 'admin@turingfactory.com',  '18605316688', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), sysdate(), 'admin', sysdate(), '', null, '管理员');
insert into sys_user values(2,  103, 'cook',   '库克',   '00', 'cook@turingfactory.com',   '18605317799', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), sysdate(), 'admin', sysdate(), '', null, '');
insert into sys_user values(3,  103, 'jensen', '黄仁勋', '00', 'jensen@turingfactory.com', '13853102277', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), sysdate(), 'admin', sysdate(), '', null, '');
insert into sys_user values(4,  103, 'musk',   '马斯克', '00', 'musk@turingfactory.com',   '13953108866', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), sysdate(), 'admin', sysdate(), '', null, '');
insert into sys_user values(5,  106, 'buffett',  '巴菲特',   '00', 'buffett@turingfactory.com',  '18653108811', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), sysdate(), 'admin', sysdate(), '', null, '');
insert into sys_user values(6,  106, 'munger',   '芒格',     '00', 'munger@turingfactory.com',   '18653108822', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), sysdate(), 'admin', sysdate(), '', null, '');
insert into sys_user values(7,  106, 'graham',   '格雷厄姆', '00', 'graham@turingfactory.com',   '18653108833', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), sysdate(), 'admin', sysdate(), '', null, '');
insert into sys_user values(8,  109, 'luoxiang', '罗翔',     '00', 'luoxiang@turingfactory.com', '18653208844', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), sysdate(), 'admin', sysdate(), '', null, '');
insert into sys_user values(9,  109, 'bezos',    '贝索斯',   '00', 'bezos@turingfactory.com',    '18653208855', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), sysdate(), 'admin', sysdate(), '', null, '');


-- ----------------------------
-- 3、岗位信息表
-- ----------------------------
drop table if exists sys_post;
create table sys_post
(
  post_id       bigint(20)      not null auto_increment    comment '岗位ID',
  post_code     varchar(64)     not null                   comment '岗位编码',
  post_name     varchar(50)     not null                   comment '岗位名称',
  post_sort     int(4)          not null                   comment '显示顺序',
  status        char(1)         not null                   comment '状态（0正常 1停用）',
  create_by     varchar(64)     default ''                 comment '创建者',
  create_time   datetime                                   comment '创建时间',
  update_by     varchar(64)     default ''			       comment '更新者',
  update_time   datetime                                   comment '更新时间',
  remark        varchar(500)    default null               comment '备注',
  primary key (post_id)
) engine=innodb comment = '岗位信息表';

-- ----------------------------
-- 初始化-岗位信息表数据
-- ----------------------------
insert into sys_post values(1, 'ceo',  '董事长',    1, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(2, 'se',   '项目经理',  2, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(3, 'hr',   '人力资源',  3, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(4, 'user', '普通员工',  4, '0', 'admin', sysdate(), '', null, '');


-- ----------------------------
-- 4、角色信息表
-- ----------------------------
drop table if exists sys_role;
create table sys_role (
  role_id              bigint(20)      not null auto_increment    comment '角色ID',
  role_name            varchar(30)     not null                   comment '角色名称',
  role_key             varchar(100)    not null                   comment '角色权限字符串',
  role_sort            int(4)          not null                   comment '显示顺序',
  data_scope           char(1)         default '1'                comment '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限 5：仅本人数据权限）',
  menu_check_strictly  tinyint(1)      default 1                  comment '菜单树选择项是否关联显示',
  dept_check_strictly  tinyint(1)      default 1                  comment '部门树选择项是否关联显示',
  status               char(1)         not null                   comment '角色状态（0正常 1停用）',
  del_flag             char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by            varchar(64)     default ''                 comment '创建者',
  create_time          datetime                                   comment '创建时间',
  update_by            varchar(64)     default ''                 comment '更新者',
  update_time          datetime                                   comment '更新时间',
  remark               varchar(500)    default null               comment '备注',
  primary key (role_id)
) engine=innodb auto_increment=100 comment = '角色信息表';

-- ----------------------------
-- 初始化-角色信息表数据
-- ----------------------------
insert into sys_role values('1', '超级管理员', 'admin',     1, 1, 1, 1, '0', '0', 'admin', sysdate(), '', null, '超级管理员');
insert into sys_role values('2', '开发者',     'developer', 2, 2, 1, 1, '0', '0', 'admin', sysdate(), '', null, '研发工程师');
insert into sys_role values('3', '项目经理',   'pm',        3, 4, 1, 1, '0', '0', 'admin', sysdate(), '', null, '项目负责人');
insert into sys_role values('4', '部门经理', 'dept_manager',   4, 1, 1, 1, '0', '0', 'admin', sysdate(), '', null, '部门审批负责人');
insert into sys_role values('5', '财务专员', 'finance',        5, 1, 1, 1, '0', '0', 'admin', sysdate(), '', null, '财务备案与财务会签');
insert into sys_role values('6', '财务经理', 'finance_manager', 6, 1, 1, 1, '0', '0', 'admin', sysdate(), '', null, '财务审批负责人');
insert into sys_role values('7', '法务',     'legal',          7, 1, 1, 1, '0', '0', 'admin', sysdate(), '', null, '法务合规审查');
insert into sys_role values('8', '总经理',   'gm',             8, 1, 1, 1, '0', '0', 'admin', sysdate(), '', null, '经营审批负责人');
insert into sys_role values('9', '总裁',     'ceo',            9, 1, 1, 1, '0', '0', 'admin', sysdate(), '', null, '终审负责人');
insert into sys_role values('10','采购专员', 'buyer',         10, 1, 1, 1, '0', '0', 'admin', sysdate(), '', null, '采购申请发起与采购执行');


-- ----------------------------
-- 5、菜单权限表
-- ----------------------------
drop table if exists sys_menu;
create table sys_menu (
  menu_id           bigint(20)      not null auto_increment    comment '菜单ID',
  menu_name         varchar(50)     not null                   comment '菜单名称',
  parent_id         bigint(20)      default 0                  comment '父菜单ID',
  order_num         int(4)          default 0                  comment '显示顺序',
  path              varchar(200)    default ''                 comment '路由地址',
  component         varchar(255)    default null               comment '组件路径',
  query             varchar(255)    default null               comment '路由参数',
  route_name        varchar(50)     default ''                 comment '路由名称',
  is_frame          int(1)          default 1                  comment '是否为外链（0是 1否）',
  is_cache          int(1)          default 0                  comment '是否缓存（0缓存 1不缓存）',
  menu_type         char(1)         default ''                 comment '菜单类型（M目录 C菜单 F按钮）',
  visible           char(1)         default 0                  comment '菜单状态（0显示 1隐藏）',
  status            char(1)         default 0                  comment '菜单状态（0正常 1停用）',
  perms             varchar(100)    default null               comment '权限标识',
  icon              varchar(100)    default '#'                comment '菜单图标',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default ''                 comment '备注',
  primary key (menu_id)
) engine=innodb auto_increment=2000 comment = '菜单权限表';

-- ----------------------------
-- 初始化-菜单信息表数据
-- ----------------------------
-- 一级菜单
insert into sys_menu values('1', '系统管理', '0', '1', 'system',           null, '', '', 1, 0, 'M', '0', '0', '', 'system',   'admin', sysdate(), '', null, '系统管理目录');
insert into sys_menu values('2', '系统监控', '0', '2', 'monitor',          null, '', '', 1, 0, 'M', '0', '0', '', 'monitor',  'admin', sysdate(), '', null, '系统监控目录');
insert into sys_menu values('3', '系统工具', '0', '3', 'tool',             null, '', '', 1, 0, 'M', '0', '0', '', 'tool',     'admin', sysdate(), '', null, '系统工具目录');
-- 二级菜单
insert into sys_menu values('100',  '用户管理', '1',   '1', 'user',       'system/user/index',        '', '', 1, 0, 'C', '0', '0', 'system:user:list',        'user',          'admin', sysdate(), '', null, '用户管理菜单');
insert into sys_menu values('101',  '角色管理', '1',   '2', 'role',       'system/role/index',        '', '', 1, 0, 'C', '0', '0', 'system:role:list',        'peoples',       'admin', sysdate(), '', null, '角色管理菜单');
insert into sys_menu values('102',  '菜单管理', '1',   '3', 'menu',       'system/menu/index',        '', '', 1, 0, 'C', '0', '0', 'system:menu:list',        'tree-table',    'admin', sysdate(), '', null, '菜单管理菜单');
insert into sys_menu values('103',  '部门管理', '1',   '4', 'dept',       'system/dept/index',        '', '', 1, 0, 'C', '0', '0', 'system:dept:list',        'tree',          'admin', sysdate(), '', null, '部门管理菜单');
insert into sys_menu values('104',  '岗位管理', '1',   '5', 'post',       'system/post/index',        '', '', 1, 0, 'C', '0', '0', 'system:post:list',        'post',          'admin', sysdate(), '', null, '岗位管理菜单');
insert into sys_menu values('105',  '字典管理', '1',   '6', 'dict',       'system/dict/index',        '', '', 1, 0, 'C', '0', '0', 'system:dict:list',        'dict',          'admin', sysdate(), '', null, '字典管理菜单');
insert into sys_menu values('106',  '参数设置', '1',   '7', 'config',     'system/config/index',      '', '', 1, 0, 'C', '0', '0', 'system:config:list',      'config',          'admin', sysdate(), '', null, '参数设置菜单');
insert into sys_menu values('107',  '通知公告', '1',   '8', 'notice',     'system/notice/index',      '', '', 1, 0, 'C', '0', '0', 'system:notice:list',      'message',       'admin', sysdate(), '', null, '通知公告菜单');
insert into sys_menu values('108',  '日志管理', '1',   '9', 'log',        '',                         '', '', 1, 0, 'M', '0', '0', '',                        'log',           'admin', sysdate(), '', null, '日志管理菜单');
insert into sys_menu values('109',  '在线用户', '2',   '1', 'online',     'monitor/online/index',     '', '', 1, 0, 'C', '0', '0', 'monitor:online:list',     'online',        'admin', sysdate(), '', null, '在线用户菜单');
insert into sys_menu values('110',  '定时任务', '2',   '2', 'job',        'monitor/job/index',        '', '', 1, 0, 'C', '0', '0', 'monitor:job:list',        'job',           'admin', sysdate(), '', null, '定时任务菜单');
insert into sys_menu values('111',  '数据监控', '2',   '3', 'druid',      'monitor/druid/index',      '', '', 1, 0, 'C', '0', '0', 'monitor:druid:list',      'druid',         'admin', sysdate(), '', null, '数据监控菜单');
insert into sys_menu values('112',  '服务监控', '2',   '4', 'server',     'monitor/server/index',     '', '', 1, 0, 'C', '0', '0', 'monitor:server:list',     'server',        'admin', sysdate(), '', null, '服务监控菜单');
insert into sys_menu values('113',  '缓存监控', '2',   '5', 'cache',      'monitor/cache/index',      '', '', 1, 0, 'C', '0', '0', 'monitor:cache:list',      'redis',         'admin', sysdate(), '', null, '缓存监控菜单');
insert into sys_menu values('114',  '缓存列表', '2',   '6', 'cacheList',  'monitor/cache/list',       '', '', 1, 0, 'C', '0', '0', 'monitor:cache:list',      'redis-list',    'admin', sysdate(), '', null, '缓存列表菜单');
insert into sys_menu values('115',  '表单构建', '3',   '1', 'build',      'tool/build/index',         '', '', 1, 0, 'C', '0', '0', 'tool:build:list',         'build',         'admin', sysdate(), '', null, '表单构建菜单');
insert into sys_menu values('116',  '代码生成', '3',   '2', 'gen',        'tool/gen/index',           '', '', 1, 0, 'C', '0', '0', 'tool:gen:list',           'code',          'admin', sysdate(), '', null, '代码生成菜单');
insert into sys_menu values('117',  '系统接口', '3',   '3', 'swagger',    'tool/swagger/index',       '', '', 1, 0, 'C', '0', '0', 'tool:swagger:list',       'swagger',       'admin', sysdate(), '', null, '系统接口菜单');
-- 三级菜单
insert into sys_menu values('500',  '操作日志', '108', '1', 'operlog',    'monitor/operlog/index',    '', '', 1, 0, 'C', '0', '0', 'monitor:operlog:list',    'operlog',          'admin', sysdate(), '', null, '操作日志菜单');
insert into sys_menu values('501',  '登录日志', '108', '2', 'logininfor', 'monitor/logininfor/index', '', '', 1, 0, 'C', '0', '0', 'monitor:logininfor:list', 'logininfor',    'admin', sysdate(), '', null, '登录日志菜单');
-- 用户管理按钮
insert into sys_menu values('1000', '用户查询', '100', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1001', '用户新增', '100', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1002', '用户修改', '100', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1003', '用户删除', '100', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:remove',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1004', '用户导出', '100', '5',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:export',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1005', '用户导入', '100', '6',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:import',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1006', '重置密码', '100', '7',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:resetPwd',       '#', 'admin', sysdate(), '', null, '');
-- 角色管理按钮
insert into sys_menu values('1007', '角色查询', '101', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1008', '角色新增', '101', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1009', '角色修改', '101', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1010', '角色删除', '101', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:remove',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1011', '角色导出', '101', '5',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:export',         '#', 'admin', sysdate(), '', null, '');
-- 菜单管理按钮
insert into sys_menu values('1012', '菜单查询', '102', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1013', '菜单新增', '102', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1014', '菜单修改', '102', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1015', '菜单删除', '102', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:remove',         '#', 'admin', sysdate(), '', null, '');
-- 部门管理按钮
insert into sys_menu values('1016', '部门查询', '103', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1017', '部门新增', '103', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1018', '部门修改', '103', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1019', '部门删除', '103', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:remove',         '#', 'admin', sysdate(), '', null, '');
-- 岗位管理按钮
insert into sys_menu values('1020', '岗位查询', '104', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1021', '岗位新增', '104', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1022', '岗位修改', '104', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1023', '岗位删除', '104', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:remove',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1024', '岗位导出', '104', '5',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:export',         '#', 'admin', sysdate(), '', null, '');
-- 字典管理按钮
insert into sys_menu values('1025', '字典查询', '105', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1026', '字典新增', '105', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1027', '字典修改', '105', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1028', '字典删除', '105', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:remove',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1029', '字典导出', '105', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:export',         '#', 'admin', sysdate(), '', null, '');
-- 参数设置按钮
insert into sys_menu values('1030', '参数查询', '106', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:query',        '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1031', '参数新增', '106', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:add',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1032', '参数修改', '106', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:edit',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1033', '参数删除', '106', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:remove',       '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1034', '参数导出', '106', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:export',       '#', 'admin', sysdate(), '', null, '');
-- 通知公告按钮
insert into sys_menu values('1035', '公告查询', '107', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:query',        '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1036', '公告新增', '107', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:add',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1037', '公告修改', '107', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:edit',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1038', '公告删除', '107', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:remove',       '#', 'admin', sysdate(), '', null, '');
-- 操作日志按钮
insert into sys_menu values('1039', '操作查询', '500', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:query',      '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1040', '操作删除', '500', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:remove',     '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1041', '日志导出', '500', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:export',     '#', 'admin', sysdate(), '', null, '');
-- 登录日志按钮
insert into sys_menu values('1042', '登录查询', '501', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:query',   '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1043', '登录删除', '501', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:remove',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1044', '日志导出', '501', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:export',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1045', '账户解锁', '501', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:unlock',  '#', 'admin', sysdate(), '', null, '');
-- 在线用户按钮
insert into sys_menu values('1046', '在线查询', '109', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:query',       '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1047', '批量强退', '109', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:batchLogout', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1048', '单条强退', '109', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:forceLogout', '#', 'admin', sysdate(), '', null, '');
-- 定时任务按钮
insert into sys_menu values('1049', '任务查询', '110', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1050', '任务新增', '110', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1051', '任务修改', '110', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1052', '任务删除', '110', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:remove',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1053', '状态修改', '110', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:changeStatus',   '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1054', '任务导出', '110', '6', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:export',         '#', 'admin', sysdate(), '', null, '');
-- 代码生成按钮
insert into sys_menu values('1055', '生成查询', '116', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:query',             '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1056', '生成修改', '116', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:edit',              '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1057', '生成删除', '116', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:remove',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1058', '导入代码', '116', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:import',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1059', '预览代码', '116', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:preview',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1060', '生成代码', '116', '6', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:code',              '#', 'admin', sysdate(), '', null, '');


-- ----------------------------
-- 6、用户和角色关联表  用户N-1角色
-- ----------------------------
drop table if exists sys_user_role;
create table sys_user_role (
  user_id   bigint(20) not null comment '用户ID',
  role_id   bigint(20) not null comment '角色ID',
  primary key(user_id, role_id)
) engine=innodb comment = '用户和角色关联表';

-- ----------------------------
-- 初始化-用户和角色关联表数据
-- ----------------------------
insert into sys_user_role values ('1', '1');
insert into sys_user_role values ('1', '9');
insert into sys_user_role values ('2', '8');
insert into sys_user_role values ('3', '3');
insert into sys_user_role values ('3', '4');
insert into sys_user_role values ('4', '4');
insert into sys_user_role values ('5', '6');
insert into sys_user_role values ('6', '5');
insert into sys_user_role values ('7', '5');
insert into sys_user_role values ('8', '7');
insert into sys_user_role values ('9', '10');


-- ----------------------------
-- 7、角色和菜单关联表  角色1-N菜单
-- ----------------------------
drop table if exists sys_role_menu;
create table sys_role_menu (
  role_id   bigint(20) not null comment '角色ID',
  menu_id   bigint(20) not null comment '菜单ID',
  primary key(role_id, menu_id)
) engine=innodb comment = '角色和菜单关联表';

-- ----------------------------
-- 初始化-角色和菜单关联表数据
-- ----------------------------
insert into sys_role_menu values ('2', '1');
insert into sys_role_menu values ('2', '2');
insert into sys_role_menu values ('2', '3');
insert into sys_role_menu values ('2', '100');
insert into sys_role_menu values ('2', '101');
insert into sys_role_menu values ('2', '102');
insert into sys_role_menu values ('2', '103');
insert into sys_role_menu values ('2', '104');
insert into sys_role_menu values ('2', '105');
insert into sys_role_menu values ('2', '106');
insert into sys_role_menu values ('2', '107');
insert into sys_role_menu values ('2', '108');
insert into sys_role_menu values ('2', '109');
insert into sys_role_menu values ('2', '110');
insert into sys_role_menu values ('2', '111');
insert into sys_role_menu values ('2', '112');
insert into sys_role_menu values ('2', '113');
insert into sys_role_menu values ('2', '114');
insert into sys_role_menu values ('2', '115');
insert into sys_role_menu values ('2', '116');
insert into sys_role_menu values ('2', '117');
insert into sys_role_menu values ('2', '500');
insert into sys_role_menu values ('2', '501');
insert into sys_role_menu values ('2', '1000');
insert into sys_role_menu values ('2', '1001');
insert into sys_role_menu values ('2', '1002');
insert into sys_role_menu values ('2', '1003');
insert into sys_role_menu values ('2', '1004');
insert into sys_role_menu values ('2', '1005');
insert into sys_role_menu values ('2', '1006');
insert into sys_role_menu values ('2', '1007');
insert into sys_role_menu values ('2', '1008');
insert into sys_role_menu values ('2', '1009');
insert into sys_role_menu values ('2', '1010');
insert into sys_role_menu values ('2', '1011');
insert into sys_role_menu values ('2', '1012');
insert into sys_role_menu values ('2', '1013');
insert into sys_role_menu values ('2', '1014');
insert into sys_role_menu values ('2', '1015');
insert into sys_role_menu values ('2', '1016');
insert into sys_role_menu values ('2', '1017');
insert into sys_role_menu values ('2', '1018');
insert into sys_role_menu values ('2', '1019');
insert into sys_role_menu values ('2', '1020');
insert into sys_role_menu values ('2', '1021');
insert into sys_role_menu values ('2', '1022');
insert into sys_role_menu values ('2', '1023');
insert into sys_role_menu values ('2', '1024');
insert into sys_role_menu values ('2', '1025');
insert into sys_role_menu values ('2', '1026');
insert into sys_role_menu values ('2', '1027');
insert into sys_role_menu values ('2', '1028');
insert into sys_role_menu values ('2', '1029');
insert into sys_role_menu values ('2', '1030');
insert into sys_role_menu values ('2', '1031');
insert into sys_role_menu values ('2', '1032');
insert into sys_role_menu values ('2', '1033');
insert into sys_role_menu values ('2', '1034');
insert into sys_role_menu values ('2', '1035');
insert into sys_role_menu values ('2', '1036');
insert into sys_role_menu values ('2', '1037');
insert into sys_role_menu values ('2', '1038');
insert into sys_role_menu values ('2', '1039');
insert into sys_role_menu values ('2', '1040');
insert into sys_role_menu values ('2', '1041');
insert into sys_role_menu values ('2', '1042');
insert into sys_role_menu values ('2', '1043');
insert into sys_role_menu values ('2', '1044');
insert into sys_role_menu values ('2', '1045');
insert into sys_role_menu values ('2', '1046');
insert into sys_role_menu values ('2', '1047');
insert into sys_role_menu values ('2', '1048');
insert into sys_role_menu values ('2', '1049');
insert into sys_role_menu values ('2', '1050');
insert into sys_role_menu values ('2', '1051');
insert into sys_role_menu values ('2', '1052');
insert into sys_role_menu values ('2', '1053');
insert into sys_role_menu values ('2', '1054');
insert into sys_role_menu values ('2', '1055');
insert into sys_role_menu values ('2', '1056');
insert into sys_role_menu values ('2', '1057');
insert into sys_role_menu values ('2', '1058');
insert into sys_role_menu values ('2', '1059');
insert into sys_role_menu values ('2', '1060');
-- 项目经理角色沿用开发者角色的菜单集合
insert into sys_role_menu (role_id, menu_id)
  select '3', menu_id from sys_role_menu where role_id = '2';

-- ----------------------------
-- 8、角色和部门关联表  角色1-N部门
-- ----------------------------
drop table if exists sys_role_dept;
create table sys_role_dept (
  role_id   bigint(20) not null comment '角色ID',
  dept_id   bigint(20) not null comment '部门ID',
  primary key(role_id, dept_id)
) engine=innodb comment = '角色和部门关联表';

-- ----------------------------
-- 初始化-角色和部门关联表数据
-- ----------------------------
insert into sys_role_dept values ('2', '100');
insert into sys_role_dept values ('2', '101');
insert into sys_role_dept values ('2', '105');


-- ----------------------------
-- 9、用户与岗位关联表  用户1-N岗位
-- ----------------------------
drop table if exists sys_user_post;
create table sys_user_post
(
  user_id   bigint(20) not null comment '用户ID',
  post_id   bigint(20) not null comment '岗位ID',
  primary key (user_id, post_id)
) engine=innodb comment = '用户与岗位关联表';

-- ----------------------------
-- 初始化-用户与岗位关联表数据
-- ----------------------------
insert into sys_user_post values ('1', '1');
insert into sys_user_post values ('2', '4');
insert into sys_user_post values ('3', '2');
insert into sys_user_post values ('4', '4');


-- ----------------------------
-- 10、操作日志记录
-- ----------------------------
drop table if exists sys_oper_log;
create table sys_oper_log (
  oper_id           bigint(20)      not null auto_increment    comment '日志主键',
  title             varchar(50)     default ''                 comment '模块标题',
  business_type     int(2)          default 0                  comment '业务类型（0其它 1新增 2修改 3删除）',
  method            varchar(200)    default ''                 comment '方法名称',
  request_method    varchar(10)     default ''                 comment '请求方式',
  operator_type     int(1)          default 0                  comment '操作类别（0其它 1后台用户 2手机端用户）',
  oper_name         varchar(50)     default ''                 comment '操作人员',
  dept_name         varchar(50)     default ''                 comment '部门名称',
  oper_url          varchar(255)    default ''                 comment '请求URL',
  oper_ip           varchar(128)    default ''                 comment '主机地址',
  oper_location     varchar(255)    default ''                 comment '操作地点',
  oper_param        varchar(2000)   default ''                 comment '请求参数',
  json_result       varchar(2000)   default ''                 comment '返回参数',
  status            int(1)          default 0                  comment '操作状态（0正常 1异常）',
  error_msg         varchar(2000)   default ''                 comment '错误消息',
  oper_time         datetime                                   comment '操作时间',
  cost_time         bigint(20)      default 0                  comment '消耗时间',
  primary key (oper_id),
  key idx_sys_oper_log_bt (business_type),
  key idx_sys_oper_log_s  (status),
  key idx_sys_oper_log_ot (oper_time)
) engine=innodb auto_increment=100 comment = '操作日志记录';


-- ----------------------------
-- 11、字典类型表
-- ----------------------------
drop table if exists sys_dict_type;
create table sys_dict_type
(
  dict_id          bigint(20)      not null auto_increment    comment '字典主键',
  dict_name        varchar(100)    default ''                 comment '字典名称',
  dict_type        varchar(100)    default ''                 comment '字典类型',
  status           char(1)         default '0'                comment '状态（0正常 1停用）',
  create_by        varchar(64)     default ''                 comment '创建者',
  create_time      datetime                                   comment '创建时间',
  update_by        varchar(64)     default ''                 comment '更新者',
  update_time      datetime                                   comment '更新时间',
  remark           varchar(500)    default null               comment '备注',
  primary key (dict_id),
  unique (dict_type)
) engine=innodb auto_increment=100 comment = '字典类型表';

insert into sys_dict_type values(1,  '用户性别', 'sys_user_sex',        '0', 'admin', sysdate(), '', null, '用户性别列表');
insert into sys_dict_type values(2,  '菜单状态', 'sys_show_hide',       '0', 'admin', sysdate(), '', null, '菜单状态列表');
insert into sys_dict_type values(3,  '系统开关', 'sys_normal_disable',  '0', 'admin', sysdate(), '', null, '系统开关列表');
insert into sys_dict_type values(4,  '任务状态', 'sys_job_status',      '0', 'admin', sysdate(), '', null, '任务状态列表');
insert into sys_dict_type values(5,  '任务分组', 'sys_job_group',       '0', 'admin', sysdate(), '', null, '任务分组列表');
insert into sys_dict_type values(6,  '系统是否', 'sys_yes_no',          '0', 'admin', sysdate(), '', null, '系统是否列表');
insert into sys_dict_type values(7,  '通知类型', 'sys_notice_type',     '0', 'admin', sysdate(), '', null, '通知类型列表');
insert into sys_dict_type values(8,  '通知状态', 'sys_notice_status',   '0', 'admin', sysdate(), '', null, '通知状态列表');
insert into sys_dict_type values(9,  '操作类型', 'sys_oper_type',       '0', 'admin', sysdate(), '', null, '操作类型列表');
insert into sys_dict_type values(10, '系统状态', 'sys_common_status',   '0', 'admin', sysdate(), '', null, '登录状态列表');


-- ----------------------------
-- 12、字典数据表
-- ----------------------------
drop table if exists sys_dict_data;
create table sys_dict_data
(
  dict_code        bigint(20)      not null auto_increment    comment '字典编码',
  dict_sort        int(4)          default 0                  comment '字典排序',
  dict_label       varchar(100)    default ''                 comment '字典标签',
  dict_value       varchar(100)    default ''                 comment '字典键值',
  dict_type        varchar(100)    default ''                 comment '字典类型',
  css_class        varchar(100)    default null               comment '样式属性（其他样式扩展）',
  list_class       varchar(100)    default null               comment '表格回显样式',
  is_default       char(1)         default 'N'                comment '是否默认（Y是 N否）',
  status           char(1)         default '0'                comment '状态（0正常 1停用）',
  create_by        varchar(64)     default ''                 comment '创建者',
  create_time      datetime                                   comment '创建时间',
  update_by        varchar(64)     default ''                 comment '更新者',
  update_time      datetime                                   comment '更新时间',
  remark           varchar(500)    default null               comment '备注',
  primary key (dict_code),
  unique key uk_dict_type_value (dict_type, dict_value)
) engine=innodb auto_increment=100 comment = '字典数据表';

insert into sys_dict_data values(1,  1,  '男',       '0',       'sys_user_sex',        '',   '',        'Y', '0', 'admin', sysdate(), '', null, '性别男');
insert into sys_dict_data values(2,  2,  '女',       '1',       'sys_user_sex',        '',   '',        'N', '0', 'admin', sysdate(), '', null, '性别女');
insert into sys_dict_data values(3,  3,  '未知',     '2',       'sys_user_sex',        '',   '',        'N', '0', 'admin', sysdate(), '', null, '性别未知');
insert into sys_dict_data values(4,  1,  '显示',     '0',       'sys_show_hide',       '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, '显示菜单');
insert into sys_dict_data values(5,  2,  '隐藏',     '1',       'sys_show_hide',       '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '隐藏菜单');
insert into sys_dict_data values(6,  1,  '正常',     '0',       'sys_normal_disable',  '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, '正常状态');
insert into sys_dict_data values(7,  2,  '停用',     '1',       'sys_normal_disable',  '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '停用状态');
insert into sys_dict_data values(8,  1,  '正常',     '0',       'sys_job_status',      '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, '正常状态');
insert into sys_dict_data values(9,  2,  '暂停',     '1',       'sys_job_status',      '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '停用状态');
insert into sys_dict_data values(10, 1,  '默认',     'DEFAULT', 'sys_job_group',       '',   '',        'Y', '0', 'admin', sysdate(), '', null, '默认分组');
insert into sys_dict_data values(11, 2,  '系统',     'SYSTEM',  'sys_job_group',       '',   '',        'N', '0', 'admin', sysdate(), '', null, '系统分组');
insert into sys_dict_data values(12, 1,  '是',       'Y',       'sys_yes_no',          '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, '系统默认是');
insert into sys_dict_data values(13, 2,  '否',       'N',       'sys_yes_no',          '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '系统默认否');
insert into sys_dict_data values(14, 1,  '通知',     '1',       'sys_notice_type',     '',   'warning', 'Y', '0', 'admin', sysdate(), '', null, '通知');
insert into sys_dict_data values(15, 2,  '公告',     '2',       'sys_notice_type',     '',   'success', 'N', '0', 'admin', sysdate(), '', null, '公告');
insert into sys_dict_data values(16, 1,  '正常',     '0',       'sys_notice_status',   '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, '正常状态');
insert into sys_dict_data values(17, 2,  '关闭',     '1',       'sys_notice_status',   '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '关闭状态');
insert into sys_dict_data values(18, 99, '其他',     '0',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', sysdate(), '', null, '其他操作');
insert into sys_dict_data values(19, 1,  '新增',     '1',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', sysdate(), '', null, '新增操作');
insert into sys_dict_data values(20, 2,  '修改',     '2',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', sysdate(), '', null, '修改操作');
insert into sys_dict_data values(21, 3,  '删除',     '3',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '删除操作');
insert into sys_dict_data values(22, 4,  '授权',     '4',       'sys_oper_type',       '',   'primary', 'N', '0', 'admin', sysdate(), '', null, '授权操作');
insert into sys_dict_data values(23, 5,  '导出',     '5',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', sysdate(), '', null, '导出操作');
insert into sys_dict_data values(24, 6,  '导入',     '6',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', sysdate(), '', null, '导入操作');
insert into sys_dict_data values(25, 7,  '强退',     '7',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '强退操作');
insert into sys_dict_data values(26, 8,  '生成代码', '8',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', sysdate(), '', null, '生成操作');
insert into sys_dict_data values(27, 9,  '清空数据', '9',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '清空操作');
insert into sys_dict_data values(28, 1,  '成功',     '0',       'sys_common_status',   '',   'primary', 'N', '0', 'admin', sysdate(), '', null, '正常状态');
insert into sys_dict_data values(29, 2,  '失败',     '1',       'sys_common_status',   '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '停用状态');


-- ----------------------------
-- 13、参数配置表
-- ----------------------------
drop table if exists sys_config;
create table sys_config (
  config_id         int(5)          not null auto_increment    comment '参数主键',
  config_name       varchar(100)    default ''                 comment '参数名称',
  config_key        varchar(100)    default ''                 comment '参数键名',
  config_value      varchar(500)    default ''                 comment '参数键值',
  config_type       char(1)         default 'N'                comment '系统内置（Y是 N否）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default null               comment '备注',
  primary key (config_id)
) engine=innodb auto_increment=100 comment = '参数配置表';

insert into sys_config values(1, '主框架页-默认皮肤样式名称',     'sys.index.skinName',               'skin-blue',     'Y', 'admin', sysdate(), '', null, '蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow' );
insert into sys_config values(2, '用户管理-账号初始密码',         'sys.user.initPassword',            '123456',        'Y', 'admin', sysdate(), '', null, '初始化密码 123456' );
insert into sys_config values(3, '主框架页-侧边栏主题',           'sys.index.sideTheme',              'theme-dark',    'Y', 'admin', sysdate(), '', null, '深色主题theme-dark，浅色主题theme-light' );
insert into sys_config values(4, '账号自助-验证码开关',           'sys.account.captchaEnabled',       'true',          'Y', 'admin', sysdate(), '', null, '是否开启验证码功能（true开启，false关闭）');
insert into sys_config values(5, '账号自助-是否开启用户注册功能', 'sys.account.registerUser',         'false',         'Y', 'admin', sysdate(), '', null, '是否开启注册用户功能（true开启，false关闭）');
insert into sys_config values(6, '用户登录-黑名单列表',           'sys.login.blackIPList',            '',              'Y', 'admin', sysdate(), '', null, '设置登录IP黑名单限制，多个匹配项以;分隔，支持匹配（*通配、网段）');
insert into sys_config values(7, '用户管理-初始密码修改策略',     'sys.account.initPasswordModify',   '1',             'Y', 'admin', sysdate(), '', null, '0：初始密码修改策略关闭，没有任何提示，1：提醒用户，如果未修改初始密码，则在登录时就会提醒修改密码对话框');
insert into sys_config values(8, '用户管理-账号密码更新周期',     'sys.account.passwordValidateDays', '0',             'Y', 'admin', sysdate(), '', null, '密码更新周期（填写数字，数据初始化值为0不限制，若修改必须为大于0小于365的正整数），如果超过这个周期登录系统时，则在登录时就会提醒修改密码对话框');
insert into sys_config values(9, '用户管理-密码字符范围',         'sys.account.chrtype',              '0',             'Y', 'admin', sysdate(), '', null, '默认任意字符范围，0任意（密码可以输入任意字符），1数字（密码只能为0-9数字），2英文字母（密码只能为a-z和A-Z字母），3字母和数字（密码必须包含字母，数字）,4字母数字和特殊字符（目前支持的特殊字符包括：~!@#$%^&*()-=_+）');


-- ----------------------------
-- 14、系统访问记录
-- ----------------------------
drop table if exists sys_logininfor;
create table sys_logininfor (
  info_id        bigint(20)     not null auto_increment   comment '访问ID',
  user_name      varchar(50)    default ''                comment '用户账号',
  ipaddr         varchar(128)   default ''                comment '登录IP地址',
  login_location varchar(255)   default ''                comment '登录地点',
  browser        varchar(50)    default ''                comment '浏览器类型',
  os             varchar(50)    default ''                comment '操作系统',
  status         char(1)        default '0'               comment '登录状态（0成功 1失败）',
  msg            varchar(255)   default ''                comment '提示消息',
  login_time     datetime                                 comment '访问时间',
  primary key (info_id),
  key idx_sys_logininfor_s  (status),
  key idx_sys_logininfor_lt (login_time)
) engine=innodb auto_increment=100 comment = '系统访问记录';


-- ----------------------------
-- 15、定时任务调度表
-- ----------------------------
drop table if exists sys_job;
create table sys_job (
  job_id              bigint(20)    not null auto_increment    comment '任务ID',
  job_name            varchar(64)   default ''                 comment '任务名称',
  job_group           varchar(64)   default 'DEFAULT'          comment '任务组名',
  invoke_target       varchar(500)  not null                   comment '调用目标字符串',
  cron_expression     varchar(255)  default ''                 comment 'cron执行表达式',
  misfire_policy      varchar(20)   default '3'                comment '计划执行错误策略（1立即执行 2执行一次 3放弃执行）',
  concurrent          char(1)       default '1'                comment '是否并发执行（0允许 1禁止）',
  status              char(1)       default '0'                comment '状态（0正常 1暂停）',
  create_by           varchar(64)   default ''                 comment '创建者',
  create_time         datetime                                 comment '创建时间',
  update_by           varchar(64)   default ''                 comment '更新者',
  update_time         datetime                                 comment '更新时间',
  remark              varchar(500)  default ''                 comment '备注信息',
  primary key (job_id, job_name, job_group)
) engine=innodb auto_increment=100 comment = '定时任务调度表';

-- [基础数据库] 演示任务数据（sys_job）仅在 全量数据库(full/) 中, 此处不导入


-- ----------------------------
-- 16、定时任务调度日志表
-- ----------------------------
drop table if exists sys_job_log;
create table sys_job_log (
  job_log_id          bigint(20)     not null auto_increment    comment '任务日志ID',
  job_name            varchar(64)    not null                   comment '任务名称',
  job_group           varchar(64)    not null                   comment '任务组名',
  invoke_target       varchar(500)   not null                   comment '调用目标字符串',
  job_message         varchar(500)                              comment '日志信息',
  status              char(1)        default '0'                comment '执行状态（0正常 1失败）',
  exception_info      varchar(2000)  default ''                 comment '异常信息',
  start_time          datetime                                  comment '执行开始时间',
  end_time            datetime                                  comment '执行结束时间',
  create_time         datetime                                  comment '创建时间',
  primary key (job_log_id)
) engine=innodb comment = '定时任务调度日志表';


-- ----------------------------
-- 17、通知公告表
-- ----------------------------
drop table if exists sys_notice;
create table sys_notice (
  notice_id         int(4)          not null auto_increment    comment '公告ID',
  notice_title      varchar(50)     not null                   comment '公告标题',
  notice_type       char(1)         not null                   comment '公告类型（1通知 2公告）',
  notice_content    longblob        default null               comment '公告内容',
  status            char(1)         default '0'                comment '公告状态（0正常 1关闭）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(255)    default null               comment '备注',
  primary key (notice_id)
) engine=innodb auto_increment=10 comment = '通知公告表';

-- ----------------------------
-- 初始化-公告信息表数据
-- ----------------------------
insert into sys_notice values('1', '图灵软件工厂 V2.6.0 版本发布通知', '2', '<p>平台已于 2026-12-05 发布 V2.6.0 版本，新增流程委托与工作台待办聚合，详情见版本说明。</p>', '0', 'admin', sysdate(), '', null, '管理员');
insert into sys_notice values('2', '关于平台例行维护的通知', '1', '<p>为保障系统稳定运行，平台每周六 00:00-04:00 进行例行维护，请提前安排相关工作。</p>', '0', 'admin', sysdate(), '', null, '管理员');
insert into sys_notice values('3', '2027 年元旦假期值班安排', '1', '<p>2027 年 1 月 1 日至 1 月 3 日放假调休，假期值班表已发布在综合管理部公告栏，请值班同事按时到岗。</p>', '0', 'admin', sysdate(), '', null, '管理员');


-- ----------------------------
-- 18、公告已读记录表
-- ----------------------------
drop table if exists sys_notice_read;
create table sys_notice_read (
  read_id          bigint(20)       not null auto_increment    comment '已读主键',
  notice_id        int(4)           not null                   comment '公告id',
  user_id          bigint(20)       not null                   comment '用户id',
  read_time        datetime         not null                   comment '阅读时间',
  primary key (read_id),
  unique key uk_user_notice (user_id, notice_id)   comment '同一用户同一公告只记录一次'
) engine=innodb auto_increment=1 comment='公告已读记录表';


-- ----------------------------
-- 19、代码生成业务表
-- ----------------------------
drop table if exists gen_table;
create table gen_table (
  table_id          bigint(20)      not null auto_increment    comment '编号',
  table_name        varchar(200)    default ''                 comment '表名称',
  table_comment     varchar(500)    default ''                 comment '表描述',
  sub_table_name    varchar(64)     default null               comment '关联子表的表名',
  sub_table_fk_name varchar(64)     default null               comment '子表关联的外键名',
  class_name        varchar(100)    default ''                 comment '实体类名称',
  tpl_category      varchar(200)    default 'crud'             comment '使用的模板（crud单表操作 tree树表操作）',
  tpl_web_type      varchar(30)     default ''                 comment '前端模板类型（element-ui模版 element-plus模版）',
  package_name      varchar(100)                               comment '生成包路径',
  module_name       varchar(30)                                comment '生成模块名',
  business_name     varchar(30)                                comment '生成业务名',
  function_name     varchar(50)                                comment '生成功能名',
  function_author   varchar(50)                                comment '生成功能作者',
  form_col_num      int(1)          default 1                  comment '表单布局（单列 双列 三列）',
  gen_type          char(1)         default '0'                comment '生成代码方式（0zip压缩包 1自定义路径）',
  gen_path          varchar(200)    default '/'                comment '生成路径（不填默认项目路径）',
  options           varchar(1000)                              comment '其它生成选项',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time 	    datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default null               comment '备注',
  primary key (table_id)
) engine=innodb auto_increment=1 comment = '代码生成业务表';


-- ----------------------------
-- 20、代码生成业务表字段
-- ----------------------------
drop table if exists gen_table_column;
create table gen_table_column (
  column_id         bigint(20)      not null auto_increment    comment '编号',
  table_id          bigint(20)                                 comment '归属表编号',
  column_name       varchar(200)                               comment '列名称',
  column_comment    varchar(500)                               comment '列描述',
  column_type       varchar(100)                               comment '列类型',
  java_type         varchar(500)                               comment 'JAVA类型',
  java_field        varchar(200)                               comment 'JAVA字段名',
  is_pk             char(1)                                    comment '是否主键（1是）',
  is_increment      char(1)                                    comment '是否自增（1是）',
  is_required       char(1)                                    comment '是否必填（1是）',
  is_insert         char(1)                                    comment '是否为插入字段（1是）',
  is_edit           char(1)                                    comment '是否编辑字段（1是）',
  is_list           char(1)                                    comment '是否列表字段（1是）',
  is_query          char(1)                                    comment '是否查询字段（1是）',
  query_type        varchar(200)    default 'EQ'               comment '查询方式（等于、不等于、大于、小于、范围）',
  html_type         varchar(200)                               comment '显示类型（文本框、文本域、下拉框、复选框、单选框、日期控件）',
  dict_type         varchar(200)    default ''                 comment '字典类型',
  sort              int                                        comment '排序',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time 	    datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  primary key (column_id)
) engine=innodb auto_increment=1 comment = '代码生成业务表字段';

-- ----------------------------
-- 21、测试菜单-单表
-- ----------------------------
drop table if exists test_demo;
create table test_demo (
  id            bigint(20)      not null auto_increment    comment '主键',
  dept_id       bigint(20)      default null               comment '部门ID',
  user_id       bigint(20)      default null               comment '用户ID',
  order_num     int(4)          default 0                  comment '显示顺序',
  test_key      varchar(100)    not null                   comment '键名',
  value         varchar(500)    default ''                 comment '键值',
  create_by     varchar(64)     default ''                 comment '创建者',
  create_time   datetime                                   comment '创建时间',
  update_by     varchar(64)     default ''                 comment '更新者',
  update_time   datetime                                   comment '更新时间',
  primary key (id)
) engine=innodb auto_increment=1 comment = '测试单表';

-- [基础数据库] 演示/业务数据仅在 全量数据库(full/) 中, 此处不导入

-- ----------------------------
-- 22、测试菜单-树表
-- ----------------------------
drop table if exists test_tree;
create table test_tree (
  id            bigint(20)      not null auto_increment    comment '主键',
  parent_id     bigint(20)      default 0                  comment '父节点ID',
  dept_id       bigint(20)      default null               comment '部门ID',
  user_id       bigint(20)      default null               comment '用户ID',
  tree_name     varchar(100)    not null                   comment '节点名称',
  create_by     varchar(64)     default ''                 comment '创建者',
  create_time   datetime                                   comment '创建时间',
  update_by     varchar(64)     default ''                 comment '更新者',
  update_time   datetime                                   comment '更新时间',
  primary key (id)
) engine=innodb auto_increment=1 comment = '测试树表';

-- [基础数据库] 演示/业务数据仅在 全量数据库(full/) 中, 此处不导入

-- ----------------------------
-- 23、测试菜单-搜索
-- ----------------------------
drop table if exists test_search;
create table test_search (
  id            bigint(20)      not null auto_increment    comment '主键',
  search_key    varchar(64)     not null                   comment '事项编号',
  subject       varchar(200)    not null                   comment '事项主题',
  category      varchar(32)     default null               comment '事项类别',
  level         char(1)         default '0'                comment '优先级',
  status        char(1)         default '0'                comment '状态',
  source        varchar(32)     default null               comment '来源',
  region        varchar(32)     default null               comment '所属地区',
  dept_id       bigint(20)      default null               comment '所属部门',
  user_id       bigint(20)      default null               comment '负责人',
  amount        decimal(12,2)   default 0.00               comment '金额',
  score         int(4)          default 0                  comment '评分',
  urgent        char(1)         default '0'                comment '是否紧急',
  tags          varchar(200)    default ''                 comment '标签',
  create_by     varchar(64)     default ''                 comment '创建者',
  create_time   datetime                                   comment '创建时间',
  update_by     varchar(64)     default ''                 comment '更新者',
  update_time   datetime                                   comment '更新时间',
  primary key (id),
  key idx_test_search_key (search_key)
) engine=innodb auto_increment=1 comment = '测试搜索';

-- [基础数据库] 演示/业务数据仅在 全量数据库(full/) 中, 此处不导入

-- ----------------------------
-- 24、测试菜单-主从(订单)
-- ----------------------------
drop table if exists test_order;
create table test_order (
  id            bigint(20)      not null auto_increment    comment '主键',
  order_no      varchar(32)     not null                   comment '订单编号',
  title         varchar(128)    not null                   comment '订单标题',
  supplier      varchar(128)    default null               comment '供应商',
  order_date    date            default null               comment '下单日期',
  status        char(1)         default '0'                comment '状态',
  total_amount  decimal(14,2)   default 0.00               comment '订单总额',
  remark        varchar(500)    default null               comment '备注',
  create_by     varchar(64)     default ''                 comment '创建者',
  create_time   datetime                                   comment '创建时间',
  update_by     varchar(64)     default ''                 comment '更新者',
  update_time   datetime                                   comment '更新时间',
  primary key (id),
  key idx_test_order_no (order_no)
) engine=innodb auto_increment=1 comment = '测试主从-订单';

-- [基础数据库] 演示/业务数据仅在 全量数据库(full/) 中, 此处不导入

drop table if exists test_order_item;
create table test_order_item (
  id            bigint(20)      not null auto_increment    comment '主键',
  order_id      bigint(20)      not null                   comment '订单ID',
  product_name  varchar(128)    not null                   comment '商品名称',
  spec          varchar(200)    default null               comment '规格型号',
  quantity      int(8)          default 0                  comment '数量',
  price         decimal(12,2)   default 0.00               comment '单价',
  amount        decimal(14,2)   default 0.00               comment '金额',
  sort          int(4)          default 0                  comment '排序',
  create_by     varchar(64)     default ''                 comment '创建者',
  create_time   datetime                                   comment '创建时间',
  primary key (id),
  key idx_test_order_item_order (order_id)
) engine=innodb auto_increment=1 comment = '测试主从-订单明细';

-- [基础数据库] 演示/业务数据仅在 全量数据库(full/) 中, 此处不导入

-- ----------------------------
-- 25、测试菜单-复杂表单(合同)
-- ----------------------------
drop table if exists test_contract;
create table test_contract (
  id                   bigint(20)      not null auto_increment    comment '主键',
  contract_no          varchar(32)     not null                   comment '合同编号',
  contract_name        varchar(128)    not null                   comment '合同名称',
  contract_type        varchar(32)     default null               comment '合同类型',
  contract_status      char(1)         default '0'                comment '合同状态',
  sign_date            date            default null               comment '签订日期',
  effective_date       date            default null               comment '生效日期',
  expire_date          date            default null               comment '到期日期',
  sign_dept_id         bigint(20)      default null               comment '签约部门',
  signer_user_id       bigint(20)      default null               comment '签约人',
  contact_phone        varchar(20)     default null               comment '联系电话',
  partner_name         varchar(128)    default null               comment '对方单位',
  partner_contact      varchar(64)     default null               comment '对方联系人',
  partner_phone        varchar(20)     default null               comment '对方电话',
  contract_source      varchar(32)     default null               comment '合同来源',
  amount               decimal(14,2)   default 0.00               comment '合同金额',
  tax_rate             decimal(5,2)    default 0.00               comment '税率(%)',
  tax_amount           decimal(14,2)   default 0.00               comment '含税金额',
  payment_method       varchar(32)     default null               comment '付款方式',
  payment_cycle        varchar(32)     default null               comment '付款周期',
  first_payment_ratio  decimal(5,2)    default 0.00               comment '首付款比例(%)',
  warranty_ratio       decimal(5,2)    default 0.00               comment '质保金比例(%)',
  invoice_type         varchar(32)     default null               comment '发票类型',
  perform_status       char(1)         default '0'                comment '履约状态',
  perform_user_id      bigint(20)      default null               comment '履约负责人',
  project_name         varchar(128)    default null               comment '关联项目',
  accept_method        varchar(32)     default null               comment '验收方式',
  risk_level           char(1)         default '0'                comment '风险等级',
  archive_no           varchar(64)     default null               comment '归档编号',
  archive_date         date            default null               comment '归档日期',
  renew_flag           char(1)         default '0'                comment '是否续签',
  renew_remind_date    date            default null               comment '续签提醒日期',
  attachment_desc      varchar(255)    default null               comment '附件说明',
  remark               varchar(500)    default null               comment '备注',
  create_by            varchar(64)     default ''                 comment '创建者',
  create_time          datetime                                   comment '创建时间',
  update_by            varchar(64)     default ''                 comment '更新者',
  update_time          datetime                                   comment '更新时间',
  primary key (id),
  key idx_test_contract_no (contract_no)
) engine=innodb auto_increment=1 comment = '测试复杂表单-合同';

-- [基础数据库] 演示/业务数据仅在 全量数据库(full/) 中, 此处不导入

-- ----------------------------
-- 26、采购申请(业务单据驱动审批流程演示)
-- ----------------------------
drop table if exists biz_purchase_request;
create table biz_purchase_request (
  id                   bigint(20)      not null auto_increment    comment '主键',
  request_no           varchar(32)     not null                   comment '采购单号',
  title                varchar(100)    not null                   comment '标题',
  category             varchar(20)     default null               comment '采购类别',
  amount               decimal(12,2)   not null default 0.00      comment '采购金额(元)',
  supplier             varchar(100)    default null               comment '供应商',
  reason               varchar(500)    default null               comment '申请事由',
  applicant_id         bigint(20)      default null               comment '申请人ID',
  applicant_name       varchar(64)     default null               comment '申请人',
  dept_name            varchar(64)     default null               comment '申请部门',
  process_instance_id  varchar(64)     default null               comment '流程实例ID',
  status               char(1)         default '0'                comment '状态(0草稿 1审批中 2已通过 3已终止)',
  budget_opinion       varchar(500)    default null               comment '财务核减意见(可写页签)',
  budget_check_by      varchar(64)     default null               comment '财务确认人用户ID',
  budget_check_time    datetime        default null               comment '财务确认时间',
  del_flag             char(1)         default '0'                comment '删除标志(0存在 2删除)',
  create_by            varchar(64)     default ''                 comment '创建者',
  create_time          datetime                                   comment '创建时间',
  update_by            varchar(64)     default ''                 comment '更新者',
  update_time          datetime                                   comment '更新时间',
  remark               varchar(500)    default null               comment '备注',
  primary key (id),
  unique key uk_biz_purchase_request_no (request_no),
  key idx_biz_purchase_process (process_instance_id)
) engine=innodb auto_increment=1 comment = '采购申请';

-- ----------------------------
-- 27、流程抄送(任务级抄送记录,一人一条)
-- ----------------------------
drop table if exists flow_cc;
create table flow_cc (
  id            bigint(20)      not null auto_increment    comment '主键',
  instance_id   varchar(64)     not null                   comment '流程实例ID',
  process_name  varchar(128)    default null               comment '流程名称(发送时快照)',
  business_key  varchar(64)     default null               comment '业务单号(发送时快照)',
  task_id       varchar(64)     default null               comment '来源任务ID',
  node_name     varchar(128)    default null               comment '抄送节点名称',
  sender        varchar(64)     not null                   comment '发送人登录名',
  receiver      varchar(64)     not null                   comment '接收人登录名',
  content       varchar(500)    default null               comment '抄送说明',
  read_flag     char(1)         default '0'                comment '已读标志(0未读 1已读)',
  read_time     datetime        default null               comment '阅读时间',
  create_time   datetime        default null               comment '抄送时间',
  primary key (id),
  key idx_flow_cc_receiver (receiver, read_flag),
  key idx_flow_cc_instance (instance_id)
) engine=innodb auto_increment=1 comment = '流程抄送';

-- ----------------------------
-- 28、流程通知(催办消息,一人一条)
-- ----------------------------
drop table if exists flow_notify;
create table flow_notify (
  id            bigint(20)      not null auto_increment    comment '主键',
  instance_id   varchar(64)     not null                   comment '流程实例ID',
  process_name  varchar(128)    default null               comment '流程名称(发送时快照)',
  business_key  varchar(64)     default null               comment '业务单号(发送时快照)',
  node_name     varchar(128)    default null               comment '节点名称(多节点逗号分隔)',
  sender        varchar(64)     not null                   comment '发送人(催办人)',
  receiver      varchar(64)     not null                   comment '接收人登录名',
  content       varchar(500)    default null               comment '通知内容',
  read_flag     char(1)         default '0'                comment '已读标志(0未读 1已读)',
  read_time     datetime        default null               comment '阅读时间',
  create_time   datetime        default null               comment '发送时间',
  primary key (id),
  key idx_flow_notify_receiver (receiver, read_flag),
  key idx_flow_notify_instance (instance_id)
) engine=innodb auto_increment=1 comment = '流程通知(催办)';

-- ----------------------------
-- 29、流程审批附件(任务级上传,实例级共享)
-- ----------------------------
drop table if exists flow_attachment;
create table flow_attachment (
  id            bigint(20)      not null auto_increment    comment '主键',
  instance_id   varchar(64)     not null                   comment '流程实例ID',
  task_id       varchar(64)     default null               comment '来源任务ID',
  process_name  varchar(128)    default null               comment '流程名称(上传时快照)',
  business_key  varchar(64)     default null               comment '业务单号(上传时快照)',
  node_name     varchar(128)    default null               comment '节点名称',
  file_name     varchar(255)    not null                   comment '原始文件名',
  file_path     varchar(500)    not null                   comment '存储路径(/profile/flow/...)',
  file_size     bigint(20)      default 0                  comment '文件大小(字节)',
  content_type  varchar(128)    default null               comment '文件类型(MIME)',
  uploader      varchar(64)     not null                   comment '上传人登录名',
  create_time   datetime        default null               comment '上传时间',
  primary key (id),
  key idx_flow_attachment_instance (instance_id)
) engine=innodb auto_increment=1 comment = '流程审批附件';

-- ============================================================
-- Quartz 定时任务表（两库共用）
-- ============================================================

DROP TABLE IF EXISTS QRTZ_FIRED_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_PAUSED_TRIGGER_GRPS;
DROP TABLE IF EXISTS QRTZ_SCHEDULER_STATE;
DROP TABLE IF EXISTS QRTZ_LOCKS;
DROP TABLE IF EXISTS QRTZ_SIMPLE_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_SIMPROP_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_CRON_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_BLOB_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_JOB_DETAILS;
DROP TABLE IF EXISTS QRTZ_CALENDARS;

-- ----------------------------
-- 1、存储每一个已配置的 jobDetail 的详细信息
-- ----------------------------
create table QRTZ_JOB_DETAILS (
    sched_name           varchar(120)    not null            comment '调度名称',
    job_name             varchar(200)    not null            comment '任务名称',
    job_group            varchar(200)    not null            comment '任务组名',
    description          varchar(250)    null                comment '相关介绍',
    job_class_name       varchar(250)    not null            comment '执行任务类名称',
    is_durable           varchar(1)      not null            comment '是否持久化',
    is_nonconcurrent     varchar(1)      not null            comment '是否并发',
    is_update_data       varchar(1)      not null            comment '是否更新数据',
    requests_recovery    varchar(1)      not null            comment '是否接受恢复执行',
    job_data             blob            null                comment '存放持久化job对象',
    primary key (sched_name, job_name, job_group)
) engine=innodb comment = '任务详细信息表';

-- ----------------------------
-- 2、 存储已配置的 Trigger 的信息
-- ----------------------------
create table QRTZ_TRIGGERS (
    sched_name           varchar(120)    not null            comment '调度名称',
    trigger_name         varchar(200)    not null            comment '触发器的名字',
    trigger_group        varchar(200)    not null            comment '触发器所属组的名字',
    job_name             varchar(200)    not null            comment 'qrtz_job_details表job_name的外键',
    job_group            varchar(200)    not null            comment 'qrtz_job_details表job_group的外键',
    description          varchar(250)    null                comment '相关介绍',
    next_fire_time       bigint(13)      null                comment '上一次触发时间（毫秒）',
    prev_fire_time       bigint(13)      null                comment '下一次触发时间（默认为-1表示不触发）',
    priority             integer         null                comment '优先级',
    trigger_state        varchar(16)     not null            comment '触发器状态',
    trigger_type         varchar(8)      not null            comment '触发器的类型',
    start_time           bigint(13)      not null            comment '开始时间',
    end_time             bigint(13)      null                comment '结束时间',
    calendar_name        varchar(200)    null                comment '日程表名称',
    misfire_instr        smallint(2)     null                comment '补偿执行的策略',
    job_data             blob            null                comment '存放持久化job对象',
    primary key (sched_name, trigger_name, trigger_group),
    foreign key (sched_name, job_name, job_group) references QRTZ_JOB_DETAILS(sched_name, job_name, job_group)
) engine=innodb comment = '触发器详细信息表';

-- ----------------------------
-- 3、 存储简单的 Trigger，包括重复次数，间隔，以及已触发的次数
-- ----------------------------
create table QRTZ_SIMPLE_TRIGGERS (
    sched_name           varchar(120)    not null            comment '调度名称',
    trigger_name         varchar(200)    not null            comment 'qrtz_triggers表trigger_name的外键',
    trigger_group        varchar(200)    not null            comment 'qrtz_triggers表trigger_group的外键',
    repeat_count         bigint(7)       not null            comment '重复的次数统计',
    repeat_interval      bigint(12)      not null            comment '重复的间隔时间',
    times_triggered      bigint(10)      not null            comment '已经触发的次数',
    primary key (sched_name, trigger_name, trigger_group),
    foreign key (sched_name, trigger_name, trigger_group) references QRTZ_TRIGGERS(sched_name, trigger_name, trigger_group)
) engine=innodb comment = '简单触发器的信息表';

-- ----------------------------
-- 4、 存储 Cron Trigger，包括 Cron 表达式和时区信息
-- ---------------------------- 
create table QRTZ_CRON_TRIGGERS (
    sched_name           varchar(120)    not null            comment '调度名称',
    trigger_name         varchar(200)    not null            comment 'qrtz_triggers表trigger_name的外键',
    trigger_group        varchar(200)    not null            comment 'qrtz_triggers表trigger_group的外键',
    cron_expression      varchar(200)    not null            comment 'cron表达式',
    time_zone_id         varchar(80)                         comment '时区',
    primary key (sched_name, trigger_name, trigger_group),
    foreign key (sched_name, trigger_name, trigger_group) references QRTZ_TRIGGERS(sched_name, trigger_name, trigger_group)
) engine=innodb comment = 'Cron类型的触发器表';

-- ----------------------------
-- 5、 Trigger 作为 Blob 类型存储(用于 Quartz 用户用 JDBC 创建他们自己定制的 Trigger 类型，JobStore 并不知道如何存储实例的时候)
-- ---------------------------- 
create table QRTZ_BLOB_TRIGGERS (
    sched_name           varchar(120)    not null            comment '调度名称',
    trigger_name         varchar(200)    not null            comment 'qrtz_triggers表trigger_name的外键',
    trigger_group        varchar(200)    not null            comment 'qrtz_triggers表trigger_group的外键',
    blob_data            blob            null                comment '存放持久化Trigger对象',
    primary key (sched_name, trigger_name, trigger_group),
    foreign key (sched_name, trigger_name, trigger_group) references QRTZ_TRIGGERS(sched_name, trigger_name, trigger_group)
) engine=innodb comment = 'Blob类型的触发器表';

-- ----------------------------
-- 6、 以 Blob 类型存储存放日历信息， quartz可配置一个日历来指定一个时间范围
-- ---------------------------- 
create table QRTZ_CALENDARS (
    sched_name           varchar(120)    not null            comment '调度名称',
    calendar_name        varchar(200)    not null            comment '日历名称',
    calendar             blob            not null            comment '存放持久化calendar对象',
    primary key (sched_name, calendar_name)
) engine=innodb comment = '日历信息表';

-- ----------------------------
-- 7、 存储已暂停的 Trigger 组的信息
-- ---------------------------- 
create table QRTZ_PAUSED_TRIGGER_GRPS (
    sched_name           varchar(120)    not null            comment '调度名称',
    trigger_group        varchar(200)    not null            comment 'qrtz_triggers表trigger_group的外键',
    primary key (sched_name, trigger_group)
) engine=innodb comment = '暂停的触发器表';

-- ----------------------------
-- 8、 存储与已触发的 Trigger 相关的状态信息，以及相联 Job 的执行信息
-- ---------------------------- 
create table QRTZ_FIRED_TRIGGERS (
    sched_name           varchar(120)    not null            comment '调度名称',
    entry_id             varchar(95)     not null            comment '调度器实例id',
    trigger_name         varchar(200)    not null            comment 'qrtz_triggers表trigger_name的外键',
    trigger_group        varchar(200)    not null            comment 'qrtz_triggers表trigger_group的外键',
    instance_name        varchar(200)    not null            comment '调度器实例名',
    fired_time           bigint(13)      not null            comment '触发的时间',
    sched_time           bigint(13)      not null            comment '定时器制定的时间',
    priority             integer         not null            comment '优先级',
    state                varchar(16)     not null            comment '状态',
    job_name             varchar(200)    null                comment '任务名称',
    job_group            varchar(200)    null                comment '任务组名',
    is_nonconcurrent     varchar(1)      null                comment '是否并发',
    requests_recovery    varchar(1)      null                comment '是否接受恢复执行',
    primary key (sched_name, entry_id)
) engine=innodb comment = '已触发的触发器表';

-- ----------------------------
-- 9、 存储少量的有关 Scheduler 的状态信息，假如是用于集群中，可以看到其他的 Scheduler 实例
-- ---------------------------- 
create table QRTZ_SCHEDULER_STATE (
    sched_name           varchar(120)    not null            comment '调度名称',
    instance_name        varchar(200)    not null            comment '实例名称',
    last_checkin_time    bigint(13)      not null            comment '上次检查时间',
    checkin_interval     bigint(13)      not null            comment '检查间隔时间',
    primary key (sched_name, instance_name)
) engine=innodb comment = '调度器状态表';

-- ----------------------------
-- 10、 存储程序的悲观锁的信息(假如使用了悲观锁)
-- ---------------------------- 
create table QRTZ_LOCKS (
    sched_name           varchar(120)    not null            comment '调度名称',
    lock_name            varchar(40)     not null            comment '悲观锁名称',
    primary key (sched_name, lock_name)
) engine=innodb comment = '存储的悲观锁信息表';

-- ----------------------------
-- 11、 Quartz集群实现同步机制的行锁表
-- ---------------------------- 
create table QRTZ_SIMPROP_TRIGGERS (
    sched_name           varchar(120)    not null            comment '调度名称',
    trigger_name         varchar(200)    not null            comment 'qrtz_triggers表trigger_name的外键',
    trigger_group        varchar(200)    not null            comment 'qrtz_triggers表trigger_group的外键',
    str_prop_1           varchar(512)    null                comment 'String类型的trigger的第一个参数',
    str_prop_2           varchar(512)    null                comment 'String类型的trigger的第二个参数',
    str_prop_3           varchar(512)    null                comment 'String类型的trigger的第三个参数',
    int_prop_1           int             null                comment 'int类型的trigger的第一个参数',
    int_prop_2           int             null                comment 'int类型的trigger的第二个参数',
    long_prop_1          bigint          null                comment 'long类型的trigger的第一个参数',
    long_prop_2          bigint          null                comment 'long类型的trigger的第二个参数',
    dec_prop_1           numeric(13,4)   null                comment 'decimal类型的trigger的第一个参数',
    dec_prop_2           numeric(13,4)   null                comment 'decimal类型的trigger的第二个参数',
    bool_prop_1          varchar(1)      null                comment 'Boolean类型的trigger的第一个参数',
    bool_prop_2          varchar(1)      null                comment 'Boolean类型的trigger的第二个参数',
    primary key (sched_name, trigger_name, trigger_group),
    foreign key (sched_name, trigger_name, trigger_group) references QRTZ_TRIGGERS(sched_name, trigger_name, trigger_group)
) engine=innodb comment = '同步机制的行锁表';

commit;
-- ============================================================
-- 定制菜单与授权（两库共用）
-- ============================================================

-- -------------------------------------------------------------------------------------------
-- 单租户管理平台 — 定制初始化 SQL(已并入 base/ 与 full/ 主脚本末尾, 无需单独导入)
--
-- 内容:
--   1. 工作台首页菜单(路径 /home,组件 dashboard/workspace/index)
--   2. 我的流程(待办任务 / 已办任务 / 已发任务)
--   3. 流程管理(流程模型 + 按钮权限 / 流程定义 / 流程实例 / 隐藏的流程设计器路由)
--   4. 授权给内置角色(1 超级管理员 / 2 开发者 / 3 项目经理)
--
-- 说明:
--   - Flowable 流程引擎的 ACT_* 共 39 张表由引擎启动时自动创建(application.yml:
--     flowable.database-schema-update: true),无需手工 DDL。
--   - 隐藏菜单(visible=1)也会被 getRouters 下发(本项目依赖此行为生成页面路由),
--     前端通过 meta.hideInMenu 隐藏显示。
--   - 编辑/详情形态约定:简单与中等复杂度表单一律使用弹窗(Modal,表单可双列),
--     仅非常复杂的业务使用整页详情。
--   - menu_id 使用 2000+ 区段(官方菜单 AUTO_INCREMENT 起于 2000,末尾已重新设置为 2024)。
-- -------------------------------------------------------------------------------------------

-- ----------------------------
-- 1. 工作台首页
-- ----------------------------
insert into sys_menu values('2000', '工作台',   '0', '-1', 'home',       'dashboard/workspace/index', '', '', 1, 0, 'C', '0', '0', '',               'dashboard', 'admin', sysdate(), '', null, '工作台首页');

-- ----------------------------
-- 2. 我的流程
-- ----------------------------
insert into sys_menu values('2022', '我的流程', '0', '0',  'myflow',     null,                       '', '', 1, 0, 'M', '0', '0', '',               'my-task',     'admin', sysdate(), '', null, '我的流程目录');
insert into sys_menu values('2016', '待办任务', '2022', '1', 'task-todo', 'flowable/task/todo',      '', '', 1, 0, 'C', '0', '0', 'flow:task:todo', 'waiting',      'admin', sysdate(), '', null, '待办理的任务');
insert into sys_menu values('2017', '已办任务', '2022', '2', 'task-done', 'flowable/task/done',      '', '', 1, 0, 'C', '0', '0', 'flow:task:done', 'finish',      'admin', sysdate(), '', null, '我办理过的任务');
insert into sys_menu values('2023', '已发任务', '2022', '3', 'task-my',   'flowable/task/my',        '', '', 1, 0, 'C', '0', '0', 'flow:task:my',   'send',      'admin', sysdate(), '', null, '我发起的流程实例');

-- ----------------------------
-- 3. 流程管理
-- ----------------------------
insert into sys_menu values('2001', '流程管理', '0', '1',  'flow',       null,                       '', '', 1, 0, 'M', '0', '0', '',               'workflow',      'admin', sysdate(), '', null, '流程管理目录');
insert into sys_menu values('2002', '流程模型', '2001', '1', 'model',      'flowable/model/index',     '', '', 1, 0, 'C', '0', '0', 'flow:model:list',     'model',      'admin', sysdate(), '', null, '');
insert into sys_menu values('2003', '模型查询', '2002', '1', '',           null,                       '', '', 1, 0, 'F', '0', '0', 'flow:model:query',    '#',         'admin', sysdate(), '', null, '');
insert into sys_menu values('2004', '模型新增', '2002', '2', '',           null,                       '', '', 1, 0, 'F', '0', '0', 'flow:model:add',      '#',         'admin', sysdate(), '', null, '');
insert into sys_menu values('2005', '模型修改', '2002', '3', '',           null,                       '', '', 1, 0, 'F', '0', '0', 'flow:model:edit',     '#',         'admin', sysdate(), '', null, '');
insert into sys_menu values('2006', '模型部署', '2002', '4', '',           null,                       '', '', 1, 0, 'F', '0', '0', 'flow:model:deploy',   '#',         'admin', sysdate(), '', null, '');
insert into sys_menu values('2007', '模型删除', '2002', '5', '',           null,                       '', '', 1, 0, 'F', '0', '0', 'flow:model:remove',   '#',         'admin', sysdate(), '', null, '');
insert into sys_menu values('2008', '流程定义', '2001', '2', 'definition', 'flowable/definition/index','', '', 1, 0, 'C', '0', '0', 'flow:definition:list','process-definition',    'admin', sysdate(), '', null, '');
insert into sys_menu values('2009', '定义查询', '2008', '1', '',           null,                       '', '', 1, 0, 'F', '0', '0', 'flow:definition:query','#',        'admin', sysdate(), '', null, '');
insert into sys_menu values('2010', '挂起激活', '2008', '2', '',           null,                       '', '', 1, 0, 'F', '0', '0', 'flow:definition:edit', '#',        'admin', sysdate(), '', null, '');
insert into sys_menu values('2011', '定义删除', '2008', '3', '',           null,                       '', '', 1, 0, 'F', '0', '0', 'flow:definition:remove','#',       'admin', sysdate(), '', null, '');
insert into sys_menu values('2012', '流程实例', '2001', '3', 'instance',   'flowable/instance/index',  '', '', 1, 0, 'C', '0', '0', 'flow:instance:list',  'instance',      'admin', sysdate(), '', null, '');
insert into sys_menu values('2013', '实例查询', '2012', '1', '',           null,                       '', '', 1, 0, 'F', '0', '0', 'flow:instance:query', '#',         'admin', sysdate(), '', null, '');
insert into sys_menu values('2014', '发起流程', '2012', '2', '',           null,                       '', '', 1, 0, 'F', '0', '0', 'flow:instance:start', '#',         'admin', sysdate(), '', null, '');
insert into sys_menu values('2015', '终止实例', '2012', '3', '',           null,                       '', '', 1, 0, 'F', '0', '0', 'flow:instance:remove','#',         'admin', sysdate(), '', null, '');
-- 流程设计器:隐藏菜单(visible=1),不显示在侧边栏但生成 /flow/designer 路由
insert into sys_menu values('2018', '流程设计器','2001', '4', 'designer',  'flowable/designer/index',  '', '', 1, 0, 'C', '1', '0', 'flow:model:edit',     '#',         'admin', sysdate(), '', null, '');

-- ----------------------------
-- 4. 授权给内置角色(1 超级管理员 / 2 开发者 / 3 项目经理)
-- ----------------------------
insert into sys_role_menu (role_id, menu_id)
  select r.role_id, m.menu_id from sys_role r cross join sys_menu m
  where r.role_id in (1, 2, 3) and r.del_flag = '0'
    and m.menu_id in (2000,2001,2002,2003,2004,2005,2006,2007,2008,2009,2010,2011,2012,2013,2014,2015,2016,2017,2018,2022,2023);

-- 菜单自增起点后移,避免与显式 ID 冲突
alter table sys_menu auto_increment = 2024;

-- ----------------------------
-- 5. 测试菜单(单表/树表/搜索/主从/复杂表单/交互)
-- ----------------------------
insert into sys_menu values('2030', '测试菜单',     '0',    '4', 'demo',        null,                        '', '', 1, 0, 'M', '0', '0', '',                       'test-flask',       'admin', sysdate(), '', null, '测试菜单目录');

insert into sys_menu values('2031', '测试单表',     '2030', '1', 'demo',        'demo/demo/index',           '', '', 1, 0, 'C', '0', '0', 'demo:demo:list',         'test-table',       'admin', sysdate(), '', null, '简单增删改查场景');
insert into sys_menu values('2032', '单表查询',     '2031', '1', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:demo:query',        '#',                'admin', sysdate(), '', null, '');
insert into sys_menu values('2033', '单表新增',     '2031', '2', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:demo:add',          '#',                'admin', sysdate(), '', null, '');
insert into sys_menu values('2034', '单表修改',     '2031', '3', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:demo:edit',         '#',                'admin', sysdate(), '', null, '');
insert into sys_menu values('2035', '单表删除',     '2031', '4', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:demo:remove',       '#',                'admin', sysdate(), '', null, '');
insert into sys_menu values('2036', '单表导出',     '2031', '5', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:demo:export',       '#',                'admin', sysdate(), '', null, '');

insert into sys_menu values('2037', '测试树表',     '2030', '2', 'tree',        'demo/tree/index',           '', '', 1, 0, 'C', '0', '0', 'demo:tree:list',         'test-tree',        'admin', sysdate(), '', null, '树形表格场景');
insert into sys_menu values('2038', '树表查询',     '2037', '1', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:tree:query',        '#',                'admin', sysdate(), '', null, '');
insert into sys_menu values('2039', '树表新增',     '2037', '2', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:tree:add',          '#',                'admin', sysdate(), '', null, '');
insert into sys_menu values('2040', '树表修改',     '2037', '3', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:tree:edit',         '#',                'admin', sysdate(), '', null, '');
insert into sys_menu values('2041', '树表删除',     '2037', '4', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:tree:remove',       '#',                'admin', sysdate(), '', null, '');
insert into sys_menu values('2042', '树表导出',     '2037', '5', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:tree:export',       '#',                'admin', sysdate(), '', null, '');

insert into sys_menu values('2043', '测试搜索',     '2030', '3', 'search',      'demo/search/index',         '', '', 1, 0, 'C', '0', '0', 'demo:search:list',       'test-search',      'admin', sysdate(), '', null, '15 个查询条件的复杂搜索场景');
insert into sys_menu values('2044', '搜索查询',     '2043', '1', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:search:query',      '#',                'admin', sysdate(), '', null, '');
insert into sys_menu values('2045', '搜索新增',     '2043', '2', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:search:add',        '#',                'admin', sysdate(), '', null, '');
insert into sys_menu values('2046', '搜索修改',     '2043', '3', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:search:edit',       '#',                'admin', sysdate(), '', null, '');
insert into sys_menu values('2047', '搜索删除',     '2043', '4', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:search:remove',     '#',                'admin', sysdate(), '', null, '');

insert into sys_menu values('2048', '测试主从',     '2030', '4', 'order',       'demo/order/index',          '', '', 1, 0, 'C', '0', '0', 'demo:order:list',        'test-order',       'admin', sysdate(), '', null, '主子表编辑与抽屉详情场景');
insert into sys_menu values('2049', '订单查询',     '2048', '1', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:order:query',       '#',                'admin', sysdate(), '', null, '');
insert into sys_menu values('2050', '订单新增',     '2048', '2', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:order:add',         '#',                'admin', sysdate(), '', null, '');
insert into sys_menu values('2051', '订单修改',     '2048', '3', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:order:edit',        '#',                'admin', sysdate(), '', null, '');
insert into sys_menu values('2052', '订单删除',     '2048', '4', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:order:remove',      '#',                'admin', sysdate(), '', null, '');

insert into sys_menu values('2053', '测试复杂表单', '2030', '5', 'form',        'demo/form/index',           '', '', 1, 0, 'C', '0', '0', 'demo:contract:list',     'test-form',        'admin', sysdate(), '', null, '33 字段大表单与独立详情页场景');
insert into sys_menu values('2054', '合同查询',     '2053', '1', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:contract:query',    '#',                'admin', sysdate(), '', null, '');
insert into sys_menu values('2055', '合同新增',     '2053', '2', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:contract:add',      '#',                'admin', sysdate(), '', null, '');
insert into sys_menu values('2056', '合同修改',     '2053', '3', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:contract:edit',     '#',                'admin', sysdate(), '', null, '');
insert into sys_menu values('2057', '合同删除',     '2053', '4', '',            null,                        '', '', 1, 0, 'F', '0', '0', 'demo:contract:remove',   '#',                'admin', sysdate(), '', null, '');

-- 复杂表单详情页:隐藏菜单(visible=1),不显示在侧边栏但生成 /demo/form-detail 路由
insert into sys_menu values('2058', '复杂表单详情', '2030', '6', 'form-detail', 'demo/form/detail',          '', '', 1, 0, 'C', '1', '0', 'demo:contract:query',    '#',                'admin', sysdate(), '', null, '从列表跳转的整页详情');

insert into sys_menu values('2059', '测试交互',     '2030', '7', 'interaction', 'demo/interaction/index',    '', '', 1, 0, 'C', '0', '0', 'demo:interaction:list',  'test-interaction', 'admin', sysdate(), '', null, '弹窗/抽屉/消息/状态标签等交互场景');

-- 授权给内置角色(1 超级管理员 / 2 开发者 / 3 项目经理)
insert into sys_role_menu (role_id, menu_id)
  select r.role_id, m.menu_id from sys_role r cross join sys_menu m
  where r.role_id in (1, 2, 3) and r.del_flag = '0'
    and m.menu_id between 2030 and 2059;

-- 菜单自增起点后移,避免与显式 ID 冲突
alter table sys_menu auto_increment = 2060;

-- ----------------------------
-- 6. 采购管理(业务单据与审批流程联动演示)
-- ----------------------------
insert into sys_menu values('2060', '采购管理', '0',    '2', 'purchase', null,                      '', '', 1, 0, 'M', '0', '0', '',                       'purchase',       'admin', sysdate(), '', null, '采购业务与审批流程联动演示');
insert into sys_menu values('2061', '采购申请', '2060', '1', 'apply',    'business/purchase/index',  '', '', 1, 0, 'C', '0', '0', 'business:purchase:list',  'purchase-apply', 'admin', sysdate(), '', null, '业务单据提交并驱动审批流程');
insert into sys_menu values('2063', '采购查询', '2061', '1', '', null, '', '', 1, 0, 'F', '0', '0', 'business:purchase:query',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2064', '采购新增', '2061', '2', '', null, '', '', 1, 0, 'F', '0', '0', 'business:purchase:add',    '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2065', '采购修改', '2061', '3', '', null, '', '', 1, 0, 'F', '0', '0', 'business:purchase:edit',   '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2066', '采购删除', '2061', '4', '', null, '', '', 1, 0, 'F', '0', '0', 'business:purchase:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2067', '采购提交', '2061', '5', '', null, '', '', 1, 0, 'F', '0', '0', 'business:purchase:submit', '#', 'admin', sysdate(), '', null, '提交/重新提交/撤回采购申请');
-- 流程任务操作按钮权限(待办任务 / 已发任务下)
insert into sys_menu values('2068', '任务转办', '2016', '1', '', null, '', '', 1, 0, 'F', '0', '0', 'flow:task:transfer', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2069', '任务委派', '2016', '2', '', null, '', '', 1, 0, 'F', '0', '0', 'flow:task:delegate', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2070', '任务加签', '2016', '3', '', null, '', '', 1, 0, 'F', '0', '0', 'flow:task:addsign',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2071', '任务指派', '2016', '4', '', null, '', '', 1, 0, 'F', '0', '0', 'flow:task:assign',   '#', 'admin', sysdate(), '', null, '仅管理员可用');
insert into sys_menu values('2072', '任务驳回', '2016', '5', '', null, '', '', 1, 0, 'F', '0', '0', 'flow:task:reject',   '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2073', '流程撤回', '2023', '1', '', null, '', '', 1, 0, 'F', '0', '0', 'flow:task:withdraw', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2074', '流程催办', '2023', '2', '', null, '', '', 1, 0, 'F', '0', '0', 'flow:task:remind',   '#', 'admin', sysdate(), '', null, '');
-- 任务详情:隐藏菜单(visible=1),待办/已办/已发/实例列表统一进入的流程任务详情页
insert into sys_menu values('2075', '任务详情', '2022', '4', 'task-detail', 'flowable/task/detail', '', '', 1, 0, 'C', '1', '0', '', '#', 'admin', sysdate(), '', null, '流程任务统一详情页');
insert into sys_menu values('2076', '任务减签', '2016', '6', '', null, '', '', 1, 0, 'F', '0', '0', 'flow:task:removesign', '#', 'admin', sysdate(), '', null, '会签节点移除参与人');
insert into sys_menu values('2077', '抄送我的', '2022', '5', 'task-cc', 'flowable/cc/index', '', '', 1, 0, 'C', '0', '0', 'flow:cc:list', 'collab', 'admin', sysdate(), '', null, '抄送给我的流程');
insert into sys_menu values('2078', '流程抄送', '2016', '7', '', null, '', '', 1, 0, 'F', '0', '0', 'flow:task:cc', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2079', '我的消息', '2022', '6', 'task-notify', 'flowable/notify/index', '', '', 1, 0, 'C', '0', '0', 'flow:notify:list', 'notice', 'admin', sysdate(), '', null, '流程催办消息');

-- 授权给内置角色(1 超级管理员 / 2 开发者 / 3 项目经理)
insert into sys_role_menu (role_id, menu_id)
  select r.role_id, m.menu_id from sys_role r cross join sys_menu m
  where r.role_id in (1, 2, 3) and r.del_flag = '0'
    and m.menu_id between 2060 and 2079;

-- 授权给业务审批角色(4 部门经理 / 5 财务专员 / 6 财务经理 / 7 法务 / 8 总经理 / 9 总裁)
insert into sys_role_menu (role_id, menu_id)
  select r.role_id, m.menu_id from sys_role r cross join sys_menu m
  where r.role_id in (4, 5, 6, 7, 8, 9) and r.del_flag = '0'
    and m.menu_id in (2000, 2001, 2012, 2013, 2016, 2017, 2022, 2023,
                      2060, 2061, 2063,
                      2068, 2069, 2070, 2072, 2073, 2074, 2075,
                      2076, 2077, 2078, 2079);
-- 授权给采购专员(审批角色菜单 + 采购单据维护)
insert into sys_role_menu (role_id, menu_id)
  select r.role_id, m.menu_id from sys_role r cross join sys_menu m
  where r.role_id = 10 and r.del_flag = '0'
    and m.menu_id in (2000, 2001, 2012, 2013, 2016, 2017, 2022, 2023,
                      2060, 2061, 2063, 2064, 2065, 2066, 2067,
                      2068, 2069, 2070, 2072, 2073, 2074, 2075,
                      2076, 2077, 2078, 2079);

-- 菜单自增起点后移,避免与显式 ID 冲突
alter table sys_menu auto_increment = 2080;
