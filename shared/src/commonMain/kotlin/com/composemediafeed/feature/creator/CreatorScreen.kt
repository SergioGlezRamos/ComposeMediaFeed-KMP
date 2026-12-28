package com.composemediafeed.feature.creator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composemediafeed.core.designsystem.component.CmfTopBar
import com.composemediafeed.core.designsystem.component.LoadingState
import com.composemediafeed.core.designsystem.component.MessageState
import com.composemediafeed.core.designsystem.component.PrimaryButton
import com.composemediafeed.core.designsystem.component.SecondaryButton
import com.composemediafeed.core.model.Video
import com.composemediafeed.core.player.ProfileHeader
import com.composemediafeed.core.player.videoItems
import com.composemediafeed.resources.Res
import com.composemediafeed.resources.creator_follow
import com.composemediafeed.resources.creator_not_found_body
import com.composemediafeed.resources.creator_not_found_title
import com.composemediafeed.resources.creator_unfollow
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun CreatorScreen(
    creatorId: String,
    onBack: () -> Unit,
    onOpenVideo: (Video) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CreatorViewModel = koinViewModel { parametersOf(creatorId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CreatorContent(state, onBack, onOpenVideo, viewModel::setFollowed, modifier)
}

@Composable
internal fun CreatorContent(
    state: CreatorUiState,
    onBack: () -> Unit,
    onOpenVideo: (Video) -> Unit,
    onFollow: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        CmfTopBar(title = (state as? CreatorUiState.Ready)?.creator?.displayName.orEmpty(), onBack = onBack)
        when (state) {
            CreatorUiState.Loading -> LoadingState()
            CreatorUiState.NotFound -> MessageState(
                icon = Icons.Outlined.PersonOff,
                title = stringResource(Res.string.creator_not_found_title),
                body = stringResource(Res.string.creator_not_found_body),
            )
            is CreatorUiState.Ready -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 112.dp),
                contentPadding = WindowInsets.navigationBars.asPaddingValues(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    ProfileHeader(state.creator, state.totalLikes) {
                        if (state.creator.isFollowed) {
                            SecondaryButton(stringResource(Res.string.creator_unfollow), { onFollow(false) })
                        } else {
                            PrimaryButton(stringResource(Res.string.creator_follow), { onFollow(true) })
                        }
                    }
                }
                videoItems(state.videos, onOpenVideo)
            }
        }
    }
}
