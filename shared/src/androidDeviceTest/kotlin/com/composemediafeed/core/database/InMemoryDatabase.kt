package com.composemediafeed.core.database

import androidx.room3.Room
import androidx.test.platform.app.InstrumentationRegistry

internal fun inMemoryDatabase(): CmfDatabase =
    Room.inMemoryDatabaseBuilder<CmfDatabase>(InstrumentationRegistry.getInstrumentation().targetContext)
        .buildWithBundledDriver()
