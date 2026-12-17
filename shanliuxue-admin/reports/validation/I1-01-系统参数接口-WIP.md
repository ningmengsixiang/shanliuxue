# I1-01 系统参数接口与种子（WIP，未验收）

- 日期：2026-12-17
- 对应：ROADMAP-001 I1 / REQ-ADM-080 / API-SYS-PARAM-GET / API-SYS-PARAM-UPDATE / SC-089 / TC-089
- 状态：**WIP**；不可把 MATRIX-089 标成通过。

## 已做

1. `backend/script/sql/base` 与 `full` 的 `sys_config` 各新增 12 条（config_id 101–112）：预约响应/升级、订单支付超时/自动确认/评价超时、推送上限、登录锁定次数/分钟、导出行数上限、汇款复核阈值与审核工作日、AI 日成本告警阈值（空=未配置）。本地 `shanliuxue_admin` 库已执行并查询到 12 行。
2. 新业务代码（放在 `ruoyi-system` 的 system 域，符合 wiki 的「简单业务可放 ruoyi-system」）：
   - `org.dromara.system.service.ShlxSystemParamService`：白名单 12 键、`readAll`、`getValue`、`getRequiredPositiveLong`、`updateAll`（先全量校验再逐项更新；非白名单/非整数/负数拒绝；空值仅允许 `ai_daily_cost_alert`）。
   - `org.dromara.system.controller.system.ShlxSysParamController`：`GET /shlx/sys/params`（`sys:param:view`）、`PUT /shlx/sys/params`（`sys:param:edit` + `@Log` + `@RepeatSubmit`）；返回 `data.items[{paramKey,paramValue}], total`。
3. 新增 `backend/ruoyi-admin/src/test/java/org/dromara/test/ShlxSystemParamServiceTest.java`（`@Tag("dev")`，5 个测试）。
4. 新增 `scripts/ai-gates/check_slx_config.py` 接入 `run_all.sh`（base/full 12 种子一致性）。

## 验证（本地本轮）

- `mvn -q -DskipTests compile`（需 `-Duser.home=<workspace>/.build-home` 规避 AutoMapperProcessor 写 `~/.msp` 的沙箱限制）→ BUILD SUCCESS。
- `mvn ... -DskipTests=false -Dtest=ShlxSystemParamServiceTest -Dsurefire.failIfNoSpecifiedTests=false test` → `Tests run: 5, Failures: 0, Errors: 0, Skipped: 0`，BUILD SUCCESS（surefire 报告 `ruoyi-admin/target/surefire-reports/org.dromara.test.ShlxSystemParamServiceTest.txt`）。
- MySQL：`select config_key,config_value from sys_config where config_id between 101 and 112 order by config_id` → 12 行。
- `python3 scripts/ai-gates/check_slx_config.py` → PASS。

## 未做（不能算验收通过）

- 未验证 `GET/PUT /shlx/sys/params` 的 HTTP 端到端（需启动后端 + 登录/权限/验证码环境）；未验证权限负向（非有权限账号不能改）与完整审计。
- 未实现预约/订单/汇款等服务按新阈值读取参数；`SC-089` 要求的“新预约 SLA 按 12 小时、不回溯旧预约”未实现/未验证。
- 没有写任何 `EVD`；MATRIX-089 仍 `未执行`。未完成角色权限、审计、导出审批等 I1 其它部分。

## 下一步

1. 启动后端/前端冒烟验证 `GET/PUT /shlx/sys/params`（先确认权限码加入菜单/角色并授权），补 `EVD`/TC-089（不能伪造）；
2. 实现预约服务对 `appointment_response_hours` 的读取（创建预约时写入 SLA，不改旧记录），再执行 SC-089 的完整 TC。