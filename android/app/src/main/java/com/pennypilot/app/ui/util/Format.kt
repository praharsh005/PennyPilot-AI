package com.pennypilot.app.ui.util

import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

/** Formats a money amount as Indian-style grouped digits with two decimals. */
fun formatAmount(amount: Double): String {
    val rounded = String.format(Locale.US, "%.2f", amount)
    val parts = rounded.split(".")
    return "${parts[0].replace(THOUSANDS_REGEX, "$1,")}.${parts[1]}"
}

/** ₹1,240.00 */
fun formatMoney(amount: Double): String = "₹${formatAmount(amount)}"

/** +₹1,240.00 / −₹1,240.00 (true minus sign for typographic consistency). */
fun formatSignedMoney(amount: Double, isCredit: Boolean): String =
    (if (isCredit) "+" else "−") + formatMoney(amount)

/** 12.4% */
fun formatPercent(value: Double, digits: Int = 1): String =
    String.format(Locale.US, "%.${digits}f%%", value)

/** "2026-03" -> "Mar 2026"; malformed input is returned unchanged. */
fun formatMonthLabel(month: String): String {
    val parsed = runCatching { YearMonth.parse(month) }.getOrNull() ?: return month
    return parsed.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.US))
}

/** "2026-03-14" -> "Today" / "Yesterday" / "14 Mar 2026". */
fun formatDateHeading(date: String): String {
    val parsed = parseLocalDate(date) ?: return date
    val today = LocalDate.now()
    return when (parsed) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> parsed.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US))
    }
}

/** "2026-03-14" -> "14 Mar"; malformed input is returned unchanged. */
fun formatShortDate(date: String): String {
    val parsed = parseLocalDate(date) ?: return date
    return parsed.format(DateTimeFormatter.ofPattern("d MMM", Locale.US))
}

fun greetingFor(time: LocalTime = LocalTime.now()): String = when (time.hour) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    in 17..21 -> "Good evening"
    else -> "Welcome back"
}

private fun parseLocalDate(value: String): LocalDate? = try {
    LocalDate.parse(value)
} catch (_: DateTimeParseException) {
    null
}

private val THOUSANDS_REGEX = Regex("(\\d)(?=(\\d{3})+(?!\\d))")
