package com.ganz.mcfitcompanion

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.content.SharedPreferences
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.ganz.mcfitcompanion.data.McFitSchedule
import com.ganz.mcfitcompanion.data.WorkoutDay
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.snapshots.SnapshotStateList

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppUI()
        }
    }
}

val gson = Gson()

@Composable
fun DayCard(day: WorkoutDay, gson: Gson, onEdit: () -> Unit = {}, onDelete: () -> Unit = {}) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = context.getSharedPreferences("mcfit_prefs", 0)
    val key = "completed_${day.title}"
    val completedInit = remember {
        val json = prefs.getString(key, null)
        if (json != null) gson.fromJson(json, BooleanArray::class.java).toList() else List(day.exercises.size) { false }
    }
    val completed = remember { mutableStateListOf<Boolean>().apply { addAll(completedInit) } }
    LaunchedEffect(completed) {
        prefs.edit().putString(key, gson.toJson(completed.toBooleanArray())).apply()
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(day.color)),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = day.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Day", tint = Color.White)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Day", tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            day.exercises.forEachIndexed { idx, ex ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = completed.getOrNull(idx) ?: false,
                        onCheckedChange = { checked ->
                            if (idx < completed.size) completed[idx] = checked
                        },
                        colors = CheckboxDefaults.colors(checkedColor = Color.White, uncheckedColor = Color.White)
                    )
                    Text(
                        text = ex,
                        fontSize = 16.sp,
                        color = Color.White,
                        fontWeight = if (completed.getOrNull(idx) == true) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WorkoutDayDialog(
    title: String,
    dayTitle: String,
    onDayTitleChange: (String) -> Unit,
    exercises: List<String>,
    exerciseText: String,
    onExerciseTextChange: (String) -> Unit,
    onAddExercise: () -> Unit,
    onRemoveExercise: (Int) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    errorText: String = ""
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = onConfirm) { Text("Save") }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancel") }
        },
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = dayTitle,
                    onValueChange = onDayTitleChange,
                    label = { Text("Day Title") }
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = exerciseText,
                    onValueChange = onExerciseTextChange,
                    label = { Text("Add Exercise") },
                    trailingIcon = {
                        IconButton(onClick = onAddExercise) {
                            Text("+")
                        }
                    }
                )
                Spacer(Modifier.height(8.dp))
                Text("Exercises:")
                exercises.forEachIndexed { idx, ex ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("• $ex")
                        Spacer(Modifier.width(8.dp))
                        IconButton(onClick = { onRemoveExercise(idx) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove Exercise")
                        }
                    }
                }
                if (errorText.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(errorText, color = Color.Red)
                }
            }
        }
    )
}

@Composable
fun CalendarScreen(
    days: List<WorkoutDay>,
    onDayClick: (Int) -> Unit,
    onEditClick: (Int) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        days.forEachIndexed { idx, day ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(day.color), shape = MaterialTheme.shapes.medium)
                        .clickable { onDayClick(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            day.title.contains("Push", true) -> "Push"
                            day.title.contains("Pull", true) -> "Pull"
                            day.title.contains("Mobility", true) -> "Mobility"
                            day.title.contains("Rest", true) -> "Rest"
                            day.title.contains("Leg", true) -> "Leg"
                            else -> day.title
                        },
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = { onEditClick(idx) }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Day", tint = Color.Gray)
                }
                Text(text = dayOfWeekLabel(idx), fontSize = 12.sp)
            }
        }
    }
}

