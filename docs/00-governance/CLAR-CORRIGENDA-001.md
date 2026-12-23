---
project_id: shanliuxue
doc_id: CLAR-CORRIGENDA-001
doc_type: GAP
spec_version: 0.2.0
status: 草稿
owner: 文档治理
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-20 | 新建 PRE-03 读时纠偏：确认 CLAR-REG-001 的 17 条已确认结论；盘点仍写「CLAR 未决/待确认」的过时表述并给出建议修正文字；区分 1.0.0 冻结快照与应回写工作件。不修改既有文档。
  - 0.2.0 | 2026-12-23 | 随三端原生决策（CLAR-001 修订/CLAR-018/ADR-013 v2）增加废止横幅与 §10：本文件中所有「Flutter 单代码库 / Dart / Riverpod / go_router / Dio / Drift / flutter test」的现行性断言（§2 CLAR-001/015 及各历史建议替换文字）均已被三端原生结论替代；历史引文保留用于追溯，当前以 SDD-002-app 2.0.0、TDD-002-app 2.0.0 与 CLAR-REG 0.2.0 为准。
---

# CLAR 过期表述读时纠偏 CLAR-CORRIGENDA-001

> **用途**：用户 2026-12-17 回复「继续」，确认 [CLAR-REG-001](CLAR-REG-001.md) 的 17 条，并将文档基线冻结为 1.0.0。此后多份文档仍保留确认前写的「CLAR-xxx 未决/待确认」字句。本文给出：17 条现行结论、过期条目的位置、建议替换文字，以及如何区分 1.0.0 历史快照与仍需纠偏的现行文档。
>
> **边界**：本文是工作产物（GAP），只做读时纠偏索引；不新增裁决、不改变 CLAR-REG-001 的状态。行号以 2026-12-20 的 HEAD `0921b51` 为准。当前是否允许开发，以用户最新指示及 [PRE-DEV-001](PRE-DEV-001.md) 为准。
>
> **⚠️ 2026-12-23 重大覆盖（先读）**：用户已决策「移动端三端全部原生」，CLAR-001 由 Flutter 单代码库修订为三端原生（CLAR-018、ADR-013 v2），并同批确认 B4/B5/B6/B7/C2/C3（CLAR-019）。本文件下文（含 §2 的 CLAR-001/CLAR-015 现行结论、§4–§8 各「建议替换文字」中的 Flutter/Dart/Riverpod/go_router/Dio/Drift/flutter test 表述）**仅为 2026-12-17/20 的历史纠偏记录，不得再作为现行技术结论或回写模板**。当前口径见文末 **§10** 与 `SDD-002-app.md` 2.0.0、`TDD-002-app.md` 2.0.0、`CLAR-REG-001.md` 0.2.0。1.0.0 冻结快照中的 Flutter 原文不改字（历史），现行文档以 2.0.0 等升版为准。

## 1. 结论与依据

1. **17 条全部已确认（17/17）**：CLAR-REG-001 的 17 个条目「状态」列均为「已确认」；该文件 L12 的 1.0.0 changelog 写明「17 条全部已确认、已写回」，L39 写明「17 条 CLAR 全部按建议方案确认」。[FREEZE-001](FREEZE-001.md) L19 再次记录「CLAR-REG-001 的 17 条全部按上一轮建议确认」并冻结 1.0.0。
2. **确认日期为 2026-12-17**，确认方式为用户回复「继续」；之后没有对 17 条再开未决或改判。2026-12-20 的 [RF-RESOLUTIONS-001](RF-RESOLUTIONS-001.md) RF-02 也规定：**「以 CLAR-REG-001 的 17 条已确认为唯一现行结论」**；其它 1.0.0 历史快照不改字句，以 CLAR 注册表与最新 READINESS 后记为读时依据。
3. **「CLAR-xxx 未决」是确认前的旧字句，不是现行状态**。遇到它与本文件 §2 的现行结论冲突，按 §2 读。本文不创设新权威，只把已发生的确认规范化转写。
4. **不要反向引用 CLAR-REG-001 结论列的残留字句**：17 条中仍有多条结论文字保留「建议假设（待确认）」「待架构负责人确认」「待技术负责人确认」等确认前的措辞。判断是否已确认只看同表「状态」列 + changelog 1.0.0 + FREEZE-001，不能把旧措辞重新解释成未决。旧前缀逐条列在 §2 的表后。
5. **确认不等于相应执行缺口关闭**：App 工程仍未创建、DDL 仍未执行、EVD 仍缺、上线前名单仍待业务方给出；这些是执行前置，不是 CLAR 未决。本文不把「CLAR 已确认」当验收通过。

## 2. 17 条已确认现行结论（读这个版本）

> 以下逐条依据 [CLAR-REG-001](CLAR-REG-001.md) L19–L35 的「结论/假设」列与「状态=已确认」列，去掉确认前的旧措辞而成。若需引用，引用本节文字，不要复制原表的旧前缀。所有条目的确认日期均为 **2026-12-17**。

| CLAR | 现行结论（已确认） |
|---|---|
| CLAR-001 | **【2026-12-23 已修订，见 §10】** 历史结论（2026-12-17）：App 端采用 **Flutter 3.x 单代码库（iOS/Android）+ Dart + Riverpod + go_router + Dio**；独立 `shanliuxue-app` 工程尚未创建。现行结论：三端原生（iOS Swift+UIKit / Android Kotlin+Compose / HarmonyOS ArkTS+ArkUI Stage），ADR-013 v2。 |
| CLAR-002 | 按方案 A 将 App PRD V1.2 拆为 **REQ-APP-001..085、US-APP-001..085、BDD-002（SC-090..174）、TC-104..188**；编号已确认。 |
| CLAR-003 | 接受 `ADM-Mxx-yy` 与 `REQ-ADM-001..080` 的一对一分段映射（按 PRD 出现顺序）；源号永久保留为 `legacy_id`。 |
| CLAR-004 | 38 条无 BDD 的管理端 REQ 已全部补齐：**BDD-ADM-052..089 / SC-052..089 / TC-052..089**；优先级按 PRD §11。 |
| CLAR-005 | 以 Markdown 表为真源，把 BDD V1.1 的 51 条全部落为 feature（含原缺 14 条 P1）；加 38 条新增场景，**共 89 条 SC**。 |
| CLAR-006 | 以 **D-01–D-12 + 实际模板**为准；TDD V1.1 的工程章节失效，其业务语义/数据字典有效。旧 TDD 原文标废仍需 CR（文字清理），不改变结论。 |
| CLAR-007 | 95 张逻辑表逐表映射：**REUSE_TEMPLATE 3 + REUSE_TEMPLATE_EXTEND 7 + NEW_SLX 85**；保留 tenant_id 机制；见 `DATA-001-mapping.csv`。具体 EXTEND 扩列仍走 DDL 评审，不等于扩列已批。 |
| CLAR-008 | 按 D-08：`/api` 代理，业务控制器 `/shlx/<域>/<实体>`，`R<T>` / `TableDataInfo`；API-001 已落 server `/api` + paths `/shlx/...`。 |
| CLAR-009 | **成功 `code=200`**；管理端列表分页 `rows/total`；App 列表 `items/nextCursor/hasMore/total`。 |
| CLAR-010 | **`design-tokens.json` v2.0.0 为机读真源**；设计规范文本中的冲突值已被记录，不再作为取值依据。后续执行裁决见 [DESIGN-TOKEN-DECISION-001](../02-design/DESIGN-TOKEN-DECISION-001.md)。 |
| CLAR-011 | 复用模板 `sys_*`（10 张：含 `sys_user / sys_role / sys_menu / sys_role_menu / sys_dict_type / sys_dict_data / sys_config` 等）；其余 **85 张新建 `slx_*`**；`sys_file` → `slx_file` + 复用 `sys_oss`。 |
| CLAR-012 | core 判定规则：**全部 P0 场景 + 仅有一条场景的 P1 需求的首条场景**；结果：REQ 170 行 core=是、4 条 P1 多场景为否、NFR 20 行为否。 |
| CLAR-013 | 全体系共用一个 `spec_version`；满足 G1–G4 前不冻结、不宣称就绪。**已于 2026-12-17 按此规则以 1.0.0 冻结**。 |
| CLAR-014 | PRD 原文**全部 NFR 阈值（含【建议值】）纳入 1.0.0 基线**；测试不达标时走 CR 校准；未实测不得宣称达标。 |
| CLAR-015 | **【2026-12-23 已修订，见 §10】** 历史结论（2026-12-17）：App 验收采用 **Flutter 测试（flutter test / integration_test / golden）**。现行结论：iOS XCTest/XCUITest、Android JUnit5+MockK+Turbine+Compose UI Test、HarmonyOS Hypium/ohosTest，共用契约夹具与 mock/沙箱（TDD-002 2.0.0）；测试环境/账号仍待工程建立后补齐。 |
| CLAR-016 | 管理员名单、角色分配与审批人名单由**业务方上线前提供**，作为发布前置条件；不阻断文档冻结。 |
| CLAR-017 | 沿用 **TDD §5.2 原权限码文案**（`content:…` / `cert:…` 等），不擅自加 `shlx:` 前缀；API-001 的 `x-permission` 原样保留。 |

