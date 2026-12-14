package com.example.studyflow

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import java.util.Locale

class MainActivity : ComponentActivity() {


    override fun attachBaseContext(newBase: Context) {
        Locale.setDefault(Locale.US)
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(Locale.US)
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        UserManager.init(applicationContext)

        setContent {
            val navController = rememberNavController()
            val context = LocalContext.current


            val startRoute = remember {
                if (UserManager.isLoggedIn()) "dashboard" else "login"
            }


            val goToTab: (String) -> Unit = { route ->
                navController.navigate(route) {
                    popUpTo("dashboard") { inclusive = false }
                    launchSingleTop = true
                }
            }
            val goToDashboard: () -> Unit = { goToTab("dashboard") }
            val goToMyTasks: () -> Unit = { goToTab("my_tasks") }
            val goToPomodoro: () -> Unit = { goToTab("pomodoro") }
            val goToProfile: () -> Unit = { goToTab("profile") }

            NavHost(navController = navController, startDestination = startRoute) {

                composable("login") {
                    LoginScreen(
                        onLoginClick = { email, password, rememberMe ->
                            if (UserManager.login(email, password, rememberMe)) {
                                navController.navigate("dashboard") {
                                    popUpTo("login") { inclusive = true }
                                }
                            } else {
                                Toast.makeText(
                                    context,
                                    "Invalid email or password",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        onForgotPasswordClick = {

                        },
                        onSignUpClick = { navController.navigate("signup") }
                    )
                }

                composable("signup") {
                    SignUpScreen(
                        onBackClick = { navController.popBackStack() },
                        onCreateAccountClick = { name, email, password ->
                            if (UserManager.register(name, email, password)) {
                                navController.navigate("dashboard") {
                                    popUpTo("login") { inclusive = true }
                                }
                            } else {
                                Toast.makeText(
                                    context,
                                    "This email is already registered",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        onLoginClick = { navController.popBackStack() }
                    )
                }

                composable("dashboard") {
                    DashboardScreen(
                        onViewAllClick = goToMyTasks,
                        onTaskClick = goToMyTasks,
                        onMyTasksClick = goToMyTasks,
                        onPomodoroClick = goToPomodoro,
                        onProfileClick = goToProfile
                    )
                }

                composable("my_tasks") {
                    MyTasksScreen(
                        onDashboardClick = goToDashboard,
                        onPomodoroClick = goToPomodoro,
                        onProfileClick = goToProfile
                    )
                }

                composable("pomodoro") {
                    PomodoroScreen(
                        onDashboardClick = goToDashboard,
                        onMyTasksClick = goToMyTasks,
                        onProfileClick = goToProfile
                    )
                }

                composable("profile") {
                    ProfileScreen(
                        onDashboardClick = goToDashboard,
                        onMyTasksClick = goToMyTasks,
                        onPomodoroClick = goToPomodoro,
                        onLogoutClick = {
                            UserManager.logout()
                            navController.navigate("login") {
                                popUpTo("dashboard") { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
}