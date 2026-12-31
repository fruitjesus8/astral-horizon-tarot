package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.billing.PlayBillingManager
import com.example.data.firebase.FirestoreRepository
import com.example.data.firebase.configureAppCheck
import com.example.data.model.ReadingIntention
import com.example.data.model.TarotSpread
import com.example.ui.components.AdMobManager
import com.example.ui.components.AnchoredAdaptiveBannerAd
import com.example.ui.components.CelestialBackground
import com.example.ui.components.FinalCardGateSheet
import com.example.ui.components.GoogleAuthScreen
import com.example.ui.components.PlayBillingCheckoutSheet
import com.example.ui.components.RewardedAdWallSheet
import com.example.ui.components.findActivity
import com.example.ui.components.signOutFromGoogle
import com.example.ui.screens.HistoryDashboardScreen
import com.example.ui.screens.HoroscopeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReadingRitualScreen
import com.example.ui.screens.SpreadsHomeScreen
import com.example.ui.theme.AlabasterStarlight
import com.example.ui.theme.AstralHorizonTheme
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.MoonlitSilver
import com.example.ui.theme.MutedMoonGray
import com.example.ui.theme.TwilightDeep
import com.example.util.ExportManager
import com.example.viewmodel.AstralViewModel
import com.example.viewmodel.DataUiState
import com.example.viewmodel.HoroscopeViewModel
import com.example.viewmodel.ReadingRitualViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    SPREADS("Spreads", Icons.Rounded.Layers, Icons.Outlined.Layers, "nav_spreads"),
    HOROSCOPE("Horoscope", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_horoscope"),
    HISTORY("History", Icons.Rounded.History, Icons.Outlined.History, "nav_history"),
    PROFILE("Profile", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
}

private sealed interface PendingExport {
    data class Pdf(val title: String, val body: String) : PendingExport
    data class TextFile(val content: String, val label: String) : PendingExport
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // MUST run before Compose UI, ViewModels, or any Firebase operation.
        configureAppCheck(this, intent)

        // Initialize Google Mobile Ads SDK off the main thread at app launch.
        lifecycleScope.launch(Dispatchers.IO) {
            AdMobManager.initializeOnBackground(applicationContext)
        }

        setContent {
            AstralHorizonTheme {
                AstralHorizonApp()
            }
        }
    }
}

@Composable
private fun AstralHorizonApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var guestPreviewMode by remember { mutableStateOf(false) }

    // Hoisted above auth key so drawn cards survive guest -> signed-in transition intact
    val ritualViewModel: ReadingRitualViewModel = viewModel(
        key = "shared_ritual",
        factory = viewModelFactory {
            initializer { ReadingRitualViewModel() }
        }
    )

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        if (!guestPreviewMode) {
            GoogleAuthScreen(
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    guestPreviewMode = false
                },
                onPreviewSpreads = { guestPreviewMode = true }
            )
        } else {
            GuestPreviewShell(
                ritualViewModel = ritualViewModel,
                onRequestSignIn = { guestPreviewMode = false },
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    guestPreviewMode = false
                }
            )
        }
    } else {
        key(user.uid) {
            AuthenticatedAstralShell(
                uid = user.uid,
                displayName = user.displayName ?: "Astral Seeker",
                email = user.email.orEmpty(),
                ritualViewModel = ritualViewModel,
                onSignedOut = {
                    ritualViewModel.attachFirestoreRepository(null)
                    ritualViewModel.clearSession()
                    guestPreviewMode = false
                    currentUser = null
                }
            )
        }
    }
}

