import type { ShlxDomain, ShlxFilter, ShlxResource } from '../types';

/** 通用状态选项（后端实际枚举：draft/published/archived/sent/scheduled/cancelled 等） */
const STATUS_OPTIONS = [
  { label: '草稿 draft', value: 'draft' },
  { label: '已发布 published', value: 'published' },
  { label: '已归档 archived', value: 'archived' },
  { label: '定时 scheduled', value: 'scheduled' },
  { label: '已发送 sent', value: 'sent' },
  { label: '已取消 cancelled', value: 'cancelled' },
];

const STATUS_COLORS: Record<string, string> = {
  draft: 'default',
  published: 'green',
  archived: 'default',
  scheduled: 'blue',
  sent: 'green',
  cancelled: 'default',
  disabled: 'red',
  enabled: 'green',
  failed: 'red',
  partial_failed: 'red',
};

const AGREEMENT_TYPE_OPTIONS = [
  { label: '用户协议 user_agreement', value: 'user_agreement' },
  { label: '隐私政策 privacy_policy', value: 'privacy_policy' },
];

const TARGET_TYPE_OPTIONS = [
  { label: '全部用户 all', value: 'all' },
  { label: '按身份 identity', value: 'identity' },
  { label: '指定用户 user', value: 'user' },
  { label: '按城市 city', value: 'city' },
];

const LINK_TYPE_OPTIONS = [
  { label: '无跳转 none', value: 'none' },
  { label: 'H5 页面 H5', value: 'H5' },
  { label: '网页 URL', value: 'URL' },
  { label: 'App 页面 PAGE', value: 'PAGE' },
];

const CHANNEL_OPTIONS = [
  { label: '站内信 IN_APP', value: 'IN_APP' },
  { label: '推送 PUSH', value: 'PUSH' },
  { label: '站内收件箱 INBOX', value: 'INBOX' },
];

/** 后端时间区间筛选仅接受 ISO 时间（YYYY-MM-DDTHH:mm:ss），日期选择器的 YYYY-MM-DD 会返回 40001，故用文本输入 */
function isoRangeFilters(fromKey: string, toKey: string, fromLabel: string, toLabel: string): ShlxFilter[] {
  return [
    { key: fromKey, placeholder: `${fromLabel}（ISO，如 2026-01-01T00:00:00）`, width: 230 },
    { key: toKey, placeholder: `${toLabel}（ISO，如 2026-12-31T23:59:59）`, width: 230 },
  ];
}