fun dayOfWeekLabel(idx: Int): String =
    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").getOrElse(idx) { "" }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppUI() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = context.getSharedPreferences("mcfit_prefs", 0)
    val initialDays = remember {
        val json = prefs.getString("workout_days", null)
        if (json != null) {
            val type = object : TypeToken<List<WorkoutDay>>() {}.type
            gson.fromJson<List<WorkoutDay>>(json, type)
        } else {
            McFitSchedule.week.values.toList()
        }
    }
    val workoutDays = remember { mutableStateListOf<WorkoutDay>().apply { addAll(initialDays) } }
    var selectedDayIdx by remember { mutableStateOf<Int?>(null) }
    var editDayIdx by remember { mutableStateOf<Int?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var newTerm by remember { mutableStateOf("") }

    // Dialog state
    var showAddDialog by remember { mutableStateOf(false) }
    var showWorkoutDayDialog by remember { mutableStateOf(false) }
    var editIndex by remember { mutableStateOf(-1) }
    var newDayTitle by remember { mutableStateOf("") }
    var newDayColor by remember { mutableStateOf(0xFFE0E0E0) }
    var newExercises by remember { mutableStateOf(listOf<String>()) }
    var newExerciseText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }

    // Notification permission launcher
    val requestNotifPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        // you can show a toast/snackbar if needed
    }

    // Ask permission on Android 13+
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestNotifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        // Schedule daily 08:00 reminder
        WorkoutNotificationWorker.scheduleDaily(context, 8, 0)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("McFit Companion") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Text("+")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            CalendarScreen(
                days = workoutDays,
                onDayClick = { idx -> selectedDayIdx = idx },
                onEditClick = { idx ->
                    editDayIdx = idx
                    newTerm = workoutDays[idx].title
                    showEditDialog = true
                }
            )
            if (selectedDayIdx != null) {
                AlertDialog(
                    onDismissRequest = { selectedDayIdx = null },
                    confirmButton = {
                        Button(onClick = { selectedDayIdx = null }) { Text("Close") }
                    },
                    title = { Text(workoutDays[selectedDayIdx!!].title) },
                    text = {
                        Column {
                            workoutDays[selectedDayIdx!!].exercises.forEach {
                                Text("• $it")
                            }
                        }
                    }
                )
            }
            if (showEditDialog && editDayIdx != null) {
                AlertDialog(
                    onDismissRequest = { showEditDialog = false },
                    confirmButton = {
                        Button(onClick = {
                            workoutDays[editDayIdx!!] = workoutDays[editDayIdx!!].copy(title = newTerm)
                            showEditDialog = false
                        }) { Text("Save") }
                    },
                    dismissButton = {
                        Button(onClick = { showEditDialog = false }) { Text("Cancel") }
                    },
                    title = { Text("Edit Day Term") },
                    text = {
                        Column {
                            OutlinedTextField(
                                value = newTerm,
                                onValueChange = { newTerm = it },
                                label = { Text("Term (Push, Pull, Mobility, Rest, Leg)") }
                            )
                        }
                    }
                )
            }
            if (showAddDialog) {
                WorkoutDayDialog(
                    title = "Add Workout Day",
                    dayTitle = newDayTitle,
                    onDayTitleChange = { newDayTitle = it },
                    exercises = newExercises,
                    exerciseText = newExerciseText,
                    onExerciseTextChange = { newExerciseText = it },
                    onAddExercise = {
                        if (newExerciseText.isNotBlank()) {
                            newExercises = newExercises + newExerciseText
                            newExerciseText = ""
                        }
                    },
                    onRemoveExercise = { idx: Int ->
                        newExercises = newExercises.filterIndexed { i, _ -> i != idx }
                    },
                    onConfirm = {
                        errorText = ""
                        if (newDayTitle.isBlank()) {
                            errorText = "Day title cannot be empty."
                        } else if (workoutDays.any { it.title == newDayTitle }) {
                            errorText = "Day title must be unique."
                        } else if (newExercises.isEmpty()) {
                            errorText = "Add at least one exercise."
                        } else {
                            workoutDays.add(WorkoutDay(newDayTitle, newDayColor, newExercises))
                            showAddDialog = false
                            newDayTitle = ""
                            newDayColor = 0xFFE0E0E0
                            newExercises = listOf()
                        }
                    },
                    onDismiss = { showAddDialog = false },
                    errorText = errorText
                )
            }
        }
    }

    // Save workout days to SharedPreferences whenever changed
    LaunchedEffect(workoutDays) {
        prefs.edit().putString("workout_days", gson.toJson(workoutDays)).apply()
    }
}
