---
project_id: shanliuxue
doc_id: EVD-007
doc_type: EVD
spec_version: 1.0.0
status: 已记录
owner: 验证执行
updated_at: 2026-12-27
changelog:
  - 1.0.0 | 2026-12-27 | 首次登记学生侧「我的选校 / 收藏 / 关注 / 搜索 / 首页」闭环（SCHOOL-001..005、ME-007/008/009/011/014、TEACHER-003、SEARCH-001/002、HOME-001 共 14 个 op）接口层验证证据
evd_id: EVD-007
tc_id: TC-109 / TC-110 / TC-118 / TC-144 / TC-145 / TC-164 / TC-165（接口层，非三端 UI 验收）
sc_id: SC-095 / SC-096 / SC-104 / SC-130 / SC-131 / SC-150 / SC-151
req_id: REQ-APP-006 / 007 / 015 / 041 / 042 / 061 / 062
commit: 42b2b97fe8b04fa5527dafd9e9c3852ecfa51ecf + 2026-12-27 工作区未提交改动
environment: local macOS arm64; OpenJDK 21.0.11; MySQL 8 shanliuxue_admin (租户 000000); Redis 127.0.0.1:6379 db2; API base http://127.0.0.1:8086（8085 被本机 aiep-focus-admin 进程占用，沿用 8086）
executed_at: 2026-12-27T12:05:59+08:00
executor: lead (AI)
steps: |
  1. 构建：cd shanliuxue-admin/backend && mvn -q -DskipTests -pl ruoyi-admin -am package
  2. 启动：java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8086
  3. 种子：scripts/sql/shlx_app_seed.sql 追加 S11–S14（热门搜索 8 条、专业 2 条、成功案例 2 条、话题 2 条、帖子 2 条、科研讲座 1 条、排名榜单 1 条 + 4 条名次）
  4. 运行：PYTHONPATH=/tmp/pylib python3 docs/99-assets/evidence/EVD-007-app-student-discover-verify.py http://127.0.0.1:8086（脚本全文随附）
  5. 复核数据库：slx_app_school_choice / slx_app_interaction / slx_app_follow / slx_hot_search / slx_major / slx_global_case / slx_topic / slx_post / slx_lecture / slx_ranking_board / slx_ranking_board_item / slx_university（结果追加在日志末尾）
