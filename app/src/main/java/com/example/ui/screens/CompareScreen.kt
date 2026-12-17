package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.AgeBreakdown
import com.example.domain.DateComparisonResult
import com.example.ui.AgeUiState
import com.example.ui.DatePickerTarget
import com.example.ui.components.DatePickerFieldCard
import com.example.ui.components.MetricStatTile
import com.example.ui.components.SectionHeader
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun CompareScreen(
  uiState: AgeUiState,
  onOpenDatePicker: (DatePickerTarget) -> Unit,
  onSwapDates: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val result = uiState.comparisonResult

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        SectionHeader(
          title = stringResource(R.string.compare_title),
          icon = Icons.Rounded.CompareArrows,
        )
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          DatePickerFieldCard(
            label = stringResource(R.string.person_a_label),
            date = uiState.compareDateA,
            subtitle = "${uiState.compareDateA.weekday().displayName} • ${uiState.compareDateA.formatNumeric()}",
            icon = Icons.Rounded.Person,
            testTag = "compare_date_a_card",
            onClick = { onOpenDatePicker(DatePickerTarget.COMPARE_A) },
          )

          Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
          ) {
            FilledTonalIconButton(
              onClick = onSwapDates,
              modifier = Modifier.size(48.dp).testTag("swap_compare_dates_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.SwapVert,
                contentDescription = stringResource(R.string.cd_swap_dates),
              )
            }
          }

          DatePickerFieldCard(
            label = stringResource(R.string.person_b_label),
            date = uiState.compareDateB,
            subtitle = "${uiState.compareDateB.weekday().displayName} • ${uiState.compareDateB.formatNumeric()}",
            icon = Icons.Rounded.Event,
            testTag = "compare_date_b_card",
            onClick = { onOpenDatePicker(DatePickerTarget.COMPARE_B) },
          )
        }
      }

      item { ComparisonSummaryCard(result = result) }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          MetricStatTile(
            label = "Total Days Apart",
            value = "%,d".format(result.totalDaysApart),
            supporting = "Calendar difference",
            modifier = Modifier.weight(1f).testTag("compare_days_apart"),
            accentColor = MaterialTheme.colorScheme.primary,
          )
          MetricStatTile(
            label = "Total Weeks Apart",
            value = "%,d".format(result.totalWeeksApart),
            supporting = "%,d hours".format(result.totalHoursApart),
            modifier = Modifier.weight(1f).testTag("compare_weeks_apart"),
            accentColor = MaterialTheme.colorScheme.secondary,
          )
        }
      }

      item {
        IndividualAgesComparisonCard(
          ageA = result.ageAAsOfToday,
          ageB = result.ageBAsOfToday,
        )
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun ComparisonSummaryCard(result: DateComparisonResult) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("comparison_summary_card"),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.primaryContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
      ) {
        Text(
          text = result.olderLabel.uppercase(),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.Bottom,
      ) {
        DifferenceSegment(
          value = result.diffYears.toString(),
          unit = "YEARS",
        )
        DifferenceSegment(
          value = result.diffMonths.toString(),
          unit = "MONTHS",
        )
        DifferenceSegment(
          value = result.diffDays.toString(),
          unit = "DAYS",
        )
      }

      Text(
        text = "Exact gap between ${result.dateA.formatShort()} and ${result.dateB.formatShort()}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
      )
    }
  }
}

@Composable
private fun DifferenceSegment(value: String, unit: String) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = value,
      style =
        MaterialTheme.typography.displayMedium.copy(
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.Bold,
        ),
      color = MaterialTheme.colorScheme.onPrimaryContainer,
    )
    Text(
      text = unit,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
    )
  }
}

@Composable
private fun IndividualAgesComparisonCard(
  ageA: AgeBreakdown,
  ageB: AgeBreakdown,
) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("compare_individual_ages_card"),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Ages Today",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      CompareAgeRow(label = "First Date (${ageA.birthDate.formatShort()})", breakdown = ageA)
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      CompareAgeRow(label = "Second Date (${ageB.birthDate.formatShort()})", breakdown = ageB)

      if (ageA.isValidRange && ageB.isValidRange) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Combined Total Days",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "%,d days".format(ageA.totalDays + ageB.totalDays),
            style =
              MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }
    }
  }
}

@Composable
private fun CompareAgeRow(
  label: String,
  breakdown: AgeBreakdown,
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
    Text(
      text =
        if (breakdown.isValidRange) {
          "${breakdown.years}y ${breakdown.months}m ${breakdown.days}d"
        } else {
          "Future date"
        },
      style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
