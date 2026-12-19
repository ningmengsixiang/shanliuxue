---
project_id: shanliuxue
doc_id: API-001-FIELDS-004
doc_type: API-FIELDS
spec_version: 1.0.0
status: 已批准
owner: 架构
updated_at: 2026-12-18
changelog:
  - 0.1.0 | 2026-12-18 | 内容中心、话题热点与文件字段级契约增补（43 个 operation）；未改冻结 API-001 原文，待 CR-002 并入
---

# API-001 字段级契约增补 004：内容中心、话题热点与文件

> 配合 [API-001.yaml](API-001.yaml) 1.0.0 使用的字段级补充草案，不修改冻结基线原文；格式与通用约定沿用 [API-001-FIELDS-001.md](API-001-FIELDS-001.md)，待 CR-002 批准后并入 API-001 下一版。
> 范围：**43 个 operation** —— 招生项目 6、机构 4、学分转化 8、服务方案 6、科研讲座 6、话题 5、热词/热点/大家都在测 6、文件 2。覆盖全部指定 x-api-id。本批没有审核/回滚 operation；发布/下线与话题推荐的动作字段见 §2.2、§3.35。

## 1. 通用约定（本批）

- 响应包络沿用 API-001：单对象/动作为 `R<T>{code,msg,data,requestId?}`；列表为 `TableDataInfo{code,msg,rows,total,requestId?}`（无 `data` 包络，`rows` 即列表数组，前端适配器映射为 items）。成功 `code` 暂按 200（CLAR-009 已确认，沿用 API-001）。
- 43 个 operation 均需登录：`Authorization: Bearer <accessToken>`。标题括号里是 `x-permission`；`API-FILE-UPLOAD-TOKEN` 与 `API-FILE-PREVIEW` 的 `x-permission: null` 即“登录即可”，无额外权限码。
- 状态变更类写操作（POST/PUT）须带 `X-Idempotency-Key`（TDD §3.2）；重复请求返回首次结果。`API-FILE-PREVIEW` 对 `isPrivate=1` 的敏感文件要求 `X-Sensitive-Token`（TDD §3.2），缺失返回 40103。
- 路径参数：`{id}` 为 string（对外 ID 用字符串）；`{code}` 为 `credit_intro_page.code`（≤32，TDD §4.4）。
- 字段名为 TDD §4 列名转 lowerCamelCase；只读联表/派生字段在说明中注「设计建议」。时间用带时区的 ISO 8601 date-time；纯日期用 string。
- 金额统一用 `string` 十进制字符串（最多 2 位小数，不用浮点），字段名后缀 `Usd`/`Cny` 标识币种（TDD §4.1 的 DECIMAL 列）；与 API-002 `Money.amount` 的十进制字符串口径一致。比率用 `number`，0–100，最多 2 位小数。
- 内容状态 `status` 取 TDD §4.13 的 `content.status`：`draft` / `published` / `offline`；新建默认 `draft`（TDD §3.1）。TDD §4.4 未给枚举的 status（机构、热词/热点/院校配置）在对应对象说明中标注「设计建议」。
- 「必填」列为字段级契约；TDD §4 只给列名/长度/枚举、未逐列声明 NOT NULL，因此**未在说明中引用文档依据的必填性均为「设计建议」**。对象的「必填」表示响应必有该键；「否」表示可为 null 或省略。
- `PageQuery` 沿用 API-001 的 Page/PageSize/SortBy/SortOrder（§2.1）。筛选参数与 `sortBy` 白名单是字段级补充（TDD §5.1 只说支持排序，未列白名单，故为设计建议）。
- 本批 PUT 按「整对象覆盖」：可选字段未传按 null/空数组处理；此 PUT 语义为设计建议（API-001 未定义 PUT 局部/全量语义）。只读字段（id、status、createdAt、updatedAt、联表名等）不进请求体；状态只能由 publish/offline 或「话题推荐/停用」动作改变。

## 2. 共享对象

### 2.1 PageQuery（分页/排序查询参数）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `page` | integer | 否 | 页码，≥1，默认 1（API-001 Page） |
| `pageSize` | integer | 否 | 每页条数，1–100，默认 20（API-001 PageSize） |
| `sortBy` | string | 否 | 排序字段；白名单见各列表 operation（设计建议） |
| `sortOrder` | string | 否 | `asc` 或 `desc`（API-001 SortOrder） |

### 2.2 内容写动作共用对象

**ContentActionRequest（所有 publish/offline 的请求体，application/json）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `remark` | string | 否 | 发布/下线说明，≤255；发布时写入 `content_version.remark`（TDD §4.4），下线写入操作日志（TDD §3.3） |
| `expectedUpdatedAt` | string(date-time) | 否 | 设计建议：并发校验值；与当前 `updatedAt` 不一致返回 40902（TDD §5.4）；不传不校验 |

**ContentPublishResult（publish 响应 data）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 内容 ID |
| `status` | string | 是 | 发布后为 `published`（TDD §4.13） |
| `versionId` | string | 是 | 本次生成的 `content_version.id`（TDD §3.1） |
| `versionNo` | integer | 是 | `content_version.version_no`，当前版本号 +1（TDD §3.1） |
| `updatedAt` | string(date-time) | 是 | 主表 `updated_at` |

**ContentOfflineResult（offline 响应 data）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 内容 ID |
| `status` | string | 是 | 下线后为 `offline`（TDD §3.1） |
| `updatedAt` | string(date-time) | 是 | 主表 `updated_at` |

**ContentWriteResult（create/update 响应 data）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 内容 ID |
| `status` | string | 是 | 保存后状态：新建为 `draft`，编辑保留原状态（TDD §3.1） |
| `updatedAt` | string(date-time) | 是 | 主表 `updated_at` |

### 2.3 招生项目对象（TDD §4.4 `enrollment_project` / PRD REQ-ADM-019）

