---
project_id: shanliuxue
doc_id: EVD-008
doc_type: EVD
spec_version: 1.0.0
status: 已记录
owner: 验证执行
updated_at: 2026-12-27
changelog:
  - 1.0.0 | 2026-12-27 | 首次登记管理端 App 内容运营后台（服务方案 / 科研讲座 / 话题 / 搜索热词 19 个 op）→ App 首页 / 搜索可见性闭环的接口层验证证据
evd_id: EVD-008
tc_id: TC-061 / TC-062 / TC-064 / TC-080（接口层，非三端 UI 验收）
sc_id: SC-061 / SC-062 / SC-064 / SC-080
req_id: REQ-ADM-021 / 022 / 029 / 065
commit: 42b2b97fe8b04fa5527dafd9e9c3852ecfa51ecf + 2026-12-27 工作区未提交改动
environment: local macOS arm64; OpenJDK 21.0.11; MySQL 8 shanliuxue_admin (租户 000000); Redis 127.0.0.1:6379 db2; API base http://127.0.0.1:8086（8085 被本机 aiep-focus-admin 进程占用，沿用 8086）
executed_at: 2026-12-27T12:51:33+08:00
executor: lead (AI)
steps: |
  1. 构建：cd shanliuxue-admin/backend && mvn -q -DskipTests -pl ruoyi-admin -am package
  2. 启动：java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8086（PID 62661）
  3. 运行：PYTHONPATH=/tmp/pylib python3 docs/99-assets/evidence/EVD-008-admin-content-ops-verify.py http://127.0.0.1:8086（脚本全文随附）
  4. 复核数据库：slx_service_plan / slx_lecture / slx_topic / slx_hot_search / slx_content_version（结果追加在日志末尾）
