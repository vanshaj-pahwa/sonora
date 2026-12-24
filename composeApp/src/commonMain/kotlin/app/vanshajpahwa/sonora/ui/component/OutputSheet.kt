package app.vanshajpahwa.sonora.ui.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.mediaservice.handler.MediaPlayerHandler
import app.vanshajpahwa.sonora.expect.OutputDevice
import app.vanshajpahwa.sonora.expect.OutputKind
import app.vanshajpahwa.sonora.expect.openOutputSwitcher
import app.vanshajpahwa.sonora.expect.rememberMediaVolume
import app.vanshajpahwa.sonora.expect.rememberOutputDevice
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.connect_a_device_description
import app.vanshajpahwa.sonora.resources.media_volume
import app.vanshajpahwa.sonora.resources.output_bluetooth
import app.vanshajpahwa.sonora.resources.output_car
import app.vanshajpahwa.sonora.resources.output_display
import app.vanshajpahwa.sonora.resources.output_more_devices
import app.vanshajpahwa.sonora.resources.output_phone_speaker
import app.vanshajpahwa.sonora.resources.output_playing_on
import app.vanshajpahwa.sonora.resources.output_speaker
import app.vanshajpahwa.sonora.resources.output_this_phone
import app.vanshajpahwa.sonora.resources.output_wired
import app.vanshajpahwa.sonora.ui.icon.ArrowForwardIos
import app.vanshajpahwa.sonora.ui.icon.Bluetooth
import app.vanshajpahwa.sonora.ui.icon.Cast
import app.vanshajpahwa.sonora.ui.icon.DirectionsCar
import app.vanshajpahwa.sonora.ui.icon.Headphones
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.Speaker
import app.vanshajpahwa.sonora.ui.icon.VolumeOff
import app.vanshajpahwa.sonora.ui.icon.VolumeUp
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import kotlin.math.roundToInt

internal fun OutputKind.icon(): ImageVector =
    when (this) {
        OutputKind.Phone -> SonoraIcons.VolumeUp
        OutputKind.Wired -> SonoraIcons.Headphones
        OutputKind.Bluetooth -> SonoraIcons.Bluetooth
        OutputKind.Speaker -> SonoraIcons.Speaker
        OutputKind.Cast -> SonoraIcons.Cast
        OutputKind.Car -> SonoraIcons.DirectionsCar
    }

@Composable
internal fun OutputKind.label(): String =
    stringResource(
        when (this) {
            OutputKind.Phone -> Res.string.output_phone_speaker
            OutputKind.Wired -> Res.string.output_wired
            OutputKind.Bluetooth -> Res.string.output_bluetooth
            OutputKind.Speaker -> Res.string.output_speaker
            OutputKind.Cast -> Res.string.output_display
            OutputKind.Car -> Res.string.output_car
        },
    )

/** What the device calls itself, or failing that what kind of thing it is. */
@Composable
private fun OutputDevice.title(): String =
    when {
        kind == OutputKind.Phone -> stringResource(Res.string.output_this_phone)
        name.isNotBlank() -> name
        else -> kind.label()
    }

