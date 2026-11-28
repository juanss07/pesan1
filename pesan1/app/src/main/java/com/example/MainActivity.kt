package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.LyriaMusicRepository
import com.example.ai.configureAppCheck
import com.example.audio.MusicController
import com.example.config.UniverseConfig
import com.example.ui.UniverseStep
import com.example.ui.UniverseViewModel
import com.example.util.WhatsAppLauncher
import com.example.ui.components.MusicStudioDialog
import com.example.ui.components.SuccessModal
import com.example.ui.components.ThreeDExploreDock
import com.example.ui.components.ThreeDUniverseStage
import com.example.ui.components.UniverseTopBar
import com.example.ui.screens.ConfessionScreen
import com.example.ui.screens.FinalSuccessScreen
import com.example.ui.screens.MemoriesScreen
import com.example.ui.screens.OrbitsScreen
import com.example.ui.screens.SurpriseScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.screens.WordSearchScreen
import com.example.ui.theme.GalaxyBgPrimary
import com.example.ui.theme.UniverseArchiveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            UniverseArchiveTheme {
                UniverseArchiveApp()
            }
        }
    }
}

@Composable
fun UniverseArchiveApp(
    viewModel: UniverseViewModel = viewModel(),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val musicController = remember(context.applicationContext) {
        MusicController(context.applicationContext)
    }
    val lyriaRepository = remember(context.applicationContext) {
        LyriaMusicRepository(context.applicationContext)
    }
    var whatsAppMessage by remember { mutableStateOf(UniverseConfig.whatsAppDefaultMessage) }
    var whatsAppPhone by remember { mutableStateOf(UniverseConfig.whatsAppPhoneNumber) }

    DisposableEffect(lifecycleOwner, musicController) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> musicController.onLifecyclePause()
                Lifecycle.Event.ON_RESUME -> musicController.onLifecycleResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            musicController.release()
        }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val musicState by musicController.state.collectAsStateWithLifecycle()

    BackHandler(enabled = uiState.currentStep != UniverseStep.WELCOME || uiState.explore3DMode) {
        viewModel.goBack()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed Three.js 3D WebGL Midnight Galaxy stage
        ThreeDUniverseStage(
            preset = uiState.active3DScene,
            vinylSpinning = uiState.vinylSpinning,
            surpriseRevealed = uiState.surpriseRevealed,
            orbitAligned = uiState.orbitAligned,
            exploreMode = uiState.explore3DMode,
            resetCameraTick = uiState.resetCameraTick,
        )

        // Soft contrast veil during Story mode (removed in 3D Explore mode for crisp inspection)
        AnimatedVisibility(
            visible = !uiState.explore3DMode,
            enter = fadeIn(tween(350)),
            exit = fadeOut(tween(300)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GalaxyBgPrimary.copy(alpha = 0.42f))
            )
        }

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                UniverseTopBar(
                    currentStep = uiState.currentStep,
                    explore3DMode = uiState.explore3DMode,
                    musicState = musicState,
                    onBackClick = { viewModel.goBack() },
                    onToggleExplore3D = { viewModel.toggleExplore3DMode() },
                    onOpenLyriaStudio = { viewModel.setShowMusicStudio(true) },
                    onToggleMute = { musicController.toggleMute() },
                    onTogglePlayPause = { musicController.togglePlayPause() },
                    onVolumeChange = { musicController.setVolume(it) },
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                AnimatedVisibility(
                    visible = !uiState.explore3DMode,
                    enter = fadeIn(tween(380)),
                    exit = fadeOut(tween(260)),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    AnimatedContent(
                        targetState = uiState.currentStep,
                        transitionSpec = {
                            val enter = fadeIn(
                                animationSpec = tween(durationMillis = 540, easing = FastOutSlowInEasing)
                            ) + slideInVertically(
                                animationSpec = tween(durationMillis = 540, easing = FastOutSlowInEasing),
                                initialOffsetY = { (it * 0.04f).toInt() },
                            )
                            val exit = fadeOut(
                                animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
                            ) + slideOutVertically(
                                animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                                targetOffsetY = { -(it * 0.03f).toInt() },
                            )
                            enter togetherWith exit
                        },
                        modifier = Modifier.fillMaxSize(),
                        label = "universe_step_transition",
                    ) { step ->
                        when (step) {
                            UniverseStep.WELCOME -> WelcomeScreen(
                                isSpinning = uiState.vinylSpinning,
                                onStartJourney = {
                                    viewModel.setVinylSpinning(true)
                                    musicController.startFromUserInteraction()
                                },
                                onJourneyReadyToAdvance = {
                                    viewModel.advanceTo(UniverseStep.WORD_SEARCH)
                                },
                            )

                            UniverseStep.WORD_SEARCH -> WordSearchScreen(
                                state = uiState.wordSearch,
                                onActiveSelectionChanged = viewModel::updateActiveSelection,
                                onCommitSelection = viewModel::commitWordSelection,
                                onClearMismatch = viewModel::clearMismatchFlash,
                                onContinue = { viewModel.advanceTo(UniverseStep.MEMORIES) },
                            )

                            UniverseStep.MEMORIES -> MemoriesScreen(
                                customPhotoUris = uiState.memoryPhotoUris,
                                revealedMemoryIds = uiState.revealedMemoryIds,
                                focusedMemoryId = uiState.focusedMemoryId,
                                onToggleFocus = viewModel::toggleMemoryFocus,
                                onRevealMemory = viewModel::markMemoryRevealed,
                                onUpdatePhoto = viewModel::updateMemoryPhoto,
                                onContinue = { viewModel.advanceTo(UniverseStep.CONFESSION) },
                            )

                            UniverseStep.CONFESSION -> ConfessionScreen(
                                onContinue = { viewModel.advanceTo(UniverseStep.SURPRISE) },
                            )

                            UniverseStep.SURPRISE -> SurpriseScreen(
                                isRevealed = uiState.surpriseRevealed,
                                onRevealSurprise = viewModel::revealSurprise,
                                onContinue = { viewModel.advanceTo(UniverseStep.ORBITS) },
                            )

                            UniverseStep.ORBITS -> OrbitsScreen(
                                orbitAligned = uiState.orbitAligned,
                                showNoPressureDialog = uiState.showNoPressureDialog,
                                onOrbitAligned = viewModel::triggerOrbitSuccess,
                                onShowNoPressureDialog = viewModel::setNoPressureDialogVisible,
                            )

                            UniverseStep.FINAL_SUCCESS -> FinalSuccessScreen(
                                onOpenWhatsApp = {
                                    WhatsAppLauncher.openWhatsApp(
                                        context = context,
                                        message = whatsAppMessage,
                                        phoneNumber = whatsAppPhone,
                                    )
                                },
                                onRestart = { viewModel.restartJourney() },
                            )
                        }
                    }
                }

                // Compact floating 3D Explore Dock when inspecting the WebGL scene
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.explore3DMode,
                    enter = fadeIn(tween(350)),
                    exit = fadeOut(tween(250)),
                    modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                    ThreeDExploreDock(
                        activePreset = uiState.active3DScene,
                        onSelectPreset = viewModel::select3DScene,
                        onResetCamera = viewModel::reset3DCamera,
                    )
                }
            }
        }

        SuccessModal(
            visible = uiState.showSuccessModal,
            initialMessage = whatsAppMessage,
            initialPhone = whatsAppPhone,
            onSendWhatsApp = { message, phone ->
                whatsAppMessage = message
                whatsAppPhone = phone
                WhatsAppLauncher.openWhatsApp(
                    context = context,
                    message = message,
                    phoneNumber = phone,
                )
                viewModel.closeSuccessModalAndFinish()
            },
            onClose = { viewModel.closeSuccessModalAndFinish() },
        )

        MusicStudioDialog(
            visible = uiState.showMusicStudio,
            selectedModel = uiState.selectedLyriaModel,
            musicGenState = uiState.musicGenState,
            musicUiState = musicState,
            onSelectModel = viewModel::selectLyriaModel,
            onGenerate = { prompt, modelOption ->
                viewModel.generateMusic(
                    prompt = prompt,
                    modelOption = modelOption,
                    repository = lyriaRepository,
                    onAudioReady = { file, label ->
                        musicController.playGeneratedFile(file, label)
                    },
                )
            },
            onUseOriginalTrack = { musicController.switchToDefaultTrack() },
            onDismiss = { viewModel.setShowMusicStudio(false) },
        )
    }
}
