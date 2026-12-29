---
project_id: shanliuxue
doc_id: QA-REPORT-001
doc_type: QA
spec_version: 1.7.2
status: 记录中
owner: 质量保障
updated_at: 2026-12-29
changelog:
  - 1.7.2 | 2026-12-30 | 首页反馈整改（EVD-026）：按设计稿 750×3456 实测修正小兔/hero 比例（H5 与 Android 白卡上沿 154、GIF 182×104 左 -17 顶 50，洞口完整露出）；H5 双卡深色按钮标题左对齐、热门排名 QS/THE/USN 文本牌居中防裁切、案例卡首字徽标去“—”；Android 建筑底图少裁 6dp、5 宫格 weight 自适应+38dp 图标、排名牌 48dp/USN；Pixel 4 真机与 H5 390×844 复核通过
  - 1.7.1 | 2026-12-29 | 真机复验补修：Android 首页小兔 GIF 静止（ImageView.setImageResource 只出静帧，14 帧哈希全同）→ ImageDecoder+AnimatedImageDrawable.start() 循环播放；Pixel 4 复测 10 帧 10 个不同兔头/黑洞状态（EVD-025-10/11）；城市切换弹窗文案改为用户口吻
  - 1.7.0 | 2026-12-29 | Pixel 4 真机复验 EVD-025（9 张截图）：首页打字机/光标/尾巴与双卡图标、四端小兔、圈子四 Tab 真实数据、全屏发布页、详情；修复 5 项真机缺陷（Tab 滚动错位、封面跨 Tab 不一致→真实 fileId 封面+SlxCoverImage、发布页露出底部 Tab、开发口吻文案、发现新帖排序）；UI 发布闭环实测（含 #济宁同城+龙贵购物广场）后清理测试帖；Android/iOS 构建通过；MATRIX 仍 3/191
  - 1.6.0 | 2026-12-29 | 首页小闪 10.5s 打字机/光标与尾巴对齐 H5、双卡透明高清图标去 tint；四端小闪改小兔；Android 圈子上线真实发现/关注/济宁/商城四流、全屏发布（图文上传+话题+地点+草稿箱）、关注与加购闭环；后端 city_code 由「济宁·地点」推导城市；种子 6 帖+2 作者+关注关系；Android/iOS 构建成功、H5 dist 重建，接口层 EVD-025；Pixel 4 当前 ADB 断开，真机 UI 复验待补；MATRIX 仍 3/191
  - 1.5.0 | 2026-12-29 | Android 端按 H5/设计稿全量重做并通过 Pixel 4 真机逐页验收（EVD-024，24 组截图）：登录→身份→学生5Tab→帖子/评论/收藏→翻译→我的全部子页→院校库/详情→14类二级页→老师4Tab；修复帖子正文 body 字段/评论计数/订单状态中文映射；EVD-023 旧版界面不再作为设计验收依据；名师立即咨询为演示提示列为已知限制；MATRIX 仍 3/191
  - 1.4.0 | 2026-12-29 | Android 真机（Pixel 4）安装启动成功；登录页新增可编辑服务地址（默认局域网 172.16.30.94:8086）；adb reverse 连接后端完成学生真机 UI 穿测（登录/首页/探索/院校详情/圈子/消息/我的），EVD-023；iOS/HarmonyOS 运行态未测，写交互由 EVD-022 覆盖，MATRIX 仍 3/191
  - 1.3.0 | 2026-12-29 | 三端原生工程与角色穿测复验（EVD-022）：iOS/Android 构建成功、HarmonyOS 源码与静态校验完成（未编译）；学生/老师 /app/** 穿测 29/29 PASS，管理端 30 Tab E2E FAILS=0（登录前 1 条 401 记录）；阻塞项 3 部分关闭（工程已建，运行态 UI 穿测待环境），其余阻塞项不变
  - 1.2.0 | 2026-12-29 | 管理端质检修复：去除重复工作台菜单（统一 /shlx/dashboard，旧 /home 重定向）；为全部可见模块补齐测试数据（17 张空表，EVD-021），30 个 Tab 浏览器 E2E 全部有数据、0 console error；修复列字段映射空白与对象型配置 JSON 展示
  - 1.1.0 | 2026-12-29 | 阻塞项 1/2 闭环复验：H5 49 路由接真实 `/app/**`（EVD-020 9/9 真实 E2E + 106 项 Mock 回归 PASS）；管理端 Vben 6 个 `/shlx/**` 业务页真实联调（vue-tsc/build PASS，浏览器 6/6 路由 PASS，修复 zod4 登录表单崩溃）；阻塞项 1/2 标记已解决，3–6 仍阻塞上线
  - 1.0.0 | 2026-12-29 | 首次全量角色穿测与回归质检：16 个 EVD 脚本全量重跑，登记 7 项缺陷/问题（2 项产品缺陷已修复，5 项测试/数据治理问题已修复），明确上线阻塞项
---

# QA-REPORT-001 闪留学 v2.0 全量角色穿测质检报告

## 1. 结论

**接口层：通过。上线发布：未达到，存在明确阻塞项。**

- 按角色穿测（学生、教师、运营管理员、财务/审核、系统管理员）重跑 `EVD-004..EVD-019` 共 16 套真实 MySQL/Redis/8086 联调脚本，修复后全部通过（EVD-004 61、EVD-005 65、EVD-006..019 依各自汇总；EVD-019 202 断言）。
- 发现并修复 **2 个产品缺陷**、**5 个测试/数据治理问题**（详见 §2）。
- 上线阻塞项不在接口层，而在前端/端侧：H5 仍为 49 路由 Mock 原型、管理端 Vben 业务页未接 `/shlx/**`、三端原生工程未建、第三方适配器为 Mock、MATRIX 仍为通过 3 / 未执行 191。**当前不得宣称生产可发布。**

## 2. 缺陷与问题清单

| ID | 严重度 | 类型 | 现象与根因 | 修复 | 回归证据 |
| --- | --- | --- | --- | --- | --- |
| QA-001 | 高 | 产品 | 同一 App 账号重复短信登录触发踢下线时，`UserActionListener.doLogout/doKickout/doReplaced` 用管理端 StpUtil 解析 `loginType=app` 的 JWT，抛 `SaJwtException: jwt loginType 无效`，`/app/auth/sms-login` 返回 500 | `ruoyi-admin` 监听器仅处理 `login` 类型，跳过 `app`；重新打包并重启 8086 | EVD-007 107/107、EVD-005 65/65；`/tmp/ruoyi-8086.log` 无异常 |
| QA-002 | 中 | 产品 | 学生实名提交 POST 返回 `submittedAt` 为 Java 当前时间，GET 状态为 MySQL `now(3)` 落库值，毫秒级不一致（.121 vs .122） | `AppMeService` 插入/更新统一绑定同一个毫秒截断 `LocalDateTime now` | EVD-005 65/65 通过 |
| QA-003 | 高 | 测试数据 | `EVD-019` 发布/回滚用例把种子协议/录取率规则归档后仅删除测试行，未恢复原状态，导致后续 App 登录（协议失效）、录测（未发布）失败 | EVD-019 脚本快照并恢复 `slx_agreement` / `slx_rate_rule_version` 原状态；清理孤立 `slx_content_version`；重放 `shlx_app_seed.sql` 恢复基线 | EVD-004 61/61、EVD-005、EVD-007、EVD-012 111/111 |
| QA-004 | 高 | 数据基线 | 本地库种子数据不完整（缺 `数据科学` 专业 1604），且历史中断的 EVD-014 将默认收款账户置为 inactive，造成专业列表/院校名师/汇款入口级失败 | 重放幂等 `shlx_app_seed.sql`；校验默认账户 active+default、专业 4 条、协议/规则 published | EVD-012、EVD-014 50/50 |
| QA-005 | 中 | 测试数据 | 多轮 EVD 失败/通过后遗留 28 个非种子 App 用户（含 3 个已认证「王老师」），污染公开名师列表与录测报告推荐 | 按种子用户（201/202/301）清理非种子用户及其关联表；建议 CI/本地每次回归前重置种子与清测试号 | EVD-004 名师 total=2、报告推荐断言恢复 |
| QA-006 | 低 | 测试断言 | 断言与最新种子/数据漂移：功能开关 4→6、热门排名 1→2、faculty programCount 2→≥2、UNIV-008 误设墨尔本有 2 位名师、RATE-005 用 `"85"` 子串误命中雪花 recordId | 更新断言为契约语义（开关 6 项；分页改用香港大学 2 位名师；RATE-005 排除 recordId/createdAt 再检查脱敏字段） | EVD-004/005/007/012 全绿 |
| QA-007 | 低 | 测试客户端/传输 | EVD-009 过期签名 PUT 在 Python urllib 偶发 `ConnectionResetError`，curl/手工复测接口返回 40002 正常 | 测试客户端增加一次重试（不改变接口断言），建议上线前用真机/浏览器再验一次过期上传提示 | EVD-009 全量通过 |

## 3. 角色穿测范围

| 角色 | 穿测主链路 | 覆盖脚本 |
| --- | --- | --- |
| 学生（种子 13800000002 / 林同学） | 登录协议 → 首页/搜索/选校/对比/收藏 → 录取率测试与分享 → 其他测试/学分转化 → 实名 → 名师预约 → 大学讨论/社区 → 文件上传 → 积分任务/签到 → 翻译/AI → 汇款指引/提交 → 商城下单/支付/售后骨架 | EVD-004/005/007/009/011/012/013/014/015/016 |
| 教师（陈立/周岚及新入驻老师） | 入驻资料与实名/学历认证 → 管理端审核 → 公开主页/offer 墙 → 学生预约 → 老师端处理与资料变更审核 | EVD-006/010 |
| 运营管理员（admin） | 认证/看板/用户 → 内容运营（服务方案/讲座/话题/热词） → UGC 审核/申诉 → 院校/排名/专业/学分项目 → 考试/AI → 预约/线索/商品/订单/券/积分 | EVD-017/018/019/008 |
| 财务/审核员 | 收款账户配置 → 学生汇款提交 → 管理端审核/双人复核 → 提现/汇款统计 | EVD-014/019 |
| 系统管理员 | 角色/菜单权限 → 登录/敏感日志 → 导出申请/审批/水印下载 → 消息模板/推送/协议/App 配置/分析 | EVD-017/019 |

## 4. 上线阻塞项（未解决，禁止宣称可发布）

1. ~~**H5 端**：`shanliuxue-h5/` 49 路由仍使用 `window.SLX_DATA` Mock，未接真实 `/app/**`。~~ **已解决（2026-12-29，EVD-020）**：`js/api.js` + `js/api-bridge.js` 接入真实 `/app/**`，真实 E2E 9/9 PASS、49 路由真实数据渲染、Mock 回归 106 项 PASS；素材本地化 118 项。
2. ~~**管理端前端**：Vben `apps/base-web` 业务页面尚未接 `/shlx/**`。~~ **已解决（2026-12-29，EVD-020）**：`/shlx/**` 请求封装 + 6 个业务页（看板 + 5 域 30 Tab + UGC 审核）+ `mixed` 静态路由；`vue-tsc` 0 error、`pnpm build` PASS、真实浏览器管理员登录 6/6 路由 PASS；同步修复 zod4 在 Vben Form 生产构建下 `_zod` 代理崩溃。
3. **三端原生**：iOS/Android/HarmonyOS 工程未建，无法完成真机/应用商店验收。
4. **第三方适配器**：短信/一键登录/支付/推送/AI/翻译/OCR/内容安全仍 Mock（当前用固定验证码 123456 便于联调）。
5. **验收口径**：MATRIX.csv 仍 通过 3 / 未执行 191；接口层 EVD 不等于 UI/三端验收。
6. **发布工程**：需补生产配置（关闭 Swagger/Mock 验证码、HTTPS/域名、对象存储、密钥托管、备份监控）与蓝绿/回滚演练。

## 5. 复验命令

```bash
# 服务（8086）
cd shanliuxue-admin/backend && java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8086
# 回归（在仓库根，需 /tmp/pylib 的 pymysql 与 /tmp/admin_login.py）
cd /Users/wanzichanpinjingli/Desktop/shanliuxue_v2.0
for f in docs/99-assets/evidence/EVD-0*-*verify.py; do
  PYTHONPATH=/tmp/pylib:/tmp python3 "$f" || echo "FAILED $f"
done
```


## 6. 阻塞项复验记录（2026-12-29）

- EVD-020 证据：`docs/99-assets/evidence/EVD-020-H5与管理端前端真实API联调闭环.md` + `EVD-020-*.log` + `EVD-020-*.js`。
- H5：`tools/e2e-real.js` 真实后端 9/9 PASS，`tools/smoke.js`（`?mock=1`）106 项 PASS；`build.py` 产物含本地 `dist/assets/`。
- 管理端：`vue-tsc --noEmit --skipLibCheck` 0 error，`pnpm build` exit 0；Chrome Headless 真实登录逐页验证 6/6 路由，JS 异常 0。
- 结论更新：上线阻塞项 1/2 关闭；3（三端原生）、4（第三方适配器）、5（MATRIX 3/191）、6（发布工程）仍未关闭，**仍不可宣称可发布**。


## 7. 管理端体验整改（2026-12-29，EVD-021）

- 工作台重复：删除模板默认「工作台」菜单（sys_menu 7 + 角色授权 + 种子 SQL），登录默认进入 `/shlx/dashboard`，旧 `/home` 重定向；侧边栏不再出现重复入口。
- 模块无测试数据：新增 `slx_*` 17 张表演示数据（线索、评论、讨论、敏感词、举报、申诉、订单/明细/支付/发货/评价、售后、汇款、消息模板、推送任务、积分台账/调整），所有页面 Tab 均可看到真实数据并可用于审核/筛选穿测。
- 回归：`EVD-021-admin-all-tabs.log` 记录 30 Tab 全部有数据行、0 console error；`EVD-021-h5-real-e2e.log` 确认 H5 真实数据链路回归 PASS。

## 8. 三端原生工程与角色穿测复验（2026-12-29，EVD-022）

- **工程交付**：`shanliuxue-app/ios`（10 Swift + 手写 xcodeproj，`xcodebuild` BUILD SUCCEEDED）、`shanliuxue-app/android`（Kotlin+Compose 完整 Gradle 工程，离线 `assembleDebug` BUILD SUCCESSFUL，APK 6.8M）、`shanliuxue-app/harmonyos`（ArkTS+ArkUI Stage，14 个 `.ets`/2189 行，静态校验通过，本机无 DevEco/hvigor/SDK 未编译）。三端功能对齐：登录（协议勾选）→ 学生首页/老师工作台 → 探索（院校/专业/名师/搜索/详情/收藏/选校清单）→ 圈子（帖子/点赞/详情/评论）→ 消息（单条/全部已读）→ 我的（资料/积分/功能/收藏/选校/订单/切换身份/退出）。
- **角色穿测**：`shanliuxue-app/tests/roleplay_e2e.py` 真实 `/app/**` 29/29 PASS（学生 23 + 老师 5 + H5 静态入口 1）；数据往返验证（收藏/取消收藏、选校加入/清理、点赞翻转/恢复、评论/详情/消息/订单）均通过，脚本结束不残留测试互动。
- **管理员穿测**：Chrome Headless 复跑 6 页面 30 个 Tab 全部有数据、FAILS=0；侧边栏无重复「工作台」；控制台 1 条为登录前 `未登录或令牌无效` 401，登录后无功能错误。
- **阻塞项 3 状态更新**：三端原生工程已从「未建」变为「工程与源码完成；iOS/Android 构建通过、HarmonyOS 静态校验通过」，但运行态 UI 穿测受本机环境限制未执行（无 iOS simulator runtime、Android 模拟器磁盘不足且无真机、无 DevEco）。**仍不可宣称三端验收通过。**
- **其他阻塞项不变**：第三方适配器仍 Mock（短信/一键/支付/推送/AI/翻译/OCR/内容安全）；MATRIX 仍 通过 3 / 未执行 191；生产发布配置/HTTPS/对象存储/密钥托管未做。**上线发布仍未达到。**

## 9. Android 真机安装与核心页面穿测（2026-12-29，EVD-023）

- **安装**：Pixel 4 USB 已授权；`adb install -r` `Success`；`am start` 冷启动成功；包 `com.shanliuxue.app` `versionName=2.0.0`。
- **真机 UI 穿测（学生 13800000002）**：登录页 → 获取验证码 → 登录成功 → 首页（林同学、已实名通过、未读 12、积分 120、推荐院校 3）→ 探索（4 条院校）→ 墨尔本大学详情（QS #13、简介/地理/本科申请）→ 圈子（2 帖）→ 消息（12 未读）→ 我的（资料/6 项功能开关/收藏 0）全部正常渲染，无崩溃。
- **环境说明**：手机无 Wi-Fi/移动网络，使用 `adb reverse tcp:8086 tcp:8086` + `apiBase=http://127.0.0.1:8086`；代码默认仍为局域网 `http://172.16.30.94:8086`，登录页可编辑并持久化。
- **结论**：Android 真机核心页面运行态已验证；真机写交互未逐项点击（EVD-022 接口层覆盖）；iOS 无 simulator runtime、HarmonyOS 无 DevEco 未编译；`MATRIX.csv` 未改判（3/191），仍不宣称整体验收通过或可上线。


## 10. Android 按 H5/设计稿重做后的真机逐页质检（2026-12-29，EVD-024）

- **重做范围**：针对用户否定的旧版 Android 白底表单界面，按 H5 当前页面 + `闪留学 设计搞/` + `design-tokens.json`（`SlxColors`）重做 `shanliuxue-app/android` 全部界面：登录入口/一键登录弹层/手机号登录/身份 6 卡、学生 5 Tab、老师 4 Tab、院校库/院校详情、帖子详情/评论/点赞/收藏、消息、我的全部子页、14 类二级页。导入 68 个 H5 素材；详情封面换竖版高清 `ex_photo_red_hero`。
- **构建/安装**：离线 `gradle --offline assembleDebug` → `BUILD SUCCESSFUL`（APK 15M，sha256 前 16 位 `0d6a921bfdd49272`）；`adb install -r` → `Success`；Pixel 4（99071FFAZ005A9）经 `adb reverse tcp:8086 tcp:8086` 连接本机 8086。
- **真机穿测结果（PASS）**：登录入口 → 一键登录弹层 → 手机号 13800000002/123456 → 身份选「大学生」→ 首页（兔耳小闪 GIF、Hello 气泡、双卡、5 宫格、CPA banner、热门排名）→ AI 小闪发送 `hello` 收到回复且剩余字数 7865→7746 → 圈子 6 卡封面唯一 → 帖子详情正文/评论 4/收藏成功，发送评论 `Test Comment123` 落库 → 翻译页示例句翻译出结果卡 → 我的（收藏1/选校1/积分121/签到1天）→ 我的选校/订单（4 条中文状态）/实名认证/个人主页/消息全部已读（12 条红点消失）→ 院校库/墨尔本大学详情（竖版高清封面/研究生与院系 Tab）→ 14 类二级页均渲染真实接口数据（录取率/排名/专业/案例/招生/学分/我的服务/其他测试/商城/优惠券/咨询/汇款/名师/讲座入口）→ 退出 → 老师 13900000001 登录 → 4 Tab（圈子/AI小闪/我的学生/我的），我的学生 6 条、我的页陈立。
- **本轮修复缺陷**：① 帖子详情读错字段（`content` → 优先 `content`、回退 `body`）导致显示「查看详情」——已修复复验；② 评论计数不随新评论更新——改为状态维护并同步标题/底栏（复验 `评论 4`）；③ 订单状态显示英文枚举——补 `PENDING_PAYMENT/PAID/DELIVERED/SHIPPED/REFUNDED` 中文映射并复验；④ 社区收藏 404（`/favorite`）改走 `/reaction`、消息已读 PUT→POST 已在本轮前修复并在真机复验。
- **已知限制（不宣称已解决）**：名师「立即咨询」当前仅弹演示提示，未实现 H5 名师详情/真实预约表单；token 过期无刷新（401 回登录入口）；社区发帖弹窗只验证打开未实际提交；院校详情艺术生/讨论 Tab 未逐一点击；iOS/HarmonyOS 本轮未改动未复测；`MATRIX.csv` 仍 通过 3 / 未执行 191，不宣称整体验收通过或可上线。
- **证据**：`docs/99-assets/evidence/EVD-024-Android按H5重做真机穿测.md` + 24 张截图（`EVD-024-01..24`）；`shanliuxue-app/README.md`、`shanliuxue-admin/wiki/三端原生.md` 已同步。
