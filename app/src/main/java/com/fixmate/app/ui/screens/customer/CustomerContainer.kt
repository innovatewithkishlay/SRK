package com.fixmate.app.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import kotlinx.coroutines.launch

@Composable
fun CustomerContainer(
    onCategory: (String) -> Unit,
    onService: (Int) -> Unit,
    onSOS: () -> Unit,
    onPlus: () -> Unit,
    onLogout: () -> Unit
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    Scaffold(
        containerColor = Bg,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            BottomBar(
                listOf("Home" to Icons.Default.Home, "Bookings" to Icons.AutoMirrored.Filled.ReceiptLong, "Account" to Icons.Default.Person),
                tab, { tab = it }
            )
        }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (tab) {
                0 -> HomeTab(onCategory, onService, onSOS, onPlus)
                1 -> BookingsTab(onService)
                else -> AccountTab(onPlus, onLogout) { msg -> scope.launch { snackbar.showSnackbar(msg) } }
            }
        }
    }
}

// ------------------------------------------------------------------ HOME

@Composable
private fun HomeTab(onCategory: (String) -> Unit, onService: (Int) -> Unit, onSOS: () -> Unit, onPlus: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val results = if (query.isBlank()) emptyList() else Catalog.services.filter {
        it.name.contains(query, true) || Catalog.category(it.categoryId).name.contains(query, true)
    }

    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Service location", color = Muted, fontSize = 12.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, null, tint = Brand, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Gomti Nagar, ${AppState.city}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Icon(Icons.Default.KeyboardArrowDown, null, tint = Muted)
                        }
                    }
                    Box(
                        Modifier.size(44.dp).clip(CircleShape).background(Color.White).border(1.dp, Line, CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Default.NotificationsNone, null, Modifier.size(22.dp)) }
                }
                Spacer(Modifier.height(18.dp))
                Text("Namaste, ${AppState.userName.substringBefore(' ')}", style = MaterialTheme.typography.headlineMedium)
                Text("What needs fixing today?", color = Muted, fontSize = 16.sp)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    placeholder = { Text("Search plumber, AC service, cleaning...", color = Subtle) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = Muted) },
                    trailingIcon = if (query.isNotEmpty()) {
                        { IconButton({ query = "" }) { Icon(Icons.Default.Close, null) } }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Brand, unfocusedBorderColor = Line,
                        focusedContainerColor = Color.White, unfocusedContainerColor = Color.White
                    )
                )
            }
        }

        if (query.isNotBlank()) {
            if (results.isEmpty()) {
                item { EmptyState(Icons.Default.SearchOff, "No service found", "Try plumber, electrician, AC or cleaning.") }
            } else {
                items(results) { s -> ServiceRow(s, onService, Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) }
            }
            return@LazyColumn
        }

        item { PlusBanner(onPlus, Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) }

        item {
            SectionTitle("Services", Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Catalog.categories.chunked(4).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { c ->
                            Column(
                                Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).clickable { onCategory(c.id) }.padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                IconTile(c.icon, c.tint, c.soft, size = 62.dp, iconSize = 30.dp, radius = 20.dp)
                                Spacer(Modifier.height(8.dp))
                                Text(c.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(c.hindi, fontSize = 10.sp, color = Subtle, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        item { SosCard(onSOS, Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) }

        item {
            SectionTitle("Popular near you", Modifier.padding(horizontal = 20.dp, vertical = 4.dp))
            Spacer(Modifier.height(10.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(Catalog.services.sortedByDescending { it.reviews }.take(7)) { s -> PopularCard(s, onService) }
            }
        }

        item {
            Spacer(Modifier.height(24.dp))
            SectionTitle("Top rated professionals", Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(10.dp))
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AppState.pros.filter { it.verified && !it.suspended }.sortedByDescending { it.rating }.take(4).forEach { p -> ProCard(p) }
            }
        }

        item {
            Spacer(Modifier.height(24.dp))
            Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TrustItem(Icons.Default.VerifiedUser, "Verified pros", Modifier.weight(1f))
                TrustItem(Icons.Default.Shield, "30-day warranty", Modifier.weight(1f))
                TrustItem(Icons.Default.CurrencyRupee, "Upfront price", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TrustItem(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, modifier: Modifier) {
    AppCard(modifier) {
        Column(Modifier.padding(14.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = Brand)
            Spacer(Modifier.height(6.dp))
            Text(text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun PlusBanner(onPlus: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF312E81), Brand, Violet)))
            .clickable { onPlus() }.padding(20.dp)
    ) {
        Column {
            Pill(if (AppState.isPlus) "ACTIVE MEMBER" else "MISTRIGO PLUS", Ink, Color(0xFFFDE68A))
            Spacer(Modifier.height(12.dp))
            Text(
                if (AppState.isPlus) "You're saving on every booking" else "Zero fees + 5% off\non every booking",
                color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (AppState.isPlus) "Priority support and free convenience fee are on." else "Just ${Pricing.PLUS_PRICE.inr()}/month. Pays for itself in 2 bookings.",
                color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp
            )
            Spacer(Modifier.height(14.dp))
            Box(Modifier.clip(RoundedCornerShape(12.dp)).background(Color.White).padding(horizontal = 16.dp, vertical = 9.dp)) {
                Text(if (AppState.isPlus) "View benefits" else "Join now", color = BrandDark, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
        Icon(Icons.Default.WorkspacePremium, null, tint = Color.White.copy(alpha = 0.15f), modifier = Modifier.size(120.dp).align(Alignment.CenterEnd))
    }
}

@Composable
private fun SosCard(onSOS: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier, onClick = onSOS, color = DangerSoft, bordered = false) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            IconTile(Icons.Default.Bolt, Color.White, Danger, size = 52.dp, radius = 18.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Emergency? Pro in ~30 min", fontWeight = FontWeight.Bold, color = Color(0xFF9F1239), fontSize = 16.sp)
                Text("Burst pipe, power failure, lock-out. Priority dispatch.", color = Color(0xFFBE123C), fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Danger)
        }
    }
}

@Composable
private fun PopularCard(s: Service, onService: (Int) -> Unit) {
    val c = Catalog.category(s.categoryId)
    AppCard(Modifier.width(210.dp), onClick = { onService(s.id) }) {
        Box(Modifier.fillMaxWidth().height(104.dp).background(Brush.linearGradient(listOf(c.soft, Color.White))), contentAlignment = Alignment.Center) {
            Icon(c.icon, null, tint = c.tint, modifier = Modifier.size(50.dp))
        }
        Column(Modifier.padding(14.dp)) {
            Text(s.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            RatingChip(s.rating, s.reviews)
            Spacer(Modifier.height(8.dp))
            Text("Starts at ${s.basePrice.inr()}", color = Brand, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
internal fun ServiceRow(s: Service, onService: (Int) -> Unit, modifier: Modifier = Modifier) {
    val c = Catalog.category(s.categoryId)
    AppCard(modifier, onClick = { onService(s.id) }) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            IconTile(c.icon, c.tint, c.soft, size = 58.dp, radius = 18.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(s.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(2.dp))
                Text(s.duration + "  |  " + c.name, color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                RatingChip(s.rating, s.reviews)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("from", color = Subtle, fontSize = 11.sp)
                Text(s.basePrice.inr(), fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        }
    }
}

@Composable
private fun ProCard(p: Pro) {
    val c = Catalog.category(p.categoryId)
    AppCard {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(p.name, 50.dp, c.tint, c.soft)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(p.name, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(5.dp))
                    if (p.verified) VerifiedBadge()
                }
                Text("${c.name}  |  ${p.years} yrs  |  ${p.city}", color = Muted, fontSize = 12.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                RatingChip(p.rating)
                Text("${p.jobs} jobs", color = Subtle, fontSize = 11.sp)
            }
        }
    }
}

// ------------------------------------------------------------------ BOOKINGS

@Composable
private fun BookingsTab(onService: (Int) -> Unit) {
    var seg by rememberSaveable { mutableIntStateOf(0) }
    var rateId by remember { mutableStateOf<Int?>(null) }
    val mine = AppState.bookings.filter { it.customer == AppState.userName }
    val upcoming = mine.filter { it.status in listOf(BookingStatus.Requested, BookingStatus.Accepted, BookingStatus.InProgress) }
    val past = mine.filter { it !in upcoming }
    val list = if (seg == 0) upcoming else past

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Text("My bookings", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(start = 20.dp, top = 16.dp, end = 20.dp))
        Spacer(Modifier.height(14.dp))
        SegmentedTabs(listOf("Upcoming (${upcoming.size})", "History (${past.size})"), seg, { seg = it }, Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(12.dp))
        if (list.isEmpty()) {
            EmptyState(Icons.AutoMirrored.Filled.ReceiptLong, "Nothing here yet", "Book a service from Home and it will show up here with live status.")
        } else {
            LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(list, key = { it.id }) { b ->
                    BookingCard(b, onRate = { rateId = b.id }, onRebook = { onService(b.serviceId) })
                }
            }
        }
    }
    rateId?.let { id ->
        var stars by remember { mutableIntStateOf(5) }
        AlertDialog(
            onDismissRequest = { rateId = null },
            containerColor = Color.White,
            title = { Text("Rate your experience") },
            text = { Column { Text("How was the service?", color = Muted); Spacer(Modifier.height(12.dp)); StarRow(stars, { stars = it }, 36.dp) } },
            confirmButton = { TextButton({ AppState.rate(id, stars); rateId = null }) { Text("Submit", fontWeight = FontWeight.Bold) } },
            dismissButton = { TextButton({ rateId = null }) { Text("Later", color = Muted) } }
        )
    }
}

@Composable
private fun BookingCard(b: Booking, onRate: () -> Unit, onRebook: () -> Unit) {
    val s = Catalog.service(b.serviceId)
    val c = Catalog.category(s.categoryId)
    val p = AppState.pro(b.proId)
    AppCard {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(c.icon, c.tint, c.soft, size = 48.dp, iconSize = 24.dp, radius = 16.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(s.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("with ${p.name}", color = Muted, fontSize = 12.sp)
                }
                StatusPill(b.status)
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = Line)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, null, tint = Muted, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("${b.dateLabel}, ${b.timeLabel}", fontSize = 13.sp, modifier = Modifier.weight(1f))
                Text(b.total.inr(), fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, tint = Muted, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(b.address, fontSize = 13.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (b.emergency) {
                Spacer(Modifier.height(8.dp))
                Pill("EMERGENCY PRIORITY", Danger, DangerSoft)
            }
            when (b.status) {
                BookingStatus.Requested, BookingStatus.Accepted -> {
                    Spacer(Modifier.height(12.dp))
                    SoftButton("Cancel booking", { AppState.setStatus(b.id, BookingStatus.Cancelled) }, Modifier.fillMaxWidth(), DangerSoft, Danger)
                }
                BookingStatus.Completed -> {
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (b.rating == 0) SoftButton("Rate service", onRate, Modifier.weight(1f))
                        else Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) { StarRow(b.rating, size = 18.dp) }
                        SoftButton("Book again", onRebook, Modifier.weight(1f), Ink, Color.White)
                    }
                }
                else -> {}
            }
        }
    }
}

// ------------------------------------------------------------------ ACCOUNT

@Composable
private fun AccountTab(onPlus: () -> Unit, onLogout: () -> Unit, toast: (String) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("Account", style = MaterialTheme.typography.headlineMedium)
        }
        item {
            AppCard {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Avatar(AppState.userName, 60.dp)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(AppState.userName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("${AppState.city}, Uttar Pradesh", color = Muted, fontSize = 13.sp)
                    }
                    if (AppState.isPlus) Pill("PLUS", Ink, Color(0xFFFDE68A))
                }
            }
        }
        item {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Ink, Color(0xFF334155)))).padding(20.dp)
            ) {
                Column {
                    Text("MistriGo Wallet", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(AppState.wallet.inr(), color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(14.dp))
                    SoftButton("+ Add " + 500.inr(), { AppState.addMoney(500); toast("500 added to your wallet") }, container = Color.White, content = Ink)
                }
            }
        }
        item {
            AppCard(onClick = onPlus) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconTile(Icons.Default.WorkspacePremium, Color(0xFFB45309), GoldSoft, 44.dp, 22.dp, 14.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("MistriGo Plus", fontWeight = FontWeight.Bold)
                        Text(if (AppState.isPlus) "Active - zero fees on bookings" else "Join for ${Pricing.PLUS_PRICE.inr()}/month", color = Muted, fontSize = 12.sp)
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = Subtle)
                }
            }
        }
        item {
            AppCard {
                Column {
                    MenuRow(Icons.Default.CardGiftcard, "Refer & earn " + 100.inr()) { toast("Share code MISTRI100 with friends") }
                    HorizontalDivider(color = Line)
                    MenuRow(Icons.Default.HomeWork, "Saved addresses") { toast("Gomti Nagar, ${AppState.city} is your default address") }
                    HorizontalDivider(color = Line)
                    MenuRow(Icons.AutoMirrored.Filled.Logout, "Log out", tint = Danger, onClick = onLogout)
                }
            }
        }
    }
}

@Composable
private fun MenuRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, tint: Color = Ink, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onClick() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = tint)
        Spacer(Modifier.width(14.dp))
        Text(text, Modifier.weight(1f), color = tint, fontWeight = FontWeight.Medium)
        Icon(Icons.Default.ChevronRight, null, tint = Subtle)
    }
}