expected: |
  T0 门禁：未登录访问管理端 /shlx/service-plans 返回 401（40101「未登录或令牌无效」）；admin 走加密登录（/auth/code → 验证码 → AES+RSA 加密）成功。
  T1 服务方案（SERVICE-PLAN-LIST/CREATE/GET/UPDATE/PUBLISH/OFFLINE）：缺 name 40001、金额非数字/超 2 位小数/sort 非整数 40001、priceMax<priceMin 40002；新建 status=draft、priceMin/priceMax 格式化为两位小数字符串、includedServices 回显数组；LIST keyword/status/countryCode/applyStage/sortBy 过滤与排序、非法 status/sortBy/pageSize 40001、不存在 40401；UPDATE 保留 draft、updatedAt 前进、非法区间 40002、不存在 40401；publish 校验 expectedUpdatedAt（不匹配 40902），成功写 slx_content_version（versionNo 递增、旧版本 is_current=0、新版本 is_current=1、remark 与 snapshot_json 落库）；App /app/home 金刚区在无已上架方案时 6 项（隐藏 solutions），上架后 7 项（solutions 在 lectures 后、ai 前，order=6，title「解决方案」），下线后回 6 项且内容版本 is_current 全 0，非 published 再下线 40901，下线后可重新发布（versionNo=3）并再次出现入口。
  T2 科研讲座（LECTURE-LIST/CREATE/GET/UPDATE/PUBLISH/OFFLINE）：缺 durationSeconds/负数/非法 publishedAt/非数字 universityIds/负 playCount 40001；新建 status=draft、universityIds/teacherIds 回显字符串数组、publishedAt=null；LIST keyword/universityId/teacherId（JSON 数组包含、两列隔离）/status/publishedFrom-publishedTo 时间窗/sortBy 过滤正确；UPDATE 保留 draft、URL 编码查询 publishedFrom/publishedTo 正常；publish 校验 expectedUpdatedAt 40902，成功 versionNo=1 且 publishedAt 保留显式值（2026-12-20T10:00:00+08:00），未传 publishedAt 的讲座二发布时自动补当前时间；App /app/home lectures 区块随发布新增并按 sort asc, id desc 排序（讲座二 -5 → 讲座一 -4 → 种子 1），排满 3 条；下线后从首页消失、版本 is_current=0，非 published 再下线 40901。
  T3 话题（TOPIC-LIST/CREATE/GET/UPDATE/RECOMMEND）：缺 name、description>500 40001；新建 status=draft、isOfficial/isRecommended 布尔回显；重名 40903「话题名已存在」；LIST keyword/isOfficial/isRecommended/status/sortBy 过滤、非法 status/sortBy 40001、不存在 40401；UPDATE 改名冲突 40903、不存在 40401；RECOMMEND 非法 action 40001、过期 expectedUpdatedAt 40902；enable→published、recommend（带 sort=5）→isRecommended=true&sort=5、unrecommend→false、top→sort=当前最小-1（0）、untop→sort=当前最大+1（3）、disable→offline、enable→published。
  T4 搜索热词（HOT-SEARCH-GET/UPDATE）：GET 返回 8 条（global 5：墨尔本大学/悉尼大学/香港大学/哥伦比亚大学/教育学硕士；community 2；mall 1），status 映射 enabled、带 updatedAt；scene 非法 40001、scene=global 过滤 5 条；PUT 校验缺 items/非法 scene/缺 keyword/非法 status/startAt 晚于 endAt/id 重复 40001、不存在 id 40401、过期 expectedUpdatedAt 40902；全量覆盖保存（带 id 更新、无 id 新增、未出现删除）：新增 4 条（新加坡国立大学（示例）global sort1、已过期热词（示例）endAt 2026-12-01、未开始热词（示例）startAt 2027-01-01、待删除热词（示例）community sort9）、墨本大学与留学礼包改 disabled → 库存 12 条、enabled 落 published、disabled 落 offline；App /app/search/hot?scene=global 仅返回生效且时间窗内 5 条（[新加坡国立大学（示例）,悉尼大学,香港大学,哥伦比亚大学,教育学硕士]），mall 停用后为空，community 3 条含待删除热词，/app/home 搜索区 hotKeywords 同步；携带最新 updatedAt 再 PUT（删除待删除热词）通过 → 11 条、其余 id 不变、DB 物理删除 1 行、community 回 2 条；恢复原始 8 条（原 id）成功，App 三场景与首页热词恢复种子，旧 expectedUpdatedAt 再 PUT 40902。
  T5 清理与复核：删除自验创建的服务方案/讲座/话题与 content_version 行后，DB 回到基线（服务方案 0、科研讲座 1、话题 2、搜索热词 8 且全 published、content_version 0），无 EVD008 前缀与「示例」热词残留，App 首页回到 6 入口 + 1 条种子讲座。
