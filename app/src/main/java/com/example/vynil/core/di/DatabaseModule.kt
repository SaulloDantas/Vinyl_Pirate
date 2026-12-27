package com.example.vynil.core.di

import android.content.Context
import androidx.room.Room
import com.example.vynil.core.database.VynilDatabase
import com.example.vynil.core.database.dao.PlaylistDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideVynilDatabase(
        @ApplicationContext context: Context
    ): VynilDatabase {
        return Room.databaseBuilder(
            context,
            VynilDatabase::class.java,
            "vynil_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun providePlaylistDao(
        database: VynilDatabase
    ): PlaylistDao {
        return database.playlistDao()
    }
}
