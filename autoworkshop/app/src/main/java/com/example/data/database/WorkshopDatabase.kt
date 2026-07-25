package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.WorkshopDao
import com.example.data.models.*

@Database(
    entities = [
        Employee::class,
        Part::class,
        Tool::class,
        Customer::class,
        JobCard::class,
        JobCardPart::class,
        RentPayment::class,
        SalaryPayment::class
    ],
    version = 1,
    exportSchema = false
)
abstract class WorkshopDatabase : RoomDatabase() {

    abstract fun workshopDao(): WorkshopDao

    companion object {
        @Volatile
        private var INSTANCE: WorkshopDatabase? = null

        fun getDatabase(context: Context): WorkshopDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WorkshopDatabase::class.java,
                    "workshop_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