**结论列的旧前缀仍在 12 条中（不得据此当未决）**：CLAR-001、002、003、004、007、009、010、011、012、013、015、017 的结论列仍带「假设」「待确认」「待*确认」「暂按」等确认前措辞。它们只是没有逐格清理；状态列 17/17 已是「已确认」。如需清理登记表，只能改这些结论格的旧前缀，不得改 ID、状态、日期。

**CLAR-014 的「确认前不宣称达标」仍然适用**：阈值已经确认进基线，但没有任何实测证据，所以**不能**把阈值确认读成「达标」。同理，CLAR-016 已确认「谁在何时提供名单」，不等于名单已提供。

## 3. 读法：1.0.0 历史快照 vs 仍需读时纠偏

| 类别 | 识别方式 | 处理方式 |
|---|---|---|
| **A. 1.0.0 冻结快照** | frontmatter `spec_version: 1.0.0` + `status: 已冻结`（并见 FREEZE-001 的冻结范围）；含随附的 `API-002-app.yaml`、`DATA-001-mapping.csv` | 正文是确认前写下的历史快照。**不得直接改字**（FREEZE-001 L21：只能走 CR-REG-001）；**读时必须用 §2 覆盖旧句**。共 26 个文件（24 md + 2 非 md）。 |
| **B. 现行工作件/已批准契约** | `spec_version: 0.1.0` 的工作产物；`API-001.yaml` 1.1.0（CR-002 后）与 7 份 `API-001-FIELDS-*`（已批准，1.0.0） | 不是冻结快照，**应回写但本轮未改**；回写前同样以 §2 为准。共 18 个文件。它们身上的旧字句更应清理，不能拿「历史快照」当借口继续引用。 |
| **C. 历史卷** | `READINESS-001`（初评 6.0/20）、CLAR-REG-001 的 changelog 旧行、其它 changelog | 只作历史记录，**不作现行结论**；不用改字、也不可拿它当现在未决的证据。 |

**「读时纠偏」不是免改**：A 类因为冻结只能经 CR 回写，B 类由 owner 按各自版本流程改写；在这之前，凡引用旧句处一律按 §2 读。改变冻结原文的路径见 [FREEZE-001](FREEZE-001.md) L21 与 [CR-REG-001](CR-REG-001.md)；本文不代替 CR。

**重要时点提醒**：1.0.0 冻结之后另有 CR-002（API-001 1.1.0 字段级增补）、RF-01..19（2026-12-20）及 DESIGN-TOKEN-DECISION-001（2026-12-20）等变化；这些不在 17 条 CLAR 内。读旧文时还要看 [RF-RESOLUTIONS-001](RF-RESOLUTIONS-001.md) 与最新台账，不能把 1.0.0 快照当成所有细节的当前版本。

## 4. 重点文件逐项纠偏

以下「行」均指该文件 2026-12-20、HEAD `0921b51` 的行号；「过期（节录）」只摘录问题片段。每组第一行的链接可打开全文。

### 4.1 [API-001-README.md](../02-design/API-001-README.md)（A：1.0.0 冻结快照）

| 行 | 过期（节录） | 权威现行结论 | 建议修正文字 |
|---|---|---|---|
| L59 | 「关键假设（待确认）」 | 17 条已确认 | 「关键约定（CLAR 已确认）」 |
| L63 | 「成功 code 暂按 200（CLAR-009 未决；旧 TDD 为 0）」 | CLAR-009 已确认：成功 code=200 | 「成功 `code=200`（CLAR-009 已确认，2026-12-17；旧 TDD 的 0 不再采用）。」 |
| L64 | 「（CLAR-017 未决）」 | CLAR-017 已确认：沿用 TDD §5.2 原权限码，不擅自加 `shlx:` 前缀 | 「（CLAR-017 已确认：沿用 TDD §5.2 原权限码文案，不加 `shlx:` 前缀）。」 |
| L67 | 「HTTP 状态码/是否以 HTTP 200 承载业务错误的最终口径见 CLAR-009」 | **CLAR-009 只确认成功码与分页，没有确认 HTTP 状态码/业务错误承载**（见 §8） | 「成功码已由 CLAR-009 确认为 200；HTTP 状态码与是否以 HTTP 200 承载业务错误**未被 CLAR-009 确认**，仍待另行裁决。」 |
| L77 | 「CLAR-009 未决；本文暂按 D-08 的 `code=200` 与 `rows/total`。」 | CLAR-009 已确认 | 「✅ 已确认（CLAR-009）：成功 `code=200`；管理端分页 `rows/total`。」 |
| L78 | 「CLAR-017 未决；…未统一成 `shlx:` 或 `content:`」 | CLAR-017 已确认：继续用 TDD 原文案 | 「✅ 已确认（CLAR-017）：`x-permission` 原样用 TDD §5.2 文案（`content:…` / `cert:…` 等），不加 `shlx:` 前缀。」 |
| L79 | 「CLAR-007/011 未决；仅保留 TDD 已给枚举/语义。」 | CLAR-007/011 已确认 | 「✅ 已确认（CLAR-007/011）：95 表映射为 REUSE_TEMPLATE 3 + REUSE_TEMPLATE_EXTEND 7 + NEW_SLX 85；复用 `sys_*` / 新建 `slx_*` 已定，字段与枚举沿用 TDD §4 原语义。」 |

**同文件非 CLAR、但同样过时的读时提示**：该文标题 L14 仍写「（0.1.0 草稿）」、L16 仍写「未冻结」、L51–L70 还停在 1.0.0 的 schema 占位/假设；而 frontmatter 是 1.0.0 已冻结，且 API-001 已按 CR-002 升 1.1.0、282/282 operation 有字段级增补（[API-001-FIELDS-001](../02-design/API-001-FIELDS-001.md) 等、[API-001-FIELD-MAP.csv](../02-design/API-001-FIELD-MAP.csv)）。读现行契约用 `API-001.yaml` 1.1.0；本文的 CLAR 纠偏不把其余旧内容「确认」为现行。 

### 4.2 [SDD-002-app.md](../02-design/SDD-002-app.md)（A：1.0.0 冻结快照）

