---
project_id: shanliuxue
doc_id: DESIGN-TOKEN-DECISION-001
doc_type: GAP
spec_version: 0.2.0
status: 草稿
owner: 设计负责人
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-20 | PRE-04：裁决 design-tokens.json v2.0.0 为 App Token 唯一真源；列明冲突映射、采用值、受影响文件/读取路径与回滚点
  - 0.2.0 | 2026-12-23 | 随三端原生决策（ADR-013 v2 / CLAR-001 修订）撤销 §5.2 的 Flutter 生成路径，改为 iOS/Android/HarmonyOS 三端资源与常量映射；登记 UI-001 2.0.0、PDD-001 2.0.0、SDD-002 2.0.0、CONST-001 1.0.1、CLAR-REG-001 等写回已在 docs/native-3platform-architecture 分支完成（CR 由主控登记/审批）；根设计规范三端适用说明同步。
---

# 设计 Token 唯一真源裁决 DESIGN-TOKEN-DECISION-001

> 回链：[PRE-DEV-001](../00-governance/PRE-DEV-001.md) PRE-04 · [GAP-001](../00-governance/GAP-001.md) GAP-001-12 · [CLAR-REG-001](../00-governance/CLAR-REG-001.md) CLAR-010。
> 范围：闪留学 App 设计系统（`ShanliuxueDesignSystem`）token；不含运营管理端 `--base-*` 主题 token（§5.4）。
> 性质：开发前设计裁决，工作产物 0.1.0 草稿；不修改已冻结的 1.0.0 基线原文。

## 1. 裁决

1. **唯一真源 = [design-tokens.json](../../ShanliuxueDesignSystem/AI_SPEC/design-tokens.json) v2.0.0**（`meta.version` 实读为 `"2.0.0"`）。App 设计 token 的取值与命名均以此 JSON 的 `$value` 与键名为准。
2. [闪留学设计规范.md](../../闪留学设计规范.md) §2.1 与 [UI-001](UI-001.md) §3 只是**抄录说明**；与 JSON 冲突时以 JSON 为准，文本必须按 §5.3 经 CR 回写为 JSON 的采纳值。设计稿、设计系统 README、三端参考代码和任何后续实现都不得反向覆盖 JSON。
3. 旧文本独有的 token 名/档位（`spacing.base`、`radius.full`、`shadow.sm` / `md` / `lg`、`spacing 20` 等）**不是合法 token**：不得新增，不得把其旧值写入新代码。确有 JSON 之外的新增档位需求时，先提新 token 提案，再走 CR；不得用插值伪造。
4. 依据：CLAR-010 已于 2026-12-17 按选项 A「JSON token v2.0.0」**已确认**（用户「继续」确认整批假设并冻结 1.0.0，见 [FREEZE-001](../00-governance/FREEZE-001.md)）。本轮只是把已确认结论落成开发前可执行裁决，**不新增用户/法务确认点**。
5. **文档仍滞后**：CLAR 表「写回状态=已写回」与原文不符——[UI-001](UI-001.md) 与 [闪留学设计规范.md](../../闪留学设计规范.md) 仍有「候选真源 / 冲突待裁」的旧字句。CR 回写前以本文 + JSON v2.0.0 为准，不得再拿旧字句把冲突当未决。

## 2. 取证：实读 JSON v2.0.0（2026-12-20）

- 文件 SHA-256：`08ee9fdea965d5c3a5e4df212e8a60a556d1d9db0fd1112601c04ca77084a644`
- 读取时 git HEAD：`0921b51731c7e7e85fd0052d44509cd422c0bf04`
- `meta.version` = `2.0.0`；`meta.baselineCanvas` = `750x1624px (@2x)` / `375x812pt` / `375x812dp` / `375x812vp`
- JSON 顶层：`meta`、`color`（22 项）、`typography`（9 项）、`spacing`（9 项）、`radius`（6 项）、`border`（2 项）、`shadow`（2 项）

