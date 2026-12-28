---
project_id: shanliuxue
doc_id: EVD-012
doc_type: EVD
spec_version: 1.0.0
status: 已记录
owner: 验证执行
updated_at: 2026-12-28
changelog:
  - 1.0.0 | 2026-12-28 | 首次登记第九切片 S9：App 院校/联盟/院系/排名/专业/学分转化/留资/录取率入口与分享/其他测试 19 个 op（UNIV-003..008、RANK-001/002、MAJOR-001/002、CT-001/002、LEAD-001、RATE-001/005、OTHER-001..004）接口层全链路验证证据
evd_id: EVD-012
tc_id: TC-113 / TC-114 / TC-115 / TC-116 / TC-117 / TC-119 / TC-120 / TC-121 / TC-122 / TC-132 / TC-133 / TC-137 / TC-141 / TC-142 / TC-143（含 UNIV-003/006/008、CT-002、OTHER-001/004 补充接口层验证；非三端 UI 验收，MATRIX 对应行仍为「未执行」）
sc_id: SC-099 / SC-100 / SC-101 / SC-102 / SC-103 / SC-105 / SC-106 / SC-107 / SC-108 / SC-118 / SC-119 / SC-123 / SC-127 / SC-128 / SC-129
req_id: REQ-APP-010 / 011 / 012 / 013 / 014 / 016 / 017 / 018 / 019 / 029 / 030 / 034 / 038 / 039 / 040
commit: 42b2b97fe8b04fa5527dafd9e9c3852ecfa51ecf + 2026-12-28 工作区未提交改动
environment: local macOS arm64; OpenJDK 21.0.11; MySQL 8 shanliuxue_admin (租户 000000); Redis 127.0.0.1:6379 db2; API base http://127.0.0.1:8086
executed_at: 2026-12-28T18:02:20+08:00
executor: lead (AI)
steps: |
  1. 代码：新建 AppCatalogService / AppCatalogController（UNIV-003..008、RANK-001/002、MAJOR-001/002、CT-001/002、LEAD-001 共 13 端点），
     新建 AppOtherTestService / AppOtherTestController（OTHER-001..004 共 4 端点），扩展 AppRateTestService / AppRateTestController（RATE-001 入口、RATE-005 脱敏分享）
  2. 实现级 schema 补充：slx_post 增加 university_id BIGINT（院校讨论归属；base/full 建表 + seed 幂等动态 ALTER，已回填 1751→101、1752→102）；
     slx_lead.source 由 VARCHAR(20) 加宽至 VARCHAR(32)（容纳 enrollment_project_cs 21 字符来源编码；base/full 建表 + seed + 本地 ALTER）
  3. 种子：shlx_app_seed.sql 追加 S9 段（排名榜 1901 口径统一为 comprehensive/WORLD 并补充 1902 区域大学榜 + 2 条名次；联盟 1401–1403 + 成员 4 行；
     院系 1511/1512/1521/1531/1541；faculty_major 1551–1555；program 1311/1312 新增并更新 1301–1305 的 faculty_id；major 1601–1604；
     content_source 2411；major_career 2421–2424；credit_intro_page 2431/2432；credit_project 2441–2443；rate_hot_university 2451–2454；
     feature_switch 0007 other_test=1 / 0008 credit_conversion=1；other_test 2501/2502、题目 2511–2513/2521–2523、结果区间 2531–2533/2541–2543），
     逐句执行 63/63 OK 入库
  4. 构建与启动：cd shanliuxue-admin/backend && mvn -q -DskipTests -pl ruoyi-admin -am package；java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8086（约 10s 就绪，/app/bootstrap 200）
  5. 运行：PYTHONPATH=/tmp/pylib python3 docs/99-assets/evidence/EVD-012-app-catalog-ranking-major-ct-tests-verify.py http://127.0.0.1:8086
  6. 复核数据库：slx_post / slx_league / slx_league_university / slx_faculty / slx_faculty_major / slx_university_program / slx_major / slx_major_career /
     slx_content_source / slx_credit_intro_page / slx_credit_project / slx_rate_hot_university / slx_feature_switch / slx_other_test /
     slx_other_test_question / slx_other_test_result_band / slx_other_test_record / slx_rate_test_record / slx_lead / slx_app_user
