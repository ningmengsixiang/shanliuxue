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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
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
import com.shanliuxue.app.data.slxDate
import com.shanliuxue.app.data.str
import kotlinx.coroutines.launch
import org.json.JSONObject

private val COMMUNITY_CURATED = listOf(
    Triple("你是否向往着去国外拓宽自己的视野呢？", "张小花", 1540 to 11),
    Triple("双非均分 82 能冲英国哪些学校？选校梯度这样拉", "留学小助手", 326 to 47),
    Triple("非伦敦地区一年花多少？我的房租、吃饭与交通账单", "伦敦学姐", 548 to 83),
    Triple("大三下才开始准备留学，这份时间线请直接照着排", "大三留学日记", 274 to 52),
    Triple("西班牙一年制硕士申请条件与费用整理（2026版）", "学历提升研究所", 682 to 96),
    Triple("在范德堡读教育学的真实体验：课堂、教授与求职", "范德堡学长", 421 to 58)
)

fun slxCuratedPosts(): List<JSONObject> {
    val covers = listOf(
        R.drawable.cover_feed_1, R.drawable.cover_feed_2, R.drawable.cover_feed_3,
        R.drawable.cover_feed_4, R.drawable.cover_feed_5, R.drawable.cover_feed_6
    )
    return COMMUNITY_CURATED.mapIndexed { i, (title, author, counts) ->
        JSONObject()
            .put("postId", "local-${i + 1}").put("title", title).put("authorName", author)
            .put("likeCount", counts.first).put("commentCount", counts.second).put("favoriteCount", counts.first / 5 + 7)
            .put("liked", false).put("favorited", false).put("_cover", covers[i]).put("_avatar", i)
            .put("content", "这是来自闪留学圈子的真实经验分享。\n\n" +
                "很多同学在准备留学时都会遇到信息分散、选校梯度不清晰、时间线混乱的问题。建议先明确目标国家与专业方向，再结合均分、语言成绩和背景经历，把院校分为冲刺、核心、保底三档。\n\n" +
                "在申请材料方面，个人陈述要围绕“为什么是这个专业、为什么是这所学校、我能带来什么”展开，用具体项目与数据支撑。语言考试尽量提前 6-12 个月准备，给刷分和补交材料留出缓冲。\n\n" +
                "最后，建议把每所学校的截止日期、材料清单和申请账号整理成表格，按周复盘。祝大家都能拿到理想 offer！")
    }
}

