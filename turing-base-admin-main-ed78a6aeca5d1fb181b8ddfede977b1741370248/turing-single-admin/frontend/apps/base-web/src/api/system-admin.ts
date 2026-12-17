import { requestClient } from '#/api/request';

interface RuoYiListResult<T> {
  code: number;
  msg?: string;
  rows: T[];
  total: number;
}

interface PageQuery {
  currentPage: number;
  pageSize: number;
}

export interface MenuTreeNode {
  children?: MenuTreeNode[];
  id: number;
  label: string;
}

export interface SysMenu {
  children?: SysMenu[];
  component?: string;
  createTime?: string;
  icon?: string;
  isCache?: string;
  isFrame?: string;
  menuId: number;
  menuName: string;
  menuType?: string;
  orderNum?: number;
  parentId?: number;
  path?: string;
  perms?: string;
  query?: string;
  status?: string;
  visible?: string;
}

export async function getMenuListApi(params?: Record<string, any>) {
  const res = await requestClient.get<{ data?: SysMenu[] }>(
    '/system/menu/list',
    {
      params,
    },
  );
  return res.data ?? [];
}

export async function getMenuDetailApi(menuId: number) {
  const res = await requestClient.get<{ data?: SysMenu }>(
    `/system/menu/${menuId}`,
  );
  return res.data;
}

export async function getMenuTreeselectApi() {
  const res = await requestClient.get<{ data?: MenuTreeNode[] }>(
    '/system/menu/treeselect',
  );
  return res.data ?? [];
}

export function addMenuApi(data: Record<string, any>) {
  return requestClient.post('/system/menu', data);
}

export function updateMenuApi(data: Record<string, any>) {
  return requestClient.put('/system/menu', data);
}

export function deleteMenuApi(menuId: number) {
  return requestClient.delete(`/system/menu/${menuId}`);
}

/** 批量删除菜单(RuoYi: DELETE /system/menu/batch/{menuIds}) */
export function deleteMenuBatchApi(ids: number[]) {
  return requestClient.delete(`/system/menu/batch/${ids.join(',')}`);
}

export interface MenuAuthRoleData {
  checkedRoleIds: number[];
  roles: Record<string, any>[];
}

/** 菜单的授权角色(RuoYi: GET /system/menu/authRole/{menuId}) */
export async function getMenuAuthRoleApi(
  menuId: number,
): Promise<MenuAuthRoleData> {
  const res = await requestClient.get<{
    checkedRoleIds?: number[];
    roles?: Record<string, any>[];
  }>(`/system/menu/authRole/${menuId}`);
  return {
    checkedRoleIds: (res.checkedRoleIds ?? []).map(Number),
    roles: res.roles ?? [],
  };
}

/** 保存菜单的授权角色(RuoYi: PUT /system/menu/authRole, 集合语义) */
export function updateMenuAuthRoleApi(menuId: number, roleIds: number[]) {
  return requestClient.put('/system/menu/authRole', { menuId, roleIds });
}

export interface MenuAuthUser {
  deptName?: string;
  nickName?: string;
  roleNames?: string;
  userId: number;
  userName?: string;
}

/** 拥有菜单权限的用户(RuoYi: GET /system/menu/authUsers/{menuId}) */
export async function getMenuAuthUsersApi(menuId: number) {
  const res = await requestClient.get<{ data?: MenuAuthUser[] }>(
    `/system/menu/authUsers/${menuId}`,
  );
  return res.data ?? [];
}

export interface SysDictType {
  createTime?: string;
  dictId: number;
  dictName?: string;
  dictType: string;
  remark?: string;
  status?: string;
}

export interface SysDictData {
  cssClass?: string;
  dictCode: number;
  dictLabel: string;
  dictSort?: number;
  dictType?: string;
  dictValue: string;
  isDefault?: string;
  listClass?: string;
  remark?: string;
  status?: string;
}

export async function getDictTypeListApi(
  page: PageQuery,
  formValues: Record<string, any>,
) {
  const res = await requestClient.get<RuoYiListResult<SysDictType>>(
    '/system/dict/type/list',
    {
      params: {
        pageNum: page.currentPage,
        pageSize: page.pageSize,
        dictName: formValues?.dictName || undefined,
        dictType: formValues?.dictType || undefined,
        status: formValues?.status || undefined,
      },
    },
  );
  return { items: res.rows ?? [], total: res.total ?? 0 };
}