**EnrollmentProject（GET/LIST 的 data/rows[]）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `enrollment_project.id` |
| `name` | string | 是 | 项目名，≤200 |
| `universityId` | string | 是 | 所属院校 ID |
| `universityNameZh` | string 或 null | 否 | 只读联表 `university.cn_name`（设计建议） |
| `universityNameEn` | string 或 null | 否 | 只读联表 `university.en_name`（设计建议） |
| `institutionId` | string 或 null | 否 | 所属机构 ID；决定客服二维码（REQ-ADM-019、SC-014） |
| `institutionName` | string 或 null | 否 | 只读联表 `institution.name`（设计建议） |
| `majorTags` | string[] | 是 | 相关专业标签（`major_tags` JSON 数组） |
| `duration` | string 或 null | 否 | 学制，≤50 |
| `tuitionText` | string 或 null | 否 | 学费文本，≤100 |
| `admissionRateMin` | number 或 null | 否 | 录取率区间下限，0–100，2 位小数（DECIMAL(5,2)） |
| `admissionRateMax` | number 或 null | 否 | 录取率区间上限；须 ≥ min（TDD §3.1 费用区间校验） |
| `deadlineText` | string 或 null | 否 | 申请截止时间文本，≤255 |
| `termText` | string 或 null | 否 | 申请学期，≤255 |
| `introRich` | string 或 null | 否 | 专业简介，富文本（MEDIUMTEXT） |
| `totalCostMinUsd` | string 或 null | 否 | 总花费下限（USD；2 位小数十进制字符串；DECIMAL(10,2)） |
| `totalCostMaxUsd` | string 或 null | 否 | 总花费上限（USD）；须 ≥ min |
| `applicationFeeUsd` | string 或 null | 否 | 申请费（USD，2 位小数） |
| `status` | string | 是 | `content.status`：draft / published / offline（TDD §4.13） |
| `sort` | integer | 是 | 排序值，默认 0（TDD §4.4 sort） |
| `createdBy` | string 或 null | 否 | 创建人 ID（TDD `created_by`） |
| `createdAt` | string(date-time) | 是 | 创建时间（TDD §4.1） |
| `updatedAt` | string(date-time) | 是 | 更新时间（TDD §4.1） |

**EnrollmentProjectUpsert（POST/PUT 请求体，application/json）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `name` | string | 是 | 项目名，≤200（设计建议必填） |
| `universityId` | string | 是 | 所属院校 ID（设计建议必填） |
| `institutionId` | string 或 null | 否 | 所属机构 ID |
| `majorTags` | string[] | 否 | 相关专业标签，默认 [] |
| `duration` | string 或 null | 否 | ≤50 |
| `tuitionText` | string 或 null | 否 | ≤100 |
| `admissionRateMin` | number 或 null | 否 | 0–100，≤ admissionRateMax |
| `admissionRateMax` | number 或 null | 否 | 0–100 |
| `deadlineText` | string 或 null | 否 | ≤255 |
| `termText` | string 或 null | 否 | ≤255 |
| `introRich` | string 或 null | 否 | 富文本 |
| `totalCostMinUsd` | string 或 null | 否 | USD，2 位小数，≤ max |
| `totalCostMaxUsd` | string 或 null | 否 | USD，2 位小数 |
| `applicationFeeUsd` | string 或 null | 否 | USD，2 位小数 |
| `sort` | integer | 否 | 默认 0 |

### 2.4 机构与客服二维码对象（TDD §4.4 `institution`）

**Institution（GET/LIST 的 data/rows[]）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `institution.id` |
| `name` | string | 是 | 机构名，≤100 |
| `serviceQrFileId` | string 或 null | 否 | 客服二维码文件 ID（TDD `service_qr_file_id`）；上传走 API-FILE-UPLOAD-TOKEN，预览走 API-FILE-PREVIEW |
| `contactName` | string 或 null | 否 | 联系人，≤50 |
| `status` | string | 是 | 设计建议：`enabled` / `disabled`（TDD §4.4 未给 `institution.status` 枚举，未冻结） |
| `createdAt` | string(date-time) | 是 | 创建时间（TDD §4.1） |
| `updatedAt` | string(date-time) | 是 | 更新时间（TDD §4.1） |

**InstitutionUpsert（POST/PUT 请求体，application/json）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `name` | string | 是 | 机构名，≤100（设计建议必填） |
| `serviceQrFileId` | string 或 null | 否 | 客服二维码文件 ID |
| `contactName` | string 或 null | 否 | 联系人，≤50 |
| `status` | string | 否 | 设计建议：enabled / disabled；省略由服务端按当前值/默认启用处理 |

### 2.5 学分转化项目对象（TDD §4.4 `credit_project` / PRD REQ-ADM-020）

**CreditProject（GET/LIST 的 data/rows[]）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `credit_project.id` |
| `name` | string | 是 | 项目名，≤200 |
| `universityId` | string | 是 | 院校 ID |
| `universityName` | string 或 null | 否 | 只读联表 `university.cn_name`（设计建议） |
| `nature` | string | 是 | 性质：`PUBLIC` / `PRIVATE`（PRD REQ-ADM-020 公立/私立；与 API-002 `CreditProjectSummary.ownership` 枚举对齐） |
| `serviceFeeCny` | string 或 null | 否 | 服务费（人民币，2 位小数十进制字符串；TDD `service_fee_cny` DECIMAL(12,2)） |
| `countryCode` | string 或 null | 否 | 国家/地区代码，≤10（TDD `country_code`） |
| `introRich` | string 或 null | 否 | 简介，富文本 |
| `status` | string | 是 | `content.status`：draft / published / offline（TDD §4.13） |
| `sort` | integer | 是 | 排序值（TDD sort） |
| `createdAt` | string(date-time) | 是 | 创建时间（TDD §4.1） |
| `updatedAt` | string(date-time) | 是 | 更新时间（TDD §4.1） |

**CreditProjectUpsert（POST/PUT 请求体，application/json）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `name` | string | 是 | 项目名，≤200（设计建议必填） |
| `universityId` | string | 是 | 院校 ID（设计建议必填） |
| `nature` | string | 是 | PUBLIC / PRIVATE（同响应） |
| `serviceFeeCny` | string 或 null | 否 | 人民币，2 位小数 |
| `countryCode` | string 或 null | 否 | ≤10 |
| `introRich` | string 或 null | 否 | 富文本 |
| `sort` | integer | 否 | 默认 0 |

