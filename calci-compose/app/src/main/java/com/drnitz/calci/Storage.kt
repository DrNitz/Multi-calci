package com.drnitz.calci

import android.content.Context
import androidx.compose.runtime.mutableStateListOf

// ---------------------------------------------------------------------------
// Persistence: the one place the app saves anything, in one preferences file.
// ---------------------------------------------------------------------------
private const val PREFS = "calci_prefs"
private const val KEY_HISTORY = "history"
private const val KEY_FAVORITES = "favorites"
private const val KEY_EMAIL = "email"

private fun prefs(context: Context) =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

internal class HistoryStore(private val context: Context) {
    val items = mutableStateListOf<String>()

    init {
        prefs(context).getString(KEY_HISTORY, "").orEmpty()
            .lines().filter { it.isNotBlank() }.forEach { items.add(it) }
    }

    fun add(line: String) {
        items.add(0, line)
        while (items.size > 100) items.removeAt(items.lastIndex)
        persist()
    }

    fun clear() {
        items.clear()
        persist()
    }

    private fun persist() {
        prefs(context).edit().putString(KEY_HISTORY, items.joinToString("\n")).apply()
    }
}

internal fun loadFavorites(context: Context): String {
    val fallback = defaultFavorites.joinToString(",")
    return prefs(context).getString(KEY_FAVORITES, fallback) ?: fallback
}

internal fun saveFavorites(context: Context, value: String) {
    prefs(context).edit().putString(KEY_FAVORITES, value).apply()
}

internal fun loadEmail(context: Context): String? =
    prefs(context).getString(KEY_EMAIL, null)

internal fun saveEmail(context: Context, email: String?) {
    prefs(context).edit().putString(KEY_EMAIL, email).apply()
}
