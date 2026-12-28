---
project_id: shanliuxue
doc_id: EVD-013
doc_type: EVD
spec_version: 1.0.0
status: 已记录
owner: 验证执行
updated_at: 2026-12-28
changelog:
  - 1.0.0 | 2026-12-28 | 首次登记第十切片 S10：App 社区 13 个 op（COMM-001..013：帖子流/详情/发布/编辑/评论列表/发表评论/点赞收藏/城市/话题页/关注话题/热点/举报/下架申诉）接口层全链路验证证据
evd_id: EVD-013
tc_id: TC-153 / TC-154 / TC-155 / TC-156 / TC-157 / TC-158（含 COMM-004/005/006/007/010/011/012 补充接口层验证；非三端 UI 验收，MATRIX 对应行仍为「未执行」）
sc_id: SC-139 / SC-140 / SC-141 / SC-142 / SC-143 / SC-144
req_id: REQ-APP-050 / 051 / 052 / 053 / 054 / 055
commit: 42b2b97fe8b04fa5527dafd9e9c3852ecfa51ecf + 2026-12-28 工作区未提交改动
environment: local macOS arm64; OpenJDK 21.0.11; MySQL 8 shanliuxue_admin (租户 000000); Redis 127.0.0.1:6379 db2; API base http://127.0.0.1:8086
executed_at: 2026-12-28T23:47:55+08:00
executor: lead (AI)
steps: |
  1. 代码：新建 AppCommunityService / AppCommunityController，覆盖 /app/community/** 13 个端点（COMM-001..013）
  2. 种子：shlx_app_seed.sql 末尾追加 S10 段 slx_ugc_hot_spot 3 行（2601 澳洲留学申请季开启 / 98.6万 / 1701，2602 QS 2026 排名发布 / 76.2万 / 1702，2603 香港大学硕士申请经验 / 52.4万 / 1701），已执行入库
  3. 构建与启动：mvn -q -f shanliuxue-admin/backend/pom.xml -DskipTests -pl ruoyi-admin -am package；java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8086（约 10s 就绪，/app/bootstrap 200）
  4. 运行：PYTHONPATH=/tmp/pylib python3 docs/99-assets/evidence/EVD-013-app-community-verify.py http://127.0.0.1:8086
  5. 复核数据库：slx_post / slx_comment / slx_report / slx_appeal / slx_app_interaction / slx_app_follow / slx_topic / slx_ugc_hot_spot / slx_hot_search / slx_app_user
expected: |
  T1 COMM-008/011：城市页游客可读，currentCity=null、hotCities 7 个（含墨尔本）、cities 23 个（name/pinyin，北京 beijing 起）；
     热点页返回 hotSearches（已发布热搜词）与 hotSpots 3 条（title/heat/topicId 映射话题 1701/1702）。
  T2 COMM-001：tab=discover/follow/city/topic/university，非法 tab 400、university 不存在 404、topic 缺 topicId 400；
     discover 仅 published 按 is_featured desc/like_count desc/published_at desc；city 匹配城市名（新帖 locationName=墨尔本）；
     topic 命中帖子 topic_ids 含该话题；follow 未登录为空、登录按关注作者与关注话题过滤；分页 items/hasMore/nextCursor/total。
  T3 COMM-002：详情含正文/images/mentions/locationName/universityId/removedReason/canAppeal 及 comments 首屏（一级评论含最多 5 条楼中楼）；
     非 published 仅作者可见（他人 404）；不存在/非法 id 404。
  T4 COMM-003：登录 + Idempotency-Key 必填；标题/分类/话题/院校不合规 400；中文分类映射 PREPARE/MAJOR/HOBBY/GOSSIP；
     成功后 status=published、review_status=pending、contentStatus=UNDER_REVIEW（先发后审）、publishedAt 非空、话题 post_count+1；同幂等键重试返回同 postId 且不重复入库。
  T5 COMM-004：仅作者（非作者 403、不存在 404）；仅 published/draft 可编辑；分类非法 400；未传字段保持原值。
  T6 COMM-005/006：评论列表一级评论按 like_count desc/create_time asc 并挂 replies；发表评论需登录、内容 1–500、parentCommentId 必须同帖 published（否则 400）；
     回复一级评论 parentCommentId=根评论、replyToUserId=被回复者；回复楼中楼展平到根评论并记录被回复者；slx_post.comment_count 同步 +1。
  T7 COMM-007：登录；liked/favorited/followingAuthor 可单独或组合设置，点赞/收藏经 slx_app_interaction 幂等并同步 like_count/favorite_count；
     关注作者写 slx_app_follow(USER)；重复点赞不叠加；取消后计数回落；返回 {liked,favorited,followingAuthor,likeCount,favoriteCount}。
  T8 COMM-009/010：话题页 published 否则 404；返回 topicId/name/intro/viewCount(browse_count 自增 +1)/postCount(实际统计)/followCount/following/posts；
     sort=综合/最新/最热 + limit/cursor 分页；关注接口需登录、following 必填（400）、话题不存在 404、幂等、取关回落。
  T9 COMM-012：登录；targetType∈POST/COMMENT/USER/TOPIC、reason∈SPAM/FALSE_INFO/INFRINGEMENT/HARASSMENT/OTHER（非法 400）；目标不存在 404；
     成功写 slx_report(status=pending, description=detail) 且同举报人对同一对象 pending 重复举报返回原 reportId。
  T10 COMM-013：登录；targetType∈POST/COMMENT（非法 400）、理由 1–500（空 400）、对象不存在 404、非作者 403；
     未下架 400（当前状态无需申诉）、已有申诉处理中 400、下架超 7 天 400；
     下架帖作者可见 contentStatus=REMOVED + removedReason + canAppeal=true，他人 404；申诉成功写 slx_appeal(pending) 并置目标状态 appeal_pending，详情 contentStatus=APPEAL_PENDING、canAppeal=false。
  T11 清理：按本次创建 userId/临时 postId 精确删除评论、举报、申诉、互动、关注、发帖、用户，恢复话题 1701/1702 的 browse_count/post_count 与 Redis 幂等键，DB 计数回到清理前基线。
actual: |
  81 条断言全部 PASS（exit=0），断言明细见日志 [01]–[81]。
  关键结果：
  - T1 城市：hotCities 7、cities 23（{"name":"北京","pinyin":"beijing"} 起，含墨尔本 melbourne）、currentCity=null；热点 hotSearches 8 个热词（含墨尔本大学/悉尼大学/香港大学/哥伦比亚大学），
    hotSpots 3 条：澳洲留学申请季开启/98.6万/1701、QS 2026 排名发布/76.2万/1702、香港大学硕士申请经验/52.4万/1701。
  - T2 帖子流：游客 discover 2 条种子帖 [1751, 1752]、total=2；1751 摘要 authorName=林同学、likeCount=12、commentCount=3、favoriteCount=2、category=PREPARE、topicTags=[澳洲留学]、
    contentStatus=PUBLISHED、liked/favorited=false；limit=1 分页 hasMore=true/nextCursor=1，第二页 1752 hasMore=false/nextCursor=null；
    tab=university&universityId=101→[1751]，999999→404，非法 tab→400；发布后 tab=city&city=墨尔本 命中新帖，tab=topic&topicId=1701→[新帖,1751]，
    缺 topicId 400，未关注 tab=follow 为空。
  - T3/T4 详情与发布：1751 详情正文含「从语言考试到递交申请」、images=[]、mentions=[]、locationName=null、universityId=101、removedReason=null、canAppeal=false、comments=[]；
    999/abc→404。发布接口未登录 401、缺 Idempotency-Key 400、空标题 400、非法分类 400、未知话题 400、未知院校 400；
    成功返回新 postId，contentStatus=UNDER_REVIEW、category=PREPARE、locationName/region=墨尔本、universityId=101、topicTags=[澳洲留学]、mentions=[uid2]、authorId=uid1；
    DB status=published/review_status=pending/topic_ids 含 1701/mention_user_ids 含 uid2/location_json 含墨尔本/city_code=墨尔本/university_id=101；同幂等键重试同 postId、DB 仍 1 条；话题 1701 post_count 1→2。
  - T5 编辑：不存在 404、非作者 403、非法分类 400；作者改标题/正文/分类相关专业→MAJOR/地点悉尼成功，region 同步悉尼，未传 topicIds 保持 [澳洲留学]。
  - T6 评论：新帖评论空列表 total=0；未登录 401、空内容 400、帖子不存在 404、parent 不存在 400；
    用户2 发一级评论成功（authorName=闪友…、images=[]、likeCount=0、liked=false、contentStatus=UNDER_REVIEW）；作者回复一级评论 parentCommentId=根评论、replyToUserId=uid2、replyToName=nick2；
    用户2 回复楼中楼归并到根评论、replyToUserId=uid1、replyToName=nick1；列表 1 条一级评论 + 2 条楼中楼（顺序 作者→用户2）；详情 comments 1 条含 2 楼中楼、commentCount=3 与 DB 一致。
  - T7 互动：未登录 401、不存在 404；用户2 点赞+收藏+关注作者 → liked/favorited/followingAuthor=true、likeCount=1、favoriteCount=1；重复点赞幂等仍 1；登录态详情回显 liked/favorited=true；
    作者点赞 likeCount=2；用户2 取消 → likeCount=1、favoriteCount=0、followingAuthor=false。
  - T8 话题：用户2 关注话题 1701 → following=true、followerCount=1，重复关注仍 1，tab=follow 返回 [新帖,1751]；话题页游客：name=澳洲留学、intro 非空、viewCount=121(browse 120+1)、postCount=2、followCount=1、following=false、posts=[1751,新帖]（1751 置顶优先）；
    sort=最新→[新帖,1751]；sort=最热&limit=1→[1751]、hasMore=true、nextCursor=1、total=2；登录态 following=true；999→404；关注未登录 401、缺 following 400、话题不存在 404、取关 followerCount=0。
  - T9 举报：未登录 401、非法类型 400、非法原因 400、不存在 404；举报帖子成功 reportId 落库 pending/description=疑似广告；重复举报返回同 reportId；举报评论/用户/话题均成功且各自生成 reportId。
  - T10 申诉：未登录 401、非法类型 400、空理由 400、不存在 404、未下架 400「当前状态无需申诉」；DB 置 removed + machine_result_json 后非作者 403；
    作者详情 REMOVED/removedReason=包含违规广告/canAppeal=true/appealDeadlineAt 非空，他人 404；申诉成功写 slx_appeal(pending)、帖 status=appeal_pending；重复申诉 400「已有申诉正在处理中」；
    申诉中详情 APPEAL_PENDING/canAppeal=false；另一帖置 removed 且 update_time 8 天前 → 申诉 400「已超过 7 天申诉期限」。
  - T11 清理后基线：user 18、post 2、comment 0、report 0、appeal 0、topic_browse 120、topic_post 1、hot_spot 3，与清理前完全一致。
  - 自验中修复：发帖写入的 topic_ids 为字符串数组（JSON 字符串），与种子数值数组口径不一致导致 json_contains 匹配不到；已把关注话题流/话题帖流/话题页三处查询改为
    `json_contains(p.topic_ids, ?) or json_contains(p.topic_ids, json_quote(?))` 兼容两种写法，重打包重启后 81/81 通过。
result: |
  接口层自验 PASS（81/81 断言）。范围仅接口/DB 层，不代表三端原生 UI 验收；MATRIX.csv 对应行未改，仍为「未执行」，不宣称自主验收通过。
artifacts:
  - docs/99-assets/evidence/EVD-013-App社区帖子评论互动举报申诉闭环.md
  - docs/99-assets/evidence/EVD-013-TC-app-community-verification.log
  - docs/99-assets/evidence/EVD-013-app-community-verify.py
---

# EVD-013 · App 社区（S10，13 个 op）接口层自验

## 1. 范围

| 分组 | op | 接口 |
|---|---|---|
| 帖子流 | COMM-001 | `GET /app/community/posts`（discover/follow/city/topic/university） |
| 帖子详情 | COMM-002 | `GET /app/community/posts/{postId}`（含评论首屏、下架/申诉状态） |
| 发帖/编辑 | COMM-003/004 | `POST /app/community/posts`（幂等键）、`PATCH /app/community/posts/{postId}` |
| 评论 | COMM-005/006 | `GET/POST /app/community/posts/{postId}/comments`（楼中楼） |
| 互动 | COMM-007 | `PUT /app/community/posts/{postId}/reaction`（点赞/收藏/关注作者） |
| 城市/话题 | COMM-008/009/010 | `GET /app/community/cities`、`GET /app/community/topics/{topicId}`、`PUT .../follow` |
| 热点/治理 | COMM-011/012/013 | `GET /app/community/hot`、`POST /app/community/reports`、`POST /app/community/appeals` |

回链：REQ-APP-050..055 / SC-139..144 / TC-153..158（接口层补充验证 COMM-004/005/006/007/010/011/012）。

## 2. 口径

- `contentStatus`：`removed/taken_down/offline → REMOVED`；`appeal_pending → APPEAL_PENDING`；`restored → RESTORED`；`published + review approved → PUBLISHED`；其余（含 pending/draft）→ `UNDER_REVIEW`。
- 先发后审：发帖写 `status=published, review_status=pending`，公开流可见且 contentStatus=UNDER_REVIEW。
- 申诉期限 7 天：从 `update_time`（兜底 `create_time`）起算；下架帖仅作者可见，他人 404。
- 举报去重：同一举报人对同一 `targetType + targetId` 存在 `pending` 记录时返回原 reportId。

## 3. 自验过程与修复

- 首轮 74/81：①热搜种子为 8 个词，断言口径修正；②发表评论响应不含 `replies` 字段，断言口径修正；③**代码缺陷**：发帖 `topic_ids` 存字符串数组，话题流/关注流/话题页用 `json_contains(p.topic_ids, '<id>')` 只匹配数值数组导致新帖不出现。
  修复：三处查询改为同时兼容数值与字符串元素（`or json_contains(p.topic_ids, json_quote(?))`），重打包重启后 81/81 PASS。
- 测试数据全部清理，DB 基线复核一致（user 18 / post 2 / comment 0 / report 0 / appeal 0 / 话题 1701 browse 120 post 1 / ugc_hot_spot 3）。

## 4. 未覆盖 / 待办

- 三端原生 UI 未建，MATRIX 对应行保持「未执行」。
- 管理端社区内容审核/举报处置/申诉复核接口（后续管理端切片）未实现；图片上传在社区发帖中的真实文件链路仅验证了空数组，待文件与社区联调用例补齐。
- 待继续：S11 汇款（4 op）、S12 商城/购物车/订单/优惠券（17 op）、S13 AI（6 op）、S14 翻译（6 op），以及管理端 236 op。