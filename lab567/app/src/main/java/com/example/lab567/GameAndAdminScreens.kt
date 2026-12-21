package com.example.lab567

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.random.Random

@Composable
fun GameScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current

    var secretNumber by rememberSaveable { mutableIntStateOf(Random.nextInt(1, 101)) }
    var attemptsLeft by rememberSaveable { mutableIntStateOf(5) }
    var guessInput by rememberSaveable { mutableStateOf("") }
    var statusMessage by rememberSaveable {
        mutableStateOf("Загадано число от 1 до 100. У вас 5 попыток.")
    }
    var isGameOver by rememberSaveable { mutableStateOf(value = false) }

    fun resetGame() {
        secretNumber = Random.nextInt(1, 101)
        attemptsLeft = 5
        guessInput = ""
        statusMessage = "Загадано число от 1 до 100. У вас 5 попыток."
        isGameOver = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = "Игра: Угадай число",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        Text(
            text = "Осталось попыток: $attemptsLeft",
            style = MaterialTheme.typography.titleMedium,
        )

        Text(
            text = statusMessage,
            style = MaterialTheme.typography.bodyLarge,
        )

        OutlinedTextField(
            value = guessInput,
            onValueChange = { guessInput = it.filter { ch -> ch.isDigit() } },
            label = { Text("Введите число от 1 до 100") },
            singleLine = true,
            enabled = !isGameOver,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = {
                val number = guessInput.toIntOrNull()
                val isValid = (number != null) && (number >= 1) && (number <= 100)
                if (!isValid) {
                    statusMessage = "Некорректный ввод! Введите число от 1 до 100."
                    triggerVibration(context, 180L)
                    return@Button
                }

                guessInput = ""
                if (number == secretNumber) {
                    statusMessage = "Победа! Вы угадали число $secretNumber!"
                    isGameOver = true
                    triggerVibration(context, 400L)
                } else {
                    attemptsLeft -= 1
                    triggerVibration(context, 280L)
                    if (attemptsLeft <= 0) {
                        statusMessage = "Вы проиграли! Загаданное число: $secretNumber."
                        isGameOver = true
                    } else {
                        val hint = if (number < secretNumber) "больше" else "меньше"
                        statusMessage = "Неверно! Загаданное число $hint, чем $number."
                    }
                }
            },
            enabled = !isGameOver,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Проверить")
        }

        OutlinedButton(
            onClick = { resetGame() },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Новая игра")
        }

        TextButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.btn_back))
        }
    }
}

@Composable
fun AdminUsersScreen(
    users: List<User>,
    isLoading: Boolean,
    onSelectUser: (User) -> Unit,
    onOpenLogs: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.btn_admin),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        OutlinedButton(
            onClick = onOpenLogs,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Журнал авторизаций (файл)")
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(users, key = { it.id }) { user ->
                val avatarBmp = remember(user.avatarPath) {
                    FileStorage.loadAvatarBitmap(user.avatarPath)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectUser(user) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (avatarBmp != null) {
                                Image(
                                    bitmap = avatarBmp.asImageBitmap(),
                                    contentDescription = "Аватар",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(36.dp),
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user.fullName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Логин: ${user.login}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            if (user.isAdmin) {
                                Text(
                                    text = "Администратор",
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.btn_back))
        }
    }
}

@Composable
fun AuthLogsScreen(
    logsText: String,
    isLoading: Boolean,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Журнал авторизаций",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        if (isLoading) {
            CircularProgressIndicator()
        }

        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            Text(
                text = logsText,
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.btn_back))
        }
    }
}