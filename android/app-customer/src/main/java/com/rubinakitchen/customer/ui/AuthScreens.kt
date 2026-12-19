package com.rubinakitchen.customer.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.rubinakitchen.design.BackHeader
import com.rubinakitchen.design.RubinaCard
import com.rubinakitchen.design.RubinaErrorBanner
import com.rubinakitchen.design.RubinaFonts
import com.rubinakitchen.design.RubinaPrimaryButton
import com.rubinakitchen.design.ThemeToggleChip
import com.rubinakitchen.design.rubina
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/* ------------------------------------------------------------------ */
/*  Splash                                                             */
/* ------------------------------------------------------------------ */

@Composable
fun SplashScreen(
    isDark: Boolean,
    onToggleDark: () -> Unit,
    onFinished: () -> Unit,
) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    LaunchedEffect(Unit) {
        delay(1200)
        currentOnFinished()
    }
    val rubina = MaterialTheme.rubina
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad),
        ) {
            // Warm ambient glows
            Box(
                Modifier
                    .size(300.dp)
                    .offset(x = 200.dp, y = (-90).dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
            )
            Box(
                Modifier
                    .size(260.dp)
                    .offset(x = (-120).dp, y = 560.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.09f)),
            )

            Box(modifier = Modifier.align(Alignment.TopEnd).padding(20.dp)) {
                ThemeToggleChip(isDark = isDark, onToggle = onToggleDark)
            }

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = Color.Transparent,
                    shadowElevation = 18.dp,
                    modifier = Modifier.size(112.dp),
                ) {
                    Image(
                        painter = painterResource(com.rubinakitchen.design.R.drawable.ic_rubina_logo),
                        contentDescription = "RUBINA KITCHEN",
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    "Rubina Kitchen",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    "GHAR JAISA KHANA",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 3.sp,
                    color = rubina.saffronDeep,
                )
                Spacer(Modifier.height(14.dp))
                Surface(shape = CircleShape, color = rubina.forestSoft) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(rubina.veg))
                        Text("100% Home Kitchen", style = MaterialTheme.typography.labelSmall, color = rubina.forest)
                    }
                }
            }

            Column(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularProgressIndicator(
                    color = rubina.saffron,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    "Warm meals · Cash on Delivery",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Onboarding                                                         */
/* ------------------------------------------------------------------ */

private data class SlideData(val badge: String, val title: String, val desc: String, val imageUrl: String)

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val rubina = MaterialTheme.rubina
    val slides = remember {
        listOf(
            SlideData(
                "Cooked fresh daily",
                "Fresh Home-Cooked Food",
                "Wholesome Indian meals cooked fresh in one trusted kitchen with pure spices and zero shortcuts.",
                "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=900&q=80",
            ),
            SlideData(
                "Pay at door",
                "Easy Ordering, Pay at Door",
                "Browse daily specials, customize your spice level or extra rotis, and pay cash when your meal arrives.",
                "https://images.unsplash.com/photo-1631452180519-c014fe946bc7?w=900&q=80",
            ),
            SlideData(
                "Live tracking",
                "Follow Every Step",
                "Watch your meal move from the kitchen to your doorstep with live rider location and ETA.",
                "https://images.unsplash.com/photo-1603894584373-5ac82b2ae398?w=900&q=80",
            ),
        )
    }
    val pagerState = rememberPagerState { slides.size }
    val scope = rememberCoroutineScope()

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Image(
                        painter = painterResource(com.rubinakitchen.design.R.drawable.ic_rubina_logo),
                        contentDescription = null,
                        modifier = Modifier.size(38.dp),
                    )
                    Column {
                        Text("Rubina Kitchen", style = MaterialTheme.typography.titleMedium)
                        Text("GHAR JAISA KHANA", style = MaterialTheme.typography.labelSmall, letterSpacing = 1.6.sp, color = rubina.inkMuted)
                    }
                }
                TextButton(onClick = onComplete) {
                    Text("Skip", style = MaterialTheme.typography.labelLarge, color = rubina.inkMuted)
                }
            }

            HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { idx ->
                val s = slides[idx]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(330.dp)
                            .clip(RoundedCornerShape(28.dp)),
                    ) {
                        AsyncImage(
                            model = s.imageUrl,
                            contentDescription = s.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to Color.Transparent,
                                        0.55f to Color.Transparent,
                                        1f to Color(0xCC140E06),
                                    ),
                                ),
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(Icons.Default.Restaurant, contentDescription = null, tint = rubina.saffron, modifier = Modifier.size(14.dp))
                                Text(s.badge, style = MaterialTheme.typography.labelSmall, color = rubina.forest)
                            }
                        }
                        Text(
                            text = "0${idx + 1} / 0${slides.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(16.dp),
                        )
                    }
                    Spacer(Modifier.height(26.dp))
                    Text(
                        text = s.title,
                        style = MaterialTheme.typography.displaySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = s.desc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(slides.size) { i ->
                        val active = pagerState.currentPage == i
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(7.dp)
                                .width(if (active) 26.dp else 7.dp)
                                .clip(CircleShape)
                                .background(if (active) rubina.saffron else rubina.hairline),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (pagerState.currentPage > 0) {
                        Surface(
                            onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) } },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, rubina.hairline),
                            modifier = Modifier.height(52.dp),
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 18.dp), contentAlignment = Alignment.Center) {
                                Text("Back", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    RubinaPrimaryButton(
                        text = if (pagerState.currentPage == slides.lastIndex) "Get Started" else "Next",
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        onClick = {
                            if (pagerState.currentPage < slides.lastIndex) {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            } else {
                                onComplete()
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Login                                                              */
/* ------------------------------------------------------------------ */

@Composable
fun LoginScreen(
    loading: Boolean,
    error: String?,
    isDark: Boolean,
    onToggleDark: () -> Unit,
    onGoSignUp: () -> Unit,
    onGoogleSignIn: (String) -> Unit,
) {
    val rubina = MaterialTheme.rubina
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var googleLoading by remember { mutableStateOf(false) }
    var googleError by remember { mutableStateOf<String?>(null) }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }
    LaunchedEffect(Unit) {
        val perms = buildList {
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        permLauncher.launch(perms.toTypedArray())
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad),
        ) {
            Box(
                Modifier
                    .size(280.dp)
                    .offset(x = 190.dp, y = (-80).dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.09f)),
            )
            Box(
                Modifier
                    .size(240.dp)
                    .offset(x = (-110).dp, y = 600.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)),
            )

            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 12.dp)) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Image(
                                painter = painterResource(com.rubinakitchen.design.R.drawable.ic_rubina_logo),
                                contentDescription = "RUBINA KITCHEN",
                                modifier = Modifier.size(40.dp),
                            )
                            Column {
                                Text("Rubina Kitchen", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "GHAR JAISA KHANA",
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 1.6.sp,
                                    color = rubina.inkMuted,
                                )
                            }
                        }
                        ThemeToggleChip(isDark = isDark, onToggle = onToggleDark)
                    }

                    Spacer(Modifier.height(48.dp))
                    Text("WELCOME BACK", style = MaterialTheme.typography.labelSmall, letterSpacing = 2.sp, color = rubina.saffronDeep)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Ghar ka khana,\nat your door.",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Sign in with your Google account to order today's fresh home-cooked meal.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(Modifier.height(34.dp))

                    val shownError = googleError ?: error
                    if (!shownError.isNullOrBlank()) {
                        RubinaErrorBanner(shownError)
                        Spacer(Modifier.height(12.dp))
                    }

                    if (loading || googleLoading) {
                        Box(modifier = Modifier.fillMaxWidth().height(52.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = rubina.saffron, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
                        }
                    } else {
                        RubinaPrimaryButton(
                            text = "Continue with Google",
                            icon = Icons.Default.AccountCircle,
                            onClick = {
                                scope.launch {
                                    googleLoading = true
                                    googleError = null
                                    fetchGoogleIdToken(context)
                                        .onSuccess { onGoogleSignIn(it) }
                                        .onFailure { googleError = it.message ?: "Google sign-in failed" }
                                    googleLoading = false
                                }
                            },
                            enabled = !loading,
                        )
                    }

                    Spacer(Modifier.height(28.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("New here?", style = MaterialTheme.typography.bodyMedium, color = rubina.inkMuted)
                        TextButton(onClick = onGoSignUp) {
                            Text("Create an account", style = MaterialTheme.typography.labelLarge, color = rubina.saffronDeep)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                // Trust strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TrustItem(Icons.Default.Restaurant, "Cooked fresh")
                    TrustItem(Icons.Default.Payments, "Pay at door")
                    TrustItem(Icons.Default.LocationOn, "Local delivery")
                }
            }
        }
    }
}

