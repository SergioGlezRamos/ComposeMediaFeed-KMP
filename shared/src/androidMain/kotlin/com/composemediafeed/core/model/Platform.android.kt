package com.composemediafeed.core.model

import java.text.Normalizer

private val Diacritics = Regex("\\p{Mn}+")

internal actual fun String.withoutDiacritics(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD).replace(Diacritics, "")
