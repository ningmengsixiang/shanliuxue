package com.shanliuxue.app.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.shanliuxue.app.R
import com.shanliuxue.app.data.SlxApi
import com.shanliuxue.app.data.SlxSession
import com.shanliuxue.app.data.bool
import com.shanliuxue.app.data.int
import com.shanliuxue.app.data.slxDate
import com.shanliuxue.app.data.str
import com.shanliuxue.app.data.strList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.URL
import java.net.URLEncoder
import java.util.UUID

private val POST_COVERS = listOf(
    R.drawable.cover_feed_1, R.drawable.cover_feed_2, R.drawable.cover_feed_3,
    R.drawable.cover_feed_4, R.drawable.cover_feed_5, R.drawable.cover_feed_6
)
private val GOODS_COVERS = listOf(
    R.drawable.cover_feed_6, R.drawable.cover_feed_4, R.drawable.cover_feed_2
)
private val POST_CATEGORIES = listOf("留学准备" to "PREPARE", "相关专业" to "MAJOR", "兴趣爱好" to "HOBBY", "八卦吐槽" to "GOSSIP")
private val JINING_PLACES = listOf("任城区人民政府", "任城湿地公园", "龙贵购物广场", "永旺佳世客购物广场", "济宁万达广场")

private fun tag(ctx: Context, msg: String) = Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()

private fun stableSlot(seed: String, mod: Int): Int {
    val h = seed.hashCode()
    return ((h % mod) + mod) % mod
}

private fun decoratePost(src: JSONObject, idx: Int): JSONObject {
    val copy = JSONObject(src.toString())
    // 同一帖子在任何 Tab 都使用同一张本地占位封面与头像色；真实上传图片优先走 coverUrl
    val pid = src.str("postId").ifEmpty { idx.toString() }
    copy.put("_cover", POST_COVERS[stableSlot(pid, POST_COVERS.size)])
    copy.put("_avatar", stableSlot(src.str("authorId").ifEmpty { src.str("authorName") }, 6))
    return copy
}

private fun mediaUrl(raw: String): String {
    if (raw.isBlank()) return ""
    return try {
        val u = URL(raw)
        if (u.path != null && u.path.startsWith("/app/files/")) {
            SlxSession.apiBase.trimEnd('/') + u.path + (u.query?.let { "?$it" } ?: "")
        } else raw
    } catch (e: Exception) {
        if (raw.startsWith("/")) SlxSession.apiBase.trimEnd('/') + raw else raw
    }
}

@Composable
private fun SlxCoverImage(rawUrl: String, fallbackRes: Int, modifier: Modifier, contentScale: ContentScale = ContentScale.Crop) {
    var bmp by remember(rawUrl) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(rawUrl) {
        bmp = if (rawUrl.isBlank()) null else withContext(Dispatchers.IO) {
            try {
                val conn = URL(mediaUrl(rawUrl)).openConnection()
                conn.connectTimeout = 5000
                conn.readTimeout = 8000
                conn.getInputStream().use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
            } catch (e: Exception) { null }
        }
    }
    val image = bmp
    if (image != null) Image(image, contentDescription = null, modifier = modifier, contentScale = contentScale)
    else Image(painterResource(fallbackRes), contentDescription = null, modifier = modifier, contentScale = contentScale)
}

private fun filterPosts(items: List<JSONObject>, kw: String): List<JSONObject> {
    val q = kw.trim()
    if (q.isEmpty()) return items
    return items.filter {
        it.str("title").contains(q, true) || it.str("authorName").contains(q, true) ||
            it.str("region").contains(q, true) || it.strList("topicTags").any { t -> t.contains(q, true) }
    }
}

