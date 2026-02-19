package com.spedatox.ultroncore.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.*
import com.spedatox.ultroncore.R
import com.spedatox.ultroncore.data.Course
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters
import java.util.concurrent.TimeUnit

class CourseNotificationManager(private val context: Context) {

    private val notificationManager = NotificationManagerCompat.from(context)

    companion object {
        private const val CHANNEL_ID = "course_notifications"
        private const val CHANNEL_NAME = "Ders Bildirimleri"
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Ders başlangıç bildirimleri"
            enableVibration(true)
        }

        val systemNotificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        systemNotificationManager.createNotificationChannel(channel)
    }

    fun scheduleNotificationForCourse(course: Course) {
        val delay = calculateDelayForNotification(course)
        
        // Skip if delay is negative (course already passed)
        if (delay <= 0) return

        val workRequest = OneTimeWorkRequestBuilder<CourseNotificationWorker>()
            .setInputData(
                workDataOf(
                    "course_id" to course.id,
                    "course_name" to course.name,
                    "course_room" to course.roomNumber,
                    "course_time" to course.getTimeString(),
                    "course_instructor" to course.instructor
                )
            )
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .addTag("course_notification")
            .build()

        // Use unique work to prevent duplicate notifications
        WorkManager.getInstance(context).enqueueUniqueWork(
            "notification_${course.id}_${course.dayOfWeek}",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    private fun calculateDelayForNotification(course: Course): Long {
        val now = LocalDateTime.now()
        val today = now.toLocalDate()
        
        // Find the next occurrence of the course's day of week
        val courseDate = if (today.dayOfWeek == course.dayOfWeek) {
            // Same day - check if time hasn't passed yet
            val courseDateTime = today.atTime(course.startTime.minusMinutes(10))
            if (courseDateTime.isAfter(now)) {
                today
            } else {
                // Already passed today, schedule for next week
                today.with(TemporalAdjusters.next(course.dayOfWeek))
            }
        } else {
            // Different day - find next occurrence
            today.with(TemporalAdjusters.nextOrSame(course.dayOfWeek))
        }
        
        // Schedule notification 10 minutes before course starts
        val notificationDateTime = courseDate.atTime(course.startTime.minusMinutes(10))
        
        return Duration.between(now, notificationDateTime).toMillis()
    }

    fun showCourseNotification(courseId: String, courseName: String, roomNumber: String, timeString: String, instructor: String) {
        // Generate unique notification ID from course ID
        val notificationId = courseId.hashCode()
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Ders Hatırlatması")
            .setContentText("$courseName - $timeString")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Ders: $courseName\nSaat: $timeString\nSınıf: $roomNumber\nÖğretim Görevlisi: $instructor\n\n10 dakika sonra başlayacak!"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 250, 250, 250))
            .build()

        notificationManager.notify(notificationId, notification)
    }

    fun cancelNotificationForCourse(courseId: String, dayOfWeek: java.time.DayOfWeek) {
        WorkManager.getInstance(context).cancelUniqueWork("notification_${courseId}_${dayOfWeek}")
    }

    fun scheduleAllCourseNotifications(courses: List<Course>) {
        // Cancel all existing course notifications first
        WorkManager.getInstance(context).cancelAllWorkByTag("course_notification")
        
        // Schedule new notifications
        courses.forEach { course ->
            scheduleNotificationForCourse(course)
        }
    }
}
