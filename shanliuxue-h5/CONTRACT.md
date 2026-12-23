# 闪留学 H5 · 视图开发契约（供并行视图文件遵循）

工程根：`shanliuxue-h5/`（独立原型，0.1.0，仅 mock 数据、无后端）。

## 文件结构
- `index.html` 应用壳（主控维护）
- `css/app.css` 设计系统（design-tokens v2.0.0；**禁止新增外链字体/CDN/框架**）
- `js/data.js` 全站 mock 数据（`window.SLX_DATA`，只读，不要改字段名）
- `js/app.js` 壳：状态/路由/图标/公共片段（`window.SLX`）
- `js/views-core.js`（主控）登录/身份选择/学生首页/AI 小闪/翻译/录取率测试
- `js/views-explore.js`（Agent A）院校库/排名/专业/案例/招生/名师/预约
- `js/views-social.js`（Agent B）圈子/消息/我的/子页/老师端
- `build.py` 把 CSS/JS/图片内联为单文件 `dist/index.html`（主控维护）

## 视图注册（必需写法）
```js
(function(){
  const { icon, iconFill, esc, nav, go, back, toast, uid, mid, state, save, fav, isFav, choice, isChoice, like, uniCover, toast } = SLX;
  SLX.views['student/college'] = function(params){ return `...html...`; };
  SLX.views['student/university/:id'] = function(params){ const u = SLX.uid(params.id); ... };
})();
```
- 每个视图返回 **一段 HTML 字符串**；不要调用 `SLX.render()`；不要自己渲染 tabbar（壳自动加，规则：`student/{home,college,community,messages,me}` 与 `teacher/{home,students,messages,me}` 自动显示对应 tabbar）。
- 带参数路由用 `:id` 后缀（例如 `student/university/:id`），参数从 `params.id` 取。
- 页面跳转：`SLX.go('student/university/u1')`（不带 `#/`），返回：`SLX.back()`；也可以直接写 `<a href="#/student/university/u1">`。
- 事件处理：**全部用内联 `onclick="..."`/`oninput="..."` 调用全局函数**（如 `onclick="SLX.go('...')"`）。若需自定义回调，挂到 `window.SLX.<name>` 或文件内定义的全局函数（挂在 `SLX` 上优先），不要在字符串里用闭包。
- 需要跨视图传参可写 `SLX.tmp = {...}`。
- 每个非 tab 页面必须自己输出顶部导航：`${SLX.nav('标题')}`（深色页可 `SLX.nav('标题',{dark:true})`）；tab 页（home/college/community/messages/me/students）不需要顶部返回栏，可自绘标题区。
- 安全：所有动态文本经过 `SLX.esc()`；禁止 `<script>` 标签在视图内；不要使用外部 URL。
- 样式只用 `css/app.css` 已有类 + 内联 `style`（仅限一次性尺寸/颜色；**颜色必须用 token 变量** `var(--yellow)` 等，不写裸色值，除大学封面渐变数据 `u.color`）。
- 图片：仅可用 `assets/xiaoshan.png`（小闪）、`assets/xiaoshan-yellow.png`（小闪黄底）、`assets/app-icon.png`。写 `src="assets/xiaoshan.png"` 即可（build 时内联）。
- 学号/手机号等合规：使用 mock 数据，不写真实个人信息。

## 可用 API（SLX 全局）
- `SLX.icon(name, size)`：线性图标；`SLX.iconFill(name,size)`：实心。可用 name：
  `home school chat message user users back right down search heart star plus send ai translate calendar filter check close more bell fire trophy book play edit camera pin phone lock clock gift graph doc coin shop set booking logout eye shield gift2`
- `SLX.esc(s)`、`SLX.uid(uniId)` 返回大学对象、`SLX.mid(majorId)` 返回专业对象
- `SLX.go('path')`、`SLX.back()`、`SLX.toast(msg)`
- `SLX.state`（localStorage 持久）：`{loggedIn, agreed, role:'student'|'teacher', favorites:[uniId], choices:[uniId], liked:{postId:bool}, postsExtra:[], quizDone:false, booked:[teacherId], myPostLikes:{}}`
- `SLX.save()` 保存状态（修改 state 后调用）
- `SLX.fav(uniId)` / `SLX.isFav(uniId)`（收藏院校）
- `SLX.choice(uniId)` / `SLX.isChoice(uniId)`（加入选校）
- `SLX.like(postId)`（点赞，`SLX.state.liked[postId]` 为 true 时已赞）
- `SLX.nav(title, {dark, right})` 返回顶部导航 HTML
- `SLX.uniCover(u, cls)` 大学封面占位（用 u.color 渐变 + 校名首字）
- `SLX.tabbar(role, active)` 一般不用自己调（壳自动）
- 页面开关浮层：用自绘 `<div class="mask" onclick="SLX.closeSheet()">...</div>`；可定义 `SLX.openSheet = function(html){...}` 自行实现（勿与壳冲突，用 `document.getElementById('slx-sheet')` 容器）。

## 数据（window.SLX_DATA，见 js/data.js 全文）
`me, teacher, countries, tags, universities[], rankings.qs2026[], majors[], cases[], projects[], teachers[], lectures[], posts[], notifications[], chats[], chatThreads{}, quickQuestions[], quiz[], quizResult, orders[], teacherData{stats,students,tasks}, filters`

## 视觉规则
- 主色：电光黄 `--yellow#FFF202` 用于主 CTA、高亮；纯黑 2px 描边 + 硬阴影（`3px 3px 0 #000`）用于标志性卡片/按钮；页面底 `--page #F7F7F7`，卡片白 `--bg`；深色卡 `--dark #1A1A1A`。
- 字号：卡片标题 16/600，正文 14/400，辅助 12，标签 11；圆角用 token `--r-sm/md/lg/xl/pill`。
- 布局基准 375px 宽；页面左右 16px 安全边距。
- 交互状态必须覆盖：空态（`.empty`，可用小闪图）、次要按钮、选中态（`.chip.on` / `.option.on`）、加载可省略（mock 即时）。