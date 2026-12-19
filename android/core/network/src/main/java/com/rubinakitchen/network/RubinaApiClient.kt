package com.rubinakitchen.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

@Serializable
private data class ErrorBody(val error: String = "Request failed")

class RubinaApiClient(private val sessionStore: SessionStore) {
    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    val client = HttpClient(OkHttp) {
        engine {
            config {
                connectTimeout(30, TimeUnit.SECONDS)
                readTimeout(45, TimeUnit.SECONDS)
                writeTimeout(45, TimeUnit.SECONDS)
                retryOnConnectionFailure(true)
            }
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 45_000
            connectTimeoutMillis = 30_000
            socketTimeoutMillis = 45_000
        }
        install(ContentNegotiation) { json(this@RubinaApiClient.json) }
        install(WebSockets)
    }

    private val baseUrl = BuildConfig.BASE_URL
    private val wsBaseUrl = BuildConfig.WS_BASE_URL

    private suspend inline fun <reified T> HttpResponse.unwrap(): T {
        if (!status.isSuccess()) {
            val text = bodyAsText()
            val msg = runCatching { json.decodeFromString<ErrorBody>(text).error }.getOrDefault(text)
            throw IllegalStateException(msg.ifBlank { "Error ${status.value}" })
        }
        return body()
    }

    private suspend fun authHeader(): String? = sessionStore.getToken()?.let { "Bearer $it" }

