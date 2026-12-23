---
project_id: shanliuxue
doc_id: CR-REG-001
doc_type: CR
spec_version: 0.2.0
status: 草稿
owner: 文档治理
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-17 | 建立变更请求登记册模板；当前无 CR（未冻结，无变更）
  - 0.1.1 | 2026-12-18 | 补登 CR-001、CR-002 待批（此前 CR-001 仅写入说明未入表）
  - 0.1.2 | 2026-12-18 | 用户授权继续完成；CR-001/CR-002 标记已批准；字段级增补文档状态→已批准
  - 0.1.3 | 2026-12-19 | CR-002 已实施：API-001 1.1.0 字段级增补指针 + FIELD-MAP
  - 0.2.0 | 2026-12-23 | 补登 CR-003..CR-010：用户 20 条拍板（A1–A8、B2–B7、C1–C6）与「移动端三端全部原生」决策落基线：三端原生架构 2.0.0、API-001 1.2.0、RBAC 1.2.0、DATA-001 1.2.0/DDL-002 0.2.0、App 验收三端同步、门禁 semver、前端依赖修复
---

# 变更请求登记册 CR-REG-001

- `CR-001` 已批准（实现先行）：I1-01 为 SC-089 给 `slx_appointment` 追加 `response_sla_hours`、`response_due_at` 两列。需把实施列回写 DATA-001 并升版。
- `CR-002` 已实施（2026-12-19）：API-001 1.1.0 已并入 282/282 operation 的字段级增补指针：`x-schema-status: 已补充（见 x-field-contract-doc）`、每 op `x-field-contract-doc`、`info.x-field-contracts`、`API-001-FIELD-MAP.csv`；RF-01..19 设计建议仍见 API-FIELDS-REVIEW-001。
- `CR-003..CR-010` 依据：用户 2026-12-23 拍板的 20 条建议（A1–A8、B2–B7、C1–C6）与「移动端三端全部原生（iOS Swift+UIKit / Android Kotlin+Jetpack Compose / HarmonyOS ArkTS+ArkUI Stage）」决策，撤销 Flutter 假设；逐条出处见 `docs/00-governance/CLAR-REG-001.md`（CLAR-018/019）与 PR #43/#45/#46/#47/#48。

