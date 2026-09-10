package com.mncdev.electricalcalculatorpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.ui.res.stringResource
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.CircleShape

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.platform.LocalConfiguration
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import androidx.compose.ui.platform.LocalContext
import android.content.res.Configuration
import java.util.Locale
import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.google.android.play.core.review.ReviewManagerFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

fun getActiveAppLanguage(context: Context): String {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val localeManager = context.getSystemService(Context.LOCALE_SERVICE) as? LocaleManager
        localeManager?.applicationLocales?.toLanguageTags() ?: ""
    } else {
        AppCompatDelegate.getApplicationLocales().toLanguageTags()
    }
}

fun setAppLanguage(context: Context, languageTag: String) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val localeManager = context.getSystemService(Context.LOCALE_SERVICE) as? LocaleManager
        val targetLocales = if (languageTag.isBlank()) {
            LocaleList.getEmptyLocaleList()
        } else {
            LocaleList.forLanguageTags(languageTag)
        }
        if (localeManager != null && localeManager.applicationLocales.toLanguageTags() != targetLocales.toLanguageTags()) {
            localeManager.applicationLocales = targetLocales
        }
    } else {
        val targetLocales = if (languageTag.isBlank()) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(languageTag)
        }
        if (AppCompatDelegate.getApplicationLocales().toLanguageTags() != targetLocales.toLanguageTags()) {
            AppCompatDelegate.setApplicationLocales(targetLocales)
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val themeManager = remember { ThemeManager(applicationContext) }
            val themeMode by themeManager.themeFlow.collectAsState(initial = ThemeMode.LIGHT)
            val prefs = remember { UserPreferences(applicationContext) }
            val initialLanguage = remember { getActiveAppLanguage(applicationContext) }
            val currentSavedLanguage by prefs.languageFlow.collectAsState(initial = initialLanguage)

            val localizedContext = remember(currentSavedLanguage) {
                if (currentSavedLanguage.isBlank()) applicationContext
                else {
                    val locale = Locale.forLanguageTag(currentSavedLanguage)
                    Locale.setDefault(locale)
                    val config = Configuration(resources.configuration)
                    config.setLocale(locale)
                    config.setLayoutDirection(locale)
                    createConfigurationContext(config)
                }
            }
            val localizedConfiguration = remember(localizedContext) {
                localizedContext.resources.configuration
            }

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalConfiguration provides localizedConfiguration
            ) {
                ElectricalCalculatorTheme(themeMode) {
                    val vm: CalculatorViewModel = viewModel()
                    var showSplash by remember { mutableStateOf(true) }

                    LaunchedEffect(currentSavedLanguage) {
                        val activeTags = getActiveAppLanguage(applicationContext)
                        if (activeTags != currentSavedLanguage) {
                            setAppLanguage(applicationContext, currentSavedLanguage)
                        }
                    }

                    LaunchedEffect(Unit) {
                        delay(3200)
                        showSplash = false
                    }

                    Box(Modifier.fillMaxSize()) {
                        VoltCalcNavHost(themeManager, prefs, vm)
                        AnimatedVisibility(
                            visible = showSplash,
                            exit = fadeOut(animationSpec = tween(300, easing = EaseInOutCubic))
                        ) {
                            PremiumSplash()
                        }
                    }
                }
            }
        }
    }
}

// ─── Premium Animated Splash Screen (Blueprint to Reality) ──────────────────

private val BlueprintColor = Color(0xFF2563EB)
private val SecondaryCyan = Color(0xFF38BDF8)
private val PrimaryTextColor = Color(0xFF111827)
private val SecondaryTextColor = Color(0xFF6B7280)
private val AccentColor = Color(0xFFE0F2FE)

