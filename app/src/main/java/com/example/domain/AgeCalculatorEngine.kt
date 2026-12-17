package com.example.domain

import androidx.compose.runtime.Immutable
import kotlin.math.abs

@Immutable
data class ZodiacInfo(val name: String, val symbol: String, val element: String)

@Immutable
data class ChineseZodiacInfo(val animal: String, val element: String)

@Immutable
data class AgePeriod(val years: Int, val months: Int, val days: Int)

@Immutable
data class AgeBreakdown(
  val birthDate: CalendarDate,
  val targetDate: CalendarDate,
  val isValidRange: Boolean,
  val years: Int,
  val months: Int,
  val days: Int,
  val totalMonths: Long,
  val totalWeeks: Long,
  val remainingDaysAfterWeeks: Int,
  val totalDays: Long,
  val totalHours: Long,
  val totalMinutes: Long,
  val totalSeconds: Long,
  val liveHour: Int,
  val liveMinute: Int,
  val liveSecond: Int,
  val isLiveMode: Boolean,
  val yearProgressFraction: Float,
  val nextBirthdayDate: CalendarDate,
  val nextBirthdayMonths: Int,
  val nextBirthdayDays: Int,
  val daysUntilNextBirthday: Long,
  val nextBirthdayWeekday: String,
  val isBirthdayToday: Boolean,
  val turningAge: Int,
  val birthDayOfWeek: String,
  val westernZodiac: ZodiacInfo,
  val chineseZodiac: ChineseZodiacInfo,
  val birthstone: String,
  val birthFlower: String,
  val generationLabel: String,
  val approxHeartbeats: Long,
  val approxBreaths: Long,
  val fullMoonsWitnessed: Int,
)

enum class MilestoneCategory {
  DAYS,
  SECONDS,
  GOLDEN_BIRTHDAY,
  DECADE,
}

@Immutable
data class LifeMilestone(
  val id: String,
  val title: String,
  val subtitle: String,
  val targetDate: CalendarDate,
  val daysFromBirth: Long,
  val daysDeltaFromTarget: Long,
  val isReached: Boolean,
  val category: MilestoneCategory,
)

@Immutable
data class PlanetaryAge(
  val name: String,
  val orbitalPeriodDays: Double,
  val ageInPlanetYears: Double,
  val nextBirthdayDate: CalendarDate,
  val daysUntilNextBirthday: Long,
  val funFact: String,
)

@Immutable
data class DateComparisonResult(
  val dateA: CalendarDate,
  val dateB: CalendarDate,
  val olderLabel: String,
  val diffYears: Int,
  val diffMonths: Int,
  val diffDays: Int,
  val totalDaysApart: Long,
  val totalWeeksApart: Long,
  val totalHoursApart: Long,
  val ageAAsOfToday: AgeBreakdown,
  val ageBAsOfToday: AgeBreakdown,
)

object AgeCalculatorEngine {

  /**
   * Exact calendar period between [start] and [end] matching java.time.LocalDate.until().
   * Requires [start] <= [end].
   */
  fun periodBetween(start: CalendarDate, end: CalendarDate): AgePeriod {
    if (start > end) return AgePeriod(0, 0, 0)
    var totalMonths = (end.year * 12 + (end.month - 1)) - (start.year * 12 + (start.month - 1))
    var days = end.day - start.day
    if (totalMonths > 0 && days < 0) {
      totalMonths -= 1
      val calcDate = start.plusMonths(totalMonths)
      days = (end.toEpochDays() - calcDate.toEpochDays()).toInt()
    }
    val years = totalMonths / 12
    val months = totalMonths % 12
    return AgePeriod(years = years, months = months, days = days)
  }

