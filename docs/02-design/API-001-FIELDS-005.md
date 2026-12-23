---
project_id: shanliuxue
doc_id: API-001-FIELDS-005
doc_type: API-FIELDS
spec_version: 1.2.0
status: 已批准
owner: 架构
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-18 | 第二批字段级契约增补：测试与智能 / 社区治理 49 个 operation；未改冻结 API-001 原文，待 CR-002 并入
  - 1.2.0 | 2026-12-23 | 随 API-001 1.2.0（CR 授权）：RF-12 采纳回写——rate_rule_regression_run/rate_rule_base_config/translation_config/city_config 为 DATA 1.2.0 新表候选（RF-ADDENDUM A-03），本版不新增 op、不伪造持久化；rate_rule_version.updatedAt 按 RF-12 裁决以 createdAt 兜底展示（不新造列）。
---

# API-001 字段级契约增补 005：测试与智能 / 社区治理

> 配合 [API-001.yaml](API-001.yaml) 1.0.0 使用的字段级补充草案。冻结基线原文不改；待 [CR-002](../00-governance/CR-REG-001.md) 批准后并入 API-001 下一版。
> 范围：**API-RATE-RULE-VERSION-LIST … API-CITY-CONFIG-UPDATE**，共 **49 个 operation**（逐条见 §3，覆盖 49/282；不重列 FIELDS-001 的 Auth/Dashboard）。
> 来源：TDD V1.1 §4.4–§4.6、§4.12、§4.13、§5.2；PRD-002 REQ-ADM-024~038；DATA-001 §1/§6；BDD-001 exam-rule / ugc-moderation。

## 1. 通用约定（本批）

- 响应包络沿用 API-001：单对象/动作用 `R<T>`（`code`/`msg`/`data`，可带 `requestId`）；成功 `code` 暂按 API-001 的 200（CLAR-009 已确认）。**列表用 API-001 `PageSuccess` → `TableDataInfo`（`code`/`msg`/`rows`/`total`），无 `data` 字段**；下文「响应 rows[]」即列表的字段表。
- 分页/排序统一沿用 API-001 `PageQuery`（§2.1），不在每个列表重复展开；各列表只列本 operation 自己的筛选参数。
- 类型：ID 用 string（内部 int64，FIELDS-001 §1 约定；路径 `{id}` 的 API-001 原参数仍声明 integer(int64)，本文不改冻结原文）。时间用带时区的 ISO 8601 date-time（Asia/Shanghai）；纯日期用 YYYY-MM-DD 的 date；金额 number 两位小数（TDD §4.1 DECIMAL(12,2)），占比 number 两位（DECIMAL(5,2)），字符数/积分为 integer。字段名一律 lowerCamelCase（TDD §5.1）。
- 49 个 operation 的 `x-login-required=true`：需 `Authorization: Bearer <accessToken>`，并校验标题括号中的 `x-permission`（API-001 原值，未改前缀）；无权限 40301。状态变更写接口带 `X-Idempotency-Key`（TDD §5.1），可选带 `X-Request-Id`。
- 「必填=是」= 响应中必有该键 / 请求中必传；「否」= 可缺省或可为 null。响应中类型写 `string|null` 的可空。
- 来源写法：括注 TDD §4.x / PRD REQ-ADM-xxx / BDD SC-xxx 的是原文依据；**说明带「设计建议」的，是字段级草案提案，不是已冻结事实**（TDD §5.2 未给请求体字段、筛选参数与请求枚举）。所有校验失败按 API-001 ErrorResponse（TDD §5.4 错误码）。
- 状态枚举（TDD §4.13 原文值）见 §2.2。请求里的动作枚举（pass/take_down/...）TDD 未定义，一律为**设计建议**（小写 snake_case，与 TDD 状态值同风格）；落地前需 CR 确认。

## 2. 共享对象

### 2.1 PageQuery（沿用 API-001 components.schemas.PageQuery）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `page` | integer | 否 | 页码从 1 开始，默认 1（API-001 PageQuery） |
| `pageSize` | integer | 否 | 1–100，默认 20（API-001 PageQuery） |
| `sortBy` | string | 否 | 排序字段；各列表文内给出建议值（设计建议） |
| `sortOrder` | string | 否 | `asc` 或 `desc`（API-001 PageQuery） |

分页响应：`TableDataInfo.rows` 为下列对象数组，`total` 为筛选后总条数（integer）。以下表格中的「响应 rows[]」均指该数组的元素。

### 2.2 状态 / 枚举速查（TDD §4.13 原文值）

| 字段用途 | 取值 |
|---|---|
| `rateRuleVersion.status` | draft、regression、published、archived |
| `reviewStatus`（post/comment/discussion） | machine_pending、passed、suspected、manual_passed、taken_down、appealing、restored |
| `content.status`（post/comment/discussion 的 status） | draft、published、offline |
| `report.status` | pending、valid、invalid |
| `appeal.status` | pending、approved、rejected |
| `sensitiveWord.level` | block、review、replace |
| other_test.status、sensitive_word.status | TDD §4.13 未给枚举（见各 operation 内的设计建议） |

### 2.3 UserBrief（用户摘要）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId` | string | 是 | app_user.id |
| `nickname` | string | 是 | app_user.nickname |
| `avatarUrl` | string\|null | 否 | app_user.avatar_file_id 的签名 URL；无则 null |
| `phoneMasked` | string\|null | 否 | app_user.phone_mask；只返回掩码，不返回明文（NFR-007） |

### 2.4 MediaFileRef（文件引用）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `fileId` | string | 是 | 文件 ID（slx_file.id） |
| `url` | string\|null | 否 | 带登录水印的短时效签名 URL（TDD §3.3、NFR-008）；私有文件不返回原图直链 |
| `expiresAt` | string(date-time)\|null | 否 | 签名 URL 过期时间（设计建议） |

### 2.5 ScoreBand（分数段）

学术档：`{ grade: "B1"|"B2"|"B3"|"B4"|"B5", min: number, max: number }`；
语言档：`{ level: "L1"…"L10", min: number, max: number }`。
TDD §4.12 要求每个申请项目下 B1–B5、L1–L10 连续覆盖 0 到满分；区间闭合且无重叠为设计建议。

### 2.6 RateRuleConfig（`rate_rule_version.config_json` 的 API 视图）

TDD §4.12 的 snake_case 键按 TDD §5.1 转写为 lowerCamelCase；示例数字不是契约值。`fields` 的申请项目键：TDD 示例只有 bachelor/master，PRD REQ-ADM-031 明确硕士与博士并存，**phd 为设计建议**。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `fields` | object | 是 | 表单可选值集合；键为申请项目（bachelor/master/phd） |
| `fields.<stage>.academic` | string[] | 是 | 学术成绩类型：bachelor 为 gaokao_750、avg_100；master/phd 为 avg_100、gpa_4（TDD §4.12 示例、PRD REQ-ADM-031） |
| `fields.<stage>.language` | string[] | 是 | toefl、ielts、none（BDD SC-066） |
| `fields.<stage>.budget` | string[] | 是 | 预算区间 code；TDD §4.12 示例 lt10、10to20、20to30、gt30，实际取 §3.9 base config 的 budgetRanges |
| `academicGrades` | object | 是 | `{ <stage>: { <academicType>: ScoreBand[] } }`，grade 取 B1–B5，连续覆盖 0 到该成绩满分（TDD §4.12） |
| `languageLevels` | object | 是 | `{ <languageType>: ScoreBand[] }`，level 取 L1–L10，连续；none 固定 `{ "level": "L1" }`（TDD §4.12） |
| `matchMatrix` | MatchMatrixRow[] | 是 | 学术档 × 语言档 × 录取率区间 → 匹配档（PRD REQ-ADM-032） |
| `matchMatrix[].academic` | string | 是 | B1–B5 |
| `matchMatrix[].language` | string | 是 | L1–L10 |
| `matchMatrix[].admissionRateMin` | number | 是 | 录取率下限，0–100（单位 %，两位小数） |
| `matchMatrix[].admissionRateMax` | number | 是 | 录取率上限，0–100，且 ≥ min（设计建议） |
| `matchMatrix[].category` | string | 是 | reach、target、safety（TDD §4.12 示例小写；API-002-app 用 SPRINT/CORE/SAFETY，冲突待 CR） |
| `templates.result` | string | 是 | 测试结果文案（PRD REQ-ADM-032） |
| `templates.advice` | string | 是 | TDD §4.12 的评估意见；PRD 另提「申请建议」——是否拆 evaluation/suggestion 两键待 CR（设计建议） |
| `templates.disclaimer` | string | 是 | 免责声明（示例：仅供初步评估，不构成录取承诺） |

### 2.7 RateRuleBaseConfig（录取率测试表单字段与满分配置）

