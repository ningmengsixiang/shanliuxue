---
project_id: shanliuxue
doc_id: API-001-FIELDS-003
doc_type: API-FIELDS
spec_version: 1.0.0
status: 已批准
owner: 架构
updated_at: 2026-12-18
changelog:
  - 0.1.0 | 2026-12-18 | 首批字段级契约增补：内容中心 44 个 operation（院校 17、数据源 4、联盟 4、专业 7、榜单 7、案例 5）；未改冻结 API-001 原文，待 CR-002 并入
---

# API-001 字段级契约增补 003：内容中心

> 配合 [API-001.yaml](API-001.yaml) 1.0.0 使用的字段级补充草案，格式仿 [API-001-FIELDS-001.md](API-001-FIELDS-001.md)。冻结基线原文不改；待 CR 批准后并入 API-001 下一版。
> 范围：**API-UNIVERSITY-LIST、API-UNIVERSITY-CREATE、API-UNIVERSITY-GET、API-UNIVERSITY-UPDATE、API-UNIVERSITY-PUBLISH、API-UNIVERSITY-OFFLINE、API-CONTENT-SOURCE-LIST、API-CONTENT-SOURCE-CREATE、API-CONTENT-SOURCE-GET、API-CONTENT-SOURCE-UPDATE、API-UNIVERSITY-IMPORT、API-UNIVERSITY-EXPORT、API-UNIVERSITY-RANKING-SAVE、API-UNIVERSITY-ADMISSIONS-GET、API-UNIVERSITY-ADMISSIONS-SAVE、API-UNIVERSITY-ADMISSION-GET、API-UNIVERSITY-ADMISSION-SAVE、API-UNIVERSITY-FACULTY-LIST、API-UNIVERSITY-FACULTY-CREATE、API-UNIVERSITY-FACULTY-UPDATE、API-UNIVERSITY-FACULTY-DELETE、API-LEAGUE-LIST、API-LEAGUE-CREATE、API-LEAGUE-GET、API-LEAGUE-UPDATE、API-MAJOR-LIST、API-MAJOR-CREATE、API-MAJOR-GET、API-MAJOR-UPDATE、API-MAJOR-CAREERS-SAVE、API-MAJOR-PUBLISH、API-MAJOR-OFFLINE、API-RANKING-BOARD-LIST、API-RANKING-BOARD-CREATE、API-RANKING-BOARD-GET、API-RANKING-BOARD-UPDATE、API-RANKING-BOARD-ITEM-LIST、API-RANKING-BOARD-ITEM-IMPORT、API-RANKING-BOARD-PUBLISH、API-CASE-LIST、API-CASE-CREATE、API-CASE-GET、API-CASE-UPDATE、API-CASE-REVIEW**（44/44 个本批 x-api-id，全部来自 API-001 的 x-api-id 原文）。

## 1. 通用约定（本批）

- 响应包络：单对象/动作响应沿用 API-001 的 `R<T>`（`code`、`msg`、`data`，可选 `requestId`）；列表响应沿用 `TableDataInfo`（`code`、`msg`、`rows`、`total`，可选 `requestId`），列表没有 `data` 字段。成功 `code` 仍按 CLAR-009 暂定 200，错误响应引用 API-001 `ErrorResponse` 与 TDD §5.4 错误码。
- 分页与排序：全部 LIST 复用 API-001 的 `PageQuery`（§2.1：`page` 从 1 开始、`pageSize` 1–100、`sortBy`、`sortOrder` 为 asc 或 desc）。各 LIST 只列资源专属筛选；`sortBy` 的允许值及默认值写在对应 LIST 小节。
- 类型约定：所有 ID（含路径参数 `{id}`、`{facultyId}`）统一为 string；时间统一 date-time（带时区 ISO 8601，如 `2026-12-18T10:00:00+08:00`），纯日期用 date（`YYYY-MM-DD`）；`*Usd` 金额为 number（USD，单位美元，最多 2 位小数，TDD §4.1 DECIMAL(10,2)）；百分比为 number（0–100，最多 2 位小数，DECIMAL(5,2)）；计数为 integer。
- **ID 类型冲突提示**：API-001 ASM-API-08 仍把 `{id}`/`{facultyId}` 暂定为 integer(int64)；本补充按本批统一约定用 string，属设计建议，并入时需同步改 ASM-API-08。
- 文件字段：响应仅返回 `*FileId`（string，指向 `slx_file.id`）；不出公网 URL。需要预览时走 `GET /shlx/files/{id}/preview`（TDD §3.3/§5.2，私有文件 5 分钟签名 URL 并记敏感访问日志）。
- 写接口：JSON 请求体；状态变更写接口按 TDD §5.1 带 `X-Idempotency-Key`（24 小时幂等，TDD §3.2）；可带 `X-Request-Id`。所有本批 operation 的 `security` 为 bearerAuth，`x-login-required=true`，标题括号内“需登录”即此意；permission 为 API-001 `x-permission` 原值。
- 错误约定：40001 参数格式错误；40002 业务校验失败（发布必填缺失见 BDD-ADM-008、未授权数据源见 BDD-ADM-048、招生面板缺来源/更新日期见 BDD-ADM-057）；40301 无权限；40401 对象不存在；40901 状态冲突；40902 并发修改；40903 重复提交。
- 字段“必填”列中：`是`=响应必有或请求必传；`否`=可选/可为 null；`条件`=按说明条件必填。未标 `nullable` 的字段按可空处理。
- 除 PRD 明文写「必填」者（如 REQ-ADM-011 的院校中文名/英文名/国家）外，其余请求必填标记均为契约设计建议（需 CR 确认）；`否` 的字段可省略或为 null。
- **设计建议**：本文件凡标注「设计建议」的字段名、枚举、长度、必填或补充结构，均无 TDD §4 / PRD 的明确冻结依据，只是草案建议，不得当作已冻结事实或验收依据；请走 CR 评审。
- 内容对象发布遵循 TDD §3.1：发布生成新 `content_version`（version_no 递增，旧 is_current=0），主表 `status=published`；下线把 is_current=0 并置 `status=offline`；已发布后再次编辑只改主表，App 继续读旧快照直到重新发布。

## 2. 共享对象

### 2.1 PageQuery（沿用 API-001）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `page` | integer | 否 | 页码，从 1 开始，默认 1（TDD §5.1） |
| `pageSize` | integer | 否 | 每页条数，1–100，默认 20（TDD §5.1） |
| `sortBy` | string | 否 | 排序字段；允许值见各 LIST |
| `sortOrder` | string | 否 | `asc` 或 `desc` |

### 2.2 PublishRequest / PublishResult（发布、下线共用）

`PublishRequest`：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `remark` | string | 否 | 发布/下线说明，≤255，写入 content_version.remark（TDD §4.4）；设计建议：无原文要求时可省略 |

`PublishResult`（响应 data）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 对象 id |
| `status` | string | 是 | `published` 或 `offline`（TDD §4.13 content.status） |
| `publishedVersionId` | string\|null | 是 | 当前生效 content_version.id；下线后为 null（is_current=0） |
| `versionNo` | integer\|null | 是 | 本次新生成版本号；下线无新版本为 null |
| `publishedAt` | date-time\|null | 否 | 当前生效版本的创建时间（content_version.created_at） |
| `updatedAt` | date-time | 是 | 主表最近更新时间 |

