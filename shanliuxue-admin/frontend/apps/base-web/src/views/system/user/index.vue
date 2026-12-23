<script lang="ts" setup>
import type { VbenFormProps } from '#/adapter/form';
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SysRole } from '#/api/system';
import type { ShlxSysUserDetail, ShlxSysUserItem } from '#/api/system-admin';

import { computed, onMounted, reactive, ref } from 'vue';

import { useAccessStore, useUserStore } from '@vben/stores';

import { BaseSearchTablePage, BaseStatusTag } from '@base/ui-kit';
import {
  Button,
  Descriptions,
  DescriptionsItem,
  Form,
  FormItem,
  Input,
  message,
  Modal,
  Select,
  Spin,
  Switch,
  Tag,
  Textarea,
} from 'ant-design-vue';
import dayjs from 'dayjs';

import { getRoleOptionselectApi } from '#/api/system';
import {
  createShlxUserApi,
  disableShlxUserApi,
  getShlxUserDetailApi,
  getShlxUserListApi,
  resetShlxUserPasswordApi,
  updateShlxUserApi,
} from '#/api/system-admin';

defineOptions({ name: 'SystemUser' });

const accessStore = useAccessStore();
const userStore = useUserStore();

function hasPermission(code: string) {
  return (
    accessStore.accessCodes.includes('*:*:*') ||
    accessStore.accessCodes.includes(code)
  );
}

const canView = computed(() => hasPermission('sys:user:view'));
const canEdit = computed(() => hasPermission('sys:user:edit'));
const currentUserId = computed(() => String(userStore.userInfo?.userId ?? ''));

const STATUS_OPTIONS = [
  { label: '启用', value: 'enabled' },
  { label: '停用', value: 'disabled' },
];

const MFA_OPTIONS = [
  { label: '已开启', value: true },
  { label: '未开启', value: false },
];

function statusText(status?: string) {
  return (
    STATUS_OPTIONS.find((item) => item.value === status)?.label ?? status ?? '-'
  );
}

function statusSemantic(status?: string) {
  return status === 'enabled' ? 'positive' : 'risk';
}

function displayText(value: unknown) {
  return value === null || value === undefined || value === ''
    ? '-'
    : String(value);
}

function formatDateTime(value: unknown) {
  if (value === null || value === undefined || value === '') {
    return '-';
  }
  const date = dayjs(value as string);
  return date.isValid() ? date.format('YYYY-MM-DD HH:mm:ss') : String(value);
}

const refreshKey = ref(0);

/* ---------------- 角色下拉（沿用模板角色选项接口，不新增后端接口） ---------------- */

const roleOptions = ref<SysRole[]>([]);

const roleSelectOptions = computed(() =>
  roleOptions.value.map((role) => ({
    label: role.roleName ?? role.roleKey ?? String(role.roleId),
    value: String(role.roleId),
  })),
);

onMounted(async () => {
  roleOptions.value = await getRoleOptionselectApi();
});

/* ---------------- 筛选与列表 ---------------- */

const formOptions = computed<VbenFormProps>(() => ({
  collapsed: true,
  schema: [
    {
      component: 'Input',
      componentProps: { placeholder: '请输入账号或姓名' },
      fieldName: 'keyword',
      label: '关键字',
    },
    {
      component: 'Select',
      componentProps: {
        allowClear: true,
        options: STATUS_OPTIONS,
        placeholder: '请选择状态',
      },
      fieldName: 'status',
      label: '状态',
    },
    {
      component: 'Select',
      componentProps: {
        allowClear: true,
        optionFilterProp: 'label',
        options: roleSelectOptions.value,
        placeholder: '请选择角色',
        showSearch: true,
      },
      fieldName: 'roleId',
      label: '角色',
    },
    {
      component: 'Select',
      componentProps: {
        allowClear: true,
        options: MFA_OPTIONS,
        placeholder: '请选择二次验证状态',
      },
      fieldName: 'mfaEnabled',
      label: '二次验证',
    },
  ],
  showCollapseButton: true,
  submitOnEnter: true,
}));

