package com.samil.app.models

data class Ad(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val category: String = "",
    val sellerPhone: String = "",
    val condition: String = "مستعمل",
    val timestamp: Long = 0L
)
