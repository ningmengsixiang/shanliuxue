import type { ShlxDomain, ShlxField, ShlxResource } from '../types';

/** 身份枚举（slx_app_user.identity） */
const IDENTITY_OPTIONS = [
  { label: '本科生 undergraduate', value: 'undergraduate' },
  { label: '研究生 postgraduate', value: 'postgraduate' },
  { label: '教育从业者 educator', value: 'educator' },
  { label: '家长 parent', value: 'parent' },
];

const CERT_STATUS_OPTIONS = [
  { label: '未认证 none', value: 'none' },
  { label: '审核中 pending', value: 'pending' },
  { label: '已通过 approved', value: 'approved' },
  { label: '已驳回 rejected', value: 'rejected' },
];

const USER_STATUS_OPTIONS = [
  { label: '正常 normal', value: 'normal' },
  { label: '禁言 muted', value: 'muted' },
  { label: '封禁 banned', value: 'banned' },
];

const REGISTER_CHANNEL_OPTIONS = [
  { label: '种子数据 seed', value: 'seed' },
  { label: 'App 注册 app', value: 'app' },
  { label: 'H5 注册 h5', value: 'h5' },
];

const APPT_STATUS_OPTIONS = [
  { label: '待响应 pending', value: 'pending' },
  { label: '待老师响应 pending_response', value: 'pending_response' },
  { label: '已接受 accepted', value: 'accepted' },
  { label: '已完成 completed', value: 'completed' },
  { label: '已拒绝 rejected', value: 'rejected' },
  { label: '已取消 cancelled', value: 'cancelled' },
  { label: '已关闭 closed', value: 'closed' },
];

const APPT_SOURCE_OPTIONS = [
  { label: 'App', value: 'app' },
  { label: 'H5', value: 'h5' },
  { label: '管理端', value: 'admin' },
];

const LEAD_STATUS_OPTIONS = [
  { label: '新线索 new', value: 'new' },
  { label: '已分配 assigned', value: 'assigned' },
  { label: '已联系 contacted', value: 'contacted' },
  { label: '已转化 converted', value: 'converted' },
  { label: '已流失 lost', value: 'lost' },
  { label: '无效 invalid', value: 'invalid' },
];

const LEAD_SOURCE_OPTIONS = [
  { label: '落地页 landing_page', value: 'landing_page' },
  { label: '内容下载 content_download', value: 'content_download' },
  { label: '测试数据 rate_test', value: 'rate_test' },
  { label: '手动录入 manual', value: 'manual' },
];

const DELETE_STATUS_OPTIONS = [
  { label: '注销中 pending', value: 'pending' },
  { label: '已完成 completed', value: 'completed' },
  { label: '已取消 cancelled', value: 'cancelled' },
];

const CERT_REVIEW_FIELDS: ShlxField[] = [
  {
    key: 'rejectCode',
    label: '驳回原因编码 rejectCode',
    required: true,
    placeholder: '如 id_card_unclear / name_mismatch（驳回时必填，≤50）',
    span: 12,
  },
  {
    key: 'rejectReason',
    label: '驳回说明 rejectReason',
    type: 'textarea',
    required: true,
    span: 24,
  },
];

const STATUS_COLORS: Record<string, string> = {
  normal: 'green',
  muted: 'orange',
  banned: 'red',
  approved: 'green',
  pending: 'orange',
  rejected: 'red',
  none: 'default',
  completed: 'green',
  accepted: 'blue',
  pending_response: 'orange',
  cancelled: 'default',
  closed: 'default',
  new: 'blue',
  assigned: 'blue',
  contacted: 'cyan',
  converted: 'green',
  lost: 'default',
  invalid: 'red',
  removed: 'default',
};

