package cc.origin.browser.ui

import java.util.Locale

fun formatCount(value: Long): String = when {
    value < 1_000L -> value.toString()
    value < 10_000L -> String.format(Locale.US, "%,d", value)
    value < 1_000_000L -> String.format(Locale.US, "%.1fk", value / 1_000.0)
    else -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
}

fun formatCount(value: Int): String = formatCount(value.toLong())