### 2.6 学分转化入口说明页对象（TDD §4.4 `credit_intro_page` / PRD REQ-ADM-020）

**CreditIntroPage（GET/PUT 响应 data）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `credit_intro_page.id` |
| `code` | string | 是 | 页面稳定编码，≤32，UNIQUE（TDD §4.4）；“什么是学分转化/转化流程”的 code 取值未在 TDD 枚举，由初始化数据定义 |
| `title` | string | 是 | 标题，≤200（PRD：标题） |
| `contentRich` | string 或 null | 否 | 正文，富文本（PRD：正文） |
| `status` | string | 是 | `content.status`：draft / published / offline（TDD §4.13） |
| `updatedBy` | string 或 null | 否 | 最后修改人 ID（TDD `updated_by`） |
| `createdAt` | string(date-time) | 是 | 创建时间（TDD §4.1） |
| `updatedAt` | string(date-time) | 是 | 更新时间（TDD `updated_at`） |

**CreditIntroPageUpsert（PUT 请求体，application/json）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `title` | string | 是 | 标题，≤200（设计建议必填；PRD 要求可维护标题与正文） |
| `contentRich` | string 或 null | 否 | 正文，富文本 |
| `status` | string | 否 | `content.status` 之一；省略保持原状态（设计建议；本页无独立 publish 接口） |

### 2.7 服务方案对象（TDD §4.4 `service_plan` / PRD REQ-ADM-021）

**ServicePlan（GET/LIST 的 data/rows[]）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `service_plan.id` |
| `name` | string | 是 | 方案名，≤200 |
| `countryCode` | string 或 null | 否 | 国家/地区代码，≤10 |
| `applyStage` | string 或 null | 否 | 申请阶段，≤20；TDD §4.13 未给枚举，不臆造 |
| `targetAudience` | string 或 null | 否 | 适用人群，≤255 |
| `includedServices` | string[] | 是 | 包含服务（TDD `included_services` JSON 数组，元素为文本） |
| `priceMin` | string 或 null | 否 | 价格区间下限（2 位小数十进制字符串；币种/周期见 `priceUnit`） |
| `priceMax` | string 或 null | 否 | 价格区间上限；须 ≥ min（TDD §3.1 费用区间校验） |
| `priceUnit` | string 或 null | 否 | 价格单位，≤20 |
| `introRich` | string 或 null | 否 | 方案简介，富文本 |
| `status` | string | 是 | `content.status`：draft / published / offline（TDD §4.13） |
| `sort` | integer | 是 | 排序值（TDD sort） |
| `createdAt` | string(date-time) | 是 | 创建时间（TDD §4.1） |
| `updatedAt` | string(date-time) | 是 | 更新时间（TDD §4.1） |

**ServicePlanUpsert（POST/PUT 请求体，application/json）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `name` | string | 是 | 方案名，≤200（设计建议必填） |
| `countryCode` | string 或 null | 否 | ≤10 |
| `applyStage` | string 或 null | 否 | ≤20 |
| `targetAudience` | string 或 null | 否 | ≤255 |
| `includedServices` | string[] | 否 | JSON 数组，默认 [] |
| `priceMin` | string 或 null | 否 | 2 位小数字符串 |
| `priceMax` | string 或 null | 否 | ≥ priceMin |
| `priceUnit` | string 或 null | 否 | ≤20 |
| `introRich` | string 或 null | 否 | 富文本 |
| `sort` | integer | 否 | 默认 0 |

### 2.8 科研讲座对象（TDD §4.4 `lecture` / PRD REQ-ADM-022）

**Lecture（GET/LIST 的 data/rows[]）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `lecture.id` |
| `title` | string | 是 | 标题，≤200 |
| `coverFileId` | string 或 null | 否 | 封面文件 ID |
| `durationSeconds` | integer | 是 | 时长（秒），≥0（TDD `duration_seconds`） |
| `playCount` | integer | 是 | 播放量，≥0；系统统计，可人工初始化（PRD REQ-ADM-022） |
| `publishedAt` | string(date-time) 或 null | 否 | 发布日期（TDD `published_at`） |
| `introRich` | string 或 null | 否 | 简介，富文本 |
| `videoFileId` | string 或 null | 否 | 视频文件 ID（首期只做录播，PRD REQ-ADM-022） |
| `universityIds` | string[] | 是 | 相关院校 ID 数组（TDD `university_ids` JSON） |
| `teacherIds` | string[] | 是 | 相关老师 ID 数组（TDD `teacher_ids` JSON） |
| `status` | string | 是 | `content.status`：draft / published / offline（TDD §4.13） |
| `sort` | integer | 是 | 推荐排序值（PRD：推荐排序；TDD sort） |
| `createdAt` | string(date-time) | 是 | 创建时间 |
| `updatedAt` | string(date-time) | 是 | 更新时间 |

**LectureUpsert（POST/PUT 请求体，application/json）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `title` | string | 是 | 标题，≤200（设计建议必填） |
| `coverFileId` | string 或 null | 否 | 封面文件 ID |
| `durationSeconds` | integer | 是 | ≥0（设计建议必填） |
| `playCount` | integer | 否 | ≥0；允许人工初始化（PRD） |
| `publishedAt` | string(date-time) 或 null | 否 | 发布日期；不传由发布动作按当前时间写（设计建议） |
| `introRich` | string 或 null | 否 | 富文本 |
| `videoFileId` | string 或 null | 否 | 视频文件 ID |
| `universityIds` | string[] | 否 | 默认 [] |
| `teacherIds` | string[] | 否 | 默认 [] |
| `sort` | integer | 否 | 默认 0 |

### 2.9 话题对象（TDD §4.4 `topic` / PRD REQ-ADM-029）

