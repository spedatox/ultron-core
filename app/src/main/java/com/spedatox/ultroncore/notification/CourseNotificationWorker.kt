package com.spedatox.ultroncore.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class CourseNotificationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val courseId = inputData.getString("course_id") ?: return Result.failure()
            val courseName = inputData.getString("course_name") ?: return Result.failure()
            val courseRoom = inputData.getString("course_room") ?: return Result.failure()
            val courseTime = inputData.getString("course_time") ?: return Result.failure()
            val courseInstructor = inputData.getString("course_instructor") ?: ""

            val notificationManager = CourseNotificationManager(applicationContext)
            notificationManager.showCourseNotification(courseId, courseName, courseRoom, courseTime, courseInstructor)

            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
