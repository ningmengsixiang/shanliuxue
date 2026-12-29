---
project_id: shanliuxue
doc_id: DEV-BACKLOG-001
doc_type: SELFCHECK
spec_version: 1.17.0
status: 草稿
owner: lead (AI)
updated_at: 2026-12-29
changelog:
  - 1.17.0 | 2026-12-30 | 首页小兔/hero 比例与首页按钮显示整改（EVD-026）：H5+Android 首屏几何对齐设计稿；H5 双卡/排名牌/案例徽标修复；Android 双卡底图/5 宫格/排名牌/气泡防截断；Pixel 4 + H5 真机/页面复核；剩余不变：iOS/HarmonyOS 运行态、首页讲座仅 1 条种子、MATRIX 3/191
  - 1.16.0 | 2026-12-29 | 修复 Android 首页小兔 GIF 静帧（ImageDecoder+AnimatedImageDrawable 循环）；真机 10 帧 10 状态验证；EVD-025 10/11；城市弹窗文案；剩余不变：iOS/HarmonyOS 运行态、App 图库选图人工复验、MATRIX 3/191
  - 1.15.0 | 2026-12-29 | 真机复验并修复 5 项缺陷（圈子 Tab 滚动/封面一致性/发布页全屏/文案/发现排序）；种子 1751–1758 绑定 8 个真实 fileId 封面；EVD-025 9 张截图；剩余：iOS/HarmonyOS 运行态、App 图库选图人工复验、MATRIX 3/191
  - 1.14.0 | 2026-12-29 | 整改首页小闪动态、双卡图标（透明高清素材）、四端小兔形象；Android 圈子上真实发现/关注/济宁/商城/全屏发布/草稿箱/图片上传/关注/加购；后端同城 city_code 推导 + 种子帖/作者/关注/话题；剩余：Pixel 4 ADB 断开待真机截图复验、iOS/HarmonyOS 运行态未测、MATRIX 仍 3/191
  - 1.13.0 | 2026-12-29 | Android 按 H5/设计稿全量重做并 Pixel 4 真机逐页验收（EVD-024，24 组截图）；修复帖子正文 body/评论计数/订单状态中文；新增 68 个 H5 素材；剩余缺口：名师详情/预约表单未在 Android 实现、token 自动续期、社区发帖实际提交验证、iOS/HarmonyOS 运行态、MATRIX 3/191
  - 1.12.0 | 2026-12-29 | Android 真机 Pixel 4 安装启动成功；登录页新增可编辑服务地址（默认局域网 172.16.30.94:8086），Web 无网络下用 adb reverse 完成学生核心页面真机穿测；EVD-023；iOS/HarmonyOS 运行态未测，MATRIX 仍 3/191
  - 1.11.0 | 2026-12-29 | 三端原生工程创建（iOS 10 Swift+xcodeproj 构建成功；Android Kotlin+Compose 离线构建成功 APK 6.8M；HarmonyOS Stage 工程 14 ets/2189 行静态校验通过，未编译）；角色穿测脚本 29/29 PASS，管理端 30 Tab E2E FAILS=0；EVD-022；剩余：三端运行态 UI 穿测环境、第三方真实适配器、生产发布配置、MATRIX 3/191
  - 1.10.0 | 2026-12-29 | 上线阻塞项 1/2 完成：H5 49 路由接真实 `/app/**`（EVD-020 9/9 真实 E2E PASS + 106 项 Mock 回归）；管理端 Vben 新增 6 个 `/shlx/**` 业务页（看板 + 5 域 30 Tab + UGC 审核）真实联调（6/6 浏览器 E2E PASS）；剩余：三端原生、第三方适配器、生产发布配置、MATRIX 3/191
  - 1.0.0 | 2026-12-28 | 首次全量盘点：App 未实现 84 op（7 切片 S8–S14）、管理端未实现 236 op（按域分组）、三端原生工程与验收缺口；已实现 71 App op + 47 管理端 op
  - 1.1.0 | 2026-12-28 | S8 账户/协议/积分/设备 19 op 已实现并通过接口层自验（EVD-011，107 条断言 PASS）：App 已实现 90/155、未实现 65（6 切片 S9–S14）；管理端 47/283、未实现 236 不变
  - 1.2.0 | 2026-12-28 | S9 院校/排名/专业/学分转化/测试 19 op 已实现并通过接口层自验（EVD-012，111 条断言 PASS）：App 已实现 109/155、未实现 46（5 切片 S10–S14）；管理端 47/283、未实现 236 不变
  - 1.3.0 | 2026-12-28 | S10 社区 13 op 已实现并通过接口层自验（EVD-013，81 条断言 PASS）：App 已实现 122/155、未实现 33（4 切片 S11–S14）；管理端 47/283、未实现 236 不变
  - 1.4.0 | 2026-12-28 | S11 汇款 4 op 已实现并通过接口层自验（EVD-014，50 条断言 PASS）：App 已实现 126/155、未实现 29（3 切片 S12–S14）；管理端 47/283、未实现 236 不变
  - 1.5.0 | 2026-12-28 | S12 商城交易 17 op 已实现并通过接口层自验（EVD-015，102 条断言 PASS）：App 已实现 143/155、未实现 12（2 切片 S13 AI 6 + S14 翻译 6）；管理端 47/283、未实现 236 不变
  - 1.8.0 | 2026-12-29 | 管理端 UGC 审核域 S16 22 op 已实现并通过接口层自验（EVD-018，35 条断言 PASS）：管理端 84/283、未实现 199；App 155/155 不变
  - 1.7.0 | 2026-12-29 | 管理端基础域 S15 认证 7 + 看板 3 + 用户 5 共 15 op 已实现并通过接口层自验（EVD-017，25 条断言 PASS）：管理端 62/283、未实现 221；App 155/155 不变
  - 1.6.0 | 2026-12-28 | S13 AI 小闪 6 op + S14 翻译 6 op 已实现并通过接口层自验（EVD-016，92 条断言 PASS）：App 已实现 155/155、未实现 0（S8–S14 全部完成）；管理端 47/283、未实现 236 不变
  - 1.9.0 | 2026-12-29 | 管理端剩余 199 op 全部实现并通过接口层全量自验（EVD-019，202 条断言 PASS）；管理端 283/283 op 接口层实现完成，未实现 0；App 155/155；剩余为 H5 真 API、管理端前端业务页、三端原生与第三方适配器
---

# DEV-BACKLOG-001 — 闪留学待开发全量清单（截至 2026-12-28，EVD-016 之后）

> 口径：以 `docs/02-design/API-002-app.yaml`（155 op）与 `docs/02-design/API-001.yaml`（283 op）为契约真源，逐条对比 `ruoyi-shlx-app` / `ruoyi-system` 已落地 Controller 路由得出；接口层已有证据见 `docs/99-assets/evidence/EVD-004..EVD-016`。**本清单只列「尚未开发」与「开发完成但未做验收」项，不改 `MATRIX.csv`，不构成验收结论。**

## 0. 总览

| 层 | 契约总量 | 已实现（接口层，EVD-004..016） | 未实现 | 说明 |
|---|---|---|---|---|
| App 端（API-002-app 2.0.0） | 155 | 155（含 2 个自建签名直传/读取端点） | 0 | S8–S14 全部完成（S13 AI、S14 翻译见 EVD-016） |
| 管理端（API-001 1.2.0） | 283 | 283（接口层，EVD-004..019） | 0 | 12 个域 A1–A12 全部有路由实现 |
| 三端原生 App（iOS / Android / HarmonyOS） | 3 端 | 3 端工程与源码完成（iOS/Android 构建通过；HarmonyOS 静态校验，未编译） | 运行态 UI 穿测待环境 | 源码/构建完成 ≠ UI 验收；EVD-022 |
| 验收矩阵 MATRIX.csv | 194 行 | 通过 3 | 未执行 191 | 无 EVD 证据行 191；三端 UI 未建 |

