package com.seriousgame.sleepmypet.ui.vm

import com.seriousgame.sleepmypet.data.RType
import com.seriousgame.sleepmypet.data.PetType

sealed class UserPreferencesEvent {
    object LoadUserPreferences : UserPreferencesEvent()
    data class UpdateConsecutiveDays(val days: Int) : UserPreferencesEvent()
    data class UpdateCoins(val coins: Int) : UserPreferencesEvent()
    data class UnlockPet(val petType: PetType) : UserPreferencesEvent()
    data class UpdateMaxSleepTime(val seconds: Int) : UserPreferencesEvent()
    data class UpdateVolume(val volume: Float) : UserPreferencesEvent()
    data class UpdateSelectedPet(val petType: PetType) : UserPreferencesEvent()
    data class UpdateTotalSleepTime(val toInt: Int) : UserPreferencesEvent()
    data class PurchaseItem(val name : String, val coins: Int) : UserPreferencesEvent()
    data class UpdateCurrentSleepTime(val toInt: Int) : UserPreferencesEvent()
    data class SettingTotalSleepTime(val value: Int) : UserPreferencesEvent()
    data class UpdateExistingR(val type : RType) : UserPreferencesEvent() {
    }
    data class ResetTotalSleepTime(val time : Int = 0) : UserPreferencesEvent()
    data class UpdateFirstEnter(val isFirstEnter: Boolean) : UserPreferencesEvent()
    data class UpdateIsTodaySuccess(val isSuccess: Boolean) : UserPreferencesEvent()
    data class UpdatePetExperience(val petType: PetType, val experience: Int) : UserPreferencesEvent()
    object ResetToDefaults : UserPreferencesEvent()
} 