actual: |
  125 条断言全部 PASS（exit=0），断言明细见日志 [01]–[125]。
  关键结果：
  - T0：未登录 GET /shlx/service-plans → {"code":40101,"msg":"未登录或令牌无效"}；admin 加密登录 code=200。
  - T1 服务方案：新建 EVD008-英澳硕士直通计划（示例）id=2137048718862471169，priceMin=19800.00/priceMax=39800.00、includedServices 3 项、sort=-5、status=draft；发布版本：v1 versionId=2137048719151878145、v2 versionId=2137048719185432578、下线后重新发布 v3 versionId=2137048719374176257；slx_content_version v1 is_current=0 / v2 is_current=1 / 下线后均 0，remark「首次发布」与 snapshot_json 方案名落库；App 首页金刚区 6 → 7（universities,rankings,cases,majors,lectures,solutions,ai；solutions title=解决方案 order=6）→ 6 → 7。
  - T2 科研讲座：讲座一 id=2137048719520976897（时长 2700→3000、播放 15→20、publishedAt 2026-12-20T10:00:00+08:00 保留、versionId 2137048719793606658）；讲座二 id=2137048719843938305 未传 publishedAt，发布自动补 2026-12-27T12:51:33.919+08:00（versionId 2137048719877492738）；App 首页 lectures 由 1 条 → 2 条（讲座一 -4 排第 1）→ 3 条（讲座二 -5 → 讲座一 -4 → 种子 1）→ 讲座二下线回 2 条；universityId 过滤用老师 ID 命中 0（列隔离）。
  - T3 话题：新建 id=2137048720057847809（isOfficial=true、isRecommended=false、sort=90、draft）；重名/改名冲突均 40903；enable→published；recommend(sort=5)→true/5；unrecommend→false；top→sort 0；untop→sort 3；disable→offline；enable→published。
  - T4 搜索热词：PUT 后库存 12 条（墨尔本大学、留学礼包 offline，其余 10 条 published）；App global 返回 [新加坡国立大学（示例）,悉尼大学,香港大学,哥伦比亚大学,教育学硕士]，mall []，community [澳洲留学,申请经验,待删除热词（示例）]；PUT 删除待删除热词后 11 条、其余 11 个 id 不变；恢复原始 8 条后 id 与初始一致、App global/mall/首页 hotKeywords 回到种子；旧 expectedUpdatedAt 40902。
  - T5 DB 复核（日志末尾）：sp=0 / lecture=1 / topic=2 / hot=8（published=8） / content_version=0；EVD008 前缀行 0；「示例」热词 0。
  - 已知偏差（如实记录）：App /app/home 与 /app/search/hot 直接读内容主表 status='published'，不读 slx_content_version 快照，因此已发布对象被编辑后 App 即时可见（content_version 只做版本审计）；@RepeatSubmit 5 秒内同 URL+同参数重复成功提交会被拦截，脚本对写用例采用不同 body（remark/description 等）区分。
result: 通过（接口层；不作为三端原生 UI 验收结论，MATRIX 对应行仍为「未执行」）
artifacts:
  - docs/99-assets/evidence/EVD-008-TC-admin-content-ops-verification.log
  - docs/99-assets/evidence/EVD-008-admin-content-ops-verify.py
---

# EVD-008 — 管理端内容运营后台（服务方案 / 科研讲座 / 话题 / 搜索热词）→ App 可见性闭环（19 个 op，接口层）

- 被测模块：`shanliuxue-admin/backend/ruoyi-modules/ruoyi-system`（新增 1 个工具类 `ShlxContentSupport` + 4 个 Service `ShlxServicePlanService` / `ShlxLectureService` / `ShlxTopicService` / `ShlxHotSearchService` + 4 个 Controller `ShlxServicePlanController` / `ShlxLectureController` / `ShlxTopicController` / `ShlxHotSearchController`）
- 执行记录：[EVD-008-TC-admin-content-ops-verification.log](./EVD-008-TC-admin-content-ops-verification.log) ｜ 可重放脚本：[EVD-008-admin-content-ops-verify.py](./EVD-008-admin-content-ops-verify.py)
- 当前结论：**接口层全链路 125 条断言全部通过（exit=0）**；这是 AI 自研自验的阶段证据，不等同于 `TC-003` / `TC-004` 2.0.0 的三端原生（iOS / Android / HarmonyOS）验收，因此未把 `MATRIX.csv` 任何行改为「通过」。

## 1. 闭环路径（管理端配置 → 发布 → App 首页 / 搜索可见 → 下线 → 清理）