// ============================================================ 圈子主页面（商城 / 关注 / 发现 / 济宁）
@Composable
fun CommunityScreen(onAction: (String, JSONObject?) -> Unit, onPublish: () -> Unit = {}) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(2) } // 0 商城 1 关注 2 发现 3 济宁
    var posts by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var postsTotal by remember { mutableStateOf(0) }
    var goods by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var mallPending by remember { mutableStateOf(0) }
    var mallCoupon by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf("") }
    var refreshKey by remember { mutableStateOf(0) }
    var city by remember { mutableStateOf("济宁") }
    var showCityPicker by remember { mutableStateOf(false) }
    var cityOptions by remember { mutableStateOf(listOf("济宁", "北京", "上海", "青岛", "济南", "广州")) }
    var searchOpen by remember { mutableStateOf(false) }
    var keyword by remember { mutableStateOf("") }

    suspend fun loadPosts(t: Int, c: String) {
        loading = true
        loadError = ""
        posts = emptyList()
        postsTotal = 0
        val url = when (t) {
            1 -> "/app/community/posts?tab=follow&limit=20"
            3 -> "/app/community/posts?tab=city&city=${URLEncoder.encode(c, "UTF-8")}&limit=20"
            else -> "/app/community/posts?tab=discover&limit=20"
        }
        val r = SlxApi.get(url)
        loading = false
        if (r.ok) {
            posts = r.items.mapIndexed { idx, o -> decoratePost(o, idx) }
            postsTotal = r.obj?.int("total", r.items.size) ?: r.items.size
        } else {
            posts = emptyList()
            loadError = r.msg
        }
    }

    suspend fun loadMall() {
        loading = true
        loadError = ""
        val r = SlxApi.get("/app/mall/home")
        loading = false
        if (r.ok && r.obj != null) {
            val arr = r.obj!!.optJSONArray("popularGoods")
            goods = buildList {
                if (arr != null) for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { add(it) }
            }
            mallPending = r.obj!!.int("pendingReceiptCount", 0)
            mallCoupon = r.obj!!.int("couponCount", 0)
        } else {
            goods = emptyList()
            loadError = r.msg
        }
    }

    suspend fun loadCities() {
        val r = SlxApi.get("/app/community/cities", auth = false)
        r.obj?.let { o ->
            val list = ArrayList<String>()
            val arr = o.optJSONArray("cities") ?: o.optJSONArray("hotCities")
            if (arr != null) for (i in 0 until arr.length()) {
                val s = arr.optString(i, "")
                if (s.isNotEmpty()) list.add(s)
            }
            if (list.isNotEmpty() && !list.contains(city)) list.add(0, city)
            if (list.isNotEmpty()) cityOptions = list.distinct()
        }
    }

    LaunchedEffect(tab, refreshKey, city) {
        if (tab == 0) loadMall() else loadPosts(tab, city)
    }
    LaunchedEffect(Unit) { loadCities() }

    val filteredPosts = filterPosts(posts, keyword)
    val filteredGoods = goods.filter { keyword.isBlank() || it.str("name").contains(keyword.trim(), true) }

    Box(Modifier.fillMaxSize().background(SlxColors.BgPage).statusBarsPadding()) {
        Column(Modifier.fillMaxSize()) {
            // 顶栏：搜索（左）/ 商城 关注 发现 济宁 / 黄色加号（右）——对齐设计稿 闪留学5-1-1圈子/发现.png
            Row(
                modifier = Modifier.fillMaxWidth().height(54.dp).background(SlxColors.BgPrimary).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (searchOpen) {
                    Row(
                        modifier = Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(18.dp)).background(SlxColors.BgSubtle)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SlxIcon("search", 16.dp, SlxColors.TextTertiary)
                        Spacer(Modifier.width(6.dp))
                        BasicTextField(
                            value = keyword, onValueChange = { keyword = it }, singleLine = true,
                            textStyle = TextStyle(fontSize = 13.sp, color = SlxColors.TextPrimary),
                            cursorBrush = SolidColor(SlxColors.BrandBlack),
                            modifier = Modifier.weight(1f),
                            decorationBox = { inner ->
                                if (keyword.isEmpty()) Text("搜索动态、话题或商品", fontSize = 13.sp, color = SlxColors.TextTertiary)
                                inner()
                            }
                        )
                        if (keyword.isNotEmpty()) Text("清空", fontSize = 12.sp, color = SlxColors.TextSecondary, modifier = Modifier.clickable { keyword = "" }.padding(4.dp))
                        Text("取消", fontSize = 12.sp, color = SlxColors.TextSecondary, modifier = Modifier.clickable { searchOpen = false; keyword = "" }.padding(start = 8.dp, top = 6.dp, bottom = 6.dp))
                    }
                } else {
                    SlxIconButton("search", onClick = { searchOpen = true }, size = 22.dp)
                    Spacer(Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        listOf("商城" to 0, "关注" to 1, "发现" to 2, (if (tab == 3) city else "济宁") to 3).forEach { (label, idx) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable { tab = idx; keyword = "" }.padding(vertical = 8.dp, horizontal = 2.dp)
                            ) {
                                Text(
                                    label,
                                    fontSize = if (tab == idx) 16.sp else 14.sp,
                                    fontWeight = if (tab == idx) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (tab == idx) SlxColors.BrandBlack else SlxColors.TextSecondary
                                )
                                Spacer(Modifier.height(3.dp))
                                Box(
                                    Modifier.width(if (tab == idx) 16.dp else 0.dp).height(3.dp)
                                        .clip(RoundedCornerShape(2.dp)).background(SlxColors.BrandYellow)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier.size(32.dp).clip(CircleShape).background(SlxColors.BrandYellow)
                            .border(1.5.dp, SlxColors.BrandBlack, CircleShape).clickable { onPublish() },
                        contentAlignment = Alignment.Center
                    ) { SlxIcon("plus", 16.dp, SlxColors.BrandBlack) }
                }
            }

            // 济宁同城标题条（仅本地 Tab）
            if (tab == 3 && !searchOpen) {
                Row(
                    modifier = Modifier.fillMaxWidth().background(SlxColors.BrandYellowSoft).padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SlxIcon("building", 15.dp, SlxColors.BrandBlack)
                    Spacer(Modifier.width(6.dp))
                    Text("$city · 同城圈子", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack)
                    Spacer(Modifier.weight(1f))
                    Text("切换城市 ›", fontSize = 12.sp, color = SlxColors.TextSecondary, modifier = Modifier.clickable { showCityPicker = true }.padding(4.dp))
                }
            }

            when {
                loading && (if (tab == 0) goods.isEmpty() else posts.isEmpty()) -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("加载中…", fontSize = 13.sp, color = SlxColors.TextTertiary) }
                }
                loadError.isNotEmpty() -> {
                    Column(Modifier.fillMaxSize().padding(top = 80.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        SlxEmptyView("加载失败", loadError)
                        SlxHardButton("重新加载", onClick = { refreshKey++ }, modifier = Modifier.width(130.dp))
                    }
                }
                tab == 0 -> {
                    if (filteredGoods.isEmpty()) {
                        SlxEmptyView("暂无商品", if (keyword.isNotBlank()) "换个关键词试试" else "商城正在上新，稍后再来看看")
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(SlxColors.BrandBlack).padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text("闪留学商城", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandYellow)
                                            Spacer(Modifier.height(4.dp))
                                            Text("积分 + 现金兑换留学好物，精选学习与留学周边", fontSize = 11.sp, color = Color.White.copy(alpha = 0.78f))
                                        }
                                        Image(painterResource(R.drawable.xiaoshan_avatar), contentDescription = null, modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        MallStat("待收货", mallPending, Modifier.weight(1f)) { onAction("orders", null) }
                                        MallStat("优惠券", mallCoupon, Modifier.weight(1f)) { onAction("coupon", null) }
                                        MallStat("购物车", 0, Modifier.weight(1f)) { onAction("cart", null) }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text("热门好物 · 共 ${filteredGoods.size} 件", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary, modifier = Modifier.padding(top = 8.dp, bottom = 2.dp))
                                }
                            }
                            itemsIndexed(filteredGoods) { idx, g ->
                                GoodsCard(g, idx, onAddCart = {
                                    scope.launch {
                                        val r = SlxApi.post("/app/cart/items", JSONObject().put("goodsId", g.str("goodsId")).put("quantity", 1))
                                        tag(ctx, if (r.ok) "已加入购物车：${g.str("name")}" else r.msg)
                                    }
                                }, onClick = { onAction("mall", null) })
                            }
                        }
                    }
                }
                else -> {
                    if (filteredPosts.isEmpty()) {
                        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Spacer(Modifier.height(60.dp))
                            SlxEmptyView(
                                when {
                                    keyword.isNotBlank() -> "没有找到「$keyword」相关动态"
                                    tab == 1 -> "还没有关注的人或话题"
                                    tab == 3 -> "$city 还没有同城动态"
                                    else -> "暂无动态"
                                },
                                when {
                                    keyword.isNotBlank() -> "换个关键词试试"
                                    tab == 1 -> "去发现页关注喜欢的作者或话题，这里就会出现他们的更新"
                                    tab == 3 -> "快来发布第一条本地动态，标记地点让同城同学看到"
                                    else -> "发布一条动态，成为第一个分享的人"
                                },
                                image = R.drawable.so_empty_msg
                            )
                            if (tab == 1) SlxHardButton("去发现看看", onClick = { tab = 2 }, modifier = Modifier.width(150.dp))
                            if (tab == 3) SlxHardButton("发布本地动态", onClick = onPublish, modifier = Modifier.width(160.dp))
                        }
                    } else {
                      key(tab) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(filteredPosts, key = { _, p -> p.str("postId") + p.optInt("_likeTick", 0) }) { idx, p ->
                                PostCard(
                                    p = p,
                                    onClick = { onAction("post", p) },
                                    onToggleLike = {
                                        val pid = p.str("postId")
                                        val target = !p.bool("liked")
                                        scope.launch {
                                            val r = SlxApi.put("/app/community/posts/$pid/reaction", JSONObject().put("liked", target))
                                            if (r.ok && r.obj != null) {
                                                val d = r.obj!!
                                                val copy = JSONObject(p.toString())
                                                copy.put("liked", d.bool("liked", target))
                                                copy.put("likeCount", d.int("likeCount", p.int("likeCount") + if (target) 1 else -1))
                                                posts = posts.map { if (it.str("postId") == pid) copy else it }
                                            } else tag(ctx, r.msg)
                                        }
                                    }
                                )
                            }
                        }
                      }
                    }
                }
            }
        }
    }

    if (showCityPicker) {
        Dialog(onDismissRequest = { showCityPicker = false }) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White).padding(18.dp)) {
                Text("切换同城", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                Spacer(Modifier.height(12.dp))
                cityOptions.chunked(3).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { c ->
                            Box(modifier = Modifier.weight(1f).padding(vertical = 4.dp)) {
                                SlxPillChip(c, selected = c == city, onClick = { city = c; tab = 3; showCityPicker = false }, modifier = Modifier.fillMaxWidth())
                            }
                        }
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("当前城市：$city（同城流按 city=$city 请求后端）", fontSize = 11.sp, color = SlxColors.TextTertiary)
            }
        }
    }
}

