-- ============================================================
-- 基础数据库(生产使用): 表结构 + 必须数据(菜单/字典/参数/权限/内置租户/部门/角色/账号/公告)
-- 不含演示/业务数据; 演示/业务数据仅在 全量数据库 (full/ry_vue_5.X.sql) 中
-- 导入方式(在 backend/script/sql 目录执行): 直接导入本文件; SnailJob/定制菜单/流程脚本已并入
-- ============================================================

-- ----------------------------
-- 第三方平台授权表
-- ----------------------------
create table sys_social
(
    id                 bigint           not null        comment '主键',
    user_id            bigint           not null        comment '用户ID',
    tenant_id          varchar(20)      default '000000' comment '租户id',
    auth_id            varchar(255)     not null        comment '平台+平台唯一id',
    source             varchar(255)     not null        comment '用户来源',
    open_id            varchar(255)     default null    comment '平台编号唯一id',
    user_name          varchar(30)      not null        comment '登录账号',
    nick_name          varchar(30)      default ''      comment '用户昵称',
    email              varchar(255)     default ''      comment '用户邮箱',
    avatar             varchar(500)     default ''      comment '头像地址',
    access_token       varchar(2000)     not null       comment '用户的授权令牌',
    expire_in          int              default null    comment '用户的授权令牌的有效期，部分平台可能没有',
    refresh_token      varchar(255)     default null    comment '刷新令牌，部分平台可能没有',
    access_code        varchar(2000)     default null   comment '平台的授权信息，部分平台可能没有',
    union_id           varchar(255)     default null    comment '用户的 unionid',
    scope              varchar(255)     default null    comment '授予的权限，部分平台可能没有',
    token_type         varchar(255)     default null    comment '个别平台的授权信息，部分平台可能没有',
    id_token           varchar(2000)    default null    comment 'id token，部分平台可能没有',
    mac_algorithm      varchar(255)     default null    comment '小米平台用户的附带属性，部分平台可能没有',
    mac_key            varchar(255)     default null    comment '小米平台用户的附带属性，部分平台可能没有',
    code               varchar(255)     default null    comment '用户的授权code，部分平台可能没有',
    oauth_token        varchar(255)     default null    comment 'Twitter平台用户的附带属性，部分平台可能没有',
    oauth_token_secret varchar(255)     default null    comment 'Twitter平台用户的附带属性，部分平台可能没有',
    create_dept        bigint(20)                       comment '创建部门',
    create_by          bigint(20)                       comment '创建者',
    create_time        datetime                         comment '创建时间',
    update_by          bigint(20)                       comment '更新者',
    update_time        datetime                         comment '更新时间',
    del_flag           char(1)          default '0'     comment '删除标志（0代表存在 1代表删除）',
    PRIMARY KEY (id)
) engine=innodb comment = '社会化关系表';


-- ----------------------------
-- 租户表
-- ----------------------------
create table sys_tenant
(
    id                bigint(20)    not null        comment 'id',
    tenant_id         varchar(20)   not null        comment '租户编号',
    contact_user_name varchar(20)                   comment '联系人',
    contact_phone     varchar(20)                   comment '联系电话',
    company_name      varchar(30)                   comment '企业名称',
    license_number    varchar(30)                   comment '统一社会信用代码',
    address           varchar(200)                  comment '地址',
    intro             varchar(200)                  comment '企业简介',
    domain            varchar(200)                  comment '域名',
    remark            varchar(200)                  comment '备注',
    package_id        bigint(20)                    comment '租户套餐编号',
    expire_time       datetime                      comment '过期时间',
    account_count     int           default -1      comment '用户数量（-1不限制）',
    status            char(1)       default '0'     comment '租户状态（0正常 1停用）',
    del_flag          char(1)       default '0'     comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)                    comment '创建部门',
    create_by         bigint(20)                    comment '创建者',
    create_time       datetime                      comment '创建时间',
    update_by         bigint(20)                    comment '更新者',
    update_time       datetime                      comment '更新时间',
    primary key (id)
) engine=innodb comment = '租户表';


-- ----------------------------
-- 初始化-租户表数据
-- ----------------------------

insert into sys_tenant values(1, '000000', '闪留学', '0531-88992255', '闪留学运营中心', null, '山东省济南市高新区新泺大街 2117 号', '图灵软件工厂多租户 SaaS 平台', null, null, null, null, -1, '0', '0', 103, 1, sysdate(), null, null);
insert into sys_tenant values(2, '100001', '库克', '18605317799', '山东图灵软件技术有限责任公司', null, '山东省济南市历下区经十路 9777 号', '基于图灵软件工厂的数字化研发管理租户', null, null, null, '2027-12-31 23:59:59', -1, '0', '0', 103, 1, sysdate(), null, null);


-- ----------------------------
-- 租户套餐表
-- ----------------------------
create table sys_tenant_package (
    package_id              bigint(20)     not null    comment '租户套餐id',
    package_name            varchar(20)                comment '套餐名称',
    menu_ids                varchar(3000)              comment '关联菜单id',
    remark                  varchar(200)               comment '备注',
    menu_check_strictly     tinyint(1)     default 1   comment '菜单树选择项是否关联显示',
    status                  char(1)        default '0' comment '状态（0正常 1停用）',
    del_flag                char(1)        default '0' comment '删除标志（0代表存在 1代表删除）',
    create_dept             bigint(20)                 comment '创建部门',
    create_by               bigint(20)                 comment '创建者',
    create_time             datetime                   comment '创建时间',
    update_by               bigint(20)                 comment '更新者',
    update_time             datetime                   comment '更新时间',
    primary key (package_id)
) engine=innodb comment = '租户套餐表';


-- ----------------------------
-- 1、部门表
-- ----------------------------
create table sys_dept (
    dept_id           bigint(20)      not null                   comment '部门id',
    tenant_id         varchar(20)     default '000000'           comment '租户编号',
    parent_id         bigint(20)      default 0                  comment '父部门id',
    ancestors         varchar(500)    default ''                 comment '祖级列表',
    dept_name         varchar(30)     default ''                 comment '部门名称',
    dept_category     varchar(100)    default null               comment '部门类别编码',
    order_num         int(4)          default 0                  comment '显示顺序',
    leader            bigint(20)      default null               comment '负责人',
    phone             varchar(11)     default null               comment '联系电话',
    email             varchar(50)     default null               comment '邮箱',
    status            char(1)         default '0'                comment '部门状态（0正常 1停用）',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (dept_id)
) engine=innodb comment = '部门表';

-- ----------------------------
-- 初始化-部门表数据
-- ----------------------------


insert into sys_dept values(100, '000000', 0,   '0',          '闪留学运营中心', null,0, 1, '18605316888', 'contact@turingfactory.com', '0', '0', 103, 1, sysdate(), null, null);
insert into sys_dept values(101, '000000', 100, '0,100',      '济南总部', null,1, 3, '18605317766', 'jinan@turingfactory.com', '0', '0', 103, 1, sysdate(), null, null);
insert into sys_dept values(102, '000000', 100, '0,100',      '青岛分公司', null,2, 4, '18653208899', 'qingdao@turingfactory.com', '0', '0', 103, 1, sysdate(), null, null);
insert into sys_dept values(103, '000000', 101, '0,100,101',  '平台研发部',   null,1, 3, '18605317711', 'rnd@turingfactory.com', '0', '0', 103, 1, sysdate(), null, null);
insert into sys_dept values(104, '000000', 101, '0,100,101',  '产品事业部',   null,2, null, '18605317722', 'product@turingfactory.com', '0', '0', 103, 1, sysdate(), null, null);
insert into sys_dept values(105, '000000', 101, '0,100,101',  '质量保障部',   null,3, null, '18605317733', 'qa@turingfactory.com', '0', '0', 103, 1, sysdate(), null, null);
insert into sys_dept values(106, '000000', 101, '0,100,101',  '财务部',       null,4, null, '18605317744', 'finance@turingfactory.com', '0', '0', 103, 1, sysdate(), null, null);
insert into sys_dept values(107, '000000', 101, '0,100,101',  '运维保障部',   null,5, null, '18605317755', 'ops@turingfactory.com', '0', '0', 103, 1, sysdate(), null, null);
insert into sys_dept values(108, '000000', 102, '0,100,102',  '交付服务部',   null,1, null, '18653208811', 'delivery@turingfactory.com', '0', '0', 103, 1, sysdate(), null, null);
insert into sys_dept values(109, '000000', 102, '0,100,102',  '综合管理部',   null,2, null, '18653208822', 'admin@turingfactory.com', '0', '0', 103, 1, sysdate(), null, null);


-- ----------------------------
-- 2、用户信息表
-- ----------------------------
create table sys_user (
    user_id           bigint(20)      not null                   comment '用户ID',
    tenant_id         varchar(20)     default '000000'           comment '租户编号',
    dept_id           bigint(20)      default null               comment '部门ID',
    user_name         varchar(50)     not null                   comment '用户账号',
    nick_name         varchar(50)     not null                   comment '用户昵称',
    user_type         varchar(10)     default 'sys_user'         comment '用户类型（sys_user系统用户）',
    email             varchar(100)    default ''                 comment '用户邮箱',
    phonenumber       varchar(11)     default ''                 comment '手机号码',
    sex               char(1)         default '0'                comment '用户性别（0男 1女 2未知）',
    avatar            bigint(20)                                 comment '头像地址',
    password          varchar(100)    default ''                 comment '密码',
    status            char(1)         default '0'                comment '账号状态（0正常 1停用）',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    login_ip          varchar(128)    default ''                 comment '最后登录IP',
    login_date        datetime                                   comment '最后登录时间',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    remark            varchar(500)    default null               comment '备注',
    phone_cipher      varbinary(256)                             comment 'TDD sys_admin_user.phone_cipher（I1-04 / DDL-REVIEW-001 R-07）',
    phone_hash        char(64)                                   comment 'D-09 HMAC 列（DDL-REVIEW-001 R-06）',
    phone_mask        varchar(20)                                comment 'TDD sys_admin_user.phone_mask（I1-04）',
    mfa_enabled       tinyint                                    comment 'TDD sys_admin_user.mfa_enabled（I1-04）',
    session_version   int                                        comment 'TDD sys_admin_user.session_version（I1-04）',
    primary key (user_id),
    unique key uk_sys_user_user_name (tenant_id, user_name),
    key idx_sys_user_status (status),
    key idx_sys_user_phone_hash (phone_hash)
) engine=innodb comment = '用户信息表';

-- ----------------------------
-- 初始化-用户信息表数据
-- ----------------------------
insert into sys_user (user_id, tenant_id, dept_id, user_name, nick_name, user_type, email, phonenumber, sex, avatar, password, status, del_flag, login_ip, login_date, create_dept, create_by, create_time, update_by, update_time, remark) values(1, '000000', 103, 'admin', '运营', 'sys_user', 'admin@shanliuxue.cn', '18605316688', '1', null, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 103, 1, sysdate(), null, null, '管理员');
insert into sys_user (user_id, tenant_id, dept_id, user_name, nick_name, user_type, email, phonenumber, sex, avatar, password, status, del_flag, login_ip, login_date, create_dept, create_by, create_time, update_by, update_time, remark) values(3, '000000', 103, 'jensen', '黄仁勋', 'sys_user', 'jensen@turingfactory.com', '13853102277', '0', null, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 103, 1, sysdate(), 3, sysdate(), null);
insert into sys_user (user_id, tenant_id, dept_id, user_name, nick_name, user_type, email, phonenumber, sex, avatar, password, status, del_flag, login_ip, login_date, create_dept, create_by, create_time, update_by, update_time, remark) values(4, '000000', 103, 'musk', '马斯克', 'sys_user', 'musk@turingfactory.com', '13953108866', '0', null, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 103, 1, sysdate(), 4, sysdate(), null);

-- ----------------------------
-- 3、岗位信息表
-- ----------------------------
create table sys_post
(
    post_id       bigint(20)      not null                   comment '岗位ID',
    tenant_id     varchar(20)     default '000000'           comment '租户编号',
    dept_id       bigint(20)      not null                   comment '部门id',
    post_code     varchar(64)     not null                   comment '岗位编码',
    post_category varchar(100)    default null               comment '岗位类别编码',
    post_name     varchar(50)     not null                   comment '岗位名称',
    post_sort     int(4)          not null                   comment '显示顺序',
    status        char(1)         not null                   comment '状态（0正常 1停用）',
    create_dept   bigint(20)      default null               comment '创建部门',
    create_by     bigint(20)      default null               comment '创建者',
    create_time   datetime                                   comment '创建时间',
    update_by     bigint(20)      default null               comment '更新者',
    update_time   datetime                                   comment '更新时间',
    remark        varchar(500)    default null               comment '备注',
    primary key (post_id)
) engine=innodb comment = '岗位信息表';

-- ----------------------------
-- 初始化-岗位信息表数据
-- ----------------------------
insert into sys_post values(1, '000000', 103, 'ceo',  null, '董事长',    1, '0', 103, 1, sysdate(), null, null, '');
insert into sys_post values(2, '000000', 100, 'se',   null, '项目经理',  2, '0', 103, 1, sysdate(), null, null, '');
insert into sys_post values(3, '000000', 100, 'hr',   null, '人力资源',  3, '0', 103, 1, sysdate(), null, null, '');
insert into sys_post values(4, '000000', 100, 'user', null, '普通员工',  4, '0', 103, 1, sysdate(), null, null, '');


-- ----------------------------
-- 4、角色信息表
-- ----------------------------
create table sys_role (
    role_id              bigint(20)      not null                   comment '角色ID',
    tenant_id            varchar(20)     default '000000'           comment '租户编号',
    role_name            varchar(30)     not null                   comment '角色名称',
    role_key             varchar(100)    not null                   comment '角色权限字符串',
    role_sort            int(4)          not null                   comment '显示顺序',
    data_scope           char(1)         default '1'                comment '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限 5：仅本人数据权限 6：部门及以下或本人数据权限）',
    menu_check_strictly  tinyint(1)      default 1                  comment '菜单树选择项是否关联显示',
    dept_check_strictly  tinyint(1)      default 1                  comment '部门树选择项是否关联显示',
    status               char(1)         not null                   comment '角色状态（0正常 1停用）',
    del_flag             char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept          bigint(20)      default null               comment '创建部门',
    create_by            bigint(20)      default null               comment '创建者',
    create_time          datetime                                   comment '创建时间',
    update_by            bigint(20)      default null               comment '更新者',
    update_time          datetime                                   comment '更新时间',
    remark               varchar(500)    default null               comment '备注',
    biz_data_scope       varchar(32)     default null               comment '业务数据范围：ALL=全部（运营负责人 ALL 不含系统账号）/CONTENT=内容线/COMMUNITY=社区内容/CERT=认证材料/FINANCE=资金订单/ASSIGNED=本人跟进或负责/ALL_READONLY=聚合只读/SYSTEM=系统配置（A5，2026-12-23）',
    is_builtin           tinyint(1)      not null default 0         comment '是否内置角色（1是 0否）',
    primary key (role_id)
) engine=innodb comment = '角色信息表';

-- ----------------------------
-- 初始化-角色信息表数据
-- ----------------------------
insert into sys_role values(1, '000000', '超级管理员', 'superadmin',  1, 1, 1, 1, '0', '0', 103, 1, sysdate(), null, null, '超级管理员', null, 0);
insert into sys_role values(3, '000000', '项目经理',   'pm',          3, 4, 1, 1, '0', '0', 103, 1, sysdate(), null, null, '项目负责人，可查看本部门及以下数据', null, 0);
insert into sys_role values(4, '000000', '开发者',     'developer',   4, 5, 1, 1, '0', '0', 103, 1, sysdate(), null, null, '研发工程师，仅可查看本人数据', null, 0);

-- ----------------------------
-- 5、菜单权限表
-- ----------------------------
create table sys_menu (
    menu_id           bigint(20)      not null                   comment '菜单ID',
    menu_name         varchar(50)     not null                   comment '菜单名称',
    parent_id         bigint(20)      default 0                  comment '父菜单ID',
    order_num         int(4)          default 0                  comment '显示顺序',
    path              varchar(200)    default ''                 comment '路由地址',
    component         varchar(255)    default null               comment '组件路径',
    query_param       varchar(255)    default null               comment '路由参数',
    is_frame          int(1)          default 1                  comment '是否为外链（0是 1否）',
    is_cache          int(1)          default 0                  comment '是否缓存（0缓存 1不缓存）',
    menu_type         char(1)         default ''                 comment '菜单类型（M目录 C菜单 F按钮）',
    visible           char(1)         default 0                  comment '显示状态（0显示 1隐藏）',
    status            char(1)         default 0                  comment '菜单状态（0正常 1停用）',
    perms             varchar(100)    default null               comment '权限标识',
    icon              varchar(100)    default '#'                comment '菜单图标',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    remark            varchar(500)    default ''                 comment '备注',
    primary key (menu_id)
) engine=innodb comment = '菜单权限表';

-- ----------------------------
-- 初始化-菜单信息表数据
-- ----------------------------
-- 一级菜单
insert into sys_menu values('1', '系统管理', '0', '1', 'system',           null, '', 1, 0, 'M', '0', '0', '', 'system',   103, 1, sysdate(), null, null, '系统管理目录');
insert into sys_menu values('6', '租户管理', '0', '2', 'tenant',           null, '', 1, 0, 'M', '0', '0', '', 'tenant',    103, 1, sysdate(), null, null, '租户管理目录');
insert into sys_menu values('2', '系统监控', '0', '3', 'monitor',          null, '', 1, 0, 'M', '0', '0', '', 'monitor',  103, 1, sysdate(), null, null, '系统监控目录');
insert into sys_menu values('3', '系统工具', '0', '4', 'tool',             null, '', 1, 0, 'M', '0', '0', '', 'tool',     103, 1, sysdate(), null, null, '系统工具目录');
insert into sys_menu values('4', 'PLUS官网', '0', '5', 'https://gitee.com/dromara/RuoYi-Vue-Plus', null, '', 0, 0, 'M', '0', '0', '', 'guide',    103, 1, sysdate(), null, null, 'RuoYi-Vue-Plus官网地址');
insert into sys_menu values('5', '测试菜单', '0', '5', 'demo',             null, '', 1, 0, 'M', '0', '0', '', 'star',     103, 1, sysdate(), null, null, '测试菜单');
-- 二级菜单
insert into sys_menu values('100',  '用户管理',     '1',   '1', 'user',             'system/user/index',            '', 1, 0, 'C', '0', '0', 'system:user:list',            'user',          103, 1, sysdate(), null, null, '用户管理菜单');
insert into sys_menu values('101',  '角色管理',     '1',   '2', 'role',             'system/role/index',            '', 1, 0, 'C', '0', '0', 'system:role:list',            'peoples',       103, 1, sysdate(), null, null, '角色管理菜单');
insert into sys_menu values('102',  '菜单管理',     '1',   '3', 'menu',             'system/menu/index',            '', 1, 0, 'C', '0', '0', 'system:menu:list',            'tree-table',    103, 1, sysdate(), null, null, '菜单管理菜单');
insert into sys_menu values('103',  '部门管理',     '1',   '4', 'dept',             'system/dept/index',            '', 1, 0, 'C', '0', '0', 'system:dept:list',            'tree',          103, 1, sysdate(), null, null, '部门管理菜单');
insert into sys_menu values('104',  '岗位管理',     '1',   '5', 'post',             'system/post/index',            '', 1, 0, 'C', '0', '0', 'system:post:list',            'post',          103, 1, sysdate(), null, null, '岗位管理菜单');
insert into sys_menu values('105',  '字典管理',     '1',   '6', 'dict',             'system/dict/index',            '', 1, 0, 'C', '0', '0', 'system:dict:list',            'dict',          103, 1, sysdate(), null, null, '字典管理菜单');
insert into sys_menu values('106',  '参数设置',     '1',   '7', 'config',           'system/config/index',          '', 1, 0, 'C', '0', '0', 'system:config:list',          'config',          103, 1, sysdate(), null, null, '参数设置菜单');
insert into sys_menu values('107',  '通知公告',     '1',   '8', 'notice',           'system/notice/index',          '', 1, 0, 'C', '0', '0', 'system:notice:list',          'message',       103, 1, sysdate(), null, null, '通知公告菜单');
insert into sys_menu values('108',  '日志管理',     '1',   '9', 'log',              '',                             '', 1, 0, 'M', '0', '0', '',                            'log',           103, 1, sysdate(), null, null, '日志管理菜单');
insert into sys_menu values('109',  '在线用户',     '2',   '1', 'online',           'monitor/online/index',         '', 1, 0, 'C', '0', '0', 'monitor:online:list',         'online',        103, 1, sysdate(), null, null, '在线用户菜单');
insert into sys_menu values('113',  '缓存监控',     '2',   '5', 'cache',            'monitor/cache/index',          '', 1, 0, 'C', '0', '0', 'monitor:cache:list',          'redis',         103, 1, sysdate(), null, null, '缓存监控菜单');
insert into sys_menu values('115',  '代码生成',     '3',   '2', 'gen',              'tool/gen/index',               '', 1, 0, 'C', '0', '0', 'tool:gen:list',               'code',          103, 1, sysdate(), null, null, '代码生成菜单');
insert into sys_menu values('121',  '租户管理',     '6',   '1', 'tenant',           'system/tenant/index',          '', 1, 0, 'C', '0', '0', 'system:tenant:list',          'tenant-list',          103, 1, sysdate(), null, null, '租户管理菜单');
insert into sys_menu values('122',  '租户套餐管理',  '6',   '2', 'tenantPackage',    'system/tenantPackage/index',   '', 1, 0, 'C', '0', '0', 'system:tenantPackage:list',   'package',          103, 1, sysdate(), null, null, '租户套餐管理菜单');
insert into sys_menu values('123',  '客户端管理',   '1',   '11', 'client',           'system/client/index',          '', 1, 0, 'C', '0', '0', 'system:client:list',          'client', 103, 1, sysdate(), null, null, '客户端管理菜单');
insert into sys_menu values('116', '修改生成配置',  '3',   '2', 'gen-edit/index/:tableId', 'tool/gen/editTable', '', 1, 1, 'C', '1', '0', 'tool:gen:edit',           '#',               103, 1, sysdate(), null, null, '/tool/gen');
insert into sys_menu values('131', '分配角色',     '1',   '1', 'user-auth/role/:userId', 'system/user/authRole', '', 1, 1, 'C', '1', '0', 'system:user:edit',      '#',               103, 1, sysdate(), null, null, '/system/user');
insert into sys_menu values('132', '字典数据',     '1',   '6', 'dict-data/index/:dictId', 'system/dict/data', '', 1, 1, 'C', '1', '0', 'system:dict:list',         '#',               103, 1, sysdate(), null, null, '/system/dict');
insert into sys_menu values('133', '文件配置管理',  '1',   '10', 'oss-config/index',              'system/oss/config', '', 1, 1, 'C', '1', '0', 'system:ossConfig:list',  'oss-config',                103, 1, sysdate(), null, null, '/system/oss');

