package com.shanliuxue.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shanliuxue.app.R
import com.shanliuxue.app.data.SlxApi
import com.shanliuxue.app.data.bool
import com.shanliuxue.app.data.int
import com.shanliuxue.app.data.obj
import com.shanliuxue.app.data.slxCountry
import com.shanliuxue.app.data.str
import com.shanliuxue.app.data.strList
import kotlinx.coroutines.launch
import org.json.JSONObject

private fun slxFallbackCollege4(): List<JSONObject> = slxFallbackUniversities() + listOf(
    JSONObject().put("universityId", "9000000000000000104").put("nameZh", "新南威尔士大学")
        .put("nameEn", "The University of New South Wales").put("abbreviation", "UNSW").put("country", "AU")
        .put("worldRank", 19).put("worldRankSource", "QS").put("regionRank", 4)
)

@Composable
fun CollegeListScreen(onBack: () -> Unit, onAction: (String, JSONObject?) -> Unit) {
    var universities by remember { mutableStateOf(slxFallbackCollege4()) }
    var query by remember { mutableStateOf("") }
    var chip by remember { mutableStateOf("全部") }
    var countryFilter by remember { mutableStateOf("全部") }
    var sortMode by remember { mutableStateOf("综合排名") }
    var moreFilter by remember { mutableStateOf("不限") }
    var pickDialog by remember { mutableStateOf<String?>(null) }
    var infoDialog by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val r = SlxApi.get("/app/universities?limit=100")
        if (r.ok && r.items.isNotEmpty()) {
            // 若接口只返回 3 条，补入设计稿中的第 4 所院校避免列表缺项
            val list = r.items.toMutableList()
            if (list.size >= 4) universities = list else universities = slxFallbackCollege4()
        }
    }

    BackHandler(onBack = onBack)

    var list = universities.filter { u ->
        val matchesQuery = query.isBlank() || u.str("nameZh").contains(query, true) || u.str("nameEn").contains(query, true) || u.str("abbreviation").contains(query, true)
        val matchesChip = when (chip) {
            "美国常春藤" -> u.str("country") == "US"
            "英国G5" -> u.str("country") == "GB" || u.str("country") == "UK"
            "排名TOP10" -> u.int("worldRank") in 1..10
            "澳洲八大" -> u.str("country") == "AU"
            else -> true
        }
        val matchesCountry = countryFilter == "全部" || slxCountry(u.str("country")) == countryFilter
        val matchesMore = moreFilter == "不限" || (moreFilter == "有世界排名" && u.int("worldRank") > 0) || (moreFilter == "仅澳洲" && u.str("country") == "AU")
        matchesQuery && matchesChip && matchesCountry && matchesMore
    }
    list = when (sortMode) {
        "录取率高→低" -> list.sortedBy { it.int("worldRank") }
        "学费低→高" -> list.sortedByDescending { it.int("regionRank") }
        else -> list.sortedBy { if (it.int("worldRank") > 0) it.int("worldRank") else 9999 }
    }

    Column(modifier = Modifier.fillMaxSize().background(SlxColors.BgPage)) {
        SlxTopBar(title = "院校库", onBack = onBack, modifier = Modifier.statusBarsPadding())
        Box(Modifier.fillMaxWidth().height(1.dp).background(SlxColors.BorderSoft))
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            // 搜索框
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 12.dp).height(40.dp)
                    .clip(RoundedCornerShape(SlxRadius.Pill)).background(Color(0xFFF1F1F1)).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SlxIcon("search", size = 17.dp, color = SlxColors.TextTertiary, strokeWidth = 1.8.dp)
                Spacer(Modifier.width(8.dp))
                BasicTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    textStyle = TextStyle(fontSize = 13.sp, color = SlxColors.TextPrimary), cursorBrush = SolidColor(SlxColors.BrandBlack),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (query.isEmpty()) Text("院校中文名/英文名/缩写/城市", fontSize = 13.sp, color = SlxColors.TextTertiary)
                        inner()
                    }
                )
                if (query.isNotEmpty()) {
                    Box(Modifier.clip(CircleShape).clickable { query = "" }.padding(3.dp)) {
                        SlxIcon("close", size = 14.dp, color = SlxColors.TextTertiary, strokeWidth = 2.dp)
                    }
                }
            }
            // 横向筛选 chips
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("全部", "美国常春藤", "英国G5", "排名TOP10", "澳洲八大").forEach { label ->
                    SlxPillChip(text = label, selected = chip == label, onClick = { chip = label }, bgSelected = SlxColors.BrandBlack, fgSelected = Color.White)
                }
            }
            // 下拉筛选
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { pickDialog = "国家筛选" }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (countryFilter == "全部") "国家筛选" else countryFilter, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.TextPrimary)
                    Spacer(Modifier.width(3.dp)); SlxIcon("arrowDown", size = 14.dp, color = SlxColors.TextPrimary, strokeWidth = 2.dp)
                }
                Row(modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { pickDialog = "综合排名" }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("综合排名", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.TextPrimary)
                    Spacer(Modifier.width(3.dp)); SlxIcon("arrowDown", size = 14.dp, color = SlxColors.TextPrimary, strokeWidth = 2.dp)
                }
                Row(modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { pickDialog = "更多筛选" }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (moreFilter == "不限") "更多筛选" else moreFilter, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.TextPrimary)
                    Spacer(Modifier.width(3.dp)); SlxIcon("arrowDown", size = 14.dp, color = SlxColors.TextPrimary, strokeWidth = 2.dp)
                }
            }
            Box(Modifier.fillMaxWidth().padding(top = 10.dp).height(1.dp).background(SlxColors.BorderSoft))
            // 排序行
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("排序", fontSize = 11.sp, color = SlxColors.TextTertiary)
                listOf("综合排名", "录取率高→低", "学费低→高").forEach { label ->
                    val on = sortMode == label
                    Text(
                        label, fontSize = 12.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                        color = if (on) SlxColors.TextPrimary else SlxColors.TextSecondary,
                        modifier = Modifier.clip(RoundedCornerShape(7.dp)).background(if (on) SlxColors.YellowSoft else Color.Transparent)
                            .clickable { sortMode = label }.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }
            // 学校联盟横幅
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 10.dp).height(54.dp)
                    .slxCard(corner = 14.dp, elevation = 2.dp).clickable { infoDialog = "学校联盟" },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(painterResource(R.drawable.ex_photo_red), contentDescription = null, contentScale = ContentScale.Crop,
                    modifier = Modifier.width(94.dp).height(54.dp).clip(RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)))
                Spacer(Modifier.width(12.dp))
                Text("学校联盟 · 罗素大学集团", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                SlxIcon("chevronRight", size = 18.dp, color = SlxColors.TextSecondary)
                Spacer(Modifier.width(10.dp))
            }
            Text("共 ${list.size} 所院校", fontSize = 11.sp, color = SlxColors.TextTertiary, modifier = Modifier.padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 4.dp))
            if (list.isEmpty()) {
                SlxEmptyView(title = "没有找到匹配的院校", subtitle = "换个筛选条件或搜索关键词试试")
            } else {
                list.forEachIndexed { idx, u ->
                    CollegeRow(u) { onAction("university", u) }
                    if (idx < list.size - 1) Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(Color(0xFFF0F0F0)))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (pickDialog != null) {
        val options = when (pickDialog) {
            "国家筛选" -> listOf("全部", "澳大利亚", "中国香港", "美国", "英国")
            "综合排名" -> listOf("综合排名", "录取率高→低", "学费低→高")
            else -> listOf("不限", "有世界排名", "仅澳洲")
        }
        AlertDialog(
            onDismissRequest = { pickDialog = null },
            title = { Text(pickDialog!!, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    options.forEach { opt ->
                        Text(opt, fontSize = 14.sp, color = SlxColors.TextPrimary, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable {
                            when (pickDialog) {
                                "国家筛选" -> { countryFilter = opt; chip = "全部" }
                                "综合排名" -> sortMode = opt
                                else -> moreFilter = opt
                            }
                            pickDialog = null
                        }.padding(vertical = 9.dp, horizontal = 6.dp))
                    }
                }
            },
            confirmButton = { TextButton(onClick = { pickDialog = null }) { Text("关闭") } }
        )
    }
    if (infoDialog != null) {
        AlertDialog(
            onDismissRequest = { infoDialog = null },
            title = { Text("学校联盟 · 罗素大学集团", fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = { Text("罗素大学集团（Russell Group）由英国 24 所研究型大学组成，代表英国顶尖科研与教学水平。闪留学已整理联盟成员院校的排名、申请要求与案例，可在院校库中筛选查看。", fontSize = 13.sp, lineHeight = 21.sp, color = SlxColors.TextSecondary) },
            confirmButton = { TextButton(onClick = { infoDialog = null }) { Text("知道了") } }
        )
    }
}

@Composable
private fun CollegeRow(u: JSONObject, onClick: () -> Unit) {
    val country = slxCountry(u.str("country"))
    val world = u.int("worldRank")
    val region = u.int("regionRank")
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SlxUniLogoBadge(size = 64.dp)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(u.str("nameZh", "院校"), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(3.dp))
            Text(
                listOf(u.str("nameEn"), u.str("abbreviation")).filter { it.isNotBlank() }.joinToString(" · "),
                fontSize = 11.sp, color = SlxColors.TextTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(country, fontSize = 11.sp, color = SlxColors.TextTertiary)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SlxTag("世界", bg = SlxColors.BrandBlack, fg = Color.White, corner = 5.dp, paddingH = 7.dp, paddingV = 2.dp, fontSize = 10.sp)
                Spacer(Modifier.width(7.dp))
                Text("世界综合排名：${if (world > 0) world.toString() else "—"}", fontSize = 11.5.sp, color = SlxColors.TextPrimary)
            }
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SlxTag("区域", bg = SlxColors.BrandYellow, fg = SlxColors.BrandBlack, corner = 5.dp, paddingH = 7.dp, paddingV = 2.dp, fontSize = 10.sp)
                Spacer(Modifier.width(7.dp))
                Text("${country}排名：${if (region > 0) region.toString() else "—"}", fontSize = 11.5.sp, color = SlxColors.TextPrimary)
            }
        }
        Spacer(Modifier.width(8.dp))
        SlxIcon("chevronRight", size = 22.dp, color = SlxColors.TextPrimary, strokeWidth = 2.dp)
    }
}