expected: |
  T0 身份门禁：游客访问选校 / 收藏 / 关注 401；未选身份访问选校 40311「请先选择学生身份」；选 UNDERGRADUATE 后可用；教育从业者身份访问选校 40311。
  T1 我的选校：列表初始空；缺 universityId / 非法档位 / 不存在院校（404）被拒；添加墨尔本大学（SPRINT）、悉尼大学（CORE）、香港大学（无档位）、哥伦比亚大学（SAFETY）成功且回显 worldRank/regionRank/chosenCount；重复添加幂等同 itemId；total=4；limit 分页与 cursor 正确；设置档位成功、非法档位/缺 tier 400、不存在 item 404；跨用户对比/改/删 404；两所对比返回左右院校详情与 7 行（worldRank/regionRank/acceptanceRate/totalCostUsd/tuitionUsd/accommodationUsd/livingUsd）；缺参/同项 400；删除成功且重复删除 404；选校达 20 所后再添加 42215。
  T2 我的收藏：初始空（加选校不自动收藏）；非法 kind 400、对象不存在 404；六类各收藏 1（院校/专业/案例/名师/帖子/话题）total=6、倒序；kind 过滤正确；limit=2 分页 hasMore/nextCursor 正确；重复收藏 savedAt 不变；取消收藏成功且重复取消幂等；kind=post 归 0 后可重新收藏。
  T3 关注：初始空；非法 type 400；关注林同学 following=true followerCount=1、重复幂等、关注自己 400、不存在 404、缺 following 400；following 列表含林同学且 phoneMasked/emailMasked 为 null；粉丝列表含新用户；取关 false/0 可再关注；关注名师陈立 followerCount=1、重复幂等；名师主页 following=true/followerCount=1；非名师/不存在 404；following 列表 2 条且名师条目 teacherCertStatus=APPROVED、followerCount=1；取关后主页同步 false/0；/app/me/summary followingCount=2、followerCount=0。
  T4 搜索：热搜 global 5 条 / community 2 条 / mall 1 条、非法 scene 400；q 缺失/空白/超 50 字 400、非法 scope 400；「墨尔本大学」院校 1、帖子 2（含已收藏帖 favorited=true）、totals.case=1；「教育学」totals.major=1/case=1/post=1；scope=university 仅院校数组；scope=teacher「陈立」followerCount=1；scope=community「申请经验」命中 1751；scope=case 仅 totals；无结果全 0；游客可搜「香港大学」。
  T5 首页：游客默认 HIGH_SCHOOL，9 个区块按 order 1..9，banner 隐藏、其余可见；搜索区占位文案 + 5 个热门词；高中生双卡=院校库+成功案例、金刚区 6 项顺序 universities→rankings→cases→majors→lectures→ai（未上架服务方案隐藏 solutions）；UNDERGRADUATE/OVERSEAS_STUDENT 双卡=院校库+学分转化、金刚区 universities→majors→rankings→lectures→cases→ai；EMPLOYED 双卡=院校库+学历提升；非法 identity 400；登录后以服务端身份为准；unreadCount 与 /app/messages/unread-summary.total 一致；热门排名 1 条、热门院校 4（墨尔本在首）、推荐案例 2、科研讲座 1。
actual: |
  107 条断言全部 PASS（exit=0），断言明细见日志 [01]–[107]。
  关键结果：随机新号 137****5045（userId 2137037249844371458）→ 选身份 UNDERGRADUATE → 加选校：墨尔本大学 item 2137037250276384769（SPRINT）/ 悉尼大学 2137037250322522113（CORE）/ 香港大学 2137037250347687937（无档位→改 SAFETY）/ 哥伦比亚大学 2137037250372853762（SAFETY，随后删除）；墨尔本 vs 悉尼对比 7 行：worldRank 13/18、regionRank 1/2、acceptanceRate 10%-25% vs 12%-28%、totalCostUsd 60000-80000 vs 58000-78000、tuitionUsd 35000-45000 vs 33000-45000、accommodationUsd 15000-25000 vs 14000-24000、livingUsd 12000-20000 vs 12000-20000；临时插入 17 条选校使总数达 20 后再添加返回 42215「选校数量已达上限（20）」，断言后清理临时数据。
  收藏：六类各 1 条（university 9000000000000000101 / major 9000000000000001601 / case 9000000000000001651 / teacher 9000000000000000201 / post 9000000000000001751 / topic 9000000000000001701）total=6；重复收藏 savedAt 一致（2026-12-27T12:05:59.5+08:00）；取消 post 后 total=0 再收藏恢复。
  关注：关注林同学（9000000000000000301）followerCount=1、关注陈立（9000000000000000201）followerCount=1，名师主页同源显示 following=true / followerCount=1；following 列表 2 条（林同学 + 陈立 teacherCertStatus=APPROVED followerCount=1）；/app/me/summary followingCount=2、followerCount=0。
  搜索：热搜 global 5（墨尔本大学/悉尼大学/香港大学/哥伦比亚大学/教育学硕士）、community 2、mall 1；q=墨尔本大学 totals.university=1/post=2/case=1，帖子 1751 favorited=true；q=陈立（scope=teacher）teacherId=陈立 followerCount=1；q=申请经验（scope=community）命中 1751（topicTags=澳洲留学、authorName=林同学）；游客 q=香港大学命中 1。
  首页：游客默认 HIGH_SCHOOL 9 区块 order 1..9、banner visible=false、kingkong 6 项（solutions 无已上架服务方案时隐藏）；UNDERGRADUATE/OVERSEAS_STUDENT 双卡 universities+credit-transfer、EMPLOYED 双卡 universities+degree-upgrade；已实名种子学生首页 identity=UNDERGRADUATE、unreadCount=1 与 /app/messages/unread-summary.total=1 一致。
  DB 核查（日志末尾）：自验清理临时账号互动数据后 slx_app_school_choice=0 / slx_app_interaction=0 / slx_app_follow=0；种子 slx_hot_search=8（community 2 / global 5 / mall 1）、slx_major=2、slx_global_case=2、slx_topic=2、slx_post=2、slx_lecture=1、slx_ranking_board=1、slx_ranking_board_item=4、slx_university=4；临时院校 930000000000000999 已删除；种子学生关注 0、种子老师 201 粉丝 0。
