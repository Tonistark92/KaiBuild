package tech.techouse.kaibuild.core.domain.util.time

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

const val CAIRO_ZONE_ID = "Africa/Cairo"

val CairoTimeZone: TimeZone = TimeZone.getTimeZone(CAIRO_ZONE_ID)

fun cairoCalendar(): Calendar = Calendar.getInstance(CairoTimeZone)

fun cairoDateFormat(pattern: String, locale: Locale = Locale.ENGLISH): SimpleDateFormat =
    SimpleDateFormat(pattern, locale).apply { timeZone = CairoTimeZone }
