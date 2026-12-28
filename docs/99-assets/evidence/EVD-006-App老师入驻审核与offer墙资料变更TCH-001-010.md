---
project_id: shanliuxue
doc_id: EVD-006
doc_type: EVD
spec_version: 1.0.0
status: 已记录
owner: 验证执行
updated_at: 2026-12-27
changelog:
  - 1.0.0 | 2026-12-27 | 首次登记老师端入驻→管理端审核→offer 墙→资料变更→预约 全链路（TCH-001..010 + 管理端 7 接口）接口层验证证据
evd_id: EVD-006
tc_id: TC-003 / TC-004 / TC-006 / TC-007 / TC-182 / TC-183 / TC-184 / TC-185 / TC-186 / TC-187 / TC-188（接口层，非三端 UI 验收）
sc_id: SC-003 / SC-004 / SC-006 / SC-007 / SC-168 / SC-169 / SC-170 / SC-171 / SC-172 / SC-173 / SC-174
req_id: REQ-ADM-008 / 009 / 010 / REQ-APP-079 / 080 / 081 / 082 / 083 / 084 / 085
commit: 42b2b97fe8b04fa5527dafd9e9c3852ecfa51ecf + 2026-12-27 工作区未提交改动
environment: local macOS arm64; OpenJDK 21.0.11; MySQL 8 shanliuxue_admin (租户 000000); Redis 127.0.0.1:6379 db2; API base http://127.0.0.1:8086（8085 被本机 aiep-focus-admin 进程占用，沿用 8086）
executed_at: 2026-12-27T11:19:41+08:00
executor: lead (AI)
steps: |
  1. 构建：cd shanliuxue-admin/backend && mvn -q -DskipTests -pl ruoyi-admin -am package
  2. 启动：java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8086
  3. 运行：python3 docs/99-assets/evidence/EVD-006-app-teacher-onboarding-verify.py http://127.0.0.1:8086（脚本全文随附）
  4. 复核数据库：slx_app_user / slx_teacher_certification / slx_teacher_profile / slx_teacher_profile_change / slx_offer_wall_item / slx_message_record / slx_appointment（结果追加在日志末尾）
expected: |
  新号 → 选教育从业者：未选身份或学生身份访问老师端 40313；概览 NONE / profileCompleted=false / canUseTeacherFeatures=false；资料为空；认证中心 NONE；未认证访问 offer 墙 40313；学生身份访问老师端概览 40313。
  基本资料：缺 realName 400；擅长阶段/擅长院校 9 个（超上限 8）400；非法邮箱 400；从业年限 99 400；保存成功回显全字段；概览 profileCompleted=true。
  认证：未做实名/学历直接提交审核 400；ocrConfirmed=false / 证件号非法 / 有效期倒挂 400；实名提交成功→PENDING；缺发证时间 / 未来发证时间 400；学历提交成功→PENDING；提交审核成功→PENDING（attempt_no=1）；审核中 资料修改/重复提交实名/学历/审核 均 400，offer 上传 40313；站内信 1 条「教师认证资料已提交」。
  管理端：教师入驻待审列表（userId 过滤）1 条且只回掩码、无明文字段；详情 realName/idNo/profile.email=null，含 idFrontFileId/idValidFrom/idValidUntil/liveResultJson/educationCertNo 与 profile 快照（bookingEnabled=false）；驳回缺 rejectCode/rejectReason 40001；驳回成功→实名/学历均 rejected 并同步 userCertStatus=rejected、teacherProfileId=null；App 展示 REJECTED 与驳回原因、收到「教师认证已驳回」；重提后同 certId、attemptNo=2；审核通过→approved、返回 teacherProfileId、userCertStatus=approved；重复审核 40901；App APPROVED、canUseTeacherFeatures=true；公开名师主页可见。
  offer 墙：年份 1999 / 数量 0 / 不存在院校 400；上传成功 PENDING；老师列表 1 条；管理端列表字段（teacherName/证明文件/数量/年份）与 keyword+年份过滤；驳回缺原因 40001→驳回成功→老师看到 REJECTED+原因；重提新条目→删除待审成功→越权删除他人条目 404；再提交→管理端通过→重复通过 40901→老师不可自删（400）；公开名师主页展示；offerCount=1；下架缺原因 40001→下架成功 removed→重复下架 40902；主页隐藏；站内信 驳回/通过/下架 均通知。
  资料变更：已认证老师 PUT 返回新内容但对外主页仍旧资料；本人 GET 显示待审内容；管理端待审变更单 changedFields=[city,intro]、before/after 快照；驳回缺原因 40001→驳回成功 appliedAt=null→本人资料回到旧值；再提交→审核通过 appliedAt 非空→重复审核 40901→对外主页生效；站内信 驳回/通过 通知。
  预约：认证通过的新老师可被学生预约成功（pending）；老师概览 pendingStudentCount=1；我的学生待处理包含该预约；接受→ACCEPTED；待处理数归 0。
