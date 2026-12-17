package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.AgeBreakdown
import com.example.domain.AgeCalculatorEngine
import com.example.domain.CalendarDate
import com.example.ui.AgeUiState
import com.example.ui.DatePickerTarget
import com.example.ui.components.DatePickerFieldCard
import com.example.ui.components.HeroChronographCard
import com.example.ui.components.MetricStatTile
import com.example.ui.components.NextBirthdayCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun CalculatorScreen(
  uiState: AgeUiState,
  onOpenDatePicker: (DatePickerTarget) -> Unit,
  onToggleLiveToday: (Boolean) -> Unit,
  onApplyBirthPreset: (CalendarDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWideLayout = maxWidth >= 720.dp

    if (isWideLayout) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
      ) {
        LazyColumn(
          modifier = Modifier.weight(1f),
          contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          item {
            HeroChronographCard(breakdown = uiState.ageBreakdown)
          }
          item {
            DateInputsSection(
              uiState = uiState,
              onOpenDatePicker = onOpenDatePicker,
              onToggleLiveToday = onToggleLiveToday,
              onApplyBirthPreset = onApplyBirthPreset,
            )
          }
          if (uiState.ageBreakdown.isValidRange) {
            item {
              NextBirthdayCard(breakdown = uiState.ageBreakdown)
            }
          }
        }

        LazyColumn(
          modifier = Modifier.weight(1f),
          contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          if (uiState.ageBreakdown.isValidRange) {
            item {
              LifetimeBreakdownSection(breakdown = uiState.ageBreakdown)
            }
            item {
              VitalityHighlightsCard(breakdown = uiState.ageBreakdown)
            }
            item {
              BirthProfileCard(breakdown = uiState.ageBreakdown)
            }
          }
        }
      }
    } else {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
          modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          item {
            HeroChronographCard(breakdown = uiState.ageBreakdown)
          }
          item {
            DateInputsSection(
              uiState = uiState,
              onOpenDatePicker = onOpenDatePicker,
              onToggleLiveToday = onToggleLiveToday,
              onApplyBirthPreset = onApplyBirthPreset,
            )
          }
          if (uiState.ageBreakdown.isValidRange) {
            item {
              NextBirthdayCard(breakdown = uiState.ageBreakdown)
            }
            item {
              LifetimeBreakdownSection(breakdown = uiState.ageBreakdown)
            }
            item {
              VitalityHighlightsCard(breakdown = uiState.ageBreakdown)
            }
            item {
              BirthProfileCard(breakdown = uiState.ageBreakdown)
            }
          }
          item { Spacer(modifier = Modifier.height(8.dp)) }
        }
      }
    }
  }
}

@Composable
private fun DateInputsSection(
  uiState: AgeUiState,
  onOpenDatePicker: (DatePickerTarget) -> Unit,
  onToggleLiveToday: (Boolean) -> Unit,
  onApplyBirthPreset: (CalendarDate) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    DatePickerFieldCard(
      label = stringResource(R.string.dob_label),
      date = uiState.birthDate,
      subtitle = "${uiState.birthDate.weekday().displayName} • ${uiState.birthDate.formatNumeric()}",
      icon = Icons.Rounded.Cake,
      testTag = "dob_selector_card",
      onClick = { onOpenDatePicker(DatePickerTarget.BIRTH_DATE) },
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val presets =
        listOf(
          "1990" to CalendarDate(1990, 5, 12),
          "1998" to CalendarDate(1998, 6, 15),
          "2005" to CalendarDate(2005, 9, 24),
        )
      Text(
        text = "Samples:",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      presets.forEach { (label, date) ->
        val selected = uiState.birthDate == date
        Surface(
          shape = CircleShape,
          color =
            if (selected) {
              MaterialTheme.colorScheme.primaryContainer
            } else {
              MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            },
          border =
            BorderStroke(
              1.dp,
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outlineVariant,
            ),
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(CircleShape)
              .clickable { onApplyBirthPreset(date) }
              .testTag("dob_preset_$label"),
        ) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color =
              if (selected) MaterialTheme.colorScheme.onPrimaryContainer
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }
    }

    DatePickerFieldCard(
      label = stringResource(R.string.target_date_label),
      date = uiState.targetDate,
      subtitle =
        if (uiState.useLiveToday) {
          "Live clock synced to today (${uiState.targetDate.weekday().shortName})"
        } else {
          "Custom reference date (${uiState.targetDate.weekday().displayName})"
        },
      icon = Icons.Rounded.Event,
      testTag = "target_date_selector_card",
      onClick = { onOpenDatePicker(DatePickerTarget.TARGET_DATE) },
      trailingBadge = {
        if (!uiState.useLiveToday) {
          IconButton(
            onClick = { onToggleLiveToday(true) },
            modifier = Modifier.testTag("reset_today_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.cd_reset_today),
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
      },
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      FilterChip(
        selected = uiState.useLiveToday,
        onClick = { onToggleLiveToday(true) },
        label = { Text(stringResource(R.string.today_live_chip)) },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Schedule,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
        },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
          ),
        modifier = Modifier.testTag("live_today_chip"),
      )
      FilterChip(
        selected = !uiState.useLiveToday,
        onClick = { onOpenDatePicker(DatePickerTarget.TARGET_DATE) },
        label = { Text(stringResource(R.string.custom_date_chip)) },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Event,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
        },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
          ),
        modifier = Modifier.testTag("custom_date_chip"),
      )
    }
  }
}

