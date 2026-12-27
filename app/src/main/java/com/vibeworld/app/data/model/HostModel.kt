package com.vibeworld.app.data.model

data class HostModel(
    val id: String = "",
    val uid: String = "",
    val name: String = "",
    val age: Int = 22,
    val country: String = "",
    val city: String = "",
    val flag: String = "",
    val goal: String = "",
    val maritalStatus: String = "",
    val heightCm: Int = 0,
    val weightKg: Int = 0,
    val languages: String = "",
    val languageCodes: List<String> = emptyList(),
    val job: String = "",
    val education: String = "",
    val religion: String = "",
    val smoking: String = "",
    val bio: String = "",
    val photoUrl: String = "",
    val photos: List<String> = emptyList(), // حد أقصى 6 صور
    val rating: Double = 5.0,
    val reviewsCount: Long = 0L,
    val totalCalls: Long = 0L,
    val isOnline: Boolean = true,
    val isBusy: Boolean = false,
    val isVerified: Boolean = false,
    val isBanned: Boolean = false,
    val lastSeen: Long = 0L,
    val videoCoinsPerMin: Long = 20L,
    val voiceCoinsPerMin: Long = 5L,
    val status: String = "approved", // pending | approved | rejected
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)
