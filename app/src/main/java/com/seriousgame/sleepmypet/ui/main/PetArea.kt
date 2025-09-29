package com.seriousgame.sleepmypet.ui.main

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.seriousgame.sleepmypet.R
import com.seriousgame.sleepmypet.data.PetType
import com.seriousgame.sleepmypet.ui.vm.UserPreferencesViewModel
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun PetArea(viewModel: UserPreferencesViewModel) {
    var currentFrame by remember { mutableStateOf(0) }
    val selectedPetType by viewModel.selectPetType.collectAsState()
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var isInitialized by remember { mutableStateOf(false) }
    var boxWidth by remember { mutableStateOf(0) }
    var boxHeight by remember { mutableStateOf(0) }
    val existingBad by viewModel.existingBad.collectAsState()
    val existingDesk by viewModel.existingDesk.collectAsState()
    val existingCloset by viewModel.existingCloset.collectAsState()
    val petSize = 120.dp
    val purchasedItems by viewModel.purchasedItems.collectAsState()

    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }

    var frames by remember {
        mutableStateOf(
            when (selectedPetType) {
                PetType.DOG -> listOf(
                    R.drawable.dogidle1,
                    R.drawable.dogidle2,
                    R.drawable.dogidle3,
                    R.drawable.dogidle4,
                    R.drawable.dogidle5,
                    R.drawable.dogidle6
                )
                PetType.CAT -> listOf(
                    R.drawable.idle,
                    R.drawable.idle2,
                    R.drawable.idle3,
                    R.drawable.idle4,
                    R.drawable.idle5,
                    R.drawable.idle6,
                    R.drawable.idle7,
                    R.drawable.idle8,
                    R.drawable.idle9,
                    R.drawable.idle10
                )
                else -> listOf(
                    R.drawable.bunnyidle,
                    R.drawable.bunnyidle2,
                    R.drawable.bunnyidle3
                )
            }
        )
    }

    LaunchedEffect(selectedPetType) {
        currentFrame = 0 // 선택이 바뀌면 초기화
        frames = when (selectedPetType) {
            PetType.DOG -> listOf(
                R.drawable.dogidle1,
                R.drawable.dogidle2,
                R.drawable.dogidle3,
                R.drawable.dogidle4,
                R.drawable.dogidle5,
                R.drawable.dogidle6
            )
            PetType.CAT -> listOf(
                R.drawable.idle,
                R.drawable.idle2,
                R.drawable.idle3,
                R.drawable.idle4,
                R.drawable.idle5,
                R.drawable.idle6,
                R.drawable.idle7,
                R.drawable.idle8,
                R.drawable.idle9,
                R.drawable.idle10
            )
            else -> listOf(
                R.drawable.bunnyidle,
                R.drawable.bunnyidle2,
                R.drawable.bunnyidle3,
            )
        }
        while (true) {
            delay(if (selectedPetType == PetType.CAT) 200 else 200)
            currentFrame = (currentFrame + 1) % frames.size
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.secondary)
            .onGloballyPositioned { layoutCoordinates ->
                if (!isInitialized) {
                    boxWidth = layoutCoordinates.size.width
                    boxHeight = layoutCoordinates.size.height
                    offsetX = (boxWidth / 2f) - (petSize.value / 2)
                    offsetY = (boxHeight * 0.3f)
                    isInitialized = true
                }
            }
    ) {
        // Display purchased items
        purchasedItems.forEach { item ->
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .offset { IntOffset(item.x.roundToInt(), item.y.roundToInt()) }
            ) {
                Image(
                    painter = painterResource(id = item.iconRes),
                    contentDescription = item.name,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }


        if (existingBad) {
            Image(
                painter = painterResource(id = R.drawable.bed),
                contentDescription = "침대",
                modifier = Modifier
                    .size(100.dp)
                    .offset {
                        // 왼쪽 아래: x=0, y=boxHeight-이미지높이
                        val imageHeightPx = with(density) { 100.dp.toPx() }
                        IntOffset(0, (boxHeight - imageHeightPx).toInt())
                    }
            )
        }

        // 책상: 부모의 오른쪽 아래
        if (existingDesk) {
            Image(
                painter = painterResource(id = R.drawable.desk),
                contentDescription = "책상",
                modifier = Modifier
                    .size(100.dp)
                    .offset {
                        // 오른쪽 아래: x=boxWidth-이미지너비, y=boxHeight-이미지높이
                        val imageWidthPx = with(density) { 100.dp.toPx() }
                        val imageHeightPx = with(density) { 100.dp.toPx() }
                        IntOffset(0, 0)
                    }
            )
        }

        // 옷장: 부모의 오른쪽 위
        if (existingCloset) {
            Image(
                painter = painterResource(id = R.drawable.closet),
                contentDescription = "옷장",
                modifier = Modifier
                    .size(100.dp)
                    .offset {
                        // 오른쪽 위: x=boxWidth-이미지너비, y=0
                        val imageWidthPx = with(density) { 100.dp.toPx() }
                        IntOffset((boxWidth - imageWidthPx).toInt(), 0)
                    }
            )
        }


        // Pet
        Box(
            modifier = Modifier
                .size(100.dp)
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { isDragging = true },
                        onDragEnd = { isDragging = false },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            offsetX = (offsetX + dragAmount.x).coerceIn(
                                0f,
                                boxWidth - petSize.value
                            )
                            offsetY = (offsetY + dragAmount.y).coerceIn(
                                0f,
                                boxHeight - petSize.value
                            )
                        }
                    )
                }
        ) {
            Image(
                painter = painterResource(id = frames[currentFrame]),
                contentDescription = "Pet Animation",
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}