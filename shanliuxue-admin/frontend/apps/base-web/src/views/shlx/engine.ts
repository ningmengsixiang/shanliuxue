import { Modal } from 'ant-design-vue';

import type {
  ShlxActionContext,
  ShlxColumn,
  ShlxField,
  ShlxRowAction,
} from './types';

/** 替换路径中的 {key} 占位符为 record 字段值 */
export function resolvePath(
  path: string | ((record: any) => string) | undefined,
  record: any,
): string {
  if (!path) return '';
  if (typeof path === 'function') return path(record || {});
  return path.replace(/\{(\w+)\}/g, (_m, k) => {
    const v = record?.[k];
    return v === undefined || v === null ? '' : encodeURIComponent(String(v));
  });
}

export function pickFields(fields: ShlxField[], initial: Record<string, any>, mergeDefaults = true) {
  const out: Record<string, any> = {};
  for (const f of fields) {
    if (initial && initial[f.key] !== undefined) out[f.key] = initial[f.key];
    else if (mergeDefaults && f.default !== undefined) out[f.key] = f.default;
  }
  return out;
}

/** 仅保留发生变化的字段（编辑提交用，后端为部分更新语义） */
export function changedPayload(
  values: Record<string, any>,
  original: Record<string, any> | undefined,
): Record<string, any> {
  const out: Record<string, any> = {};
  for (const k of Object.keys(values)) {
    const v = values[k];
    if (v === undefined) continue;
    if (!original) {
      out[k] = v;
      continue;
    }
    if (JSON.stringify(original[k] ?? null) !== JSON.stringify(v ?? null)) out[k] = v;
  }
  return out;
}

const TAG_COLORS: Record<string, string> = {
  active: 'green',
  approved: 'green',
  closed: 'default',
  completed: 'green',
  disabled: 'red',
  draft: 'default',
  enabled: 'green',
  failed: 'red',
  handled: 'green',
  normal: 'green',
  offline: 'default',
  passed: 'green',
  pending: 'orange',
  pending_approval: 'orange',
  pending_payment: 'orange',
  pending_recheck: 'orange',
  processing: 'blue',
  published: 'green',
  rejected: 'red',
  scheduled: 'blue',
  sent: 'green',
  stopped: 'default',
  taken_down: 'red',
  valid: 'red',
  banned: 'red',
  muted: 'orange',
};

export function autoColor(value: any): string {
  const k = String(value ?? '');
  if (TAG_COLORS[k]) return TAG_COLORS[k]!;
  if (/^(active|approved|enabled|normal|published|passed|completed|sent|handled|success)$/.test(k)) return 'green';
  if (/^(pending|pending_.*|processing|scheduled)$/.test(k)) return 'orange';
  if (/^(rejected|taken_down|banned|failed|disabled|revoked)$/.test(k)) return 'red';
  return 'default';
}

export function formatValue(col: ShlxColumn, value: any, record?: any): string {
  if (col.render) return col.render(record ?? ({ [col.dataIndex]: value } as any));
  if (value === null || value === undefined || value === '') return '—';
  if (col.valueMap && col.valueMap[String(value)] !== undefined) return col.valueMap[String(value)]!;
  if (col.type === 'boolean') return value === true || value === 1 || value === '1' || value === 'true' ? '是' : '否';
  if (col.type === 'datetime' && typeof value === 'string') return value.replace('T', ' ').replace(/\.\d+(?=[+-]\d|Z)/, '').slice(0, 19);
  if (col.type === 'money') return `¥${value}`;
  if (typeof value === 'object') return JSON.stringify(value);
  return String(value);
}

/** 把任意对象展开成可读的键值对（详情抽屉用） */
export function flattenObject(obj: any, prefix = '', depth = 0): { key: string; value: any }[] {
  const out: { key: string; value: any }[] = [];
  if (!obj || typeof obj !== 'object') return out;
  for (const [k, v] of Object.entries(obj)) {
    const key = prefix ? `${prefix}.${k}` : k;
    if (v && typeof v === 'object' && !Array.isArray(v) && depth < 2) {
      out.push(...flattenObject(v, key, depth + 1));
    } else {
      out.push({ key, value: v });
    }
  }
  return out;
}

export function showValue(v: any): string {
  if (v === null || v === undefined || v === '') return '—';
  if (typeof v === 'object') return JSON.stringify(v);
  return String(v);
}

/** 执行行/工具栏操作（声明式或自定义 run） */
export async function executeAction(action: ShlxRowAction, ctx: ShlxActionContext): Promise<void> {
  if (action.run) {
    await action.run(ctx);
    return;
  }
  const doRequest = async (values: Record<string, any> = {}) => {
    const path = resolvePath(action.path, ctx.record);
    const method = action.method || 'POST';
    let body: any;
    if (typeof action.body === 'function') body = action.body(ctx.record || {}, values);
    else if (action.body) body = { ...action.body, ...values };
    else body = { ...values };
    let res: any;
    if (method === 'DELETE') res = await ctx.del(path);
    else if (method === 'PUT') res = await ctx.put(path, body);
    else res = await ctx.post(path, body);
    if (res && typeof res === 'object' && res.code !== undefined && res.code !== 200) {
      ctx.message.error(res.msg || `操作失败（${res.code}）`);
      throw new Error(res.msg || 'failed');
    }
    ctx.message.success(action.successMsg || `${action.label}成功`);
    await ctx.reload();
  };

  if (action.fields && action.fields.length > 0) {
    const defaults = action.prefill ? action.prefill(ctx.record) : {};
    ctx.openFields(action.label, action.fields, defaults, async (values) => {
      await doRequest(values);
    });
    return;
  }
  if (action.confirm) {
    return new Promise<void>((resolve, reject) => {
      Modal.confirm({
        title: action.label,
        content: action.confirm,
        okText: '确认',
        cancelText: '取消',
        okButtonProps: action.danger ? { danger: true } : {},
        onOk: async () => {
          try {
            await doRequest({});
            resolve();
          } catch (error) {
            reject(error);
          }
        },
        onCancel: () => resolve(),
      });
    });
  }
  await doRequest({});
}

/** API 业务/HTTP 错误已由全局拦截器提示，此处只提示本地/校验类错误，避免重复 toast */
export function toastError(error: any, fallback: string, msg: typeof import('ant-design-vue').message) {
  if (error?.response || error?.isAxiosError || error?.__toasted) return;
  const text = error?.message || fallback;
  msg.error(text);
}