-- springboot-admin监控
insert into sys_menu values('117',  'Admin监控',   '2',   '5',  'Admin',            'monitor/admin/index',         '', 1, 0, 'C', '0', '0', 'monitor:admin:list',           'admin-monitor',     103, 1, sysdate(), null, null, 'Admin监控菜单');
-- oss菜单
insert into sys_menu values('118',  '文件管理',     '1',   '10', 'oss',              'system/oss/index',            '', 1, 0, 'C', '0', '0', 'system:oss:list',              'oss',        103, 1, sysdate(), null, null, '文件管理菜单');
-- snail-job server控制台
insert into sys_menu values('120',  '任务调度中心',  '2',   '6',  'snailjob',     'monitor/snailjob/index',    '', 1, 0, 'C', '0', '0', 'monitor:snailjob:list',          'job',           103, 1, sysdate(), null, null, 'SnailJob控制台菜单');

-- 三级菜单
insert into sys_menu values('500',  '操作日志', '108', '1', 'operlog',    'monitor/operlog/index',    '', 1, 0, 'C', '0', '0', 'monitor:operlog:list',    'operlog',          103, 1, sysdate(), null, null, '操作日志菜单');
insert into sys_menu values('501',  '登录日志', '108', '2', 'logininfor', 'monitor/logininfor/index', '', 1, 0, 'C', '0', '0', 'monitor:logininfor:list', 'logininfor',    103, 1, sysdate(), null, null, '登录日志菜单');
-- 用户管理按钮
insert into sys_menu values('1001', '用户查询', '100', '1',  '', '', '', 1, 0, 'F', '0', '0', 'system:user:query',          '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1002', '用户新增', '100', '2',  '', '', '', 1, 0, 'F', '0', '0', 'system:user:add',            '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1003', '用户修改', '100', '3',  '', '', '', 1, 0, 'F', '0', '0', 'system:user:edit',           '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1004', '用户删除', '100', '4',  '', '', '', 1, 0, 'F', '0', '0', 'system:user:remove',         '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1005', '用户导出', '100', '5',  '', '', '', 1, 0, 'F', '0', '0', 'system:user:export',         '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1006', '用户导入', '100', '6',  '', '', '', 1, 0, 'F', '0', '0', 'system:user:import',         '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1007', '重置密码', '100', '7',  '', '', '', 1, 0, 'F', '0', '0', 'system:user:resetPwd',       '#', 103, 1, sysdate(), null, null, '');
-- 角色管理按钮
insert into sys_menu values('1008', '角色查询', '101', '1',  '', '', '', 1, 0, 'F', '0', '0', 'system:role:query',          '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1009', '角色新增', '101', '2',  '', '', '', 1, 0, 'F', '0', '0', 'system:role:add',            '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1010', '角色修改', '101', '3',  '', '', '', 1, 0, 'F', '0', '0', 'system:role:edit',           '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1011', '角色删除', '101', '4',  '', '', '', 1, 0, 'F', '0', '0', 'system:role:remove',         '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1012', '角色导出', '101', '5',  '', '', '', 1, 0, 'F', '0', '0', 'system:role:export',         '#', 103, 1, sysdate(), null, null, '');
-- 菜单管理按钮
insert into sys_menu values('1013', '菜单查询', '102', '1',  '', '', '', 1, 0, 'F', '0', '0', 'system:menu:query',          '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1014', '菜单新增', '102', '2',  '', '', '', 1, 0, 'F', '0', '0', 'system:menu:add',            '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1015', '菜单修改', '102', '3',  '', '', '', 1, 0, 'F', '0', '0', 'system:menu:edit',           '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1016', '菜单删除', '102', '4',  '', '', '', 1, 0, 'F', '0', '0', 'system:menu:remove',         '#', 103, 1, sysdate(), null, null, '');
-- 部门管理按钮
insert into sys_menu values('1017', '部门查询', '103', '1',  '', '', '', 1, 0, 'F', '0', '0', 'system:dept:query',          '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1018', '部门新增', '103', '2',  '', '', '', 1, 0, 'F', '0', '0', 'system:dept:add',            '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1019', '部门修改', '103', '3',  '', '', '', 1, 0, 'F', '0', '0', 'system:dept:edit',           '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1020', '部门删除', '103', '4',  '', '', '', 1, 0, 'F', '0', '0', 'system:dept:remove',         '#', 103, 1, sysdate(), null, null, '');
-- 岗位管理按钮
insert into sys_menu values('1021', '岗位查询', '104', '1',  '', '', '', 1, 0, 'F', '0', '0', 'system:post:query',          '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1022', '岗位新增', '104', '2',  '', '', '', 1, 0, 'F', '0', '0', 'system:post:add',            '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1023', '岗位修改', '104', '3',  '', '', '', 1, 0, 'F', '0', '0', 'system:post:edit',           '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1024', '岗位删除', '104', '4',  '', '', '', 1, 0, 'F', '0', '0', 'system:post:remove',         '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1025', '岗位导出', '104', '5',  '', '', '', 1, 0, 'F', '0', '0', 'system:post:export',         '#', 103, 1, sysdate(), null, null, '');
-- 字典管理按钮
insert into sys_menu values('1026', '字典查询', '105', '1', '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:query',          '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1027', '字典新增', '105', '2', '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:add',            '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1028', '字典修改', '105', '3', '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:edit',           '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1029', '字典删除', '105', '4', '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:remove',         '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1030', '字典导出', '105', '5', '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:export',         '#', 103, 1, sysdate(), null, null, '');
-- 参数设置按钮
insert into sys_menu values('1031', '参数查询', '106', '1', '#', '', '', 1, 0, 'F', '0', '0', 'system:config:query',        '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1032', '参数新增', '106', '2', '#', '', '', 1, 0, 'F', '0', '0', 'system:config:add',          '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1033', '参数修改', '106', '3', '#', '', '', 1, 0, 'F', '0', '0', 'system:config:edit',         '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1034', '参数删除', '106', '4', '#', '', '', 1, 0, 'F', '0', '0', 'system:config:remove',       '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1035', '参数导出', '106', '5', '#', '', '', 1, 0, 'F', '0', '0', 'system:config:export',       '#', 103, 1, sysdate(), null, null, '');
-- 通知公告按钮
insert into sys_menu values('1036', '公告查询', '107', '1', '#', '', '', 1, 0, 'F', '0', '0', 'system:notice:query',        '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1037', '公告新增', '107', '2', '#', '', '', 1, 0, 'F', '0', '0', 'system:notice:add',          '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1038', '公告修改', '107', '3', '#', '', '', 1, 0, 'F', '0', '0', 'system:notice:edit',         '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1039', '公告删除', '107', '4', '#', '', '', 1, 0, 'F', '0', '0', 'system:notice:remove',       '#', 103, 1, sysdate(), null, null, '');
-- 操作日志按钮
insert into sys_menu values('1040', '操作查询', '500', '1', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:query',      '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1041', '操作删除', '500', '2', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:remove',     '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1042', '日志导出', '500', '4', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:export',     '#', 103, 1, sysdate(), null, null, '');
-- 登录日志按钮
insert into sys_menu values('1043', '登录查询', '501', '1', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:query',   '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1044', '登录删除', '501', '2', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:remove',  '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1045', '日志导出', '501', '3', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:export',  '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1050', '账户解锁', '501', '4', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:unlock',  '#', 103, 1, sysdate(), null, null, '');
-- 在线用户按钮
insert into sys_menu values('1046', '在线查询', '109', '1', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:online:query',       '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1047', '批量强退', '109', '2', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:online:batchLogout', '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1048', '单条强退', '109', '3', '#', '', '', 1, 0, 'F', '0', '0', 'monitor:online:forceLogout', '#', 103, 1, sysdate(), null, null, '');
-- 代码生成按钮
insert into sys_menu values('1055', '生成查询', '115', '1', '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:query',             '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1056', '生成修改', '115', '2', '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:edit',              '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1057', '生成删除', '115', '3', '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:remove',            '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1058', '导入代码', '115', '2', '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:import',            '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1059', '预览代码', '115', '4', '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:preview',           '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1060', '生成代码', '115', '5', '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:code',              '#', 103, 1, sysdate(), null, null, '');
-- oss相关按钮
insert into sys_menu values('1600', '文件查询', '118', '1', '#', '', '', 1, 0, 'F', '0', '0', 'system:oss:query',        '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1601', '文件上传', '118', '2', '#', '', '', 1, 0, 'F', '0', '0', 'system:oss:upload',       '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1602', '文件下载', '118', '3', '#', '', '', 1, 0, 'F', '0', '0', 'system:oss:download',     '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1603', '文件删除', '118', '4', '#', '', '', 1, 0, 'F', '0', '0', 'system:oss:remove',       '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1620', '配置列表', '118', '5', '#', '', '', 1, 0, 'F', '0', '0', 'system:ossConfig:list',        '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1621', '配置添加', '118', '6', '#', '', '', 1, 0, 'F', '0', '0', 'system:ossConfig:add',         '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1622', '配置编辑', '118', '6', '#', '', '', 1, 0, 'F', '0', '0', 'system:ossConfig:edit',        '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1623', '配置删除', '118', '6', '#', '', '', 1, 0, 'F', '0', '0', 'system:ossConfig:remove',      '#', 103, 1, sysdate(), null, null, '');

-- 租户管理相关按钮
insert into sys_menu values ('1606', '租户查询', '121', '1', '#', '', '', 1, 0, 'F', '0', '0', 'system:tenant:query',   '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values ('1607', '租户新增', '121', '2', '#', '', '', 1, 0, 'F', '0', '0', 'system:tenant:add',     '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values ('1608', '租户修改', '121', '3', '#', '', '', 1, 0, 'F', '0', '0', 'system:tenant:edit',    '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values ('1609', '租户删除', '121', '4', '#', '', '', 1, 0, 'F', '0', '0', 'system:tenant:remove',  '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values ('1610', '租户导出', '121', '5', '#', '', '', 1, 0, 'F', '0', '0', 'system:tenant:export',  '#', 103, 1, sysdate(), null, null, '');
-- 租户套餐管理相关按钮
insert into sys_menu values ('1611', '租户套餐查询', '122', '1', '#', '', '', 1, 0, 'F', '0', '0', 'system:tenantPackage:query',   '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values ('1612', '租户套餐新增', '122', '2', '#', '', '', 1, 0, 'F', '0', '0', 'system:tenantPackage:add',     '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values ('1613', '租户套餐修改', '122', '3', '#', '', '', 1, 0, 'F', '0', '0', 'system:tenantPackage:edit',    '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values ('1614', '租户套餐删除', '122', '4', '#', '', '', 1, 0, 'F', '0', '0', 'system:tenantPackage:remove',  '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values ('1615', '租户套餐导出', '122', '5', '#', '', '', 1, 0, 'F', '0', '0', 'system:tenantPackage:export',  '#', 103, 1, sysdate(), null, null, '');
-- 客户端管理按钮
insert into sys_menu values('1061', '客户端管理查询', '123', '1',  '#', '', '', 1, 0, 'F', '0', '0', 'system:client:query',        '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1062', '客户端管理新增', '123', '2',  '#', '', '', 1, 0, 'F', '0', '0', 'system:client:add',          '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1063', '客户端管理修改', '123', '3',  '#', '', '', 1, 0, 'F', '0', '0', 'system:client:edit',         '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1064', '客户端管理删除', '123', '4',  '#', '', '', 1, 0, 'F', '0', '0', 'system:client:remove',       '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1065', '客户端管理导出', '123', '5',  '#', '', '', 1, 0, 'F', '0', '0', 'system:client:export',       '#', 103, 1, sysdate(), null, null, '');
-- 测试菜单
insert into sys_menu values('1500', '测试单表',      '5',    '1', 'demo', 'demo/demo/index', '',  1, 0, 'C', '0', '0', 'demo:demo:list', '#', 103, 1, sysdate(), null, null, '测试单表菜单');
insert into sys_menu values('1501', '测试单表查询',   '1500', '1', '#',    '', '',  1, 0, 'F', '0', '0', 'demo:demo:query',               '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1502', '测试单表新增',   '1500', '2', '#',    '', '',  1, 0, 'F', '0', '0', 'demo:demo:add',                 '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1503', '测试单表修改',   '1500', '3', '#',    '', '',  1, 0, 'F', '0', '0', 'demo:demo:edit',                '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1504', '测试单表删除',   '1500', '4', '#',    '', '',  1, 0, 'F', '0', '0', 'demo:demo:remove',              '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1505', '测试单表导出',   '1500', '5', '#',    '', '',  1, 0, 'F', '0', '0', 'demo:demo:export',              '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1506', '测试树表',      '5',    '1', 'tree', 'demo/tree/index', '',  1, 0, 'C', '0', '0', 'demo:tree:list', '#', 103, 1, sysdate(), null, null, '测试树表菜单');
insert into sys_menu values('1507', '测试树表查询',   '1506', '1', '#',    '', '',  1, 0, 'F', '0', '0', 'demo:tree:query',               '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1508', '测试树表新增',   '1506', '2', '#',    '', '',  1, 0, 'F', '0', '0', 'demo:tree:add',                 '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1509', '测试树表修改',   '1506', '3', '#',    '', '',  1, 0, 'F', '0', '0', 'demo:tree:edit',                '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1510', '测试树表删除',   '1506', '4', '#',    '', '',  1, 0, 'F', '0', '0', 'demo:tree:remove',              '#', 103, 1, sysdate(), null, null, '');
insert into sys_menu values('1511', '测试树表导出',   '1506', '5', '#',    '', '',  1, 0, 'F', '0', '0', 'demo:tree:export',              '#', 103, 1, sysdate(), null, null, '');

-- ----------------------------
-- 6、用户和角色关联表  用户N-1角色
-- ----------------------------
create table sys_user_role (
    user_id   bigint(20) not null comment '用户ID',
    role_id   bigint(20) not null comment '角色ID',
    primary key(user_id, role_id)
) engine=innodb comment = '用户和角色关联表';

-- ----------------------------
-- 初始化-用户和角色关联表数据
-- ----------------------------
insert into sys_user_role values ('1', '1');
insert into sys_user_role values ('3', '3');
insert into sys_user_role values ('4', '4');

-- ----------------------------
-- 7、角色和菜单关联表  角色1-N菜单
-- ----------------------------
create table sys_role_menu (
    role_id   bigint(20) not null comment '角色ID',
    menu_id   bigint(20) not null comment '菜单ID',
    primary key(role_id, menu_id)
) engine=innodb comment = '角色和菜单关联表';

-- ----------------------------
-- 初始化-角色和菜单关联表数据
-- ----------------------------
insert into sys_role_menu values ('3', '1');
insert into sys_role_menu values ('3', '5');
insert into sys_role_menu values ('3', '100');
insert into sys_role_menu values ('3', '101');
insert into sys_role_menu values ('3', '102');
insert into sys_role_menu values ('3', '103');
insert into sys_role_menu values ('3', '104');
insert into sys_role_menu values ('3', '105');
insert into sys_role_menu values ('3', '106');
insert into sys_role_menu values ('3', '107');
insert into sys_role_menu values ('3', '108');
insert into sys_role_menu values ('3', '118');
insert into sys_role_menu values ('3', '123');
insert into sys_role_menu values ('3', '131');
insert into sys_role_menu values ('3', '132');
insert into sys_role_menu values ('3', '133');
insert into sys_role_menu values ('3', '500');
insert into sys_role_menu values ('3', '501');
insert into sys_role_menu values ('3', '1001');
insert into sys_role_menu values ('3', '1002');
insert into sys_role_menu values ('3', '1003');
insert into sys_role_menu values ('3', '1004');
insert into sys_role_menu values ('3', '1005');
insert into sys_role_menu values ('3', '1006');
insert into sys_role_menu values ('3', '1007');
insert into sys_role_menu values ('3', '1008');
insert into sys_role_menu values ('3', '1009');
insert into sys_role_menu values ('3', '1010');
insert into sys_role_menu values ('3', '1011');
insert into sys_role_menu values ('3', '1012');
insert into sys_role_menu values ('3', '1013');
insert into sys_role_menu values ('3', '1014');
insert into sys_role_menu values ('3', '1015');
insert into sys_role_menu values ('3', '1016');
insert into sys_role_menu values ('3', '1017');
insert into sys_role_menu values ('3', '1018');
insert into sys_role_menu values ('3', '1019');
insert into sys_role_menu values ('3', '1020');
insert into sys_role_menu values ('3', '1021');
insert into sys_role_menu values ('3', '1022');
insert into sys_role_menu values ('3', '1023');
insert into sys_role_menu values ('3', '1024');
insert into sys_role_menu values ('3', '1025');
insert into sys_role_menu values ('3', '1026');
insert into sys_role_menu values ('3', '1027');
insert into sys_role_menu values ('3', '1028');
insert into sys_role_menu values ('3', '1029');
insert into sys_role_menu values ('3', '1030');
insert into sys_role_menu values ('3', '1031');
insert into sys_role_menu values ('3', '1032');
insert into sys_role_menu values ('3', '1033');
insert into sys_role_menu values ('3', '1034');
insert into sys_role_menu values ('3', '1035');
insert into sys_role_menu values ('3', '1036');
insert into sys_role_menu values ('3', '1037');
insert into sys_role_menu values ('3', '1038');
insert into sys_role_menu values ('3', '1039');
insert into sys_role_menu values ('3', '1040');
insert into sys_role_menu values ('3', '1041');
insert into sys_role_menu values ('3', '1042');
insert into sys_role_menu values ('3', '1043');
insert into sys_role_menu values ('3', '1044');
insert into sys_role_menu values ('3', '1045');
insert into sys_role_menu values ('3', '1050');
insert into sys_role_menu values ('3', '1061');
insert into sys_role_menu values ('3', '1062');
insert into sys_role_menu values ('3', '1063');
insert into sys_role_menu values ('3', '1064');
insert into sys_role_menu values ('3', '1065');
insert into sys_role_menu values ('3', '1500');
insert into sys_role_menu values ('3', '1501');
insert into sys_role_menu values ('3', '1502');
insert into sys_role_menu values ('3', '1503');
insert into sys_role_menu values ('3', '1504');
insert into sys_role_menu values ('3', '1505');
insert into sys_role_menu values ('3', '1506');
insert into sys_role_menu values ('3', '1507');
insert into sys_role_menu values ('3', '1508');
insert into sys_role_menu values ('3', '1509');
insert into sys_role_menu values ('3', '1510');
insert into sys_role_menu values ('3', '1511');
insert into sys_role_menu values ('3', '1600');
insert into sys_role_menu values ('3', '1601');
insert into sys_role_menu values ('3', '1602');
insert into sys_role_menu values ('3', '1603');
insert into sys_role_menu values ('3', '1620');
insert into sys_role_menu values ('3', '1621');
insert into sys_role_menu values ('3', '1622');
insert into sys_role_menu values ('3', '1623');
insert into sys_role_menu values ('4', '5');
insert into sys_role_menu values ('4', '1500');
insert into sys_role_menu values ('4', '1501');
insert into sys_role_menu values ('4', '1502');
insert into sys_role_menu values ('4', '1503');
insert into sys_role_menu values ('4', '1504');
insert into sys_role_menu values ('4', '1505');
insert into sys_role_menu values ('4', '1506');
insert into sys_role_menu values ('4', '1507');
insert into sys_role_menu values ('4', '1508');
insert into sys_role_menu values ('4', '1509');
insert into sys_role_menu values ('4', '1510');
insert into sys_role_menu values ('4', '1511');

-- ----------------------------
-- 8、角色和部门关联表  角色1-N部门
-- ----------------------------
create table sys_role_dept (
    role_id   bigint(20) not null comment '角色ID',
    dept_id   bigint(20) not null comment '部门ID',
    primary key(role_id, dept_id)
) engine=innodb comment = '角色和部门关联表';

-- ----------------------------
-- 9、用户与岗位关联表  用户1-N岗位
-- ----------------------------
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
insert into sys_user_post values ('3', '2');
insert into sys_user_post values ('4', '4');

-- ----------------------------
-- 10、操作日志记录
-- ----------------------------
create table sys_oper_log (
    oper_id           bigint(20)      not null                   comment '日志主键',
    tenant_id         varchar(20)     default '000000'           comment '租户编号',
    title             varchar(50)     default ''                 comment '模块标题',
    business_type     int(2)          default 0                  comment '业务类型（0其它 1新增 2修改 3删除）',
    method            varchar(100)    default ''                 comment '方法名称',
    request_method    varchar(10)     default ''                 comment '请求方式',
    operator_type     int(1)          default 0                  comment '操作类别（0其它 1后台用户 2手机端用户）',
    oper_name         varchar(50)     default ''                 comment '操作人员',
    dept_name         varchar(50)     default ''                 comment '部门名称',
    oper_url          varchar(255)    default ''                 comment '请求URL',
    oper_ip           varchar(128)    default ''                 comment '主机地址',
    oper_location     varchar(255)    default ''                 comment '操作地点',
    oper_param        varchar(4000)   default ''                 comment '请求参数',
    json_result       varchar(4000)   default ''                 comment '返回参数',
    status            int(1)          default 0                  comment '操作状态（0正常 1异常）',
    error_msg         varchar(4000)   default ''                 comment '错误消息',
    oper_time         datetime                                   comment '操作时间',
    cost_time         bigint(20)      default 0                  comment '消耗时间',
    operator_id       bigint(20)      default null               comment '操作人用户ID（登录用户 userId）',
    module            varchar(50)     default null               comment '操作模块（@Log.title）',
    action            varchar(20)     default null               comment '动作枚举名（@Log.businessType.name）',
    biz_type          varchar(50)     default null               comment '业务对象类型',
    biz_id            bigint(20)      default null               comment '业务对象ID',
    permission_code   varchar(80)     default null               comment '权限码（@SaCheckPermission）',
    request_id        varchar(64)     default null               comment '请求ID（X-Request-Id）',
    before_json       json                                       comment '变更前快照（写入前脱敏）',
    after_json        json                                       comment '变更后快照（写入前脱敏）',
    diff_json         json                                       comment '字段级变更差异（写入前脱敏）',
    user_agent        varchar(255)    default null               comment 'User-Agent（截断255）',
    duration_ms       int(11)         default null               comment '耗时毫秒',
    primary key (oper_id),
    key idx_sys_oper_log_bt (business_type),
    key idx_sys_oper_log_s  (status),
    key idx_sys_oper_log_ot (oper_time),
    key idx_sys_oper_log_bt_bi (biz_type, biz_id),
    key idx_sys_oper_log_oi_ot (operator_id, oper_time)
) engine=innodb comment = '操作日志记录';


-- ----------------------------
-- 11、字典类型表
-- ----------------------------
create table sys_dict_type
(
    dict_id          bigint(20)      not null                   comment '字典主键',
    tenant_id        varchar(20)     default '000000'           comment '租户编号',
    dict_name        varchar(100)    default ''                 comment '字典名称',
    dict_type        varchar(100)    default ''                 comment '字典类型',
    create_dept      bigint(20)      default null               comment '创建部门',
    create_by        bigint(20)      default null               comment '创建者',
    create_time      datetime                                   comment '创建时间',
    update_by        bigint(20)      default null               comment '更新者',
    update_time      datetime                                   comment '更新时间',
    remark           varchar(500)    default null               comment '备注',
    status           varchar(16)     default null               comment '状态：enabled/disabled（I1-03）',
    primary key (dict_id),
    unique (tenant_id, dict_type)
) engine=innodb comment = '字典类型表';

insert into sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark) values(1, '000000', '用户性别', 'sys_user_sex',        103, 1, sysdate(), null, null, '用户性别列表');
insert into sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark) values(2, '000000', '菜单状态', 'sys_show_hide',       103, 1, sysdate(), null, null, '菜单状态列表');
insert into sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark) values(3, '000000', '系统开关', 'sys_normal_disable',  103, 1, sysdate(), null, null, '系统开关列表');
insert into sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark) values(6, '000000', '系统是否', 'sys_yes_no',          103, 1, sysdate(), null, null, '系统是否列表');
insert into sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark) values(7, '000000', '通知类型', 'sys_notice_type',     103, 1, sysdate(), null, null, '通知类型列表');
insert into sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark) values(8, '000000', '通知状态', 'sys_notice_status',   103, 1, sysdate(), null, null, '通知状态列表');
insert into sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark) values(9, '000000', '操作类型', 'sys_oper_type',       103, 1, sysdate(), null, null, '操作类型列表');
insert into sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark) values(10, '000000', '系统状态', 'sys_common_status',  103, 1, sysdate(), null, null, '登录状态列表');
insert into sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark) values(11, '000000', '授权类型', 'sys_grant_type',     103, 1, sysdate(), null, null, '认证授权类型');
insert into sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark) values(12, '000000', '设备类型', 'sys_device_type',    103, 1, sysdate(), null, null, '客户端设备类型');