| 行 | 过期（节录） | 权威现行结论 | 建议修正文字 |
|---|---|---|---|
| L18 | 「技术栈为建议假设」「待用户确认」「在用户确认…前不得开始实现」 | CLAR-001 已确认 Flutter 3.x 单代码库 + Dart / Riverpod / go_router / Dio | 「**技术栈已按 CLAR-001 确认（2026-12-17）**：Flutter 单代码库（iOS/Android）+ Dart + Riverpod + go_router + Dio；ADR-013 已确认。App 工程尚未创建。」 |
| L33 | 「Token/组件；CLAR-010 未裁」 | CLAR-010 已确认：design-tokens.json v2.0.0 为机读真源 | 「Token/组件；CLAR-010 已确认（design-tokens.json v2.0.0 为机读真源）」 |
| L35 | 「CLAR-001/009/014/015/017 等未决项」 | 17 条已确认 | 「CLAR 等 17 条已确认（2026-12-17）；读时见 CLAR-REG-001 与 CLAR-CORRIGENDA-001」 |
| L38 | 「明确标注的假设（全部为「建议假设（待用户确认）」）」 | 17 条已确认 | 「### 1.2 已确认的架构选择（原假设，2026-12-17 已确认）」 |
| L46 | 「响应信封暂按 CLAR-009…（待确认）」 | CLAR-009 已确认成功码 200 与 App 游标结构 | 删「（待确认）」，改「按 CLAR-009 已确认：`{code,msg,data}`、成功 `code=200`、App 列表 `{items,nextCursor,hasMore,total}`」 |
| L47 | 「仍是 PRD【建议值】（CLAR-014），不作硬门槛」 | CLAR-014 已确认：含【建议值】的阈值纳入 1.0.0 基线 | 「已按 CLAR-014 纳入 1.0.0 基线阈值；未实测不得宣称达标。」 |
| L53 | 「1.3 未决与不得臆断的事项」 | 原未决清单已过期 | 「### 1.3 已确认与仍待执行的边界（原未决清单已过期）」 |
| L55 | 「CLAR-001（App 技术栈/仓库）**未关闭**；本 SDD 的建议版不是裁决。」 | CLAR-001 已确认；App 工程未建 | 「CLAR-001 已确认（2026-12-17）：Flutter 单代码库；`shanliuxue-app` 工程尚未创建。」 |
| L56 | 「CLAR-009、014、015、017 未决」 | 全部已确认 | 「CLAR-009/014/015/017 已确认，见 §2 与 CLAR-REG-001。」 |
| L57 | 「设计 Token 冲突 CLAR-010 未裁」 | CLAR-010 已确认 JSON 为真源 | 「CLAR-010 已确认：`design-tokens.json` v2.0.0 为机读真源；不得引用文本冲突值。」 |
| L61 | 「技术栈与 ADR-013（建议假设，待用户确认）」 | 已确认 | 「## 2. 技术栈与 ADR-013（已确认）」 |
| L83 | 「ADR-013：…（建议假设）」 | 已确认 | 「### 2.2 ADR-013：…（已确认）」 |
| L85 | 「状态：建议假设（待用户确认）——不是已定 ADR」 | 已确认 | 「**状态**：已确认（CLAR-001，2026-12-17）。」 |
| L86 | 「CLAR-001 未决。需要先给出可评审的推荐，不自行冻结。」 | CLAR-001 已确认 | 「…CLAR-001 已确认（2026-12-17）；ADR-013 已定。」 |
| L99 | 「**建议假设，待确认**」 | 已确认 | 「**已确认（CLAR-001）**」 |
| L102 | 「CLAR-010 裁决前不得将冲突值写死」「NFR-APP-001 的（未确认）阈值」 | CLAR-010 已确认真源；CLAR-014 已确认阈值 | 「CLAR-010 已确认：按 `design-tokens.json` 为准，不引用文本冲突值；NFR-APP-001 的 1.0.0 基线阈值（CLAR-014）。」 |
| L103 | 「**确认前不实现。**」 | CLAR-001 已确认；是否开工按最新用户指示 | 「CLAR-001 已确认（2026-12-17）；是否开工按最新用户/治理指示（2026-12-20 起暂停开发）。」 |
| L127 | 「CLAR-010 裁决前不得引用规范文本冲突值」 | CLAR-010 已确认 | 「CLAR-010 已确认：JSON 为真源，不引用规范文本冲突值。」 |
| L134 | 「两者响应都待 CLAR-009；App 列表为游标（待确认）」 | CLAR-009 已确认 | 「响应信封按 CLAR-009 已确认（成功 `code=200`）；App 列表 `{items,nextCursor,hasMore,total}`。」 |
| L274 | 「NFR-APP-001 建议值待确认」 | CLAR-014 已确认阈值入 1.0.0 基线 | 「NFR-APP-001 阈值已按 CLAR-014 纳入 1.0.0 基线（未实测前不得宣称达标）」 |
| L344 | 「均为建议值（CLAR-014），不得当硬门槛」 | CLAR-014 已确认阈值入 1.0.0 基线 | 「已按 CLAR-014 纳入 1.0.0 基线阈值；按代表机型实测，未测不得宣称达标。」 |
| L357 | 「不得以「2s」为已确认门槛」 | CLAR-014 已确认 2s 阈值 | 「2s 已按 CLAR-014 纳入 1.0.0 基线，应在代表机型实测；未实测不得宣称达标。」 |
| L373 | 「CLAR-015 仍未决」 | CLAR-015 已确认 Flutter 测试方式；工程/环境未建 | 「CLAR-015 已确认；App 工程/CI/测试环境仍不存在，属执行前置。」 |
| L376 | 「## 13. 未决与下一步（需主线写回，不在本文件改 CLAR-REG）」 | CLAR 已确认 | 「## 13. 后续待办（CLAR 已于 2026-12-17 确认；执行前置仍待办）」 |
| L380–383 | 四行仍写 CLAR-001/009/014/015 未定、待确认、未决 | 均已确认 | 改名「已确认 CLAR 与执行待办」：CLAR-001=Flutter 单代码库已确认、待建工程；CLAR-009=成功码 200 + App 游标页已确认；CLAR-014=阈值已纳入 1.0.0 基线；CLAR-015=Flutter 测试方式已确认、建工程后补环境/账号。 |
| L396 | 「**ADR-013** … **建议假设（待用户确认）**」 | CLAR-001 已确认 | 「**已确认（CLAR-001，2026-12-17）**」 |
| L398 | 「> 确认 ADR-013 之前，任何 App 代码实现、依赖安装或自动验收均不应开始。」 | ADR-013 已确认；开发状态另见 2026-12-20 用户指示 | 「ADR-013 已确认（2026-12-17）；是否开工按最新用户/治理指示（2026-12-20 起暂停开发），并满足其它前置。」 |

### 4.3 [DATA-001.md](../02-design/DATA-001.md)（A：1.0.0 冻结快照）

| 行 | 过期（节录） | 权威现行结论 | 建议修正文字 |
|---|---|---|---|
| L25 | 「本稿的映射和扩列均为评审用提案，不是已确认决策」「CLAR-007/011/017 仍为未决」 | CLAR-007/011/017 已确认；7 张 EXTEND 的逐列扩列仍是 DDL 评审 | 「CLAR-007/011/017 已于 2026-12-17 确认（映射/重名/权限码前缀）。**7 张 EXTEND 的逐列扩列仍按 DDL 评审（未批）**，不属于 CLAR 未决；评审前不得建表。」 |
| L26 | 「未关闭上述澄清前，不得据此开始实现或宣称 GAP-001-08 已关闭」 | CLAR 已确认；GAP-001-08 仍需 DDL 执行/验收证据 | 「上述 CLAR 已确认（2026-12-17）；GAP-001-08 仍需按 DDL 执行与验收证据关闭，不因 CLAR 确认而自动关闭。」 |
| L59 | 「## 4. 系统表复用与重名处置（提案，待评审）」 | CLAR-011 已确认；EXTEND 扩列未批 | 「## 4. 系统表复用与重名处置（CLAR-011 已确认；EXTEND 列仍待 DDL 评审）」 |
| L66 | 「权限码前缀 CLAR-017 未决，选定前不得生成两套 `sys_menu.perms` 种子。」 | CLAR-017 已确认：TDD 原文案，无 `shlx:` 前缀 | 「权限码前缀已按 CLAR-017 确认：沿用 TDD §5.2 原文案，不加 `shlx:` 前缀；`sys_menu.perms` 只按这一套文案生成，不得两套并存。」 |
| L143 | 「评审并关闭 CLAR-007/011…CLAR-017…」 | 以上均已于 2026-12-17 确认 | 「按已确认的 CLAR-007/011/017 推进 CR 与 DDL 评审（确认 7 张 EXTEND 扩列等），不再等 CLAR 关闭。」 |
| L163 | 「`sys_menu.perms`（CLAR-017 定稿后）」 | CLAR-017 已确认 | 「`sys_menu.perms`（按 CLAR-017 已确认的 TDD §5.2 原文案，不加 `shlx:`）」 |
| L174 | 「`sys_menu.perms`（CLAR-017 定稿后）」 | CLAR-017 已确认 | 「`sys_menu.perms`（按 CLAR-017 已确认的 TDD §5.2 原文案）」 |
| L206 | 「CLAR-007 / CLAR-011 … 仍「未决」；本稿是提案…不得在评审前建表」 | CLAR-007/011 已确认；EXTEND 列仍待评审（PRE-02） | 「CLAR-007/011 已确认（3+7+85 映射、tenant_id 与复用口径已定）；7 张 EXTEND 的逐列扩列仍按 DDL 评审（非 CLAR 未决）；评审前不得建表。」 |
| L207 | 「CLAR-017 权限码前缀 … 仍「未决」；…决定后才能生成权限种子」 | CLAR-017 已确认 | 「CLAR-017 已确认：沿用 TDD §5.2 原权限码文案、不加 `shlx:` 前缀；按此生成 `sys_menu.perms` 种子。」 |

