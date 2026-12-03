package com.fixmate.app.ui.screens.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fixmate.app.data.*
import com.fixmate.app.ui.components.*
import com.fixmate.app.ui.theme.*
import kotlin.math.roundToInt

private val Teal = Color(0xFF0D9488)

@Composable
fun ProviderContainer(onLogout: () -> Unit, onNotify: (String, String) -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Scaffold(
        containerColor = Bg,
        bottomBar = {
            BottomBar(
                listOf("Jobs" to Icons.Default.Work, "Earnings" to Icons.Default.AccountBalanceWallet, "Profile" to Icons.Default.Person),
                tab, { tab = it }
            )
        }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (tab) {
                0 -> JobsTab(onNotify)
                1 -> EarningsTab(onNotify)
                else -> ProProfileTab(onLogout)
            }
        }
    }
}

// ------------------------------------------------------------------ JOBS

@Composable
private fun JobsTab(onNotify: (String, String) -> Unit) {
    val pid = AppState.providerId
    val pro = AppState.pro(pid)
    val cat = Catalog.category(pro.categoryId)
    var seg by rememberSaveable { mutableIntStateOf(0) }
    val mine = AppState.bookings.filter { it.proId == pid }
    val requests = mine.filter { it.status == BookingStatus.Requested }
    val active = mine.filter { it.status == BookingStatus.Accepted || it.status == BookingStatus.InProgress }
    val done = mine.filter { it.status == BookingStatus.Completed }
    val todayEarn = done.filter { it.dayOffset == 0 }.sumOf { it.payout }
    val list = when (seg) { 0 -> requests; 1 -> active; else -> done.take(30) }

    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(pro.name, 52.dp, Teal, Color(0xFFCCFBF1))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Namaste, ${pro.name.substringBefore(' ')}", style = MaterialTheme.typography.titleLarge)
                    Text("${cat.name} professional  |  ${pro.city}", color = Muted, fontSize = 13.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Switch(
                        checked = pro.online, onCheckedChange = { AppState.setOnline(pid, it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = Success, checkedThumbColor = Color.White)
                    )
                    Text(if (pro.online) "Online" else "Offline", fontSize = 11.sp, color = if (pro.online) Success else Muted, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("Earned today", todayEarn.inr(), Modifier.weight(1f), Teal, Color(0xFFCCFBF1), Icons.Default.CurrencyRupee)
                StatTile("New requests", requests.size.toString(), Modifier.weight(1f), Gold, GoldSoft, Icons.Default.NotificationsActive)
                StatTile("Rating", "%.1f".format(pro.rating), Modifier.weight(1f), Brand, BrandSoft, Icons.Default.Star)
            }
        }
        item {
            SegmentedTabs(listOf("Requests (${requests.size})", "Active (${active.size})", "Done (${done.size})"), seg, { seg = it })
        }
        if (!pro.verified) {
            item {
                AppCard(color = GoldSoft, bordered = false) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.HourglassTop, null, tint = Color(0xFFB45309))
                        Spacer(Modifier.width(12.dp))
                        Text("Your profile is under review. Customers can book you once the admin verifies your account.", color = Color(0xFF92400E), fontSize = 13.sp)
                    }
                }
            }
        } else if (pro.suspended) {
            item {
                AppCard(color = DangerSoft, bordered = false) {
                    Text("Your account is suspended. Please contact MistriGo support.", Modifier.padding(14.dp), color = Danger, fontSize = 13.sp)
                }
            }
        }
        if (pro.verified && !pro.online && seg == 0) {
            item { AppCard(color = GoldSoft, bordered = false) { Text("You're offline. Go online to receive new job requests.", Modifier.padding(14.dp), color = Color(0xFF92400E), fontSize = 13.sp) } }
        }
        if (list.isEmpty()) {
            item {
                EmptyState(
                    Icons.Default.Work,
                    when (seg) { 0 -> "No new requests"; 1 -> "No active jobs"; else -> "No completed jobs" },
                    when (seg) { 0 -> "New customer bookings will appear here instantly."; 1 -> "Accept a request to start working."; else -> "Completed jobs and earnings show up here." }
                )
            }
        } else {
            items(list, key = { it.id }) { b -> JobCard(b, pro, onNotify) }
        }
    }
}

