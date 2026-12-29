| 2.13.0 | 2026-12-28 | 追加 App AI 小闪 S13 6 个 op（AI-001..006）与翻译 S14 6 个 op（TRANS-001..006）：AI 总开关 40302/额度 8000 自动初始化/按输入+输出一次原子扣减/幂等发送/敏感词过滤/免责声明/会话删除；翻译中英互译配置/文本与 OCR 翻译（Mock 翻译与 OCR 适配器）/超长 42901/30 天历史与时间筛选/单删与清空；种子新增 slx_ai_config 6 条 AI 配置与翻译配置；EVD-016 92 条断言 PASS + DB 基线复核；SELF-VERIFY-001 升 0.13.0；DEV-BACKLOG-001 升 1.6.0（App 155/155 全部实现，管理端 47/283、未实现 236）；MATRIX 仍 通过 3 / 未执行 191 |
| 2.12.0 | 2026-12-28 | 追加 App 商城交易 S12 17 个 op（MALL-001..003 首页/详情/足迹、CART-001..004 购物车、ORDER-001..008 预览/创建/支付/列表/详情/取消/确认/评价、COUPON-001..002 我的券/领取）：服务端算价、优惠券门槛核销与取消退回、积分兑换原子扣减+台账、待付款 15 分钟倒计时、幂等创建/支付、状态机闭环；新增 slx_cart_item/slx_goods_footprint/slx_order_review 与商品/券模板种子；修复 POINTS+券未拒绝；EVD-015 102 条断言 PASS + DB 基线复核；SELF-VERIFY-001 升 0.12.0；DEV-BACKLOG-001 升 1.5.0（App 143/155、未实现 12：S13 6 + S14 6）；MATRIX 仍 通过 3 / 未执行 191 |
| 2.11.0 | 2026-12-28 | 追加 App 汇款凭证模式 S11 4 个 op（REMIT-001..004）：汇款指引/收款账户（已实名学生门槛 40311/40312、无启用默认账户 40401、只回掩码账号、常用汇款人/说明）、提交汇款凭证（Idempotency-Key 24h 幂等、金额/币种/时间/本人 REMITTANCE_PROOF 凭证校验、≥5 万 recheck_required 双人复核标记、App 状态 PENDING/SUCCESS/REJECTED）、我的汇款记录（range + 游标分页、仅本人）、记录详情（驳回原因 + 凭证短时签名 URL）；种子新增默认收款账户 2701；修复 cursor 缺省被误判 400；EVD-014 50 条断言 PASS + DB 基线复核；SELF-VERIFY-001 升 0.11.0；DEV-BACKLOG-001 升 1.4.0；MATRIX 仍 通过 3 / 未执行 191 |
| 2.10.0 | 2026-12-28 | 追加 App 社区 S10 13 个 op（COMM-001..013）：帖子流（discover/follow/city/topic/university 五种 tab、游标分页）/ 帖子详情（含评论首屏、下架原因与申诉入口）/ 发布帖子（Idempotency-Key + Redis 24h 幂等、中文分类映射、先发后审）/ 编辑帖子（仅作者）/ 评论列表（楼中楼）/ 发表评论与回复（归并根评论、记录被回复者）/ 点赞收藏与关注作者（幂等+计数同步）/ 城市定位页 / 话题页（综合·最新·最热排序、浏览计数自增）/ 关注话题 / 热点与热搜 / 举报（pending 去重）/ 下架申诉（7 天期限、appeal_pending 状态流转）；种子新增 slx_ugc_hot_spot 3 条；修复 topic_ids 数值/字符串两种 JSON 写法的兼容查询；EVD-013 81 条断言 PASS + DB 基线复核；SELF-VERIFY-001 升 0.10.0；DEV-BACKLOG-001 升 1.3.0；MATRIX 仍 通过 3 / 未执行 191 |
| 2.9.0 | 2026-12-28 | 追加 App 院校/排名/专业/学分转化/测试 S9 19 个 op：UNIV-003 院系列表（stage 筛选+五类计数）/ UNIV-004 院系详情（本硕博项目，学费文本透出 tuitionText）/ UNIV-005 联盟列表 / UNIV-006 联盟详情（成员顺序）/ UNIV-007 院校讨论（归属院校、latest 与综合排序、游标分页）/ UNIV-008 院校关联名师（分页）；RANK-001 榜单列表（keyword/type 中英文/year/分页）/ RANK-002 榜单详情（简介+名次+可选分页）；MAJOR-001 专业列表 / MAJOR-002 专业详情（定义/分支/课程/就业/授权来源岗位薪资）；CT-001 学分转化列表（国家/专业/费用排序）/ CT-002 详情（serviceQrAvailable）；LEAD-001 提交留资（Idempotency-Key+Redis 24h 幂等、手机号加密+掩码+HMAC、来源/院校回填）；RATE-001 录取率入口（参与人数/热测院校/脱敏播报）/ RATE-005 学生门禁+仅本人+脱敏分享；OTHER-001..004 其他测试列表/题目（不暴露分值）/提交计分落库/历史结果（开关+配置双门槛、学生门禁 40311）；实现级 schema 补充 slx_post.university_id 与 slx_lead.source VARCHAR(32)，种子 S9 63 句已入库；EVD-012 111 条断言 PASS + DB 基线复核；SELF-VERIFY-001 升 0.9.0；DEV-BACKLOG-001 升 1.2.0；MATRIX 仍 通过 3 / 未执行 191 |
# 闪留学（shanliuxue）文档体系总入口