| 步骤 | 角色 | 接口（x-api-id） | 结果 |
|---|---|---|---|
| T0 门禁 | 未登录 / admin | `GET /shlx/service-plans` → `POST /auth/login`（加密登录） | 通过（未登录 40101；admin 登录 200） |
| T1 服务方案 | 内容运营 | `API-SERVICE-PLAN-LIST` / `-CREATE` / `-GET` / `-UPDATE` / `-PUBLISH` / `-OFFLINE`（6 op，`content:plan:view/edit/publish`） | 通过（草稿→发布 v1/v2→下线→再发布 v3；App 首页金刚区 6→7→6→7 项） |
| T2 科研讲座 | 内容运营 | `API-LECTURE-LIST` / `-CREATE` / `-GET` / `-UPDATE` / `-PUBLISH` / `-OFFLINE`（6 op，`content:lecture:view/edit/publish`） | 通过（发布写版本并补 published_at；App 首页科研讲座 1→2→3→2 条） |
| T3 话题 | 内容审核员 | `API-TOPIC-LIST` / `-CREATE` / `-GET` / `-UPDATE` / `-RECOMMEND`（5 op，`ugc:topic:view/edit`） | 通过（重名 40903；enable/recommend/unrecommend/top/untop/disable 动作语义全部生效） |
| T4 搜索热词 | 内容运营 | `API-HOT-SEARCH-GET` / `-UPDATE`（2 op，`content:hot:view/edit`） | 通过（全量覆盖 12 条→删 1 条 11 条→恢复 8 条；App 热搜 global/community/mall 与首页 hotKeywords 同步，时间窗与停用生效） |
| T5 清理与复核 | — | 数据库直查（pymysql） | 通过（服务方案 0 / 讲座 1 / 话题 2 / 热词 8 全 published / content_version 0） |

## 2. 本轮新增接口（19 个 operation）

| 模块 | 路径 | x-api-id | 说明 |
|---|---|---|---|
| 服务方案 | `GET /shlx/service-plans` | API-SERVICE-PLAN-LIST | 分页列表（keyword/countryCode/applyStage/status，sortBy∈sort\|createdAt\|updatedAt，page/pageSize 1–100）；返回 TableDataInfo |
| 服务方案 | `POST /shlx/service-plans` | API-SERVICE-PLAN-CREATE | 新建（name 必填≤200、priceMin/priceMax 两位小数字符串且 max≥min、includedServices string[]、sort 默认 0）；返回 ContentWriteResult{id,status:draft,updatedAt} |
| 服务方案 | `GET /shlx/service-plans/{id}` | API-SERVICE-PLAN-GET | 详情（price 输出为两位小数字符串，不含 40401） |
| 服务方案 | `PUT /shlx/service-plans/{id}` | API-SERVICE-PLAN-UPDATE | 全量更新，保留当前 status，updatedAt 前进 |
| 服务方案 | `POST /shlx/service-plans/{id}/publish` | API-SERVICE-PLAN-PUBLISH | 发布：expectedUpdatedAt 并发校验（40902）；写 slx_content_version（biz_type=service_plan，version_no 递增，旧 is_current=0，snapshot_json+remark）；返回 {id,status:published,versionId,versionNo,updatedAt} |
| 服务方案 | `POST /shlx/service-plans/{id}/offline` | API-SERVICE-PLAN-OFFLINE | 下线：仅 published 可下线（否则 40901）；版本 is_current 全 0；返回 {id,status:offline,updatedAt} |
| 科研讲座 | `GET /shlx/lectures` | API-LECTURE-LIST | 分页列表（keyword/universityId/teacherId/status/publishedFrom/publishedTo，sortBy∈sort\|publishedAt\|playCount\|createdAt\|updatedAt）；universityId/teacherId 用 `json_contains` 过滤 JSON 数组 |
| 科研讲座 | `POST /shlx/lectures` | API-LECTURE-CREATE | 新建（title≤200 必填、durationSeconds≥0 必填、playCount≥0 默认 0、universityIds/teacherIds 数字数组、publishedAt 可空、sort 默认 0） |
| 科研讲座 | `GET /shlx/lectures/{id}` | API-LECTURE-GET | 详情（universityIds/teacherIds 回显为字符串数组；不存在 40401） |
| 科研讲座 | `PUT /shlx/lectures/{id}` | API-LECTURE-UPDATE | 全量更新，保留 status |
| 科研讲座 | `POST /shlx/lectures/{id}/publish` | API-LECTURE-PUBLISH | 发布：expectedUpdatedAt 40902；published_at 为空则写当前时间；写 slx_content_version（biz_type=lecture） |
| 科研讲座 | `POST /shlx/lectures/{id}/offline` | API-LECTURE-OFFLINE | 下线：仅 published 可下线（40901）；版本 is_current 全 0 |
| 话题 | `GET /shlx/topics` | API-TOPIC-LIST | 分页列表（keyword/status/isOfficial/isRecommended，sortBy∈sort\|createdAt\|updatedAt\|browseCount\|postCount） |
| 话题 | `POST /shlx/topics` | API-TOPIC-CREATE | 新建（name≤100 唯一，重名 40903；description≤500；isOfficial/isRecommended 默认 false；status=draft） |
| 话题 | `GET /shlx/topics/{id}` | API-TOPIC-GET | 详情（含 browseCount/postCount/coverFileId；不存在 40401） |
| 话题 | `PUT /shlx/topics/{id}` | API-TOPIC-UPDATE | 全量更新（改名冲突 40903） |
| 话题 | `POST /shlx/topics/{id}/recommend` | API-TOPIC-RECOMMEND | action∈recommend/unrecommend/top/untop/disable/enable；top→sort=当前最小-1，untop→当前最大+1；disable→offline，enable→published；可选 sort/remark/expectedUpdatedAt（40902） |
| 搜索热词 | `GET /shlx/hot-searches` | API-HOT-SEARCH-GET | 可选 scene（global/community/mall，非法 40001）；返回 {items[{id,scene,keyword,sort,status:enabled/disabled,startAt,endAt,createdAt,updatedAt}],updatedAt} |
| 搜索热词 | `PUT /shlx/hot-searches` | API-HOT-SEARCH-UPDATE | 全量覆盖（带 id 更新、无 id 新增、未出现删除；items 非数组 40001；id 不存在 40401；id 重复 40001；scene 非法 40001；startAt>endAt 40001；status 缺省 enabled；expectedUpdatedAt 40902）；管理端 enabled↔库内 published、disabled↔offline，与 App `/app/search/hot` 只读 published 且时间窗内口径一致 |

