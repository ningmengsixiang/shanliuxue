import type { ShlxDomain, ShlxField, ShlxResource } from '../types';

/** 内容审核状态（TDD §4.13 七值；种子数据历史值为 approved，一并保留） */
const REVIEW_STATUS_OPTIONS = [
  { label: '待审核 pending', value: 'pending' },
  { label: '机审中 machine_pending', value: 'machine_pending' },
  { label: '疑似违规 suspected', value: 'suspected' },
  { label: '人工通过 manual_passed', value: 'manual_passed' },
  { label: '已通过 passed', value: 'passed' },
  { label: '已通过（历史） approved', value: 'approved' },
  { label: '已驳回 rejected', value: 'rejected' },
  { label: '已下架 taken_down', value: 'taken_down' },
  { label: '申诉中 appealing', value: 'appealing' },
  { label: '已恢复 restored', value: 'restored' },
];

const CATEGORY_OPTIONS = [
  { label: '准备阶段 PREPARE', value: 'PREPARE' },
  { label: '专业选择 MAJOR', value: 'MAJOR' },
  { label: '兴趣分享 HOBBY', value: 'HOBBY' },
  { label: '申请经验 application', value: 'application' },
];

const REVIEW_COLORS: Record<string, string> = {
  pending: 'orange',
  machine_pending: 'orange',
  suspected: 'orange',
  appealing: 'orange',
  approved: 'green',
  passed: 'green',
  manual_passed: 'green',
  restored: 'blue',
  rejected: 'red',
  taken_down: 'red',
  published: 'green',
  offline: 'default',
  enabled: 'green',
  disabled: 'red',
  valid: 'green',
  handled: 'green',
  invalid: 'red',
  rejected_report: 'red',
};

/** 下架表单：reasonCode 必填（≤32），remark 按运营要求一并填写（≤255） */
const TAKEDOWN_FIELDS: ShlxField[] = [
  {
    key: 'reasonCode',
    label: '下架原因编码 reasonCode',
    required: true,
    placeholder: '如 spam / abuse / false_info / impersonation（≤32 字符）',
    span: 12,
  },
  {
    key: 'remark',
    label: '下架备注 remark',
    type: 'textarea',
    required: true,
    span: 24,
  },
];

/** 构造单条审核请求体（携带乐观锁 expectedReviewStatus，取自行当前状态） */
function moderateBody(action: string) {
  return (r: any, v: Record<string, any>) => ({
    action,
    expectedReviewStatus: r.reviewStatus,
    ...(action === 'take_down'
      ? { reasonCode: v.reasonCode, remark: v.remark }
      : {}),
  });
}

