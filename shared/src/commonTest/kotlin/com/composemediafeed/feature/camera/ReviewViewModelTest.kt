package com.composemediafeed.feature.camera

import com.composemediafeed.core.data.ClipStorage
import com.composemediafeed.core.model.Session
import com.composemediafeed.core.testing.FakeSessionRepository
import com.composemediafeed.core.testing.FakeVideoRepository
import com.composemediafeed.core.testing.ViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReviewViewModelTest : ViewModelTest() {
    private val clip = "clip.mp4"
    private val storage = FakeClipStorage()
    private val videos = FakeVideoRepository()
    private val sessions = FakeSessionRepository(Session("Ana", "@ana"))
    private val viewModel by lazy { ReviewViewModel(storage, videos, sessions).apply { onRecorded(clip, usable = true) } }

    @Test
    fun `publica el clip con su poster`() {
        viewModel.setCaption("Hola")
        viewModel.publish()
        val published = videos.videos.value.single()
        assertEquals(listOf("clip.mp4", "poster", "Hola"), listOf(published.mediaUri, published.posterUri, published.caption))
        assertEquals(ReviewUiState.Outcome.PUBLISHED, viewModel.state.value.outcome)
        assertTrue(storage.deleted.isEmpty())
    }

    @Test
    fun `sin sesion conserva el clip y pide iniciarla`() {
        sessions.session.value = null
        viewModel.setCaption("Hola")
        viewModel.publish()
        assertTrue(videos.videos.value.isEmpty())
        val state = viewModel.state.value
        assertEquals(Triple(clip, "Hola", ReviewUiState.Outcome.NEEDS_SIGN_IN), Triple(state.clip, state.caption, state.outcome))
    }

    @Test
    fun `descartar borra el archivo`() {
        viewModel.discard()
        assertEquals(listOf(clip), storage.deleted)
        assertNull(viewModel.state.value.clip)
    }

    @Test
    fun `formatea la duracion`() = assertEquals(listOf("0:00", "0:09", "1:00"), listOf(0L, 9_900L, 60_000L).map(::formatDuration))

    @Test
    fun `borra los clips que no se pueden usar`() {
        viewModel.discard()
        viewModel.onRecorded("roto.mp4", usable = false)
        assertEquals(listOf(clip, "roto.mp4"), storage.deleted)
        assertNull(viewModel.state.value.clip)
    }

    private class FakeClipStorage : ClipStorage {
        val deleted = mutableListOf<String>()
        override fun newClip() = "clip.mp4"
        override fun pathOf(file: String) = file
        override fun uriOf(file: String) = "uri:$file"
        override suspend fun createPoster(clip: String) = "poster"
        override fun delete(clip: String) { deleted += clip }
    }
}
