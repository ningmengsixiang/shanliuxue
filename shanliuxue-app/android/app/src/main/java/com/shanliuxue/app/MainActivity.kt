package com.shanliuxue.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import com.shanliuxue.app.data.SlxSession
import com.shanliuxue.app.ui.CommunityScreen
import com.shanliuxue.app.ui.ExploreScreen
import com.shanliuxue.app.ui.HomeScreen
import com.shanliuxue.app.ui.LoginScreen
import com.shanliuxue.app.ui.MeScreen
import com.shanliuxue.app.ui.MessagesScreen
import com.shanliuxue.app.ui.PostDetailScreen
import com.shanliuxue.app.ui.SlxColors
import com.shanliuxue.app.ui.SlxTheme
import com.shanliuxue.app.ui.UniversityDetailScreen
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SlxSession.init(applicationContext)
        setContent { SlxTheme { AppRoot() } }
    }
}

@Composable
fun AppRoot() {
    val ctx = LocalContext.current
    var loggedIn by remember { mutableStateOf(SlxSession.isLoggedIn) }
    if (!loggedIn) {
        LoginScreen(onLoggedIn = { loggedIn = true })
    } else {
        MainScreen(onLogout = {
            SlxSession.logout(ctx)
            loggedIn = false
        })
    }
}

@Composable
fun MainScreen(onLogout: () -> Unit) {
    var tab by remember { mutableStateOf(0) }
    var detailUni by remember { mutableStateOf<JSONObject?>(null) }
    var detailPost by remember { mutableStateOf<Pair<String, String>?>(null) }

    BackHandler(enabled = detailUni != null || detailPost != null) {
        if (detailPost != null) detailPost = null else detailUni = null
    }

    val openUni: (JSONObject) -> Unit = { detailUni = it }
    val openPost: (String, String) -> Unit = { id, title -> detailPost = id to title }

    Box(modifier = Modifier.fillMaxSize()) {
        val uni = detailUni
        val post = detailPost
        if (uni != null) {
            UniversityDetailScreen(
                universityId = uni.optString("universityId"),
                fallbackName = uni.optString("nameZh"),
                onBack = { detailUni = null }
            )
        } else if (post != null) {
            PostDetailScreen(postId = post.first, fallbackTitle = post.second, onBack = { detailPost = null })
        } else {
            Scaffold(
                containerColor = SlxColors.BgPage,
                bottomBar = {
                    NavigationBar(containerColor = SlxColors.BgPrimary, contentColor = SlxColors.TextPrimary) {
                        val tabs = listOf("首" to "首页", "校" to "院校", "圈" to "圈子", "信" to "消息", "我" to "我的")
                        tabs.forEachIndexed { idx, (icon, label) ->
                            NavigationBarItem(
                                selected = tab == idx,
                                onClick = { tab = idx },
                                icon = { Text(icon, fontSize = 16.sp) },
                                label = { Text(label, fontSize = 11.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SlxColors.TextPrimary,
                                    selectedTextColor = SlxColors.TextPrimary,
                                    indicatorColor = SlxColors.BrandYellow,
                                    unselectedIconColor = SlxColors.TextTertiary,
                                    unselectedTextColor = SlxColors.TextTertiary
                                )
                            )
                        }
                    }
                }
            ) { inner ->
                Box(modifier = Modifier.fillMaxSize().padding(inner)) {
                    when (tab) {
                        0 -> HomeScreen(onOpenUniversity = openUni, onGoTab = { tab = it })
                        1 -> ExploreScreen(onOpenUniversity = openUni)
                        2 -> CommunityScreen(onOpenPost = openPost)
                        3 -> MessagesScreen()
                        else -> MeScreen(onLogout = onLogout)
                    }
                }
            }
        }
    }
}