  fun calculateAge(
    birthDate: CalendarDate,
    targetDate: CalendarDate,
    isLiveMode: Boolean = false,
    timeOfDay: Triple<Int, Int, Int> = Triple(0, 0, 0),
  ): AgeBreakdown {
    if (birthDate > targetDate) {
      return AgeBreakdown(
        birthDate = birthDate,
        targetDate = targetDate,
        isValidRange = false,
        years = 0,
        months = 0,
        days = 0,
        totalMonths = 0,
        totalWeeks = 0,
        remainingDaysAfterWeeks = 0,
        totalDays = 0,
        totalHours = 0,
        totalMinutes = 0,
        totalSeconds = 0,
        liveHour = 0,
        liveMinute = 0,
        liveSecond = 0,
        isLiveMode = isLiveMode,
        yearProgressFraction = 0f,
        nextBirthdayDate = birthDate,
        nextBirthdayMonths = 0,
        nextBirthdayDays = 0,
        daysUntilNextBirthday = 0,
        nextBirthdayWeekday = birthDate.weekday().displayName,
        isBirthdayToday = false,
        turningAge = 0,
        birthDayOfWeek = birthDate.weekday().displayName,
        westernZodiac = westernZodiacFor(birthDate),
        chineseZodiac = chineseZodiacFor(birthDate.year),
        birthstone = birthstoneFor(birthDate.month),
        birthFlower = birthFlowerFor(birthDate.month),
        generationLabel = generationFor(birthDate.year),
        approxHeartbeats = 0,
        approxBreaths = 0,
        fullMoonsWitnessed = 0,
      )
    }

    val period = periodBetween(birthDate, targetDate)
    val totalDays = targetDate.toEpochDays() - birthDate.toEpochDays()
    val totalMonths = period.years.toLong() * 12L + period.months.toLong()
    val totalWeeks = totalDays / 7L
    val remainingDaysAfterWeeks = (totalDays % 7L).toInt()

    val (hour, minute, second) = if (isLiveMode) timeOfDay else Triple(0, 0, 0)
    val extraSecondsToday = if (isLiveMode) hour * 3600L + minute * 60L + second else 0L
    val totalHours = totalDays * 24L + (if (isLiveMode) hour.toLong() else 0L)
    val totalMinutes = totalDays * 1440L + (if (isLiveMode) hour * 60L + minute else 0L)
    val totalSeconds = totalDays * 86_400L + extraSecondsToday

    // Next & last birthday relative to targetDate
    val candidateThisYear = birthDate.safeInYear(targetDate.year)
    val isBirthdayToday =
      targetDate.month == candidateThisYear.month && targetDate.day == candidateThisYear.day

    val nextBirthdayDate =
      if (candidateThisYear > targetDate) {
        candidateThisYear
      } else {
        birthDate.safeInYear(targetDate.year + 1)
      }

    val lastBirthdayDate =
      if (candidateThisYear <= targetDate) {
        candidateThisYear
      } else {
        birthDate.safeInYear(targetDate.year - 1)
      }

    val daysInCurrentAgeYear =
      (nextBirthdayDate.toEpochDays() - lastBirthdayDate.toEpochDays()).coerceAtLeast(1L)
    val daysElapsedThisAgeYear = (targetDate.toEpochDays() - lastBirthdayDate.toEpochDays())
    val yearProgress =
      if (isBirthdayToday) {
        1f
      } else {
        (daysElapsedThisAgeYear.toFloat() / daysInCurrentAgeYear.toFloat()).coerceIn(0f, 1f)
      }

    val nextBdayPeriod = periodBetween(targetDate, nextBirthdayDate)
    val daysUntilNextBday = nextBirthdayDate.toEpochDays() - targetDate.toEpochDays()
    val turningAge = if (isBirthdayToday) period.years + 1 else period.years + 1

    // Physiological & astronomical approximations
    val approxHeartbeats = totalMinutes * 72L
    val approxBreaths = totalMinutes * 16L
    val fullMoonsWitnessed = (totalDays / 29.530588).toInt()

    return AgeBreakdown(
      birthDate = birthDate,
      targetDate = targetDate,
      isValidRange = true,
      years = period.years,
      months = period.months,
      days = period.days,
      totalMonths = totalMonths,
      totalWeeks = totalWeeks,
      remainingDaysAfterWeeks = remainingDaysAfterWeeks,
      totalDays = totalDays,
      totalHours = totalHours,
      totalMinutes = totalMinutes,
      totalSeconds = totalSeconds,
      liveHour = hour,
      liveMinute = minute,
      liveSecond = second,
      isLiveMode = isLiveMode,
      yearProgressFraction = yearProgress,
      nextBirthdayDate = nextBirthdayDate,
      nextBirthdayMonths = nextBdayPeriod.months,
      nextBirthdayDays = nextBdayPeriod.days,
      daysUntilNextBirthday = daysUntilNextBday,
      nextBirthdayWeekday = nextBirthdayDate.weekday().displayName,
      isBirthdayToday = isBirthdayToday,
      turningAge = turningAge,
      birthDayOfWeek = birthDate.weekday().displayName,
      westernZodiac = westernZodiacFor(birthDate),
      chineseZodiac = chineseZodiacFor(birthDate.year),
      birthstone = birthstoneFor(birthDate.month),
      birthFlower = birthFlowerFor(birthDate.month),
      generationLabel = generationFor(birthDate.year),
      approxHeartbeats = approxHeartbeats,
      approxBreaths = approxBreaths,
      fullMoonsWitnessed = fullMoonsWitnessed,
    )
  }