@Composable
private fun TrustItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.rubina.veg, modifier = Modifier.size(14.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.rubina.inkMuted)
    }
}

/* ------------------------------------------------------------------ */
/*  Sign up (Google account)                                           */
/* ------------------------------------------------------------------ */

@Composable
fun SignUpScreen(
    loading: Boolean,
    error: String?,
    onBack: () -> Unit,
    onGoogleSignIn: (String) -> Unit,
) {
    val rubina = MaterialTheme.rubina
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var googleLoading by remember { mutableStateOf(false) }
    var googleError by remember { mutableStateOf<String?>(null) }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState()),
        ) {
            BackHeader(
                title = "Create account",
                subtitle = "RUBINA KITCHEN",
                onBack = onBack,
            )
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text(
                    "Join the table",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Get fresh home-cooked thalis and curries delivered to your door.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(20.dp))

                RubinaCard {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(rubina.saffronSoft)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = rubina.saffronDeep, modifier = Modifier.size(16.dp))
                            Text(
                                "Create your account in one tap with Google — no phone number or password needed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = rubina.saffronDeep,
                            )
                        }

                        val err = googleError ?: error
                        if (!err.isNullOrBlank()) {
                            RubinaErrorBanner(err)
                        }

                        if (loading || googleLoading) {
                            Box(Modifier.fillMaxWidth().height(52.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = rubina.saffron, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
                            }
                        } else {
                            RubinaPrimaryButton(
                                text = "Continue with Google",
                                icon = Icons.Default.AccountCircle,
                                onClick = {
                                    scope.launch {
                                        googleLoading = true
                                        googleError = null
                                        fetchGoogleIdToken(context)
                                            .onSuccess { onGoogleSignIn(it) }
                                            .onFailure { googleError = it.message ?: "Google sign-in failed" }
                                        googleLoading = false
                                    }
                                },
                                enabled = !loading,
                            )
                        }
                    }
                }
            }
        }
    }
}