## 1. App 端未实现 0 op（S13 AI / S14 翻译 已于 2026-12-28 完成并自验 EVD-016；以下 S13/S14 明细保留为历史盘点记录）

### S8 — App 账户与公共支撑补齐（登录方式/协议/关于/注销/他人主页/支付密码/积分签到/设备/邀请）（19 op）— ✅ 已实现（EVD-011，2026-12-28，107 条断言 PASS；以下列表仅作追溯，不计入未实现）

| x-api-id | 方法 | 路径 | 摘要 | x-access |
|---|---|---|---|---|
| API-APP-AUTH-003 | POST | `/app/auth/password-login` | 账号密码登录 | guest |
| API-APP-AUTH-004 | POST | `/app/auth/one-click-login` | 运营商一键登录 | guest |
| API-APP-AUTH-005 | POST | `/app/auth/password-reset` | 找回并重置密码（验证码） | guest |
| API-APP-AUTH-008 | PUT | `/app/me/password` | 修改登录密码 | logged_in |
| API-APP-LEGAL-001 | GET | `/app/agreements` | 当前生效协议/隐私政策列表 | guest |
| API-APP-LEGAL-002 | GET | `/app/agreements/{agreementCode}` | 协议正文（当前生效版本） | guest |
| API-APP-LEGAL-003 | POST | `/app/agreements/consents` | 记录用户同意协议版本 | logged_in |
| API-APP-ABOUT-001 | GET | `/app/about` | 关于我们、版本号与协议入口 | guest |
| API-APP-ME-006 | POST | `/app/me/deletion` | 申请账号注销（二次确认，7 天冷静期） | logged_in |
| API-APP-ME-010 | GET | `/app/users/{userId}` | 他人/本人主页（公开资料、动态、档案） | guest,logged_in |
| API-APP-ME-012 | PUT | `/app/me/payment-password` | 设置/修改支付密码（先验原密码） | logged_in |
| API-APP-ME-013 | POST | `/app/me/payment-password/reset` | 找回支付密码（手机验证码） | logged_in |
| API-APP-POINTS-001 | GET | `/app/me/points` | 我的积分、签到状态与每日任务 | logged_in |
| API-APP-POINTS-002 | POST | `/app/me/checkins` | 今日签到（7 日奖励） | logged_in |
| API-APP-POINTS-003 | POST | `/app/me/tasks/{taskId}/claim` | 领取每日任务奖励 | logged_in |
| API-APP-POINTS-004 | GET | `/app/me/points/ledger` | 积分流水 | logged_in |
| API-APP-MSG-005 | POST | `/app/devices` | 登记推送设备 token | logged_in |
| API-APP-MSG-006 | DELETE | `/app/devices/{deviceId}` | 解除推送设备 | logged_in |
| API-APP-INVITE-001 | GET | `/app/invitations/config` | 邀请好友活动配置（未配置不开放） | logged_in |

### S9 — App 院校/排名/专业/学分转化/录取率测试/其他测试（19 op）— ✅ 已实现（EVD-012，2026-12-28，111 条断言 PASS；以下列表仅作追溯，不计入未实现）

| x-api-id | 方法 | 路径 | 摘要 | x-access |
|---|---|---|---|---|
| API-APP-UNIV-003 | GET | `/app/universities/{universityId}/faculties` | 院校院系列表与计数 | guest |
| API-APP-UNIV-004 | GET | `/app/faculties/{facultyId}` | 院系详情（本科/硕士/博士项目） | guest |
| API-APP-UNIV-005 | GET | `/app/leagues` | 院校联盟列表（常春藤/罗素/U15） | guest |
| API-APP-UNIV-006 | GET | `/app/leagues/{leagueId}` | 联盟详情与成员院校 | guest |
| API-APP-UNIV-007 | GET | `/app/universities/{universityId}/discussions` | 院校讨论列表（与圈子同一内容池） | guest |
| API-APP-UNIV-008 | GET | `/app/universities/{universityId}/teachers` | 院校关联名师列表 | guest |
| API-APP-RANK-001 | GET | `/app/ranking-boards` | 排名榜单列表（搜索/筛选） | guest |
| API-APP-RANK-002 | GET | `/app/ranking-boards/{boardId}` | 榜单详情（简介 + 名次列表） | guest |
| API-APP-MAJOR-001 | GET | `/app/majors` | 专业库列表（学科分类/搜索） | guest |
| API-APP-MAJOR-002 | GET | `/app/majors/{majorId}` | 专业详情（简介/院校项目/圈子/案例） | guest |
| API-APP-CT-001 | GET | `/app/credit-transfer/projects` | 学分转化项目列表（国家/专业/排序） | guest |
| API-APP-CT-002 | GET | `/app/credit-transfer/projects/{projectId}` | 学分转化项目详情 | guest |
| API-APP-LEAD-001 | POST | `/app/leads` | 提交留资表单（学分转化/服务方案） | logged_in |
| API-APP-RATE-001 | GET | `/app/rate-tests/entry` | 录取率测试入口（播报/参与人数/热门院校） | guest |
| API-APP-RATE-005 | GET | `/app/rate-tests/records/{recordId}/share` | 脱敏分享内容（无姓名与成绩明细） | student |
| API-APP-OTHER-001 | GET | `/app/other-tests` | 其他测试列表（学历提升/移民评估） | student |
| API-APP-OTHER-002 | GET | `/app/other-tests/{testId}/questions` | 其他测试题目（进度/选项） | student |
| API-APP-OTHER-003 | POST | `/app/other-tests/{testId}/submissions` | 提交其他测试答案并出结果 | student |
| API-APP-OTHER-004 | GET | `/app/other-tests/records/{recordId}` | 其他测试结果记录 | student |

### S10 — App 社区（帖子流/详情/发布/评论/点赞收藏/城市/话题/热点/举报/申诉）（13 op）— ✅ 已实现（EVD-013，2026-12-28，81 条断言 PASS；以下列表仅作追溯，不计入未实现）

| x-api-id | 方法 | 路径 | 摘要 | x-access |
|---|---|---|---|---|
| API-APP-COMM-001 | GET | `/app/community/posts` | 圈子发现/关注/城市/话题/院校帖子流 | guest,logged_in |
| API-APP-COMM-002 | GET | `/app/community/posts/{postId}` | 帖子详情（含评论首屏） | guest,logged_in |
| API-APP-COMM-003 | POST | `/app/community/posts` | 发布帖子/院校讨论（先发后审） | logged_in |
| API-APP-COMM-004 | PATCH | `/app/community/posts/{postId}` | 编辑帖子/草稿（仅作者） | logged_in |
| API-APP-COMM-005 | GET | `/app/community/posts/{postId}/comments` | 帖子评论列表（含楼中楼） | guest,logged_in |
| API-APP-COMM-006 | POST | `/app/community/posts/{postId}/comments` | 发表评论/回复（@、图片） | logged_in |
| API-APP-COMM-007 | PUT | `/app/community/posts/{postId}/reaction` | 点赞/收藏帖子 | logged_in |
| API-APP-COMM-008 | GET | `/app/community/cities` | 城市定位页（热门/字母索引） | guest |
| API-APP-COMM-009 | GET | `/app/community/topics/{topicId}` | 话题页（简介/排序/帖子） | guest |
| API-APP-COMM-010 | PUT | `/app/community/topics/{topicId}/follow` | 关注/取关话题 | logged_in |
| API-APP-COMM-011 | GET | `/app/community/hot` | 闪留学热点与热门搜索 | guest |
| API-APP-COMM-012 | POST | `/app/community/reports` | 举报帖子/评论/用户 | logged_in |
| API-APP-COMM-013 | POST | `/app/community/appeals` | 违规下架申诉（7 天内） | logged_in |

