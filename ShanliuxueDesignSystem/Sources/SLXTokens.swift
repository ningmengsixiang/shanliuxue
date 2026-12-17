//
//  SLXTokens.swift
//  ShanliuxueDesignSystem
//
//  闪留学 (Shanliuxue) Swift UIKit 设计系统基础 Token
//  基准画布: 375x812pt (@2x = 750x1624px)
//

import UIKit

// MARK: - Hex Color Helper
public extension UIColor {
    convenience init(hex: String, alpha: CGFloat = 1.0) {
        var sanitized = hex.trimmingCharacters(in: .whitespacesAndNewlines).uppercased()
        if sanitized.hasPrefix("#") {
            sanitized.removeFirst()
        }
        var rgbValue: UInt64 = 0
        Scanner(string: sanitized).scanHexInt64(&rgbValue)

        let r = CGFloat((rgbValue & 0xFF0000) >> 16) / 255.0
        let g = CGFloat((rgbValue & 0x00FF00) >> 8) / 255.0
        let b = CGFloat(rgbValue & 0x0000FF) / 255.0
        self.init(red: r, green: g, blue: b, alpha: alpha)
    }
}

// MARK: - 1. Color Tokens
public enum SLXColor {

    // Brand Primary
    /// 闪留学主品牌黄 (#FFF202) - 主按钮、核心高亮、闪电图标
    public static let brandYellow       = UIColor(hex: "#FFF202")
    /// 主按钮按下态 (#FFE600)
    public static let brandYellowHover  = UIColor(hex: "#FFE600")
    /// 品牌浅黄背景 (#FFFDD6) - 顶部渐变底色、登录页底色、猜你想问卡片
    public static let brandYellowSoft   = UIColor(hex: "#FFFDD6")
    /// 品牌纯黑 (#000000) - 强描边、AppIcon底色、世界排名标签、用户气泡
    public static let brandBlack        = UIColor(hex: "#000000")
    /// 深色功能卡片底色 (#1A1A1A) - 学分转化卡片、我的积分条、名师咨询按钮
    public static let surfaceDark       = UIColor(hex: "#1A1A1A")

    // Neutral & Surface
    /// 纯白卡片与内容区背景 (#FFFFFF)
    public static let bgPrimary         = UIColor(hex: "#FFFFFF")
    /// 页面基础灰底 & 搜索框底色 (#F7F7F7)
    public static let bgPage            = UIColor(hex: "#F7F7F7")
    /// 弱化填充底色 (#F5F5F5) - 补充院校标签、次级胶囊
    public static let bgSubtle          = UIColor(hex: "#F5F5F5")
    /// 常规分割线与弱边框 (#E8E8E8)
    public static let borderDefault     = UIColor(hex: "#E8E8E8")
    /// 标志性粗描边 (#000000)
    public static let borderStrong      = UIColor(hex: "#000000")

    // Text Hierarchy
    /// 一级主文字 (#1A1A1A)
    public static let textPrimary       = UIColor(hex: "#1A1A1A")
    /// 二级辅助文字 (#666666)
    public static let textSecondary     = UIColor(hex: "#666666")
    /// 三级弱化/占位文字 (#999999)
    public static let textTertiary      = UIColor(hex: "#999999")
    /// 反白文字 (#FFFFFF)
    public static let textOnDark        = UIColor(hex: "#FFFFFF")

    // Semantic & Module Accents
    /// 语义橙 (#FF682C) - 冲刺院校、商城价格/积分、大神徽章、角标
    public static let semanticOrange    = UIColor(hex: "#FF682C")
    /// 语义蓝 (#1677FF) - 协议链接、认证蓝V、拍照翻译图标
    public static let semanticBlue      = UIColor(hex: "#1677FF")
    /// 语义青 (#2EC2C8) - 图表申请分布曲线
    public static let semanticTeal      = UIColor(hex: "#2EC2C8")
    /// 语义紫 (#8946EA) - 图表Offer分布曲线、专业库主题色
    public static let semanticPurple    = UIColor(hex: "#8946EA")
    /// 语义绿 (#1FC742) - 全球案例、成功提示
    public static let semanticGreen     = UIColor(hex: "#1FC742")
    /// 语义红 (#FF3B30) - 点赞红心、未读红点
    public static let semanticRed       = UIColor(hex: "#FF3B30")

    // AI Report Deep Indigo
    public static let reportIndigoStart = UIColor(hex: "#3F3492")
    public static let reportIndigoEnd   = UIColor(hex: "#362771")
}

// MARK: - 2. Gradient Presets
public enum SLXGradient {
    /// 首页/AI小闪/翻译页顶部品牌黄渐变 (#FFF202 -> #FFFDD6 -> #FFFFFF)
    public static func brandHeaderLayer(bounds: CGRect) -> CAGradientLayer {
        let layer = CAGradientLayer()
        layer.frame = bounds
        layer.colors = [
            SLXColor.brandYellow.cgColor,
            SLXColor.brandYellowSoft.cgColor,
            SLXColor.bgPrimary.cgColor
        ]
        layer.locations = [0.0, 0.55, 1.0]
        layer.startPoint = CGPoint(x: 0.5, y: 0.0)
        layer.endPoint = CGPoint(x: 0.5, y: 1.0)
        return layer
    }

    /// 录取率测试报告深紫渐变 (#3F3492 -> #362771)
    public static func reportHeaderLayer(bounds: CGRect) -> CAGradientLayer {
        let layer = CAGradientLayer()
        layer.frame = bounds
        layer.colors = [
            SLXColor.reportIndigoStart.cgColor,
            SLXColor.reportIndigoEnd.cgColor
        ]
        layer.startPoint = CGPoint(x: 0.0, y: 0.0)
        layer.endPoint = CGPoint(x: 1.0, y: 1.0)
        return layer
    }
}

