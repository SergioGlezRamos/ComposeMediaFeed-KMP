package com.composemediafeed.app

import com.composemediafeed.core.data.dataModule
import com.composemediafeed.core.data.platformDataModule
import com.composemediafeed.feature.auth.SignInViewModel
import com.composemediafeed.feature.camera.ReviewViewModel
import com.composemediafeed.feature.comments.CommentsViewModel
import com.composemediafeed.feature.creator.CreatorViewModel
import com.composemediafeed.feature.creator.VideoListViewModel
import com.composemediafeed.feature.feed.FeedViewModel
import com.composemediafeed.feature.friends.FriendsViewModel
import com.composemediafeed.feature.inbox.InboxViewModel
import com.composemediafeed.feature.profile.ProfileViewModel
import com.composemediafeed.feature.settings.SettingsViewModel
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

private val viewModelModule = module {
    viewModelOf(::MainViewModel)
    viewModelOf(::FeedViewModel)
    viewModelOf(::FriendsViewModel)
    viewModelOf(::InboxViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::SignInViewModel)
    viewModelOf(::ReviewViewModel)
    viewModel { params -> CommentsViewModel(params.get(), get()) }
    viewModel { params -> CreatorViewModel(params.get(), get(), get()) }
    viewModel { params -> VideoListViewModel(params.get(), get(), get()) }
}

/** Arranca la inyección de dependencias. Cada plataforma añade lo suyo en [configure]. */
fun initKoin(configure: KoinApplication.() -> Unit = {}) {
    startKoin {
        configure()
        modules(platformDataModule, dataModule, viewModelModule)
    }
}
