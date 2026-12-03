package com.fixmate.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.fixmate.app.data.Role
import com.fixmate.app.data.User
import com.fixmate.app.ui.screens.admin.AdminContainer
import com.fixmate.app.ui.screens.admin.BusinessModelScreen
import com.fixmate.app.ui.screens.auth.AuthScreen
import com.fixmate.app.ui.screens.common.OnboardingScreen
import com.fixmate.app.ui.screens.common.PortalSelectScreen
import com.fixmate.app.ui.screens.common.SplashScreen
import com.fixmate.app.ui.screens.customer.BookingSuccessScreen
import com.fixmate.app.ui.screens.customer.CategoryScreen
import com.fixmate.app.ui.screens.customer.CheckoutScreen
import com.fixmate.app.ui.screens.customer.CustomerContainer
import com.fixmate.app.ui.screens.customer.PlusScreen
import com.fixmate.app.ui.screens.customer.ServiceDetailScreen
import com.fixmate.app.ui.screens.customer.SosScreen
import com.fixmate.app.ui.screens.provider.ProviderContainer

private fun portalRoute(role: Role) = when (role) {
    Role.Customer -> Routes.CUSTOMER
    Role.Provider -> Routes.PROVIDER
    Role.Admin -> Routes.ADMIN
}

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    resolveStart: suspend () -> String,
    onLogin: (User) -> Unit,
    onOnboarded: () -> Unit,
    onLogout: () -> Unit,
    onNotify: (String, String) -> Unit
) {
    NavHost(navController = navController, startDestination = Routes.SPLASH, modifier = modifier) {
        composable(Routes.SPLASH) {
            SplashScreen(resolveStart = resolveStart, onDone = { dest ->
                navController.navigate(dest) { popUpTo(Routes.SPLASH) { inclusive = true } }
            })
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen(onFinished = {
                onOnboarded()
                navController.navigate(Routes.PORTALS) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
            })
        }
        composable(Routes.PORTALS) {
            PortalSelectScreen(onSelect = { navController.navigate(Routes.auth(it.name)) })
        }
        composable(
            Routes.AUTH,
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { entry ->
            val role = Role.valueOf(entry.arguments?.getString("role") ?: Role.Customer.name)
            AuthScreen(
                role = role,
                onBack = { navController.popBackStack() },
                onSuccess = { user ->
                    onLogin(user)
                    navController.navigate(portalRoute(role)) { popUpTo(Routes.PORTALS) { inclusive = true } }
                }
            )
        }

        // ---------- Customer ----------
        composable(Routes.CUSTOMER) {
            CustomerContainer(
                onCategory = { navController.navigate(Routes.category(it)) },
                onService = { navController.navigate(Routes.service(it)) },
                onSOS = { navController.navigate(Routes.SOS) },
                onPlus = { navController.navigate(Routes.PLUS) },
                onLogout = onLogout
            )
        }
        composable(
            Routes.CATEGORY,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            CategoryScreen(
                categoryId = entry.arguments?.getString("id") ?: "plumbing",
                onBack = { navController.popBackStack() },
                onService = { navController.navigate(Routes.service(it)) }
            )
        }
        composable(
            Routes.SERVICE,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: 1
            ServiceDetailScreen(
                serviceId = id,
                onBack = { navController.popBackStack() },
                onBook = { navController.navigate(Routes.checkout(id, false)) }
            )
        }
        composable(
            Routes.CHECKOUT,
            arguments = listOf(
                navArgument("id") { type = NavType.IntType },
                navArgument("emergency") { type = NavType.BoolType }
            )
        ) { entry ->
            CheckoutScreen(
                serviceId = entry.arguments?.getInt("id") ?: 1,
                emergency = entry.arguments?.getBoolean("emergency") ?: false,
                onBack = { navController.popBackStack() },
                onPlus = { navController.navigate(Routes.PLUS) },
                onBooked = { bookingId ->
                    onNotify("Booking placed", "Your request is sent to a verified professional.")
                    navController.navigate(Routes.success(bookingId)) { popUpTo(Routes.CUSTOMER) }
                }
            )
        }
        composable(
            Routes.SUCCESS,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            BookingSuccessScreen(
                bookingId = entry.arguments?.getInt("id") ?: 0,
                onHome = { navController.popBackStack(Routes.CUSTOMER, false) }
            )
        }
        composable(Routes.PLUS) {
            PlusScreen(
                onBack = { navController.popBackStack() },
                onJoined = { onNotify("Welcome to MistriGo Plus", "Zero fees and 5% off on every booking.") }
            )
        }
        composable(Routes.SOS) {
            SosScreen(
                onBack = { navController.popBackStack() },
                onDispatch = { serviceId -> navController.navigate(Routes.checkout(serviceId, true)) }
            )
        }

        // ---------- Professional ----------
        composable(Routes.PROVIDER) {
            ProviderContainer(onLogout = onLogout, onNotify = onNotify)
        }

        // ---------- Admin ----------
        composable(Routes.ADMIN) {
            AdminContainer(onLogout = onLogout, onBusinessModel = { navController.navigate(Routes.BUSINESS) })
        }
        composable(Routes.BUSINESS) {
            BusinessModelScreen(onBack = { navController.popBackStack() })
        }
    }
}
