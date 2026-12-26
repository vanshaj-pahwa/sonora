package app.vanshajpahwa.sonora.ui.screen.flight

import app.vanshajpahwa.sonora.ui.component.TileText
import app.vanshajpahwa.sonora.ui.component.TileCard
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.Airplane
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.flight_some_failed
import app.vanshajpahwa.sonora.resources.n_song
import app.vanshajpahwa.sonora.resources.flight_tile_text
import app.vanshajpahwa.sonora.resources.flight_some_ready
import app.vanshajpahwa.sonora.resources.flight_ready_title
import app.vanshajpahwa.sonora.resources.flight_tile_running
import app.vanshajpahwa.sonora.resources.flight_title
import app.vanshajpahwa.sonora.resources.duration_minutes
import app.vanshajpahwa.sonora.resources.duration_hours_minutes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.mediaservice.handler.FlightHandler
import app.vanshajpahwa.domain.mediaservice.handler.FlightPhase
import app.vanshajpahwa.sonora.ui.component.SonoraProgressBar
import app.vanshajpahwa.sonora.ui.component.glassPageCardFill
import app.vanshajpahwa.sonora.ui.theme.typo
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/** "9 hr 20 min" or "38 min". */
@Composable
internal fun flightLength(seconds: Long): String {
    val minutes = ((seconds + 30) / 60).toInt().coerceAtLeast(1)
    return if (minutes >= 60) {
        stringResource(Res.string.duration_hours_minutes, minutes / 60, minutes % 60)
    } else {
        stringResource(Res.string.duration_minutes, minutes)
    }
}

/** The fill of a card or an icon tile on a flight page, for either theme. */
@Composable
internal fun flightFill(glass: Boolean): Color =
    if (glass) glassPageCardFill() else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)

/** A round icon with a title and a line under it: what a flight page is about to say. */
@Composable
internal fun FlightHeadline(
    icon: ImageVector,
    title: String,
    text: String,
    glass: Boolean,
    modifier: Modifier = Modifier,
    /** Fills the circle, for the page that says everything is ready. */
    accent: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(72.dp).clip(CircleShape).background(if (accent) scheme.primary else flightFill(glass)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (accent) scheme.onPrimary else scheme.onBackground,
                modifier = Modifier.size(32.dp),
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = title,
            style = typo().titleLarge,
            color = scheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(6.dp))
        Text(text = text, style = typo().bodyMedium, color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

/** The way to the flight pages from the Downloaded page. While songs are being saved it counts them. */
@Composable
fun FlightTile(
    glass: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    flight: FlightHandler = koinInject(),
) {
    val status by flight.status.collectAsStateWithLifecycle()
    val current = status
    TileCard(
        icon = SonoraIcons.Airplane,
        title =
            when {
                current == null -> stringResource(Res.string.flight_title)
                current.running -> stringResource(Res.string.flight_tile_running, current.done, current.total)
                current.phase == FlightPhase.Ready -> stringResource(Res.string.flight_ready_title)
                else -> pluralStringResource(Res.plurals.flight_some_ready, current.total, current.done, current.total)
            },
        glass = glass,
        onClick = onClick,
        modifier = modifier,
    ) {
        when {
            current == null -> TileText(stringResource(Res.string.flight_tile_text))
            current.running ->
                SonoraProgressBar(
                    progress = { current.done.toFloat() / current.total.coerceAtLeast(1) },
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                )
            current.phase == FlightPhase.Ready -> TileText(pluralStringResource(Res.plurals.n_song, current.total, current.total))
            else -> TileText(stringResource(Res.string.flight_some_failed, current.failed.size))
        }
    }
}
