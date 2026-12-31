<script lang="ts" setup>
import { Button, Card, message, Result, Tabs } from 'ant-design-vue';
import { computed, onMounted, reactive, ref } from 'vue';

import { shlxPost, shlxRawGet } from '#/api/shlx-admin';

import DataView from './DataView.vue';
import { toastError } from './engine';
import SchemaFormModal from './SchemaFormModal.vue';
import type { ShlxField } from './types';

const BOARDS = [
  { key: 'overview', label: '总览' },
  { key: 'users', label: '用户看板' },
  { key: 'content', label: '内容看板' },
  { key: 'appointments', label: '预约看板' },
  { key: 'trade', label: '交易看板' },
  { key: 'community', label: '社区看板' },
  { key: 'remittance', label: '汇款看板' },
  { key: 'teachers', label: '老师看板' },
  { key: 'metric-definitions', label: '指标口径' },
];

const active = ref('overview');
const loading = ref(false);
const data = ref<any>(null);
const cache = reactive<Record<string, any>>({});

async function load(key = active.value) {
  loading.value = true;
  try {
    const res = await shlxRawGet(`/shlx/analytics/${key}`);
    if (res && res.code !== undefined && res.code !== 200) {
      message.error(res.msg || '看板加载失败');
      data.value = null;
      return;
    }
    data.value = res?.data ?? res;
    cache[key] = data.value;
  } catch (error: any) {
    toastError(error, '看板加载失败', message);
  } finally {
    loading.value = false;
  }
}

function onTab(key: any) {
  active.value = String(key);
  data.value = cache[active.value] ?? null;
  load();
}

// ---- 导出申请 ----
const exportFields: ShlxField[] = [
  { key: 'query', label: '查询条件（JSON，如 {"dateFrom":"2026-12-01","dateTo":"2026-12-31"}）', type: 'json', span: 24, default: {} },
  { key: 'fields', label: '导出字段（JSON 字符串数组）', type: 'json', span: 24, default: ['id'] },
  { key: 'remark', label: '导出说明', span: 24 },
];
const exportOpen = ref(false);
const exporting = ref(false);

function openExport() {
  exportOpen.value = true;
}

async function submitExport(values: Record<string, any>) {
  exporting.value = true;
  try {
    const body = {
      module: active.value,
      query: values.query || {},
      fields: values.fields || ['id'],
      remark: values.remark || undefined,
    };
    const res = await shlxPost('/shlx/analytics/exports', body);
    if (res && res.code !== undefined && res.code !== 200) {
      message.error(res.msg || '导出任务创建失败');
      return;
    }
    message.success('导出任务已创建（敏感字段导出将进入审批中心）');
    exportOpen.value = false;
  } catch (error: any) {
    toastError(error, '导出任务创建失败', message);
  } finally {
    exporting.value = false;
  }
}

const boardLabel = computed(() => BOARDS.find((b) => b.key === active.value)?.label || active.value);

onMounted(() => load());
</script>

<template>
  <div class="shlx-analytics">
    <Card :bordered="false">
      <div class="an-head">
        <div>
          <h2>数据看板</h2>
          <p>真实对接 /shlx/analytics/** 指标接口；可按看板创建导出任务（在「系统管理 / 导出任务」查看审批与下载）。</p>
        </div>
        <div>
          <Button style="margin-right: 8px" :loading="loading" @click="load()">刷新</Button>
          <Button type="primary" @click="openExport">导出当前看板</Button>
        </div>
      </div>
      <Tabs :active-key="active" type="card" @change="onTab">
        <Tabs.TabPane v-for="b in BOARDS" :key="b.key" :tab="b.label" />
      </Tabs>
      <div class="an-board">
        <div class="an-board-title">{{ boardLabel }} · 实时数据</div>
        <Result v-if="active === 'metric-definitions' && Array.isArray(data) && data.length === 0" status="info" title="暂无指标口径配置" sub-title="指标口径接口已连通（/shlx/analytics/metric-definitions 返回空数组）。" />
        <DataView v-else-if="data !== null && data !== undefined" :data="data" :title="boardLabel" />
        <Card v-else :loading="loading" />
      </div>
    </Card>

    <SchemaFormModal
      v-model:open="exportOpen"
      :fields="exportFields"
      :initial="{ module: active }"
      :submitting="exporting"
      :title="`创建导出任务 - ${boardLabel}`"
      @submit="submitExport"
    />
  </div>
</template>

<style scoped>
.shlx-analytics {
  padding: 16px;
}
.an-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 10px;
}
.an-head h2 {
  margin: 0 0 6px;
  font-size: 20px;
  font-weight: 600;
}
.an-head p {
  margin: 0;
  color: #6b7280;
}
.an-board-title {
  margin-bottom: 10px;
  color: #374151;
  font-size: 14px;
  font-weight: 600;
}
</style>