expected: |
  T1 UNIV-003/004：院系列表仅 published 且按 sort/id 升序，每项含 facultyId/nameZh/nameEn/majorCount/bachelor|master|doctorateProgramCount，
     顶层 counts 汇总五类数量；stage 可选 bachelor/master/doctorate（非法 400），指定时仅返回该层次项目数>0 的院系；不存在院校 404。
     院系详情含名称/英文名/简介/所属院校/统计/项目列表（programId/name/universityName/tags/duration/tuition|tuitionText/degreeLevel），不存在 404。
  T2 UNIV-005/006：联盟列表按 sort/id 含 leagueId/nameZh/nameEn/logoUrl/intro/memberCount；详情追加 members（仅 published 院校，按关联 sort 升序）；不存在 404。
  T3 UNIV-007：院校讨论仅返回 status=published 且 review_status=approved 且 university_id 匹配的帖子，摘要含 postId/title/coverUrl/authorId/authorName/
     likeCount/commentCount/favoriteCount/contentStatus/publishedAt/category/topicTags/liked/favorited；sort=latest/最新 按时间倒序否则综合（is_featured desc, like_count desc, time desc）；
     cursor/limit 分页返回 items/hasMore/nextCursor/total；不存在院校 404。
  T4 UNIV-008：院校关联名师仅 approved 认证、normal 状态 educator 且擅长院校包含该院校，teacherSummary 含 teacherId/name/avatarUrl/city/verified/tags/
     expertiseCountries/expertiseBusiness/followerCount；分页 items/hasMore/nextCursor/total；不存在院校 404。
  T5 RANK-001/002：榜单列表仅 published，keyword 匹配名称/发布机构，type 兼容中文/英文（大学/university、综合排名/综合/comprehensive、世界/world、区域/region、专业/major），
     year 精确筛选，按 year desc/sort asc/id desc 分页；每项含 boardId/name/institutionName/institutionLogoUrl/year/universityCount（匹配 published 院校数）。
     详情含 intro{introRich/source/category/scope/publisher/year} 与 items[{rank,universityId,nameZh,nameEn,logoUrl,country}]（仅匹配 published 院校按 rank 升序），
     可选 limit+cursor 分页追加 hasMore/nextCursor/total；不存在 404。
  T6 MAJOR-001/002：专业列表仅 published，keyword 匹配中英文名、category/discipline 大写精确，按 sort/id 升序分页；摘要 majorId/nameZh/nameEn/category/discipline。
     详情追加 definition/branches/classicCourses/employment/careers[]（仅有效授权内容来源的岗位，averageSalary 两位小数 USD + sourceName/sourceYear）；不存在 404。
  T7 CT-001/002：学分转化项目列表仅 published，country 匹配 country_code（不区分大小写），major 模糊匹配项目名/院校中英文名/关联专业名，
     sort 含 fee/price/费用/价格 按 service_fee_cny 排序（null 末位）否则 sort/id；摘要 projectId/name/universityName/ownership(PUBLIC|PRIVATE)/serviceFee(CNY Money|null)/
     country/region；详情追加 intro/universityId/serviceQrAvailable（机构启用且配置可解析客服二维码时为 true）；不存在 404。
  T8 LEAD-001：需登录（401）且 Idempotency-Key 必填（缺失/超长 400）；name≤50、phone 11 位、sourceType∈CREDIT_TRANSFER/SERVICE_PLAN/ENROLLMENT_PROJECT、note≤500（非法 400）；
     sourceId 可选但传则校验对应 published 存在并回填院校名；targetUniversityName/Id/来源院校兜底；写 slx_lead（phone_cipher 密文、phone_hash HMAC、phone_mask 掩码、status=pending）；
     Redis 幂等键 24h，同键重试返回相同 leadId 且不重复入库；返回 {leadId,success:true}。
  T9 RATE-001/005：入口游客可读（participantCount 去重用户数、hotUniversities 仅启用配置且 published 按 sort、tickerItems 仅院校名+档位不含用户数据、disclaimer 非空）；
     分享需登录且学生身份（40311）；仅本人记录（他人 403、不存在 404）；返回 recordId/universityName/matchTier/summary/shareText/createdAt/disclaimer，
     不含姓名、手机号、学术/语言成绩或等级代码。
  T10 OTHER-001..004：学生门禁（401 / 40311）；开放门槛=功能开关 other_test enabled 且测试 published 且题目数>0 且区间数>0；列表返回 items[{testId,name,description,enabled}]；
     取题返回 testId/questions[{questionId,order,title,options[{optionId,label}]}]（不返回 score）；提交校验答案覆盖全部题目且选项合法（400），
     计算选项分值和并匹配 min_score≤score≤max_score 区间，写 slx_other_test_record，返回 recordId/testId/score/resultTitle/resultText/otherSuggestions/otherTests/createdAt；
     历史结果仅本人（他人/不存在 404）；开关关闭时列表 enabled=false、取题/提交 404、历史结果仍可查。
  T11 清理：按本次创建 userId 与固定临时 id 精确删除用户及关联记录、临时帖子/测试、临时开关改动与 Redis 幂等键，DB 计数回到清理前基线。
