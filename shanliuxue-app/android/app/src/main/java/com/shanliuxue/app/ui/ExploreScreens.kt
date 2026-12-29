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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import com.shanliuxue.app.data.strList
import com.shanliuxue.app.data.slxCountry
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun ExploreScreen(onOpenUniversity: (JSONObject) -> Unit) {
    var kind by remember { mutableStateOf(0) }
    var query by remember { mutableStateOf("") }
    var refreshKey by remember { mutableStateOf(0) }
    var all by remember { mutableStateOf(listOf<JSONObject>()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var dialog by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(kind, refreshKey) {
        loading = true; error = ""
        val path = when (kind) {
            0 -> "/app/universities?limit=50"
            1 -> "/app/majors?limit=50"
            else -> "/app/teachers?limit=50"
        }
        val r = SlxApi.get(path)
        loading = false
        if (r.ok) all = r.items else { all = emptyList(); error = r.msg.ifEmpty { "加载失败" } }
    }

    val filtered = remember(all, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) all else all.filter { item ->
            listOf(item.str("nameZh"), item.str("nameEn"), item.str("name"), item.str("category"), item.str("city"), item.strList("tags").joinToString(" "))
                .joinToString(" ").lowercase().contains(q)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(top = 8.dp)) {
        Text("探索", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
        TabRow(selectedTabIndex = kind, containerColor = SlxColors.BgPage, contentColor = SlxColors.TextPrimary) {
            listOf("院校", "专业", "名师").forEachIndexed { idx, title ->
                Tab(selected = kind == idx, onClick = { kind = idx; query = "" }, text = { Text(title, fontWeight = if (kind == idx) FontWeight.Bold else FontWeight.Normal) })
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                placeholder = { Text("搜索院校 / 专业 / 名师", fontSize = 13.sp) },
                singleLine = true, modifier = Modifier.weight(1f)
            )
            OutlinedButton(onClick = { refreshKey++ }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) { Text("刷新", fontSize = 12.sp) }
        }
        Text(
            when {
                loading -> "加载中…"
                error.isNotEmpty() -> error
                filtered.isEmpty() -> if (query.isBlank()) "暂无数据" else "没有找到匹配结果"
                else -> "共 ${filtered.size} 条结果"
            },
            fontSize = 13.sp, color = SlxColors.TextSecondary, modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(6.dp))
        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered.size) { idx ->
                val item = filtered[idx]
                SlxCard(modifier = Modifier.fillMaxWidth()) {
                    when (kind) {
                        0 -> {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(item.str("nameZh", "院校"), fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                if (item.int("worldRank") > 0) Text("QS #${item.int("worldRank")}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.Orange)
                            }
                            Spacer(Modifier.height(4.dp))
                            MutedText("${slxCountry(item.str("country"))} · ${item.str("region")} · ${item.str("nameEn")}", 12)
                            Spacer(Modifier.height(6.dp))
                            Button(onClick = { onOpenUniversity(item) }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp), colors = ButtonDefaults.buttonColors(containerColor = SlxColors.BrandYellow, contentColor = SlxColors.TextPrimary)) {
                                Text("查看详情与招生要求 ›", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        1 -> {
                            Text(item.str("nameZh", "专业"), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            MutedText(item.str("nameEn"), 12)
                            Spacer(Modifier.height(4.dp))
                            MutedText("门类：${item.str("category", "—")} · 学科：${item.str("discipline", "—")}", 12)
                            Spacer(Modifier.height(6.dp))
                            TextButton(onClick = { dialog = item.str("nameZh", "专业") to "英文名：${item.str("nameEn")}\n门类：${item.str("category")}\n学科方向：${item.str("discipline")}" }, contentPadding = PaddingValues(0.dp)) { Text("查看专业详情 ›", fontSize = 12.sp) }
                        }
                        else -> {
                            Text("${item.str("name", "名师")}" + if (item.bool("verified")) " · 已认证" else "", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            MutedText("${item.str("city", "—")} · 粉丝 ${item.int("followerCount")}", 12)
                            Spacer(Modifier.height(4.dp))
                            MutedText("擅长：${item.strList("expertiseBusiness").joinToString("、")}", 12)
                            Spacer(Modifier.height(6.dp))
                            TextButton(onClick = {
                                val text = "城市：${item.str("city", "—")}\n标签：${item.strList("tags").joinToString(" / ")}\n擅长国家：${item.strList("expertiseCountries").map { slxCountry(it) }.joinToString("、")}\n擅长业务：${item.strList("expertiseBusiness").joinToString("、")}\n粉丝：${item.int("followerCount")}"
                                dialog = (item.str("name", "名师") + if (item.bool("verified")) " · 已认证" else "") to text
                            }, contentPadding = PaddingValues(0.dp)) { Text("查看名师详情 ›", fontSize = 12.sp) }
                        }
                    }
                }
            }
        }
    }
    dialog?.let { (title, text) ->
        AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(title) },
            text = { Text(text) },
            confirmButton = { TextButton(onClick = { dialog = null }) { Text("知道了") } }
        )
    }
}

@Composable
fun UniversityDetailScreen(universityId: String, fallbackName: String, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var detail by remember { mutableStateOf<JSONObject?>(null) }
    var error by remember { mutableStateOf("") }
    var favorite by remember { mutableStateOf(false) }
    var favoriteBusy by remember { mutableStateOf(false) }
    var schoolBusy by remember { mutableStateOf(false) }
    var toast by remember { mutableStateOf("") }

    LaunchedEffect(universityId) {
        val d = SlxApi.get("/app/universities/$universityId")
        val fav = SlxApi.get("/app/me/collections?kind=university&limit=100")
        if (d.ok) detail = d.obj else error = d.msg.ifEmpty { "院校详情加载失败" }
        favorite = fav.items.any { it.str("targetId", it.str("universityId", it.str("id"))) == universityId }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onBack) { Text("‹ 返回", fontWeight = FontWeight.SemiBold) }
            Text(fallbackName.ifEmpty { "院校详情" }, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(48.dp))
        }
        if (error.isNotEmpty()) {
            SlxCard(modifier = Modifier.fillMaxWidth()) { Text(error, color = SlxColors.Red) }
        }
        if (detail == null && error.isEmpty()) {
            MutedText("正在加载院校详情…", 14)
        }
        detail?.let { u ->
            SlxCard(modifier = Modifier.fillMaxWidth(), corner = 20.dp, padding = PaddingValues(18.dp), background = SlxColors.BrandYellow, border = null) {
                Text(u.str("nameZh", fallbackName), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("${u.str("nameEn")} · ${slxCountry(u.str("country"))} ${u.str("region")}", fontSize = 13.sp, color = SlxColors.TextSecondary)
                Spacer(Modifier.height(6.dp))
                Text(if (u.int("worldRank") > 0) "世界排名 #${u.int("worldRank")}（${u.str("worldRankSource", "—")} ${u.str("worldRankYear", "")}）" else "综合排名以官方最新口径为准", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text("浏览 ${u.int("viewCount")} · 开设项目 ${u.obj("facultyCounts").int("programCount")} 个", fontSize = 12.sp, color = SlxColors.TextSecondary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        if (favoriteBusy) return@OutlinedButton
                        favoriteBusy = true
                        scope.launch {
                            val r = if (favorite) SlxApi.delete("/app/me/collections/university/$universityId") else SlxApi.put("/app/me/collections/university/$universityId")
                            favoriteBusy = false
                            if (r.ok) { favorite = !favorite; toast = if (favorite) "已收藏该院校" else "已取消收藏" } else toast = r.msg.ifEmpty { "操作失败" }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(if (favorite) "已收藏（点击取消）" else "收藏院校", fontSize = 13.sp) }
                Button(
                    onClick = {
                        if (schoolBusy) return@Button
                        schoolBusy = true
                        scope.launch {
                            val r = SlxApi.post("/app/me/school-list", JSONObject().put("universityId", universityId))
                            schoolBusy = false
                            toast = if (r.ok) "已加入选校清单，可在「我的」中查看" else r.msg.ifEmpty { "加入选校清单失败" }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SlxColors.BrandBlack, contentColor = Color.White),
                    modifier = Modifier.weight(1f)
                ) { Text("加入选校清单", fontSize = 13.sp) }
            }
            if (toast.isNotEmpty()) {
                SlxCard(modifier = Modifier.fillMaxWidth(), background = SlxColors.BrandYellowSoft, border = null) { Text(toast, fontSize = 13.sp) }
            }
            if (u.str("intro").isNotEmpty()) DetailSection("学校简介", u.str("intro"))
            if (u.str("history").isNotEmpty()) DetailSection("历史沿革", u.str("history"))
            if (u.str("location").isNotEmpty()) DetailSection("地理位置", u.str("location"))
            if (u.str("examEnvironment").isNotEmpty()) DetailSection("考试与语言环境", u.str("examEnvironment"))
            val admission = u.obj("admission")
            var rendered = false
            listOf("本科申请" to "BACHELOR", "硕士申请" to "MASTER").forEach { (label, key) ->
                val info = admission.optJSONObject(key)
                if (info != null && info.length() > 0) {
                    rendered = true
                    val lines = listOf(
                        info.str("intro"),
                        "录取率区间：${info.str("acceptanceRateMin", "—")} – ${info.str("acceptanceRateMax", "—")}",
                        "截止时间：${info.str("deadlineText", "—")}",
                        "入学季：${info.str("termText", "—")}",
                        "语言要求：${info.str("examRequirement", "—")}",
                        "申请材料：${info.str("materials", "—")}",
                        "申请流程：${info.str("process", "—")}",
                        "学费 ${info.str("tuitionMinUsd", "-")}–${info.str("tuitionMaxUsd", "-")} USD/年，总计 ${info.str("totalCostMinUsd", "-")}–${info.str("totalCostMaxUsd", "-")} USD/年",
                        if (info.str("sourceNote").isNotEmpty()) "数据说明：${info.str("sourceNote")}" else ""
                    ).filter { it.isNotEmpty() }.joinToString("\n")
                    DetailSection(label, lines)
                }
            }
            if (!rendered) DetailSection("招生信息", "暂未录入招生要求，可咨询闪留学顾问获取最新信息。")
        }
    }
}

@Composable
private fun DetailSection(title: String, body: String) {
    SlxCard(modifier = Modifier.fillMaxWidth()) {
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(body, fontSize = 13.sp, color = SlxColors.TextSecondary, lineHeight = 20.sp)
    }
}
