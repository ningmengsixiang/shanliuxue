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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shanliuxue.app.R
import com.shanliuxue.app.data.SlxApi
import com.shanliuxue.app.data.int
import com.shanliuxue.app.data.obj
import com.shanliuxue.app.data.str
import com.shanliuxue.app.data.slxDate
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private data class ChatMsg(val role: String, val content: String)

@Composable
fun AiScreen(onAction: (String, JSONObject?) -> Unit) {
    val scope = rememberCoroutineScope()
    var quota by remember { mutableStateOf(8000) }
    var quickPrompts by remember { mutableStateOf(listOf("留学问答", "学校推荐", "热门专业", "费用咨询")) }
    var guessed by remember { mutableStateOf(listOf("均分 80 能申请哪些英国院校？", "语言成绩未达标怎么办？", "留学文书需要包含哪些内容？")) }
    var guessedOffset by remember { mutableStateOf(0) }
    var recommended by remember { mutableStateOf(slxFallbackUniversities()) }
    var input by remember { mutableStateOf("") }
    var chatOpen by remember { mutableStateOf(false) }
    var sessionId by remember { mutableStateOf<String?>(null) }
    var messages by remember { mutableStateOf(listOf<ChatMsg>()) }
    var sending by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var historyItems by remember { mutableStateOf(listOf<JSONObject>()) }
    var searchText by remember { mutableStateOf("") }
    val scroll = rememberScrollState()

    LaunchedEffect(Unit) {
        val r = SlxApi.get("/app/ai/home")
        if (r.ok) {
            val d = r.obj
            quota = d.int("quotaRemaining", 8000)
            val q = d.optJSONArray("quickPrompts")
            if (q != null && q.length() > 0) {
                quickPrompts = (0 until q.length()).mapNotNull { q.optString(it).takeIf { s -> s.isNotBlank() } }
            }
            val g = d.optJSONArray("guessedQuestions")
            if (g != null && g.length() > 0) {
                guessed = (0 until g.length()).mapNotNull { g.optString(it).takeIf { s -> s.isNotBlank() } }
            }
            val u = d.optJSONArray("recommendedUniversities")
            if (u != null && u.length() > 0) {
                recommended = (0 until u.length()).mapNotNull { u.optJSONObject(it) }
            }
        }
    }

    LaunchedEffect(messages.size) {
        scroll.animateScrollTo(scroll.maxValue.coerceAtLeast(0))
    }

    fun send(question: String) {
        val q = question.trim()
        if (q.isEmpty() || sending) return
        chatOpen = true
        sending = true
        input = ""
        messages = messages + ChatMsg("user", q)
        scope.launch {
            var sid = sessionId
            if (sid.isNullOrEmpty()) {
                val s = SlxApi.post("/app/ai/sessions", JSONObject().put("title", q.take(24)))
                if (s.ok) sid = s.obj.str("sessionId")
                if (!sid.isNullOrEmpty()) sessionId = sid
            }
            if (sid.isNullOrEmpty()) {
                messages = messages + ChatMsg("assistant", "网络开小差了，暂时无法连接 AI 小闪，请稍后重试。")
                sending = false
                return@launch
            }
            val r = SlxApi.post(
                "/app/ai/sessions/$sid/messages",
                JSONObject().put("content", q).put("capability", "TEXT"),
                headers = mapOf("Idempotency-Key" to "android-${System.currentTimeMillis()}")
            )
            if (r.ok) {
                quota = r.obj.int("quotaRemaining", quota)
                val arr = r.obj.optJSONArray("messages")
                val added = ArrayList<ChatMsg>()
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val m = arr.optJSONObject(i) ?: continue
                        val role = m.str("role").lowercase().let { if (it == "user") "user" else "assistant" }
                        if (role == "assistant") added.add(ChatMsg("assistant", m.str("content")))
                    }
                }
                if (added.isEmpty()) added.add(ChatMsg("assistant", "小闪已收到你的问题，正在整理建议，请稍后再试。"))
                messages = messages + added
            } else if (r.code == 401) {
                onAction("logout", null)
            } else {
                messages = messages + ChatMsg("assistant", r.msg.ifEmpty { "AI 小闪暂时不可用，请稍后重试" })
            }
            sending = false
        }
    }

    BackHandler(enabled = chatOpen) {
        chatOpen = false
    }

    if (chatOpen) {
        AiChatView(
            messages = messages,
            sending = sending,
            quota = quota,
            input = input,
            onInputChange = { input = it },
            onSend = { send(input) },
            scrollState = scroll,
            onBack = { chatOpen = false },
            onNewSession = { sessionId = null; messages = emptyList(); chatOpen = false }
        )
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().background(SlxColors.BgPage).verticalScroll(rememberScrollState())
    ) {
        // 黄色顶栏
        Box(modifier = Modifier.fillMaxWidth().height(132.dp).background(SlxColors.YellowHero)) {
            Column(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("AI小闪问问", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack)
                        Spacer(Modifier.height(4.dp))
                        Text("剩余：${quota}字可用", fontSize = 13.sp, color = Color(0xFF4C4A00))
                    }
                    AiHeaderAction("search", "搜索") {
                        searchText = ""; showSearch = true
                    }
                    Spacer(Modifier.width(14.dp))
                    AiHeaderAction("clock", "历史") {
                        showHistory = true
                        scope.launch { historyItems = SlxApi.get("/app/ai/sessions?limit=20").items }
                    }
                }
            }
        }

        Column(modifier = Modifier.fillMaxWidth().offset(y = (-14).dp).padding(horizontal = 14.dp)) {
            // 主卡片
            Column(
                modifier = Modifier.fillMaxWidth().slxCard(corner = 20.dp, elevation = 5.dp).padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.so_ai_robot), contentDescription = "AI小闪", modifier = Modifier.width(92.dp).height(78.dp), contentScale = ContentScale.Fit)
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hi,我是小闪问问～", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                        Spacer(Modifier.height(5.dp))
                        Text("您可以向我提问任何关于留学的问题哦", fontSize = 11.5.sp, color = SlxColors.TextTertiary, maxLines = 2)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(SlxRadius.Pill))
                        .background(Color.White).border(2.dp, SlxColors.BrandBlack, RoundedCornerShape(SlxRadius.Pill))
                        .padding(start = 16.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = input,
                        onValueChange = { input = it },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 14.sp, color = SlxColors.TextPrimary),
                        cursorBrush = SolidColor(SlxColors.BrandBlack),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            if (input.isEmpty()) Text("点击输入聊天内容", fontSize = 14.sp, color = SlxColors.TextTertiary)
                            inner()
                        }
                    )
                    Box(
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(SlxColors.BrandYellow)
                            .clickable(enabled = !sending && input.isNotBlank()) { send(input) },
                        contentAlignment = Alignment.Center
                    ) { SlxIcon("arrowRight", size = 20.dp, color = SlxColors.BrandBlack, strokeWidth = 2.dp) }
                }
                Spacer(Modifier.height(12.dp))
                val promptQuestions = listOf("2026 留学申请指南", "我适合申请哪些大学？", "热门留学专业有哪些？", "留学一年费用大概多少？")
                promptQuestions.take(3).chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEachIndexed { i, label ->
                            val idx = promptQuestions.indexOf(label)
                            AiQuickChip(text = quickPrompts.getOrElse(idx) { label }) { send(promptQuestions.getOrElse(idx) { label }) }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                AiQuickChip(text = quickPrompts.getOrElse(3) { "费用咨询" }, modifier = Modifier.align(Alignment.Start)) { send(promptQuestions[3]) }
            }

            Spacer(Modifier.height(12.dp))

            // 猜你想问
            Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 18.dp, elevation = 4.dp).clip(RoundedCornerShape(18.dp))) {
                Row(
                    modifier = Modifier.fillMaxWidth().background(SlxColors.YellowGradientTop.copy(alpha = 0.75f)).padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("猜你想问", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                    Spacer(Modifier.weight(1f))
                    Text("换一批 ›", fontSize = 12.sp, color = SlxColors.TextSecondary,
                        modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable {
                            if (guessed.isNotEmpty()) guessedOffset = (guessedOffset + 1) % guessed.size
                        }.padding(4.dp))
                }
                val ordered = if (guessed.isEmpty()) emptyList() else (0 until guessed.size).map { guessed[(it + guessedOffset) % guessed.size] }.take(3)
                ordered.forEachIndexed { idx, q ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { send(q) }.padding(horizontal = 16.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(26.dp).clip(CircleShape).background(SlxColors.BrandYellow), contentAlignment = Alignment.Center) {
                            Text("0${idx + 1}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(q, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    }
                    if (idx < ordered.size - 1) Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(Color(0xFFF0F0F0)))
                }
            }

            Spacer(Modifier.height(12.dp))

            // AI 推荐学校
            Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 18.dp, elevation = 4.dp).padding(horizontal = 16.dp, vertical = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("AI推荐学校", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                    Spacer(Modifier.width(6.dp))
                    Box(Modifier.width(38.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(SlxColors.BrandYellow))
                }
                Spacer(Modifier.height(10.dp))
                recommended.take(3).forEach { u ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onAction("university", u) }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SlxUniLogoBadge(size = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(u.str("nameZh", "推荐院校"), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                            Spacer(Modifier.height(2.dp))
                            Text(u.str("nameEn"), fontSize = 11.sp, color = SlxColors.TextTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        SlxIcon("chevronRight", size = 18.dp, color = SlxColors.TextPrimary, strokeWidth = 1.8.dp)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showHistory) {
        AlertDialog(
            onDismissRequest = { showHistory = false },
            title = { Text("AI 会话历史", fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (historyItems.isEmpty()) Text("暂无历史会话", fontSize = 13.sp, color = SlxColors.TextTertiary)
                    historyItems.forEach { s ->
                        Column(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable {
                                val sid = s.str("sessionId")
                                showHistory = false
                                if (sid.isNotEmpty()) {
                                    scope.launch {
                                        val r = SlxApi.get("/app/ai/sessions/$sid/messages?limit=50")
                                        val arr = r.obj.optJSONArray("messages")
                                        val list = ArrayList<ChatMsg>()
                                        if (arr != null) for (i in 0 until arr.length()) {
                                            val m = arr.optJSONObject(i) ?: continue
                                            val role = m.str("role").lowercase().let { if (it == "user") "user" else "assistant" }
                                            list.add(ChatMsg(role, m.str("content")))
                                        }
                                        sessionId = sid
                                        messages = list
                                        chatOpen = true
                                    }
                                }
                            }.padding(vertical = 6.dp)
                        ) {
                            Text(s.str("title", "AI 会话"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(slxDate(s.str("createdAt")), fontSize = 11.sp, color = SlxColors.TextTertiary)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showHistory = false }) { Text("关闭") } }
        )
    }

    if (showSearch) {
        AlertDialog(
            onDismissRequest = { showSearch = false },
            title = { Text("搜索 AI 问题", fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = searchText, onValueChange = { searchText = it }, singleLine = true, placeholder = { Text("输入关键词") }, modifier = Modifier.fillMaxWidth())
                    val pool = (guessed + listOf("2026 留学申请指南", "我适合申请哪些大学？", "热门留学专业有哪些？", "留学一年费用大概多少？")).distinct()
                    pool.filter { searchText.isBlank() || it.contains(searchText, true) }.take(5).forEach { q ->
                        Text(q, fontSize = 13.sp, color = SlxColors.TextPrimary, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable {
                            showSearch = false; send(q)
                        }.padding(vertical = 6.dp))
                    }
                }
            },
            confirmButton = { TextButton(onClick = { if (searchText.isNotBlank()) { val q = searchText; showSearch = false; send(q) } }) { Text("提问") } },
            dismissButton = { TextButton(onClick = { showSearch = false }) { Text("取消") } }
        )
    }
}

@Composable
private fun AiHeaderAction(kind: String, label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(horizontal = 2.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SlxIcon(kind, size = 23.dp, color = SlxColors.BrandBlack, strokeWidth = 2.dp)
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.BrandBlack)
    }
}

@Composable
private fun AiQuickChip(text: String, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Box(
        modifier = modifier.height(34.dp).clip(RoundedCornerShape(SlxRadius.Pill)).background(Color.White)
            .border(1.dp, Color(0xFFE6E6E6), RoundedCornerShape(SlxRadius.Pill)).clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.TextPrimary, maxLines = 1)
    }
}

@Composable
private fun AiChatView(
    messages: List<ChatMsg>,
    sending: Boolean,
    quota: Int,
    input: String,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    scrollState: androidx.compose.foundation.ScrollState,
    onBack: () -> Unit,
    onNewSession: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(SlxColors.BgPage).imePadding()) {
        Column(modifier = Modifier.fillMaxWidth().background(SlxColors.YellowHero)) {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SlxIconButton("back", onClick = onBack, size = 24.dp, strokeWidth = 2.1.dp)
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("AI小闪问问", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack)
                    Text("剩余：${quota}字可用", fontSize = 11.sp, color = Color(0xFF4C4A00))
                }
                Text("新对话", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.BrandBlack,
                    modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color.White.copy(alpha = 0.7f)).clickable(onClick = onNewSession).padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(scrollState).padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            messages.forEach { msg ->
                if (msg.role == "user") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Text(msg.content, fontSize = 14.sp, color = SlxColors.BrandBlack, lineHeight = 21.sp,
                            modifier = Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp))
                                .background(SlxColors.BrandYellow).padding(horizontal = 12.dp, vertical = 10.dp))
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                        Box(Modifier.size(30.dp).clip(CircleShape).background(SlxColors.SurfaceDark), contentAlignment = Alignment.Center) {
                            Text("闪", color = SlxColors.BrandYellow, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)).background(Color.White).padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text(msg.content, fontSize = 14.sp, color = SlxColors.TextPrimary, lineHeight = 21.sp)
                        }
                    }
                }
            }
            if (sending) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.size(30.dp).clip(CircleShape).background(SlxColors.SurfaceDark), contentAlignment = Alignment.Center) {
                        Text("闪", color = SlxColors.BrandYellow, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("小闪正在思考…", fontSize = 12.sp, color = SlxColors.TextTertiary)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().background(Color.White).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).height(46.dp).clip(RoundedCornerShape(SlxRadius.Pill)).background(SlxColors.BgSubtle)
                    .border(1.5.dp, SlxColors.BrandBlack, RoundedCornerShape(SlxRadius.Pill)).padding(start = 14.dp, end = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = input, onValueChange = onInputChange, singleLine = true,
                    textStyle = TextStyle(fontSize = 14.sp, color = SlxColors.TextPrimary),
                    cursorBrush = SolidColor(SlxColors.BrandBlack),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Send),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner -> if (input.isEmpty()) Text("继续问问小闪…", fontSize = 14.sp, color = SlxColors.TextTertiary); inner() }
                )
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(SlxColors.BrandYellow)
                        .clickable(enabled = !sending && input.isNotBlank(), onClick = onSend),
                    contentAlignment = Alignment.Center
                ) { SlxIcon("arrowRight", size = 18.dp, color = SlxColors.BrandBlack, strokeWidth = 2.dp) }
            }
        }
    }
}