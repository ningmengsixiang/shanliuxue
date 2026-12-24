# 闪留学 H5 · DEMO READY 全站打磨 · 协作简报（所有模块 Agent 必读）

目标：把 `shanliuxue-h5`（47 路由，纯前端 mock + localStorage，不接后端）从「粗原型」打磨到 **可给客户/团队直接演示** 的 DEMO READY 级别。

## 0. 工作区与命令

- 工作树（所有人共用同一个文件系统工作树，**只改自己名下文件**）：
  `/Users/wanzichanpinjingli/Library/Application Support/Doubao/Default/.doubao/agent_mode/workspace/.sessions/38461644136980738/agents/o_000QhxDJhHo/wt/h5/shanliuxue-h5`
- 本地静态服务已启动：`http://127.0.0.1:5199/index.html`（**不要重启/占用**）。不要跑 `tools/smoke.js`（端口 9333 冲突，由主控最后统一跑）。
- 自测浏览器：`/Applications/Google Chrome.app/Contents/MacOS/Google Chrome`（headless + CDP，Node 22 自带 WebSocket/fetch）。自测脚本放 `/tmp/<模块>-*.js`（CommonJS），**每次用新的 `--remote-debugging-port`（9500–9999 随机）和新的 `--user-data-dir`（避免缓存）**。
- 页面审计工具（验收标准）：
  `node tools/audit.js --port <你的端口> --only <你的路由前缀>`（如 `--only student/college` 或 `--only teacher/`），可选 `--shots <dir>` 出截图。
  有 `FAIL` 算不通过；`WARN` 表示还有 `onclick` 里含「演示」的占位入口，**你负责的路由必须 0 FAIL 且 0 WARN**。
- **不要 git commit / push**（主控统一提交）。不要改 `index.html`、`js/app.js`、`css/app.css`、`tools/smoke.js`、`tools/audit.js`、别人的文件。需要公共层改动 → 写进最终汇报里，不要自己动。

## 1. 设计基线（页面规范）

- 已有设计稿的页面：**保持 1:1**（`闪留学 设计搞/`、`reports/design-compare/`、`reports/design-drafts/`）。可在不破坏还原度的前提下补交互与状态。
- 无设计稿的页面：沿用 design-tokens v2.0.0 与 7-x 设计语言：
  - 主黄 `--yellow #FFF202` / hero 黄 `--yellow-hero #FFF321`；墨黑 `#1A1A1A`/`#000`；页面底 `#F7F7F7`/`#FAFAFA`；卡片白 + 圆角 14–18px；重点卡片 `2px 黑描边 + 3px 硬阴影(3px 3px 0 #000)`；文字层级 `--t1 #1A1A1A / --t2 #666 / --t3 #999`。
  - 页面骨架统一：顶部导航（标题居中或左对齐设计稿样式 + 返回 + 右侧操作，高 48px，吸顶）→ 内容区左右 16px 边距 → 卡片 → 底部安全区 `padding-bottom: calc(24px + var(--safe-b))`（Tab 页底部留 64px+safe-b，别被 Tab 遮挡）。
  - 按钮：主 `btn-primary`（黄+黑描边+硬阴影）、次 `btn-ghost`、危险 `btn-danger`、小 `btn-sm`；禁用 `.btn[disabled]`/`btn-disabled`；有按压态。
  - 标签/徽章/空态/加载态/错误态/成功态统一：`.tag/.tag-y/...`、`.badge-red`、`.chip/.chip.on`、`.slx-empty`、`.slx-loading`、`.slx-spinner`、`.sk`（骨架屏）、`.toast/.toast-ok/.toast-err`。
- 清理占位：无渐变色块+首字封面（除非设计稿就是）、无空 `src` 图片、无 undefined/NaN 文案、无错别字、无截断溢出、无图标缺失、底部安全区不被遮挡。
- 全站逐路由：**无横向滚动条**（390×844 与 375×812）、无重叠、长列表顺滑、0 裂图。

## 2. 公共能力（主控已在 `js/app.js` + `css/app.css` 实现，直接用）

```js
SLX.go('student/college')            // 路由跳转（新页面滚动到顶）
SLX.back()                           // 返回（恢复上一页滚动位置）
SLX.toast(msg)                       // 普通提示；SLX.toastOk(msg) 成功（带✓）；SLX.toastErr(msg) 失败（红底）
SLX.confirm({title,text,okText,cancelText,danger,onOk,onCancel})   // 二次确认弹窗（删除/退出/拒绝/重置等必须用）
SLX.sheet({title, items:[{label,desc?,value?,danger?,active?,onClick?}], onPick(value,item)})  // 底部选择面板
SLX.modal(htmlInner, {sheet?, center?}) / SLX.closeModal()        // 自定义浮层（内容自己渲染，事件用 DOM 绑定或全局函数）
SLX.copy(text, tip?)                 // 复制到剪贴板 + toast
SLX.emptyHTML({icon?, title, desc?}) // 通用空态 HTML
SLX.delay(ms)                        // await 用
SLX.resetDemo()                      // 二次确认后清空 localStorage 演示数据并回登录页
SLX.resetDemoData()                  // 无确认直接重置（一般别直接用）
SLX.icon(name, size) / SLX.iconFill(name, size)   // 线性/填充 SVG 图标（见 app.js P 表；可自备局部图标）
SLX.img(assetName)                   // 托管素材 URL（assets.js）
SLX.esc(str)                         // 必须转义所有动态/用户输入文本
SLX.uid(id) / SLX.mid(id)            // 查院校 / 查专业
SLX.fav(uid) SLX.isFav(uid)          // 收藏院校（state.favorites）
SLX.choice(uid) SLX.isChoice(uid)    // 加入选校（state.choices）
SLX.like(id)                         // 点赞切换（state.liked[id]）
SLX.state / SLX.save()               // 持久状态（写 localStorage `slx_h5_state_v1`，刷新不丢）
SLX.tmp                              // 仅内存临时态（刷新即丢，别放需要持久的东西）
```
> 持久化要求：所有用户操作（收藏/选校/预约/发帖/评论/点赞/搜历史/资料修改/订单状态/已读/聊天记录/AI 对话/翻译历史/设置…）都要写进 `SLX.state` 并 `SLX.save()`；「我的」页调用 `SLX.resetDemo()` 能一键还原全部演示数据。

