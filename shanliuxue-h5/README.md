# 闪留学 App · 移动端 H5 原型（v0.4.0 · DEMO READY 全站规范与可演示交互）

> 用途：把「闪留学 App」的页面与交互快速做成可点击的 H5，供产品/设计先行调整；确认后再按三端原生规范（iOS / Android / HarmonyOS）开发。
> 本目录为独立原型工程，**不修改** `docs/` 中的冻结基线文档；全部数据为本地 mock，不依赖后端。
> v0.2.0 起：全部页面按 `闪留学 设计搞/` 的 750×1624 设计稿（2x，CSS 按 750/2=375px 基准）逐页 1:1 还原；图片素材由设计稿裁切后上传平台托管。
> v0.4.0（2026-12-24）：全站 **DEMO READY** 打磨（分支 `feat/h5-demo-polish`）：49 条路由逐页规范统一、全部「演示 toast」占位入口替换为真实可演示交互（院校搜索/筛选/对比/录取率测算、三榜、专业全局搜索、项目报名下单、名师预约、讲座预约回放、学历/移民评估、圈子搜索/发帖/评论、聊天自动回复、AI 问答、翻译、签到、订单支付、老师端认证与教学助手等）；`views-social.js` 拆出 `views-social-me.js`（我的/消息/AI/翻译）；公共层 `app.js/app.css` 新增 toast/confirm/sheet/modal/empty/loading、滚动记忆、重置演示数据；新增 `tools/audit.js` 全站 headless 审计与 `DEMO-GUIDE.md` 演示说明；smoke 扩展至 49 路由 + 老师端 28 条 + 全站交互 29 条。详见 `DEMO-GUIDE.md`。
> v0.3.0（2026-12-24）：老师端按设计稿 7-1-1/7-2-1/7-3-1 改为 4 Tab「圈子 / AI小闪 / 我的学生 / 我的」；新增未认证引导 → 去认证（基本资料 → 实名 → 活体 → 提交成功 → 已认证）与「预览身份」演示开关；为设计原缺的「我的学生」（DT-GAP-01，REQ-APP-085 / SC-174）**先出 9 张设计稿**（`reports/design-drafts/`）再按稿实现纯前端 Mock 交互（列表筛选/详情/接受/拒绝含原因弹层/标记完成/联系学生/24h 提示，localStorage 持久化）。纯前端 mock，不接后端。

## 快速预览
```bash
cd shanliuxue-h5
python3 -m http.server 5199
# 浏览器打开 http://127.0.0.1:5199/index.html （建议 Chrome DevTools 切 375×812 手机视口）
```
- 交付版为**单文件** `dist/index.html`：`python3 build.py` 把 `index.html` 里引用的 6 个 CSS + 9 个 JS 按序内联（HTMLParser 精确替换，不用正则）；图片全部走平台托管 URL（不内联 base64）。`dist/` 已被 .gitignore 忽略，由 CI/本地 build 生成。
- 线上预览应用：doubao-html `app_17mjhq2jgz6`（覆盖发布方式见文末）。
- 冒烟：`rm -rf /tmp/slx-h5-chrome-profile && node tools/smoke.js http://127.0.0.1:5199/index.html /tmp/shot.png` → **49** 条路由 + 老师端 28 条断言（身份分流 / 4 Tab / 未认证引导 / 认证流程 / 预览开关 / 我的学生全链路含 localStorage 持久化）+ 全站交互 29 条断言（登录 / 首页 / 探索 / 圈子 / 订单支付 / 聊天 / AI / 翻译 / 持久化 / 重置），0 JS 错误、0 裂图即 `SMOKE PASS`。
- 全站审计：`node tools/audit.js --port 9904 --shots /tmp/slx-audit-final --json out.json` → 49 路由 × 2 视口（390×844 / 375×812）逐页检查渲染/空页/undefined/NaN/裂图/溢出/越界/JS error/「演示」占位入口，**外加图片/图标专项断言 A–F**（见 §图片/图标规范），`AUDIT PASS`（A–F 全 0）即通过；`--json` 输出逐路由明细。
- 演示说明：见 `DEMO-GUIDE.md`（演示账号、动线、路由清单、重置方法、已知边界）。

