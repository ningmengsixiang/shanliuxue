---
project_id: shanliuxue
doc_id: EVD-005
doc_type: EVD
spec_version: 1.0.0
status: 已记录
owner: 验证执行
updated_at: 2026-12-27
changelog:
  - 1.0.0 | 2026-12-27 | 首次登记 App 实名认证→管理端审核→预约→站内信 全链路（S6–S10）接口层验证证据
evd_id: EVD-005
tc_id: TC-005 / TC-107 / TC-108 / TC-130 / TC-131 / TC-159 / TC-160 / TC-161 / TC-166 / TC-169（接口层，非三端 UI 验收）
sc_id: SC-005 / SC-093 / SC-094 / SC-116 / SC-117 / SC-145 / SC-146 / SC-147 / SC-152 / SC-155
req_id: REQ-ADM-007 / REQ-APP-004 / 005 / 027 / 028 / 056 / 057 / 058 / 063 / 066
commit: 42b2b97fe8b04fa5527dafd9e9c3852ecfa51ecf + 2026-12-27 工作区未提交改动
environment: local macOS arm64; OpenJDK 21.0.11; MySQL 8 shanliuxue_admin (租户 000000); Redis 127.0.0.1:6379 db2; API base http://127.0.0.1:8086（8085 被本机 aiep-focus-admin 进程占用，改用 8086）
executed_at: 2026-12-27T10:54:06+08:00
executor: lead (AI)
steps: |
  1. 种子：shanliuxue-admin/backend/script/sql/shlx_app_seed.sql（追加已实名学生林同学的 slx_student_certification 审核通过记录 9000000000000000401）
  2. 构建：cd shanliuxue-admin/backend && mvn -q -DskipTests -pl ruoyi-admin -am package
  3. 启动：java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8086
  4. 运行：python3 docs/99-assets/evidence/EVD-005-app-cert-message-verify.py http://127.0.0.1:8086（脚本全文随附）
  5. 复核数据库：slx_app_user / slx_student_certification / slx_message_record / slx_appointment（结果追加在日志末尾）
expected: |
  随机新号短信登录 → 身份选择/切换（confirm 校验、六选一枚举、切换不清数据）→ 资料编辑（昵称长度/邮箱格式校验、邮箱掩码）→ 设置读写（个性化开关落库、rememberLogin 会话偏好）→ 我的首页聚合（未选身份/未实名/未读 0/积分 0/功能开关）。
  实名认证：初始 NONE；OCR 未接入返回明确错误 50301 不伪造结果；缺 Idempotency-Key 400；ocrConfirmed=false 400；证件号非法 400；提交成功 PENDING；同 key 重放返回首次结果（submittedAt 一致）；审核中不同 key 重提 400；状态查询含姓名/证件号掩码；提交写系统站内信「实名认证已提交」；未通过前预约仍被 40312 拦截。
  管理端：admin 验证码+加密体登录成功；学生实名待审列表按 userId 过滤返回 1 条（掩码、attemptNo=1、无明文）；详情未带敏感令牌只回掩码（realName/idNo=null）并带 ocrResultJson；驳回缺 rejectCode/rejectReason 40001；驳回成功同步 userCertStatus=rejected；App 状态 REJECTED 并展示驳回原因、收到「实名认证已驳回」；驳回后重提生成新记录 attemptNo=2；审核通过同步 approved；同一认证再次审核 40901；App 状态 APPROVED、我的聚合 studentCertStatus=APPROVED。
  预约→站内信：实名通过后提交 3 条预约；老师收到 3 条「新的预约申请」；接受→完成、学生取消、老师拒绝（名额已满）；老师收到「学生取消了预约」；学生收到「老师已接受预约 / 咨询已完成 / 老师未接受预约（含原因）」。
  消息中心：未读汇总 APPOINTMENT=3/SYSTEM=4/total=7；单条已读后 total=6；学生读取老师消息 404（越权隔离）；按类型全部已读只剩 SYSTEM=4；全部已读 total=0 hasUnread=false 且我的聚合 unreadCount=0；非法 type 400；limit=1 分页 hasMore/nextCursor/total 正确；未登录 401。
