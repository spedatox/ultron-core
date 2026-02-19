package com.spedatox.ultroncore.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.DayOfWeek
import java.time.LocalTime

@Serializable
data class CourseData(
    val courses: List<CourseJson>
)

@Serializable
data class CourseJson(
    val id: String,
    val name: String,
    val instructor: String,
    val roomNumber: String,
    val dayOfWeek: String,
    val startTime: String,
    val endTime: String
)

class CourseRepository(private val context: Context) {
    private val _courses = MutableStateFlow<List<Course>>(emptyList())
    val courses: StateFlow<List<Course>> = _courses.asStateFlow()

    init {
        // Load synchronously to ensure data is available for Tile/Complication services
        loadCoursesFromJson()
    }

    private fun loadCoursesFromJson() {
        try {
            val jsonString = context.assets.open("courses.json").bufferedReader().use { it.readText() }
            val json = Json { ignoreUnknownKeys = true }
            val courseData = json.decodeFromString<CourseData>(jsonString)

            val courseList = courseData.courses.map { courseJson ->
                Course(
                    id = courseJson.id,
                    name = courseJson.name,
                    instructor = courseJson.instructor,
                    roomNumber = courseJson.roomNumber,
                    dayOfWeek = DayOfWeek.valueOf(courseJson.dayOfWeek),
                    startTime = LocalTime.parse(courseJson.startTime),
                    endTime = LocalTime.parse(courseJson.endTime),
                    isActive = true
                )
            }

            _courses.value = courseList
        } catch (e: Exception) {
            // Fallback to sample courses if JSON loading fails
            _courses.value = getSampleCourses()
        }
    }

    fun getCoursesByDay(dayOfWeek: DayOfWeek): List<Course> {
        return _courses.value
            .filter { it.dayOfWeek == dayOfWeek && it.isActive }
            .sortedBy { it.startTime }
    }

    fun getTodaysCourses(dayOfWeek: DayOfWeek): List<Course> {
        return getCoursesByDay(dayOfWeek)
    }

    fun getUpcomingCourse(dayOfWeek: DayOfWeek, currentTime: LocalTime): Course? {
        return getCoursesByDay(dayOfWeek)
            .firstOrNull { it.startTime.isAfter(currentTime) }
    }

    fun getCurrentCourse(dayOfWeek: DayOfWeek, currentTime: LocalTime): Course? {
        return getCoursesByDay(dayOfWeek)
            .firstOrNull {
                currentTime.isAfter(it.startTime.minusMinutes(5)) &&
                currentTime.isBefore(it.endTime)
            }
    }

    fun addCourse(course: Course) {
        val currentList = _courses.value.toMutableList()
        currentList.add(course)
        _courses.value = currentList
    }

    fun updateCourse(course: Course) {
        val currentList = _courses.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == course.id }
        if (index != -1) {
            currentList[index] = course
            _courses.value = currentList
        }
    }

    fun deleteCourse(courseId: String) {
        val currentList = _courses.value.toMutableList()
        currentList.removeAll { it.id == courseId }
        _courses.value = currentList
    }

    // Fallback sample courses in case JSON loading fails
    private fun getSampleCourses(): List<Course> {
        return listOf(
            Course(
                id = "sample",
                name = "Örnek Ders",
                instructor = "Örnek Öğretmen",
                roomNumber = "Örnek Sınıf",
                dayOfWeek = DayOfWeek.MONDAY,
                startTime = LocalTime.of(9, 0),
                endTime = LocalTime.of(9, 50),
                isActive = true
            )
        )
    }
}