**Topic（GET/LIST 的 data/rows[]）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `topic.id` |
| `name` | string | 是 | 话题名，≤100，UNIQUE |
| `description` | string 或 null | 否 | 简介，≤500 |
| `coverFileId` | string 或 null | 否 | 封面文件 ID |
| `browseCount` | integer | 是 | 浏览量，≥0（只读统计） |
| `postCount` | integer | 是 | 帖子数，≥0（只读统计） |
| `isOfficial` | boolean | 是 | 是否官方话题（TDD `is_official`） |
| `isRecommended` | boolean | 是 | 是否推荐（TDD `is_recommended`） |
| `sort` | integer | 是 | 推荐排序值（TDD sort） |
| `status` | string | 是 | `content.status`：draft / published / offline（TDD §4.13） |
| `createdAt` | string(date-time) | 是 | 创建时间（TDD §4.1） |
| `updatedAt` | string(date-time) | 是 | 更新时间（TDD §4.1） |

**TopicUpsert（POST/PUT 请求体，application/json）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `name` | string | 是 | 话题名，≤100，UNIQUE（重名按 TDD §5.4 40903） |
| `description` | string 或 null | 否 | ≤500 |
| `coverFileId` | string 或 null | 否 | 封面文件 ID |
| `isOfficial` | boolean | 否 | 默认 false |
| `isRecommended` | boolean | 否 | 默认 false |
| `sort` | integer | 否 | 默认 0 |

> TDD §4.4 的 `topic` 没有独立的置顶列（无 `is_top`）。PRD REQ-ADM-029 的“置顶”只能按 §3.35 的设计建议由 `sort` 语义承接，须架构确认/CR，不得当作已冻结字段。

### 2.10 搜索热词配置对象（TDD §4.4 `hot_search` / PRD REQ-ADM-065）

**HotSearchItem（items 元素）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `hot_search.id`；保存时省略视为新增（设计建议） |
| `scene` | string | 是 | 场景，≤20；API-002 `/app/search/hot` 的 scene 为 global / community / mall（TDD §4.4 未单独枚举） |
| `keyword` | string | 是 | 热词，≤100 |
| `sort` | integer | 是 | 排序值 |
| `status` | string | 是 | 设计建议：enabled / disabled（TDD 未给枚举） |
| `startAt` | string(date-time) 或 null | 否 | 生效开始（TDD `start_at`） |
| `endAt` | string(date-time) 或 null | 否 | 生效结束（TDD `end_at`）；生效时间外不展示（SC-080） |
| `createdAt` | string(date-time) | 否 | 只读（TDD §4.1） |
| `updatedAt` | string(date-time) | 否 | 只读（TDD §4.1） |

**HotSearchConfig（GET/PUT 响应 data）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `items` | HotSearchItem[] | 是 | 热词配置 |
| `updatedAt` | string(date-time) 或 null | 否 | 最近保存时间（设计建议） |

**HotSearchConfigSave（PUT 请求体，application/json）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `items` | HotSearchItem[] | 是 | 全量覆盖该配置集合；id 省略视为新增（设计建议） |
| `expectedUpdatedAt` | string(date-time) | 否 | 设计建议：并发校验值；不一致返回 40902 |

### 2.11 闪留学热点配置对象（TDD §4.4 `ugc_hot_spot` / PRD REQ-ADM-029、065）

**UgcHotSpotItem（items 元素）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `ugc_hot_spot.id`；保存时省略视为新增（设计建议） |
| `title` | string | 是 | 标题，≤200 |
| `heatValue` | string | 是 | 热度值，≤30（TDD `heat_value` VARCHAR(30)，不是数值类型；API-002 CommunityHot.hotSpots.heat 也是 string） |
| `topicId` | string 或 null | 否 | 跳转话题 ID（TDD `topic_id`） |
| `topicName` | string 或 null | 否 | 只读联表话题名（设计建议） |
| `sort` | integer | 是 | 排序值 |
| `status` | string | 是 | 设计建议：enabled / disabled（TDD 未给枚举） |
| `startAt` | string(date-time) 或 null | 否 | 设计建议：生效开始；TDD §4.4 表无此列，PRD REQ-ADM-065 要求支持生效时间，需 CR 补列 |
| `endAt` | string(date-time) 或 null | 否 | 设计建议：生效结束；同上 |
| `createdAt` | string(date-time) | 否 | 只读（TDD §4.1） |
| `updatedAt` | string(date-time) | 否 | 只读（TDD §4.1） |

**UgcHotSpotConfig（GET/PUT 响应 data）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `items` | UgcHotSpotItem[] | 是 | 热点配置 |
| `updatedAt` | string(date-time) 或 null | 否 | 最近保存时间（设计建议） |

**UgcHotSpotConfigSave（PUT 请求体，application/json）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `items` | UgcHotSpotItem[] | 是 | 全量覆盖该配置集合；id 省略视为新增（设计建议） |
| `expectedUpdatedAt` | string(date-time) | 否 | 设计建议：并发校验值；不一致返回 40902 |

### 2.12 大家都在测院校配置对象（TDD §4.4 `rate_hot_university` / PRD REQ-ADM-065）

**RateHotUniversityItem（items 元素）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | `rate_hot_university.id`；保存时省略视为新增（设计建议） |
| `universityId` | string | 是 | 院校 ID；TDD UNIQUE(university_id)，同院校只能一条 |
| `universityName` | string 或 null | 否 | 只读联表院校名（设计建议） |
| `sort` | integer | 是 | 排序值 |
| `status` | string | 是 | 设计建议：enabled / disabled（TDD 未给枚举） |
| `startAt` | string(date-time) 或 null | 否 | 设计建议：生效开始；TDD 表无此列，PRD REQ-ADM-065 要求支持生效时间，需 CR 补列 |
| `endAt` | string(date-time) 或 null | 否 | 设计建议：生效结束；同上 |
| `createdAt` | string(date-time) | 否 | 只读（TDD §4.1） |
| `updatedAt` | string(date-time) | 否 | 只读（TDD §4.1） |

**RateHotUniversityConfig（GET/PUT 响应 data）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `items` | RateHotUniversityItem[] | 是 | 院校配置列表 |
| `updatedAt` | string(date-time) 或 null | 否 | 最近保存时间（设计建议） |

**RateHotUniversityConfigSave（PUT 请求体，application/json）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `items` | RateHotUniversityItem[] | 是 | 全量覆盖该配置集合；id 省略视为新增（设计建议） |
| `expectedUpdatedAt` | string(date-time) | 否 | 设计建议：并发校验值；不一致返回 40902 |

