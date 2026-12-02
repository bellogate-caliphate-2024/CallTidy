package com.bellogatecaliphate.calltidy.data.rules.di

import android.content.Context
import androidx.room.Room
import com.bellogatecaliphate.calltidy.data.rules.dao.SpamRuleDao
import com.bellogatecaliphate.calltidy.data.rules.db.RulesDatabase
import com.bellogatecaliphate.calltidy.data.rules.repository.RulesRepository
import com.bellogatecaliphate.calltidy.data.rules.repository.RulesRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.Binds
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RulesModule {

    @Binds
    @Singleton
    abstract fun bindRulesRepository(
        impl: RulesRepositoryImpl
    ): RulesRepository

    companion object {
        @Provides
        @Singleton
        fun provideRulesDatabase(
            @ApplicationContext context: Context
        ): RulesDatabase {
            return Room.databaseBuilder(
                context,
                RulesDatabase::class.java,
                RulesDatabase.DATABASE_NAME
            ).build()
        }

        @Provides
        @Singleton
        fun provideSpamRuleDao(db: RulesDatabase): SpamRuleDao {
            return db.spamRuleDao()
        }
    }
}
