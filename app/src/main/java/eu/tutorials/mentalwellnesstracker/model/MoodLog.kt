package com.example.mentalwellnesstracker.data.model

import com.google.firebase.firestore.DocumentId
import java.time.LocalDateTime
import java.time.ZoneOffset

data class MoodLog(
    @DocumentId
    val id: String = "",

    val timestamp: Long = 0,
    val rating: Int = 0,
    val reflection: String? = null
) {
    constructor() : this("")
}