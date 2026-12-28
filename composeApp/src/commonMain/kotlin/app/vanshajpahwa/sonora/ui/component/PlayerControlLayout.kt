package app.vanshajpahwa.sonora.ui.component

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.domain.mediaservice.handler.ControlState
import app.vanshajpahwa.domain.mediaservice.handler.RepeatState
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.ui.icon.PauseCircle
import app.vanshajpahwa.sonora.ui.icon.PlayCircle
import app.vanshajpahwa.sonora.ui.icon.Repeat
import app.vanshajpahwa.sonora.ui.icon.RepeatOne
import app.vanshajpahwa.sonora.ui.icon.Shuffle
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.SkipNext
import app.vanshajpahwa.sonora.ui.icon.SkipPrevious
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.pause
import app.vanshajpahwa.sonora.resources.play
import app.vanshajpahwa.sonora.resources.repeat_all
import app.vanshajpahwa.sonora.resources.repeat_off
import app.vanshajpahwa.sonora.resources.repeat_one
import app.vanshajpahwa.sonora.resources.shuffle
import app.vanshajpahwa.sonora.resources.skip_next
import app.vanshajpahwa.sonora.resources.skip_previous
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.viewModel.UIEvent
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

private val FULL_ROW_HEIGHT = 96.dp
private val FULL_PLAY_ICON = 80.dp
private val ROW_EDGE = 16.dp

/**
 * The empty space between the play button's circle and the foot of the full size row. The five
 * buttons share [rowWidth], so on a narrow screen the circle is smaller and this is more.
 */
internal fun spaceUnderPlay(rowWidth: Dp): Dp {
    // The circle takes 208 of the 256 units its icon is drawn in.
    val circle = minOf(FULL_PLAY_ICON, (rowWidth - ROW_EDGE * 2) / 5) * (208f / 256f)
    return (FULL_ROW_HEIGHT - circle) / 2
}

/**
 * The transport row: shuffle, previous, play or pause, next, repeat.
 *
 * @param backdrop when not null, previous and next are drawn as glass circles sampling it. The
 * caller passes it only while liquid glass is on and supported, and this row must sit beside the
 * backdrop's source, never inside it. Null draws the row with no surface behind any button.
 */