- **project_id**：`shanliuxue` ｜ **上游仓库**：https://github.com/ningmengsixiang/shanliuxue ｜ **初始 main 提交**：`65e579c`
- **当前基线状态（2026-12-23）**：1.0.0 冻结基线已经 CR 批准后分批升版——App 技术与设计基线 **2.0.0**（三端全部原生）、API-001 **1.2.0**、DATA-001 **1.2.0** / DDL-002 **0.2.0**、PRD-001-app / PRD-002-admin / US-003-app **1.1.0**、BDD-002 / TC-003 / TC-004 **2.0.0**、TDD-001 **1.0.1**、PERMISSION-MAP-001 **0.2.0**、CONST-001 **1.0.1**、CLAR-REG-001 **0.2.0**、SDD-001 **1.1.0**。逐项见 `docs/00-governance/CR-REG-001.md`（CR-003..CR-010）。
| 2.14.0 | 2026-12-29 | 追加管理端基础域 S15 15 个 op：认证 7（/shlx/auth code/login/refresh/logout/me/otp-send/otp-verify）+ 看板 3（todos/overview/funnel）+ 用户管理 5（列表/详情 360/状态禁言封禁/日志合并/注销列表）；修复刷新令牌会话与超管两段式权限通配；EVD-017 25 条断言 PASS；管理端已实现 62/283、未实现 221；SELF-VERIFY-001 升 0.14.0；DEV-BACKLOG-001 升 1.7.0；MATRIX 仍 通过 3 / 未执行 191 |
| 2.15.0 | 2026-12-29 | 追加管理端 UGC 审核域 S16 22 个 op：UGC 热点配置 2 + 帖子 5（列表/详情/审核/批量审核/加精）+ 评论 2 + 院校讨论 2 + 敏感词 6 + 举报 3 + 申诉 2；EVD-018 35 条断言 PASS；管理端已实现 84/283、未实现 199；SELF-VERIFY-001 升 0.15.0；DEV-BACKLOG-001 升 1.8.0；MATRIX 仍 通过 3 / 未执行 191 |
| 2.16.0 | 2026-12-29 | 追加管理端剩余 199 个 op 全量实现（内容/院校域 64 + 考试/AI 域 + 业务域 + 平台/系统域，含通用 CRUD 支撑 ShlxAdminCrudSupport 与四个域控制器）：EVD-019 202 条断言 PASS，管理端 283/283 op 全部有接口层实现与接口层自验；SELF-VERIFY-001 升 0.16.0；READINESS-003 升 0.18.0；DEV-BACKLOG-001 升 1.9.0；MATRIX 仍 通过 3 / 未执行 191，不宣称验收通过 |
| 2.19.0 | 2026-12-29 | 管理端修复重复工作台（删除 sys_menu 7 与 /home 默认菜单，统一 defaultHomePath=/shlx/dashboard，旧 /home 重定向）+ 全模块测试数据（新增 `shlx_admin_demo_seed.sql`，覆盖 17 张空业务表：线索/评论/讨论/敏感词/举报/申诉/订单全链路/售后/汇款/消息模板/推送任务/积分台账）并修复表格字段映射与对象型配置展示；管理端 30 个 Tab 浏览器 E2E 全部有数据 0 error，H5 真实 E2E 回归 PASS；EVD-021 |
| 2.20.0 | 2026-12-29 | 三端原生工程落地（iOS Swift+UIKit 10 源文件+xcodeproj 构建成功；Android Kotlin+Compose 完整 Gradle 工程离线构建成功 APK 6.8M；HarmonyOS ArkTS+ArkUI Stage 工程 14 个 .ets/2189 行静态校验通过，无 DevEco 未编译）+ 学生/老师 /app/** 角色穿测 29/29 PASS + 管理端 30 Tab 浏览器 E2E FAILS=0；EVD-022；SELF-VERIFY-001 升 0.20.0；QA-REPORT-001 升 1.3.0；READINESS-003 升 0.21.0；DEV-BACKLOG-001 升 1.11.0；MATRIX 仍 通过 3 / 未执行 191 |
| 2.21.0 | 2026-12-29 | Android 真机（Pixel 4）安装启动成功并完成学生核心页面真机 UI 穿测（登录/首页/探索/院校详情/圈子/消息/我的）；登录页服务地址可编辑（默认局域网 172.16.30.94:8086），无网络手机经 adb reverse 联调；EVD-023；SELF-VERIFY-001 0.21.0；QA-REPORT-001 1.4.0；READINESS-003 0.22.0；DEV-BACKLOG-001 1.12.0；MATRIX 仍 通过 3 / 未执行 191 |
| 2.18.0 | 2026-12-29 | 上线阻塞项 1/2 推进：H5 49 路由接真实 `/app/**`（新增 `js/api.js` + `js/api-bridge.js`，真实登录/数据水合/收藏选校点赞/本地素材 118 项）E2E 9/9 PASS + Mock 回归 106 项 PASS；管理端 Vben `base-web` 新增 6 个 `/shlx/**` 运营业务页（看板 + 内容/用户/社区/交易/平台 30 Tab + UGC 审核）并修复 zod4 生产构建登录表单崩溃，vue-tsc 0 error、build PASS、管理端真实浏览器 6/6 路由 PASS；EVD-020；SELF-VERIFY-001 升 0.18.0；READINESS-003 升 0.20.0；DEV-BACKLOG-001 升 1.10.0；MATRIX 仍 通过 3 / 未执行 191 |
| 2.17.0 | 2026-12-29 | 角色穿测质检：16 套 EVD 全量重跑；修复 App 重复登录 500（管理端监听器误解析 app JWT）与实名提交时间戳毫秒不一致 2 个产品缺陷；修复 EVD-019 清理副作用/种子基线/测试数据污染/断言漂移；产出 QA-REPORT-001；接口层全绿，上线阻塞项为 H5/管理端前端/三端原生未接 |
- **版本记录**：0.1.0｜2026-12-17｜建立文档体系并补齐覆盖 ｜ 1.0.0｜2026-12-17｜用户「继续」确认假设并冻结 ｜ 2.0.0｜2026-12-23｜用户拍板 20 条建议 +「移动端三端全部原生」，撤销 Flutter 假设；CR 升版回写 ｜ 2.1.0｜2026-12-25｜补 BRD-001（1.0.0）；B2 `ruoyi-shlx-app` 首个业务闭环 S1–S5 落地并自验（EVD-004 / SELF-VERIFY-001） ｜ 2.2.0｜2026-12-27｜App 我的/身份/实名认证/消息（12 个 `/app/**` 端点）+ 管理端学生实名审核（3 个 `/shlx/certifications/students/**` 端点）落地，EVD-005 全链路 65 条断言 PASS ｜ 2.3.0｜2026-12-27｜App 老师端 TCH-001..010（10 个 `/app/teacher/**` 端点）+ 管理端教师入驻/资料变更/offer 墙审核（7 个端点）落地，EVD-006 全链路 99 条断言 PASS ｜ 2.4.0｜2026-12-27｜App 学生侧 选校/收藏/关注/搜索/首页（14 个 `/app/**` 端点）落地 + 种子 S11–S14，EVD-007 全链路 107 条断言 PASS ｜ 2.5.0｜2026-12-27｜管理端 App 内容运营后台（服务方案 / 科研讲座 / 话题 / 搜索热词 19 个 op）落地，EVD-008 全链路 125 条断言 PASS ｜ 2.6.0｜2026-12-27｜文件上传闭环（本地签名存储 + App FILE-001/002 + 管理端 FILE-UPLOAD-TOKEN / FILE-PREVIEW + 业务 URL 解析）落地，EVD-009 全链路 63 条断言 PASS ｜ 2.7.0｜2026-12-28｜App 内容消费闭环（服务方案 PLAN-001/002 + 科研讲座 LECTURE-001..003 + 全球案例 CASE-001..003 + 招生项目 PROGRAM-001..003 共 11 个 op + 种子机构/招生项目）落地，EVD-010 全链路 108 条断言 PASS ｜ 2.8.0｜2026-12-28｜App 账户/协议/积分/设备补齐 S8（19 个 op：AUTH-003/004/005/008、LEGAL-001/002/003、ABOUT-001、INVITE-001、ME-006/010/012/013、POINTS-001..004、MSG-005/006）落地，EVD-011 全链路 107 条断言 PASS ｜ 2.9.0｜2026-12-28｜App 院校/排名/专业/学分转化/测试 S9（19 个 op：UNIV-003..008、RANK-001/002、MAJOR-001/002、CT-001/002、LEAD-001、RATE-001/005、OTHER-001..004）落地，EVD-012 全链路 111 条断言 PASS ｜ 2.10.0｜2026-12-28｜App 社区 S10（13 个 op：COMM-001..013 帖子流/详情/发布/编辑/评论/互动/城市/话题/热点/举报/申诉）落地，EVD-013 全链路 81 条断言 PASS ｜ 2.11.0｜2026-12-28｜App 汇款 S11（4 个 op：REMIT-001..004 指引/提交凭证/记录/详情）落地，EVD-014 全链路 50 条断言 PASS ｜ 2.12.0｜2026-12-28｜App 商城交易 S12（17 个 op：MALL/CART/ORDER/COUPON）落地，EVD-015 全链路 102 条断言 PASS ｜ 2.13.0｜2026-12-28｜App AI 小闪 S13（6 个 op：AI-001..006）与翻译 S14（6 个 op：TRANS-001..006）落地，EVD-016 全链路 92 条断言 PASS（App 契约 155/155 全部有实现与接口层验证） ｜ 2.14.0｜2026-12-29｜管理端基础域 S15 认证/看板/用户 15 个 op 落地，EVD-017 25 条断言 PASS（管理端 62/283，未实现 221） ｜ 2.15.0｜2026-12-29｜管理端 UGC 审核域 S16 22 个 op 落地，EVD-018 35 条断言 PASS（管理端 84/283，未实现 199） ｜ 2.16.0｜2026-12-29｜管理端剩余 199 个 op 全量落地（内容/院校、考试/AI、业务、平台/系统），EVD-019 202 条断言 PASS（管理端 283/283，接口层全量实现；MATRIX 仍 通过 3 / 未执行 191） ｜ 2.17.0｜2026-12-29｜角色穿测质检 QA-REPORT-001：16 套 EVD 回归全绿，修复 App 重复登录 500 + 实名时间戳问题，登记 7 项问题，明确上线阻塞项 ｜ 2.18.0｜2026-12-29｜上线阻塞项 1/2 完成：H5 49 路由真实 `/app/**` 接入（EVD-020，9/9 真实 E2E + 106 项 Mock 回归）+ 管理端 6 个 `/shlx/**` 业务页真实联调（6/6 浏览器 E2E，修复 zod4 登录表单崩溃） ｜ 2.19.0｜2026-12-29｜管理端工作台去重 + 全模块演示数据（EVD-021，30 Tab 全部有数据，0 error；H5 真实 E2E 回归 PASS）
- **当前结论**：**开发已获用户授权（READINESS-003 §0）；自主验收仍未就绪**（MATRIX 194 行：通过 3 / 未执行 191；三端工程未建；B2 `ruoyi-shlx-app` 已建并完成 19+12+10+14 个 `/app/**` 接口的接口层闭环自验 EVD-004/EVD-005/EVD-006/EVD-007，管理端学生实名审核 3 个端点 + 教师入驻/资料变更/offer 墙审核 7 个端点 + 管理端内容运营后台 19 个 op（服务方案/科研讲座/话题/搜索热词，EVD-008）文件上传闭环（App FILE-001/002 + 管理端 FILE-UPLOAD-TOKEN / FILE-PREVIEW + 头像/封面/offer 凭证等业务 URL 解析，EVD-009）与 App 内容消费闭环 11 个 op（服务方案 PLAN-001/002、科研讲座 LECTURE-001..003、全球案例 CASE-001..003、招生项目 PROGRAM-001..003，EVD-010）与 App 账户/协议/积分/设备 S8 19 个 op（登录密码/一键登录模拟/协议与关于/注销冷静期/他人主页/支付密码/积分签到任务/推送设备/邀请配置，EVD-011 107 条断言 PASS）与 App 院校/排名/专业/学分转化/测试 S9 19 个 op（院系/联盟/院校讨论/关联名师/榜单/专业/学分转化/留资/录取率入口与脱敏分享/其他测试，EVD-012 111 条断言 PASS）、App 社区 S10 13 个 op（帖子流/详情/发布/编辑/评论/点赞收藏关注/城市/话题/热点/举报/下架申诉，EVD-013 81 条断言 PASS）与 App 汇款 S11 4 个 op（REMIT-001..004 指引/提交凭证/记录/详情，EVD-014 50 条断言 PASS）已实现、App AI 小闪 S13 6 个 op 与翻译 S14 6 个 op（EVD-016 92 条断言 PASS，App 契约 155/155 已全部实现），但仍无三端 UI 验收）→ 先读 [READINESS-003](00-governance/READINESS-003.md)（§0 最新）
- **状态**：按 CR 后基线继续实现（I1 收尾 + 三端原生 + B2 适配层）；不得在补齐执行类缺口（实现、测试、EVD、CI）前宣称验收通过或自主验证通过。

## 1. 先看哪几份

| 顺序 | 文档 | 为什么看 |
|---|---|---|
| 1 | [`../AGENTS.md`](../AGENTS.md) | 仓库级 AI 强制约定（入口与停止规则） |
| 2 | [READINESS-003](00-governance/READINESS-003.md) | 当前就绪度（§0 2026-12-23 复评：开发放行、验收未就绪） |
| 3 | [CR-REG-001](00-governance/CR-REG-001.md) | 已批 CR-001..CR-010 与待决事项（Q-TD-02、C1 法务等） |
| 4 | [CONST-001](00-governance/CONST-001.md) | 不可违反的红线、质量底线、非目标（1.0.1） |
| 5 | [CLAR-REG-001](00-governance/CLAR-REG-001.md) / [CLAR-CORRIGENDA-001](00-governance/CLAR-CORRIGENDA-001.md) | 澄清 17 条 + CLAR-018（三端原生 + Compose 拍板）/ CLAR-019（B4/B5/B6/B7/C2/C3） |
| 6 | [PERMISSION-MAP-001](00-governance/PERMISSION-MAP-001.md) | RBAC 2.0：9 canonical 角色、131 F 点、10 M / 55 C、381 授权、biz_data_scope |

## 2. 全量索引（新体系）

### 00-governance（治理与工作产物）

| 文档 | 类型 | 作用摘要 | 状态 |
|---|---|---|---|
| [PROFILE-001](00-governance/PROFILE-001.md) | 画像 | 目标/用户/架构/红线/阶段 | 草稿 |
| [PACKAGE-001](00-governance/PACKAGE-001.md) | 清单 | 23 类文档级别、实际产出、缺口说明 | 草稿 |
| [STANDARDS-001](00-governance/STANDARDS-001.md) | 规范 | 适用标准、官方出处、校验方式（0.2.0，含 HarmonyOS 行） | 草稿 |
| [INV-001](00-governance/INV-001.md) | 盘点 | 642 文档类文件 +2 skill +160 图；版本谱系/重复/冲突 | 草稿 |
| [GAP-001](00-governance/GAP-001.md) | 差距 | 30 条初评及复评状态（文档类已闭；执行类未闭） | 草稿 |
| [MIG-001](00-governance/MIG-001.md) | 迁移 | 旧→新映射，M0–M5 | 草稿 |
| [IDREG-001](00-governance/IDREG-001.md) | 编号 | REQ-ADM/APP、SC/TC 001–174、NFR、US/TK、API 的映射 | 草稿 |
| [READINESS-001](00-governance/READINESS-001.md) / [002](00-governance/READINESS-002.md) | 初评/复评 | 历史快照（6.0/20、15.0/20） | 草稿 |
| [READINESS-003](00-governance/READINESS-003.md) | 就绪度 | 当前入口（0.2.0，§0 2026-12-23 复评） | 草稿 |
| [CONST-001](00-governance/CONST-001.md) | 约束 | 产品约束、红线、质量底线、非目标（1.0.1） | 已冻结 |
| [CLAR-REG-001](00-governance/CLAR-REG-001.md) | 澄清 | 17 条 + CLAR-018/019（三端原生、B4–B7/C2/C3） | 草稿 |
| [CLAR-CORRIGENDA-001](00-governance/CLAR-CORRIGENDA-001.md) | 纠偏 | 历史引文保留 + 废止横幅 + §10 覆盖表（0.2.0） | 草稿 |
| [FREEZE-001](00-governance/FREEZE-001.md) | 冻结 | 1.0.0 冻结记录（已被 CR 升版取代） | 已冻结 |
| [ROADMAP-001](00-governance/ROADMAP-001.md) | 路线图 | D0 + I1–I7 的入场/出场条件 | 已冻结 |
| [RISK-001](00-governance/RISK-001.md) | 风险 | 20 条风险与缓解/责任人 | 已冻结 |
| [ASSETS-001](00-governance/ASSETS-001.md) | 资产 | 设计系统/规范/模板/skill/证据资产 | 已冻结 |
| [SELFCHECK-001](00-governance/SELFCHECK-001.md) | 自检 | 初检 + 补齐复检 | 草稿 |
| [CR-REG-001](00-governance/CR-REG-001.md) | 变更 | CR-001..CR-010（0.2.0，2026-12-23） | 草稿 |
| [PERMISSION-MAP-001](00-governance/PERMISSION-MAP-001.md) + [.csv](00-governance/PERMISSION-MAP-001.csv) | 权限 | 角色/权限点/菜单/授权映射（0.2.0：131 F/10 M/55 C/381 授权） | 草稿 |
| [PIA-001](00-governance/PIA-001.md) | 隐私 | C1 保留期、C2 年龄门禁、C3 掩码与敏感访问（0.2.0，法务待签） | 草稿 |
| [DDL-REVIEW-001](00-governance/DDL-REVIEW-001.md) | 评审 | R-01..R-13 全批 + F-01/F-02 裁决 | 草稿 |
| [API-FIELDS-REVIEW-001](00-governance/API-FIELDS-REVIEW-001.md) / [RF-RESOLUTIONS-001](00-governance/RF-RESOLUTIONS-001.md) / [RF-ADDENDUM-001](00-governance/RF-ADDENDUM-001.md) | 评审 | RF-01..19 裁决与增补 | 草稿 |
| [DESIGN-TOKEN-DECISION-001](02-design/DESIGN-TOKEN-DECISION-001.md) | 设计决策 | token 冲突裁决（0.2.0，三端） | 草稿 |
| [PRE-DEV-001](00-governance/PRE-DEV-001.md) / [DOC-COMPLETE-001](00-governance/DOC-COMPLETE-001.md) / [CONTRACT-GAPS-001](00-governance/CONTRACT-GAPS-001.md) | 开发前评估 | 前置文档清单与缺口 | 草稿 |

### 01-requirements（需求）

| 文档 | 内容 | 版本/状态 |
|---|---|---|
| [BRD-001.md](01-requirements/BRD-001.md) | 商业需求基线：目标/用户/商业模式/范围/成功指标/约束/风险/追溯矩阵（汇总 PRD/BDD/API/DATA 既有基线，不新增 REQ/SC） | 1.0.0 已冻结 |
| [PRD-001-app.md](01-requirements/PRD-001-app.md) | App REQ-APP-001..085 + NFR-APP-001..006（Q13/Q15、售后走客服、学生 OCR+人工、老师活体、§13 口径回写） | 1.1.0 已冻结 |
| [PRD-002-admin.md](01-requirements/PRD-002-admin.md) | 管理端 REQ-ADM-001..080 + NFR-001..014；§5.1 canonical 角色码与 biz_data_scope | 1.1.0 已冻结 |
| [US-001-admin.md](01-requirements/US-001-admin.md) | 15 个模块级 Epic（保留历史） | 已冻结 |
| [US-002-admin-atomic.md](01-requirements/US-002-admin-atomic.md) | US/TK-101..180：逐 REQ 故事与候选任务（80 条） | 已冻结 |
| [US-003-app.md](01-requirements/US-003-app.md) | US-APP/TK-APP-001..085（三端原生同步） | 1.1.0 已冻结 |

### 02-design（设计）

| 文档 | 内容 | 版本/状态 |
|---|---|---|
| [SDD-001.md](02-design/SDD-001.md) | 管理端 + 共享领域基线（D-01–D-12 / ADR-001–013；ADR-013 = 三端原生） | 1.1.0 已冻结 |
| [SDD-002-app.md](02-design/SDD-002-app.md) | App 三端原生架构（iOS Swift+UIKit / Android Kotlin+Jetpack Compose / HarmonyOS ArkTS+ArkUI Stage；B2 `/api/app/*` 适配层；B4–B7；三端 CI） | 2.0.0 已冻结 |
| [APP-PACKAGE-MASTER-DESIGN-001.md](02-design/APP-PACKAGE-MASTER-DESIGN-001.md) | 移动端整体包总体设计（总图、模块、契约映射、流水线、里程碑与切片） | 0.1.0 草稿 |
| [DATA-001.md](02-design/DATA-001.md) + [mapping.csv](02-design/DATA-001-mapping.csv) | 95 → 103 行逻辑表映射（84 NEW_SLX + 8 `slx_app_*` + 6 EXTEND），C1 保留期 | 1.2.0 已冻结 |
| [DATA-001-DDL-001.md](02-design/DATA-001-DDL-001.md) / [DATA-001-DDL-002.md](02-design/DATA-001-DDL-002.md) | DDL：`slx_appointment` / 84+8 表完整 DDL（0.2.0 已执行并验库） | 0.2.0 已冻结 |
| [DATA-001-README.md](02-design/DATA-001-README.md) | 映射读法/校验/验证状态 | 已冻结 |
| [DATA-002-app.md](02-design/DATA-002-app.md) | App 数据对象、缓存、PII、缺表（schema 0.2.0） | 2.0.0 已冻结 |
| [API-001.yaml](02-design/API-001.yaml) | 管理端 OpenAPI 3.1：**209 paths / 283 ops**；`GET /auth/code`；错误码 40101/40102/40301；非空唯一 x-permission 131 | 1.2.0 已冻结 |
| [API-001-README.md](02-design/API-001-README.md) + [API-INDEX-001.csv](02-design/API-INDEX-001.csv) | API-001 覆盖/§7.5 权限码清单 + 89 SC 映射 | 1.2.0 已冻结 |
| [API-002-app.yaml](02-design/API-002-app.yaml) | App OpenAPI 3.1：138 paths / 155 ops / 155 x-api-id（x-client-headers 三端） | 2.0.0 已冻结 |
| [API-INDEX-002.csv](02-design/API-INDEX-002.csv) + [APP-TECH-README.md](02-design/APP-TECH-README.md) | App 85 SC 映射 + 技术说明 | 2.0.0 已冻结 |
| [UI-001.md](02-design/UI-001.md) | 三端设计规范统一入口、token 映射、组件清单、B4 低保真清单 | 2.0.0 已冻结 |
| [PDD-001.md](02-design/PDD-001.md) | 信息架构、关键路径、三端路由映射、页面状态矩阵 | 2.0.0 已冻结 |
| [ENUM-001.md](02-design/ENUM-001.md) | RF-03 枚举字典（27 类型 / 111 项） | 已冻结 |

### 03-quality（质量与验收）

| 文档 | 内容 | 版本/状态 |
|---|---|---|
| [bdd/BDD-001-*.feature](03-quality/bdd/) | 14 个文件、89 SC（SC-001–089，管理端） | 已冻结 |
| [bdd-app/BDD-002-*.feature](03-quality/bdd-app/) | 21 个文件、85 SC（SC-090–174），三端原生同步 | 2.0.0 已冻结 |
| [TC-001-admin.md](03-quality/TC-001-admin.md) / [TC-002-nfr.md](03-quality/TC-002-nfr.md) | TC-001–089 / TC-090–103 | 已冻结 |
| [TC-003-app.md](03-quality/TC-003-app.md) / [TC-004-app-nfr.md](03-quality/TC-004-app-nfr.md) | TC-104–188 / TC-189–194（执行方式三端化） | 2.0.0 已冻结 |
| [MATRIX-001.md](03-quality/MATRIX-001.md) + [MATRIX.csv](03-quality/MATRIX.csv) | 194 行；**通过 3（TC-089/TC-087/TC-046）/ 未执行 191** | 已冻结 |
| [TDD-001.md](03-quality/TDD-001.md) / [TDD-002-app.md](03-quality/TDD-002-app.md) | 管理端测试设计（1.0.1）/ App 三端测试设计（2.0.0） | 已冻结 |
| [DIFF-001.md](03-quality/DIFF-001.md) | 规格↔实现差集 | 草稿 |
| [check_matrix.py](03-quality/check_matrix.py) / [check_coverage.py](03-quality/check_coverage.py) | 矩阵/覆盖校验工具（docs PASS / accept FAIL） | 工具 |

### 04-delivery（提交与交付）

| 文档 | 内容 | 状态 |
|---|---|---|
| [SUBMIT-001.md](04-delivery/SUBMIT-001.md) | 提交信息、PR、CI、合并规范（2026-12-23 用户授权 CI 全绿且证据齐后可自主合并） | 已冻结 |
| [ACCEPT-001.md](04-delivery/ACCEPT-001.md) / [REL-001.md](04-delivery/REL-001.md) / [OPS-001.md](04-delivery/OPS-001.md) | 验收结论/发布回滚/运营监控模板 | 已冻结 |
| [TEST-DATA-001.md](04-delivery/TEST-DATA-001.md) | D-TD-01..11 测试数据约定（`shanliuxue_admin_test`、租户 900001 等） | 草稿 |
| [RELEASE-READINESS-001.md](04-delivery/RELEASE-READINESS-001.md) | 上线前门禁 CLN-01..09 | 草稿 |
| [SELF-VERIFY-001.md](04-delivery/SELF-VERIFY-001.md) | AI 自研自验记录（SELFCHECK）：文档盘点、`ruoyi-shlx-app` 闭环 S1–S14（学生侧选校/收藏/关注/搜索/首页）+ 老师端 TCH-001..010（含管理端实名/教师/资料变更/offer 审核）实现与自验、未做清单 + 管理端内容运营后台（服务方案/科研讲座/话题/搜索热词）+ 文件上传闭环（FILE-001/002、FILE-UPLOAD-TOKEN / FILE-PREVIEW、业务 URL 解析）+ App 内容消费闭环（服务方案 PLAN-001/002、科研讲座 LECTURE-001..003、全球案例 CASE-001..003、招生项目 PROGRAM-001..003 共 11 op）+ App 账户/协议/积分/设备补齐 S8（登录密码/找回/改密、一键登录模拟、协议列表/正文/同意留痕、关于我们、注销冷静期、他人主页、支付密码、积分概览/签到/任务领取/流水、推送设备、邀请配置 19 op） | 0.8.0 草稿 |

### 99-assets（盘点/资产/证据）

- [SOURCE-MANIFEST.csv](99-assets/SOURCE-MANIFEST.csv)（642 行）、[DESIGN-ASSET-INDEX.csv](99-assets/DESIGN-ASSET-INDEX.csv)（160 行）
- [evidence/README.md](99-assets/evidence/README.md)：EVD 命名与字段；当前 EVD-001..EVD-015（TC-089 / TC-087 / TC-046 / App 闭环 S1–S5 / App 实名审核与消息闭环 S6–S10 接口层 / 老师端入驻审核与 offer 墙资料变更 TCH-001..010 接口层 / App 学生侧选校收藏关注搜索首页 S11–S14 接口层 / 管理端内容运营后台 服务方案·科研讲座·话题·搜索热词 19 接口层 / 文件上传闭环 FILE-001/002 + FILE-UPLOAD-TOKEN / FILE-PREVIEW + 业务 URL 解析接口层 / App 内容消费闭环 服务方案·科研讲座·全球案例·招生项目 11 个 op 接口层 / App 账户协议积分设备 S8 19 个 op 接口层 / App 院校排名专业学分转化与测试 S9 19 个 op 接口层 / App 社区 S10 13 个 op 接口层 / App 汇款 S11 4 个 op 接口层 / App 商城交易 S12 17 个 op 接口层）

## 3. 当前状态（2026-12-23 升版后）

1. **基线升版已完成并经 CR 登记**：CR-003（App 技术基线 2.0.0，三端原生）、CR-004（API-001 1.2.0：209 paths/283 ops，非空唯一 x-permission 131）、CR-005（RBAC 1.2.0 / PERMISSION-MAP 0.2.0：131 F/10 M/55 C，381 授权，biz_data_scope）、CR-006（DATA-001 1.2.0 / DDL-002 0.2.0：84 NEW_SLX + 8 `slx_app_*`，base/full + 差值脚本验库通过）、CR-007（App 验收三端同步：PRD 1.1.0、BDD/TC 2.0.0）、CR-008（门禁 semver 化）、CR-009（前端依赖修复 + domutils patch）、CR-010（I1-04/I1-05 实现）。
2. **已实现并合入**：I1-01 系统参数/预约 SLA、I1-02 角色权限种子（131/381）、I1-03 字典、I1-04 后台账号（后端+前端）、I1-05 操作日志查询与留痕字段扩展；门禁 `scripts/ai-gates/run_all.sh` ALL DOC GATES PASS。
3. **未就绪**：MATRIX 通过 3 / 未执行 191（EVD-001..015）；三端工程（iOS/Android/HarmonyOS）未建；B2 `ruoyi-shlx-app` 已建并打通 55 个 `/app/**` 端点的接口层闭环（EVD-004 61 条 + EVD-005 65 条 + EVD-006 99 条 + EVD-007 107 条断言 PASS，未改 MATRIX），管理端学生实名审核 3 个端点 + 教师入驻/资料变更/offer 墙审核 7 个端点 + 内容运营后台 19 个 op（EVD-008 125 条断言 PASS）、文件上传闭环（EVD-009 63 条断言 PASS；X-Sensitive-Token 仅校验不签发）、App 内容消费闭环 11 个 op（EVD-010 108 条断言 PASS）与 App 账户/协议/积分/设备 S8 19 个 op（EVD-011 107 条断言 PASS；一键登录为模拟适配器）及 App 院校/排名/专业/学分转化/测试 S9 19 个 op（EVD-012 111 条断言 PASS）、App 社区 S10 13 个 op（EVD-013 81 条断言 PASS）与 App 汇款 S11 4 个 op（EVD-014 50 条断言 PASS）已实现；A8 OTP 签发、A9 审计日志前端页、导出申请/审批/水印骨架未实现；`accept` FAIL。**不得宣称验收通过/自主验证通过。**

## 4. 权威顺序与术语

1. 用户确认的基线（经 CR 升版）> 2. BDD 场景（验收真源）> 3. 接口契约（API-001/API-002）> 4. DATA schema > 5. SDD（001/002）> 6. PDD/UI > 7. PRD 正文。

- 冲突时先按权威顺序定位「该改哪份文档」，仍须停止并回 `CLAR-REG-001`；已冻结文档不可直接改，必须立 CR 并升版。
- 原稿（根目录 `闪留学*`）仍为业务内容真源；`shanliuxue-admin/docs/` 是重复快照（非真源）。根《闪留学品牌规范.md》《闪留学设计规范.md》V1.1：token 以 `design-tokens v2.0.0` / UI-001 2.0.0 为准。
- **术语**：旧《闪留学运营管理端技术方案与开发规格（TDD）V1.1》= 技术设计；本体系 `TDD-001`/`TDD-002` 是测试设计。
- **门禁**：本 README 的 G1–G7 = 全链路门禁；《整体规范》G0–G8 = EG0–EG8；BDD V1.1 G1–G12 = BG1–BG12。
- **已拍板关键假设**：App = 三端全部原生（iOS Swift+UIKit / Android Kotlin+Jetpack Compose / HarmonyOS ArkTS+ArkUI Stage，撤销 Flutter）；角色码 canonical 9 个；权限 131 F 点；`/api/app/*` 独立模块 `ruoyi-shlx-app`；8 张 `slx_app_*` 表；C2 年龄门禁 ≥14（14–18 默认关个性化推荐与营销，<14 不开放）；C3 列表掩码 + `X-Sensitive-Token` + 导出审批/水印/24h。

## 5. 四段闭环的最少上下文

| 环节 | 最少输入 | 现在具备？ |
|---|---|---|
| 开发 | CONST + 当前版本 PRD 的 REQ + 本任务 SC 全文 + API 片段 + US/TK + 审计/UI 规则 + DoD | 具备（基线已升版；`APP-PACKAGE-MASTER-DESIGN-001` 提供总图） |
| 对照 | 同 spec_version 的 PRD/BDD/API/SDD/任务 | 具备 |
| 验收 | MATRIX + BDD + TC + TDD + EVD 规则 | 列齐；result 多数未执行、EVD 仅 3 条 |
| 提交 | REQ/SC、测试与契约结果、PR 模板、CI | CI 已建（docs-gates/backend/frontend/dependency-review/CodeQL）；合并授权见 AGENTS §0 |

## 6. 校验（2026-12-23 实跑）

- `scripts/ai-gates/run_all.sh` → **ALL DOC GATES PASS**（含 docs-structure、coverage、matrix frozen、openapi-001/002、slx-rbac、slx-config、api-field-supplements、I1-01/I1-02/I1-03）。
- OpenAPI：API-001 **209 paths / 283 ops**；API-002 **138 paths / 155 ops**；x-api-id 全部唯一；API-INDEX 89 + 85 全覆盖。
- RBAC：种子 131 F（3001–3131）/ 10 M（3200–3209）/ 55 C（3210–3264）/ 381 授权；base 与 full 种子块字节一致；本地库 + 临时库 fresh import 验库通过。
- DDL：84 + 8 表；差值脚本幂等；`shanliuxue_admin` 已落 93 张 `slx_*`（含 8 `slx_app_*`）与字典 27/111。
- `check_coverage.py --stage docs` PASS；`--stage accept` FAIL（未执行、无 EVD）。

## 7. 版本记录

| 版本 | 日期 | 说明 |
|---|---|---|
| 0.1.0 | 2026-12-17 | 初建：六层文档（初评 6.0/20） |
| 1.0.0 | 2026-12-17 | 用户「继续」确认，冻结 29 份基线文档、36 feature、API-001/002、MATRIX 为 1.0.0 |
| 2.0.0 | 2026-12-23 | 三端全部原生 + 20 条拍板回写：全量版本表、READINESS-003 §0、CR-003..010、RBAC 131/381、DDL 84+8、新文档索引 |
| 2.1.0 | 2026-12-25 | 补 BRD-001（1.0.0）；B2 `ruoyi-shlx-app` 首个业务闭环 S1–S5（19 个 `/app/**` 端点 + 种子 SQL）落地，EVD-004 接口层自验 61 条断言 PASS；新增 SELF-VERIFY-001；修正矩阵统计为 通过 3 / 未执行 191 |
| 2.2.0 | 2026-12-27 | 追加 App 我的/身份/实名认证/消息（12 个 `/app/**` 端点，含实名提交幂等、OCR 未接入明确提示、预约与审核事件站内信）+ 管理端学生实名审核（列表/详情/审核 3 个端点，同步 cert_status 并写站内信）；EVD-005 全链路 65 条断言 PASS + DB 复核；SELF-VERIFY-001 升 0.2.0；MATRIX 仍 通过 3 / 未执行 191 |
| 2.3.0 | 2026-12-27 | 追加 App 老师端 TCH-001..010（10 个 `/app/teacher/**` 端点：概览/资料/提交审核/认证中心/实名与学历提交/offer 墙列表创建删除；已认证改资料走待审变更单）+ 管理端教师入驻审核 3 个、资料变更审核 2 个、offer 墙审核 2 个端点；EVD-006 全链路 99 条断言 PASS + DB 复核；SELF-VERIFY-001 升 0.3.0；MATRIX 仍 通过 3 / 未执行 191 |
| 2.4.0 | 2026-12-27 | 追加 App 学生侧 14 个 `/app/**` 端点：我的选校 SCHOOL-001..005（上限 20 / 档位 / 两所对比 7 维）、收藏 ME-007/008/009（六类、幂等）、关注 ME-011/014 + TEACHER-003（用户与名师、粉丝计数口径对齐）、搜索 SEARCH-001/002（热门三场景 + 综合搜索聚合）、首页 HOME-001（9 区块、双卡与金刚区按身份）；种子 S11–S14；修复 savedAt 微秒/毫秒不一致与名师 followerCount 口径 2 处缺陷；EVD-007 全链路 107 条断言 PASS + DB 复核；SELF-VERIFY-001 升 0.4.0；MATRIX 仍 通过 3 / 未执行 191 |
| 2.5.0 | 2026-12-27 | 追加管理端 App 内容运营后台 19 个 op：服务方案 SERVICE-PLAN-LIST/CREATE/GET/UPDATE/PUBLISH/OFFLINE（6）、科研讲座 LECTURE-LIST/CREATE/GET/UPDATE/PUBLISH/OFFLINE（6）、话题 TOPIC-LIST/CREATE/GET/UPDATE/RECOMMEND（5）、搜索热词 HOT-SEARCH-GET/UPDATE（2）；发布写 slx_content_version（版本递增/is_current 切换/40902 并发校验），App 首页「解决方案」入口 6↔7 项与科研讲座区块、热门搜索/首页热词随配置联动；EVD-008 全链路 125 条断言 PASS + DB 复核；SELF-VERIFY-001 升 0.5.0；MATRIX 仍 通过 3 / 未执行 191 
| 2.6.0 | 2026-12-27 | 追加文件上传闭环：本地签名存储 ShlxFileStorage（本地磁盘 `data/shlx-files` + HMAC-SHA256 短时签名 URL，替代未运行的对象存储）+ App FILE-001 `POST /app/files/upload-url`（11 种 purpose 类型/上限/敏感属性）与 FILE-002 `POST /app/files/{fileId}/complete`（READY 幂等）及 `PUT/GET /app/files/{fileId}/content` 签名直传/读取 + 管理端 FILE-UPLOAD-TOKEN `POST /shlx/files/upload-token`（500MB→70001、类型→70002）与 FILE-PREVIEW `GET /shlx/files/{id}/preview`（X-Sensitive-Token 40103、水印、slx_sensitive_access_log）+ `AppFileUrlResolver` 接入头像/院校 logo/封面/老师头像/offer 凭证/首页 coverUrl；EVD-009 全链路 63 条断言 PASS + DB 复核；SELF-VERIFY-001 升 0.6.0；MATRIX 仍 通过 3 / 未执行 191 ||
| 2.7.0 | 2026-12-28 | 追加 App 内容消费闭环 11 个 op：服务方案 PLAN-001/002（published、country/stage 筛选、priceRange 文案、详情 intro/includedServices/audienceDetail）、科研讲座 LECTURE-001..003（列表/详情 play_count+1/关联院校老师/recommendations/进度保存幂等 upsert）、全球案例 CASE-001..003（keyword/stage/country/majorDirection 筛选、作者=TeacherSummary、意向/背景 JSON、liked/followed、点赞幂等与 like_count 同步）、招生项目 PROGRAM-001..003（keyword/stage/country/universityRank 筛选、Money/acceptanceRate 口径、机构→全局客服二维码回退与直读）；种子追加 slx_institution 2101 与 slx_enrollment_project 2001/2002；EVD-010 全链路 108 条断言 PASS + DB 复核；SELF-VERIFY-001 升 0.7.0；MATRIX 仍 通过 3 / 未执行 191 |
| 2.8.0 | 2026-12-28 | 追加 App 账户/协议/积分/设备补齐 S8 19 个 op：AUTH-003 密码登录 / AUTH-004 一键登录（开发模拟适配器 mock 网关）/ AUTH-005 验证码找回密码并直接登录 / AUTH-008 改密（PBKDF2-HMAC-SHA256 哈希落库，错误码 40025/40030/40031/40032/40033）；LEGAL-001/002/003 协议列表/正文/同意留痕 + ABOUT-001 关于我们（slx_app_config_version about + 客服配置兜底）；ME-006 注销申请（7 天冷静期、所有登录路径自动撤销）、ME-010 他人主页（公开资料/关注/档案/动态/隐私字段不回显）、ME-012/013 支付密码设置/修改/短信找回；POINTS-001..004 积分概览、签到（7 日 +1/+1/+3/+6/+8/+10/+20，防重复）、每日任务领取（收藏/关注名师/选校，实时进度）、积分流水（游标/type 过滤）；MSG-005/006 推送设备注册幂等刷新与解绑；INVITE-001 邀请配置（未配置/过期/开关关闭不开放）；实现级 schema 补充 slx_app_user.login_password_hash / payment_password_hash（base/full + seed 幂等 ALTER），种子 slx_points_rule 10 行 + about 配置 1 行；EVD-011 全链路 107 条断言 PASS + DB 基线复核；SELF-VERIFY-001 升 0.8.0；DEV-BACKLOG-001 升 1.1.0；MATRIX 仍 通过 3 / 未执行 191 |