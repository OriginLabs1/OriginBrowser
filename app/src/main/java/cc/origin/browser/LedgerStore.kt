package cc.origin.browser

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale

/**
 * The Privacy Ledger's storage. Everything stays on-device in a private SharedPreferences file.
 *
 * Writes are deliberately batched: blocking callbacks are frequent, and a browser should never
 * stall a page on disk I/O. [record] updates memory + Compose state; [flush] persists at page
 * boundaries and when the activity pauses.
 */
class LedgerStore(context: Context) {

    private val prefs = context.getSharedPreferences("origin-ledger", Context.MODE_PRIVATE)

    private var week: String = currentWeek()
    private val counts = LinkedHashMap<String, Long>()
    private var dirty = false

    var weekTotal by mutableLongStateOf(0L)
        private set
    var categories by mutableStateOf<Map<String, Long>>(emptyMap())
        private set

    init {
        load()
    }

    fun record(category: String) {
        rolloverIfNeeded()
        counts[category] = (counts[category] ?: 0L) + 1L
        publish()
        dirty = true
    }

    fun categories(): Map<String, Long> = categories

    private fun publish() {
        weekTotal = counts.values.sum()
        categories = counts.toMap()
    }

    fun flush() {
        if (!dirty) return
        val editor = prefs.edit()
        editor.putString(KEY_WEEK, week)
        for (key in prefs.all.keys.filter { it.startsWith(CATEGORY_PREFIX) }) {
            editor.remove(key)
        }
        for ((category, value) in counts) {
            editor.putLong(CATEGORY_PREFIX + category, value)
        }
        editor.apply()
        dirty = false
    }

    private fun rolloverIfNeeded() {
        val now = currentWeek()
        if (now == week) return
        week = now
        counts.clear()
        weekTotal = 0L
        dirty = true
    }

    private fun load() {
        if (prefs.getString(KEY_WEEK, null) != week) {
            prefs.edit().clear().putString(KEY_WEEK, week).apply()
            return
        }
        for (key in prefs.all.keys) {
            if (!key.startsWith(CATEGORY_PREFIX)) continue
            val category = key.removePrefix(CATEGORY_PREFIX)
            counts[category] = prefs.getLong(key, 0L)
        }
        weekTotal = counts.values.sum()
    }

    companion object {
        private const val KEY_WEEK = "week"
        private const val CATEGORY_PREFIX = "category."

        fun currentWeek(date: LocalDate = LocalDate.now()): String {
            val fields = WeekFields.ISO
            return String.format(
                Locale.US,
                "%d-W%02d",
                date.get(fields.weekBasedYear()),
                date.get(fields.weekOfWeekBasedYear()),
            )
        }
    }
}
