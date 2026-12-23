import { beforeEach, describe, expect, it, vi } from 'vitest';

import {
  createShlxUserApi,
  disableShlxUserApi,
  getShlxUserDetailApi,
  getShlxUserListApi,
  resetShlxUserPasswordApi,
  updateShlxUserApi,
} from './system-admin';

const requestClientMock = vi.hoisted(() => ({
  delete: vi.fn(),
  get: vi.fn(),
  post: vi.fn(),
  put: vi.fn(),
}));

vi.mock('#/api/request', () => ({
  requestClient: requestClientMock,
}));

beforeEach(() => {
  vi.clearAllMocks();
});

describe('后台账号接口 /shlx/sys/users（I1-04 / REQ-ADM-074）', () => {
  it('列表映射分页、排序与筛选参数，并保留 mfaEnabled=false', async () => {
    requestClientMock.get.mockResolvedValue({
      rows: [{ userId: '1', username: 'admin', realName: '管理员' }],
      total: 1,
    });

    const result = await getShlxUserListApi(
      {
        currentPage: 2,
        pageSize: 20,
        sortBy: 'createdAt',
        sortOrder: 'desc',
      },
      {
        keyword: '张',
        status: 'enabled',
        roleId: '102',
        mfaEnabled: false,
      },
    );

    expect(requestClientMock.get).toHaveBeenCalledWith(
      '/shlx/sys/users',
      expect.objectContaining({
        params: expect.objectContaining({
          page: 2,
          pageSize: 20,
          sortBy: 'createdAt',
          sortOrder: 'desc',
          keyword: '张',
          status: 'enabled',
          roleId: '102',
          mfaEnabled: false,
        }),
      }),
    );
    expect(result).toEqual({
      items: [{ userId: '1', username: 'admin', realName: '管理员' }],
      total: 1,
    });
  });

  it('详情走 GET /shlx/sys/users/{id} 并返回 data', async () => {
    const detail = {
      userId: '12',
      username: 'zhang',
      realName: '张',
      roleIds: ['102'],
      sessionVersion: 0,
    };
    requestClientMock.get.mockResolvedValue({ data: detail });

    await expect(getShlxUserDetailApi('12')).resolves.toEqual(detail);
    expect(requestClientMock.get).toHaveBeenCalledWith('/shlx/sys/users/12');
  });

  it('创建走 POST 且 roleIds 为字符串数组', async () => {
    const payload = {
      username: 'zhang',
      realName: '张',
      roleIds: ['102', '103'],
      mfaEnabled: true,
      status: 'enabled',
    };
    requestClientMock.post.mockResolvedValue({ data: { userId: '12' } });

    await createShlxUserApi(payload);

    expect(requestClientMock.post).toHaveBeenCalledWith(
      '/shlx/sys/users',
      payload,
    );
  });

  it('更新走 PUT /shlx/sys/users/{id}，roleIds 全量覆盖', async () => {
    const payload = {
      realName: '张改',
      roleIds: ['102'],
      mfaEnabled: false,
    };
    requestClientMock.put.mockResolvedValue({ data: { userId: '12' } });

    await updateShlxUserApi('12', payload);

    expect(requestClientMock.put).toHaveBeenCalledWith(
      '/shlx/sys/users/12',
      payload,
    );
  });

  it('停用走 POST /shlx/sys/users/{id}/disable', async () => {
    requestClientMock.post.mockResolvedValue({
      data: { userId: '12', status: 'disabled', sessionVersion: 1 },
    });

    await disableShlxUserApi('12', { reason: '离职' });

    expect(requestClientMock.post).toHaveBeenCalledWith(
      '/shlx/sys/users/12/disable',
      { reason: '离职' },
    );
  });

  it('重置密码走 POST /shlx/sys/users/{id}/reset-password', async () => {
    const payload = {
      newPassword: 'Abcd123456',
      forceChangeOnNextLogin: true,
    };
    requestClientMock.post.mockResolvedValue({
      data: { userId: '12', sessionVersion: 2 },
    });

    await resetShlxUserPasswordApi('12', payload);

    expect(requestClientMock.post).toHaveBeenCalledWith(
      '/shlx/sys/users/12/reset-password',
      payload,
    );
  });
});
