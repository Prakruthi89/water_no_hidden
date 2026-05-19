package com.example.anthar_jalawatchnaturalresources.data

data class BorewellLog(
    val id: String = "",
    val depth: Double,
    val yearOfDigging: Int,
    val yield: Double,
    val waterQuality: String = "Good",
    val notes: String = "",
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long = System.currentTimeMillis()
)
