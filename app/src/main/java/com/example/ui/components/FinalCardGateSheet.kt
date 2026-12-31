package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.model.UserProfileDoc
import com.example.ui.theme.AlabasterStarlight
import com.example.ui.theme.AuroraMint
import com.example.ui.theme.ChampagneHairline
import com.example.ui.theme.ChampagnePearl
import com.example.ui.theme.DustyRose
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.MoonlitSilver
import com.example.ui.theme.MutedMoonGray
import com.example.ui.theme.PeriwinkleMist
import com.example.ui.theme.SilverHairline
import com.example.ui.theme.SmokedIndigo
import com.example.ui.theme.TwilightMidnight
import com.example.viewmodel.ReadingSessionUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinalCardGateSheet(
    session: ReadingSessionUiState,
    isSignedIn: Boolean,
    profile: UserProfileDoc?,
    onDismiss: () -> Unit,
    onSignedIn: () -> Unit,
    onUseWeeklyCredit: () -> Unit,
    onUseSingleCredit: () -> Unit,
    onPaySingleReading: () -> Unit,
    onSubscribeForWeekly: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val lockedIndex = session.pendingRevealSlotIndex?.takeIf { it in session.drawnCards.indices }
        ?: session.drawnCards.indexOfFirst { !it.flipped }.takeIf { it >= 0 }
    val finalPositionLabel = lockedIndex?.let { session.drawnCards[it].position.label } ?: "Final Card"
    val revealedCount = session.drawnCards.count { it.flipped }
    val totalCount = session.spread.cardCount

    val hasWeeklyCredit = session.spread.weeklySubEligible && (profile?.hasWeeklySixSpreadCredit == true)
    val hasSingleCredit = (profile?.singleCredits ?: 0L) > 0L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SmokedIndigo,
        contentColor = AlabasterStarlight
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = ChampagnePearl.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, ChampagneHairline)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = ChampagnePearl,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "FINAL CARD SEALED • $revealedCount/$totalCount REVEALED",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagnePearl
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "Reveal Your $finalPositionLabel Card",
                style = MaterialTheme.typography.headlineMedium,
                color = AlabasterStarlight,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (!isSignedIn) {
                    "Sign in with Google and complete checkout to flip your final card, unlock the AI whole-spread synthesis, and save this reading to your journal."
                } else {
                    "You're signed in! Unlock your final card to reveal its meaning, weave the complete ${session.spread.title} synthesis, and save it to your history."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MoonlitSilver,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            // 2-step progress indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GateStepPill(
                    stepLabel = "1. Sign In",
                    completed = isSignedIn,
                    active = !isSignedIn,
                    modifier = Modifier.weight(1f)
                )
                GateStepPill(
                    stepLabel = "2. Unlock Card",
                    completed = false,
                    active = isSignedIn,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(18.dp))

            if (!isSignedIn) {
                if (authError != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DustyRose.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, DustyRose.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = authError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = DustyRose,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }

                Button(
                    onClick = {
                        isSigningIn = true
                        authError = null
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isSigningIn = false
                                onSignedIn()
                            },
                            onAuthError = { msg ->
                                isSigningIn = false
                                authError = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isSigningIn = false
                            }
                        )
                    },
                    enabled = !isSigningIn,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MoonlitSilver,
                        contentColor = TwilightMidnight
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("final_gate_sign_in_button")
                ) {
                    if (isSigningIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = TwilightMidnight,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Continue with Google", fontWeight = FontWeight.SemiBold)
                    }
                }
            } else {
                // Step 2: Signed in — redeem credit, subscribe (for Solar Return), or pay exact spread price
                if (session.spread.subscriptionOnly) {
                    if (hasWeeklyCredit) {
                        Button(
                            onClick = onUseWeeklyCredit,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AuroraMint,
                                contentColor = TwilightMidnight
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("final_gate_weekly_credit_button")
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Use Weekly Solar Return Credit & Reveal", fontWeight = FontWeight.SemiBold)
                        }
                    } else if (profile?.hasActiveHoroscopeAccess != true) {
                        Button(
                            onClick = onSubscribeForWeekly,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MoonlitSilver,
                                contentColor = TwilightMidnight
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("final_gate_subscribe_button")
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Subscribe — $14.99/mo & Reveal Card", fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Includes 1 Solar Return Snapshot reading per week starting immediately, plus birthdate-accurate daily horoscopes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedMoonGray,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MidnightSlate,
                            border = BorderStroke(1.dp, ChampagneHairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Your weekly Solar Return Snapshot credit resets on ${com.example.data.model.CelestialCalendar.formatReadableDate(profile.weeklyResetEpochMs)}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagnePearl,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                } else {
                    if (hasSingleCredit) {
                        Button(
                            onClick = onUseSingleCredit,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MoonlitSilver,
                                contentColor = TwilightMidnight
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("final_gate_single_credit_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Use 1 Credit (${profile?.singleCredits ?: 0} left) & Reveal", fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    Button(
                        onClick = onPaySingleReading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasSingleCredit) MidnightSlate else MoonlitSilver,
                            contentColor = if (hasSingleCredit) AlabasterStarlight else TwilightMidnight
                        ),
                        border = if (hasSingleCredit) BorderStroke(1.dp, SilverHairline) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("final_gate_pay_button")
                    ) {
                        Icon(Icons.Rounded.Shop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Reveal Final Card — ${session.spread.formattedPrice}", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, SilverHairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Keep Reviewing My Cards", color = MoonlitSilver)
            }
        }
    }
}

@Composable
private fun GateStepPill(
    stepLabel: String,
    completed: Boolean,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = when {
        completed -> AuroraMint.copy(alpha = 0.14f)
        active -> PeriwinkleMist.copy(alpha = 0.16f)
        else -> MidnightSlate.copy(alpha = 0.6f)
    }
    val border = when {
        completed -> AuroraMint.copy(alpha = 0.45f)
        active -> ChampagneHairline
        else -> SilverHairline
    }
    val fg = when {
        completed -> AuroraMint
        active -> AlabasterStarlight
        else -> MutedMoonGray
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (completed) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = AuroraMint,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = stepLabel,
                style = MaterialTheme.typography.labelMedium,
                color = fg
            )
        }
    }
}
