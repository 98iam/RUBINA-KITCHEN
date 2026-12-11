package com.rubinakitchen.kitchen

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.rubinakitchen.design.MonoFont
import com.rubinakitchen.design.RubinaCard
import com.rubinakitchen.design.RubinaPrimaryButton
import com.rubinakitchen.design.RubinaTheme
import com.rubinakitchen.design.ThemeToggleChip
import com.rubinakitchen.design.VegNonVegBadge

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

            LaunchedEffect(ui.message, ui.error) {
                val msg = ui.message ?: ui.error
                if (msg != null) {
                    snackbar.showSnackbar(msg)
                    vm.clearFeedback()
                }
            }

            fun dial(phone: String) {
                startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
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
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=${Uri.encode(address)}")))
                }
            }

            RubinaTheme(darkTheme = isDark) {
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
                                FloatingActionButton(onClick = { showAddDish = true }) {
                                    Icon(Icons.Default.Add, contentDescription = "Add dish")
                                }
                            }
                        },
                        bottomBar = {
                            if (!driverMode) {
                                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
                                    NavigationBarItem(
                                        selected = tab == 0,
                                        onClick = { tab = 0 },
                                        icon = { Icon(Icons.Default.Restaurant, contentDescription = null) },
                                        label = { Text("Orders") },
                                    )
                                    NavigationBarItem(
                                        selected = tab == 1,
                                        onClick = { tab = 1 },
                                        icon = { Icon(Icons.Default.Image, contentDescription = null) },
                                        label = { Text("Menu") },
                                    )
                                    NavigationBarItem(
                                        selected = tab == 2,
                                        onClick = { tab = 2 },
                                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                        label = { Text("Settings") },
                                    )
                                }
                            }
                        },
                    ) { pad ->
                        Column(modifier = Modifier.fillMaxSize().padding(pad)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text("RUBINA Partner", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                                    Text(if (driverMode) "Driver Mode" else "Kitchen Mode", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilterChip(
                                        selected = driverMode,
                                        onClick = { driverMode = !driverMode },
                                        leadingIcon = { Icon(Icons.Default.DeliveryDining, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        label = { Text(if (driverMode) "Driver" else "Kitchen") },
                                    )
                                    IconButton(onClick = vm::refreshAll) { Icon(Icons.Default.Refresh, contentDescription = "Refresh") }
                                    IconButton(onClick = vm::logout) { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout") }
                                }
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
            }
        }
    }
}

@Composable
private fun PartnerLoginScreen(
    loading: Boolean,
    error: String?,
    isDark: Boolean,
    onToggleDark: () -> Unit,
    onLogin: (String, String) -> Unit,
) {
    var phone by remember { mutableStateOf("+919876543210") }
    var pwd by remember { mutableStateOf("") }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
        Column(
            modifier = Modifier.fillMaxSize().padding(pad).padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                ThemeToggleChip(isDark = isDark, onToggle = onToggleDark)
            }
            Spacer(Modifier.height(16.dp))
            Text("RUBINA KITCHEN", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
            Text("Kitchen & Delivery Partner App", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))
            RubinaCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Partner Phone") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = pwd,
                        onValueChange = { pwd = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (!error.isNullOrBlank()) {
                        Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    if (loading) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    } else {
                        RubinaPrimaryButton(text = "Sign In", onClick = { onLogin(phone, pwd) })
                    }
                }
            }
        }
    }
}