-- ----------------------------
-- 12、字典数据表
-- ----------------------------
create table sys_dict_data
(
    dict_code        bigint(20)      not null                   comment '字典编码',
    tenant_id        varchar(20)     default '000000'           comment '租户编号',
    dict_sort        int(4)          default 0                  comment '字典排序',
    dict_label       varchar(100)    default ''                 comment '字典标签',
    dict_value       varchar(100)    default ''                 comment '字典键值',
    dict_type        varchar(100)    default ''                 comment '字典类型',
    css_class        varchar(100)    default null               comment '样式属性（其他样式扩展）',
    list_class       varchar(100)    default null               comment '表格回显样式',
    is_default       char(1)         default 'N'                comment '是否默认（Y是 N否）',
    create_dept      bigint(20)      default null               comment '创建部门',
    create_by        bigint(20)      default null               comment '创建者',
    create_time      datetime                                   comment '创建时间',
    update_by        bigint(20)      default null               comment '更新者',
    update_time      datetime                                   comment '更新时间',
    remark           varchar(500)    default null               comment '备注',
    status           varchar(16)     default null               comment '状态：enabled/disabled（I1-03）',
    ext_json         json            default null               comment '扩展 JSON（I1-03）',
    primary key (dict_code),
    unique key uk_sys_dict_data_dv (tenant_id, dict_type, dict_value)
) engine=innodb comment = '字典数据表';

insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(1, '000000', 1,  '男',       '0',       'sys_user_sex',        '',   '',        'Y', 103, 1, sysdate(), null, null, '性别男');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(2, '000000', 2,  '女',       '1',       'sys_user_sex',        '',   '',        'N', 103, 1, sysdate(), null, null, '性别女');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(3, '000000', 3,  '未知',     '2',       'sys_user_sex',        '',   '',        'N', 103, 1, sysdate(), null, null, '性别未知');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(4, '000000', 1,  '显示',     '0',       'sys_show_hide',       '',   'primary', 'Y', 103, 1, sysdate(), null, null, '显示菜单');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(5, '000000', 2,  '隐藏',     '1',       'sys_show_hide',       '',   'danger',  'N', 103, 1, sysdate(), null, null, '隐藏菜单');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(6, '000000', 1,  '正常',     '0',       'sys_normal_disable',  '',   'primary', 'Y', 103, 1, sysdate(), null, null, '正常状态');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(7, '000000', 2,  '停用',     '1',       'sys_normal_disable',  '',   'danger',  'N', 103, 1, sysdate(), null, null, '停用状态');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(12, '000000', 1,  '是',       'Y',       'sys_yes_no',          '',   'primary', 'Y', 103, 1, sysdate(), null, null, '系统默认是');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(13, '000000', 2,  '否',       'N',       'sys_yes_no',          '',   'danger',  'N', 103, 1, sysdate(), null, null, '系统默认否');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(14, '000000', 1,  '通知',     '1',       'sys_notice_type',     '',   'warning', 'Y', 103, 1, sysdate(), null, null, '通知');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(15, '000000', 2,  '公告',     '2',       'sys_notice_type',     '',   'success', 'N', 103, 1, sysdate(), null, null, '公告');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(16, '000000', 1,  '正常',     '0',       'sys_notice_status',   '',   'primary', 'Y', 103, 1, sysdate(), null, null, '正常状态');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(17, '000000', 2,  '关闭',     '1',       'sys_notice_status',   '',   'danger',  'N', 103, 1, sysdate(), null, null, '关闭状态');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(29, '000000', 99, '其他',     '0',       'sys_oper_type',       '',   'info',    'N', 103, 1, sysdate(), null, null, '其他操作');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(18, '000000', 1,  '新增',     '1',       'sys_oper_type',       '',   'info',    'N', 103, 1, sysdate(), null, null, '新增操作');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(19, '000000', 2,  '修改',     '2',       'sys_oper_type',       '',   'info',    'N', 103, 1, sysdate(), null, null, '修改操作');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(20, '000000', 3,  '删除',     '3',       'sys_oper_type',       '',   'danger',  'N', 103, 1, sysdate(), null, null, '删除操作');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(21, '000000', 4,  '授权',     '4',       'sys_oper_type',       '',   'primary', 'N', 103, 1, sysdate(), null, null, '授权操作');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(22, '000000', 5,  '导出',     '5',       'sys_oper_type',       '',   'warning', 'N', 103, 1, sysdate(), null, null, '导出操作');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(23, '000000', 6,  '导入',     '6',       'sys_oper_type',       '',   'warning', 'N', 103, 1, sysdate(), null, null, '导入操作');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(24, '000000', 7,  '强退',     '7',       'sys_oper_type',       '',   'danger',  'N', 103, 1, sysdate(), null, null, '强退操作');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(25, '000000', 8,  '生成代码', '8',       'sys_oper_type',       '',   'warning', 'N', 103, 1, sysdate(), null, null, '生成操作');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(26, '000000', 9,  '清空数据', '9',       'sys_oper_type',       '',   'danger',  'N', 103, 1, sysdate(), null, null, '清空操作');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(27, '000000', 1,  '成功',     '0',       'sys_common_status',   '',   'primary', 'N', 103, 1, sysdate(), null, null, '正常状态');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(28, '000000', 2,  '失败',     '1',       'sys_common_status',   '',   'danger',  'N', 103, 1, sysdate(), null, null, '停用状态');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(30, '000000', 0,  '密码认证', 'password',   'sys_grant_type',   'el-check-tag',   'default', 'N', 103, 1, sysdate(), null, null, '密码认证');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(31, '000000', 0,  '短信认证', 'sms',        'sys_grant_type',   'el-check-tag',   'default', 'N', 103, 1, sysdate(), null, null, '短信认证');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(32, '000000', 0,  '邮件认证', 'email',      'sys_grant_type',   'el-check-tag',   'default', 'N', 103, 1, sysdate(), null, null, '邮件认证');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(33, '000000', 0,  '小程序认证', 'xcx',      'sys_grant_type',   'el-check-tag',   'default', 'N', 103, 1, sysdate(), null, null, '小程序认证');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(34, '000000', 0,  '三方登录认证', 'social', 'sys_grant_type',   'el-check-tag',   'default', 'N', 103, 1, sysdate(), null, null, '三方登录认证');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(35, '000000', 0,  'PC',    'pc',         'sys_device_type',     '',   'default', 'N', 103, 1, sysdate(), null, null, 'PC');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(36, '000000', 0,  '安卓', 'android',     'sys_device_type',     '',   'default', 'N', 103, 1, sysdate(), null, null, '安卓');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(37, '000000', 0,  'iOS', 'ios',          'sys_device_type',     '',   'default', 'N', 103, 1, sysdate(), null, null, 'iOS');
insert into sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark) values(38, '000000', 0,  '小程序', 'xcx',       'sys_device_type',     '',   'default', 'N', 103, 1, sysdate(), null, null, '小程序');


-- ----------------------------
-- 13、参数配置表
-- ----------------------------
create table sys_config (
    config_id         bigint(20)      not null                   comment '参数主键',
    tenant_id         varchar(20)     default '000000'           comment '租户编号',
    config_name       varchar(100)    default ''                 comment '参数名称',
    config_key        varchar(100)    default ''                 comment '参数键名',
    config_value      varchar(500)    default ''                 comment '参数键值',
    config_type       char(1)         default 'N'                comment '系统内置（Y是 N否）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    remark            varchar(500)    default null               comment '备注',
    primary key (config_id)
) engine=innodb comment = '参数配置表';

insert into sys_config values(1, '000000', '主框架页-默认皮肤样式名称',     'sys.index.skinName',            'skin-blue',     'Y', 103, 1, sysdate(), null, null, '蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow' );
insert into sys_config values(2, '000000', '用户管理-账号初始密码',        'sys.user.initPassword',         '123456',        'Y', 103, 1, sysdate(), null, null, '初始化密码 123456' );
insert into sys_config values(3, '000000', '主框架页-侧边栏主题',          'sys.index.sideTheme',           'theme-dark',    'Y', 103, 1, sysdate(), null, null, '深色主题theme-dark，浅色主题theme-light' );
insert into sys_config values(5, '000000', '账号自助-是否开启用户注册功能',  'sys.account.registerUser',      'false',         'Y', 103, 1, sysdate(), null, null, '是否开启注册用户功能（true开启，false关闭）');
insert into sys_config values(11, '000000', 'OSS预览列表资源开关',         'sys.oss.previewListResource',   'true',          'Y', 103, 1, sysdate(), null, null, 'true:开启, false:关闭');
insert into sys_config values(101, '000000', '预约响应时限（小时）', 'appointment_response_hours', '24', 'Y', 103, 1, sysdate(), null, null, '预约待处理需在 24 小时内响应（ADM-M15-07）');
insert into sys_config values(102, '000000', '预约超时升级（小时）', 'appointment_escalate_hours', '48', 'Y', 103, 1, sysdate(), null, null, '超过 48 小时进入运营待办（ADM-M15-07）');
insert into sys_config values(103, '000000', '订单支付超时（分钟）', 'order_pay_timeout_minutes', '15', 'Y', 103, 1, sysdate(), null, null, '待付款 15 分钟自动取消（ADM-M15-07）');
insert into sys_config values(104, '000000', '订单自动确认收货（天）', 'order_auto_confirm_days', '7', 'Y', 103, 1, sysdate(), null, null, '自动确认收货期限（ADM-M15-07）');
insert into sys_config values(105, '000000', '订单评价超时（天）', 'order_auto_review_days', '15', 'Y', 103, 1, sysdate(), null, null, '评价超时后订单完成（TDD 8.1）');
insert into sys_config values(106, '000000', '每日推送上限（条）', 'push_daily_limit', '3', 'Y', 103, 1, sysdate(), null, null, '每用户每日营销推送上限（ADM-M15-07）');
insert into sys_config values(107, '000000', '登录失败锁定次数', 'login_fail_lock_count', '5', 'Y', 103, 1, sysdate(), null, null, '连续失败 5 次锁定（ADM-M15-07）');
insert into sys_config values(108, '000000', '登录失败锁定分钟', 'login_fail_lock_minutes', '15', 'Y', 103, 1, sysdate(), null, null, '锁定 15 分钟（ADM-M15-07）');
insert into sys_config values(109, '000000', '导出单次上限（行）', 'export_max_rows', '50000', 'Y', 103, 1, sysdate(), null, null, '单次导出行数上限（ADM-M15-07）');
insert into sys_config values(110, '000000', '汇款复核阈值（元）', 'remittance_recheck_threshold', '50000', 'Y', 103, 1, sysdate(), null, null, '≥50000 元须第二人复核（ADM-Q01）');
insert into sys_config values(111, '000000', '汇款审核时限（工作日）', 'remittance_review_sla_workdays', '1', 'Y', 103, 1, sysdate(), null, null, '1 个工作日内完成审核（ADM-Q01）');
insert into sys_config values(112, '000000', 'AI 日成本告警阈值', 'ai_daily_cost_alert', NULL, 'Y', 103, 1, sysdate(), null, null, '未给出默认金额；运营配置后生效，空=未配置不告警（ADM-M15-07/Q13）');


-- ----------------------------
-- 14、系统访问记录
-- ----------------------------
create table sys_logininfor (
    info_id        bigint(20)     not null                  comment '访问ID',
    tenant_id      varchar(20)    default '000000'          comment '租户编号',
    user_name      varchar(50)    default ''                comment '用户账号',
    client_key     varchar(32)    default ''                comment '客户端',
    device_type    varchar(32)    default ''                comment '设备类型',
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
) engine=innodb comment = '系统访问记录';


-- ----------------------------
-- 17、通知公告表
-- ----------------------------
create table sys_notice (
    notice_id         bigint(20)      not null                   comment '公告ID',
    tenant_id         varchar(20)     default '000000'           comment '租户编号',
    notice_title      varchar(50)     not null                   comment '公告标题',
    notice_type       char(1)         not null                   comment '公告类型（1通知 2公告）',
    notice_content    longblob        default null               comment '公告内容',
    status            char(1)         default '0'                comment '公告状态（0正常 1关闭）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    remark            varchar(255)    default null               comment '备注',
    primary key (notice_id)
) engine=innodb comment = '通知公告表';

-- ----------------------------
-- 初始化-公告信息表数据
-- ----------------------------
insert into sys_notice values('1', '000000', '闪留学运营管理端 V2.6.0 发布通知', '2', '<p>平台已于 2026-12-05 发布 V2.6.0 版本，新增租户套餐管理与流程委托能力，详情见版本说明。</p>', '0', 103, 1, sysdate(), null, null, '管理员');
insert into sys_notice values('2', '000000', '关于平台例行维护的通知', '1', '<p>为保障系统稳定运行，平台每周六 00:00-04:00 进行例行维护，请提前安排相关工作。</p>', '0', 103, 1, sysdate(), null, null, '管理员');


-- ----------------------------
-- 18、代码生成业务表
-- ----------------------------
create table gen_table (
    table_id          bigint(20)      not null                   comment '编号',
    data_name         varchar(200)    default ''                 comment '数据源名称',
    table_name        varchar(200)    default ''                 comment '表名称',
    table_comment     varchar(500)    default ''                 comment '表描述',
    sub_table_name    varchar(64)     default null               comment '关联子表的表名',
    sub_table_fk_name varchar(64)     default null               comment '子表关联的外键名',
    class_name        varchar(100)    default ''                 comment '实体类名称',
    tpl_category      varchar(200)    default 'crud'             comment '使用的模板（crud单表操作 tree树表操作）',
    package_name      varchar(100)                               comment '生成包路径',
    module_name       varchar(30)                                comment '生成模块名',
    business_name     varchar(30)                                comment '生成业务名',
    function_name     varchar(50)                                comment '生成功能名',
    function_author   varchar(50)                                comment '生成功能作者',
    gen_type          char(1)         default '0'                comment '生成代码方式（0zip压缩包 1自定义路径）',
    gen_path          varchar(200)    default '/'                comment '生成路径（不填默认项目路径）',
    options           varchar(1000)                              comment '其它生成选项',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    remark            varchar(500)    default null               comment '备注',
    primary key (table_id)
) engine=innodb comment = '代码生成业务表';


-- ----------------------------
-- 19、代码生成业务表字段
-- ----------------------------
create table gen_table_column (
    column_id         bigint(20)      not null                   comment '编号',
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
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (column_id)
) engine=innodb comment = '代码生成业务表字段';

-- ----------------------------
-- OSS对象存储表
-- ----------------------------
create table sys_oss (
    oss_id          bigint(20)   not null                   comment '对象存储主键',
    tenant_id       varchar(20)           default '000000'  comment '租户编号',
    file_name       varchar(255) not null default ''        comment '文件名',
    original_name   varchar(255) not null default ''        comment '原名',
    file_suffix     varchar(10)  not null default ''        comment '文件后缀名',
    url             varchar(500) not null                   comment 'URL地址',
    ext1            text                  default null      comment '扩展字段',
    create_dept     bigint(20)            default null      comment '创建部门',
    create_time     datetime              default null      comment '创建时间',
    create_by       bigint(20)            default null      comment '上传人',
    update_time     datetime              default null      comment '更新时间',
    update_by       bigint(20)            default null      comment '更新人',
    service         varchar(20)  not null default 'minio'   comment '服务商',
    primary key (oss_id)
) engine=innodb comment ='OSS对象存储表';

-- ----------------------------
-- OSS对象存储动态配置表
-- ----------------------------
create table sys_oss_config (
    oss_config_id   bigint(20)    not null                  comment '主键',
    tenant_id       varchar(20)             default '000000'comment '租户编号',
    config_key      varchar(20)   not null  default ''      comment '配置key',
    access_key      varchar(255)            default ''      comment 'accessKey',
    secret_key      varchar(255)            default ''      comment '秘钥',
    bucket_name     varchar(255)            default ''      comment '桶名称',
    prefix          varchar(255)            default ''      comment '前缀',
    endpoint        varchar(255)            default ''      comment '访问站点',
    domain          varchar(255)            default ''      comment '自定义域名',
    is_https        char(1)                 default 'N'     comment '是否https（Y=是,N=否）',
    region          varchar(255)            default ''      comment '域',
    access_policy   char(1)       not null  default '1'     comment '桶权限类型(0=private 1=public 2=custom)',
    status          char(1)                 default '1'     comment '是否默认（0=是,1=否）',
    ext1            varchar(255)            default ''      comment '扩展字段',
    create_dept     bigint(20)              default null    comment '创建部门',
    create_by       bigint(20)              default null    comment '创建者',
    create_time     datetime                default null    comment '创建时间',
    update_by       bigint(20)              default null    comment '更新者',
    update_time     datetime                default null    comment '更新时间',
    remark          varchar(500)            default null    comment '备注',
    primary key (oss_config_id)
) engine=innodb comment='对象存储配置表';

insert into sys_oss_config values (1, '000000', 'minio',  'ruoyi',            'ruoyi123',        'ruoyi',             '', '127.0.0.1:9000',                '','N', '',             '1' ,'0', '', 103, 1, sysdate(), 1, sysdate(), null);
insert into sys_oss_config values (2, '000000', 'qiniu',  'XXXXXXXXXXXXXXX',  'XXXXXXXXXXXXXXX', 'ruoyi',             '', 's3-cn-north-1.qiniucs.com',     '','N', '',             '1' ,'1', '', 103, 1, sysdate(), 1, sysdate(), null);
insert into sys_oss_config values (3, '000000', 'aliyun', 'XXXXXXXXXXXXXXX',  'XXXXXXXXXXXXXXX', 'ruoyi',             '', 'oss-cn-beijing.aliyuncs.com',   '','N', '',             '1' ,'1', '', 103, 1, sysdate(), 1, sysdate(), null);
insert into sys_oss_config values (4, '000000', 'qcloud', 'XXXXXXXXXXXXXXX',  'XXXXXXXXXXXXXXX', 'ruoyi-1240000000',  '', 'cos.ap-beijing.myqcloud.com',   '','N', 'ap-beijing',   '1' ,'1', '', 103, 1, sysdate(), 1, sysdate(), null);
insert into sys_oss_config values (5, '000000', 'image',  'ruoyi',            'ruoyi123',        'ruoyi',             'image', '127.0.0.1:9000',           '','N', '',             '1' ,'1', '', 103, 1, sysdate(), 1, sysdate(), null);

-- ----------------------------
-- 系统授权表
-- ----------------------------
create table sys_client (
    id                  bigint(20)    not null            comment 'id',
    client_id           varchar(64)   default null        comment '客户端id',
    client_key          varchar(32)   default null        comment '客户端key',
    client_secret       varchar(255)  default null        comment '客户端秘钥',
    grant_type          varchar(255)  default null        comment '授权类型',
    device_type         varchar(32)   default null        comment '设备类型',
    active_timeout      int(11)       default 1800        comment 'token活跃超时时间',
    timeout             int(11)       default 604800      comment 'token固定超时',
    status              char(1)       default '0'         comment '状态（0正常 1停用）',
    del_flag            char(1)       default '0'         comment '删除标志（0代表存在 1代表删除）',
    create_dept         bigint(20)    default null        comment '创建部门',
    create_by           bigint(20)    default null        comment '创建者',
    create_time         datetime      default null        comment '创建时间',
    update_by           bigint(20)    default null        comment '更新者',
    update_time         datetime      default null        comment '更新时间',
    primary key (id)
) engine=innodb comment='系统授权表';

insert into sys_client values (1, 'e5cd7e4891bf95d1d19206ce24a7b32e', 'pc', 'pc123', 'password,social', 'pc', 1800, 604800, 0, 0, 103, 1, sysdate(), 1, sysdate());
insert into sys_client values (2, '428a8310cd442757ae699df5d894f051', 'app', 'app123', 'password,sms,social', 'android', 1800, 604800, 0, 0, 103, 1, sysdate(), 1, sysdate());