复核（可重放）：

```bash
python3 - <<'PY'
import json, hashlib
b = open("ShanliuxueDesignSystem/AI_SPEC/design-tokens.json", "rb").read()
d = json.loads(b)
print(d["meta"]["version"])                         # 2.0.0
print(hashlib.sha256(b).hexdigest())                # 08ee9f...a644
print({k: v["$value"] for k, v in d["radius"].items()})
PY
```

## 3. 冲突映射表（旧文本 → 唯一采纳值）

> 旧值来源：[闪留学设计规范.md](../../闪留学设计规范.md) §2.1（V1.0）；JSON 路径为 design-tokens.json v2.0.0 原字段。每行「采纳值」为唯一可用值，旧值一律废弃、不得生成到新代码。行号是 2026-12-20 读到的当前冻结稿位置，回写时以引文为准。

| # | 冲突/差异 | 旧文本写法 | JSON 路径 | 采纳值 | 处置 |
|---|---|---|---|---|---|
| C1 | radius.sm | `sm=6`（L36） | `radius.sm.$value` | **8** | 6 改 8 |
| C2 | radius 全圆角名/值 | `full=9999`（L36） | `radius.pill.$value` | **999**，键名 `pill` | `full` 名与 9999 废止；写 `pill=999` |
| C3 | spacing.md | `md=8`（L34） | `spacing.md.$value` | **12** | 8 改 12 |
| C4 | spacing.base | `base=8`（L34） | 无此键 | 无 `base` token；8 的档位是 `spacing.sm` | 删除 `base=8` 说法 |
| C5 | spacing 20 档 | 常用序列含 `20`（L34） | 无此键 | 不设 20；按场景取 `lg=16` 或 `xl=24` | 删 20，不得自建 20 |
| C6 | shadow 低档 | `sm: 0 2px 8px rgba(0,0,0,.06)`（L40） | `shadow.card.$value` | `#000000` / opacity `0.06` / offsetX 0 / offsetY 4 / radius 12 | 旧 sm 废止；普通白卡用 `card` |
| C7 | shadow 中档 | `md: 0 8px 24px rgba(0,0,0,.08)`（L40） | `shadow.elevated.$value` | `#000000` / opacity `0.10` / offsetX 0 / offsetY 8 / radius 20 | 旧 md 废止；浮层/弹窗用 `elevated` |
| C8 | shadow 高档 | `lg: 0 16px 40px rgba(0,0,0,.12)`（L40） | 同 `shadow.elevated.$value` | 同 C7 | 旧 lg 废止；不设第三档；如确需新档，提新 token 提案 + CR |
| C9 | 设计系统版本称谓 | `ShanliuxueDesignSystem`（V2.0，…）（L5） | `meta.version` | **2.0.0**，统一写作 `design-tokens.json v2.0.0` | V2.0 只是 2.0.0 的简写，同版；不得当另一版本 |

判读规则：

- JSON 的 `$value` 是唯一取值；`tokens` 字段里 iOS/Android/HarmonyOS 符号名只是映射名，不是第二套值。
- `shadow.$value.radius` 是模糊半径，不是 `radius` 圆角 token；JSON 没有 `spread` 字段，按 0。
- 单位按 `meta.baselineCanvas`：iOS `pt` / Android `dp` / HarmonyOS `vp`；旧文本里的 `px` 不另设换算。旧文「4 为基准」是栅格原则，不改变 JSON 的 2/4/8/12/16/24/32 档位。
- 阴影只保留两档用途：普通白卡 → `shadow.card`；吸底栏、浮层、Modal、Toast → `shadow.elevated`（与 [ShanliuxueDesignSystem/README.md](../../ShanliuxueDesignSystem/README.md) §4.3 的命名一致）。
- 色值、字号等其它 token 组从 JSON 读取，本裁决不改其值（已读：`color` 22 项、`typography` 9 项，转抄与 JSON 无殊）。

