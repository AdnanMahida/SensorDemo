package com.ad.sensordemo.di

import com.ad.sensordemo.domain.dataprocessor.DataProcessor
import com.ad.sensordemo.domain.dataprocessor.DataProcessorImpl
import com.ad.sensordemo.domain.repository.MainRepository
import com.ad.sensordemo.domain.repository.MainRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindMainRepository(impl: MainRepositoryImpl): MainRepository

    @Binds
    @Singleton
    abstract fun bindDataProcessor(impl: DataProcessorImpl): DataProcessor
}