package com.example.studyflow

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class PomodoroMode(val label: String, val caption: String) {
    FOCUS("Focus", "Focus Time"),
    SHORT_BREAK("Short Break", "Short Break"),
    LONG_BREAK("Long Break", "Long Break")
}

data class StudySession(
    val id: Int,
    val name: String,
    val durationMinutes: Int,
    val timestamp: Long
) {
    val duration: String
        get() = String.format(Locale.US, "%02d:00", durationMinutes)

    val date: String
        get() = SimpleDateFormat("MMM d, hh:mm a", Locale.US).format(Date(timestamp))
}


object PomodoroStore {


    var focusMinutes by mutableIntStateOf(25)
        private set
    var shortBreakMinutes by mutableIntStateOf(5)
        private set
    var longBreakMinutes by mutableIntStateOf(15)
        private set


    var selectedMode by mutableStateOf(PomodoroMode.FOCUS)
        private set
    var isRunning by mutableStateOf(false)
        private set

    private var endTimeMillis = 0L
    private var pausedRemainingMs by mutableLongStateOf(25 * 60_000L)


    val sessions = mutableStateListOf<StudySession>()
    private var nextSessionId = 1
    private var currentEmail: String? = null

    private fun key(email: String) = "pomodoro_$email"


    fun load(email: String) {
        currentEmail = email
        isRunning = false
        selectedMode = PomodoroMode.FOCUS
        sessions.clear()

        val json = AppStorage.getString(key(email))
        var loadedFromStorage = false

        if (json != null) {
            try {
                val obj = JSONObject(json)
                val list = mutableListOf<StudySession>()
                val arr = obj.getJSONArray("sessions")
                for (i in 0 until arr.length()) {
                    val s = arr.getJSONObject(i)
                    list.add(
                        StudySession(
                            id = s.getInt("id"),
                            name = s.getString("name"),
                            durationMinutes = s.getInt("minutes"),
                            timestamp = s.getLong("time")
                        )
                    )
                }
                focusMinutes = obj.getInt("focus")
                shortBreakMinutes = obj.getInt("short")
                longBreakMinutes = obj.getInt("long")
                sessions.addAll(list)
                loadedFromStorage = true
            } catch (e: Exception) {

            }
        }

        if (!loadedFromStorage) {
            focusMinutes = 25
            shortBreakMinutes = 5
            longBreakMinutes = 15
            sessions.clear()
            sessions.addAll(seedSessions(email))
            save()
        }

        nextSessionId = (sessions.maxOfOrNull { it.id } ?: 0) + 1
        pausedRemainingMs = focusMinutes * 60_000L
    }

    fun minutesFor(mode: PomodoroMode): Int = when (mode) {
        PomodoroMode.FOCUS -> focusMinutes
        PomodoroMode.SHORT_BREAK -> shortBreakMinutes
        PomodoroMode.LONG_BREAK -> longBreakMinutes
    }

    fun totalMs(): Long = minutesFor(selectedMode) * 60_000L


    fun remainingMs(now: Long): Long =
        if (isRunning) maxOf(0L, endTimeMillis - now) else pausedRemainingMs

    fun setMode(mode: PomodoroMode) {
        selectedMode = mode
        isRunning = false
        pausedRemainingMs = minutesFor(mode) * 60_000L
    }

    fun start(now: Long) {

        if (pausedRemainingMs <= 0L) {
            pausedRemainingMs = totalMs()
        }
        endTimeMillis = now + pausedRemainingMs
        isRunning = true
    }

    fun pause(now: Long) {
        if (isRunning) {
            pausedRemainingMs = maxOf(0L, endTimeMillis - now)
            isRunning = false
        }
    }


    fun stopTimer() {
        pause(System.currentTimeMillis())
    }


    fun finishIfDone(now: Long) {
        if (isRunning && now >= endTimeMillis) {
            isRunning = false
            pausedRemainingMs = 0L
            if (selectedMode == PomodoroMode.FOCUS) {
                recordSession("Focus Session", focusMinutes, endTimeMillis)
            }
        }
    }


    fun updateSettings(focus: Int, shortBreak: Int, longBreak: Int) {
        val oldMinutes = minutesFor(selectedMode)
        focusMinutes = focus
        shortBreakMinutes = shortBreak
        longBreakMinutes = longBreak



        if (minutesFor(selectedMode) != oldMinutes) {
            isRunning = false
            pausedRemainingMs = minutesFor(selectedMode) * 60_000L
        }
        save()
    }


    fun addSession(name: String) {
        recordSession(name, focusMinutes, System.currentTimeMillis())
    }


    fun studyMinutesBetween(startMs: Long, endMs: Long): Int =
        sessions.filter { it.timestamp in startMs until endMs }
            .sumOf { it.durationMinutes }



    private fun recordSession(name: String, minutes: Int, time: Long) {
        sessions.add(0, StudySession(nextSessionId++, name, minutes, time))
        save()
    }

    private fun save() {
        val email = currentEmail ?: return
        val arr = JSONArray()
        sessions.forEach { s ->
            arr.put(
                JSONObject()
                    .put("id", s.id)
                    .put("name", s.name)
                    .put("minutes", s.durationMinutes)
                    .put("time", s.timestamp)
            )
        }
        val obj = JSONObject()
            .put("focus", focusMinutes)
            .put("short", shortBreakMinutes)
            .put("long", longBreakMinutes)
            .put("sessions", arr)
        AppStorage.putString(key(email), obj.toString())
    }


    private fun seedSessions(email: String): List<StudySession> {
        val now = System.currentTimeMillis()
        val day = 24L * 60 * 60 * 1000
        return when (email) {
            "student@example.com" -> listOf(
                StudySession(1, "Math Study Session", 25, now),
                StudySession(2, "Database Revision", 25, now - day),
                StudySession(3, "Algorithms Practice", 25, now - 2 * day)
            )
            "ahmed@studyflow.com" -> listOf(
                StudySession(1, "Networks Revision", 30, now),
                StudySession(2, "Algorithms Practice", 25, now - day),
                StudySession(3, "AI Study Group", 45, now - 2 * day)
            )
            "sara@studyflow.com" -> listOf(
                StudySession(1, "Statistics Practice", 25, now),
                StudySession(2, "Research Reading", 25, now),
                StudySession(3, "Web Dev Session", 45, now - 3 * day)
            )
            else -> emptyList()
        }
    }
}