//
//  SLXTokens.kt
//  ShanliuxueDesignSystem (Android Native - Jetpack Compose)
//
//  闪留学 (Shanliuxue) Android 原生设计系统基础 Token
//  基准画布: 375dp x 812dp (对应设计稿 750x1624px @2x)
//

package com.shanliuxue.designsystem.tokens

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// MARK: - 1. Color Tokens
object SLXColor {
    // Brand Primary
    val BrandYellow       = Color(0xFFFFF202) // 主品牌黄 - 主按钮、高亮、闪电图标
    val BrandYellowHover  = Color(0xFFFFE600) // 主按钮按下态
    val BrandYellowSoft   = Color(0xFFFFFDD6) // 顶部渐变浅黄、猜你想问底色
    val BrandBlack        = Color(0xFF000000) // 2dp 品牌强描边、世界标签、用户气泡
    val SurfaceDark       = Color(0xFF1A1A1A) // 学分转化卡片、我的积分条、名师咨询按钮

    // Neutral & Surface
    val BgPrimary         = Color(0xFFFFFFFF) // 纯白卡片与内容区背景
    val BgPage            = Color(0xFFF7F7F7) // 页面基础灰底 & 搜索框底色
    val BgSubtle          = Color(0xFFF5F5F5) // 弱化填充底色 (补充院校、次级胶囊)
    val BorderDefault     = Color(0xFFE8E8E8) // 1px 分割线与弱边框
    val BorderStrong      = Color(0xFF000000) // 标志性 2dp 粗描边

    // Text Hierarchy
    val TextPrimary       = Color(0xFF1A1A1A) // 一级主文字
    val TextSecondary     = Color(0xFF666666) // 二级辅助文字
    val TextTertiary      = Color(0xFF999999) // 三级弱化/占位文字
    val TextOnDark        = Color(0xFFFFFFFF) // 反白文字

    // Semantic & Module Accents
    val SemanticOrange    = Color(0xFFFF682C) // 冲刺院校、商城积分/价格、大神徽章
    val SemanticBlue      = Color(0xFF1677FF) // 协议链接、蓝V认证、拍照翻译图标
    val SemanticTeal      = Color(0xFF2EC2C8) // 图表申请分布曲线
    val SemanticPurple    = Color(0xFF8946EA) // 图表Offer分布曲线、专业库主题色
    val SemanticGreen     = Color(0xFF1FC742) // 全球案例、成功提示
    val SemanticRed       = Color(0xFFFF3B30) // 点赞红心、未读红点

    // AI Report Deep Indigo
    val ReportIndigoStart = Color(0xFF3F3492)
    val ReportIndigoEnd   = Color(0xFF362771)
}

// MARK: - 2. Gradient Presets
object SLXGradient {
    val BrandHeaderBrush: Brush
        get() = Brush.verticalGradient(
            0.0f to SLXColor.BrandYellow,
            0.55f to SLXColor.BrandYellowSoft,
            1.0f to SLXColor.BgPrimary
        )

    val ReportHeaderBrush: Brush
        get() = Brush.linearGradient(
            colors = listOf(SLXColor.ReportIndigoStart, SLXColor.ReportIndigoEnd)
        )
}

// MARK: - 3. Typography Tokens (sp)
object SLXTypography {
    val DisplayLarge = TextStyle(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, color = SLXColor.TextPrimary)
    val NavTitle     = TextStyle(fontSize = 18.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold, color = SLXColor.TextPrimary)
    val SectionTitle = TextStyle(fontSize = 18.sp, lineHeight = 25.sp, fontWeight = FontWeight.Bold, color = SLXColor.TextPrimary)
    val CardTitle    = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, color = SLXColor.TextPrimary)
    val Body         = TextStyle(fontSize = 14.sp, lineHeight = 21.sp, fontWeight = FontWeight.Normal, color = SLXColor.TextPrimary)
    val BodyMedium   = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, color = SLXColor.TextPrimary)
    val Caption      = TextStyle(fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.Normal, color = SLXColor.TextSecondary)
    val Badge        = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium)
    val TabLabel     = TextStyle(fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.Medium)
}

// MARK: - 4. Spacing, Radius & Border Tokens (dp)
object SLXSpacing {
    val XXS = 2.dp
    val XS  = 4.dp
    val SM  = 8.dp
    val MD  = 12.dp
    val LG  = 16.dp
    val XL  = 24.dp
    val XXL = 32.dp

    val PageHorizontal = 16.dp
    val GridGutter     = 12.dp
}

object SLXRadius {
    val XS   = RoundedCornerShape(4.dp)
    val SM   = RoundedCornerShape(8.dp)
    val MD   = RoundedCornerShape(12.dp)
    val LG   = RoundedCornerShape(16.dp)
    val XLTop = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val Pill = RoundedCornerShape(50)
}

object SLXBorder {
    val SignatureWidth = 2.dp
    val HairlineWidth  = 1.dp
}

// MARK: - 5. Material 3 Theme Wrapper
private val SLXLightColorScheme = lightColorScheme(
    primary = SLXColor.BrandYellow,
    onPrimary = SLXColor.BrandBlack,
    secondary = SLXColor.SurfaceDark,
    onSecondary = SLXColor.TextOnDark,
    background = SLXColor.BgPage,
    onBackground = SLXColor.TextPrimary,
    surface = SLXColor.BgPrimary,
    onSurface = SLXColor.TextPrimary,
    outline = SLXColor.BorderDefault,
    error = SLXColor.SemanticRed
)

@Composable
fun ShanliuxueTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SLXLightColorScheme,
        content = content
    )
}
