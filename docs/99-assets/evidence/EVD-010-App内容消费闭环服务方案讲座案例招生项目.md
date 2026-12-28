---
project_id: shanliuxue
doc_id: EVD-010
doc_type: EVD
spec_version: 1.0.0
status: 已记录
owner: 验证执行
updated_at: 2026-12-28
changelog:
  - 1.0.0 | 2026-12-28 | 首次登记 App 内容消费闭环（服务方案 PLAN-001/002、科研讲座 LECTURE-001..003、全球案例 CASE-001..003、招生项目 PROGRAM-001..003 共 11 个 op）接口层验证证据
evd_id: EVD-010
tc_id: TC-123 / TC-124 / TC-125 / TC-126 / TC-134 / TC-135 / TC-136（接口层，非三端 UI 验收；MATRIX 对应行仍为「未执行」）
sc_id: SC-109 / SC-110 / SC-111 / SC-112 / SC-120 / SC-121 / SC-122
req_id: REQ-APP-020 / 021 / 022 / 023 / 031 / 032 / 033（US-APP-020..023、US-APP-031..033）
commit: 42b2b97fe8b04fa5527dafd9e9c3852ecfa51ecf + 2026-12-28 工作区未提交改动
environment: local macOS arm64; OpenJDK 21.0.11; MySQL 8 shanliuxue_admin (租户 000000); Redis 127.0.0.1:6379 db2; 本地文件存储 shanliuxue-admin/backend/data/shlx-files; API base http://127.0.0.1:8086（8085 被本机 aiep-focus-admin 进程占用，沿用 8086）
executed_at: 2026-12-28T16:17:51+08:00
executor: lead (AI)
steps: |
  1. 构建：cd shanliuxue-admin/backend && mvn -q -DskipTests -pl ruoyi-admin -am package（jar 16:14 重新打包，含第七切片）
  2. 种子：mysql shanliuxue_admin < script/sql/shlx_app_seed.sql（末尾追加 slx_institution 9000000000000002101 + slx_enrollment_project 9000000000000002001/2002）
  3. 启动：java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8086（约 25s 就绪，/app/bootstrap 返回 200）
  4. 运行：PYTHONPATH=/tmp/pylib python3 docs/99-assets/evidence/EVD-010-content-library-verify.py http://127.0.0.1:8086（脚本全文随附）
  5. 复核数据库：slx_service_plan / slx_lecture / slx_app_lecture_progress / slx_global_case / slx_enrollment_project / slx_institution / slx_customer_service_config / slx_file / slx_app_interaction / slx_app_follow / slx_app_user（结果追加在日志末尾）
