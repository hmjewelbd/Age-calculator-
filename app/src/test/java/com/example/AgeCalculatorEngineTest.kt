package com.example

import com.example.domain.AgeCalculatorEngine
import com.example.domain.CalendarDate
import com.example.domain.Weekday
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgeCalculatorEngineTest {

  @Test
  fun epochDaysRoundTrip_isExactAcrossLeapYears() {
    val dates =
      listOf(
        CalendarDate(1900, 1, 1),
        CalendarDate(1970, 1, 1),
        CalendarDate(2000, 2, 29),
        CalendarDate(2024, 2, 29),
        CalendarDate(2026, 12, 13),
        CalendarDate(2099, 12, 31),
      )
    dates.forEach { date ->
      val epoch = date.toEpochDays()
      assertEquals(date, CalendarDate.fromEpochDays(epoch))
      assertEquals(date, CalendarDate.fromUtcMillis(date.toUtcMillis()))
    }
    assertEquals(0L, CalendarDate(1970, 1, 1).toEpochDays())
    assertEquals(Weekday.THURSDAY, CalendarDate(1970, 1, 1).weekday())
  }

  @Test
  fun calculateAge_standardAndMonthBoundary() {
    val birth = CalendarDate(1998, 6, 15)
    val target = CalendarDate(2026, 12, 13)
    val result = AgeCalculatorEngine.calculateAge(birth, target)

    assertTrue(result.isValidRange)
    assertEquals(28, result.years)
    assertEquals(5, result.months)
    assertEquals(28, result.days)
    assertEquals(CalendarDate(2027, 6, 15), result.nextBirthdayDate)
    assertFalse(result.isBirthdayToday)
  }

  @Test
  fun calculateAge_leapDayBirthdayInNonLeapYear() {
    val birth = CalendarDate(2000, 2, 29)
    val target = CalendarDate(2025, 3, 1)
    val result = AgeCalculatorEngine.calculateAge(birth, target)

    assertTrue(result.isValidRange)
    assertEquals(25, result.years)
    assertEquals(0, result.months)
    assertEquals(1, result.days)
    assertEquals(CalendarDate(2026, 2, 28), result.nextBirthdayDate)
  }

  @Test
  fun calculateAge_birthdayToday() {
    val birth = CalendarDate(1995, 12, 13)
    val target = CalendarDate(2026, 12, 13)
    val result = AgeCalculatorEngine.calculateAge(birth, target)

    assertTrue(result.isBirthdayToday)
    assertEquals(31, result.years)
    assertEquals(0, result.months)
    assertEquals(0, result.days)
    assertEquals(365L, result.daysUntilNextBirthday)
  }

  @Test
  fun calculateAge_futureBirthDateIsInvalid() {
    val birth = CalendarDate(2030, 1, 1)
    val target = CalendarDate(2026, 12, 13)
    val result = AgeCalculatorEngine.calculateAge(birth, target)

    assertFalse(result.isValidRange)
  }

  @Test
  fun compareDates_symmetricDifference() {
    val a = CalendarDate(1995, 4, 22)
    val b = CalendarDate(2000, 11, 8)
    val today = CalendarDate(2026, 12, 13)

    val comparison = AgeCalculatorEngine.compareDates(a, b, today)
    assertEquals("First date is older", comparison.olderLabel)
    assertEquals(5, comparison.diffYears)
    assertEquals(6, comparison.diffMonths)
    assertEquals(17, comparison.diffDays)
    assertEquals(b.toEpochDays() - a.toEpochDays(), comparison.totalDaysApart)
  }

  @Test
  fun milestonesAndPlanetaryAges_populated() {
    val birth = CalendarDate(1998, 6, 15)
    val target = CalendarDate(2026, 12, 13)

    val milestones = AgeCalculatorEngine.calculateMilestones(birth, target)
    assertTrue(milestones.any { it.id == "days_10000" })
    assertTrue(milestones.any { it.id == "golden_15" })

    val planets = AgeCalculatorEngine.calculatePlanetaryAges(birth, target)
    assertEquals(8, planets.size)
    val earth = planets.first { it.name == "Earth" }
    assertTrue(earth.ageInPlanetYears in 28.4..28.6)
  }
}
