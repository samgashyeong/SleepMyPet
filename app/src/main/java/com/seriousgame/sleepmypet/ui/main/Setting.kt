package com.seriousgame.sleepmypet.ui.main

import com.seriousgame.sleepmypet.ui.vm.UserPreferencesViewModel
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.seriousgame.sleepmypet.R
import com.seriousgame.sleepmypet.ui.vm.UserPreferencesState
import com.seriousgame.sleepmypet.ui.vm.UserPreferencesEvent

@Composable
fun SettingItem(
    name: String,
    icon: Painter,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = icon,
                contentDescription = name,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
fun SettingsScreen(
    state: UserPreferencesState,
    viewModel: UserPreferencesViewModel
) {
    var showResetDialog by remember { mutableStateOf(false) }
    var showVolumeDialog by remember { mutableStateOf(false) }
    var showPetEncyclopediaDialog by remember { mutableStateOf(false) }
    var showMaxSleepTimeDialog by remember { mutableStateOf(false) }

    when (state) {
        is UserPreferencesState.Success -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = "설정",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    item {
                        SettingItem(
                            name = "펫 도감",
                            icon = painterResource(id = R.drawable.noun_book_7472771),
                            onClick = { showPetEncyclopediaDialog = true }
                        )
                    }
                    item {
                        SettingItem(
                            name = "최대 수면 시간",
                            icon = painterResource(id = R.drawable.noun_sandglass_5963134),
                            onClick = { showMaxSleepTimeDialog = true }
                        )
                    }
                    item {
                        SettingItem(
                            name = "설정 초기화",
                            icon = painterResource(id = R.drawable.noun_cross_98952),
                            onClick = { showResetDialog = true }
                        )
                    }
                }

                // 음량 설정 다이얼로그
                if (showVolumeDialog) {
                    AlertDialog(
                        onDismissRequest = { showVolumeDialog = false },
                        title = { Text("음량 설정") },
                        text = {
                            Column {
                                Slider(
                                    value = state.userPreferences.volume,
                                    onValueChange = { viewModel.onEvent(UserPreferencesEvent.UpdateVolume(it)) },
                                    valueRange = 0f..1f,
                                    steps = 10
                                )
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showVolumeDialog = false }) {
                                Text("확인")
                            }
                        }
                    )
                }

                // 펫 도감 다이얼로그
                if (showPetEncyclopediaDialog) {
                    AlertDialog(
                        onDismissRequest = { showPetEncyclopediaDialog = false },
                        title = { Text("펫 도감") },
                        text = {
                            Column {
                                if (state.userPreferences.isDogUnlocked) {
                                    Text("🐶 강아지")
                                }
                                if (state.userPreferences.isCatUnlocked) {
                                    Text("🐱 고양이")
                                }
                                if (state.userPreferences.isParrotUnlocked) {
                                    Text("\uD83D\uDC07 토끼")
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showPetEncyclopediaDialog = false }) {
                                Text("확인")
                            }
                        }
                    )
                }

                // 최대 수면 시간 설정 다이얼로그
                if (showMaxSleepTimeDialog) {
                    var sliderHours by remember { mutableStateOf(state.userPreferences.maxSleepTimeHours.coerceAtLeast(1)) }

                    AlertDialog(
                        onDismissRequest = { showMaxSleepTimeDialog = false },
                        title = { Text("최대 수면 시간 설정") },
                        text = {
                            Column {
                                Text("현재 설정: ${if (state.userPreferences.maxSleepTimeHours == 10) "10초(테스트)" else "${state.userPreferences.maxSleepTimeHours%3600}시간"}")
                                Slider(
                                    value = (sliderHours%3600).toFloat(),
                                    onValueChange = { sliderHours = it.toInt() },
                                    valueRange = 1f..12f,
                                    steps = 11
                                )
                                Text("${sliderHours%3600}시간", modifier = Modifier.align(Alignment.CenterHorizontally))
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        viewModel.onEvent(UserPreferencesEvent.UpdateMaxSleepTime(10))
                                        showMaxSleepTimeDialog = false
                                    },
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text("10초(테스트용)로 설정")
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                // 저장할 때만 3600 곱해서 초로 변환
                                viewModel.onEvent(UserPreferencesEvent.UpdateMaxSleepTime(sliderHours * 3600))
                                showMaxSleepTimeDialog = false
                            }) {
                                Text("확인")
                            }
                        }
                    )
                }


                // 설정 초기화 다이얼로그
                if (showResetDialog) {
                    AlertDialog(
                        onDismissRequest = { showResetDialog = false },
                        title = { Text("설정 초기화") },
                        text = { Text("모든 설정을 초기화하시겠습니까?") },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    viewModel.onEvent(UserPreferencesEvent.ResetToDefaults)
                                    showResetDialog = false
                                }
                            ) {
                                Text("확인")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showResetDialog = false }) {
                                Text("취소")
                            }
                        }
                    )
                }
            }
        }
        is UserPreferencesState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is UserPreferencesState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("오류가 발생했습니다: ${state.message}")
            }
        }
    }
}