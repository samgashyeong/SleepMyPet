package com.seriousgame.sleepmypet.ui.main

import com.seriousgame.sleepmypet.ui.vm.UserPreferencesViewModel
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.seriousgame.sleepmypet.R
import com.seriousgame.sleepmypet.data.RType
import com.seriousgame.sleepmypet.data.StoreItem
import com.seriousgame.sleepmypet.ui.AlreadyPlacedItemDialog
import com.seriousgame.sleepmypet.ui.vm.UserPreferencesState
import com.seriousgame.sleepmypet.ui.vm.UserPreferencesEvent

@Composable
fun StoreScreen(state: UserPreferencesState, viewModel: UserPreferencesViewModel = viewModel()) {
    var showPurchaseDialog by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf<StoreItem?>(null) }
    val coins by viewModel.coins.collectAsState()
    val context = LocalContext.current
    var showUpgradeCongrats by remember { mutableStateOf(false) }
    var upgradedPet by remember { mutableStateOf<String?>(null) }
    var showAlready by remember { mutableStateOf(false) }
    val existingBed by viewModel.existingBad.collectAsState()
    val existingDesk by viewModel.existingDesk.collectAsState()
    val existingCloset by viewModel.existingCloset.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "상점",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // 보유 코인 표시
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("보유 코인: ${coins}", style = MaterialTheme.typography.titleMedium)
            Icon(
                painter = painterResource(id = R.drawable.noun_coin_4454990),
                contentDescription = "코인",
                modifier = Modifier.size(24.dp)
            )
        }

        when (state) {
            is UserPreferencesState.Success -> {
                val userPreferences = state.userPreferences
                val items = listOf(
                    StoreItem("강아지 간식", "8", R.drawable.noun_bone_5963099),
                    StoreItem("고양이 장난감", "8", R.drawable.noun_ice_cream_5963138),
                    StoreItem("토끼 모이", "8", R.drawable.noun_carrot_pixel_art_7662109),
                    StoreItem("옷장", "15", R.drawable.closet),
                    StoreItem("책상", "18", R.drawable.desk),
                    StoreItem("침대", "10", R.drawable.bed),
                )
                LazyColumn {
                    items(items.size) { it ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable {
                                    selectedItem = items[it]
                                    showPurchaseDialog = true
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = items[it].iconRes),
                                contentDescription = items[it].name,
                                modifier = Modifier.size(48.dp),
                                tint = Color.Unspecified
                            )
                            Spacer(Modifier.width(16.dp))
                            Text(items[it].name, modifier = Modifier.weight(1f))
                            Text(items[it].price, style = MaterialTheme.typography.titleMedium)
                            Icon(
                                painter = painterResource(id = R.drawable.noun_coin_4454990),
                                contentDescription = "코인",
                                modifier = Modifier.size(24.dp)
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

        // 구매 확인 다이얼로그
        if (showPurchaseDialog && selectedItem != null) {
            AlertDialog(
                onDismissRequest = { showPurchaseDialog = false },
                title = {
                    Text("구매 확인")
                },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            painter = painterResource(id = selectedItem!!.iconRes),
                            contentDescription = selectedItem!!.name,
                            modifier = Modifier.size(64.dp),
                            tint = Color.Unspecified
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "${selectedItem!!.name}을(를) 구매하시겠습니까?",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "가격: ${selectedItem!!.price}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Icon(
                                painter = painterResource(id = R.drawable.noun_coin_4454990),
                                contentDescription = "코인",
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showPurchaseDialog = false
                            if (coins >= selectedItem!!.price.toInt()) {
                                // 업그레이드 축하 다이얼로그 표시

                                val coinCal = true;
                                when (selectedItem!!.name) {
                                    "침대" -> {
                                        viewModel.onEvent(UserPreferencesEvent.UpdateExistingR(RType.BAD))
                                        if(existingBed) {
                                            showAlready = true
                                        }
                                    }
                                    "옷장" -> {
                                        viewModel.onEvent(UserPreferencesEvent.UpdateExistingR(RType.CLOSET))
                                        if(existingCloset) {
                                            showAlready = true
                                        }
                                    }
                                    "책상" -> {
                                        viewModel.onEvent(UserPreferencesEvent.UpdateExistingR(RType.DESK))
                                        if(existingDesk) {
                                            showAlready = true
                                        }
                                    }
                                    "강아지 간식" -> {
                                        upgradedPet = "강아지"
                                        showUpgradeCongrats = true
                                    }
                                    "고양이 장난감" -> {
                                        upgradedPet = "고양이"
                                        showUpgradeCongrats = true
                                    }
                                    "토끼 모이" -> {
                                        upgradedPet = "토끼"
                                        showUpgradeCongrats = true
                                    }
                                }
                                viewModel.onEvent(
                                    UserPreferencesEvent.PurchaseItem(selectedItem!!.name, selectedItem!!.price.toInt())
                                )
                            } else {
                                Toast.makeText(context, "코인이 부족합니다.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Text("구매")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showPurchaseDialog = false }
                    ) {
                        Text("취소")
                    }
                }
            )
        }

        // 업그레이드 축하 다이얼로그

        if(showAlready) {
            AlreadyPlacedItemDialog {
                showAlready = false
            }
        }

        // 업그레이드 축하 다이얼로그
        if (showUpgradeCongrats && upgradedPet != null) {
            AlertDialog(
                onDismissRequest = { showUpgradeCongrats = false },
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
                        Icon(
                            painter = painterResource(
                                id = when (upgradedPet) {
                                    "강아지" -> R.drawable.dogidle1
                                    "고양이" -> R.drawable.idle
                                    "토끼" -> R.drawable.bunnyidle
                                    else -> R.drawable.dogidle1
                                }
                            ),
                            contentDescription = upgradedPet,
                            modifier = Modifier
                                .size(120.dp)
                                .padding(16.dp),
                            tint = Color.Unspecified
                        )
                        Text(
                            "${upgradedPet}의 경험치가 올랐습니다!",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            "계속해서 키워보세요!",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showUpgradeCongrats = false }
                    ) {
                        Text("확인")
                    }
                }
            )
        }
    }
}