PRD REQ-ADM-031：四字段（申请项目、学术成绩、语言成绩、留学预算）固定、不得增减；只可改各申请项目下的成绩类型、满分和预算区间选项。字段名对齐 API-002-app RateTestFormConfig。**TDD §4.6 没有 base-config 存储表，本对象是设计建议**（存储见 §4）。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `applicationStages` | RateRuleBaseStage[] | 是 | 按申请项目（bachelor/master/phd）分组的选项 |
| `applicationStages[].key` | string | 是 | bachelor、master、phd（设计建议枚举，PRD REQ-ADM-031） |
| `applicationStages[].label` | string | 是 | 展示名，如 本科/硕士/博士 |
| `applicationStages[].academicFields` | object[] | 是 | 元素 `{ type: string, label: string, maxScore: number }`；type 如 gaokao_750/avg_100/gpa_4；maxScore 为该成绩满分（PRD REQ-ADM-031） |
| `applicationStages[].languageFields` | object[] | 是 | 元素 `{ type: string, label: string, maxScore: number\|null }`；type 为 toefl/ielts/none，none 的 maxScore 为 null（BDD SC-066） |
| `applicationStages[].budgetRanges` | object[] | 是 | 元素 `{ code: string, label: string, min: number\|null, max: number\|null }`；code 如 lt10（TDD §4.12）；区间单位 PRD 未定，建议人民币万元/年（设计建议） |
| `disclaimer` | string | 否 | 表单免责声明；API-002-app RateTestFormConfig 有该字段 |
| `updatedBy` | string\|null | 否 | 最后修改人 ID（设计建议） |
| `updatedAt` | string(date-time)\|null | 否 | 最后修改时间（设计建议） |

### 2.8 RateRuleVersionSummary / RateRuleVersionDetail

Summary（列表行）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `versionId` | string | 是 | rate_rule_version.id |
| `versionNo` | string | 是 | 版本号；VARCHAR(20)、UNIQUE(version_no)（TDD §4.6） |
| `status` | string | 是 | draft、regression、published、archived（TDD §4.13） |
| `note` | string\|null | 否 | 版本备注，VARCHAR(255)（TDD §4.6） |
| `createdBy` | string | 是 | 创建人 ID（rate_rule_version.created_by） |
| `createdByName` | string\|null | 否 | 创建人展示名（设计建议） |
| `createdAt` | string(date-time) | 是 | 创建时间（TDD §4.6） |
| `publishedBy` | string\|null | 否 | 发布人 ID（published_by） |
| `publishedByName` | string\|null | 否 | 发布人展示名（设计建议） |
| `publishedAt` | string(date-time)\|null | 否 | 发布时间；PRD REQ-ADM-032 的「生效时间」以本字段为准（TDD 无独立 effective_at 列） |

Detail = Summary 全部字段 +

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `config` | RateRuleConfig | 是 | 该版本的规则配置（§2.6） |
| `latestRegression` | RegressionRun\|null | 否 | 最新一次回归结果（§2.9，设计建议；只读） |

### 2.9 RegressionRun（设计建议对象）

TDD §4.6 未定义回归用例/执行记录表（§4 遗留）；以下为满足「触发回归用例集 / 发布前必须全部通过」所需的响应契约，字段均为设计建议。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `regressionId` | string | 是 | 本次回归 ID（设计建议） |
| `versionId` | string | 是 | 被回归的规则版本 ID |
| `status` | string | 是 | queued、running、passed、failed（设计建议） |
| `totalCount` | integer | 是 | 用例总数，不少于 20（PRD REQ-ADM-033） |
| `passedCount` | integer | 是 | 通过数（设计建议） |
| `failedCount` | integer | 是 | 失败数（设计建议） |
| `startedAt` | string(date-time)\|null | 否 | 开始时间（设计建议） |
| `finishedAt` | string(date-time)\|null | 否 | 结束时间（设计建议） |
| `executedBy` | string | 否 | 触发人 ID（设计建议） |
| `failedSamples` | object[] | 否 | 失败样例（BDD SC-020 页面列出失败样例）；元素 `{sampleId, name, inputSummary, expectedSummary, actualSummary, message}` 均为 string\|null（设计建议） |

### 2.10 RateTestReport（`rate_test_record.report_json` 的报告视图）

TDD 未逐字段定义 report_json 结构；以下字段名对齐 API-002-app RateTestRecord，整体为设计建议。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `resultText` | string | 是 | 测试结果文案（PRD REQ-ADM-032 的测试结果模板） |
| `evaluation` | string\|null | 否 | 评估意见（设计建议） |
| `suggestions` | string[] | 是 | 申请建议（设计建议） |
| `recommendedTeachers` | object[] | 是 | 推荐老师摘要 `{teacherId, realName, avatarUrl}`（设计建议） |
| `disclaimer` | string | 是 | 免责声明（TDD §4.12） |
| `generatedAt` | string(date-time) | 是 | 报告生成时间（设计建议） |

### 2.11 RateTestRecordSummary / RateTestRecordDetail

Summary（列表行；PRD REQ-ADM-034 列表字段全覆盖）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `recordId` | string | 是 | rate_test_record.id |
| `user` | UserBrief | 是 | 用户摘要（§2.3；列表的「用户」） |
| `universityId` | string | 是 | rate_test_record.university_id |
| `universityName` | string\|null | 否 | 院校名称（设计建议：join 院校名） |
| `projectStage` | string | 是 | rate_test_record.project_stage（申请项目） |
| `academicType` | string | 是 | academic_type，如 gaokao_750/avg_100/gpa_4 |
| `academicScore` | number | 是 | academic_score（两位小数） |
| `languageType` | string | 是 | language_type：toefl/ielts/none |
| `languageScore` | number\|null | 否 | language_score；languageType=none 可为 null |
| `budgetCode` | string | 是 | budget_code（预算） |
| `academicGrade` | string | 是 | academic_grade：B1–B5 |
| `languageLevel` | string | 是 | language_level：L1–L10 |
| `matchCategory` | string | 是 | match_category：reach、target、safety |
| `ruleVersionId` | string | 是 | rule_version_id |
| `ruleVersionNo` | string\|null | 否 | 规则版本号（设计建议：join rate_rule_version.version_no） |
| `createdAt` | string(date-time) | 是 | 测试时间（TDD §4.6 的 created_at） |

Detail = Summary + `report`（RateTestReport，§2.10）。只读，不修改原记录（BDD SC-067）。

### 2.12 OtherTest（其他测试主数据）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `testId` | string | 是 | other_test.id |
| `code` | string | 是 | VARCHAR(32)、UNIQUE(code)（TDD §4.6） |
| `name` | string | 是 | VARCHAR(100) |
| `description` | string\|null | 否 | VARCHAR(255) |
| `status` | string | 是 | TDD §4.13 无 other_test.status 枚举；建议 draft/published/offline（设计建议） |
| `sort` | integer | 是 | 排序 |
| `questionCount` | integer | 否 | 题目数（聚合；设计建议） |
| `bandCount` | integer | 否 | 结果区间数（聚合；设计建议） |
| `createdAt` | string(date-time)\|null | 否 | TDD §4.1 common 列（设计建议） |
| `updatedAt` | string(date-time)\|null | 否 | TDD §4.1 common 列（设计建议） |

### 2.13 OtherTestQuestion（题目）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `questionId` | string | 是 | other_test_question.id |
| `seq` | integer | 是 | 顺序（TDD §4.6 seq） |
| `title` | string | 是 | 题干，≤500（TDD VARCHAR(500)） |
| `options` | OtherTestOption[] | 是 | 选项（options_json，PRD REQ-ADM-035：选项与分值） |
| `options[].optionId` | string | 是 | 选项 ID（与 API-002-app 的 optionId 对齐；设计建议） |
| `options[].label` | string | 是 | 选项文本（设计建议） |
| `options[].score` | number | 是 | 该选项分值（PRD REQ-ADM-035；设计建议字段名） |

### 2.14 OtherTestBand（结果区间）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `bandId` | string | 是 | other_test_result_band.id |
| `minScore` | number | 是 | 分数下限，DECIMAL(6,2)（TDD §4.6） |
| `maxScore` | number | 是 | 分数上限，DECIMAL(6,2)（TDD §4.6） |
| `resultTitle` | string | 是 | 结果标题，≤100（TDD §4.6） |
| `resultText` | string | 是 | 结果文案（result_text_rich） |
| `advice` | string | 是 | 其他建议（advice_rich） |
| `sort` | integer | 是 | 排序 |

### 2.15 AiConfig（AI 小闪配置）

TDD §4.6 >>ai_config 是 `config_key`+`config_value JSON` 的键值表；本对象是聚合后的 API 视图（config_key 切分属实现细节，设计建议）。依据 PRD REQ-ADM-036 与 DATA-001 / BDD SC-050。除 `updatedBy`/`updatedAt` 外均为可写配置。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `enabled` | boolean | 是 | AI 小闪总开关（PRD REQ-ADM-036；BDD SC-050 可手动关闭） |
| `initialQuota` | integer | 是 | 初始额度，字符（字）；PRD 默认 8000 字 |
| `quotaDeductScope` | string | 是 | 扣减口径：input_output（输入与输出合计）（PRD REQ-ADM-036；枚举为设计建议） |
| `quotaDeductTiming` | string | 是 | 扣减时机：after_answer（回答完成后一次性扣减）（设计建议） |
| `quotaSources` | string[] | 是 | 额度来源：task、exchange（PRD：任务或兑换，不做付费；取值设计建议） |
| `welcomeText` | string | 是 | 欢迎语（PRD REQ-ADM-036） |
| `quickQuestions` | string[] | 是 | 快捷提问（PRD REQ-ADM-036） |
| `guessQuestions` | string[] | 是 | 猜你想问（PRD REQ-ADM-036） |
| `recommendedUniversityIds` | string[] | 是 | 推荐院校 ID 列表（PRD 的推荐院校；字段名设计建议） |
| `disclaimer` | string | 是 | 免责声明（PRD REQ-ADM-036） |
| `sensitiveWordPolicy` | string | 是 | 敏感词策略：refuse（拒答）、rewrite（改写）（PRD REQ-ADM-036） |
| `modelParams.model` | string | 是 | 模型名（PRD 模型参数；设计建议字段） |
| `modelParams.temperature` | number | 否 | 温度，0–2（设计建议） |
| `modelParams.topP` | number | 否 | topP，0–1（设计建议） |
| `modelParams.maxTokens` | integer | 否 | 最大输出 token 数（设计建议） |
| `dailyCostAlertThreshold` | number | 是 | 日成本告警阈值，CNY 元/日，两位小数（PRD REQ-ADM-036/050） |
| `alertReceiverIds` | string[] | 是 | 告警接收人（sys_admin_user.id 列表；PRD REQ-ADM-036） |
| `updatedBy` | string\|null | 否 | 最后修改人 ID（只读） |
| `updatedAt` | string(date-time)\|null | 否 | 最后修改时间（只读） |