**读 DATA-001 时的另一个坑**：L81 仍说 7 张 EXTEND 的新增列/扩列「属于待评审设计」——**这句仍有效**。CLAR-007/011 确认的是映射类型与重名处置，不是每一列都已批；别把 CLAR 已确认当成 EXTEND 列已批准。L213 的 tenant_id 唯一键前缀、L209 的 data_scope 方案等也仍是 PRE-02 的 DDL 待评审。

### 4.4 [DATA-001-README.md](../02-design/DATA-001-README.md) 与 [SDD-001.md](../02-design/SDD-001.md)（A：1.0.0 冻结快照）

**DATA-001-README.md**

| 行 | 过期（节录） | 权威现行结论 | 建议修正文字 |
|---|---|---|---|
| L54 | 「CLAR-007/011/017 仍为“未决”，未当成已确认。」 | 17 条已确认 | 「- [ ] 已读 DATA-001 §8 的 Q-01–Q08；CLAR-007/011/017 已于 2026-12-17 确认（见 CLAR-CORRIGENDA-001）；Q-01/Q-02 的未决字句失效，DDL/EXTEND 扩列仍按 DATA-001 §7 与 DATA-001-DDL-002 §7 待评审。」 |

**SDD-001.md**

| 行 | 过期（节录） | 权威现行结论 | 建议修正文字 |
|---|---|---|---|
| L19 | 「…走 CR（CLAR-006）」 | CLAR-006 已确认 | 「CLAR-006 已确认（2026-12-17）：D-01–D-12 + 实际模板为准；TDD V1.1 工程章节失效，业务语义/数据字典有效。旧 TDD 原文标废仍需 CR（文本清理）。」 |
| L21 | 「App 端架构暂无（CLAR-001）」 | CLAR-001 已确认；App 架构见 SDD-002 | 「App 端架构见 SDD-002 / ADR-013（CLAR-001 已确认，2026-12-17）；本文覆盖管理端 + 跨端共享领域。」 |
| L48 | 「具体 147 行接口路径仍需重建契约…（CLAR-008/009）」 | CLAR-008/009 已确认；API-001 已重建 282 ops / 208 paths | 「管理端页面经 `/api` 代理；API-001 已重建 282 ops / 208 paths，采用 `/api` + `/shlx/...` + `R<T>` / `TableDataInfo`（CLAR-008/009 已确认，2026-12-17）。」 |
| L68 | 「**权限码格式未统一**（新增 CLAR-017）…冻结前必须选定一种…不得两套并存。」 | CLAR-017 已确认：沿用 TDD §5.2 原文案 | 「**权限码按 CLAR-017 已确认**：沿用 TDD §5.2 原权限码文案（`content:...` / `cert:...` 等），不加 `shlx:` 前缀；按此一套映射 `sys_menu.perms`，不并存。」 |
| L84 | 「TDD 的 95 张逻辑表必须逐表映射（**未完成**；见 DATA-001、CLAR-007/011）」 | CLAR-007/011 已确认 95 表映射 | 「D-04/D-10：保留 tenant_id、系统表 `sys_*`、业务表 `slx_*`；**95 张逻辑表映射已按 CLAR-007/011 确认**（3+7+85，见 DATA-001-mapping.csv）；DDL 尚未执行。」 |
| L122 | 「CLAR-001｜App 技术栈/仓库未定」 | CLAR-001 已确认 | 「CLAR-001 已确认：Flutter 单代码库（iOS/Android）；App 工程尚未创建」 |
| L123 | 「CLAR-007 / 011｜95 逻辑表…未定」 | 已确认 | 「CLAR-007/011 已确认：95 表映射 3+7+85；tenant_id 机制、sys_* 重名处置已定」 |
| L124 | 「CLAR-008 / 009｜…成功码/分页结构与 error 体未定」 | CLAR-008/009 已确认成功码/分页；error 体未被 CLAR-009 确认 | 「CLAR-008/009 已确认：`/api` + `/shlx/...` + `R<T>` / `TableDataInfo`；成功码 200；管理端 `rows/total`、App 游标页。**HTTP 状态码/error 体仍另待确认**。」 |
| L125 | 「CLAR-017｜权限码前缀格式…未定」 | CLAR-017 已确认 | 「CLAR-017 已确认：沿用 TDD §5.2 原权限码，不加 `shlx:` 前缀」 |

## 5. 其它 1.0.0 冻结快照中的过期条目

以下同属 A 类，**不直接改**，按 §2 读时纠偏。逐条给建议修正文字（通常可在将来的批量 CR 中采用）。

