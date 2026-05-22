package pl.wsei.pam.lab06

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.time.LocalDate
import java.time.ZoneId

class NotificationAlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleRepeatingAlarm(deadline: LocalDate) {
        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            deadline.minusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
            REPEAT_INTERVAL,
            pendingIntent()
        )
    }

    fun cancelAlarm() {
        alarmManager.cancel(pendingIntent())
    }

    private fun pendingIntent(): PendingIntent {
        val intent = Intent(context, NotificationBroadcastReceiver::class.java)
        intent.putExtra(titleExtra, "Deadline")
        intent.putExtra(messageExtra, "Zbliża się termin zakończenia zadania")

        return PendingIntent.getBroadcast(
            context,
            notificationID,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    companion object {
        private const val REPEAT_INTERVAL = 4 * 60 * 60 * 1000L
    }
}
