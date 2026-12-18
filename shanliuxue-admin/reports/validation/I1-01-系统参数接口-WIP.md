# I1-01 系统参数与预约 SLA 验证报告

- 日期：2026-12-18
- 对应：ROADMAP-001 I1 / REQ-ADM-080 / API-SYS-PARAM-GET / API-SYS-PARAM-UPDATE / SC-089 / TC-089
- 状态：**TC-089 通过（EVD-001）**；I1-01 仍非全部完成，READINESS 仍不满足自主验证。

## 已实现

1. `sys_config` 种子 12 条（config_id 101–112，base/full 一致）。
2. `ShlxSystemParamService` + `ShlxSysParamController`：`GET/PUT /shlx/sys/params`；权限 `sys:param:view` / `sys:param:edit`；`@Log`、`@RepeatSubmit`；白名单、数值校验。
3. `ShlxAppointmentSlaService`：提交时生成不可变 `AppointmentSlaSnapshot`；`isOverdue` 用快照，不读最新配置；`shouldEscalate` 读升级阈值。
4. 预约持久化：`slx_appointment` DDL（base/full + 本地 DB），`SlxAppointment` 实体、Mapper、`AppointmentRepository` 端口、`MybatisAppointmentRepository`、`ShlxAppointmentService.submit()`。`id` 已改为 `auto_increment`。
5. 测试：`ShlxSystemParamServiceTest`(5)、`ShlxAppointmentSlaServiceTest`(4)、`ShlxAppointmentServiceTest`(2)、`ShlxAppointmentIntegrationTest`(1，真实 MySQL)。
6. 证据：`docs/99-assets/evidence/EVD-001-TC-089-系统参数与预约SLA.md` + `EVD-001-TC-089-verification.log`；MATRIX TC-089 → 通过 / EVD-001。

## 本轮验证结果（commit 4f08d64）

- HTTP（实际后端 8085，admin token）：GET 12 项，appointment_response_hours 初始 24；PUT 12 → 200，GET 读回 12；cook 账号 PUT → 403；PUT -1 → 业务拒绝（code 500，未改值）；PUT 24 恢复成功。
- 真实 DB 集成（Spring Boot 上下文 + MySQL）：24 时提交旧预约为 24h / due=+24h；把参数改为 12 后提交新预约=12h / due=+12h；旧行不变；测试清理行并恢复 24。
- 测试合计 12 个：Integration 1 + Service 2 + SLA 4 + SystemParam 5，Failures 0 / Errors 0。
- 文档门禁：ALL DOC GATES PASS；`check_matrix.py --stage frozen --version 1.0.0` → 194 行 0 警告。
- `check_coverage.py --stage accept` → FAIL：193 未执行、193 无 evd_id（有 1 条通过/EVD-001，符合现状）。

## 仍未做 / 不能宣称

- 只有 TC-089 通过，193 条 TC 仍未执行；不能宣称整体验收或自主验证通过。
- 尚无预约提交 HTTP API；本次真实 DB 集成测试直接调用 `ShlxAppointmentService.submit`。
- 未验证“仅 view 无 edit”的精确角色；cook 为无 view/edit 的 403 负向。
- `@Log` 审计落库未检查。
- 其它系统阈值的使用方、I1 角色/菜单/字典等仍未做。
- `CR-001`（追加 response_sla_hours / response_due_at 两列）仍待批；未改 DATA-001 冻结基线。

## 下一步

1. 审阅/批准 CR-001，并继续处理 I1 的角色权限与菜单、字典、审计。
2. 补预约提交 HTTP API 与身份/表单校验后，再扩大 REQ-ADM-080 的端到端覆盖。