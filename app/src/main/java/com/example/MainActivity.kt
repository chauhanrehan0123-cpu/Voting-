package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.HowToVote
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.HouseholdViewModel
import com.example.ui.components.BallotVoteCard
import com.example.ui.components.CatCareAgreementView
import com.example.ui.components.CatHeroHeader
import com.example.ui.components.PasskeyInputShield
import com.example.ui.components.ResidentKeyManager
import com.example.ui.components.ResultsView
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SageSecondary

class MainActivity : ComponentActivity() {

    private val viewModel: HouseholdViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                HouseholdVotingApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun HouseholdVotingApp(viewModel: HouseholdViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.voteSuccessMessage) {
        uiState.voteSuccessMessage?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            viewModel.dismissSuccessMessage()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bottom_nav_bar")
                    .windowInsetsPadding(WindowInsets.navigationBars),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = uiState.currentTab == 0,
                    onClick = { viewModel.setTab(0) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.currentTab == 0) Icons.Filled.HowToVote else Icons.Outlined.HowToVote,
                            contentDescription = "Vote Ballot"
                        )
                    },
                    label = { Text("Vote", fontWeight = if (uiState.currentTab == 0) FontWeight.Bold else FontWeight.Normal) },
                    modifier = Modifier.testTag("tab_vote")
                )

                NavigationBarItem(
                    selected = uiState.currentTab == 1,
                    onClick = { viewModel.setTab(1) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.currentTab == 1) Icons.Filled.Assessment else Icons.Outlined.Assessment,
                            contentDescription = "Tally & Results"
                        )
                    },
                    label = { Text("Results", fontWeight = if (uiState.currentTab == 1) FontWeight.Bold else FontWeight.Normal) },
                    modifier = Modifier.testTag("tab_results")
                )

                NavigationBarItem(
                    selected = uiState.currentTab == 2,
                    onClick = { viewModel.setTab(2) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.currentTab == 2) Icons.Filled.Key else Icons.Outlined.Key,
                            contentDescription = "Passkeys"
                        )
                    },
                    label = { Text("Passkeys", fontWeight = if (uiState.currentTab == 2) FontWeight.Bold else FontWeight.Normal) },
                    modifier = Modifier.testTag("tab_keys")
                )

                NavigationBarItem(
                    selected = uiState.currentTab == 3,
                    onClick = { viewModel.setTab(3) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.currentTab == 3) Icons.Filled.Assignment else Icons.Outlined.Assignment,
                            contentDescription = "Cat Compact"
                        )
                    },
                    label = { Text("Compact", fontWeight = if (uiState.currentTab == 3) FontWeight.Bold else FontWeight.Normal) },
                    modifier = Modifier.testTag("tab_rules")
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Hero Header with Progress
            CatHeroHeader(
                votesCast = uiState.votesCastCount,
                totalResidents = uiState.totalResidents
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Main Tab Content Area
            AnimatedContent(
                targetState = uiState.currentTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "tab_content_transition"
            ) { tabIndex ->
                when (tabIndex) {
                    0 -> {
                        // Voting Tab: Either enter passkey or cast ballot
                        if (uiState.authenticatedResident == null) {
                            PasskeyInputShield(
                                residents = uiState.residents,
                                enteredPin = uiState.enteredPin,
                                pinError = uiState.pinError,
                                onPinChange = viewModel::onPinChange,
                                onVerifyPin = { viewModel.authenticateWithPin(it) },
                                onNavigateToKeysTab = { viewModel.setTab(2) }
                            )
                        } else {
                            BallotVoteCard(
                                resident = uiState.authenticatedResident!!,
                                selectedVote = uiState.selectedVote,
                                selectedAgePref = uiState.selectedAgePref,
                                selectedCareDuty = uiState.selectedCareDuty,
                                selectedConcerns = uiState.selectedConcerns,
                                anonymousNote = uiState.anonymousNote,
                                isSubmitting = uiState.isVoteSubmitting,
                                onSelectVote = viewModel::selectVote,
                                onSelectAgePref = viewModel::selectAgePref,
                                onSelectCareDuty = viewModel::selectCareDuty,
                                onToggleConcern = viewModel::toggleConcern,
                                onNoteChange = viewModel::onAnonymousNoteChange,
                                onSubmitBallot = viewModel::submitBallot,
                                onCancel = viewModel::logoutVoter
                            )
                        }
                    }

                    1 -> {
                        // Results & Tally Tab
                        ResultsView(
                            uiState = uiState,
                            onToggleReveal = viewModel::toggleRevealResults,
                            onChangeThreshold = viewModel::setPassingThreshold,
                            onShowResetDialog = viewModel::showResetDialog,
                            onResetSession = viewModel::resetElectionSession,
                            onRegenerateAllAndReset = viewModel::regenerateAllKeysAndReset
                        )
                    }

                    2 -> {
                        // Resident Keys Management Tab
                        ResidentKeyManager(
                            residents = uiState.residents,
                            editingResident = uiState.editingResident,
                            onSetEditingResident = viewModel::setEditingResident,
                            onSaveName = viewModel::saveResidentName,
                            onRegenerateKey = viewModel::regenerateKey,
                            onSelectResidentToVote = { pin ->
                                viewModel.onPinChange(pin)
                                viewModel.authenticateWithPin(pin)
                                viewModel.setTab(0)
                            }
                        )
                    }

                    3 -> {
                        // Cat Compact / Rules Tab
                        CatCareAgreementView()
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

