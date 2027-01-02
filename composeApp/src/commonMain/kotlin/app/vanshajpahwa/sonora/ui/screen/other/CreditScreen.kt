package app.vanshajpahwa.sonora.ui.screen.other

import app.vanshajpahwa.sonora.ui.component.underSideBar
import androidx.compose.foundation.Image
import androidx.compose.foundation.MarqueeAnimationMode
import app.vanshajpahwa.sonora.ui.component.pinnedBarBackground
import app.vanshajpahwa.sonora.ui.component.titleMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import app.vanshajpahwa.sonora.expect.openUrl
import app.vanshajpahwa.sonora.ui.component.ArtworkGlow
import app.vanshajpahwa.sonora.ui.component.ArtworkGlowBackground
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import app.vanshajpahwa.sonora.ui.icon.ArrowBackIosNew
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.utils.VersionManager
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.rememberHazeState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.resources.*
import app.vanshajpahwa.sonora.ui.component.SonoraTopBar
import app.vanshajpahwa.sonora.ui.component.TextLink
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import androidx.compose.ui.semantics.Role

@OptIn(ExperimentalMaterial3Api::class, ExperimentalHazeMaterialsApi::class)
@Composable
fun CreditScreen(
    paddingValues: PaddingValues,
    navController: NavController,
) {
    val hazeState = rememberHazeState()
    val glassTheme = rememberGlassTheme()
    if (glassTheme) {
        ArtworkGlowBackground(ArtworkGlow.color, Modifier.fillMaxSize().underSideBar())
    }
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(top = 64.dp)
                .verticalScroll(rememberScrollState())
                .hazeSource(state = hazeState),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(30.dp))

        // App icon
        Image(
            painter = painterResource(Res.drawable.app_icon),
            contentDescription = null,
            modifier =
                Modifier
                    .size(150.dp)
                    .clip(CircleShape),
        )

        Spacer(modifier = Modifier.height(30.dp))

        // App name
        Text(
            text = stringResource(Res.string.app_name),
            style = typo().titleLarge,
        )

        // Version
        Text(
            text = stringResource(Res.string.version_format, VersionManager.getVersionName()),
            style = typo().bodyMedium,
        )

        // Developer - clickable, opens dev blog
        Text(
            text = stringResource(Res.string.author_name),
            style = typo().bodyMedium,
            textDecoration = TextDecoration.Underline,
            modifier =
                Modifier.clickable {
                    openUrl("https://github.com/vanshaj-pahwa")
                },
        )

        Spacer(modifier = Modifier.height(20.dp))

        // App description
        Text(
            text = stringResource(Res.string.credit_app),
            style = typo().bodyMedium,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            textAlign = TextAlign.Start,
        )

        Spacer(modifier = Modifier.height(10.dp))

        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
            // Two lines under one target, which a TextLink cannot hold. The padding is the one a
            // TextLink has, so this lines up with the links below it.
            Column(
                modifier =
                    Modifier
                        .align(Alignment.Start)
                        .padding(horizontal = 16.dp)
                        .clip(SonoraShapes.Capsule)
                        .clickable(role = Role.Button) { openUrl("https://github.com/vanshaj-pahwa") }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = stringResource(Res.string.developer_blog),
                    style = typo().labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(Res.string.developer_blog_tagline),
                    style = typo().bodySmall,
                )
            }

            TextLink(
                text = stringResource(Res.string.github),
                onClick = {
                    openUrl("https://github.com/vanshaj-pahwa")
                },
                modifier =
                    Modifier
                        .align(Alignment.Start)
                        .padding(horizontal = 16.dp)
                        .defaultMinSize(minHeight = 1.dp, minWidth = 1.dp),
            )

            TextLink(
                text = stringResource(Res.string.issue_tracker),
                onClick = {
                    openUrl("https://github.com/vanshaj-pahwa")
                },
                modifier =
                    Modifier
                        .align(Alignment.Start)
                        .padding(horizontal = 16.dp)
                        .defaultMinSize(minHeight = 1.dp, minWidth = 1.dp),
            )

            TextLink(
                text = stringResource(Res.string.buy_me_a_coffee),
                onClick = {
                    openUrl("https://github.com/sponsors/vanshaj-pahwa")
                },
                modifier =
                    Modifier
                        .align(Alignment.Start)
                        .padding(horizontal = 16.dp)
                        .defaultMinSize(minHeight = 1.dp, minWidth = 1.dp),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Copyright text
        Text(
            text = stringResource(Res.string.copyright),
            style = typo().bodySmall,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp),
            textAlign = TextAlign.Start,
        )

        // Bottom spacing
        Spacer(modifier = Modifier.height(200.dp))
    }
    SonoraTopBar(
        // The page scrolls below the bar, never under it, and the bar's blur would paint an opaque
        // band over the glow.
        modifier =
            if (glassTheme) {
                Modifier
            } else {
                Modifier
                    .pinnedBarBackground(null, hazeState)
            },
        title = {
            Text(
                text = stringResource(Res.string.app_name),
                style = typo().titleMedium,
                maxLines = 1,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(
                            align = Alignment.CenterVertically,
                        ).titleMarquee(
                            iterations = Int.MAX_VALUE,
                            animationMode = MarqueeAnimationMode.Immediately,
                        ).focusable(),
            )
        },
        navigation = {
            Box(Modifier.padding(horizontal = 5.dp)) {
                RippleIconButton(
                    SonoraIcons.ArrowBackIosNew,
                    Modifier
                        .size(32.dp),
                    true,
                    tint = MaterialTheme.colorScheme.onSurface,
                ) {
                    navController.navigateUp()
                }
            }
        },
    )
}