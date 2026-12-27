package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [DemoTicket::class], version = 1, exportSchema = false)
abstract class OneRailDatabase : RoomDatabase() {
    abstract fun demoTicketDao(): DemoTicketDao

    companion object {
        @Volatile
        private var instance: OneRailDatabase? = null

        fun getInstance(context: Context): OneRailDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    OneRailDatabase::class.java,
                    "onerail_demo.db"
                ).build().also { instance = it }
            }
        }
    }
}