## 目录结构
```
shanliuxue-h5/
├─ index.html              # 应用壳入口（6 css + 9 js 引用）
├─ css/
│  ├─ app.css              # design-tokens v2.0.0 + 壳/通用组件 + 学生首页(.h2-*) + 录取率测试(.qz-*)
│  ├─ views-auth.css       # 登录 / 身份选择（.au-*）
│  ├─ views-explore.css    # 院校探索（.ex-*）
│  ├─ views-social.css     # 圈子/社区（.so-*）
│  ├─ views-social-me.css  # 我的/消息/订单/AI/翻译（.mc-*）
│  ├─ views-teacher.css    # 老师端（.tc-*）：4 Tab / 未认证引导 / 认证流程 / 我的
│  └─ views-teacher-students.css  # 我的学生（.ts-*）
├─ js/
│  ├─ data.js              # 全站 mock 数据 window.SLX_DATA
│  ├─ assets.js            # 生成文件：window.SLX_ASSETS = { 素材名: 托管URL }
│  ├─ app.js               # 状态 / hash 路由 / 图标 / tabbar / SLX.img
│  ├─ views-core.js        # 学生首页、录取率测试（引导→选校→选择成绩→正在测试→报告）、专业库简版兜底
│  ├─ views-explore.js     # 院校库/院校详情/排名/专业/案例/招生项目/名师/预约/讲座
│  ├─ views-social.js      # 圈子/社区：community/search/city/topic/topic/:id/post/:id/post-new（导出 SLX.so）
│  ├─ views-social-me.js   # 我的/消息/通知/聊天/个人页/收藏/选校/订单/AI 小闪/翻译
│  ├─ views-auth.js        # 登录（入口/一键/验证码/密码/忘记/重置）与身份选择（覆盖 core 同名视图）
│  ├─ views-teacher.js     # 老师端路由：home(圈子)/ai(AI小闪)/me/student/student/:id/messages/chat/:id + 认证浮层
│  └─ views-teacher-students.js   # 我的学生（覆盖 teacher/students + 新增 teacher/appt/:id）
├─ assets/                 # 设计稿裁切素材（本地副本）+ assets/_urls/*.url 上传缓存
├─ tools/
│  ├─ upload_assets.py     # 上传 assets/* 到托管 → 写 _urls 缓存 → 生成 js/assets.js
│  ├─ audit.js             # 全站审计：49 路由 × 2 视口 渲染/空页/溢出/裂图/JS error/占位入口（可出截图）
│  └─ smoke.js             # 49 路由 + 老师端 + 全站交互链路冒烟（headless Chrome CDP）
├─ reports/
│  ├─ design-drafts/       # 「我的学生」DT-GAP-01 设计稿 9 张 PNG（750×1624）+ 总览 + src/ + README
│  ├─ design-compare/      # 设计稿 vs 实现对比图（01~16）
│  ├─ h5-icon-audit/       # 图片/图标专项：before/（修复前 49 张）after/（修复后 49 张）compare/（16 页前后对比）audit-after.json
│  └─ h5-polish/           # 上一轮 DEMO READY 打磨协作简报（BRIEF.md）
├─ build.py                # 生成单文件 dist/index.html
├─ CONTRACT.md             # 视图开发契约
├─ DEMO-GUIDE.md           # 演示说明（账号/动线/路由/重置/边界）
└─ dist/index.html         # 构建产物（gitignore）
```

## 设计规范落地
- `design-tokens v2.0.0` → `css/app.css` 顶部 `:root`：电光黄 `--yellow #FFF202`、首页 hero 黄 `--yellow-hero #FFF321`、2px 纯黑描边 + 硬阴影、深色卡 `--dark #1A1A1A`、语义色（橙/蓝/青/紫/绿/红）、圆角 4/8/12/16/24/999。
- 布局基准 375px（= 设计稿 750px ÷ 2），电脑浏览器居中 430px 画布。
- 品牌素材：`app-icon`（启动图标）、`xiaoshan` / `xiaoshan-yellow`（小闪）、`xiaoshan-peek`（首页 hero 小闪「躲猫猫」无缝循环 GIF：360×203 / 64 色 / 75 帧 @140ms / 约 0.8MB，底色已统一为 `#FFF321`，自动播放循环）。

