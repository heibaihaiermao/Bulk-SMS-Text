package com.heibaihaiermao.grouptext.data.local.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Phase 1 schema marker only. It is not product data; feature tables will be added
 * with explicit Room migrations in their planned implementation phases.
 */
@Entity(tableName = "database_metadata")
data class DatabaseMetadataEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION
) {
    companion object {
        const val SINGLETON_ID = 1
        const val CURRENT_SCHEMA_VERSION = 1
    }
}
