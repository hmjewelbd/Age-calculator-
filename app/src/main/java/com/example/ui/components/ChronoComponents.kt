package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AgeBreakdown
import com.example.domain.CalendarDate
import com.example.ui.theme.ChronoDialDeep
import com.example.ui.theme.ChronoDialGold
import com.example.ui.theme.ChronoDialGoldSoft
import com.example.ui.theme.ChronoDialIvory
import com.example.ui.theme.ChronoDialWarm
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun HeroChronographCard(
  breakdown: AgeBreakdown,
  modifier: Modifier = Modifier,
) {
  val animatedProgress by
    animateFloatAsState(
      targetValue = if (breakdown.isValidRange) breakdown.yearProgressFraction else 0f,
      animationSpec = spring(stiffness = 220f, dampingRatio = 0.85f),
      label = "yearProgress",
    )

  Card(
    modifier = modifier.fillMaxWidth().testTag("hero_age_card"),
    shape = MaterialTheme.shapes.large,
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.linearGradient(
              colors = listOf(ChronoDialDeep, ChronoDialWarm),
            ),
          ),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_celestial_chronograph_1797165521222),
        contentDescription = stringResource(R.string.cd_celestial_banner),
        contentScale = ContentScale.Crop,
        alpha = 0.30f,
        modifier = Modifier.matchParentSize(),
      )

      Box(
        modifier =
          Modifier.matchParentSize()
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    ChronoDialDeep.copy(alpha = 0.72f),
                    ChronoDialDeep.copy(alpha = 0.52f),
                    ChronoDialWarm.copy(alpha = 0.86f),
                  ),
              ),
            ),
      )

      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = stringResource(R.string.header_subtitle),
              style = MaterialTheme.typography.labelSmall,
              color = ChronoDialGoldSoft.copy(alpha = 0.85f),
            )
            Text(
              text =
                if (breakdown.isValidRange) {
                  "As of ${breakdown.targetDate.formatShort()}"
                } else {
                  "Check Date Range"
                },
              style = MaterialTheme.typography.titleMedium,
              color = ChronoDialIvory,
            )
          }

          AnimatedVisibility(
            visible = breakdown.isLiveMode && breakdown.isValidRange,
            enter = fadeIn(),
            exit = fadeOut(),
          ) {
            Surface(
              shape = CircleShape,
              color = ChronoDialGold.copy(alpha = 0.16f),
              border = BorderStroke(1.dp, ChronoDialGold.copy(alpha = 0.45f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Box(
                  modifier = Modifier.size(7.dp).clip(CircleShape).background(ChronoDialGold),
                )
                Text(
                  text =
                    "%02d:%02d:%02d".format(
                      breakdown.liveHour,
                      breakdown.liveMinute,
                      breakdown.liveSecond,
                    ),
                  style = MaterialTheme.typography.labelMedium,
                  color = ChronoDialGoldSoft,
                )
              }
            }
          }
        }

        if (!breakdown.isValidRange) {
          Text(
            text = stringResource(R.string.invalid_date_range),
            style = MaterialTheme.typography.bodyLarge,
            color = ChronoDialGoldSoft,
          )
        } else {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(18.dp),
              verticalAlignment = Alignment.Bottom,
            ) {
              HeroAgeSegment(
                value = breakdown.years.toString(),
                unit = stringResource(R.string.years_unit),
                isPrimary = true,
              )
              HeroAgeSegment(
                value = breakdown.months.toString(),
                unit = stringResource(R.string.months_unit),
                isPrimary = false,
              )
              HeroAgeSegment(
                value = breakdown.days.toString(),
                unit = stringResource(R.string.days_unit),
                isPrimary = false,
              )
            }

            YearOrbitalDial(
              progress = animatedProgress,
              percentageText = "${(animatedProgress * 100f).roundToInt()}%",
              modifier = Modifier.size(76.dp),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Born ${breakdown.birthDayOfWeek}",
              style = MaterialTheme.typography.bodySmall,
              color = ChronoDialIvory.copy(alpha = 0.80f),
            )
            Text(
              text = "${breakdown.westernZodiac.symbol} ${breakdown.westernZodiac.name} • ${breakdown.generationLabel}",
              style = MaterialTheme.typography.bodySmall,
              color = ChronoDialGoldSoft.copy(alpha = 0.90f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HeroAgeSegment(
  value: String,
  unit: String,
  isPrimary: Boolean,
) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = value,
      style =
        if (isPrimary) {
          MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum")
        } else {
          MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum")
        },
      color = if (isPrimary) ChronoDialGold else ChronoDialIvory,
    )
    Text(
      text = unit.uppercase(),
      style = MaterialTheme.typography.labelSmall,
      color = ChronoDialIvory.copy(alpha = 0.72f),
    )
  }
}

