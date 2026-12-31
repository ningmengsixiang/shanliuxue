import { h } from 'vue';
import { Modal } from 'ant-design-vue';

import type { ShlxDomain, ShlxResource } from '../types';

/** 启用/停用通用选项（users / dicts 为 enabled|disabled） */
const ENABLED_OPTIONS = [
  { label: '启用 enabled', value: 'enabled' },
  { label: '停用 disabled', value: 'disabled' },
];
const ENABLED_COLORS: Record<string, string> = {
  enabled: 'green',
  disabled: 'red',
};

/** RuoYi sys_role.data_scope 标准枚举 */
const DATA_SCOPE_OPTIONS = [
  { label: '全部数据权限（1）', value: '1' },
  { label: '自定义数据权限（2）', value: '2' },
  { label: '本部门数据权限（3）', value: '3' },
  { label: '本部门及以下数据权限（4）', value: '4' },
  { label: '仅本人数据权限（5）', value: '5' },
];
const DATA_SCOPE_MAP: Record<string, string> = {
  '1': '全部数据',
  '2': '自定义',
  '3': '本部门',
  '4': '本部门及以下',
  '5': '仅本人',
};

/** sys_role.biz_data_scope 业务数据范围（PERMISSION-MAP-001 / PRD-002 §3.1） */
const BIZ_SCOPE_OPTIONS = [
  { label: 'ALL 全部业务数据', value: 'ALL' },
  { label: 'CONTENT 内容线', value: 'CONTENT' },
  { label: 'COMMUNITY 社区', value: 'COMMUNITY' },
  { label: 'CERT 认证', value: 'CERT' },
  { label: 'FINANCE 财务', value: 'FINANCE' },
  { label: 'ASSIGNED 分配范围', value: 'ASSIGNED' },
  { label: 'ALL_READONLY 全部只读', value: 'ALL_READONLY' },
  { label: 'SYSTEM 系统', value: 'SYSTEM' },
];
const BIZ_SCOPE_MAP: Record<string, string> = {
  ALL: '全部业务数据',
  CONTENT: '内容线',
  COMMUNITY: '社区',
  CERT: '认证',
  FINANCE: '财务',
  ASSIGNED: '分配范围',
  ALL_READONLY: '全部只读',
  SYSTEM: '系统',
};

/** sys_role.status 模板口径：0=正常，1=停用 */
const ROLE_STATUS_OPTIONS = [
  { label: '正常（0）', value: '0' },
  { label: '停用（1）', value: '1' },
];
const ROLE_STATUS_MAP: Record<string, string> = { '0': '正常', '1': '停用' };
const ROLE_STATUS_COLORS: Record<string, string> = { '0': 'green', '1': 'red' };

const SUCCESS_OPTIONS = [
  { label: '成功', value: 'true' },
  { label: '失败', value: 'false' },
];
const SUCCESS_MAP: Record<string, string> = { true: '成功', false: '失败' };
const SUCCESS_COLORS: Record<string, string> = { true: 'green', false: 'red' };

const LOGIN_STATUS_MAP: Record<string, string> = { '0': '成功', '1': '失败' };
const LOGIN_STATUS_COLORS: Record<string, string> = { '0': 'green', '1': 'red' };

const EXPORT_STATUS_OPTIONS = [
  { label: '待审批 pending_approval', value: 'pending_approval' },
  { label: '已通过 approved', value: 'approved' },
  { label: '已驳回 rejected', value: 'rejected' },
  { label: '已过期 expired', value: 'expired' },
  { label: '已完成 success', value: 'success' },
  { label: '失败 failed', value: 'failed' },
];
const EXPORT_STATUS_COLORS: Record<string, string> = {
  pending_approval: 'orange',
  approved: 'green',
  rejected: 'red',
  expired: 'default',
  success: 'green',
  completed: 'green',
  failed: 'red',
};

const APPROVAL_STATUS_OPTIONS = [
  { label: '待处理 pending', value: 'pending' },
  { label: '已通过 approved', value: 'approved' },
  { label: '已驳回 rejected', value: 'rejected' },
];
const APPROVAL_STATUS_COLORS: Record<string, string> = {
  pending: 'orange',
  approved: 'green',
  rejected: 'red',
};