### 2.16 AiUsageDailyItem（AI 日成本明细）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `statDate` | string(date) | 是 | 统计日期（ai_usage_daily.stat_date） |
| `scene` | string | 是 | 场景（VARCHAR(20)）；建议 ai_chat/translation 等，字典待定（设计建议） |
| `model` | string | 是 | 模型（VARCHAR(64)） |
| `requestCount` | integer | 是 | 请求数 |
| `inputChars` | integer | 是 | 输入字符数 |
| `outputChars` | integer | 是 | 输出字符数 |
| `costAmount` | number | 是 | 成本，CNY 元，两位小数（DECIMAL(12,2)） |
| `alertSent` | boolean | 是 | 该日是否已发送成本告警（alert_sent） |
| `createdAt` | string(date-time)\|null | 否 | 创建时间 |
| `updatedAt` | string(date-time)\|null | 否 | 更新时间 |

### 2.17 AiSessionSummary / AiMessage

Summary（列表行）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `sessionId` | string | 是 | ai_session.id |
| `user` | UserBrief | 是 | 用户（§2.3） |
| `title` | string | 是 | 会话标题，≤200（TDD §4.6） |
| `messageCount` | integer | 是 | 消息数 |
| `totalChars` | integer | 是 | 字符消耗（total_chars） |
| `sensitiveHitCount` | integer | 是 | 敏感词命中次数 |
| `createdAt` | string(date-time) | 是 | 创建时间 |
| `updatedAt` | string(date-time) | 是 | 更新时间 |

Detail 追加 `messages`：AiMessage[]（脱敏对话内容）。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `messageId` | string | 是 | ai_message.id |
| `role` | string | 是 | user、assistant（TDD §4.6 role；system 是否出现待确认，设计建议） |
| `contentMasked` | string | 是 | 脱敏后内容（ai_message.content_masked，绝不返回原文；BDD SC-024） |
| `charCount` | integer | 是 | 字符数 |
| `sensitiveHit` | boolean | 是 | 是否命中敏感词（sensitive_hit） |
| `createdAt` | string(date-time) | 是 | 创建时间 |

### 2.18 TranslationConfig（翻译配置）

PRD REQ-ADM-038 / BDD SC-068。TDD §4 无翻译配置表，落点待 CR（建议 sys_config 或 app_config_version，设计建议）。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `enabled` | boolean | 是 | 翻译开关（PRD REQ-ADM-038） |
| `languages` | object[] | 是 | 语种列表（首期保证中英互译）；元素 `{code, label, enabled}` |
| `languages[].code` | string | 是 | 语种 code（如 zh-CN、en；设计建议） |
| `languages[].label` | string | 是 | 语种展示名（设计建议） |
| `languages[].enabled` | boolean | 是 | 是否启用（设计建议） |
| `historyRetentionDays` | integer | 是 | 历史保留天数；PRD REQ-ADM-038 为 30 天 |
| `provider` | object | 是 | 供应商配置，只读（PRD/BDD SC-068） |
| `provider.name` | string | 是 | 供应商名（设计建议） |
| `provider.endpoint` | string\|null | 否 | 接口地址（设计建议） |
| `provider.model` | string\|null | 否 | 模型（设计建议） |
| `provider.apiKeyMasked` | string | 是 | 密钥掩码，永不返回明文（BDD SC-068） |
| `provider.configured` | boolean | 是 | 是否已配置（设计建议） |
| `updatedBy` | string\|null | 否 | 最后修改人（只读） |
| `updatedAt` | string(date-time)\|null | 否 | 最后修改时间（只读） |

翻译与 AI 小闪共用 AI 的日成本统计与告警阈值（PRD REQ-038）：读 §3.24、§2.15，不在此对象重复配置。

### 2.19 PostSummary / PostDetail

Summary（列表行；覆盖 PRD REQ-ADM-024 列：标题、作者、分类、发布时间、机审分数、审核状态）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `postId` | string | 是 | post.id |
| `author` | UserBrief | 是 | 作者（§2.3；PRD 的「作者」） |
| `title` | string | 是 | 标题，≤200（TDD §4.5） |
| `categoryCode` | string | 是 | 分类 code（VARCHAR(32)） |
| `reviewStatus` | string | 是 | 审核状态，§2.2 的 review.status 七值（TDD §4.13） |
| `status` | string | 是 | 内容状态 content.status：draft/published/offline（TDD §4.13） |
| `isFeatured` | boolean | 是 | 是否加精（is_featured） |
| `machineScore` | number\|null | 否 | 机审分数，DECIMAL(5,2)（TDD §4.5） |
| `publishedAt` | string(date-time)\|null | 否 | 发布时间 |
| `createdAt` | string(date-time) | 是 | 创建时间 |
| `cityCode` | string\|null | 否 | 城市 code（VARCHAR(20)） |
| `likeCount` | integer | 是 | 点赞数 |
| `commentCount` | integer | 是 | 评论数 |
| `browseCount` | integer | 是 | 浏览数 |

Detail = Summary 全部字段 +

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `content` | string | 是 | 图文全文（post.content，MEDIUMTEXT） |
| `images` | MediaFileRef[] | 是 | 图片（images_json；§2.4） |
| `topicIds` | string[] | 是 | 话题 ID（topic_ids） |
| `topics` | object[] | 否 | 话题摘要 `{topicId, name}`（设计建议：join topic） |
| `mentionUserIds` | string[] | 是 | @ 用户 ID（mention_user_ids） |
| `location` | object\|null | 否 | location_json 原样（位置；PRD 024 详情展示位置） |
| `machineResult` | object\|null | 否 | machine_result_json（机审原始结果） |
| `reviewLogs` | PostReviewLog[] | 是 | 审核日志（§2.20；按 createdAt desc） |
| `comments` | CommentSummary[] | 否 | 评论预览（设计建议：最多 50 条，全量走 §3.34 的 postId 筛选） |

### 2.20 PostReviewLog（审核日志，post_review_log）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `logId` | string | 是 | post_review_log.id |
| `contentType` | string | 是 | post、comment、discussion（设计建议枚举） |
| `contentId` | string | 是 | 被审核对象 ID |
| `stage` | string | 是 | 阶段（VARCHAR(16)原值；建议 machine/manual/appeal，设计建议） |
| `action` | string | 是 | 动作（VARCHAR(16)原值；建议 pass/take_down/restore，设计建议） |
| `reasonCode` | string\|null | 否 | 原因模板 code，≤32（VARCHAR(32)） |
| `remark` | string\|null | 否 | 备注，≤255 |
| `operatorId` | string\|null | 否 | 操作人 ID；系统动作为 null |
| `operatorName` | string\|null | 否 | 操作人展示名（设计建议） |
| `createdAt` | string(date-time) | 是 | 发生时间 |

### 2.21 CommentSummary（评论审核列表行）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `commentId` | string | 是 | comment.id |
| `postId` | string | 是 | 所属帖子 ID |
| `postTitle` | string\|null | 否 | 所属帖子标题（设计建议：join post） |
| `author` | UserBrief | 是 | 作者（§2.3） |
| `parentId` | string\|null | 否 | 父评论 ID |
| `replyToUserId` | string\|null | 否 | 回复的用户 ID |
| `content` | string | 是 | 评论内容（TEXT） |
| `images` | MediaFileRef[] | 是 | 图片（images_json） |
| `likeCount` | integer | 是 | 点赞数 |
| `reviewStatus` | string | 是 | §2.2 review.status 七值 |
| `status` | string | 是 | content.status |
| `createdAt` | string(date-time) | 是 | 创建时间 |

### 2.22 DiscussionSummary（院校讨论列表行）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `discussionId` | string | 是 | discussion.id |
| `universityId` | string | 是 | 所属院校 ID（PRD 025 的「所属院校」） |
| `universityName` | string\|null | 否 | 院校名称（设计建议：join） |
| `author` | UserBrief | 是 | 作者（§2.3） |
| `title` | string | 是 | 标题，≤200 |
| `content` | string | 是 | 内容（MEDIUMTEXT） |
| `categoryCode` | string | 是 | 分类 code；PRD 025 的四个分类：留学准备 / 相关专业 / 兴趣爱好 / 八卦吐槽（code 以字典为准） |
| `likeCount` | integer | 是 | 点赞数 |
| `commentCount` | integer | 是 | 评论数 |
| `reviewStatus` | string | 是 | §2.2 review.status 七值 |
| `status` | string | 是 | content.status |
| `createdAt` | string(date-time) | 是 | 创建时间 |

### 2.23 SensitiveWord（敏感词）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `wordId` | string | 是 | sensitive_word.id |
| `word` | string | 是 | 词；≤100、UNIQUE(word)（TDD §4.5） |
| `level` | string | 是 | block、review、replace（TDD §4.13） |
| `category` | string | 是 | 分类，VARCHAR(32)（TDD §4.5） |
| `status` | string | 是 | 启用状态，VARCHAR(16)；TDD 未给枚举，建议 enabled/disabled（设计建议） |
| `createdBy` | string\|null | 否 | 创建人 ID |
| `createdAt` | string(date-time) | 是 | 创建时间 |
| `updatedAt` | string(date-time) | 是 | 更新时间 |

