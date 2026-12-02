package com.bellogatecaliphate.calltidy.data.calllog.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bellogatecaliphate.calltidy.data.calllog.entity.DeletedCallEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DeletedCallDao {
    @Query("SELECT * FROM deleted_calls ORDER BY deletedAt DESC")
    fun getAllDeletedCalls(): Flow<List<DeletedCallEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertDeletedCall(call: DeletedCallEntity)

    @Query("DELETE FROM deleted_calls")
    fun clearHistory()
}
