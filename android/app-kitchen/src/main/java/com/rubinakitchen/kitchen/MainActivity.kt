package com.rubinakitchen.kitchen

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.rubinakitchen.design.AvatarBadge
import com.rubinakitchen.design.EmptyState
import com.rubinakitchen.design.IconCircleButton
import com.rubinakitchen.design.LivePill
import com.rubinakitchen.design.LoadingBlock
import com.rubinakitchen.design.MonoFont
import com.rubinakitchen.design.OrderStatusPill
import com.rubinakitchen.design.PillTabs
import com.rubinakitchen.design.RubinaCard
import com.rubinakitchen.design.RubinaChip
import com.rubinakitchen.design.RubinaDivider
import com.rubinakitchen.design.RubinaErrorBanner
import com.rubinakitchen.design.RubinaField
import com.rubinakitchen.design.RubinaOutlinedButton
import com.rubinakitchen.design.RubinaPill
import com.rubinakitchen.design.RubinaPrimaryButton
import com.rubinakitchen.design.RubinaSoftButton
import com.rubinakitchen.design.RubinaTheme
import com.rubinakitchen.design.SoftTone
import com.rubinakitchen.design.SummaryRow
import com.rubinakitchen.design.ThemeToggleChip
import com.rubinakitchen.design.VegNonVegBadge
import com.rubinakitchen.design.rubina
import com.rubinakitchen.network.MenuItemDto
import com.rubinakitchen.network.OrderDto
import com.rubinakitchen.update.AppUpdateHost
import kotlin.math.roundToInt

private const val DISH_FALLBACK_IMAGE =
    "https://images.unsplash.com/photo-1567337710282-00832b415979?w=900&q=80"

/* Reject stale or wildly inaccurate GPS fixes before they become the kitchen base. */
private const val BASE_FIX_MAX_AGE_MS = 2 * 60 * 1000L
private const val BASE_FIX_MAX_ACCURACY_M = 100f