actual: |
  65 条断言全部 PASS（exit=0），断言明细见日志 [01]–[65]。
  关键结果：新号 identity=null → UNDERGRADUATE → EDUCATOR → UNDERGRADUATE 切换成功；PATCH /app/me 后 nickname=猛爷测试号、bio=目标：澳洲硕士、emailMasked=m***@example.com；settings 默认 true/true/false 且开关切换后读回 false/false；summary features 4 个开关；实名提交 PENDING（submittedAt=2026-12-27T10:54:06.033+08:00）且同 key 重放一致；状态查询 nameMasked=王**、idNoMasked=110***********751X；管理端列表 certId=2137019158888448002 pending attemptNo=1；驳回（PHOTO_BLUR/身份证照片不清晰）→ 重提 attemptNo=2 certId=2137019162118062081 → 通过；重复审核 40901「该实名认证已审核，不能重复审核」；预约 29/30/31 分别 completed / cancelled / rejected（reason=名额已满）；老师（陈立）消息 APPT_SUBMITTED/APPT_CANCELLED；学生消息 SYSTEM 4 条 + APPOINTMENT 3 条（已读状态流转后 is_read=1）。
  DB 核查（日志末尾）：用户 cert_status=approved；两条认证记录 attempt_no=1(rejected, reviewer=1, PHOTO_BLUR) 与 attempt_no=2(approved)；id_no_cipher 长度 46 且不含明文证件号；id_no_hash 长度 64；ocr_result_json 含 validFrom/validUntil；学生消息 SYSTEM 4 / APPOINTMENT 3 均 is_read=1；预约 29 completed / 30 cancelled / 31 rejected。
result: 通过（接口层；不作为三端原生 UI 验收结论，MATRIX 对应行仍为「未执行」）
artifacts:
  - docs/99-assets/evidence/EVD-005-TC-app-cert-message-verification.log
  - docs/99-assets/evidence/EVD-005-app-cert-message-verify.py
  - shanliuxue-admin/backend/script/sql/shlx_app_seed.sql
---

# EVD-005 — App 实名认证 → 管理端审核 → 预约 → 站内信 全链路（S6–S10，接口层）

- 被测模块：`shanliuxue-admin/backend/ruoyi-modules/ruoyi-shlx-app`（App 端 12 个新增 `/app/**` 端点）+ `ruoyi-modules/ruoyi-system`（管理端学生实名审核 3 个 `/shlx/certifications/students/**` 端点）
- 执行记录：[EVD-005-TC-app-cert-message-verification.log](./EVD-005-TC-app-cert-message-verification.log) ｜ 可重放脚本：[EVD-005-app-cert-message-verify.py](./EVD-005-app-cert-message-verify.py)
- 当前结论：**接口层全链路 65 条断言全部通过**；这是 AI 自研自验的阶段证据，不等同于 `TC-003` 2.0.0 的三端原生（iOS / Android / HarmonyOS）验收，因此未把 `MATRIX.csv` 的 App 行改为「通过」。

## 1. 闭环路径（新用户到预约完成/通知已读，全程无预置实名数据）

| 步骤 | 角色 | 接口（x-api-id） | 结果 |
|---|---|---|---|
| S6 我的 / 身份 / 设置 | 新号学生 | `API-APP-ME-002` PATCH /app/me、`API-APP-ME-003` PUT /app/me/identity、`API-APP-ME-001` GET /app/me/summary、`API-APP-ME-004` GET /app/me/settings、`API-APP-ME-005` PATCH /app/me/settings | 通过 |
| S7 学生实名提交 | 学生 | `API-APP-CERT-001` GET、`API-APP-CERT-002` POST（Idempotency-Key 幂等）、`API-APP-CERT-003` POST ocr（未接入返回 50301） | 通过 |
| S8 管理端审核 | admin（运营/superadmin） | `API-STUDENT-CERT-LIST`、`API-STUDENT-CERT-GET`、`API-STUDENT-CERT-REVIEW`（驳回→重提→通过→重复审核 40901） | 通过 |
| S9 预约 → 老师端 | 学生、老师（陈立） | `API-APP-APPT-002` 提交 ×3、`API-APP-TCH-012/013/014/015` 接受/完成/拒绝、`API-APP-APPT-005` 取消 | 通过 |
| S10 消息中心 | 学生、老师 | `API-APP-MSG-001..004`：四类消息、未读汇总、单条已读、按类型/全部已读、越权 404 | 通过 |