export async function getDictTypeDetailApi(dictId: number) {
  const res = await requestClient.get<{ data?: SysDictType }>(
    `/system/dict/type/${dictId}`,
  );
  return res.data;
}

export function addDictTypeApi(data: Record<string, any>) {
  return requestClient.post('/system/dict/type', data);
}

export function updateDictTypeApi(data: Record<string, any>) {
  return requestClient.put('/system/dict/type', data);
}

export function deleteDictTypeApi(dictId: number) {
  return requestClient.delete(`/system/dict/type/${dictId}`);
}

export async function getDictDataListApi(
  page: PageQuery,
  formValues: Record<string, any>,
) {
  const res = await requestClient.get<RuoYiListResult<SysDictData>>(
    '/system/dict/data/list',
    {
      params: {
        pageNum: page.currentPage,
        pageSize: page.pageSize,
        dictType: formValues?.dictType || undefined,
        dictLabel: formValues?.dictLabel || undefined,
        status: formValues?.status || undefined,
      },
    },
  );
  return { items: res.rows ?? [], total: res.total ?? 0 };
}

export async function getDictDataDetailApi(dictCode: number) {
  const res = await requestClient.get<{ data?: SysDictData }>(
    `/system/dict/data/${dictCode}`,
  );
  return res.data;
}

export function addDictDataApi(data: Record<string, any>) {
  return requestClient.post('/system/dict/data', data);
}

export function updateDictDataApi(data: Record<string, any>) {
  return requestClient.put('/system/dict/data', data);
}

export function deleteDictDataApi(dictCode: number) {
  return requestClient.delete(`/system/dict/data/${dictCode}`);
}

export interface SysConfig {
  configId: number;
  configKey: string;
  configName: string;
  configType?: string;
  configValue?: string;
  createTime?: string;
  remark?: string;
}

export async function getConfigListApi(
  page: PageQuery,
  formValues: Record<string, any>,
) {
  const res = await requestClient.get<RuoYiListResult<SysConfig>>(
    '/system/config/list',
    {
      params: {
        pageNum: page.currentPage,
        pageSize: page.pageSize,
        configName: formValues?.configName || undefined,
        configKey: formValues?.configKey || undefined,
        configType: formValues?.configType || undefined,
      },
    },
  );
  return { items: res.rows ?? [], total: res.total ?? 0 };
}

export async function getConfigDetailApi(configId: number) {
  const res = await requestClient.get<{ data?: SysConfig }>(
    `/system/config/${configId}`,
  );
  return res.data;
}

export function addConfigApi(data: Record<string, any>) {
  return requestClient.post('/system/config', data);
}

export function updateConfigApi(data: Record<string, any>) {
  return requestClient.put('/system/config', data);
}

export function deleteConfigApi(configId: number) {
  return requestClient.delete(`/system/config/${configId}`);
}

export interface SysNotice {
  createBy?: string;
  createTime?: string;
  noticeContent?: string;
  noticeId: number;
  noticeTitle: string;
  noticeType?: string;
  status?: string;
}

export async function getNoticeListApi(
  page: PageQuery,
  formValues: Record<string, any>,
) {
  const res = await requestClient.get<RuoYiListResult<SysNotice>>(
    '/system/notice/list',
    {
      params: {
        pageNum: page.currentPage,
        pageSize: page.pageSize,
        noticeTitle: formValues?.noticeTitle || undefined,
        noticeType: formValues?.noticeType || undefined,
        status: formValues?.status || undefined,
      },
    },
  );
  return { items: res.rows ?? [], total: res.total ?? 0 };
}

export async function getNoticeDetailApi(noticeId: number) {
  const res = await requestClient.get<{ data?: SysNotice }>(
    `/system/notice/${noticeId}`,
  );
  return res.data;
}

export function addNoticeApi(data: Record<string, any>) {
  return requestClient.post('/system/notice', data);
}

export function updateNoticeApi(data: Record<string, any>) {
  return requestClient.put('/system/notice', data);
}

