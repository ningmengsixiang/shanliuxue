package com.shanliuxue.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shanliuxue.app.data.SlxApi
import com.shanliuxue.app.data.bool
import com.shanliuxue.app.data.str
import com.shanliuxue.app.data.slxDate
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun MessagesScreen() {
    val scope = rememberCoroutineScope()
    var refreshKey by remember { mutableStateOf(0) }
    var messages by remember { mutableStateOf(listOf<JSONObject>()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf("") }

    LaunchedEffect(refreshKey) {
        loading = true; error = ""
        val r = SlxApi.get("/app/messages?limit=50")
        loading = false
        if (r.ok) messages = r.items else { messages = emptyList(); error = r.msg.ifEmpty { "消息加载失败" } }
    }

    val unread = messages.count { !it.bool("read") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("消息", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { refreshKey++ }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text("刷新", fontSize = 12.sp) }
                    OutlinedButton(onClick = {
                        scope.launch {
                            val r = SlxApi.post("/app/messages/read-all")
                            if (r.ok) { notice = "已全部标为已读"; refreshKey++ } else notice = r.msg.ifEmpty { "操作失败" }
                        }
                    }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text("全部已读", fontSize = 12.sp) }
                }
            }
        }
        if (loading) item { MutedText("加载中…", 14) }
        if (error.isNotEmpty()) item { SlxCard(modifier = Modifier.fillMaxWidth()) { Text(error, color = SlxColors.Red) } }
        if (notice.isNotEmpty()) item { SlxCard(modifier = Modifier.fillMaxWidth(), background = SlxColors.BrandYellowSoft, border = null) { Text(notice, fontSize = 13.sp) } }
        if (!loading && error.isEmpty()) item { MutedText(if (messages.isEmpty()) "暂无消息" else "共 ${messages.size} 条消息 · $unread 条未读", 13) }
        items(messages.size) { idx ->
            val m = messages[idx]
            val read = m.bool("read")
            val typeName = when (m.str("type")) { "SYSTEM" -> "系统"; "APPOINTMENT" -> "预约"; "ORDER" -> "订单"; "INTERACTION" -> "互动"; else -> "通知" }
            SlxCard(modifier = Modifier.fillMaxWidth(), background = if (read) SlxColors.BgPrimary else SlxColors.BrandYellowSoft) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    if (!read) Text("● ", fontSize = 11.sp, color = SlxColors.Red)
                    Text(m.str("title", "系统消息"), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = if (read) SlxColors.TextSecondary else SlxColors.TextPrimary, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(4.dp))
                MutedText("$typeName · ${slxDate(m.str("createdAt"))}", 11)
                Spacer(Modifier.height(4.dp))
                Text(m.str("body", m.str("subtitle", "点击查看详情")), fontSize = 13.sp, color = SlxColors.TextSecondary, lineHeight = 19.sp)
                if (!read) {
                    Spacer(Modifier.height(4.dp))
                    MutedText("点击标为已读", 11)
                }
            }
        }
    }
}
