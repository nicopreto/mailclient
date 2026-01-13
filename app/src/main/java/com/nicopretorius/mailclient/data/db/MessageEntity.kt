package com.nicopretorius.mailclient.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "messages",
    indices = [
        Index(value = ["accountId", "dateReceived"]),
        Index(value = ["accountId", "unread"])
    ]
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val subject: String,
    val dateReceived: Long,
    val unread: Boolean,
    val snippet: String,
    val fromName: String,
    val fromEmail: String
)
