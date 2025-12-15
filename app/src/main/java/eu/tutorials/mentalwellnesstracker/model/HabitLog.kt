package com.example.mentalwellnesstracker.data.model

import com.google.firebase.firestore.DocumentId
import java.time.LocalDate
import java.time.ZoneOffset

data class HabitLog(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val habitId: String = "",
    val logDateTimestamp: Long = LocalDate.now().atStartOfDay().toEpochSecond(ZoneOffset.UTC),
    val loggedValue: Int = 0
) {
    constructor() : this("")
}