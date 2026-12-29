package com.shanliuxue.app.ui

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shanliuxue.app.R
import com.shanliuxue.app.data.SlxApi
import com.shanliuxue.app.data.bool
import com.shanliuxue.app.data.int
import com.shanliuxue.app.data.obj
import com.shanliuxue.app.data.slxDate
import com.shanliuxue.app.data.slxIdentity
import com.shanliuxue.app.data.slxStatus
import com.shanliuxue.app.data.str
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun MeScreen(onAction: (String, JSONObject?) -> Unit) {
    val scope = rememberCoroutineScope()
    var refreshKey by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf(JSONObject()) }
    var favorites by remember { mutableStateOf(listOf<JSONObject>()) }
    var schoolList by remember { mutableStateOf(listOf<JSONObject>()) }
    var orders by remember { mutableStateOf(listOf<JSONObject>()) }
    var toast by remember { mutableStateOf("") }

    LaunchedEffect(refreshKey) {
        loading = true; error = ""
        val s = SlxApi.get("/app/me/summary")
        val f = SlxApi.get("/app/me/collections?limit=50")
        val sl = SlxApi.get("/app/me/school-list?limit=50")
        val o = SlxApi.get("/app/orders?limit=20")
        loading = false
        if (s.ok) {
            summary = s.obj
            favorites = f.items
            schoolList = sl.items
            orders = o.items
        } else if (s.code == 401) {
            onAction("logout", null)
        } else {
            error = s.msg.ifEmpty { "个人信息加载失败" }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(SlxColors.BgPage)) {
        // 顶部淡黄渐变背景
        Box(
            modifier = Modifier.fillMaxWidth().height(215.dp)
                .background(Brush.verticalGradient(0f to Color(0xFFFFF7B0), 0.42f to Color(0xFFFFFBD2), 1f to SlxColors.BgPage))
        )
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding()) {
            // 顶部图标行
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SlxIconButton("scan", onClick = { onAction("college", null) }, size = 25.dp, strokeWidth = 2.dp)
                Spacer(Modifier.weight(1f))
                SlxIconButton("headset", onClick = { onAction("consult", null) }, size = 25.dp, strokeWidth = 2.dp)
                Spacer(Modifier.width(14.dp))
                SlxIconButton("sun", onClick = { refreshKey++ }, size = 25.dp, strokeWidth = 2.dp)
                Spacer(Modifier.width(14.dp))
                SlxIconButton("chat", onClick = { onAction("messages", null) }, size = 25.dp, strokeWidth = 2.dp)
            }
            if (loading && summary.length() == 0) {
                Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) { MutedText("正在加载个人中心…", 13) }
            }
            if (error.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp).slxCard(corner = 16.dp).padding(16.dp)) {
                    Text(error, color = SlxColors.Red, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("点击重试", color = SlxColors.Blue, fontSize = 13.sp, modifier = Modifier.clickable { refreshKey++ })
                }
            }
            val user = summary.obj("user")
            val points = summary.obj("points")
            val pointsBalance = points.int("available", points.int("balance", user.int("pointsBalance")))
            val todayCheckedIn = points.bool("todayCheckedIn")
            val consecutiveDays = points.int("consecutiveCheckinDays")

            // 头像 + 昵称
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painterResource(R.drawable.so_me_avatar), contentDescription = "头像",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(72.dp).shadow(4.dp, CircleShape, clip = false).clip(CircleShape)
                        .border(2.dp, Color.White, CircleShape)
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            user.str("nickname", "闪友"), fontSize = 21.sp, fontWeight = FontWeight.ExtraBold,
                            color = SlxColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(6.dp))
                        Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(SlxColors.Blue), contentAlignment = Alignment.Center) {
                            SlxIcon("check", size = 11.dp, color = Color.White, strokeWidth = 2.8.dp)
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "关注 ${user.int("followingCount")}   粉丝 ${user.int("followerCount")}",
                        fontSize = 12.sp, color = SlxColors.TextSecondary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "${slxIdentity(user.str("identity", "UNDERGRADUATE"))} · ${user.str("phoneMasked", "")}",
                        fontSize = 11.sp, color = SlxColors.TextTertiary
                    )
                }
                Row(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onAction("profile", user) }.padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("个人主页", fontSize = 12.sp, color = SlxColors.TextSecondary)
                    Spacer(Modifier.width(2.dp))
                    SlxIcon("chevronRight", size = 15.dp, color = SlxColors.TextTertiary, strokeWidth = 1.8.dp)
                }
            }

            // 4 项统计卡
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 18.dp)
                    .slxCard(corner = 20.dp, elevation = 3.dp).padding(vertical = 15.dp, horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MeStat("${favorites.size}", "收藏", Modifier.weight(1f))
                MeStat("${schoolList.size}", "选校", Modifier.weight(1f))
                val bookingCount = summary.int("bookingCount", summary.int("appointmentCount", 0))
                MeStat(bookingCount.toString(), "预约", Modifier.weight(1f))
                MeStat(pointsBalance.toString(), "积分", Modifier.weight(1f))
            }

            // 4 个彩色入口
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 12.dp)
                    .slxCard(corner = 20.dp, elevation = 3.dp).padding(vertical = 16.dp, horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MeQuickEntry(R.drawable.so_me_mall, "商城") { onAction("mall", null) }
                MeQuickEntry(R.drawable.so_me_coupon, "优惠券") { onAction("coupon", null) }
                MeQuickEntry(R.drawable.so_me_consult, "咨询记录") { onAction("consult", null) }
                MeQuickEntry(R.drawable.so_me_remit, "汇款") { onAction("remit", null) }
            }

            // 黑色积分条 + 去签到
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 12.dp).height(52.dp)
                    .clip(RoundedCornerShape(16.dp)).background(SlxColors.SurfaceDarkCard).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SlxIcon("star", size = 19.dp, color = Color.White, filled = true)
                Spacer(Modifier.width(8.dp))
                Text("我的积分", fontSize = 13.sp, color = Color.White)
                Spacer(Modifier.width(8.dp))
                Text(pointsBalance.toString(), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandYellow)
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFF3A3212)).padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("连续签到 $consecutiveDays 天", fontSize = 10.sp, color = Color(0xFFE6C93A), maxLines = 1)
                }
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(SlxRadius.Pill)).background(SlxColors.BrandYellow)
                        .clickable {
                            if (todayCheckedIn) { toast = "今天已经签到啦，明天再来～"; return@clickable }
                            scope.launch {
                                val r = SlxApi.post("/app/me/checkins", JSONObject())
                                if (r.ok) {
                                    val gained = r.obj.int("rewardPoints", r.obj.int("pointsGained", r.obj.int("points", 1)))
                                    toast = "签到成功，积分 +$gained"
                                    refreshKey++
                                } else if (r.code == 401) {
                                    onAction("logout", null)
                                } else {
                                    toast = r.msg.ifEmpty { "签到失败，请稍后重试" }
                                }
                            }
                        }.padding(horizontal = 15.dp, vertical = 7.dp)
                ) {
                    Text(if (todayCheckedIn) "已签到" else "去签到", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack)
                }
            }

            // 4 项服务
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 12.dp)
                    .slxCard(corner = 20.dp, elevation = 3.dp).padding(vertical = 16.dp, horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MeServiceEntry("users", "我的服务") { onAction("service", null) }
                MeServiceEntry("pie", "录取率测试") { onAction("rate", null) }
                MeServiceEntry("edit", "其他测试") { onAction("otherTest", null) }
                MeServiceEntry("refresh", "学分转化") { onAction("credit", null) }
            }

            // 列表卡
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 12.dp)
                    .slxCard(corner = 20.dp, elevation = 3.dp).padding(vertical = 4.dp)
            ) {
                MeListRow("star", "我的收藏", null) { onAction("favorites", null) }
                MeDivider()
                MeListRow("bookmark", "我的选校", null) { onAction("schoolList", null) }
                MeDivider()
                MeListRow("bag", "我的订单", if (orders.isNotEmpty()) orders.size.toString() else null) { onAction("orders", null) }
                MeDivider()
                MeListRow("idcard", "实名认证", slxStatus(user.str("studentCertStatus"))) { onAction("cert", user) }
                MeDivider()
                MeListRow("user", "切换身份", slxIdentity(user.str("identity"))) { onAction("identity", null) }
                MeDivider()
                MeListRow("message", "消息通知", if (summary.int("unreadCount") > 0) "${summary.int("unreadCount")} 条未读" else null) { onAction("messages", null) }
            }

            // 退出登录
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 14.dp).height(46.dp)
                    .clip(RoundedCornerShape(14.dp)).background(Color.White)
                    .clickable { onAction("logout", null) },
                contentAlignment = Alignment.Center
            ) { Text("退出登录", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.Red) }
            Spacer(Modifier.height(24.dp))
        }

        if (toast.isNotEmpty()) {
            LaunchedEffect(toast) { kotlinx.coroutines.delay(2000); toast = "" }
            Box(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp, start = 24.dp, end = 24.dp)
                    .clip(RoundedCornerShape(12.dp)).background(Color.Black.copy(alpha = 0.82f)).padding(horizontal = 16.dp, vertical = 10.dp)
            ) { Text(toast, color = Color.White, fontSize = 13.sp) }
        }
    }
}