@Composable
private fun MallStat(label: String, value: Int, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier.clip(RoundedCornerShape(12.dp)).background(Color.White).clickable { onClick() }.padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("$value", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack)
            Text(label, fontSize = 11.sp, color = SlxColors.TextSecondary)
        }
    }
}

@Composable
private fun GoodsCard(g: JSONObject, idx: Int, onAddCart: () -> Unit, onClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).clickable { onClick() }.padding(10.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(128.dp).clip(RoundedCornerShape(12.dp)).background(SlxColors.BgSubtle)) {
            Image(
                painterResource(GOODS_COVERS[idx % GOODS_COVERS.size]), contentDescription = null,
                modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop
            )
            Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                g.strList("tags").take(2).forEach { t -> SlxTag(t, bg = SlxColors.BrandYellow, fg = SlxColors.BrandBlack, fontSize = 9.sp) }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(g.str("name"), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${g.int("pointsPrice")} 积分", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.Orange)
            Spacer(Modifier.width(6.dp))
            val cash = g.optJSONObject("cashPrice")?.str("amount")
            if (!cash.isNullOrBlank()) Text("¥$cash", fontSize = 11.sp, color = SlxColors.TextSecondary, modifier = Modifier.padding(bottom = 2.dp))
        }
        Spacer(Modifier.height(2.dp))
        Text("已兑 ${g.int("exchangedCount")} · ${if (g.bool("inStock", true)) "有货" else "售罄"}", fontSize = 10.sp, color = SlxColors.TextTertiary)
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier.fillMaxWidth().height(32.dp).clip(RoundedCornerShape(16.dp))
                .background(if (g.bool("inStock", true)) SlxColors.BrandYellow else SlxColors.BgSubtle)
                .clickable(enabled = g.bool("inStock", true)) { onAddCart() },
            contentAlignment = Alignment.Center
        ) { Text(if (g.bool("inStock", true)) "加入购物车" else "暂时售罄", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack) }
    }
}