result: 通过（接口层；不作为三端原生 UI 验收结论，MATRIX 对应行仍为「未执行」）
artifacts:
  - docs/99-assets/evidence/EVD-007-TC-app-student-discover-verification.log
  - docs/99-assets/evidence/EVD-007-app-student-discover-verify.py
---

# EVD-007 — 学生侧「发现 → 选校 → 收藏 / 关注 → 我的」闭环（SCHOOL-001..005 + ME-007/008/009/011/014 + TEACHER-003 + SEARCH-001/002 + HOME-001，接口层）

- 被测模块：`shanliuxue-admin/backend/ruoyi-modules/ruoyi-shlx-app`（App 端新增 14 个 `/app/**` 端点，3 个 Service 新建 + `AppContentService` 小改 + 4 个 Controller 新建）
- 执行记录：[EVD-007-TC-app-student-discover-verification.log](./EVD-007-TC-app-student-discover-verification.log) ｜ 可重放脚本：[EVD-007-app-student-discover-verify.py](./EVD-007-app-student-discover-verify.py)
- 当前结论：**接口层全链路 107 条断言全部通过**；这是 AI 自研自验的阶段证据，不等同于 `TC-003` / `TC-004` 2.0.0 的三端原生（iOS / Android / HarmonyOS）验收，因此未把 `MATRIX.csv` 的 App 行改为「通过」。

## 1. 闭环路径（新号 → 选身份 → 选校/对比 → 收藏/关注 → 搜索 → 首页，全程无预置个人数据）

| 步骤 | 角色 | 接口（x-api-id） | 结果 |
|---|---|---|---|
| T0 身份门禁 | 新号 / 学生 / 教育从业者 | `API-APP-ME-003` PUT /app/me/identity → `API-APP-SCHOOL-001`、`API-APP-ME-007`、`API-APP-ME-011` | 通过（游客 401；未选身份/教育从业者 40311） |
| T1 我的选校 | 学生 | `API-APP-SCHOOL-002` 添加（校验/幂等/上限 20→42215）、`API-APP-SCHOOL-001` 列表分页、`API-APP-SCHOOL-003` 设档位、`API-APP-SCHOOL-005` 两所对比（7 维度）、`API-APP-SCHOOL-004` 删除 | 通过（跨用户 404） |
| T2 我的收藏 | 学生 | `API-APP-ME-008` 六类收藏（院校/专业/案例/名师/帖子/话题，幂等）、`API-APP-ME-007` 列表（kind 过滤 + 游标分页）、`API-APP-ME-009` 取消收藏（幂等） | 通过 |
| T3 关注 | 学生 | `API-APP-ME-014` 关注/取关用户、`API-APP-TEACHER-003` 关注/取关名师、`API-APP-ME-011` 关注/粉丝列表、`API-APP-TEACHER-002` 名师主页同步、`API-APP-ME-001` 我的摘要计数 | 通过（关注自己 400、不存在 404、不回显手机/邮箱） |
| T4 搜索发现 | 学生 / 游客 | `API-APP-SEARCH-002` 热门搜索三场景、`API-APP-SEARCH-001` 综合搜索（院校/名师/圈子）与 scope 过滤、空结果、游客可用 | 通过 |
| T5 首页 | 游客 / 学生 | `API-APP-HOME-001` 9 区块顺序与可见性、双卡按身份（Q2）、金刚区固定入口按身份排序（Q3，无已上架服务方案时隐藏 solutions）、未读数与消息汇总一致 | 通过 |