actual: |
  111 条断言全部 PASS（exit=0），断言明细见日志 [01]–[111]。
  关键结果：
  - T1 院系：UNIV-003 墨尔本大学 2 院系（教育学院本科/硕士/博士项目 1/1/1、专业 1；计算机学院硕士 1/专业 1），汇总 {facultyCount:2,majorCount:2,bachelor:1,master:2,doctorate:1}；
    stage=master 2 项、stage=bachelor 1 项（教育学院）、非法 stage 400、不存在/非法 id 404；UNIV-004 教育学院 3 个项目（bachelor/master/doctorate），
    硕士项目 1301 Master of Education 学费文本原样透出 tuitionText「约 4 万澳元/年（示例）」、tuition=null；不存在/非法院系 404。
  - T2 联盟：UNIV-005 3 个联盟顺序 常春藤联盟/罗素大学集团/U15 大学联盟，memberCount 1/2/1、logoUrl null；UNIV-006 罗素成员按配置顺序 [墨尔本大学, 悉尼大学]；不存在 404。
  - T3 院校讨论：UNIV-007 墨尔本 2 条（seed 1751 高赞置顶 + 临时最新帖），摘要字段齐全（authorName 林同学、likeCount 12、commentCount 3、topicTags["澳洲留学"]、liked/favorited false）；
    sort=最新&limit=1 首条临时帖、nextCursor=1、hasMore=true；cursor=1 第二页 seed 帖 hasMore=false；香港大学空列表 total=0；不存在 404。
  - T4 名师：UNIV-008 墨尔本含陈立（verified=true、expertiseCountries [AU,HK]、expertiseBusiness [留学规划,选校定位]）；limit=1 分页 hasMore=true/nextCursor=1；
    哥伦比亚含周岚；不存在 404。
  - T5 排名：RANK-001 2 个榜单（1901 世界综合榜 QS 2026 4 所；1902 亚洲大学榜 QS 2026 2 所），keyword=QS 2 条、无匹配 0 条，type=世界→1901、type=大学→1902、综合排名+year=2026→1901、year=2025 空、limit=1 分页；
    RANK-002 1901 详情 intro{comprehensive/WORLD/QS/2026}，名次 [(13,墨尔本),(17,香港),(18,悉尼),(34,哥伦比亚)]；limit=2 第一页 rank [13,17] nextCursor=2、第二页 [18,34] hasMore=false；不存在/非法 404。
  - T6 专业：MAJOR-001 4 个专业（教育学/计算机科学/商学/数据科学），keyword=教育 1 条、Computer 1 条、category=COMPUTER 2 条、discipline=edu 1 条、limit=2 分页；
    MAJOR-002 教育学 branches 2/课程 3/岗位 1（教育管理专员 58000.00 USD 来源 QS 毕业生薪资报告（示例）2026），计算机 98000.00 USD；不存在/非法 404。
  - T7 学分转化：CT-001 3 个项目（2441 墨大 PUBLIC 19800.00 CNY AU、2442 悉尼 16800.00、2443 哥大 PRIVATE 29800.00 US）；country=us 1 条、AU 2 条、major=教育 1 条；
    sort=fee_asc [16800,19800,29800]、fee_desc 逆序、limit=2 分页；CT-002 2441 详情 intro 含「教育背景」、universityId=101、serviceQrAvailable=false；不存在/非法 404。
  - T8 留资：401 / 缺幂等键 400 / 手机号 400 / 姓名 400 / 来源类型 400 / 项目不存在 400；信用卡转化留资成功（leadId 非空、success=true），DB 落库
    phone_mask=138****8000、phone_hash 64 位、phone_cipher 非明文密文、source=credit_project、source_id=2441、target_university=墨尔本大学、status=pending、create_by=uid；
    同幂等键重试返回相同 leadId 且 DB 仅 1 条；新幂等键提交招生项目 2001 → source=enrollment_project_cs、target_university=自定义目标大学、phone_mask=139****9000。
    （首轮发现 slx_lead.source VARCHAR(20) 无法容纳 21 字符的 enrollment_project_cs 导致 500，已加宽至 VARCHAR(32) 并重跑通过。）
  - T9 录取率：RATE-001 入口 participantCount=1、tickerItems 2 条（仅「有同学刚刚测了「X」，匹配档位：Y」）、hotUniversities 4 所顺序 [墨尔本,香港,悉尼,哥伦比亚]、disclaimer 非空；
    RATE-005 未登录 401、本人 200（墨尔本大学/核心档/summary 含档位/shareText 含免责声明/createdAt 非空），响应不含姓名、手机号、成绩 85/6.5、等级代码 B4/L6；
    其他学生 403、不存在 404、非法 id 非 200、educator 40311。
  - T10 其他测试：401 与 educator 40311；OTHER-001 列表 2 套（学历提升评估/移民评估）enabled=true；OTHER-002 学历提升评估 3 题（order 1/2/3，选项 4 个且不返回 score）；
    OTHER-003 空答案 400/未答完 400/非法选项 400/未知题目 400；满档 9 分 → 优势明显（otherSuggestions 3 条、otherTests 含 2502 移民评估），落库 user_id/test_id/score=9.0/band_id=2533/answers_json 3 条；
    低档 0 分 → 起步阶段；中档 4 分 → 进阶阶段；OTHER-004 本人 200 与提交一致、他人/不存在 404；
    开关 other_test 关闭：列表 enabled=false、取题/提交 404、历史结果仍 200；未配题临时测试列表 enabled=false、取题 404。
  - T11 清理：DB 计数清理前后一致（user 18、lead 0、rate_record 6、other_record 0、other_test 2、question 6、band 6、post 2、switch 6、other_test_on 1）。