### 2.13 文件对象（TDD §4.4 `sys_file` / §3.3 文件与敏感访问）

**FileUploadTokenRequest（POST /files/upload-token 请求体，application/json）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `fileName` | string | 是 | 原文件名，≤200（TDD `sys_file.file_name`） |
| `contentType` | string | 是 | MIME，≤100（TDD `sys_file.mime`）；不支持的类型返回 70002（TDD §5.4） |
| `fileSize` | integer | 是 | 字节数，≥1，≤524288000（NFR-005 单文件 ≤500MB；超出 70001） |
| `sha256` | string | 否 | 64 位十六进制 SHA-256（TDD `sys_file.sha256` CHAR(64)）；设计建议：由服务端核对 |
| `bizType` | string | 否 | ≤50（TDD `sys_file.biz_type`） |
| `bizId` | string | 否 | 业务对象 ID（TDD `sys_file.biz_id`） |
| `isPrivate` | boolean | 否 | 是否私有文件（TDD `sys_file.is_private`）；默认 false（设计建议） |
| `purpose` | string | 否 | 设计建议：可复用 API-002 FileUploadRequest.purpose 枚举；服务端最终白名单待确认 |

**FileUploadTicket（响应 data）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `fileId` | string | 是 | 文件记录 ID（由服务端签发；设计建议：签发凭证时建立 `sys_file` 记录） |
| `uploadUrl` | string | 是 | 对象存储直传签名 URL（请求方直接 PUT 上传） |
| `method` | string | 是 | 固定 `PUT`（与 API-002 FileUploadTicket 一致） |
| `headers` | object<string,string> | 是 | 直传时必须携带的请求头 |
| `expiresAt` | string(date-time) | 是 | 签名 URL 的绝对过期时间（短期有效） |

**FilePreview（响应 data）**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `fileId` | string | 是 | 文件 ID |
| `fileName` | string | 是 | 原文件名，≤200 |
| `mime` | string | 是 | MIME |
| `isPrivate` | boolean | 是 | 是否私有文件 |
| `previewUrl` | string | 是 | 5 分钟有效的签名 URL；通过图片处理参数叠加“当前登录人姓名 + 时间”水印（TDD §3.3） |
| `expiresAt` | string(date-time) | 是 | 过期时间（生成时间 +5 分钟） |
| `watermarkText` | string | 是 | 水印文本：当前登录人姓名 + 时间（TDD §3.3） |
| `expiresInSeconds` | integer | 是 | 300（设计建议：便于前端倒计时） |

## 3. 逐 operation 字段

### 3.1 API-ENROLLMENT-PROJECT-LIST — GET /shlx/enrollment-projects（content:project:view，需登录）

**请求**：无请求体。查询参数为 §2.1 `PageQuery` 加下表筛选（GET，query）。

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 项目名/院校名模糊搜索（设计建议；与 App 同路径 keyword 对齐） |
| `universityId` | string | 否 | 所属院校 ID |
| `institutionId` | string | 否 | 所属机构 ID |
| `status` | string | 否 | `draft` / `published` / `offline`（TDD §4.13） |
| `majorTag` | string | 否 | 相关专业标签包含此值（设计建议，对 major_tags JSON 匹配） |
| `termText` | string | 否 | 申请学期（设计建议） |

**sortBy 白名单**：`sort` / `createdAt` / `updatedAt`（设计建议）。
**响应 data 字段（TableDataInfo.rows[]）**：`EnrollmentProject[]`，字段表见 §2.3；`total` 为总条数。

### 3.2 API-ENROLLMENT-PROJECT-CREATE — POST /shlx/enrollment-projects（content:project:edit，需登录）

**请求体**：`EnrollmentProjectUpsert`（§2.3，application/json）。新建 `status` 固定为 `draft`（TDD §3.1），请求体不带状态；校验失败返回 40002（TDD §5.4）。
**响应 data**：`ContentWriteResult`（§2.2）。

### 3.3 API-ENROLLMENT-PROJECT-GET — GET /shlx/enrollment-projects/{id}（content:project:view，需登录）

**请求**：无请求体、无查询参数；路径参数 `id`（string，必填，招生项目 ID）。
**响应 data**：`EnrollmentProject`（§2.3）；不存在返回 40401。

### 3.4 API-ENROLLMENT-PROJECT-UPDATE — PUT /shlx/enrollment-projects/{id}（content:project:edit，需登录）

**请求**：路径参数 `id`（string，必填）；请求体为 `EnrollmentProjectUpsert`（§2.3，application/json）。
**响应 data**：`ContentWriteResult`（§2.2）。已发布对象被编辑时当前 `content_version` 快照不变，App 继续展示已发布快照；重新发布后才替换快照（TDD §3.1）。

### 3.5 API-ENROLLMENT-PROJECT-PUBLISH — POST /shlx/enrollment-projects/{id}/publish（content:project:publish，需登录）

**请求**：路径参数 `id`（string，必填）；请求体为 `ContentActionRequest`（§2.2，application/json）。
**响应 data**：`ContentPublishResult`（§2.2）。发布前执行必填校验与业务校验，写新的 `content_version` 并置主表 `status=published`（TDD §3.1）；校验失败 40002、状态冲突 40901。

### 3.6 API-ENROLLMENT-PROJECT-OFFLINE — POST /shlx/enrollment-projects/{id}/offline（content:project:publish，需登录）

**请求**：路径参数 `id`（string，必填）；请求体为 `ContentActionRequest`（§2.2，application/json）。
**响应 data**：`ContentOfflineResult`（§2.2）。下线后 `status=offline`，当前 `content_version.is_current` 置 0 并记操作记录（TDD §3.1）。

### 3.7 API-INSTITUTION-LIST — GET /shlx/institutions（content:project:view，需登录）

**请求**：无请求体。查询参数为 §2.1 `PageQuery` 加下表筛选。

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 机构名/联系人模糊搜索（设计建议） |
| `status` | string | 否 | 设计建议：enabled / disabled（TDD 未给枚举） |
| `hasServiceQr` | boolean | 否 | 是否已配置客服二维码（设计建议） |