// ---------------- 1. 帖子 ----------------
const posts: ShlxResource = {
  key: 'posts',
  label: '帖子',
  listPath: '/shlx/posts',
  rowKey: 'postId',
  filters: [
    { key: 'keyword', placeholder: '标题 / 正文关键词' },
    { key: 'reviewStatus', type: 'select', options: REVIEW_STATUS_OPTIONS, placeholder: '审核状态' },
    { key: 'categoryCode', type: 'select', options: CATEGORY_OPTIONS, placeholder: '分类' },
    {
      key: 'isFeatured',
      type: 'select',
      options: [
        { label: '已加精 true', value: 'true' },
        { label: '未加精 false', value: 'false' },
      ],
      placeholder: '是否加精',
    },
  ],
  columns: [
    { dataIndex: 'postId', title: '帖子ID', width: 190, ellipsis: true },
    { dataIndex: 'title', title: '标题', width: 260, ellipsis: true },
    { dataIndex: 'categoryCode', title: '分类', width: 110 },
    { dataIndex: 'reviewStatus', title: '审核状态', width: 120, type: 'tag', colorMap: REVIEW_COLORS },
    { dataIndex: 'status', title: '上下架', width: 90, type: 'tag', colorMap: REVIEW_COLORS },
    { dataIndex: 'isFeatured', title: '加精', width: 70, type: 'boolean' },
    {
      dataIndex: 'author',
      title: '作者',
      width: 120,
      render: (r) => r.author?.nickname || r.author?.userId || '—',
    },
    { dataIndex: 'likeCount', title: '赞', width: 70 },
    { dataIndex: 'commentCount', title: '评论', width: 70 },
    { dataIndex: 'createdAt', title: '发布时间', width: 165, type: 'datetime' },
  ],
  batch: {
    actions: [
      {
        key: 'batch-pass',
        label: '批量通过',
        primary: true,
        path: '/shlx/posts/batch-moderate',
        successMsg: '批量通过完成',
      },
      {
        key: 'batch-takedown',
        label: '批量下架',
        danger: true,
        path: '/shlx/posts/batch-moderate',
        fields: TAKEDOWN_FIELDS,
        successMsg: '批量下架完成',
      },
    ],
    // 批量接口体为 { postIds: [...], action, reasonCode?, remark? }；
    // 批量逐条审核，expectedReviewStatus 无法按行携带，后端在为空时跳过乐观锁校验。
    buildBody: (keys, values) => ({
      postIds: keys,
      action: values.reasonCode ? 'take_down' : 'pass',
      ...values,
    }),
  },
  actions: [
    {
      key: 'pass',
      label: '通过',
      primary: true,
      visible: (r) =>
        ['pending', 'machine_pending', 'suspected', 'rejected', 'appealing'].includes(r.reviewStatus),
      path: '/shlx/posts/{postId}/moderate',
      body: moderateBody('pass'),
      successMsg: '已通过',
    },
    {
      key: 'take-down',
      label: '下架',
      danger: true,
      visible: (r) => r.status !== 'offline' && r.reviewStatus !== 'taken_down',
      fields: TAKEDOWN_FIELDS,
      path: '/shlx/posts/{postId}/moderate',
      body: moderateBody('take_down'),
      successMsg: '已下架',
    },
    {
      key: 'restore',
      label: '恢复',
      visible: (r) => r.reviewStatus === 'taken_down' || r.status === 'offline',
      confirm: '确认恢复该帖子？恢复后状态变为已发布。',
      path: '/shlx/posts/{postId}/moderate',
      body: moderateBody('restore'),
      successMsg: '已恢复',
    },
    {
      key: 'feature',
      label: '加精',
      visible: (r) => !r.isFeatured,
      confirm: '确认加精该帖子？',
      path: '/shlx/posts/{postId}/feature',
      body: { isFeatured: true },
      successMsg: '已加精',
    },
    {
      key: 'unfeature',
      label: '取消加精',
      visible: (r) => !!r.isFeatured,
      confirm: '确认取消加精？',
      path: '/shlx/posts/{postId}/feature',
      body: { isFeatured: false },
      successMsg: '已取消加精',
    },
  ],
  note: '下架必须填写 reasonCode 与备注；批量审核单次最多 100 条，接口按条返回成功/失败结果。审核记录（reviewLogs）随帖子详情返回，在详情抽屉中以 JSON 展示。',
};

// ---------------- 2. 评论 ----------------
const comments: ShlxResource = {
  key: 'comments',
  label: '评论',
  listPath: '/shlx/comments',
  rowKey: 'commentId',
  detailPath: false,
  filters: [
    { key: 'keyword', placeholder: '评论内容' },
    { key: 'postId', placeholder: '所属帖子 ID', width: 190 },
    { key: 'authorId', placeholder: '作者用户 ID', width: 190 },
    { key: 'reviewStatus', type: 'select', options: REVIEW_STATUS_OPTIONS, placeholder: '审核状态' },
  ],
  columns: [
    { dataIndex: 'commentId', title: '评论ID', width: 190, ellipsis: true },
    { dataIndex: 'postTitle', title: '所属帖子', width: 220, ellipsis: true },
    {
      dataIndex: 'author',
      title: '作者',
      width: 120,
      render: (r) => r.author?.nickname || r.author?.userId || '—',
    },
    { dataIndex: 'content', title: '内容', ellipsis: true },
    { dataIndex: 'likeCount', title: '赞', width: 70 },
    { dataIndex: 'reviewStatus', title: '审核状态', width: 110, type: 'tag', colorMap: REVIEW_COLORS },
    { dataIndex: 'status', title: '状态', width: 90, type: 'tag', colorMap: REVIEW_COLORS },
    { dataIndex: 'createdAt', title: '时间', width: 165, type: 'datetime' },
  ],
  actions: [
    {
      key: 'pass',
      label: '通过',
      primary: true,
      visible: (r) => ['pending', 'machine_pending', 'suspected', 'rejected'].includes(r.reviewStatus),
      path: '/shlx/comments/{commentId}/moderate',
      body: moderateBody('pass'),
      successMsg: '已通过',
    },
    {
      key: 'take-down',
      label: '下架',
      danger: true,
      visible: (r) => r.status !== 'offline' && r.reviewStatus !== 'taken_down',
      fields: TAKEDOWN_FIELDS,
      path: '/shlx/comments/{commentId}/moderate',
      body: moderateBody('take_down'),
      successMsg: '已下架',
    },
    {
      key: 'restore',
      label: '恢复',
      visible: (r) => r.reviewStatus === 'taken_down' || r.status === 'offline',
      path: '/shlx/comments/{commentId}/moderate',
      body: moderateBody('restore'),
      successMsg: '已恢复',
    },
  ],
};

