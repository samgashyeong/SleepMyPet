package com.seriousgame.sleepmypet.ui.main
import com.seriousgame.sleepmypet.ui.vm.UserPreferencesViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.seriousgame.sleepmypet.data.Pet
import com.seriousgame.sleepmypet.R
import com.seriousgame.sleepmypet.ui.vm.UserPreferencesState
import com.seriousgame.sleepmypet.data.PetType
import com.seriousgame.sleepmypet.ui.PetDetailDialog

@Composable
fun PetListScreen(
    state: UserPreferencesState,
    viewModel: UserPreferencesViewModel,
    onPetSelected: (Pet) -> Unit
) {
    var showPetDetail by remember { mutableStateOf(false) }
    var selectedPet by remember { mutableStateOf<Pet?>(null) }
    val selectedPetType by viewModel.selectPetType.collectAsState()
    val dogExperience by viewModel.dogExperience.collectAsState()
    val catExperience by viewModel.catExperience.collectAsState()
    val rabbitExperience by viewModel.rabbitExperience.collectAsState()
    val dogLv by viewModel.dogLv.collectAsState()
    val catLv by viewModel.catLv.collectAsState()
    val rabbitLv by viewModel.rabbitLv.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        when (state) {
            is UserPreferencesState.Success -> {
                val userPreferences = state.userPreferences
                val pets = listOf(
                    Pet(
                        "개",
                        dogLv,
                        R.drawable.dogidle1,
                        userPreferences.isDogUnlocked,
                        PetType.DOG,
                        "주인님, 오늘도 함께 놀아요!",
                        exp = dogExperience%100,
                        maxExp = 100
                    ),
                    Pet(
                        "고양이",
                        catLv,
                        R.drawable.idle,
                        userPreferences.isCatUnlocked,
                        PetType.CAT,
                        "주인님, 저는 독립적인 고양이예요~",
                        exp = catExperience%100,
                        maxExp = 100
                    ),
                    Pet(
                        "토끼",
                        rabbitLv,
                        R.drawable.bunnyidle,
                        userPreferences.isParrotUnlocked,
                        PetType.RABBIT,
                        "주인님, 오늘도 즐거운 하루 되세요!",
                        exp = rabbitExperience%100,
                        maxExp = 100
                    )
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                ) {
                    items(pets.size) { it ->
                        Card(
                            modifier = Modifier
                                .padding(8.dp)
                                .fillMaxWidth()
                                .clickable {
                                    selectedPet = pets[it]
                                    showPetDetail = true
                                },
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    painter = painterResource(id = pets[it].iconRes),
                                    contentDescription = pets[it].name,
                                    modifier = Modifier.size(48.dp),
                                    tint = if (pets[it].locked) Color.Unspecified else Color.Gray
                                )
                                Text(pets[it].name)
                                Text("Lv.${pets[it].level}")
                                // 경험치 바
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .padding(vertical = 4.dp)
                                        .background(
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(pets[it].exp.toFloat() / pets[it].maxExp)
                                            .fillMaxHeight()
                                            .background(
                                                color = MaterialTheme.colorScheme.primary,
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                    )
                                }
                                Text(
                                    "${pets[it].exp}/${pets[it].maxExp}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (!pets[it].locked) {
                                    Row {
                                        Icon(
                                            painter = painterResource(id = R.drawable.noun_locked_5942700),
                                            contentDescription = "잠김",
                                            modifier = Modifier.size(24.dp),
                                            tint = Color.Gray
                                        )
                                        Text("잠김", color = Color.Gray)
                                    }
                                }
                            }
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

        if (showPetDetail && selectedPet != null) {
            PetDetailDialog(
                pet = selectedPet!!,
                onDismiss = { showPetDetail = false },
                onSelectPet = {
                    viewModel.setSelectPetType(selectedPet!!.type)
                    showPetDetail = false
                }
            )
        }
    }
}

@Composable
fun PetItem(
    name: String,
    isUnlocked: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable(enabled = isUnlocked, onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            if (!isUnlocked) {
                Icon(
                    painter = painterResource(id = R.drawable.noun_locked_5942700),
                    contentDescription = "잠금",
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}