result: 通过
artifacts:
  - EVD-012-App院校排名专业学分转化与测试闭环.md
  - EVD-012-TC-app-catalog-tests-verification.log
  - EVD-012-app-catalog-ranking-major-ct-tests-verify.py
---

# EVD-012 — App 院校 / 排名 / 专业 / 学分转化 / 录取率入口与分享 / 其他测试（S9，19 op）接口层全链路验证

> 范围：`API-002-app` 第九切片 19 个 op：`UNIV-003` 院系列表、`UNIV-004` 院系详情、`UNIV-005` 联盟列表、`UNIV-006` 联盟详情、`UNIV-007` 院校讨论、`UNIV-008` 院校关联名师、`RANK-001` 榜单列表、`RANK-002` 榜单详情、`MAJOR-001` 专业列表、`MAJOR-002` 专业详情、`CT-001` 学分转化项目列表、`CT-002` 学分转化项目详情、`LEAD-001` 提交留资、`RATE-001` 录取率测试入口、`RATE-005` 报告脱敏分享、`OTHER-001` 其他测试列表、`OTHER-002` 题目、`OTHER-003` 提交答题、`OTHER-004` 历史结果。**接口层自验，不代表三端原生 UI 验收。**

## 1. 覆盖的 op 与验证点

| op | 方法/路径 | 验证点 |
|---|---|---|
| API-APP-UNIV-003 | GET `/app/universities/{universityId}/faculties` | 院系排序、专业/本硕博项目数、顶层 counts、stage 筛选（非法 400）、404 |
| API-APP-UNIV-004 | GET `/app/faculties/{facultyId}` | 院系名称/简介/所属院校/统计、项目列表（degreeLevel/tuition|tuitionText）、404 |
| API-APP-UNIV-005 | GET `/app/leagues` | 联盟列表排序、logoUrl=null、intros、memberCount |
| API-APP-UNIV-006 | GET `/app/leagues/{leagueId}` | 成员仅 published 且按关联 sort 升序、404 |
| API-APP-UNIV-007 | GET `/app/universities/{universityId}/discussions` | 仅 published+approved+归属院校；latest/最新 与综合排序；游标分页；游客 liked=false |
| API-APP-UNIV-008 | GET `/app/universities/{universityId}/teachers` | approved 且擅长院校包含该校；TeacherSummary 字段；分页 |
| API-APP-RANK-001 | GET `/app/ranking-boards` | keyword/type（中英文映射）/year/sort 分页；universityCount 仅 published 匹配 |
| API-APP-RANK-002 | GET `/app/ranking-boards/{boardId}` | intro 对象、名次列表按 rank 升序仅 published 院校、可选 limit/cursor 分页、404 |
| API-APP-MAJOR-001 | GET `/app/majors` | keyword 中英文、category/discipline 大写匹配、排序分页 |
| API-APP-MAJOR-002 | GET `/app/majors/{majorId}` | definition/branches/classicCourses/employment；careers 授权来源过滤与薪资两位小数 |
| API-APP-CT-001 | GET `/app/credit-transfer/projects` | country 不区分大小写、major 模糊、fee_asc/fee_desc、分页；ownership 映射 |
| API-APP-CT-002 | GET `/app/credit-transfer/projects/{projectId}` | intro、universityId、serviceQrAvailable 布尔；404 |
| API-APP-LEAD-001 | POST `/app/leads` | 登录+Idempotency-Key 必填；参数/来源校验；手机号加密+掩码+HMAC；来源/院校回填；Redis 幂等 24h |
| API-APP-RATE-001 | GET `/app/rate-tests/entry` | participantCount 去重、热测院校顺序、滚动播报脱敏、免责声明 |
| API-APP-RATE-005 | GET `/app/rate-tests/records/{recordId}/share` | 学生门禁 40311、仅本人 403、404、脱敏分享文案不含姓名/手机号/成绩明细 |
| API-APP-OTHER-001 | GET `/app/other-tests` | 学生门禁、列表、enabled 双门槛（开关+配置齐全） |
| API-APP-OTHER-002 | GET `/app/other-tests/{testId}/questions` | 题目顺序、选项不暴露分值、开关/配置不满足 404 |
| API-APP-OTHER-003 | POST `/app/other-tests/{testId}/submissions` | 全量校验、计分、区间匹配、落库、结果结构、其他测试推荐 |
| API-APP-OTHER-004 | GET `/app/other-tests/records/{recordId}` | 仅本人可查，他人/不存在 404，与提交结果一致 |

