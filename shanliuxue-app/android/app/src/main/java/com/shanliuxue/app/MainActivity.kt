package com.shanliuxue.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shanliuxue.app.data.SlxApi
import com.shanliuxue.app.data.SlxSession
import com.shanliuxue.app.data.int
import com.shanliuxue.app.data.obj
import com.shanliuxue.app.data.str
import com.shanliuxue.app.ui.AiScreen
import com.shanliuxue.app.ui.CertScreen
import com.shanliuxue.app.ui.CollegeListScreen
import com.shanliuxue.app.ui.CommunityScreen
import com.shanliuxue.app.ui.ExtraListScreen
import com.shanliuxue.app.ui.FavoritesScreen
import com.shanliuxue.app.ui.HomeScreen
import com.shanliuxue.app.ui.IdentityScreen
import com.shanliuxue.app.ui.LoginScreen
import com.shanliuxue.app.ui.MeScreen
import com.shanliuxue.app.ui.MessagesScreen
import com.shanliuxue.app.ui.OrdersScreen
import com.shanliuxue.app.ui.PostDetailScreen
import com.shanliuxue.app.ui.ProfileScreen
import com.shanliuxue.app.ui.TeacherDetailScreen
import com.shanliuxue.app.ui.RateTestScreen
import com.shanliuxue.app.ui.SchoolListScreen
import com.shanliuxue.app.ui.PublishScreen
import com.shanliuxue.app.ui.SlxColors
import com.shanliuxue.app.ui.SlxTheme
import com.shanliuxue.app.ui.TeacherStudentsScreen
import com.shanliuxue.app.ui.TranslateScreen
import com.shanliuxue.app.ui.UniversityDetailScreen
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        SlxSession.init(applicationContext)
        setContent { SlxTheme { AppRoot() } }
    }
}

@Composable
fun AppRoot() {
    val ctx = LocalContext.current
    var loggedIn by remember { mutableStateOf(SlxSession.isLoggedIn) }
    var showIdentity by remember { mutableStateOf(false) }
    var refreshKey by remember { mutableStateOf(0) }

    when {
        !loggedIn -> LoginScreen(onLoggedIn = {
            loggedIn = true
            showIdentity = true
        })
        showIdentity -> IdentityScreen(
            onBack = {
                SlxSession.logout(ctx)
                loggedIn = false
                showIdentity = false
            },
            onDone = {
                showIdentity = false
                refreshKey++
            }
        )
        else -> MainScreen(refreshKey = refreshKey, onLogout = {
            SlxSession.logout(ctx)
            loggedIn = false
            showIdentity = false
        })
    }
}

private data class SlxTab(val label: String, val icon: Int, val iconOn: Int? = null)

private data class SlxRoute(val kind: String, val payload: JSONObject? = null)

private val extraTitles = mapOf(
    "rate" to "录取率测试",
    "rankings" to "排名大全",
    "majors" to "专业库",
    "cases" to "全球案例",
    "projects" to "招生项目",
    "credit" to "学分转化",
    "lectures" to "科研讲座",
    "teachers" to "名师咨询",
    "mall" to "留学商城",
    "coupon" to "我的优惠券",
    "consult" to "咨询记录",
    "remit" to "留学汇款",
    "service" to "我的服务",
    "otherTest" to "其他测试"
)

