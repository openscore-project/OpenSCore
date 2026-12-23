package com.openscoreproject.openscore.hilt

import android.content.Context
import androidx.room.Room
import com.openscoreproject.openscore.room.AppDatabase
import com.openscoreproject.openscore.room.AppDatabaseModule
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [AppDatabaseModule::class],
)
object InMemoryAppDatabaseModule {
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .addMigrations(migrations = AppDatabase.migrations.toTypedArray())
            .build()
}
