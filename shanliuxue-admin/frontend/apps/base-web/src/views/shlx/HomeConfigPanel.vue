<script lang="ts" setup>
import {
  Alert,
  Button,
  Checkbox,
  DatePicker,
  Descriptions,
  Input,
  message,
  Select,
  Space,
  Table,
  Tabs,
  Tag,
} from 'ant-design-vue';
import { computed, onMounted, ref, watch } from 'vue';

import {
  normalizeList,
  shlxPost,
  shlxPut,
  shlxRawGet,
} from '#/api/shlx-admin';

import { autoColor, showValue } from './engine';
import JsonArea from './JsonArea.vue';

const IDENTITIES = [
  { label: '高中生 high_school', value: 'high_school' },
  { label: '大学生 college', value: 'college' },
  { label: '留学生 international', value: 'international' },
  { label: '职场人 working', value: 'working' },
  { label: '其他 other', value: 'other' },
  { label: '教育工作者 educator', value: 'educator' },
];

const identity = ref('high_school');
const loading = ref(false);
const saving = ref(false);
const publishing = ref(false);
const draft = ref<any>(null);
const published = ref<any>(null);
const configText = ref('{}');
const changeSummary = ref('');
const versions = ref<any[]>([]);
const versionsLoading = ref(false);

const publishMode = ref<'IMMEDIATE' | 'SCHEDULED'>('IMMEDIATE');
const effectiveAt = ref<string | undefined>(undefined);
const previewConfirmed = ref(false);
const previewVersion = ref<any>(null);

const versionColumns = [
  { dataIndex: 'id', key: 'id', title: '版本ID', width: 180 },
  { dataIndex: 'versionNo', key: 'versionNo', title: '版本号', width: 80 },
  { dataIndex: 'status', key: 'status', title: '状态', width: 100 },
  { dataIndex: 'changeSummary', key: 'changeSummary', title: '变更摘要', ellipsis: true, width: 240 },
  { dataIndex: 'effectiveAt', key: 'effectiveAt', title: '生效时间', width: 170 },
  { dataIndex: 'publishedAt', key: 'publishedAt', title: '发布时间', width: 170 },
  { dataIndex: 'createTime', key: 'createTime', title: '创建时间', width: 170 },
  { dataIndex: '__ops', key: '__ops', title: '操作', width: 180 },
];

async function loadVersions() {
  versionsLoading.value = true;
  try {
    const res = await shlxRawGet(`/shlx/app-config/home/${identity.value}/versions`, { page: 1, pageSize: 20 });
    versions.value = normalizeList(res).rows;
  } catch (error: any) {
    message.error(error?.message || '版本列表加载失败');
  } finally {
    versionsLoading.value = false;
  }
}

async function load() {
  loading.value = true;
  previewVersion.value = null;
  try {
    const res = await shlxRawGet(`/shlx/app-config/home/${identity.value}`);
    if (res && res.code !== undefined && res.code !== 200) {
      message.error(res.msg || '首页配置加载失败');
      return;
    }
    const d = res?.data ?? res ?? {};
    draft.value = d.draft;
    published.value = d.published;
    const cfg = d.draft?.config ?? d.published?.config ?? { sections: [] };
    configText.value = JSON.stringify(cfg, null, 2);
    changeSummary.value = '';
    await loadVersions();
  } catch (error: any) {
    message.error(error?.message || '首页配置加载失败');
  } finally {
    loading.value = false;
  }
}

async function saveDraft() {
  let config: any;
  try {
    config = JSON.parse(configText.value || '{}');
  } catch (error: any) {
    message.error(`配置 JSON 格式错误：${error?.message || ''}`);
    return;
  }
  saving.value = true;
  try {
    const body: Record<string, any> = { config };
    if (changeSummary.value.trim()) body.changeSummary = changeSummary.value.trim();
    if (draft.value?.id) body.baseVersionId = draft.value.id;
    const res = await shlxPut(`/shlx/app-config/home/${identity.value}`, body);
    if (res && res.code !== undefined && res.code !== 200) {
      message.error(res.msg || '保存草稿失败');
      return;
    }
    message.success('草稿已保存（App 仍读取已发布版本）');
    await load();
  } catch (error: any) {
    message.error(error?.message || '保存草稿失败');
  } finally {
    saving.value = false;
  }
}

async function publishDraft() {
  if (!draft.value?.id) {
    message.warning('当前没有可发布的草稿，请先保存草稿');
    return;
  }
  if (!previewConfirmed.value) {
    message.warning('请先勾选「已预览确认」');
    return;
  }
  if (publishMode.value === 'SCHEDULED' && !effectiveAt.value) {
    message.warning('定时发布必须填写生效时间');
    return;
  }
  publishing.value = true;
  try {
    const body: Record<string, any> = {
      versionId: draft.value.id,
      publishMode: publishMode.value,
      previewConfirmed: true,
    };
    if (publishMode.value === 'SCHEDULED') body.effectiveAt = effectiveAt.value;
    const res = await shlxPost(`/shlx/app-config/home/${identity.value}/publish`, body);
    if (res && res.code !== undefined && res.code !== 200) {
      message.error(res.msg || '发布失败');
      return;
    }
    message.success('发布成功');
    previewConfirmed.value = false;
    await load();
  } catch (error: any) {
    message.error(error?.message || '发布失败');
  } finally {
    publishing.value = false;
  }
}