### 2.3 ContentVersionRef（内容版本引用）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | content_version.id |
| `versionNo` | integer | 是 | 版本号（同一 biz 内递增） |
| `isCurrent` | boolean | 是 | 是否当前生效版本 |
| `createdAt` | date-time | 是 | 版本生成时间 |
| `createdBy` | string\|null | 否 | 创建人 ID |
| `remark` | string\|null | 否 | 版本备注，≤255 |

### 2.4 UniversitySaveRequest（院校新增/编辑共用）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `cnName` | string | 是 | 中文名，1–150（TDD §4.4 VARCHAR(150)；PRD REQ-ADM-011 必填）；同一国家内中英文名/别名不得重复 |
| `enName` | string | 是 | 英文名，1–150（TDD §4.4；PRD REQ-ADM-011 必填）；同一国家内不得重复 |
| `abbreviation` | string\|null | 否 | 英文缩写，≤30 |
| `aliases` | string[] | 否 | 别名数组（总长度≤255，落库序列化）；同一国家内别名不得重复 |
| `logoFileId` | string\|null | 否 | Logo 文件 id |
| `coverFileId` | string\|null | 否 | 头图文件 id |
| `countryCode` | string | 是 | 国家/地区代码，≤10（PRD REQ-ADM-011 必填） |
| `regionCode` | string\|null | 否 | 地区代码，≤20 |
| `province` | string\|null | 否 | 省，≤50 |
| `city` | string\|null | 否 | 城市，≤50 |
| `introRich` | string\|null | 否 | 院校简介，富文本（MEDIUMTEXT） |
| `leagueIds` | string[] | 否 | 联盟 id 数组（TDD league_ids JSON） |
| `media` | UniversityMediaItem[] | 否 | 视频与照片（PRD REQ-ADM-011） |
| `sortWeight` | integer | 否 | 排序权重；设计建议：数值越大越靠前 |
| `sourceId` | string\|null | 否 | content_source.id（TDD source_id）；批量导入必传；新增时若传，须为已确认授权且启用 |
| `sourceNote` | string\|null | 否 | 来源文字说明，≤255；设计建议（TDD university 无此列；PRD 要求人工录入标注来源） |

`UniversityMediaItem`：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 否 | 已有媒体行 id；新增不传 |
| `mediaType` | string | 是 | `image` 或 `video`；设计建议（TDD media_type 未给枚举，PRD 只写视频与照片） |
| `fileId` | string | 是 | 媒体文件 id |
| `coverFileId` | string\|null | 否 | 视频封面文件 id |
| `sort` | integer | 否 | 排序号（小在前） |

### 2.5 UniversityListItem（院校列表行）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 院校 id |
| `cnName` | string | 是 | 中文名 |
| `enName` | string | 是 | 英文名 |
| `abbreviation` | string\|null | 否 | 英文缩写 |
| `aliases` | string[] | 是 | 别名（无则 []） |
| `logoFileId` | string\|null | 否 | Logo 文件 id |
| `coverFileId` | string\|null | 否 | 头图文件 id |
| `countryCode` | string | 是 | 国家/地区代码 |
| `regionCode` | string\|null | 否 | 地区代码 |
| `province` | string\|null | 否 | 省 |
| `city` | string\|null | 否 | 城市 |
| `leagueIds` | string[] | 是 | 联盟 id 数组 |
| `status` | string | 是 | `draft` / `published` / `offline`（TDD §4.13 content.status） |
| `sortWeight` | integer | 是 | 排序权重 |
| `sourceId` | string\|null | 否 | 数据源 id（TDD source_id） |
| `sourceNote` | string\|null | 否 | 来源文字说明（设计建议） |
| `browseCount` | integer | 是 | 浏览量，只读（TDD browse_count） |
| `publishedVersionId` | string\|null | 否 | 当前发布版本 id |
| `createdAt` | date-time | 是 | 创建时间 |
| `updatedAt` | date-time | 是 | 更新时间 |

### 2.6 UniversityDetail（院校详情）

在 `UniversityListItem`（§2.5）全部字段基础上增加：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `introRich` | string\|null | 否 | 院校简介富文本 |
| `media` | UniversityMediaItem[] | 是 | 视频与照片 |
| `rankings` | UniversityRanking[] | 是 | 三源排名（未录入的 source 无对应项，见 §2.8） |
| `currentVersion` | ContentVersionRef\|null | 否 | 当前生效版本；未发布为 null |
| `createdBy` | string\|null | 否 | 创建人 ID |
| `updatedBy` | string\|null | 否 | 最后修改人 ID |

### 2.7 UniversityFilter（院校 LIST 查询筛选）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 模糊匹配 cnName/enName/abbreviation/aliases |
| `countryCode` | string | 否 | 国家/地区代码，精确 |
| `regionCode` | string | 否 | 地区代码，精确 |
| `status` | string | 否 | `draft` / `published` / `offline` |
| `sourceId` | string | 否 | 数据源 id |
| `leagueId` | string | 否 | 联盟 id（匹配 league_ids） |
| `updatedFrom` | date-time | 否 | 更新时间下界（含） |
| `updatedTo` | date-time | 否 | 更新时间上界（含） |

`sortBy` 允许：`updatedAt`（默认）、`createdAt`、`sortWeight`、`browseCount`、`cnName`、`enName`；其余筛选为设计建议。

### 2.8 UniversityRanking（院校三源排名条目）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 否 | 已有条目 id；请求不传、响应必有 |
| `source` | string | 是 | `USNEWS` / `QS` / `TIMES`（沿用 API-002 RankingEntry 的三源枚举；TDD university_ranking.source） |
| `sourceId` | string\|null | 否 | content_source.id（TDD source_id） |
| `scope` | string | 是 | `WORLD` 或 `REGION`（沿用 API-002 RankingEntry 枚举） |
| `regionName` | string\|null | 否 | 区域名称，≤50（TDD region_name；scope=REGION 时使用） |
| `rankNo` | integer\|null | 否 | 名次≥1；可为空（PRD REQ-ADM-012 允许为空，App 显示—） |
| `year` | integer | 是 | 年份，4 位（TDD year SMALLINT） |
| `updatedAt` | date-time | 是 | 来源更新日期（PRD REQ-ADM-012；映射 TDD updated_at，口径为设计建议） |

### 2.9 AdmissionProfileFields / AdmissionProfile（招生面板）

`AdmissionProfileFields`（保存体字段）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `introRich` | string\|null | 否 | 申请简介，富文本 |
| `admissionRateMin` | number\|null | 否 | 录取率下限，0–100（百分比，2 位小数） |
| `admissionRateMax` | number\|null | 否 | 录取率上限，0–100；min≤max（BDD-ADM-057） |
| `deadlineText` | string\|null | 否 | 申请截止时间文本，≤255 |
| `termText` | string\|null | 否 | 申请学期，≤255 |
| `totalCostMinUsd` | number\|null | 否 | 总花费下限（USD） |
| `totalCostMaxUsd` | number\|null | 否 | 总花费上限（USD） |
| `applicationFeeUsd` | number\|null | 否 | 申请费（USD） |
| `tuitionMinUsd` | number\|null | 否 | 学费下限（USD） |
| `tuitionMaxUsd` | number\|null | 否 | 学费上限（USD） |
| `accommodationMinUsd` | number\|null | 否 | 住宿费下限（USD） |
| `accommodationMaxUsd` | number\|null | 否 | 住宿费上限（USD） |
| `livingMinUsd` | number\|null | 否 | 生活费下限（USD） |
| `livingMaxUsd` | number\|null | 否 | 生活费上限（USD） |
| `examRequirementRich` | string\|null | 否 | 考试要求，富文本 |
| `materialsRich` | string\|null | 否 | 申请材料，富文本 |
| `processRich` | string\|null | 否 | 申请流程，富文本 |
| `sourceNote` | string\|null | 条件 | 来源说明，≤255；填写录取率或任一费用时必填（PRD REQ-ADM-013；BDD-ADM-057） |
| `dataUpdatedAt` | date\|null | 条件 | 数据更新日期；填写录取率或任一费用时必填（BDD-ADM-057） |
| `studentTypes` | string[]\|null | 否 | 仅 bachelor 本科可用；`general` 普通 / `art` 艺术生；**设计建议**（PRD REQ-ADM-013 有要求，TDD §4.4 无此列，需评审） |