expected: |
  T1 服务方案 PLAN-001/002：管理端新建 draft 对 App 不可见；发布后 PLAN-001（guest）返回 {items[],hasMore,nextCursor,total}，
     项字段 planId/name/audience/services[]/priceRange/country/stage；按 sort 升序、id 降序；country 精确、stage 大小写不敏感；limit/cursor 分页；
     priceRange 文案 min-max unit / min起 unit；PLAN-002 详情追加 intro/includedServices/audienceDetail；不存在/非法 planId 404；下线后列表不可见、详情 404。
  T2 科研讲座 LECTURE-001/002/003：LECTURE-001 列表（published、sort 升序，字段 lectureId/title/coverUrl/durationSeconds/viewCount/publishedAt）；
     LECTURE-002 详情（guest 或已登录）：访问 play_count+1 且 viewCount=新值；relatedUniversities 来自 university_ids JSON、relatedTeachers 来自 teacher_ids JSON（approved 认证老师）、
     recommendations=其他 published 讲座（limit 3）；playbackType=RECORDED、streamUrl 按 video_file_id 解析（无则 null）；已登录回显 progressSeconds，游客 0；不存在 404；
     LECTURE-003（需登录 401；缺/非整数/负数 positionSeconds 400；超时长 400；不存在 404）：按 (tenant,user,lecture) upsert 幂等，completed 缺省=(duration>0 && position>=duration)，
     返回 {success:true, message:"观播进度已保存"}。
  T3 全球案例 CASE-001/002/003：CASE-001 列表（title/tags/likeCount/gpa/ielts/admissionUniversityName/admissionStage/authorName/authorCertified），
     keyword→title 模糊；stage/country/majorDirection 按 apply_info_json（applyStage/targetCountries/targetMajor）或兼容键 / tag_codes 筛选；
     CASE-002 详情：author=TeacherSummary（含 verified/followerCount）、story/analysis、applicationIntention/background JSON 回显（空则 {}）、liked/followed（游客 false，登录按 slx_app_interaction LIKE/case 与 slx_app_follow teacher 判定）、relatedCases（其他 published，limit 3）；不存在 404；
     CASE-003（需登录 401；缺/非法 liked 400；不存在 404）：liked=true 幂等写 slx_app_interaction 并 like_count+1；liked=false 幂等删除并 like_count=greatest(like_count-1,0)；返回 {liked, likeCount}。
  T4 招生项目 PROGRAM-001/002/003：PROGRAM-001 列表（projectId/name/universityNameZh/En/tags/duration/tuition=Money），keyword→项目名/院校中英文名模糊；
     stage→major_tags 包含或 name/term_text 模糊；country→关联院校 country_code；universityRank 解析数字或 topN 并 exists 世界排名 rank_no<=N（非法 400）；sort 升序、id 降序；分页；
     PROGRAM-002 详情加 universityId/acceptanceRate（admission_rate_max 小数口径）/applicationDeadline/applicationTerm/majorIntro/totalCost/applicationFee/serviceQrAvailable；不存在 404；
     PROGRAM-003：项目机构（status 非 disabled 且 service_qr_file_id 可解析）→ {qrImageUrl,institutionName,institutionLogoUrl:null,expiresAt:null}；否则回退全局 slx_customer_service_config(status=enabled) 二维码（institutionName=null）；均无则 404「暂未配置客服二维码」。
  T5 清理：恢复 case 1651/1652 的 JSON 与 like_count、lecture 1801 play_count=128、机构 2101 service_qr_file_id=NULL/status=enabled；
     删除本次测试用户（slx_app_user/slx_app_consent/slx_app_lecture_progress/slx_app_interaction/slx_app_follow）、服务方案与讲座及其 slx_content_version、
     测试 slx_file 与磁盘文件、全局客服配置行；DB 回到基线。
