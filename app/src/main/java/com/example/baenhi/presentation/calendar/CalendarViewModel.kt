package com.example.baenhi.presentation.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.baenhi.data.database.EventEntity
import com.example.baenhi.data.datastore.UserSettings
import com.example.baenhi.data.repository.AppRepository
import com.example.baenhi.domain.calendar.BangladeshHolidays
import com.example.baenhi.domain.calendar.BanglaCalendarEngine
import com.example.baenhi.domain.calendar.CalendarConversionEngine
import com.example.baenhi.domain.calendar.HijriCalendarEngine
import com.example.baenhi.domain.calendar.Holiday
import com.example.baenhi.domain.calendar.UnifiedDate
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

data class CalendarUiState(
    val calendarMode: Int = 0, // 0: Bangla, 1: Hijri, 2: Gregorian
    val selectedDate: LocalDate = LocalDate.now(),
    val displayedGregorianYear: Int = LocalDate.now().year,
    val displayedGregorianMonth: Int = LocalDate.now().monthValue,
    val displayedBanglaYear: Int = BanglaCalendarEngine.fromLocalDate(LocalDate.now()).year,
    val displayedBanglaMonth: Int = BanglaCalendarEngine.fromLocalDate(LocalDate.now()).month,
    val displayedHijriYear: Int = HijriCalendarEngine.fromLocalDate(LocalDate.now()).year,
    val displayedHijriMonth: Int = HijriCalendarEngine.fromLocalDate(LocalDate.now()).month,
    val selectedUnifiedDate: UnifiedDate = CalendarConversionEngine.getUnifiedDate(LocalDate.now()),
    val selectedDateEvents: List<EventEntity> = emptyList(),
    val datesWithEvents: Set<String> = emptySet(),
    val settings: UserSettings = UserSettings(),
    val showYearPicker: Boolean = false,
    val showYearHolidays: Boolean = false,
    val yearHolidaysList: List<Pair<LocalDate, Holiday>> = emptyList()
)

class CalendarViewModel(private val repository: AppRepository) : ViewModel() {

    private val _calendarMode = MutableStateFlow(0)
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _displayedGregorianYear = MutableStateFlow(LocalDate.now().year)
    private val _displayedGregorianMonth = MutableStateFlow(LocalDate.now().monthValue)

    private val _displayedBanglaYear = MutableStateFlow(
        BanglaCalendarEngine.fromLocalDate(LocalDate.now()).year
    )
    private val _displayedBanglaMonth = MutableStateFlow(
        BanglaCalendarEngine.fromLocalDate(LocalDate.now()).month
    )

    private val _displayedHijriYear = MutableStateFlow(
        HijriCalendarEngine.fromLocalDate(LocalDate.now()).year
    )
    private val _displayedHijriMonth = MutableStateFlow(
        HijriCalendarEngine.fromLocalDate(LocalDate.now()).month
    )

    private val _showYearPicker = MutableStateFlow(false)
    private val _showYearHolidays = MutableStateFlow(false)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val selectedDateEvents: Flow<List<EventEntity>> = _selectedDate.flatMapLatest { date ->
        repository.getEventsForDate(date.toString())
    }

    val datesWithEvents: Flow<Set<String>> = repository.getDatesWithEvents().map { it.toSet() }