@Composable
private fun MeStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
        Spacer(Modifier.height(3.dp))
        Text(label, fontSize = 11.sp, color = SlxColors.TextSecondary)
    }
}

@Composable
private fun RowScope.MeQuickEntry(icon: Int, label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painterResource(icon), contentDescription = label, modifier = Modifier.size(42.dp), contentScale = ContentScale.Fit)
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 11.sp, color = SlxColors.TextPrimary, maxLines = 1)
    }
}

@Composable
private fun RowScope.MeServiceEntry(iconKind: String, label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(32.dp)) {
            Box(modifier = Modifier.align(Alignment.Center).size(30.dp), contentAlignment = Alignment.Center) {
                SlxIcon(iconKind, size = 26.dp, color = SlxColors.TextPrimary, strokeWidth = 1.9.dp)
            }
            Box(modifier = Modifier.align(Alignment.TopEnd).size(7.dp).clip(CircleShape).background(SlxColors.BrandYellow)
                .border(1.dp, SlxColors.BrandBlack, CircleShape))
        }
        Spacer(Modifier.height(5.dp))
        Text(label, fontSize = 11.sp, color = SlxColors.TextPrimary, maxLines = 1)
    }
}

@Composable
private fun MeListRow(iconKind: String, title: String, trailing: String?, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(52.dp).clickable(onClick = onClick).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SlxIcon(iconKind, size = 22.dp, color = SlxColors.TextPrimary, strokeWidth = 1.9.dp)
        Spacer(Modifier.width(14.dp))
        Text(title, fontSize = 15.sp, color = SlxColors.TextPrimary, modifier = Modifier.weight(1f))
        if (!trailing.isNullOrEmpty()) {
            Text(trailing, fontSize = 11.sp, color = SlxColors.TextTertiary)
            Spacer(Modifier.width(4.dp))
        }
        SlxIcon("chevronRight", size = 17.dp, color = Color(0xFFC8C8C8), strokeWidth = 1.9.dp)
    }
}