**sortBy 白名单**：`name` / `createdAt` / `updatedAt`（设计建议；TDD 表无 sort 列）。
**响应 data 字段（TableDataInfo.rows[]）**：`Institution[]`，字段表见 §2.4。

### 3.8 API-INSTITUTION-CREATE — POST /shlx/institutions（content:project:edit，需登录）

**请求体**：`InstitutionUpsert`（§2.4，application/json）。
**响应 data**：`ContentWriteResult`（§2.2）。

### 3.9 API-INSTITUTION-GET — GET /shlx/institutions/{id}（content:project:view，需登录）

**请求**：无请求体、无查询参数；路径参数 `id`（string，必填，机构 ID）。
**响应 data**：`Institution`（§2.4）。

### 3.10 API-INSTITUTION-UPDATE — PUT /shlx/institutions/{id}（content:project:edit，需登录）

**请求**：路径参数 `id`（string，必填）；请求体为 `InstitutionUpsert`（§2.4，application/json）。
**响应 data**：`ContentWriteResult`（§2.2）。`serviceQrFileId` 变更即影响该机构下招生项目详情返回的客服二维码（REQ-ADM-019、SC-014）。

### 3.11 API-CREDIT-PROJECT-LIST — GET /shlx/credit-projects（content:credit:view，需登录）

**请求**：无请求体。查询参数为 §2.1 `PageQuery` 加下表筛选。

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 项目名/院校名模糊（设计建议） |
| `universityId` | string | 否 | 院校 ID |
| `countryCode` | string | 否 | 国家/地区代码（TDD country_code） |
| `nature` | string | 否 | `PUBLIC` / `PRIVATE` |
| `status` | string | 否 | `draft` / `published` / `offline` |

**sortBy 白名单**：`sort` / `createdAt` / `updatedAt`（设计建议）。
**响应 data 字段（TableDataInfo.rows[]）**：`CreditProject[]`，字段表见 §2.5。

### 3.12 API-CREDIT-PROJECT-CREATE — POST /shlx/credit-projects（content:credit:edit，需登录）

**请求体**：`CreditProjectUpsert`（§2.5，application/json）。新建 `status` 固定 `draft`（TDD §3.1）。
**响应 data**：`ContentWriteResult`（§2.2）。

### 3.13 API-CREDIT-PROJECT-GET — GET /shlx/credit-projects/{id}（content:credit:view，需登录）

**请求**：无请求体、无查询参数；路径参数 `id`（string，必填，学分转化项目 ID）。
**响应 data**：`CreditProject`（§2.5）。

### 3.14 API-CREDIT-PROJECT-UPDATE — PUT /shlx/credit-projects/{id}（content:credit:edit，需登录）

**请求**：路径参数 `id`（string，必填）；请求体为 `CreditProjectUpsert`（§2.5，application/json）。
**响应 data**：`ContentWriteResult`（§2.2）。已发布对象编辑时 App 仍读已发布快照，重新发布才替换（TDD §3.1）。

### 3.15 API-CREDIT-INTRO-PAGE-GET — GET /shlx/credit-intro-pages/{code}（content:credit:view，需登录）

**请求**：无请求体、无查询参数；路径参数 `code`（string，必填，`credit_intro_page.code`，≤32；两个入口页 code 取值由数据初始化确定，TDD §4.4 未枚举）。
**响应 data**：`CreditIntroPage`（§2.6）。

### 3.16 API-CREDIT-INTRO-PAGE-UPDATE — PUT /shlx/credit-intro-pages/{code}（content:credit:edit，需登录）

**请求**：路径参数 `code`（string，必填）；请求体为 `CreditIntroPageUpsert`（§2.6，application/json；标题与正文，PRD REQ-ADM-020）。
**响应 data**：`CreditIntroPage`（§2.6，保存后的完整对象）。本 operation 无独立 publish 接口，状态变更按请求体 `status` 字段（设计建议）。

### 3.17 API-CREDIT-PROJECT-PUBLISH — POST /shlx/credit-projects/{id}/publish（content:credit:publish，需登录）

**请求**：路径参数 `id`（string，必填）；请求体为 `ContentActionRequest`（§2.2，application/json）。
**响应 data**：`ContentPublishResult`（§2.2）。写新 `content_version` 并置 `status=published`（TDD §3.1）。

### 3.18 API-CREDIT-PROJECT-OFFLINE — POST /shlx/credit-projects/{id}/offline（content:credit:publish，需登录）

**请求**：路径参数 `id`（string，必填）；请求体为 `ContentActionRequest`（§2.2，application/json）。
**响应 data**：`ContentOfflineResult`（§2.2）。下线后 `status=offline`、当前 `content_version.is_current` 置 0（TDD §3.1）。

### 3.19 API-SERVICE-PLAN-LIST — GET /shlx/service-plans（content:plan:view，需登录）

**请求**：无请求体。查询参数为 §2.1 `PageQuery` 加下表筛选。

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 方案名模糊（设计建议） |
| `countryCode` | string | 否 | 国家/地区代码 |
| `applyStage` | string | 否 | 申请阶段 |
| `status` | string | 否 | `draft` / `published` / `offline` |

**sortBy 白名单**：`sort` / `createdAt` / `updatedAt`（设计建议）。
**响应 data 字段（TableDataInfo.rows[]）**：`ServicePlan[]`，字段表见 §2.7。

### 3.20 API-SERVICE-PLAN-CREATE — POST /shlx/service-plans（content:plan:edit，需登录）

**请求体**：`ServicePlanUpsert`（§2.7，application/json）。新建 `status` 固定 `draft`（TDD §3.1）。
**响应 data**：`ContentWriteResult`（§2.2）。

### 3.21 API-SERVICE-PLAN-GET — GET /shlx/service-plans/{id}（content:plan:view，需登录）

**请求**：无请求体、无查询参数；路径参数 `id`（string，必填，服务方案 ID）。
**响应 data**：`ServicePlan`（§2.7）。

