package com.composemediafeed.feature.comments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.composemediafeed.core.data.CommentRepository
import com.composemediafeed.core.model.Comment
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal const val MAX_COMMENT_LENGTH = 150

class CommentsViewModel(
    private val videoId: String,
    private val repository: CommentRepository,
) : ViewModel() {
    /** `null` mientras se cargan. */
    val comments: StateFlow<List<Comment>?> =
        repository.comments(videoId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun send(text: String) {
        val comment = text.trim().take(MAX_COMMENT_LENGTH)
        if (comment.isEmpty()) return
        viewModelScope.launch { repository.add(videoId, comment) }
    }

    fun setLiked(comment: Comment, liked: Boolean) {
        viewModelScope.launch { repository.setLiked(comment.id, liked) }
    }

    fun delete(comment: Comment) {
        if (!comment.isMine) return
        viewModelScope.launch { repository.deleteOwn(comment) }
    }
}
