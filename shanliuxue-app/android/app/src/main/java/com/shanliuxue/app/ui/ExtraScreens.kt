package com.shanliuxue.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.shanliuxue.app.data.slxStatus
import com.shanliuxue.app.data.str
import org.json.JSONObject

/**
 * 通用 H5 风格二级列表页：排名 / 专业库 / 案例 / 讲座 / 招生项目 / 学分转化 / 名师 /
 * 商城 / 优惠券 / 咨询记录 / 汇款 / 我的服务 / 其他测试。
 */
@Composable
fun ExtraListScreen(title: String, kind: String, onBack: () -> Unit, onAction: (String, JSONObject?) -> Unit) {
    var items by remember { mutableStateOf(listOf<JSONObject>()) }
    var data by remember { mutableStateOf(JSONObject()) }
    var loading by remember { mutableStateOf(true) }
    var boardDetail by remember { mutableStateOf<JSONObject?>(null) }
    var dialog by remember { mutableStateOf<String?>(null) }

    BackHandler(onBack = onBack)

    LaunchedEffect(kind) {
        loading = true
        when (kind) {
            "rankings" -> items = SlxApi.get("/app/ranking-boards?limit=50").items
            "majors" -> items = SlxApi.get("/app/majors?limit=100").items
            "cases" -> items = SlxApi.get("/app/cases?limit=100").items
            "lectures" -> items = SlxApi.get("/app/lectures?limit=100").items
            "projects" -> items = SlxApi.get("/app/enrollment-projects?limit=100").items
            "credit" -> items = SlxApi.get("/app/credit-transfer/projects?limit=50").items
            "rate" -> {
                val r = SlxApi.get("/app/rate-tests/entry")
                if (r.ok) { data = r.obj; items = r.obj.optJSONArray("hotUniversities")?.let { a -> (0 until a.length()).mapNotNull { a.optJSONObject(it) } } ?: emptyList() }
            }
            "teachers" -> items = SlxApi.get("/app/teachers?limit=100").items
            "mall" -> {
                val r = SlxApi.get("/app/mall/home")
                if (r.ok) {
                    data = r.obj
                    val arr = r.obj.optJSONArray("popularGoods")
                    if (arr != null) items = (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
                }
            }
            "coupon" -> items = SlxApi.get("/app/coupons?limit=50").items
            "otherTest" -> items = SlxApi.get("/app/other-tests?limit=50").items
            else -> items = emptyList()
        }
        loading = false
    }

    Column(modifier = Modifier.fillMaxSize().background(SlxColors.BgPage)) {
        SlxTopBar(title = title, onBack = onBack, modifier = Modifier.statusBarsPadding())
        Box(Modifier.fillMaxWidth().height(1.dp).background(SlxColors.BorderSoft))
        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { MutedText("正在加载…", 13) }
            kind == "rate" -> RateEntryContent(data, items) { u -> onAction("university", u) }
            kind == "remit" -> InfoPageContent(
                title = "留学汇款",
                desc = "闪留学联合正规持牌机构提供留学学费、住宿费与生活费跨境汇款服务，支持多币种实时汇率查询、材料在线审核与到账进度跟踪。",
                points = listOf("支持美元、英镑、澳元、港币、加元等主流币种", "学费直付院校，到账进度可查", "汇率透明，无隐形手续费", "专属顾问一对一协助材料准备"),
                button = "联系汇款顾问"
            ) { dialog = "已记录你的汇款咨询意向，顾问老师会尽快与你联系。" }
            kind == "service" -> ServiceContent(onAction)
            kind == "consult" -> InfoPageContent(
                title = "咨询记录",
                desc = "你暂时还没有咨询记录。可以在院校详情页点击「名师咨询」预约顾问老师，或直接前往名师列表选择适合你的老师。",
                points = listOf("名校背景顾问 1 对 1 规划", "选校定位 / 文书指导 / 申请全流程"),
                button = "去选名师"
            ) { onAction("teachers", null) }
            kind == "coupon" -> if (items.isEmpty()) SlxEmptyView(title = "暂无优惠券", subtitle = "关注闪留学活动，领取留学服务优惠券", image = R.drawable.so_empty_order)
            else Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.forEach { c -> ExtraCard(title = c.str("name", c.str("title", "优惠券")), body = c.str("description", c.str("scope", "可用于闪留学服务")), tag = c.str("status", "可领取")) }
            }
            kind == "rankings" -> if (items.isEmpty()) SlxEmptyView(title = "暂无排名数据") else Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.forEach { b ->
                    val inst = b.str("institutionName", "QS")
                    val color = when { inst.uppercase().contains("QS") -> SlxColors.Orange; inst.contains("泰晤士") -> SlxColors.Blue; else -> SlxColors.Purple }
                    Row(
                        modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp).clickable {
                            boardDetail = b
                        }.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(46.dp).clip(RoundedCornerShape(13.dp)).background(color), contentAlignment = Alignment.Center) {
                            Text(inst.take(3).uppercase(), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(b.str("name", "排行榜"), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(3.dp))
                            Text("${b.int("year").let { if (it > 0) it else 2026 }} 年 · ${b.int("universityCount")} 所院校", fontSize = 11.sp, color = SlxColors.TextTertiary)
                        }
                        SlxIcon("chevronRight", size = 18.dp, color = SlxColors.TextTertiary)
                    }
                }
            }
            kind == "cases" -> if (items.isEmpty()) SlxEmptyView(title = "暂无申请案例") else Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items.forEachIndexed { idx, c ->
                    Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp).padding(10.dp)) {
                        Image(painterResource(if (idx % 2 == 0) R.drawable.ex_photo_red else R.drawable.ex_photo_glass), contentDescription = null, contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1.9f).clip(RoundedCornerShape(12.dp)))
                        Spacer(Modifier.height(10.dp))
                        Text(c.str("title", "申请案例"), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                        Spacer(Modifier.height(5.dp))
                        Text(c.str("summary", c.str("description", "顾问老师 ${c.str("authorName", "闪留学")} · 获赞 ${c.int("likeCount")}")), fontSize = 12.sp, color = SlxColors.TextSecondary, lineHeight = 19.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val tags = c.optJSONArray("tags")
                            if (tags != null) for (i in 0 until tags.length()) {
                                val t = tags.optString(i); if (t.isNotBlank()) SlxTag(t, bg = SlxColors.YellowSoft, fg = Color(0xFF7A6A00), corner = SlxRadius.Pill, paddingH = 9.dp, paddingV = 4.dp, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
            kind == "lectures" -> if (items.isEmpty()) SlxEmptyView(title = "暂无科研讲座") else Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items.forEachIndexed { idx, l ->
                    val cover = listOf(R.drawable.cover_lecture_1, R.drawable.cover_lecture_2, R.drawable.cover_lecture_3, R.drawable.cover_lecture_4)[idx % 4]
                    Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp).clickable { dialog = "讲座《${l.str("title")}》已加入我的讲座日程（演示）。" }.padding(10.dp)) {
                        Image(painterResource(cover), contentDescription = l.str("title"), contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1.8f).clip(RoundedCornerShape(12.dp)))
                        Spacer(Modifier.height(10.dp))
                        Text(l.str("title", "科研讲座"), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                        Spacer(Modifier.height(5.dp))
                        Text("${l.str("speakerName", "资深名师")} · ${slxDate(l.str("publishedAt", l.str("startTime")))} · ${l.int("viewCount")} 次观看", fontSize = 11.sp, color = SlxColors.TextTertiary)
                    }
                }
            }
            kind == "majors" -> if (items.isEmpty()) SlxEmptyView(title = "暂无专业数据") else Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.forEach { m ->
                    Row(modifier = Modifier.fillMaxWidth().slxCard(corner = 14.dp, elevation = 2.dp).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(SlxColors.PurpleSoft), contentAlignment = Alignment.Center) {
                            Text(m.str("nameZh", "专").take(1), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.Purple)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(m.str("nameZh", m.str("name", "专业")), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                            Spacer(Modifier.height(2.dp))
                            Text(m.str("nameEn", m.str("category", "")), fontSize = 11.sp, color = SlxColors.TextTertiary)
                        }
                        SlxIcon("chevronRight", size = 17.dp, color = SlxColors.TextTertiary)
                    }
                }
            }
            kind == "teachers" -> if (items.isEmpty()) SlxEmptyView(title = "暂无入驻名师") else Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items.forEach { t ->
                    Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp).padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(painterResource(R.drawable.ex_teacher_avatar), contentDescription = "老师头像", contentScale = ContentScale.Crop, modifier = Modifier.size(52.dp).clip(CircleShape))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(t.str("name", "顾问老师") + " 老师", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                                    if (t.bool("verified", true)) {
                                        Spacer(Modifier.width(5.dp))
                                        Box(Modifier.size(16.dp).clip(CircleShape).background(SlxColors.Blue), contentAlignment = Alignment.Center) {
                                            SlxIcon("check", size = 10.dp, color = Color.White, strokeWidth = 2.6.dp)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(3.dp))
                                Text("${t.str("city", "全国")} · 粉丝 ${t.int("followerCount")}", fontSize = 11.sp, color = SlxColors.TextTertiary)
                            }
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(SlxRadius.Pill)).background(SlxColors.BrandYellow)
                                    .clickable { dialog = "已为你预约 ${t.str("name", "顾问老师")} 老师，顾问会尽快通过消息联系你（演示）。" }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) { Text("立即咨询", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack) }
                        }
                        Spacer(Modifier.height(10.dp))
                        val tags = t.optJSONArray("tags")
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (tags != null) for (i in 0 until tags.length()) {
                                val tag = tags.optString(i); if (tag.isNotBlank()) SlxTag(tag, bg = SlxColors.BgSubtle, fg = SlxColors.TextSecondary, corner = SlxRadius.Pill, paddingH = 9.dp, paddingV = 4.dp, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
            kind == "mall" -> if (items.isEmpty()) SlxEmptyView(title = "暂无商品", image = R.drawable.so_empty_order) else Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("热门好物", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                items.forEach { g ->
                    Row(modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.so_post_cover), contentDescription = g.str("name"), contentScale = ContentScale.Crop, modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(g.str("name", "留学好物"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(4.dp))
                            Text("${g.int("pointsPrice")} 积分 / ¥${g.obj("cashPrice").str("amount", "0")}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.Orange)
                            Spacer(Modifier.height(2.dp))
                            Text("已兑换 ${g.int("exchangedCount")} 件", fontSize = 10.sp, color = SlxColors.TextTertiary)
                        }
                    }
                }
            }
            kind == "projects" -> if (items.isEmpty()) SlxEmptyView(title = "暂无招生项目") else Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items.forEach { p ->
                    Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp).clickable { dialog = "已查看招生项目：${p.str("name", "项目")}" }.padding(14.dp)) {
                        Text(p.str("name", "招生项目"), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text("${p.str("universityNameZh", p.str("universityName", ""))} · ${p.str("duration", "")}", fontSize = 12.sp, color = SlxColors.TextSecondary)
                        Spacer(Modifier.height(8.dp))
                        Text("学费：${p.obj("tuition").str("amount", "—")} ${p.obj("tuition").str("currency", "")}", fontSize = 12.sp, color = SlxColors.TextTertiary)
                    }
                }
            }
            kind == "credit" -> if (items.isEmpty()) SlxEmptyView(title = "暂无学分转化项目") else Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items.forEach { p ->
                    Row(modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp).clickable { dialog = "学分转化项目：${p.str("name", "项目")}\n服务费：¥${p.obj("serviceFee").str("amount", "—")}\n可先咨询顾问了解可转学分与流程。" }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        SlxUniLogoBadge(44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.str("name", "学分转化项目"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(4.dp))
                            Text("${p.str("universityName", "")} · 服务费 ¥${p.obj("serviceFee").str("amount", "—")}", fontSize = 11.sp, color = SlxColors.TextTertiary)
                        }
                        SlxIcon("chevronRight", size = 18.dp, color = SlxColors.TextTertiary)
                    }
                }
            }
            kind == "otherTest" -> if (items.isEmpty()) SlxEmptyView(title = "暂无测评", subtitle = "其他测评陆续上线中") else Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.forEach { t -> ExtraCard(title = t.str("name", t.str("title", "测评")), body = t.str("description", "点击查看测评详情"), tag = t.str("status", "可参与")) }
            }
            else -> if (items.isEmpty()) SlxEmptyView(title = "暂无内容") else Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.forEach { it -> ExtraCard(title = it.str("title", it.str("name", "内容")), body = it.str("summary", it.str("intro", "")), tag = null) }
            }
        }
    }

    val board = boardDetail
    if (board != null) {
        var entries by remember(board) { mutableStateOf(listOf<JSONObject>()) }
        var loadingDetail by remember(board) { mutableStateOf(true) }
        LaunchedEffect(board) {
            val r = SlxApi.get("/app/ranking-boards/${board.str("boardId")}")
            if (r.ok) entries = r.obj.optJSONArray("entries")?.let { a -> (0 until a.length()).mapNotNull { a.optJSONObject(it) } }
                ?: r.obj.optJSONArray("items")?.let { a -> (0 until a.length()).mapNotNull { a.optJSONObject(it) } } ?: emptyList()
            loadingDetail = false
        }
        AlertDialog(
            onDismissRequest = { boardDetail = null },
            title = { Text(board.str("name", "排行榜"), fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (loadingDetail) Text("加载中…", fontSize = 13.sp, color = SlxColors.TextTertiary)
                    if (!loadingDetail && entries.isEmpty()) Text("榜单数据整理中", fontSize = 13.sp, color = SlxColors.TextTertiary)
                    entries.take(15).forEachIndexed { i, e ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(24.dp).clip(CircleShape).background(if (i < 3) SlxColors.BrandYellow else SlxColors.BgSubtle), contentAlignment = Alignment.Center) {
                                Text((e.int("rank").takeIf { it > 0 } ?: (i + 1)).toString(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(e.str("universityName", e.str("nameZh", "院校")), fontSize = 13.sp, color = SlxColors.TextPrimary, modifier = Modifier.weight(1f))
                            if (e.str("country").isNotEmpty()) Text(e.str("country"), fontSize = 11.sp, color = SlxColors.TextTertiary)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { boardDetail = null }) { Text("关闭") } }
        )
    }

    if (dialog != null) {
        AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("提示", fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = { Text(dialog!!, fontSize = 13.sp, lineHeight = 21.sp, color = SlxColors.TextSecondary) },
            confirmButton = { TextButton(onClick = { dialog = null }) { Text("知道了") } }
        )
    }
}

@Composable
private fun ExtraCard(title: String, body: String, tag: String?) {
    Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary, modifier = Modifier.weight(1f))
            if (!tag.isNullOrEmpty()) SlxTag(tag, bg = SlxColors.YellowSoft, fg = Color(0xFF7A6A00), corner = SlxRadius.Pill, paddingH = 10.dp, paddingV = 4.dp, fontSize = 10.sp)
        }
        if (body.isNotBlank()) {
            Spacer(Modifier.height(5.dp))
            Text(body, fontSize = 12.sp, color = SlxColors.TextSecondary, lineHeight = 19.sp)
        }
    }
}

