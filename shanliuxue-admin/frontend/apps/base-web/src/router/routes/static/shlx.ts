import type { RouteRecordRaw } from 'vue-router';

/** 闪留学运营管理端静态路由（accessMode=frontend 时由本文件生成侧边栏菜单：单一入口、无模板菜单重复） */
const routes: RouteRecordRaw[] = [
  {
    path: '/shlx/dashboard',
    name: 'ShlxDashboard',
    component: () => import('#/views/shlx/DashboardPage.vue'),
    meta: { title: '闪留学工作台', icon: 'lucide:layout-dashboard', order: -2 },
  },
  {
    path: '/shlx/content',
    name: 'ShlxContent',
    component: () => import('#/views/shlx/content.vue'),
    meta: { title: '内容运营', icon: 'lucide:library', order: -1 },
  },
  {
    path: '/shlx/users',
    name: 'ShlxUsers',
    component: () => import('#/views/shlx/users.vue'),
    meta: { title: '用户与预约', icon: 'lucide:users', order: 0 },
  },
  {
    path: '/shlx/community',
    name: 'ShlxCommunity',
    component: () => import('#/views/shlx/community.vue'),
    meta: { title: '社区审核', icon: 'lucide:shield-check', order: 1 },
  },
  {
    path: '/shlx/trade',
    name: 'ShlxTrade',
    component: () => import('#/views/shlx/trade.vue'),
    meta: { title: '交易与财务', icon: 'lucide:receipt', order: 2 },
  },
  {
    path: '/shlx/platform',
    name: 'ShlxPlatform',
    component: () => import('#/views/shlx/platform.vue'),
    meta: { title: '平台配置', icon: 'lucide:settings', order: 3 },
  },
  {
    path: '/shlx/analytics',
    name: 'ShlxAnalytics',
    component: () => import('#/views/shlx/analytics.vue'),
    meta: { title: '数据看板', icon: 'lucide:chart-column', order: 4 },
  },
  {
    path: '/shlx/system',
    name: 'ShlxSystem',
    component: () => import('#/views/shlx/system.vue'),
    meta: { title: '系统管理', icon: 'lucide:shield', order: 5 },
  },
];

export default routes;
