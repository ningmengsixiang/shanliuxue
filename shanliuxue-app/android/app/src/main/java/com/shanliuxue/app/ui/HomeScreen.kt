package com.shanliuxue.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.shanliuxue.app.data.strList
import com.shanliuxue.app.data.slxCountry
import com.shanliuxue.app.data.slxDate
import com.shanliuxue.app.data.slxIdentity
import com.shanliuxue.app.data.slxStatus
import org.json.JSONObject

@Composable
fun HomeScreen(onOpenUniversity: (JSONObject) -> Unit, onGoTab: (Int) -> Unit) {
    var refreshKey by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var user by remember { mutableStateOf(JSONObject()) }
    var isEducator by remember { mutableStateOf(false) }
    var unread by remember { mutableStateOf(0) }
    var points by remember { mutableStateOf(0) }
    var unis by remember { mutableStateOf(listOf<JSONObject>()) }
    var teachers by remember { mutableStateOf(listOf<JSONObject>()) }
    var posts by remember { mutableStateOf(listOf<JSONObject>()) }
    var overview by remember { mutableStateOf(JSONObject()) }
    var students by remember { mutableStateOf(listOf<JSONObject>()) }

    LaunchedEffect(refreshKey) {
        loading = true; error = ""
        val boot = SlxApi.get("/app/bootstrap")
        if (!boot.ok) {
            loading = false
            error = boot.msg.ifEmpty { "首页加载失败" }
            return@LaunchedEffect
        }
        SlxApi.get("/app/home")
        val u = boot.obj.obj("user")
        user = u
        unread = boot.obj.obj("unread").int("total")
        points = u.int("pointsBalance")
        isEducator = u.str("identity") == "EDUCATOR"
        if (isEducator) {
            val ov = SlxApi.get("/app/teacher/overview")
            val st = SlxApi.get("/app/teacher/students?limit=20")
            overview = ov.obj
            students = st.items
            if (!ov.ok) error = ov.msg
        } else {
            unis = SlxApi.get("/app/universities?limit=3").items
            teachers = SlxApi.get("/app/teachers?limit=3").items
            posts = SlxApi.get("/app/community/posts?limit=4").items
        }
        loading = false
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("首页", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { refreshKey++ }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                    Text("刷新", fontSize = 12.sp)
                }
            }
        }
        if (loading) item { MutedText("正在加载首页…", 14) }
        if (error.isNotEmpty()) item {
            SlxCard(modifier = Modifier.fillMaxWidth(), background = SlxColors.BgPrimary) {
                Text("加载失败", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                MutedText(error, 13)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { refreshKey++ }) { Text("重新加载") }
            }
        }
        if (!loading && isEducator) {
            item {
                SlxCard(modifier = Modifier.fillMaxWidth(), corner = 20.dp, padding = PaddingValues(18.dp), background = SlxColors.SurfaceDark, border = null) {
                    Text("老师工作台", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.BrandYellow)
                    Spacer(Modifier.height(6.dp))
                    Text("${user.str("nickname", "老师")}，欢迎回来", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text("认证状态：${slxStatus(overview.str("teacherCertStatus", user.str("teacherCertStatus")))}", fontSize = 13.sp, color = Color.White.copy(alpha = 0.75f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatCard("${overview.int("pendingStudentCount")}", "待处理学生", Modifier.weight(1f))
                    StatCard("${overview.int("offerCount")}", "Offer 案例", Modifier.weight(1f))
                    StatCard(if (overview.bool("profileCompleted")) "已完善" else "待完善", "资料状态", Modifier.weight(1f))
                }
            }
            item { SectionTitle("我的学生（${students.size}）") }
            if (students.isEmpty()) item { MutedText("暂无学生记录，新的预约会出现在这里。", 13) }
            items(students.size) { idx ->
                val s = students[idx]
                SlxCard(modifier = Modifier.fillMaxWidth()) {
                    Text("${s.str("studentName", "学生")} · ${slxStatus(s.str("status"))}", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Spacer(Modifier.height(4.dp))
                    MutedText("预约号：${s.str("appointmentId")} · 提交：${slxDate(s.str("submittedAt"))}", 12)
                    Spacer(Modifier.height(4.dp))
                    MutedText("期望咨询：${slxDate(s.str("expectedConsultAt"))}", 12)
                }
            }
        }
        if (!loading && !isEducator) {
            item {
                SlxCard(modifier = Modifier.fillMaxWidth(), corner = 20.dp, padding = PaddingValues(18.dp), background = SlxColors.BrandYellow, border = null) {
                    Text("你好，${user.str("nickname", "闪友")}", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("${slxIdentity(user.str("identity"))} · 已实名：${slxStatus(user.str("studentCertStatus"))}", fontSize = 13.sp, color = SlxColors.TextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text("今天也离梦校更近一步。", fontSize = 13.sp, color = SlxColors.TextSecondary)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatCard("$unread", "未读消息", Modifier.weight(1f))
                    StatCard("$points", "可用积分", Modifier.weight(1f))
                    StatCard("${unis.size}", "推荐院校", Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { onGoTab(1) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(8.dp)) { Text("找院校", fontSize = 13.sp) }
                    OutlinedButton(onClick = { onGoTab(2) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(8.dp)) { Text("看圈子", fontSize = 13.sp) }
                    OutlinedButton(onClick = { onGoTab(3) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(8.dp)) { Text("消息中心", fontSize = 13.sp) }
                }
            }
            item { SectionTitle("推荐院校") }
            items(unis.size) { idx ->
                val u = unis[idx]
                SlxCard(modifier = Modifier.fillMaxWidth()) {
                    Text("${u.str("nameZh", "院校")}" + if (u.int("worldRank") > 0) "  QS #${u.int("worldRank")}" else "", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    MutedText("${slxCountry(u.str("country"))} · ${u.str("region")} · ${u.str("nameEn")}", 12)
                    Spacer(Modifier.height(6.dp))
                    Button(onClick = { onOpenUniversity(u) }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp), colors = ButtonDefaults.buttonColors(containerColor = SlxColors.BrandYellow, contentColor = SlxColors.TextPrimary)) {
                        Text("查看院校详情 ›", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            item { SectionTitle("名师推荐") }
            items(teachers.size) { idx ->
                val t = teachers[idx]
                SlxCard(modifier = Modifier.fillMaxWidth()) {
                    Text("${t.str("name", "名师")}" + if (t.bool("verified")) " · 认证" else "", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Spacer(Modifier.height(4.dp))
                    MutedText("${t.str("city", "—")} · 擅长：${t.strList("expertiseBusiness").joinToString("、")}", 12)
                }
            }
            item { SectionTitle("社区精选") }
            items(posts.size) { idx ->
                val p = posts[idx]
                SlxCard(modifier = Modifier.fillMaxWidth()) {
                    Text(p.str("title", "帖子"), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Spacer(Modifier.height(4.dp))
                    MutedText("${p.str("authorName", "闪友")} · 赞 ${p.int("likeCount")} · 评 ${p.int("commentCount")}", 12)
                }
            }
        }
    }
}

@Composable
fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    SlxCard(modifier = modifier, corner = 14.dp, padding = PaddingValues(vertical = 14.dp, horizontal = 6.dp)) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
        MutedText(label, 11)
    }
}
