---
project_id: shanliuxue
doc_id: API-001-FIELDS-007
doc_type: API-FIELDS
spec_version: 1.2.0
status: 已批准
owner: 架构
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-18 | 消息模板 5 + 推送任务 5 + 消息记录 1 + 客服配置 2 + 协议 3 + App 配置 13（29 个 operation）字段级契约增补；未改冻结 API-001 原文，待 CR 并入
  - 1.2.0 | 2026-12-23 | 随 API-001 1.2.0（CR 授权）：RF-17 采纳回写——message_record.channel、message_template.publishedAt、app_config_version.updatedAt、push_task.filteredCount/estimatedReachCount/pushCategory 及 home 身份 default/all 约定（物理列随 DATA-001 1.2.0，RF-ADDENDUM A-05/A-06）；search/switches/invite/about 发布/版本接口仍为 B-03 候选，本版不新增 op。
---

# API-001 字段级契约增补 007：消息、客服与 App 配置

> 配合 [API-001.yaml](API-001.yaml) 1.0.0 使用的字段级补充草案。冻结基线原文不改；待 [CR-002](../00-governance/CR-REG-001.md) 批准后并入 API-001 下一版。
> 范围：**API-MESSAGE-TEMPLATE-*（5）、API-PUSH-TASK-*（5）、API-MESSAGE-RECORD-LIST（1）、API-CUSTOMER-SERVICE-CONFIG-*（2）、API-AGREEMENT-*（3）、API-APP-CONFIG-*（13）**，共 **29/282** 个 operation。

## 1. 通用约定（本批）

- 响应包络沿用 API-001 的 `R<T>`：`code`（成功按 API-001 暂为 `200`，CLAR-009 已确认）、`msg`、`data`；`data` 可为 `null`。列表 operation 沿用 API-001 `PageSuccess` → `TableDataInfo`：`{ code, msg, rows, total }`；下文列表的「响应 rows[]」指 `rows` 元素字段（不是 `R<T>.data`），`total` 为总条数。
- JSON 字段使用 lowerCamelCase；时间用带时区的 ISO 8601 字符串（TDD §5.1）。ID 对外一律为 string（内部 int64）。可空字段为 `null`；必填列为「否」的请求字段可省略。
- 本批 29 个 operation 均 `x-login-required: true`：请求头 `Authorization: Bearer <accessToken>`。各节标题括号内依次为 `x-permission` 与登录要求；权限码原样沿用 API-001（前缀问题见 CLAR-017）。
- 状态变更类写接口（本批的 POST / PUT）带 `X-Idempotency-Key`（TDD §5.1、§3.2），可带 `X-Request-Id`。TDD §3.2 要求「修改关键配置」带 `X-Sensitive-Token`，但 API-001 未逐接口绑定；本批不把该头写成必填，待评审（见 §4）。
- 通用分页/排序用 §2.1 的 `PageQuery`，不逐列表重复；每个列表另给筛选参数与建议 `sortBy` 允许值。
- 错误响应沿用 `ErrorResponse`；状态冲突用 `40901`、并发修改用 `40902`、重复提交用 `40903`（TDD §5.4）。参数格式错误 `40001`，业务校验失败 `40002`，无权限 `40301`，不存在 `40401`。
- 「必填」列中凡 TDD/PRD 有明确要求的均引原文；没有明确依据的 required、英文枚举、长度上限、筛选字段、排序允许值、条件必填规则均在说明列写「设计建议」，最终以字典/数据模型评审为准。TDD §4.13 已给枚举的，直接引用原文。

## 2. 共享对象

### 2.1 PageQuery（查询参数）

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `page` | integer | 否 | 页码，从 1 开始，默认 1（API-001 `Page`） |
| `pageSize` | integer | 否 | 每页条数，1–100，默认 20（API-001 `PageSize`） |
| `sortBy` | string | 否 | 排序字段；各列表节另列建议的允许值（设计建议） |
| `sortOrder` | string | 否 | `asc` / `desc`（API-001 `SortOrder`） |

列表响应为 `PageSuccess`（`TableDataInfo`）：`{ code, msg, rows, total }`。下文各列表节的「响应 rows[]」即 `rows` 的元素字段。

### 2.2 MessageTemplate（响应）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `message_template.id`（TDD §4.10） |
| `code` | string | 是 | 模板编码，≤50，全表唯一 `UNIQUE(code)`（TDD §4.10） |
| `category` | string | 是 | 分类；PRD REQ-ADM-059 四类（系统/预约/订单与兑换/互动）。设计建议英文码：`system`、`appointment`、`order`、`interaction`，最终以字典为准 |
| `titleTpl` | string | 是 | 标题模板，≤200（TDD §4.10 `title_tpl`） |
| `subTitleTpl` | string\|null | 否 | 副标题模板，≤200（TDD §4.10 `sub_title_tpl`） |
| `contentTpl` | string | 是 | 正文模板（TDD §4.10 `content_tpl`）；可含 `{变量}`，渲染后不得残留占位符（BDD SC-038） |
| `variables` | string[] | 是 | `variables_json`；变量名，不带花括号，如 `teacher_name`、`order_no`（BDD SC-038） |
| `channels` | string[] | 是 | PRD 渠道（站内 / 推送）；设计建议 `inbox`、`push`，至少 1 个 |
| `status` | string | 是 | 设计建议 `draft`、`published`、`disabled`；编辑后需重新发布才生效（PRD REQ-ADM-059 的「启用状态」/「修改后需发布生效」） |
| `publishedAt` | string(date-time)\|null | 否 | 最近一次发布生效时间；**设计建议**（TDD 表无该列） |
| `updatedBy` | string\|null | 否 | 最近更新人 ID（`updated_by`） |
| `updatedAt` | string(date-time) | 是 | 更新时间（`updated_at`） |
| `createdAt` | string(date-time) | 否 | 创建时间；**设计建议**（TDD 表无 `created_at`） |