### S11 — App 汇款（指引/收款账户/提交凭证/记录/详情）（4 op）— ✅ 已实现（EVD-014，2026-12-28，50 条断言 PASS；以下列表仅作追溯，不计入未实现）

| x-api-id | 方法 | 路径 | 摘要 | x-access |
|---|---|---|---|---|
| API-APP-REMIT-001 | GET | `/app/remittance/overview` | 汇款指引/收款账户（无启用账户 → 40401） | student_realname |
| API-APP-REMIT-002 | POST | `/app/remittance/records` | 提交汇款凭证（线下转账后） | student_realname |
| API-APP-REMIT-003 | GET | `/app/remittance/records` | 我的汇款记录 | student_realname |
| API-APP-REMIT-004 | GET | `/app/remittance/records/{recordId}` | 汇款记录详情（状态/驳回原因） | student_realname |

### S12 — App 商城交易（商城首页/商品详情/足迹/购物车/订单预览创建支付列表详情取消确认评价/优惠券）（17 op）

| x-api-id | 方法 | 路径 | 摘要 | x-access |
|---|---|---|---|---|
| API-APP-MALL-001 | GET | `/app/mall/home` | 商城首页（人气商品/角标/搜索入口） | logged_in |
| API-APP-MALL-002 | GET | `/app/mall/goods/{goodsId}` | 商品详情（积分价/现金价/详情） | logged_in |
| API-APP-MALL-003 | GET | `/app/mall/footprints` | 我的足迹 | logged_in |
| API-APP-CART-001 | GET | `/app/cart` | 购物车 | logged_in |
| API-APP-CART-002 | POST | `/app/cart/items` | 加入购物车/加购 | logged_in |
| API-APP-CART-003 | PATCH | `/app/cart/items/{itemId}` | 购物车数量增减/选中 | logged_in |
| API-APP-CART-004 | DELETE | `/app/cart/items/{itemId}` | 移除购物车条目 | logged_in |
| API-APP-ORDER-001 | POST | `/app/orders/preview` | 确认订单预览（金额明细/可用券/积分） | logged_in |
| API-APP-ORDER-002 | POST | `/app/orders` | 创建订单（现金支付或积分兑换） | logged_in |
| API-APP-ORDER-003 | POST | `/app/orders/{orderId}/pay` | 发起/确认支付（微信/支付宝/积分兑换） | logged_in |
| API-APP-ORDER-004 | GET | `/app/orders` | 我的订单列表（状态 Tab） | logged_in |
| API-APP-ORDER-005 | GET | `/app/orders/{orderId}` | 订单详情（状态机/倒计时/操作） | logged_in |
| API-APP-ORDER-006 | POST | `/app/orders/{orderId}/cancel` | 取消待付款订单 | logged_in |
| API-APP-ORDER-007 | POST | `/app/orders/{orderId}/confirm` | 确认收货（待收货） | logged_in |
| API-APP-ORDER-008 | POST | `/app/orders/{orderId}/evaluate` | 评价已完成订单 | logged_in |
| API-APP-COUPON-001 | GET | `/app/coupons` | 我的优惠券（未使用/已使用/已失效） | logged_in |
| API-APP-COUPON-002 | POST | `/app/coupons/{couponId}/claim` | 领取优惠券 | logged_in |

### S13 — App AI 小闪（首页/会话列表/新建/消息列表/发送消息/删除会话）（6 op）

| x-api-id | 方法 | 路径 | 摘要 | x-access |
|---|---|---|---|---|
| API-APP-AI-001 | GET | `/app/ai/home` | AI 小闪首页（额度/快捷提问/推荐院校） | logged_in |
| API-APP-AI-002 | GET | `/app/ai/sessions` | AI 会话历史列表 | logged_in |
| API-APP-AI-003 | POST | `/app/ai/sessions` | 新建 AI 会话 | logged_in |
| API-APP-AI-004 | GET | `/app/ai/sessions/{sessionId}/messages` | AI 会话消息列表（额度） | logged_in |
| API-APP-AI-005 | POST | `/app/ai/sessions/{sessionId}/messages` | 发送 AI 消息（服务端内容安全/扣额度） | logged_in |
| API-APP-AI-006 | DELETE | `/app/ai/sessions/{sessionId}` | 删除 AI 会话 | logged_in |

### S14 — App 翻译（配置/文本翻译/OCR/历史/单条删除/清空）（6 op）

| x-api-id | 方法 | 路径 | 摘要 | x-access |
|---|---|---|---|---|
| API-APP-TRANS-001 | GET | `/app/translations/config` | 翻译语言/场景配置（中英互译） | logged_in |
| API-APP-TRANS-002 | POST | `/app/translations` | 文本翻译（服务端代理第三方） | logged_in |
| API-APP-TRANS-003 | POST | `/app/translations/ocr` | 拍照 OCR 翻译（上传 fileId） | logged_in |
| API-APP-TRANS-004 | GET | `/app/translations/history` | 翻译历史（服务端保留 30 天） | logged_in |
| API-APP-TRANS-005 | DELETE | `/app/translations/{translationId}` | 删除单条翻译历史 | logged_in |
| API-APP-TRANS-006 | DELETE | `/app/translations/history` | 清空翻译历史 | logged_in |

> 复核：S13–S14 合计 12 op，已于 2026-12-28 全部实现并自验（EVD-016）；App 契约 155/155 已实现，未实现 0 op（S8–S14 均已完成，见 EVD-011..EVD-016）。当前剩余：管理端 236 op + 三端原生工程。

## 2. 管理端未实现 236 op（按 `/shlx/*` 域分组）

| 域 | 未实现 op 数 | 对应契约前缀 |
|---|---|---|
| shlx/auth | 7 | `/shlx/auth` |
| shlx/dashboard | 3 | `/shlx/dashboard` |
| shlx/users | 5 | `/shlx/users` |
| shlx/universities | 17 | `/shlx/universities` |
| shlx/content-sources | 4 | `/shlx/content-sources` |
| shlx/leagues | 4 | `/shlx/leagues` |
| shlx/majors | 7 | `/shlx/majors` |
| shlx/ranking-boards | 7 | `/shlx/ranking-boards` |
| shlx/cases | 5 | `/shlx/cases` |
| shlx/enrollment-projects | 6 | `/shlx/enrollment-projects` |
| shlx/institutions | 4 | `/shlx/institutions` |
| shlx/credit-projects | 6 | `/shlx/credit-projects` |
| shlx/credit-intro-pages | 2 | `/shlx/credit-intro-pages` |
| shlx/ugc-hot-spots | 2 | `/shlx/ugc-hot-spots` |
| shlx/rate-hot-universities | 2 | `/shlx/rate-hot-universities` |
| shlx/posts | 5 | `/shlx/posts` |
| shlx/comments | 2 | `/shlx/comments` |
| shlx/discussions | 2 | `/shlx/discussions` |
| shlx/sensitive-words | 6 | `/shlx/sensitive-words` |
| shlx/reports | 3 | `/shlx/reports` |
| shlx/appeals | 2 | `/shlx/appeals` |
| shlx/ugc | 1 | `/shlx/ugc` |
| shlx/rate-rules | 10 | `/shlx/rate-rules` |
| shlx/rate-tests | 2 | `/shlx/rate-tests` |
| shlx/other-tests | 9 | `/shlx/other-tests` |
| shlx/ai | 5 | `/shlx/ai` |
| shlx/translation | 2 | `/shlx/translation` |
| shlx/appointments | 5 | `/shlx/appointments` |
| shlx/leads | 5 | `/shlx/leads` |
| shlx/goods | 8 | `/shlx/goods` |
| shlx/orders | 6 | `/shlx/orders` |
| shlx/after-sales | 4 | `/shlx/after-sales` |
| shlx/coupon-templates | 6 | `/shlx/coupon-templates` |
| shlx/coupons | 2 | `/shlx/coupons` |
| shlx/points | 6 | `/shlx/points` |
| shlx/remittance-accounts | 5 | `/shlx/remittance-accounts` |
| shlx/remittances | 5 | `/shlx/remittances` |
| shlx/message-templates | 5 | `/shlx/message-templates` |
| shlx/push-tasks | 5 | `/shlx/push-tasks` |
| shlx/message-records | 1 | `/shlx/message-records` |
| shlx/customer-service | 2 | `/shlx/customer-service` |
| shlx/agreements | 3 | `/shlx/agreements` |
| shlx/app-config | 13 | `/shlx/app-config` |
| shlx/analytics | 10 | `/shlx/analytics` |
| shlx/sys | 15 | `/shlx/sys` |

