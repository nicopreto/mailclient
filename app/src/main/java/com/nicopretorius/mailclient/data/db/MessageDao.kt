package com.nicopretorius.mailclient.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {

    @Query("""
        SELECT * FROM messages
        WHERE accountId = :accountId
        ORDER BY dateReceived DESC
        LIMIT :limit
    """)
    fun observeLatest(accountId: Long, limit: Int = 50): Flow<List<MessageEntity>>

    @Query("DELETE FROM messages WHERE accountId = :accountId")
    suspend fun deleteByAccountId(accountId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MessageEntity>)

    @Query("SELECT COUNT(*) FROM messages WHERE accountId = :accountId AND unread = 1")
    suspend fun unreadCount(accountId: Long): Int

    @Query("""
        SELECT subject FROM messages
        WHERE accountId = :accountId
        ORDER BY dateReceived DESC
        LIMIT :limit
    """)
    suspend fun latestSubjects(accountId: Long, limit: Int = 3): List<String>
}
