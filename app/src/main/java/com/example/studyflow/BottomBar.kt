package com.example.studyflow

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

private val PrimaryBlue = Color(0xFF1556C5)
private val IconGray = Color(0xFF5F6673)


@Composable
fun AppBottomBar(
    selectedIndex: Int,
    onDashboardClick: () -> Unit,
    onMyTasksClick: () -> Unit,
    onPomodoroClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val items = listOf(
        Triple("Dashboard", Icons.Outlined.Home, onDashboardClick),
        Triple("My Tasks", Icons.Outlined.Checklist, onMyTasksClick),
        Triple("Pomodoro", Icons.Outlined.Timer, onPomodoroClick),
        Triple("Profile", Icons.Outlined.Person, onProfileClick)
    )

    NavigationBar(containerColor = Color.White) {
        items.forEachIndexed { index, (label, icon, onClick) ->
            NavigationBarItem(
                selected = selectedIndex == index,
                onClick = onClick,
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryBlue,
                    selectedTextColor = PrimaryBlue,
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = IconGray,
                    unselectedTextColor = IconGray
                )
            )
        }
    }
}