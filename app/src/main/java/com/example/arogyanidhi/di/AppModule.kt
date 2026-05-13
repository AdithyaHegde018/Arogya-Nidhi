package com.example.arogyanidhi.di

import android.content.Context
import androidx.room.Room
import com.example.arogyanidhi.data.local.AppDatabase
import com.example.arogyanidhi.data.local.SchemeDao
import com.example.arogyanidhi.data.remote.ApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "arogya_nidhi_db"
        ).build()
    }

    @Provides
    fun provideSchemeDao(appDatabase: AppDatabase): SchemeDao {
        return appDatabase.schemeDao()
    }

    @Provides
    @Singleton
    fun provideApiService(): ApiService {
        return Retrofit.Builder()
            .baseUrl("https://api.example.com/") // Placeholder URL
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
