package com.seriousgame.sleepmypet.ui.main

import com.seriousgame.sleepmypet.ui.vm.UserPreferencesEvent
import com.seriousgame.sleepmypet.ui.vm.UserPreferencesViewModel
import android.annotation.SuppressLint
import android.content.ContentValues.TAG
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.seriousgame.sleepmypet.ui.theme.SleepMyPetTheme
import androidx.compose.ui.platform.LocalContext
import com.seriousgame.sleepmypet.data.PetType
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import androidx.compose.foundation.Image
import kotlinx.coroutines.delay
import com.seriousgame.sleepmypet.data.LIGHT_THRESHOLD
import com.seriousgame.sleepmypet.R
import com.seriousgame.sleepmypet.ui.vm.UserPreferencesState
import com.seriousgame.sleepmypet.ui.vm.UserPreferencesViewModelFactory
import com.seriousgame.sleepmypet.util.formatTime

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: UserPreferencesViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SleepMyPetTheme {
                // ViewModel을 Activity의 프로퍼티에 저장
                viewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                    factory = UserPreferencesViewModelFactory(applicationContext)
                )
                SleepMyPetApp()
            }
        }
    }

    override fun onPause() {
        super.onPause()
        // 홈화면 등으로 나가면 SleepMode를 MAIN으로 변경
        if (::viewModel.isInitialized) {
            viewModel.changeSleepMode(SleepMode.MAIN)
        }

    }
}

enum class BottomTab(val label: String, val icon: Int) {
    Main("메인", R.drawable.noun_house_4454993),
    Store("상점", R.drawable.noun_cart_158797),
    PetList("펫 리스트", R.drawable.noun_dog_5963086),
    Settings("설정", R.drawable.noun_settings_pixel_art_2758641)
}

enum class SleepMode {
    MAIN, A, B
}

