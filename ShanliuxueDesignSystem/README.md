# 闪留学 (Shanliuxue) 三端原生设计系统

> **基准画布**：`375 × 812`（iOS `pt` / Android `dp` / HarmonyOS `vp`；设计稿 `750 × 1624 px @2x`）  
> **适用端（2026-12-23 确认，ADR-013 v2）**：
> - **iOS**：Swift + UIKit（MVVM-C / Coordinator，iOS 最低版本在 B6 依赖评审锁定；1.0.0 基线建议 iOS 13+）
> - **Android**：Kotlin + Jetpack Compose（Material3 + 自建 `SLX*` 主题；单 Activity + Navigation）
> - **HarmonyOS**：ArkTS + ArkUI，Stage 模型（`EntryAbility` / `Navigation`）
>
> 三端 token 与组件一一映射见 [`CROSS_PLATFORM_SPEC.md`](CROSS_PLATFORM_SPEC.md)；机读真源为 [`AI_SPEC/design-tokens.json`](AI_SPEC/design-tokens.json) **v2.0.0**（CLAR-010 已确认）。本 README 正文的色值/字号提取以 iOS 参考实现为叙述主线，Android/HarmonyOS 落地分别见 `Android/`、`HarmonyOS/` 目录与 CROSS 规范。
> **覆盖版本**：学生端（首页 / AI小闪 / 圈子 / 翻译 / 我的）及老师端（圈子 / AI小闪 / 我的学生 / 我的）

---

## 1. 品牌视觉基因 (Brand Identity)

闪留学采用 **「高能明快 · 轻新波普 (Energetic Pop-Clean)」** 视觉语言，以高饱和电光黄与纯黑描边建立极强的新世代留学品牌辨识度：

| 品牌元素 | 规范说明 | 设计稿来源 |
| :--- | :--- | :--- |
| **App Icon** | 纯黑 `#000000` 圆角矩形底 + 闪电黄 `#FFF202` 标志 | `闪留学启动图标.png` |
| **IP 形象** | 「小闪兔」纯白填充 + `2pt` 纯黑描边，右耳融合闪电造型；AI 模块搭配 3D 蓝紫机器人「小闪问问」 | `首页闪留学单屏.png` / `AI小闪.png` |
| **品牌超级符号** | **闪光笔刷 (Highlight Brush)**：标题右下角斜向黄色高光笔触 `#FFF202` + 十字星芒，用于所有二级栏目主标题 | `热门院校` / `AI推荐学校` / `人气商品` |
| **卡片容器特征** | 柔和白底卡片与 **`2pt` 纯黑描边卡片** 交替使用，形成清晰的视觉锚点与年轻化质感 | `院校库`卡片 / `AI输入框` / `欢迎气泡` |

---

## 2. 色彩系统 (Color Tokens)

所有色值均从设计稿像素级提取，对应 `SLXTokens.swift` 中的 `SLXColor`：

### 2.1 品牌主色 (Brand Colors)
| Token 名称 | HEX | 使用场景 |
| :--- | :--- | :--- |
| `brandYellow` | `#FFF202` | 主按钮填充（一键登录/登录/去签到/搜索）、核心高亮标签、Tab 选中高亮、笔刷符号 |
| `brandYellowHover` | `#FFE600` | 主按钮按下态 (`isHighlighted`) |
| `brandYellowSoft` | `#FFFDD6` | 顶部渐变淡黄底色、登录页背景渐变、「猜你想问」卡片背景 |
| `brandBlack` | `#000000` | App 主图标底色、高对比描边 (`2pt`)、核心文字、「世界」标签、用户聊天气泡 |
| `surfaceDark` | `#1A1A1A` | 深色功能卡片底色（「学分转化」卡片、「我的积分」黑金条、「名师咨询」主按钮） |

