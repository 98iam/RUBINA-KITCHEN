package com.rubinakitchen.customer

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import com.rubinakitchen.network.AddOnDto
import com.rubinakitchen.network.AddressDto
import com.rubinakitchen.network.CategoryDto
import com.rubinakitchen.network.CreateOrderItemReq
import com.rubinakitchen.network.CreateOrderReq
import com.rubinakitchen.network.KitchenSettingsDto
import com.rubinakitchen.network.MenuItemDto
import com.rubinakitchen.network.OfferDto
import com.rubinakitchen.network.OrderDto
import com.rubinakitchen.network.RubinaApiClient
import com.rubinakitchen.network.SessionStore
import com.rubinakitchen.network.UserDto
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CartEntry(
    val item: MenuItemDto,
    val quantity: Int,
    val spiceLevel: String = "Medium",
    val selectedAddOns: List<AddOnDto> = emptyList(),
    val instructions: String = "",
) {
    val unitPrice: Int get() = item.priceInr + selectedAddOns.sumOf { it.priceInr }
    val lineTotal: Int get() = unitPrice * quantity
    val key: String get() = "${item.id}_${spiceLevel}_${selectedAddOns.map { it.id }.sorted().joinToString(",")}_${instructions.trim().lowercase()}"
}

data class CustomerUiState(
    val loading: Boolean = false,
    val menuLoading: Boolean = true,
    val menuError: String? = null,
    val error: String? = null,
    val settings: KitchenSettingsDto = KitchenSettingsDto(),
    val categories: List<CategoryDto> = emptyList(),
    val offers: List<OfferDto> = emptyList(),
    val menuItems: List<MenuItemDto> = emptyList(),
    val favorites: List<MenuItemDto> = emptyList(),
    val addresses: List<AddressDto> = emptyList(),
    val selectedAddress: AddressDto? = null,
    val orders: List<OrderDto> = emptyList(),
    val trackedOrder: OrderDto? = null,
    val cart: List<CartEntry> = emptyList(),
    val cookingNote: String = "",
    val recentSearches: List<String> = listOf("Dal Tadka", "Home Thali", "Jeera Rice"),
    val lastPlacedOrderCode: String? = null,
    val lastPlacedOrderId: String? = null,
    val lastPlacedOrderTotal: Int = 0,
) {
    val cartCount: Int get() = cart.sumOf { it.quantity }
    val cartSubtotal: Int get() = cart.sumOf { it.lineTotal }
    val deliveryFee: Int
        get() = if (cart.isEmpty()) 0
        else if (settings.freeDeliveryAboveInr > 0 && cartSubtotal >= settings.freeDeliveryAboveInr) 0
        else settings.deliveryFeeInr
    val cartTotal: Int get() = cartSubtotal + deliveryFee
}

class CustomerViewModel(application: Application) : AndroidViewModel(application) {
    val session = SessionStore(application)
    val api = RubinaApiClient(session)

    val user: StateFlow<UserDto?> = session.userFlow.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val darkMode: StateFlow<Boolean?> = session.darkModeFlow.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val seenOnboarding: StateFlow<Boolean> = session.seenOnboardingFlow.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _ui = MutableStateFlow(CustomerUiState())
    val ui: StateFlow<CustomerUiState> = _ui.asStateFlow()

    private var trackJob: Job? = null

    init {
        refreshMenu()
        observeMenuUpdates()
        viewModelScope.launch {
            user.collect { u ->
                if (u != null) {
                    refreshUserData()
                    syncFcmToken()
                }
            }
        }
    }

    private fun observeMenuUpdates() {
        viewModelScope.launch {
            while (isActive) {
                runCatching {
                    api.observeRoom("/ws/menu").collect {
                        refreshMenu()
                    }
                }
                delay(4000)
            }
        }
    }

