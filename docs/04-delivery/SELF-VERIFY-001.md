---
project_id: shanliuxue
doc_id: SELF-VERIFY-001
doc_type: SELFCHECK
spec_version: 0.26.0
status: 草稿
owner: lead (AI)
updated_at: 2026-12-29
changelog:
  - 0.26.0 | 2026-12-30 | 首页小兔比例与按钮显示整改（EVD-026）：设计稿实测换算后修正 H5/Android hero 几何与小兔完整露出洞口、双卡对齐、热门排名文本牌裁切、案例首字徽标；Pixel 4 真机 24 帧 22 状态复核 + H5 390×844 截图复核；不宣称整体验收通过（MATRIX 3/191）
  - 0.25.0 | 2026-12-29 | 修复 Android 首页小兔 GIF 静帧：SlxGifImage 改用 ImageDecoder+AnimatedImageDrawable 显式 start() 无限循环；Pixel 4 真机连续 10 帧小兔区哈希 10 个不同状态（修前 14 帧全同），EVD-025-10/11；城市弹窗文案去开发口吻；不宣称整体验收通过（MATRIX 3/191）
  - 0.24.0 | 2026-12-29 | Pixel 4 真机逐页验收首页/AI/圈子四流/发布/详情（EVD-025 9 张截图）；修复 Tab 滚动错位、封面一致性（8 张封面文件绑定种子帖 + 远程 coverUrl 加载）、发布页全屏路由、用户文案、发现新帖置顶；UI 发布闭环实测后清理测试帖；不宣称整体验收通过（MATRIX 3/191）
  - 0.23.0 | 2026-12-29 | 首页小闪动态/双卡图标整改 + 四端小兔形象 + Android 圈子真实联动（发现/关注/济宁/商城/发布图文/草稿箱/关注/加购）；后端 city_code 推导与种子补齐；EVD-025 构建+接口层验证通过；Pixel 4 未连 ADB、AVD 磁盘不足未做真机截图复验，不宣称验收通过；MATRIX 仍 3/191
  - 0.22.0 | 2026-12-29 | Android 端按 H5/设计稿全量重做并在 Pixel 4 真机逐页验收（EVD-024，24 组截图）：登录入口/一键弹层/验证码/身份 6 卡→学生 5 Tab→AI 对话/圈子/帖子详情/评论/翻译→我的子页→院校库/详情→14 类二级页→老师 4 Tab；修复帖子正文 body/评论计数/订单状态中文；新增 68 个 H5 素材与竖版高清封面；已知限制：名师立即咨询为演示提示、token 无续期；MATRIX 仍 3/191
  - 0.21.0 | 2026-12-29 | Android 真机（Pixel 4）安装并启动成功，登录页新增可编辑服务地址（默认局域网 http://172.16.30.94:8086），通过 adb reverse 连接后端完成学生真机 UI 穿测（登录/首页/探索/院校详情/圈子/消息/我的）；EVD-023；MATRIX 仍 3/191
  - 0.20.0 | 2026-12-29 | 三端原生工程落地：iOS Swift+UIKit（10 源文件 + xcodeproj，xcodebuild BUILD SUCCEEDED）、Android Kotlin+Compose（完整 Gradle 工程，离线 assembleDebug BUILD SUCCESSFUL，APK 6.8M）、HarmonyOS ArkTS+ArkUI Stage（Stage 工程 + 14 个 .ets/2189 行 + 静态校验通过，无 DevEco 未编译）；学生/老师角色真实 /app/** 穿测 29/29 PASS；管理端 30 Tab 浏览器 E2E FAILS=0；EVD-022；MATRIX 仍 3/191，运行态 UI 穿测待环境
  - 0.19.0 | 2026-12-29 | 管理端工作台去重（删除 sys_menu 7 / /home 模板菜单，统一 /shlx/dashboard 与旧 /home 重定向）+ 全模块演示数据（shlx_admin_demo_seed.sql 覆盖 17 张空表）+ 表格字段映射与对象型配置展示修复；30 Tab 浏览器 E2E 全部有数据、0 console error；H5 真实 E2E 回归 PASS（EVD-021）
  - 0.18.0 | 2026-12-29 | 上线阻塞项 1/2 完成：H5 接入真实 `/app/**`（登录/水合/收藏/选校/点赞/49 路由，EVD-020 9/9 真实 E2E PASS，Mock 回归 106 项 PASS）；管理端 Vben 6 个 `/shlx/**` 业务页真实联调（vue-tsc/build/浏览器 6/6 PASS，修复 zod4 登录表单崩溃）；本地素材 118 项去远程依赖并打包到 dist/assets
  - 0.1.0 | 2026-12-25 | 首次建立 AI 自研自验记录：文档补齐盘点（新增 BRD-001）、ruoyi-shlx-app 首个业务闭环（S1–S5）实现与接口层自验（EVD-004）
  - 0.2.0 | 2026-12-27 | 第二切片 S6–S10：App 我的/身份/实名认证/消息 12 个端点 + 管理端学生实名审核 3 个端点；EVD-005 全链路 65 条断言 PASS + DB 复核
  - 0.3.0 | 2026-12-27 | 第三切片：App 老师端 TCH-001..010（10 个 `/app/teacher/**` 端点）+ 管理端教师入驻/资料变更/offer 墙审核 7 个端点；EVD-006 全链路 99 条断言 PASS + DB 复核
  - 0.4.0 | 2026-12-27 | 第四切片（学生侧闭环）：App 选校 SCHOOL-001..005 / 收藏 ME-007/008/009 / 关注 ME-011/014 + TEACHER-003 / 搜索 SEARCH-001/002 / 首页 HOME-001 共 14 个 `/app/**` 端点 + 种子 S11–S14；EVD-007 全链路 107 条断言 PASS + DB 复核；修复 2 处产品缺陷
  - 0.5.0 | 2026-12-27 | 第五切片（管理端内容运营后台）：服务方案 SERVICE-PLAN-*（6）/ 科研讲座 LECTURE-*（6）/ 话题 TOPIC-*（5）/ 搜索热词 HOT-SEARCH-*（2）共 19 个 op；EVD-008 全链路 125 条断言 PASS + DB 复核
  - 0.6.0 | 2026-12-27 | 第六切片（文件上传闭环）：本地签名存储 ShlxFileStorage + App FILE-001/002 + 管理端 FILE-UPLOAD-TOKEN / FILE-PREVIEW + AppFileUrlResolver 业务 URL 接入（头像/封面/offer 凭证等）；EVD-009 全链路 63 条断言 PASS + DB 复核
  - 0.7.0 | 2026-12-28 | 第七切片（App 内容消费闭环）：服务方案 PLAN-001/002、科研讲座 LECTURE-001..003、全球案例 CASE-001..003、招生项目 PROGRAM-001..003 共 11 个 op + 种子机构/招生项目；EVD-010 全链路 108 条断言 PASS + DB 复核
  - 0.8.0 | 2026-12-28 | 第八切片（App 账户/协议/积分/设备补齐 S8）：AUTH-003/004/005/008、LEGAL-001/002/003、ABOUT-001、INVITE-001、ME-006/010/012/013、POINTS-001..004、MSG-005/006 共 19 个 op + PBKDF2 密码哈希 + 积分规则/about 种子；EVD-011 全链路 107 条断言 PASS + DB 基线复核
  - 0.9.0 | 2026-12-28 | 第九切片（App 院校/排名/专业/学分转化/测试 S9）：UNIV-003..008、RANK-001/002、MAJOR-001/002、CT-001/002、LEAD-001、RATE-001/005、OTHER-001..004 共 19 个 op + S9 种子（联盟/院系/项目/排名/专业/岗位/学分转化/热测院校/其他测试）+ slx_post.university_id 与 slx_lead.source 列宽补充；EVD-012 全链路 111 条断言 PASS + DB 基线复核
  - 0.10.0 | 2026-12-28 | 第十切片 S10：App 社区 COMM-001..013（13 个 op：帖子流/详情/发布/编辑/评论列表/发表评论回复/点赞收藏关注作者/城市/话题页/关注话题/热点/举报/下架申诉）实现并通过接口层全链路自验（EVD-013，81 条断言 PASS，DB 基线复核一致）；修复 topic_ids 数值/字符串 JSON 匹配缺陷；App 已实现 122/155（未实现 33：S11–S14）
  - 0.11.0 | 2026-12-28 | 第十一切片 S11：App 汇款 REMIT-001..004（4 个 op：汇款指引/收款账户、提交凭证、我的汇款记录、记录详情）实现并通过接口层全链路自验（EVD-014，50 条断言 PASS，DB 基线复核一致）；修复 cursor 缺省误判 400；App 已实现 126/155（未实现 29：S12–S14）
  - 0.12.0 | 2026-12-28 | 第十二切片 S12：App 商城/购物车/订单/优惠券 17 个 op（MALL-001..003、CART-001..004、ORDER-001..008、COUPON-001..002）实现并通过接口层全链路自验（EVD-015，102 条断言 PASS，DB 基线一致）；新增 3 张 App 表与商品/券模板种子；修复 POINTS+优惠券校验；App 已实现 143/155（未实现 12：S13–S14）
  - 0.13.0 | 2026-12-28 | 第十三/十四切片：App AI 小闪 S13（6 op）+ 翻译 S14（6 op）；EVD-016 全链路 92 条断言 PASS + DB 基线复核；App 契约 155/155 全部实现
  - 0.17.0 | 2026-12-29 | 全量角色穿测质检：EVD-004..019 重跑；修复 App 重复登录 500、实名 submittedAt 一致性和 EVD-019 清理副作用；产出 QA-REPORT-001；接口层全绿，H5/管理端前端/三端原生仍为上线阻塞
  - 0.16.0 | 2026-12-29 | 管理端剩余 199 op（内容/院校域、考试/AI 域、业务域、平台/系统域）实现完成并通过接口层全量自验（EVD-019，202 条断言 PASS）；管理端 283/283 op 全部有接口层实现；未改 MATRIX，不宣称验收通过
---

# SELF-VERIFY-001 — AI 自研自验记录（闪留学）

> 目的：按用户 2026-12-25 要求「补足支撑文档（BRD/PRD/BDD/TDD/SDD）+ AI 自己开发、自己验证、形成业务闭环」，记录本轮**实际做了什么、验证到什么程度、哪些还没做**。
> 本文件是工作记录（SELFCHECK，草稿），不是验收结论；验收口径仍以 `MATRIX.csv` + `TC-003`/`TC-004`（三端原生）为准。

## 1. 支撑文档盘点（BRD / PRD / BDD / TDD / SDD）

| 层 | 文档 | 现状 | 本轮动作 |
|---|---|---|---|
| BRD | `docs/01-requirements/BRD-001.md` | 原缺（PACKAGE-001 记「本轮可缓」） | **新建 1.0.0（已冻结）**：12 章，汇总既有基线，不新增 REQ/SC 编号 |
| PRD | `PRD-001-app.md` 1.1.0 / `PRD-002-admin.md` 1.1.0 | 已冻结 | 沿用，未改 |
| BDD | `bdd/BDD-001-*.feature`（89 SC）、`bdd-app/BDD-002-*.feature`（85 SC，2.0.0） | 已冻结 | 沿用，未改 |
| TDD | `TDD-001.md` 1.0.1（测试设计）/ `TDD-002-app.md` 2.0.0 | 已冻结 | 沿用，未改 |
| SDD | `SDD-001.md` 1.1.0 / `SDD-002-app.md` 2.0.0（B2 `ruoyi-shlx-app`） | 已冻结 | 沿用，未改；按 SDD-002 §2 新建 B2 模块 |
| US/TC | `US-003-app.md`、`TC-003-app.md`、`TC-004-app-nfr.md`、`MATRIX.csv` | 已冻结 | 沿用；MATRIX 194 行结果不变（通过 3 / 未执行 191） |

## 2. 本轮实现（按 SDD-002 B2：`ruoyi-modules/ruoyi-shlx-app`）

| 文件 | 职责 |
|---|---|
| `pom.xml`（新模块）+ 根 `pom.xml` dependencyManagement + `ruoyi-modules/pom.xml` + `ruoyi-admin/pom.xml` | 注册 B2 模块并打入 `ruoyi-admin` |
| `application.yml`：`security.excludes: /app/**` + `shlx.app.*` | App 接口免管理端鉴权（由 App 独立 `StpLogic("app")` 校验）、验证码/令牌参数 |
| `auth/AppAuth.java` | `StpLogicJwtForSimple("app")`：App 令牌独立 loginType、从 `Authorization: Bearer` 取 token、退出清理 token/session |
| `auth/AppAuthService.java` | 短信验证码（dev 固定码 123456，300s 有效 / 60s 重发）、验证码登录（未注册建号、协议同意写 `slx_app_consent`）、refresh 轮换、logout、bootstrap、UserSummary |
| `service/AppContentService.java` | 院校列表（关键词/国家/游标分页，只读 published）、院校详情（世界/区域最新排名、招生面板、专业数、浏览量累加）、名师列表（阶段/国家/业务 JSON 筛选）、名师主页（offer 墙、关注状态） |
| `service/AppRateTestService.java` | 录取率测试表单配置（3 阶段、固定四字段、动态学术字段）、提交评估（读已发布规则版本，B1–B5 / L1–L10 → 冲刺/核心/保底，写 `slx_rate_test_record` + report_json）、报告详情（仅本人） |
| `service/AppBookingService.java` | 预约表单配置、提交预约（实名门禁 + 字段/上限校验 + 复用 `ShlxAppointmentService.submit` 固化 24h SLA + 写日志）、我的预约列表/详情/取消（响应前）、老师端我的学生列表/详情/接受/拒绝/完成（状态机 + 联系信息仅接单后可见 + 日志） |
| `controller/App*Controller.java`（7 个） | `/app/auth/*`、`/app/bootstrap`、`/app/universities/*`、`/app/teachers/*`、`/app/rate-tests/*`、`/app/appointments/*`、`/app/teacher/students/*` 共 19 个 `x-api-id` 对应端点 |
| `script/sql/shlx_app_seed.sql` | 本地联调种子（协议、功能开关、录取率规则 v1.0.0、院校 4 + 排名 8 + 招生面板 5 + 专业 5、老师 2 + 认证 2 + offer 墙 3、已实名学生 1），全部示例数据、固定主键可重放 |

### 2.1 闭环路径（S1–S5）

学生验证码登录（协议留痕）→ 院校列表/筛选/详情 → 名师列表/主页 → 录取率测试（表单 → 提交 → 报告）→ 已实名学生提交预约（未实名被拦）→ 老师端「我的学生」接受 / 拒绝 / 完成 → 学生侧状态同步；含取消、越权、令牌刷新与退出。

## 3. 自验结果

- 证据：`docs/99-assets/evidence/EVD-004-App业务闭环S1-S5.md` + `EVD-004-TC-app-loop-verification.log` + `EVD-004-app-loop-verify.py`。
- 方式：本地起 `ruoyi-admin.jar --server.port=8085`（真实 MySQL `shanliuxue_admin` + Redis），脚本跑 61 条 HTTP 断言，全部 PASS（exit=0）；随后 SQL 复核 DB。
- DB 核查：`slx_appointment` cancelled 3 / completed 3 / rejected 3；`slx_appointment_log` submit 9 / accept 3 / cancel 3 / complete 3 / reject 3；`slx_app_consent` 12 行均为 AGREED；`slx_rate_test_record` 6 行（core 3 / sprint 3）；`response_sla_hours=24` 且 `response_due_at - submitted_at = 1440 分钟`。
- 自验中修复：① 根 pom 缺 `ruoyi-shlx-app` 版本管理；② App 用户状态对齐 ENUM-001（`normal`）；③ App 退出登录 500（管理端 logout 监听器按 `loginType=login` 解析 App JWT）→ 改 `StpLogicJwtForSimple("app")` + 直接清理 App 侧 token/session。

### 3.1 明确未做 / 不改 MATRIX 的原因

- `TC-003` / `TC-004` 为 **2.0.0 三端原生**（iOS / Android / HarmonyOS）验收口径；本轮只完成 B2 后端适配层接口闭环，**没有任何一端原生 App 工程与 UI 自动化**，所以 `MATRIX.csv` 194 行结果保持「通过 3 / 未执行 191」，不宣称验收通过、不宣称自主验证通过。
- App 侧尚未实现（按 `API-002-app.yaml` 155 ops 估算，本轮覆盖 19 个）：一键登录/密码登录/找回密码/身份选择与路由、实名认证流程、老师认证与资料/offer 墙维护、消息通知与站内信、首页、搜索、案例、排名榜、专业库、讲座、社区、商城/订单/积分/汇款、服务方案、AI 问答、分享脱敏、管理端对应配置页等。
- 本轮已知与契约的差异：名师列表 `stage/business` 未透传筛选；院校列表 `worldRank/toefl/ielts/annualCostMax/sort` 未参与过滤；录取率测试未按院校录取率区间加权；预约未发站内通知；`x-client-headers` 未校验。

## 4. 复现步骤

```bash
cd shanliuxue-admin/backend
mvn -q -DskipTests -pl ruoyi-admin -am package
java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8085 &
python3 ../../docs/99-assets/evidence/EVD-004-app-loop-verify.py http://127.0.0.1:8085
# 第二切片（S6–S10，2026-12-27 起；8085 若被占用可换空闲端口如 8086）
java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8086 &
python3 ../../docs/99-assets/evidence/EVD-005-app-cert-message-verify.py http://127.0.0.1:8086
```

种子 SQL 执行：`shanliuxue-admin/backend/script/sql/shlx_app_seed.sql`（需在 `shanliuxue_admin` 库、租户 `000000`，dev `shlx.phone-crypto.key` 下生成手机号密文；脚本头注释有联调账号）。

## 5. 下一步建议（按优先级）

1. 三端原生工程立项（SDD-002 §2），先做学生端 5 Tab 骨架 + 本节 19 个接口联调，让 TC-104/112/114/127..131/138..140/149/157/171/188 具备三端执行条件。
2. 补齐 App 认证族剩余接口（身份选择、实名提交、老师认证）与站内通知，使 SC-117「未实名→引导实名→提交」完整。
3. 管理端补规则版本配置页 / 院校-名师内容维护页，让种子变成后台可维护的数据。
4. 按 `API-002-app.yaml` 分批推进剩余模块，每批沿用本轮「种子 SQL + 可重放脚本 + EVD + SELFCHECK」的自验方式。

## 6. 第二切片（2026-12-27）：我的 / 身份 / 实名认证 / 消息 + 管理端实名审核（S6–S10）

> 用户 2026-12-27 回复「继续」后推进；本轮把「新号注册 → 选身份 → 实名提交 → 管理端审核 → 预约 → 老师处理 → 站内信已读」串成一条**无需预置实名数据**的完整业务闭环。

### 6.1 新增实现

| 文件 | 职责 |
|---|---|
| `ruoyi-shlx-app/.../service/AppMeService.java` | PATCH /app/me 资料编辑（昵称 ≤32/签名 ≤255/邮箱格式）、PUT /app/me/identity（六选一 + confirm）、GET /app/me/summary、GET/PATCH /app/me/settings、GET/POST /app/certifications/student（Idempotency-Key 幂等缓存 24h、证件号 AES-GCM 密文 + HMAC + 掩码、attempt_no 递增、写站内信）、POST …/ocr（未接入 → 50301） |
| `ruoyi-shlx-app/.../service/AppMessageService.java` | 消息列表（type 过滤/分页）、未读汇总、单条已读（按 user_id 隔离）、按类型/全部已读、`send(...)` 供业务事件写 `slx_message_record` |
| `ruoyi-shlx-app/.../controller/AppMeController.java` `AppCertificationController.java` `AppMessageController.java` | 新增 12 个 `/app/**` 端点（ME-001..005、CERT-001..003、MSG-001..004） |
| `AppBookingService.java`（改） | 预约提交→通知老师；取消→通知老师；接受/拒绝/完成→通知学生（APPOINTMENT 类站内信） |
| `AppAuthService.java`（改） | bootstrap / UserSummary 接真实未读汇总、邮箱掩码、关注/粉丝计数；`loadFeatureSwitches()` 公开复用 |
| `ruoyi-system/.../controller/system/ShlxStudentCertController.java` + `service/ShlxStudentCertService.java` | 管理端 `GET /shlx/certifications/students`（cert:student:view，status/userId/keyword/时间/rejectCode 过滤+分页）、`GET …/{id}`（未带敏感令牌只回掩码）、`POST …/{id}/review`（cert:student:review，approve/reject，同步 `slx_app_user.cert_status` 并写站内信） |
| `script/sql/shlx_app_seed.sql`（改） | 追加林同学（9000000000000000301）的已审核 `slx_student_certification` 种子行 9000000000000000401 |

### 6.2 自验结果（EVD-005）

- 证据：`docs/99-assets/evidence/EVD-005-App实名认证审核与消息闭环S6-S10.md` + `EVD-005-TC-app-cert-message-verification.log` + `EVD-005-app-cert-message-verify.py`。
- 环境：本地 `ruoyi-admin.jar --server.port=8086`（真实 MySQL `shanliuxue_admin` + Redis db2）；admin 走真实「验证码（Redis 读 `global:captcha_codes:<uuid>`）+ RSA/AES 加密体」登录，再调管理端审核接口。
- 结果：**65 条断言全部 PASS（exit=0）**，DB 复核一致（两条认证记录 attempt_no 1 rejected / 2 approved、cert_status=approved、证件号密文不含明文、hash 64 位、消息 4 SYSTEM + 3 APPOINTMENT 均已读、预约 29 completed / 30 cancelled / 31 rejected）。
- 自验中修复：① 实名提交返回 `submittedAt` 微秒精度与状态查询 `datetime(3)` 毫秒不一致 → 统一截断毫秒；② 管理端审核 `@RepeatSubmit` 先于状态机 → 用不同请求体验证 40901；③ 8085 被本机 `aiep-focus-admin` 占用 → 本轮用 8086，不动其他项目进程。

### 6.3 仍未做 / 不夸大

- OCR 真实识别未接入（50301 明确提示，客户端手填）；`id_valid_from/id_valid_until` 列未落库（RF-06），有效期暂存 `ocr_result_json`，`validUntil` 返回 null。
- 管理端 `X-Sensitive-Token` 明文查看、影像签名 URL、敏感访问日志未实现（一律掩码）；审核未强制 `X-Idempotency-Key`（沿用 `@RepeatSubmit`）。
- 推送通道/每日上限（SC-146 后半）未做，本轮只有站内信入库。
- App 其余模块（一键/密码登录、找回密码、老师认证、首页/搜索/案例/排名榜/专业库/讲座/社区/商城/订单/积分/汇款/服务方案/AI/翻译/邀请等）与三端原生 UI 工程仍未建；`MATRIX.csv` 保持 通过 3 / 未执行 191，不宣称验收通过。
- 当前累计：App `/app/**` 31 个 x-api-id（EVD-004 19 + EVD-005 12，API-002 共 155 ops）；管理端新增 3 个 op（API-001 共 283 ops）。

### 6.4 下一步建议

1. 老师认证与入驻（API-APP-TCH-001..010 + 管理端 API-TEACHER-CERT-*），打通「注册→选教育从业者→认证→进入我的学生」的老师侧闭环。
2. App 首页/搜索/收藏选校（API-APP-HOME-*/SEARCH-*/ME-COLLECT 族），让「我的」聚合里的关注/收藏入口有数据来源。
3. 起 iOS/Android/HarmonyOS 三端原生工程骨架，把已完成的 31 个 `/app/**` 接口接端，再按 TC-003 2.0.0 跑真机/模拟器证据（此时才动 MATRIX）。