### 2.2 中性色与层级 (Neutrals & Surfaces)
| Token 名称 | HEX | 使用场景 |
| :--- | :--- | :--- |
| `bgPrimary` | `#FFFFFF` | 卡片底色、弹窗、底部 TabBar、详情页内容区 |
| `bgPage` | `#F7F7F7` | 页面底层灰底、默认搜索框填充、弱化标签底色 |
| `bgSubtle` | `#F5F5F5` | 次级标签（「补充院校」）、输入框占位底色 |
| `borderDefault` | `#E8E8E8` | `0.5pt / 1px` 列表分割线、未选中单选框描边 |
| `borderStrong` | `#000000` | `2pt` 品牌强描边（首页院校库卡片、AI/翻译输入框、IP 对话框） |
| `textPrimary` | `#1A1A1A` | 一级标题、正文主色、院校名称 |
| `textSecondary` | `#666666` | 副标题、地区信息、排名说明、辅助描述 |
| `textTertiary` | `#999999` | 输入框 Placeholder、协议说明、兑换人数、时间戳 |

### 2.3 语义与模块辅助色 (Semantic & Module Accents)
| Token 名称 | HEX | 使用场景 |
| :--- | :--- | :--- |
| `semanticOrange` | `#FF682C` | 「冲刺院校」标签、商城积分/价格、购物车按钮、「大神」徽章、订单角标 |
| `semanticBlue` | `#1677FF` | 协议超链接（《用户协议》《隐私政策》）、实名/大 V 认证蓝标 |
| `semanticTeal` | `#2EC2C8` | 数据图表申请数分布曲线、学业数据指示 |
| `semanticPurple` | `#8946EA` | 数据图表 Offer 分布曲线、专业库图标主色 |
| `reportIndigoStart` | `#3F3492` | 录取率测试报告页顶部深紫渐变起点 |
| `reportIndigoEnd` | `#362771` | 录取率测试报告页深紫渐变终点 |
| `semanticGreen` | `#1FC742` | 全球案例入口图标、成功状态提示 |
| `semanticRed` | `#FF3B30` | 点赞红心、消息未读红点 |

---

## 3. 字体规范 (Typography — `SLXFont`)

基于 iOS 系统字体（中文 `PingFang SC` / 英文数字 `SF Pro`），支持 `UIFontMetrics` 动态字号：

| 样式名 | 字号 / 字重 | 行高 | 适用场景 |
| :--- | :--- | :--- | :--- |
| `displayLarge` | `24pt / Bold` | `32pt` | 页面大标题（「AI小闪问问」「闪留学翻译」「录取率测试报告」） |
| `navTitle` | `18pt / Semibold` | `25pt` | 导航栏居中标题（「院校库」）、用户名 |
| `sectionTitle` | `18pt / Bold` | `25pt` | 栏目主标题（配合闪光笔刷：「热门院校」「AI推荐学校」） |
| `cardTitle` | `16pt / Semibold` | `22pt` | 院校中文名、商城商品名、圈子瀑布流标题 |
| `body` | `14pt / Regular` | `21pt` | 申请简介、测评报告正文、AI 对话内容 |
| `bodyMedium` | `14pt / Medium` | `20pt` | 列表项标题、筛选下拉项、按钮文字 |
| `caption` | `12pt / Regular` | `17pt` | 院校英文名、地区、排名数值、作者昵称 |
| `badge` | `11pt / Medium` | `14pt` | 标签文字（「世界」「区域」「冲刺院校」「大神」） |
| `tabLabel` | `10pt / Medium` | `12pt` | 底部 TabBar 文字 |

---

## 4. 间距、圆角与阴影 (Layout, Radius & Elevation)

### 4.1 间距基准 (`4pt` 栅格)
- `xs`: `4pt`（标签内边距、图标与文字微间距）
- `sm`: `8pt`（卡片内元素垂直间距、双列瀑布流中间距）
- `md`: `12pt`（列表卡片垂直间距、双列网格列间距）
- `lg`: `16pt`（页面左右安全边距 `marginHorizontal`、标准卡片内边距）
- `xl`: `24pt`（模块区块间距）

### 4.2 圆角规范 (`SLXRadius`)
- `xs = 4pt`：微型数据标签（「世界」「区域」）
- `sm = 8pt`：头像圆角（矩形名师头像）、小图缩略图、轻标签
- `md = 12pt`：通用列表卡片、商城商品卡片、圈子瀑布流卡片
- `lg = 16pt`：核心功能卡片（「院校库」「学分转化」）、测评报告白卡、AI 欢迎卡
- `xl = 24pt`：顶部渐变色块与下方白色内容区衔接的大圆角 (`layer.maskedCorners = [.layerMinXMinYCorner, .layerMaxXMinYCorner]`)
- `pill`：`height / 2`（全胶囊按钮 `48pt` 高 -> `24pt` 圆角、搜索框、筛选项）