actual: |
  99 条断言全部 PASS（exit=0），断言明细见日志 [01]–[99]。
  关键结果：随机新号 137****9672（userId 2137025597849772033）→ EDUCATOR；资料保存（王老师 / 广州 / 6 年 / 三组多选各 2 项）；实名（110***********751X）→ 学历（SYD-EDU-2020-0001 / 2020-07-01）→ 提交审核 attempt=1 → admin 驳回（EDU_PHOTO_BLUR / 学历证书照片模糊）→ App REJECTED + 双原因 → 重提 → 同 certId 2137025598411808769 attemptNo=2 → 通过（teacherProfileId 2137025598311145474，reviewerId=1）→ 重复审核 40901。
  offer 墙：驳回条目 2137025599510716418（截图不清晰）→ 新条目删除（待审可删）→ 条目 2137025599728820225 通过→主页展示→不可自删→下架（核实截图造假）→主页隐藏；管理端重复 approve 40901 / 重复 remove 40902。
  资料变更：变更单 2137025600035004418（rejected，请补充城市变更说明）与 2137025600194387969（approved）；通过后公开主页 city=深圳 / bio=修改后的介绍：专注港新澳联申。
  预约：学生（9000000000000000301 林同学）预约新老师成功 → 老师接受 → 预约 32 accepted；新老师消息 10 条（TEACHER_CERT 4 / OFFER_WALL 3 / TEACHER_PROFILE_CHANGE 2 / APPOINTMENT 1）。
  DB 核查（日志末尾）：slx_app_user identity=educator cert_status=approved；slx_teacher_certification status=approved attempt_no=2、id_no_mask=110***********751X、密文 46 字节且不含明文（LOCATE=0）、hash 64 位、id_files_json 为第二次上传 0511/0512、live_result_json PASS、education_file_id 0513、issue_date 2020-07-01；slx_teacher_profile city=深圳、work_start_year=2020、booking_enabled=1、certified_at 非空、expert_countries/tag_codes='[]'；slx_teacher_profile_change 2 行（rejected/approved）；slx_offer_wall_item 2 行（rejected/removed，待审删除条目不存在）；消息 10 条均未读；预约 32 accepted。
result: 通过（接口层；不作为三端原生 UI 验收结论，MATRIX 对应行仍为「未执行」）
artifacts:
  - docs/99-assets/evidence/EVD-006-TC-app-teacher-onboarding-verification.log
  - docs/99-assets/evidence/EVD-006-app-teacher-onboarding-verify.py
---

# EVD-006 — 老师端入驻 → 管理端审核 → offer 墙 → 资料变更 → 预约 全链路（TCH-001..010 + 管理端 7 接口，接口层）

- 被测模块：`shanliuxue-admin/backend/ruoyi-modules/ruoyi-shlx-app`（App 端新增 10 个 `/app/teacher/**` 端点）+ `ruoyi-modules/ruoyi-system`（管理端教师入驻审核 3 个 + 资料变更审核 2 个 + offer 墙审核 2 个端点）
- 执行记录：[EVD-006-TC-app-teacher-onboarding-verification.log](./EVD-006-TC-app-teacher-onboarding-verification.log) ｜ 可重放脚本：[EVD-006-app-teacher-onboarding-verify.py](./EVD-006-app-teacher-onboarding-verify.py)
- 当前结论：**接口层全链路 99 条断言全部通过**；这是 AI 自研自验的阶段证据，不等同于 `TC-003` 2.0.0 的三端原生（iOS / Android / HarmonyOS）验收，因此未把 `MATRIX.csv` 的 App 行改为「通过」。

