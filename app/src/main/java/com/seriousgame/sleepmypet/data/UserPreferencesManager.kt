package com.seriousgame.sleepmypet.data

import android.content.ContentValues.TAG
import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.seriousgame.sleepmypet.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesManager(private val context: Context) {

    companion object {
        private val CONSECUTIVE_DAYS = intPreferencesKey("consecutive_days")
        private val COINS = intPreferencesKey("coins")
        private val IS_DOG_UNLOCKED = booleanPreferencesKey("is_dog_unlocked")
        private val IS_CAT_UNLOCKED = booleanPreferencesKey("is_cat_unlocked")
        private val IS_PARROT_UNLOCKED = booleanPreferencesKey("is_parrot_unlocked")
        private val DOG_EXPERIENCE = intPreferencesKey("dog_experience")
        private val CAT_EXPERIENCE = intPreferencesKey("cat_experience")
        private val RABBIT_EXPERIENCE = intPreferencesKey("rabbit_experience")
        private val MAX_SLEEP_TIME_HOURS = intPreferencesKey("max_sleep_time_hours")
        private val TOTAL_SLEEP_TIME = longPreferencesKey("total_sleep_time")
        private val EXISTING_BAD = booleanPreferencesKey("existing_bad")
        private val EXISTING_DESK = booleanPreferencesKey("existing_desk")
        private val EXISTING_CLOSET = booleanPreferencesKey("existing_closet")
        private val IS_TODAY_SUCCESS = booleanPreferencesKey("is_today_success")
        private val TODAY_FIRST_ENTER = booleanPreferencesKey("today_first_enter")
        private val LAST_ENTER_DATE = stringPreferencesKey("last_enter_date")
        private val YESTERDAY_SUCCESS = booleanPreferencesKey("yesterday_success")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { preferences ->
        UserPreferences(
            consecutiveDays = preferences[CONSECUTIVE_DAYS] ?: 0,
            coins = preferences[COINS] ?: 500,
            isDogUnlocked = preferences[IS_DOG_UNLOCKED] ?: true,
            isCatUnlocked = preferences[IS_CAT_UNLOCKED] ?: true,
            isParrotUnlocked = preferences[IS_PARROT_UNLOCKED] ?: true,
            maxSleepTimeHours = preferences[MAX_SLEEP_TIME_HOURS] ?: (1 * 3600),
            volume = preferences[floatPreferencesKey("volume")] ?: 0.5f,
            totalSleepTime = preferences[TOTAL_SLEEP_TIME] ?: 0L,
            dogExperience = preferences[DOG_EXPERIENCE] ?: 100,
            catExperience = preferences[CAT_EXPERIENCE] ?: 100,
            rabbitExperience = preferences[RABBIT_EXPERIENCE] ?: 100,
            existingBad = preferences[EXISTING_BAD] ?: false,
            existingDesk = preferences[EXISTING_DESK] ?: false,
            existingCloset = preferences[EXISTING_CLOSET] ?: false,
            isTodaySuccess = preferences[IS_TODAY_SUCCESS] ?: false,
            todayFirstEnter = preferences[TODAY_FIRST_ENTER] ?: false,
            lastEnterDate = preferences[LAST_ENTER_DATE] ?: "",
            yesterdaySuccess = preferences[YESTERDAY_SUCCESS] ?: false // Assuming yesterday_success is same as isTodaySuccess
        )
    }

    suspend fun checkAndUpdateTodayFirstEnter() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val calendar = Calendar.getInstance()
        context.dataStore.edit { preferences ->
            val lastVisit = preferences[LAST_ENTER_DATE]
            var isConsecutive = false

            if (lastVisit != null) {
                // 날짜 차이 계산
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val lastDate = sdf.parse(lastVisit)
                val todayDate = sdf.parse(today)
                if (lastDate != null && todayDate != null) {
                    val diff = ((todayDate.time - lastDate.time) / (1000 * 60 * 60 * 24)).toInt()
                    isConsecutive = diff == 1 // 어제 접속했다면 true
                }
            }

            if (lastVisit != today) {
                preferences[TODAY_FIRST_ENTER] = true
                preferences[LAST_ENTER_DATE] = today
                preferences[YESTERDAY_SUCCESS] = preferences[IS_TODAY_SUCCESS] ?: false
                preferences[IS_TODAY_SUCCESS] = false

                // 어제 접속 안 했으면 연속 수면 끊김
                if (!isConsecutive || preferences[YESTERDAY_SUCCESS] == false) {
                    preferences[CONSECUTIVE_DAYS] = 0
                    preferences[CONSECUTIVE_DAYS] = 0
                    preferences[DOG_EXPERIENCE] = preferences[DOG_EXPERIENCE]?.minus(50) ?: 0;
                    preferences[CAT_EXPERIENCE] = preferences[CAT_EXPERIENCE]?.minus(50) ?: 0;
                    preferences[RABBIT_EXPERIENCE] = preferences[RABBIT_EXPERIENCE]?.minus(50) ?: 0;
                }
            } else {
                preferences[TODAY_FIRST_ENTER] = false
            }
        }
    }


    suspend fun updateConsecutiveDays(days: Int) {
        context.dataStore.edit { preferences ->
            preferences[CONSECUTIVE_DAYS] = days
        }
    }

    suspend fun updateCoins(coins: Int) {
        context.dataStore.edit { preferences ->
            preferences[COINS] = coins
        }
    }

    suspend fun updateDogExperience(exp: Int) {
        context.dataStore.edit { preferences ->
            preferences[DOG_EXPERIENCE] = exp
        }
    }
    suspend fun updateCatExperience(exp: Int) {
        context.dataStore.edit { preferences ->
            preferences[CAT_EXPERIENCE] = exp
        }
    }
    suspend fun updateRabbitExperience(exp: Int) {
        context.dataStore.edit { preferences ->
            preferences[RABBIT_EXPERIENCE] = exp
        }
    }
    suspend fun unlockPet(petType: PetType) {
        context.dataStore.edit { preferences ->
            when (petType) {
                PetType.DOG -> preferences[IS_DOG_UNLOCKED] = true
                PetType.CAT -> preferences[IS_CAT_UNLOCKED] = true
                PetType.RABBIT -> preferences[IS_PARROT_UNLOCKED] = true
            }
        }
    }

    suspend fun updateExistingBad(value: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[EXISTING_BAD] = value
        }
    }

    suspend fun updateExistingDesk(value: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[EXISTING_DESK] = value
        }
    }


    suspend fun updateIsTodaySuccess(value: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_TODAY_SUCCESS] = value
        }
    }

    suspend fun updateTodayFirstEnter(value: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[TODAY_FIRST_ENTER] = value
        }
    }
    suspend fun updateExistingCloset(value: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[EXISTING_CLOSET] = value
        }
    }

    suspend fun updateVolume(volume: Float) {
        context.dataStore.edit { preferences ->
            preferences[floatPreferencesKey("volume")] = volume
        }
    }

    suspend fun updateTotalTime(totalSleepTime: Int) {
        context.dataStore.edit { preferences ->
            preferences[longPreferencesKey("total_sleep_time")] = totalSleepTime.toLong()
        }
    }


    suspend fun updateMaxSleepTime(hours: Int) {
        context.dataStore.edit { preferences ->
            preferences[MAX_SLEEP_TIME_HOURS] = hours
        }
    }
}



enum class PetType {
    DOG, CAT, RABBIT
}





