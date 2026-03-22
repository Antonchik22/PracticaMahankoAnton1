package com.example.collegeschedule.ui.schedule

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.collegeschedule.data.dto.ScheduleByDateDto
import com.example.collegeschedule.data.repository.ScheduleRepository

@Composable
fun ScheduleScreen(
    repository: ScheduleRepository,
    groupName: String,
    modifier: Modifier = Modifier  // ← ЭТОТ ПАРАМЕТР ДОЛЖЕН БЫТЬ!
) {
    var schedule by remember { mutableStateOf<List<ScheduleByDateDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(groupName) {
        try {
            isLoading = true
            val start = "2026-03-19"
            val end = "2026-04-19"
            schedule = repository.loadSchedule(groupName, start, end)
        } catch (e: Exception) {
            error = "Ошибка загрузки: ${e.message}"
        } finally {
            isLoading = false
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),  // ← ИСПОЛЬЗУЕМ ПЕРЕДАННЫЙ MODIFIER
        contentAlignment = Alignment.Center
    ) {
        when {
            isLoading -> CircularProgressIndicator()
            error != null -> Text(text = error ?: "Неизвестная ошибка")
            schedule.isEmpty() -> Text("Нет расписания на эту неделю")
            else -> ScheduleList(data = schedule)
        }
    }
}