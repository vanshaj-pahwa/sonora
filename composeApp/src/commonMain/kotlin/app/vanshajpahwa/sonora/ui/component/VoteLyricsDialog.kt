package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.ThumbDown
import app.vanshajpahwa.sonora.ui.icon.ThumbUp
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.VoteData
import app.vanshajpahwa.sonora.viewModel.VoteState
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.downvote
import app.vanshajpahwa.sonora.resources.rate_lyrics
import app.vanshajpahwa.sonora.resources.rate_translated_lyrics
import app.vanshajpahwa.sonora.resources.upvote
import app.vanshajpahwa.sonora.resources.vote_for_lyrics

@Composable
fun VoteLyricsDialog(
    canVoteLyrics: Boolean,
    canVoteTranslatedLyrics: Boolean,
    lyricsVoteState: VoteData?,
    translatedLyricsVoteState: VoteData?,
    onVoteLyrics: (upvote: Boolean) -> Unit,
    onVoteTranslatedLyrics: (upvote: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    SonoraSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.vote_for_lyrics),
        quietButton = SheetButton(stringResource(Res.string.cancel)) {},
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = SheetPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (canVoteLyrics && lyricsVoteState != null) {
                VoteRow(
                    label = stringResource(Res.string.rate_lyrics),
                    voteState = lyricsVoteState,
                    onUpvote = { onVoteLyrics(true) },
                    onDownvote = { onVoteLyrics(false) },
                )
            }

            if (canVoteTranslatedLyrics && translatedLyricsVoteState != null) {
                VoteRow(
                    label = stringResource(Res.string.rate_translated_lyrics),
                    voteState = translatedLyricsVoteState,
                    onUpvote = { onVoteTranslatedLyrics(true) },
                    onDownvote = { onVoteTranslatedLyrics(false) },
                )
            }
        }
    }
}

@Composable
private fun VoteRow(
    label: String,
    voteState: VoteData,
    onUpvote: () -> Unit,
    onDownvote: () -> Unit,
) {
    val colors = rememberSurfaceDarkColors()
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = label,
                style = typo().labelMedium,
                color = colors.content,
            )
            Text(
                text = "ID: ${voteState.id}",
                style = typo().bodyMedium,
                color = colors.subtitle,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Vote: ${voteState.vote}",
                style = typo().bodyMedium,
                color = colors.subtitle,
            )
            when (voteState.state) {
                is VoteState.Loading -> {
                    SonoraSpinner(
                        size = 24.dp,
                        strokeWidth = 2.dp,
                    )
                }

                is VoteState.Success -> {
                    Icon(
                        imageVector = if (voteState.state.upvote) SonoraIcons.ThumbUp else SonoraIcons.ThumbDown,
                        contentDescription = null,
                        tint = SonoraColors.VoteUp,
                        modifier = Modifier.size(24.dp),
                    )
                }

                is VoteState.Error -> {
                    Text(
                        text = voteState.state.message,
                        style = typo().bodyMedium,
                        color = dangerColor(),
                    )
                }

                is VoteState.Idle -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        PlainIconButton(
                            onClick = onUpvote,
                            contentDescription = stringResource(Res.string.upvote),
                        ) {
                            Icon(
                                imageVector = SonoraIcons.ThumbUp,
                                contentDescription = null,
                                tint = colors.content,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        PlainIconButton(
                            onClick = onDownvote,
                            contentDescription = stringResource(Res.string.downvote),
                        ) {
                            Icon(
                                imageVector = SonoraIcons.ThumbDown,
                                contentDescription = null,
                                tint = colors.content,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
