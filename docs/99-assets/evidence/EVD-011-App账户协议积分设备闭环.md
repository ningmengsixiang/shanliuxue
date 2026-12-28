---
project_id: shanliuxue
doc_id: EVD-011
doc_type: EVD
spec_version: 1.0.0
status: 已记录
owner: 验证执行
updated_at: 2026-12-28
changelog:
  - 1.0.0 | 2026-12-28 | 首次登记第八切片 S8：App 账户/协议/积分/设备 19 个 op（AUTH-003/004/005/008、LEGAL-001/002/003、ABOUT-001、ME-006/010/012/013、POINTS-001..004、MSG-005/006、INVITE-001）接口层全链路验证证据
evd_id: EVD-011
tc_id: TC-104 / TC-105 / TC-106 / TC-160 / TC-162 / TC-163 / TC-167 / TC-168 / TC-169 / TC-170 / TC-180（接口层，非三端 UI 验收；MATRIX 对应行仍为「未执行」）
sc_id: SC-090 / SC-091 / SC-092 / SC-146 / SC-148 / SC-149 / SC-153 / SC-154 / SC-155 / SC-156 / SC-166
req_id: REQ-APP-001 / 002 / 003 / 057 / 059 / 060 / 064 / 065 / 066 / 067 / 077
commit: 42b2b97fe8b04fa5527dafd9e9c3852ecfa51ecf + 2026-12-28 工作区未提交改动
environment: local macOS arm64; OpenJDK 21.0.11; MySQL 8 shanliuxue_admin (租户 000000); Redis 127.0.0.1:6379 db2; API base http://127.0.0.1:8086（8085 被本机 aiep-focus-admin 进程占用，沿用 8086）
executed_at: 2026-12-28T17:29:46+08:00
executor: lead (AI)
steps: |
  1. 构建：cd shanliuxue-admin/backend && mvn -q -DskipTests -pl ruoyi-admin -am package（jar 17:28 重新打包，含第八切片）
  2. 实现级 schema 补充：slx_app_user 增加 login_password_hash / payment_password_hash（VARCHAR(200) NULL，PBKDF2-HMAC-SHA256）；
     base/full SQL 的 slx_app_user CREATE TABLE 已同步两列，shlx_app_seed.sql 追加幂等动态 ALTER（information_schema 判存在）
  3. 种子：python 以 shlx_app_seed.sql 逐句执行（本地无 mysql CLI）；新增 slx_points_rule 10 行（CHECKIN day_1..day_7 +1/+1/+3/+6/+8/+10/+20；
     TASK favorite/follow_teacher/school_choice）与 slx_app_config_version about 9000000000000002311（示例关于我们配置）
  4. 启动：java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8086（约 12s 就绪，/app/bootstrap 返回 200）
  5. 运行：PYTHONPATH=/tmp/pylib python3 docs/99-assets/evidence/EVD-011-app-account-points-verify.py http://127.0.0.1:8086
  6. 复核数据库：slx_app_user / slx_app_consent / slx_app_checkin / slx_points_ledger / slx_user_task_progress / slx_app_device_token /
     slx_user_status_log / slx_app_config_version / slx_feature_switch / slx_app_follow / slx_app_interaction / slx_app_school_choice
