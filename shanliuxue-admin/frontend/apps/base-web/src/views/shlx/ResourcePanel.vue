<script lang="ts" setup>
import {
  Alert,
  Button,
  DatePicker,
  Input,
  message,
  Popconfirm,
  Select,
  Space,
  Table,
  Tag,
} from 'ant-design-vue';
import { computed, onMounted, reactive, ref, watch } from 'vue';
import { useRouter } from 'vue-router';

import {
  normalizeList,
  shlxDelete,
  shlxPost,
  shlxPut,
  shlxRawGet,
} from '#/api/shlx-admin';

import DetailDrawer from './DetailDrawer.vue';
import {
  autoColor,
  changedPayload,
  executeAction,
  formatValue,
  resolvePath,
  toastError,
} from './engine';
import HomeConfigPanel from './HomeConfigPanel.vue';
import ObjectPanel from './ObjectPanel.vue';
import SchemaFormModal from './SchemaFormModal.vue';
import type {
  ShlxActionContext,
  ShlxColumn,
  ShlxField,
  ShlxResource,
  ShlxRowAction,
} from './types';

const props = defineProps<{ resource: ShlxResource }>();
const router = useRouter();
const res = computed(() => props.resource);

const rowKeyName = computed(() => res.value.rowKey || 'id');
const isObjectConfig = computed(() => !res.value.custom && !!res.value.objectConfig);
const isCustomHome = computed(() => res.value.custom === 'homeConfig');
const isList = computed(() => !isObjectConfig.value && !isCustomHome.value);

const loading = ref(false);
const rows = ref<any[]>([]);
const total = ref(0);
const page = ref(1);
const pageSize = ref(10);
const filters = reactive<Record<string, any>>({});
const selectedKeys = ref<any[]>([]);

const detailOpen = ref(false);
const detailRecord = ref<any>(null);
const detailRef = ref<InstanceType<typeof DetailDrawer> | null>(null);

interface ModalState {
  action?: ShlxRowAction;
  fields: ShlxField[];
  initial: Record<string, any>;
  mode: 'action' | 'batch' | 'create' | 'edit';
  open: boolean;
  onSubmit?: (values: Record<string, any>) => Promise<void>;
  record?: any;
  submitting: boolean;
  title: string;
}
const modal = ref<ModalState>({ fields: [], initial: {}, mode: 'create', open: false, submitting: false, title: '' });

// ---------- 列表加载 ----------
async function load() {
  if (!isList.value) return;
  loading.value = true;
  try {
    const params: Record<string, any> = {};
    const paginated = res.value.paginated !== false;
    if (paginated) {
      params.page = page.value;
      params.pageSize = pageSize.value;
    }
    for (const f of res.value.filters || []) {
      const v = filters[f.key];
      if (v === undefined || v === null || v === '') continue;
      params[f.param || f.key] = typeof v === 'string' ? v.trim() : v;
    }
    const raw = await shlxRawGet(res.value.listPath, params);
    const list = normalizeList(raw);
    rows.value = list.rows;
    total.value = list.total;
  } catch (error: any) {
    toastError(error, '数据加载失败', message);
  } finally {
    loading.value = false;
  }
}

function search() {
  page.value = 1;
  load();
}

function resetFilters() {
  for (const k of Object.keys(filters)) delete filters[k];
  search();
}

function changePage(p: number, size: number) {
  page.value = p;
  pageSize.value = size;
  load();
}

watch(
  () => res.value.key,
  () => {
    page.value = 1;
    selectedKeys.value = [];
    rows.value = [];
    total.value = 0;
    for (const k of Object.keys(filters)) delete filters[k];
    detailOpen.value = false;
    load();
  },
);

onMounted(() => {
  if (isList.value) load();
});

// ---------- 列定义 ----------
const rowActionsVisible = computed(() => res.value.actions || []);

const hasRowOps = computed(() => {
  const r = res.value;
  return (
    r.detailPath !== false ||
    !!r.edit ||
    !!r.remove ||
    (r.actions && r.actions.length > 0)
  );
});

const opsWidth = computed(() => {
  const r = res.value;
  let n = 0;
  if (r.detailPath !== false) n++;
  if (r.edit) n++;
  if (r.remove) n++;
  n += (r.actions || []).length;
  return Math.max(110, 34 + n * 66);
});

