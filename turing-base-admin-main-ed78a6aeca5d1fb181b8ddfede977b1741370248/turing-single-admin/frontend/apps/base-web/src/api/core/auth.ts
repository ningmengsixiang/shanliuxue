import { message } from 'ant-design-vue';

import { baseRequestClient, requestClient } from '#/api/request';

export namespace AuthApi {
  /** 登录接口参数(RuoYi 需要验证码 uuid 与答案) */
  export interface LoginParams {
    username?: string;
    password?: string;
    code?: string;
    uuid?: string;
  }

  /** 登录接口返回值(RuoYi 返回 token 字段) */
  export interface LoginResult {
    accessToken: string;
  }

  /** 验证码返回值 */
  export interface CaptchaResult {
    /** 是否开启验证码 */
    captchaEnabled?: boolean;
    /** base64 图片 */
    img: string;
    uuid: string;
  }
}

/**
 * 获取验证码(RuoYi: code/msg/img/uuid 在顶层,无 data 字段,用基础客户端)
 */
export async function getCaptchaApi() {
  return baseRequestClient.get<AuthApi.CaptchaResult>('/captchaImage');
}

/**
 * 登录
 */
export async function loginApi(data: AuthApi.LoginParams) {
  const res = await baseRequestClient.post<{
    code: number;
    msg?: string;
    token?: string;
  }>('/login', data);
  if (res.code !== 200 || !res.token) {
    message.error(res.msg || '登录失败');
    throw new Error(res.msg || '登录失败');
  }
  return { accessToken: res.token } as AuthApi.LoginResult;
}

/**
 * 退出登录
 */
export async function logoutApi() {
  return baseRequestClient.post('/logout');
}

/**
 * 获取用户权限码(RuoYi: /getInfo 返回 permissions)
 */
export async function getAccessCodesApi() {
  const res = await requestClient.get<{ permissions?: string[] }>('/getInfo');
  return res.permissions ?? [];
}