/**
 * Where the sound is going, its volume, and the way to send it somewhere else.
 *
 * Only the system can move audio between outputs or pair a new one: MediaRouter2.transferTo
 * refuses a system route from an app without routing permission. So there is one row for that,
 * and it opens the system picker rather than a list of devices that would each open the same one.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutputSheet(
    onDismiss: () -> Unit,
    mediaPlayerHandler: MediaPlayerHandler = koinInject(),
) {
    val device = rememberOutputDevice()
    val volume = rememberMediaVolume()
    val controlState by mediaPlayerHandler.controlState.collectAsStateWithLifecycle()
    val colors = rememberSurfaceDarkColors()
    val accent = MaterialTheme.colorScheme.primary
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var handingOff by remember { mutableStateOf(false) }
    // The system picker is a sheet of its own. This one slides away first and the picker opens
    // only once it has gone, so the two are never on screen together.
    val handOff: () -> Unit = {
        if (!handingOff) {
            handingOff = true
            scope.launch { sheetState.hide() }.invokeOnCompletion {
                if (sheetState.isVisible) {
                    handingOff = false
                } else {
                    onDismiss()
                    openOutputSwitcher()
                }
            }
        }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .5f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = SonoraShapes.SheetTop,
            colors = CardDefaults.cardColors().copy(containerColor = colors.container),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 12.dp),
            ) {
                Spacer(Modifier.height(5.dp))
                Box(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(60.dp)
                        .height(4.dp)
                        .clip(SonoraShapes.Capsule)
                        .background(colors.handle),
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    text = stringResource(Res.string.output_playing_on),
                    style = typo().titleMedium,
                    color = colors.content,
                )
                Spacer(Modifier.height(14.dp))
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(SonoraShapes.Container)
                            .background(colors.content.copy(alpha = 0.06f))
                            .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 4.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(device.kind.icon(), contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = device.title(),
                                style = typo().labelMedium,
                                color = colors.content,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (device.kind == OutputKind.Phone || device.name.isNotBlank()) {
                                Text(text = device.kind.label(), style = typo().bodyMedium, color = colors.subtitle, maxLines = 1)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        LevelBars(playing = controlState.isPlaying, color = accent)
                    }
                    Spacer(Modifier.height(2.dp))
                    VolumeRow(
                        fraction = volume.fraction,
                        onChange = volume.set,
                        tint = colors.subtitle,
                        accent = accent,
                        track = colors.handle,
                        thumb = colors.content,
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutputRow(
                    icon = SonoraIcons.Cast,
                    title = stringResource(Res.string.output_more_devices),
                    subtitle = stringResource(Res.string.connect_a_device_description),
                    colors = colors,
                    showChevron = true,
                    onClick = handOff,
                )
            }
        }
    }
}

/** The media volume as a slider with its level beside it as a percentage. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VolumeRow(
    fraction: Float,
    onChange: (Float) -> Unit,
    tint: Color,
    accent: Color,
    track: Color,
    thumb: Color,
) {
    // The system reports volume in steps, so following it mid drag would pull the thumb back
    // under the finger. The drag owns the value until it ends.
    var dragged by remember { mutableStateOf<Float?>(null) }
    val shown = (dragged ?: fraction).coerceIn(0f, 1f)
    val label = stringResource(Res.string.media_volume)
    val sliderColors =
        SliderDefaults.colors(
            thumbColor = thumb,
            activeTrackColor = accent,
            inactiveTrackColor = track,
        )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (shown <= 0f) SonoraIcons.VolumeOff else SonoraIcons.VolumeUp,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(10.dp))
        Slider(
            value = shown,
            onValueChange = {
                dragged = it
                onChange(it)
            },
            onValueChangeFinished = { dragged = null },
            modifier = Modifier.weight(1f).semantics { contentDescription = label },
            track = { sliderState ->
                SliderDefaults.Track(
                    modifier = Modifier.height(4.dp),
                    enabled = true,
                    sliderState = sliderState,
                    colors = sliderColors,
                    thumbTrackGapSize = 0.dp,
                    drawTick = { _, _ -> },
                    drawStopIndicator = null,
                )
            },
            thumb = {
                SliderDefaults.Thumb(
                    modifier = Modifier.height(18.dp).width(8.dp).padding(vertical = 4.dp),
                    thumbSize = DpSize(8.dp, 8.dp),
                    interactionSource = remember { MutableInteractionSource() },
                    colors = sliderColors,
                    enabled = true,
                )
            },
        )
        Spacer(Modifier.width(10.dp))
        // Wide enough for "100%", so the slider does not change length as the number does.
        Text(
            text = "${(shown * 100).roundToInt()}%",
            style = typo().bodyMedium,
            color = tint,
            maxLines = 1,
            textAlign = TextAlign.End,
            modifier = Modifier.width(40.dp),
        )
    }
}

@Composable
private fun OutputRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    colors: SurfaceDarkColors,
    showChevron: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(SonoraShapes.Media)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(colors.content.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = colors.content, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = typo().labelMedium, color = colors.content, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) {
                Text(text = subtitle, style = typo().bodyMedium, color = colors.subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (showChevron) {
            Spacer(Modifier.width(12.dp))
            Icon(SonoraIcons.ArrowForwardIos, contentDescription = null, tint = colors.subtitle, modifier = Modifier.size(14.dp))
        }
    }
}

/** Five bars that move while music plays and rest at fixed heights while it does not. */
@Composable
private fun LevelBars(
    playing: Boolean,
    color: Color,
) {
    val transition = rememberInfiniteTransition()
    val resting = listOf(0.4f, 0.9f, 0.6f, 1f, 0.5f)
    Row(
        modifier = Modifier.height(20.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        resting.forEachIndexed { index, rest ->
            val moving by transition.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(420 + index * 90, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            )
            Box(
                Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .graphicsLayer {
                        scaleY = if (playing) moving else rest
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    }.clip(CircleShape)
                    .background(color),
            )
        }
    }
}
