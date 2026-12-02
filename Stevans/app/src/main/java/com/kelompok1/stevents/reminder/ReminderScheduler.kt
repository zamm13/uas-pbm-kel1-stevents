package com.kelompok1.stevents.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.kelompok1.stevents.data.AgendaEntity
import com.kelompok1.stevents.data.SteventsDatabase
import com.kelompok1.stevents.domain.ReminderTimeHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime

object ReminderScheduler {
    private const val ACTION_REMINDER = "com.kelompok1.stevents.REMINDER"

    fun scheduleReminder(
        context: Context,
        agenda: AgendaEntity,
        now: LocalDateTime = LocalDateTime.now()
    ) {
        cancelReminder(context, agenda.id)

        val (reminderTime, occurrenceStart) = ReminderTimeHelper.getNextReminderTime(agenda, now) ?: return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_REMINDER
            putExtra("agenda_id", agenda.id)
            putExtra("occurrence_start", occurrenceStart.toString())
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            agenda.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerMillis = ReminderTimeHelper.toEpochMillis(reminderTime)

        if (canScheduleExactAlarms(context)) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerMillis,
                pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerMillis,
                pendingIntent
            )
        }
    }

    fun cancelReminder(context: Context, agendaId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            agendaId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        pendingIntent?.let { alarmManager.cancel(it) }
    }

    suspend fun rescheduleAll(context: Context) {
        withContext(Dispatchers.IO) {
            val db = SteventsDatabase.getInstance(context)
            val agendas = db.agendaDao().getAllWithReminder()
            val now = LocalDateTime.now()
            agendas.forEach { agenda ->
                scheduleReminder(context, agenda, now)
            }
        }
    }

    private fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarmManager.canScheduleExactAlarms()
    }
}