## 2. 本轮新增接口（15 个 operation）

| 模块 | 路径 | x-api-id | 说明 |
|---|---|---|---|
| 我的 | `PATCH /app/me` | API-APP-ME-002 | 昵称 ≤32 / 签名 ≤255 / 邮箱格式校验，返回 UserSummary（emailMasked） |
| 我的 | `PUT /app/me/identity` | API-APP-ME-003 | 六选一枚举 + confirm=true，切换不清数据 |
| 我的 | `GET /app/me/summary` | API-APP-ME-001 | user + unreadCount + points + studentCertStatus + features |
| 我的 | `GET/PATCH /app/me/settings` | API-APP-ME-004/005 | 个性化开关落 `slx_app_user.recommend_switch`；rememberLogin 存 Redis 会话偏好 |
| 实名 | `GET /app/certifications/student` | API-APP-CERT-001 | 状态 + 驳回原因 + 掩码姓名/证件号 + 时间 |
| 实名 | `POST /app/certifications/student` | API-APP-CERT-002 | Idempotency-Key 必填（Redis 缓存 24h 重放）；证件号 AES-GCM 密文 + HMAC 哈希 + 掩码；attempt_no 递增 |
| 实名 | `POST /app/certifications/student/ocr` | API-APP-CERT-003 | 未接入 OCR 供应商 → 50301 明确提示（不伪造识别结果） |
| 消息 | `GET /app/messages` | API-APP-MSG-001 | 四类过滤 + 分页（total/hasMore/nextCursor） |
| 消息 | `GET /app/messages/unread-summary` | API-APP-MSG-002 | total/byType/hasUnread（bootstrap 与我的聚合同源） |
| 消息 | `POST /app/messages/{messageId}/read` | API-APP-MSG-003 | 按 user_id 隔离，非本人/不存在 404 |
| 消息 | `POST /app/messages/read-all` | API-APP-MSG-004 | 可按 type 或全部 |
| 管理端 | `GET /shlx/certifications/students` | API-STUDENT-CERT-LIST | `cert:student:view`，status/userId/keyword/submittedAtFrom/To/rejectCode 过滤，分页 |
| 管理端 | `GET /shlx/certifications/students/{id}` | API-STUDENT-CERT-GET | 未带 X-Sensitive-Token 时只回掩码（realName/idNo=null） |
| 管理端 | `POST /shlx/certifications/students/{id}/review` | API-STUDENT-CERT-REVIEW | `cert:student:review`，approve/reject，同步 `slx_app_user.cert_status` 并写站内信 |

业务事件写站内信（`slx_message_record`）：提交实名（CERT_SUBMITTED）、驳回（CERT_REJECTED）、通过（CERT_APPROVED）、提交预约（APPT_SUBMITTED→老师）、取消（APPT_CANCELLED→老师）、接受（APPT_ACCEPTED→学生）、拒绝（APPT_REJECTED→学生）、完成（APPT_COMPLETED→学生）。

## 3. 覆盖的 SC / 接口层结论（MATRIX 不改）