@Composable
private fun MeDivider() {
    Box(Modifier.fillMaxWidth().padding(start = 52.dp, end = 16.dp).height(1.dp).background(Color(0xFFF1F1F1)))
}

/* =====================================================================
   个人主页
   ===================================================================== */
@Composable
fun ProfileScreen(user: JSONObject, onBack: () -> Unit, onAction: (String, JSONObject?) -> Unit) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().background(SlxColors.BgPage)) {
        SlxTopBar(title = "个人主页", onBack = onBack, modifier = Modifier.statusBarsPadding())
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth().slxCard(corner = 20.dp, elevation = 3.dp).padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(painterResource(R.drawable.so_me_avatar), contentDescription = "头像", contentScale = ContentScale.Crop,
                    modifier = Modifier.size(86.dp).clip(CircleShape).border(3.dp, Color.White, CircleShape))
                Spacer(Modifier.height(12.dp))
                Text(user.str("nickname", "闪友"), fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text("${slxIdentity(user.str("identity"))} · ${user.str("phoneMasked")}", fontSize = 12.sp, color = SlxColors.TextSecondary)
                if (user.str("bio").isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(user.str("bio"), fontSize = 13.sp, color = SlxColors.TextPrimary, lineHeight = 21.sp)
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SlxTag("学生实名 ${slxStatus(user.str("studentCertStatus"))}", bg = if (user.str("studentCertStatus") == "APPROVED") SlxColors.GreenSoft else SlxColors.BgSubtle,
                        fg = if (user.str("studentCertStatus") == "APPROVED") Color(0xFF15803D) else SlxColors.TextSecondary, corner = SlxRadius.Pill, paddingH = 10.dp, paddingV = 5.dp, fontSize = 11.sp)
                    SlxTag("教师认证 ${slxStatus(user.str("teacherCertStatus"))}", bg = SlxColors.BgSubtle, fg = SlxColors.TextSecondary, corner = SlxRadius.Pill, paddingH = 10.dp, paddingV = 5.dp, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp).padding(vertical = 2.dp)) {
                MeListRow("idcard", "实名认证", slxStatus(user.str("studentCertStatus"))) { onAction("cert", user) }
                MeDivider()
                MeListRow("message", "消息通知", null) { onAction("messages", null) }
                MeDivider()
                MeListRow("user", "切换身份", slxIdentity(user.str("identity"))) { onAction("identity", null) }
                MeDivider()
                MeListRow("star", "我的收藏", null) { onAction("favorites", null) }
                MeDivider()
                MeListRow("bookmark", "我的选校", null) { onAction("schoolList", null) }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

/* =====================================================================
   我的收藏
   ===================================================================== */
@Composable
fun FavoritesScreen(onBack: () -> Unit, onAction: (String, JSONObject?) -> Unit) {
    BackHandler(onBack = onBack)
    var items by remember { mutableStateOf(listOf<JSONObject>()) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        val r = SlxApi.get("/app/me/collections?limit=100")
        items = r.items
        loading = false
    }
    Column(modifier = Modifier.fillMaxSize().background(SlxColors.BgPage)) {
        SlxTopBar(title = "我的收藏", onBack = onBack, modifier = Modifier.statusBarsPadding())
        if (loading) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { MutedText("加载中…", 13) }
        else if (items.isEmpty()) SlxEmptyView(title = "还没有收藏", subtitle = "去院校库收藏心仪院校吧", image = R.drawable.so_empty_fav)
        else Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.forEach { f ->
                Row(
                    modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp).clickable {
                        val target = f.obj("target").let { if (it.length() > 0) it else f }
                        onAction("university", JSONObject().put("universityId", f.str("targetId", target.str("universityId"))).put("nameZh", f.str("title", target.str("nameZh", "院校"))))
                    }.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SlxUniLogoBadge(44.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(f.str("title", f.str("targetTitle", f.str("nameZh", f.str("name", "收藏的院校")))), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                        Spacer(Modifier.height(3.dp))
                        Text("院校 · 收藏于 ${slxDate(f.str("savedAt", f.str("createdAt")))}", fontSize = 11.sp, color = SlxColors.TextTertiary)
                    }
                    SlxIcon("chevronRight", size = 18.dp, color = SlxColors.TextTertiary)
                }
            }
        }
    }
}

/* =====================================================================
   我的选校
   ===================================================================== */
@Composable
fun SchoolListScreen(onBack: () -> Unit, onAction: (String, JSONObject?) -> Unit) {
    BackHandler(onBack = onBack)
    var items by remember { mutableStateOf(listOf<JSONObject>()) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        val r = SlxApi.get("/app/me/school-list?limit=100")
        items = r.items
        loading = false
    }
    Column(modifier = Modifier.fillMaxSize().background(SlxColors.BgPage)) {
        SlxTopBar(title = "我的选校", onBack = onBack, modifier = Modifier.statusBarsPadding())
        if (loading) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { MutedText("加载中…", 13) }
        else if (items.isEmpty()) SlxEmptyView(title = "还没有选校方案", subtitle = "去院校详情页加入选校清单，开启你的留学规划", image = R.drawable.so_empty_order)
        else Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.forEach { s ->
                Row(
                    modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp).clickable {
                        onAction("university", JSONObject().put("universityId", s.str("universityId")).put("nameZh", s.str("universityName", s.str("nameZh", "院校"))))
                    }.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SlxUniLogoBadge(44.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.str("universityName", s.str("nameZh", s.str("title", "院校"))), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                        Spacer(Modifier.height(3.dp))
                        Text("批次/优先级：${s.str("priority", s.str("tier", "核心")).let { if (it.isBlank()) "核心" else it }} · 加入于 ${slxDate(s.str("addedAt", s.str("createdAt")))}", fontSize = 11.sp, color = SlxColors.TextTertiary)
                    }
                    SlxTag(s.str("priority", s.str("tier", "核心")).let { if (it.isBlank()) "核心" else it }, bg = SlxColors.YellowSoft, fg = Color(0xFF7A6A00), corner = SlxRadius.Pill, paddingH = 10.dp, paddingV = 5.dp, fontSize = 11.sp)
                }
            }
        }
    }
}

