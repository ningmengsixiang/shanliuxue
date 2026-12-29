package com.shanliuxue.app.ui

import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.widget.ImageView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.shanliuxue.app.R
import com.shanliuxue.app.data.SlxApi
import com.shanliuxue.app.data.int
import com.shanliuxue.app.data.slxCountry
import com.shanliuxue.app.data.slxDate
import com.shanliuxue.app.data.obj
import com.shanliuxue.app.data.str
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.json.JSONObject

/** 动图小闪：API28+ 用 ImageDecoder 解码为 AnimatedImageDrawable 并显式 start() 循环播放（ImageView.setImageResource 只能拿到静帧） */
@Composable
fun SlxGifImage(resId: Int, contentDescription: String, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { ctx ->
            ImageView(ctx).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                this.contentDescription = contentDescription
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    try {
                        val d = ImageDecoder.decodeDrawable(ImageDecoder.createSource(ctx.resources, resId))
                        setImageDrawable(d)
                        if (d is AnimatedImageDrawable) {
                            d.repeatCount = AnimatedImageDrawable.REPEAT_INFINITE
                            d.start()
                        }
                    } catch (e: Exception) {
                        setImageResource(resId)
                    }
                } else {
                    setImageResource(resId)
                }
            }
        },
        modifier = modifier
    )
}

fun slxFallbackUniversities(): List<JSONObject> = listOf(
    JSONObject().put("universityId", "9000000000000000101").put("nameZh", "墨尔本大学")
        .put("nameEn", "The University of Melbourne").put("abbreviation", "UniMelb").put("country", "AU")
        .put("worldRank", 13).put("worldRankSource", "QS").put("regionRank", 18),
    JSONObject().put("universityId", "9000000000000000102").put("nameZh", "悉尼大学")
        .put("nameEn", "The University of Sydney").put("abbreviation", "USYD").put("country", "AU")
        .put("worldRank", 18).put("worldRankSource", "QS").put("regionRank", 23),
    JSONObject().put("universityId", "9000000000000000103").put("nameZh", "香港大学")
        .put("nameEn", "The University of Hong Kong").put("abbreviation", "HKU").put("country", "HK")
        .put("worldRank", 17).put("worldRankSource", "QS").put("regionRank", 22)
)

fun slxFallbackBoards(): List<JSONObject> = listOf(
    JSONObject().put("boardId", "9000000000000001901").put("name", "2026 QS 世界大学排名").put("institutionName", "QS").put("year", 2026).put("universityCount", 1500),
    JSONObject().put("boardId", "9000000000000001902").put("name", "2026 泰晤士高等教育世界大学排名").put("institutionName", "泰晤士高等教育").put("year", 2026).put("universityCount", 1200),
    JSONObject().put("boardId", "9000000000000001903").put("name", "2026 US News 世界大学排名").put("institutionName", "US News").put("year", 2026).put("universityCount", 1000)
)

fun slxFallbackCases(): List<JSONObject> = listOf(
    JSONObject().put("caseId", "c1").put("title", "跨专业申请香港大学计算机科学硕士").put("summary", "双非均分 86，补齐科研与项目经历后获录").put("tag", "中国香港"),
    JSONObject().put("caseId", "c2").put("title", "双非背景获录墨尔本大学教育学硕士").put("summary", "精准选校梯度 + 文书打磨，拿下 QS Top 15").put("tag", "澳大利亚")
)

fun slxFallbackLectures(): List<JSONObject> = listOf(
    JSONObject().put("lectureId", "l1").put("title", "澳洲八大申请全解析").put("speakerName", "陈立老师").put("startTime", "2026-12-30 19:30"),
    JSONObject().put("lectureId", "l2").put("title", "英国 G5 文书写作公开课").put("speakerName", "周岚老师").put("startTime", "2027-01-05 19:30")
)