@Composable
private fun GuestPreviewShell(
    ritualViewModel: ReadingRitualViewModel,
    onRequestSignIn: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val activeSession by ritualViewModel.session.collectAsStateWithLifecycle()
    var pendingAdWall by remember { mutableStateOf<Triple<TarotSpread, ReadingIntention, String>?>(null) }

    BackHandler(enabled = activeSession == null) { onRequestSignIn() }

    CelestialBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (activeSession == null) {
                    AnchoredAdaptiveBannerAd(
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val session = activeSession
                if (session != null) {
                    ReadingRitualScreen(
                        session = session,
                        onBack = { ritualViewModel.clearSession() },
                        onShuffle = { ritualViewModel.shuffleDeck() },
                        onDrawCard = { idx -> ritualViewModel.drawCardAt(idx) },
                        onFlipCard = { idx -> ritualViewModel.flipCardAt(idx) },
                        onRevealAll = { ritualViewModel.revealAllRemaining() },
                        onDismissFocusedCard = { ritualViewModel.dismissFocusedCard() },
                        onRetrySummary = { ritualViewModel.synthesizeWholeSpread() },
                        onShareReading = {},
                        onExportPdf = {}
                    )

                    if (session.isFinalGateOpen) {
                        FinalCardGateSheet(
                            session = session,
                            isSignedIn = false,
                            profile = null,
                            onDismiss = { ritualViewModel.dismissFinalGate() },
                            onSignedIn = onAuthSuccess,
                            onUseWeeklyCredit = {},
                            onUseSingleCredit = {},
                            onPaySingleReading = {},
                            onSubscribeForWeekly = {}
                        )
                    }
                } else {
                    SpreadsHomeScreen(
                        profile = null,
                        isGuest = true,
                        onStartPreview = { spread, intention, question ->
                            ritualViewModel.startSession(
                                spread = spread,
                                intention = intention,
                                question = question,
                                paymentSource = "preview",
                                lockedUntilPaid = true
                            )
                        },
                        onOpenAdWall = { spread, intention, question ->
                            pendingAdWall = Triple(spread, intention, question)
                        },
                        onStartWithCredit = { _, _, _, _ -> onRequestSignIn() },
                        onBuySingleReading = { _, _, _ -> onRequestSignIn() },
                        onSubscribe = { _, _, _ -> onRequestSignIn() },
                        onRequestSignIn = onRequestSignIn
                    )
                }
            }
        }
    }

    pendingAdWall?.let { (spread, intention, question) ->
        RewardedAdWallSheet(
            totalAdsRequired = spread.adUnlockCount.coerceAtLeast(1),
            onDismiss = { pendingAdWall = null },
            onUnlocked = {
                pendingAdWall = null
                ritualViewModel.startSession(
                    spread = spread,
                    intention = intention,
                    question = question,
                    paymentSource = spread.paymentSourceKey,
                    lockedUntilPaid = false
                )
            }
        )
    }
}

