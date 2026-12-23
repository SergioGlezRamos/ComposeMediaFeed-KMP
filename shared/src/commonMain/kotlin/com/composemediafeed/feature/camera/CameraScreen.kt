package com.composemediafeed.feature.camera

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.NoPhotography
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composemediafeed.core.designsystem.component.MessageState
import com.composemediafeed.resources.Res
import com.composemediafeed.resources.camera_allow
import com.composemediafeed.resources.camera_close
import com.composemediafeed.resources.camera_open_settings
import com.composemediafeed.resources.camera_permission_body
import com.composemediafeed.resources.camera_permission_denied
import com.composemediafeed.resources.camera_permission_title
import com.composemediafeed.resources.camera_record
import com.composemediafeed.resources.camera_stop
import com.composemediafeed.resources.camera_switch
import com.composemediafeed.resources.camera_unavailable_body
import com.composemediafeed.resources.camera_unavailable_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CameraScreen(
    onClose: () -> Unit,
    onPublished: () -> Unit,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReviewViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnPublished by rememberUpdatedState(onPublished)
    val currentOnSignIn by rememberUpdatedState(onSignIn)
    LaunchedEffect(state.outcome) {
        val outcome = state.outcome ?: return@LaunchedEffect
        viewModel.onOutcomeHandled()
        when (outcome) {
            ReviewUiState.Outcome.PUBLISHED -> currentOnPublished()
            ReviewUiState.Outcome.NEEDS_SIGN_IN -> currentOnSignIn()
        }
    }

    Box(modifier.fillMaxSize().background(Color.Black)) {
        if (state.clip != null) {
            ReviewContent(state, viewModel::setCaption, viewModel::publish, viewModel::discard)
        } else {
            WithCameraPermission(onClose) {
                RecorderContent(viewModel::newClip, viewModel::pathOf, viewModel::onRecorded, onClose)
            }
        }
    }
}

@Composable
private fun WithCameraPermission(onClose: () -> Unit, content: @Composable () -> Unit) {
    val permission = rememberCameraPermission()
    if (permission.isGranted) {
        content()
        return
    }
    val denied = permission.isDenied
    MessageState(
        icon = Icons.Outlined.PhotoCamera,
        title = stringResource(Res.string.camera_permission_title),
        body = stringResource(if (denied) Res.string.camera_permission_denied else Res.string.camera_permission_body),
        actionLabel = stringResource(if (denied) Res.string.camera_open_settings else Res.string.camera_allow),
        onAction = { if (denied) permission.openSettings() else permission.request() },
    )
    CloseButton(onClose)
}

@Composable
private fun RecorderContent(
    newClip: () -> String,
    pathOf: (String) -> String,
    onRecorded: (clip: String, usable: Boolean) -> Unit,
    onClose: () -> Unit,
) {
    val recorder = rememberClipRecorder()
    var useFront by rememberSaveable { mutableStateOf(false) }
    val recordedMillis = recorder.recordedMillis
    val isRecording = recordedMillis != null

    LaunchedEffect(recorder, useFront) { recorder.bind(useFront) }

    if (recorder.isUnavailable) {
        MessageState(
            icon = Icons.Outlined.NoPhotography,
            title = stringResource(Res.string.camera_unavailable_title),
            body = stringResource(Res.string.camera_unavailable_body),
        )
        CloseButton(onClose)
        return
    }

    Box(Modifier.fillMaxSize()) {
        CameraPreview(recorder, Modifier.fillMaxSize())

        if (isRecording) {
            Text(
                formatDuration(recordedMillis),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 12.dp)
                    .background(RecordingRed, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        } else {
            CloseButton(onClose)
            if (recorder.canSwitchCamera) {
                IconButton(
                    onClick = { useFront = !useFront },
                    modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(8.dp),
                ) {
                    Icon(Icons.Outlined.Cameraswitch, stringResource(Res.string.camera_switch), tint = Color.White)
                }
            }
        }

        RecordButton(
            isRecording = isRecording,
            onClick = {
                if (isRecording) {
                    recorder.stop()
                } else {
                    val clip = newClip()
                    recorder.start(pathOf(clip)) { usable -> onRecorded(clip, usable) }
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 32.dp),
        )
    }
}

@Composable
private fun RecordButton(isRecording: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val description = stringResource(if (isRecording) Res.string.camera_stop else Res.string.camera_record)
    val innerSize by animateDpAsState(if (isRecording) 32.dp else 64.dp, label = "tamaño del botón")
    val corner by animateDpAsState(if (isRecording) 8.dp else 32.dp, label = "esquina del botón")
    Box(
        modifier
            .size(84.dp)
            .border(4.dp, Color.White, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(innerSize).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(corner)))
    }
}

@Composable
private fun CloseButton(onClose: () -> Unit) {
    IconButton(onClick = onClose, Modifier.statusBarsPadding().padding(8.dp)) {
        Icon(Icons.Outlined.Close, stringResource(Res.string.camera_close), tint = Color.White)
    }
}

private val RecordingRed = Color(0xFFC62828)
