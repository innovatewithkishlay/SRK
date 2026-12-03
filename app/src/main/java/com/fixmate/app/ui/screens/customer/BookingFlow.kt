package com.fixmate.app.ui.screens.customer

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fixmate.app.data.*
import com.fixmate.app.ui.components.*
import com.fixmate.app.ui.theme.*

// ------------------------------------------------------------------ CATEGORY

@Composable
fun CategoryScreen(categoryId: String, onBack: () -> Unit, onService: (Int) -> Unit) {
    val c = Catalog.category(categoryId)
    val list = Catalog.services.filter { it.categoryId == categoryId }
    val proCount = AppState.pros.count { it.categoryId == categoryId && it.verified && !it.suspended }
    Scaffold(containerColor = Bg, topBar = { BackTopBar(c.name, onBack) }) { pad ->
        LazyColumn(Modifier.padding(pad), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(c.soft, Color.White)))
                        .border(1.dp, Line, RoundedCornerShape(24.dp)).padding(20.dp)
                ) {
                    Column {
                        Text(c.name, style = MaterialTheme.typography.headlineSmall)
                        Text("${list.size} services  |  $proCount verified pros in UP", color = Muted, fontSize = 13.sp)
                    }
                    Icon(c.icon, null, tint = c.tint.copy(alpha = 0.25f), modifier = Modifier.size(72.dp).align(Alignment.CenterEnd))
                }
            }
            items(list) { s -> ServiceRow(s, onService) }
        }
    }
}

// ------------------------------------------------------------------ SERVICE DETAIL

