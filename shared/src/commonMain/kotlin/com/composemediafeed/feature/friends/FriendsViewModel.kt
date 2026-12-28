package com.composemediafeed.feature.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.composemediafeed.core.data.CreatorRepository
import com.composemediafeed.core.model.Creator
import com.composemediafeed.core.model.withoutDiacritics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** [creators] es `null` mientras se cargan. */
data class FriendsUiState(val query: String = "", val creators: List<Creator>? = null)

class FriendsViewModel(private val repository: CreatorRepository) : ViewModel() {
    private val query = MutableStateFlow("")

    val state: StateFlow<FriendsUiState> = combine(query, repository.others()) { text, creators ->
        FriendsUiState(text, creators.filter { it.matches(text) })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FriendsUiState())

    fun setQuery(value: String) {
        query.value = value
    }

    fun setFollowed(creator: Creator, followed: Boolean) {
        viewModelScope.launch { repository.setFollowed(creator.id, followed) }
    }
}

private fun String.normalized() = trim().withoutDiacritics().lowercase()

/** Busca en el nombre y el usuario sin distinguir mayúsculas ni tildes. */
internal fun Creator.matches(query: String): Boolean {
    val text = query.normalized()
    return text in displayName.normalized() || text in handle.normalized()
}
