package com.example.karoleser.di

import com.example.karoleser.data.repository.DefaultSampleRepository
import com.example.karoleser.data.repository.SampleRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt dependency injection module providing app-wide singletons.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSampleRepository(
    ): SampleRepository = DefaultSampleRepository(
    )
}
