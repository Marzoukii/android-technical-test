package fr.leboncoin.core.database.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import fr.leboncoin.core.database.AlbumDatabase
import fr.leboncoin.core.database.dao.AlbumDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AlbumDatabase =
        Room.databaseBuilder(context, AlbumDatabase::class.java, "albums.db").build()

    @Provides
    fun provideAlbumDao(database: AlbumDatabase): AlbumDao = database.albumDao()
}
