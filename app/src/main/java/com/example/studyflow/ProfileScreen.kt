package com.example.studyflow

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val PrimaryBlue = Color(0xFF1556C5)
private val CardBorder = Color(0xFFE1E5EC)
private val TitleBlack = Color(0xFF111827)
private val SubtitleGray = Color(0xFF4B5563)
private val IconGray = Color(0xFF5F6673)
private val LightBlue = Color(0xFFEAF1FD)
private val AvatarBlue = Color(0xFFE3EDFC)
private val LogoutRed = Color(0xFFD93025)


private val previewUser = UserAccount("student@example.com", "123456", "Student", 0L)



private fun startOfDay(millis: Long, plusDays: Int = 0): Long {
    val c = Calendar.getInstance(Locale.US)
    c.timeInMillis = millis
    c.set(Calendar.HOUR_OF_DAY, 0)
    c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    c.add(Calendar.DAY_OF_YEAR, plusDays)
    return c.timeInMillis
}

private fun formatMillis(millis: Long, pattern: String): String =
    SimpleDateFormat(pattern, Locale.US).format(Date(millis))

@Composable
fun ProfileScreen(
    onDashboardClick: () -> Unit = {},
    onMyTasksClick: () -> Unit = {},
    onPomodoroClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val user = UserManager.currentUser ?: previewUser

    var showEditDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }


    val now = System.currentTimeMillis()
    val todayStart = startOfDay(now)
    val tomorrowStart = startOfDay(now, 1)
    val weekStart = startOfDay(now, -6)

    val dailyTasks = TaskStore.completedBetween(todayStart, tomorrowStart)
    val dailyMinutes = PomodoroStore.studyMinutesBetween(todayStart, tomorrowStart)
    val weeklyTasks = TaskStore.completedBetween(weekStart, tomorrowStart)
    val weeklyMinutes = PomodoroStore.studyMinutesBetween(weekStart, tomorrowStart)


    if (showEditDialog) {
        EditNameDialog(
            currentName = user.name,
            onDismiss = { showEditDialog = false },
            onSave = { newName ->
                UserManager.updateName(newName)
                showEditDialog = false
                Toast.makeText(context, "Profile updated", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showPasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showPasswordDialog = false },
            onChanged = {
                showPasswordDialog = false
                Toast.makeText(context, "Password updated", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Log out?",
                    color = TitleBlack,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "You will need to log in again to access your tasks.",
                    color = SubtitleGray,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirm = false
                        onLogoutClick()
                    }
                ) {
                    Text("Log Out", color = LogoutRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text("Cancel", color = SubtitleGray)
                }
            }
        )
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            AppBottomBar(
                selectedIndex = 3,
                onDashboardClick = onDashboardClick,
                onMyTasksClick = onMyTasksClick,
                onPomodoroClick = onPomodoroClick,
                onProfileClick = {}
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))


            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Profile",
                    color = TitleBlack,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))


            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .background(AvatarBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.name.trim().firstOrNull()?.uppercase() ?: "?",
                            color = PrimaryBlue,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.name,
                            color = TitleBlack,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = user.email,
                            color = TitleBlack,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Member since ${formatMillis(user.memberSince, "MMM d, yyyy")}",
                            color = SubtitleGray,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier.height(38.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFFB8CCF2)),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = LightBlue),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                tint = PrimaryBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Edit Profile",
                                color = PrimaryBlue,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))


            SectionHeader(
                title = "Daily Achievements",
                trailing = "Today, ${formatMillis(now, "MMM d, yyyy")}"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AchievementCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.CheckCircle,
                    value = statValue(dailyTasks.toString()),
                    label = "Tasks Completed"
                )
                AchievementCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Schedule,
                    value = statValue(dailyMinutes.toString(), " min"),
                    label = "Study Time"
                )
            }

            Spacer(modifier = Modifier.height(20.dp))


            SectionHeader(
                title = "Weekly Achievements",
                trailing = "${formatMillis(weekStart, "MMM d")} - ${formatMillis(now, "MMM d, yyyy")}"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AchievementCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.BarChart,
                    value = statValue(weeklyTasks.toString()),
                    label = "Tasks Completed"
                )
                AchievementCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Schedule,
                    value = statValue(
                        (weeklyMinutes / 60).toString(), "h ",
                        (weeklyMinutes % 60).toString(), "m"
                    ),
                    label = "Total Study Time"
                )
            }

            Spacer(modifier = Modifier.height(20.dp))


            Text(
                text = "Account Information",
                color = TitleBlack,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column {
                    AccountRow(
                        icon = Icons.Outlined.Person,
                        label = "Full Name",
                        value = user.name
                    )
                    RowDivider()
                    AccountRow(
                        icon = Icons.Outlined.Email,
                        label = "Email",
                        value = user.email
                    )
                    RowDivider()
                    AccountRow(
                        icon = Icons.Outlined.Security,
                        label = "Password",
                        value = "\u2022".repeat(user.password.length.coerceAtMost(14)),
                        showChevron = true,
                        onClick = { showPasswordDialog = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))


            OutlinedButton(
                onClick = { showLogoutConfirm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, LogoutRed.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LogoutRed)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = null,
                    tint = LogoutRed
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Log Out",
                    color = LogoutRed,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}


@Composable
private fun EditNameDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = "Edit Profile",
                color = TitleBlack,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 40) name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Full name") },
                    singleLine = true,
                    isError = showError && name.isBlank(),
                    supportingText = {
                        if (showError && name.isBlank()) Text("Please enter your full name")
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = dialogFieldColors()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your email is your account ID and can't be changed.",
                    color = SubtitleGray,
                    fontSize = 12.sp
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    showError = true
                    if (name.isNotBlank()) onSave(name.trim())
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
private fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onChanged: () -> Unit
) {
    var current by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showErrors by remember { mutableStateOf(false) }

    val currentError: String? = when {
        current.isBlank() -> "Please enter your current password"
        current != (UserManager.currentUser?.password ?: "") -> "Current password is incorrect"
        else -> null
    }
    val newError: String? = when {
        newPass.length < 6 -> "Password must be at least 6 characters"
        newPass == current -> "New password must be different"
        else -> null
    }
    val confirmError: String? =
        if (confirm != newPass) "Passwords do not match" else null

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = "Change Password",
                color = TitleBlack,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                PasswordInput(
                    label = "Current password",
                    value = current,
                    onValueChange = { current = it },
                    error = if (showErrors) currentError else null
                )
                Spacer(modifier = Modifier.height(4.dp))
                PasswordInput(
                    label = "New password",
                    value = newPass,
                    onValueChange = { newPass = it },
                    error = if (showErrors) newError else null
                )
                Spacer(modifier = Modifier.height(4.dp))
                PasswordInput(
                    label = "Confirm new password",
                    value = confirm,
                    onValueChange = { confirm = it },
                    error = if (showErrors) confirmError else null
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    showErrors = true
                    if (currentError == null && newError == null && confirmError == null) {
                        if (UserManager.changePassword(current, newPass)) onChanged()
                    }
                }
            ) {
                Text("Update", color = PrimaryBlue, fontWeight = FontWeight.Bold)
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
private fun PasswordInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        isError = error != null,
        supportingText = { if (error != null) Text(error) },
        shape = RoundedCornerShape(12.dp),
        colors = dialogFieldColors()
    )
}

@Composable
private fun dialogFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PrimaryBlue,
    unfocusedBorderColor = CardBorder,
    cursorColor = PrimaryBlue
)


private fun statValue(vararg parts: String): AnnotatedString = buildAnnotatedString {
    parts.forEachIndexed { index, part ->
        if (index % 2 == 0) {
            withStyle(SpanStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold)) {
                append(part)
            }
        } else {
            withStyle(SpanStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium)) {
                append(part)
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, trailing: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = TitleBlack,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = trailing,
            color = SubtitleGray,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun AchievementCard(
    modifier: Modifier,
    icon: ImageVector,
    value: AnnotatedString,
    label: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(LightBlue, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = value,
                    color = TitleBlack,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                color = SubtitleGray,
                fontSize = 12.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AccountRow(
    icon: ImageVector,
    label: String,
    value: String,
    showChevron: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = IconGray,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            modifier = Modifier.width(88.dp),
            color = TitleBlack,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            color = SubtitleGray,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = IconGray
            )
        }
    }
}

@Composable
private fun RowDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(CardBorder)
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
fun ProfileScreenPreview() {
    ProfileScreen()
}