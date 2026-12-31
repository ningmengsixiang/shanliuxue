<script lang="ts" setup>
import { Alert, Button, message, Popconfirm, Space, Table, Tag } from 'ant-design-vue';
import { computed, onMounted, reactive, ref, watch } from 'vue';

import { shlxPut, shlxRawGet } from '#/api/shlx-admin';

import { autoColor, formatValue } from './engine';
import FieldControl from './FieldControl.vue';
import JsonArea from './JsonArea.vue';
import SchemaFormModal from './SchemaFormModal.vue';
import type { ShlxField, ShlxResource } from './types';

const props = defineProps<{ resource: ShlxResource }>();

const loading = ref(false);
const saving = ref(false);
const raw = ref<any>({});
const form = reactive<Record<string, any>>({});
const jsonText = reactive<Record<string, string>>({});
// items 模式
const items = ref<any[]>([]);
const otherObj = ref<Record<string, any>>({});
const modal = ref<{
  fields: ShlxField[];
  initial: Record<string, any>;
  mode: 'add' | 'edit';
  open: boolean;
  row?: any;
  submitting: boolean;
  title: string;
}>({ fields: [], initial: {}, mode: 'add', open: false, submitting: false, title: '' });

const cfg = computed(() => props.resource.objectConfig || {});
const fields = computed(() => cfg.value.fields || []);
const isItems = computed(() => cfg.value.mode === 'items');
const itemsKey = computed(() => cfg.value.itemsKey || 'items');
const savePath = computed(() => cfg.value.savePath || props.resource.listPath);

function isJson(f: ShlxField) {
  return f.type === 'json';
}

function fillForm(obj: any) {
  for (const k of Object.keys(form)) delete form[k];
  for (const k of Object.keys(jsonText)) delete jsonText[k];
  for (const f of fields.value) {
    const v = obj?.[f.key];
    if (isJson(f)) {
      jsonText[f.key] = v === undefined || v === null ? '' : JSON.stringify(v, null, 2);
    } else if (f.type === 'switch') {
      form[f.key] = v === true || v === 1 || v === '1' || v === 'true';
    } else if (f.type === 'tags' || f.type === 'multiselect') {
      form[f.key] = Array.isArray(v) ? [...v] : [];
    } else {
      form[f.key] = v ?? f.default;
    }
  }
}

async function load() {
  loading.value = true;
  try {
    const res = await shlxRawGet(props.resource.listPath);
    if (res && res.code !== undefined && res.code !== 200) {
      message.error(res.msg || '配置加载失败');
      return;
    }
    const d = res?.data ?? res ?? {};
    raw.value = d;
    if (isItems.value) {
      items.value = Array.isArray(d?.[itemsKey.value]) ? d[itemsKey.value].map((x: any) => ({ ...x })) : [];
      const rest: Record<string, any> = {};
      for (const [k, v] of Object.entries(d || {})) if (k !== itemsKey.value) rest[k] = v;
      otherObj.value = rest;
      fillForm(rest);
    } else if (fields.value.length > 0) {
      fillForm(d);
    } else {
      jsonText['__all'] = JSON.stringify(d, null, 2);
    }
  } catch (error: any) {
    message.error(error?.message || '配置加载失败');
  } finally {
    loading.value = false;
  }
}

function parseFieldValues(): null | Record<string, any> {
  const values: Record<string, any> = {};
  for (const f of fields.value) {
    if (isJson(f)) {
      const t = (jsonText[f.key] || '').trim();
      if (!t) continue;
      try {
        values[f.key] = JSON.parse(t);
      } catch (error: any) {
        message.error(`${f.label} JSON 格式错误：${error?.message || ''}`);
        return null;
      }
    } else {
      values[f.key] = form[f.key];
    }
  }
  return values;
}

async function save() {
  let body: any;
  if (isItems.value) {
    const values = parseFieldValues();
    if (!values) return;
    body = { ...otherObj.value, ...values, [itemsKey.value]: items.value };
  } else if (fields.value.length > 0) {
    const values = parseFieldValues();
    if (!values) return;
    body = { ...(raw.value || {}), ...values };
  } else {
    try {
      body = JSON.parse(jsonText['__all'] || '{}');
    } catch (error: any) {
      message.error(`JSON 格式错误：${error?.message || ''}`);
      return;
    }
  }
  saving.value = true;
  try {
    const res = await shlxPut(savePath.value, body);
    if (res && res.code !== undefined && res.code !== 200) {
      message.error(res.msg || '保存失败');
      return;
    }
    message.success('保存成功');
    await load();
  } catch (error: any) {
    message.error(error?.message || '保存失败');
  } finally {
    saving.value = false;
  }
}

function openItemAdd() {
  modal.value = {
    fields: cfg.value.itemFields || [],
    initial: {},
    mode: 'add',
    open: true,
    submitting: false,
    title: `新增 - ${props.resource.label}`,
  };
}

function openItemEdit(row: any) {
  modal.value = {
    fields: cfg.value.itemFields || [],
    initial: { ...row },
    mode: 'edit',
    open: true,
    row,
    submitting: false,
    title: `编辑 - ${props.resource.label}`,
  };
}

function submitItem(values: Record<string, any>) {
  const m = modal.value;
  if (m.mode === 'add') items.value = [...items.value, values];
  else items.value = items.value.map((it) => (it === m.row ? { ...it, ...values } : it));
  m.open = false;
  message.info('已修改（点击「保存配置」后生效）');
}