@SuppressLint("StateFlowValueCalledInComposition")
@Composable
fun SleepMyPetApp() {
    var selectedTab by remember { mutableStateOf(BottomTab.Main) }
    val viewModel: UserPreferencesViewModel = viewModel(
        factory = UserPreferencesViewModelFactory(LocalContext.current.applicationContext)
    )
    val state by viewModel.state.collectAsState()
    val sleepMode by viewModel.sleepMode.collectAsState()
    val lightLevel by viewModel.lightLevel.collectAsState()
    val currentSleepTime by viewModel.currentSleepTime.collectAsState()
    val totalSleepTime by viewModel.totalSleepTime.collectAsState()
    val selectedPetType by viewModel.selectPetType.collectAsState()
    val todayFirstEnter by viewModel.todayFirstEnter.collectAsState()
    val isTodaySuccess by viewModel.isTodaySuccess.collectAsState()
    val yesterdaySuccess by viewModel.yesterdaySuccess.collectAsState()
    val consecutiveDays by viewModel.consecutiveDays.collectAsState()
    var showYesterdayResultDialog by remember { mutableStateOf(false) }
    var showSleepResultDialog by remember { mutableStateOf(false) }
    var showCongratsDialog by remember { mutableStateOf(false) }
    var earnedCoins by remember { mutableStateOf(0) }
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val lightSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT) }
    val accelerometerSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    var lastUpdateTime = remember { System.currentTimeMillis() }
    var isSleeping = remember { false }
    var sleepStartTime = remember { 0L }

    val sensorListener = remember {
        object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_LIGHT -> {
                        val lx = event.values[0]
                        viewModel.setLightLevel(lx)
                        when (sleepMode) {
                            SleepMode.A -> {
                                if (lx < LIGHT_THRESHOLD) {
                                    Log.d(TAG, "onSensorChanged: 센서값 으로 인해 B로 변경")
                                    viewModel.changeSleepMode(SleepMode.B)
                                    viewModel.setCurrentSleepTime(0L)
                                }
                            }
                            SleepMode.B -> {
                                if (lx >= LIGHT_THRESHOLD) {
                                    Log.d(TAG, "onSensorChanged: 센서값으로 메인으로 변경")
                                    viewModel.changeSleepMode(SleepMode.MAIN)
                                }
                            }
                            else -> {}
                        }
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        val x = event.values[0]
                        val y = event.values[1]
                        val z = event.values[2]
                        val accelSum = kotlin.math.abs(x) + kotlin.math.abs(y) + kotlin.math.abs(z)
                       // Log.d(TAG, "가속도 센서 값: x=$x, y=$y, z=$z, 합=$accelSum")
                        if (accelSum > 11) {
                            //Log.d(TAG, "가속도 합 $accelSum > 20, 메인화면으로 전환")
                            viewModel.changeSleepMode(SleepMode.MAIN)
                        }
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
    }



    LaunchedEffect(todayFirstEnter) {
        if (todayFirstEnter) {
            viewModel.onEvent(UserPreferencesEvent.ResetTotalSleepTime())
        }
    }

    LaunchedEffect(sleepMode) {
        when (sleepMode) {
            SleepMode.A, SleepMode.B -> {
                // A 모드와 B 모드 모두에서 센서 활성화
                lightSensor?.let { sensor ->
                    sensorManager.registerListener(
                        sensorListener,
                        sensor,
                        SensorManager.SENSOR_DELAY_NORMAL
                    )
                }

                accelerometerSensor?.let { sensor ->
                    sensorManager.registerListener(
                        sensorListener,
                        sensor,
                        SensorManager.SENSOR_DELAY_NORMAL
                    )
                }
            }
            SleepMode.MAIN -> {
                // MAIN 모드일 때만 센서 비활성화
                sensorManager.unregisterListener(sensorListener)
                //sensorManager.unregisterListener(accelerometerListener)
            }
        }
    }

    // 수면 시간 누적 로직
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000) // 1초마다 체크
            when (sleepMode) {
                SleepMode.B -> {
                    if (!isSleeping) {
                        isSleeping = true
                        sleepStartTime = System.currentTimeMillis()
                        Log.d(TAG, "수면 시작 시간: $sleepStartTime")
                    }
                    val currentTime = System.currentTimeMillis()

                    val sleepDuration = (currentTime - sleepStartTime) / 1000 // 초 단위
                    if (sleepDuration > 0) {
                        Log.d(TAG, "SleepMyPetApp: ${sleepDuration}")
                        viewModel.onEvent(UserPreferencesEvent.UpdateTotalSleepTime(sleepDuration.toInt()))
                        viewModel.onEvent(UserPreferencesEvent.UpdateCurrentSleepTime(sleepDuration.toInt()))
                    }
                }
                else -> {
                    if (isSleeping) {
                        isSleeping = false
                        Log.d(TAG, "수면 종료")
                        showSleepResultDialog = true

                        val maxSleepTime = when (state) {
                            is UserPreferencesState.Success -> (state as UserPreferencesState.Success).userPreferences.maxSleepTimeHours.toLong()
                            else -> 0L
                        }
                        Log.d(TAG, "SleepMyPetApp: ${totalSleepTime} ${isTodaySuccess}")
                        if (totalSleepTime >= maxSleepTime && !showCongratsDialog && !isTodaySuccess) {
                            // 코인 계산 (1시간당 6코인)
                            Log.d(TAG, "SleepMyPetApp: 수면 성공!")
                            when(state){
                                is UserPreferencesState.Success -> {
                                    earnedCoins = ((maxSleepTime) * 6).toInt()
                                    Log.d(TAG, "SleepMyPetApp: 획득한 코인: ${earnedCoins+(state as UserPreferencesState.Success).userPreferences.coins}")
                                    viewModel.onEvent(
                                        UserPreferencesEvent.UpdateCoins(
                                        earnedCoins+(state as UserPreferencesState.Success).userPreferences.coins
                                    ))
                                    viewModel.onEvent(UserPreferencesEvent.UpdateIsTodaySuccess(true))
                                    viewModel.onEvent(UserPreferencesEvent.UpdateConsecutiveDays(1))
                                    showCongratsDialog = true
                                }
                                else -> {}
                            }
                        }
                    }
                }
            }
        }
    }

    if (showYesterdayResultDialog) {
        AlertDialog(
            onDismissRequest = { /* 강제 */ },
            title = { Text("전날 목표 미달성") },
            text = {
                Column {
                    Text("전날 목표 수면시간을 채우지 못했습니다.")
                    Text("전날 수면 시간: ${formatTime(totalSleepTime)}")
                    Text("연속 수면이 0일로 초기화되고, 모든 캐릭터의 경험치가 50 감소합니다.")
                }
            },
            confirmButton = {
                Button(onClick = {
                    // 연속 수면 0일로
                    viewModel.onEvent(UserPreferencesEvent.UpdateConsecutiveDays(-consecutiveDays))
                    // 경험치 50씩 감소
                    viewModel.onEvent(UserPreferencesEvent.UpdatePetExperience(PetType.DOG,-50))
                    viewModel.onEvent(UserPreferencesEvent.UpdatePetExperience(PetType.CAT,-50))
                    viewModel.onEvent(UserPreferencesEvent.UpdatePetExperience(PetType.RABBIT,-50))
                    // 오늘 첫 진입 false로 변경
                    viewModel.onEvent(UserPreferencesEvent.UpdateFirstEnter(false))
                    showYesterdayResultDialog = false
                }) {
                    Text("확인")
                }
            }
        )
    }

    if (showCongratsDialog) {
        AlertDialog(
            onDismissRequest = { showCongratsDialog = false },
            title = {
                Text(
                    "축하합니다! 🎉",
                    style = MaterialTheme.typography.headlineMedium
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // 선택된 펫 이미지
                    Image(
                        painter = painterResource(
                            id = when (selectedPetType) {
                                PetType.DOG -> R.drawable.dogidle1
                                PetType.CAT -> R.drawable.idle
                                PetType.RABBIT -> R.drawable.bunnyidle
                            }
                        ),
                        contentDescription = "Selected Pet",
                        modifier = Modifier
                            .size(120.dp)
                            .padding(16.dp)
                    )

                    Text(
                        "목표 수면 시간을 달성했습니다!",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.noun_coin_4454990),
                            contentDescription = "Coin",
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            " +$earnedCoins",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }

                    Text(
                        "코인을 획득했습니다!",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "선택한 펫의 경험치가 30 증가합니다.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCongratsDialog = false
                        //viewModel.onEvent(UserPreferencesEvent.UpdateCoins(earnedCoins))
                        viewModel.onEvent(UserPreferencesEvent.UpdatePetExperience(selectedPetType, 30))
                    }
                ) {
                    Text("확인")
                }
            }
        )
    }

    if (showSleepResultDialog) {
        AlertDialog(
            onDismissRequest = { showSleepResultDialog = false },
            title = {
                Text("수면 완료!", style = MaterialTheme.typography.headlineMedium)
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val currentPet = when (selectedPetType) {
                        PetType.DOG -> R.drawable.dogidle1
                        PetType.CAT -> R.drawable.idle
                        PetType.RABBIT -> R.drawable.bunnyidle
                    }
                    // 펫 이미지
                    when (state) {
                        is UserPreferencesState.Success -> {
                            Image(
                                painter = painterResource(id = currentPet),
                                contentDescription = "Pet",
                                modifier = Modifier
                                    .size(120.dp)
                                    .padding(8.dp)
                            )
                        }
                        else -> {}
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 수면 시간 정보
                    Text(
                        "오늘의 수면 시간: ${formatTime(currentSleepTime)}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "누적 수면 시간: ${formatTime(totalSleepTime)}",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 수면 평가
                    val evaluation = when {
                        currentSleepTime >= 3 * 3600 -> "완벽한 수면이었어요! 펫이 매우 행복해 보여요 😊"
                        currentSleepTime >= 2 * 3600 -> "좋은 수면이었어요! 펫이 만족해 보여요 😄"
                        currentSleepTime >= 1 * 3600 -> "괜찮은 수면이었어요. 펫이 조금 더 자고 싶어해요 😌"
                        else -> "짧은 수면이었어요. 펫이 조금 피곤해 보여요 😴"
                    }
                    Text(
                        evaluation,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSleepResultDialog = false
                        viewModel.setCurrentSleepTime(0L)
                    }
                ) {
                    Text("확인")
                }
            }
        )
    }

    DisposableEffect(Unit) {
        val lightListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_LIGHT) {
                    val lux = event.values[0]
                    //Log.d(TAG, "조도센서 값: $lux lx")
                    viewModel.setLightLevel(lux)
                    if (sleepMode == SleepMode.A && lux <= LIGHT_THRESHOLD) {
                        Log.d(TAG, "조도가 51 lx 이하로 감지됨")
                        viewModel.changeSleepMode(SleepMode.B)
                        viewModel.setStartTime(System.currentTimeMillis())
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                //Log.d(TAG, "조도센서 정확도 변경: $accuracy")
            }
        }

        val accelerometerListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    // 가속도 센서 데이터 처리
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]
                    val accelSum = kotlin.math.abs(x) + kotlin.math.abs(y) + kotlin.math.abs(z)
                    //Log.d(TAG, "가속도 센서 값: x=$x, y=$y, z=$z, 합=$accelSum")
                    if (accelSum > 20) {
                        viewModel.changeSleepMode(SleepMode.MAIN)
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        // 센서 등록 시 감도 설정 변경
        sensorManager.registerListener(
            lightListener,
            lightSensor,
            SensorManager.SENSOR_DELAY_NORMAL
        )
        sensorManager.registerListener(
            accelerometerListener,
            accelerometerSensor,
            SensorManager.SENSOR_DELAY_NORMAL
        )

        onDispose {
            sensorManager.unregisterListener(lightListener)
            sensorManager.unregisterListener(accelerometerListener)
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(selectedTab = selectedTab, onTabSelected = { selectedTab = it })
        },
        floatingActionButton = {
            if (sleepMode == SleepMode.MAIN) {
                FloatingActionButton(
                    onClick = {
                        Log.d(TAG, "MainScreen: 플로팅 버튼 클릭")
                        // 센서 리스너를 먼저 등록한 후 A 모드로 전환
                        lightSensor?.let { sensor ->
                            sensorManager.registerListener(
                                sensorListener,
                                sensor,
                                SensorManager.SENSOR_DELAY_NORMAL
                            )
                        }

                        viewModel.changeSleepMode(SleepMode.A)
                        selectedTab = BottomTab.Main
                        Log.d(TAG, "MainScreen: sleepMode 변경됨 - $sleepMode")
                    }
                ) {
                    Icon(painter = painterResource(id = R.drawable.noun_play_6049832), contentDescription = "수면 모드 시작", Modifier.size(40.dp))
                }
            }
        },
        floatingActionButtonPosition = FabPosition.End,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(color = MaterialTheme.colorScheme.secondary),) {
                PetArea(viewModel)
            }
            Box(modifier = Modifier
                .weight(1f)
                .fillMaxWidth()) {
                when (selectedTab) {
                    BottomTab.Main -> MainScreen(state, viewModel, lightLevel)
                    BottomTab.Store -> StoreScreen(state, viewModel)
                    BottomTab.PetList -> PetListScreen(state, viewModel, { pet ->
                        viewModel.onEvent(
                            UserPreferencesEvent.UpdateSelectedPet(pet.type)
                        )
                    })

                    BottomTab.Settings -> SettingsScreen(state, viewModel)
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(selectedTab: BottomTab, onTabSelected: (BottomTab) -> Unit) {
    NavigationBar {
        BottomTab.values().forEach { tab ->
            NavigationBarItem(
                icon = {
                    Icon(
                        painter = painterResource(id = tab.icon),
                        contentDescription = tab.label,
                        modifier = Modifier.size(40.dp)
                    )
                },
                label = { Text(tab.label) },
                selected = selectedTab == tab,
                onClick = { onTabSelected(tab) }
            )
        }
    }
}












