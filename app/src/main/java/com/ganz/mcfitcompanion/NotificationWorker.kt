package com.ganz.mcfitcompanion

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.*
import com.ganz.mcfitcompanion.data.McFitSchedule
import java.time.*
import java.util.concurrent.TimeUnit

class WorkoutNotificationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        showNotificationForToday()
        return Result.success()
    }

    private fun showNotificationForToday() {
        val ctx = applicationContext
        val channelId = "workout_channel"
        val nm = NotificationManagerCompat.from(ctx)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(
                    channelId, "Workout reminders", NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }

        val dow = LocalDate.now().dayOfWeek
        val dayKey = dow.name.lowercase().replaceFirstChar { it.uppercase() } // Monday..Sunday
        val plan = McFitSchedule.week[dayKey]
        val body = plan?.exercises?.joinToString(" • ") ?: "Open the app to see today's plan."

        val notif = NotificationCompat.Builder(ctx, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Today's workout: ${plan?.title ?: dayKey}")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .build()

        nm.notify(1001, notif)
    }

    companion object {
        /** Schedule a daily reminder at [hour]:[minute] local time (default 08:00). */
        fun scheduleDaily(context: Context, hour: Int = 8, minute: Int = 0) {
            val now = ZonedDateTime.now()
            var next = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
            if (now >= next) next = next.plusDays(1)
            val initialDelayMs = Duration.between(now, next).toMillis()

            val request = PeriodicWorkRequestBuilder<WorkoutNotificationWorker>(
                24, TimeUnit.HOURS
            ).setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "workout_daily_notification",
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }
    }
}
