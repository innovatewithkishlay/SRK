package com.fixmate.app.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fixmate.app.data.AppState
import com.fixmate.app.data.Catalog
import com.fixmate.app.data.Role
import com.fixmate.app.ui.components.*
import com.fixmate.app.ui.theme.*

@Composable
fun AuthScreen(role: Role, onBack: () -> Unit, onSuccess: (trade: String) -> Unit) {
    val canSignUp = role != Role.Admin
    var tab by remember { mutableIntStateOf(0) }
    val demoUser = when (role) {
        Role.Customer -> "aarav@mistrigo.in"
        Role.Provider -> "rohit.pro@mistrigo.in"
        Role.Admin -> "admin@mistrigo.in"
    }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(demoUser) }
    var password by remember { mutableStateOf("demo1234") }
    var trade by remember { mutableStateOf("plumbing") }
    var city by remember { mutableStateOf(AppState.city) }
    var error by remember { mutableStateOf<String?>(null) }
    val signup = tab == 1

    Scaffold(containerColor = Bg, topBar = { BackTopBar(role.label + " portal", onBack) }) { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).imePadding()
        ) {
            Spacer(Modifier.height(8.dp))
            Text(if (signup) "Create your account" else "Welcome back", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                when (role) {
                    Role.Customer -> "Book trusted help for your home in minutes."
                    Role.Provider -> "Join as a professional and start receiving jobs."
                    Role.Admin -> "Sign in to manage revenue and operations."
                }, color = Muted
            )
            Spacer(Modifier.height(24.dp))

            if (canSignUp) {
                SegmentedTabs(listOf("Log in", "Sign up"), tab, { tab = it; error = null })
                Spacer(Modifier.height(20.dp))
            }

            if (signup) {
                AppTextField(name, { name = it }, "Full name", leadingIcon = Icons.Default.Person)
                Spacer(Modifier.height(14.dp))
            }
            AppTextField(email, { email = it }, "Email or mobile number", leadingIcon = Icons.Default.Email, keyboardType = KeyboardType.Email)
            Spacer(Modifier.height(14.dp))
            AppTextField(password, { password = it }, "Password", leadingIcon = Icons.Default.Lock, password = true)

            if (role == Role.Provider) {
                Spacer(Modifier.height(20.dp))
                Text("Your trade", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Catalog.categories) { c -> SelectChip(c.name, trade == c.id, { trade = c.id }) }
                }
            }
            if (signup) {
                Spacer(Modifier.height(20.dp))
                Text("Your city", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Catalog.cities) { c -> SelectChip(c, city == c, { city = c }) }
                }
            }

            error?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = Danger, fontSize = 13.sp)
            }
            Spacer(Modifier.height(24.dp))
            PrimaryButton(if (signup) "Create account" else "Log in", onClick = {
                when {
                    email.isBlank() || password.length < 4 -> error = "Enter your email/mobile and a password (min 4 characters)."
                    signup && name.isBlank() -> error = "Please enter your name."
                    else -> {
                        if (role == Role.Customer) {
                            if (signup) AppState.userName = name.trim()
                            AppState.city = city
                        }
                        onSuccess(if (role == Role.Provider) trade else "")
                    }
                }
            })
            Spacer(Modifier.height(16.dp))
            AppCard(color = BrandSoft, bordered = false) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, null, tint = Brand, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Demo mode: credentials are pre-filled. Just tap the button.", color = BrandDark, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
