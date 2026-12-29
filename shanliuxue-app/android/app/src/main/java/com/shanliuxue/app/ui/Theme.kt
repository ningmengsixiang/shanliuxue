package com.shanliuxue.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues

/**
 * 闪留学设计 token（对齐 ShanliuxueDesignSystem/AI_SPEC/design-tokens.json v2.0.0 与 H5 --tokens）。
 * 页面禁止另造色值/圆角/阴影；H5 已有的 hero 黄、渐变辅助色在此集中登记。
 */
object SlxColors {
    val BrandYellow = Color(0xFFFFF202)
    val BrandYellowHover = Color(0xFFFFE600)
    val BrandYellowSoft = Color(0xFFFFFDD6)
    val YellowSoft = BrandYellowSoft
    val YellowHero = Color(0xFFFFF321)
    val YellowGradientTop = Color(0xFFFFFCCC)
    val YellowGradientMid = Color(0xFFFFFDE3)
    val YellowGradientBottom = Color(0xFFFFFEF7)

    val BrandBlack = Color(0xFF000000)
    val SurfaceDark = Color(0xFF1A1A1A)
    val SurfaceDarkCard = Color(0xFF1C1C1E)
    val BgPrimary = Color(0xFFFFFFFF)
    val BgPage = Color(0xFFF7F7F7)
    val BgSubtle = Color(0xFFF5F5F5)
    val Border = Color(0xFFE8E8E8)
    val BorderSoft = Color(0xFFEFEFEF)

    val TextPrimary = Color(0xFF1A1A1A)
    val TextSecondary = Color(0xFF666666)
    val TextTertiary = Color(0xFF999999)

    val Orange = Color(0xFFFF682C)
    val OrangeSoft = Color(0xFFFFF1E8)
    val Blue = Color(0xFF1677FF)
    val BlueSoft = Color(0xFFE8F3FF)
    val Teal = Color(0xFF2EC2C8)
    val TealSoft = Color(0xFFE7F8F9)
    val Purple = Color(0xFF8946EA)
    val PurpleSoft = Color(0xFFF1E8FF)
    val Green = Color(0xFF1FC742)
    val GreenSoft = Color(0xFFE8F8EC)
    val Red = Color(0xFFFF3B30)
    val RedSoft = Color(0xFFFFECEB)
    val YellowPale = Color(0xFFFFF9A8)
}

object SlxRadius {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Xl = 24.dp
    val Pill = 999.dp
}

private val SlxColorScheme = lightColorScheme(
    primary = SlxColors.BrandBlack,
    onPrimary = Color.White,
    secondary = SlxColors.BrandYellow,
    onSecondary = SlxColors.BrandBlack,
    background = SlxColors.BgPage,
    onBackground = SlxColors.TextPrimary,
    surface = SlxColors.BgPrimary,
    onSurface = SlxColors.TextPrimary
)

@Composable
fun SlxTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SlxColorScheme, typography = MaterialTheme.typography, content = content)
}

@Composable
fun SlxCard(
    modifier: Modifier = Modifier,
    corner: Dp = SlxRadius.Lg,
    padding: PaddingValues = PaddingValues(14.dp),
    background: Color = SlxColors.BgPrimary,
    border: BorderStroke? = BorderStroke(1.dp, SlxColors.Border),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(corner),
        colors = CardDefaults.cardColors(containerColor = background),
        border = border,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(padding), content = content
        )
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text = text, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary, modifier = modifier)
}

@Composable
fun MutedText(text: String, size: Int = 12, modifier: Modifier = Modifier) {
    Text(text = text, fontSize = size.sp, color = SlxColors.TextSecondary, modifier = modifier)
}