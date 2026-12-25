package app.vanshajpahwa.sonora.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import app.vanshajpahwa.sonora.ui.component.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import app.vanshajpahwa.sonora.ui.component.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.domain.data.model.update.UpdateData
import app.vanshajpahwa.sonora.expect.openUrl
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.expect.ui.isLiquidGlassSupported
import app.vanshajpahwa.sonora.expect.ui.UpdateInstallState
import app.vanshajpahwa.sonora.expect.ui.UpdateInstaller
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.update
import app.vanshajpahwa.sonora.resources.update_allow_installs
import app.vanshajpahwa.sonora.resources.update_close
import app.vanshajpahwa.sonora.resources.update_download_failed
import app.vanshajpahwa.sonora.resources.update_downloading
import app.vanshajpahwa.sonora.resources.update_not_now
import app.vanshajpahwa.sonora.resources.update_sheet_no_notes
import app.vanshajpahwa.sonora.resources.update_sheet_title
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.utils.LATEST_RELEASE_URL
import org.jetbrains.compose.resources.stringResource

/**
 * One installer for the whole app, so a download started from Home still shows its progress in
 * Settings. Null where the platform cannot install an APK.
 */
val LocalUpdateInstaller = staticCompositionLocalOf<UpdateInstaller?> { null }

/** Installs in place when the release carries an APK; otherwise, or after a failed download, opens the release page. */
fun startUpdate(
    installer: UpdateInstaller?,
    update: UpdateData,
) {
    val apkUrl = update.apkUrl
    if (installer != null && apkUrl != null && installer.state != UpdateInstallState.Failed) {
        installer.install(apkUrl, update.tagName)
    } else {
        openUrl(LATEST_RELEASE_URL)
    }
}

@Immutable
private data class UpdateColors(
    val container: Color,
    val title: Color,
    val supporting: Color,
    val button: Color,
    val buttonText: Color,
    val bar: Color,
    val barAccent: Color,
    val sheetButton: Color,
)

private val DarkUpdateColors =
    UpdateColors(
        container = Color(0xFF12304A),
        title = Color.White,
        supporting = Color(0xFFBCD9F5),
        button = Color(0xFFD3E8FD),
        buttonText = Color(0xFF06263F),
        bar = Color(0xFF3F82B8),
        barAccent = Color(0xFF9CCBFB),
        sheetButton = Color(0xFF9CCBFB),
    )

// The same family inverted: a pale container with the dark blue carrying the text and the button.
private val LightUpdateColors =
    UpdateColors(
        container = Color(0xFFD3E8FD),
        title = Color(0xFF06263F),
        supporting = Color(0xFF2E4C68),
        button = Color(0xFF12304A),
        buttonText = Color.White,
        bar = Color(0xFF3F82B8),
        barAccent = Color(0xFF12304A),
        sheetButton = Color(0xFF12304A),
    )

@Composable
private fun updateColors(): UpdateColors =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) DarkUpdateColors else LightUpdateColors

private val PromptShape = RoundedCornerShape(16.dp)

/**
 * The surface of a prompt: its solid container, or glass tinted with the container colour when a
 * [backdrop] is passed, which callers do only while liquid glass is on. The backdrop source must be
 * a sibling of the prompt, never an ancestor of it.
 */
@Composable
private fun Modifier.promptSurface(
    backdrop: PlatformBackdrop?,
    container: Color,
): Modifier =
    if (backdrop != null && isLiquidGlassSupported()) {
        this
            .liquidGlass(backdrop, PromptShape, interactive = false)
            .clip(PromptShape)
            .background(container.copy(alpha = 0.45f))
    } else {
        this.clip(PromptShape).background(container)
    }

/** Download progress and its problems replace the supporting line, where the eye already is. */
@Composable
private fun supportingText(
    installState: UpdateInstallState,
    idle: String,
): String =
    when (installState) {
        is UpdateInstallState.Downloading ->
            stringResource(Res.string.update_downloading) +
                (
                    installState.progress?.let { "  ${(it * 100).toInt()}%" }
                        ?: installState.downloadedBytes
                            .takeIf { it > 0 }
                            ?.let { "  ${it / (1024L * 1024L)} MB" }
                        ?: ""
                )
        UpdateInstallState.NeedsPermission -> stringResource(Res.string.update_allow_installs)
        UpdateInstallState.Failed -> stringResource(Res.string.update_download_failed)
        UpdateInstallState.Idle -> idle
    }

/** Fades in once over 200ms when it first appears, then stays still. */
@Composable
private fun FadeIn(content: @Composable () -> Unit) {
    val state = remember { MutableTransitionState(false).apply { targetState = true } }
    AnimatedVisibility(visibleState = state, enter = fadeIn(tween(200))) { content() }
}