private data class BaseFix(
    val lat: Double,
    val lng: Double,
    val accuracy: Float,
    val ageMs: Long,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: KitchenViewModel = viewModel()
            val ui by vm.ui.collectAsState()
            val user by vm.user.collectAsState()
            val darkModeOverride by vm.darkMode.collectAsState()
            val isDark = darkModeOverride ?: isSystemInDarkTheme()
            val snackbar = remember { SnackbarHostState() }
            val notifPermissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission(),
            ) {}

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.POST_NOTIFICATIONS,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            LaunchedEffect(ui.message, ui.error) {
                val msg = ui.message ?: ui.error
                if (msg != null) {
                    snackbar.showSnackbar(msg)
                    vm.clearFeedback()
                }
            }

            fun dial(phone: String) {
                if (phone.isBlank()) return
                runCatching {
                    startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                }
            }

            fun openGoogleMaps(lat: Double?, lng: Double?, address: String) {
                val uri = if (lat != null && lng != null) {
                    Uri.parse("google.navigation:q=$lat,$lng")
                } else {
                    Uri.parse("geo:0,0?q=${Uri.encode(address)}")
                }
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    setPackage("com.google.android.apps.maps")
                }
                runCatching { startActivity(intent) }.onFailure {
                    runCatching {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=${Uri.encode(address)}")))
                    }
                }
            }

            RubinaTheme(darkTheme = isDark) {
                Box(modifier = Modifier.fillMaxSize()) {
                if (user == null) {
                    PartnerLoginScreen(
                        loading = ui.loading,
                        error = ui.error,
                        isDark = isDark,
                        onToggleDark = { vm.toggleDarkMode(isDark) },
                        onLogin = vm::login,
                    )
                } else {
                    var driverMode by remember { mutableStateOf(user?.role == "driver") }
                    var tab by remember { mutableIntStateOf(0) }
                    var showAddDish by remember { mutableStateOf(false) }
                    val rubina = MaterialTheme.rubina

                    if (showAddDish) {
                        AddDishDialog(
                            vm = vm,
                            ui = ui,
                            onDismiss = { showAddDish = false },
                        )
                    }

                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        snackbarHost = { SnackbarHost(snackbar) },
                        floatingActionButton = {
                            if (!driverMode && tab == 1) {
                                Surface(
                                    onClick = { showAddDish = true },
                                    shape = RoundedCornerShape(18.dp),
                                    color = rubina.saffron,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    shadowElevation = 10.dp,
                                    modifier = Modifier.size(56.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Default.Add,
                                            contentDescription = "Add dish",
                                            modifier = Modifier.size(26.dp),
                                        )
                                    }
                                }
                            }
                        },
                        bottomBar = {
                            if (!driverMode) {
                                KitchenBottomNav(
                                    selectedTab = tab,
                                    orderCount = ui.orders.count { it.status !in listOf("DELIVERED", "CANCELLED") },
                                    onSelect = { tab = it },
                                )
                            }
                        },
                    ) { pad ->
                        Column(modifier = Modifier.fillMaxSize().padding(pad)) {
                            /* ---------- Partner header ---------- */
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 20.dp, end = 16.dp, top = 10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(11.dp),
                                    ) {
                                        AvatarBadge(
                                            name = if (driverMode) "D" else "K",
                                            size = 42.dp,
                                            container = if (driverMode) rubina.saffronSoft else rubina.forestSoft,
                                            content = if (driverMode) rubina.saffronDeep else rubina.forest,
                                        )
                                        Column {
                                            Text(
                                                "RUBINA PARTNER",
                                                style = MaterialTheme.typography.labelSmall,
                                                letterSpacing = 1.8.sp,
                                                color = rubina.saffronDeep,
                                            )
                                            Text(
                                                if (driverMode) "Driver mode" else "Kitchen partner",
                                                style = MaterialTheme.typography.headlineSmall,
                                                color = MaterialTheme.colorScheme.onBackground,
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconCircleButton(
                                            icon = Icons.Default.Refresh,
                                            contentDescription = "Refresh",
                                            onClick = vm::refreshAll,
                                            size = 40.dp,
                                            iconSize = 18.dp,
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        IconCircleButton(
                                            icon = Icons.AutoMirrored.Filled.Logout,
                                            contentDescription = "Logout",
                                            onClick = vm::logout,
                                            size = 40.dp,
                                            iconSize = 18.dp,
                                            container = rubina.terracottaSoft,
                                            tint = rubina.terracotta,
                                            border = false,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                PillTabs(
                                    tabs = listOf("Kitchen", "Driver"),
                                    selectedIndex = if (driverMode) 1 else 0,
                                    onSelect = { idx ->
                                        driverMode = idx == 1
                                        if (idx == 1 && tab == 1) tab = 0
                                    },
                                    modifier = Modifier.padding(end = 4.dp),
                                )
                                Spacer(Modifier.height(4.dp))
                            }

                            if (driverMode) {
                                DriverModeBody(
                                    ui = ui,
                                    vm = vm,
                                    onOpenMaps = ::openGoogleMaps,
                                    onCall = ::dial,
                                )
                            } else {
                                when (tab) {
                                    0 -> KitchenOrdersTab(ui = ui, vm = vm, onCall = ::dial)
                                    1 -> KitchenMenuTab(ui = ui, vm = vm)
                                    2 -> KitchenSettingsTab(ui = ui, vm = vm, isDark = isDark, onToggleDark = { vm.toggleDarkMode(isDark) })
                                }
                            }
                        }
                    }
                }
                AppUpdateHost(appKey = "kitchen")
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Floating partner bottom nav                                        */
/* ------------------------------------------------------------------ */

@Composable
private fun KitchenBottomNav(
    selectedTab: Int,
    orderCount: Int,
    onSelect: (Int) -> Unit,
) {
    val rubina = MaterialTheme.rubina
    val items = listOf(
        Triple("Orders", Icons.Default.ReceiptLong, orderCount),
        Triple("Menu", Icons.Default.Restaurant, 0),
        Triple("Settings", Icons.Default.Settings, 0),
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, rubina.hairline),
        shadowElevation = 14.dp,
    ) {
        Row(modifier = Modifier.padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
            items.forEachIndexed { idx, (label, icon, badge) ->
                val active = selectedTab == idx
                Surface(
                    onClick = { onSelect(idx) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = if (active) rubina.saffronSoft else Color.Transparent,
                    contentColor = if (active) rubina.saffronDeep else rubina.inkMuted,
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Box {
                            Icon(icon, contentDescription = label, modifier = Modifier.size(21.dp))
                            if (badge > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = rubina.saffron,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 10.dp, y = (-6).dp),
                                ) {
                                    Text(
                                        text = if (badge > 9) "9+" else "$badge",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                    )
                                }
                            }
                        }
                        Text(label, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Login                                                              */
/* ------------------------------------------------------------------ */

@Composable
private fun PartnerLoginScreen(
    loading: Boolean,
    error: String?,
    isDark: Boolean,
    onToggleDark: () -> Unit,
    onLogin: (String, String) -> Unit,
) {
    val rubina = MaterialTheme.rubina
    var phone by remember { mutableStateOf("+919876543210") }
    var pwd by remember { mutableStateOf("") }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad),
        ) {
            Box(
                Modifier
                    .size(280.dp)
                    .offset(x = 180.dp, y = (-90).dp)
                    .clip(CircleShape)
                    .background(rubina.forest.copy(alpha = 0.08f)),
            )
            Box(
                Modifier
                    .size(240.dp)
                    .offset(x = (-110).dp, y = 560.dp)
                    .clip(CircleShape)
                    .background(rubina.saffron.copy(alpha = 0.09f)),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(42.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(21.dp))
                            }
                        }
                        Column {
                            Text("Rubina Partner", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "KITCHEN & DELIVERY",
                                style = MaterialTheme.typography.labelSmall,
                                letterSpacing = 1.6.sp,
                                color = rubina.inkMuted,
                            )
                        }
                    }
                    ThemeToggleChip(isDark = isDark, onToggle = onToggleDark)
                }

                Spacer(Modifier.height(46.dp))

                Text(
                    "THE PARTNER APP",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 2.sp,
                    color = rubina.saffronDeep,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Cook it fresh.\nSend it warm.",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Sign in to manage today's orders, your menu and live delivery — for kitchen and rider teams.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(Modifier.height(26.dp))
                RubinaCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        RubinaField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = "Partner phone",
                            placeholder = "+91 98765 43210",
                            leadingIcon = Icons.Default.Person,
                            keyboardType = KeyboardType.Phone,
                        )
                        RubinaField(
                            value = pwd,
                            onValueChange = { pwd = it },
                            label = "Password",
                            placeholder = "Enter your password",
                            leadingIcon = Icons.Default.Lock,
                            isPassword = true,
                        )
                        RubinaErrorBanner(error)
                        if (loading) {
                            Box(Modifier.fillMaxWidth().height(52.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(
                                    color = rubina.saffron,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        } else {
                            RubinaPrimaryButton(
                                text = "Sign in",
                                icon = Icons.Default.Check,
                                enabled = phone.isNotBlank() && pwd.isNotBlank(),
                                onClick = { onLogin(phone, pwd) },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(rubina.forestSoft)
                        .padding(horizontal = 13.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Icon(Icons.Default.DeliveryDining, contentDescription = null, tint = rubina.forest, modifier = Modifier.size(18.dp))
                    Text(
                        "Kitchen and rider accounts only. Customers use the Rubina Kitchen app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = rubina.forest,
                    )
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Shared bits                                                        */
/* ------------------------------------------------------------------ */

@Composable
private fun KitchenLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        letterSpacing = 1.6.sp,
        color = MaterialTheme.rubina.inkMuted,
    )
}

@Composable
private fun StatTile(count: Int, label: String, container: Color, content: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = container,
        contentColor = content,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp)) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.headlineMedium,
                color = content,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = content.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Orders tab                                                         */
/* ------------------------------------------------------------------ */

@Composable
private fun KitchenOrdersTab(ui: KitchenUiState, vm: KitchenViewModel, onCall: (String) -> Unit) {
    val rubina = MaterialTheme.rubina
    val newCount = ui.orders.count { it.status == "PENDING" }
    val cookingCount = ui.orders.count { it.status in listOf("ACCEPTED", "PREPARING") }
    val onRoadCount = ui.orders.count { it.status == "OUT_FOR_DELIVERY" }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatTile(newCount, "New", rubina.saffronSoft, rubina.saffronDeep, Modifier.weight(1f))
                StatTile(cookingCount, "Cooking", rubina.forestSoft, rubina.forest, Modifier.weight(1f))
                StatTile(onRoadCount, "On the way", MaterialTheme.colorScheme.surface, rubina.ink, Modifier.weight(1f))
            }
        }

        if (ui.orders.isEmpty()) {
            item {
                RubinaCard {
                    EmptyState(
                        icon = Icons.Default.ReceiptLong,
                        title = "No orders yet",
                        message = "New orders will appear here with a chime the moment a customer checks out.",
                        actionLabel = "Refresh",
                        onAction = vm::refreshOrders,
                    )
                }
            }
        } else {
            items(ui.orders, key = { it.id }) { ord ->
                KitchenOrderCard(ord = ord, vm = vm, onCall = onCall)
            }
        }
    }
}

@Composable
private fun KitchenOrderCard(
    ord: OrderDto,
    vm: KitchenViewModel,
    onCall: (String) -> Unit,
) {
    val rubina = MaterialTheme.rubina
    RubinaCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    ord.orderCode,
                    fontFamily = MonoFont,
                    style = MaterialTheme.typography.labelMedium,
                    color = rubina.saffronDeep,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    ord.customerName.ifBlank { "Customer" },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    ord.customerPhone,
                    style = MaterialTheme.typography.bodySmall,
                    color = rubina.inkMuted,
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OrderStatusPill(ord.status)
                Text(
                    "₹${ord.totalInr}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "COD collect",
                    style = MaterialTheme.typography.labelSmall,
                    color = rubina.inkMuted,
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Icon(
                Icons.Default.MyLocation,
                contentDescription = null,
                tint = rubina.saffron,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(15.dp),
            )
            Text(
                ord.addressSnapshot,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (ord.cookingNote.isNotBlank()) {
            Spacer(Modifier.height(9.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = rubina.saffronSoft,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    "Note: ${ord.cookingNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = rubina.saffronDeep,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        RubinaDivider()
        Spacer(Modifier.height(10.dp))

        ord.items.forEach { line ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            "${line.quantity}×",
                            style = MaterialTheme.typography.labelMedium,
                            color = rubina.saffronDeep,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                    Text(
                        line.nameSnapshot,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                RubinaPill(
                    text = line.spiceLevel,
                    container = MaterialTheme.colorScheme.surfaceVariant,
                    content = rubina.inkMuted,
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RubinaSoftButton(
                text = "Call",
                icon = Icons.Default.Call,
                tone = SoftTone.Forest,
                onClick = { onCall(ord.customerPhone) },
            )
            Spacer(Modifier.weight(1f))
            when (ord.status) {
                "PENDING" -> {
                    RubinaSoftButton(
                        text = "Reject",
                        tone = SoftTone.Terra,
                        onClick = { vm.updateOrderStatus(ord.id, "CANCELLED") },
                    )
                    RubinaPrimaryButton(
                        text = "Accept order",
                        icon = Icons.Default.Check,
                        onClick = { vm.updateOrderStatus(ord.id, "ACCEPTED") },
                        modifier = Modifier.width(168.dp),
                    )
                }
                "ACCEPTED" -> {
                    RubinaForestButtonCompact(
                        text = "Start preparing",
                        icon = Icons.Default.Restaurant,
                        onClick = { vm.updateOrderStatus(ord.id, "PREPARING") },
                    )
                }
                "PREPARING" -> {
                    RubinaPrimaryButton(
                        text = "Out for delivery",
                        icon = Icons.Default.DeliveryDining,
                        onClick = { vm.updateOrderStatus(ord.id, "OUT_FOR_DELIVERY") },
                        modifier = Modifier.width(200.dp),
                    )
                }
                "OUT_FOR_DELIVERY" -> {
                    RubinaForestButtonCompact(
                        text = "Mark delivered",
                        icon = Icons.Default.Check,
                        onClick = { vm.updateOrderStatus(ord.id, "DELIVERED") },
                    )
                }
            }
        }
    }
}

@Composable
private fun RubinaForestButtonCompact(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    val rubina = MaterialTheme.rubina
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp))
            Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Menu tab                                                           */
/* ------------------------------------------------------------------ */

@Composable
private fun KitchenMenuTab(ui: KitchenUiState, vm: KitchenViewModel) {
    val rubina = MaterialTheme.rubina
    val ctx = LocalContext.current
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    KitchenLabel("TODAY'S MENU")
                    Text(
                        "${ui.menuItems.size} dish${if (ui.menuItems.size == 1) "" else "es"}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                RubinaPill(
                    text = "${ui.menuItems.count { it.inStock == 1 }} in stock",
                    container = rubina.forestSoft,
                    content = rubina.forest,
                )
            }
        }

        if (ui.menuItems.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Default.Restaurant,
                    title = "Your menu is empty",
                    message = "Tap the + button to add your first home-style dish for today.",
                    actionLabel = "Refresh menu",
                    onAction = vm::refreshMenu,
                )
            }
        } else {
            items(ui.menuItems, key = { it.id }) { item ->
                KitchenDishCard(item = item, vm = vm, ctx = ctx)
            }
        }
    }
}

@Composable
private fun KitchenDishCard(
    item: MenuItemDto,
    vm: KitchenViewModel,
    ctx: android.content.Context,
) {
    val rubina = MaterialTheme.rubina
    val inStock = item.inStock == 1
    val categoryName = remember(item.categoryId) { item.categoryId }
    RubinaCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box {
                AsyncImage(
                    model = remember(item.imageUrl) {
                        ImageRequest.Builder(ctx)
                            .data(item.imageUrl)
                            .crossfade(true)
                            .size(300)
                            .build()
                    },
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(16.dp)),
                )
                if (item.isSpecial == 1) {
                    Surface(
                        shape = CircleShape,
                        color = rubina.saffron,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .size(22.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 5.dp, y = (-5).dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Star, contentDescription = "Today's special", modifier = Modifier.size(13.dp))
                        }
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VegNonVegBadge(item.isVeg == 1)
                    Text(
                        item.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    item.description.ifBlank { "No description yet" },
                    style = MaterialTheme.typography.bodySmall,
                    color = rubina.inkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "₹${item.priceInr}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = rubina.saffronDeep,
                    )
                    RubinaPill(
                        text = if (inStock) "In stock" else "Out of stock",
                        container = if (inStock) rubina.forestSoft else rubina.terracottaSoft,
                        content = if (inStock) rubina.forest else rubina.terracotta,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        RubinaDivider()
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { vm.toggleSpecial(item) }
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Icon(
                    imageVector = if (item.isSpecial == 1) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = "Toggle special",
                    tint = if (item.isSpecial == 1) rubina.saffronDeep else rubina.inkMuted,
                    modifier = Modifier.size(20.dp),
                )
                Column {
                    Text(
                        if (item.isSpecial == 1) "Today's special" else "Make special",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        categoryName,
                        style = MaterialTheme.typography.labelSmall,
                        color = rubina.inkMuted,
                        maxLines = 1,
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    if (inStock) "Selling" else "Paused",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (inStock) rubina.forest else rubina.terracotta,
                )
                Switch(checked = inStock, onCheckedChange = { vm.toggleStock(item) })
                IconButton(onClick = { vm.deleteMenuItem(item.id) }, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete ${item.name}",
                        tint = rubina.terracotta,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Add dish dialog                                                    */
/* ------------------------------------------------------------------ */

@Composable
private fun AddDishDialog(vm: KitchenViewModel, ui: KitchenUiState, onDismiss: () -> Unit) {
    val rubina = MaterialTheme.rubina
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var isVeg by remember { mutableStateOf(true) }
    var selectedCat by remember(ui.categories) {
        mutableStateOf(ui.categories.firstOrNull()?.id ?: "cat_curries")
    }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        pickedUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        title = {
            Column {
                Text(
                    "ADD A DISH",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.6.sp,
                    color = rubina.saffronDeep,
                )
                Spacer(Modifier.height(2.dp))
                Text("New dish", style = MaterialTheme.typography.headlineSmall)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                /* Photo picker */
                Surface(
                    onClick = { picker.launch("image/*") },
                    shape = RoundedCornerShape(16.dp),
                    color = if (pickedUri != null) rubina.forestSoft else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (pickedUri != null) rubina.forest else rubina.hairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (pickedUri != null) {
                            AsyncImage(
                                model = pickedUri,
                                contentDescription = "Selected dish photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(11.dp)),
                            )
                        } else {
                            Surface(
                                shape = RoundedCornerShape(11.dp),
                                color = rubina.saffronSoft,
                                contentColor = rubina.saffronDeep,
                                modifier = Modifier.size(42.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (pickedUri != null) "Photo selected" else "Pick a dish photo",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                "Optional — a fallback photo is used if skipped.",
                                style = MaterialTheme.typography.labelSmall,
                                color = rubina.inkMuted,
                            )
                        }
                        Icon(Icons.Default.Check, contentDescription = null, tint = if (pickedUri != null) rubina.forest else rubina.hairline, modifier = Modifier.size(19.dp))
                    }
                }

                RubinaField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Dish name",
                    placeholder = "e.g. Dal Tadka",
                )
                RubinaField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = "Description",
                    placeholder = "Slow-cooked lentils with ghee & jeera",
                    singleLine = false,
                    minLines = 2,
                )
                RubinaField(
                    value = price,
                    onValueChange = { price = it.filter(Char::isDigit).take(5) },
                    label = "Price (₹)",
                    placeholder = "180",
                    keyboardType = KeyboardType.Number,
                )

                KitchenLabel("Food type")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RubinaChip(text = "Veg", selected = isVeg, onClick = { isVeg = true })
                    RubinaChip(text = "Non-veg", selected = !isVeg, onClick = { isVeg = false })
                }

                KitchenLabel("Category")
                if (ui.categories.isEmpty()) {
                    Text(
                        "No categories loaded yet — pull refresh from the menu screen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = rubina.inkMuted,
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ui.categories.forEach { cat ->
                            RubinaChip(
                                text = cat.name,
                                selected = selectedCat == cat.id,
                                onClick = { selectedCat = cat.id },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Surface(
                onClick = {
                    vm.addMenuItem(
                        categoryId = selectedCat,
                        name = name.trim(),
                        description = desc.trim(),
                        priceInr = price.toIntOrNull() ?: 0,
                        isVeg = isVeg,
                        imageUri = pickedUri,
                        fallbackImageUrl = DISH_FALLBACK_IMAGE,
                        onDone = onDismiss,
                    )
                },
                enabled = name.isNotBlank() && (price.toIntOrNull() ?: 0) > 0 && !ui.loading,
                shape = RoundedCornerShape(13.dp),
                color = if (name.isNotBlank() && (price.toIntOrNull() ?: 0) > 0 && !ui.loading) rubina.saffron else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (name.isNotBlank() && (price.toIntOrNull() ?: 0) > 0 && !ui.loading) MaterialTheme.colorScheme.onPrimary else rubina.inkMuted,
            ) {
                Text(
                    if (ui.loading) "Saving…" else "Add dish",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", style = MaterialTheme.typography.labelMedium, color = rubina.inkMuted)
            }
        },
    )
}

/* ------------------------------------------------------------------ */
/*  Settings tab                                                       */
/* ------------------------------------------------------------------ */

@Composable
private fun KitchenSettingsTab(
    ui: KitchenUiState,
    vm: KitchenViewModel,
    isDark: Boolean,
    onToggleDark: () -> Unit,
) {
    val rubina = MaterialTheme.rubina
    val context = LocalContext.current
    var areaName by remember(ui.settings) { mutableStateOf(ui.settings.areaName) }
    var minOrder by remember(ui.settings) { mutableStateOf(ui.settings.minOrderInr.toString()) }
    var delFee by remember(ui.settings) { mutableStateOf(ui.settings.deliveryFeeInr.toString()) }
    var freeAbove by remember(ui.settings) { mutableStateOf(ui.settings.freeDeliveryAboveInr.toString()) }
    var radius by remember(ui.settings) { mutableStateOf(ui.settings.deliveryRadiusKm.toString()) }
    var phone by remember(ui.settings) { mutableStateOf(ui.settings.kitchenPhone) }

    var resetPhone by remember { mutableStateOf("") }
    var resetPwd by remember { mutableStateOf("") }
    var pendingBaseFix by remember { mutableStateOf<BaseFix?>(null) }
    var baseGpsStatus by remember { mutableStateOf<String?>(null) }

    fun applyBaseFix(loc: Location) {
        val ageMs = System.currentTimeMillis() - loc.time
        val accuracy = if (loc.hasAccuracy()) loc.accuracy else Float.MAX_VALUE
        if (ageMs > BASE_FIX_MAX_AGE_MS || accuracy > BASE_FIX_MAX_ACCURACY_M) {
            baseGpsStatus = "GPS fix looks stale or inaccurate " +
                "(${ageMs / 60_000} min old, ±${accuracy.roundToInt()} m). " +
                "Turn on Location, move near a window and try again."
            return
        }
        baseGpsStatus = null
        pendingBaseFix = BaseFix(loc.latitude, loc.longitude, accuracy, ageMs)
    }

    fun requestFreshBaseFix() {
        baseGpsStatus = "Getting a fresh GPS fix…"
        val fused = com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(context)
        fused.getCurrentLocation(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { loc ->
                if (loc == null) {
                    baseGpsStatus = "No GPS fix yet. Turn on Location, move near a window and try again."
                } else {
                    applyBaseFix(loc)
                }
            }
            .addOnFailureListener { e ->
                baseGpsStatus = "Could not get location: ${e.message}"
            }
    }

    val locLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true || perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) requestFreshBaseFix()
    }

    fun requestBaseLocation() {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            requestFreshBaseFix()
        } else {
            locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        /* Kitchen open */
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = if (ui.settings.isOpen == 1) rubina.forestSoft else rubina.terracottaSoft,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Kitchen status",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (ui.settings.isOpen == 1) rubina.forest else rubina.terracotta,
                            )
                            if (ui.settings.isOpen == 1) {
                                LivePill("Open")
                            } else {
                                RubinaPill(
                                    text = "Closed",
                                    container = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                    content = rubina.terracotta,
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            if (ui.settings.isOpen == 1) "Customers can place orders now · ${ui.settings.openHoursText}"
                            else "Paused — customers can browse but can't order.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Switch(checked = ui.settings.isOpen == 1, onCheckedChange = { vm.toggleKitchenOpen() })
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Appearance", style = MaterialTheme.typography.labelMedium, color = rubina.inkMuted)
                    ThemeToggleChip(isDark = isDark, onToggle = onToggleDark)
                }
            }
        }

        /* Base location */
        RubinaCard {
            Text("Kitchen base & delivery area", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "Riders navigate from this point and delivery radius is measured from here.",
                style = MaterialTheme.typography.bodySmall,
                color = rubina.inkMuted,
            )
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null, tint = rubina.saffronDeep, modifier = Modifier.size(16.dp))
                    Text(
                        "Base GPS  ${"%.4f".format(ui.settings.kitchenLat)}, ${"%.4f".format(ui.settings.kitchenLng)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            RubinaOutlinedButton(
                text = "Set base to my current GPS",
                icon = Icons.Default.MyLocation,
                onClick = { requestBaseLocation() },
            )
            baseGpsStatus?.let { status ->
                Spacer(Modifier.height(8.dp))
                Text(
                    status,
                    style = MaterialTheme.typography.bodySmall,
                    color = rubina.inkMuted,
                )
            }
        }

        /* Confirm a fresh GPS fix before it overwrites the kitchen base. */
        pendingBaseFix?.let { fix ->
            AlertDialog(
                onDismissRequest = { pendingBaseFix = null },
                title = { Text("Confirm kitchen base") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Make sure this point is exactly at your kitchen. Live tracking and the delivery radius use this location.")
                        Text("Lat ${"%.6f".format(fix.lat)}, Lng ${"%.6f".format(fix.lng)}")
                        Text("Accuracy ±${fix.accuracy.roundToInt()} m · updated ${fix.ageMs / 1000} s ago")
                        TextButton(
                            onClick = {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("geo:${fix.lat},${fix.lng}?q=${fix.lat},${fix.lng}(Rubina%20Kitchen)"),
                                    ),
                                )
                            },
                        ) {
                            Text("Open in Google Maps")
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            vm.updateKitchenBaseLocation(fix.lat, fix.lng)
                            pendingBaseFix = null
                        },
                    ) {
                        Text("Save base")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingBaseFix = null }) {
                        Text("Cancel")
                    }
                },
            )
        }

        /* Rules */
        RubinaCard {
            Text("Pricing & rules", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RubinaField(
                    value = areaName,
                    onValueChange = { areaName = it },
                    label = "Kitchen home area / address",
                    placeholder = "e.g. Indiranagar",
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RubinaField(
                        value = minOrder,
                        onValueChange = { minOrder = it.filter(Char::isDigit) },
                        label = "Min order (₹)",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                    )
                    RubinaField(
                        value = delFee,
                        onValueChange = { delFee = it.filter(Char::isDigit) },
                        label = "Delivery fee (₹)",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RubinaField(
                        value = freeAbove,
                        onValueChange = { freeAbove = it.filter(Char::isDigit) },
                        label = "Free delivery above (₹)",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                    )
                    RubinaField(
                        value = radius,
                        onValueChange = { radius = it },
                        label = "Radius (km)",
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f),
                    )
                }
                RubinaField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = "Kitchen contact phone",
                    placeholder = "+91 98765 43210",
                    leadingIcon = Icons.Default.Call,
                    keyboardType = KeyboardType.Phone,
                )
                RubinaPrimaryButton(
                    text = if (ui.loading) "Saving…" else "Save settings",
                    icon = if (!ui.loading) Icons.Default.Check else null,
                    enabled = !ui.loading,
                    onClick = {
                        vm.saveSettings(
                            areaName = areaName,
                            minOrder = minOrder.toIntOrNull() ?: 150,
                            deliveryFee = delFee.toIntOrNull() ?: 25,
                            freeAbove = freeAbove.toIntOrNull() ?: 250,
                            radiusKm = radius.toDoubleOrNull() ?: 3.0,
                            kitchenPhone = phone,
                        )
                    },
                )
            }
        }

        /* Reset password */
        RubinaCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = rubina.saffronSoft,
                    contentColor = rubina.saffronDeep,
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(17.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Reset customer password", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Help a neighbour reset without SMS OTP.",
                        style = MaterialTheme.typography.bodySmall,
                        color = rubina.inkMuted,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RubinaField(
                    value = resetPhone,
                    onValueChange = { resetPhone = it },
                    label = "Customer phone",
                    placeholder = "+91 98765 43210",
                    leadingIcon = Icons.Default.Person,
                    keyboardType = KeyboardType.Phone,
                )
                RubinaField(
                    value = resetPwd,
                    onValueChange = { resetPwd = it },
                    label = "New password (min 6 characters)",
                    leadingIcon = Icons.Default.Lock,
                    isPassword = true,
                )
                RubinaOutlinedButton(
                    text = "Update customer password",
                    onClick = { vm.resetCustomerPassword(resetPhone, resetPwd) },
                    enabled = resetPhone.isNotBlank() && resetPwd.length >= 6,
                )
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Driver mode                                                        */
/* ------------------------------------------------------------------ */

@Composable
private fun DriverModeBody(
    ui: KitchenUiState,
    vm: KitchenViewModel,
    onOpenMaps: (Double?, Double?, String) -> Unit,
    onCall: (String) -> Unit,
) {
    val rubina = MaterialTheme.rubina
    val context = LocalContext.current
    var pendingGpsOrderId by remember { mutableStateOf<String?>(null) }
    val locLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true || perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        val pending = pendingGpsOrderId
        if (granted && pending != null) {
            vm.startDriverGps(pending)
        }
        pendingGpsOrderId = null
    }
    val deliveries = ui.orders.filter { it.status in listOf("PREPARING", "OUT_FOR_DELIVERY") }

    if (deliveries.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            EmptyState(
                icon = Icons.Default.DeliveryDining,
                title = "No active deliveries",
                message = "Orders marked 'Out for delivery' or 'Preparing' will show up here with the drop address and cash to collect.",
                actionLabel = "Refresh",
                onAction = vm::refreshOrders,
            )
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    KitchenLabel("YOUR ROUTE")
                    Text(
                        "${deliveries.size} active drop${if (deliveries.size == 1) "" else "s"}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                if (ui.broadcastingOrderId != null) {
                    LivePill("Live GPS sharing")
                }
            }
        }
        items(deliveries, key = { it.id }) { ord ->
            val broadcasting = ui.broadcastingOrderId == ord.id
            RubinaCard(borderColor = if (broadcasting) rubina.forest else null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            ord.orderCode,
                            fontFamily = MonoFont,
                            style = MaterialTheme.typography.labelMedium,
                            color = rubina.saffronDeep,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            ord.customerName.ifBlank { "Customer" },
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            "Drop address",
                            style = MaterialTheme.typography.labelSmall,
                            color = rubina.inkMuted,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            ord.addressSnapshot,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OrderStatusPill(ord.status)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = rubina.forestSoft,
                            modifier = Modifier.padding(top = 2.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.End,
                            ) {
                                Text(
                                    "COLLECT",
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 1.2.sp,
                                    color = rubina.forest,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Payments, contentDescription = null, tint = rubina.forest, modifier = Modifier.size(14.dp))
                                    Text(
                                        "₹${ord.totalInr}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = rubina.forest,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RubinaSoftButton(
                        text = "Maps",
                        icon = Icons.Default.Map,
                        tone = SoftTone.Forest,
                        onClick = {
                            val hasLoc = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            if (ord.status == "OUT_FOR_DELIVERY" && !broadcasting && hasLoc) {
                                vm.startDriverGps(ord.id)
                            }
                            onOpenMaps(ord.lat, ord.lng, ord.addressSnapshot)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    RubinaSoftButton(
                        text = "Call",
                        icon = Icons.Default.Call,
                        tone = SoftTone.Saffron,
                        onClick = { onCall(ord.customerPhone) },
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(Modifier.height(10.dp))
                if (broadcasting) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(rubina.forestSoft)
                            .padding(horizontal = 11.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, tint = rubina.forest, modifier = Modifier.size(16.dp))
                        Text(
                            "Live location stays active while you use Google Maps.",
                            style = MaterialTheme.typography.bodySmall,
                            color = rubina.forest,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RubinaOutlinedButton(
                        text = if (broadcasting) "Stop live GPS" else "Share live GPS",
                        icon = if (broadcasting) Icons.Default.Close else Icons.Default.MyLocation,
                        onClick = {
                            if (broadcasting) {
                                vm.stopDriverGps()
                            } else {
                                val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                if (fine || coarse) {
                                    vm.startDriverGps(ord.id)
                                } else {
                                    pendingGpsOrderId = ord.id
                                    locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(8.dp))
                RubinaPrimaryButton(
                    text = "Cash collected · Mark delivered",
                    icon = Icons.Default.Check,
                    onClick = { vm.updateOrderStatus(ord.id, "DELIVERED") },
                )
            }
        }
    }
}