@Composable
private fun PostCard(p: JSONObject, onClick: () -> Unit, onToggleLike: () -> Unit) {
    val tags = p.strList("topicTags")
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).clickable { onClick() }
    ) {
        Box {
            SlxCoverImage(
                rawUrl = p.str("coverUrl"),
                fallbackRes = p.optInt("_cover", POST_COVERS[0]),
                modifier = Modifier.fillMaxWidth().aspectRatio(1f)
            )
            if (tags.isNotEmpty()) {
                SlxTag("#${tags.first()}", bg = SlxColors.BrandBlack.copy(alpha = 0.72f), fg = Color.White, modifier = Modifier.padding(8.dp), fontSize = 9.sp)
            }
        }
        Column(Modifier.padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 10.dp)) {
            Text(p.str("title"), fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 18.sp)
            val region = p.str("region")
            if (region.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SlxIcon("building", 11.dp, SlxColors.TextTertiary)
                    Spacer(Modifier.width(3.dp))
                    Text(region, fontSize = 10.sp, color = SlxColors.TextTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(18.dp).clip(CircleShape).background(avatarColor(p.int("_avatar"))), contentAlignment = Alignment.Center) {
                    Text(p.str("authorName").take(1).ifEmpty { "闪" }, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack)
                }
                Spacer(Modifier.width(5.dp))
                Text(p.str("authorName", "闪友"), fontSize = 10.5.sp, color = SlxColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onToggleLike() }.padding(start = 4.dp, top = 4.dp, bottom = 4.dp)) {
                    SlxIcon("heart", 13.dp, if (p.bool("liked")) SlxColors.Red else SlxColors.TextTertiary, filled = p.bool("liked"))
                    Spacer(Modifier.width(3.dp))
                    Text("${p.int("likeCount")}", fontSize = 10.5.sp, color = if (p.bool("liked")) SlxColors.Red else SlxColors.TextSecondary)
                }
            }
        }
    }
}

private fun avatarColor(i: Int): Color = listOf(
    Color(0xFFFFE082), Color(0xFFB3E5FC), Color(0xFFC8E6C9), Color(0xFFF8BBD0), Color(0xFFD1C4E9), Color(0xFFFFCCBC)
)[i % 6]

