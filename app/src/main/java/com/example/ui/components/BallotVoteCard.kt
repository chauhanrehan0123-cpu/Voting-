package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ResidentToken
import com.example.data.model.VoteChoice
import com.example.ui.theme.SageSecondary
import com.example.ui.theme.VoteNoRed
import com.example.ui.theme.VoteYesGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BallotVoteCard(
    resident: ResidentToken,
    selectedVote: VoteChoice?,
    selectedAgePref: String?,
    selectedCareDuty: String?,
    selectedConcerns: Set<String>,
    anonymousNote: String,
    isSubmitting: Boolean,
    onSelectVote: (VoteChoice) -> Unit,
    onSelectAgePref: (String) -> Unit,
    onSelectCareDuty: (String) -> Unit,
    onToggleConcern: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSubmitBallot: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showConfirmDialog by remember { mutableStateOf(false) }

    val ageOptions = listOf("Any Cat", "Playful Kitten", "Calm Adult", "Gentle Senior")
    val careDutyOptions = listOf(
        "Shared feeding & play",
        "Litter box rotation",
        "Split vet/food costs",
        "Primary companion"
    )
    val commonConcerns = listOf(
        "Pet Allergies",
        "Vet & Food Expenses",
        "Litter Odor & Mess",
        "Furniture Scratching",
        "Noise / Night Activity",
        "Landlord Pet Deposit",
        "Vacation / Travel Care"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ballot_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Authorized Header Banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Authenticated: ${resident.residentName}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Secret ballot (unlinked from identity)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }

                    IconButton(
                        onClick = onCancel,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cancel and lock",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Cast Your Vote",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Select your vote below. You can also add anonymous preferences or concerns for the household.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 3 Big Vote Option Cards
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // YES Option with cute cat image
                VoteOptionCard(
                    title = "YES, Let's Adopt! 😻",
                    subtitle = "I support bringing a cat into our home",
                    isSelected = selectedVote == VoteChoice.YES,
                    activeColor = VoteYesGreen,
                    containerColor = Color(0xFFE8F5E9),
                    onSelect = { onSelectVote(VoteChoice.YES) },
                    imageRes = R.drawable.img_cat_yes,
                    testTag = "vote_yes_btn"
                )

                // NO Option with cross ❌ on cat image
                VoteOptionCard(
                    title = "NO, Not Right Now 🚫",
                    subtitle = "I prefer our household to remain pet-free",
                    isSelected = selectedVote == VoteChoice.NO,
                    activeColor = VoteNoRed,
                    containerColor = Color(0xFFFFEBEE),
                    onSelect = { onSelectVote(VoteChoice.NO) },
                    imageRes = R.drawable.img_cat_no,
                    testTag = "vote_no_btn"
                )

                // NEUTRAL Option
                VoteOptionCard(
                    title = "NEUTRAL / CONDITIONAL 🤔",
                    subtitle = "Open to it, but have questions or conditions",
                    isSelected = selectedVote == VoteChoice.NEUTRAL,
                    activeColor = MaterialTheme.colorScheme.tertiary,
                    containerColor = Color(0xFFFFF3E0),
                    onSelect = { onSelectVote(VoteChoice.NEUTRAL) },
                    icon = Icons.Default.HelpOutline,
                    testTag = "vote_neutral_btn"
                )
            }

            // Conditional sub-options depending on choice
            AnimatedVisibility(
                visible = selectedVote == VoteChoice.YES,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Text(
                        text = "Preferred Cat Age (optional):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ageOptions.forEach { age ->
                            FilterChip(
                                selected = selectedAgePref == age,
                                onClick = { onSelectAgePref(if (selectedAgePref == age) "" else age) },
                                label = { Text(age, fontSize = 12.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Care Role You're Willing to Help With (optional):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        careDutyOptions.forEach { duty ->
                            FilterChip(
                                selected = selectedCareDuty == duty,
                                onClick = { onSelectCareDuty(duty) },
                                label = { Text(duty, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = selectedVote == VoteChoice.NO || selectedVote == VoteChoice.NEUTRAL,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Text(
                        text = "Key Concerns (Anonymous tag):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        commonConcerns.forEach { concern ->
                            val isChecked = selectedConcerns.contains(concern)
                            FilterChip(
                                selected = isChecked,
                                onClick = { onToggleConcern(concern) },
                                label = { Text(concern, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Anonymous Feedback Note
            OutlinedTextField(
                value = anonymousNote,
                onValueChange = onNoteChange,
                label = { Text("Anonymous note/suggestions for roommates (optional)") },
                placeholder = { Text("e.g. Let's make sure bedroom doors stay closed for allergies...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("anonymous_note_input"),
                shape = RoundedCornerShape(12.dp),
                minLines = 2,
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Submit Button
            Button(
                onClick = { showConfirmDialog = true },
                enabled = selectedVote != null && !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_ballot_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (selectedVote) {
                        VoteChoice.YES -> VoteYesGreen
                        VoteChoice.NO -> VoteNoRed
                        VoteChoice.NEUTRAL -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.primary
                    }
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Cast Anonymous Ballot",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cancel & Pass Phone")
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = {
                Text(text = "Confirm Secret Ballot", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "You are voting '${selectedVote?.name}' on bringing a cat home.\n\n" +
                            "🔒 Your ballot is strictly anonymous and cannot be edited once cast. Proceed?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        onSubmitBallot()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when (selectedVote) {
                            VoteChoice.YES -> VoteYesGreen
                            VoteChoice.NO -> VoteNoRed
                            else -> MaterialTheme.colorScheme.primary
                        }
                    )
                ) {
                    Text("Confirm & Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Review")
                }
            }
        )
    }
}

@Composable
private fun VoteOptionCard(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    activeColor: Color,
    containerColor: Color,
    onSelect: () -> Unit,
    imageRes: Int? = null,
    icon: ImageVector? = null,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) containerColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = if (isSelected) BorderStroke(2.dp, activeColor) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(54.dp),
                contentAlignment = Alignment.Center
            ) {
                if (imageRes != null) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .then(
                                if (isSelected) Modifier.padding(1.dp)
                                else Modifier
                            )
                    )
                } else if (icon != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) activeColor else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                // Selection checkmark badge
                if (isSelected) {
                    Surface(
                        shape = CircleShape,
                        color = activeColor,
                        border = BorderStroke(2.dp, Color.White),
                        modifier = Modifier
                            .size(22.dp)
                            .align(Alignment.TopEnd)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
