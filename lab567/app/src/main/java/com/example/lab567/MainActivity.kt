package com.example.lab567

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {

    companion object {
        private const val TAG = "MainActivityLifecycle"
    }

    private lateinit var dbHandler: DatabaseHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i(TAG, "MainActivity -> onCreate")
        dbHandler = DatabaseHandler(this)
        enableEdgeToEdge()

        setContent {
            MainAppContent(
                dbHandler = dbHandler,
                onFinishApp = { finish() }
            )
        }
    }

    override fun onStart() {
        super.onStart()
        Log.i(TAG, "MainActivity -> onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.i(TAG, "MainActivity -> onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.i(TAG, "MainActivity -> onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.i(TAG, "MainActivity -> onStop")
    }

    override fun onRestart() {
        super.onRestart()
        Log.i(TAG, "MainActivity -> onRestart")
    }

    override fun onDestroy() {
        Log.i(TAG, "MainActivity -> onDestroy")
        dbHandler.close()
        super.onDestroy()
    }
}

@Composable
private fun MainAppContent(
    dbHandler: DatabaseHandler,
    onFinishApp: () -> Unit
) {
    val context = LocalContext.current

    var currentScreen by rememberSaveable { mutableStateOf(Screen.WELCOME) }
    var currentUser by remember { mutableStateOf<User?>(null) }
    var selectedProfileUser by remember { mutableStateOf<User?>(null) }
    var allUsers by remember { mutableStateOf<List<User>>(emptyList()) }
    var authLogsText by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var simulateDbDelay by rememberSaveable { mutableStateOf(false) }
    var isDarkTheme by rememberSaveable { mutableStateOf(ThemePrefs.isDarkTheme(context)) }

    val colorScheme = if (isDarkTheme) darkColorScheme() else lightColorScheme()

    MaterialTheme(colorScheme = colorScheme) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentScreen) {
                    Screen.WELCOME -> {
                        WelcomeScreen(
                            isLoading = isLoading,
                            isDarkTheme = isDarkTheme,
                            onToggleGuestTheme = { dark ->
                                isDarkTheme = dark
                                ThemePrefs.setDarkTheme(context, dark)
                            },
                            onLoginClick = { login, pass ->
                                if (login.isBlank() || pass.isBlank()) {
                                    Toast.makeText(context, "Введите логин и пароль", Toast.LENGTH_SHORT).show()
                                    return@WelcomeScreen
                                }
                                isLoading = true
                                AsyncExecutor.runDbTask(
                                    simulateDelay = simulateDbDelay,
                                    task = {
                                        val user = dbHandler.loginUser(login, pass)
                                        if (user != null) {
                                            FileStorage.appendAuthLog(context, user.login, user.isAdmin)
                                        }
                                        user
                                    },
                                    onResult = { user ->
                                        isLoading = false
                                        if (user != null) {
                                            currentUser = user
                                            isDarkTheme = user.isDarkTheme
                                            currentScreen = Screen.MENU
                                        } else {
                                            Toast.makeText(context, "Неверный логин или пароль", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                            },
                            onRegisterNavigate = {
                                currentScreen = Screen.REGISTER
                            },
                            onExitClick = onFinishApp
                        )
                    }

                    Screen.REGISTER -> {
                        RegisterScreen(
                            isLoading = isLoading,
                            onRegisterSubmit = { login, pass, fullName, birthDate, gender, bitmap ->
                                isLoading = true
                                AsyncExecutor.runDbTask(
                                    simulateDelay = simulateDbDelay,
                                    task = {
                                        val avatarPath = bitmap?.let {
                                            FileStorage.saveAvatarBitmap(context, it)
                                        }
                                        val newUser = User(
                                            login = login,
                                            pass = pass,
                                            fullName = fullName,
                                            birthDate = birthDate,
                                            gender = gender,
                                            avatarPath = avatarPath,
                                            isDarkTheme = isDarkTheme
                                        )
                                        dbHandler.registerUser(newUser)
                                    },
                                    onResult = { rowId ->
                                        isLoading = false
                                        if (rowId != -1L) {
                                            Toast.makeText(context, "Регистрация успешна!", Toast.LENGTH_SHORT).show()
                                            currentScreen = Screen.WELCOME
                                        } else {
                                            Toast.makeText(context, "Ошибка: логин уже занят", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                            },
                            onBack = {
                                currentScreen = Screen.WELCOME
                            }
                        )
                    }

                    Screen.MENU -> {
                        val user = currentUser
                        if (user != null) {
                            MenuScreen(
                                currentUser = user,
                                onOpenGame = {
                                    currentScreen = Screen.GAME
                                },
                                onOpenProfile = {
                                    selectedProfileUser = user
                                    currentScreen = Screen.PROFILE
                                },
                                onOpenSettings = {
                                    currentScreen = Screen.SETTINGS
                                },
                                onOpenAdmin = {
                                    isLoading = true
                                    currentScreen = Screen.ADMIN
                                    AsyncExecutor.runDbTask(
                                        simulateDelay = simulateDbDelay,
                                        task = { dbHandler.getAllUsers() },
                                        onResult = { users ->
                                            isLoading = false
                                            allUsers = users
                                        }
                                    )
                                },
                                onLogout = {
                                    currentUser = null
                                    selectedProfileUser = null
                                    isDarkTheme = ThemePrefs.isDarkTheme(context)
                                    currentScreen = Screen.WELCOME
                                }
                            )
                        }
                    }

                    Screen.PROFILE -> {
                        val activeUser = currentUser
                        val viewed = selectedProfileUser ?: activeUser
                        if (activeUser != null && viewed != null) {
                            ProfileScreen(
                                viewedUser = viewed,
                                isCurrentUserAdmin = activeUser.isAdmin,
                                isOwnProfile = activeUser.id == viewed.id,
                                isLoading = isLoading,
                                onUpdateAvatar = { bitmap ->
                                    isLoading = true
                                    AsyncExecutor.runDbTask(
                                        simulateDelay = simulateDbDelay,
                                        task = {
                                            val path = FileStorage.saveAvatarBitmap(context, bitmap)
                                            dbHandler.updateUserAvatar(viewed.id, path)
                                            dbHandler.getUserById(viewed.id)
                                        },
                                        onResult = { updated ->
                                            isLoading = false
                                            if (updated != null) {
                                                selectedProfileUser = updated
                                                if (updated.id == activeUser.id) {
                                                    currentUser = updated
                                                }
                                                Toast.makeText(context, "Аватар обновлён", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    )
                                },
                                onMakeAdmin = { targetUserId ->
                                    isLoading = true
                                    AsyncExecutor.runDbTask(
                                        simulateDelay = simulateDbDelay,
                                        task = {
                                            dbHandler.makeAdmin(targetUserId)
                                            dbHandler.getUserById(targetUserId)
                                        },
                                        onResult = { updated ->
                                            isLoading = false
                                            if (updated != null) {
                                                selectedProfileUser = updated
                                                Toast.makeText(context, "Права администратора выданы", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    )
                                },
                                onBack = {
                                    if (activeUser.id != viewed.id) {
                                        isLoading = true
                                        currentScreen = Screen.ADMIN
                                        AsyncExecutor.runDbTask(
                                            simulateDelay = simulateDbDelay,
                                            task = { dbHandler.getAllUsers() },
                                            onResult = { users ->
                                                isLoading = false
                                                allUsers = users
                                            }
                                        )
                                    } else {
                                        currentScreen = Screen.MENU
                                    }
                                }
                            )
                        }
                    }

                    Screen.SETTINGS -> {
                        val user = currentUser
                        SettingsScreen(
                            isDarkTheme = isDarkTheme,
                            simulateDbDelay = simulateDbDelay,
                            onThemeChanged = { dark ->
                                isDarkTheme = dark
                                if (user != null) {
                                    AsyncExecutor.runDbTask(
                                        simulateDelay = simulateDbDelay,
                                        task = {
                                            dbHandler.updateUserTheme(user.id, dark)
                                            dbHandler.getUserById(user.id)
                                        },
                                        onResult = { updated ->
                                            if (updated != null) {
                                                currentUser = updated
                                            }
                                        }
                                    )
                                }
                            },
                            onSimulateDelayChanged = { delay ->
                                simulateDbDelay = delay
                            },
                            onBack = {
                                currentScreen = Screen.MENU
                            }
                        )
                    }

                    Screen.ADMIN -> {
                        AdminUsersScreen(
                            users = allUsers,
                            isLoading = isLoading,
                            onSelectUser = { user ->
                                selectedProfileUser = user
                                currentScreen = Screen.PROFILE
                            },
                            onOpenLogs = {
                                isLoading = true
                                currentScreen = Screen.AUTH_LOGS
                                AsyncExecutor.runDbTask(
                                    simulateDelay = simulateDbDelay,
                                    task = { FileStorage.readAuthLogs(context) },
                                    onResult = { text ->
                                        isLoading = false
                                        authLogsText = text
                                    }
                                )
                            },
                            onBack = {
                                currentScreen = Screen.MENU
                            }
                        )
                    }

                    Screen.AUTH_LOGS -> {
                        AuthLogsScreen(
                            logsText = authLogsText,
                            isLoading = isLoading,
                            onBack = {
                                currentScreen = Screen.ADMIN
                            }
                        )
                    }

                    Screen.GAME -> {
                        GameScreen(
                            onBack = {
                                currentScreen = Screen.MENU
                            }
                        )
                    }
                }
            }
        }
    }
}