### 3.22 API-SERVICE-PLAN-UPDATE — PUT /shlx/service-plans/{id}（content:plan:edit，需登录）

**请求**：路径参数 `id`（string，必填）；请求体为 `ServicePlanUpsert`（§2.7，application/json）。
**响应 data**：`ContentWriteResult`（§2.2）。已发布对象编辑时 App 仍读已发布快照，重新发布才替换（TDD §3.1）。

### 3.23 API-SERVICE-PLAN-PUBLISH — POST /shlx/service-plans/{id}/publish（content:plan:publish，需登录）

**请求**：路径参数 `id`（string，必填）；请求体为 `ContentActionRequest`（§2.2，application/json）。
**响应 data**：`ContentPublishResult`（§2.2）。发布校验须含必填项与费用区间；发布后将 `status` 置 `published` 并生成快照（TDD §3.1）。

### 3.24 API-SERVICE-PLAN-OFFLINE — POST /shlx/service-plans/{id}/offline（content:plan:publish，需登录）

**请求**：路径参数 `id`（string，必填）；请求体为 `ContentActionRequest`（§2.2，application/json）。
**响应 data**：`ContentOfflineResult`（§2.2）。

### 3.25 API-LECTURE-LIST — GET /shlx/lectures（content:lecture:view，需登录）

**请求**：无请求体。查询参数为 §2.1 `PageQuery` 加下表筛选。

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 标题模糊（设计建议） |
| `universityId` | string | 否 | 相关院校 ID（对 university_ids JSON；设计建议） |
| `teacherId` | string | 否 | 相关老师 ID（对 teacher_ids JSON；设计建议） |
| `status` | string | 否 | `draft` / `published` / `offline` |
| `publishedFrom` | string(date-time) | 否 | 发布日期起点（设计建议） |
| `publishedTo` | string(date-time) | 否 | 发布日期终点（设计建议） |

**sortBy 白名单**：`sort` / `publishedAt` / `playCount` / `createdAt` / `updatedAt`（设计建议）。
**响应 data 字段（TableDataInfo.rows[]）**：`Lecture[]`，字段表见 §2.8。

### 3.26 API-LECTURE-CREATE — POST /shlx/lectures（content:lecture:edit，需登录）

**请求体**：`LectureUpsert`（§2.8，application/json）。新建 `status` 固定 `draft`（TDD §3.1）。
**响应 data**：`ContentWriteResult`（§2.2）。

### 3.27 API-LECTURE-GET — GET /shlx/lectures/{id}（content:lecture:view，需登录）

**请求**：无请求体、无查询参数；路径参数 `id`（string，必填，科研讲座 ID）。
**响应 data**：`Lecture`（§2.8）。

### 3.28 API-LECTURE-UPDATE — PUT /shlx/lectures/{id}（content:lecture:edit，需登录）

**请求**：路径参数 `id`（string，必填）；请求体为 `LectureUpsert`（§2.8，application/json）。
**响应 data**：`ContentWriteResult`（§2.2）。已发布对象编辑时 App 仍读已发布快照，重新发布才替换（TDD §3.1）。

### 3.29 API-LECTURE-PUBLISH — POST /shlx/lectures/{id}/publish（content:lecture:publish，需登录）

**请求**：路径参数 `id`（string，必填）；请求体为 `ContentActionRequest`（§2.2，application/json）。
**响应 data**：`ContentPublishResult`（§2.2）。发布前校验必填项，并写 `content_version`（TDD §3.1）。

### 3.30 API-LECTURE-OFFLINE — POST /shlx/lectures/{id}/offline（content:lecture:publish，需登录）

**请求**：路径参数 `id`（string，必填）；请求体为 `ContentActionRequest`（§2.2，application/json）。
**响应 data**：`ContentOfflineResult`（§2.2）。下线后 `status=offline`、当前 content_version.is_current 置 0（TDD §3.1）。

### 3.31 API-TOPIC-LIST — GET /shlx/topics（ugc:topic:view，需登录）

**请求**：无请求体。查询参数为 §2.1 `PageQuery` 加下表筛选。

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 话题名模糊（设计建议） |
| `status` | string | 否 | `draft` / `published` / `offline` |
| `isOfficial` | boolean | 否 | 是否官方话题（设计建议） |
| `isRecommended` | boolean | 否 | 是否推荐（设计建议） |

**sortBy 白名单**：`sort` / `createdAt` / `updatedAt` / `browseCount` / `postCount`（设计建议）。
**响应 data 字段（TableDataInfo.rows[]）**：`Topic[]`，字段表见 §2.9。

### 3.32 API-TOPIC-CREATE — POST /shlx/topics（ugc:topic:edit，需登录）

**请求体**：`TopicUpsert`（§2.9，application/json）。新建 `status` 固定 `draft`（TDD §3.1）；`name` 唯一，重名按 TDD §5.4 40903。
**响应 data**：`ContentWriteResult`（§2.2）。

### 3.33 API-TOPIC-GET — GET /shlx/topics/{id}（ugc:topic:view，需登录）

**请求**：无请求体、无查询参数；路径参数 `id`（string，必填，话题 ID）。
**响应 data**：`Topic`（§2.9）。

### 3.34 API-TOPIC-UPDATE — PUT /shlx/topics/{id}（ugc:topic:edit，需登录）

**请求**：路径参数 `id`（string，必填）；请求体为 `TopicUpsert`（§2.9，application/json）。
**响应 data**：`ContentWriteResult`（§2.2）。

### 3.35 API-TOPIC-RECOMMEND — POST /shlx/topics/{id}/recommend（ugc:topic:edit，需登录）

**请求**：路径参数 `id`（string，必填）；请求体（application/json）如下。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `action` | string | 是 | 设计建议动作枚举：`recommend` / `unrecommend` / `top` / `untop` / `disable` / `enable`（承接 summary 的“推荐、置顶、停用”） |
| `sort` | integer | 否 | 推荐排序值（TDD §4.4 sort）；action 为 recommend 时一并调整（设计建议） |
| `remark` | string | 否 | 操作说明，≤255（设计建议：审计留痕） |
| `expectedUpdatedAt` | string(date-time) | 否 | 设计建议：并发校验值；不一致返回 40902（TDD §5.4） |

