package com.example.studyflow

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val PrimaryBlue = Color(0xFF1556C5)
private val CardBorder = Color(0xFFE1E5EC)
private val TitleBlack = Color(0xFF111827)
private val SubtitleGray = Color(0xFF4B5563)
private val HintGray = Color(0xFF9AA1AD)
private val IconGray = Color(0xFF5F6673)
private val LightBlue = Color(0xFFEAF1FD)
private val LightGreen = Color(0xFFE3F5E9)
private val GreenText = Color(0xFF2E9E57)
private val TabGray = Color(0xFFF3F5F9)
private val SearchGray = Color(0xFFEFF2F7)
private val DeleteRed = Color(0xFFD93025)

private enum class TaskFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    COMPLETED("Completed")
}

private val categories = listOf("Assignment", "Project", "Report", "Quiz")

private fun dateFormatter(): SimpleDateFormat {
    val formatter = SimpleDateFormat("MMM d, yyyy", Locale.US)
    formatter.timeZone = TimeZone.getTimeZone("UTC")
    return formatter
}


private fun formatDate(millis: Long): String = dateFormatter().format(Date(millis))


private fun parseDate(text: String): Long? =
    try {
        dateFormatter().parse(text)?.time
    } catch (e: Exception) {
        null
    }

@Composable
fun MyTasksScreen(
    onDashboardClick: () -> Unit = {},
    onPomodoroClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    var selectedFilter by remember { mutableStateOf(TaskFilter.ALL) }
    var query by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskItem?>(null) }


    val visibleTasks = TaskStore.tasks.filter { task ->
        val matchesFilter = when (selectedFilter) {
            TaskFilter.ALL -> true
            TaskFilter.PENDING -> !task.completed
            TaskFilter.COMPLETED -> task.completed
        }
        val matchesSearch = query.isBlank() ||
                task.title.contains(query.trim(), ignoreCase = true)
        matchesFilter && matchesSearch
    }


    if (showAddDialog) {
        TaskFormDialog(
            task = null,
            onDismiss = { showAddDialog = false },
            onSave = { title, category, dueDate ->
                TaskStore.addTask(title, category, dueDate)
                showAddDialog = false
            }
        )
    }


    editingTask?.let { task ->
        TaskFormDialog(
            task = task,
            onDismiss = { editingTask = null },
            onSave = { title, category, dueDate ->
                TaskStore.updateTask(task.id, title, category, dueDate)
                editingTask = null
            },
            onDelete = {
                TaskStore.deleteTask(task.id)
                editingTask = null
            }
        )
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            AppBottomBar(
                selectedIndex = 1,
                onDashboardClick = onDashboardClick,
                onMyTasksClick = {},
                onPomodoroClick = onPomodoroClick,
                onProfileClick = onProfileClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))


            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "My Tasks",
                    modifier = Modifier.align(Alignment.Center),
                    color = TitleBlack,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add task", tint = PrimaryBlue)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TaskFilter.values().forEach { filter ->
                    FilterTab(
                        label = filter.label,
                        selected = selectedFilter == filter,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedFilter = filter }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))


            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search tasks...", color = HintGray) },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = IconGray)
                },
                trailingIcon = {
                    Icon(Icons.Outlined.Tune, contentDescription = null, tint = IconGray)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = SearchGray,
                    unfocusedContainerColor = SearchGray,
                    cursorColor = PrimaryBlue
                )
            )

            Spacer(modifier = Modifier.height(16.dp))


            if (visibleTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No tasks found",
                        color = SubtitleGray,
                        fontSize = 15.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(visibleTasks, key = { it.id }) { task ->
                        TaskCard(
                            task = task,
                            onCheckedChange = { TaskStore.toggle(task.id) },
                            onMoreClick = { editingTask = task }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(8.dp)) }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskFormDialog(
    task: TaskItem?,
    onDismiss: () -> Unit,
    onSave: (title: String, category: String, dueDate: String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val isEdit = task != null

    var title by remember { mutableStateOf(task?.title ?: "") }
    var category by remember { mutableStateOf(task?.category ?: categories.first()) }
    var dueDate by remember { mutableStateOf(task?.dueDate ?: "") }
    var showErrors by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }


    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Delete task?",
                    color = TitleBlack,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "\"${task?.title ?: ""}\" will be permanently deleted.",
                    color = SubtitleGray,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete?.invoke()
                    }
                ) {
                    Text("Delete", color = DeleteRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = SubtitleGray)
                }
            }
        )
    }


    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = parseDate(dueDate)
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dueDate = formatDate(millis)
                        }
                        showDatePicker = false
                    },
                    enabled = datePickerState.selectedDateMillis != null
                ) {
                    Text("OK", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = SubtitleGray)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = Color.White)
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = Color.White,
                    selectedDayContainerColor = PrimaryBlue,
                    todayDateBorderColor = PrimaryBlue,
                    todayContentColor = PrimaryBlue
                )
            )
        }
    }


    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = if (isEdit) "Edit Task" else "Add New Task",
                color = TitleBlack,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Task title") },
                    singleLine = true,
                    isError = showErrors && title.isBlank(),
                    supportingText = {
                        if (showErrors && title.isBlank()) Text("Please enter a title")
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = dialogFieldColors()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Category",
                    color = TitleBlack,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { item ->
                        CategoryChip(
                            label = item,
                            selected = category == item,
                            onClick = { category = item }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))


                Box {
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Due date") },
                        placeholder = { Text("Select a date", color = HintGray) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = "Pick date",
                                tint = PrimaryBlue
                            )
                        },
                        singleLine = true,
                        isError = showErrors && dueDate.isBlank(),
                        supportingText = {
                            if (showErrors && dueDate.isBlank()) Text("Please select a due date")
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = dialogFieldColors()
                    )

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { showDatePicker = true }
                    )
                }


                if (isEdit && onDelete != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = null,
                            tint = DeleteRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "Delete task",
                            color = DeleteRed,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    showErrors = true
                    if (title.isNotBlank() && dueDate.isNotBlank()) {
                        onSave(title.trim(), category, dueDate)
                    }
                }
            ) {
                Text(
                    text = if (isEdit) "Save" else "Add",
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SubtitleGray)
            }
        }
    )
}

