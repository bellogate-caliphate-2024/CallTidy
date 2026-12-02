package com.bellogatecaliphate.calltidy.data.calllog.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.bellogatecaliphate.calltidy.data.calllog.dao.DeletedCallDao
import com.bellogatecaliphate.calltidy.data.calllog.entity.DeletedCallEntity

@Database(entities = [DeletedCallEntity::class], version = 1, exportSchema = false)
abstract class DeletedCallsDatabase : RoomDatabase() {
    abstract fun deletedCallDao(): DeletedCallDao

    companion object {
        const val DATABASE_NAME = "calltidy_deleted_calls.db"
    }
}
