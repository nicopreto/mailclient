package com.nicopretorius.mailclient.core

import android.content.Context
import androidx.room.Room
import com.nicopretorius.mailclient.data.db.AppDatabase

object ServiceLocator {

    @Volatile private var database: AppDatabase? = null

    fun db(context: Context): AppDatabase {
        return database ?: synchronized(this) {
            database ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "mailclient.db"
            ).build().also { database = it }
        }
    }
}