### 2.24 ReportSummary / ReportDetail（举报单）

Summary（列表行；覆盖 PRD REQ-ADM-027 字段）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `reportId` | string | 是 | report.id |
| `targetType` | string | 是 | post、comment、discussion、user、teacher_profile（PRD 027 对象类型；code 设计建议） |
| `targetId` | string | 是 | 被举报对象 ID |
| `targetSummary` | string\|null | 否 | 对象摘要（PRD 027 的「对象摘要」；TDD 无该列，设计建议为 join 摘要） |
| `reporter` | UserBrief | 是 | 举报人（§2.3） |
| `reasonCode` | string | 是 | 举报理由 code，VARCHAR(32) |
| `description` | string\|null | 否 | 举报说明，≤500（report.description） |
| `status` | string | 是 | pending、valid、invalid（TDD §4.13） |
| `createdAt` | string(date-time) | 是 | 提交时间 |
| `handlerId` | string\|null | 否 | 处理人 ID |
| `handlerName` | string\|null | 否 | 处理人展示名（设计建议） |
| `handledAt` | string(date-time)\|null | 否 | 处理时间 |

Detail = Summary 全部字段 +

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `evidenceFiles` | MediaFileRef[] | 是 | 证据截图（evidence_files；只给签名预览 URL + 水印，§2.4） |
| `handleRemark` | string\|null | 否 | 处理备注，≤255（handle_remark） |
| `targetDetail` | object\|null | 否 | 被举报对象详情摘要（设计建议：按 targetType 取标题/摘要/作者/状态） |

### 2.25 AppealSummary（申诉单）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `appealId` | string | 是 | appeal.id |
| `contentType` | string | 是 | post、comment、discussion（设计建议枚举） |
| `contentId` | string | 是 | 被申诉内容 ID |
| `contentSummary` | string\|null | 否 | 内容摘要（PRD 028 的「内容」；设计建议） |
| `appellant` | UserBrief | 是 | 申诉人（§2.3） |
| `reason` | string | 是 | 申诉说明，≤500（appeal.reason） |
| `takedownReason` | string\|null | 否 | 下架原因（PRD 028；设计建议：取最近一条 post_review_log.reason_code/remark） |
| `status` | string | 是 | pending、approved、rejected（TDD §4.13） |
| `reviewerId` | string\|null | 否 | 复核人 ID |
| `reviewerName` | string\|null | 否 | 复核人展示名（设计建议） |
| `reviewRemark` | string\|null | 否 | 复核备注，≤255（review_remark） |
| `reviewedAt` | string(date-time)\|null | 否 | 复核时间 |
| `createdAt` | string(date-time) | 是 | 申诉提交时间 |

### 2.26 CityConfig（城市分发配置）

PRD REQ-ADM-030：城市列表（启用、热门城市排序）+ 是否按城市优先排序；城市只影响圈子分发，不影响院校与名师推荐（BDD SC-065）。TDD §4.5 没有城市配置表，本对象为设计建议。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `cityFirstSort` | boolean | 是 | 发现流是否按城市优先排序（PRD REQ-ADM-030） |
| `cities` | CityItem[] | 是 | 城市列表，整表覆盖保存 |
| `cities[].cityCode` | string | 是 | 城市 code，≤20（对齐 post.city_code；设计建议） |
| `cities[].name` | string | 是 | 城市名，≤50（设计建议） |
| `cities[].enabled` | boolean | 是 | 是否启用（PRD REQ-ADM-030） |
| `cities[].isHot` | boolean | 是 | 是否热门城市（设计建议字段名） |
| `cities[].hotSort` | integer | 是 | 热门城市排序，越小越前（PRD REQ-ADM-030；设计建议） |
| `updatedBy` | string\|null | 否 | 最后修改人（只读，设计建议） |
| `updatedAt` | string(date-time)\|null | 否 | 最后修改时间（只读，设计建议） |

## 3. 逐 operation 字段

> 本批 49 个 operation，按分配顺序编号 3.1–3.49。每个 operation 的「必填」均针对请求参数（未特别说明=请求）/ 响应字段（响应必有）。列表行的响应表见 §2 对应 Summary；详细字段仍在 §2 有完整类型/必填/说明。

### 3.1 API-RATE-RULE-VERSION-LIST — GET /shlx/rate-rules/versions（exam:rule:view，需登录）

**查询参数**（分页/排序沿用 §2.1 PageQuery；筛选字段为**设计建议**，均按 TDD §4.6 `rate_rule_version` 的列设计）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `status` | string | 否 | draft、regression、published、archived（TDD §4.13） |
| `keyword` | string | 否 | 版本号模糊搜索，≤20（设计建议；对应 version_no VARCHAR(20)） |
| `createdBy` | string | 否 | 创建人 ID（设计建议） |
| `dateFrom` | string(date-time) | 否 | createdAt 起（含）（设计建议） |
| `dateTo` | string(date-time) | 否 | createdAt 止（含）（设计建议） |

**请求体**：无。**sortBy 建议**：createdAt（默认 desc）、publishedAt、versionNo。
**响应**：TableDataInfo，`rows[]` 元素 = RateRuleVersionSummary（§2.8）；`total` 为筛选后总数。

### 3.2 API-RATE-RULE-VERSION-CREATE — POST /shlx/rate-rules/versions（exam:rule:edit，需登录）

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `versionNo` | string | 是 | 版本号，1–20；UNIQUE(version_no)（TDD §4.6）；重复返回 40903（必填性为设计建议） |
| `note` | string | 否 | 备注，≤255（TDD §4.6 note） |
| `config` | RateRuleConfig | 否 | 初始配置（§2.6）；不传的初始化规则待确认（设计建议：空草稿或复制最近已发布版本） |
| `copyFromVersionId` | string | 否 | 复制指定历史版本的 config 为草稿初值（设计建议）；与 config 二选一 |

**响应 data**：RateRuleVersionDetail（§2.8，status 必为 draft；新 versionId 由服务端生成）。

### 3.3 API-RATE-RULE-VERSION-GET — GET /shlx/rate-rules/versions/{id}（exam:rule:view，需登录）

**查询参数**：无。**路径参数**：`id`（string，必填，规则版本 ID）。**请求体**：无。
**响应 data**：RateRuleVersionDetail（§2.8，含 RateRuleConfig §2.6 与 latestRegression §2.9）。

### 3.4 API-RATE-RULE-VERSION-UPDATE — PUT /shlx/rate-rules/versions/{id}（exam:rule:edit，需登录）

**路径参数**：`id`（string，必填）。**请求体**（仅 draft 可保存，非 draft 返回 40901）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `config` | RateRuleConfig | 否 | 整体覆盖保存（§2.6）；与 note 至少传一项（设计建议） |
| `note` | string | 否 | 备注，≤255 |
| `expectedStatus` | string | 否 | 期望当前状态，传 draft；不符返回 40901（设计建议的乐观校验） |

**响应 data**：RateRuleVersionDetail（§2.8）。所有 config 分数段须连续覆盖 0 到满分，否则 40002（TDD §4.12）。

### 3.5 API-RATE-RULE-VERSION-SIMULATE — POST /shlx/rate-rules/versions/{id}/simulate（exam:rule:edit，需登录）

**路径参数**：`id`（string，必填，被模拟的规则版本）。**请求体**（模拟器输入院校与四项成绩；不落库，不写 rate_test_record —— PRD REQ-ADM-033 / BDD SC-022）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `universityId` | string | 是 | 院校 ID（模拟输入） |
| `projectStage` | string | 是 | 申请项目：bachelor、master、phd（PRD REQ-ADM-031；枚举为设计建议） |
| `academicType` | string | 是 | 学术成绩类型（如 gaokao_750、avg_100、gpa_4）；取该版本 `fields.<stage>.academic` |
| `academicScore` | number | 是 | 学术成绩，0–该类型满分 |
| `languageType` | string | 是 | toefl、ielts、none |
| `languageScore` | number\|null | 否 | 语言成绩；languageType≠none 时必填（设计建议） |
| `budgetCode` | string | 是 | 预算区间 code（TDD §4.12；取该版本 fields.<stage>.budget） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `ruleVersionId` | string | 是 | 使用的规则版本 ID（回显） |
| `ruleVersionNo` | string | 是 | 版本号（回显，设计建议） |
| `academicGrade` | string | 是 | 学历档 B1–B5 |
| `languageLevel` | string | 是 | 语言档 L1–L10 |
| `matchCategory` | string | 是 | 匹配档位 reach、target、safety（PRD REQ-ADM-033） |
| `reportPreview` | object | 是 | 报告预览：`{result, advice, disclaimer}`（取自 templates，§2.6） |

### 3.6 API-RATE-RULE-VERSION-REGRESSION — POST /shlx/rate-rules/versions/{id}/regression（exam:rule:edit，需登录）

**路径参数**：`id`（string，必填）。**请求体**（可省略）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `note` | string | 否 | 本次回归备注，≤255（设计建议；无其他触发参数，用例集为系统内置基准样例） |

用例集不少于 20 条、全部通过才可发布（PRD REQ-ADM-033）；触发后版本进入 regression 状态（TDD §4.13）。
**响应 data**：RegressionRun（§2.9，设计建议；TDD 无回归执行表，需 CR——见 §4）。

