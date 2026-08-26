package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class VoteChoice {
    YES,
    NO,
    NEUTRAL
}

/**
 * An unlinked, anonymous ballot stored without voter identity.
 * Contains the voting choice and optional anonymized preferences/concerns.
 */
@Entity(tableName = "anonymous_ballots")
data class AnonymousBallot(
    @PrimaryKey(autoGenerate = true) val ballotId: Int = 0,
    val voteChoice: VoteChoice,
    val preferredAge: String? = null, // e.g. "Kitten", "Young Adult", "Senior Cat", "Any"
    val careCommitment: String? = null, // e.g. "Litter duty & feeding", "Vet bills co-pay", "Companion & playtime"
    val concernTags: String = "", // Comma-separated list of concerns e.g. "Allergies, Rent deposit, Noise"
    val anonymousFeedback: String = "", // Anonymous message to the household
    val castTimestamp: Long = System.currentTimeMillis()
)