  fun calculateMilestones(
    birthDate: CalendarDate,
    referenceDate: CalendarDate,
  ): List<LifeMilestone> {
    val refEpoch = referenceDate.toEpochDays()
    val birthEpoch = birthDate.toEpochDays()

    val dayMilestones =
      listOf(
        1_000L to "1,000 Days Old",
        5_000L to "5,000 Days Old",
        10_000L to "10,000 Days Old",
        15_000L to "15,000 Days Old",
        20_000L to "20,000 Days Old",
        25_000L to "25,000 Days Old",
        30_000L to "30,000 Days Old",
      ).map { (days, title) ->
        val date = birthDate.plusDays(days)
        val delta = date.toEpochDays() - refEpoch
        LifeMilestone(
          id = "days_$days",
          title = title,
          subtitle = "Solar day count milestone",
          targetDate = date,
          daysFromBirth = days,
          daysDeltaFromTarget = delta,
          isReached = delta <= 0L,
          category = MilestoneCategory.DAYS,
        )
      }

    // Second milestones: 500M seconds (~5787 days), 1B seconds (~11574 days), 2B seconds (~23148 days)
    val secondMilestones =
      listOf(
        500_000_000L to "500 Million Seconds",
        1_000_000_000L to "1 Billion Seconds",
        2_000_000_000L to "2 Billion Seconds",
      ).map { (secs, title) ->
        val days = secs / 86_400L
        val date = birthDate.plusDays(days)
        val delta = date.toEpochDays() - refEpoch
        LifeMilestone(
          id = "sec_$secs",
          title = title,
          subtitle = "${"%,d".format(days)} days since birth",
          targetDate = date,
          daysFromBirth = days,
          daysDeltaFromTarget = delta,
          isReached = delta <= 0L,
          category = MilestoneCategory.SECONDS,
        )
      }

    // Golden birthday (turning the age equal to birth day of month)
    val goldenYear = birthDate.year + birthDate.day
    val goldenDate = birthDate.safeInYear(goldenYear)
    val goldenDelta = goldenDate.toEpochDays() - refEpoch
    val goldenMilestone =
      LifeMilestone(
        id = "golden_${birthDate.day}",
        title = "Golden Birthday (Age ${birthDate.day})",
        subtitle = "Age matches birth day (${birthDate.day})",
        targetDate = goldenDate,
        daysFromBirth = goldenDate.toEpochDays() - birthEpoch,
        daysDeltaFromTarget = goldenDelta,
        isReached = goldenDelta <= 0L,
        category = MilestoneCategory.GOLDEN_BIRTHDAY,
      )

    // Key decade birthdays
    val decadeMilestones =
      listOf(18, 21, 30, 40, 50, 60, 75, 100).map { age ->
        val date = birthDate.safeInYear(birthDate.year + age)
        val delta = date.toEpochDays() - refEpoch
        LifeMilestone(
          id = "age_$age",
          title = "${age}th Birthday",
          subtitle = "Milestone birthday year",
          targetDate = date,
          daysFromBirth = date.toEpochDays() - birthEpoch,
          daysDeltaFromTarget = delta,
          isReached = delta <= 0L,
          category = MilestoneCategory.DECADE,
        )
      }

    return (dayMilestones + secondMilestones + goldenMilestone + decadeMilestones)
      .distinctBy { it.id }
      .sortedBy { it.targetDate.toEpochDays() }
  }