// ---------------- 1. 协议管理 ----------------
const agreements: ShlxResource = {
  key: 'agreements',
  label: '协议管理',
  listPath: '/shlx/agreements',
  rowKey: 'id',
  detailPath: false,
  filters: [
    { key: 'keyword', placeholder: '版本号 / 正文关键词' },
    { key: 'type', type: 'select', options: AGREEMENT_TYPE_OPTIONS, placeholder: '协议类型' },
    { key: 'status', type: 'select', options: STATUS_OPTIONS, placeholder: '状态' },
    ...isoRangeFilters('effectiveFrom', 'effectiveTo', '生效起', '生效止'),
  ],
  columns: [
    { dataIndex: 'type', title: '类型', width: 150, type: 'tag', colorMap: { user_agreement: 'blue', privacy_policy: 'purple' } },
    { dataIndex: 'version', title: '版本号', width: 100 },
    { dataIndex: 'effectiveAt', title: '生效时间', type: 'datetime', width: 165 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 100, colorMap: STATUS_COLORS },
    { dataIndex: 'publishedAt', title: '发布时间', type: 'datetime', width: 165 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: {
    label: '协议',
    fields: [
      { key: 'type', label: '协议类型', type: 'select', options: AGREEMENT_TYPE_OPTIONS, required: true, span: 12 },
      { key: 'version', label: '版本号', required: true, placeholder: '如 1.0', span: 12 },
      { key: 'effectiveAt', label: '生效时间', type: 'datetime', required: true, span: 12 },
      { key: 'contentRich', label: '协议正文（富文本）', type: 'richtext', required: true, span: 24, rows: 10 },
    ],
  },
  actions: [
    {
      key: 'publish',
      label: '发布',
      primary: true,
      confirm: '确认发布该协议？同类型原已发布版本将自动归档。',
      path: '/shlx/agreements/{id}/publish',
      successMsg: '协议已发布',
      visible: (r) => r.status === 'draft',
    },
  ],
  note: '后端仅提供列表 / 新建 / 发布，无详情与编辑接口；新建后为草稿，发布后同类型旧版本自动归档。',
};

// ---------------- 2. 消息模板 ----------------
const messageTemplates: ShlxResource = {
  key: 'message-templates',
  label: '消息模板',
  listPath: '/shlx/message-templates',
  rowKey: 'id',
  filters: [
    { key: 'keyword', placeholder: '编码 / 标题' },
    { key: 'category', placeholder: '分类，如 system / finance' },
    { key: 'status', type: 'select', options: STATUS_OPTIONS, placeholder: '状态' },
  ],
  columns: [
    { dataIndex: 'code', title: '模板编码', width: 190 },
    { dataIndex: 'category', title: '分类', width: 110 },
    { dataIndex: 'titleTpl', title: '标题模板', width: 210, ellipsis: true },
    { dataIndex: 'channels', title: '渠道', type: 'json', width: 150 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 100, colorMap: STATUS_COLORS },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: {
    label: '消息模板',
    fields: [
      { key: 'code', label: '模板编码', required: true, placeholder: '如 ORDER_PAID', span: 12 },
      { key: 'category', label: '分类', placeholder: 'system / appointment / order / interaction / finance', span: 12 },
      { key: 'titleTpl', label: '标题模板', required: true, span: 24 },
      { key: 'subTitleTpl', label: '副标题模板', span: 24 },
      { key: 'contentTpl', label: '正文模板（富文本）', type: 'richtext', required: true, span: 24, rows: 8 },
      { key: 'variables', label: '变量名数组（JSON）', type: 'json', span: 12, rows: 5, help: '如 ["teacher_name","order_no"]，不带花括号' },
      { key: 'channels', label: '渠道（可多选/自由输入）', type: 'tags', options: CHANNEL_OPTIONS, span: 12 },
    ],
  },
  edit: {
    fields: [
      { key: 'code', label: '模板编码', span: 12 },
      { key: 'category', label: '分类', span: 12 },
      { key: 'titleTpl', label: '标题模板', span: 24 },
      { key: 'subTitleTpl', label: '副标题模板', span: 24 },
      { key: 'contentTpl', label: '正文模板（富文本）', type: 'richtext', span: 24, rows: 8 },
      { key: 'variables', label: '变量名数组（JSON）', type: 'json', span: 12, rows: 5 },
      { key: 'channels', label: '渠道', type: 'tags', options: CHANNEL_OPTIONS, span: 12 },
    ],
  },
  actions: [
    {
      key: 'publish',
      label: '发布',
      primary: true,
      confirm: '确认发布该消息模板？编辑后需重新发布才生效。',
      path: '/shlx/message-templates/{id}/publish',
      successMsg: '模板已发布',
      visible: (r) => r.status !== 'published',
    },
  ],
  note: '已知后端问题：模板变量字段在服务端白名单中为 variables，但实际列为 variables_json，新建/编辑提交的 variables 不会落库（GET 详情回显为 variablesJson）；渠道 channels 正常。',
};

// ---------------- 3. 推送任务 ----------------
const pushTasks: ShlxResource = {
  key: 'push-tasks',
  label: '推送任务',
  listPath: '/shlx/push-tasks',
  rowKey: 'id',
  filters: [
    { key: 'keyword', placeholder: '标题 / 正文' },
    { key: 'status', type: 'select', options: STATUS_OPTIONS, placeholder: '状态' },
    { key: 'targetType', type: 'select', options: TARGET_TYPE_OPTIONS, placeholder: '目标类型' },
  ],
  columns: [
    { dataIndex: 'title', title: '标题', width: 220, ellipsis: true },
    { dataIndex: 'targetType', title: '目标类型', width: 110 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 100, colorMap: STATUS_COLORS },
    { dataIndex: 'sentCount', title: '已发送', width: 80 },
    { dataIndex: 'failedCount', title: '失败', width: 80 },
    { dataIndex: 'scheduleAt', title: '计划时间', type: 'datetime', width: 165 },
    { dataIndex: 'sentAt', title: '发送时间', type: 'datetime', width: 165 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: {
    label: '推送任务',
    fields: [
      { key: 'title', label: '推送标题', required: true, span: 24 },
      { key: 'content', label: '推送正文', type: 'textarea', required: true, span: 24, rows: 4 },
      { key: 'targetType', label: '目标类型', type: 'select', options: TARGET_TYPE_OPTIONS, required: true, span: 12 },
      { key: 'target', label: '目标明细 target（JSON）', type: 'json', span: 12, rows: 4, help: 'all 时填 {}；identity 时如 {"identity":"college"}；user 时如 {"userIds":["..."]}' },
      { key: 'linkType', label: '跳转类型', type: 'select', options: LINK_TYPE_OPTIONS, span: 8 },
      { key: 'linkValue', label: '跳转值', span: 8 },
      { key: 'scheduleAt', label: '定时发送时间（留空为草稿）', type: 'datetime', span: 8 },
    ],
  },
  actions: [
    {
      key: 'send',
      label: '发送',
      primary: true,
      confirm: '确认立即发送该推送任务？',
      path: '/shlx/push-tasks/{id}/send',
      successMsg: '已发送',
      visible: (r) => r.status === 'draft' || r.status === 'scheduled',
    },
    {
      key: 'cancel',
      label: '取消',
      danger: true,
      confirm: '确认取消该推送任务？已发送任务不可取消。',
      path: '/shlx/push-tasks/{id}/cancel',
      successMsg: '已取消',
      visible: (r) => r.status === 'draft' || r.status === 'scheduled',
    },
  ],
  note: '已知后端问题：目标明细提交字段为 target，但实际列为 target_json，新建后 targetJson 为空；按身份发送时服务端会回退为全部活跃用户计数。',
};

// ---------------- 4. 录取率规则版本 ----------------
const rateRules: ShlxResource = {
  key: 'rate-rules',
  label: '录取率规则',
  listPath: '/shlx/rate-rules/versions',
  rowKey: 'id',
  columns: [
    { dataIndex: 'versionNo', title: '版本号', width: 110 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 100, colorMap: STATUS_COLORS },
    { dataIndex: 'note', title: '备注', width: 220, ellipsis: true },
    { dataIndex: 'configJson', title: '规则配置', type: 'json', width: 280 },
    { dataIndex: 'publishedAt', title: '发布时间', type: 'datetime', width: 165 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: {
    label: '规则版本',
    fields: [
      { key: 'versionNo', label: '版本号（可留空由后端生成）', placeholder: '如 v1.1.0', span: 12 },
      { key: 'note', label: '版本备注', span: 12 },
      {
        key: 'config',
        label: '规则配置 config（JSON）',
        type: 'json',
        required: true,
        span: 24,
        rows: 14,
        default: { baseScore: 60, academicMax: 100, academicBands: [], languageBands: {} },
      },
    ],
  },
  actions: [
    {
      key: 'edit-draft',
      label: '编辑草稿',
      run: async (ctx) => {
        const rec = ctx.record || {};
        ctx.openFields(
          '编辑录取率规则草稿',
          [
            { key: 'versionNo', label: '版本号', span: 12 },
            { key: 'note', label: '版本备注', span: 12 },
            { key: 'config', label: '规则配置 config（JSON）', type: 'json', required: true, span: 24, rows: 14 },
          ],
          {
            versionNo: rec.versionNo ?? '',
            note: rec.note ?? '',
            config: rec.configJson ?? rec.config ?? {},
          },
          async (values) => {
            const body: Record<string, any> = { config: values.config };
            if (values.note !== undefined) body.note = values.note;
            if (values.versionNo !== undefined && values.versionNo !== '') body.versionNo = values.versionNo;
            await ctx.put(`/shlx/rate-rules/versions/${rec.id}`, body);
            ctx.message.success('草稿已保存');
            await ctx.reload();
          },
        );
      },
      visible: (r) => r.status === 'draft',
    },
    {
      key: 'simulate',
      label: '模拟',
      run: async (ctx) => {
        const rec = ctx.record || {};
        ctx.openFields(
          '规则模拟',
          [
            { key: 'academicScore', label: '学术成绩（0-100）', type: 'number', required: true, default: 80, span: 12 },
            { key: 'languageScore', label: '语言成绩（可选）', type: 'number', span: 12 },
          ],
          {},
          async (values) => {
            const res: any = await ctx.post(`/shlx/rate-rules/versions/${rec.id}/simulate`, {
              academicScore: values.academicScore,
              languageScore: values.languageScore,
            });
            const d = res?.data ?? res;
            ctx.message.success(`模拟结果：得分 ${d?.score ?? '—'}，等级 ${d?.grade ?? '—'}`);
          },
        );
      },
    },
    {
      key: 'regression',
      label: '回归',
      run: async (ctx) => {
        const rec = ctx.record || {};
        ctx.openFields(
          '规则回归（留空用最近测评记录）',
          [
            {
              key: 'records',
              label: '回归用例 records（JSON 数组，可选）',
              type: 'json',
              span: 24,
              rows: 10,
              help: '每项如 {"academicScore":80,"languageScore":7}；留空时后端取最近 20 条录取率测评记录。',
            },
          ],
          {},
          async (values) => {
            const body: Record<string, any> = {};
            if (values.records) body.records = values.records;
            const res: any = await ctx.post(`/shlx/rate-rules/versions/${rec.id}/regression`, body);
            const d = res?.data ?? res;
            ctx.message.success(
              `回归完成：通过 ${d?.passed ?? 0}/${d?.total ?? 0}，通过率 ${d?.passRate ?? 0}%${d?.passedAll ? '' : '（存在未通过用例）'}`,
            );
          },
        );
      },
    },
    {
      key: 'publish',
      label: '发布',
      primary: true,
      confirm: '确认发布该规则版本？发布后当前线上版本将归档。',
      path: '/shlx/rate-rules/versions/{id}/publish',
      successMsg: '规则已发布',
      visible: (r) => r.status === 'draft',
    },
    {
      key: 'rollback',
      label: '回滚发布',
      confirm: '确认将该历史版本重新发布？当前线上版本将归档。',
      path: '/shlx/rate-rules/versions/{id}/rollback',
      successMsg: '已基于该版本重新发布',
      visible: (r) => r.status === 'archived',
    },
  ],
  note: '已知后端问题：① 新建/编辑的 config 因服务端白名单为 config、实际列为 config_json，不会落库（configJson 为 null，模拟时使用默认 baseScore=60）；② 发布接口未校验回归结果，契约中“回归未通过返回 40901”当前未实现；③ 版本号为字符串（种子为 v1.0.0），留空自动生成时按数值 max+1，可能产生非 v 前缀版本号。',
};

// ---------------- 5. 其他测评 ----------------
const otherTests: ShlxResource = {
  key: 'other-tests',
  label: '其他测评',
  listPath: '/shlx/other-tests',
  rowKey: 'id',
  filters: [
    { key: 'keyword', placeholder: '编码 / 名称' },
    { key: 'status', type: 'select', options: STATUS_OPTIONS, placeholder: '状态' },
  ],
  columns: [
    { dataIndex: 'code', title: '编码', width: 150 },
    { dataIndex: 'name', title: '名称', width: 180 },
    { dataIndex: 'description', title: '描述', width: 260, ellipsis: true },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 100, colorMap: STATUS_COLORS },
    { dataIndex: 'sort', title: '排序', width: 70 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: {
    label: '测评',
    fields: [
      { key: 'code', label: '编码', required: true, placeholder: '如 immigration', span: 12 },
      { key: 'name', label: '名称', required: true, span: 12 },
      { key: 'description', label: '描述', type: 'textarea', span: 24, rows: 3 },
      { key: 'sort', label: '排序', type: 'number', default: 0, span: 12 },
    ],
  },
  edit: {
    fields: [
      { key: 'name', label: '名称', span: 12 },
      { key: 'sort', label: '排序', type: 'number', span: 12 },
      { key: 'description', label: '描述', type: 'textarea', span: 24, rows: 3 },
    ],
  },
  actions: [
    {
      key: 'publish',
      label: '发布',
      primary: true,
      confirm: '确认发布该测评？发布前至少需要 1 道题目。',
      path: '/shlx/other-tests/{id}/publish',
      successMsg: '测评已发布',
      visible: (r) => r.status !== 'published',
    },
  ],
  subResources: [
    {
      key: 'questions',
      label: '题目',
      kind: 'object',
      path: (p) => `/shlx/other-tests/${p.id}/questions`,
      savePath: (p) => `/shlx/other-tests/${p.id}/questions`,
      wrap: (v) => ({ questions: Array.isArray(v) ? v : v?.questions ?? [] }),
      hint: '题目为 JSON 数组，保存体自动包装为 {"questions":[...]}。每项：{seq,title,options:[{key,text}]}；GET 返回的是裸数组。',
    },
    {
      key: 'bands',
      label: '结果区间',
      kind: 'object',
      path: (p) => `/shlx/other-tests/${p.id}/bands`,
      savePath: (p) => `/shlx/other-tests/${p.id}/bands`,
      wrap: (v) => ({ bands: Array.isArray(v) ? v : v?.bands ?? [] }),
      hint: '结果区间为 JSON 数组，保存体自动包装为 {"bands":[...]}。每项：{minScore,maxScore,resultTitle,resultTextRich,adviceRich,sort}；GET 返回的是裸数组。',
    },
  ],
  note: '题目与结果区间在详情抽屉的关联页签中以 JSON 编辑保存；至少 1 道题目才能发布。',
};

// ---------------- 6. AI 配置 ----------------
const aiConfig: ShlxResource = {
  key: 'ai-config',
  label: 'AI 配置',
  listPath: '/shlx/ai/config',
  objectConfig: {
    hint: 'GET/PUT /shlx/ai/config；保存时合并服务端原对象，未在表单展示的字段原样保留。',
    fields: [
      { key: 'enabled', label: '启用 AI 能力', type: 'switch', span: 8 },
      { key: 'dailyQuota', label: '每日额度（次）', type: 'number', span: 8 },
      { key: 'model', label: '模型标识', span: 8, placeholder: '如 test-model / gpt-4o-mini' },
    ],
  },
};

// ---------------- 7. 翻译配置 ----------------
const translationConfig: ShlxResource = {
  key: 'translation-config',
  label: '翻译配置',
  listPath: '/shlx/translation/config',
  objectConfig: {
    hint: 'GET/PUT /shlx/translation/config；保存时合并服务端原对象。',
    fields: [
      { key: 'enabled', label: '启用翻译', type: 'switch', span: 8 },
      {
        key: 'provider',
        label: '翻译服务商',
        type: 'select',
        options: [
          { label: '未配置 none', value: 'none' },
          { label: 'DeepL', value: 'deepl' },
          { label: '百度翻译', value: 'baidu' },
          { label: '谷歌翻译', value: 'google' },
          { label: '有道翻译', value: 'youdao' },
        ],
        span: 8,
      },
      { key: 'dailyQuota', label: '每日额度（次）', type: 'number', span: 8 },
    ],
  },
};

// ---------------- 8. 功能开关 ----------------
const switches: ShlxResource = {
  key: 'switches',
  label: '功能开关',
  listPath: '/shlx/app-config/switches',
  objectConfig: {
    mode: 'items',
    itemsKey: 'items',
    rowKey: 'id',
    hint: 'GET/PUT /shlx/app-config/switches；整体保存体为 {"items":[...]}。identityScope 为身份数组（如 ["high_school","college"]），留空或 null 表示全身份生效。',
    itemColumns: [
      { dataIndex: 'switchKey', title: '开关 Key', width: 170 },
      { dataIndex: 'name', title: '名称', width: 170 },
      { dataIndex: 'enabled', title: '是否开启', type: 'boolean', width: 90 },
      { dataIndex: 'identityScope', title: '身份范围', type: 'json', width: 240 },
      { dataIndex: 'updateTime', title: '更新时间', type: 'datetime', width: 165 },
    ],
    itemFields: [
      { key: 'switchKey', label: '开关 Key', required: true, placeholder: '如 ai_qa / rate_test', span: 12 },
      { key: 'name', label: '显示名称', required: true, span: 12 },
      { key: 'enabled', label: '是否开启', type: 'switch', default: true, span: 12 },
      {
        key: 'identityScope',
        label: '身份范围（JSON 数组，留空 = 全部身份）',
        type: 'json',
        span: 24,
        rows: 4,
        help: '如 ["high_school","college"]；不限制时填 null 或留空。',
      },
    ],
  },
};

// ---------------- 9. 搜索配置 ----------------
const searchConfig: ShlxResource = {
  key: 'search-config',
  label: '搜索配置',
  listPath: '/shlx/app-config/search',
  objectConfig: {
    hint: 'GET/PUT /shlx/app-config/search；三个数组均为必填（可为空数组），保存时合并原对象。',
    fields: [
      {
        key: 'hotSearchWords',
        label: '搜索热词 hotSearchWords',
        type: 'json',
        span: 24,
        rows: 8,
        help: '元素：{scene:"global|community", keyword, sort, status, startAt, endAt}',
      },
      {
        key: 'hotSpots',
        label: '闪留学热点 hotSpots',
        type: 'json',
        span: 24,
        rows: 8,
        help: '元素：{title, heatValue, topicId, sort, status}',
      },
      {
        key: 'rateHotUniversities',
        label: '大家都在测院校 rateHotUniversities',
        type: 'json',
        span: 24,
        rows: 8,
        help: '元素：{universityId, universityName, sort, status}',
      },
    ],
  },
};

// ---------------- 10. 关于我们 ----------------
const about: ShlxResource = {
  key: 'about',
  label: '关于我们',
  listPath: '/shlx/app-config/about',
  objectConfig: {
    hint: 'GET/PUT /shlx/app-config/about；当前后端实际持久化字段为 appName、version（sys_config JSON），其余字段保存时会一并保留在配置 JSON 中。',
    fields: [
      { key: 'appName', label: '应用名称 appName', span: 12 },
      { key: 'version', label: '版本号 version', span: 12 },
    ],
  },
};

// ---------------- 11. 首页配置（专用面板） ----------------
const homeConfig: ShlxResource = {
  key: 'home-config',
  label: '首页配置',
  listPath: '/shlx/app-config/home/high_school',
  custom: 'homeConfig',
};

// ---------------- 12. 邀请活动 ----------------
const invite: ShlxResource = {
  key: 'invite',
  label: '邀请活动',
  listPath: '/shlx/app-config/invite',
  objectConfig: {
    hint: 'GET/PUT /shlx/app-config/invite；rules 后端按 JSON 原样存储（种子为空数组），保存时合并原对象。',
    fields: [
      { key: 'enabled', label: '启用邀请活动', type: 'switch', span: 8 },
      { key: 'startAt', label: '活动开始时间', type: 'datetime', span: 8 },
      { key: 'endAt', label: '活动结束时间', type: 'datetime', span: 8 },
      { key: 'couponAmount', label: '优惠券面额（元）', type: 'number', span: 8 },
      { key: 'cashbackText', label: '返现文案', span: 8 },
      { key: 'rules', label: '活动规则 rules（JSON）', type: 'json', span: 24, rows: 8, help: '可为规则数组或规则字符串。' },
    ],
  },
};

// ---------------- 13. 客服配置 ----------------
const customerService: ShlxResource = {
  key: 'customer-service',
  label: '客服配置',
  listPath: '/shlx/customer-service/config',
  objectConfig: {
    hint: 'GET/PUT /shlx/customer-service/config；channel 与 status 必填，保存时合并服务端原对象（含 id）。',
    fields: [
      {
        key: 'channel',
        label: '客服渠道 channel',
        type: 'select',
        required: true,
        options: [
          { label: '企业微信 wecom', value: 'wecom' },
          { label: '第三方在线客服 third_party_online', value: 'third_party_online' },
        ],
        span: 8,
      },
      {
        key: 'status',
        label: '状态 status',
        type: 'select',
        required: true,
        options: [
          { label: '启用 enabled', value: 'enabled' },
          { label: '停用 disabled', value: 'disabled' },
        ],
        span: 8,
      },
      { key: 'workHours', label: '工作时间 workHours', span: 8, placeholder: '如 09:00-18:00' },
      { key: 'entryUrl', label: '入口链接 entryUrl', span: 12 },
      { key: 'qrFileId', label: '二维码文件 ID qrFileId', span: 12 },
      { key: 'phone', label: '客服电话 phone', span: 12 },
    ],
  },
};

// ---------------- 14. 消息记录（只读） ----------------
const messageRecords: ShlxResource = {
  key: 'message-records',
  label: '消息记录',
  listPath: '/shlx/message-records',
  rowKey: 'id',
  detailPath: false,
  filters: [
    { key: 'keyword', placeholder: '标题 / 正文' },
    { key: 'userId', placeholder: '用户 ID' },
    { key: 'templateCode', placeholder: '模板编码' },
    { key: 'category', placeholder: '分类，如 APPOINTMENT' },
    {
      key: 'isRead',
      type: 'select',
      options: [
        { label: '已读', value: 1 },
        { label: '未读', value: 0 },
      ],
      placeholder: '是否已读',
    },
    ...isoRangeFilters('createdAtFrom', 'createdAtTo', '创建起', '创建止'),
  ],
  columns: [
    { dataIndex: 'userId', title: '用户 ID', width: 170 },
    { dataIndex: 'templateCode', title: '模板编码', width: 170 },
    { dataIndex: 'category', title: '分类', width: 120 },
    { dataIndex: 'title', title: '标题', width: 180, ellipsis: true },
    { dataIndex: 'subTitle', title: '副标题', width: 160, ellipsis: true },
    { dataIndex: 'content', title: '正文', width: 260, ellipsis: true },
    { dataIndex: 'bizType', title: '业务类型', width: 110 },
    { dataIndex: 'bizId', title: '业务 ID', width: 110 },
    { dataIndex: 'isRead', title: '已读', type: 'boolean', width: 70 },
    { dataIndex: 'readAt', title: '已读时间', type: 'datetime', width: 165 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
};

// ---------------- 15. AI 用量（只读） ----------------
const aiUsage: ShlxResource = {
  key: 'ai-usage',
  label: 'AI 用量',
  listPath: '/shlx/ai/usage/daily',
  rowKey: 'id',
  detailPath: false,
  filters: [
    { key: 'scene', placeholder: '场景，如 chat / evaluate' },
    ...isoRangeFilters('dateFrom', 'dateTo', '统计起', '统计止'),
  ],
  columns: [
    { dataIndex: 'statDate', title: '统计日期', width: 120 },
    { dataIndex: 'scene', title: '场景', width: 120 },
    { dataIndex: 'model', title: '模型', width: 150 },
    { dataIndex: 'requestCount', title: '请求数', width: 90 },
    { dataIndex: 'inputChars', title: '输入字符', width: 100 },
    { dataIndex: 'outputChars', title: '输出字符', width: 100 },
    { dataIndex: 'costAmount', title: '成本', type: 'money', width: 100 },
    { dataIndex: 'alertSent', title: '超量告警', type: 'boolean', width: 90 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  note: '当前统计日表可能无数据（空列表属正常）；日期筛选需传完整 ISO 时间，纯日期（YYYY-MM-DD）后端会返回 40001。',
};

// ---------------- 16. AI 会话 ----------------
const aiSessions: ShlxResource = {
  key: 'ai-sessions',
  label: 'AI 会话',
  listPath: '/shlx/ai/sessions',
  rowKey: 'id',
  filters: [{ key: 'keyword', placeholder: '会话标题' }],
  columns: [
    { dataIndex: 'id', title: '会话 ID', width: 180 },
    { dataIndex: 'userId', title: '用户 ID', width: 170 },
    { dataIndex: 'title', title: '标题', width: 220, ellipsis: true },
    { dataIndex: 'messageCount', title: '消息数', width: 90 },
    { dataIndex: 'totalChars', title: '总字符', width: 90 },
    { dataIndex: 'sensitiveHitCount', title: '敏感命中', width: 100 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
};

export const platformDomain: ShlxDomain = {
  title: '平台配置',
  description:
    '协议、消息模板、推送任务、录取率规则、其他测评、AI/翻译/搜索/功能开关/首页/邀请/客服等平台配置，以及消息记录、AI 用量与会话审计（真实对接 /shlx/** 接口）。',
  tabs: [
    agreements,
    messageTemplates,
    pushTasks,
    rateRules,
    otherTests,
    aiConfig,
    translationConfig,
    switches,
    searchConfig,
    about,
    homeConfig,
    invite,
    customerService,
    messageRecords,
    aiUsage,
    aiSessions,
  ],
};
