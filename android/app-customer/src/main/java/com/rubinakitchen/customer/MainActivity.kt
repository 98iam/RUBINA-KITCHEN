package com.rubinakitchen.customer

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rubinakitchen.customer.ui.AddressesScreen
import com.rubinakitchen.customer.ui.CartScreen
import com.rubinakitchen.customer.ui.CheckoutScreen
import com.rubinakitchen.customer.ui.FavoritesScreen
import com.rubinakitchen.customer.ui.HomeScreen
import com.rubinakitchen.customer.ui.ItemDetailsScreen
import com.rubinakitchen.customer.ui.LoginScreen
import com.rubinakitchen.customer.ui.MenuScreen
import com.rubinakitchen.customer.ui.MyOrdersScreen
import com.rubinakitchen.customer.ui.OnboardingScreen
import com.rubinakitchen.customer.ui.OrderDetailsScreen
import com.rubinakitchen.customer.ui.OrderPlacedScreen
import com.rubinakitchen.customer.ui.OrderTrackingScreen
import com.rubinakitchen.customer.ui.ProfileScreen
import com.rubinakitchen.customer.ui.SearchScreen
import com.rubinakitchen.customer.ui.SignUpScreen
import com.rubinakitchen.customer.ui.SplashScreen
import com.rubinakitchen.design.RubinaTheme
import com.rubinakitchen.update.AppUpdateHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: CustomerViewModel = viewModel()
            val ui by vm.ui.collectAsState()
            val user by vm.user.collectAsState()
            val darkModeOverride by vm.darkMode.collectAsState()
            val isDark = darkModeOverride ?: isSystemInDarkTheme()
            val seenOnboarding by vm.seenOnboarding.collectAsState()
            val nav = rememberNavController()

            fun dial(phone: String) {
                val trimmed = phone.trim()
                if (trimmed.isBlank()) return
                runCatching {
                    startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$trimmed")))
                }
            }

            RubinaTheme(darkTheme = isDark) {
                Box {
                    NavHost(navController = nav, startDestination = "splash") {
                    composable("splash") {
                        SplashScreen(
                            isDark = isDark,
                            onToggleDark = { vm.toggleDarkMode(isDark) },
                            onFinished = {
                                val dest = when {
                                    user != null -> "home"
                                    seenOnboarding -> "login"
                                    else -> "onboarding"
                                }
                                nav.navigate(dest) { popUpTo("splash") { inclusive = true } }
                            },
                        )
                    }
                    composable("onboarding") {
                        OnboardingScreen(onComplete = {
                            vm.markOnboardingSeen()
                            nav.navigate("login") { popUpTo("onboarding") { inclusive = true } }
                        })
                    }
                    composable("login") {
                        LoginScreen(
                            loading = ui.loading,
                            error = ui.error,
                            isDark = isDark,
                            onToggleDark = { vm.toggleDarkMode(isDark) },
                            onGoSignUp = { vm.clearError(); nav.navigate("signup") },
                            onGoogleSignIn = { token ->
                                vm.googleSignIn(token) { nav.navigate("home") { popUpTo("login") { inclusive = true } } }
                            },
                        )
                    }
                    composable("signup") {
                        SignUpScreen(
                            loading = ui.loading,
                            error = ui.error,
                            onBack = { nav.popBackStack() },
                            onGoogleSignIn = { token ->
                                vm.googleSignIn(token) { nav.navigate("home") { popUpTo("login") { inclusive = true } } }
                            },
                        )
                    }
                    composable("home") {
                        HomeScreen(
                            ui = ui,
                            user = user,
                            isDark = isDark,
                            onToggleDark = { vm.toggleDarkMode(isDark) },
                            onRetryMenu = vm::refreshMenu,
                            onOpenAddresses = { nav.navigate("addresses") },
                            onOpenSearch = { nav.navigate("search") },
                            onOpenMenu = { catId -> nav.navigate("menu/${catId ?: "all"}") },
                            onOpenItem = { item -> nav.navigate("item/${item.id}") },
                            onQuickAdd = { item -> vm.addToCart(item) },
                            onNavigateTab = { tab -> if (tab != "home") nav.navigate(tab) { popUpTo("home") } },
                        )
                    }
                    composable("menu/{catId}") { back ->
                        val catId = back.arguments?.getString("catId")?.takeIf { it != "all" }
                        MenuScreen(
                            ui = ui,
                            initialCategoryId = catId,
                            onBack = { nav.popBackStack() },
                            onRetryMenu = vm::refreshMenu,
                            onOpenSearch = { nav.navigate("search") },
                            onOpenItem = { item -> nav.navigate("item/${item.id}") },
                            onAdd = { item -> vm.addToCart(item) },
                            onDecreaseItem = { item ->
                                ui.cart.firstOrNull { it.item.id == item.id }?.let { vm.updateCartQuantity(it.key, -1) }
                            },
                            onOpenCart = { nav.navigate("cart") },
                        )
                    }
                    composable("search") {
                        SearchScreen(
                            ui = ui,
                            onBack = { nav.popBackStack() },
                            onSearchCommitted = vm::addRecentSearch,
                            onOpenItem = { item -> nav.navigate("item/${item.id}") },
                            onAdd = { item -> vm.addToCart(item) },
                        )
                    }
                    composable("item/{itemId}") { back ->
                        val itemId = back.arguments?.getString("itemId")
                        val item = ui.menuItems.find { it.id == itemId }
                        if (item != null) {
                            ItemDetailsScreen(
                                item = item,
                                onBack = { nav.popBackStack() },
                                onToggleFavorite = { vm.toggleFavorite(item) },
                                onAddToCart = { qty, spice, addons, instructions ->
                                    vm.addToCart(item, qty, spice, addons, instructions)
                                    nav.popBackStack()
                                },
                            )
                        }
                    }
                    composable("cart") {
                        CartScreen(
                            ui = ui,
                            onIncrease = { key -> vm.updateCartQuantity(key, 1) },
                            onDecrease = { key -> vm.updateCartQuantity(key, -1) },
                            onRemove = vm::removeFromCart,
                            onNoteChange = vm::setCookingNote,
                            onBrowseMenu = { nav.navigate("menu/all") },
                            onCheckout = { nav.navigate("checkout") },
                            onNavigateTab = { tab -> if (tab != "cart") nav.navigate(tab) { popUpTo("home") } },
                        )
                    }
                    composable("checkout") {
                        CheckoutScreen(
                            ui = ui,
                            userPhone = user?.phone ?: "",
                            onBack = { nav.popBackStack() },
                            onChangeAddress = { nav.navigate("addresses") },
                            onPlaceOrder = {
                                vm.placeOrder { orderId ->
                                    nav.navigate("order_placed/$orderId") { popUpTo("home") }
                                }
                            },
                        )
                    }
                    composable("addresses") {
                        AddressesScreen(
                            ui = ui,
                            onBack = { nav.popBackStack() },
                            onSelect = vm::selectAddress,
                            onDelete = vm::deleteAddress,
                            onSaveNew = vm::saveAddress,
                        )
                    }
                    composable("order_placed/{orderId}") { back ->
                        val orderId = back.arguments?.getString("orderId") ?: ""
                        OrderPlacedScreen(
                            orderCode = ui.lastPlacedOrderCode ?: "#AR-NEW",
                            totalInr = ui.lastPlacedOrderTotal,
                            onTrackOrder = { nav.navigate("track/$orderId") },
                            onBackHome = { nav.navigate("home") { popUpTo("home") { inclusive = true } } },
                        )
                    }
                    composable("track/{orderId}") { back ->
                        val orderId = back.arguments?.getString("orderId") ?: ""
                        DisposableEffect(orderId) {
                            vm.trackOrder(orderId)
                            onDispose { vm.stopTracking() }
                        }
                        val ord = ui.trackedOrder ?: ui.orders.find { it.id == orderId }
                        if (ord != null) {
                            OrderTrackingScreen(
                                ui = ui,
                                order = ord,
                                onBack = { nav.popBackStack() },
                                onCallRider = ::dial,
                            )
                        }
                    }
                    composable("orders") {
                        MyOrdersScreen(
                            ui = ui,
                            onRefreshOrders = vm::refreshOrders,
                            onTrackOrder = { ord -> nav.navigate("track/${ord.id}") },
                            onOpenOrderDetails = { ord -> nav.navigate("order_details/${ord.id}") },
                            onReorder = { ord -> vm.reorder(ord) { nav.navigate("cart") } },
                            onNavigateTab = { tab -> if (tab != "orders") nav.navigate(tab) { popUpTo("home") } },
                        )
                    }
                    composable("order_details/{orderId}") { back ->
                        val orderId = back.arguments?.getString("orderId") ?: ""
                        LaunchedEffect(orderId) { vm.refreshOrders() }
                        val ord = ui.orders.find { it.id == orderId }
                        if (ord != null) {
                            OrderDetailsScreen(
                                order = ord,
                                kitchenPhone = ui.settings.kitchenPhone,
                                onBack = { nav.popBackStack() },
                                onCancelOrder = { vm.cancelOrder(ord.id) { nav.popBackStack() } },
                                onCallKitchen = ::dial,
                            )
                        }
                    }
                    composable("favorites") {
                        FavoritesScreen(
                            ui = ui,
                            onBack = { nav.popBackStack() },
                            onOpenItem = { item -> nav.navigate("item/${item.id}") },
                            onAdd = { item -> vm.addToCart(item) },
                        )
                    }
                    composable("profile") {
                        ProfileScreen(
                            ui = ui,
                            user = user,
                            isDark = isDark,
                            onToggleDark = { vm.toggleDarkMode(isDark) },
                            onUpdateName = vm::updateProfileName,
                            onOpenAddresses = { nav.navigate("addresses") },
                            onOpenOrders = { nav.navigate("orders") },
                            onOpenFavorites = { nav.navigate("favorites") },
                            onCallKitchen = ::dial,
                            onLogout = { vm.logout { nav.navigate("login") { popUpTo(0) { inclusive = true } } } },
                            onNavigateTab = { tab -> if (tab != "profile") nav.navigate(tab) { popUpTo("home") } },
                        )
                    }
                }
                    AppUpdateHost(appKey = "customer")
                }
            }
        }
    }
}
