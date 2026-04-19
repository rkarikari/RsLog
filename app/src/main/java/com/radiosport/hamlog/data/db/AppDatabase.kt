package com.radiosport.hamlog.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.radiosport.hamlog.data.db.dao.QsoDao
import com.radiosport.hamlog.data.db.dao.UserDao
import com.radiosport.hamlog.data.db.entity.QsoEntity
import com.radiosport.hamlog.data.db.entity.UserEntity

@Database(
    entities = [QsoEntity::class, UserEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun qsoDao(): QsoDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rslog.db"
                )
                .fallbackToDestructiveMigration()
                .build()
                .also { INSTANCE = it }
            }
        }
    }
}
