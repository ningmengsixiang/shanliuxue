---
project_id: shanliuxue
doc_id: RF-ADDENDUM-001
doc_type: GAP
spec_version: 0.1.0
status: 草稿
owner: 架构
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-20 | 将 RF 裁决中延后到 1.2.0 的数据/接口增补统一登记（未实施）
  - 0.1.1 | 2026-12-23 | 追加部分采纳注记：A-01/A-02/A-04/A-05/A-06 的 API 字段已随 API-001 1.2.0 回写；物理列/新表与新增接口仍待 DATA/后续 CR
---

# RF 裁决后 1.2.0 增补清单 RF-ADDENDUM-001

> 依据 [RF-RESOLUTIONS-001](RF-RESOLUTIONS-001.md)。所有项**尚未实施**；1.0.0 冻结原文未改；待下一次版本变更统一 CR。不要把清单当真源已改。

> **2026-12-23 部分采纳（API-001 1.2.0）**：A-01/A-02（RF-06）、A-04（RF-16 records）、A-05/A-06（RF-17）的 **API 字段/枚举约定**已回写到 API-001-FIELDS-002/006/007；A-03/A-04 的新表与全部物理列仍待 DATA-001 1.2.0/DDL CR（本 API PR 不修改 DATA-*）。B-05 中 RF-19 五个 x-extension 已纳入正式范围；B-01/B-02/B-03/B-04 等新增接口仍为候选，本版未新增。

## 1. 数据模型候选（未执行 DDL）

| 编号 | 对象 | 增补 | 来源 |
|---|---|---|---|
| A-01 | `student_certification` / `teacher_certification` | `id_valid_from DATE`、`id_valid_until DATE` | RF-06 |
| A-02 | `sys_export_task` | 允许 status=`rejected`；`progress_percent TINYINT` | RF-06 |
| A-03 | 回归/规则配置 | `rate_rule_regression_run`、`rate_rule_base_config`、`translation_config`、`city_config` 新表候选 | RF-12 |
| A-04 | 售后 | 售后处理记录 `after_sale_record` 新表候选 | RF-16 |
| A-05 | 消息/配置 | `message_record.channel`、`message_template.published_at`、`app_config_version.updated_at`、`push_task.filtered_count`、`push_task.estimated_reach_count`、`push_task.push_category` | RF-17 |
| A-06 | App 配置 | `home/{identity}` 支持 `default/all` 的枚举/接口约定 | RF-17 |
| A-07 | 线索 | `lead.phone_hash`、`lead.last_follow_at`、lead 状态历史表候选 | RF-18 |

## 2. 接口候选（未新增）

| 编号 | 操作 | 来源 |
|---|---|---|
| B-01 | `university_program` / `faculty_major` CRUD；榜单/联盟 offline；内容版本回滚 | RF-09（P1） |
| B-02 | 评论批量处置；敏感词导出 | RF-14（P1） |
| B-03 | search/switches/invite/about 的 publish/versions 接口；app config scheduled 状态 | RF-17 |
| B-04 | metricVersion 发布接口；analytics exports 与 sys_export_task 复用关系 | RF-18 |
| B-05 | `/auth/otp` scene 表、权限树分页、x-extension 5 个（已纳入正式范围，仍待 schema 补） | RF-07/RF-19 |

## 3. 使用规则

- 这些条目是 1.2.0 的待办输入；禁止在本版实现时假称已存在。
- 如与冻结 1.0.0 冲突，必须按 CR-REG-001 立 CR、改 doc + 升版本 + 回归。
- `RF-04` 的敏感头逐 op 标记暂无自动清单，按字段级增补正文的「需 X-Sensitive-Token」文字执行。