// ---------------- 1. 用户列表 ----------------
const users: ShlxResource = {
  key: 'users',
  label: '用户列表',
  listPath: '/shlx/users',
  rowKey: 'userId',
  filters: [
    { key: 'userId', placeholder: '用户 ID（精确）', width: 200 },
    { key: 'nickname', placeholder: '昵称模糊搜索' },
    { key: 'phone', placeholder: '手机号后 4 位' },
    { key: 'identity', type: 'select', options: IDENTITY_OPTIONS, placeholder: '身份' },
    { key: 'certStatus', type: 'select', options: CERT_STATUS_OPTIONS, placeholder: '认证状态' },
    { key: 'status', type: 'select', options: USER_STATUS_OPTIONS, placeholder: '账号状态' },
    { key: 'registerChannel', type: 'select', options: REGISTER_CHANNEL_OPTIONS, placeholder: '注册渠道' },
  ],
  columns: [
    { dataIndex: 'userId', title: '用户ID', width: 190, ellipsis: true },
    { dataIndex: 'nickname', title: '昵称', width: 130 },
    { dataIndex: 'phoneMasked', title: '手机号', width: 130 },
    { dataIndex: 'identity', title: '身份', width: 120, type: 'tag', colorMap: { undergraduate: 'blue', educator: 'purple', parent: 'cyan', postgraduate: 'geekblue' } },
    { dataIndex: 'certStatus', title: '认证', width: 100, type: 'tag', colorMap: STATUS_COLORS },
    { dataIndex: 'pointsBalance', title: '积分', width: 80 },
    { dataIndex: 'status', title: '状态', width: 90, type: 'tag', colorMap: STATUS_COLORS },
    { dataIndex: 'mutedUntil', title: '禁言至', width: 165, type: 'datetime' },
    { dataIndex: 'bannedUntil', title: '封禁至', width: 165, type: 'datetime' },
    { dataIndex: 'lastLoginAt', title: '最近登录', width: 165, type: 'datetime' },
    { dataIndex: 'createdAt', title: '注册时间', width: 165, type: 'datetime' },
  ],
  actions: [
    {
      key: 'mute',
      label: '禁言',
      danger: true,
      primary: true,
      visible: (r) => r.status === 'normal' || r.status === undefined,
      fields: [
        { key: 'reason', label: '禁言原因', type: 'textarea', required: true, span: 24 },
        {
          key: 'durationDays',
          label: '禁言时长（天）',
          type: 'select',
          required: true,
          default: 7,
          options: [
            { label: '1 天', value: 1 },
            { label: '7 天', value: 7 },
            { label: '30 天', value: 30 },
          ],
        },
      ],
      path: '/shlx/users/{userId}/status',
      body: (_r, v) => ({ action: 'mute', reason: v.reason, durationDays: Number(v.durationDays) }),
      successMsg: '已禁言',
    },
    {
      key: 'ban',
      label: '封禁',
      danger: true,
      visible: (r) => r.status !== 'banned',
      fields: [
        { key: 'reason', label: '封禁原因', type: 'textarea', required: true, span: 24 },
        {
          key: 'bannedUntil',
          label: '封禁截止时间（留空表示永久封禁）',
          type: 'datetime',
          span: 24,
        },
      ],
      path: '/shlx/users/{userId}/status',
      body: (_r, v) => ({
        action: 'ban',
        reason: v.reason,
        ...(v.bannedUntil ? { bannedUntil: v.bannedUntil } : {}),
      }),
      successMsg: '已封禁',
    },
    {
      key: 'unmute',
      label: '解除禁言',
      visible: (r) => r.status === 'muted',
      fields: [{ key: 'reason', label: '解除原因', type: 'textarea', required: true, span: 24 }],
      path: '/shlx/users/{userId}/status',
      body: (_r, v) => ({ action: 'unmute', reason: v.reason }),
      successMsg: '已解除禁言',
    },
    {
      key: 'unban',
      label: '解除封禁',
      visible: (r) => r.status === 'banned',
      fields: [{ key: 'reason', label: '解除原因', type: 'textarea', required: true, span: 24 }],
      path: '/shlx/users/{userId}/status',
      body: (_r, v) => ({ action: 'unban', reason: v.reason }),
      successMsg: '已解除封禁',
    },
  ],
  subResources: [
    {
      key: 'status-logs',
      label: '状态变更日志',
      kind: 'list',
      path: (p) => `/shlx/users/${p.profile?.userId ?? p.userId}/logs`,
      rowKey: 'logId',
      columns: [
        { dataIndex: 'logId', title: '日志ID', width: 180 },
        { dataIndex: 'logType', title: '类型', width: 120 },
        { dataIndex: 'action', title: '动作', width: 110, type: 'tag', colorMap: STATUS_COLORS },
        { dataIndex: 'reason', title: '原因', ellipsis: true },
        { dataIndex: 'operatorName', title: '操作人', width: 110 },
        { dataIndex: 'startAt', title: '开始时间', width: 165, type: 'datetime' },
        { dataIndex: 'endAt', title: '结束时间', width: 165, type: 'datetime' },
        { dataIndex: 'createdAt', title: '记录时间', width: 165, type: 'datetime' },
      ],
    },
  ],
  note: '禁言/封禁/解除均会写状态变更日志（详情抽屉「状态变更日志」）；禁言时长仅支持 1/7/30 天，封禁截止时间留空为永久。',
};