## 素材管线（新增素材必须走这条）
1. 用 PIL 从 `闪留学 设计搞/*.png` 裁切（2x 设计 px）→ `assets/<前缀>-xxx.png`（前缀按模块：auth- / ex- / so- / tc- / quiz- / home- / tab- / school- / ico-）。
2. `python3 tools/upload_assets.py --only name1,name2`（`--force` 重传同名已改图；不带参数上传全部缺失项）。脚本会 `lark-cli drive +html-image-upload` 上传、把 URL 缓存到 `assets/_urls/<name>.url`、重新扫描生成 `js/assets.js`。
3. 视图里写 `<img src="${SLX.img('name')}">`。**禁止** base64、`assets/` 相对路径、外链图床。
- 现有约 118 项素材（设计稿裁切 + 本轮重裁 5 枚真校徽 + 生成 30 张实体封面），无「裂图/空 src」，详见下节。

## 图片/图标规范（2026-12-24 起，全站强制）
> 由 `js/app.js` 的 4 个公共 helper + `css/app.css` 统一产出，**禁止**在视图里手写校徽/老师头像/排名徽章/讲座封面的 `<img>` 或硬编码素材名；`tools/audit.js` 的 A–F 断言会在任一页违规时 FAIL。

| 实体 | Helper | 素材与规则 |
| --- | --- | --- |
| 院校校徽 | `SLX.uniLogo(u, cls)` | `u` 可传校对象或 uid。真校徽仅 5 枚（`SLX.UNI_LOGOS`）：u6 范德堡 `uni-vanderbilt`、u101 布里斯托 `uni-bristol`、u102 卡尔加里 `uni-calgary`、u14 萨塞克斯 `uni-sussex`、u15 林肯 `uni-lincoln`（96×96 RGBA 白盘圆形，徽章最大边占 78%）；其余校 `SLX.UNI_MARKS`（u1 HAR / u2 MIT / u3 OXF / u4 STA / u5 NUS / u7 SYD / u8 UOT / u9 HKU / u10 LSE / u11 ICL / u12 MEL / u13 COL，未知→「校」）输出品牌字母徽章。**禁止别校 logo 顶替、禁止循环套用**；输出带 `data-uni / data-logo=real|mono / data-asset|data-mark / role / aria-label` |
| 名师头像 | `SLX.teacherAvatar(t, cls)` | t1 陈墨=`quiz-teacher` 真人头像（`data-logo=real data-asset=quiz-teacher`）；t2–t6=各自 `t.color` 底 + 姓氏首字 SVG（`data-mark`）。同一老师全站（列表/详情/资料/预约/讲座/订单/消息/聊天/咨询记录）必须同一标识 |
| 排名徽章 | `SLX.rankPlate(o, cls)` | CSS 文本牌 `.rk-plate`：`\.rk-qs` 橙 / `.rk-the` 蓝 / `.rk-usn` 绿，48×48 圆角 12 白字粗体，**不带年份**；`data-rank` 值为 `qs|the|usn`。旧 `home-rank-badge` / `ex-the-logo` / 渐变+年份徽章已废弃 |
| 讲座封面 | `SLX.lectureCover(l)` | l1–l6 → `cover-lecture-1..6`（未映射回落 `home-lecture`）。6 张封面互不相同，无烤死观看数/时长 |
| 圈子帖子/话题/老师端 feed | 直接 `SLX.img('cover-…')` | so1–so10→`cover-post-1..10`；data.js 种子 po1–po5→`cover-post-11..15`；话题 t2/t3/t4→`cover-topic-2/3/4`（t1 保留烘焙头图 `so-topic-bg`）；老师端 tf1–tf6→`cover-feed-1..6` |