@Composable
fun CommunityScreen(onAction: (String, JSONObject?) -> Unit) {
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(2) } // 0 商城 1 关注 2 发现 3 济宁
    var posts by remember { mutableStateOf(slxCuratedPosts()) }
    var showPublish by remember { mutableStateOf(false) }
    var publishTitle by remember { mutableStateOf("") }
    var publishContent by remember { mutableStateOf("") }
    var publishMsg by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val r = SlxApi.get("/app/community/posts?page=1&pageSize=20")
        if (r.ok && r.items.isNotEmpty()) {
            val covers = listOf(R.drawable.cover_feed_1, R.drawable.cover_feed_2, R.drawable.cover_feed_3, R.drawable.cover_feed_4, R.drawable.cover_feed_5, R.drawable.cover_feed_6)
            val realCount = r.items.size.coerceAtMost(6)
            val curatedTake = (6 - realCount).coerceAtLeast(0)
            val real = r.items.take(realCount).mapIndexed { idx, p ->
                val copy = JSONObject(p.toString())
                // 真实帖使用靠后的封面，设计稿瀑布流使用 1..N 封面，避免首屏出现重复图片
                copy.put("_cover", covers[curatedTake + idx])
                copy.put("_avatar", idx % 6)
                copy.put("content", p.str("content", "来自闪留学社区的真实分享，点击查看详情并参与讨论。"))
                copy
            }
            // 真实接口帖子排在最前，其后用 H5 设计稿瀑布流补齐，总数保持 6 条且封面不重复
            posts = real + slxCuratedPosts().take(curatedTake).filter { c -> real.none { it.str("title") == c.str("title") } }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(SlxColors.BgPrimary)) {
        // 顶部：搜索 + 频道 + 发布
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().height(52.dp).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape).clickable { onAction("college", null) },
                contentAlignment = Alignment.Center
            ) { SlxIcon("search", size = 23.dp, color = SlxColors.TextPrimary, strokeWidth = 2.dp) }
            Row(
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val labels = listOf("商城", "关注", "发现", "济宁")
                labels.forEachIndexed { idx, label ->
                    Column(
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { tab = idx }.padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            label,
                            fontSize = if (idx == tab) 16.sp else 15.sp,
                            fontWeight = if (idx == tab) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (idx == tab) SlxColors.BrandBlack else SlxColors.TextSecondary
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            Modifier.width(18.dp).height(4.dp).clip(RoundedCornerShape(2.dp))
                                .background(if (idx == tab) SlxColors.BrandYellow else Color.Transparent)
                        )
                    }
                }
            }
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape).background(SlxColors.BrandYellow)
                    .border(2.dp, SlxColors.BrandBlack, CircleShape).clickable { showPublish = true },
                contentAlignment = Alignment.Center
            ) { SlxIcon("plus", size = 22.dp, color = SlxColors.BrandBlack, strokeWidth = 2.5.dp) }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFF0F0F0)))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(posts) { idx, p ->
                CommunityCard(post = p, onOpen = { onAction("post", p) }, onLikeToggle = {
                    val liked = !p.bool("liked")
                    val updated = JSONObject(p.toString())
                    updated.put("liked", liked)
                    updated.put("likeCount", (p.int("likeCount") + if (liked) 1 else -1).coerceAtLeast(0))
                    posts = posts.map { if (it === p) updated else it }
                    val pid = p.str("postId")
                    if (pid.startsWith("900")) {
                        scope.launch { SlxApi.put("/app/community/posts/$pid/reaction", JSONObject().put("liked", liked)) }
                    }
                })
            }
        }
    }

    if (showPublish) {
        AlertDialog(
            onDismissRequest = { showPublish = false },
            title = { Text("发布动态", fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = publishTitle, onValueChange = { publishTitle = it.take(40) }, singleLine = true, placeholder = { Text("标题（40 字以内）") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = publishContent, onValueChange = { publishContent = it.take(1000) }, placeholder = { Text("分享你的留学经验…") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                    if (publishMsg.isNotEmpty()) Text(publishMsg, fontSize = 12.sp, color = SlxColors.Red)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (publishTitle.isBlank()) { publishMsg = "请输入标题"; return@TextButton }
                    scope.launch {
                        val r = SlxApi.post("/app/community/posts", JSONObject().put("title", publishTitle).put("content", publishContent.ifBlank { publishTitle }).put("category", "SHARE").put("topicTags", org.json.JSONArray().put("留学分享")))
                        if (r.ok) {
                            val newPost = JSONObject().put("postId", r.obj.str("postId", "local-new")).put("title", publishTitle)
                                .put("content", publishContent.ifBlank { publishTitle }).put("authorName", "林同学")
                                .put("likeCount", 0).put("commentCount", 0).put("favoriteCount", 0)
                                .put("liked", false).put("favorited", false).put("_cover", R.drawable.cover_feed_5).put("_avatar", 0)
                            posts = listOf(newPost) + posts
                            publishTitle = ""; publishContent = ""; publishMsg = ""; showPublish = false
                        } else {
                            publishMsg = r.msg.ifEmpty { "发布失败，请稍后重试" }
                        }
                    }
                }) { Text("发布") }
            },
            dismissButton = { TextButton(onClick = { showPublish = false; publishMsg = "" }) { Text("取消") } }
        )
    }
}

@Composable
private fun CommunityCard(post: JSONObject, onOpen: () -> Unit, onLikeToggle: () -> Unit) {
    val cover = post.optInt("_cover", R.drawable.cover_feed_1)
    val avatarColors = listOf(SlxColors.Teal, SlxColors.Green, SlxColors.Purple, SlxColors.Teal, SlxColors.Green, SlxColors.Blue)
    val avatarColor = avatarColors[Math.floorMod(post.optInt("_avatar", 0), avatarColors.size)]
    val author = post.str("authorName", "闪友")
    Column(
        modifier = Modifier.fillMaxWidth().slxCard(corner = 14.dp, elevation = 2.dp).clickable(onClick = onOpen)
    ) {
        Image(
            painterResource(cover), contentDescription = post.str("title"),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(1.30f).clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
        )
        Column(modifier = Modifier.padding(start = 10.dp, end = 8.dp, top = 9.dp, bottom = 9.dp)) {
            Text(
                post.str("title", "留学分享"), fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary,
                lineHeight = 18.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, minLines = 2
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(20.dp).clip(CircleShape).background(avatarColor), contentAlignment = Alignment.Center) {
                    Text(author.take(1), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                }
                Spacer(Modifier.width(4.dp))
                Text(author, fontSize = 10.sp, color = SlxColors.TextTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(38.dp))
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable(onClick = onLikeToggle).padding(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SlxIcon("heart", size = 13.dp, color = SlxColors.TextTertiary, filled = post.bool("liked"), strokeWidth = 1.7.dp)
                    Spacer(Modifier.width(2.dp))
                    Text(post.int("likeCount").toString(), fontSize = 9.5.sp, color = SlxColors.TextTertiary)
                }
                Spacer(Modifier.width(5.dp))
                SlxIcon("comment", size = 13.dp, color = SlxColors.TextTertiary, strokeWidth = 1.6.dp)
                Spacer(Modifier.width(2.dp))
                Text(post.int("commentCount").toString(), fontSize = 9.5.sp, color = SlxColors.TextTertiary)
                Spacer(Modifier.width(5.dp))
                SlxIcon("star", size = 13.dp, color = SlxColors.TextTertiary, filled = post.bool("favorited"), strokeWidth = 1.6.dp)
            }
        }
    }
}

