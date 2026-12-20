import type { ZodTypeAny } from 'zod';

import { isObject, isString } from '@vben-core/shared/utils';

/**
 * Get the lowest level Zod type (zod4 `_zod.def` internals).
 * Unwraps optional/default/nullable wrappers and legacy chained schemas.
 */
export function getBaseRules<ChildType extends ZodTypeAny = ZodTypeAny>(
  schema: ChildType,
): ChildType | null {
  if (!schema || isString(schema)) return null;
  const def = (schema as any)._zod?.def ?? (schema as any)._def ?? {};
  if (def.innerType) return getBaseRules(def.innerType as ChildType);
  if (def.schema) return getBaseRules(def.schema as ChildType);

  return schema as ChildType;
}

/**
 * Search for a "default" in the zod4 schema stack and return its value.
 */
export function getDefaultValueInZodStack(schema: ZodTypeAny): any {
  if (!schema || isString(schema)) return;
  const def = (schema as any)._zod?.def ?? (schema as any)._def ?? {};
  if (def.type === 'default') {
    return typeof def.defaultValue === 'function'
      ? def.defaultValue()
      : def.defaultValue;
  }
  if (def.innerType) {
    return getDefaultValueInZodStack(def.innerType as ZodTypeAny);
  }
  if (def.schema) {
    return getDefaultValueInZodStack(def.schema as ZodTypeAny);
  }
  return undefined;
}

export function isEventObjectLike(obj: any) {
  if (!obj || !isObject(obj)) {
    return false;
  }
  return Reflect.has(obj, 'target') && Reflect.has(obj, 'stopPropagation');
}