### 2.3 MessageTemplateInput（请求，CREATE/UPDATE 共用）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `code` | string | 是 | 模板编码，1–50；唯一（TDD §4.10） |
| `category` | string | 是 | §2.2 的 category；英文码为设计建议 |
| `titleTpl` | string | 是 | 标题模板，≤200（TDD §4.10） |
| `subTitleTpl` | string\|null | 否 | 副标题模板，≤200（TDD §4.10） |
| `contentTpl` | string | 是 | 正文模板（TDD §4.10） |
| `variables` | string[] | 是 | 变量名数组（不含花括号）；应覆盖模板中使用的占位符（BDD SC-038） |
| `channels` | string[] | 是 | 渠道；设计建议 `inbox`、`push`，至少 1 个 |

UPDATE 为全量替换；请求体不含 `status`：新建后为 `draft`（设计建议），发布走 `/publish`。可空字段不传时按 `null` 处理。

### 2.4 PushTask（响应，详情）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `push_task.id`（TDD §4.10） |
| `title` | string | 是 | 标题，≤200（TDD §4.10 `title`） |
| `content` | string | 是 | 正文（TDD §4.10 `content`） |
| `targetType` | string | 是 | 目标类型；PRD REQ-ADM-060 的目标（全部/按身份/指定用户/按城市）；设计建议码 `all`、`identity`、`user`、`city` |
| `target` | PushTaskTarget | 是 | §2.5，对应 `target_json` |
| `linkType` | string | 是 | 跳转类型；设计建议 `none`、`url`、`page` |
| `linkValue` | string\|null | 否 | 跳转值，≤255（TDD §4.10）；`linkType`≠none 时必填（设计建议） |
| `scheduleAt` | string(date-time)\|null | 否 | 定时发送时间（TDD `schedule_at`）；空表示草稿 |
| `status` | string | 是 | TDD §4.13 `push_task.status`：`draft`、`scheduled`、`sending`、`sent`、`cancelled`、`partial_failed` |
| `pushCategory` | string | 是 | **设计建议** `marketing` / `transactional`；PRD REQ-ADM-060 营销类每日每人≤3 条、预约与订单类不受限（BDD SC-039），TDD `push_task` 无对应列 |
| `sentCount` | integer | 是 | 已发送数，≥0（TDD §4.10） |
| `failedCount` | integer | 是 | 失败数，≥0（TDD §4.10） |
| `filteredCount` | integer | 否 | ≥0；**设计建议**，BDD SC-039 要求任务报告展示过滤人数，TDD 无字段 |
| `estimatedReachCount` | integer | 否 | ≥0；**设计建议**，PRD REQ-ADM-060 要求发送前展示预估触达人数，TDD 无字段 |
| `createdBy` | string | 是 | 创建人 ID（TDD `created_by`） |
| `createdAt` | string(date-time) | 是 | 创建时间（TDD `created_at`） |
| `sentAt` | string(date-time)\|null | 否 | 发送完成时间（TDD `sent_at`） |

### 2.5 PushTaskTarget（`target` 对象）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `identities` | string[] | 否 | `targetType=identity` 时必填；TDD §4.13 身份六值 |
| `userIds` | string[] | 否 | `targetType=user` 时必填；建议去重（设计建议） |
| `city` | string | 否 | `targetType=city` 时必填；城市编码或名称待字典确认（设计建议） |

`targetType=all` 时 `target` 可为 `{}`（设计建议）。

### 2.6 PushTaskListItem（列表行）

为 §2.4 的列表摘要，不含正文、target 与跳转明细。字段（同 §2.4 的类型/必填）：`id`、`title`、`targetType`、`pushCategory`、`status`、`scheduleAt`、`sentCount`、`failedCount`、`filteredCount`、`estimatedReachCount`、`createdBy`、`createdAt`、`sentAt`。

### 2.7 PushTaskCreateInput（请求）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `title` | string | 是 | 1–200（TDD §4.10） |
| `content` | string | 是 | 正文（TDD §4.10） |
| `targetType` | string | 是 | `all` / `identity` / `user` / `city`（设计建议） |
| `target` | PushTaskTarget | 是 | §2.5；按 targetType 填对应字段 |
| `linkType` | string | 否 | 设计建议 `none` / `url` / `page`，默认 `none` |
| `linkValue` | string | 否 | ≤255；`linkType`≠none 时必填（设计建议） |
| `scheduleAt` | string(date-time) | 否 | 定时发送时间；非空→`scheduled`，空→`draft`（设计建议） |
| `pushCategory` | string | 是 | **设计建议** `marketing` / `transactional`（用于 PRD REQ-ADM-060 频控） |

### 2.8 MessageRecord（列表行）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `message_record.id`（TDD §4.10） |
| `userId` | string | 是 | 用户 ID（TDD `user_id`） |
| `userNickname` | string\|null | 否 | 用户昵称回显（设计建议：join app_user） |
| `templateCode` | string | 是 | 模板编码，≤50（TDD `template_code`） |
| `category` | string | 是 | 分类（同 §2.2） |
| `title` | string | 是 | 标题，≤200（TDD `title`） |
| `subTitle` | string\|null | 否 | 副标题，≤200（TDD `sub_title`） |
| `content` | string | 是 | 正文（TDD `content`） |
| `channel` | string | 是 | **设计建议** `inbox` / `push`；TDD `message_record` 无 channel 列，BDD SC-077 需区分站内信与推送 |
| `bizType` | string\|null | 否 | 业务类型，≤32（TDD `biz_type`） |
| `bizId` | string\|null | 否 | 业务 ID（TDD `biz_id`） |
| `isRead` | boolean | 是 | 是否已读（TDD `is_read`） |
| `readAt` | string(date-time)\|null | 否 | 已读时间（TDD `read_at`） |
| `createdAt` | string(date-time) | 是 | 创建时间（TDD `created_at`） |

### 2.9 CustomerServiceConfig（响应）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `customer_service_config.id`（TDD §4.10） |
| `channel` | string | 是 | PRD 的客服渠道（企业微信 / 第三方在线客服）；设计建议 `wecom` / `third_party_online` |
| `entryUrl` | string\|null | 否 | 入口链接，≤255（TDD `entry_url`） |
| `qrFileId` | string\|null | 否 | 客服二维码文件 ID（TDD `qr_file_id`） |
| `phone` | string\|null | 否 | 客服电话，≤30（TDD `phone`） |
| `workHours` | string\|null | 否 | 工作时间，≤100（TDD `work_hours`） |
| `status` | string | 是 | 设计建议 `enabled` / `disabled` |
| `updatedBy` | string\|null | 否 | 更新人 ID（TDD `updated_by`） |
| `updatedAt` | string(date-time) | 是 | 更新时间（TDD `updated_at`） |

