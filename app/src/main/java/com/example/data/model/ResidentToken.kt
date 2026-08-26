package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents one of the 5 authorized household residents.
 * Each resident has a private secret token/passkey for voting.
 * Note: When a vote is cast, `hasVoted` is set to true, but the resident is NEVER
 * linked to the ballot record in the database to guarantee total voter anonymity.
 */
@Entity(tableName = "household_residents")
data class ResidentToken(
    @PrimaryKey val residentId: Int, // 1 to 5
    val residentName: String,
    val passcode: String, // 4-digit secret PIN
    val hasVoted: Boolean = false,
    val votedTimestamp: Long? = null
)