// ---------------- 2. 预约管理 ----------------
const appointments: ShlxResource = {
  key: 'appointments',
  label: '预约管理',
  listPath: '/shlx/appointments',
  rowKey: 'id',
  filters: [
    { key: 'status', type: 'select', options: APPT_STATUS_OPTIONS, placeholder: '预约状态' },
    { key: 'source', type: 'select', options: APPT_SOURCE_OPTIONS, placeholder: '来源' },
    { key: 'teacherId', placeholder: '老师 ID', width: 200 },
    { key: 'studentId', placeholder: '学生 ID', width: 200 },
  ],
  columns: [
    { dataIndex: 'id', title: '预约ID', width: 110 },
    { dataIndex: 'studentId', title: '学生ID', width: 180, ellipsis: true },
    { dataIndex: 'teacherId', title: '老师ID', width: 180, ellipsis: true },
    { dataIndex: 'schoolName', title: '院校', width: 150, ellipsis: true },
    { dataIndex: 'major', title: '专业', width: 130, ellipsis: true },
    { dataIndex: 'degree', title: '学位', width: 80 },
    { dataIndex: 'status', title: '状态', width: 120, type: 'tag', colorMap: STATUS_COLORS },
    { dataIndex: 'source', title: '来源', width: 80 },
    { dataIndex: 'reassignCount', title: '改派次数', width: 80 },
    { dataIndex: 'submittedAt', title: '提交时间', width: 165, type: 'datetime' },
    { dataIndex: 'firstResponseAt', title: '首次响应', width: 165, type: 'datetime' },
    { dataIndex: 'acceptedAt', title: '接受时间', width: 165, type: 'datetime' },
    { dataIndex: 'completedAt', title: '完成时间', width: 165, type: 'datetime' },
  ],
  actions: [
    {
      key: 'reassign',
      label: '改派',
      primary: true,
      visible: (r) => !['completed', 'cancelled', 'rejected', 'closed'].includes(r.status),
      fields: [
        { key: 'teacherId', label: '新老师 ID', required: true, placeholder: '19 位数字 ID（文本）', span: 12 },
        { key: 'reason', label: '改派原因', type: 'textarea', span: 24 },
      ],
      path: '/shlx/appointments/{id}/reassign',
      body: (_r, v) => ({ teacherId: String(v.teacherId).trim(), reason: v.reason || '管理端改派' }),
      successMsg: '已改派并进入待响应',
    },
    {
      key: 'close',
      label: '关闭',
      danger: true,
      visible: (r) => !['completed', 'cancelled', 'closed'].includes(r.status),
      fields: [{ key: 'reason', label: '关闭原因', type: 'textarea', required: true, span: 24 }],
      path: '/shlx/appointments/{id}/close',
      body: (_r, v) => ({ reason: v.reason }),
      successMsg: '已关闭',
    },
    {
      key: 'remind',
      label: '催办',
      visible: (r) => !['completed', 'cancelled', 'rejected', 'closed'].includes(r.status),
      confirm: '确认向该预约的老师/学生发送催办提醒？',
      path: '/shlx/appointments/{id}/remind',
      successMsg: '已发送催办提醒',
    },
  ],
  note: '详情抽屉可查看预约完整申请信息与预约操作日志（改派/关闭/催办记录）。',
};

