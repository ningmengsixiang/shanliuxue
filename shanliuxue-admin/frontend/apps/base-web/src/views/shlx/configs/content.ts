import type { ShlxDomain, ShlxField, ShlxResource, ShlxRowAction } from '../types';

/** 常用状态选项 */
const STATUS_OPTIONS = [
  { label: '已发布 published', value: 'published' },
  { label: '草稿 draft', value: 'draft' },
  { label: '已下线 offline', value: 'offline' },
];

const STATUS_COLORS: Record<string, string> = {
  draft: 'default',
  offline: 'default',
  published: 'green',
  pending: 'orange',
  approved: 'green',
  rejected: 'red',
  taken_down: 'red',
  enabled: 'green',
  disabled: 'red',
  confirmed: 'green',
  none: 'default',
};

const ENABLED_OPTIONS = [
  { label: '启用 enabled', value: 'enabled' },
  { label: '停用 disabled', value: 'disabled' },
];

const ENABLED_INT_OPTIONS = [
  { label: '启用（1）', value: 1 },
  { label: '停用（0）', value: 0 },
];

/**
 * 全量编辑行操作（PUT 提交完整表单）。
 *
 * 背景：ResourcePanel 内置「编辑」只提交 changedPayload（相对列表/详情原值的 diff），
 * 而 topics / service-plans / lectures 后端 update 是全量校验（name/title/durationSeconds
 * 等必填，缺失即 40001），只改单个字段时内置编辑会失败。
 * 这里用带 fields + prefill 的行 action：弹窗提交全部字段，等价全量更新。
 */
function fullEditAction(path: string, fields: ShlxField[], label = '编辑'): ShlxRowAction {
  return {
    key: 'edit-full',
    label,
    method: 'PUT',
    path,
    fields,
    prefill: (record) => ({ ...(record || {}) }),
    successMsg: '保存成功',
  };
}