@Composable
private fun KitchenOrdersTab(ui: KitchenUiState, vm: KitchenViewModel, onCall: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (ui.orders.isEmpty()) {
            item { Text("No orders yet.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        items(ui.orders) { ord ->
            RubinaCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${ord.orderCode} · ₹${ord.totalInr} COD", fontFamily = MonoFont, style = MaterialTheme.typography.titleMedium)
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(ord.status.replace("_", " "), modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("${ord.customerName} (${ord.customerPhone})", style = MaterialTheme.typography.bodyMedium)
                Text(ord.addressSnapshot, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (ord.cookingNote.isNotBlank()) {
                    Text("Note: ${ord.cookingNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                ord.items.forEach { it ->
                    Text("• ${it.quantity}× ${it.nameSnapshot} (${it.spiceLevel})", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onCall(ord.customerPhone) }) {
                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Call")
                    }
                    when (ord.status) {
                        "PENDING" -> {
                            Button(onClick = { vm.updateOrderStatus(ord.id, "ACCEPTED") }, modifier = Modifier.weight(1f)) {
                                Text("Accept Order")
                            }
                            OutlinedButton(onClick = { vm.updateOrderStatus(ord.id, "CANCELLED") }) {
                                Text("Reject")
                            }
                        }
                        "ACCEPTED" -> Button(onClick = { vm.updateOrderStatus(ord.id, "PREPARING") }, modifier = Modifier.weight(1f)) {
                            Text("Start Preparing")
                        }
                        "PREPARING" -> Button(onClick = { vm.updateOrderStatus(ord.id, "OUT_FOR_DELIVERY") }, modifier = Modifier.weight(1f)) {
                            Text("Out for Delivery")
                        }
                        "OUT_FOR_DELIVERY" -> Button(onClick = { vm.updateOrderStatus(ord.id, "DELIVERED") }, modifier = Modifier.weight(1f)) {
                            Text("Mark Delivered")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KitchenMenuTab(ui: KitchenUiState, vm: KitchenViewModel) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(ui.menuItems) { item ->
            RubinaCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            VegNonVegBadge(item.isVeg == 1)
                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                        }
                        Text("₹${item.priceInr}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { vm.toggleSpecial(item) }) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Special",
                            tint = if (item.isSpecial == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        )
                    }
                    IconButton(onClick = { vm.deleteMenuItem(item.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (item.inStock == 1) "In Stock" else "Out of Stock", style = MaterialTheme.typography.labelMedium)
                    Switch(checked = item.inStock == 1, onCheckedChange = { vm.toggleStock(item) })
                }
            }
        }
    }
}

@Composable
private fun AddDishDialog(vm: KitchenViewModel, ui: KitchenUiState, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var isVeg by remember { mutableStateOf(true) }
    var selectedCat by remember { mutableStateOf(ui.categories.firstOrNull()?.id ?: "cat_curries") }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        pickedUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Dish") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { picker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Image, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (pickedUri != null) "Photo selected" else "Pick Dish Photo")
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Dish name") }, singleLine = true)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = isVeg, onClick = { isVeg = true }, label = { Text("Veg") })
                    FilterChip(selected = !isVeg, onClick = { isVeg = false }, label = { Text("Non-veg") })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ui.categories.take(3).forEach { cat ->
                        FilterChip(selected = selectedCat == cat.id, onClick = { selectedCat = cat.id }, label = { Text(cat.name) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && (price.toIntOrNull() ?: 0) > 0 && !ui.loading,
                onClick = {
                    vm.addMenuItem(
                        categoryId = selectedCat,
                        name = name.trim(),
                        description = desc.trim(),
                        priceInr = price.toInt(),
                        isVeg = isVeg,
                        imageUri = pickedUri,
                        fallbackImageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrCSOlIIHZKNTmIUFULofJzvDddhw9tHYhbvW6smUGvlwkxIUAh09db95teHWqP7su4-QRUdASwS3EoMkdyXgJ10E0hF_88DPNeGJixbV45_Q4ubrTr_dKQ23FJrOGbwyFrCu5PVmRv8Sw_fJUdTzRPpHmRpSiF7mZ7yvjuAv25d-JOTvTqKmw-6Znj6VGKur_ytgX0IBlLJ3adAS-FtRYrwQnrPpA_AYp8IGnLTVIMiFWiKMSXfpUjMxvFAJDg",
                        onDone = onDismiss,
                    )
                },
            ) {
                Text(if (ui.loading) "Saving..." else "Add Dish")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun KitchenSettingsTab(
    ui: KitchenUiState,
    vm: KitchenViewModel,
    isDark: Boolean,
    onToggleDark: () -> Unit,
) {
    val context = LocalContext.current
    var areaName by remember(ui.settings) { mutableStateOf(ui.settings.areaName) }
    var minOrder by remember(ui.settings) { mutableStateOf(ui.settings.minOrderInr.toString()) }
    var delFee by remember(ui.settings) { mutableStateOf(ui.settings.deliveryFeeInr.toString()) }
    var freeAbove by remember(ui.settings) { mutableStateOf(ui.settings.freeDeliveryAboveInr.toString()) }
    var radius by remember(ui.settings) { mutableStateOf(ui.settings.deliveryRadiusKm.toString()) }
    var phone by remember(ui.settings) { mutableStateOf(ui.settings.kitchenPhone) }

    var resetPhone by remember { mutableStateOf("") }
    var resetPwd by remember { mutableStateOf("") }

    val locLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true || perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            val fused = com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(context)
            fused.getCurrentLocation(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { loc ->
                    if (loc != null) vm.updateKitchenBaseLocation(loc.latitude, loc.longitude)
                }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        RubinaCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Kitchen Open", style = MaterialTheme.typography.titleMedium)
                    Text(if (ui.settings.isOpen == 1) "Accepting orders now" else "Paused / Closed", style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = ui.settings.isOpen == 1, onCheckedChange = { vm.toggleKitchenOpen() })
            }
            Spacer(Modifier.height(8.dp))
            ThemeToggleChip(isDark = isDark, onToggle = onToggleDark)
        }

        RubinaCard {
            Text("Kitchen Base Location & Rules", style = MaterialTheme.typography.titleMedium)
            Text(
                "Current Base GPS: ${"%.4f".format(ui.settings.kitchenLat)}, ${"%.4f".format(ui.settings.kitchenLng)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (fine || coarse) {
                        val fused = com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(context)
                        fused.getCurrentLocation(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, null)
                            .addOnSuccessListener { loc ->
                                if (loc != null) vm.updateKitchenBaseLocation(loc.latitude, loc.longitude)
                            }
                    } else {
                        locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Set Kitchen Base to My Current GPS")
            }
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = areaName, onValueChange = { areaName = it }, label = { Text("Kitchen Home Area / Address") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = minOrder, onValueChange = { minOrder = it }, label = { Text("Min Order (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = delFee, onValueChange = { delFee = it }, label = { Text("Delivery Fee (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = freeAbove, onValueChange = { freeAbove = it }, label = { Text("Free Above (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = radius, onValueChange = { radius = it }, label = { Text("Radius (km)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Kitchen Contact Phone") }, modifier = Modifier.fillMaxWidth())
                RubinaPrimaryButton(
                    text = "Save Settings",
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

        RubinaCard {
            Text("Reset Customer Password", style = MaterialTheme.typography.titleMedium)
            Text("Help a neighbor reset their password without SMS OTP.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = resetPhone, onValueChange = { resetPhone = it }, label = { Text("Customer Phone") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = resetPwd, onValueChange = { resetPwd = it }, label = { Text("New Password (min 6 chars)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { vm.resetCustomerPassword(resetPhone, resetPwd) },
                enabled = resetPhone.isNotBlank() && resetPwd.length >= 6,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Update Customer Password")
            }
        }
    }
}

@Composable
private fun DriverModeBody(
    ui: KitchenUiState,
    vm: KitchenViewModel,
    onOpenMaps: (Double?, Double?, String) -> Unit,
    onCall: (String) -> Unit,
) {
    val context = LocalContext.current
    val locLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }
    val deliveries = ui.orders.filter { it.status in listOf("PREPARING", "OUT_FOR_DELIVERY") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (deliveries.isEmpty()) {
            item { Text("No active deliveries right now.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        items(deliveries) { ord ->
            val broadcasting = ui.broadcastingOrderId == ord.id
            RubinaCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${ord.orderCode} · Collect ₹${ord.totalInr} COD", fontFamily = MonoFont, style = MaterialTheme.typography.titleMedium)
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(ord.status.replace("_", " "), modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(ord.customerName, style = MaterialTheme.typography.titleMedium)
                Text(ord.addressSnapshot, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onOpenMaps(ord.lat, ord.lng, ord.addressSnapshot) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Google Maps")
                    }
                    OutlinedButton(onClick = { onCall(ord.customerPhone) }) {
                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Call")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (broadcasting) {
                                vm.stopDriverGps()
                            } else {
                                val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                if (fine) {
                                    vm.startDriverGps(ord.id)
                                } else {
                                    locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (broadcasting) "GPS Live (Stop)" else "Share Live GPS")
                    }
                    Button(
                        onClick = { vm.updateOrderStatus(ord.id, "DELIVERED") },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Cash Collected")
                    }
                }
            }
        }
    }
}