### 3.7 API-RATE-RULE-VERSION-PUBLISH — POST /shlx/rate-rules/versions/{id}/publish（exam:rule:publish，需登录）

**路径参数**：`id`（string，必填）。**请求体**（可省略）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `note` | string | 否 | 发布说明，≤255（设计建议） |

前置：最新回归全部通过且状态为 regression，否则 40901（TDD §5.4 / BDD SC-020）；状态不做 published 的保持不变。
**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `versionId` | string | 是 | 版本 ID |
| `versionNo` | string | 是 | 版本号 |
| `status` | string | 是 | 固定 published（TDD §4.13） |
| `publishedBy` | string | 是 | 发布操作人 ID（PRD REQ-ADM-033：发布记录操作人） |
| `publishedAt` | string(date-time) | 是 | 发布时间 |
| `archivedVersionId` | string\|null | 否 | 被归档的原 published 版本 ID（设计建议） |

### 3.8 API-RATE-RULE-VERSION-ROLLBACK — POST /shlx/rate-rules/versions/{id}/rollback（exam:rule:publish，需登录）

**路径参数**：`id`（string，必填，被回滚的历史版本）。**请求体**：基于历史版本生成新版本（PRD REQ-ADM-033），不是原地改状态。

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `reason` | string | 是 | 回滚原因，≤255（必填为设计建议；审计要求建议采信） |
| `note` | string | 否 | 新版本备注，≤255（设计建议） |
| `versionNo` | string | 否 | 新版本号；不传由服务端生成（设计建议） |

**响应 data**：RateRuleVersionDetail（§2.8；status=draft，新 versionId/versionNo 由服务端生成），并附 `rollbackFromVersionId`（string，必填，源历史版本 ID，设计建议）。新版本仍需回归后再发布。

### 3.9 API-RATE-RULE-BASE-CONFIG-GET — GET /shlx/rate-rules/base-config（exam:rule:view，需登录）

**查询参数**：无。**请求体**：无。
**响应 data**：RateRuleBaseConfig（§2.7）。约束（PRD REQ-ADM-031 / BDD SC-066）：四字段固定，只可调成绩类型、满分、预算区间；不得新增或删除表单字段。

### 3.10 API-RATE-RULE-BASE-CONFIG-UPDATE — PUT /shlx/rate-rules/base-config（exam:rule:edit，需登录）

**查询参数**：无。**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `applicationStages` | RateRuleBaseStage[] | 是 | 整体覆盖；结构见 §2.7（key/label/academicFields/languageFields/budgetRanges） |
| `disclaimer` | string | 否 | 表单免责声明（设计建议） |

`updatedBy`、`updatedAt` 只读，响应返回不接收。必须保留固定四字段，不允许增删（PRD REQ-031）；成绩满分 ≤ 对应成绩类型满分，否则 40002。
**响应 data**：RateRuleBaseConfig（§2.7，更新后）。

### 3.11 API-RATE-TEST-RECORD-LIST — GET /shlx/rate-tests/records（exam:record:view，需登录）

**查询参数**（分页/排序沿用 §2.1 PageQuery）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `ruleVersionId` | string | 否 | 规则版本 ID（PRD REQ-ADM-034：按版本筛选） |
| `universityId` | string | 否 | 院校 ID（PRD REQ-ADM-034：按院校） |
| `dateFrom` | string(date-time) | 否 | 测试时间起（createdAt，含）（PRD REQ-ADM-034：按时间） |
| `dateTo` | string(date-time) | 否 | 测试时间止（createdAt，含） |
| `userId` | string | 否 | 用户 ID（设计建议） |
| `projectStage` | string | 否 | 申请项目（设计建议） |
| `matchCategory` | string | 否 | 匹配档位（设计建议） |
| `academicGrade` | string | 否 | 学历档 B1–B5（设计建议） |
| `languageLevel` | string | 否 | 语言档 L1–L10（设计建议） |

**请求体**：无。**sortBy 建议**：createdAt（默认 desc）。
**响应**：TableDataInfo，`rows[]` 元素 = RateTestRecordSummary（§2.11）；`total` 为筛选后总数。

### 3.12 API-RATE-TEST-RECORD-GET — GET /shlx/rate-tests/records/{id}（exam:record:view，需登录）

**查询参数**：无。**路径参数**：`id`（string，必填，rate_test_record.id）。**请求体**：无。
**响应 data**：RateTestRecordDetail（§2.11：Summary + `report` RateTestReport §2.10）。只读（BDD SC-067），不修改记录。

### 3.13 API-OTHER-TEST-LIST — GET /shlx/other-tests（exam:other:view，需登录）

**查询参数**（分页/排序沿用 §2.1 PageQuery）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | name/code 模糊搜索（设计建议） |
| `status` | string | 否 | 建议 draft/published/offline（§2.12，设计建议枚举） |
| `dateFrom` | string(date-time) | 否 | 创建时间起（设计建议） |
| `dateTo` | string(date-time) | 否 | 创建时间止（设计建议） |

**请求体**：无。**sortBy 建议**：sort（默认 asc）、updatedAt（设计建议）。
**响应**：TableDataInfo，`rows[]` 元素 = OtherTest（§2.12）。

### 3.14 API-OTHER-TEST-CREATE — POST /shlx/other-tests（exam:other:edit，需登录）

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `code` | string | 是 | 编码，1–32；UNIQUE(code)（TDD §4.6）；重复 40903（必填性为设计建议） |
| `name` | string | 是 | 名称，1–100（TDD §4.6） |
| `description` | string | 否 | 描述，≤255（TDD §4.6） |
| `sort` | integer | 否 | 排序，默认 0（设计建议） |

初始 `status` = draft（设计建议，默认值不入参）；发布走 §3.21。
**响应 data**：OtherTest（§2.12）。

### 3.15 API-OTHER-TEST-GET — GET /shlx/other-tests/{id}（exam:other:view，需登录）

**查询参数**：无。**路径参数**：`id`（string，必填）。**请求体**：无。
**响应 data**：OtherTest（§2.12）。

### 3.16 API-OTHER-TEST-UPDATE — PUT /shlx/other-tests/{id}（exam:other:edit，需登录）

**路径参数**：`id`（string，必填）。**请求体**（code 创建后不可改，设计建议）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `name` | string | 是 | 名称，1–100 |
| `description` | string | 否 | 描述，≤255 |
| `sort` | integer | 否 | 排序 |

**响应 data**：OtherTest（§2.12）。

### 3.17 API-OTHER-TEST-QUESTION-GET — GET /shlx/other-tests/{id}/questions（exam:other:edit，需登录）

**查询参数**：无。**路径参数**：`id`（string，必填，其他测试 ID）。**请求体**：无。
**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `testId` | string | 是 | 其他测试 ID |
| `questions` | OtherTestQuestion[] | 是 | 题目（§2.13；按 seq 升序） |

### 3.18 API-OTHER-TEST-QUESTION-UPDATE — PUT /shlx/other-tests/{id}/questions（exam:other:edit，需登录）

**路径参数**：`id`（string，必填）。**请求体**（覆盖保存；TDD §5.2「题目与结果区间覆盖保存」）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `questions` | object[] | 是 | 全量覆盖；元素字段见下表 |
| `expectedUpdatedAt` | string(date-time) | 否 | 乐观并发校验，不符 40902（设计建议） |

`questions[]` 元素：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `questionId` | string\|null | 否 | 已存在题目 ID；新增传 null（设计建议） |
| `seq` | integer | 是 | 顺序 |
| `title` | string | 是 | 题干，≤500 |
| `options` | object[] | 是 | 至少 1 项；元素 `{optionId: string\|null, label: string, score: number}`（score 为 PRD 035 的选项分值；命名设计建议） |

**响应 data**：同 §3.17 GET（testId + questions，OtherTestQuestion[]）。

### 3.19 API-OTHER-TEST-BAND-GET — GET /shlx/other-tests/{id}/bands（exam:other:edit，需登录）

**查询参数**：无。**路径参数**：`id`（string，必填）。**请求体**：无。
**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `testId` | string | 是 | 其他测试 ID |
| `bands` | OtherTestBand[] | 是 | 结果区间（§2.14；按 sort 升序） |

### 3.20 API-OTHER-TEST-BAND-UPDATE — PUT /shlx/other-tests/{id}/bands（exam:other:edit，需登录）

**路径参数**：`id`（string，必填）。**请求体**（覆盖保存）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `bands` | object[] | 是 | 全量覆盖；元素为 OtherTestBand 输入字段：bandId（string\|null，否）、minScore（number，是）、maxScore（number，是）、resultTitle（string，是，≤100）、resultText（string，是）、advice（string，是）、sort（integer，否） |
| `expectedUpdatedAt` | string(date-time) | 否 | 乐观并发（设计建议） |

校验：分数区间须连续且无缺口（PRD REQ-ADM-035 / BDD SC-023）；不符返回 40002 并在 msg 提示缺口区间（结构化 `error.data.gaps` 为设计建议）。
**响应 data**：同 §3.19 GET（testId + bands）。

### 3.21 API-OTHER-TEST-PUBLISH — POST /shlx/other-tests/{id}/publish（exam:other:publish，需登录）

**路径参数**：`id`（string，必填）。**请求体**（可省略）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `note` | string | 否 | 发布备注，≤255（设计建议） |

发布前校验：题目/选项/结果区间已配置完整且分数区间连续无缺口；否则 40002（PRD REQ-ADM-035 / BDD SC-023）。
**响应 data**：OtherTest（§2.12，status=published；发布成功后返回）。

