package com.example.vynil.core.di

import com.example.vynil.data.repository.MusicRepositoryImpl
import com.example.vynil.data.repository.PlaylistRepositoryImpl
import com.example.vynil.domain.repository.MusicRepository
import com.example.vynil.domain.repository.PlaylistRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMusicRepository(
        impl: MusicRepositoryImpl
    ): MusicRepository

    @Binds
    @Singleton
    abstract fun bindPlaylistRepository(
        impl: PlaylistRepositoryImpl
    ): PlaylistRepository
}
