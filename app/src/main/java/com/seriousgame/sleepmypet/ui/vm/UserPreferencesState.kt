package com.seriousgame.sleepmypet.ui.vm

import com.seriousgame.sleepmypet.data.model.UserPreferences

sealed class UserPreferencesState {
    object Loading : UserPreferencesState()
    data class Success(val userPreferences: UserPreferences) : UserPreferencesState()
    data class Error(val message: String) : UserPreferencesState()
} 