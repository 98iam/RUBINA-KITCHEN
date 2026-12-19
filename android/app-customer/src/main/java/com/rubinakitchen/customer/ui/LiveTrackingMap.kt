package com.rubinakitchen.customer.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.ColorFilter
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.view.MotionEvent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.rubinakitchen.customer.R
import com.rubinakitchen.design.rubina
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/* ------------------------------------------------------------------ */
/*  Live delivery map (real OpenStreetMap tiles, no billing account)   */
/* ------------------------------------------------------------------ */

/**
 * A real, interactive map for live order tracking.
 *
 * Tiles come straight from OpenStreetMap, so the screen works without any map
 * API key, billing account or payment method. The route is fetched from OSRM
 * (with a straight-line fallback) and the rider marker snaps onto that road
 * route, glides along it, turns to face the direction of travel and the map
 * gently follows the rider between the GPS updates pushed by the kitchen app.
 */
@Composable
fun LiveDeliveryMap(
    status: String,
    riderLat: Double?,
    riderLng: Double?,
    destLat: Double?,
    destLng: Double?,
    kitchenLat: Double,
    kitchenLng: Double,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val rubina = MaterialTheme.rubina
    val isDark = rubina.isDark
    val surface = MaterialTheme.colorScheme.surface
    val holder = remember { LiveMapHolder() }

    val kitchenPoint = remember(kitchenLat, kitchenLng) { GeoPoint(kitchenLat, kitchenLng) }
    val destination = remember(destLat, destLng) {
        if (destLat != null && destLng != null) GeoPoint(destLat, destLng) else null
    }

    // Show the direct line immediately, then replace it with the real road route.
    var routePoints by remember(kitchenLat, kitchenLng, destLat, destLng) {
        mutableStateOf(
            if (destination != null) listOf(kitchenPoint, destination) else emptyList(),
        )
    }
    LaunchedEffect(kitchenLat, kitchenLng, destLat, destLng) {
        if (destination == null) {
            routePoints = emptyList()
            return@LaunchedEffect
        }
        routePoints = fetchRoadRoute(kitchenPoint, destination)
    }
    val routeCumulative = remember(routePoints) { routeCumulativeMeters(routePoints) }

    // Live rider: snap the GPS fix onto the road route, then glide along it.
    val targetRider = remember(riderLat, riderLng) {
        if (riderLat != null && riderLng != null) GeoPoint(riderLat, riderLng) else null
    }
    val targetFraction = remember(targetRider, routePoints, routeCumulative) {
        val target = targetRider
        if (target != null && routePoints.size >= 2 && routeCumulative.size >= 2) {
            fractionAlongRoute(target, routePoints, routeCumulative)
        } else {
            null
        }
    }
    val riderRouteAnim = remember { Animatable(1f) }
    var riderFromFraction by remember { mutableStateOf<Float?>(null) }
    var riderToFraction by remember { mutableStateOf<Float?>(null) }
    LaunchedEffect(targetFraction) {
        val target = targetFraction ?: return@LaunchedEffect
        val previous = riderToFraction
        if (previous == null) {
            riderFromFraction = target
            riderToFraction = target
            riderRouteAnim.snapTo(1f)
            return@LaunchedEffect
        }
        if (abs(previous - target) < 0.00001f) return@LaunchedEffect
        riderFromFraction = lerpFloat(riderFromFraction ?: previous, previous, riderRouteAnim.value)
        riderToFraction = target
        riderRouteAnim.snapTo(0f)
        riderRouteAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2600, easing = LinearEasing),
        )
    }
    val animatedFraction = riderRouteAnim.value
    val riderOnRoute = if (
        routePoints.size >= 2 &&
        routeCumulative.size >= 2 &&
        riderFromFraction != null &&
        riderToFraction != null
    ) {
        routePositionAtFraction(
            routePoints,
            routeCumulative,
            lerpFloat(riderFromFraction!!, riderToFraction!!, animatedFraction),
        )
    } else {
        null
    }
    // Until the first GPS fix arrives, park the rider at the kitchen.
    val riderPoint = when {
        status == "OUT_FOR_DELIVERY" -> riderOnRoute?.point ?: kitchenPoint
        status == "DELIVERED" -> null
        else -> null
    }
    val riderBearing = riderOnRoute?.bearing

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                // Configure osmdroid storage + identification before the first tile request.
                Configuration.getInstance().load(
                    ctx.applicationContext,
                    ctx.getSharedPreferences("osmdroid", Context.MODE_PRIVATE),
                )
                Configuration.getInstance().userAgentValue =
                    "RUBINA-KITCHEN/1.0 (${ctx.packageName})"
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    overlayManager.tilesOverlay.setColorFilter(mapColorFilter(isDark))
                    holder.darkFilter = isDark
                    setMultiTouchControls(true)
                    setTilesScaledToDpi(true)
                    setUseDataConnection(true)
                    minZoomLevel = 3.0
                    maxZoomLevel = 19.0
                    controller.setZoom(15.5)
                    controller.setCenter(
                        destination?.let {
                            GeoPoint(
                                (kitchenLat + it.latitude) / 2.0,
                                (kitchenLng + it.longitude) / 2.0,
                            )
                        } ?: kitchenPoint,
                    )
                    setOnTouchListener { _, event ->
                        if (
                            event.actionMasked == MotionEvent.ACTION_DOWN ||
                            event.actionMasked == MotionEvent.ACTION_MOVE
                        ) {
                            holder.userInteracted = true
                        }
                        false
                    }
                    holder.map = this
                }
            },
            update = { map ->
                if (holder.darkFilter != isDark) {
                    map.overlayManager.tilesOverlay.setColorFilter(mapColorFilter(isDark))
                    holder.darkFilter = isDark
                }

                // Road route (underlay + warm saffron line), kept below the markers.
                if (routePoints.isNotEmpty()) {
                    if (holder.routeUnder == null) {
                        val under = Polyline(map).apply {
                            outlinePaint.color = surface.toArgb()
                            outlinePaint.strokeWidth = 14f * context.resources.displayMetrics.density
                            outlinePaint.strokeCap = Paint.Cap.ROUND
                            outlinePaint.strokeJoin = Paint.Join.ROUND
                            setPoints(routePoints)
                        }
                        holder.routeUnder = under
                        map.overlays.add(0, under)
                    }
                    if (holder.routeLine == null) {
                        val line = Polyline(map).apply {
                            outlinePaint.color = rubina.saffron.toArgb()
                            outlinePaint.strokeWidth = 8f * context.resources.displayMetrics.density
                            outlinePaint.strokeCap = Paint.Cap.ROUND
                            outlinePaint.strokeJoin = Paint.Join.ROUND
                            setPoints(routePoints)
                        }
                        holder.routeLine = line
                        map.overlays.add(1, line)
                    }
                    if (holder.routePoints !== routePoints) {
                        holder.routeUnder?.setPoints(routePoints)
                        holder.routeLine?.setPoints(routePoints)
                        holder.routePoints = routePoints
                    }
                    if (!holder.fitted) {
                        holder.fitted = true
                        // Keep the first fix parked in the "already followed" slot so
                        // the initial route fit isn't interrupted by an auto-follow pan.
                        holder.lastFollowTarget = targetRider
                        fitRoute(map, routePoints)
                    }
                }

                // Kitchen marker.
                if (holder.kitchen == null) {
                    holder.kitchen = map.addBadgeMarker(
                        context = context,
                        point = kitchenPoint,
                        iconRes = R.drawable.ic_map_restaurant,
                        fillColor = rubina.forest.toArgb(),
                        sizeDp = 40,
                        title = "Rubina Kitchen",
                    )
                }
                holder.kitchen?.position = kitchenPoint

                // Customer's home marker.
                if (destination != null) {
                    if (holder.home == null) {
                        holder.home = map.addBadgeMarker(
                            context = context,
                            point = destination,
                            iconRes = R.drawable.ic_map_home,
                            fillColor = rubina.saffron.toArgb(),
                            sizeDp = 40,
                            title = "Delivery address",
                        )
                    }
                    holder.home?.position = destination
                } else if (holder.home != null) {
                    map.overlays.remove(holder.home)
                    holder.home = null
                }

                // Live rider marker: follows the road route and faces its heading.
                if (riderPoint != null) {
                    if (holder.rider == null) {
                        holder.rider = map.addBadgeMarker(
                            context = context,
                            point = riderPoint,
                            iconRes = R.drawable.ic_map_scooter,
                            fillColor = rubina.terracotta.toArgb(),
                            sizeDp = 46,
                            title = "Delivery partner",
                        )
                    }
                    holder.rider?.apply {
                        position = riderPoint
                        rotation = if (riderBearing != null) riderBearing - 90f else 0f
                    }
                } else if (holder.rider != null) {
                    map.overlays.remove(holder.rider)
                    holder.rider = null
                }

                // Gently follow each new rider GPS fix until the user pans the map.
                if (status == "OUT_FOR_DELIVERY" && targetRider != null && holder.fitted) {
                    val last = holder.lastFollowTarget
                    if (last == null) {
                        holder.lastFollowTarget = targetRider
                    } else if (!sameGeo(last, targetRider)) {
                        holder.lastFollowTarget = targetRider
                        if (!holder.userInteracted) {
                            map.controller.animateTo(
                                riderOnRoute?.point ?: targetRider,
                                map.zoomLevelDouble,
                                2600L,
                            )
                        }
                    }
                }

                map.invalidate()
            },
        )

        // Recenter control: fits the whole route and resumes following the rider.
        Surface(
            shape = CircleShape,
            color = surface.copy(alpha = 0.96f),
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, rubina.hairline),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 38.dp)
                .size(40.dp)
                .clip(CircleShape)
                .clickable {
                    val map = holder.map ?: return@clickable
                    holder.userInteracted = false
                    holder.lastFollowTarget = targetRider
                    val points = buildList {
                        add(kitchenPoint)
                        destination?.let { add(it) }
                        riderPoint?.let { add(it) }
                    }
                    fitRoute(map, points, animated = true)
                },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Recenter map",
                    tint = rubina.forest,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        // OpenStreetMap attribution.
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = surface.copy(alpha = 0.82f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 10.dp, bottom = 38.dp),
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

    DisposableEffect(Unit) {
        onDispose { holder.map?.onDetach() }
    }
}