expected: |
  T1 LEGAL-001/002/003、ABOUT-001：协议列表游客可读（USER_AGREEMENT/PRIVACY_POLICY 摘要含 agreementCode/type/version/title/effectiveAt）；
     协议详情返回 contentMarkdown，不存在/非法 agreementCode 404；同意留痕需登录（401），空列表 40023、失效版本 40024，落 slx_app_consent 且重复同意幂等；
     关于我们返回 versionName/versionCode/客服电话/工作时间/当前生效协议列表（from slx_app_config_version config_type=about 最新 published，缺失字段走 slx_customer_service_config 兜底）。
  T2 AUTH-005/AUTH-003/AUTH-008：忘记密码凭注册手机号 + 短信验证码（RESET/LOGIN 场景），新密码 6-16 位并校验确认密码，重置后直接登录（LoginResult）；
     密码以 PBKDF2 哈希落库；未设置密码账号密码登录 40031、账号或密码错误 40030、未注册重置 40025；
     修改登录密码需登录（401），校验原密码（40030）、新旧相同/长度不足 400，成功后旧密码失效、新密码可登录。
  T3 AUTH-004 一键登录（开发模拟适配器）：缺协议 40023、无效凭证 40032；carrierToken=mock-<手机号> 或 Redis 键 shlx:app:oneclick:<token>→手机号（一次性）；
     新手机号自动建号 isNewUser=true 且协议留痕，二次登录 isNewUser=false。
  T4 ME-006 注销申请：需登录、confirm=true 二次确认（400）；成功后 deletion_status=pending、deletion_effective_at=now+7d、返回 {scheduledDeletionAt,coolingOffDays:7}、
     写 slx_user_status_log(DELETION_APPLY)；冷静期内 bootstrap.hasPendingDeletion=true；冷静期内再次登录自动撤销（deletion_status=none，时间字段清空）。
  T5 ME-010 他人主页：游客/登录可访问，返回 UserSummary + isFollowing/archived/posts（published+approved，postId/authorName/contentStatus/topicTags 等）；
     他人主页不回显手机号/邮箱掩码、pointsBalance=0；查看自己复用 UserSummary；不存在/非法 userId 404。
  T6 ME-012/ME-013 支付密码：6 位数字 + 两次确认；首次设置无需原密码（payment_password_set=1、PBKDF2 哈希落库、settings.paymentPasswordSet=true）；
     已设置后修改须先验原密码（无/错 400/40030，相同 400）；找回须当前账号绑定手机号（不一致 400）+ 短信验证码（PAY_RESET/RESET/LOGIN 场景，错 40022），重置后旧密码失效。
  T7 POINTS-001/002：积分概览 balance/available/frozen/pending/连续签到/todayCheckedIn/7 日奖励(+1,+1,+3,+6,+8,+10,+20，状态 CLAIMED/TODAY/PENDING)/每日任务 3 项；
     签到成功后写 slx_app_checkin + slx_points_ledger(sign_in)，余额与连续天数正确；同日重复签到 success=false、awardedPoints=0，不新增记录与流水；/app/me/summary 的 points 块同口径。
  T8 POINTS-003/004：任务未完成 400、不存在 404；收藏/选校/关注名师完成后可领取（+1/+2/+1），slx_user_task_progress 当日唯一且 rewarded_at 非空；
     同任务当日重复领取 success=false、不重复发放；积分流水按 id 倒序（type/change/balanceAfter/reference/createdAt/status），支持 type 过滤与 limit/cursor 游标分页。
  T9 MSG-005/006：注册设备需登录（401），platform 仅 IOS/ANDROID（400），pushToken 必填（400）；同 pushToken 幂等刷新（deviceId 不变、status=ACTIVE）；
     解绑仅本人设备可操作（他人/不存在 404），成功后 status=INVALID。
  T10 INVITE-001：需登录（401）；未配置返回 enabled=false 空结构；配置有效期内 enabled=true（couponAmount 两位小数字符串、rules 按行/数组拆分、description=cashbackText、expiresAt=endAt）；
     超出活动期或功能开关 invite_friend 关闭时 enabled=false。
  T11 清理：按本次创建的 userId 精确删除测试用户及其协议/签到/流水/任务/设备/状态日志/关注/收藏互动/选校记录与临时配置/开关；DB 计数回到清理前基线。