/* =====================================================================
   我的订单
   ===================================================================== */
@Composable
fun OrdersScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    var items by remember { mutableStateOf(listOf<JSONObject>()) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        val r = SlxApi.get("/app/orders?limit=50")
        items = r.items
        loading = false
    }
    Column(modifier = Modifier.fillMaxSize().background(SlxColors.BgPage)) {
        SlxTopBar(title = "我的订单", onBack = onBack, modifier = Modifier.statusBarsPadding())
        if (loading) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { MutedText("加载中…", 13) }
        else if (items.isEmpty()) SlxEmptyView(title = "暂无订单", subtitle = "去商城看看留学好物吧", image = R.drawable.so_empty_order)
        else Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items.forEach { o ->
                Row(modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.so_post_cover), contentDescription = null, contentScale = ContentScale.Crop,
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        val goods = o.optJSONArray("goodsPreview")
                        val first = if (goods != null && goods.length() > 0) goods.optJSONObject(0) else null
                        Text(first?.str("name", "")?.ifEmpty { null } ?: o.str("goodsPreview", "闪留学订单"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(4.dp))
                        Text("订单号：${o.str("orderNo")}", fontSize = 11.sp, color = SlxColors.TextTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val payable = o.obj("payable")
                            val amount = payable.str("amount", o.str("payable", "0"))
                            Text("¥$amount", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                            Spacer(Modifier.weight(1f))
                            SlxTag(slxStatus(o.str("status")), bg = SlxColors.YellowSoft, fg = Color(0xFF7A6A00), corner = SlxRadius.Pill, paddingH = 9.dp, paddingV = 4.dp, fontSize = 10.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(slxDate(o.str("createdAt")), fontSize = 10.sp, color = SlxColors.TextTertiary)
                    }
                }
            }
        }
    }
}

