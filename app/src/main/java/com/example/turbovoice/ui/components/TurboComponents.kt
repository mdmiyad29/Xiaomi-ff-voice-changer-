package com.example.turbovoice.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.turbovoice.R
import com.example.turbovoice.model.VoicePreset
import com.example.turbovoice.ui.theme.LocalTurboPalette
import java.util.Locale

@Composable
fun TurboHeaderCard(
    isOverlayRunning: Boolean,
    isMicActive: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalTurboPalette.current
    val isLive = isOverlayRunning || isMicActive

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = palette.card,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val badgeCd = stringResource(R.string.cd_mi_badge)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .shadow(10.dp, RoundedCornerShape(13.dp), ambientColor = palette.accent, spotColor = palette.accent)
                        .clip(RoundedCornerShape(13.dp))
                        .background(palette.accent)
                        .semantics { contentDescription = badgeCd },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "MI",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.brand_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.brand_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = CircleShape,
                color = if (isLive) palette.accentSoft else palette.greenSoft,
                border = BorderStroke(
                    1.dp,
                    if (isLive) palette.accent.copy(alpha = 0.45f) else palette.green.copy(alpha = 0.30f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isLive) palette.accent else palette.green)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isLive) stringResource(R.string.status_active) else stringResource(R.string.status_ready),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isLive) palette.accentLight else palette.green
                    )
                }
            }
        }
    }
}

@Composable
fun OverlayControlCard(
    isOverlayRunning: Boolean,
    onStartOverlay: () -> Unit,
    onStopOverlay: () -> Unit,
    onLaunchFreeFire: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTurboPalette.current

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = palette.card),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(palette.bannerStart, palette.bannerEnd)
                        )
                    )
                    .border(1.dp, palette.bannerBorder, MaterialTheme.shapes.medium)
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.overlay_card_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(R.string.overlay_card_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = onStartOverlay,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("start_overlay_button"),
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isOverlayRunning) palette.green else palette.accent,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_start_overlay),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onLaunchFreeFire,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("launch_ff_button"),
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.btn_launch_ff),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onStopOverlay,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("stop_overlay_button"),
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.cardElevated,
                        contentColor = palette.textPrimary
                    ),
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stop,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.btn_stop_overlay),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "* ${stringResource(R.string.overlay_permission_note)}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMuted
            )
        }
    }
}

@Composable
fun VoiceChangerCard(
    selectedPreset: VoicePreset,
    pitchRate: Float,
    frequencyHz: Int,
    audioLevel: Float,
    isMicActive: Boolean,
    onSelectPreset: (VoicePreset) -> Unit,
    onPitchChange: (Float) -> Unit,
    onFrequencyChange: (Int) -> Unit,
    onToggleMic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTurboPalette.current

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = palette.card),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.voice_control_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                }
                Text(
                    text = selectedPreset.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentLight
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            PresetGrid(
                selectedPreset = selectedPreset,
                useShortLabels = false,
                onSelectPreset = onSelectPreset,
                tagPrefix = "main_preset"
            )

            Spacer(modifier = Modifier.height(14.dp))

            LabeledSlider(
                label = stringResource(R.string.label_pitch_rate),
                valueText = String.format(Locale.US, "%.2fx", pitchRate),
                value = pitchRate,
                valueRange = 0.65f..1.45f,
                onValueChange = onPitchChange,
                testTag = "main_pitch_slider"
            )

            Spacer(modifier = Modifier.height(6.dp))

            LabeledSlider(
                label = stringResource(R.string.label_frequency),
                valueText = "$frequencyHz Hz",
                value = frequencyHz.toFloat(),
                valueRange = 350f..4500f,
                onValueChange = { onFrequencyChange(((it / 50f).toInt() * 50).coerceIn(350, 4500)) },
                testTag = "main_freq_slider"
            )

            Spacer(modifier = Modifier.height(8.dp))

            AudioMeterBox(
                label = stringResource(R.string.label_audio_meter),
                isMicActive = isMicActive,
                audioLevel = audioLevel
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onToggleMic,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("main_mic_toggle_button"),
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isMicActive) palette.danger else palette.accent,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = if (isMicActive) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isMicActive) stringResource(R.string.btn_mic_stop) else stringResource(R.string.btn_mic_start),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun PresetGrid(
    selectedPreset: VoicePreset,
    useShortLabels: Boolean,
    onSelectPreset: (VoicePreset) -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalTurboPalette.current
    val rows = VoicePreset.entries.chunked(3)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { rowPresets ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowPresets.forEach { preset ->
                    val isSelected = preset == selectedPreset
                    val bgColor by animateColorAsState(
                        targetValue = if (isSelected) palette.accentSoft else palette.cardElevated,
                        animationSpec = tween(160),
                        label = "presetBg"
                    )
                    val borderColor by animateColorAsState(
                        targetValue = if (isSelected) palette.accent else palette.border,
                        animationSpec = tween(160),
                        label = "presetBorder"
                    )
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) palette.accentLight else palette.textPrimary,
                        animationSpec = tween(160),
                        label = "presetText"
                    )

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(MaterialTheme.shapes.small)
                            .clickable { onSelectPreset(preset) }
                            .testTag("${tagPrefix}_${preset.id}"),
                        shape = MaterialTheme.shapes.small,
                        color = bgColor,
                        border = BorderStroke(1.dp, borderColor)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (useShortLabels) preset.shortName else preset.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                color = textColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalTurboPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMuted
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textPrimary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            colors = SliderDefaults.colors(
                thumbColor = palette.accent,
                activeTrackColor = palette.accent,
                inactiveTrackColor = palette.cardElevated
            )
        )
    }
}

