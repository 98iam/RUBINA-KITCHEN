package com.rubinakitchen.customer.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.rubinakitchen.customer.CustomerUiState
import com.rubinakitchen.design.AvatarBadge
import com.rubinakitchen.design.BackHeader
import com.rubinakitchen.design.EmptyState
import com.rubinakitchen.design.IconCircleButton
import com.rubinakitchen.design.LivePill
import com.rubinakitchen.design.MonoFont
import com.rubinakitchen.design.OrderStatusPill
import com.rubinakitchen.design.QuantityStepper
import com.rubinakitchen.design.RubinaCard
import com.rubinakitchen.design.RubinaChip
import com.rubinakitchen.design.RubinaDivider
import com.rubinakitchen.design.RubinaErrorBanner
import com.rubinakitchen.design.RubinaField
import com.rubinakitchen.design.RubinaOutlinedButton
import com.rubinakitchen.design.RubinaPill
import com.rubinakitchen.design.RubinaPrimaryButton
import com.rubinakitchen.design.RubinaSoftButton
import com.rubinakitchen.design.SoftTone
import com.rubinakitchen.design.StickyBottomBar
import com.rubinakitchen.design.SummaryRow
import com.rubinakitchen.design.VegNonVegBadge
import com.rubinakitchen.design.rubina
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
import kotlin.math.roundToInt

/* Reject stale or wildly inaccurate GPS fixes before they become a delivery pin. */
private const val ADDRESS_FIX_MAX_AGE_MS = 2 * 60 * 1000L
private const val ADDRESS_FIX_MAX_ACCURACY_M = 100f

/* ------------------------------------------------------------------ */
/*  Item details                                                       */
/* ------------------------------------------------------------------ */

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        letterSpacing = 1.4.sp,
        color = MaterialTheme.rubina.inkMuted,
    )
}