    val uiState: StateFlow<CalendarUiState> = combine(
        _calendarMode,
        _selectedDate,
        _displayedGregorianYear,
        _displayedGregorianMonth,
        _displayedBanglaYear,
        _displayedBanglaMonth,
        _displayedHijriYear,
        _displayedHijriMonth,
        repository.userSettings,
        selectedDateEvents,
        datesWithEvents,
        _showYearPicker,
        _showYearHolidays
    ) { args ->
        val mode = args[0] as Int
        val selDate = args[1] as LocalDate
        val gYear = args[2] as Int
        val gMonth = args[3] as Int
        val bYear = args[4] as Int
        val bMonth = args[5] as Int
        val hYear = args[6] as Int
        val hMonth = args[7] as Int
        val settings = args[8] as UserSettings
        @Suppress("UNCHECKED_CAST")
        val events = args[9] as List<EventEntity>
        @Suppress("UNCHECKED_CAST")
        val withEvents = args[10] as Set<String>

        val unified = CalendarConversionEngine.getUnifiedDate(selDate, settings.hijriAdjustment)

        // Calculate holidays for the currently displayed Gregorian year
        val yearHolidays = BangladeshHolidays.getAllHolidaysForYear(gYear, settings.hijriAdjustment)

        CalendarUiState(
            calendarMode = mode,
            selectedDate = selDate,
            displayedGregorianYear = gYear,
            displayedGregorianMonth = gMonth,
            displayedBanglaYear = bYear,
            displayedBanglaMonth = bMonth,
            displayedHijriYear = hYear,
            displayedHijriMonth = hMonth,
            selectedUnifiedDate = unified,
            selectedDateEvents = events,
            datesWithEvents = withEvents,
            settings = settings,
            showYearPicker = args[11] as Boolean,
            showYearHolidays = args[12] as Boolean,
            yearHolidaysList = yearHolidays
        )
    }.flowOn(kotlinx.coroutines.Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalendarUiState()
    )

    fun setCalendarMode(mode: Int) {
        _calendarMode.value = mode
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        // Sync displayed months across all 3 calendar systems
        _displayedGregorianYear.value = date.year
        _displayedGregorianMonth.value = date.monthValue
        val bangla = BanglaCalendarEngine.fromLocalDate(date)
        _displayedBanglaYear.value = bangla.year
        _displayedBanglaMonth.value = bangla.month
        val hijri = HijriCalendarEngine.fromLocalDate(date, uiState.value.settings.hijriAdjustment)
        _displayedHijriYear.value = hijri.year
        _displayedHijriMonth.value = hijri.month
    }

    fun goToToday() {
        _showYearPicker.value = false
        _showYearHolidays.value = false
        selectDate(LocalDate.now())
    }

    fun previousDay() {
        selectDate(_selectedDate.value.minusDays(1))
    }

    fun nextDay() {
        selectDate(_selectedDate.value.plusDays(1))
    }

    fun setShowYearPicker(show: Boolean) {
        _showYearPicker.value = show
    }

    fun setShowYearHolidays(show: Boolean) {
        _showYearHolidays.value = show
    }

    fun jumpYears(delta: Int) {
        when (_calendarMode.value) {
            0 -> {
                val newYear = _displayedBanglaYear.value + delta
                setBanglaYearMonth(newYear, _displayedBanglaMonth.value)
            }
            1 -> {
                val newYear = _displayedHijriYear.value + delta
                setHijriYearMonth(newYear, _displayedHijriMonth.value)
            }
            2 -> {
                val newYear = _displayedGregorianYear.value + delta
                setGregorianYearMonth(newYear, _displayedGregorianMonth.value)
            }
        }
    }

    fun setGregorianYearMonth(year: Int, month: Int) {
        // Clamp to the boundary month, not the same month in the boundary
        // year — otherwise "previous" at the first month jumped +11 months.
        val safeYear = year.coerceIn(1900, 2100)
        val safeMonth = when {
            year < 1900 -> 1
            year > 2100 -> 12
            else -> month.coerceIn(1, 12)
        }
        _displayedGregorianYear.value = safeYear
        _displayedGregorianMonth.value = safeMonth

        // Sync selected date to 1st of that month
        val newDate = LocalDate.of(safeYear, safeMonth, 1)
        _selectedDate.value = newDate
        val bangla = BanglaCalendarEngine.fromLocalDate(newDate)
        _displayedBanglaYear.value = bangla.year
        _displayedBanglaMonth.value = bangla.month
        val hijri = HijriCalendarEngine.fromLocalDate(newDate, uiState.value.settings.hijriAdjustment)
        _displayedHijriYear.value = hijri.year
        _displayedHijriMonth.value = hijri.month
    }

