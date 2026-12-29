<script lang="ts" setup>
import { onMounted, ref } from 'vue';

import { Button, Card, Col, message, Row, Statistic, Table, Tag } from 'ant-design-vue';

import { shlxRawGet } from '#/api/shlx-admin';

const loading = ref(false);
const overview = ref<any>({});
const todos = ref<any[]>([]);
const funnel = ref<any>(null);
const analytics = ref<any>(null);

const statCards = [
  { key: 'todayNewUsers', title: '今日新增用户' },
  { key: 'todayAppointments', title: '今日预约' },
  { key: 'todayOrders', title: '今日订单' },
  { key: 'pendingTodoTotal', title: '待办总数' },
  { key: 'pendingRemittanceCount', title: '待处理汇款' },
];

async function load() {
  loading.value = true;
  try {
    const [ov, td, fn, an] = await Promise.all([
      shlxRawGet('/shlx/dashboard/overview').catch(() => null),
      shlxRawGet('/shlx/dashboard/todos').catch(() => null),
      shlxRawGet('/shlx/dashboard/funnel').catch(() => null),
      shlxRawGet('/shlx/analytics/overview').catch(() => null),
    ]);
    overview.value = ov?.data ?? ov ?? {};
    todos.value = (td?.data ?? td)?.items ?? [];
    funnel.value = fn?.data ?? fn;
    analytics.value = an?.data ?? an;
  } catch (error: any) {
    message.error(error?.message || '工作台加载失败');
  } finally {
    loading.value = false;
  }
}

onMounted(load);
</script>

<template>
  <div class="shlx-dashboard">
    <Card :bordered="false" :loading="loading">
      <div class="dash-head">
        <div>
          <h2>闪留学运营工作台</h2>
          <p>真实对接 /shlx/dashboard/**、/shlx/analytics/** 数据；生成时间：{{ overview.generatedAt || '—' }}</p>
        </div>
        <Button @click="load">刷新</Button>
      </div>
      <Row :gutter="16">
        <Col v-for="c in statCards" :key="c.key" :span="4">
          <Card size="small">
            <Statistic :title="c.title" :value="overview[c.key] ?? 0" />
          </Card>
        </Col>
      </Row>
      <Card title="待办事项" size="small" style="margin-top: 16px">
        <Table
          :data-source="todos"
          :pagination="false"
          :row-key="(r: any) => r.id || r.type || r.title"
          size="small"
          :columns="[
            { title: '事项', dataIndex: 'title' },
            { title: '类型', dataIndex: 'type' },
            { title: '数量', dataIndex: 'count' },
            { title: '状态', dataIndex: 'status' },
          ]"
        >
          <template #bodyCell="{ column, record }">
            <template v-if="column.dataIndex === 'status'">
              <Tag color="orange">{{ record.status || record.level || '待处理' }}</Tag>
            </template>
          </template>
        </Table>
      </Card>
      <Row :gutter="16" style="margin-top: 16px">
        <Col :span="12">
          <Card title="转化漏斗" size="small">
            <pre class="dash-json">{{ JSON.stringify(funnel, null, 2) }}</pre>
          </Card>
        </Col>
        <Col :span="12">
          <Card title="经营分析概览" size="small">
            <pre class="dash-json">{{ JSON.stringify(analytics, null, 2) }}</pre>
          </Card>
        </Col>
      </Row>
    </Card>
  </div>
</template>

<style scoped>
.shlx-dashboard {
  padding: 16px;
}
.dash-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16px;
}
.dash-head h2 {
  margin: 0 0 6px;
  font-size: 20px;
  font-weight: 600;
}
.dash-head p {
  margin: 0;
  color: #6b7280;
}
.dash-json {
  max-height: 360px;
  padding: 12px;
  overflow: auto;
  font-size: 12px;
  line-height: 1.6;
  background: #f6f7f9;
  border-radius: 8px;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
