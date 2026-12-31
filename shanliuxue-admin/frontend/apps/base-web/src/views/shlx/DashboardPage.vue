<script lang="ts" setup>
import { Button, Card, Col, message, Row, Statistic, Table, Tag } from 'ant-design-vue';
import { computed, onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';

import { shlxRawGet } from '#/api/shlx-admin';

import DataView from './DataView.vue';
import { toastError } from './engine';

const router = useRouter();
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

const quickEntries = [
  { path: '/shlx/content', title: '内容运营', desc: '院校 / 专业 / 案例 / 项目 / 榜单' },
  { path: '/shlx/users', title: '用户与预约', desc: '用户 / 实名审核 / 预约 / 线索' },
  { path: '/shlx/community', title: '社区审核', desc: '帖子 / 评论 / 举报 / 申诉' },
  { path: '/shlx/trade', title: '交易与财务', desc: '订单 / 商品 / 售后 / 汇款 / 积分' },
  { path: '/shlx/platform', title: '平台配置', desc: '首页 / 协议 / 推送 / 测评规则' },
  { path: '/shlx/system', title: '系统管理', desc: '账号 / 角色 / 字典 / 日志 / 导出' },
];

const funnelRows = computed(() => {
  const stages = funnel.value?.stages || [];
  return stages.map((s: any) => ({
    key: s.key,
    label: s.label,
    count: s.count,
    rate: s.conversionFromPrevious === null || s.conversionFromPrevious === undefined ? '—' : `${(Number(s.conversionFromPrevious) * 100).toFixed(1)}%`,
  }));
});

const todoColumns = [
  { dataIndex: 'label', key: 'label', title: '待办事项', width: 200 },
  { dataIndex: 'key', key: 'key', title: '事项编码', width: 200 },
  { dataIndex: 'count', key: 'count', title: '数量', width: 90 },
  { dataIndex: '__ops', key: '__ops', title: '操作', width: 110 },
];

const funnelColumns = [
  { dataIndex: 'label', key: 'label', title: '漏斗阶段' },
  { dataIndex: 'count', key: 'count', title: '数量', width: 100 },
  { dataIndex: 'rate', key: 'rate', title: '较上一阶段转化', width: 140 },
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
    toastError(error, '工作台加载失败', message);
  } finally {
    loading.value = false;
  }
}

function goto(todo: any) {
  if (!todo?.targetPath) return;
  const q = todo.query
    ? Object.entries(todo.query)
        .filter(([, v]) => v !== undefined && v !== null && v !== '')
        .map(([k, v]) => `${encodeURIComponent(k)}=${encodeURIComponent(String(v))}`)
        .join('&')
    : '';
  router.push(q ? `${todo.targetPath}?${q}` : todo.targetPath);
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

      <Row :gutter="16" style="margin-top: 16px">
        <Col :span="12">
          <Card title="待办事项（点击「去处理」直达对应模块）" size="small">
            <Table
              :columns="todoColumns"
              :data-source="todos"
              :pagination="false"
              :row-key="(r: any) => r.key || r.title"
              size="small"
            >
              <template #bodyCell="{ column, record }">
                <template v-if="column.dataIndex === 'count'">
                  <Tag :color="record.count > 0 ? 'orange' : 'green'">{{ record.count ?? 0 }}</Tag>
                </template>
                <template v-else-if="column.dataIndex === '__ops'">
                  <Button size="small" type="primary" :disabled="!record.targetPath" @click="goto(record)">去处理</Button>
                </template>
              </template>
            </Table>
          </Card>
        </Col>
        <Col :span="12">
          <Card title="转化漏斗（近 7 天）" size="small">
            <Table
              :columns="funnelColumns"
              :data-source="funnelRows"
              :pagination="false"
              row-key="key"
              size="small"
            />
          </Card>
        </Col>
      </Row>

      <Card title="经营分析总览（/shlx/analytics/overview）" size="small" style="margin-top: 16px">
        <DataView v-if="analytics" :data="analytics" />
      </Card>

      <Card title="快捷入口" size="small" style="margin-top: 16px">
        <Row :gutter="[12, 12]">
          <Col v-for="e in quickEntries" :key="e.path" :span="4">
            <Card hoverable size="small" @click="router.push(e.path)">
              <div class="qe-title">{{ e.title }}</div>
              <div class="qe-desc">{{ e.desc }}</div>
            </Card>
          </Col>
        </Row>
      </Card>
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
.qe-title {
  font-size: 14px;
  font-weight: 600;
}
.qe-desc {
  margin-top: 4px;
  color: #6b7280;
  font-size: 12px;
}
</style>
