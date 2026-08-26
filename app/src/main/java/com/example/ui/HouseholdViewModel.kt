package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.HouseholdDatabase
import com.example.data.model.AnonymousBallot
import com.example.data.model.HouseProposal
import com.example.data.model.PassingThreshold
import com.example.data.model.ResidentToken
import com.example.data.model.VoteChoice
import com.example.data.repository.HouseholdVotingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class VotingUiState(
    val residents: List<ResidentToken> = emptyList(),
    val ballots: List<AnonymousBallot> = emptyList(),
    val proposal: HouseProposal = HouseProposal(),
    val authenticatedResident: ResidentToken? = null,
    val enteredPin: String = "",
    val pinError: String? = null,
    val selectedVote: VoteChoice? = null,
    val selectedAgePref: String? = null,
    val selectedCareDuty: String? = null,
    val selectedConcerns: Set<String> = emptySet(),
    val anonymousNote: String = "",
    val isVoteSubmitting: Boolean = false,
    val voteSuccessMessage: String? = null,
    val isResultsRevealed: Boolean = false,
    val currentTab: Int = 0, // 0: Vote, 1: Results, 2: Resident Keys, 3: Cat Compact
    val showResetDialog: Boolean = false,
    val editingResident: ResidentToken? = null
) {
    val votesCastCount: Int get() = ballots.size
    val totalResidents: Int get() = proposal.totalResidents
    val isAllVoted: Int get() = if (votesCastCount >= totalResidents) 1 else 0
    val yesVotes: Int get() = ballots.count { it.voteChoice == VoteChoice.YES }
    val noVotes: Int get() = ballots.count { it.voteChoice == VoteChoice.NO }
    val neutralVotes: Int get() = ballots.count { it.voteChoice == VoteChoice.NEUTRAL }

    val isProposalPassed: Boolean
        get() = yesVotes >= proposal.passingThreshold.requiredVotes
}

class HouseholdViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HouseholdVotingRepository

    private val _uiState = MutableStateFlow(VotingUiState())
    val uiState: StateFlow<VotingUiState> = _uiState.asStateFlow()

    init {
        val database = HouseholdDatabase.getDatabase(application)
        repository = HouseholdVotingRepository(database.householdDao())

        viewModelScope.launch {
            repository.ensureDefaultResidentsInitialized()
        }

        viewModelScope.launch {
            combine(repository.allResidents, repository.allBallots) { residents, ballots ->
                Pair(residents, ballots)
            }.collect { (residents, ballots) ->
                _uiState.value = _uiState.value.copy(
                    residents = residents,
                    ballots = ballots
                )
            }
        }
    }

    fun setTab(index: Int) {
        _uiState.value = _uiState.value.copy(currentTab = index)
    }

    fun onPinChange(newPin: String) {
        val filtered = newPin.filter { it.isDigit() }.take(4)
        _uiState.value = _uiState.value.copy(enteredPin = filtered, pinError = null)
    }

    fun authenticateWithPin(pinToVerify: String? = null) {
        val pin = pinToVerify ?: _uiState.value.enteredPin
        if (pin.length < 4) {
            _uiState.value = _uiState.value.copy(pinError = "Please enter your 4-digit resident PIN")
            return
        }

        viewModelScope.launch {
            val resident = repository.verifyPasscode(pin)
            if (resident == null) {
                _uiState.value = _uiState.value.copy(pinError = "Invalid Resident Passkey. Check 'Resident Keys' tab.")
            } else if (resident.hasVoted) {
                _uiState.value = _uiState.value.copy(
                    pinError = "Resident '${resident.residentName}' has already cast their secret ballot."
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    authenticatedResident = resident,
                    pinError = null,
                    selectedVote = null,
                    selectedConcerns = emptySet(),
                    anonymousNote = ""
                )
            }
        }
    }

    fun logoutVoter() {
        _uiState.value = _uiState.value.copy(
            authenticatedResident = null,
            enteredPin = "",
            selectedVote = null,
            selectedConcerns = emptySet(),
            anonymousNote = "",
            pinError = null
        )
    }

    fun selectVote(choice: VoteChoice) {
        _uiState.value = _uiState.value.copy(selectedVote = choice)
    }

    fun selectAgePref(age: String) {
        _uiState.value = _uiState.value.copy(selectedAgePref = age)
    }

    fun selectCareDuty(duty: String) {
        val currentDuty = _uiState.value.selectedCareDuty
        _uiState.value = _uiState.value.copy(
            selectedCareDuty = if (currentDuty == duty) null else duty
        )
    }

    fun toggleConcern(concern: String) {
        val current = _uiState.value.selectedConcerns.toMutableSet()
        if (current.contains(concern)) {
            current.remove(concern)
        } else {
            current.add(concern)
        }
        _uiState.value = _uiState.value.copy(selectedConcerns = current)
    }

    fun onAnonymousNoteChange(note: String) {
        _uiState.value = _uiState.value.copy(anonymousNote = note)
    }

    fun submitBallot() {
        val resident = _uiState.value.authenticatedResident ?: return
        val vote = _uiState.value.selectedVote ?: return

        _uiState.value = _uiState.value.copy(isVoteSubmitting = true)

        viewModelScope.launch {
            val ballot = AnonymousBallot(
                voteChoice = vote,
                preferredAge = if (vote == VoteChoice.YES) _uiState.value.selectedAgePref else null,
                careCommitment = if (vote == VoteChoice.YES) _uiState.value.selectedCareDuty else null,
                concernTags = if (vote != VoteChoice.YES) _uiState.value.selectedConcerns.joinToString(", ") else "",
                anonymousFeedback = _uiState.value.anonymousNote.trim(),
                castTimestamp = System.currentTimeMillis()
            )

            val success = repository.castVote(resident.residentId, ballot)
            if (success) {
                _uiState.value = _uiState.value.copy(
                    isVoteSubmitting = false,
                    authenticatedResident = null,
                    enteredPin = "",
                    selectedVote = null,
                    selectedConcerns = emptySet(),
                    anonymousNote = "",
                    voteSuccessMessage = "Your secret ballot has been safely recorded into the anonymous ballot box! 🎉",
                    currentTab = 1 // Switch to results/tally tab to see progress
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isVoteSubmitting = false,
                    pinError = "Could not record vote. You may have already voted."
                )
            }
        }
    }

    fun dismissSuccessMessage() {
        _uiState.value = _uiState.value.copy(voteSuccessMessage = null)
    }

    fun toggleRevealResults() {
        _uiState.value = _uiState.value.copy(
            isResultsRevealed = !_uiState.value.isResultsRevealed
        )
    }

    fun setPassingThreshold(threshold: PassingThreshold) {
        val updatedProposal = _uiState.value.proposal.copy(passingThreshold = threshold)
        _uiState.value = _uiState.value.copy(proposal = updatedProposal)
    }

    fun setEditingResident(resident: ResidentToken?) {
        _uiState.value = _uiState.value.copy(editingResident = resident)
    }

    fun saveResidentName(residentId: Int, newName: String) {
        viewModelScope.launch {
            repository.updateResidentName(residentId, newName)
            _uiState.value = _uiState.value.copy(editingResident = null)
        }
    }

    fun regenerateKey(residentId: Int) {
        viewModelScope.launch {
            repository.regeneratePasskey(residentId)
        }
    }

    fun showResetDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showResetDialog = show)
    }

    fun resetElectionSession() {
        viewModelScope.launch {
            repository.resetAllVotes()
            _uiState.value = _uiState.value.copy(
                showResetDialog = false,
                isResultsRevealed = false,
                authenticatedResident = null,
                enteredPin = "",
                pinError = null
            )
        }
    }

    fun regenerateAllKeysAndReset() {
        viewModelScope.launch {
            repository.regenerateAllPasskeysAndReset()
            _uiState.value = _uiState.value.copy(
                showResetDialog = false,
                isResultsRevealed = false,
                authenticatedResident = null,
                enteredPin = "",
                pinError = null
            )
        }
    }
}