## 2. 本轮新增接口（14 个 operation）

| 模块 | 路径 | x-api-id | 说明 |
|---|---|---|---|
| 我的选校 | `GET /app/me/school-list` | API-APP-SCHOOL-001 | 本人选校列表（游标=offset，默认 20、上限 50，total=本人选校总数），按加入时间倒序；行带 worldRank/regionRank/logoUrl（当前恒 null）/tier/chosenCount/addedAt |
| 我的选校 | `POST /app/me/school-list` | API-APP-SCHOOL-002 | 添加院校（published 且存在，否则 404；tier 可空或 SPRINT/CORE/SAFETY，否则 400）；已存在幂等返回原条目（带 tier 则更新）；超过 20 条返回 42215 |
| 我的选校 | `PATCH /app/me/school-list/{itemId}` | API-APP-SCHOOL-003 | 设置档位 SPRINT/CORE/SAFETY；缺/非法 tier 400；非本人 404 |
| 我的选校 | `DELETE /app/me/school-list/{itemId}` | API-APP-SCHOOL-004 | 删除本人选校项；非本人/不存在 404 |
| 我的选校 | `GET /app/me/school-list/compare` | API-APP-SCHOOL-005 | 固定 2 所对比（均为本人选校项，否则 404；同一所/缺参 400）；返回左右院校详情（不计 browse_count）与 7 行对比：worldRank/regionRank/acceptanceRate/totalCostUsd/tuitionUsd/accommodationUsd/livingUsd（取自 master 招生面板，缺失为 null） |
| 我的收藏 | `GET /app/me/collections` | API-APP-ME-007 | 六类收藏（university/major/case/teacher/post/topic），kind 可选过滤（非法 400），limit 默认 20 上限 50，输出 {items,nextCursor,hasMore,total}，item{kind,targetId,title,subtitle,imageUrl:null,savedAt} |
| 我的收藏 | `PUT /app/me/collections/{kind}/{targetId}` | API-APP-ME-008 | 收藏目标（必须存在且已发布，否则 404）；重复收藏幂等返回原 savedAt（时间按毫秒截断与 datetime(3) 对齐） |
| 我的收藏 | `DELETE /app/me/collections/{kind}/{targetId}` | API-APP-ME-009 | 取消收藏，幂等 ack {success,message:"已取消收藏"} |
| 我的关注 | `GET /app/me/follows` | API-APP-ME-011 | type=following（默认，含用户与名师）| followers（target_type=USER 且 target_id=本人）；列表项不回显手机/邮箱（恒 null），带 teacherCertStatus 子查询 |
| 我的关注 | `PUT /app/users/{userId}/follow` | API-APP-ME-014 | following 必填（布尔或 "true"/"false"/1/0，否则 400）；不能关注自己 400；目标不存在/非 normal 404；返回 {following,followerCount} |
| 名师关注 | `PUT /app/teachers/{teacherId}/follow` | API-APP-TEACHER-003 | 关注/取关认证名师（非认证老师或不存在 404）；计数口径 target_type='teacher'，与名师主页 followerCount 一致 |
| 搜索 | `GET /app/search/hot` | API-APP-SEARCH-002 | 场景 global（默认）/community/mall（非法 400），取 status=published 且时间窗内，limit 20，item{keyword,heat:null,kind:scene} |
| 搜索 | `GET /app/search` | API-APP-SEARCH-001 | q 必填（空白或超 50 字 400）；scope=all（默认，返回 universities/teachers/posts 与前 10 条）| university|teacher|community|case（只返回对应数组，limit 默认 20）；totals 含 university/teacher/post/major/case/program/mall；LIKE 转义 %_；仅帖子/名师使用互动态。游客可用 |
| 首页 | `GET /app/home` | API-APP-HOME-001 | 访客可用（可用 ?identity= 指定，非法 400，默认 HIGH_SCHOOL）；已登录以服务端身份为准；返回 {identity,generatedAt,blocks(9,order 1..9),unreadCount}；banner 无数据源 visible=false；kingkong 固定 7 入口按身份排序，无已上架服务方案时隐藏 solutions；搜索区带 5 个 global 热词 |

