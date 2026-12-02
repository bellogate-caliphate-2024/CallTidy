package com.bellogatecaliphate.calltidy.data.calllog.di

import android.content.Context
import androidx.room.Room
import com.bellogatecaliphate.calltidy.data.calllog.dao.DeletedCallDao
import com.bellogatecaliphate.calltidy.data.calllog.db.DeletedCallsDatabase
import com.bellogatecaliphate.calltidy.data.calllog.repository.CallLogRepository
import com.bellogatecaliphate.calltidy.data.calllog.repository.CallLogRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CallLogModule {

    @Binds
    @Singleton
    abstract fun bindCallLogRepository(
        impl: CallLogRepositoryImpl
    ): CallLogRepository

    companion object {
        @Provides
        @Singleton
        fun provideDeletedCallsDatabase(
            @ApplicationContext context: Context
        ): DeletedCallsDatabase {
            return Room.databaseBuilder(
                context,
                DeletedCallsDatabase::class.java,
                DeletedCallsDatabase.DATABASE_NAME
            ).build()
        }

        @Provides
        @Singleton
        fun provideDeletedCallDao(db: DeletedCallsDatabase): DeletedCallDao {
            return db.deletedCallDao()
        }
    }
}