`AdmissionProfile`（响应 data）：在 `AdmissionProfileFields` 上叠加：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | university_admission_profile.id |
| `universityId` | string | 是 | 院校 id |
| `stage` | string | 是 | `bachelor` 或 `master`（API-001 ASM-API-08 暂定枚举） |

### 2.10 院系共享对象

`FacultyItem`（LIST 行/详情共用）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 院系 id |
| `universityId` | string | 是 | 所属院校 id |
| `name` | string | 是 | 名称，≤150 |
| `enName` | string\|null | 否 | 英文名，≤150 |
| `introRich` | string\|null | 否 | 简介富文本 |
| `sort` | integer | 是 | 排序号（小在前） |
| `status` | string | 是 | `draft` / `published` / `offline`（TDD content.status；本批无院系发布 operation，状态口径待评审） |
| `majorCount` | integer | 是 | 下属专业数（聚合 faculty_major） |
| `bachelorProgramCount` | integer | 是 | 本科项目数（聚合 university_program） |
| `masterProgramCount` | integer | 是 | 硕士项目数 |
| `doctorateProgramCount` | integer | 是 | 博士项目数 |
| `majors` | FacultyMajorRef[] | 是 | 下属专业 |
| `createdAt` | date-time | 是 | 创建时间（TDD §4.1 通用列） |
| `updatedAt` | date-time | 是 | 更新时间 |

`FacultyMajorRef`：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | faculty_major.id |
| `majorId` | string | 是 | 专业 id |
| `majorName` | string | 是 | 专业名，≤150 |
| `degreeLevel` | string\|null | 否 | 学历层次；建议 `bachelor` / `master` / `doctorate`（设计建议；TDD VARCHAR(20)） |
| `programNames` | string[] | 是 | 项目名数组（TDD program_names JSON） |
| `sort` | integer | 是 | 排序号 |

`FacultySaveRequest`（新建/修改共用）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `name` | string | 是 | 名称，1–150（TDD faculty.name） |
| `enName` | string\|null | 否 | 英文名，≤150 |
| `introRich` | string\|null | 否 | 简介，TEXT |
| `sort` | integer | 否 | 排序号 |
| `status` | string | 否 | `draft` / `published` / `offline`；设计建议（本批无院系 publish operation） |
| `majors` | FacultyMajorRef[] | 否 | 设计建议：整组覆盖 faculty_major；本批无独立 faculty_major 写接口 |

### 2.11 数据源共享对象

`ContentSourceItem`（列表行/详情/写返回）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 数据源 id |
| `name` | string | 是 | 名称，≤100 |
| `scope` | string | 是 | `university` / `ranking` / `major` / `salary`；**设计建议**（legacy 种子有该四值；TDD 只给 scope VARCHAR(30)） |
| `authStatus` | string | 是 | `pending` / `confirmed` / `rejected`；**设计建议**（legacy 种子；TDD auth_status 未给枚举） |
| `authProofFileId` | string\|null | 否 | 授权证明文件 id（私有文件） |
| `updateFrequency` | string\|null | 否 | 更新频率，≤50 |
| `ownerName` | string\|null | 否 | 负责人，≤50 |
| `enabled` | boolean | 是 | 是否启用；enabled=true 仅允许 authStatus=confirmed（设计建议） |
| `remark` | string\|null | 否 | 备注，≤255 |
| `createdBy` | string\|null | 否 | 创建人 |
| `createdAt` | date-time | 是 | 创建时间 |
| `updatedAt` | date-time | 是 | 更新时间 |

`ContentSourceSaveRequest`（新建/更新共用，去 `id/createdAt/updatedAt/createdBy`）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `name` | string | 是 | ≤100 |
| `scope` | string | 是 | 同上（设计建议枚举） |
| `authStatus` | string | 是 | 同上（设计建议枚举） |
| `authProofFileId` | string\|null | 否 | authStatus=confirmed 时必填（设计建议） |
| `updateFrequency` | string\|null | 否 | ≤50 |
| `ownerName` | string\|null | 否 | ≤50 |
| `enabled` | boolean | 否 | 默认 false；仅 authStatus=confirmed 可 true |
| `remark` | string\|null | 否 | ≤255 |

### 2.12 院校联盟共享对象

`LeagueListItem`：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 联盟 id |
| `name` | string | 是 | 联盟名称，≤100（UNIQUE） |
| `enName` | string\|null | 否 | 英文名，≤150 |
| `logoFileId` | string\|null | 否 | Logo 文件 id |
| `introRich` | string\|null | 否 | 简介富文本 |
| `sort` | integer | 是 | 排序号 |
| `status` | string | 是 | 建议 `draft` / `published` / `offline`（TDD league.status 未给枚举，内容状态为设计建议） |
| `memberCount` | integer | 是 | 成员数（league_university） |
| `createdAt` | date-time | 是 | 创建时间（TDD §4.1 通用列） |
| `updatedAt` | date-time | 是 | 更新时间 |

`LeagueDetail` = `LeagueListItem` +：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `members` | LeagueMember[] | 是 | 按 sort 升序的成员院校 |

`LeagueMember`：`universityId` string 是、`universityName` string 是、`universityEnName` string\|null 否、`logoFileId` string\|null 否、`sort` integer 是。

`LeagueSaveRequest`（新建/更新共用）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `name` | string | 是 | 1–100；唯一（TDD league.name UNIQUE） |
| `enName` | string\|null | 否 | ≤150 |
| `introRich` | string\|null | 否 | 简介 |
| `logoFileId` | string\|null | 否 | Logo |
| `sort` | integer | 否 | 排序号 |
| `status` | string | 否 | 设计建议：`draft` / `published` / `offline`（无 league 发布接口，需评审） |
| `members` | LeagueMemberSave[] | 否 | 成员与成员排序；整组覆盖；PRD REQ-ADM-015 / BDD-ADM-059 |

`LeagueMemberSave`：`universityId` string 是、`sort` integer 是（成员顺序，可拖拽调整后整组提交）。

### 2.13 专业共享对象

`MajorListItem`：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 专业 id |
| `cnName` | string | 是 | 中文名，≤100 |
| `enName` | string | 是 | 英文名，≤150（UNIQUE） |
| `categoryCode` | string\|null | 否 | 门类编码，≤20 |
| `disciplineCode` | string\|null | 否 | 学科编码，≤20 |
| `status` | string | 是 | `draft` / `published` / `offline`（TDD §4.13） |
| `sort` | integer | 是 | 排序号 |
| `careerCount` | integer | 是 | 岗位薪资条数（聚合 major_career） |
| `createdAt` | date-time | 是 | 创建时间 |
| `updatedAt` | date-time | 是 | 更新时间 |

