package com.seriousgame.sleepmypet.ui.main

import com.seriousgame.sleepmypet.ui.vm.UserPreferencesViewModel
import android.annotation.SuppressLint
import android.content.ContentValues.TAG
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.seriousgame.sleepmypet.data.LIGHT_MAX
import com.seriousgame.sleepmypet.R
import com.seriousgame.sleepmypet.ui.vm.UserPreferencesState
import com.seriousgame.sleepmypet.data.PetType
import com.seriousgame.sleepmypet.util.formatTime
import kotlinx.coroutines.delay

@SuppressLint("StateFlowValueCalledInComposition")
@Composable
fun MainScreen(
    state: UserPreferencesState,
    viewModel: UserPreferencesViewModel,
    lightLevel: Float = 0f
) {
    var showCongratsDialog by remember { mutableStateOf(false) }
    var earnedCoins by remember { mutableStateOf(0) }
    val totalSleepTime by viewModel.totalSleepTime.collectAsState()
    val selectedPetType by viewModel.selectPetType.collectAsState()
    val coins by viewModel.coins.collectAsState()

    // 목표 달성 체크
    LaunchedEffect(state) {
        if (state is UserPreferencesState.Success) {
            val currentSleepTime = state.userPreferences.totalSleepTime
            val maxSleepTime = state.userPreferences.maxSleepTimeHours * 3600L

        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (viewModel.sleepMode.collectAsState().value) {
            SleepMode.MAIN -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(end = 80.dp),  // FAB를 위한 여백 추가
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (state) {
                        is UserPreferencesState.Success -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("연속 수면", style = MaterialTheme.typography.titleMedium)
                                    Text("${state.userPreferences.consecutiveDays}일", style = MaterialTheme.typography.headlineLarge)
                                }
                                Column {
                                    Text("보유 코인", style = MaterialTheme.typography.titleMedium)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("${coins}", style = MaterialTheme.typography.headlineLarge)
                                        Icon(
                                            painter = painterResource(id = R.drawable.noun_coin_4454990),
                                            contentDescription = "코인",
                                            modifier = Modifier.size(32.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            // 수면 시간 정보 추가
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "오늘의 수면 시간",
                                        style = MaterialTheme.typography.titleLarge,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    Text(
                                        formatTime(totalSleepTime),
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Text(
                                        "목표 수면 시간",
                                        style = MaterialTheme.typography.titleLarge,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    Text(
                                        text = formatTime(state.userPreferences.maxSleepTimeHours.toLong()),
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = MaterialTheme.colorScheme.secondary
                                    )

                                    // 진행률 표시
                                    val progress = if (state.userPreferences.maxSleepTimeHours > 0) {
                                        (state.userPreferences.totalSleepTime.toFloat() / state.userPreferences.maxSleepTimeHours).coerceAtMost(1f) * 100
                                    } else 0f

                                    Spacer(modifier = Modifier.height(16.dp))
                                    LinearProgressIndicator(
                                        progress = progress.coerceIn(0f, 1f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                    )
                                    Text(
                                        "${progress.toInt()}% 달성",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            }
                        }
                        is UserPreferencesState.Loading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        is UserPreferencesState.Error -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("오류가 발생했습니다: ${state.message}")
                            }
                        }
                    }
                }
            }
            SleepMode.A -> {
                Log.d(TAG, "MainScreen: A 모드 UI 표시")
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // 왼쪽: 퍼센테이지 UI
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // 조도 퍼센테이지 계산 (LIGHT_MAX를 100%로 가정)
                            val lightPercentage = ((LIGHT_MAX - lightLevel) / LIGHT_MAX * 100).coerceIn(0f, 100f)

                            Text(
                                text = "현재 어두운 정도",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "${lightPercentage.toInt()}%",
                                style = MaterialTheme.typography.headlineLarge,
                                color = if (lightPercentage >= 50) Color.Green else Color.Red
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (lightPercentage >= 50)
                                    "잘하고 있어요! 조금만 더 어두워지면 펫이 잠들 거예요"
                                else
                                    "My Pet이 잠들기 위해 위 화면을 무언가로 덮어주세요!",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    Log.d(TAG, "MainScreen: 중단하기 버튼 클릭")
                                    viewModel.changeSleepMode(SleepMode.MAIN)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Red
                                )
                            ) {
                                Text("중단하기", color = Color.White)
                            }
                        }
                    }
                    // 오른쪽: My Pet을 재우라는 텍스트
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(Color.Black.copy(alpha = 0.8f))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "My Pet을 재워주세요",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                    }
                }
            }
            SleepMode.B -> {
                when (state) {
                    is UserPreferencesState.Success -> {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // 왼쪽: 현재 수면 시간 + 누적 시간 + idle 애니메이션
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    // idle 애니메이션
                                    var currentFrame by remember { mutableStateOf(0) }
                                    val frames = when(selectedPetType) {
                                        PetType.DOG -> listOf(
                                            R.drawable.dogsleep,
                                            R.drawable.dogsleep2,
                                            R.drawable.dogsleep3,
                                            R.drawable.dogsleep4,
                                            R.drawable.dogsleep5,
                                        )
                                        PetType.CAT -> listOf(
                                            R.drawable.catsleep,
                                            R.drawable.catsleep2,
                                            R.drawable.catsleep3,
                                            R.drawable.catsleep4,
                                            R.drawable.catsleep5,
                                        )
                                        else -> listOf(
                                            R.drawable.bunnysleep,
                                            R.drawable.bunnysleep2,
                                            R.drawable.bunnysleep3
                                        )
                                    }

                                    LaunchedEffect(Unit) {
                                        while (true) {
                                            delay(250)
                                            currentFrame = (currentFrame + 1) % frames.size
                                        }
                                    }

                                    Image(
                                        painter = painterResource(id = frames[currentFrame]),
                                        contentDescription = "Sleeping Pet",
                                        modifier = Modifier
                                            .size(120.dp)
                                            .padding(bottom = 16.dp)
                                    )

                                    Text(
                                        text = "현재 수면 시간",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = formatTime(viewModel.currentSleepTime.collectAsState().value),
                                        style = MaterialTheme.typography.headlineLarge
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "누적 수면 시간",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = formatTime(viewModel.totalSleepTime.collectAsState().value),
                                        style = MaterialTheme.typography.headlineLarge
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "목표 수면 시간",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = formatTime(state.userPreferences.maxSleepTimeHours.toLong()),
                                        style = MaterialTheme.typography.headlineLarge
                                    )
                                }
                            }
                        }
                    }
                    is UserPreferencesState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is UserPreferencesState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("오류가 발생했습니다: ${state.message}")
                        }
                    }
                }
            }
        }

        // 축하 다이얼로그

    }
}