@Composable
private fun RateEntryContent(data: JSONObject, hot: List<JSONObject>, onOpen: (JSONObject) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 20.dp, bg = SlxColors.BrandYellow, elevation = 3.dp).padding(18.dp)) {
            Text("录取率测试", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack)
            Spacer(Modifier.height(6.dp))
            Text("输入你的背景，一键查看目标院校录取率与冲刺/核心/保底梯度。", fontSize = 13.sp, color = SlxColors.BrandBlack.copy(alpha = 0.8f), lineHeight = 20.sp)
            Spacer(Modifier.height(10.dp))
            Text("已有 ${data.int("participantCount", 1)} 位同学参与测试", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.BrandBlack)
        }
        val ticker = data.optJSONArray("tickerItems")
        if (ticker != null && ticker.length() > 0) {
            Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp).padding(14.dp)) {
                Text("最新动态", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                Spacer(Modifier.height(8.dp))
                for (i in 0 until ticker.length()) {
                    Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(SlxColors.BrandYellow))
                        Spacer(Modifier.width(8.dp))
                        Text(ticker.optString(i), fontSize = 12.sp, color = SlxColors.TextSecondary)
                    }
                }
            }
        }
        Text("热门测试院校", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
        hot.forEach { u ->
            Row(modifier = Modifier.fillMaxWidth().slxCard(corner = 14.dp, elevation = 2.dp).clickable { onOpen(u) }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                SlxUniLogoBadge(42.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(u.str("nameZh", "院校"), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                    Text(u.str("nameEn"), fontSize = 11.sp, color = SlxColors.TextTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                SlxIcon("chevronRight", size = 18.dp, color = SlxColors.TextTertiary)
            }
        }
    }
}

@Composable
private fun InfoPageContent(title: String, desc: String, points: List<String>, button: String, onButton: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 20.dp, elevation = 3.dp).padding(18.dp)) {
            Box(Modifier.size(52.dp).clip(CircleShape).background(SlxColors.YellowSoft), contentAlignment = Alignment.Center) {
                SlxIcon("spark", size = 26.dp, color = SlxColors.BrandBlack, strokeWidth = 1.9.dp)
            }
            Spacer(Modifier.height(12.dp))
            Text(title, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
            Spacer(Modifier.height(8.dp))
            Text(desc, fontSize = 13.sp, color = SlxColors.TextSecondary, lineHeight = 21.sp)
            Spacer(Modifier.height(12.dp))
            points.forEach { p ->
                Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                    Box(Modifier.padding(top = 5.dp).size(6.dp).clip(CircleShape).background(SlxColors.BrandYellow))
                    Spacer(Modifier.width(8.dp))
                    Text(p, fontSize = 13.sp, color = SlxColors.TextPrimary, lineHeight = 20.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            SlxHardButton(text = button, onClick = onButton, modifier = Modifier.fillMaxWidth(), height = 46.dp)
        }
    }
}

@Composable
private fun ServiceContent(onAction: (String, JSONObject?) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("我的服务", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
        val services = listOf(
            Triple(R.drawable.ico_quiz, "录取率测试", "rate"),
            Triple(R.drawable.ico_rank, "排名大全", "rankings"),
            Triple(R.drawable.ico_major, "专业库", "majors"),
            Triple(R.drawable.ico_case, "全球案例", "cases"),
            Triple(R.drawable.ico_project, "招生项目", "projects"),
            Triple(R.drawable.ico_solution, "学分转化", "credit"),
            Triple(R.drawable.ico_teacher, "名师咨询", "teachers")
        )
        services.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { (icon, label, action) ->
                    Row(
                        modifier = Modifier.weight(1f).slxCard(corner = 16.dp, elevation = 2.dp).clickable { onAction(action, null) }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(painterResource(icon), contentDescription = label, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary, maxLines = 1)
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun TeacherStudentsScreen(onAction: (String, JSONObject?) -> Unit) {
    var items by remember { mutableStateOf(listOf<JSONObject>()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val r = SlxApi.get("/app/teacher/students?limit=50")
        if (r.ok) items = r.items else error = r.msg
        loading = false
    }
    Column(modifier = Modifier.fillMaxSize().background(SlxColors.BgPage).verticalScroll(rememberScrollState())) {
        Box(modifier = Modifier.fillMaxWidth().background(SlxColors.YellowHero).padding(top = 0.dp)) {
            Column(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("我的学生", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack)
                Spacer(Modifier.height(4.dp))
                Text("管理预约与咨询中的学生，跟进申请进度", fontSize = 12.sp, color = Color(0xFF4C4A00))
            }
        }
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (loading) MutedText("正在加载学生列表…", 13)
            if (error.isNotEmpty()) MutedText(error, 13)
            if (!loading && error.isEmpty() && items.isEmpty()) SlxEmptyView(title = "暂无学生", subtitle = "学生预约你的咨询后会显示在这里", image = R.drawable.so_empty_order)
            items.forEach { s ->
                Row(modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    SlxAvatarBadge(s.str("studentName", s.str("name", "学")).ifEmpty { "学" }, size = 44.dp, bg = SlxColors.YellowSoft)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.str("studentName", s.str("name", "学生")), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                        Spacer(Modifier.height(3.dp))
                        Text("${s.str("targetCountry", s.str("school", "—"))} · ${s.str("stage", s.str("progress", "咨询中"))}", fontSize = 11.sp, color = SlxColors.TextTertiary)
                    }
                    SlxTag(slxStatus(s.str("status", "PENDING")), bg = SlxColors.YellowSoft, fg = Color(0xFF7A6A00), corner = SlxRadius.Pill, paddingH = 10.dp, paddingV = 5.dp, fontSize = 10.sp)
                }
            }
        }
    }
}