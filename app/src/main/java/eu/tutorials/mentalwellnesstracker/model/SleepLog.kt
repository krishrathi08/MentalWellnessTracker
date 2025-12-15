package com.example.mentalwellnesstracker.data.model

import com.google.firebase.firestore.DocumentId
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

data class SleepLog(
    @DocumentId
    val id: String = "",
    val dateTimestamp: Long = LocalDate.now().atStartOfDay().toEpochSecond(ZoneOffset.UTC),

    val bedtimeTimestamp: Long = Instant.now().epochSecond,

    val wakeUpTimestamp: Long = Instant.now().epochSecond,

    val quality: Int = 0
) {
    constructor() : this("")

    fun getBedtimeLocalTime() = Instant.ofEpochSecond(bedtimeTimestamp)
        .atZone(ZoneId.systemDefault())
        .toLocalTime()

    fun getWakeUpLocalTime() = Instant.ofEpochSecond(wakeUpTimestamp)
        .atZone(ZoneId.systemDefault())
        .toLocalTime()

    fun getLocalDate() = Instant.ofEpochSecond(dateTimestamp)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
}