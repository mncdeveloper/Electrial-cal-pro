package com.mncdev.electricalcalculatorpro

import android.os.Bundle
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.activity.ComponentActivity
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
                if (currentSavedLanguage.isBlank()) this@MainActivity
                else {
                    val locale = Locale.forLanguageTag(currentSavedLanguage)
                    Locale.setDefault(locale)
                    val config = Configuration(resources.configuration)
                    config.setLocale(locale)
                    config.setLayoutDirection(locale)
                    val configContext = createConfigurationContext(config)
                    object : android.content.ContextWrapper(this@MainActivity) {
                        override fun getResources(): android.content.res.Resources = configContext.resources
                        override fun getAssets(): android.content.res.AssetManager = configContext.assets
                    }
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
                    val view = LocalView.current
                    val systemInDark = isSystemInDarkTheme()
                    val isDarkMode = when (themeMode) {
                        ThemeMode.LIGHT -> false
                        ThemeMode.DARK -> true
                        ThemeMode.SYSTEM -> systemInDark
                    }

                    SideEffect {
                        val window = (view.context as? Activity)?.window
                        if (window != null) {
                            val insetsController = WindowCompat.getInsetsController(window, view)
                            insetsController.isAppearanceLightStatusBars = !isDarkMode
                        }
                    }

                    val scope = rememberCoroutineScope()
                    val vm: CalculatorViewModel = viewModel()
                    var showSplash by remember { mutableStateOf(true) }
                    val onboardingCompletedState by prefs.onboardingCompletedFlow.collectAsState(initial = null)

                    val rateUsPreferences = remember { RateUsPreferences(applicationContext) }
                    val rateUsState by rateUsPreferences.stateFlow.collectAsState(initial = null)
                    val lifecycleOwner = LocalLifecycleOwner.current

                    DisposableEffect(lifecycleOwner) {
                        var sessionStart = 0L
                        val observer = LifecycleEventObserver { _, event ->
                            when (event) {
                                Lifecycle.Event.ON_RESUME -> {
                                    sessionStart = System.currentTimeMillis()
                                }
                                Lifecycle.Event.ON_PAUSE -> {
                                    if (sessionStart > 0L) {
                                        val elapsed = System.currentTimeMillis() - sessionStart
                                        sessionStart = 0L
                                        if (elapsed > 0L) {
                                            scope.launch { rateUsPreferences.addUsageTime(elapsed) }
                                        }
                                    }
                                }
                                else -> {}
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose {
                            if (sessionStart > 0L) {
                                val elapsed = System.currentTimeMillis() - sessionStart
                                if (elapsed > 0L) {
                                    scope.launch { rateUsPreferences.addUsageTime(elapsed) }
                                }
                            }
                            lifecycleOwner.lifecycle.removeObserver(observer)
                        }
                    }

                    LaunchedEffect(currentSavedLanguage) {
                        val activeTags = getActiveAppLanguage(applicationContext)
                        if (activeTags != currentSavedLanguage) {
                            setAppLanguage(applicationContext, currentSavedLanguage)
                        }
                    }

                    LaunchedEffect(Unit) {
                        delay(1200)
                        showSplash = false
                    }

                    Box(Modifier.fillMaxSize()) {
                        if (onboardingCompletedState == false) {
                            OnboardingScreen(
                                onComplete = {
                                    scope.launch { prefs.setOnboardingCompleted(true) }
                                }
                            )
                        } else {
                            VoltCalcNavHost(themeManager, prefs, vm, rateUsPreferences, rateUsState)
                        }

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

// ─── Premium Animated Loading Screen ─────────────────────────────────────────

@Composable
private fun PremiumSplash() {
    val screen = rememberScreenInfo()
    val composition by rememberLottieComposition(LottieCompositionSpec.Asset("bolt_loading.json"))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    val lottieSize = if (screen.isCompact) 130.dp else 160.dp
    val titleSize = if (screen.isCompact) 28.sp else 32.sp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumTheme.colors.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            LottieAnimation(
                composition = composition,
                progress = { progress },
                modifier = Modifier.size(lottieSize)
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.app_name),
                style = PremiumTheme.typography.headline.copy(
                    fontSize = titleSize,
                    fontWeight = FontWeight.Bold,
                    color = PremiumTheme.colors.primaryText
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

private fun openPlayStoreReview(context: Context) {
    val appId = "com.mncdev.electricalcalculatorpro"
    val activity = context.findActivity()
    val marketUri = Uri.parse("market://details?id=$appId")
    val webUri = Uri.parse("https://play.google.com/store/apps/details?id=$appId")

    val marketIntent = Intent(Intent.ACTION_VIEW, marketUri).apply {
        if (activity == null) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    try {
        if (activity != null) {
            activity.startActivity(marketIntent)
        } else {
            context.startActivity(marketIntent)
        }
    } catch (_: Exception) {
        val webIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
            if (activity == null) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        try {
            if (activity != null) {
                activity.startActivity(webIntent)
            } else {
                context.startActivity(webIntent)
            }
        } catch (_: Exception) {}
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
    vm: CalculatorViewModel,
    rateUsPreferences: RateUsPreferences,
    rateUsState: RateUsState?
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    var showExitDialog by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("HOME") }
    var activeLauncherCategory by remember { mutableStateOf<NavCategory?>(null) }
    val screenInfo = rememberScreenInfo()

    val currentRoute = currentDestination?.route
    val isRoot = currentRoute == Screen.DASHBOARD.name
    val currentLabel = currentRoute?.replace("_", " ")?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "Home"

    // Record calculator route visits
    LaunchedEffect(currentRoute) {
        if (currentRoute != null && currentRoute != Screen.DASHBOARD.name && currentRoute != Screen.SETTINGS.name) {
            rateUsPreferences.recordCalculatorVisit(currentRoute)
        }
    }

    // Rate Us popup state & eligibility evaluation
    var showRateUsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(currentRoute, rateUsState) {
        val state = rateUsState
        if (state != null && currentRoute == Screen.DASHBOARD.name && !state.completed) {
            val hasVisited2Calculators = state.visitedRoutes.size >= 2
            val has5MinUsage = state.accumulatedUsageMs >= 300_000L
            val isEligibleTrigger = hasVisited2Calculators || has5MinUsage

            val currentTime = System.currentTimeMillis()
            val cooldownPassed = state.lastDismissedMs == 0L || (currentTime - state.lastDismissedMs) >= 24 * 60 * 60 * 1000L

            if (isEligibleTrigger && cooldownPassed) {
                showRateUsDialog = true
            }
        }
    }

    if (showRateUsDialog) {
        RateUsDialog(
            onOkay = {
                showRateUsDialog = false
                scope.launch {
                    rateUsPreferences.setCompleted(true)
                }
                openPlayStoreReview(context)
            },
            onMaybeLater = {
                showRateUsDialog = false
                scope.launch {
                    rateUsPreferences.setDismissedTimestamp(System.currentTimeMillis())
                }
            }
        )
    }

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
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isRoot) stringResource(R.string.app_name) else currentLabel,
                        style = if (screenInfo.isLandscape) PremiumTheme.typography.title.copy(fontSize = 16.sp) else PremiumTheme.typography.title,
                        fontWeight = FontWeight.Bold,
                        color = PremiumTheme.colors.primaryText
                    )
                },
                navigationIcon = {
                    if (!isRoot) {
                        IconButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.size(if (screenInfo.isLandscape) 32.dp else 36.dp)
                        ) {
                            Surface(
                                color = PremiumTheme.colors.softBlueSurface,
                                shape = CircleShape,
                                border = androidx.compose.foundation.BorderStroke(1.dp, PremiumTheme.colors.border),
                                modifier = Modifier.size(if (screenInfo.isLandscape) 32.dp else 36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        stringResource(R.string.cd_back),
                                        tint = PremiumBrandColors.ElectricalBlue,
                                        modifier = Modifier.size(if (screenInfo.isLandscape) 18.dp else 20.dp)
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
                                modifier = Modifier.size(if (screenInfo.isLandscape) 28.dp else 32.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PremiumTheme.colors.surface,
                    titleContentColor = PremiumTheme.colors.primaryText
                ),
                windowInsets = WindowInsets.statusBars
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