**响应 data**：`Topic`（§2.9，动作执行后的完整对象）。

**动作语义（设计建议）**：`recommend`/`unrecommend` 写 `isRecommended`；`disable`/`enable` 写 `status`（offline/published）；`top`/`untop` 因 TDD §4.4 无 `is_top` 列，只能以 `sort` 极值语义承接，需架构确认或 CR 补列，不视为已冻结事实。

### 3.36 API-HOT-SEARCH-GET — GET /shlx/hot-searches（content:hot:view，需登录）

**请求**：无请求体。可选查询参数 `scene`（string，否；global / community / mall，按 API-002 /app/search/hot 的取值；省略返回全部。该过滤为设计建议，API-001 原 operation 未声明参数）。
**响应 data**：`HotSearchConfig`（§2.10，`items` + `updatedAt`）。

### 3.37 API-HOT-SEARCH-UPDATE — PUT /shlx/hot-searches（content:hot:edit，需登录）

**请求体**：`HotSearchConfigSave`（§2.10，application/json）；`items` 全量覆盖，元素字段见 HotSearchItem。
**响应 data**：`HotSearchConfig`（§2.10）。生效时间按 startAt/endAt；生效时间外不展示（SC-080）。

### 3.38 API-UGC-HOT-SPOT-GET — GET /shlx/ugc-hot-spots（content:hot:view，需登录）

**请求**：无请求体、无查询参数。
**响应 data**：`UgcHotSpotConfig`（§2.11，items + updatedAt）。热点项含 title、heatValue、topicId、sort、status 等（字段表见 §2.11）。

### 3.39 API-UGC-HOT-SPOT-UPDATE — PUT /shlx/ugc-hot-spots（content:hot:edit，需登录）

**请求体**：`UgcHotSpotConfigSave`（§2.11，application/json）；items 全量覆盖。
**响应 data**：`UgcHotSpotConfig`（§2.11）。热点可跳转话题（topicId，REQ-ADM-029）；startAt/endAt 为设计建议（TDD 表缺列）。

### 3.40 API-RATE-HOT-UNIVERSITY-GET — GET /shlx/rate-hot-universities（content:hot:view，需登录）

**请求**：无请求体、无查询参数。
**响应 data**：`RateHotUniversityConfig`（§2.12，items + updatedAt）。
**响应 data 字段（items[]）**：`RateHotUniversityItem`（§2.12）。

### 3.41 API-RATE-HOT-UNIVERSITY-UPDATE — PUT /shlx/rate-hot-universities（content:hot:edit，需登录）

**请求体**：`RateHotUniversityConfigSave`（§2.12，application/json）；items 全量覆盖，universityId 唯一（TDD UNIQUE(university_id)）。
**响应 data**：`RateHotUniversityConfig`（§2.12）。

### 3.42 API-FILE-UPLOAD-TOKEN — POST /shlx/files/upload-token（登录即可）

**请求体**：`FileUploadTokenRequest`（§2.13，application/json）。权限为登录即可（`x-permission: null`）。
**响应 data**：`FileUploadTicket`（§2.13）。超过 500MB 返回 70001，类型不支持返回 70002（TDD §5.4、NFR-005）。

### 3.43 API-FILE-PREVIEW — GET /shlx/files/{id}/preview（登录即可）

**请求**：无请求体、无查询参数；路径参数 `id`（string，必填，文件 ID）。敏感文件需请求头 `X-Sensitive-Token`（TDD §3.2），缺失返回 40103；API-001 原 operation 无参数声明，token 要求来自 TDD §3.2 与 operation description。
**响应 data**：`FilePreview`（§2.13，previewUrl + expiresAt + watermarkText）。预览 URL 有效期 5 分钟，并叠加“当前登录人姓名 + 时间”水印（TDD §3.3）。

## 4. 实现约束 / 验收提示

- 本文件只补字段级契约，不改 API-001.yaml（1.0.0 冻结基线）；43 个 operation 在 API-001 的 `x-schema-status` 原为 `待完善`，并入下一版时改为已完成并引用本文件 components。
- 状态与版本：发布写新 `content_version`（version_no +1，旧 is_current 置 0），编辑不改变当前快照，下线把当前 is_current 置 0（TDD §3.1）；发布/下线前写审计日志（TDD §3.3）。状态冲突 40901、并发修改 40902、对象不存在 40401、参数/业务校验 40002（TDD §5.4）。
- 写接口必须带 `X-Idempotency-Key` 并做幂等（TDD §3.2）；服务端应校验 min ≤ max、startAt ≤ endAt、唯一约束（name/university_id 等）。
- 以下内容为**设计建议**，并入前须架构确认或走 CR，不得当作冻结事实：全部筛选/排序白名单、PUT 全量覆盖语义、expectedUpdatedAt 并发字段、联表名称派生字段、机构/热词/热点/院校配置的 status 枚举、热点/大家都在测配置的 startAt/endAt（TDD 缺席）、topic 的 top 动作语义、文件上传的 purpose/sha256 等输入项。
- 未决/缺口：① TDD §4.4 `topic` 无 is_top 列，PRD REQ-ADM-029 要求“置顶”；② TDD §4.4 `ugc_hot_spot`/`rate_hot_university` 无生效时间列，PRD REQ-ADM-065/SC-080 要求“生效时间”（本文件以 startAt/endAt 设计建议占位）；③ PRD REQ-ADM-014 提到招生项目“培养阶段”，TDD enrollment_project 无该列（本文件未造字段）；④ 学分转化两个入口说明页的 code 枚举未在 TDD 给出；⑤ API-001 只有 /files/upload-token 与 /files/{id}/preview，无上传完成/回调登记 operation；⑥ 内容发布下线“版本快照”的 PRD REQ-ADM-023 表述与 TDD §3.1 下线只置 is_current=0 的口径需 CLAR 确认。
- 本批没有审核/回滚类型 operation（分配列表无）：未臆造审核意见、驳回原因、回滚版本字段；publish/offline 的动作字段统一用 §2.2，话题推荐动作见 §3.35。
