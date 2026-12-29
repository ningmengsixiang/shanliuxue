package com.shanliuxue.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shanliuxue.app.data.SlxApi
import com.shanliuxue.app.data.bool
import com.shanliuxue.app.data.SlxSession
import com.shanliuxue.app.data.arr
import com.shanliuxue.app.data.str
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun LoginScreen(onLoggedIn: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var phone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var agreed by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf("") }
    var statusIsError by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }
    var loggingIn by remember { mutableStateOf(false) }
    var agreementIds by remember { mutableStateOf(listOf("9000000000000000001", "9000000000000000002")) }
    var serverAddr by remember { mutableStateOf(SlxSession.apiBase) }

    LaunchedEffect(Unit) {
        val resp = SlxApi.get("/app/agreements", auth = false)
        val list = when (val d = resp.data) {
            is JSONArray -> (0 until d.length()).mapNotNull { d.optJSONObject(it) }
            is JSONObject -> d.arr("items")
            else -> emptyList()
        }
        val ids = list.mapNotNull { item ->
            val id = item.str("agreementVersionId", item.str("agreementId", item.str("id")))
            if (id.isNotEmpty()) id else null
        }
        if (ids.isNotEmpty()) agreementIds = ids
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 40.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("闪留学 · SHANLIUXUE", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
        Text("从这里，去更大的世界", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack)
        MutedText("留学选校、名师咨询、申请经验与 AI 助手，一站完成。", 14)

        Column {
            Text("服务地址（真机填电脑局域网 IP，模拟器用 10.0.2.2:8086）", fontSize = 11.sp, color = SlxColors.TextSecondary)
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = serverAddr,
                onValueChange = { serverAddr = it; SlxSession.setApiBase(ctx, it) },
                placeholder = { Text("http://172.16.30.94:8086") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        SlxCard(modifier = Modifier.fillMaxWidth(), padding = androidx.compose.foundation.layout.PaddingValues(16.dp)) {
            Text("手机号", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.TextSecondary)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = phone, onValueChange = { phone = it.filter { ch -> ch.isDigit() }.take(11) },
                placeholder = { Text("请输入 11 位手机号") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Text("验证码", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SlxColors.TextSecondary)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = code, onValueChange = { code = it.filter { ch -> ch.isDigit() }.take(6) },
                    placeholder = { Text("6 位验证码") },
                    singleLine = true, modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (sending) return@Button
                        if (phone.length != 11 || !phone.startsWith("1")) {
                            status = "请输入正确的 11 位手机号"; statusIsError = true
                        } else {
                            sending = true; statusIsError = false; status = "正在发送验证码…"
                            SlxSession.setApiBase(ctx, serverAddr)
                            scope.launch {
                                val r = SlxApi.post("/app/auth/sms-codes", JSONObject().put("phone", phone).put("scene", "LOGIN"), auth = false)
                                sending = false
                                if (r.ok || r.code == 42901) {
                                    status = "验证码已发送，本地联调验证码为 123456"; statusIsError = false
                                } else {
                                    status = r.msg.ifEmpty { "验证码发送失败" }; statusIsError = true
                                }
                            }
                        }
                    },
                    enabled = !sending,
                    colors = ButtonDefaults.buttonColors(containerColor = SlxColors.BrandYellow, contentColor = SlxColors.TextPrimary),
                    modifier = Modifier.width(116.dp)
                ) { Text(if (sending) "发送中" else "获取验证码", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            }
            Spacer(Modifier.height(8.dp))
            MutedText("本地联调验证码：123456（学生 13800000002 / 老师 13900000001）", 12)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = agreed, onCheckedChange = { agreed = it })
                Text("我已阅读并同意《用户协议》与《隐私政策》", fontSize = 12.sp, color = SlxColors.TextSecondary)
            }
            Button(
                onClick = {
                    if (loggingIn) return@Button
                    when {
                        !agreed -> { status = "请先阅读并勾选同意用户协议与隐私政策"; statusIsError = true }
                        phone.length != 11 -> { status = "请输入正确的 11 位手机号"; statusIsError = true }
                        code.isEmpty() -> { status = "请输入验证码"; statusIsError = true }
                        else -> {
                            loggingIn = true; statusIsError = false; status = "正在登录…"
                            SlxSession.setApiBase(ctx, serverAddr)
                            scope.launch {
                                val body = JSONObject()
                                    .put("phone", phone).put("code", code)
                                    .put("agreementVersionIds", JSONArray(agreementIds))
                                val r = SlxApi.post("/app/auth/sms-login", body, auth = false)
                                loggingIn = false
                                val access = r.obj.optJSONObject("tokens")?.optString("accessToken", "") ?: ""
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
                enabled = !loggingIn,
                colors = ButtonDefaults.buttonColors(containerColor = SlxColors.BrandBlack, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text(if (loggingIn) "登录中…" else "登录 / 注册", fontWeight = FontWeight.SemiBold) }
            if (status.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(status, fontSize = 12.sp, color = if (statusIsError) SlxColors.Red else SlxColors.Green)
            }
        }
    }
}