### shlx/auth（7 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-AUTH-CODE | GET | `/shlx/auth/code` | 获取登录图形验证码（公开） |
| API-AUTH-LOGIN | POST | `/shlx/auth/login` | 账号密码登录（加密请求体），返回 snake_case 令牌字段 |
| API-AUTH-REFRESH | POST | `/shlx/auth/refresh` | 使用 refresh_token 换取新令牌（轮换） |
| API-AUTH-LOGOUT | POST | `/shlx/auth/logout` | 退出登录，当前会话失效 |
| API-AUTH-ME | GET | `/shlx/auth/me` | 当前账号、角色与权限码 |
| API-AUTH-OTP-SEND | POST | `/shlx/auth/otp/send` | 发送敏感操作验证码 |
| API-AUTH-OTP-VERIFY | POST | `/shlx/auth/otp/verify` | 校验验证码并返回 sensitive_token |

### shlx/dashboard（3 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-DASHBOARD-TODOS | GET | `/shlx/dashboard/todos` | 角色化待办汇总 |
| API-DASHBOARD-OVERVIEW | GET | `/shlx/dashboard/overview` | 概览指标 |
| API-DASHBOARD-FUNNEL | GET | `/shlx/dashboard/funnel` | 转化漏斗 |

### shlx/users（5 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-USER-LIST | GET | `/shlx/users` | 用户列表（筛选、搜索、分页） |
| API-USER-GET | GET | `/shlx/users/{id}` | 用户详情 360 |
| API-USER-STATUS-UPDATE | POST | `/shlx/users/{id}/status` | 禁言、封禁、解除 |
| API-USER-LOGS-LIST | GET | `/shlx/users/{id}/logs` | 用户状态变更与后台操作记录 |
| API-USER-CANCELLATION-LIST | GET | `/shlx/users/cancellations` | 账号注销申请列表（只读） |

### shlx/universities（17 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-UNIVERSITY-LIST | GET | `/shlx/universities` | 院校列表（含草稿） |
| API-UNIVERSITY-CREATE | POST | `/shlx/universities` | 新建院校草稿 |
| API-UNIVERSITY-GET | GET | `/shlx/universities/{id}` | 院校详情（含草稿） |
| API-UNIVERSITY-UPDATE | PUT | `/shlx/universities/{id}` | 编辑院校草稿 |
| API-UNIVERSITY-PUBLISH | POST | `/shlx/universities/{id}/publish` | 发布院校 |
| API-UNIVERSITY-OFFLINE | POST | `/shlx/universities/{id}/offline` | 下线院校 |
| API-UNIVERSITY-IMPORT | POST | `/shlx/universities/import` | 批量导入院校（须携带已授权 source_id） |
| API-UNIVERSITY-EXPORT | POST | `/shlx/universities/export` | 导出院校 |
| API-UNIVERSITY-RANKING-SAVE | PUT | `/shlx/universities/{id}/rankings` | 保存三源排名（可空） |
| API-UNIVERSITY-ADMISSIONS-GET | GET | `/shlx/universities/{id}/admissions` | 查询院校招生面板（本科/研究生） |
| API-UNIVERSITY-ADMISSIONS-SAVE | PUT | `/shlx/universities/{id}/admissions` | 保存院校招生面板（本科/研究生） |
| API-UNIVERSITY-ADMISSION-GET | GET | `/shlx/universities/{id}/admissions/{stage}` | 按 stage 查询招生面板 |
| API-UNIVERSITY-ADMISSION-SAVE | PUT | `/shlx/universities/{id}/admissions/{stage}` | 按 stage 保存招生面板 |
| API-UNIVERSITY-FACULTY-LIST | GET | `/shlx/universities/{id}/faculties` | 院系列表 |
| API-UNIVERSITY-FACULTY-CREATE | POST | `/shlx/universities/{id}/faculties` | 新建院系 |
| API-UNIVERSITY-FACULTY-UPDATE | PUT | `/shlx/universities/{id}/faculties/{facultyId}` | 修改院系 |
| API-UNIVERSITY-FACULTY-DELETE | DELETE | `/shlx/universities/{id}/faculties/{facultyId}` | 删除院系（有项目时拒绝） |

### shlx/content-sources（4 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-CONTENT-SOURCE-LIST | GET | `/shlx/content-sources` | 数据源登记列表 |
| API-CONTENT-SOURCE-CREATE | POST | `/shlx/content-sources` | 新建数据源登记 |
| API-CONTENT-SOURCE-GET | GET | `/shlx/content-sources/{id}` | 数据源登记详情 |
| API-CONTENT-SOURCE-UPDATE | PUT | `/shlx/content-sources/{id}` | 更新数据源登记与授权 |

### shlx/leagues（4 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-LEAGUE-LIST | GET | `/shlx/leagues` | 院校联盟列表 |
| API-LEAGUE-CREATE | POST | `/shlx/leagues` | 新建院校联盟 |
| API-LEAGUE-GET | GET | `/shlx/leagues/{id}` | 院校联盟详情 |
| API-LEAGUE-UPDATE | PUT | `/shlx/leagues/{id}` | 修改院校联盟（含成员排序） |

### shlx/majors（7 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-MAJOR-LIST | GET | `/shlx/majors` | 专业列表 |
| API-MAJOR-CREATE | POST | `/shlx/majors` | 新建专业 |
| API-MAJOR-GET | GET | `/shlx/majors/{id}` | 专业详情 |
| API-MAJOR-UPDATE | PUT | `/shlx/majors/{id}` | 编辑专业 |
| API-MAJOR-CAREERS-SAVE | PUT | `/shlx/majors/{id}/careers` | 覆盖保存岗位与薪资列表 |
| API-MAJOR-PUBLISH | POST | `/shlx/majors/{id}/publish` | 专业发布 |
| API-MAJOR-OFFLINE | POST | `/shlx/majors/{id}/offline` | 专业下线 |

### shlx/ranking-boards（7 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-RANKING-BOARD-LIST | GET | `/shlx/ranking-boards` | 榜单列表 |
| API-RANKING-BOARD-CREATE | POST | `/shlx/ranking-boards` | 新建榜单 |
| API-RANKING-BOARD-GET | GET | `/shlx/ranking-boards/{id}` | 榜单详情 |
| API-RANKING-BOARD-UPDATE | PUT | `/shlx/ranking-boards/{id}` | 编辑榜单 |
| API-RANKING-BOARD-ITEM-LIST | GET | `/shlx/ranking-boards/{id}/items` | 榜单条目列表 |
| API-RANKING-BOARD-ITEM-IMPORT | POST | `/shlx/ranking-boards/{id}/items/import` | 批量导入榜单条目（返回匹配失败清单） |
| API-RANKING-BOARD-PUBLISH | POST | `/shlx/ranking-boards/{id}/publish` | 发布榜单 |