> 状态约定：内容表 status='published'；`slx_app_follow` 中用户关注 target_type='USER'、名师关注 target_type='teacher'（小写，与名师主页计数一致）；`slx_app_interaction` 中 action_type='FAVORITE'、target_type 为 kind 小写；x-access student 校验沿用 `AppBookingService` 口径（未选身份或 EDUCATOR → 40311「请先选择学生身份」）。

## 3. 覆盖的 SC / 接口层结论（MATRIX 不改）

| TC | SC | 接口层已验证要点 | MATRIX 仍为 |
|---|---|---|---|
| TC-109 | SC-095 | 首页 9 区块顺序与可见性、可配置条数（热门院校 4/推荐案例 3/讲座 3）、无内容隐藏（banner 隐藏、solutions 隐藏）、未读消息数 | 未执行（首页 UI 配置表/三端 UI 未建） |
| TC-110 | SC-096 | 首页双卡按身份：高中→院校库+成功案例；大学生/留学生→院校库+学分转化；在职/其他→院校库+学历提升；登录以服务端身份为准；游客可用 identity 预览 | 未执行（三端 UI 未建；研究生身份卡位未含在接口枚举） |
| TC-118 | SC-104 | 选校添加/档位/删除/上限 20/两所对比 7 维度、加入选校不自动收藏、对比仅限本人选校项 | 未执行（三端 UI 未建、选校详情页底部操作 UI 未建） |
| TC-144 | SC-130 | 热门搜索三场景（global/community/mall）、综合搜索聚合院校/名师/圈子、scope 过滤、关键词校验、空结果、游客可用 | 未执行（三端 UI 未建） |
| TC-145 | SC-131 | 搜索列表项字段（院校排名/名师 followerCount/帖子 authorName+topicTags+favorited）、LIKE 特殊字符转义 | 未执行（三端 UI 未建） |
| TC-164 | SC-150 | 我的收藏六类（university/major/case/teacher/post/topic）、幂等收藏/取消、按 kind 过滤、分页 | 未执行（三端 UI 未建） |
| TC-165 | SC-151 | 我的选校标签（SPRINT/CORE/SAFETY）与对比；关注/粉丝列表与名师关注计数同步；我的摘要 followingCount/followerCount | 未执行（三端 UI 未建） |

> 结论：接口层已能支撑「新号 → 选学生身份 → 选校/对比 → 收藏/关注 → 搜索发现 → 首页按身份呈现」的学生侧完整业务闭环；累计 App `/app/**` x-api-id **55 个**（19+12+10+14）；**不更改 MATRIX 任何行**（仍 通过 3 / 未执行 191）。

## 4. 自验过程中发现并修复的问题

