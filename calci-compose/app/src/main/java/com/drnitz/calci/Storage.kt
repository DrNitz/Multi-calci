package com.drnitz.calci

import android.content.Context
import androidx.compose.runtime.mutableStateListOf

// ---------------------------------------------------------------------------
// Persistence: the one place the app saves anything, in one preferences file.
// ---------------------------------------------------------------------------
private const val PREFS = "calci_prefs"
private const val KEY_HISTORY = "history"
private const val KEY_DARK = "dark"

private fun prefs(context: Context) =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

internal fun loadDarkTheme(context: Context): Boolean =
    prefs(context).getBoolean(KEY_DARK, true)

internal fun saveDarkTheme(context: Context, dark: Boolean) {
    prefs(context).edit().putBoolean(KEY_DARK, dark).apply()
}

internal class HistoryStore(private val context: Context?) {
    val items = mutableStateListOf<String>()

    init {
        if (context != null) {
            prefs(context).getString(KEY_HISTORY, "").orEmpty()
                .lines().filter { it.isNotBlank() }.forEach { items.add(it) }
        }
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
        val context = context ?: return
        prefs(context).edit().putString(KEY_HISTORY, items.joinToString("\n")).apply()
    }
}