actual: |
  107 条断言全部 PASS（exit=0），断言明细见日志 [01]–[107]。
  关键结果：
  - T1 协议/关于：LEGAL-001 返回 2 条摘要（9000000000000000001 USER_AGREEMENT「闪留学用户服务协议」、9000000000000000002 PRIVACY_POLICY「闪留学隐私政策」）；
    LEGAL-002 详情 contentMarkdown 含协议正文，未知/非法 code 404；LEGAL-003 未登录 401、空 40023、失效 40024、成功写 slx_app_consent(AGREED) 且重复同意仍 1 行；
    ABOUT-001 {versionName:"1.0.0", versionCode:10000, customerServicePhone:"400-000-0000", workingHours:"周一至周五 9:00-18:00", agreements:2}。
  - T2/T3 密码与一键登录：AUTH-005 依次验证 40021/40022/400/400/400/40025 → 重置成功返回 tokens/user/isNewUser=false、login_password_hash 为 pbkdf2$ 前缀非明文；
    AUTH-003 未设密码 40031、未注册/非法账号/错误密码 40030、正确密码 200（isNewUser=false、needsIdentitySelection=true）、带协议参数登录留存同意；
    AUTH-008 401/40030/400/400 → 修改成功，旧密码 40030、新密码 200；AUTH-004 缺协议 40023、无效 40032、mock-手机号 首登 isNewUser=true 且 2 条协议留痕、二次 false，
    Redis 一次性 token 登录成功且消费后键删除。
  - T4 ME-006：未登录 401、confirm=false 400；confirm=true → coolingOffDays=7、scheduledDeletionAt 非空、DB deletion_status=pending、status_log(DELETION_APPLY) 1 行；
    冷静期 bootstrap.hasPendingDeletion=true；密码登录成功 → deletion_status=none 且 apply/effective 清空，bootstrap=false。
  - T5 ME-010：游客看林同学 200（posts 2 条、phoneMasked=null、isFollowing=false、dynamic postId/authorName/contentStatus=PUBLISHED/topicTags 非空、archived 含 joinedAt）；
    不存在/非法 404；关注后登录态 isFollowing=true；查看自己 phoneMasked 非空。
  - T6 ME-012/013：未登录 401；非 6 位 400、确认不一致 400、首次设置成功（payment_password_set=1、hash pbkdf2$、settings.paymentPasswordSet=true）；
    无原密码 400、原密码错 40030、相同 400、正确修改成功；找回手机号不一致 400、错验证码 40022、成功重置，旧支付密码 40030、新支付密码可再修改成功。
  - T7 POINTS-001/002：初始 {balance:0,available:0,frozen:0,pending:0,todayCheckedIn:false,consecutiveCheckinDays:0}，7 日奖励 [1,1,3,6,8,10,20]，
    状态 [TODAY,PENDING×6]，任务 favorite/follow_teacher/school_choice 奖励 [1,1,2]；/app/me/summary points 同步 7 奖励 + 3 任务；
    首次签到 {success:true,awardedPoints:1,consecutiveCheckinDays:1,balance:1}，slx_app_checkin 1 行、ledger sign_in +1 balance_after=1；
    重复签到 {success:false,awardedPoints:0,balance:1} 且 DB 仍 1 行 1 流水；签到后第 1 天 CLAIMED、第 2 天 PENDING。
  - T8 POINTS-003/004：未完成 400、未知任务 404；收藏/身份选择/选校/关注名师均 200；任务均 progress=1 completed=true claimed=false；
    领取 favorite +1(余额 2) → 重复 false/+0/余额 2 → school_choice +2(余额 4) → follow_teacher +1(余额 5)；slx_user_task_progress 3 行 completed=1 且 rewarded_at 非空；
    流水 [task +1 → 5, task +2 → 4, task +1 → 2, sign_in +1 → 1]，type=sign_in 1 条，limit=2 两页游标翻页 hasMore true/false 正确。
  - T9 MSG-005/006：401/非法平台 400/空 token 400 → 注册 {deviceId, platform:"IOS", createdAt} DB ACTIVE 1 行；
    同 pushToken 刷新 deviceId 不变、仍 1 行、app_version=1.0.1；他人解绑 404、不存在 404、本人解绑 success 且 status=INVALID。
  - T10 INVITE-001：401；未配置 {enabled:false,title:"邀请好友",description:"",couponAmount:null,rules:[],expiresAt:null}；
    临时配置生效期内 {enabled:true,couponAmount:"50.00",description:"邀请好友注册并完成身份选择，返现 20 元",rules:2 条,expiresAt:"2027-12-31T23:59:59+08:00"}；
    过期配置 enabled=false；临时关闭 invite_friend 开关 enabled=false。
  - T11 DB 复核（清理前 = 清理后）：user 18、consent 66、checkin 0、ledger 0、task 0、device 0、status_log 0、config 1、switch 4。
  - 口径与已知偏差（如实记录）：见正文 §3。
result: 通过（接口层；不作为三端原生 UI 验收结论，MATRIX 对应行仍为「未执行」）
artifacts:
  - docs/99-assets/evidence/EVD-011-TC-app-account-points-verification.log
  - docs/99-assets/evidence/EVD-011-app-account-points-verify.py
---

# EVD-011 — App 账户 / 协议 / 积分 / 设备补齐（第八切片 S8，19 个 op，接口层）

- 被测模块：`shanliuxue-admin/backend/ruoyi-modules/ruoyi-shlx-app`：
  - 新增 `auth/AppPasswordHasher.java`（PBKDF2-HMAC-SHA256，120000 次迭代 + 16 字节随机盐，格式 `pbkdf2$迭代$salt$hash`）；
  - 扩展 `auth/AppAuthService.java`（AUTH-003/004/005/008、登录统一撤销冷静期注销、协议同意复用）与 `controller/AppAuthController.java`（+3 端点）；
  - 新增 `service/AppLegalService.java` + `controller/AppAgreementController.java`（LEGAL-001/002/003）+ `controller/AppConfigController.java`（ABOUT-001、INVITE-001）；
  - 新增 `service/AppPointsService.java`（POINTS-001..004）、`service/AppDeviceService.java` + `controller/AppDeviceController.java`（MSG-005/006）、`service/AppProfileService.java` + `controller/AppUserController.java`（ME-010）；
  - 扩展 `service/AppMeService.java` + `controller/AppMeController.java`（ME-006、ME-012、ME-013、AUTH-008、POINTS-001..004；`/app/me/summary.points` 复用 POINTS-001 口径）；
  - 种子 `backend/script/sql/shlx_app_seed.sql` 追加幂等 ALTER（slx_app_user 两列）+ `slx_points_rule` 10 行 + `slx_app_config_version` about 示例行；`script/sql/base|full/ry_vue_5.X.sql` 的 `slx_app_user` 建表同步两列。