### 3.22 API-AI-CONFIG-GET — GET /shlx/ai/config（exam:ai:view，需登录）

**查询参数**：无。**请求体**：无。
**响应 data**：AiConfig（§2.15，聚合视图）。

### 3.23 API-AI-CONFIG-UPDATE — PUT /shlx/ai/config（exam:ai:edit，需登录）

**查询参数**：无。**请求体**（§2.15 的可写字段；字段名/类型/枚举同 §2.15，updatedBy/updatedAt 只读）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `enabled` | boolean | 是 | 总开关（PRD REQ-ADM-036；告警不自动停服，BDD SC-050） |
| `initialQuota` | integer | 是 | 初始额度，字符（PRD 默认 8000 字） |
| `quotaDeductScope` | string | 是 | input_output（输入与输出合计） |
| `quotaDeductTiming` | string | 是 | after_answer（回答完成后一次性扣减） |
| `quotaSources` | string[] | 是 | task、exchange（任务或兑换，不做付费） |
| `welcomeText` | string | 是 | 欢迎语 |
| `quickQuestions` | string[] | 是 | 快捷提问 |
| `guessQuestions` | string[] | 是 | 猜你想问 |
| `recommendedUniversityIds` | string[] | 是 | 推荐院校 ID 列表 |
| `disclaimer` | string | 是 | 免责声明 |
| `sensitiveWordPolicy` | string | 是 | refuse、rewrite（拒答或改写） |
| `modelParams` | object | 是 | `{model, temperature?, topP?, maxTokens?}`，子字段见 §2.15 |
| `dailyCostAlertThreshold` | number | 是 | 日成本告警阈值，CNY 元/日，两位小数 |
| `alertReceiverIds` | string[] | 是 | 告警接收人 sys_admin_user.id 列表 |

**响应 data**：AiConfig（§2.15，更新后）。

### 3.24 API-AI-USAGE-DAILY-GET — GET /shlx/ai/usage/daily（exam:ai:view，需登录）

**查询参数**（不分页；按 TDD §4.6 `ai_usage_daily` 的 `stat_date`/`scene`/`model` 列设计）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `dateFrom` | string(date) | 否 | 开始日期，含；默认近 7 天（设计建议） |
| `dateTo` | string(date) | 否 | 结束日期，含；默认当日（设计建议） |
| `scene` | string | 否 | 场景过滤（如 ai_chat、translation；设计建议） |
| `model` | string | 否 | 模型过滤（设计建议） |

**请求体**：无。翻译与 AI 共用本统计与告警阈值（PRD REQ-ADM-038）。

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `dateFrom` | string(date) | 是 | 实际开始日期 |
| `dateTo` | string(date) | 是 | 实际结束日期 |
| `items` | AiUsageDailyItem[] | 是 | 按 statDate、scene、model 分组明细（§2.16） |
| `totalRequestCount` | integer | 是 | 请求数合计（设计建议） |
| `totalInputChars` | integer | 是 | 输入字符合计（设计建议） |
| `totalOutputChars` | integer | 是 | 输出字符合计（设计建议） |
| `totalCostAmount` | number | 是 | 成本合计，CNY 元，两位小数（设计建议） |
| `currency` | string | 是 | 固定 CNY（设计建议） |
| `dailyCostAlertThreshold` | number | 是 | 共享的日成本告警阈值（§2.15） |
| `alertTriggered` | boolean | 是 | 区间内是否触发过成本告警（设计建议） |

### 3.25 API-AI-SESSION-LIST — GET /shlx/ai/sessions（exam:ai:view，需登录）

