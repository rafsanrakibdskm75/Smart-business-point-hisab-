package com.example

import android.app.Application
import com.example.data.local.db.HisabDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.HisabRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class HisabApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: HisabDatabase by lazy { HisabDatabase.getInstance(this) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
    val repository: HisabRepository by lazy { HisabRepository(database, preferencesRepository) }

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            repository.ensureSeeded()
        }
    }
}
