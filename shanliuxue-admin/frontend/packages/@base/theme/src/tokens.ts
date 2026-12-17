/**
 * 闪留学运营管理端 — 设计 Token
 *
 * 与《闪留学设计规范.md》和 frontend/docs/UI规范.md 对应。
 * 主色：墨黑（运营后台主交互色，保证白字对比度）；品牌强调色：电光黄（仅用于高亮/徽标/局部强调）。
 */

/** 主色：墨黑（#1A1A1A 为 600 基准，呼应闪留学品牌黑） */
export const primary = {
  50: '#FAFAFA',
  100: '#F5F5F5',
  200: '#E8E8E8',
  300: '#D4D4D4',
  400: '#A3A3A3',
  500: '#333333',
  600: '#1A1A1A',
  700: '#000000',
  800: '#000000',
  900: '#000000',
  950: '#000000',
} as const;

/** 辅助色：电光黄（#FFF202 为品牌原色，500 为可读性微调值） */
export const gold = {
  50: '#FFFDE7',
  100: '#FFFDD6',
  200: '#FFF98A',
  300: '#FFF64D',
  400: '#FFF424',
  500: '#E6C800',
  600: '#B89F00',
  700: '#8A7700',
  800: '#5C4F00',
  900: '#3D3500',
} as const;

/** 辅助色:铜褐（信息中性点缀） */
export const bronze = {
  light: '#B89571',
  base: '#8C6B3F',
  dark: '#6B4E2C',
} as const;

/** 辅助色:竹青（成功辅助点缀） */
export const bamboo = {
  light: '#6E9A88',
  base: '#4C7A67',
  dark: '#3A5F50',
} as const;

/** 功能色（与 App 语义色对齐，文本色保证白底可读） */
export const functional = {
  success: '#1FC742',
  successBg: '#E8F9EC',
  warning: '#C2410C',
  warningBg: '#FFF1E8',
  error: '#FF3B30',
  errorBg: '#FFECEB',
  /** 信息色跟随主色 */
  info: primary[600],
  infoBg: primary[50],
} as const;

/** 中性色（暖中性灰阶，对齐闪留学文本与分割线） */
export const neutral = {
  50: '#FAFAFA',
  100: '#F5F5F5',
  200: '#E8E8E8',
  300: '#D4D4D4',
  400: '#999999',
  500: '#737373',
  600: '#666666',
  700: '#4D4D4D',
  800: '#333333',
  900: '#1A1A1A',
} as const;

/** 文字与线条(app-design 工作台) */
export const ink = {
  base: '#1A1A1A',
  secondary: '#666666',
  muted: '#999999',
  line: '#E8E8E8',
} as const;

/**
 * 分类色(非语义):同一字段多个取值按顺序轮换取色,保证同屏不同取值颜色可辨。
 * 所有色值在白底上均可读,不得用于表达好坏/风险语义(那是功能色的职责)。
 */
export const categorical = {
  blue: '#3056D3',
  teal: '#0F766E',
  purple: '#6D28D9',
  orange: '#C2410C',
  rose: '#E11D48',
  green: '#2F7D4F',
  amber: '#A16207',
  brown: bronze.base,
  magenta: '#AE0FED',
  red: functional.error,
} as const;

export type CategoricalTone = keyof typeof categorical;

/** 分类色分配顺序(不含 red,红色仅保留给风险语义) */
export const categoricalOrder: CategoricalTone[] = [
  'blue',
  'teal',
  'purple',
  'orange',
  'rose',
  'green',
  'amber',
  'brown',
];

/** 语义化快捷引用 */
export const brandColors = {
  primary: primary[600],
  primaryHover: '#333333',
  primaryActive: primary[700],
  brandYellow: '#FFF202',
  gold: gold[500],
  bronze: bronze.base,
  bamboo: bamboo.base,
} as const;

/** 字体 */
export const typography = {
  fontFamily: `-apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif`,
  fontSize: {
    xs: 12,
    sm: 13,
    base: 14,
    md: 16,
    lg: 18,
    xl: 20,
    '2xl': 24,
    '3xl': 28,
    '4xl': 34,
  },
  fontWeight: {
    regular: 400,
    medium: 500,
    semibold: 600,
    bold: 700,
  },
  lineHeight: {
    tight: 1.3,
    base: 1.5,
    relaxed: 1.7,
  },
} as const;

/** 间距(4px 基元) */
export const spacing = {
  1: 4,
  2: 8,
  3: 12,
  4: 16,
  5: 20,
  6: 24,
  8: 32,
  10: 40,
  12: 48,
  16: 64,
} as const;

/** 圆角 */
export const borderRadius = {
  sm: 4,
  md: 8,
  lg: 12,
  xl: 16,
  /** 悬浮顶栏 */
  '2xl': 22,
  /** 统计卡片 */
  stat: 24,
  /** 侧边栏 / 内容大卡片 */
  card: 26,
  full: 9999,
} as const;

/** 阴影 */
export const boxShadow = {
  sm: '0 1px 4px rgb(0 0 0 / 6%)',
  md: '0 4px 10px rgb(0 0 0 / 8%)',
  lg: '0 12px 28px rgb(0 0 0 / 10%)',
  /** 卡片柔和阴影(顶栏 / 侧栏 / 内容卡片) */
  card: '0 6px 24px rgb(0 0 0 / 6%), 0 1px 3px rgb(0 0 0 / 4%)',
  /** 卡片 hover 上浮 */
  cardHover: '0 14px 32px rgb(0 0 0 / 10%)',
  /** 菜单激活渐变 pill 投影(四周均匀扩散) */
  menuActive: '0 2px 12px rgb(0 0 0 / 24%)',
} as const;

/** 布局常量(与 vben preferences 对应) */
export const layout = {
  sidebarWidth: 260,
  sidebarCollapsedWidth: 60,
  headerHeight: 64,
  tabbarHeight: 38,
  contentMaxWidth: 1200,
  pagePadding: 24,
  cardGap: 24,
} as const;