    fun setBanglaYearMonth(year: Int, month: Int) {
        // Clamp to the boundary month, not the same month in the boundary
        // year — otherwise "previous" at the first month jumped +11 months.
        val safeYear = year.coerceIn(1300, 1550)
        val safeMonth = when {
            year < 1300 -> 1
            year > 1550 -> 12
            else -> month.coerceIn(1, 12)
        }
        _displayedBanglaYear.value = safeYear
        _displayedBanglaMonth.value = safeMonth

        val gDate = BanglaCalendarEngine.toLocalDate(safeYear, safeMonth, 1)
        _selectedDate.value = gDate
        _displayedGregorianYear.value = gDate.year
        _displayedGregorianMonth.value = gDate.monthValue
        val hijri = HijriCalendarEngine.fromLocalDate(gDate, uiState.value.settings.hijriAdjustment)
        _displayedHijriYear.value = hijri.year
        _displayedHijriMonth.value = hijri.month
    }

    fun setHijriYearMonth(year: Int, month: Int) {
        // Clamp to the boundary month, not the same month in the boundary
        // year — otherwise "previous" at the first month jumped +11 months.
        val safeYear = year.coerceIn(1300, 1600)
        val safeMonth = when {
            year < 1300 -> 1
            year > 1600 -> 12
            else -> month.coerceIn(1, 12)
        }
        _displayedHijriYear.value = safeYear
        _displayedHijriMonth.value = safeMonth

        val gDate = HijriCalendarEngine.toLocalDate(safeYear, safeMonth, 1, uiState.value.settings.hijriAdjustment)
        _selectedDate.value = gDate
        _displayedGregorianYear.value = gDate.year
        _displayedGregorianMonth.value = gDate.monthValue
        val bangla = BanglaCalendarEngine.fromLocalDate(gDate)
        _displayedBanglaYear.value = bangla.year
        _displayedBanglaMonth.value = bangla.month
    }

    fun previousMonth() {
        when (_calendarMode.value) {
            0 -> { // Bangla
                var m = _displayedBanglaMonth.value - 1
                var y = _displayedBanglaYear.value
                if (m < 1) {
                    m = 12
                    y -= 1
                }
                setBanglaYearMonth(y, m)
            }
            1 -> { // Hijri
                var m = _displayedHijriMonth.value - 1
                var y = _displayedHijriYear.value
                if (m < 1) {
                    m = 12
                    y -= 1
                }
                setHijriYearMonth(y, m)
            }
            2 -> { // Gregorian
                var m = _displayedGregorianMonth.value - 1
                var y = _displayedGregorianYear.value
                if (m < 1) {
                    m = 12
                    y -= 1
                }
                setGregorianYearMonth(y, m)
            }
        }
    }

    fun nextMonth() {
        when (_calendarMode.value) {
            0 -> { // Bangla
                var m = _displayedBanglaMonth.value + 1
                var y = _displayedBanglaYear.value
                if (m > 12) {
                    m = 1
                    y += 1
                }
                setBanglaYearMonth(y, m)
            }
            1 -> { // Hijri
                var m = _displayedHijriMonth.value + 1
                var y = _displayedHijriYear.value
                if (m > 12) {
                    m = 1
                    y += 1
                }
                setHijriYearMonth(y, m)
            }
            2 -> { // Gregorian
                var m = _displayedGregorianMonth.value + 1
                var y = _displayedGregorianYear.value
                if (m > 12) {
                    m = 1
                    y += 1
                }
                setGregorianYearMonth(y, m)
            }
        }
    }

    fun addEvent(title: String, description: String, timeString: String, reminderMinutesBefore: Int = 0) {
        viewModelScope.launch {
            val date = _selectedDate.value.toString()
            repository.insertEvent(
                EventEntity(
                    dateString = date,
                    title = title,
                    description = description,
                    timeString = timeString,
                    reminderMinutesBefore = reminderMinutesBefore
                )
            )
        }
    }

    fun updateEvent(event: EventEntity) {
        viewModelScope.launch {
            repository.updateEvent(event)
        }
    }

    fun deleteEvent(event: EventEntity) {
        viewModelScope.launch {
            repository.deleteEvent(event)
        }
    }
}