本对象为全局客服配置。机构级招生项目客服二维码属 `institution.service_qr_file_id`（TDD §4.4），由 `/shlx/institutions/{id}` 维护（PRD REQ-ADM-062、BDD SC-078），不在本对象内。

### 2.10 Agreement（响应）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `agreement.id`（TDD §4.10） |
| `type` | string | 是 | PRD REQ-ADM-063 用户协议 / 隐私政策；设计建议 `user_agreement` / `privacy_policy` |
| `version` | string | 是 | 版本号，≤20（TDD `version`）；`UNIQUE(type, version)`（TDD §4.10） |
| `contentRich` | string | 是 | 正文（TDD `content_rich` MEDIUMTEXT） |
| `effectiveAt` | string(date-time) | 是 | 生效时间（TDD `effective_at`） |
| `status` | string | 是 | PRD REQ-ADM-063 草稿 / 已发布 / 已归档；设计建议英文码 `draft` / `published` / `archived` |
| `publishedBy` | string\|null | 否 | 发布人 ID（TDD `published_by`） |
| `publishedAt` | string(date-time)\|null | 否 | 发布时间（TDD `published_at`） |
| `createdAt` | string(date-time) | 是 | 创建时间（TDD `created_at`） |

### 2.11 HomeConfig（首页 `config_json`，按 TDD §5.1 转小驼峰）

TDD §4.12 的首页示例使用 snake_case；本契约按 TDD §5.1 的字段小驼峰约定转换（如 `image_file_id`→`imageFileId`、`start_at`→`startAt`）。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `banners` | Banner[] | 是 | 首页 Banner（PRD REQ-ADM-064） |
| `kingkong` | KingKongEntry[] | 是 | 金刚区入口（PRD 要求 7 个入口；key 以初始化种子为准） |
| `blocks` | HomeBlock[] | 是 | 区块配置（PRD REQ-ADM-064） |

**Banner（`banners[]` 元素）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | Banner 唯一 id（TDD §4.12 示例 `b1`） |
| `imageFileId` | string | 是 | 图片文件 ID（TDD 示例 `image_file_id`） |
| `title` | string | 是 | 标题（TDD 示例） |
| `linkType` | string | 是 | 设计建议 `url` / `page` / `none` |
| `linkValue` | string\|null | 否 | 跳转目标；`linkType`≠none 时必填（设计建议） |
| `sort` | integer | 是 | 排序，≥0（设计建议） |
| `startAt` | string(date-time)\|null | 否 | 生效开始（PRD REQ-ADM-064 生效时间；TDD 示例 `start_at`） |
| `endAt` | string(date-time)\|null | 否 | 生效结束（TDD 示例 `end_at`） |

**KingKongEntry（`kingkong[]` 元素）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `key` | string | 是 | 入口 key（TDD §4.12 示例 `rate_test`、`ranking`）；7 个入口 key 以种子为准 |
| `name` | string | 是 | 入口名称（PRD） |
| `iconFileId` | string | 是 | 图标文件 ID（TDD 示例） |
| `sort` | integer | 是 | 排序（TDD 示例） |
| `visible` | boolean | 是 | 显示开关（PRD「显示开关」） |
| `link` | string | 是 | 跳转（TDD 示例 `/rate-test`） |

**HomeBlock（`blocks[]` 元素）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `key` | string | 是 | 区块 key；TDD §4.12 示例：`hot_ranking`、`hot_university`、`recommend_case`、`lecture` |
| `visible` | boolean | 是 | 展示开关（PRD） |
| `limit` | integer | 是 | 展示条数（PRD；TDD 示例） |
| `source` | string | 是 | TDD §4.12 示例 `auto` / `manual` |
| `ids` | string[] | 否 | `source=manual` 时指定；TDD 示例的整数 ID 按本批约定转 string |

### 2.12 AppConfigVersionSummary（响应，首页版本摘要）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `app_config_version.id`（TDD §4.10） |
| `configType` | string | 是 | TDD `config_type`；首页设计建议取 `home` |
| `identityScope` | string | 是 | TDD `identity_scope`；首页为 TDD §4.13 六身份之一（与路径 {identity} 一致） |
| `versionNo` | integer | 是 | TDD `version_no` |
| `status` | string | 是 | TDD §3.1：`draft`、`published`、`archived` |
| `changeSummary` | string\|null | 否 | 变更摘要，≤500（TDD `change_summary`） |
| `effectiveAt` | string(date-time)\|null | 否 | 生效时间（TDD `effective_at`） |
| `publishedBy` | string\|null | 否 | TDD `published_by` |
| `publishedAt` | string(date-time)\|null | 否 | TDD `published_at` |
| `createdBy` | string\|null | 否 | TDD `created_by` |
| `createdAt` | string(date-time) | 是 | TDD `created_at` |
| `updatedAt` | string(date-time)\|null | 否 | **设计建议**（TDD `app_config_version` 无 `updated_at`） |

GET 的 `draft` 为 `HomeConfigVersion`：在上述字段之外增加 `config`（HomeConfig，必填）。

### 2.13 SearchConfig（响应，搜索与热词）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `effectiveAt` | string(date-time)\|null | 否 | 整份配置生效时间（PRD REQ-ADM-065） |
| `hotSearchWords` | HotSearchWord[] | 是 | 综合与圈子搜索热词，用 `scene` 区分 |
| `hotSpots` | HotSpot[] | 是 | 闪留学热点（PRD） |
| `rateHotUniversities` | RateHotUniversity[] | 是 | 「大家都在测」院校列表（PRD） |
| `updatedBy` | string\|null | 否 | 最近更新人 ID |
| `updatedAt` | string(date-time) | 是 | 最近更新时间 |

