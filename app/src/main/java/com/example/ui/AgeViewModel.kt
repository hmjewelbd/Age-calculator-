package com.example.ui

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.AgeBreakdown
import com.example.domain.AgeCalculatorEngine
import com.example.domain.CalendarDate
import com.example.domain.DateComparisonResult
import com.example.domain.LifeMilestone
import com.example.domain.PlanetaryAge
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AppTab {
  CALCULATOR,
  MILESTONES,
  COMPARE,
}

enum class DatePickerTarget {
  BIRTH_DATE,
  TARGET_DATE,
  COMPARE_A,
  COMPARE_B,
}

enum class MilestoneFilter {
  ALL,
  UPCOMING,
  REACHED,
}

@Immutable
data class AgeUiState(
  val selectedTab: AppTab = AppTab.CALCULATOR,
  val birthDate: CalendarDate = CalendarDate(1998, 6, 15),
  val targetDate: CalendarDate = CalendarDate.todayLocal(),
  val useLiveToday: Boolean = true,
  val activePickerTarget: DatePickerTarget? = null,
  val ageBreakdown: AgeBreakdown =
    AgeCalculatorEngine.calculateAge(
      birthDate = CalendarDate(1998, 6, 15),
      targetDate = CalendarDate.todayLocal(),
      isLiveMode = true,
      timeOfDay = CalendarDate.currentTimeOfDay(),
    ),
  val milestones: List<LifeMilestone> =
    AgeCalculatorEngine.calculateMilestones(
      birthDate = CalendarDate(1998, 6, 15),
      referenceDate = CalendarDate.todayLocal(),
    ),
  val milestoneFilter: MilestoneFilter = MilestoneFilter.ALL,
  val planetaryAges: List<PlanetaryAge> =
    AgeCalculatorEngine.calculatePlanetaryAges(
      birthDate = CalendarDate(1998, 6, 15),
      targetDate = CalendarDate.todayLocal(),
    ),
  val compareDateA: CalendarDate = CalendarDate(1995, 4, 22),
  val compareDateB: CalendarDate = CalendarDate(2000, 11, 8),
  val comparisonResult: DateComparisonResult =
    AgeCalculatorEngine.compareDates(
      dateA = CalendarDate(1995, 4, 22),
      dateB = CalendarDate(2000, 11, 8),
      today = CalendarDate.todayLocal(),
    ),
)

class AgeViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(AgeUiState())
  val uiState: StateFlow<AgeUiState> = _uiState.asStateFlow()

  init {
    startLiveClock()
  }

  private fun startLiveClock() {
    viewModelScope.launch {
      while (isActive) {
        delay(1000L)
        _uiState.update { state ->
          if (!state.useLiveToday) {
            state
          } else {
            val today = CalendarDate.todayLocal()
            val timeOfDay = CalendarDate.currentTimeOfDay()
            recomputeState(
              state.copy(
                targetDate = today,
                ageBreakdown =
                  AgeCalculatorEngine.calculateAge(
                    birthDate = state.birthDate,
                    targetDate = today,
                    isLiveMode = true,
                    timeOfDay = timeOfDay,
                  ),
              ),
              recomputeCollections = today != state.targetDate,
            )
          }
        }
      }
    }
  }

  fun selectTab(tab: AppTab) {
    _uiState.update { it.copy(selectedTab = tab) }
  }

  fun openDatePicker(target: DatePickerTarget) {
    _uiState.update { it.copy(activePickerTarget = target) }
  }

  fun dismissDatePicker() {
    _uiState.update { it.copy(activePickerTarget = null) }
  }

  fun onDateSelected(target: DatePickerTarget, date: CalendarDate) {
    _uiState.update { state ->
      val updated =
        when (target) {
          DatePickerTarget.BIRTH_DATE -> state.copy(birthDate = date, activePickerTarget = null)
          DatePickerTarget.TARGET_DATE ->
            state.copy(
              targetDate = date,
              useLiveToday = false,
              activePickerTarget = null,
            )
          DatePickerTarget.COMPARE_A -> state.copy(compareDateA = date, activePickerTarget = null)
          DatePickerTarget.COMPARE_B -> state.copy(compareDateB = date, activePickerTarget = null)
        }
      recomputeState(updated, recomputeCollections = true)
    }
  }

  fun setUseLiveToday(enabled: Boolean) {
    _uiState.update { state ->
      val newTarget = if (enabled) CalendarDate.todayLocal() else state.targetDate
      recomputeState(
        state.copy(useLiveToday = enabled, targetDate = newTarget),
        recomputeCollections = true,
      )
    }
  }

  fun applyBirthDatePreset(date: CalendarDate) {
    _uiState.update { state ->
      recomputeState(state.copy(birthDate = date), recomputeCollections = true)
    }
  }

  fun setMilestoneFilter(filter: MilestoneFilter) {
    _uiState.update { it.copy(milestoneFilter = filter) }
  }

  fun swapComparisonDates() {
    _uiState.update { state ->
      recomputeState(
        state.copy(
          compareDateA = state.compareDateB,
          compareDateB = state.compareDateA,
        ),
        recomputeCollections = true,
      )
    }
  }

  private fun recomputeState(
    state: AgeUiState,
    recomputeCollections: Boolean,
  ): AgeUiState {
    val today = CalendarDate.todayLocal()
    val effectiveTarget = if (state.useLiveToday) today else state.targetDate
    val timeOfDay = if (state.useLiveToday) CalendarDate.currentTimeOfDay() else Triple(0, 0, 0)
    val breakdown =
      AgeCalculatorEngine.calculateAge(
        birthDate = state.birthDate,
        targetDate = effectiveTarget,
        isLiveMode = state.useLiveToday,
        timeOfDay = timeOfDay,
      )
    return if (recomputeCollections) {
      state.copy(
        targetDate = effectiveTarget,
        ageBreakdown = breakdown,
        milestones = AgeCalculatorEngine.calculateMilestones(state.birthDate, effectiveTarget),
        planetaryAges =
          AgeCalculatorEngine.calculatePlanetaryAges(state.birthDate, effectiveTarget),
        comparisonResult =
          AgeCalculatorEngine.compareDates(state.compareDateA, state.compareDateB, today),
      )
    } else {
      state.copy(targetDate = effectiveTarget, ageBreakdown = breakdown)
    }
  }
}
