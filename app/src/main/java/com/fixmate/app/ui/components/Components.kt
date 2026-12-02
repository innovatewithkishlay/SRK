package com.fixmate.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fixmate.app.data.BookingStatus
import com.fixmate.app.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

fun Int.inr(): String = "₹" + NumberFormat.getIntegerInstance(Locale("en", "IN")).format(this)

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    color: Color = Color.White,
    bordered: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val border = if (bordered) BorderStroke(1.dp, Line) else null
    val colors = CardDefaults.cardColors(containerColor = color)
    val elevation = CardDefaults.cardElevation(0.dp)
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = shape, colors = colors, border = border, elevation = elevation, content = content)
    } else {
        Card(modifier = modifier.fillMaxWidth(), shape = shape, colors = colors, border = border, elevation = elevation, content = content)
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    container: Color = Ink,
    content: Color = Color.White,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = container, contentColor = content,
            disabledContainerColor = Line, disabledContentColor = Subtle
        )
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SoftButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = BrandSoft,
    content: Color = Brand,
    height: Dp = 46.dp
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(14.dp),
        elevation = null,
        contentPadding = PaddingValues(horizontal = 16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content)
    ) { Text(text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1) }
}

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    keyboardType: androidx.compose.ui.text.input.KeyboardType = androidx.compose.ui.text.input.KeyboardType.Text,
    password: Boolean = false,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        singleLine = singleLine,
        shape = RoundedCornerShape(16.dp),
        leadingIcon = leadingIcon?.let { { Icon(it, null, tint = Muted) } },
        visualTransformation = if (password) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Brand, unfocusedBorderColor = Line,
            focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
            focusedLabelColor = Brand, unfocusedLabelColor = Muted
        )
    )
}

@Composable
fun IconTile(icon: ImageVector, tint: Color, soft: Color, size: Dp = 52.dp, iconSize: Dp = 26.dp, radius: Dp = 16.dp) {
    Box(
        modifier = Modifier.size(size).clip(RoundedCornerShape(radius)).background(soft),
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = tint, modifier = Modifier.size(iconSize)) }
}

@Composable
fun Avatar(name: String, size: Dp = 44.dp, color: Color = Brand, soft: Color = BrandSoft) {
    Box(
        modifier = Modifier.size(size).clip(CircleShape).background(soft),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name.trim().take(1).uppercase(), color = color,
            fontWeight = FontWeight.Bold, fontSize = (size.value * 0.4f).sp
        )
    }
}

@Composable
fun Pill(text: String, color: Color, soft: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(50)).background(soft).padding(horizontal = 10.dp, vertical = 4.dp)
    ) { Text(text, color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1) }
}

@Composable
fun StatusPill(status: BookingStatus) {
    val (c, s) = when (status) {
        BookingStatus.Requested -> Gold to GoldSoft
        BookingStatus.Accepted -> Info to InfoSoft
        BookingStatus.InProgress -> Brand to BrandSoft
        BookingStatus.Completed -> Success to SuccessSoft
        BookingStatus.Cancelled, BookingStatus.Rejected -> Danger to DangerSoft
    }
    Pill(status.label, c, s)
}

@Composable
fun RatingChip(rating: Float, reviews: Int? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Star, null, tint = Gold, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(3.dp))
        Text(String.format("%.1f", rating), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        if (reviews != null) Text("  ($reviews)", color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun StarRow(rating: Int, onRate: ((Int) -> Unit)? = null, size: Dp = 22.dp) {
    Row {
        for (i in 1..5) {
            Icon(
                if (i <= rating) Icons.Default.Star else Icons.Default.StarBorder, null,
                tint = Gold,
                modifier = Modifier.size(size).then(if (onRate != null) Modifier.clickable { onRate(i) } else Modifier)
            )
        }
    }
}

@Composable
fun VerifiedBadge() {
    Icon(Icons.Default.Verified, "Verified", tint = Info, modifier = Modifier.size(16.dp))
}

@Composable
fun SectionTitle(title: String, modifier: Modifier = Modifier, action: String? = null, onAction: () -> Unit = {}) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        if (action != null) {
            Text(action, color = Brand, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.clickable { onAction() })
        }
    }
}

