//
//  SLXComponents.kt
//  ShanliuxueDesignSystem (Android Native - Jetpack Compose)
//
//  闪留学 (Shanliuxue) Android 核心可复用组件库
//

package com.shanliuxue.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shanliuxue.designsystem.tokens.*

// MARK: - 1. SLXButton (胶囊按钮)
enum class SLXButtonStyle { PrimaryYellow, PrimaryDark, Outline, Ghost }

@Composable
fun SLXButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: SLXButtonStyle = SLXButtonStyle.PrimaryYellow,
    enabled: Boolean = true
) {
    val containerColor = when (style) {
        SLXButtonStyle.PrimaryYellow -> SLXColor.BrandYellow
        SLXButtonStyle.PrimaryDark   -> SLXColor.SurfaceDark
        SLXButtonStyle.Outline       -> SLXColor.BgPrimary
        SLXButtonStyle.Ghost         -> Color.Transparent
    }
    val contentColor = when (style) {
        SLXButtonStyle.PrimaryYellow -> SLXColor.BrandBlack
        SLXButtonStyle.PrimaryDark   -> SLXColor.TextOnDark
        SLXButtonStyle.Outline       -> SLXColor.TextPrimary
        SLXButtonStyle.Ghost         -> SLXColor.TextSecondary
    }
    val border = if (style == SLXButtonStyle.Outline) BorderStroke(1.dp, SLXColor.BorderDefault) else null

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = SLXRadius.Pill,
        border = border,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
    ) {
        Text(text = text, style = SLXTypography.CardTitle.copy(color = contentColor))
    }
}

// MARK: - 2. SLXCard (卡片容器)
enum class SLXCardStyle { Elevated, SignatureBordered, DarkFeature, SoftYellow }

@Composable
fun SLXCard(
    modifier: Modifier = Modifier,
    style: SLXCardStyle = SLXCardStyle.Elevated,
    cornerRadius: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(cornerRadius)
    val bgColor = when (style) {
        SLXCardStyle.Elevated, SLXCardStyle.SignatureBordered -> SLXColor.BgPrimary
        SLXCardStyle.DarkFeature -> SLXColor.SurfaceDark
        SLXCardStyle.SoftYellow  -> SLXColor.BrandYellowSoft
    }

    var cardModifier = modifier
        .let { if (style == SLXCardStyle.Elevated || style == SLXCardStyle.SoftYellow) it.shadow(6.dp, shape, ambientColor = Color.Black.copy(alpha = 0.08f)) else it }
        .clip(shape)
        .background(bgColor)
        .let { if (style == SLXCardStyle.SignatureBordered) it.border(SLXBorder.SignatureWidth, SLXColor.BorderStrong, shape) else it }
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Column(modifier = cardModifier, content = content)
}

// MARK: - 3. SLXBadge (标签徽章)
enum class SLXBadgePreset { WorldRank, RegionRank, SprintSchool, CoreSchool, SafeSchool, MasterTag, PlainTag }

@Composable
fun SLXBadge(
    text: String,
    preset: SLXBadgePreset,
    modifier: Modifier = Modifier
) {
    val (bg, fg, shape, hPad, vPad) = when (preset) {
        SLXBadgePreset.WorldRank    -> listOf(SLXColor.BrandBlack, SLXColor.TextOnDark, SLXRadius.XS, 8.dp, 3.dp)
        SLXBadgePreset.RegionRank   -> listOf(SLXColor.BrandYellow, SLXColor.BrandBlack, SLXRadius.XS, 8.dp, 3.dp)
        SLXBadgePreset.SprintSchool -> listOf(SLXColor.SemanticOrange, SLXColor.TextOnDark, SLXRadius.SM, 12.dp, 5.dp)
        SLXBadgePreset.CoreSchool   -> listOf(SLXColor.BrandYellow, SLXColor.BrandBlack, SLXRadius.SM, 12.dp, 5.dp)
        SLXBadgePreset.SafeSchool   -> listOf(SLXColor.BgSubtle, SLXColor.TextSecondary, SLXRadius.SM, 12.dp, 5.dp)
        SLXBadgePreset.MasterTag    -> listOf(SLXColor.SemanticOrange, SLXColor.TextOnDark, SLXRadius.XS, 8.dp, 3.dp)
        SLXBadgePreset.PlainTag     -> listOf(SLXColor.BgPage, SLXColor.TextSecondary, SLXRadius.XS, 8.dp, 3.dp)
    }

    Box(
        modifier = modifier
            .clip(shape as androidx.compose.foundation.shape.RoundedCornerShape)
            .background(bg as Color)
            .padding(horizontal = hPad as Dp, vertical = vPad as Dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = SLXTypography.Badge.copy(color = fg as Color))
    }
}

// MARK: - 4. SLXSectionHeader (带品牌闪光笔刷的栏目标题)
@Composable
fun SLXSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = "更多 >",
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 36.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 6.dp, y = (-2).dp)
                    .width(26.dp)
                    .height(7.dp)
                    .rotate(-4f)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
                    .background(SLXColor.BrandYellow)
            )
            Text(text = title, style = SLXTypography.SectionTitle)
        }
        if (actionText != null && onActionClick != null) {
            Text(
                text = actionText,
                style = SLXTypography.Body.copy(color = SLXColor.TextSecondary),
                modifier = Modifier.clickable(onClick = onActionClick)
            )
        }
    }
}

// MARK: - 5. SLXSearchBar (胶囊搜索框 & 2dp黑框输入栏)
enum class SLXSearchBarStyle { SubtleGray, SignatureInput }

@Composable
fun SLXSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    style: SLXSearchBarStyle = SLXSearchBarStyle.SubtleGray,
    onSubmit: (() -> Unit)? = null
) {
    when (style) {
        SLXSearchBarStyle.SubtleGray -> {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(SLXRadius.Pill)
                    .background(SLXColor.BgPage)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = SLXColor.TextPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(placeholder, style = SLXTypography.Body.copy(color = SLXColor.TextTertiary))
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = SLXTypography.Body
                    )
                }
            }
        }
        SLXSearchBarStyle.SignatureInput -> {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(SLXRadius.Pill)
                    .background(SLXColor.BgPrimary)
                    .border(SLXBorder.SignatureWidth, SLXColor.BorderStrong, SLXRadius.Pill)
                    .padding(start = 18.dp, end = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(placeholder, style = SLXTypography.Body.copy(color = SLXColor.TextTertiary))
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = SLXTypography.Body
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(SLXColor.BrandYellow)
                        .clickable { onSubmit?.invoke() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "发送", tint = SLXColor.BrandBlack, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