`MajorDetail` 在 `MajorListItem` 基础上增加：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `definitionRich` | string\|null | 否 | 专业定义，富文本 |
| `branches` | string[] | 是 | 专业分支（TDD branches_json；设计建议按字符串数组，结构与键名待评审） |
| `courses` | string[] | 是 | 经典课程（TDD courses_json） |
| `employmentRich` | string\|null | 否 | 就业形势，富文本 |
| `careers` | MajorCareer[] | 是 | 岗位与薪资列表 |
| `currentVersion` | ContentVersionRef\|null | 否 | 当前生效版本 |
| `relatedProgramCount` | integer | 是 | 相关院校项目数；**设计建议**（PRD REQ-ADM-016 说系统聚合） |
| `relatedCaseCount` | integer | 是 | 相关成功案例数；**设计建议** |
| `createdBy` | string\|null | 否 | 创建人 |
| `updatedBy` | string\|null | 否 | 修改人 |

`MajorSaveRequest`（新建/编辑共用）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `cnName` | string | 是 | 1–100 |
| `enName` | string | 是 | 1–150，UNIQUE |
| `categoryCode` | string\|null | 否 | ≤20（字典） |
| `disciplineCode` | string\|null | 否 | ≤20（字典） |
| `definitionRich` | string\|null | 否 | 专业定义，MEDIUMTEXT |
| `branches` | string[] | 否 | 专业分支 |
| `courses` | string[] | 否 | 经典课程 |
| `employmentRich` | string\|null | 否 | 就业形势 |
| `sort` | integer | 否 | 排序号 |

`MajorCareerInput`（careers 保存的 items 元素；响应另有 `id`、`majorId`）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `jobName` | string | 是 | 岗位名，≤100 |
| `jobEnName` | string\|null | 否 | 岗位英文名，≤150 |
| `avgSalaryUsd` | number\|null | 否 | 平均年薪（USD，2 位小数，DECIMAL(10,2)） |
| `salaryYear` | integer | 是 | 数据年份，4 位（PRD REQ-ADM-016 要求保留年份） |
| `source` | string | 是 | 来源文本，≤255（PRD 要求保留来源） |
| `sourceId` | string | 是 | content_source.id；须 scope=major/salary 且 confirmed+enabled，否则 40002（PRD REQ-ADM-016） |
| `sort` | integer | 否 | 排序号 |

`MajorCareer` 响应元素 = `MajorCareerInput` + `id` string 是 + `majorId` string 是。

### 2.14 榜单共享对象

`RankingBoardListItem`：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 榜单 id |
| `name` | string | 是 | 名称，≤200 |
| `publisher` | string | 是 | 发布机构，≤100 |
| `publisherLogoFileId` | string\|null | 否 | 机构 Logo 文件 id |
| `year` | integer | 是 | 年份，4 位 |
| `category` | string | 是 | `university` / `major` / `comprehensive`（大学/专业/综合；PRD REQ-ADM-017 中文；英文编码为设计建议） |
| `scope` | string | 是 | `WORLD` / `REGION`（世界/区域；沿用 API-002 枚举） |
| `status` | string | 是 | `draft` / `published` / `offline`（TDD §4.13） |
| `sort` | integer | 是 | 排序号 |
| `source` | string\|null | 否 | 来源文本，≤255 |
| `sourceId` | string\|null | 否 | content_source.id（TDD source_id）；导入/发布前必须为 confirmed+enabled |
| `universityCount` | integer | 是 | 已匹配院校条目数，自动统计（PRD REQ-ADM-017） |
| `unmatchedCount` | integer | 是 | 未匹配条目数 |
| `createdAt` | date-time | 是 | 创建时间 |
| `updatedAt` | date-time | 是 | 更新时间 |

`RankingBoardDetail` = `RankingBoardListItem` + `introRich` string\|null 否、`currentVersion` ContentVersionRef\|null 否。

`RankingBoardSaveRequest`：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `name` | string | 是 | 1–200 |
| `publisher` | string | 是 | 1–100 |
| `publisherLogoFileId` | string\|null | 否 | 机构 Logo 文件 id |
| `year` | integer | 是 | 年份，4 位 |
| `category` | string | 是 | 同上（设计建议英文枚举） |
| `scope` | string | 是 | `WORLD` / `REGION` |
| `introRich` | string\|null | 否 | 简介 |
| `source` | string\|null | 否 | 来源文本，≤255 |
| `sourceId` | string\|null | 否 | 绑定数据源 id（发布/导入前校验授权） |
| `sort` | integer | 否 | 排序号 |

`RankingBoardItem`（条目列表行）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 条目 id |
| `boardId` | string | 是 | 榜单 id |
| `universityId` | string\|null | 否 | 匹配到的院校 id；未匹配为 null |
| `universityName` | string | 是 | 院校名，≤150 |
| `rankNo` | integer | 是 | 名次；UNIQUE(board_id, rank_no) |
| `matchStatus` | string | 是 | `matched` / `unmatched`；设计建议（TDD match_status 未给枚举） |

`RankingBoardImportItem`：`universityName` string 是（≤150）、`rankNo` integer 是（≥1）。

`RankingBoardImportResult`：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `totalCount` | integer | 是 | 提交总条数 |
| `successCount` | integer | 是 | 成功入榜条数 |
| `unmatchedCount` | integer | 是 | 未匹配条数 |
| `unmatchedItems` | RankingBoardImportFailure[] | 是 | 未匹配清单，不静默丢弃（BDD-ADM-012） |

`RankingBoardImportFailure`：`rowNo` integer 是、`universityName` string 是、`rankNo` integer 是、`reason` string 是（如 `university_not_found`，设计建议）。

### 2.15 案例共享对象

`CaseListItem`：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 案例 id |
| `title` | string | 是 | 标题，≤200 |
| `coverFileId` | string\|null | 否 | 封面文件 id |
| `tagCodes` | string[] | 是 | 标签编码数组（TDD tag_codes JSON） |
| `authorTeacherId` | string\|null | 否 | 发布老师 id（运营代录可空） |
| `authorName` | string\|null | 否 | 老师姓名，只读派生（设计建议） |
| `source` | string | 是 | `teacher_lead` / `admin_entry`（老师线索或运营代录；PRD 中文，英文编码为设计建议） |
| `status` | string | 是 | 五态 `draft` / `pending_review` / `published` / `rejected` / `offline`；中文语义见 PRD REQ-ADM-018，英文编码为设计建议（TDD §4.13 未给案例专属枚举） |
| `rejectReason` | string\|null | 否 | 驳回原因，≤255 |
| `reviewerId` | string\|null | 否 | 审核人 id |
| `publishedAt` | date-time\|null | 否 | 发布时间 |
| `likeCount` | integer | 是 | 点赞数，只读 |
| `favoriteCount` | integer | 是 | 收藏数，只读 |
| `createdAt` | date-time | 是 | 创建时间 |
| `updatedAt` | date-time | 是 | 更新时间 |

`CaseDetail` 在 `CaseListItem` 基础上增加：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `applyInfo` | CaseApplyInfo | 是 | 申请意向 |
| `backgroundInfo` | CaseBackgroundInfo | 是 | 背景信息 |
| `storyRich` | string\|null | 否 | 案例故事，富文本 |
| `analysisRich` | string\|null | 否 | 深度分析，富文本 |
| `currentVersion` | ContentVersionRef\|null | 否 | 当前生效版本 |
| `createdBy` | string\|null | 否 | 创建人 |
| `updatedBy` | string\|null | 否 | 修改人 |