@Composable
fun ItemDetailsScreen(
    item: MenuItemDto,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: (Int, String, List<AddOnDto>, String) -> Unit,
) {
    val rubina = MaterialTheme.rubina
    val ctx = LocalContext.current
    var qty by remember(item.id) { mutableStateOf(1) }
    var spice by remember(item.id) { mutableStateOf("Medium") }
    var selectedAddOns by remember(item.id) { mutableStateOf(setOf<String>()) }
    var instructions by remember(item.id) { mutableStateOf("") }

    val inStock = item.inStock == 1
    val chosenAddOns = item.addOns.filter { it.id in selectedAddOns }
    val unitPrice = item.priceInr + chosenAddOns.sumOf { it.priceInr }
    val totalPrice = unitPrice * qty

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            StickyBottomBar(modifier = Modifier.navigationBarsPadding()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuantityStepper(
                        quantity = qty,
                        onDecrease = { if (qty > 1) qty-- },
                        onIncrease = { qty++ },
                    )
                    RubinaPrimaryButton(
                        text = if (inStock) "Add to cart · ₹$totalPrice" else "Sold out today",
                        onClick = { onAddToCart(qty, spice, chosenAddOns, instructions) },
                        enabled = inStock,
                        modifier = Modifier.weight(1f),
                        icon = if (inStock) Icons.Default.ShoppingBag else null,
                    )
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
            /* -------- Hero image -------- */
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
            ) {
                AsyncImage(
                    model = remember(item.imageUrl) {
                        ImageRequest.Builder(ctx)
                            .data(item.imageUrl)
                            .crossfade(true)
                            .size(1000)
                            .build()
                    },
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color(0x550A0A0A),
                                0.4f to Color.Transparent,
                                1f to Color(0x330A0A0A),
                            ),
                        ),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconCircleButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack,
                        container = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        border = false,
                    )
                    IconCircleButton(
                        icon = if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favourite",
                        onClick = onToggleFavorite,
                        container = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        tint = if (item.isFavorite) rubina.terracotta else rubina.ink,
                        border = false,
                    )
                }
                if (!inStock) {
                    RubinaPill(
                        text = item.stockNote.ifBlank { "Sold out today" },
                        container = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        content = rubina.terracotta,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 16.dp, bottom = 44.dp),
                    )
                }
            }

            /* -------- Detail sheet -------- */
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-28).dp)
                    .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(width = 40.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(rubina.hairline),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        VegNonVegBadge(isVeg = item.isVeg == 1)
                        Text(item.name, style = MaterialTheme.typography.headlineMedium)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "₹${item.priceInr}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = rubina.saffronDeep,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Text(
                    item.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    RubinaPill(
                        text = "${item.prepMins}–${item.prepMins + 5} min",
                        icon = Icons.Default.Schedule,
                    )
                    RubinaPill(text = "Made to order", icon = Icons.Default.Restaurant)
                }

                /* Spice */
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FieldLabel("Spice level")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Mild", "Medium", "Spicy").forEach { lvl ->
                            val sel = spice == lvl
                            Surface(
                                onClick = { spice = lvl },
                                shape = RoundedCornerShape(13.dp),
                                color = if (sel) rubina.saffronSoft else MaterialTheme.colorScheme.surface,
                                contentColor = if (sel) rubina.saffronDeep else rubina.inkMuted,
                                border = BorderStroke(1.dp, if (sel) rubina.saffron else rubina.hairline),
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(modifier = Modifier.padding(vertical = 11.dp), contentAlignment = Alignment.Center) {
                                    Text(lvl, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                /* Add-ons */
                if (item.addOns.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FieldLabel("Make it extra special")
                        RubinaCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp)) {
                            item.addOns.forEachIndexed { idx, addon ->
                                if (idx > 0) RubinaDivider()
                                val checked = addon.id in selectedAddOns
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedAddOns = if (checked) selectedAddOns - addon.id else selectedAddOns + addon.id
                                        }
                                        .padding(vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (checked) rubina.saffron else MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        border = BorderStroke(1.5.dp, if (checked) rubina.saffron else rubina.hairline),
                                        modifier = Modifier.size(20.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (checked) {
                                                Icon(
                                                    Icons.Default.Check,
                                                    contentDescription = "Selected",
                                                    modifier = Modifier.size(14.dp),
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        addon.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        "+₹${addon.priceInr}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = rubina.inkMuted,
                                    )
                                }
                            }
                        }
                    }
                }

                /* Note */
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FieldLabel("Special instructions")
                    RubinaField(
                        value = instructions,
                        onValueChange = { instructions = it },
                        label = "Anything the kitchen should know?",
                        placeholder = "e.g. Less oil, no onion/garlic if possible",
                        leadingIcon = Icons.Default.EditNote,
                        singleLine = false,
                        minLines = 2,
                    )
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Cart                                                               */
/* ------------------------------------------------------------------ */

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
    val rubina = MaterialTheme.rubina
    val ctx = LocalContext.current
    val meetsMin = ui.cartSubtotal >= ui.settings.minOrderInr

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column {
                if (ui.cart.isNotEmpty()) {
                    StickyBottomBar {
                        RubinaPrimaryButton(
                            text = if (meetsMin) "Proceed to checkout · ₹${ui.cartTotal}"
                            else "Add ₹${ui.settings.minOrderInr - ui.cartSubtotal} more (min ₹${ui.settings.minOrderInr})",
                            onClick = onCheckout,
                            enabled = meetsMin,
                            icon = if (meetsMin) Icons.AutoMirrored.Filled.ArrowForward else null,
                        )
                    }
                }
                CustomerBottomNav("cart", ui.cartCount, onNavigateTab)
            }
        },
    ) { pad ->
        if (ui.cart.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(pad),
                contentAlignment = Alignment.Center,
            ) {
                EmptyState(
                    icon = Icons.Default.ShoppingBag,
                    title = "Your tiffin is empty",
                    message = "Add freshly cooked dal, paneer or a complete home-style thali to get started.",
                    actionLabel = "Browse the menu",
                    onAction = onBrowseMenu,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(pad),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                "YOUR TIFFIN",
                                style = MaterialTheme.typography.labelSmall,
                                letterSpacing = 2.sp,
                                color = rubina.saffronDeep,
                            )
                            Text("Your cart", style = MaterialTheme.typography.displaySmall)
                        }
                        RubinaPill(
                            text = "${ui.cartCount} item${if (ui.cartCount > 1) "s" else ""}",
                            container = rubina.saffronSoft,
                            content = rubina.saffronDeep,
                        )
                    }
                }

                /* Free delivery progress */
                item {
                    val freeAbove = ui.settings.freeDeliveryAboveInr
                    val unlocked = freeAbove > 0 && ui.cartSubtotal >= freeAbove
                    val remaining = (freeAbove - ui.cartSubtotal).coerceAtLeast(0)
                    val frac = if (freeAbove <= 0) 1f else (ui.cartSubtotal.toFloat() / freeAbove.toFloat()).coerceIn(0f, 1f)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (unlocked) rubina.forestSoft else rubina.saffronSoft,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                Icons.Default.DeliveryDining,
                                contentDescription = null,
                                tint = if (unlocked) rubina.forest else rubina.saffronDeep,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    when {
                                        freeAbove <= 0 -> "Simple pricing on delivery"
                                        unlocked -> "You've unlocked free delivery"
                                        remaining > 0 -> "Add ₹$remaining more for free delivery"
                                        else -> "Free delivery on this order"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (unlocked) rubina.forest else rubina.saffronDeep,
                                )
                                if (freeAbove > 0) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        "Free delivery on orders above ₹$freeAbove",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(CircleShape)
                                            .background(
                                                (if (unlocked) rubina.forest else rubina.saffron).copy(alpha = 0.2f),
                                            ),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(frac)
                                                .height(6.dp)
                                                .clip(CircleShape)
                                                .background(if (unlocked) rubina.forest else rubina.saffron),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                /* Items */
                item {
                    RubinaCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp)) {
                        ui.cart.forEachIndexed { idx, entry ->
                            if (idx > 0) RubinaDivider()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                AsyncImage(
                                    model = remember(entry.item.imageUrl) {
                                        ImageRequest.Builder(ctx)
                                            .data(entry.item.imageUrl)
                                            .crossfade(true)
                                            .size(220)
                                            .build()
                                    },
                                    contentDescription = entry.item.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(RoundedCornerShape(14.dp)),
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        VegNonVegBadge(entry.item.isVeg == 1)
                                        Text(
                                            entry.item.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    val meta = buildString {
                                        append(entry.spiceLevel)
                                        if (entry.selectedAddOns.isNotEmpty()) {
                                            append(" · ")
                                            append(entry.selectedAddOns.joinToString(", ") { it.name })
                                        }
                                        if (entry.instructions.isNotBlank()) {
                                            append(" · Note: ")
                                            append(entry.instructions)
                                        }
                                    }
                                    Text(
                                        meta,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = rubina.inkMuted,
                                        maxLines = 2,
                                    )
                                    Text(
                                        "₹${entry.lineTotal}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    QuantityStepper(
                                        quantity = entry.quantity,
                                        onDecrease = { onDecrease(entry.key) },
                                        onIncrease = { onIncrease(entry.key) },
                                    )
                                    IconButton(onClick = { onRemove(entry.key) }, modifier = Modifier.size(30.dp)) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Remove ${entry.item.name}",
                                            tint = rubina.terracotta,
                                            modifier = Modifier.size(17.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                /* Note */
                item {
                    RubinaField(
                        value = ui.cookingNote,
                        onValueChange = onNoteChange,
                        label = "Cooking or delivery note",
                        placeholder = "Ring the bell once, leave at the door…",
                        leadingIcon = Icons.Default.EditNote,
                        singleLine = false,
                        minLines = 2,
                    )
                }

                /* Bill */
                item {
                    RubinaCard {
                        Text("Bill summary", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        SummaryRow("Item subtotal", "₹${ui.cartSubtotal}")
                        SummaryRow(
                            label = "Delivery charge",
                            value = if (ui.deliveryFee == 0) "FREE" else "₹${ui.deliveryFee}",
                            valueColor = if (ui.deliveryFee == 0) rubina.veg else MaterialTheme.colorScheme.onSurface,
                        )
                        RubinaDivider(modifier = Modifier.padding(vertical = 8.dp))
                        SummaryRow(
                            label = "To pay at door",
                            value = "₹${ui.cartTotal}",
                            emphasize = true,
                            valueColor = rubina.saffronDeep,
                        )
                        if (!meetsMin) {
                            Spacer(Modifier.height(8.dp))
                            RubinaErrorBanner("Minimum order is ₹${ui.settings.minOrderInr}. Add ₹${ui.settings.minOrderInr - ui.cartSubtotal} more to checkout.")
                        }
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Checkout                                                           */
/* ------------------------------------------------------------------ */

@Composable
fun CheckoutScreen(
    ui: CustomerUiState,
    userPhone: String,
    onBack: () -> Unit,
    onChangeAddress: () -> Unit,
    onPlaceOrder: () -> Unit,
) {
    val rubina = MaterialTheme.rubina
    val addr = ui.selectedAddress

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            StickyBottomBar(modifier = Modifier.navigationBarsPadding()) {
                RubinaPrimaryButton(
                    text = when {
                        ui.loading -> "Placing your order…"
                        addr == null -> "Select a delivery address"
                        else -> "Place order · ₹${ui.cartTotal}"
                    },
                    onClick = {
                        if (addr == null) onChangeAddress() else onPlaceOrder()
                    },
                    enabled = !ui.loading && ui.cart.isNotEmpty() && addr != null,
                    icon = if (addr != null && !ui.loading) Icons.Default.Check else null,
                )
            }
        },
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad),
        ) {
            BackHeader(
                title = "Checkout",
                subtitle = "ALMOST THERE",
                onBack = onBack,
                trailing = {
                    RubinaPill("COD", container = rubina.forestSoft, content = rubina.forest)
                },
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 6.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                /* Address */
                RubinaCard(modifier = Modifier.clickable { onChangeAddress() }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "DELIVER TO",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.4.sp,
                            color = rubina.inkMuted,
                        )
                        Text(
                            if (addr == null) "Add address" else "Change",
                            style = MaterialTheme.typography.labelMedium,
                            color = rubina.saffronDeep,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    if (addr != null) {
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                color = rubina.saffronSoft,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = rubina.saffronDeep, modifier = Modifier.size(20.dp))
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(addr.label, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${addr.flatNo}, ${addr.area}${if (addr.pincode.isNotBlank()) " ${addr.pincode}" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (addr.landmark.isNotBlank()) {
                                    Text(
                                        "Landmark: ${addr.landmark}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = rubina.inkMuted,
                                    )
                                }
                                if (userPhone.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(userPhone, style = MaterialTheme.typography.labelMedium, color = rubina.inkMuted)
                                }
                            }
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.AddLocationAlt, contentDescription = null, tint = rubina.saffron, modifier = Modifier.size(20.dp))
                            Text(
                                "No address selected yet. Tap to add your delivery address.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                /* Freshly cooked note */
                run {
                    val prep = ui.cart.firstOrNull()?.item?.prepMins ?: 25
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, rubina.hairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = rubina.saffron, modifier = Modifier.size(22.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Arrives in about $prep–${prep + 5} min", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Freshly cooked after you order — no reheated food.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = rubina.inkMuted,
                                )
                            }
                        }
                    }
                }

                /* Order summary */
                RubinaCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Order summary", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${ui.cartCount} item${if (ui.cartCount > 1) "s" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = rubina.inkMuted,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    ui.cart.forEach { entry ->
                        SummaryRow(
                            label = "${entry.quantity}× ${entry.item.name}",
                            value = "₹${entry.lineTotal}",
                        )
                        if (entry.instructions.isNotBlank()) {
                            Text(
                                text = "Note: ${entry.instructions}",
                                style = MaterialTheme.typography.labelSmall,
                                color = rubina.inkMuted,
                                modifier = Modifier.padding(bottom = 2.dp),
                            )
                        }
                    }
                    SummaryRow(
                        label = "Delivery charge",
                        value = if (ui.deliveryFee == 0) "FREE" else "₹${ui.deliveryFee}",
                        valueColor = if (ui.deliveryFee == 0) rubina.veg else MaterialTheme.colorScheme.onSurface,
                    )
                    RubinaDivider(modifier = Modifier.padding(vertical = 8.dp))
                    SummaryRow(
                        label = "Total payable",
                        value = "₹${ui.cartTotal}",
                        emphasize = true,
                        valueColor = rubina.saffronDeep,
                    )
                }

                /* COD */
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = rubina.forestSoft,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(42.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(21.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Cash on delivery", style = MaterialTheme.typography.titleSmall, color = rubina.forestDeep)
                            Text(
                                "Pay ₹${ui.cartTotal} in cash when your meal arrives.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = rubina.forest, modifier = Modifier.size(21.dp))
                    }
                }

                RubinaErrorBanner(ui.error)
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Addresses                                                          */
/* ------------------------------------------------------------------ */

@SuppressLint("MissingPermission")
@Composable
fun AddressesScreen(
    ui: CustomerUiState,
    onBack: () -> Unit,
    onSelect: (AddressDto) -> Unit,
    onDelete: (String) -> Unit,
    onSaveNew: (String, String, String, String, String, Double?, Double?, () -> Unit) -> Unit,
) {
    val rubina = MaterialTheme.rubina
    val context = LocalContext.current
    var showForm by remember { mutableStateOf(ui.addresses.isEmpty()) }
    var flatNo by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var landmark by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("Home") }
    var pinLat by remember { mutableStateOf<Double?>(null) }
    var pinLng by remember { mutableStateOf<Double?>(null) }
    var hasPin by remember { mutableStateOf(false) }
    var pinStatus by remember { mutableStateOf<String?>(null) }
    var mapCenterTrigger by remember { mutableIntStateOf(0) }
    val mapHolder = remember {
        object {
            var map: MapView? = null
            var marker: Marker? = null
            var appliedTrigger: Int = 0
            var initializedColor: Boolean? = null
        }
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDark = MaterialTheme.rubina.isDark
    val pinFill = MaterialTheme.colorScheme.primary.toArgb()

    val fused = remember { LocationServices.getFusedLocationProviderClient(context) }

    fun applyFix(loc: Location) {
        val ageMs = System.currentTimeMillis() - loc.time
        val accuracy = if (loc.hasAccuracy()) loc.accuracy else Float.MAX_VALUE
        if (ageMs > ADDRESS_FIX_MAX_AGE_MS || accuracy > ADDRESS_FIX_MAX_ACCURACY_M) {
            pinStatus = "This GPS fix looks stale or inaccurate " +
                "(${ageMs / 60_000} min old, ±${accuracy.roundToInt()} m). " +
                "Tap the map to drop your pin, or move near a window and try again."
            return
        }
        pinLat = loc.latitude
        pinLng = loc.longitude
        hasPin = true
        pinStatus = "Pin set from GPS (±${accuracy.roundToInt()} m)"
        mapCenterTrigger++
    }

    fun fetchCurrentLocation() {
        pinStatus = "Getting a fresh GPS fix…"
        fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).addOnSuccessListener { loc ->
            if (loc != null) {
                applyFix(loc)
            } else {
                fused.lastLocation.addOnSuccessListener { last ->
                    if (last != null) {
                        applyFix(last)
                    } else {
                        pinStatus = "No GPS fix yet. Tap the map to drop your pin, or try again near a window."
                    }
                }
            }
        }.addOnFailureListener { e ->
            pinStatus = "Could not get location: ${e.message}. Tap the map to drop your pin."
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad),
        ) {
            BackHeader(
                title = if (showForm) "Add an address" else "My addresses",
                subtitle = "DELIVERY",
                onBack = {
                    if (showForm && ui.addresses.isNotEmpty()) showForm = false else onBack()
                },
                trailing = {
                    if (ui.addresses.isNotEmpty() || showForm) {
                        IconCircleButton(
                            icon = if (showForm) Icons.Default.Close else Icons.Default.Add,
                            contentDescription = if (showForm) "Close form" else "Add address",
                            onClick = { showForm = !showForm },
                        )
                    }
                },
            )

            if (!showForm) {
                if (ui.addresses.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyState(
                            icon = Icons.Default.LocationOn,
                            title = "No saved addresses",
                            message = "Add your home or work address so the kitchen knows where to deliver.",
                            actionLabel = "Add new address",
                            onAction = { showForm = true },
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(ui.addresses, key = { it.id }) { addr ->
                            val selected = ui.selectedAddress?.id == addr.id
                            RubinaCard(
                                borderColor = if (selected) rubina.saffron else null,
                                modifier = Modifier.clickable { onSelect(addr); onBack() },
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        RubinaPill(
                                            text = addr.label,
                                            container = rubina.forestSoft,
                                            content = rubina.forest,
                                        )
                                        if (selected) LivePill("Delivering here")
                                    }
                                    IconButton(onClick = { onDelete(addr.id) }, modifier = Modifier.size(34.dp)) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete address",
                                            tint = rubina.terracotta,
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    listOf(addr.flatNo.trim(), addr.area.trim())
                                        .filter { it.isNotBlank() }
                                        .joinToString(", "),
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                if (addr.pincode.isNotBlank() || addr.landmark.isNotBlank()) {
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        listOf(
                                            addr.landmark.takeIf { it.isNotBlank() }?.let { "Landmark: $it" },
                                            addr.pincode.takeIf { it.isNotBlank() },
                                        ).filterNotNull().joinToString(" · "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = rubina.inkMuted,
                                    )
                                }
                            }
                        }
                        item {
                            RubinaOutlinedButton(
                                text = "Add new address",
                                icon = Icons.Default.Add,
                                onClick = { showForm = true },
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(top = 8.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, rubina.hairline, RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                Configuration.getInstance().load(
                                    ctx.applicationContext,
                                    ctx.getSharedPreferences("osmdroid", Context.MODE_PRIVATE),
                                )
                                Configuration.getInstance().userAgentValue = "RUBINA-KITCHEN/1.0 (${ctx.packageName})"
                                MapView(ctx).apply {
                                    setTileSource(TileSourceFactory.MAPNIK)
                                    overlayManager.tilesOverlay.setColorFilter(mapColorFilter(isDark))
                                    mapHolder.initializedColor = isDark
                                    setMultiTouchControls(true)
                                    setTilesScaledToDpi(true)
                                    setUseDataConnection(true)
                                    minZoomLevel = 3.0
                                    maxZoomLevel = 19.0
                                    val startPoint = GeoPoint(
                                        pinLat ?: ui.settings.kitchenLat,
                                        pinLng ?: ui.settings.kitchenLng,
                                    )
                                    controller.setZoom(16.0)
                                    controller.setCenter(startPoint)

                                    val marker = addBadgeMarker(
                                        context = ctx,
                                        point = startPoint,
                                        iconRes = com.rubinakitchen.customer.R.drawable.ic_map_home,
                                        fillColor = pinFill,
                                        sizeDp = 38,
                                        title = "Delivery Pin",
                                    ).apply {
                                        isEnabled = hasPin
                                    }
                                    mapHolder.marker = marker

                                    overlays.add(0, MapEventsOverlay(object : MapEventsReceiver {
                                        override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                                            pinLat = p.latitude
                                            pinLng = p.longitude
                                            hasPin = true
                                            pinStatus = "Pin dropped manually"
                                            marker.position = p
                                            marker.isEnabled = true
                                            invalidate()
                                            return true
                                        }

                                        override fun longPressHelper(p: GeoPoint): Boolean = false
                                    }))
                                    setOnTouchListener { v, event ->
                                        when (event.actionMasked) {
                                            android.view.MotionEvent.ACTION_DOWN,
                                            android.view.MotionEvent.ACTION_MOVE,
                                            -> v.parent?.requestDisallowInterceptTouchEvent(true)
                                            android.view.MotionEvent.ACTION_UP,
                                            android.view.MotionEvent.ACTION_CANCEL,
                                            -> v.parent?.requestDisallowInterceptTouchEvent(false)
                                        }
                                        false
                                    }
                                    mapHolder.map = this
                                    onResume()
                                    // Re-center after layout so osmdroid computes the tile viewport with real pixel bounds.
                                    post {
                                        val p = GeoPoint(
                                            pinLat ?: ui.settings.kitchenLat,
                                            pinLng ?: ui.settings.kitchenLng,
                                        )
                                        controller.setZoom(16.0)
                                        controller.setCenter(p)
                                        mapHolder.marker?.position = p
                                        mapHolder.marker?.isEnabled = hasPin
                                        invalidate()
                                    }
                                }
                            },
                            update = { map ->
                                if (mapHolder.initializedColor != isDark) {
                                    map.overlayManager.tilesOverlay.setColorFilter(mapColorFilter(isDark))
                                    mapHolder.initializedColor = isDark
                                }
                                val point = GeoPoint(
                                    pinLat ?: ui.settings.kitchenLat,
                                    pinLng ?: ui.settings.kitchenLng,
                                )
                                if (mapCenterTrigger != mapHolder.appliedTrigger) {
                                    mapHolder.appliedTrigger = mapCenterTrigger
                                    map.controller.setZoom(16.0)
                                    map.controller.setCenter(point)
                                    map.post {
                                        map.controller.setCenter(point)
                                        map.invalidate()
                                    }
                                }
                                mapHolder.marker?.apply {
                                    position = point
                                    isEnabled = hasPin
                                }
                                map.invalidate()
                            },
                        )

                        // OpenStreetMap attribution.
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.84f),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp),
                        ) {
                            Text(
                                text = "© OpenStreetMap contributors",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }

                    DisposableEffect(lifecycleOwner) {
                        val observer = LifecycleEventObserver { _, event ->
                            when (event) {
                                Lifecycle.Event.ON_RESUME -> mapHolder.map?.onResume()
                                Lifecycle.Event.ON_PAUSE -> mapHolder.map?.onPause()
                                else -> Unit
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose {
                            lifecycleOwner.lifecycle.removeObserver(observer)
                            mapHolder.map?.onDetach()
                            mapHolder.map = null
                            mapHolder.marker = null
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            if (hasPin) "Pin dropped" else "Tap the map or use GPS to drop your pin",
                            style = MaterialTheme.typography.labelMedium,
                            color = rubina.inkMuted,
                            modifier = Modifier.weight(1f),
                        )
                        RubinaSoftButton(
                            text = if (hasPin) "Update GPS" else "Use my location",
                            icon = Icons.Default.MyLocation,
                            tone = SoftTone.Forest,
                            onClick = {
                                val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                if (fine || coarse) {
                                    fetchCurrentLocation()
                                } else {
                                    locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                }
                            },
                        )
                    }
                    if (hasPin && pinLat != null && pinLng != null) {
                        Text(
                            "GPS: ${"%.4f".format(pinLat!!)}, ${"%.4f".format(pinLng!!)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = rubina.inkMuted,
                        )
                    }
                    pinStatus?.let { status ->
                        Text(
                            status,
                            style = MaterialTheme.typography.labelSmall,
                            color = rubina.inkMuted,
                        )
                    }

                    RubinaField(
                        value = flatNo,
                        onValueChange = { flatNo = it },
                        label = "House / flat / floor no.",
                        placeholder = "e.g. 12, Palm Grove Apartments",
                    )
                    RubinaField(
                        value = area,
                        onValueChange = { area = it },
                        label = "Area / street",
                        placeholder = "e.g. 5th Cross, Indiranagar",
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        RubinaField(
                            value = landmark,
                            onValueChange = { landmark = it },
                            label = "Landmark",
                            placeholder = "Near…",
                            modifier = Modifier.weight(1f),
                        )
                        RubinaField(
                            value = pincode,
                            onValueChange = { pincode = it },
                            label = "Pincode",
                            placeholder = "560038",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FieldLabel("Save as")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Home", "Work", "Other").forEach { tag ->
                                RubinaChip(
                                    text = tag,
                                    selected = label == tag,
                                    onClick = { label = tag },
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    if (!hasPin) {
                        Text(
                            "Drop the delivery pin first so the rider can find you.",
                            style = MaterialTheme.typography.labelSmall,
                            color = rubina.terracotta,
                        )
                    }
                    RubinaPrimaryButton(
                        text = "Save address",
                        icon = Icons.Default.Check,
                        enabled = flatNo.isNotBlank() && area.isNotBlank() && hasPin,
                        onClick = {
                            onSaveNew(label, flatNo, area, landmark, pincode, pinLat, pinLng) {
                                showForm = false
                            }
                        },
                    )
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Order placed                                                       */
/* ------------------------------------------------------------------ */

@Composable
fun OrderPlacedScreen(
    orderCode: String,
    totalInr: Int,
    onTrackOrder: () -> Unit,
    onBackHome: () -> Unit,
) {
    val rubina = MaterialTheme.rubina
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad),
        ) {
            Box(
                Modifier
                    .size(280.dp)
                    .offset(x = 170.dp, y = (-90).dp)
                    .clip(CircleShape)
                    .background(rubina.forest.copy(alpha = 0.08f)),
            )
            Box(
                Modifier
                    .size(240.dp)
                    .offset(x = (-100).dp, y = 520.dp)
                    .clip(CircleShape)
                    .background(rubina.saffron.copy(alpha = 0.08f)),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Spacer(Modifier.height(6.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(34.dp),
                        color = rubina.forestSoft,
                        modifier = Modifier.size(104.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = rubina.forest,
                                modifier = Modifier.size(58.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Order placed!",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        "Rubina Kitchen has received your order and will start cooking shortly.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    RubinaCard {
                        SummaryRow("Order number", orderCode)
                        SummaryRow("Estimated arrival", "25–30 min")
                        RubinaDivider(modifier = Modifier.padding(vertical = 8.dp))
                        SummaryRow(
                            label = "Cash on delivery",
                            value = "₹$totalInr",
                            emphasize = true,
                            valueColor = rubina.saffronDeep,
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    RubinaPrimaryButton(
                        text = "Track my order",
                        icon = Icons.Default.DeliveryDining,
                        onClick = onTrackOrder,
                    )
                    RubinaOutlinedButton(
                        text = "Back to home",
                        onClick = onBackHome,
                    )
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Live tracking                                                      */
/* ------------------------------------------------------------------ */

private fun trackingTitle(status: String): String = when (status) {
    "PENDING" -> "Order placed"
    "ACCEPTED" -> "Order confirmed"
    "PREPARING" -> "Cooking fresh"
    "OUT_FOR_DELIVERY" -> "On the way"
    "DELIVERED" -> "Delivered"
    "CANCELLED" -> "Cancelled"
    else -> status.lowercase().replace('_', ' ')
}

private fun trackingSubtitle(order: OrderDto): String = when (order.status) {
    "PENDING" -> "Waiting for the kitchen to confirm your order."
    "ACCEPTED" -> "The kitchen has accepted your order and will start cooking soon."
    "PREPARING" -> "Your meal is being prepared fresh in the kitchen."
    "OUT_FOR_DELIVERY" -> "${order.riderName} is bringing your meal over."
    "DELIVERED" -> "Enjoy your meal! Cash collected at the door."
    "CANCELLED" -> "This order was cancelled. No payment is due."
    else -> ""
}

@Composable
fun OrderTrackingScreen(
    ui: CustomerUiState,
    order: OrderDto,
    onBack: () -> Unit,
    onCallRider: (String) -> Unit,
) {
    val rubina = MaterialTheme.rubina
    val steps = listOf(
        "Placed" to Icons.Default.Check,
        "Cooking" to Icons.Default.Restaurant,
        "On the way" to Icons.Default.TwoWheeler,
        "Delivered" to Icons.Default.Check,
    )
    val activeIdx = when (order.status) {
        "PENDING", "ACCEPTED" -> 0
        "PREPARING" -> 1
        "OUT_FOR_DELIVERY" -> 2
        "DELIVERED" -> 3
        else -> 0
    }
    val riderDistanceKm = if (
        order.status == "OUT_FOR_DELIVERY" &&
        order.riderLat != null &&
        order.riderLng != null &&
        order.lat != null &&
        order.lng != null
    ) {
        haversineKm(order.riderLat!!, order.riderLng!!, order.lat!!, order.lng!!)
    } else {
        null
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { _ ->
        Column(modifier = Modifier.fillMaxSize()) {
            /* -------- Live delivery map -------- */
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
            ) {
                LiveDeliveryMap(
                    status = order.status,
                    riderLat = order.riderLat,
                    riderLng = order.riderLng,
                    destLat = order.lat,
                    destLng = order.lng,
                    kitchenLat = ui.settings.kitchenLat,
                    kitchenLng = ui.settings.kitchenLng,
                    modifier = Modifier.fillMaxSize(),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    IconCircleButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack,
                        container = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        border = false,
                    )
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 6.dp,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = rubina.saffron, modifier = Modifier.size(15.dp))
                                Text(
                                    when (order.status) {
                                        "DELIVERED" -> "Delivered"
                                        "CANCELLED" -> "Cancelled"
                                        "PENDING" -> "Awaiting confirmation"
                                        "ACCEPTED" -> "Confirmed · ~${order.etaMins} min"
                                        "PREPARING" -> "Preparing · ~${order.etaMins} min"
                                        "OUT_FOR_DELIVERY" -> "Arriving in ${order.etaMins} min"
                                        else -> "Updating status"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                        if (
                            order.status == "OUT_FOR_DELIVERY" &&
                            order.riderLat != null &&
                            order.riderLng != null
                        ) {
                            LiveLocationChip(distanceKm = riderDistanceKm)
                        }
                    }
                }
            }

            /* -------- Sheet -------- */
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .offset(y = (-26).dp)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(width = 40.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(rubina.hairline),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "ORDER ${order.orderCode}",
                            fontFamily = MonoFont,
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.2.sp,
                            color = rubina.inkMuted,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            trackingTitle(order.status),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            trackingSubtitle(order),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    RubinaPill("COD ₹${order.totalInr}", container = rubina.forestSoft, content = rubina.forest)
                }

                /* Steps */
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    steps.forEachIndexed { idx, pair ->
                        val (label, icon) = pair
                        val done = idx <= activeIdx
                        val current = idx == activeIdx && order.status != "CANCELLED"
                        val last = idx == steps.lastIndex
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(2.dp)
                                        .background(
                                            if (idx == 0) Color.Transparent
                                            else if (idx <= activeIdx) rubina.forest else rubina.hairline,
                                        ),
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = when {
                                        current -> rubina.saffron
                                        done -> rubina.forest
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    contentColor = when {
                                        current || done -> MaterialTheme.colorScheme.onPrimary
                                        else -> rubina.inkMuted
                                    },
                                    border = if (!done && !current) BorderStroke(1.5.dp, rubina.hairline) else null,
                                    modifier = Modifier.size(30.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            if (done && !current) Icons.Default.Check else icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp),
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(2.dp)
                                        .background(
                                            if (last) Color.Transparent
                                            else if (idx < activeIdx) rubina.forest else rubina.hairline,
                                        ),
                                )
                            }
                            Spacer(Modifier.height(7.dp))
                            Text(
                                label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (done) MaterialTheme.colorScheme.onSurface else rubina.inkMuted,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                            )
                        }
                    }
                }

                /* Rider — show only once the order is actually out for delivery */
                if (order.status == "OUT_FOR_DELIVERY" && order.riderName.isNotBlank()) {
                    RubinaCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            AvatarBadge(
                                name = order.riderName,
                                size = 46.dp,
                                container = rubina.saffronSoft,
                                content = rubina.saffronDeep,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(order.riderName, style = MaterialTheme.typography.titleSmall)
                                Text("Delivery partner", style = MaterialTheme.typography.labelSmall, color = rubina.inkMuted)
                            }
                            Surface(
                                onClick = { onCallRider(order.riderPhone) },
                                enabled = order.riderPhone.isNotBlank(),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(42.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Call, contentDescription = "Call ${order.riderName}", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                /* Mini order */
                RubinaCard {
                    Text("Order summary", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    order.items.forEach { item ->
                        SummaryRow(
                            label = "${item.quantity}× ${item.nameSnapshot}",
                            value = "₹${item.unitPriceInr * item.quantity}",
                        )
                    }
                    RubinaDivider(modifier = Modifier.padding(vertical = 8.dp))
                    SummaryRow(
                        label = "Total · Cash on delivery",
                        value = "₹${order.totalInr}",
                        emphasize = true,
                        valueColor = rubina.saffronDeep,
                    )
                }

                /* Address */
                RubinaCard {
                    Text("Delivery address", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        order.addressSnapshot,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Order details                                                      */
/* ------------------------------------------------------------------ */

@Composable
fun OrderDetailsScreen(
    order: OrderDto,
    kitchenPhone: String,
    onBack: () -> Unit,
    onCancelOrder: () -> Unit,
    onCallKitchen: (String) -> Unit,
) {
    val rubina = MaterialTheme.rubina
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad),
        ) {
            BackHeader(
                title = "Order details",
                subtitle = order.orderCode,
                onBack = onBack,
                trailing = { OrderStatusPill(order.status) },
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 6.dp, bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    "Placed ${prettyOrderTime(order.createdAt)} · Cash on delivery",
                    style = MaterialTheme.typography.labelSmall,
                    color = rubina.inkMuted,
                )

                RubinaCard {
                    Text("Items ordered", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    order.items.forEach { item ->
                        SummaryRow(
                            label = "${item.quantity}× ${item.nameSnapshot}",
                            value = "₹${item.unitPriceInr * item.quantity}",
                        )
                    }
                    RubinaDivider(modifier = Modifier.padding(vertical = 8.dp))
                    SummaryRow("Item subtotal", "₹${order.subtotalInr}")
                    SummaryRow(
                        label = "Delivery charge",
                        value = if (order.deliveryFeeInr == 0) "FREE" else "₹${order.deliveryFeeInr}",
                        valueColor = if (order.deliveryFeeInr == 0) rubina.veg else MaterialTheme.colorScheme.onSurface,
                    )
                    RubinaDivider(modifier = Modifier.padding(vertical = 8.dp))
                    SummaryRow(
                        label = "Total · Cash on delivery",
                        value = "₹${order.totalInr}",
                        emphasize = true,
                        valueColor = rubina.saffronDeep,
                    )
                }

                RubinaCard {
                    Text("Delivery address", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        order.addressSnapshot,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (order.cookingNote.isNotBlank()) {
                        RubinaDivider(modifier = Modifier.padding(vertical = 10.dp))
                        Text("Cooking note", style = MaterialTheme.typography.labelSmall, color = rubina.inkMuted)
                        Spacer(Modifier.height(3.dp))
                        Text(order.cookingNote, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                if (order.status == "PENDING") {
                    RubinaPrimaryButton(
                        text = "Cancel order",
                        icon = Icons.Default.Close,
                        onClick = onCancelOrder,
                        container = rubina.terracottaSoft,
                        content = rubina.terracotta,
                    )
                }
                RubinaOutlinedButton(
                    text = "Need help? Call the kitchen",
                    icon = Icons.Default.Call,
                    onClick = { onCallKitchen(kitchenPhone) },
                )
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Favorites                                                          */
/* ------------------------------------------------------------------ */

@Composable
fun FavoritesScreen(
    ui: CustomerUiState,
    onBack: () -> Unit,
    onOpenItem: (MenuItemDto) -> Unit,
    onAdd: (MenuItemDto) -> Unit,
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad),
        ) {
            BackHeader(
                title = "Favourites",
                subtitle = "${ui.favorites.size} SAVED DISH${if (ui.favorites.size == 1) "" else "ES"}",
                onBack = onBack,
            )
            if (ui.favorites.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(
                        icon = Icons.Default.Favorite,
                        title = "No favourites yet",
                        message = "Tap the heart on any dish to save it here for next time.",
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(ui.favorites, key = { it.id }) { item ->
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
