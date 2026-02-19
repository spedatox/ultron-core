/* UltronCore - Wear OS Course Schedule
 * Modern design optimized for Galaxy Watch 6 Classic
 */

package com.spedatox.ultroncore.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.util.Locale
import com.spedatox.ultroncore.data.Course
import com.spedatox.ultroncore.data.CourseRepository
import com.spedatox.ultroncore.notification.CourseNotificationManager
import com.spedatox.ultroncore.presentation.theme.UltronCoreTheme
import com.spedatox.ultroncore.presentation.theme.UltronColors

class MainActivity : ComponentActivity() {

    private lateinit var courseRepository: CourseRepository
    private lateinit var notificationManager: CourseNotificationManager

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            scheduleNotifications()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        courseRepository = CourseRepository(this)
        notificationManager = CourseNotificationManager(this)

        checkNotificationPermission()

        setContent {
            UltronCoreTheme {
                CourseScheduleApp()
            }
        }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT < 33) { scheduleNotifications(); return }
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED -> scheduleNotifications()
            else -> requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun scheduleNotifications() {
        lifecycleScope.launch {
            courseRepository.courses.collect { courses ->
                notificationManager.scheduleAllCourseNotifications(courses)
            }
        }
    }

    // ─── Main App ──────────────────────────────────────────────

    @Composable
    fun CourseScheduleApp() {
        val courses by courseRepository.courses.collectAsState()
        var selectedCourse by remember { mutableStateOf<Course?>(null) }

        val weekDays = remember {
            listOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)
        }
        val grouped = remember(courses) {
            weekDays.map { it to courseRepository.getCoursesByDay(it) }.filter { it.second.isNotEmpty() }
        }
        val listState = rememberScalingLazyListState()
        val focusRequester = remember { FocusRequester() }

        // Index map for rotary navigation
        val courseIndexMap = remember(grouped) {
            var running = 0
            val map = mutableMapOf<String, Int>()
            grouped.forEach { (_, dayCourses) ->
                running += 1
                dayCourses.forEach { c -> map[c.id] = running; running += 1 }
            }
            map
        }
        val courseItemIndices = remember(courseIndexMap) { courseIndexMap.values.sorted() }

        val today = remember(courses) { LocalDate.now().dayOfWeek }
        val initialNow = remember { LocalTime.now() }
        val currentOrNext = remember(courses) {
            val todayCourses = courses.filter { it.dayOfWeek == today }.sortedBy { it.startTime }
            val current = todayCourses.firstOrNull { initialNow.isAfter(it.startTime) && initialNow.isBefore(it.endTime) }
            current ?: todayCourses.firstOrNull { initialNow.isBefore(it.startTime) } ?: todayCourses.firstOrNull()
        }
        var selectedPointer by remember(courseItemIndices, currentOrNext) {
            val initialIndex = currentOrNext?.let { c ->
                val idx = courseIndexMap[c.id]
                courseItemIndices.indexOf(idx).takeIf { it >= 0 }
            } ?: 0
            mutableStateOf(initialIndex.coerceAtLeast(0))
        }
        val selectedItemListIndex = courseItemIndices.getOrNull(selectedPointer)

        // Live clock for progress
        var currentTime by remember { mutableStateOf(LocalTime.now()) }
        LaunchedEffect(Unit) {
            while (true) { delay(60_000); currentTime = LocalTime.now() }
        }

        // Rotary
        var lastRotationTime by remember { mutableStateOf(0L) }
        val vibrator = remember { getSystemService(Vibrator::class.java) }

        LaunchedEffect(Unit) { focusRequester.requestFocus() }
        LaunchedEffect(selectedItemListIndex) {
            if (selectedItemListIndex != null) listState.animateScrollToItem(selectedItemListIndex)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background)
        ) {
            if (courses.isEmpty()) {
                // Empty state
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "📚",
                        fontSize = 28.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Bugün ders yok",
                        style = MaterialTheme.typography.body1,
                        color = UltronColors.textSecondary,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "İyi dinlenmeler ✨",
                        style = MaterialTheme.typography.caption2,
                        color = UltronColors.textTertiary,
                        fontSize = 11.sp
                    )
                }
            } else {
                ScalingLazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .focusRequester(focusRequester)
                        .onRotaryScrollEvent { ev ->
                            val currentTimeMs = System.currentTimeMillis()
                            if (currentTimeMs - lastRotationTime < 100L) return@onRotaryScrollEvent true

                            val scrollPixels = ev.verticalScrollPixels
                            var moved = false

                            when {
                                scrollPixels > 0.5f -> {
                                    selectedPointer = if (selectedPointer < courseItemIndices.lastIndex)
                                        selectedPointer + 1 else 0
                                    moved = true
                                }
                                scrollPixels < -0.5f -> {
                                    selectedPointer = if (selectedPointer > 0)
                                        selectedPointer - 1 else courseItemIndices.lastIndex
                                    moved = true
                                }
                            }

                            if (moved) {
                                lastRotationTime = currentTimeMs
                                hapticTick(vibrator)
                            }
                            true
                        }
                        .focusable(),
                    contentPadding = PaddingValues(vertical = 24.dp, horizontal = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    grouped.forEach { (day, dayCourses) ->
                        item(key = "hdr_$day") {
                            DayHeader(day, today)
                        }
                        items(dayCourses, key = { it.id }) { c ->
                            val isSelected = courseIndexMap[c.id] == selectedItemListIndex
                            CourseCard(
                                course = c,
                                currentTime = currentTime,
                                today = today,
                                isSelected = isSelected,
                                onClick = { selectedCourse = c }
                            )
                        }
                    }
                }
            }
        }

        selectedCourse?.let { course ->
            CourseDetailDialog(course = course, onDismiss = { selectedCourse = null })
        }
    }

    private fun hapticTick(vibrator: Vibrator?) {
        vibrator?.let {
            if (it.hasVibrator()) {
                if (VERSION.SDK_INT >= VERSION_CODES.O) {
                    it.vibrate(VibrationEffect.createOneShot(18, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION") it.vibrate(18)
                }
            }
        }
    }

    // ─── Day Header ────────────────────────────────────────────

    @Composable
    fun DayHeader(day: DayOfWeek, today: DayOfWeek) {
        val displayLocale = remember {
            val systemLocale = Locale.getDefault()
            if (systemLocale.language == "tr") systemLocale else Locale.forLanguageTag("tr")
        }
        val dayName = remember(day) {
            day.getDisplayName(TextStyle.FULL, displayLocale).uppercase()
        }
        val isToday = day == today

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                // Accent dot for today
                if (isToday) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(UltronColors.activeGreen, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = dayName,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isToday) UltronColors.accent else UltronColors.textTertiary,
                    letterSpacing = 1.5.sp
                )
            }
            // Thin separator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(UltronColors.outline)
            )
        }
    }

    // ─── Course Card ───────────────────────────────────────────

    private enum class CourseStatus { ACTIVE, NEXT, NORMAL }

    @Composable
    fun CourseCard(
        course: Course,
        currentTime: LocalTime,
        today: DayOfWeek,
        isSelected: Boolean = false,
        onClick: () -> Unit
    ) {
        val status = remember(course, currentTime, today) {
            if (course.dayOfWeek != today) CourseStatus.NORMAL
            else {
                val isActive = currentTime.isAfter(course.startTime) && currentTime.isBefore(course.endTime)
                val isNext = !isActive && currentTime.isBefore(course.startTime) &&
                        currentTime.isAfter(course.startTime.minusMinutes(30))
                when {
                    isActive -> CourseStatus.ACTIVE
                    isNext -> CourseStatus.NEXT
                    else -> CourseStatus.NORMAL
                }
            }
        }

        val accentColor = when (status) {
            CourseStatus.ACTIVE -> UltronColors.activeGreen
            CourseStatus.NEXT -> UltronColors.upcomingBlue
            CourseStatus.NORMAL -> UltronColors.accent
        }

        val cardBg = if (isSelected) UltronColors.cardSurfaceElevated else UltronColors.cardSurface
        val timeText = remember(course) {
            "${course.startTime.hour.toString().padStart(2, '0')}:${course.startTime.minute.toString().padStart(2, '0')}"
        }

        // Flat card: Box > Column only. Accent bar drawn via drawBehind (zero layout cost)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 2.dp)
                .then(
                    if (isSelected) Modifier.border(1.5.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    else Modifier
                )
                .background(cardBg, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .drawBehind {
                    // Left accent bar — drawn directly, no extra layout node
                    val barWidth = 4.dp.toPx()
                    val barPadding = 8.dp.toPx()
                    drawRoundRect(
                        color = accentColor,
                        topLeft = androidx.compose.ui.geometry.Offset(0f, barPadding),
                        size = androidx.compose.ui.geometry.Size(barWidth, size.height - barPadding * 2),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx())
                    )
                }
                .clickable(onClick = onClick)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 12.dp, top = 10.dp, bottom = 10.dp)
            ) {
                // Course name + time on same row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = course.name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = UltronColors.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = timeText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Room + optional status label on same line
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = course.roomNumber,
                        fontSize = 10.sp,
                        color = UltronColors.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (status != CourseStatus.NORMAL) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (status == CourseStatus.ACTIVE) "ŞİMDİ" else "SONRAKİ",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            modifier = Modifier
                                .background(
                                    color = if (status == CourseStatus.ACTIVE) UltronColors.chipActive else UltronColors.chipNext,
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }

                // Thin progress for active
                if (status == CourseStatus.ACTIVE) {
                    val progress = remember(currentTime, course) {
                        val total = course.endTime.toSecondOfDay() - course.startTime.toSecondOfDay()
                        val elapsed = currentTime.toSecondOfDay() - course.startTime.toSecondOfDay()
                        if (total > 0) (elapsed.toFloat() / total).coerceIn(0f, 1f) else 0f
                    }
                    if (progress > 0f) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(UltronColors.outline, RoundedCornerShape(1.5.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .height(3.dp)
                                    .background(UltronColors.activeGreen, RoundedCornerShape(1.5.dp))
                            )
                        }
                    }
                }
            }
        }
    }

    // ─── Detail Dialog ─────────────────────────────────────────

    @Composable
    fun CourseDetailDialog(course: Course, onDismiss: () -> Unit) {
        val displayLocale = remember {
            val systemLocale = Locale.getDefault()
            if (systemLocale.language == "tr") systemLocale else Locale.forLanguageTag("tr")
        }

        Dialog(onDismissRequest = onDismiss) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .background(UltronColors.cardSurfaceElevated, RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    // Top accent bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(UltronColors.accent, RoundedCornerShape(1.5.dp))
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Course name
                    Text(
                        text = course.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = UltronColors.textPrimary,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Info rows
                    if (course.instructor.isNotBlank()) {
                        DetailRow("👤", course.instructor)
                    }
                    DetailRow("📍", course.roomNumber)
                    DetailRow("📅", course.dayOfWeek.getDisplayName(TextStyle.FULL, displayLocale))
                    DetailRow("🕐", course.getTimeString())

                    Spacer(modifier = Modifier.height(14.dp))

                    // Close button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(UltronColors.accent, RoundedCornerShape(10.dp))
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onDismiss)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Kapat",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF003731)
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun DetailRow(icon: String, value: String) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = value,
                fontSize = 11.sp,
                color = UltronColors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}