**HotSearchWord（`hotSearchWords[]` 元素，TDD §4.10 `hot_search`）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 否 | 既有项 ID；新增可不传 |
| `scene` | string | 是 | 设计建议 `general`（综合搜索热词） / `community`（圈子搜索热词） |
| `keyword` | string | 是 | 热词，≤100（TDD `keyword`） |
| `sort` | integer | 是 | 排序（TDD `sort`） |
| `status` | string | 是 | 设计建议 `enabled` / `disabled` |
| `startAt` | string(date-time)\|null | 否 | 生效开始（TDD `start_at`） |
| `endAt` | string(date-time)\|null | 否 | 生效结束（TDD `end_at`） |

**HotSpot（`hotSpots[]` 元素，TDD §4.10 `ugc_hot_spot`）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 否 | 既有项 ID；新增可不传 |
| `title` | string | 是 | 标题，≤200（TDD `title`） |
| `heatValue` | string | 是 | 热度值，≤30（TDD `heat_value`；按字符串保留原文） |
| `topicId` | string | 是 | 跳转话题 ID（TDD `topic_id`） |
| `sort` | integer | 是 | 排序（TDD `sort`） |
| `status` | string | 是 | 设计建议 `enabled` / `disabled` |

**RateHotUniversity（`rateHotUniversities[]` 元素，TDD §4.10 `rate_hot_university`）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 否 | 既有项 ID |
| `universityId` | string | 是 | 院校 ID（TDD `university_id`，唯一） |
| `universityName` | string\|null | 否 | 只读回显（设计建议：join university） |
| `sort` | integer | 是 | 排序（TDD `sort`） |
| `status` | string | 是 | 设计建议 `enabled` / `disabled` |

### 2.14 FeatureSwitch（响应）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `feature_switch.id`（TDD §4.10） |
| `switchKey` | string | 是 | 开关 key，≤50，唯一（TDD `switch_key`）；PRD REQ-ADM-066 的九项，设计建议 key：`service_plan`、`invite_friend`、`ai_xiaoshan`、`translation`、`research_lecture`、`mall`、`credit_conversion`、`other_test`、`teacher_appointment` |
| `name` | string | 是 | 名称，≤100（TDD `name`） |
| `enabled` | boolean | 是 | 是否开启（TDD `enabled`） |
| `identityScope` | string[]\|null | 否 | TDD `identity_scope` JSON；**设计建议**：null/空数组=全量，否则为 TDD §4.13 身份六值数组（按身份） |
| `updatedBy` | string\|null | 否 | TDD `updated_by` |
| `updatedAt` | string(date-time) | 是 | TDD `updated_at` |

**FeatureSwitchInput（PUT 的 `switches[]` 元素）**：`switchKey`（string，必填）、`enabled`（boolean，必填）、`identityScope`（string[]\|null，可选，同 §2.14）。

### 2.15 InviteConfig（响应）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `enabled` | boolean | 是 | 邀请活动开关（PRD REQ-ADM-067） |
| `startAt` | string(date-time)\|null | 否 | 活动开始时间（PRD「活动时间」） |
| `endAt` | string(date-time)\|null | 否 | 活动结束时间（PRD「活动时间」） |
| `couponAmount` | number\|null | 否 | 优惠券面额，单位人民币元，2 位小数（PRD 面额；TDD §4.1 金额约定 DECIMAL(12,2)） |
| `cashbackText` | string\|null | 否 | 返现文案（PRD） |
| `rules` | string\|null | 否 | 活动规则（PRD） |
| `isActive` | boolean | 是 | 只读计算值：`enabled` 且当前时间在活动区间内（PRD REQ-ADM-067「超出活动时间自动关闭」；字段为设计建议） |
| `updatedBy` | string\|null | 否 | 最近更新人 ID |
| `updatedAt` | string(date-time) | 是 | 最近更新时间 |

### 2.16 AboutConfig（响应）与 AgreementVersionRef

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `appVersion` | string | 是 | App 展示版本号（PRD REQ-ADM-068） |
| `servicePhone` | string | 是 | 客服电话（PRD） |
| `workHours` | string | 是 | 工作时间（PRD） |
| `downloadUrl` | string | 是 | 下载页链接（PRD） |
| `agreementVersions` | AgreementVersionRef[] | 是 | 当前生效协议版本（PRD「当前生效协议版本」） |
| `updatedBy` | string\|null | 否 | 最近更新人 ID |
| `updatedAt` | string(date-time) | 是 | 最近更新时间 |

**AgreementVersionRef**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 协议版本 ID（agreement.id） |
| `type` | string | 是 | 同 §2.10 type |
| `version` | string | 是 | 同 §2.10 version |
| `effectiveAt` | string(date-time) | 是 | 生效时间 |

## 3. 逐 operation 字段

### 3.1 API-MESSAGE-TEMPLATE-LIST — GET /shlx/message-templates（message:template:view，需登录）

**查询参数**：PageQuery（§2.1）＋下列筛选（均可选）。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 模糊匹配 `code` / `titleTpl`（设计建议） |
| `code` | string | 否 | 模板编码精确匹配，≤50（TDD §4.10） |
| `category` | string | 否 | §2.2 category（英文码为设计建议） |
| `status` | string | 否 | §2.2 status（设计建议枚举） |
| `channel` | string | 否 | `inbox` / `push`；匹配 channels 包含该值（设计建议） |
| `updatedFrom` | string(date-time) | 否 | `updated_at` 起（含） |
| `updatedTo` | string(date-time) | 否 | `updated_at` 止（含） |

**排序**：`sortBy` 允许 `updatedAt`、`code`、`category`、`status`（设计建议）；默认 `updatedAt desc`（设计建议）。

**请求体**：无。

**响应 data（PageSuccess rows[]）**：MessageTemplate（§2.2）；`total` 为总条数。

### 3.2 API-MESSAGE-TEMPLATE-CREATE — POST /shlx/message-templates（message:template:edit，需登录）

**请求体（application/json，required）**：MessageTemplateInput（§2.3）。

**响应 data**：MessageTemplate（§2.2）。

**约束**：`code` 重复 → 40903 或 40002（TDD §5.4）；新建后 `status=draft`（设计建议）；请求体不得直接设置 status。写接口带 `X-Idempotency-Key`（§1）。