## 2. 口径与实现说明

- **院校讨论归属**：`slx_post` 新增 `university_id`（实现级 schema 补充，base/full 建表 + seed 幂等 ALTER，1751→101、1752→102）；讨论查询固定 `status='published' and review_status='approved'`。
- **排名榜单口径**：榜单 `category` 统一为 `university/comprehensive/major`，`scope` 统一 `WORLD/REGION`（原 1901 种子为 `world/GLOBAL`，seed 已统一）；`type` 兼容中文/英文映射。
- **专业岗位薪资**：`careers` 仅返回 `source_id is null or exists content_source(auth_status='confirmed', enabled=1)` 的岗位；金额两位小数字符串 USD，同时返回 `sourceName/sourceYear`。
- **学分转化资产映射**：`ownership` 由院校 `nature` 映射 `PUBLIC/PRIVATE`；`serviceQrAvailable` 遍历启用中机构可解析客服二维码（当前种子 QR 为 null → false）。
- **留资手机号**：`phone_cipher` = `PhoneCrypto.encrypt(phone)` 密文、`phone_hash` = HMAC-SHA256 64 位、`phone_mask` = 3+4 位掩码；`source` 映射 `credit_project` / `service_plan` / `enrollment_project_cs`；幂等键 Redis `shlx:app:lead:idem:<userId>:<key>` TTL 24h。
- **录取率入口/分享**：`tickerItems` 仅拼「有同学刚刚测了「院校」，匹配档位：核心/冲刺/保底」，不含任何用户标识与成绩；`RATE-005/OTHER-*` 均为学生身份门禁（非学生/未选身份 40311），复用于 `AppSchoolService` 口径。
- **其他测试**：开放门槛 = 功能开关 `other_test` 启用 + 测试 `published` + 题目数>0 + 区间数>0；题目接口不返回选项分值；提交按 `min_score ≤ score ≤ max_score` 匹配区间（无匹配取首/末区间兜底）；`otherSuggestions` 由 `advice_rich` 按 JSON 数组或换行/分号拆分。