| 位置（文件:行） | 过期（节录） | 建议修正文字（内含现行结论） |
|---|---|---|
| [CONST-001.md](../00-governance/CONST-001.md):52 | 「Token 冲突待 CLAR-010 裁决前不得作为冻结依据」 | 「CLAR-010 已确认 `design-tokens.json` v2.0.0 为机读 Token 真源（2026-12-17）。」 |
| CONST-001.md:89 | 「未决：App 技术栈（CLAR-001）…Token 冲突（CLAR-010）…」 | 「已确认（2026-12-17）：CLAR-001 App 技术栈、CLAR-002 App REQ 编号、CLAR-010 Token、CLAR-014 NFR 阈值（含建议值）纳入 1.0.0 基线。」 |
| [ROADMAP-001.md](../00-governance/ROADMAP-001.md):42 | 「App 端：需要 CLAR-001（技术栈/工程）先定」 | 「App 端：CLAR-001 已确认 Flutter 技术栈（2026-12-17）；App 工程尚未创建，先建工程。」 |
| [RISK-001.md](../00-governance/RISK-001.md):24 | 「先定 CLAR-001」 | 「CLAR-001 已确认；风险缓解转为『创建 App 工程并做最小冒烟』。风险仍开放。」 |
| RISK-001.md:25 | 「明确 JSON 为机读唯一来源（CLAR-010）」 | 「CLAR-010 已确认 JSON v2.0.0 为机读唯一来源；继续生成 token 对照 CI。风险仍开放。」 |
| [ASSETS-001.md](../00-governance/ASSETS-001.md):19 | 「Token 值以 CLAR-010 最终裁决为准」 | 「Token 值以 CLAR-010 已确认的 `design-tokens.json` v2.0.0 为准」 |
| ASSETS-001.md:23 | 「（与 JSON 冲突时参见 CLAR-010）」 | 「（CLAR-010 已确认：与 JSON 冲突时以 JSON 为准）」 |
| [PRD-001-app.md](../01-requirements/PRD-001-app.md):78 | 「建议值…仍需确认（CLAR-014）；未确认前不得当作硬门槛」 | 「原【建议值】已按 CLAR-014 纳入 1.0.0 基线（含 iOS 13+ / Android 8+、首屏 2s 等）；未实测前不得宣称达标。」 |
| PRD-001-app.md:189 | 「App 实现技术栈/仓库：CLAR-001 本轮采用推荐假设…需用户确认」 | 「App 实现技术栈已按 CLAR-001 确认：Flutter 单代码库（iOS/Android）+ Dart + Riverpod + go_router + Dio；App 工程尚未创建。」 |
| PRD-001-app.md:190 | 「验收方式（CLAR-015）、设计稿缺口（§13）未完全关闭」 | 「验收方式已按 CLAR-015 确认（Flutter 测试）；设计稿缺口（§13）仍待补。」 |
| [PRD-002-admin.md](../01-requirements/PRD-002-admin.md):213 | 「权限码前缀 CLAR-017 仍未确认」 | 「权限码按 CLAR-017 已确认：沿用 TDD §5.2 原文案（不加 `shlx:` 前缀）。」 |
| PRD-002-admin.md:219 | 「成功码与分页（CLAR-009）与 95 表映射（CLAR-007/011）为假设待确认」 | 「CLAR-006/008/009/007/011 已于 2026-12-17 确认（D-01–D-12 优先、D-08 前缀/响应、成功码 200 与分页、95 表映射）。」 |
| PRD-002-admin.md:220 | 「【判】6 条 /【建议值】3 条…待产品确认（CLAR-014）；已写为假设」 | 「已按 CLAR-014 将原文全部 NFR 阈值（含【建议值】）纳入 1.0.0 基线；未实测不得宣称达标。」 |
| PRD-002-admin.md:221 | 「是否全部进 1.0.0 待确认（CLAR-004）」 | 「已按 CLAR-004 确认：新增 BDD/SC/TC-052..089 全部进 1.0.0。」 |
| [US-001-admin.md](../01-requirements/US-001-admin.md):214 | 「App…尚无 REQ 级编号与用户故事；待 CLAR-001/002 关闭后另立 US-APP-*」 | 「App 已按 CLAR-002 拆出 REQ-APP-001..085 / US-APP-001..085（US-003）；CLAR-001 已确认 Flutter；本文不覆盖 App。」 |
| [US-003-app.md](../01-requirements/US-003-app.md):16 | 「App 端尚未有工程（CLAR-001）」 | 「App 工程尚未建立；技术栈已按 CLAR-001 确认（Flutter 单代码库）。」 |
| US-003-app.md:109 | 「依赖：App 工程（CLAR-001）…」 | 「依赖：App 工程（CLAR-001 已确认技术栈，工程待建）、API-002/DATA-002、对应管理端已发布数据接口与数据集。」 |
| [TDD-001.md](../03-quality/TDD-001.md):105 | 「阈值中仍有【建议值】待确认（CLAR-014）」 | 「原【建议值】已按 CLAR-014 纳入 1.0.0 基线；仍未实测；测试环境/CI/数据仍缺。」 |
| [TDD-002-app.md](../03-quality/TDD-002-app.md):16 | 「草稿；App 工程尚未建立（CLAR-001）」 | 「1.0.0 已冻结；App 工程尚未建立；技术栈已按 CLAR-001 确认。」 |
| TDD-002-app.md:53 | 「iOS 13+ / Android 8+（建议值，待确认）」 | 「iOS 13+ / Android 8+（已按 CLAR-014 纳入 1.0.0 基线阈值）」 |
| TDD-002-app.md:59 | 「（CLAR-001/015）；本设计为草稿，未评审」 | 「CLAR-001/015 已确认；工程/环境尚缺（执行前置）；本设计随 1.0.0 冻结。」 |
| [TC-003-app.md](../03-quality/TC-003-app.md):16 | 「缺 App 工程/环境（CLAR-001/015）」 | 「CLAR-001/015 已确认；缺 App 工程/环境（执行前置）。」 |
| [TC-004-app-nfr.md](../03-quality/TC-004-app-nfr.md):21,29,37,45,53,61（6 处） | 「前置条件：App 工程、测试环境与隔离数据可用（CLAR-001/015）」 | 「前置条件：App 工程、测试环境与隔离数据可用（CLAR-001/015 已确认；工程尚未建立）。」 |
| [TC-002-nfr.md](../03-quality/TC-002-nfr.md):21,30,39,48,57,66,75,84,93,102,111,120,129,138（14 处） | 「…可测阈值（CLAR-014 确认后冻结）」 | 「…可测阈值（CLAR-014 已确认；阈值已纳入 1.0.0 基线）。」 |
| [SUBMIT-001.md](../04-delivery/SUBMIT-001.md):24 | 「（CLAR-003 确认前）」 | 「（CLAR-003 已确认：legacy 别名可与 `REQ-ADM-###` 并存；不得只写 legacy 而不写规范号。）」 |
| [OPS-001.md](../04-delivery/OPS-001.md):16 | 「阈值中若标【建议值】需确认（CLAR-014）」 | 「阈值已按 CLAR-014 纳入 1.0.0 基线；尚未实测。」 |
| OPS-001.md:73 | 「需要实现前：确认阈值（CLAR-014）…」 | 「阈值已按 CLAR-014 确认；仍待指定指标口径责任人与值班责任人（未定前不得编造值班表）。」 |
| [UI-001.md](../02-design/UI-001.md):22 | 「候选机读真源…当前存在冲突（CLAR-010），冻结前以设计负责人裁决为准」 | 「`design-tokens.json` v2.0.0 已按 CLAR-010 确认为机读真源；冲突文本以 JSON 为准；规范文本按 DESIGN-TOKEN-DECISION-001 §5.3 经 CR 回写。」 |
| UI-001.md:46 | 「在裁决前不得把文本规范中的冲突值生成到新代码」 | 「CLAR-010 已确认：不得使用文本冲突值；以 JSON 为唯一取值（见 DESIGN-TOKEN-DECISION-001）。」 |
| UI-001.md:81 | 「Token 冲突（CLAR-010）…App 技术栈（CLAR-001）影响 UI 落地」 | 「CLAR-010/001 已确认（JSON 真源、Flutter 技术栈）；设计稿缺页仍见 GAP-001-19。」 |
| [PDD-001.md](../02-design/PDD-001.md):79 | 「App 端没有 REQ/SC 编号，所以 App 页面不能链接到验收场景（CLAR-002）」 | 「App 端已有 REQ-APP-001..085 / SC-090..174（CLAR-002 已确认），页面可回链验收场景。」 |
| PDD-001.md:80 | 「需要以 UI-001 & design-tokens.json 为准，并先裁决 CLAR-010」 | 「以 UI-001 与 `design-tokens.json` v2.0.0 为准；CLAR-010 已确认 JSON 为真源。」 |
| [DATA-002-app.md](../02-design/DATA-002-app.md):17 | 「状态：草稿，未冻结」「95 张逻辑表尚未映射…（CLAR-007/011）」 | 「已随 1.0.0 冻结（`schema_version 0.1.0` 是逻辑契约候选版本，不是文档冻结状态）；95 表映射已按 CLAR-007/011 确认（见 DATA-001）；未落库、本文件不提供可执行 DDL。」 |
| DATA-002-app.md:19 | 「App 技术栈为「建议假设（待用户确认）」（ADR-013 / CLAR-001）」 | 「App 技术栈已按 CLAR-001 确认：Flutter 单代码库（iOS/Android）。」 |
| DATA-002-app.md:39 | 「服务端物理 schema｜未定…｜依赖 CLAR-007/011」 | 「服务端物理 schema 见 DATA-001 的 1.0.0 映射（CLAR-007/011 已确认）；DDL 尚未执行。」 |
| DATA-002-app.md:230 | 「…待 CLAR-007 映射」 | 「…映射见 DATA-001（CLAR-007 已确认）…」 |
| DATA-002-app.md:267 | 「物理 `slx_*` 映射（CLAR-007/011）仍是 DATA-001 的阻断。」 | 「物理 `slx_*` 映射已按 CLAR-007/011 确认；DDL 尚未执行，不能当已落库 schema。」 |
| DATA-002-app.md:271 | 「CLAR-001（App 技术栈）未关闭，故本地存储选型（Drift 等）也是建议」 | 「CLAR-001 已确认 Flutter 技术栈；本地存储选型（Drift 等）仍待依赖评审（非 CLAR 未决）。」 |
| [APP-TECH-README.md](../02-design/APP-TECH-README.md):16 | 「状态：草稿 / 未冻结 / 未实现。技术栈与仓库为建议假设（待用户确认）…」 | 「1.0.0 已冻结；技术栈/仓库已按 CLAR-001 确认；未实现。」 |
| APP-TECH-README.md:40 | 「## 4. 关键假设与缺口（必须先确认）」 | 「## 4. 已确认的 CLAR 与缺口」 |
| APP-TECH-README.md:42 | 「**CLAR-001 未关闭**…均为建议假设…不得开始实现」 | 「**CLAR-001 已确认**（2026-12-17）：Flutter 单代码库、Riverpod/go_router/Dio、`shanliuxue-app`、`/api/app/*` 与消费端 Bearer 会话（ADR-013）；App 工程尚未创建。」 |
| APP-TECH-README.md:43 | 「**CLAR-009 未决**：API 暂按成功 `code=200`…」 | 「**CLAR-009 已确认**：成功 `code=200`、`R<T>` 信封 + App 游标页 `{items,nextCursor,hasMore,total}`。共享领域对齐仍按其它缺口处理。」 |
| APP-TECH-README.md:46 | 「…CLAR-001 的假设登记…由主线另行写回」 | 「…CLAR-001 已于 2026-12-17 确认并写回 CLAR-REG-001…」 |
| APP-TECH-README.md:52 | 「主线写回 CLAR-001 假设、CLAR-009 裁决…」 | 「CLAR-001/009 已确认（2026-12-17）；余下把 API-INDEX 主映射填入 MATRIX.api_id 等执行项。」 |
| APP-TECH-README.md:53 | 「补 DATA-001 缺表/物理映射（CLAR-007/011）…」 | 「CLAR-007/011 已确认映射；仍待补 App 缺表（APP-DATA-GAP）与 DDL 执行、评审 API-002 与 API-001 的共享领域一致性。」 |