## 3. 硬性规则

1. **消灭「只弹 toast('演示')」**：你名下页面里所有可点元素都要有真实可演示反馈（跳转 / 弹层 / 表单 / 筛选生效 / 状态变化 / 空态 / 二次确认）。`tools/audit.js` 的 WARN 必须清零（即 `onclick` 中不得再出现「演示」字样）。协议/政策类文案（《用户协议》等）要打开**可滚动的协议正文浮层**，而不是 toast。
2. **安全**：不要用 `onclick="fn('${动态或用户文本}')"` 拼字符串；用 `data-id="..."` + 全局函数读取 `this.dataset`/`document.getElementById`，或 `SLX.modal` + DOM 事件绑定。所有插值用 `SLX.esc()`。
3. **加载/成功/空态/失败反馈**：搜索无结果 → 空态；提交类操作 → 按钮 loading 或 `SLX.delay(350~600)` + 成功 toast/状态切换；错误（验证码错、必填未填、未勾协议）→ `toastErr` + 抖动/红字。微动效 ≤200ms。
4. **二次确认**：删除、退出登录、拒绝、重置、取消订单等不可逆操作必须 `SLX.confirm`。
5. **数据质感**：把 mock 数据补得真实完整（≥ 现有条数，内容通顺无错别字、无重复占位、每条有区分度），不要出现「示例 1 / 标题 1」这类垃圾数据。
6. **可重复演示**：演示操作后刷新不丢；同一操作多次可重复。
7. 保持 ES2017 语法（无构建、无 import/export、无外部库），IIFE 风格与现有文件一致；不要引入外链脚本。

## 4. 共享路由与交互口径（跨模块引用，约定）

- 登录：验证码固定 `123456`（任意手机号 `13800001234` 预填；发送验证码 60s 倒计时按钮 + 提示「演示验证码：123456」）；密码登录预填 `linxiaoman` / `slx2026`（错误密码拦截提示）；一键登录/微信/Apple 走确认浮层后登录；协议未勾选拦截；「忘记密码」> 手机号 + 验证码 + 新密码重置流程。
- 身份选择 6 类：学生、学生家长、教育咨询师/顾问、院校招生官、国际学校/机构教师、其他（**教育从业者三类 → 老师端 `teacher/home`，其余 → 学生端 `student/home`**）。
- 学生「我的」页（模块 C）：「切换身份」「重置演示数据」（调 `SLX.resetDemo()`）「退出登录」（`SLX.confirm`）。
- 老师「我的」页（模块 E）：保留现有「原型演示·预览身份」开关 + `SLX.tcResetAppts()`；再加「重置全部演示数据」调 `SLX.resetDemo()`。
- `state` 键分工（避免互相覆盖）：
  - 模块 D（auth/home/quiz）：`quizAnswers`, `quizResult`, `lastQuizAt`, `loginPhone`, `homeBannerDismissed`；沿用 `quizDone`, `postsExtra`（不要动）。
  - 模块 A（explore）：`favorites`, `choices`, `booked`, `bookingList`, `compareList`, `extOrders`(生成订单), `historySearch`(explore 自己的搜索历史 key 用 `exploreHistory`)。
  - 模块 B（community）：`postsExtra`, `postComments`, `liked`, `stars`, `follows`, `searchHistory`, `draftPost`, `topicJoined`, `soMe`(我的主页字段)。
  - 模块 C（me/ai/translate）：`profile`, `ordersState`, `noticesRead`, `aiChat`, `aiQuickOffset`, `translateHistory`, `signinDays`, `settings`, `chatExtra`。
  - 模块 E（teacher）：`tcAppts`, `teacherVerified`（已有）+ 老师端自己的 `tcFeedLikes` 等。
- 外部依赖：子 Agent 之间**不要求**互相调用对方新加的全局函数；只依赖上面公共能力 + `SLX_DATA` 现有字段。若需要跳转到别的模块路由，直接 `SLX.go('student/xxx')` 或 `href="#/student/xxx"`。

## 5. 交付格式（最终回复主控）

1. 改动文件清单（绝对路径）。
2. 你负责的路由清单 → 每条：页面规范问题修了什么 / 新增了哪些可演示交互（逐项列）。
3. 自测证据：`node tools/audit.js --port xxx --only <prefix>` 的结论行（0 FAIL / 0 WARN）；你自己的交互链路 CDP 测试结论（关键步骤 + 结果）；关键页面截图路径（如 `/tmp/<模块>shots/*.png`）。
4. 遗留问题 / 需要主控做的公共层改动 / 设计取舍。