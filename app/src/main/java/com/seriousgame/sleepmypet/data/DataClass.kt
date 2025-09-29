package com.seriousgame.sleepmypet.data

import com.seriousgame.sleepmypet.R

data class StoreItem(val name: String, val price: String, val iconRes: Int)

val iconMap = mapOf(
    "침대" to R.drawable.bed,
    "고양이 장난감" to R.drawable.noun_ice_cream_5963138,
    "강아지 간식" to R.drawable.noun_bone_5963099,
    "토끼 모이" to R.drawable.noun_cart_158797,
    "옷장" to R.drawable.closet,
    "책상" to R.drawable.desk
)


enum class RType {
    BAD, DESK, CLOSET
}


data class Pet(
    val name: String,
    val level: Int,
    val iconRes: Int,
    val locked: Boolean,
    val type: PetType,
    val thought: String,
    val exp: Int = 0,  // 현재 경험치
    val maxExp: Int = 100  // 레벨업에 필요한 경험치
)

enum class ItemName { CLOSET, DESK, BED }
private const val TAG = "MainActivity"
// 조도센서 관련 상수
const val LIGHT_THRESHOLD = 20f  // B 모드로 전환되는 임계값
const val LIGHT_MAX = 20f       // 최대 조도값 (퍼센테이지 계산용)