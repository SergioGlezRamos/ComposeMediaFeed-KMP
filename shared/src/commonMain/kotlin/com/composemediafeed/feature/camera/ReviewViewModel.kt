package com.composemediafeed.feature.camera

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.composemediafeed.core.data.ClipStorage
import com.composemediafeed.core.data.SessionRepository
import com.composemediafeed.core.data.VideoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal const val MAX_CAPTION_LENGTH = 150

data class ReviewUiState(
    val clip: String? = null,
    val clipUri: String? = null,
    val caption: String = "",
    val isPublishing: Boolean = false,
    val outcome: Outcome? = null,
) {
    enum class Outcome { PUBLISHED, NEEDS_SIGN_IN }
}

/** Guarda el clip recién grabado hasta que se publica o se descarta. */
class ReviewViewModel(
    private val storage: ClipStorage,
    private val videos: VideoRepository,
    private val sessions: SessionRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(ReviewUiState())
    val state: StateFlow<ReviewUiState> = _state.asStateFlow()

    fun newClip(): String = storage.newClip()

    fun pathOf(clip: String): String = storage.pathOf(clip)

    fun onRecorded(clip: String, usable: Boolean) {
        if (!usable) {
            storage.delete(clip)
            return
        }
        _state.value = ReviewUiState(clip = clip, clipUri = storage.uriOf(clip))
    }

    fun setCaption(value: String) = _state.update { it.copy(caption = value.take(MAX_CAPTION_LENGTH)) }

    fun discard() {
        val clip = _state.value.clip ?: return
        if (_state.value.isPublishing) return
        _state.value = ReviewUiState()
        storage.delete(clip)
    }

    fun publish() {
        val current = _state.value
        val clip = current.clip ?: return
        if (current.isPublishing) return
        _state.update { it.copy(isPublishing = true) }
        viewModelScope.launch {
            if (sessions.session.first() == null) {
                _state.update { it.copy(isPublishing = false, outcome = ReviewUiState.Outcome.NEEDS_SIGN_IN) }
                return@launch
            }
            videos.publish(clip, storage.createPoster(clip), current.caption)
            _state.value = ReviewUiState(outcome = ReviewUiState.Outcome.PUBLISHED)
        }
    }

    fun onOutcomeHandled() = _state.update { it.copy(outcome = null) }

    override fun onCleared() {
        // Un clip que sigue aquí no se ha publicado: nadie más lo va a usar.
        _state.value.clip?.let(storage::delete)
    }
}