## 4. 采用值（直接摘录 JSON v2.0.0 的 `$value`）

### 4.1 spacing

| token | 值 | token | 值 |
|---|---:|---|---:|
| xxs | 2 | xs | 4 |
| sm | 8 | md | 12 |
| lg | 16 | xl | 24 |
| xxl | 32 | pageHorizontal | 16 |
| gridGutter | 12 |  |  |

### 4.2 radius

| token | xs | sm | md | lg | xl | pill |
|---|---:|---:|---:|---:|---:|---:|
| 值 | 4 | 8 | 12 | 16 | 24 | 999 |

### 4.3 shadow

| token | color | opacity | offsetX | offsetY | radius（模糊） |
|---|---:|---:|---:|---:|---:|
| card | `#000000` | 0.06 | 0 | 4 | 12 |
| elevated | `#000000` | 0.10 | 0 | 8 | 20 |

### 4.4 border

| token | 值 |
|---|---:|
| signatureWidth | 2 |
| hairlineWidth | 0.5 |

> 等值对照（仅供核对，不是额外真源）：`shadow.card` = `0 4 12 rgba(0,0,0,0.06)`；`shadow.elevated` = `0 8 20 rgba(0,0,0,0.10)`。这些数值即 §4.3 的 JSON 字面量，不从旧文本的 px 值换算。

## 5. 受影响文件与实现读取路径

### 5.1 真源链

| 层 | 文件 | 结论 |
|---|---|---|
| 唯一真源 | [design-tokens.json](../../ShanliuxueDesignSystem/AI_SPEC/design-tokens.json) | v2.0.0，SHA-256 见 §2；本裁决不改它 |
| 强制规则 | [AI_CODING_RULES.md](../../ShanliuxueDesignSystem/AI_SPEC/AI_CODING_RULES.md) | 已声明「所有色值与尺寸真值以 … 为唯一来源」；继续有效 |
| 人读说明 | [README.md](../../ShanliuxueDesignSystem/README.md) | §4.1–4.3 的 spacing/radius/shadow 与 JSON 一致；有冲突仍以 JSON 为准 |
| 组件结构 | [components-registry.json](../../ShanliuxueDesignSystem/AI_SPEC/components-registry.json) | `schemaVersion: 1.0.0` 是组件表 schema 版本，不是 token 版本；不得当 token 真源 |
| 三端对照 | [CROSS_PLATFORM_SPEC.md](../../ShanliuxueDesignSystem/CROSS_PLATFORM_SPEC.md) | 只给命名/单位对照；值是 JSON 映射 |

### 5.2 实现读取路径（当前参考实现逐个核对，不作为真源）

| 平台 | 读取文件 | 现状 → 实现要求 |
|---|---|---|
| iOS | [SLXTokens.swift](../../ShanliuxueDesignSystem/Sources/SLXTokens.swift) | `SLXSpacing` 9 项一致；`SLXShadow` card/elevated 一致；`SLXBorder` 一致。`SLXRadius` 只有 xs..xl（**缺 `pill`**）→ 按 JSON 补 `pill=999`（不得用 9999）。`hairlineWidth = 1/UIScreen.main.scale`，@2x 为 0.5，与 JSON 0.5 一致。 |
| Android | [SLXTokens.kt](../../ShanliuxueDesignSystem/Android/tokens/SLXTokens.kt) | `SLXSpacing` / `SLXRadius` 一致（`Pill = RoundedCornerShape(50)` 是全胶囊表达式，语义=999，不另立值）；**缺 `SLXShadow` token**，`HairlineWidth = 1.dp` 与 JSON 0.5 不符 → 按 JSON 补 shadow、hairline 改 0.5。 |
| HarmonyOS | [SLXTokens.ets](../../ShanliuxueDesignSystem/HarmonyOS/tokens/SLXTokens.ets) | spacing、radius（pill=999）、border（0.5）、shadow（card/elevated）与 JSON 一致。 |
| ~~Flutter App~~ | **已撤销（2026-12-23，ADR-013 v2）**：不再存在 Flutter/Dart 工程与 token 生成路径；三端分别按上方 iOS/Android/HarmonyOS 行落地。历史「由 JSON 生成 Dart token 常量」的建议作废，不得据此新增 Dart 包或代码。 |

