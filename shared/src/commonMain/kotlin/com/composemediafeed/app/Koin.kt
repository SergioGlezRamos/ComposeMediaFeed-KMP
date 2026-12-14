package com.composemediafeed.app

import com.composemediafeed.core.data.dataModule
import com.composemediafeed.core.data.platformDataModule
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin

/** Arranca la inyección de dependencias. Cada plataforma añade lo suyo en [configure]. */
fun initKoin(configure: KoinApplication.() -> Unit = {}) {
    startKoin {
        configure()
        modules(platformDataModule, dataModule)
    }
}
