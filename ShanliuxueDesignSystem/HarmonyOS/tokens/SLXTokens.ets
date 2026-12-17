//
//  SLXTokens.ets
//  ShanliuxueDesignSystem (HarmonyOS NEXT - ArkTS / ArkUI)
//
//  闪留学 (Shanliuxue) 鸿蒙原生设计系统基础 Token
//  基准画布: 375vp x 812vp (对应设计稿 750x1624px @2x)
//

// MARK: - 1. Color Tokens
export class SLXColor {
  // Brand Primary
  static readonly brandYellow: string       = '#FFF202' // 主品牌黄 - 主按钮、高亮、闪电图标
  static readonly brandYellowHover: string  = '#FFE600' // 主按钮按下态
  static readonly brandYellowSoft: string   = '#FFFDD6' // 顶部渐变浅黄、猜你想问底色
  static readonly brandBlack: string        = '#000000' // 2vp 品牌强描边、世界标签、用户气泡
  static readonly surfaceDark: string       = '#1A1A1A' // 学分转化卡片、我的积分条、名师咨询按钮

  // Neutral & Surface
  static readonly bgPrimary: string         = '#FFFFFF' // 纯白卡片与内容区背景
  static readonly bgPage: string            = '#F7F7F7' // 页面基础灰底 & 搜索框底色
  static readonly bgSubtle: string          = '#F5F5F5' // 弱化填充底色 (补充院校、次级胶囊)
  static readonly borderDefault: string     = '#E8E8E8' // 1px 分割线与弱边框
  static readonly borderStrong: string      = '#000000' // 标志性 2vp 粗描边

  // Text Hierarchy
  static readonly textPrimary: string       = '#1A1A1A' // 一级主文字
  static readonly textSecondary: string     = '#666666' // 二级辅助文字
  static readonly textTertiary: string      = '#999999' // 三级弱化/占位文字
  static readonly textOnDark: string        = '#FFFFFF' // 反白文字

  // Semantic & Module Accents
  static readonly semanticOrange: string    = '#FF682C' // 冲刺院校、商城积分/价格、大神徽章
  static readonly semanticBlue: string      = '#1677FF' // 协议链接、蓝V认证、拍照翻译图标
  static readonly semanticTeal: string      = '#2EC2C8' // 图表申请分布曲线
  static readonly semanticPurple: string    = '#8946EA' // 图表Offer分布曲线、专业库主题色
  static readonly semanticGreen: string     = '#1FC742' // 全球案例、成功提示
  static readonly semanticRed: string       = '#FF3B30' // 点赞红心、未读红点

  // AI Report Deep Indigo
  static readonly reportIndigoStart: string = '#3F3492'
  static readonly reportIndigoEnd: string   = '#362771'
}

// MARK: - 2. Gradient Presets (ArkUI linearGradient 参数)
export class SLXGradient {
  static readonly brandHeader: LinearGradientOptions = {
    direction: GradientDirection.Bottom,
    colors: [
      [SLXColor.brandYellow, 0.0],
      [SLXColor.brandYellowSoft, 0.55],
      [SLXColor.bgPrimary, 1.0]
    ]
  }

  static readonly reportHeader: LinearGradientOptions = {
    angle: 135,
    colors: [
      [SLXColor.reportIndigoStart, 0.0],
      [SLXColor.reportIndigoEnd, 1.0]
    ]
  }
}

// MARK: - 3. Typography Tokens (fp)
export interface SLXFontToken {
  size: number
  lineHeight: number
  weight: FontWeight
}

export class SLXFont {
  static readonly displayLarge: SLXFontToken = { size: 24, lineHeight: 32, weight: FontWeight.Bold }
  static readonly navTitle: SLXFontToken     = { size: 18, lineHeight: 25, weight: FontWeight.Medium }
  static readonly sectionTitle: SLXFontToken = { size: 18, lineHeight: 25, weight: FontWeight.Bold }
  static readonly cardTitle: SLXFontToken    = { size: 16, lineHeight: 22, weight: FontWeight.Medium }
  static readonly body: SLXFontToken         = { size: 14, lineHeight: 21, weight: FontWeight.Normal }
  static readonly bodyMedium: SLXFontToken   = { size: 14, lineHeight: 20, weight: FontWeight.Medium }
  static readonly caption: SLXFontToken      = { size: 12, lineHeight: 17, weight: FontWeight.Normal }
  static readonly badge: SLXFontToken        = { size: 11, lineHeight: 14, weight: FontWeight.Medium }
  static readonly tabLabel: SLXFontToken     = { size: 10, lineHeight: 12, weight: FontWeight.Medium }
}

// MARK: - 4. Spacing, Radius, Border & Shadow Tokens (vp)
export class SLXSpacing {
  static readonly xxs: number = 2
  static readonly xs: number  = 4
  static readonly sm: number  = 8
  static readonly md: number  = 12
  static readonly lg: number  = 16
  static readonly xl: number  = 24
  static readonly xxl: number = 32

  static readonly pageHorizontal: number = 16
  static readonly gridGutter: number     = 12
}

export class SLXRadius {
  static readonly xs: number   = 4
  static readonly sm: number   = 8
  static readonly md: number   = 12
  static readonly lg: number   = 16
  static readonly xl: number   = 24
  static readonly pill: number = 999
}

export class SLXBorder {
  static readonly signatureWidth: number = 2
  static readonly hairlineWidth: number  = 0.5
}

export class SLXShadow {
  static readonly card: ShadowOptions = {
    radius: 12,
    color: '#0F000000', // 6% black
    offsetX: 0,
    offsetY: 4
  }

  static readonly elevated: ShadowOptions = {
    radius: 20,
    color: '#1A000000', // 10% black
    offsetX: 0,
    offsetY: 8
  }
}
