package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AnonymousBallot
import com.example.data.model.PassingThreshold
import com.example.data.model.VoteChoice
import com.example.ui.VotingUiState
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.SageSecondary
import com.example.ui.theme.VoteNoRed
import com.example.ui.theme.VoteYesGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsView(
    uiState: VotingUiState,
    onToggleReveal: () -> Unit,
    onChangeThreshold: (PassingThreshold) -> Unit,
    onShowResetDialog: (Boolean) -> Unit,
    onResetSession: () -> Unit,
    onRegenerateAllAndReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalVoted = uiState.votesCastCount
    val totalResidents = uiState.totalResidents
    val isComplete = totalVoted >= totalResidents
    val isRevealed = isComplete || uiState.isResultsRevealed

    var thresholdDropdownExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("results_view_container"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Verdict Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = when {
                    !isRevealed -> MaterialTheme.colorScheme.surface
                    uiState.isProposalPassed -> Color(0xFFE8F5E9)
                    isComplete && !uiState.isProposalPassed -> Color(0xFFFFEBEE)
                    else -> MaterialTheme.colorScheme.surface
                }
            ),
            border = BorderStroke(
                1.dp,
                when {
                    !isRevealed -> MaterialTheme.colorScheme.outline
                    uiState.isProposalPassed -> VoteYesGreen
                    isComplete && !uiState.isProposalPassed -> VoteNoRed
                    else -> MaterialTheme.colorScheme.outline
                }
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = when {
                        !isRevealed -> MaterialTheme.colorScheme.surfaceVariant
                        uiState.isProposalPassed -> VoteYesGreen
                        isComplete && !uiState.isProposalPassed -> VoteNoRed
                        else -> AmberPrimary
                    },
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when {
                                !isRevealed -> Icons.Default.Lock
                                uiState.isProposalPassed -> Icons.Default.CheckCircle
                                isComplete && !uiState.isProposalPassed -> Icons.Default.Warning
                                else -> Icons.Default.HourglassEmpty
                            },
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = when {
                        !isRevealed -> "Ballot Box Sealed ($totalVoted of $totalResidents Voted)"
                        uiState.isProposalPassed -> "🎉 CAT APPROVED! (${uiState.yesVotes} YES)"
                        isComplete && !uiState.isProposalPassed -> "❌ ADOPTION ON HOLD (${uiState.yesVotes} YES, ${uiState.noVotes} NO)"
                        else -> "📊 Current Tally (${totalVoted}/$totalResidents Cast)"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        !isRevealed -> MaterialTheme.colorScheme.onSurface
                        uiState.isProposalPassed -> VoteYesGreen
                        isComplete && !uiState.isProposalPassed -> VoteNoRed
                        else -> MaterialTheme.colorScheme.primary
                    },
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = when {
                        !isRevealed -> "Results remain hidden to avoid influencing remaining voters until all 5 residents have voted."
                        uiState.isProposalPassed -> "The household threshold of ${uiState.proposal.passingThreshold.requiredVotes} votes was met! Time to prepare the home for our new cat!"
                        isComplete && !uiState.isProposalPassed -> "The proposal did not meet the ${uiState.proposal.passingThreshold.title} requirement. Review household feedback below."
                        else -> "In-progress preview. ${totalResidents - totalVoted} resident(s) have not voted yet."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Passing rule chip
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "Rule: ${uiState.proposal.passingThreshold.title}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Tally & Breakdown Section (Revealed or Sealed State)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Vote Distribution",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    // Early reveal toggle if not complete
                    if (!isComplete) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (uiState.isResultsRevealed) "Hide Early" else "Reveal Early",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Switch(
                                checked = uiState.isResultsRevealed,
                                onCheckedChange = { onToggleReveal() }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (isRevealed && totalVoted > 0) {
                    // YES Bar
                    VoteProgressBar(
                        label = "YES (Adopt Cat)",
                        count = uiState.yesVotes,
                        total = totalVoted,
                        barColor = VoteYesGreen,
                        imageRes = R.drawable.img_cat_yes
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // NO Bar
                    VoteProgressBar(
                        label = "NO (Keep Pet-Free)",
                        count = uiState.noVotes,
                        total = totalVoted,
                        barColor = VoteNoRed,
                        imageRes = R.drawable.img_cat_no
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // NEUTRAL Bar
                    VoteProgressBar(
                        label = "NEUTRAL / UNDECIDED",
                        count = uiState.neutralVotes,
                        total = totalVoted,
                        barColor = AmberPrimary
                    )
                } else if (!isRevealed) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Anonymous Vault Locked",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Toggle 'Reveal Early' above or wait for all 5 ballots to be cast.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Text(
                        text = "No votes have been cast yet. Go to the Vote tab to cast the first ballot!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Passing Threshold Settings Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Household Adoption Threshold",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Select the agreement level needed to approve bringing a cat home:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                ExposedDropdownMenuBox(
                    expanded = thresholdDropdownExpanded,
                    onExpandedChange = { thresholdDropdownExpanded = !thresholdDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = uiState.proposal.passingThreshold.title,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = thresholdDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = thresholdDropdownExpanded,
                        onDismissRequest = { thresholdDropdownExpanded = false }
                    ) {
                        PassingThreshold.values().forEach { threshold ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(threshold.title, fontWeight = FontWeight.Bold)
                                        Text(threshold.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                },
                                onClick = {
                                    onChangeThreshold(threshold)
                                    thresholdDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Anonymous Feedback & Concerns Wall
        if (isRevealed && uiState.ballots.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = null,
                            tint = AmberPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Anonymous Household Notes & Concerns",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    uiState.ballots.forEachIndexed { index, ballot ->
                        AnonymousBallotSummaryItem(index = index + 1, ballot = ballot)
                        if (index < uiState.ballots.lastIndex) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }

        // Reset & Re-vote Session Actions
        OutlinedButton(
            onClick = { onShowResetDialog(true) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Reset Election / Start New Vote")
        }
    }

    if (uiState.showResetDialog) {
        AlertDialog(
            onDismissRequest = { onShowResetDialog(false) },
            title = {
                Text(text = "Reset Household Vote", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "Do you want to reset all cast ballots for a new discussion/vote?\n\n" +
                            "• 'Clear Votes Only': Keeps existing resident PINs and allows everyone to vote again.\n" +
                            "• 'Regenerate All Passkeys': Clears votes and generates fresh 4-digit PINs for all 5 residents."
                )
            },
            confirmButton = {
                Button(
                    onClick = onResetSession,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Clear Votes Only")
                }
            },
            dismissButton = {
                TextButton(onClick = onRegenerateAllAndReset) {
                    Text("Regenerate All PINs")
                }
            }
        )
    }
}

@Composable
private fun VoteProgressBar(
    label: String,
    count: Int,
    total: Int,
    barColor: Color,
    imageRes: Int? = null
) {
    val percentage = if (total > 0) (count.toFloat() / total.toFloat()) else 0f
    val animatedProgress by animateFloatAsState(targetValue = percentage, label = "bar_progress")

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (imageRes != null) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(10.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "$count votes (${(percentage * 100).toInt()}%)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = barColor
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = barColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

@Composable
private fun AnonymousBallotSummaryItem(
    index: Int,
    ballot: AnonymousBallot
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when (ballot.voteChoice) {
                        VoteChoice.YES -> VoteYesGreen
                        VoteChoice.NO -> VoteNoRed
                        VoteChoice.NEUTRAL -> AmberPrimary
                    }
                ) {
                    Text(
                        text = "Ballot #${index}: ${ballot.voteChoice.name}",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                if (ballot.preferredAge != null) {
                    Text(
                        text = "Pref: ${ballot.preferredAge}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (ballot.careCommitment != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "🤝 Care Pledge: ${ballot.careCommitment}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = SageSecondary
                )
            }

            if (ballot.concernTags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "⚠️ Concerns: ${ballot.concernTags}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = VoteNoRed
                )
            }

            if (ballot.anonymousFeedback.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "\"${ballot.anonymousFeedback}\"",
                        fontSize = 12.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}
