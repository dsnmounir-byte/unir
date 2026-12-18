package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [PostEntity::class, CommentEntity::class, NotificationEntity::class, UserProfileEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class NabdDatabase : RoomDatabase() {
  abstract fun nabdDao(): NabdDao

  companion object {
    @Volatile private var instance: NabdDatabase? = null

    fun getInstance(context: Context): NabdDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                NabdDatabase::class.java,
                "nabd_local.db",
              )
              .build()
              .also { instance = it }
        }
    }
  }
}