// ---------------- 3. 院校讨论 ----------------
const discussions: ShlxResource = {
  key: 'discussions',
  label: '院校讨论',
  listPath: '/shlx/discussions',
  rowKey: 'discussionId',
  detailPath: false,
  filters: [
    { key: 'keyword', placeholder: '标题 / 正文' },
    { key: 'universityId', placeholder: '院校 ID', width: 190 },
    { key: 'categoryCode', type: 'select', options: CATEGORY_OPTIONS, placeholder: '分类' },
    { key: 'reviewStatus', type: 'select', options: REVIEW_STATUS_OPTIONS, placeholder: '审核状态' },
  ],
  columns: [
    { dataIndex: 'discussionId', title: '讨论ID', width: 190, ellipsis: true },
    { dataIndex: 'universityName', title: '院校', width: 150, ellipsis: true },
    { dataIndex: 'title', title: '标题', width: 260, ellipsis: true },
    {
      dataIndex: 'author',
      title: '作者',
      width: 120,
      render: (r) => r.author?.nickname || r.author?.userId || '—',
    },
    { dataIndex: 'categoryCode', title: '分类', width: 110 },
    { dataIndex: 'likeCount', title: '赞', width: 70 },
    { dataIndex: 'commentCount', title: '回复', width: 70 },
    { dataIndex: 'reviewStatus', title: '审核状态', width: 110, type: 'tag', colorMap: REVIEW_COLORS },
    { dataIndex: 'createdAt', title: '时间', width: 165, type: 'datetime' },
  ],
  actions: [
    {
      key: 'pass',
      label: '通过',
      primary: true,
      visible: (r) => ['pending', 'machine_pending', 'suspected', 'rejected'].includes(r.reviewStatus),
      path: '/shlx/discussions/{discussionId}/moderate',
      body: moderateBody('pass'),
      successMsg: '已通过',
    },
    {
      key: 'take-down',
      label: '下架',
      danger: true,
      visible: (r) => r.status !== 'offline' && r.reviewStatus !== 'taken_down',
      fields: TAKEDOWN_FIELDS,
      path: '/shlx/discussions/{discussionId}/moderate',
      body: moderateBody('take_down'),
      successMsg: '已下架',
    },
    {
      key: 'restore',
      label: '恢复',
      visible: (r) => r.reviewStatus === 'taken_down' || r.status === 'offline',
      path: '/shlx/discussions/{discussionId}/moderate',
      body: moderateBody('restore'),
      successMsg: '已恢复',
    },
  ],
};

