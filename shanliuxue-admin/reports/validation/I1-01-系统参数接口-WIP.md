# I1-01 系统参数接口与种子（WIP，未验收）

- 日期：2026-12-17
- 对应：ROADMAP-001 I1 / REQ-ADM-080 / API-SYS-PARAM-GET / API-SYS-PARAM-UPDATE / SC-089 / TC-089
- 状态：**WIP**；不可把 MATRIX-089 标成通过。

## 已做

1. `backend/script/sql/base` 与 `full` 的 `sys_config` 各新增 12 条（config_id 101–112）：预约响应/升级、订单支付超时/自动确认/评价超时、推送上限、登录锁定次数/分钟、导出行数上限、汇款复核阈值与审核工作日、AI 日成本告警阈值（空=未配置）。本地 `shanliuxue_admin` 库已执行并查询到 12 行。
2. 新业务代码（放在 `ruoyi-system` 的 system 域，符合 wiki 的「简单业务可放 ruoyi-system」）：
   - `org.dromara.system.service.ShlxSystemParamService`：白名单 12 键、`readAll`、`getValue`、`getRequiredPositiveLong`、`updateAll`（先全量校验再逐项更新；非白名单/非整数/负数拒绝；空值仅允许 `ai_daily_cost_alert`）。
   - `org.dromara.system.controller.system.ShlxSysParamController`：`GET /shlx/sys/params`（`sys:param:view`）、`PUT /shlx/sys/params`（`sys:param:edit` + `@Log` + `@RepeatSubmit`）；返回 `data.items[{paramKey,paramValue}], total`。
3. 新增 `org.dromara.system.service.ShlxAppointmentSlaService`：`snapshotAt(submittedAt)` 读取 `appointment_response_hours` 并返回不可变 `AppointmentSlaSnapshot(submittedAt,responseHours,responseDueAt)`；`isOverdue` 用快照判断（不读最新 config）；`shouldEscalate` 独立读 escalate 配置。**尚未接预约数据表/提交 API**，是等待调用的策略对象。
4. 新增 `ShlxAppointmentSlaServiceTest`（4 个测试，`@Tag("dev")`）：24h 快照、参数 24→12 后旧快照不变且新快照按 12、逾期以快照判定、升级以 48h 判定。
5. 2026-12-18 修正 `slx_appointment.id` DDL 为 `auto_increment`（此前缺自增导致真实插入失败）；新增 `ShlxAppointmentIntegrationTest`：真实 Spring Boot 上下文 + MySQL 事务，提交旧预约→改 12→提交新预约→查询两行断言旧 24 / 新 12。修复成功，`Tests run: 1, Failures: 0, Errors: 0`，测试清理回 24 且删除测试行。
6. 预约持久化最小切片：`slx_appointment` DDL 已加入 base/full 并在本地 DB 建表（含 response_sla_hours、response_due_at，id 自增、tenant_id，索引）；新增 `SlxAppointment` 实体、`SlxAppointmentMapper`、`AppointmentRepository`/`MybatisAppointmentRepository`、`ShlxAppointmentService.submit()`（快照后 insert）。新增 `ShlxAppointmentServiceTest` 2 个测试（捕获插入对象、24→12 旧值不变、缺失 student/teacher 拒绝）。
7. 新增 `backend/ruoyi-admin/src/test/java/org/dromara/test/ShlxSystemParamServiceTest.java`（`@Tag("dev")`，5 个测试）。
8. 新增 `scripts/ai-gates/check_slx_config.py` 接入 `run_all.sh`（base/full 12 种子一致性）。

## 验证（本地本轮）

- `mvn -q -DskipTests compile`（需 `-Duser.home=<workspace>/.build-home` 规避 AutoMapperProcessor 写 `~/.msp` 的沙箱限制）→ BUILD SUCCESS。
- 本机 HTTP 冒烟（`java -jar ruoyi-admin.jar --server.port=8085`）：`GET /shlx/sys/params` 带 admin token 返回 200、12 项；`PUT {"appointment_response_hours":"12"}` → 200，GET 读回 12，再恢复 24；`PUT -1` → `{"code":500,"msg":"系统参数必须为非负整数..."}`；非超管账号 cook 的 GET/PUT → 403。
- `mvn ... -DskipTests=false -Dtest=ShlxSystemParamServiceTest -Dsurefire.failIfNoSpecifiedTests=false test` → `Tests run: 5, Failures: 0, Errors: 0, Skipped: 0`，BUILD SUCCESS（surefire 报告 `ruoyi-admin/target/surefire-reports/org.dromara.test.ShlxSystemParamServiceTest.txt`）。
- 本轮追加：`... -Dtest=ShlxAppointmentServiceTest,ShlxAppointmentSlaServiceTest,ShlxSystemParamServiceTest ... test` → 2 + 4 + 5 = 11 个测试全过（Failures 0 / Errors 0）；SLA/Service 只是单测，不等于 SC-089 端到端通过。
- 本地 DB：`slx_appointment` 建表成功（33 列）。
- 2026-12-18 `mvn -o ... -Dtest=ShlxAppointmentIntegrationTest test` → Tests run: 1, Failures: 0, Errors: 0；真实 MySQL 验证 24→12 后旧行仍 24、新行 12，测试后 `slx_appointment` 0 行、参数还原 24。
- MySQL：`select config_key,config_value from sys_config where config_id between 101 and 112 order by config_id` → 12 行。
- `python3 scripts/ai-gates/check_slx_config.py` → PASS。

## 未做（不能算验收通过）

- 已验证 GET/PUT 的 admin HTTP 往返与 cook 的 403；但非超管权限负向只验证了 403，未覆盖“拥有 view 无 edit”的精确角色场景。
- `@Log` 审计落库是否成功未查；无 EVD。
- 未验证 `PUT` 请求后相关业务缓存/读取方同步（当前 get 每次 selectConfigByKey 直接读库）。
- 已实现 SLA 快照策略 + 预约实体/mapper/服务提交与真实 DB 集成测试；**尚无预约提交 HTTP API**。
- 未做订单/汇款等其它阈值的使用方；未做 SC-089 的完整 HTTP/E2E 验收与 EVD。
- 本轮未改 `MATRIX.csv` 与 `ACCEPT`（仍 未执行，不能宣称通过）。
- 没有写任何 `EVD`；MATRIX-089 仍 `未执行`。未完成角色权限、审计、导出审批等 I1 其它部分。

## 下一步

1. 启动后端/前端冒烟验证 `GET/PUT /shlx/sys/params`（先确认权限码加入菜单/角色并授权），补 `EVD`/TC-089（不能伪造）；
2. 实现预约服务对 `appointment_response_hours` 的读取（创建预约时写入 SLA，不改旧记录），再执行 SC-089 的完整 TC。