- 执行记录：[EVD-011-TC-app-account-points-verification.log](./EVD-011-TC-app-account-points-verification.log) ｜ 可重放脚本：[EVD-011-app-account-points-verify.py](./EVD-011-app-account-points-verify.py)
- 当前结论：**接口层 107 条断言全部 PASS（exit=0）**；AI 自研自验阶段证据，不等同于 `TC-003` 2.0.0 的三端原生（iOS / Android / HarmonyOS）验收，未修改 `MATRIX.csv` 任何行。

## 1. 闭环路径（注册/登录 → 协议/关于 → 安全设置 → 注销冷静期 → 个人主页 → 积分签到/任务 → 推送设备 → 邀请配置 → 清理复基线）

| 步骤 | 角色 | 接口（x-api-id） | 结果 |
|---|---|---|---|
| T1 协议与关于 | 游客 / 登录 | `API-APP-LEGAL-001` `GET /app/agreements`、`API-APP-LEGAL-002` `GET /app/agreements/{agreementCode}`、`API-APP-ABOUT-001` `GET /app/about` | 通过（2 条 published 协议摘要+正文、404 校验；关于我们展示版本/客服电话/工作时间/生效协议） |
| T2 协议留痕 | 登录 | `API-APP-LEGAL-003` `POST /app/agreements/consents` | 通过（401/40023/40024 校验、写 slx_app_consent、重复同意幂等） |
| T3 密码体系 | 游客 / 登录 | `API-APP-AUTH-005` `POST /app/auth/password-reset`、`API-APP-AUTH-003` `POST /app/auth/password-login`、`API-APP-AUTH-008` `PUT /app/me/password` | 通过（验证码找回→直接登录、PBKDF2 落库、密码登录/带协议登录、改密后旧密码失效） |
| T4 一键登录 | 游客 | `API-APP-AUTH-004` `POST /app/auth/one-click-login` | 通过（开发模拟适配器：mock-手机号 / Redis 一次性 token；新号建号+协议留痕；无效凭证 40032） |
| T5 注销冷静期 | 登录 | `API-APP-ME-006` `POST /app/me/deletion` | 通过（二次确认、7 天冷静期、status_log、冷静期内再次登录自动撤销） |
| T6 他人主页 | 游客 / 登录 | `API-APP-ME-010` `GET /app/users/{userId}` | 通过（公开资料+isFollowing+archived+动态列表；隐私字段不回显；404 校验） |
| T7 支付密码 | 登录 | `API-APP-ME-012` `PUT /app/me/payment-password`、`API-APP-ME-013` `POST /app/me/payment-password/reset` | 通过（6 位数字、先验原密码、短信找回后旧密码失效） |
| T8 积分签到任务 | 登录 | `API-APP-POINTS-001` `GET /app/me/points`、`API-APP-POINTS-002` `POST /app/me/checkins`、`API-APP-POINTS-003` `POST /app/me/tasks/{taskId}/claim`、`API-APP-POINTS-004` `GET /app/me/points/ledger` | 通过（7 日奖励 +1/+1/+3/+6/+8/+10/+20、签到/任务防重复发放、余额与流水一致、游标分页/type 过滤） |
| T9 推送设备 | 登录 | `API-APP-MSG-005` `POST /app/devices`、`API-APP-MSG-006` `DELETE /app/devices/{deviceId}` | 通过（平台校验、pushToken 幂等刷新、归属校验、解绑置 INVALID） |
| T10 邀请配置 | 登录 | `API-APP-INVITE-001` `GET /app/invitations/config` | 通过（未配置不开放、有效期内开启、过期/开关关闭自动关闭） |
| T11 清理复核 | — | 数据库直查（pymysql） | 通过（临时数据全部清除，9 张表计数回到基线） |

## 2. 本轮新增接口（19 个契约 op）