// MARK: - 3. Typography Tokens (PingFang SC + Dynamic Type)
public enum SLXFont {
    private static func scaled(_ size: CGFloat, weight: UIFont.Weight, textStyle: UIFont.TextStyle) -> UIFont {
        let base = UIFont.systemFont(ofSize: size, weight: weight)
        return UIFontMetrics(forTextStyle: textStyle).scaledFont(for: base)
    }

    /// 24pt Bold - 页面大标题 (AI小闪问问、闪留学翻译)
    public static var displayLarge: UIFont { scaled(24, weight: .bold, textStyle: .title1) }
    /// 18pt Semibold - 导航栏标题、个人昵称
    public static var navTitle: UIFont     { scaled(18, weight: .semibold, textStyle: .headline) }
    /// 18pt Bold - 栏目主标题 (配合闪光笔刷)
    public static var sectionTitle: UIFont { scaled(18, weight: .bold, textStyle: .title3) }
    /// 16pt Semibold - 卡片标题、院校中文名、商品名
    public static var cardTitle: UIFont    { scaled(16, weight: .semibold, textStyle: .subheadline) }
    /// 14pt Regular - 正文、简介、AI对话
    public static var body: UIFont         { scaled(14, weight: .regular, textStyle: .body) }
    /// 14pt Medium - 按钮、筛选项、列表标题
    public static var bodyMedium: UIFont   { scaled(14, weight: .medium, textStyle: .body) }
    /// 12pt Regular - 英文副标题、地区、作者名
    public static var caption: UIFont      { scaled(12, weight: .regular, textStyle: .caption1) }
    /// 11pt Medium - 标签徽章文字 (世界、区域、冲刺院校)
    public static var badge: UIFont        { scaled(11, weight: .medium, textStyle: .caption2) }
    /// 10pt Medium - 底部 TabBar 标签
    public static var tabLabel: UIFont     { UIFont.systemFont(ofSize: 10, weight: .medium) }
}

// MARK: - 4. Spacing & Layout Grid (4pt Base)
public enum SLXSpacing {
    public static let xxs: CGFloat = 2
    public static let xs: CGFloat  = 4
    public static let sm: CGFloat  = 8
    public static let md: CGFloat  = 12
    public static let lg: CGFloat  = 16
    public static let xl: CGFloat  = 24
    public static let xxl: CGFloat = 32

    /// 页面左右标准安全边距
    public static let pageHorizontal: CGFloat = 16
    /// 双列网格间距 (首页核心入口、圈子瀑布流、商城列表)
    public static let gridGutter: CGFloat = 12
}

// MARK: - 5. Corner Radius Tokens
public enum SLXRadius {
    /// 4pt - 微型标签 (世界/区域)
    public static let xs: CGFloat = 4
    /// 8pt - 小图、名师头像、轻标签
    public static let sm: CGFloat = 8
    /// 12pt - 通用列表卡片、瀑布流卡片、商城卡片
    public static let md: CGFloat = 12
    /// 16pt - 首页核心模块卡片、AI欢迎卡、测评报告卡
    public static let lg: CGFloat = 16
    /// 24pt - 顶部渐变过渡到白色主体容器的大圆角
    public static let xl: CGFloat = 24
}

// MARK: - 6. Shadow & Border Tokens
public enum SLXShadow {
    public static func applyCardShadow(to layer: CALayer) {
        layer.shadowColor = SLXColor.brandBlack.cgColor
        layer.shadowOpacity = 0.06
        layer.shadowOffset = CGSize(width: 0, height: 4)
        layer.shadowRadius = 12
        layer.masksToBounds = false
    }

    public static func applyElevatedShadow(to layer: CALayer) {
        layer.shadowColor = SLXColor.brandBlack.cgColor
        layer.shadowOpacity = 0.10
        layer.shadowOffset = CGSize(width: 0, height: 8)
        layer.shadowRadius = 20
        layer.masksToBounds = false
    }
}

public enum SLXBorder {
    /// 闪留学标志性 2pt 纯黑描边
    public static let signatureWidth: CGFloat = 2.0
    /// 标准 1px 细分割线
    public static let hairlineWidth: CGFloat = 1.0 / UIScreen.main.scale
}

// MARK: - 7. Global Appearance Helper
public enum SLXTheme {
    public static func applyGlobalAppearance() {
        let navAppearance = UINavigationBarAppearance()
        navAppearance.configureWithTransparentBackground()
        navAppearance.titleTextAttributes = [
            .font: SLXFont.navTitle,
            .foregroundColor: SLXColor.textPrimary
        ]
        UINavigationBar.appearance().standardAppearance = navAppearance
        UINavigationBar.appearance().scrollEdgeAppearance = navAppearance
        UINavigationBar.appearance().tintColor = SLXColor.textPrimary

        let tabAppearance = UITabBarAppearance()
        tabAppearance.configureWithOpaqueBackground()
        tabAppearance.backgroundColor = SLXColor.bgPrimary
        tabAppearance.shadowColor = SLXColor.borderDefault
        UITabBar.appearance().standardAppearance = tabAppearance
        if #available(iOS 15.0, *) {
            UITabBar.appearance().scrollEdgeAppearance = tabAppearance
        }
        UITabBar.appearance().tintColor = SLXColor.brandBlack
        UITabBar.appearance().unselectedItemTintColor = SLXColor.textSecondary
    }
}