## 6. 非 md 合同/CSV 中的过期 CLAR 字句

> 这些文件也是读时纠偏对象：`API-002-app.yaml` 与 `DATA-001-mapping.csv` 属 1.0.0 冻结材料；`API-001.yaml`（1.1.0，CR-002 后）与 7 份 `API-001-FIELDS-*`（已批准）属于现行契约的残留，更应按本表回写。

### 6.1 [API-001.yaml](../02-design/API-001.yaml)（1.1.0 现行；仍留旧句）

| 行 | 过期（节录） | 建议修正文字 |
|---|---|---|
| L82、L103、L8595、L8623、L8630 | 「成功 code 暂定 200」「暂按 200」「成功占位为 200」（部分同行已经写「CLAR-009 已确认」） | 统一为「成功 `code=200`（CLAR-009 已确认，2026-12-17）」；删「暂定/暂按/占位」暗示。 |
| L8719 | 「成功码 200 为 CLAR-009 假设，待确认」 | 「成功码 200 已由 CLAR-009 确认（2026-12-17）」。 |
| L90、L8607、L8674 | 把「HTTP 状态码 / 是否以 HTTP 200 承载业务错误」也归 CLAR-009／说「一致后补全」 | 「成功码按 CLAR-009 已确认为 200；HTTP 状态码与业务错误承载方式**未被 CLAR-009 确认**，另行裁决后才可补。」 |

### 6.2 [API-002-app.yaml](../02-design/API-002-app.yaml)（1.0.0 冻结）

| 行 | 过期（节录） | 建议修正文字 |
|---|---|---|
| L11 | 「技术栈（Flutter 等）仅是 SDD-002 / ADR-013 的建议假设（待用户确认，CLAR-001）」 | 「技术栈按 CLAR-001 已确认：Flutter 单代码库（iOS/Android）；ADR-013 已确认。」 |
| L30 | 「x-adr: ADR-013（建议假设，待用户确认）」 | 「x-adr: ADR-013（已确认，CLAR-001，2026-12-17）」 |
| L10052、L10074、L10139、L10154 | 「HTTP 状态与业务码的映射待 CLAR-009」「HTTP 4xx/5xx 或 200+业务码，待 CLAR-009」「需 CLAR-009 统一」「两者都受 CLAR-009 约束；App 暂按…」 | 「CLAR-009 已确认成功码 200 与 App 列表游标页；**HTTP 状态/错误承载未被 CLAR-009 确认**，另行裁决；成功响应按已确认的信封与列表现行口径。」 |
| L10071、L10156 | 「x-access 是访问语义（候选），不是已确认的权限码体系（CLAR-017 未决）」「管理端权限码前缀待 CLAR-017」 | 「CLAR-017 已确认的是管理端权限码沿用 TDD §5.2 原文案（不加 `shlx:`）；x-access 仍是 App 访问语义标签，不是管理端权限码体系。」 |
| L10160 | 「CLAR-009 未决：本文件暂按成功 `code=200`…」 | 「CLAR-009 已确认：成功 `code=200`、`R<T>`、App 列表 `{items,nextCursor,hasMore,total}`。」 |

**同文件非 CLAR 的旧句（读时注意）**：L13 还把 API-001 说成「现为 `paths: {}` 骨架，GAP-001-06 未关闭」、L10159 同样说「API-001 仍为 paths:{} 骨架」；API-001 早已有 282 ops / 208 paths。以及 L5/L12 的「草稿，未冻结」与 `x-status: 已冻结` 自相矛盾。建议随下一次 CR 改为现行 1.1.0 / API-001 事实，或至少读时忽略。

### 6.3 [DATA-001-mapping.csv](../02-design/DATA-001-mapping.csv)

| 行 | 过期（节录） | 建议修正文字 |
|---|---|---|
| L5（`sys_role_permission` 行） | 「权限码前缀 CLAR-017 未决。」 | 「CLAR-017 已确认：沿用 TDD §5.2 原权限码文案（`content:…` / `cert:…` 等），不加 `shlx:` 前缀。」 |

### 6.4 API-001-FIELDS-*（已批准；残留「暂按」）

| 位置 | 过期（节录） | 建议修正文字 |
|---|---|---|
| [FIELDS-001](../02-design/API-001-FIELDS-001.md):144 | 「HTTP 200 承载业务错误的口径以 API-001/CLAR-009 的确认结果为准」 | 「CLAR-009 只确认成功码 200 与分页；HTTP 200 承载业务错误的口径**未被 CLAR-009 确认**，仍待另行确认。」 |
| [FIELDS-003](../02-design/API-001-FIELDS-003.md):20 | 「成功 `code` 仍按 CLAR-009 暂定 200」 | 「成功 `code=200`（CLAR-009 已确认）」 |
| [FIELDS-004](../02-design/API-001-FIELDS-004.md):20 | 「成功 `code` 暂按 200（CLAR-009 已确认）」 | 「成功 `code=200`（CLAR-009 已确认）」 |
| [FIELDS-005](../02-design/API-001-FIELDS-005.md):21 | 「成功 `code` 暂按 API-001 的 200（CLAR-009 已确认）」 | 「成功 `code=200`（CLAR-009 已确认）」 |
| [FIELDS-006](../02-design/API-001-FIELDS-006.md):23 | 「成功 `code` 暂按 API-001 的 200（CLAR-009 已确认）」 | 「成功 `code=200`（CLAR-009 已确认）」 |
| [FIELDS-007](../02-design/API-001-FIELDS-007.md):20 | 「成功按 API-001 暂为 200，CLAR-009 已确认」 | 「成功 `code=200`（CLAR-009 已确认）」 |
| [FIELDS-008](../02-design/API-001-FIELDS-008.md):21 | 「成功 `code` 暂按 200（CLAR-009 已确认）」 | 「成功 `code=200`（CLAR-009 已确认）」 |
| FIELDS-008:838 | 「HTTP 200 承载业务错误与成功码 200 的口径以 CLAR-009 为准」 | 「成功码按 CLAR-009 已确认为 200；HTTP 200 承载业务错误**未被 CLAR-009 确认**。」 |

（FIELDS-002 无 CLAR 残留，未列。）

## 7. 0.1.0 现行工作件中应回写的旧句（B 类，未冻结）

这些不是「1.0.0 历史快照」，是本轮仍可修改的工作文书；本任务按「只创建新文件」约束**没有改它们**，建议 owner 后续按各自版本流程 PATCH/回写。