const gridOptions: VxeTableGridOptions = {
  columns: [
    { title: '序号', type: 'seq', width: 60 },
    {
      field: 'username',
      minWidth: 140,
      slots: { default: 'username' },
      sortable: true,
      title: '账号',
    },
    {
      field: 'realName',
      formatter: ({ cellValue }: any) => displayText(cellValue),
      minWidth: 120,
      sortable: true,
      title: '姓名',
    },
    {
      field: 'phoneMasked',
      formatter: ({ cellValue }: any) => displayText(cellValue),
      title: '手机号',
      width: 140,
    },
    {
      field: 'email',
      formatter: ({ cellValue }: any) => displayText(cellValue),
      minWidth: 180,
      title: '邮箱',
    },
    {
      field: 'roles',
      minWidth: 180,
      slots: { default: 'roles' },
      title: '角色',
    },
    { field: 'status', slots: { default: 'status' }, title: '状态', width: 90 },
    {
      field: 'mfaEnabled',
      slots: { default: 'mfa' },
      title: '二次验证',
      width: 100,
    },
    {
      field: 'lastLoginAt',
      formatter: ({ cellValue }: any) => formatDateTime(cellValue),
      sortable: true,
      title: '最近登录',
      width: 170,
    },
    {
      field: 'createdAt',
      formatter: ({ cellValue }: any) => formatDateTime(cellValue),
      sortable: true,
      title: '创建时间',
      width: 170,
    },
    {
      fixed: 'right',
      slots: { default: 'action' },
      title: '操作',
      width: 230,
    },
  ],
  height: 'auto',
  keepSource: true,
  pagerConfig: {},
  proxyConfig: {
    ajax: {
      query: async ({ page, sort }, formValues) =>
        await getShlxUserListApi(
          {
            ...page,
            sortBy: sort?.sortBy || undefined,
            sortOrder: sort?.order || undefined,
          },
          formValues ?? {},
        ),
    },
  },
  toolbarConfig: { custom: true, refresh: true, zoom: true },
};

/* ---------------- 查看详情 ---------------- */

const detailOpen = ref(false);
const detailLoading = ref(false);
const detail = ref<ShlxSysUserDetail>();

async function openDetail(row: ShlxSysUserItem) {
  detailOpen.value = true;
  detailLoading.value = true;
  detail.value = undefined;
  try {
    detail.value = await getShlxUserDetailApi(row.userId);
  } finally {
    detailLoading.value = false;
  }
}

/* ---------------- 新增 / 编辑 ---------------- */

const editOpen = ref(false);
const editLoading = ref(false);
const saving = ref(false);
const editingUserId = ref<null | string>(null);
/** 编辑时手机号无法回显明文；标记清空后提交空串（后端约定 phone='' 清空） */
const phoneCleared = ref(false);

function blankForm() {
  return {
    username: '',
    realName: '',
    phone: '',
    email: '',
    roleIds: [] as string[],
    mfaEnabled: false,
    status: 'enabled',
    initialPassword: '',
  };
}

const userForm = reactive(blankForm());

function openCreate() {
  editingUserId.value = null;
  phoneCleared.value = false;
  Object.assign(userForm, blankForm());
  editOpen.value = true;
}

async function openEdit(row: ShlxSysUserItem) {
  editingUserId.value = row.userId;
  phoneCleared.value = false;
  Object.assign(userForm, blankForm());
  editOpen.value = true;
  editLoading.value = true;
  try {
    const data = await getShlxUserDetailApi(row.userId);
    userForm.username = data.username ?? '';
    userForm.realName = data.realName ?? '';
    userForm.phone = '';
    userForm.email = data.email ?? '';
    userForm.roleIds = data.roleIds?.length
      ? [...data.roleIds]
      : (data.roles ?? []).map((role) => role.roleId);
    userForm.mfaEnabled = data.mfaEnabled === true;
    userForm.status = data.status || 'enabled';
  } finally {
    editLoading.value = false;
  }
}

function markPhoneCleared() {
  phoneCleared.value = true;
  userForm.phone = '';
}