@Composable
fun ServiceDetailScreen(serviceId: Int, onBack: () -> Unit, onBook: () -> Unit) {
    val s = Catalog.service(serviceId)
    val c = Catalog.category(s.categoryId)
    val pro = AppState.bestProFor(s.categoryId)
    Scaffold(
        containerColor = Bg,
        topBar = { BackTopBar("Service details", onBack) },
        bottomBar = {
            Surface(color = Color.White, modifier = Modifier.border(1.dp, Line)) {
                Row(Modifier.navigationBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(0.8f)) {
                        Text("Starting at", color = Muted, fontSize = 12.sp)
                        Text(s.basePrice.inr(), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    PrimaryButton("Book now", onBook, Modifier.weight(1.2f))
                }
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Box(
                Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(c.tint, c.tint.copy(alpha = 0.65f)))),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(108.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                    Icon(c.icon, null, tint = Color.White, modifier = Modifier.size(58.dp))
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(s.name, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RatingChip(s.rating, s.reviews)
                Pill(s.duration, Info, InfoSoft)
                Pill(c.name, c.tint, c.soft)
            }
            Spacer(Modifier.height(14.dp))
            Text(s.description, color = Muted, lineHeight = 22.sp)

            Spacer(Modifier.height(24.dp))
            Text("What's included", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            AppCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    s.inclusions.forEach {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, null, tint = Success, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(it, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("Your professional", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            AppCard {
                if (pro == null) {
                    Text("All professionals are busy right now. Try again shortly.", Modifier.padding(16.dp), color = Muted)
                } else {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Avatar(pro.name, 54.dp, c.tint, c.soft)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(pro.name, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(5.dp))
                                VerifiedBadge()
                            }
                            Text("${pro.years} yrs experience  |  ${pro.jobs} jobs", color = Muted, fontSize = 12.sp)
                            if (pro.proPlan) { Spacer(Modifier.height(4.dp)); Pill("PRIORITY PRO", Color(0xFFB45309), GoldSoft) }
                        }
                        RatingChip(pro.rating)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            AppCard(color = SuccessSoft, bordered = false) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shield, null, tint = Success)
                    Spacer(Modifier.width(12.dp))
                    Text("Pay only after the job. 30-day service warranty on every booking.", color = Color(0xFF166534), fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ------------------------------------------------------------------ CHECKOUT

@Composable
fun CheckoutScreen(serviceId: Int, emergency: Boolean, onBack: () -> Unit, onPlus: () -> Unit, onBooked: (Int) -> Unit) {
    val s = Catalog.service(serviceId)
    val c = Catalog.category(s.categoryId)
    val pro = AppState.bestProFor(s.categoryId)
    var day by remember { mutableIntStateOf(if (emergency) 0 else 1) }
    val slots = listOf("9:00 AM", "11:00 AM", "1:00 PM", "3:00 PM", "5:00 PM", "7:00 PM")
    var slot by remember { mutableStateOf(slots[1]) }
    var address by remember { mutableStateOf("Gomti Nagar, ${AppState.city}") }
    var coupon by remember { mutableStateOf("") }
    var couponPct by remember { mutableIntStateOf(0) }
    var couponMsg by remember { mutableStateOf<String?>(null) }
    val methods = listOf("UPI", "Card", "Wallet", "Cash")
    var method by remember { mutableStateOf("UPI") }

    val rate = pro?.let { AppState.commissionFor(it) } ?: AppState.commissionRate
    val q = Pricing.quote(s.basePrice, couponPct, AppState.isPlus, emergency, rate)
    val walletShort = method == "Wallet" && AppState.wallet < q.total
    var submitted by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Bg,
        topBar = { BackTopBar(if (emergency) "Emergency booking" else "Checkout", onBack) },
        bottomBar = {
            Surface(color = Color.White, modifier = Modifier.border(1.dp, Line)) {
                Column(Modifier.navigationBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp)) {
                    if (walletShort) Text("Wallet balance is ${AppState.wallet.inr()}. Add money or choose another method.", color = Danger, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                    PrimaryButton(
                        text = if (method == "Cash") "Confirm booking  |  Pay ${q.total.inr()} in cash" else "Pay ${q.total.inr()} & confirm",
                        enabled = !walletShort && address.isNotBlank() && !submitted,
                        container = if (emergency) Danger else Ink,
                        onClick = {
                            submitted = true
                            val b = AppState.createBooking(s, if (emergency) 0 else day, slot, address, couponPct, emergency, method)
                            onBooked(b.id)
                        }
                    )
                }
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).imePadding(), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            AppCard {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconTile(c.icon, c.tint, c.soft)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(s.name, fontWeight = FontWeight.Bold)
                        Text(pro?.let { "Assigned: ${it.name}  |  ${"%.1f".format(it.rating)} star" } ?: "Auto-assigning a pro", color = Muted, fontSize = 12.sp)
                    }
                    Text(s.basePrice.inr(), fontWeight = FontWeight.Bold)
                }
            }

            if (emergency) {
                AppCard(color = DangerSoft, bordered = false) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bolt, null, tint = Danger)
                        Spacer(Modifier.width(12.dp))
                        Text("Priority dispatch: a professional will reach you in about 30 minutes.", color = Color(0xFF9F1239), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            } else {
                Column {
                    Text("When should we come?", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items((0..5).toList()) { d -> SelectChip(AppState.dateLabel(d), day == d, { day = d }) }
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(slots) { t -> SelectChip(t, slot == t, { slot = t }) }
                    }
                }
            }

            Column {
                Text("Service address", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                AppTextField(address, { address = it }, "House no, area, city", leadingIcon = Icons.Default.LocationOn)
            }

            Column {
                Text("Promo code", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppTextField(coupon, { coupon = it.uppercase() }, "Try FIRST20", modifier = Modifier.weight(1f), leadingIcon = Icons.Default.LocalOffer)
                    SoftButton("Apply", {
                        val pct = Pricing.coupons[coupon.trim()]
                        if (pct != null) { couponPct = pct; couponMsg = "$pct% off applied" } else { couponPct = 0; couponMsg = "Invalid code" }
                    }, height = 56.dp)
                }
                couponMsg?.let { Text(it, color = if (couponPct > 0) Success else Danger, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp, start = 4.dp)) }
            }

            Column {
                Text("Payment method", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    methods.forEach { m -> SelectChip(m, method == m, { method = m }) }
                }
            }

            if (!AppState.isPlus) {
                AppCard(onClick = onPlus, color = BrandSoft, bordered = false) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WorkspacePremium, null, tint = Brand)
                        Spacer(Modifier.width(12.dp))
                        val save = Pricing.quote(s.basePrice, couponPct, true, emergency, rate)
                        Text("Join Plus and save ${(q.total - save.total).inr()} on this booking", Modifier.weight(1f), color = BrandDark, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Icon(Icons.Default.ChevronRight, null, tint = Brand)
                    }
                }
            }

            Column {
                Text("Bill details", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                AppCard {
                    Column(Modifier.padding(16.dp)) {
                        BillRow("Service charge", q.base.inr())
                        if (q.discount > 0) BillRow("Discount", "- " + q.discount.inr(), valueColor = Success)
                        BillRow("Platform fee", if (q.customerFee == 0) "FREE" else q.customerFee.inr(), valueColor = if (q.customerFee == 0) Success else Ink)
                        if (q.emergencyFee > 0) BillRow("Priority dispatch", q.emergencyFee.inr())
                        BillRow("GST on fees (18%)", q.gst.inr())
                        HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Line)
                        BillRow("Total payable", q.total.inr(), bold = true)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

// ------------------------------------------------------------------ SUCCESS

@Composable
fun BookingSuccessScreen(bookingId: Int, onHome: () -> Unit) {
    val b = AppState.bookings.firstOrNull { it.id == bookingId }
    var show by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (show) 1f else 0.2f, spring(dampingRatio = 0.45f), label = "check")
    LaunchedEffect(Unit) { show = true }
    Column(Modifier.fillMaxSize().background(Bg).statusBarsPadding().navigationBarsPadding().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(48.dp))
        Box(Modifier.scale(scale).size(112.dp).clip(CircleShape).background(SuccessSoft), contentAlignment = Alignment.Center) {
            Box(Modifier.size(80.dp).clip(CircleShape).background(Success), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(46.dp))
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("Booking placed!", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            if (b?.emergency == true) "A priority professional is on the way." else "We've sent your request to a verified professional. You'll be notified once they confirm.",
            color = Muted, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))
        if (b != null) {
            val s = Catalog.service(b.serviceId)
            AppCard {
                Column(Modifier.padding(18.dp)) {
                    BillRow("Booking ID", "#MG${b.id}")
                    BillRow("Service", s.name)
                    BillRow("Professional", AppState.pro(b.proId).name)
                    BillRow("When", "${b.dateLabel}, ${b.timeLabel}")
                    BillRow("Payment", b.payMethod)
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Line)
                    BillRow("Total", b.total.inr(), bold = true)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        PrimaryButton("Done", onHome)
    }
}