### 3.3 API-MESSAGE-TEMPLATE-GET — GET /shlx/message-templates/{id}（message:template:view，需登录）

**路径参数**：`id` string，必填，message_template.id。

**请求体**：无。

**响应 data**：MessageTemplate（§2.2）。不存在 → 40401。

### 3.4 API-MESSAGE-TEMPLATE-UPDATE — PUT /shlx/message-templates/{id}（message:template:edit，需登录）

**路径参数**：`id` string，必填，message_template.id。

**请求体（application/json，required）**：MessageTemplateInput（§2.3），全量替换。

**响应 data**：MessageTemplate（§2.2）。

**约束**：已发布模板被编辑后，再次发布前仍按已发布版本生效（PRD REQ-ADM-059）；状态不允许 → 40901（TDD §5.4）。

### 3.5 API-MESSAGE-TEMPLATE-PUBLISH — POST /shlx/message-templates/{id}/publish（message:template:edit，需登录）

**路径参数**：`id` string，必填，message_template.id。

**请求体**（可选）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `remark` | string | 否 | 发布说明，≤500；**设计建议**（TDD 无此列，写操作日志） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 模板 ID |
| `code` | string | 是 | 模板编码 |
| `status` | string | 是 | 固定 `published`（设计建议枚举） |
| `publishedAt` | string(date-time) | 是 | 发布生效时间（设计建议） |
| `updatedAt` | string(date-time) | 是 | 更新时间 |

**约束**：发布前按 PRD REQ-ADM-059 / BDD SC-038 校验必填项与变量占位符（变量须已列入 `variables`，不得残留占位符），失败 → 40002；状态不允许 → 40901。

### 3.6 API-PUSH-TASK-LIST — GET /shlx/push-tasks（message:push:view，需登录）

**查询参数**：PageQuery（§2.1）＋下列筛选（均可选）。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 模糊匹配 title / content（设计建议） |
| `status` | string | 否 | TDD §4.13 push_task.status 六值 |
| `targetType` | string | 否 | §2.4 targetType |
| `pushCategory` | string | 否 | `marketing` / `transactional`（设计建议） |
| `createdBy` | string | 否 | 创建人 ID |
| `scheduleFrom` | string(date-time) | 否 | schedule_at 起（含） |
| `scheduleTo` | string(date-time) | 否 | schedule_at 止（含） |
| `createdFrom` | string(date-time) | 否 | created_at 起（含） |
| `createdTo` | string(date-time) | 否 | created_at 止（含） |

**排序**：`sortBy` 允许 `createdAt`、`scheduleAt`、`sentAt`、`status`（设计建议）。

**请求体**：无。

**响应 data（PageSuccess rows[]）**：PushTaskListItem（§2.6）；`total` 为总条数。

### 3.7 API-PUSH-TASK-CREATE — POST /shlx/push-tasks（message:push:edit，需登录）

**请求体（application/json，required）**：PushTaskCreateInput（§2.7）。

**响应 data**：PushTask（§2.4，含服务端计算的 `estimatedReachCount` 等，设计建议）。

**约束**：`target` 须与 `targetType` 匹配（identity→identities、user→userIds、city→city，均非空；all→{}，设计建议）；`linkType`≠none 时 `linkValue` 必填。`scheduleAt` 为空 → `draft`，非空 → `scheduled`（设计建议）。发送前频控按 PRD REQ-ADM-060 / BDD SC-039：营销类每日每人 ≤3 条，被过滤人数记 `filteredCount`（设计建议）。

### 3.8 API-PUSH-TASK-GET — GET /shlx/push-tasks/{id}（message:push:view，需登录）

**路径参数**：`id` string，必填，push_task.id。

**请求体**：无。

**响应 data**：PushTask（§2.4）。不存在 → 40401。

### 3.9 API-PUSH-TASK-SEND — POST /shlx/push-tasks/{id}/send（message:push:edit，需登录）

**路径参数**：`id` string，必填，push_task.id。

**请求体**：无（空对象或省略）。

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 任务 ID |
| `status` | string | 是 | 发送后状态：`sending`、`sent` 或 `partial_failed`（TDD §4.13） |
| `sentCount` | integer | 是 | 已发送数，≥0 |
| `failedCount` | integer | 是 | 失败数，≥0 |
| `filteredCount` | integer | 否 | 过滤人数（设计建议，BDD SC-039） |
| `sentAt` | string(date-time) | 否 | 发送完成时间 |

**约束**：仅 `draft` / `scheduled` 可发送（PRD REQ-ADM-060 未发送可取消；TDD §4.13 状态机），否则 → 40901；发送前再次校频控；异步发送时可先返回 `sending`（设计建议）。

### 3.10 API-PUSH-TASK-CANCEL — POST /shlx/push-tasks/{id}/cancel（message:push:edit，需登录）

**路径参数**：`id` string，必填，push_task.id。

**请求体**（可选）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `reason` | string | 否 | 取消原因，≤255；**设计建议**（TDD 无此列，写操作日志） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 任务 ID |
| `status` | string | 是 | 固定 `cancelled`（TDD §4.13） |
| `cancelledAt` | string(date-time) | 是 | 取消时间（设计建议） |

**约束**：仅未发送的 `draft` / `scheduled` 可取消（PRD REQ-ADM-060）；`sending` / `sent` 等 → 40901；取消后不再发送。

### 3.11 API-MESSAGE-RECORD-LIST — GET /shlx/message-records（message:record:view，需登录）