// ---------------- 3. 线索池 ----------------
const leads: ShlxResource = {
  key: 'leads',
  label: '线索池',
  listPath: '/shlx/leads',
  rowKey: 'id',
  filters: [
    { key: 'keyword', placeholder: '姓名 / 手机号' },
    { key: 'status', type: 'select', options: LEAD_STATUS_OPTIONS, placeholder: '线索状态' },
    { key: 'source', type: 'select', options: LEAD_SOURCE_OPTIONS, placeholder: '来源' },
    { key: 'assigneeId', placeholder: '跟进人 ID', width: 190 },
  ],
  columns: [
    { dataIndex: 'id', title: '线索ID', width: 190, ellipsis: true },
    { dataIndex: 'name', title: '姓名', width: 110 },
    { dataIndex: 'phoneMask', title: '手机号', width: 130 },
    { dataIndex: 'targetUniversity', title: '目标院校', width: 170, ellipsis: true },
    { dataIndex: 'source', title: '来源', width: 130 },
    { dataIndex: 'status', title: '状态', width: 100, type: 'tag', colorMap: STATUS_COLORS },
    { dataIndex: 'assigneeId', title: '跟进人', width: 180, ellipsis: true },
    { dataIndex: 'remark', title: '备注', ellipsis: true },
    { dataIndex: 'contactedAt', title: '最近联系', width: 165, type: 'datetime' },
    { dataIndex: 'createdAt', title: '创建时间', width: 165, type: 'datetime' },
  ],
  actions: [
    {
      key: 'assign',
      label: '分配',
      primary: true,
      visible: (r) => !['converted', 'lost', 'invalid'].includes(r.status),
      fields: [{ key: 'assigneeId', label: '跟进人 ID', required: true, placeholder: '19 位数字 ID（文本）', span: 12 }],
      path: '/shlx/leads/{id}/assign',
      body: (_r, v) => ({ assigneeId: String(v.assigneeId).trim() }),
      successMsg: '已分配',
    },
    {
      key: 'follow',
      label: '跟进记录',
      visible: (r) => !['converted', 'lost', 'invalid'].includes(r.status),
      fields: [
        { key: 'content', label: '跟进内容', type: 'textarea', required: true, span: 24 },
        { key: 'nextFollowAt', label: '下次跟进时间', type: 'datetime', span: 12 },
      ],
      path: '/shlx/leads/{id}/follow',
      body: (_r, v) => ({
        content: v.content,
        ...(v.nextFollowAt ? { nextFollowAt: v.nextFollowAt } : {}),
      }),
      successMsg: '跟进已记录',
    },
    {
      key: 'status',
      label: '更新状态',
      visible: (r) => !['converted', 'lost', 'invalid'].includes(r.status),
      fields: [
        {
          key: 'status',
          label: '目标状态',
          type: 'select',
          required: true,
          default: 'contacted',
          options: LEAD_STATUS_OPTIONS,
        },
      ],
      path: '/shlx/leads/{id}/status',
      body: (_r, v) => ({ status: v.status }),
      successMsg: '状态已更新',
    },
  ],
  note: '详情抽屉可查看线索全部字段与跟进记录（follows）。',
};

