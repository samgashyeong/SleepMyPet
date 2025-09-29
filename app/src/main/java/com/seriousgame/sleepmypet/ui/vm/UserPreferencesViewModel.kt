package com.seriousgame.sleepmypet.ui.vm

import android.content.ContentValues.TAG
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seriousgame.sleepmypet.data.RType
import com.seriousgame.sleepmypet.ui.main.SleepMode
import com.seriousgame.sleepmypet.data.PetType
import com.seriousgame.sleepmypet.data.UserPreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class ItemPosition(
    val name: String,
    val x: Float,
    val y: Float,
    val iconRes: Int
)

class UserPreferencesViewModel(
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {
    private val _state = MutableStateFlow<UserPreferencesState>(UserPreferencesState.Loading)
    val state: StateFlow<UserPreferencesState> = _state.asStateFlow()

    private val _sleepMode = MutableStateFlow<SleepMode>(SleepMode.MAIN)
    val sleepMode : StateFlow<SleepMode> = _sleepMode.asStateFlow()

    private val _lightLevel = MutableStateFlow(0f)
    val lightLevel: StateFlow<Float> = _lightLevel.asStateFlow()

    private val _startTime = MutableStateFlow<Long?>(null)
    val startTime: StateFlow<Long?> = _startTime.asStateFlow()

    private val _totalSleepTime = MutableStateFlow(0L)
    val totalSleepTime: StateFlow<Long> = _totalSleepTime.asStateFlow()

    private val _currentSleepTime = MutableStateFlow(0L)
    val currentSleepTime: StateFlow<Long> = _currentSleepTime.asStateFlow()

    private val _selectPetType = MutableStateFlow(PetType.DOG)
    val selectPetType: StateFlow<PetType> = _selectPetType.asStateFlow()

    private val _coins = MutableStateFlow(0)
    val coins: StateFlow<Int> = _coins.asStateFlow()

    private val _volume = MutableStateFlow(0.5f)
    val volume: StateFlow<Float> = _volume.asStateFlow()

    private val _dogExperience = MutableStateFlow(0)
    val dogExperience: StateFlow<Int> = _dogExperience.asStateFlow()

    private val _catExperience = MutableStateFlow(0)
    val catExperience: StateFlow<Int> = _catExperience.asStateFlow()

    private val _rabbitExperience = MutableStateFlow(0)
    val rabbitExperience: StateFlow<Int> = _rabbitExperience.asStateFlow()

    private val _dogLv = MutableStateFlow(0)
    val dogLv: StateFlow<Int> = _dogLv.asStateFlow()

    private val _catLv = MutableStateFlow(0)
    val catLv: StateFlow<Int> = _catLv.asStateFlow()

    private val _rabbitLv = MutableStateFlow(0)
    val rabbitLv: StateFlow<Int> = _rabbitLv.asStateFlow()

    private val _purchasedItems = MutableStateFlow<List<ItemPosition>>(emptyList())
    val purchasedItems: StateFlow<List<ItemPosition>> = _purchasedItems.asStateFlow()

    private val _existingBad = MutableStateFlow(false)
    val existingBad: StateFlow<Boolean> = _existingBad.asStateFlow()

    private val _existingDesk = MutableStateFlow(false)
    val existingDesk: StateFlow<Boolean> = _existingDesk.asStateFlow()

    private val _existingCloset = MutableStateFlow(false)
    val existingCloset: StateFlow<Boolean> = _existingCloset.asStateFlow()

    private val _isTodaySuccess = MutableStateFlow(false)
    val isTodaySuccess: StateFlow<Boolean> = _isTodaySuccess.asStateFlow()

    private val _todayFirstEnter = MutableStateFlow(false)
    val todayFirstEnter: StateFlow<Boolean> = _todayFirstEnter.asStateFlow()

    private val _consecutiveDays = MutableStateFlow(0)
    val consecutiveDays: StateFlow<Int> = _consecutiveDays.asStateFlow()

    private val _lastEnterDate = MutableStateFlow("")
    val lastEnterDate: StateFlow<String> = _lastEnterDate.asStateFlow()

    private val _yesterdaySuccess = MutableStateFlow(false)
    val yesterdaySuccess: StateFlow<Boolean> = _yesterdaySuccess.asStateFlow()

    init {
        viewModelScope.launch {
            userPreferencesManager.checkAndUpdateTodayFirstEnter()
        }
        onEvent(UserPreferencesEvent.LoadUserPreferences)
    }

    fun setSelectPetType(petType: PetType) {
        _selectPetType.value = petType
    }


    fun setLightLevel(value: Float) {
        _lightLevel.value = value
    }

    fun setStartTime(value: Long?) {
        _startTime.value = value
    }

    fun setTotalSleepTime(value: Long) {
        _totalSleepTime.value = value
    }

    fun setCurrentSleepTime(value: Long) {
        _currentSleepTime.value = value
    }

    fun changeSleepMode(mode : SleepMode){
        _sleepMode.value = mode
    }

    private fun getTotalSleepTime() {
        viewModelScope.launch {
            _totalSleepTime.value = userPreferencesManager.userPreferencesFlow.first().totalSleepTime
            Log.d(TAG, "getTotalSleepTime: ${userPreferencesManager.userPreferencesFlow.first().totalSleepTime}")
        }
    }
    fun onEvent(event: UserPreferencesEvent) {
        when (event) {
            is UserPreferencesEvent.LoadUserPreferences -> {
                viewModelScope.launch {
                    userPreferencesManager.userPreferencesFlow.collect { userPreferences ->
                        _state.value = UserPreferencesState.Success(userPreferences)
                        _coins.value = userPreferences.coins
                        _dogExperience.value = userPreferences.dogExperience
                        _catExperience.value = userPreferences.catExperience
                        _rabbitExperience.value = userPreferences.rabbitExperience
                        _dogLv.value = userPreferences.dogExperience / 100
                        _catLv.value = userPreferences.catExperience / 100
                        _rabbitLv.value = userPreferences.rabbitExperience / 100
                        _existingBad.value = userPreferences.existingBad
                        _existingDesk.value = userPreferences.existingDesk
                        _existingCloset.value = userPreferences.existingCloset
                        _isTodaySuccess.value = userPreferences.isTodaySuccess
                        _totalSleepTime.value = userPreferences.totalSleepTime
                        _todayFirstEnter.value = userPreferences.todayFirstEnter
                        _consecutiveDays.value = userPreferences.consecutiveDays
                        _lastEnterDate.value = userPreferences.lastEnterDate
                        _yesterdaySuccess.value = userPreferences.yesterdaySuccess
                    }
                }
            }
            is UserPreferencesEvent.PurchaseItem -> {
                viewModelScope.launch {
                    val currentCoins = coins.value
                    if (currentCoins >= event.coins) {

                        userPreferencesManager.updateCoins(currentCoins - event.coins)
                        _coins.value = currentCoins - event.coins

                        when(event.name){
                            "강아지 간식" -> {
                                _dogExperience.value += 15
                                userPreferencesManager.updateDogExperience(_dogExperience.value)
                            }
                            "고양이 장난감" -> {
                                _catExperience.value += 15
                                userPreferencesManager.updateCatExperience(_catExperience.value)
                            }
                            "토끼 모이" -> {
                                _rabbitExperience.value += 15
                                userPreferencesManager.updateRabbitExperience(_rabbitExperience.value)
                            }
                        }

                    }
                }
            }
            is UserPreferencesEvent.UpdateVolume -> {
                viewModelScope.launch {
                    userPreferencesManager.updateVolume(event.volume)
                    _volume.value = event.volume
                }
            }
            is UserPreferencesEvent.UpdateConsecutiveDays -> {
                viewModelScope.launch {
                    _consecutiveDays.value += event.days
                    userPreferencesManager.updateConsecutiveDays(_consecutiveDays.value)
                }
            }
            is UserPreferencesEvent.UpdateCoins -> {
                viewModelScope.launch {
                    _coins.value = event.coins
                    Log.d(TAG, "onEvent: {coins: ${_coins.value}}")
                    userPreferencesManager.updateCoins(event.coins)
                }
            }
            is UserPreferencesEvent.UnlockPet -> {
                viewModelScope.launch {
                    userPreferencesManager.unlockPet(event.petType)
                }
            }
            is UserPreferencesEvent.UpdateMaxSleepTime -> {
                viewModelScope.launch {
                    userPreferencesManager.updateMaxSleepTime(event.seconds)
                }
            }

            is UserPreferencesEvent.UpdateCurrentSleepTime ->{
                _currentSleepTime.value = event.toInt.toLong()
            }

            is UserPreferencesEvent.UpdateTotalSleepTime -> {
                _totalSleepTime.value += 1
                Log.d(TAG, "onEvent: {totalSleepTime: ${_totalSleepTime.value} ${event.toInt}}")
                viewModelScope.launch {
                    userPreferencesManager.updateTotalTime(_totalSleepTime.value.toInt())
                }
            }

            is UserPreferencesEvent.ResetTotalSleepTime ->{
                _totalSleepTime.value = 0
                viewModelScope.launch {
                    userPreferencesManager.updateTotalTime(0)
                }
            }

            is UserPreferencesEvent.SettingTotalSleepTime -> {
                _totalSleepTime.value = event.value.toLong()
                viewModelScope.launch {
                    userPreferencesManager.updateTotalTime(_totalSleepTime.value.toInt())
                }
            }

            is UserPreferencesEvent.UpdateExistingR -> {
                viewModelScope.launch {
                    when (event.type) {
                        RType.BAD -> userPreferencesManager.updateExistingBad(true)
                        RType.DESK -> userPreferencesManager.updateExistingDesk(true)
                        RType.CLOSET -> userPreferencesManager.updateExistingCloset(true)
                    }
                }
            }

            is UserPreferencesEvent.UpdateFirstEnter -> {
                viewModelScope.launch {
                    userPreferencesManager.updateTodayFirstEnter(event.isFirstEnter)
                    _todayFirstEnter.value = event.isFirstEnter
                }
            }

            is UserPreferencesEvent.UpdateIsTodaySuccess -> {
                viewModelScope.launch {
                    userPreferencesManager.updateIsTodaySuccess(event.isSuccess)
                    _isTodaySuccess.value = event.isSuccess
                }
            }
            is UserPreferencesEvent.UpdatePetExperience -> {
                viewModelScope.launch {
                    when (event.petType) {
                        PetType.DOG -> {
                            _dogExperience.value += event.experience
                            userPreferencesManager.updateDogExperience(_dogExperience.value)
                        }
                        PetType.CAT -> {
                            _catExperience.value += event.experience
                            userPreferencesManager.updateCatExperience(_catExperience.value)
                        }
                        PetType.RABBIT -> {
                            _rabbitExperience.value += event.experience
                            userPreferencesManager.updateRabbitExperience(_rabbitExperience.value)
                        }
                    }
                }
            }

            else -> {}
        }
    }
}