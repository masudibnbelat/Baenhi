package com.example.presentation

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.repository.AppRepository
import com.example.presentation.age.AgeCalculatorViewModel
import com.example.presentation.calculator.CalculatorViewModel
import com.example.presentation.caltape.CaltapeViewModel
import com.example.presentation.calendar.CalendarViewModel
import com.example.presentation.home.HomeViewModel
import com.example.presentation.settings.SettingsViewModel

class AppViewModelFactory(
    private val application: Application,
    private val repository: AppRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(repository) as T
            }
            modelClass.isAssignableFrom(CalendarViewModel::class.java) -> {
                CalendarViewModel(repository) as T
            }
            modelClass.isAssignableFrom(CalculatorViewModel::class.java) -> {
                CalculatorViewModel(application, repository) as T
            }
            modelClass.isAssignableFrom(CaltapeViewModel::class.java) -> {
                CaltapeViewModel(application, repository) as T
            }
            modelClass.isAssignableFrom(AgeCalculatorViewModel::class.java) -> {
                AgeCalculatorViewModel(repository) as T
            }
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(application, repository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
