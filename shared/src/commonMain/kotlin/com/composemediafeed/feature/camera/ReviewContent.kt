package com.composemediafeed.feature.camera

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.composemediafeed.core.designsystem.component.PrimaryButton
import com.composemediafeed.core.designsystem.component.SecondaryButton
import com.composemediafeed.core.player.LoopingVideo
import com.composemediafeed.resources.Res
import com.composemediafeed.resources.camera_caption
import com.composemediafeed.resources.camera_discard
import com.composemediafeed.resources.camera_publish
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReviewContent(
    state: ReviewUiState,
    onCaption: (String) -> Unit,
    onPublish: () -> Unit,
    onDiscard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None), onBackCompleted = onDiscard)
    Box(modifier.fillMaxSize()) {
        state.clipUri?.let { LoopingVideo(it) }
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .navigationBarsPadding()
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = state.caption,
                onValueChange = onCaption,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(Res.string.camera_caption)) },
                maxLines = 3,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SecondaryButton(stringResource(Res.string.camera_discard), onDiscard, Modifier.weight(1f))
                PrimaryButton(
                    stringResource(Res.string.camera_publish),
                    onPublish,
                    Modifier.weight(1f),
                    loading = state.isPublishing,
                )
            }
        }
    }
}