// ---------------- 院校库 ----------------
const universities: ShlxResource = {
  key: 'universities',
  label: '院校库',
  listPath: '/shlx/universities',
  rowKey: 'id',
  filters: [
    { key: 'keyword', placeholder: '院校名称 / 别名' },
    { key: 'status', options: STATUS_OPTIONS, type: 'select' },
    { key: 'countryCode', placeholder: '国家代码（如 US）' },
  ],
  columns: [
    { dataIndex: 'cnName', title: '中文名', width: 170 },
    { dataIndex: 'enName', title: '英文名', width: 210 },
    { dataIndex: 'countryCode', title: '国家', width: 80 },
    { dataIndex: 'city', title: '城市', width: 100 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 100, colorMap: STATUS_COLORS },
    { dataIndex: 'sortWeight', title: '排序', width: 70 },
    { dataIndex: 'browseCount', title: '浏览', width: 70 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: {
    label: '院校草稿',
    fields: [
      { key: 'cnName', label: '中文名', required: true },
      { key: 'enName', label: '英文名', required: true },
      { key: 'abbreviation', label: '简称' },
      { key: 'aliases', label: '别名（逗号分隔）' },
      { key: 'countryCode', label: '国家代码', required: true, placeholder: '如 US / AU / HK' },
      { key: 'province', label: '省/州' },
      { key: 'city', label: '城市' },
      { key: 'sortWeight', label: '排序权重', type: 'number', default: 10 },
      { key: 'introRich', label: '院校简介', type: 'richtext', span: 24 },
    ],
  },
  edit: {
    fields: [
      { key: 'cnName', label: '中文名' },
      { key: 'enName', label: '英文名' },
      { key: 'abbreviation', label: '简称' },
      { key: 'aliases', label: '别名' },
      { key: 'countryCode', label: '国家代码' },
      { key: 'province', label: '省/州' },
      { key: 'city', label: '城市' },
      { key: 'sortWeight', label: '排序权重', type: 'number' },
      { key: 'introRich', label: '院校简介', type: 'richtext', span: 24 },
    ],
  },
  actions: [
    {
      key: 'publish',
      label: '发布',
      primary: true,
      confirm: '确认发布该院校？发布后 App 端可见。',
      path: '/shlx/universities/{id}/publish',
      successMsg: '已发布',
      visible: (r) => r.status !== 'published',
    },
    {
      key: 'offline',
      label: '下线',
      danger: true,
      confirm: '确认下线该院校？下线后 App 端不再展示。',
      path: '/shlx/universities/{id}/offline',
      successMsg: '已下线',
      visible: (r) => r.status === 'published',
    },
  ],
  toolbar: [
    {
      key: 'import',
      label: '批量导入',
      fields: [
        {
          key: 'items',
          label: '院校列表 JSON（数组，每项含 cnName/enName/countryCode）',
          type: 'json',
          span: 24,
          required: true,
          default: [{ cnName: '新导入大学', enName: 'Imported University', countryCode: 'US' }],
        },
      ],
      path: '/shlx/universities/import',
      body: (_r, v) => v,
      successMsg: '导入完成',
    },
    {
      key: 'export',
      label: '导出院校',
      run: async (ctx) => {
        const res = await ctx.post('/shlx/universities/export', {});
        const data = res?.data ?? res;
        const url = data?.downloadUrl || data?.url;
        if (url) {
          window.open(url, '_blank');
          ctx.message.success('已生成导出文件');
        } else {
          ctx.message.success(
            `导出任务已生成：${data?.fileName || data?.taskId || ''}（共 ${data?.totalRows ?? ''} 条）`,
          );
        }
      },
    },
  ],
  subResources: [
    {
      key: 'faculties',
      label: '院系',
      kind: 'list',
      path: (p) => `/shlx/universities/${p.id}/faculties`,
      rowKey: 'id',
      columns: [
        { dataIndex: 'id', title: 'ID', width: 170 },
        { dataIndex: 'name', title: '院系名称', width: 180 },
        { dataIndex: 'enName', title: '英文名', width: 180 },
        { dataIndex: 'sort', title: '排序', width: 70 },
      ],
      add: {
        label: '新增院系',
        fields: [
          { key: 'name', label: '院系名称', required: true },
          { key: 'enName', label: '英文名' },
          { key: 'introRich', label: '简介', type: 'richtext', span: 24 },
          { key: 'sort', label: '排序', type: 'number', default: 10 },
        ],
      },
      edit: {
        fields: [
          { key: 'name', label: '院系名称' },
          { key: 'enName', label: '英文名' },
          { key: 'introRich', label: '简介', type: 'richtext', span: 24 },
          { key: 'sort', label: '排序', type: 'number' },
        ],
        path: (p, row) => `/shlx/universities/${p.id}/faculties/${row.id}`,
      },
      remove: { path: (p, row) => `/shlx/universities/${p.id}/faculties/${row.id}` },
    },
    {
      key: 'adm-bachelor',
      label: '本科招生面板',
      kind: 'object',
      path: (p) => `/shlx/universities/${p.id}/admissions/bachelor`,
      savePath: (p) => `/shlx/universities/${p.id}/admissions/bachelor`,
      hint: '本科招生面板对象（introRich / admissionRateMin / admissionRateMax / deadlineText / tuitionMinUsd 等字段，JSON 保存；首次保存会自动创建）。',
    },
    {
      key: 'adm-master',
      label: '硕士招生面板',
      kind: 'object',
      path: (p) => `/shlx/universities/${p.id}/admissions/master`,
      savePath: (p) => `/shlx/universities/${p.id}/admissions/master`,
      hint: '硕士招生面板对象（JSON 保存；首次保存会自动创建）。',
    },
    {
      key: 'rankings',
      label: '三源排名',
      kind: 'object',
      savePath: (p) => `/shlx/universities/${p.id}/rankings`,
      defaultValue: {
        items: [
          { source: 'QS', sourceId: '0', scope: 'global', regionName: 'Global', rankNo: 100, year: 2026 },
        ],
      },
      wrap: (v) => (Array.isArray(v) ? { items: v } : v),
      hint: '提交体：{"items":[{"source":"QS","sourceId":"1","scope":"global","regionName":"Global","rankNo":88,"year":2026}]}。注意：该接口仅支持 PUT 全量覆盖（无独立 GET），当前院校的排名可在上方详情字段 rankings 中查看。',
    },
  ],
  note: '院校草稿保存后需点「发布」才对 App 可见；详情抽屉内可维护院系、本科/硕士招生面板与三源排名。',
};

// ---------------- 专业库 ----------------
const majorFields: ShlxField[] = [
  { key: 'cnName', label: '专业名称', required: true },
  { key: 'enName', label: '英文名' },
  { key: 'categoryCode', label: '门类代码', placeholder: '如 COMPUTER' },
  { key: 'disciplineCode', label: '学科代码', placeholder: '如 DS' },
  { key: 'sort', label: '排序', type: 'number', default: 10 },
  { key: 'definitionRich', label: '专业定义', type: 'richtext', span: 24 },
  { key: 'employmentRich', label: '就业方向', type: 'richtext', span: 24 },
  { key: 'branchesJson', label: '分支方向（字符串数组）', type: 'json', span: 12 },
  { key: 'coursesJson', label: '核心课程（字符串数组）', type: 'json', span: 12 },
];

const majors: ShlxResource = {
  key: 'majors',
  label: '专业库',
  listPath: '/shlx/majors',
  filters: [
    { key: 'keyword', placeholder: '专业名称' },
    { key: 'status', options: STATUS_OPTIONS, type: 'select' },
  ],
  columns: [
    { dataIndex: 'cnName', title: '专业', width: 170 },
    { dataIndex: 'enName', title: '英文名', width: 190 },
    { dataIndex: 'categoryCode', title: '门类', width: 110 },
    { dataIndex: 'disciplineCode', title: '学科', width: 100 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 100, colorMap: STATUS_COLORS },
    { dataIndex: 'sort', title: '排序', width: 70 },
  ],
  create: { label: '专业', fields: majorFields },
  edit: { fields: majorFields },
  actions: [
    {
      key: 'publish',
      label: '发布',
      primary: true,
      confirm: '确认发布该专业？',
      path: '/shlx/majors/{id}/publish',
      successMsg: '已发布',
      visible: (r) => r.status !== 'published',
    },
    {
      key: 'offline',
      label: '下线',
      danger: true,
      confirm: '确认下线该专业？',
      path: '/shlx/majors/{id}/offline',
      successMsg: '已下线',
      visible: (r) => r.status === 'published',
    },
    {
      key: 'careers',
      label: '岗位薪资',
      fields: [
        {
          key: 'careers',
          label: '岗位与薪资列表（JSON 数组）',
          type: 'json',
          span: 24,
          required: true,
          default: [{ jobName: '数据分析师', avgSalaryUsd: 80000 }],
        },
      ],
      method: 'PUT',
      path: '/shlx/majors/{id}/careers',
      successMsg: '岗位薪资已保存',
    },
  ],
};

// ---------------- 录取案例 ----------------
const cases: ShlxResource = {
  key: 'cases',
  label: '录取案例',
  listPath: '/shlx/cases',
  filters: [
    { key: 'keyword', placeholder: '案例标题' },
    { key: 'status', options: STATUS_OPTIONS, type: 'select' },
  ],
  columns: [
    { dataIndex: 'title', title: '标题', width: 240 },
    { dataIndex: 'source', title: '来源', width: 90 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 100, colorMap: STATUS_COLORS },
    { dataIndex: 'rejectReason', title: '驳回原因', width: 150 },
    { dataIndex: 'likeCount', title: '赞', width: 60 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: {
    label: '案例',
    fields: [
      { key: 'title', label: '标题', required: true, span: 24 },
      { key: 'authorTeacherId', label: '作者老师ID' },
      { key: 'tagCodes', label: '标签', type: 'tags' },
      { key: 'storyRich', label: '案例故事', type: 'richtext', span: 24 },
      { key: 'analysisRich', label: '案例分析', type: 'richtext', span: 24 },
    ],
  },
  edit: {
    fields: [
      { key: 'title', label: '标题', span: 24 },
      { key: 'tagCodes', label: '标签', type: 'tags' },
      { key: 'storyRich', label: '案例故事', type: 'richtext', span: 24 },
      { key: 'analysisRich', label: '案例分析', type: 'richtext', span: 24 },
    ],
  },
  actions: [
    {
      key: 'approve',
      label: '通过',
      primary: true,
      confirm: '确认审核通过该案例？',
      path: '/shlx/cases/{id}/review',
      body: { action: 'approve' },
      successMsg: '已通过',
      visible: (r) => r.status !== 'published',
    },
    {
      key: 'reject',
      label: '驳回',
      fields: [{ key: 'reason', label: '驳回原因', required: true, span: 24 }],
      path: '/shlx/cases/{id}/review',
      body: (_r, v) => ({ action: 'reject', reason: v.reason, rejectReason: v.reason }),
      successMsg: '已驳回',
      visible: (r) => r.status !== 'rejected' && r.status !== 'published',
    },
    {
      key: 'offline',
      label: '下架',
      danger: true,
      confirm: '确认下架该案例？',
      path: '/shlx/cases/{id}/review',
      body: { action: 'offline' },
      successMsg: '已下架',
      visible: (r) => r.status === 'published',
    },
  ],
};

// ---------------- 招生项目 ----------------
const enrollmentFields: ShlxField[] = [
  { key: 'name', label: '项目名称', required: true, span: 24 },
  { key: 'universityId', label: '院校 ID' },
  { key: 'institutionId', label: '机构 ID' },
  { key: 'majorTags', label: '专业标签', type: 'tags' },
  { key: 'duration', label: '学制' },
  { key: 'tuitionText', label: '学费说明' },
  { key: 'admissionRateMin', label: '录取率下限', type: 'number' },
  { key: 'admissionRateMax', label: '录取率上限', type: 'number' },
  { key: 'deadlineText', label: '截止时间（文本）', placeholder: '如 2026-11-30' },
  { key: 'termText', label: '入学季' },
  { key: 'totalCostMinUsd', label: '总费用下限(USD)', type: 'number' },
  { key: 'totalCostMaxUsd', label: '总费用上限(USD)', type: 'number' },
  { key: 'applicationFeeUsd', label: '申请费(USD)', type: 'number' },
  { key: 'sort', label: '排序', type: 'number', default: 0 },
  { key: 'introRich', label: '项目简介', type: 'richtext', span: 24 },
];

const enrollmentProjects: ShlxResource = {
  key: 'enrollment-projects',
  label: '招生项目',
  listPath: '/shlx/enrollment-projects',
  filters: [
    { key: 'keyword', placeholder: '项目名称' },
    { key: 'status', options: STATUS_OPTIONS, type: 'select' },
    { key: 'universityId', placeholder: '院校 ID' },
    { key: 'institutionId', placeholder: '机构 ID' },
  ],
  columns: [
    { dataIndex: 'name', title: '项目名称', width: 240 },
    { dataIndex: 'universityId', title: '院校ID', width: 180 },
    { dataIndex: 'institutionId', title: '机构ID', width: 180 },
    { dataIndex: 'majorTags', title: '专业标签', type: 'json', width: 160 },
    { dataIndex: 'duration', title: '学制', width: 90 },
    { dataIndex: 'tuitionText', title: '学费', width: 180 },
    { dataIndex: 'deadlineText', title: '截止', width: 110 },
    { dataIndex: 'termText', title: '入学季', width: 110 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 90, colorMap: STATUS_COLORS },
    { dataIndex: 'sort', title: '排序', width: 60 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: { label: '招生项目', fields: enrollmentFields },
  edit: { fields: enrollmentFields },
  actions: [
    {
      key: 'publish',
      label: '发布',
      primary: true,
      confirm: '确认发布该招生项目？',
      path: '/shlx/enrollment-projects/{id}/publish',
      successMsg: '已发布',
      visible: (r) => r.status !== 'published',
    },
    {
      key: 'offline',
      label: '下线',
      danger: true,
      confirm: '确认下线该招生项目？',
      path: '/shlx/enrollment-projects/{id}/offline',
      successMsg: '已下线',
      visible: (r) => r.status === 'published',
    },
  ],
  note: '招生项目无删除接口；新建默认为草稿，发布后 App 端可见。',
};

// ---------------- 学分项目 ----------------
const creditFields: ShlxField[] = [
  { key: 'name', label: '项目名称', required: true, span: 24 },
  { key: 'universityId', label: '院校 ID' },
  { key: 'countryCode', label: '国家代码', placeholder: '如 US' },
  { key: 'nature', label: '办学性质', type: 'select', options: [
    { label: '公立 PUBLIC', value: 'PUBLIC' },
    { label: '私立 PRIVATE', value: 'PRIVATE' },
  ] },
  { key: 'serviceFeeCny', label: '服务费(CNY)', type: 'number' },
  { key: 'sort', label: '排序', type: 'number', default: 0 },
  { key: 'introRich', label: '项目简介', type: 'richtext', span: 24 },
];

const creditProjects: ShlxResource = {
  key: 'credit-projects',
  label: '学分项目',
  listPath: '/shlx/credit-projects',
  filters: [
    { key: 'keyword', placeholder: '项目名称' },
    { key: 'status', options: STATUS_OPTIONS, type: 'select' },
    { key: 'countryCode', placeholder: '国家代码' },
    { key: 'nature', type: 'select', placeholder: '办学性质', options: [
      { label: '公立 PUBLIC', value: 'PUBLIC' },
      { label: '私立 PRIVATE', value: 'PRIVATE' },
    ] },
  ],
  columns: [
    { dataIndex: 'name', title: '项目名称', width: 260 },
    { dataIndex: 'universityId', title: '院校ID', width: 180 },
    { dataIndex: 'countryCode', title: '国家', width: 80 },
    { dataIndex: 'nature', title: '性质', width: 90, type: 'tag', colorMap: { PUBLIC: 'blue', PRIVATE: 'purple' } },
    { dataIndex: 'serviceFeeCny', title: '服务费(元)', type: 'money', width: 120 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 90, colorMap: STATUS_COLORS },
    { dataIndex: 'sort', title: '排序', width: 60 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: { label: '学分项目', fields: creditFields },
  edit: { fields: creditFields },
  actions: [
    {
      key: 'publish',
      label: '发布',
      primary: true,
      confirm: '确认发布该学分项目？',
      path: '/shlx/credit-projects/{id}/publish',
      successMsg: '已发布',
      visible: (r) => r.status !== 'published',
    },
    {
      key: 'offline',
      label: '下线',
      danger: true,
      confirm: '确认下线该学分项目？',
      path: '/shlx/credit-projects/{id}/offline',
      successMsg: '已下线',
      visible: (r) => r.status === 'published',
    },
  ],
  note: '学分项目无删除接口；serviceFeeCny 单位为人民币元。',
};

// ---------------- 排名榜单 ----------------
const boardFields: ShlxField[] = [
  { key: 'name', label: '榜单名称', required: true, span: 24 },
  { key: 'publisher', label: '发布机构', placeholder: '如 QS / THE' },
  { key: 'publisherLogoFileId', label: 'Logo 文件 ID' },
  { key: 'year', label: '年份', type: 'number' },
  { key: 'category', label: '榜单类别', placeholder: '如 university' },
  { key: 'scope', label: '范围', type: 'select', options: [
    { label: '全球 WORLD', value: 'WORLD' },
    { label: '地区 REGION', value: 'REGION' },
    { label: '国家 NATIONAL', value: 'NATIONAL' },
  ] },
  { key: 'source', label: '数据来源' },
  { key: 'sourceId', label: '来源 ID' },
  { key: 'sort', label: '排序', type: 'number', default: 0 },
  { key: 'introRich', label: '榜单简介', type: 'richtext', span: 24 },
];

const rankingBoards: ShlxResource = {
  key: 'ranking-boards',
  label: '排名榜单',
  listPath: '/shlx/ranking-boards',
  filters: [
    { key: 'keyword', placeholder: '榜单名称 / 发布机构' },
    { key: 'status', options: STATUS_OPTIONS, type: 'select' },
    { key: 'publisher', placeholder: '发布机构' },
    { key: 'scope', type: 'select', placeholder: '范围', options: [
      { label: '全球 WORLD', value: 'WORLD' },
      { label: '地区 REGION', value: 'REGION' },
      { label: '国家 NATIONAL', value: 'NATIONAL' },
    ] },
  ],
  columns: [
    { dataIndex: 'name', title: '榜单名称', width: 240 },
    { dataIndex: 'publisher', title: '发布机构', width: 110 },
    { dataIndex: 'year', title: '年份', width: 70 },
    { dataIndex: 'category', title: '类别', width: 100 },
    { dataIndex: 'scope', title: '范围', width: 90, type: 'tag', colorMap: { WORLD: 'blue', REGION: 'cyan', NATIONAL: 'geekblue' } },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 90, colorMap: STATUS_COLORS },
    { dataIndex: 'sort', title: '排序', width: 60 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: { label: '排名榜单', fields: boardFields },
  edit: { fields: boardFields },
  actions: [
    {
      key: 'publish',
      label: '发布',
      primary: true,
      confirm: '确认发布该榜单？',
      path: '/shlx/ranking-boards/{id}/publish',
      successMsg: '已发布',
      visible: (r) => r.status !== 'published',
    },
    {
      key: 'import-items',
      label: '导入条目',
      fields: [
        {
          key: 'items',
          label: '排名条目 JSON（数组；每项含 universityId 或 universityName、rankNo）',
          type: 'json',
          span: 24,
          required: true,
          default: [{ universityName: '示例大学', rankNo: 1 }],
        },
      ],
      path: '/shlx/ranking-boards/{id}/items/import',
      successMsg: '条目导入完成',
    },
  ],
  subResources: [
    {
      key: 'items',
      label: '榜单条目',
      kind: 'list',
      path: (p) => `/shlx/ranking-boards/${p.id}/items`,
      rowKey: 'id',
      columns: [
        { dataIndex: 'rankNo', title: '名次', width: 70 },
        { dataIndex: 'universityName', title: '院校名称', width: 200 },
        { dataIndex: 'universityId', title: '院校ID', width: 180 },
        { dataIndex: 'matchStatus', title: '匹配状态', width: 100 },
        { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
      ],
    },
  ],
  note: '榜单无删除/下线接口；条目通过行内「导入条目」批量写入，也可在详情抽屉「榜单条目」查看。',
};

// ---------------- 录取率测试记录（只读） ----------------
const rateTestRecords: ShlxResource = {
  key: 'rate-tests',
  label: '录取率测试',
  listPath: '/shlx/rate-tests/records',
  rowKey: 'id',
  filters: [
    { key: 'userId', placeholder: '用户 ID' },
    { key: 'universityId', placeholder: '院校 ID' },
    { key: 'projectStage', type: 'select', placeholder: '申请阶段', options: [
      { label: '本科 bachelor', value: 'bachelor' },
      { label: '硕士 master', value: 'master' },
    ] },
    { key: 'academicGrade', placeholder: '学术档位（如 B3）' },
    { key: 'languageLevel', placeholder: '语言档位（如 L1）' },
    { key: 'matchCategory', placeholder: '匹配档位（sprint/core/...）' },
  ],
  columns: [
    { dataIndex: 'userId', title: '用户ID', width: 180 },
    { dataIndex: 'universityId', title: '院校ID', width: 180 },
    { dataIndex: 'projectStage', title: '阶段', width: 90 },
    { dataIndex: 'academicType', title: '学术类型', width: 90 },
    { dataIndex: 'academicGrade', title: '学术档', width: 80 },
    { dataIndex: 'academicScore', title: '学术分', width: 80 },
    { dataIndex: 'languageLevel', title: '语言档', width: 80 },
    { dataIndex: 'languageScore', title: '语言分', width: 80 },
    { dataIndex: 'matchCategory', title: '匹配档位', width: 100, type: 'tag' },
    { dataIndex: 'ruleVersionId', title: '规则版本', width: 170 },
    { dataIndex: 'createTime', title: '测试时间', type: 'datetime', width: 165 },
  ],
  detailLabel: '测试记录',
  note: '录取率测试记录为只读列表（无新增/编辑/删除）；日期区间筛选后端仅接受 ISO 时间，页面日期控件为 YYYY-MM-DD，故暂未配置日期筛选。',
};

// ---------------- 服务方案 ----------------
const servicePlanFields: ShlxField[] = [
  { key: 'name', label: '方案名称', required: true, span: 24 },
  { key: 'countryCode', label: '国家/地区代码' },
  { key: 'applyStage', label: '申请阶段', type: 'select', options: [
    { label: '本科 BACHELOR', value: 'BACHELOR' },
    { label: '硕士 MASTER', value: 'MASTER' },
    { label: '博士 PHD', value: 'PHD' },
  ] },
  { key: 'targetAudience', label: '适用人群' },
  { key: 'includedServices', label: '包含服务', type: 'tags' },
  { key: 'priceMin', label: '价格下限', type: 'number' },
  { key: 'priceMax', label: '价格上限', type: 'number' },
  { key: 'priceUnit', label: '价格单位', default: '人民币' },
  { key: 'sort', label: '排序', type: 'number', default: 0 },
  { key: 'introRich', label: '方案简介', type: 'richtext', span: 24 },
];

const servicePlans: ShlxResource = {
  key: 'service-plans',
  label: '服务方案',
  listPath: '/shlx/service-plans',
  filters: [
    { key: 'keyword', placeholder: '方案名称' },
    { key: 'countryCode', placeholder: '国家代码' },
    { key: 'applyStage', type: 'select', placeholder: '申请阶段', options: [
      { label: '本科 BACHELOR', value: 'BACHELOR' },
      { label: '硕士 MASTER', value: 'MASTER' },
      { label: '博士 PHD', value: 'PHD' },
    ] },
    { key: 'status', options: STATUS_OPTIONS, type: 'select' },
  ],
  columns: [
    { dataIndex: 'name', title: '方案名称', width: 220 },
    { dataIndex: 'countryCode', title: '国家', width: 80 },
    { dataIndex: 'applyStage', title: '阶段', width: 90 },
    { dataIndex: 'targetAudience', title: '适用人群', width: 160 },
    { dataIndex: 'includedServices', title: '包含服务', type: 'json', width: 200 },
    { dataIndex: 'priceMin', title: '最低价', type: 'money', width: 110 },
    { dataIndex: 'priceMax', title: '最高价', type: 'money', width: 110 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 90, colorMap: STATUS_COLORS },
    { dataIndex: 'sort', title: '排序', width: 60 },
    { dataIndex: 'createdAt', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: { label: '服务方案', fields: servicePlanFields },
  // 后端 update 为全量校验（name 必填），内置 diff 编辑会丢字段，改用全量编辑 action
  actions: [
    fullEditAction('/shlx/service-plans/{id}', servicePlanFields),
    {
      key: 'publish',
      label: '发布',
      primary: true,
      confirm: '确认发布该服务方案？发布前会校验名称与价格区间。',
      path: '/shlx/service-plans/{id}/publish',
      successMsg: '已发布',
      visible: (r) => r.status !== 'published',
    },
    {
      key: 'offline',
      label: '下线',
      danger: true,
      confirm: '确认下线该服务方案？仅已发布方案可下线。',
      path: '/shlx/service-plans/{id}/offline',
      successMsg: '已下线',
      visible: (r) => r.status === 'published',
    },
  ],
  note: '服务方案无删除接口；发布前校验名称非空、价格上限≥下限。编辑弹窗提交完整表单。',
};

// ---------------- 科研讲座 ----------------
const lectureFields: ShlxField[] = [
  { key: 'title', label: '讲座标题', required: true, span: 24 },
  { key: 'coverFileId', label: '封面文件 ID' },
  { key: 'videoFileId', label: '视频文件 ID' },
  { key: 'durationSeconds', label: '时长（秒）', type: 'number', required: true },
  { key: 'playCount', label: '播放量', type: 'number', default: 0 },
  { key: 'publishedAt', label: '发布时间', type: 'datetime' },
  { key: 'universityIds', label: '关联院校 ID（回车添加多个）', type: 'tags' },
  { key: 'teacherIds', label: '关联老师 ID（回车添加多个）', type: 'tags' },
  { key: 'sort', label: '排序', type: 'number', default: 0 },
  { key: 'introRich', label: '讲座简介', type: 'richtext', span: 24 },
];

const lectures: ShlxResource = {
  key: 'lectures',
  label: '科研讲座',
  listPath: '/shlx/lectures',
  filters: [
    { key: 'keyword', placeholder: '讲座标题' },
    { key: 'universityId', placeholder: '院校 ID' },
    { key: 'teacherId', placeholder: '老师 ID' },
    { key: 'status', options: STATUS_OPTIONS, type: 'select' },
  ],
  columns: [
    { dataIndex: 'title', title: '标题', width: 240 },
    { dataIndex: 'universityIds', title: '关联院校', type: 'json', width: 180 },
    { dataIndex: 'teacherIds', title: '关联老师', type: 'json', width: 160 },
    { dataIndex: 'durationSeconds', title: '时长(秒)', width: 90 },
    { dataIndex: 'playCount', title: '播放', width: 80 },
    { dataIndex: 'publishedAt', title: '发布时间', type: 'datetime', width: 165 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 90, colorMap: STATUS_COLORS },
    { dataIndex: 'sort', title: '排序', width: 60 },
    { dataIndex: 'createdAt', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: { label: '科研讲座', fields: lectureFields },
  actions: [
    fullEditAction('/shlx/lectures/{id}', lectureFields),
    {
      key: 'publish',
      label: '发布',
      primary: true,
      confirm: '确认发布该讲座？发布前校验标题与时长。',
      path: '/shlx/lectures/{id}/publish',
      successMsg: '已发布',
      visible: (r) => r.status !== 'published',
    },
    {
      key: 'offline',
      label: '下线',
      danger: true,
      confirm: '确认下线该讲座？仅已发布讲座可下线。',
      path: '/shlx/lectures/{id}/offline',
      successMsg: '已下线',
      visible: (r) => r.status === 'published',
    },
  ],
  note: '讲座无删除接口；发布前校验标题非空、时长≥0。编辑弹窗提交完整表单。',
};

// ---------------- 机构管理 ----------------
const institutionFields: ShlxField[] = [
  { key: 'name', label: '机构名称', required: true, span: 24 },
  { key: 'contactName', label: '联系人' },
  { key: 'serviceQrFileId', label: '客服二维码文件 ID' },
  { key: 'status', label: '状态', type: 'select', options: ENABLED_OPTIONS, default: 'enabled' },
];

const institutions: ShlxResource = {
  key: 'institutions',
  label: '机构管理',
  listPath: '/shlx/institutions',
  filters: [
    { key: 'keyword', placeholder: '机构名称 / 联系人' },
    { key: 'status', type: 'select', placeholder: '状态', options: ENABLED_OPTIONS },
  ],
  columns: [
    { dataIndex: 'name', title: '机构名称', width: 220 },
    { dataIndex: 'contactName', title: '联系人', width: 120 },
    { dataIndex: 'serviceQrFileId', title: '二维码文件ID', width: 180 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 90, colorMap: STATUS_COLORS },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: { label: '机构', fields: institutionFields, defaults: { status: 'enabled' } },
  edit: { fields: institutionFields },
  note: '机构无删除/发布接口；状态启用/停用通过编辑保存。',
};

// ---------------- 内容源 ----------------
const contentSourceFields: ShlxField[] = [
  { key: 'name', label: '数据源名称', required: true, span: 24 },
  { key: 'scope', label: '数据范围', placeholder: '如 major / university' },
  { key: 'authStatus', label: '授权状态', type: 'select', options: [
    { label: '未授权 none', value: 'none' },
    { label: '待确认 pending', value: 'pending' },
    { label: '已确认 confirmed', value: 'confirmed' },
    { label: '已驳回 rejected', value: 'rejected' },
  ], default: 'none' },
  { key: 'authProofFileId', label: '授权凭证文件 ID' },
  { key: 'updateFrequency', label: '更新频率', placeholder: '如 每年 / 每月' },
  { key: 'ownerName', label: '负责人' },
  { key: 'enabled', label: '是否启用', type: 'select', options: ENABLED_INT_OPTIONS, default: 1 },
  { key: 'remark', label: '备注', type: 'textarea', span: 24 },
];

const contentSources: ShlxResource = {
  key: 'content-sources',
  label: '内容源',
  listPath: '/shlx/content-sources',
  filters: [
    { key: 'keyword', placeholder: '名称 / 负责人' },
    { key: 'scope', placeholder: '数据范围' },
    { key: 'authStatus', type: 'select', placeholder: '授权状态', options: [
      { label: '未授权 none', value: 'none' },
      { label: '待确认 pending', value: 'pending' },
      { label: '已确认 confirmed', value: 'confirmed' },
      { label: '已驳回 rejected', value: 'rejected' },
    ] },
    { key: 'enabled', type: 'select', placeholder: '启用', options: ENABLED_INT_OPTIONS },
  ],
  columns: [
    { dataIndex: 'name', title: '数据源名称', width: 220 },
    { dataIndex: 'scope', title: '范围', width: 100 },
    { dataIndex: 'authStatus', title: '授权状态', type: 'tag', width: 110, colorMap: STATUS_COLORS },
    { dataIndex: 'ownerName', title: '负责人', width: 110 },
    { dataIndex: 'updateFrequency', title: '更新频率', width: 100 },
    { dataIndex: 'enabled', title: '启用', type: 'tag', width: 80, valueMap: { 1: '启用', 0: '停用' }, colorMap: { 1: 'green', 0: 'red' } },
    { dataIndex: 'remark', title: '备注', ellipsis: true },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: { label: '内容源', fields: contentSourceFields, defaults: { enabled: 1, authStatus: 'none' } },
  edit: { fields: contentSourceFields },
  note: '内容源无删除接口；enabled 为整型 1/0。',
};

// ---------------- 院校联盟 ----------------
const leagueFields: ShlxField[] = [
  { key: 'name', label: '联盟名称', required: true, span: 24 },
  { key: 'enName', label: '英文名' },
  { key: 'logoFileId', label: 'Logo 文件 ID' },
  { key: 'sort', label: '排序', type: 'number', default: 0 },
  { key: 'status', label: '状态', type: 'select', options: STATUS_OPTIONS, default: 'published' },
  { key: 'universityIds', label: '联盟院校 ID（回车添加多个）', type: 'tags', span: 24 },
  { key: 'introRich', label: '联盟简介', type: 'richtext', span: 24 },
];

const leagues: ShlxResource = {
  key: 'leagues',
  label: '院校联盟',
  listPath: '/shlx/leagues',
  filters: [
    { key: 'keyword', placeholder: '联盟名称 / 英文名' },
    { key: 'status', options: STATUS_OPTIONS, type: 'select' },
  ],
  columns: [
    { dataIndex: 'name', title: '联盟名称', width: 220 },
    { dataIndex: 'enName', title: '英文名', width: 260 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 90, colorMap: STATUS_COLORS },
    { dataIndex: 'sort', title: '排序', width: 60 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: { label: '院校联盟', fields: leagueFields },
  edit: { fields: leagueFields },
  note: '联盟无删除接口；保存 universityIds 会全量重建联盟-院校关联，详情中可查看已关联院校。',
};

// ---------------- 话题管理 ----------------
const topicFields: ShlxField[] = [
  { key: 'name', label: '话题名称', required: true, span: 24 },
  { key: 'description', label: '话题描述', type: 'textarea', span: 24 },
  { key: 'coverFileId', label: '封面文件 ID' },
  { key: 'isOfficial', label: '是否官方话题', type: 'switch', default: false },
  { key: 'isRecommended', label: '是否推荐', type: 'switch', default: false },
  { key: 'sort', label: '排序', type: 'number', default: 0 },
];

const topics: ShlxResource = {
  key: 'topics',
  label: '话题管理',
  listPath: '/shlx/topics',
  filters: [
    { key: 'keyword', placeholder: '话题名称' },
    { key: 'status', options: STATUS_OPTIONS, type: 'select' },
    { key: 'isOfficial', type: 'select', placeholder: '官方', options: [
      { label: '是', value: true },
      { label: '否', value: false },
    ] },
    { key: 'isRecommended', type: 'select', placeholder: '已推荐', options: [
      { label: '是', value: true },
      { label: '否', value: false },
    ] },
  ],
  columns: [
    { dataIndex: 'name', title: '话题名称', width: 180 },
    { dataIndex: 'description', title: '描述', ellipsis: true },
    { dataIndex: 'isOfficial', title: '官方', type: 'boolean', width: 70 },
    { dataIndex: 'isRecommended', title: '推荐', type: 'boolean', width: 70 },
    { dataIndex: 'browseCount', title: '浏览', width: 80 },
    { dataIndex: 'postCount', title: '帖子', width: 70 },
    { dataIndex: 'sort', title: '排序', width: 60 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 90, colorMap: STATUS_COLORS },
    { dataIndex: 'createdAt', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: { label: '话题', fields: topicFields },
  // 后端 update 全量校验 name，内置 diff 编辑会丢字段，改用全量编辑 action
  actions: [
    fullEditAction('/shlx/topics/{id}', topicFields),
    {
      key: 'recommend',
      label: '推荐',
      primary: true,
      confirm: '确认推荐该话题？',
      path: '/shlx/topics/{id}/recommend',
      body: { action: 'recommend' },
      successMsg: '已推荐',
      visible: (r) => !r.isRecommended,
    },
    {
      key: 'unrecommend',
      label: '取消推荐',
      confirm: '确认取消推荐该话题？',
      path: '/shlx/topics/{id}/recommend',
      body: { action: 'unrecommend' },
      successMsg: '已取消推荐',
      visible: (r) => !!r.isRecommended,
    },
    {
      key: 'top',
      label: '置顶',
      confirm: '确认置顶该话题（排序置为最小）？',
      path: '/shlx/topics/{id}/recommend',
      body: { action: 'top' },
      successMsg: '已置顶',
    },
    {
      key: 'untop',
      label: '取消置顶',
      confirm: '确认取消置顶？',
      path: '/shlx/topics/{id}/recommend',
      body: { action: 'untop' },
      successMsg: '已取消置顶',
    },
    {
      key: 'disable',
      label: '停用',
      danger: true,
      confirm: '确认停用该话题（状态置为 offline）？',
      path: '/shlx/topics/{id}/recommend',
      body: { action: 'disable' },
      successMsg: '已停用',
      visible: (r) => r.status !== 'offline',
    },
    {
      key: 'enable',
      label: '启用',
      confirm: '确认重新启用该话题？',
      path: '/shlx/topics/{id}/recommend',
      body: { action: 'enable' },
      successMsg: '已启用',
      visible: (r) => r.status === 'offline',
    },
  ],
  note: '话题无删除接口；推荐/置顶/停用均走 POST /topics/{id}/recommend，body.action 区分。编辑弹窗提交完整表单。',
};

// ---------------- 搜索热词（items 对象配置） ----------------
const hotSearchItems: ShlxField[] = [
  { key: 'scene', label: '场景', required: true, type: 'select', options: [
    { label: '全局 global', value: 'global' },
    { label: '社区 community', value: 'community' },
    { label: '商城 mall', value: 'mall' },
  ] },
  { key: 'keyword', label: '热词', required: true },
  { key: 'sort', label: '排序', type: 'number', default: 0 },
  { key: 'status', label: '状态', type: 'select', options: ENABLED_OPTIONS, default: 'enabled' },
  { key: 'startAt', label: '生效开始', type: 'datetime' },
  { key: 'endAt', label: '生效结束', type: 'datetime' },
];

const hotSearches: ShlxResource = {
  key: 'hot-searches',
  label: '搜索热词',
  listPath: '/shlx/hot-searches',
  objectConfig: {
    mode: 'items',
    itemsKey: 'items',
    rowKey: 'id',
    itemColumns: [
      { dataIndex: 'scene', title: '场景', width: 110, type: 'tag' },
      { dataIndex: 'keyword', title: '关键词', width: 180 },
      { dataIndex: 'sort', title: '排序', width: 70 },
      { dataIndex: 'status', title: '状态', width: 90, type: 'tag' },
      { dataIndex: 'startAt', title: '开始', type: 'datetime', width: 165 },
      { dataIndex: 'endAt', title: '结束', type: 'datetime', width: 165 },
    ],
    itemFields: hotSearchItems,
    hint: '全量覆盖保存：带 id 的行更新、无 id 的行新增、未出现的旧行删除。状态仅支持 enabled/disabled（后端落库为 published/offline）。',
  },
};

// ---------------- 闪留学热点（items 对象配置） ----------------
const ugcHotSpotItems: ShlxField[] = [
  { key: 'title', label: '热点标题', required: true },
  { key: 'heatValue', label: '热度文案', placeholder: '如 98.6万' },
  { key: 'topicId', label: '关联话题 ID' },
  { key: 'sort', label: '排序', type: 'number', default: 0 },
  { key: 'status', label: '状态', type: 'select', options: [
    { label: '已发布 published', value: 'published' },
    { label: '已下线 offline', value: 'offline' },
  ], default: 'published' },
];

const ugcHotSpots: ShlxResource = {
  key: 'ugc-hot-spots',
  label: '闪留学热点',
  listPath: '/shlx/ugc-hot-spots',
  objectConfig: {
    mode: 'items',
    itemsKey: 'items',
    rowKey: 'id',
    itemColumns: [
      { dataIndex: 'title', title: '标题', width: 200 },
      { dataIndex: 'heatValue', title: '热度', width: 110 },
      { dataIndex: 'topicId', title: '话题ID', width: 180 },
      { dataIndex: 'sort', title: '排序', width: 70 },
      { dataIndex: 'status', title: '状态', width: 90, type: 'tag' },
    ],
    itemFields: ugcHotSpotItems,
    hint: '全量覆盖保存：标题必填；topicId 为可选关联话题。',
  },
};

// ---------------- 热测院校（items 对象配置） ----------------
const rateHotUniversityItems: ShlxField[] = [
  { key: 'universityId', label: '院校 ID', required: true },
  { key: 'sort', label: '排序', type: 'number', default: 1 },
  { key: 'status', label: '状态', type: 'select', options: [
    { label: '启用 enabled', value: 'enabled' },
    { label: '停用 disabled', value: 'disabled' },
  ], default: 'enabled' },
];

const rateHotUniversities: ShlxResource = {
  key: 'rate-hot-universities',
  label: '热测院校',
  listPath: '/shlx/rate-hot-universities',
  objectConfig: {
    mode: 'items',
    itemsKey: 'items',
    rowKey: 'universityId',
    itemColumns: [
      { dataIndex: 'universityId', title: '院校ID', width: 180 },
      { dataIndex: 'cnName', title: '院校名称', width: 200 },
      { dataIndex: 'sort', title: '排序', width: 70 },
      { dataIndex: 'status', title: '状态', width: 90, type: 'tag' },
    ],
    itemFields: rateHotUniversityItems,
    hint: '全量覆盖保存：universityId 必填且不可重复；保存时后端先清空再重建（sort 缺省按行序，status 缺省为 published）。cnName 为关联查询展示字段，不可编辑。',
  },
};

// ---------------- 学分说明页（按 code 单对象） ----------------
const creditIntroPages: ShlxResource = {
  key: 'credit-intro-pages',
  label: '学分说明页',
  // 引擎 ObjectPanel 不支持路径占位符/多 code 切换，固定配置默认 code=what_is
  listPath: '/shlx/credit-intro-pages/what_is',
  objectConfig: {
    fields: [
      { key: 'title', label: '页面标题', required: true },
      { key: 'contentRich', label: '正文（富文本）', type: 'richtext', span: 24 },
      { key: 'status', label: '状态', type: 'select', options: STATUS_OPTIONS, default: 'published' },
    ],
    hint: '当前编辑固定 code=what_is（什么是学分转化）。库内现有 code：what_is、process（转化流程）。引擎暂不支持 Tab 内按 code 切换；如需维护 process，请将本资源 listPath 与保存路径改为 /shlx/credit-intro-pages/process 后保存。保存为全量更新（title/contentRich/status），code 由后端固定。',
  },
};

export const contentDomain: ShlxDomain = {
  title: '内容运营',
  description:
    '院校库、专业库、录取案例、招生项目、学分项目、排名榜单、录取率测试、服务方案、科研讲座、机构、内容源、院校联盟、话题、搜索热词、UGC 热点、热测院校与学分说明页配置（真实对接 /shlx/** 接口）。',
  tabs: [
    universities,
    majors,
    cases,
    enrollmentProjects,
    creditProjects,
    rankingBoards,
    rateTestRecords,
    servicePlans,
    lectures,
    institutions,
    contentSources,
    leagues,
    topics,
    hotSearches,
    ugcHotSpots,
    rateHotUniversities,
    creditIntroPages,
  ],
};
