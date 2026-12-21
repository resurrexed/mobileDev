package com.example.lab567

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.provider.BaseColumns

object DBContract {
    object UserEntry : BaseColumns {
        const val TABLE_NAME = "users"
        const val COLUMN_ID = "id"
        const val COLUMN_LOGIN = "login"
        const val COLUMN_PASS = "pass"
        const val COLUMN_FULL_NAME = "full_name"
        const val COLUMN_BIRTH_DATE = "birth_date"
        const val COLUMN_GENDER = "gender"
        const val COLUMN_AVATAR_PATH = "avatar_path"
        const val COLUMN_IS_ADMIN = "is_admin"
        const val COLUMN_DARK_THEME = "dark_theme"
    }
}

class DatabaseHandler(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_VERSION = 1
        private const val DATABASE_NAME = "AppUsers.db"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE ${DBContract.UserEntry.TABLE_NAME} (
                ${DBContract.UserEntry.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${DBContract.UserEntry.COLUMN_LOGIN} TEXT UNIQUE NOT NULL,
                ${DBContract.UserEntry.COLUMN_PASS} TEXT NOT NULL,
                ${DBContract.UserEntry.COLUMN_FULL_NAME} TEXT NOT NULL,
                ${DBContract.UserEntry.COLUMN_BIRTH_DATE} TEXT NOT NULL,
                ${DBContract.UserEntry.COLUMN_GENDER} TEXT NOT NULL,
                ${DBContract.UserEntry.COLUMN_AVATAR_PATH} TEXT,
                ${DBContract.UserEntry.COLUMN_IS_ADMIN} INTEGER NOT NULL DEFAULT 0,
                ${DBContract.UserEntry.COLUMN_DARK_THEME} INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${DBContract.UserEntry.TABLE_NAME}")
        onCreate(db)
    }

    fun getUsersCount(): Int {
        val cursor = readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM ${DBContract.UserEntry.TABLE_NAME}",
            null,
        )
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        return count
    }

    fun registerUser(user: User): Long {
        val isFirstUser = getUsersCount() == 0
        val values = ContentValues().apply {
            put(DBContract.UserEntry.COLUMN_LOGIN, user.login)
            put(DBContract.UserEntry.COLUMN_PASS, user.pass)
            put(DBContract.UserEntry.COLUMN_FULL_NAME, user.fullName)
            put(DBContract.UserEntry.COLUMN_BIRTH_DATE, user.birthDate)
            put(DBContract.UserEntry.COLUMN_GENDER, user.gender)
            put(DBContract.UserEntry.COLUMN_AVATAR_PATH, user.avatarPath)
            put(DBContract.UserEntry.COLUMN_IS_ADMIN, if (isFirstUser || user.isAdmin) 1 else 0)
            put(DBContract.UserEntry.COLUMN_DARK_THEME, if (user.isDarkTheme) 1 else 0)
        }
        return writableDatabase.insert(DBContract.UserEntry.TABLE_NAME, null, values)
    }

    fun loginUser(login: String, pass: String): User? {
        val cursor = readableDatabase.query(
            DBContract.UserEntry.TABLE_NAME,
            null,
            "${DBContract.UserEntry.COLUMN_LOGIN} = ? AND ${DBContract.UserEntry.COLUMN_PASS} = ?",
            arrayOf(login, pass),
            null,
            null,
            null,
        )
        var user: User? = null
        if (cursor.moveToFirst()) {
            user = cursorToUser(cursor)
        }
        cursor.close()
        return user
    }

    fun getUserById(id: Int): User? {
        val cursor = readableDatabase.query(
            DBContract.UserEntry.TABLE_NAME,
            null,
            "${DBContract.UserEntry.COLUMN_ID} = ?",
            arrayOf(id.toString()),
            null,
            null,
            null,
        )
        var user: User? = null
        if (cursor.moveToFirst()) {
            user = cursorToUser(cursor)
        }
        cursor.close()
        return user
    }

    fun getAllUsers(): List<User> {
        val list = mutableListOf<User>()
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM ${DBContract.UserEntry.TABLE_NAME} ORDER BY ${DBContract.UserEntry.COLUMN_ID} ASC",
            null,
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToUser(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun makeAdmin(userId: Int) {
        val values = ContentValues().apply {
            put(DBContract.UserEntry.COLUMN_IS_ADMIN, 1)
        }
        writableDatabase.update(
            DBContract.UserEntry.TABLE_NAME,
            values,
            "${DBContract.UserEntry.COLUMN_ID} = ?",
            arrayOf(userId.toString()),
        )
    }

    fun updateUserAvatar(userId: Int, avatarPath: String) {
        val values = ContentValues().apply {
            put(DBContract.UserEntry.COLUMN_AVATAR_PATH, avatarPath)
        }
        writableDatabase.update(
            DBContract.UserEntry.TABLE_NAME,
            values,
            "${DBContract.UserEntry.COLUMN_ID} = ?",
            arrayOf(userId.toString()),
        )
    }

    fun updateUserTheme(userId: Int, isDarkTheme: Boolean) {
        val values = ContentValues().apply {
            put(DBContract.UserEntry.COLUMN_DARK_THEME, if (isDarkTheme) 1 else 0)
        }
        writableDatabase.update(
            DBContract.UserEntry.TABLE_NAME,
            values,
            "${DBContract.UserEntry.COLUMN_ID} = ?",
            arrayOf(userId.toString()),
        )
    }

    private fun cursorToUser(cursor: android.database.Cursor): User {
        return User(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_ID)),
            login = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_LOGIN)),
            pass = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_PASS)),
            fullName = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_FULL_NAME)),
            birthDate = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_BIRTH_DATE)),
            gender = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_GENDER)),
            avatarPath = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_AVATAR_PATH)),
            isAdmin = cursor.getInt(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_IS_ADMIN)) == 1,
            isDarkTheme = cursor.getInt(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_DARK_THEME)) == 1,
        )
    }
}