@Composable
fun YearOrbitalDial(
  progress: Float,
  percentageText: String,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val strokeWidth = 6.dp.toPx()
      val diameter = size.minDimension - strokeWidth
      val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
      val arcSize = Size(diameter, diameter)

      drawArc(
        color = ChronoDialIvory.copy(alpha = 0.16f),
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
      )

      val sweep = 360f * progress.coerceIn(0f, 1f)
      drawArc(
        color = ChronoDialGold,
        startAngle = -90f,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
      )

      val angleRad = Math.toRadians((-90f + sweep).toDouble())
      val radius = diameter / 2f
      val center = Offset(size.width / 2f, size.height / 2f)
      val markerX = center.x + (radius * cos(angleRad)).toFloat()
      val markerY = center.y + (radius * sin(angleRad)).toFloat()
      drawCircle(
        color = ChronoDialIvory,
        radius = 3.5.dp.toPx(),
        center = Offset(markerX, markerY),
      )
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = percentageText,
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = ChronoDialIvory,
      )
      Text(
        text = "YR",
        style = MaterialTheme.typography.labelSmall,
        color = ChronoDialGoldSoft.copy(alpha = 0.8f),
      )
    }
  }
}

@Composable
fun DatePickerFieldCard(
  label: String,
  date: CalendarDate,
  subtitle: String,
  icon: ImageVector,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  trailingBadge: (@Composable () -> Unit)? = null,
) {
  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onClick)
        .testTag(testTag),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(44.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = date.formatShort(),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (trailingBadge != null) {
        trailingBadge()
      } else {
        Icon(
          imageVector = Icons.Rounded.EditCalendar,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@Composable
fun NextBirthdayCard(
  breakdown: AgeBreakdown,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth().testTag("next_birthday_card"),
    shape = MaterialTheme.shapes.medium,
    color =
      if (breakdown.isBirthdayToday) {
        MaterialTheme.colorScheme.primaryContainer
      } else {
        MaterialTheme.colorScheme.surface
      },
    border =
      BorderStroke(
        1.dp,
        if (breakdown.isBirthdayToday) {
          MaterialTheme.colorScheme.primary
        } else {
          MaterialTheme.colorScheme.outlineVariant
        },
      ),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.size(38.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector =
                  if (breakdown.isBirthdayToday) Icons.Rounded.AutoAwesome else Icons.Rounded.Cake,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp),
              )
            }
          }

          Column {
            Text(
              text =
                if (breakdown.isBirthdayToday) {
                  stringResource(R.string.birthday_today_banner)
                } else {
                  stringResource(R.string.next_birthday_title)
                },
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text =
                "${breakdown.nextBirthdayWeekday}, ${breakdown.nextBirthdayDate.formatShort()} • Turning ${breakdown.turningAge}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        if (!breakdown.isBirthdayToday) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
          ) {
            Text(
              text = "${breakdown.daysUntilNextBirthday}d",
              style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
        }
      }

      if (!breakdown.isBirthdayToday) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${breakdown.nextBirthdayMonths} months, ${breakdown.nextBirthdayDays} days remaining",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${(breakdown.yearProgressFraction * 100f).roundToInt()}% elapsed",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
          )
        }

        LinearProgressIndicator(
          progress = { breakdown.yearProgressFraction },
          modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
          color = MaterialTheme.colorScheme.secondary,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
      }
    }
  }
}

@Composable
fun MetricStatTile(
  label: String,
  value: String,
  supporting: String? = null,
  modifier: Modifier = Modifier,
  accentColor: Color = MaterialTheme.colorScheme.primary,
) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(accentColor))
        Text(
          text = label.uppercase(),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = value,
        style =
          MaterialTheme.typography.titleLarge.copy(
            fontFamily = JetBrainsMonoFontFamily,
            fontFeatureSettings = "tnum",
          ),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (supporting != null) {
        Text(
          text = supporting,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun SectionHeader(
  title: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  trailing: (@Composable () -> Unit)? = null,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }
    if (trailing != null) {
      trailing()
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChronoDatePickerModal(
  initialDate: CalendarDate,
  title: String,
  onDateConfirmed: (CalendarDate) -> Unit,
  onDismiss: () -> Unit,
) {
  val datePickerState =
    rememberDatePickerState(
      initialSelectedDateMillis = initialDate.toUtcMillis(),
      yearRange = 1900..2150,
    )

  DatePickerDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      TextButton(
        onClick = {
          val millis = datePickerState.selectedDateMillis
          if (millis != null) {
            onDateConfirmed(CalendarDate.fromUtcMillis(millis))
          } else {
            onDismiss()
          }
        },
        modifier = Modifier.testTag("date_picker_confirm_button"),
      ) {
        Text("Apply")
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("date_picker_cancel_button"),
      ) {
        Text("Cancel")
      }
    },
  ) {
    DatePicker(
      state = datePickerState,
      title = {
        Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
          modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp),
        )
      },
      showModeToggle = true,
    )
  }
}

@Composable
fun QuickPresetChipRow(
  label: String,
  presets: List<Pair<String, CalendarDate>>,
  selectedDate: CalendarDate,
  onSelect: (CalendarDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = Icons.Outlined.CalendarMonth,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(16.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.width(2.dp))
    presets.forEach { (chipTitle, presetDate) ->
      val selected = selectedDate == presetDate
      Surface(
        shape = CircleShape,
        color =
          if (selected) {
            MaterialTheme.colorScheme.primaryContainer
          } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
          },
        border =
          BorderStroke(
            1.dp,
            if (selected) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.outlineVariant
            },
          ),
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable { onSelect(presetDate) }
            .testTag("preset_chip_${chipTitle.lowercase().replace(" ", "_")}"),
      ) {
        Text(
          text = chipTitle,
          style = MaterialTheme.typography.labelLarge,
          color =
            if (selected) {
              MaterialTheme.colorScheme.onPrimaryContainer
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
      }
    }
  }
}
