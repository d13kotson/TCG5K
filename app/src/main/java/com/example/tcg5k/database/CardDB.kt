package com.example.tcg5k.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


@Database(entities = [Card::class,], version=1)
abstract class CardDB: RoomDatabase() {
    abstract fun cardDao(): CardDao

    companion object {
        @Volatile
        private var INSTANCE: CardDB? = null

        fun getDatabase(context: Context): CardDB {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CardDB::class.java,
                    "study_app_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}