/* ------------------------------------------------------------------ */
/*  Live location chip                                                 */
/* ------------------------------------------------------------------ */

/**
 * Compact "LIVE" chip with a gently pulsing dot and the remaining distance.
 */
@Composable
fun LiveLocationChip(
    distanceKm: Double? = null,
    modifier: Modifier = Modifier,
) {
    val rubina = MaterialTheme.rubina
    val infinite = rememberInfiniteTransition(label = "liveChipPulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "liveDotAlpha",
    )
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shadowElevation = 4.dp,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(rubina.veg.copy(alpha = pulse)),
            )
            Text(
                text = if (distanceKm != null) {
                    "LIVE · ${formatDistance(distanceKm).uppercase(Locale.US)}"
                } else {
                    "LIVE LOCATION"
                },
                style = MaterialTheme.typography.labelSmall,
                color = rubina.veg,
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Map helpers                                                        */
/* ------------------------------------------------------------------ */

private class LiveMapHolder {
    var map: MapView? = null
    var darkFilter: Boolean? = null
    var routeUnder: Polyline? = null
    var routeLine: Polyline? = null
    var routePoints: List<GeoPoint>? = null
    var kitchen: Marker? = null
    var home: Marker? = null
    var rider: Marker? = null
    var fitted = false
    var userInteracted = false
    var lastFollowTarget: GeoPoint? = null
}

/**
 * Warm Ghar map grade: light tiles are slightly desaturated and tinted cream;
 * dark mode gets a softer warm inversion instead of harsh black/white.
 */
internal fun mapColorFilter(dark: Boolean): ColorFilter {
    val saturation = ColorMatrix().apply { setSaturation(if (dark) 0.45f else 0.55f) }
    val grade = if (dark) {
        ColorMatrix(
            floatArrayOf(
                -1f, 0f, 0f, 0f, 236f,
                0f, -1f, 0f, 0f, 230f,
                0f, 0f, -1f, 0f, 220f,
                0f, 0f, 0f, 1f, 0f,
            ),
        )
    } else {
        ColorMatrix(
            floatArrayOf(
                1.04f, 0f, 0f, 0f, 8f,
                0f, 1.00f, 0f, 0f, 3f,
                0f, 0f, 0.90f, 0f, -4f,
                0f, 0f, 0f, 1f, 0f,
            ),
        )
    }
    saturation.postConcat(grade)
    return ColorMatrixColorFilter(saturation)
}

internal fun MapView.addBadgeMarker(
    context: android.content.Context,
    point: GeoPoint,
    iconRes: Int,
    fillColor: Int,
    sizeDp: Int,
    title: String,
): Marker {
    val marker = Marker(this).apply {
        position = point
        this.title = title
        icon = badgeDrawable(context, iconRes, fillColor, sizeDp)
        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
        setInfoWindow(null)
        setOnMarkerClickListener { _, _ -> true }
    }
    overlays.add(marker)
    return marker
}

private fun badgeDrawable(
    context: android.content.Context,
    iconRes: Int,
    fillColor: Int,
    sizeDp: Int,
): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val size = (sizeDp * density).roundToInt()
    val center = size / 2f
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Soft drop shadow.
    paint.color = AndroidColor.argb(34, 0, 0, 0)
    canvas.drawCircle(center, center + 1.6f * density, center, paint)

    // White ring + warm fill.
    paint.color = AndroidColor.WHITE
    canvas.drawCircle(center, center, center, paint)
    paint.color = fillColor
    canvas.drawCircle(center, center, center - 2.6f * density, paint)

    // Centered Material icon.
    val icon = ContextCompat.getDrawable(context, iconRes)
    if (icon != null) {
        val inset = (size * 0.24f).roundToInt()
        icon.setBounds(inset, inset, size - inset, size - inset)
        icon.draw(canvas)
    }
    return BitmapDrawable(context.resources, bitmap)
}