actual: |
  108 条断言全部 PASS（exit=0），断言明细见日志 [01]–[108]。
  关键结果：
  - T1 服务方案：管理端 SERVICE-PLAN-CREATE 方案A(id=2137462926779392001, draft)/方案B(id=2137462926838112258, draft) → 草稿态 App total=0 →
    PUBLISH A → App total=1，priceRange="19800-39800 元"、audience=大三/大四在读及毕业生、services 3 项、country=AU、stage=MASTER →
    PLAN-002 详情 intro/audienceDetail 一致 → PUBLISH B → 列表按 sort 升序 A(-5) 在前 B(-4) 在后（B priceRange="9800起 元"）→ country=AU/US、stage=master(小写)、
    country=AU&stage=BACHELOR 组合筛选（1/1/1/0）；limit=1 分页 hasMore=true nextCursor="1"，cursor=1 返回 B 且 hasMore=false → OFFLINE A/B 后 App total=0，详情 404。
  - T2 科研讲座：LECTURE-001 种子 1 条（lectureId=9000000000000001801，viewCount=128，durationSeconds=3600，coverUrl=null）；
    游客 LECTURE-002：viewCount=129（DB play_count=129）、relatedUniversities=[101 墨尔本大学(worldRank 13/QS)、102 悉尼大学]、relatedTeachers=[0201 陈立 verified=true]、recommendations=[]、
    playbackType=RECORDED、streamUrl=null、progressSeconds=0；不存在/非法 404。
    LECTURE-003：未登录 401；缺/非整数/负数/超时长(3601) 400；不存在 404；保存 120 → 落 1 行 position=120 completed=0；
    重复 120 幂等仍 1 行；3600+completed=true → position=3600 completed=1；1800+completed=false → 同 1 行 1800/0 且 last_played_at 非空；已登录 LECTURE-002 progressSeconds=1800、viewCount=130。
    管理端 LECTURE-CREATE+PUBLISH 第二场讲座（id=2137462927597281281，sort=2）→ LECTURE-001 total=2（种子 sort=1 在前）；LECTURE-002 recommendations 含第二场讲座（1 条）且不含自身。
  - T3 全球案例：基线 CASE-001 total=2（1652 在前 1651 因 published_at 同批次、id 降序）；1651 卡片 gpa/ielts/admissionUniversityName/admissionStage 均 null、authorName=陈立、authorCertified=true；
    keyword=墨尔本 → 1651；临时 UPDATE 写入 apply_info_json/background_info_json 后：stage=master 2 条 / bachelor 0 条、country=AU → 1651、country=HK → 1652、
    majorDirection=计算机 → 1652、教育学 → 1651、三条件组合 → 1652；1651 卡片 gpa="3.4/4"、ielts="7.0"、admissionUniversityName="墨尔本大学"、admissionStage="master"；
    CASE-002 详情 1651：author={teacherId:0201,name:陈立,verified:true,followerCount:0}、story/analysis 原文、applicationIntention/background 原样回显、liked=false、followed=false、relatedCases=[1652]；
    游客 liked/followed 恒 false；点赞前未登录/缺参/非法/不存在 → 401/400/400/404；
    点赞 → {liked:true, likeCount:13}、DB like_count=13、slx_app_interaction 1 行（LIKE/case/案例标题）；重复点赞幂等（13、1 行）；已登录详情 liked=true、likeCount=13；
    关注陈立 → 已登录详情 followed=true；取消点赞 → {liked:false, likeCount:12}、like_count=12、互动行删除；重复取消幂等；已登录详情 liked=false、followed=true；取关后 followed=false。
  - T4 招生项目：PROGRAM-001 基线 total=2（2001 墨尔本大学教育学硕士项目 sort 1 在前、2002 悉尼大学信息技术硕士项目 sort 2 在后）；
    2001 卡片 tuition={amount:"68000",currency:"USD",exchangeRateDate:null,sourceName:null,sourceYear:null}、tags=["教育学","硕士"]、duration="2 年"；
    keyword=墨尔本/信息技术 → 1 条（2001/2002）；stage=硕士 2 条、计算机 1 条(2002)、博士 0 条；country=AU 2 条、US 0 条；
    universityRank=20 → 2 条、15 → 1 条(2001，墨尔本 rank 13)、top100 → 2 条、abc → 400；limit=1/cursor=1 分页正确（2001 → 2002）；
    PROGRAM-002 2001 详情：universityId=9000000000000000101、acceptanceRate=0.6、applicationDeadline="2026-10-31"、applicationTerm="2026 秋季"、
    majorIntro="面向教育从业者的教育学硕士项目（示例数据）"、totalCost{68000 USD}、applicationFee{100 USD}、serviceQrAvailable=false；不存在/非法 404；
    PROGRAM-003 未配置 → 404「暂未配置客服二维码」。
    管理端 upload-token 上传 EVD010-qr.png（fileId=2137462928415170562，1047 字节，sha256 5b47f90b…）→ 绑定机构 2101 → PROGRAM-002 serviceQrAvailable=true；
    PROGRAM-003 返回 qrImageUrl=http://127.0.0.1:8086/app/files/2137462928415170562/content、institutionName="闪留学示例服务中心"、institutionLogoUrl=null、expiresAt=null，直读 200 且 1047 字节与上传一致；
    机构解绑 + 插入全局 slx_customer_service_config(enabled, qr_file_id) → serviceQrAvailable=true、PROGRAM-003 200 qrImageUrl 相同、institutionName=null；
    重新绑定机构 → 机构优先（institutionName=闪留学示例服务中心）；机构 status=disabled → 回退全局（institutionName=null）；
    恢复机构后删除全局配置 → 仅机构配置 200；项目 2002 同机构同二维码。
  - T5 DB 复核（日志末尾）：slx_service_plan 0；slx_lecture=[(1801, play_count=128, published)]；slx_app_lecture_progress 0；
    slx_global_case 1651 {like_count:12, apply_info_json:None, background_info_json:None}、1652 {like_count:8, 均 None}；
    slx_enrollment_project 2；slx_institution {service_qr_file_id:None, status:'enabled'}；slx_customer_service_config 0；slx_file 0；slx_app_interaction 0；slx_app_follow 0；测试用户残留 0。
  - 口径与已知偏差（如实记录）：见正文 §3。
