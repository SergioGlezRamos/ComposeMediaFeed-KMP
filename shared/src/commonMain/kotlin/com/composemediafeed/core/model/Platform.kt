package com.composemediafeed.core.model

import kotlin.time.Clock

internal fun currentTimeMillis(): Long = Clock.System.now().toEpochMilliseconds()

internal expect fun String.withoutDiacritics(): String