## 7. 第三切片（2026-12-27）：老师端入驻 → 管理端审核 → offer 墙 → 资料变更 → 预约

### 7.1 实现文件

| 文件 | 职责 |
|---|---|
| `ruoyi-shlx-app/.../service/AppTeacherService.java` | 概览（TeacherOverview）、资料 GET/PUT（多选上限 8；未认证写草稿、已认证生成/更新 pending 资料变更单）、提交审核（attempt_no 递增）、认证中心（实名/学历状态 + 驳回原因）、实名/学历提交（证件号密文 + HMAC + 掩码、`id_files_json`、`live_result_json`）、offer 墙列表（游标分页）/创建/删除（仅本人且非 approved）；非教育从业者 40313、未认证访问老师专属 40313、审核中 400 |
| `ruoyi-shlx-app/.../controller/AppTeacherMeController.java` `AppTeacherOfferController.java` | 新增 10 个 `/app/teacher/**` 端点（TCH-001..010） |
| `ruoyi-system/.../service/ShlxTeacherCertService.java` + `controller/system/ShlxTeacherCertController.java` | 管理端 `GET /shlx/certifications/teachers`（cert:teacher:view）、`GET …/{id}`（未带 X-Sensitive-Token 只回掩码）、`POST …/{id}/review`（cert:teacher:review；通过 → 名师主页 `booking_enabled=1` + `certified_at` + 同步 `app_user.cert_status`；驳回 → pending 的实名/学历置 rejected；重复审核 40901）、`GET /shlx/certifications/teacher-changes`（cert:change:view）、`POST …/teacher-changes/{id}/review`（cert:change:review；通过应用 after_json 到 `slx_teacher_profile`，驳回保留旧资料） |
| `ruoyi-system/.../service/ShlxOfferService.java` + `controller/system/ShlxOfferController.java` | 管理端 `GET /shlx/offers`（cert:offer:view）、`POST /shlx/offers/{id}/review`（cert:offer:review；仅 pending→approve/reject，approved→removed；拒绝/下架必填 rejectReason；40901/40902） |
| 站内信（`slx_message_record`） | 新增事件模板：TEACHER_CERT_SUBMITTED / TEACHER_CERT_REJECTED / TEACHER_CERT_APPROVED、OFFER_REJECTED / OFFER_APPROVED / OFFER_REMOVED、TEACHER_PROFILE_CHANGE_REJECTED / TEACHER_PROFILE_CHANGE_APPROVED |

### 7.2 自验结果（EVD-006）

- 证据：`docs/99-assets/evidence/EVD-006-App老师入驻审核与offer墙资料变更TCH-001-010.md` + `EVD-006-TC-app-teacher-onboarding-verification.log` + `EVD-006-app-teacher-onboarding-verify.py`。
- 环境：本地 `ruoyi-admin.jar --server.port=8086`（真实 MySQL `shanliuxue_admin` + Redis db2），新号随机手机号注册 → 选教育从业者 → 全链路无预置老师数据。
- 结果：**99 条断言全部 PASS（exit=0）**，DB 复核一致：`slx_app_user` identity=educator / cert_status=approved；`slx_teacher_certification` approved、attempt_no=2、证件号密文 46 字节且不含明文、hash 64 位、live_result_json 为 PASS、education_file_id/issue_date 落库；`slx_teacher_profile` city=深圳 / booking_enabled=1 / certified_at 非空；`slx_teacher_profile_change` 2 行（rejected/approved）；`slx_offer_wall_item` 2 行（rejected/removed，待审删除条目不存在）；站内信 10 条；学生预约新老师 accepted。
- 自验中修复：① `AppTeacherService` 漏 `import java.util.Map`、`ShlxTeacherCertService` 误用 `parseMapAny`（Object）→ 编译错误，改 `parseMap`；② 脚本中文 keyword 未 URL 编码；③ 脚本多算了 1 条站内信期望（实际 4 条）。均为脚本/自查问题，未发现产品逻辑缺陷。

### 7.3 仍未做 / 不夸大

- 第三方活体 SDK 未接入（`livenessResult` 为客户端上报原样落 `live_result_json` `source=client_reported`）；老师端 OCR 预填未做；`certificateType` 无物理列不落库；`id_valid_from/id_valid_until` 仍存 `id_files_json`（RF-06 待 CR）。
- 管理端 `X-Sensitive-Token` 明文查看 / 影像 URL / 敏感访问日志 / `X-Idempotency-Key` 强制校验未实现（沿用掩码 + `@RepeatSubmit`）；文件上传与签名 URL 未接（`imageUrl` / `proofFileUrl` 返回 null）。
- 老师版首页圈子流/发布动态/AI 小闪/邀请好友/关注搜索等与 App 其余模块（~114 ops）、三端原生 UI 工程仍未建；`MATRIX.csv` 保持 通过 3 / 未执行 191，不宣称验收通过。
- 当前累计：App `/app/**` **41** 个 x-api-id（EVD-004 19 + EVD-005 12 + EVD-006 10，API-002 共 155 ops）；管理端新增 10 个 op（EVD-005 3 + EVD-006 7，API-001 共 283 ops）。

