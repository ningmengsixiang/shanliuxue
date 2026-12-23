---
project_id: shanliuxue
doc_id: API-FIELDS-REVIEW-001
doc_type: GAP
spec_version: 0.1.0
status: 已裁决
owner: 架构
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-18 | 汇总 282 operation 字段级增补草案的待评审问题（设计建议/PRD↔TDD 缺口），未冒充冻结事实
  - 0.1.1 | 2026-12-23 | 追加 1.2.0 回写注记（RF-06/12/16/17 字段、RF-19 扩展）；原文问题记录不改写
---

# API-001 字段级增补评审问题清单 API-FIELDS-REVIEW-001

范围：[API-001-FIELDS-001..008](../02-design/API-001-FIELDS-001.md) 共 8 个文件，覆盖 API-001 的 282/282 个 operation。已经脚本核对：x-api-id 唯一且全覆盖，标题中的 method/path 与 API-001 完全一致；各 operation 含请求（或查询参数）与响应字段表。

> 本清单是评审输入，不是冻结规则。增补中出现的「设计建议」必须经 CR 确认后才并入 API-001 1.1.0；未确认前不能作为验收通过依据。

## 1. 全局类型/口径

| 编号 | 问题 | 来源 | 建议处理 |
|---|---|---|---|
| RF-01 | 增补统一约定 ID 对外为 string，而 API-001 ASM-API-08/x-assumption 把 `{id}` 暂定 integer(int64)；若保留 int64，JS 侧有精度风险 | FIELDS-001 §1 / API-001 x-assumptions | 按 D-08/API-002 统一为 string；并入时同步所有 path parameter 与 `PageQuery` 示例，记 CR |
| RF-02 | 描述里多次保留「CLAR-009 未决」等旧字句，但用户 2026-12-17 已确认 17 条 CLAR 并冻结 1.0.0 | FIELDS-001..008 通用约定 | 回写前逐文件清理，引用 CLAR-REG-001 的已确认结果；不再写「未决」 |
| RF-03 | 很多枚举（sys_* status、delivery_type、appointment.source、after-sale 状态、优惠券有效期等）TDD §4.13 未列 | 多文件 §4/§9 | 文中已标「设计建议」；需统一 enum + 字典种子后回写，不把建议当冻结值 |
| RF-04 | `X-Sensitive-Token` / `X-Idempotency-Key` 只在少数通用约定说明，未逐 operation 设成 required，机器不可检查 | FIELDS 通用约定 / API-001 | 把敏感场景/状态变更场景逐 op 标 required，并补一个 x-required-headers 或检查表 |

## 2. 认证 / 用户 / 系统（FIELDS-002）

- `sys_admin_user.phone_hash` 在 DATA-001 已记为缺列；用户 360 的身份切换记录、收藏、选校、关注/粉丝无表可依；最近登录设备只能从 sys_login_log 派生（RF-05）。
- 学生/教师认证的证件有效期限（PRD 有要求）TDD 表无列；用户/教师/变更/offer 状态与 `sys_export_task.rejected`、进度列都没有字典/列（RF-06）。
- OTP scene 名、权限树按根节点分页、`sys_permission.type` 枚举是设计建议（RF-07）。

## 3. 内容（FIELDS-003/004）

- `topic.is_top`（PRD 029 要置顶）TDD 无列；`ugc_hot_spot`/`rate_hot_university` 无生效时间列（PRD 065/SC-080）；`enrollment_project` 的培养阶段无字段（RF-08）。
- API-001 无 `university_program` / `faculty_major` CRUD、无榜单/联盟 offline、无内容版本回滚 operation；`topic`/`faculty` 等上线状态没有独立 operation（RF-09）。
- PRD 023 的发布/下线生成版本快照与 TDD §3.1 的 is_current 口径不一致；转设项目两个入口页 code 枚举无文档（RF-10）。
- 无文件上传完成/回调登记 operation（只有 upload-token 与 preview）（RF-11）。

## 4. 考试 / UGC（FIELDS-005）

- TDD 无回归执行表、无 base config/翻译配置/城市配置表；`rate_rule_version` 无 updated_at（RF-12）。
- `other_test.status`、`sensitive_word.status`、审核动作枚举未给；PRD 032 生效时间无 effective_at 列（RF-13）。
- PRD 025 评论批量处置、PRD 026 敏感词导出在 TDD §5.2/API-001 无 operation（RF-14）。
- TDD §4.12 category 为 reach/target/safety，API-002 MatchTier 是 SPRINT/CORE/SAFETY，需统一；config_json 的 snake_case 在 API 改为 lowerCamel 需说明（RF-15）。

## 5. 交易 / 财务（FIELDS-006）、消息配置（FIELDS-007）、CRM/分析（FIELDS-008）

- `remittance_record` 无 record_no（现以 id 当汇款单号）；售后工单无处理记录子表（records 为设计建议）；deliveryType/coupon/points/remittance_account 状态等枚举无依据（RF-16）。
- App 配置 `home/{identity}` 只有六身份没有 PRD 064 的 default/all；TDD §5.3 的 scheduled 与 §3.1 状态枚举不一致；search/switches/invite/about 无 publish/versions 接口，PRD 069 的草稿→发布→版本无法落；缺 pushCategory、filteredCount、estimatedReachCount、message_record.channel、message_template.publishedAt、app_config_version.updatedAt 等列（RF-17）。
- `appointment.appointment_no`、leads 的 phone_hash、跟进时间、状态历史表缺失；`metricVersion` 发布接口与 analytics exports 与 sys_export_task 关系待评审；看板 key/默认筛选多为设计建议（RF-18）。
- x-extension 5 个（API-USER-CANCELLATION-LIST、API-GOODS-DELETE、API-SYS-DICT-ITEM-CREATE、API-SYS-EXPORT-TASK-CREATE、API-REMITTANCE-ACCOUNT-APP-CONFIG-GET）仍未由产品/架构确认为正式范围（RF-19）。

## 6. 下一步

1. 将本清单登记/拆为 CR 与 CLAR：CR-002 只负责字段级契约并入；RF-01/03/04 等需单独决定口径后再改 API-001 1.1.0。
2. 未决问题确认前，增补草案保持「草稿」，不修改冻结原文、不据此改 MATRIX 或宣称验收通过。


> 2026-12-20 裁决：本清单已由 [RF-RESOLUTIONS-001](RF-RESOLUTIONS-001.md) 逐项处置；本文保留为问题原始记录。

> **2026-12-23 1.2.0 回写注记**：RF-06/12/16/17 的 API 侧字段采纳已落入 API-001-FIELDS-002/005/006/007（物理 DDL 仍待 DATA-001 1.2.0）；RF-19 五个 x-extension 已纳入正式范围（API-001.yaml `x-extension-status`）。RF-01/02/03/04 已在 1.1.0/此前完成；RF-05/07/08/09/10/11/13/14/15/18 维持原裁决与 backlog，未在本版扩面。