function cancelPhoneClear() {
  phoneCleared.value = false;
}

async function submitUser() {
  if (!userForm.username.trim()) {
    message.warning('请填写账号');
    return;
  }
  if (!userForm.realName.trim()) {
    message.warning('请填写姓名');
    return;
  }
  if (editingUserId.value === null && userForm.roleIds.length === 0) {
    message.warning('请至少选择一个角色');
    return;
  }
  if (
    userForm.initialPassword &&
    (userForm.initialPassword.length < 8 ||
      userForm.initialPassword.length > 64)
  ) {
    message.warning('初始密码长度需为 8-64 位');
    return;
  }

  const phone = userForm.phone.trim();
  const email = userForm.email.trim();

  // 编辑态手机号：清空标记优先；有新值则更新；留空且未标记清空则省略（不变）
  const phonePayload: { phone?: string } = {};
  if (editingUserId.value !== null) {
    if (phoneCleared.value) {
      phonePayload.phone = '';
    } else if (phone) {
      phonePayload.phone = phone;
    }
  }

  saving.value = true;
  try {
    if (editingUserId.value === null) {
      await createShlxUserApi({
        username: userForm.username.trim(),
        realName: userForm.realName.trim(),
        email,
        roleIds: [...userForm.roleIds],
        mfaEnabled: userForm.mfaEnabled,
        status: userForm.status,
        ...(phone ? { phone } : {}),
        ...(userForm.initialPassword
          ? { initialPassword: userForm.initialPassword }
          : {}),
      });
      message.success('账号已创建');
    } else {
      await updateShlxUserApi(editingUserId.value, {
        realName: userForm.realName.trim(),
        email,
        roleIds: [...userForm.roleIds],
        mfaEnabled: userForm.mfaEnabled,
        // 编辑态不传 status：停用走专用 /disable 以便留痕与注销会话
        ...phonePayload,
      });
      message.success('账号已更新');
    }
    editOpen.value = false;
    refreshKey.value++;
  } finally {
    saving.value = false;
  }
}

/* ---------------- 停用 ---------------- */

function canDisable(row: ShlxSysUserItem) {
  return (
    canEdit.value &&
    row.status === 'enabled' &&
    row.userId !== '1' &&
    row.userId !== currentUserId.value
  );
}

function confirmDisable(row: ShlxSysUserItem) {
  Modal.confirm({
    title: '停用账号',
    content: `确认停用账号「${row.realName || row.username}」？停用后该账号的登录态将立即失效，需重新登录。`,
    okText: '停用',
    okType: 'danger',
    onOk: async () => {
      await disableShlxUserApi(row.userId, {});
      message.success('账号已停用');
      refreshKey.value++;
    },
  });
}

/* ---------------- 重置密码 ---------------- */

const resetOpen = ref(false);
const resetSaving = ref(false);
const resetUserId = ref<null | string>(null);
const resetUserName = ref('');
const resetForm = reactive({
  newPassword: '',
  confirmPassword: '',
  forceChangeOnNextLogin: true,
  reason: '',
});

function openReset(row: ShlxSysUserItem) {
  resetUserId.value = row.userId;
  resetUserName.value = row.realName || row.username;
  resetForm.newPassword = '';
  resetForm.confirmPassword = '';
  resetForm.forceChangeOnNextLogin = true;
  resetForm.reason = '';
  resetOpen.value = true;
}

async function submitResetPassword() {
  if (!resetUserId.value) return;
  if (
    !resetForm.newPassword ||
    resetForm.newPassword.length < 8 ||
    resetForm.newPassword.length > 64
  ) {
    message.warning('新密码长度需为 8-64 位');
    return;
  }
  if (resetForm.newPassword !== resetForm.confirmPassword) {
    message.warning('两次输入的密码不一致');
    return;
  }
  resetSaving.value = true;
  try {
    await resetShlxUserPasswordApi(resetUserId.value, {
      newPassword: resetForm.newPassword,
      forceChangeOnNextLogin: resetForm.forceChangeOnNextLogin,
      ...(resetForm.reason.trim() ? { reason: resetForm.reason.trim() } : {}),
    });
    message.success('密码已重置');
    resetOpen.value = false;
  } finally {
    resetSaving.value = false;
  }
}
</script>

