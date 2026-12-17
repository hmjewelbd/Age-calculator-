package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.LifeMilestone
import com.example.domain.MilestoneCategory
import com.example.domain.PlanetaryAge
import com.example.ui.AgeUiState
import com.example.ui.MilestoneFilter
import com.example.ui.components.SectionHeader
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun MilestonesScreen(
  uiState: AgeUiState,
  onSelectFilter: (MilestoneFilter) -> Unit,
  modifier: Modifier = Modifier,
) {
  val filteredMilestones =
    remember(uiState.milestones, uiState.milestoneFilter) {
      when (uiState.milestoneFilter) {
        MilestoneFilter.ALL -> uiState.milestones
        MilestoneFilter.UPCOMING -> uiState.milestones.filter { !it.isReached }
        MilestoneFilter.REACHED -> uiState.milestones.filter { it.isReached }
      }
    }

  val nextUpcoming =
    remember(uiState.milestones) {
      uiState.milestones.firstOrNull { !it.isReached }
    }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWideLayout = maxWidth >= 760.dp

    if (isWideLayout) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
      ) {
        LazyColumn(
          modifier = Modifier.weight(1f),
          contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            SectionHeader(
              title = stringResource(R.string.milestones_title),
              icon = Icons.Rounded.Flag,
            )
          }
          if (nextUpcoming != null) {
            item { NextMilestoneSpotlightCard(milestone = nextUpcoming) }
          }
          item {
            MilestoneFilterRow(
              selected = uiState.milestoneFilter,
              onSelect = onSelectFilter,
            )
          }
          items(filteredMilestones, key = { it.id }) { milestone ->
            MilestoneTimelineCard(milestone = milestone)
          }
        }

        LazyColumn(
          modifier = Modifier.weight(1f),
          contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            SectionHeader(
              title = stringResource(R.string.planetary_ages_title),
              icon = Icons.Rounded.Public,
            )
          }
          items(uiState.planetaryAges, key = { it.name }) { planet ->
            PlanetaryAgeCard(planet = planet)
          }
        }
      }
    } else {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
          modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            SectionHeader(
              title = stringResource(R.string.milestones_title),
              icon = Icons.Rounded.Flag,
              trailing = {
                Text(
                  text = "DOB ${uiState.birthDate.formatShort()}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              },
            )
          }

          if (nextUpcoming != null) {
            item { NextMilestoneSpotlightCard(milestone = nextUpcoming) }
          }

          item {
            MilestoneFilterRow(
              selected = uiState.milestoneFilter,
              onSelect = onSelectFilter,
            )
          }

          items(filteredMilestones, key = { it.id }) { milestone ->
            MilestoneTimelineCard(milestone = milestone)
          }

          item {
            Spacer(modifier = Modifier.height(8.dp))
            SectionHeader(
              title = stringResource(R.string.planetary_ages_title),
              icon = Icons.Rounded.Public,
            )
          }

          items(uiState.planetaryAges, key = { it.name }) { planet ->
            PlanetaryAgeCard(planet = planet)
          }

          item { Spacer(modifier = Modifier.height(12.dp)) }
        }
      }
    }
  }
}

@Composable
private fun NextMilestoneSpotlightCard(milestone: LifeMilestone) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("next_milestone_spotlight"),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.primaryContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "NEXT BIG MILESTONE",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primary,
        ) {
          Text(
            text = "In %,d days".format(milestone.daysDeltaFromTarget),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = milestone.title,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
      )
      Text(
        text = "${milestone.targetDate.formatLong()} • ${milestone.subtitle}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
      )
    }
  }
}

@Composable
private fun MilestoneFilterRow(
  selected: MilestoneFilter,
  onSelect: (MilestoneFilter) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    MilestoneFilter.entries.forEach { filter ->
      val label =
        when (filter) {
          MilestoneFilter.ALL -> "All"
          MilestoneFilter.UPCOMING -> "Upcoming"
          MilestoneFilter.REACHED -> "Reached"
        }
      FilterChip(
        selected = selected == filter,
        onClick = { onSelect(filter) },
        label = { Text(label) },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
          ),
        modifier = Modifier.testTag("milestone_filter_${filter.name.lowercase()}"),
      )
    }
  }
}

@Composable
private fun MilestoneTimelineCard(milestone: LifeMilestone) {
  val statusColor =
    if (milestone.isReached) {
      MaterialTheme.colorScheme.secondary
    } else {
      MaterialTheme.colorScheme.primary
    }

  val badgeContainer =
    if (milestone.isReached) {
      MaterialTheme.colorScheme.secondaryContainer
    } else {
      MaterialTheme.colorScheme.surfaceVariant
    }

  val badgeTextColor =
    if (milestone.isReached) {
      MaterialTheme.colorScheme.onSecondaryContainer
    } else {
      MaterialTheme.colorScheme.onSurfaceVariant
    }

  Surface(
    modifier = Modifier.fillMaxWidth().testTag("milestone_card_${milestone.id}"),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = statusColor.copy(alpha = 0.14f),
        modifier = Modifier.size(40.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector =
              if (milestone.isReached) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
            contentDescription = null,
            tint = statusColor,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = milestone.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = milestone.targetDate.formatShort(),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (milestone.category == MilestoneCategory.GOLDEN_BIRTHDAY) {
          Text(
            text = milestone.subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = badgeContainer,
      ) {
        val deltaText =
          when {
            milestone.daysDeltaFromTarget == 0L -> "Today!"
            milestone.isReached -> "%,d d ago".format(-milestone.daysDeltaFromTarget)
            else -> "In %,d d".format(milestone.daysDeltaFromTarget)
          }
        Text(
          text = deltaText,
          style = MaterialTheme.typography.labelMedium,
          color = badgeTextColor,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
      }
    }
  }
}

@Composable
private fun PlanetaryAgeCard(planet: PlanetaryAge) {
  val accentColor =
    when (planet.name) {
      "Mercury" -> Color(0xFFD97706)
      "Venus" -> Color(0xFFEAB308)
      "Earth" -> Color(0xFF0D9488)
      "Mars" -> Color(0xFFDC2626)
      "Jupiter" -> Color(0xFFEA580C)
      "Saturn" -> Color(0xFFCA8A04)
      "Uranus" -> Color(0xFF0284C7)
      else -> Color(0xFF4F46E5)
    }

  Surface(
    modifier = Modifier.fillMaxWidth().testTag("planet_card_${planet.name.lowercase()}"),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier = Modifier.size(42.dp).clip(CircleShape).background(accentColor.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(accentColor))
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = planet.name,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = planet.funFact,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = "Next orbit: ${planet.nextBirthdayDate.formatShort()} (${planet.daysUntilNextBirthday}d)",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
        )
      }

      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = String.format("%.2f", planet.ageInPlanetYears),
          style =
            MaterialTheme.typography.headlineSmall.copy(
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
            ),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "ORBITS",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
