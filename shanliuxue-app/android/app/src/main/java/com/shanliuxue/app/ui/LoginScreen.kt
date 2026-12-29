package com.shanliuxue.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.ClickableText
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shanliuxue.app.R
import com.shanliuxue.app.data.SlxApi
import com.shanliuxue.app.data.SlxSession
import com.shanliuxue.app.data.arr
import com.shanliuxue.app.data.str
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private enum class AuthMode { ENTRY, CODE }

@Composable
fun LoginScreen(onLoggedIn: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var mode by remember { mutableStateOf(AuthMode.ENTRY) }
    var showQuick by remember { mutableStateOf(false) }
    var showServer by remember { mutableStateOf(false) }
    var agreementsLoaded by remember { mutableStateOf(false) }
    var agreementIds by remember { mutableStateOf(listOf("9000000000000000001", "9000000000000000002")) }
    var toast by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val resp = SlxApi.get("/app/agreements", auth = false)
        val list = when (val d = resp.data) {
            is JSONArray -> (0 until d.length()).mapNotNull { d.optJSONObject(it) }
            is JSONObject -> d.arr("items")
            else -> emptyList()
        }
        val ids = list.mapNotNull { item ->
            val id = item.str("agreementCode").ifEmpty {
                item.str("agreementVersionId").ifEmpty { item.str("agreementId").ifEmpty { item.str("id") } }
            }
            if (id.isNotEmpty()) id else null
        }
        if (ids.isNotEmpty()) agreementIds = ids
        agreementsLoaded = true
    }

    Box(modifier = Modifier.fillMaxSize().background(SlxColors.BgPrimary)) {
        if (mode == AuthMode.ENTRY) {
            LoginEntryScreen(
                onLoginClick = { showQuick = true },
                onServerClick = { showServer = true }
            )
        } else {
            CodeLoginScreen(
                agreementIds = agreementIds,
                onBack = { mode = AuthMode.ENTRY },
                onLoggedIn = onLoggedIn
            )
        }

        if (showQuick) {
            QuickLoginSheet(
                onDismiss = { showQuick = false },
                onGoCode = { showQuick = false; mode = AuthMode.CODE },
                onUnsupported = { toast = "演示环境暂不支持第三方/一键取号，请使用手机号验证码登录" }
            )
        }

        if (toast.isNotEmpty()) {
            LaunchedEffect(toast) { delay(2200); toast = "" }
            Box(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 120.dp).padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(12.dp)).background(Color.Black.copy(alpha = 0.82f))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) { Text(toast, color = Color.White, fontSize = 13.sp, textAlign = TextAlign.Center) }
        }
    }

    if (showServer) {
        var addr by remember { mutableStateOf(SlxSession.apiBase) }
        AlertDialog(
            onDismissRequest = { showServer = false },
            title = { Text("服务地址", fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("真机联调填电脑局域网 IP 或 adb reverse 地址（如 http://127.0.0.1:8086）", fontSize = 12.sp, color = SlxColors.TextSecondary)
                    OutlinedTextField(value = addr, onValueChange = { addr = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = { SlxSession.setApiBase(ctx, addr); showServer = false }) { Text("保存") }
            },
            dismissButton = { TextButton(onClick = { showServer = false }) { Text("取消") } }
        )
    }
}

/* =====================================================================
   1-1-1 登录入口（对齐 H5 .au-entry: 黄渐变 + auth-entry 插画 + 黄按钮）
   ===================================================================== */
@Composable
private fun LoginEntryScreen(onLoginClick: () -> Unit, onServerClick: () -> Unit) {
    val bg = Brush.verticalGradient(
        0f to Color(0xFFFFF202),
        0.18f to Color(0xFFFFF43A),
        0.40f to Color(0xFFFFF88E),
        0.56f to Color(0xFFFFFBBC),
        0.68f to Color(0xFFFFFEF2),
        0.78f to Color(0xFFFFFFFF),
        1f to Color(0xFFFFFFFF)
    )
    Column(
        modifier = Modifier.fillMaxSize().background(bg).statusBarsPadding().navigationBarsPadding().imePadding()
            .padding(top = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.auth_entry),
            contentDescription = "AI智能选校方案",
            contentScale = ContentScale.Fit,
            alignment = Alignment.TopCenter,
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 25.dp).clip(RoundedCornerShape(20.dp))
        )
        Spacer(Modifier.height(34.dp))
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 25.dp).height(50.dp)
                .shadow(10.dp, RoundedCornerShape(16.dp), clip = false)
                .clip(RoundedCornerShape(16.dp))
                .background(SlxColors.BrandYellow)
                .clickable(onClick = onLoginClick),
            contentAlignment = Alignment.Center
        ) {
            Text("登录/注册", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack, letterSpacing = 2.sp)
        }
        Box(
            modifier = Modifier.padding(top = 10.dp).clickable(onClick = onServerClick).padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text("服务设置", fontSize = 10.sp, color = SlxColors.TextPrimary.copy(alpha = 0.35f))
        }
        Spacer(Modifier.height(30.dp))
    }
}

