package com.fixmate.app.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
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

private val Streams = listOf(Brand, Color(0xFF0D9488), Danger, Gold, Violet)

@Composable
fun AdminContainer(onLogout: () -> Unit, onBusinessModel: () -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Scaffold(
        containerColor = Bg,
        bottomBar = {
            BottomBar(
                listOf(
                    "Overview" to Icons.Default.Insights,
                    "Revenue" to Icons.Default.Payments,
                    "Pros" to Icons.Default.Groups,
                    "Bookings" to Icons.AutoMirrored.Filled.ReceiptLong
                ), tab, { tab = it }
            )
        }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (tab) {
                0 -> OverviewTab(onLogout, onBusinessModel)
                1 -> RevenueTab()
                2 -> ProsTab()
                else -> BookingsTab()
            }
        }
    }
}

// ------------------------------------------------------------------ OVERVIEW

@Composable
private fun OverviewTab(onLogout: () -> Unit, onBusinessModel: () -> Unit) {
    val total = AppState.totalRevenue
    val gmv = AppState.gmv
    val bookingRevenue = AppState.commissionRevenue + AppState.feeRevenue + AppState.emergencyRevenue
    val take = if (gmv > 0) bookingRevenue * 100f / gmv else 0f
    val done = AppState.bookings.count { it.status == BookingStatus.Completed }
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Admin console", style = MaterialTheme.typography.headlineMedium)
                    Text("${AppState.BRAND}  |  Uttar Pradesh", color = Muted, fontSize = 13.sp)
                }
                IconButton(onLogout) { Icon(Icons.AutoMirrored.Filled.Logout, "Log out", tint = Muted) }
            }
        }
        item {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Brush.linearGradient(listOf(Ink, Color(0xFF312E81)))).padding(22.dp)) {
                Column {
                    Text("Platform revenue  |  last 7 days", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                    Text(total.inr(), color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Column {
                            Text("GMV", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                            Text(gmv.inr(), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Take rate", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                            Text("%.1f%%".format(take), color = Color(0xFFFDE68A), fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("MRR", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                            Text(AppState.mrr.inr(), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("Jobs completed", done.toString(), Modifier.weight(1f), Success, SuccessSoft, Icons.Default.TaskAlt)
                StatTile("Active pros", AppState.pros.count { it.verified && !it.suspended }.toString(), Modifier.weight(1f), Info, InfoSoft, Icons.Default.Engineering)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("Customers", "%,d".format(AppState.customersBase + AppState.registeredCustomers), Modifier.weight(1f), Brand, BrandSoft, Icons.Default.People)
                StatTile("Plus members", AppState.plusMembers.toString(), Modifier.weight(1f), Color(0xFFB45309), GoldSoft, Icons.Default.WorkspacePremium)
            }
        }
        item {
            AppCard {
                Column(Modifier.padding(18.dp)) {
                    Text("Daily take (commission + fees)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(16.dp))
                    BarChart(AppState.dailyRevenue(), AppState.dayLabels())
                }
            }
        }
        item {
            AppCard {
                Column(Modifier.padding(18.dp)) {
                    Text("Revenue streams", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(14.dp))
                    StackedShare(streams())
                }
            }
        }
        item {
            AppCard(onClick = onBusinessModel, color = BrandSoft, bordered = false) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconTile(Icons.Default.Lightbulb, Brand, Color.White, 46.dp, 24.dp, 14.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Business model", fontWeight = FontWeight.Bold, color = BrandDark)
                        Text("How we earn and why clients pay", color = Brand, fontSize = 12.sp)
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = Brand)
                }
            }
        }
    }
}

internal fun streams(): List<Triple<String, Int, Color>> = listOf(
    Triple("Commission on jobs", AppState.commissionRevenue, Streams[0]),
    Triple("Customer platform fee", AppState.feeRevenue, Streams[1]),
    Triple("Emergency dispatch", AppState.emergencyRevenue, Streams[2]),
    Triple("Subscriptions (Plus + Pro)", AppState.subscriptionRevenue, Streams[3]),
    Triple("Instant payout fees", AppState.payoutFees, Streams[4])
)

// ------------------------------------------------------------------ REVENUE

@Composable
private fun RevenueTab() {
    var bookingsPerMonth by remember { mutableFloatStateOf(3000f) }
    val done = AppState.bookings.filter { it.status == BookingStatus.Completed }
    val avgTicket = if (done.isEmpty()) 800 else done.sumOf { it.base - it.discount } / done.size
    val projected = (bookingsPerMonth * (avgTicket * AppState.commissionRate + Pricing.CUSTOMER_FEE)).roundToInt() + AppState.mrr
    val pct = (AppState.commissionRate * 100).roundToInt()

    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text("Revenue levers", style = MaterialTheme.typography.headlineMedium) }
        item {
            AppCard {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Commission rate", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        Pill("$pct%", Brand, BrandSoft)
                    }
                    Text("Charged to professionals on every completed job. Pro plan members pay 5 points less.", color = Muted, fontSize = 12.sp)
                    Slider(
                        value = AppState.commissionRate, onValueChange = { AppState.updateCommission((it * 100).roundToInt() / 100f) },
                        valueRange = 0.05f..0.30f, steps = 24,
                        colors = SliderDefaults.colors(thumbColor = Brand, activeTrackColor = Brand, inactiveTrackColor = BrandSoft)
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("5%", color = Subtle, fontSize = 11.sp); Text("30%", color = Subtle, fontSize = 11.sp)
                    }
                }
            }
        }
        item {
            AppCard {
                Column(Modifier.padding(18.dp)) {
                    Text("Price list", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    BillRow("Customer platform fee", Pricing.CUSTOMER_FEE.inr() + " / booking")
                    BillRow("Emergency dispatch fee", Pricing.EMERGENCY_FEE.inr() + " / SOS")
                    BillRow("MistriGo Plus (customer)", Pricing.PLUS_PRICE.inr() + " / month")
                    BillRow("MistriGo Pro (professional)", Pricing.PRO_PRICE.inr() + " / month")
                    BillRow("Instant payout fee", "2% of amount")
                }
            }
        }
        item {
            AppCard {
                Column(Modifier.padding(18.dp)) {
                    Text("Monthly revenue simulator", style = MaterialTheme.typography.titleMedium)
                    Text("Move the slider to see what the business earns at scale.", color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.height(10.dp))
                    BillRow("Bookings per month", "%,d".format(bookingsPerMonth.roundToInt()))
                    Slider(
                        value = bookingsPerMonth, onValueChange = { bookingsPerMonth = it }, valueRange = 500f..20000f,
                        colors = SliderDefaults.colors(thumbColor = Success, activeTrackColor = Success, inactiveTrackColor = SuccessSoft)
                    )
                    BillRow("Average ticket size", avgTicket.inr())
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Line)
                    Text("Projected monthly revenue", color = Muted, fontSize = 12.sp)
                    Text(projected.inr(), fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Success)
                    Text("= bookings x (ticket x $pct% + ${Pricing.CUSTOMER_FEE.inr()} fee) + subscriptions", color = Subtle, fontSize = 11.sp)
                }
            }
        }
    }
}