function removeItem(row: any) {
  items.value = items.value.filter((it) => it !== row);
}

const itemColumns = computed(() => {
  const cols: any[] = (cfg.value.itemColumns || []).map((c) => ({
    dataIndex: c.dataIndex,
    ellipsis: c.ellipsis ?? true,
    key: c.dataIndex,
    title: c.title,
    width: c.width,
  }));
  cols.push({ dataIndex: '__ops', key: '__ops', title: '操作', width: 130 });
  return cols;
});

function colOf(dataIndex: string) {
  return (cfg.value.itemColumns || []).find((c) => c.dataIndex === dataIndex) || { dataIndex, title: dataIndex };
}

onMounted(load);
watch(() => props.resource.key, load);
</script>

<template>
  <div class="shlx-object-panel">
    <Alert
      v-if="cfg.hint"
      type="info"
      show-icon
      :message="cfg.hint"
      style="margin-bottom: 12px"
    />

    <template v-if="isItems">
      <div v-if="fields.length" class="shlx-obj-form">
        <div v-for="f in fields" :key="f.key" class="shlx-obj-item" :style="{ width: `${((f.span || 12) / 24) * 100}%` }">
          <div class="shlx-obj-label">{{ f.label }}<span class="shlx-obj-key">{{ f.key }}</span></div>
          <FieldControl
            v-if="isJson(f)"
            :field="f"
            :value="jsonText[f.key]"
            @update:value="(v: any) => (jsonText[f.key] = v ?? '')"
          />
          <FieldControl v-else :field="f" :value="form[f.key]" @update:value="(v: any) => (form[f.key] = v)" />
        </div>
      </div>
      <div class="shlx-obj-toolbar">
        <Button type="primary" size="small" @click="openItemAdd">新增一项</Button>
        <Button size="small" :loading="loading" @click="load">重新加载</Button>
        <Button type="primary" size="small" :loading="saving" @click="save">保存配置</Button>
      </div>
      <Table
        :columns="itemColumns"
        :data-source="items"
        :loading="loading"
        :pagination="false"
        :row-key="cfg.rowKey || 'id'"
        :scroll="{ x: 'max-content' }"
        size="small"
      >
        <template #bodyCell="{ column, record: row, text }">
          <template v-if="column.dataIndex === '__ops'">
            <Space size="small">
              <Button size="small" @click="openItemEdit(row)">编辑</Button>
              <Popconfirm title="确认移除该项？" @confirm="removeItem(row)">
                <Button size="small" danger>删除</Button>
              </Popconfirm>
            </Space>
          </template>
          <template v-else>
            <Tag v-if="colOf(String(column.dataIndex)).type === 'tag'" :color="autoColor(text)">
              {{ formatValue(colOf(String(column.dataIndex)), text) }}
            </Tag>
            <span v-else>{{ formatValue(colOf(String(column.dataIndex)), text) }}</span>
          </template>
        </template>
      </Table>
    </template>

    <template v-else-if="fields.length">
      <div class="shlx-obj-form">
        <div v-for="f in fields" :key="f.key" class="shlx-obj-item" :style="{ width: `${((f.span || 12) / 24) * 100}%` }">
          <div class="shlx-obj-label">
            <span v-if="f.required" class="shlx-req">*</span>{{ f.label }}
            <span class="shlx-obj-key">{{ f.key }}</span>
          </div>
          <FieldControl
            v-if="isJson(f)"
            :field="f"
            :value="jsonText[f.key]"
            @update:value="(v: any) => (jsonText[f.key] = v ?? '')"
          />
          <FieldControl v-else :field="f" :value="form[f.key]" @update:value="(v: any) => (form[f.key] = v)" />
          <div v-if="f.help" class="shlx-obj-help">{{ f.help }}</div>
        </div>
      </div>
      <div class="shlx-obj-toolbar">
        <Button type="primary" :loading="saving" @click="save">保存配置</Button>
        <Button :loading="loading" @click="load">重新加载</Button>
      </div>
    </template>

    <template v-else>
      <JsonArea v-model="jsonText['__all']" :rows="16" />
      <div class="shlx-obj-toolbar">
        <Button type="primary" :loading="saving" @click="save">保存配置</Button>
        <Button :loading="loading" @click="load">重新加载</Button>
      </div>
    </template>

    <SchemaFormModal
      v-model:open="modal.open"
      :fields="modal.fields"
      :initial="modal.initial"
      :submitting="modal.submitting"
      :title="modal.title"
      @submit="submitItem"
    />
  </div>
</template>

<style scoped>
.shlx-obj-form {
  display: flex;
  flex-wrap: wrap;
  gap: 12px 16px;
  margin-bottom: 12px;
}
.shlx-obj-item {
  box-sizing: border-box;
  min-width: 220px;
}
.shlx-obj-label {
  margin-bottom: 4px;
  color: #374151;
  font-size: 13px;
  font-weight: 500;
}
.shlx-obj-key {
  margin-left: 6px;
  color: #9ca3af;
  font-size: 11px;
  font-weight: 400;
}
.shlx-obj-help {
  margin-top: 2px;
  color: #9ca3af;
  font-size: 12px;
}
.shlx-req {
  margin-right: 2px;
  color: #ef4444;
}
.shlx-obj-toolbar {
  display: flex;
  gap: 8px;
  margin: 10px 0 12px;
}
</style>