| 位置 | 过期（节录） | 权威现行结论 | 建议修正文字 |
|---|---|---|---|
| [docs/README.md](../README.md):16 | 「17 条澄清（假设/未决）」 | 17/17 已确认 | 「17 条澄清（已确认，2026-12-17）」 |
| docs/README.md:109 | 「当前无冻结基线：权威顺序只在发现冲突时……」 | 1.0.0 已冻结 | 「文档基线 1.0.0 已冻结（2026-12-17）：权威顺序用于发现冲突时定位该改哪份文档；冲突仍须停止并回 CLAR-REG-001。」 |
| docs/README.md:113 | 「…均未视为已确认」 | 17 条已确认 | 「上述假设已于 2026-12-17 确认（CLAR-REG-001 / FREEZE-001）；旧句按 CLAR-CORRIGENDA-001 读时纠偏。」 |
| [PROFILE-001.md](../00-governance/PROFILE-001.md):22 | 「App 端技术栈与工程尚未建立（见 CLAR-001）」 | 技术栈已确认；工程未建 | 「App 技术栈已按 CLAR-001 确认（Flutter）；App 工程尚未建立。」 |
| PROFILE-001.md:23 | 「App 实现技术栈待定（CLAR-001）」 | 已确认 | 「App 技术栈已确认（CLAR-001）：Flutter 单代码库（iOS/Android）。」 |
| PROFILE-001.md:27 | 「假设：…CLAR-013…CLAR-003」 | 已确认为现行制度 | 「已确认（CLAR-013/003）：单项目单 `spec_version`；`ADM-Mxx-yy` ↔ `REQ-ADM-###` 映射、`legacy_id` 保留。」 |
| PROFILE-001.md:35 | 「## 未知与待确认（必须由 CLAR-REG-001 跟踪）」 | 已确认 | 「## 原待确认事项（2026-12-17 已确认）及其执行待办」 |
| PROFILE-001.md:37–39 | 「App 技术栈、工程仓库与验收方式：CLAR-001、CLAR-002」「…：CLAR-003～CLAR-009」「…：CLAR-010～CLAR-014」 | 17 条已确认 | 改「已确认（2026-12-17）：CLAR-001..017（详见 CLAR-REG-001 / CLAR-CORRIGENDA-001）」；未决只剩执行待办。 |
| [GAP-001.md](../00-governance/GAP-001.md):30 | 「先产品/技术定 App 栈（CLAR-001）并起 App 工程」 | CLAR-001 已确认 | 「CLAR-001 已确认 Flutter（2026-12-17）；仍需起 App 工程并做最小冒烟；该项仍为执行缺口。」 |
| GAP-001.md:31 | 「部分（假设待裁）」 | CLAR-010 已确认（JSON 为真源） | 「部分（CLAR-010 已确认；文本规范回写与设计稿缺页仍待处理）」 |
| GAP-001.md:33 | 「未闭（CLAR-014/016）」 | 17 条已确认；相关执行项未闭 | 「CLAR-014/016 已确认；未闭的是阈值实测证据与上线前业务名单（执行/上线前置）。」 |
| [PACKAGE-001.md](../00-governance/PACKAGE-001.md):21 | 「17 条（已确认 2、假设 13、未决 2）」 | 17/17 已确认 | 「17 条全部已确认（2026-12-17）」 |
| PACKAGE-001.md:31–32 | 「Token 冲突=假设」「Flutter 假设 ADR-013」 | 已确认 | 「Token 真源及 ADR-013 已按 CLAR-010/001 确认」 |
| [SELFCHECK-001.md](../00-governance/SELFCHECK-001.md):53 | 「仍有 CLAR-014…CLAR-016…未决，13 条假设待用户确认。」 | 17/17 已确认 | 「17 条 CLAR 已于 2026-12-17 确认；CLAR-016 的业务名单仍是上线前前置（非未决）。」 |
| [READINESS-002.md](../00-governance/READINESS-002.md):20、27、77 | 「一切仍是 0.1.0 草稿，未冻结」「无用户冻结（全部 status=草稿）」「未冻结…CLAR-014…CLAR-016 仍未决」 | 1.0.0 已冻结；17 条已确认 | 以 L16/L18 的 12-17 后记为准：「文档 1.0.0 已冻结（2026-12-17），17 条 CLAR 已确认；仍未就绪的是实现/EVD/CI」。整篇 12-17 快照的其它行按 PRE-10 处理。 |
| READINESS-002.md:81 | 「5 个 x-extension、成功码/权限前缀假设待确认」 | CLAR-009/017 已确认；RF-19 纳入 5 个 x-extension | 「成功码 200 与权限码前缀已按 CLAR-009/017 确认；5 个 x-extension 已由 RF-19 纳入正式范围（2026-12-20）。」 |
| READINESS-002.md:86–87 | 「确认哪些假设成立…」「在此之前不得当作已冻结」 | 已确认并冻结 | 「CLAR 17 条已确认（2026-12-17）、1.0.0 已冻结（FREEZE-001）；继续做的是实现/证据/前置。」 |
| [DIFF-001.md](../03-quality/DIFF-001.md):35 | 「CLAR-017 未决；…x-permission 原样用旧前缀」 | CLAR-017 已确认：沿用原文案 | 「CLAR-017 已确认（沿用 TDD §5.2 原文案，不加 `shlx:`）；仍开放的是 permission 35 项未落 `sys_menu/sys_role_menu` 与负向用例。」 |
| DIFF-001.md:39 | 「CLAR-015 确认；建 App 测试工程与种子」 | CLAR-015 已确认 | 「CLAR-015 已确认（Flutter 测试方式）；仍待建 App 测试工程与种子（开放）。」 |
| DIFF-001.md:41 | 「CLAR-010 假设 JSON 为真源…」 | CLAR-010 已确认 | 「CLAR-010 已确认 JSON 为真源；设计稿缺页仍开放。」 |
| DIFF-001.md:47 | 「CLAR-014/016 未决；13 条假设待确认；全部 status=草稿」 | 17/17 已确认 + 1.0.0 已冻结 | 「已由 CLAR-REG-001 1.0.0 + FREEZE-001 关闭；CLAR-016 名单仍为上线前业务前置。建议把该差异项标为已关闭。」 |
| [DATA-001-DDL-002.md](../02-design/DATA-001-DDL-002.md):2247 | 「tenant_id 是否进唯一键前缀未定：D-04 / CLAR-007 / CLAR-011 未决」 | 无 CLAR 未决；该点仍是 DDL 待评审 | 「tenant_id 是否进唯一键前缀仍为 DDL 待评审项（PRE-02），**不属 CLAR-007/011**（其已确认的是映射与重名处置）；本稿保留 TDD 原唯一键。」 |
| DATA-001-DDL-002.md:2261 | 「先走 CR 评审…并关闭 CLAR-007/011/017 相关未决」 | 17 条已确认 | 「CLAR-007/011/017 已于 2026-12-17 确认；本步只需走 CR 评审本稿 §7 的 DDL 待评审项与 6 张 EXTEND 扩列。」 |
| [PRE-DEV-001.md](../00-governance/PRE-DEV-001.md):43 | 「CLAR-014/016 等业务确认：若属于产品/法务的签字决定，只能列待确认」 | 二者已确认；有新事项再记待确认 | 「CLAR-014/016 已于 2026-12-17 确认；后续新增的产品/法务签字项另列待确认，不混入已确认的 17 条。」 |

**CLAR-REG-001 自身的读时注记**：[CLAR-REG-001](CLAR-REG-001.md) 的 L19–L35 中 12 条结论格仍写「假设/待确认/暂按」的旧措辞（ID 见 §2 表后）。该表 L10–L12 的 changelog 是历史流水（其中「CLAR-014/016 仍未决」记于 0.1.0 阶段），**不能当现行状态**。读时以同表状态列 + §2 为准；将来如果清理只改结论列措辞，不得改 ID/状态/日期，也不得动 changelog 历史行。

**历史卷**：[READINESS-001.md](../00-governance/READINESS-001.md) 是补齐前初评（6.0/20）的 12-17 快照，其中 L65/97/108/116/126 的「CLAR 未决」只作历史，不纠正、不引用为现行；另 [API-FIELDS-REVIEW-001](API-FIELDS-REVIEW-001.md) 的 RF-02 行也已在 2026-12-20 标注已裁决，只作问题原始记录。

