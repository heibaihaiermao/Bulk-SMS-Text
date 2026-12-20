package com.heibaihaiermao.grouptext.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface DatabaseMetadataDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(metadata: DatabaseMetadataEntity)

    @Query("SELECT * FROM database_metadata WHERE id = :id LIMIT 1")
    suspend fun findById(id: Int): DatabaseMetadataEntity?
}
