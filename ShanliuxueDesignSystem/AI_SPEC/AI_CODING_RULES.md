# AI Coding Rules · 闪留学 (Shanliuxue) 三端原生开发指令集

> 本文件供 AI 编程助手（Cursor / Claude Code / Gemini / Copilot 等）在生成 **iOS (Swift UIKit)**、**Android (Kotlin Compose)**、**HarmonyOS (ArkTS ArkUI)** 页面代码时直接读取并严格遵守。

---

## 1. 强约束 (Hard Constraints)

1. **禁止硬编码色值、字号、圆角、间距**：
   - 必须引用 `SLXColor`、`SLXFont` / `SLXTypography`、`SLXSpacing`、`SLXRadius`、`SLXBorder`、`SLXShadow`。
   - 所有色值与尺寸真值以 `AI_SPEC/design-tokens.json` 为唯一来源。
2. **禁止重复造轮子**：
   - 生成 UI 前先检索 `AI_SPEC/components-registry.json`，若存在对应 `SLX*` 组件，必须直接复用。
3. **基准画布与安全边距**：
   - 逻辑画布基准宽度统一为 `375`（`pt` / `dp` / `vp`）。
   - 页面左右安全边距固定为 `SLXSpacing.pageHorizontal`（`16`），双列网格/瀑布流列间距固定为 `SLXSpacing.gridGutter`（`12`）。
4. **品牌视觉特征**：
   - 一级主操作按钮必须使用 `SLXButton` 的 `PrimaryYellow`（`#FFF202` 黑字全胶囊）或 `PrimaryDark`（`#1A1A1A` 白字全胶囊）。
   - 核心入口卡片与 AI/翻译输入框必须使用 `2` 单位纯黑强描边（`SLXBorder.signatureWidth` + `SLXColor.borderStrong`）。
   - 二级栏目标题必须使用 `SLXSectionHeader`（自带黄色斜向闪光笔刷）。

---

## 2. 各端开发接入模板

### 2.1 iOS (Swift 5.9+ / UIKit)
- **Token 导入**：`Sources/SLXTokens.swift`（`Assets.xcassets` 提供 20 个 Color Set）
- **组件导入**：`Sources/SLXComponents.swift`、`Sources/SLXBusinessComponents.swift`、`Sources/SLXFormAndNavComponents.swift`
- **全局初始化**：在 `SceneDelegate` 中调用 `SLXTheme.applyGlobalAppearance()`，根控制器使用 `SLXTabBarController(role: .student)` 或 `.teacher`。

### 2.2 Android (Kotlin / Jetpack Compose)
- **包路径**：`com.shanliuxue.designsystem.tokens.*`、`com.shanliuxue.designsystem.components.*`
- **XML 资源**：`Android/tokens/colors.xml`
- **主题包裹**：所有页面根 Composable 必须包裹在 `ShanliuxueTheme { ... }` 中。

### 2.3 HarmonyOS NEXT (ArkTS / ArkUI)
- **Token 导入**：`import { SLXColor, SLXFont, SLXSpacing, SLXRadius, SLXBorder, SLXShadow } from '../tokens/SLXTokens'`
- **组件导入**：`SLXComponents.ets`、`SLXBusinessComponents.ets`、`SLXExtendedComponents.ets`

---

## 3. 典型页面组装配方 (Page Assembly Recipes)

- **首页 / AI小闪 / 翻译页**：顶部叠加 `SLXGradient.brandHeader`（`#FFF202 → #FFFDD6 → #FFFFFF`）+ 透明 `SLXNavigationBar` + 顶部 `24` 圆角白底内容容器 + `SLXSearchBar(SignatureInput)` + `SLXSectionHeader` + `SLXUniversityItem`。
- **圈子发现 / 积分商城**：纯白吸顶 `SLXSegmentTabBar` + `SLXSpacing.bgPage` 底色 + 双列 `SLXSpacing.gridGutter (12)` 网格 + `SLXWaterfallPostCard` / `SLXProductCard`。
- **预约资料 / 认证表单**：`SLXNavigationBar(isTransparent: false)` + 分组 `SLXFormRow` + 底部固定 `SLXButton(PrimaryYellow)`。
- **院校对比 PK 页**：深色渐变头部 + 红(`#E60044`)蓝(`#007AFF`)阵营卡 + 白色卡片内嵌多行 `SLXPKCompareRow`。
