# I1-01 系统参数种子（WIP，未验收）

- 日期：2026-12-17
- 对应：ROADMAP-001 I1 / REQ-ADM-080 / SC-089 / TC-089
- 提交：待下一次 commit
- 状态：**WIP**；不可把 MATRIX-089 标成通过。

## 已做

- 在 `backend/script/sql/base/ry_vue_5.X.sql` 与 `full/ry_vue_5.X.sql` 同步新增 12 条 `sys_config`（config_id 101–112）：预约响应/升级、订单支付超时/自动确认/评价超时、推送上限、登录锁定次数/分钟、导出行数上限、汇款复核阈值与审核工作日、AI 日成本告警阈值（空值=未配置）。
- 本地 `shanliuxue_admin` 库执行了这 12 条 insert，并查询到 12 行。
- 新增 `scripts/ai-gates/check_slx_config.py` 并接入 `run_all.sh`。

## 验证（本地本轮）

- `python3 scripts/ai-gates/check_slx_config.py` → PASS（12 key 在 base/full 各出现 1 次）。
- MySQL 查询 `select config_key,config_value from sys_config where config_id between 101 and 112` → 12 行均存在。

## 未做（不能算验收通过）

- 未实现系统参数读取/写入按 `REQ-ADM-080`、`SC-089`：没有 `GET/PUT` `/shlx/system/params` 专有 API（模板 SysConfig 仅通用 CRUD），没有预约等服务使用这些阈值的新逻辑，没有生效/不回溯旧预约的断言。
- 没有写任何 `EVD`；MATRIX 未改 result（仍 未执行）。
- 未完成权限/菜单/审核日志等 I1 其余部分；不能声称 I1 完成。

## 下一步

从 REQ-ADM-080/SC-089 实现系统参数接口 + 读取服务 + 单测/接口测试/TC-089/EVD；或按 ROADMAP I1 选择角色权限/审计优先。