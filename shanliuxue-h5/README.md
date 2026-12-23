# 闪留学 App · 移动端 H5 原型（v0.1.0）

> 用途：先把「闪留学 App」的页面与交互快速做成可点击的 H5，供产品/设计先行调整；确认后再按三端原生规范（iOS / Android / HarmonyOS）开发。
> 本目录为独立原型工程（0.1.0），**不修改** `docs/` 中的冻结基线文档；全部数据为本地 mock，不依赖后端。

## 快速预览
```bash
cd shanliuxue-h5
python3 -m http.server 5173
# 浏览器打开 http://localhost:5173/index.html （建议用 Chrome DevTools 切 375×812 手机视口）
```
或直接打开**单文件版** `dist/index.html`（`python3 build.py` 生成，CSS/JS 已内联，图片走平台托管 URL，双击即可打开）。

- 电脑浏览器访问时自动居中为 430px 手机画布；手机访问为全屏。
- 首次进入为登录页；勾选协议后可登录 → 选择「学生 / 老师」身份进入。
- 身份可在「我的（学生用我的页 / 老师用老师我的页）」中随时切换回对方。

## 设计规范落地
- `design-tokens v2.0.0` 全量落为 CSS 变量（`css/app.css` 顶部 `:root`）：电光黄 `#FFF202`、2px 纯黑描边 + 硬阴影、页面底 `#F7F7F7`、深色卡 `#1A1A1A`、语义色（橙/蓝/青/紫/绿/红）、圆角 4/8/12/16/24/999、字号 24/18/16/14/12/11/10、间距 2/4/8/12/16/24/32。
- 品牌资产：`assets/app-icon.png`（启动图标）、`assets/xiaoshan.png`（小闪透明底）、`assets/xiaoshan-yellow.png`（小闪黄底）；均已通过 `lark-cli drive +html-image-upload` 上传为托管 URL 写进代码（本地副本保留在 `assets/` 便于替换）。

## 页面 / 路由清单
路由采用 hash 路由（`#/<path>`），壳由 `js/app.js` 提供，视图见 `js/views-core.js`（核心）、`js/views-explore.js`（院校探索）、`js/views-social.js`（圈子/我的/老师端）。

### 登录与身份
| 路由 | 页面 | 要点 |
|---|---|---|
| `#/login` | 登录 | 验证码 / 密码两个 tab；**未勾选协议点击登录会抖动 + toast 拦截**；一键登录 / 微信 / Apple（mock） |
| `#/identity` | 身份选择 | 我是学生 / 我是老师（顾问）两张卡片 |

### 学生端（5 Tab）
| 路由 | 页面 | 要点 |
|---|---|---|
| `#/student/home` | 首页 Tab | 黄色 hero + 问候 + 搜索、8 宫格功能、今日任务（录取率测试）、名校推荐横滑、全球案例、资深名师、圈子动态 |
| `#/student/college` | 院校库 Tab | 搜索 + 国家/标签 chips + 筛选弹层（学位/国家/排名/学费）、院校卡片（QS/录取率/收藏） |
| `#/student/community` | 圈子 Tab | 标签过滤、帖子列表（点赞可切换）、发帖入口 |
| `#/student/messages` | 消息 Tab | 通知 / 私聊两个 tab；未读红点 |
| `#/student/me` | 我的 Tab | 资料卡、切换身份、收藏/选校/订单计数、功能入口、退出登录 |
| `#/student/university/:id` | 院校详情 | 封面、数据条（申请数/Offer/录取率）、介绍、专业、学费/截止、收藏/加入选校/预约名师 |
| `#/student/rankings` | 排名大全 | QS 2026 排行列表（前三名高亮），点击进详情 |
| `#/student/major/:id` | 专业库详情 | 简介、相关院校、成功案例 |
| `#/student/cases` `#/student/case/:id` | 全球案例列表/详情 | 学生背景、成绩、Offer、录取院校跳转 |
| `#/student/projects` `#/student/project/:id` | 招生项目列表/详情 | 类型/截止/时长/价格/余位、立即咨询 |
| `#/student/teachers` `#/student/teacher/:id` | 资深名师列表/主页 | 年限/好评/服务人数、可约时段、预约 CTA |
| `#/student/booking/:id` | 预约咨询表单 | 姓名/手机/意向国家/院校/专业/问题描述/时段；必填校验，提交成功 toast 并回首页 |
| `#/student/lectures` `#/student/lecture/:id` | 科研讲座列表/详情 | 直播/回放标签、报名 |
| `#/student/quiz` → `#/student/quiz-result` | 录取率测试 | 5 题单选、进度条；结果页靛蓝渐变 hero + 68% + 冲刺/稳妥/保底 + 提升建议 |
| `#/student/ai` | AI 小闪 | 对话气泡、快捷问题、关键词 mock 回复（选校/文书/奖学金/语言） |
| `#/student/translate` | 翻译助手 | 源/目标语言互换、示例翻译、常用句、历史 |
| `#/student/post/:id` `#/student/post-new` | 帖子详情 / 发帖 | 点赞、评论（可追加）、发帖（选标签、写入 state） |
| `#/student/chat/:id` | 私聊 / AI 对话 | 消息流、底部输入条发送 |
| `#/student/favorites` `#/student/choices` `#/student/orders` | 我的收藏 / 选校 / 订单 | 空态引导、移除、订单 CTA |

