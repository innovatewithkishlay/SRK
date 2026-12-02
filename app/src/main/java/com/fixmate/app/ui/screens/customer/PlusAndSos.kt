package com.fixmate.app.ui.screens.customer

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import com.fixmate.app.data.*
import com.fixmate.app.ui.components.*
import com.fixmate.app.ui.theme.*

@Composable
fun PlusScreen(onBack: () -> Unit, onJoined: () -> Unit) {
    val perks = listOf(
        Triple(Icons.Default.MoneyOff, "Zero platform fee", "Save ${Pricing.CUSTOMER_FEE.inr()} on every single booking"),
        Triple(Icons.Default.Percent, "${Pricing.PLUS_DISCOUNT_PCT}% off all services", "Applied automatically at checkout"),
        Triple(Icons.Default.SupportAgent, "Priority support", "Skip the queue, get help in minutes"),
        Triple(Icons.Default.Bolt, "Cheaper emergencies", "Pros prioritised when SOS is raised")
    )
    Scaffold(containerColor = Bg, topBar = { BackTopBar("MistriGo Plus", onBack) }) { pad ->
        Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF312E81), Brand, Violet))).padding(24.dp)
            ) {
                Column {
                    Pill("MEMBERSHIP", Ink, Color(0xFFFDE68A))
                    Spacer(Modifier.height(14.dp))
                    Text("Home care,\nwithout the extras.", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 34.sp)
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(Pricing.PLUS_PRICE.inr(), color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold)
                        Text(" / month", color = Color.White.copy(alpha = 0.75f), modifier = Modifier.padding(bottom = 8.dp))
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            perks.forEach { (icon, title, sub) ->
                AppCard(Modifier.padding(bottom = 10.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconTile(icon, Brand, BrandSoft, 44.dp, 22.dp, 14.dp)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(title, fontWeight = FontWeight.Bold)
                            Text(sub, color = Muted, fontSize = 12.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            AppCard(color = GoldSoft, bordered = false) {
                Text(
                    "Book just 2 services a month and Plus pays for itself. Typical savings: ${(Pricing.CUSTOMER_FEE * 2 + 40).inr()}+ per month.",
                    Modifier.padding(16.dp), color = Color(0xFF92400E), fontSize = 13.sp, fontWeight = FontWeight.Medium
                )
            }
            Spacer(Modifier.height(20.dp))
            if (AppState.isPlus) {
                PrimaryButton("You're a Plus member", {}, enabled = false, icon = Icons.Default.CheckCircle)
            } else {
                PrimaryButton("Join for ${Pricing.PLUS_PRICE.inr()} via UPI", { AppState.subscribePlus(); onJoined() })
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun SosScreen(onBack: () -> Unit, onDispatch: (Int) -> Unit) {
    data class Issue(val label: String, val icon: ImageVector, val serviceId: Int)
    val issues = listOf(
        Issue("Burst pipe / major leak", Icons.Default.WaterDrop, 1),
        Issue("Power failure / sparks", Icons.Default.FlashOn, 4),
        Issue("AC stopped in heatwave", Icons.Default.AcUnit, 14),
        Issue("Door lock jammed", Icons.Default.Lock, 11),
        Issue("Fridge stopped cooling", Icons.Default.Kitchen, 17)
    )
    var selected by remember { mutableIntStateOf(0) }
    val pulse = rememberInfiniteTransition(label = "pulse")
    val scale by pulse.animateFloat(1f, 1.35f, infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "s")
    val alpha by pulse.animateFloat(0.45f, 0.1f, infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "a")

    Scaffold(containerColor = Bg, topBar = { BackTopBar("Emergency SOS", onBack) }) { pad ->
        Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Box(Modifier.fillMaxWidth().padding(vertical = 18.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(150.dp).scale(scale).alpha(alpha).clip(CircleShape).background(Danger))
                Box(Modifier.size(104.dp).clip(CircleShape).background(Danger), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Bolt, null, tint = Color.White, modifier = Modifier.size(54.dp))
                }
            }
            Text("What's the emergency?", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text("We'll dispatch the nearest top-rated pro right away.", color = Muted, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Spacer(Modifier.height(22.dp))
            issues.forEachIndexed { i, it ->
                val sel = selected == i
                AppCard(Modifier.padding(bottom = 10.dp), onClick = { selected = i }, color = if (sel) DangerSoft else Color.White) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconTile(it.icon, if (sel) Danger else Muted, if (sel) Color.White else Bg, 42.dp, 22.dp, 14.dp)
                        Spacer(Modifier.width(14.dp))
                        Text(it.label, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                        RadioButton(sel, { selected = i }, colors = RadioButtonDefaults.colors(selectedColor = Danger))
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            AppCard(color = Color.White) {
                Column(Modifier.padding(16.dp)) {
                    BillRow("Priority dispatch fee", Pricing.EMERGENCY_FEE.inr())
                    BillRow("Expected arrival", "about 30 min")
                    BillRow("Service charge", "As per service, no surge pricing")
                }
            }
            Spacer(Modifier.height(18.dp))
            PrimaryButton("Dispatch a pro now", { onDispatch(issues[selected].serviceId) }, container = Danger, icon = Icons.Default.Bolt)
            Spacer(Modifier.height(24.dp))
        }
    }
}