## 1. 闭环路径（新号 → 教育从业者认证 → 接单 → offer 墙 → 资料变更，全程无预置老师数据）

| 步骤 | 角色 | 接口（x-api-id） | 结果 |
|---|---|---|---|
| T1 身份与初始态 | 新号 / 学生 | `API-APP-ME-003` PUT /app/me/identity、`API-APP-TCH-001` GET /app/teacher/overview、`API-APP-TCH-002`、`API-APP-TCH-005`、`API-APP-TCH-008` | 通过（非教育者 / 未认证 40313） |
| T2 基本资料 | 老师 | `API-APP-TCH-003` PUT /app/teacher/profile（三组多选上限 8、邮箱/年限校验） | 通过 |
| T3 实名 / 学历 / 提交 | 老师 | `API-APP-TCH-006` POST …/certifications/real-name（证件号密文+HMAC+掩码）、`API-APP-TCH-007` POST …/education、`API-APP-TCH-004` POST …/profile/submit | 通过（PENDING、attempt_no 1→2） |
| T4 入驻审核 | admin | `API-TEACHER-CERT-LIST`、`API-TEACHER-CERT-GET`、`API-TEACHER-CERT-REVIEW`（驳回 → 重提 → 通过 → 40901） | 通过（同步 userCertStatus、返回 teacherProfileId） |
| T5 offer 墙 | 老师 + admin | `API-APP-TCH-008/009/010` + `API-OFFER-LIST`、`API-OFFER-REVIEW`（驳回 → 重提 → 删除待审 → 通过 → 主页展示 → 不可自删 → 下架） | 通过 |
| T6 资料变更 | 老师 + admin | `API-APP-TCH-003/002` + `API-TEACHER-CHANGE-LIST`、`API-TEACHER-CHANGE-REVIEW`（待审不覆盖旧资料 → 驳回 → 通过生效） | 通过 |
| T7 接单 | 学生 + 新老师 | `API-APP-APPT-002` 提交预约 → `API-APP-TCH-001` 概览 pendingStudentCount → `API-APP-TCH-011/013` 列表/接受 | 通过 |

## 2. 本轮新增接口（17 个 operation）