result: 通过（接口层；不作为三端原生 UI 验收结论，MATRIX 对应行仍为「未执行」）
artifacts:
  - docs/99-assets/evidence/EVD-010-TC-content-library-verification.log
  - docs/99-assets/evidence/EVD-010-content-library-verify.py
---

# EVD-010 — App 内容消费闭环（服务方案 / 科研讲座 / 全球案例 / 招生项目 11 个 op，接口层）

- 被测模块：`shanliuxue-admin/backend/ruoyi-modules/ruoyi-shlx-app`（新增 `AppLibraryService` + `AppServicePlanController` / `AppLectureController` / `AppCaseController` / `AppProgramController`）；种子 `shanliuxue-admin/backend/script/sql/shlx_app_seed.sql` 追加示例机构与招生项目。
- 执行记录：[EVD-010-TC-content-library-verification.log](./EVD-010-TC-content-library-verification.log) ｜ 可重放脚本：[EVD-010-content-library-verify.py](./EVD-010-content-library-verify.py)
- 当前结论：**接口层全链路 108 条断言全部通过（exit=0）**；这是 AI 自研自验的阶段证据，不等同于 `TC-003` 2.0.0 的三端原生（iOS / Android / HarmonyOS）验收，因此未把 `MATRIX.csv` 任何行改为「通过」。

## 1. 闭环路径（管理端运营发布 → App 内容消费 → 互动回流 → 清理复基线）

| 步骤 | 角色 | 接口（x-api-id） | 结果 |
|---|---|---|---|
| T1 服务方案 | 管理端 → App 游客 | 管理端 `SERVICE-PLAN-CREATE/PUBLISH/OFFLINE`（EVD-008 既有）→ `API-APP-PLAN-001` `GET /app/service-plans`、`API-APP-PLAN-002` `GET /app/service-plans/{planId}` | 通过（草稿/下线不可见；发布后列表/筛选/分页/详情字段与价格文案全部符合契约） |
| T2 科研讲座 | App 游客 / 已登录 | `API-APP-LECTURE-001` `GET /app/lectures`、`API-APP-LECTURE-002` `GET /app/lectures/{lectureId}`、`API-APP-LECTURE-003` `PUT /app/lectures/{lectureId}/progress` | 通过（播放量 +1、关联院校/老师/recommendations、登录进度回显、进度校验/幂等/upsert、超时长 400） |
| T3 全球案例 | App 游客 / 已登录 | `API-APP-CASE-001` `GET /app/cases`、`API-APP-CASE-002` `GET /app/cases/{caseId}`、`API-APP-CASE-003` `PUT /app/cases/{caseId}/like` | 通过（keyword/stage/country/majorDirection 筛选、详情作者与意向/背景 JSON 回显、liked/followed、点赞幂等与计数同步） |
| T4 招生项目 | App 游客 | `API-APP-PROGRAM-001` `GET /app/enrollment-projects`、`API-APP-PROGRAM-002` `GET /app/enrollment-projects/{projectId}`、`API-APP-PROGRAM-003` `GET /app/enrollment-projects/{projectId}/service-qr` | 通过（keyword/stage/country/universityRank 筛选分页、Money/acceptanceRate 口径、机构 → 全局客服二维码回退与优先级） |
| T5 清理与复核 | — | 数据库直查（pymysql） | 通过（所有临时数据删除、种子字段恢复基线，日志末尾复核一致） |

## 2. 本轮新增接口（11 个契约 op）