// ---------------- 4. 学生实名审核 ----------------
const studentCerts: ShlxResource = {
  key: 'certifications-students',
  label: '学生实名审核',
  listPath: '/shlx/certifications/students',
  rowKey: 'certId',
  filters: [
    { key: 'keyword', placeholder: '昵称 / 姓名' },
    { key: 'userId', placeholder: '用户 ID', width: 190 },
    { key: 'status', type: 'select', options: CERT_STATUS_OPTIONS, placeholder: '审核状态' },
    { key: 'rejectCode', placeholder: '驳回编码' },
  ],
  columns: [
    { dataIndex: 'certId', title: '认证ID', width: 190, ellipsis: true },
    { dataIndex: 'userId', title: '用户ID', width: 180, ellipsis: true },
    { dataIndex: 'userNickname', title: '昵称', width: 120 },
    { dataIndex: 'realNameMasked', title: '姓名（掩码）', width: 130 },
    { dataIndex: 'idNoMasked', title: '证件号（掩码）', width: 170 },
    { dataIndex: 'status', title: '状态', width: 100, type: 'tag', colorMap: STATUS_COLORS },
    { dataIndex: 'attemptNo', title: '提交次数', width: 80 },
    { dataIndex: 'rejectCode', title: '驳回编码', width: 130 },
    { dataIndex: 'rejectReason', title: '驳回说明', ellipsis: true },
    { dataIndex: 'submittedAt', title: '提交时间', width: 165, type: 'datetime' },
    { dataIndex: 'reviewedAt', title: '审核时间', width: 165, type: 'datetime' },
  ],
  actions: [
    {
      key: 'approve',
      label: '通过',
      primary: true,
      visible: (r) => r.status === 'pending',
      confirm: '确认通过该学生实名认证？',
      path: '/shlx/certifications/students/{certId}/review',
      body: { action: 'APPROVE' },
      successMsg: '已通过',
    },
    {
      key: 'reject',
      label: '驳回',
      danger: true,
      visible: (r) => r.status === 'pending',
      fields: CERT_REVIEW_FIELDS,
      path: '/shlx/certifications/students/{certId}/review',
      body: (_r, v) => ({ action: 'REJECT', rejectCode: v.rejectCode, rejectReason: v.rejectReason }),
      successMsg: '已驳回',
    },
  ],
};

// ---------------- 5. 教师入驻审核 ----------------
const teacherCerts: ShlxResource = {
  key: 'certifications-teachers',
  label: '教师入驻审核',
  listPath: '/shlx/certifications/teachers',
  rowKey: 'certId',
  filters: [
    { key: 'keyword', placeholder: '昵称 / 姓名 / 院校' },
    { key: 'userId', placeholder: '用户 ID', width: 190 },
    { key: 'status', type: 'select', options: CERT_STATUS_OPTIONS, placeholder: '总状态' },
    {
      key: 'realnameStatus',
      type: 'select',
      placeholder: '实名状态',
      options: CERT_STATUS_OPTIONS,
    },
    {
      key: 'educationStatus',
      type: 'select',
      placeholder: '学历状态',
      options: CERT_STATUS_OPTIONS,
    },
  ],
  columns: [
    { dataIndex: 'certId', title: '认证ID', width: 190, ellipsis: true },
    { dataIndex: 'userId', title: '用户ID', width: 180, ellipsis: true },
    { dataIndex: 'userNickname', title: '昵称', width: 120 },
    { dataIndex: 'realNameMasked', title: '姓名（掩码）', width: 130 },
    { dataIndex: 'school', title: '毕业院校', width: 160, ellipsis: true },
    { dataIndex: 'degree', title: '学位', width: 90 },
    { dataIndex: 'realnameStatus', title: '实名', width: 90, type: 'tag', colorMap: STATUS_COLORS },
    { dataIndex: 'educationStatus', title: '学历', width: 90, type: 'tag', colorMap: STATUS_COLORS },
    { dataIndex: 'status', title: '总状态', width: 100, type: 'tag', colorMap: STATUS_COLORS },
    { dataIndex: 'rejectReason', title: '驳回说明', ellipsis: true },
    { dataIndex: 'submittedAt', title: '提交时间', width: 165, type: 'datetime' },
    { dataIndex: 'reviewedAt', title: '审核时间', width: 165, type: 'datetime' },
  ],
  actions: [
    {
      key: 'approve',
      label: '通过',
      primary: true,
      visible: (r) => r.status === 'pending',
      confirm: '确认通过该教师入驻审核？通过后将自动开通名师主页与预约。',
      path: '/shlx/certifications/teachers/{certId}/review',
      body: { action: 'APPROVE' },
      successMsg: '已通过',
    },
    {
      key: 'reject',
      label: '驳回',
      danger: true,
      visible: (r) => r.status === 'pending',
      fields: CERT_REVIEW_FIELDS,
      path: '/shlx/certifications/teachers/{certId}/review',
      body: (_r, v) => ({ action: 'REJECT', rejectCode: v.rejectCode, rejectReason: v.rejectReason }),
      successMsg: '已驳回',
    },
  ],
};