// ---------------- 4. 敏感词 ----------------
const sensitiveWords: ShlxResource = {
  key: 'sensitive-words',
  label: '敏感词',
  listPath: '/shlx/sensitive-words',
  rowKey: 'wordId',
  filters: [
    { key: 'keyword', placeholder: '敏感词' },
    {
      key: 'level',
      type: 'select',
      options: [
        { label: '拦截 block', value: 'block' },
        { label: '送审 review', value: 'review' },
        { label: '替换 replace', value: 'replace' },
      ],
      placeholder: '处置级别',
    },
    { key: 'category', placeholder: '分类（如广告营销）' },
    {
      key: 'status',
      type: 'select',
      options: [
        { label: '启用 enabled', value: 'enabled' },
        { label: '停用 disabled', value: 'disabled' },
      ],
      placeholder: '状态',
    },
  ],
  columns: [
    { dataIndex: 'wordId', title: 'ID', width: 190, ellipsis: true },
    { dataIndex: 'word', title: '敏感词', width: 160 },
    { dataIndex: 'level', title: '级别', width: 100, type: 'tag', colorMap: { block: 'red', review: 'orange', replace: 'blue' } },
    { dataIndex: 'category', title: '分类', width: 140 },
    { dataIndex: 'status', title: '状态', width: 90, type: 'tag', colorMap: REVIEW_COLORS },
    { dataIndex: 'createdBy', title: '创建人', width: 120 },
    { dataIndex: 'createdAt', title: '创建时间', width: 165, type: 'datetime' },
    { dataIndex: 'updatedAt', title: '更新时间', width: 165, type: 'datetime' },
  ],
  create: {
    label: '敏感词',
    fields: [
      { key: 'word', label: '敏感词', required: true, span: 12, placeholder: '≤100 字符' },
      {
        key: 'level',
        label: '处置级别',
        type: 'select',
        required: true,
        default: 'review',
        options: [
          { label: '拦截 block（发布即失败）', value: 'block' },
          { label: '送审 review', value: 'review' },
          { label: '替换 replace（替换为星号）', value: 'replace' },
        ],
      },
      { key: 'category', label: '分类', required: true, span: 12, placeholder: '如 广告营销 / 联系方式' },
      {
        key: 'status',
        label: '状态',
        type: 'select',
        default: 'enabled',
        options: [
          { label: '启用 enabled', value: 'enabled' },
          { label: '停用 disabled', value: 'disabled' },
        ],
      },
    ],
  },
  edit: {
    fields: [
      { key: 'word', label: '敏感词', required: true, span: 12 },
      {
        key: 'level',
        label: '处置级别',
        type: 'select',
        required: true,
        options: [
          { label: '拦截 block', value: 'block' },
          { label: '送审 review', value: 'review' },
          { label: '替换 replace', value: 'replace' },
        ],
      },
      { key: 'category', label: '分类', required: true, span: 12 },
      {
        key: 'status',
        label: '状态',
        type: 'select',
        options: [
          { label: '启用 enabled', value: 'enabled' },
          { label: '停用 disabled', value: 'disabled' },
        ],
      },
    ],
  },
  remove: { confirm: '确认删除该敏感词？' },
  toolbar: [
    {
      key: 'import',
      label: '批量导入',
      fields: [
        {
          key: 'items',
          label: '敏感词数组 JSON（每项含 word/level/category，可选 status）',
          type: 'json',
          required: true,
          span: 24,
          rows: 12,
          default: [
            { word: '示例违禁词', level: 'block', category: '违禁内容', status: 'enabled' },
          ],
        },
        {
          key: 'duplicateStrategy',
          label: '重复词策略',
          type: 'select',
          default: 'skip',
          options: [
            { label: '跳过 skip', value: 'skip' },
            { label: '覆盖 overwrite', value: 'overwrite' },
          ],
        },
      ],
      path: '/shlx/sensitive-words/import',
      body: (_r, v) => ({ items: v.items, duplicateStrategy: v.duplicateStrategy || 'skip' }),
      successMsg: '导入完成',
    },
  ],
};

