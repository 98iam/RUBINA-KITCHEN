package com.rubinakitchen.customer.ui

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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.rubinakitchen.customer.CustomerUiState
import com.rubinakitchen.design.BackHeader
import com.rubinakitchen.design.MonoFont
import com.rubinakitchen.design.QuantityStepper
import com.rubinakitchen.design.RubinaCard
import com.rubinakitchen.design.RubinaColors
import com.rubinakitchen.design.ThemeToggleChip
import com.rubinakitchen.design.VegNonVegBadge
import com.rubinakitchen.network.MenuItemDto
import com.rubinakitchen.network.OrderDto
import com.rubinakitchen.network.UserDto

@Composable
fun CustomerBottomNav(
    currentRoute: String,
    cartCount: Int,
    onNavigate: (String) -> Unit,
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
        NavigationBarItem(
            selected = currentRoute == "home",
            onClick = { onNavigate("home") },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") },
        )
        NavigationBarItem(
            selected = currentRoute == "orders",
            onClick = { onNavigate("orders") },
            icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Orders") },
            label = { Text("Orders") },
        )
        NavigationBarItem(
            selected = currentRoute == "cart",
            onClick = { onNavigate("cart") },
            icon = {
                BadgedBox(badge = { if (cartCount > 0) Badge { Text("$cartCount") } }) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = "Cart")
                }
            },
            label = { Text("Cart") },
        )
        NavigationBarItem(
            selected = currentRoute == "profile",
            onClick = { onNavigate("profile") },
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") },
        )
    }
}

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
    val special = ui.menuItems.firstOrNull { it.isSpecial == 1 } ?: ui.menuItems.firstOrNull()
    val popular = ui.menuItems.filter { it.id != special?.id }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { CustomerBottomNav("home", ui.cartCount, onNavigateTab) },
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Image(
                                painter = painterResource(com.rubinakitchen.design.R.drawable.ic_rubina_logo),
                                contentDescription = "RUBINA KITCHEN",
                                modifier = Modifier.size(28.dp).clip(RoundedCornerShape(6.dp)),
                            )
                            Text(
                                "Welcome, ${user?.name?.split(" ")?.firstOrNull() ?: "Guest"} · ${ui.settings.kitchenName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        ThemeToggleChip(isDark = isDark, onToggle = onToggleDark)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.clickable { onOpenAddresses() },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                ui.selectedAddress?.area ?: ui.settings.areaName,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (ui.settings.isOpen == 1) RubinaColors.VegGreen else RubinaColors.NonVegRed),
                                )
                                Text(
                                    if (ui.settings.isOpen == 1) "Open" else "Closed",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                    Surface(
                        onClick = onOpenSearch,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Search dal tadka, thali, roti...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            }

            if (ui.menuLoading && ui.menuItems.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            CircularProgressIndicator()
                            Text("Loading today's menu...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else if (ui.menuError != null && ui.menuItems.isEmpty()) {
                item {
                    RubinaCard {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Could not load menu", style = MaterialTheme.typography.titleMedium)
                            Text(ui.menuError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Button(onClick = onRetryMenu) { Text("Retry") }
                        }
                    }
                }
            }

            if (ui.categories.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ui.categories) { cat ->
                            FilterChip(
                                selected = false,
                                onClick = { onOpenMenu(cat.id) },
                                label = { Text(cat.name) },
                            )
                        }
                    }
                }
            }

            if (special != null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Today's Special", style = MaterialTheme.typography.headlineSmall)
                            Text("Chef's pick", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        RubinaCard(modifier = Modifier.clickable { onOpenItem(special) }) {
                            Box {
                                AsyncImage(
                                    model = special.imageUrl,
                                    contentDescription = special.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(12.dp)),
                                )
                                if (special.specialNote.isNotBlank()) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                        modifier = Modifier.padding(10.dp).align(Alignment.TopStart),
                                    ) {
                                        Text(special.specialNote, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    VegNonVegBadge(special.isVeg == 1)
                                    Spacer(Modifier.width(8.dp))
                                    Text(special.name, style = MaterialTheme.typography.titleLarge)
                                }
                                Text("₹${special.priceInr}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(special.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("${special.prepMins}–${special.prepMins + 5} mins · COD", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Button(
                                    onClick = { onQuickAdd(special) },
                                    enabled = special.inStock == 1,
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text(if (special.inStock == 1) "+ Add" else "Out of stock")
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Popular items", style = MaterialTheme.typography.headlineSmall)
                    TextButton(onClick = { onOpenMenu(null) }) { Text("Full menu") }
                }
            }

            items(popular, key = { it.id }) { item ->
                MenuItemRowCard(
                    item = item,
                    cartQty = ui.cart.filter { it.item.id == item.id }.sumOf { it.quantity },
                    onClick = { onOpenItem(item) },
                    onAdd = { onQuickAdd(item) },
                )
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
    val inStock = item.inStock == 1
    RubinaCard(
        modifier = Modifier
            .alpha(if (inStock) 1f else 0.6f)
            .clickable(enabled = inStock) { onClick() },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val ctx = LocalContext.current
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
                modifier = Modifier.size(84.dp).clip(RoundedCornerShape(12.dp)),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VegNonVegBadge(item.isVeg == 1)
                    Text(item.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(
                    if (inStock) item.description else item.stockNote.ifBlank { "Fresh batch coming soon" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("₹${item.priceInr}", style = MaterialTheme.typography.titleMedium)
                    if (!inStock) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainer) {
                            Text("Out of stock", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
                        }
                    } else if (cartQty > 0 && onDecrease != null) {
                        QuantityStepper(quantity = cartQty, onDecrease = onDecrease, onIncrease = onAdd)
                    } else {
                        Button(
                            onClick = onAdd,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Text(if (cartQty > 0) "+ Add ($cartQty)" else "+ Add", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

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
    var selectedCatId by remember { mutableStateOf(initialCategoryId) }
    val filtered = if (selectedCatId == null) ui.menuItems else ui.menuItems.filter { it.categoryId == selectedCatId }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (ui.cartCount > 0) {
                Surface(
                    onClick = onOpenCart,
                    modifier = Modifier.fillMaxWidth().padding(16.dp).height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.ShoppingBag, contentDescription = null)
                            Text("View Cart (${ui.cartCount} items · ₹${ui.cartSubtotal})", style = MaterialTheme.typography.labelLarge)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }
            }
        },
    ) { pad ->
        Column(modifier = Modifier.fillMaxSize().padding(pad)) {
            BackHeader(
                title = "Our Kitchen Menu",
                onBack = onBack,
                trailing = {
                    IconButton(onClick = onOpenSearch) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                },
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(selected = selectedCatId == null, onClick = { selectedCatId = null }, label = { Text("All") })
                ui.categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCatId == cat.id,
                        onClick = { selectedCatId = cat.id },
                        label = { Text(cat.name) },
                    )
                }
            }
            if (ui.menuLoading && ui.menuItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator()
                        Text("Loading menu...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else if (ui.menuError != null && ui.menuItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Could not load menu", style = MaterialTheme.typography.titleMedium)
                        Text(ui.menuError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = onRetryMenu) { Text("Retry") }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(filtered, key = { it.id }) { item ->
                        val qty = ui.cart.filter { it.item.id == item.id }.sumOf { it.quantity }
                        MenuItemRowCard(
                            item = item,
                            cartQty = qty,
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

@Composable
fun SearchScreen(
    ui: CustomerUiState,
    onBack: () -> Unit,
    onSearchCommitted: (String) -> Unit,
    onOpenItem: (MenuItemDto) -> Unit,
    onAdd: (MenuItemDto) -> Unit,
) {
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
        Column(modifier = Modifier.fillMaxSize().padding(pad)) {
            BackHeader(title = "Search Menu", onBack = onBack)
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        if (it.length >= 3) onSearchCommitted(it)
                    },
                    placeholder = { Text("Search dishes...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = onlyVeg, onClick = { onlyVeg = !onlyVeg; if (onlyVeg) onlyNonVeg = false }, label = { Text("Veg") })
                    FilterChip(selected = onlyNonVeg, onClick = { onlyNonVeg = !onlyNonVeg; if (onlyNonVeg) onlyVeg = false }, label = { Text("Non-veg") })
                    FilterChip(selected = under150, onClick = { under150 = !under150 }, label = { Text("Under ₹150") })
                }
                if (ui.recentSearches.isNotEmpty() && query.isBlank()) {
                    Text("Recent searches", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        ui.recentSearches.forEach { term ->
                            Surface(
                                onClick = { query = term },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                            ) {
                                Text(term, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            if (results.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text("No dishes found", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(6.dp))
                    Text("Try clearing your filters or searching another dish.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = { query = ""; onlyVeg = false; onlyNonVeg = false; under150 = false }) {
                        Text("Clear Filters")
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Text("${results.size} dishes found", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    items(results) { item ->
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
    var tab by remember { mutableIntStateOf(0) }
    val ongoing = ui.orders.filter { it.status !in listOf("DELIVERED", "CANCELLED") }
    val past = ui.orders.filter { it.status in listOf("DELIVERED", "CANCELLED") }
    val shown = if (tab == 0) ongoing else past

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { CustomerBottomNav("orders", ui.cartCount, onNavigateTab) },
    ) { pad ->
        Column(modifier = Modifier.fillMaxSize().padding(pad)) {
            Text("My Orders", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(16.dp))
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Ongoing (${ongoing.size})") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Past Orders (${past.size})") })
            }
            if (shown.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(if (tab == 0) "No ongoing orders" else "No past orders yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(shown) { ord ->
                        RubinaCard(modifier = Modifier.clickable { onOpenOrderDetails(ord) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${ord.orderCode} · ${ord.createdAt.take(16)}", fontFamily = MonoFont, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        ord.items.joinToString(", ") { "${it.quantity}× ${it.nameSnapshot}" },
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 2,
                                    )
                                }
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                                    Text(
                                        ord.status.replace("_", " "),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("₹${ord.totalInr} · COD", style = MaterialTheme.typography.titleMedium)
                                if (tab == 0) {
                                    Button(onClick = { onTrackOrder(ord) }) { Text("Track Order") }
                                } else {
                                    OutlinedButton(onClick = { onReorder(ord) }) { Text("Reorder") }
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
    var editingName by remember { mutableStateOf(false) }
    var newName by remember(user) { mutableStateOf(user?.name ?: "") }
    var showAbout by remember { mutableStateOf(false) }

    if (editingName) {
        AlertDialog(
            onDismissRequest = { editingName = false },
            title = { Text("Edit Name") },
            text = { OutlinedTextField(value = newName, onValueChange = { newName = it }, singleLine = true) },
            confirmButton = {
                Button(onClick = {
                    if (newName.isNotBlank()) onUpdateName(newName.trim())
                    editingName = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingName = false }) { Text("Cancel") } },
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text(ui.settings.kitchenName) },
            text = { Text("${ui.settings.tagline}\n\nHome-cooked Indian meals made fresh daily in ${ui.settings.areaName}.") },
            confirmButton = { Button(onClick = { showAbout = false }) { Text("OK") } },
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { CustomerBottomNav("profile", ui.cartCount, onNavigateTab) },
    ) { pad ->
        Column(
            modifier = Modifier.fillMaxSize().padding(pad).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Profile", style = MaterialTheme.typography.headlineMedium)
                ThemeToggleChip(isDark = isDark, onToggle = onToggleDark)
            }

            RubinaCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                (user?.name?.firstOrNull() ?: 'U').uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user?.name ?: "Guest", style = MaterialTheme.typography.headlineSmall)
                        Text(user?.phone ?: "", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { editingName = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit profile", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            RubinaCard {
                ProfileRow(Icons.Default.LocationOn, "My Addresses", onClick = onOpenAddresses)
                HorizontalDivider()
                ProfileRow(Icons.Default.ReceiptLong, "My Orders", onClick = onOpenOrders)
                HorizontalDivider()
                ProfileRow(Icons.Default.Favorite, "Favorites (${ui.favorites.size})", onClick = onOpenFavorites)
                HorizontalDivider()
                ProfileRow(Icons.Default.Notifications, "Notifications", onClick = {})
                HorizontalDivider()
                ProfileRow(Icons.Default.Storefront, "About Us", onClick = { showAbout = true })
                HorizontalDivider()
                ProfileRow(Icons.Default.Call, "Contact Kitchen", onClick = { onCallKitchen(ui.settings.kitchenPhone) })
            }

            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                ),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Logout", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ProfileRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.bodyLarge)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
