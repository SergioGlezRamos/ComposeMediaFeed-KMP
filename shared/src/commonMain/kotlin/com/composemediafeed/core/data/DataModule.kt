package com.composemediafeed.core.data

import com.composemediafeed.core.data.seed.Seeder
import com.composemediafeed.core.database.CmfDatabase
import org.koin.core.module.Module
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

internal const val PREFERENCES_FILE = "composemediafeed.preferences_pb"

/** Lo que cada plataforma crea a su manera: base de datos, preferencias y archivos. */
internal expect val platformDataModule: Module

internal val dataModule = module {
    single { get<CmfDatabase>().videoDao() }
    single { get<CmfDatabase>().creatorDao() }
    single { get<CmfDatabase>().commentDao() }
    singleOf(::Seeder)
    singleOf(::MediaLocator)
    singleOf(::LocalVideoRepository) { bind<VideoRepository>() }
    singleOf(::LocalCreatorRepository) { bind<CreatorRepository>() }
    singleOf(::LocalCommentRepository) { bind<CommentRepository>() }
    singleOf(::DemoNotificationRepository) { bind<NotificationRepository>() }
    singleOf(::LocalSessionRepository) { bind<SessionRepository>() }
    singleOf(::LocalSettingsRepository) { bind<SettingsRepository>() }
}
