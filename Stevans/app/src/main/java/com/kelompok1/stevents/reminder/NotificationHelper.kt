package com.kelompok1.stevents.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.kelompok1.stevents.MainActivity
import com.kelompok1.stevents.R
import com.kelompok1.stevents.data.AgendaEntity
import java.time.format.DateTimeFormatter

object NotificationHelper {
    private const val CHANNEL_ID = "pengingat_agenda"
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun createNotificationChannel(context: Context) {
        val name = context.getString(R.string.notifikasi_channel_name)
        val channel = NotificationChannel(
            CHANNEL_ID,
            name,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notifikasi_channel_description)
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    fun showNotification(context: Context, agenda: AgendaEntity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigate_to_detail", agenda.id)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            agenda.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val waktuText = agenda.mulai.format(timeFormatter)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(agenda.judul)
            .setContentText(context.getString(R.string.notifikasi_isi, waktuText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(agenda.id.toInt(), notification)
    }

    fun cancelNotification(context: Context, agendaId: Long) {
        NotificationManagerCompat.from(context).cancel(agendaId.toInt())
    }
}
