package com.composemediafeed.core.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

@Database(entities = [CreatorEntity::class, VideoEntity::class, CommentEntity::class], version = 1)
@ConstructedBy(CmfDatabaseConstructor::class)
abstract class CmfDatabase : RoomDatabase() {
    abstract fun videoDao(): VideoDao
    abstract fun creatorDao(): CreatorDao
    abstract fun commentDao(): CommentDao

    companion object {
        const val FILE_NAME = "composemediafeed.db"
    }
}

/** Room genera la implementación de cada plataforma. */
@Suppress("KotlinNoActualForExpect")
expect object CmfDatabaseConstructor : RoomDatabaseConstructor<CmfDatabase> {
    override fun initialize(): CmfDatabase
}

/** Usa la misma versión de SQLite en todas las plataformas. */
internal fun RoomDatabase.Builder<CmfDatabase>.buildWithBundledDriver(): CmfDatabase =
    setDriver(BundledSQLiteDriver()).build()
