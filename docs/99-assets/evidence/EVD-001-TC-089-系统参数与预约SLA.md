---
project_id: shanliuxue
doc_id: EVD-001
doc_type: EVD
spec_version: 1.0.0
status: 已记录
owner: 验证执行
updated_at: 2026-12-18
changelog:
  - 0.1.0 | 2026-12-18 | 首次登记 TC-089 系统参数与预约 SLA 验收证据
evd_id: EVD-001
tc_id: TC-089
sc_id: SC-089
req_id: REQ-ADM-080
commit: 4f08d645de1dd837a3ae2f83268d2cd9359cb43e
environment: local macOS; OpenJDK 17; MySQL 8 shanliuxue_admin; Redis db2; API base http://127.0.0.1:8085
executed_at: 2026-12-18T10:20:13+08:00
executor: lead (AI)
steps: |
  1. cd shanliuxue-admin/backend && mvn -o -q -Duser.home=<workspace>/.build-home -Dmaven.repo.local=<m2> -DskipTests package; java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8085
  2. 加密登录 admin；GET /shlx/sys/params（24）→ PUT appointment_response_hours=12（200）→ GET 读回 12
  3. cook 账号 PUT appointment_response_hours=12 → 403；admin 提交 -1 → 业务拒绝；admin PUT 24 恢复
  4. mvn -o ... -DskipTests=false -Dtest=ShlxAppointmentIntegrationTest,ShlxAppointmentServiceTest,ShlxAppointmentSlaServiceTest,ShlxSystemParamServiceTest test
  5. 查看 EVD-001-TC-089-verification.log 与 surefire 报告（IntegrationTest 真实 MySQL，旧预约提交后改 12 再提交新预约；查行并对断言，finally 清理/恢复 24）
expected: |
  admin 保存 12 后新预约 response_sla_hours=12 且 response_due_at=submitted_at+12h；此前按 24 提交的旧预约仍为 24 且 due_at 不变；cook 不能修改（403）；12 个相关测试全部通过。
actual: |
  HTTP：before=24, PUT=12 后 GET=12, cook PUT=403, -1 被拒（code 500）且未改值, PUT 24 恢复。Maven：IntegrationTest 1、AppointmentService 2、SLA 4、SystemParam 5，共 12，Failures 0 / Errors 0。集成断言旧行=24/旧 due_at=+24h，新行=12/新 due_at=+12h。测试后 slx_appointment=0 行、参数=24。
result: 通过
artifacts:
  - docs/99-assets/evidence/EVD-001-TC-089-verification.log
---

# EVD-001 — TC-089 系统参数修改后新计算按新阈值生效

- 验收场景：SC-089（BDD-ADM-089）
- 执行记录：见 [EVD-001-TC-089-verification.log](./EVD-001-TC-089-verification.log)
- 被测提交：`4f08d645de1dd837a3ae2f83268d2cd9359cb43e`
- 测试代码：[ShlxAppointmentIntegrationTest.java](/Users/wanzichanpinjingli/Desktop/shanliuxue_v2.0/shanliuxue-admin/backend/ruoyi-admin/src/test/java/org/dromara/test/ShlxAppointmentIntegrationTest.java)

说明：本证据覆盖 TC-089 的三条然后（新预约 SLA 按 12、旧预约不回溯、非有权限账号不能修改）；不改变其它未执行 TC 的状态。