`CaseApplyInfo`（设计建议：TDD §4.12 未给 apply_info_json 结构，键名/类型待评审；语义来自 PRD REQ-ADM-018）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `expectedEnrollmentTime` | string | 否 | 期望入学时间，≤50 |
| `applicationTime` | string | 否 | 申请时间，≤50 |
| `targetCountries` | string[] | 否 | 申请国家/地区 |
| `applyStage` | string | 否 | 申请阶段（如本科/硕士/博士） |
| `targetMajor` | string | 否 | 申请专业 |
| `schoolRange` | string | 否 | 期望学校范围 |

`CaseBackgroundInfo`（设计建议，结构未在 TDD §4.12 定义）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `currentStatus` | string | 否 | 当前状态 |
| `bachelorSchoolType` | string | 否 | 本科学校类型 |
| `bachelorSchoolName` | string | 否 | 本科学校名称 |
| `bachelorMajor` | string | 否 | 本科主修专业 |
| `otherLanguageScore` | string | 否 | 其他语言成绩 |

`CaseSaveRequest`（创建/编辑共用）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `title` | string | 是 | 1–200 |
| `coverFileId` | string\|null | 否 | 封面文件 id |
| `tagCodes` | string[] | 否 | 标签编码数组 |
| `authorTeacherId` | string\|null | 否 | 发布老师 id；source=teacher_lead 时必填（设计建议） |
| `source` | string | 是 | `teacher_lead` / `admin_entry`（设计建议英文编码） |
| `applyInfo` | CaseApplyInfo | 否 | 申请意向 |
| `backgroundInfo` | CaseBackgroundInfo | 否 | 背景信息 |
| `storyRich` | string\|null | 否 | 案例故事 |
| `analysisRich` | string\|null | 否 | 深度分析 |
| `submitForReview` | boolean | 否 | 设计建议：true 表示提交审核，状态置 pending_review；默认 false（保持草稿） |

`CaseReviewRequest`：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `action` | string | 是 | `approve` / `reject` / `offline`（通过、驳回、下架；英文编码为设计建议） |
| `reason` | string | 条件 | 驳回/下架原因，≤255；action 为 reject 或 offline 时必填（PRD 驳回原因 / 审核语义） |

### 2.16 本批状态/枚举速查

| 枚举 | 取值 | 依据 |
|---|---|---|
| 内容状态 `content.status` | `draft` / `published` / `offline` | TDD §4.13；用于 university、major、ranking_board |
| 案例状态（设计建议） | `draft` / `pending_review` / `published` / `rejected` / `offline` | 中文语义见 PRD REQ-ADM-018；英文编码无冻结依据 |
| 排名来源 `source` | `USNEWS` / `QS` / `TIMES` | API-002 RankingEntry；PRD REQ-ADM-012 |
| 排名范围 `scope` | `WORLD` / `REGION` | API-002 RankingEntry |
| 榜单类型 `category` | `university` / `major` / `comprehensive` | PRD 中文；英文为设计建议 |
| 数据源领域 `scope` | `university` / `ranking` / `major` / `salary` | 设计建议（legacy 种子）；TDD 未给枚举 |
| 数据源授权 `authStatus` | `pending` / `confirmed` / `rejected` | 设计建议（legacy 种子）；TDD 未给枚举 |
| 导入匹配 `matchStatus` | `matched` / `unmatched` | 设计建议；TDD 未给枚举 |


## 3. 逐 operation 字段

### 3.1 API-UNIVERSITY-LIST — GET /shlx/universities（content:university:view，需登录）

**查询参数**：`PageQuery`（§2.1）+ `UniversityFilter`（§2.7）。`sortBy` 默认 `updatedAt`，`sortOrder` 默认 `desc`。

**请求体**：无（GET，无 body）。

**响应 data**：列表响应无 `data`；使用 `TableDataInfo`（`code`、`msg`、`rows`、`total`，可选 `requestId`），`rows` 元素见下表。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `rows` | UniversityListItem[] | 是 | 元素字段见 §2.5 |
| `total` | integer | 是 | 筛选后总条数 |

### 3.2 API-UNIVERSITY-CREATE — POST /shlx/universities（content:university:edit，需登录）

**请求体**：`UniversitySaveRequest`（§2.4）。含 `media` 视频照片（§2.4 子表）。

**响应 data**：`UniversityDetail`（§2.6）。新建后 `status=draft`、`publishedVersionId=null`。

校验：`cnName`/`enName`/`countryCode` 等必填缺失 40001；同国家内中英文名或别名重复 40002；传 `sourceId` 时须为 authStatus=confirmed 且 enabled 的数据源，否则 40002（PRD REQ-ADM-011）。

### 3.3 API-UNIVERSITY-GET — GET /shlx/universities/{id}（content:university:view，需登录）

**路径参数**：`id` string，必填，院校 id。

**请求体**：无。

**响应 data**：`UniversityDetail`（§2.6）；不存在 40401。

### 3.4 API-UNIVERSITY-UPDATE — PUT /shlx/universities/{id}（content:university:edit，需登录）

**路径参数**：`id` string，必填。

**请求体**：`UniversitySaveRequest`（§2.4），整对象保存（非 partial patch）；未传的可空字段按 null 清空。`status`、`browseCount`、`publishedVersionId` 只读不可写。

**响应 data**：`UniversityDetail`（§2.6）。已发布对象编辑只改主表，`content_version` 当前快照不变，直到重新发布（TDD §3.1）。

### 3.5 API-UNIVERSITY-PUBLISH — POST /shlx/universities/{id}/publish（content:university:publish，需登录）

**路径参数**：`id` string，必填。

**请求体**：`PublishRequest`（§2.2；可省略或空对象）。

**响应 data**：`PublishResult`（§2.2），其中 `status=published`，`versionNo` 为本轮新版本号。

发布校验（TDD §3.1）：必填缺失（如英文名）返回 40002 并定位字段，不生成版本（BDD-ADM-008）；通过后写新 `content_version`（旧 is_current=0）、主表 `status=published` 并更新 `published_version_id`；发布后触发缓存刷新。

### 3.6 API-UNIVERSITY-OFFLINE — POST /shlx/universities/{id}/offline（content:university:publish，需登录）

**路径参数**：`id` string，必填。

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `reason` | string | 是 | 下线原因，1–255；BDD-ADM-010 明确要求填写原因（TDD 无独立列，写操作审计日志） |

**响应 data**：`PublishResult`（§2.2），`status=offline`、`publishedVersionId=null`、`versionNo=null`。

下线：主表 `status` 置 `offline`，当前 `content_version.is_current` 置 0；App 访问返回 40401（BDD-ADM-010）。

### 3.7 API-CONTENT-SOURCE-LIST — GET /shlx/content-sources（content:source:view，需登录）

**查询参数**：`PageQuery` + 以下筛选：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 名称/负责人模糊匹配（设计建议） |
| `scope` | string | 否 | `university` / `ranking` / `major` / `salary`（设计建议枚举） |
| `authStatus` | string | 否 | `pending` / `confirmed` / `rejected`（设计建议枚举） |
| `enabled` | boolean | 否 | 启用状态 |
| `updatedFrom` | date-time | 否 | 更新时间下界（含） |
| `updatedTo` | date-time | 否 | 更新时间上界（含） |

`sortBy` 允许：`updatedAt`（默认）、`createdAt`、`name`。**请求体**：无。

**响应 data**：列表响应无 `data`；使用 `TableDataInfo`（`code`、`msg`、`rows`、`total`，可选 `requestId`），`rows` 元素见下表。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `rows` | ContentSourceItem[] | 是 | 元素字段见 §2.11 |
| `total` | integer | 是 | 总条数 |

