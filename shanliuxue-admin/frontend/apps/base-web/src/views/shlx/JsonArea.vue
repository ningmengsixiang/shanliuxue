<script lang="ts" setup>
import { Input } from 'ant-design-vue';

const props = defineProps<{ modelValue?: string; rows?: number; placeholder?: string }>();
const emit = defineEmits<{ 'update:modelValue': [string] }>();

function onInput(e: any) {
  emit('update:modelValue', e?.target ? e.target.value : (e ?? ''));
}
</script>

<template>
  <Input.TextArea
    class="shlx-json-area"
    :rows="rows || 12"
    
    :value="props.modelValue ?? ''"
    :placeholder="placeholder || '请输入合法 JSON'"
    @update:value="onInput"
  />
</template>

<style scoped>
.shlx-json-area {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
  font-size: 12px;
  line-height: 1.5;
}
</style>
