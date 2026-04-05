package com.example.personalfinancecompanionmobileapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class PersonalFinanceApplication : Application() {
    
    @Inject
    lateinit var databaseInitializer: com.example.personalfinancecompanionmobileapp.data.database.DatabaseInitializer
    
    override fun onCreate() {
        super.onCreate()
        databaseInitializer.initializeDatabase()
    }
}