@Composable
fun MainScreen(refreshKey: Int = 0, onLogout: () -> Unit) {
    val ctx = LocalContext.current
    var bootKey by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf("") }
    var user by remember { mutableStateOf(JSONObject()) }
    var tab by remember { mutableStateOf(0) }
    var stack by remember { mutableStateOf(listOf<SlxRoute>()) }

    LaunchedEffect(refreshKey, bootKey) {
        loading = true; loadError = ""
        val r = SlxApi.get("/app/bootstrap")
        loading = false
        if (r.ok) {
            val d = r.obj
            user = d.obj("user")
        } else if (r.code == 401) {
            onLogout()
        } else {
            loadError = r.msg.ifEmpty { "加载失败，请检查网络后重试" }
        }
    }

    val openAction: (String, JSONObject?) -> Unit = { kind, payload ->
        when (kind) {
            "logout" -> onLogout()
            "aiTab" -> tab = 1
            "post" -> if (payload != null) stack = stack + SlxRoute("post", payload)
            "publish" -> stack = stack + SlxRoute("publish", null)
            "university" -> if (payload != null) stack = stack + SlxRoute("university", payload)
            "rankingBoard" -> stack = stack + SlxRoute("rankings", payload)
            "teacher" -> if (payload != null) stack = stack + SlxRoute("teacher", payload)
            "rateTest" -> if (payload != null) stack = stack + SlxRoute("rateTest", payload)
            "identity" -> stack = stack + SlxRoute("identity", null)
            "college", "messages", "favorites", "schoolList", "orders", "cert", "profile" ->
                stack = stack + SlxRoute(kind, payload)
            in extraTitles.keys -> stack = stack + SlxRoute(kind, payload)
            else -> stack = stack + SlxRoute(kind, payload)
        }
    }

    if (loading && user.length() == 0) {
        Box(
            modifier = Modifier.fillMaxSize().background(SlxColors.YellowHero).statusBarsPadding().navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(painterResource(R.drawable.auth_logo), contentDescription = "闪留学", modifier = Modifier.height(64.dp), contentScale = ContentScale.Fit)
                Spacer(Modifier.height(18.dp))
                Text("闪留学", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = SlxColors.BrandBlack)
                Spacer(Modifier.height(10.dp))
                Text("正在加载…", fontSize = 12.sp, color = SlxColors.BrandBlack.copy(alpha = 0.6f))
            }
        }
        return
    }

    if (loadError.isNotEmpty() && user.length() == 0) {
        Column(
            modifier = Modifier.fillMaxSize().background(SlxColors.BgPage).statusBarsPadding().navigationBarsPadding().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(painterResource(R.drawable.so_empty_order), contentDescription = null, modifier = Modifier.size(130.dp), contentScale = ContentScale.Fit)
            Spacer(Modifier.height(14.dp))
            Text("页面加载失败", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SlxColors.TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text(loadError, fontSize = 12.sp, color = SlxColors.TextTertiary)
            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(SlxColors.BrandYellow)
                    .clickable { bootKey++ }.padding(horizontal = 28.dp, vertical = 12.dp)
            ) { Text("重新加载", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlxColors.BrandBlack) }
            Spacer(Modifier.height(10.dp))
            Text("退出登录", fontSize = 13.sp, color = SlxColors.TextSecondary, modifier = Modifier.clickable { onLogout() }.padding(8.dp))
        }
        return
    }

    val current = stack.lastOrNull()
    if (current != null) {
        val close: () -> Unit = { stack = stack.dropLast(1) }
        when (current.kind) {
            "college" -> CollegeListScreen(onBack = close, onAction = openAction)
            "university" -> {
                val p = current.payload ?: JSONObject()
                UniversityDetailScreen(
                    universityId = p.str("universityId", p.str("targetId")),
                    fallback = p,
                    onBack = close,
                    onAction = openAction
                )
            }
            "post" -> current.payload?.let { PostDetailScreen(post = it, onBack = close, onAction = openAction) }
            "publish" -> PublishScreen(onBack = close, onPublished = { close() })
            "messages" -> MessagesScreen(onBack = close, onAction = openAction)
            "favorites" -> FavoritesScreen(onBack = close, onAction = openAction)
            "schoolList" -> SchoolListScreen(onBack = close, onAction = openAction)
            "orders" -> OrdersScreen(onBack = close)
            "cert" -> CertScreen(user = current.payload ?: user, onBack = close)
            "profile" -> ProfileScreen(user = current.payload ?: user, onBack = close, onAction = openAction)
            "teacher" -> {
                val p = current.payload ?: JSONObject()
                TeacherDetailScreen(teacherId = p.str("teacherId", p.str("id")), fallback = p, onBack = close)
            }
            "rateTest" -> current.payload?.let { RateTestScreen(university = it, onBack = close) }
            "identity" -> IdentityScreen(
                onBack = close,
                onDone = {
                    stack = emptyList()
                    bootKey++
                }
            )
            else -> {
                val title = extraTitles[current.kind] ?: "闪留学"
                ExtraListScreen(title = title, kind = current.kind, onBack = close, onAction = openAction)
            }
        }
        return
    }

    val identity = user.str("identity", "STUDENT")
    val isTeacher = identity == "EDUCATOR" || identity == "TEACHER"
    val tabs = if (isTeacher) listOf(
        SlxTab("圈子", R.drawable.tab_circle),
        SlxTab("AI小闪", R.drawable.tab_ai),
        SlxTab("我的学生", R.drawable.ico_teacher),
        SlxTab("我的", R.drawable.tab_me, R.drawable.tab_me_on)
    ) else listOf(
        SlxTab("首页", R.drawable.tab_home, R.drawable.tab_home_on),
        SlxTab("AI小闪", R.drawable.tab_ai),
        SlxTab("圈子", R.drawable.tab_circle),
        SlxTab("翻译", R.drawable.tab_translate),
        SlxTab("我的", R.drawable.tab_me, R.drawable.tab_me_on)
    )
    val safeTab = tab.coerceIn(0, tabs.lastIndex)

    Column(modifier = Modifier.fillMaxSize().background(SlxColors.BgPage)) {
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            if (isTeacher) {
                when (safeTab) {
                    0 -> CommunityScreen(onAction = openAction, onPublish = { stack = stack + SlxRoute("publish") })
                    1 -> AiScreen(onAction = openAction)
                    2 -> TeacherStudentsScreen(onAction = openAction)
                    else -> MeScreen(onAction = openAction)
                }
            } else {
                when (safeTab) {
                    0 -> HomeScreen(user = user, onAction = openAction)
                    1 -> AiScreen(onAction = openAction)
                    2 -> CommunityScreen(onAction = openAction, onPublish = { stack = stack + SlxRoute("publish") })
                    3 -> TranslateScreen()
                    else -> MeScreen(onAction = openAction)
                }
            }
        }
        // H5 风格底部 Tab：白底，选中黑色加粗 + 高亮图标
        Column(modifier = Modifier.fillMaxWidth().background(Color.White)) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(SlxColors.BorderSoft))
            Row(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().height(58.dp).padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { idx, t ->
                    val selected = safeTab == idx
                    val iconRes = if (selected && t.iconOn != null) t.iconOn else t.icon
                    Column(
                        modifier = Modifier.weight(1f).fillMaxSize().clickable { tab = idx }.padding(top = 6.dp, bottom = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(iconRes),
                            contentDescription = t.label,
                            modifier = Modifier.height(27.dp),
                            contentScale = ContentScale.Fit,
                            alpha = if (selected || t.iconOn != null) 1f else 0.62f
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            t.label,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (selected) SlxColors.BrandBlack else Color(0xFF8C8C8C)
                        )
                    }
                }
            }
        }
    }
}