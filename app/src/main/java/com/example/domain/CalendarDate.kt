package com.example.domain

import androidx.compose.runtime.Immutable
import java.util.Calendar

enum class Weekday(val displayName: String, val shortName: String) {
  MONDAY("Monday", "Mon"),
  TUESDAY("Tuesday", "Tue"),
  WEDNESDAY("Wednesday", "Wed"),
  THURSDAY("Thursday", "Thu"),
  FRIDAY("Friday", "Fri"),
  SATURDAY("Saturday", "Sat"),
  SUNDAY("Sunday", "Sun"),
}

@Immutable
data class CalendarDate(val year: Int, val month: Int, val day: Int) : Comparable<CalendarDate> {

  init {
    require(month in 1..12) { "Invalid month: $month" }
    require(day in 1..daysInMonth(year, month)) { "Invalid day $day for $year-$month" }
  }

  /**
   * Howard Hinnant's civil-to-days algorithm. Returns days since 1970-01-01.
   * Works accurately across all Gregorian years without local timezone/DST drift.
   */
  fun toEpochDays(): Long {
    val y = (year - if (month <= 2) 1 else 0).toLong()
    val era = (if (y >= 0) y else y - 399) / 400
    val yoe = y - era * 400
    val m = month.toLong()
    val doy = (153 * (m + if (m > 2) -3 else 9) + 2) / 5 + day - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146097 + doe - 719468
  }

  fun toUtcMillis(): Long = toEpochDays() * MILLIS_PER_DAY

  fun weekday(): Weekday {
    // 1970-01-01 (epochDay 0) was Thursday (ordinal 3 in MONDAY=0..SUNDAY=6).
    val index = Math.floorMod(toEpochDays() + 3L, 7L).toInt()
    return Weekday.entries[index]
  }

  fun plusDays(days: Long): CalendarDate = fromEpochDays(toEpochDays() + days)

  fun plusMonths(monthsToAdd: Int): CalendarDate {
    if (monthsToAdd == 0) return this
    val monthCount = year * 12L + (month - 1) + monthsToAdd
    val newYear = Math.floorDiv(monthCount, 12L).toInt()
    val newMonth = Math.floorMod(monthCount, 12L).toInt() + 1
    val newDay = minOf(day, daysInMonth(newYear, newMonth))
    return CalendarDate(newYear, newMonth, newDay)
  }

  fun safeInYear(targetYear: Int): CalendarDate {
    val clampedDay = minOf(day, daysInMonth(targetYear, month))
    return CalendarDate(targetYear, month, clampedDay)
  }

  fun formatShort(): String = "${MONTH_SHORT[month - 1]} $day, $year"

  fun formatLong(): String = "${weekday().displayName}, ${MONTH_FULL[month - 1]} $day, $year"

  fun formatNumeric(): String =
    "%04d-%02d-%02d".format(year, month, day)

  override fun compareTo(other: CalendarDate): Int {
    if (year != other.year) return year.compareTo(other.year)
    if (month != other.month) return month.compareTo(other.month)
    return day.compareTo(other.day)
  }

  companion object {
    const val MILLIS_PER_DAY = 86_400_000L

    private val MONTH_SHORT =
      listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

    private val MONTH_FULL =
      listOf(
        "January",
        "February",
        "March",
        "April",
        "May",
        "June",
        "July",
        "August",
        "September",
        "October",
        "November",
        "December",
      )

    fun isLeapYear(year: Int): Boolean =
      (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    fun daysInMonth(year: Int, month: Int): Int =
      when (month) {
        1,
        3,
        5,
        7,
        8,
        10,
        12 -> 31
        4,
        6,
        9,
        11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> throw IllegalArgumentException("Invalid month: $month")
      }

    fun fromEpochDays(epochDays: Long): CalendarDate {
      val z = epochDays + 719468L
      val era = (if (z >= 0) z else z - 146096L) / 146097L
      val doe = z - era * 146097L
      val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
      var y = yoe + era * 400L
      val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
      val mp = (5L * doy + 2L) / 153L
      val d = doy - (153L * mp + 2L) / 5L + 1L
      val m = mp + if (mp < 10L) 3L else -9L
      if (m <= 2L) y += 1L
      return CalendarDate(y.toInt(), m.toInt(), d.toInt())
    }

    fun fromUtcMillis(millis: Long): CalendarDate {
      val epochDays = Math.floorDiv(millis, MILLIS_PER_DAY)
      return fromEpochDays(epochDays)
    }

    fun todayLocal(): CalendarDate {
      val cal = Calendar.getInstance()
      return CalendarDate(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        day = cal.get(Calendar.DAY_OF_MONTH),
      )
    }

    fun currentTimeOfDay(): Triple<Int, Int, Int> {
      val cal = Calendar.getInstance()
      return Triple(
        cal.get(Calendar.HOUR_OF_DAY),
        cal.get(Calendar.MINUTE),
        cal.get(Calendar.SECOND),
      )
    }
  }
}
