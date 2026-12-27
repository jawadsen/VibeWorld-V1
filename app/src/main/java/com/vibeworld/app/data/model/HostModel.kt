package com.vibeworld.app.data.model

data class HostModel(
    val id: String = "",
    val name: String = "",
    val age: Int = 22,
    val country: String = "",
    val flag: String = "",
    val languages: String = "",
    val job: String = "",
    val bio: String = "",
    val photoUrl: String = "",
    val rating: Double = 5.0,
    val isOnline: Boolean = true,
    val videoCoinsPerMin: Long = 20L,
    val voiceCoinsPerMin: Long = 5L,
    val status: String = "approved" // pending | approved | rejected
)