### shlx/cases（5 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-CASE-LIST | GET | `/shlx/cases` | 案例列表 |
| API-CASE-CREATE | POST | `/shlx/cases` | 创建案例 |
| API-CASE-GET | GET | `/shlx/cases/{id}` | 案例详情 |
| API-CASE-UPDATE | PUT | `/shlx/cases/{id}` | 编辑案例 |
| API-CASE-REVIEW | POST | `/shlx/cases/{id}/review` | 案例通过、驳回或下架 |

### shlx/enrollment-projects（6 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-ENROLLMENT-PROJECT-LIST | GET | `/shlx/enrollment-projects` | 招生项目列表 |
| API-ENROLLMENT-PROJECT-CREATE | POST | `/shlx/enrollment-projects` | 新建招生项目 |
| API-ENROLLMENT-PROJECT-GET | GET | `/shlx/enrollment-projects/{id}` | 招生项目详情 |
| API-ENROLLMENT-PROJECT-UPDATE | PUT | `/shlx/enrollment-projects/{id}` | 编辑招生项目 |
| API-ENROLLMENT-PROJECT-PUBLISH | POST | `/shlx/enrollment-projects/{id}/publish` | 发布招生项目 |
| API-ENROLLMENT-PROJECT-OFFLINE | POST | `/shlx/enrollment-projects/{id}/offline` | 下线招生项目 |

### shlx/institutions（4 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-INSTITUTION-LIST | GET | `/shlx/institutions` | 机构与客服二维码列表 |
| API-INSTITUTION-CREATE | POST | `/shlx/institutions` | 新建机构 |
| API-INSTITUTION-GET | GET | `/shlx/institutions/{id}` | 机构与客服二维码详情 |
| API-INSTITUTION-UPDATE | PUT | `/shlx/institutions/{id}` | 修改机构与客服二维码 |

### shlx/credit-projects（6 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-CREDIT-PROJECT-LIST | GET | `/shlx/credit-projects` | 学分转化项目列表 |
| API-CREDIT-PROJECT-CREATE | POST | `/shlx/credit-projects` | 新建学分转化项目 |
| API-CREDIT-PROJECT-GET | GET | `/shlx/credit-projects/{id}` | 学分转化项目详情 |
| API-CREDIT-PROJECT-UPDATE | PUT | `/shlx/credit-projects/{id}` | 编辑学分转化项目 |
| API-CREDIT-PROJECT-PUBLISH | POST | `/shlx/credit-projects/{id}/publish` | 发布学分转化项目 |
| API-CREDIT-PROJECT-OFFLINE | POST | `/shlx/credit-projects/{id}/offline` | 下线学分转化项目 |

### shlx/credit-intro-pages（2 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-CREDIT-INTRO-PAGE-GET | GET | `/shlx/credit-intro-pages/{code}` | 查询学分转化入口说明页 |
| API-CREDIT-INTRO-PAGE-UPDATE | PUT | `/shlx/credit-intro-pages/{code}` | 保存学分转化入口说明页 |

### shlx/ugc-hot-spots（2 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-UGC-HOT-SPOT-GET | GET | `/shlx/ugc-hot-spots` | 查询闪留学热点配置 |
| API-UGC-HOT-SPOT-UPDATE | PUT | `/shlx/ugc-hot-spots` | 保存闪留学热点配置 |

### shlx/rate-hot-universities（2 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-RATE-HOT-UNIVERSITY-GET | GET | `/shlx/rate-hot-universities` | 查询大家都在测院校配置 |
| API-RATE-HOT-UNIVERSITY-UPDATE | PUT | `/shlx/rate-hot-universities` | 保存大家都在测院校配置 |

### shlx/posts（5 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-POST-LIST | GET | `/shlx/posts` | 帖子审核列表 |
| API-POST-GET | GET | `/shlx/posts/{id}` | 帖子详情 |
| API-POST-MODERATE | POST | `/shlx/posts/{id}/moderate` | 帖子通过、下架、恢复 |
| API-POST-BATCH-MODERATE | POST | `/shlx/posts/batch-moderate` | 帖子批量通过、下架、恢复（≤100 条） |
| API-POST-FEATURE | POST | `/shlx/posts/{id}/feature` | 加精与取消加精 |

### shlx/comments（2 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-COMMENT-LIST | GET | `/shlx/comments` | 评论审核列表 |
| API-COMMENT-MODERATE | POST | `/shlx/comments/{id}/moderate` | 评论处置 |

### shlx/discussions（2 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-DISCUSSION-LIST | GET | `/shlx/discussions` | 院校讨论审核列表 |
| API-DISCUSSION-MODERATE | POST | `/shlx/discussions/{id}/moderate` | 院校讨论处置 |

### shlx/sensitive-words（6 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-SENSITIVE-WORD-LIST | GET | `/shlx/sensitive-words` | 敏感词列表 |
| API-SENSITIVE-WORD-CREATE | POST | `/shlx/sensitive-words` | 新增敏感词 |
| API-SENSITIVE-WORD-GET | GET | `/shlx/sensitive-words/{id}` | 敏感词详情 |
| API-SENSITIVE-WORD-UPDATE | PUT | `/shlx/sensitive-words/{id}` | 修改敏感词 |
| API-SENSITIVE-WORD-DELETE | DELETE | `/shlx/sensitive-words/{id}` | 删除敏感词 |
| API-SENSITIVE-WORD-IMPORT | POST | `/shlx/sensitive-words/import` | 敏感词批量导入 |

### shlx/reports（3 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-REPORT-LIST | GET | `/shlx/reports` | 举报单列表 |
| API-REPORT-GET | GET | `/shlx/reports/{id}` | 举报单详情 |
| API-REPORT-HANDLE | POST | `/shlx/reports/{id}/handle` | 举报成立/不成立处理，可联动处置 |

### shlx/appeals（2 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-APPEAL-LIST | GET | `/shlx/appeals` | 申诉列表 |
| API-APPEAL-REVIEW | POST | `/shlx/appeals/{id}/review` | 申诉复核 |

### shlx/ugc（1 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-CITY-CONFIG-UPDATE | PUT | `/shlx/ugc/city-config` | 城市分发配置 |

### shlx/rate-rules（10 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-RATE-RULE-VERSION-LIST | GET | `/shlx/rate-rules/versions` | 规则版本列表 |
| API-RATE-RULE-VERSION-CREATE | POST | `/shlx/rate-rules/versions` | 新建规则版本草稿 |
| API-RATE-RULE-VERSION-GET | GET | `/shlx/rate-rules/versions/{id}` | 规则版本详情 |
| API-RATE-RULE-VERSION-UPDATE | PUT | `/shlx/rate-rules/versions/{id}` | 保存规则版本草稿 |
| API-RATE-RULE-VERSION-SIMULATE | POST | `/shlx/rate-rules/versions/{id}/simulate` | 规则模拟器（不落库） |
| API-RATE-RULE-VERSION-REGRESSION | POST | `/shlx/rate-rules/versions/{id}/regression` | 触发回归用例集 |
| API-RATE-RULE-VERSION-PUBLISH | POST | `/shlx/rate-rules/versions/{id}/publish` | 发布规则版本（回归未通过返回 40901） |
| API-RATE-RULE-VERSION-ROLLBACK | POST | `/shlx/rate-rules/versions/{id}/rollback` | 基于历史版本生成新版本 |
| API-RATE-RULE-BASE-CONFIG-GET | GET | `/shlx/rate-rules/base-config` | 表单字段与满分配置查询 |
| API-RATE-RULE-BASE-CONFIG-UPDATE | PUT | `/shlx/rate-rules/base-config` | 表单字段与满分配置保存 |

