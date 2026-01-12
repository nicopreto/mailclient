package com.nicopretorius.mailclient.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val emailAddress: String,
    val displayName: String,
    val providerType: String, // IMAP / GMAIL / OUTLOOK
    val createdAt: Long = System.currentTimeMillis()
)