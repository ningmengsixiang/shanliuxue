<script lang="ts" setup>
import type { VbenFormProps } from '#/adapter/form';
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SysJob } from '#/api/system-admin';

import { reactive, ref } from 'vue';

import { BaseSearchTablePage, BaseStatusTag } from '@base/ui-kit';
import {
  Button,
  Form,
  FormItem,
  Input,
  message,
  Modal,
  Select,
} from 'ant-design-vue';

import {
  addJobApi,
  changeJobStatusApi,
  deleteJobApi,
  getJobListApi,
  runJobApi,
  updateJobApi,
} from '#/api/system-admin';

defineOptions({ name: 'MonitorJob' });

const refreshKey = ref(0);
const saving = ref(false);

const formOptions: VbenFormProps = {
  collapsed: true,
  schema: [
    {
      component: 'Input',
      componentProps: { placeholder: '请输入任务名称' },
      fieldName: 'jobName',
      label: '任务名称',
    },
    {
      component: 'Select',
      componentProps: {
        allowClear: true,
        options: [
          { label: '默认', value: 'DEFAULT' },
          { label: '系统', value: 'SYSTEM' },
        ],
        placeholder: '请选择任务组名',
      },
      fieldName: 'jobGroup',
      label: '任务组名',
    },
    {
      component: 'Select',
      componentProps: {
        allowClear: true,
        options: [
          { label: '正常', value: '0' },
          { label: '暂停', value: '1' },
        ],
        placeholder: '请选择状态',
      },
      fieldName: 'status',
      label: '状态',
    },
  ],
  showCollapseButton: true,
  submitOnEnter: true,
};

const gridOptions: VxeTableGridOptions = {
  columns: [
    { title: '序号', type: 'seq', width: 60 },
    { field: 'jobName', minWidth: 180, title: '任务名称' },
    {
      field: 'jobGroup',
      slots: { default: 'jobGroup' },
      title: '任务组',
      width: 90,
    },
    { field: 'invokeTarget', minWidth: 220, title: '调用目标' },
    { field: 'cronExpression', title: 'cron 表达式', width: 150 },
    { field: 'nextValidTime', title: '下次执行时间', width: 170 },
    { field: 'status', slots: { default: 'status' }, title: '状态', width: 90 },
    { fixed: 'right', slots: { default: 'action' }, title: '操作', width: 230 },
  ],
  height: 'auto',
  keepSource: true,
  pagerConfig: {},
  proxyConfig: {
    ajax: {
      query: async ({ page }, formValues) =>
        await getJobListApi(page, formValues ?? {}),
    },
  },
  toolbarConfig: { custom: true, refresh: true, zoom: true },
};

const modalOpen = ref(false);
const editingId = ref<null | number>(null);

function blankForm() {
  return {
    jobName: '',
    jobGroup: 'DEFAULT',
    invokeTarget: '',
    cronExpression: '',
    misfirePolicy: '1',
    concurrent: '1',
    status: '1',
  };
}

const jobForm = reactive(blankForm());

function openCreate() {
  editingId.value = null;
  Object.assign(jobForm, blankForm());
  modalOpen.value = true;
}

function openEdit(row: SysJob) {
  editingId.value = row.jobId;
  Object.assign(jobForm, {
    jobName: row.jobName,
    jobGroup: row.jobGroup || 'DEFAULT',
    invokeTarget: row.invokeTarget ?? '',
    cronExpression: row.cronExpression ?? '',
    misfirePolicy: row.misfirePolicy || '1',
    concurrent: row.concurrent || '1',
    status: row.status || '1',
  });
  modalOpen.value = true;
}

async function saveJob() {
  if (!jobForm.jobName.trim() || !jobForm.invokeTarget.trim()) {
    message.warning('请填写任务名称和调用目标');
    return;
  }
  if (!jobForm.cronExpression.trim()) {
    message.warning('请填写 cron 执行表达式');
    return;
  }
  saving.value = true;
  try {
    const payload = {
      jobName: jobForm.jobName.trim(),
      jobGroup: jobForm.jobGroup,
      invokeTarget: jobForm.invokeTarget.trim(),
      cronExpression: jobForm.cronExpression.trim(),
      misfirePolicy: jobForm.misfirePolicy,
      concurrent: jobForm.concurrent,
      status: jobForm.status,
      ...(editingId.value ? { jobId: editingId.value } : {}),
    };
    await (editingId.value ? updateJobApi(payload) : addJobApi(payload));
    message.success('保存成功');
    modalOpen.value = false;
    refreshKey.value++;
  } finally {
    saving.value = false;
  }
}