// ---------------- 6. 教师资料变更 ----------------
const teacherChanges: ShlxResource = {
  key: 'teacher-changes',
  label: '教师资料变更',
  listPath: '/shlx/certifications/teacher-changes',
  rowKey: 'changeId',
  detailPath: false,
  filters: [
    { key: 'keyword', placeholder: '教师姓名' },
    { key: 'teacherId', placeholder: '教师 ID', width: 190 },
    { key: 'status', type: 'select', options: CERT_STATUS_OPTIONS, placeholder: '审核状态' },
  ],
  columns: [
    { dataIndex: 'changeId', title: '变更单ID', width: 190, ellipsis: true },
    { dataIndex: 'teacherId', title: '教师ID', width: 180, ellipsis: true },
    { dataIndex: 'teacherName', title: '教师姓名', width: 120 },
    {
      dataIndex: 'changedFields',
      title: '变更字段',
      width: 200,
      render: (r) => (Array.isArray(r.changedFields) ? r.changedFields.join('、') : r.changedFields || '—'),
    },
    { dataIndex: 'status', title: '状态', width: 100, type: 'tag', colorMap: STATUS_COLORS },
    { dataIndex: 'rejectReason', title: '驳回原因', ellipsis: true },
    { dataIndex: 'reviewerId', title: '审核人', width: 160, ellipsis: true },
    { dataIndex: 'createdAt', title: '提交时间', width: 165, type: 'datetime' },
    { dataIndex: 'reviewedAt', title: '审核时间', width: 165, type: 'datetime' },
  ],
  actions: [
    {
      key: 'approve',
      label: '通过',
      primary: true,
      visible: (r) => r.status === 'pending',
      confirm: '确认通过该资料变更？通过后新资料将覆盖教师主页。',
      path: '/shlx/certifications/teacher-changes/{changeId}/review',
      body: { action: 'APPROVE' },
      successMsg: '已通过并生效',
    },
    {
      key: 'reject',
      label: '驳回',
      danger: true,
      visible: (r) => r.status === 'pending',
      fields: [
        { key: 'rejectReason', label: '驳回原因', type: 'textarea', required: true, span: 24 },
      ],
      path: '/shlx/certifications/teacher-changes/{changeId}/review',
      body: (_r, v) => ({ action: 'REJECT', rejectReason: v.rejectReason }),
      successMsg: '已驳回',
    },
  ],
  note: '该模块无独立详情接口；变更前/后快照（beforeJson/afterJson）可在列表接口返回中查看。驳回仅需驳回说明。',
};

