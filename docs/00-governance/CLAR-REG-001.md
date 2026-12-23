---
project_id: shanliuxue
doc_id: CLAR-REG-001
doc_type: CLAR
spec_version: 0.2.0
status: 草稿
owner: 文档治理
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-17 | 初始登记：导入文档体系重建中新发现的 17 条待确认项（含权限码前缀 CLAR-017）
  - 0.1.0 | 2026-12-17 | 补齐：将 App/数据/API 的补齐建议落为假设并写回；CLAR-006/008 已确认；CLAR-014/016 仍未决
  - 1.0.0 | 2026-12-17 | 用户回复「继续」确认上一轮列出的假设与冻结；17 条全部已确认、已写回
  - 0.2.0 | 2026-12-23 | CLAR-001 修订：Flutter 单代码库假设撤销，改为三端原生（ADR-013 v2）；CLAR-010/015 结论同步；新增 CLAR-018（三端原生与 Android Compose 拍板）、CLAR-019（B4/B5/B6/B7/C2/C3 批量决策）。CR 登记由主控在 CR-REG-001 办理。
---

# 澄清记录 CLAR-REG-001

| 条目 | 问题 | 选项 | 结论/假设 | 状态 | 写回状态 | 影响 ID | 写回文档 | 责任人 | 日期 |
|---|---|---|---|---|---|---|---|---|---|
| CLAR-001 | App 端用哪套实现技术栈、哪个仓库/工程作为基线？PRD 写 iOS/Android，设计系统含 iOS/Android/HarmonyOS 三端，当前无 App 工程。 | A 原生双端；B Flutter/RN 跨端；C 先单端试点；**D 三端原生（2026-12-23 新增）** | **已确认（2026-12-23 修订，替代 2026-12-17 的 Flutter 假设；ADR-013 v2）**：iOS Swift+UIKit；Android Kotlin+Jetpack Compose（SDD-002 §2.2 拍板，备选 View 对比）；HarmonyOS ArkTS+ArkUI Stage；三端共享 API-002/design tokens/错误码/BDD 契约而非业务代码；建议独立 `shanliuxue-app` 单仓三目录（建仓评审）。CR 由主控登记。 | 已确认（修订） | 已写回（文档本体） | PRD-001、SDD-001、API-001、TDD-001、SDD-002、TDD-002、UI-001、PDD-001、DATA-002、API-002、APP-TECH-README、DESIGN-TOKEN-DECISION、CLAR-CORRIGENDA、设计系统、根规范 | SDD-002-app.md 2.0.0（ADR-013 v2）/ TDD-002-app.md 2.0.0 / UI-001.md 2.0.0 / PDD-001.md 2.0.0 / API-002-app.yaml 2.0.0 / DATA-002-app.md 2.0.0 / APP-TECH-README.md 2.0.0 | 技术负责人/前端负责人 | 2026-12-17；2026-12-23 修订 |
| CLAR-002 | App PRD V1.2 只有 21 个模块级章节，没有 REQ-* 级编号与原子验收条件，是否按模块拆分 REQ-APP-001 起？ | A 产品拆 REQ；B 先做一期切片再拆 | 已按方案 A：将 App PRD V1.2 拆为 REQ-APP-001..085、US-APP-001..085、BDD-002（SC-090..174）、TC-104..188；编号待产品确认。 | 已确认 | 已写回 | PRD-001、BDD-001、MATRIX-001 | PRD-001 / US-003 / BDD-002 / TC-003 | 产品负责人 | 2026-12-17 |
| CLAR-003 | 是否接受 `ADM-Mxx-yy`（源号）与 `REQ-ADM-001..080`（新规范号）为同一对象的一对一映射，并按 PRD 出现顺序编号？ | A 接受；B 保持源号作为唯一 REQ 号 | 假设：接受一对一分段映射；源号永久保留为 `legacy_id`。 | 已确认 | 已写回 | REQ-ADM-001..080 | PRD-002、IDREG-001 | 产品负责人 | 2026-12-17 |
| CLAR-004 | 管理端 80 条 REQ 中 38 条没有 BDD。是首期全部补 BDD，还是把其中部分列入后续版本？ | A 全部补；B 按阶段裁剪；C 仅补 P0 | 已按方案 A 全部补齐：新增 BDD-ADM-052..089 / SC-052..089 / TC-052..089；优先级按 PRD §11 建议；等待产品/测试确认。 | 已确认 | 已写回 | 38 条未覆盖 REQ | BDD-001 / TC-001 / MATRIX-001 / IDREG-001 | 测试负责人/产品 | 2026-12-17 |
| CLAR-005 | BDD V1.1 的 51 条在 `.feature` 只有 37 条（缺 14 条 P1），是否以 Markdown 表为真源补齐？ | A 补齐到 `.feature`；B 用表作手工验收 | 已按方案 A 把 51 条 BDD 全部落为 feature（含原缺 14 条 P1）；另有 38 条新增场景，共 89 条 SC。 | 已确认 | 已写回 | SC-001..051 | BDD-001 / IDREG-001 | 测试负责人 | 2026-12-17 |
| CLAR-006 | TDD V1.1 的 Spring Boot 3.2/JWT/Arco/RocketMQ/XXL-Job/Flyway 与技术基线和整体规范 D-01～D-12 冲突，采用哪个？ | A 以 D-01～D-12 + 模板为准；B 按 TDD 另起工程 | 已按《整体规范》§3.2：以 D-01～D-12 + 实际模板为准，TDD V1.1 的工程章节失效，业务语义/数据字典有效。已写回 SDD-001；旧 TDD 未改文，待 CR。 | 已确认 | 已写回 | D-01..D-12、SDD-001 | SDD-001 | 技术负责人 | 2026-12-17 |
| CLAR-007 | TDD 的 95 张逻辑表如何映射到模板 `slx_*` / `sys_*` 物理表？D-04 要求保留 tenant_id，但 TDD V1.1 写所有表不设 tenant_id（Q09）。 | A 业务表统一 `slx_*` 前缀并保留 tenant_id；B 按 TDD 原表名不保留 | 已按假设方案：95 张逻辑表逐表映射（REUSE_TEMPLATE 3 + REUSE_TEMPLATE_EXTEND 7 + NEW_SLX 85）；保留 tenant_id 机制；详见 DATA-001-mapping.csv，待架构负责人确认。 | 已确认 | 已写回 | DATA-001、D-04、D-10 | DATA-001 / DATA-001-mapping.csv | 架构负责人 | 2026-12-17 |
| CLAR-008 | 接口物理前缀与响应包装：TDD/OpenAPI 用 `/admin-api/v1` + `{code:0,message,request_id,data}`；整体规范 D-08 用 `/api` + `/shlx/...` + `R<T>`/`TableDataInfo`。 | A 以 D-08 为准；B 以 TDD 为准 | 已按《整体规范》D-08：走 /api 代理，业务控制器 /shlx/<域>/<实体>，R<T> / TableDataInfo；已落 API-001：server /api + paths /shlx/...。 | 已确认 | 已写回 | API-001、SDD-001 | SDD-001 / API-001 / API-001-README | 技术负责人 | 2026-12-17 |
| CLAR-009 | 成功 code 是 200（D-08 的 R<T>）还是 0（TDD §5.1）？分页为 `rows/total` 还是 `list/page/pageSize/total`？ | A 200 + rows/total；B 0 + list 分页；C 双兼容 | 暂按假设：成功 code=200；管理端分页 rows/total；App 列表 items/nextCursor/hasMore/total。已写 API-001 与 API-002；待技术负责人确认。 | 已确认 | 已写回 | API-001、BDD-001 | API-001 / API-002 / API-001-README | 技术负责人/前端负责人 | 2026-12-17 |
| CLAR-010 | `闪留学设计规范.md` 与 `AI_SPEC/design-tokens.json` 的 token 值不一致（如圆角 sm 6 vs 8、阴影 sm/md/lg 与 card/elevated、间距 md 8 vs 12）。哪个是真源？ | A JSON token v2.0.0（AI_CODING_RULES 已称唯一来源）；B 设计规范文本；C 以设计稿再校准 | **已确认（2026-12-17，选项 A）**：以 design-tokens.json v2.0.0 为唯一机读真源；冲突映射与写回跟踪见 DESIGN-TOKEN-DECISION-001 0.2.0；2026-12-23 UI-001/PDD/SDD/CONST/根规范适用说明已写回（根规范 §2.1 旧数值逐处替换可由设计后审/下次升版收尾）。 | 已确认 | 已写回（本分支） | UI-001、PDD-001、SDD-002、CONST-001、DESIGN-TOKEN-DECISION、根设计规范 | UI-001 2.0.0 / PDD-001 2.0.0 / SDD-002 2.0.0 / CONST-001 1.0.1 | 设计负责人 | 2026-12-17；2026-12-23 写回 |
| CLAR-011 | TDD 逻辑表 `sys_role`、`sys_dict`、`sys_config`、`sys_file` 与模板内置系统表重名但字段不同；保留模板表还是新建业务同名列？ | A 复用模板 sys_*，新增业务表改 slx_*；B 给逻辑表改前缀 | 已按假设：复用模板 sys_user / sys_role / sys_menu / sys_role_menu / sys_dict_type / sys_dict_data / sys_config 等（10 张）；其余 85 张新建 slx_* 表；sys_file→slx_file + sys_oss。详见 DATA-001 §2。 | 已确认 | 已写回 | DATA-001 | DATA-001 / DATA-001-mapping.csv | 架构负责人 | 2026-12-17 |
| CLAR-012 | `core` 核心标记无历史数据。是否按「全部 P0 场景 + 仅有一条场景的 P1 需求的首条场景」作为草稿判定依据？ | A 同意；B 重新逐条判定 | 假设规则已落 MATRIX：REQ 的 170 行 core=是，4 条 P1 多场景为否；NFR 20 行为否。待测试负责人确认。 | 已确认 | 已写回 | MATRIX-001 | MATRIX-001 / MATRIX.csv | 测试负责人 | 2026-12-17 |
| CLAR-013 | App 与管理端是否共用一个 `spec_version` 并同时冻结？管理端 0.1.0 草稿中有 38 条未覆盖时能否冻结？ | A 统一基线，完整后才冻结 1.0.0；B 双端分版本 | 假设：全体系统一 spec_version 0.1.0 草稿；未满足 G1–G4 不冻结、不宣称就绪。 | 已确认 | 已写回 | 全体系 | README / IDREG-001 | 产品负责人 | 2026-12-17 |
| CLAR-014 | PRD 中仍有【判】13 条（App）、6 条（管理端）与【建议值】5/3 条，部分 NFR 阈值未确认（如 App 首屏 2s、审核 1 个工作日等），哪些进入 1.0.0 冻结范围？ | A 全部转已定/确认；B 按清单裁剪 | 已确认（2026-12-17 用户「继续」按建议确认）：原文全部 NFR 阈值（含【建议值】）纳入 1.0.0 基线；测试不达标时走 CR 校准；确认前不宣称达标。 | 已确认 | 已写回 | NFR-001..014、CONST-001 | PRD-001 / PRD-002 / TDD-001 / TDD-002 | 产品负责人 | 2026-12-17 |
| CLAR-015 | App 的验收方式、测试账号/数据、环境（无工程、无后端接口）如何确定？ | A 沿用三选一；B 另定 | 2026-12-17 曾按 Flutter 测试（flutter test/integration_test/golden）起草；**2026-12-23 随三端原生决策修订为**：iOS XCTest/XCUITest、Android JUnit5+MockK+Turbine+Compose UI Test、HarmonyOS Hypium/ohosTest，共用 API-002 契约夹具与 mock/沙箱（B7），详见 TDD-002 2.0.0；测试环境/账号/真机矩阵仍待工程建立后补齐。 | 已确认（修订） | 已写回 | TDD-001、ACCEPT-001、TDD-002 | TDD-002-app.md 2.0.0 / SDD-002-app.md 2.0.0 | 技术负责人/测试负责人 | 2026-12-17；2026-12-23 修订 |
| CLAR-016 | 管理端上线前由业务方提供管理员名单、角色分配与审批人名单（ADM-Q10）；具体名单未提供。 | A 业务方名单；B 产品默认清单 | 已确认（2026-12-17）：管理员名单、角色分配与审批人名单由业务方上线前提供，作为发布前置条件；不阻断文档冻结。 | 已确认 | 已写回 | ADM-M15-01、ADM-Q10 | ROADMAP-001 | 业务负责人 | 2026-12-17 |
| CLAR-017 | 权限码前缀未统一：整体规范 D-08 示例 `shlx:<域>:<动作>`；管理端权限矩阵用 `content:university:view` / `cert:teacher:review` 等。 | A 统一 `shlx:<域>:<动作>`；B 沿用矩阵前缀并改文档 | 假设：暂沿用 TDD §5.2 原权限码文案（content:… / cert:… 等）；不擅自加 shlx: 前缀；API-001 x-permission 原样保留，待确认后再统一。 | 已确认 | 已写回 | SDD-001、权限矩阵 | API-001 / SDD-001 | 技术负责人 | 2026-12-17 |
| CLAR-018 | 2026-12-23 用户决策：撤销 Flutter 单代码库，移动端三端全部原生——iOS Swift+UIKit；Android Kotlin，UI 体系由 SDD 拍板（建议 Jetpack Compose）；HarmonyOS 鸿蒙原生 ArkTS+ArkUI、Stage 模型。ADR-013 由 v1（Flutter）改为 v2（三端原生）。 | A 三端原生（本决策）；B 维持 Flutter；C 仅 iOS/Android 原生、鸿蒙延期 | 已确认（用户 2026-12-23 原文）：Android UI 采用 Jetpack Compose（与 View 对比及理由见 SDD-002 2.0.0 §2.2）；三端共享 OpenAPI/design tokens/错误码/BDD 契约而非共享代码；网络/安全存储/推送/适配器/依赖锁/CI 按 SDD-002 2.0.0 与 TDD-002 2.0.0 落地；工程与依赖评审（B6）尚未执行。CR 登记由主控办理，分支 `docs/native-3platform-architecture`。 | 已确认 | 已写回（文档本体） | SDD-002、TDD-002、UI-001、PDD-001、DATA-002、API-002、APP-TECH-README、DESIGN-TOKEN-DECISION、CLAR-CORRIGENDA、ShanliuxueDesignSystem、根规范、CONST/PIA/STANDARDS | SDD-002-app.md 2.0.0 §2.2/§2.3/§12–14；TDD-002-app.md 2.0.0；ADR-013 v2 | 技术负责人/前端负责人/架构 | 2026-12-23 |
| CLAR-019 | 2026-12-23 同批拍板：B4 九个 P0 设计缺页/缺态（含「我的学生」）不卡开发，按冻结 REQ/PDD + design-tokens v2.0.0 先出组件级低保真并直接实现、设计后审；B5 删 App 售后 Tab 走客服，学生实名不做活体（OCR+人工）、老师保留活体，旧稿文案按冻结基线修；B6 第三方/基础依赖按新原生栈重新映射并锁版本；B7 第三方（短信/一键登录/活体/支付/推送/OSS/AI/翻译/OCR/内容安全/客服）开发期走可替换适配器+mock/沙箱；C2 年龄门禁 ≥14，14–18 默认关个性化推荐与营销、敏感动作需监护人同意，<14 不开放；C3 字段级可见：列表掩码，完整值仅超管+对应审核/财务经 X-Sensitive-Token+留痕，导出审批+水印+24h。 | A 按拍板执行；B 部分项再议（需注明） | 已确认（用户 2026-12-23）。设计/交互/数据/契约侧已在 UI-001 2.0.0、PDD-001 2.0.0、SDD-002 2.0.0、DATA-002 2.0.0、API-002 2.0.0、CONST-001 1.0.1、PIA-001 0.2.0 落口径；REQ/SC/TC/MATRIX 与 API-001/DATA-001-DDL 的字段与用例变更由 acceptance/contract/ddl agent 经 CR 同步；B6 锁版本与 B7 供应商合同/沙箱为工程/采购前置，当前未执行。 | 已确认 | 部分写回（设计与架构口径已写；用例/DDL/接口字段待对应 agent CR） | UI-001、PDD-001、SDD-002、DATA-002、API-002、CONST、PIA、STANDARDS；REQ/BDD/TC/MATRIX、API-001、DDL 待同步 | UI-001 2.0.0 §6–7；PDD-001 2.0.0 §4–5；SDD-002 2.0.0 §8.3/§12–13；DATA-002 2.0.0 §4.3/§7；API-002 2.0.0 info.x-client-headers/x-conventions | 产品负责人/架构/测试/合规 | 2026-12-23 |

