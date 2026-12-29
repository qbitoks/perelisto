package app.perelisto.core.data.di

import android.content.Context
import androidx.room.Room
import app.perelisto.core.data.db.PerelistoDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): PerelistoDatabase =
        Room.databaseBuilder(context, PerelistoDatabase::class.java, "perelisto.db").fallbackToDestructiveMigration(dropAllTables = true).build()
}