export function deleteNoticeApi(noticeId: number) {
  return requestClient.delete(`/system/notice/${noticeId}`);
}

export interface SysOperLog {
  businessType?: number;
  costTime?: number;
  errorMsg?: string;
  jsonResult?: string;
  method?: string;
  operId: number;
  operIp?: string;
  operLocation?: string;
  operName?: string;
  operParam?: string;
  operTime?: string;
  operUrl?: string;
  requestMethod?: string;
  status?: number;
  title?: string;
}

export async function getOperLogListApi(
  page: PageQuery,
  formValues: Record<string, any>,
) {
  const res = await requestClient.get<RuoYiListResult<SysOperLog>>(
    '/monitor/operlog/list',
    {
      params: {
        pageNum: page.currentPage,
        pageSize: page.pageSize,
        title: formValues?.title || undefined,
        operName: formValues?.operName || undefined,
        businessType: formValues?.businessType || undefined,
        status: formValues?.status || undefined,
      },
    },
  );
  return { items: res.rows ?? [], total: res.total ?? 0 };
}

export function deleteOperLogApi(operIds: number[]) {
  return requestClient.delete(`/monitor/operlog/${operIds.join(',')}`);
}

export function cleanOperLogApi() {
  return requestClient.delete('/monitor/operlog/clean');
}

export interface SysLogininfor {
  browser?: string;
  infoId: number;
  ipaddr?: string;
  loginLocation?: string;
  loginTime?: string;
  msg?: string;
  os?: string;
  status?: string;
  userName?: string;
}

export async function getLogininforListApi(
  page: PageQuery,
  formValues: Record<string, any>,
) {
  const res = await requestClient.get<RuoYiListResult<SysLogininfor>>(
    '/monitor/logininfor/list',
    {
      params: {
        pageNum: page.currentPage,
        pageSize: page.pageSize,
        ipaddr: formValues?.ipaddr || undefined,
        userName: formValues?.userName || undefined,
        status: formValues?.status || undefined,
      },
    },
  );
  return { items: res.rows ?? [], total: res.total ?? 0 };
}

export function deleteLogininforApi(infoIds: number[]) {
  return requestClient.delete(`/monitor/logininfor/${infoIds.join(',')}`);
}

export function cleanLogininforApi() {
  return requestClient.delete('/monitor/logininfor/clean');
}

export function unlockLogininforApi(userName: string) {
  return requestClient.get(`/monitor/logininfor/unlock/${userName}`);
}

export interface SysOnline {
  browser?: string;
  deptName?: string;
  ipaddr?: string;
  loginLocation?: string;
  loginTime?: string;
  os?: string;
  tokenId: string;
  userName?: string;
}

export async function getOnlineListApi(
  page: PageQuery,
  formValues: Record<string, any>,
) {
  const res = await requestClient.get<RuoYiListResult<SysOnline>>(
    '/monitor/online/list',
    {
      params: {
        pageNum: page.currentPage,
        pageSize: page.pageSize,
        ipaddr: formValues?.ipaddr || undefined,
        userName: formValues?.userName || undefined,
      },
    },
  );
  return { items: res.rows ?? [], total: res.total ?? 0 };
}

export function forceLogoutApi(tokenId: string) {
  return requestClient.delete(`/monitor/online/${tokenId}`);
}

export interface SysJob {
  concurrent?: string;
  cronExpression?: string;
  invokeTarget?: string;
  jobGroup?: string;
  jobId: number;
  jobName: string;
  misfirePolicy?: string;
  nextValidTime?: string;
  status?: string;
}

export async function getJobListApi(
  page: PageQuery,
  formValues: Record<string, any>,
) {
  const res = await requestClient.get<RuoYiListResult<SysJob>>(
    '/monitor/job/list',
    {
      params: {
        pageNum: page.currentPage,
        pageSize: page.pageSize,
        jobName: formValues?.jobName || undefined,
        jobGroup: formValues?.jobGroup || undefined,
        status: formValues?.status || undefined,
      },
    },
  );
  return { items: res.rows ?? [], total: res.total ?? 0 };
}

export async function getJobDetailApi(jobId: number) {
  const res = await requestClient.get<{ data?: SysJob }>(
    `/monitor/job/${jobId}`,
  );
  return res.data;
}

