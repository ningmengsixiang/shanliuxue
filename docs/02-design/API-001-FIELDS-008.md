---
project_id: shanliuxue
doc_id: API-001-FIELDS-008
doc_type: API-FIELDS
spec_version: 1.0.0
status: 已批准
owner: 架构
updated_at: 2026-12-18
changelog:
  - 0.1.0 | 2026-12-18 | 预约 5 + 线索 5 + 数据看板 10 共 20 个 operation 字段级契约增补；未改冻结 API-001 原文，待 CR-002 并入
---

# API-001 字段级契约增补 008：预约、线索与数据看板

> 配合 [API-001.yaml](API-001.yaml) 1.0.0 使用的字段级补充草案。冻结基线原文不改；待 [CR-002](../../docs/00-governance/CR-REG-001.md) 批准后并入 API-001 下一版。
> 范围：**API-APPOINTMENT-LIST、API-APPOINTMENT-GET、API-APPOINTMENT-REASSIGN、API-APPOINTMENT-CLOSE、API-APPOINTMENT-REMIND、API-LEAD-LIST、API-LEAD-GET、API-LEAD-ASSIGN、API-LEAD-FOLLOW、API-LEAD-STATUS-UPDATE、API-ANALYTICS-OVERVIEW-GET、API-ANALYTICS-USERS-GET、API-ANALYTICS-CONTENT-GET、API-ANALYTICS-APPOINTMENTS-GET、API-ANALYTICS-TRADE-GET、API-ANALYTICS-COMMUNITY-GET、API-ANALYTICS-REMITTANCE-GET、API-ANALYTICS-TEACHERS-GET、API-METRIC-DEFINITION-LIST、API-ANALYTICS-EXPORT-CREATE**（20/282）。
> 依据：[PRD-002-admin.md](../01-requirements/PRD-002-admin.md) §3.7（REQ-ADM-039–042）与 §3.14（REQ-ADM-070–073）；[TDD V1.1](../../闪留学运营管理端技术方案与开发规格_TDD_V1.1.md) §4.7、§4.11、§4.13、§5.1、§5.2；[DATA-001.md](DATA-001.md) §6。

## 1. 通用约定（本批）

- 响应包络沿用 API-001：单对象/动作使用 `R<T>`（`code`、`msg`、`data`，可选 `requestId`）；列表使用 `TableDataInfo`（`code`、`msg`、`rows`、`total`，可选 `requestId`）。成功 `code` 暂按 200（CLAR-009 已确认），错误使用 `ErrorResponse` 与 TDD §5.4 错误码。
- JSON 字段 lowerCamelCase。ID 一律 string（内部 BIGINT/雪花 ID，TDD §4.1）；`date-time` 为带时区 ISO 8601 字符串（例 `2026-12-18T10:00:00+08:00`）；仅聚合到日的用 `date`（`YYYY-MM-DD`，Asia/Shanghai 日界）。
- 金额为 `number`，单位人民币元（CNY，另在字段说明逐项注明），保留两位小数（TDD §4.1：DECIMAL(12,2)）；比率用 0–1 的 `number`，四位小数；计数为 integer≥0。枚举使用 TDD §4.13 的英文编码，中文仅作说明。
- 「必填=是」表示成功响应必有该键 / 请求必传；标 `string\|null` 或说明“可空”的字段可能为 `null`。未列 `nullable` 的字段按 FIELDS-001 的约定可缺省或为 null。
- 请求头：全部接口需 `Authorization: Bearer <accessToken>`；状态变更类写接口按 TDD §5.1 必须带 `X-Idempotency-Key`；需要二次验证时带 `X-Sensitive-Token`（TDD §3.2）。
- 分页：列表统一继承 API-001 的 `PageQuery`（§2.1）：`page` 从 1 开始（默认 1）、`pageSize` 1–100（默认 20）、`sortBy`、`sortOrder`（asc 或 desc）。各列表只列业务筛选与 sortBy 白名单；筛选参数未注明均可选，多个条件按 AND。
- 时间区间统一 `dateFrom` 含起点、`dateTo` 含终点；`date-time` 参数按带时区 ISO 8601 传。
- 脱敏：手机号、姓名、证件号等按 TDD §3.3 在序列化层脱敏；本批响应不返回 `*_cipher`、`*_hash` 或明文，敏感明文需二次验证并留痕（TDD §3.3、DATA-001 §6.1、NFR-007）。
- 看板 `metricVersion` 取 `metric_def.version`；聚合指标每日 03:00 更新到 `metric_daily`，待办类实时（REQ-ADM-073、NFR-002）。凡写「设计建议」的字段、枚举或口径均不是 1.0.0 冻结事实，正式值待评审。

## 2. 共享对象

### 2.1 PageQuery（沿用 API-001）

API-001 `components.schemas.PageQuery`（对应 `Page`/`PageSize`/`SortBy`/`SortOrder` 四个 query 参数）的字段如下；本文件不另造分页结构。各列表的“查询参数”表省略这 4 个公共参数。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `page` | integer | 否 | 页码，≥1，默认 1（TDD §5.1） |
| `pageSize` | integer | 否 | 每页条数，1–100，默认 20（TDD §5.1） |
| `sortBy` | string | 否 | 各列表 §3 的 sortBy 白名单 |
| `sortOrder` | string | 否 | `asc` 或 `desc` |

### 2.2 预约共享对象

#### 2.2.1 AppointmentStatus 与 AppointmentSource

`AppointmentStatus`（string 枚举，TDD §4.13）：`pending` 待处理、`accepted` 已接受、`completed` 已完成、`rejected` 已拒绝、`cancelled` 已取消、`closed` 已关闭（仅后台操作）。

`AppointmentSource`：TDD §4.13 未冻结 `appointment.source` 枚举，PRD REQ-ADM-039 只列四类中文来源。**设计建议**编码：`report` 报告、`teacher_profile` 名师主页、`university_detail` 院校详情、`other` 其他；正式编码以字典为准，待评审。