- 几何规范：图标+文案的 `inline-flex` 行垂直中心偏差 ≤1px（审计 C：>1.25px FAIL）；tabbar 图标/文案水平居中偏差 ≤1px、图标高 26±2px、学生 5 Tab / 老师 4 Tab（D）；`object-fit:fill` 时宽高比偏差 >8% 判拉伸、自然宽 <200px 被放大 >2.5× 判小图放大（B）；列表 ≥3 项共用一个 src 的大图（面积 ≥1600px²）判重复（E）；同页 6 张讲座 / 15 条帖子 / 6 条 feed 封面必须唯一（F）。
- 校徽重裁：从设计稿像素检测包围盒（vanderbilt 首页 (58,1926,158,2022)、bristol (300,1938,420,2000)、calgary (565,1930,664,2020)、sussex 院校库 (40,1035,155,1136)、lincoln (38,1352,150,1472)），trim 阈值 `min(通道)<200`，按最大边 74.9px 缩放居中进 96×96 RGBA 白盘，外圈透明。
- 已知限制：院校详情图集/hero 的 3 张通用校园照（`ex-photo-red` / `ex-photo-glass` / `ex-campus-clean`）与咨询/订单等通用业务插画为 illustrative 素材，非各校/各实体声明式照片。

## 路由清单（49 条）
### 登录 / 身份（`views-auth.js`）
| 路由 | 对应对设计稿 | 说明 |
|---|---|---|
| `#/login` | 1-1-1 登录入口 / 1-1-2 一键登录 / 1-1-3 验证码 / 1-1-4 密码 / 1-2-1 忘记 / 1-2-2 重置 | `mode=entry/quick/code/pwd/forgot/reset`；未勾协议点登录 → 抖动 + toast 拦截；一键/验证码/密码/重置全链路可走 |
| `#/identity` | 身份选择（默认 / 选中两态） | 6 类身份 3×2 宫格；高中/大学/留学生/在职/其他 → 学生端，教育从业者 → 老师端 |

### 学生端（5 Tab：首页 / AI小闪 / 圈子 / 翻译 / 我的；Tab 图标为设计稿图片）
| 路由 | 设计稿 | 说明 |
|---|---|---|
| `#/student/home` | 2-1-1 首页长图 | 黄 hero + 小闪 GIF 探出 + 黑描边白气泡（头像徽章 10w+）；白面板：综合搜索 + 聊天气泡、院校库/学分转化两张大卡、5 宫格（录取率测试/排名大全/专业库/全球案例/招生项目）、考虫 CPA Banner、热门排名 3 卡、热门院校 3 卡（真校徽）、推荐案例大卡、科研讲座 2×2 |
| `#/student/quiz` → `#/student/quiz-result` | 2-11-1~5 | 引导 → 选择院校 → 选择成绩（本科/硕士、IELTS/TOEFL 切换）→ 正在测试 85% 环 → 录取率测试报告（3 张白卡 + 名师推荐 3 行） |
| `#/student/ai` | 3-1-1 / 3-1-2 | 黄头 + 白欢迎卡 + 猜你想问 + AI 推荐学校；对话态可发送 |
| `#/student/translate` | 4-1-1 / 4-1-2 / 4-1-3 | 翻译首页 + 选择语言弹层 + 结果页（复制/喇叭/相机/对话） |
| `#/student/community` | 5-1-1 圈子发现 | Tab（商城/关注/发现/济宁）+ 双列瀑布流，点赞/收藏即时生效；`#/student/search`（5-3-1）、`#/student/city`（5-2-1）、`#/student/topic`（5-5-1）、`#/student/topic/:id`（话题详情） |
| `#/student/post/:id` `#/student/post-new` | 5-1-2 详情 / 5-4-1~2 发布 | 详情含评论；发布可写标题/正文/标签/选图（写 state.postsExtra） |
| `#/student/messages` `#/student/notices` `#/student/chat/:id` | 2-9-1 消息/通知 / 暂无消息 | 服务通知 + 客服消息 + 空态插画；会话详情可发送 |
| `#/student/me` `#/student/profile` `#/student/favorites` `#/student/choices` `#/student/orders` `#/student/consult` | 6-1-1 我的 / 收藏 / 选校 / 订单 / 咨询记录 | 淡黄头 + 头像认证 + 四宫格 + 黑积分条 + 4 服务（我的服务/录取率测试/其他测试/学分转化）+ 列表；切换老师端 / 退出登录 |
| `#/student/majors` `#/student/major/:id` | 2-4-1 / 2-4-2 | 专业库（双评估卡 + 分类）；详情 4 Tab |
| `#/student/college` `#/student/university/:id` | 2-2-3~6 | 三段筛选 + 筛选弹层；详情=校园头图+白圆校徽+四宫格+双排名条+图集+6 Tab |
| `#/student/rankings` `#/student/ranking/:id` `#/student/rank-intro` | 2-3-1~3 | 榜单列表 / 榜单 Top / 排行简介 |
| `#/student/cases` `#/student/case/:id` | 2-5-1 / 2-5-2 | 全球案例 / 案例详情 |
| `#/student/projects` `#/student/project/:id` | 2-6-1 / 2-6-2 | 招生项目 / 详情（客服贴纸 + 二维码弹层） |
| `#/student/teachers` `#/student/teacher/:id` `#/student/teacher-info/:id` | 2-7-1~3 | 资深名师 / 主页 / 基本资料 |
| `#/student/booking/:id` `#/student/booking-picker/:id` | 2-7-4 预约 | 预约表单 / 国家·学位·年级·院校选择页 |

