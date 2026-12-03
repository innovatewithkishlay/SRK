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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fixmate.app.data.AppState
import com.fixmate.app.data.AuthResult
import com.fixmate.app.data.Catalog
import com.fixmate.app.data.Role
import com.fixmate.app.data.User
import com.fixmate.app.ui.components.*
import com.fixmate.app.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AuthScreen(role: Role, onBack: () -> Unit, onSuccess: (User) -> Unit) {
    val canSignUp = role != Role.Admin
    val scope = rememberCoroutineScope()
    var tab by remember { mutableIntStateOf(0) }
    val demoUser = when (role) {
        Role.Customer -> "aarav@mistrigo.in"
        Role.Provider -> "rohit.pro@mistrigo.in"
        Role.Admin -> "admin@mistrigo.in"
    }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(demoUser) }
    var password by remember { mutableStateOf(AppState.DEMO_PASSWORD) }
    var trade by remember { mutableStateOf("plumbing") }
    var city by remember { mutableStateOf("Lucknow") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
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
                SegmentedTabs(listOf("Log in", "Sign up"), tab, {
                    tab = it; error = null
                    if (it == 1) { email = ""; password = "" } else { email = demoUser; password = AppState.DEMO_PASSWORD }
                })
                Spacer(Modifier.height(20.dp))
            }

            if (signup) {
                AppTextField(name, { name = it }, "Full name", leadingIcon = Icons.Default.Person)
                Spacer(Modifier.height(14.dp))
            }
            AppTextField(email, { email = it }, "Email", leadingIcon = Icons.Default.Email, keyboardType = KeyboardType.Email)
            Spacer(Modifier.height(14.dp))
            AppTextField(password, { password = it }, "Password (min 6 characters)", leadingIcon = Icons.Default.Lock, password = true)

            if (signup && role == Role.Provider) {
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
            PrimaryButton(
                text = if (loading) "Please wait..." else if (signup) "Create account" else "Log in",
                enabled = !loading,
                onClick = {
                    error = null
                    loading = true
                    scope.launch {
                        val result = if (signup) AppState.register(name, email, password, role, city, trade)
                        else AppState.login(email, password, role)
                        withContext(Dispatchers.Main) {
                            loading = false
                            when (result) {
                                is AuthResult.Error -> error = result.message
                                is AuthResult.Ok -> {
                                    AppState.startSession(result.user)
                                    onSuccess(result.user)
                                }
                            }
                        }
                    }
                }
            )
            Spacer(Modifier.height(16.dp))
            AppCard(color = BrandSoft, bordered = false) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, null, tint = Brand, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            if (signup) "Your account is saved securely on this phone. Passwords are stored as a salted hash, never as plain text."
                            else "Demo account is pre-filled (password ${AppState.DEMO_PASSWORD}). Or sign up with your own details.",
                            color = BrandDark, fontSize = 13.sp
                        )
                    }
                    if (!signup && role == Role.Provider) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Other trades: suresh.pro@ (electrician), anita.pro@ (cleaning), sanjay.pro@ (AC)  + mistrigo.in",
                            color = BrandDark.copy(alpha = 0.8f), fontSize = 12.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