// ---------------- 5. 举报 ----------------
const reports: ShlxResource = {
  key: 'reports',
  label: '举报',
  listPath: '/shlx/reports',
  rowKey: 'reportId',
  filters: [
    {
      key: 'status',
      type: 'select',
      options: [
        { label: '待处理 pending', value: 'pending' },
        { label: '成立 valid', value: 'valid' },
        { label: '不成立 invalid', value: 'invalid' },
        { label: '已处理 handled', value: 'handled' },
        { label: '已驳回 rejected', value: 'rejected' },
      ],
      placeholder: '处理状态',
    },
    {
      key: 'targetType',
      type: 'select',
      options: [
        { label: '帖子 post', value: 'post' },
        { label: '评论 comment', value: 'comment' },
        { label: '院校讨论 discussion', value: 'discussion' },
        { label: '用户 user', value: 'user' },
      ],
      placeholder: '举报对象类型',
    },
    {
      key: 'reasonCode',
      type: 'select',
      options: [
        { label: '垃圾广告 spam', value: 'spam' },
        { label: '辱骂攻击 abuse', value: 'abuse' },
        { label: '虚假信息 false_info', value: 'false_info' },
        { label: '冒充他人 impersonation', value: 'impersonation' },
      ],
      placeholder: '举报原因',
    },
  ],
  columns: [
    { dataIndex: 'reportId', title: '举报ID', width: 190, ellipsis: true },
    { dataIndex: 'targetType', title: '对象类型', width: 100 },
    { dataIndex: 'targetSummary', title: '举报内容摘要', width: 220, ellipsis: true },
    {
      dataIndex: 'reporter',
      title: '举报人',
      width: 120,
      render: (r) => r.reporter?.nickname || r.reporter?.userId || '—',
    },
    { dataIndex: 'reasonCode', title: '原因', width: 130 },
    { dataIndex: 'description', title: '描述', ellipsis: true },
    { dataIndex: 'status', title: '状态', width: 100, type: 'tag', colorMap: REVIEW_COLORS },
    { dataIndex: 'handlerName', title: '处理人', width: 110 },
    { dataIndex: 'createdAt', title: '举报时间', width: 165, type: 'datetime' },
    { dataIndex: 'handledAt', title: '处理时间', width: 165, type: 'datetime' },
  ],
  actions: [
    {
      key: 'valid',
      label: '举报成立',
      primary: true,
      visible: (r) => r.status === 'pending',
      fields: [
        { key: 'handleRemark', label: '处理备注', type: 'textarea', span: 24 },
        { key: 'linkTakedown', label: '联动下架被举报内容', type: 'switch', default: false, span: 12 },
        {
          key: 'penaltyType',
          label: '对作者处罚',
          type: 'select',
          default: 'none',
          span: 12,
          options: [
            { label: '不处罚 none', value: 'none' },
            { label: '警告 warning', value: 'warning' },
            { label: '禁言 mute', value: 'mute' },
            { label: '封禁 ban', value: 'ban' },
          ],
        },
        {
          key: 'penaltyDays',
          label: '处罚天数（禁言/限期封禁，1/7/30）',
          type: 'select',
          span: 12,
          options: [
            { label: '1 天', value: 1 },
            { label: '7 天', value: 7 },
            { label: '30 天', value: 30 },
          ],
        },
        { key: 'penaltyPermanent', label: '永久封禁（不填天数）', type: 'switch', default: false, span: 12 },
      ],
      path: '/shlx/reports/{reportId}/handle',
      body: (_r, v) => ({
        decision: 'valid',
        handleRemark: v.handleRemark || '',
        linkTakedown: !!v.linkTakedown,
        ...(v.penaltyType && v.penaltyType !== 'none'
          ? {
              penaltyType: v.penaltyType,
              ...(v.penaltyDays ? { penaltyDays: Number(v.penaltyDays) } : {}),
              penaltyPermanent: !!v.penaltyPermanent,
            }
          : {}),
      }),
      successMsg: '已判定举报成立',
    },
    {
      key: 'invalid',
      label: '不成立',
      danger: true,
      visible: (r) => r.status === 'pending',
      fields: [{ key: 'handleRemark', label: '处理备注', type: 'textarea', span: 24 }],
      path: '/shlx/reports/{reportId}/handle',
      body: (_r, v) => ({ decision: 'invalid', handleRemark: v.handleRemark || '' }),
      successMsg: '已判定不成立',
    },
  ],
};

// ---------------- 6. 申诉 ----------------
const appeals: ShlxResource = {
  key: 'appeals',
  label: '申诉',
  listPath: '/shlx/appeals',
  rowKey: 'appealId',
  detailPath: false,
  filters: [
    { key: 'keyword', placeholder: '申诉理由' },
    {
      key: 'status',
      type: 'select',
      options: [
        { label: '待复核 pending', value: 'pending' },
        { label: '已通过 approved', value: 'approved' },
        { label: '已驳回 rejected', value: 'rejected' },
      ],
      placeholder: '状态',
    },
    {
      key: 'contentType',
      type: 'select',
      options: [
        { label: '帖子 post', value: 'post' },
        { label: '评论 comment', value: 'comment' },
        { label: '院校讨论 discussion', value: 'discussion' },
      ],
      placeholder: '内容类型',
    },
  ],
  columns: [
    { dataIndex: 'appealId', title: '申诉ID', width: 190, ellipsis: true },
    { dataIndex: 'contentType', title: '内容类型', width: 100 },
    { dataIndex: 'contentSummary', title: '被申诉内容', width: 220, ellipsis: true },
    {
      dataIndex: 'appellant',
      title: '申诉人',
      width: 120,
      render: (r) => r.appellant?.nickname || r.appellant?.userId || '—',
    },
    { dataIndex: 'reason', title: '申诉理由', ellipsis: true },
    { dataIndex: 'status', title: '状态', width: 100, type: 'tag', colorMap: REVIEW_COLORS },
    { dataIndex: 'reviewerName', title: '复核人', width: 110 },
    { dataIndex: 'reviewRemark', title: '复核备注', ellipsis: true },
    { dataIndex: 'createdAt', title: '申诉时间', width: 165, type: 'datetime' },
    { dataIndex: 'reviewedAt', title: '复核时间', width: 165, type: 'datetime' },
  ],
  actions: [
    {
      key: 'approve',
      label: '申诉成立（恢复）',
      primary: true,
      visible: (r) => r.status === 'pending',
      fields: [{ key: 'reviewRemark', label: '复核备注', type: 'textarea', span: 24 }],
      path: '/shlx/appeals/{appealId}/review',
      body: (_r, v) => ({ decision: 'approve', reviewRemark: v.reviewRemark || '' }),
      successMsg: '申诉成立，内容已恢复',
    },
    {
      key: 'reject',
      label: '驳回申诉',
      danger: true,
      visible: (r) => r.status === 'pending',
      fields: [{ key: 'reviewRemark', label: '复核备注', type: 'textarea', span: 24 }],
      path: '/shlx/appeals/{appealId}/review',
      body: (_r, v) => ({ decision: 'reject', reviewRemark: v.reviewRemark || '' }),
      successMsg: '已驳回申诉',
    },
  ],
  note: '复核通过后系统会自动恢复对应帖子/评论/讨论；仅 pending 申诉可复核。',
};

