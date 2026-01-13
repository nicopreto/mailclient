package com.nicopretorius.mailclient.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "widget_bindings")
data class WidgetBindingEntity(
    @PrimaryKey val appWidgetId: Int,
    val accountId: Long
)