| 模块 | 路径 | x-api-id | 说明 |
|---|---|---|---|
| 老师端 | `GET /app/teacher/overview` | API-APP-TCH-001 | 认证状态 / 资料是否完善 / 待处理学生数 / 已通过 offer 数 / canUseTeacherFeatures / 驳回原因（仅教育从业者，否则 40313） |
| 老师端 | `GET /app/teacher/profile` | API-APP-TCH-002 | 本人基本资料；有待审变更单时返回待审内容；对外名师主页仍读已生效资料 |
| 老师端 | `PUT /app/teacher/profile` | API-APP-TCH-003 | 多选上限 8（擅长阶段/院校/业务）；未认证直接写草稿；审核中 400；**已认证则生成/更新待审变更单**（不覆盖对外资料） |
| 老师端 | `POST /app/teacher/profile/submit` | API-APP-TCH-004 | 未认证：校验资料完整 + 实名/学历已提交 → status=pending、attempt_no+1；已认证：确认待审变更单已提交；审核中 400 |
| 老师端 | `GET /app/teacher/certifications` | API-APP-TCH-005 | 实名/学历状态（NONE/PENDING/APPROVED/REJECTED）与各自驳回原因 |
| 老师端 | `POST /app/teacher/certifications/real-name` | API-APP-TCH-006 | OCR 确认 + 活体结果（nullable 原样落 `live_result_json`）；证件号 AES-GCM 密文 + HMAC + 掩码；图片/有效期落 `id_files_json`；已认证/审核中 400 |
| 老师端 | `POST /app/teacher/certifications/education` | API-APP-TCH-007 | 证书原件文件、证书编号、发证时间（不得晚于今天）；`certificateType` 无物理列不落库（契约 nullable） |
| 老师端 | `GET /app/teacher/offers` | API-APP-TCH-008 | 仅已认证老师（40313）；本人全部状态 offer，游标分页 + total |
| 老师端 | `POST /app/teacher/offers` | API-APP-TCH-009 | 院校/数量 1-9999/年份 2000-次年/截图必填、院校 ID 存在校验；送审 status=pending |
| 老师端 | `DELETE /app/teacher/offers/{offerId}` | API-APP-TCH-010 | 仅本人条目（越权 404）；已通过条目不可自删（400，需平台下架） |
| 管理端 | `GET /shlx/certifications/teachers` | API-TEACHER-CERT-LIST | cert:teacher:view；status/realnameStatus/educationStatus/userId/keyword/时间过滤 + 分页 |
| 管理端 | `GET /shlx/certifications/teachers/{id}` | API-TEACHER-CERT-GET | 列表项 + TeacherProfileSnapshot + id 影像/有效期/活体结果；未带 X-Sensitive-Token 只回掩码（realName/idNo/profile.email=null） |
| 管理端 | `POST /shlx/certifications/teachers/{id}/review` | API-TEACHER-CERT-REVIEW | cert:teacher:review；approve：认证 approved + 实名/学历 approved + 名师主页 certified_at/booking_enabled=1 + 同步 app_user.cert_status；reject：rejectCode+rejectReason 必填、pending 的实名/学历置 rejected；重复审核 40901 |
| 管理端 | `GET /shlx/certifications/teacher-changes` | API-TEACHER-CHANGE-LIST | cert:change:view；status/teacherId/keyword/时间过滤；返回 changedFields/beforeJson/afterJson |
| 管理端 | `POST /shlx/certifications/teacher-changes/{id}/review` | API-TEACHER-CHANGE-REVIEW | cert:change:review；通过应用 after_json 到 `slx_teacher_profile`（保留 expert_countries/tag_codes）；驳回保留旧资料；重复审核 40901 |
| 管理端 | `GET /shlx/offers` | API-OFFER-LIST | cert:offer:view；status/teacherId/universityId/admissionYear/keyword/时间过滤 + 分页 |
| 管理端 | `POST /shlx/offers/{id}/review` | API-OFFER-REVIEW | cert:offer:review；approve/reject（仅 pending，否则 40901）、remove（仅 approved，否则 40902）；reject/remove 需 rejectReason；写站内信 |

业务事件写站内信（`slx_message_record`，SYSTEM）：TEACHER_CERT_SUBMITTED / TEACHER_CERT_REJECTED / TEACHER_CERT_APPROVED、OFFER_REJECTED / OFFER_APPROVED / OFFER_REMOVED、TEACHER_PROFILE_CHANGE_REJECTED / TEACHER_PROFILE_CHANGE_APPROVED。

## 3. 覆盖的 SC / 接口层结论（MATRIX 不改）