const tableColumns = computed(() => {
  const cols: any[] = (res.value.columns || []).map((c: ShlxColumn) => ({
    dataIndex: c.dataIndex,
    ellipsis: c.ellipsis ?? true,
    fixed: c.fixed,
    key: c.dataIndex,
    title: c.title,
    width: c.width,
  }));
  if (hasRowOps.value) cols.push({ dataIndex: '__ops', fixed: 'right', key: '__ops', title: '操作', width: opsWidth.value });
  return cols;
});

function colOf(dataIndex: string): ShlxColumn {
  return (res.value.columns || []).find((c) => c.dataIndex === dataIndex) || { dataIndex, title: dataIndex };
}

function isTagCol(col: ShlxColumn) {
  return col.type === 'tag' || (!col.type && /status|state|reviewStatus/i.test(col.dataIndex));
}

function tagColor(col: ShlxColumn, value: any) {
  if (col.colorMap && col.colorMap[String(value)] !== undefined) return col.colorMap[String(value)];
  return autoColor(value);
}

function changeSelected(keys: any[]) {
  selectedKeys.value = keys;
}

// ---------- 行主键 ----------
function rowKeyOf(record: any) {
  return record?.[rowKeyName.value] ?? record?.id;
}

// ---------- action context ----------
function makeCtx(record?: any): ShlxActionContext {
  return {
    record,
    get: (p, params) => shlxRawGet(p, params),
    post: (p, b) => shlxPost(p, b),
    put: (p, b) => shlxPut(p, b),
    del: (p) => shlxDelete(p),
    message,
    openFields: (title, fields, defaults, onSubmit) => {
      modal.value = {
        fields,
        initial: defaults || {},
        mode: 'action',
        onSubmit,
        open: true,
        submitting: false,
        title,
      };
    },
    push: (path) => router.push(path),
    reload: async () => {
      await load();
      await detailRef.value?.reload?.();
    },
  };
}

async function refreshAll() {
  await load();
  if (detailOpen.value) await detailRef.value?.reload?.();
}

// ---------- 行操作 ----------
function runRowAction(action: ShlxRowAction, record: any) {
  try {
    const ret: any = executeAction(action, makeCtx(record));
    if (ret && typeof ret.then === 'function') {
      ret.catch((error: any) => toastError(error, '操作失败', message));
    }
  } catch (error: any) {
    toastError(error, '操作失败', message);
  }
}

function runToolbar(action: ShlxRowAction) {
  try {
    const ret: any = executeAction(action, makeCtx(undefined));
    if (ret && typeof ret.then === 'function') {
      ret.catch((error: any) => toastError(error, '操作失败', message));
    }
  } catch (error: any) {
    toastError(error, '操作失败', message);
  }
}

// ---------- 新增 / 编辑 ----------
function openCreate() {
  const c = res.value.create;
  if (!c) return;
  const initial = { ...(c.defaults || {}), ...(c.prefill ? c.prefill() : {}) };
  modal.value = {
    fields: c.fields.filter((f) => !f.editOnly),
    initial,
    mode: 'create',
    open: true,
    submitting: false,
    title: `新增${c.label || res.value.label}`,
  };
}

async function openEdit(record: any) {
  const e = res.value.edit;
  if (!e) return;
  let full: any = record;
  const dp = res.value.detailPath;
  if (dp !== false) {
    try {
      const p = typeof dp === 'function' ? dp(record) : typeof dp === 'string' ? dp : `${res.value.listPath}/${encodeURIComponent(String(rowKeyOf(record)))}`;
      const r = await shlxRawGet(p);
      if (r && (r.code === undefined || r.code === 200)) {
        const d = r.data ?? r;
        if (d && typeof d === 'object') full = { ...record, ...d };
      }
    } catch {
      // 详情获取失败时回退列表行
    }
  }
  modal.value = {
    fields: e.fields.filter((f) => !f.createOnly && !f.hideOnEdit),
    initial: { ...full },
    mode: 'edit',
    open: true,
    record: full,
    submitting: false,
    title: `编辑${res.value.label}${rowKeyOf(record) !== undefined ? ` #${rowKeyOf(record)}` : ''}`,
  };
}

function openDetail(record: any) {
  detailRecord.value = record;
  detailOpen.value = true;
}