### 3.8 API-CONTENT-SOURCE-CREATE — POST /shlx/content-sources（content:source:edit，需登录）

**请求体**：`ContentSourceSaveRequest`（§2.11）。

**响应 data**：`ContentSourceItem`（§2.11）。默认 `enabled=false`；authStatus=confirmed 需 `authProofFileId`；enabled=true 仅允许 confirmed。

### 3.9 API-CONTENT-SOURCE-GET — GET /shlx/content-sources/{id}（content:source:view，需登录）

**路径参数**：`id` string，必填，数据源 id。

**请求体**：无。

**响应 data**：`ContentSourceItem`（§2.11）；不存在 40401。

### 3.10 API-CONTENT-SOURCE-UPDATE — PUT /shlx/content-sources/{id}（content:source:edit，需登录）

**路径参数**：`id` string，必填。

**请求体**：`ContentSourceSaveRequest`（§2.11）；更新授权状态与 `enabled` 时须再次满足「confirmed 需授权证明、enabled=true 仅 confirmed」。

**响应 data**：`ContentSourceItem`（§2.11）。

### 3.11 API-UNIVERSITY-IMPORT — POST /shlx/universities/import（content:university:import，需登录）

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `sourceId` | string | 是 | 已确认授权且启用的数据源 id；须 scope=university、authStatus=confirmed、enabled=true，否则 40002 且不写入（BDD-ADM-048 / PRD REQ-ADM-011） |
| `fileId` | string | 是 | 上传后的 Excel 模板文件 id（`GET /shlx/files/{id}/preview` 可取）；列定义同 §2.4（设计建议） |
| `duplicateStrategy` | string | 否 | `skip` / `update`（设计建议，默认 `skip`） |
| `dryRun` | boolean | 否 | 设计建议：true 只校验不落库 |

**响应 data**（`UniversityImportResult`，设计建议结构）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `totalCount` | integer | 是 | 提交行数 |
| `successCount` | integer | 是 | 导入成功行数 |
| `failureCount` | integer | 是 | 失败行数 |
| `failures` | object[] | 是 | 每项 `rowNo` integer、`field` string\|null、`message` string（失败清单） |

授权不足时整批 40002 且零写入（BDD-ADM-048 / TC-048）；行级失败返回 200 + failures（设计建议）。

### 3.12 API-UNIVERSITY-EXPORT — POST /shlx/universities/export（content:university:export，需登录）

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `filters` | UniversityFilter | 否 | 复用列表筛选（TDD §5.1 导出类同筛选）；省略=全部 |
| `fields` | string[] | 否 | 导出列（字段 key 同 §2.5/§2.6）；省略=默认列（设计建议） |
| `format` | string | 否 | 固定 `xlsx`（设计建议） |
| `reason` | string | 否 | 申请理由，≤255（设计建议） |

**响应 data**（导出任务，设计建议；对应 `sys_export_task`）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `taskId` | string | 是 | sys_export_task.id |
| `status` | string | 是 | `pending_approval` / `queued` / `processing` / `success` / `failed` / `expired`（TDD §4.13） |
| `totalRows` | integer\|null | 否 | 总行数（完成后） |
| `needApproval` | boolean | 是 | 是否需审批（含 S2+ 字段需审批，TDD §3.3） |
| `expiresAt` | date-time\|null | 否 | 下载链接过期时间（24 小时，DATA-001 §6.2） |

若含 S2+ 字段需走导出审批（TDD §3.3 / PRD REQ-ADM-078）；超过 5 万行返回 60001。

### 3.13 API-UNIVERSITY-RANKING-SAVE — PUT /shlx/universities/{id}/rankings（content:university:edit，需登录）

**路径参数**：`id` string，必填。

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `items` | UniversityRanking[] | 是 | 整组替换该校三源排名（元素见 §2.8，请求不传 id）；空数组=清空（「可空」） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `items` | UniversityRanking[] | 是 | 保存后的条目，含 id |
| `updatedAt` | date-time | 是 | 保存时间 |

校验：同一 (source, scope, year) 唯一（TDD UNIQUE(university_id, source, scope, year)）；不得用同一来源填多个来源字段（PRD REQ-ADM-012）；`rankNo` 可空；违反返回 40002。

### 3.14 API-UNIVERSITY-ADMISSIONS-GET — GET /shlx/universities/{id}/admissions（content:university:view，需登录）

**路径参数**：`id` string，必填。**请求体**：无。

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `universityId` | string | 是 | 院校 id |
| `bachelor` | AdmissionProfile\|null | 是 | 本科面板，未维护为 null（§2.9） |
| `master` | AdmissionProfile\|null | 是 | 研究生面板，未维护为 null（§2.9） |

### 3.15 API-UNIVERSITY-ADMISSIONS-SAVE — PUT /shlx/universities/{id}/admissions（content:university:edit，需登录）

**路径参数**：`id` string，必填。

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `bachelor` | AdmissionProfileFields\|null | 否 | 本科面板；传则整体覆盖该 stage，省略=不改；`studentTypes` 仅此 stage 可用 |
| `master` | AdmissionProfileFields\|null | 否 | 研究生面板；传则整体覆盖 |

**响应 data**：与 §3.14 的 GET 相同（`universityId` + `bachelor` + `master`）。

校验：录取率/费用区间 min≤max；填写录取率或任一费用时 `sourceNote` 与 `dataUpdatedAt` 必填，否则 40002 且不保存（BDD-ADM-057）；本科/研究生分别保存；本科可维护普通/艺术生 `studentTypes`。

### 3.16 API-UNIVERSITY-ADMISSION-GET — GET /shlx/universities/{id}/admissions/{stage}（content:university:view，需登录）

**路径参数**：`id` string 必填；`stage` string 必填，`bachelor` / `master`。

**请求体**：无。

**响应 data**：`AdmissionProfile`（§2.9）；该 stage 未维护返回 40401（设计建议）。

### 3.17 API-UNIVERSITY-ADMISSION-SAVE — PUT /shlx/universities/{id}/admissions/{stage}（content:university:edit，需登录）

**路径参数**：`id` string 必填；`stage` string 必填，`bachelor` / `master`。

**请求体**：`AdmissionProfileFields`（§2.9）全量字段；stage 取自路径（不在 body）。

**响应 data**：`AdmissionProfile`（§2.9）。校验同 §3.15（40002 且不保存）。

### 3.18 API-UNIVERSITY-FACULTY-LIST — GET /shlx/universities/{id}/faculties（content:faculty:view，需登录）

**路径参数**：`id` string，必填，院校 id。

**查询参数**：`PageQuery` +：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 名称/英文名模糊匹配（设计建议） |
| `status` | string | 否 | `draft` / `published` / `offline` |

`sortBy` 允许：`sort`（默认，asc）、`name`、`createdAt`。**请求体**：无。

**响应 data**：列表响应无 `data`；使用 `TableDataInfo`（`code`、`msg`、`rows`、`total`，可选 `requestId`），`rows` 元素见下表。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `rows` | FacultyItem[] | 是 | 元素字段见 §2.10（含 counts、majors） |
| `total` | integer | 是 | 总条数 |

### 3.19 API-UNIVERSITY-FACULTY-CREATE — POST /shlx/universities/{id}/faculties（content:faculty:edit，需登录）

**路径参数**：`id` string，必填，院校 id。

**请求体**：`FacultySaveRequest`（§2.10）。**响应 data**：`FacultyItem`（§2.10）。

### 3.20 API-UNIVERSITY-FACULTY-UPDATE — PUT /shlx/universities/{id}/faculties/{facultyId}（content:faculty:edit，需登录）