    private fun syncFcmToken() {
        runCatching {
            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                viewModelScope.launch { api.registerFcmToken(token, "customer") }
            }
        }
    }

    fun clearError() = _ui.update { it.copy(error = null) }

    fun toggleDarkMode(currentIsDark: Boolean) {
        viewModelScope.launch { session.setDarkMode(!currentIsDark) }
    }

    fun markOnboardingSeen() {
        viewModelScope.launch { session.setSeenOnboarding() }
    }

    fun login(phone: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            runCatching { api.login(phone, password) }
                .onSuccess {
                    _ui.update { it.copy(loading = false) }
                    refreshMenu()
                    refreshUserData()
                    onSuccess()
                }
                .onFailure { e -> _ui.update { it.copy(loading = false, error = e.message) } }
        }
    }

    fun signup(name: String, phone: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            runCatching { api.signup(name, phone, password) }
                .onSuccess {
                    _ui.update { it.copy(loading = false) }
                    refreshMenu()
                    refreshUserData()
                    onSuccess()
                }
                .onFailure { e -> _ui.update { it.copy(loading = false, error = e.message) } }
        }
    }

    fun googleSignIn(idToken: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            runCatching { api.googleAuth(idToken) }
                .onSuccess {
                    _ui.update { it.copy(loading = false) }
                    refreshMenu()
                    refreshUserData()
                    onSuccess()
                }
                .onFailure { e -> _ui.update { it.copy(loading = false, error = e.message) } }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            session.clearAuth()
            _ui.update { CustomerUiState(settings = it.settings, categories = it.categories, offers = it.offers, menuItems = it.menuItems) }
            onDone()
        }
    }

    fun updateProfileName(name: String) {
        viewModelScope.launch {
            runCatching { api.updateProfileName(name) }
                .onFailure { e -> _ui.update { it.copy(error = e.message) } }
        }
    }

    fun refreshMenu() {
        viewModelScope.launch {
            val showSpinner = _ui.value.menuItems.isEmpty()
            if (showSpinner) {
                _ui.update { it.copy(menuLoading = true, menuError = null) }
            }
            var lastErr: Throwable? = null
            for (attempt in 1..3) {
                val res = runCatching { api.getMenu() }
                if (res.isSuccess) {
                    val data = res.getOrThrow()
                    _ui.update {
                        it.copy(
                            menuLoading = false,
                            menuError = null,
                            settings = data.settings,
                            categories = data.categories,
                            offers = data.offers,
                            menuItems = data.items,
                        )
                    }
                    return@launch
                }
                lastErr = res.exceptionOrNull()
                if (attempt < 3) delay(1000L * attempt)
            }
            _ui.update {
                it.copy(
                    menuLoading = false,
                    menuError = if (it.menuItems.isEmpty()) lastErr?.message ?: "Could not load menu. Please check your internet." else null,
                )
            }
        }
    }

    fun refreshOrders() {
        viewModelScope.launch {
            runCatching { api.getOrders() }.onSuccess { ords ->
                _ui.update { it.copy(orders = ords) }
            }
        }
    }

    fun refreshUserData(preferDefault: Boolean = false) {
        viewModelScope.launch {
            runCatching { api.getAddresses() }.onSuccess { addrs ->
                _ui.update { state ->
                    val def = if (preferDefault) {
                        addrs.firstOrNull { it.isDefault == 1 } ?: addrs.firstOrNull()
                    } else {
                        state.selectedAddress?.let { sel -> addrs.find { it.id == sel.id } }
                            ?: addrs.firstOrNull { it.isDefault == 1 }
                            ?: addrs.firstOrNull()
                    }
                    state.copy(addresses = addrs, selectedAddress = def)
                }
            }
            runCatching { api.getOrders() }.onSuccess { ords ->
                _ui.update { it.copy(orders = ords) }
            }
            runCatching { api.getFavorites() }.onSuccess { favs ->
                _ui.update { it.copy(favorites = favs) }
            }
        }
    }

    fun toggleFavorite(item: MenuItemDto) {
        viewModelScope.launch {
            val next = !item.isFavorite
            _ui.update { state ->
                state.copy(
                    menuItems = state.menuItems.map { if (it.id == item.id) it.copy(isFavorite = next) else it }
                )
            }
            runCatching { api.toggleFavorite(item.id, next) }
            runCatching { api.getFavorites() }.onSuccess { favs -> _ui.update { it.copy(favorites = favs) } }
        }
    }

    fun addToCart(
        item: MenuItemDto,
        qty: Int = 1,
        spice: String = "Medium",
        addOns: List<AddOnDto> = emptyList(),
        instructions: String = "",
    ) {
        val newEntry = CartEntry(item, qty, spice, addOns, instructions.trim())
        _ui.update { state ->
            val existing = state.cart.find { it.key == newEntry.key }
            val updated = if (existing != null) {
                state.cart.map { if (it.key == newEntry.key) it.copy(quantity = it.quantity + qty) else it }
            } else {
                state.cart + newEntry
            }
            state.copy(cart = updated)
        }
    }

    fun updateCartQuantity(key: String, delta: Int) {
        _ui.update { state ->
            val updated = state.cart.mapNotNull { entry ->
                if (entry.key == key) {
                    val nextQty = entry.quantity + delta
                    if (nextQty <= 0) null else entry.copy(quantity = nextQty)
                } else entry
            }
            state.copy(cart = updated)
        }
    }

    fun removeFromCart(key: String) {
        _ui.update { state -> state.copy(cart = state.cart.filterNot { it.key == key }) }
    }

    fun setCookingNote(note: String) = _ui.update { it.copy(cookingNote = note) }

    fun addRecentSearch(query: String) {
        val q = query.trim()
        if (q.isBlank()) return
        _ui.update { it.copy(recentSearches = (listOf(q) + it.recentSearches.filterNot { s -> s.equals(q, true) }).take(5)) }
    }

    fun selectAddress(addr: AddressDto) = _ui.update { it.copy(selectedAddress = addr) }

    fun saveAddress(
        label: String,
        flatNo: String,
        area: String,
        landmark: String,
        pincode: String,
        lat: Double?,
        lng: Double?,
        onDone: () -> Unit,
    ) {
        val cleanLabel = label.trim().ifBlank { "Home" }
        val cleanFlat = flatNo.trim()
        val cleanArea = area.trim()
        val cleanLandmark = landmark.trim()
        val cleanPincode = pincode.trim()
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            runCatching {
                api.addAddress(cleanLabel, cleanFlat, cleanArea, cleanLandmark, cleanPincode, lat, lng, isDefault = true)
            }.onSuccess {
                _ui.update { it.copy(loading = false) }
                refreshUserData(preferDefault = true)
                onDone()
            }.onFailure { e ->
                _ui.update { it.copy(loading = false, error = e.message) }
            }
        }
    }

    fun deleteAddress(id: String) {
        viewModelScope.launch {
            runCatching { api.deleteAddress(id) }
            refreshUserData()
        }
    }

    fun placeOrder(onPlaced: (String) -> Unit) {
        val state = _ui.value
        val addr = state.selectedAddress
        if (addr == null) {
            _ui.update { it.copy(error = "Please add a delivery address first") }
            return
        }
        val addressParts = listOf(addr.flatNo.trim(), addr.area.trim()).filter { it.isNotBlank() }.joinToString(", ")
        val pinSuffix = addr.pincode.trim().takeIf { it.isNotBlank() }?.let { " $it" }.orEmpty()
        val snapshot = "${addr.label.trim()} · $addressParts$pinSuffix"
        val itemNotes = state.cart
            .filter { it.instructions.isNotBlank() }
            .map { "${it.item.name}: ${it.instructions}" }
        val combinedCookingNote = buildList {
            if (state.cookingNote.isNotBlank()) add(state.cookingNote.trim())
            addAll(itemNotes)
        }.joinToString(" | ")
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            val req = CreateOrderReq(
                addressSnapshot = snapshot,
                lat = addr.lat,
                lng = addr.lng,
                deliverySlot = "Standard",
                cookingNote = combinedCookingNote,
                items = state.cart.map {
                    CreateOrderItemReq(
                        menuItemId = it.item.id,
                        quantity = it.quantity,
                        spiceLevel = it.spiceLevel,
                        addonIds = it.selectedAddOns.map { a -> a.id },
                    )
                },
            )
            runCatching { api.createOrder(req) }
                .onSuccess { res ->
                    _ui.update {
                        it.copy(
                            loading = false,
                            cart = emptyList(),
                            cookingNote = "",
                            lastPlacedOrderCode = res.orderCode,
                            lastPlacedOrderId = res.id,
                            lastPlacedOrderTotal = res.totalInr,
                        )
                    }
                    refreshUserData()
                    onPlaced(res.id)
                }
                .onFailure { e ->
                    _ui.update { it.copy(loading = false, error = e.message) }
                }
        }
    }

    fun trackOrder(orderId: String) {
        trackJob?.cancel()
        trackJob = viewModelScope.launch {
            fun applyRefresh(ord: OrderDto) {
                _ui.update { state ->
                    state.copy(
                        trackedOrder = ord,
                        orders = state.orders.map { o -> if (o.id == orderId) ord else o },
                    )
                }
            }

            // Initial load plus a periodic HTTP refresh. This catches the screen up
            // after Doze/background, when the WebSocket may have silently dropped.
            launch {
                while (isActive) {
                    runCatching { api.getOrder(orderId) }.onSuccess(::applyRefresh)
                    delay(5_000)
                }
            }

            // Live socket, reconnecting automatically if the connection closes.
            while (isActive) {
                runCatching {
                    api.observeRoom("/ws/orders/$orderId").collect { ev ->
                        _ui.update { state ->
                            val cur = state.trackedOrder ?: return@update state
                            when (ev.type) {
                                "STATUS_UPDATE" -> {
                                    val nextStatus = ev.status ?: cur.status
                                    val nextEta = ev.etaMins ?: cur.etaMins
                                    state.copy(
                                        trackedOrder = cur.copy(status = nextStatus, etaMins = nextEta),
                                        orders = state.orders.map { o ->
                                            if (o.id == orderId) o.copy(status = nextStatus, etaMins = nextEta) else o
                                        },
                                    )
                                }
                                "RIDER_LOCATION" -> state.copy(
                                    trackedOrder = cur.copy(
                                        riderLat = ev.lat ?: cur.riderLat,
                                        riderLng = ev.lng ?: cur.riderLng,
                                        etaMins = ev.etaMins ?: cur.etaMins,
                                    )
                                )
                                else -> state
                            }
                        }
                    }
                }
                delay(2_000)
            }
        }
    }

    fun stopTracking() {
        trackJob?.cancel()
        trackJob = null
    }

    fun cancelOrder(orderId: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            runCatching { api.cancelOrder(orderId) }
                .onSuccess {
                    _ui.update { it.copy(loading = false) }
                    refreshUserData()
                    onDone()
                }
                .onFailure { e -> _ui.update { it.copy(loading = false, error = e.message) } }
        }
    }

    fun reorder(order: OrderDto, onDone: () -> Unit) {
        val menuMap = _ui.value.menuItems.associateBy { it.id }
        order.items.forEach { oi ->
            val item = menuMap[oi.menuItemId]
            if (item != null && item.inStock == 1) {
                addToCart(item, oi.quantity, oi.spiceLevel)
            }
        }
        onDone()
    }
}
