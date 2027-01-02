package com.shanliuxue.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shanliuxue.app.R
import com.shanliuxue.app.data.SlxApi
import com.shanliuxue.app.data.arr
import com.shanliuxue.app.data.bool
import com.shanliuxue.app.data.int
import com.shanliuxue.app.data.obj
import com.shanliuxue.app.data.str
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** 名师主页（设计稿 2-7-2 / 2-7-3）：资料、擅长方向、Offer 墙、动态，底部「立即咨询」。 */
@Composable
fun TeacherDetailScreen(teacherId: String, fallback: JSONObject, onBack: () -> Unit) {
    var detail by remember { mutableStateOf(fallback) }
    var loading by remember { mutableStateOf(true) }
    var following by remember { mutableStateOf(fallback.bool("following")) }
    var showBooking by remember { mutableStateOf(false) }
    var tip by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(teacherId) {
        val r = SlxApi.get("/app/teachers/$teacherId")
        if (r.ok) {
            val d = r.obj
            detail = if (d.optJSONObject("teacher") != null) d.obj("teacher") else d
            following = detail.bool("following", following)
        }
        loading = false
    }
    BackHandler(onBack = onBack)

    if (showBooking) {
        BookingFormScreen(teacherId = teacherId, teacherName = detail.str("name", "顾问老师"), onBack = { showBooking = false })
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(SlxColors.BgPage)) {
        SlxTopBar(title = "名师主页", onBack = onBack, modifier = Modifier.statusBarsPadding())
        Box(Modifier.fillMaxWidth().height(1.dp).background(SlxColors.BorderSoft))
        Column(modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 20.dp, elevation = 3.dp).padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.ex_teacher_avatar), contentDescription = "老师头像", contentScale = ContentScale.Crop, modifier = Modifier.size(68.dp).clip(CircleShape))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(detail.str("name", "顾问老师") + " 老师", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                            if (detail.bool("verified", true)) {
                                Spacer(Modifier.width(6.dp))
                                Box(Modifier.size(17.dp).clip(CircleShape).background(SlxColors.Blue), contentAlignment = Alignment.Center) {
                                    SlxIcon("check", size = 10.dp, color = Color.White, strokeWidth = 2.6.dp)
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(detail.str("title", detail.str("education", "资深留学顾问")), fontSize = 12.sp, color = SlxColors.TextSecondary, maxLines = 2)
                        Spacer(Modifier.height(3.dp))
                        Text("${detail.str("city", "全国")} · 粉丝 ${detail.int("followerCount")}", fontSize = 11.sp, color = SlxColors.TextTertiary)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(detail.str("bio", "专注海外名校申请规划，帮助学生找到最适合的留学路径。"), fontSize = 13.sp, color = SlxColors.TextSecondary, lineHeight = 21.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    val stages = detail.arr("expertiseStages")
                    val tags = detail.optJSONArray("tags")
                    if (tags != null) for (i in 0 until tags.length()) {
                        val t = tags.optString(i); if (t.isNotBlank()) SlxTag(t, bg = SlxColors.BgSubtle, fg = SlxColors.TextSecondary, corner = SlxRadius.Pill, paddingH = 9.dp, paddingV = 4.dp, fontSize = 10.sp)
                    }
                    stages.take(3).forEach { s ->
                        val label = s.str("label", s.str("name", s.str("stage", "")))
                        if (label.isNotBlank()) SlxTag(label, bg = SlxColors.YellowSoft, fg = Color(0xFF7A6A00), corner = SlxRadius.Pill, paddingH = 9.dp, paddingV = 4.dp, fontSize = 10.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(SlxRadius.Pill)).background(if (following) SlxColors.BgSubtle else SlxColors.BgPrimary)
                            .clickable {
                                scope.launch {
                                    val r = SlxApi.put("/app/teachers/$teacherId/follow", JSONObject())
                                    if (r.ok) {
                                        following = r.obj.optBoolean("following", !following)
                                        tip = if (following) "已关注该老师" else "已取消关注"
                                    } else tip = r.msg.ifEmpty { "操作失败" }
                                }
                            }.padding(horizontal = 18.dp, vertical = 11.dp)
                    ) { Text(if (following) "已关注" else "+ 关注", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack) }
                    Box(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(SlxRadius.Pill)).background(SlxColors.BrandYellow)
                            .clickable { showBooking = true }.padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) { Text("立即咨询", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack) }
                }
            }

            val offers = detail.arr("offers")
            if (offers.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 18.dp, elevation = 2.dp).padding(16.dp)) {
                    Text("Offer 墙", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                    Spacer(Modifier.height(10.dp))
                    offers.take(6).forEach { o ->
                        Row(modifier = Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(30.dp).clip(RoundedCornerShape(10.dp)).background(SlxColors.YellowSoft), contentAlignment = Alignment.Center) {
                                Text("OFFER", fontSize = 7.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF7A6A00))
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(o.str("universityName", "院校"), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.TextPrimary, modifier = Modifier.weight(1f))
                            Text("${o.int("offerCount", 1)} 枚 · ${o.int("admissionYear")}", fontSize = 11.sp, color = SlxColors.TextTertiary)
                        }
                    }
                }
            }

            val posts = detail.arr("communityPosts")
            if (posts.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 18.dp, elevation = 2.dp).padding(16.dp)) {
                    Text("老师动态", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    posts.take(3).forEach { p ->
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Text(p.str("title", "动态"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                            Spacer(Modifier.height(2.dp))
                            Text(p.str("summary", p.str("body", "")), fontSize = 12.sp, color = SlxColors.TextSecondary, maxLines = 2)
                        }
                    }
                }
            }
            if (loading) MutedText("正在加载老师资料…", 13)
        }
    }
    tip?.let { msg ->
        AlertDialog(onDismissRequest = { tip = null }, title = { Text("提示", fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = { Text(msg, fontSize = 13.sp, color = SlxColors.TextSecondary) },
            confirmButton = { TextButton(onClick = { tip = null }) { Text("知道了") } })
    }
}

/** 预约名师表单（设计稿 2-7-4）：按 API-APP-APPT-002 必填项提交。 */
@Composable
fun BookingFormScreen(teacherId: String, teacherName: String, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var identity by remember { mutableStateOf("STUDENT") }
    var currentSchool by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("高三") }
    var languageScore by remember { mutableStateOf("雅思 6.5") }
    var academicScore by remember { mutableStateOf("均分 85") }
    var schoolScore by remember { mutableStateOf("85") }
    var degree by remember { mutableStateOf("BACHELOR") }
    var major by remember { mutableStateOf("") }
    var budget by remember { mutableStateOf("20-30 万/年") }
    var country by remember { mutableStateOf("英国") }
    var submitting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var done by remember { mutableStateOf(false) }
    var successText by remember { mutableStateOf("") }

    BackHandler(onBack = onBack)

    Column(modifier = Modifier.fillMaxSize().background(Color.White).statusBarsPadding()) {
        SlxTopBar(title = "填写预约资料", onBack = onBack)
        Box(Modifier.fillMaxWidth().height(1.dp).background(SlxColors.BorderSoft))
        Column(modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("预约老师：$teacherName 老师", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
            Text("预约免费；老师将在 24 小时内响应；老师响应前可取消预约。", fontSize = 12.sp, color = SlxColors.TextTertiary)
            Text("预约身份", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SlxPillChip("学生本人", identity == "STUDENT", { identity = "STUDENT" })
                SlxPillChip("家长", identity == "PARENT", { identity = "PARENT" })
            }
            OutlinedTextField(value = currentSchool, onValueChange = { currentSchool = it }, label = { Text("在读学校（选填）") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = grade, onValueChange = { grade = it }, label = { Text("在读年级 *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = languageScore, onValueChange = { languageScore = it }, label = { Text("语言成绩 *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = academicScore, onValueChange = { academicScore = it }, label = { Text("学术成绩 *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = schoolScore, onValueChange = { schoolScore = it }, label = { Text("在校成绩（数字）*") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Text("申请学位", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SlxPillChip("本科", degree == "BACHELOR", { degree = "BACHELOR" })
                SlxPillChip("硕士", degree == "MASTER", { degree = "MASTER" })
                SlxPillChip("博士", degree == "PHD", { degree = "PHD" })
            }
            Text("目标国家（可修改）", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("英国", "美国", "澳大利亚", "中国香港").forEach { c ->
                    SlxPillChip(c, country == c, { country = c })
                }
            }
            OutlinedTextField(value = major, onValueChange = { major = it }, label = { Text("申请专业 *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = budget, onValueChange = { budget = it }, label = { Text("留学预算 *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            if (error.isNotBlank()) Text(error, fontSize = 12.sp, color = SlxColors.Red)
            Spacer(Modifier.height(6.dp))
            SlxHardButton(
                text = if (submitting) "提交中…" else "提交预约",
                enabled = !submitting,
                modifier = Modifier.fillMaxWidth(),
                height = 48.dp,
                onClick = {
                    if (grade.isBlank() || languageScore.isBlank() || academicScore.isBlank() || schoolScore.isBlank() || major.isBlank() || budget.isBlank()) {
                        error = "请完整填写带 * 的必填项"; return@SlxHardButton
                    }
                    schoolScore.toDoubleOrNull() ?: run { error = "在校成绩请填写数字"; return@SlxHardButton }
                    scope.launch {
                        submitting = true; error = ""
                        val body = JSONObject()
                            .put("teacherId", teacherId)
                            .put("identity", identity)
                            .put("currentSchool", currentSchool.ifBlank { JSONObject.NULL })
                            .put("grade", grade.trim())
                            .put("languageScore", languageScore.trim())
                            .put("academicScore", academicScore.trim())
                            .put("schoolScore", schoolScore.trim())
                            .put("targetCountries", JSONArray().put(country))
                            .put("degree", degree)
                            .put("targetUniversityIds", JSONArray())
                            .put("major", major.trim())
                            .put("budget", budget.trim())
                            .put("expectedConsultAt", java.time.LocalDateTime.now().plusDays(1).withMinute(0).withSecond(0).withNano(0).toString())
                        val r = SlxApi.post("/app/appointments", body, headers = mapOf("Idempotency-Key" to "android-${UUID.randomUUID()}"))
                        submitting = false
                        if (r.ok) {
                            done = true
                            successText = "预约已提交，老师将在 24 小时内响应。可在「我的-咨询记录」查看进度。"
                        } else {
                            error = r.msg.ifEmpty { "提交失败，请稍后重试" }
                        }
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
        }
    }
    if (done) {
        AlertDialog(
            onDismissRequest = { done = false; onBack() },
            title = { Text("预约成功", fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = { Text(successText, fontSize = 13.sp, lineHeight = 21.sp, color = SlxColors.TextSecondary) },
            confirmButton = { TextButton(onClick = { done = false; onBack() }) { Text("好的") } }
        )
    }
}

/** 录取率测试（设计稿 2-11-2 ~ 2-11-5）：选择项目/成绩/语言/预算 → 提交生成报告。 */
@Composable
fun RateTestScreen(university: JSONObject, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var stage by remember { mutableStateOf("BACHELOR") }
    var academicValue by remember { mutableStateOf("85") }
    var languageType by remember { mutableStateOf("IELTS") }
    var languageValue by remember { mutableStateOf("6.5") }
    var budgetRange by remember { mutableStateOf("B30") }
    var submitting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<JSONObject?>(null) }

    BackHandler(onBack = onBack)

    val academicType = when (stage) { "BACHELOR" -> "gaokao"; else -> "undergraduateAvg" }
    val academicLabel = when (stage) { "BACHELOR" -> "高考总分（满分 750）"; else -> "本科均分（满分 100）" }

    Column(modifier = Modifier.fillMaxSize().background(SlxColors.BgPage).statusBarsPadding()) {
        SlxTopBar(title = "录取率测试", onBack = onBack)
        Box(Modifier.fillMaxWidth().height(1.dp).background(SlxColors.BorderSoft))
        Column(modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                SlxUniLogoBadge(44.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(university.str("nameZh", university.str("name", "目标院校")), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                    Text(university.str("nameEn", ""), fontSize = 11.sp, color = SlxColors.TextTertiary, maxLines = 1)
                }
            }
            val r = result
            if (r != null) {
                val tier = r.str("matchTier", "CORE")
                val tierLabel = when (tier) { "SAFETY" -> "保底"; "SPRINT" -> "冲刺"; else -> "核心" }
                Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 20.dp, bg = SlxColors.BrandYellow, elevation = 3.dp).padding(18.dp)) {
                    Text("测试结果", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack.copy(alpha = 0.7f))
                    Spacer(Modifier.height(6.dp))
                    Text(tierLabel, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack)
                    Spacer(Modifier.height(6.dp))
                    Text("学术档位 ${r.str("academicLevel")} · 语言档位 ${r.str("languageLevel")}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.BrandBlack)
                    Spacer(Modifier.height(8.dp))
                    Text(r.str("evaluation"), fontSize = 13.sp, color = SlxColors.BrandBlack.copy(alpha = 0.85f), lineHeight = 20.sp)
                }
                Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp).padding(16.dp)) {
                    Text("提升建议", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    val sugArr = r.optJSONArray("suggestions")
                    if (sugArr != null) for (i in 0 until sugArr.length()) {
                        val sText = sugArr.optString(i)
                        if (sText.isNotBlank()) Row(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text("· ", fontSize = 13.sp, color = SlxColors.TextSecondary)
                            Text(sText, fontSize = 13.sp, color = SlxColors.TextSecondary, lineHeight = 20.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(r.str("disclaimer"), fontSize = 11.sp, color = SlxColors.TextTertiary, lineHeight = 17.sp)
                }
                SlxHardButton(text = "重新测试", onClick = { result = null }, modifier = Modifier.fillMaxWidth(), height = 46.dp, bg = SlxColors.BgPrimary, textColor = SlxColors.TextPrimary)
                return@Column
            }

            Text("申请项目", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SlxPillChip("本科", stage == "BACHELOR", { stage = "BACHELOR"; academicValue = "600" })
                SlxPillChip("硕士", stage == "MASTER", { stage = "MASTER"; academicValue = "85" })
                SlxPillChip("博士", stage == "PHD", { stage = "PHD"; academicValue = "85" })
            }
            OutlinedTextField(value = academicValue, onValueChange = { academicValue = it.filter { ch -> ch.isDigit() || ch == '.' } }, label = { Text(academicLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Text("语言成绩", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SlxPillChip("TOEFL", languageType == "TOEFL", { languageType = "TOEFL"; languageValue = "95" })
                SlxPillChip("IELTS", languageType == "IELTS", { languageType = "IELTS"; languageValue = "6.5" })
                SlxPillChip("暂无语言成绩", languageType == "NONE", { languageType = "NONE"; languageValue = "" })
            }
            if (languageType != "NONE") {
                OutlinedTextField(value = languageValue, onValueChange = { languageValue = it.filter { ch -> ch.isDigit() || ch == '.' } }, label = { Text(if (languageType == "TOEFL") "TOEFL 分数（满分 120）" else "IELTS 分数（满分 9）") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
            Text("留学预算", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
            val budgets = listOf("B10" to "10 万以下", "B20" to "10–20 万", "B30" to "20–30 万", "B50" to "30–50 万", "B50P" to "50 万以上")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                budgets.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { (k, label) -> SlxPillChip(label, budgetRange == k, { budgetRange = k }) }
                    }
                }
            }
            if (error.isNotBlank()) Text(error, fontSize = 12.sp, color = SlxColors.Red)
            Spacer(Modifier.height(4.dp))
            SlxHardButton(
                text = if (submitting) "正在测试…" else "开始测试",
                enabled = !submitting,
                modifier = Modifier.fillMaxWidth(),
                height = 48.dp,
                onClick = {
                    val av = academicValue.toDoubleOrNull(); val lv = if (languageType == "NONE") null else languageValue.toDoubleOrNull()
                    if (av == null) { error = "请填写正确的学术成绩"; return@SlxHardButton }
                    if (languageType != "NONE" && lv == null) { error = "请填写正确的语言成绩"; return@SlxHardButton }
                    scope.launch {
                        submitting = true; error = ""
                        val body = JSONObject()
                            .put("universityId", university.str("universityId", university.str("id")))
                            .put("applicationStage", stage)
                            .put("academic", JSONObject().put("type", academicType).put("value", av))
                            .put("language", JSONObject().put("type", languageType).put("value", if (lv == null) JSONObject.NULL else lv))
                            .put("budgetRange", budgetRange)
                        val r = SlxApi.post("/app/rate-tests", body, headers = mapOf("Idempotency-Key" to "android-${UUID.randomUUID()}"))
                        submitting = false
                        if (r.ok) result = r.obj else error = r.msg.ifEmpty { "测试提交失败，请稍后重试" }
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}