**查询参数**（分页/排序沿用 §2.1 PageQuery；至少支持 PRD REQ-ADM-037 的按用户与时间）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId` | string | 否 | 用户 ID（PRD REQ-ADM-037） |
| `dateFrom` | string(date-time) | 否 | 更新时间起（设计建议） |
| `dateTo` | string(date-time) | 否 | 更新时间止（设计建议） |
| `keyword` | string | 否 | 会话标题模糊（设计建议） |
| `sensitiveHitOnly` | boolean | 否 | 仅看有敏感词命中的会话（设计建议） |

**请求体**：无。**sortBy 建议**：updatedAt（默认 desc）、createdAt。
**响应**：TableDataInfo，`rows[]` 元素 = AiSessionSummary（§2.17）。

### 3.26 API-AI-SESSION-GET — GET /shlx/ai/sessions/{id}（exam:ai:view，需登录）

**查询参数**：无。**路径参数**：`id`（string，必填）。**请求体**：无。
**响应 data**：§2.17 AiSessionSummary 全部字段 +

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `messages` | AiMessage[] | 是 | 脱敏对话内容（§2.17，只返回 contentMasked） |

审计要求：不得返回原文；打开详情写 `slx_sensitive_access_log`（BDD SC-024、TDD §3.3）。只读。

### 3.27 API-TRANSLATION-CONFIG-GET — GET /shlx/translation/config（exam:translation:view，需登录）

**查询参数**：无。**请求体**：无。
**响应 data**：TranslationConfig（§2.18）；`provider` 只读且 `apiKeyMasked` 不得为明文（BDD SC-068）。

### 3.28 API-TRANSLATION-CONFIG-UPDATE — PUT /shlx/translation/config（exam:translation:edit，需登录）

**查询参数**：无。**请求体**（provider 只读，不可写）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `enabled` | boolean | 是 | 翻译开关（PRD REQ-ADM-038） |
| `languages` | object[] | 是 | 语种列表（首期保证中英互译）；元素 `{code, label, enabled}`，字段见 §2.18 |
| `historyRetentionDays` | integer | 是 | 历史保留天数；PRD REQ-ADM-038 为 30 天 |

**响应 data**：TranslationConfig（§2.18，更新后）。与 AI 小闪共用每日成本统计与告警阈值（PRD REQ-ADM-038）。

### 3.29 API-POST-LIST — GET /shlx/posts（ugc:post:view，需登录）

**查询参数**（分页/排序沿用 §2.1 PageQuery；PRD REQ-ADM-024 的审核队列按来源分为机审疑似、用户举报、人工抽检）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `reviewStatus` | string | 否 | §2.2 review.status 七值之一（TDD §4.13） |
| `categoryCode` | string | 否 | 分类 code（设计建议） |
| `authorId` | string | 否 | 作者 ID（设计建议） |
| `keyword` | string | 否 | 标题/正文模糊搜索（设计建议） |
| `queueSource` | string | 否 | machine_suspected、user_report、manual_sample（PRD 024 的来源队列；TDD §4.5 无对应列，队列推导方式为设计建议） |
| `isFeatured` | boolean | 否 | 是否加精（设计建议） |
| `cityCode` | string | 否 | 城市 code（设计建议） |
| `dateFrom` | string(date-time) | 否 | createdAt 起（设计建议） |
| `dateTo` | string(date-time) | 否 | createdAt 止（设计建议） |

**请求体**：无。**sortBy 建议**：createdAt（默认 desc）、machineScore、publishedAt。
**响应**：TableDataInfo，`rows[]` 元素 = PostSummary（§2.19）。

### 3.30 API-POST-GET — GET /shlx/posts/{id}（ugc:post:view，需登录）

**查询参数**：无。**路径参数**：`id`（string，必填）。**请求体**：无。
**响应 data**：PostDetail（§2.19：Summary + 全文、图片、话题、位置、机审、审核日志、评论预览）。

### 3.31 API-POST-MODERATE — POST /shlx/posts/{id}/moderate（ugc:post:moderate，需登录）

**路径参数**：`id`（string，必填）。**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `action` | string | 是 | pass、take_down、restore（TDD 未定义动作枚举，设计建议；结果落到 §2.2 reviewStatus） |
| `reasonCode` | string | 否 | 原因模板 code；下架时必填（PRD REQ-ADM-024），≤32（post_review_log.reason_code） |
| `remark` | string | 否 | 说明，≤255（post_review_log.remark） |
| `expectedReviewStatus` | string | 否 | 并发校验的当前审核状态；不符 40901/40902（设计建议） |

动作语义：pass → passed、take_down → taken_down 且 status=offline、restore → restored（设计建议映射）；下架写 post_review_log 并通知作者（BDD SC-016）。
**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `postId` | string | 是 | 帖子 ID |
| `status` | string | 是 | 内容状态（§2.2） |
| `reviewStatus` | string | 是 | 审核状态（§2.2） |
| `reviewLogId` | string | 是 | 新增审核日志 ID（设计建议） |
| `operatedAt` | string(date-time) | 是 | 操作时间（设计建议） |

### 3.32 API-POST-BATCH-MODERATE — POST /shlx/posts/batch-moderate（ugc:post:moderate，需登录）

**请求体**（批量操作单次 ≤100 条，PRD REQ-ADM-024）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `postIds` | string[] | 是 | 帖子 ID 列表，1–100 条且不重复（设计建议字段名） |
| `action` | string | 是 | pass、take_down、restore（同 §3.31） |
| `reasonCode` | string | 否 | 下架时必填，≤32 |
| `remark` | string | 否 | 说明，≤255 |

**响应 data**（逐条结果；部分失败仍按 200 返回逐条结果，设计建议）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `total` | integer | 是 | 提交条数 |
| `succeeded` | integer | 是 | 成功条数 |
| `failed` | integer | 是 | 失败条数 |
| `results` | object[] | 是 | 元素 `{postId, success, reviewStatus\|null, reviewLogId\|null, errorCode\|null, message\|null}` |

### 3.33 API-POST-FEATURE — POST /shlx/posts/{id}/feature（ugc:post:feature，需登录）

**路径参数**：`id`（string，必填）。**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `isFeatured` | boolean | 是 | true=加精（is_featured=1），false=取消（BDD SC-064） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `postId` | string | 是 | 帖子 ID |
| `isFeatured` | boolean | 是 | 更新后的 is_featured |
| `updatedAt` | string(date-time) | 是 | 更新时间 |

### 3.34 API-COMMENT-LIST — GET /shlx/comments（ugc:comment:moderate，需登录）

**查询参数**（分页/排序沿用 §2.1 PageQuery；PRD REQ-ADM-025「评论按帖子查看」）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `postId` | string | 否 | 所属帖子 ID（PRD REQ-ADM-025） |
| `authorId` | string | 否 | 作者 ID（设计建议） |
| `reviewStatus` | string | 否 | §2.2 review.status 七值（设计建议） |
| `keyword` | string | 否 | 评论内容模糊搜索（设计建议） |
| `dateFrom` | string(date-time) | 否 | createdAt 起（设计建议） |
| `dateTo` | string(date-time) | 否 | createdAt 止（设计建议） |

**请求体**：无。**sortBy 建议**：createdAt（默认 desc）。
**响应**：TableDataInfo，`rows[]` 元素 = CommentSummary（§2.21）。

### 3.35 API-COMMENT-MODERATE — POST /shlx/comments/{id}/moderate（ugc:comment:moderate，需登录）

**路径参数**：`id`（string，必填）。**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `action` | string | 是 | pass、take_down、restore（设计建议） |
| `reasonCode` | string | 否 | 下架时必填（PRD 024 同帖规则），≤32 |
| `remark` | string | 否 | 说明，≤255 |
| `expectedReviewStatus` | string | 否 | 并发校验（设计建议） |

**响应 data**：`{commentId, status, reviewStatus, reviewLogId, operatedAt}`（同 §3.31 结构）。写 post_review_log（content_type=comment；BDD SC-063）。
注：PRD REQ-ADM-025 要求评论可「批量处置」，但 TDD §5.2 / API-001 无评论批量 operation（§4 遗留）。

### 3.36 API-DISCUSSION-LIST — GET /shlx/discussions（ugc:discussion:moderate，需登录）

**查询参数**（分页/排序沿用 §2.1 PageQuery；PRD REQ-ADM-025 的「所属院校、分类、作者、内容、状态」）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `universityId` | string | 否 | 所属院校（PRD REQ-ADM-025） |
| `categoryCode` | string | 否 | 分类（PRD 四个分类；code 以字典为准） |
| `authorId` | string | 否 | 作者 ID（设计建议） |
| `reviewStatus` | string | 否 | §2.2 review.status 七值（设计建议） |
| `keyword` | string | 否 | 标题/内容模糊（设计建议） |
| `dateFrom` | string(date-time) | 否 | createdAt 起（设计建议） |
| `dateTo` | string(date-time) | 否 | createdAt 止（设计建议） |

**请求体**：无。**sortBy 建议**：createdAt（默认 desc）。
**响应**：TableDataInfo，`rows[]` 元素 = DiscussionSummary（§2.22）。

### 3.37 API-DISCUSSION-MODERATE — POST /shlx/discussions/{id}/moderate（ugc:discussion:moderate，需登录）

**路径参数**：`id`（string，必填）。**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `action` | string | 是 | pass、take_down、restore（设计建议） |
| `reasonCode` | string | 否 | 下架时必填，≤32 |
| `remark` | string | 否 | 说明，≤255 |
| `expectedReviewStatus` | string | 否 | 并发校验（设计建议） |

**响应 data**：`{discussionId, status, reviewStatus, reviewLogId, operatedAt}`（同 §3.31 结构）。

### 3.38 API-SENSITIVE-WORD-LIST — GET /shlx/sensitive-words（ugc:sensitive:view，需登录）

**查询参数**（分页/排序沿用 §2.1 PageQuery）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `keyword` | string | 否 | 词模糊搜索（设计建议） |
| `level` | string | 否 | block、review、replace（TDD §4.13） |
| `category` | string | 否 | 分类（设计建议） |
| `status` | string | 否 | 启用状态（建议 enabled/disabled，设计建议） |
| `dateFrom` | string(date-time) | 否 | createdAt 起（设计建议） |
| `dateTo` | string(date-time) | 否 | createdAt 止（设计建议） |

**请求体**：无。**sortBy 建议**：createdAt（默认 desc）、updatedAt。
**响应**：TableDataInfo，`rows[]` 元素 = SensitiveWord（§2.23）。

### 3.39 API-SENSITIVE-WORD-CREATE — POST /shlx/sensitive-words（ugc:sensitive:edit，需登录）

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `word` | string | 是 | 敏感词，1–100；UNIQUE(word)（TDD §4.5）；重复 40903 |
| `level` | string | 是 | block、review、replace（TDD §4.13） |
| `category` | string | 是 | 分类，≤32（TDD §4.5 category；必填为设计建议） |
| `status` | string | 否 | 启用状态，建议 enabled（默认）/disabled（设计建议） |

**响应 data**：SensitiveWord（§2.23）。变更 1 分钟内生效（PRD REQ-ADM-026）。

### 3.40 API-SENSITIVE-WORD-GET — GET /shlx/sensitive-words/{id}（ugc:sensitive:view，需登录）

**查询参数**：无。**路径参数**：`id`（string，必填）。**请求体**：无。
**响应 data**：SensitiveWord（§2.23）。

### 3.41 API-SENSITIVE-WORD-UPDATE — PUT /shlx/sensitive-words/{id}（ugc:sensitive:edit，需登录）

**路径参数**：`id`（string，必填）。**请求体**（至少传一项）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `word` | string | 否 | 修改词，≤100；需保持唯一 |
| `level` | string | 否 | block、review、replace |
| `category` | string | 否 | 分类，≤32 |
| `status` | string | 否 | 启用状态（设计建议枚举） |

**响应 data**：SensitiveWord（§2.23）。

### 3.42 API-SENSITIVE-WORD-DELETE — DELETE /shlx/sensitive-words/{id}（ugc:sensitive:edit，需登录）

**路径参数**：`id`（string，必填）。**查询参数**：无。**请求体**：无（API-001 的 DraftObject 占位不定义字段，按无 body 处理）。
**响应 data**：`{wordId: string, deleted: boolean}`（设计建议；TDD §4.5 无软删列，按物理删除语义）。

### 3.43 API-SENSITIVE-WORD-IMPORT — POST /shlx/sensitive-words/import（ugc:sensitive:edit，需登录）

**请求体**（PRD REQ-ADM-026「支持批量导入导出」；请求结构为设计建议）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `fileId` | string | 否 | 已上传 CSV/XLSX 的文件 ID；与 `items` 二选一（设计建议） |
| `items` | object[] | 否 | 批量行；与 `fileId` 二选一；元素 `{word, level, category, status}`（word ≤100；level block/review/replace；category ≤32；status 建议 enabled/disabled） |
| `duplicateStrategy` | string | 否 | skip、overwrite，默认 skip（设计建议） |
| `fileName` | string | 否 | 原文件名，≤200（设计建议） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `total` | integer | 是 | 总行数（设计建议） |
| `inserted` | integer | 是 | 新增数（设计建议） |
| `updated` | integer | 是 | 更新数（设计建议） |
| `skipped` | integer | 是 | 跳过数（设计建议） |
| `failed` | integer | 是 | 失败数（设计建议） |
| `errors` | object[] | 是 | `{rowNo, word, message}`（设计建议） |

变更 1 分钟内生效（PRD REQ-ADM-026）。

### 3.44 API-REPORT-LIST — GET /shlx/reports（ugc:report:view，需登录）

**查询参数**（分页/排序沿用 §2.1 PageQuery）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `status` | string | 否 | pending、valid、invalid（TDD §4.13） |
| `targetType` | string | 否 | post、comment、discussion、user、teacher_profile（PRD 027） |
| `targetId` | string | 否 | 被举报对象 ID（设计建议） |
| `reporterId` | string | 否 | 举报人 ID（设计建议） |
| `reasonCode` | string | 否 | 举报理由 code（设计建议） |
| `dateFrom` | string(date-time) | 否 | createdAt 起（设计建议） |
| `dateTo` | string(date-time) | 否 | createdAt 止（设计建议） |

**请求体**：无。**sortBy 建议**：createdAt（默认 desc）。
**响应**：TableDataInfo，`rows[]` 元素 = ReportSummary（§2.24）。

### 3.45 API-REPORT-GET — GET /shlx/reports/{id}（ugc:report:view，需登录）

**查询参数**：无。**路径参数**：`id`（string，必填）。**请求体**：无。
**响应 data**：ReportDetail（§2.24：Summary + 证据截图 MediaFileRef + handleRemark + targetDetail）。

### 3.46 API-REPORT-HANDLE — POST /shlx/reports/{id}/handle（ugc:report:handle，需登录）

**路径参数**：`id`（string，必填）。**请求体**（PRD REQ-ADM-027：成立/不成立，成立时联动下架并可选择处置）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `decision` | string | 是 | valid、invalid（PRD 027「成立 / 不成立」；TDD §4.13 report.status 对应） |
| `handleRemark` | string | 否 | 处理说明，≤255（report.handle_remark） |
| `linkTakedown` | boolean | 否 | 是否联动下架目标内容，默认 false（设计建议） |
| `penaltyType` | string | 否 | none、warning、mute、ban（PRD 027 的警告 / 禁言 / 封禁；取值设计建议） |
| `penaltyDays` | integer | 否 | 禁言/临时封禁天数（PRD 005：禁言 1/7/30 天；设计建议） |
| `penaltyPermanent` | boolean | 否 | 是否永久封禁（设计建议；仅 ban 时有效） |

**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `reportId` | string | 是 | 举报单 ID |
| `status` | string | 是 | valid 或 invalid |
| `handledAt` | string(date-time) | 是 | 处理时间 |
| `handlerId` | string | 是 | 处理人 ID |
| `linkedResult` | object\|null | 否 | 联动结果：`{targetType, targetId, targetStatus, penaltyType, penaltyDays, penaltyPermanent}`（设计建议，字段名同上） |

### 3.47 API-APPEAL-LIST — GET /shlx/appeals（ugc:appeal:view，需登录）

**查询参数**（分页/排序沿用 §2.1 PageQuery）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `status` | string | 否 | pending、approved、rejected（TDD §4.13） |
| `contentType` | string | 否 | post、comment、discussion（设计建议） |
| `appellantId` | string | 否 | 申诉人 ID（设计建议） |
| `dateFrom` | string(date-time) | 否 | createdAt 起（设计建议） |
| `dateTo` | string(date-time) | 否 | createdAt 止（设计建议） |
| `keyword` | string | 否 | 内容摘要模糊（设计建议） |

**请求体**：无。**sortBy 建议**：createdAt（默认 desc）。
**响应**：TableDataInfo，`rows[]` 元素 = AppealSummary（§2.25）。

### 3.48 API-APPEAL-REVIEW — POST /shlx/appeals/{id}/review（ugc:appeal:review，需登录）

**路径参数**：`id`（string，必填）。**请求体**（PRD REQ-ADM-028：复核二选一——恢复内容或维持下架）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `decision` | string | 是 | approve（恢复内容，appeal.status=approved）、reject（维持下架，rejected）（动作枚举为设计建议） |
| `reviewRemark` | string | 否 | 复核说明，≤255（appeal.review_remark） |

同一内容仅可申诉一次（UNIQUE(content_type, content_id)；TDD §4.5）；非 pending 再次复核返回 40901（设计建议）。
**响应 data**：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `appealId` | string | 是 | 申诉单 ID |
| `status` | string | 是 | approved 或 rejected |
| `reviewerId` | string | 是 | 复核人 ID |
| `reviewedAt` | string(date-time) | 是 | 复核时间 |
| `contentStatus` | string | 是 | 内容审核状态（§2.2；approve 后 restored，设计建议） |

### 3.49 API-CITY-CONFIG-UPDATE — PUT /shlx/ugc/city-config（ugc:city:edit，需登录）

**查询参数**：无。**请求体**（整表覆盖；CityConfig §2.26）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `cityFirstSort` | boolean | 是 | 是否按城市优先排序（PRD REQ-ADM-030） |
| `cities` | CityItem[] | 是 | 城市列表；元素 `{cityCode, name, enabled, isHot, hotSort}` 见 §2.26 |

**响应 data**：CityConfig（§2.26，含 updatedBy/updatedAt 只读）。城市只影响圈子分发，不影响院校与名师推荐（PRD REQ-ADM-030 / BDD SC-065）。

## 4. 实现约束 / 验收提示

- 本批 49 个 operation 在 API-001 的 `x-schema-status` 原为「待完善」；并入时改为「已完成」并引用本文件定义的字段（同 FIELDS-001 的做法）。**未改 API-001.yaml，未新增 operation**。
- 规则版本状态只允许按 TDD §4.13 流转：draft → regression → published → archived。只 draft 可改；未通过回归（含最新回归有失败样例）发布返回 40901（BDD SC-020），不得把状态改为 published；发布记录版本与操作人（PRD 033）；rollback 不是原地改历史版本，而是基于该历史版本生成新 draft 版本（PRD 033）。旧测试记录保留原 ruleVersionId（BDD SC-021）。
- 其他测试发布前必须校验题目/选项/结果区间完整、分数区间连续无缺口；缺口返回 40002 并提示缺口区间（BDD SC-023）。题目/区间是覆盖保存（TDD §5.2）。
- UGC：pass / take_down / restore 的动作枚举、reasonCode 必填条件为设计建议；下架必须写 `post_review_log` 并通知作者（BDD SC-016 / SC-063），下架后 reviewStatus=taken_down；举报成立联动下架与处罚（BDD SC-017）；申诉复核通过后恢复（BDD SC-018）；同一内容仅可申诉一次（TDD §4.5）。敏感词 level 语义：block=发布即失败、review=送审、replace=替换为星号（PRD 026）；变更 1 分钟内生效。
- AI 日成本告警不自动停服（BDD SC-050）；AI 会话详情必须脱敏并写敏感访问日志（BDD SC-024）；翻译供应商配置只读、密钥脱敏（BDD SC-068）；城市配置只影响圈子分发，不影响院校/名师推荐（BDD SC-065）。
- 模糊/筛选参数、请求动作枚举、请求里的必填与长度（若未括注原文依据）都是本批判定之**设计建议**；落地时由 CR 纳入并改 x-schema-status。枚举/必填/长度有 TDD §4 列依据的（如 100/200/255/500、UNIQUE 等）已在各表注明出处。

### 4.1 本批发现的问题 / 待 CR（未擅自当已冻结事实）

1. **回归执行无表**：TDD §4.6 只有 rate_rule_version / rate_test_record，没有回归用例或执行结果表；§3.6 的 RegressionRun（regressionId、status、failedSamples 等）全是设计建议。发布需要「最新回归全部通过」的持久证据，建议 CR 补表或明确由操作日志/缓存承载。
2. **base config 无表**：§3.9/3.10 的 RateRuleBaseConfig 在 TDD §4.6 没有表/字段；建议 CR 明确落 `sys_config` 或 `rate_rule_version.config_json` 等（本文件不选型）。
3. **翻译配置、城市配置无表**：TDD §4.6/§4.5 均无对应表或 JSON 结构（AI 只有 `ai_config` 键值表）；TranslationConfig / CityConfig 字段为设计建议。
4. **状态枚举缺失**：TDD §4.13 没有 `other_test.status`、`sensitive_word.status` 的枚举（本文件给的建议值是 draft/published/offline、enabled/disabled）；没有 `review.source`、`review.action`、`contentType` 的字典。
5. **生效时间**：PRD 032 要「生效时间」，TDD `rate_rule_version` 只有 `published_at`，无 `effective_at`；本文件以 publishedAt 为生效时间，未新增列。
6. **PRD 025 评论批量处置**：TDD §5.2 / API-001 只有 POST /comments/{id}/moderate，没有批量接口；本文件未新增 operation，建议 CR 补接口或确认逐条。
7. **PRD 026 敏感词导出**：TDD §5.2 / API-001 只有 import，无 export；本文件未新增 operation。
8. **匹配档位命名冲突**：TDD §4.12 示例 category 用 reach/target/safety；API-002-app 的 MatchTier 用 SPRINT/CORE/SAFETY（另有中文标签）。本批 admin 按 TDD §4.12 小写登记，需 CR 统一。
9. **config_json 命名**：TDD §4.12 的 config_json 示例为 snake_case（academic_grades、language_levels、admission_rate_min 等），TDD §5.1 要求字段小驼峰；本文件按小驼峰 API 化（§2.6），并入实现需认可转写映射。
10. **p hd 缺失**：TDD §4.12 的 fields 示例只有 bachelor/master；PRD 031 说硕士与博士并存。本文件把 phd 列为设计建议新增的 stage 键。
11. **ai_config 是键值表**：TDD §4.6 `ai_config(config_key, config_value JSON)` 未定义 config_key 拆分/各 JSON 结构；§2.15 为聚合视图（设计建议）。同样 `rate_rule_version.config_json` 的 schema 无正式 JSON Schema，§2.6 是从 §4.12 示例转写。
12. **时间列缺省（RF-12 已裁决）**：TDD §4.6 `other_test`/`other_test_question`/`other_test_result_band` 未逐表列 created_at/updated_at（§4.1 说所有表都有）；本批对这些列一律标设计建议。`rate_rule_version` 无 `updated_at` 物理列，RF-12 裁决：响应 `updatedAt` 以 `createdAt` 兜底展示（不新造列）；1.2.0 字段表按此口径输出。
13. **请求动作枚举**：TDD 只给存储状态值（§4.13），未给请求动作枚举；本文件 pass/take_down/restore、approve/reject、valid/invalid、warning/mute/ban 等均为设计建议。
14. **回滚版本号/回滚原因**：PRD 033 只说基于历史版本生成新版本；versionNo 生成规则、value 依据、reason 必填均为设计建议。

### 4.2 RF-12 1.2.0 采纳回写（2026-12-23）

- `rate_rule_regression_run`、`rate_rule_base_config`、`translation_config`、`city_config` 四张候选表（RF-ADDENDUM A-03）经 RF-12 裁决列入 **DATA-001 1.2.0 增补**；本 API 版本不新增对应 HTTP operation（RF-09/B-01 为 P1 候选，未在本批造接口），现有 `RegressionRun`/`RateRuleBaseConfig`/`TranslationConfig`/`CityConfig` 响应对象在物理表落地前保持「设计建议/派生」标注，不宣称持久化。
- `rate_rule_version.updatedAt` 按 RF-12 以 `createdAt` 兜底返回，不新增 `updated_at` 列（见 §4.1 第 12 条）。

> 本文件初版仅创建于 0.1.0；1.2.0 随 API-001 CR 授权修订（字段采纳与口径更正），修改记录见 frontmatter changelog。