## 8. 不能被 CLAR 已确认「顺带确认」的剩余项

下列句子在旧文中常和 CLAR 混在一起说；**17 条已确认并不等于它们已定**，不要把 CLAR 当依据硬推：

1. **HTTP 状态码 / 是否以 HTTP 200 承载业务错误**：CLAR-009 只确认成功 `code=200` 与管理端/App 分页结构，没有确认 HTTP 状态映射或业务错误承载。API-001-README L67、API-001.yaml L90/8607/8674、API-002 L10052/10074/10139/10154、FIELDS-001 L144、FIELDS-008 L838 把它记在 CLAR-009 名下，是错误归因。**仍待技术负责人/架构另行定。**
2. **tenant_id 是否进唯一键前缀、可空/默认、7 张 EXTEND 逐列扩列、枚举/默认值**：属 PRE-02 的 DDL 评审（[DATA-001-DDL-002.md](../02-design/DATA-001-DDL-002.md) §7）。CLAR-007 只确认了 3+7+85 的映射、tenant_id 机制；CLAR-011 只确认重名复用处置。
3. **TDD V1.1 旧工程章节的原文标废**：CLAR-006 已确认「失效」，但「改旧 TDD 原文」的 CR 尚未见写回；不能把『已确认结论』当『原文已删』。
4. **CLAR-010 的文本规范回写**：JSON 真源已确认；要改《闪留学设计规范.md》与 UI-001 的旧值需按 [DESIGN-TOKEN-DECISION-001](../02-design/DESIGN-TOKEN-DECISION-001.md) 经 CR。尚未回写前，旧文本不能当依据。
5. **CLAR-015 的工程/测试环境/账号**：方式已确认（Flutter 测试），App 工程、CI、签名、测试环境、账号尚未建立；这是执行前置，不是「CLAR 未决」。
6. **CLAR-016 的实际名单**：确认的是「业务方上线前提供」这一前置；名单、角色分配、审批人尚未提供。属上线前业务确认，不影响文档冻结。
7. **x-access 权限体系**：CLAR-017 只解决管理端 `x-permission` / `sys_menu.perms` 沿用 TDD 原文案；App 的 `x-access` 是否成为正式权限码体系仍无确认。
8. **法务/未成年人**：PIA、数据出境、未成年人具体策略（GAP-001-22 等）不在这 17 条内；仍需法务/产品确认（详见其它 PRE 任务）。

## 9. 扫描范围与复核

- 扫描时点：创建本文前（2026-12-20，HEAD `0921b51`）。`docs/` 下所有文件（md / yaml / csv）以正则 `CLAR-[0-9]{3}` 命中 191 行：md 170、yaml 20、csv 1。其中登记册自身 19 行（含结论列旧字句、changelog 历史）为权威源，不当作被纠错对象。**写出本文后、以及并列任务新增的文档会让计数增加；复跑请排除本文**（本文大量引用旧句作对照）。
- 筛选「把 CLAR 写成未决/未确认/待确认/待裁/未裁/待关闭」的现行陈述并按 §4–§7 逐条给出建议：**A 类 1.0.0 快照 26 个文件**（24 md + API-002-app.yaml + DATA-001-mapping.csv）、**B 类现行工作件 18 个文件**（9 个 0.1.0 治理/工作件 + docs/README.md + API-001.yaml 1.1.0 + 7 份 API-001-FIELDS-*）。另有 READINESS-001 属 C 类历史卷，未计。
- 检查命令示例：

~~~bash
# 1) CLAR 状态全量检查
python3 - <<'PY'
t = open('docs/00-governance/CLAR-REG-001.md', encoding='utf-8').read().splitlines()
rows = [l for l in t if l.startswith('| CLAR-')]
print(len(rows), sum('| 已确认 |' in r for r in rows))
PY

# 2) 找仍带未决字样的 CLAR 句（示例）
grep -rnE --exclude='CLAR-CORRIGENDA-001.md' 'CLAR-[0-9]{3}.*(未决|未确认|待确认|未裁|未关闭)' docs --include='*.md'
~~~

- 复跑前请以最新 HEAD 为准；如果行号漂移，以引文定位（本文的引文比行号稳）。
- 本文 0.1.0 为历史读时纠偏记录；2026-12-23 的 §10 为现行覆盖声明。除 §10 与头部横幅、§2 两行标注外，不回改历史引文。

## 10. 2026-12-23 三端原生决策对 Flutter 断言的覆盖（现行）

> 依据：用户 2026-12-23 决策原文、[CLAR-REG-001](CLAR-REG-001.md) 0.2.0（CLAR-001 修订、CLAR-018、CLAR-019）、ADR-013 v2（[SDD-002-app.md](../02-design/SDD-002-app.md) 2.0.0）。本节是读时纠偏的**最新权威**：若本文其它章节（§2–§9）或 1.0.0 冻结快照仍出现 Flutter 技术栈/测试/本地库表述，均为历史记录，不得据此实现或回写。

| 历史断言（2026-12-17/20） | 2026-12-23 现行口径 | 写回位置 |
|---|---|---|
| Flutter 3.x 单代码库（iOS/Android）+ Dart + Riverpod + go_router + Dio（CLAR-001/ADR-013 v1） | **撤销**。三端原生：iOS Swift+UIKit（MVVM-C/Coordinator、SPM）；Android Kotlin+Jetpack Compose（单 Activity+Navigation、Hilt、Retrofit/OkHttp）；HarmonyOS ArkTS+ArkUI Stage（EntryAbility、Navigation/NavPathStack、ohpm）。Android UI 体系已在 SDD-002 §2.2 拍板 Compose（备选 View 对比）。 | SDD-002 2.0.0 §2、APP-TECH-README 2.0.0 |
| Flutter 测试 flutter test/integration_test/golden（CLAR-015） | 三端分层测试：XCTest/XCUITest；JUnit5+MockK+Turbine+Compose UI Test；Hypium/ohosTest；共用 API-002 契约夹具与 mock/沙箱。 | TDD-002 2.0.0 |
| Drift(SQLite)/flutter_secure_storage/shared_preferences/cached_network_image | iOS GRDB/Keychain/Kingfisher；Android Room/EncryptedSharedPreferences/DataStore/Coil；HarmonyOS relationalStore/HUKS/preferences/图片库。搜索历史与草稿仅本地。 | DATA-002 2.0.0 §6、SDD-002 §7.2 |
| 「Flutter token 从 JSON 生成 Dart 常量」（DESIGN-TOKEN-DECISION 旧动作） | 撤销 Dart 生成路径；token 落 iOS `SLX*`+Assets、Android Compose Theme/`colors.xml`、HarmonyOS `$r`/`SLX*`；JSON v2.0.0 仍为唯一真源。 | DESIGN-TOKEN-DECISION-001 0.2.0 §5.2、CROSS_PLATFORM_SPEC |
| 售后 Tab、学生活体、年龄/敏感字段等旧文案（CLAR-019 前） | B5：删 App 售后 Tab 走客服；学生 OCR+人工、无活体，老师保留活体。C2：≥14 门禁，14–18 关个性化/营销+敏感动作监护人同意，<14 不开放。C3：列表掩码、完整值经 X-Sensitive-Token+留痕、导出审批+水印+24h。B4：9 个 P0 缺页/缺态组件级低保真+直接实现、设计后审。B6/B7：依赖重映射锁版本、第三方适配器+mock/沙箱。 | UI-001 2.0.0 §6–7、PDD-001 2.0.0 §4–5、SDD-002 §8.3/§12–13、DATA-002、API-002、CONST-001 1.0.1、PIA-001 0.2.0 |

- 仍有 Flutter 字样但**不在本任务文件清单**的位置（如 `docs/README.md`、`AGENTS.md`、DIFF/PACKAGE/READINESS/IDREG、PRD/US 等），由主控/对应 owner 安排 CR 与一致性清理；本分支不改这些文件。
- 1.0.0 冻结基线与 git 历史中的 Flutter 原文不删除（可追溯）；现行文档通过 MAJOR 升版（SDD/TDD/UI/PDD/DATA/API/APP-TECH 2.0.0）与本纠偏声明体现替代关系。CR 登记由主控在 CR-REG-001 办理。