/* =====================================================================
   1-1-2 一键登录弹层（对齐 H5 .au-sheet）
   ===================================================================== */
@Composable
private fun QuickLoginSheet(onDismiss: () -> Unit, onGoCode: () -> Unit, onUnsupported: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color.White).navigationBarsPadding()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                .padding(start = 30.dp, end = 30.dp, top = 16.dp, bottom = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                SlxIconButton("close", onClick = onDismiss, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 2.dp), size = 24.dp, strokeWidth = 2.2.dp)
            }
            Spacer(Modifier.height(8.dp))
            Image(painterResource(R.drawable.auth_logo), contentDescription = "闪留学", modifier = Modifier.size(50.dp), contentScale = ContentScale.Fit)
            Spacer(Modifier.height(22.dp))
            Text("189****6130", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack, letterSpacing = 1.sp)
            Spacer(Modifier.height(9.dp))
            Text("中国电信提供认证服务", fontSize = 14.sp, color = Color(0xFF9A9A9A))
            Spacer(Modifier.height(34.dp))
            Box(
                modifier = Modifier.fillMaxWidth().height(50.dp).shadow(8.dp, RoundedCornerShape(16.dp), clip = false)
                    .clip(RoundedCornerShape(16.dp)).background(SlxColors.BrandYellow).clickable(onClick = onUnsupported),
                contentAlignment = Alignment.Center
            ) { Text("本机号码一键登录", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack) }
            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onGoCode).padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    SlxIcon("message", size = 18.dp, color = Color(0xFF333333), strokeWidth = 1.8.dp)
                    Spacer(Modifier.width(6.dp))
                    Text("其他号码登录", fontSize = 15.sp, color = Color(0xFF333333))
                }
                Box(Modifier.width(1.dp).height(16.dp).background(Color(0xFFDDDDDD)))
                Row(modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onGoCode).padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    SlxIcon("shield", size = 18.dp, color = Color(0xFF333333), strokeWidth = 1.8.dp)
                    Spacer(Modifier.width(6.dp))
                    Text("账号密码登录", fontSize = 15.sp, color = Color(0xFF333333))
                }
            }
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(44.dp)) {
                Box(modifier = Modifier.size(46.dp).clip(CircleShape).border(1.dp, SlxColors.Border, CircleShape).clickable(onClick = onUnsupported), contentAlignment = Alignment.Center) {
                    Text("微", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF07C160))
                }
                Box(modifier = Modifier.size(46.dp).clip(CircleShape).border(1.dp, SlxColors.Border, CircleShape).clickable(onClick = onUnsupported), contentAlignment = Alignment.Center) {
                    Text("A", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }
            Spacer(Modifier.height(26.dp))
            Text("登录即同意《中国电信认证服务条款》《用户协议》和《隐私政策》并同意本机号码登录", fontSize = 12.sp, color = SlxColors.TextSecondary, lineHeight = 18.sp)
        }
    }
}

/* =====================================================================
   1-1-3 手机号码登录（对齐 H5 .au-page/.au-field/.au-btn/.au-agree）
   ===================================================================== */