## 讨论摘要

- 2026-12-17 用户回复「继续」，确认上一轮「是否接受这些文档假设并正式冻结 1.0.0」的提议：**17 条 CLAR 全部按建议方案确认**，文档基线升 1.0.0 冻结（见 FREEZE-001）。

- 本轮新增的未决项都源于「原文互相不一致」或「原文缺少可用于自主验收的精确粒度」，不是对已定业务规则的重新讨论。
- 已定决策不重录：App PRD V1.2 的 Q1–Q30 全部已定（见原文第十章）；管理端 PRD V1.1 的 ADM-Q01–Q13 已定（原文第十三章）；整体规范 D-01–D-12 已定（原文 §3.2）。
- 在 CLAR 未关闭前：实现代理只能停在分析/方案阶段；不得把假设当已确认规则写入实现。

- 2026-12-23：用户新决策将 App 技术栈从 Flutter 单代码库改为三端原生（CLAR-001 修订 / ADR-013 v2，详见 CLAR-018），并同批确认 B4/B5/B6/B7/C2/C3（CLAR-019）。文档本体在 `docs/native-3platform-architecture` 分支升版写回；CR 登记与审批由主控统一办理，REQ/BDD/TC/MATRIX、API-001、DDL 的联动变更由对应 agent 走 CR。

## 收口规则

- 状态：假设（待确认）｜已确认｜未决；写回状态：未写回｜部分｜已写回。责任人未确认前，该条不得进入冻结范围。
- 已确认结论必须写回对应文档（changelog 升 PATCH 或按影响升 MINOR/MAJOR），并将写回状态改「已写回」。
- 不得在聊天中口头确认代替写回；AI 不能自行把「未决」改为「已确认」。