function toggleStatus(row: SysJob) {
  const next = row.status === '0' ? '1' : '0';
  const action = next === '0' ? '启用' : '暂停';
  Modal.confirm({
    content: `确认${action}任务「${row.jobName}」?`,
    okText: action,
    onOk: async () => {
      await changeJobStatusApi(row.jobId, next);
      message.success(`已${action}`);
      refreshKey.value++;
    },
    title: `${action}任务`,
  });
}

function runOnce(row: SysJob) {
  Modal.confirm({
    content: `确认立即执行一次任务「${row.jobName}」?`,
    okText: '执行',
    onOk: async () => {
      await runJobApi(row.jobId, row.jobGroup);
      message.success('已触发执行');
    },
    title: '执行任务',
  });
}

function removeJob(row: SysJob) {
  Modal.confirm({
    content: `确认删除任务「${row.jobName}」?`,
    okText: '删除',
    okType: 'danger',
    onOk: async () => {
      await deleteJobApi([row.jobId]);
      message.success('已删除');
      refreshKey.value++;
    },
    title: '删除任务',
  });
}
</script>

<template>
  <BaseSearchTablePage
    :key="refreshKey"
    :form-options="formOptions"
    :grid-options="gridOptions"
  >
    <template #actions>
      <Button type="primary" @click="openCreate">新增任务</Button>
    </template>
    <template #jobGroup="{ row }">
      {{ row.jobGroup === 'SYSTEM' ? '系统' : '默认' }}
    </template>
    <template #status="{ row }">
      <BaseStatusTag
        :text="row.status === '0' ? '正常' : '暂停'"
        :tone="row.status === '0' ? 'green' : 'amber'"
      />
    </template>
    <template #action="{ row }">
      <Button size="small" type="link" @click="openEdit(row)">编辑</Button>
      <Button size="small" type="link" @click="toggleStatus(row)">
        {{ row.status === '0' ? '暂停' : '启用' }}
      </Button>
      <Button size="small" type="link" @click="runOnce(row)">执行</Button>
      <Button danger size="small" type="link" @click="removeJob(row)">
        删除
      </Button>
    </template>
  </BaseSearchTablePage>

  <Modal
    v-model:open="modalOpen"
    :confirm-loading="saving"
    ok-text="保存"
    :title="editingId ? `编辑任务 · ${jobForm.jobName}` : '新增任务'"
    wrap-class-name="base-modal-md"
    @ok="saveJob"
  >
    <Form layout="vertical">
      <div class="base-form-grid-2">
        <FormItem label="任务名称" required>
          <Input v-model:value="jobForm.jobName" placeholder="请输入任务名称" />
        </FormItem>
        <FormItem label="任务组名">
          <Select
            v-model:value="jobForm.jobGroup"
            :options="[
              { label: '默认', value: 'DEFAULT' },
              { label: '系统', value: 'SYSTEM' },
            ]"
          />
        </FormItem>
        <FormItem class="base-col-span-full" label="调用目标" required>
          <Input
            v-model:value="jobForm.invokeTarget"
            placeholder="如:ryTask.ryNoParams"
          />
        </FormItem>
        <FormItem class="base-col-span-full" label="cron 执行表达式" required>
          <Input
            v-model:value="jobForm.cronExpression"
            placeholder="如:0 0 2 * * ?"
          />
        </FormItem>
        <FormItem label="执行策略">
          <Select
            v-model:value="jobForm.misfirePolicy"
            :options="[
              { label: '立即执行', value: '1' },
              { label: '执行一次', value: '2' },
              { label: '放弃执行', value: '3' },
            ]"
          />
        </FormItem>
        <FormItem label="是否并发">
          <Select
            v-model:value="jobForm.concurrent"
            :options="[
              { label: '允许', value: '0' },
              { label: '禁止', value: '1' },
            ]"
          />
        </FormItem>
        <FormItem label="状态">
          <Select
            v-model:value="jobForm.status"
            :options="[
              { label: '正常', value: '0' },
              { label: '暂停', value: '1' },
            ]"
          />
        </FormItem>
      </div>
    </Form>
  </Modal>
</template>