@Composable
private fun PremiumSplash() {
    val screen = rememberScreenInfo()

    // Animation States
    val bgAlpha = remember { Animatable(0f) }                    // Stage 1: background
    val gridAlpha = remember { Animatable(0f) }                  // Stage 2: grid
    val drawProgress = remember { Animatable(0f) }               // Stage 3: symbols
    val traceProgress = remember { Animatable(0f) }              // Stage 4: traces + pulse
    val transformAlpha = remember { Animatable(1f) }             // Stage 5: dissolve (1→0)
    val titleReveal = remember { Animatable(0f) }                // Stage 6: title
    val subtitleAlpha = remember { Animatable(0f) }              // Stage 7: subtitle

    // All stages launch in parallel with spec-aligned delays
    LaunchedEffect(Unit) {
        launch {
            // Stage 1 (0ms): Background fade in, 300ms
            bgAlpha.animateTo(1f, tween(300))
            // Stage 2 (300ms): Blueprint grid fades in, 400ms
            gridAlpha.animateTo(1f, tween(400))
        }
        launch {
            // Stage 3 (800ms): Engineering symbols draw, 800ms
            delay(800)
            drawProgress.animateTo(1f, tween(800, easing = LinearEasing))
        }
        launch {
            // Stage 4 (1600ms): Circuit connections form, 400ms
            delay(1600)
            traceProgress.animateTo(1f, tween(400, easing = LinearEasing))
        }
        launch {
            // Stage 5 (2000ms): Blueprint dissolves, 400ms
            delay(2000)
            transformAlpha.animateTo(0f, tween(400, easing = EaseInOutCubic))
        }
        launch {
            // Stage 6 (2200ms): App name reveals with fade+scale+blur, 600ms
            delay(2200)
            titleReveal.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
        }
        launch {
            // Stage 7 (2700ms): Subtitle fades in, 400ms
            delay(2700)
            subtitleAlpha.animateTo(1f, tween(400, easing = EaseInOutCubic))
        }
    }

    // Stage 8: Ambient glow — slow breathing, persists after dissolve
    val infiniteTransition = rememberInfiniteTransition()
    val ambientGlow by infiniteTransition.animateFloat(
        initialValue = 0.12f, targetValue = 0.25f,
        animationSpec = infiniteRepeatable(animation = tween(5000, easing = EaseInOutCubic), repeatMode = RepeatMode.Reverse)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = bgAlpha.value)),
        contentAlignment = Alignment.Center
    ) {
        // Stage 1: Very light blue background (always on, behind everything)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AccentColor.copy(alpha = 0.3f * bgAlpha.value))
        )

        // Stage 2: Drafting Grid with Tiny Dots
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            val baseAlpha = gridAlpha.value
            val dissolve = transformAlpha.value
            // After dissolve, leave 10% residual for "ambient blueprint"
            val alpha = baseAlpha * (0.1f + 0.9f * dissolve) * 0.4f
            if (alpha < 0.01f) return@Canvas

            val spacing = 24.dp.toPx()
            val gridColor = BlueprintColor.copy(alpha = alpha * 0.25f)
            for (x in 0..(w / spacing).toInt()) {
                drawLine(gridColor, Offset(x * spacing, 0f), Offset(x * spacing, h), 0.5.dp.toPx())
            }
            for (y in 0..(h / spacing).toInt()) {
                drawLine(gridColor, Offset(0f, y * spacing), Offset(w, y * spacing), 0.5.dp.toPx())
            }

            val dotColor = BlueprintColor.copy(alpha = alpha * 0.12f)
            val dotSpacing = 8.dp.toPx()
            for (x in 0..(w / dotSpacing).toInt()) {
                for (y in 0..(h / dotSpacing).toInt()) {
                    if (x % 3 == 0 && y % 3 == 0) {
                        drawCircle(dotColor, 0.4.dp.toPx(), Offset(x * dotSpacing, y * dotSpacing))
                    }
                }
            }
        }

        // Stage 3 & 4: Blueprint Symbols, PCB Traces, and Electric Pulse
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            val cx = w / 2; val cy = h * 0.42f
            val dissolve = transformAlpha.value
            val prog = drawProgress.value
            val tProg = traceProgress.value

            val symAlpha = dissolve * 0.8f
            val symBase = BlueprintColor.copy(alpha = symAlpha * 0.3f)

            // --- Resistor (zigzag) — Top Left ---
            val resistorPath = Path().apply {
                moveTo(-30f, 0f); lineTo(-20f, -10f); lineTo(-10f, 10f)
                lineTo(0f, -10f); lineTo(10f, 10f); lineTo(20f, -10f); lineTo(30f, 0f)
            }
            // --- Capacitor (parallel lines) — Top Right ---
            val capacitorPath = Path().apply {
                moveTo(-5f, -15f); lineTo(-5f, 15f); moveTo(5f, -15f); lineTo(5f, 15f)
            }
            // --- Ground symbol — Bottom Left ---
            val groundPath = Path().apply {
                moveTo(-15f, 0f); lineTo(15f, 0f); moveTo(-10f, 8f)
                lineTo(10f, 8f); moveTo(-5f, 16f); lineTo(5f, 16f)
            }
            // --- Switch symbol — Bottom Right ---
            val switchPath = Path().apply {
                moveTo(-30f, 0f); lineTo(0f, -20f); moveTo(10f, 0f); lineTo(40f, 0f)
            }

            val symbolEntries = listOf(
                Offset(-120.dp.toPx(), -80.dp.toPx()) to resistorPath,
                Offset(120.dp.toPx(), -60.dp.toPx()) to capacitorPath,
                Offset(-100.dp.toPx(), 80.dp.toPx()) to groundPath,
                Offset(100.dp.toPx(), 60.dp.toPx()) to switchPath,
            )

            val bgStyle = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            // Static faint background of all symbols
            symbolEntries.forEach { (pos, path) ->
                withTransform({ translate(cx + pos.x, cy + pos.y) }) {
                    drawPath(path, symBase, style = bgStyle)
                }
            }

            // Animated stroke overlay (stage 3)
            if (prog > 0) {
                val dashOn = 1600f * prog
                val animStyle = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashOn, 1600f), 0f))
                symbolEntries.forEach { (pos, path) ->
                    withTransform({ translate(cx + pos.x, cy + pos.y) }) {
                        drawPath(path, BlueprintColor.copy(alpha = symAlpha), style = animStyle)
                    }
                }
            }

            // Stage 4: PCB Traces connecting symbols toward center
            if (tProg > 0) {
                val tracePaths = listOf(
                    Pair(Offset(-90.dp.toPx(), -80.dp.toPx()), Offset(-20.dp.toPx(), -40.dp.toPx())),
                    Pair(Offset(115.dp.toPx(), -60.dp.toPx()), Offset(20.dp.toPx(), -40.dp.toPx())),
                    Pair(Offset(-100.dp.toPx(), 80.dp.toPx()), Offset(-20.dp.toPx(), 40.dp.toPx())),
                    Pair(Offset(140.dp.toPx(), 60.dp.toPx()), Offset(20.dp.toPx(), 30.dp.toPx())),
                )

                tracePaths.forEach { (start, end) ->
                    val path = Path().apply { moveTo(cx + start.x, cy + start.y); lineTo(cx + end.x, cy + end.y) }
                    val dashOn = 300f * tProg
                    val traceDash = PathEffect.dashPathEffect(floatArrayOf(dashOn, 300f), 0f)
                    drawPath(path, BlueprintColor.copy(alpha = dissolve * 0.5f * tProg),
                        style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round, pathEffect = traceDash))
                }

                // Electric Pulse — one tiny cyan dot travels along the top-left trace
                val pulsePos = tProg
                val pulseX = cx + (-90.dp.toPx() + 70.dp.toPx() * pulsePos)
                val pulseY = cy + (-80.dp.toPx() + 40.dp.toPx() * pulsePos)
                val pulseColor = SecondaryCyan.copy(alpha = dissolve * 0.9f)
                drawCircle(pulseColor, 3.dp.toPx(), Offset(pulseX, pulseY))
                drawCircle(pulseColor.copy(alpha = 0.3f), 7.dp.toPx(), Offset(pulseX, pulseY))
            }
        }

        // Stage 8: Ambient Glow — slow breathing behind center
        Box(
            modifier = Modifier
                .size(400.dp)
                .graphicsLayer { alpha = ambientGlow * (0.1f + 0.9f * transformAlpha.value) }
                .background(Brush.radialGradient(colors = listOf(AccentColor.copy(alpha = 0.3f), Color.Transparent)))
        )

        // Stage 6 & 7: Typography
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp)
        ) {
            Spacer(Modifier.weight(0.42f))

            // Application Name (Hero)
            Text(
                "Electrical Calculator Pro",
                fontSize = if (screen.isCompact) 36.sp else 40.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryTextColor,
                textAlign = TextAlign.Center,
                lineHeight = 46.sp,
                letterSpacing = (-0.5).sp,
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .graphicsLayer {
                        alpha = titleReveal.value
                        scaleX = 0.97f + (0.03f * titleReveal.value)
                        scaleY = 0.97f + (0.03f * titleReveal.value)
                    }
                    .blur(if (titleReveal.value < 1f) (8.dp * (1f - titleReveal.value)) else 0.dp)
            )

            Spacer(Modifier.height(56.dp))

            // Subtitle
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { alpha = subtitleAlpha.value }
            ) {
                Text(
                    "Powered by",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = SecondaryTextColor,
                    textAlign = TextAlign.Center,
                    letterSpacing = 1.5.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "MNC Developer",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryTextColor,
                    textAlign = TextAlign.Center,
                    letterSpacing = 0.8.sp
                )
            }

            Spacer(Modifier.weight(0.58f))
        }
    }
}

