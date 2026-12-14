package com.composemediafeed.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.room3.Room
import com.composemediafeed.core.database.CmfDatabase
import com.composemediafeed.core.database.buildWithBundledDriver
import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path.Companion.toPath
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

internal actual val platformDataModule: Module = module {
    single<CmfDatabase> {
        Room.databaseBuilder<CmfDatabase>(name = "${appDirectory()}/${CmfDatabase.FILE_NAME}").buildWithBundledDriver()
    }
    single<DataStore<Preferences>> {
        PreferenceDataStoreFactory.createWithPath { "${appDirectory()}/$PREFERENCES_FILE".toPath() }
    }
    single<ClipStorage> { IosClipStorage(directory = "${appDirectory()}/clips") }
}

/** Carpeta privada de la app, que iOS no crea por su cuenta. */
@OptIn(ExperimentalForeignApi::class)
private fun appDirectory(): String {
    val url = NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    return requireNotNull(url?.path) { "No hay carpeta de datos de la app" }
}
