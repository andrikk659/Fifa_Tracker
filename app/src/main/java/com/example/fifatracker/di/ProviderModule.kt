package com.example.fifatracker.di

import android.content.Context
import androidx.room.Room
import com.example.fifatracker.data.repository.FakePlayersNetworkRepositoryImpl
import com.example.fifatracker.data.repository.PlayersNetworkRepository
import com.example.fifatracker.data.repository.PlayersRepository
import com.example.fifatracker.data.repository.PlayersRepositoryImpl
import com.example.fifatracker.database.PlayersDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object ProviderModule {

    @Provides
    @Singleton
    internal fun databaseProvider(
        @ApplicationContext context: Context,
    ): PlayersDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            PlayersDatabase::class.java,
            "players.db"
        ).build()
    }

    @Provides
    @Singleton
    internal fun playersRepositoryProvider(
        database: PlayersDatabase,
    ): PlayersRepository {
        return PlayersRepositoryImpl(database)
    }

    @Provides
    @Singleton
    internal fun playersNetworkRepositoryProvider(): PlayersNetworkRepository {
        return FakePlayersNetworkRepositoryImpl()
    }
}