| 模块 | 方法 / 路径 | x-api-id | 说明 |
|---|---|---|---|
| 服务方案 | `GET /app/service-plans` | API-APP-PLAN-001 | guest；`country` / `stage`（upper 比较）/`cursor` / `limit`；只返回 `status=published`，`sort asc, id desc`；项结构 `{planId,name,audience,services[],priceRange,country,stage}`；`priceRange` 文案：上下限均有 → `min-max unit`，仅有下限 → `min起 unit`，仅有上限 → `最高 max unit`；返回 `{items,hasMore,nextCursor,total}` |
| 服务方案 | `GET /app/service-plans/{planId}` | API-APP-PLAN-002 | guest；不存在或非 published → 404；在列表字段基础上追加 `intro`（intro_rich）、`includedServices`（同 services）、`audienceDetail`（= target_audience） |
| 科研讲座 | `GET /app/lectures` | API-APP-LECTURE-001 | guest；published、sort asc, id desc；项 `{lectureId,title,coverUrl,durationSeconds,viewCount,publishedAt}`，`coverUrl` 经 `AppFileUrlResolver.url(cover_file_id,false)`（无则 null） |
| 科研讲座 | `GET /app/lectures/{lectureId}` | API-APP-LECTURE-002 | guest 或已登录（`AppAuth.userIdOrNull`）；访问 `play_count+1` 并返回 `viewCount`=新值；追加 `intro`、`streamUrl`（video_file_id 公开解析，无则 null）、`playbackType="RECORDED"`、`progressSeconds`（登录查 `slx_app_lecture_progress`，游客 0）、`relatedUniversities`（`university_ids` JSON → `universitySummaryById`）、`relatedTeachers`（`teacher_ids` JSON → `teacherSummaryById`，仅 approved 认证老师）、`recommendations`（其他 published 讲座 limit 3） |
| 科研讲座 | `PUT /app/lectures/{lectureId}/progress` | API-APP-LECTURE-003 | logged_in（未登录 401）；body `{positionSeconds, completed?}`；缺少/非整数/负数 → 400，`duration>0 && position>duration` → 400，讲座不存在 → 404；`completed` 缺省 = `(duration>0 && position>=duration)`；按 (tenant,user,lecture) 唯一键 upsert（先 update 后 insert），返回 `{success:true,message:"观播进度已保存"}` |
| 全球案例 | `GET /app/cases` | API-APP-CASE-001 | guest；`keyword`→title like；`stage`→ applyStage（兼容 stage）；`country`→ targetCountries 数组包含（兼容 country）；`majorDirection`→ tag_codes 数组包含或 targetMajor like；`authorName`/`authorCertified` 取 `slx_teacher_profile` + `slx_teacher_certification`（approved）；卡片字段 `caseId,title,tags,likeCount,gpa,ielts,admissionUniversityName,admissionStage,authorName,authorCertified`（JSON 缺失时为 null） |
| 全球案例 | `GET /app/cases/{caseId}` | API-APP-CASE-002 | guest 或已登录；不存在 → 404；在卡片字段上追加 `author`（TeacherSummary，含 verified/followerCount）、`story`、`analysis`、`applicationIntention`（apply_info_json 对象，空则 `{}`）、`background`（background_info_json 对象，空则 `{}`）、`liked`（登录查 `slx_app_interaction` LIKE/case）、`followed`（登录查 `slx_app_follow` target_type='teacher' + 作者 id）、`relatedCases`（其他 published，published_at desc, id desc，limit 3） |
| 全球案例 | `PUT /app/cases/{caseId}/like` | API-APP-CASE-003 | logged_in；body `{liked}`；缺/非布尔 → 400，案例不存在 → 404；`liked=true` 首次插入 `slx_app_interaction`（action_type='LIKE', target_type='case', target_title=标题）并 `like_count+1`，重复幂等不重复计数；`liked=false` 存在则删除并 `like_count=greatest(like_count-1,0)`，重复幂等；返回 `{liked, likeCount}` |
| 招生项目 | `GET /app/enrollment-projects` | API-APP-PROGRAM-001 | guest；只返回 `status=published`；`keyword`→ p.name/u.cn_name/u.en_name like；`stage`→ `json_contains(major_tags,?)` 或 p.name/term_text like；`country`→ 关联院校 `country_code`；`universityRank` 解析 "100"/"top100" 为 1..2000（非法 400）→ `exists (slx_university_ranking scope='world' and rank_no<=N)`；`sort asc, id desc`；项 `{projectId,name,universityNameZh,universityNameEn,tags,duration,tuition:Money}`，`tuition`=`Money(total_cost_max_usd, USD)` |
| 招生项目 | `GET /app/enrollment-projects/{projectId}` | API-APP-PROGRAM-002 | guest；不存在 → 404；在卡片字段上追加 `universityId`、`acceptanceRate`（`admission_rate_max` 小数口径，0.6=60%）、`applicationDeadline`（deadline_text）、`applicationTerm`（term_text）、`majorIntro`（intro_rich）、`totalCost`（Money）、`applicationFee`（Money）、`serviceQrAvailable`（`resolveServiceQr(project) != null`） |
| 招生项目 | `GET /app/enrollment-projects/{projectId}/service-qr` | API-APP-PROGRAM-003 | guest；不存在 → 404；解析顺序：项目 `institution_id` → `slx_institution`（status 非 disabled 且 `service_qr_file_id` 可解析）→ `{qrImageUrl,institutionName,institutionLogoUrl:null,expiresAt:null}`；否则回退 `slx_customer_service_config` 中 `status='enabled'` 的 `qr_file_id`（institutionName=null）；均无 → 404「暂未配置客服二维码」 |