### shlx/rate-tests（2 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-RATE-TEST-RECORD-LIST | GET | `/shlx/rate-tests/records` | 测试记录列表 |
| API-RATE-TEST-RECORD-GET | GET | `/shlx/rate-tests/records/{id}` | 测试记录详情与完整报告 |

### shlx/other-tests（9 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-OTHER-TEST-LIST | GET | `/shlx/other-tests` | 其他测试列表 |
| API-OTHER-TEST-CREATE | POST | `/shlx/other-tests` | 新建其他测试 |
| API-OTHER-TEST-GET | GET | `/shlx/other-tests/{id}` | 其他测试详情 |
| API-OTHER-TEST-UPDATE | PUT | `/shlx/other-tests/{id}` | 编辑其他测试 |
| API-OTHER-TEST-QUESTION-GET | GET | `/shlx/other-tests/{id}/questions` | 其他测试题目查询 |
| API-OTHER-TEST-QUESTION-UPDATE | PUT | `/shlx/other-tests/{id}/questions` | 其他测试题目覆盖保存 |
| API-OTHER-TEST-BAND-GET | GET | `/shlx/other-tests/{id}/bands` | 其他测试结果区间查询 |
| API-OTHER-TEST-BAND-UPDATE | PUT | `/shlx/other-tests/{id}/bands` | 其他测试结果区间覆盖保存 |
| API-OTHER-TEST-PUBLISH | POST | `/shlx/other-tests/{id}/publish` | 发布其他测试 |

### shlx/ai（5 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-AI-CONFIG-GET | GET | `/shlx/ai/config` | AI 小闪配置查询 |
| API-AI-CONFIG-UPDATE | PUT | `/shlx/ai/config` | AI 小闪配置保存 |
| API-AI-USAGE-DAILY-GET | GET | `/shlx/ai/usage/daily` | AI 日成本统计（按日期、场景） |
| API-AI-SESSION-LIST | GET | `/shlx/ai/sessions` | AI 会话审计列表 |
| API-AI-SESSION-GET | GET | `/shlx/ai/sessions/{id}` | AI 会话审计详情（脱敏） |

### shlx/translation（2 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-TRANSLATION-CONFIG-GET | GET | `/shlx/translation/config` | 翻译配置查询 |
| API-TRANSLATION-CONFIG-UPDATE | PUT | `/shlx/translation/config` | 翻译配置保存 |

### shlx/appointments（5 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-APPOINTMENT-LIST | GET | `/shlx/appointments` | 预约列表 |
| API-APPOINTMENT-GET | GET | `/shlx/appointments/{id}` | 预约详情 |
| API-APPOINTMENT-REASSIGN | POST | `/shlx/appointments/{id}/reassign` | 改派老师 |
| API-APPOINTMENT-CLOSE | POST | `/shlx/appointments/{id}/close` | 关闭预约 |
| API-APPOINTMENT-REMIND | POST | `/shlx/appointments/{id}/remind` | 催办老师 |

### shlx/leads（5 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-LEAD-LIST | GET | `/shlx/leads` | 留资线索列表 |
| API-LEAD-GET | GET | `/shlx/leads/{id}` | 留资线索详情 |
| API-LEAD-ASSIGN | POST | `/shlx/leads/{id}/assign` | 分配跟进人 |
| API-LEAD-FOLLOW | POST | `/shlx/leads/{id}/follow` | 添加跟进记录 |
| API-LEAD-STATUS-UPDATE | POST | `/shlx/leads/{id}/status` | 更新线索状态 |

### shlx/goods（8 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-GOODS-LIST | GET | `/shlx/goods` | 商品列表 |
| API-GOODS-CREATE | POST | `/shlx/goods` | 新建商品 |
| API-GOODS-GET | GET | `/shlx/goods/{id}` | 商品详情 |
| API-GOODS-UPDATE | PUT | `/shlx/goods/{id}` | 编辑商品 |
| API-GOODS-DELETE | DELETE | `/shlx/goods/{id}` | 删除草稿商品（仅草稿可删） |
| API-GOODS-PUBLISH | POST | `/shlx/goods/{id}/publish` | 上架（立即或定时） |
| API-GOODS-OFFLINE | POST | `/shlx/goods/{id}/offline` | 下架 |
| API-GOODS-SORT | POST | `/shlx/goods/{id}/sort` | 调整排序 |

### shlx/orders（6 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-ORDER-LIST | GET | `/shlx/orders` | 订单列表 |
| API-ORDER-GET | GET | `/shlx/orders/{id}` | 订单详情 |
| API-ORDER-SHIP | POST | `/shlx/orders/{id}/ship` | 虚拟发货或补发 |
| API-ORDER-CLOSE | POST | `/shlx/orders/{id}/close` | 关闭待付款订单 |
| API-ORDER-REMARK | POST | `/shlx/orders/{id}/remark` | 添加内部备注 |
| API-ORDER-RECONCILIATION-GET | GET | `/shlx/orders/reconciliation` | 按日对账汇总 |

### shlx/after-sales（4 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-AFTER-SALE-LIST | GET | `/shlx/after-sales` | 售后工单列表 |
| API-AFTER-SALE-CREATE | POST | `/shlx/after-sales` | 登记售后工单 |
| API-AFTER-SALE-GET | GET | `/shlx/after-sales/{id}` | 售后工单详情 |
| API-AFTER-SALE-UPDATE | PUT | `/shlx/after-sales/{id}` | 处理售后工单 |

### shlx/coupon-templates（6 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-COUPON-TEMPLATE-LIST | GET | `/shlx/coupon-templates` | 优惠券模板列表 |
| API-COUPON-TEMPLATE-CREATE | POST | `/shlx/coupon-templates` | 新建优惠券模板 |
| API-COUPON-TEMPLATE-GET | GET | `/shlx/coupon-templates/{id}` | 优惠券模板详情 |
| API-COUPON-TEMPLATE-UPDATE | PUT | `/shlx/coupon-templates/{id}` | 编辑优惠券模板 |
| API-COUPON-TEMPLATE-PUBLISH | POST | `/shlx/coupon-templates/{id}/publish` | 优惠券模板生效 |
| API-COUPON-TEMPLATE-STOP | POST | `/shlx/coupon-templates/{id}/stop` | 优惠券模板停用 |

### shlx/coupons（2 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-COUPON-GRANT | POST | `/shlx/coupons/grant` | 优惠券定向发放 |
| API-COUPON-REVOKE | POST | `/shlx/coupons/{id}/revoke` | 回收未使用优惠券 |

### shlx/points（6 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-POINTS-RULE-GET | GET | `/shlx/points/rules` | 积分规则查询 |
| API-POINTS-RULE-UPDATE | PUT | `/shlx/points/rules` | 积分规则保存 |
| API-POINTS-LEDGER-LIST | GET | `/shlx/points/ledger` | 积分流水 |
| API-POINTS-ADJUSTMENT-CREATE | POST | `/shlx/points/adjustments` | 发起积分调整 |
| API-POINTS-ADJUSTMENT-LIST | GET | `/shlx/points/adjustments` | 积分调整单列表 |
| API-POINTS-ADJUSTMENT-DECISION | POST | `/shlx/points/adjustments/{id}/decision` | 积分调整审批通过或驳回 |

