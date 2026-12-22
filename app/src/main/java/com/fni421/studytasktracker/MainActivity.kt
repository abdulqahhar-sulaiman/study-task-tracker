package com.fni421.studytasktracker

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.fni421.studytasktracker.data.SettingsStore
import com.fni421.studytasktracker.data.Task
import com.fni421.studytasktracker.ui.AppNavGraph
import com.fni421.studytasktracker.ui.theme.StudyTaskTrackerTheme
import com.fni421.studytasktracker.util.EXTRA_TASKS_JSON
import com.fni421.studytasktracker.util.EXTRA_UPDATES_JSON
import com.fni421.studytasktracker.util.STATS_ACTIVITY
import com.fni421.studytasktracker.util.STATS_PACKAGE
import com.fni421.studytasktracker.util.parseUpdates
import com.fni421.studytasktracker.util.tasksToJson
import com.fni421.studytasktracker.viewmodel.TaskViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    // One ViewModel for the whole activity, shared by the screens and by the Flutter result.
    private val taskViewModel: TaskViewModel by viewModels()

    // Receives the result when the Study Stats Flutter app closes.
    private val statsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            applyUpdates(result.data?.getStringExtra(EXTRA_UPDATES_JSON))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val settings = SettingsStore(applicationContext)

        setContent {
            val darkMode by settings.darkMode.collectAsState(initial = isSystemInDarkTheme())
            val scope = rememberCoroutineScope()
            val navController = rememberNavController()

            StudyTaskTrackerTheme(darkTheme = darkMode) {
                Scaffold(
                    topBar = {
                        AppTopBar(
                            darkMode = darkMode,
                            onToggleTheme = { scope.launch { settings.setDarkMode(!darkMode) } },
                            onStatsClick = { openStats(taskViewModel.tasks.value) },
                            onAssistantClick = { navController.navigate("assistant") }
                        )
                    }
                ) { innerPadding ->
                    AppNavGraph(
                        navController = navController,
                        viewModel = taskViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    // Opens the Study Stats Flutter app and sends it the tasks.
    private fun openStats(tasks: List<Task>) {
        val intent = Intent().apply {
            setClassName(STATS_PACKAGE, STATS_ACTIVITY)
            putExtra(EXTRA_TASKS_JSON, tasksToJson(tasks))
        }
        try {
            statsLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Install the Study Stats app first", Toast.LENGTH_LONG).show()
        }
    }

    // Applies the done/not done changes made in the Flutter app.
    private fun applyUpdates(json: String?) {
        val updates = parseUpdates(json)
        if (updates.isEmpty()) return
        lifecycleScope.launch {
            updates.forEach { update ->
                val task = taskViewModel.getTask(update.id)
                if (task != null && task.isDone != update.isDone) {
                    taskViewModel.updateTask(task.copy(isDone = update.isDone))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    darkMode: Boolean,
    onToggleTheme: () -> Unit,
    onStatsClick: () -> Unit,
    onAssistantClick: () -> Unit
) {
    TopAppBar(
        title = { Text("Study Task Tracker") },
        actions = {
            TextButton(onClick = onStatsClick) { Text("Stats") }
            TextButton(onClick = onAssistantClick) { Text("Assistant") }
            Text("Dark mode")
            Switch(
                checked = darkMode,
                onCheckedChange = { onToggleTheme() },
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    )
}