> 状态约定：内容表 status ∈ draft/published/offline；`slx_content_version.biz_type` 使用 `service_plan` / `lecture`；话题没有独立 publish op，enable 只改 status 不写 content_version；时间统一 `LocalDateTime.now().truncatedTo(MILLIS)` 输出 `ISO_OFFSET_DATE_TIME`（+08:00）。

## 3. 覆盖的 SC / 接口层结论（MATRIX 不改）

| TC | SC | 接口层已验证要点 | MATRIX 仍为 |
|---|---|---|---|
| TC-061 | SC-061 | 服务方案 CRUD + 发布/下线 + 版本号递增/is_current 切换 + 并发 40902；App 首页金刚区「解决方案」入口随已上架方案出现/隐藏（6↔7 项） | 未执行（三端 UI 未建；直接访问入口接口返回 40401/隐藏标识的 App 侧接口未做） |
| TC-062 | SC-062 | 讲座创建（时长/简介/相关院校/相关老师/排序）、发布写版本并补 published_at、下线、时间窗与 JSON 数组过滤；App 首页科研讲座区块 1→2→3→2 条且按 sort 排序（视频/封面文件 ID 预留，FILE 上传未接） | 未执行（三端 UI 与讲座详情页未建；视频上传/播放未接） |
| TC-064 | SC-064 | 话题维护简介/封面（coverFileId 字段）/是否官方/推荐/排序；recommend/unrecommend/top/untop/disable/enable 全动作；重名 40903（帖子加精 API-POST-FEATURE 不在本轮范围） | 未执行（帖子加精未做、三端 UI 未建） |
| TC-080 | SC-080 | 搜索热词 global/community/mall 三场景全量覆盖配置、排序、停用、生效时间窗（已过期/未开始不展示）、唯一 updatedAt 并发保护；App 热搜三场景与首页热词同步（「大家都在测院校」/闪留学热点不在本轮范围） | 未执行（三端 UI 未建；热点/大家都在测院校未做） |