### shlx/remittance-accounts（5 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-REMITTANCE-ACCOUNT-LIST | GET | `/shlx/remittance-accounts` | 收款账户列表 |
| API-REMITTANCE-ACCOUNT-CREATE | POST | `/shlx/remittance-accounts` | 新建收款账户 |
| API-REMITTANCE-ACCOUNT-GET | GET | `/shlx/remittance-accounts/{id}` | 收款账户详情 |
| API-REMITTANCE-ACCOUNT-UPDATE | PUT | `/shlx/remittance-accounts/{id}` | 修改收款账户 |
| API-REMITTANCE-ACCOUNT-APP-CONFIG-GET | GET | `/shlx/remittance-accounts/app-config` | App 汇款入口配置（无启用默认账户时 40401） |

### shlx/remittances（5 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-REMITTANCE-LIST | GET | `/shlx/remittances` | 汇款单列表 |
| API-REMITTANCE-GET | GET | `/shlx/remittances/{id}` | 汇款单详情 |
| API-REMITTANCE-REVIEW | POST | `/shlx/remittances/{id}/review` | 汇款初审通过或驳回 |
| API-REMITTANCE-RECHECK | POST | `/shlx/remittances/{id}/recheck` | 汇款复核通过或驳回 |
| API-REMITTANCE-STATISTICS-GET | GET | `/shlx/remittances/statistics` | 汇款统计 |

### shlx/message-templates（5 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-MESSAGE-TEMPLATE-LIST | GET | `/shlx/message-templates` | 消息模板列表 |
| API-MESSAGE-TEMPLATE-CREATE | POST | `/shlx/message-templates` | 新建消息模板 |
| API-MESSAGE-TEMPLATE-GET | GET | `/shlx/message-templates/{id}` | 消息模板详情 |
| API-MESSAGE-TEMPLATE-UPDATE | PUT | `/shlx/message-templates/{id}` | 编辑消息模板 |
| API-MESSAGE-TEMPLATE-PUBLISH | POST | `/shlx/message-templates/{id}/publish` | 消息模板发布 |

### shlx/push-tasks（5 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-PUSH-TASK-LIST | GET | `/shlx/push-tasks` | 推送任务列表 |
| API-PUSH-TASK-CREATE | POST | `/shlx/push-tasks` | 新建推送任务 |
| API-PUSH-TASK-GET | GET | `/shlx/push-tasks/{id}` | 推送任务详情 |
| API-PUSH-TASK-SEND | POST | `/shlx/push-tasks/{id}/send` | 立即发送推送任务 |
| API-PUSH-TASK-CANCEL | POST | `/shlx/push-tasks/{id}/cancel` | 取消推送任务 |

### shlx/message-records（1 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-MESSAGE-RECORD-LIST | GET | `/shlx/message-records` | 消息记录 |

### shlx/customer-service（2 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-CUSTOMER-SERVICE-CONFIG-GET | GET | `/shlx/customer-service/config` | 客服配置查询 |
| API-CUSTOMER-SERVICE-CONFIG-UPDATE | PUT | `/shlx/customer-service/config` | 客服配置保存 |

### shlx/agreements（3 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-AGREEMENT-LIST | GET | `/shlx/agreements` | 协议版本列表 |
| API-AGREEMENT-CREATE | POST | `/shlx/agreements` | 新建协议版本 |
| API-AGREEMENT-PUBLISH | POST | `/shlx/agreements/{id}/publish` | 协议版本发布 |

### shlx/app-config（13 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-APP-CONFIG-HOME-GET | GET | `/shlx/app-config/home/{identity}` | 首页配置草稿查询 |
| API-APP-CONFIG-HOME-UPDATE | PUT | `/shlx/app-config/home/{identity}` | 首页配置草稿保存 |
| API-APP-CONFIG-HOME-PUBLISH | POST | `/shlx/app-config/home/{identity}/publish` | 首页配置发布（立即或定时） |
| API-APP-CONFIG-HOME-VERSION-LIST | GET | `/shlx/app-config/home/{identity}/versions` | 首页配置版本列表 |
| API-APP-CONFIG-HOME-ROLLBACK | POST | `/shlx/app-config/home/{identity}/rollback` | 首页配置回滚为历史版本的新版本 |
| API-APP-CONFIG-SEARCH-GET | GET | `/shlx/app-config/search` | 搜索与热词配置查询 |
| API-APP-CONFIG-SEARCH-UPDATE | PUT | `/shlx/app-config/search` | 搜索与热词配置保存 |
| API-APP-CONFIG-SWITCH-GET | GET | `/shlx/app-config/switches` | 开关中心查询 |
| API-APP-CONFIG-SWITCH-UPDATE | PUT | `/shlx/app-config/switches` | 开关中心保存 |
| API-APP-CONFIG-INVITE-GET | GET | `/shlx/app-config/invite` | 邀请活动配置查询 |
| API-APP-CONFIG-INVITE-UPDATE | PUT | `/shlx/app-config/invite` | 邀请活动配置保存 |
| API-APP-CONFIG-ABOUT-GET | GET | `/shlx/app-config/about` | 版本与关于我们配置查询 |
| API-APP-CONFIG-ABOUT-UPDATE | PUT | `/shlx/app-config/about` | 版本与关于我们配置保存 |

### shlx/analytics（10 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-ANALYTICS-OVERVIEW-GET | GET | `/shlx/analytics/overview` | 数据看板总览 |
| API-ANALYTICS-USERS-GET | GET | `/shlx/analytics/users` | 用户看板 |
| API-ANALYTICS-CONTENT-GET | GET | `/shlx/analytics/content` | 内容看板 |
| API-ANALYTICS-APPOINTMENTS-GET | GET | `/shlx/analytics/appointments` | 预约看板 |
| API-ANALYTICS-TRADE-GET | GET | `/shlx/analytics/trade` | 交易看板 |
| API-ANALYTICS-COMMUNITY-GET | GET | `/shlx/analytics/community` | 社区看板 |
| API-ANALYTICS-REMITTANCE-GET | GET | `/shlx/analytics/remittance` | 汇款看板 |
| API-ANALYTICS-TEACHERS-GET | GET | `/shlx/analytics/teachers` | 老师看板 |
| API-METRIC-DEFINITION-LIST | GET | `/shlx/analytics/metric-definitions` | 指标口径 |
| API-ANALYTICS-EXPORT-CREATE | POST | `/shlx/analytics/exports` | 创建看板导出任务 |

### shlx/sys（15 op）

| x-api-id | 方法 | 路径 | 摘要 |
|---|---|---|---|
| API-SYS-ROLE-LIST | GET | `/shlx/sys/roles` | 角色列表 |
| API-SYS-ROLE-CREATE | POST | `/shlx/sys/roles` | 新建角色 |
| API-SYS-ROLE-GET | GET | `/shlx/sys/roles/{id}` | 角色详情 |
| API-SYS-ROLE-UPDATE | PUT | `/shlx/sys/roles/{id}` | 编辑角色 |
| API-SYS-ROLE-PERMISSIONS-UPDATE | PUT | `/shlx/sys/roles/{id}/permissions` | 配置角色权限与数据范围 |
| API-SYS-PERMISSION-LIST | GET | `/shlx/sys/permissions` | 权限点树 |
| API-SYS-LOGIN-LOG-LIST | GET | `/shlx/sys/login-logs` | 登录日志查询 |
| API-SYS-SENSITIVE-ACCESS-LOG-LIST | GET | `/shlx/sys/sensitive-access-logs` | 敏感访问日志查询 |
| API-SYS-EXPORT-TASK-LIST | GET | `/shlx/sys/export-tasks` | 导出任务列表 |
| API-SYS-EXPORT-TASK-CREATE | POST | `/shlx/sys/export-tasks` | 创建导出申请（含敏感字段时进入审批） |
| API-SYS-EXPORT-TASK-DOWNLOAD | GET | `/shlx/sys/export-tasks/{id}/download` | 下载导出文件 |
| API-SYS-EXPORT-TASK-APPROVE | POST | `/shlx/sys/export-tasks/{id}/approve` | 导出任务审批通过 |
| API-SYS-EXPORT-TASK-REJECT | POST | `/shlx/sys/export-tasks/{id}/reject` | 导出任务审批驳回 |
| API-SYS-APPROVAL-LIST | GET | `/shlx/sys/approvals` | 审批中心列表 |
| API-SYS-APPROVAL-DECISION | POST | `/shlx/sys/approvals/{id}/decision` | 审批中心通过或驳回 |