### 老师端（4 Tab：圈子 / AI小闪 / 我的学生 / 我的；Tab 图标为设计稿图片，`views-teacher.js` + `views-teacher-students.js`）
| 路由 | 设计稿 | 说明 |
|---|---|---|
| `#/teacher/home`（Tab 圈子） | 7-1-1 未认证（`未提交资料.png`）/ 7-2-1 已认证发现流 | 未认证：插画 +「您还为进行认证！」+ 黄色「去认证」；已认证：关注/发现/济宁 feed + 双列卡片 + 点赞 |
| `#/teacher/ai`（Tab AI小闪） | 7-1-1 未提交资料-2（未认证）/ 7-3-1（已认证） | 未认证：「敬请期待...」灯泡插画；已认证：复用 AI 小闪页（AI小闪问问 / 猜你想问 / AI 推荐学校），页内跳学生端的入口改为演示 toast |
| `#/teacher/students`（Tab 我的学生） | 设计原缺 → 本轮出稿 `reports/design-drafts/01~04、09` | 未认证=引导页；已认证=我的学生列表：头部（N 条待处理）+ 搜索 + 三格统计 + 4 个筛选 chips（待处理/已接受/已完成/已拒绝）+ 卡片（倒计时 / 联系学生 / 标记完成 / 重新处理 / 拒绝原因条）+ 空态 |
| `#/teacher/appt/:id` | `reports/design-drafts/05~08` | 预约详情：学生卡 + 状态提示条（24h 响应提示 / 已接受 / 已完成 / 已拒绝原因）+ 12 项预约表单 + 情况说明 + 处理进度步骤条 + 底部操作（拒绝/接受预约、联系学生/标记完成、重新处理） |
| `#/teacher/me`（Tab 我的） | 7-5-1 老师我的（+ 7-5-4/7-5-5/7-5-7/7-1-2/7-1-3 浮层） | 资料/认证中心（已认证/去认证胶囊）/实名/基本资料浮层；**「原型演示 · 预览身份」开关：未认证引导 / 已认证**；切换回学生身份 / 退出登录 |
| `#/teacher/student/:id` `#/teacher/messages` `#/teacher/chat/:id` | 无独立稿（沿用同一设计语言） | 学生档案（搜索/进度/跟进时间线）；消息列表与会话详情（入口：我的页右上角消息图标） |

**老师端认证流程（纯前端演示）**：未认证引导「去认证」→ 7-1-2 基本资料 → 7-1-3 实名认证（身份证正反 + 姓名/证件号/有效期）→ 老师活体认证（PRD Q15：眨眼/张嘴/摇头提示 + 1.8s 模拟检测）→ 提交成功页（OCR 已通过 / 活体已通过 / 已认证）→「进入老师端」→ `state.teacherVerified = true` 落盘 → 圈子 feed；`我的` 页「预览身份」开关可随时在两种状态间切换（默认 `teacherVerified=false` 未认证引导）。

