package com.example.studyflow

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

data class UserAccount(
    val email: String,
    val password: String,
    val name: String,
    val memberSince: Long
)


object AppStorage {
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext
                .getSharedPreferences("studyflow_prefs", Context.MODE_PRIVATE)
        }
    }

    fun getString(key: String): String? = prefs?.getString(key, null)

    fun putString(key: String, value: String) {
        prefs?.edit()?.putString(key, value)?.apply()
    }

    fun remove(key: String) {
        prefs?.edit()?.remove(key)?.apply()
    }
}


object UserManager {

    private const val KEY_ACCOUNTS = "accounts"
    private const val KEY_SESSION = "session_email"

    private fun date(year: Int, month: Int, day: Int): Long {
        val c = Calendar.getInstance(Locale.US)
        c.clear()
        c.set(year, month - 1, day, 12, 0, 0)
        return c.timeInMillis
    }


    private val presetAccounts = listOf(
        UserAccount("student@example.com", "123456", "Student", date(2026, 5, 18)),
        UserAccount("ahmed@studyflow.com", "ahmed123", "Ahmed Hassan", date(2026, 1, 10)),
        UserAccount("sara@studyflow.com", "sara123", "Sara Ali", date(2026, 3, 3))
    )

    private val accounts = mutableListOf<UserAccount>()
    private var initialized = false
    private var loggedIn = false


    var currentUser by mutableStateOf<UserAccount?>(null)
        private set

    fun init(context: Context) {
        if (initialized) return
        initialized = true

        AppStorage.init(context)
        loadAccounts()


        val sessionEmail = AppStorage.getString(KEY_SESSION)
        val saved = accounts.find { it.email == sessionEmail }
        if (saved != null) startSession(saved)
    }

    fun isLoggedIn(): Boolean = loggedIn

    fun login(email: String, password: String, remember: Boolean): Boolean {
        val account = accounts.find {
            it.email == normalize(email) && it.password == password
        } ?: return false

        startSession(account)
        if (remember) AppStorage.putString(KEY_SESSION, account.email)
        else AppStorage.remove(KEY_SESSION)
        return true
    }


    fun register(name: String, email: String, password: String): Boolean {
        val clean = normalize(email)
        if (accounts.any { it.email == clean }) return false

        val account = UserAccount(clean, password, name.trim(), System.currentTimeMillis())
        accounts.add(account)
        saveAccounts()

        startSession(account)
        AppStorage.putString(KEY_SESSION, account.email)
        return true
    }

    fun logout() {
        AppStorage.remove(KEY_SESSION)
        loggedIn = false
        PomodoroStore.stopTimer()
    }

    fun updateName(newName: String) {
        val user = currentUser ?: return
        replaceUser(user.copy(name = newName.trim()))
    }

    fun changePassword(current: String, newPassword: String): Boolean {
        val user = currentUser ?: return false
        if (user.password != current) return false
        replaceUser(user.copy(password = newPassword))
        return true
    }

    fun displayFirstName(): String {
        val name = currentUser?.name?.trim().orEmpty()
        return name.substringBefore(" ").ifEmpty { "Student" }
    }


    private fun normalize(email: String) = email.trim().lowercase()

    private fun startSession(account: UserAccount) {
        currentUser = account
        loggedIn = true
        TaskStore.load(account.email)
        PomodoroStore.load(account.email)
    }

    private fun replaceUser(updated: UserAccount) {
        val index = accounts.indexOfFirst { it.email == updated.email }
        if (index >= 0) accounts[index] = updated
        saveAccounts()
        currentUser = updated
    }

    private fun loadAccounts() {
        accounts.clear()
        val json = AppStorage.getString(KEY_ACCOUNTS)
        if (json != null) {
            try {
                val arr = JSONArray(json)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    accounts.add(
                        UserAccount(
                            email = o.getString("email"),
                            password = o.getString("password"),
                            name = o.getString("name"),
                            memberSince = o.getLong("memberSince")
                        )
                    )
                }
            } catch (e: Exception) {
                accounts.clear()
            }
        }


        var changed = false
        presetAccounts.forEach { preset ->
            if (accounts.none { it.email == preset.email }) {
                accounts.add(preset)
                changed = true
            }
        }
        if (changed) saveAccounts()
    }

    private fun saveAccounts() {
        val arr = JSONArray()
        accounts.forEach { a ->
            arr.put(
                JSONObject()
                    .put("email", a.email)
                    .put("password", a.password)
                    .put("name", a.name)
                    .put("memberSince", a.memberSince)
            )
        }
        AppStorage.putString(KEY_ACCOUNTS, arr.toString())
    }
}