// ------------------------------------------------------------------ PROS

@Composable
private fun ProsTab() {
    val pending = AppState.pros.filter { !it.verified }
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Professionals", style = MaterialTheme.typography.headlineMedium)
            Text("${AppState.pros.size} onboarded  |  ${pending.size} awaiting verification", color = Muted, fontSize = 13.sp)
        }
        items(AppState.pros.sortedBy { it.verified }, key = { it.id }) { p ->
            val c = Catalog.category(p.categoryId)
            AppCard {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(p.name, 46.dp, c.tint, c.soft)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.name, fontWeight = FontWeight.Bold)
                            Text("${c.name}  |  ${p.city}", color = Muted, fontSize = 12.sp)
                        }
                        when {
                            !p.verified -> Pill("Pending", Color(0xFFB45309), GoldSoft)
                            p.suspended -> Pill("Suspended", Danger, DangerSoft)
                            p.proPlan -> Pill("Pro plan", Brand, BrandSoft)
                            else -> Pill("Verified", Success, SuccessSoft)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (!p.verified) {
                        SoftButton("Approve & verify", { AppState.setVerified(p.id, true) }, Modifier.fillMaxWidth(), Ink, Color.White, 44.dp)
                    } else {
                        SoftButton(
                            if (p.suspended) "Reinstate" else "Suspend",
                            { AppState.setSuspended(p.id, !p.suspended) }, Modifier.fillMaxWidth(),
                            if (p.suspended) SuccessSoft else DangerSoft, if (p.suspended) Success else Danger, 44.dp
                        )
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ BOOKINGS

@Composable
private fun BookingsTab() {
    val all = AppState.bookings
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("All bookings", style = MaterialTheme.typography.headlineMedium)
            Text("${all.size} total  |  live across every portal", color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
        }
        items(all.take(40), key = { it.id }) { b ->
            val s = Catalog.service(b.serviceId)
            AppCard {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(s.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${b.customer}  >  ${AppState.pro(b.proId).name}", color = Muted, fontSize = 12.sp, maxLines = 1)
                        }
                        StatusPill(b.status)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Customer paid ${b.total.inr()}", fontSize = 12.sp, color = Muted)
                        Text(
                            if (b.status == BookingStatus.Completed) "We earned ${b.platformRevenue.inr()}" else "Pending",
                            fontSize = 12.sp, fontWeight = FontWeight.Bold,
                            color = if (b.status == BookingStatus.Completed) Success else Subtle
                        )
                    }
                }
            }
        }
    }
}
