package com.bankmirror.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bankmirror.app.data.LocalizedStrings
import com.bankmirror.app.theme.BankMirrorTheme
import com.bankmirror.app.theme.BrutalColors
import com.bankmirror.app.ui.AuditScreen
import com.bankmirror.app.ui.HomeScreen
import com.bankmirror.app.ui.SandboxScreen
import com.bankmirror.app.ui.TranslatorScreen
import com.bankmirror.app.ui.components.BrutalBottomBar
import com.bankmirror.app.ui.components.BrutalNavItem
import com.bankmirror.app.ui.components.BrutalTopBar
import com.bankmirror.app.viewmodel.BankMirrorViewModel

object BankMirrorRoutes {
    const val HOME = "home"
    const val TRANSLATE = "translate"
    const val AUDIT = "audit"
    const val SANDBOX = "sandbox"
}

class MainActivity : ComponentActivity() {

    private val viewModel: BankMirrorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.parseColor("#F4F4F0"),
                Color.parseColor("#F4F4F0")
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color.WHITE,
                Color.WHITE
            )
        )

        handleShareIntent(intent)

        setContent {
            BankMirrorTheme {
                BankMirrorAppRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShareIntent(intent)
    }

    private fun handleShareIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("text/") == true) {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!sharedText.isNullOrBlank()) {
                viewModel.handleSharedSmsText(sharedText)
            }
        }
    }
}

@Composable
private fun BankMirrorAppRoot(viewModel: BankMirrorViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: BankMirrorRoutes.HOME
    val lang = uiState.language

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(uiState.pendingNavigationRoute) {
        val target = uiState.pendingNavigationRoute
        if (target != null) {
            navigateTopLevel(target)
            viewModel.consumePendingNavigation()
        }
    }

    val navItems = listOf(
        BrutalNavItem(
            route = BankMirrorRoutes.HOME,
            label = LocalizedStrings.navHome(lang),
            icon = Icons.Filled.Home
        ),
        BrutalNavItem(
            route = BankMirrorRoutes.TRANSLATE,
            label = LocalizedStrings.navTranslate(lang),
            icon = Icons.Filled.Translate
        ),
        BrutalNavItem(
            route = BankMirrorRoutes.AUDIT,
            label = LocalizedStrings.navAudit(lang),
            icon = Icons.Filled.Gavel
        ),
        BrutalNavItem(
            route = BankMirrorRoutes.SANDBOX,
            label = LocalizedStrings.navSandbox(lang),
            icon = Icons.Filled.AccountBalance
        )
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BrutalColors.Canvas,
        topBar = {
            BrutalTopBar(
                selectedLanguageCode = lang.code,
                onSelectLanguage = viewModel::setLanguage,
                onDeviceLabel = LocalizedStrings.onDeviceBadge(lang)
            )
        },
        bottomBar = {
            BrutalBottomBar(
                items = navItems,
                currentRoute = currentRoute,
                onNavigate = ::navigateTopLevel
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BankMirrorRoutes.HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(BankMirrorRoutes.HOME) {
                HomeScreen(
                    uiState = uiState,
                    onQuickSmsChange = viewModel::onHomeQuickSmsChange,
                    onDecodeNow = viewModel::decodeFromHomeAndNavigate,
                    onNavigateToTranslate = { navigateTopLevel(BankMirrorRoutes.TRANSLATE) },
                    onNavigateToAudit = { navigateTopLevel(BankMirrorRoutes.AUDIT) },
                    onNavigateToSandbox = { navigateTopLevel(BankMirrorRoutes.SANDBOX) }
                )
            }

            composable(BankMirrorRoutes.TRANSLATE) {
                TranslatorScreen(
                    state = uiState.translator,
                    language = lang,
                    onSelectSubTab = viewModel::selectTranslatorSubTab,
                    onSmsInputChange = viewModel::onSmsInputChange,
                    onDecodeSms = viewModel::decodeCurrentSms,
                    onSelectSampleSms = viewModel::selectSampleSms,
                    onClearSms = viewModel::clearSmsDecoder,
                    onRadarInputChange = viewModel::onRadarInputChange,
                    onScanRadar = viewModel::scanSilentFees,
                    onLoadSampleRadar = viewModel::loadSampleRadarStatement,
                    onDictionaryQueryChange = viewModel::onDictionaryQueryChange
                )
            }

            composable(BankMirrorRoutes.AUDIT) {
                AuditScreen(
                    state = uiState.audit,
                    language = lang,
                    onSelectSubTab = viewModel::selectAuditSubTab,
                    onUpdateKfsFields = viewModel::updateKfsFields,
                    onLoadSampleKfs = viewModel::loadSampleKfsOffer,
                    onKfsRawTextChange = viewModel::onKfsRawTextChange,
                    onParsePastedKfs = viewModel::parsePastedKfsText,
                    onImportKfsPdf = viewModel::importKfsPdf,
                    onToggleRbiFlag = viewModel::toggleRbiChecklistFlag,
                    onSelectLoanCategory = viewModel::selectLoanCategory,
                    onLoanSearchQueryChange = viewModel::onLoanSearchQueryChange,
                    onUpdateCreditCardSim = viewModel::updateCreditCardSim
                )
            }

            composable(BankMirrorRoutes.SANDBOX) {
                SandboxScreen(
                    state = uiState.sandbox,
                    language = lang,
                    onSelectScenario = viewModel::selectSandboxScenario,
                    onUpdateMabDays = viewModel::updateMabLowBalanceDays,
                    onSubmitMabChoice = viewModel::submitMabScenarioChoice,
                    onToggleMadMode = viewModel::toggleMadPaymentMode,
                    onStepMadMonth = viewModel::stepMadSimulationMonth,
                    onResetMadMonths = viewModel::resetMadSimulationMonths,
                    onSubmitMadChoice = viewModel::submitMadScenarioChoice,
                    onSubmitUpiChoice = viewModel::submitUpiCollectChoice,
                    onToggleDarkPatternInsurance = viewModel::toggleDarkPatternInsurance,
                    onSubmitDarkPatternCheckout = viewModel::submitDarkPatternCheckout,
                    onSubmitKycChoice = viewModel::submitKycPhishingChoice,
                    onResetSandbox = viewModel::resetSandboxProgress
                )
            }
        }
    }
}
