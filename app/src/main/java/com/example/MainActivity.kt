package com.example

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppFlowScreen
import com.example.ui.NusaViewModel
import com.example.ui.screens.CollectionShopDialog
import com.example.ui.screens.EncyclopediaDialog
import com.example.ui.screens.ExitConfirmDialog
import com.example.ui.screens.KairosoftSplashScreen
import com.example.ui.screens.LandscapeBattleScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.ParentDashboardOverlay
import com.example.ui.screens.PlayBreakActivityDialog
import com.example.ui.screens.WorldGameplayScreen
import com.example.ui.theme.KairoGoldSoft
import com.example.ui.theme.NusaHitungTheme
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaOutline
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        enterImmersiveStickyFullscreen()

        setContent {
            NusaHitungTheme {
                NusaHitungAppRoot(
                    onExitApp = { finishAffinity() }
                )
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            enterImmersiveStickyFullscreen()
        }
    }

    private fun enterImmersiveStickyFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
fun NusaHitungAppRoot(
    onExitApp: () -> Unit,
    viewModel: NusaViewModel = viewModel()
) {
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val allProfiles by viewModel.allProfiles.collectAsStateWithLifecycle()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val topicMasteries by viewModel.topicMasteries.collectAsStateWithLifecycle()
    val sessionLogs by viewModel.sessionLogs.collectAsStateWithLifecycle()
    val isMuted by viewModel.isMuted.collectAsStateWithLifecycle()
    val cooldowns by viewModel.entityCooldowns.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()

    var showPlayBreakDialog by remember { mutableStateOf(false) }
    var playBreakInitialTab by remember { mutableStateOf(0) }
    var showCollectionDialog by remember { mutableStateOf(false) }
    var showEncyclopediaDialog by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(2400)
            viewModel.clearToast()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (val s = screen) {
            is AppFlowScreen.Splash -> {
                KairosoftSplashScreen(onFinished = viewModel::finishSplash)
            }

            is AppFlowScreen.MainMenu -> {
                MainMenuScreen(
                    profiles = allProfiles,
                    isMuted = isMuted,
                    onContinue = viewModel::continueMostRecentAdventure,
                    onLoadProfile = viewModel::loadProfileIntoWorld,
                    onCreateProfile = viewModel::createAndEnterProfile,
                    onDeleteProfile = viewModel::deleteProfile,
                    onOpenParentDashboard = { viewModel.openParentDashboard(fromWorld = false) },
                    onToggleMute = viewModel::toggleMute,
                    onRequestExit = { showExitConfirm = true }
                )
            }

            is AppFlowScreen.WorldPlay -> {
                val prof = activeProfile
                if (prof != null) {
                    WorldGameplayScreen(
                        profile = prof,
                        entityCooldowns = cooldowns,
                        isMuted = isMuted,
                        initialPosX = viewModel.livePosX,
                        initialPosY = viewModel.livePosY,
                        onPositionChanged = { x, y ->
                            viewModel.livePosX = x
                            viewModel.livePosY = y
                        },
                        onStartEncounter = viewModel::startEncounter,
                        onSwitchRegion = viewModel::switchRegion,
                        onOpenPetHub = {
                            playBreakInitialTab = 0
                            showPlayBreakDialog = true
                        },
                        onOpenGardenHub = {
                            playBreakInitialTab = 1
                            showPlayBreakDialog = true
                        },
                        onOpenPlayBreak = {
                            playBreakInitialTab = 2
                            showPlayBreakDialog = true
                        },
                        onOpenCollection = { showCollectionDialog = true },
                        onOpenEncyclopedia = { showEncyclopediaDialog = true },
                        onToggleMute = viewModel::toggleMute,
                        onSaveManual = viewModel::saveProgressManual,
                        onReturnMainMenu = viewModel::autoSaveAndReturnToMainMenu,
                        onRequestExit = { showExitConfirm = true }
                    )
                }
            }

            is AppFlowScreen.Battle -> {
                val prof = activeProfile
                if (prof != null) {
                    LandscapeBattleScreen(
                        profile = prof,
                        entity = s.entity,
                        topicId = s.topicId,
                        onExitToWorld = viewModel::exitBattleToWorld,
                        onCompleteBattle = { eval, onDone ->
                            viewModel.completeBattle(s.entity, eval, onDone)
                        }
                    )
                }
            }

            is AppFlowScreen.ParentDashboard -> {
                ParentDashboardOverlay(
                    profiles = allProfiles,
                    activeProfile = activeProfile,
                    topicMasteries = topicMasteries,
                    sessionLogs = sessionLogs,
                    onSelectProfile = { viewModel.loadProfileIntoWorld(it) },
                    onExportReport = viewModel::exportParentReport,
                    onShowMessage = viewModel::showToast,
                    onBack = { viewModel.closeParentDashboard(s.returnToWorld) }
                )
            }
        }

        val profForModals = activeProfile

        // Play Break, Pet Lifecycle Care & Persistent Player Garden Modal
        if (showPlayBreakDialog && profForModals != null) {
            PlayBreakActivityDialog(
                profile = profForModals,
                initialTab = playBreakInitialTab,
                onDismiss = { showPlayBreakDialog = false },
                onAdoptRandomPet = viewModel::adoptRandomPet,
                onEquipPet = viewModel::equipPet,
                onCareForPet = viewModel::careForPet,
                onInteractGardenPlot = viewModel::interactGardenPlot,
                onExchangeHarvest = viewModel::exchangeHarvestForCoins,
                onClaimPlayBreakReward = viewModel::claimPlayBreakReward
            )
        }

        // Collection & Shop Modal
        if (showCollectionDialog && profForModals != null) {
            CollectionShopDialog(
                profile = profForModals,
                onDismiss = { showCollectionDialog = false },
                onSelectOrBuyHijab = viewModel::selectOrBuyHijab,
                onSelectOrBuyAccessory = viewModel::selectOrBuyAccessory,
                onAdoptRandomPet = viewModel::adoptRandomPet,
                onEquipPet = viewModel::equipPet
            )
        }

        // Encyclopedia Modal
        if (showEncyclopediaDialog && profForModals != null) {
            EncyclopediaDialog(
                profile = profForModals,
                onDismiss = { showEncyclopediaDialog = false }
            )
        }

        // Exit Confirmation Dialog (auto-saves before closing app)
        if (showExitConfirm) {
            ExitConfirmDialog(
                onDismiss = { showExitConfirm = false },
                onConfirmExit = {
                    showExitConfirm = false
                    viewModel.autoSaveBeforeExit { onExitApp() }
                }
            )
        }

        // Floating Kairosoft Notification Banner
        AnimatedVisibility(
            visible = toastMsg != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = KairoGoldSoft,
                border = BorderStroke(2.5.dp, SepiaOutline),
                shadowElevation = 6.dp
            ) {
                Text(
                    text = toastMsg.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    color = SepiaInk,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }
        }
    }
}
