package com.fixmate.app.ui.screens.common

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fixmate.app.data.AppState
import com.fixmate.app.data.Role
import com.fixmate.app.ui.components.*
import com.fixmate.app.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

@Composable
fun BrandMark(size: androidx.compose.ui.unit.Dp = 84.dp) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(size * 0.3f))
            .background(Brush.linearGradient(listOf(Brand, Violet))),
        contentAlignment = Alignment.Center
    ) { Icon(Icons.Default.Handyman, null, tint = Color.White, modifier = Modifier.size(size * 0.5f)) }
}

@Composable
fun SplashScreen(resolveStart: suspend () -> String, onDone: (String) -> Unit) {
    var show by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(if (show) 1f else 0f, tween(700), label = "a")
    val scale by animateFloatAsState(if (show) 1f else 0.85f, spring(dampingRatio = 0.55f), label = "s")
    LaunchedEffect(Unit) {
        show = true
        delay(1700)
        val destination = resolveStart()
        withContext(Dispatchers.Main) { onDone(destination) }
    }
    Box(Modifier.fillMaxSize().background(Bg), contentAlignment = Alignment.Center) {
        Column(Modifier.alpha(alpha).scale(scale), horizontalAlignment = Alignment.CenterHorizontally) {
            BrandMark(96.dp)
            Spacer(Modifier.height(24.dp))
            Text(AppState.BRAND, style = MaterialTheme.typography.displaySmall, color = Ink)
            Spacer(Modifier.height(6.dp))
            Text(AppState.TAGLINE, color = Muted, fontSize = 16.sp)
        }
        Text(
            "Uttar Pradesh's home services marketplace",
            Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp).alpha(alpha),
            color = Subtle, fontSize = 12.sp
        )
    }
}

private data class OnboardPage(val icon: ImageVector, val title: String, val body: String, val a: Color, val b: Color)

@Composable
fun OnboardingScreen(onFinished: () -> Unit) {
    val pages = listOf(
        OnboardPage(Icons.Default.VerifiedUser, "Verified mistris,\nright at your door",
            "Plumbers, electricians, AC and appliance experts in Lucknow, Kanpur, Varanasi and more - background checked and rated by neighbours.", Brand, Violet),
        OnboardPage(Icons.Default.Payments, "Upfront prices,\npay your way",
            "No bargaining and no surprise bills. Pay by UPI, card, wallet or cash after the job is done.", Color(0xFF0D9488), Color(0xFF0EA5E9)),
        OnboardPage(Icons.Default.TrendingUp, "Skilled hands\nearn more here",
            "Professionals get steady jobs, fast payouts and a free growth dashboard. We only earn when you do.", Color(0xFFF59E0B), Color(0xFFEF4444))
    )
    val pager = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().background(Bg).statusBarsPadding().navigationBarsPadding().padding(24.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onFinished) { Text("Skip", color = Muted, fontWeight = FontWeight.SemiBold) }
        }
        HorizontalPager(pager, Modifier.weight(1f)) { i ->
            val p = pages[i]
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Box(
                    Modifier.size(240.dp).clip(RoundedCornerShape(56.dp))
                        .background(Brush.linearGradient(listOf(p.a, p.b))),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(150.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                        Icon(p.icon, null, tint = Color.White, modifier = Modifier.size(84.dp))
                    }
                }
                Spacer(Modifier.height(40.dp))
                Text(p.title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                Spacer(Modifier.height(14.dp))
                Text(p.body, color = Muted, textAlign = TextAlign.Center, fontSize = 15.sp, lineHeight = 22.sp, modifier = Modifier.padding(horizontal = 8.dp))
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 20.dp), horizontalArrangement = Arrangement.Center) {
            repeat(pages.size) { i ->
                val w by animateDpAsState(if (pager.currentPage == i) 28.dp else 8.dp, label = "dot")
                Box(Modifier.padding(3.dp).height(8.dp).width(w).clip(CircleShape).background(if (pager.currentPage == i) Brand else Line))
            }
        }
        val last = pager.currentPage == pages.lastIndex
        PrimaryButton(
            text = if (last) "Get started" else "Next",
            onClick = { if (last) onFinished() else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } }
        )
    }
}

@Composable
fun PortalSelectScreen(onSelect: (Role) -> Unit) {
    data class P(val role: Role, val icon: ImageVector, val title: String, val sub: String, val a: Color, val b: Color)
    val items = listOf(
        P(Role.Customer, Icons.Default.Home, "I need a service", "Book verified professionals for your home", Brand, Violet),
        P(Role.Provider, Icons.Default.Engineering, "I'm a professional", "Get jobs, track earnings, withdraw instantly", Color(0xFF0D9488), Color(0xFF0EA5E9)),
        P(Role.Admin, Icons.Default.Insights, "Admin console", "Revenue, commissions and operations", Color(0xFF1E293B), Color(0xFF475569))
    )
    Column(Modifier.fillMaxSize().background(Bg).statusBarsPadding().navigationBarsPadding().padding(24.dp)) {
        Spacer(Modifier.height(12.dp))
        BrandMark(52.dp)
        Spacer(Modifier.height(24.dp))
        Text("Welcome to\n${AppState.BRAND}", style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(8.dp))
        Text("Choose how you want to continue", color = Muted, fontSize = 16.sp)
        Spacer(Modifier.height(28.dp))
        items.forEach { p ->
            AppCard(onClick = { onSelect(p.role) }, modifier = Modifier.padding(bottom = 14.dp)) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(58.dp).clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(listOf(p.a, p.b))),
                        contentAlignment = Alignment.Center
                    ) { Icon(p.icon, null, tint = Color.White, modifier = Modifier.size(30.dp)) }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(2.dp))
                        Text(p.sub, color = Muted, fontSize = 13.sp)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Subtle)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Text("Made for Uttar Pradesh  |  v1.0", Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = Subtle, fontSize = 12.sp)
    }
}