@Composable
fun StatTile(label: String, value: String, modifier: Modifier = Modifier, accent: Color = Brand, soft: Color = BrandSoft, icon: ImageVector? = null) {
    AppCard(modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            if (icon != null) {
                IconTile(icon, accent, soft, size = 36.dp, iconSize = 20.dp, radius = 12.dp)
                Spacer(Modifier.height(12.dp))
            }
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(label, color = Muted, fontSize = 12.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackTopBar(title: String, onBack: () -> Unit, actions: @Composable RowScope.() -> Unit = {}) {
    CenterAlignedTopAppBar(
        title = { Text(title, style = MaterialTheme.typography.titleMedium) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(Color.White).border(1.dp, Line, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", Modifier.size(20.dp)) }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Bg)
    )
}

@Composable
fun EmptyState(icon: ImageVector, title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconTile(icon, Brand, BrandSoft, size = 72.dp, iconSize = 34.dp, radius = 24.dp)
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = Muted, textAlign = TextAlign.Center, fontSize = 14.sp)
    }
}

/** Animated vertical bar chart. Last bar is highlighted. */
@Composable
fun BarChart(
    values: List<Int>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    color: Color = Brand,
    height: Dp = 150.dp
) {
    val max = (values.maxOrNull() ?: 1).coerceAtLeast(1)
    var go by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { go = true }
    Column(modifier) {
        Row(
            Modifier.fillMaxWidth().height(height),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            values.forEachIndexed { i, v ->
                val target = if (go) (v.toFloat() / max).coerceAtLeast(0.04f) else 0.04f
                val frac by animateFloatAsState(target, tween(800), label = "bar")
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        Modifier.fillMaxWidth().fillMaxHeight(frac)
                            .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                            .background(if (i == values.lastIndex) color else color.copy(alpha = 0.22f))
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            labels.forEach {
                Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, color = Muted, fontSize = 10.sp, maxLines = 1)
            }
        }
    }
}

/** Horizontal stacked bar with legend rows: (label, amount, color). */
@Composable
fun StackedShare(parts: List<Triple<String, Int, Color>>) {
    val total = parts.sumOf { it.second }.coerceAtLeast(1)
    Row(Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(50))) {
        parts.forEach { (_, amount, c) ->
            if (amount > 0) Box(Modifier.weight(amount.toFloat()).fillMaxHeight().background(c))
        }
    }
    Spacer(Modifier.height(14.dp))
    parts.forEach { (label, amount, c) ->
        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(c))
            Spacer(Modifier.width(10.dp))
            Text(label, Modifier.weight(1f), fontSize = 14.sp)
            Text(amount.inr(), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text("  " + (amount * 100 / total) + "%", color = Muted, fontSize = 12.sp, modifier = Modifier.width(44.dp), textAlign = TextAlign.End)
        }
    }
}

@Composable
fun BillRow(label: String, value: String, bold: Boolean = false, valueColor: Color = Ink, labelColor: Color = Muted) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = if (bold) Ink else labelColor, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, fontSize = if (bold) 16.sp else 14.sp)
        Text(value, color = valueColor, fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium, fontSize = if (bold) 16.sp else 14.sp)
    }
}

@Composable
fun SelectChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Ink else Color.White)
            .border(1.dp, if (selected) Ink else Line, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (selected) Color.White else Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
    }
}

@Composable
fun SegmentedTabs(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFFE9EBF3)).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { i, label ->
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                    .background(if (i == selected) Color.White else Color.Transparent)
                    .clickable { onSelect(i) }.padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(label, fontWeight = if (i == selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (i == selected) Ink else Muted, fontSize = 13.sp, maxLines = 1)
            }
        }
    }
}

/** Bottom navigation bar used by all three portals. */
@Composable
fun BottomBar(items: List<Pair<String, ImageVector>>, selected: Int, onSelect: (Int) -> Unit) {
    NavigationBar(containerColor = Color.White, tonalElevation = 0.dp, modifier = Modifier.border(BorderStroke(1.dp, Line))) {
        items.forEachIndexed { i, (label, icon) ->
            NavigationBarItem(
                selected = selected == i,
                onClick = { onSelect(i) },
                icon = { Icon(icon, label) },
                label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Brand, selectedTextColor = Brand,
                    indicatorColor = BrandSoft, unselectedIconColor = Subtle, unselectedTextColor = Subtle
                )
            )
        }
    }
}
