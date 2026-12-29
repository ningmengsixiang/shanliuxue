<script lang="ts" setup>
import { computed, onMounted, reactive, ref, watch } from 'vue';

import {
  Alert,
  Button,
  Card,
  Drawer,
  Input,
  message,
  Space,
  Table,
  Tabs,
  Tag,
} from 'ant-design-vue';

import { normalizeList, shlxPost, shlxRawGet } from '#/api/shlx-admin';

import { SHLX_DOMAINS } from './config';

const props = defineProps<{ domain: string }>();

const domain = computed(() => SHLX_DOMAINS[props.domain] || SHLX_DOMAINS.content!);
const activeKey = ref(domain.value.tabs[0]?.key || '');
const activeTab = computed(() => domain.value.tabs.find((t) => t.key === activeKey.value) || domain.value.tabs[0]!);

const loading = ref(false);
const rows = ref<any[]>([]);
const total = ref(0);
const page = ref(1);
const pageSize = ref(10);
const filters = reactive<Record<string, string>>({});
const objectData = ref<any>(null);
const detailRecord = ref<any>(null);

const columns = computed(() =>
  activeTab.value.columns.map((c) => ({
    dataIndex: c.dataIndex,
    title: c.title,
    width: c.width,
    ellipsis: c.ellipsis,
  })),
);
const objectList = computed(() => {
  if (!objectData.value) return [];
  try {
    return normalizeList(objectData.value).rows;
  } catch {
    return Array.isArray(objectData.value) ? objectData.value : [];
  }
});
const objectListColumns = computed(() => {
  const first = objectList.value[0];
  if (!first) return [];
  return Object.keys(first)
    .slice(0, 12)
    .map((k) => ({ dataIndex: k, ellipsis: true, key: k, title: k, width: 150 }));
});
const objectEntries = computed(() => {
  if (objectList.value.length || !objectData.value || typeof objectData.value !== 'object') return [];
  return Object.entries(objectData.value).map(([k, v]) => ({
    field: k,
    key: k,
    value: typeof v === 'string' ? v : JSON.stringify(v),
  }));
});

async function load() {
  loading.value = true;
  try {
    const tab = activeTab.value;
    if (tab.kind === 'object') {
      const res = await shlxRawGet(tab.path);
      objectData.value = res?.data ?? res;
      return;
    }
    const params: Record<string, any> = { page: page.value, pageSize: pageSize.value };
    for (const f of tab.filters || []) {
      const v = filters[f.key];
      if (v) params[f.key] = v.trim();
    }
    const res = await shlxRawGet(tab.path, params);
    const list = normalizeList(res);
    rows.value = list.rows;
    total.value = list.total;
  } catch (error: any) {
    message.error(error?.message || '数据加载失败');
  } finally {
    loading.value = false;
  }
}

function search() {
  page.value = 1;
  load();
}

function refresh() {
  load();
}

function changePage(nextPage: number, nextSize: number) {
  page.value = nextPage;
  pageSize.value = nextSize;
  load();
}

async function moderate(record: any, action: 'pass' | 'take_down') {
  const tab = activeTab.value;
  const id = record[tab.primaryKey || 'id'];
  if (!id) return;
  if (action === 'take_down') {
    const reasonCode = window.prompt('请输入下架原因码（如 spam / illegal / violation）', 'spam');
    if (!reasonCode) return;
    await shlxPost(`${tab.path}/${id}/moderate`, {
      action,
      expectedReviewStatus: record.reviewStatus,
      reasonCode,
      remark: '管理端运营审核下架',
    });
    message.success('已下架');
  } else {
    await shlxPost(`${tab.path}/${id}/moderate`, {
      action,
      expectedReviewStatus: record.reviewStatus,
    });
    message.success('已通过');
  }
  await load();
}

watch(activeKey, () => {
  page.value = 1;
  rows.value = [];
  total.value = 0;
  objectData.value = null;
  for (const key of Object.keys(filters)) delete filters[key];
  load();
});

onMounted(load);
</script>

