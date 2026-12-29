package com.shanliuxue.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shanliuxue.app.data.SlxApi
import com.shanliuxue.app.data.bool
import com.shanliuxue.app.data.int
import com.shanliuxue.app.data.str
import com.shanliuxue.app.data.strList
import com.shanliuxue.app.data.slxDate
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun CommunityScreen(onOpenPost: (String, String) -> Unit) {
    val scope = rememberCoroutineScope()
    var refreshKey by remember { mutableStateOf(0) }
    var posts by remember { mutableStateOf(listOf<JSONObject>()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(refreshKey) {
        loading = true; error = ""
        val r = SlxApi.get("/app/community/posts?limit=50")
        loading = false
        if (r.ok) posts = r.items else { posts = emptyList(); error = r.msg.ifEmpty { "加载失败" } }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("圈子", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { refreshKey++ }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) { Text("刷新", fontSize = 12.sp) }
            }
        }
        if (loading) item { MutedText("加载中…", 14) }
        if (error.isNotEmpty()) item { SlxCard(modifier = Modifier.fillMaxWidth()) { Text(error, color = SlxColors.Red) } }
        if (!loading && error.isEmpty()) item { MutedText("共 ${posts.size} 条留学经验与讨论", 13) }
        items(posts.size) { idx ->
            val p = posts[idx]
            val liked = p.bool("liked")
            SlxCard(modifier = Modifier.fillMaxWidth()) {
                Text(p.str("title", "留学经验分享"), fontSize = 16.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp)
                Spacer(Modifier.height(6.dp))
                MutedText("${p.str("authorName", "闪友")} · ${slxDate(p.str("publishedAt"))} · ${p.str("contentStatus")}", 12)
                val tags = p.strList("topicTags")
                if (tags.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    MutedText("#" + tags.joinToString(" #"), 12)
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextButton(
                            onClick = {
                                val next = !liked
                                scope.launch {
                                    val r = SlxApi.put("/app/community/posts/${p.str("postId")}/reaction", JSONObject().put("liked", next))
                                    if (r.ok) {
                                        val list = posts.toMutableList()
                                        val updated = JSONObject(p.toString())
                                        updated.put("liked", next)
                                        updated.put("likeCount", maxOf(0, p.int("likeCount") + if (next) 1 else -1))
                                        list[idx] = updated
                                        posts = list
                                    }
                                }
                            },
                            contentPadding = PaddingValues(0.dp)
                        ) { Text(if (liked) "♥ 已赞 ${p.int("likeCount")}" else "♡ 点赞 ${p.int("likeCount")}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                        Text("评论 ${p.int("commentCount")}", fontSize = 13.sp, color = SlxColors.TextSecondary, modifier = Modifier.padding(top = 12.dp))
                    }
                    TextButton(onClick = { onOpenPost(p.str("postId"), p.str("title")) }, contentPadding = PaddingValues(0.dp)) { Text("查看详情 ›", fontSize = 12.sp) }
                }
            }
        }
    }
}

@Composable
fun PostDetailScreen(postId: String, fallbackTitle: String, onBack: () -> Unit) {
    var post by remember { mutableStateOf<JSONObject?>(null) }
    var comments by remember { mutableStateOf(listOf<JSONObject>()) }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(postId) {
        val p = SlxApi.get("/app/community/posts/$postId")
        val c = SlxApi.get("/app/community/posts/$postId/comments?limit=50")
        if (p.ok) post = p.obj else error = p.msg.ifEmpty { "帖子加载失败" }
        comments = c.items
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onBack) { Text("‹ 返回", fontWeight = FontWeight.SemiBold) }
            Text("帖子详情", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(48.dp))
        }
        if (error.isNotEmpty()) SlxCard(modifier = Modifier.fillMaxWidth()) { Text(error, color = SlxColors.Red) }
        post?.let { p ->
            SlxCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
                Text(p.str("title", fallbackTitle), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                MutedText("${p.str("authorName", "闪友")} · ${slxDate(p.str("publishedAt"))}", 12)
                Spacer(Modifier.height(10.dp))
                val content = p.str("content", p.str("body", p.str("summary", "正文内容由作者发布。")))
                Text(content, fontSize = 14.sp, color = SlxColors.TextPrimary, lineHeight = 22.sp)
                Spacer(Modifier.height(8.dp))
                MutedText("点赞 ${p.int("likeCount")} · 评论 ${p.int("commentCount")} · 收藏 ${p.int("favoriteCount")}", 12)
            }
        }
        SectionTitle("全部评论（${comments.size}）")
        if (comments.isEmpty()) MutedText("还没有评论，去 App 里说说你的看法吧。", 13)
        comments.forEach { c ->
            SlxCard(modifier = Modifier.fillMaxWidth()) {
                MutedText("${c.str("authorName", "闪友")} · ${slxDate(c.str("createdAt", c.str("publishedAt")))}", 12)
                Spacer(Modifier.height(4.dp))
                Text(c.str("content", c.str("body", "")), fontSize = 14.sp)
            }
        }
    }
}