@Composable
fun HomeScreen(user: JSONObject, onAction: (String, JSONObject?) -> Unit) {
    var universities by remember { mutableStateOf(slxFallbackUniversities()) }
    var boards by remember { mutableStateOf(slxFallbackBoards().take(2)) }
    var cases by remember { mutableStateOf(slxFallbackCases()) }
    var lectures by remember { mutableStateOf(slxFallbackLectures()) }
    var searchHint by remember { mutableStateOf("综合搜索院校 / 专业 / 案例") }

    LaunchedEffect(Unit) {
        coroutineScope {
            val home = async { SlxApi.get("/app/home") }
            val unis = async { SlxApi.get("/app/universities?limit=3") }
            val boardRes = async { SlxApi.get("/app/ranking-boards?limit=3") }
            val caseRes = async { SlxApi.get("/app/cases?limit=3") }
            val lectureRes = async { SlxApi.get("/app/lectures?limit=4") }
            val h = home.await()
            if (h.ok) {
                val blocks = h.obj.optJSONArray("blocks")
                if (blocks != null) {
                    for (i in 0 until blocks.length()) {
                        val b = blocks.optJSONObject(i) ?: continue
                        if (b.str("type") == "search") {
                            val ph = b.optJSONArray("items")?.optJSONObject(0)?.str("placeholder") ?: ""
                            if (ph.isNotEmpty()) searchHint = ph
                        }
                    }
                }
            }
            val u = unis.await()
            if (u.ok && u.items.isNotEmpty()) universities = u.items
            val b = boardRes.await()
            if (b.ok && b.items.isNotEmpty()) boards = b.items.take(2)
            val c = caseRes.await()
            if (c.ok && c.items.isNotEmpty()) cases = c.items
            val l = lectureRes.await()
            if (l.ok && l.items.isNotEmpty()) lectures = l.items
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(SlxColors.BgPage).verticalScroll(rememberScrollState())
    ) {
        HomeHero(user = user, onAi = { onAction("aiTab", null) })

        Column(
            modifier = Modifier.fillMaxWidth().offset(y = (-20).dp)
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                .background(SlxColors.BgPage)
        ) {
            Spacer(Modifier.height(8.dp))
            // 搜索栏 + 消息
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).height(40.dp).clip(RoundedCornerShape(SlxRadius.Pill))
                        .background(Color(0xFFF0F0F0))
                        .clickable { onAction("college", null) }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SlxIcon("search", size = 18.dp, color = SlxColors.TextTertiary, strokeWidth = 1.8.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(searchHint, fontSize = 14.sp, color = SlxColors.TextTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(SlxRadius.Pill)).clickable { onAction("messages", null) },
                    contentAlignment = Alignment.Center
                ) { SlxIcon("chat", size = 24.dp, color = SlxColors.TextPrimary, strokeWidth = 1.9.dp) }
            }

            // 院校库 / 学分转化 双卡
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeDualCard(
                    modifier = Modifier.weight(1f),
                    title = "院校库",
                    subtitle = "Precision college\nrecommendation",
                    dark = false,
                    bgIcon = R.drawable.home_building,
                    onClick = { onAction("college", null) }
                )
                HomeDualCard(
                    modifier = Modifier.weight(1f),
                    title = "学分转化",
                    subtitle = "AI intelligent\ncredit evaluation",
                    dark = true,
                    bgIcon = R.drawable.home_star,
                    onClick = { onAction("credit", null) }
                )
            }

            // 五宫格
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 14.dp)
                    .slxCard(corner = 18.dp, elevation = 3.dp).padding(top = 14.dp, bottom = 10.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    HomeGridItem(R.drawable.ico_quiz, "录取率测试", Modifier.weight(1f)) { onAction("rate", null) }
                    HomeGridItem(R.drawable.ico_rank, "排名大全", Modifier.weight(1f)) { onAction("rankings", null) }
                    HomeGridItem(R.drawable.ico_major, "专业库", Modifier.weight(1f)) { onAction("majors", null) }
                    HomeGridItem(R.drawable.ico_case, "全球案例", Modifier.weight(1f)) { onAction("cases", null) }
                    HomeGridItem(R.drawable.ico_project, "招生项目", Modifier.weight(1f)) { onAction("projects", null) }
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(18.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(SlxColors.BrandBlack))
                    Spacer(Modifier.width(4.dp))
                    Box(Modifier.size(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFFD9D9D9)))
                }
            }

            // CPA 直播课横幅（H5 home-banner.png）
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 14.dp)
                    .height(108.dp).clip(RoundedCornerShape(14.dp))
                    .border(2.dp, SlxColors.BrandBlack, RoundedCornerShape(14.dp))
                    .clickable { onAction("lectures", null) }
            ) {
                Image(painterResource(R.drawable.home_banner), contentDescription = "考虫CPA公开直播课", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }

            // 热门排名
            HomeSectionHeader(title = "热门排名", more = "更多 ›") { onAction("rankings", null) }
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                boards.forEach { b ->
                    HomeRankingCard(b) { onAction("rankingBoard", b) }
                }
            }

            // 热门院校
            HomeSectionHeader(title = "热门院校", more = "更多 ›") { onAction("college", null) }
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                universities.take(3).forEach { u ->
                    Row(
                        modifier = Modifier.fillMaxWidth().slxCard(corner = 14.dp, elevation = 2.dp)
                            .clickable { onAction("university", u) }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SlxUniLogoBadge(size = 46.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(u.str("nameZh", "院校"), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                            Spacer(Modifier.height(2.dp))
                            Text(u.str("nameEn") + if (u.str("abbreviation").isNotEmpty()) " · " + u.str("abbreviation") else "", fontSize = 11.sp, color = SlxColors.TextTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(3.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SlxTag("世界", bg = SlxColors.BrandBlack, fg = Color.White, paddingH = 5.dp, paddingV = 1.dp, fontSize = 9.sp)
                                Spacer(Modifier.width(5.dp))
                                Text("${slxCountry(u.str("country"))} · 世界排名 ${if (u.int("worldRank") > 0) u.int("worldRank").toString() else "—"}", fontSize = 11.sp, color = SlxColors.TextSecondary)
                            }
                        }
                        SlxIcon("chevronRight", size = 18.dp, color = SlxColors.TextTertiary, strokeWidth = 1.8.dp)
                    }
                }
            }

            // 推荐案例
            HomeSectionHeader(title = "推荐案例", more = "更多 ›") { onAction("cases", null) }
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                cases.take(2).forEachIndexed { idx, c ->
                    Row(
                        modifier = Modifier.fillMaxWidth().slxCard(corner = 14.dp, elevation = 2.dp)
                            .clickable { onAction("cases", null) }.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painterResource(if (idx % 2 == 0) R.drawable.ex_photo_red else R.drawable.ex_photo_glass),
                            contentDescription = null, contentScale = ContentScale.Crop,
                            modifier = Modifier.width(110.dp).height(72.dp).clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(c.str("title", "申请案例"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(4.dp))
                            Text(c.str("summary", c.str("description", "查看案例详情与申请复盘")), fontSize = 11.sp, color = SlxColors.TextTertiary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            // 科研讲座
            HomeSectionHeader(title = "科研讲座", more = "更多 ›") { onAction("lectures", null) }
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                lectures.take(4).chunked(2).forEachIndexed { rowIdx, rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEachIndexed { colIdx, l ->
                            val cover = when ((rowIdx * 2 + colIdx) % 4) {
                                0 -> R.drawable.cover_lecture_1
                                1 -> R.drawable.cover_lecture_2
                                2 -> R.drawable.cover_lecture_3
                                else -> R.drawable.cover_lecture_4
                            }
                            Column(
                                modifier = Modifier.weight(1f).slxCard(corner = 14.dp, elevation = 2.dp)
                                    .clickable { onAction("lectures", null) }.padding(8.dp)
                            ) {
                                Image(painterResource(cover), contentDescription = l.str("title"), contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().aspectRatio(1.75f).clip(RoundedCornerShape(10.dp)))
                                Spacer(Modifier.height(8.dp))
                                Text(l.str("title", "科研讲座"), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(4.dp))
                                Text("${l.str("speakerName", "资深名师")} · ${slxDate(l.str("startTime"))}", fontSize = 10.sp, color = SlxColors.TextTertiary, maxLines = 1)
                            }
                        }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun HomeHero(user: JSONObject, onAi: () -> Unit) {
    val nick = user.str("nickname").ifEmpty { "林同学" }
    // 与 H5 .h2-hero / .h2-bubble / .h2-typed 对齐：GIF 75 帧 × 140ms = 10.5s，逐字打字机与光标同一 10.5s 循环
    val fullPill = "10w+留学生都在用"
    val transition = rememberInfiniteTransition(label = "homeHeroLoop")
    val t by transition.animateFloat(
        initialValue = 0f, targetValue = 10.5f,
        animationSpec = infiniteRepeatable(tween(10500, easing = LinearEasing), RepeatMode.Restart),
        label = "homeHeroT"
    )
    val caretOn = t >= 0.42f && t < 1.68f && (((t - 0.42f) / 0.2625f).toInt() % 2 == 0)
    Box(modifier = Modifier.fillMaxWidth().height(174.dp).background(SlxColors.YellowHero)) {
        SlxGifImage(
            R.drawable.xiaoshan_peek,
            "小闪",
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-17).dp, y = 50.dp)
                .size(width = 182.dp, height = 104.dp)
                .clickable { onAi() }
        )
        // 白色气泡左侧三角尾巴（H5: left -8 / bottom 14 / 14px 旋转 45°）
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 118.dp, top = 108.dp)
                .size(14.dp)
                .rotate(45f)
                .background(Color.White)
                .border(2.dp, SlxColors.BrandBlack, RoundedCornerShape(2.dp))
        )
        // 气泡（H5: left 126 / right 15 / top 54 / height 82）
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 124.dp, end = 8.dp, top = 56.dp)
                .fillMaxWidth()
                .height(80.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White)
                .border(2.dp, SlxColors.BrandBlack, RoundedCornerShape(18.dp))
                .padding(start = 12.dp, end = 10.dp, top = 7.dp)
        ) {
            Column {
                Text(
                    "Hello, $nick 欢迎您使用",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = SlxColors.BrandBlack,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("闪留学", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack)
                    Spacer(Modifier.width(8.dp))
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SlxColors.BrandYellow)
                            .padding(end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painterResource(R.drawable.home_avatars),
                            contentDescription = null,
                            modifier = Modifier.height(28.dp).width(54.dp),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(2.dp))
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            fullPill.forEachIndexed { i, ch ->
                                val visible = t >= 0.483f + i * 0.072f
                                Text(
                                    ch.toString(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (visible) SlxColors.BrandBlack else Color.Transparent,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Box(
                                Modifier
                                    .width(1.5.dp)
                                    .height(11.dp)
                                    .background(if (caretOn) SlxColors.BrandBlack else Color.Transparent)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeDualCard(
    modifier: Modifier,
    title: String,
    subtitle: String,
    dark: Boolean,
    bgIcon: Int,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val bg = if (dark) SlxColors.SurfaceDarkCard else SlxColors.BgPrimary
    val fg = if (dark) Color.White else SlxColors.TextPrimary
    val sub = if (dark) Color(0xFFE0E0E0) else Color(0xFF333333)
    Box(
        modifier = modifier.height(132.dp).slxHardShadow(shape = shape, bg = bg, borderWidth = 2.dp, shadowY = 3.dp)
            .clip(shape).clickable(onClick = onClick)
    ) {
        // H5: .h2-big-white img width 62 right 0 bottom -2；.h2-big-dark img width 60 right -2 bottom -2，透明底无 tint
        val imgW = if (dark) 60.dp else 62.dp
        val imgH = imgW * if (dark) (120f / 118f) else (130f / 128f)
        Image(
            painterResource(bgIcon), contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.align(Alignment.BottomEnd).offset(x = if (dark) 2.dp else 0.dp, y = 2.dp)
                .size(width = imgW, height = imgH).clip(RoundedCornerShape(bottomEnd = 15.dp))
        )
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 13.dp, vertical = 11.dp)) {
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = fg)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, fontSize = 12.sp, color = sub, lineHeight = 15.sp)
            Spacer(Modifier.weight(1f))
            SlxIcon("arrowRight", size = 19.dp, color = fg, strokeWidth = 1.9.dp)
        }
    }
}

@Composable
private fun HomeGridItem(icon: Int, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painterResource(icon), contentDescription = label, modifier = Modifier.size(38.dp), contentScale = ContentScale.Fit)
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 11.sp, color = SlxColors.TextPrimary, maxLines = 1, softWrap = false, textAlign = TextAlign.Center)
    }
}

@Composable
private fun HomeSectionHeader(title: String, more: String? = null, onMore: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 20.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
        Box(modifier = Modifier.padding(start = 4.dp, top = 4.dp).size(4.dp).clip(RoundedCornerShape(2.dp)).background(SlxColors.BrandYellow))
        Spacer(Modifier.weight(1f))
        if (more != null && onMore != null) {
            Text(more, fontSize = 12.sp, color = SlxColors.TextTertiary, modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable(onClick = onMore).padding(4.dp))
        }
    }
}