### 老师端（4 Tab）
| 路由 | 页面 | 要点 |
|---|---|---|
| `#/teacher/home` | 老师首页 | 今日待办、三格数据、待办任务、我的学生预览、切回学生身份 |
| `#/teacher/students` | 我的学生 | 搜索 + 学生卡片（阶段/进度条/下次预约/状态）；可进学生详情 |
| `#/teacher/student/:id` | 学生详情 | 资料、进度、跟进记录（mock） |
| `#/teacher/messages` | 消息 | 复用消息列表 / 私聊 |
| `#/teacher/me` | 老师我的 | 资料卡、菜单、切换身份、退出登录 |

## 可调整点（先看这里）
1. **视觉 token**：`css/app.css` 顶部 `:root` 改一处全局生效（主色/圆角/描边/阴影）。
2. **文案与数据**：`js/data.js` 全站 mock 数据集中在一处，改校名/专业/案例/名师/帖子/订单即改即见。
3. **页面内容**：三个视图文件按模块拆分：`views-core.js`（登录/身份/首页/测试/小闪/翻译）、`views-explore.js`（院校探索）、`views-social.js`（圈子/消息/我的/老师端）；每个路由一个函数，改对应 `SLX.views['<路由>']` 即可。
4. **首页宫格**：`views-core.js` 中 `features` 数组（图标、名称、顺序、跳转）。
5. **登录拦截**：`SLX.doLogin` / `SLX.quickLogin` 中的协议校验（当前必须勾选）。
6. **品牌素材**：替换 `assets/` 下原图后，重跑 `lark-cli drive +html-image-upload --file assets/xxx.png` 并把返回 URL 替换到 `js/*.js`（或让我来做）。
7. **未接后端**：所有数据为 `localStorage` 维持的本地状态（登录、收藏、选校、点赞、发帖、预约）；接真实后端时替换为 API-002-app 接口。
8. **占位说明**：大学封面为渐变色块 + 校名首字（无真实校徽/实景图，后续可替换为图片）；AI 回复与翻译为规则/示例 mock。

## 目录结构
```
shanliuxue-h5/
├─ index.html          # 应用壳入口
├─ css/app.css         # design-tokens v2.0.0 + 组件样式
├─ js/data.js          # 全站 mock 数据
├─ js/app.js           # 状态 / hash 路由 / 图标 / 公共片段
├─ js/views-core.js    # 登录、身份、首页、录取率测试、AI 小闪、翻译
├─ js/views-explore.js # 院校库/排名/专业/案例/招生/名师/预约/讲座
├─ js/views-social.js  # 圈子/消息/我的/收藏/选校/订单/老师端
├─ assets/             # 品牌与小闪素材
├─ build.py            # 生成单文件 dist/index.html
├─ CONTRACT.md         # 视图开发契约（并行开发用）
└─ dist/index.html     # 单文件交付版（build 生成）
```