package com.rubinakitchen.kitchen

import android.annotation.SuppressLint
import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.RingtoneManager
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.google.firebase.messaging.FirebaseMessaging
import com.rubinakitchen.network.CategoryDto
import com.rubinakitchen.network.KitchenSettingsDto
import com.rubinakitchen.network.MenuItemDto
import com.rubinakitchen.network.OrderDto
import com.rubinakitchen.network.RubinaApiClient
import com.rubinakitchen.network.SessionStore
import com.rubinakitchen.network.UserDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonPrimitive
import java.io.ByteArrayOutputStream

data class KitchenUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val settings: KitchenSettingsDto = KitchenSettingsDto(),
    val categories: List<CategoryDto> = emptyList(),
    val menuItems: List<MenuItemDto> = emptyList(),
    val orders: List<OrderDto> = emptyList(),
    val broadcastingOrderId: String? = null,
)

class KitchenViewModel(application: Application) : AndroidViewModel(application) {
    val session = SessionStore(application)
    val api = RubinaApiClient(session)

    val user: StateFlow<UserDto?> = session.userFlow.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val darkMode: StateFlow<Boolean?> = session.darkModeFlow.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _ui = MutableStateFlow(KitchenUiState())
    val ui: StateFlow<KitchenUiState> = _ui.asStateFlow()

    private var wsJob: Job? = null
    private var gpsJob: Job? = null

    init {
        viewModelScope.launch {
            user.collect { u ->
                if (u != null) {
                    refreshAll()
                    listenKitchenEvents()
                    syncFcmToken()
                }
            }
        }
    }