@Composable
private fun JobCard(b: Booking, pro: Pro, onNotify: (String, String) -> Unit) {
    val s = Catalog.service(b.serviceId)
    val c = Catalog.category(s.categoryId)
    val rate = AppState.commissionFor(pro)
    AppCard {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(c.icon, c.tint, c.soft, 46.dp, 24.dp, 14.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(s.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(b.customer, color = Muted, fontSize = 12.sp)
                }
                StatusPill(b.status)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, null, tint = Muted, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("${b.dateLabel}, ${b.timeLabel}", fontSize = 13.sp)
                if (b.emergency) { Spacer(Modifier.width(8.dp)); Pill("SOS", Danger, DangerSoft) }
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, tint = Muted, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(b.address, fontSize = 13.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Bg).padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("You earn", color = Muted, fontSize = 11.sp)
                    Text(b.payout.inr(), fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Teal)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("MistriGo commission", color = Muted, fontSize = 11.sp)
                    Text("- ${b.commission.inr()} (${(rate * 100).roundToInt()}%)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
            when (b.status) {
                BookingStatus.Requested -> {
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SoftButton("Decline", { AppState.setStatus(b.id, BookingStatus.Rejected) }, Modifier.weight(1f), DangerSoft, Danger, 48.dp)
                        SoftButton("Accept job", {
                            AppState.setStatus(b.id, BookingStatus.Accepted)
                            onNotify("Job accepted", "${s.name} for ${b.customer} is confirmed.")
                        }, Modifier.weight(1f), Ink, Color.White, 48.dp)
                    }
                }
                BookingStatus.Accepted -> {
                    Spacer(Modifier.height(12.dp))
                    SoftButton("Start job", { AppState.setStatus(b.id, BookingStatus.InProgress) }, Modifier.fillMaxWidth(), Ink, Color.White, 48.dp)
                }
                BookingStatus.InProgress -> {
                    Spacer(Modifier.height(12.dp))
                    SoftButton("Mark as completed", {
                        AppState.complete(b.id)
                        onNotify("Job completed", "${b.payout.inr()} added to your balance.")
                    }, Modifier.fillMaxWidth(), Success, Color.White, 48.dp)
                }
                else -> {}
            }
        }
    }
}

// ------------------------------------------------------------------ EARNINGS