async function rollback(row: any) {
  if (!previewConfirmed.value) {
    message.warning('回滚前请先勾选「已预览确认」');
    return;
  }
  try {
    const res = await shlxPost(`/shlx/app-config/home/${identity.value}/rollback`, {
      versionId: row.id,
      previewConfirmed: true,
      changeSummary: `管理端回滚至版本 v${row.versionNo}`,
    });
    if (res && res.code !== undefined && res.code !== 200) {
      message.error(res.msg || '回滚失败');
      return;
    }
    message.success('已基于历史版本生成新的已发布版本');
    await load();
  } catch (error: any) {
    message.error(error?.message || '回滚失败');
  }
}

function viewVersion(row: any) {
  previewVersion.value = row;
}

const previewText = computed(() => {
  const v = previewVersion.value;
  if (!v) return '';
  return JSON.stringify(v.config ?? v, null, 2);
});

function diffSummary() {
  if (!draft.value?.config || !published.value?.config) return '—';
  const a = JSON.stringify(draft.value.config).length;
  const b = JSON.stringify(published.value.config).length;
  return `草稿 ${a} 字符 / 线上 ${b} 字符`;
}

function fmtTime(it: any) {
  const v = it.value;
  if (!v || v === '—') return v;
  return String(v).replace('T', ' ').slice(0, 19);
}

onMounted(load);
watch(identity, load);
</script>

<template>
  <div class="shlx-home-config">
    <Tabs v-model:active-key="identity" type="card" size="small">
      <Tabs.TabPane v-for="it in IDENTITIES" :key="it.value" :tab="it.label" />
    </Tabs>
    <Alert
      type="info"
      show-icon
      message="保存草稿不会影响 App 线上首页；发布需勾选预览确认（立即或定时），回滚会基于历史版本生成新的已发布版本。"
      style="margin-bottom: 12px"
    />

    <Space style="margin-bottom: 10px" wrap>
      <Button :loading="loading" @click="load">刷新</Button>
      <Tag :color="draft ? 'orange' : 'default'">草稿：{{ draft ? `v${draft.versionNo}（ID ${draft.id}）` : '无' }}</Tag>
      <Tag :color="published ? 'green' : 'default'">线上：{{ published ? `v${published.versionNo}（ID ${published.id}）` : '无' }}</Tag>
      <span style="color: #6b7280">{{ diffSummary() }}</span>
    </Space>

    <div class="home-grid">
      <div class="home-editor">
        <div class="home-label">首页配置草稿（HomeConfig JSON）</div>
        <JsonArea v-model="configText" :rows="20" />
        <div class="home-row">
          <Input v-model:value="changeSummary" placeholder="变更摘要（可选，≤500 字）" allow-clear />
          <Button type="primary" :loading="saving" @click="saveDraft">保存草稿</Button>
        </div>
        <div class="home-row">
          <Checkbox v-model:checked="previewConfirmed">已预览确认</Checkbox>
          <Select v-model:value="publishMode" style="width: 150px" :options="[{ label: '立即发布', value: 'IMMEDIATE' }, { label: '定时发布', value: 'SCHEDULED' }]" />
          <DatePicker v-if="publishMode === 'SCHEDULED'" v-model:value="effectiveAt" show-time value-format="YYYY-MM-DDTHH:mm:ss" format="YYYY-MM-DD HH:mm:ss" placeholder="生效时间" />
          <Button type="primary" :loading="publishing" @click="publishDraft">发布当前草稿</Button>
        </div>
      </div>
      <div class="home-preview">
        <div class="home-label">{{ previewVersion ? `版本 v${previewVersion.versionNo} 快照` : '版本快照预览（点击版本行「查看」）' }}</div>
        <pre class="home-pre">{{ previewText || '—' }}</pre>
        <Descriptions v-if="published" :column="1" bordered size="small" title="线上版本摘要">
          <Descriptions.Item label="版本号">v{{ published.versionNo }}</Descriptions.Item>
          <Descriptions.Item label="变更摘要">{{ showValue(published.changeSummary) }}</Descriptions.Item>
          <Descriptions.Item label="生效时间">{{ fmtTime({ value: published.effectiveAt }) }}</Descriptions.Item>
          <Descriptions.Item label="发布时间">{{ fmtTime({ value: published.publishedAt }) }}</Descriptions.Item>
        </Descriptions>
      </div>
    </div>

    <div class="home-label" style="margin-top: 14px">历史版本（{{ versions.length }}）</div>
    <Table
      :columns="versionColumns"
      :data-source="versions"
      :loading="versionsLoading"
      :pagination="false"
      :scroll="{ x: 'max-content' }"
      row-key="id"
      size="small"
    >
      <template #bodyCell="{ column, record: row, text }">
        <template v-if="column.dataIndex === 'status'">
          <Tag :color="autoColor(text)">{{ text }}</Tag>
        </template>
        <template v-else-if="column.dataIndex === '__ops'">
          <Space size="small">
            <Button size="small" @click="viewVersion(row)">查看</Button>
            <Button size="small" type="primary" :disabled="!previewConfirmed" @click="rollback(row)">回滚</Button>
          </Space>
        </template>
        <template v-else-if="/At$|Time$/.test(String(column.dataIndex))">
          <span>{{ fmtTime({ value: text }) }}</span>
        </template>
      </template>
    </Table>
  </div>
</template>

<style scoped>
.shlx-home-config {
  padding: 4px 0;
}
.home-grid {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}
.home-editor {
  flex: 1 1 58%;
  min-width: 0;
}
.home-preview {
  flex: 1 1 42%;
  min-width: 0;
}
.home-label {
  margin-bottom: 6px;
  color: #374151;
  font-size: 13px;
  font-weight: 600;
}
.home-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  margin-top: 8px;
}
.home-pre {
  max-height: 300px;
  padding: 10px;
  overflow: auto;
  font-size: 12px;
  line-height: 1.5;
  background: #f6f7f9;
  border-radius: 8px;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