- 各组件的实现只引用当前平台 token 常量（如 `SLXSpacing.md`=12、`SLXRadius.sm`=8、`SLXShadow.elevated`），页面不得硬编码数值（[AI_CODING_RULES.md](../../ShanliuxueDesignSystem/AI_SPEC/AI_CODING_RULES.md)）。
- 2026-12-20 查 `scripts/`、`.github/` 未见 token 生成/对照脚本；若后续建生成器，输入必须是本 JSON。若发现值不一致，按 §6 回滚/重裁，不能以代码反推真源。

### 5.3 需 CR 回写的冻结文档（当前原文仍是旧话）

| 文件 | 旧话（待改） | CR 回写动作 |
|---|---|---|
| [UI-001.md](UI-001.md) | 旧版「候选真源/冲突待裁」字句 | **2026-12-23 已随 2.0.0 写回**：唯一真源 JSON v2.0.0 + 三端资源映射；CR 待主控登记。 |
| [闪留学设计规范.md](../../闪留学设计规范.md) | §2.1 的 spacing `md=8`/`base=8`/`20`、radius `sm=6`/`full=9999`、阴影 sm/md/lg 三档；第 5 行 V2.0 称谓 | §3 的 C1–C9 逐条抄录；统一写 `design-tokens.json v2.0.0` |
| [PDD-001.md](PDD-001.md) | 旧版「先裁决 CLAR-010」措辞 | **2026-12-23 已随 2.0.0 写回**：引用 JSON v2.0.0 与三端路由；CR 待主控登记。 |
| [SDD-002-app.md](SDD-002-app.md) | §1/§3「CLAR-010 未裁」及「裁决前不得…」；旧 Flutter 技术栈 | **2026-12-23 已随 2.0.0 写回**：ADR-013 v2 三端原生（iOS Swift+UIKit / Android Kotlin+Compose / HarmonyOS ArkTS+ArkUI），token 经三端资源/常量落地，Flutter 生成路径撤销；CR 待主控登记。 |
| [CONST-001.md](../00-governance/CONST-001.md) | 旧版 Token 待裁/未决字句 | **2026-12-23 已随 1.0.1 最小写回**：CLAR-010 已裁 JSON v2.0.0；其余产品约束未改。CR 待主控登记。 |
| [CLAR-REG-001.md](../00-governance/CLAR-REG-001.md) | CLAR-010 旧结论 | 此前已为已确认确定句；2026-12-23 随 CLAR-001 修订与 CLAR-018/019 登记同步。 |
| [GAP-001.md](../00-governance/GAP-001.md) / [PRE-DEV-001.md](../00-governance/PRE-DEV-001.md) | GAP-001-12「部分（假设待裁）」、PRE-04「待做」 | 待 CR 回写后再由 lead 改「已裁/完成」；本文不自行改台账 |

- 2026-12-23 状态更新：本分支（`docs/native-3platform-architecture`）已完成 UI-001/PDD-001/SDD-002-app/CONST-001/CLAR-REG-001 等文档本体写回并升版；CR 登记/审批与合并由主控在 [CR-REG-001](../00-governance/CR-REG-001.md) 办理，合并前不得宣称 CR 已批准。根《闪留学设计规范.md》《闪留学品牌规范.md》已补三端适用说明，其 §2.1 旧数值的逐处替换仍可在设计后审/下次规范升版完成。
- 其它「CLAR-010 未决」的历史/索引字句（READINESS-001、DIFF/PACKAGE 等）由主控安排一致性处理；不得拿旧快照否定本文。

