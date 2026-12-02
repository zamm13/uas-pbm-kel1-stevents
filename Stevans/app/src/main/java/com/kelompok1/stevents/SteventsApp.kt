package com.kelompok1.stevents

import android.app.Application
import com.kelompok1.stevents.data.AgendaRepository
import com.kelompok1.stevents.data.SteventsDatabase
import com.kelompok1.stevents.data.UserPreferencesRepository
import com.kelompok1.stevents.reminder.NotificationHelper
import com.kelompok1.stevents.reminder.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SteventsApp : Application() {
    val database by lazy { SteventsDatabase.getInstance(this) }
    val repository by lazy { AgendaRepository(database.agendaDao()) }
    val userPreferencesRepository by lazy { UserPreferencesRepository(this) }

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
        applicationScope.launch {
            ReminderScheduler.rescheduleAll(this@SteventsApp)
        }
    }

    fun completeOnboarding() {
        applicationScope.launch {
            userPreferencesRepository.setOnboardingCompleted(true)
        }
    }
}
