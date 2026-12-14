package com.example.studyflow

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import java.util.Locale

private val PrimaryBlue = Color(0xFF1556C5)
private val RingLight = Color(0xFFD6E4FA)
private val RingBlue = Color(0xFF7BA7EE)
private val CardBorder = Color(0xFFE1E5EC)
private val TitleBlack = Color(0xFF111827)
private val SubtitleGray = Color(0xFF4B5563)
private val HintGray = Color(0xFF9AA1AD)
private val ModeGray = Color(0xFFF1F4FA)

@Composable
fun PomodoroScreen(
    onViewAllClick: () -> Unit = {},
    onDashboardClick: () -> Unit = {},
    onMyTasksClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    var showSettings by remember { mutableStateOf(false) }


    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(PomodoroStore.isRunning) {
        while (PomodoroStore.isRunning) {
            now = System.currentTimeMillis()
            PomodoroStore.finishIfDone(now)
            delay(200L)
        }
        now = System.currentTimeMillis()
    }

    val selectedMode = PomodoroStore.selectedMode
    val isRunning = PomodoroStore.isRunning
    val remainingMs = PomodoroStore.remainingMs(now)
    val totalMs = PomodoroStore.totalMs()


    val totalSeconds = ((remainingMs + 999) / 1000).toInt()
    val timeText = String.format(Locale.US, "%02d:%02d", totalSeconds / 60, totalSeconds % 60)

    val progress = if (totalMs > 0) {
        (remainingMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    if (showSettings) {
        SettingsDialog(onDismiss = { showSettings = false })
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            AppBottomBar(
                selectedIndex = 2,
                onDashboardClick = onDashboardClick,
                onMyTasksClick = onMyTasksClick,
                onPomodoroClick = {},
                onProfileClick = onProfileClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))


            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Pomodoro Timer",
                    modifier = Modifier.align(Alignment.Center),
                    color = TitleBlack,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = { showSettings = true },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(
                        Icons.Outlined.Settings,
                        contentDescription = "Settings",
                        tint = PrimaryBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))


            Box(
                modifier = Modifier.size(250.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 14.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val radius = diameter / 2
                    val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
                    val arcSize = Size(diameter, diameter)
                    val sweep = 360f * progress


                    drawArc(
                        color = RingLight,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth)
                    )


                    if (sweep > 0f) {
                        drawArc(
                            color = RingBlue,
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }


                    val angle = Math.toRadians((-90f + sweep).toDouble())
                    val dotCenter = Offset(
                        x = size.width / 2 + radius * cos(angle).toFloat(),
                        y = size.height / 2 + radius * sin(angle).toFloat()
                    )
                    drawCircle(
                        color = PrimaryBlue,
                        radius = 11.dp.toPx(),
                        center = dotCenter
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.Alarm,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = timeText,
                        color = TitleBlack,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = selectedMode.caption,
                        color = SubtitleGray,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PomodoroMode.values().forEach { mode ->
                    ModeCard(
                        mode = mode,
                        minutes = PomodoroStore.minutesFor(mode),
                        selected = selectedMode == mode,
                        modifier = Modifier.weight(1f),
                        onClick = { PomodoroStore.setMode(mode) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))


            Button(
                onClick = {
                    val current = System.currentTimeMillis()
                    if (isRunning) PomodoroStore.pause(current)
                    else PomodoroStore.start(current)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Outlined.Pause
                    else Icons.Outlined.PlayArrow,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = if (isRunning) "Pause" else "Start",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Study Sessions",
                    color = TitleBlack,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "View All",
                    color = PrimaryBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onViewAllClick() }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))


            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column {
                    val sessions = PomodoroStore.sessions
                    sessions.forEachIndexed { index, session ->
                        SessionRow(session)
                        if (index != sessions.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(CardBorder)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}



private fun parseMinutes(text: String): Int? {
    val value = text.toIntOrNull() ?: return null
    return if (value in 1..180) value else null
}

@Composable
private fun SettingsDialog(onDismiss: () -> Unit) {
    var sessionName by remember { mutableStateOf("") }
    var focusText by remember { mutableStateOf(PomodoroStore.focusMinutes.toString()) }
    var shortText by remember { mutableStateOf(PomodoroStore.shortBreakMinutes.toString()) }
    var longText by remember { mutableStateOf(PomodoroStore.longBreakMinutes.toString()) }
    var showErrors by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = "Timer Settings",
                color = TitleBlack,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = sessionName,
                    onValueChange = { sessionName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Session name (optional)") },
                    placeholder = { Text("e.g. Math Revision", color = HintGray) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = settingsFieldColors()
                )

                Spacer(modifier = Modifier.height(12.dp))

                MinutesField(
                    label = "Focus (minutes)",
                    value = focusText,
                    onValueChange = { focusText = it },
                    showErrors = showErrors
                )
                Spacer(modifier = Modifier.height(4.dp))
                MinutesField(
                    label = "Short break (minutes)",
                    value = shortText,
                    onValueChange = { shortText = it },
                    showErrors = showErrors
                )
                Spacer(modifier = Modifier.height(4.dp))
                MinutesField(
                    label = "Long break (minutes)",
                    value = longText,
                    onValueChange = { longText = it },
                    showErrors = showErrors
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    showErrors = true
                    val focus = parseMinutes(focusText)
                    val short = parseMinutes(shortText)
                    val long = parseMinutes(longText)

                    if (focus != null && short != null && long != null) {
                        PomodoroStore.updateSettings(focus, short, long)
                        if (sessionName.isNotBlank()) {
                            PomodoroStore.addSession(sessionName.trim())
                        }
                        onDismiss()
                    }
                }
            ) {
                Text("Save", color = PrimaryBlue, fontWeight = FontWeight.Bold)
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
private fun MinutesField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    showErrors: Boolean
) {
    val hasError = showErrors && parseMinutes(value) == null

    OutlinedTextField(
        value = value,
        onValueChange = { input ->

            if (input.length <= 3 && input.all { it.isDigit() }) {
                onValueChange(input)
            }
        },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        isError = hasError,
        supportingText = {
            if (hasError) Text("Enter a number from 1 to 180")
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        colors = settingsFieldColors()
    )
}

@Composable
private fun settingsFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PrimaryBlue,
    unfocusedBorderColor = CardBorder,
    cursorColor = PrimaryBlue
)


@Composable
private fun ModeCard(
    mode: PomodoroMode,
    minutes: Int,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) PrimaryBlue else ModeGray)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = mode.label,
                color = if (selected) Color.White else TitleBlack,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$minutes min",
                color = if (selected) Color.White else SubtitleGray,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun SessionRow(session: StudySession) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = session.name,
            modifier = Modifier.weight(1.5f),
            color = TitleBlack,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = session.duration,
            modifier = Modifier.weight(0.7f),
            color = TitleBlack,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = session.date,
            modifier = Modifier.weight(1.2f),
            color = SubtitleGray,
            fontSize = 12.sp,
            textAlign = TextAlign.End
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
fun PomodoroScreenPreview() {
    PomodoroScreen()
}