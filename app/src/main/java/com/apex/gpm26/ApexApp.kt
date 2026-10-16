package com.apex.gpm26

import android.app.Application
import androidx.room.Room
import com.apex.gpm26.data.db.ApexDatabase
import com.apex.gpm26.data.repository.CareerRepository

class ApexApp : Application() {
    lateinit var database: ApexDatabase
        private set
    lateinit var repository: CareerRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(this, ApexDatabase::class.java, "agpm.db")
            .fallbackToDestructiveMigration()
            .build()
        repository = CareerRepository(database.saveDao())
    }
}
