package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AnonymousBallot
import com.example.data.model.ResidentToken

@Database(
    entities = [ResidentToken::class, AnonymousBallot::class],
    version = 1,
    exportSchema = false
)
abstract class HouseholdDatabase : RoomDatabase() {
    abstract fun householdDao(): HouseholdDao

    companion object {
        @Volatile
        private var INSTANCE: HouseholdDatabase? = null

        fun getDatabase(context: Context): HouseholdDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HouseholdDatabase::class.java,
                    "cat_vote_household_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
