export interface ShlxColumn {
  dataIndex: string;
  title: string;
  width?: number;
  ellipsis?: boolean;
}

export interface ShlxTab {
  columns: ShlxColumn[];
  filters?: { key: string; placeholder: string }[];
  key: string;
  kind?: 'list' | 'object';
  label: string;
  /** 列表行操作：UGC 审核 pass / take_down */
  moderation?: boolean;
  path: string;
  paginated?: boolean;
  primaryKey?: string;
}

export interface ShlxDomain {
  description: string;
  tabs: ShlxTab[];
  title: string;
}

const C = (dataIndex: string, title: string, width?: number, ellipsis = true): ShlxColumn => ({ dataIndex, title, width, ellipsis });

export const SHLX_DOMAINS: Record<string, ShlxDomain> = {
  content: {
    title: '内容运营',
    description: '院校、专业、案例、招生项目、学分项目、排名与录取率测试记录的统一运营视图（对接 /shlx/** 真实数据）。',
    tabs: [
      { key: 'universities', label: '院校库', path: '/shlx/universities', paginated: true, filters: [{ key: 'keyword', placeholder: '院校名称 / 别名' }], columns: [C('cnName', '中文名', 180), C('enName', '英文名', 220), C('countryCode', '国家', 80), C('city', '城市', 100), C('status', '状态', 90), C('sortWeight', '排序', 70)] },
      { key: 'majors', label: '专业库', path: '/shlx/majors', paginated: true, filters: [{ key: 'keyword', placeholder: '专业名称' }], columns: [C('cnName', '专业', 180), C('enName', '英文名', 200), C('categoryCode', '门类', 100), C('disciplineCode', '学科', 120), C('status', '状态', 90), C('sort', '排序', 70)] },
      { key: 'cases', label: '录取案例', path: '/shlx/cases', paginated: true, filters: [{ key: 'keyword', placeholder: '案例标题' }], columns: [C('title', '标题', 240), C('source', '来源', 90), C('status', '状态', 100), C('rejectReason', '驳回原因', 160), C('createTime', '创建时间', 170)] },
      { key: 'projects', label: '招生项目', path: '/shlx/enrollment-projects', paginated: true, filters: [{ key: 'keyword', placeholder: '项目名称' }], columns: [C('name', '项目名称', 240), C('duration', '时长', 90), C('tuitionText', '学费', 140), C('deadlineText', '截止', 130), C('status', '状态', 90)] },
      { key: 'credit', label: '学分项目', path: '/shlx/credit-projects', paginated: true, filters: [{ key: 'keyword', placeholder: '项目名称' }], columns: [C('name', '项目名称', 240), C('countryCode', '国家', 80), C('nature', '性质', 100), C('serviceFeeCny', '服务费(元)', 110), C('status', '状态', 90)] },
      { key: 'rankings', label: '排名榜单', path: '/shlx/ranking-boards', paginated: true, columns: [C('name', '榜单', 220), C('publisher', '发布机构', 140), C('category', '分类', 100), C('year', '年份', 80), C('status', '状态', 90)] },
      { key: 'rate-tests', label: '录取率测试', path: '/shlx/rate-tests/records', paginated: true, columns: [C('userId', '用户', 160), C('universityId', '院校', 160), C('projectStage', '申请阶段', 110), C('academicGrade', '学术档', 90), C('languageLevel', '语言档', 90), C('matchCategory', '匹配档位', 100), C('createTime', '测试时间', 170)] },
    ],
  },
  users: {
    title: '用户与预约',
    description: 'App 注册用户、实名认证、名师预约与线索池管理。',
    tabs: [
      { key: 'users', label: '用户列表', path: '/shlx/users', paginated: true, filters: [{ key: 'keyword', placeholder: '昵称 / 手机号' }, { key: 'identity', placeholder: '身份（如 STUDENT）' }, { key: 'certStatus', placeholder: '认证状态' }], columns: [C('nickname', '昵称', 130), C('phoneMasked', '手机号', 130), C('identity', '身份', 100), C('certStatus', '实名状态', 100), C('pointsBalance', '积分', 80), C('status', '状态', 90), C('createdAt', '注册时间', 170)] },
      { key: 'appointments', label: '预约管理', path: '/shlx/appointments', paginated: true, filters: [{ key: 'status', placeholder: '预约状态' }], columns: [C('id', '预约ID', 170), C('studentId', '学生ID', 170), C('teacherId', '老师ID', 170), C('schoolName', '院校', 160), C('major', '专业', 140), C('status', '状态', 100), C('createdAt', '创建时间', 170)] },
      { key: 'leads', label: '线索池', path: '/shlx/leads', paginated: true, filters: [{ key: 'status', placeholder: '线索状态' }], columns: [C('id', '线索ID', 170), C('name', '姓名', 110), C('phoneMask', '手机', 130), C('source', '来源', 110), C('status', '状态', 100), C('createTime', '创建时间', 170)] },
    ],
  },
  community: {
    title: '社区审核',
    description: 'UGC 帖子、评论、院校讨论、举报、申诉与敏感词的审核处置（支持通过 / 下架）。',
    tabs: [
      { key: 'posts', label: '帖子', path: '/shlx/posts', paginated: true, moderation: true, primaryKey: 'postId', filters: [{ key: 'keyword', placeholder: '标题关键词' }, { key: 'reviewStatus', placeholder: 'pending / passed / taken_down' }], columns: [C('postId', 'ID', 170), C('title', '标题', 220), C('categoryCode', '分类', 100), C('reviewStatus', '审核状态', 110), C('status', '状态', 90), C('isFeatured', '精选', 70), C('author', '作者', 130), C('likeCount', '赞', 70), C('commentCount', '评', 70), C('createdAt', '发布时间', 170)] },
      { key: 'comments', label: '评论', path: '/shlx/comments', paginated: true, moderation: true, primaryKey: 'commentId', filters: [{ key: 'keyword', placeholder: '评论内容' }, { key: 'reviewStatus', placeholder: '审核状态' }], columns: [C('commentId', 'ID', 170), C('postId', '帖子ID', 170), C('content', '内容', 240), C('author', '作者', 120), C('reviewStatus', '审核状态', 110), C('createdAt', '时间', 170)] },
      { key: 'discussions', label: '院校讨论', path: '/shlx/discussions', paginated: true, moderation: true, primaryKey: 'discussionId', filters: [{ key: 'keyword', placeholder: '标题 / 内容' }], columns: [C('discussionId', 'ID', 170), C('universityName', '院校', 160), C('title', '标题', 200), C('author', '作者', 120), C('reviewStatus', '审核状态', 110), C('createdAt', '时间', 170)] },
      { key: 'sensitive', label: '敏感词', path: '/shlx/sensitive-words', paginated: true, filters: [{ key: 'keyword', placeholder: '敏感词' }], columns: [C('wordId', 'ID', 170), C('word', '敏感词', 140), C('level', '级别', 90), C('category', '分类', 100), C('status', '状态', 90), C('createdAt', '创建时间', 170)] },
      { key: 'reports', label: '举报', path: '/shlx/reports', paginated: true, filters: [{ key: 'status', placeholder: '处理状态' }], columns: [C('reportId', 'ID', 170), C('targetType', '对象', 100), C('targetId', '对象ID', 170), C('reasonCode', '原因', 120), C('status', '状态', 100), C('createdAt', '举报时间', 170)] },
      { key: 'appeals', label: '申诉', path: '/shlx/appeals', paginated: true, filters: [{ key: 'status', placeholder: '申诉状态' }], columns: [C('appealId', 'ID', 170), C('contentType', '内容类型', 110), C('contentId', '内容ID', 170), C('appellant', '申诉人', 160), C('status', '状态', 100), C('createdAt', '申诉时间', 170)] },
    ],
  },
  trade: {
    title: '交易与财务',
    description: '订单、商品、售后、汇款认领、收款账户、优惠券与积分规则。',
    tabs: [
      { key: 'orders', label: '订单', path: '/shlx/orders', paginated: true, filters: [{ key: 'status', placeholder: '订单状态' }, { key: 'orderNo', placeholder: '订单号' }], columns: [C('id', '订单ID', 170), C('orderNo', '订单号', 180), C('userId', '用户ID', 160), C('paidAmount', '实付', 90), C('payChannel', '渠道', 90), C('status', '状态', 100), C('createTime', '下单时间', 170)] },
      { key: 'goods', label: '商品', path: '/shlx/goods', paginated: true, filters: [{ key: 'keyword', placeholder: '商品名称' }], columns: [C('id', 'ID', 170), C('name', '商品名', 200), C('pointsPrice', '积分价', 90), C('cashPrice', '现金价', 90), C('stock', '库存', 80), C('soldCount', '已售', 80), C('status', '状态', 90)] },
      { key: 'after-sales', label: '售后', path: '/shlx/after-sales', paginated: true, filters: [{ key: 'status', placeholder: '售后状态' }], columns: [C('id', '工单ID', 170), C('ticketNo', '工单号', 170), C('orderId', '订单ID', 170), C('type', '类型', 100), C('status', '状态', 100), C('createTime', '申请时间', 170)] },
      { key: 'remittances', label: '汇款记录', path: '/shlx/remittances', paginated: true, filters: [{ key: 'status', placeholder: '认领状态' }], columns: [C('id', '记录ID', 170), C('userId', '用户ID', 160), C('amount', '金额', 100), C('currency', '币种', 70), C('status', '状态', 100), C('createTime', '提交时间', 170)] },
      { key: 'accounts', label: '收款账户', path: '/shlx/remittance-accounts', paginated: true, columns: [C('id', 'ID', 170), C('payeeName', '收款方', 160), C('bankName', '开户行', 160), C('bankAccountMask', '账号', 160), C('currency', '币种', 70), C('isDefault', '默认', 70), C('status', '状态', 90)] },
      { key: 'coupons', label: '优惠券模板', path: '/shlx/coupon-templates', paginated: true, columns: [C('id', 'ID', 170), C('name', '名称', 180), C('faceValue', '面值', 90), C('threshold', '门槛', 90), C('totalQty', '总量', 80), C('issuedQty', '已发', 80), C('status', '状态', 90)] },
      { key: 'points', label: '积分规则', path: '/shlx/points/rules', kind: 'object', columns: [] },
    ],
  },
  platform: {
    title: '平台配置',
    description: '协议版本、消息模板、推送任务、录取率规则、其他测评、AI/首页/开关等平台级配置。',
    tabs: [
      { key: 'agreements', label: '协议管理', path: '/shlx/agreements', paginated: true, columns: [C('id', 'ID', 170), C('type', '类型', 140), C('version', '版本', 80), C('effectiveAt', '生效时间', 170), C('status', '状态', 90), C('publishedAt', '发布时间', 170)] },
      { key: 'messages', label: '消息模板', path: '/shlx/message-templates', paginated: true, columns: [C('id', 'ID', 170), C('code', '模板码', 170), C('titleTpl', '标题模板', 220), C('category', '分类', 110), C('status', '状态', 90)] },
      { key: 'push', label: '推送任务', path: '/shlx/push-tasks', paginated: true, columns: [C('id', 'ID', 170), C('title', '标题', 220), C('targetType', '目标', 100), C('sentCount', '已发送', 90), C('status', '状态', 100), C('createTime', '创建时间', 170)] },
      { key: 'rate-versions', label: '录取率规则', path: '/shlx/rate-rules/versions', paginated: true, columns: [C('id', 'ID', 170), C('versionNo', '版本', 130), C('status', '状态', 100), C('publishedAt', '发布时间', 170), C('note', '说明', 220)] },
      { key: 'other-tests', label: '其他测评', path: '/shlx/other-tests', paginated: true, columns: [C('id', 'ID', 170), C('code', '编码', 140), C('name', '名称', 180), C('status', '状态', 90), C('sort', '排序', 70)] },
      { key: 'ai-config', label: 'AI 配置', path: '/shlx/ai/config', kind: 'object', columns: [] },
      { key: 'translation-config', label: '翻译配置', path: '/shlx/translation/config', kind: 'object', columns: [] },
      { key: 'switches', label: '功能开关', path: '/shlx/app-config/switches', kind: 'object', columns: [] },
      { key: 'search-config', label: '搜索配置', path: '/shlx/app-config/search', kind: 'object', columns: [] },
      { key: 'about', label: '关于我们', path: '/shlx/app-config/about', kind: 'object', columns: [] },
    ],
  },
};