| 模块 | 方法 / 路径 | x-api-id | 说明 |
|---|---|---|---|
| 认证 | `POST /app/auth/password-login` | API-APP-AUTH-003 | guest；`{account(手机号),password(6-16),agreementVersionIds?}`；未注册/密码错 40030、未设密码 40031、封禁 40310；协议传入时校验并留痕（40023/40024）；成功返回 LoginResult（tokens/isNewUser=false/needsIdentitySelection/user/deletionScheduledAt=null） |
| 认证 | `POST /app/auth/one-click-login` | API-APP-AUTH-004 | guest；`{carrierToken,agreementVersionIds}`；协议必填（40023/40024）；**开发模拟适配器**：`mock-<11位手机号>` 或 Redis 键 `shlx:app:oneclick:<token>`→手机号（一次性消费）；凭证无效 40032；新号自动建号（register_channel=oneclick）并留痕；返回 LoginResult |
| 认证 | `POST /app/auth/password-reset` | API-APP-AUTH-005 | guest；`{phone,code,newPassword(6-16),confirmPassword}`；新密码长度/确认校验 400；取 RESET 或 LOGIN 场景验证码（过期 40021、错误 40022）；未注册 40025；封禁 40310；重置后写 PBKDF2 哈希、清理验证码与限流键、直接签发令牌（LoginResult） |
| 认证 | `PUT /app/me/password` | API-APP-AUTH-008 | logged_in；`{oldPassword,newPassword(6-16)}`；尚未设密码 40033、原密码错 40030、新旧相同/长度不足 400；成功 `{success:true,message}` |
| 协议 | `GET /app/agreements` | API-APP-LEGAL-001 | guest；`{items:[AgreementSummary]}`（published，按 id 升序；type 映射 USER_AGREEMENT/PRIVACY_POLICY/OTHER，title 按类型映射） |
| 协议 | `GET /app/agreements/{agreementCode}` | API-APP-LEGAL-002 | guest；agreementCode=协议 id 字符串；不存在/非法/非 published 404；返回摘要 + `contentMarkdown`（content_rich） |
| 协议 | `POST /app/agreements/consents` | API-APP-LEGAL-003 | logged_in；`{agreementVersionIds[]}`；空 40023、失效 40024；按 (tenant,user,agreement_version_id) 幂等 upsert；返回 `{success:true,message:"协议同意已记录"}` |
| 配置 | `GET /app/about` | API-APP-ABOUT-001 | guest；`{versionName,versionCode,customerServicePhone,workingHours,agreements[]}`；来源 `slx_app_config_version(config_type='about', 最新 published).config_json`（appVersion/servicePhone/workHours/agreementVersionIds），缺失时电话/工作时间兜底 `slx_customer_service_config(status='enabled')`；versionCode 缺省由 x.y.z → major*10000+minor*100+patch 推导 |
| 配置 | `GET /app/invitations/config` | API-APP-INVITE-001 | logged_in；来源 `slx_app_config_version(config_type='invite', 最新 published).config_json`；未配置/超出 startAt~endAt/功能开关 `invite_friend`=false → `enabled:false`；`couponAmount` 输出两位小数字符串、`description`=cashbackText、`rules` 支持换行文本或 JSON 数组、`expiresAt`=endAt |
| 我的 | `POST /app/me/deletion` | API-APP-ME-006 | logged_in；`{confirm:true,reason?}`；非 true → 400；已 pending 幂等返回原生效时间；否则 deletion_status=pending、apply/effective=now/now+7d，写 `slx_user_status_log(action='DELETION_APPLY')`；返回 `{scheduledDeletionAt,coolingOffDays:7}`；**所有登录路径成功时自动撤销 pending 注销** |
| 我的 | `PUT /app/me/payment-password` | API-APP-ME-012 | logged_in；`{oldPassword?,newPassword,confirmPassword}`；支付密码须 6 位数字、两次一致；首次设置无需原密码；已设置须验原密码（缺失/错误 400/40030）；写 `payment_password_hash`（PBKDF2）并置 `payment_password_set=1` |
| 我的 | `POST /app/me/payment-password/reset` | API-APP-ME-013 | logged_in；`{phone,code,newPassword,confirmPassword}`；phone 须与当前账号绑定手机号一致（不一致 400）；验证码按 PAY_RESET→RESET→LOGIN 场景匹配（过期 40021、错误 40022）；重置支付密码并置标志位 |
| 我的 | `GET /app/users/{userId}` | API-APP-ME-010 | guest+logged_in；PublicUserProfile = UserSummary + `isFollowing`（仅登录态且非本人按 slx_app_follow USER 判定）+ `archived`（`{identity,joinedAt}`）+ `posts[]`（该用户 published+approved 帖子，按发布/创建时间倒序限 20，字段同 CommunityPostSummary，登录回显 liked/favorited）；他人主页 phoneMasked/emailMasked=null、pointsBalance=0；deleted(closed)/不存在/非法 404 |
| 积分 | `GET /app/me/points` | API-APP-POINTS-001 | logged_in；balance/available(=max(0,balance-frozen))/frozen/pending=0/consecutiveCheckinDays/todayCheckedIn/checkinRewards[7 项 {day,points,state:CLAIMED\|TODAY\|PENDING}]/tasks[{taskId,title,rewardPoints,progress,target,completed,claimed}] |
| 积分 | `POST /app/me/checkins` | API-APP-POINTS-002 | logged_in；同日重复签到 `{success:false,awardedPoints:0,consecutiveCheckinDays,balance}`（不重复发放）；首次/连续签到按 7 日循环奖励发分，写 `slx_app_checkin`（uk user+date）+ `slx_points_ledger(change_type='sign_in')` 并更新余额；返回 `{success:true,awardedPoints,consecutiveCheckinDays,balance}` |
| 积分 | `POST /app/me/tasks/{taskId}/claim` | API-APP-POINTS-003 | logged_in；taskId=rule_key 或数值 id；不存在 404、未完成 400、当日已领取 `{success:false,awardedPoints:0}`；完成后 upsert `slx_user_task_progress`(completed=1, rewarded_at=now，当日唯一) 并写流水（change_type='task'）发分；返回 `{success:true,awardedPoints}` |
| 积分 | `GET /app/me/points/ledger` | API-APP-POINTS-004 | logged_in；query `type`（lower(change_type) 精确）/`cursor`（上一页末条 ledgerId）/`limit`（默认 20，夹取 1..100）；id 倒序，项 `{ledgerId,type,change,balanceAfter,reference,createdAt,status:null}`；返回 `{items,nextCursor,hasMore}` |
| 设备 | `POST /app/devices` | API-APP-MSG-005 | logged_in；`{platform:IOS\|ANDROID(大小写不敏感),pushToken,appVersion,deviceModel?}`；同 pushToken 幂等更新（user/platform/device/version，status=ACTIVE，last_active_at=now）；返回 `{deviceId,platform,createdAt}` |
| 设备 | `DELETE /app/devices/{deviceId}` | API-APP-MSG-006 | logged_in；仅本人设备（他人/不存在 404）；置 status='INVALID'；返回 `{success:true,message:"设备已解绑"}` |

