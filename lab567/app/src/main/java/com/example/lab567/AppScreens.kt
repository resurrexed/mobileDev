package com.example.lab567

import android.content.Intent
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri

@Composable
fun AvatarSection(
    avatarBitmap: Bitmap?,
    canEdit: Boolean,
    onAvatarCaptured: (Bitmap) -> Unit,
) {
    val launchCamera = rememberCameraAvatarLauncher { captured ->
        captured?.let(onAvatarCaptured)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                .clickable(enabled = canEdit) { launchCamera() },
            contentAlignment = Alignment.Center
        ) {
            if (avatarBitmap != null) {
                Image(
                    bitmap = avatarBitmap.asImageBitmap(),
                    contentDescription = "Аватар",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Нет аватара",
                    modifier = Modifier.size(72.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (canEdit) {
            OutlinedButton(onClick = launchCamera) {
                Text(stringResource(R.string.btn_take_photo))
            }
        }
    }
}

@Composable
fun WelcomeScreen(
    isLoading: Boolean,
    isDarkTheme: Boolean,
    onToggleGuestTheme: (Boolean) -> Unit,
    onLoginClick: (String, String) -> Unit,
    onRegisterNavigate: () -> Unit,
    onExitClick: () -> Unit
) {
    var login by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
    ) {
        Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = "Логотип",
            modifier = Modifier.size(84.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Text(
            text = stringResource(R.string.welcome_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(stringResource(R.string.settings_dark_theme))
            Switch(
                checked = isDarkTheme,
                onCheckedChange = onToggleGuestTheme
            )
        }

        OutlinedTextField(
            value = login,
            onValueChange = { login = it },
            label = { Text(stringResource(R.string.login_hint)) },
            singleLine = true,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.password_hint)) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        )

        if (isLoading) {
            CircularProgressIndicator()
        }

        Button(
            onClick = { onLoginClick(login.trim(), password) },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_login))
        }

        OutlinedButton(
            onClick = onRegisterNavigate,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_register))
        }

        TextButton(
            onClick = onExitClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_exit))
        }
    }
}

@Composable
fun RegisterScreen(
    isLoading: Boolean,
    onRegisterSubmit: (login: String, pass: String, fullName: String, birthDate: String, gender: String, avatarBitmap: Bitmap?) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var login by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    var birthDate by rememberSaveable { mutableStateOf("") }
    var gender by rememberSaveable { mutableStateOf("М") }
    var avatarBitmap by remember { mutableStateOf<Bitmap?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.btn_register),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        AvatarSection(
            avatarBitmap = avatarBitmap,
            canEdit = true,
            onAvatarCaptured = { avatarBitmap = it }
        )

        OutlinedTextField(
            value = login,
            onValueChange = { login = it },
            label = { Text(stringResource(R.string.login_hint)) },
            singleLine = true,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.password_hint)) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text(stringResource(R.string.full_name_hint)) },
            singleLine = true,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = birthDate,
            onValueChange = { birthDate = it },
            label = { Text(stringResource(R.string.birth_date_hint)) },
            singleLine = true,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.gender_label))
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = gender == "М", onClick = { gender = "М" })
                Text(stringResource(R.string.gender_male))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = gender == "Ж", onClick = { gender = "Ж" })
                Text(stringResource(R.string.gender_female))
            }
        }

        if (isLoading) {
            CircularProgressIndicator()
        }

        Button(
            onClick = {
                if (login.isBlank() || password.isBlank() || fullName.isBlank() || birthDate.isBlank()) {
                    Toast.makeText(context, "Заполните все поля", Toast.LENGTH_SHORT).show()
                } else {
                    onRegisterSubmit(login.trim(), password, fullName.trim(), birthDate.trim(), gender, avatarBitmap)
                }
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_register))
        }

        OutlinedButton(
            onClick = onBack,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_back))
        }
    }
}

@Composable
fun MenuScreen(
    currentUser: User,
    onOpenGame: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAdmin: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = "Меню (${currentUser.fullName})",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        if (currentUser.isAdmin) {
            Text(
                text = "Роль: Администратор",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge
            )
        }

        Button(
            onClick = onOpenGame,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_start))
        }

        Button(
            onClick = onOpenProfile,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_profile))
        }

        Button(
            onClick = onOpenSettings,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_settings))
        }

        if (currentUser.isAdmin) {
            Button(
                onClick = onOpenAdmin,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_admin))
            }
        }

        OutlinedButton(
            onClick = {
                val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                    data = "tel:+70000000000".toUri()
                }
                if (dialIntent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(dialIntent)
                } else {
                    Toast.makeText(context, "Нет приложения для звонков", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_report))
        }

        TextButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_exit))
        }
    }
}

@Composable
fun ProfileScreen(
    viewedUser: User,
    isCurrentUserAdmin: Boolean,
    isOwnProfile: Boolean,
    isLoading: Boolean,
    onUpdateAvatar: (Bitmap) -> Unit,
    onMakeAdmin: (Int) -> Unit,
    onBack: () -> Unit
) {
    var localAvatar by remember(viewedUser.id, viewedUser.avatarPath) {
        mutableStateOf(FileStorage.loadAvatarBitmap(viewedUser.avatarPath))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.btn_profile),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        AvatarSection(
            avatarBitmap = localAvatar,
            canEdit = isOwnProfile || isCurrentUserAdmin,
            onAvatarCaptured = { bmp ->
                localAvatar = bmp
                onUpdateAvatar(bmp)
            }
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("ID: ${viewedUser.id}")
                Text("Логин: ${viewedUser.login}", fontWeight = FontWeight.Bold)
                Text("ФИО: ${viewedUser.fullName}")
                Text("Дата рождения: ${viewedUser.birthDate}")
                Text("Пол: ${viewedUser.gender}")
                Text(
                    text = if (viewedUser.isAdmin) "Статус: Администратор" else "Статус: Пользователь",
                    color = if (viewedUser.isAdmin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (isLoading) {
            CircularProgressIndicator()
        }

        if (isCurrentUserAdmin && !viewedUser.isAdmin) {
            Button(
                onClick = { onMakeAdmin(viewedUser.id) },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_make_admin))
            }
        }

        OutlinedButton(
            onClick = onBack,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_back))
        }
    }
}

@Composable
fun SettingsScreen(
    isDarkTheme: Boolean,
    simulateDbDelay: Boolean,
    onThemeChanged: (Boolean) -> Unit,
    onSimulateDelayChanged: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = stringResource(R.string.btn_settings),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(stringResource(R.string.settings_dark_theme))
            Switch(
                checked = isDarkTheme,
                onCheckedChange = onThemeChanged
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(stringResource(R.string.settings_db_delay))
            Switch(
                checked = simulateDbDelay,
                onCheckedChange = onSimulateDelayChanged
            )
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_back))
        }
    }
}