  fun calculatePlanetaryAges(
    birthDate: CalendarDate,
    targetDate: CalendarDate,
  ): List<PlanetaryAge> {
    val totalDays = (targetDate.toEpochDays() - birthDate.toEpochDays()).coerceAtLeast(0L).toDouble()

    data class PlanetSpec(val name: String, val periodDays: Double, val fact: String)

    val planets =
      listOf(
        PlanetSpec("Mercury", 87.9691, "Swift innermost world — 4.15 orbits per Earth year"),
        PlanetSpec("Venus", 224.701, "A Venutian year is shorter than a Venutian solar day"),
        PlanetSpec("Earth", 365.2425, "Our home solar reference orbit"),
        PlanetSpec("Mars", 686.980, "Seasons last nearly twice as long as Earth's"),
        PlanetSpec("Jupiter", 4332.59, "King of planets — 11.86 Earth years per orbit"),
        PlanetSpec("Saturn", 10759.22, "Ringed giant — 29.46 Earth years per orbit"),
        PlanetSpec("Uranus", 30688.5, "Tilted ice giant — 84 Earth years per revolution"),
        PlanetSpec("Neptune", 60195.0, "Outer blue world — 164.8 Earth years per orbit"),
      )

    return planets.map { spec ->
      val planetAge = totalDays / spec.periodDays
      val nextOrbitNumber = kotlin.math.floor(planetAge).toLong() + 1L
      val daysAtNextBirthday = kotlin.math.ceil(nextOrbitNumber * spec.periodDays).toLong()
      val nextBirthdayDate = birthDate.plusDays(daysAtNextBirthday)
      val daysRemaining = (nextBirthdayDate.toEpochDays() - targetDate.toEpochDays()).coerceAtLeast(0L)
      PlanetaryAge(
        name = spec.name,
        orbitalPeriodDays = spec.periodDays,
        ageInPlanetYears = planetAge,
        nextBirthdayDate = nextBirthdayDate,
        daysUntilNextBirthday = daysRemaining,
        funFact = spec.fact,
      )
    }
  }

  fun compareDates(
    dateA: CalendarDate,
    dateB: CalendarDate,
    today: CalendarDate,
  ): DateComparisonResult {
    val earlier = if (dateA <= dateB) dateA else dateB
    val later = if (dateA <= dateB) dateB else dateA
    val period = periodBetween(earlier, later)
    val totalDays = later.toEpochDays() - earlier.toEpochDays()
    val olderLabel =
      when {
        dateA == dateB -> "Both dates are identical"
        dateA < dateB -> "First date is older"
        else -> "Second date is older"
      }

    return DateComparisonResult(
      dateA = dateA,
      dateB = dateB,
      olderLabel = olderLabel,
      diffYears = period.years,
      diffMonths = period.months,
      diffDays = period.days,
      totalDaysApart = totalDays,
      totalWeeksApart = totalDays / 7L,
      totalHoursApart = totalDays * 24L,
      ageAAsOfToday = calculateAge(dateA, today),
      ageBAsOfToday = calculateAge(dateB, today),
    )
  }

