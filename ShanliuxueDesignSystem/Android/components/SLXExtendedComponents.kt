//
//  SLXExtendedComponents.kt
//  ShanliuxueDesignSystem (Android Native - Jetpack Compose)
//
//  闪留学 (Shanliuxue) Android 完整通用基础组件与专属业务组件扩展
//

package com.shanliuxue.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.shanliuxue.designsystem.tokens.*

// MARK: - 1. SLXNavigationBar (统一导航栏)
@Composable
fun SLXNavigationBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    isTransparent: Boolean = false,
    rightActionText: String? = null,
    onRightActionClick: (() -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth().background(if (isTransparent) Color.Transparent else SLXColor.BgPrimary)) {
        Box(modifier = Modifier.fillMaxWidth().height(44.dp).padding(horizontal = SLXSpacing.MD)) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "返回",
                tint = SLXColor.TextPrimary,
                modifier = Modifier.align(Alignment.CenterStart).size(28.dp).clickable(onClick = onBackClick)
            )
            Text(
                text = title,
                style = SLXTypography.NavTitle,
                modifier = Modifier.align(Alignment.Center)
            )
            if (rightActionText != null && onRightActionClick != null) {
                Text(
                    text = rightActionText,
                    style = SLXTypography.BodyMedium,
                    modifier = Modifier.align(Alignment.CenterEnd).clickable(onClick = onRightActionClick)
                )
            }
        }
        if (!isTransparent) {
            HorizontalDivider(thickness = 0.5.dp, color = SLXColor.BorderDefault)
        }
    }
}

// MARK: - 2. SLXCheckbox (筛选黄勾 / 商城橙勾)
enum class SLXCheckboxTheme { BrandYellow, SemanticOrange }

@Composable
fun SLXCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    theme: SLXCheckboxTheme = SLXCheckboxTheme.BrandYellow
) {
    val bgColor = when {
        !checked -> SLXColor.BgPrimary
        theme == SLXCheckboxTheme.BrandYellow -> SLXColor.BrandYellow
        else -> SLXColor.SemanticOrange
    }
    val borderColor = when {
        !checked -> SLXColor.BorderDefault
        theme == SLXCheckboxTheme.BrandYellow -> SLXColor.BrandBlack
        else -> SLXColor.SemanticOrange
    }
    val checkColor = if (theme == SLXCheckboxTheme.BrandYellow) SLXColor.BrandBlack else Color.White

    Box(
        modifier = modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.5.dp, borderColor, CircleShape)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(Icons.Default.Check, contentDescription = null, tint = checkColor, modifier = Modifier.size(13.dp))
        }
    }
}

// MARK: - 3. SLXFormRow (标准表单行)
@Composable
fun SLXFormRow(
    title: String,
    value: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    placeholder: String = "请选择",
    showArrow: Boolean = true
) {
    Column(modifier = modifier.fillMaxWidth().background(SLXColor.BgPrimary).clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth().height(52.dp).padding(horizontal = SLXSpacing.PageHorizontal),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = buildAnnotatedString {
                    append(title)
                    if (required) {
                        withStyle(SpanStyle(color = SLXColor.SemanticRed)) { append(" *") }
                    }
                },
                style = SLXTypography.BodyMedium
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (!value.isNullOrEmpty()) value else placeholder,
                    style = SLXTypography.Body.copy(color = if (!value.isNullOrEmpty()) SLXColor.TextPrimary else SLXColor.TextTertiary)
                )
                if (showArrow) {
                    Spacer(Modifier.width(SLXSpacing.XS))
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = SLXColor.TextTertiary, modifier = Modifier.size(18.dp))
                }
            }
        }
        HorizontalDivider(modifier = Modifier.padding(horizontal = SLXSpacing.PageHorizontal), thickness = 0.5.dp, color = SLXColor.BorderDefault)
    }
}

// MARK: - 4. SLXStepper (商城数量步进器)
@Composable
fun SLXStepper(
    count: Int,
    onCountChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .width(84.dp)
            .height(26.dp)
            .clip(SLXRadius.XS)
            .border(1.dp, SLXColor.BorderDefault, SLXRadius.XS),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f).fillMaxHeight().clickable { if (count > 1) onCountChange(count - 1) }, contentAlignment = Alignment.Center) {
            Text("−", style = SLXTypography.BodyMedium.copy(color = SLXColor.TextSecondary))
        }
        Box(modifier = Modifier.weight(1f).fillMaxHeight().background(SLXColor.BgPage), contentAlignment = Alignment.Center) {
            Text("$count", style = SLXTypography.Caption.copy(color = SLXColor.TextPrimary))
        }
        Box(modifier = Modifier.weight(1f).fillMaxHeight().clickable { onCountChange(count + 1) }, contentAlignment = Alignment.Center) {
            Text("+", style = SLXTypography.BodyMedium.copy(color = SLXColor.TextSecondary))
        }
    }
}

// MARK: - 5. SLXSegmentTabBar (品牌黄短条分段 Tab)
@Composable
fun SLXSegmentTabBar(
    titles: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().height(44.dp).background(SLXColor.BgPrimary).padding(horizontal = SLXSpacing.SM),
        verticalAlignment = Alignment.CenterVertically
    ) {
        titles.forEachIndexed { idx, title ->
            val selected = idx == selectedIndex
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().clickable { onSelect(idx) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    style = if (selected) SLXTypography.CardTitle else SLXTypography.Body.copy(color = SLXColor.TextSecondary)
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (selected) SLXColor.BrandYellow else Color.Transparent)
                )
            }
        }
    }
}

// MARK: - 6. SLXDailyTaskRow (专属组件: 积分每日任务行)
@Composable
fun SLXDailyTaskRow(
    title: String,
    rewardPoints: Int,
    actionText: String,
    isClaimable: Boolean,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable BoxScope.() -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth().height(64.dp).background(SLXColor.BgPrimary),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(SLXColor.BrandYellowSoft),
            contentAlignment = Alignment.Center,
            content = iconContent
        )
        Spacer(Modifier.width(SLXSpacing.MD))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = SLXTypography.BodyMedium)
            Text("奖励：${rewardPoints}积分", style = SLXTypography.Caption.copy(color = SLXColor.TextTertiary))
        }
        Box(
            modifier = Modifier
                .clip(SLXRadius.Pill)
                .background(if (isClaimable) SLXColor.BrandYellow else SLXColor.BgSubtle)
                .clickable(onClick = onActionClick)
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(actionText, style = SLXTypography.Caption.copy(color = SLXColor.TextPrimary))
        }
    }
}

// MARK: - 7. SLXPKCompareRow (专属组件: 院校大PK红蓝指标对比行)
@Composable
fun SLXPKCompareRow(
    leftValue: String,
    metricTitle: String,
    rightValue: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().height(40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(leftValue, style = SLXTypography.BodyMedium.copy(color = Color(0xFFE60044)), modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
        Text(metricTitle, style = SLXTypography.BodyMedium, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
        Text(rightValue, style = SLXTypography.BodyMedium.copy(color = Color(0xFF007AFF)), modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
    }
}
