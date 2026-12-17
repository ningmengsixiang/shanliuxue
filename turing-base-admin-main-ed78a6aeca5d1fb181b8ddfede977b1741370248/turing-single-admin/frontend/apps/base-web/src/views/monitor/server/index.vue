<script lang="ts" setup>
import { computed, onMounted, onUnmounted, ref } from 'vue';

import { BasePage } from '@base/ui-kit';
import {
  Button,
  Descriptions,
  DescriptionsItem,
  Progress,
  Table,
} from 'ant-design-vue';

import { getServerInfoApi } from '#/api/system-admin';

defineOptions({ name: 'MonitorServer' });

interface ServerData {
  cpu?: Record<string, number>;
  jvm?: Record<string, any>;
  mem?: Record<string, number>;
  sys?: Record<string, string>;
  sysFiles?: Record<string, any>[];
}

const loading = ref(false);
const data = ref<ServerData>({});
const refreshedAt = ref('');

async function loadServer() {
  loading.value = true;
  try {
    data.value = await getServerInfoApi();
    refreshedAt.value = new Date().toLocaleTimeString('zh-CN', {
      hour12: false,
    });
  } finally {
    loading.value = false;
  }
}

let timer: ReturnType<typeof setInterval> | undefined;

onMounted(() => {
  loadServer();
  timer = setInterval(loadServer, 30_000);
});

onUnmounted(() => {
  if (timer) {
    clearInterval(timer);
  }
});

const cpu = computed(() => data.value.cpu ?? {});
const mem = computed(() => data.value.mem ?? {});
const jvm = computed(() => data.value.jvm ?? {});
const sys = computed(() => data.value.sys ?? {});

const cpuUsed = computed(() => Number(cpu.value.used ?? 0));
const cpuSys = computed(() => Number(cpu.value.sys ?? 0));
const cpuWait = computed(() => Number(cpu.value.wait ?? 0));
const cpuFree = computed(() => Number(cpu.value.free ?? 0));
const cpuTotal = computed(() => Math.round((100 - cpuFree.value) * 10) / 10);

const memUsed = computed(() =>
  Number(
    mem.value.usage ??
      (mem.value.total
        ? (Number(mem.value.used ?? 0) / Number(mem.value.total)) * 100
        : 0),
  ),
);
const memFreeRate = computed(() => Math.round((100 - memUsed.value) * 10) / 10);

const jvmUsed = computed(() =>
  Number(
    jvm.value.usage ??
      (jvm.value.total
        ? ((Number(jvm.value.total) - Number(jvm.value.free ?? 0)) /
            Number(jvm.value.total)) *
          100
        : 0),
  ),
);

function gb(value?: number) {
  return `${Number(value ?? 0).toFixed(2)} GB`;
}

const diskColumns = [
  { dataIndex: 'dirName', key: 'dirName', title: '盘符路径', width: 140 },
  {
    dataIndex: 'sysTypeName',
    key: 'sysTypeName',
    title: '文件系统',
    width: 130,
  },
  { dataIndex: 'typeName', key: 'typeName', title: '盘符类型', width: 130 },
  { dataIndex: 'total', key: 'total', title: '总大小', width: 100 },
  { dataIndex: 'free', key: 'free', title: '可用大小', width: 100 },
  { dataIndex: 'used', key: 'used', title: '已用大小', width: 100 },
  { dataIndex: 'usage', key: 'usage', title: '已用百分比', width: 200 },
];
</script>

