---
project_id: shanliuxue
doc_id: READINESS-003
doc_type: READINESS
spec_version: 0.2.0
status: 草稿
owner: 文档治理
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-20 | 用户要求开发前全量补齐：重评当前状态；取代 READINESS-002 旧快照作为入口；仍不可恢复开发
  - 0.1.1 | 2026-12-22 | 后记：I1-03/I1-04 切片落地；新增 TC-087/EVD-002、TC-046/EVD-003 通过（3/194）
  - 0.1.2 | 2026-12-23 | 后记：I1-04 前端后台账号页（PR #40）与 I1-05 操作日志（PR #41）提交待评审；HTTP 验收 57 项通过；TC-044 前置属 I2 仍保持未执行（未新增 EVD/MATRIX 未改）
  - 0.2.0 | 2026-12-23 | 用户拍板 20 条建议 + 移动端三端全部原生：基线升版（App 技术基线 2.0.0、API-001 1.2.0、DATA-001 1.2.0、RBAC 1.2.0/PERMISSION-MAP 0.2.0、PRD 1.1.0、BDD/TC 2.0.0、CONST 1.0.1）；I1-04/I1-05 实现与文档 PR 按授权合并；恢复开发（I1 收尾 + 三端原生实现）；自主验收仍未就绪
---

# 开发前就绪度重评 READINESS-003（当前入口）

> READINESS-002 是 2026-12-17 的历史快照，其分数与计数不再作为当前结论。**当前入口以本文件和 [PRE-DEV-001](PRE-DEV-001.md) 为准。**

## 0. 2026-12-23 复评（最新，覆盖下文 2026-12-20 结论）

- **用户 2026-12-23 拍板**：20 条建议（A1–A8、B2–B7、C1–C6）全部采纳 + 新决策「移动端三端全部原生（iOS Swift+UIKit / Android Kotlin+Jetpack Compose / HarmonyOS ArkTS+ArkUI Stage）」，撤销 Flutter 假设；授权按 `#36 → #40 → #41` 验证 CI 后合入 main，之后 PR CI 全绿且证据齐可自主合并。
- **执行结果（本轮，均经 CR 登记）**：
  - 门禁 semver 化（CR-008 / PR #42）与前端依赖修复（CR-009 / PR #44，含 domutils patch）已合入 main。
  - I1-04 后台账号（后端 + 前端页）、I1-05 操作日志查询与留痕字段扩展实现合入（CR-010 / PR #36/#40/#41）。
  - 三端原生架构与设计体系 2.0.0（CR-003 / PR #45）、App 验收三端同步（CR-007 / PR #43）、API-001 1.2.0（CR-004 / PR #46）、RBAC 1.2.0 + PERMISSION-MAP-001 0.2.0（CR-005 / PR #47）、DATA-001 1.2.0 + DDL-002 0.2.0 + 8 张 `slx_app_*`（CR-006 / PR #48）进入合并队列。
- **当前基线版本**：SDD-002-app / TDD-002-app / UI-001 / PDD-001 / APP-TECH-README / DATA-002-app / API-002-app **2.0.0**；API-001 **1.2.0**（209 paths / 283 ops）；DATA-001 **1.2.0**（DDL-002 0.2.0：84 NEW_SLX + 8 `slx_app_*`）；PRD-001-app / PRD-002-admin / US-003-app **1.1.0**；BDD-002（21 features）/ TC-003 / TC-004 **2.0.0**；TDD-001 **1.0.1**；PERMISSION-MAP-001 **0.2.0**（131 F 点 / 10 M / 55 C / 381 授权）；CONST-001 **1.0.1**；CLAR-REG-001 **0.2.0**（CLAR-018/019）；SDD-001 **1.1.0**（ADR-013）。
- **判定**：**开发放行（用户已授权）**。文档性前置已闭；**自主验收仍未就绪**——MATRIX 194 行仍 通过 2 / 未执行 192，无三端工程、无 EVD、无 ruoyi-shlx-app（B2）与 A8/A9 实现。
- **仍开放（不阻塞开发，阻塞上线/验收）**：Q-TD-02（TC-045/055 前置口径 CR 待批）；C1 法务（隐私政策、DPO、供应商合同、出境评估）上线前门禁；C2 年龄门禁 REQ 正文是否补改；40101/40102/40301 错误码后端实现；B6 具体版本锁定与 B7 沙箱/真机矩阵；PM-OPEN-05。
- **下一步**：I1 收尾（A8 OTP + X-Sensitive-Token、A9 审计日志前端页、导出申请/审批/水印骨架）+ 移动端整体包总体设计（APP-PACKAGE-MASTER-DESIGN-001，PR #50）+ B2 `ruoyi-shlx-app` 脚手架 + 三端原生工程脚手架；按切片实现并逐条登记 EVD，更新 MATRIX。

---


## 1. 结论

- 用户 2026-12-20 指示：**暂停开发，先把没有的全部补全，再开发**。
- 当前状态：**文档性缺口已补齐到可评审；仍待用户/法务确认，未恢复开发**。PRE-DEV-001 的 10 项交付已产出；RF-01..19 有裁决，1.2.0 延后项在 RF-ADDENDUM-001。
- 已有实现切片（I1-01 系统参数/预约 SLA、I1-02 角色权限种子、I1-03 数据字典、I1-04 后台账号）保留；其余产品开发不再进行。

## 2. 已具备的事实