### 4.3 阴影与描边 (`SLXShadow` & `SLXBorder`)
- **标准卡片阴影 (`card`)**：`color = #000000`, `opacity = 0.06`, `offset = (0, 4)`, `radius = 12`
- **浮层/弹窗阴影 (`elevated`)**：`color = #000000`, `opacity = 0.10`, `offset = (0, 8)`, `radius = 20`
- **品牌强描边 (`signature`)**：`borderWidth = 2.0`, `borderColor = #000000`

---

## 5. 核心组件库与 UIKit 映射 (`SLXComponents.swift`)

| 组件名 | UIKit 基类 | 核心特征 |
| :--- | :--- | :--- |
| `SLXButton` | `UIButton` | 支持 `.primaryYellow`（#FFF202 黑字胶囊）、`.primaryDark`（#000000 白字胶囊）、`.outline`、`.tag` 四种预设，内置按压缩放动画 (`0.97`) |
| `SLXCardView` | `UIView` | 支持 `.elevated`（白底柔和阴影）、`.signatureBordered`（白底 + `2pt` 黑框）、`.darkFeature`（#1A1A1A 深色卡片） |
| `SLXSectionHeaderView` | `UIView` | 左侧主标题 + 底部黄色斜向闪光笔刷层 (`CAShapeLayer`) + 右侧「更多 >」按钮 |
| `SLXSearchBarView` | `UIView` | 支持 `.subtleGray`（#F7F7F7 胶囊搜索）与 `.signatureInput`（`2pt` 黑框 + 右侧黄色圆形箭头发送按钮） |
| `SLXBadgeLabel` | `UILabel` | 内置内边距的胶囊/圆角标签，预设 `.worldRank`（黑底白字）、`.regionRank`（黄底黑字）、`.sprintSchool`（橙底白字）、`.coreSchool`（黄底黑字）、`.safeSchool`（灰底深灰字） |
| `SLXTabBarController` | `UITabBarController` | 一键切换 `.student`（5 Tab：首页/AI小闪/圈子/翻译/我的）与 `.teacher`（4 Tab：圈子/AI小闪/我的学生/我的） |

---

## 6. 快速集成指南 (Xcode / Swift)

1. 将 `Sources/SLXTokens.swift` 与 `Sources/SLXComponents.swift` 拖入 Xcode 工程的 `DesignSystem/` 分组。
2. 在 `SceneDelegate` 中配置全局外观：
   ```swift
   SLXTheme.applyGlobalAppearance()
   window?.rootViewController = SLXTabBarController(role: .student)
   ```
3. 业务页面直接调用 Token 与组件：
   ```swift
   let loginBtn = SLXButton(style: .primaryYellow, title: "本机号码一键登录")
   let card = SLXCardView(style: .signatureBordered, cornerRadius: SLXRadius.lg)
   ```

---

## 7. 完整组件规范（通用基础组件 + 闪留学专属组件）

