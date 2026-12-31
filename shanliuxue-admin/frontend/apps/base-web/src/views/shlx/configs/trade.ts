import { h } from 'vue';
import { Modal } from 'ant-design-vue';

import type { ShlxDomain, ShlxField, ShlxResource } from '../types';

/** 通用状态色（引擎 autoColor 之外的显式映射，含真实库内取值） */
const ORDER_STATUS_COLORS: Record<string, string> = {
  pending_payment: 'orange',
  paid: 'blue',
  pending_ship: 'orange',
  pending_delivery: 'orange',
  delivered: 'blue',
  pending_receipt: 'blue',
  pending_review: 'orange',
  completed: 'green',
  cancelled: 'default',
  closed: 'default',
  refunded: 'red',
};
const ORDER_STATUS_LABELS: Record<string, string> = {
  pending_payment: '待支付',
  paid: '已支付',
  pending_ship: '待发货',
  pending_delivery: '待发货',
  delivered: '已发货',
  pending_receipt: '待收货',
  pending_review: '待评价',
  completed: '已完成',
  cancelled: '已取消',
  closed: '已关闭',
  refunded: '已退款',
};

const GOODS_STATUS_COLORS: Record<string, string> = {
  draft: 'default',
  scheduled: 'blue',
  on_shelf: 'green',
  published: 'green',
  off_shelf: 'default',
  offline: 'default',
};
const GOODS_STATUS_LABELS: Record<string, string> = {
  draft: '草稿',
  scheduled: '定时上架',
  on_shelf: '在售',
  published: '已发布',
  off_shelf: '已下架',
  offline: '已下线',
};

const AFTER_SALE_STATUS_COLORS: Record<string, string> = {
  pending: 'orange',
  processing: 'blue',
  resolved: 'green',
  closed: 'default',
  rejected: 'red',
};
const AFTER_SALE_STATUS_LABELS: Record<string, string> = {
  pending: '待处理',
  processing: '处理中',
  resolved: '已解决',
  closed: '已关闭',
  rejected: '已驳回',
};
const AFTER_SALE_TYPE_LABELS: Record<string, string> = {
  refund: '退款',
  resend: '补发',
  goods_not_received: '未收到货',
  link_invalid: '链接失效',
  other: '其他',
};

const REMIT_STATUS_COLORS: Record<string, string> = {
  pending: 'orange',
  pending_review: 'orange',
  pending_recheck: 'orange',
  approved: 'green',
  confirmed: 'green',
  rejected: 'red',
};
const REMIT_STATUS_LABELS: Record<string, string> = {
  pending: '待初审',
  pending_review: '待初审',
  pending_recheck: '待复核',
  approved: '已通过',
  confirmed: '已确认',
  rejected: '已驳回',
};

const ACCOUNT_STATUS_COLORS: Record<string, string> = { active: 'green', inactive: 'default' };
const COUPON_STATUS_COLORS: Record<string, string> = {
  draft: 'default',
  active: 'green',
  stopped: 'default',
  expired: 'default',
};
const COUPON_STATUS_LABELS: Record<string, string> = {
  draft: '草稿',
  active: '生效中',
  stopped: '已停用',
  expired: '已过期',
};
const RULE_STATUS_COLORS: Record<string, string> = { enabled: 'green', active: 'green', disabled: 'default' };
const ADJUST_STATUS_COLORS: Record<string, string> = {
  pending: 'orange',
  approved: 'green',
  rejected: 'red',
};
const LEDGER_TYPE_COLORS: Record<string, string> = {
  sign_in: 'green',
  earn: 'green',
  task: 'green',
  exchange: 'orange',
  adjust: 'blue',
  freeze: 'red',
  unfreeze: 'green',
};
const PAY_CHANNEL_COLORS: Record<string, string> = {
  WECHAT: 'green',
  ALIPAY: 'blue',
  POINTS: 'orange',
};
const PAY_CHANNEL_LABELS: Record<string, string> = {
  WECHAT: '微信',
  ALIPAY: '支付宝',
  POINTS: '积分',
};

/** 日期时间筛选：后端 parseDateTime 仅接受完整 ISO（YYYY-MM-DDTHH:mm:ss），纯日期会 40001 */
const ISO_DATE_PLACEHOLDER = 'ISO 时间，如 2026-12-29T00:00:00';

