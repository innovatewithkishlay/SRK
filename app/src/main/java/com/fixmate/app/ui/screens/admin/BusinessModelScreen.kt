package com.fixmate.app.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fixmate.app.data.*
import com.fixmate.app.ui.components.*
import com.fixmate.app.ui.theme.*
import kotlin.math.roundToInt

/** A presentable summary of how the business earns money and why each side pays. */
@Composable
fun BusinessModelScreen(onBack: () -> Unit) {
    val sample = Pricing.quote(499, 0, false, false, AppState.commissionRate)
    val ourShare = sample.commission + sample.customerFee
    val pct = (AppState.commissionRate * 100).roundToInt()

    Scaffold(containerColor = Bg, topBar = { BackTopBar("Business model", onBack) }) { pad ->
        LazyColumn(Modifier.padding(pad), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Brush.linearGradient(listOf(Brand, Violet))).padding(22.dp)) {
                    Column {
                        Text(AppState.BRAND, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                        Text(AppState.TAGLINE, color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp)
                        Spacer(Modifier.height(10.dp))
                        Text("An organised home-services marketplace for Tier-2 and Tier-3 cities of Uttar Pradesh.", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    }
                }
            }
            item {
                Block(Icons.Default.ReportProblem, "The problem", Danger, DangerSoft,
                    listOf(
                        "Finding a good plumber or electrician in Lucknow, Kanpur or Varanasi still means asking neighbours or waiting at a chowk.",
                        "No fixed price, no warranty, no way to complain, and no accountability if the work goes wrong.",
                        "Skilled mistris have no steady work flow, no digital identity and wait days for payment."
                    ))
            }
            item {
                Block(Icons.Default.Lightbulb, "Our solution", Brand, BrandSoft,
                    listOf(
                        "One app: verified professionals, upfront prices, UPI or cash, and a 30-day warranty.",
                        "Three portals: Customer to book, Professional to earn, Admin to run the marketplace.",
                        "Emergency SOS dispatch for burst pipes, power cuts and lock-outs."
                    ))
            }
            item {
                Text("Who pays, and why", style = MaterialTheme.typography.titleLarge)
            }
            item {
                PayerCard(
                    Icons.Default.Home, "Customers", "Service price + ${Pricing.CUSTOMER_FEE.inr()} platform fee", Brand,
                    "Trusted professionals, no bargaining, warranty and a complaint route. They pay for peace of mind and saved time. Plus members pay ${Pricing.PLUS_PRICE.inr()}/month for zero fees."
                )
            }
            item {
                PayerCard(
                    Icons.Default.Engineering, "Professionals", "$pct% commission only on completed jobs", Color(0xFF0D9488),
                    "Free customers every day, instant digital payouts, ratings that build a reputation. No job, no fee. Pro plan (${Pricing.PRO_PRICE.inr()}/month) cuts commission and ranks them first."
                )
            }
            item {
                PayerCard(
                    Icons.Default.Bolt, "Emergency customers", "${Pricing.EMERGENCY_FEE.inr()} priority dispatch fee", Danger,
                    "When water is flooding the kitchen, speed matters more than price. They happily pay for a pro in about 30 minutes."
                )
            }
            item {
                AppCard {
                    Column(Modifier.padding(18.dp)) {
                        Text("Revenue streams (live from the app)", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(12.dp))
                        StackedShare(streams())
                    }
                }
            }
            item {
                AppCard {
                    Column(Modifier.padding(18.dp)) {
                        Text("Unit economics: one ${499.inr()} booking", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(10.dp))
                        BillRow("Customer pays (incl. GST)", sample.total.inr())
                        BillRow("Professional receives", sample.payout.inr(), valueColor = Color(0xFF0D9488))
                        BillRow("Commission ($pct%)", sample.commission.inr())
                        BillRow("Platform fee", sample.customerFee.inr())
                        HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Line)
                        BillRow("MistriGo earns", ourShare.inr(), bold = true, valueColor = Success)
                        Text("About ${(ourShare * 100f / 499).roundToInt()}% of the job value, with no inventory and no technicians on payroll.", color = Muted, fontSize = 12.sp)
                    }
                }
            }
            item {
                Block(Icons.Default.Public, "Go-to-market", Info, InfoSoft,
                    listOf(
                        "Phase 1: Lucknow. Onboard 200 verified pros across 8 trades.",
                        "Phase 2: Kanpur, Varanasi, Prayagraj, Gorakhpur, Agra, Meerut, Noida.",
                        "Growth: local-language support, pro referral bonus, society and RWA tie-ups, WhatsApp booking."
                    ))
            }
            item {
                Block(Icons.Default.TrendingUp, "Why it scales", Success, SuccessSoft,
                    listOf(
                        "Asset-light: we only take a share of the money that already flows to mistris.",
                        "Repeat usage: AC service, cleaning and pest control recur every season.",
                        "Network effect: more pros means faster service, which brings more customers."
                    ))
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun Block(icon: ImageVector, title: String, tint: Color, soft: Color, points: List<String>) {
    AppCard {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(icon, tint, soft, 40.dp, 22.dp, 13.dp)
                Spacer(Modifier.width(12.dp))
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(12.dp))
            points.forEach {
                Row(Modifier.padding(bottom = 8.dp)) {
                    Box(Modifier.padding(top = 7.dp).size(6.dp).clip(RoundedCornerShape(50)).background(tint))
                    Spacer(Modifier.width(12.dp))
                    Text(it, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
                }
            }
        }
    }
}

@Composable
private fun PayerCard(icon: ImageVector, who: String, price: String, tint: Color, why: String) {
    AppCard {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(icon, Color.White, tint, 44.dp, 24.dp, 14.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(who, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(price, color = tint, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Why they pay", fontSize = 11.sp, color = Subtle, fontWeight = FontWeight.SemiBold)
            Text(why, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}
