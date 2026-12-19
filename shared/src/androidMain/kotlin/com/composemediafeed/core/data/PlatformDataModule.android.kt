package com.composemediafeed.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.room3.Room
import com.composemediafeed.core.database.CmfDatabase
import com.composemediafeed.core.database.buildWithBundledDriver
import org.koin.core.module.Module
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

internal actual val platformDataModule: Module = module {
    single<CmfDatabase> {
        Room.databaseBuilder<CmfDatabase>(get<Context>(), CmfDatabase.FILE_NAME).buildWithBundledDriver()
    }
    single<DataStore<Preferences>> {
        val directory = get<Context>().filesDir
        PreferenceDataStoreFactory.create { directory.resolve("datastore/$PREFERENCES_FILE") }
    }
    singleOf(::AndroidClipStorage) { bind<ClipStorage>() }
}