<template>
  <div class="shlx-ops-page">
    <Card :bordered="false">
      <div class="ops-head">
        <div>
          <h2>{{ domain.title }}</h2>
          <p>{{ domain.description }}</p>
        </div>
        <Button @click="refresh">刷新数据</Button>
      </div>
      <Alert
        v-if="activeTab.moderation"
        type="info"
        show-icon
        message="审核说明：通过 = 内容对外发布；下架必须填写原因码（如 spam），操作带 expectedReviewStatus 并发锁校验。"
        style="margin-bottom: 12px"
      />
      <Tabs v-model:active-key="activeKey" type="card">
        <Tabs.TabPane v-for="tab in domain.tabs" :key="tab.key" :tab="tab.label">
          <template v-if="tab.kind === 'object'">
            <Table
              v-if="objectList.length"
              :columns="objectListColumns"
              :data-source="objectList"
              :loading="loading"
              :pagination="false"
              :row-key="(r: any) => r.id || r.ruleKey || r.switchKey || JSON.stringify(r).slice(0, 60)"
              :scroll="{ x: 'max-content' }"
              size="small"
            />
            <Table
              v-else
              :columns="[{ title: '配置项', dataIndex: 'field', width: 240 }, { title: '当前值', dataIndex: 'value' }]"
              :data-source="objectEntries"
              :loading="loading"
              :pagination="false"
              :row-key="(r: any) => r.key"
              size="small"
            />
          </template>
          <template v-else>
            <Space v-if="tab.filters?.length" style="margin-bottom: 12px" wrap>
              <Input
                v-for="f in tab.filters"
                :key="f.key"
                v-model:value="filters[f.key]"
                :placeholder="f.placeholder"
                allow-clear
                style="width: 220px"
                @press-enter="search"
              />
              <Button type="primary" @click="search">查询</Button>
            </Space>
            <Table
              :columns="columns"
              :data-source="rows"
              :loading="loading"
              :pagination="tab.paginated === false ? false : { current: page, pageSize, total, showSizeChanger: true, showTotal: (t: number) => `共 ${t} 条` }"
              :row-key="tab.primaryKey || 'id'"
              :scroll="{ x: 'max-content' }"
              size="small"
              @change="(p: any) => changePage(p.current || 1, p.pageSize || pageSize)"
            >
              <template #bodyCell="{ column, record }">
                <template v-if="tab.moderation && column.dataIndex === 'reviewStatus'">
                  <Tag :color="record.reviewStatus === 'passed' ? 'green' : record.reviewStatus === 'taken_down' ? 'red' : 'orange'">
                    {{ record.reviewStatus }}
                  </Tag>
                </template>
                <template v-else-if="column.dataIndex === '__actions'"></template>
              </template>
            </Table>
            <div v-if="tab.moderation" class="ops-actions">
              <span>行内审核：点击任意行后在下方确认操作，或使用右侧「通过 / 下架」。</span>
            </div>
            <Table
              v-if="tab.moderation"
              :columns="[{ title: '对象', dataIndex: 'title' }, { title: '当前审核状态', dataIndex: 'reviewStatus' }, { title: '操作', dataIndex: '_ops', width: 180 }]"
              :data-source="rows"
              :pagination="false"
              :row-key="tab.primaryKey || 'id'"
              size="small"
              style="margin-top: 12px"
            >
              <template #bodyCell="{ column, record }">
                <template v-if="column.dataIndex === '_ops'">
                  <Space>
                    <Button size="small" type="primary" @click="moderate(record, 'pass')">通过</Button>
                    <Button size="small" danger @click="moderate(record, 'take_down')">下架</Button>
                    <Button size="small" @click="detailRecord = record">JSON</Button>
                  </Space>
                </template>
              </template>
            </Table>
          </template>
        </Tabs.TabPane>
      </Tabs>
    </Card>
    <Drawer :open="!!detailRecord" title="记录详情" width="560" @close="detailRecord = null">
      <pre class="ops-json">{{ JSON.stringify(detailRecord, null, 2) }}</pre>
    </Drawer>
  </div>
</template>

<style scoped>
.shlx-ops-page {
  padding: 16px;
}
.ops-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 12px;
}
.ops-head h2 {
  margin: 0 0 6px;
  font-size: 20px;
  font-weight: 600;
}
.ops-head p {
  margin: 0;
  color: #6b7280;
}
.ops-json {
  max-height: 560px;
  padding: 12px;
  overflow: auto;
  font-size: 12px;
  line-height: 1.6;
  background: #f6f7f9;
  border-radius: 8px;
  white-space: pre-wrap;
  word-break: break-all;
}
.ops-actions {
  margin-top: 8px;
  color: #6b7280;
  font-size: 12px;
}
</style>
