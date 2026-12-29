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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues

object SlxColors {
    val BrandYellow = Color(0xFFFFF202)
    val BrandYellowSoft = Color(0xFFFFFDD6)
    val BrandBlack = Color(0xFF000000)
    val SurfaceDark = Color(0xFF1A1A1A)
    val BgPrimary = Color(0xFFFFFFFF)
    val BgPage = Color(0xFFF7F7F7)
    val BgSubtle = Color(0xFFF5F5F5)
    val Border = Color(0xFFE8E8E8)
    val TextPrimary = Color(0xFF1A1A1A)
    val TextSecondary = Color(0xFF666666)
    val TextTertiary = Color(0xFF999999)
    val Orange = Color(0xFFFF682C)
    val Green = Color(0xFF1FC742)
    val Red = Color(0xFFFF3B30)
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
    corner: Dp = 16.dp,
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
        Column(modifier = Modifier.padding(padding), content = content)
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