### 7.1 通用基础组件规范
| 组件名称 | 尺寸与间距基准 | 状态规范 (States) | 适用场景 |
| :--- | :--- | :--- | :--- |
| **`SLXNavigationBar`** | 高度 `44pt/dp/vp`（不含状态栏）；返回箭头 `24pt`；居中标题 `18pt Semibold` | 支持 **透明渐变态**（叠加在 `#FFF202` 顶部渐变上）与 **纯白吸顶态**（含 `0.5pt` `#E8E8E8` 底分割线） | 全端二级页面导航栏 |
| **`SLXButton`** | 标准主胶囊高 `48pt`（底部栏 `44pt`）；左右内边距 `20pt`；全圆角 | **PrimaryYellow**：`#FFF202` 黑字，按下 `#FFE600` + `scale(0.97)`；**PrimaryDark**：`#1A1A1A` 白字；**Outline**：白底 `1pt` `#E8E8E8` 描边 | 登录、提交、名师咨询、结算、发布 |
| **`SLXCheckbox`** | 圆形 `20×20pt`；内部对勾 `12pt` | **未选**：白底 `1.2pt #E8E8E8` 描边；**BrandYellow**：`#FFF202` 底 + `1.5pt #000000` 描边黑勾；**SemanticOrange**：`#FF682C` 实心白勾 | 筛选列表单选、购物车多选/全选 |
| **`SLXFormRow`** | 行高 `52pt`；左右安全边距 `16pt`；底部 `0.5pt` 内缩分割线 | 必填项标题右侧固定红色 `*` (`#FF3B30`)；值空时显示 `#999999` Placeholder，已填为 `#1A1A1A` | 预约填写资料、实名/学历认证、基本资料 |
| **`SLXStepper`** | 固定 `84×26pt`；`4pt` 圆角 `1pt #E8E8E8` 边框 | 中间数值区 `#F7F7F7` 填充；`count == 1` 时减号弱化不可再减 | 商城购物车商品数量调节 |
| **`SLXSegmentTabBar`** | 高度 `44pt`；底部黄色指示条 `20×4pt`（`2pt` 圆角） | 选中项 `16pt Semibold #1A1A1A` + 黄色短条；未选 `14pt Regular #666666` | 圈子（关注/发现/同城）、院校详情（本科/研究生/院系/讨论/圈子） |
| **`SLXBottomActionBar`** | 内容区高 `64pt` + 底部安全区；顶部 `0.5pt #E8E8E8` 分割线 | 左侧支持图标操作组（对比/录取率/收藏 或 存草稿/草稿箱）或全选+合计金额；右侧主胶囊按钮 `44pt` 高 | 院校详情、发布动态、购物车结算 |

### 7.2 闪留学专属业务组件规范
| 专属组件 | 视觉构成与规范 | 设计稿来源 |
| :--- | :--- | :--- |
| **`SLXSectionHeader`** | 左侧 `18pt Bold` 标题 + 右下角斜向 `-4°` 黄色闪光笔刷（`26×7pt #FFF202`）+ 右侧 `更多 >` | 首页「热门院校」、AI「AI推荐学校」、商城「人气商品」 |
| **`SLXSearchBar`** | **SubtleGray**：`40pt` 高 `#F7F7F7` 胶囊搜索；**SignatureInput**：`52pt` 高白底 + `2pt #000000` 描边 + 右侧 `32pt` 黄色圆形箭头发送按钮 | 首页/院校库搜索、AI 小闪问答输入框、翻译输入框 |
| **`SLXUniversityCell`** | 左侧 `64×64pt` 圆形校徽（`1pt #E8E8E8` 描边）；右侧中文名+英文名+地区；底部双行排名徽章（`世界` 黑底白字 + `区域` 黄底黑字） | 院校库列表、AI 推荐学校列表 |
| **`SLXTeacherCell`** | 左侧 `80×88pt` 矩形圆角（`8pt`）头像；右侧姓名+城市定位、标签行（`大神` `#FF682C` + 灰色能力胶囊）、擅长国家/业务双行截断 | 院校详情名师推荐、测试报告底部推荐 |
| **`SLXWaterfallPostCell`** | `12pt` 圆角白卡（`card` 阴影）；顶部 `0.87` 比例封面图；2 行标题；底部 `20pt` 圆形头像 + 作者 + 点赞红心 (`#FF3B30`) | 圈子发现双列瀑布流 |
| **`SLXProductCardCell`** | `12pt` 圆角白卡；`1:1` 封面图；单行标题；`#FF682C` 积分 + 删除线原价；已兑换数 + 右下角 `30pt` 橙色圆形购物车按钮 | 积分商城、购物车超值加购 |
| **`SLXChatBubble`** | `12pt` 圆角气泡；**AI 侧**：纯白底 + `card` 阴影 + `#1A1A1A` 文字；**用户侧**：纯黑 `#000000` 底 + `#FFFFFF` 文字 | AI 小闪对话流 |
| **`SLXDailyTaskRow`** | 行高 `64pt`；左侧 `44pt` 浅黄 `#FFFDD6` 圆形图标底；中间任务标题+奖励积分；右侧胶囊按钮（未完成 `#F5F5F5`，可领取 `#FFF202`） | 签到赚积分每日任务列表 |
| **`SLXPKCompareRow`** | 行高 `40pt` 三等分列；左红方 (`#E60044`) + 中指标名 (`#1A1A1A`) + 右蓝方 (`#007AFF`) | 院校大 PK 对比结果页 |
