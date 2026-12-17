//
//  SLXBusinessComponents.kt
//  ShanliuxueDesignSystem (Android Native - Jetpack Compose)
//
//  闪留学 (Shanliuxue) Android 高频业务组件
//

package com.shanliuxue.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shanliuxue.designsystem.tokens.*

// MARK: - 1. SLXUniversityItem (院校列表卡片)
@Composable
fun SLXUniversityItem(
    cnName: String,
    enName: String,
    location: String,
    worldRank: String,
    regionRank: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    logoContent: @Composable BoxScope.() -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(SLXColor.BgPrimary)
            .clickable(onClick = onClick)
            .padding(horizontal = SLXSpacing.PageHorizontal, vertical = SLXSpacing.LG),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .border(1.dp, SLXColor.BorderDefault, CircleShape)
                .background(SLXColor.BgPrimary),
            contentAlignment = Alignment.Center,
            content = logoContent
        )
        Spacer(Modifier.width(SLXSpacing.MD))
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(cnName, style = SLXTypography.CardTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = SLXColor.TextPrimary, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(SLXSpacing.XS))
            Text(enName, style = SLXTypography.Caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(SLXSpacing.XS))
            Text(location, style = SLXTypography.Caption.copy(color = SLXColor.TextTertiary))
            Spacer(Modifier.height(SLXSpacing.SM))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SLXBadge("世界", SLXBadgePreset.WorldRank)
                Spacer(Modifier.width(SLXSpacing.SM))
                Text("世界综合排名：$worldRank", style = SLXTypography.Caption.copy(color = SLXColor.TextPrimary))
            }
            Spacer(Modifier.height(SLXSpacing.XS))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SLXBadge("区域", SLXBadgePreset.RegionRank)
                Spacer(Modifier.width(SLXSpacing.SM))
                Text("区域综合排名：$regionRank", style = SLXTypography.Caption.copy(color = SLXColor.TextPrimary))
            }
        }
    }
}

// MARK: - 2. SLXTeacherItem (资深名师卡片)
@Composable
fun SLXTeacherItem(
    name: String,
    city: String,
    isMaster: Boolean,
    tags: List<String>,
    countries: String,
    specialty: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    avatarContent: @Composable BoxScope.() -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(SLXColor.BgPrimary)
            .clickable(onClick = onClick)
            .padding(horizontal = SLXSpacing.PageHorizontal, vertical = SLXSpacing.MD),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .width(80.dp)
                .height(88.dp)
                .clip(SLXRadius.SM)
                .background(SLXColor.BgSubtle),
            content = avatarContent
        )
        Spacer(Modifier.width(SLXSpacing.MD))
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(name, style = SLXTypography.CardTitle)
                Text("📍$city", style = SLXTypography.Caption.copy(color = SLXColor.TextTertiary))
            }
            Spacer(Modifier.height(SLXSpacing.XS))
            Row(horizontalArrangement = Arrangement.spacedBy(SLXSpacing.XS)) {
                if (isMaster) SLXBadge("大神", SLXBadgePreset.MasterTag)
                tags.take(2).forEach { SLXBadge(it, SLXBadgePreset.PlainTag) }
            }
            Spacer(Modifier.height(SLXSpacing.XS))
            Text("擅长国家：$countries", style = SLXTypography.Caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(SLXSpacing.XXS))
            Text("擅长业务：$specialty", style = SLXTypography.Caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// MARK: - 3. SLXWaterfallPostCard (圈子双列瀑布流卡片)
@Composable
fun SLXWaterfallPostCard(
    title: String,
    author: String,
    likes: Int,
    isLiked: Boolean,
    onClick: () -> Unit,
    onLikeClick: () -> Unit,
    modifier: Modifier = Modifier,
    coverContent: @Composable BoxScope.() -> Unit = {}
) {
    SLXCard(modifier = modifier, style = SLXCardStyle.Elevated, cornerRadius = 12.dp, onClick = onClick) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.87f)
                .background(SLXColor.BgSubtle),
            content = coverContent
        )
        Column(modifier = Modifier.padding(SLXSpacing.SM)) {
            Text(title, style = SLXTypography.BodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(SLXSpacing.SM))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(SLXColor.BgSubtle))
                    Spacer(Modifier.width(SLXSpacing.XS))
                    Text(author, style = SLXTypography.Caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(onClick = onLikeClick)) {
                    Icon(
                        imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isLiked) SLXColor.SemanticRed else SLXColor.TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text("$likes", style = SLXTypography.Caption)
                }
            }
        }
    }
}

// MARK: - 4. SLXProductCard (积分商城商品卡片)
@Composable
fun SLXProductCard(
    title: String,
    points: Int,
    originalPrice: String,
    soldCount: Int,
    onClick: () -> Unit,
    onCartClick: () -> Unit,
    modifier: Modifier = Modifier,
    coverContent: @Composable BoxScope.() -> Unit = {}
) {
    SLXCard(modifier = modifier, style = SLXCardStyle.Elevated, cornerRadius = 12.dp, onClick = onClick) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f).background(SLXColor.BgSubtle), content = coverContent)
        Column(modifier = Modifier.padding(SLXSpacing.SM)) {
            Text(title, style = SLXTypography.BodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(SLXSpacing.XS))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${points}积分", style = SLXTypography.CardTitle.copy(color = SLXColor.SemanticOrange))
                Spacer(Modifier.width(SLXSpacing.XS))
                Text(
                    originalPrice,
                    style = SLXTypography.Caption.copy(color = SLXColor.TextTertiary, textDecoration = TextDecoration.LineThrough)
                )
            }
            Spacer(Modifier.height(SLXSpacing.XS))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${soldCount}件已兑换", style = SLXTypography.Caption.copy(color = SLXColor.TextTertiary))
                Box(
                    modifier = Modifier.size(30.dp).clip(CircleShape).background(SLXColor.SemanticOrange).clickable(onClick = onCartClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = "加入购物车", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// MARK: - 5. SLXChatBubble (AI 小闪聊天气泡)
enum class SLXChatSender { AI, User }

@Composable
fun SLXChatBubble(
    text: String,
    sender: SLXChatSender,
    modifier: Modifier = Modifier
) {
    val isUser = sender == SLXChatSender.User
    SLXCard(
        modifier = modifier,
        style = if (isUser) SLXCardStyle.DarkFeature else SLXCardStyle.Elevated,
        cornerRadius = 12.dp
    ) {
        Box(
            modifier = Modifier
                .background(if (isUser) SLXColor.BrandBlack else SLXColor.BgPrimary)
                .padding(horizontal = SLXSpacing.LG, vertical = SLXSpacing.MD)
        ) {
            Text(
                text = text,
                style = SLXTypography.Body.copy(color = if (isUser) SLXColor.TextOnDark else SLXColor.TextPrimary)
            )
        }
    }
}