@Composable
private fun LifetimeBreakdownSection(breakdown: AgeBreakdown) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SectionHeader(
      title = stringResource(R.string.lifetime_breakdown_title),
      icon = Icons.Rounded.HourglassBottom,
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      MetricStatTile(
        label = "Total Months",
        value = "%,d".format(breakdown.totalMonths),
        supporting = "+${breakdown.days} extra days",
        modifier = Modifier.weight(1f).testTag("stat_total_months"),
        accentColor = MaterialTheme.colorScheme.primary,
      )
      MetricStatTile(
        label = "Total Weeks",
        value = "%,d".format(breakdown.totalWeeks),
        supporting = "+${breakdown.remainingDaysAfterWeeks} extra days",
        modifier = Modifier.weight(1f).testTag("stat_total_weeks"),
        accentColor = MaterialTheme.colorScheme.secondary,
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      MetricStatTile(
        label = "Total Days",
        value = "%,d".format(breakdown.totalDays),
        supporting = "Solar rotations",
        modifier = Modifier.weight(1f).testTag("stat_total_days"),
        accentColor = MaterialTheme.colorScheme.primary,
      )
      MetricStatTile(
        label = "Total Hours",
        value = "%,d".format(breakdown.totalHours),
        supporting = if (breakdown.isLiveMode) "Live updating" else "At 00:00",
        modifier = Modifier.weight(1f).testTag("stat_total_hours"),
        accentColor = MaterialTheme.colorScheme.secondary,
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      MetricStatTile(
        label = "Total Minutes",
        value = "%,d".format(breakdown.totalMinutes),
        supporting = "Minutes lived",
        modifier = Modifier.weight(1f).testTag("stat_total_minutes"),
        accentColor = MaterialTheme.colorScheme.tertiary,
      )
      MetricStatTile(
        label = "Total Seconds",
        value = AgeCalculatorEngine.formatCompactNumber(breakdown.totalSeconds),
        supporting = "%,d s".format(breakdown.totalSeconds),
        modifier = Modifier.weight(1f).testTag("stat_total_seconds"),
        accentColor = MaterialTheme.colorScheme.primary,
      )
    }
  }
}

@Composable
private fun VitalityHighlightsCard(breakdown: AgeBreakdown) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("vitality_highlights_card"),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Favorite,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "Estimated Life Rhythms",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        RhythmMetricItem(
          label = "Heartbeats",
          value = AgeCalculatorEngine.formatCompactNumber(breakdown.approxHeartbeats),
          note = "~72 bpm avg",
          modifier = Modifier.weight(1f),
        )
        RhythmMetricItem(
          label = "Breaths",
          value = AgeCalculatorEngine.formatCompactNumber(breakdown.approxBreaths),
          note = "~16 / min",
          modifier = Modifier.weight(1f),
        )
        RhythmMetricItem(
          label = "Full Moons",
          value = "%,d".format(breakdown.fullMoonsWitnessed),
          note = "Lunar cycles",
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun RhythmMetricItem(
  label: String,
  value: String,
  note: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style =
        MaterialTheme.typography.titleLarge.copy(
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.Bold,
        ),
      color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
      text = note,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.secondary,
    )
  }
}

@Composable
private fun BirthProfileCard(breakdown: AgeBreakdown) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("birth_profile_card"),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = stringResource(R.string.birth_profile_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      ProfileAttributeRow(
        label = "Day of Week Born",
        value = breakdown.birthDayOfWeek,
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      ProfileAttributeRow(
        label = "Western Zodiac",
        value =
          "${breakdown.westernZodiac.symbol} ${breakdown.westernZodiac.name} (${breakdown.westernZodiac.element})",
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      ProfileAttributeRow(
        label = "Chinese Zodiac",
        value = "${breakdown.chineseZodiac.element} ${breakdown.chineseZodiac.animal}",
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      ProfileAttributeRow(
        label = "Birthstone & Flower",
        value = "${breakdown.birthstone} • ${breakdown.birthFlower}",
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      ProfileAttributeRow(
        label = "Generation",
        value = breakdown.generationLabel,
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      ProfileAttributeRow(
        label = "Leap Year Birth",
        value = if (CalendarDate.isLeapYear(breakdown.birthDate.year)) "Yes (366 days)" else "No (365 days)",
      )
    }
  }
}

@Composable
private fun ProfileAttributeRow(
  label: String,
  value: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (label == "Full Moons") {
        Icon(
          imageVector = Icons.Rounded.NightsStay,
          contentDescription = null,
          modifier = Modifier.size(14.dp),
        )
      }
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
