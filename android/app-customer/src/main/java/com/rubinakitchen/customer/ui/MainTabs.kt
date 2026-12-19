package com.rubinakitchen.customer.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.rubinakitchen.customer.CustomerUiState
import com.rubinakitchen.design.AvatarBadge
import com.rubinakitchen.design.BackHeader
import com.rubinakitchen.design.ChipRow
import com.rubinakitchen.design.EmptyState
import com.rubinakitchen.design.IconCircleButton
import com.rubinakitchen.design.LivePill
import com.rubinakitchen.design.LoadingBlock
import com.rubinakitchen.design.MenuRowSkeleton
import com.rubinakitchen.design.MonoFont
import com.rubinakitchen.design.OrderStatusPill
import com.rubinakitchen.design.PillTabs
import com.rubinakitchen.design.QuantityStepper
import com.rubinakitchen.design.RubinaCard
import com.rubinakitchen.design.RubinaChip
import com.rubinakitchen.design.RubinaDivider
import com.rubinakitchen.design.RubinaErrorBanner
import com.rubinakitchen.design.RubinaField
import com.rubinakitchen.design.RubinaFonts
import com.rubinakitchen.design.RubinaPill
import com.rubinakitchen.design.RubinaPrimaryButton
import com.rubinakitchen.design.RubinaSoftButton
import com.rubinakitchen.design.SectionTitle
import com.rubinakitchen.design.SoftTone
import com.rubinakitchen.design.ThemeToggleChip
import com.rubinakitchen.design.VegNonVegBadge
import com.rubinakitchen.design.rubina
import com.rubinakitchen.network.MenuItemDto
import com.rubinakitchen.network.OrderDto
import com.rubinakitchen.network.UserDto

/* ------------------------------------------------------------------ */
/*  Bottom navigation                                                  */
/* ------------------------------------------------------------------ */

@Composable
fun CustomerBottomNav(
    currentRoute: String,
    cartCount: Int,
    onNavigate: (String) -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.rubina.hairline),
        shadowElevation = 0.dp,
    ) {
        Row(modifier = Modifier.padding(5.dp), verticalAlignment = Alignment.CenterVertically) {
            NavItem("Home", Icons.Default.Home, currentRoute == "home") { onNavigate("home") }
            NavItem("Orders", Icons.Default.ReceiptLong, currentRoute == "orders") { onNavigate("orders") }
            NavItem("Cart", Icons.Default.ShoppingBag, currentRoute == "cart", badge = cartCount) { onNavigate("cart") }
            NavItem("Profile", Icons.Default.Person, currentRoute == "profile") { onNavigate("profile") }
        }
    }
}

@Composable
private fun RowScope.NavItem(
    label: String,
    icon: ImageVector,
    active: Boolean,
    badge: Int = 0,
    onClick: () -> Unit,
) {
    val rubina = MaterialTheme.rubina
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.weight(1f),
        shape = CircleShape,
        color = if (active) cs.primary else Color.Transparent,
        contentColor = if (active) cs.onPrimary else rubina.inkMuted,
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
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 8.sp,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                }
            }
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Home                                                               */
/* ------------------------------------------------------------------ */