## 3. 数据口径与设计说明

- **实现级 schema 补充（如实记录）**：`slx_app_user` 原表无密码列，本轮增加 `login_password_hash`、`payment_password_hash`（VARCHAR(200) NULL）；base/full 建表与 `shlx_app_seed.sql` 幂等动态 ALTER 同步。密码哈希统一 `AppPasswordHasher`：PBKDF2-HMAC-SHA256、120000 次迭代、16 字节随机盐、256 位密钥，格式 `pbkdf2$120000$<saltB64>$<hashB64>`，验证使用 `MessageDigest.isEqual` 常量时间比较。
- **账号密码登录的首次设置路径**：契约无独立「设置初始登录密码」接口，用户首次设置密码走 AUTH-005 忘记密码（注册手机号 + 短信验证码）→ 重置为已知密码并直接登录；AUTH-008 仅用于已设置密码用户的修改（尚未设置返回 40033 并提示走找回密码流程）。
- **错误码约定**：参数校验 400；未登录 401；资源不存在 404；验证码过期 40021 / 错误 40022；协议未同意 40023 / 协议版本失效 40024；未注册 40025；账号或密码错误/原密码错误 40030；未设置登录密码 40031；一键登录凭证无效 40032；尚未设置登录密码（改密）40033；封禁 40310（沿用既有）。与既有 App 接口 `ServiceException(msg, code)` 风格一致。
- **登录统一副作用**：所有登录路径（短信、密码、一键、找回密码）成功后都会更新 `last_login_at` 并按 REQ-APP-067 撤销冷静期内注销（`deletion_status='none'`、清空 apply/effective 时间）；`LoginResult.deletionScheduledAt` 始终为 null。
- **一键登录模拟适配器**：本机未接入运营商网关，`carrierToken` 支持 `mock-<11位手机号>` 或 Redis 键 `shlx:app:oneclick:<token>`（值为手机号，消费后删除）；凭证无法解析或已过期返回 40032 并提示改用手机号登录；接入真实网关时替换 `AppAuthService.oneClickLogin` 的凭证解析段即可（对外行为不变）。
- **签到口径**：连续天数 = 昨日有签到记录则前值+1，否则重置 1；奖励日序号 `((consecutive-1) % 7)+1`（第 8 天回到第 1 天奖励）；`checkinRewards[].state`：今日已签 → ≤当日序号 CLAIMED，其余 PENDING；未签 → 小于下一次序号 CLAIMED、等于 TODAY、其余 PENDING；`consecutiveCheckinDays` 在断签次日展示 0（自昨日/今日最近一次签到推算）。
- **积分规则数据源**：优先读 `slx_points_rule`（CHECKIN：rule_key `day_1..day_7`；TASK：`config_json={"metric","target"}`），缺失时回退代码默认 7 日奖励与三项默认任务；本轮种子写入 10 行（ID 9000000000000002201..2207、2211..2213，status='enabled'）。
- **每日任务进度口径（当日实时统计，不依赖异步埋点）**：`favorite`=当日 `slx_app_interaction(action_type='FAVORITE')` 新增数；`follow_teacher`=当日 `slx_app_follow(lower(target_type)='teacher')` 新增数；`school_choice`=当日 `slx_app_school_choice` 新增数；target 取自 rule config_json（均为 1）。`slx_user_task_progress` 按 (tenant,user,task_key,stat_date) 唯一，`rewarded_at` 非空即当日已领取，重复领取返回 `success=false`（HTTP 200）。
- **积分流水**：`change_type` 取值 `sign_in` / `task`（与 TDD §4.13 枚举一致），`biz_type` 分别为 `app_checkin` / `user_task`；`reference` 优先取 `remark`，否则 `biz_type[#biz_id]`；`status` 恒 null；游标为末条 `ledgerId`。
- **注销**：`deletion_status='pending'`、`deletion_apply_at=now`、`deletion_effective_at=now+7d`；`slx_user_status_log` 记录 `action='DELETION_APPLY'`、reason、start_at/end_at、operator_id=userId；**到期实际删除/匿名化的批处理任务未在本切片实现**（PRD 到期动作待运维任务/管理端注销管理，见 §6）。
- **支付密码**：仅允许 6 位数字（`^\d{6}$`）；与登录密码分离存储；`payment_password_set=1` 表示已设置。
- **关于我们/邀请配置存储**：共用 `slx_app_config_version`（config_type=`about` / `invite`，status='published' 最新 version_no 行）；本轮 about 种子 ID 9000000000000002311（appVersion 1.0.0、servicePhone 400-000-0000、workHours 周一至周五 9:00-18:00、agreementVersionIds 指向两条 published 协议）。管理端 `API-APP-CONFIG-ABOUT-*` / `INVITE-*` 仍属管理端 236 个未实现 op，后续实现时直接读写同一存储即可令 App 配置生效。邀请配置未预置种子（默认未配置 → enabled=false，符合「未配置不开放」）。
- **他人主页隐私**：查看他人时 `phoneMasked`/`emailMasked` 置 null、`pointsBalance` 置 0；`followerCount` 仅统计 `target_type='USER'`（与 `/app/me/summary` 同口径）；`posts` 仅返回 `published+approved`；`liked/favorited` 仅登录查看者计算；`isFollowing` 只判定 `target_type='USER'`。
- **设备**：`push_token` 按租户唯一（uk_push_token），重复注册执行 update 并激活；`deviceId` 即 `slx_app_device_token.id`。

