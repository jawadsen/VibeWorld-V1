package com.vibeworld.app.data.model

data class UserModel(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val gender: String = "", // male | female
    val age: Int = 0,
    val role: String = "member", // member | host | admin
    val country: String = "",
    val language: String = "ar",
    val status: String = "active", // active | banned
    val coinsBalance: Long = 0L,
    val freeTrialUsed: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val profileCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
