package com.example.data.repository

import com.example.data.db.HouseholdDao
import com.example.data.model.AnonymousBallot
import com.example.data.model.ResidentToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.random.Random

class HouseholdVotingRepository(private val dao: HouseholdDao) {

    val allResidents: Flow<List<ResidentToken>> = dao.getAllResidents()
    val allBallots: Flow<List<AnonymousBallot>> = dao.getAllBallots()

    suspend fun ensureDefaultResidentsInitialized() {
        val existing = allResidents.first()
        if (existing.isEmpty() || existing.size < 5) {
            val defaultNames = listOf(
                "Rehan",
                "Amrin",
                "Naznin",
                "Aamin",
                "Nasrin"
            )
            val initialTokens = (1..5).map { index ->
                // Generate a friendly 4-digit numeric code
                val pin = String.format("%04d", Random.nextInt(1000, 9999))
                ResidentToken(
                    residentId = index,
                    residentName = defaultNames.getOrElse(index - 1) { "Resident $index" },
                    passcode = pin,
                    hasVoted = false
                )
            }
            dao.insertResidents(initialTokens)
        } else {
            // If already initialized with old placeholders, migrate to the household resident names
            val targetNames = listOf("Rehan", "Amrin", "Naznin", "Aamin", "Nasrin")
            existing.forEach { resident ->
                val expectedName = targetNames.getOrNull(resident.residentId - 1)
                if (expectedName != null && resident.residentName.startsWith("Resident")) {
                    dao.updateResident(resident.copy(residentName = expectedName))
                }
            }
        }
    }

    suspend fun verifyPasscode(enteredPin: String): ResidentToken? {
        val clean = enteredPin.trim()
        if (clean.isEmpty()) return null
        return dao.getResidentByPasscode(clean)
    }

    suspend fun castVote(residentId: Int, ballot: AnonymousBallot): Boolean {
        val resident = dao.getResidentById(residentId) ?: return false
        if (resident.hasVoted) return false
        dao.castAnonymousBallot(residentId, ballot)
        return true
    }

    suspend fun updateResidentName(residentId: Int, newName: String) {
        val resident = dao.getResidentById(residentId) ?: return
        dao.updateResident(resident.copy(residentName = newName.trim()))
    }

    suspend fun regeneratePasskey(residentId: Int): String {
        val resident = dao.getResidentById(residentId) ?: return ""
        val newPin = String.format("%04d", Random.nextInt(1000, 9999))
        dao.updateResident(resident.copy(passcode = newPin))
        return newPin
    }

    suspend fun resetAllVotes() {
        dao.clearBallots()
        dao.resetResidentVotes()
    }

    suspend fun regenerateAllPasskeysAndReset() {
        val existing = allResidents.first()
        val resetList = existing.map { resident ->
            val newPin = String.format("%04d", Random.nextInt(1000, 9999))
            resident.copy(passcode = newPin, hasVoted = false, votedTimestamp = null)
        }
        dao.resetElection(resetList)
    }
}