**「我的学生」Mock（REQ-APP-085 / SC-174）**：单一数据源 `SLX.state.tcAppts`（7 条种子 a1–a7，3 待处理 / 2 已接受 / 1 已完成 / 1 已拒绝，首次访问深拷贝写入 localStorage）；接受/拒绝（4 个常见原因 chips 多选 + 补充说明 ≤100 字，空原因拦截）/标记完成/重新处理/联系学生（私信→消息页、电话 toast）/重置演示数据；列表、详情、统计与 chips 计数由同一数据源实时派生（操作后学生状态即时同步）。

## 可调整点
1. **视觉 token**：`css/app.css` 顶部 `:root`。
2. **文案与数据**：`js/data.js` 全站 mock；各视图文件内另有少量与设计稿逐字对齐的常量（如首页 h2-*、测试报告、老师端）。
3. **样式隔离**：每个模块独立 css 文件 + 类名前缀（au-/ex-/so-/tc-/h2-/qz-），互不覆盖；`app.css` 只放壳与首页/测试。
4. **素材**：替换 `assets/x.png` 后 `python3 tools/upload_assets.py --force --only x`，无需改代码。
5. **老师端认证默认态 / 预览开关**：默认 `teacherVerified=false`（未认证引导）；「我的」页「原型演示 · 预览身份」开关（`SLX.tcSetVerified(true/false)`）或 `localStorage.slx_h5_state_v1.teacherVerified` 可切换；认证流程最后一屏「进入老师端」也会置为已认证。
6. **我的学生演示数据**：`SLX.state.tcAppts` 可在「我的」页「预览身份」卡片里的「重置演示数据」按钮（或控制台 `SLX.tcResetAppts()`）恢复 7 条种子；`SLX.tmp.tcStuTab` 为列表当前筛选（默认待处理）。
7. **未接后端**：登录态/收藏/选校/点赞/发帖/预约/测试进度/老师认证态/我的学生预约单等存在 `localStorage`（key `slx_h5_state_v1`），接 API-002-app 时替换为接口即可。

## 发布（覆盖同一在线应用）
```bash
python3 build.py
cd dist && lark-cli apps +deploy --file-path ./index.html --app-id app_17mjhq2jgz6
# 返回 release_id 后用 lark-cli apps +release-get --app-id app_17mjhq2jgz6 --release-id <id> 轮询到 finished
```