/** 系统参数中文说明（白名单 12 项，见 ShlxSystemParamService.PARAM_KEYS） */
const PARAM_LABELS: Record<string, string> = {
  appointment_response_hours: '预约首次响应时限（小时）',
  appointment_escalate_hours: '预约超时升级时限（小时）',
  order_pay_timeout_minutes: '订单支付超时（分钟）',
  order_auto_confirm_days: '自动确认收货天数',
  order_auto_review_days: '自动评价天数',
  push_daily_limit: '每日推送上限',
  login_fail_lock_count: '登录失败锁定次数',
  login_fail_lock_minutes: '登录锁定时长（分钟）',
  export_max_rows: '单次导出最大行数',
  remittance_recheck_threshold: '汇款复核金额阈值（元）',
  remittance_review_sla_workdays: '汇款审核 SLA（工作日）',
  ai_daily_cost_alert: 'AI 日成本告警阈值（元，可留空=不告警）',
};

// ============================================================ 1. 后台账号
const sysUsers: ShlxResource = {
  key: 'sys-users',
  label: '后台账号',
  listPath: '/shlx/sys/users',
  rowKey: 'userId',
  filters: [
    { key: 'keyword', placeholder: '账号 / 姓名' },
    { key: 'status', type: 'select', options: ENABLED_OPTIONS, placeholder: '状态' },
    { key: 'roleId', placeholder: '角色 ID' },
    {
      key: 'mfaEnabled',
      type: 'select',
      options: [
        { label: '已开启 MFA', value: 'true' },
        { label: '未开启 MFA', value: 'false' },
      ],
      placeholder: '二次验证',
    },
    { key: 'createdAtFrom', type: 'date', placeholder: '创建起' },
    { key: 'createdAtTo', type: 'date', placeholder: '创建止' },
  ],
  columns: [
    { dataIndex: 'userId', title: '用户ID', width: 170 },
    { dataIndex: 'username', title: '账号', width: 150 },
    { dataIndex: 'realName', title: '姓名', width: 120 },
    { dataIndex: 'phoneMasked', title: '手机号（掩码）', width: 140 },
    { dataIndex: 'email', title: '邮箱', width: 200, ellipsis: true },
    {
      dataIndex: 'roles',
      title: '角色',
      width: 180,
      render: (r) =>
        Array.isArray(r.roles)
          ? r.roles
              .map((x: any) => x.roleName)
              .filter(Boolean)
              .join('、')
          : '—',
    },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 90, colorMap: ENABLED_COLORS },
    { dataIndex: 'mfaEnabled', title: 'MFA', type: 'boolean', width: 70 },
    { dataIndex: 'lastLoginAt', title: '最后登录', type: 'datetime', width: 165 },
    { dataIndex: 'createdAt', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: {
    label: '后台账号',
    fields: [
      { key: 'username', label: '登录账号', required: true, placeholder: '唯一，≤50 字符', span: 12 },
      { key: 'realName', label: '姓名', required: true, span: 12 },
      { key: 'phone', label: '手机号', placeholder: '选填，仅加密存储/展示掩码', span: 12 },
      { key: 'email', label: '邮箱', span: 12 },
      {
        key: 'roleIds',
        label: '角色 ID 列表',
        type: 'tags',
        required: true,
        span: 24,
        placeholder: '输入角色 ID 后回车，可多个，如 10、102',
        help: '至少绑定 1 个已存在角色；角色 ID 可在「角色权限」Tab 查看。',
      },
      { key: 'mfaEnabled', label: '开启二次验证（MFA）', type: 'switch', default: false, span: 12 },
      { key: 'status', label: '状态', type: 'select', options: ENABLED_OPTIONS, default: 'enabled', span: 12 },
      {
        key: 'initialPassword',
        label: '初始密码',
        type: 'password',
        span: 24,
        placeholder: '8-64 位；留空由系统随机生成（不回显明文）',
      },
    ],
  },
  edit: {
    fields: [
      { key: 'username', label: '登录账号', span: 12 },
      { key: 'realName', label: '姓名', required: true, span: 12 },
      { key: 'phone', label: '手机号', placeholder: '留空保存则清空手机号', span: 12 },
      { key: 'email', label: '邮箱', span: 12 },
      {
        key: 'roleIds',
        label: '角色 ID 列表（全量覆盖）',
        type: 'tags',
        span: 24,
        help: '提交后全量覆盖绑定角色；清空标签数组等于清空全部角色。',
      },
      { key: 'mfaEnabled', label: '开启二次验证（MFA）', type: 'switch', span: 12 },
      { key: 'status', label: '状态', type: 'select', options: ENABLED_OPTIONS, span: 12 },
    ],
  },
  actions: [
    {
      key: 'disable',
      label: '停用',
      danger: true,
      fields: [
        {
          key: 'reason',
          label: '停用原因',
          type: 'textarea',
          span: 24,
          placeholder: '选填，≤255 字，将记入操作审计',
        },
      ],
      path: '/shlx/sys/users/{userId}/disable',
      body: (_r, v) => ({ reason: v.reason || '' }),
      successMsg: '已停用并注销该账号全部会话',
      visible: (r) => r.status === 'enabled',
    },
    {
      key: 'reset-password',
      label: '重置密码',
      fields: [
        { key: 'newPassword', label: '新密码', type: 'password', required: true, span: 24, placeholder: '8-64 位' },
        {
          key: 'forceChangeOnNextLogin',
          label: '下次登录强制改密',
          type: 'switch',
          default: true,
          span: 12,
        },
        { key: 'reason', label: '重置原因', type: 'textarea', span: 24, placeholder: '选填，≤255 字' },
      ],
      path: '/shlx/sys/users/{userId}/reset-password',
      body: (_r, v) => ({
        newPassword: v.newPassword,
        forceChangeOnNextLogin: v.forceChangeOnNextLogin !== false,
        reason: v.reason || '',
      }),
      successMsg: '密码已重置，该账号会话已注销',
    },
  ],
  note: '手机号仅保存加密值并以掩码返回；停用/重置密码会自增会话版本并注销该账号全部在线会话。超级管理员与当前登录账号不可停用。',
};

// ============================================================ 2. 角色权限
const sysRoles: ShlxResource = {
  key: 'sys-roles',
  label: '角色权限',
  listPath: '/shlx/sys/roles',
  rowKey: 'roleId',
  filters: [
    { key: 'keyword', placeholder: '角色名称 / 角色标识' },
    { key: 'status', type: 'select', options: ROLE_STATUS_OPTIONS, placeholder: '状态' },
  ],
  columns: [
    { dataIndex: 'roleId', title: 'ID', width: 90 },
    { dataIndex: 'roleName', title: '角色名称', width: 160 },
    { dataIndex: 'roleKey', title: '角色标识', width: 180 },
    { dataIndex: 'roleSort', title: '排序', width: 70 },
    { dataIndex: 'dataScope', title: '数据范围', width: 130, valueMap: DATA_SCOPE_MAP },
    {
      dataIndex: 'bizDataScope',
      title: '业务数据范围',
      width: 140,
      render: (r) => BIZ_SCOPE_MAP[String(r.bizDataScope || '').toUpperCase()] || r.bizDataScope || '—',
    },
    {
      dataIndex: 'status',
      title: '状态',
      type: 'tag',
      width: 90,
      valueMap: ROLE_STATUS_MAP,
      colorMap: ROLE_STATUS_COLORS,
    },
    {
      dataIndex: 'permissionIds',
      title: '权限点数',
      width: 90,
      render: (r) => (Array.isArray(r.permissionIds) ? `${r.permissionIds.length} 个` : '—'),
    },
    { dataIndex: 'remark', title: '备注', width: 200, ellipsis: true },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: {
    label: '角色',
    fields: [
      { key: 'roleName', label: '角色名称', required: true, span: 12 },
      { key: 'roleKey', label: '角色标识', required: true, span: 12, placeholder: '如 content_operator' },
      { key: 'roleSort', label: '排序', type: 'number', default: 0, span: 12 },
      { key: 'status', label: '状态', type: 'select', options: ROLE_STATUS_OPTIONS, default: '0', span: 12 },
      { key: 'dataScope', label: '模板数据范围', type: 'select', options: DATA_SCOPE_OPTIONS, default: '1', span: 12 },
      {
        key: 'bizDataScope',
        label: '业务数据范围',
        type: 'select',
        options: BIZ_SCOPE_OPTIONS,
        default: 'ALL',
        span: 12,
      },
      { key: 'remark', label: '备注', type: 'textarea', span: 24 },
    ],
  },
  edit: {
    fields: [
      { key: 'roleName', label: '角色名称', required: true, span: 12 },
      { key: 'roleKey', label: '角色标识', span: 12 },
      { key: 'roleSort', label: '排序', type: 'number', span: 12 },
      { key: 'status', label: '状态', type: 'select', options: ROLE_STATUS_OPTIONS, span: 12 },
      { key: 'dataScope', label: '模板数据范围', type: 'select', options: DATA_SCOPE_OPTIONS, span: 12 },
      {
        key: 'bizDataScope',
        label: '业务数据范围',
        type: 'select',
        options: BIZ_SCOPE_OPTIONS,
        span: 12,
      },
      { key: 'remark', label: '备注', type: 'textarea', span: 24 },
    ],
  },
  actions: [
    {
      key: 'permissions',
      label: '配置权限',
      primary: true,
      // 权限点走 PUT /permissions；数据范围走 PUT 角色（permissions 接口仅处理 permissionIds）。
      run: async (ctx) => {
        const rec = ctx.record || {};
        const currentPerms = Array.isArray(rec.permissionIds) ? rec.permissionIds : [];
        ctx.openFields(
          `配置权限与数据范围 - ${rec.roleName || rec.roleId}`,
          [
            {
              key: 'permissionIds',
              label: '权限点 / 菜单 ID 数组（JSON）',
              type: 'json',
              required: true,
              span: 24,
              rows: 12,
              help: '提交后全量覆盖该角色的菜单授权；权限点清单可点顶部「查看权限点」。',
            },
            { key: 'dataScope', label: '模板数据范围', type: 'select', options: DATA_SCOPE_OPTIONS, span: 12 },
            {
              key: 'bizDataScope',
              label: '业务数据范围',
              type: 'select',
              options: BIZ_SCOPE_OPTIONS,
              span: 12,
            },
          ],
          {
            permissionIds: JSON.stringify(currentPerms, null, 2),
            dataScope: rec.dataScope || '1',
            bizDataScope: String(rec.bizDataScope || 'ALL').toUpperCase(),
          },
          async (values) => {
            let ids: any[];
            try {
              ids = JSON.parse(values.permissionIds || '[]');
            } catch {
              ctx.message.error('权限点 JSON 格式错误');
              throw new Error('bad permission json');
            }
            if (!Array.isArray(ids)) {
              ctx.message.error('permissionIds 必须是数组');
              throw new Error('permission ids not array');
            }
            await ctx.put(`/shlx/sys/roles/${rec.roleId}/permissions`, { permissionIds: ids });
            const roleBody: Record<string, any> = {};
            if (values.dataScope && values.dataScope !== rec.dataScope) {
              roleBody.dataScope = values.dataScope;
            }
            if (
              values.bizDataScope &&
              values.bizDataScope !== String(rec.bizDataScope || '').toUpperCase()
            ) {
              roleBody.bizDataScope = values.bizDataScope;
            }
            if (Object.keys(roleBody).length > 0) {
              await ctx.put(`/shlx/sys/roles/${rec.roleId}`, roleBody);
            }
            ctx.message.success('权限与数据范围已保存');
          },
        );
      },
    },
  ],
  toolbar: [
    {
      key: 'permission-tree',
      label: '查看权限点',
      run: async (ctx) => {
        const res: any = await ctx.get('/shlx/sys/permissions?page=1&pageSize=500');
        const rows: any[] = res?.rows || res?.data?.rows || [];
        const lines = rows
          .map((m) => `${m.permissionId ?? m.menuId}\t${m.menuName}\t${m.perms || ''}`)
          .join('\n');
        Modal.info({
          title: `权限点清单（${rows.length}）`,
          width: 760,
          content: h(
            'pre',
            {
              style: {
                maxHeight: '60vh',
                overflow: 'auto',
                whiteSpace: 'pre-wrap',
                margin: 0,
                fontSize: 12,
              },
            },
            lines || '暂无权限点',
          ),
        });
      },
    },
  ],
  note: '角色状态沿用模板口径（0 正常 / 1 停用）；「配置权限」中权限点全量覆盖，模板数据范围与业务数据范围分别保存。',
};

// ============================================================ 3. 数据字典
const sysDicts: ShlxResource = {
  key: 'sys-dicts',
  label: '数据字典',
  listPath: '/shlx/sys/dicts',
  rowKey: 'dictId',
  filters: [
    { key: 'keyword', placeholder: '字典编码 / 名称' },
    { key: 'status', type: 'select', options: ENABLED_OPTIONS, placeholder: '状态' },
  ],
  columns: [
    { dataIndex: 'dictId', title: 'ID', width: 170 },
    { dataIndex: 'code', title: '字典编码', width: 220 },
    { dataIndex: 'name', title: '字典名称', width: 200 },
    { dataIndex: 'itemCount', title: '字典项数', width: 90 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 90, colorMap: ENABLED_COLORS },
    { dataIndex: 'remark', title: '备注', width: 220, ellipsis: true },
    { dataIndex: 'createdAt', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: {
    label: '字典类型',
    fields: [
      { key: 'code', label: '字典编码', required: true, span: 12, placeholder: '如 slx_xxx，创建后不可改' },
      { key: 'name', label: '字典名称', required: true, span: 12 },
      { key: 'status', label: '状态', type: 'select', options: ENABLED_OPTIONS, default: 'enabled', span: 12 },
      { key: 'remark', label: '备注', type: 'textarea', span: 24 },
    ],
  },
  edit: {
    // code 创建后不可修改（后端校验），编辑表单不展示该字段。
    fields: [
      { key: 'name', label: '字典名称', required: true, span: 12 },
      { key: 'status', label: '状态', type: 'select', options: ENABLED_OPTIONS, span: 12 },
      { key: 'remark', label: '备注', type: 'textarea', span: 24 },
    ],
  },
  actions: [
    {
      key: 'add-item',
      label: '新增字典项',
      primary: true,
      prefill: (r) => ({ dictId: r.dictId }),
      fields: [
        {
          key: 'dictId',
          label: '所属字典 ID',
          required: true,
          span: 12,
          help: '已按当前字典自动带入，一般无需修改',
        },
        { key: 'itemKey', label: '字典项键（value）', required: true, span: 12 },
        { key: 'itemValue', label: '字典项值（label）', required: true, span: 12 },
        { key: 'sort', label: '排序', type: 'number', default: 0, span: 8 },
        { key: 'status', label: '状态', type: 'select', options: ENABLED_OPTIONS, default: 'enabled', span: 8 },
        { key: 'extJson', label: '扩展信息 extJson（JSON 对象）', type: 'json', span: 24 },
      ],
      path: '/shlx/sys/dict-items',
      body: (_r, v) => ({
        dictId: v.dictId,
        itemKey: v.itemKey,
        itemValue: v.itemValue,
        sort: v.sort ?? 0,
        status: v.status || 'enabled',
        extJson: v.extJson ?? null,
      }),
      successMsg: '字典项已新增',
    },
  ],
  subResources: [
    {
      key: 'items',
      label: '字典项',
      kind: 'list',
      // 详情 GET /shlx/sys/dicts/{id} 响应体自带 items（按 sort 升序）。
      path: (p) => `/shlx/sys/dicts/${p.dictId}`,
      rowKey: 'dictItemId',
      columns: [
        { dataIndex: 'dictItemId', title: '项ID', width: 170 },
        { dataIndex: 'itemKey', title: '键', width: 160 },
        { dataIndex: 'itemValue', title: '值', width: 180 },
        { dataIndex: 'sort', title: '排序', width: 70 },
        { dataIndex: 'status', title: '状态', type: 'tag', width: 90, colorMap: ENABLED_COLORS },
        { dataIndex: 'extJson', title: '扩展 JSON', type: 'json', width: 200, ellipsis: true },
        { dataIndex: 'updatedAt', title: '更新时间', type: 'datetime', width: 165 },
      ],
      edit: {
        fields: [
          { key: 'itemKey', label: '字典项键', required: true, span: 12 },
          { key: 'itemValue', label: '字典项值', required: true, span: 12 },
          { key: 'sort', label: '排序', type: 'number', span: 8 },
          { key: 'status', label: '状态', type: 'select', options: ENABLED_OPTIONS, span: 8 },
          { key: 'extJson', label: '扩展信息 extJson（JSON 对象）', type: 'json', span: 24 },
        ],
        path: (_p, row) => `/shlx/sys/dict-items/${row.dictItemId}`,
      },
    },
  ],
  note: '字典详情抽屉内可查看/编辑字典项；新增字典项请使用行内「新增字典项」（自动带入当前字典 ID）。字典项无删除接口。',
};

// ============================================================ 4. 操作日志
const auditLogs: ShlxResource = {
  key: 'audit-logs',
  label: '操作日志',
  listPath: '/shlx/sys/audit-logs',
  rowKey: 'logId',
  detailPath: false,
  filters: [
    { key: 'keyword', placeholder: '操作人 / 请求ID / 业务对象 / 路径' },
    { key: 'operatorName', placeholder: '操作人姓名' },
    { key: 'module', placeholder: '操作模块' },
    { key: 'action', placeholder: '动作（如 INSERT/UPDATE）' },
    { key: 'bizType', placeholder: '业务对象类型' },
    { key: 'success', type: 'select', options: SUCCESS_OPTIONS, placeholder: '结果' },
    { key: 'createdAtFrom', type: 'date', placeholder: '开始日期' },
    { key: 'createdAtTo', type: 'date', placeholder: '结束日期' },
  ],
  columns: [
    { dataIndex: 'logId', title: '日志ID', width: 170 },
    { dataIndex: 'operatorName', title: '操作人', width: 110 },
    { dataIndex: 'module', title: '模块', width: 150 },
    { dataIndex: 'action', title: '动作', width: 90 },
    { dataIndex: 'bizType', title: '业务类型', width: 130 },
    { dataIndex: 'bizId', title: '业务ID', width: 150 },
    { dataIndex: 'requestMethod', title: '方法', width: 80 },
    { dataIndex: 'requestPath', title: '请求路径', width: 240, ellipsis: true },
    {
      dataIndex: 'success',
      title: '结果',
      type: 'tag',
      width: 80,
      valueMap: SUCCESS_MAP,
      colorMap: SUCCESS_COLORS,
    },
    { dataIndex: 'durationMs', title: '耗时ms', width: 90 },
    { dataIndex: 'ip', title: 'IP', width: 130 },
    { dataIndex: 'createdAt', title: '操作时间', type: 'datetime', width: 165 },
  ],
  note: '审计日志仅提供只读查询，不支持新增、修改或删除。',
};

// ============================================================ 5. 登录日志
const loginLogs: ShlxResource = {
  key: 'login-logs',
  label: '登录日志',
  listPath: '/shlx/sys/login-logs',
  rowKey: 'infoId',
  detailPath: false,
  filters: [
    { key: 'keyword', placeholder: '用户名模糊' },
    { key: 'username', placeholder: '用户名精确' },
    {
      key: 'status',
      type: 'select',
      options: [
        { label: '成功（0）', value: '0' },
        { label: '失败（1）', value: '1' },
      ],
      placeholder: '状态',
    },
    { key: 'dateFrom', placeholder: '开始时间（ISO，如 2026-12-01T00:00:00）', width: 230 },
    { key: 'dateTo', placeholder: '结束时间（ISO，如 2026-12-31T23:59:59）', width: 230 },
  ],
  columns: [
    { dataIndex: 'infoId', title: '日志ID', width: 170 },
    { dataIndex: 'userName', title: '用户名', width: 140 },
    { dataIndex: 'ipaddr', title: 'IP', width: 130 },
    { dataIndex: 'loginLocation', title: '登录地点', width: 120 },
    { dataIndex: 'browser', title: '浏览器', width: 110 },
    { dataIndex: 'os', title: '系统', width: 100 },
    { dataIndex: 'deviceType', title: '设备', width: 90 },
    {
      dataIndex: 'status',
      title: '状态',
      type: 'tag',
      width: 80,
      valueMap: LOGIN_STATUS_MAP,
      colorMap: LOGIN_STATUS_COLORS,
    },
    { dataIndex: 'msg', title: '消息', width: 160, ellipsis: true },
    { dataIndex: 'loginTime', title: '登录时间', type: 'datetime', width: 165 },
  ],
};

// ============================================================ 6. 敏感访问日志
const sensitiveLogs: ShlxResource = {
  key: 'sensitive-logs',
  label: '敏感访问日志',
  listPath: '/shlx/sys/sensitive-access-logs',
  rowKey: 'id',
  detailPath: false,
  filters: [
    { key: 'keyword', placeholder: '场景 / 原因模糊' },
    { key: 'scene', placeholder: '场景（如 user_detail）' },
    { key: 'createdAtFrom', placeholder: '开始时间（ISO，如 2026-12-01T00:00:00）', width: 230 },
    { key: 'createdAtTo', placeholder: '结束时间（ISO，如 2026-12-31T23:59:59）', width: 230 },
  ],
  columns: [
    { dataIndex: 'id', title: 'ID', width: 170 },
    { dataIndex: 'operatorId', title: '操作人ID', width: 150 },
    { dataIndex: 'scene', title: '场景', width: 150 },
    { dataIndex: 'bizType', title: '业务类型', width: 140 },
    { dataIndex: 'bizId', title: '业务ID', width: 150 },
    { dataIndex: 'fields', title: '访问字段', width: 180, ellipsis: true },
    { dataIndex: 'reason', title: '访问原因', width: 240, ellipsis: true },
    { dataIndex: 'requestId', title: '请求ID', width: 150, ellipsis: true },
    { dataIndex: 'ip', title: 'IP', width: 130 },
    { dataIndex: 'createTime', title: '时间', type: 'datetime', width: 165 },
  ],
  note: '敏感字段访问留痕（手机号、证件号、银行账户等）。当前库可能暂无数据，属正常情况。',
};

// ============================================================ 7. 导出任务
const exportTasks: ShlxResource = {
  key: 'export-tasks',
  label: '导出任务',
  listPath: '/shlx/sys/export-tasks',
  rowKey: 'id',
  detailPath: false,
  filters: [
    { key: 'keyword', placeholder: '模块 / 文件名' },
    { key: 'status', type: 'select', options: EXPORT_STATUS_OPTIONS, placeholder: '状态' },
    { key: 'module', placeholder: '模块（精确）' },
    { key: 'createdAtFrom', placeholder: '创建开始（ISO，如 2026-12-01T00:00:00）', width: 230 },
    { key: 'createdAtTo', placeholder: '创建结束（ISO，如 2026-12-31T23:59:59）', width: 230 },
  ],
  columns: [
    { dataIndex: 'id', title: 'ID', width: 170 },
    { dataIndex: 'module', title: '模块', width: 110 },
    {
      dataIndex: 'status',
      title: '状态',
      type: 'tag',
      width: 130,
      colorMap: EXPORT_STATUS_COLORS,
    },
    { dataIndex: 'fileName', title: '文件名', width: 220, ellipsis: true },
    { dataIndex: 'totalRows', title: '行数', width: 80 },
    { dataIndex: 'applicantId', title: '申请人', width: 100 },
    { dataIndex: 'approverId', title: '审批人', width: 100 },
    { dataIndex: 'downloadCount', title: '下载次数', width: 90 },
    { dataIndex: 'expiresAt', title: '过期时间', type: 'datetime', width: 165 },
    { dataIndex: 'remark', title: '备注/驳回原因', width: 220, ellipsis: true },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: {
    label: '导出申请',
    fields: [
      { key: 'module', label: '导出模块', required: true, span: 12, placeholder: '如 orders / users / remittance' },
      {
        key: 'remark',
        label: '申请说明',
        type: 'textarea',
        span: 24,
        placeholder: '导出用途、数据范围等（含敏感字段时建议说明）',
      },
      {
        key: 'query',
        label: '查询条件 query（JSON 对象）',
        type: 'json',
        span: 24,
        rows: 6,
        placeholder: '如 {"status":"paid"}',
      },
      {
        key: 'fields',
        label: '导出字段 fields（JSON 数组）',
        type: 'json',
        span: 24,
        rows: 6,
        placeholder: '如 ["orderNo","payAmount","status"]',
      },
    ],
  },
  actions: [
    {
      key: 'approve',
      label: '审批通过',
      primary: true,
      confirm: '确认通过该导出申请？审批人与申请人不能为同一人。',
      path: '/shlx/sys/export-tasks/{id}/approve',
      successMsg: '已通过，导出文件将在 24 小时内有效',
      visible: (r) => r.status === 'pending_approval',
    },
    {
      key: 'reject',
      label: '驳回',
      danger: true,
      fields: [
        {
          key: 'remark',
          label: '驳回原因',
          type: 'textarea',
          required: true,
          span: 24,
          placeholder: '将写入任务备注并通知申请人',
        },
      ],
      path: '/shlx/sys/export-tasks/{id}/reject',
      body: (_r, v) => ({ remark: v.remark }),
      successMsg: '已驳回',
      visible: (r) => r.status === 'pending_approval',
    },
    {
      key: 'download',
      label: '下载',
      run: async (ctx) => {
        const id = ctx.record?.id;
        const res: any = await ctx.get(`/shlx/sys/export-tasks/${id}/download`);
        const d = res?.data ?? res;
        const url = d?.downloadUrl;
        if (!url) {
          ctx.message.warning('未返回下载地址');
          return;
        }
        window.open(url, '_blank');
        ctx.message.success(
          `下载链接已生成（${d?.watermarked ? '含水印' : '无水印'}${
            d?.expiresAt ? `，有效期至 ${d.expiresAt}` : ''
          }）`,
        );
      },
      visible: (r) => ['approved', 'success', 'completed'].includes(r.status),
    },
  ],
  note: '导出申请提交后为待审批；申请人与审批人不得为同一账号。仅已通过且未过期的任务可下载。当前库可能暂无数据，主任务统一补 seed。',
};

// ============================================================ 8. 审批中心
const approvals: ShlxResource = {
  key: 'approvals',
  label: '审批中心',
  listPath: '/shlx/sys/approvals',
  rowKey: 'id',
  detailPath: false,
  filters: [
    { key: 'keyword', placeholder: '标题 / 业务类型' },
    { key: 'status', type: 'select', options: APPROVAL_STATUS_OPTIONS, placeholder: '状态' },
    { key: 'bizType', placeholder: '业务类型（如 export）' },
  ],
  columns: [
    { dataIndex: 'id', title: 'ID', width: 170 },
    { dataIndex: 'title', title: '标题', width: 260, ellipsis: true },
    { dataIndex: 'bizType', title: '业务类型', width: 120 },
    { dataIndex: 'bizId', title: '业务ID', width: 160 },
    { dataIndex: 'applicantId', title: '申请人', width: 100 },
    { dataIndex: 'approverRole', title: '审批角色', width: 120 },
    {
      dataIndex: 'status',
      title: '状态',
      type: 'tag',
      width: 100,
      colorMap: APPROVAL_STATUS_COLORS,
    },
    { dataIndex: 'payloadJson', title: '业务参数', type: 'json', width: 220, ellipsis: true },
    { dataIndex: 'resultRemark', title: '审批意见', width: 220, ellipsis: true },
    { dataIndex: 'approvedBy', title: '审批人', width: 100 },
    { dataIndex: 'approvedAt', title: '审批时间', type: 'datetime', width: 165 },
    { dataIndex: 'createTime', title: '提交时间', type: 'datetime', width: 165 },
  ],
  actions: [
    {
      key: 'approve',
      label: '通过',
      primary: true,
      fields: [
        { key: 'remark', label: '审批意见', type: 'textarea', span: 24, placeholder: '选填' },
      ],
      path: '/shlx/sys/approvals/{id}/decision',
      body: (_r, v) => ({ action: 'approve', remark: v.remark || '' }),
      successMsg: '已通过',
      visible: (r) => r.status === 'pending',
    },
    {
      key: 'reject',
      label: '驳回',
      danger: true,
      fields: [
        { key: 'remark', label: '驳回原因', type: 'textarea', required: true, span: 24 },
      ],
      path: '/shlx/sys/approvals/{id}/decision',
      body: (_r, v) => ({ action: 'reject', remark: v.remark }),
      successMsg: '已驳回',
      visible: (r) => r.status === 'pending',
    },
  ],
  note: '统一审批待办；仅 pending 状态可处理，审批意见写入 resultRemark。当前库可能暂无数据，主任务统一补 seed。',
};

// ============================================================ 9. 系统参数
// 后端 PUT /shlx/sys/params 接收扁平 Map<paramKey, paramValue>（非 {items:[...]}），
// 且仅允许白名单 12 个键、值为非负整数（ai_daily_cost_alert 允许留空）。
// 因此使用列表 + 行内编辑（只提交被修改的单个键），而非 objectConfig items 整体保存。
const sysParams: ShlxResource = {
  key: 'sys-params',
  label: '系统参数',
  listPath: '/shlx/sys/params',
  rowKey: 'paramKey',
  paginated: false,
  detailPath: false,
  columns: [
    {
      dataIndex: 'paramKey',
      title: '参数',
      width: 380,
      render: (r) => `${PARAM_LABELS[r.paramKey] || r.paramKey}（${r.paramKey}）`,
    },
    { dataIndex: 'paramValue', title: '当前值', width: 220 },
  ],
  edit: {
    // 编辑提交到集合端点（无单参数 PUT 路径）；引擎只提交变化字段，请求体为 {paramKey: newValue}。
    path: () => '/shlx/sys/params',
    fields: [
      {
        key: 'paramValue',
        label: '参数值',
        span: 24,
        placeholder: '非负整数；ai_daily_cost_alert 可留空表示不告警',
        help: '保存后立即生效；仅允许修改白名单参数。',
      },
    ],
  },
  note: '参数为平台运行阈值（超时、锁定、导出上限、复核阈值等）。修改时仅提交当前参数；ai_daily_cost_alert 留空表示不告警，其余参数不能为空。',
};

export const systemDomain: ShlxDomain = {
  title: '系统管理',
  description:
    '后台账号、角色权限、数据字典、操作/登录/敏感访问日志、导出任务与审批中心、系统参数（真实对接 /shlx/sys/** 接口）。',
  tabs: [
    sysUsers,
    sysRoles,
    sysDicts,
    auditLogs,
    loginLogs,
    sensitiveLogs,
    exportTasks,
    approvals,
    sysParams,
  ],
};