## 3. 数据口径与设计说明

- **Money**：`{amount: 去尾零字符串 | null, currency: "USD", exchangeRateDate: null, sourceName: null, sourceYear: null}`；`tuition` 与 `totalCost` 同源 `total_cost_max_usd`，`applicationFee` 取 `application_fee_usd`。
- **招生项目表 `slx_enrollment_project` 无 stage/country/rank 列**：`stage` 以 `major_tags` JSON 包含 + 项目名/学期文案模糊近似；`country` 走关联 `slx_university.country_code`；`universityRank` 解析为名次上限并对 `slx_university_ranking`（scope='world'）做 EXISTS，非法值 400。
- **案例 JSON 键名约定**（对应 `API-001-FIELDS-003` §2.15 建议）：`apply_info_json` 取 `applyStage` / `targetCountries` / `targetMajor` / `universityName`（筛选兼容 `stage` / `country` / `admissionUniversityName` / `admissionStage`）；`background_info_json` 取 `gpa` / `ielts`（兼容大小写键）。种子案例 1651/1652 的 JSON 原为 NULL，卡片字段如实返回 null；自验时临时 UPDATE 写入测试 JSON，结束后已恢复 NULL。
- **错误码**：沿用 App 内容层现有 `ServiceException(msg, 404/400)`（response body `{"code":404|400,...}`）；未登录 401 走 `AppAuth.requireUserId`；`x-access`：PLAN-001/002、LECTURE-001、CASE-001、PROGRAM-001/002/003 为 guest，LECTURE-002/CASE-002 为 guest+logged_in，LECTURE-003/CASE-003 为 logged_in。
- **浏览计数**：LECTURE-002 每次访问 `play_count+1`（`viewCount` 返回新值）；自验结束后 `slx_lecture.play_count` 已恢复 128。
- **种子新增**（`shanliuxue-admin/backend/script/sql/shlx_app_seed.sql`）：`slx_institution` 9000000000000002101「闪留学示例服务中心」（enabled，`service_qr_file_id` NULL）；`slx_enrollment_project` 9000000000000002001「墨尔本大学教育学硕士项目」（university 101，major_tags ["教育学","硕士"]，duration 2 年，admission_rate_max 0.60，deadline 2026-10-31，term 2026 秋季，total_cost_max_usd 68000，application_fee_usd 100，sort 1）与 9000000000000002002「悉尼大学信息技术硕士项目」（university 102，["计算机","硕士"]，admission_rate_max 0.55，deadline 2026-11-30，term 2026 秋季，total_cost_max_usd 65000，application_fee_usd 125，sort 2）。