**查询参数**：PageQuery（§2.1）＋下列筛选（均可选）。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId` | string | 否 | 用户 ID 精确 |
| `templateCode` | string | 否 | 模板编码，≤50 |
| `category` | string | 否 | 分类（同 §2.2） |
| `channel` | string | 否 | `inbox` / `push`（设计建议，BDD SC-077） |
| `isRead` | boolean | 否 | 已读状态 |
| `bizType` | string | 否 | 业务类型，≤32 |
| `bizId` | string | 否 | 业务 ID |
| `dateFrom` | string(date-time) | 否 | 创建时间起（含） |
| `dateTo` | string(date-time) | 否 | 创建时间止（含） |
| `keyword` | string | 否 | 标题/正文模糊（设计建议） |

**排序**：`sortBy` 允许 `createdAt`、`readAt`（设计建议）；默认 `createdAt desc`（设计建议）。

**请求体**：无。

**响应 data（PageSuccess rows[]）**：MessageRecord（§2.8）；`total` 为总条数。支持按用户、模板、分类、时间查询站内信与推送记录及已读状态（PRD REQ-ADM-061、BDD SC-077）。

### 3.12 API-CUSTOMER-SERVICE-CONFIG-GET — GET /shlx/customer-service/config（message:cs:view，需登录）

**请求体**：无（无查询参数）。

**响应 data**：CustomerServiceConfig（§2.9）。

**边界**：本接口读全局客服配置；机构级招生项目客服二维码经 `/shlx/institutions/{id}` 的 `serviceQrFileId` 维护，机构 A 的项目详情优先展示机构 A 的二维码（PRD REQ-ADM-062、BDD SC-078；TDD §4.4）。

### 3.13 API-CUSTOMER-SERVICE-CONFIG-UPDATE — PUT /shlx/customer-service/config（message:cs:edit，需登录）

**请求体**（全量保存）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `channel` | string | 是 | PRD 客服渠道；设计建议 `wecom` / `third_party_online` |
| `entryUrl` | string\|null | 否 | 入口链接，≤255（TDD `entry_url`） |
| `qrFileId` | string\|null | 否 | 客服二维码文件 ID（TDD `qr_file_id`） |
| `phone` | string\|null | 否 | 客服电话，≤30（TDD `phone`） |
| `workHours` | string\|null | 否 | 工作时间，≤100（TDD `work_hours`） |
| `status` | string | 是 | 设计建议 `enabled` / `disabled` |

**响应 data**：CustomerServiceConfig（§2.9）。

**约束**：保存后 App 全局客服配置生效（BDD SC-078）；机构级二维码仍优先展示机构自己的配置；不在此报文内修改机构二维码。

### 3.14 API-AGREEMENT-LIST — GET /shlx/agreements（message:agreement:view，需登录）

**查询参数**：PageQuery（§2.1）＋下列筛选（均可选）。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `type` | string | 否 | §2.10 type（设计建议英文码） |
| `status` | string | 否 | `draft` / `published` / `archived`（PRD REQ-ADM-063；英文码设计建议） |
| `version` | string | 否 | 版本号精确匹配（TDD §4.10） |
| `effectiveFrom` | string(date-time) | 否 | effective_at 起（含） |
| `effectiveTo` | string(date-time) | 否 | effective_at 止（含） |
| `publishedFrom` | string(date-time) | 否 | published_at 起（含） |
| `publishedTo` | string(date-time) | 否 | published_at 止（含） |
| `keyword` | string | 否 | 版本号/正文模糊（设计建议） |

**排序**：`sortBy` 允许 `createdAt`、`effectiveAt`、`publishedAt`、`version`（设计建议）。

**请求体**：无。

**响应 data（PageSuccess rows[]）**：Agreement（§2.10）；`total` 为总条数。

### 3.15 API-AGREEMENT-CREATE — POST /shlx/agreements（message:agreement:edit，需登录）

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `type` | string | 是 | 设计建议 `user_agreement` / `privacy_policy`（PRD 用户协议 / 隐私政策） |
| `version` | string | 是 | 版本号，≤20；同 type 下唯一（TDD §4.10 UNIQUE(type, version)） |
| `contentRich` | string | 是 | 正文（TDD `content_rich` MEDIUMTEXT）；富文本 |
| `effectiveAt` | string(date-time) | 是 | 生效时间（TDD `effective_at`；PRD REQ-ADM-063） |

**响应 data**：Agreement（§2.10）。

**约束**：新建后 `status=draft`（设计建议，不接收 status）；同 type+version 重复 → 40903。

### 3.16 API-AGREEMENT-PUBLISH — POST /shlx/agreements/{id}/publish（message:agreement:edit，需登录）

**路径参数**：`id` string，必填，agreement.id。

**请求体**（可选）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `effectiveAt` | string(date-time) | 否 | 生效时间；不传沿用 agreement.effective_at（TDD §4.10） |
| `remark` | string | 否 | 发布说明，≤500；**设计建议**（TDD 无列，写操作日志） |

**响应 data**：Agreement（§2.10，`status=published`）。

**约束**：发布后同 type 的原 published 版本转 `archived` 且只读（PRD REQ-ADM-063、BDD SC-079）；App 关于我们展示最新已发布版本；状态不允许 → 40901。

### 3.17 API-APP-CONFIG-HOME-GET — GET /shlx/app-config/home/{identity}（config:home:view，需登录）

**路径参数**：`identity` string，必填，TDD §4.13 身份六值：`high_school`、`college`、`international`、`working`、`other`、`educator`（API-001 路径参数已定义）。

**请求体**：无。

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `identity` | string | 是 | 回显路径身份（TDD §4.13 六值） |
| `draft` | HomeConfigVersion\|null | 否 | 当前可编辑草稿：AppConfigVersionSummary（§2.12）全部字段＋`config`（HomeConfig，§2.11，必填）；无草稿为 null（设计建议） |
| `published` | AppConfigVersionSummary\|null | 否 | 当前线上生效版本摘要（设计建议：便于草稿对照线上） |

**语义**：只读草稿，不改变 App 已发布版本（BDD SC-040）。当前生效版本按 `status=published` 或 `effectiveAt` 判定（TDD §3.1：每个 config_type + identity_scope 同一时刻只有一个 published）。

### 3.18 API-APP-CONFIG-HOME-UPDATE — PUT /shlx/app-config/home/{identity}（config:home:edit，需登录）

**路径参数**：`identity` string，必填，同 §3.17。

**请求体**（保存当前身份的草稿）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `config` | HomeConfig | 是 | 完整首页配置草稿（§2.11，TDD §4.12） |
| `changeSummary` | string | 否 | 变更摘要，≤500（TDD `change_summary`） |
| `effectiveAt` | string(date-time) | 否 | 计划生效时间（TDD `effective_at`） |
| `baseVersionId` | string | 否 | 客户端正在编辑的草稿版本 ID；若传须与当前草稿一致，冲突 → 40902（设计建议） |

**响应 data**：HomeConfigVersion（§2.12 的 summary 字段＋`config`）。

**语义**：只保存草稿，App 仍读已发布版本（BDD SC-040）；不修改线上配置。保存会写 `app_config_version` 并算变更摘要（TDD §3.1、PRD REQ-ADM-069）。

### 3.19 API-APP-CONFIG-HOME-PUBLISH — POST /shlx/app-config/home/{identity}/publish（config:home:publish，需登录）

**路径参数**：`identity` string，必填，同 §3.17。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `versionId` | string | 是 | 待发布草稿版本 ID（TDD §5.3 示例字段） |
| `publishMode` | string | 是 | 设计建议取值 `IMMEDIATE` / `SCHEDULED`（TDD §5.3 示例为 `SCHEDULED`） |
| `effectiveAt` | string(date-time) | 条件必填 | `publishMode=SCHEDULED` 时必填（TDD §5.3 示例）；须晚于当前时间（设计建议） |
| `previewConfirmed` | boolean | 是 | PRD REQ-ADM-069 要求「发布前需预览确认」；字段名为设计建议，须为 true |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `versionId` | string | 是 | 被发布版本 ID |
| `versionNo` | integer | 是 | TDD §5.3 示例响应 `versionNo` |
| `status` | string | 是 | 立即=`published`，定时=`scheduled`（TDD §5.3 示例）；与 TDD §3.1 的枚举差异见 §4 |
| `effectiveAt` | string(date-time)\|null | 否 | 生效时间 |
| `publishedAt` | string(date-time)\|null | 否 | 立即发布的发布时间；定时可为 null |

**约束**：只有 draft 版本可发布；发布后每个 config_type+identity_scope 只保留一个 published 版本（TDD §3.1）；发布触发缓存 `cfg:home:{identity}` 失效（TDD §3.1）；无效状态 → 40901。

### 3.20 API-APP-CONFIG-HOME-VERSION-LIST — GET /shlx/app-config/home/{identity}/versions（config:home:view，需登录）

**路径参数**：`identity` string，必填，同 §3.17。

**查询参数**：PageQuery（§2.1）＋下列筛选（均可选）。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `status` | string | 否 | `draft` / `published` / `archived`（TDD §3.1） |
| `effectiveFrom` | string(date-time) | 否 | effective_at 起（含） |
| `effectiveTo` | string(date-time) | 否 | effective_at 止（含） |
| `publishedFrom` | string(date-time) | 否 | published_at 起（含） |
| `publishedTo` | string(date-time) | 否 | published_at 止（含） |
| `keyword` | string | 否 | change_summary 模糊（设计建议） |

**排序**：`sortBy` 允许 `versionNo`、`createdAt`、`effectiveAt`、`publishedAt`（设计建议）；默认 `versionNo desc`（设计建议）。

**请求体**：无。

**响应 data（PageSuccess rows[]）**：AppConfigVersionSummary（§2.12）；`total` 为总条数。

### 3.21 API-APP-CONFIG-HOME-ROLLBACK — POST /shlx/app-config/home/{identity}/rollback（config:home:publish，需登录）

**路径参数**：`identity` string，必填，同 §3.17。

**请求体**（application/json，required）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `versionId` | string | 是 | 要回滚到的历史版本 ID |
| `changeSummary` | string | 否 | 新版本变更摘要，≤500（设计建议） |
| `previewConfirmed` | boolean | 是 | PRD REQ-ADM-069 的预览确认要求；字段为设计建议，须为 true |
| `effectiveAt` | string(date-time) | 否 | 新版本生效时间；默认立即（设计建议） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `versionId` | string | 是 | 新生成的版本 ID |
| `versionNo` | integer | 是 | 新版本号，继续递增（TDD §3.1 回滚原则） |
| `sourceVersionId` | string | 是 | 被回滚的历史版本 ID |
| `status` | string | 是 | 固定 `published`（设计建议） |
| `effectiveAt` | string(date-time)\|null | 否 | 新版本生效时间 |
| `publishedAt` | string(date-time) | 是 | 新版本发布时间 |
| `createdAt` | string(date-time) | 是 | 新版本创建时间 |

**约束**：取历史版本快照生成新版本，不修改历史记录（TDD §3.1）；`version_no` 递增；回滚后 1 分钟内 App 生效（BDD SC-041，清 `cfg:home:{identity}` 缓存）；同 config_type+identity_scope 只保留一个 published（TDD §3.1）。

### 3.22 API-APP-CONFIG-SEARCH-GET — GET /shlx/app-config/search（config:search:view，需登录）

**请求体**：无（无查询参数）。

**响应 data**：SearchConfig（§2.13）。

**语义**：返回综合搜索热词、圈子搜索热词、闪留学热点与「大家都在测」院校列表；在生效时间内按 `sort` 展示（PRD REQ-ADM-065、BDD SC-080）。

### 3.23 API-APP-CONFIG-SEARCH-UPDATE — PUT /shlx/app-config/search（config:search:edit，需登录）

**请求体**（整份配置保存）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `hotSearchWords` | HotSearchWord[] | 是 | 全量热词，元素见 §2.13（综合/圈子由 scene 区分） |
| `hotSpots` | HotSpot[] | 是 | 全量闪留学热点，元素见 §2.13 |
| `rateHotUniversities` | RateHotUniversity[] | 是 | 全量「大家都在测」院校，元素见 §2.13 |
| `effectiveAt` | string(date-time) | 否 | 整份配置生效时间 |
| `changeSummary` | string | 否 | 变更摘要，≤500（设计建议） |

**响应 data**：SearchConfig（§2.13）。

**约束**：按 PRD REQ-ADM-065 支持排序与生效时间；超出生效区间不展示（BDD SC-080）。TDD §5.2 对该路径仅 GET/PUT、无发布接口；本稿暂定 PUT 保存即生效（设计建议，见 §4）。

### 3.24 API-APP-CONFIG-SWITCH-GET — GET /shlx/app-config/switches（config:switch:view，需登录）

**请求体**：无（无查询参数）。

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `switches` | FeatureSwitch[] | 是 | 全部功能开关，字段见 §2.14；PRD REQ-ADM-066 的九项开关 |
| `updatedAt` | string(date-time) | 否 | 最近更新时间（设计建议） |

### 3.25 API-APP-CONFIG-SWITCH-UPDATE — PUT /shlx/app-config/switches（config:switch:edit，需登录）

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `switches` | FeatureSwitchInput[] | 是 | 开关批量保存（按 switchKey 唯一）；元素见 §2.14 |
| `expectedUpdatedAt` | string(date-time) | 否 | 并发保护（设计建议；冲突 40902） |

**响应 data**：同 §3.24 的 `{ switches, updatedAt }`。

**约束**：支持全量与按身份两种范围（PRD REQ-ADM-066）；关闭后 App 入口隐藏且接口侧同步校验（直接访问返回 40401 或隐藏标识，BDD SC-042）；保存后触发 `cfg:switch` 缓存失效（TDD §3.1）；暂定 PUT 保存即生效（见 §4）。

### 3.26 API-APP-CONFIG-INVITE-GET — GET /shlx/app-config/invite（config:invite:view，需登录）

**请求体**：无（无查询参数）。

**响应 data**：InviteConfig（§2.15）。

**语义**：`isActive` 只读计算；未配置或超过活动时间自动关闭，App 邀请好友页不开放（PRD REQ-ADM-067、BDD SC-081）。

### 3.27 API-APP-CONFIG-INVITE-UPDATE — PUT /shlx/app-config/invite（config:invite:edit，需登录）

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `enabled` | boolean | 是 | 活动开关（PRD） |
| `startAt` | string(date-time) | 条件必填 | enabled=true 时必填（活动时间，PRD） |
| `endAt` | string(date-time) | 条件必填 | enabled=true 时必填；须晚于 startAt（设计建议） |
| `couponAmount` | number | 条件必填 | 优惠券面额，单位人民币元，2 位小数（PRD；TDD §4.1）；enabled=true 时必填 |
| `cashbackText` | string | 条件必填 | 返现文案；enabled=true 时必填（PRD） |
| `rules` | string | 条件必填 | 活动规则；enabled=true 时必填（PRD） |

**响应 data**：InviteConfig（§2.15）。

**约束**：配置完整且开关有效时才开放（BDD SC-081）；活动过期自动关闭；保存后自动计算 isActive。

### 3.28 API-APP-CONFIG-ABOUT-GET — GET /shlx/app-config/about（config:about:view，需登录）

**请求体**：无（无查询参数）。

**响应 data**：AboutConfig（§2.16）。

**语义**：展示 App 版本号、客服电话、工作时间、下载页链接与当前生效协议版本（PRD REQ-ADM-068、BDD SC-082）。

### 3.29 API-APP-CONFIG-ABOUT-UPDATE — PUT /shlx/app-config/about（config:about:edit，需登录）

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `appVersion` | string | 是 | App 展示版本号（PRD） |
| `servicePhone` | string | 是 | 客服电话（PRD） |
| `workHours` | string | 是 | 工作时间（PRD） |
| `downloadUrl` | string | 是 | 下载页链接（PRD） |
| `agreementVersionIds` | string[] | 否 | 当前生效协议版本的 agreement.id 列表（设计建议；PRD 要求维护当前生效协议版本；须为已发布版本） |

**响应 data**：AboutConfig（§2.16）。

**约束**：App 关于我们展示的版本号、电话、工作时间、下载链接更新后生效，当前协议版本须与运营配置一致（BDD SC-082）。

## 4. 待确认与遗留问题

1. **全身份默认首页配置缺路径编码（RF-17 已采纳）**：PRD REQ-ADM-064 要求「全身份默认配置 + 按身份覆盖」。RF-17 裁决（2026-12-20）：`home/{identity}` 支持 `default`/`all` 枚举约定（RF-ADDENDUM A-06），1.2.0 在 API 契约层补入允许值；**当前后端首版仅支持六身份与 PUT 即生效，`default/all` 的持久化与覆盖合并随 DATA-001 1.2.0/后端实现落地，未实现前不得返回伪默认数据**。
2. **定时发布 status 与版本状态枚举不一致（RF-17 已裁决）**：RF-17 采纳 `scheduled` 作为定时任务态；落表状态（`app_config_version.status` 或调度任务态）随 DATA/后端 1.2.0 明确。本稿响应保留 `scheduled`。
3. **非首页配置缺发布/版本接口**：PRD REQ-ADM-069 要求配置「草稿 → 预览 → 发布 → 版本记录」，TDD §5.2 对 /app-config/search、/switches、/invite、/about 只有 GET/PUT，无 publish / versions。本稿暂定 PUT 保存即生效（设计建议）；需 CR 决定是否补接口或纳入同一套发布流程。
4. **数据模型字段缺口（RF-17 已采纳，1.2.0 落 API；物理列随 DATA-001 1.2.0）**：`push_task.pushCategory`、`filteredCount`、`estimatedReachCount`；`message_record.channel`；`message_template.publishedAt`；`app_config_version.updatedAt`（RF-ADDENDUM A-05）。这些字段在本文件各响应表中已列；对应 DDL 列（`push_category`、`filtered_count`、`estimated_reach_count`、`channel`、`published_at`、`updated_at`）由 DATA-001 1.2.0 增补，本 PR 不改 DATA 文件。
5. **英文枚举未在 TDD §4.13 定义**：message_template 的 category / channels / status、agreement 的 type / status、config_type、开关 identityScope 表示法、搜索 scene 等，本稿均为「设计建议」码，待字典确认。
6. **X-Sensitive-Token 适用面**：TDD §3.2 要求「修改关键配置」带二次验证，但 §5.1 与 API-001 未逐接口绑定。本稿未将其设为必填，需评审确认哪些算关键配置。
7. **ID 类型归一**：本稿按类型约定把 ID 全写为 string；API-001 现有 `{id}` 仍暂标 integer，下一版并入时需统一（不改 1.0.0 原文）。