**路径参数**：`id` string 必填；`facultyId` string 必填。

**请求体**：`FacultySaveRequest`（§2.10）。**响应 data**：`FacultyItem`（§2.10）；院系不存在 40401。

### 3.21 API-UNIVERSITY-FACULTY-DELETE — DELETE /shlx/universities/{id}/faculties/{facultyId}（content:faculty:edit，需登录）

**路径参数**：`id` string 必填；`facultyId` string 必填。

**请求体**：无（API-001 的 requestBody 是通用占位，按 DELETE 语义省略）。

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 被删院系 id |
| `deleted` | boolean | 是 | 固定 true |

若存在关联 `university_program` 招生项目，返回 40002 并提示存在关联项目，不删除（BDD-ADM-058 / TC-058）。

### 3.22 API-LEAGUE-LIST — GET /shlx/leagues（content:league:view，需登录）

**查询参数**：`PageQuery` +：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 名称/英文名模糊匹配（设计建议） |
| `status` | string | 否 | `draft` / `published` / `offline`（设计建议枚举） |
| `universityId` | string | 否 | 仅返回包含该院校的联盟（设计建议） |

`sortBy` 允许：`sort`（默认，asc）、`name`、`updatedAt`。**请求体**：无。

**响应 data**：列表响应无 `data`；使用 `TableDataInfo`（`code`、`msg`、`rows`、`total`，可选 `requestId`），`rows` 元素见下表。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `rows` | LeagueListItem[] | 是 | 元素字段见 §2.12 |
| `total` | integer | 是 | 总条数 |

### 3.23 API-LEAGUE-CREATE — POST /shlx/leagues（content:league:edit，需登录）

**请求体**：`LeagueSaveRequest`（§2.12）。**响应 data**：`LeagueDetail`（§2.12，含 members 按 sort 升序）。

名称 UNIQUE（TDD league.name），重复返回 40903 / 40002（按统一口径）。

### 3.24 API-LEAGUE-GET — GET /shlx/leagues/{id}（content:league:view，需登录）

**路径参数**：`id` string，必填，联盟 id。**请求体**：无。**响应 data**：`LeagueDetail`（§2.12）；不存在 40401。

### 3.25 API-LEAGUE-UPDATE — PUT /shlx/leagues/{id}（content:league:edit，需登录）

**路径参数**：`id` string，必填。

**请求体**：`LeagueSaveRequest`（§2.12）；`members` 为成员整组覆盖并按 `sort` 排序（拖拽排序保存，PRD REQ-ADM-015 / BDD-ADM-059）。

**响应 data**：`LeagueDetail`（§2.12）；成员顺序写入后 App 联盟页按新顺序展示。

### 3.26 API-MAJOR-LIST — GET /shlx/majors（content:major:view，需登录）

**查询参数**：`PageQuery` +：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 中文名/英文名模糊匹配（设计建议） |
| `categoryCode` | string | 否 | 门类编码，精确 |
| `disciplineCode` | string | 否 | 学科编码，精确 |
| `status` | string | 否 | `draft` / `published` / `offline` |

`sortBy` 允许：`sort`（默认，asc）、`updatedAt`、`cnName`。**请求体**：无。

**响应 data**：列表响应无 `data`；使用 `TableDataInfo`（`code`、`msg`、`rows`、`total`，可选 `requestId`），`rows` 元素见下表。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `rows` | MajorListItem[] | 是 | 元素字段见 §2.13 |
| `total` | integer | 是 | 总条数 |

### 3.27 API-MAJOR-CREATE — POST /shlx/majors（content:major:edit，需登录）

**请求体**：`MajorSaveRequest`（§2.13）。**响应 data**：`MajorDetail`（§2.13），新建 `status=draft`。

校验：`enName` 唯一（TDD major UNIQUE(en_name)），重复 40903 / 40002；纯系统聚合的 relatedProgramCount / relatedCaseCount 不可写。

### 3.28 API-MAJOR-GET — GET /shlx/majors/{id}（content:major:view，需登录）

**路径参数**：`id` string，必填，专业 id。**请求体**：无。**响应 data**：`MajorDetail`（§2.13）；不存在 40401。

### 3.29 API-MAJOR-UPDATE — PUT /shlx/majors/{id}（content:major:edit，需登录）

**路径参数**：`id` string，必填。

**请求体**：`MajorSaveRequest`（§2.13），整对象保存。**响应 data**：`MajorDetail`（§2.13）。

### 3.30 API-MAJOR-CAREERS-SAVE — PUT /shlx/majors/{id}/careers（content:major:edit，需登录）

**路径参数**：`id` string，必填，专业 id。

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `items` | MajorCareerInput[] | 是 | **覆盖保存**：整组替换 major_career，空数组=清空；元素见 §2.13 |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `items` | MajorCareer[] | 是 | 保存后的完整岗位薪资列表（含 id、majorId） |
| `updatedAt` | date-time | 是 | 保存时间（设计建议） |

每条须有岗位名、平均年薪、数据年份、来源（PRD REQ-ADM-016 / BDD-ADM-011）；`sourceId` 必须为已确认授权且启用的数据源（scope=major 或 salary），否则 40002。

### 3.31 API-MAJOR-PUBLISH — POST /shlx/majors/{id}/publish（content:major:publish，需登录）

**路径参数**：`id` string，必填。

**请求体**：`PublishRequest`（§2.2，可省略）。**响应 data**：`PublishResult`（§2.2），`status=published`。

发布前按 TDD §3.1 校验必填项，写新 content_version 并替换当前快照；不满足 40002 不生成版本。

### 3.32 API-MAJOR-OFFLINE — POST /shlx/majors/{id}/offline（content:major:publish，需登录）

**路径参数**：`id` string，必填。

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `reason` | string | 是 | 下线原因，1–255；设计建议（BDD-ADM-010 只明示院校下线原因，专业复用同一动作约定） |

**响应 data**：`PublishResult`（§2.2），`status=offline`，快照 is_current=0，App 40401。

### 3.33 API-RANKING-BOARD-LIST — GET /shlx/ranking-boards（content:ranking:view，需登录）

**查询参数**：`PageQuery` +：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 榜单名/发布机构模糊匹配（设计建议） |
| `year` | integer | 否 | 年份 |
| `category` | string | 否 | `university` / `major` / `comprehensive` |
| `scope` | string | 否 | `WORLD` / `REGION` |
| `status` | string | 否 | `draft` / `published` / `offline` |
| `sourceId` | string | 否 | 绑定数据源 id |

`sortBy` 允许：`updatedAt`（默认）、`year`、`sort`。**请求体**：无。

**响应 data**：列表响应无 `data`；使用 `TableDataInfo`（`code`、`msg`、`rows`、`total`，可选 `requestId`），`rows` 元素见下表。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `rows` | RankingBoardListItem[] | 是 | 元素字段见 §2.14 |
| `total` | integer | 是 | 总条数 |

### 3.34 API-RANKING-BOARD-CREATE — POST /shlx/ranking-boards（content:ranking:edit，需登录）

**请求体**：`RankingBoardSaveRequest`（§2.14）。**响应 data**：`RankingBoardDetail`（§2.14），新建 `status=draft`、`universityCount`/`unmatchedCount` 自动统计。

### 3.35 API-RANKING-BOARD-GET — GET /shlx/ranking-boards/{id}（content:ranking:view，需登录）

**路径参数**：`id` string，必填，榜单 id。**请求体**：无。**响应 data**：`RankingBoardDetail`（§2.14）；不存在 40401。

