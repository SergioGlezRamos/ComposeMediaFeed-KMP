package com.composemediafeed

import android.app.Application
import com.composemediafeed.app.initKoin
import org.koin.android.ext.koin.androidContext

class ComposeMediaFeedApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin { androidContext(this@ComposeMediaFeedApp) }
    }
}
