package com.example.lab567

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.core.content.edit
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/**
 * Асинхронное выполнение операций (ЛР 6) с имитацией задержки БД
 * и возвратом результата в UI-поток через Handler(Looper.getMainLooper()).
 */
object AsyncExecutor {
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun <T> runDbTask(
        simulateDelay: Boolean,
        task: () -> T,
        onResult: (T) -> Unit,
    ) {
        executor.execute {
            if (simulateDelay) {
                try {
                    Thread.sleep(1500L)
                } catch (_: InterruptedException) {
                }
            }
            val result = task()
            mainHandler.post {
                onResult(result)
            }
        }
    }
}

/**
 * Работа с SharedPreferences для темы (ЛР 5).
 */
object ThemePrefs {
    private const val PREFS_NAME = "app_theme_prefs"
    private const val KEY_DARK_THEME = "guest_dark_theme"

    fun isDarkTheme(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_DARK_THEME, false)
    }

    fun setDarkTheme(context: Context, isDark: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putBoolean(KEY_DARK_THEME, isDark)
        }
    }
}

/**
 * Сохранение/загрузка фото аватара (ЛР 7) и лога авторизаций в /files (ЛР 5).
 */
object FileStorage {
    private const val AUTH_LOG_FILE = "auth_log.txt"

    fun saveAvatarBitmap(context: Context, bitmap: Bitmap): String {
        val fileName = "avatar_${System.currentTimeMillis()}.png"
        val file = File(context.filesDir, fileName)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 90, out)
        }
        return file.absolutePath
    }

    fun loadAvatarBitmap(path: String?): Bitmap? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        return if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
    }

    fun appendAuthLog(context: Context, login: String, isAdmin: Boolean) {
        val timestamp = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()).format(Date())
        val role = if (isAdmin) "Администратор" else "Пользователь"
        val line = "[$timestamp] Вход: $login ($role)\n"
        context.openFileOutput(AUTH_LOG_FILE, Context.MODE_APPEND).use { out ->
            out.write(line.toByteArray())
        }
    }

    fun readAuthLogs(context: Context): String {
        val file = File(context.filesDir, AUTH_LOG_FILE)
        return if (file.exists()) file.readText() else "Журнал авторизаций пока пуст."
    }
}

/**
 * Виброотклик устройства при ошибках/проигрыше в мини-игре (ЛР 7).
 */
fun triggerVibration(context: Context, durationMs: Long = 250L) {
    val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    if (vibrator?.hasVibrator() != true) return

    vibrator.vibrate(
        VibrationEffect.createOneShot(durationMs, 255),
    )
}

/**
 * Лаунчер камеры для съёмки аватара (ЛР 7).
 */
@Composable
fun rememberCameraAvatarLauncher(
    onPhotoCaptured: (Bitmap?) -> Unit,
): () -> Unit {
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap: Bitmap? ->
        onPhotoCaptured(bitmap)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted: Boolean ->
        if (granted) {
            cameraLauncher.launch(null)
        } else {
            onPhotoCaptured(null)
        }
    }

    return {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }
}