### 3.36 API-RANKING-BOARD-UPDATE — PUT /shlx/ranking-boards/{id}（content:ranking:edit，需登录）

**路径参数**：`id` string，必填。**请求体**：`RankingBoardSaveRequest`（§2.14）。**响应 data**：`RankingBoardDetail`（§2.14）。

### 3.37 API-RANKING-BOARD-ITEM-LIST — GET /shlx/ranking-boards/{id}/items（content:ranking:view，需登录）

**路径参数**：`id` string，必填，榜单 id。

**查询参数**：`PageQuery` +：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 院校名模糊匹配（设计建议） |
| `matchStatus` | string | 否 | `matched` / `unmatched`（设计建议枚举） |
| `universityId` | string | 否 | 匹配到的院校 id，精确 |

`sortBy` 允许：`rankNo`（默认，asc）、`universityName`。**请求体**：无。

**响应 data**：列表响应无 `data`；使用 `TableDataInfo`（`code`、`msg`、`rows`、`total`，可选 `requestId`），`rows` 元素见下表。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `rows` | RankingBoardItem[] | 是 | 元素字段见 §2.14 |
| `total` | integer | 是 | 总条数 |

### 3.38 API-RANKING-BOARD-ITEM-IMPORT — POST /shlx/ranking-boards/{id}/items/import（content:ranking:edit，需登录）

**路径参数**：`id` string，必填，榜单 id。

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `sourceId` | string | 是 | 已确认授权且启用的数据源 id；须 scope=ranking、authStatus=confirmed、enabled=true，否则 40002 且不写入（BDD-ADM-048 / PRD REQ-ADM-017） |
| `fileId` | string | 条件 | 上传后的 Excel 文件 id；与 `items` 二选一（设计建议） |
| `items` | RankingBoardImportItem[] | 条件 | 在线提交时与 `fileId` 二选一；元素见 §2.14 |

**响应 data**：`RankingBoardImportResult`（§2.14）：`totalCount`、`successCount`、`unmatchedCount`、`unmatchedItems[]`（每项含 rowNo/universityName/rankNo/reason）。

匹配不到院校的条目进入未匹配清单，不静默丢弃（BDD-ADM-012 / TC-012）；名次唯一（UNIQUE(board_id, rank_no)），冲突 40002。

### 3.39 API-RANKING-BOARD-PUBLISH — POST /shlx/ranking-boards/{id}/publish（content:ranking:publish，需登录）

**路径参数**：`id` string，必填。

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `remark` | string | 否 | 版本备注，≤255（content_version.remark） |
| `sourceId` | string | 否 | 发布时确认/绑定授权的数据源 id；不传则校验排行榜现有 sourceId（设计建议） |

**响应 data**：`PublishResult`（§2.2），`status=published`。

发布前须绑定已确认授权数据源（不满足返回 40002，PRD REQ-ADM-017）；发布写新 content_version 并覆盖当前快照。

### 3.40 API-CASE-LIST — GET /shlx/cases（content:case:view，需登录）

**查询参数**：`PageQuery` +：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 标题模糊匹配（设计建议） |
| `status` | string | 否 | 案例五态见 §2.15 |
| `source` | string | 否 | `teacher_lead` / `admin_entry` |
| `tagCode` | string | 否 | 标签编码（设计建议） |
| `authorTeacherId` | string | 否 | 发布老师 id |
| `publishedFrom` | date-time | 否 | 发布时间下界（含） |
| `publishedTo` | date-time | 否 | 发布时间上界（含） |

`sortBy` 允许：`updatedAt`（默认）、`createdAt`、`publishedAt`、`likeCount`。**请求体**：无。

**响应 data**：列表响应无 `data`；使用 `TableDataInfo`（`code`、`msg`、`rows`、`total`，可选 `requestId`），`rows` 元素见下表。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `rows` | CaseListItem[] | 是 | 元素字段见 §2.15 |
| `total` | integer | 是 | 总条数 |

### 3.41 API-CASE-CREATE — POST /shlx/cases（content:case:edit，需登录）

**请求体**：`CaseSaveRequest`（§2.15），含 `applyInfo` / `backgroundInfo` 子结构（设计建议结构）。

**响应 data**：`CaseDetail`（§2.15），新建 `status=draft`；`submitForReview=true` 时置 `pending_review`（设计建议）。

### 3.42 API-CASE-GET — GET /shlx/cases/{id}（content:case:view，需登录）

**路径参数**：`id` string，必填，案例 id。**请求体**：无。**响应 data**：`CaseDetail`（§2.15）；不存在 40401。

### 3.43 API-CASE-UPDATE — PUT /shlx/cases/{id}（content:case:edit，需登录）

**路径参数**：`id` string，必填。**请求体**：`CaseSaveRequest`（§2.15）。**响应 data**：`CaseDetail`（§2.15）。

`submitForReview=true` 时由 draft/rejected 提交为 pending_review（设计建议状态流转）。

### 3.44 API-CASE-REVIEW — POST /shlx/cases/{id}/review（content:case:review，需登录）

**路径参数**：`id` string，必填，案例 id。

**请求体**：`CaseReviewRequest`（§2.15）：`action` 必填（`approve` / `reject` / `offline`）；`reason` 在 reject/offline 时必填，≤255。

**响应 data**：`CaseDetail`（§2.15）。

状态：approve → `published` 并写 `published_at`、`reviewer_id`（BDD-ADM-013 通过后 App 案例列表可见）；reject → `rejected` 写 `reject_reason`；offline → `offline`。动作英文编码与五态均为设计建议（PRD REQ-ADM-018 只给中文语义）。


## 4. 实现约束 / 验收提示

- 本批 44 个 operation 的 `x-schema-status` 在 API-001 原为 `待完善`；并入时将改为 `已完成` 并引用本文件共享 components（不得在未走 CR 时改 API-001 1.0.0）。

- 必读验收：BDD-ADM-008/009/010/011/012/013/048/057/058/059 及对应 TC。特别：院校发布缺英文名 → 40002 且不生成版本；三源排名可空 App 显示「—」；下线后主表 offline、is_current=0、App 40401；未授权数据源导入返回 40002 且零写入；招生面板缺来源/更新日期 → 40002 不保存；有项目时删院系拒绝；联盟成员拖拽排序生效。

- 未明确依据：本文件中所有标「设计建议」的枚举/必填/字段（如数据源 scope/authStatus、案例五态英文编码、matchStatus、studentTypes、sourceNote、排序权重方向、导出/导入结果结构等）须走评审，不得当冻结事实。

- 需在 CR 中处理的契约缺口：① API-001 ASM-API-08 的 id integer 与本批 ID string 约定冲突；② PRD REQ-ADM-013 要本科「普通/艺术生」筛选但 TDD §4.4 无列（本文件给 studentTypes 设计建议）；③ TDD §4.13 未给案例五态/榜单 match_status/数据源枚举；④ API-001 无 `university_program`、`faculty_major` 的 CRUD 接口，PRD REQ-ADM-014 的招生项目维护无法从这 44 个 operation 完成；⑤ API-001 无榜单/联盟的 offline operation（榜单只有 publish；联盟无 publish/offline），与 TDD 内容三态不完整；⑥ 本批无内容版本历史/回滚 operation（TDD §3.1 提到回滚，§5.2 未列对应路径）；⑦ 导出为异步任务+审批的响应结构为设计建议，需与 sys_export_task 契约对齐。

- 未改任何既有文件；未 git commit。

