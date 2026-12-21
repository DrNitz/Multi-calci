package com.drnitz.calci

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// ---------------------------------------------------------------------------
// Persistence: the one place the app saves anything, in one preferences file.
// ---------------------------------------------------------------------------
private const val PREFS = "calci_prefs"
private const val KEY_HISTORY = "history"
private const val KEY_DARK = "dark"
private const val HISTORY_FIELD = "\u001F"

private fun prefs(context: Context) =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

internal fun loadDarkTheme(context: Context): Boolean =
    prefs(context).getBoolean(KEY_DARK, true)

internal fun saveDarkTheme(context: Context, dark: Boolean) {
    prefs(context).edit().putBoolean(KEY_DARK, dark).apply()
}

internal data class HistoryEntry(
    val id: Long,
    val expression: String,
    val result: String,
    val createdAt: Long = 0L
)

internal class HistoryStore(private val context: Context?) {
    var items by mutableStateOf<List<HistoryEntry>>(emptyList())
        private set

    private var nextId = 1L

    init {
        if (context != null) {
            var maxId = 0L
            val entries = ArrayList<HistoryEntry>()
            val legacy = ArrayList<Pair<String, String>>()
            prefs(context).getString(KEY_HISTORY, "").orEmpty()
                .lines().filter { it.isNotBlank() }.forEach { line ->
                    // Newer lines carry createdAt as a fourth field; older
                    // structured lines only have three and fall back to 0.
                    val parts = line.split(HISTORY_FIELD, limit = 4)
                    val id = if (parts.size >= 3) parts[0].toLongOrNull() else null
                    if (id != null) {
                        entries.add(
                            HistoryEntry(
                                id = id,
                                expression = parts[1],
                                result = parts[2],
                                createdAt = parts.getOrNull(3)?.toLongOrNull() ?: 0L
                            )
                        )
                        if (id > maxId) maxId = id
                    } else {
                        val at = line.indexOf(" = ")
                        legacy.add(
                            if (at >= 0) line.substring(0, at) to line.substring(at + 3)
                            else line to ""
                        )
                    }
                }
            legacy.forEach { (expression, result) ->
                entries.add(HistoryEntry(++maxId, expression, result))
            }
            items = entries.take(100)
            nextId = maxId + 1
        }
    }

    fun add(expression: String, result: String, createdAt: Long = System.currentTimeMillis()) {
        val entry = HistoryEntry(nextId++, expression, result, createdAt)
        items = (listOf(entry) + items).take(100)
        persist()
    }

    fun clear() {
        items = emptyList()
        persist()
    }

    private fun persist() {
        val context = context ?: return
        prefs(context).edit()
            .putString(
                KEY_HISTORY,
                items.joinToString("\n") { entry ->
                    "${entry.id}$HISTORY_FIELD${entry.expression}$HISTORY_FIELD${entry.result}$HISTORY_FIELD${entry.createdAt}"
                }
            )
            .apply()
    }
}