/** 通用统计弹窗（聚合接口返回单对象，表格无法直接渲染） */
function showObjectModal(title: string, data: any, columns?: { key: string; label: string; money?: boolean }[]) {
  const d = data && typeof data === 'object' ? data : {};
  const entries = columns
    ? columns.map((c) => {
        let v = d[c.key];
        if (v === null || v === undefined || v === '') v = '—';
        else if (c.money) v = `¥${v}`;
        return h('div', { style: 'display:flex;justify-content:space-between;padding:6px 0;border-bottom:1px dashed #eee;' }, [
          h('span', { style: 'color:#6b7280;' }, c.label),
          h('b', { style: 'margin-left:16px;' }, String(v)),
        ]);
      })
    : Object.entries(d)
        .filter(([, v]) => v !== null && typeof v !== 'object')
        .map(([k, v]) =>
          h('div', { style: 'display:flex;justify-content:space-between;padding:6px 0;border-bottom:1px dashed #eee;' }, [
            h('span', { style: 'color:#6b7280;' }, k),
            h('b', { style: 'margin-left:16px;' }, String(v)),
          ]),
        );
  const extra: any[] = [];
  if (Array.isArray(d.channels) && d.channels.length) {
    extra.push(
      h('div', { style: 'margin-top:12px;font-weight:600;' }, '按支付渠道'),
      h(
        'table',
        { style: 'width:100%;border-collapse:collapse;margin-top:6px;font-size:13px;' },
        [
          h('thead', null, h('tr', null, [h('th', { style: thStyle }, '渠道'), h('th', { style: thStyle }, '笔数'), h('th', { style: thStyle }, '金额')])),
          h(
            'tbody',
            null,
            d.channels.map((c: any) =>
              h('tr', null, [
                h('td', { style: tdStyle }, c.payChannel ?? '—'),
                h('td', { style: tdStyle }, String(c.cnt ?? 0)),
                h('td', { style: tdStyle }, `¥${c.amount ?? 0}`),
              ]),
            ),
          ),
        ],
      ),
    );
  }
  if (Array.isArray(d.byStatus) && d.byStatus.length) {
    extra.push(
      h('div', { style: 'margin-top:12px;font-weight:600;' }, '按状态'),
      h(
        'table',
        { style: 'width:100%;border-collapse:collapse;margin-top:6px;font-size:13px;' },
        [
          h('thead', null, h('tr', null, [h('th', { style: thStyle }, '状态'), h('th', { style: thStyle }, '笔数'), h('th', { style: thStyle }, '金额')])),
          h(
            'tbody',
            null,
            d.byStatus.map((c: any) =>
              h('tr', null, [
                h('td', { style: tdStyle }, c.status ?? '—'),
                h('td', { style: tdStyle }, String(c.cnt ?? 0)),
                h('td', { style: tdStyle }, `¥${c.amount ?? 0}`),
              ]),
            ),
          ),
        ],
      ),
    );
  }
  Modal.info({
    title,
    width: 640,
    content: h('div', null, [h('div', null, entries), ...extra]),
  });
}
const thStyle = 'text-align:left;padding:6px 8px;border-bottom:1px solid #e5e7eb;color:#6b7280;';
const tdStyle = 'padding:6px 8px;border-bottom:1px solid #f3f4f6;';