@Composable
private fun HomeRankingCard(board: JSONObject, onClick: () -> Unit) {
    val inst = board.str("institutionName", board.str("name").take(4))
    val upper = inst.uppercase()
    val (abbr, color) = when {
        upper.contains("QS") -> "QS" to SlxColors.Orange
        upper.contains("THE") || inst.contains("泰晤士") -> "THE" to SlxColors.Blue
        upper.contains("US") || inst.contains("美国") -> "USN" to Color(0xFF137A4A)
        else -> inst.take(3) to SlxColors.Teal
    }
    val rawName = board.str("name").replace("（示例）", "").replace("(示例)", "")
    val scopeText = if (board.str("name").contains("亚洲")) "亚洲大学排名" else "世界大学排名"
    val year = board.int("year").let { if (it > 0) it else 2026 }
    val count = board.int("universityCount").let { if (it > 0) it else 1500 }
    Row(
        modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp).clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(color), contentAlignment = Alignment.Center) {
            Text(abbr, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1, softWrap = false, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("$inst $scopeText", fontSize = 11.sp, color = SlxColors.TextTertiary)
            Spacer(Modifier.height(2.dp))
            Text(rawName.ifEmpty { "$year $inst $scopeText" }, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text("$year 年最新榜单 · $count 所院校", fontSize = 11.sp, color = SlxColors.TextTertiary)
        }
    }
}