@Composable
private fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) PrimaryBlue else TabGray)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else TitleBlack,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun dialogFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PrimaryBlue,
    unfocusedBorderColor = CardBorder,
    cursorColor = PrimaryBlue
)

@Composable
private fun FilterTab(
    label: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) LightBlue else TabGray)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) PrimaryBlue else TitleBlack,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(PrimaryBlue)
            )
        }
    }
}

@Composable
private fun TaskCard(
    task: TaskItem,
    onCheckedChange: () -> Unit,
    onMoreClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = task.completed,
                onCheckedChange = { onCheckedChange() },
                colors = CheckboxDefaults.colors(checkedColor = PrimaryBlue)
            )

            Column(modifier = Modifier.weight(1f).padding(top = 10.dp)) {
                Text(
                    text = task.title,
                    color = TitleBlack,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = task.category, color = SubtitleGray, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = TitleBlack,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(text = task.dueDate, color = TitleBlack, fontSize = 13.sp)
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onMoreClick) {
                    Icon(
                        Icons.Filled.MoreHoriz,
                        contentDescription = "Edit or delete task",
                        tint = TitleBlack
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                StatusChip(completed = task.completed)
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun StatusChip(completed: Boolean) {
    Box(
        modifier = Modifier
            .padding(end = 8.dp)
            .background(
                if (completed) LightGreen else LightBlue,
                RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = if (completed) "Completed" else "Pending",
            color = if (completed) GreenText else PrimaryBlue,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
fun MyTasksScreenPreview() {
    MyTasksScreen()
}