# 闪留学 (Shanliuxue) 三端原生设计系统映射规范

本规范确保 **iOS (Swift UIKit)**、**Android (Kotlin Jetpack Compose)** 与 **HarmonyOS (ArkTS ArkUI)** 三端在视觉还原、Token 命名与组件 API 上保持 **100% 语义对齐**。

---

## 1. 目录结构总览

```text
ShanliuxueDesignSystem/
├── README.md                          # 品牌设计系统总规范
├── CROSS_PLATFORM_SPEC.md             # 三端原生映射规范（本文件）
├── DesignSystemShowcase.html          # 浏览器可视化规范预览
├── Assets.xcassets/                   # iOS Xcode 20 个 Color Set 资源
├── Sources/                           # iOS 原生 (Swift 5.9+ / UIKit)
│   ├── SLXTokens.swift
│   ├── SLXComponents.swift
│   └── SLXBusinessComponents.swift
├── Android/                           # Android 原生 (Kotlin / Jetpack Compose + XML)
│   ├── tokens/SLXTokens.kt
│   ├── tokens/colors.xml
│   └── components/
│       ├── SLXComponents.kt
│       └── SLXBusinessComponents.kt
└── HarmonyOS/                         # 鸿蒙原生 (HarmonyOS NEXT / ArkTS / ArkUI)
    ├── tokens/SLXTokens.ets
    └── components/
        ├── SLXComponents.ets
        └── SLXBusinessComponents.ets
```

---

## 2. 单位与画布基准对照

设计稿分辨率为 `750 × 1624 px (@2x)`，对应三端逻辑基准宽度均为 **375**：

| 维度 | iOS (UIKit) | Android (Compose) | HarmonyOS (ArkUI) |
| :--- | :--- | :--- | :--- |
| **逻辑画布** | `375 × 812 pt` | `375 × 812 dp` | `375 × 812 vp` |
| **字体单位** | `pt` (`UIFontMetrics` 动态缩放) | `sp` (`TextStyle`) | `fp` (`fontSize`) |
| **描边单位** | `2.0 pt` (`CALayer.borderWidth`) | `2.dp` (`Modifier.border`) | `2 vp` (`.border({ width: 2 })`) |
| **阴影映射** | `CALayer.shadow*` | `Modifier.shadow` | `.shadow(SLXShadow.card)` |

---

## 3. Token 与组件跨端 API 对照表

| 设计概念 | iOS (Swift UIKit) | Android (Kotlin Compose) | HarmonyOS (ArkTS ArkUI) |
| :--- | :--- | :--- | :--- |
| **色彩 Token** | `SLXColor.brandYellow` | `SLXColor.BrandYellow` | `SLXColor.brandYellow` |
| **字体 Token** | `SLXFont.sectionTitle` | `SLXTypography.SectionTitle` | `SLXFont.sectionTitle` |
| **间距 Token** | `SLXSpacing.pageHorizontal` | `SLXSpacing.PageHorizontal` | `SLXSpacing.pageHorizontal` |
| **圆角 Token** | `SLXRadius.lg` (`16pt`) | `SLXRadius.LG` (`16.dp`) | `SLXRadius.lg` (`16vp`) |
| **主胶囊按钮** | `SLXButton(style: .primaryYellow)` | `SLXButton(style = PrimaryYellow)` | `SLXButton({ btnStyle: PrimaryYellow })` |
| **卡片容器** | `SLXCardView(style: .signatureBordered)` | `SLXCard(style = SignatureBordered)` | `SLXCard({ cardStyle: SignatureBordered })` |
| **标签徽章** | `SLXBadgeLabel(preset: .sprintSchool)` | `SLXBadge(preset = SprintSchool)` | `SLXBadge({ preset: SprintSchool })` |
| **笔刷栏目标题** | `SLXSectionHeaderView` | `SLXSectionHeader` | `SLXSectionHeader` |
| **搜索/输入栏** | `SLXSearchBarView` | `SLXSearchBar` | `SLXSearchBar` |
| **院校列表项** | `SLXUniversityCell` | `SLXUniversityItem` | `SLXUniversityItem` |
| **名师列表项** | `SLXTeacherCell` | `SLXTeacherItem` | `SLXTeacherItem` |
| **圈子瀑布流卡** | `SLXWaterfallPostCell` | `SLXWaterfallPostCard` | `SLXWaterfallPostCard` |
| **积分商城商品卡** | `SLXProductCardCell` | `SLXProductCard` | `SLXProductCard` |
| **AI 聊天气泡** | `SLXChatBubbleView` | `SLXChatBubble` | `SLXChatBubble` |
| **统一导航栏** | `SLXNavigationBar` | `SLXNavigationBar` | `SLXNavigationBar` |
| **单选/多选框** | `SLXCheckbox` | `SLXCheckbox` | `SLXCheckbox` |
| **标准表单行** | `SLXFormRowView` | `SLXFormRow` | `SLXFormRow` |
| **数量步进器** | `SLXStepperView` | `SLXStepper` | `SLXStepper` |
| **黄色短条分段Tab** | `SLXSegmentTabBar` | `SLXSegmentTabBar` | `SLXSegmentTabBar` |
| **底部悬浮操作栏** | `SLXBottomActionBar` | `Row + SLXButton` | `Row + SLXButton` |
| **积分每日任务行** | `SLXDailyTaskRow` | `SLXDailyTaskRow` | `SLXDailyTaskRow` |
| **院校大PK对比行** | `SLXPKCompareRow` | `SLXPKCompareRow` | `SLXPKCompareRow` |
