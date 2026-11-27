package com.example.igccxi.shared.model

import kotlinx.serialization.Serializable

@Serializable
data class UserPresence(
    val uid: String = "",
    val lastActiveAt: Long = 0L,
    val appVersion: String = "2.4.0",
    val platform: String = "Web"
)
