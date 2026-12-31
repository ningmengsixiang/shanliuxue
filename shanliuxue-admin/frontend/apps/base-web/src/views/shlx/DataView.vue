<script lang="ts" setup>
import { Card, Col, Empty, Row, Statistic, Table, Tag } from 'ant-design-vue';
import { computed } from 'vue';

const props = defineProps<{ data: any; title?: string }>();

const isPrimitive = (v: any) => v === null || v === undefined || typeof v !== 'object';

function scalarEntries(obj: any) {
  if (!obj || typeof obj !== 'object' || Array.isArray(obj)) return [];
  return Object.entries(obj).filter(([, v]) => isPrimitive(v)).map(([k, v]) => ({ key: k, value: v }));
}

function objectEntries(obj: any) {
  if (!obj || typeof obj !== 'object' || Array.isArray(obj)) return [];
  return Object.entries(obj).filter(([, v]) => v && typeof v === 'object' && !Array.isArray(v)).map(([k, v]) => ({ key: k, value: v }));
}

function arrayEntries(obj: any) {
  if (!obj || typeof obj !== 'object' || Array.isArray(obj)) return [];
  return Object.entries(obj).filter(([, v]) => Array.isArray(v)).map(([k, v]) => ({ key: k, value: v as any[] }));
}

const rootScalars = computed(() => (Array.isArray(props.data) ? [] : scalarEntries(props.data)));
const rootObjects = computed(() => (Array.isArray(props.data) ? [] : objectEntries(props.data)));
const rootArrays = computed(() => (Array.isArray(props.data) ? [{ key: props.title || '列表', value: props.data }] : arrayEntries(props.data)));
const rootIsArray = computed(() => Array.isArray(props.data));

function tableColumns(rows: any[]) {
  const first = rows.find((r) => r && typeof r === 'object' && !Array.isArray(r));
  if (!first) return [{ dataIndex: 'value', key: 'value', title: '值' }];
  return Object.keys(first).map((k) => ({
    dataIndex: k,
    ellipsis: true,
    key: k,
    title: k,
    width: 150,
  }));
}

function rowsOf(arr: any[]) {
  return arr.map((r, i) => (r && typeof r === 'object' && !Array.isArray(r) ? { __rk: r.id ?? i, ...r } : { __rk: i, value: r }));
}

function display(v: any) {
  if (v === null || v === undefined || v === '') return '—';
  if (typeof v === 'object') return JSON.stringify(v);
  return String(v);
}
</script>

<template>
  <div class="shlx-data-view">
    <template v-if="rootIsArray">
      <Table
        :columns="tableColumns(data)"
        :data-source="rowsOf(data)"
        :pagination="false"
        :scroll="{ x: 'max-content', y: 460 }"
        row-key="__rk"
        size="small"
      />
      <Empty v-if="!data || data.length === 0" description="暂无数据" />
    </template>
    <template v-else>
      <Row v-if="rootScalars.length" :gutter="[12, 12]" style="margin-bottom: 12px">
        <Col v-for="it in rootScalars" :key="it.key" :span="Math.max(4, Math.floor(24 / Math.min(rootScalars.length, 6)))">
          <Card size="small">
            <Statistic :title="it.key" :value="display(it.value)" />
          </Card>
        </Col>
      </Row>
      <Row :gutter="[12, 12]">
        <Col v-for="sec in rootObjects" :key="sec.key" :xs="24" :md="12" :xl="8">
          <Card size="small" :title="sec.key">
            <Row :gutter="[8, 8]">
              <template v-for="it in scalarEntries(sec.value)" :key="it.key">
                <Col :span="8">
                  <Statistic :title="it.key" :value="display(it.value)" />
                </Col>
              </template>
            </Row>
            <pre v-if="scalarEntries(sec.value).length === 0" class="dv-pre">{{ JSON.stringify(sec.value, null, 2) }}</pre>
          </Card>
        </Col>
      </Row>
      <div v-for="arr in rootArrays" :key="arr.key" style="margin-top: 12px">
        <div class="dv-title">{{ arr.key }}（{{ arr.value.length }}）</div>
        <Table
          :columns="tableColumns(arr.value)"
          :data-source="rowsOf(arr.value)"
          :pagination="arr.value.length > 10 ? { pageSize: 10, size: 'small' } : false"
          :scroll="{ x: 'max-content', y: 420 }"
          row-key="__rk"
          size="small"
        >
          <template #bodyCell="{ column, text }">
            <Tag v-if="/status|level|enabled|passed/i.test(String(column.dataIndex)) && text !== null && text !== undefined" color="blue">{{ display(text) }}</Tag>
            <span v-else>{{ display(text) }}</span>
          </template>
        </Table>
        <Empty v-if="arr.value.length === 0" description="暂无数据" />
      </div>
      <Empty v-if="!rootScalars.length && !rootObjects.length && !rootArrays.length" description="暂无数据" />
    </template>
  </div>
</template>

<style scoped>
.dv-title {
  margin-bottom: 6px;
  color: #374151;
  font-size: 13px;
  font-weight: 600;
}
.dv-pre {
  padding: 8px;
  font-size: 12px;
  white-space: pre-wrap;
  background: #f6f7f9;
  border-radius: 6px;
}
</style>