@Composable
private fun CodeLoginScreen(agreementIds: List<String>, onBack: () -> Unit, onLoggedIn: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var phone by remember { mutableStateOf(SlxSession.phone.ifEmpty { "13800000002" }) }
    var code by remember { mutableStateOf("") }
    var agreed by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var statusIsError by remember { mutableStateOf(false) }
    var countdown by remember { mutableStateOf(0) }
    var sending by remember { mutableStateOf(false) }
    var loggingIn by remember { mutableStateOf(false) }
    var docDialog by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(countdown) {
        if (countdown > 0) {
            delay(1000)
            countdown -= 1
        }
    }

    val bg = Brush.verticalGradient(
        0f to Color(0xFFFFFCCC), 0.30f to Color(0xFFFFFDE3), 0.55f to Color(0xFFFFFEF7), 0.74f to Color(0xFFFFFFFF), 1f to Color.White
    )

    Column(
        modifier = Modifier.fillMaxSize().background(bg).statusBarsPadding().navigationBarsPadding().imePadding()
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(44.dp).padding(start = 16.dp), contentAlignment = Alignment.CenterStart) {
            Box(modifier = Modifier.size(36.dp).clip(CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                SlxIcon("back", size = 26.dp, color = SlxColors.BrandBlack, strokeWidth = 2.2.dp)
            }
        }
        Column(modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 28.dp)) {
            Spacer(Modifier.height(46.dp))
            Image(painterResource(R.drawable.auth_logo), contentDescription = "闪留学", modifier = Modifier.size(45.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Fit)
            Spacer(Modifier.height(20.dp))
            Text("手机号码登录", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack)
            Spacer(Modifier.height(26.dp))

            // 手机号输入
            Row(
                modifier = Modifier.fillMaxWidth().height(48.dp).shadow(2.dp, RoundedCornerShape(16.dp), clip = false)
                    .clip(RoundedCornerShape(16.dp)).background(Color.White).padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = phone,
                    onValueChange = { v -> phone = v.filter { it.isDigit() }.take(11); if (statusIsError) status = "" },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 16.sp, color = SlxColors.BrandBlack, letterSpacing = 0.2.sp),
                    cursorBrush = SolidColor(SlxColors.BrandBlack),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (phone.isEmpty()) Text("请输入手机号码", fontSize = 16.sp, color = Color(0xFFB6B6B6))
                        inner()
                    }
                )
            }
            Spacer(Modifier.height(14.dp))
            // 验证码输入
            Row(
                modifier = Modifier.fillMaxWidth().height(48.dp).shadow(2.dp, RoundedCornerShape(16.dp), clip = false)
                    .clip(RoundedCornerShape(16.dp)).background(Color.White).padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = code,
                    onValueChange = { v -> code = v.filter { it.isDigit() }.take(6); if (statusIsError) status = "" },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 16.sp, color = SlxColors.BrandBlack, letterSpacing = 0.2.sp),
                    cursorBrush = SolidColor(SlxColors.BrandBlack),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (code.isEmpty()) Text("请输入验证码", fontSize = 16.sp, color = Color(0xFFB6B6B6))
                        inner()
                    }
                )
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(enabled = !sending && countdown == 0) {
                        if (phone.length != 11 || !phone.startsWith("1")) {
                            status = "请先输入正确的 11 位手机号"; statusIsError = true
                        } else if (!sending && countdown == 0) {
                            sending = true; statusIsError = false; status = "正在发送验证码…"
                            scope.launch {
                                val r = SlxApi.post("/app/auth/sms-codes", JSONObject().put("phone", phone).put("scene", "LOGIN"), auth = false)
                                sending = false
                                if (r.ok || r.code == 42901) {
                                    countdown = 60
                                    status = "验证码已发送，演示验证码：123456"; statusIsError = false
                                } else {
                                    status = r.msg.ifEmpty { "验证码发送失败" }; statusIsError = true
                                }
                            }
                        }
                    }.padding(vertical = 6.dp, horizontal = 4.dp)
                ) {
                    Text(
                        text = when { sending -> "发送中…"; countdown > 0 -> "${countdown}s 后重发"; else -> "获取验证码" },
                        fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                        color = if (countdown > 0 || sending) Color(0xFFB6B6B6) else SlxColors.BrandBlack
                    )
                }
            }
            if (status.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(status, fontSize = 12.sp, color = if (statusIsError) SlxColors.Red else SlxColors.Green)
            }
            Spacer(Modifier.height(14.dp))
            Text("未注册的手机号验证后，将自动创建闪留学账号", fontSize = 13.sp, color = SlxColors.TextSecondary)
            Spacer(Modifier.height(26.dp))
            Box(
                modifier = Modifier.fillMaxWidth().height(46.dp).shadow(8.dp, RoundedCornerShape(14.dp), clip = false)
                    .clip(RoundedCornerShape(14.dp)).background(if (loggingIn) SlxColors.BrandYellowHover else SlxColors.BrandYellow)
                    .clickable(enabled = !loggingIn) {
                        if (loggingIn) return@clickable
                        when {
                            !agreed -> { status = "请先阅读并勾选同意《用户协议》和《隐私政策》"; statusIsError = true }
                            phone.length != 11 || !phone.startsWith("1") -> { status = "请输入正确的 11 位手机号"; statusIsError = true }
                            code.isEmpty() -> { status = "请输入验证码"; statusIsError = true }
                            else -> {
                                loggingIn = true; statusIsError = false; status = "正在登录…"
                                scope.launch {
                                    val body = JSONObject().put("phone", phone).put("code", code)
                                        .put("agreementVersionIds", JSONArray(agreementIds))
                                    val r = SlxApi.post("/app/auth/sms-login", body, auth = false)
                                    loggingIn = false
                                    val access = r.obj.optJSONObject("tokens")?.optString("accessToken", "")?.ifEmpty { null }
                                        ?: r.obj.str("accessToken")
                                    if (r.ok && access.isNotEmpty()) {
                                        SlxSession.save(ctx, access, phone)
                                        status = "登录成功"; statusIsError = false
                                        onLoggedIn()
                                    } else {
                                        status = r.msg.ifEmpty { "登录失败，请检查验证码" }; statusIsError = true
                                    }
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(if (loggingIn) "登录中…" else "登 录", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack, letterSpacing = 1.sp)
            }
            Spacer(Modifier.height(24.dp))
            // 演示账号提示（方便联调，H5 中为 toast 内联演示码）
            Text("本地联调：学生 13800000002 / 老师 13900000001，演示验证码 123456", fontSize = 11.sp, color = SlxColors.TextTertiary)
            Spacer(Modifier.height(36.dp))
        }
        AgreementRow(
            agreed = agreed,
            onToggle = {
                agreed = !agreed
                if (agreed && status == "请先阅读并勾选同意《用户协议》和《隐私政策》") { status = ""; statusIsError = false }
            },
            onLinkClick = { docDialog = it },
            modifier = Modifier.padding(horizontal = 24.dp).padding(bottom = 24.dp)
        )
    }

    if (docDialog != null) {
        AlertDialog(
            onDismissRequest = { docDialog = null },
            title = { Text(docDialog!!, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (docDialog!!.contains("隐私")) "闪留学非常重视您的个人信息与隐私保护。我们仅在为您提供选校、留学咨询、社区与翻译等服务所必需的范围内收集、使用和保存信息，并按《闪留学隐私政策》落实加密、权限与审计要求。"
                    else "欢迎使用闪留学。使用手机号登录/注册即表示您同意《闪留学用户服务协议》与《闪留学隐私政策》，并按平台规则使用院校库、AI 小闪、圈子、翻译与咨询服务。",
                    fontSize = 13.sp, lineHeight = 21.sp, color = SlxColors.TextSecondary
                )
            },
            confirmButton = { TextButton(onClick = { docDialog = null }) { Text("我知道了") } }
        )
    }
}

@Composable
private fun AgreementRow(agreed: Boolean, onToggle: () -> Unit, onLinkClick: (String) -> Unit, modifier: Modifier = Modifier) {
    val full = "登录即同意《中国电信认证服务条款》《用户协议》和《隐私政策》并同意本机号码登录"
    val spans = listOf("《中国电信认证服务条款》", "《用户协议》", "《隐私政策》")
    val annotated = buildAnnotatedString {
        val base = SpanStyle(fontSize = 12.sp, color = Color(0xFF999999))
        append(full)
        addStyle(base, 0, full.length)
        spans.forEach { s ->
            val start = full.indexOf(s)
            if (start >= 0) addStyle(SpanStyle(color = Color(0xFF5192FF)), start, start + s.length)
        }
    }
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier.padding(top = 3.dp).size(17.dp).clip(CircleShape)
                .background(if (agreed) SlxColors.BrandBlack else Color.White)
                .border(1.5.dp, if (agreed) SlxColors.BrandBlack else Color(0xFFC7C7C7), CircleShape)
                .clickable(onClick = onToggle),
            contentAlignment = Alignment.Center
        ) {
            if (agreed) SlxIcon("check", size = 11.dp, color = SlxColors.BrandYellow, strokeWidth = 2.6.dp)
        }
        Spacer(Modifier.width(8.dp))
        ClickableText(
            text = annotated,
            modifier = Modifier.weight(1f),
            onClick = { offset ->
                var clickedLink = false
                var cursor = 0
                spans.forEach { s ->
                    val idx = full.indexOf(s)
                    if (idx >= 0) {
                        // 逐字符前缀宽度无法精确还原时按业务顺序区间近似，区间足够覆盖蓝色链接
                        if (offset in idx..(idx + s.length - 1)) { clickedLink = true; onLinkClick(s.trim('《', '》')) }
                    }
                }
                if (!clickedLink) onToggle()
            }
        )
    }
}