#### 2.2.2 StudentBrief

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId` | string | 是 | `app_user.id` |
| `nickname` | string | 是 | `app_user.nickname`，≤50 |
| `avatarFileId` | string\|null | 否 | `app_user.avatar_file_id` |
| `phoneMask` | string\|null | 否 | `app_user.phone_mask`（已脱敏）；不得返回明文手机号 |
| `identity` | string\|null | 否 | `app_user.identity`；TDD §4.13 六值 |

#### 2.2.3 TeacherBrief

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `teacherId` | string | 是 | `appointment.teacher_id`（老师主键） |
| `userId` | string\|null | 否 | `teacher_profile.user_id` |
| `realName` | string | 是 | `teacher_profile.real_name`，≤50 |
| `avatarFileId` | string\|null | 否 | 取 `app_user.avatar_file_id` |
| `city` | string\|null | 否 | `teacher_profile.city`，≤50 |
| `titleCodes` | string[] | 是 | `teacher_profile.title_codes` JSON；可为 [] |
| `responseRate` | number\|null | 否 | `teacher_profile.response_rate`（DECIMAL(5,2) 原值） |
| `avgResponseSeconds` | integer\|null | 否 | `teacher_profile.avg_response_seconds` |

#### 2.2.4 AppointmentListItem（预约列表行）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `appointment.id`；路径 `{id}` 同值 |
| `appointmentNo` | string | 是 | 预约号（PRD REQ-ADM-039 列表字段）。**设计建议**：TDD `appointment` 表无 `appointment_no` 列，建议对外返回 id 的字符串或按规则发号；编号规则待评审 |
| `student` | StudentBrief | 是 | 学生（脱敏，§2.2.2） |
| `teacher` | TeacherBrief | 是 | 当前老师（§2.2.3） |
| `expectedTime` | string(date-time) | 是 | `appointment.expected_time`，期望咨询时间 |
| `source` | string | 是 | `appointment.source`；来源取值见 §2.2.1 |
| `submittedAt` | string(date-time) | 是 | `appointment.submitted_at`，提交时间 |
| `firstResponseAt` | string(date-time)\|null | 否 | `appointment.first_response_at`；null = 尚未响应 |
| `status` | AppointmentStatus | 是 | `appointment.status`（TDD §4.13） |
| `isTimeout` | boolean | 是 | 是否超时：待处理且已过 24 小时响应时限（REQ-ADM-041） |
| `slaLevel` | string | 是 | **设计建议**枚举：`normal` 未超时、`warning` 超 24 小时标黄、`overdue` 超 48 小时标红（REQ-ADM-041） |
| `reassignCount` | integer | 是 | `appointment.reassign_count` |
| `updatedAt` | string(date-time) | 是 | `appointment.updated_at` |

#### 2.2.5 AppointmentLogItem

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `appointment_log.id` |
| `action` | string | 是 | `appointment_log.action` 原值；TDD 未冻结枚举。**设计建议**常用值：`submitted`、`accepted`、`reassigned`、`closed`、`reminded`、`completed`、`rejected`、`cancelled` |
| `operatorType` | string | 是 | `appointment_log.operator_type`；**设计建议**值：`student`、`teacher`、`admin`、`system` |
| `operatorId` | string\|null | 否 | `appointment_log.operator_id` |
| `operatorName` | string\|null | 否 | 展示名（关联查询，**设计建议**；TDD 表无此列） |
| `remark` | string\|null | 否 | `appointment_log.remark`，≤255 |
| `createdAt` | string(date-time) | 是 | `appointment_log.created_at` |

#### 2.2.6 TeacherDetail（预约详情里的老师资料）

在 `TeacherBrief`（§2.2.3）全部字段基础上追加：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `educationExperience` | string\|null | 否 | `teacher_profile.education_experience` |
| `workStartYear` | integer\|null | 否 | `teacher_profile.work_start_year` |
| `expertStages` | string[] | 是 | `teacher_profile.expert_stages` JSON；可为 [] |
| `expertCountries` | string[] | 是 | `teacher_profile.expert_countries` JSON；可为 [] |
| `expertUniversities` | string[] | 是 | `teacher_profile.expert_universities` JSON；可为 [] |
| `expertBusiness` | string[] | 是 | `teacher_profile.expert_business` JSON；可为 [] |
| `intro` | string\|null | 否 | `teacher_profile.intro` |
| `tagCodes` | string[] | 是 | `teacher_profile.tag_codes` JSON；可为 [] |
| `bookingEnabled` | boolean | 是 | `teacher_profile.booking_enabled` |
| `certifiedAt` | string(date-time)\|null | 否 | `teacher_profile.certified_at` |

#### 2.2.7 AppointmentDetail（预约详情）

`AppointmentDetail` 复用 `AppointmentListItem`（§2.2.4）全部字段，其中 `teacher` 换为 `TeacherDetail`（§2.2.6），并追加：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `identityType` | string\|null | 否 | `appointment.identity_type`；TDD §4.13 identity 六值 |
| `schoolName` | string\|null | 否 | `appointment.school_name`，≤100 |
| `grade` | string\|null | 否 | `appointment.grade`，≤50 |
| `languageScoreText` | string\|null | 否 | `appointment.language_score_text`，≤50 |
| `academicScoreText` | string\|null | 否 | `appointment.academic_score_text`，≤50 |
| `schoolScore` | number\|null | 否 | `appointment.school_score`，DECIMAL(6,2)，最多两位小数 |
| `targetCountries` | string[] | 是 | `appointment.target_countries` JSON；可为 [] |
| `degree` | string\|null | 否 | `appointment.degree`，≤50 |
| `targetUniversities` | string[] | 是 | `appointment.target_universities` JSON；可为 [] |
| `major` | string\|null | 否 | `appointment.major`，≤100 |
| `budget` | string\|null | 否 | `appointment.budget`，≤50 |
| `expectedSlot` | string\|null | 否 | `appointment.expected_slot`，≤20 |
| `acceptedAt` | string(date-time)\|null | 否 | `appointment.accepted_at` |
| `completedAt` | string(date-time)\|null | 否 | `appointment.completed_at` |
| `reason` | string\|null | 否 | `appointment.reason`，≤255；关闭或拒绝原因 |
| `logs` | AppointmentLogItem[] | 是 | `appointment_log` 状态历史，按 `createdAt` 升序；可为 [] |
| `teacher` | TeacherDetail | 是 | 覆盖 `AppointmentListItem.teacher`，补充 §2.2.6 老师资料 |

### 2.3 线索共享对象

#### 2.3.1 LeadStatus 与 LeadSource

`LeadStatus`（string 枚举，TDD §4.13）：`pending` 待处理、`contacted` 已联系、`converted` 已转化、`invalid` 无效。

`LeadSource`：TDD §4.13 未冻结 `lead.source` 枚举，PRD REQ-ADM-042 只列三类中文来源。**设计建议**编码：`credit_project` 学分转化、`enrollment_project_cs` 招生项目客服、`service_plan` 服务方案；正式编码以字典为准，待评审。

#### 2.3.2 LeadListItem（线索列表行）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `lead.id` |
| `name` | string | 是 | `lead.name`，≤50 |
| `phoneMask` | string\|null | 否 | `lead.phone_mask`（≤20，已脱敏）；不返回 `phone_cipher`、`phone_hash` |
| `targetUniversity` | string\|null | 否 | `lead.target_university`，≤150 |
| `source` | string | 是 | `lead.source`，见 §2.3.1 的 **设计建议**编码 |
| `sourceId` | string\|null | 否 | `lead.source_id`（来源业务对象 ID） |
| `status` | LeadStatus | 是 | `lead.status`（TDD §4.13） |
| `assigneeId` | string\|null | 否 | `lead.assignee_id`（跟进人管理员 ID） |
| `assigneeName` | string\|null | 否 | 跟进人姓名（关联查询，**设计建议**；TDD 表无此列） |
| `lastFollowAt` | string(date-time)\|null | 否 | 最近跟进时间（PRD REQ-ADM-042）；TDD `lead` 无此列，**设计建议**取 `lead_follow` 最新 `created_at` 聚合 |
| `nextFollowAt` | string(date-time)\|null | 否 | 最近一条 `lead_follow.next_follow_at` |
| `contactedAt` | string(date-time)\|null | 否 | `lead.contacted_at` |
| `convertedAt` | string(date-time)\|null | 否 | `lead.converted_at` |
| `isOverdue` | boolean | 是 | 超过 48 小时未联系（PRD REQ-ADM-042）：`status=pending` 且 `contacted_at` 为空且距 `created_at` 超过 48 小时（**设计建议**的实时派生） |
| `createdAt` | string(date-time) | 是 | `lead.created_at` |
| `updatedAt` | string(date-time) | 是 | `lead.updated_at` |

#### 2.3.3 LeadFollowItem

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `lead_follow.id` |
| `leadId` | string | 是 | `lead_follow.lead_id` |
| `operatorId` | string | 是 | `lead_follow.operator_id` |
| `operatorName` | string\|null | 否 | 操作人姓名（关联查询，**设计建议**） |
| `content` | string | 是 | `lead_follow.content`，≤500 |
| `nextFollowAt` | string(date-time)\|null | 否 | `lead_follow.next_follow_at` |
| `createdAt` | string(date-time) | 是 | `lead_follow.created_at` |

#### 2.3.4 LeadDetail（线索详情）

`LeadDetail` 复用 `LeadListItem`（§2.3.2）全部字段，并追加：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `remark` | string\|null | 否 | `lead.remark`，≤500 |
| `follows` | LeadFollowItem[] | 是 | `lead_follow` 跟进记录，按 `createdAt` 倒序；可为 [] |

### 2.4 数据看板共享对象

#### 2.4.1 AnalyticsQuery（7 个看板 GET 共用查询参数）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `dateFrom` | string(date) | 否 | 起始日（含）；默认 = `dateTo` 往前 6 天（**设计建议**，Asia/Shanghai 日界） |
| `dateTo` | string(date) | 否 | 截止日（含）；默认当天（**设计建议**） |
| `identity` | string | 否 | 身份；TDD §4.13 六值：`high_school`、`college`、`international`、`working`、`other`、`educator` |
| `channel` | string | 否 | 渠道编码（`app_user.register_channel`，取值以字典为准） |
| `granularity` | string | 否 | `day`、`week`、`month`，默认 `day`（**设计建议**） |

`dateFrom` 晚于 `dateTo` 时建议返回 40001（**设计建议**）。NFR-014 的日期、身份、渠道三基础维度即由本节 4 个参数承载。

#### 2.4.2 Drilldown

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `path` | string | 是 | 前端明细列表路径或标识（如 `/shlx/appointments`）；点击下钻跳转（SC-085） |
| `query` | object<string,string> | 否 | 预置筛选参数；键名与对应列表查询参数同名（如 `status`、`isTimeout`） |

#### 2.4.3 MetricCard

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `key` | string | 是 | 本看板的指标 key；必含 key 见 §3.11–§3.18 |
| `label` | string | 是 | 卡片名称（中文展示文案） |
| `value` | number | 是 | 指标值；非负计数 integer、金额 CNY 两位小数或比率 0–1，见 key 表 |
| `unit` | string | 是 | **设计建议**枚举：`count`、`cny`、`ratio`、`seconds`、`hours` |
| `compareValue` | number\|null | 否 | 上一周期同指标值；`compare=false` 或无可比数据时 null |
| `compareRate` | number\|null | 否 | 环比变化率 `(value−compareValue)/compareValue`（0–1）；上期为 0 时 null |
| `drilldown` | Drilldown\|null | 否 | 点击跳转的明细参数，见 §2.4.2；无对应明细时 null |

#### 2.4.4 TrendPoint

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `date` | string(date) | 是 | 该趋势点的日期（按 granularity 的桶起点）；Asia/Shanghai |
| `values` | object<string,number> | 是 | key 同卡片 key（如 `newUsers`），value 同口径；缺数可缺 key |
| `compareValues` | object<string,number>\|null | 否 | 上期同位置对比值；无环比时 null |

#### 2.4.5 DistributionItem

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `key` | string | 是 | 维度值（如 status、identity 的原值） |
| `label` | string | 是 | 维度中文名 |
| `value` | number | 是 | 该维度计数或金额（按所属看板卡片口径） |
| `ratio` | number\|null | 否 | 占比 0–1 |
| `drilldown` | Drilldown\|null | 否 | 明细跳转参数 |

#### 2.4.6 RankingItem

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `rank` | integer | 是 | 名次，从 1 开始 |
| `id` | string | 是 | 被排行对象 ID |
| `name` | string | 是 | 被排行对象名称 |
| `value` | number | 是 | 排行依据的指标值 |
| `unit` | string\|null | 否 | 同 §2.4.3 的 `unit` 取值 |
| `drilldown` | Drilldown\|null | 否 | 明细跳转参数 |

#### 2.4.7 BoardBase（看板响应公共顶层）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `metricVersion` | string | 是 | 看板展示的口径版本，取 `metric_def.version`（REQ-ADM-073、SC-086） |
| `dateFrom` | string(date) | 是 | 实际生效起始日 |
| `dateTo` | string(date) | 是 | 实际生效截止日 |
| `compare` | CompareRange\|null | 否 | 环比区间（等长上一周期，**设计建议**）；无对比时为 null |
| `updatedAt` | string(date-time) | 是 | 看板数据最近聚合时间；聚合指标每日 03:00 更新（REQ-ADM-073） |
| `cards` | MetricCard[] | 是 | 指标卡；各看板的必含 key 见 §3.11–§3.18 |
| `trend` | TrendPoint[] | 是 | 按 `granularity` 的趋势；可为 [] |

`CompareRange`：`dateFrom`（string(date)，必填）、`dateTo`（string(date)，必填）。

#### 2.4.8 BoardBase 的响应取用规则

§3.11–§3.18 的“响应 data”均 = `BoardBase` 顶层字段 + 该节追加字段。各看板的 `cards` 必须按下表枚举的 key 返回（顺序同 PRD 分节顺序）；`trend.values` 的 key 与 `cards.key` 一致。

### 2.5 MetricDefinition

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `metric_def.id` |
| `metricKey` | string | 是 | `metric_def.metric_key`，≤64 |
| `name` | string | 是 | `metric_def.name`，≤100 |
| `formula` | string | 是 | `metric_def.formula`，≤500 |
| `sourceTables` | string | 是 | `metric_def.source_tables`，≤255 |
| `granularity` | string | 是 | `metric_def.granularity`，≤20 |
| `owner` | string | 是 | `metric_def.owner`，≤50 |
| `version` | string | 是 | `metric_def.version`，≤20（看板 `metricVersion` 同源） |
| `confirmedBy` | string\|null | 否 | `metric_def.confirmed_by` |
| `confirmedAt` | string(date-time)\|null | 否 | `metric_def.confirmed_at` |
| `updatedAt` | string(date-time) | 是 | `metric_def.updated_at` |
| `isLatest` | boolean | 是 | 是否该 metricKey 的最新版本（**设计建议**的派生字段） |

### 2.6 ExportTaskCreated

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `taskId` | string | 是 | `sys_export_task.id` |
| `status` | string | 是 | TDD §4.13：`pending_approval`、`queued`、`processing`、`success`、`failed`、`expired` |
| `requiresApproval` | boolean | 是 | 是否需审批（REQ-ADM-078；含 S2 及以上字段必须审批） |
| `approvalId` | string\|null | 否 | 审批单 `sys_approval.id`；不需要审批时 null |
| `fileName` | string\|null | 否 | `sys_export_task.file_name` |
| `totalRows` | integer\|null | 否 | 预计或已导出行数；未计算时 null |
| `expiresAt` | string(date-time)\|null | 否 | 文件过期时间（24 小时有效，DATA-001 §6.2） |
| `createdAt` | string(date-time) | 是 | 任务创建时间 |

## 3. 逐 operation 字段

### 3.1 API-APPOINTMENT-LIST — GET /shlx/appointments（crm:appointment:view，需登录）

> 追溯：REQ-ADM-039、REQ-ADM-041；SC-069、SC-025。

**请求参数（查询参数）**：`PageQuery`（§2.1）+ 下表，全部可选、AND 组合。**请求体**：无。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `status` | AppointmentStatus | 否 | 预约状态（§2.2.1；TDD §4.13） |
| `source` | AppointmentSource | 否 | 来源（§2.2.1，**设计建议**编码） |
| `teacherId` | string | 否 | 老师 ID（`appointment.teacher_id`） |
| `studentId` | string | 否 | 学生用户 ID（`appointment.student_id`） |
| `identityType` | string | 否 | 学生身份；TDD §4.13 identity 六值 |
| `keyword` | string | 否 | **设计建议**：预约号、学生昵称、老师姓名模糊搜索 |
| `isTimeout` | boolean | 否 | 是否超时（REQ-ADM-041 要求支持筛选“已超时”） |
| `slaLevel` | string | 否 | **设计建议**：`normal`、`warning`、`overdue`（24h/48h 阈值） |
| `submittedFrom` | string(date-time) | 否 | 提交时间 ≥（含） |
| `submittedTo` | string(date-time) | 否 | 提交时间 ≤（含） |
| `expectedTimeFrom` | string(date-time) | 否 | 期望咨询时间 ≥（含） |
| `expectedTimeTo` | string(date-time) | 否 | 期望咨询时间 ≤（含） |

`sortBy` 白名单：`updatedAt`（默认，倒序；PRD §4.2 列表页默认按最近更新时间倒序）、`submittedAt`、`expectedTime`、`firstResponseAt`、`status`、`reassignCount`。

**响应 data（`TableDataInfo` 分页）**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `rows` | AppointmentListItem[] | 是 | 当前页；行字段见 §2.2.4 |
| `total` | integer | 是 | 符合筛选条件的总条数 |

外层 `code`、`msg` 按 API-001 通用约定；`pageSize` 超过 100 由 API-001 参数约束拒绝。

### 3.2 API-APPOINTMENT-GET — GET /shlx/appointments/{id}（crm:appointment:view，需登录）

> 追溯：REQ-ADM-039；SC-069。

**路径参数**：`id`（string，必填，`appointment.id`）。**请求参数（查询参数）**：无。**请求体**：无。

**响应 data（`AppointmentDetail`）**：在 `AppointmentListItem`（§2.2.4）基础上，`teacher` 换为 `TeacherDetail`（§2.2.6），并追加 §2.2.7 的全部字段（含预约表单字段、`logs` 状态历史、老师资料）。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| 继承字段 | AppointmentListItem | 是 | `id`、`appointmentNo`、`student`、`expectedTime`、`source`、`submittedAt`、`firstResponseAt`、`status`、`isTimeout`、`slaLevel`、`reassignCount`、`updatedAt` 等全部字段 |
| `teacher` | TeacherDetail | 是 | 覆盖 `AppointmentListItem.teacher`（§2.2.6） |
| `identityType`、`schoolName`、`grade`、`languageScoreText`、`academicScoreText`、`schoolScore`、`targetCountries`、`degree`、`targetUniversities`、`major`、`budget`、`expectedSlot`、`acceptedAt`、`completedAt`、`reason`、`logs` | 见 §2.2.7 | 见 §2.2.7 | 预约表单全部字段与 `appointment_log` 状态历史（按 `createdAt` 升序） |

### 3.3 API-APPOINTMENT-REASSIGN — POST /shlx/appointments/{id}/reassign（crm:appointment:update，需登录）

> 追溯：REQ-ADM-040；SC-026。

**路径参数**：`id`（string，必填，`appointment.id`）。

**请求体（application/json，required）**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `teacherId` | string | 是 | 新老师 ID（同 `appointment.teacher_id`）；须为新旧不同、已认证且可接单的老师（**设计建议** `booking_enabled=1`） |
| `reason` | string | 是 | 改派原因，1–255 字（PRD REQ-ADM-040 “填写原因”；`appointment_log.remark VARCHAR(255)`） |
| `notify` | boolean | 否 | 是否通知原老师和新老师，默认 true（**设计建议**；PRD 要求双方收到通知） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `appointmentId` | string | 是 | `appointment.id` |
| `status` | AppointmentStatus | 是 | 状态保持 `pending`（SC-026） |
| `teacherId` | string | 是 | 改派后的老师 ID |
| `previousTeacherId` | string\|null | 否 | 原老师 ID |
| `reassignCount` | integer | 是 | 改派后 `appointment.reassign_count`（原值 +1，SC-026） |
| `reassignedAt` | string(date-time) | 是 | 本次改派时间 |
| `logId` | string | 是 | 新增 `appointment_log.id` |
| `notified` | boolean | 是 | 是否已发送双方通知 |

约束：仅 `status=pending` 可改派，否则按 TDD §5.4 返回 40901（**设计建议**）；同事务更新 `teacher_id`、`reassign_count` 并写 `appointment_log`。

### 3.4 API-APPOINTMENT-CLOSE — POST /shlx/appointments/{id}/close（crm:appointment:update，需登录）

> 追溯：REQ-ADM-040；SC-026。

**路径参数**：`id`（string，必填，`appointment.id`）。

**请求体（application/json，required）**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `reason` | string | 是 | 关闭原因，1–255 字（PRD REQ-ADM-040 要求必须填写原因；`appointment.reason` ≤255） |
| `closeType` | string | 否 | **设计建议**分类：`no_response_48h`（48 小时未响应）、`invalid`（无效预约）、`other` |
| `notifyStudent` | boolean | 否 | 是否通知学生，默认 true（PRD “必须通知学生”） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `appointmentId` | string | 是 | `appointment.id` |
| `status` | AppointmentStatus | 是 | 固定 `closed` |
| `closeType` | string\|null | 否 | 本次关闭分类 |
| `reason` | string | 是 | 已保存的关闭原因 |
| `closedAt` | string(date-time) | 是 | 关闭时间 |
| `notified` | boolean | 是 | 是否已通知学生 |
| `logId` | string | 是 | 新增 `appointment_log.id` |

约束：**设计建议**仅待处理/已接受（非终态）可关闭，终态返回 40901；关闭后不可重新打开（如要恢复需另行评审）。`status=closed` 为 TDD §4.13 “已关闭仅后台操作”。

### 3.5 API-APPOINTMENT-REMIND — POST /shlx/appointments/{id}/remind（crm:appointment:update，需登录）

> 追溯：REQ-ADM-041；SC-025。

**路径参数**：`id`（string，必填，`appointment.id`）。

**请求体（application/json）**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `channels` | string[] | 否 | 通知渠道，元素取 `inbox` 或 `push`（**设计建议**枚举）；默认两者都发（PRD：站内信 + 推送） |
| `remark` | string | 否 | 催办备注，≤255（`appointment_log.remark`） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `appointmentId` | string | 是 | `appointment.id` |
| `remindedAt` | string(date-time) | 是 | 本次催办时间 |
| `remindCountToday` | integer | 是 | 本次操作后该预约当日已催办次数（上限 1，REQ-ADM-041） |
| `channels` | string[] | 是 | 实际发送渠道 |
| `nextRemindableAt` | string(date-time)\|null | 否 | 次日可再次催办时间（**设计建议**） |
| `notified` | boolean | 是 | 是否发送成功 |
| `logId` | string | 是 | 新增 `appointment_log.id` |

约束：每次预约每日最多 1 次（REQ-ADM-041），超限拒绝（错误码按 TDD §5.4 选择）；**设计建议**仅 `status=pending` 可催办，且催办不改变预约状态。

### 3.6 API-LEAD-LIST — GET /shlx/leads（crm:lead:view，需登录）

> 追溯：REQ-ADM-042；SC-027。

**请求参数（查询参数）**：`PageQuery`（§2.1）+ 下表，全部可选、AND 组合。**请求体**：无。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `status` | LeadStatus | 否 | 线索状态（§2.3.1；TDD §4.13） |
| `source` | LeadSource | 否 | 来源（§2.3.1，**设计建议**编码） |
| `assigneeId` | string | 否 | 跟进人管理员 ID |
| `unassigned` | boolean | 否 | **设计建议**：true 仅看未分配线索 |
| `isOverdue` | boolean | 否 | 超过 48 小时未联系（REQ-ADM-042） |
| `keyword` | string | 否 | **设计建议**：姓名、目标院校模糊搜索 |
| `phone` | string | 否 | **设计建议**：手机号精确匹配；DATA-001 §6.1 已标注 `lead.phone_hash` 在 TDD 缺列、检索方案待评审，未落列前不可用 |
| `createdFrom` | string(date-time) | 否 | 创建时间 ≥（含） |
| `createdTo` | string(date-time) | 否 | 创建时间 ≤（含） |

`sortBy` 白名单：`updatedAt`（默认，倒序）、`createdAt`、`lastFollowAt`、`nextFollowAt`。

**响应 data（`TableDataInfo` 分页）**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `rows` | LeadListItem[] | 是 | 当前页；行字段见 §2.3.2 |
| `total` | integer | 是 | 符合筛选条件的总条数 |

### 3.7 API-LEAD-GET — GET /shlx/leads/{id}（crm:lead:view，需登录）

> 追溯：REQ-ADM-042；SC-027。

**路径参数**：`id`（string，必填，`lead.id`）。**请求参数（查询参数）**：无。**请求体**：无。

**响应 data（`LeadDetail`）**：复用 `LeadListItem`（§2.3.2）全部字段，并追加 §2.3.4 的 `remark`、`follows`。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| 继承字段 | LeadListItem | 是 | §2.3.2 的 16 个字段（含 `phoneMask`、`lastFollowAt`、`isOverdue` 等） |
| `remark` | string\|null | 否 | `lead.remark`，≤500 |
| `follows` | LeadFollowItem[] | 是 | 按 `createdAt` 倒序的跟进记录（§2.3.3）；可为 [] |

### 3.8 API-LEAD-ASSIGN — POST /shlx/leads/{id}/assign（crm:lead:update，需登录）

> 追溯：REQ-ADM-042；SC-027。

**路径参数**：`id`（string，必填，`lead.id`）。

**请求体（application/json，required）**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `assigneeId` | string | 是 | 新跟进人（`sys_admin_user.id`；须为启用且有线索跟进权限的管理员，**设计建议**） |
| `reason` | string | 否 | 分配说明，≤255 |
| `notify` | boolean | 否 | 是否站内通知新跟进人，默认 true（**设计建议**） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `leadId` | string | 是 | `lead.id` |
| `assigneeId` | string | 是 | 新的跟进人 ID |
| `assigneeName` | string\|null | 否 | 跟进人姓名（**设计建议**：关联查询） |
| `previousAssigneeId` | string\|null | 否 | 原跟进人 ID |
| `status` | LeadStatus | 是 | 线索状态不变（分配不改状态，**设计建议**） |
| `assignedAt` | string(date-time) | 是 | 分配时间 |
| `notified` | boolean | 是 | 是否已通知 |

### 3.9 API-LEAD-FOLLOW — POST /shlx/leads/{id}/follow（crm:lead:update，需登录）

> 追溯：REQ-ADM-042；SC-027。

**路径参数**：`id`（string，必填，`lead.id`）。

**请求体（application/json，required）**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `content` | string | 是 | 跟进内容，1–500 字（`lead_follow.content VARCHAR(500)`） |
| `nextFollowAt` | string(date-time) | 否 | 下次跟进时间（`lead_follow.next_follow_at`） |
| `status` | LeadStatus | 否 | **设计建议**：同事务更新线索状态（等价 API-LEAD-STATUS-UPDATE）；对应 SC-027 “添加跟进并改为已联系” |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `follow` | LeadFollowItem | 是 | 新建跟进记录（§2.3.3） |
| `status` | LeadStatus | 是 | 最新线索状态 |
| `statusChangedAt` | string(date-time)\|null | 否 | 仅随单改状态时返回 |

### 3.10 API-LEAD-STATUS-UPDATE — POST /shlx/leads/{id}/status（crm:lead:update，需登录）

> 追溯：REQ-ADM-042；SC-027；API-INDEX-001 备注“状态流转同时写跟进（API-LEAD-FOLLOW）”。

**路径参数**：`id`（string，必填，`lead.id`）。

**请求体（application/json，required）**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `status` | LeadStatus | 是 | 目标状态（§2.3.1；TDD §4.13） |
| `reason` | string | 否 | 变更原因，≤255；**设计建议**：置 `invalid` 时必填 |
| `followContent` | string | 否 | 同事务写一条跟进内容，≤500（对应 API-INDEX 备注） |
| `nextFollowAt` | string(date-time) | 否 | 随单写跟进时的下次跟进时间 |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `leadId` | string | 是 | `lead.id` |
| `previousStatus` | LeadStatus | 是 | 变更前状态 |
| `status` | LeadStatus | 是 | 变更后状态 |
| `statusChangedAt` | string(date-time) | 是 | 状态变更时间（SC-027） |
| `contactedAt` | string(date-time)\|null | 否 | 首次进入 `contacted` 的时间 |
| `convertedAt` | string(date-time)\|null | 否 | 进入 `converted` 的时间 |
| `followId` | string\|null | 否 | 随单写入的 `lead_follow.id` |
| `updatedAt` | string(date-time) | 是 | `lead.updated_at` |

约束：按 SC-027 的主路径 `pending → contacted → converted` 校验；**设计建议**允许 `pending`/`contacted` → `invalid`，终态（`converted`/`invalid`）不可回退，非法迁移返回 40901。**缺口**：TDD `lead_follow` 无 status 字段、亦无 lead_status_log 表，SC-027 的“每一步都有状态变更时间”需评审补列/补表；本接口暂以响应 `statusChangedAt` 与 `updatedAt` 留痕。

### 3.11 API-ANALYTICS-OVERVIEW-GET — GET /shlx/analytics/overview（analytics:view，需登录）

> 追溯：REQ-ADM-070、REQ-ADM-073；SC-083、SC-086。

**请求参数（查询参数）**：`AnalyticsQuery`（§2.4.1）+ 下表。**请求体**：无。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `compare` | boolean | 否 | 是否返回环比区间，默认 true（**设计建议**）；false 时响应 `compare=null` |

**响应 data（`OverviewBoard`）**：`BoardBase`（§2.4.7）顶层 + 下表；`cards` 必含下表 8 个 key。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `cards` | MetricCard[] | 是 | 8 张指标卡，key 与口径见下表 |
| `trend` | TrendPoint[] | 是 | 按日趋势，`values` 的 key 同 `cards`；`backlogCount` 为实时值，**设计建议**不进入 trend |

| key | 指标 | 口径（PRD §5.14 主要指标口径） | unit |
|---|---|---|---|
| `newUsers` | 今日新增用户 | 当日完成首次登录并选定身份的去重用户数 | count |
| `dau` | 日活 | 当日有登录或任一活跃行为的去重用户数 | count |
| `appointmentSubmitted` | 预约提交 | 当日提交的预约数量（不含取消） | count |
| `responseRate24h` | 预约 24 小时响应率 | 首次响应时间减提交时间不超过 24 小时的预约占比（0–1） | ratio |
| `orderCount` | 订单数 | 当日支付成功（含积分兑换）的订单数 | count |
| `paidAmount` | 支付金额 | 当日支付成功订单实付金额合计（不含积分订单），元，2 位小数 | cny |
| `pointsExchangeCount` | 积分兑换数 | 当日以积分支付的订单数 | count |
| `backlogCount` | 待办积压 | 当前待处理待办总数（实时，REQ-ADM-070） | count |

### 3.12 API-ANALYTICS-USERS-GET — GET /shlx/analytics/users（analytics:view，需登录）

> 追溯：REQ-ADM-072；SC-085、SC-086；REQ-ADM-070 的用户指标口径。

**请求参数（查询参数）**：`AnalyticsQuery`（§2.4.1）+ 下表。**请求体**：无。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `certStatus` | string | 否 | `app_user.cert_status`，TDD §4.13 cert.status：`pending`、`approved`、`rejected` |

**响应 data（`UsersBoard`）**：`BoardBase`（§2.4.7）+ 下表。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `cards` | MetricCard[] | 是 | key：`newUsers`、`dau`、`totalUsers`、`certifiedUserCount` |
| `identityDistribution` | DistributionItem[] | 是 | 按 TDD §4.13 identity 六值的用户分布 |
| `channelDistribution` | DistributionItem[] | 是 | 按 `app_user.register_channel` 分布 |
| `channelRanking` | RankingItem[] | 是 | 渠道新增用户排行（**设计建议**：value=新增用户数） |

| key | 指标 | 口径 | unit |
|---|---|---|---|
| `newUsers` | 新增用户 | PRD §5.14：当日完成首次登录并选定身份的去重用户数 | count |
| `dau` | 日活 | PRD §5.14：当日有登录或任一活跃行为的去重用户数 | count |
| `totalUsers` | 累计注册用户数 | **设计建议**：截至 dateTo 的注册用户总数（是否排除注销待确认） | count |
| `certifiedUserCount` | 实名用户数 | **设计建议**：截至 dateTo，`app_user.cert_status=approved` 的去重用户数 | count |

### 3.13 API-ANALYTICS-CONTENT-GET — GET /shlx/analytics/content（analytics:view，需登录）

> 追溯：REQ-ADM-072；SC-085、SC-086；PRD §5.14 内容类口径。

**请求参数（查询参数）**：`AnalyticsQuery`（§2.4.1）+ 下表。**请求体**：无。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `contentType` | string | 否 | **设计建议**：内容类型 code，取值以内容字典为准（如 `university`、`major`、`case`、`enrollment_project`、`lecture`） |

**响应 data（`ContentBoard`）**：`BoardBase`（§2.4.7）+ 下表。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `cards` | MetricCard[] | 是 | key：`publishedCount`、`takedownCount`、`contentTakedownRate`、`universityCompletenessRate` |
| `contentTypeDistribution` | DistributionItem[] | 是 | 按内容类型分布（**设计建议**） |
| `browseRanking` | RankingItem[] | 是 | 内容浏览排行（**设计建议**：value=`browse_count`） |

| key | 指标 | 口径 | unit |
|---|---|---|---|
| `publishedCount` | 当日发布内容数 | **设计建议**：各内容类型发布数合计 | count |
| `takedownCount` | 当日下架内容数 | **设计建议**：各内容类型下架数合计 | count |
| `contentTakedownRate` | 内容下架率 | PRD §5.14：当日下架的内容数除以当日发布内容数 | ratio |
| `universityCompletenessRate` | 院校内容完整度 | PRD §5.14：已发布院校中必填字段、三源排名、招生面板齐全的院校占比 | ratio |

### 3.14 API-ANALYTICS-APPOINTMENTS-GET — GET /shlx/analytics/appointments（analytics:view，需登录）

> 追溯：REQ-ADM-072；SC-085、SC-086；REQ-ADM-071 的预约阶段口径。

**请求参数（查询参数）**：`AnalyticsQuery`（§2.4.1）+ 下表。**请求体**：无。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `status` | AppointmentStatus | 否 | 预约状态（§2.2.1；TDD §4.13） |
| `source` | AppointmentSource | 否 | 来源（§2.2.1，**设计建议**编码） |
| `teacherId` | string | 否 | 老师 ID |

**响应 data（`AppointmentsBoard`）**：`BoardBase`（§2.4.7）+ 下表。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `cards` | MetricCard[] | 是 | key：`appointmentSubmitted`、`responseRate24h`、`completedCount`、`avgFirstResponseSeconds`、`overdueCount` |
| `statusDistribution` | DistributionItem[] | 是 | 按 `appointment.status` 六值分布 |
| `sourceDistribution` | DistributionItem[] | 是 | 按来源分布 |
| `teacherRanking` | RankingItem[] | 是 | 老师预约量排行（**设计建议**：value=预约数） |

| key | 指标 | 口径 | unit |
|---|---|---|---|
| `appointmentSubmitted` | 预约提交量 | PRD §5.14：当日提交的预约数量（不含取消） | count |
| `responseRate24h` | 24 小时响应率 | PRD §5.14：首次响应时间减提交时间不超过 24 小时的预约占比 | ratio |
| `completedCount` | 已完成预约数 | **设计建议**：状态为 `completed` 的预约数 | count |
| `avgFirstResponseSeconds` | 平均首次响应时长 | **设计建议**：首次响应时间与提交时间差值的均值（秒） | seconds |
| `overdueCount` | 超时待处理预约数 | **设计建议**：`pending` 且超过 48 小时的预约数（REQ-ADM-041） | count |

### 3.15 API-ANALYTICS-TRADE-GET — GET /shlx/analytics/trade（analytics:view，需登录）

> 追溯：REQ-ADM-072；SC-085、SC-086；PRD §5.14 的交易类口径。

**请求参数（查询参数）**：`AnalyticsQuery`（§2.4.1）+ 下表。**请求体**：无。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `payChannel` | string | 否 | `order.pay_channel`；TDD §4.13：`wechat`、`alipay`、`points` |
| `orderStatus` | string | 否 | `order.status`；TDD §4.13 六值 |
| `goodsId` | string | 否 | 商品 ID |

**响应 data（`TradeBoard`）**：`BoardBase`（§2.4.7）+ 下表。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `cards` | MetricCard[] | 是 | key：`orderCount`、`paidAmount`、`pointsExchangeCount`、`couponRedemptionRate` |
| `payChannelDistribution` | DistributionItem[] | 是 | 按 `order.pay_channel` 的 wechat/alipay/points 分布 |
| `orderStatusDistribution` | DistributionItem[] | 是 | 按 `order.status` 六值分布 |
| `goodsRanking` | RankingItem[] | 是 | 商品销量排行（**设计建议**） |

| key | 指标 | 口径 | unit |
|---|---|---|---|
| `orderCount` | 订单数 | PRD §5.14：当日支付成功（含积分兑换）的订单数 | count |
| `paidAmount` | 支付金额 | PRD §5.14：当日支付成功订单实付金额合计（不含积分订单），元，2 位小数 | cny |
| `pointsExchangeCount` | 积分兑换数 | PRD §5.14：当日以积分支付的订单数 | count |
| `couponRedemptionRate` | 券核销率 | PRD §5.14：已使用券数除以已发放券数 | ratio |

### 3.16 API-ANALYTICS-COMMUNITY-GET — GET /shlx/analytics/community（analytics:view，需登录）

> 追溯：REQ-ADM-072；SC-085、SC-086；PRD §5.14 的社区类口径。

**请求参数（查询参数）**：`AnalyticsQuery`（§2.4.1）+ 下表。**请求体**：无。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `categoryCode` | string | 否 | `post.category_code` |
| `reportStatus` | string | 否 | `report.status`；TDD §4.13：`pending`、`valid`、`invalid` |

**响应 data（`CommunityBoard`）**：`BoardBase`（§2.4.7）+ 下表。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `cards` | MetricCard[] | 是 | key：`postCount`、`commentCount`、`reportCount`、`reportHandlingAvgHours`、`contentTakedownRate` |
| `postCategoryDistribution` | DistributionItem[] | 是 | 按 `post.category_code` 分布 |
| `reportStatusDistribution` | DistributionItem[] | 是 | 按 report.status 三值分布 |
| `activeAuthorRanking` | RankingItem[] | 是 | 发帖数排行（**设计建议**） |

| key | 指标 | 口径 | unit |
|---|---|---|---|
| `postCount` | 发帖数 | **设计建议**：当日新增帖子数 | count |
| `commentCount` | 评论数 | **设计建议**：当日新增评论数 | count |
| `reportCount` | 举报单数 | **设计建议**：当日提交举报单数 | count |
| `reportHandlingAvgHours` | 举报处理时效 | PRD §5.14：举报单处理时间减提交时间的平均值，小时 | hours |
| `contentTakedownRate` | 内容下架率 | PRD §5.14：当日下架的内容数除以当日发布内容数 | ratio |

### 3.17 API-ANALYTICS-REMITTANCE-GET — GET /shlx/analytics/remittance（analytics:view，需登录）

> 追溯：REQ-ADM-072；SC-085、SC-086；REQ-ADM-058 的汇款统计口径。

**请求参数（查询参数）**：`AnalyticsQuery`（§2.4.1）+ 下表。**请求体**：无。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `status` | string | 否 | `remittance_record.status`；TDD §4.13：`pending`、`pending_recheck`、`confirmed`、`rejected` |
| `currency` | string | 否 | 币种（`remittance_record.currency`） |

**响应 data（`RemittanceBoard`）**：`BoardBase`（§2.4.7）+ 下表。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `cards` | MetricCard[] | 是 | key：`submittedCount`、`submittedAmount`、`confirmedCount`、`confirmedAmount`、`rejectRate`、`avgReviewHours`、`remittancePassRate` |
| `statusDistribution` | DistributionItem[] | 是 | 按汇款单状态四值分布 |
| `currencyDistribution` | DistributionItem[] | 是 | 按币种分布 |
| `currencyRanking` | RankingItem[] | 是 | 币种提交笔数排行（**设计建议**） |

| key | 指标 | 口径 | unit |
|---|---|---|---|
| `submittedCount` | 当日提交笔数 | REQ-ADM-058：按日统计的提交笔数 | count |
| `submittedAmount` | 当日提交金额 | REQ-ADM-058：按日统计的提交金额；按 currency 筛选，默认 CNY，2 位小数（**设计建议**） | cny |
| `confirmedCount` | 当日通过笔数 | REQ-ADM-058：审核通过（confirmed）笔数 | count |
| `confirmedAmount` | 当日通过金额 | REQ-ADM-058：审核通过金额（元，2 位小数） | cny |
| `rejectRate` | 驳回率 | **设计建议**：当日驳回笔数 ÷ 当日审核总笔数 | ratio |
| `avgReviewHours` | 平均审核时长 | REQ-ADM-058：平均审核时长，小时（**设计建议**：reviewed_at−submitted_at 的均值） | hours |
| `remittancePassRate` | 汇款通过率 | PRD §5.14：当日审核通过笔数除以当日审核总笔数 | ratio |

### 3.18 API-ANALYTICS-TEACHERS-GET — GET /shlx/analytics/teachers（analytics:view，需登录）

> 追溯：REQ-ADM-072；SC-085、SC-086；PRD §5.14 的教师类口径。

**请求参数（查询参数）**：`AnalyticsQuery`（§2.4.1）+ 下表。**请求体**：无。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `city` | string | 否 | `teacher_profile.city` |
| `certified` | boolean | 否 | 是否已认证教师（**设计建议**：按 `teacher_profile.certified_at` 非空筛选） |

**响应 data（`TeachersBoard`）**：`BoardBase`（§2.4.7）+ 下表。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `cards` | MetricCard[] | 是 | key：`teacherTotal`、`certifiedTeacherCount`、`teacherCertificationPassRate`、`avgResponseSeconds` |
| `titleDistribution` | DistributionItem[] | 是 | 按 `teacher_profile.title_codes` 分布 |
| `cityDistribution` | DistributionItem[] | 是 | 按 `teacher_profile.city` 分布 |
| `teacherRanking` | RankingItem[] | 是 | 老师预约量排行（**设计建议**） |

| key | 指标 | 口径 | unit |
|---|---|---|---|
| `teacherTotal` | 教师总数 | **设计建议**：`teacher_profile` 总数 | count |
| `certifiedTeacherCount` | 已认证教师数 | **设计建议**：`certified_at` 非空的教师数 | count |
| `teacherCertificationPassRate` | 教师认证通过率 | PRD §5.14：当日通过教师入驻数除以当日审核教师数 | ratio |
| `avgResponseSeconds` | 平均响应时长 | **设计建议**：`teacher_profile.avg_response_seconds` 的均值（秒） | seconds |

### 3.19 API-METRIC-DEFINITION-LIST — GET /shlx/analytics/metric-definitions（analytics:view，需登录）

> 追溯：REQ-ADM-073；SC-086。

**请求参数（查询参数）**：`PageQuery`（§2.1）+ 下表。**请求体**：无。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | **设计建议**：指标名、指标 key、公式模糊搜索 |
| `metricKey` | string | 否 | 精确匹配 `metric_def.metric_key` |
| `granularity` | string | 否 | `metric_def.granularity` 原值 |
| `owner` | string | 否 | 负责人 |
| `version` | string | 否 | 口径版本 |
| `confirmed` | boolean | 否 | 是否已确认（`confirmed_at` 非空） |

`sortBy` 白名单：`updatedAt`（默认，倒序）、`metricKey`、`name`、`version`。

**响应 data（`TableDataInfo` 分页）**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `rows` | MetricDefinition[] | 是 | 指标口径行，字段见 §2.5 |
| `total` | integer | 是 | 总条数 |

### 3.20 API-ANALYTICS-EXPORT-CREATE — POST /shlx/analytics/exports（analytics:export，需登录）

> 追溯：REQ-ADM-073（导出走导出中心与审批）、REQ-ADM-078；SC-086。

**请求体（application/json，required）**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `board` | string | 是 | 看板；**设计建议**枚举：`overview`、`users`、`content`、`appointments`、`trade`、`community`、`remittance`、`teachers`（与 GET 路径末段一致） |
| `dateFrom` | string(date) | 是 | 起始日（含） |
| `dateTo` | string(date) | 是 | 截止日（含） |
| `identity` | string | 否 | 身份；TDD §4.13 六值 |
| `channel` | string | 否 | 渠道编码 |
| `filters` | object<string,string> | 否 | **设计建议**：与对应看板 GET 的专用筛选同名（如 `status`、`contentType`、`payChannel`、`categoryCode`、`currency`、`city`） |
| `metricKeys` | string[] | 否 | **设计建议**：导出指标 key，默认看板全部 cards；值须属于该看板 key 表 |
| `fields` | string[] | 否 | **设计建议**：导出列 key；不传按看板默认列 |
| `format` | string | 否 | **设计建议**：`xlsx`（默认）或 `csv` |
| `reason` | string | 是 | 导出原因，1–255 字（写入 `sys_export_task.remark`；PRD REQ-ADM-078 导出需可追溯） |

**响应 data（`ExportTaskCreated`）**：字段见 §2.6（`taskId`、`status`、`requiresApproval`、`approvalId`、`fileName`、`totalRows`、`expiresAt`、`createdAt`）。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `taskId` | string | 是 | 新建 `sys_export_task.id` |
| `status` | string | 是 | 见 §2.6；含 S2 及以上字段时为 `pending_approval`（REQ-ADM-078） |
| `requiresApproval` | boolean | 是 | 是否需审批 |
| `approvalId` | string\|null | 否 | 审批单 ID；无需审批时 null |
| `fileName` | string\|null | 否 | 导出文件名 |
| `totalRows` | integer\|null | 否 | 预计或已导出行数 |
| `expiresAt` | string(date-time)\|null | 否 | 文件有效期（24 小时） |
| `createdAt` | string(date-time) | 是 | 创建时间 |

约束：导出使用与看板相同的筛选语义（TDD §5.1）；超 5 万行返回 60001（TDD §5.4、NFR-003）；含 S2 及以上字段须审批并携带 `X-Sensitive-Token`（TDD §3.2/§3.3、REQ-ADM-078），未审批返回 60002；文件带水印、24 小时有效。写入 `sys_export_task`（module、query_json、fields_json、status、applicant_id、remark）。本接口与既有 `API-SYS-EXPORT-TASK-CREATE` 共用同一 `sys_export_task` 模型与导出中心审批（**设计建议**，不另建第二套任务/审批）；申请人与审批人不得相同。

## 4. 实现约束 / 验收提示

- 所有成功响应沿用 API-001：单对象为 `R<T>`，列表为 `TableDataInfo`，错误为 `ErrorResponse`；HTTP 200 承载业务错误与成功码 200 的口径以 CLAR-009 为准（与 FIELDS-001 一致）。
- 写接口按 TDD §5.1/§3.2 必须带 `X-Idempotency-Key`，并写操作审计（`@Audit`）与对应日志（`appointment_log` / `lead_follow`）；状态冲突返回 40901。本批写接口均有 `reason` / `remark` 等动作字段；未定义“回滚”操作（预约关闭、线索终态不可逆，误操作纠正需评审，**设计建议**不新增隐藏回滚）。
- 权限码沿用 API-001 的 x-permission（`crm:appointment:view`、`crm:appointment:update`、`crm:lead:view`、`crm:lead:update`、`analytics:view`、`analytics:export`）；服务端校验（NFR-011）。
- 列表筛选均为 AND 组合；`pageSize` 上限 100（TDD §5.1）；默认按 `updatedAt` 倒序（PRD §4.2）；`sortBy` 只接受各节白名单。
- 脱敏：响应不得携带 `*_cipher`/`*_hash` 明文；`lead.phone_hash` 的 TDD 缺列按 DATA-001 §6.1 登记，不能因本文件宣称已解决。
- 看板：`metricVersion` 必须来自 `metric_def.version` 并在看板展示（SC-086）；`updatedAt` 为聚合时间；聚合指标每日 03:00 更新、待办类实时（REQ-ADM-073、NFR-002）。本批除 PRD §5.14 明确列出的口径外，其余 key 均标 **设计建议**，不得当冻结事实。
- 导出：含 S2 及以上字段先审批（REQ-ADM-078、TDD §3.3）；最多 5 万行，文件 24h 有效，下载留审计。`API-ANALYTICS-EXPORT-CREATE` 与 `API-SYS-EXPORT-TASK-CREATE` 复用 `sys_export_task`：**设计建议**前者只是看板入口的薄封装，不再建任务/审批表（待评审）。
- 追溯：REQ-ADM-039–042、REQ-ADM-070–073；SC-025、SC-026、SC-027、SC-069、SC-083、SC-085、SC-086。

## 5. 未决与设计建议（待评审，不得当作冻结事实）

1. **预约号**：PRD 列“预约号”，但 TDD `appointment` 无 `appointment_no` 列；本文以 `appointmentNo` 字段暂用 id 字符串或规则发号，需产品/架构确认。
2. **来源枚举**：TDD §4.13 未列 `appointment.source` 与 `lead.source` 的英文编码；本文的 `AppointmentSource`、`LeadSource` 取值全部是设计建议。
3. **线索手机号检索**：DATA-001 §6.1 指出 `lead.phone_hash` 在 TDD 缺列；`phone` 精确筛选与按手机号检索尚无落列依据。
4. **最近跟进时间**：PRD 要求的 `lastFollowAt` 无表列，本文按 `lead_follow` 最新 `created_at` 聚合；需确认查询性能与口径。
5. **线索状态变更时间**：SC-027 要求“每一步都有跟进记录与状态变更时间”，但 TDD 的 `lead_follow` 没有 status/log 结构。本文只在写接口响应给 `statusChangedAt`；需评审补 status 字段或 `lead_status_log` 表。
6. **看板指标定义与版本**：除引用 PRD §5.14 的口径外，卡片 key、分布/排行维度均为设计建议；`metric_def` 的种子与 `metricVersion` 发布流程 TDD §5.2 无发布接口（API-INDEX-001 已记 SC-086 缺口）。
7. **默认时间范围/粒度/默认列**：`AnalyticsQuery` 默认近 7 天、默认 `day`、`compare` 默认 true、导出默认列等均为设计建议。
8. **导出入口**：TDD §5.2 只列 `POST /analytics/exports`（权限 analytics:export），另有扩展的 `API-SYS-EXPORT-TASK-CREATE`；两者共表、审批及 `module` 命名待评审确认。
9. **TDD §4.13 状态枚举**：预约状态 6 值、线索状态 4 值、汇款状态 4 值、导出任务 6 值、订单状态 6 值等均直接引用 TDD §4.13；未新增枚举。本文所有「设计建议」字段还需 CR-002 评议后并入。