| cr_id | 日期 | 提议人 | 从版本 → 到版本 | 类型 | 变更摘要 | 影响（REQ/SC/API/DATA） | 回归范围 | 回滚 | 审批 | 状态 |
|---|---|---|---|---|---|---|---|---|---|---|
| CR-001 | 2026-12-17 | lead/AI | 1.0.0 → 1.1.0（拟） | MINOR（追加字段） | `slx_appointment` 新增 `response_sla_hours`、`response_due_at`，用于提交时固化预约响应 SLA | REQ-ADM-080、SC-089、DATA-001、TC-089 | TC-089 | 删除两列或保留旧 SLA 计算（不回溯） | 用户授权 I1 实施（2026-12-18） | 已批准（实现已落，DATA回写待） |
| CR-002 | 2026-12-18 | lead/AI | 1.0.0 → 1.1.0 | MINOR（字段级细化） | API-001 字段级契约增补 001–008（282/282 operation）；补请求/响应/查询字段、类型、必填与来源 | API-001、SDD-001、API-001-README、API-INDEX-001 | API-001 全 282 op；SC-001/052/053/084 | 删除 API-001-FIELDS-001..008，回退 API-001 到 1.0.0 | 用户 2026-12-18「继续直到完成，目标是完整的开发文档」授权 | 已实施（2026-12-19 已回写 API-001 1.1.0） |
| CR-003 | 2026-12-23 | lead/AI | App 技术基线 1.0.0 → 2.0.0（MAJOR）；治理文件见摘要 | MAJOR（技术栈重构：Flutter 假设撤销，三端全部原生） | 移动端技术栈改为三端原生：iOS Swift+UIKit、Android Kotlin+Jetpack Compose、HarmonyOS ArkTS+ArkUI Stage；SDD-002-app / TDD-002-app / UI-001 / PDD-001 / APP-TECH-README / DATA-002-app / API-002-app.yaml 1.0.0→2.0.0（API-002 138 paths/155 ops 不变，仅 x-client-headers/conventions/x-adr）；DESIGN-TOKEN-DECISION-001、CLAR-REG-001、CLAR-CORRIGENDA-001、PIA-001、STANDARDS-001 0.1.0→0.2.0；CONST-001 1.0.0→1.0.1；根《闪留学品牌规范》《闪留学设计规范》V1.0→V1.1；ShanliuxueDesignSystem README/CROSS_PLATFORM_SPEC 三端资源映射。承接 B4 九缺页、B5（售后 Tab 删除走客服/学生 OCR+人工/老师活体）、B6 依赖映射、B7 适配器 mock 矩阵、C2 年龄门禁、C3 掩码+X-Sensitive-Token | SDD-002-app、TDD-002-app、UI-001、PDD-001、DATA-002-app、API-002-app、APP-TECH-README、DESIGN-TOKEN-DECISION-001、CLAR-REG-001、CLAR-CORRIGENDA-001、CONST-001、PIA-001、STANDARDS-001；全量 REQ-APP/SC/TC-003/TC-004 | 三端全部 SC 与 API-002 全 155 op 的客户端约定 | revert PR #45（e996866）恢复到 1.0.0（Flutter 假设） | 用户 2026-12-23 拍板「移动端三端全部原生」+ B4/B5/B6/B7/C2/C3 | 已实施（PR #45，2026-12-23） |
| CR-004 | 2026-12-23 | lead/AI | API-001 1.1.0 → 1.2.0（MINOR） | MINOR（契约增补 + 权限码拆分） | 新增公开 `GET /auth/code`（x-api-id=API-AUTH-CODE）；登录契约（tenantId/username/password/code/uuid/clientId/grantType + encrypt-key AES/RSA + 响应 snake_case）；补错误码 40101/40102/40301（目标态，后端待实现）；审计表统一 `sys_oper_log`；`x-permission` 导出拆 `sys:export:apply`（API-SYS-EXPORT-TASK-CREATE）/`sys:export:approve`（API-SYS-EXPORT-TASK-DOWNLOAD），2 个嵌套读 op 改 `exam:other:view`，6 个 null 写接口保持 null；非空唯一 x-permission = 131；RF-19 五个 x-extension 纳正式范围；RF-06/12/16/17 字段增补落 FIELDS-001/002/005/006/007；API-001-README、API-001-FIELD-MAP.csv 同步；门禁 check_api_field_supplements.py 由硬编码 282 改为从实际 op 派生 | API-001（209 paths/283 ops）、API-001-README、API-001-FIELD-MAP.csv、API-INDEX-001（89 行不变）、API-001-FIELDS-001/002/005/006/007 | API-001 全 283 op 契约校验；SC-001/036/037/045/052/053/054/055/084 | revert PR #46（9feafce）回 API-001 1.1.0（208/282） | 用户 2026-12-23 A4/A7/C6 | 已实施（PR #46，2026-12-23） |
| CR-005 | 2026-12-23 | lead/AI | PRD-002-admin 1.0.0 → 1.1.0（MINOR）；PERMISSION-MAP-001 0.1.0 → 0.2.0 | MINOR（权限体系回写） | 角色码 canonical（superadmin / operation_lead / content_operator / content_auditor / certification_auditor / finance / customer_service / data_analyst / system_admin），PRD 旧角色码作废；131 个 F 点（3001–3131）/10 M（3200–3209）/55 C（3210–3264）；角色授权合计 381 行；`sys_role` 增 `biz_data_scope`（ALL/ALL(不含系统账号)/CONTENT/COMMUNITY/CERT/FINANCE/ASSIGNED/ALL_READONLY/SYSTEM）与 `is_builtin`；`sys:role:edit` 超管+系统管理员可编辑、服务层硬校验仅超管可改超管/授予超管角色；base/full 种子块 + `RBAC-biz-data-scope-DDL.sql`；门禁 check_slx_rbac.py 新增；PERMISSION-MAP-001 0.2.0 + CSV 追加 577 行 | PRD-002-admin §5.1、PERMISSION-MAP-001、PERMISSION-MAP-001.csv、check_slx_rbac.py、base/full SQL | 角色/权限种子；PRD-002 全量；I1-02 回归；SC-045 关联（Q-TD-02 仍开放） | revert PR #47（8d48c83） | 用户 2026-12-23 A3/A4/A5 | 已实施（PR #47，2026-12-23） |
| CR-006 | 2026-12-23 | lead/AI | DATA-001 1.0.0 → 1.2.0（MINOR）；DDL-002 0.1.0 → 0.2.0 | MINOR（数据模型落库） | DDL-REVIEW-001 R-01..R-13 全批、F-01 `slx_appointment` 维持 auto_increment 记例外、F-02 文案校正；84 张 NEW_SLX 表落库（1331 列 / 142 非 PK 索引）；B3 八张 `slx_app_*`（follow / interaction（FAVORITE·LIKE 多态）/ school_choice / translation_history / lecture_progress / checkin / device_token / consent）；EXTEND 本批 2 张（`sys_logininfor`、`sys_config`；`sys_user`/`sys_oper_log` 归 #36/#41）；RF-03 字典种子 27 类型 / 111 项；C1 保留期口径；DATA-001-mapping.csv 95→103 行；新增 `I1-06-DDL-002-0.2.0-差值.sql`（幂等） | DATA-001、DATA-001-DDL-002、DATA-001-README、DATA-001-mapping.csv、base/full SQL（I1-06 块） | 数据层全量（REQ-ADM 全部接口的持久化）；I1-01/02/03 回归；TC-003 关联 | revert PR #48（0d36136）；本地库回滚见差值脚本注释 | 用户 2026-12-23 A6/B3/C1 | 已实施（PR #48，2026-12-23） |
| CR-007 | 2026-12-23 | lead/AI | PRD-001-app / US-003-app 1.0.0 → 1.1.0；BDD-002 21 features / TC-003 / TC-004 1.0.0 → 2.0.0；TDD-001 1.0.0 → 1.0.1 | MAJOR（验收口径三端化） | Q13/Q15 回写；REQ-APP-075 删售后 Tab 走客服（SC-164）；REQ-APP-063 学生 OCR+人工（SC-152/155）；REQ-APP-081 老师活体（SC-090）；新增 PRD §13 口径回写；21 个 BDD-002 feature 升 2.0.0（85 @sc / 85 Scenario 不变）；TC-003 85 条执行方式三端化（TC-104/166/169/178）；TC-004（TC-189/190/191）；TDD-001 1.0.1 增 §6 TEST-DATA-001 D-TD-01..11 指针；MATRIX.csv **未改**（194 行，通过 2 / 未执行 192） | PRD-001-app、US-003-app、BDD-002 21 features、TC-003、TC-004、TDD-001 | App 全部 85 SC 的执行方式与验收口径 | revert PR #43（37445f2） | 用户 2026-12-23 三端原生 + B5/C2/C3 | 已实施（PR #43，2026-12-23） |
| CR-008 | 2026-12-23 | lead/AI | 门禁规则版本（无基线文档版本变更） | PATCH（工程门禁） | `scripts/ai-gates/check_docs_structure.py`：基线文档 spec_version 由「必须 1.0.0」改为 semver 校验（经 CR 批准后可升版），status 仍须「已冻结」；新增 feature spec_version X.Y.Z 校验 | 全部门禁（docs-structure） | 文档门禁全量 | revert PR #42（6b7e56e） | 用户 2026-12-23 A1/A2（升版不被门禁阻塞） | 已实施（PR #42，2026-12-23） |
| CR-009 | 2026-12-23 | lead/AI | 前端依赖（非基线文档） | PATCH（供应链安全） | `shanliuxue-admin/frontend/pnpm-workspace.yaml` overrides：axios→1.21.0、es-toolkit→1.53.1、domutils→4.1.0；新增 `patchedDependencies` + `patches/domutils@4.1.0.patch`（re-export domhandler 6 个节点判断函数，修复 cheerio/css-select 构建链 `adapter.isTag` 兼容）；lockfile +92/−66 | 前端构建/依赖审计；无 REQ/SC 变更 | 前端 lint/typecheck/test/audit/build | revert PR #44（61883b6） | 用户 2026-12-23 A2（不放宽门禁） | 已实施（PR #44，2026-12-23） |
| CR-010 | 2026-12-23 | lead/AI | I1-04 / I1-05 实施（无基线版本来前变更；仅种子/开发文档追加） | 实现切片（不改变基线口径） | I1-04 后台账号接口（停用令牌立即失效）+ 后台账号前端页；I1-05 操作日志查询与留痕字段扩展（`sys_oper_log` 扩展、HTTP 验收 57 项 PASS 记录、README-003 后记）；`sys_user`/`sys_oper_log` EXTEND 随 #36/#41 落库 | shanliuxue-admin 后端/前端、reports/validation、README-003 | H5 验收 TC-046/TC-087 等 | revert PR #36/#40/#41 | 用户 2026-12-23 A1 | 已实施（PR #36/#40/#41，2026-12-23） |

