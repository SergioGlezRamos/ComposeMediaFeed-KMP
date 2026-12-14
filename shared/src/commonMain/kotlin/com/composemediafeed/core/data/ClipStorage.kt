package com.composemediafeed.core.data

/** Archivos de los vídeos grabados, en el almacenamiento privado de la app. Se identifican por su nombre. */
interface ClipStorage {
    fun newClip(): String
    fun pathOf(file: String): String
    fun uriOf(file: String): String

    /** Guarda el primer fotograma como póster. Devuelve `null` si no se puede leer el vídeo. */
    suspend fun createPoster(clip: String): String?
    fun delete(clip: String)
}