private fun fitRoute(map: MapView, points: List<GeoPoint>, animated: Boolean = false) {
    if (points.isEmpty()) return
    var north = points.maxOf { it.latitude }
    var south = points.minOf { it.latitude }
    var east = points.maxOf { it.longitude }
    var west = points.minOf { it.longitude }
    val latPad = max(0.0012, (north - south) * 0.22)
    val lngPad = max(0.0012, (east - west) * 0.22)
    north += latPad
    south -= latPad
    east += lngPad
    west -= lngPad
    val bounds = BoundingBox(north, east, south, west)
    map.post { map.zoomToBoundingBox(bounds, animated, 96) }
}

/* ------------------------------------------------------------------ */
/*  Route geometry                                                     */
/* ------------------------------------------------------------------ */

private data class RoutePosition(val point: GeoPoint, val bearing: Float)

private fun lerpGeo(from: GeoPoint, to: GeoPoint, t: Float): GeoPoint = GeoPoint(
    from.latitude + (to.latitude - from.latitude) * t,
    from.longitude + (to.longitude - from.longitude) * t,
)

private fun lerpFloat(a: Float, b: Float, t: Float): Float = a + (b - a) * t

private fun sameGeo(a: GeoPoint, b: GeoPoint): Boolean =
    abs(a.latitude - b.latitude) < 1e-7 && abs(a.longitude - b.longitude) < 1e-7