### 7.4 下一步建议

1. App 首页/搜索/名师列表公开侧数据补齐（HOME-*/SEARCH-* 族）+ 文件上传/签名 URL 服务（图片类接口当前只有 fileId）。
2. 老师版首页圈子内容流与发布动态（TCH-011..015 已实现部分，补齐首页数据聚合与收藏/关注）。
3. 起 iOS/Android/HarmonyOS 三端原生工程骨架并接已完成的 41 个 `/app/**` 接口，按 TC-003 2.0.0 跑真机/模拟器证据（此时才动 MATRIX）。

## 8. 第四切片（2026-12-27）：学生侧「发现 → 选校 → 收藏 / 关注 → 我的」闭环

- 用户 2026-12-27 再次回复「继续」后，在 `ruoyi-shlx-app` 按 `API-002-app.yaml` 实现学生侧「发现—选校—收藏—关注—我的」闭环（14 个 `/app/**` 端点，累计 55 个）：

### 8.1 实现文件

| 文件 | 职责 |
|---|---|
| `ruoyi-shlx-app/.../service/AppSchoolService.java` | 我的选校：列表（游标=offset、total、按加入时间倒序）、添加（published 院校校验 404、tier 可空或 SPRINT/CORE/SAFETY、已存在幂等、超过 20 条 42215）、设置档位、删除、两所对比（均为本人选校项否则 404；同一所/缺参 400；7 行：worldRank/regionRank/acceptanceRate/totalCostUsd/tuitionUsd/accommodationUsd/livingUsd，取自 master 招生面板；对比不累加 browse_count） |
| `ruoyi-shlx-app/.../service/AppInteractionService.java` | 收藏：六类（university/major/case/teacher/post/topic）快照校验存在性、收藏幂等返回原 `savedAt`（时间截断毫秒与 `datetime(3)` 对齐）、取消收藏幂等 ack、列表 kind 过滤 + 游标分页 + total；关注：`following`（USER + teacher）/`followers`（target_type=USER 且 target_id=本人）列表、关注/取关用户与名师（目标须存在/正常/已认证老师，关注自己 400，缺 following 400）、粉丝数统一按 `target_type in ('USER','teacher')` 统计、列表不回显手机/邮箱 |
| `ruoyi-shlx-app/.../service/AppDiscoverService.java` | 热门搜索（global/community/mall，published + 时间窗，limit 20，heat=null）→ 综合搜索（q 必填 ≤50 字、scope=all/university/teacher/community/case、LIKE 转义 `%_\`、totals 七域、all 返回 universities/teachers/posts 数组；帖子带 authorName/topicTags/liked/favorited）→ 首页（游客可传 identity 预览、已登录以服务端身份为准；9 区块 order 1..9；banner 无数据源 visible=false；双卡按身份 Q2；金刚区固定 7 入口按身份排序、无已上架服务方案时隐藏 solutions；unreadCount 来自消息表） |
| `ruoyi-shlx-app/.../service/AppContentService.java` | 小改：`universityDetailForCompare`（不计浏览）+ `universitySummary`/`teacherSummary` 提为 public；`universityDetail(long, boolean countBrowse)` |
| `ruoyi-shlx-app/.../controller/AppSchoolController.java` `AppCollectionController.java` `AppFollowController.java` `AppDiscoverController.java` | 新增 14 个端点：SCHOOL-001..005、ME-007/008/009/011/014、TEACHER-003、SEARCH-001/002、HOME-001 |
| `backend/script/sql/shlx_app_seed.sql` | 追加 S11–S14 示例种子：热门搜索 8 条（global 5 / community 2 / mall 1）、专业 2、成功案例 2、话题 2、帖子 2、科研讲座 1、排名榜单 1 + 名次 4（均标记「示例」） |

> 状态约定：内容表 `status='published'`；`slx_app_follow` 用户关注 `target_type='USER'`、名师关注 `target_type='teacher'`（小写）；`slx_app_interaction` `action_type='FAVORITE'`、`target_type` 为 kind 小写；x-access student 校验沿用 `AppBookingService` 口径（未选身份或 EDUCATOR → 40311「请先选择学生身份」）。

### 8.2 自验结果（EVD-007）

- 证据：`docs/99-assets/evidence/EVD-007-App学生选校收藏关注搜索首页S11-S14.md` + `EVD-007-TC-app-student-discover-verification.log` + `EVD-007-app-student-discover-verify.py`。
- 环境：本地 `ruoyi-admin.jar --server.port=8086`（真实 MySQL `shanliuxue_admin` + Redis db2），随机新号 137****5045 → 选 UNDERGRADUATE → 全程无预置个人数据。
- 结果：**107 条断言全部 PASS（exit=0）**，DB 复核一致（清理临时账号互动数据后 school_choice/interaction/follow 均 0，种子保留：hot_search 8、major 2、global_case 2、topic 2、post 2、lecture 1、ranking_board 1 + item 4、university 4）。覆盖：身份门禁 401/40311；选校 4 所（SPRINT/CORE/无档位→SAFETY/SAFETY）、幂等、分页、档位、7 维对比、越权 404、上限 20→42215、删除；收藏六类 total=6、kind 过滤、幂等 savedAt、取消/再收藏；关注林同学与陈立、粉丝/关注列表、名师主页同步 following/followerCount、越权/自关注/不存在校验、我的摘要 followingCount=2/followerCount=0；热搜三场景、综合搜索「墨尔本大学」（院校 1/帖子 2/案例 1）与「教育学」（专业 1/案例 1/帖子 1）、scope 过滤、空结果、游客可搜；首页 9 区块、三种身份双卡与金刚区顺序、banner 隐藏、热门院校/案例/讲座、未读数与消息汇总一致。
- 自验中修复（2 处产品缺陷 + 5 处脚本问题）：① `collect` 的 `savedAt` 原用 `LocalDateTime.now()`（微秒）与 `datetime(3)` 落库不一致，重复收藏幂等读库返回毫秒值导致两次 `savedAt` 不同 → 统一 `truncatedTo(ChronoUnit.MILLIS)`；② `publicUserSummary` 的 `followerCount` 只统计 `target_type='USER'`，名师被关注记 `target_type='teacher'` 导致关注列表与名师主页/搜索 followerCount 不一致 → 改为 `target_type in ('USER','teacher')`；③–⑦ 脚本问题（临时 ID 超 BIGINT 范围、上限用例临时行数少 1、缺 tier 提示语口径、搜索「申请经验」只匹配标题/正文、前轮失败运行残留关注行导致不可重跑，已加临时账号清理）。修复后重建重启 8086 复跑 107 条全绿。

### 8.3 仍未做 / 不夸大

- 三端原生 UI 工程仍未建（本轮无 UI 验收）；首页 banner 无数据源（banner 区块 visible=false）、`slx_service_plan` 无已上架数据（金刚区「解决方案」隐藏，实际 6 项）；`logoUrl`/`imageUrl`/`coverUrl` 恒 null（文件上传与签名 URL 未接）。
- `SEARCH-001` 的 major/case/program/mall 仅 totals 计数无结果数组；`heat` 未落热值；首页区块开关/条数为代码内置未接配置表；关注/粉丝仅覆盖用户与名师，圈子/话题关注、粉丝通知未做；管理端 App 内容运营后台未建。
- App 其余约 97 个 op（一键/密码登录、找回密码、协议、关于、注销、商城/订单/积分、社区发帖评论点赞、讲座报名、案例/专业库/排名榜/招生项目/服务方案、学分转化、AI 小闪、翻译、邀请、推送设备、汇款等）与三端原生工程仍未建。
- `MATRIX.csv` 保持 通过 3 / 未执行 191，不宣称验收通过；本轮改动未 git commit/PR（用户未要求）。
- 当前累计：App `/app/**` **55** 个 x-api-id（EVD-004 19 + EVD-005 12 + EVD-006 10 + EVD-007 14，API-002 共 155 ops）；管理端新增 10 个 op（EVD-005 3 + EVD-006 7，API-001 共 283 ops）。

### 8.4 下一步建议

1. 管理端 App 内容运营后台（Banner / 热门搜索 / 专业库 / 成功案例 / 话题 / 讲座 / 排名榜 / 服务方案 的 CRUD 与上下架），让首页 banner 与金刚区「解决方案」有数据源、区块开关/条数可配置。
2. 文件上传与签名 URL（FILE-001/002、管理端图片上传）补齐 `logoUrl`/`imageUrl`/`coverUrl`/`proofFileUrl`。
3. 社区内容流（发帖/评论/点赞/话题）与讲座报名，打通「帖子收藏/关注话题」后的真实互动。
4. 起 iOS/Android/HarmonyOS 三端原生工程骨架并接已完成的 55 个 `/app/**` 接口，按 TC-003 2.0.0 跑真机/模拟器证据（此时才动 MATRIX）。

## 9. 第五切片（2026-12-27）：管理端 App 内容运营后台（服务方案 / 科研讲座 / 话题 / 搜索热词）

- 用户 2026-12-27 再次回复「继续」后，在管理端 `ruoyi-system` 按 `API-001`（`API-001-FIELDS-004` §2.7–2.10 / §3.19–3.37）实现内容运营后台 **19 个 op**，打通「后台配置 → 发布 / 下线 → App 首页金刚区「解决方案」、科研讲座区块、热门搜索与首页热词」的运营闭环（App 侧 55 个 `/app/**` op 不变）。

### 9.1 实现文件

| 文件 | 职责 |
|---|---|
| `ruoyi-system/.../service/ShlxContentSupport.java` | 包私有工具类：租户/时间/ID 解析与参数校验、ISO 8601 输出、两位小数金额校验与格式化、JSON 数组解析、`publishVersion`（`slx_content_version` version_no=max+1、旧版本 is_current=0、新快照 is_current=1）、`offlineVersion`（is_current 全 0）、分页与排序白名单、LIKE 转义、40902 并发校验 |
| `.../service/ShlxServicePlanService.java` + `controller/system/ShlxServicePlanController.java` | 服务方案 `/shlx/service-plans` 6 op（`content:plan:view/edit/publish`）：LIST/CREATE/GET/UPDATE/PUBLISH/OFFLINE；新建 draft；发布校验 name≤200 与 priceMax≥priceMin（40002）；offline 仅 published（40901） |
| `.../service/ShlxLectureService.java` + `controller/system/ShlxLectureController.java` | 科研讲座 `/shlx/lectures` 6 op（`content:lecture:view/edit/publish`）：列表（universityId/teacherId 走 `json_contains`、publishedFrom/To 时间窗）/新建/详情/更新/发布（published_at 为空补当前时间）/下线；title≤200、durationSeconds≥0、playCount≥0、universityIds/teacherIds 数字数组 |
| `.../service/ShlxTopicService.java` + `controller/system/ShlxTopicController.java` | 话题 `/shlx/topics` 5 op（`ugc:topic:view/edit`）：列表/新建（name 唯一，重名 40903）/详情/更新/`/recommend`（action ∈ recommend/unrecommend/top/untop/disable/enable；top→min(sort)-1、untop→max(sort)+1；disable→offline、enable→published） |
| `.../service/ShlxHotSearchService.java` + `controller/system/ShlxHotSearchController.java` | 搜索热词 `/shlx/hot-searches` 2 op（`content:hot:view/edit`）：GET（可选 scene，enabled/disabled 映射 + updatedAt）；PUT 全量覆盖（带 id 更新、无 id 新增、未出现删除；id 不存在 40401、id 重复 40001、startAt>endAt 40001、expectedUpdatedAt 40902），enabled↔库内 published、disabled↔offline，与 App `/app/search/hot` 只读 published + 时间窗口径一致 |

> 状态约定：`slx_content_version.biz_type` 用 `service_plan` / `lecture`；话题无独立 publish op（enable 只改 status 不写版本）；管理端写操作经 `@Log` 落 `sys_oper_log`。已知偏差：App 读主表 `status='published'` 不读版本快照，已发布对象编辑后 App 即时可见（快照仅作审计）。

### 9.2 自验结果（EVD-008）

- 证据：`docs/99-assets/evidence/EVD-008-App内容运营后台服务方案讲座话题热词.md` + `EVD-008-TC-admin-content-ops-verification.log` + `EVD-008-admin-content-ops-verify.py`。
- 环境：本地 `ruoyi-admin.jar --server.port=8086`（PID 62661）+ 真实 MySQL `shanliuxue_admin` + Redis db2；admin 走加密登录（/auth/code → 验证码 → AES+RSA）。
- 结果：**125 条断言全部 PASS（exit=0）**，DB 复核回到基线（服务方案 0 / 讲座 1 / 话题 2 / 热词 8 全 published / content_version 0，无 EVD008 前缀与「示例」热词残留）。
- 覆盖要点：
  - 未登录访问 `/shlx/service-plans` → 40101。
  - 服务方案：参数校验（40001/40002）、新建 draft 与价格格式化、列表过滤/排序/非法参数 40001、编辑保留 draft、发布（v1→v2，旧版本 is_current=0，v3 为下线后重新发布，remark 与 snapshot_json 落库）、40902 并发、40901 重复下线、40401 不存在；App 首页金刚区 6→7→6→7 项（solutions 位于 lectures 后、ai 前，order=6）。
  - 科研讲座：时长/发布时间/院校数组/播放量校验、universityId/teacherId JSON 列隔离、publishedFrom/To 时间窗、发布保留显式 publishedAt 与自动补当前时间、App 首页 lectures 1→2→3→2 条且按 sort asc, id desc。
  - 话题：重名/改名冲突 40903、500 字简介上限、enable/recommend(sort=5)/unrecommend/top(sort 0)/untop(sort 3)/disable/enable 动作语义。
  - 搜索热词：GET 8 条（global 5/community 2/mall 1）、PUT 校验 40001/40401/40902、全量覆盖 12 条（新增 4 / 停用 2 / 改序）、App global 5 条（新词第 1，停用/已过期/未开始不展示）、mall 空、community 3 条、首页 hotKeywords 同步；删除临时热词后 11 条（物理删除 1 行）；恢复原始 8 条（原 id）后 App 三场景与首页恢复种子，旧 expectedUpdatedAt 再 PUT 40902。
- 自验中处理的问题（均为脚本/数据问题，未发现产品缺陷）：① 未登录返回 40101 而非 401；② 全量覆盖不可给已删种子行恢复原 id → 改为种子停用 + 临时热词删除验证删除语义；③ 首次异常退出残留与一次手工清理误删种子热词 → 脚本加 EVD008 预清理、种子按 `shlx_app_seed.sql` 恢复并复核；④ @RepeatSubmit 5 秒同参拦截 → 写用例使用不同 body。

### 9.3 仍未做 / 不夸大

- 三端原生 UI 工程仍未建（本轮无 UI 验收）；FIELDS-003 组（内容数据源/专业/榜单/案例 25 op）与 FIELDS-004 的 `ugc-hot-spots` / `rate-hot-universities` 未实现；Banner 无数据源/无 API；`slx_service_plan` 无 App 侧列表/详情接口；帖子加精 `API-POST-FEATURE` 未做。
- 文件上传（FILE-001/002）与签名 URL 未接：`coverFileId`/`videoFileId` 仅存 ID；`slx_content_version` 快照目前被 App 忽略（见 9.1 已知偏差）；话题 enable 不写版本。
- App 其余约 97 个 op 未实现；`MATRIX.csv` 保持 通过 3 / 未执行 191，不宣称验收通过；本轮改动未 git commit/PR（用户未要求）。
- 当前累计：App `/app/**` **55** 个 x-api-id（EVD-004 19 + EVD-005 12 + EVD-006 10 + EVD-007 14，API-002 共 155 ops）；管理端新增 **29** 个 op（EVD-005 3 + EVD-006 7 + EVD-008 19，API-001 共 283 ops）。

### 9.4 下一步建议

1. 文件上传与签名 URL（FILE-001/002 + 管理端图片上传），补齐 `logoUrl` / `imageUrl` / `coverUrl` / `coverFileId` / `videoFileId` 的真实文件链路。
2. FIELDS-003 组（内容数据源/专业/榜单/案例 25 op）与 FIELDS-004 剩余 2 op（`ugc-hot-spots` | `rate-hot-universities`），让 App 专业库/案例库/排名榜/热搜热点都有后台数据源。
3. App 侧补服务方案列表/详情与讲座详情/报名接口，把「解决方案」「科研讲座」入口从首页延伸到详情页。
4. 起 iOS/Android/HarmonyOS 三端原生工程骨架并接已完成的 55 个 `/app/**` 接口，按 TC-003 2.0.0 跑真机/模拟器证据（此时才动 MATRIX）。


## 10. 第六切片：文件上传闭环（App FILE-001/002 + 管理端 FILE-UPLOAD-TOKEN / FILE-PREVIEW + 业务 URL 解析）

- 用户 2026-12-27 再次回复「继续」后，按 `API-002-app`（FILE-001/002）与 `API-001`（`API-001-FIELDS-004` §2.13 / §3.42–3.43）实现文件上传闭环；本机未部署对象存储（MinIO 127.0.0.1:9000 未运行），采用「本地磁盘 `shanliuxue-admin/backend/data/shlx-files` + HMAC-SHA256 短时签名 URL」承载签名直传（PUT）与签名读取（GET），契约 URL 形态与状态机（ticket → PUT → complete READY）不变。

### 10.1 实现文件

| 文件 | 职责 |
|---|---|
| `ruoyi-system/.../service/ShlxFileStorage.java` | 本地签名存储组件：`shlx.file.*` 配置（storage-dir/base-url/upload-expire-seconds=600/preview-expire-seconds=300/sign-secret）；HMAC-SHA256 签名（`METHOD\|fileId\|expires`）与验签；`uploadUrl`（PUT，可带 `&sha256=`）/ `publicUrl` / `signedUrl`（GET，可带 `&wm=`）；`store`（边写边算 SHA-256 + 计数，超声明即清理临时文件）；`path` 防穿越；`watermarkIfImage`（Java2D 斜向平铺水印，webp/gif/非图原样返回） |
| `ruoyi-system/.../service/ShlxFileService.java` + `controller/system/ShlxFileController.java` | 管理端文件：`POST /shlx/files/upload-token`（API-FILE-UPLOAD-TOKEN：登录即可；type 白名单外 70002、超 500MB 70001、sha256 非 64hex 40001；落库 slx_file create_dept/create_by=管理员）；`GET /shlx/files/{id}/preview`（API-FILE-PREVIEW：不存在 40401、未上传 40002；私有文件需 `X-Sensitive-Token` 否则 40103，写 `slx_sensitive_access_log` scene=FILE_PREVIEW；返回 previewUrl(带 wm)/expiresAt/watermarkText/expiresInSeconds=300）；`PUT/GET /shlx/files/{id}/content`（签名直传/读取，wm 非空叠加水印） |
| `ruoyi-shlx-app/.../service/AppFileService.java` + `controller/AppFileController.java` | App 文件：`POST /app/files/upload-url`（FILE-001：11 种 purpose 的类型/上限/敏感属性规则表，缺参 40001、类型或上限不符 40002）；`PUT /app/files/{id}/content`（验签、Content-Type 一致、大小/校验和核对，不符删文件 40002，已完成 40901）；`POST /app/files/{id}/complete`（FILE-002：归属 40401、未上传 40002、checksum 40001/40002，幂等 READY）；`GET /app/files/{id}/content`（公开直读，私有需 GET 签名 40301） |
| `ruoyi-shlx-app/.../service/AppFileUrlResolver.java` | 业务 URL 解析：slx_file 无记录或 sha256 空 → null；is_private=1 或 preferSigned → 300s 签名 URL；否则 `/app/files/{id}/content` |
| 业务服务改写 | `AppAuthService`（UserSummary.avatarUrl ← `slx_app_user.avatar_file_id`）、`AppContentService`（UniversitySummary.logoUrl ← logo_file_id、UniversityDetail.heroImageUrl ← cover_file_id、TeacherSummary.avatarUrl ← 老师 slx_app_user.avatar_file_id、OfferWallItem.imageUrl ← proof_file_id 签名 URL）、`AppDiscoverService`（/app/home 推荐案例与科研讲座 coverUrl ← cover_file_id）、`AppTeacherService`（老师端 offer imageUrl ← proof_file_id）、`AppInteractionService`（公开用户摘要 avatarUrl）、`AppRateTestService`（推荐老师 avatarUrl）；`application.yml`：`security.excludes` 增 `/shlx/files/*/content`，新增 `shlx.file.*` |

### 10.2 自验结果（EVD-009）

- 证据：`docs/99-assets/evidence/EVD-009-App与管理端文件上传闭环.md` + `EVD-009-TC-file-upload-verification.log` + `EVD-009-file-upload-verify.py`。
- 环境：本地 `ruoyi-admin.jar --server.port=8086` + 真实 MySQL `shanliuxue_admin` + Redis db2 + 本地 `data/shlx-files`。
- 结果：**63 条断言全部 PASS（exit=0）**，DB 复核回到基线（slx_file 0、slx_sensitive_access_log 0、lecture/global_case cover_file_id、offer 1201 proof_file_id、陈立 avatar_file_id 均为 null）。
- 覆盖要点：
  - App FILE-001：未登录 401；purpose 缺/非法、contentType/fileSize 缺 40001；STUDENT_CERT_FRONT 传 pdf 40002；AVATAR 超 2MB 40002；合法返回 ticket（fileId/uploadUrl/method=PUT/headers/expiresAt），落库 is_private=0、sha256 空。
  - App 签名直传：无签名/伪造/过期/Content-Type 不一致 40002；实传小于声明 40002 不落盘；超过声明 40002 流式截断；合法返回 size+sha256 并落库；已完成再 PUT 40901。
  - App FILE-002：未上传 40002；checksum 非法 40001、不符 40002；正确 READY 且幂等；不存在/他人 fileId 40401。
  - 读取保护：公开文件直读 200 字节一致；私有证件 is_private=1，无签名/伪造 40301，有效 GET 签名 200 字节一致。
  - 业务 URL：头像（PATCH /app/me → UserSummary.avatarUrl；/app/me/summary）、老师头像（/app/teachers 列表）、offer 凭证（/app/teachers/{陈立} offers[].imageUrl 带 expires+sig）均可直读 200；讲座/案例 cover_file_id 绑定管理端上传封面后 `/app/home` coverUrl 回显 App 公开直读 URL，恢复 null 后回 null。
  - 管理端 FILE-UPLOAD-TOKEN：未登录 40101；缺 fileName 40001；不支持类型 70002；超 500MB 70001；非法 sha256 40001；合法 uploadUrl 带 `&sha256=` 直传成功；声明 sha256 不符 40002 且不落盘。
  - 管理端 FILE-PREVIEW：不存在 40401；未上传 40002；公开文件无需令牌，previewUrl 直读 200 且带水印（977→2256 字节），不写敏感访问日志；私有文件无/错 X-Sensitive-Token 40103；Redis 注入 `000000:shlx:sensitive_token:<tok>` 后带 header 200（isPrivate=true、watermarkText=admin+时间、expiresInSeconds=300），slx_sensitive_access_log 新增 1 行（scene=FILE_PREVIEW、operator_id=create_by=1、ip=127.0.0.1），previewUrl 直读 200 带水印（942→1979 字节），篡改 sig 40301。
- 自验中处理的问题（脚本/数据问题，未发现产品代码缺陷）：① 「过期签名」用例改为 expires=now−5；② 用 `redis-cli MONITOR` 发现 RedisUtils 实际键带租户前缀 `000000:shlx:sensitive_token:<tok>`（非 `global:`），脚本与 EVD 口径已改正；③ 管理端上传公开封面经 App 侧统一解析为 `/app/files/{id}/content`（同一 slx_file 记录、公开可读）；④ 一次清理 SQL 条件过宽误删 3 条种子 App 用户，已按 `shlx_app_seed.sql` 原样恢复（原 id），清理改为精确按本次测试 userId。

### 10.3 仍未做 / 不夸大

- 三端原生 UI 工程仍未建（本轮无 UI 验收）；`X-Sensitive-Token` 只校验不签发（A8 OTP 未实现）；真实 OSS 未接（本地磁盘 + HMAC 签名替代）；webp/gif 水印原样返回；讲座视频播放未接。
- 仍为 null 的 URL 字段：App 品牌 logo、社区帖子作者头像 `authorAvatarUrl` / 帖子封面 `coverUrl`、`/app/search` 帖子作者头像、预约列表/详情学生与老师头像 `studentAvatarUrl`/`teacherAvatarUrl` 等。
- FIELDS-003 组 25 op、FIELDS-004 剩余 2 op（`ugc-hot-spots` / `rate-hot-universities`）未实现；`slx_service_plan` 无 App 侧列表/详情；帖子加精、社区内容流与讲座报名未做；App 其余约 97 个 op 未实现。
- `MATRIX.csv` 保持 通过 3 / 未执行 191，不宣称验收通过；本轮改动未 git commit / PR（用户未要求）。
- 当前累计：App `/app/**` 55 个契约 x-api-id（EVD-004..007）+ 2 个文件契约 op（EVD-009，FILE-001/002）与 2 个签名直传/读取端点；管理端新增 29 个 op（EVD-005 3 + EVD-006 7 + EVD-008 19）+ 2 个文件契约 op（FILE-UPLOAD-TOKEN / FILE-PREVIEW）与 2 个签名直传/读取端点。

## 11. 第七切片：App 内容消费闭环（服务方案 PLAN-001/002、科研讲座 LECTURE-001..003、全球案例 CASE-001..003、招生项目 PROGRAM-001..003）

- 用户 2026-12-28 回复「继续开发」后，按 `API-002-app` 契约（11 个 `x-api-id`：API-APP-PLAN-001/002、API-APP-LECTURE-001..003、API-APP-CASE-001..003、API-APP-PROGRAM-001..003）与 `API-001-FIELDS-003` §2.15 案例 JSON 建议、`API-001-FIELDS-004` §2.4 机构状态口径，实现 App 侧「服务方案 / 科研讲座 / 全球案例 / 招生项目」内容消费闭环，并由 EVD-008 的管理端运营发布接口驱动（草稿/下线不可见，发布后可见）。

### 11.1 实现文件

| 文件 | 职责 |
|---|---|
| `ruoyi-shlx-app/.../service/AppLibraryService.java` | 内容消费服务：`listServicePlans` / `getServicePlan`（只读 published；country 精确、stage upper 比较；sort asc, id desc；priceRange 文案 min-max unit / min起 unit / 最高 max unit；详情追加 intro/includedServices/audienceDetail）；`listLectures` / `getLecture`（详情 `play_count+1` 并返回新 viewCount；relatedUniversities 由 `university_ids` JSON 经 `universitySummaryById`；relatedTeachers 由 `teacher_ids` JSON 经 `teacherSummaryById`（仅 approved）；recommendations 其他 published 限 3；progressSeconds 登录查进度、游客 0；streamUrl 按 `video_file_id` 公开解析，无则 null；playbackType="RECORDED"）；`saveLectureProgress`（校验 positionSeconds 非负整数且不超时长，completed 缺省 = duration>0 && position>=duration，按 (tenant,user,lecture) 唯一键 update/insert，返回 `{success:true,message:"观播进度已保存"}`）；`listCases` / `getCase` / `likeCase`（keyword→title；stage/country/majorDirection 按 apply_info_json 键或兼容键 + tag_codes JSON 包含；卡片 gpa/ielts 取 background_info_json，admissionUniversityName/admissionStage 取 apply_info_json，空则 null；详情 author=TeacherSummary、applicationIntention/background JSON 对象（空则 `{}`）、liked/followed（登录判定 `slx_app_interaction` LIKE/case 与 `slx_app_follow` teacher）、relatedCases 限 3；点赞幂等写/删 `slx_app_interaction` 并同步 `like_count`（取消用 greatest(...,0)））；`listProjects` / `getProject` / `getServiceQr`（只读 published；keyword→项目名/院校中英文名；stage→major_tags JSON 包含或名称/学期文案模糊；country→关联院校 country_code；universityRank 解析数字或 topN（1..2000，非法 400）→ slx_university_ranking scope='world' rank_no<=N EXISTS；卡片 tuition=Money(total_cost_max_usd, USD)；详情加 universityId/acceptanceRate=admission_rate_max 小数口径/applicationDeadline=deadline_text/applicationTerm=term_text/majorIntro=intro_rich/totalCost/applicationFee/serviceQrAvailable；`resolveServiceQr`：机构（status 非 disabled 且 service_qr_file_id 可解析）→ 否则全局 `slx_customer_service_config`（status='enabled'）→ 均无返回 null，PROGRAM-003 抛 404「暂未配置客服二维码」）；`money()` 生成 `{amount: 去尾零字符串|null, currency:"USD", exchangeRateDate:null, sourceName:null, sourceYear:null}` |
| `ruoyi-shlx-app/.../controller/AppServicePlanController.java` | `GET /app/service-plans`（PLAN-001）、`GET /app/service-plans/{planId}`（PLAN-002），guest |
| `ruoyi-shlx-app/.../controller/AppLectureController.java` | `GET /app/lectures`（LECTURE-001，guest）、`GET /app/lectures/{lectureId}`（LECTURE-002，guest+登录回显进度）、`PUT /app/lectures/{lectureId}/progress`（LECTURE-003，需登录） |
| `ruoyi-shlx-app/.../controller/AppCaseController.java` | `GET /app/cases`（CASE-001，guest）、`GET /app/cases/{caseId}`（CASE-002，guest+登录回显 liked/followed）、`PUT /app/cases/{caseId}/like`（CASE-003，需登录） |
| `ruoyi-shlx-app/.../controller/AppProgramController.java` | `GET /app/enrollment-projects`（PROGRAM-001）、`GET /app/enrollment-projects/{projectId}`（PROGRAM-002）、`GET /app/enrollment-projects/{projectId}/service-qr`（PROGRAM-003），guest |
| `backend/script/sql/shlx_app_seed.sql` | 末尾追加示例机构 `slx_institution` 9000000000000002101「闪留学示例服务中心」（enabled，service_qr_file_id NULL）与招生项目 `slx_enrollment_project` 9000000000000002001「墨尔本大学教育学硕士项目」、9000000000000002002「悉尼大学信息技术硕士项目」（已执行入库） |

### 11.2 自验结果（EVD-010）

- 证据：`docs/99-assets/evidence/EVD-010-App内容消费闭环服务方案讲座案例招生项目.md` + `EVD-010-TC-content-library-verification.log` + `EVD-010-content-library-verify.py`。
- 环境：本地 `ruoyi-admin.jar --server.port=8086` + 真实 MySQL `shanliuxue_admin` + Redis db2 + 本地 `data/shlx-files`。
- 结果：**108 条断言全部 PASS（exit=0）**，DB 复核回到基线（service_plan 0、lecture 1801 play_count 128、lecture_progress 0、case 1651 like_count 12 / 1652 8 且 JSON 均 NULL、enrollment_project 2、institution service_qr_file_id NULL/enabled、customer_service_config 0、slx_file 0、interaction 0、follow 0、测试用户残留 0）。
- 覆盖要点：
  - PLAN-001/002：管理端新建两份方案（draft 对 App 不可见）→ 发布 A → 列表 total=1 且 priceRange="19800-39800 元"、字段/筛选完全一致 → 发布 B → sort 升序（A -5 前、B -4 后；B priceRange="9800起 元"）→ country=AU/US、stage=master（小写）、组合筛选 → limit=1/cursor=1 分页 → 下线后 total=0、详情 404。
  - LECTURE-001..003：种子讲座 1 条（viewCount 128）→ 游客详情 viewCount=129 且 DB play_count=129、relatedUniversities=[墨尔本大学(rank 13/QS)、悉尼大学]、relatedTeachers=[陈立 verified=true]、recommendations=[]、playbackType=RECORDED、streamUrl=null、progressSeconds=0 → LECTURE-003 未登录 401、缺参/负数/非整数/超时长 400、不存在 404、保存 120 落 1 行 completed=0、重复保存幂等仍 1 行、3600+completed=true → 3600/1、1800+completed=false → 1800/0 且 last_played_at 非空 → 已登录详情 progressSeconds=1800、viewCount=130 → 管理端发布第二场讲座后 list total=2 且 recommendations 含新讲座。
  - CASE-001..003：基线 2 条（1651 陈立 like_count 12、1652 周岚 like_count 8；JSON 为空时 gpa/ielts/admissionUniversityName/admissionStage 均 null）→ keyword=墨尔本命中 1651 → 临时写入 apply_info_json/background_info_json 后 stage=master 2 条/bachelor 0 条、country=AU→1651、HK→1652、majorDirection=计算机→1652、教育学→1651、组合→1652，卡片 gpa=3.4/4、ielts=7.0、admissionUniversityName=墨尔本大学、admissionStage=master → CASE-002 详情 author={0201,陈立,verified,followerCount=0}、story/analysis 原文、applicationIntention/background 原样回显、liked/followed=false、relatedCases=[1652] → CASE-003 未登录 401/缺参 400/非法 400/不存在 404 → 点赞 {liked:true,likeCount:13}、like_count=13、slx_app_interaction 1 行（LIKE/case/标题）、重复点赞幂等 → 关注陈立后 followed=true → 取消点赞 {liked:false,likeCount:12}、like_count=12、互动行删除、重复取消幂等；取关后 followed=false。
  - PROGRAM-001..003：基线 2 条（2001 墨尔本/2002 悉尼，sort 升序），2001 卡片 tuition={amount:"68000",currency:"USD",exchangeRateDate:null,sourceName:null,sourceYear:null}、tags=[教育学,硕士]、duration="2 年"；keyword=墨尔本/信息技术 各 1 条、stage=硕士 2 条/计算机 1 条(2002)/博士 0 条、country=AU 2 条/US 0 条、universityRank=20→2 条/15→1 条(2001)/top100→2 条/abc→400、分页 limit=1/cursor=1；2001 详情 universityId=0101、acceptanceRate=0.6、applicationDeadline="2026-10-31"、applicationTerm="2026 秋季"、majorIntro、totalCost{68000 USD}、applicationFee{100 USD}、serviceQrAvailable=false；PROGRAM-003 未配置 404「暂未配置客服二维码」；管理端 upload-token 上传二维码并绑定机构 2101 后 serviceQrAvailable=true、PROGRAM-003 200 {qrImageUrl=…/app/files/{fid}/content, institutionName="闪留学示例服务中心", institutionLogoUrl:null, expiresAt:null} 且直读 200 字节一致（1047 字节）；机构解绑 + 全局 config enabled → 回退全局（institutionName=null）；机构配置优先；机构 disabled → 回退全局；恢复后删全局 → 仅机构；2002 同机构同二维码。
  - DB 复核：见 EVD-010 日志末尾与上文基线一致（所有临时改动已清理）。
- 口径与偏差（如实记录）：① `slx_enrollment_project` 无 stage/country/rank 列：stage 用 major_tags JSON 包含 + 项目名/学期文案近似、country 走关联院校 `country_code`、universityRank 走世界排名名次上限；② 案例 JSON 键名 `applyStage/targetCountries/targetMajor/universityName` 与 `gpa/ielts` 为本轮约定（对应 FIELDS-003 §2.15 建议，筛选兼容 stage/country/admissionUniversityName/admissionStage）；③ LECTURE-002 每次访问 `play_count+1`（EVD 后恢复 128）；④ 管理端 SERVICE-PLAN/LECTURE/FILE 操作复用了 EVD-008/EVD-009 既有接口做前置造数，不重复计数。

### 11.3 仍未做 / 不夸大

- 三端原生 UI 工程仍未建（本轮无 UI 验收）；讲座真实视频流未接（`video_file_id` 为 null → `streamUrl` null）；`play_count+1` 为详情访问计数，不等于真实播放完成。
- 招生项目筛选为近似匹配（缺结构化列）；案例 JSON 键名若后续调整需同步兼容。
- App 其余未实现 op（FIELDS-003 组 25 op、社区内容流、讲座报名/评论、支付、AI 小闪、翻译、圈子等）；A8 OTP / `X-Sensitive-Token` 签发仅校验、A9 审计日志前端页、真实 OSS 未接。
- `MATRIX.csv` 保持 通过 3 / 未执行 191，不宣称验收通过；本轮改动未 git commit / PR（用户未要求）。
- 当前累计（截至 0.7.0）：App `/app/**` 契约 x-api-id 55 个（EVD-004..007）+ 文件 2 个（EVD-009）+ 内容消费 11 个（EVD-010）；管理端新增 29 个 op（EVD-005 3 + EVD-006 7 + EVD-008 19）+ 文件 2 个契约 op（EVD-009）。

## 12. 第八切片（2026-12-28）：App 账户 / 协议 / 积分 / 设备补齐 S8（19 个 op）

### 12.1 本轮实现

| 文件 | 内容 |
|---|---|
| `ruoyi-shlx-app/.../auth/AppPasswordHasher.java` | PBKDF2-HMAC-SHA256 密码哈希（120000 次迭代、16 字节随机盐、256 位密钥；格式 `pbkdf2$迭代$salt$hash`，常量时间比较） |
| `ruoyi-shlx-app/.../auth/AppAuthService.java` | AUTH-003 密码登录、AUTH-004 一键登录（开发模拟适配器：`mock-<11位手机号>` 或 Redis 一次性键 `shlx:app:oneclick:<token>`）、AUTH-005 验证码找回密码并直接登录、AUTH-008 改密；所有登录统一 `touchLogin` 更新 `last_login_at` 并撤销冷静期注销；`loadPublishedAgreements/recordConsents` 复用给协议接口 |
| `ruoyi-shlx-app/.../service/AppLegalService.java` | LEGAL-001 协议列表 / LEGAL-002 协议详情（agreementCode=协议 id 字符串，404）/ LEGAL-003 同意留痕（40023/40024）/ ABOUT-001 关于我们（`slx_app_config_version` config_type='about' 最新 published，缺失兜底 `slx_customer_service_config`）/ INVITE-001 邀请配置（config_type='invite' + 活动时间窗 + `invite_friend` 开关，未配置/过期/关开关不开放） |
| `ruoyi-shlx-app/.../service/AppPointsService.java` | POINTS-001 概览（balance/available/frozen/pending=0/连续签到/7 日奖励状态 CLAIMED\|TODAY\|PENDING/每日任务 3 项）、POINTS-002 签到（7 日循环 +1/+1/+3/+6/+8/+10/+20，同日防重复，写 `slx_app_checkin` + `slx_points_ledger(sign_in)`）、POINTS-003 每日任务领取（`favorite`/`follow_teacher`/`school_choice` 当日实时进度，写 `slx_user_task_progress(rewarded_at)` + 流水 `task`，防重复）、POINTS-004 积分流水（id 倒序、type 过滤、游标分页）；规则读 `slx_points_rule`，缺省回退内置默认 |
| `ruoyi-shlx-app/.../service/AppDeviceService.java` + `controller/AppDeviceController.java` | MSG-005 推送设备注册/幂等刷新（platform 限 IOS/ANDROID，pushToken 按租户唯一）、MSG-006 解绑（归属校验 404，置 INVALID） |
| `ruoyi-shlx-app/.../service/AppProfileService.java` + `controller/AppUserController.java` | ME-010 他人/本人主页：UserSummary + isFollowing + archived{identity,joinedAt} + 动态列表（published+approved 限 20，登录回显 liked/favorited）；他人不回显手机/邮箱、pointsBalance=0；closed/不存在 404 |
| `ruoyi-shlx-app/.../service/AppMeService.java` | 新增 ME-006 注销申请（confirm=true → 7 天冷静期、`slx_user_status_log(DELETION_APPLY)`、pending 幂等）、ME-012 支付密码设置/修改（6 位数字，已设置须验原密码）、ME-013 短信找回（手机号须与账号一致，验证码按 PAY_RESET/RESET/LOGIN 场景匹配）；`summary().points` 改复用 POINTS-001 |
| `ruoyi-shlx-app/.../controller/AppAuthController.java` | 新增 `POST /app/auth/password-login`、`/one-click-login`、`/password-reset` |
| `ruoyi-shlx-app/.../controller/AppMeController.java` | 新增 `PUT /app/me/password`、`POST /app/me/deletion`、`PUT /app/me/payment-password`、`POST /app/me/payment-password/reset`、`GET /app/me/points`、`POST /app/me/checkins`、`POST /app/me/tasks/{taskId}/claim`、`GET /app/me/points/ledger` |
| `ruoyi-shlx-app/.../controller/AppAgreementController.java` / `AppConfigController.java` | 新建：`GET /app/agreements`、`GET /app/agreements/{agreementCode}`、`POST /app/agreements/consents`；`GET /app/about`、`GET /app/invitations/config` |
| `backend/script/sql/base/ry_vue_5.X.sql`、`full/ry_vue_5.X.sql`、`script/sql/shlx_app_seed.sql` | `slx_app_user` 增加 `login_password_hash`、`payment_password_hash` VARCHAR(200)（base/full 建表 + seed 幂等动态 ALTER，本地已 ALTER）；seed 追加 `slx_points_rule` 10 行（CHECKIN day_1..day_7 2201..2207 + TASK 2211..2213）与 about 配置 2311，已执行入库 |

### 12.2 自验结果（EVD-011）

- 证据：`docs/99-assets/evidence/EVD-011-App账户协议积分设备闭环.md` + `EVD-011-TC-app-account-points-verification.log` + `EVD-011-app-account-points-verify.py`。
- 环境：本地 `ruoyi-admin.jar --server.port=8086` + 真实 MySQL `shanliuxue_admin` + Redis db2。
- 结果：**107 条断言全部 PASS（exit=0）**，DB 复核清理前后一致（user 18、consent 66、checkin 0、ledger 0、task 0、device 0、status_log 0、config 1、switch 4）。
- 覆盖要点：
  - 协议/关于：LEGAL-001 两条 published 协议（9000000000000000001/9000000000000000002）；LEGAL-002 正文与 404；LEGAL-003 401/40023/40024 + 落 slx_app_consent 幂等；ABOUT-001 {versionName:"1.0.0",versionCode:10000,400-000-0000,周一至周五 9:00-18:00,2 条协议}。
  - 密码体系：AUTH-005 40021/40022/400/400/40025 → 重置成功并直接登录、PBKDF2 落库；AUTH-003 40031/40030 → 正确密码登录（含带协议参数留痕）；AUTH-008 401/40030/400/400 → 改密成功后旧密码 40030、新密码可登录。
  - 一键登录：AUTH-004 缺协议 40023、无效凭证 40032、mock 凭证首登建号 isNewUser=true + 协议留痕、二次 false、Redis 一次性 token 消费后失效。
  - 注销/主页：ME-006 401/400/成功（coolingOffDays=7、deletion_status=pending、status_log DELETION_APPLY、bootstrap.hasPendingDeletion=true）→ 登录自动撤销（none、bootstrap=false）；ME-010 游客可见他人主页（2 条动态）、隐私字段不回显、isFollowing 关注后 true、查看自己复用 UserSummary、404 校验。
  - 支付密码：ME-012 401/非 6 位 400/不一致 400/首次设置成功（payment_password_set=1、pbkdf2 哈希、settings.paymentPasswordSet=true）/无原密码 400/原密码错 40030/相同 400/正确修改；ME-013 手机号不一致 400/验证码错 40022/成功，旧密码失效、新密码可修改。
  - 积分：POINTS-001 初始 balance 0、7 日奖励 [1,1,3,6,8,10,20]（TODAY,PENDING×6）、3 项任务；ME-001 points 同口径；POINTS-002 首签 +1 落库 sign_in、duplicate success=false/+0/DB 1 行；POINTS-003 未完成 400/未知 404/收藏+选校+关注名师后三任务 completed=true → 领取 favorite +1、重复 false/+0、school_choice +2、follow_teacher +1（余额 5），progress 3 行 rewarded_at 非空；POINTS-004 4 条流水倒序 [task+1→5, task+2→4, task+1→2, sign_in+1→1]、type=sign_in 1 条、limit=2 两页游标翻页。
  - 设备/邀请：MSG-005 401/非法平台 400/空 token 400/注册 IOS ACTIVE/同 token 幂等刷新 deviceId 不变；MSG-006 他人/不存在 404、本人解绑 INVALID；INVITE-001 401/未配置 enabled=false/生效期 enabled=true（couponAmount="50.00"、description=cashbackText、rules 2 条）/过期 false/开关关闭 false。
- 口径与偏差（如实记录）：① `slx_app_user` 新增两列密码哈希（实现级 schema 补充，base/full/seed 已同步）；② AUTH-004 为开发模拟适配器，未接运营商网关；③ ABOUT/INVITE 数据源为 `slx_app_config_version`（about 种子 2311；invite 未预置）；④ 首次设登录密码走 AUTH-005 找回流程，AUTH-008 对未设密码账号返回 40033；⑤ 签到奖励第 8 天起按 `((consecutive-1)%7)+1` 循环；⑥ 积分流水 `reference` 取 remark；⑦ 注销到期删除/匿名化批处理未实现（仅申请与撤销）。

### 12.3 仍未做 / 不夸大

- 三端原生 UI 工程未建（无 UI 验收）；一键登录为模拟适配器；推送仅设备 token 登记/解绑，未接 APNs/厂商通道；注销到期批处理与管理端注销管理未实现；邀请活动仅配置读取、邀请发券链路未实现；每日任务为当日实时计数口径（3 项）。
- 未改动：管理端 236 个 op（含 `API-APP-CONFIG-ABOUT-*`、`INVITE-*`、`POINTS-*` 管理接口）、App 其余 65 个 op（S9–S14）、A8 OTP 签发、A9 审计日志前端页、真实 OSS、三端原生工程。
- `MATRIX.csv` 保持 通过 3 / 未执行 191，不宣称验收通过；本轮未 git commit / PR。
- 当前累计（截至 0.8.0，DEV-BACKLOG-001 1.1.0 口径）：App 契约已实现 90/155（未实现 65，S9–S14）；管理端 47/283（未实现 236）；S8 新增 19 个 op（EVD-011）。

## 13. 第九切片（2026-12-28）：App 院校 / 排名 / 专业 / 学分转化 / 测试 S9（19 个 op）

### 13.1 本轮实现

| 文件 | 内容 |
|---|---|
| `ruoyi-shlx-app/.../service/AppCatalogService.java` + `controller/AppCatalogController.java` | 新建：UNIV-003 院系列表（published 院系按 sort/id，每项含 majorCount 与本科/硕士/博士项目数；顶层 counts 汇总；stage 筛选非法 400）、UNIV-004 院系详情（名称/简介/院校/统计/programs；学费仅 USD/CNY 映射 Money，其余返回 tuition=null 并透出 tuitionText）、UNIV-005/006 联盟列表与详情（members 仅 published 按关联 sort 升序）、UNIV-007 院校讨论（`university_id` 归属 + `published/approved`，sort=latest/最新→时间倒序，否则综合 is_featured/like_count/时间，游标分页，登录态计算 liked/favorited）、UNIV-008 院校关联名师（approved+normal educator 且 expert_universities 包含该院校，分页）、RANK-001/002 榜单列表与详情（keyword 名称/发布机构、type 中英文映射 category/scope、year/sort、分页；详情 intro 对象 + 仅 published 院校名次按 rank 升序，可选 limit/cursor 分页）、MAJOR-001/002 专业列表与详情（keyword 中英文、category/discipline 大写精确；详情 definition/branches/classicCourses/employment/careers：仅授权来源、averageSalary 两位小数 USD + 来源与年份）、CT-001/002 学分转化项目列表与详情（country 不区分大小写、major 模糊项目名/院校中英文名/关联专业名、fee/price/费用/价格→service_fee_cny 排序 null 末位、ownership 由院校 nature 映射 PUBLIC/PRIVATE；serviceQrAvailable 遍历启用机构客服 QR）、LEAD-001 提交留资（登录+Idempotency-Key 必填；手机号校验；sourceType 映射 credit_project/service_plan/enrollment_project_cs 并校验 published 来源回填院校；phone_cipher 加密 + phone_hash HMAC + phone_mask；Redis 幂等键 24h，同键返回原 leadId） |
| `ruoyi-shlx-app/.../service/AppOtherTestService.java` + `controller/AppOtherTestController.java` | 新建：OTHER-001 列表（学生门禁 40311；enabled=开关 `other_test` 启用 + published + 题目数>0 + 区间数>0）、OTHER-002 题目（不返回 score；开关关闭/配置不全 404）、OTHER-003 提交（覆盖全部题目+选项合法校验、选项分值和、min_score≤score≤max_score 匹配区间、写 `slx_other_test_record`、返回 resultTitle/resultText/otherSuggestions/otherTests/createdAt）、OTHER-004 历史结果（仅本人，他人/不存在 404） |
| `ruoyi-shlx-app/.../service/AppRateTestService.java` + `controller/AppRateTestController.java` | 扩展：RATE-001 入口（participantCount 去重用户数；hotUniversities 仅启用配置且 published 按 sort；tickerItems 最近 10 条脱敏拼「有同学刚刚测了「X」，匹配档位：核心/冲刺/保底」；disclaimer）；RATE-005 脱敏分享（复用学生门禁 40311；仅本人否则 403/404；返回 recordId/universityName/matchTier/summary/shareText/createdAt/disclaimer，不含姓名/手机号/成绩/等级代码） |
| `backend/script/sql/base/ry_vue_5.X.sql`、`full/ry_vue_5.X.sql` | `slx_post` 增加 `university_id BIGINT`；`slx_lead.source` 由 VARCHAR(20) 加宽至 VARCHAR(32) |
| `backend/script/sql/shlx_app_seed.sql` | 追加 S9 段（幂等 ALTER ×2 + 联盟/院系/项目/专业/岗位/学分转化/热测院校/功能开关 `other_test` `credit_conversion`/其他测试题目与区间；排名榜 1901 口径统一 comprehensive/WORLD 并补充 1902 区域榜 + 2 名次；本地执行 63/63 OK） |

### 13.2 自验结果（EVD-012）

- 证据：`docs/99-assets/evidence/EVD-012-App院校排名专业学分转化与测试闭环.md` + `EVD-012-TC-app-catalog-tests-verification.log` + `EVD-012-app-catalog-ranking-major-ct-tests-verify.py`。
- 环境：本地 `ruoyi-admin.jar --server.port=8086` + 真实 MySQL `shanliuxue_admin` + Redis db2。
- 结果：**111 条断言全部 PASS（exit=0）**，DB 复核清理前后一致（user 18、lead 0、rate_record 6、other_record 0、other_test 2、question 6、band 6、post 2、switch 6、other_test_on 1）。
- 覆盖要点：
  - 院校/联盟/院系：UNIV-003 墨尔本 2 院系 + 汇总 counts（faculty 2/major 2/本科 1/硕士 2/博士 1）+ stage 筛选（master 2、bachelor 1、非法 400）+ 404；UNIV-004 教育学院 3 项目（本科/硕士/博士），硕士 1301 学费文本透出 `tuitionText` 且 `tuition=null`；UNIV-005 3 联盟顺序与成员数 1/2/1；UNIV-006 罗素成员 [墨尔本, 悉尼]（按 sort）；UNIV-007 墨尔本讨论综合置顶 1751、最新置顶临时帖、游标分页两页、香港空列表、404；UNIV-008 墨尔本含陈立（认证/擅长国家/业务）、limit=1 分页、哥伦比亚含周岚、404。
  - 排名/专业：RANK-001 两榜（1901 世界综合 QS 2026 4 所 / 1902 亚洲大学 QS 2026 2 所），keyword/type（世界→1901、大学→1902、综合排名+year→1901）/year/limit 分页；RANK-002 1901 简介对象与名次 [13 墨尔本,17 香港,18 悉尼,34 哥伦比亚]，limit=2 两页游标 [13,17]/[18,34]，404；MAJOR-001 4 专业 + keyword 中英文/category/discipline/分页；MAJOR-002 教育学与计算机详情、岗位薪资 58000.00/98000.00 USD 及来源年份、404。
  - 学分转化/留资：CT-001 3 项目（2441 墨大 PUBLIC 19800 CNY AU、2442 悉尼 16800、2443 哥大 PRIVATE 29800 US）+ country=us/AU、major=教育、fee_asc/fee_desc、limit=2；CT-002 详情 `serviceQrAvailable=false` + 404；LEAD-001 401/缺幂等键/手机号/姓名/来源类型/来源不存在 400 → 成功落库（掩码 138****8000、hash 64 位、cipher 非明文、credit_project、2441、墨尔本大学、pending）→ 同幂等键重试返回原 leadId 且 DB 1 条 → 新键提交招生项目 2001（source=enrollment_project_cs、target_university=自定义目标大学、掩码 139****9000）。
  - 录取率/其他测试：RATE-001 入口 participantCount=1、tickerItems 2 条纯文案、热测院校 4 所顺序正确；RATE-005 401/他人 403/不存在 404/非数字非 200/educator 40311，本人分享脱敏（不含姓名/手机号/85/6.5/B4/L6）；OTHER-001..004 学生门禁、列表 2 套、3 题选项不暴露分值、提交 400 校验 4 类、9 分→优势明显、0 分→起步阶段、4 分→进阶阶段、落库 band 2533、本人历史一致/他人 404；开关关闭时列表 enabled=false、取题/提交 404、历史 200；未配题临时测试 enabled=false 且取题 404。
- 口径与偏差（如实记录）：① `slx_post.university_id` 与 `slx_lead.source` 加宽为实现级 schema 补充（base/full/seed 已同步）；② 院系学费非 USD/CNY 无法映射 Money，额外透出 `tuitionText`；③ 排名种子 1901 由 `world/GLOBAL` 统一为 `comprehensive/WORLD`，并新增 1902 区域大学榜；④ CT 接口未做 `credit_conversion` 开关门禁；⑤ 其他测试计分按选项分值和+区间匹配（示例配置）；⑥ RATE-005 非法非数字 id 走全局异常返回 500（非 200）。

### 13.3 仍未做 / 不夸大

- 三端原生 UI 工程未建（无 UI 验收）；管理端 236 个 op 未实现（含榜单/专业/院系/联盟/学分转化/其他测试/留资/热测院校后台）。
- App 剩余 46 个 op（S10 社区 13、S11 汇款 4、S12 商城交易 17、S13 AI 小闪 6、S14 翻译 6）、A8 OTP 签发、A9 审计日志前端页、真实 OSS/推送/运营商网关未开始。
- `MATRIX.csv` 保持 通过 3 / 未执行 191，不宣称验收通过；本轮未 git commit / PR。
- 当前累计（截至 0.9.0，DEV-BACKLOG-001 1.2.0 口径）：App 契约已实现 109/155（未实现 46，S10–S14）；管理端 47/283（未实现 236）；S9 新增 19 个 op（EVD-012）。


## 14. 第十切片（2026-12-28）：App 社区 S10（13 个 op）

### 14.1 实现内容

- 新建 `AppCommunityService` / `AppCommunityController`：`/app/community/**` 13 个端点（COMM-001..013）。
  - **COMM-001 帖子流**：tab=discover/follow/city/topic/university，仅 published；discover 按 is_featured desc, like_count desc, published_at desc, id desc；follow 为登录态（作者关注 USER/teacher + 关注话题 TOPIC）；city 匹配 city_code 或 location_json.name；topic 匹配 topic_ids（兼容数值/字符串元素）；university 校验 published 院校；offset/limit 游标分页 20/上限 50，登录态回显 liked/favorited。
  - **COMM-002 详情**：非 published 仅作者可见（他人 404）；返回正文/图片（MediaAsset 经 AppFileUrlResolver）/提及/地点/院校/下架原因/申诉截止与 canAppeal + comments 首屏（3 条一级评论含楼中楼）。
  - **COMM-003 发布**：登录 + Idempotency-Key 必填，Redis 24h 幂等；标题≤100、正文≤5000、中文分类→PREPARE/MAJOR/HOBBY/GOSSIP；话题≤5 且 published、被提及用户存在、图片≤9、院校 published；写 slx_post(published + review_status=pending 先发后审)，location_json + city_code 同步，话题 post_count+1。
  - **COMM-004 编辑**：仅作者（403/404），仅 published/draft 可改，分类/话题/院校校验同发布。
  - **COMM-005/006 评论**：一级评论按 like_count desc, create_time asc，挂前 5 条楼中楼；发表评论 1–500 字，回复楼中楼展平到根评论并记录被回复者；写 slx_comment(published, review pending) 并同步 slx_post.comment_count。
  - **COMM-007 互动**：liked/favorited/followingAuthor 组合设置，slx_app_interaction 幂等增删并同步 like_count/favorite_count（greatest 下限 0），关注作者写 slx_app_follow(USER)。
  - **COMM-008 城市**：热门 7 城 + 23 城字母索引（name/pinyin）。
  - **COMM-009/010 话题**：话题页 published 否则 404；viewCount=browse_count+1 且 DB 自增；postCount 实时统计；综合/最新/最热排序 + 分页；关注/取关写 slx_app_follow(TOPIC) 幂等并返回 followerCount。
  - **COMM-011 热点**：hotSearches（slx_hot_search published 按 sort 前 10）+ hotSpots（slx_ugc_hot_spot 3 条 title/heat/topicId）。
  - **COMM-012 举报**：POST/COMMENT/USER/TOPIC × 5 种原因，目标存在校验，同举报人对同一目标 pending 去重返回原 reportId。
  - **COMM-013 申诉**：仅 POST/COMMENT 作者，非 removed/taken_down/offline 400、已有申诉 400、超 7 天 400；写 slx_appeal(pending) 并把目标置 appeal_pending；详情 contentStatus 映射 REMOVED/APPEAL_PENDING/RESTORED/PUBLISHED/UNDER_REVIEW。
- 种子：`shlx_app_seed.sql` 追加 `slx_ugc_hot_spot` 3 行（2601–2603）并入库。

### 14.2 自验结果（EVD-013）

- 证据：`docs/99-assets/evidence/EVD-013-App社区帖子评论互动举报申诉闭环.md` + `EVD-013-TC-app-community-verification.log` + `EVD-013-app-community-verify.py`。
- 真实 MySQL/Redis + `ruoyi-admin.jar --server.port=8086`：**81 条断言全部 PASS**（首轮 74/81，修复 1 处产品缺陷后全绿）。
- 产品缺陷修复：发帖 `topic_ids` 写入 JSON 字符串数组，而种子为数值数组，导致 `json_contains(p.topic_ids, '<id>')` 匹配不到新帖；关注话题流、话题帖流、话题页三处查询统一改为 `json_contains(p.topic_ids, ?) or json_contains(p.topic_ids, json_quote(?))`。
- 清理后 DB 基线一致：user 18、post 2、comment 0、report 0、appeal 0、topic 1701 browse 120 / post 1、ugc_hot_spot 3。
- 未覆盖：三端原生 UI 未建；管理端社区审核/举报处置/申诉复核接口未实现；社区发帖图片上传真实链路仅验证空数组。

### 14.3 仍未做 / 不夸大

- `MATRIX.csv` 未改（通过 3 / 未执行 191），不宣称验收通过；未 git commit / PR。
- 当前累计（截至 0.10.0，DEV-BACKLOG-001 1.3.0 口径）：App 契约已实现 122/155（未实现 33：S11 汇款 4、S12 商城交易 17、S13 AI 6、S14 翻译 6）；管理端 47/283（未实现 236）；三端原生工程未建。


## 15. 第十一切片（2026-12-28）：App 汇款 S11（4 个 op）

### 15.1 实现内容

- 新建 `AppRemittanceService` / `AppRemittanceController`：`/app/remittance/**` 4 个端点（REMIT-001..004）。
  - **REMIT-001 汇款指引/收款账户**：已实名学生门槛（未选身份/老师 40311、未实名 40312）；取 `status=active AND is_default=1` 默认收款账户，无则 40401；返回 `enabled=true`、`account{accountName,bankName,accountNoMasked,currency,note}`（不泄露完整账号）、`commonPayers`（最近 3 条本人汇款）、`instructions`（线下汇款、备注要求、满 5 万双人复核、不代扣款）。
  - **REMIT-002 提交凭证**：`Idempotency-Key` 必填（Redis 24h 幂等）；金额 1–10 位整数、最多两位小数且 >0；币种仅 CNY；`remittedAt` ISO 时间且不晚于当前；`proofFileId` 须本人创建的 `REMITTANCE_PROOF` 且已上传完成；写 `slx_remittance_record`（status=pending、recheck_required=金额≥`remittance_recheck_threshold` 默认 50000、review_round=0、sla_due_at=+24h、submitted_at）；返回 Money 两位小数、PENDING、驳回原因 null、凭证短时签名 URL。
  - **REMIT-003 我的记录**：仅本人；`range` 支持 7d/30d/90d/1y/all（缺省 all，非法 400）；cursor 缺省 0、limit 默认 20 上限 50；按 `submitted_at desc, id desc`；返回 `items/nextCursor/hasMore`。
  - **REMIT-004 记录详情**：仅本人（他人/不存在/非法 id 404）；DB 状态映射 pending/pending_recheck→PENDING、confirmed→SUCCESS、rejected→REJECTED；透出 `reject_reason` 与短时凭证 URL。
- 种子：`shlx_app_seed.sql` 追加 S11 `slx_remittance_account` 默认启用账户 2701（示例收款主体/开户行/掩码账号/CNY/备注要求，is_default=1、status=active）并入库。

### 15.2 自验结果（EVD-014）

- 证据：`docs/99-assets/evidence/EVD-014-App汇款凭证模式闭环.md` + `EVD-014-TC-app-remittance-verification.log` + `EVD-014-app-remittance-verify.py`。
- 真实 MySQL/Redis + `ruoyi-admin.jar --server.port=8086`：**50 条断言全部 PASS**（首轮 45/50，修复 1 处产品缺陷后全绿）。
- 产品缺陷修复：`REMIT-003` 列表 `cursor` 缺省（null）被 `parseCursor` 判为非法返回 400；改为空值默认 0，仅非空非法值返回 400。
- 清理后 DB 基线一致：user 18、remit 0、account 1、file 0；默认收款账户字段恢复。
- 未覆盖：三端原生 UI 未建；管理端汇款审核/复核/统计与收款账户后台 10 op 未实现；`remark` 当前无物理列（仅校验长度未落库）。

### 15.3 仍未做 / 不夸大

- `MATRIX.csv` 未改（通过 3 / 未执行 191），不宣称验收通过；未 git commit / PR。
- 当前累计（截至 0.11.0，DEV-BACKLOG-001 1.4.0 口径）：App 契约已实现 126/155（未实现 29：S12 商城交易 17、S13 AI 6、S14 翻译 6）；管理端 47/283（未实现 236）；三端原生工程未建。


## 16. 第十二切片（2026-12-28）：App 商城交易 S12（17 个 op）

### 16.1 实现内容

- 新建 `AppMallService` / `AppMallController`：MALL-001..003（首页仅返回在售商品、详情并记录足迹、足迹倒序游标分页）、CART-001..004（加购合并数量/库存校验、数量与选中修改、删除）、COUPON-001..002（UNUSED/USED/EXPIRED 过滤与分页、领取模板校验 active/时段/总量/per_user_limit、RELATIVE/FIXED 有效期）。
- 新建 `AppOrderService` / `AppOrderController`：ORDER-001..008（预览服务端算价；创建支持 DIRECT/CART、Idempotency-Key 24h 幂等、现金订单 15 分钟倒计时、券核销与库存扣减、积分兑换原子扣减并写 `slx_points_ledger`，不足 42213 不落单；支付模拟 WECHAT/ALIPAY 并写 `slx_payment_record`，虚拟/实物分流 `PENDING_RECEIPT`/`PENDING_SHIPMENT`；列表状态 Tab 与分页；详情操作位；取消回滚库存与券；确认收货；评价写 `slx_order_review` 并置 `COMPLETED`）。
- 新增物理表 `slx_cart_item`、`slx_goods_footprint`、`slx_order_review`（写入 `script/sql/full/ry_vue_5.X.sql` 并建表）；种子新增 4 个商品（3 在售 1 下架）与 4 个优惠券模板（3 生效 1 停用）。

### 16.2 自验结果（EVD-015）

- 证据：`docs/99-assets/evidence/EVD-015-App商城购物车订单优惠券闭环.md` + `.log` + `.py`。
- 真实 MySQL/Redis + 8086：**102 条断言全部 PASS**（首轮 93/102，修复 1 处产品缺陷 + 2 处测试期望值后全绿）。
- 产品缺陷修复：POINTS 渠道携带 couponInstanceId 未拒绝，已改为预览阶段 400「积分兑换不支持使用优惠券」。
- 清理后 DB 基线一致：user 18，order/item/log/pay/cart/fp/review/ci/ledger 全 0；商品库存销量与模板 issued_qty 恢复。
- 未覆盖：三端原生 UI；管理端商城/订单/发货/售后/券模板/积分规则；真实微信/支付宝回调与退款、运费规则、订单超时自动关单。

### 16.3 仍未做 / 不夸大

- `MATRIX.csv` 未改（通过 3 / 未执行 191），不宣称验收通过；未 git commit / PR。
- 当前累计：App 契约已实现 143/155（未实现 12：S13 AI 6、S14 翻译 6）；管理端 47/283（未实现 236）；三端原生工程未建。

## 17. 第十三/十四切片（2026-12-28）：App AI 小闪 S13（6 个 op）+ 翻译 S14（6 个 op）

### 17.1 实现内容

- 新建 `AppAiService` / `AppAiController`：AI-001 首页（总开关关闭 40302；用户额度为 0 时按 `ai_default_quota=8000` 初始化；返回 quotaRemaining/quotaTotal/quickPrompts(4)/guessedQuestions(3)/推荐 published 院校 3 所/disclaimer/enabled）；AI-002 会话列表与 AI-003 新建会话（默认「新对话」、标题 ≤200）；AI-004 消息列表（游标分页 + quotaRemaining）；AI-005 发送消息（必填 `Idempotency-Key` 24h 幂等；Mock AiProvider 固定回复；输入+输出字符合计一次原子扣减 `slx_app_user.ai_quota_used`；输入过敏感词表拦截；PHOTO 校验本人 `AI_IMAGE` 文件；额度不足 42210 不扣额不落消息；助手消息带免责声明与 `usage/ quotaAfter`）；AI-006 删除会话（连带消息，仅本人）。
- 新建 `AppTranslationService` / `AppTranslationController`：TRANS-001 配置（zh/en、两对互译、3 场景、textMaxLength=2000）；TRANS-002 文本翻译（auto 识别中英、词典 + Mock 模板译文、超 2000 字 42901）；TRANS-003 图片 OCR 翻译（校验本人已上传文件，Mock OcrProvider 固定原文）；TRANS-004 历史（30 天 `expire_at`、range 3d/7d、游标分页、用户隔离）；TRANS-005 单删、TRANS-006 清空。
- 种子：`slx_ai_config` 新增 ai_enabled=true、ai_default_quota=8000、ai_quick_prompts、ai_guessed_questions、ai_disclaimer、translation_text_max_length=2000（写入 `shlx_app_seed.sql` 并入库）。
- 适配器口径：按 SDD D-APP-09 开发期走 Mock（AiProvider / TranslateProvider / OcrProvider），不调用第三方。

### 17.2 自验结果（EVD-016）

- 证据：`docs/99-assets/evidence/EVD-016-App-AI小闪与翻译闭环.md` + `.log` + `.py`。
- 真实 MySQL/Redis + 8086：**92 条断言全部 PASS**（exit=0）。
- 关键：新用户额度自动初始化 8000；首条消息 input=16/out=125 扣 141，DB `ai_quota_used=141`；同幂等键重试 messageId 相同不重复扣额；额度不足 42210 不落消息；总开关关闭 5 接口均 40302；敏感词 400 不扣额；PHOTO 带图片成功；删除会话清空 DB；翻译词典/OCR 译文、30 天过期隐藏、分页/单删/清空均通过；清理后基线 user=18、ai_session/ai_message/translation/file/sensitive_word=0。

### 17.3 仍未做 / 不夸大

- `MATRIX.csv` 未改（通过 3 / 未执行 191），不宣称验收通过；未 git commit / PR。
- App 契约 155/155 已全部有接口层实现与自验（其中 2 个为自建签名直传/读取端点）；管理端仍 47/283（未实现 236）；三端原生工程与 UI 验收未建。
- 外部供应商未接（AI/翻译/OCR 为 Mock）；AI 输出敏感词过滤为输入拦截 + Mock 固定输出，未接真实内容安全服务；翻译历史清理仅查询过滤，未做定时物理清理。

## 18. 管理端基础域 S15（2026-12-29）：认证 7 + 看板 3 + 用户 5

- 新建 `ShlxAdminAuthController`（/shlx/auth：code/login/refresh/logout/me/otp-send/otp-verify）、`ShlxAdminUserService`、`ShlxAdminDashboardController`、`ShlxAdminUserController`；修复刷新令牌保留 LoginUser/clientid 与超管 `*:*` 两段权限通配。
- EVD-017（`docs/99-assets/evidence/EVD-017-管理端认证看板用户闭环.md` + `.log` + `.py`）**25/25 断言 PASS**；mute/unmute、ban/unban 写 `slx_user_status_log`，测试数据已清理恢复。
- 管理端已实现 62/283（未实现 221）；MATRIX 未改（通过 3 / 未执行 191），不宣称验收通过。

## 19. 管理端 UGC 审核域 S16（2026-12-29）：22 个 op

- 新建 `ShlxAdminUgcService` / `ShlxAdminUgcController`：UGC 热点配置 2、帖子 5、评论 2、院校讨论 2、敏感词 6、举报 3、申诉 2；审核写 `slx_post_review_log`，举报成立联动下架/处罚，申诉通过恢复内容。
- EVD-018（`docs/99-assets/evidence/EVD-018-管理端UGC审核闭环.md` + `.log` + `.py`）**35/35 PASS**，测试数据与审核日志已清理、热点配置已恢复。
- 管理端已实现 84/283（未实现 199）；MATRIX 未改（通过 3 / 未执行 191），不宣称验收通过。

## 20. 管理端剩余 199 op 全量（2026-12-29，EVD-019）

- 新建通用支撑 `ShlxAdminCrudSupport`（表列缓存、动态 where/排序、分页、camelCase 行映射、IdWorker 雪花 id、租户隔离）+ 四个域服务/控制器：`ShlxAdminCatalogService/Controller`（内容/院校域：院校 17、内容源 4、联盟 4、专业 7、榜单 7、案例 5、招生项目 6、机构 4、学分项目 6、学分介绍页 2、热测院校 2、UGC 城市配置 1 等共 64 op）、`ShlxAdminExamAiService/Controller`（录取率规则版本 10、测试记录 2、其他测试 9、AI 5、翻译 2）、`ShlxAdminBusinessService/Controller`（预约 5、线索 5、商品 8、订单 6、售后 4、券模板 6、券发放/作废 2、积分 6、收款账户 5、汇款 5）、`ShlxAdminPlatformService/Controller`（消息模板 5、推送 5、消息记录 1、客服 2、协议 3、App 配置 13、数据分析 10、系统管理 15）。
- 静态路由核对：`Shlx*.java` 的 `@(Get|Post|Put|Delete)Mapping` 与剩余 199 个 op 的 method+路径归一化比对，缺失 0；管理端累计 283/283 op 均有路由实现。
- 自验脚本：`docs/99-assets/evidence/EVD-019-admin-remaining-verify.py`（真实 MySQL/Redis + 8086 管理员 Token）；**202 条断言全部 PASS**，覆盖四个域主要读写闭环与状态机、校验错误码、发布/回滚/审批/统计；测试数据已清理并恢复原值。
- 修复缺陷：院校排名保存 `source_id` 数字转换（非数字置 null）；功能开关 `identity_scope` JSON 序列化（数组/字符串安全写入）；测试脚本清理与必填列（appointment/remittance_record `submitted_at`）。
- 进度：App 155/155；管理端 283/283（接口层全量实现 + EVD-004..019 接口层自验）；H5 仍为 mock 静态原型，管理端前端业务页未接，三端原生工程未建；MATRIX 仍 通过 3 / 未执行 191，不宣称验收通过。
- 仍需推进：H5 接真实 `/app/**`、管理端前端业务页接 `/shlx/**`、三端原生工程、第三方适配器真实接入、Git 提交与 Wiki 维护。

## 21. 全量角色穿测质检（2026-12-29，QA-REPORT-001）

- 按学生/教师/运营/财务/系统管理员角色重跑 EVD-004..019；发现并修复 2 个产品缺陷：
  1. `UserActionListener` 的 `doLogout/doKickout/doReplaced` 误用管理端 StpUtil 解析 app JWT，同账号重复登录触发踢下线时 `/app/auth/sms-login` 500 → 仅处理 `login` 类型后修复。
  2. `AppMeService` 实名提交返回的 `submittedAt` 用 Java 当前时间而查询读 DB `now(3)`，毫秒不一致 → 统一绑定毫秒截断时间写入和返回。
- 修复测试/数据问题：EVD-019 快照恢复协议与录取率规则状态、清理孤立内容版本；重放 `shlx_app_seed.sql` 恢复 4 个专业/默认收款账户；清理 28 个非种子测试用户（含测试认证老师）；更新 4 处漂移断言；EVD-009 客户端重试偶发 reset。
- 结果：16 套 EVD 脚本全部通过（接口层）；QA 结论见 `docs/03-quality/QA-REPORT-001.md`。**上线阻塞项**：H5 仍 Mock、管理端 Vben 业务页未接 `/shlx/**`、三端原生未建、第三方适配器 Mock、MATRIX 3/191，不宣称可发布。


## 22. H5 与管理端前端真实 API 联调（2026-12-29，EVD-020）

- **H5（上线阻塞项 1）**：新增 `js/api.js`（真实 `/app/**` 客户端）与 `js/api-bridge.js`（真实短信/密码登录 + 15 个读接口并行水合 `SLX_DATA` + 收藏/选校/点赞真实写接口 + `?mock=1` 兼容）；`assets.js` 118 个素材改本地路径、`build.py` 复制 `assets/` 到 `dist/assets/`；`tools/e2e-real.js` **9/9 断言 PASS**（真实登录→水合 4 院校/4 专业/2 名师/2 案例/2 项目/2 帖子/1 讲座→收藏/选校/点赞落库往返→49 路由真实数据无空页/undefined/NaN/破图，JS 异常 0）；`tools/smoke.js`（`?mock=1`）**106 项通过 / 0 失败**。
- **管理端（上线阻塞项 2）**：`src/api/shlx-admin.ts` + `src/views/shlx/`（DashboardPage + OpsPage 配置驱动 5 域 30 Tab + UGC 审核通过/下架 + JSON 详情）+ 6 条静态路由；`preferences.ts` 切 `mixed` 挂载静态业务路由；修复 Vben 5.7 + zod 4 生产构建下登录表单 inputs 不渲染（form-ui 对 schema 做 `toRaw`）；`vue-tsc --noEmit` 0 error，`pnpm build` PASS；本地 `/api` 反代 + Chrome Headless 真实管理员登录逐页验证 **6/6 路由 PASS、JS 异常 0**（看板指标、4 所真实院校、林同学用户、真实帖子、协议记录均可见）。
- 证据：`docs/99-assets/evidence/EVD-020-H5与管理端前端真实API联调闭环.md` 及 3 份日志、2 份 JS 脚本、反代脚本、构建日志。
- 边界：`MATRIX.csv` 未改（通过 3 / 未执行 191），不宣称整体验收通过；三端原生工程、第三方适配器真实接入、生产发布配置仍为后续上线项。


## 23. 管理端工作台去重与全模块测试数据（2026-12-29，EVD-021）

- **重复工作台**：删除 `sys_menu.menu_id=7` 与角色授权（同步 base/full 种子 SQL），前端 `defaultHomePath` 改为 `/shlx/dashboard`，`/home` 改为隐藏重定向；侧边栏仅保留 1 个闪留学工作台，登录后直达 `#/shlx/dashboard`。
- **全模块数据**：新增可重复执行 `backend/script/sql/shlx_admin_demo_seed.sql`（并同步进 full 全量 SQL），为线索、评论、讨论、敏感词、举报、申诉、订单全链路（明细/支付/状态/发货/评价）、售后、汇款、消息模板、推送任务、积分台账/调整等 17 张空表灌入测试数据；管理端表格字段映射修正（`sortWeight`/`createTime`/`phoneMask`/`wordId`/`reportId`/`appealId` 等），对象型配置 Tab 改为可读表格式展示。
- **验证**：管理端浏览器 E2E 覆盖 6 页面 **30 个 Tab 全部有数据行、0 console error、FAILS=0**；`vue-tsc` 0 error、`pnpm build` PASS；H5 真实 API E2E 回归 `REAL E2E PASS`（9/9，49 路由无异常）。
- 证据：`docs/99-assets/evidence/EVD-021-管理端工作台去重与全模块测试数据.md`。

## 24. 三端原生工程与角色穿测（2026-12-29，EVD-022）

- **iOS（Swift + UIKit）**：`shanliuxue-app/ios/ShanliuxueApp/` 写入 10 个 Swift 文件（Core/AppDelegate/Login/MainTabBar/Home/Explore/UniversityDetail/Community/Messages/Me）+ 手写 `Info.plist` 与 `ShanliuxueApp.xcodeproj`（含 scheme）；覆盖协议勾选短信登录、学生首页/老师工作台、院校/专业/名师探索与搜索、院校详情 + 收藏 + 选校清单、帖子流点赞/详情评论、消息单条/全部已读、我的资料/积分/功能开关/收藏/选校/订单/切换身份/退出。`xcodebuild ... -sdk iphonesimulator build` → `** BUILD SUCCEEDED **`；本机 `xcrun simctl list runtimes` 无可用 runtime，未运行 UI。
- **Android（Kotlin + Jetpack Compose）**：`shanliuxue-app/android/` 完整 Gradle 工程（AGP 8.5.2 / Kotlin 1.9.20 / Compose BOM 2023.10.01 / compileSdk 34 / minSdk 26），`MainActivity.kt` + `data/Api.kt` + `ui/{Theme,LoginScreen,HomeScreen,ExploreScreens,CommunityScreens,MessagesScreen,MeScreen}.kt`，功能与 iOS 对齐，默认 API `http://10.0.2.2:8086`；离线 `gradle --offline assembleDebug` → `BUILD SUCCESSFUL`，产出 `app-debug.apk`（6.8M）。无真机，模拟器创建 userdata 需 7372MB 而本机剩余约 5.7GB 启动失败，未运行 UI。
- **HarmonyOS（ArkTS + ArkUI Stage）**：`shanliuxue-app/harmonyos/` 完成 Stage 工程配置/资源/图标、`core/{Models,Format,Session,Api}`、`view/{Theme,LoginView,HomeView,ExploreView,UniversityDetailView,CommunityView,PostDetailView,MessagesView,MeView}`、`pages/Index.ets`（登录态、五 Tab、院校详情/帖子详情切换与返回），共 14 个 `.ets`（2189 行）。静态校验通过：必需文件 0 缺失、严格 JSON 资源可解析、`module.json5` 入口/资源引用存在、`Index.ets` 接线 8 个视图。本机无 DevEco Studio/hvigor/ohpm/HarmonyOS SDK，**未编译、未运行 UI**。
- **角色穿测**：新增 `shanliuxue-app/tests/roleplay_e2e.py`（真实 8086 + MySQL/Redis）：学生 `13800000002` 23 项（登录/bootstrap/首页/院校详情/收藏往返/选校清单加入查询清理/专业/名师/帖子点赞翻转与恢复/帖子详情评论/消息/我的 summary/订单）+ 老师 `13900000001` 5 项（登录/educator 身份/overview 认证与统计/我的学生 6 条/首页）+ H5 静态入口 1 项 → **29/29 PASS**。管理员侧 Chrome Headless E2E 复跑 6 页面 30 个 Tab 全部有数据、**FAILS=0**，控制台仅 1 条登录前 401 记录（登录后无功能错误）。
- **证据**：`docs/99-assets/evidence/EVD-022-三端原生工程与角色穿测.md` + `EVD-022-roleplay-e2e.{py,log}` + `EVD-022-admin-all-tabs.{log}` / `EVD-022-admin-all-tabs-e2e.js` + `EVD-022-{ios,android}-build.log`；工程说明 `shanliuxue-app/README.md`。
- **明确未完成**：三端运行态 UI 穿测（无 iOS 模拟器 runtime / Android 无真机且磁盘不足 / 无 DevEco）；第三方适配器仍 Mock（短信固定码 123456、一键/支付/推送/AI/翻译/OCR/内容安全）；生产发布配置（HTTPS/对象存储/密钥托管/关闭 Mock）未做；`MATRIX.csv` 未改判（通过 3 / 未执行 191），不宣称整体验收通过或可上线。

## 25. Android 真机安装与核心页面穿测（2026-12-29，EVD-023）

- **设备**：Google Pixel 4，`adb devices` 状态 `device`（USB），`com.shanliuxue.app` `versionName=2.0.0` / `versionCode=1`。
- **安装启动**：`adb install -r` → `Success`；`am start -n com.shanliuxue.app/.MainActivity` → `topResumedActivity` 为应用，冷启动进入登录页。
- **代码改动**：`data/Api.kt` 默认 API 改为局域网 `http://172.16.30.94:8086` 并新增 `SlxSession.setApiBase(context, base)`（SharedPreferences 持久化）；`ui/LoginScreen.kt` 新增可编辑「服务地址」输入框（发送验证码/登录前生效）。离线 `assembleDebug` → `BUILD SUCCESSFUL`，APK 6.8M。
- **真机穿测**（学生 `13800000002`，验证码 `123456`）：手机无 Wi-Fi/移动网络（`wlan0` 不存在、ping 宿主机 `Network is unreachable`），用 `adb reverse tcp:8086 tcp:8086`，将设备 `apiBase` 设为 `http://127.0.0.1:8086` 后：登录成功 → 首页（林同学、大学生、已实名已通过、未读 12、积分 120、推荐院校 3、墨尔本/悉尼/香港）→ 探索（4 条结果）→ 墨尔本大学详情（QS #13、浏览 20、简介/地理/本科申请）→ 圈子（2 帖、点赞/评论数）→ 消息（12 条未读）→ 我的（资料/认证/积分/功能开关 6 项/收藏 0）。截图 4 张见 `EVD-023-android-{login,home,detail,me}.png`。
- **未覆盖**：真机写交互（收藏/选校/点赞/评论/切换身份）未逐项点击，由 EVD-022 接口角色穿测 29/29 覆盖；iOS 无 simulator runtime、HarmonyOS 无 DevEco 未编译；MATRIX 仍 3/191，不宣称整体验收通过或可上线。


## Android 按 H5/设计稿重做后的真机自验（2026-12-29，EVD-024）

- **背景**：用户判定旧版 Android 白底表单界面不符合规划/设计稿，要求「必须按照 H5 版本的现状来进行原生开发，对照设计图、设计稿和设计规范严格开发原生端」。
- **重做范围**：`MainActivity.kt`（路由栈/登录→身份→主界面/学生 5 Tab 与老师 4 Tab）+ `LoginScreen/HomeScreen/AiScreen/CommunityScreens/TranslateScreen/MeScreen/MessagesScreen/ExploreScreens/ExtraScreens/SlxComponents/SlxIcons/Theme/Api`；导入 68 个 H5 素材，`ex_photo_red/glass` 超清化并新增竖版 `ex_photo_red_hero`（900×1480）。
- **构建安装**：离线 `gradle --offline assembleDebug` → `BUILD SUCCESSFUL`（Debug APK 15M，sha256 前 16 位 `0d6a921bfdd49272`）；Pixel 4（99071FFAZ005A9）`adb install -r` → `Success`；`adb reverse tcp:8086 tcp:8086` 联动本机 8086。
- **真机穿测（PASS）**：登录入口→一键登录弹层→其他号码登录 `13800000002`/`123456`→身份选「大学生」→首页→AI 小闪发送 `hello` 收到回复（剩余字数 7865→7746）→圈子 6 卡封面唯一→帖子详情正文/评论 4/收藏成功、发送评论 `Test Comment123` 落库→翻译示例句出结果→我的（收藏1/选校1/积分121/签到1天）→选校/订单（中文状态）/实名认证/个人主页/消息全部已读→院校库/墨尔本大学详情（竖版高清封面、研究生/院系 Tab）→14 类二级页真实接口数据→退出→老师 `13900000001` 登录→4 Tab（圈子/AI小闪/我的学生/我的）。
- **本轮修复**：① 帖子详情 `content` 误用改 `content→body` 回退；② 评论计数随发表自增并同步标题/底栏；③ 订单状态补中文映射；④ 复验消息已读 POST、社区收藏 `/reaction`、详情返回栈、封面去重、翻译页状态栏插画。
- **未覆盖/已知限制**：名师「立即咨询」仅演示提示（未实现 H5 名师详情与真实预约表单）；token 过期不自动续期（401 回登录入口）；社区发帖弹窗未实际提交；院校详情艺术生/讨论 Tab 未逐一点击；iOS/HarmonyOS 本轮未改动未复测；`MATRIX.csv` 仍 通过 3 / 未执行 191，不宣称整体验收通过或可上线。
- **证据**：`docs/99-assets/evidence/EVD-024-Android按H5重做真机穿测.md`（24 张截图 + 修复/边界记录）。