    private fun syncFcmToken() {
        runCatching {
            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                viewModelScope.launch { api.registerFcmToken(token, "kitchen") }
            }
        }
    }

    private fun playNewOrderChime() {
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            RingtoneManager.getRingtone(getApplication(), uri)?.play()
        }
    }

    private fun listenKitchenEvents() {
        wsJob?.cancel()
        wsJob = viewModelScope.launch {
            while (isActive) {
                runCatching {
                    api.observeRoom("/ws/kitchen").collect { ev ->
                        if (ev.type == "NEW_ORDER") {
                            playNewOrderChime()
                        }
                        refreshOrders()
                    }
                }
                delay(3000)
            }
        }
    }

    fun clearFeedback() = _ui.update { it.copy(error = null, message = null) }

    fun toggleDarkMode(currentIsDark: Boolean) {
        viewModelScope.launch { session.setDarkMode(!currentIsDark) }
    }

    fun login(phone: String, password: String) {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            runCatching { api.login(phone, password, allowedRoles = setOf("kitchen", "driver")) }
                .onSuccess {
                    _ui.update { it.copy(loading = false) }
                }
                .onFailure { e ->
                    wsJob?.cancel()
                    gpsJob?.cancel()
                    _ui.update { it.copy(loading = false, error = e.message) }
                }
        }
    }

    fun logout() {
        wsJob?.cancel()
        gpsJob?.cancel()
        _ui.value = KitchenUiState()
        viewModelScope.launch { session.clearAuth() }
    }

    fun refreshAll() {
        refreshMenu()
        refreshOrders()
    }

    fun refreshMenu() {
        viewModelScope.launch {
            runCatching { api.getMenu() }.onSuccess { res ->
                _ui.update { it.copy(settings = res.settings, categories = res.categories, menuItems = res.items) }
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

    fun updateOrderStatus(orderId: String, status: String) {
        viewModelScope.launch {
            runCatching { api.updateOrderStatus(orderId, status) }
                .onSuccess {
                    if (status == "DELIVERED" && _ui.value.broadcastingOrderId == orderId) {
                        stopDriverGps()
                    }
                    refreshOrders()
                }
                .onFailure { e -> _ui.update { it.copy(error = e.message) } }
        }
    }

    fun toggleStock(item: MenuItemDto) {
        viewModelScope.launch {
            val next = if (item.inStock == 1) 0 else 1
            runCatching { api.updateMenuItem(item.id, mapOf("in_stock" to JsonPrimitive(next))) }
                .onSuccess { refreshMenu() }
                .onFailure { e -> _ui.update { it.copy(error = e.message) } }
        }
    }

    fun toggleSpecial(item: MenuItemDto) {
        viewModelScope.launch {
            val next = if (item.isSpecial == 1) 0 else 1
            runCatching { api.updateMenuItem(item.id, mapOf("is_special" to JsonPrimitive(next))) }
                .onSuccess { refreshMenu() }
                .onFailure { e -> _ui.update { it.copy(error = e.message ?: "Failed to update special status") } }
        }
    }

    fun deleteMenuItem(id: String) {
        viewModelScope.launch {
            runCatching { api.deleteMenuItem(id) }
                .onSuccess { refreshMenu() }
                .onFailure { e -> _ui.update { it.copy(error = e.message ?: "Failed to delete dish") } }
        }
    }

    fun addMenuItem(
        categoryId: String,
        name: String,
        description: String,
        priceInr: Int,
        isVeg: Boolean,
        imageUri: Uri?,
        fallbackImageUrl: String,
        onDone: () -> Unit,
    ) {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            runCatching {
                val uploadedUrl = if (imageUri != null) {
                    val base64 = compressUriToBase64(imageUri)
                        ?: error("Could not decode selected image")
                    api.uploadImageBase64(base64, "image/jpeg")
                } else {
                    fallbackImageUrl
                }
                api.createMenuItem(
                    RubinaApiClient.MenuItemUpsertReq(
                        category_id = categoryId,
                        name = name,
                        description = description,
                        price_inr = priceInr,
                        image_url = uploadedUrl,
                        is_veg = if (isVeg) 1 else 0,
                    )
                )
            }.onSuccess {
                _ui.update { it.copy(loading = false, message = "Dish added to menu!") }
                refreshMenu()
                onDone()
            }.onFailure { e ->
                _ui.update { it.copy(loading = false, error = e.message ?: "Failed to add dish") }
            }
        }
    }

    private suspend fun compressUriToBase64(uri: Uri): String? = withContext(Dispatchers.IO) {
        val bmp = getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: return@withContext null

        var scaled: Bitmap? = null
        try {
            val maxDim = 800f
            val scale = minOf(maxDim / bmp.width, maxDim / bmp.height, 1f)
            val targetW = (bmp.width * scale).toInt().coerceAtLeast(1)
            val targetH = (bmp.height * scale).toInt().coerceAtLeast(1)
            scaled = Bitmap.createScaledBitmap(bmp, targetW, targetH, true)
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 75, out)
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        } finally {
            if (scaled != null && scaled !== bmp && !scaled.isRecycled) {
                scaled.recycle()
            }
            if (!bmp.isRecycled) {
                bmp.recycle()
            }
        }
    }

    fun toggleKitchenOpen() {
        val next = if (_ui.value.settings.isOpen == 1) 0 else 1
        viewModelScope.launch {
            runCatching { api.updateKitchenSettings(mapOf("is_open" to JsonPrimitive(next))) }
                .onSuccess { refreshMenu() }
                .onFailure { e -> _ui.update { it.copy(error = e.message ?: "Failed to update kitchen status") } }
        }
    }

    fun saveSettings(
        areaName: String,
        minOrder: Int,
        deliveryFee: Int,
        freeAbove: Int,
        radiusKm: Double,
        kitchenPhone: String,
    ) {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            runCatching {
                api.updateKitchenSettings(
                    mapOf(
                        "area_name" to JsonPrimitive(areaName),
                        "min_order_inr" to JsonPrimitive(minOrder),
                        "delivery_fee_inr" to JsonPrimitive(deliveryFee),
                        "free_delivery_above_inr" to JsonPrimitive(freeAbove),
                        "delivery_radius_km" to JsonPrimitive(radiusKm),
                        "kitchen_phone" to JsonPrimitive(kitchenPhone),
                    )
                )
            }.onSuccess {
                _ui.update { it.copy(loading = false, message = "Settings saved!") }
                refreshMenu()
            }.onFailure { e ->
                _ui.update { it.copy(loading = false, error = e.message) }
            }
        }
    }

    fun updateKitchenBaseLocation(lat: Double, lng: Double) {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            runCatching {
                api.updateKitchenSettings(
                    mapOf(
                        "kitchen_lat" to JsonPrimitive(lat),
                        "kitchen_lng" to JsonPrimitive(lng),
                    )
                )
            }.onSuccess {
                _ui.update { it.copy(loading = false, message = "Kitchen base GPS updated!") }
                refreshMenu()
            }.onFailure { e ->
                _ui.update { it.copy(loading = false, error = e.message) }
            }
        }
    }

    fun resetCustomerPassword(phone: String, newPwd: String) {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            runCatching { api.resetCustomerPassword(phone, newPwd) }
                .onSuccess { _ui.update { it.copy(loading = false, message = "Customer password updated!") } }
                .onFailure { e -> _ui.update { it.copy(loading = false, error = e.message) } }
        }
    }

    @SuppressLint("MissingPermission")
    fun startDriverGps(orderId: String) {
        gpsJob?.cancel()
        _ui.update { it.copy(broadcastingOrderId = orderId) }
        val fused = LocationServices.getFusedLocationProviderClient(getApplication<Application>())
        gpsJob = viewModelScope.launch {
            while (isActive) {
                fused.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        viewModelScope.launch {
                            api.pushDriverLocation(orderId, loc.latitude, loc.longitude, 12)
                        }
                    }
                }
                delay(5000)
            }
        }
    }

    fun stopDriverGps() {
        gpsJob?.cancel()
        _ui.update { it.copy(broadcastingOrderId = null) }
    }
}