@Composable
fun PlayerControlLayout(
    controllerState: ControlState,
    isSmallSize: Boolean = false,
    contentColor: Color = SonoraColors.OnArtwork,
    backdrop: PlatformBackdrop? = null,
    onUIEvent: (UIEvent) -> Unit,
) {
    // The glass takes the touch target's own circle, so turning it on moves nothing in the row.
    val skipSurface =
        if (backdrop != null) {
            Modifier.liquidGlass(backdrop, CircleShape)
        } else {
            Modifier.background(Color.Transparent)
        }
    val height = if (isSmallSize) 56.dp else FULL_ROW_HEIGHT
    // Each pair is (drawn icon size, touch target size).
    //
    // Full-size player: play/pause is deliberately dominant and the surrounding transport
    // controls are small, so the eye lands on one control instead of five competing ones.
    // Play is ~2.7x prev/next; it used to be 1.7x, which read as five similar buttons.
    //
    // The drawn sizes shrank but every touch target is now at least 48.dp, the Material
    // minimum, so the smaller icons are easier to hit than before rather than harder.
    //
    // Mini player targets were 28.dp and 38.dp, both under the 48.dp minimum, on the surface most
    // used while moving. Drawn sizes are unchanged so it still looks compact; only the touch
    // targets grew, which is why the row height rises from 48 to 56.
    val smallIcon = if (isSmallSize) 20.dp to 48.dp else 24.dp to 48.dp
    val mediumIcon = if (isSmallSize) 28.dp to 48.dp else 30.dp to 48.dp
    val bigIcon = if (isSmallSize) 38.dp to 48.dp else FULL_PLAY_ICON to FULL_ROW_HEIGHT
    val edge = if (isSmallSize) 0.dp else PLAYER_EDGE_OFFSET
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier =
            Modifier
                .fillMaxWidth()
                .height(height)
                .padding(horizontal = ROW_EDGE),
    ) {
        // Shuffle and repeat stand at the edges, repeat under the heart beside the title.
        Box(Modifier.weight(1f).offset(x = -edge), contentAlignment = if (isSmallSize) Alignment.Center else Alignment.CenterStart) {
            Box(
                modifier =
                    Modifier
                        .background(Color.Transparent)
                        .size(smallIcon.second)
                        .aspectRatio(1f)
                        .clip(
                            CircleShape,
                        )
                        .toggleable(value = controllerState.isShuffle, role = Role.Switch) {
                            onUIEvent(UIEvent.Shuffle)
                        },
                contentAlignment = Alignment.Center,
            ) {
                Crossfade(targetState = controllerState.isShuffle, label = "Shuffle Button") { isShuffle ->
                    if (!isShuffle) {
                        Icon(
                            imageVector = SonoraIcons.Shuffle,
                            tint = contentColor,
                            contentDescription = stringResource(Res.string.shuffle),
                            modifier = Modifier.size(smallIcon.first),
                        )
                    } else {
                        Icon(
                            imageVector = SonoraIcons.Shuffle,
                            tint = MaterialTheme.colorScheme.primary,
                            contentDescription = stringResource(Res.string.shuffle),
                            modifier = Modifier.size(smallIcon.first),
                        )
                    }
                }
            }
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Box(
                modifier =
                    Modifier
                        .size(mediumIcon.second)
                        .aspectRatio(1f)
                        .then(skipSurface)
                        .clip(
                            CircleShape,
                        )
                        .clickable(role = Role.Button) {
                            if (controllerState.isPreviousAvailable) {
                                onUIEvent(UIEvent.Previous)
                            }
                        },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = SonoraIcons.SkipPrevious,
                    tint = if (controllerState.isPreviousAvailable) contentColor else contentColor.copy(alpha = 0.4f),
                    contentDescription = stringResource(Res.string.skip_previous),
                    modifier = Modifier.size(mediumIcon.first),
                )
            }
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Box(
                modifier =
                    Modifier
                        .background(Color.Transparent)
                        .size(bigIcon.second)
                        .aspectRatio(1f)
                        .clip(
                            CircleShape,
                        )
                        .clickable(role = Role.Button) {
                            onUIEvent(UIEvent.PlayPause)
                        },
                contentAlignment = Alignment.Center,
            ) {
                Crossfade(targetState = controllerState.isPlaying) { isPlaying ->
                    if (!isPlaying) {
                        Icon(
                            imageVector = SonoraIcons.PlayCircle,
                            tint = contentColor,
                            contentDescription = stringResource(Res.string.play),
                            modifier = Modifier.size(bigIcon.first),
                        )
                    } else {
                        Icon(
                            imageVector = SonoraIcons.PauseCircle,
                            tint = contentColor,
                            contentDescription = stringResource(Res.string.pause),
                            modifier = Modifier.size(bigIcon.first),
                        )
                    }
                }
            }
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Box(
                modifier =
                    Modifier
                        .size(mediumIcon.second)
                        .aspectRatio(1f)
                        .then(skipSurface)
                        .clip(
                            CircleShape,
                        )
                        .clickable(role = Role.Button) {
                            if (controllerState.isNextAvailable) {
                                onUIEvent(UIEvent.Next)
                            }
                        },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = SonoraIcons.SkipNext,
                    tint = if (controllerState.isNextAvailable) contentColor else contentColor.copy(alpha = 0.4f),
                    contentDescription = stringResource(Res.string.skip_next),
                    modifier = Modifier.size(mediumIcon.first),
                )
            }
        }
        Box(Modifier.weight(1f).offset(x = edge), contentAlignment = if (isSmallSize) Alignment.Center else Alignment.CenterEnd) {
            Box(
                modifier =
                    Modifier
                        .size(smallIcon.second)
                        .aspectRatio(1f)
                        .clip(
                            CircleShape,
                        )
                        .clickable(role = Role.Button) {
                            onUIEvent(UIEvent.Repeat)
                        },
                contentAlignment = Alignment.Center,
            ) {
                Crossfade(targetState = controllerState.repeatState) { rs ->
                    when (rs) {
                        is RepeatState.None -> {
                            Icon(
                                imageVector = SonoraIcons.Repeat,
                                tint = contentColor,
                                contentDescription = stringResource(Res.string.repeat_off),
                                modifier = Modifier.size(smallIcon.first),
                            )
                        }

                        RepeatState.All -> {
                            Icon(
                                imageVector = SonoraIcons.Repeat,
                                tint = MaterialTheme.colorScheme.primary,
                                contentDescription = stringResource(Res.string.repeat_all),
                                modifier = Modifier.size(smallIcon.first),
                            )
                        }

                        RepeatState.One -> {
                            Icon(
                                imageVector = SonoraIcons.RepeatOne,
                                tint = MaterialTheme.colorScheme.primary,
                                contentDescription = stringResource(Res.string.repeat_one),
                                modifier = Modifier.size(smallIcon.first),
                            )
                        }
                    }
                }
            }
        }
    }
}