  fun westernZodiacFor(date: CalendarDate): ZodiacInfo {
    val m = date.month
    val d = date.day
    return when {
      (m == 3 && d >= 21) || (m == 4 && d <= 19) -> ZodiacInfo("Aries", "♈", "Fire")
      (m == 4 && d >= 20) || (m == 5 && d <= 20) -> ZodiacInfo("Taurus", "♉", "Earth")
      (m == 5 && d >= 21) || (m == 6 && d <= 20) -> ZodiacInfo("Gemini", "♊", "Air")
      (m == 6 && d >= 21) || (m == 7 && d <= 22) -> ZodiacInfo("Cancer", "♋", "Water")
      (m == 7 && d >= 23) || (m == 8 && d <= 22) -> ZodiacInfo("Leo", "♌", "Fire")
      (m == 8 && d >= 23) || (m == 9 && d <= 22) -> ZodiacInfo("Virgo", "♍", "Earth")
      (m == 9 && d >= 23) || (m == 10 && d <= 22) -> ZodiacInfo("Libra", "♎", "Air")
      (m == 10 && d >= 23) || (m == 11 && d <= 21) -> ZodiacInfo("Scorpio", "♏", "Water")
      (m == 11 && d >= 22) || (m == 12 && d <= 21) -> ZodiacInfo("Sagittarius", "♐", "Fire")
      (m == 12 && d >= 22) || (m == 1 && d <= 19) -> ZodiacInfo("Capricorn", "♑", "Earth")
      (m == 1 && d >= 20) || (m == 2 && d <= 18) -> ZodiacInfo("Aquarius", "♒", "Air")
      else -> ZodiacInfo("Pisces", "♓", "Water")
    }
  }

  fun chineseZodiacFor(year: Int): ChineseZodiacInfo {
    val animals =
      listOf(
        "Rat",
        "Ox",
        "Tiger",
        "Rabbit",
        "Dragon",
        "Snake",
        "Horse",
        "Goat",
        "Monkey",
        "Rooster",
        "Dog",
        "Pig",
      )
    val elements = listOf("Wood", "Fire", "Earth", "Metal", "Water")
    val animalIdx = Math.floorMod(year - 1900, 12)
    val elementIdx = Math.floorMod((year - 4) / 2, 5)
    return ChineseZodiacInfo(animal = animals[animalIdx], element = elements[elementIdx])
  }

  fun birthstoneFor(month: Int): String =
    when (month) {
      1 -> "Garnet"
      2 -> "Amethyst"
      3 -> "Aquamarine"
      4 -> "Diamond"
      5 -> "Emerald"
      6 -> "Pearl & Alexandrite"
      7 -> "Ruby"
      8 -> "Peridot"
      9 -> "Sapphire"
      10 -> "Opal & Tourmaline"
      11 -> "Topaz & Citrine"
      12 -> "Turquoise & Tanzanite"
      else -> "Garnet"
    }

  fun birthFlowerFor(month: Int): String =
    when (month) {
      1 -> "Carnation"
      2 -> "Violet"
      3 -> "Daffodil"
      4 -> "Daisy"
      5 -> "Lily of the Valley"
      6 -> "Rose"
      7 -> "Larkspur"
      8 -> "Gladiolus"
      9 -> "Aster"
      10 -> "Marigold"
      11 -> "Chrysanthemum"
      12 -> "Narcissus"
      else -> "Rose"
    }

  fun generationFor(year: Int): String =
    when {
      year >= 2025 -> "Generation Beta"
      year in 2013..2024 -> "Generation Alpha"
      year in 1997..2012 -> "Generation Z"
      year in 1981..1996 -> "Millennial"
      year in 1965..1980 -> "Generation X"
      year in 1946..1964 -> "Baby Boomer"
      year in 1928..1945 -> "Silent Generation"
      else -> "Greatest Generation"
    }

  fun formatCompactNumber(value: Long): String {
    val absValue = abs(value)
    return when {
      absValue >= 1_000_000_000L -> String.format("%.2fB", value / 1_000_000_000.0)
      absValue >= 1_000_000L -> String.format("%.2fM", value / 1_000_000.0)
      else -> "%,d".format(value)
    }
  }
}
