package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AgeViewModel
import com.example.ui.AppTab
import com.example.ui.DatePickerTarget
import com.example.ui.components.ChronoDatePickerModal
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.MilestonesScreen
import com.example.ui.theme.AgeCalculatorTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      AgeCalculatorTheme {
        AgeCalculatorApp()
      }
    }
  }
}

private data class NavDestination(
  val tab: AppTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val NAV_DESTINATIONS =
  listOf(
    NavDestination(
      tab = AppTab.CALCULATOR,
      labelRes = R.string.nav_calculator,
      selectedIcon = Icons.Rounded.Calculate,
      unselectedIcon = Icons.Outlined.Calculate,
      testTag = "nav_tab_calculator",
    ),
    NavDestination(
      tab = AppTab.MILESTONES,
      labelRes = R.string.nav_milestones,
      selectedIcon = Icons.Rounded.AutoAwesome,
      unselectedIcon = Icons.Outlined.AutoAwesome,
      testTag = "nav_tab_milestones",
    ),
    NavDestination(
      tab = AppTab.COMPARE,
      labelRes = R.string.nav_compare,
      selectedIcon = Icons.Rounded.CompareArrows,
      unselectedIcon = Icons.Outlined.CompareArrows,
      testTag = "nav_tab_compare",
    ),
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgeCalculatorApp(
  ageViewModel: AgeViewModel = viewModel(),
) {
  val uiState by ageViewModel.uiState.collectAsStateWithLifecycle()

  if (uiState.selectedTab != AppTab.CALCULATOR) {
    BackHandler {
      ageViewModel.selectTab(AppTab.CALCULATOR)
    }
  }

  val activePicker = uiState.activePickerTarget
  if (activePicker != null) {
    val (title, initialDate) =
      when (activePicker) {
        DatePickerTarget.BIRTH_DATE ->
          stringResource(R.string.cd_select_dob) to uiState.birthDate
        DatePickerTarget.TARGET_DATE ->
          stringResource(R.string.cd_select_target_date) to uiState.targetDate
        DatePickerTarget.COMPARE_A ->
          stringResource(R.string.person_a_label) to uiState.compareDateA
        DatePickerTarget.COMPARE_B ->
          stringResource(R.string.person_b_label) to uiState.compareDateB
      }
    ChronoDatePickerModal(
      initialDate = initialDate,
      title = title,
      onDateConfirmed = { selected ->
        ageViewModel.onDateSelected(activePicker, selected)
      },
      onDismiss = { ageViewModel.dismissDatePicker() },
    )
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      topBar = {
        CenterAlignedTopAppBar(
          title = {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.headlineSmall,
            )
          },
          colors =
            TopAppBarDefaults.centerAlignedTopAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
              titleContentColor = MaterialTheme.colorScheme.onBackground,
            ),
        )
      },
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
          ) {
            NAV_DESTINATIONS.forEach { dest ->
              val selected = uiState.selectedTab == dest.tab
              NavigationBarItem(
                selected = selected,
                onClick = { ageViewModel.selectTab(dest.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                  )
                },
                label = { Text(stringResource(dest.labelRes)) },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                  ),
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      ) {
        if (useNavRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            NAV_DESTINATIONS.forEach { dest ->
              val selected = uiState.selectedTab == dest.tab
              NavigationRailItem(
                selected = selected,
                onClick = { ageViewModel.selectTab(dest.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                  )
                },
                label = { Text(stringResource(dest.labelRes)) },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                  ),
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          Crossfade(
            targetState = uiState.selectedTab,
            label = "tabTransition",
          ) { tab ->
            when (tab) {
              AppTab.CALCULATOR ->
                CalculatorScreen(
                  uiState = uiState,
                  onOpenDatePicker = ageViewModel::openDatePicker,
                  onToggleLiveToday = ageViewModel::setUseLiveToday,
                  onApplyBirthPreset = ageViewModel::applyBirthDatePreset,
                )
              AppTab.MILESTONES ->
                MilestonesScreen(
                  uiState = uiState,
                  onSelectFilter = ageViewModel::setMilestoneFilter,
                )
              AppTab.COMPARE ->
                CompareScreen(
                  uiState = uiState,
                  onOpenDatePicker = ageViewModel::openDatePicker,
                  onSwapDates = ageViewModel::swapComparisonDates,
                )
            }
          }
        }
      }
    }
  }
}
