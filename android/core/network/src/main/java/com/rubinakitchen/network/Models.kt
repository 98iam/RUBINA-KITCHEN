package com.rubinakitchen.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: String,
    val name: String,
    val phone: String,
    val role: String,
)

@Serializable
data class AuthResponse(
    val token: String,
    val user: UserDto,
)

@Serializable
data class KitchenSettingsDto(
    @SerialName("kitchen_name") val kitchenName: String = "RUBINA KITCHEN",
    val tagline: String = "Ghar jaisa khana",
    @SerialName("is_open") val isOpen: Int = 1,
    @SerialName("open_hours_text") val openHoursText: String = "11 AM–10 PM",
    @SerialName("area_name") val areaName: String = "Indiranagar",
    @SerialName("min_order_inr") val minOrderInr: Int = 150,
    @SerialName("delivery_fee_inr") val deliveryFeeInr: Int = 25,
    @SerialName("free_delivery_above_inr") val freeDeliveryAboveInr: Int = 250,
    @SerialName("delivery_radius_km") val deliveryRadiusKm: Double = 3.0,
    @SerialName("kitchen_lat") val kitchenLat: Double = 12.9784,
    @SerialName("kitchen_lng") val kitchenLng: Double = 77.6408,
    @SerialName("kitchen_phone") val kitchenPhone: String = "+91 98765 43210",
    @SerialName("rider_name") val riderName: String = "Ramesh Kumar",
    @SerialName("rider_phone") val riderPhone: String = "+91 98765 00001",
)

@Serializable
data class CategoryDto(
    val id: String,
    val name: String,
    @SerialName("sort_order") val sortOrder: Int = 0,
)

@Serializable
data class AddOnDto(
    val id: String,
    @SerialName("menu_item_id") val menuItemId: String = "",
    val name: String,
    @SerialName("price_inr") val priceInr: Int,
)

@Serializable
data class OfferDto(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val active: Int = 1,
)

@Serializable
data class MenuItemDto(
    val id: String,
    @SerialName("category_id") val categoryId: String,
    val name: String,
    val description: String,
    @SerialName("price_inr") val priceInr: Int,
    @SerialName("image_url") val imageUrl: String,
    @SerialName("is_veg") val isVeg: Int = 1,
    @SerialName("is_special") val isSpecial: Int = 0,
    @SerialName("special_note") val specialNote: String = "",
    @SerialName("in_stock") val inStock: Int = 1,
    @SerialName("stock_note") val stockNote: String = "",
    @SerialName("prep_mins") val prepMins: Int = 25,
    @SerialName("is_popular") val isPopular: Int = 0,
    @SerialName("add_ons") val addOns: List<AddOnDto> = emptyList(),
    @SerialName("is_favorite") val isFavorite: Boolean = false,
)

@Serializable
data class MenuResponse(
    val settings: KitchenSettingsDto = KitchenSettingsDto(),
    val categories: List<CategoryDto> = emptyList(),
    val offers: List<OfferDto> = emptyList(),
    val items: List<MenuItemDto> = emptyList(),
)

@Serializable
data class AddressDto(
    val id: String,
    val label: String,
    @SerialName("flat_no") val flatNo: String,
    val area: String,
    val landmark: String = "",
    val pincode: String = "",
    val lat: Double? = null,
    val lng: Double? = null,
    @SerialName("is_default") val isDefault: Int = 0,
)

@Serializable
data class OrderItemDto(
    val id: String = "",
    @SerialName("menu_item_id") val menuItemId: String,
    @SerialName("name_snapshot") val nameSnapshot: String = "",
    @SerialName("unit_price_inr") val unitPriceInr: Int = 0,
    val quantity: Int,
    @SerialName("spice_level") val spiceLevel: String = "Medium",
    @SerialName("addons_json") val addonsJson: String = "[]",
)

@Serializable
data class OrderDto(
    val id: String,
    @SerialName("order_code") val orderCode: String,
    @SerialName("customer_name") val customerName: String = "",
    @SerialName("customer_phone") val customerPhone: String = "",
    @SerialName("address_snapshot") val addressSnapshot: String = "",
    val lat: Double? = null,
    val lng: Double? = null,
    @SerialName("delivery_slot") val deliverySlot: String = "ASAP (25-30 min)",
    @SerialName("cooking_note") val cookingNote: String = "",
    @SerialName("subtotal_inr") val subtotalInr: Int = 0,
    @SerialName("delivery_fee_inr") val deliveryFeeInr: Int = 0,
    @SerialName("total_inr") val totalInr: Int = 0,
    val status: String = "PENDING",
    @SerialName("rider_name") val riderName: String = "Ramesh Kumar",
    @SerialName("rider_phone") val riderPhone: String = "+91 98765 00001",
    @SerialName("rider_lat") val riderLat: Double? = null,
    @SerialName("rider_lng") val riderLng: Double? = null,
    @SerialName("eta_mins") val etaMins: Int = 25,
    @SerialName("created_at") val createdAt: String = "",
    val items: List<OrderItemDto> = emptyList(),
)

@Serializable
data class CreateOrderItemReq(
    @SerialName("menu_item_id") val menuItemId: String,
    val quantity: Int,
    @SerialName("spice_level") val spiceLevel: String = "Medium",
    @SerialName("addon_ids") val addonIds: List<String> = emptyList(),
)

@Serializable
data class CreateOrderReq(
    @SerialName("address_snapshot") val addressSnapshot: String,
    val lat: Double? = null,
    val lng: Double? = null,
    @SerialName("delivery_slot") val deliverySlot: String = "ASAP (25-30 min)",
    @SerialName("cooking_note") val cookingNote: String = "",
    val items: List<CreateOrderItemReq>,
)

@Serializable
data class CreateOrderRes(
    val id: String,
    @SerialName("order_code") val orderCode: String,
    @SerialName("total_inr") val totalInr: Int,
    val status: String,
)

@Serializable
data class WsEventDto(
    val type: String,
    @SerialName("order_id") val orderId: String? = null,
    @SerialName("order_code") val orderCode: String? = null,
    val status: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    @SerialName("eta_mins") val etaMins: Int? = null,
    @SerialName("total_inr") val totalInr: Int? = null,
    @SerialName("customer_name") val customerName: String? = null,
)

@Serializable
data class AppVersionDto(
    val app: String = "",
    val versionCode: Int,
    val versionName: String = "",
    val apkUrl: String,
    val sha256: String = "",
    val notes: String = "",
    val sizeBytes: Long? = null,
)