// ============================================================ 1. 订单
const orders: ShlxResource = {
  key: 'orders',
  label: '订单',
  listPath: '/shlx/orders',
  rowKey: 'id',
  filters: [
    { key: 'keyword', placeholder: '订单号模糊搜索' },
    { key: 'status', type: 'select', placeholder: '订单状态', options: Object.entries(ORDER_STATUS_LABELS).map(([value, label]) => ({ value, label })) },
    { key: 'userId', placeholder: '用户 ID（精确）' },
    { key: 'payChannel', type: 'select', placeholder: '支付渠道', options: Object.entries(PAY_CHANNEL_LABELS).map(([value, label]) => ({ value, label })) },
    { key: 'createdAtFrom', placeholder: `下单开始 ${ISO_DATE_PLACEHOLDER}`, width: 230 },
    { key: 'createdAtTo', placeholder: `下单结束 ${ISO_DATE_PLACEHOLDER}`, width: 230 },
  ],
  columns: [
    { dataIndex: 'id', title: '订单ID', width: 180 },
    { dataIndex: 'orderNo', title: '订单号', width: 180 },
    { dataIndex: 'userId', title: '用户ID', width: 170 },
    { dataIndex: 'goodsAmount', title: '商品金额', type: 'money', width: 100 },
    { dataIndex: 'payableAmount', title: '应付金额', type: 'money', width: 100 },
    { dataIndex: 'paidAmount', title: '实付金额', type: 'money', width: 100 },
    { dataIndex: 'payChannel', title: '支付渠道', type: 'tag', width: 90, colorMap: PAY_CHANNEL_COLORS, valueMap: PAY_CHANNEL_LABELS },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 100, colorMap: ORDER_STATUS_COLORS, valueMap: ORDER_STATUS_LABELS },
    { dataIndex: 'remark', title: '备注', width: 160, ellipsis: true },
    { dataIndex: 'paidAt', title: '支付时间', type: 'datetime', width: 165 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  detailLabel: '订单详情',
  actions: [
    {
      key: 'ship',
      label: '发货',
      primary: true,
      visible: (r) => ['paid', 'pending_ship', 'pending_delivery'].includes(String(r.status)),
      fields: [
        {
          key: 'deliveryType',
          label: '交付方式',
          type: 'select',
          required: true,
          options: [
            { label: '虚拟商品 VIRTUAL', value: 'VIRTUAL' },
            { label: '实物配送 PHYSICAL', value: 'PHYSICAL' },
            { label: '链接 LINK', value: 'link' },
            { label: '兑换码 REDEEM_CODE', value: 'redeem_code' },
            { label: '课程入口 COURSE_ENTRY', value: 'course_entry' },
          ],
        },
        {
          key: 'deliveryPayload',
          label: '交付内容（JSON，如 {"url":"..."} / {"codes":["..."]}）',
          type: 'json',
          span: 24,
          rows: 6,
        },
        { key: 'remark', label: '发货备注', type: 'textarea', span: 24 },
      ],
      body: (_r, v) => ({
        deliveryType: v.deliveryType,
        deliveryPayload: v.deliveryPayload,
        remark: v.remark,
      }),
      path: '/shlx/orders/{id}/ship',
      successMsg: '发货成功',
    },
    {
      key: 'close',
      label: '关闭订单',
      danger: true,
      visible: (r) => !['completed', 'cancelled', 'closed', 'refunded'].includes(String(r.status)),
      fields: [{ key: 'reason', label: '关闭原因', type: 'textarea', required: true, span: 24 }],
      body: (_r, v) => ({ reason: v.reason }),
      path: '/shlx/orders/{id}/close',
      successMsg: '订单已关闭',
    },
    {
      key: 'remark',
      label: '订单备注',
      fields: [{ key: 'remark', label: '内部备注（仅后台可见）', type: 'textarea', required: true, span: 24 }],
      body: (_r, v) => ({ remark: v.remark }),
      path: '/shlx/orders/{id}/remark',
      successMsg: '备注已保存',
    },
  ],
  note: '订单详情含订单项、交付记录与状态日志。发货仅对已支付/待发货状态开放；关闭后状态置为 cancelled 并记录取消原因。',
};

// ============================================================ 2. 商品
const goodsFields: ShlxField[] = [
  { key: 'name', label: '商品名称', required: true, span: 16 },
  { key: 'tagCodes', label: '标签（回车添加）', type: 'tags', span: 8 },
  { key: 'coverFileId', label: '封面文件ID', span: 8 },
  { key: 'pointsPrice', label: '积分价', type: 'number', span: 8, default: 0 },
  { key: 'cashPrice', label: '现金价（元）', type: 'number', span: 8, default: 0 },
  { key: 'virtualGoods', label: '虚拟商品', type: 'switch', span: 8, default: true },
  {
    key: 'deliveryType',
    label: '交付方式',
    type: 'select',
    span: 8,
    options: [
      { label: '虚拟商品 VIRTUAL', value: 'VIRTUAL' },
      { label: '实物配送 PHYSICAL', value: 'PHYSICAL' },
      { label: '链接 LINK', value: 'link' },
      { label: '兑换码 REDEEM_CODE', value: 'redeem_code' },
      { label: '课程入口 COURSE_ENTRY', value: 'course_entry' },
    ],
  },
  { key: 'stock', label: '库存', type: 'number', span: 8, default: 0 },
  { key: 'limitPerUser', label: '每人限购（0=不限）', type: 'number', span: 8 },
  { key: 'sortWeight', label: '排序权重', type: 'number', span: 8, default: 0 },
  { key: 'deliveryPayload', label: '交付配置 JSON', type: 'json', span: 24, rows: 5 },
  { key: 'detailRich', label: '商品详情（富文本）', type: 'richtext', span: 24 },
];

const goods: ShlxResource = {
  key: 'goods',
  label: '商品',
  listPath: '/shlx/goods',
  rowKey: 'id',
  filters: [
    { key: 'keyword', placeholder: '商品名称' },
    {
      key: 'status',
      type: 'select',
      placeholder: '状态',
      options: Object.entries(GOODS_STATUS_LABELS).map(([value, label]) => ({ value, label })),
    },
  ],
  columns: [
    { dataIndex: 'id', title: '商品ID', width: 180 },
    { dataIndex: 'name', title: '名称', width: 200, ellipsis: true },
    { dataIndex: 'cashPrice', title: '现金价', type: 'money', width: 100 },
    { dataIndex: 'pointsPrice', title: '积分价', width: 90 },
    { dataIndex: 'stock', title: '库存', width: 70 },
    { dataIndex: 'soldCount', title: '销量', width: 70 },
    { dataIndex: 'deliveryType', title: '交付方式', width: 110 },
    { dataIndex: 'sortWeight', title: '排序', width: 70 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 90, colorMap: GOODS_STATUS_COLORS, valueMap: GOODS_STATUS_LABELS },
    { dataIndex: 'publishAt', title: '发布时间', type: 'datetime', width: 165 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: { label: '商品（草稿）', fields: goodsFields },
  edit: { fields: goodsFields },
  actions: [
    {
      key: 'publish',
      label: '发布',
      primary: true,
      visible: (r) => !['published', 'on_shelf'].includes(String(r.status)),
      confirm: '确认发布该商品？发布后 App 端可见。',
      path: '/shlx/goods/{id}/publish',
      successMsg: '已发布',
    },
    {
      key: 'offline',
      label: '下架',
      danger: true,
      visible: (r) => ['published', 'on_shelf'].includes(String(r.status)),
      confirm: '确认下架该商品？',
      path: '/shlx/goods/{id}/offline',
      successMsg: '已下架',
    },
    {
      key: 'sort',
      label: '排序',
      fields: [{ key: 'sortWeight', label: '排序权重（越大越靠前）', type: 'number', required: true, span: 24 }],
      body: (_r, v) => ({ sortWeight: v.sortWeight }),
      path: '/shlx/goods/{id}/sort',
      successMsg: '排序已更新',
    },
    {
      key: 'delete',
      label: '删除',
      danger: true,
      visible: (r) => r.status === 'draft',
      confirm: '确认删除该草稿商品？删除后不可恢复。',
      method: 'DELETE',
      path: '/shlx/goods/{id}',
      successMsg: '已删除',
    },
  ],
  note: '仅草稿状态可删除（前端按状态控制；后端当前未强制校验删除状态）。后端发布接口立即上架并写入 publishAt，暂不支持定时上架字段。',
};

// ============================================================ 3. 售后
const afterSales: ShlxResource = {
  key: 'after-sales',
  label: '售后',
  listPath: '/shlx/after-sales',
  rowKey: 'id',
  filters: [
    { key: 'keyword', placeholder: '工单号' },
    { key: 'orderId', placeholder: '订单 ID（精确）' },
    {
      key: 'type',
      type: 'select',
      placeholder: '类型',
      options: Object.entries(AFTER_SALE_TYPE_LABELS).map(([value, label]) => ({ value, label })),
    },
    {
      key: 'status',
      type: 'select',
      placeholder: '状态',
      options: Object.entries(AFTER_SALE_STATUS_LABELS).map(([value, label]) => ({ value, label })),
    },
  ],
  columns: [
    { dataIndex: 'id', title: '工单ID', width: 180 },
    { dataIndex: 'ticketNo', title: '工单号', width: 170 },
    { dataIndex: 'orderId', title: '订单ID', width: 170 },
    { dataIndex: 'type', title: '类型', type: 'tag', width: 100, valueMap: AFTER_SALE_TYPE_LABELS },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 90, colorMap: AFTER_SALE_STATUS_COLORS, valueMap: AFTER_SALE_STATUS_LABELS },
    { dataIndex: 'description', title: '问题描述', width: 260, ellipsis: true },
    { dataIndex: 'handlerId', title: '处理人', width: 160 },
    { dataIndex: 'result', title: '处理结果', width: 200, ellipsis: true },
    { dataIndex: 'closedAt', title: '关闭时间', type: 'datetime', width: 165 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: {
    label: '售后工单',
    fields: [
      { key: 'orderId', label: '订单 ID', required: true, span: 12 },
      {
        key: 'type',
        label: '售后类型',
        required: true,
        type: 'select',
        span: 12,
        options: Object.entries(AFTER_SALE_TYPE_LABELS).map(([value, label]) => ({ value, label })),
      },
      { key: 'description', label: '问题描述', type: 'textarea', required: true, span: 24, rows: 4 },
    ],
  },
  edit: {
    fields: [
      {
        key: 'status',
        label: '处理状态',
        type: 'select',
        span: 12,
        options: Object.entries(AFTER_SALE_STATUS_LABELS).map(([value, label]) => ({ value, label })),
      },
      { key: 'closedAt', label: '关闭时间', type: 'datetime', span: 12 },
      { key: 'result', label: '处理结果', type: 'textarea', span: 24, rows: 4 },
    ],
  },
  note: '保存处理结果时后端自动记录当前管理员为处理人（handlerId）；关闭时间需手动填写。',
};

// ============================================================ 4. 汇款记录
const remittances: ShlxResource = {
  key: 'remittances',
  label: '汇款记录',
  listPath: '/shlx/remittances',
  rowKey: 'id',
  filters: [
    { key: 'userId', placeholder: '用户 ID（精确）' },
    {
      key: 'status',
      type: 'select',
      placeholder: '状态',
      options: Object.entries(REMIT_STATUS_LABELS).map(([value, label]) => ({ value, label })),
    },
    { key: 'createdAtFrom', placeholder: `提交开始 ${ISO_DATE_PLACEHOLDER}`, width: 230 },
    { key: 'createdAtTo', placeholder: `提交结束 ${ISO_DATE_PLACEHOLDER}`, width: 230 },
  ],
  columns: [
    { dataIndex: 'id', title: '汇款单ID', width: 180 },
    { dataIndex: 'userId', title: '用户ID', width: 170 },
    { dataIndex: 'amount', title: '汇款金额', type: 'money', width: 110 },
    { dataIndex: 'currency', title: '币种', width: 70 },
    { dataIndex: 'remitTime', title: '汇款时间', type: 'datetime', width: 165 },
    { dataIndex: 'submittedAt', title: '提交时间', type: 'datetime', width: 165 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 100, colorMap: REMIT_STATUS_COLORS, valueMap: REMIT_STATUS_LABELS },
    { dataIndex: 'recheckRequired', title: '需复核', type: 'boolean', width: 80 },
    { dataIndex: 'rejectReason', title: '驳回原因', width: 180, ellipsis: true },
    { dataIndex: 'firstReviewedAt', title: '初审时间', type: 'datetime', width: 165 },
    { dataIndex: 'reviewedAt', title: '复核时间', type: 'datetime', width: 165 },
  ],
  detailLabel: '汇款详情（含审核日志）',
  actions: [
    {
      key: 'review',
      label: '初审',
      primary: true,
      visible: (r) => ['pending', 'pending_review', 'submitted'].includes(String(r.status)),
      fields: [
        {
          key: 'action',
          label: '初审结论',
          type: 'select',
          required: true,
          span: 24,
          options: [
            { label: '通过 approve', value: 'approve' },
            { label: '驳回 reject', value: 'reject' },
          ],
        },
        { key: 'remark', label: '审核备注（驳回时写入驳回原因）', type: 'textarea', span: 24, rows: 3 },
      ],
      body: (_r, v) => ({ action: v.action, remark: v.remark }),
      path: '/shlx/remittances/{id}/review',
      successMsg: '初审完成',
    },
    {
      key: 'recheck',
      label: '复核',
      primary: true,
      visible: (r) => r.status === 'pending_recheck',
      fields: [
        {
          key: 'action',
          label: '复核结论',
          type: 'select',
          required: true,
          span: 24,
          options: [
            { label: '通过 approve', value: 'approve' },
            { label: '驳回 reject', value: 'reject' },
          ],
        },
        { key: 'remark', label: '复核备注', type: 'textarea', span: 24, rows: 3 },
      ],
      body: (_r, v) => ({ action: v.action, remark: v.remark }),
      path: '/shlx/remittances/{id}/recheck',
      successMsg: '复核完成',
    },
  ],
  toolbar: [
    {
      key: 'statistics',
      label: '汇款统计',
      run: async (ctx) => {
        ctx.openFields(
          '汇款统计区间（可选）',
          [
            { key: 'dateFrom', label: '开始时间', type: 'datetime', span: 12 },
            { key: 'dateTo', label: '结束时间', type: 'datetime', span: 12 },
          ],
          {},
          async (values) => {
            const res = await ctx.get('/shlx/remittances/statistics', values);
            showObjectModal('汇款统计', res?.data ?? res);
          },
        );
      },
    },
  ],
  note: '初审通过且该单要求复核（recheckRequired=1）时进入「待复核」；复核通过后为已通过。统计接口为区间聚合对象，点击「汇款统计」查看。',
};

// ============================================================ 5. 收款账户
const accountFields: ShlxField[] = [
  { key: 'payeeName', label: '收款主体', required: true, span: 12 },
  { key: 'bankName', label: '开户行', required: true, span: 12 },
  {
    key: 'bankAccount',
    label: '完整银行账号（创建必填；编辑留空表示不修改）',
    span: 12,
    placeholder: '仅写入，列表/详情仅返回掩码',
  },
  { key: 'currency', label: '币种', span: 12, default: 'CNY' },
  { key: 'remarkRequired', label: '汇款备注要求', span: 24, placeholder: '如：请备注“学生姓名+汇款编号”' },
  { key: 'confirmFileId', label: '确认依据文件ID', span: 12 },
  { key: 'sort', label: '排序', type: 'number', span: 12, default: 0 },
  { key: 'isDefault', label: '设为默认账户', type: 'switch', span: 12, default: false },
  {
    key: 'status',
    label: '状态',
    type: 'select',
    span: 12,
    default: 'active',
    options: [
      { label: '启用 active', value: 'active' },
      { label: '停用 inactive', value: 'inactive' },
    ],
  },
];

const remittanceAccounts: ShlxResource = {
  key: 'remittance-accounts',
  label: '收款账户',
  listPath: '/shlx/remittance-accounts',
  rowKey: 'id',
  filters: [
    { key: 'keyword', placeholder: '收款主体 / 开户行' },
    {
      key: 'status',
      type: 'select',
      placeholder: '状态',
      options: [
        { label: '启用 active', value: 'active' },
        { label: '停用 inactive', value: 'inactive' },
      ],
    },
    { key: 'currency', placeholder: '币种（如 CNY）' },
  ],
  columns: [
    { dataIndex: 'id', title: '账户ID', width: 180 },
    { dataIndex: 'payeeName', title: '收款主体', width: 220, ellipsis: true },
    { dataIndex: 'bankName', title: '开户行', width: 200, ellipsis: true },
    { dataIndex: 'bankAccountMask', title: '账号掩码', width: 180 },
    { dataIndex: 'currency', title: '币种', width: 70 },
    { dataIndex: 'remarkRequired', title: '备注要求', width: 220, ellipsis: true },
    { dataIndex: 'isDefault', title: '默认', type: 'boolean', width: 70 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 90, colorMap: ACCOUNT_STATUS_COLORS },
    { dataIndex: 'sort', title: '排序', width: 70 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: { label: '收款账户', fields: accountFields },
  edit: { fields: accountFields },
  toolbar: [
    {
      key: 'appConfig',
      label: 'App 端收款配置',
      run: async (ctx) => {
        const res = await ctx.get('/shlx/remittance-accounts/app-config');
        showObjectModal('App 端当前启用账户', res?.data ?? res, [
          { key: 'payeeName', label: '收款主体' },
          { key: 'bankName', label: '开户行' },
          { key: 'bankAccountMask', label: '账号掩码' },
          { key: 'currency', label: '币种' },
          { key: 'remarkRequired', label: '汇款备注要求' },
        ]);
      },
    },
  ],
  note: '银行账号明文仅写入，保存后服务端生成掩码与哈希；设置默认账户会自动取消其它账户的默认标记。App 端配置取当前启用且排序最靠前的账户。',
};

// ============================================================ 6. 优惠券模板
const couponFields: ShlxField[] = [
  { key: 'name', label: '模板名称', required: true, span: 16 },
  { key: 'faceValue', label: '面额（元）', type: 'number', required: true, span: 8 },
  { key: 'threshold', label: '使用门槛（元，0=无门槛）', type: 'number', span: 8 },
  { key: 'pointsCost', label: '兑换所需积分', type: 'number', span: 8, default: 0 },
  {
    key: 'validType',
    label: '有效期类型',
    type: 'select',
    span: 8,
    default: 'RELATIVE',
    options: [
      { label: '领取后 N 天（RELATIVE / after_claim）', value: 'RELATIVE' },
      { label: '固定日期（FIXED / fixed）', value: 'FIXED' },
      { label: '领取后 N 天（after_claim）', value: 'after_claim' },
      { label: '固定日期（fixed）', value: 'fixed' },
    ],
  },
  { key: 'validStart', label: '固定有效期开始', type: 'datetime', span: 8 },
  { key: 'validEnd', label: '固定有效期结束', type: 'datetime', span: 8 },
  { key: 'validDays', label: '领取后有效天数', type: 'number', span: 8 },
  { key: 'totalQty', label: '发放总量', type: 'number', span: 8, default: 100 },
  { key: 'perUserLimit', label: '每人限领', type: 'number', span: 8, default: 1 },
  {
    key: 'applicableScope',
    label: '适用范围',
    type: 'select',
    span: 8,
    default: 'ALL',
    options: [
      { label: '全部 ALL / all', value: 'ALL' },
      { label: '全部 all（小写）', value: 'all' },
      { label: '指定商品 GOODS / goods', value: 'GOODS' },
      { label: '指定商品 goods（小写）', value: 'goods' },
      { label: '指定标签 TAG / tag', value: 'TAG' },
      { label: '指定标签 tag（小写）', value: 'tag' },
    ],
  },
  { key: 'applicableIds', label: '适用商品/标签 ID 数组（JSON）', type: 'json', span: 8, rows: 4 },
  {
    key: 'acquireChannel',
    label: '发放渠道',
    type: 'select',
    span: 8,
    default: 'CLAIM',
    options: [
      { label: '领取 CLAIM', value: 'CLAIM' },
      { label: '新人 NEWCOMER', value: 'NEWCOMER' },
      { label: '活动 ACTIVITY', value: 'ACTIVITY' },
      { label: '积分兑换 POINTS_EXCHANGE', value: 'POINTS_EXCHANGE' },
      { label: '定向发放 DIRECTED', value: 'DIRECTED' },
      { label: '新人 newcomer（小写）', value: 'newcomer' },
      { label: '活动 activity（小写）', value: 'activity' },
      { label: '积分兑换 points_exchange（小写）', value: 'points_exchange' },
      { label: '定向 directed（小写）', value: 'directed' },
    ],
  },
  { key: 'startAt', label: '活动开始时间', type: 'datetime', span: 8 },
  { key: 'endAt', label: '活动结束时间', type: 'datetime', span: 8 },
];

const couponTemplates: ShlxResource = {
  key: 'coupon-templates',
  label: '优惠券模板',
  listPath: '/shlx/coupon-templates',
  rowKey: 'id',
  filters: [
    { key: 'keyword', placeholder: '模板名称' },
    {
      key: 'status',
      type: 'select',
      placeholder: '状态',
      options: Object.entries(COUPON_STATUS_LABELS).map(([value, label]) => ({ value, label })),
    },
    { key: 'createdAtFrom', placeholder: `创建开始 ${ISO_DATE_PLACEHOLDER}`, width: 230 },
    { key: 'createdAtTo', placeholder: `创建结束 ${ISO_DATE_PLACEHOLDER}`, width: 230 },
  ],
  columns: [
    { dataIndex: 'id', title: '模板ID', width: 180 },
    { dataIndex: 'name', title: '名称', width: 180, ellipsis: true },
    { dataIndex: 'faceValue', title: '面额', type: 'money', width: 90 },
    { dataIndex: 'threshold', title: '门槛', type: 'money', width: 90 },
    { dataIndex: 'validType', title: '有效期类型', width: 120 },
    { dataIndex: 'totalQty', title: '总量', width: 70 },
    { dataIndex: 'issuedQty', title: '已发', width: 70 },
    { dataIndex: 'perUserLimit', title: '限领', width: 70 },
    { dataIndex: 'applicableScope', title: '适用范围', width: 100 },
    { dataIndex: 'acquireChannel', title: '渠道', width: 110 },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 90, colorMap: COUPON_STATUS_COLORS, valueMap: COUPON_STATUS_LABELS },
    { dataIndex: 'startAt', title: '开始时间', type: 'datetime', width: 165 },
    { dataIndex: 'endAt', title: '结束时间', type: 'datetime', width: 165 },
  ],
  create: { label: '优惠券模板', fields: couponFields },
  edit: { fields: couponFields },
  actions: [
    {
      key: 'publish',
      label: '生效',
      primary: true,
      visible: (r) => r.status === 'draft',
      confirm: '确认生效该优惠券模板？',
      path: '/shlx/coupon-templates/{id}/publish',
      successMsg: '已生效',
    },
    {
      key: 'stop',
      label: '停用',
      danger: true,
      visible: (r) => r.status === 'active',
      confirm: '确认停用该优惠券模板？',
      path: '/shlx/coupon-templates/{id}/stop',
      successMsg: '已停用',
    },
    {
      key: 'grant',
      label: '定向发放',
      primary: true,
      visible: (r) => r.status === 'active',
      fields: [
        {
          key: 'recipients',
          label: '发放对象（JSON 数组，每项 {"userId":"用户ID"} 或直接填用户ID字符串）',
          type: 'json',
          required: true,
          span: 24,
          rows: 8,
          placeholder: '[{"userId":"9000000000000000301"}]',
        },
        { key: 'quantity', label: '每人发放张数', type: 'number', span: 12, default: 1 },
      ],
      body: (r, v) => ({
        templateId: r.id,
        recipients: v.recipients,
        quantity: v.quantity,
      }),
      path: '/shlx/coupons/grant',
      successMsg: '发放请求已提交（结果见响应）',
    },
  ],
  toolbar: [
    {
      key: 'revoke',
      label: '回收优惠券实例',
      danger: true,
      fields: [
        { key: 'couponInstanceId', label: '优惠券实例 ID', required: true, span: 24 },
        { key: 'reason', label: '回收原因', type: 'textarea', required: true, span: 24, rows: 3 },
      ],
      run: async (ctx) => {
        ctx.openFields(
          '回收优惠券',
          [
            { key: 'couponInstanceId', label: '优惠券实例 ID', required: true, span: 24 },
            { key: 'reason', label: '回收原因', type: 'textarea', required: true, span: 24, rows: 3 },
          ],
          {},
          async (values) => {
            await ctx.post(`/shlx/coupons/${encodeURIComponent(String(values.couponInstanceId))}/revoke`, {
              reason: values.reason,
            });
            ctx.message.success('已回收');
            await ctx.reload();
          },
        );
      },
    },
  ],
  note: '仅草稿模板可编辑/生效；生效后可定向发放，发放对象为 JSON 数组。回收接口针对单张优惠券实例（仅未使用状态可回收），请在顶部「回收优惠券实例」中操作。',
};

// ============================================================ 7. 积分规则（items 对象配置）
const pointsRules: ShlxResource = {
  key: 'points-rules',
  label: '积分规则',
  listPath: '/shlx/points/rules',
  rowKey: 'id',
  objectConfig: {
    mode: 'items',
    itemsKey: 'items',
    rowKey: 'id',
    itemColumns: [
      { dataIndex: 'ruleType', title: '规则类型', width: 110 },
      { dataIndex: 'ruleKey', title: '规则键', width: 140 },
      { dataIndex: 'name', title: '名称', width: 180 },
      { dataIndex: 'rewardPoints', title: '奖励积分', width: 90 },
      { dataIndex: 'dailyLimit', title: '每日上限', width: 90 },
      { dataIndex: 'status', title: '状态', type: 'tag', width: 90, colorMap: RULE_STATUS_COLORS },
    ],
    itemFields: [
      {
        key: 'ruleType',
        label: '规则类型',
        type: 'select',
        required: true,
        span: 12,
        default: 'CHECKIN',
        options: [
          { label: '签到 CHECKIN', value: 'CHECKIN' },
          { label: '任务 TASK', value: 'TASK' },
          { label: '其他 other', value: 'other' },
        ],
      },
      { key: 'ruleKey', label: '规则键（唯一）', required: true, span: 12 },
      { key: 'name', label: '规则名称', required: true, span: 12 },
      { key: 'rewardPoints', label: '奖励积分', type: 'number', required: true, span: 12, default: 0 },
      { key: 'dailyLimit', label: '每日上限（次）', type: 'number', span: 12, default: 1 },
      { key: 'status', label: '状态', type: 'select', span: 12, default: 'enabled', options: [
        { label: '启用 enabled', value: 'enabled' },
        { label: '停用 disabled', value: 'disabled' },
      ] },
      {
        key: 'config',
        label: '判定参数 JSON（写入键 config）',
        type: 'json',
        span: 24,
        rows: 5,
        placeholder: '如 {"metric":"favorite","target":1}',
      },
    ],
    hint:
      '整体保存：后端先删除全部规则再按 items 重新插入（POST/PUT /shlx/points/rules，body {"items":[...]}）。' +
      '注意：GET 返回的参数字段为 configJson，但当前保存接口只读取 config 键；编辑已有规则时需在「判定参数 JSON」中重新填写，否则保存会清空该规则参数（后端字段不一致，已登记）。',
  },
};

// ============================================================ 8. 对账汇总（聚合对象）
const reconciliation: ShlxResource = {
  key: 'reconciliation',
  label: '对账汇总',
  listPath: '/shlx/orders/reconciliation',
  detailPath: false,
  paginated: false,
  columns: [
    { dataIndex: 'totalOrders', title: '订单总数', width: 110 },
    { dataIndex: 'paidOrders', title: '已支付订单', width: 110 },
    { dataIndex: 'paidAmount', title: '支付金额', type: 'money', width: 120 },
    { dataIndex: 'refundCount', title: '退款笔数', width: 100 },
  ],
  toolbar: [
    {
      key: 'query',
      label: '查询对账汇总',
      primary: true,
      run: async (ctx) => {
        ctx.openFields(
          '对账区间（可选；不填为全部时间）',
          [
            { key: 'dateFrom', label: '开始时间', type: 'datetime', span: 12 },
            { key: 'dateTo', label: '结束时间', type: 'datetime', span: 12 },
          ],
          {},
          async (values) => {
            const res = await ctx.get('/shlx/orders/reconciliation', values);
            showObjectModal('订单对账汇总', res?.data ?? res, [
              { key: 'totalOrders', label: '订单总数' },
              { key: 'paidOrders', label: '已支付订单数' },
              { key: 'paidAmount', label: '支付金额', money: true },
              { key: 'refundCount', label: '退款笔数' },
            ]);
          },
        );
      },
    },
  ],
  note: '该接口返回区间聚合对象（非明细分页列表），表格区域仅展示当前接口返回的汇总字段；点击右上角「查询对账汇总」可按时间区间查询，并查看分渠道金额。时间参数需为完整 ISO（YYYY-MM-DDTHH:mm:ss），纯日期会被后端拒绝。',
};

// ============================================================ 9. 积分流水
const pointsLedger: ShlxResource = {
  key: 'points-ledger',
  label: '积分流水',
  listPath: '/shlx/points/ledger',
  rowKey: 'id',
  detailPath: false,
  filters: [
    { key: 'userId', placeholder: '用户 ID（精确）' },
    {
      key: 'changeType',
      type: 'select',
      placeholder: '变动类型',
      options: [
        { label: '签到 sign_in', value: 'sign_in' },
        { label: '任务 earn/task', value: 'earn' },
        { label: '任务 task', value: 'task' },
        { label: '兑换 exchange', value: 'exchange' },
        { label: '调整 adjust', value: 'adjust' },
        { label: '冻结 freeze', value: 'freeze' },
        { label: '解冻 unfreeze', value: 'unfreeze' },
      ],
    },
    { key: 'createdAtFrom', placeholder: `开始 ${ISO_DATE_PLACEHOLDER}`, width: 230 },
    { key: 'createdAtTo', placeholder: `结束 ${ISO_DATE_PLACEHOLDER}`, width: 230 },
  ],
  columns: [
    { dataIndex: 'id', title: '流水ID', width: 180 },
    { dataIndex: 'userId', title: '用户ID', width: 170 },
    { dataIndex: 'changeType', title: '类型', type: 'tag', width: 100, colorMap: LEDGER_TYPE_COLORS },
    { dataIndex: 'changeAmount', title: '变动积分', width: 90 },
    { dataIndex: 'balanceAfter', title: '变动后余额', width: 100 },
    { dataIndex: 'bizType', title: '业务类型', width: 120 },
    { dataIndex: 'bizId', title: '业务单号', width: 180 },
    { dataIndex: 'remark', title: '备注', width: 240, ellipsis: true },
    { dataIndex: 'operatorId', title: '操作人', width: 160 },
    { dataIndex: 'createTime', title: '时间', type: 'datetime', width: 165 },
  ],
  note: '积分流水为只读列表（无单条详情接口）。changeAmount 正为增加、负为扣减。',
};

// ============================================================ 10. 积分调整
const pointsAdjustments: ShlxResource = {
  key: 'points-adjustments',
  label: '积分调整',
  listPath: '/shlx/points/adjustments',
  rowKey: 'id',
  detailPath: false,
  filters: [
    { key: 'userId', placeholder: '用户 ID（精确）' },
    {
      key: 'status',
      type: 'select',
      placeholder: '状态',
      options: [
        { label: '待审批 pending', value: 'pending' },
        { label: '已通过 approved', value: 'approved' },
        { label: '已驳回 rejected', value: 'rejected' },
      ],
    },
    { key: 'createdAtFrom', placeholder: `开始 ${ISO_DATE_PLACEHOLDER}`, width: 230 },
    { key: 'createdAtTo', placeholder: `结束 ${ISO_DATE_PLACEHOLDER}`, width: 230 },
  ],
  columns: [
    { dataIndex: 'id', title: '调整单ID', width: 180 },
    { dataIndex: 'userId', title: '用户ID', width: 170 },
    { dataIndex: 'amount', title: '调整积分', width: 100 },
    { dataIndex: 'reason', title: '原因', width: 260, ellipsis: true },
    { dataIndex: 'status', title: '状态', type: 'tag', width: 90, colorMap: ADJUST_STATUS_COLORS },
    { dataIndex: 'applicantId', title: '申请人', width: 150 },
    { dataIndex: 'approverId', title: '审批人', width: 150 },
    { dataIndex: 'rejectReason', title: '驳回原因', width: 200, ellipsis: true },
    { dataIndex: 'approvedAt', title: '审批时间', type: 'datetime', width: 165 },
    { dataIndex: 'createTime', title: '创建时间', type: 'datetime', width: 165 },
  ],
  create: {
    label: '积分调整申请',
    fields: [
      { key: 'userId', label: '用户 ID', required: true, span: 12 },
      { key: 'amount', label: '调整积分（正增负减，不可为 0）', type: 'number', required: true, span: 12 },
      { key: 'reason', label: '调整原因', type: 'textarea', required: true, span: 24, rows: 3 },
    ],
  },
  actions: [
    {
      key: 'approve',
      label: '通过',
      primary: true,
      visible: (r) => r.status === 'pending',
      confirm: '确认审批通过该积分调整？|amount|≥1000 的调整需审批，通过后立即写入积分流水。',
      body: { action: 'approve' },
      path: '/shlx/points/adjustments/{id}/decision',
      successMsg: '已通过',
    },
    {
      key: 'reject',
      label: '驳回',
      danger: true,
      visible: (r) => r.status === 'pending',
      fields: [{ key: 'reason', label: '驳回原因', type: 'textarea', required: true, span: 24, rows: 3 }],
      body: (_r, v) => ({ action: 'reject', reason: v.reason }),
      path: '/shlx/points/adjustments/{id}/decision',
      successMsg: '已驳回',
    },
  ],
  note: '|amount|≥1000 的调整进入待审批；小于阈值的申请创建后自动通过。后端禁止申请人与审批人为同一人（40901），用 admin 审批本人提交的单据会被拒绝。',
};

export const tradeDomain: ShlxDomain = {
  title: '交易与财务',
  description:
    '订单、商品、售后、汇款记录与收款账户、优惠券、积分规则/流水/调整及对账汇总（真实对接 /shlx/** 接口）。',
  tabs: [
    orders,
    goods,
    afterSales,
    remittances,
    remittanceAccounts,
    couponTemplates,
    pointsRules,
    reconciliation,
    pointsLedger,
    pointsAdjustments,
  ],
};
