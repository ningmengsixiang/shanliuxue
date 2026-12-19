---
project_id: shanliuxue
doc_id: ENUM-001
doc_type: GAP
spec_version: 0.1.0
status: 草稿
owner: 架构
updated_at: 2026-12-20
changelog:
  - 0.1.0 | 2026-12-20 | RF-03 枚举字典：收录 TDD §4.13 的 22 个已定义枚举与 5 个补齐的设计建议枚举
---

# 枚举字典 ENUM-001（RF-03 开发前基线）

> 依据：TDD V1.1 §4.13（已定义 22 个）；补充设计建议见 [API-001-FIELDS-002](API-001-FIELDS-002.md) §9 G-01..G-05。开发实现时：TDD 枚举为既有语义；未列候选的枚举不得自造。中文标签在字典种子中补全。

## 1. TDD §4.13 已定义枚举（22）

| 枚举 | 取值 | 说明 |
|---|---|---|
| identity | high_school / college / international / working / other / educator | 对应高中生、大学生、留学生、在职人员、其他、教育从业者 |
| user.status | normal / muted / banned | 禁言到期自动恢复 |
| cert.status | pending / approved / rejected | 驳回可重提 |
| content.status | draft / published / offline | 发布与下线均生成版本 |
| review.status | machine_pending / passed / suspected / manual_passed / taken_down / appealing / restored | 对应 7.2 内容审核状态 |
| report.status | pending / valid / invalid | 成立联动下架 |
| appeal.status | pending / approved / rejected | 已恢复 / 维持下架 |
| sensitive_word.level | block / review / replace | 拦截 / 送审 / 替换 |
| appointment.status | pending / accepted / completed / rejected / cancelled / closed | 已关闭仅后台操作 |
| order.status | pending_payment / pending_delivery / pending_receipt / pending_review / completed / cancelled | 与 App 状态机一致 |
| order.pay_channel | wechat / alipay / points | 积分兑换为 points |
| goods.status | draft / scheduled / on_shelf / off_shelf | — |
| coupon_template.status | draft / active / stopped / expired | — |
| coupon_instance.status | unused / used / expired / revoked | 已使用不可回收 |
| points_ledger.change_type | sign_in / task / exchange / adjust / freeze / unfreeze | — |
| remittance_record.status | pending / pending_recheck / confirmed / rejected | 待确认 / 待复核 / 汇款成功 / 已驳回 |
| lead.status | pending / contacted / converted / invalid | — |
| rate_rule_version.status | draft / regression / published / archived | 回归中不可发布 |
| push_task.status | draft / scheduled / sending / sent / cancelled / partial_failed | — |
| sys_export_task.status | pending_approval / queued / processing / success / failed / expired | — |
| sys_approval.status | pending / approved / rejected | 申请人与审批人分离 |
| after_sale_ticket.status | pending / processing / resolved / closed | — |

## 2. 设计建议补充枚举（RF-03 采纳为第一阶段候选）

| 枚举 | 取值 | 来源 |
|---|---|---|
| `sys_admin_user.status` / `sys_role.status` / `sys_dict.status` / `sys_dict_item.status` | enabled / disabled | FIELDS-002 §9 G-01 |
| `user_status_log.action` | mute / ban / unmute / unban | FIELDS-002 §9 G-02 |
| `teacher_profile_change.status` | pending / approved / rejected | FIELDS-002 §9 G-03 |
| `offer_wall_item.status` | pending / approved / rejected / removed | FIELDS-002 §9 G-04 |
| `sys_permission.type` | menu / button / api | FIELDS-002 §9 G-05 |

## 3. 使用规则

- 其余字段级增补正文中标「设计建议」的枚举，以该字段正文候选为准，不新增本表未列的值；缺候选的枚举实现前先补本文件。
- 该表是文档基线草案；未新增数据库表，未执行任何 DDL。