- 文档覆盖：165 REQ / 174 SC / 194 TC / 194 行 MATRIX，`check_coverage --stage docs` PASS。
- API-001 v1.1.0：282/282 operation 字段增补指针 + FIELD-MAP + x-required-headers（148 写 operation）；API-002 155 op；OpenAPI 门禁 PASS。
- 数据 DDL 文档：DDL-001（已应用 slx_appointment/sys_role）+ DDL-002（剩余 84 NEW_SLX + 6 EXTEND 草案）；全 95 表映射；尚无完整正式迁移。
- 治理：`scripts/ai-gates/run_all.sh` ALL DOC GATES PASS；CI docs-gates success。
- 已通过验收：TC-089 / EVD-001、TC-087 / EVD-002、TC-046 / EVD-003 共 3 条；191 条未执行（必须开发后实测，不属于前置）。
- 新增前置文档：DDL-REVIEW-001、CLAR-CORRIGENDA-001、DESIGN-TOKEN-DECISION-001、PERMISSION-MAP-001、TEST-DATA-001、PIA-001、DESIGN-TRACE-001、RELEASE-READINESS-001、CONTRACT-GAPS-001。

## 3. 尚未关闭（恢复开发前必须处理）

- PRE-01 RF-03 枚举字典、RF-04 敏感头逐 op、RF-06/12/16/17 等 1.2.0 数据增补。
- 需用户/产品确认：角色码（PRD legacy vs I1-02 seed）、数据范围、权限只读冲突、设计缺页、x-extension 等。
- 需法务/DPO 确认：PIA-001 / 未成年人 / 出境 / 保留期。
- 需架构确认：DDL-REVIEW-001 的 R-01..R-13 以及 F-01/F-02 发现（appointment id 类型/列数文档差）。
- App 工程未建、191 TC/EVD、性能实测、正式 DB 迁移等，只能开发阶段后补。

## 4. 判定

文档性前置已补齐；按用户「全部补齐后再开发」标准，仍需用户/必要负责人对 RF/DDL/法务确认项签认后才能恢复开发。

## 5. 后记（2026-12-22）

- 用户 2026-12-22 指示「继续」后按 I1 切片推进：I1-03 数据字典（REQ-ADM-076，PR #32–#35，已合并）、I1-04 后台账号（REQ-ADM-074，`feat/i1-04-admin-user`，PR 待评审）。
- 新增通过验收：TC-087 / EVD-002（数据字典维护与停用）、TC-046 / EVD-003（停用账号后原令牌返回 40101 且 session_version 加一）。
- I1 门禁剩余：BDD-ADM-001/002/044 等基础门禁、权限负向（40301）用例、审计留痕、二次验证 / X-Sensitive-Token、前端后台账号页接入（见 `shanliuxue-admin/reports/validation/I1-04-后台账号接口-WIP.md` §5）。
- 本文件 §1–§4 为 2026-12-20 快照结论，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。

## 6. 后记（2026-12-23）

- 用户 2026-12-23 指示「先用多 Agent 快速开发，开发完之后再做相应的测试，然后提交到 GitHub」后，I1 剩余切片并行推进并提交 PR（均以 `feat/i1-04-admin-user` 为基线，默认只创建 PR、未自动合并）：
  - I1-04 前端后台账号页：`feat/i1-04-admin-user-frontend`（PR #40），`views/system/user` 切到 `/shlx/sys/users`；`pnpm lint` / `pnpm check:type` / `pnpm test:unit`（315 例）通过；未做浏览器 UI 联调。
  - I1-05 操作日志（审计留痕）：`feat/i1-05-audit-log`（PR #41），`sys_oper_log` 扩 12 列 + 2 索引、`LogAspect`/事件采集扩展字段与脱敏快照、只读 `GET /shlx/sys/audit-logs`（`sys:audit:view`）；契约 3 例 + 集成 3 例 + Shlx 回归 32 例通过；HTTP 验收 57 项断言全 PASS（记录见 `shanliuxue-admin/reports/validation/assets/I1-05-操作日志HTTP验收-verify.log`）。
- 本轮未新增 EVD、未改 MATRIX：TC-044 前置「运营通过一个教师入驻审核」依赖 I2 教师入驻审核接口（尚未实现）；以等价写操作（后台账号创建/更新/停用）在 HTTP 层验证「操作人、对象、前后状态、IP、请求 ID、无删除接口」断言，TC-044 仍为「未执行」，待 I2 后按原场景补跑。
- 权限负向（40301）HTTP 实测：内容运营（role 102）调 `/shlx/sys/audit-logs`、`/shlx/sys/users`、`POST /shlx/sys/users` 均返回 40301；运营负责人（role 101）`GET /shlx/sys/audit-logs` 返回 200（`sys:audit:view` 只读授权生效）。
- 权限映射缺口（属 PERMISSION-MAP-001 PM-OPEN-03 待确认，未擅改种子）：系统管理员（role 108）已种 `sys:user:edit`/`sys:audit:view`/`sys:param:edit`，但 `GET /shlx/sys/users`、`GET /shlx/sys/params` 因缺 `sys:user:view` / `sys:param:view` 返回 40301；需产品/架构确认 view 码落点后再补种子。
- I1 门禁剩余（更新）：BDD-ADM-001/002（教师入驻审核、用户列表属 I2 接口）、审计日志前端页与导出、X-Sensitive-Token 二次验证（OTP 发送/校验未实现）、权限 view 码种子与角色授权确认（PM-OPEN-03/07）、登录日志 / 敏感访问日志 / 导出审批 / 审批中心切片。
- 本文件 §1–§5 为历史快照，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。