CREATE TABLE test_demo
(
    id          bigint(0)    NOT NULL COMMENT '主键',
    tenant_id   varchar(20)  NULL DEFAULT '000000' COMMENT '租户编号',
    dept_id     bigint(0)    NULL DEFAULT NULL COMMENT '部门id',
    user_id     bigint(0)    NULL DEFAULT NULL COMMENT '用户id',
    order_num   int(0)       NULL DEFAULT 0 COMMENT '排序号',
    test_key    varchar(255) NULL DEFAULT NULL COMMENT 'key键',
    value       varchar(255) NULL DEFAULT NULL COMMENT '值',
    version     int(0)       NULL DEFAULT 0 COMMENT '版本',
    create_dept bigint(0)    NULL DEFAULT NULL COMMENT '创建部门',
    create_time datetime(0)  NULL DEFAULT NULL COMMENT '创建时间',
    create_by   bigint(0)    NULL DEFAULT NULL COMMENT '创建人',
    update_time datetime(0)  NULL DEFAULT NULL COMMENT '更新时间',
    update_by   bigint(0)    NULL DEFAULT NULL COMMENT '更新人',
    del_flag    int(0)       NULL DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id) USING BTREE
) ENGINE = InnoDB COMMENT = '测试单表';

CREATE TABLE test_tree
(
    id          bigint(0)    NOT NULL COMMENT '主键',
    tenant_id   varchar(20)  NULL DEFAULT '000000' COMMENT '租户编号',
    parent_id   bigint(0)    NULL DEFAULT 0 COMMENT '父id',
    dept_id     bigint(0)    NULL DEFAULT NULL COMMENT '部门id',
    user_id     bigint(0)    NULL DEFAULT NULL COMMENT '用户id',
    tree_name   varchar(255) NULL DEFAULT NULL COMMENT '值',
    version     int(0)       NULL DEFAULT 0 COMMENT '版本',
    create_dept bigint(0)    NULL DEFAULT NULL COMMENT '创建部门',
    create_time datetime(0)  NULL DEFAULT NULL COMMENT '创建时间',
    create_by   bigint(0)    NULL DEFAULT NULL COMMENT '创建人',
    update_time datetime(0)  NULL DEFAULT NULL COMMENT '更新时间',
    update_by   bigint(0)    NULL DEFAULT NULL COMMENT '更新人',
    del_flag    int(0)       NULL DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id) USING BTREE
) ENGINE = InnoDB COMMENT = '测试树表';

-- [基础数据库] 演示/业务数据仅在 全量数据库(full/) 中, 此处不导入

-- [基础数据库] 演示/业务数据仅在 全量数据库(full/) 中, 此处不导入


-- ----------------------------
-- 测试菜单扩展：多条件搜索 / 主从表 / 复杂表单
-- ----------------------------
CREATE TABLE test_search
(
    id          bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id   varchar(20)  NULL DEFAULT '000000' COMMENT '租户编号',
    search_key  varchar(64)  NOT NULL COMMENT '事项编号',
    subject     varchar(128) NOT NULL COMMENT '事项主题',
    category    varchar(32)  NULL DEFAULT NULL COMMENT '事项类别',
    level       varchar(32)  NULL DEFAULT NULL COMMENT '优先级',
    status      char(1)      NULL DEFAULT '0' COMMENT '状态',
    source      varchar(32)  NULL DEFAULT NULL COMMENT '来源',
    region      varchar(32)  NULL DEFAULT NULL COMMENT '所属地区',
    dept_id     bigint       NULL DEFAULT NULL COMMENT '归属部门',
    user_id     bigint       NULL DEFAULT NULL COMMENT '负责人',
    amount      decimal(12, 2) NULL DEFAULT 0.00 COMMENT '金额',
    score       int          NULL DEFAULT 0 COMMENT '评分',
    urgent      char(1)      NULL DEFAULT '0' COMMENT '是否加急',
    tags        varchar(255) NULL DEFAULT NULL COMMENT '标签',
    create_dept bigint       NULL DEFAULT NULL COMMENT '创建部门',
    create_time datetime     NULL DEFAULT NULL COMMENT '创建时间',
    create_by   bigint       NULL DEFAULT NULL COMMENT '创建人',
    update_time datetime     NULL DEFAULT NULL COMMENT '更新时间',
    update_by   bigint       NULL DEFAULT NULL COMMENT '更新人',
    del_flag    int          NULL DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id) USING BTREE,
    KEY idx_test_search_key (search_key)
) ENGINE = InnoDB COMMENT = '测试搜索';

CREATE TABLE test_order
(
    id           bigint         NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id    varchar(20)    NULL DEFAULT '000000' COMMENT '租户编号',
    order_no     varchar(32)    NOT NULL COMMENT '订单编号',
    title        varchar(128)   NOT NULL COMMENT '订单标题',
    supplier     varchar(128)   NULL DEFAULT NULL COMMENT '供应商',
    order_date   date           NULL DEFAULT NULL COMMENT '下单日期',
    status       char(1)        NULL DEFAULT '0' COMMENT '状态',
    total_amount decimal(12, 2) NULL DEFAULT 0.00 COMMENT '订单总额',
    remark       varchar(500)   NULL DEFAULT NULL COMMENT '备注',
    create_dept  bigint         NULL DEFAULT NULL COMMENT '创建部门',
    create_time  datetime       NULL DEFAULT NULL COMMENT '创建时间',
    create_by    bigint         NULL DEFAULT NULL COMMENT '创建人',
    update_time  datetime       NULL DEFAULT NULL COMMENT '更新时间',
    update_by    bigint         NULL DEFAULT NULL COMMENT '更新人',
    del_flag     int            NULL DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id) USING BTREE
) ENGINE = InnoDB COMMENT = '测试主从-订单';

CREATE TABLE test_order_item
(
    id           bigint         NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id    varchar(20)    NULL DEFAULT '000000' COMMENT '租户编号',
    order_id     bigint         NOT NULL COMMENT '订单id',
    product_name varchar(128)   NOT NULL COMMENT '产品名称',
    spec         varchar(64)    NULL DEFAULT NULL COMMENT '规格型号',
    quantity     int            NULL DEFAULT 0 COMMENT '数量',
    price        decimal(12, 2) NULL DEFAULT 0.00 COMMENT '单价',
    amount       decimal(12, 2) NULL DEFAULT 0.00 COMMENT '金额',
    sort         int            NULL DEFAULT 0 COMMENT '排序号',
    create_dept  bigint         NULL DEFAULT NULL COMMENT '创建部门',
    create_time  datetime       NULL DEFAULT NULL COMMENT '创建时间',
    create_by    bigint         NULL DEFAULT NULL COMMENT '创建人',
    update_time  datetime       NULL DEFAULT NULL COMMENT '更新时间',
    update_by    bigint         NULL DEFAULT NULL COMMENT '更新人',
    del_flag     int            NULL DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id) USING BTREE,
    KEY idx_test_order_item_order (order_id)
) ENGINE = InnoDB COMMENT = '测试主从-订单明细';

CREATE TABLE test_contract
(
    id                   bigint         NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id            varchar(20)    NULL DEFAULT '000000' COMMENT '租户编号',
    contract_no          varchar(32)    NOT NULL COMMENT '合同编号',
    contract_name        varchar(128)   NOT NULL COMMENT '合同名称',
    contract_type        varchar(32)    NULL DEFAULT NULL COMMENT '合同类型',
    contract_status      char(1)        NULL DEFAULT '0' COMMENT '合同状态',
    sign_date            date           NULL DEFAULT NULL COMMENT '签订日期',
    effective_date       date           NULL DEFAULT NULL COMMENT '生效日期',
    expire_date          date           NULL DEFAULT NULL COMMENT '到期日期',
    sign_dept_id         bigint         NULL DEFAULT NULL COMMENT '签约部门',
    signer_user_id       bigint         NULL DEFAULT NULL COMMENT '签约人',
    contact_phone        varchar(20)    NULL DEFAULT NULL COMMENT '联系电话',
    partner_name         varchar(128)   NULL DEFAULT NULL COMMENT '对方单位',
    partner_contact      varchar(64)    NULL DEFAULT NULL COMMENT '对方联系人',
    partner_phone        varchar(20)    NULL DEFAULT NULL COMMENT '对方电话',
    contract_source      varchar(32)    NULL DEFAULT NULL COMMENT '合同来源',
    amount               decimal(14, 2) NULL DEFAULT 0.00 COMMENT '合同金额',
    tax_rate             decimal(5, 2)  NULL DEFAULT 0.00 COMMENT '税率(%)',
    tax_amount           decimal(14, 2) NULL DEFAULT 0.00 COMMENT '含税金额',
    payment_method       varchar(32)    NULL DEFAULT NULL COMMENT '付款方式',
    payment_cycle        varchar(32)    NULL DEFAULT NULL COMMENT '付款周期',
    first_payment_ratio  decimal(5, 2)  NULL DEFAULT 0.00 COMMENT '首付款比例(%)',
    warranty_ratio       decimal(5, 2)  NULL DEFAULT 0.00 COMMENT '质保金比例(%)',
    invoice_type         varchar(32)    NULL DEFAULT NULL COMMENT '发票类型',
    perform_status       char(1)        NULL DEFAULT '0' COMMENT '履约状态',
    perform_user_id      bigint         NULL DEFAULT NULL COMMENT '履约负责人',
    project_name         varchar(128)   NULL DEFAULT NULL COMMENT '关联项目',
    accept_method        varchar(32)    NULL DEFAULT NULL COMMENT '验收方式',
    risk_level           char(1)        NULL DEFAULT '0' COMMENT '风险等级',
    archive_no           varchar(64)    NULL DEFAULT NULL COMMENT '归档编号',
    archive_date         date           NULL DEFAULT NULL COMMENT '归档日期',
    renew_flag           char(1)        NULL DEFAULT '0' COMMENT '是否续签',
    renew_remind_date    date           NULL DEFAULT NULL COMMENT '续签提醒日期',
    attachment_desc      varchar(255)   NULL DEFAULT NULL COMMENT '附件说明',
    remark               varchar(500)   NULL DEFAULT NULL COMMENT '备注',
    create_dept          bigint         NULL DEFAULT NULL COMMENT '创建部门',
    create_time          datetime       NULL DEFAULT NULL COMMENT '创建时间',
    create_by            bigint         NULL DEFAULT NULL COMMENT '创建人',
    update_time          datetime       NULL DEFAULT NULL COMMENT '更新时间',
    update_by            bigint         NULL DEFAULT NULL COMMENT '更新人',
    del_flag             int            NULL DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id) USING BTREE,
    KEY idx_test_contract_no (contract_no)
) ENGINE = InnoDB COMMENT = '测试复杂表单-合同';

-- 测试搜索种子数据
-- [基础数据库] 演示/业务数据仅在 全量数据库(full/) 中, 此处不导入

-- 测试主从种子数据(订单)
-- [基础数据库] 演示/业务数据仅在 全量数据库(full/) 中, 此处不导入

-- 测试主从种子数据(订单明细)
-- [基础数据库] 演示/业务数据仅在 全量数据库(full/) 中, 此处不导入

-- 测试复杂表单种子数据(合同)
-- [基础数据库] 演示/业务数据仅在 全量数据库(full/) 中, 此处不导入

-- ============================================================
-- SnailJob 调度平台表与配置（两库共用）
-- ============================================================

SET NAMES utf8mb4;

