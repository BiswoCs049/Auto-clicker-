package com.example

import android.app.Application
import com.example.data.database.AppDatabase
import com.example.data.preferences.PreferencesManager
import com.example.data.repository.AutomationRepository

class AutoTapApplication : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var repository: AutomationRepository
        private set

    lateinit var preferencesManager: PreferencesManager
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        database = AppDatabase.getInstance(this)
        repository = AutomationRepository(database.automationDao())
        preferencesManager = PreferencesManager(this)
    }

    companion object {
        lateinit var instance: AutoTapApplication
            private set
    }
}
