<script lang="ts" setup>
import { computed } from 'vue';

import {
  DatePicker,
  Input,
  InputNumber,
  Select,
  Switch,
} from 'ant-design-vue';

import type { ShlxField } from './types';

const props = defineProps<{ field: ShlxField; disabled?: boolean; value: any }>();
const emit = defineEmits<{ 'update:value': [any] }>();

const type = computed(() => props.field.type || 'text');

function setVal(v: any) {
  emit('update:value', v);
}

function onInput(e: any) {
  setVal(e?.target ? e.target.value : e);
}
</script>

<template>
  <div class="shlx-field-control">
    <Switch
      v-if="type === 'switch'"
      :checked="!!value"
      :disabled="disabled"
      checked-children="开"
      uncheck-children="关"
      @change="(v: any) => setVal(v)"
    />
    <InputNumber
      v-else-if="type === 'number'"
      :value="value === '' || value === null || value === undefined ? null : value"
      :disabled="disabled"
      :placeholder="field.placeholder || '请输入数字'"
      style="width: 100%"
      @update:value="(v: any) => setVal(v)"
    />
    <Select
      v-else-if="type === 'select'"
      :value="value"
      :options="field.options || []"
      :disabled="disabled"
      :placeholder="field.placeholder || '请选择'"
      allow-clear
      show-search
      option-filter-prop="label"
      style="width: 100%"
      @update:value="(v: any) => setVal(v)"
    />
    <Select
      v-else-if="type === 'multiselect' || type === 'tags'"
      :value="value"
      :options="field.options || []"
      :disabled="disabled"
      :mode="type === 'multiselect' ? 'multiple' : 'tags'"
      :placeholder="field.placeholder || '请选择/输入后回车'"
      allow-clear
      style="width: 100%"
      @update:value="(v: any) => setVal(v)"
    />
    <DatePicker
      v-else-if="type === 'datetime'"
      :value="value"
      :disabled="disabled"
      :placeholder="field.placeholder || '请选择时间'"
      show-time
      value-format="YYYY-MM-DDTHH:mm:ss"
      format="YYYY-MM-DD HH:mm:ss"
      style="width: 100%"
      @update:value="(v: any) => setVal(v)"
    />
    <DatePicker
      v-else-if="type === 'date'"
      :value="value"
      :disabled="disabled"
      :placeholder="field.placeholder || '请选择日期'"
      value-format="YYYY-MM-DD"
      format="YYYY-MM-DD"
      style="width: 100%"
      @update:value="(v: any) => setVal(v)"
    />
    <Input.Password
      v-else-if="type === 'password'"
      :value="value"
      :disabled="disabled"
      :placeholder="field.placeholder || '请输入'"
      autocomplete="new-password"
      @update:value="onInput"
    />
    <Input.TextArea
      v-else-if="type === 'textarea' || type === 'richtext' || type === 'json'"
      :value="value === null || value === undefined ? '' : value"
      :disabled="disabled"
      :rows="field.rows || (type === 'json' ? 8 : type === 'richtext' ? 6 : 3)"
      :placeholder="field.placeholder || (type === 'json' ? '请输入合法 JSON' : '请输入')"
      :class="{ 'shlx-json-input': type === 'json' }"
      @update:value="onInput"
    />
    <Input
      v-else
      :value="value === null || value === undefined ? '' : value"
      :disabled="disabled"
      :placeholder="field.placeholder || '请输入'"
      @update:value="onInput"
    />
  </div>
</template>

<style scoped>
.shlx-field-control {
  width: 100%;
}
.shlx-json-input {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
  font-size: 12px;
  line-height: 1.5;
}
</style>
