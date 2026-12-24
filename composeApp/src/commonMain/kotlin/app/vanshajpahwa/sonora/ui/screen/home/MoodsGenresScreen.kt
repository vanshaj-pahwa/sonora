package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.extension.getScreenSizeInfo
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.moods_and_genres
import app.vanshajpahwa.sonora.ui.component.CenterLoadingBox
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.GlassPinnedBar
import app.vanshajpahwa.sonora.ui.component.MoodCategoryCard
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import app.vanshajpahwa.sonora.ui.icon.ArrowBackIosNew
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.home.MoodDestination
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.SearchViewModel
import app.vanshajpahwa.sonora.ui.screen.other.moodPageSections
import app.vanshajpahwa.domain.extension.now
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import dev.chrisbanes.haze.rememberHazeState
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/** Every mood and genre YouTube Music lists, opened from Explore on the search screen. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalHazeMaterialsApi::class)
@Composable
fun MoodsGenresScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    searchViewModel: SearchViewModel = koinInject(),
) {
    val hazeState = rememberHazeState()
    val glassTheme = rememberGlassTheme()
    val pageBackdrop = rememberBackdrop(MaterialTheme.colorScheme.background)
    val gridState = rememberLazyGridState()
    val mood by searchViewModel.moodAndGenres.collectAsStateWithLifecycle()
    val sections = remember(mood) { moodPageSections(mood, now().time.hour) }
    val moodArtwork by searchViewModel.moodArtwork.collectAsStateWithLifecycle()
    // Two columns on a phone held upright. Anything wider takes four, so a tile is not mostly empty.
    val screenInfo = getScreenSizeInfo()
    val columns = if (getPlatform() == Platform.Android && screenInfo.wDP < screenInfo.hDP) 2 else 4

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        GlassPageBody(glassTheme, pageBackdrop, Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            val data = mood
            if (data == null) {
                CenterLoadingBox(Modifier.fillMaxSize())
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    state = gridState,
                    modifier =
                        Modifier
                            .fillMaxHeight()
                            .widthIn(max = 1100.dp)
                            .hazeSource(hazeState)
                            .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = innerPadding.calculateTopPadding() + 64.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    sections.forEachIndexed { index, section ->
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            // Section titles come from YouTube already localised.
                            Text(
                                text = section.title,
                                style = typo().titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                        itemsIndexed(section.items, key = { _, it -> "${section.title}/${it.params}" }) { itemIndex, item ->
                            // Only tiles that scroll into view cost a browse for their cover.
                            LaunchedEffect(item.params) { searchViewModel.loadMoodArtwork(item.params) }
                            MoodCategoryCard(
                                title = item.title,
                                artworkUrl = moodArtwork[item.params],
                                colorIndex = index * 5 + itemIndex,
                            ) {
                                navController.navigate(MoodDestination(item.params))
                            }
                        }
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) { EndOfPage() }
                }
            }
        }

        GlassPinnedBar(
            backdrop = pageBackdrop.takeIf { glassTheme },
            visible = { gridState.canScrollBackward },
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(innerPadding.calculateTopPadding() + 64.dp),
        )
        TopAppBar(
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .then(
                        if (glassTheme) {
                            Modifier
                        } else {
                            Modifier.hazeEffect(state = hazeState, style = HazeMaterials.ultraThin()) { blurEnabled = true }
                        },
                    ),
            title = {
                Text(
                    text = stringResource(Res.string.moods_and_genres),
                    style = typo().titleMedium,
                )
            },
            navigationIcon = {
                Box(Modifier.padding(horizontal = 5.dp)) {
                    RippleIconButton(
                        SonoraIcons.ArrowBackIosNew,
                        Modifier.size(32.dp),
                        true,
                        tint = MaterialTheme.colorScheme.onSurface,
                    ) {
                        navController.navigateUp()
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )
    }
}
