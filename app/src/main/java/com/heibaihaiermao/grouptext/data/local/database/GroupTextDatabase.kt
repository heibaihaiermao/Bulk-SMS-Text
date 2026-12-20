package com.heibaihaiermao.grouptext.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [DatabaseMetadataEntity::class],
    version = 1,
    exportSchema = true
)
abstract class GroupTextDatabase : RoomDatabase() {
    abstract fun metadataDao(): DatabaseMetadataDao
}
