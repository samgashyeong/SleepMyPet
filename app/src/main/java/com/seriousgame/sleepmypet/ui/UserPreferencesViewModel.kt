import android.content.ContentValues.TAG
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seriousgame.sleepmypet.R
import com.seriousgame.sleepmypet.SleepMode
import com.seriousgame.sleepmypet.UserPreferencesState
import com.seriousgame.sleepmypet.data.PetType
import com.seriousgame.sleepmypet.data.UserPreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.random.Random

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

    init {
        onEvent(UserPreferencesEvent.LoadUserPreferences)
        onEvent(UserPreferencesEvent.SettingTotalSleepTime(60*60-5))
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
                    }
                }
            }
            is UserPreferencesEvent.PurchaseItem -> {
                viewModelScope.launch {
                    val currentCoins = coins.value
                    if (currentCoins >= event.coins) {
                        val random = Random(System.currentTimeMillis())
                        val newItem = ItemPosition(
                            name = event.name,
                            x = random.nextFloat() * 300f, // Random x position
                            y = random.nextFloat() * 300f, // Random y position
                            iconRes = when (event.name) {
                                "옷장" -> R.drawable.closet
                                "책상" -> R.drawable.desk
                                "침대" -> R.drawable.bed
                                else -> {R.drawable.ic_launcher_background}
                            }
                        )
                        _purchasedItems.value = _purchasedItems.value + newItem
                        _coins.value = currentCoins - event.coins
                    }
                    userPreferencesManager.update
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
                    userPreferencesManager.updateConsecutiveDays(event.days)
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
                    userPreferencesManager.updateMaxSleepTime(event.hours)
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

            is UserPreferencesEvent.SettingTotalSleepTime -> {
                _totalSleepTime.value = event.value.toLong()
                viewModelScope.launch {
                    userPreferencesManager.updateTotalTime(_totalSleepTime.value.toInt())
                }
            }

            else -> {}
        }
    }
}