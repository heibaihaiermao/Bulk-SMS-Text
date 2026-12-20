package com.heibaihaiermao.grouptext.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import com.heibaihaiermao.grouptext.data.local.database.DatabaseMetadataDao
import com.heibaihaiermao.grouptext.data.local.database.GroupTextDatabase
import com.heibaihaiermao.grouptext.data.local.preferences.userPreferencesDataStore
import com.heibaihaiermao.grouptext.data.repository.DefaultAppPreferencesRepository
import com.heibaihaiermao.grouptext.domain.repository.AppPreferencesRepository
import com.heibaihaiermao.grouptext.platform.subscriptions.AndroidSubscriptionProvider
import com.heibaihaiermao.grouptext.platform.subscriptions.SubscriptionProvider
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StorageProvidersModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): GroupTextDatabase =
        Room.databaseBuilder(
            context,
            GroupTextDatabase::class.java,
            "grouptext.db"
        ).build()

    @Provides
    fun provideMetadataDao(database: GroupTextDatabase): DatabaseMetadataDao = database.metadataDao()

    @Provides
    @Singleton
    fun providePreferencesDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        context.userPreferencesDataStore()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindingsModule {
    @Binds
    @Singleton
    abstract fun bindAppPreferencesRepository(
        implementation: DefaultAppPreferencesRepository
    ): AppPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindSubscriptionProvider(
        implementation: AndroidSubscriptionProvider
    ): SubscriptionProvider
}