@Composable
private fun EarningsTab(onNotify: (String, String) -> Unit) {
    val pid = AppState.providerId
    val pro = AppState.pro(pid)
    val balance = AppState.balanceOf(pid)
    val done = AppState.bookings.filter { it.proId == pid && it.status == BookingStatus.Completed }
    val gross = done.sumOf { it.base - it.discount }
    val commission = done.sumOf { it.commission }
    var showPayout by remember { mutableStateOf(false) }
    val rate = AppState.commissionFor(pro)

    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text("Earnings", style = MaterialTheme.typography.headlineMedium) }
        item {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Brush.linearGradient(listOf(Color(0xFF0F766E), Color(0xFF0EA5E9)))).padding(22.dp)) {
                Column {
                    Text("Available balance", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    Text(balance.inr(), color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(14.dp))
                    SoftButton("Withdraw", { showPayout = true }, container = Color.White, content = Color(0xFF0F766E))
                }
            }
        }
        item {
            AppCard {
                Column(Modifier.padding(18.dp)) {
                    Text("Last 7 days", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(16.dp))
                    BarChart(AppState.dailyEarnings(pid), AppState.dayLabels(), color = Teal)
                }
            }
        }
        item {
            AppCard {
                Column(Modifier.padding(18.dp)) {
                    Text("Where your money goes", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    BillRow("Total job value", gross.inr())
                    BillRow("MistriGo commission (${(rate * 100).roundToInt()}%)", "- " + commission.inr())
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Line)
                    BillRow("Your take-home", (gross - commission).inr(), bold = true, valueColor = Teal)
                }
            }
        }
        item {
            AppCard(color = if (pro.proPlan) SuccessSoft else GoldSoft, bordered = false) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WorkspacePremium, null, tint = Color(0xFFB45309))
                        Spacer(Modifier.width(10.dp))
                        Text("MistriGo Pro  |  ${Pricing.PRO_PRICE.inr()}/month", fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Commission drops by 5 points and you're shown first to customers. Earn more on every job, pay less to us.",
                        fontSize = 13.sp, color = Color(0xFF78350F)
                    )
                    Spacer(Modifier.height(12.dp))
                    SoftButton(
                        if (pro.proPlan) "Subscribed - tap to cancel" else "Upgrade to Pro",
                        { AppState.setProPlan(pid, !pro.proPlan) },
                        Modifier.fillMaxWidth(),
                        if (pro.proPlan) Color.White else Ink, if (pro.proPlan) Ink else Color.White
                    )
                }
            }
        }
    }

    if (showPayout) {
        var instant by remember { mutableStateOf(false) }
        val fee = if (instant) (balance * Pricing.INSTANT_PAYOUT_FEE).roundToInt() else 0
        AlertDialog(
            onDismissRequest = { showPayout = false },
            containerColor = Color.White,
            title = { Text("Withdraw ${balance.inr()}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PayoutOption("Standard", "Free  |  arrives in 2 working days", !instant) { instant = false }
                    PayoutOption("Instant", "2% fee  |  arrives in minutes", instant) { instant = true }
                    Text("You receive ${(balance - fee).inr()}", fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                TextButton(enabled = balance > 0, onClick = {
                    AppState.withdraw(pid, balance, instant)
                    onNotify("Payout requested", "${(balance - fee).inr()} is on its way to your bank.")
                    showPayout = false
                }) { Text("Confirm", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton({ showPayout = false }) { Text("Cancel", color = Muted) } }
        )
    }
}

@Composable
private fun PayoutOption(title: String, sub: String, selected: Boolean, onClick: () -> Unit) {
    AppCard(onClick = onClick, color = if (selected) BrandSoft else Color.White) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected, onClick)
            Column { Text(title, fontWeight = FontWeight.Bold); Text(sub, color = Muted, fontSize = 12.sp) }
        }
    }
}

// ------------------------------------------------------------------ PROFILE

@Composable
private fun ProProfileTab(onLogout: () -> Unit) {
    val pro = AppState.pro(AppState.providerId)
    val cat = Catalog.category(pro.categoryId)
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Profile", style = MaterialTheme.typography.headlineMedium) }
        item {
            AppCard {
                Column(Modifier.padding(20.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Avatar(pro.name, 76.dp, Teal, Color(0xFFCCFBF1))
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(pro.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Spacer(Modifier.width(6.dp))
                        if (pro.verified) VerifiedBadge()
                    }
                    Text("${cat.name}  |  ${pro.city}, Uttar Pradesh", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        MiniStat("%.1f".format(pro.rating), "Rating")
                        MiniStat(pro.jobs.toString(), "Jobs")
                        MiniStat("${pro.years} yrs", "Experience")
                    }
                }
            }
        }
        item {
            AppCard {
                Column {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WorkspacePremium, null, tint = if (pro.proPlan) Gold else Subtle)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Plan", fontWeight = FontWeight.Bold)
                            Text(if (pro.proPlan) "MistriGo Pro (priority listing)" else "Free plan (pay per job)", color = Muted, fontSize = 12.sp)
                        }
                    }
                    HorizontalDivider(color = Line)
                    Row(Modifier.fillMaxWidth().clickable { onLogout() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Danger)
                        Spacer(Modifier.width(14.dp))
                        Text("Log out", color = Danger, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        Text(label, color = Muted, fontSize = 12.sp)
    }
}