// ---------------- 7. Offer 墙审核 ----------------
const offers: ShlxResource = {
  key: 'offers',
  label: 'Offer墙审核',
  listPath: '/shlx/offers',
  rowKey: 'offerId',
  detailPath: false,
  filters: [
    { key: 'keyword', placeholder: '教师 / 院校名称' },
    { key: 'teacherId', placeholder: '教师 ID', width: 190 },
    { key: 'universityId', placeholder: '院校 ID', width: 190 },
    { key: 'admissionYear', placeholder: '入学年份（如 2026）', width: 140 },
    {
      key: 'status',
      type: 'select',
      options: [
        { label: '待审核 pending', value: 'pending' },
        { label: '已通过 approved', value: 'approved' },
        { label: '已驳回 rejected', value: 'rejected' },
        { label: '已下架 removed', value: 'removed' },
      ],
      placeholder: '审核状态',
    },
  ],
  columns: [
    { dataIndex: 'offerId', title: 'OfferID', width: 190, ellipsis: true },
    { dataIndex: 'teacherName', title: '教师', width: 120 },
    { dataIndex: 'universityName', title: '院校', width: 170, ellipsis: true },
    { dataIndex: 'admissionYear', title: '入学年份', width: 90 },
    { dataIndex: 'offerCount', title: 'Offer 数', width: 90 },
    { dataIndex: 'status', title: '状态', width: 100, type: 'tag', colorMap: STATUS_COLORS },
    { dataIndex: 'rejectReason', title: '驳回/下架原因', ellipsis: true },
    { dataIndex: 'reviewerId', title: '审核人', width: 160, ellipsis: true },
    { dataIndex: 'createdAt', title: '提交时间', width: 165, type: 'datetime' },
    { dataIndex: 'reviewedAt', title: '审核时间', width: 165, type: 'datetime' },
  ],
  actions: [
    {
      key: 'approve',
      label: '通过',
      primary: true,
      visible: (r) => r.status === 'pending',
      confirm: '确认通过该 Offer 墙条目？',
      path: '/shlx/offers/{offerId}/review',
      body: { action: 'approve' },
      successMsg: '已通过',
    },
    {
      key: 'reject',
      label: '驳回',
      danger: true,
      visible: (r) => r.status === 'pending',
      fields: [{ key: 'rejectReason', label: '驳回原因', type: 'textarea', required: true, span: 24 }],
      path: '/shlx/offers/{offerId}/review',
      body: (_r, v) => ({ action: 'reject', rejectReason: v.rejectReason }),
      successMsg: '已驳回',
    },
    {
      key: 'remove',
      label: '下架',
      danger: true,
      visible: (r) => r.status === 'approved',
      fields: [{ key: 'rejectReason', label: '下架原因', type: 'textarea', required: true, span: 24 }],
      path: '/shlx/offers/{offerId}/review',
      body: (_r, v) => ({ action: 'remove', rejectReason: v.rejectReason }),
      successMsg: '已下架',
    },
  ],
  note: '仅待审核条目可通过/驳回，仅已通过条目可下架；驳回与下架均必须填写原因。',
};

// ---------------- 8. 注销申请 ----------------
const cancellations: ShlxResource = {
  key: 'cancellations',
  label: '注销申请',
  listPath: '/shlx/users/cancellations',
  rowKey: 'userId',
  detailPath: false,
  filters: [
    { key: 'keyword', placeholder: '昵称 / 用户 ID' },
    { key: 'deletionStatus', type: 'select', options: DELETE_STATUS_OPTIONS, placeholder: '注销状态' },
  ],
  columns: [
    { dataIndex: 'userId', title: '用户ID', width: 190, ellipsis: true },
    { dataIndex: 'nickname', title: '昵称', width: 130 },
    { dataIndex: 'phoneMasked', title: '手机号', width: 130 },
    { dataIndex: 'deletionStatus', title: '注销状态', width: 110, type: 'tag', colorMap: STATUS_COLORS },
    { dataIndex: 'coolingRemainingDays', title: '冷静期剩余天数', width: 130 },
    { dataIndex: 'appliedAt', title: '申请时间', width: 165, type: 'datetime' },
    { dataIndex: 'effectiveAt', title: '预计生效时间', width: 165, type: 'datetime' },
    { dataIndex: 'createdAt', title: '注册时间', width: 165, type: 'datetime' },
  ],
  note: '注销申请为只读列表（无审核/撤回接口）；冷静期到期后由系统执行注销。',
};

export const usersDomain: ShlxDomain = {
  title: '用户与预约',
  description:
    '用户列表与禁言/封禁、预约改派/关闭/催办、线索分配/跟进/状态流转、学生与教师实名认证及资料变更审核、Offer 墙审核、账号注销申请。',
  tabs: [
    users,
    appointments,
    leads,
    studentCerts,
    teacherCerts,
    teacherChanges,
    offers,
    cancellations,
  ],
};