> 结论：管理端内容运营（服务方案/科研讲座/话题/搜索热词）已能支撑「后台配置 → 发布 → App 首页/搜索按配置呈现 → 下线隐藏」的接口层运营闭环；管理端 `/shlx/**` 累计新增 19 个 op（前四切片 55 个 `/app/**` op 不变）；**不更改 MATRIX 任何行**（仍 通过 3 / 未执行 191）。

## 4. 自验过程中发现并修复的问题

| # | 问题 | 处理 | 复验 |
|---|---|---|---|
| 1 | 脚本原断言未登录返回 `code == 401`，实际 sa-token 统一返回 `40101`「未登录或令牌无效」 | 修正断言接受 `401 / 40101`（产品行为一致，按框架口径） | `[01]` PASS |
| 2 | 脚本初版用「删除种子热词 1501 墨尔本大学」验证全量覆盖删除语义，恢复原始 8 条时把 1501 的 id 带回导致 40401（全量覆盖 API 无法给已删行恢复原 id） | 改为：种子行只做停用（disabled），新增临时热词「待删除热词（示例）」后第二批 PUT 移除它来验证物理删除，恢复原始 8 条保留原 id | `[107]–[121]` PASS |
| 3 | 首次试跑中途异常退出，残留 EVD008 服务方案/讲座/话题与版本行；且一次手工清理 SQL 条件误删了种子热词行 | 脚本头部加入 EVD008 前缀预清理（可重放）；种子热词按 `shlx_app_seed.sql` 原样恢复 8 条（原 id），并在复核区断言 8 条全 published | DB 复核 `[123]–[125]` PASS |
| 4 | 全量覆盖 PUT 携带旧 `expectedUpdatedAt` 会被误拦为重复提交（@RepeatSubmit 5 秒内同 URL+同参数） | 验证脚本每次成功写使用不同 body（remark/expectedUpdatedAt 变化），并在 EVD 中记录该约束 | 各写用例 PASS |

> #1–#4 均为脚本与自验数据问题，未发现产品代码缺陷。已知偏差（不隐瞒）：App 端读取内容主表 `status='published'` 而非 `slx_content_version` 快照 —— 已发布对象在后台被编辑后（仍为 published）App 即时可见，版本快照仅作审计；话题 enable 不写 content_version；内容运营写操作通过 `@Log` 统一落 `sys_oper_log`（标题「搜索热词配置」等，本次自验产生的成功/失败操作记录保留在操作日志表，属审计留痕，未清理）。

## 5. 未覆盖 / 待办（不夸大）

- 三端原生 UI 工程（iOS / Android / HarmonyOS）仍未建：本轮未做任何 UI 验收。
- FIELDS-003 组（内容数据源/专业/榜单/案例 25 op）与 FIELDS-004 的 `ugc-hot-spots` / `rate-hot-universities` 未实现；Banner 无数据源/无 API；`slx_service_plan` 仅管理端接口、App 侧无列表/详情接口；帖子加精 `API-POST-FEATURE` 未做。
- 文件上传（FILE-001/002）与签名 URL 未接：讲座封面 `coverFileId`、视频 `videoFileId`、话题 `coverFileId` 仅存 ID 回显 null；`shlx_content_version` 快照目前被 App 忽略（见 §4 已知偏差）；话题无 publish op（enable 不写 `slx_content_version`）；`slx_content_version` 仅对服务方案与科研讲座生效。
- `MATRIX.csv` 仍为 通过 3 / 未执行 191；READINESS-003 仍为「开发已获授权、自主验收未就绪」；本轮改动未做 git commit / PR（用户未要求）。
- 测试数据为本地联调种子（墨尔本大学、悉尼大学、香港大学、哥伦比亚大学、陈立、周岚、林同学等均为示例）。