<template>
  <BaseSearchTablePage
    :key="refreshKey"
    :form-options="formOptions"
    :grid-options="gridOptions"
  >
    <template #actions>
      <Button v-if="canEdit" type="primary" @click="openCreate">
        新增账号
      </Button>
    </template>

    <template #username="{ row }">
      <Button size="small" type="link" @click="openDetail(row)">
        {{ row.username || '-' }}
      </Button>
    </template>

    <template #roles="{ row }">
      <template v-if="row.roles?.length">
        <Tag v-for="role in row.roles" :key="role.roleId">
          {{ role.roleName || role.roleCode || role.roleId }}
        </Tag>
      </template>
      <span v-else class="muted-text">-</span>
    </template>

    <template #status="{ row }">
      <BaseStatusTag
        :semantic="statusSemantic(row.status)"
        :text="statusText(row.status)"
      />
    </template>

    <template #mfa="{ row }">
      <BaseStatusTag
        :semantic="row.mfaEnabled ? 'positive' : 'neutral'"
        :text="row.mfaEnabled ? '已开启' : '未开启'"
      />
    </template>

    <template #action="{ row }">
      <template v-if="canView">
        <Button size="small" type="link" @click="openDetail(row)">
          查看
        </Button>
      </template>
      <template v-if="canEdit">
        <Button size="small" type="link" @click="openEdit(row)"> 编辑 </Button>
        <Button
          v-if="canDisable(row)"
          danger
          size="small"
          type="link"
          @click="confirmDisable(row)"
        >
          停用
        </Button>
        <Button size="small" type="link" @click="openReset(row)">
          重置密码
        </Button>
      </template>
      <span v-if="!canView && !canEdit" class="muted-text">-</span>
    </template>
  </BaseSearchTablePage>

  <!-- 账号详情 -->
  <Modal
    v-model:open="detailOpen"
    :footer="null"
    title="账号详情"
    wrap-class-name="base-modal-md"
  >
    <Spin :spinning="detailLoading">
      <Descriptions v-if="detail" bordered :column="2" size="small">
        <DescriptionsItem label="账号">
          {{ displayText(detail.username) }}
        </DescriptionsItem>
        <DescriptionsItem label="姓名">
          {{ displayText(detail.realName) }}
        </DescriptionsItem>
        <DescriptionsItem label="手机号">
          {{ detail.phoneMasked || '未绑定' }}
        </DescriptionsItem>
        <DescriptionsItem label="邮箱">
          {{ displayText(detail.email) }}
        </DescriptionsItem>
        <DescriptionsItem :span="2" label="角色">
          <template v-if="detail.roles?.length">
            <Tag v-for="role in detail.roles" :key="role.roleId">
              {{ role.roleName || role.roleCode || role.roleId }}
            </Tag>
          </template>
          <span v-else class="muted-text">-</span>
        </DescriptionsItem>
        <DescriptionsItem label="状态">
          <BaseStatusTag
            :semantic="statusSemantic(detail.status)"
            :text="statusText(detail.status)"
          />
        </DescriptionsItem>
        <DescriptionsItem label="二次验证">
          <BaseStatusTag
            :semantic="detail.mfaEnabled ? 'positive' : 'neutral'"
            :text="detail.mfaEnabled ? '已开启' : '未开启'"
          />
        </DescriptionsItem>
        <DescriptionsItem label="最近登录">
          {{ formatDateTime(detail.lastLoginAt) }}
        </DescriptionsItem>
        <DescriptionsItem label="创建时间">
          {{ formatDateTime(detail.createdAt) }}
        </DescriptionsItem>
        <DescriptionsItem label="更新时间">
          {{ formatDateTime(detail.updatedAt) }}
        </DescriptionsItem>
        <DescriptionsItem label="会话版本">
          {{ detail.sessionVersion ?? 0 }}
        </DescriptionsItem>
      </Descriptions>
    </Spin>
  </Modal>

  <!-- 新增 / 编辑账号 -->
  <Modal
    v-model:open="editOpen"
    :confirm-loading="saving"
    ok-text="保存"
    :title="editingUserId !== null ? '编辑账号' : '新增账号'"
    wrap-class-name="base-modal-md"
    @ok="submitUser"
  >
    <Spin :spinning="editLoading">
      <Form layout="vertical">
        <div class="base-form-grid-2">
          <FormItem label="账号" required>
            <Input
              v-model:value="userForm.username"
              :disabled="editingUserId !== null"
              :maxlength="50"
              placeholder="请输入登录账号"
            />
          </FormItem>
          <FormItem label="姓名" required>
            <Input
              v-model:value="userForm.realName"
              :maxlength="50"
              placeholder="请输入姓名"
            />
          </FormItem>
          <FormItem label="手机号">
            <Input
              v-model:value="userForm.phone"
              :disabled="phoneCleared"
              :maxlength="20"
              :placeholder="
                editingUserId !== null
                  ? '留空表示不修改；如需清空请使用下方操作'
                  : '选填，加密存储'
              "
            />
            <Button
              v-if="
                editingUserId !== null && detail?.phoneMasked && !phoneCleared
              "
              size="small"
              type="link"
              @click="markPhoneCleared"
            >
              清空已绑定手机号（{{ detail.phoneMasked }}）
            </Button>
            <Button
              v-else-if="editingUserId !== null && phoneCleared"
              size="small"
              type="link"
              @click="cancelPhoneClear"
            >
              撤销清空
            </Button>
          </FormItem>
          <FormItem label="邮箱">
            <Input
              v-model:value="userForm.email"
              :maxlength="100"
              placeholder="请输入邮箱"
            />
          </FormItem>
          <FormItem label="角色" required>
            <Select
              v-model:value="userForm.roleIds"
              :options="roleSelectOptions"
              mode="multiple"
              option-filter-prop="label"
              placeholder="请选择角色（全量覆盖）"
              show-search
            />
          </FormItem>
          <FormItem label="二次验证">
            <Switch v-model:checked="userForm.mfaEnabled" />
          </FormItem>
          <FormItem v-if="editingUserId === null" label="状态">
            <Select v-model:value="userForm.status" :options="STATUS_OPTIONS" />
          </FormItem>
          <FormItem v-else label="当前状态">
            <BaseStatusTag
              :semantic="statusSemantic(userForm.status)"
              :text="statusText(userForm.status)"
            />
          </FormItem>
          <FormItem v-if="editingUserId === null" label="初始密码">
            <Input.Password
              v-model:value="userForm.initialPassword"
              :maxlength="64"
              placeholder="选填，8-64 位；留空由系统生成"
            />
          </FormItem>
        </div>
      </Form>
    </Spin>
  </Modal>

  <!-- 重置密码 -->
  <Modal
    v-model:open="resetOpen"
    :confirm-loading="resetSaving"
    ok-text="确定"
    :title="`重置密码 · ${resetUserName}`"
    wrap-class-name="base-modal-sm"
    @ok="submitResetPassword"
  >
    <Form layout="vertical">
      <div class="base-form-grid-1">
        <FormItem label="新密码" required>
          <Input.Password
            v-model:value="resetForm.newPassword"
            :maxlength="64"
            placeholder="请输入新密码（8-64 位）"
          />
        </FormItem>
        <FormItem label="确认密码" required>
          <Input.Password
            v-model:value="resetForm.confirmPassword"
            :maxlength="64"
            placeholder="请再次输入新密码"
          />
        </FormItem>
        <FormItem label="下次登录强制改密">
          <Switch v-model:checked="resetForm.forceChangeOnNextLogin" />
        </FormItem>
      </div>
      <FormItem label="重置原因">
        <Textarea
          v-model:value="resetForm.reason"
          :maxlength="255"
          :rows="2"
          placeholder="选填，不超过 255 字"
        />
      </FormItem>
    </Form>
  </Modal>
</template>

<style scoped>
.muted-text {
  color: var(--base-muted);
}
</style>