async function submitModal(values: Record<string, any>) {
  const m = modal.value;
  m.submitting = true;
  try {
    if (m.mode === 'action' || m.mode === 'batch') {
      if (m.onSubmit) await m.onSubmit(values);
      m.open = false;
      await refreshAll();
      return;
    }
    if (m.mode === 'create') {
      const c = res.value.create!;
      const body: Record<string, any> = {};
      for (const [k, v] of Object.entries(values)) if (v !== undefined) body[k] = v;
      const r = await shlxPost(c.path || res.value.listPath, body);
      if (r && r.code !== undefined && r.code !== 200) {
        message.error(r.msg || '新增失败');
        return;
      }
      message.success('新增成功');
      m.open = false;
      await load();
      return;
    }
    if (m.mode === 'edit') {
      const e = res.value.edit!;
      const path = e.path
        ? e.path(m.record)
        : `${res.value.listPath}/${encodeURIComponent(String(rowKeyOf(m.record)))}`;
      const payload = changedPayload(values, m.record);
      if (Object.keys(payload).length === 0) {
        message.info('未做任何修改');
        m.open = false;
        return;
      }
      const r = await shlxPut(path, payload);
      if (r && r.code !== undefined && r.code !== 200) {
        message.error(r.msg || '保存失败');
        return;
      }
      message.success('保存成功');
      m.open = false;
      await refreshAll();
    }
  } catch (error: any) {
    toastError(error, '操作失败', message);
  } finally {
    m.submitting = false;
  }
}

async function doRemove(record: any) {
  const rm = res.value.remove;
  if (!rm) return;
  const path = resolvePath(rm.path || `${res.value.listPath}/{${rowKeyName.value}}`, record);
  try {
    const r = await shlxDelete(path);
    if (r && r.code !== undefined && r.code !== 200) {
      message.error(r.msg || '删除失败');
      return;
    }
    message.success('删除成功');
    await load();
  } catch (error: any) {
    toastError(error, '删除失败', message);
  }
}

// ---------- 批量操作 ----------
function runBatch(action: ShlxRowAction) {
  const keys = selectedKeys.value;
  if (!keys.length) return;
  const submit = async (values: Record<string, any>) => {
    const body = res.value.batch?.buildBody
      ? res.value.batch.buildBody(keys, values)
      : { ids: keys, ...values };
    const path = resolvePath(action.path, {});
    const r = await shlxPost(path, body);
    if (r && r.code !== undefined && r.code !== 200) {
      message.error(r.msg || `${action.label}失败`);
      return;
    }
    message.success(action.successMsg || `${action.label}成功`);
    selectedKeys.value = [];
    await load();
  };
  if (action.fields && action.fields.length > 0) {
    modal.value = {
      action,
      fields: action.fields,
      initial: {},
      mode: 'batch',
      onSubmit: submit,
      open: true,
      submitting: false,
      title: `${action.label.startsWith('批量') ? action.label : `批量${action.label}`}（已选 ${keys.length} 条）`,
    };
  } else {
    submit({}).catch((error) => toastError(error, '批量操作失败', message));
  }
}

function createDefaults() {
  return { current: 1, pageSize: pageSize.value, showSizeChanger: true, showTotal: (t: number) => `共 ${t} 条`, total: total.value };
}

function fieldLabelOfFilter(f: any) {
  return f.label || f.placeholder || f.key;
}
</script>

