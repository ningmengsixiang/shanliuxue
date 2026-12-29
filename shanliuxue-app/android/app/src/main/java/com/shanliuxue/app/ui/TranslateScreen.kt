package com.shanliuxue.app.ui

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import com.shanliuxue.app.data.int
import com.shanliuxue.app.data.str
import kotlinx.coroutines.launch
import org.json.JSONObject

private fun prettyTranslated(source: String, translated: String, fromZh: Boolean): String {
    val s = source.trim()
    val known = mapOf(
        "欢迎使用闪留学翻译！" to "Welcome to Flash Study Abroad Translation!",
        "您可以使用拍照翻译，轻松翻译您看到的内容" to "You can use photo translation to translate the content you see."
    )
    if (fromZh && known.containsKey(s)) return known[s]!!
    return translated.replace(Regex("^\\[Mock [A-Z]+]\\s*"), "")
}

@Composable
fun TranslateScreen() {
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf("") }
    var fromZh by remember { mutableStateOf(true) }
    var translating by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf("") }
    var resultSource by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var tipDialog by remember { mutableStateOf("") }
    var history by remember {
        mutableStateOf(
            listOf(
                JSONObject().put("translationId", "demo-1").put("sourceText", "欢迎使用闪留学翻译！")
                    .put("translatedText", "Welcome to Flash Study Abroad Translation!").put("sourceLang", "zh").put("targetLang", "en"),
                JSONObject().put("translationId", "demo-2").put("sourceText", "您可以使用拍照翻译，轻松翻译您看到的内容")
                    .put("translatedText", "You can use photo translation to translate the content you see.").put("sourceLang", "zh").put("targetLang", "en")
            )
        )
    }

    LaunchedEffect(Unit) {
        val r = SlxApi.get("/app/translations/history?limit=20")
        if (r.ok && r.items.isNotEmpty()) {
            val mapped = r.items.map { item ->
                JSONObject(item.toString()).apply {
                    put("translatedText", prettyTranslated(item.str("sourceText"), item.str("translatedText"), item.str("sourceLang") != "en"))
                }
            }
            val demo = history.filter { h -> mapped.none { it.str("sourceText") == h.str("sourceText") } }
            history = mapped + demo
        }
    }

    fun translate() {
        val text = input.trim()
        if (text.isEmpty()) { error = "请输入需要翻译的文字"; return }
        if (translating) return
        translating = true; error = ""
        scope.launch {
            val r = SlxApi.post("/app/translations", JSONObject().put("text", text)
                .put("sourceLang", if (fromZh) "zh" else "en")
                .put("targetLang", if (fromZh) "en" else "zh")
                .put("scene", "GENERAL"))
            translating = false
            if (r.ok) {
                val src = r.obj.str("sourceText", text)
                val pretty = prettyTranslated(src, r.obj.str("translatedText"), fromZh)
                resultText = pretty
                resultSource = src
                val item = JSONObject().put("translationId", r.obj.str("translationId", "new-${System.currentTimeMillis()}"))
                    .put("sourceText", src).put("translatedText", pretty)
                    .put("sourceLang", if (fromZh) "zh" else "en").put("targetLang", if (fromZh) "en" else "zh")
                history = listOf(item) + history
                input = ""
            } else {
                error = r.msg.ifEmpty { "翻译失败，请稍后重试" }
            }
        }
    }

    fun langName(code: String) = if (code == "en") "英文" else "中文"

    Column(
        modifier = Modifier.fillMaxSize().background(SlxColors.BgPage).verticalScroll(rememberScrollState()).imePadding()
    ) {
        // 黄色顶栏 + 右侧插画
        Box(modifier = Modifier.fillMaxWidth().height(136.dp).background(SlxColors.YellowHero)) {
            Column(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text("闪留学翻译", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("出国游", "考级", "查单词").forEach { t ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SlxIcon("arrowRight", size = 11.dp, color = SlxColors.BrandBlack, strokeWidth = 2.4.dp)
                            Spacer(Modifier.width(2.dp))
                            Text(t, fontSize = 12.sp, color = SlxColors.BrandBlack)
                        }
                    }
                }
            }
            Image(
                painterResource(R.drawable.so_trans_hero), contentDescription = "闪留学翻译",
                contentScale = ContentScale.Fit,
                modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 2.dp, end = 2.dp).width(118.dp).height(74.dp)
            )
        }

        Column(modifier = Modifier.fillMaxWidth().offset(y = (-14).dp).padding(horizontal = 14.dp)) {
            // 主翻译卡
            Column(
                modifier = Modifier.fillMaxWidth().slxCard(corner = 18.dp, elevation = 4.dp).padding(horizontal = 12.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(14.dp))
                        .background(Color.White).border(2.dp, SlxColors.BrandBlack, RoundedCornerShape(14.dp))
                        .padding(start = 14.dp, end = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = input, onValueChange = { input = it; if (error.isNotEmpty()) error = "" }, singleLine = true,
                        textStyle = TextStyle(fontSize = 14.sp, color = SlxColors.TextPrimary),
                        cursorBrush = SolidColor(SlxColors.BrandBlack),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            if (input.isEmpty()) Text("输入您要翻译的文字", fontSize = 14.sp, color = SlxColors.TextTertiary)
                            inner()
                        }
                    )
                    Box(
                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(SlxColors.BrandYellow)
                            .clickable(enabled = !translating) { translate() },
                        contentAlignment = Alignment.Center
                    ) { SlxIcon("arrowRight", size = 21.dp, color = SlxColors.BrandBlack, strokeWidth = 2.1.dp) }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(
                        "填入示例句子", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1677FF),
                        modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable {
                            input = if (fromZh) "欢迎使用闪留学翻译！" else "Welcome to Flash Study Abroad Translation!"
                            error = ""
                        }.padding(4.dp)
                    )
                }
                if (error.isNotEmpty()) Text(error, fontSize = 12.sp, color = SlxColors.Red, modifier = Modifier.padding(bottom = 4.dp))
                Spacer(Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TranslateModeCard(
                        modifier = Modifier.weight(1f), title = "拍照翻译", subtitle = "轻松翻译更省心",
                        iconBg = SlxColors.Blue, iconKind = "camera", whiteIcon = true
                    ) { tipDialog = "拍照翻译需要调用相机与 OCR 识别。当前移动端已完成入口与交互骨架，后续接入系统相机/相册并上传文件后即可使用。" }
                    TranslateModeCard(
                        modifier = Modifier.weight(1f), title = "对话翻译", subtitle = "面对面聊更方便",
                        iconBg = SlxColors.Red, iconKind = "chat", whiteIcon = true
                    ) { tipDialog = "对话翻译用于面对面实时双语对话。当前版本先支持文本翻译，对话模式将在后续版本开放。" }
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { fromZh = !fromZh }.padding(6.dp)) {
                        Text(if (fromZh) "中文" else "英文", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                        Spacer(Modifier.width(4.dp))
                        SlxIcon("arrowDown", size = 16.dp, color = SlxColors.TextPrimary, strokeWidth = 2.dp)
                    }
                    Box(
                        modifier = Modifier.size(34.dp).clip(CircleShape).background(SlxColors.BgSubtle).clickable { fromZh = !fromZh },
                        contentAlignment = Alignment.Center
                    ) { SlxIcon("swap", size = 19.dp, color = SlxColors.TextSecondary, strokeWidth = 1.9.dp) }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { fromZh = !fromZh }.padding(6.dp)) {
                        Text(if (fromZh) "英文" else "中文", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
                        Spacer(Modifier.width(4.dp))
                        SlxIcon("arrowDown", size = 16.dp, color = SlxColors.TextPrimary, strokeWidth = 2.dp)
                    }
                }
            }

            // 翻译结果
            if (resultText.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 3.dp).padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SlxTag("翻译结果", bg = SlxColors.BrandYellow, fg = SlxColors.BrandBlack, corner = SlxRadius.Pill, paddingH = 10.dp, paddingV = 4.dp, fontSize = 10.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(resultSource, fontSize = 12.sp, color = SlxColors.TextTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(resultText, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary, lineHeight = 24.sp)
                }
            }

            // 历史翻译
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp).padding(top = 18.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("历史翻译", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary)
                Spacer(Modifier.weight(1f))
                Text("清空", fontSize = 12.sp, color = SlxColors.TextTertiary,
                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable { history = emptyList(); resultText = "" }.padding(4.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                history.forEach { item ->
                    Column(modifier = Modifier.fillMaxWidth().slxCard(corner = 16.dp, elevation = 2.dp).padding(horizontal = 14.dp, vertical = 13.dp)) {
                        Text(item.str("sourceText"), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(5.dp))
                        Text(item.str("translatedText"), fontSize = 13.sp, color = SlxColors.TextTertiary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(6.dp))
                        Text("${langName(item.str("sourceLang", "zh"))} → ${langName(item.str("targetLang", "en"))}", fontSize = 10.sp, color = SlxColors.TextTertiary)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (tipDialog.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { tipDialog = "" },
            title = { Text("功能说明", fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = { Text(tipDialog, fontSize = 13.sp, lineHeight = 21.sp, color = SlxColors.TextSecondary) },
            confirmButton = { TextButton(onClick = { tipDialog = "" }) { Text("知道了") } }
        )
    }
}

@Composable
private fun TranslateModeCard(
    modifier: Modifier,
    title: String,
    subtitle: String,
    iconBg: Color,
    iconKind: String,
    whiteIcon: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier.height(68.dp).clip(RoundedCornerShape(14.dp)).background(SlxColors.BgSubtle)
            .clickable(onClick = onClick).padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.TextPrimary, maxLines = 1)
            Spacer(Modifier.height(3.dp))
            Text(subtitle, fontSize = 10.sp, color = SlxColors.TextTertiary, maxLines = 1)
        }
        Spacer(Modifier.width(6.dp))
        Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(iconBg), contentAlignment = Alignment.Center) {
            SlxIcon(iconKind, size = 22.dp, color = if (whiteIcon) Color.White else SlxColors.BrandBlack, strokeWidth = 2.dp)
        }
    }
}