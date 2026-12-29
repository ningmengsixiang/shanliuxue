---
project_id: shanliuxue
doc_id: READINESS-003
doc_type: READINESS
spec_version: 0.27.0
status: 草稿
owner: 文档治理
updated_at: 2026-12-29
changelog:
  - 0.27.0 | 2026-12-30 | 后记 §31：用户反馈首页小兔与框体比例、首页按钮显示不全 → 按设计稿 750×3456 实测换算，修 H5/Android hero 几何（174/-20、GIF 182×104 左-17顶50，洞口完整）与 H5 深卡对齐、排名牌居中、案例徽标；Android 双卡底图 2dp、5 宫格 weight、排名牌 48dp/USN；Pixel 4 真机与 H5 390×844 复核，EVD-026；MATRIX 仍 3/191
  - 0.26.0 | 2026-12-29 | 后记 §30：真机反馈首页小兔不是动态 GIF → 定位 Android ImageView.setImageResource 仅静帧（14 帧哈希全同），改 ImageDecoder+AnimatedImageDrawable 无限循环；Pixel 4 重装后 10 帧采集 10 个不同状态（兔头探头/缩回、黑洞帧），EVD-025-10/11；城市弹窗去开发口吻；MATRIX 仍 3/191
  - 0.25.0 | 2026-12-29 | 后记 §29：Pixel 4 真机复验首页/AI 小兔/圈子四流/全屏发布/帖子详情（EVD-025，9 张截图）；真机发现并修复 5 项缺陷（Tab 滚动错位、封面跨 Tab 不一致并改为真实 fileId 封面+远程加载、发布页独立路由、开发口吻文案、发现按最新排序）；UI 发布闭环实测后清理；MATRIX 仍 3/191
  - 0.24.0 | 2026-12-29 | 后记 §28：首页小闪打字机/光标与双卡图标整改、四端小兔形象、Android 圈子四流接真实后端 + 全屏发布（图文/话题/地点/草稿箱）+ 同城 city_code 推导与种子数据；EVD-025 记录构建与接口层自验；Pixel 4 当前 ADB 断开、AVD 磁盘余量不足，真机 UI 复验待补；MATRIX 仍 3/191
  - 0.23.0 | 2026-12-29 | 后记 §27：用户否决旧版 Android 界面后按 H5/设计稿全量重做，Pixel 4 真机逐页验收通过（EVD-024，24 组截图，含学生 5 Tab/老师 4 Tab/14 类二级页/写交互复验）；修复帖子正文 body/评论计数/订单状态中文；已知限制：名师立即咨询演示提示、token 不续期、社区发帖未实际提交；iOS/HarmonyOS 未复测，MATRIX 仍 3/191
  - 0.22.0 | 2026-12-29 | 后记 §26：Android 真机（Pixel 4）安装启动成功并完成学生核心页面 UI 穿测（登录/首页/探索/院校详情/圈子/消息/我的，EVD-023）；登录页服务地址可编辑（默认局域网 172.16.30.94:8086）；无网络手机经 adb reverse 联调；iOS/HarmonyOS 运行态仍未测，MATRIX 仍 3/191
  - 0.21.0 | 2026-12-29 | 后记 §25：三端原生工程（iOS Swift+UIKit / Android Kotlin+Compose / HarmonyOS ArkTS+ArkUI Stage）创建完成；iOS/Android 构建成功、HarmonyOS 静态校验通过（无 DevEco 未编译）；学生/老师 /app/** 角色穿测 29/29 PASS，管理端 30 Tab E2E FAILS=0；EVD-022；运行态 UI 穿测待环境，MATRIX 仍 3/191
  - 0.20.0 | 2026-12-29 | 后记 §24：上线阻塞项 1/2 完成——H5 49 路由接真实 `/app/**`（EVD-020 9/9 真实 E2E + 106 项 Mock 回归 PASS）；管理端 Vben 6 个 `/shlx/**` 业务页真实联调（6/6 浏览器 E2E PASS，vue-tsc/build PASS，修复 zod4 登录表单崩溃）；MATRIX 仍 3/191，不宣称整体验收通过
  - 0.1.0 | 2026-12-20 | 用户要求开发前全量补齐：重评当前状态；取代 READINESS-002 旧快照作为入口；仍不可恢复开发
  - 0.1.1 | 2026-12-22 | 后记：I1-03/I1-04 切片落地；新增 TC-087/EVD-002、TC-046/EVD-003 通过（3/194）
  - 0.1.2 | 2026-12-23 | 后记：I1-04 前端后台账号页（PR #40）与 I1-05 操作日志（PR #41）提交待评审；HTTP 验收 57 项通过；TC-044 前置属 I2 仍保持未执行（未新增 EVD/MATRIX 未改）
  - 0.2.0 | 2026-12-23 | 用户拍板 20 条建议 + 移动端三端全部原生：基线升版（App 技术基线 2.0.0、API-001 1.2.0、DATA-001 1.2.0、RBAC 1.2.0/PERMISSION-MAP 0.2.0、PRD 1.1.0、BDD/TC 2.0.0、CONST 1.0.1）；I1-04/I1-05 实现与文档 PR 按授权合并；恢复开发（I1 收尾 + 三端原生实现）；自主验收仍未就绪
  - 0.3.0 | 2026-12-25 | 后记 §7：新增 BRD-001（1.0.0）；B2 `ruoyi-shlx-app` 建模块并完成首个业务闭环 S1–S5（19 个 `/app/**` 接口 + 种子 SQL）；EVD-004 接口层 61 条断言 PASS；新增 SELF-VERIFY-001；MATRIX 仍 通过 3 / 未执行 191（不做三端验收声明）
  - 0.4.0 | 2026-12-27 | 后记 §8：第二切片 S6–S10——App 我的/身份/实名认证/消息 12 个端点 + 管理端学生实名审核 3 个端点；EVD-005 全链路 65 条断言 PASS + DB 复核；SELF-VERIFY-001 升 0.2.0；MATRIX 仍 通过 3 / 未执行 191
  - 0.5.0 | 2026-12-27 | 后记 §9：第三切片老师端——App 老师端 TCH-001..010（10 个端点）+ 管理端教师入驻/资料变更/offer 墙审核 7 个端点；EVD-006 全链路 99 条断言 PASS + DB 复核；SELF-VERIFY-001 升 0.3.0；MATRIX 仍 通过 3 / 未执行 191
  - 0.6.0 | 2026-12-27 | 后记 §10：第四切片学生侧——App 选校/收藏/关注/搜索/首页 14 个端点 + 种子 S11–S14；EVD-007 全链路 107 条断言 PASS + DB 复核；修复 savedAt 精度与名师 followerCount 口径 2 处缺陷；SELF-VERIFY-001 升 0.4.0；MATRIX 仍 通过 3 / 未执行 191
  - 0.7.0 | 2026-12-27 | 后记 §11：第五切片管理端内容运营后台——服务方案 / 科研讲座 / 话题 / 搜索热词 19 个 op；EVD-008 全链路 125 条断言 PASS + DB 复核；SELF-VERIFY-001 升 0.5.0；MATRIX 仍 通过 3 / 未执行 191
  - 0.8.0 | 2026-12-27 | 后记 §12：第六切片文件上传闭环——本地签名存储 ShlxFileStorage + App FILE-001/002 + 管理端 FILE-UPLOAD-TOKEN / FILE-PREVIEW + AppFileUrlResolver 业务 URL 接入；EVD-009 全链路 63 条断言 PASS + DB 复核；SELF-VERIFY-001 升 0.6.0；MATRIX 仍 通过 3 / 未执行 191
  - 0.9.0 | 2026-12-28 | 后记 §13：第七切片 App 内容消费闭环——服务方案 PLAN-001/002、科研讲座 LECTURE-001..003、全球案例 CASE-001..003、招生项目 PROGRAM-001..003 共 11 个 op + 种子机构/招生项目；EVD-010 全链路 108 条断言 PASS + DB 复核；SELF-VERIFY-001 升 0.7.0；MATRIX 仍 通过 3 / 未执行 191
  - 0.10.0 | 2026-12-28 | 后记 §14：第八切片 App 账户/协议/积分/设备补齐 S8——AUTH-003/004/005/008、LEGAL-001/002/003、ABOUT-001、INVITE-001、ME-006/010/012/013、POINTS-001..004、MSG-005/006 共 19 个 op + PBKDF2 密码哈希 + 积分规则/about 种子；EVD-011 全链路 107 条断言 PASS + DB 复核；SELF-VERIFY-001 升 0.8.0；DEV-BACKLOG-001 升 1.1.0（App 90/155、未实现 65）；MATRIX 仍 通过 3 / 未执行 191
  - 0.11.0 | 2026-12-28 | 后记 §15：第九切片 App 院校/排名/专业/学分转化/测试 S9——UNIV-003..008、RANK-001/002、MAJOR-001/002、CT-001/002、LEAD-001、RATE-001/005、OTHER-001..004 共 19 个 op + S9 种子 + slx_post.university_id / slx_lead.source 列宽补充；EVD-012 全链路 111 条断言 PASS + DB 复核；SELF-VERIFY-001 升 0.9.0；DEV-BACKLOG-001 升 1.2.0（App 109/155、未实现 46）；MATRIX 仍 通过 3 / 未执行 191
  - 0.12.0 | 2026-12-28 | 后记 §16：App 社区 S10（COMM-001..013 共 13 个 op）实现并通过接口层自验（EVD-013，81 条断言 PASS，DB 基线一致）；修复 topic_ids 两种 JSON 写法匹配缺陷；App 已实现 122/155（未实现 33：S11–S14）；管理端仍 47/283；MATRIX 仍 通过 3 / 未执行 191
  - 0.13.0 | 2026-12-28 | 后记 §17：App 汇款 S11（REMIT-001..004 共 4 个 op）实现并通过接口层自验（EVD-014，50 条断言 PASS，DB 基线一致）；修复 cursor 缺省 400 缺陷；App 已实现 126/155（未实现 29：S12–S14）；管理端仍 47/283；MATRIX 仍 通过 3 / 未执行 191
  - 0.14.0 | 2026-12-28 | 后记 §18：App 商城交易 S12（17 个 op）实现并通过接口层自验（EVD-015，102 条断言 PASS，DB 基线一致）；新增 3 张 App 表与商品/券种子；修复 POINTS+券校验；App 已实现 143/155（未实现 12：S13–S14）；管理端仍 47/283；MATRIX 仍 通过 3 / 未执行 191
  - 0.15.0 | 2026-12-28 | 后记 §19：第十三/十四切片——App AI 小闪 S13 6 op + 翻译 S14 6 op 实现并通过接口层自验（EVD-016，92 条断言 PASS）；App 契约 155/155 全部实现；管理端 47/283（未实现 236）不变；MATRIX 仍 通过 3 / 未执行 191；不宣称验收通过
  - 0.19.0 | 2026-12-29 | 后记 §23：角色穿测质检（QA-REPORT-001）16 套 EVD 回归全绿；修复 App 重复登录 500 与实名时间戳 2 个产品缺陷；上线阻塞：H5/管理端前端/三端原生/第三方适配器未接
  - 0.18.0 | 2026-12-29 | 后记 §22：管理端剩余 199 op 全量实现并通过接口层自验（EVD-019，202 条断言 PASS）；管理端 283/283 op 均有接口层实现；App 155/155；H5 仍 mock、管理端前端业务页未接、三端原生未建；MATRIX 仍 通过 3 / 未执行 191，不宣称验收通过
---

# 开发前就绪度重评 READINESS-003（当前入口）

> READINESS-002 是 2026-12-17 的历史快照，其分数与计数不再作为当前结论。**当前入口以本文件和 [PRE-DEV-001](PRE-DEV-001.md) 为准。**

## 0. 2026-12-23 复评（最新，覆盖下文 2026-12-20 结论）

- **用户 2026-12-23 拍板**：20 条建议（A1–A8、B2–B7、C1–C6）全部采纳 + 新决策「移动端三端全部原生（iOS Swift+UIKit / Android Kotlin+Jetpack Compose / HarmonyOS ArkTS+ArkUI Stage）」，撤销 Flutter 假设；授权按 `#36 → #40 → #41` 验证 CI 后合入 main，之后 PR CI 全绿且证据齐可自主合并。
- **执行结果（本轮，均经 CR 登记）**：
  - 门禁 semver 化（CR-008 / PR #42）与前端依赖修复（CR-009 / PR #44，含 domutils patch）已合入 main。
  - I1-04 后台账号（后端 + 前端页）、I1-05 操作日志查询与留痕字段扩展实现合入（CR-010 / PR #36/#40/#41）。
  - 三端原生架构与设计体系 2.0.0（CR-003 / PR #45）、App 验收三端同步（CR-007 / PR #43）、API-001 1.2.0（CR-004 / PR #46）、RBAC 1.2.0 + PERMISSION-MAP-001 0.2.0（CR-005 / PR #47）、DATA-001 1.2.0 + DDL-002 0.2.0 + 8 张 `slx_app_*`（CR-006 / PR #48）进入合并队列。
- **当前基线版本**：SDD-002-app / TDD-002-app / UI-001 / PDD-001 / APP-TECH-README / DATA-002-app / API-002-app **2.0.0**；API-001 **1.2.0**（209 paths / 283 ops）；DATA-001 **1.2.0**（DDL-002 0.2.0：84 NEW_SLX + 8 `slx_app_*`）；PRD-001-app / PRD-002-admin / US-003-app **1.1.0**；BDD-002（21 features）/ TC-003 / TC-004 **2.0.0**；TDD-001 **1.0.1**；PERMISSION-MAP-001 **0.2.0**（131 F 点 / 10 M / 55 C / 381 授权）；CONST-001 **1.0.1**；CLAR-REG-001 **0.2.0**（CLAR-018/019）；SDD-001 **1.1.0**（ADR-013）。
- **判定**：**开发放行（用户已授权）**。文档性前置已闭；**自主验收仍未就绪**——MATRIX 194 行仍 通过 2 / 未执行 192，无三端工程、无 EVD、无 ruoyi-shlx-app（B2）与 A8/A9 实现。
- **仍开放（不阻塞开发，阻塞上线/验收）**：Q-TD-02（TC-045/055 前置口径 CR 待批）；C1 法务（隐私政策、DPO、供应商合同、出境评估）上线前门禁；C2 年龄门禁 REQ 正文是否补改；40101/40102/40301 错误码后端实现；B6 具体版本锁定与 B7 沙箱/真机矩阵；PM-OPEN-05。
- **下一步**：I1 收尾（A8 OTP + X-Sensitive-Token、A9 审计日志前端页、导出申请/审批/水印骨架）+ 移动端整体包总体设计（APP-PACKAGE-MASTER-DESIGN-001，PR #50）+ B2 `ruoyi-shlx-app` 脚手架 + 三端原生工程脚手架；按切片实现并逐条登记 EVD，更新 MATRIX。

---


## 1. 结论

- 用户 2026-12-20 指示：**暂停开发，先把没有的全部补全，再开发**。
- 当前状态：**文档性缺口已补齐到可评审；仍待用户/法务确认，未恢复开发**。PRE-DEV-001 的 10 项交付已产出；RF-01..19 有裁决，1.2.0 延后项在 RF-ADDENDUM-001。
- 已有实现切片（I1-01 系统参数/预约 SLA、I1-02 角色权限种子、I1-03 数据字典、I1-04 后台账号）保留；其余产品开发不再进行。

## 2. 已具备的事实

- 文档覆盖：165 REQ / 174 SC / 194 TC / 194 行 MATRIX，`check_coverage --stage docs` PASS。
- API-001 v1.1.0：282/282 operation 字段增补指针 + FIELD-MAP + x-required-headers（148 写 operation）；API-002 155 op；OpenAPI 门禁 PASS。
- 数据 DDL 文档：DDL-001（已应用 slx_appointment/sys_role）+ DDL-002（剩余 84 NEW_SLX + 6 EXTEND 草案）；全 95 表映射；尚无完整正式迁移。
- 治理：`scripts/ai-gates/run_all.sh` ALL DOC GATES PASS；CI docs-gates success。
- 已通过验收：TC-089 / EVD-001、TC-087 / EVD-002、TC-046 / EVD-003 共 3 条；191 条未执行（必须开发后实测，不属于前置）。
- 新增前置文档：DDL-REVIEW-001、CLAR-CORRIGENDA-001、DESIGN-TOKEN-DECISION-001、PERMISSION-MAP-001、TEST-DATA-001、PIA-001、DESIGN-TRACE-001、RELEASE-READINESS-001、CONTRACT-GAPS-001。

## 3. 尚未关闭（恢复开发前必须处理）

- PRE-01 RF-03 枚举字典、RF-04 敏感头逐 op、RF-06/12/16/17 等 1.2.0 数据增补。
- 需用户/产品确认：角色码（PRD legacy vs I1-02 seed）、数据范围、权限只读冲突、设计缺页、x-extension 等。
- 需法务/DPO 确认：PIA-001 / 未成年人 / 出境 / 保留期。
- 需架构确认：DDL-REVIEW-001 的 R-01..R-13 以及 F-01/F-02 发现（appointment id 类型/列数文档差）。
- App 工程未建、191 TC/EVD、性能实测、正式 DB 迁移等，只能开发阶段后补。

## 4. 判定

文档性前置已补齐；按用户「全部补齐后再开发」标准，仍需用户/必要负责人对 RF/DDL/法务确认项签认后才能恢复开发。

## 5. 后记（2026-12-22）

- 用户 2026-12-22 指示「继续」后按 I1 切片推进：I1-03 数据字典（REQ-ADM-076，PR #32–#35，已合并）、I1-04 后台账号（REQ-ADM-074，`feat/i1-04-admin-user`，PR 待评审）。
- 新增通过验收：TC-087 / EVD-002（数据字典维护与停用）、TC-046 / EVD-003（停用账号后原令牌返回 40101 且 session_version 加一）。
- I1 门禁剩余：BDD-ADM-001/002/044 等基础门禁、权限负向（40301）用例、审计留痕、二次验证 / X-Sensitive-Token、前端后台账号页接入（见 `shanliuxue-admin/reports/validation/I1-04-后台账号接口-WIP.md` §5）。
- 本文件 §1–§4 为 2026-12-20 快照结论，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。

## 6. 后记（2026-12-23）

- 用户 2026-12-23 指示「先用多 Agent 快速开发，开发完之后再做相应的测试，然后提交到 GitHub」后，I1 剩余切片并行推进并提交 PR（均以 `feat/i1-04-admin-user` 为基线，默认只创建 PR、未自动合并）：
  - I1-04 前端后台账号页：`feat/i1-04-admin-user-frontend`（PR #40），`views/system/user` 切到 `/shlx/sys/users`；`pnpm lint` / `pnpm check:type` / `pnpm test:unit`（315 例）通过；未做浏览器 UI 联调。
  - I1-05 操作日志（审计留痕）：`feat/i1-05-audit-log`（PR #41），`sys_oper_log` 扩 12 列 + 2 索引、`LogAspect`/事件采集扩展字段与脱敏快照、只读 `GET /shlx/sys/audit-logs`（`sys:audit:view`）；契约 3 例 + 集成 3 例 + Shlx 回归 32 例通过；HTTP 验收 57 项断言全 PASS（记录见 `shanliuxue-admin/reports/validation/assets/I1-05-操作日志HTTP验收-verify.log`）。
- 本轮未新增 EVD、未改 MATRIX：TC-044 前置「运营通过一个教师入驻审核」依赖 I2 教师入驻审核接口（尚未实现）；以等价写操作（后台账号创建/更新/停用）在 HTTP 层验证「操作人、对象、前后状态、IP、请求 ID、无删除接口」断言，TC-044 仍为「未执行」，待 I2 后按原场景补跑。
- 权限负向（40301）HTTP 实测：内容运营（role 102）调 `/shlx/sys/audit-logs`、`/shlx/sys/users`、`POST /shlx/sys/users` 均返回 40301；运营负责人（role 101）`GET /shlx/sys/audit-logs` 返回 200（`sys:audit:view` 只读授权生效）。
- 权限映射缺口（属 PERMISSION-MAP-001 PM-OPEN-03 待确认，未擅改种子）：系统管理员（role 108）已种 `sys:user:edit`/`sys:audit:view`/`sys:param:edit`，但 `GET /shlx/sys/users`、`GET /shlx/sys/params` 因缺 `sys:user:view` / `sys:param:view` 返回 40301；需产品/架构确认 view 码落点后再补种子。
- I1 门禁剩余（更新）：BDD-ADM-001/002（教师入驻审核、用户列表属 I2 接口）、审计日志前端页与导出、X-Sensitive-Token 二次验证（OTP 发送/校验未实现）、权限 view 码种子与角色授权确认（PM-OPEN-03/07）、登录日志 / 敏感访问日志 / 导出审批 / 审批中心切片。
- 本文件 §1–§5 为历史快照，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。

## 7. 后记（2026-12-25）

- 用户 2026-12-25 要求：补足支撑文档（BRD/PRD/BDD/TDD/SDD）+ AI 自己开发、自己验证、把功能开发完整形成业务闭环。本轮：
  - **文档**：新建 `docs/01-requirements/BRD-001.md`（1.0.0 已冻结，汇总既有基线、不新增 REQ/SC）；PRD-001-app / PRD-002-admin / BDD-001 / BDD-002 / TDD-001 / TDD-002-app / SDD-001 / SDD-002-app 已存在，沿用不改；新建 `docs/04-delivery/SELF-VERIFY-001.md`（0.1.0 草稿）记录 AI 自研自验。
  - **实现**：按 SDD-002 B2 新建 maven 模块 `shanliuxue-admin/backend/ruoyi-modules/ruoyi-shlx-app`（`/app/**` 免管理端鉴权，独立 Sa-Token `StpLogicJwtForSimple("app")`），实现 19 个 `/app/**` 端点：认证（sms-codes / sms-login / token refresh / logout）、bootstrap、院校列表/详情、名师列表/详情、录取率测试（form-config / 提交 / 报告详情）、预约（form-config / 创建 / 列表 / 详情 / 取消）、老师端「我的学生」（列表 / 详情 / 接受 / 拒绝 / 完成）；种子 SQL `shanliuxue-admin/backend/script/sql/shlx_app_seed.sql`。
  - **自验**：本地启动 `ruoyi-admin.jar --server.port=8085`（真实 MySQL `shanliuxue_admin` + Redis），`EVD-004`（`docs/99-assets/evidence/EVD-004-App业务闭环S1-S5.md` + `.log` + 可重放 `.py`）61 条 HTTP 断言全部 PASS，DB 核查预约状态/日志链/协议留痕/SLA 24h 快照一致；自验中修复 3 个问题（根 pom 缺版本管理、App 用户状态对齐 ENUM-001 `normal`、App 退出 500）。
  - **未改 MATRIX**：TC-003/TC-004 为 2.0.0 三端原生验收口径，本轮无任何一端原生工程与 UI 自动化，App 85 条与其余 106 条仍为「未执行」（MATRIX：通过 3 / 未执行 191）；不宣称验收通过/自主验证通过。`scripts/ai-gates/run_all.sh` → ALL DOC GATES PASS。
  - **下一步**：三端原生工程脚手架；App 认证族剩余（身份选择 / 实名提交 / 老师认证）、站内通知；按 `API-002-app.yaml` 155 ops 分批推进剩余模块（详见 SELF-VERIFY-001 §5）。
- 本文件 §1–§6 为历史快照，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。

## 8. 后记（2026-12-27）

- 用户 2026-12-27 回复「继续」后，在 B2 `ruoyi-shlx-app` 按 `API-002-app.yaml` 继续推进「我的 / 身份 / 实名认证 / 消息」切片，并补管理端学生实名审核形成闭环：
  - **App 新增 12 个 `/app/**` 端点**：`PATCH /app/me`（API-APP-ME-002）、`PUT /app/me/identity`（ME-003）、`GET /app/me/summary`（ME-001）、`GET/PATCH /app/me/settings`（ME-004/005）、`GET/POST /app/certifications/student`（CERT-001/002，Idempotency-Key 幂等、证件号密文+HMAC+掩码、attempt_no 递增）、`POST /app/certifications/student/ocr`（CERT-003，未接入 OCR → 50301 明确提示）、`GET /app/messages`、`GET /app/messages/unread-summary`、`POST /app/messages/{messageId}/read`、`POST /app/messages/read-all`（MSG-001..004）；`bootstrap`/`UserSummary` 接真实未读数、邮箱掩码、关注计数。
  - **业务事件写站内信**（`slx_message_record`）：实名提交/驳回/通过（SYSTEM），预约提交/取消（通知老师）、接受/拒绝/完成（通知学生）（APPOINTMENT）。
  - **管理端 3 个 op**（`ruoyi-system`）：`GET /shlx/certifications/students`（API-STUDENT-CERT-LIST，cert:student:view）、`GET /shlx/certifications/students/{id}`（API-STUDENT-CERT-GET，未带 X-Sensitive-Token 只回掩码）、`POST /shlx/certifications/students/{id}/review`（API-STUDENT-CERT-REVIEW，cert:student:review，同步 `slx_app_user.cert_status` 并写站内信，重复审核 40901）。
  - **自验**：`ruoyi-admin.jar --server.port=8086`（8085 被本机 aiep-focus-admin 占用，未动其他项目进程）+ 真实 MySQL/Redis；admin 走验证码+加密体登录；`EVD-005`（`docs/99-assets/evidence/EVD-005-App实名认证审核与消息闭环S6-S10.md` + `.log` + `.py`）**65 条断言全部 PASS** + DB 复核一致：全新随机手机号 → 选身份 → 提交实名（PENDING）→ admin 驳回 → App 看到 REJECTED 并重提（attempt_no=2）→ admin 通过 → 预约 3 条 → 老师接受/完成、学生取消、老师拒绝 → 站内信 7 条按类型/全部已读 → 未读归零。
  - **未改 MATRIX**：仍 通过 3 / 未执行 191（无三端原生工程与 UI 自动化，不做验收声明）；`MATRIX.csv` 未动。
  - **仍未做**：OCR 真实接入、`id_valid_from/id_valid_until` 物理列（RF-06 待 CR）、X-Sensitive-Token 明文查看/影像签名 URL/敏感访问日志、推送通道与每日上限、老师认证与其余 App 模块、三端原生工程。
  - **文档**：`docs/README.md` 升 2.2.0、`SELF-VERIFY-001` 升 0.2.0（追加 §6）、evidence README 增 EVD-005；`scripts/ai-gates/run_all.sh` 复跑通过（见交付说明）。
- 本文件 §1–§7 为历史快照，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。


## 9. 后记（2026-12-27，第三切片：老师端入驻闭环）

- 用户 2026-12-27 回复「继续」后，在 B2 `ruoyi-shlx-app` 与管理端 `ruoyi-system` 按 `API-002-app.yaml` + `API-001-FIELDS-002` §7.4–7.8 实现「老师端入驻 → 管理端审核 → offer 墙 → 资料变更 → 接单」闭环：
  - **App 新增 10 个 `/app/teacher/**` 端点**（TCH-001..010）：`GET /app/teacher/overview`、`GET/PUT /app/teacher/profile`、`POST /app/teacher/profile/submit`、`GET /app/teacher/certifications`、`POST /app/teacher/certifications/real-name`、`POST /app/teacher/certifications/education`、`GET/POST /app/teacher/offers`、`DELETE /app/teacher/offers/{offerId}`。权限：x-access `teacher`（身份 educator）与 `teacher_verified`（认证 approved），不满足 40313；已认证老师改资料不覆盖 `slx_teacher_profile`，而是生成 pending 的 `slx_teacher_profile_change`（before/after/changed_fields）；审核中禁止改资料/重提/提交审核（400）；证件号 AES-GCM 密文 + HMAC + 掩码；`live_result_json` 原样记录客户端上报的活体结果；已通过 offer 不可自删。
  - **管理端 7 个 op**（`ruoyi-system`）：教师入驻审核 3 个（`GET /shlx/certifications/teachers`、`GET …/{id}`、`POST …/{id}/review`，cert:teacher:view/review；通过 → 名师主页 `booking_enabled=1`、`certified_at` 并同步 `app_user.cert_status`；驳回 → pending 的实名/学历置 rejected；重复审核 40901）；资料变更审核 2 个（`GET /shlx/certifications/teacher-changes`、`POST …/{id}/review`，cert:change:view/review；通过应用 after_json，驳回保留旧资料）；offer 墙审核 2 个（`GET /shlx/offers`、`POST /shlx/offers/{id}/review`，cert:offer:view/review；pending→approve/reject，approved→removed，40901/40902）。详情未带 X-Sensitive-Token 只回掩码（realName/idNo/profile.email=null）。
  - **业务事件写站内信**：TEACHER_CERT_SUBMITTED/REJECTED/APPROVED、OFFER_REJECTED/APPROVED/REMOVED、TEACHER_PROFILE_CHANGE_REJECTED/APPROVED。
  - **自验**：`ruoyi-admin.jar --server.port=8086`（8085 被本机 aiep-focus-admin 占用，未动其他项目进程）+ 真实 MySQL/Redis；随机新号 137****9672 走全新链路（无预置老师数据）：选教育从业者 → 资料 → 实名/学历 → 提交 → admin 驳回 → App 看到原因并重提（同 cert 行 attempt_no=2）→ admin 通过 → 学生预约 → 老师接受；offer 墙驳回/重提/删除待审/通过/不可自删/下架；资料变更驳回/通过生效。`EVD-006`（`docs/99-assets/evidence/EVD-006-App老师入驻审核与offer墙资料变更TCH-001-010.md` + `.log` + `.py`）**99 条断言全部 PASS** + DB 复核一致。
  - **未改 MATRIX**：仍 通过 3 / 未执行 191（无三端原生工程与 UI 自动化，不做验收声明）；`MATRIX.csv` 未动。
  - **仍未做**：第三方活体 SDK、老师端 OCR 预填、`education_cert_type` 物理列、`id_valid_from/id_valid_until` 物理列（RF-06 待 CR）、X-Sensitive-Token 明文查看/影像签名 URL/敏感访问日志、文件上传与签名 URL、老师版首页圈子流与发布动态、App 其余模块（约 114 ops）、三端原生工程。
  - **文档**：`docs/README.md` 升 2.3.0、`SELF-VERIFY-001` 升 0.3.0（追加 §7）、evidence README 增 EVD-006；`scripts/ai-gates/run_all.sh` 复跑通过。
- 本文件 §1–§8 为历史快照，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。

## 10. 后记（2026-12-27，第四切片：学生侧发现与收藏 / 选校 / 关注 / 搜索 / 首页）

- 用户 2026-12-27 回复「继续」后，在 B2 `ruoyi-shlx-app` 按 `API-002-app.yaml` 实现学生侧「发现 → 选校 → 收藏 / 关注 → 我的」闭环（14 个 `/app/**` 端点，累计 55 个）：
  - **我的选校 SCHOOL-001..005**：`GET/POST /app/me/school-list`、`PATCH/DELETE /app/me/school-list/{itemId}`、`GET /app/me/school-list/compare`——上限 20（超限 42215）、档位 SPRINT/CORE/SAFETY、重复添加幂等、两所对比 7 维（世界/地区排名、录取率、总花费、学费、住宿费、生活费，取自 master 招生面板且不计浏览数）、跨用户 404、加入选校不自动收藏。
  - **我的收藏 ME-007/008/009**：`GET /app/me/collections`、`PUT/DELETE /app/me/collections/{kind}/{targetId}`——六类（university/major/case/teacher/post/topic）、收藏/取消幂等、kind 过滤、游标分页 + total。
  - **关注 ME-011/014 + TEACHER-003**：`GET /app/me/follows`、`PUT /app/users/{userId}/follow`、`PUT /app/teachers/{teacherId}/follow`——关注/取关用户与认证名师、粉丝数口径 `target_type in ('USER','teacher')` 与名师主页/搜索一致、关注自己 400、不存在 404、列表不回显手机/邮箱；`/app/me/summary` 反映 followingCount/followerCount。
  - **搜索 SEARCH-001/002**：`GET /app/search/hot`（global/community/mall）、`GET /app/search`（q ≤50 字、scope=all/university/teacher/community/case、LIKE 转义、totals 七域、all 返回院校/名师/帖子数组，帖子带 authorName/topicTags/liked/favorited），游客可搜。
  - **首页 HOME-001**：`GET /app/home`——9 区块 order 1..9、banner 无数据源 visible=false、双卡按身份（高中→院校库+成功案例；大学生/留学生→院校库+学分转化；在职/其他→院校库+学历提升）、金刚区固定 7 入口按身份排序（无已上架服务方案时隐藏 solutions）、unreadCount 与消息汇总一致、已登录以服务端身份为准。
  - **种子 S11–S14**：热门搜索 8、专业 2、成功案例 2、话题 2、帖子 2、科研讲座 1、排名榜单 1 + 名次 4（均示例数据），导入本地库。
  - **自验**：`ruoyi-admin.jar --server.port=8086` + 真实 MySQL/Redis；随机新号 137****5045 → 选 UNDERGRADUATE → 全链路无预置个人数据；`EVD-007`（`docs/99-assets/evidence/EVD-007-App学生选校收藏关注搜索首页S11-S14.md` + `.log` + `.py`）**107 条断言全部 PASS** + DB 复核一致（临时账号互动数据已清理，种子保留）。
  - **自验中修复（2 处产品缺陷）**：① 收藏 `savedAt` 用 `LocalDateTime.now()`（微秒）与 `datetime(3)` 不一致导致重复收藏幂等两次返回不同 → 统一截断毫秒；② `publicUserSummary.followerCount` 只统计 `target_type='USER'` 导致关注列表里名师粉丝数与名师主页/搜索不一致 → 改为 `USER + teacher`。
  - **未改 MATRIX**：仍 通过 3 / 未执行 191（无三端原生工程与 UI 自动化，不做验收声明）；`MATRIX.csv` 未动。
  - **仍未做**：管理端 App 内容运营后台（Banner/热搜/专业/案例/话题/讲座/排名/服务方案）、文件上传与签名 URL（`logoUrl`/`imageUrl`/`coverUrl` 恒 null）、搜索 major/case/program/mall 结果数组与 heat 热值、首页区块配置表、社区内容流与讲座报名、App 其余约 97 个 op、三端原生工程。
  - **文档**：`docs/README.md` 升 2.4.0、`SELF-VERIFY-001` 升 0.4.0（追加 §8）、evidence README 增 EVD-007；`scripts/ai-gates/run_all.sh` 复跑通过。
- 本文件 §1–§9 为历史快照，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。

## 11. 后记（2026-12-27，第五切片：管理端 App 内容运营后台 服务方案 / 科研讲座 / 话题 / 搜索热词）

- 用户 2026-12-27 回复「继续」后，在管理端 `ruoyi-system` 按 `API-001`（`API-001-FIELDS-004`）实现 App 内容运营后台 **19 个 op**（`ShlxContentSupport` 工具类 + 4 Service + 4 Controller）：
  - **服务方案 SERVICE-PLAN-LIST/CREATE/GET/UPDATE/PUBLISH/OFFLINE（6 op，`content:plan:*`）**：`/shlx/service-plans`；新建 draft，price 两位小数字符串且 max≥min（违规 40002），发布写 `slx_content_version`（version_no 递增、旧 is_current=0、snapshot_json+remark），offline 仅 published（否则 40901），expectedUpdatedAt 不匹配 40902；App 首页金刚区「解决方案」入口随已上架方案 6↔7 项切换（solutions 在 lectures 后、ai 前，order=6）。
  - **科研讲座 LECTURE-LIST/CREATE/GET/UPDATE/PUBLISH/OFFLINE（6 op，`content:lecture:*`）**：`/shlx/lectures`；universityId/teacherId 走 `json_contains` 过滤 JSON 数组、publishedFrom/To 时间窗；发布时 published_at 为空补当前时间并写版本；App 首页科研讲座区块按 sort asc, id desc 取 3 条，随发布/下线 1→2→3→2 条。
  - **话题 TOPIC-LIST/CREATE/GET/UPDATE/RECOMMEND（5 op，`ugc:topic:*`）**：`/shlx/topics`；name 唯一重名 40903；`/recommend` action ∈ recommend/unrecommend/top/untop/disable/enable（top→min(sort)-1、untop→max(sort)+1、disable→offline、enable→published）。
  - **搜索热词 HOT-SEARCH-GET/UPDATE（2 op，`content:hot:*`）**：`/shlx/hot-searches`；GET 8 条（global 5/community 2/mall 1）+ updatedAt；PUT 全量覆盖（带 id 更新 / 无 id 新增 / 未出现删除，id 不存在 40401、重复 40001、startAt>endAt 40001、40902），enabled↔库内 published、disabled↔offline 与 App `/app/search/hot` 只读 published + 时间窗口径一致；App 热搜三场景与 `/app/home` 搜索区 hotKeywords 实时同步（停用/已过期/未开始不展示）。
  - **自验**：`ruoyi-admin.jar --server.port=8086`（PID 62661）+ 真实 MySQL/Redis；admin 加密登录；`EVD-008`（`docs/99-assets/evidence/EVD-008-App内容运营后台服务方案讲座话题热词.md` + `.log` + `.py`）**125 条断言全部 PASS** + DB 复核回到基线（服务方案 0 / 讲座 1 / 话题 2 / 热词 8 全 published / content_version 0，无 EVD008 残留）。
  - **已知偏差**：App 读主表 `status='published'` 不读版本快照（已发布对象编辑后即时可见，快照仅审计）；话题无 publish op（enable 不写版本）；未发现产品代码缺陷，自验问题均为脚本/数据问题（40101 口径、全量覆盖恢复原 id、残留清理、@RepeatSubmit 5 秒同参）。
  - **未改 MATRIX**：仍 通过 3 / 未执行 191（无三端原生工程与 UI 自动化，不做验收声明）；`MATRIX.csv` 未动。
  - **仍未做**：FIELDS-003 组（内容数据源/专业/榜单/案例 25 op）、FIELDS-004 剩余 2 op（ugc-hot-spots / rate-hot-universities）、Banner 数据源与 API、文件上传与签名 URL（FILE-001/002）、`slx_service_plan` App 侧列表/详情、帖子加精、社区内容流与讲座报名、App 其余约 97 个 op、三端原生工程。
  - **文档**：`docs/README.md` 升 2.5.0、`SELF-VERIFY-001` 升 0.5.0（追加 §9）、evidence README 增 EVD-008；`scripts/ai-gates/run_all.sh` 复跑通过。
- 本文件 §1–§10 为历史快照，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。


## 12. 后记（2026-12-27，第六切片：文件上传闭环 App FILE-001/002 + 管理端 FILE-UPLOAD-TOKEN / FILE-PREVIEW + 业务 URL 解析）

- 用户 2026-12-27 再次回复「继续」后，按 `API-002-app`（FILE-001/002）与 `API-001`（`API-001-FIELDS-004` §2.13 / §3.42–3.43）实现文件上传闭环；本机 MinIO 未运行，采用「本地磁盘 `data/shlx-files` + HMAC-SHA256 短时签名 URL」承载签名直传/读取，契约 URL 形态与 ticket → PUT → complete READY 状态机不变：
  - **App 文件（FILE-001/002）**：`POST /app/files/upload-url` 按 11 种 purpose 限定类型/大小上限/敏感属性并签发 600s PUT 签名 URL；`PUT /app/files/{id}/content` 验签+Content-Type+大小/校验和核对并写 sha256；`POST /app/files/{id}/complete` 校验归属/已上传/可选 checksum 返回 `{fileId,status:"READY"}`（幂等）；`GET /app/files/{id}/content` 公开直读、私有需 300s GET 签名（否则 40301）；`wm` 参数支持图片实时水印。
  - **管理端文件（FILE-UPLOAD-TOKEN / FILE-PREVIEW）**：`POST /shlx/files/upload-token`（登录即可；白名单类型 70002、超 500MB 70001；返回带 `&sha256=` 的 uploadUrl）；`GET /shlx/files/{id}/preview`（不存在 40401、未上传 40002；私有文件需 `X-Sensitive-Token`（Redis 键 `<租户>:shlx:sensitive_token:<token>` 值=操作人 userId）否则 40103，写 `slx_sensitive_access_log` scene=FILE_PREVIEW；返回带 wm 的 previewUrl/expiresAt/watermarkText/expiresInSeconds=300）；`/shlx/files/*/content` 加入 `security.excludes` 由签名自行鉴权。
  - **业务 URL 接入（AppFileUrlResolver）**：UserSummary.avatarUrl、UniversitySummary.logoUrl、UniversityDetail.heroImageUrl、TeacherSummary.avatarUrl、OfferWallItem.imageUrl（签名 URL）、`/app/home` 推荐案例与科研讲座 coverUrl、公开用户摘要与录取率推荐老师 avatarUrl 均可从 slx_file 解析真实 URL（原为硬编码 null）。
  - **自验**：`ruoyi-admin.jar --server.port=8086` + 真实 MySQL/Redis + 本地磁盘存储；`EVD-009`（`docs/99-assets/evidence/EVD-009-App与管理端文件上传闭环.md` + `.log` + `.py`）**63 条断言全部 PASS** + DB 复核回到基线（slx_file 0、slx_sensitive_access_log 0、业务外键字段恢复 null）。
  - **已知偏差**：本地磁盘 + HMAC 签名替代对象存储（OSS 接入后替换 ShlxFileStorage 实现即可）；`slx_file` 无 status 列（READY = sha256 非空 + 磁盘文件存在）；`X-Sensitive-Token` 仅校验不签发（A8 OTP 未实现，脚本模拟写入，实际键带租户前缀 `000000:`）；App 侧公开文件 URL 统一 `/app/files/{id}/content`；自验中一次清理 SQL 误删 3 条种子 App 用户已按 `shlx_app_seed.sql` 原样恢复。
  - **未改 MATRIX**：仍 通过 3 / 未执行 191（无三端原生工程与 UI 自动化，不做验收声明）；`MATRIX.csv` 未动。
  - **仍未做**：A8 OTP 签发、真实 OSS、视频播放、webp/gif 水印；部分 URL 字段仍 null（品牌 logo、帖子作者头像/封面、预约头像等）；FIELDS-003 组 25 op、FIELDS-004 剩余 2 op、`slx_service_plan` App 侧接口、帖子加精、社区内容流与讲座报名、App 其余约 97 个 op、三端原生工程。
  - **文档**：`docs/README.md` 升 2.6.0、`SELF-VERIFY-001` 升 0.6.0（追加 §10）、evidence README 增 EVD-009；`scripts/ai-gates/run_all.sh` 复跑通过。
- 本文件 §1–§11 为历史快照，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。

## 13. 后记（2026-12-28，第七切片：App 内容消费闭环 服务方案 / 科研讲座 / 全球案例 / 招生项目 11 个 op）

- 用户 2026-12-28 回复「继续开发」后，按 `API-002-app` 契约（`API-APP-PLAN-001/002`、`API-APP-LECTURE-001..003`、`API-APP-CASE-001..003`、`API-APP-PROGRAM-001..003`）与 `API-001-FIELDS-003` §2.15 / `API-001-FIELDS-004` §2.4 口径，实现 App 内容消费闭环，由 EVD-008 管理端运营发布接口驱动可见性：
  - **服务方案**：`GET /app/service-plans`（country/stage upper 筛选、sort asc id desc、`priceRange` 文案 min-max unit / min起 unit / 最高 max unit、分页）与 `GET /app/service-plans/{planId}`（追加 intro/includedServices/audienceDetail）；只读 published，草稿/下线对 App 不可见（404）。
  - **科研讲座**：`GET /app/lectures`、`GET /app/lectures/{lectureId}`（访问 `play_count+1` 并回新 viewCount；relatedUniversities/relatedTeachers 按 JSON 解析且老师仅 approved；recommendations 其他 published 限 3；playbackType=RECORDED、streamUrl 按 video_file_id 解析；登录回显 progressSeconds）、`PUT /app/lectures/{lectureId}/progress`（需登录；400/404 校验；completed 缺省=duration>0&&position>=duration；按 (tenant,user,lecture) upsert 幂等，返回 `{success:true,message:"观播进度已保存"}`）。
  - **全球案例**：`GET /app/cases`（keyword→title；stage/country/majorDirection 按 apply_info_json 键或兼容键 + tag_codes；卡片 gpa/ielts/admissionUniversityName/admissionStage/authorName/authorCertified）、`GET /app/cases/{caseId}`（author=TeacherSummary、applicationIntention/background JSON 对象、liked/followed、relatedCases 限 3）、`PUT /app/cases/{caseId}/like`（需登录；幂等写/删 slx_app_interaction 并同步 like_count greatest(...,0)，返回 `{liked,likeCount}`）。
  - **招生项目**：`GET /app/enrollment-projects`（keyword→项目名/院校中英文名；stage→major_tags 包含或名称/学期文案；country→关联院校 country_code；universityRank=数字或 topN（1..2000，非法 400）→ 世界排名 rank_no<=N EXISTS；分页；tuition=Money）、`GET /app/enrollment-projects/{projectId}`（acceptanceRate=admission_rate_max 小数口径、deadline/term/majorIntro/totalCost/applicationFee、serviceQrAvailable）、`GET /app/enrollment-projects/{projectId}/service-qr`（机构 status 非 disabled 且 service_qr_file_id 可解析优先 → 否则全局 slx_customer_service_config(enabled) → 均无 404「暂未配置客服二维码」）。
  - **种子**：`backend/script/sql/shlx_app_seed.sql` 追加 `slx_institution` 9000000000000002101「闪留学示例服务中心」与 `slx_enrollment_project` 9000000000000002001/2002（墨尔本大学教育学硕士项目 / 悉尼大学信息技术硕士项目），已执行入库。
  - **自验**：`ruoyi-admin.jar --server.port=8086` + 真实 MySQL/Redis；`EVD-010`（`docs/99-assets/evidence/EVD-010-App内容消费闭环服务方案讲座案例招生项目.md` + `.log` + `.py`）**108 条断言全部 PASS**，覆盖管理端建-发-下架→App 可见性/筛选/分页/详情→讲座进度→案例点赞/关注→招生项目筛选/详情/客服二维码回退/直读；结束后清理并复核 DB 基线一致（service_plan 0、lecture 1801 play_count 128、lecture_progress 0、case 1651/1652 JSON NULL 且 like_count 12/8、enrollment_project 2、institution qr NULL、customer_service_config 0、slx_file 0、interaction 0、follow 0、无测试用户残留）。
  - **已知偏差/口径**：`slx_enrollment_project` 无 stage/country/rank 列（stage 用 major_tags+名称/学期近似，country 走关联院校，rank 走世界排名上限）；案例 JSON 键名 applyStage/targetCountries/targetMajor/universityName、gpa/ielts 为本轮约定（兼容 stage/country/admissionUniversityName/admissionStage）；LECTURE-002 每次访问 play_count+1（非真实播放）。
  - **未改 MATRIX**：仍 通过 3 / 未执行 191；三端原生工程未建，不做验收声明。
  - **仍未做**：讲座真实视频流、App 其余未实现 op（FIELDS-003 组 25 op、社区内容流、讲座报名/评论、支付、AI 小闪、翻译、圈子等）、A8 OTP 签发、A9 审计日志前端页、真实 OSS、三端原生工程。
  - **文档**：`docs/README.md` 升 2.7.0、`SELF-VERIFY-001` 升 0.7.0（追加 §11）、evidence README 增 EVD-010；`scripts/ai-gates/run_all.sh` 复跑。
- 本文件 §1–§12 为历史快照，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。

## 14. 后记（2026-12-28，第八切片：App 账户 / 协议 / 积分 / 设备补齐 S8 19 个 op）

- 按 `API-002-app` 契约（AUTH-003/004/005/008、LEGAL-001/002/003、ABOUT-001、INVITE-001、ME-006/010/012/013、POINTS-001..004、MSG-005/006）实现 App 账户与公共支撑闭环：
  - **密码体系**：新增 `AppPasswordHasher`（PBKDF2-HMAC-SHA256 120000 次迭代 + 16 字节盐）；AUTH-003 密码登录（40031 未设密码/40030 账号或密码错误/40310 封禁）、AUTH-005 验证码找回并直接登录（40025 未注册）、AUTH-008 改密（40033/40030/新旧相同 400）；实现级 schema 补充 `slx_app_user.login_password_hash`、`payment_password_hash`（base/full 建表 + seed 幂等 ALTER）。
  - **一键登录**：AUTH-004 采用开发模拟适配器（`mock-<11位手机号>` 或 Redis 一次性键 `shlx:app:oneclick:<token>`，无效 40032）；新手机号自动建号并协议留痕。
  - **协议与配置**：LEGAL-001/002/003 协议列表、正文（404 语义）、同意留痕（40023/40024，幂等）；ABOUT-001 关于我们（`slx_app_config_version` config_type='about' 最新 published + 客服配置兜底）；INVITE-001 邀请配置（未配置/过期/开关 `invite_friend` 关闭不开放，金额两位小数字符串）。
  - **我的**：ME-006 注销申请（confirm 二次确认、7 天冷静期、`slx_user_status_log(DELETION_APPLY)`、pending 幂等，所有登录路径成功自动撤销）；ME-010 他人/本人主页（公开资料 + isFollowing + archived + 动态限 20，他人不回显手机/邮箱、积分 0）；ME-012/013 支付密码设置/修改（6 位数字，先验原密码）与短信找回（手机号须与账号一致，PAY_RESET/RESET/LOGIN 场景）。
  - **积分**：POINTS-001 概览（7 日奖励 +1/+1/+3/+6/+8/+10/+20，状态 CLAIMED/TODAY/PENDING，3 项任务）、POINTS-002 签到（同日防重复，7 日循环，写 `slx_app_checkin` + `slx_points_ledger(sign_in)`）、POINTS-003 每日任务领取（`favorite`/`follow_teacher`/`school_choice` 当日实时进度，写 `slx_user_task_progress(rewarded_at)` + 流水 `task`，防重复）、POINTS-004 流水（id 倒序/type 过滤/游标分页）；规则读 `slx_points_rule`，缺省回退内置默认；种子写 10 行规则 + about 配置 1 行。
  - **设备**：MSG-005 推送设备注册/幂等刷新（IOS/ANDROID）；MSG-006 解绑（归属校验 404，置 INVALID）。
  - **自验**：`ruoyi-admin.jar --server.port=8086` + 真实 MySQL/Redis；`EVD-011`（`docs/99-assets/evidence/EVD-011-App账户协议积分设备闭环.md` + `.log` + `.py`）**107 条断言全部 PASS**，清理后 DB 基线一致（user 18、consent 66、checkin 0、ledger 0、task 0、device 0、status_log 0、config 1、switch 4）。修复 2 处：AUTH-004 Redis 裸数字串反序列化为 Long 的 ClassCastException（改 Object 读取后 String.valueOf）；验证脚本临时 JSON 以 SQL 字面量写入触发 3140（改参数化 json.dumps）。
  - **已知偏差/口径**：一键登录为模拟适配器；首次设登录密码走 AUTH-005；签到第 8 天起按 `((consecutive-1)%7)+1` 循环；注销到期删除/匿名化批处理未实现；每日任务仅 3 项当日实时计数；ABOUT/INVITE 管理端配置接口属管理端 236 未实现 op。
  - **未改 MATRIX**：仍 通过 3 / 未执行 191；三端原生工程未建，不做验收声明。
  - **仍未做**：App 剩余 65 个 op（S9 院校/排名/专业/学分转化/测试 19、S10 社区 13、S11 汇款 4、S12 商城交易 17、S13 AI 小闪 6、S14 翻译 6）、管理端 236 个 op、三端原生工程、A8 OTP 签发、A9 审计日志前端页、真实 OSS/推送/运营商网关。
  - **文档**：`docs/README.md` 升 2.8.0、`SELF-VERIFY-001` 升 0.8.0（追加 §12）、`DEV-BACKLOG-001` 升 1.1.0、evidence README 增 EVD-011；`scripts/ai-gates/run_all.sh` 复跑。
- 本文件 §1–§13 为历史快照，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。

## 15. 后记（2026-12-28，第九切片：App 院校 / 排名 / 专业 / 学分转化 / 测试 S9 19 个 op）

- 按 `API-002-app` 契约（UNIV-003..008、RANK-001/002、MAJOR-001/002、CT-001/002、LEAD-001、RATE-001/005、OTHER-001..004）实现 App 选校决策与测评闭环：
  - **院校/院系/联盟/讨论/名师**：院系列表带专业与本硕博项目数（stage 筛选非法 400）；院系详情项目列表（学费非 USD/CNY 原样透出 `tuitionText`、`tuition=null`）；联盟列表/详情（成员按 sort 且仅 published）；院校讨论按 `slx_post.university_id` 归属（published+approved、latest/最新 或综合排序、游标分页、登录态 liked/favorited）；院校关联名师（approved+normal educator 且擅长院校匹配，分页）。
  - **排名/专业**：榜单列表 keyword/type（中英文映射 category/scope）/year/分页与 `universityCount`；详情 intro 对象 + 仅 published 院校名次按 rank 升序 + 可选 limit/cursor 分页；专业列表 keyword 中英文/category/discipline；详情含定义/分支/课程/就业/岗位（授权来源过滤、平均薪资 USD 两位小数 + 来源年份）。
  - **学分转化/留资**：项目列表国家/专业筛选、服务费排序（null 末位）、ownership PUBLIC/PRIVATE、详情 `serviceQrAvailable`；LEAD-001 需登录+Idempotency-Key，手机号校验+密文/hash/掩码落库，来源校验与院校回填，Redis 24h 幂等重试返回原 leadId。
  - **录取率入口/分享**：RATE-001 游客可读（去重参与人数、热测院校按启用配置 sort、滚动播报仅院校名+档位、免责声明）；RATE-005 学生门禁 40311、仅本人（403/404）、脱敏分享不含姓名/手机号/成绩/等级代码。
  - **其他测试**：学生门禁 40311；开关 `other_test` + published + 题目数>0 + 区间数>0 双门槛；题目不返回分值；提交全量校验、选项分值和、区间匹配、写 `slx_other_test_record` 并返回建议与其他测试推荐；历史仅本人；开关关闭取题/提交 404、历史仍可查。
  - **schema/种子**：`slx_post` 增 `university_id`、`slx_lead.source` 加宽至 VARCHAR(32)（base/full + seed 幂等）；S9 种子逐句执行 63/63 OK（联盟 3/成员 4、院系 5/faculty_major 5、项目 7、专业 4/岗位 4、学分转化 3、热测院校 4、开关 6、其他测试 2/题目 6/区间 6、排名榜 2/名次 6）。
  - **自验**：`ruoyi-admin.jar --server.port=8086` + 真实 MySQL/Redis；`EVD-012`（`docs/99-assets/evidence/EVD-012-App院校排名专业学分转化与测试闭环.md` + `.log` + `.py`）**111 条断言全部 PASS**，清理后 DB 基线一致（user 18、lead 0、rate_record 6、other_record 0、other_test 2、question 6、band 6、post 2、switch 6、other_test_on 1）。修复 1 处产品缺陷：`slx_lead.source VARCHAR(20)` 容不下 `enrollment_project_cs`（21 字符）导致 500，加宽 VARCHAR(32) 后通过；另修复脚本中文查询参数未 URL encode。
  - **已知偏差/口径**：排名种子 1901 统一为 comprehensive/WORLD 并补 1902 区域大学榜；院系学费非 USD/CNY 以 `tuitionText` 呈现；CT 未做 `credit_conversion` 开关门禁；录取率播报为最近 10 条脱敏拼接；其他测试计分按示例选项分值和；非法非数字 id 走全局异常返回 500（非 200）。
  - **未改 MATRIX**：仍 通过 3 / 未执行 191；三端原生工程未建，不做验收声明。
  - **仍未做**：App 剩余 46 个 op（S10 社区 13、S11 汇款 4、S12 商城交易 17、S13 AI 小闪 6、S14 翻译 6）、管理端 236 个 op、三端原生工程、A8 OTP 签发、A9 审计日志前端页、真实 OSS/推送/运营商网关。
  - **文档**：`docs/README.md` 升 2.9.0、`SELF-VERIFY-001` 升 0.9.0（追加 §13）、`DEV-BACKLOG-001` 升 1.2.0、evidence README 增 EVD-012；`scripts/ai-gates/run_all.sh` 复跑。
- 本文件 §1–§14 为历史快照，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。


## 16. 后记（2026-12-28，第十切片：App 社区 帖子流 / 详情 / 发布 / 评论 / 互动 / 城市 / 话题 / 热点 / 举报 / 申诉 13 个 op）

- **范围**：COMM-001 帖子流（discover/follow/city/topic/university）、COMM-002 详情（含评论首屏与下架/申诉状态）、COMM-003 发帖（登录 + Idempotency-Key 必填、Redis 24h 幂等、先发后审）、COMM-004 编辑（仅作者）、COMM-005 评论列表（楼中楼）、COMM-006 发表评论/回复（归并根评论、被回复者）、COMM-007 点赞/收藏/关注作者（幂等 + 计数同步）、COMM-008 城市定位页、COMM-009 话题页（综合/最新/最热 + 浏览计数自增）、COMM-010 关注话题、COMM-011 热点与热搜、COMM-012 举报（pending 去重）、COMM-013 下架申诉（7 天期限、appeal_pending）。
- **代码/种子**：新建 `AppCommunityService` / `AppCommunityController`；`shlx_app_seed.sql` 追加 `slx_ugc_hot_spot` 3 行（2601–2603）。
- **自验**：`ruoyi-admin.jar --server.port=8086` + 真实 MySQL/Redis；`EVD-013`（`docs/99-assets/evidence/EVD-013-App社区帖子评论互动举报申诉闭环.md` + `.log` + `.py`）**81 条断言全部 PASS**，清理后 DB 基线一致（user 18、post 2、comment 0、report 0、appeal 0、topic 1701 browse 120 / post 1、ugc_hot_spot 3）。修复 1 处产品缺陷：发帖 `topic_ids` 存字符串数组与种子数值数组不一致导致话题流查不到新帖，三处查询改为兼容两种写法后通过。
- **已知偏差/口径**：社区发帖图片上传真实链路仅验证空数组；管理端社区内容审核/举报处置/申诉复核接口未实现（属管理端 236 op）；三端原生工程未建。
- **未改 MATRIX**：仍 通过 3 / 未执行 191；不做验收声明。
- **仍未做**：App 剩余 33 个 op（S11 汇款 4、S12 商城交易 17、S13 AI 小闪 6、S14 翻译 6）、管理端 236 个 op、三端原生工程、A8 OTP 签发、A9 审计日志前端页、真实 OSS/推送/运营商网关。
- **文档**：`docs/README.md` 升 2.10.0、`SELF-VERIFY-001` 升 0.10.0（追加 §14）、`DEV-BACKLOG-001` 升 1.3.0、evidence README 增 EVD-013；`scripts/ai-gates/run_all.sh` 复跑。
- 本文件 §1–§15 为历史快照，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。


## 17. 后记（2026-12-28，第十一切片：App 汇款 凭证模式 4 个 op）

- **范围**：REMIT-001 汇款指引/收款账户（已实名学生门槛 40311/40312、无启用默认账户 40401、只回掩码账号、常用汇款人/说明）、REMIT-002 提交凭证（Idempotency-Key 24h 幂等、金额/CNY/时间/本人 REMITTANCE_PROOF 凭证校验、≥5 万 recheck_required）、REMIT-003 我的汇款记录（range + 游标分页、仅本人）、REMIT-004 记录详情（状态映射/驳回原因/凭证短时 URL）。
- **代码/种子**：新建 `AppRemittanceService` / `AppRemittanceController`；`shlx_app_seed.sql` 追加 `slx_remittance_account` 默认启用账户 2701。
- **自验**：`ruoyi-admin.jar --server.port=8086` + 真实 MySQL/Redis；`EVD-014`（`docs/99-assets/evidence/EVD-014-App汇款凭证模式闭环.md` + `.log` + `.py`）**50 条断言全部 PASS**，清理后 DB 基线一致（user 18、remit 0、account 1、file 0，默认收款账户恢复）。修复 1 处产品缺陷：列表 cursor 缺省被误判 400。
- **已知偏差/口径**：`remark` 字段当前无物理列仅校验长度未落库；管理端汇款审核/复核/统计与收款账户 10 op 未实现；三端原生工程未建。
- **未改 MATRIX**：仍 通过 3 / 未执行 191；不做验收声明。
- **仍未做**：App 剩余 29 个 op（S12 商城交易 17、S13 AI 小闪 6、S14 翻译 6）、管理端 236 个 op、三端原生工程、A8 OTP 签发、A9 审计日志前端页、真实 OSS/推送/运营商网关。
- **文档**：`docs/README.md` 升 2.11.0、`SELF-VERIFY-001` 升 0.11.0（追加 §15）、`DEV-BACKLOG-001` 升 1.4.0、evidence README 增 EVD-014；`scripts/ai-gates/run_all.sh` 复跑。
- 本文件 §1–§16 为历史快照，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。


## 18. 后记（2026-12-28，第十二切片：App 商城/购物车/订单/优惠券 17 个 op）

- **范围**：MALL-001..003（首页/详情/足迹）、CART-001..004、ORDER-001..008（预览/创建/支付/列表/详情/取消/确认/评价）、COUPON-001..002。
- **代码/DDL/种子**：AppMallService/AppMallController、AppOrderService/AppOrderController；新增 `slx_cart_item`、`slx_goods_footprint`、`slx_order_review`（full SQL + 建表）；商品 4001..4004、券模板 5001..5004 种子写入 `shlx_app_seed.sql`。
- **自验**：`EVD-015`（`docs/99-assets/evidence/EVD-015-App商城购物车订单优惠券闭环.md` + `.log` + `.py`）**102 条断言全部 PASS**，清理后 DB 基线一致（user 18、其余业务表 0；商品库存销量与模板已领数恢复）。修复 1 处产品缺陷：POINTS+优惠券未拒绝。
- **已知口径**：WECHAT/ALIPAY 为模拟支付（`paymentParams.mock=true`），未接真实支付渠道与回调/退款；运费暂为 0；订单超时未自动关单（仅 canPay=false/支付返回 400）；新增 3 表字段级 DDL 待 CR 回写 DATA-002/DDL-002。
- **未改 MATRIX**：仍 通过 3 / 未执行 191；不做验收声明。
- **仍未做**：App 剩余 12 个 op（S13 AI 小闪 6、S14 翻译 6）、管理端 236 个 op、三端原生工程、A8 OTP 签发、A9 审计日志前端页、真实 OSS/推送/运营商网关/支付渠道。
- **文档**：`docs/README.md` 升 2.12.0、`SELF-VERIFY-001` 升 0.12.0（追加 §16）、`DEV-BACKLOG-001` 升 1.5.0、evidence README 增 EVD-015；`scripts/ai-gates/run_all.sh` 复跑。
- 本文件 §1–§17 为历史快照，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。

## 19. 后记（2026-12-28，第十三/十四切片：App AI 小闪 6 个 op + 翻译 6 个 op）

- **范围**：AI-001..006（首页/会话列表/新建会话/消息列表/发送消息/删除会话）、TRANS-001..006（配置/文本翻译/OCR 翻译/历史/单条删除/清空）。
- **代码/种子**：新建 `AppAiService` / `AppAiController`、`AppTranslationService` / `AppTranslationController`；`slx_ai_config` 新增 6 条配置（ai_enabled/ai_default_quota/ai_quick_prompts/ai_guessed_questions/ai_disclaimer/translation_text_max_length），写入 `shlx_app_seed.sql`。
- **自验**：`EVD-016`（`docs/99-assets/evidence/EVD-016-App-AI小闪与翻译闭环.md` + `.log` + `.py`）**92 条断言全部 PASS**；清理后 DB 基线一致（user 18，ai_session/ai_message/translation/file/sensitive_word 均 0）。
- **已知口径**：按 SDD D-APP-09 走 Mock 适配器（AI 固定回复、翻译词典+模板、OCR 固定原文），未接第三方；AI 额度一次性按输入+输出扣减、不足 42210、总开关关闭 40302、幂等键 24h；翻译历史 30 天保留按 `expire_at` 查询过滤（无定时物理清理）。
- **未改 MATRIX**：仍 通过 3 / 未执行 191；不做验收声明。
- **仍未做**：管理端 236 个 op、三端原生工程与 UI 验收、真实 AI/翻译/OCR/内容安全供应商接入、A8 OTP 签发、A9 审计日志前端页、真实 OSS/推送/运营商网关/支付渠道；S12 新增 3 表字段级 DDL 待 CR 回写。
- **文档**：`docs/README.md` 升 2.13.0、`SELF-VERIFY-001` 升 0.13.0（追加 §17）、`DEV-BACKLOG-001` 升 1.6.0、evidence README 增 EVD-016；`scripts/ai-gates/run_all.sh` 复跑。
- 本文件 §1–§18 为历史快照，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。

## 20. 后记（2026-12-29，管理端基础域 S15：认证/看板/用户 15 op）

- 新增 `/shlx/auth` 7 op、`/shlx/dashboard` 3 op、`/shlx/users` 5 op；EVD-017 25/25 PASS；测试状态日志已清理。
- 进度：App 155/155；管理端 62/283（未实现 221）；H5 仍为 mock 原型；三端原生未开。MATRIX 未改，不宣称验收通过。

## 21. 后记（2026-12-29，管理端 UGC 审核域 S16 22 op）

- 新增 UGC 热点配置、帖子/评论/讨论审核、敏感词、举报、申诉共 22 op；EVD-018 35/35 PASS。
- 进度：App 155/155；管理端 84/283（未实现 199）；H5 仍为 mock；三端原生未开。MATRIX 未改，不宣称验收通过。

## 22. 后记（2026-12-29，管理端剩余 199 op 全量：S17–S20）

- 新增 `ShlxAdminCrudSupport` + 四个域服务/控制器，覆盖内容/院校域、考试/AI 域、业务域、平台/系统域共 199 op；静态路由核对缺失 0；管理端累计 283/283 op 接口层实现。
- 自验：`EVD-019`（`docs/99-assets/evidence/EVD-019-管理端剩余199op全量闭环.md` + `.log` + `.py`）**202 条断言全部 PASS**，测试数据清理。
- 进度：App 155/155；管理端 283/283（接口层）；管理端前端业务页、H5 真实 API 接入、三端原生工程与 UI 验收仍未完成；MATRIX 未改（通过 3 / 未执行 191），不宣称验收通过。

## 23. 后记（2026-12-29，全量角色穿测质检 QA-REPORT-001）

- 16 套 EVD 回归脚本真实 MySQL/Redis/8086 重跑：修复 2 个产品缺陷（重复登录踢下线异常、实名提交时间戳毫秒不一致）与 5 个测试/数据治理问题后全部通过（接口层）。
- **仍不就绪上线**：H5 49 路由 Mock、管理端 Vben 业务页未接、三端原生未建、第三方适配器 Mock、MATRIX 仍 3/191。下一步按 QA-REPORT-001 §4 阻塞项推进 H5 接真实 API、管理端前端业务页、三端原生与生产配置。


## 24. 后记（2026-12-29，上线阻塞项 1/2：H5 与管理端前端真实 API）

- **H5**：真 API 桥接（`js/api.js` + `js/api-bridge.js`）完成真实登录/协议/15 个读接口水合/收藏/选校/点赞，`tools/e2e-real.js` 9/9 PASS（49 路由真实数据渲染无 JS 异常）；本地素材 118 项替代远程链接并随 `build.py` 进 `dist/assets/`；Mock 模式保留 `?mock=1`，`tools/smoke.js` 106 项 PASS。
- **管理端**：`/shlx/**` 请求封装 + 6 个业务页（看板 + 内容/用户/社区/交易/平台 30 Tab + UGC 审核）+ `mixed` 静态路由；修复 zod4 在 Vben Form 生产构建下的 `_zod` 代理崩溃；`vue-tsc` 0 error、`pnpm build` PASS、真实浏览器管理员登录 6/6 路由 PASS。
- 证据：`docs/99-assets/evidence/EVD-020-H5与管理端前端真实API联调闭环.md` + logs/scripts。
- **仍不就绪上线**：三端原生工程未建、第三方适配器（短信/一键登录/支付/推送/AI/翻译/OCR/内容安全）仍 Mock、MATRIX 仅 3/191、生产发布配置/HTTPS/对象存储/密钥托管未做。

## 25. 后记（2026-12-29，三端原生工程与角色穿测）

- 用户要求「把所有端全都开发出来，测试验证通过后，扮演用户角色整体穿测」，本轮：
  - **iOS**：`shanliuxue-app/ios/ShanliuxueApp/` 10 个 Swift 文件 + 手写 `.xcodeproj`/scheme，覆盖登录、五 Tab、探索/院校详情/收藏选校、社区帖子详情评论点赞、消息、我的/身份切换/退出；`xcodebuild -sdk iphonesimulator build` → `** BUILD SUCCEEDED **`；无可用 simulator runtime，未跑 UI。
  - **Android**：`shanliuxue-app/android/` 完整 Gradle 工程（Kotlin 1.9.20 + Compose BOM 2023.10.01 + AGP 8.5.2），功能与 iOS 对齐；离线 `assembleDebug` → `BUILD SUCCESSFUL`，`app-debug.apk` 6.8M；无真机，模拟器磁盘空间不足未启动，未跑 UI。
  - **HarmonyOS**：`shanliuxue-app/harmonyos/` Stage 工程 + 14 个 `.ets`（2189 行，含 `MessagesView`/`MeView`/`pages/Index.ets` 五 Tab 与详情页路由）；静态校验通过（文件/JSON 资源/module 引用/视图接线），本机无 DevEco/hvigor/ohpm/SDK 未编译。
  - **角色穿测**：`shanliuxue-app/tests/roleplay_e2e.py` 真实 8086 学生 23 + 老师 5 + H5 入口 1 = **29/29 PASS**（登录/首页/院校详情/收藏往返/选校清单/专业名师/帖子点赞翻转恢复/详情评论/消息/我的/老师工作台与我的学生/订单）；管理端 Chrome E2E 复跑 6 页面 30 Tab 全部有数据 FAILS=0（1 条登录前 401 控制台记录）。
  - **证据**：`docs/99-assets/evidence/EVD-022-三端原生工程与角色穿测.md` 及 6 个附件（脚本/日志/构建日志）；`shanliuxue-app/README.md`；`SELF-VERIFY-001` 0.20.0；`QA-REPORT-001` 1.3.0；`DEV-BACKLOG-001` 1.11.0；`docs/README.md` 2.20.0；wiki 三端原生页。
- **明确仍未做**：三端运行态 UI 穿测（缺 iOS simulator runtime / Android 模拟器空间 / DevEco）；第三方适配器仍 Mock；生产发布配置未做；`MATRIX.csv` 仍 通过 3 / 未执行 191，不宣称整体验收通过或可上线。
- 本文件 §1–§24 为历史快照，保留不改写；最新推进以本后记与 MATRIX/EVD 为准。

## 26. 后记（2026-12-29，Android 真机安装与穿测）

- **Android 真机**：Pixel 4 已授权 USB 调试；`adb install -r app-debug.apk` → `Success`，`am start -n com.shanliuxue.app/.MainActivity` 冷启动进入登录页；包 `com.shanliuxue.app` versionName 2.0.0。
- **代码更新**：`data/Api.kt` 默认 API 改为局域网 `http://172.16.30.94:8086`，新增 `SlxSession.setApiBase(ctx, base)` 持久化；`ui/LoginScreen.kt` 增加可编辑「服务地址」输入框；离线 `assembleDebug` → `BUILD SUCCESSFUL`（APK 6.8M）。
- **真机穿测**：手机无 Wi-Fi/移动网络，经 `adb reverse tcp:8086 tcp:8086` 将设备地址设为 `http://127.0.0.1:8086`；学生 `13800000002`（验证码 `123456`）登录成功，依次验证首页、探索、墨尔本大学详情、圈子、消息、我的页全部正常渲染；截图与细节见 `docs/99-assets/evidence/EVD-023-Android真机安装与核心页面穿测.md`（4 张截图）。
- **状态变化**：Android 由「仅构建通过、未跑 UI」推进为「真机核心页面 UI 已跑通」；真机写交互（收藏/选校/点赞/评论/切换身份）未逐项点击（EVD-022 接口层 29/29 覆盖）；iOS 无 simulator runtime、HarmonyOS 无 DevEco/hvigor/SDK 未编译；`MATRIX.csv` 仍 通过 3 / 未执行 191，仍不宣称整体验收通过或可上线。
- 本文件 §1–§25 保留为历史快照，最新以本后记、EVD-022/023 与 MATRIX 为准。


## 后记 §27 — Android 按 H5/设计稿重做后的真机验收（2026-12-29，EVD-024）

- **触发**：用户反馈旧版 Android 端「没有按照规划和设计稿来，开发出来的东西没法看」，要求按 H5 现状 + 设计图/设计稿/设计规范严格重做原生端。
- **结果**：`shanliuxue-app/android` 全量重做（登录入口/一键登录弹层/验证码登录/身份 6 卡、学生 5 Tab 首页/AI小闪/圈子/翻译/我的、老师 4 Tab 圈子/AI小闪/我的学生/我的、院校库/院校详情 5 Tab、帖子详情/评论/点赞/收藏、消息、我的全部子页、14 类二级页）；离线 `gradle --offline assembleDebug` → `BUILD SUCCESSFUL`（APK 15M），Pixel 4 真机安装并通过逐页验收（24 组截图，EVD-024）。
- **本轮修复**：帖子正文 `content` → `body` 回退；评论计数随新评论自增并同步标题/底栏；订单状态补中文映射（待支付/已支付/已发货/已退款）；复验消息全部已读 POST、社区收藏 `/reaction`、详情页/子页返回栈、圈子封面去重、翻译页状态栏插画。
- **已知限制**：名师「立即咨询」仅弹演示提示（未实现 H5 名师详情与真实预约表单）；token 到期不自动续期（401 回登录入口）；社区发帖弹窗只验证打开未实际提交；院校详情艺术生/讨论 Tab 未逐一点击；iOS/HarmonyOS 未改动未复测；`MATRIX.csv` 仍 通过 3 / 未执行 191。
- **状态**：Android **界面与主流程真机验收通过**（EVD-024，取代 EVD-023 的旧界面证据）；整体上线就绪度**未改变**——第三方真实适配器、生产发布配置、iOS/HarmonyOS 运行态与 MATRIX 全量验收仍未完成，不宣称可上线。
- 本文件 §1–§26 保留为历史快照，最新以本后记、EVD-024 与 MATRIX 为准。