## 待决 / 未决事项（不随本轮 CR 关闭）

- **Q-TD-02**：TC-045 / TC-055 的 Given 前置角色与权限种子冲突（content_operator 无发布类权限、customer_service 无 `user:status`）——PR #43 已在 PRD-001-app §13 与 PR 给出建议口径，尚待审批后按 CR 落地；TC-045/TC-055 本次未改。
- **C2 年龄门禁的 REQ 正文**：REQ-APP-001/066 是否补改年龄门禁条文（当前以 CONST-001 1.0.1 / PIA-001 0.2.0 / CLAR-018 为准）待定。
- **C1 法务门禁**：隐私政策、DPO、供应商合同、出境评估等上线前门禁尚未签认。
- **PM-OPEN-05**：`user:status:review` 无端点，不建权限点。
- **40101/40102/40301 后端实现**：API-001 1.2.0 已标目标态，后端 SaTokenExceptionHandler 仍只返回 401/403，待实现切片。
- **RF-03 字典种子之外的字段级增补**：RF-06/12/16/17 已随 CR-004 落 FIELDS 文档，代码读取待实现。

## CR 模板

```yaml
cr_id: CR-001
date: 2026-12-17
spec_version_from: 1.0.0
spec_version_to: 1.1.0
change_type: MINOR   # MAJOR / MINOR / PATCH
reason: ""
affected: [REQ-..., SC-..., API-..., DATA-...]
impact_analysis: ""
regression_scope: [SC-...]
rollback_plan: ""
approver: ""
status: 待批   # 待批 / 已批准 / 已拒绝 / 已实施
```

## 规则

- 变更前：影响分析 → 用户/负责人批准 → 改文档 + 升版本 + changelog → 更新矩阵（新增版本行，不覆盖历史）→ 实现 → 回归 → 证据。
- 禁止只改代码或只改用例不升版本；不得绕过 CR 修改冻结文档。
- 旧 TDD V1.1 的工程章节标废与 App 栈确认等，若涉及已冻结基线，应立 CR 并引用 CLAR。