import type { RouteRecordRaw } from 'vue-router';

/** 兼容旧 /home 链接：统一跳转到闪留学运营工作台，避免出现两套工作台菜单 */
const routes: RouteRecordRaw[] = [
  {
    path: '/home',
    redirect: '/shlx/dashboard',
    meta: { hideInMenu: true, title: '工作台' },
    name: 'HomeRedirect',
  },
];

export default routes;
