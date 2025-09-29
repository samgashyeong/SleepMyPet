package com.seriousgame.sleepmypet.ui.vm

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.seriousgame.sleepmypet.data.UserPreferencesManager

class UserPreferencesViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserPreferencesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UserPreferencesViewModel(UserPreferencesManager(context)) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
} 