// ---------------- 7. 城市分发配置（无 shlx GET 接口的变通配置） ----------------
const DEFAULT_CITY_CONFIG = JSON.stringify(
  { cityFirstSort: true, cities: [{ code: '310000', name: '上海' }] },
  null,
  2,
);

const cityConfig: ShlxResource = {
  key: 'city-config',
  label: '城市分发配置',
  // 后端仅提供 PUT /shlx/ugc/city-config（GET 返回 405），无列表/详情接口。
  // 这里借用系统参数只读 GET 作为列表占位（返回非数组，表格为空且不报错），
  // 实际查看/编辑通过顶部 toolbar 自定义 run 完成（读取 sys_config 后弹窗 JSON 编辑并 PUT）。
  listPath: '/system/config/configKey/shlx.ugc.city_config',
  detailPath: false,
  columns: [],
  note: '后端未提供城市分发配置的 GET 接口（GET /shlx/ugc/city-config 返回 405）。点击「查看/编辑城市配置」可读取系统参数 shlx.ugc.city_config 的当前 JSON，修改后通过 PUT /shlx/ugc/city-config 保存。必填：cityFirstSort（布尔）、cities（数组，元素含 code/name）。',
  toolbar: [
    {
      key: 'edit-city-config',
      label: '查看/编辑城市配置',
      primary: true,
      run: async (ctx) => {
        let initialJson = DEFAULT_CITY_CONFIG;
        try {
          const res: any = await ctx.get('/system/config/configKey/shlx.ugc.city_config');
          const raw = res?.data ?? res;
          const value = typeof raw === 'string' ? raw : raw?.configValue;
          if (value) initialJson = value;
        } catch {
          // 读取失败时使用默认模板，保存仍可正常进行
        }
        ctx.openFields(
          '城市分发配置（PUT /shlx/ugc/city-config）',
          [
            {
              key: 'json',
              label: '配置 JSON',
              type: 'json',
              required: true,
              span: 24,
              rows: 16,
              help: 'cityFirstSort 为布尔值；cities 为城市数组，每项含 code、name。',
            },
          ],
          { json: initialJson },
          async (values) => {
            let body: any;
            try {
              body = JSON.parse(values.json);
            } catch (error: any) {
              ctx.message.error(`JSON 格式错误：${error?.message || ''}`);
              throw error;
            }
            if (typeof body.cityFirstSort !== 'boolean' || !Array.isArray(body.cities)) {
              ctx.message.error('cityFirstSort 必须为布尔值，且 cities 必须为数组');
              throw new Error('invalid city config');
            }
            await ctx.put('/shlx/ugc/city-config', body);
            ctx.message.success('城市分发配置已保存');
          },
        );
      },
    },
  ],
};

export const communityDomain: ShlxDomain = {
  title: '社区审核',
  description:
    '帖子/评论/院校讨论审核（通过、下架、恢复、加精、批量审核）、敏感词 CRUD 与批量导入、举报处理与联动处罚、申诉复核、城市分发配置。',
  tabs: [
    posts,
    comments,
    discussions,
    sensitiveWords,
    reports,
    appeals,
    cityConfig,
  ],
};
