package com.composemediafeed.core.data

import com.composemediafeed.resources.Res

private const val DEMO_PREFIX = "demo/"

/** Nombre con el que se guarda un archivo de demostración, incluido en los recursos de la app. */
internal fun demoFile(path: String) = DEMO_PREFIX + path

/** Traduce los nombres guardados en la base de datos a direcciones que entiende el reproductor. */
internal class MediaLocator(private val clips: ClipStorage) {
    fun uriOf(file: String): String =
        if (file.startsWith(DEMO_PREFIX)) Res.getUri("files/${file.removePrefix(DEMO_PREFIX)}") else clips.uriOf(file)
}