@Composable
private fun HeaderLottieLogo(modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.Asset("bolt_loading.json"))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VoltCalcNavHost(
    themeManager: ThemeManager,
    prefs: UserPreferences,
    vm: CalculatorViewModel
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    var showExitDialog by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("HOME") }
    var activeLauncherCategory by remember { mutableStateOf<NavCategory?>(null) }
    val screenInfo = rememberScreenInfo()

    val isRoot = currentDestination?.route == Screen.DASHBOARD.name
    val currentLabel = currentDestination?.route?.replace("_", " ")?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "Home"

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text(stringResource(R.string.dialog_exit_title)) },
            text = { Text(stringResource(R.string.dialog_exit_message)) },
            confirmButton = { TextButton(onClick = { scope.launch { delay(100); android.os.Process.killProcess(android.os.Process.myPid()) } }) { Text(stringResource(R.string.action_exit)) } },
            dismissButton = { TextButton(onClick = { showExitDialog = false }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isRoot) stringResource(R.string.app_name) else currentLabel,
                        style = if (screenInfo.isCompact && screenInfo.isLandscape) PremiumTheme.typography.title.copy(fontSize = 15.sp) else PremiumTheme.typography.title,
                        fontWeight = FontWeight.Bold,
                        color = PremiumTheme.colors.primaryText
                    )
                },
                navigationIcon = {
                    if (!isRoot) {
                        IconButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.size(if (screenInfo.isCompact && screenInfo.isLandscape) 32.dp else 36.dp)
                        ) {
                            Surface(
                                color = PremiumTheme.colors.softBlueSurface,
                                shape = CircleShape,
                                border = androidx.compose.foundation.BorderStroke(1.dp, PremiumTheme.colors.border),
                                modifier = Modifier.size(if (screenInfo.isCompact && screenInfo.isLandscape) 32.dp else 36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        stringResource(R.string.cd_back),
                                        tint = PremiumBrandColors.ElectricalBlue,
                                        modifier = Modifier.size(if (screenInfo.isCompact && screenInfo.isLandscape) 18.dp else 20.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier.padding(start = 16.dp, end = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            HeaderLottieLogo(
                                modifier = Modifier.size(if (screenInfo.isCompact && screenInfo.isLandscape) 28.dp else 32.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PremiumTheme.colors.surface,
                    titleContentColor = PremiumTheme.colors.primaryText
                ),
                modifier = Modifier.height(if (screenInfo.isCompact && screenInfo.isLandscape) 44.dp else 56.dp),
                windowInsets = if (screenInfo.isCompact && screenInfo.isLandscape) WindowInsets(0, 0, 0, 0) else WindowInsets.statusBars
            )
        }
    ) { padding ->
        BackHandler(enabled = !isRoot && activeLauncherCategory == null) { navController.popBackStack() }
        BackHandler(enabled = isRoot && activeLauncherCategory == null) { showExitDialog = true }
        BackHandler(enabled = activeLauncherCategory != null) { activeLauncherCategory = null }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (screenInfo.isLandscape) {
                    Spacer(modifier = Modifier.width(if (screenInfo.isExpanded) 84.dp else 68.dp))
                }

                NavHost(
                    navController = navController,
                    startDestination = Screen.DASHBOARD.name,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(bottom = if (!screenInfo.isLandscape) 80.dp else 0.dp)
                ) {
                    composable(Screen.DASHBOARD.name) { Dashboard(onOpen = { navController.navigate(it.name) }, vm = vm, prefs = prefs) }
                    composable(Screen.OHMS.name) { OhmsScreen(vm, prefs) }
                    composable(Screen.VOLTAGE_DROP.name) { VoltageDropScreen(vm, prefs) }
                    composable(Screen.POWER.name) { PowerScreen(vm, prefs) }
                    composable(Screen.WIRE_SIZE.name) { WireSizeScreen(vm, prefs) }
                    composable(Screen.MOTOR.name) { MotorScreen(vm, prefs) }
                    composable(Screen.UNIT_CONVERTER.name) { UnitConverterScreen(vm, prefs) }
                    composable(Screen.EV_CHARGER.name) { EvChargerScreen(vm, prefs) }
                    composable(Screen.SOLAR_PV.name) { SolarPvScreen(vm, prefs) }
                    composable(Screen.CABLE_TRAY.name) { CableTrayScreen(vm, prefs) }
                    composable(Screen.CONDUIT_FILL.name) { ConduitFillScreen(vm, prefs) }
                    composable(Screen.TRANSFORMER.name) { TransformerScreen(vm, prefs) }
                    composable(Screen.GROUNDING.name) { GroundingScreen(vm, prefs) }
                    composable(Screen.SHORT_CIRCUIT.name) { ShortCircuitScreen(vm, prefs) }
                    composable(Screen.SERVICE_LOAD.name) { ServiceLoadScreen(vm, prefs) }
                    composable(Screen.PFC.name) { PfcScreen(vm, prefs) }
                    composable(Screen.LED_RESISTOR.name) { LedResistorScreen(vm, prefs) }
                    composable(Screen.RESISTOR_COLOR.name) { ResistorColorScreen(vm, prefs) }
                    composable(Screen.CAPACITOR.name) { CapacitorScreen(vm, prefs) }
                    composable(Screen.FUSE.name) { FuseScreen(vm, prefs) }
                    composable(Screen.NEC_REFERENCE.name) { NecReferenceScreen() }
                    composable(Screen.SETTINGS.name) { SettingsScreen(themeManager = themeManager, prefs = prefs) }
                }
            }

            // Background Scrim overlay
            AnimatedVisibility(
                visible = activeLauncherCategory != null,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(180))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { activeLauncherCategory = null }
                        )
                )
            }

            AdaptiveFloatingCategoryDock(
                screenInfo = screenInfo,
                isLandscape = screenInfo.isLandscape,
                currentDestination = currentDestination?.route,
                selectedCategory = activeLauncherCategory?.id ?: selectedCategory,
                onCategorySelect = { category ->
                    if (category.id == "HOME") {
                        activeLauncherCategory = null
                        selectedCategory = "HOME"
                        if (!isRoot) {
                            navController.navigate(Screen.DASHBOARD.name) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    } else {
                        if (activeLauncherCategory?.id == category.id) {
                            activeLauncherCategory = null
                        } else {
                            activeLauncherCategory = category
                            selectedCategory = category.id
                        }
                    }
                },
                modifier = Modifier.align(
                    if (screenInfo.isLandscape) Alignment.CenterStart else Alignment.BottomCenter
                )
            )

            AnimatedVisibility(
                visible = activeLauncherCategory != null,
                enter = fadeIn(tween(220)) + if (screenInfo.isLandscape) {
                    slideInHorizontally(tween(250)) { -it / 3 }
                } else {
                    slideInVertically(tween(250)) { it / 3 }
                },
                exit = fadeOut(tween(180)) + if (screenInfo.isLandscape) {
                    slideOutHorizontally(tween(200)) { -it / 3 }
                } else {
                    slideOutVertically(tween(200)) { it / 3 }
                },
                modifier = Modifier.align(
                    if (screenInfo.isLandscape) Alignment.CenterStart else Alignment.BottomCenter
                )
            ) {
                activeLauncherCategory?.let { category ->
                    CategoryLauncherPanel(
                        category = category,
                        screenInfo = screenInfo,
                        isLandscape = screenInfo.isLandscape,
                        onToolClick = { screen ->
                            activeLauncherCategory = null
                            navController.navigate(screen.name) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onClose = { activeLauncherCategory = null }
                    )
                }
            }
        }
    }
}
