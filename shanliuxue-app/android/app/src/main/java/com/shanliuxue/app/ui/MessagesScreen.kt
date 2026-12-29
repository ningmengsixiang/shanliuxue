package com.shanliuxue.app.ui

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Text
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

@Composable
fun MessagesScreen(onBack: () -> Unit, onAction: (String, JSONObject?) -> Unit) {
    BackHandler(onBack = onBack)
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf(listOf<JSONObject>()) }
    var loading by remember { mutableStateOf(true) }
    var reload by remember { mutableStateOf(0) }

    LaunchedEffect(reload) {
        val r = SlxApi.get("/app/messages?limit=50")
        if (r.code == 401) { onAction("logout", null); return@LaunchedEffect }
        items = r.items
        loading = false
    }

    Column(modifier = Modifier.fillMaxSize().background(SlxColors.BgPage)) {
        SlxTopBar(title = "消息通知", onBack = onBack, modifier = Modifier.statusBarsPadding(), actions = {
            Text(
                "全部已读", fontSize = 12.sp, color = SlxColors.TextSecondary,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable {
                    scope.launch {
                        val r = SlxApi.post("/app/messages/read-all", JSONObject())
                        if (r.ok) reload++ else if (r.code == 401) onAction("logout", null)
                    }
                }.padding(6.dp)
            )
        })
        Box(Modifier.fillMaxWidth().height(1.dp).background(SlxColors.BorderSoft))
        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { MutedText("正在加载消息…", 13) }
        } else if (items.isEmpty()) {
            SlxEmptyView(title = "暂无消息", subtitle = "新的预约、审核与互动通知会出现在这里", image = R.drawable.so_empty_msg)
        } else {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items.forEachIndexed { idx, m ->
                    val id = m.str("messageId", m.str("id"))
                    val isRead = m.bool("read", m.bool("isRead", m.str("readStatus") == "READ"))
                    val type = m.str("type", m.str("messageType", "SYSTEM")).uppercase()
                    val (icon, bg, fg) = when {
                        type.contains("APPOINT") || type.contains("BOOK") -> Triple("clock", SlxColors.OrangeSoft, SlxColors.Orange)
                        type.contains("AUDIT") || type.contains("CERT") -> Triple("shield", SlxColors.YellowSoft, Color(0xFF8A7600))
                        type.contains("COMMENT") || type.contains("LIKE") || type.contains("INTERACT") -> Triple("chat", SlxColors.PurpleSoft, SlxColors.Purple)
                        else -> Triple("message", SlxColors.BlueSoft, SlxColors.Blue)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp)
                            .clickable {
                                if (!isRead && id.isNotEmpty()) {
                                    scope.launch {
                                        SlxApi.post("/app/messages/$id/read", JSONObject())
                                        items = items.mapIndexed { i, old -> if (i == idx) JSONObject(old.toString()).put("read", true) else old }
                                    }
                                }
                            }.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(bg), contentAlignment = Alignment.Center) {
                            SlxIcon(icon, size = 21.dp, color = fg, strokeWidth = 1.9.dp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (!isRead) {
                                    Box(Modifier.size(7.dp).clip(CircleShape).background(SlxColors.Red))
                                    Spacer(Modifier.width(5.dp))
                                }
                                Text(m.str("title", m.str("messageTitle", "系统通知")), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Spacer(Modifier.width(6.dp))
                                Text(slxDate(m.str("createdAt")), fontSize = 10.sp, color = SlxColors.TextTertiary)
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(m.str("content", m.str("messageContent", m.str("body", ""))), fontSize = 12.sp, color = SlxColors.TextSecondary, lineHeight = 19.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}