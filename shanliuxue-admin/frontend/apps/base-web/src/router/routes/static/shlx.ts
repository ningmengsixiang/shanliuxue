import type { RouteRecordRaw } from 'vue-router';

/** 闪留学运营业务页（静态路由：登录即可见，不依赖后端菜单种子） */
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
];

export default routes;