| TC | SC | 接口层已验证要点 | MATRIX 仍为 |
|---|---|---|---|
| TC-003 | SC-003 | 教师入驻审核列表/详情/通过；通过后开放名师主页并同步 `app_user.cert_status` | 未执行（缺审核页 UI、X-Sensitive-Token、幂等头） |
| TC-004 | SC-004 | 教师入驻驳回（rejectCode+rejectReason 必填）→ App 展示原因并可重提（attempt_no 递增） | 未执行（缺审核页 UI、三端 UI） |
| TC-006 | SC-006 | 资料变更待审期间对外展示旧资料；通过后应用 after_json；驳回保留旧资料 | 未执行（缺变更审核页 UI） |
| TC-007 | SC-007 | offer 墙提交/驳回/重提/通过/上主页/下架隐藏 + 全流程通知 | 未执行（缺审核页 UI、证明影像签 URL） |
| TC-182 | SC-168 | 未认证态引导数据（overview NONE / canUseTeacherFeatures=false）、基本资料→实名→学历→提交→审核中→通过/驳回重提 | 未执行（三端 UI 未建、活体 SDK 未接入） |
| TC-183 | SC-169 | 基本资料 9 项字段、三处多选上限 8、主页展示擅长阶段/业务 | 未执行（三端 UI 未建） |
| TC-184 | SC-170 | 实名（OCR 确认+活体结果）与学历（证书/编号/发证时间）提交、驳回原因可见可重提 | 未执行（OCR/活体真实供应商未接入、三端 UI 未建） |
| TC-185 | SC-171 | 老师版首页/我的页所需数据由 overview/profile/认证中心支撑（未认证引导） | 未执行（圈子流、老师版首页/我的页 UI 未建） |
| TC-186 | SC-172 | 老师主页与公开名师主页同源；编辑资料需审核、旧资料对外保持 | 未执行（动态发布、三端 UI 未建） |
| TC-187 | SC-173 | offer 墙上传、状态可见、驳回原因、重提、通过后主页展示、下架隐藏 | 未执行（三端 UI 未建、截图文件上传链路未接） |
| TC-188 | SC-174 | 认证老师可被预约；我的学生待处理数、接受预约与状态同步 | 未执行（三端 UI 未建） |

> 结论：接口层已能支撑「注册 → 选教育从业者 → 资料 → 实名/学历 → 提交审核 → 管理端审核 → 接单 / offer 墙 / 资料变更审核」的老师侧完整业务闭环；**不更改 MATRIX 任何行**（仍 通过 3 / 未执行 191）。

## 4. 自验过程中发现并修复的问题

| # | 问题 | 修复 | 复验 |
|---|---|---|---|
| 1 | 新增 `AppTeacherService` 漏 `import java.util.Map`、`ShlxTeacherCertService.reviewChange` 把 `parseMapAny` 返回值（Object）赋给 Map → 编译失败 | 补 import、改用返回 `Map<String,Object>` 的 `parseMap` | 重新 `mvn package` 成功 |
| 2 | 验证脚本对管理端 offer 列表的 `keyword=悉尼大学` 未做 URL 编码，urllib 报 `UnicodeEncodeError` | 脚本内用 `urllib.parse.quote` 编码查询参数 | 复跑通过 |
| 3 | 验证脚本期望「教师认证通过后老师站内信共 5 条」，实际为 4 条（提交、驳回、重提、通过各 1 条，脚本多算一次） | 修正期望为 4 条 | 复跑 `[52]` 通过 |
| 4 | 复核 SQL 用 `LIKE '%313130313031%'` 与 DBA 参数化占位冲突 | 改用 `LOCATE(...)=0` 判断密文不含明文 | 复核一致（plain_pos=0） |

> 以上均为脚本/自查问题，本轮未发现产品逻辑缺陷；产品行为与 API-002 / API-001-FIELDS-002 契约一致。

## 5. 未覆盖 / 待办（不夸大）

- 第三方活体检测 SDK 未接入：`livenessResult` 为客户端上报值原样落 `live_result_json`（`source=client_reported`），`verified` 仅表示是否提供；老师端身份证 OCR 仍复用学生端 50301 口径（本切片 TCH-006 未含独立 OCR 预填端点）。
- `slx_teacher_certification` 无 `education_cert_type` 物理列（`certificateType` 契约 nullable，当前不落库）；`school` / `degree` 无提交入口（契约 TCH-007 未含）。
- 管理端 `X-Sensitive-Token` 明文查看（完整姓名/证件号/影像 URL）、敏感访问日志、写接口 `X-Idempotency-Key` 强制校验未实现（沿用 `@RepeatSubmit`）。
- offer 截图/证件/学历证书为文件 ID 引用，文件上传与「带水印签名 URL」未接入；`imageUrl` / `proofFileUrl` 返回 null。
- 老师版首页圈子内容流、发布动态、AI 小闪、邀请好友、关于我们、关注/搜索等（API-002 其余端点）与三端原生 UI 工程未建。
- 测试数据为本地联调数据（王老师、学生林同学等均为示例）。