## 4. 覆盖的 SC / 接口层结论（MATRIX 不改）

| TC | SC | 接口层已验证要点 | MATRIX 仍为 |
|---|---|---|---|
| TC-123 | SC-109 | 案例列表 total/筛选（keyword、stage、country、majorDirection 及组合）；JSON 缺失容错；authorName/authorCertified | 未执行（三端 UI 未建） |
| TC-124 | SC-110 | 案例详情（author/story/analysis/applicationIntention/background/relatedCases）；liked/followed；点赞/取消点赞幂等与 like_count 同步；与关注老师联动 | 未执行（三端 UI 未建） |
| TC-125 | SC-111 | 招生项目列表筛选（keyword、stage、country、universityRank=20/15/top100/非法 400）与分页；Money 卡片字段 | 未执行（三端 UI 未建） |
| TC-126 | SC-112 | 招生项目详情字段（acceptanceRate 0.6、deadline、term、totalCost、applicationFee）；客服二维码机构 → 全局回退 → 机构优先 → 停用回退；未配置 404；二维码直读字节一致 | 未执行（三端 UI 未建） |
| TC-134 | SC-120 | 服务方案草稿/下线隐藏、发布后列表/筛选/分页/详情、priceRange 三种文案；下线后 404 | 未执行（三端 UI 未建） |
| TC-135 | SC-121 | 科研讲座列表/排序/发布数量联动；详情 relatedUniversities/relatedTeachers/recommendations；play_count+1；playbackType/streamUrl | 未执行（三端 UI 未建） |
| TC-136 | SC-122 | 讲座进度保存：401/400/404 校验、completed 缺省与显式值、upsert 幂等、已登录详情 progressSeconds 回显 | 未执行（三端 UI 未建；真实视频流播放未接） |

> 结论：App 内容消费闭环 11 个契约 op 已打通并由管理端运营发布链路驱动（发布→可见→筛选/分页→详情/互动→下线→不可见），用户侧内容消费闭环（服务方案、科研讲座、全球案例、招生项目）接口层可用；**不更改 `MATRIX.csv`**（保持 通过 3 / 未执行 191），不构成三端原生验收结论。

## 5. 自验过程说明

- 本轮脚本一次运行即 **108/108 断言 PASS**，清理后 DB 基线复核一致，未发现产品代码缺陷。
- 运行前对脚本本身做过两处修正：① cleanup 中占位删除语句改为精确 `where lecture_id=1801` 与按测试 userId 逐表删除；② 去掉一条可能触及种子用户数据的兜底 DELETE，避免宽泛条件（延续 EVD-009 教训）。
- 管理端 `SERVICE-PLAN-CREATE/PUBLISH/OFFLINE`、`LECTURE-CREATE/PUBLISH`、`FILES-UPLOAD-TOKEN` 作为本切片的前置造数/绑定步骤被复用（其自身断言见 EVD-008 / EVD-009），本 EVD 不重复计数。

## 6. 未覆盖 / 待办（不夸大）

- 三端原生 UI 工程（iOS / Android / HarmonyOS）仍未建：本轮未做任何 UI 验收。
- 讲座真实视频流播放未接（`video_file_id` 现阶段为 null → `streamUrl` null）；`play_count+1` 为详情访问计数，不等于播放完成。
- `slx_enrollment_project` 缺 stage/country 结构化列，筛选为近似匹配（已在 §3 说明）；案例 JSON 键名为本轮约定，若后续管理端/样例数据调整键名需同步兼容逻辑。
- App 其余未实现的契约 op（FIELDS-003 组 25 op、社区内容流、讲座报名/评论、支付、AI 小闪、翻译、圈子等）；A8 OTP / `X-Sensitive-Token` 签发、A9 审计日志前端页、真实 OSS 未接；`MATRIX.csv` 仍为 通过 3 / 未执行 191；READINESS-003 仍为「开发已获授权、自主验收未就绪」；本轮改动未做 git commit / PR（用户未要求）。