@Composable
fun AudioMeterBox(
    label: String,
    isMicActive: Boolean,
    audioLevel: Float,
    modifier: Modifier = Modifier
) {
    val palette = LocalTurboPalette.current
    val animatedLevel by animateFloatAsState(
        targetValue = audioLevel.coerceIn(0f, 1f),
        animationSpec = tween(75),
        label = "audioLevel"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = palette.cardElevated,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted
                )
                Text(
                    text = if (isMicActive) stringResource(R.string.mic_status_on) else stringResource(R.string.mic_status_off),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isMicActive) palette.green else palette.textMuted
                )
            }
            Spacer(modifier = Modifier.height(7.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color(0x14FFFFFF))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedLevel)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(palette.green, palette.accent)
                            )
                        )
                )
            }
        }
    }
}

@Composable
fun EdgeHandle(
    onOpenSidebar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTurboPalette.current
    val handleCd = stringResource(R.string.cd_edge_handle)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .width(48.dp)
            .height(116.dp)
            .pointerInput(Unit) {
                detectHorizontalDragGestures { _, dragAmount ->
                    if (dragAmount > 14f) {
                        onOpenSidebar()
                    }
                }
            }
            .clickable(onClick = onOpenSidebar)
            .semantics { contentDescription = handleCd }
            .testTag("edge_handle"),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .width(15.dp)
                .height(108.dp)
                .shadow(10.dp, RoundedCornerShape(topEnd = 14.dp, bottomEnd = 14.dp), ambientColor = palette.accent, spotColor = palette.accent)
                .clip(RoundedCornerShape(topEnd = 14.dp, bottomEnd = 14.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.accent.copy(alpha = 0.90f),
                            palette.accent.copy(alpha = 0.48f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.88f))
            )
        }
    }
}

@Composable
fun GameTurboSidebarDrawer(
    selectedPreset: VoicePreset,
    pitchRate: Float,
    audioLevel: Float,
    isMicActive: Boolean,
    onSelectPreset: (VoicePreset) -> Unit,
    onPitchChange: (Float) -> Unit,
    onToggleMic: () -> Unit,
    onLaunchFreeFire: () -> Unit,
    onRamBoost: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTurboPalette.current

    Surface(
        modifier = modifier
            .fillMaxHeight()
            .widthIn(min = 280.dp, max = 330.dp)
            .fillMaxWidth(0.84f),
        color = palette.drawer,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.sidebar_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.accentLight
                    )
                    Text(
                        text = stringResource(R.string.sidebar_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted
                    )
                }
                OutlinedButton(
                    onClick = onClose,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("close_sidebar_button"),
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.cardElevated,
                        contentColor = palette.textPrimary
                    ),
                    border = BorderStroke(1.dp, palette.border),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_sidebar),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.btn_close),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = palette.border)
            Spacer(modifier = Modifier.height(12.dp))

            PresetGrid(
                selectedPreset = selectedPreset,
                useShortLabels = true,
                onSelectPreset = onSelectPreset,
                tagPrefix = "drawer_preset"
            )

            Spacer(modifier = Modifier.height(14.dp))

            LabeledSlider(
                label = stringResource(R.string.label_pitch_short),
                valueText = String.format(Locale.US, "%.2fx", pitchRate),
                value = pitchRate,
                valueRange = 0.65f..1.45f,
                onValueChange = onPitchChange,
                testTag = "drawer_pitch_slider"
            )

            Spacer(modifier = Modifier.height(8.dp))

            AudioMeterBox(
                label = stringResource(R.string.label_voice_level),
                isMicActive = isMicActive,
                audioLevel = audioLevel
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onToggleMic,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("drawer_mic_toggle_button"),
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isMicActive) palette.danger else palette.accent,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = if (isMicActive) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.btn_mic_toggle_drawer),
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onLaunchFreeFire,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("drawer_launch_ff_button"),
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.cardElevated,
                        contentColor = palette.textPrimary
                    ),
                    border = BorderStroke(1.dp, palette.border),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Speed,
                        contentDescription = null,
                        tint = palette.cyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.btn_launch_ff_short),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onRamBoost,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("drawer_ram_boost_button"),
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.cardElevated,
                        contentColor = palette.textPrimary
                    ),
                    border = BorderStroke(1.dp, palette.border),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = palette.green,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.btn_ram_boost),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
