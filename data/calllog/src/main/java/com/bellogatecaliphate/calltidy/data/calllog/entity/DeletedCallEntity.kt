package com.bellogatecaliphate.calltidy.data.calllog.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "deleted_calls")
data class DeletedCallEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val number: String,
    val deletedAt: Long,
    val callTime: Long = 0L
)
