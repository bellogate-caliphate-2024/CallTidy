package com.bellogatecaliphate.calltidy.domain.di

import com.bellogatecaliphate.calltidy.domain.repository.BillingRepository
import com.bellogatecaliphate.calltidy.domain.repository.BillingRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BillingModule {

    @Binds
    @Singleton
    abstract fun bindBillingRepository(
        impl: BillingRepositoryImpl
    ): BillingRepository
}