| TC | SC | 接口层已验证要点 | MATRIX 仍为 |
|---|---|---|---|
| TC-005 | SC-005 | 管理端列表/详情/审核通过或驳回，回写 `app_user.cert_status`，驳回可重提（attempt_no 递增） | 未执行（缺 X-Sensitive-Token、审核页 UI、其他管理端场景） |
| TC-107 | SC-093 | 六选一身份、confirm 校验、首次选择成功 | 未执行（三端 UI 未建） |
| TC-108 | SC-094 | 身份切换（学生↔教育从业者）不清除数据 | 未执行（三端 UI 未建） |
| TC-130 | SC-116 | 提交预约成功、状态流转、站内信通知（提交/接受/拒绝/完成/取消） | 未执行（推送通道/每日上限未做、三端 UI 未建） |
| TC-131 | SC-117 | 实名前 40312 → 提交（PENDING）→ 驳回 → 重提 → 通过 → 可预约 | 未执行（OCR 真实识别未接入、三端 UI 未建） |
| TC-159 | SC-145 | 四类消息过滤、时间倒序、未读红点、空态由列表 total=0 体现 | 未执行（日期分组由客户端渲染、三端 UI 未建） |
| TC-160 | SC-146 | 未读汇总与已读状态一致（读后 total/byType 同步） | 未执行（实时推送/合并推送/每日上限未实现） |
| TC-161 | SC-147 | 我的首页聚合：资料、认证标识、积分条数据、未读数、功能开关 | 未执行（关注/粉丝/收藏等入口后端未做、三端 UI 未建） |
| TC-166 | SC-152 | 提交审核、四态（NONE/PENDING/APPROVED/REJECTED）、驳回展示原因并可重提、幂等 | 未执行（OCR 未接入、影像签 URL 未做、三端 UI 未建） |
| TC-169 | SC-155 | 个性化推荐开关读写、记住登录、支付密码是否已设置、手机/邮箱展示 | 未执行（支付密码修改/找回、14–18 默认关个性化未做、三端 UI 未建） |

> 结论：接口层已能支撑「新号注册 → 选身份 → 实名提交 → 管理端审核 → 预约 → 老师处理 → 站内信已读」的完整业务闭环；**不更改 MATRIX 任何行**（仍 通过 3 / 未执行 191）。

## 4. 自验过程中发现并修复的问题

| # | 问题 | 修复 | 复验 |
|---|---|---|---|
| 1 | `POST /app/certifications/student` 返回的 `submittedAt` 带微秒（`LocalDateTime.now()`），而状态查询读回 `datetime(3)` 毫秒，同一提交两接口时间字符串不一致 | 提交时把 `now` 截断到毫秒精度再返回/入库 | 复验 `[25]` 通过（`...06.033+08:00` 两接口一致） |
| 2 | 管理端审核接口带 `@RepeatSubmit` 重复提交保护，同一请求体立即重放返回 500「不允许重复提交，请稍候再试」，未命中状态机 40901 | 非缺陷：重复提交保护先于业务校验；用不同请求体验证服务层状态机 | 复验 `[40]` 40901「该实名认证已审核，不能重复审核」 |
| 3 | 上一轮使用的 8085 端口已被本机 `aiep-focus-admin`（另一项目）占用，shlx 服务无法在 8085 启动 | 本轮改用空闲端口 8086 启动验证，不动其他项目进程 | 服务 8086 正常启动，65 条断言通过 |

## 5. 未覆盖 / 待办（不夸大）

- 身份证 OCR 真实供应商未接入（`API-APP-CERT-003` 返回 50301 明确提示，客户端走手填）；`id_valid_from` / `id_valid_until` 物理列未落库（RF-06 待 DATA-001 1.2.0 CR），当前有效期暂存 `ocr_result_json`，学生认证状态接口 `validUntil` 返回 null。
- 管理端详情 `X-Sensitive-Token` 二次验证/明文查看、影像签名 URL、敏感访问日志未实现（当前一律只回掩码）；管理端审核未强制 `X-Idempotency-Key`（沿用 `@RepeatSubmit`）。
- 推送通道（App 推送/合并且每日 ≤3 条，TC-160 后半）未实现，本轮仅站内信入库；消息日期分组由客户端渲染。
- 其他未接入的 App 模块：一键登录/密码登录/找回密码、老师认证与资料维护、首页/搜索/案例/排名榜/专业库/讲座/社区/商城/订单/积分/汇款/服务方案/AI/翻译/邀请等（API-002 其余端点）；三端原生 UI 工程未建。
- 测试数据为本地种子示例数据（老师陈立/周岚、院校 4 所等均为示例）。