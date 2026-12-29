package com.shanliuxue.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** H5 风格卡片：圆角 + 白底 + 柔影 */
fun Modifier.slxCard(
    corner: Dp = SlxRadius.Lg,
    bg: Color = SlxColors.BgPrimary,
    borderWidth: Dp = 0.dp,
    borderColor: Color = SlxColors.BrandBlack,
    elevation: Dp = 3.dp
): Modifier {
    val shape = RoundedCornerShape(corner)
    var m = this
    if (elevation > 0.dp) m = m.shadow(elevation, shape, clip = false)
    m = m.clip(shape).background(bg)
    if (borderWidth > 0.dp) m = m.border(borderWidth, borderColor, shape)
    return m
}

/** H5 黑色硬阴影 + 2dp 描边（2px 纯黑描边是视觉锚点） */
fun Modifier.slxHardShadow(
    shape: RoundedCornerShape = RoundedCornerShape(SlxRadius.Pill),
    bg: Color = SlxColors.BrandYellow,
    borderColor: Color = SlxColors.BrandBlack,
    borderWidth: Dp = 2.dp,
    shadowY: Dp = 3.dp
): Modifier = this.drawBehind {
    val sw = borderWidth.toPx()
    val sy = shadowY.toPx()
    val radius = CornerRadius(shape.topStart.toPx(size, this), shape.topStart.toPx(size, this))
    // 硬阴影（底部下沉 3dp）
    drawRoundRect(
        color = borderColor,
        topLeft = Offset(0f, sy),
        size = Size(size.width, (size.height - sy).coerceAtLeast(0f)),
        cornerRadius = radius
    )
    drawRoundRect(
        color = bg,
        topLeft = Offset(sw / 2, sw / 2),
        size = Size(size.width - sw, (size.height - sy - sw).coerceAtLeast(0f)),
        cornerRadius = radius
    )
    drawRoundRect(
        color = borderColor,
        topLeft = Offset(sw / 2, sw / 2),
        size = Size(size.width - sw, (size.height - sy - sw).coerceAtLeast(0f)),
        cornerRadius = radius,
        style = Stroke(width = sw)
    )
}

@Composable
fun SlxHardButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    bg: Color = SlxColors.BrandYellow,
    textColor: Color = SlxColors.BrandBlack,
    enabled: Boolean = true,
    height: Dp = 50.dp,
    corner: Dp = SlxRadius.Pill,
    fontSize: TextUnit = 16.sp,
    shadow: Dp = 3.dp,
    borderWidth: Dp = 2.dp,
    trailingIcon: String? = null
) {
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .height(height + shadow)
            .slxHardShadow(
                shape = shape,
                bg = if (enabled) bg else bg.copy(alpha = 0.5f),
                borderWidth = borderWidth,
                shadowY = shadow
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.TopCenter
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(height),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                color = textColor.copy(alpha = if (enabled) 1f else 0.5f)
            )
            if (trailingIcon != null) {
                Spacer(Modifier.size(6.dp))
                SlxIcon(trailingIcon, size = 20.dp, color = textColor.copy(alpha = if (enabled) 1f else 0.5f), strokeWidth = 2.dp)
            }
        }
    }
}

@Composable
fun SlxTag(
    text: String,
    bg: Color = SlxColors.BrandBlack,
    fg: Color = Color.White,
    modifier: Modifier = Modifier,
    corner: Dp = 6.dp,
    fontSize: TextUnit = 10.sp,
    paddingH: Dp = 7.dp,
    paddingV: Dp = 3.dp
) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(corner)).background(bg).padding(horizontal = paddingH, vertical = paddingV),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = fg, fontSize = fontSize, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/** 黄色圆校徽（H5 SLX.uniLogo 无真校徽时的兜底：黄底黑边圆 + “校”） */
@Composable
fun SlxUniLogoBadge(size: Dp = 56.dp, text: String = "校", modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(SlxColors.BrandYellow)
            .border(2.dp, SlxColors.BrandBlack, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = (size.value * 0.38f).sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack)
    }
}

@Composable
fun SlxAvatarBadge(
    text: String,
    size: Dp = 22.dp,
    bg: Color = SlxColors.YellowPale,
    fg: Color = SlxColors.TextPrimary,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size).clip(CircleShape).background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(text.take(1), fontSize = (size.value * 0.42f).sp, fontWeight = FontWeight.Bold, color = fg, maxLines = 1)
    }
}

/** 二级页面白色导航栏（左返回 + 居中标题 + 右侧扩展） */
@Composable
fun SlxTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(SlxColors.BgPrimary)
            .padding(horizontal = 12.dp)
    ) {
        if (onBack != null) {
            Box(
                modifier = Modifier.align(Alignment.CenterStart).size(40.dp).clip(CircleShape).clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) { SlxIcon("back", size = 24.dp, color = SlxColors.TextPrimary, strokeWidth = 2.dp) }
        }
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = SlxColors.TextPrimary,
            modifier = Modifier.align(Alignment.Center),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            content = actions
        )
    }
}

@Composable
fun SlxIconButton(
    kind: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    color: Color = SlxColors.BrandBlack,
    strokeWidth: Dp = 1.8.dp
) {
    Box(
        modifier = modifier.size(36.dp).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { SlxIcon(kind, size = size, color = color, strokeWidth = strokeWidth) }
}

@Composable
fun SlxEmptyView(title: String, subtitle: String = "", image: Int? = null, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 32.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (image != null) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = image),
                contentDescription = null,
                modifier = Modifier.size(140.dp),
                contentScale = androidx.compose.ui.layout.ContentScale.Fit
            )
        }
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.TextPrimary, textAlign = TextAlign.Center)
        if (subtitle.isNotEmpty()) Text(subtitle, fontSize = 12.sp, color = SlxColors.TextTertiary, textAlign = TextAlign.Center)
    }
}

@Composable
fun SlxPillChip(
    text: String,
    selected: Boolean = false,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    bgSelected: Color = SlxColors.BrandBlack,
    fgSelected: Color = SlxColors.BrandYellow
) {
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 30.dp)
            .clip(RoundedCornerShape(SlxRadius.Pill))
            .background(if (selected) bgSelected else SlxColors.BgPrimary)
            .border(1.dp, if (selected) bgSelected else SlxColors.Border, RoundedCornerShape(SlxRadius.Pill))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 12.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) fgSelected else SlxColors.TextSecondary, maxLines = 1)
    }
}