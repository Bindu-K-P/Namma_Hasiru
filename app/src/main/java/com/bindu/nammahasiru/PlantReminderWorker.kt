package com.bindu.nammahasiru



import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

class PlantReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {

        createNotificationChannel()

        val builder = NotificationCompat.Builder(
            applicationContext,
            "plant_channel"
        )
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🌱 Plant Follow-up")
            .setContentText("Update your plant survival status")
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        if (
            ActivityCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            NotificationManagerCompat.from(applicationContext)
                .notify(1001, builder.build())
        }

        return Result.success()
    }

    private fun createNotificationChannel() {

        val channel = NotificationChannel(
            "plant_channel",
            "Plant Reminder",
            NotificationManager.IMPORTANCE_HIGH
        )

        val manager =
            applicationContext.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

        manager.createNotificationChannel(channel)
    }
}