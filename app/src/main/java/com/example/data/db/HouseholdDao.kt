package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.AnonymousBallot
import com.example.data.model.ResidentToken
import kotlinx.coroutines.flow.Flow

@Dao
interface HouseholdDao {

    @Query("SELECT * FROM household_residents ORDER BY residentId ASC")
    fun getAllResidents(): Flow<List<ResidentToken>>

    @Query("SELECT * FROM household_residents WHERE residentId = :id LIMIT 1")
    suspend fun getResidentById(id: Int): ResidentToken?

    @Query("SELECT * FROM household_residents WHERE passcode = :passcode LIMIT 1")
    suspend fun getResidentByPasscode(passcode: String): ResidentToken?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResidents(residents: List<ResidentToken>)

    @Update
    suspend fun updateResident(resident: ResidentToken)

    @Query("SELECT * FROM anonymous_ballots ORDER BY ballotId ASC")
    fun getAllBallots(): Flow<List<AnonymousBallot>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBallot(ballot: AnonymousBallot)

    @Query("DELETE FROM anonymous_ballots")
    suspend fun clearBallots()

    @Query("UPDATE household_residents SET hasVoted = 0, votedTimestamp = NULL")
    suspend fun resetResidentVotes()

    /**
     * Casts an anonymous vote atomically:
     * 1. Marks the resident token as having voted
     * 2. Inserts the ballot completely detached from resident identity
     */
    @Transaction
    suspend fun castAnonymousBallot(residentId: Int, ballot: AnonymousBallot) {
        val resident = getResidentById(residentId) ?: return
        updateResident(resident.copy(hasVoted = true, votedTimestamp = System.currentTimeMillis()))
        insertBallot(ballot)
    }

    /**
     * Resets the election with new passkeys
     */
    @Transaction
    suspend fun resetElection(newResidents: List<ResidentToken>) {
        clearBallots()
        insertResidents(newResidents)
    }
}
