package com.example.mentalwellnesstracker.data.model

import com.google.firebase.firestore.DocumentId

data class Habit(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val targetValue: Int = 1,
    val type: String = "binary",
    val creationTimestamp: Long = 0
) {
    constructor() : this("")
}