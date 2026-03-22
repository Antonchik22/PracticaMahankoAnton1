package com.example.collegeschedule

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.example.collegeschedule.data.api.ScheduleApi
import com.example.collegeschedule.data.dto.GroupDto
import com.example.collegeschedule.data.local.FavoritesManager
import com.example.collegeschedule.data.repository.ScheduleRepository
import com.example.collegeschedule.ui.schedule.FavoritesScreen
import com.example.collegeschedule.ui.schedule.GroupSelectionScreen
import com.example.collegeschedule.ui.schedule.ScheduleScreen
import com.example.collegeschedule.ui.theme.CollegeScheduleTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CollegeScheduleTheme {
                CollegeScheduleApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun CollegeScheduleApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }
    var selectedGroup by rememberSaveable { mutableStateOf<GroupDto?>(null) }
    var showGroupSelector by remember { mutableStateOf(false) }
    var allGroups by remember { mutableStateOf<List<GroupDto>>(emptyList()) }
    var isLoadingGroups by remember { mutableStateOf(false) }
    var groupsError by remember { mutableStateOf<String?>(null) }

    val retrofit = remember {
        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:5269/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api = remember { retrofit.create(ScheduleApi::class.java) }
    val repository = remember { ScheduleRepository(api) }
    val context = LocalContext.current
    val favoritesManager = remember { FavoritesManager(context) }

    fun loadGroups() {
        CoroutineScope(Dispatchers.IO).launch {
            isLoadingGroups = true
            try {
                allGroups = repository.getAllGroups()
                groupsError = null
            } catch (e: Exception) {
                groupsError = "Ошибка загрузки: ${e.message}"
            } finally {
                isLoadingGroups = false
            }
        }
    }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach { destination ->
                item(
                    icon = { Icon(destination.icon, contentDescription = destination.label) },
                    label = { Text(destination.label) },
                    selected = destination == currentDestination,
                    onClick = { currentDestination = destination }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            when (currentDestination) {
                AppDestinations.HOME -> {
                    if (selectedGroup == null) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Добро пожаловать!",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Выберите группу для просмотра расписания",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = {
                                    loadGroups()
                                    showGroupSelector = true
                                },
                                modifier = Modifier.fillMaxWidth(0.8f)
                            ) {
                                Text("Выбрать группу")
                            }

                            if (isLoadingGroups) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("Загрузка групп...")
                            }

                            groupsError?.let { error ->
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = error,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    } else {
                        ScheduleScreen(
                            repository = repository,
                            groupName = selectedGroup!!.groupName,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }

                AppDestinations.FAVORITES ->
                    FavoritesScreen(
                        favoritesManager = favoritesManager,
                        onGroupSelected = { group ->
                            selectedGroup = group
                            currentDestination = AppDestinations.HOME
                        },
                        modifier = Modifier.padding(innerPadding)
                    )

                AppDestinations.PROFILE -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Профиль",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        if (selectedGroup != null) {
                            val group = selectedGroup!!

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "Текущая группа",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = group.groupName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = group.department,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = "${group.course} курс",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            val isFavorite = favoritesManager.isFavorite(group.groupId)

                            Button(
                                onClick = {
                                    if (isFavorite) {
                                        favoritesManager.removeFavorite(group)
                                    } else {
                                        favoritesManager.addFavorite(group)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    if (isFavorite) Icons.Default.Favorite else Icons.Default.Favorite,
                                    contentDescription = null,
                                    modifier = Modifier.width(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isFavorite) "Удалить из избранного" else "Добавить в избранное")
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = { selectedGroup = null },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Сменить группу")
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Группа не выбрана",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Перейдите на главный экран и выберите группу",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGroupSelector) {
        GroupSelectionScreen(
            groups = allGroups,
            onGroupSelected = { group ->
                selectedGroup = group
                showGroupSelector = false
            },
            onDismiss = { showGroupSelector = false }
        )
    }
}

enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    HOME("Главная", Icons.Default.Home),
    FAVORITES("Избранное", Icons.Default.Favorite),
    PROFILE("Профиль", Icons.Default.AccountBox);
}