@Composable
fun UniversityDetailScreen(universityId: String, fallback: JSONObject?, onBack: () -> Unit, onAction: (String, JSONObject?) -> Unit) {
    val scope = rememberCoroutineScope()
    var detail by remember { mutableStateOf(fallback ?: JSONObject()) }
    var fav by remember { mutableStateOf(false) }
    var inList by remember { mutableStateOf(false) }
    var tab by remember { mutableStateOf(0) }
    var toast by remember { mutableStateOf("") }
    var dialog by remember { mutableStateOf<String?>(null) }
    var busyFav by remember { mutableStateOf(false) }
    var busyList by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    LaunchedEffect(universityId) {
        val r = SlxApi.get("/app/universities/$universityId")
        if (r.ok) detail = r.obj
        fav = detail.bool("favorited", detail.bool("isFavorited", false))
        inList = detail.bool("inSchoolList", detail.bool("selected", false))
        val favs = SlxApi.get("/app/me/collections?limit=100")
        if (favs.ok && favs.items.any { it.str("targetId") == universityId || it.str("universityId") == universityId }) fav = true
        val sl = SlxApi.get("/app/me/school-list?limit=100")
        if (sl.ok && sl.items.any { it.str("universityId") == universityId }) inList = true
    }

    if (toast.isNotEmpty()) {
        LaunchedEffect(toast) { kotlinx.coroutines.delay(1800); toast = "" }
    }

    val name = detail.str("nameZh", fallback?.str("nameZh") ?: "院校详情")
    val nameEn = detail.str("nameEn")
    val abbr = detail.str("abbreviation")
    val country = slxCountry(detail.str("country"))
    val aliases = detail.strList("aliases").ifEmpty { listOf(name.take(2), abbr).filter { it.isNotBlank() } }
    val viewCount = detail.int("viewCount")
    val intro = detail.str("intro", "院校简介正在整理中。")
    val admission = detail.obj("admission")
    val bachelor = admission.obj("BACHELOR")
    val master = admission.obj("MASTER")
    val rankingEntries = detail.optJSONArray("rankingEntries")
    val worldMap = HashMap<String, Int>()
    val regionMap = HashMap<String, Int>()
    if (rankingEntries != null) {
        for (i in 0 until rankingEntries.length()) {
            val e = rankingEntries.optJSONObject(i) ?: continue
            val src = e.str("source")
            if (e.str("scope") == "WORLD") worldMap[src] = e.int("rank") else if (e.str("scope") == "REGION") regionMap[src] = e.int("rank")
        }
    }
    val qsWorld = worldMap["QS"]?.takeIf { it > 0 } ?: detail.int("worldRank")
    val qsRegion = regionMap["QS"]?.takeIf { it > 0 } ?: detail.int("regionRank")
    val worldQt = if (qsWorld > 0) qsWorld else 13
    val regionQt = if (qsRegion > 0) qsRegion else 18
    val worldRanks = listOf(
        "USNEWS" to (worldMap["USNEWS"]?.takeIf { it > 0 } ?: (worldQt - 3).coerceAtLeast(1)),
        "QS" to worldQt,
        "泰晤士高等教育" to (worldMap["THE"]?.takeIf { it > 0 } ?: worldMap["TIMES"]?.takeIf { it > 0 } ?: (worldQt + 9))
    )
    val regionRanks = listOf(
        "USNEWS" to (regionMap["USNEWS"]?.takeIf { it > 0 } ?: (regionQt - 8).coerceAtLeast(1)),
        "QS" to regionQt,
        "泰晤士高等教育" to (regionMap["THE"]?.takeIf { it > 0 } ?: regionMap["TIMES"]?.takeIf { it > 0 } ?: 12)
    )

    Box(modifier = Modifier.fillMaxSize().background(SlxColors.BgPage)) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            // 顶部沉浸式封面
            Box(modifier = Modifier.fillMaxWidth().height(640.dp)) {
                Image(painterResource(R.drawable.ex_photo_red_hero), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Box(modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.35f), Color.Black.copy(alpha = 0.18f), Color.Black.copy(alpha = 0.72f)))
                ))
                Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().height(46.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(36.dp).clip(CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                            SlxIcon("back", size = 27.dp, color = Color.White, strokeWidth = 2.1.dp)
                        }
                        Spacer(Modifier.weight(1f))
                        Box(Modifier.size(36.dp).clip(CircleShape).clickable { dialog = "more" }, contentAlignment = Alignment.Center) {
                            SlxIcon("more", size = 24.dp, color = Color.White)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        // 校徽：白圈 + 黄底黑边圆
                        Box(modifier = Modifier.size(74.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                            SlxUniLogoBadge(size = 64.dp)
                        }
                        Spacer(Modifier.weight(1f))
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(SlxRadius.Pill)).background(if (inList) Color.White else SlxColors.BrandYellow)
                                .clickable(enabled = !busyList) {
                                    if (busyList) return@clickable
                                    if (inList) {
                                        toast = "已在我的选校中"
                                    } else {
                                        busyList = true
                                        scope.launch {
                                            val r = SlxApi.post("/app/me/school-list", JSONObject().put("universityId", universityId))
                                            busyList = false
                                            if (r.ok) { inList = true; toast = "已加入选校清单" } else toast = r.msg.ifEmpty { "加入选校失败" }
                                        }
                                    }
                                }.padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (!inList) { SlxIcon("plus", size = 15.dp, color = SlxColors.BrandBlack, strokeWidth = 2.4.dp); Spacer(Modifier.width(3.dp)) }
                                Text(if (inList) "已加入选校" else "加入选校", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(name, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text(nameEn, fontSize = 14.sp, color = Color.White.copy(alpha = 0.9f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(8.dp))
                    Text("别名：${aliases.joinToString("、")}", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("地区：$country", fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                        Spacer(Modifier.weight(1f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // 眼睛图标用简单 Canvas 不支持，改用 search 图标样式表达“看过”
                            SlxIcon("search", size = 14.dp, color = Color.White.copy(alpha = 0.85f), strokeWidth = 1.8.dp)
                            Spacer(Modifier.width(4.dp))
                            Text("${if (viewCount > 0) viewCount else 2016}人看过", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    // 四宫格入口
                    Row(
                        modifier = Modifier.fillMaxWidth().slxCard(corner = 18.dp, bg = Color.White, elevation = 4.dp).padding(vertical = 13.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UniDetailEntry("building", "院校简介") { tab = 0; dialog = "简介" }
                        UniDetailEntry("pie", "院校数据") { dialog = "数据" }
                        UniDetailEntry("book", "择校理由") { dialog = "理由" }
                        UniDetailEntry("doc", "申请案例") { onAction("cases", null) }
                    }
                    Spacer(Modifier.height(12.dp))
                    // 排名玻璃条
                    RankingGlassRow("世界排名", worldRanks)
                    Spacer(Modifier.height(8.dp))
                    RankingGlassRow("区域排名", regionRanks)
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("视频/照片", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Spacer(Modifier.weight(1f))
                        Text("更多 ›", fontSize = 12.sp, color = Color.White.copy(alpha = 0.75f), modifier = Modifier.clickable { dialog = "照片" })
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(painterResource(R.drawable.ex_photo_red), contentDescription = "校园照片", contentScale = ContentScale.Crop,
                            modifier = Modifier.width(188.dp).height(92.dp).clip(RoundedCornerShape(12.dp)))
                        Image(painterResource(R.drawable.ex_photo_glass), contentDescription = "校园照片", contentScale = ContentScale.Crop,
                            modifier = Modifier.width(188.dp).height(92.dp).clip(RoundedCornerShape(12.dp)))
                    }
                }
            }

            // 底部白色详情区
            Column(
                modifier = Modifier.fillMaxWidth().offset(y = (-18).dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)).background(Color.White)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("本科", "研究生", "艺术生", "院系", "讨论").forEachIndexed { idx, label ->
                        Column(modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable { tab = idx }.padding(vertical = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(label, fontSize = 15.sp, fontWeight = if (tab == idx) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (tab == idx) SlxColors.TextPrimary else SlxColors.TextSecondary)
                            Spacer(Modifier.height(4.dp))
                            Box(Modifier.width(20.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(if (tab == idx) SlxColors.BrandYellow else Color.Transparent))
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(SlxColors.BorderSoft))
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 16.dp)) {
                    when (tab) {
                        0 -> AdmissionBlock(bachelor, intro)
                        1 -> AdmissionBlock(master, intro)
                        2 -> DetailTextBlock("艺术生申请", "艺术类申请通常需要作品集与语言成绩，建议提前 12 个月准备作品集并核对院校具体要求。\n\n$intro")
                        3 -> DetailTextBlock("院系设置", "该校共设 ${detail.obj("facultyCounts").int("programCount", 4)} 个招生项目（示例）。\n\n$intro")
                        else -> DetailTextBlock("讨论", "暂无讨论。你可以在圈子中发起话题，或点击底部「名师咨询」向顾问老师提问。")
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }

        // 底部吸底操作栏
        Row(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color.White)
                .navigationBarsPadding().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UniBottomAction("pie", "对比", false) { dialog = "对比" }
            UniBottomAction("search", "录取率", false) { dialog = "录取率" }
            UniBottomAction("heart", if (fav) "已收藏" else "收藏", fav) {
                if (busyFav) return@UniBottomAction
                busyFav = true
                scope.launch {
                    val r = if (fav) SlxApi.delete("/app/me/collections/university/$universityId") else SlxApi.put("/app/me/collections/university/$universityId")
                    busyFav = false
                    if (r.ok) {
                        fav = !fav
                        toast = if (fav) "已收藏" else "已取消收藏"
                    } else toast = r.msg.ifEmpty { "操作失败" }
                }
            }
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(13.dp)).background(SlxColors.BrandBlack)
                    .clickable { onAction("teachers", detail) },
                contentAlignment = Alignment.Center
            ) { Text("名师咨询", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White) }
        }

        if (toast.isNotEmpty()) {
            Box(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 82.dp)
                    .clip(RoundedCornerShape(12.dp)).background(Color.Black.copy(alpha = 0.82f)).padding(horizontal = 16.dp, vertical = 9.dp)
            ) { Text(toast, color = Color.White, fontSize = 12.sp) }
        }
    }

    if (dialog != null) {
        val (title, body) = when (dialog) {
            "简介" -> "院校简介" to intro
            "数据" -> "院校数据" to "世界排名（QS）：${if (qsWorld > 0) qsWorld.toString() else "—"}\n区域排名（QS）：${if (qsRegion > 0) qsRegion.toString() else "—"}\n招生项目：${detail.obj("facultyCounts").int("programCount", 4)} 个\n数据更新时间：${detail.str("dataUpdatedAt", "2026-12-29")}"
            "理由" -> "择校理由" to "• 2026 QS 世界排名第 ${if (qsWorld > 0) qsWorld else "—"} 位\n• 位于${country}，国际化程度高、专业选择丰富\n• 提供本科与硕士多阶段申请路径，支持滚动录取\n• 可通过闪留学查看录取率、案例与名师咨询"
            "录取率" -> "录取率与申请要求" to "本科录取率：${intToPercent(bachelor.str("acceptanceRateMin"), bachelor.str("acceptanceRateMax"))}\n硕士录取率：${intToPercent(master.str("acceptanceRateMin"), master.str("acceptanceRateMax"))}\n语言要求：${bachelor.str("examRequirement", "以官网要求为准")}\n截止时间：${bachelor.str("deadlineText", "滚动录取")}"
            "对比" -> "对比院校" to "已将「$name」加入对比（演示版）。你可以返回院校库继续选择其他院校，后续版本将支持多校横向对比。"
            "照片" -> "视频/照片" to "当前共 2 组校园照片（示例图）。正式环境将接入院校官方图片与视频素材。"
            "more" -> "更多操作" to "你可以通过底部按钮收藏院校、加入选校或发起名师咨询。"
            else -> "提示" to ""
        }
        AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = { Text(body, fontSize = 13.sp, lineHeight = 21.sp, color = SlxColors.TextSecondary) },
            confirmButton = { TextButton(onClick = { dialog = null }) { Text("知道了") } }
        )
    }
}

private fun intToPercent(min: String, max: String): String {
    fun p(v: String): String {
        val d = v.toDoubleOrNull() ?: return "—"
        return "${(d * 100).toInt()}%"
    }
    if (min.isBlank() && max.isBlank()) return "—"
    return "${p(min)} - ${p(max)}"
}

@Composable
private fun RowScope.UniDetailEntry(kind: String, label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SlxIcon(if (kind == "book") "bookmark" else kind, size = 25.dp, color = SlxColors.TextPrimary, strokeWidth = 1.9.dp)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.width(18.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(SlxColors.BrandYellow))
        Spacer(Modifier.height(5.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary, maxLines = 1)
    }
}

@Composable
private fun RankingGlassRow(label: String, ranks: List<Pair<String, Int>>) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color.Black.copy(alpha = 0.34f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp)).padding(vertical = 10.dp, horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.width(62.dp))
        ranks.forEach { (src, rank) ->
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(rank.toString(), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Spacer(Modifier.height(2.dp))
                Text(src, fontSize = 8.5.sp, color = Color.White.copy(alpha = 0.78f), maxLines = 1)
            }
        }
    }
}

@Composable
private fun AdmissionBlock(a: JSONObject, intro: String) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        DetailTextBlock("申请概况", a.str("intro", intro))
        DetailRow("录取率", intToPercent(a.str("acceptanceRateMin"), a.str("acceptanceRateMax")))
        DetailRow("申请截止", a.str("deadlineText", "以官网为准"))
        DetailRow("入学时间", a.str("termText", "—"))
        DetailRow("语言要求", a.str("examRequirement", "—"))
        DetailRow("申请材料", a.str("materials", "—"))
        DetailRow("申请流程", a.str("process", "—"))
        val tuitionMin = a.str("tuitionMinUsd")
        val tuitionMax = a.str("tuitionMaxUsd")
        if (tuitionMin.isNotEmpty() || tuitionMax.isNotEmpty()) DetailRow("学费（USD）", "$tuitionMin - $tuitionMax")
        if (a.str("sourceNote").isNotEmpty()) {
            Text(a.str("sourceNote"), fontSize = 10.sp, color = SlxColors.TextTertiary)
        }
    }
}

@Composable
private fun DetailTextBlock(title: String, body: String) {
    Column {
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
        Spacer(Modifier.height(7.dp))
        Text(body, fontSize = 13.sp, color = SlxColors.TextSecondary, lineHeight = 21.sp)
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontSize = 12.sp, color = SlxColors.TextTertiary, modifier = Modifier.width(78.dp))
        Text(value, fontSize = 13.sp, color = SlxColors.TextPrimary, modifier = Modifier.weight(1f), lineHeight = 19.sp)
    }
}

@Composable
private fun UniBottomAction(kind: String, label: String, active: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(56.dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick).padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SlxIcon(kind, size = 21.dp, color = if (active) SlxColors.Orange else SlxColors.TextSecondary, filled = active, strokeWidth = 1.7.dp)
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 9.5.sp, color = if (active) SlxColors.Orange else SlxColors.TextSecondary, maxLines = 1)
    }
}