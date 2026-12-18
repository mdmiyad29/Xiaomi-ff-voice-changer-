package com.example.turbovoice.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.turbovoice.ui.components.EdgeHandle
import com.example.turbovoice.ui.components.GameTurboSidebarDrawer
import com.example.turbovoice.ui.components.OverlayControlCard
import com.example.turbovoice.ui.components.TurboHeaderCard
import com.example.turbovoice.ui.components.VoiceChangerCard
import com.example.turbovoice.ui.theme.LocalTurboPalette

@Composable
fun TurboVoiceScreen(
    viewModel: MainViewModel,
    onRequestMicPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalTurboPalette.current
    val uiState by viewModel.voiceState.collectAsStateWithLifecycle()
    val isSidebarOpen by viewModel.isSidebarOpen.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = isSidebarOpen) {
        viewModel.closeSidebar()
    }

    val handleMicToggle: () -> Unit = {
        if (uiState.isMicActive || viewModel.hasRecordAudioPermission(context)) {
            viewModel.toggleMic(context)
        } else {
            onRequestMicPermission()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.accent.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.92f, size.height * 0.06f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.92f, size.height * 0.06f)
                )
            }
            .pointerInput(isSidebarOpen) {
                var startX = 0f
                detectHorizontalDragGestures(
                    onDragStart = { offset -> startX = offset.x },
                    onHorizontalDrag = { _, dragAmount ->
                        if (!isSidebarOpen && startX <= 72f && dragAmount > 24f) {
                            viewModel.openSidebar()
                        } else if (isSidebarOpen && dragAmount < -24f) {
                            viewModel.closeSidebar()
                        }
                    }
                )
            }
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .align(Alignment.TopCenter)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    TurboHeaderCard(
                        isOverlayRunning = uiState.isOverlayRunning,
                        isMicActive = uiState.isMicActive
                    )

                    OverlayControlCard(
                        isOverlayRunning = uiState.isOverlayRunning,
                        onStartOverlay = { viewModel.startOverlay(context) },
                        onStopOverlay = { viewModel.stopOverlay(context) },
                        onLaunchFreeFire = { viewModel.launchFreeFire(context) }
                    )

                    VoiceChangerCard(
                        selectedPreset = uiState.selectedPreset,
                        pitchRate = uiState.pitchRate,
                        frequencyHz = uiState.frequencyHz,
                        audioLevel = uiState.audioLevel,
                        isMicActive = uiState.isMicActive,
                        onSelectPreset = viewModel::selectPreset,
                        onPitchChange = viewModel::updatePitch,
                        onFrequencyChange = viewModel::updateFrequency,
                        onToggleMic = handleMicToggle
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // Left-edge floating handle inside the app
        EdgeHandle(
            onOpenSidebar = viewModel::openSidebar,
            modifier = Modifier.align(Alignment.CenterStart)
        )

        // Backdrop scrim
        AnimatedVisibility(
            visible = isSidebarOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.58f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = viewModel::closeSidebar
                    )
            )
        }

        // Slide-out Game Turbo Sidebar Drawer
        AnimatedVisibility(
            visible = isSidebarOpen,
            enter = slideInHorizontally(initialOffsetX = { -it }),
            exit = slideOutHorizontally(targetOffsetX = { -it }),
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            GameTurboSidebarDrawer(
                selectedPreset = uiState.selectedPreset,
                pitchRate = uiState.pitchRate,
                audioLevel = uiState.audioLevel,
                isMicActive = uiState.isMicActive,
                onSelectPreset = viewModel::selectPreset,
                onPitchChange = viewModel::updatePitch,
                onToggleMic = handleMicToggle,
                onLaunchFreeFire = { viewModel.launchFreeFire(context) },
                onRamBoost = { viewModel.boostRam(context) },
                onClose = viewModel::closeSidebar
            )
        }
    }
}