export function addJobApi(data: Record<string, any>) {
  return requestClient.post('/monitor/job', data);
}

export function updateJobApi(data: Record<string, any>) {
  return requestClient.put('/monitor/job', data);
}

export function deleteJobApi(jobIds: number[]) {
  return requestClient.delete(`/monitor/job/${jobIds.join(',')}`);
}

export function changeJobStatusApi(jobId: number, status: string) {
  return requestClient.put('/monitor/job/changeStatus', { jobId, status });
}

export function runJobApi(jobId: number, jobGroup?: string) {
  return requestClient.put('/monitor/job/run', { jobId, jobGroup });
}

export async function getServerInfoApi() {
  const res = await requestClient.get<{ data?: Record<string, any> }>(
    '/monitor/server',
  );
  return res.data ?? {};
}

export interface CacheNameItem {
  cacheKey?: string;
  cacheName: string;
  remark?: string;
}

export interface CacheValueItem {
  cacheKey: string;
  cacheName: string;
  cacheValue: string;
}

export async function getCacheInfoApi() {
  const res = await requestClient.get<{ data?: Record<string, any> }>(
    '/monitor/cache',
  );
  return res.data ?? {};
}

export async function getCacheNamesApi() {
  const res = await requestClient.get<{ data?: CacheNameItem[] }>(
    '/monitor/cache/getNames',
  );
  return res.data ?? [];
}

export async function getCacheKeysApi(cacheName: string) {
  const res = await requestClient.get<{ data?: string[] }>(
    `/monitor/cache/getKeys/${cacheName}`,
  );
  return res.data ?? [];
}

export async function getCacheValueApi(cacheName: string, cacheKey: string) {
  const res = await requestClient.get<{ data?: CacheValueItem }>(
    `/monitor/cache/getValue/${cacheName}/${cacheKey}`,
  );
  return res.data;
}

export function clearCacheNameApi(cacheName: string) {
  return requestClient.delete(`/monitor/cache/clearCacheName/${cacheName}`);
}

export function clearCacheKeyApi(cacheKey: string) {
  return requestClient.delete(`/monitor/cache/clearCacheKey/${cacheKey}`);
}

export function clearCacheAllApi() {
  return requestClient.delete('/monitor/cache/clearCacheAll');
}

/** 已分配用户列表 GET /system/role/authUser/allocatedList */
export async function getAllocatedUserListApi(
  page: PageQuery,
  formValues: Record<string, any>,
) {
  const res = await requestClient.get<RuoYiListResult<Record<string, any>>>(
    '/system/role/authUser/allocatedList',
    {
      params: {
        pageNum: page.currentPage,
        pageSize: page.pageSize,
        roleId: formValues?.roleId,
        userName: formValues?.userName || undefined,
        phonenumber: formValues?.phonenumber || undefined,
      },
    },
  );
  return { items: res.rows ?? [], total: res.total ?? 0 };
}

/** 未分配用户列表 GET /system/role/authUser/unallocatedList */
export async function getUnallocatedUserListApi(
  page: PageQuery,
  formValues: Record<string, any>,
) {
  const res = await requestClient.get<RuoYiListResult<Record<string, any>>>(
    '/system/role/authUser/unallocatedList',
    {
      params: {
        pageNum: page.currentPage,
        pageSize: page.pageSize,
        roleId: formValues?.roleId,
        userName: formValues?.userName || undefined,
        phonenumber: formValues?.phonenumber || undefined,
      },
    },
  );
  return { items: res.rows ?? [], total: res.total ?? 0 };
}

/** 批量取消授权 PUT /system/role/authUser/cancelAll(参数型) */
export function cancelAuthUserAllApi(roleId: number, userIds: number[]) {
  return requestClient.put('/system/role/authUser/cancelAll', null, {
    params: { roleId, userIds: userIds.join(',') },
  });
}

/** 批量授权用户 PUT /system/role/authUser/selectAll(参数型) */
export function selectAuthUserAllApi(roleId: number, userIds: number[]) {
  return requestClient.put('/system/role/authUser/selectAll', null, {
    params: { roleId, userIds: userIds.join(',') },
  });
}