@Composable
fun PostDetailScreen(post: JSONObject, onBack: () -> Unit, onAction: (String, JSONObject?) -> Unit) {
    val scope = rememberCoroutineScope()
    val postId = post.str("postId")
    val isReal = postId.startsWith("900")
    var liked by remember { mutableStateOf(post.bool("liked")) }
    var likeCount by remember { mutableStateOf(post.int("likeCount")) }
    var favorited by remember { mutableStateOf(post.bool("favorited")) }
    var favoriteCount by remember { mutableStateOf(post.int("favoriteCount")) }
    var comments by remember { mutableStateOf(listOf<JSONObject>()) }
    var commentCount by remember { mutableStateOf(post.int("commentCount")) }
    var commentInput by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf(post) }
    var message by remember { mutableStateOf("") }
    val cover = post.optInt("_cover", R.drawable.cover_feed_1)

    BackHandler(onBack = onBack)

    LaunchedEffect(postId) {
        if (isReal) {
            val d = SlxApi.get("/app/community/posts/$postId")
            if (d.ok) {
                detail = d.obj
                liked = detail.bool("liked"); likeCount = detail.int("likeCount")
                favorited = detail.bool("favorited"); favoriteCount = detail.int("favoriteCount")
                commentCount = detail.int("commentCount", commentCount)
            }
            val c = SlxApi.get("/app/community/posts/$postId/comments?limit=50")
            if (c.ok) { comments = c.items; commentCount = maxOf(commentCount, c.items.size) }
        } else {
            comments = listOf(
                JSONObject().put("authorName", "小闪助手").put("content", "感谢分享！大家有具体选校问题也可以在 AI 小闪里继续提问哦～").put("createdAt", "2026-12-29"),
                JSONObject().put("authorName", "留学小助手").put("content", "已收藏，时间线整理得很清楚，建议准备 2027 Fall 的同学尽早对照自己的进度。").put("createdAt", "2026-12-28")
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(SlxColors.BgPrimary).imePadding()) {
        SlxTopBar(title = "帖子详情", onBack = onBack, modifier = Modifier.statusBarsPadding())
        Box(Modifier.fillMaxWidth().height(1.dp).background(SlxColors.BorderSoft))
        Column(modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(38.dp).clip(CircleShape).background(SlxColors.BrandYellow), contentAlignment = Alignment.Center) {
                    Text(detail.str("authorName", "闪友").take(1), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(detail.str("authorName", "闪友"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                    Text(slxDate(detail.str("publishedAt", "2026-12-29")), fontSize = 11.sp, color = SlxColors.TextTertiary)
                }
                Text("关注", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.BrandBlack,
                    modifier = Modifier.clip(RoundedCornerShape(SlxRadius.Pill)).background(SlxColors.BrandYellow).padding(horizontal = 12.dp, vertical = 5.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text(detail.str("title"), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary, lineHeight = 26.sp)
            Spacer(Modifier.height(12.dp))
            Image(painterResource(cover), contentDescription = null, contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(1.32f).clip(RoundedCornerShape(14.dp)))
            Spacer(Modifier.height(14.dp))
            Text(detail.str("content").ifEmpty { detail.str("body") }.ifEmpty { "暂无正文" }, fontSize = 14.sp, color = Color(0xFF333333), lineHeight = 24.sp)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val tags = detail.optJSONArray("topicTags")
                if (tags != null && tags.length() > 0) {
                    for (i in 0 until tags.length()) {
                        val t = tags.optString(i)
                        if (t.isNotBlank()) SlxTag("# $t", bg = SlxColors.YellowSoft, fg = Color(0xFF7A6A00), corner = SlxRadius.Pill, paddingH = 10.dp, paddingV = 5.dp, fontSize = 11.sp)
                    }
                } else {
                    SlxTag("# 留学经验", bg = SlxColors.YellowSoft, fg = Color(0xFF7A6A00), corner = SlxRadius.Pill, paddingH = 10.dp, paddingV = 5.dp, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(SlxColors.BorderSoft))
            Spacer(Modifier.height(14.dp))
            Text("评论 ${if (commentCount > 0) "($commentCount)" else ""}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
            Spacer(Modifier.height(10.dp))
            if (comments.isEmpty()) SlxEmptyView(title = "还没有评论", subtitle = "来发表第一条评论吧")
            comments.forEach { c ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Box(Modifier.size(30.dp).clip(CircleShape).background(SlxColors.BgSubtle), contentAlignment = Alignment.Center) {
                        Text(c.str("authorName", "闪友").take(1), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextSecondary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(c.str("authorName", "闪友"), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.TextSecondary)
                        Spacer(Modifier.height(2.dp))
                        Text(c.str("content"), fontSize = 13.sp, color = SlxColors.TextPrimary, lineHeight = 20.sp)
                    }
                }
            }
            if (message.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(message, fontSize = 12.sp, color = SlxColors.Red)
            }
            Spacer(Modifier.height(20.dp))
        }
        // 底部操作栏
        Row(
            modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PostAction("heart", if (liked) "已赞 ${likeCount}" else "点赞 ${likeCount}", liked) {
                val next = !liked; liked = next; likeCount = (likeCount + if (next) 1 else -1).coerceAtLeast(0)
                if (isReal) scope.launch { SlxApi.put("/app/community/posts/$postId/reaction", JSONObject().put("liked", next)) }
            }
            PostAction("comment", "评论 $commentCount", false) { }
            PostAction("star", if (favorited) "已收藏" else "收藏", favorited) {
                val next = !favorited; favorited = next
                favoriteCount = (favoriteCount + if (next) 1 else -1).coerceAtLeast(0)
                if (isReal) scope.launch { SlxApi.put("/app/community/posts/$postId/reaction", JSONObject().put("favorited", next)) }
            }
            Spacer(Modifier.width(6.dp))
            Row(
                modifier = Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(SlxRadius.Pill)).background(SlxColors.BgSubtle)
                    .border(1.dp, SlxColors.Border, RoundedCornerShape(SlxRadius.Pill)).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = commentInput, onValueChange = { commentInput = it.take(200) }, singleLine = true,
                    textStyle = TextStyle(fontSize = 12.sp, color = SlxColors.TextPrimary), cursorBrush = SolidColor(SlxColors.BrandBlack),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner -> if (commentInput.isEmpty()) Text("写评论…", fontSize = 12.sp, color = SlxColors.TextTertiary); inner() }
                )
                Spacer(Modifier.width(6.dp))
                Text("发送", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack,
                    modifier = Modifier.clip(RoundedCornerShape(SlxRadius.Pill)).background(SlxColors.BrandYellow).clickable {
                        val text = commentInput.trim()
                        if (text.isEmpty()) return@clickable
                        commentInput = ""; message = ""
                        val me = JSONObject().put("authorName", "林同学").put("content", text).put("createdAt", "刚刚")
                        if (isReal) {
                            scope.launch {
                                val r = SlxApi.post("/app/community/posts/$postId/comments", JSONObject().put("content", text))
                                if (r.ok) {
                                    comments = comments + JSONObject().put("authorName", r.obj.str("authorName", "林同学")).put("content", text)
                                    commentCount += 1
                                } else {
                                    message = r.msg.ifEmpty { "评论失败" }
                                }
                            }
                        } else {
                            comments = comments + me
                            commentCount += 1
                        }
                    }.padding(horizontal = 10.dp, vertical = 5.dp))
            }
        }
    }
}

@Composable
private fun PostAction(kind: String, label: String, active: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(58.dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick).padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SlxIcon(kind, size = 20.dp, color = if (active) SlxColors.Orange else SlxColors.TextSecondary, filled = active, strokeWidth = 1.7.dp)
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 9.5.sp, color = if (active) SlxColors.Orange else SlxColors.TextSecondary, maxLines = 1)
    }
}