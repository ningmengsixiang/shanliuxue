import type { UserInfo } from '@vben/types';

import { requestClient } from '#/api/request';

interface RuoYiGetInfoResult {
  permissions?: string[];
  roles?: string[];
  user?: {
    avatar?: string;
    nickName?: string;
    remark?: string;
    userId?: number | string;
    userName?: string;
  };
}

/**
 * 获取用户信息(RuoYi: /getInfo → vben UserInfo)
 */
export async function getUserInfoApi() {
  const res = await requestClient.get<RuoYiGetInfoResult>('/getInfo');
  const user = res.user ?? {};
  const userInfo: UserInfo = {
    userId: String(user.userId ?? ''),
    username: user.userName ?? '',
    realName: user.nickName ?? user.userName ?? '',
    avatar: user.avatar ?? '',
    roles: res.roles ?? [],
    desc: user.remark ?? '',
    homePath: '/home',
    token: '',
  };
  return userInfo;
}
