package com.composemediafeed.core.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import com.composemediafeed.core.model.Video

/** Reproductores reutilizables de un pager: el visible y sus vecinos ya preparados. */
internal class PagerPlayers(createPlayer: () -> VideoPlayer) {
    private val players = List(SlotPool.SLOTS) { createPlayer() }
    private val loadedIds = mutableStateMapOf<Int, String>()

    /** Reproductor de [page], o `null` mientras su ranura siga ocupada por otro vídeo. */
    fun playerFor(page: Int, video: Video): VideoPlayer? {
        val slot = SlotPool.slotOf(page)
        return players[slot].takeIf { loadedIds[slot] == video.id }
    }

    fun load(videos: List<Video>, current: Int) {
        for (page in SlotPool.pagesToLoad(current, videos.size)) {
            val slot = SlotPool.slotOf(page)
            val video = videos[page]
            if (loadedIds[slot] == video.id) continue
            players[slot].pause()
            players[slot].load(video.mediaUri)
            loadedIds[slot] = video.id
        }
    }

    /** Reproduce solo [page], o ninguna si es `null`. Las demás vuelven al principio. */
    fun playOnly(page: Int?, current: Int) {
        players.forEachIndexed { slot, player ->
            if (page != null && slot == SlotPool.slotOf(page)) player.play() else player.pause()
            if (slot != SlotPool.slotOf(current)) player.seekToStart()
        }
    }

    fun setMuted(muted: Boolean) = players.forEach { it.setMuted(muted) }

    fun release() = players.forEach { it.release() }
}

@Composable
internal fun rememberPagerPlayers(): PagerPlayers {
    val createPlayer = rememberVideoPlayerFactory()
    val players = remember { PagerPlayers(createPlayer) }
    DisposableEffect(players) { onDispose { players.release() } }
    return players
}