/* =====================================================================
   实名认证
   ===================================================================== */
@Composable
fun CertScreen(user: JSONObject, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val student = user.str("studentCertStatus", "NONE")
    val teacher = user.str("teacherCertStatus", "NONE")
    Column(modifier = Modifier.fillMaxSize().background(SlxColors.BgPage)) {
        SlxTopBar(title = "实名认证", onBack = onBack, modifier = Modifier.statusBarsPadding())
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 20.dp, elevation = 3.dp).padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(64.dp).clip(CircleShape).background(if (student == "APPROVED") SlxColors.GreenSoft else SlxColors.YellowSoft), contentAlignment = Alignment.Center) {
                    SlxIcon(if (student == "APPROVED") "shield" else "idcard", size = 32.dp, color = if (student == "APPROVED") SlxColors.Green else SlxColors.BrandBlack, strokeWidth = 1.9.dp)
                }
                Spacer(Modifier.height(12.dp))
                Text("学生实名认证", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                Spacer(Modifier.height(6.dp))
                SlxTag(slxStatus(student), bg = if (student == "APPROVED") SlxColors.Green else SlxColors.YellowSoft,
                    fg = if (student == "APPROVED") Color.White else Color(0xFF7A6A00), corner = SlxRadius.Pill, paddingH = 14.dp, paddingV = 6.dp, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                Text(
                    when (student) {
                        "APPROVED" -> "已完成实名认证，可正常使用选校、预约名师、社区发帖与订单服务。"
                        "PENDING" -> "实名资料已提交，平台正在审核，预计 1-2 个工作日内完成。"
                        "REJECTED" -> "实名认证未通过，请核对证件信息后重新提交。"
                        else -> "完成实名认证后可解锁完整留学咨询与订单服务。"
                    },
                    fontSize = 13.sp, color = SlxColors.TextSecondary, lineHeight = 21.sp
                )
            }
            Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp).padding(16.dp)) {
                Text("认证信息", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                Spacer(Modifier.height(10.dp))
                CertRow("姓名", user.str("nickname", "—"))
                CertRow("手机号", user.str("phoneMasked", "—"))
                CertRow("当前身份", slxIdentity(user.str("identity")))
                CertRow("教师认证", slxStatus(teacher))
            }
        }
    }
}

@Composable
private fun CertRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
        Text(label, fontSize = 13.sp, color = SlxColors.TextSecondary, modifier = Modifier.width(86.dp))
        Text(value, fontSize = 13.sp, color = SlxColors.TextPrimary, fontWeight = FontWeight.Medium)
    }
}