@Composable
private fun AuthenticatedAstralShell(
    uid: String,
    displayName: String,
    email: String,
    ritualViewModel: ReadingRitualViewModel,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val firestoreRepository = remember(uid) { FirestoreRepository(context.applicationContext) }

    LaunchedEffect(firestoreRepository) {
        ritualViewModel.attachFirestoreRepository(firestoreRepository)
    }

    val astralViewModel: AstralViewModel = viewModel(
        key = "astral_$uid",
        factory = viewModelFactory {
            initializer {
                AstralViewModel(
                    uid = uid,
                    displayName = displayName,
                    email = email,
                    firestoreRepository = firestoreRepository,
                    billingManager = PlayBillingManager(context.applicationContext)
                )
            }
        }
    )
    val horoscopeViewModel: HoroscopeViewModel = viewModel(
        key = "horoscope_$uid",
        factory = viewModelFactory {
            initializer { HoroscopeViewModel(firestoreRepository) }
        }
    )

    val profileState by astralViewModel.profileState.collectAsStateWithLifecycle()
    val readingsState by astralViewModel.readingsState.collectAsStateWithLifecycle()
    val horoscopesState by astralViewModel.horoscopesState.collectAsStateWithLifecycle()
    val paymentsState by astralViewModel.paymentsState.collectAsStateWithLifecycle()
    val checkoutRequest by astralViewModel.checkoutRequest.collectAsStateWithLifecycle()
    val billingStatus by astralViewModel.billingStatus.collectAsStateWithLifecycle()
    val snackbarMessage by astralViewModel.snackbarMessage.collectAsStateWithLifecycle()
    val isManagingSub by astralViewModel.isManagingSubscription.collectAsStateWithLifecycle()
    val activeSession by ritualViewModel.session.collectAsStateWithLifecycle()
    val horoscopeGenState by horoscopeViewModel.genState.collectAsStateWithLifecycle()

    val profile = (profileState as? DataUiState.Success)?.data
    val readings = (readingsState as? DataUiState.Success)?.data.orEmpty()
    val horoscopes = (horoscopesState as? DataUiState.Success)?.data.orEmpty()
    val payments = (paymentsState as? DataUiState.Success)?.data.orEmpty()

    var currentTab by remember { mutableStateOf(AppTab.SPREADS) }
    var pendingAdWall by remember { mutableStateOf<Triple<TarotSpread, ReadingIntention, String>?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = activeSession == null && currentTab != AppTab.SPREADS) {
        currentTab = AppTab.SPREADS
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        astralViewModel.clearSnackbar()
    }

    LaunchedEffect(astralViewModel) {
        astralViewModel.unlockedReadingEvents.collect { launch ->
            val currentSession = ritualViewModel.session.value
            if (currentSession != null &&
                currentSession.lockedUntilPaid &&
                currentSession.spread.id == launch.spread.id
            ) {
                ritualViewModel.unlockAndRevealFinalCard(launch.paymentSource)
            } else {
                ritualViewModel.startSession(
                    spread = launch.spread,
                    intention = launch.intention,
                    question = launch.question,
                    paymentSource = launch.paymentSource,
                    lockedUntilPaid = false
                )
            }
        }
    }

    // Zero-permission SAF export launchers
    var pendingExport by remember { mutableStateOf<PendingExport?>(null) }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val pending = pendingExport as? PendingExport.Pdf
        pendingExport = null
        if (uri != null && pending != null) {
            ExportManager.writePdfToUri(context, uri, pending.title, pending.body)
                .onSuccess { astralViewModel.postMessage("PDF journal saved.") }
                .onFailure { astralViewModel.postMessage(it.localizedMessage ?: "PDF export failed.") }
        }
    }

    val jsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val pending = pendingExport as? PendingExport.TextFile
        pendingExport = null
        if (uri != null && pending != null) {
            ExportManager.writeTextToUri(context, uri, pending.content)
                .onSuccess { astralViewModel.postMessage("${pending.label} exported.") }
                .onFailure { astralViewModel.postMessage(it.localizedMessage ?: "Export failed.") }
        }
    }

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        val pending = pendingExport as? PendingExport.TextFile
        pendingExport = null
        if (uri != null && pending != null) {
            ExportManager.writeTextToUri(context, uri, pending.content)
                .onSuccess { astralViewModel.postMessage("${pending.label} exported.") }
                .onFailure { astralViewModel.postMessage(it.localizedMessage ?: "Export failed.") }
        }
    }

    fun exportReadingPdf(title: String, body: String, fileName: String) {
        pendingExport = PendingExport.Pdf(title, body)
        pdfLauncher.launch(fileName)
    }

    CelestialBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (activeSession == null) {
                        if (!useRail) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                AnchoredAdaptiveBannerAd()
                                NavigationBar(
                                    containerColor = TwilightDeep.copy(alpha = 0.94f),
                                    contentColor = MoonlitSilver,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    AppTab.entries.forEach { tab ->
                                        val selected = tab == currentTab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = AlabasterStarlight,
                                                selectedTextColor = AlabasterStarlight,
                                                indicatorColor = MidnightSlate,
                                                unselectedIconColor = MutedMoonGray,
                                                unselectedTextColor = MutedMoonGray
                                            ),
                                            modifier = Modifier.testTag(tab.testTag)
                                        )
                                    }
                                }
                            }
                        } else {
                            AnchoredAdaptiveBannerAd(
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && activeSession == null) {
                        NavigationRail(
                            containerColor = TwilightDeep.copy(alpha = 0.9f),
                            contentColor = MoonlitSilver
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = AlabasterStarlight,
                                        selectedTextColor = AlabasterStarlight,
                                        indicatorColor = MidnightSlate,
                                        unselectedIconColor = MutedMoonGray,
                                        unselectedTextColor = MutedMoonGray
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        val session = activeSession
                        if (session != null) {
                            ReadingRitualScreen(
                                session = session,
                                onBack = { ritualViewModel.clearSession() },
                                onShuffle = { ritualViewModel.shuffleDeck() },
                                onDrawCard = { idx -> ritualViewModel.drawCardAt(idx) },
                                onFlipCard = { idx -> ritualViewModel.flipCardAt(idx) },
                                onRevealAll = { ritualViewModel.revealAllRemaining() },
                                onDismissFocusedCard = { ritualViewModel.dismissFocusedCard() },
                                onRetrySummary = { ritualViewModel.synthesizeWholeSpread() },
                                onShareReading = { doc ->
                                    ExportManager.launchShareSheet(
                                        context,
                                        "Astral Horizon — ${doc.spreadTitle}",
                                        ExportManager.formatReadingText(doc)
                                    )
                                },
                                onExportPdf = { doc ->
                                    exportReadingPdf(
                                        "${doc.spreadTitle} Reading",
                                        ExportManager.formatReadingText(doc),
                                        "astral_${doc.spreadId}_reading.pdf"
                                    )
                                }
                            )
                        } else {
                            when (currentTab) {
                                AppTab.SPREADS -> SpreadsHomeScreen(
                                    profile = profile,
                                    isGuest = false,
                                    onStartPreview = { spread, intention, question ->
                                        ritualViewModel.startSession(
                                            spread = spread,
                                            intention = intention,
                                            question = question,
                                            paymentSource = "preview",
                                            lockedUntilPaid = true
                                        )
                                    },
                                    onOpenAdWall = { spread, intention, question ->
                                        pendingAdWall = Triple(spread, intention, question)
                                    },
                                    onStartWithCredit = { spread, intention, question, useWeekly ->
                                        val currentProfile = profile ?: return@SpreadsHomeScreen
                                        astralViewModel.consumeExistingEntitlement(currentProfile, useWeekly) { source ->
                                            ritualViewModel.startSession(spread, intention, question, source, lockedUntilPaid = false)
                                        }
                                    },
                                    onBuySingleReading = { spread, intention, question ->
                                        astralViewModel.openSingleReadingCheckout(spread, intention, question)
                                    },
                                    onSubscribe = { spread, intention, question ->
                                        astralViewModel.openSubscriptionCheckout(spread, intention, question)
                                    }
                                )
                                AppTab.HOROSCOPE -> HoroscopeScreen(
                                    profile = profile,
                                    savedHoroscopes = horoscopes,
                                    genState = horoscopeGenState,
                                    onSelectSign = { astralViewModel.updateZodiacSign(it) },
                                    onSaveBirthDate = { astralViewModel.updateBirthDate(it) },
                                    onSyncSign = { sign, list, access ->
                                        horoscopeViewModel.syncForSign(sign, list, access)
                                    },
                                    onGenerate = { sign, force, birthDate ->
                                        horoscopeViewModel.generateTodayHoroscope(sign, force, horoscopes, birthDate)
                                    },
                                    onUpgrade = { astralViewModel.openSubscriptionCheckout() },
                                    onShare = { doc ->
                                        ExportManager.launchShareSheet(
                                            context,
                                            "Astral Horizon Horoscope — ${doc.zodiacSign}",
                                            ExportManager.formatHoroscopeText(doc)
                                        )
                                    },
                                    onExportPdf = { doc ->
                                        exportReadingPdf(
                                            "${doc.zodiacSign} Daily Horoscope",
                                            ExportManager.formatHoroscopeText(doc),
                                            "astral_horoscope_${doc.dateKey}.pdf"
                                        )
                                    }
                                )
                                AppTab.HISTORY -> HistoryDashboardScreen(
                                    readings = readings,
                                    horoscopes = horoscopes,
                                    onDeleteReading = { astralViewModel.deleteReading(it) },
                                    onDeleteHoroscope = { astralViewModel.deleteHoroscope(it) },
                                    onShareReading = { doc ->
                                        ExportManager.launchShareSheet(
                                            context,
                                            "Astral Horizon — ${doc.spreadTitle}",
                                            ExportManager.formatReadingText(doc)
                                        )
                                    },
                                    onShareHoroscope = { doc ->
                                        ExportManager.launchShareSheet(
                                            context,
                                            "Astral Horizon Horoscope — ${doc.zodiacSign}",
                                            ExportManager.formatHoroscopeText(doc)
                                        )
                                    },
                                    onExportReadingPdf = { doc ->
                                        exportReadingPdf(
                                            "${doc.spreadTitle} Reading",
                                            ExportManager.formatReadingText(doc),
                                            "astral_${doc.spreadId}.pdf"
                                        )
                                    },
                                    onExportHoroscopePdf = { doc ->
                                        exportReadingPdf(
                                            "${doc.zodiacSign} Horoscope",
                                            ExportManager.formatHoroscopeText(doc),
                                            "astral_horoscope_${doc.dateKey}.pdf"
                                        )
                                    },
                                    onShareAll = { rs, hs ->
                                        ExportManager.launchShareSheet(
                                            context,
                                            "Astral Horizon Reading Archive",
                                            ExportManager.formatFullArchiveText(rs, hs)
                                        )
                                    },
                                    onExportAllPdf = { rs, hs ->
                                        exportReadingPdf(
                                            "Astral Horizon Complete Archive",
                                            ExportManager.formatFullArchiveText(rs, hs),
                                            "astral_horizon_archive.pdf"
                                        )
                                    },
                                    onExportAllJson = { rs, hs ->
                                        pendingExport = PendingExport.TextFile(
                                            ExportManager.buildArchiveJson(rs, hs),
                                            "JSON archive"
                                        )
                                        jsonLauncher.launch("astral_horizon_archive.json")
                                    },
                                    onExportAllCsv = { rs, hs ->
                                        pendingExport = PendingExport.TextFile(
                                            ExportManager.buildArchiveCsv(rs, hs),
                                            "CSV archive"
                                        )
                                        csvLauncher.launch("astral_horizon_archive.csv")
                                    }
                                )
                                AppTab.PROFILE -> ProfileScreen(
                                    profile = profile,
                                    payments = payments,
                                    readingsCount = readings.size,
                                    horoscopesCount = horoscopes.size,
                                    billingStatus = billingStatus,
                                    isManagingSubscription = isManagingSub,
                                    onSelectZodiac = { astralViewModel.updateZodiacSign(it) },
                                    onSaveBirthDate = { astralViewModel.updateBirthDate(it) },
                                    onSubscribe = { astralViewModel.openSubscriptionCheckout() },
                                    onCancelSubscription = { astralViewModel.cancelSubscription(it, context) },
                                    onResumeSubscription = { astralViewModel.resumeSubscription(it, context) },
                                    onRestorePurchases = { astralViewModel.restorePurchases() },
                                    onSignOut = {
                                        signOutFromGoogle(
                                            credentialManager = credentialManager,
                                            scope = scope,
                                            onComplete = onSignedOut
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val currentSessionForGate = activeSession
    if (currentSessionForGate != null && currentSessionForGate.isFinalGateOpen && checkoutRequest == null) {
        FinalCardGateSheet(
            session = currentSessionForGate,
            isSignedIn = true,
            profile = profile,
            onDismiss = { ritualViewModel.dismissFinalGate() },
            onSignedIn = {},
            onUseWeeklyCredit = {
                val currentProfile = profile ?: return@FinalCardGateSheet
                astralViewModel.consumeExistingEntitlement(currentProfile, useWeeklySub = true) { source ->
                    ritualViewModel.unlockAndRevealFinalCard(source)
                }
            },
            onUseSingleCredit = {
                val currentProfile = profile ?: return@FinalCardGateSheet
                astralViewModel.consumeExistingEntitlement(currentProfile, useWeeklySub = false) { source ->
                    ritualViewModel.unlockAndRevealFinalCard(source)
                }
            },
            onPaySingleReading = {
                astralViewModel.openSingleReadingCheckout(
                    currentSessionForGate.spread,
                    currentSessionForGate.intention,
                    currentSessionForGate.question
                )
            },
            onSubscribeForWeekly = {
                astralViewModel.openSubscriptionCheckout(
                    pendingSpread = currentSessionForGate.spread,
                    pendingIntention = currentSessionForGate.intention,
                    pendingQuestion = currentSessionForGate.question
                )
            }
        )
    }

    checkoutRequest?.let { req ->
        PlayBillingCheckoutSheet(
            request = req,
            onDismiss = { astralViewModel.dismissCheckout() },
            onLaunchLivePlayBilling = { liveProduct ->
                val activity = context.findActivity()
                if (activity != null) {
                    astralViewModel.launchLivePlayPurchase(activity, liveProduct)
                } else {
                    astralViewModel.postMessage("Unable to open Google Play dialog from current context.")
                }
            },
            onConfirmSandboxSuccess = { refId, mode, productId, token ->
                astralViewModel.completeCheckout(
                    referenceId = refId,
                    paymentMode = mode,
                    productId = productId,
                    purchaseToken = token
                )
            }
        )
    }

    pendingAdWall?.let { (spread, intention, question) ->
        RewardedAdWallSheet(
            totalAdsRequired = spread.adUnlockCount.coerceAtLeast(1),
            onDismiss = { pendingAdWall = null },
            onUnlocked = {
                pendingAdWall = null
                ritualViewModel.startSession(
                    spread = spread,
                    intention = intention,
                    question = question,
                    paymentSource = spread.paymentSourceKey,
                    lockedUntilPaid = false
                )
            }
        )
    }
}
