package com.vibeworld.app.data.model

enum class UserRole { MEMBER, HOST, ADMIN }

data class HostProfile(
    val id: String,
    val name: String,
    val age: Int,
    val country: String,
    val flag: String,
    val languages: String,
    val job: String,
    val bio: String,
    val rating: Double,
    val videoCoinsPerMin: Int,
    val voiceCoinsPerMin: Int,
    val isOnline: Boolean = true,
    val marriageIntent: Boolean = true
)

data class GiftItem(
    val id: String,
    val emoji: String,
    val name: String,
    val coins: Int
)

data class CoinPack(
    val id: String,
    val coins: Int,
    val priceUsd: String,
    val bonusLabel: String = ""
)

data class LedgerEntry(
    val title: String,
    val date: String,
    val amountText: String,
    val isPositive: Boolean
)