## 版本记录
| 版本 | 日期 | 说明 |
|---|---|---|
| 0.1.0 | 2026-12-23 | 首版 34 路由原型（PR #53） |
| 0.2.0 | 2026-12-23 | 按 `闪留学 设计搞/` 全站 1:1 还原：首页 v2（小闪 GIF hero/真图素材/5 Tab 图片图标）、登录身份、院校探索、圈子我的 AI 翻译、老师端；拆分 css/js 视图文件；素材上传管线；45 路由冒烟通过 |
| 0.3.0 | 2026-12-24 | 老师端 v3：4 Tab（圈子/AI小闪/我的学生/我的）+ 未认证三态引导 + 认证流程（基本资料→实名→活体→提交成功）+ 预览身份开关；「我的学生」设计稿 9 张（`reports/design-drafts/`）+ Mock 交互（筛选/详情/接受/拒绝含原因/标记完成/联系/24h 提示/localStorage）；新增 `tab-student.png`（裁自 7-1-1）、修复 `tab-me*.png` 残边与透明底、`tc-wait-illust.png` 去白底；smoke 扩展至 47 路由 + 28 条老师端断言；对比图 06~16 |
| 0.4.0 | 2026-12-24 | DEMO READY 全站打磨：49 路由（新增 `student/topic/:id`、`teacher/chat/:id`）；全站占位 toast 入口归零，全部接真实可演示交互（探索/圈子/我的·AI·翻译/登录首页测验/老师端五模块）；`views-social.js` 拆分出 `views-social-me.js` + `views-social-me.css`；`app.js`/`app.css` 公共层（toast/confirm/sheet/modal/empty/loading、滚动记忆、resetDemoData）；新增 `tools/audit.js`、`DEMO-GUIDE.md`、`reports/h5-polish/BRIEF.md`；smoke 扩展至 49 路由 + 老师端 28 条 + 全站交互 29 条 |
| 0.5.0 | 2026-12-24 | **图片/图标规范专项**（分支 `fix/h5-image-icon-audit`）：① 校徽显式唯一映射 `SLX.uniLogo`（5 枚重裁真校徽 `uni-*` 96×96 透明圆徽 + 13 校字母徽章 `SLX.UNI_MARKS`），删除 `LOGO_SEQ` 循环套用与全部 `school-*`/`ex-logo-*` 旧素材引用；② 排名徽章统一为 CSS 文本牌 `SLX.rankPlate`（QS 橙/THE 蓝/USN 绿，无年份），修排名筛选栏换行；③ 名师头像 `SLX.teacherAvatar`（t1 真人、t2–t6 主题色姓氏徽章）；④ 新增 30 张实体封面 `cover-lecture-1..6 / cover-feed-1..6 / cover-post-1..15 / cover-topic-2..4`（1200×750 JPEG 约 125KB/张，替换 82MB 源图），讲座/圈子/老师端 feed 封面全部唯一，`SLX.lectureCover` 映射；⑤ `quiz-planet` 透明化；⑥ 5 处 `media.doubao.com` 硬编码清零；⑦ 订单/收藏/选校/咨询记录/消息/聊天头像与院校对齐实体；⑧ 身份 6 图标统一 48×48；⑨ 案例 promo 图文不再重叠、讲座讲师名不再竖排；⑩ `tools/audit.js` 扩展 A–F 图片断言 + 裂图忽略视口外 lazy 图、等待放宽至 8s；⑪ 文档新增「图片/图标规范」章节 |
| 0.3.1 | 2026-12-24 | 学生首页胶囊 `.h2-pill` 文案「10w+留学生都在用」加打字机动效：小闪 GIF 弹出后延迟 0.42s 从左到右逐字显现（72ms/字），各字占位固定不改胶囊/气泡尺寸；动画周期 10.5s 与小闪 GIF 无缝循环同步重放；每次进入首页重新播放；光标仅打字窗口闪烁后隐藏；`prefers-reduced-motion` 直接完整显示（`js/views-core.js` `.h2-typed`、`css/app.css` `h2CharIn`/`h2Caret`） |

## 真实 API 联调与自动化（2026-12-29 增补）

> 上述历史章节保留原型阶段说明；本轮已完成 49 路由接入真实 `/app/**` 后端，默认走真实 API，`?mock=1` 退回纯 Mock 演示。

- **入口加载顺序**：`data.js` → `api.js` → 各 view 脚本 → `api-bridge.js`；`app.js` 首次渲染等待 `window.SLX_API_READY` 完成。
- **`js/api.js`**：`/app/**` 客户端（`clientid: e5cd7e4891bf95d1d19206ce24a7b32e`，token 存 `localStorage.slx_api_auth_v1`，默认 `http://127.0.0.1:8086`，可用 `?api=` 或 `window.SLX_API_BASE` 覆盖）。
- **`js/api-bridge.js`**：真实短信/密码登录；登录后并行水合 `/app/me/summary`、院校/专业/案例/招生项目/名师/讲座/帖子/排行/消息/订单/收藏/选校/老师端数据到 `window.SLX_DATA`；收藏（`/app/me/collections`）、选校（`/app/me/school-list`）、社区点赞（`/app/community/posts/{id}/reaction`）走真实写接口；`?mock=1` 跳过桥接。
- **素材本地化**：`js/assets.js` 118 项素材改映射本地 `assets/*`（替代失效远程链接）；`build.py` 构建时复制 `assets/` 到 `dist/assets/`，离线可用。
- **运行**：后端在 127.0.0.1:8086 运行时 `python3 -m http.server 5199`，打开 `http://127.0.0.1:5199/index.html`（真实）或 `?mock=1`（Mock）；种子账号手机 `13800000002`、验证码 `123456`。
- **测试**：`node tools/e2e-real.js` → 真实后端 9/9 断言 PASS（登录/水合/收藏/选校/点赞/49 路由渲染/0 JS 异常）；`node tools/smoke.js` → 默认 `?mock=1` 106 项 PASS。
- **证据**：`../docs/99-assets/evidence/EVD-020-H5与管理端前端真实API联调闭环.md`。