// ============================================================ 帖子详情（真实接口：详情 / 评论 / 点赞 / 收藏 / 关注作者）
@Composable
fun PostDetailScreen(post: JSONObject, onBack: () -> Unit, onAction: (String, JSONObject?) -> Unit = { _, _ -> }) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val postId = post.str("postId")
    var detail by remember { mutableStateOf(JSONObject(post.toString())) }
    var comments by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var liked by remember { mutableStateOf(post.bool("liked")) }
    var favorited by remember { mutableStateOf(post.bool("favorited")) }
    var following by remember { mutableStateOf(false) }
    var likeCount by remember { mutableStateOf(post.int("likeCount")) }
    var favoriteCount by remember { mutableStateOf(post.int("favoriteCount")) }
    var commentCount by remember { mutableStateOf(post.int("commentCount")) }
    var commentText by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }

    suspend fun refreshComments() {
        val rc = SlxApi.get("/app/community/posts/$postId/comments")
        if (rc.ok) comments = rc.items
    }

    LaunchedEffect(postId) {
        val rd = SlxApi.get("/app/community/posts/$postId")
        if (rd.ok && rd.obj != null) {
            val o = rd.obj!!
            val merged = JSONObject(post.toString())
            for (k in o.keys()) merged.put(k, o.opt(k))
            merged.put("_cover", post.optInt("_cover", POST_COVERS[0]))
            merged.put("_avatar", post.optInt("_avatar", 0))
            detail = merged
            liked = o.bool("liked", liked)
            favorited = o.bool("favorited", favorited)
            likeCount = o.int("likeCount", likeCount)
            favoriteCount = o.int("favoriteCount", favoriteCount)
            commentCount = o.int("commentCount", commentCount)
        }
        // 读取当前关注状态（reaction 空体查询无副作用）
        val rr = SlxApi.put("/app/community/posts/$postId/reaction", JSONObject())
        if (rr.ok && rr.obj != null) following = rr.obj!!.bool("followingAuthor", false)
        refreshComments()
    }

    BackHandler { onBack() }
    Column(Modifier.fillMaxSize().background(SlxColors.BgPage)) {
        SlxTopBar("动态详情", onBack = onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 14.dp)) {
            Spacer(Modifier.height(8.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White).padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(36.dp).clip(CircleShape).background(avatarColor(detail.int("_avatar"))), contentAlignment = Alignment.Center) {
                        Text(detail.str("authorName").take(1).ifEmpty { "闪" }, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack)
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(detail.str("authorName", "闪友"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                        Text(slxDate(detail.str("publishedAt")), fontSize = 11.sp, color = SlxColors.TextTertiary)
                    }
                    // 关注作者（真实写入 slx_app_follow；关注后「关注」流会看到该作者的帖子）
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(16.dp))
                            .background(if (following) SlxColors.BgSubtle else SlxColors.BrandYellow)
                            .border(1.dp, SlxColors.BrandBlack, RoundedCornerShape(16.dp))
                            .clickable {
                                scope.launch {
                                    val target = !following
                                    val r = SlxApi.put("/app/community/posts/$postId/reaction", JSONObject().put("followingAuthor", target))
                                    if (r.ok && r.obj != null) {
                                        following = r.obj!!.bool("followingAuthor", target)
                                        tag(ctx, if (following) "已关注作者，可在「关注」查看 TA 的动态" else "已取消关注")
                                    } else tag(ctx, r.msg)
                                }
                            }.padding(horizontal = 12.dp, vertical = 5.dp)
                    ) { Text(if (following) "已关注" else "+ 关注", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack) }
                }
                Spacer(Modifier.height(12.dp))
                Text(detail.str("title"), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary, lineHeight = 25.sp)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    detail.str("category").takeIf { it.isNotBlank() }?.let { SlxTag(categoryLabel(it), bg = SlxColors.BrandYellowSoft, fg = SlxColors.BrandBlack, fontSize = 10.sp) }
                    detail.strList("topicTags").forEach { SlxTag("#$it", bg = SlxColors.BgSubtle, fg = SlxColors.TextSecondary, fontSize = 10.sp) }
                }
                val loc = detail.str("locationName").ifEmpty { detail.str("region") }
                if (loc.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SlxIcon("building", 13.dp, SlxColors.TextSecondary)
                        Spacer(Modifier.width(4.dp))
                        Text(loc, fontSize = 11.5.sp, color = SlxColors.TextSecondary)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(14.dp))
                ) {
                    SlxCoverImage(
                        rawUrl = detail.str("coverUrl"),
                        fallbackRes = detail.optInt("_cover", POST_COVERS[0]),
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(detail.str("body").ifEmpty { detail.str("content") }, fontSize = 14.sp, color = SlxColors.TextPrimary, lineHeight = 22.sp)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable {
                        scope.launch {
                            val target = !liked
                            val r = SlxApi.put("/app/community/posts/$postId/reaction", JSONObject().put("liked", target))
                            if (r.ok && r.obj != null) {
                                liked = r.obj!!.bool("liked", target)
                                likeCount = r.obj!!.int("likeCount", likeCount)
                            } else tag(ctx, r.msg)
                        }
                    }.padding(vertical = 4.dp)) {
                        SlxIcon("heart", 18.dp, if (liked) SlxColors.Red else SlxColors.TextSecondary, filled = liked)
                        Spacer(Modifier.width(4.dp))
                        Text("$likeCount", fontSize = 12.sp, color = SlxColors.TextSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable {
                        scope.launch {
                            val target = !favorited
                            val r = SlxApi.put("/app/community/posts/$postId/reaction", JSONObject().put("favorited", target))
                            if (r.ok && r.obj != null) {
                                favorited = r.obj!!.bool("favorited", target)
                                favoriteCount = r.obj!!.int("favoriteCount", favoriteCount)
                                tag(ctx, if (favorited) "已收藏" else "已取消收藏")
                            } else tag(ctx, r.msg)
                        }
                    }.padding(vertical = 4.dp)) {
                        SlxIcon("star", 18.dp, if (favorited) SlxColors.Orange else SlxColors.TextSecondary, filled = favorited)
                        Spacer(Modifier.width(4.dp))
                        Text("$favoriteCount", fontSize = 12.sp, color = SlxColors.TextSecondary)
                    }
                    Spacer(Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SlxIcon("comment", 17.dp, SlxColors.TextSecondary)
                        Spacer(Modifier.width(4.dp))
                        Text("$commentCount", fontSize = 12.sp, color = SlxColors.TextSecondary)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White).padding(14.dp)) {
                Text("评论 $commentCount", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                Spacer(Modifier.height(10.dp))
                if (comments.isEmpty()) {
                    Text("还没有评论，来说点什么吧～", fontSize = 12.5.sp, color = SlxColors.TextTertiary)
                } else {
                    comments.forEachIndexed { i, c ->
                        Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                            Box(Modifier.size(28.dp).clip(CircleShape).background(avatarColor(i)), contentAlignment = Alignment.Center) {
                                Text(c.str("authorName", "闪友").take(1), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack)
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(c.str("authorName", "闪友"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                                    Spacer(Modifier.width(6.dp))
                                    Text(slxDate(c.str("createdAt")), fontSize = 10.sp, color = SlxColors.TextTertiary)
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(c.str("content").ifEmpty { c.str("body") }, fontSize = 13.sp, color = SlxColors.TextPrimary, lineHeight = 19.sp)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(90.dp))
        }
        // 底部评论输入栏
        Row(
            modifier = Modifier.fillMaxWidth().imePadding().navigationBarsPadding().background(Color.White)
                .border(0.5.dp, SlxColors.Border).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = commentText, onValueChange = { commentText = it }, singleLine = false,
                textStyle = TextStyle(fontSize = 13.sp, color = SlxColors.TextPrimary),
                cursorBrush = SolidColor(SlxColors.BrandBlack),
                modifier = Modifier.weight(1f).height(40.dp).clip(RoundedCornerShape(20.dp)).background(SlxColors.BgSubtle).padding(horizontal = 14.dp, vertical = 10.dp),
                decorationBox = { inner ->
                    if (commentText.isEmpty()) Text("说点什么吧…", fontSize = 13.sp, color = SlxColors.TextTertiary)
                    inner()
                }
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier.height(38.dp).clip(RoundedCornerShape(19.dp)).background(SlxColors.BrandYellow)
                    .clickable(enabled = !sending && commentText.isNotBlank()) {
                        val text = commentText.trim()
                        scope.launch {
                            sending = true
                            val r = SlxApi.post("/app/community/posts/$postId/comments", JSONObject().put("content", text))
                            sending = false
                            if (r.ok) {
                                commentText = ""
                                refreshComments()
                                val rd = SlxApi.get("/app/community/posts/$postId")
                                val newCount = rd.obj?.int("commentCount") ?: (commentCount + 1)
                                commentCount = newCount
                                val copy = JSONObject(detail.toString()); copy.put("commentCount", newCount); detail = copy
                                tag(ctx, "评论成功")
                            } else tag(ctx, r.msg)
                        }
                    }.padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) { Text(if (sending) "发布中…" else "发送", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack) }
        }
    }
}

private fun categoryLabel(code: String): String = when (code.uppercase()) {
    "PREPARE" -> "留学准备"
    "MAJOR" -> "相关专业"
    "HOBBY" -> "兴趣爱好"
    "GOSSIP" -> "八卦吐槽"
    else -> code
}

// ============================================================ 发布动态（对齐设计稿 闪留学5-4-1圈子/发布/默认.png；真实提交 POST /app/community/posts）
private data class PickedImage(
    val uri: String,
    val bytes: ByteArray,
    val mime: String,
    val name: String,
    val thumb: ImageBitmap?
)

private fun loadThumb(ctx: Context, uri: Uri, bytes: ByteArray): ImageBitmap? = try {
    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    var sample = 1
    val target = 360
    while (opts.outWidth / (sample * 2) >= target || opts.outHeight / (sample * 2) >= target) sample *= 2
    val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample })
    bmp?.asImageBitmap()
} catch (e: Exception) { null }

@Composable
fun PublishScreen(onBack: () -> Unit, onPublished: (JSONObject?) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("PREPARE") }
    var selectedTopics by remember { mutableStateOf(setOf<String>()) }
    var topicOptions by remember { mutableStateOf(listOf<Pair<String, String>>()) }
    var location by remember { mutableStateOf("") }
    var picked by remember { mutableStateOf(listOf<PickedImage>()) }
    var showDraftBox by remember { mutableStateOf(false) }
    var drafts by remember { mutableStateOf(listOf<JSONObject>()) }
    var submitting by remember { mutableStateOf(false) }
    var showLocationPicker by remember { mutableStateOf(false) }

    val prefs = remember { ctx.getSharedPreferences("slx_post_drafts", Context.MODE_PRIVATE) }

    fun loadDrafts(): List<JSONObject> {
        val raw = prefs.getString("drafts", "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            buildList { for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { add(it) } }
        } catch (e: Exception) { emptyList() }
    }
    fun saveDrafts(list: List<JSONObject>) {
        val arr = JSONArray(); list.forEach { arr.put(it) }
        prefs.edit().putString("drafts", arr.toString()).apply()
    }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null && picked.size < 3) {
            scope.launch {
                val item = withContext(Dispatchers.IO) {
                    try {
                        val bytes = ctx.contentResolver.openInputStream(uri)?.use { s ->
                            val bos = ByteArrayOutputStream(); val buf = ByteArray(8192); var n: Int
                            while (true) { n = s.read(buf); if (n < 0) break; bos.write(buf, 0, n); if (bos.size() > 10 * 1024 * 1024) break }
                            bos.toByteArray()
                        } ?: ByteArray(0)
                        val mime = ctx.contentResolver.getType(uri) ?: "image/jpeg"
                        val ext = when { mime.contains("png") -> "png"; mime.contains("webp") -> "webp"; else -> "jpg" }
                        val bmp = loadThumb(ctx, uri, bytes)
                        PickedImage(uri.toString(), bytes, mime, "post_${System.currentTimeMillis()}.$ext", bmp)
                    } catch (e: Exception) { null }
                }
                if (item == null || item.bytes.isEmpty()) tag(ctx, "读取图片失败，请换一张")
                else if (item.bytes.size > 10 * 1024 * 1024) tag(ctx, "图片超过 10MB，请换一张")
                else picked = picked + item
            }
        }
    }

    LaunchedEffect(Unit) {
        drafts = loadDrafts()
        val r = SlxApi.get("/app/community/hot", auth = false)
        val arr = r.obj?.optJSONArray("hotSpots")
        val list = ArrayList<Pair<String, String>>()
        if (arr != null) for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val tid = o.str("topicId"); val name = o.str("title")
            if (tid.isNotBlank() && name.isNotBlank() && list.none { it.first == tid }) list.add(tid to name)
        }
        topicOptions = list
    }

    suspend fun uploadImage(img: PickedImage): Pair<String?, String?> {
        val r = SlxApi.post("/app/files/upload-url", JSONObject()
            .put("purpose", "POST_IMAGE").put("contentType", img.mime).put("fileName", img.name).put("fileSize", img.bytes.size))
        if (!r.ok || r.obj == null) return null to (r.msg.ifEmpty { "获取上传地址失败" })
        val fileId = r.obj!!.str("fileId")
        var uploadUrl = r.obj!!.str("uploadUrl")
        // 后端 storage 可能返回 127.0.0.1；手机用局域网/自定义服务地址访问时改写到当前 apiBase，避免连不上
        val base = SlxSession.apiBase.trimEnd('/')
        if (uploadUrl.startsWith("http") && !base.contains("127.0.0.1") && !base.contains("localhost")) {
            uploadUrl = uploadUrl.replaceFirst(Regex("^https?://(127\\.0\\.0\\.1|localhost)(:\\d+)?"), base)
        }
        val put = SlxApi.putRaw(uploadUrl, img.bytes, img.mime)
        if (!put.ok) return null to put.msg
        val done = SlxApi.post("/app/files/$fileId/complete", JSONObject())
        if (!done.ok) return null to done.msg
        return fileId to null
    }

    fun doPublish() {
        if (title.isBlank()) { tag(ctx, "请先填写标题"); return }
        if (body.isBlank()) { tag(ctx, "请填写动态正文"); return }
        scope.launch {
            submitting = true
            try {
                val fileIds = JSONArray()
                for (img in picked) {
                    val (fid, err) = uploadImage(img)
                    if (fid == null) { tag(ctx, err ?: "图片上传失败"); submitting = false; return@launch }
                    fileIds.put(fid)
                }
                val topicIds = JSONArray(); selectedTopics.forEach { topicIds.put(it) }
                val req = JSONObject()
                    .put("title", title.trim())
                    .put("body", body.trim())
                    .put("category", category)
                    .put("topicIds", topicIds)
                    .put("imageFileIds", fileIds)
                    .put("longForm", body.length > 500)
                if (location.isNotBlank()) req.put("locationName", if (location == "济宁" || location.startsWith("济宁·")) location else "济宁·$location")
                val r = SlxApi.post("/app/community/posts", req, headers = mapOf("Idempotency-Key" to "android-${UUID.randomUUID()}"))
                submitting = false
                if (r.ok) {
                    tag(ctx, "发布成功，已在「发现」展示")
                    onPublished(r.obj)
                } else tag(ctx, r.msg.ifEmpty { "发布失败" })
            } catch (e: Exception) {
                submitting = false
                tag(ctx, "发布失败：${e.message ?: "未知错误"}")
            }
        }
    }

    BackHandler { onBack() }

    Column(Modifier.fillMaxSize().background(Color.White).statusBarsPadding().imePadding()) {
        // 顶栏
        Row(Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            SlxIconButton("back", onClick = onBack, size = 22.dp)
            Text("发布动态", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(Modifier.width(22.dp))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(SlxColors.BorderSoft))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(14.dp))
            // 图片区（设计稿：缩略图 + 加号方框）
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                picked.forEachIndexed { idx, img ->
                    Box(Modifier.size(96.dp).clip(RoundedCornerShape(10.dp)).background(SlxColors.BgSubtle)) {
                        if (img.thumb != null) Image(bitmap = img.thumb, contentDescription = "已选图片", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        Box(
                            modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(20.dp).clip(RoundedCornerShape(4.dp))
                                .background(SlxColors.BrandBlack.copy(alpha = 0.72f)).clickable { picked = picked.filterIndexed { i, _ -> i != idx } },
                            contentAlignment = Alignment.Center
                        ) { SlxIcon("close", 11.dp, Color.White) }
                    }
                }
                if (picked.size < 3) {
                    Box(
                        modifier = Modifier.size(96.dp).clip(RoundedCornerShape(10.dp)).background(SlxColors.BgSubtle)
                            .clickable(enabled = !submitting) { imagePicker.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) { SlxIcon("plus", 24.dp, SlxColors.TextTertiary) }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("${picked.size}/3 张图片 · 支持从相册选择，最多 3 张", fontSize = 10.5.sp, color = SlxColors.TextTertiary)
            Spacer(Modifier.height(10.dp))
            // 标题
            BasicTextField(
                value = title, onValueChange = { if (it.length <= 100) title = it }, singleLine = true,
                textStyle = TextStyle(fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary),
                cursorBrush = SolidColor(SlxColors.BrandBlack),
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                decorationBox = { inner ->
                    if (title.isEmpty()) Text("用你的标题吸引更多人关注吧～", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextTertiary)
                    inner()
                }
            )
            Spacer(Modifier.height(8.dp))
            // 正文
            BasicTextField(
                value = body, onValueChange = { if (it.length <= 5000) body = it },
                textStyle = TextStyle(fontSize = 14.sp, color = SlxColors.TextPrimary, lineHeight = 22.sp),
                cursorBrush = SolidColor(SlxColors.BrandBlack),
                modifier = Modifier.fillMaxWidth().height(150.dp),
                decorationBox = { inner ->
                    if (body.isEmpty()) Text("发布动态，一起分享留学相关的事情吧！\n\n选择下方类别标签，让更多同好看到你的分享…", fontSize = 14.sp, color = SlxColors.TextTertiary, lineHeight = 22.sp)
                    inner()
                }
            )
            // 类别（对接后端 category 枚举）
            Text("选择类别", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextSecondary)
            Spacer(Modifier.height(6.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                POST_CATEGORIES.forEach { (label, code) -> SlxPillChip(label, selected = category == code, onClick = { category = code }) }
            }
            Spacer(Modifier.height(14.dp))
            // 话题（来自 /app/community/hot 真实话题）
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("# 话题", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextSecondary)
                Spacer(Modifier.width(6.dp))
                Text(if (selectedTopics.isEmpty()) "可选，最多选 3 个" else "已选 ${selectedTopics.size}/3", fontSize = 11.sp, color = SlxColors.TextTertiary)
            }
            Spacer(Modifier.height(6.dp))
            if (topicOptions.isEmpty()) {
                Text("暂无可用话题", fontSize = 11.5.sp, color = SlxColors.TextTertiary)
            } else {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    topicOptions.forEach { (tid, name) ->
                        SlxPillChip("#$name", selected = selectedTopics.contains(tid), onClick = {
                            selectedTopics = if (selectedTopics.contains(tid)) selectedTopics - tid
                            else if (selectedTopics.size < 3) selectedTopics + tid else selectedTopics
                        })
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(SlxColors.BorderSoft))
            // 标记地点
            Row(
                modifier = Modifier.fillMaxWidth().clickable { showLocationPicker = true }.padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SlxIcon("building", 16.dp, SlxColors.TextPrimary)
                Spacer(Modifier.width(8.dp))
                Text("标记地点", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                if (location.isNotBlank()) {
                    Spacer(Modifier.width(8.dp))
                    SlxTag("济宁·$location", bg = SlxColors.BrandYellow, fg = SlxColors.BrandBlack, fontSize = 10.sp)
                }
                Spacer(Modifier.weight(1f))
                Text("›", fontSize = 18.sp, color = SlxColors.TextSecondary)
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JINING_PLACES.forEach { place ->
                    SlxPillChip(place, selected = location == place, onClick = { location = if (location == place) "" else place })
                }
            }
            Spacer(Modifier.height(24.dp))
        }
        // 底部操作栏：存草稿 / 草稿箱 / 发布动态
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().background(Color.White).border(0.5.dp, SlxColors.Border).padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.width(48.dp).clickable(enabled = !submitting) {
                    val arr = loadDrafts().toMutableList()
                    arr.add(0, JSONObject().put("title", title.ifBlank { "未命名草稿" }).put("body", body)
                        .put("category", category).put("location", location).put("topics", JSONArray(selectedTopics.toList()))
                        .put("cover", picked.firstOrNull()?.bytes?.let { Base64.encodeToString(it, Base64.NO_WRAP).take(200000) } ?: "")
                        .put("savedAt", System.currentTimeMillis()))
                    saveDrafts(arr.take(20)); drafts = arr.take(20)
                    tag(ctx, "已存入草稿箱")
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SlxIcon("bookmark", 20.dp, SlxColors.TextPrimary)
                Spacer(Modifier.height(2.dp))
                Text("存草稿", fontSize = 11.sp, color = SlxColors.TextSecondary)
            }
            Spacer(Modifier.width(8.dp))
            Column(
                modifier = Modifier.width(52.dp).clickable { drafts = loadDrafts(); showDraftBox = true },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SlxIcon("doc", 20.dp, SlxColors.TextPrimary)
                Spacer(Modifier.height(2.dp))
                Text("草稿箱", fontSize = 11.sp, color = SlxColors.TextSecondary)
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier.weight(1f).height(46.dp).clip(RoundedCornerShape(12.dp))
                    .background(SlxColors.BrandYellow).clickable(enabled = !submitting) { doPublish() },
                contentAlignment = Alignment.Center
            ) { Text(if (submitting) "发布中…" else "发布动态", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack) }
        }
    }

    if (showLocationPicker) {
        Dialog(onDismissRequest = { showLocationPicker = false }) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White).padding(18.dp)) {
                Text("标记地点", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text("选择济宁本地地点后，动态会进入「济宁」同城流", fontSize = 11.5.sp, color = SlxColors.TextSecondary)
                Spacer(Modifier.height(12.dp))
                JINING_PLACES.forEach { place ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { location = place; showLocationPicker = false }
                            .background(if (location == place) SlxColors.BrandYellowSoft else Color.White).padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SlxIcon("building", 15.dp, SlxColors.TextSecondary)
                        Spacer(Modifier.width(8.dp))
                        Text(place, fontSize = 14.sp, color = SlxColors.TextPrimary, modifier = Modifier.weight(1f))
                        if (location == place) Text("✓", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("不显示位置", fontSize = 13.sp, color = SlxColors.TextSecondary,
                    modifier = Modifier.fillMaxWidth().clickable { location = ""; showLocationPicker = false }.padding(vertical = 8.dp))
            }
        }
    }

    if (showDraftBox) {
        Dialog(onDismissRequest = { showDraftBox = false }) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White).padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("草稿箱（${drafts.size}）", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary, modifier = Modifier.weight(1f))
                    Text("关闭", fontSize = 13.sp, color = SlxColors.TextSecondary, modifier = Modifier.clickable { showDraftBox = false }.padding(4.dp))
                }
                Spacer(Modifier.height(10.dp))
                if (drafts.isEmpty()) {
                    Text("暂无草稿，编辑页点「存草稿」即可保存", fontSize = 12.5.sp, color = SlxColors.TextTertiary)
                } else {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        drafts.forEachIndexed { idx, d ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(10.dp)).background(SlxColors.BgSubtle).padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).clickable {
                                    title = d.str("title").takeIf { it != "未命名草稿" } ?: ""
                                    body = d.str("body"); category = d.str("category", "PREPARE"); location = d.str("location")
                                    val tArr = d.optJSONArray("topics"); val set = LinkedHashSet<String>()
                                    if (tArr != null) for (i in 0 until tArr.length()) set.add(tArr.optString(i))
                                    selectedTopics = set
                                    showDraftBox = false; tag(ctx, "已载入草稿")
                                }) {
                                    Text(d.str("title", "未命名草稿"), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(d.str("body").take(36), fontSize = 11.sp, color = SlxColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text("删除", fontSize = 11.5.sp, color = SlxColors.Red, modifier = Modifier.clickable {
                                    val arr = drafts.toMutableList(); arr.removeAt(idx); drafts = arr; saveDrafts(arr)
                                }.padding(6.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
