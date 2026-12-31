<script lang="ts" setup>
import {
  Alert,
  Button,
  Descriptions,
  Drawer,
  message,
  Popconfirm,
  Space,
  Table,
  Tabs,
  Tag,
} from 'ant-design-vue';
import { computed, ref, watch } from 'vue';

import {
  normalizeList,
  shlxDelete,
  shlxPost,
  shlxPut,
  shlxRawGet,
} from '#/api/shlx-admin';

import {
  autoColor,
  flattenObject,
  formatValue,
  resolvePath,
  showValue,
  toastError,
} from './engine';
import JsonArea from './JsonArea.vue';
import SchemaFormModal from './SchemaFormModal.vue';
import type { ShlxColumn, ShlxResource, ShlxSubResource } from './types';

const props = defineProps<{
  open: boolean;
  record: any;
  resource: ShlxResource;
}>();
const emit = defineEmits<{ 'update:open': [boolean]; reload: [] }>();

const loading = ref(false);
const detail = ref<any>(null);

const subActive = ref('');
const subLoading = ref(false);
const subList = ref<any[]>([]);
const subJson = ref('');
const subSaving = ref(false);

const subModal = ref<{
  fields: any[];
  initial: Record<string, any>;
  mode: 'add' | 'edit';
  open: boolean;
  row?: any;
  sub: null | ShlxSubResource;
  submitting: boolean;
  title: string;
}>({ fields: [], initial: {}, mode: 'add', open: false, sub: null, submitting: false, title: '' });

const rowKeyName = computed(() => props.resource.rowKey || 'id');

function recordId() {
  const r = props.record || {};
  return r[rowKeyName.value] ?? r.id;
}

function detailPath(): null | string {
  const dp = props.resource.detailPath;
  if (dp === false) return null;
  if (typeof dp === 'function') return dp(props.record);
  if (typeof dp === 'string') return dp;
  const id = recordId();
  if (id === undefined || id === null || id === '') return null;
  return `${props.resource.listPath}/${encodeURIComponent(String(id))}`;
}

const detailEntries = computed(() => {
  const d = detail.value;
  if (!d || typeof d !== 'object') return [];
  return flattenObject(d).map((it) => ({ key: it.key, value: showValue(it.value) }));
});

const currentSub = computed(() =>
  (props.resource.subResources || []).find((s) => s.key === subActive.value),
);

function subPath(sub: ShlxSubResource, p?: string | ((parent: any) => string)): string {
  const target = p ?? sub.path ?? sub.savePath;
  if (!target) return '';
  return typeof target === 'function' ? target(detail.value) : resolvePath(target, detail.value);
}

// ---- 子资源表格列（追加操作列） ----
const subColumns = computed(() => {
  const sub = currentSub.value;
  if (!sub) return [];
  const cols: any[] = (sub.columns || []).map((c: ShlxColumn) => ({
    dataIndex: c.dataIndex,
    ellipsis: c.ellipsis ?? true,
    key: c.dataIndex,
    title: c.title,
    width: c.width,
  }));
  if (sub.edit || sub.remove) {
    cols.push({ dataIndex: '__ops', fixed: 'right', key: '__ops', title: '操作', width: 140 });
  }
  return cols;
});

function subColDef(dataIndex: string): ShlxColumn {
  const sub = currentSub.value;
  return (sub?.columns || []).find((c) => c.dataIndex === dataIndex) || { dataIndex, title: dataIndex };
}

async function loadDetail() {
  if (!props.open) return;
  detail.value = props.record;
  subActive.value = props.resource.subResources?.[0]?.key || '';
  subList.value = [];
  subJson.value = '';
  const p = detailPath();
  if (p) {
    loading.value = true;
    try {
      const res = await shlxRawGet(p);
      if (res && res.code !== undefined && res.code !== 200) {
        message.warning(res.msg || '详情加载失败，已展示列表行数据');
      } else {
        const d = res?.data ?? res;
        detail.value = d && typeof d === 'object' ? d : props.record;
      }
    } catch {
      // 详情接口不可用时回退列表行数据
    } finally {
      loading.value = false;
    }
  }
  if (subActive.value) await loadSub(subActive.value);
}

async function loadSub(key: string) {
  const sub = (props.resource.subResources || []).find((s) => s.key === key);
  if (!sub) return;
  subLoading.value = true;
  try {
    const p = subPath(sub);
    if (!p) {
      subList.value = [];
      if (sub.kind !== 'list') subJson.value = JSON.stringify(sub.defaultValue ?? {}, null, 2);
      return;
    }
    const res = await shlxRawGet(p);
    if (sub.kind === 'list') {
      subList.value = normalizeList(res).rows;
    } else {
      const d = res?.data ?? res;
      subJson.value = JSON.stringify(d ?? sub.defaultValue ?? {}, null, 2);
    }
  } catch (error: any) {
    toastError(error, '子资源加载失败', message);
  } finally {
    subLoading.value = false;
  }
}

async function saveSubJson() {
  const sub = currentSub.value;
  if (!sub) return;
  let parsed: any;
  try {
    parsed = JSON.parse(subJson.value || '{}');
  } catch (error: any) {
    message.error(`JSON 格式错误：${error?.message || ''}`);
    return;
  }
  subSaving.value = true;
  try {
    const body = sub.wrap ? sub.wrap(parsed) : parsed;
    const res = await shlxPut(subPath(sub, sub.savePath), body);
    if (res && res.code !== undefined && res.code !== 200) {
      message.error(res.msg || '保存失败');
      return;
    }
    message.success('已保存');
    await loadSub(sub.key);
  } catch (error: any) {
    toastError(error, '保存失败', message);
  } finally {
    subSaving.value = false;
  }
}

