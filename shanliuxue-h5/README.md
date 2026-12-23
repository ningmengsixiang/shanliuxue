# 闪留学 App · 移动端 H5 原型（v0.2.0 · 按设计稿 1:1 还原）

> 用途：把「闪留学 App」的页面与交互快速做成可点击的 H5，供产品/设计先行调整；确认后再按三端原生规范（iOS / Android / HarmonyOS）开发。
> 本目录为独立原型工程，**不修改** `docs/` 中的冻结基线文档；全部数据为本地 mock，不依赖后端。
> v0.2.0 起：全部页面按 `闪留学 设计搞/` 的 750×1624 设计稿（2x，CSS 按 750/2=375px 基准）逐页 1:1 还原；图片素材由设计稿裁切后上传平台托管。

## 快速预览
```bash
cd shanliuxue-h5
python3 -m http.server 5199
# 浏览器打开 http://127.0.0.1:5199/index.html （建议 Chrome DevTools 切 375×812 手机视口）
```
- 交付版为**单文件** `dist/index.html`：`python3 build.py` 把 `index.html` 里引用的 5 个 CSS + 8 个 JS 按序内联（HTMLParser 精确替换，不用正则）；图片全部走平台托管 URL（不内联 base64）。`dist/` 已被 .gitignore 忽略，由 CI/本地 build 生成。
- 线上预览应用：doubao-html `app_17mjhq2jgz6`（覆盖发布方式见文末）。
- 冒烟：`node tools/smoke.js http://127.0.0.1:5199/index.html /tmp/shot.png` → 45 条路由、0 JS 错误、0 裂图即 `SMOKE PASS`（登录态由脚本注入）。

## 目录结构
```
shanliuxue-h5/
├─ index.html              # 应用壳入口（5 css + 8 js 引用）
├─ css/
│  ├─ app.css              # design-tokens v2.0.0 + 壳/通用组件 + 学生首页(.h2-*) + 录取率测试(.qz-*)
│  ├─ views-auth.css       # 登录 / 身份选择（.au-*）
│  ├─ views-explore.css    # 院校探索（.ex-*）
│  ├─ views-social.css     # 圈子/消息/我的/AI/翻译（.so-*）
│  └─ views-teacher.css    # 老师端（.tc-*）
├─ js/
│  ├─ data.js              # 全站 mock 数据 window.SLX_DATA
│  ├─ assets.js            # 生成文件：window.SLX_ASSETS = { 素材名: 托管URL }
│  ├─ app.js               # 状态 / hash 路由 / 图标 / tabbar / SLX.img
│  ├─ views-core.js        # 学生首页、录取率测试（引导→选校→选择成绩→正在测试→报告）、专业库简版兜底
│  ├─ views-explore.js     # 院校库/院校详情/排名/专业/案例/招生项目/名师/预约/讲座
│  ├─ views-social.js      # 圈子/消息/我的/收藏/选校/订单/AI 小闪/翻译（含学生端新增子页）
│  ├─ views-auth.js        # 登录（入口/一键/验证码/密码/忘记/重置）与身份选择（覆盖 core 同名视图）
│  └─ views-teacher.js     # 老师端 5 路由（覆盖 social 同名视图）
├─ assets/                 # 设计稿裁切素材（本地副本）+ assets/_urls/*.url 上传缓存
├─ tools/
│  ├─ upload_assets.py     # 上传 assets/* 到托管 → 写 _urls 缓存 → 生成 js/assets.js
│  └─ smoke.js             # 45 路由冒烟（headless Chrome CDP）
├─ build.py                # 生成单文件 dist/index.html
├─ CONTRACT.md             # 视图开发契约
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
- 现有约 82 项素材，全部来自设计稿裁切（校徽、头像、Banner、插画、封面、图标等），无「渐变色块+首字」占位。

## 路由清单（45 条）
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
| `#/student/community` | 5-1-1 圈子发现 | 双列瀑布流，点赞可切；`#/student/search`（5-3-1）、`#/student/city`（5-2-1）、`#/student/topic`（5-5-1） |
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

### 老师端（4 Tab：首页 / 学生 / 消息 / 我的；`views-teacher.js`）
| 路由 | 设计稿 | 说明 |
|---|---|---|
| `#/teacher/home` | 7-1-1 未认证（插画+去认证）/ 7-2-1 已认证发现流 | 双态（`state.teacherVerified === false` 显示未认证；默认已认证） |
| `#/teacher/students` `#/teacher/student/:id` | 无独立稿（沿用同一设计语言） | 学生列表（搜索/三格统计/进度）；学生详情 + 跟进时间线 |
| `#/teacher/messages` | 无独立稿 | 由老师学生派生会话 |
| `#/teacher/me` | 7-5-1 老师我的（+ 7-5-4/7-5-5/7-5-7/7-1-2/7-1-3 浮层） | 资料/认证中心/实名/基本资料浮层；切换回学生身份 / 退出登录 |

## 可调整点
1. **视觉 token**：`css/app.css` 顶部 `:root`。
2. **文案与数据**：`js/data.js` 全站 mock；各视图文件内另有少量与设计稿逐字对齐的常量（如首页 h2-*、测试报告、老师端）。
3. **样式隔离**：每个模块独立 css 文件 + 类名前缀（au-/ex-/so-/tc-/h2-/qz-），互不覆盖；`app.css` 只放壳与首页/测试。
4. **素材**：替换 `assets/x.png` 后 `python3 tools/upload_assets.py --force --only x`，无需改代码。
5. **老师端认证默认态**：`views-teacher.js` 中 `state.teacherVerified === false` 才显示未认证引导；需要默认引导页把判断改成 `=== true`。
6. **未接后端**：登录态/收藏/选校/点赞/发帖/预约/测试进度等存在 `localStorage`（key `slx_h5_state_v1`），接 API-002-app 时替换为接口即可。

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