<template>
  <BasePage>
    <div class="base-action-bar">
      <Button :loading="loading" @click="loadServer">刷新</Button>
      <span v-if="refreshedAt" class="text-xs text-gray-400">
        最近刷新 {{ refreshedAt }}
      </span>
    </div>

    <div class="flex flex-col gap-4">
      <div class="base-panel">
        <div class="base-panel__title">服务器信息</div>
        <Descriptions :column="2" bordered size="small">
          <DescriptionsItem label="服务器名称">
            {{ sys.computerName || '—' }}
          </DescriptionsItem>
          <DescriptionsItem label="服务器IP">
            {{ sys.computerIp || '—' }}
          </DescriptionsItem>
          <DescriptionsItem label="操作系统">
            {{ sys.osName || '—' }}
          </DescriptionsItem>
          <DescriptionsItem label="系统架构">
            {{ sys.osArch || '—' }}
          </DescriptionsItem>
          <DescriptionsItem label="项目路径" :span="2">
            {{ sys.userDir || '—' }}
          </DescriptionsItem>
        </Descriptions>
      </div>

      <div class="grid grid-cols-1 gap-4 lg:grid-cols-2">
        <div class="base-panel">
          <div class="base-panel__title">CPU</div>
          <Descriptions :column="2" bordered size="small">
            <DescriptionsItem label="核心数">
              {{ cpu.cpuNum ?? '—' }}
            </DescriptionsItem>
            <DescriptionsItem label="用户使用率">
              {{ cpuUsed }}%
            </DescriptionsItem>
            <DescriptionsItem label="系统使用率">
              {{ cpuSys }}%
            </DescriptionsItem>
            <DescriptionsItem label="当前等待率">
              {{ cpuWait }}%
            </DescriptionsItem>
            <DescriptionsItem label="当前空闲率">
              {{ cpuFree }}%
            </DescriptionsItem>
            <DescriptionsItem label="总占用">
              <Progress
                :percent="cpuTotal"
                :stroke-color="cpuTotal > 80 ? '#e5484d' : '#1677ff'"
                size="small"
              />
            </DescriptionsItem>
          </Descriptions>
        </div>

        <div class="base-panel">
          <div class="base-panel__title">内存</div>
          <Descriptions :column="2" bordered size="small">
            <DescriptionsItem label="总内存">
              {{ gb(mem.total) }}
            </DescriptionsItem>
            <DescriptionsItem label="已用内存">
              {{ gb(mem.used) }}
            </DescriptionsItem>
            <DescriptionsItem label="剩余内存">
              {{ gb(mem.free) }}
            </DescriptionsItem>
            <DescriptionsItem label="使用率">
              <Progress
                :percent="memUsed"
                :stroke-color="memUsed > 80 ? '#e5484d' : '#1677ff'"
                size="small"
              />
            </DescriptionsItem>
            <DescriptionsItem label="空闲率" :span="2">
              {{ memFreeRate }}%
            </DescriptionsItem>
          </Descriptions>
        </div>
      </div>

      <div class="base-panel">
        <div class="base-panel__title">JVM</div>
        <Descriptions :column="2" bordered size="small">
          <DescriptionsItem label="JDK 版本">
            {{ jvm.version || '—' }}
          </DescriptionsItem>
          <DescriptionsItem label="虚拟机">
            {{ jvm.name || '—' }}
          </DescriptionsItem>
          <DescriptionsItem label="启动时间">
            {{ jvm.startTime || '—' }}
          </DescriptionsItem>
          <DescriptionsItem label="运行时长">
            {{ jvm.runTime || '—' }}
          </DescriptionsItem>
          <DescriptionsItem label="总内存">
            {{ jvm.total ?? 0 }} MB
          </DescriptionsItem>
          <DescriptionsItem label="最大可用">
            {{ jvm.max ?? 0 }} MB
          </DescriptionsItem>
          <DescriptionsItem label="空闲内存">
            {{ jvm.free ?? 0 }} MB
          </DescriptionsItem>
          <DescriptionsItem label="已用内存">
            <Progress
              :percent="jvmUsed"
              :stroke-color="jvmUsed > 80 ? '#e5484d' : '#1677ff'"
              size="small"
            />
          </DescriptionsItem>
          <DescriptionsItem label="JVM 路径" :span="2">
            {{ jvm.home || '—' }}
          </DescriptionsItem>
        </Descriptions>
      </div>

      <div class="base-panel">
        <div class="base-panel__title">磁盘状态</div>
        <Table
          :columns="diskColumns"
          :data-source="data.sysFiles ?? []"
          :pagination="false"
          :row-key="(row: Record<string, any>) => row.dirName"
          size="small"
        >
          <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'usage'">
              <Progress
                :percent="Math.round(Number(record.usage ?? 0) * 10) / 10"
                :stroke-color="
                  Number(record.usage) > 80 ? '#e5484d' : '#1677ff'
                "
                size="small"
              />
            </template>
          </template>
        </Table>
      </div>
    </div>
  </BasePage>
</template>

<style scoped>
.base-panel {
  padding: 16px;
  background-color: var(--ant-color-bg-container, #fff);
  border-radius: 8px;
}

.base-panel__title {
  margin-bottom: 12px;
  font-size: 14px;
  font-weight: 600;
}
</style>
