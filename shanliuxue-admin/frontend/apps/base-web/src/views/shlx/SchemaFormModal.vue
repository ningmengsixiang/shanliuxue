<script lang="ts" setup>
import { message, Modal } from 'ant-design-vue';
import { reactive, ref, watch } from 'vue';

import FieldControl from './FieldControl.vue';
import type { ShlxField } from './types';

const props = defineProps<{
  fields: ShlxField[];
  initial?: Record<string, any>;
  open: boolean;
  submitting?: boolean;
  title: string;
  width?: number;
}>();
const emit = defineEmits<{
  'update:open': [boolean];
  cancel: [];
  submit: [Record<string, any>];
}>();

const form = reactive<Record<string, any>>({});
const jsonText = reactive<Record<string, string>>({});
const invalid = ref<Record<string, string>>({});

function isJson(f: ShlxField) {
  return f.type === 'json';
}

function init() {
  const init0 = props.initial || {};
  for (const k of Object.keys(form)) delete form[k];
  for (const k of Object.keys(jsonText)) delete jsonText[k];
  invalid.value = {};
  for (const f of props.fields) {
    let v = init0[f.key];
    if (v === undefined || v === null) v = f.default;
    if (isJson(f)) {
      if (typeof v === 'string' && v.trim() !== '') {
        jsonText[f.key] = v;
      } else if (v === undefined || v === null) {
        jsonText[f.key] = '';
      } else {
        jsonText[f.key] = JSON.stringify(v, null, 2);
      }
    } else if (f.type === 'tags' || f.type === 'multiselect') {
      form[f.key] = Array.isArray(v) ? [...v] : v === undefined || v === null || v === '' ? [] : [v];
    } else if (f.type === 'switch') {
      form[f.key] = !!v;
    } else {
      form[f.key] = v === undefined || v === null ? undefined : v;
    }
  }
}

watch(
  () => [props.open, props.initial, props.fields],
  () => {
    if (props.open) init();
  },
  { immediate: true },
);

function displayFields() {
  return props.fields.filter((f) => !f.hideOnEdit || true);
}

function submit() {
  const values: Record<string, any> = {};
  const errs: Record<string, string> = {};
  for (const f of props.fields) {
    let v: any;
    if (isJson(f)) {
      const t = (jsonText[f.key] ?? '').trim();
      if (!t) {
        v = undefined;
      } else {
        try {
          v = JSON.parse(t);
        } catch (error: any) {
          errs[f.key] = `JSON 格式错误：${error?.message || ''}`;
          continue;
        }
      }
    } else {
      v = form[f.key];
    }
    if (f.required && (v === undefined || v === null || v === '' || (Array.isArray(v) && v.length === 0))) {
      errs[f.key] = `${f.label}为必填项`;
      continue;
    }
    values[f.key] = v;
  }
  invalid.value = errs;
  const keys = Object.keys(errs);
  if (keys.length > 0) {
    message.error(`请检查表单：${errs[keys[0]!] ?? ''}`);
    return;
  }
  emit('submit', values);
}

function close() {
  emit('update:open', false);
  emit('cancel');
}
</script>

<template>
  <Modal
    :open="open"
    :title="title"
    :width="width || 720"
    :confirm-loading="submitting"
    destroy-on-close
    ok-text="提交"
    cancel-text="取消"
    @cancel="close"
    @ok="submit"
  >
    <div class="shlx-schema-form">
      <div
        v-for="f in displayFields()"
        :key="f.key"
        class="shlx-form-item"
        :style="{ width: `${((f.span || 12) / 24) * 100}%` }"
      >
        <div class="shlx-form-label">
          <span v-if="f.required" class="shlx-req">*</span>{{ f.label }}
          <span class="shlx-form-key">{{ f.key }}</span>
        </div>
        <div class="shlx-form-control">
          <FieldControl
            v-if="isJson(f)"
            :field="f"
            :value="jsonText[f.key]"
            @update:value="(v: any) => (jsonText[f.key] = v ?? '')"
          />
          <FieldControl
            v-else
            :field="f"
            :value="form[f.key]"
            @update:value="(v: any) => (form[f.key] = v)"
          />
        </div>
        <div v-if="invalid[f.key]" class="shlx-form-err">{{ invalid[f.key] }}</div>
        <div v-else-if="f.help" class="shlx-form-help">{{ f.help }}</div>
      </div>
    </div>
  </Modal>
</template>

<style scoped>
.shlx-schema-form {
  display: flex;
  flex-wrap: wrap;
  gap: 12px 16px;
  max-height: 62vh;
  padding-right: 4px;
  overflow-y: auto;
}
.shlx-form-item {
  box-sizing: border-box;
  min-width: 220px;
}
.shlx-form-label {
  margin-bottom: 4px;
  color: #374151;
  font-size: 13px;
  font-weight: 500;
}
.shlx-req {
  margin-right: 2px;
  color: #ef4444;
}
.shlx-form-key {
  margin-left: 6px;
  color: #9ca3af;
  font-size: 11px;
  font-weight: 400;
}
.shlx-form-err {
  margin-top: 2px;
  color: #ef4444;
  font-size: 12px;
}
.shlx-form-help {
  margin-top: 2px;
  color: #9ca3af;
  font-size: 12px;
}
</style>
