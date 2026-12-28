---
project_id: shanliuxue
doc_id: EVD-004
doc_type: EVD
spec_version: 1.0.0
status: 已记录
owner: 验证执行
updated_at: 2026-12-25
changelog:
  - 1.0.0 | 2026-12-25 | 首次登记 App 业务闭环 S1–S5 接口层验证证据（ruoyi-shlx-app /app/**）
evd_id: EVD-004
tc_id: TC-104 / TC-112 / TC-114 / TC-127 / TC-128 / TC-129 / TC-130 / TC-131 / TC-138 / TC-139 / TC-140 / TC-149 / TC-157 / TC-171 / TC-188（接口层，非三端 UI 验收）
sc_id: SC-090 / SC-098 / SC-100 / SC-113 / SC-114 / SC-115 / SC-116 / SC-117 / SC-124 / SC-125 / SC-126 / SC-135 / SC-157 / SC-174
req_id: REQ-APP-001 / 009 / 011 / 024 / 025 / 026 / 027 / 028 / 035 / 036 / 037 / 046 / 068 / 085
commit: 42b2b97fe8b04fa5527dafd9e9c3852ecfa51ecf + 2026-12-25 工作区未提交改动
environment: local macOS 27.2.1 arm64; OpenJDK 21.0.11; MySQL 8 shanliuxue_admin (租户 000000); Redis 127.0.0.1:6379; API base http://127.0.0.1:8085
executed_at: 2026-12-25T23:49:25+08:00
executor: lead (AI)
steps: |
  1. 执行种子 SQL：shanliuxue-admin/backend/script/sql/shlx_app_seed.sql（协议 2 / 开关 4 / 录取率规则 v1.0.0 / 院校 4 + 排名 8 + 招生面板 5 + 专业 5 / 老师 2 + 认证 2 + offer 墙 3 / 已实名学生 1）
  2. 构建：cd shanliuxue-admin/backend && mvn -q -DskipTests -pl ruoyi-admin -am package
  3. 启动：java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8085
  4. 运行：python3 docs/99-assets/evidence/EVD-004-app-loop-verify.py http://127.0.0.1:8085（脚本全文随附）
  5. 复核数据库：slx_appointment / slx_appointment_log / slx_app_consent / slx_rate_test_record / 预约 SLA 快照
expected: |
  游客 bootstrap 返回开关与协议；未同意协议登录被拒；新手机号自动建号且未实名不能预约；已实名学生登录后可按关键词/国家筛选并分页浏览院校、查看院校详情（三源排名位置/招生面板/专业数）、浏览名师列表与主页（offer 墙）、查看录取率测试表单并提交（B4+L6→CORE，暂无语言→L1，输出免责声明且不出现“成功率”）、读取本人报告；预约表单 13 字段与上限校验生效；已实名学生提交预约成功（PENDING）并可取消；老师端按状态筛选、查看详情、接受/拒绝/完成，学生侧状态同步；他人报告不可见；refresh 轮换、旧 refresh 失效、退出后 access 失效；SLA 快照 24h 且日志落库。
actual: |
  61 条断言全部 PASS（exit=0）。关键结果：游客 bootstrap loggedIn=false、4 开关、2 协议；未同意协议登录 40023；新用户 isNewUser=true、identity=null、预约 40311；学生登录 identity=UNDERGRADUATE / studentCertStatus=APPROVED；院校列表 total=4 分页 hasMore/nextCursor 正确、关键词与 country 筛选命中正确、详情 viewCount 累加、rankingEntries=2、admission=BACHELOR+MASTER、programCount=2；名师 total=2、country=US 命中周岚、主页 years=11、offers=2；录取率表单 3 阶段、硕士学术=undergraduateAvg/gpa、本科=gaokao/highSchoolAvg；均分85+IELTS6.5→B4/L6/CORE；高考75+暂无语言→B3/L1/SPRINT 且建议含语言提示；报告 disclaimer=“仅供初步评估，不构成录取承诺”、recommendedTeachers=2、全文无“成功率”；预约表单 13 字段（targetCountries max6、targetUniversityIds max3）；targetCountries 7 个被拒 400、预约自己 400、不存在老师 404、游客 401；提交预约 PENDING（id=23）字段完整回读；响应前取消→CANCELLED；老师（陈立）待处理列表含该预约、详情 contactAvailable=false；其他老师查看 404；接受→ACCEPTED 且 respondedAt 非空；接受后学生取消 40901；学生侧同步 ACCEPTED；contactAvailable=true 且返回 phoneMasked=138****0002；完成→COMPLETED 且两端按 COMPLETED 筛选均命中；拒绝未填原因 400、拒绝→REJECTED 且原因写入、学生侧同步、REJECTED 不能完成 40903；学生访问老师端 40313；refresh 轮换成功、旧 refresh 401、退出 200 且旧 access 401；他人报告 403。
  DB 核查：slx_appointment cancelled 3 / completed 3 / rejected 3；slx_appointment_log accept 3 / cancel 3 / complete 3 / reject 3 / submit 9；slx_app_consent 12 行全部 AGREED；slx_rate_test_record 6 行（core 3 / sprint 3）；最近 App 预约 response_sla_hours=24 且 response_due_at - submitted_at = 1440 分钟；最新预约日志链 submit(student)→reject(teacher)。
result: 通过（接口层；不作为三端原生 UI 验收结论，MATRIX 对应行仍为「未执行」）
artifacts:
  - docs/99-assets/evidence/EVD-004-TC-app-loop-verification.log
  - docs/99-assets/evidence/EVD-004-app-loop-verify.py
  - shanliuxue-admin/backend/script/sql/shlx_app_seed.sql
---

# EVD-004 — App 业务闭环 S1–S5 接口层验证（ruoyi-shlx-app）

- 被测模块：`shanliuxue-admin/backend/ruoyi-modules/ruoyi-shlx-app`（B2，`/api/app/**` 经网关前缀后为 `/app/**`）
- 执行记录：[EVD-004-TC-app-loop-verification.log](./EVD-004-TC-app-loop-verification.log) ｜ 可重放脚本：[EVD-004-app-loop-verify.py](./EVD-004-app-loop-verify.py)
- 当前结论：**接口层业务闭环 61 条断言全部通过**；这是 AI 自研自验的阶段证据，不等同于 `TC-003` 2.0.0 的三端原生（iOS / Android / HarmonyOS）验收，因此未把 `MATRIX.csv` 的 App 行改为「通过」。

## 1. 闭环路径

| 步骤 | 角色 | 接口（x-api-id） | 结果 |
|---|---|---|---|
| S1 登录/协议 | 游客→学生/老师 | `API-APP-CONFIG-001` bootstrap、`API-APP-AUTH-001` sms-codes、`API-APP-AUTH-002` sms-login、`API-APP-AUTH-006` token/refresh、`API-APP-AUTH-007` logout | 通过 |
| S2 院校库 | 学生 | `API-APP-UNIV-001` 列表/搜索/筛选/分页、`API-APP-UNIV-002` 详情 | 通过 |
| S3 名师 | 学生 | `API-APP-TEACHER-001` 列表/筛选、`API-APP-TEACHER-002` 主页（offer 墙） | 通过 |
| S4 录取率测试 | 学生 | `API-APP-RATE-002` form-config、`API-APP-RATE-003` 提交、`API-APP-RATE-004` 报告详情 | 通过 |
| S5 名师预约 → 老师端 | 学生、老师 | `API-APP-APPT-001..005`、`API-APP-TCH-011..015` | 通过 |

## 2. 覆盖的 SC / 接口层结论（MATRIX 不改）

| TC | SC | 接口层已验证要点 | MATRIX 仍为 |
|---|---|---|---|
| TC-104 | SC-090 | 手机号验证码登录、未注册自动建号、60s/300s 参数 | 未执行（缺一键登录/密码登录、三端 UI、年龄门禁） |
| TC-112 | SC-098 | 列表字段、关键词、国家筛选、游标分页 | 未执行（三端 UI 未建） |
| TC-114 | SC-100 | 别名/浏览量/世界+区域排名来源与年份/招生面板/专业数 | 未执行（缺三源齐全 USNEWS/TIMES、头图/媒体、三端 UI） |
| TC-127 | SC-113 | 名师列表字段、国家筛选 | 未执行（阶段/业务筛选参数未透传、三端 UI 未建） |
| TC-128 | SC-114 | 认证标识、年限、擅长阶段、offer 墙、关注状态 | 未执行（关注写入、动态、近 7 日预约提示未实现） |
| TC-129 | SC-115 | 13 个字段、目标国家 ≤6、意向院校 ≤3 校验 | 未执行（前端未填项定位属 UI 层） |
| TC-130 | SC-116 | 提交成功 PENDING、响应前可取消、24h SLA 快照 | 未执行（老师站内通知未实现） |
| TC-131 | SC-117 | 游客 401、未实名 40311、已实名可提交 | 未执行（实名认证流程页与引导未建） |
| TC-138 | SC-124 | 固定四字段、本科/硕博动态学术字段、TOEFL/IELTS/暂无 | 未执行（后台可配化未做、三端 UI 未建） |
| TC-139 | SC-125 | B1–B5 / L1–L10、暂无按 L1 提示、冲刺/核心/保底、不出成功率 | 未执行（院校录取率区间未参与计算、三端 UI 未建） |
| TC-140 | SC-126 | 评估意见、建议、名师推荐、固定免责声明 | 未执行（三端 UI 未建） |
| TC-149 | SC-135 | bootstrap 返回 4 个功能开关 + 协议 + 未登录态 | 未执行（老师/学生一致性属端层） |
| TC-157 | SC-143 | 我的咨询记录列表/状态筛选 | 未执行（三端 UI 未建） |
| TC-171 | SC-157 | 咨询记录详情、取消规则（响应前/后） | 未执行（三端 UI 未建） |
| TC-188 | SC-174 | 我的学生按状态筛选、详情表单、接受/拒绝/完成、联系入口权限、状态同步、日志 | 未执行（24h 提示 UI 未建、三端 UI 未建） |

> 结论：接口层已能支撑上述场景的主链路；**不更改 MATRIX 任何行**，App 85 条仍显示「未执行」，等待三端原生工程与 UI 自动化执行后按 TC-003 2.0.0 口径登记。

## 3. 自验过程中发现并修复的问题

| # | 问题 | 修复 | 复验 |
|---|---|---|---|
| 1 | 新模块 `ruoyi-shlx-app` 在 `ruoyi-admin` 依赖缺版本、根 pom 未登记 dependencyManagement | 根 `pom.xml` 增加 `ruoyi-shlx-app` 的 `${revision}` 版本管理 | `mvn -pl ruoyi-admin -am package` EXIT=0 |
| 2 | 代码用 `status='active'` 表示 App 用户正常态，与 ENUM-001 `user.status = normal / muted / banned` 不一致 | 统一改为 `normal`（登录建号、名师/推荐/老师查询） | 复验登录、名师列表、老师端均通过 |
| 3 | App 退出登录 500：`StpLogic.logoutByTokenValue` 触发全局 logout 事件，管理端 `UserActionListener` 按 `loginType=login` 解析 App JWT 抛 `SaJwtException` | App 令牌逻辑改为 `StpLogicJwtForSimple("app")`（与管理端一致的 JWT 形态、独立 loginType），退出改为直接清理 App 侧 token/session 键 | 退出 200，旧 access 立即 401 |

## 4. 未覆盖 / 待办（不夸大）

- 一键登录、密码登录、找回密码、首次登录身份选择与路由（TC-104/106/107）未实现。
- 实名认证提交/审核流程页（TC-131 的前置流程）、老师认证与资料编辑（TC-182..187）、消息通知与站内信（TC-130 的“向老师发消息/站内通知”）。
- 录取率测试按院校录取率区间加权（当前仅按规则版本档位）、后台规则配置页、分享脱敏（TC-141）。
- 其余 App 85 条 TC 对应的业务模块（首页、搜索、案例、排名榜、专业库、社区、商城、积分、汇款、讲座、服务方案等）未开发；管理端 194 行其余 191 条未执行。
- 测试数据为本地种子示例数据（院校/排名/招生/老师/offer 均为示例，不代表真实口径）。