private fun routeCumulativeMeters(points: List<GeoPoint>): DoubleArray {
    if (points.isEmpty()) return DoubleArray(0)
    val cumulative = DoubleArray(points.size)
    for (i in 1 until points.size) {
        cumulative[i] = cumulative[i - 1] + haversineKm(
            points[i - 1].latitude,
            points[i - 1].longitude,
            points[i].latitude,
            points[i].longitude,
        ) * 1000.0
    }
    return cumulative
}

/** Returns where [target] projects onto the route as a 0..1 fraction of its length. */
private fun fractionAlongRoute(
    target: GeoPoint,
    points: List<GeoPoint>,
    cumulative: DoubleArray,
): Float {
    val total = cumulative.lastOrNull() ?: return 0f
    if (total <= 0.0 || points.size < 2) return 0f
    val lngScale = cos(Math.toRadians(target.latitude)) * (111_320.0 / 110_540.0)
    var bestDistSq = Double.MAX_VALUE
    var bestAlong = 0.0
    for (i in 0 until points.size - 1) {
        val a = points[i]
        val b = points[i + 1]
        val ax = (a.longitude - target.longitude) * lngScale
        val ay = a.latitude - target.latitude
        val bx = (b.longitude - target.longitude) * lngScale
        val by = b.latitude - target.latitude
        val dx = bx - ax
        val dy = by - ay
        val lenSq = dx * dx + dy * dy
        val t = if (lenSq <= 1e-18) 0.0 else ((-ax * dx) + (-ay * dy)) / lenSq
        val clamped = t.coerceIn(0.0, 1.0)
        val px = ax + dx * clamped
        val py = ay + dy * clamped
        val distSq = px * px + py * py
        if (distSq < bestDistSq) {
            bestDistSq = distSq
            bestAlong = cumulative[i] + clamped * (cumulative[i + 1] - cumulative[i])
        }
    }
    return (bestAlong / total).toFloat().coerceIn(0f, 1f)
}