/* =====================================================================
   2-1 身份选择（对齐 H5 identity + 设计稿 auth-id-1..6）
   ===================================================================== */
private data class IdentityOption(val code: String, val name: String, val icon: Int, val role: String)

private val IDENTITY_OPTIONS = listOf(
    IdentityOption("HIGH_SCHOOL", "高中生", R.drawable.auth_id_1, "student"),
    IdentityOption("UNDERGRADUATE", "大学生", R.drawable.auth_id_2, "student"),
    IdentityOption("OVERSEAS_STUDENT", "留学生", R.drawable.auth_id_3, "student"),
    IdentityOption("EMPLOYED", "在职人员", R.drawable.auth_id_4, "student"),
    IdentityOption("OTHER", "其他", R.drawable.auth_id_5, "student"),
    IdentityOption("EDUCATOR", "教育从业者", R.drawable.auth_id_6, "teacher")
)

@Composable
fun IdentityScreen(onBack: () -> Unit, onDone: () -> Unit) {
    val scope = rememberCoroutineScope()
    var selected by remember { mutableStateOf<IdentityOption?>(null) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    fun enter() {
        val opt = selected ?: return
        if (saving) return
        saving = true; error = ""
        scope.launch {
            val r = SlxApi.put("/app/me/identity", JSONObject().put("identity", opt.code).put("confirm", true))
            saving = false
            if (r.ok) onDone() else error = r.msg.ifEmpty { "身份保存失败，请稍后重试" }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(0f to Color(0xFFFFFCCC), 0.35f to Color(0xFFFFFDE3), 0.65f to Color(0xFFFFFEF7), 1f to Color.White))
            .statusBarsPadding().navigationBarsPadding()
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 6.dp), contentAlignment = Alignment.CenterStart) {
            Box(modifier = Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                SlxIcon("back", size = 26.dp, color = SlxColors.BrandBlack, strokeWidth = 2.2.dp)
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            Image(painterResource(R.drawable.auth_id_title), contentDescription = "请选择您的身份", modifier = Modifier.height(42.dp), contentScale = ContentScale.Fit)
            Spacer(Modifier.height(8.dp))
            Text("开启您的闪留学之旅", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.BrandBlack)
            Spacer(Modifier.height(28.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                IDENTITY_OPTIONS.chunked(3).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEach { opt ->
                            val on = selected?.code == opt.code
                            Column(
                                modifier = Modifier.weight(1f).height(104.dp)
                                    .shadow(if (on) 10.dp else 3.dp, RoundedCornerShape(16.dp), clip = false)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (on) Color(0xFFFFF9C9) else Color.White)
                                    .border(if (on) 2.dp else 0.dp, if (on) SlxColors.BrandBlack else Color.Transparent, RoundedCornerShape(16.dp))
                                    .clickable {
                                        if (on) enter() else { selected = opt; error = "" }
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Image(painterResource(opt.icon), contentDescription = opt.name, modifier = Modifier.size(46.dp), contentScale = ContentScale.Fit)
                                Spacer(Modifier.height(7.dp))
                                Text(opt.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack, maxLines = 1)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Box(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.6f))
                    .border(1.dp, Color(0xFFEFEFEF), RoundedCornerShape(12.dp)).padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text("选择您的身份后，可查看对应的服务与代表标签；再次点击已选卡片可直接进入。", fontSize = 12.sp, color = SlxColors.TextSecondary, lineHeight = 18.sp)
            }
            if (error.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(error, fontSize = 12.sp, color = SlxColors.Red)
            }
            Spacer(Modifier.height(24.dp))
        }
        val enabled = selected != null && !saving
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 24.dp).height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (enabled) SlxColors.BrandYellow else SlxColors.YellowGradientTop)
                .clickable(enabled = enabled) { enter() },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = when { saving -> "正在进入…"; selected == null -> "请先选择身份"; else -> "进入闪留学" },
                    fontSize = 16.sp, fontWeight = FontWeight.Bold,
                    color = if (enabled) SlxColors.BrandBlack else Color(0xFF9B9A86)
                )
                Spacer(Modifier.width(6.dp))
                SlxIcon("arrowRight", size = 18.dp, color = if (enabled) SlxColors.BrandBlack else Color(0xFF9B9A86), strokeWidth = 2.dp)
            }
        }
    }
}