### 5.4 不受影响（边界）

- 运营管理端 `--base-*`：定义在 [index.css](../../shanliuxue-admin/frontend/packages/@base/theme/src/index.css) 与 [tokens.ts](../../shanliuxue-admin/frontend/packages/@base/theme/src/tokens.ts)（另见 [theme.css](../../shanliuxue-admin/frontend/internal/tailwind-config/src/theme.css)、[antd-theme.ts](../../shanliuxue-admin/frontend/packages/@base/ui-kit/src/antd-theme.ts) 与 [UI规范.md](../../shanliuxue-admin/wiki/通用/UI规范.md)）。这是管理端的独立主题体系，**不读 App 的 design-tokens.json**，本裁决不改其值；如管理端有冲突，另立 CLAR，不套用本文。
- `design-tokens.json` 本身、`components-registry.json` 与品牌规范 V1.0 的色值：本次不改。组件尺寸（如 48 高、胶囊）由 components-registry / UI 规范管理，不是本 token 冲突对象。

## 6. 回滚点

**回滚基线（2026-12-20 读取）**：git HEAD `0921b51731c7e7e85fd0052d44509cd422c0bf04` + `design-tokens.json` SHA-256 `08ee9fdea965d5c3a5e4df212e8a60a556d1d9db0fd1112601c04ca77084a644`；`UI-001.md` 1.0.0 / `闪留学设计规范.md` V1.0 未改。本文仅新增 1 个文件，没有改代码或冻结原稿。

| 时点 | 回滚动作 |
|---|---|
| 只新增了本文（当前） | 将本文状态改「已撤销」并写明原因；将 `PRE-DEV-001` PRE-04、`GAP-001-12` 恢复「待做/部分（待裁）」；重开 CLAR-010 待确认。无代码影响。 |
| 已按本文做 CR 回写 | 上一步 + 回退该 CR 对 UI-001/设计规范/PDD-001/SDD-002-app/CONST-001 的改字（回 1.0.0 冻结原文），保留撤销记录。 |
| 已按本文生成 token 常量 | 再 revert 引用本文的实现/生成提交，回到 HEAD `0921b51...` 的只读快照；**禁止**把旧文本 radius 6 / spacing md 8 / 三档 shadow 当 fallback。 |
| JSON 被改版（SHA 变化） | 本文立即停止作为依据：重读新 JSON、重开 GAP-001-12 并另出裁决；旧 2.0.0 值仅历史。 |

- 触发回滚：设计负责人撤回本裁决；JSON 值/版本变化；或审计发现与品牌/法务约束冲突。回滚后按 [CLAR-REG-001](../00-governance/CLAR-REG-001.md) 与 [CR-REG-001](../00-governance/CR-REG-001.md) 留痕，不得静默改值。
- 回滚后不得使用旧冲突值继续开发；回到「待裁」即停止用该组 token（可暂缓相关页面）。

## 7. 悬留项与结论

- **用户确认**：无新增。CLAR-010 已由用户在 2026-12-17「继续」确认（选项 A）；本裁决不要求二次确认。
- **法务确认**：无。本裁决只涉及视觉 token，不涉个人信息/合同/许可。
- **仍待办（不阻断本裁决的采用）**：
  1. 文档本体已在 `docs/native-3platform-architecture` 分支回写（2026-12-23）；CR 登记/审批与合并由主控按 CR-REG-001 办理；GAP-001-12 关闭仍需 CR 批准与 lead 台账更新。
  2. 三端 token 参考实现的缺口按 §5.2 在开发前修正（iOS pill；Android shadow 与 hairline）；不是用户确认点。
  3. lead 更新 PRE-DEV-001 PRE-04 / GAP-001-12 状态并接 README 索引。
- **完成判据**：本文已给「UI-001 明确唯一真源」的裁决正文与冲突映射；但冻结原文回写前，GAP-001-12 不能宣告关闭。