private fun routePointAtDistance(
    points: List<GeoPoint>,
    cumulative: DoubleArray,
    distance: Double,
): GeoPoint? {
    if (points.isEmpty()) return null
    val total = cumulative.last()
    if (points.size == 1 || total <= 0.0) return points[0]
    val d = distance.coerceIn(0.0, total)
    var index = 0
    while (index < points.size - 2 && cumulative[index + 1] < d) index++
    val segStart = cumulative[index]
    val segLength = cumulative[index + 1] - segStart
    val t = if (segLength <= 0.0) 0f else ((d - segStart) / segLength).toFloat().coerceIn(0f, 1f)
    return lerpGeo(points[index], points[index + 1], t)
}

private fun routePositionAtFraction(
    points: List<GeoPoint>,
    cumulative: DoubleArray,
    fraction: Float,
): RoutePosition? {
    if (points.isEmpty()) return null
    if (points.size == 1) return RoutePosition(points[0], 0f)
    val total = cumulative.last()
    if (total <= 0.0) return RoutePosition(points[0], 0f)
    val f = fraction.coerceIn(0f, 1f)
    val point = routePointAtDistance(points, cumulative, f * total) ?: points[0]
    val ahead = routePointAtDistance(
        points,
        cumulative,
        (f + 0.004f).coerceAtMost(1f) * total,
    ) ?: point
    val behind = routePointAtDistance(
        points,
        cumulative,
        (f - 0.004f).coerceAtLeast(0f) * total,
    ) ?: point
    val bearing = if (!sameGeo(behind, ahead)) bearingDegrees(behind, ahead) else 0f
    return RoutePosition(point, bearing)
}

private fun bearingDegrees(from: GeoPoint, to: GeoPoint): Float {
    val lat1 = Math.toRadians(from.latitude)
    val lat2 = Math.toRadians(to.latitude)
    val dLon = Math.toRadians(to.longitude - from.longitude)
    val y = sin(dLon) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
    return ((Math.toDegrees(atan2(y, x)) + 360.0) % 360.0).toFloat()
}

private val routeCache = ConcurrentHashMap<String, List<GeoPoint>>()

/**
 * Fetches a road-following route from the public OSRM server. Falls back to a
 * straight line if the service is unreachable, so tracking always renders.
 */
private suspend fun fetchRoadRoute(from: GeoPoint, to: GeoPoint): List<GeoPoint> {
    val key = String.format(
        Locale.US,
        "%.5f,%.5f;%.5f,%.5f",
        from.latitude,
        from.longitude,
        to.latitude,
        to.longitude,
    )
    routeCache[key]?.let { return it }
    val fallback = listOf(from, to)
    val route = withContext(Dispatchers.IO) {
        runCatching {
            val url = URL(
                "https://router.project-osrm.org/route/v1/driving/" +
                    "${from.longitude},${from.latitude};${to.longitude},${to.latitude}" +
                    "?overview=full&geometries=geojson",
            )
            val connection = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("User-Agent", "RUBINA-KITCHEN/1.0")
            }
            try {
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val coordinates = JSONObject(body)
                    .getJSONArray("routes")
                    .getJSONObject(0)
                    .getJSONObject("geometry")
                    .getJSONArray("coordinates")
                buildList {
                    for (i in 0 until coordinates.length()) {
                        val pair = coordinates.getJSONArray(i)
                        add(GeoPoint(pair.getDouble(1), pair.getDouble(0)))
                    }
                }.ifEmpty { fallback }
            } finally {
                connection.disconnect()
            }
        }.getOrDefault(fallback)
    }
    routeCache[key] = route
    return route
}

internal fun haversineKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2) * sin(dLng / 2)
    return 2 * earthRadiusKm * asin(sqrt(a))
}

private fun formatDistance(km: Double): String =
    if (km < 1.0) "${(km * 1000).roundToInt()} m"
    else String.format(Locale.US, "%.1f km", km)
