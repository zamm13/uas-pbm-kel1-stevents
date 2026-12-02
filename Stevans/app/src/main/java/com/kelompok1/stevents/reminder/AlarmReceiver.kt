package com.kelompok1.stevents.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.kelompok1.stevents.data.SteventsDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val agendaId = intent.getLongExtra("agenda_id", -1L)
        if (agendaId == -1L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = SteventsDatabase.getInstance(context)
                val agenda = db.agendaDao().getById(agendaId)
                if (agenda != null) {
                    NotificationHelper.showNotification(context, agenda)
                    if (agenda.ulangMingguan) {
                        ReminderScheduler.scheduleReminder(context, agenda)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