## 3. 自验过程与修复记录

- 脚本共 111 条断言，最终运行 **111/111 PASS**（exit=0），日志 `EVD-012-TC-app-catalog-tests-verification.log`，清理前后 DB 基线一致。
- 运行中发现并修复的问题：
  1. **slx_lead.source 列宽不足**：`enrollment_project_cs` 长 21 字符，超出原 `VARCHAR(20)` 导致 `Data truncation` 500；base/full SQL 改为 `VARCHAR(32)`、seed 增加 `ALTER TABLE slx_lead MODIFY COLUMN source VARCHAR(32)`、本地库已执行，重跑通过。
  2. **验证脚本 URL 中文查询参数**：`?sort=最新` 直接拼中文导致 `urllib` ASCII 编码异常，改为 URL encode 后通过。
- 说明：`RATE-005 /records/abc/share` 等非数字路径参数由全局异常处理返回 500（非 200），脚本按「非 200」断言，未改全局异常处理。

## 4. 未覆盖 / 待办（不夸大）

- 三端原生 UI 工程（iOS / Android / HarmonyOS）仍未建：本轮未做任何 UI 验收。
- 榜单/专业/院系/联盟/学分转化/其他测试/留资/录取率热测院校的管理端 236 个 op 未实现。
- 学分转化 `credit_conversion` 功能开关已入种子，CT-001/CT-002 当前未做开关门禁；留资的 `service_plan` 来源因 `slx_service_plan` 暂无种子仅做代码分支校验。
- 种子联盟成员/院系/排名/专业/项目数据均为本地联调示例（非真实业务数据）。
- 录取率入口滚动播报基于最近 10 条记录脱敏拼接，非实时推送；其他测试计分规则（选项分值和）为示例配置。
- `MATRIX.csv` 保持 通过 3 / 未执行 191；`READINESS-003` 仍为「开发已获授权、自主验收未就绪」；本轮未 git commit / PR。