## 3. 三端原生与支撑缺口（非 API op，另行排期）

- **三端原生工程未建**：iOS（Swift+UIKit）、Android（Kotlin+Jetpack Compose）、HarmonyOS（ArkTS+ArkUI Stage）均无工程目录；`TC-003` 2.0.0 三端 UI 验收 0/191。
- **第三方适配器仍为 mock/未接**：短信（固定码 123456）、一键登录（运营商 SDK）、推送（APNs/FCM/厂商通道）、支付（微信/支付宝）、对象存储（本地磁盘 + HMAC 签名替代 OSS）、OCR/翻译/AI 大模型、内容安全、活体（老师端）。
- **A8 OTP 签发 / `X-Sensitive-Token` 仅校验不签发**；**A9 审计日志前端页**、导出申请/审批/水印前端骨架未做。
- **管理端前端页面**：`shanliuxue-admin` 前端仅 I1 既有页（角色/账号/操作日志）；服务方案、讲座、话题、热词、文件、实名/教师/offer 审核等后台页面未接。
- **数据口径待补**：`slx_enrollment_project` 缺 stage/country 结构化列；案例 JSON 键名为约定；`slx_file` 无 status 列。

## 4. 推进顺序（建议）

1. ~~**S8** App 账户与公共支撑补齐（19 op）~~（已完成，EVD-011）→ 2. ~~**S9** App 院校/排名/专业/学分转化/测试（19 op）~~（已完成，EVD-012）→ 3. ~~**S10** App 社区（13 op）~~（已完成，EVD-013）→ 4. ~~**S11** App 汇款（4 op）~~（已完成，EVD-014）→ 5. ~~**S12** App 商城交易（17 op）~~（已完成，EVD-015）→ 6. ~~**S13** App AI 小闪（6 op）~~（已完成，EVD-016）→ 7. ~~**S14** App 翻译（6 op）~~（已完成，EVD-016）→ 8. 管理端 12 域 236 op（按 App 依赖优先：用户/内容审核/配置中心/交易/汇款/看板）→ 9. 三端原生工程与 UI 验收。

> 每切片交付标准（沿用 EVD-004..011）：真实 MySQL/Redis 接口层全链路自验脚本 + 断言日志 + EVD 文档 + SELF-VERIFY/READINESS/README 升版 + 文档门禁 PASS；不改 MATRIX、不宣称验收通过。

## 5. 更新（2026-12-29，EVD-019 之后）

- 管理端 199 个剩余 op 已全部实现并通过接口层自验（EVD-019，202 条断言 PASS），管理端 283/283 全部有 Controller 路由与接口层验证；本文 §2 的「未实现 236 op」为历史盘点快照，不再代表当前缺口。
- 当前确实剩余的缺口：① H5 49 路由仍为 mock 静态原型，未接 `/app/**`；② 管理端前端（Vben `apps/base-web`）业务页未接 `/shlx/**`；③ 三端原生工程（iOS/Android/HarmonyOS）未开；④ 第三方适配器仍 Mock/未接；⑤ MATRIX 仍 通过 3 / 未执行 191，接口层 EVD 不等同 UI/三端验收；⑥ S12 新增 3 表字段级 DDL 待 CR 回写。

## 6. 三端原生工程进展（2026-12-29，EVD-022）

- **iOS**：`shanliuxue-app/ios/ShanliuxueApp/` 10 个 Swift 文件 + `Info.plist` + 手写 `ShanliuxueApp.xcodeproj`/scheme；`xcodebuild -sdk iphonesimulator build` → `** BUILD SUCCEEDED **`。
- **Android**：`shanliuxue-app/android/` 完整 Gradle 工程 + 9 个 Kotlin 源文件；离线 `gradle --offline assembleDebug` → `BUILD SUCCESSFUL`，APK 6.8M。
- **HarmonyOS**：`shanliuxue-app/harmonyos/` Stage 工程 + 14 个 `.ets`（2189 行，含 `MessagesView`/`MeView`/`pages/Index.ets`）；静态校验通过；无 DevEco/hvigor/SDK 未编译。
- **三端共同功能**：协议勾选短信登录、学生首页/老师工作台、探索（院校/专业/名师/搜索/院校详情/收藏/选校清单）、圈子（帖子/点赞/详情/评论）、消息（单条/全部已读）、我的（资料/积分/功能/收藏/选校/订单/切换身份/退出）。
- **穿测**：`shanliuxue-app/tests/roleplay_e2e.py` → 29/29 PASS；管理端 30 Tab E2E FAILS=0。
- **仍待补齐**：运行态 UI 穿测（iOS simulator runtime / Android 真机或 ≥8GB 空间 / DevEco）、第三方适配器真实接入、生产发布配置、`MATRIX.csv` 仍 通过 3 / 未执行 191。

## 7. Android 真机进展（2026-12-29，EVD-023）

- **安装**：Pixel 4（USB 已授权）`adb install -r` Success；`com.shanliuxue.app` versionName 2.0.0；启动进入登录页。
- **代码改进**：`Api.kt` 默认地址改为局域网 `http://172.16.30.94:8086` + `setApiBase()` 持久化；`LoginScreen.kt` 新增可编辑服务地址输入框。
- **真机穿测**：手机无网络，通过 `adb reverse tcp:8086 tcp:8086` 联调；学生 13800000002 登录 → 首页 → 探索 → 墨尔本大学详情 → 圈子 → 消息 → 我的全部正常渲染（截图 4 张见 EVD-023）。
- **仍待补齐**：真机写交互逐项点击（接口层 EVD-022 已覆盖）；iOS 运行态（无 simulator runtime）；HarmonyOS 编译与运行态（无 DevEco）；生产发布配置/真实第三方适配器；MATRIX 3/191。


## Android 按 H5/设计稿重做后的缺口更新（2026-12-29，EVD-024）

- **已完成（本轮）**：Android 端按 H5 现状 + 设计稿 + `SlxColors` 全量重做；登录入口/一键登录弹层/手机号登录/身份 6 卡、学生 5 Tab（首页/AI小闪/圈子/翻译/我的）、老师 4 Tab（圈子/AI小闪/我的学生/我的）、院校库/详情（竖版高清封面/5 Tab）、帖子详情/评论/点赞/收藏/发布弹窗、消息全部已读、我的全部子页、14 类二级页；Pixel 4 真机逐页验收（EVD-024，24 组截图）；修复帖子正文 `body`、评论计数、订单状态中文。
- **仍存在缺口（Android）**：① 名师「立即咨询」仅演示提示，H5 的名师详情页/关注/排班/真实预约表单未在原生实现；② token 过期无自动刷新（401 回登录入口）；③ 社区发帖仅验证弹窗打开，未实际提交；④ 院校详情艺术生/讨论 Tab 未逐一点击；⑤ 院校详情四宫格弹窗未逐项点击（对应页面由首页/我的入口验证）。
- **其他端/全局缺口不变**：iOS 无 simulator runtime 未跑 UI；HarmonyOS 无 DevEco/hvigor/SDK 未编译；第三方适配器 Mock；生产发布配置未做；`MATRIX.csv` 仍 通过 3 / 未执行 191，不宣称整体验收通过或可上线。