/** The pill is 36dp to look like the reference; the touch target around it is the full 48dp. */
@Composable
private fun UpdateCapsule(
    colors: UpdateColors,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                .clip(CircleShape)
                .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier =
                Modifier
                    .heightIn(min = 36.dp)
                    .clip(CircleShape)
                    .background(colors.button)
                    .padding(horizontal = 18.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.update),
                style = typo().labelMedium,
                color = colors.buttonText,
                maxLines = 1,
            )
        }
    }
}

/**
 * The five bars of the app icon, at its proportions: 7 units wide on an 11 unit pitch, heights
 * 21.6, 35, 43, 35 and 21.6 including the round caps. Decorative, so it says nothing to TalkBack.
 */
@Composable
private fun EqualizerBars(
    colors: UpdateColors,
    modifier: Modifier = Modifier,
) {
    val heights = floatArrayOf(21.6f, 35f, 43f, 35f, 21.6f)
    Canvas(modifier = modifier.size(width = 66.dp, height = 64.dp)) {
        val unit = size.height / 43f
        val barWidth = 7f * unit
        val pitch = (size.width - barWidth) / 4f
        heights.forEachIndexed { index, h ->
            val barHeight = h * unit
            drawRoundRect(
                color = if (index == 2) colors.barAccent else colors.bar,
                topLeft = Offset(index * pitch, (size.height - barHeight) / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f),
            )
        }
    }
}

/**
 * For a major or minor release. Sized by its content: headline, supporting line and Update on the
 * left, the icon's bars on the right, and close in the top corner clear of the bars.
 */
@Composable
fun UpdateBanner(
    headline: String,
    supporting: String,
    installState: UpdateInstallState,
    onUpdate: () -> Unit,
    onClose: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    backdrop: PlatformBackdrop? = null,
) {
    val colors = updateColors()
    FadeIn {
        Box(
            modifier =
                modifier
                    .fillMaxWidth()
                    .promptSurface(backdrop, colors.container)
                    .clickable(onClick = onOpen),
        ) {
            Row(
                modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 6.dp, end = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = headline,
                        style = typo().titleMedium,
                        color = colors.title,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = supportingText(installState, supporting),
                        style = typo().bodySmall,
                        color = colors.supporting,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    UpdateCapsule(
                        colors = colors,
                        enabled = installState !is UpdateInstallState.Downloading,
                        onClick = onUpdate,
                    )
                }
                Spacer(Modifier.width(12.dp))
                EqualizerBars(colors = colors)
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.TopEnd).size(48.dp),
            ) {
                Icon(
                    imageVector = SonoraIcons.Close,
                    contentDescription = stringResource(Res.string.update_close),
                    tint = colors.title,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/** For a patch release: text on the left, Update on the right, nothing else. */
@Composable
fun UpdateStrip(
    title: String,
    supporting: String,
    installState: UpdateInstallState,
    onUpdate: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    backdrop: PlatformBackdrop? = null,
) {
    val colors = updateColors()
    FadeIn {
        Row(
            modifier =
                modifier
                    .fillMaxWidth()
                    .promptSurface(backdrop, colors.container)
                    .clickable(onClick = onOpen)
                    .padding(start = 16.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(vertical = 6.dp)) {
                Text(
                    text = title,
                    style = typo().titleSmall,
                    color = colors.title,
                )
                Text(
                    text = supportingText(installState, supporting),
                    style = typo().bodySmall,
                    color = colors.supporting,
                )
            }
            Spacer(Modifier.width(12.dp))
            UpdateCapsule(
                colors = colors,
                enabled = installState !is UpdateInstallState.Downloading,
                onClick = onUpdate,
            )
        }
    }
}

/** The release notes, opened from the banner, the strip, or the Settings row. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateNotesSheet(
    version: String,
    notes: String,
    installState: UpdateInstallState,
    onUpdate: () -> Unit,
    onNotNow: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = updateColors()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 12.dp),
        ) {
            Text(
                text = stringResource(Res.string.update_sheet_title, version),
                style = typo().titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(12.dp))
            // Capped and scrolled so a long changelog never pushes the buttons off screen.
            Text(
                text = notes.ifBlank { stringResource(Res.string.update_sheet_no_notes) },
                style = typo().bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
            )
            if (installState != UpdateInstallState.Idle) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = supportingText(installState, ""),
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(20.dp))
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(CircleShape)
                        .background(colors.sheetButton)
                        .clickable(enabled = installState !is UpdateInstallState.Downloading, onClick = onUpdate),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.update),
                    style = typo().labelLarge,
                    color = colors.buttonText,
                )
            }
            Spacer(Modifier.height(4.dp))
            TextButton(
                onClick = onNotNow,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(
                    text = stringResource(Res.string.update_not_now),
                    style = typo().labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