<template>
  <div class="shlx-resource-panel" :data-resource="resource.key">
    <!-- 首页配置专用面板 -->
    <HomeConfigPanel v-if="isCustomHome" />
    <!-- 对象型配置（GET/PUT 单对象） -->
    <ObjectPanel v-else-if="isObjectConfig" :resource="resource" />
    <!-- 列表型资源 -->
    <template v-else>
      <Alert v-if="resource.note" type="info" show-icon :message="resource.note" style="margin-bottom: 10px" />

      <div class="res-toolbar">
        <div class="res-filters">
          <template v-for="f in resource.filters || []" :key="f.key">
            <Select
              v-if="f.type === 'select'"
              v-model:value="filters[f.key]"
              :options="f.options || []"
              :placeholder="fieldLabelOfFilter(f)"
              allow-clear
              show-search
              option-filter-prop="label"
              :style="{ width: `${f.width || 180}px` }"
              @change="search"
            />
            <DatePicker
              v-else-if="f.type === 'date'"
              v-model:value="filters[f.key]"
              :placeholder="fieldLabelOfFilter(f)"
              value-format="YYYY-MM-DD"
              :style="{ width: `${f.width || 160}px` }"
              @change="search"
            />
            <Input
              v-else
              v-model:value="filters[f.key]"
              :placeholder="fieldLabelOfFilter(f)"
              allow-clear
              :style="{ width: `${f.width || 180}px` }"
              @press-enter="search"
            />
          </template>
          <Button v-if="resource.filters?.length" type="primary" @click="search">查询</Button>
          <Button v-if="resource.filters?.length" @click="resetFilters">重置</Button>
        </div>
        <Space wrap>
          <Button v-if="resource.create" type="primary" @click="openCreate">
            + 新增{{ resource.create.label || resource.label }}
          </Button>
          <Button
            v-for="a in resource.toolbar || []"
            :key="a.key"
            :danger="a.danger"
            @click="runToolbar(a)"
          >
            {{ a.label }}
          </Button>
          <Button :loading="loading" @click="load">刷新</Button>
        </Space>
      </div>

      <div v-if="resource.batch && selectedKeys.length > 0" class="res-batchbar">
        <span>已选 <b>{{ selectedKeys.length }}</b> 条：</span>
        <Button
          v-for="a in resource.batch.actions"
          :key="a.key"
          size="small"
          :danger="a.danger"
          :type="a.primary ? 'primary' : 'default'"
          @click="runBatch(a)"
        >
          {{ a.label }}
        </Button>
        <Button size="small" @click="selectedKeys = []">取消选择</Button>
      </div>

      <Table
        :columns="tableColumns"
        :data-source="rows"
        :loading="loading"
        :pagination="resource.paginated === false ? false : createDefaults()"
        :row-key="(r: any) => r[rowKeyName] ?? r.id ?? JSON.stringify(r).slice(0, 80)"
        :row-selection="resource.batch ? { columnWidth: 40, onChange: changeSelected, selectedRowKeys: selectedKeys } : undefined"
        :scroll="{ x: 'max-content', y: 520 }"
        size="small"
        @change="(p: any) => changePage(p.current || 1, p.pageSize || pageSize)"
      >
        <template #bodyCell="{ column, record, text }">
          <template v-if="column.dataIndex === '__ops'">
            <Space size="small" class="res-ops">
              <Button v-if="resource.detailPath !== false" size="small" @click="openDetail(record)">详情</Button>
              <Button v-if="resource.edit" size="small" @click="openEdit(record)">编辑</Button>
              <template v-for="a in rowActionsVisible" :key="a.key">
                <Button
                  v-if="!a.visible || a.visible(record)"
                  size="small"
                  :type="a.primary ? 'primary' : 'default'"
                  :danger="a.danger"
                  @click="runRowAction(a, record)"
                >
                  {{ a.label }}
                </Button>
              </template>
              <Popconfirm
                v-if="resource.remove"
                :title="resource.remove.confirm || '确认删除该记录？删除后不可恢复'"
                @confirm="doRemove(record)"
              >
                <Button size="small" danger>删除</Button>
              </Popconfirm>
            </Space>
          </template>
          <template v-else>
            <Tag v-if="isTagCol(colOf(String(column.dataIndex))) && text !== null && text !== undefined && text !== ''" :color="tagColor(colOf(String(column.dataIndex)), text)">
              {{ formatValue(colOf(String(column.dataIndex)), text, record) }}
            </Tag>
            <span v-else>{{ formatValue(colOf(String(column.dataIndex)), text, record) }}</span>
          </template>
        </template>
      </Table>
    </template>

    <DetailDrawer
      v-if="isList && resource.detailPath !== false"
      ref="detailRef"
      v-model:open="detailOpen"
      :record="detailRecord"
      :resource="resource"
      @reload="refreshAll"
    />

    <SchemaFormModal
      v-model:open="modal.open"
      :fields="modal.fields"
      :initial="modal.initial"
      :submitting="modal.submitting"
      :title="modal.title"
      @submit="submitModal"
    />
  </div>
</template>

<style scoped>
.shlx-resource-panel {
  min-height: 200px;
}
.res-toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 16px;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}
.res-filters {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}
.res-batchbar {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  padding: 6px 10px;
  margin-bottom: 8px;
  font-size: 13px;
  background: #f0f7ff;
  border: 1px solid #bae0ff;
  border-radius: 6px;
}
.res-ops {
  white-space: nowrap;
}
</style>
