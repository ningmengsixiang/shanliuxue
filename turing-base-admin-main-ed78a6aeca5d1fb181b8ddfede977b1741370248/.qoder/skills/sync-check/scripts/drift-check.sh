#!/usr/bin/env bash
# 共享基建漂移检查：逐项输出 PASS/DRIFT，退出码非 0 表示存在漂移。
# 用法：bash .qoder/skills/sync-check/scripts/drift-check.sh（任意目录均可，自动定位仓库根）
set -u
root="$(cd "$(dirname "$0")/../../../.." && pwd)" || exit 1
cd "$root" || exit 1
S=turing-single-admin/frontend
T=turing-tenant-admin/frontend
fail=0

for f in \
  "$S/packages/@base/ui-kit/src/styles/components.css" \
  "$T/packages/@base/ui-kit/src/styles/components.css" \
  "$S/packages/@base/theme/src/index.css" \
  "$T/packages/@base/theme/src/index.css" \
  "$S/apps/base-web/src/adapter/component/index.ts" \
  "$T/apps/base-web/src/adapter/component/index.ts" \
  "$S/apps/base-web/src/api/core/menu.ts" \
  "$T/apps/base-web/src/api/core/menu.ts" \
  "$S/docs/UI规范.md" "$T/docs/UI规范.md" "wiki/通用/UI规范.md" \
  AGENTS.md turing-single-admin/AGENTS.md turing-tenant-admin/AGENTS.md \
  "$S/packages/@base/ui-kit/src/components/BasePage.vue" \
  "$T/packages/@base/ui-kit/src/components/BasePage.vue" \
  "$S/apps/base-web/src/components/UserPickerModal.vue" \
  "$T/apps/base-web/src/components/UserPickerModal.vue" \
  "$S/packages/@base/ui-kit/src/components/types.ts" \
  "$T/packages/@base/ui-kit/src/components/types.ts"; do
  [ -f "$f" ] || { echo "ERROR 缺少源文件：$f（请在仓库内运行）"; exit 2; }
done
for f in BaseSearchTablePage.vue BaseListPage.vue BaseCardPage.vue types.ts; do
  for p in "$S" "$T"; do
    [ -f "$p/packages/@base/ui-kit/src/templates/$f" ] || { echo "ERROR 缺少源文件：$p/.../templates/$f"; exit 2; }
  done
done

check() {
  local name="$1" a="$2" b="$3"
  if diff -q "$a" "$b" >/dev/null 2>&1; then
    echo "PASS  $name"
  else
    echo "DRIFT $name"
    fail=1
  fi
}

# components.css：多租户预期仅多 BaseServiceFrame 尾段（剔除后比对，忽略尾部空行）
trim_tail() { awk '{a[NR]=$0} END{n=NR; while(n>0 && a[n]=="") n--; for(i=1;i<=n;i++) print a[i]}'; }
check "components.css（除 BaseServiceFrame 段）" \
  <(trim_tail < "$S/packages/@base/ui-kit/src/styles/components.css") \
  <(awk '/^\/\* ===== BaseServiceFrame/{exit} {print}' "$T/packages/@base/ui-kit/src/styles/components.css" | trim_tail)

check "theme/index.css" "$S/packages/@base/theme/src/index.css" "$T/packages/@base/theme/src/index.css"
check "adapter/component/index.ts" "$S/apps/base-web/src/adapter/component/index.ts" "$T/apps/base-web/src/adapter/component/index.ts"
check "BasePage.vue" "$S/packages/@base/ui-kit/src/components/BasePage.vue" "$T/packages/@base/ui-kit/src/components/BasePage.vue"
check "components/types.ts" "$S/packages/@base/ui-kit/src/components/types.ts" "$T/packages/@base/ui-kit/src/components/types.ts"
check "components/UserPickerModal.vue" "$S/apps/base-web/src/components/UserPickerModal.vue" "$T/apps/base-web/src/components/UserPickerModal.vue"
check "api/system.ts 选人接口段落" \
  <(sed -n '/选人弹窗用户行/,/^}/p' "$S/apps/base-web/src/api/system.ts") \
  <(sed -n '/选人弹窗用户行/,/^}/p' "$T/apps/base-web/src/api/system.ts")
for f in BaseSearchTablePage.vue BaseListPage.vue BaseCardPage.vue types.ts; do
  check "templates/$f" "$S/packages/@base/ui-kit/src/templates/$f" "$T/packages/@base/ui-kit/src/templates/$f"
done

# menu.ts 仅比对 iconMap 段落（其余路由转换逻辑各自维护）
check "menu.ts iconMap 段落" \
  <(sed -n '/^const iconMap/,/^};/p' "$S/apps/base-web/src/api/core/menu.ts") \
  <(sed -n '/^const iconMap/,/^};/p' "$T/apps/base-web/src/api/core/menu.ts")

# UI 规范：第 0–6、8 节同源（第 7 节迁移对照表各自维护，剔除后比对）
strip7() { awk '/^## 7\./{skip=1} /^## 8\./{skip=0} !skip' "$1"; }
check "UI规范.md 第0–6/8节（single↔tenant）" \
  <(strip7 "$S/docs/UI规范.md") <(strip7 "$T/docs/UI规范.md")
# wiki 同源文本：头部导语不同，从「## 0.」起比对
check "wiki/通用/UI规范.md ↔ 项目权威文本" \
  <(sed -n '/^## 0\./,$p' wiki/通用/UI规范.md | awk '/^## 7\./{skip=1} /^## 8\./{skip=0} !skip') \
  <(sed -n '/^## 0\./,$p' "$S/docs/UI规范.md" | awk '/^## 7\./{skip=1} /^## 8\./{skip=0} !skip')

echo "INFO  AGENTS 行数：root=$(wc -l < AGENTS.md) single=$(wc -l < turing-single-admin/AGENTS.md) tenant=$(wc -l < turing-tenant-admin/AGENTS.md)（根软上限 150，超限先下沉细节）"

if [ "$fail" -eq 0 ]; then
  echo "结论：共享基建无漂移"
else
  echo "结论：存在漂移，按 wiki/标准项目/同步规则.md 同步修复（项目特有差异须登记「已知合理差异」）"
fi
exit "$fail"