@Composable
fun HomeScreen(
    ui: CustomerUiState,
    user: UserDto?,
    isDark: Boolean,
    onToggleDark: () -> Unit,
    onRetryMenu: () -> Unit,
    onOpenAddresses: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenMenu: (String?) -> Unit,
    onOpenItem: (MenuItemDto) -> Unit,
    onQuickAdd: (MenuItemDto) -> Unit,
    onNavigateTab: (String) -> Unit,
) {
    LaunchedEffect(Unit) {
        if (ui.menuItems.isEmpty() && !ui.menuLoading) {
            onRetryMenu()
        }
    }
    val rubina = MaterialTheme.rubina
    val firstName = user?.name?.trim()?.split(" ")?.firstOrNull()?.takeIf { it.isNotBlank() } ?: "Guest"
    val special = ui.menuItems.firstOrNull { it.isSpecial == 1 } ?: ui.menuItems.firstOrNull()
    val popular = ui.menuItems.filter { it.id != special?.id }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { CustomerBottomNav("home", ui.cartCount, onNavigateTab) },
    ) { pad ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad),
            contentPadding = PaddingValues(top = 10.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            /* ---------- Greeting + location + search ---------- */
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "GHAR JAISA KHANA",
                                style = MaterialTheme.typography.labelSmall,
                                letterSpacing = 2.sp,
                                color = rubina.saffronDeep,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Welcome,\n$firstName",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            AvatarBadge(name = firstName, size = 46.dp)
                            ThemeToggleChip(isDark = isDark, onToggle = onToggleDark)
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenAddresses() }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = rubina.saffron, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                val area = ui.selectedAddress?.area?.trim()?.takeIf { it.isNotBlank() } ?: ui.settings.areaName.trim()
                                Text(
                                    area,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    ui.selectedAddress?.let { "${it.label.trim()} · ${it.flatNo.trim()}" }
                                        ?: "Set delivery address · ${ui.settings.deliveryRadiusKm} km radius",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = rubina.inkMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = rubina.inkMuted, modifier = Modifier.size(18.dp))
                        }
                        if (ui.settings.isOpen == 1) {
                            LivePill("Open now")
                        } else {
                            RubinaPill("Closed", container = rubina.terracottaSoft, content = rubina.terracotta)
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Surface(
                        onClick = onOpenSearch,
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, rubina.hairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, end = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = rubina.inkMuted, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(9.dp))
                            Text(
                                "Search dal tadka, thali, roti…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = rubina.inkMuted,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                shape = RoundedCornerShape(11.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            /* ---------- Loading / error ---------- */
            if (ui.menuLoading && ui.menuItems.isEmpty()) {
                items(3) { idx ->
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        if (idx == 0) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SkeletonHero()
                                Spacer(Modifier.height(4.dp))
                                MenuRowSkeleton()
                            }
                        } else {
                            MenuRowSkeleton()
                        }
                    }
                }
            } else if (ui.menuError != null && ui.menuItems.isEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        RubinaCard {
                            EmptyState(
                                icon = Icons.Default.Restaurant,
                                title = "Menu is taking a break",
                                message = ui.menuError ?: "Could not load the menu. Check your connection and try again.",
                                actionLabel = "Try again",
                                onAction = onRetryMenu,
                            )
                        }
                    }
                }
            }

            /* ---------- Today's special ---------- */
            if (special != null) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        SectionTitle(
                            title = "Today's special",
                            actionLabel = "Full menu",
                            onAction = { onOpenMenu(null) },
                        )
                        Spacer(Modifier.height(12.dp))
                        HeroSpecialCard(
                            item = special,
                            onClick = { onOpenItem(special) },
                            onAdd = { onQuickAdd(special) },
                        )
                    }
                }
            }

            /* ---------- Categories ---------- */
            if (ui.categories.isNotEmpty()) {
                item {
                    ChipRow {
                        ui.categories.forEach { cat ->
                            RubinaChip(
                                text = cat.name,
                                selected = false,
                                onClick = { onOpenMenu(cat.id) },
                            )
                        }
                    }
                }
            }

            /* ---------- Popular list ---------- */
            if (popular.isNotEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        SectionTitle(
                            title = "Popular near you",
                            actionLabel = "See all",
                            onAction = { onOpenMenu(null) },
                        )
                    }
                }
                items(popular, key = { it.id }) { item ->
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        MenuItemRowCard(
                            item = item,
                            cartQty = ui.cart.filter { it.item.id == item.id }.sumOf { it.quantity },
                            onClick = { onOpenItem(item) },
                            onAdd = { onQuickAdd(item) },
                        )
                    }
                }
            }

            if (!ui.menuLoading && ui.menuError == null && ui.menuItems.isEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        EmptyState(
                            icon = Icons.Default.Restaurant,
                            title = "Fresh menu coming soon",
                            message = "The kitchen is updating today's dishes. Pull back in a little while.",
                            actionLabel = "Refresh",
                            onAction = onRetryMenu,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SkeletonHero() {
    com.rubinakitchen.design.SkeletonBox(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        corner = 26.dp,
    )
}

@Composable
private fun HeroSpecialCard(
    item: MenuItemDto,
    onClick: () -> Unit,
    onAdd: () -> Unit,
) {
    val rubina = MaterialTheme.rubina
    val ctx = LocalContext.current
    val inStock = item.inStock == 1
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(208.dp)
            .clip(RoundedCornerShape(26.dp))
            .clickable { onClick() },
    ) {
        AsyncImage(
            model = remember(item.imageUrl) {
                ImageRequest.Builder(ctx)
                    .data(item.imageUrl)
                    .crossfade(true)
                    .size(900)
                    .build()
            },
            contentDescription = item.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Bottom scrim for legible text
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.42f to Color(0x330A0A0A),
                        1f to Color(0xE00A0A0A),
                    ),
                ),
        )
        // Top badge
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = rubina.saffron, modifier = Modifier.size(14.dp))
                Text(
                    item.specialNote.ifBlank { "Chef's pick" },
                    style = MaterialTheme.typography.labelSmall,
                    color = rubina.forest,
                )
            }
        }
        if (!inStock) {
            RubinaPill(
                "Sold out",
                container = Color(0xE6FFFFFF),
                content = rubina.terracotta,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
            )
        }
        // Bottom text
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, end = 86.dp, bottom = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                VegNonVegBadge(isVeg = item.isVeg == 1)
                Text(
                    "TODAY'S SPECIAL",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.6.sp,
                    color = Color.White.copy(alpha = 0.82f),
                )
            }
            Spacer(Modifier.height(5.dp))
            Text(
                item.name,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(14.dp))
                Text(
                    "${item.prepMins}–${item.prepMins + 5} min · ₹${item.priceInr}",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFont, fontFeatureSettings = "tnum"),
                    color = Color.White.copy(alpha = 0.95f),
                )
            }
        }
        // Quick add
        Surface(
            onClick = onAdd,
            enabled = inStock,
            shape = CircleShape,
            color = if (inStock) rubina.saffron else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (inStock) MaterialTheme.colorScheme.onPrimary else rubina.inkMuted,
            shadowElevation = 0.dp,
            border = if (inStock) null else BorderStroke(1.dp, rubina.hairline),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(14.dp)
                .size(48.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Add, contentDescription = "Add ${item.name}", modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Composable
fun MenuItemRowCard(
    item: MenuItemDto,
    cartQty: Int,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    onDecrease: (() -> Unit)? = null,
) {
    val rubina = MaterialTheme.rubina
    val ctx = LocalContext.current
    val inStock = item.inStock == 1
    val totalQty = cartQty + (if (onDecrease != null) 0 else 0)
    RubinaCard(
        contentPadding = PaddingValues(11.dp),
        modifier = Modifier
            .alpha(if (inStock) 1f else 0.62f)
            .clickable(enabled = inStock) { onClick() },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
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
                    .size(88.dp)
                    .clip(RoundedCornerShape(16.dp)),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VegNonVegBadge(item.isVeg == 1)
                    Text(
                        item.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
                Text(
                    if (inStock) item.description else item.stockNote.ifBlank { "Fresh batch coming soon" },
                    style = MaterialTheme.typography.bodySmall,
                    color = rubina.inkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "₹${item.priceInr}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    when {
                        !inStock -> RubinaPill("Sold out")
                        cartQty > 0 && onDecrease != null -> QuantityStepper(
                            quantity = cartQty,
                            onDecrease = onDecrease,
                            onIncrease = onAdd,
                        )
                        else -> RubinaSoftButton(
                            text = if (totalQty > 0) "Add · $totalQty" else "Add",
                            icon = Icons.Default.Add,
                            onClick = onAdd,
                            tone = SoftTone.Saffron,
                        )
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Menu                                                               */
/* ------------------------------------------------------------------ */

@Composable
fun MenuScreen(
    ui: CustomerUiState,
    initialCategoryId: String?,
    onBack: () -> Unit,
    onRetryMenu: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenItem: (MenuItemDto) -> Unit,
    onAdd: (MenuItemDto) -> Unit,
    onDecreaseItem: (MenuItemDto) -> Unit,
    onOpenCart: () -> Unit,
) {
    LaunchedEffect(Unit) {
        if (ui.menuItems.isEmpty() && !ui.menuLoading) {
            onRetryMenu()
        }
    }
    val rubina = MaterialTheme.rubina
    var selectedCatId by remember { mutableStateOf(initialCategoryId) }
    val filtered = if (selectedCatId == null) ui.menuItems else ui.menuItems.filter { it.categoryId == selectedCatId }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (ui.cartCount > 0) {
                Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 14.dp)) {
                    Surface(
                        onClick = onOpenCart,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(20.dp))
                                Text(
                                    "${ui.cartCount} item${if (ui.cartCount > 1) "s" else ""}  ·  ₹${ui.cartSubtotal}",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("View cart", style = MaterialTheme.typography.labelLarge)
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }
            }
        },
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad),
        ) {
            BackHeader(
                title = "Our menu",
                subtitle = "RUBINA KITCHEN",
                onBack = onBack,
                trailing = {
                    IconCircleButton(
                        icon = Icons.Default.Search,
                        contentDescription = "Search",
                        onClick = onOpenSearch,
                    )
                },
            )
            Spacer(Modifier.height(6.dp))
            ChipRow {
                RubinaChip(text = "All", selected = selectedCatId == null, onClick = { selectedCatId = null })
                ui.categories.forEach { cat ->
                    RubinaChip(
                        text = cat.name,
                        selected = selectedCatId == cat.id,
                        onClick = { selectedCatId = cat.id },
                    )
                }
            }
            Spacer(Modifier.height(10.dp))

            val menuListModifier = Modifier
                .fillMaxWidth()
                .weight(1f)

            when {
                ui.menuLoading && ui.menuItems.isEmpty() -> {
                    Column(
                        modifier = menuListModifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Spacer(Modifier.height(4.dp))
                        MenuRowSkeleton()
                        MenuRowSkeleton()
                        MenuRowSkeleton()
                        LoadingBlock(message = "Loading today's menu…")
                    }
                }

                ui.menuError != null && ui.menuItems.isEmpty() -> {
                    Box(modifier = menuListModifier.padding(20.dp), contentAlignment = Alignment.Center) {
                        RubinaCard {
                            EmptyState(
                                icon = Icons.Default.Restaurant,
                                title = "Couldn't load the menu",
                                message = ui.menuError ?: "Please check your connection.",
                                actionLabel = "Try again",
                                onAction = onRetryMenu,
                            )
                        }
                    }
                }

                filtered.isEmpty() -> {
                    Box(modifier = menuListModifier.padding(20.dp), contentAlignment = Alignment.Center) {
                        EmptyState(
                            icon = Icons.Default.Restaurant,
                            title = "Nothing here yet",
                            message = "No dishes in this category right now. Try another one.",
                            actionLabel = "Show all",
                            onAction = { selectedCatId = null },
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = menuListModifier,
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(filtered, key = { it.id }) { item ->
                            MenuItemRowCard(
                                item = item,
                                cartQty = ui.cart.filter { it.item.id == item.id }.sumOf { it.quantity },
                                onClick = { onOpenItem(item) },
                                onAdd = { onAdd(item) },
                                onDecrease = { onDecreaseItem(item) },
                            )
                        }
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Search                                                             */
/* ------------------------------------------------------------------ */

@Composable
fun SearchScreen(
    ui: CustomerUiState,
    onBack: () -> Unit,
    onSearchCommitted: (String) -> Unit,
    onOpenItem: (MenuItemDto) -> Unit,
    onAdd: (MenuItemDto) -> Unit,
) {
    val rubina = MaterialTheme.rubina
    var query by remember { mutableStateOf("") }
    var onlyVeg by remember { mutableStateOf(false) }
    var onlyNonVeg by remember { mutableStateOf(false) }
    var under150 by remember { mutableStateOf(false) }

    val results = ui.menuItems.filter { item ->
        val matchesQ = query.isBlank() || item.name.contains(query, true) || item.description.contains(query, true)
        val matchesVeg = (!onlyVeg && !onlyNonVeg) || (onlyVeg && item.isVeg == 1) || (onlyNonVeg && item.isVeg == 0)
        val matchesPrice = !under150 || item.priceInr <= 150
        matchesQ && matchesVeg && matchesPrice
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad),
        ) {
            BackHeader(title = "Search menu", subtitle = "FIND YOUR DISH", onBack = onBack)
            Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RubinaField(
                    value = query,
                    onValueChange = {
                        query = it
                        if (it.length >= 3) onSearchCommitted(it)
                    },
                    label = "Search dishes",
                    placeholder = "Dal tadka, thali, roti…",
                    leadingIcon = Icons.Default.Search,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RubinaChip(text = "Veg", selected = onlyVeg, onClick = { onlyVeg = !onlyVeg; if (onlyVeg) onlyNonVeg = false })
                    RubinaChip(text = "Non-veg", selected = onlyNonVeg, onClick = { onlyNonVeg = !onlyNonVeg; if (onlyNonVeg) onlyVeg = false })
                    RubinaChip(text = "Under ₹150", selected = under150, onClick = { under150 = !under150 })
                }
                if (ui.recentSearches.isNotEmpty() && query.isBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "RECENT SEARCHES",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.6.sp,
                        color = rubina.inkMuted,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ui.recentSearches.forEach { term ->
                            Surface(
                                onClick = { query = term },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, rubina.hairline),
                            ) {
                                Text(
                                    term,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = rubina.inkMuted,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (results.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                    EmptyState(
                        icon = Icons.Default.Search,
                        title = "No dishes found",
                        message = "Try clearing your filters or searching for another dish.",
                        actionLabel = "Clear filters",
                        onAction = { query = ""; onlyVeg = false; onlyNonVeg = false; under150 = false },
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Text(
                            "${results.size} DISH${if (results.size == 1) "" else "ES"} FOUND",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.6.sp,
                            color = rubina.inkMuted,
                        )
                    }
                    items(results, key = { it.id }) { item ->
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

/* ------------------------------------------------------------------ */
/*  My orders                                                          */
/* ------------------------------------------------------------------ */

@Composable
fun MyOrdersScreen(
    ui: CustomerUiState,
    onRefreshOrders: () -> Unit,
    onTrackOrder: (OrderDto) -> Unit,
    onOpenOrderDetails: (OrderDto) -> Unit,
    onReorder: (OrderDto) -> Unit,
    onNavigateTab: (String) -> Unit,
) {
    LaunchedEffect(Unit) {
        while (true) {
            onRefreshOrders()
            kotlinx.coroutines.delay(10_000)
        }
    }
    val rubina = MaterialTheme.rubina
    var tab by remember { mutableIntStateOf(0) }
    val ongoing = ui.orders.filter { it.status !in listOf("DELIVERED", "CANCELLED") }
    val past = ui.orders.filter { it.status in listOf("DELIVERED", "CANCELLED") }
    val shown = if (tab == 0) ongoing else past

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { CustomerBottomNav("orders", ui.cartCount, onNavigateTab) },
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        "GHAR JAISA KHANA",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 2.sp,
                        color = rubina.saffronDeep,
                    )
                    Text(
                        "My orders",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                IconCircleButton(
                    icon = Icons.Default.Refresh,
                    contentDescription = "Refresh orders",
                    onClick = onRefreshOrders,
                )
            }

            PillTabs(
                tabs = listOf("Ongoing · ${ongoing.size}", "Past · ${past.size}"),
                selectedIndex = tab,
                onSelect = { tab = it },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            )

            if (shown.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(
                        icon = Icons.Default.ReceiptLong,
                        title = if (tab == 0) "No ongoing orders" else "No past orders yet",
                        message = if (tab == 0) {
                            "When you place an order, you can follow it live right here — from the kitchen to your door."
                        } else {
                            "Your delivered meals will appear here so you can reorder your favourites in one tap."
                        },
                        actionLabel = if (tab == 0) "Browse menu" else null,
                        onAction = if (tab == 0) ({ onNavigateTab("home") }) else null,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(shown, key = { it.id }) { ord ->
                        OrderCard(
                            ord = ord,
                            isOngoing = ord.status !in listOf("DELIVERED", "CANCELLED"),
                            onClick = { onOpenOrderDetails(ord) },
                            onTrack = { onTrackOrder(ord) },
                            onReorder = { onReorder(ord) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderCard(
    ord: OrderDto,
    isOngoing: Boolean,
    onClick: () -> Unit,
    onTrack: () -> Unit,
    onReorder: () -> Unit,
) {
    val rubina = MaterialTheme.rubina
    RubinaCard(modifier = Modifier.clickable { onClick() }) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${ord.orderCode}  ·  ${prettyOrderTime(ord.createdAt)}",
                    fontFamily = MonoFont,
                    style = MaterialTheme.typography.labelSmall,
                    color = rubina.inkMuted,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    ord.items.joinToString(", ") { "${it.quantity}× ${it.nameSnapshot}" },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            OrderStatusPill(ord.status)
        }
        Spacer(Modifier.height(12.dp))
        RubinaDivider()
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("₹${ord.totalInr}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("· COD", style = MaterialTheme.typography.labelSmall, color = rubina.inkMuted, modifier = Modifier.padding(bottom = 3.dp))
            }
            if (isOngoing) {
                Surface(
                    onClick = onTrack,
                    shape = RoundedCornerShape(12.dp),
                    color = rubina.saffron,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Text(
                        "Track order",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
                    )
                }
            } else {
                Surface(
                    onClick = onReorder,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.5.dp, rubina.hairline),
                ) {
                    Text(
                        "Reorder",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

/** Turns "2026-12-19 14:12:00" (or ISO) into "19 Dec, 2:12 PM" without external deps. */
internal fun prettyOrderTime(raw: String): String {
    if (raw.length < 16) return raw
    return try {
        val date = raw.substring(0, 10)
        val time = raw.substring(11, 16)
        val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val y = date.substring(0, 4)
        val m = date.substring(5, 7).toInt()
        val d = date.substring(8, 10).toInt()
        val hh = time.substring(0, 2).toInt()
        val mm = time.substring(3, 5)
        val ampm = if (hh >= 12) "PM" else "AM"
        val h12 = when {
            hh % 12 == 0 -> 12
            else -> hh % 12
        }
        val datePart = if (y == "2026" || y.isNotBlank()) "$d ${months[(m - 1).coerceIn(0, 11)]}" else "$d ${months[(m - 1).coerceIn(0, 11)]}"
        "$datePart, $h12:$mm $ampm"
    } catch (e: Exception) {
        raw.take(16)
    }
}

/* ------------------------------------------------------------------ */
/*  Profile                                                            */
/* ------------------------------------------------------------------ */

@Composable
fun ProfileScreen(
    ui: CustomerUiState,
    user: UserDto?,
    isDark: Boolean,
    onToggleDark: () -> Unit,
    onUpdateName: (String) -> Unit,
    onOpenAddresses: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenFavorites: () -> Unit,
    onCallKitchen: (String) -> Unit,
    onLogout: () -> Unit,
    onNavigateTab: (String) -> Unit,
) {
    val rubina = MaterialTheme.rubina
    val context = LocalContext.current
    var editingName by remember { mutableStateOf(false) }
    var newName by remember(user) { mutableStateOf(user?.name ?: "") }
    var showAbout by remember { mutableStateOf(false) }

    if (editingName) {
        AlertDialog(
            onDismissRequest = { editingName = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Edit name", style = MaterialTheme.typography.headlineSmall) },
            text = {
                RubinaField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = "Full name",
                    placeholder = "e.g. Priya Sharma",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank()) onUpdateName(newName.trim())
                        editingName = false
                    },
                    shape = RoundedCornerShape(12.dp),
                ) { Text("Save", style = MaterialTheme.typography.labelMedium) }
            },
            dismissButton = {
                TextButton(onClick = { editingName = false }) {
                    Text("Cancel", style = MaterialTheme.typography.labelMedium, color = rubina.inkMuted)
                }
            },
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(ui.settings.kitchenName, style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(ui.settings.tagline, style = MaterialTheme.typography.titleSmall, color = rubina.saffronDeep)
                    Text(
                        "Home-cooked Indian meals made fresh daily in ${ui.settings.areaName}. Delivered within ${ui.settings.deliveryRadiusKm} km, paid in cash at your door.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showAbout = false }, shape = RoundedCornerShape(12.dp)) {
                    Text("Close", style = MaterialTheme.typography.labelMedium)
                }
            },
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { CustomerBottomNav("profile", ui.cartCount, onNavigateTab) },
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        "YOUR ACCOUNT",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 2.sp,
                        color = rubina.saffronDeep,
                    )
                    Text(
                        "Profile",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                ThemeToggleChip(isDark = isDark, onToggle = onToggleDark)
            }

            RubinaCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    AvatarBadge(name = user?.name ?: "R", size = 58.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user?.name ?: "Guest", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            user?.phone ?: "Not signed in",
                            style = MaterialTheme.typography.bodySmall,
                            color = rubina.inkMuted,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "${ui.orders.size} order${if (ui.orders.size == 1) "" else "s"} placed",
                            style = MaterialTheme.typography.labelSmall,
                            color = rubina.veg,
                        )
                    }
                    IconCircleButton(
                        icon = Icons.Default.Edit,
                        contentDescription = "Edit profile",
                        onClick = { editingName = true },
                        size = 38.dp,
                        iconSize = 17.dp,
                        container = rubina.saffronSoft,
                        tint = rubina.saffronDeep,
                        border = false,
                    )
                }
            }

            RubinaCard(contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) {
                ProfileRow(Icons.Default.LocationOn, "My addresses", onClick = onOpenAddresses)
                ProfileRow(Icons.Default.ReceiptLong, "My orders", onClick = onOpenOrders)
                ProfileRow(Icons.Default.Favorite, "Favourites (${ui.favorites.size})", onClick = onOpenFavorites)
                ProfileRow(Icons.Default.Storefront, "About Rubina Kitchen", onClick = { showAbout = true })
                ProfileRow(Icons.Default.Call, "Call the kitchen", onClick = { onCallKitchen(ui.settings.kitchenPhone) })
            }

            RubinaCard(contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(38.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = rubina.saffronDeep, modifier = Modifier.size(18.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Dark mode", style = MaterialTheme.typography.titleSmall)
                        Text(
                            if (isDark) "On" else "Off · follows your phone by default",
                            style = MaterialTheme.typography.labelSmall,
                            color = rubina.inkMuted,
                        )
                    }
                    Switch(checked = isDark, onCheckedChange = { onToggleDark() })
                }
                ProfileRow(
                    icon = Icons.Default.Notifications,
                    label = "Notification settings",
                    onClick = {
                        runCatching {
                            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            context.startActivity(intent)
                        }
                    },
                )
            }

            RubinaPrimaryButton(
                text = "Log out",
                icon = Icons.AutoMirrored.Filled.Logout,
                onClick = onLogout,
                container = rubina.terracottaSoft,
                content = rubina.terracotta,
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ProfileRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val rubina = MaterialTheme.rubina
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(38.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = rubina.saffronDeep, modifier = Modifier.size(18.dp))
            }
        }
        Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = rubina.inkMuted, modifier = Modifier.size(19.dp))
    }
}
