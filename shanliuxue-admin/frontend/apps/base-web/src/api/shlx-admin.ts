import { requestClient } from '#/api/request';

/** 闪留学管理端运营接口（API-001 /shlx/**） */
export interface ShlxListResult<T = Record<string, any>> {
  rows?: T[];
  total?: number;
  data?: T[] | Record<string, any>;
  code?: number;
  msg?: string;
}

export async function shlxGet<T = any>(url: string, params?: Record<string, any>): Promise<T> {
  const res = await requestClient.get<any>(url, { params });
  return (res && (res.data ?? res)) as T;
}

export async function shlxRawGet(url: string, params?: Record<string, any>): Promise<any> {
  return requestClient.get<any>(url, { params });
}

export async function shlxPost(url: string, data?: Record<string, any>): Promise<any> {
  const res = await requestClient.post<any>(url, data ?? {});
  return res && (res.data ?? res);
}

export async function shlxPut(url: string, data?: Record<string, any>): Promise<any> {
  const res = await requestClient.put<any>(url, data ?? {});
  return res && (res.data ?? res);
}

export async function shlxDelete(url: string): Promise<any> {
  const res = await requestClient.delete<any>(url);
  return res && (res.data ?? res);
}

export function normalizeList(res: any): { rows: any[]; total: number } {
  if (!res) return { rows: [], total: 0 };
  if (Array.isArray(res.rows)) return { rows: res.rows, total: Number(res.total ?? res.rows.length) };
  if (Array.isArray(res.data)) return { rows: res.data, total: Number(res.total ?? res.data.length) };
  if (res.data && Array.isArray(res.data.items)) return { rows: res.data.items, total: Number(res.data.total ?? res.data.items.length) };
  if (res.data && Array.isArray(res.data.rows)) return { rows: res.data.rows, total: Number(res.data.total ?? res.data.rows.length) };
  return { rows: [], total: 0 };
}