    // Auth
    suspend fun signup(name: String, phone: String, password: String): AuthResponse {
        val res = client.post("$baseUrl/auth/signup") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("name" to name, "phone" to phone, "password" to password))
        }.unwrap<AuthResponse>()
        sessionStore.saveAuth(res.token, res.user)
        return res
    }

    suspend fun login(phone: String, password: String, allowedRoles: Set<String>? = null): AuthResponse {
        val res = client.post("$baseUrl/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("phone" to phone, "password" to password))
        }.unwrap<AuthResponse>()
        if (allowedRoles != null && res.user.role !in allowedRoles) {
            throw IllegalStateException("This account is not authorized for this app")
        }
        sessionStore.saveAuth(res.token, res.user)
        return res
    }

    suspend fun googleAuth(idToken: String): AuthResponse {
        val res = client.post("$baseUrl/auth/google") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("id_token" to idToken))
        }.unwrap<AuthResponse>()
        sessionStore.saveAuth(res.token, res.user)
        return res
    }

    suspend fun updateProfileName(name: String) {
        val token = authHeader() ?: return
        client.patch("$baseUrl/auth/me") {
            header(HttpHeaders.Authorization, token)
            contentType(ContentType.Application.Json)
            setBody(mapOf("name" to name))
        }.unwrap<Map<String, kotlinx.serialization.json.JsonElement>>()
        sessionStore.updateUserName(name)
    }

    suspend fun registerFcmToken(fcmToken: String, appType: String) {
        val token = authHeader() ?: return
        runCatching {
            client.post("$baseUrl/auth/fcm-token") {
                header(HttpHeaders.Authorization, token)
                contentType(ContentType.Application.Json)
                setBody(mapOf("token" to fcmToken, "app_type" to appType))
            }.unwrap<Map<String, JsonElement>>()
        }
    }

    suspend fun getAppVersion(app: String): AppVersionDto =
        client.get("$baseUrl/app/version?app=${URLEncoder.encode(app, "UTF-8")}").unwrap()

    // Menu & Favorites
    suspend fun getMenu(): MenuResponse {
        val token = authHeader()
        return client.get("$baseUrl/menu") {
            if (token != null) header(HttpHeaders.Authorization, token)
        }.unwrap()
    }

    suspend fun toggleFavorite(itemId: String, add: Boolean) {
        val token = authHeader() ?: return
        if (add) {
            client.post("$baseUrl/favorites/$itemId") { header(HttpHeaders.Authorization, token) }
                .unwrap<Map<String, JsonElement>>()
        } else {
            client.delete("$baseUrl/favorites/$itemId") { header(HttpHeaders.Authorization, token) }
                .unwrap<Map<String, JsonElement>>()
        }
    }

    @Serializable
    private data class FavoritesRes(val items: List<MenuItemDto> = emptyList())

    suspend fun getFavorites(): List<MenuItemDto> {
        val token = authHeader() ?: return emptyList()
        return client.get("$baseUrl/favorites") {
            header(HttpHeaders.Authorization, token)
        }.unwrap<FavoritesRes>().items
    }

    // Addresses
    @Serializable
    private data class AddressesRes(val addresses: List<AddressDto> = emptyList())

    suspend fun getAddresses(): List<AddressDto> {
        val token = authHeader() ?: return emptyList()
        return client.get("$baseUrl/addresses") {
            header(HttpHeaders.Authorization, token)
        }.unwrap<AddressesRes>().addresses
    }

    @Serializable
    private data class SaveAddressReq(
        val label: String,
        val flat_no: String,
        val area: String,
        val landmark: String,
        val pincode: String,
        val lat: Double?,
        val lng: Double?,
        val is_default: Boolean,
    )

    suspend fun addAddress(
        label: String,
        flatNo: String,
        area: String,
        landmark: String,
        pincode: String,
        lat: Double?,
        lng: Double?,
        isDefault: Boolean = true,
    ) {
        val token = authHeader() ?: return
        client.post("$baseUrl/addresses") {
            header(HttpHeaders.Authorization, token)
            contentType(ContentType.Application.Json)
            setBody(SaveAddressReq(label, flatNo, area, landmark, pincode, lat, lng, isDefault))
        }.unwrap<Map<String, String>>()
    }

    suspend fun deleteAddress(id: String) {
        val token = authHeader() ?: return
        client.delete("$baseUrl/addresses/$id") { header(HttpHeaders.Authorization, token) }
            .unwrap<Map<String, JsonElement>>()
    }

    // Orders
    @Serializable
    private data class OrdersRes(val orders: List<OrderDto> = emptyList())

    @Serializable
    private data class OrderRes(val order: OrderDto)

    suspend fun createOrder(req: CreateOrderReq): CreateOrderRes {
        val token = authHeader() ?: error("Not logged in")
        return client.post("$baseUrl/orders") {
            header(HttpHeaders.Authorization, token)
            contentType(ContentType.Application.Json)
            setBody(req)
        }.unwrap()
    }

    suspend fun getOrders(): List<OrderDto> {
        val token = authHeader() ?: return emptyList()
        return client.get("$baseUrl/orders") {
            header(HttpHeaders.Authorization, token)
        }.unwrap<OrdersRes>().orders
    }

    suspend fun getOrder(id: String): OrderDto {
        val token = authHeader() ?: error("Not logged in")
        return client.get("$baseUrl/orders/$id") {
            header(HttpHeaders.Authorization, token)
        }.unwrap<OrderRes>().order
    }

    suspend fun cancelOrder(id: String) {
        val token = authHeader() ?: error("Not logged in")
        client.post("$baseUrl/orders/$id/cancel") {
            header(HttpHeaders.Authorization, token)
        }.unwrap<Map<String, Boolean>>()
    }

    // Kitchen & Driver APIs
    @Serializable
    private data class StatusReq(val status: String, val eta_mins: Int? = null)

    suspend fun updateOrderStatus(id: String, status: String, etaMins: Int? = null) {
        val token = authHeader() ?: error("Not logged in")
        client.patch("$baseUrl/orders/$id/status") {
            header(HttpHeaders.Authorization, token)
            contentType(ContentType.Application.Json)
            setBody(StatusReq(status, etaMins))
        }.unwrap<Map<String, kotlinx.serialization.json.JsonElement>>()
    }

    @Serializable
    private data class LocationReq(val lat: Double, val lng: Double, val eta_mins: Int? = null)

    suspend fun pushDriverLocation(orderId: String, lat: Double, lng: Double, etaMins: Int? = null) {
        val token = authHeader() ?: return
        runCatching {
            client.post("$baseUrl/orders/$orderId/location") {
                header(HttpHeaders.Authorization, token)
                contentType(ContentType.Application.Json)
                setBody(LocationReq(lat, lng, etaMins))
            }.unwrap<Map<String, JsonElement>>()
        }
    }

    @Serializable
    private data class MediaUploadRes(val id: String, val url: String)

    suspend fun uploadImageBase64(base64: String, mimeType: String = "image/jpeg"): String {
        val token = authHeader() ?: error("Not logged in")
        return client.post("$baseUrl/media") {
            header(HttpHeaders.Authorization, token)
            contentType(ContentType.Application.Json)
            setBody(mapOf("mime_type" to mimeType, "data_base64" to base64))
        }.unwrap<MediaUploadRes>().url
    }

    @Serializable
    data class MenuItemUpsertReq(
        val category_id: String,
        val name: String,
        val description: String,
        val price_inr: Int,
        val image_url: String,
        val is_veg: Int = 1,
        val is_special: Int = 0,
        val special_note: String = "",
        val in_stock: Int = 1,
        val stock_note: String = "",
        val prep_mins: Int = 25,
    )

    suspend fun createMenuItem(req: MenuItemUpsertReq) {
        val token = authHeader() ?: error("Not logged in")
        client.post("$baseUrl/menu") {
            header(HttpHeaders.Authorization, token)
            contentType(ContentType.Application.Json)
            setBody(req)
        }.unwrap<Map<String, String>>()
    }

    suspend fun updateMenuItemStock(id: String, inStock: Int, stockNote: String = "") {
        val token = authHeader() ?: error("Not logged in")
        client.patch("$baseUrl/menu/$id") {
            header(HttpHeaders.Authorization, token)
            contentType(ContentType.Application.Json)
            setBody(
                JsonObject(
                    mapOf(
                        "in_stock" to JsonPrimitive(inStock),
                        "stock_note" to JsonPrimitive(stockNote),
                    )
                )
            )
        }.unwrap<Map<String, JsonElement>>()
    }

    suspend fun updateMenuItem(id: String, fields: Map<String, JsonPrimitive>) {
        val token = authHeader() ?: error("Not logged in")
        client.patch("$baseUrl/menu/$id") {
            header(HttpHeaders.Authorization, token)
            contentType(ContentType.Application.Json)
            setBody(fields)
        }.unwrap<Map<String, JsonElement>>()
    }

    suspend fun deleteMenuItem(id: String) {
        val token = authHeader() ?: error("Not logged in")
        client.delete("$baseUrl/menu/$id") { header(HttpHeaders.Authorization, token) }
            .unwrap<Map<String, JsonElement>>()
    }

    suspend fun updateKitchenSettings(fields: Map<String, JsonPrimitive>) {
        val token = authHeader() ?: error("Not logged in")
        client.patch("$baseUrl/kitchen/settings") {
            header(HttpHeaders.Authorization, token)
            contentType(ContentType.Application.Json)
            setBody(fields)
        }.unwrap<Map<String, JsonElement>>()
    }

    suspend fun resetCustomerPassword(phone: String, newPassword: String) {
        val token = authHeader() ?: error("Not logged in")
        client.post("$baseUrl/kitchen/reset-customer-password") {
            header(HttpHeaders.Authorization, token)
            contentType(ContentType.Application.Json)
            setBody(mapOf("phone" to phone, "new_password" to newPassword))
        }.unwrap<Map<String, Boolean>>()
    }

    fun observeRoom(path: String): Flow<WsEventDto> = flow {
        val token = sessionStore.getToken()
        val authedPath = if (!token.isNullOrBlank()) {
            val sep = if (path.contains('?')) '&' else '?'
            "$path${sep}token=${URLEncoder.encode(token, "UTF-8")}"
        } else {
            path
        }
        client.webSocket("$wsBaseUrl$authedPath") {
            for (frame in incoming) {
                if (frame is Frame.Text) {
                    val txt = frame.readText()
                    runCatching { json.decodeFromString<WsEventDto>(txt) }.getOrNull()?.let { emit(it) }
                }
            }
        }
    }
}
