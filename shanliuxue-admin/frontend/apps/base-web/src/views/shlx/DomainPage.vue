<script lang="ts" setup>
import { Button, Card, Tabs } from 'ant-design-vue';
import { computed, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import { SHLX_DOMAINS } from './registry';
import ResourcePanel from './ResourcePanel.vue';

const props = defineProps<{ domain: string }>();
const route = useRoute();
const router = useRouter();

const domainDef = computed(() => SHLX_DOMAINS[props.domain] || SHLX_DOMAINS.content!);
const activeKey = ref<string>(String(route.query.tab || '') || domainDef.value.tabs[0]?.key || '');
const tick = ref(0);

function refreshPage() {
  tick.value += 1;
}

function onTabChange(key: any) {
  activeKey.value = String(key);
  router.replace({ path: route.path, query: { ...route.query, tab: activeKey.value } });
}

const activeResource = computed(
  () => domainDef.value.tabs.find((t) => t.key === activeKey.value) || domainDef.value.tabs[0],
);
</script>

<template>
  <div class="shlx-domain-page">
    <Card :bordered="false">
      <div class="domain-head">
        <div>
          <h2>{{ domainDef.title }}</h2>
          <p>{{ domainDef.description }}</p>
        </div>
        <Button @click="refreshPage">刷新</Button>
      </div>
      <Tabs
        :active-key="activeKey"
        type="card"
        @change="onTabChange"
      >
        <Tabs.TabPane v-for="tab in domainDef.tabs" :key="tab.key" :tab="tab.label" />
      </Tabs>
      <ResourcePanel v-if="activeResource" :key="`${activeResource.key}#${tick}`" :resource="activeResource" />
    </Card>
  </div>
</template>

<style scoped>
.shlx-domain-page {
  padding: 16px;
}
.domain-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 8px;
}
.domain-head h2 {
  margin: 0 0 6px;
  font-size: 20px;
  font-weight: 600;
}
.domain-head p {
  margin: 0;
  color: #6b7280;
}
</style>