## 4. 覆盖的 SC / 接口层结论（MATRIX 不改）

| TC | SC | 接口层已验证要点 | MATRIX 仍为 |
|---|---|---|---|
| TC-104 | SC-090 | 手机号验证码登录（EVD-004 既有）+ 账号密码登录（AUTH-003）+ 一键登录模拟适配器（AUTH-004：新号自动建号、失败引导手机号登录） | 未执行（三端 UI 未建；运营商一键登录网关未接、年龄门禁未实现） |
| TC-105 | SC-091 | 协议默认不勾选与登录拦截的接口层：未传协议 40023、失效 40024；协议列表/详情/同意留痕 | 未执行（三端 UI 未建；默认不勾选属客户端行为） |
| TC-106 | SC-092 | 注册手机号 + 短信验证码找回；新密码 6-16 位 + 确认密码校验；重置后直接登录；改密校验原密码 | 未执行（三端 UI 未建） |
| TC-160 | SC-146 | 推送设备注册/幂等刷新/解绑（MSG-005/006）；实际推送通道与每日上限策略未实现 | 未执行（三端 UI 未建；真实推送未接） |
| TC-162 | SC-148 | 他人主页公开资料 + 关注状态 + 档案摘要 + 动态列表；查看自己复用 UserSummary | 未执行（三端 UI 未建；分享/举报/复制链接属客户端） |
| TC-163 | SC-149 | 积分概览/连续签到/7 日奖励 +1/+1/+3/+6/+8/+10/+20/今日签到/每日任务/任务奖励按配置/同日防重复发放 | 未执行（三端 UI 未建；兑换记录时间筛选属商城切片） |
| TC-167 | SC-153 | 邀请配置未配置/过期/开关关闭不开放，生效期内返回面额/返现文案/规则 | 未执行（三端 UI 未建；邀请注册发券链路未实现） |
| TC-168 | SC-154 | 关于我们版本号/客服电话/工作时间/当前生效协议；协议列表与详情 | 未执行（三端 UI 未建） |
| TC-169 | SC-155 | 支付密码首次设置/校验原密码修改/短信找回；设置后 paymentPasswordSet 同步 | 未执行（三端 UI 未建；14–18 岁未成年人默认关闭推荐/营销未实现） |
| TC-170 | SC-156 | 注销二次确认、7 天冷静期、冷静期内登录自动撤销、状态日志 | 未执行（三端 UI 未建；到期删除/匿名化批处理未实现） |
| TC-180 | SC-166 | 积分余额与可用积分（available=max(0,balance-frozen)）口径 | 未执行（三端 UI 未建；兑换扣减属商城切片） |

