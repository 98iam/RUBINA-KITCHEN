package com.rubinakitchen.customer.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.rubinakitchen.customer.CustomerUiState
import com.rubinakitchen.design.BackHeader
import com.rubinakitchen.design.MonoFont
import com.rubinakitchen.design.QuantityStepper
import com.rubinakitchen.design.RubinaCard
import com.rubinakitchen.design.RubinaOutlinedButton
import com.rubinakitchen.design.RubinaPrimaryButton
import com.rubinakitchen.design.VegNonVegBadge
import com.rubinakitchen.network.AddOnDto
import com.rubinakitchen.network.AddressDto
import com.rubinakitchen.network.MenuItemDto
import com.rubinakitchen.network.OrderDto
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

@Composable
fun ItemDetailsScreen(
    item: MenuItemDto,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: (Int, String, List<AddOnDto>) -> Unit,
) {
    var qty by remember { mutableIntStateOf(1) }
    var spice by remember { mutableStateOf("Medium") }
    var selectedAddOns by remember { mutableStateOf(setOf<String>()) }
    var instructions by remember { mutableStateOf("") }

    val chosenAddOns = item.addOns.filter { it.id in selectedAddOns }
    val totalPrice = (item.priceInr + chosenAddOns.sumOf { it.priceInr }) * qty

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 8.dp,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    QuantityStepper(
                        quantity = qty,
                        onDecrease = { if (qty > 1) qty-- },
                        onIncrease = { qty++ },
                    )
                    Button(
                        onClick = { onAddToCart(qty, spice, chosenAddOns) },
                        enabled = item.inStock == 1,
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Add to Cart · ₹$totalPrice", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        },
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState()),
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(250.dp)) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(onClick = onBack, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerLowest, modifier = Modifier.size(40.dp)) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                    }
                    Surface(onClick = onToggleFavorite, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerLowest, modifier = Modifier.size(40.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            VegNonVegBadge(item.isVeg == 1)
                            Spacer(Modifier.width(8.dp))
                            Text(item.name, style = MaterialTheme.typography.headlineMedium)
                        }
                        Text("₹${item.priceInr}", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(item.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Spice level", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Mild", "Medium", "Spicy").forEach { lvl ->
                            FilterChip(selected = spice == lvl, onClick = { spice = lvl }, label = { Text(lvl) })
                        }
                    }
                }

                if (item.addOns.isNotEmpty()) {
                    RubinaCard {
                        Text("Add-ons", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        item.addOns.forEach { addon ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedAddOns = if (addon.id in selectedAddOns) selectedAddOns - addon.id else selectedAddOns + addon.id
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = addon.id in selectedAddOns,
                                        onCheckedChange = {
                                            selectedAddOns = if (it) selectedAddOns + addon.id else selectedAddOns - addon.id
                                        },
                                    )
                                    Text(addon.name, style = MaterialTheme.typography.bodyMedium)
                                }
                                Text("+₹${addon.priceInr}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text("Special instructions") },
                    placeholder = { Text("e.g. Less oil, no onion/garlic if possible") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun CartScreen(
    ui: CustomerUiState,
    onIncrease: (String) -> Unit,
    onDecrease: (String) -> Unit,
    onRemove: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onBrowseMenu: () -> Unit,
    onCheckout: () -> Unit,
    onNavigateTab: (String) -> Unit,
) {
    val meetsMin = ui.cartSubtotal >= ui.settings.minOrderInr

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column {
                if (ui.cart.isNotEmpty()) {
                    Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest, shadowElevation = 6.dp) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            RubinaPrimaryButton(
                                text = if (meetsMin) "Proceed to Checkout · ₹${ui.cartTotal}" else "Add ₹${ui.settings.minOrderInr - ui.cartSubtotal} more (Min ₹${ui.settings.minOrderInr})",
                                onClick = onCheckout,
                                enabled = meetsMin,
                            )
                        }
                    }
                }
                CustomerBottomNav("cart", ui.cartCount, onNavigateTab)
            }
        },
    ) { pad ->
        if (ui.cart.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(pad).padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("Your tiffin is empty", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                Text("Add freshly cooked dal, paneer, or a complete home-style thali to get started.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(18.dp))
                Button(onClick = onBrowseMenu) { Text("Browse Menu") }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(pad),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item { Text("Your Cart", style = MaterialTheme.typography.headlineMedium) }
                item {
                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            val msg = if (ui.settings.freeDeliveryAboveInr > 0 && ui.cartSubtotal < ui.settings.freeDeliveryAboveInr) {
                                "Minimum order is ₹${ui.settings.minOrderInr}. Add ₹${ui.settings.freeDeliveryAboveInr - ui.cartSubtotal} more for free delivery!"
                            } else {
                                "You unlocked free delivery on this order!"
                            }
                            Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
                item {
                    RubinaCard {
                        ui.cart.forEachIndexed { idx, entry ->
                            if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.Top, modifier = Modifier.weight(1f)) {
                                    VegNonVegBadge(entry.item.isVeg == 1, modifier = Modifier.padding(top = 4.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(entry.item.name, style = MaterialTheme.typography.titleMedium)
                                        Text("₹${entry.unitPrice} · ${entry.spiceLevel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    QuantityStepper(
                                        quantity = entry.quantity,
                                        onDecrease = { onDecrease(entry.key) },
                                        onIncrease = { onIncrease(entry.key) },
                                    )
                                    IconButton(onClick = { onRemove(entry.key) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = ui.cookingNote,
                        onValueChange = onNoteChange,
                        label = { Text("Cooking or delivery note") },
                        placeholder = { Text("Ring bell once, leave at door...") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    RubinaCard {
                        Text("Bill summary", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        BillRow("Item subtotal", "₹${ui.cartSubtotal}")
                        BillRow("Delivery charge", if (ui.deliveryFee == 0) "FREE" else "₹${ui.deliveryFee}")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("To Pay (Cash on Delivery)", style = MaterialTheme.typography.titleMedium)
                            Text("₹${ui.cartTotal}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BillRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun CheckoutScreen(
    ui: CustomerUiState,
    userPhone: String,
    onBack: () -> Unit,
    onChangeAddress: () -> Unit,
    onPlaceOrder: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest, shadowElevation = 8.dp) {
                Box(modifier = Modifier.padding(16.dp)) {
                    RubinaPrimaryButton(
                        text = when {
                            ui.loading -> "Placing Order..."
                            ui.selectedAddress == null -> "Select Delivery Address"
                            else -> "Place Order · ₹${ui.cartTotal} (COD)"
                        },
                        onClick = {
                            if (ui.selectedAddress == null) onChangeAddress() else onPlaceOrder()
                        },
                        enabled = !ui.loading && ui.cart.isNotEmpty(),
                    )
                }
            }
        },
    ) { pad ->
        Column(modifier = Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState())) {
            BackHeader(title = "Checkout", onBack = onBack)
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                RubinaCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Home, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Deliver to ${ui.selectedAddress?.label ?: "Address"}", style = MaterialTheme.typography.titleMedium)
                        }
                        Text("Change", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { onChangeAddress() })
                    }
                    Spacer(Modifier.height(6.dp))
                    val addr = ui.selectedAddress
                    Text(
                        if (addr != null) "${addr.flatNo}, ${addr.area} ${addr.pincode}" else "No address selected. Tap Change to add one.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (userPhone.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(userPhone, style = MaterialTheme.typography.labelMedium)
                    }
                }

                RubinaCard {
                    Text("Order summary (${ui.cartCount} items)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    ui.cart.forEach { entry ->
                        BillRow("${entry.quantity}× ${entry.item.name}", "₹${entry.lineTotal}")
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    BillRow("Delivery charge", if (ui.deliveryFee == 0) "FREE" else "₹${ui.deliveryFee}")
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total payable", style = MaterialTheme.typography.titleMedium)
                        Text("₹${ui.cartTotal}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }

                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.Payments, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("Cash on Delivery", style = MaterialTheme.typography.titleMedium)
                                Text("Pay ₹${ui.cartTotal} in cash to the rider", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }

                if (!ui.error.isNullOrBlank()) {
                    Text(ui.error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun AddressesScreen(
    ui: CustomerUiState,
    onBack: () -> Unit,
    onSelect: (AddressDto) -> Unit,
    onDelete: (String) -> Unit,
    onSaveNew: (String, String, String, String, String, Double?, Double?, () -> Unit) -> Unit,
) {
    val context = LocalContext.current
    var showForm by remember { mutableStateOf(ui.addresses.isEmpty()) }
    var flatNo by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var landmark by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("Home") }
    var pinLat by remember { mutableDoubleStateOf(ui.settings.kitchenLat) }
    var pinLng by remember { mutableDoubleStateOf(ui.settings.kitchenLng) }
    var hasPin by remember { mutableStateOf(false) }

    val fused = remember { LocationServices.getFusedLocationProviderClient(context) }
    fun fetchCurrentLocation() {
        fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).addOnSuccessListener { loc ->
            if (loc != null) {
                pinLat = loc.latitude
                pinLng = loc.longitude
                hasPin = true
            } else {
                fused.lastLocation.addOnSuccessListener { last ->
                    if (last != null) {
                        pinLat = last.latitude
                        pinLng = last.longitude
                        hasPin = true
                    }
                }
            }
        }
    }
    val locLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true || perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchCurrentLocation()
        }
    }

    LaunchedEffect(Unit) {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            fetchCurrentLocation()
        } else {
            locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
        Column(modifier = Modifier.fillMaxSize().padding(pad)) {
            BackHeader(
                title = "My Addresses",
                onBack = onBack,
                trailing = {
                    OutlinedButton(onClick = { showForm = !showForm }) {
                        Text(if (showForm) "Saved list" else "Add new")
                    }
                },
            )
            if (!showForm) {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(ui.addresses) { addr ->
                        val selected = ui.selectedAddress?.id == addr.id
                        RubinaCard(
                            borderColor = if (selected) MaterialTheme.colorScheme.primary else null,
                            modifier = Modifier.clickable { onSelect(addr); onBack() },
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                                    Text(addr.label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
                                }
                                IconButton(onClick = { onDelete(addr.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            Text("${addr.flatNo}, ${addr.area} ${addr.pincode}", style = MaterialTheme.typography.bodyMedium)
                            if (addr.landmark.isNotBlank()) {
                                Text("Landmark: ${addr.landmark}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    item {
                        RubinaOutlinedButton(text = "Add new address", onClick = { showForm = true })
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth().height(180.dp)) {
                        AndroidView(
                            factory = { ctx ->
                                Configuration.getInstance().userAgentValue = ctx.packageName
                                MapView(ctx).apply {
                                    setTileSource(TileSourceFactory.MAPNIK)
                                    setMultiTouchControls(true)
                                    controller.setZoom(15.5)
                                    controller.setCenter(GeoPoint(pinLat, pinLng))
                                    val marker = Marker(this).apply {
                                        position = GeoPoint(pinLat, pinLng)
                                        title = "Delivery Pin"
                                    }
                                    overlays.add(marker)
                                    overlays.add(MapEventsOverlay(object : MapEventsReceiver {
                                        override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                                            pinLat = p.latitude
                                            pinLng = p.longitude
                                            hasPin = true
                                            marker.position = p
                                            invalidate()
                                            return true
                                        }
                                        override fun longPressHelper(p: GeoPoint) = false
                                    }))
                                }
                            },
                            update = { map ->
                                map.controller.setCenter(GeoPoint(pinLat, pinLng))
                                (map.overlays.firstOrNull() as? Marker)?.position = GeoPoint(pinLat, pinLng)
                                map.invalidate()
                            },
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            if (fine || coarse) {
                                fetchCurrentLocation()
                            } else {
                                locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (hasPin) "GPS Pinned (${"%.4f".format(pinLat)}, ${"%.4f".format(pinLng)})" else "Use Current GPS Location")
                    }
                    OutlinedTextField(value = flatNo, onValueChange = { flatNo = it }, label = { Text("House / Flat / Floor No.") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area / Street") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = landmark, onValueChange = { landmark = it }, label = { Text("Landmark") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = pincode, onValueChange = { pincode = it }, label = { Text("Pincode") }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Home", "Work", "Other").forEach { tag ->
                            FilterChip(selected = label == tag, onClick = { label = tag }, label = { Text(tag) })
                        }
                    }
                    RubinaPrimaryButton(
                        text = "Save Address",
                        enabled = flatNo.isNotBlank() && area.isNotBlank(),
                        onClick = {
                            onSaveNew(label, flatNo, area, landmark, pincode, if (hasPin) pinLat else null, if (hasPin) pinLng else null) {
                                showForm = false
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun OrderPlacedScreen(
    orderCode: String,
    totalInr: Int,
    onTrackOrder: () -> Unit,
    onBackHome: () -> Unit,
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
        Column(
            modifier = Modifier.fillMaxSize().padding(pad).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Spacer(Modifier.height(16.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.size(100.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(52.dp))
                    }
                }
                Text("Order Placed!", style = MaterialTheme.typography.displaySmall)
                Text("RUBINA KITCHEN has received your order and will start preparing your meal shortly.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                RubinaCard {
                    BillRow("Order number", orderCode)
                    BillRow("Estimated arrival", "25–30 mins")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Cash on Delivery", style = MaterialTheme.typography.bodySmall)
                        Text("₹$totalInr", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                RubinaPrimaryButton(text = "Track Order", onClick = onTrackOrder)
                RubinaOutlinedButton(text = "Back to Home", onClick = onBackHome)
            }
        }
    }
}

@Composable
fun OrderTrackingScreen(
    ui: CustomerUiState,
    order: OrderDto,
    onBack: () -> Unit,
    onCallRider: (String) -> Unit,
) {
    val steps = listOf("PENDING" to "Placed & Accepted", "PREPARING" to "Preparing in Kitchen", "OUT_FOR_DELIVERY" to "Out for Delivery", "DELIVERED" to "Delivered & Cash Collected")
    val activeIdx = when (order.status) {
        "PENDING", "ACCEPTED" -> 0
        "PREPARING" -> 1
        "OUT_FOR_DELIVERY" -> 2
        "DELIVERED" -> 3
        else -> 0
    }
    val mapLat = order.riderLat ?: order.lat ?: ui.settings.kitchenLat
    val mapLng = order.riderLng ?: order.lng ?: ui.settings.kitchenLng

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
        Column(modifier = Modifier.fillMaxSize().padding(pad)) {
            Box(modifier = Modifier.fillMaxWidth().height(250.dp)) {
                AndroidView(
                    factory = { ctx ->
                        Configuration.getInstance().userAgentValue = ctx.packageName
                        MapView(ctx).apply {
                            setTileSource(TileSourceFactory.MAPNIK)
                            setMultiTouchControls(true)
                            controller.setZoom(15.0)
                            controller.setCenter(GeoPoint(mapLat, mapLng))
                        }
                    },
                    update = { map ->
                        map.overlays.clear()
                        map.overlays.add(Marker(map).apply {
                            position = GeoPoint(ui.settings.kitchenLat, ui.settings.kitchenLng)
                            title = "Rubina Kitchen"
                        })
                        if (order.riderLat != null && order.riderLng != null) {
                            map.overlays.add(Marker(map).apply {
                                position = GeoPoint(order.riderLat!!, order.riderLng!!)
                                title = order.riderName
                            })
                        }
                        if (order.lat != null && order.lng != null) {
                            map.overlays.add(Marker(map).apply {
                                position = GeoPoint(order.lat!!, order.lng!!)
                                title = "Delivery Address"
                            })
                        }
                        map.controller.setCenter(GeoPoint(mapLat, mapLng))
                        map.invalidate()
                    },
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(onClick = onBack, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerLowest, modifier = Modifier.size(40.dp)) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                    }
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerLowest) {
                        Text("ETA · ${order.etaMins} mins", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("ORDER ${order.orderCode}", fontFamily = MonoFont, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(order.status.replace("_", " "), style = MaterialTheme.typography.headlineSmall)
                    }
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                        Text("COD ₹${order.totalInr}", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium)
                    }
                }

                RubinaCard {
                    steps.forEachIndexed { idx, (_, title) ->
                        val done = idx <= activeIdx
                        Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(
                                if (idx == 2 && activeIdx == 2) Icons.Default.TwoWheeler else if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(title, style = if (done) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                RubinaCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(44.dp)) {
                                Box(contentAlignment = Alignment.Center) { Text(order.riderName.take(1), style = MaterialTheme.typography.titleMedium) }
                            }
                            Column {
                                Text(order.riderName, style = MaterialTheme.typography.titleMedium)
                                Text("Delivery Partner", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Button(onClick = { onCallRider(order.riderPhone) }) {
                            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Call")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderDetailsScreen(
    order: OrderDto,
    kitchenPhone: String,
    onBack: () -> Unit,
    onCancelOrder: () -> Unit,
    onCallKitchen: (String) -> Unit,
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
        Column(modifier = Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState())) {
            BackHeader(
                title = "Order ${order.orderCode}",
                subtitle = "Placed ${order.createdAt.take(16)}",
                onBack = onBack,
                trailing = {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(order.status.replace("_", " "), modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
                    }
                },
            )
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                RubinaCard {
                    Text("Items ordered", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    order.items.forEach { item ->
                        BillRow("${item.quantity}× ${item.nameSnapshot}", "₹${item.unitPriceInr * item.quantity}")
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    BillRow("Delivery charge", if (order.deliveryFeeInr == 0) "FREE" else "₹${order.deliveryFeeInr}")
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total (Cash on Delivery)", style = MaterialTheme.typography.titleMedium)
                        Text("₹${order.totalInr}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
                RubinaCard {
                    Text("Delivery address", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(order.addressSnapshot, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (order.status == "PENDING") {
                    Button(
                        onClick = onCancelOrder,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        ),
                    ) {
                        Text("Cancel Order")
                    }
                }
                RubinaOutlinedButton(text = "Need help? Call kitchen", onClick = { onCallKitchen(kitchenPhone) })
            }
        }
    }
}

@Composable
fun FavoritesScreen(
    ui: CustomerUiState,
    onBack: () -> Unit,
    onOpenItem: (MenuItemDto) -> Unit,
    onAdd: (MenuItemDto) -> Unit,
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
        Column(modifier = Modifier.fillMaxSize().padding(pad)) {
            BackHeader(title = "Favorites", onBack = onBack)
            if (ui.favorites.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No favorite dishes saved yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(ui.favorites) { item ->
                        MenuItemRowCard(
                            item = item,
                            cartQty = ui.cart.filter { it.item.id == item.id }.sumOf { it.quantity },
                            onClick = { onOpenItem(item) },
                            onAdd = { onAdd(item) },
                        )
                    }
                }
            }
        }
    }
}
