package com.nicopretorius.mailclient.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface WidgetBindingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(binding: WidgetBindingEntity)

    @Query("SELECT * FROM widget_bindings WHERE appWidgetId = :appWidgetId LIMIT 1")
    suspend fun get(appWidgetId: Int): WidgetBindingEntity?

    @Query("SELECT appWidgetId FROM widget_bindings WHERE accountId = :accountId")
    suspend fun widgetIdsForAccount(accountId: Long): List<Int>

}