> 结论：S8 的 19 个契约 op 已在接口层打通并通过真实 MySQL/Redis 全链路自验；**不更改 `MATRIX.csv`**（保持 通过 3 / 未执行 191），不构成三端原生验收结论。

## 5. 自验过程说明

- 脚本共 107 条断言，第 3 次运行 **107/107 PASS**（exit=0），清理后 9 张表计数与清理前基线一致。
- 运行过程中发现并修复的问题（如实记录）：
  1. **AUTH-004 Redis 一次性凭证分支类型转换**：`RedisUtils.getCacheObject` 经 JSON 编解码把纯数字字符串（手机号）反序列化为 Long，直接赋值给 String 触发 `ClassCastException`；改为按 Object 读取后 `String.valueOf(...)` 再校验手机号格式，重启后通过（对应日志第 34–37 类断言）。
  2. **验证脚本临时邀请配置写入**：以 SQL 字符串字面量写入含换行的 JSON 触发 MySQL 3140 Invalid JSON；改为 `json.dumps` 参数化写入后通过。
  3. 此前两次失败运行遗留的测试用户与临时行已按本次创建的 userId/固定临时 id 精确清理（未使用宽泛条件），清理后计数回到基线 18/66/1/4 再执行正式验证。
- 说明：本轮未发现其他产品代码缺陷；`shlx_app_seed.sql` 中的动态 ALTER 与种子在本地以逐句执行方式入库验证（本机无 `mysql` 客户端）。

## 6. 未覆盖 / 待办（不夸大）

- 三端原生 UI 工程（iOS / Android / HarmonyOS）仍未建：本轮未做任何 UI 验收。
- 一键登录为**模拟适配器**（未接入运营商认证网关）；短信验证码为固定码 123456（开发/测试模式），年龄门禁（≥14 周岁）未实现。
- 注销到期后的实际删除/匿名化批处理任务、管理端注销管理未实现；`slx_user_status_log` 仅记录申请事件。
- 推送仅做设备 token 注册/失效，未接入真实 APNs/厂商推送通道，未实现推送策略/每日上限（REQ-APP-057 业务部分）。
- 邀请活动仅提供配置读取（`enabled=false` 不开放）；邀请关系、注册成功发无门槛券链路未实现。
- 每日任务进度为「当日实时计数」口径（favorite/follow_teacher/school_choice 各 1 次），未做通用任务事件总线；签到/任务的积分冻结、待结算、兑换扣减属商城/管理端积分切片。
- 管理端 236 个未实现 op（含 `API-APP-CONFIG-ABOUT-*`、`INVITE-*`、`POINTS-*` 管理接口）、App 其余 65 个未实现 op（S9–S14：院校/排名/专业/学分转化/录取率/其他测试 19、社区 13、汇款 4、商城交易 17、AI 小闪 6、翻译 6）仍未实现；A8 OTP / `X-Sensitive-Token` 签发、A9 审计日志前端页、真实 OSS 未接。
- `MATRIX.csv` 仍为 通过 3 / 未执行 191；`READINESS-003` 仍为「开发已获授权、自主验收未就绪」；本轮改动未做 git commit / PR（用户未要求）。