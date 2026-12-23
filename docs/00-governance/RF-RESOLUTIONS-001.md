---
project_id: shanliuxue
doc_id: RF-RESOLUTIONS-001
doc_type: GAP
spec_version: 0.1.0
status: 草稿
owner: 架构
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-20 | 按用户 2026-12-20「把没有的全部补全」授权，对 RF-01..19 逐项作出开发前裁决；RF-01/02 已回写
  - 0.1.1 | 2026-12-23 | 追加 API-001 1.2.0 回写状态注记（RF-06/12/16/17 API 字段、RF-19 扩展纳入；物理 DDL 待 DATA CR），不改原裁决
---

# RF-01..19 裁决记录 RF-RESOLUTIONS-001

> 本表是 [API-FIELDS-REVIEW-001](API-FIELDS-REVIEW-001.md) 的逐项裁决。用户 2026-12-20 指示在开发前把没有的全部补全；本表把仍属「设计建议」的取值定为开发前基线。涉及 1.0.0 冻结原文的，经既有 CR 流程或后续 1.2.0 增补回写；未回写的不得宣称原文已改。

> **2026-12-23 API-001 1.2.0 回写状态（用户 CR 授权）**：RF-06 证件有效期/导出 rejected·progressPercent、RF-12 时间兜底与新表候选、RF-16 售后 records、RF-17 消息/推送/配置字段与 default/all 约定，已在 API-001-FIELDS-002/005/006/007 标注采纳；RF-19 五个 x-extension 已在 API-001.yaml 标 `x-extension-status=已纳入正式范围`。**物理 DDL/数据表（RF-06/12/16/17 的列与新表）仍属 DATA-001 1.2.0 增补，本 API PR 不改 DATA 文件**；RF-09/14/17 的新增发布/批量接口仍为 P1 候选，本版未造 op。

| RF | 裁决（开发前基线） | 回写/状态 |
|---|---|---|
| RF-01 | 对外 ID 统一 **数字字符串**（pattern `^[0-9]+$`）；内部 DB BIGINT 不变。API-001 的 109 个 path-level int64 参数已改 string。 | 已实施（API-001 2026-12-20） |
| RF-02 | 以 [CLAR-REG-001](CLAR-REG-001.md) 的 17 条已确认为唯一现行结论；字段级增补中的「CLAR-xxx 未决」按已确认改。其它 1.0.0 历史快照不改字句，以 CLAR 注册表与 READINESS 最新后记为准。 | 已实施（FIELDS 001–008 清理 5 处） |
| RF-03 | 所有字段增补中标注「设计建议」的枚举值，**采纳为第一阶段枚举候选**；实现前必须集中入字典种子；未列候选的不得自行增加。 | 已实施：ENUM-001（TDD 22 枚举 + 5 辅助枚举，来源可追） |
| RF-04 | 状态变更类（POST/PUT/PATCH/DELETE）一律要求 `X-Idempotency-Key`；字段增补注明敏感访问的操作必须带 `X-Sensitive-Token`；`X-Request-Id` 可选。统一由拦截器校验。 | 已实施幂等头：148 个非 AUTH 写 operation 加 `x-required-headers` + `info.x-header-policy`，门禁强制；敏感头按字段正文标注 |
| RF-05 | 用户 360 缺少的会话/关系表不在本轮造表：身份切换、收藏、选校、关注/粉丝先返回 [] 或 null 并在 API 标注「未实现」；登录设备只用 sys_login_log 派生。作为 P1 功能缺口登记。 | 已裁决；不阻塞 I1 |
| RF-06 | 认证证件有效期、导出任务 rejected/progressPercent 等缺列：采纳增补字段 `idValidFrom/idValidUntil/rejected/progressPercent`，列入 DATA-001 下一版增补，不改 1.0.0 原文。 | 已裁决；待 1.2.0 数据增补 |
| RF-07 | OTP scene 采用字段增补的 snake_case（user_detail_sensitive/student_cert_detail/teacher_cert_detail）；权限树按根节点分页；sys_permission.type 取 menu/button/api 三枚举。 | 已裁决 |
| RF-08 | topic 的置顶使用 sort 语义（is_top 不造列）；热点/热校生效时间采纳 startAt/endAt；enrollment_project 的培养阶段不造字段，前端该项暂不展示为筛选项。 | 已裁决 |
| RF-09 | 未定义的 CRUD/offline/rollback operation 不擅自新增；用现有 PUT 状态位/status 字段实现。列入 1.2.0 接口候选，作为 P1。 | 已裁决；P1 backlog |
| RF-10 | 内容发布/下线版本快照以 PRD 023 为准：发布或下线生成 content_version 快照并保留 is_current 指针；旧 is_current=0 的解释写进实现注释/文档。 | 已裁决 |
| RF-11 | 不新增文件上传完成/回调 operation：upload-token 后客户端直传 OSS，业务创建引用 fileId 时以 OSS HEAD 校验；预览仍走 /files/{id}/preview。 | 已裁决 |
| RF-12 | 回归执行记录、base/翻译/城市配置增补表列入 1.2.0 DATA 增补；rate_rule_version.updatedAt 采用 createdAt 兜底展示，不新造列。 | 已裁决 |
| RF-13 | other_test.status、sensitive_word.status 采用设计建议；PRD 032 生效时间用 publishedAt；审核动作从字段增补枚举。 | 已裁决 |
| RF-14 | 评论批量处置、敏感词导出列入 1.2.0 接口候选；本轮不实现，不用伪接口占位。 | 已裁决；P1 backlog |
| RF-15 | TDD §4.12 category 与 API-002 MatchTier 不一致：API 以 API-002 的 SPRINT/CORE/SAFETY 为准，TDD 为逻辑层旧命名；config_json 对外 lowerCamel，入库可 snake_case，转换层兼容。 | 已裁决 |
| RF-16 | remittance record 号用 id；售后处理记录 records 为前端设计建议；deliveryType/coupon 等枚举采用字段增补候选；缺表列为 1.2.0 数据候选。 | 已裁决 |
| RF-17 | App 配置 default/all 身份、scheduled 状态、search/switches/invite/about 的发布/版本接口及缺失列：全部列入 1.2.0 增补；本阶段首版只支持六身份与 PUT 即生效，不伪称草稿发布链路。 | 已裁决；待 1.2.0 |
| RF-18 | appointmentNo 用 id 字符串兼作预约号；lead.phone_hash 等按 DATA-001 缺列登记；metricVersion 发布与 analytics exports 复用 sys_export_task；看板 key 用字段增补建议。 | 已裁决 |
| RF-19 | 5 个 x-extension（用户注销列表、商品删除、字典项新增、导出申请创建、App 汇款配置）**纳入正式范围**，保留 x-extension 标记与原因。 | 已裁决 |

## 后续回写

- 1.2.0 的延后增补统一登记在 [RF-ADDENDUM-001](RF-ADDENDUM-001.md)（未实施，待 CR）。

- 已完成：RF-01 path 参数改 string；RF-02 字段文档清理。
- 仍需在开发前文档阶段：RF-04 逐 op header 标记与门禁、RF-03 枚举字典种子、RF-06/12/16/17 的 1.2.0 数据增补表。
- 上述 1.2.0 增补未落地前，本轮不修改对应冻结原文；也不把它当作已实施事实。