function openSubAdd() {
  const sub = currentSub.value;
  if (!sub?.add) return;
  subModal.value = {
    fields: sub.add.fields,
    initial: { ...(sub.add.defaults || {}) },
    mode: 'add',
    open: true,
    row: undefined,
    sub,
    submitting: false,
    title: `${sub.add.label || '新增'} - ${sub.label}`,
  };
}

function openSubEdit(row: any) {
  const sub = currentSub.value;
  if (!sub?.edit) return;
  subModal.value = {
    fields: sub.edit.fields,
    initial: { ...row },
    mode: 'edit',
    open: true,
    row,
    sub,
    submitting: false,
    title: `编辑 - ${sub.label}`,
  };
}

async function submitSubModal(values: Record<string, any>) {
  const m = subModal.value;
  if (!m.sub) return;
  m.submitting = true;
  try {
    let res: any;
    if (m.mode === 'add') {
      const p = subPath(m.sub, m.sub.add?.path) || subPath(m.sub);
      res = await shlxPost(p, values);
    } else {
      const p = m.sub.edit!.path(detail.value, m.row);
      res = await shlxPut(p, values);
    }
    if (res && res.code !== undefined && res.code !== 200) {
      message.error(res.msg || '操作失败');
      return;
    }
    message.success(m.mode === 'add' ? '新增成功' : '保存成功');
    m.open = false;
    await loadSub(m.sub.key);
  } catch (error: any) {
    toastError(error, '操作失败', message);
  } finally {
    m.submitting = false;
  }
}

async function removeSubRow(row: any) {
  const sub = currentSub.value;
  if (!sub?.remove) return;
  try {
    const res = await shlxDelete(sub.remove.path(detail.value, row));
    if (res && res.code !== undefined && res.code !== 200) {
      message.error(res.msg || '删除失败');
      return;
    }
    message.success('已删除');
    await loadSub(sub.key);
  } catch (error: any) {
    toastError(error, '删除失败', message);
  }
}

watch(
  () => [props.open, props.record],
  () => {
    if (props.open) loadDetail();
  },
  { immediate: true },
);

defineExpose({ reload: loadDetail });
</script>

<template>
  <Drawer
    :open="open"
    :title="`${resource.detailLabel || resource.label}详情`"
    :width="880"
    @close="emit('update:open', false)"
  >
    <div class="shlx-detail">
      <Descriptions
        v-if="detailEntries.length"
        :column="2"
        bordered
        size="small"
        :loading="loading"
      >
        <Descriptions.Item v-for="it in detailEntries" :key="it.key" :label="it.key">
          <Tag v-if="/status|state/i.test(it.key) && it.value !== '—'" :color="autoColor(it.value)">{{ it.value }}</Tag>
          <span v-else class="shlx-detail-val">{{ it.value }}</span>
        </Descriptions.Item>
      </Descriptions>
      <Alert v-else type="info" show-icon message="暂无可展示的详情字段" />

      <template v-if="resource.subResources?.length">
        <h4 class="shlx-sub-title">{{ resource.detailLabel || resource.label }} · 关联数据</h4>
        <Tabs v-model:active-key="subActive" type="card" size="small" @change="(k: any) => loadSub(String(k))">
          <Tabs.TabPane v-for="sub in resource.subResources" :key="sub.key" :tab="sub.label">
            <template v-if="sub.kind === 'list'">
              <div class="shlx-sub-bar">
                <Button v-if="sub.add" type="primary" size="small" @click="openSubAdd">
                  {{ sub.add.label || '新增' }}
                </Button>
                <Button size="small" :loading="subLoading" @click="loadSub(sub.key)">刷新</Button>
              </div>
              <Table
                :columns="subColumns"
                :data-source="subList"
                :loading="subLoading"
                :pagination="false"
                :row-key="sub.rowKey || 'id'"
                :scroll="{ x: 'max-content' }"
                size="small"
              >
                <template #bodyCell="{ column, record: row, text }">
                  <template v-if="column.dataIndex === '__ops'">
                    <Space size="small">
                      <Button v-if="sub.edit" size="small" @click="openSubEdit(row)">编辑</Button>
                      <Popconfirm v-if="sub.remove" title="确认删除该记录？" @confirm="removeSubRow(row)">
                        <Button size="small" danger>删除</Button>
                      </Popconfirm>
                    </Space>
                  </template>
                  <template v-else>
                    <Tag
                      v-if="subColDef(String(column.dataIndex)).type === 'tag'"
                      :color="autoColor(text)"
                    >{{ formatValue(subColDef(String(column.dataIndex)), text) }}</Tag>
                    <span v-else>{{ formatValue(subColDef(String(column.dataIndex)), text) }}</span>
                  </template>
                </template>
              </Table>
            </template>
            <template v-else>
              <Alert
                v-if="sub.hint"
                type="info"
                show-icon
                :message="sub.hint"
                style="margin-bottom: 8px"
              />
              <JsonArea v-model="subJson" :rows="12" />
              <div class="shlx-sub-bar" style="margin-top: 8px">
                <Button type="primary" size="small" :loading="subSaving" @click="saveSubJson">保存</Button>
                <Button size="small" :loading="subLoading" @click="loadSub(sub.key)">重新加载</Button>
              </div>
            </template>
          </Tabs.TabPane>
        </Tabs>
      </template>
    </div>

    <SchemaFormModal
      v-model:open="subModal.open"
      :fields="subModal.fields"
      :initial="subModal.initial"
      :submitting="subModal.submitting"
      :title="subModal.title"
      @submit="submitSubModal"
    />
  </Drawer>
</template>

<style scoped>
.shlx-detail-val {
  word-break: break-all;
}
.shlx-sub-title {
  margin: 18px 0 8px;
  font-size: 15px;
  font-weight: 600;
}
.shlx-sub-bar {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}
</style>