CREATE TABLE `sj_namespace`
(
    `id`          bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`        varchar(64)         NOT NULL COMMENT '名称',
    `unique_id`   varchar(64)         NOT NULL COMMENT '唯一id',
    `description` varchar(256)        NOT NULL DEFAULT '' COMMENT '描述',
    `deleted`     tinyint(4)          NOT NULL DEFAULT 0 COMMENT '逻辑删除 1、删除',
    `create_dt`   datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`   datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_name` (`name`),
    UNIQUE KEY `uk_unique_id` (`unique_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='命名空间';

INSERT INTO `sj_namespace` VALUES (1, 'Development', 'dev', '', 0, now(), now());
INSERT INTO `sj_namespace` VALUES (2, 'Production', 'prod', '', 0, now(), now());

CREATE TABLE `sj_group_config`
(
    `id`                bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id`      varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `group_name`        varchar(64)         NOT NULL DEFAULT '' COMMENT '组名称',
    `description`       varchar(256)        NOT NULL DEFAULT '' COMMENT '组描述',
    `token`             varchar(64)         NOT NULL DEFAULT 'SJ_cKqBTPzCsWA3VyuCfFoccmuIEGXjr5KT' COMMENT 'token',
    `group_status`      tinyint(4)          NOT NULL DEFAULT 0 COMMENT '组状态 0、未启用 1、启用',
    `version`           int(11)             NOT NULL COMMENT '版本号',
    `group_partition`   int(11)             NOT NULL COMMENT '分区',
    `id_generator_mode` tinyint(4)          NOT NULL DEFAULT 1 COMMENT '唯一id生成模式 默认号段模式',
    `init_scene`        tinyint(4)          NOT NULL DEFAULT 0 COMMENT '是否初始化场景 0:否 1:是',
    `create_dt`         datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`         datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_namespace_id_group_name` (`namespace_id`, `group_name`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='组配置';

INSERT INTO `sj_group_config` VALUES (1, 'dev', 'ruoyi_group', '', 'SJ_cKqBTPzCsWA3VyuCfFoccmuIEGXjr5KT', 1, 1, 0, 1, 1,  now(), now());
INSERT INTO `sj_group_config` VALUES (2, 'prod', 'ruoyi_group', '', 'SJ_cKqBTPzCsWA3VyuCfFoccmuIEGXjr5KT', 1, 1, 0, 1, 1,  now(), now());

CREATE TABLE `sj_notify_config`
(
    `id`                     bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id`           varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `group_name`             varchar(64)         NOT NULL COMMENT '组名称',
    `notify_name`            varchar(64)         NOT NULL DEFAULT '' COMMENT '通知名称',
    `system_task_type`       tinyint(4)          NOT NULL DEFAULT 3 COMMENT '任务类型 1. 重试任务 2. 重试回调 3、JOB任务 4、WORKFLOW任务',
    `notify_status`          tinyint(4)          NOT NULL DEFAULT 0 COMMENT '通知状态 0、未启用 1、启用',
    `recipient_ids`          varchar(128)        NOT NULL COMMENT '接收人id列表',
    `notify_threshold`       int(11)             NOT NULL DEFAULT 0 COMMENT '通知阈值',
    `notify_scene`           tinyint(4)          NOT NULL DEFAULT 0 COMMENT '通知场景',
    `rate_limiter_status`    tinyint(4)          NOT NULL DEFAULT 0 COMMENT '限流状态 0、未启用 1、启用',
    `rate_limiter_threshold` int(11)             NOT NULL DEFAULT 0 COMMENT '每秒限流阈值',
    `description`            varchar(256)        NOT NULL DEFAULT '' COMMENT '描述',
    `create_dt`              datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`              datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_namespace_id_group_name_scene_name` (`namespace_id`, `group_name`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='通知配置';

CREATE TABLE `sj_notify_recipient`
(
    `id`               bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id`     varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `recipient_name`   varchar(64)         NOT NULL COMMENT '接收人名称',
    `notify_type`      tinyint(4)          NOT NULL DEFAULT 0 COMMENT '通知类型 1、钉钉 2、邮件 3、企业微信 4 飞书 5 webhook',
    `notify_attribute` varchar(512)        NOT NULL COMMENT '配置属性',
    `description`      varchar(256)        NOT NULL DEFAULT '' COMMENT '描述',
    `create_dt`        datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`        datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_namespace_id` (`namespace_id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='告警通知接收人';

CREATE TABLE `sj_retry_dead_letter`
(
    `id`              bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id`    varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `group_name`      varchar(64)         NOT NULL COMMENT '组名称',
    `group_id`        bigint(20)          NOT NULL COMMENT '组Id',
    `scene_name`      varchar(64)         NOT NULL COMMENT '场景名称',
    `scene_id`        bigint(20)          NOT NULL COMMENT '场景ID',
    `idempotent_id`   varchar(64)         NOT NULL COMMENT '幂等id',
    `biz_no`          varchar(64)         NOT NULL DEFAULT '' COMMENT '业务编号',
    `executor_name`   varchar(512)        NOT NULL DEFAULT '' COMMENT '执行器名称',
    -- jackson 兼容历史数据 预计1.8.0默认改为fury
    `serializer_name` varchar(32)         NOT NULL DEFAULT 'jackson' COMMENT '执行方法参数序列化器名称',
    `args_str`        text                NOT NULL COMMENT '执行方法参数',
    `ext_attrs`       text                NOT NULL COMMENT '扩展字段',
    `create_dt`       datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_namespace_id_group_name_scene_name` (`namespace_id`, `group_name`, `scene_name`),
    KEY `idx_idempotent_id` (`idempotent_id`),
    KEY `idx_biz_no` (`biz_no`),
    KEY `idx_create_dt` (`create_dt`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='死信队列表';

CREATE TABLE `sj_retry`
(
    `id`              bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id`    varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `group_name`      varchar(64)         NOT NULL COMMENT '组名称',
    `group_id`        bigint(20)          NOT NULL COMMENT '组Id',
    `scene_name`      varchar(64)         NOT NULL COMMENT '场景名称',
    `scene_id`        bigint(20)          NOT NULL COMMENT '场景ID',
    `idempotent_id`   varchar(64)         NOT NULL COMMENT '幂等id',
    `biz_no`          varchar(64)         NOT NULL DEFAULT '' COMMENT '业务编号',
    `executor_name`   varchar(512)        NOT NULL DEFAULT '' COMMENT '执行器名称',
    `args_str`        text                NOT NULL COMMENT '执行方法参数',
    `ext_attrs`       text                NOT NULL COMMENT '扩展字段',
    -- jackson 兼容历史数据 预计1.8.0默认改为fury
    `serializer_name` varchar(32)         NOT NULL DEFAULT 'jackson' COMMENT '执行方法参数序列化器名称',
    `next_trigger_at` bigint(13)          NOT NULL COMMENT '下次触发时间',
    `retry_count`     int(11)             NOT NULL DEFAULT 0 COMMENT '重试次数',
    `retry_status`    tinyint(4)          NOT NULL DEFAULT 0 COMMENT '重试状态 0、重试中 1、成功 2、最大重试次数',
    `task_type`       tinyint(4)          NOT NULL DEFAULT 1 COMMENT '任务类型 1、重试数据 2、回调数据',
    `bucket_index`    int(11)             NOT NULL DEFAULT 0 COMMENT 'bucket',
    `parent_id`       bigint(20)          NOT NULL DEFAULT 0 COMMENT '父节点id',
    `deleted`         bigint(20)          NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_dt`       datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`       datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_biz_no` (`biz_no`),
    KEY `idx_idempotent_id` (`idempotent_id`),
    KEY `idx_retry_status_bucket_index` (`retry_status`, `bucket_index`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_create_dt` (`create_dt`),
    UNIQUE KEY `uk_scene_tasktype_idempotentid_deleted` (`scene_id`, `task_type`, `idempotent_id`, `deleted`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='重试信息表';

CREATE TABLE `sj_retry_task`
(
    `id`               bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id`     varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `group_name`       varchar(64)         NOT NULL COMMENT '组名称',
    `scene_name`       varchar(64)         NOT NULL COMMENT '场景名称',
    `retry_id`         bigint(20)          NOT NULL COMMENT '重试信息Id',
    `ext_attrs`        text                NOT NULL COMMENT '扩展字段',
    `task_status`      tinyint(4)          NOT NULL DEFAULT 1 COMMENT '重试状态',
    `task_type`        tinyint(4)          NOT NULL DEFAULT 1 COMMENT '任务类型 1、重试数据 2、回调数据',
    `operation_reason` tinyint(4)          NOT NULL DEFAULT 0 COMMENT '操作原因',
    `client_info`      varchar(128)        DEFAULT NULL COMMENT '客户端地址 clientId#ip:port',
    `create_dt`        datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`        datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_group_name_scene_name` (`namespace_id`, `group_name`, `scene_name`),
    KEY `task_status` (`task_status`),
    KEY `idx_create_dt` (`create_dt`),
    KEY `idx_retry_id` (`retry_id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='重试任务表';

CREATE TABLE `sj_retry_task_log_message`
(
    `id`            bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id`  varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `group_name`    varchar(64)         NOT NULL COMMENT '组名称',
    `retry_id`      bigint(20)          NOT NULL COMMENT '重试信息Id',
    `retry_task_id` bigint(20)          NOT NULL COMMENT '重试任务Id',
    `message`       longtext            NOT NULL COMMENT '异常信息',
    `log_num`       int(11)             NOT NULL DEFAULT 1 COMMENT '日志数量',
    `real_time`     bigint(13)          NOT NULL DEFAULT 0 COMMENT '上报时间',
    `create_dt`     datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_namespace_id_group_name_retry_task_id` (`namespace_id`, `group_name`, `retry_task_id`),
    KEY `idx_create_dt` (`create_dt`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='任务调度日志信息记录表';

CREATE TABLE `sj_retry_scene_config`
(
    `id`                  bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id`        varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `scene_name`          varchar(64)         NOT NULL COMMENT '场景名称',
    `group_name`          varchar(64)         NOT NULL COMMENT '组名称',
    `scene_status`        tinyint(4)          NOT NULL DEFAULT 0 COMMENT '组状态 0、未启用 1、启用',
    `max_retry_count`     int(11)             NOT NULL DEFAULT 5 COMMENT '最大重试次数',
    `back_off`            tinyint(4)          NOT NULL DEFAULT 1 COMMENT '1、默认等级 2、固定间隔时间 3、CRON 表达式',
    `trigger_interval`    varchar(16)         NOT NULL DEFAULT '' COMMENT '间隔时长',
    `notify_ids`          varchar(128)        NOT NULL DEFAULT '' COMMENT '通知告警场景配置id列表',
    `deadline_request`    bigint(20) unsigned NOT NULL DEFAULT 60000 COMMENT 'Deadline Request 调用链超时 单位毫秒',
    `executor_timeout`    int(11) unsigned    NOT NULL DEFAULT 5 COMMENT '任务执行超时时间，单位秒',
    `route_key`           tinyint(4)          NOT NULL DEFAULT 4 COMMENT '路由策略',
    `block_strategy`      tinyint(4)          NOT NULL DEFAULT 1 COMMENT '阻塞策略 1、丢弃 2、覆盖 3、并行',
    `cb_status`           tinyint(4)          NOT NULL DEFAULT 0 COMMENT '回调状态 0、不开启 1、开启',
    `cb_trigger_type`     tinyint(4)          NOT NULL DEFAULT 1 COMMENT '1、默认等级 2、固定间隔时间 3、CRON 表达式',
    `cb_max_count`        int(11)             NOT NULL DEFAULT 16 COMMENT '回调的最大执行次数',
    `cb_trigger_interval` varchar(16)         NOT NULL DEFAULT '' COMMENT '回调的最大执行次数',
    `owner_id`            bigint(20)          NULL     DEFAULT NULL COMMENT '负责人id',
    `labels`              varchar(512)        NULL     DEFAULT '' COMMENT '标签',
    `description`         varchar(256)        NOT NULL DEFAULT '' COMMENT '描述',
    `create_dt`           datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`           datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_namespace_id_group_name_scene_name` (`namespace_id`, `group_name`, `scene_name`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='场景配置';

CREATE TABLE `sj_server_node`
(
    `id`           bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id` varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `group_name`   varchar(64)         NOT NULL COMMENT '组名称',
    `host_id`      varchar(64)         NOT NULL COMMENT '主机id',
    `host_ip`      varchar(64)         NOT NULL COMMENT '机器ip',
    `host_port`    int(16)             NOT NULL COMMENT '机器端口',
    `expire_at`    datetime            NOT NULL COMMENT '过期时间',
    `node_type`    tinyint(4)          NOT NULL COMMENT '节点类型 1、客户端 2、是服务端',
    `ext_attrs`    varchar(256)        NULL     DEFAULT '' COMMENT '扩展字段',
    `labels`       varchar(512)        NULL     DEFAULT '' COMMENT '标签',
    `create_dt`    datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`    datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_namespace_id_group_name` (`namespace_id`, `group_name`),
    KEY `idx_expire_at_node_type` (`expire_at`, `node_type`),
    UNIQUE KEY `uk_host_id_host_ip` (`host_id`, `host_ip`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='服务器节点';

CREATE TABLE `sj_distributed_lock`
(
    `name`       varchar(64)         NOT NULL COMMENT '锁名称',
    `lock_until` timestamp(3)        NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '锁定时长',
    `locked_at`  timestamp(3)        NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '锁定时间',
    `locked_by`  varchar(255)        NOT NULL COMMENT '锁定者',
    `create_dt`  datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`  datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`name`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='锁定表';

CREATE TABLE `sj_system_user`
(
    `id`        bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`  varchar(64)         NOT NULL COMMENT '账号',
    `password`  varchar(128)        NOT NULL COMMENT '密码',
    `role`      tinyint(4)          NOT NULL DEFAULT 0 COMMENT '角色：1-普通用户、2-管理员',
    `create_dt` datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt` datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='系统用户表';

-- pwd: admin
INSERT INTO `sj_system_user` (username, password, role)
VALUES ('admin', '465c194afb65670f38322df087f0a9bb225cc257e43eb4ac5a0c98ef5b3173ac', 2);

CREATE TABLE `sj_system_user_permission`
(
    `id`             bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `group_name`     varchar(64)         NOT NULL COMMENT '组名称',
    `namespace_id`   varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `system_user_id` bigint(20)          NOT NULL COMMENT '系统用户id',
    `create_dt`      datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`      datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_namespace_id_group_name_system_user_id` (`namespace_id`, `group_name`, `system_user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='系统用户权限表';

-- 分布式调度DDL
CREATE TABLE `sj_job`
(
    `id`               bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id`     varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `biz_id`           varchar(64)         NOT NULL COMMENT '业务ID',
    `group_name`       varchar(64)         NOT NULL COMMENT '组名称',
    `job_name`         varchar(64)         NOT NULL COMMENT '名称',
    `args_str`         text                         DEFAULT NULL COMMENT '执行方法参数',
    `args_type`        tinyint(4)          NOT NULL DEFAULT 1 COMMENT '参数类型 ',
    `next_trigger_at`  bigint(13)          NOT NULL COMMENT '下次触发时间',
    `job_status`       tinyint(4)          NOT NULL DEFAULT 1 COMMENT '任务状态 0、关闭、1、开启',
    `task_type`        tinyint(4)          NOT NULL DEFAULT 1 COMMENT '任务类型 1、集群 2、广播 3、切片',
    `route_key`        tinyint(4)          NOT NULL DEFAULT 4 COMMENT '路由策略',
    `executor_type`    tinyint(4)          NOT NULL DEFAULT 1 COMMENT '执行器类型',
    `executor_info`    varchar(255)                 DEFAULT NULL COMMENT '执行器名称',
    `trigger_type`     tinyint(4)          NOT NULL COMMENT '触发类型 1.CRON 表达式 2. 固定时间',
    `trigger_interval` varchar(255)        NOT NULL COMMENT '间隔时长',
    `block_strategy`   tinyint(4)          NOT NULL DEFAULT 1 COMMENT '阻塞策略 1、丢弃 2、覆盖 3、并行 4、恢复',
    `executor_timeout` int(11)             NOT NULL DEFAULT 0 COMMENT '任务执行超时时间，单位秒',
    `max_retry_times`  int(11)             NOT NULL DEFAULT 0 COMMENT '最大重试次数',
    `parallel_num`     int(11)             NOT NULL DEFAULT 1 COMMENT '并行数',
    `retry_interval`   int(11)             NOT NULL DEFAULT 0 COMMENT '重试间隔(s)',
    `bucket_index`     int(11)             NOT NULL DEFAULT 0 COMMENT 'bucket',
    `resident`         tinyint(4)          NOT NULL DEFAULT 0 COMMENT '是否是常驻任务',
    `notify_ids`       varchar(128)        NOT NULL DEFAULT '' COMMENT '通知告警场景配置id列表',
    `owner_id`         bigint(20)          NULL     DEFAULT NULL COMMENT '负责人id',
    `labels`           varchar(512)        NULL     DEFAULT '' COMMENT '标签',
    `description`      varchar(256)        NOT NULL DEFAULT '' COMMENT '描述',
    `ext_attrs`        varchar(256)        NULL     DEFAULT '' COMMENT '扩展字段',
    `deleted`          tinyint(4)          NOT NULL DEFAULT 0 COMMENT '逻辑删除 1、删除',
    `create_dt`        datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`        datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_namespace_id_group_name` (`namespace_id`, `group_name`),
    KEY `idx_job_status_bucket_index` (`job_status`, `bucket_index`),
    KEY `idx_create_dt` (`create_dt`),
    UNIQUE KEY `uk_sj_job_01` (`namespace_id`, `biz_id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='任务信息';

-- [基础数据库] 演示任务数据仅在 全量数据库(full/) 中, 此处不导入

CREATE TABLE `sj_job_log_message`
(
    `id`            bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id`  varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `group_name`    varchar(64)         NOT NULL COMMENT '组名称',
    `job_id`        bigint(20)          NOT NULL COMMENT '任务信息id',
    `task_batch_id` bigint(20)          NOT NULL COMMENT '任务批次id',
    `task_id`       bigint(20)          NOT NULL COMMENT '调度任务id',
    `message`       longtext            NOT NULL COMMENT '调度信息',
    `log_num`       int(11)             NOT NULL DEFAULT 1 COMMENT '日志数量',
    `real_time`     bigint(13)          NOT NULL DEFAULT 0 COMMENT '上报时间',
    `ext_attrs`     varchar(256)        NULL     DEFAULT '' COMMENT '扩展字段',
    `create_dt`     datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_task_batch_id_task_id` (`task_batch_id`, `task_id`),
    KEY `idx_create_dt` (`create_dt`),
    KEY `idx_namespace_id_group_name` (`namespace_id`, `group_name`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='调度日志';

CREATE TABLE `sj_job_task`
(
    `id`             bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id`   varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `group_name`     varchar(64)         NOT NULL COMMENT '组名称',
    `job_id`         bigint(20)          NOT NULL COMMENT '任务信息id',
    `task_batch_id`  bigint(20)          NOT NULL COMMENT '调度任务id',
    `parent_id`      bigint(20)          NOT NULL DEFAULT 0 COMMENT '父执行器id',
    `task_status`    tinyint             NOT NULL DEFAULT 0 COMMENT '执行的状态 0、失败 1、成功',
    `retry_count`    int(11)             NOT NULL DEFAULT 0 COMMENT '重试次数',
    `mr_stage`       tinyint                      DEFAULT NULL COMMENT '动态分片所处阶段 1:map 2:reduce 3:mergeReduce',
    `leaf`           tinyint             NOT NULL DEFAULT '1' COMMENT '叶子节点',
    `task_name`      varchar(255)        NOT NULL DEFAULT '' COMMENT '任务名称',
    `client_info`    varchar(128)                 DEFAULT NULL COMMENT '客户端地址 clientId#ip:port',
    `wf_context`     text                         DEFAULT NULL COMMENT '工作流全局上下文',
    `result_message` text                NOT NULL COMMENT '执行结果',
    `args_str`       text                         DEFAULT NULL COMMENT '执行方法参数',
    `args_type`      tinyint             NOT NULL DEFAULT 1 COMMENT '参数类型 ',
    `ext_attrs`      varchar(256)        NULL     DEFAULT '' COMMENT '扩展字段',
    `create_dt`      datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`      datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_task_batch_id_task_status` (`task_batch_id`, `task_status`),
    KEY `idx_create_dt` (`create_dt`),
    KEY `idx_namespace_id_group_name` (`namespace_id`, `group_name`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='任务实例';

CREATE TABLE `sj_job_task_batch`
(
    `id`                      bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id`            varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `group_name`              varchar(64)         NOT NULL COMMENT '组名称',
    `job_id`                  bigint(20)          NOT NULL COMMENT '任务id',
    `workflow_node_id`        bigint(20)          NOT NULL DEFAULT 0 COMMENT '工作流节点id',
    `parent_workflow_node_id` bigint(20)          NOT NULL DEFAULT 0 COMMENT '工作流任务父批次id',
    `workflow_task_batch_id`  bigint(20)          NOT NULL DEFAULT 0 COMMENT '工作流任务批次id',
    `task_batch_status`       tinyint(4)          NOT NULL DEFAULT 0 COMMENT '任务批次状态 0、失败 1、成功',
    `operation_reason`        tinyint(4)          NOT NULL DEFAULT 0 COMMENT '操作原因',
    `execution_at`            bigint(13)          NOT NULL DEFAULT 0 COMMENT '任务执行时间',
    `system_task_type`        tinyint(4)          NOT NULL DEFAULT 3 COMMENT '任务类型 3、JOB任务 4、WORKFLOW任务',
    `parent_id`               varchar(64)         NOT NULL DEFAULT '' COMMENT '父节点',
    `ext_attrs`               varchar(256)        NULL     DEFAULT '' COMMENT '扩展字段',
    `deleted`                 tinyint(4)          NOT NULL DEFAULT 0 COMMENT '逻辑删除 1、删除',
    `create_dt`               datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`               datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_job_id_task_batch_status` (`job_id`, `task_batch_status`),
    KEY `idx_create_dt` (`create_dt`),
    KEY `idx_namespace_id_group_name` (`namespace_id`, `group_name`),
    KEY `idx_workflow_task_batch_id_workflow_node_id` (`workflow_task_batch_id`, `workflow_node_id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='任务批次';

CREATE TABLE `sj_job_summary`
(
    `id`               bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id`     VARCHAR(64)     NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `group_name`       VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '组名称',
    `business_id`      bigint          NOT NULL COMMENT '业务id (job_id或workflow_id)',
    `system_task_type` tinyint(4)      NOT NULL DEFAULT 3 COMMENT '任务类型 3、JOB任务 4、WORKFLOW任务',
    `trigger_at`       datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '统计时间',
    `success_num`      int             NOT NULL DEFAULT 0 COMMENT '执行成功-日志数量',
    `fail_num`         int             NOT NULL DEFAULT 0 COMMENT '执行失败-日志数量',
    `fail_reason`      varchar(512)    NOT NULL DEFAULT '' COMMENT '失败原因',
    `stop_num`         int             NOT NULL DEFAULT 0 COMMENT '执行失败-日志数量',
    `stop_reason`      varchar(512)    NOT NULL DEFAULT '' COMMENT '失败原因',
    `cancel_num`       int             NOT NULL DEFAULT 0 COMMENT '执行失败-日志数量',
    `cancel_reason`    varchar(512)    NOT NULL DEFAULT '' COMMENT '失败原因',
    `create_dt`        datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`        datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_namespace_id_group_name_business_id` (`namespace_id`, `group_name`, business_id),
    UNIQUE KEY `uk_trigger_at_system_task_type_business_id` (`trigger_at`, `system_task_type`, `business_id`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4 COMMENT ='DashBoard_Job';

CREATE TABLE `sj_retry_summary`
(
    `id`            bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id`  VARCHAR(64)     NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `group_name`    VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '组名称',
    `scene_name`    VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '场景名称',
    `trigger_at`    datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '统计时间',
    `running_num`   int             NOT NULL DEFAULT 0 COMMENT '重试中-日志数量',
    `finish_num`    int             NOT NULL DEFAULT 0 COMMENT '重试完成-日志数量',
    `max_count_num` int             NOT NULL DEFAULT 0 COMMENT '重试到达最大次数-日志数量',
    `suspend_num`   int             NOT NULL DEFAULT 0 COMMENT '暂停重试-日志数量',
    `create_dt`     datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`     datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_trigger_at` (`trigger_at`),
    UNIQUE KEY `uk_scene_name_trigger_at` (`namespace_id`, `group_name`, `scene_name`, `trigger_at`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4 COMMENT ='DashBoard_Retry';

CREATE TABLE `sj_workflow`
(
    `id`               bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `workflow_name`    varchar(64)         NOT NULL COMMENT '工作流名称',
    `namespace_id`     varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `biz_id`           varchar(64)         NOT NULL COMMENT '业务ID',
    `group_name`       varchar(64)         NOT NULL COMMENT '组名称',
    `workflow_status`  tinyint(4)          NOT NULL DEFAULT 1 COMMENT '工作流状态 0、关闭、1、开启',
    `trigger_type`     tinyint(4)          NOT NULL COMMENT '触发类型 1.CRON 表达式 2. 固定时间',
    `trigger_interval` varchar(255)        NOT NULL COMMENT '间隔时长',
    `next_trigger_at`  bigint              NOT NULL COMMENT '下次触发时间',
    `block_strategy`   tinyint(4)          NOT NULL DEFAULT 1 COMMENT '阻塞策略 1、丢弃 2、覆盖 3、并行',
    `executor_timeout` int(11)             NOT NULL DEFAULT 0 COMMENT '任务执行超时时间，单位秒',
    `description`      varchar(256)        NOT NULL DEFAULT '' COMMENT '描述',
    `flow_info`        text                         DEFAULT NULL COMMENT '流程信息',
    `wf_context`       text                         DEFAULT NULL COMMENT '上下文',
    `notify_ids`       varchar(128)        NOT NULL DEFAULT '' COMMENT '通知告警场景配置id列表',
    `bucket_index`     int(11)             NOT NULL DEFAULT 0 COMMENT 'bucket',
    `version`          int(11)             NOT NULL COMMENT '版本号',
    `owner_id`         bigint(20)          NULL     DEFAULT NULL COMMENT '负责人id',
    `ext_attrs`        varchar(256)        NULL     DEFAULT '' COMMENT '扩展字段',
    `deleted`          tinyint(4)          NOT NULL DEFAULT 0 COMMENT '逻辑删除 1、删除',
    `create_dt`        datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`        datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_create_dt` (`create_dt`),
    KEY `idx_namespace_id_group_name` (`namespace_id`, `group_name`),
    UNIQUE KEY `uk_sj_workflow_01` (`namespace_id`, `biz_id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='工作流';

CREATE TABLE `sj_workflow_node`
(
    `id`                   bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id`         varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `node_name`            varchar(64)         NOT NULL COMMENT '节点名称',
    `group_name`           varchar(64)         NOT NULL COMMENT '组名称',
    `job_id`               bigint(20)          NOT NULL COMMENT '任务信息id',
    `workflow_id`          bigint(20)          NOT NULL COMMENT '工作流ID',
    `node_type`            tinyint(4)          NOT NULL DEFAULT 1 COMMENT '1、任务节点 2、条件节点',
    `expression_type`      tinyint(4)          NOT NULL DEFAULT 0 COMMENT '1、SpEl、2、Aviator 3、QL',
    `fail_strategy`        tinyint(4)          NOT NULL DEFAULT 1 COMMENT '失败策略 1、跳过 2、阻塞',
    `workflow_node_status` tinyint(4)          NOT NULL DEFAULT 1 COMMENT '工作流节点状态 0、关闭、1、开启',
    `priority_level`       int(11)             NOT NULL DEFAULT 1 COMMENT '优先级',
    `node_info`            text                         DEFAULT NULL COMMENT '节点信息 ',
    `version`              int(11)             NOT NULL COMMENT '版本号',
    `ext_attrs`            varchar(256)        NULL     DEFAULT '' COMMENT '扩展字段',
    `deleted`              tinyint(4)          NOT NULL DEFAULT 0 COMMENT '逻辑删除 1、删除',
    `create_dt`            datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`            datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_create_dt` (`create_dt`),
    KEY `idx_namespace_id_group_name` (`namespace_id`, `group_name`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='工作流节点';

CREATE TABLE `sj_workflow_task_batch`
(
    `id`                bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id`      varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `group_name`        varchar(64)         NOT NULL COMMENT '组名称',
    `workflow_id`       bigint(20)          NOT NULL COMMENT '工作流任务id',
    `task_batch_status` tinyint(4)          NOT NULL DEFAULT 0 COMMENT '任务批次状态 0、失败 1、成功',
    `operation_reason`  tinyint(4)          NOT NULL DEFAULT 0 COMMENT '操作原因',
    `flow_info`         text                         DEFAULT NULL COMMENT '流程信息',
    `wf_context`        text                         DEFAULT NULL COMMENT '全局上下文',
    `execution_at`      bigint(13)          NOT NULL DEFAULT 0 COMMENT '任务执行时间',
    `ext_attrs`         varchar(256)        NULL     DEFAULT '' COMMENT '扩展字段',
    `version`           int(11)             NOT NULL DEFAULT 1 COMMENT '版本号',
    `deleted`           tinyint(4)          NOT NULL DEFAULT 0 COMMENT '逻辑删除 1、删除',
    `create_dt`         datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`         datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_job_id_task_batch_status` (`workflow_id`, `task_batch_status`),
    KEY `idx_create_dt` (`create_dt`),
    KEY `idx_namespace_id_group_name` (`namespace_id`, `group_name`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='工作流批次';

CREATE TABLE `sj_job_executor`
(
    `id`            bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace_id`  varchar(64)         NOT NULL DEFAULT '764d604ec6fc45f68cd92514c40e9e1a' COMMENT '命名空间id',
    `group_name`    varchar(64)         NOT NULL COMMENT '组名称',
    `executor_info` varchar(256)        NOT NULL COMMENT '任务执行器名称',
    `executor_type` varchar(3)          NOT NULL COMMENT '1:java 2:python 3:go',
    `create_dt`     datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_dt`     datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_namespace_id_group_name` (`namespace_id`, `group_name`),
    KEY `idx_create_dt` (`create_dt`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 0
  DEFAULT CHARSET = utf8mb4 COMMENT ='任务执行器信息';

-- ============================================================
-- 定制菜单与授权（两库共用）
-- ============================================================

-- ----------------------------
-- 闪留学运营管理端 - 定制菜单（基于 RuoYi-Vue-Plus 5.6.2 表结构）
-- 已并入 base/ 与 full/ 主脚本末尾, 无需单独导入
-- ----------------------------

-- 1. 工作台首页（路径 /home，组件 dashboard/workspace/index，排在最前）
insert into sys_menu values('7', '工作台', '0', '-1', 'home', 'dashboard/workspace/index', '', 1, 0, 'C', '0', '0', '', 'dashboard', 103, 1, sysdate(), null, null, '工作台首页');

-- 2. 移除已废弃的隐藏路由菜单：
--    130 分配用户（改为角色管理页内弹窗，见 views/system/role/index.vue）
--    131 分配角色（改为用户管理页内弹窗，见 views/system/user/index.vue）
--    132 字典数据（字典数据在字典管理弹窗内维护，无独立页面）
delete from sys_role_menu where menu_id in (130, 131, 132);
delete from sys_menu where menu_id in (130, 131, 132);

-- 3. 缓存列表隐藏路由（缓存监控页「缓存列表」按钮跳转 /monitor/cacheList）
insert into sys_menu
select '114', '缓存列表', '2', '4', 'cacheList', 'monitor/cache/list', '', '1', '0', 'C', '0', '0', 'monitor:cache:list', 'redis-list', 103, 1, sysdate(), null, null, '缓存列表菜单'
from dual where not exists (select 1 from sys_menu where menu_id = 114);
insert ignore into sys_role_menu select role_id, 114 from sys_role_menu where menu_id = 113;

-- 4. 测试菜单扩展(多复杂度场景演示)
update sys_menu set icon = 'test-flask' where menu_id = 5;
update sys_menu set icon = 'test-table', order_num = 1 where menu_id = 1500;
update sys_menu set icon = 'test-tree', order_num = 2 where menu_id = 1506;

-- 测试搜索(多查询条件场景)
insert ignore into sys_menu values ('1520', '测试搜索', '5', '3', 'search', 'demo/search/index', '', 1, 0, 'C', '0', '0', 'demo:search:list', 'test-search', 103, 1, sysdate(), null, null, '多查询条件测试页');
insert ignore into sys_menu values ('1521', '测试搜索查询', '1520', '1', '#', '', '', 1, 0, 'F', '0', '0', 'demo:search:query', '#', 103, 1, sysdate(), null, null, '');
insert ignore into sys_menu values ('1522', '测试搜索新增', '1520', '2', '#', '', '', 1, 0, 'F', '0', '0', 'demo:search:add', '#', 103, 1, sysdate(), null, null, '');
insert ignore into sys_menu values ('1523', '测试搜索修改', '1520', '3', '#', '', '', 1, 0, 'F', '0', '0', 'demo:search:edit', '#', 103, 1, sysdate(), null, null, '');
insert ignore into sys_menu values ('1524', '测试搜索删除', '1520', '4', '#', '', '', 1, 0, 'F', '0', '0', 'demo:search:remove', '#', 103, 1, sysdate(), null, null, '');

-- 测试主从(主子表 + 抽屉/弹窗嵌套子表)
insert ignore into sys_menu values ('1525', '测试主从', '5', '4', 'order', 'demo/order/index', '', 1, 0, 'C', '0', '0', 'demo:order:list', 'test-order', 103, 1, sysdate(), null, null, '主子表复杂测试页');
insert ignore into sys_menu values ('1526', '测试主从查询', '1525', '1', '#', '', '', 1, 0, 'F', '0', '0', 'demo:order:query', '#', 103, 1, sysdate(), null, null, '');
insert ignore into sys_menu values ('1527', '测试主从新增', '1525', '2', '#', '', '', 1, 0, 'F', '0', '0', 'demo:order:add', '#', 103, 1, sysdate(), null, null, '');
insert ignore into sys_menu values ('1528', '测试主从修改', '1525', '3', '#', '', '', 1, 0, 'F', '0', '0', 'demo:order:edit', '#', 103, 1, sysdate(), null, null, '');
insert ignore into sys_menu values ('1529', '测试主从删除', '1525', '4', '#', '', '', 1, 0, 'F', '0', '0', 'demo:order:remove', '#', 103, 1, sysdate(), null, null, '');

-- 测试复杂表单(独立详情页,33 字段 4 列布局)
insert ignore into sys_menu values ('1530', '测试复杂表单', '5', '5', 'form', 'demo/form/index', '', 1, 0, 'C', '0', '0', 'demo:contract:list', 'test-form', 103, 1, sysdate(), null, null, '复杂表单列表页');
insert ignore into sys_menu values ('1531', '合同查询', '1530', '1', '#', '', '', 1, 0, 'F', '0', '0', 'demo:contract:query', '#', 103, 1, sysdate(), null, null, '');
insert ignore into sys_menu values ('1532', '合同新增', '1530', '2', '#', '', '', 1, 0, 'F', '0', '0', 'demo:contract:add', '#', 103, 1, sysdate(), null, null, '');
insert ignore into sys_menu values ('1533', '合同修改', '1530', '3', '#', '', '', 1, 0, 'F', '0', '0', 'demo:contract:edit', '#', 103, 1, sysdate(), null, null, '');
insert ignore into sys_menu values ('1534', '合同删除', '1530', '4', '#', '', '', 1, 0, 'F', '0', '0', 'demo:contract:remove', '#', 103, 1, sysdate(), null, null, '');
insert ignore into sys_menu values ('1535', '复杂表单详情', '5', '6', 'form-detail', 'demo/form/detail', '', 1, 0, 'C', '1', '0', 'demo:contract:query', '#', 103, 1, sysdate(), null, null, 'URL 可访问的独立详情页');

-- 测试交互(弹窗分档/抽屉/反馈等纯前端场景)
insert ignore into sys_menu values ('1536', '测试交互', '5', '7', 'interaction', 'demo/interaction/index', '', 1, 0, 'C', '0', '0', '', 'test-interaction', 103, 1, sysdate(), null, null, '交互容器场景演示页');

-- 授权给内置角色(3 项目经理 / 4 开发者)
insert ignore into sys_role_menu (role_id, menu_id)
select r.role_id, m.menu_id
from sys_role r
         join sys_menu m on m.menu_id in (5, 1520, 1521, 1522, 1523, 1524, 1525, 1526, 1527, 1528, 1529, 1530, 1531, 1532, 1533, 1534, 1535, 1536)
where r.role_id in (3, 4);

-- 已配置测试菜单的租户套餐同步追加
update sys_tenant_package
set menu_ids = concat(menu_ids, ',1520,1521,1522,1523,1524,1525,1526,1527,1528,1529,1530,1531,1532,1533,1534,1535,1536')
where find_in_set('5', menu_ids)
  and not find_in_set('1520', menu_ids);
-- ============================================================
-- Flowable 流程菜单与迁移（两库共用）
-- ============================================================

-- ----------------------------
-- Flowable 工作流重建脚本(替换 warm-flow)
-- 顺序: 新增 Flowable 菜单 → 迁移旧菜单授权/租户套餐 → 删除 warm-flow 菜单与表
-- ACT_* 表由 Flowable 启动时自动创建(database-schema-update: true)
-- ----------------------------

-- ----------------------------
-- Flowable 菜单
-- ----------------------------
insert into sys_menu values ('2001', '流程管理', '0', '6', 'flow', '', '', '1', '0', 'M', '0', '0', '', 'workflow', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2002', '流程模型', '2001', '1', 'model', 'flowable/model/index', '', '1', '0', 'C', '0', '0', 'flow:model:list', 'model', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2003', '模型查询', '2002', '1', '#', '', '', '1', '0', 'F', '0', '0', 'flow:model:query', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2004', '模型新增', '2002', '2', '#', '', '', '1', '0', 'F', '0', '0', 'flow:model:add', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2005', '模型修改', '2002', '3', '#', '', '', '1', '0', 'F', '0', '0', 'flow:model:edit', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2006', '模型部署', '2002', '4', '#', '', '', '1', '0', 'F', '0', '0', 'flow:model:deploy', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2007', '模型删除', '2002', '5', '#', '', '', '1', '0', 'F', '0', '0', 'flow:model:remove', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2008', '流程定义', '2001', '2', 'definition', 'flowable/definition/index', '', '1', '0', 'C', '0', '0', 'flow:definition:list', 'process-definition', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2009', '定义查询', '2008', '1', '#', '', '', '1', '0', 'F', '0', '0', 'flow:definition:query', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2010', '挂起激活', '2008', '2', '#', '', '', '1', '0', 'F', '0', '0', 'flow:definition:edit', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2011', '定义删除', '2008', '3', '#', '', '', '1', '0', 'F', '0', '0', 'flow:definition:remove', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2012', '流程实例', '2001', '3', 'instance', 'flowable/instance/index', '', '1', '0', 'C', '0', '0', 'flow:instance:list', 'instance', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2013', '实例查询', '2012', '1', '#', '', '', '1', '0', 'F', '0', '0', 'flow:instance:query', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2014', '发起流程', '2012', '2', '#', '', '', '1', '0', 'F', '0', '0', 'flow:instance:start', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2015', '终止实例', '2012', '3', '#', '', '', '1', '0', 'F', '0', '0', 'flow:instance:remove', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2018', '流程设计器', '2001', '4', 'designer', 'flowable/designer/index', '', '1', '1', 'C', '1', '0', 'flow:model:edit', '#', 103, 1, sysdate(), NULL, NULL, '/flow/model');
insert into sys_menu values ('2022', '我的流程', '0', '7', 'myflow', '', '', '1', '0', 'M', '0', '0', '', 'my-task', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2016', '待办任务', '2022', '1', 'task-todo', 'flowable/task/todo', '', '1', '0', 'C', '0', '0', 'flow:task:todo', 'waiting', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2017', '已办任务', '2022', '2', 'task-done', 'flowable/task/done', '', '1', '0', 'C', '0', '0', 'flow:task:done', 'finish', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2023', '已发任务', '2022', '3', 'task-my', 'flowable/task/my', '', '1', '0', 'C', '0', '0', 'flow:instance:list', 'send', 103, 1, sysdate(), NULL, NULL, '');

-- 旧工作流菜单的授权角色/租户套餐, 迁移到新菜单(须在删除旧菜单前执行)
insert into sys_role_menu (role_id, menu_id)
select distinct rm.role_id, m.menu_id
from sys_role_menu rm
         join sys_menu m on m.menu_id between 2001 and 2023
where rm.menu_id = 11616;

update sys_tenant_package
set menu_ids = concat(menu_ids, ',2001,2002,2003,2004,2005,2006,2007,2008,2009,2010,2011,2012,2013,2014,2015,2016,2017,2018,2022,2023')
where find_in_set('11616', menu_ids);

-- 删除 warm-flow 菜单与授权(含隐藏的角色分配用户详情页 130)
delete from sys_role_menu where menu_id between 11616 and 11701 or menu_id in (11801, 130);
delete from sys_menu where menu_id between 11616 and 11701 or menu_id in (11801, 130);

-- 删除 warm-flow 业务表
drop table if exists flow_definition;
drop table if exists flow_node;
drop table if exists flow_skip;
drop table if exists flow_instance;
drop table if exists flow_task;
drop table if exists flow_his_task;
drop table if exists flow_user;
drop table if exists flow_category;
drop table if exists flow_spel;
drop table if exists flow_instance_biz_ext;
drop table if exists test_leave;
-- ============================================================
-- 采购审批业务（多租户标准流程范式：业务表 + Flowable 审批链）
-- ============================================================

-- ----------------------------
-- 采购申请(业务单据驱动审批流程演示)
-- ----------------------------
drop table if exists biz_purchase_request;
create table biz_purchase_request (
  id                   bigint(20)      not null auto_increment    comment '主键',
  tenant_id            varchar(20)     default '000000'          comment '租户编号',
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
  create_dept          bigint(20)      default null               comment '创建部门',
  create_by            bigint(20)      default null               comment '创建者',
  create_time          datetime                                   comment '创建时间',
  update_by            bigint(20)      default null               comment '更新者',
  update_time          datetime                                   comment '更新时间',
  remark               varchar(500)    default null               comment '备注',
  primary key (id),
  unique key uk_biz_purchase_request_no (tenant_id, request_no),
  key idx_biz_purchase_process (process_instance_id)
) engine=innodb auto_increment=1 comment = '采购申请';

-- ----------------------------
-- 流程抄送(任务级抄送记录,一人一条)
-- ----------------------------
drop table if exists flow_cc;
create table flow_cc (
  id            bigint(20)      not null auto_increment    comment '主键',
  tenant_id     varchar(20)     default '000000'          comment '租户编号',
  instance_id   varchar(64)     not null                   comment '流程实例ID',
  process_name  varchar(128)    default null               comment '流程名称(发送时快照)',
  business_key  varchar(64)     default null               comment '业务单号(发送时快照)',
  task_id       varchar(64)     default null               comment '来源任务ID',
  node_name     varchar(128)    default null               comment '抄送节点名称',
  sender        varchar(64)     not null                   comment '发送人用户ID',
  receiver      varchar(64)     not null                   comment '接收人用户ID',
  content       varchar(500)    default null               comment '抄送说明',
  read_flag     char(1)         default '0'                comment '已读标志(0未读 1已读)',
  read_time     datetime        default null               comment '阅读时间',
  create_time   datetime        default null               comment '抄送时间',
  primary key (id),
  key idx_flow_cc_receiver (tenant_id, receiver, read_flag),
  key idx_flow_cc_instance (instance_id)
) engine=innodb auto_increment=1 comment = '流程抄送';

-- ----------------------------
-- 流程通知(催办消息,一人一条)
-- ----------------------------
drop table if exists flow_notify;
create table flow_notify (
  id            bigint(20)      not null auto_increment    comment '主键',
  tenant_id     varchar(20)     default '000000'          comment '租户编号',
  instance_id   varchar(64)     not null                   comment '流程实例ID',
  process_name  varchar(128)    default null               comment '流程名称(发送时快照)',
  business_key  varchar(64)     default null               comment '业务单号(发送时快照)',
  node_name     varchar(128)    default null               comment '节点名称(多节点逗号分隔)',
  sender        varchar(64)     not null                   comment '发送人(催办人)用户ID',
  receiver      varchar(64)     not null                   comment '接收人用户ID',
  content       varchar(500)    default null               comment '通知内容',
  read_flag     char(1)         default '0'                comment '已读标志(0未读 1已读)',
  read_time     datetime        default null               comment '阅读时间',
  create_time   datetime        default null               comment '发送时间',
  primary key (id),
  key idx_flow_notify_receiver (tenant_id, receiver, read_flag),
  key idx_flow_notify_instance (instance_id)
) engine=innodb auto_increment=1 comment = '流程通知(催办)';

-- ----------------------------
-- 流程审批附件(任务级上传,实例级共享,本地磁盘存储)
-- ----------------------------
drop table if exists flow_attachment;
create table flow_attachment (
  id            bigint(20)      not null auto_increment    comment '主键',
  tenant_id     varchar(20)     default '000000'          comment '租户编号',
  instance_id   varchar(64)     not null                   comment '流程实例ID',
  task_id       varchar(64)     default null               comment '来源任务ID',
  process_name  varchar(128)    default null               comment '流程名称(上传时快照)',
  business_key  varchar(64)     default null               comment '业务单号(上传时快照)',
  node_name     varchar(128)    default null               comment '节点名称',
  file_name     varchar(255)    not null                   comment '原始文件名',
  file_path     varchar(500)    not null                   comment '存储相对路径',
  file_size     bigint(20)      default 0                  comment '文件大小(字节)',
  content_type  varchar(128)    default null               comment '文件类型(MIME)',
  uploader      varchar(64)     not null                   comment '上传人用户ID',
  create_time   datetime        default null               comment '上传时间',
  primary key (id),
  key idx_flow_attachment_instance (instance_id)
) engine=innodb auto_increment=1 comment = '流程审批附件';

-- ----------------------------
-- 采购业务角色(多租户采购审批矩阵: 部门经理/财务/法务/总经理/采购/总裁)
-- ----------------------------
insert into sys_role values(5, '000000', '部门经理', 'dept_manager',    5, 1, 1, 1, '0', '0', 103, 1, sysdate(), null, null, '部门审批负责人', null, 0);
insert into sys_role values(6, '000000', '财务专员', 'finance_clerk',   6, 1, 1, 1, '0', '0', 103, 1, sysdate(), null, null, '财务备案与财务会签', null, 0);
insert into sys_role values(7, '000000', '财务经理', 'finance_manager', 7, 1, 1, 1, '0', '0', 103, 1, sysdate(), null, null, '财务审批负责人', null, 0);
insert into sys_role values(8, '000000', '法务',     'legal',           8, 1, 1, 1, '0', '0', 103, 1, sysdate(), null, null, '法务合规审查', null, 0);
insert into sys_role values(9, '000000', '总经理',   'gm',              9, 1, 1, 1, '0', '0', 103, 1, sysdate(), null, null, '经营审批负责人', null, 0);
insert into sys_role values(10, '000000', '采购专员', 'buyer',          10, 1, 1, 1, '0', '0', 103, 1, sysdate(), null, null, '采购申请发起与采购执行', null, 0);
insert into sys_role values(11, '000000', '总裁',    'ceo',            11, 1, 1, 1, '0', '0', 103, 1, sysdate(), null, null, '终审负责人', null, 0);

-- ----------------------------
-- 采购演示账号(统一密码 admin123)
-- ----------------------------
insert into sys_user (user_id, tenant_id, dept_id, user_name, nick_name, user_type, email, phonenumber, sex, avatar, password, status, del_flag, login_ip, login_date, create_dept, create_by, create_time, update_by, update_time, remark) values(2, '000000', 100, 'cook',    '库克',      'sys_user', 'cook@turingfactory.com',    '13853103311', '0', null, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 103, 1, sysdate(), null, null, null);
insert into sys_user (user_id, tenant_id, dept_id, user_name, nick_name, user_type, email, phonenumber, sex, avatar, password, status, del_flag, login_ip, login_date, create_dept, create_by, create_time, update_by, update_time, remark) values(5, '000000', 106, 'buffett', '巴菲特',    'sys_user', 'buffett@turingfactory.com', '13953105522', '0', null, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 103, 1, sysdate(), null, null, null);
insert into sys_user (user_id, tenant_id, dept_id, user_name, nick_name, user_type, email, phonenumber, sex, avatar, password, status, del_flag, login_ip, login_date, create_dept, create_by, create_time, update_by, update_time, remark) values(6, '000000', 106, 'munger',  '芒格',      'sys_user', 'munger@turingfactory.com',  '18653107733', '0', null, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 103, 1, sysdate(), null, null, null);
insert into sys_user (user_id, tenant_id, dept_id, user_name, nick_name, user_type, email, phonenumber, sex, avatar, password, status, del_flag, login_ip, login_date, create_dept, create_by, create_time, update_by, update_time, remark) values(7, '000000', 106, 'graham',  '格雷厄姆',  'sys_user', 'graham@turingfactory.com',  '18653109944', '0', null, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 103, 1, sysdate(), null, null, null);
insert into sys_user (user_id, tenant_id, dept_id, user_name, nick_name, user_type, email, phonenumber, sex, avatar, password, status, del_flag, login_ip, login_date, create_dept, create_by, create_time, update_by, update_time, remark) values(8, '000000', 109, 'luoxiang','罗翔',      'sys_user', 'luoxiang@turingfactory.com','13853111155', '0', null, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 103, 1, sysdate(), null, null, null);
insert into sys_user (user_id, tenant_id, dept_id, user_name, nick_name, user_type, email, phonenumber, sex, avatar, password, status, del_flag, login_ip, login_date, create_dept, create_by, create_time, update_by, update_time, remark) values(9, '000000', 108, 'bezos',   '贝索斯',    'sys_user', 'bezos@turingfactory.com',   '13953112266', '0', null, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 103, 1, sysdate(), null, null, null);

-- 采购账号角色: admin 兼总裁, 黄仁勋/马斯克 兼部门经理
insert into sys_user_role values (1, 11);
insert into sys_user_role values (3, 5);
insert into sys_user_role values (4, 5);
insert into sys_user_role values (2, 9);
insert into sys_user_role values (5, 7);
insert into sys_user_role values (6, 6);
insert into sys_user_role values (7, 6);
insert into sys_user_role values (8, 8);
insert into sys_user_role values (9, 10);

-- ----------------------------
-- 采购管理菜单(2060-2079, 2062 缺号)
-- ----------------------------
insert into sys_menu values ('2060', '采购管理', '0', '2', 'purchase', '', '', '1', '0', 'M', '0', '0', '', 'purchase', 103, 1, sysdate(), NULL, NULL, '采购业务与审批流程联动演示');
insert into sys_menu values ('2061', '采购申请', '2060', '1', 'apply', 'business/purchase/index', '', '1', '0', 'C', '0', '0', 'business:purchase:list', 'purchase-apply', 103, 1, sysdate(), NULL, NULL, '业务单据提交并驱动审批流程');
insert into sys_menu values ('2063', '采购查询', '2061', '1', '#', '', '', '1', '0', 'F', '0', '0', 'business:purchase:query', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2064', '采购新增', '2061', '2', '#', '', '', '1', '0', 'F', '0', '0', 'business:purchase:add', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2065', '采购修改', '2061', '3', '#', '', '', '1', '0', 'F', '0', '0', 'business:purchase:edit', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2066', '采购删除', '2061', '4', '#', '', '', '1', '0', 'F', '0', '0', 'business:purchase:remove', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2067', '采购提交', '2061', '5', '#', '', '', '1', '0', 'F', '0', '0', 'business:purchase:submit', '#', 103, 1, sysdate(), NULL, NULL, '提交/重新提交采购申请');
insert into sys_menu values ('2068', '任务转办', '2016', '1', '#', '', '', '1', '0', 'F', '0', '0', 'flow:task:transfer', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2069', '任务委派', '2016', '2', '#', '', '', '1', '0', 'F', '0', '0', 'flow:task:delegate', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2070', '任务加签', '2016', '3', '#', '', '', '1', '0', 'F', '0', '0', 'flow:task:addsign', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2071', '任务指派', '2016', '4', '#', '', '', '1', '0', 'F', '0', '0', 'flow:task:assign', '#', 103, 1, sysdate(), NULL, NULL, '仅管理员可用');
insert into sys_menu values ('2072', '任务驳回', '2016', '5', '#', '', '', '1', '0', 'F', '0', '0', 'flow:task:reject', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2073', '流程撤回', '2023', '1', '#', '', '', '1', '0', 'F', '0', '0', 'flow:task:withdraw', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2074', '流程催办', '2023', '2', '#', '', '', '1', '0', 'F', '0', '0', 'flow:task:remind', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2075', '任务详情', '2022', '4', 'task-detail', 'flowable/task/detail', '', '1', '0', 'C', '1', '0', '', '#', 103, 1, sysdate(), NULL, NULL, '流程任务统一详情页');
insert into sys_menu values ('2076', '任务减签', '2016', '6', '#', '', '', '1', '0', 'F', '0', '0', 'flow:task:removesign', '#', 103, 1, sysdate(), NULL, NULL, '会签节点移除参与人');
insert into sys_menu values ('2077', '抄送我的', '2022', '5', 'task-cc', 'flowable/cc/index', '', '1', '0', 'C', '0', '0', 'flow:cc:list', 'collab', 103, 1, sysdate(), NULL, NULL, '抄送给我的流程');
insert into sys_menu values ('2078', '流程抄送', '2016', '7', '#', '', '', '1', '0', 'F', '0', '0', 'flow:task:cc', '#', 103, 1, sysdate(), NULL, NULL, '');
insert into sys_menu values ('2079', '我的消息', '2022', '6', 'task-notify', 'flowable/notify/index', '', '1', '0', 'C', '0', '0', 'flow:notify:list', 'notice', 103, 1, sysdate(), NULL, NULL, '流程催办消息');

-- 授权: 超级管理员/项目经理/开发者 全量流程与采购菜单
insert into sys_role_menu (role_id, menu_id)
  select r.role_id, m.menu_id from sys_role r cross join sys_menu m
  where r.role_id in (1, 3, 4) and r.del_flag = '0'
    and (m.menu_id between 2001 and 2023 or m.menu_id between 2060 and 2079);
-- 授权: 业务审批角色(部门经理/财务专员/财务经理/法务/总经理/总裁)
insert into sys_role_menu (role_id, menu_id)
  select r.role_id, m.menu_id from sys_role r cross join sys_menu m
  where r.role_id in (5, 6, 7, 8, 9, 11) and r.del_flag = '0'
    and m.menu_id in (7, 2001, 2012, 2013, 2016, 2017, 2022, 2023,
                      2060, 2061, 2063,
                      2068, 2069, 2070, 2072, 2073, 2074, 2075,
                      2076, 2077, 2078, 2079);
-- 授权: 采购专员(审批角色菜单 + 采购单据维护)
insert into sys_role_menu (role_id, menu_id)
  select r.role_id, m.menu_id from sys_role r cross join sys_menu m
  where r.role_id = 10 and r.del_flag = '0'
    and m.menu_id in (7, 2001, 2012, 2013, 2016, 2017, 2022, 2023,
                      2060, 2061, 2063, 2064, 2065, 2066, 2067,
                      2068, 2069, 2070, 2072, 2073, 2074, 2075,
                      2076, 2077, 2078, 2079);

-- 菜单自增起点后移,避免与显式 ID 冲突
alter table sys_menu auto_increment = 2080;

-- 租户套餐补齐流程管理与采购菜单(含 2002-2018 流程管理按钮)
update sys_tenant_package
set menu_ids = concat(menu_ids, ',2002,2003,2004,2005,2006,2007,2008,2009,2010,2011,2012,2013,2014,2015,2016,2017,2018,2060,2061,2063,2064,2065,2066,2067,2068,2069,2070,2071,2072,2073,2074,2075,2076,2077,2078,2079')
where find_in_set('2001', menu_ids) and find_in_set('2060', menu_ids) = 0;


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

-- ============================================================================
-- SLX RBAC 1.2.0 权限种子（A3/A4/A5；用户 2026-12-23 批准，CR 授权）
-- 来源：PERMISSION-MAP-001.md v0.2.0 / permission_matrix.csv / API-001.yaml
-- 内容：9 角色 canonical role_key + biz_data_scope；131 个 F 权限点（130 API x-permission
--      + A4 导出拆分 sys:export:apply）；候选 M/C 菜单；sys_role_menu 授权矩阵。
-- 幂等：可重复执行（先删后插 + upsert + 套餐逐 id 守卫）。base/full 完全一致。
-- 注意：sys_oper_log/sys_user 块、新业务表 DDL 不在本块。
-- ============================================================================

-- A5：sys_role 业务数据范围列（建表段已同步；此处兼容已存在的旧库）
SET @has_biz_data_scope = (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_role' AND COLUMN_NAME = 'biz_data_scope');
SET @ddl_biz = IF(@has_biz_data_scope = 0,
  'ALTER TABLE sys_role ADD COLUMN biz_data_scope varchar(32) DEFAULT NULL COMMENT ''业务数据范围：ALL=全部（运营负责人 ALL 不含系统账号）/CONTENT=内容线/COMMUNITY=社区内容/CERT=认证材料/FINANCE=资金订单/ASSIGNED=本人跟进或负责/ALL_READONLY=聚合只读/SYSTEM=系统配置（A5，2026-12-23）''',
  'SELECT 1');
PREPARE stmt_biz FROM @ddl_biz; EXECUTE stmt_biz; DEALLOCATE PREPARE stmt_biz;
ALTER TABLE sys_role MODIFY COLUMN biz_data_scope varchar(32) DEFAULT NULL COMMENT '业务数据范围：ALL=全部（运营负责人 ALL 不含系统账号）/CONTENT=内容线/COMMUNITY=社区内容/CERT=认证材料/FINANCE=资金订单/ASSIGNED=本人跟进或负责/ALL_READONLY=聚合只读/SYSTEM=系统配置（A5，2026-12-23）';
SET @has_is_builtin = (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_role' AND COLUMN_NAME = 'is_builtin');
SET @ddl_builtin = IF(@has_is_builtin = 0,
  'ALTER TABLE sys_role ADD COLUMN is_builtin tinyint(1) NOT NULL DEFAULT 0 COMMENT ''是否内置角色（1是 0否）''',
  'SELECT 1');
PREPARE stmt_builtin FROM @ddl_builtin; EXECUTE stmt_builtin; DEALLOCATE PREPARE stmt_builtin;

-- A3：9 个 SHLX 内置角色（canonical role_key；A5 biz_data_scope）。role_id=1 为既有超级管理员。
INSERT INTO sys_role (role_id,tenant_id,role_name,role_key,role_sort,data_scope,menu_check_strictly,dept_check_strictly,status,del_flag,create_dept,create_by,create_time,remark,is_builtin,biz_data_scope) VALUES
(101, '000000', '运营负责人', 'operation_lead', 102, '1', 1, 1, '0', '0', 103, 1, sysdate(), '闪留学内置业务角色（RBAC 1.2.0；A3 canonical role_key / A5 biz_data_scope）', 1, 'ALL'),
(102, '000000', '内容运营', 'content_operator', 103, '1', 1, 1, '0', '0', 103, 1, sysdate(), '闪留学内置业务角色（RBAC 1.2.0；A3 canonical role_key / A5 biz_data_scope）', 1, 'CONTENT'),
(103, '000000', '内容审核员', 'content_auditor', 104, '1', 1, 1, '0', '0', 103, 1, sysdate(), '闪留学内置业务角色（RBAC 1.2.0；A3 canonical role_key / A5 biz_data_scope）', 1, 'COMMUNITY'),
(104, '000000', '认证审核员', 'certification_auditor', 105, '1', 1, 1, '0', '0', 103, 1, sysdate(), '闪留学内置业务角色（RBAC 1.2.0；A3 canonical role_key / A5 biz_data_scope）', 1, 'CERT'),
(105, '000000', '财务', 'finance', 106, '1', 1, 1, '0', '0', 103, 1, sysdate(), '闪留学内置业务角色（RBAC 1.2.0；A3 canonical role_key / A5 biz_data_scope）', 1, 'FINANCE'),
(106, '000000', '客服', 'customer_service', 107, '1', 1, 1, '0', '0', 103, 1, sysdate(), '闪留学内置业务角色（RBAC 1.2.0；A3 canonical role_key / A5 biz_data_scope）', 1, 'ASSIGNED'),
(107, '000000', '数据分析', 'data_analyst', 108, '1', 1, 1, '0', '0', 103, 1, sysdate(), '闪留学内置业务角色（RBAC 1.2.0；A3 canonical role_key / A5 biz_data_scope）', 1, 'ALL_READONLY'),
(108, '000000', '系统管理员', 'system_admin', 109, '1', 1, 1, '0', '0', 103, 1, sysdate(), '闪留学内置业务角色（RBAC 1.2.0；A3 canonical role_key / A5 biz_data_scope）', 1, 'SYSTEM')
ON DUPLICATE KEY UPDATE role_name=VALUES(role_name), role_key=VALUES(role_key), role_sort=VALUES(role_sort),
  data_scope=VALUES(data_scope), remark=VALUES(remark), is_builtin=VALUES(is_builtin), biz_data_scope=VALUES(biz_data_scope);
UPDATE sys_role SET is_builtin=1, biz_data_scope='ALL' WHERE role_id=1;

-- 重写 SHLX 菜单区段（旧 3000-3035 隐藏分组与 F 点全部替换；M/C 候选 3200-3299）
DELETE FROM sys_role_menu WHERE role_id IN (1,101,102,103,104,105,106,107,108) AND menu_id BETWEEN 3000 AND 3299;
DELETE FROM sys_menu WHERE menu_id BETWEEN 3000 AND 3299;

-- M 一级目录（候选；前端路由/组件未实现前 visible=1 隐藏）
INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query_param,is_frame,is_cache,menu_type,visible,status,perms,icon,create_dept,create_by,create_time,remark) VALUES
(3200, '工作台', 0, 1, 'slx-dashboard', null, '', 1, 0, 'M', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选一级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3201, '用户与认证', 0, 2, 'slx-user', null, '', 1, 0, 'M', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选一级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3202, '内容中心', 0, 3, 'slx-content', null, '', 1, 0, 'M', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选一级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3203, '社区治理', 0, 4, 'slx-ugc', null, '', 1, 0, 'M', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选一级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3204, '测试与智能', 0, 5, 'slx-exam', null, '', 1, 0, 'M', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选一级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3205, '服务转化', 0, 6, 'slx-crm', null, '', 1, 0, 'M', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选一级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3206, '交易中心', 0, 7, 'slx-trade', null, '', 1, 0, 'M', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选一级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3207, '触达与配置', 0, 8, 'slx-message', null, '', 1, 0, 'M', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选一级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3208, '数据看板', 0, 9, 'slx-analytics', null, '', 1, 0, 'M', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选一级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3209, '系统管理', 0, 10, 'slx-sys', null, '', 1, 0, 'M', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选一级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏');

-- C 二级页面（候选）
INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query_param,is_frame,is_cache,menu_type,visible,status,perms,icon,create_dept,create_by,create_time,remark) VALUES
(3210, '首页', 3200, 1, 'slx-dashboard-view', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3211, '教师资料变更', 3201, 1, 'slx-cert-change', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3212, 'offer 墙', 3201, 2, 'slx-cert-offer', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3213, '学生实名', 3201, 3, 'slx-cert-student', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3214, '教师入驻', 3201, 4, 'slx-cert-teacher', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3215, '用户管理', 3201, 5, 'slx-user-status', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3216, '全球案例', 3202, 1, 'slx-content-case', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3217, '学分转化', 3202, 2, 'slx-content-credit', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3218, '院校库（院系）', 3202, 3, 'slx-content-faculty', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3219, '话题与热词', 3202, 4, 'slx-content-hot', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3220, '院校联盟', 3202, 5, 'slx-content-league', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3221, '科研讲座', 3202, 6, 'slx-content-lecture', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3222, '专业库', 3202, 7, 'slx-content-major', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3223, '服务方案', 3202, 8, 'slx-content-plan', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3224, '招生项目', 3202, 9, 'slx-content-project', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3225, '排名大全', 3202, 10, 'slx-content-ranking', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3226, '院校库（数据源登记）', 3202, 11, 'slx-content-source', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3227, '院校库', 3202, 12, 'slx-content-university', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3228, '申诉复核', 3203, 1, 'slx-ugc-appeal', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3229, '精选与城市', 3203, 2, 'slx-ugc-topic', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3230, '评论与讨论', 3203, 3, 'slx-ugc-comment', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3231, '帖子审核', 3203, 4, 'slx-ugc-post', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3232, '举报处理', 3203, 5, 'slx-ugc-report', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3233, '敏感词库', 3203, 6, 'slx-ugc-sensitive', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3234, 'AI 小闪', 3204, 1, 'slx-exam-ai', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3235, '其他测试', 3204, 2, 'slx-exam-other', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3236, '测试记录', 3204, 3, 'slx-exam-record', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3237, '录取率规则', 3204, 4, 'slx-exam-rule', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3238, '翻译配置', 3204, 5, 'slx-exam-translation', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3239, '预约管理', 3205, 1, 'slx-crm-appointment', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3240, '留资线索', 3205, 2, 'slx-crm-lead', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3241, '汇款审核（收款账户）', 3206, 1, 'slx-finance-account', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3242, '汇款审核', 3206, 2, 'slx-finance-remittance', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3243, '优惠券', 3206, 3, 'slx-growth-coupon', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3244, '积分管理', 3206, 4, 'slx-growth-points', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3245, '售后工单', 3206, 5, 'slx-trade-aftersale', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3246, '商品管理', 3206, 6, 'slx-trade-goods', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3247, '订单管理', 3206, 7, 'slx-trade-order', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3248, '协议与关于我们', 3207, 1, 'slx-config-about', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3249, '首页配置', 3207, 2, 'slx-config-home', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3250, '邀请活动', 3207, 3, 'slx-config-invite', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3251, '搜索配置', 3207, 4, 'slx-config-search', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3252, '开关中心', 3207, 5, 'slx-config-switch', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3253, '客服配置', 3207, 6, 'slx-message-cs', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3254, '推送任务', 3207, 7, 'slx-message-push', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3255, '消息记录', 3207, 8, 'slx-message-record', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3256, '消息模板', 3207, 9, 'slx-message-template', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3257, '运营总览与专题看板', 3208, 1, 'slx-analytics-export', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3258, '审批中心', 3209, 1, 'slx-sys-approval', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3259, '操作日志', 3209, 2, 'slx-sys-audit', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3260, '数据字典', 3209, 3, 'slx-sys-dict', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3261, '导出中心', 3209, 4, 'slx-sys-export', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3262, '系统参数', 3209, 5, 'slx-sys-param', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3263, '角色权限', 3209, 6, 'slx-sys-role', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏'),
(3264, '后台账号', 3209, 7, 'slx-sys-user', null, '', 1, 0, 'C', '1', '0', '', '#', 103, 1, sysdate(), 'RBAC1.2.0 候选二级菜单（PERMISSION-MAP-001 §5）；组件待前端实现，暂隐藏');

-- F 权限点：perms 精确等于最终 x-permission 码（130 API + sys:export:apply）
INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query_param,is_frame,is_cache,menu_type,visible,status,perms,icon,create_dept,create_by,create_time,remark) VALUES
(3001, '首页·查看', 3210, 1, '#', null, '', 1, 0, 'F', '0', '0', 'dashboard:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3002, '教师资料变更·审核', 3211, 1, '#', null, '', 1, 0, 'F', '0', '0', 'cert:change:review', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3003, '教师资料变更·查看', 3211, 2, '#', null, '', 1, 0, 'F', '0', '0', 'cert:change:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3004, 'offer 墙·审核', 3212, 1, '#', null, '', 1, 0, 'F', '0', '0', 'cert:offer:review', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3005, 'offer 墙·查看', 3212, 2, '#', null, '', 1, 0, 'F', '0', '0', 'cert:offer:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3006, '学生实名·审核', 3213, 1, '#', null, '', 1, 0, 'F', '0', '0', 'cert:student:review', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3007, '学生实名·查看', 3213, 2, '#', null, '', 1, 0, 'F', '0', '0', 'cert:student:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3008, '教师入驻·审核', 3214, 1, '#', null, '', 1, 0, 'F', '0', '0', 'cert:teacher:review', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3009, '教师入驻·查看', 3214, 2, '#', null, '', 1, 0, 'F', '0', '0', 'cert:teacher:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3010, '用户管理·状态管理', 3215, 1, '#', null, '', 1, 0, 'F', '0', '0', 'user:status', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3011, '用户管理·查看', 3215, 2, '#', null, '', 1, 0, 'F', '0', '0', 'user:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3012, '全球案例·编辑', 3216, 1, '#', null, '', 1, 0, 'F', '0', '0', 'content:case:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3013, '全球案例·审核', 3216, 2, '#', null, '', 1, 0, 'F', '0', '0', 'content:case:review', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3014, '全球案例·查看', 3216, 3, '#', null, '', 1, 0, 'F', '0', '0', 'content:case:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3015, '学分转化·编辑', 3217, 1, '#', null, '', 1, 0, 'F', '0', '0', 'content:credit:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3016, '学分转化·发布', 3217, 2, '#', null, '', 1, 0, 'F', '0', '0', 'content:credit:publish', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3017, '学分转化·查看', 3217, 3, '#', null, '', 1, 0, 'F', '0', '0', 'content:credit:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3018, '院校库（院系）·编辑', 3218, 1, '#', null, '', 1, 0, 'F', '0', '0', 'content:faculty:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3019, '院校库（院系）·查看', 3218, 2, '#', null, '', 1, 0, 'F', '0', '0', 'content:faculty:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3020, '话题与热词·编辑', 3219, 1, '#', null, '', 1, 0, 'F', '0', '0', 'content:hot:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3021, '话题与热词·查看', 3219, 2, '#', null, '', 1, 0, 'F', '0', '0', 'content:hot:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3022, '院校联盟·编辑', 3220, 1, '#', null, '', 1, 0, 'F', '0', '0', 'content:league:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3023, '院校联盟·查看', 3220, 2, '#', null, '', 1, 0, 'F', '0', '0', 'content:league:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3024, '科研讲座·编辑', 3221, 1, '#', null, '', 1, 0, 'F', '0', '0', 'content:lecture:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3025, '科研讲座·发布', 3221, 2, '#', null, '', 1, 0, 'F', '0', '0', 'content:lecture:publish', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3026, '科研讲座·查看', 3221, 3, '#', null, '', 1, 0, 'F', '0', '0', 'content:lecture:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3027, '专业库·编辑', 3222, 1, '#', null, '', 1, 0, 'F', '0', '0', 'content:major:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3028, '专业库·发布', 3222, 2, '#', null, '', 1, 0, 'F', '0', '0', 'content:major:publish', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3029, '专业库·查看', 3222, 3, '#', null, '', 1, 0, 'F', '0', '0', 'content:major:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3030, '服务方案·编辑', 3223, 1, '#', null, '', 1, 0, 'F', '0', '0', 'content:plan:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3031, '服务方案·发布', 3223, 2, '#', null, '', 1, 0, 'F', '0', '0', 'content:plan:publish', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3032, '服务方案·查看', 3223, 3, '#', null, '', 1, 0, 'F', '0', '0', 'content:plan:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3033, '招生项目·编辑', 3224, 1, '#', null, '', 1, 0, 'F', '0', '0', 'content:project:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3034, '招生项目·发布', 3224, 2, '#', null, '', 1, 0, 'F', '0', '0', 'content:project:publish', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3035, '招生项目·查看', 3224, 3, '#', null, '', 1, 0, 'F', '0', '0', 'content:project:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3036, '排名大全·编辑', 3225, 1, '#', null, '', 1, 0, 'F', '0', '0', 'content:ranking:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3037, '排名大全·发布', 3225, 2, '#', null, '', 1, 0, 'F', '0', '0', 'content:ranking:publish', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3038, '排名大全·查看', 3225, 3, '#', null, '', 1, 0, 'F', '0', '0', 'content:ranking:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3039, '院校库（数据源登记）·编辑', 3226, 1, '#', null, '', 1, 0, 'F', '0', '0', 'content:source:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3040, '院校库（数据源登记）·查看', 3226, 2, '#', null, '', 1, 0, 'F', '0', '0', 'content:source:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3041, '院校库·编辑', 3227, 1, '#', null, '', 1, 0, 'F', '0', '0', 'content:university:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3042, '院校库·导出', 3227, 2, '#', null, '', 1, 0, 'F', '0', '0', 'content:university:export', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3043, '院校库·导入', 3227, 3, '#', null, '', 1, 0, 'F', '0', '0', 'content:university:import', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3044, '院校库·发布', 3227, 4, '#', null, '', 1, 0, 'F', '0', '0', 'content:university:publish', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3045, '院校库·查看', 3227, 5, '#', null, '', 1, 0, 'F', '0', '0', 'content:university:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3046, '申诉复核·审核', 3228, 1, '#', null, '', 1, 0, 'F', '0', '0', 'ugc:appeal:review', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3047, '申诉复核·查看', 3228, 2, '#', null, '', 1, 0, 'F', '0', '0', 'ugc:appeal:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3048, '精选与城市·编辑', 3229, 1, '#', null, '', 1, 0, 'F', '0', '0', 'ugc:city:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3049, '精选与城市·编辑', 3229, 2, '#', null, '', 1, 0, 'F', '0', '0', 'ugc:topic:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3050, '精选与城市·查看', 3229, 3, '#', null, '', 1, 0, 'F', '0', '0', 'ugc:topic:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3051, '评论与讨论·审核', 3230, 1, '#', null, '', 1, 0, 'F', '0', '0', 'ugc:comment:moderate', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3052, '评论与讨论·审核', 3230, 2, '#', null, '', 1, 0, 'F', '0', '0', 'ugc:discussion:moderate', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3053, '帖子审核·加精', 3231, 1, '#', null, '', 1, 0, 'F', '0', '0', 'ugc:post:feature', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3054, '帖子审核·审核', 3231, 2, '#', null, '', 1, 0, 'F', '0', '0', 'ugc:post:moderate', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3055, '帖子审核·查看', 3231, 3, '#', null, '', 1, 0, 'F', '0', '0', 'ugc:post:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3056, '举报处理·处理', 3232, 1, '#', null, '', 1, 0, 'F', '0', '0', 'ugc:report:handle', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3057, '举报处理·查看', 3232, 2, '#', null, '', 1, 0, 'F', '0', '0', 'ugc:report:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3058, '敏感词库·编辑', 3233, 1, '#', null, '', 1, 0, 'F', '0', '0', 'ugc:sensitive:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3059, '敏感词库·查看', 3233, 2, '#', null, '', 1, 0, 'F', '0', '0', 'ugc:sensitive:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3060, 'AI 小闪·编辑', 3234, 1, '#', null, '', 1, 0, 'F', '0', '0', 'exam:ai:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3061, 'AI 小闪·查看', 3234, 2, '#', null, '', 1, 0, 'F', '0', '0', 'exam:ai:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3062, '其他测试·编辑', 3235, 1, '#', null, '', 1, 0, 'F', '0', '0', 'exam:other:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3063, '其他测试·发布', 3235, 2, '#', null, '', 1, 0, 'F', '0', '0', 'exam:other:publish', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3064, '其他测试·查看', 3235, 3, '#', null, '', 1, 0, 'F', '0', '0', 'exam:other:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3065, '测试记录·查看', 3236, 1, '#', null, '', 1, 0, 'F', '0', '0', 'exam:record:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3066, '录取率规则·编辑', 3237, 1, '#', null, '', 1, 0, 'F', '0', '0', 'exam:rule:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3067, '录取率规则·发布', 3237, 2, '#', null, '', 1, 0, 'F', '0', '0', 'exam:rule:publish', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3068, '录取率规则·查看', 3237, 3, '#', null, '', 1, 0, 'F', '0', '0', 'exam:rule:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3069, '翻译配置·编辑', 3238, 1, '#', null, '', 1, 0, 'F', '0', '0', 'exam:translation:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3070, '翻译配置·查看', 3238, 2, '#', null, '', 1, 0, 'F', '0', '0', 'exam:translation:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3071, '预约管理·更新', 3239, 1, '#', null, '', 1, 0, 'F', '0', '0', 'crm:appointment:update', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3072, '预约管理·查看', 3239, 2, '#', null, '', 1, 0, 'F', '0', '0', 'crm:appointment:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3073, '留资线索·更新', 3240, 1, '#', null, '', 1, 0, 'F', '0', '0', 'crm:lead:update', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3074, '留资线索·查看', 3240, 2, '#', null, '', 1, 0, 'F', '0', '0', 'crm:lead:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3075, '汇款审核（收款账户）·编辑', 3241, 1, '#', null, '', 1, 0, 'F', '0', '0', 'finance:account:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3076, '汇款审核（收款账户）·查看', 3241, 2, '#', null, '', 1, 0, 'F', '0', '0', 'finance:account:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3077, '汇款审核·复核', 3242, 1, '#', null, '', 1, 0, 'F', '0', '0', 'finance:remittance:recheck', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3078, '汇款审核·审核', 3242, 2, '#', null, '', 1, 0, 'F', '0', '0', 'finance:remittance:review', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3079, '汇款审核·查看', 3242, 3, '#', null, '', 1, 0, 'F', '0', '0', 'finance:remittance:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3080, '优惠券·编辑', 3243, 1, '#', null, '', 1, 0, 'F', '0', '0', 'growth:coupon:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3081, '优惠券·发放', 3243, 2, '#', null, '', 1, 0, 'F', '0', '0', 'growth:coupon:grant', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3082, '优惠券·发布', 3243, 3, '#', null, '', 1, 0, 'F', '0', '0', 'growth:coupon:publish', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3083, '优惠券·查看', 3243, 4, '#', null, '', 1, 0, 'F', '0', '0', 'growth:coupon:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3084, '积分管理·调整', 3244, 1, '#', null, '', 1, 0, 'F', '0', '0', 'growth:points:adjust', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3085, '积分管理·审批', 3244, 2, '#', null, '', 1, 0, 'F', '0', '0', 'growth:points:approve', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3086, '积分管理·编辑', 3244, 3, '#', null, '', 1, 0, 'F', '0', '0', 'growth:points:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3087, '积分管理·查看', 3244, 4, '#', null, '', 1, 0, 'F', '0', '0', 'growth:points:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3088, '售后工单·编辑', 3245, 1, '#', null, '', 1, 0, 'F', '0', '0', 'trade:aftersale:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3089, '售后工单·查看', 3245, 2, '#', null, '', 1, 0, 'F', '0', '0', 'trade:aftersale:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3090, '商品管理·编辑', 3246, 1, '#', null, '', 1, 0, 'F', '0', '0', 'trade:goods:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3091, '商品管理·发布', 3246, 2, '#', null, '', 1, 0, 'F', '0', '0', 'trade:goods:publish', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3092, '商品管理·查看', 3246, 3, '#', null, '', 1, 0, 'F', '0', '0', 'trade:goods:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3093, '订单管理·发货补发', 3247, 1, '#', null, '', 1, 0, 'F', '0', '0', 'trade:order:ship', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3094, '订单管理·更新', 3247, 2, '#', null, '', 1, 0, 'F', '0', '0', 'trade:order:update', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3095, '订单管理·查看', 3247, 3, '#', null, '', 1, 0, 'F', '0', '0', 'trade:order:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3096, '协议与关于我们·编辑', 3248, 1, '#', null, '', 1, 0, 'F', '0', '0', 'config:about:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3097, '协议与关于我们·查看', 3248, 2, '#', null, '', 1, 0, 'F', '0', '0', 'config:about:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3098, '协议与关于我们·编辑', 3248, 3, '#', null, '', 1, 0, 'F', '0', '0', 'message:agreement:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3099, '协议与关于我们·查看', 3248, 4, '#', null, '', 1, 0, 'F', '0', '0', 'message:agreement:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3100, '首页配置·编辑', 3249, 1, '#', null, '', 1, 0, 'F', '0', '0', 'config:home:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3101, '首页配置·发布', 3249, 2, '#', null, '', 1, 0, 'F', '0', '0', 'config:home:publish', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3102, '首页配置·查看', 3249, 3, '#', null, '', 1, 0, 'F', '0', '0', 'config:home:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3103, '邀请活动·编辑', 3250, 1, '#', null, '', 1, 0, 'F', '0', '0', 'config:invite:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3104, '邀请活动·查看', 3250, 2, '#', null, '', 1, 0, 'F', '0', '0', 'config:invite:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3105, '搜索配置·编辑', 3251, 1, '#', null, '', 1, 0, 'F', '0', '0', 'config:search:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3106, '搜索配置·查看', 3251, 2, '#', null, '', 1, 0, 'F', '0', '0', 'config:search:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3107, '开关中心·编辑', 3252, 1, '#', null, '', 1, 0, 'F', '0', '0', 'config:switch:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3108, '开关中心·查看', 3252, 2, '#', null, '', 1, 0, 'F', '0', '0', 'config:switch:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3109, '客服配置·编辑', 3253, 1, '#', null, '', 1, 0, 'F', '0', '0', 'message:cs:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3110, '客服配置·查看', 3253, 2, '#', null, '', 1, 0, 'F', '0', '0', 'message:cs:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3111, '推送任务·编辑', 3254, 1, '#', null, '', 1, 0, 'F', '0', '0', 'message:push:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3112, '推送任务·查看', 3254, 2, '#', null, '', 1, 0, 'F', '0', '0', 'message:push:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3113, '消息记录·查看', 3255, 1, '#', null, '', 1, 0, 'F', '0', '0', 'message:record:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3114, '消息模板·编辑', 3256, 1, '#', null, '', 1, 0, 'F', '0', '0', 'message:template:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3115, '消息模板·查看', 3256, 2, '#', null, '', 1, 0, 'F', '0', '0', 'message:template:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3116, '运营总览与专题看板·导出', 3257, 1, '#', null, '', 1, 0, 'F', '0', '0', 'analytics:export', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3117, '运营总览与专题看板·查看', 3257, 2, '#', null, '', 1, 0, 'F', '0', '0', 'analytics:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3118, '审批中心·审批', 3258, 1, '#', null, '', 1, 0, 'F', '0', '0', 'sys:approval:approve', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3119, '审批中心·查看', 3258, 2, '#', null, '', 1, 0, 'F', '0', '0', 'sys:approval:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3120, '操作日志·查看', 3259, 1, '#', null, '', 1, 0, 'F', '0', '0', 'sys:audit:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3121, '数据字典·编辑', 3260, 1, '#', null, '', 1, 0, 'F', '0', '0', 'sys:dict:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3122, '数据字典·查看', 3260, 2, '#', null, '', 1, 0, 'F', '0', '0', 'sys:dict:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3123, '导出中心·apply', 3261, 1, '#', null, '', 1, 0, 'F', '0', '0', 'sys:export:apply', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3124, '导出中心·审批', 3261, 2, '#', null, '', 1, 0, 'F', '0', '0', 'sys:export:approve', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3125, '导出中心·查看', 3261, 3, '#', null, '', 1, 0, 'F', '0', '0', 'sys:export:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3126, '系统参数·编辑', 3262, 1, '#', null, '', 1, 0, 'F', '0', '0', 'sys:param:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3127, '系统参数·查看', 3262, 2, '#', null, '', 1, 0, 'F', '0', '0', 'sys:param:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3128, '角色权限·编辑', 3263, 1, '#', null, '', 1, 0, 'F', '0', '0', 'sys:role:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3129, '角色权限·查看', 3263, 2, '#', null, '', 1, 0, 'F', '0', '0', 'sys:role:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3130, '后台账号·编辑', 3264, 1, '#', null, '', 1, 0, 'F', '0', '0', 'sys:user:edit', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）'),
(3131, '后台账号·查看', 3264, 2, '#', null, '', 1, 0, 'F', '0', '0', 'sys:user:view', '#', 103, 1, sysdate(), 'RBAC1.2.0 F 权限点（A4）');

-- 租户套餐同步（逐菜单 id 幂等追加；旧 3000-3035 残留 id 不影响）
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3200') WHERE FIND_IN_SET('3200', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3201') WHERE FIND_IN_SET('3201', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3202') WHERE FIND_IN_SET('3202', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3203') WHERE FIND_IN_SET('3203', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3204') WHERE FIND_IN_SET('3204', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3205') WHERE FIND_IN_SET('3205', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3206') WHERE FIND_IN_SET('3206', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3207') WHERE FIND_IN_SET('3207', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3208') WHERE FIND_IN_SET('3208', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3209') WHERE FIND_IN_SET('3209', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3210') WHERE FIND_IN_SET('3210', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3211') WHERE FIND_IN_SET('3211', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3212') WHERE FIND_IN_SET('3212', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3213') WHERE FIND_IN_SET('3213', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3214') WHERE FIND_IN_SET('3214', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3215') WHERE FIND_IN_SET('3215', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3216') WHERE FIND_IN_SET('3216', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3217') WHERE FIND_IN_SET('3217', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3218') WHERE FIND_IN_SET('3218', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3219') WHERE FIND_IN_SET('3219', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3220') WHERE FIND_IN_SET('3220', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3221') WHERE FIND_IN_SET('3221', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3222') WHERE FIND_IN_SET('3222', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3223') WHERE FIND_IN_SET('3223', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3224') WHERE FIND_IN_SET('3224', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3225') WHERE FIND_IN_SET('3225', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3226') WHERE FIND_IN_SET('3226', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3227') WHERE FIND_IN_SET('3227', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3228') WHERE FIND_IN_SET('3228', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3229') WHERE FIND_IN_SET('3229', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3230') WHERE FIND_IN_SET('3230', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3231') WHERE FIND_IN_SET('3231', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3232') WHERE FIND_IN_SET('3232', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3233') WHERE FIND_IN_SET('3233', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3234') WHERE FIND_IN_SET('3234', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3235') WHERE FIND_IN_SET('3235', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3236') WHERE FIND_IN_SET('3236', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3237') WHERE FIND_IN_SET('3237', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3238') WHERE FIND_IN_SET('3238', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3239') WHERE FIND_IN_SET('3239', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3240') WHERE FIND_IN_SET('3240', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3241') WHERE FIND_IN_SET('3241', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3242') WHERE FIND_IN_SET('3242', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3243') WHERE FIND_IN_SET('3243', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3244') WHERE FIND_IN_SET('3244', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3245') WHERE FIND_IN_SET('3245', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3246') WHERE FIND_IN_SET('3246', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3247') WHERE FIND_IN_SET('3247', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3248') WHERE FIND_IN_SET('3248', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3249') WHERE FIND_IN_SET('3249', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3250') WHERE FIND_IN_SET('3250', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3251') WHERE FIND_IN_SET('3251', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3252') WHERE FIND_IN_SET('3252', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3253') WHERE FIND_IN_SET('3253', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3254') WHERE FIND_IN_SET('3254', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3255') WHERE FIND_IN_SET('3255', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3256') WHERE FIND_IN_SET('3256', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3257') WHERE FIND_IN_SET('3257', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3258') WHERE FIND_IN_SET('3258', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3259') WHERE FIND_IN_SET('3259', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3260') WHERE FIND_IN_SET('3260', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3261') WHERE FIND_IN_SET('3261', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3262') WHERE FIND_IN_SET('3262', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3263') WHERE FIND_IN_SET('3263', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3264') WHERE FIND_IN_SET('3264', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3116') WHERE FIND_IN_SET('3116', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3117') WHERE FIND_IN_SET('3117', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3002') WHERE FIND_IN_SET('3002', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3003') WHERE FIND_IN_SET('3003', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3004') WHERE FIND_IN_SET('3004', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3005') WHERE FIND_IN_SET('3005', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3006') WHERE FIND_IN_SET('3006', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3007') WHERE FIND_IN_SET('3007', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3008') WHERE FIND_IN_SET('3008', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3009') WHERE FIND_IN_SET('3009', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3096') WHERE FIND_IN_SET('3096', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3097') WHERE FIND_IN_SET('3097', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3100') WHERE FIND_IN_SET('3100', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3101') WHERE FIND_IN_SET('3101', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3102') WHERE FIND_IN_SET('3102', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3103') WHERE FIND_IN_SET('3103', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3104') WHERE FIND_IN_SET('3104', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3105') WHERE FIND_IN_SET('3105', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3106') WHERE FIND_IN_SET('3106', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3107') WHERE FIND_IN_SET('3107', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3108') WHERE FIND_IN_SET('3108', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3012') WHERE FIND_IN_SET('3012', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3013') WHERE FIND_IN_SET('3013', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3014') WHERE FIND_IN_SET('3014', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3015') WHERE FIND_IN_SET('3015', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3016') WHERE FIND_IN_SET('3016', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3017') WHERE FIND_IN_SET('3017', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3018') WHERE FIND_IN_SET('3018', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3019') WHERE FIND_IN_SET('3019', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3020') WHERE FIND_IN_SET('3020', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3021') WHERE FIND_IN_SET('3021', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3022') WHERE FIND_IN_SET('3022', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3023') WHERE FIND_IN_SET('3023', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3024') WHERE FIND_IN_SET('3024', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3025') WHERE FIND_IN_SET('3025', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3026') WHERE FIND_IN_SET('3026', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3027') WHERE FIND_IN_SET('3027', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3028') WHERE FIND_IN_SET('3028', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3029') WHERE FIND_IN_SET('3029', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3030') WHERE FIND_IN_SET('3030', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3031') WHERE FIND_IN_SET('3031', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3032') WHERE FIND_IN_SET('3032', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3033') WHERE FIND_IN_SET('3033', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3034') WHERE FIND_IN_SET('3034', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3035') WHERE FIND_IN_SET('3035', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3036') WHERE FIND_IN_SET('3036', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3037') WHERE FIND_IN_SET('3037', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3038') WHERE FIND_IN_SET('3038', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3039') WHERE FIND_IN_SET('3039', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3040') WHERE FIND_IN_SET('3040', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3041') WHERE FIND_IN_SET('3041', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3042') WHERE FIND_IN_SET('3042', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3043') WHERE FIND_IN_SET('3043', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3044') WHERE FIND_IN_SET('3044', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3045') WHERE FIND_IN_SET('3045', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3071') WHERE FIND_IN_SET('3071', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3072') WHERE FIND_IN_SET('3072', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3073') WHERE FIND_IN_SET('3073', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3074') WHERE FIND_IN_SET('3074', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3001') WHERE FIND_IN_SET('3001', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3060') WHERE FIND_IN_SET('3060', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3061') WHERE FIND_IN_SET('3061', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3062') WHERE FIND_IN_SET('3062', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3063') WHERE FIND_IN_SET('3063', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3064') WHERE FIND_IN_SET('3064', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3065') WHERE FIND_IN_SET('3065', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3066') WHERE FIND_IN_SET('3066', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3067') WHERE FIND_IN_SET('3067', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3068') WHERE FIND_IN_SET('3068', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3069') WHERE FIND_IN_SET('3069', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3070') WHERE FIND_IN_SET('3070', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3075') WHERE FIND_IN_SET('3075', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3076') WHERE FIND_IN_SET('3076', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3077') WHERE FIND_IN_SET('3077', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3078') WHERE FIND_IN_SET('3078', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3079') WHERE FIND_IN_SET('3079', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3080') WHERE FIND_IN_SET('3080', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3081') WHERE FIND_IN_SET('3081', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3082') WHERE FIND_IN_SET('3082', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3083') WHERE FIND_IN_SET('3083', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3084') WHERE FIND_IN_SET('3084', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3085') WHERE FIND_IN_SET('3085', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3086') WHERE FIND_IN_SET('3086', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3087') WHERE FIND_IN_SET('3087', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3098') WHERE FIND_IN_SET('3098', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3099') WHERE FIND_IN_SET('3099', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3109') WHERE FIND_IN_SET('3109', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3110') WHERE FIND_IN_SET('3110', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3111') WHERE FIND_IN_SET('3111', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3112') WHERE FIND_IN_SET('3112', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3113') WHERE FIND_IN_SET('3113', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3114') WHERE FIND_IN_SET('3114', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3115') WHERE FIND_IN_SET('3115', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3118') WHERE FIND_IN_SET('3118', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3119') WHERE FIND_IN_SET('3119', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3120') WHERE FIND_IN_SET('3120', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3121') WHERE FIND_IN_SET('3121', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3122') WHERE FIND_IN_SET('3122', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3123') WHERE FIND_IN_SET('3123', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3124') WHERE FIND_IN_SET('3124', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3125') WHERE FIND_IN_SET('3125', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3126') WHERE FIND_IN_SET('3126', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3127') WHERE FIND_IN_SET('3127', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3128') WHERE FIND_IN_SET('3128', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3129') WHERE FIND_IN_SET('3129', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3130') WHERE FIND_IN_SET('3130', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3131') WHERE FIND_IN_SET('3131', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3088') WHERE FIND_IN_SET('3088', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3089') WHERE FIND_IN_SET('3089', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3090') WHERE FIND_IN_SET('3090', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3091') WHERE FIND_IN_SET('3091', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3092') WHERE FIND_IN_SET('3092', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3093') WHERE FIND_IN_SET('3093', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3094') WHERE FIND_IN_SET('3094', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3095') WHERE FIND_IN_SET('3095', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3046') WHERE FIND_IN_SET('3046', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3047') WHERE FIND_IN_SET('3047', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3048') WHERE FIND_IN_SET('3048', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3051') WHERE FIND_IN_SET('3051', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3052') WHERE FIND_IN_SET('3052', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3053') WHERE FIND_IN_SET('3053', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3054') WHERE FIND_IN_SET('3054', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3055') WHERE FIND_IN_SET('3055', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3056') WHERE FIND_IN_SET('3056', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3057') WHERE FIND_IN_SET('3057', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3058') WHERE FIND_IN_SET('3058', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3059') WHERE FIND_IN_SET('3059', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3049') WHERE FIND_IN_SET('3049', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3050') WHERE FIND_IN_SET('3050', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3010') WHERE FIND_IN_SET('3010', menu_ids) = 0;
UPDATE sys_tenant_package SET menu_ids = CONCAT(menu_ids, ',3011') WHERE FIND_IN_SET('3011', menu_ids) = 0;

-- sys_role_menu 授权矩阵（9 角色；只读角色仅 view/自助导出申请；超管全量）
INSERT INTO sys_role_menu (role_id,menu_id) VALUES
(1, 3001),
(1, 3002),
(1, 3003),
(1, 3004),
(1, 3005),
(1, 3006),
(1, 3007),
(1, 3008),
(1, 3009),
(1, 3010),
(1, 3011),
(1, 3012),
(1, 3013),
(1, 3014),
(1, 3015),
(1, 3016),
(1, 3017),
(1, 3018),
(1, 3019),
(1, 3020),
(1, 3021),
(1, 3022),
(1, 3023),
(1, 3024),
(1, 3025),
(1, 3026),
(1, 3027),
(1, 3028),
(1, 3029),
(1, 3030),
(1, 3031),
(1, 3032),
(1, 3033),
(1, 3034),
(1, 3035),
(1, 3036),
(1, 3037),
(1, 3038),
(1, 3039),
(1, 3040),
(1, 3041),
(1, 3042),
(1, 3043),
(1, 3044),
(1, 3045),
(1, 3046),
(1, 3047),
(1, 3048),
(1, 3049),
(1, 3050),
(1, 3051),
(1, 3052),
(1, 3053),
(1, 3054),
(1, 3055),
(1, 3056),
(1, 3057),
(1, 3058),
(1, 3059),
(1, 3060),
(1, 3061),
(1, 3062),
(1, 3063),
(1, 3064),
(1, 3065),
(1, 3066),
(1, 3067),
(1, 3068),
(1, 3069),
(1, 3070),
(1, 3071),
(1, 3072),
(1, 3073),
(1, 3074),
(1, 3075),
(1, 3076),
(1, 3077),
(1, 3078),
(1, 3079),
(1, 3080),
(1, 3081),
(1, 3082),
(1, 3083),
(1, 3084),
(1, 3085),
(1, 3086),
(1, 3087),
(1, 3088),
(1, 3089),
(1, 3090),
(1, 3091),
(1, 3092),
(1, 3093),
(1, 3094),
(1, 3095),
(1, 3096),
(1, 3097),
(1, 3098),
(1, 3099),
(1, 3100),
(1, 3101),
(1, 3102),
(1, 3103),
(1, 3104),
(1, 3105),
(1, 3106),
(1, 3107),
(1, 3108),
(1, 3109),
(1, 3110),
(1, 3111),
(1, 3112),
(1, 3113),
(1, 3114),
(1, 3115),
(1, 3116),
(1, 3117),
(1, 3118),
(1, 3119),
(1, 3120),
(1, 3121),
(1, 3122),
(1, 3123),
(1, 3124),
(1, 3125),
(1, 3126),
(1, 3127),
(1, 3128),
(1, 3129),
(1, 3130),
(1, 3131),
(101, 3001),
(101, 3002),
(101, 3003),
(101, 3004),
(101, 3005),
(101, 3006),
(101, 3007),
(101, 3008),
(101, 3009),
(101, 3010),
(101, 3011),
(101, 3012),
(101, 3013),
(101, 3014),
(101, 3015),
(101, 3016),
(101, 3017),
(101, 3018),
(101, 3019),
(101, 3020),
(101, 3021),
(101, 3022),
(101, 3023),
(101, 3024),
(101, 3025),
(101, 3026),
(101, 3027),
(101, 3028),
(101, 3029),
(101, 3030),
(101, 3031),
(101, 3032),
(101, 3033),
(101, 3034),
(101, 3035),
(101, 3036),
(101, 3037),
(101, 3038),
(101, 3039),
(101, 3040),
(101, 3041),
(101, 3042),
(101, 3043),
(101, 3044),
(101, 3045),
(101, 3046),
(101, 3047),
(101, 3048),
(101, 3049),
(101, 3050),
(101, 3051),
(101, 3052),
(101, 3053),
(101, 3054),
(101, 3055),
(101, 3056),
(101, 3057),
(101, 3058),
(101, 3059),
(101, 3060),
(101, 3061),
(101, 3063),
(101, 3064),
(101, 3065),
(101, 3066),
(101, 3067),
(101, 3068),
(101, 3069),
(101, 3070),
(101, 3071),
(101, 3072),
(101, 3073),
(101, 3074),
(101, 3080),
(101, 3081),
(101, 3082),
(101, 3083),
(101, 3084),
(101, 3085),
(101, 3086),
(101, 3087),
(101, 3088),
(101, 3089),
(101, 3090),
(101, 3091),
(101, 3092),
(101, 3093),
(101, 3094),
(101, 3095),
(101, 3096),
(101, 3097),
(101, 3098),
(101, 3099),
(101, 3100),
(101, 3101),
(101, 3102),
(101, 3103),
(101, 3104),
(101, 3105),
(101, 3106),
(101, 3107),
(101, 3108),
(101, 3109),
(101, 3110),
(101, 3111),
(101, 3112),
(101, 3113),
(101, 3114),
(101, 3115),
(101, 3116),
(101, 3117),
(101, 3118),
(101, 3119),
(101, 3120),
(101, 3122),
(101, 3123),
(101, 3124),
(101, 3125),
(101, 3127),
(102, 3001),
(102, 3011),
(102, 3012),
(102, 3014),
(102, 3015),
(102, 3017),
(102, 3018),
(102, 3019),
(102, 3020),
(102, 3021),
(102, 3022),
(102, 3023),
(102, 3024),
(102, 3026),
(102, 3027),
(102, 3029),
(102, 3030),
(102, 3032),
(102, 3033),
(102, 3035),
(102, 3036),
(102, 3038),
(102, 3039),
(102, 3040),
(102, 3041),
(102, 3042),
(102, 3043),
(102, 3045),
(102, 3049),
(102, 3050),
(102, 3062),
(102, 3064),
(102, 3117),
(103, 3001),
(103, 3010),
(103, 3011),
(103, 3046),
(103, 3047),
(103, 3051),
(103, 3052),
(103, 3053),
(103, 3054),
(103, 3055),
(103, 3056),
(103, 3057),
(103, 3058),
(103, 3059),
(103, 3117),
(104, 3001),
(104, 3002),
(104, 3003),
(104, 3004),
(104, 3005),
(104, 3006),
(104, 3007),
(104, 3008),
(104, 3009),
(104, 3011),
(104, 3117),
(105, 3001),
(105, 3011),
(105, 3075),
(105, 3076),
(105, 3077),
(105, 3078),
(105, 3079),
(105, 3089),
(105, 3095),
(105, 3117),
(105, 3123),
(105, 3125),
(106, 3001),
(106, 3011),
(106, 3071),
(106, 3072),
(106, 3073),
(106, 3074),
(106, 3084),
(106, 3087),
(106, 3088),
(106, 3089),
(106, 3093),
(106, 3094),
(106, 3095),
(106, 3117),
(107, 3001),
(107, 3011),
(107, 3014),
(107, 3017),
(107, 3019),
(107, 3021),
(107, 3023),
(107, 3026),
(107, 3029),
(107, 3032),
(107, 3035),
(107, 3038),
(107, 3040),
(107, 3045),
(107, 3047),
(107, 3055),
(107, 3057),
(107, 3061),
(107, 3064),
(107, 3065),
(107, 3068),
(107, 3072),
(107, 3074),
(107, 3079),
(107, 3083),
(107, 3089),
(107, 3092),
(107, 3095),
(107, 3116),
(107, 3117),
(107, 3120),
(107, 3122),
(107, 3123),
(107, 3125),
(108, 3001),
(108, 3120),
(108, 3121),
(108, 3122),
(108, 3123),
(108, 3125),
(108, 3126),
(108, 3127),
(108, 3128),
(108, 3129),
(108, 3130),
(108, 3131);
