<script lang="ts" setup>
import type { VbenFormProps } from '#/adapter/form';
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { DictItemDetail, DictTypeItem } from '#/api/system-admin';

import { reactive, ref } from 'vue';

import { BaseSearchTablePage, BaseStatusTag } from '@base/ui-kit';
import {
  Button,
  Form,
  FormItem,
  Input,
  InputNumber,
  message,
  Modal,
  Select,
  Table,
  Textarea,
} from 'ant-design-vue';
import dayjs from 'dayjs';

import {
  addDictItemApi,
  addDictTypeApi,
  getDictTypeDetailApi,
  getDictTypeListApi,
  updateDictItemApi,
  updateDictTypeApi,
} from '#/api/system-admin';

defineOptions({ name: 'SystemDict' });

const STATUS_OPTIONS = [
  { label: '启用', value: 'enabled' },
  { label: '停用', value: 'disabled' },
];

function statusText(status?: string) {
  return (
    STATUS_OPTIONS.find((item) => item.value === status)?.label ?? status ?? '-'
  );
}

function statusTone(status?: string) {
  return status === 'enabled' ? 'green' : undefined;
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
const saving = ref(false);

const formOptions: VbenFormProps = {
  collapsed: true,
  schema: [
    {
      component: 'Input',
      componentProps: { placeholder: '请输入字典名称或字典类型' },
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
  ],
  showCollapseButton: true,
  submitOnEnter: true,
};

const gridOptions: VxeTableGridOptions = {
  columns: [
    { title: '序号', type: 'seq', width: 60 },
    {
      field: 'name',
      formatter: ({ cellValue }: any) => displayText(cellValue),
      minWidth: 160,
      sortable: true,
      title: '字典名称',
    },
    {
      field: 'code',
      formatter: ({ cellValue }: any) => displayText(cellValue),
      minWidth: 220,
      sortable: true,
      title: '字典类型',
    },
    { field: 'status', slots: { default: 'status' }, title: '状态', width: 90 },
    {
      field: 'remark',
      formatter: ({ cellValue }: any) => displayText(cellValue),
      minWidth: 160,
      title: '备注',
    },
    {
      field: 'createdAt',
      formatter: ({ cellValue }: any) => formatDateTime(cellValue),
      sortable: true,
      title: '创建时间',
      width: 170,
    },
    { fixed: 'right', slots: { default: 'action' }, title: '操作', width: 150 },
  ],
  height: 'auto',
  keepSource: true,
  pagerConfig: {},
  proxyConfig: {
    ajax: {
      query: async ({ page, sort }, formValues) =>
        await getDictTypeListApi(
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

const typeModalOpen = ref(false);
const editingTypeId = ref<null | string>(null);

function blankTypeForm() {
  return { code: '', name: '', status: 'enabled', remark: '' };
}

const typeForm = reactive(blankTypeForm());

function openCreateType() {
  editingTypeId.value = null;
  Object.assign(typeForm, blankTypeForm());
  typeModalOpen.value = true;
}

function openEditType(row: DictTypeItem) {
  editingTypeId.value = row.dictId;
  Object.assign(typeForm, {
    code: row.code ?? '',
    name: row.name ?? '',
    status: row.status || 'enabled',
    remark: row.remark ?? '',
  });
  typeModalOpen.value = true;
}

async function saveType() {
  const editingId = editingTypeId.value;
  const isEditing = editingId !== null;
  if (!typeForm.name.trim() || (!isEditing && !typeForm.code.trim())) {
    message.warning(isEditing ? '请填写字典名称' : '请填写字典名称和字典类型');
    return;
  }
  if (!isEditing && !/^[a-z][a-z0-9_]*$/.test(typeForm.code.trim())) {
    message.warning('字典类型需以小写字母开头,只能包含小写字母、数字和下划线');
    return;
  }
  saving.value = true;
  try {
    await (isEditing
      ? updateDictTypeApi(editingId, {
          name: typeForm.name.trim(),
          status: typeForm.status,
          remark: typeForm.remark,
        })
      : addDictTypeApi({
          code: typeForm.code.trim(),
          name: typeForm.name.trim(),
          status: typeForm.status,
          remark: typeForm.remark,
        }));
    message.success('保存成功');
    typeModalOpen.value = false;
    refreshKey.value++;
  } finally {
    saving.value = false;
  }
}

const dataListOpen = ref(false);
const currentType = ref<DictTypeItem>();
const dataLoading = ref(false);
const dataRows = ref<DictItemDetail[]>([]);

async function loadDictData() {
  const type = currentType.value;
  if (!type) {
    return;
  }
  dataLoading.value = true;
  try {
    const detail = await getDictTypeDetailApi(type.dictId);
    dataRows.value = detail?.items ?? [];
    if (detail) {
      currentType.value = { ...type, ...detail };
    }
  } finally {
    dataLoading.value = false;
  }
}

function openData(row: DictTypeItem) {
  currentType.value = row;
  dataRows.value = [];
  dataListOpen.value = true;
  loadDictData();
}

const dataColumns = [
  {
    customRender: ({ text }: any) => displayText(text),
    dataIndex: 'itemValue',
    key: 'itemValue',
    title: '字典标签',
    width: 160,
  },
  {
    customRender: ({ text }: any) => displayText(text),
    dataIndex: 'itemKey',
    key: 'itemKey',
    title: '字典键值',
    width: 140,
  },
  {
    customRender: ({ text }: any) => displayText(text),
    dataIndex: 'sort',
    key: 'sort',
    title: '排序',
    width: 70,
  },
  { key: 'status', title: '状态', width: 90 },
  { key: 'action', title: '操作', width: 90 },
];

const dataModalOpen = ref(false);
const editingItemId = ref<null | string>(null);

function blankDataForm() {
  return {
    extJson: '',
    itemKey: '',
    itemValue: '',
    sort: 0,
    status: 'enabled',
  };
}

const dataForm = reactive(blankDataForm());

function openCreateData() {
  editingItemId.value = null;
  Object.assign(dataForm, blankDataForm(), {
    sort: dataRows.value.length,
  });
  dataModalOpen.value = true;
}

function openEditData(row: DictItemDetail) {
  editingItemId.value = row.dictItemId;
  Object.assign(dataForm, {
    extJson: row.extJson ? JSON.stringify(row.extJson, null, 2) : '',
    itemKey: row.itemKey ?? '',
    itemValue: row.itemValue ?? '',
    sort: row.sort ?? 0,
    status: row.status || 'enabled',
  });
  dataModalOpen.value = true;
}

async function saveData() {
  if (!dataForm.itemValue.trim() || !dataForm.itemKey.trim()) {
    message.warning('请填写字典标签和字典键值');
    return;
  }
  let extJson: Record<string, unknown> | undefined;
  const extJsonText = dataForm.extJson.trim();
  if (extJsonText) {
    try {
      const parsed: unknown = JSON.parse(extJsonText);
      if (
        parsed === null ||
        typeof parsed !== 'object' ||
        Array.isArray(parsed)
      ) {
        message.warning('扩展 JSON 必须为 JSON 对象');
        return;
      }
      extJson = parsed as Record<string, unknown>;
    } catch {
      message.warning('扩展 JSON 格式不正确');
      return;
    }
  }
  saving.value = true;
  try {
    const payload = {
      itemKey: dataForm.itemKey.trim(),
      itemValue: dataForm.itemValue.trim(),
      sort: dataForm.sort,
      status: dataForm.status,
      ...(extJson === undefined ? {} : { extJson }),
    };
    const editingId = editingItemId.value;
    if (editingId !== null) {
      await updateDictItemApi(editingId, payload);
    } else if (currentType.value?.dictId) {
      await addDictItemApi({ ...payload, dictId: currentType.value.dictId });
    }
    message.success('保存成功');
    dataModalOpen.value = false;
    await loadDictData();
  } finally {
    saving.value = false;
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
      <Button type="primary" @click="openCreateType">新增字典</Button>
    </template>
    <template #status="{ row }">
      <BaseStatusTag
        :text="statusText(row.status)"
        :tone="statusTone(row.status)"
      />
    </template>
    <template #action="{ row }">
      <Button size="small" type="link" @click="openData(row)">数据</Button>
      <Button size="small" type="link" @click="openEditType(row)">编辑</Button>
    </template>
  </BaseSearchTablePage>

  <Modal
    v-model:open="typeModalOpen"
    :confirm-loading="saving"
    ok-text="保存"
    :title="editingTypeId !== null ? '编辑字典' : '新增字典'"
    wrap-class-name="base-modal-sm"
    @ok="saveType"
  >
    <Form layout="vertical">
      <FormItem label="字典名称" required>
        <Input
          v-model:value="typeForm.name"
          :maxlength="100"
          placeholder="如:用户性别"
        />
      </FormItem>
      <FormItem label="字典类型" required>
        <Input
          v-model:value="typeForm.code"
          :disabled="editingTypeId !== null"
          :maxlength="50"
          placeholder="如:sys_user_sex"
        />
      </FormItem>
      <FormItem label="状态">
        <Select v-model:value="typeForm.status" :options="STATUS_OPTIONS" />
      </FormItem>
      <FormItem label="备注">
        <Textarea v-model:value="typeForm.remark" :maxlength="255" :rows="3" />
      </FormItem>
    </Form>
  </Modal>

  <Modal
    v-model:open="dataListOpen"
    :footer="null"
    :title="`字典数据 - ${currentType?.name || currentType?.code || '-'}`"
    wrap-class-name="base-modal-lg"
  >
    <div class="mb-3 flex items-center justify-between">
      <span class="text-sm text-gray-500">
        字典类型:{{ displayText(currentType?.code) }}
      </span>
      <Button type="primary" @click="openCreateData">新增数据</Button>
    </div>
    <Table
      :columns="dataColumns"
      :data-source="dataRows"
      :loading="dataLoading"
      :pagination="false"
      :row-key="(row: DictItemDetail) => row.dictItemId"
      size="small"
      :scroll="{ y: 460 }"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'status'">
          <BaseStatusTag
            :text="statusText(record.status)"
            :tone="statusTone(record.status)"
          />
        </template>
        <template v-else-if="column.key === 'action'">
          <Button
            size="small"
            type="link"
            @click="openEditData(record as DictItemDetail)"
          >
            编辑
          </Button>
        </template>
      </template>
    </Table>
  </Modal>

  <Modal
    v-model:open="dataModalOpen"
    :confirm-loading="saving"
    :title="editingItemId !== null ? '编辑字典数据' : '新增字典数据'"
    wrap-class-name="base-modal-sm"
    @ok="saveData"
  >
    <Form layout="vertical" class="mt-4">
      <div class="base-form-grid-1">
        <FormItem label="字典标签" required>
          <Input
            v-model:value="dataForm.itemValue"
            :maxlength="100"
            placeholder="如:男"
          />
        </FormItem>
        <FormItem label="字典键值" required>
          <Input
            v-model:value="dataForm.itemKey"
            :maxlength="50"
            placeholder="如:0"
          />
        </FormItem>
        <FormItem label="排序">
          <InputNumber v-model:value="dataForm.sort" :min="0" />
        </FormItem>
        <FormItem label="状态">
          <Select v-model:value="dataForm.status" :options="STATUS_OPTIONS" />
        </FormItem>
      </div>
      <FormItem label="扩展 JSON">
        <Textarea
          v-model:value="dataForm.extJson"
          placeholder="可选，需为 JSON 对象"
          :rows="2"
        />
      </FormItem>
    </Form>
  </Modal>
</template>
