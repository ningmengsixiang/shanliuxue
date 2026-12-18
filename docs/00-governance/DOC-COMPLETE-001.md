---
project_id: shanliuxue
doc_id: DOC-COMPLETE-001
doc_type: GAP
spec_version: 0.1.0
status: 草稿
owner: 文档治理
updated_at: 2026-12-18
changelog:
  - 0.1.0 | 2026-12-18 | 用户明确「目标是完整的开发文档」：建立文档补齐进度台账与完成标准；API 字段级增补进行中
---

# 完整开发文档补齐台账 DOC-COMPLETE-001

> 目标：把 1.0.0 冻结基线中仍为占位的文档细节补到「可开发、可验证」。本文是工作台账（0.1.0），不修改冻结基线。

## 1. 已满足

- 165 REQ / 174 SC / 194 TC / 194 行 MATRIX 全量覆盖；`check_coverage.py --stage docs` PASS。
- 29 份基线 md + 36 个 feature + OpenAPI 001/002 已冻结 1.0.0；结构、链接、x-api-id、API-INDEX 回链门禁 PASS。
- `docs/03-quality/MATRIX.csv` TC-089 通过，EVD-001 已登记；其余 193 条为执行阶段待办，不属于本轮「补齐文档」的先行条件。

## 2. 仍属文档缺口（本轮关闭对象）

| # | 缺口 | 现状（2026-12-18） | 关闭标准 |
|---|---|---|---|
| 1 | API-001 字段级 request/response/query 字段、必填、类型、枚举 | **已形成 282/282 字段级增补草案**：`API-001-FIELDS-001..008.md`；每 op 有标题、方法/path 与权限、请求/query 与响应字段表；覆盖率与 method/path 全量比对通过。**API-001 原文的 887 处占位仍在**（未改冻结文件，待 CR-002 批准后并入） | 全 282 op 有字段级增补（草案，待 CR-002 批准后并入）；`check_api_field_supplements.py` 强制 282/282 且 x-api-id/路径/方法校验；draft 已挡在基线外 |
| 2 | 列表筛选/搜索参数、必带请求头（X-Idempotency-Key / X-Sensitive-Token）逐接口化 | 只有 page/pageSize/sortBy/sortOrder 和通用 components 参数，未逐接口绑定 | 字段级增补中逐 op 列出；状态变更类强制幂等键、敏感类强制 sensitive token 的规则可机器检查 |
| 3 | 数据模型可执行 DDL 文档 | **已形成全量 95 表 DDL 文档草案**：DDL-001 已应用 `slx_appointment` + `sys_role`；DDL-002 覆盖剩余 84 NEW_SLX + 6 EXTEND（1327 列、138 索引；临时空库 84 CREATE 全成功，6 ALTER 中 config_value→JSON 的转数据问题已标明） | DDL-001/002 均为增补草案；待 CR-001/RF-20 评审后回写 DATA-001 与正式落库；不得当已执行 |
| 4 | 文档内陈旧「0 EVD / 194 未执行」快照 | READINESS-002 / GAP-001 已有 12-18 的后记，但正文仍为 12-17 快照 | 阅读入口注明历史快照；当前数据以 MATRIX 和 DOC-COMPLETE 为准 |

## 3. 明确不是本轮文档补齐的前置

- 193 条未执行 TC 的 EVD、产品功能实现、App 工程、CI 产品测试、PIA/法务确认、设计稿补齐：属于执行/业务依赖，不能用「文档补齐」名义宣称通过。
- 冻结基线原文不改；所有规范变更先登记 CR-REG-001，待批准后升版回写。

## 4. 进度日志

- 2026-12-18：立本台账；完成 Auth+Dashboard 9 op 的字段级契约增补 001；`check_api_field_supplements.py` 报告 9/282；CR-002 待批。
- 2026-12-18：登记 [DATA-001-DDL-001](../02-design/DATA-001-DDL-001.md)，记录已应用 slx_appointment 建表 + sys_role 扩列（仍待 CR-001 回写 DATA-001）；其余 84 张 NEW_SLX 待补。
- 2026-12-18：汇总 [API-FIELDS-REVIEW-001](API-FIELDS-REVIEW-001.md)（RF-01..19）记录增补中的设计建议与 PRD↔TDD 缺口，未当冻结规则。
- 2026-12-18：新增 [DATA-001-DDL-002](../02-design/DATA-001-DDL-002.md)：84 NEW_SLX + 6 EXTEND DDL 草案；隔离 MySQL 验证出 84 CREATE 与 5/6 ALTER 成功，config_value→JSON 数据转换失败在 vacuous table 后语句通过；13 类待评审点。
- 2026-12-18：7 个批次完成字段级增补 002–008（用户/系统/认证、内容×2、考试/UGC、交易/增长/财务、消息/配置、CRM/分析），累计 **282/282**；`check_api_field_supplements.py` 改为强制全覆盖并逐一核对 API-001 的 method/path。