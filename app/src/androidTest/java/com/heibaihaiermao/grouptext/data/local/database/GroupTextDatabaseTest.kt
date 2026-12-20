package com.heibaihaiermao.grouptext.data.local.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GroupTextDatabaseTest {
    private lateinit var database: GroupTextDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            GroupTextDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun databaseCreatesAndReadsItsBootstrapSchemaMarker() = runBlocking {
        val expected = DatabaseMetadataEntity()
        database.metadataDao().upsert(expected)

        val actual = database.metadataDao().findById(DatabaseMetadataEntity.SINGLETON_ID)

        assertNotNull(actual)
        assertEquals(expected, actual)
    }
}
