package com.shanliuxue.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shanliuxue.app.data.SlxApi
import com.shanliuxue.app.data.bool
import com.shanliuxue.app.data.int
import com.shanliuxue.app.data.obj
import com.shanliuxue.app.data.str
import com.shanliuxue.app.data.slxDate
import com.shanliuxue.app.data.slxIdentity
import com.shanliuxue.app.data.slxStatus
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun MeScreen(onLogout: () -> Unit) {
    val scope = rememberCoroutineScope()
    var refreshKey by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf(JSONObject()) }
    var favorites by remember { mutableStateOf(listOf<JSONObject>()) }
    var schoolList by remember { mutableStateOf(listOf<JSONObject>()) }
    var orders by remember { mutableStateOf(listOf<JSONObject>()) }
    var showIdentity by remember { mutableStateOf(false) }

    LaunchedEffect(refreshKey) {
        loading = true; error = ""
        val s = SlxApi.get("/app/me/summary")
        val f = SlxApi.get("/app/me/collections?kind=university&limit=20")
        val sl = SlxApi.get("/app/me/school-list")
        val o = SlxApi.get("/app/orders?limit=10")
        loading = false
        if (s.ok) {
            summary = s.obj; favorites = f.items; schoolList = sl.items; orders = o.items
        } else if (s.code == 401) {
            onLogout()
        } else {
            error = s.msg.ifEmpty { "个人信息加载失败" }
        }
    }

    if (showIdentity) {
        val identities = listOf("HIGH_SCHOOL" to "高中生", "UNDERGRADUATE" to "大学生", "OVERSEAS_STUDENT" to "留学生", "EMPLOYED" to "在职人员", "OTHER" to "其他", "EDUCATOR" to "教育从业者")
        AlertDialog(
            onDismissRequest = { showIdentity = false },
            title = { Text("切换身份") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    identities.forEach { (code, name) ->
                        TextButton(onClick = {
                            showIdentity = false
                            scope.launch {
                                val r = SlxApi.put("/app/me/identity", JSONObject().put("identity", code).put("confirm", true))
                                if (r.ok) refreshKey++ else error = r.msg.ifEmpty { "切换身份失败" }
                            }
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text(name + if (summary.obj("user").str("identity") == code) "（当前）" else "")
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showIdentity = false }) { Text("取消") } }
        )
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("我的", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { refreshKey++ }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) { Text("刷新", fontSize = 12.sp) }
            }
        }
        if (loading) item { MutedText("正在加载个人中心…", 14) }
        if (error.isNotEmpty()) item {
            SlxCard(modifier = Modifier.fillMaxWidth()) {
                Text(error, color = SlxColors.Red)
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = { refreshKey++ }) { Text("重新加载") }
            }
        }
        val user = summary.obj("user")
        if (!loading && error.isEmpty() && user.length() > 0) {
            item {
                SlxCard(modifier = Modifier.fillMaxWidth(), corner = 20.dp, padding = PaddingValues(18.dp), background = SlxColors.BrandYellow, border = null) {
                    Text(user.str("nickname", "闪友"), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("${user.str("phoneMasked")} · ${slxIdentity(user.str("identity"))}", fontSize = 13.sp, color = SlxColors.TextSecondary)
                    Spacer(Modifier.height(6.dp))
                    Text("学生实名：${slxStatus(user.str("studentCertStatus"))}　教师认证：${slxStatus(user.str("teacherCertStatus"))}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    if (user.str("bio").isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(user.str("bio"), fontSize = 13.sp, color = SlxColors.TextSecondary)
                    }
                }
            }
            item {
                val points = summary.obj("points")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatCard("${points.int("available", points.int("balance", user.int("pointsBalance")))}", "可用积分", Modifier.weight(1f))
                    StatCard("${summary.int("unreadCount")}", "未读消息", Modifier.weight(1f))
                    StatCard("${user.int("followerCount")}", "我的粉丝", Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { showIdentity = true }, modifier = Modifier.weight(1f)) { Text("切换身份", fontSize = 13.sp) }
                    Button(onClick = onLogout, colors = ButtonDefaults.buttonColors(containerColor = SlxColors.BrandBlack, contentColor = Color.White), modifier = Modifier.weight(1f)) { Text("退出登录", fontSize = 13.sp) }
                }
            }
            item {
                SlxCard(modifier = Modifier.fillMaxWidth()) {
                    val features = summary.obj("features")
                    val names = listOf("rate_test" to "录取率测试", "teacher_booking" to "名师预约", "ai_qa" to "AI 问答", "community" to "社区圈子", "other_test" to "其他测评", "credit_conversion" to "学分转换")
                    Text("已开通功能", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    MutedText(names.joinToString("　") { "${it.second} ${if (features.bool(it.first)) "✓" else "—"}" }, 12)
                }
            }
            item { SectionTitle("我的收藏（${favorites.size}）") }
            if (favorites.isEmpty()) item { MutedText("还没有收藏院校，去「院校」看看梦校吧。", 13) }
            items(favorites.size) { idx ->
                val f = favorites[idx]
                SlxCard(modifier = Modifier.fillMaxWidth()) {
                    Text(f.str("title", f.str("targetTitle", f.str("nameZh", f.str("targetId", "收藏的院校")))), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Spacer(Modifier.height(4.dp))
                    MutedText("类型：院校 · 收藏于 ${slxDate(f.str("createdAt"))}", 12)
                }
            }
            item { SectionTitle("我的选校清单（${schoolList.size}）") }
            if (schoolList.isEmpty()) item { MutedText("还没有选校方案，可在院校详情里「加入选校清单」。", 13) }
            items(schoolList.size) { idx ->
                val s = schoolList[idx]
                SlxCard(modifier = Modifier.fillMaxWidth()) {
                    Text(s.str("universityName", s.str("nameZh", s.str("title", "院校"))), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Spacer(Modifier.height(4.dp))
                    MutedText("批次/优先级：${s.str("priority", s.str("tier", "—"))} · 加入于 ${slxDate(s.str("createdAt"))}", 12)
                }
            }
            item { SectionTitle("我的订单（${orders.size}）") }
            if (orders.isEmpty()) item { MutedText("暂无订单记录。", 13) }
            items(orders.size) { idx ->
                val o = orders[idx]
                SlxCard(modifier = Modifier.fillMaxWidth()) {
                    Text(o.str("goodsPreview", "订单 ${o.str("orderNo")}"), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Spacer(Modifier.height(4.dp))
                    MutedText("状态：${slxStatus(o.str("status"))} · 金额：${o.str("payable", "0")} · ${slxDate(o.str("createdAt"))}", 12)
                }
            }
        }
    }
}