| # | 问题 | 修复 | 复验 |
|---|---|---|---|
| 1 | `AppInteractionService.collect` 返回的 `savedAt` 为 `LocalDateTime.now()`（含微秒），落库为 `datetime(3)`；重复收藏幂等读库返回毫秒值，两次 `savedAt` 不一致 | 收藏时间 `LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS)` 后再入库与返回 | 重复收藏 savedAt 完全一致（`[42]` PASS） |
| 2 | `AppInteractionService.publicUserSummary` 的 `followerCount` 只统计 `target_type='USER'` 的关注，名师被关注记为 `target_type='teacher'` 导致关注列表里名师 `followerCount=0`，与名师主页 `followerCount=1` 不一致 | 粉丝数统计改为 `target_type in ('USER','teacher')`（同一 uid 只会是其一） | 关注列表名师条目 followerCount=1、搜索名师 followerCount=1（`[73][91]` PASS） |
| 3 | 验证脚本上限用例临时 ID 写成 `9300000000000000001`（超出 BIGINT 有符号上限）→ `Out of range value for column 'university_id'` | 改用 18 位临时 ID `9300000000000000xx`，并在 `finally` 清理临时院校与 17 条临时选校 | 42215 用例 PASS（`[35]`） |
| 4 | 验证脚本上限用例只插 16 条临时选校，实际总数 19 未到上限 | 临时选校改为 17 条（3 真实 + 17 = 20） | `[35][36]` PASS |
| 5 | 验证脚本对 PATCH 缺 tier 的提示语断言为「档位」，实际返回 400「请选择选校标签」 | 修正脚本断言口径为「选校标签」 | `[21]` PASS |
| 6 | 验证脚本原假定搜索「申请经验」命中 1752 帖，实际按契约只检索标题/正文：仅 1751 标题命中（1752 只在正文未含该词），totals.post=1 | 修正脚本断言为命中 1751（topicTags=澳洲留学、authorName=林同学） | `[92]` PASS |
| 7 | 前两轮失败运行留下的随机账号关注行导致粉丝数断言漂移（1→2），脚本不可重跑 | 脚本头部与结尾清理 `id > 2000000000000000000` 临时账号的 follow/interaction/school_choice 行（保留种子数据） | 复跑 107 条全绿，DB 复核残留 0 |

> #1、#2 为产品缺陷（时间精度与跨端点计数口径不一致），已在 `AppInteractionService` 修复并重建重启 8086 后复验；其余为脚本/自查问题。

## 5. 未覆盖 / 待办（不夸大）

- 三端原生 UI 工程（iOS / Android / HarmonyOS）仍未建：本轮未做任何 UI 验收；首页 banner 无数据源（`slx_banner` 为空 → banner 区块 visible=false）；`slx_service_plan` 无已上架数据 → 金刚区固定 7 入口中「解决方案」被隐藏（实际返回 6 项）；`logoUrl` / `imageUrl` / `coverUrl` 恒为 null（文件上传 FILE-001/002 与签名 URL 未接）。
- `SEARCH-001` 的 SearchResult schema 只带 universities/teachers/posts 数组：`major` / `case` / `program` / `mall` 仅提供 totals 计数，无对应结果数组；`hot_search.heat` 契约 nullable 未落热值。
- 关注/粉丝列表分页与摘要计数目前只覆盖用户与名师（`USER` + `teacher`）；圈子/话题关注态、粉丝通知、互关标识未做。
- 首页区块的「可配置开关/条数」（REQ-APP-006）当前为代码内置默认（院校 4 / 案例 3 / 讲座 3），未接 `slx_app_config` 配置下发。
- API-002 其余约 97 个 operation 未实现（一键/密码登录、找回密码、协议、关于、注销、账号密码、商城/订单/积分、社区发帖/评论/点赞、讲座报名、案例/专业库/排名榜/招生项目/服务方案、学分转化、AI 小闪、翻译、邀请、推送设备、汇款等）；管理端 App 内容运营后台（热搜/专业/案例/话题/讲座/排名维护）未建。
- `MATRIX.csv` 仍为 通过 3 / 未执行 191；READINESS-003 仍为「开发已获授权、自主验收未就绪」；本轮改动未做 git commit / PR（用户未要求）。
- 测试数据为本地联调种子（墨尔本大学、悉尼大学、香港大学、哥伦比亚大学、陈立、周岚、林同学等均为示例）。