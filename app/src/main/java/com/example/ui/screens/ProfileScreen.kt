package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Locale
import com.example.data.model.CelestialCalendar
import com.example.data.model.PaymentReceiptDoc
import com.example.data.model.SubscriptionStatus
import com.example.data.model.UserProfileDoc
import com.example.data.model.ZodiacSign
import com.example.data.billing.PLAY_BILLING_MODE_LIVE
import com.example.data.billing.PlayBillingStatus
import com.example.ui.components.BirthDatePickerModal
import com.example.ui.components.CelestialCard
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
import com.example.ui.theme.TwilightMidnight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfileDoc?,
    payments: List<PaymentReceiptDoc>,
    readingsCount: Int,
    horoscopesCount: Int,
    billingStatus: PlayBillingStatus,
    isManagingSubscription: Boolean,
    onSelectZodiac: (ZodiacSign) -> Unit,
    onSaveBirthDate: (String) -> Unit,
    onSubscribe: () -> Unit,
    onCancelSubscription: (UserProfileDoc) -> Unit,
    onResumeSubscription: (UserProfileDoc) -> Unit,
    onRestorePurchases: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeMember = profile?.hasActiveHoroscopeAccess == true
    val status = profile?.statusEnum ?: SubscriptionStatus.FREE
    val initial = (profile?.displayName?.firstOrNull() ?: 'A').uppercaseChar().toString()
    var showBirthDatePicker by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "PROFILE & MEMBERSHIP",
                    style = MaterialTheme.typography.headlineLarge,
                    color = AlabasterStarlight
                )
            }

            // Account Header Card
            item {
                CelestialCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = CircleShape,
                            color = MidnightSlate,
                            border = BorderStroke(1.5.dp, ChampagneHairline)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initial,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = ChampagnePearl
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile?.displayName ?: "Astral Seeker",
                                style = MaterialTheme.typography.titleLarge,
                                color = AlabasterStarlight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = profile?.email.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedMoonGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "$readingsCount readings • $horoscopesCount horoscopes",
                                style = MaterialTheme.typography.labelSmall,
                                color = PeriwinkleMist
                            )
                        }
                    }
                }
            }

            // Subscription & Weekly Allowance Card
            item {
                CelestialCard(highlighted = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = ChampagnePearl, modifier = Modifier.size(18.dp))
                            Text(
                                text = status.label,
                                style = MaterialTheme.typography.titleLarge,
                                color = AlabasterStarlight
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (activeMember) AuroraMint.copy(alpha = 0.16f) else MidnightSlate,
                            border = BorderStroke(1.dp, if (activeMember) AuroraMint.copy(alpha = 0.45f) else SilverHairline)
                        ) {
                            Text(
                                text = if (activeMember) "$14.99/mo" else "FREE",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (activeMember) AuroraMint else MutedMoonGray,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    if (activeMember && profile != null) {
                        val weeklyReady = profile.hasWeeklySixSpreadCredit
                        Text(
                            text = if (status == SubscriptionStatus.CANCELED_AT_PERIOD_END) {
                                "Access continues until ${CelestialCalendar.formatReadableDate(profile.renewalEpochMs)}."
                            } else {
                                "Next renewal: ${CelestialCalendar.formatReadableDate(profile.renewalEpochMs)}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagnePearl
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Weekly Solar Return Snapshot",
                                style = MaterialTheme.typography.labelMedium,
                                color = MoonlitSilver
                            )
                            Text(
                                text = if (weeklyReady) "1 of 1 Ready" else "Used • Resets ${CelestialCalendar.formatReadableDate(profile.weeklyResetEpochMs)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (weeklyReady) AuroraMint else MutedMoonGray
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { if (weeklyReady) 1f else 0f },
                            color = AuroraMint,
                            trackColor = MidnightSlate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Single reading credits: ${profile.singleCredits}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedMoonGray
                        )
                        Spacer(Modifier.height(14.dp))
                        if (status == SubscriptionStatus.CANCELED_AT_PERIOD_END) {
                            Button(
                                onClick = { onResumeSubscription(profile) },
                                enabled = !isManagingSubscription,
                                colors = ButtonDefaults.buttonColors(containerColor = MoonlitSilver, contentColor = TwilightMidnight),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("resume_subscription_button")
                            ) {
                                if (isManagingSubscription) CircularProgressIndicator(Modifier.size(18.dp), color = TwilightMidnight, strokeWidth = 2.dp)
                                else Text("Resume Auto-Renewal", fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onCancelSubscription(profile) },
                                enabled = !isManagingSubscription,
                                border = BorderStroke(1.dp, DustyRose.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("cancel_subscription_button")
                            ) {
                                if (isManagingSubscription) CircularProgressIndicator(Modifier.size(18.dp), color = DustyRose, strokeWidth = 2.dp)
                                else Text("Cancel at Period End", color = DustyRose)
                            }
                        }
                    } else {
                        Text(
                            text = "Unlock 1 Solar Return Snapshot reading per week starting immediately upon subscribing, plus daily horoscopes calibrated to your birthdate.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlitSilver
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Single reading credits available: ${profile?.singleCredits ?: 0L}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedMoonGray
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onSubscribe,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MoonlitSilver, contentColor = TwilightMidnight),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("profile_subscribe_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Join Astral Membership — $14.99/mo", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Google Play Billing Status
            item {
                CelestialCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Shop, contentDescription = null, tint = PeriwinkleMist, modifier = Modifier.size(18.dp))
                            Text("GOOGLE PLAY BILLING", style = MaterialTheme.typography.labelMedium, color = PeriwinkleMist)
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (billingStatus.anyLiveProductLoaded) AuroraMint.copy(alpha = 0.16f) else ChampagnePearl.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, if (billingStatus.anyLiveProductLoaded) AuroraMint.copy(alpha = 0.45f) else ChampagneHairline)
                        ) {
                            Text(
                                text = billingStatus.badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (billingStatus.anyLiveProductLoaded) AuroraMint else ChampagnePearl,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = billingStatus.statusDetail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedMoonGray
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onRestorePurchases,
                        enabled = !isManagingSubscription,
                        border = BorderStroke(1.dp, SilverHairline),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("restore_purchases_button")
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, tint = MoonlitSilver, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Restore Play Purchases", color = MoonlitSilver, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Preferred Birthdate & Zodiac Sign Selector
            item {
                CelestialCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("BIRTHDATE & ZODIAC", style = MaterialTheme.typography.labelSmall, color = ChampagnePearl)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (profile?.hasBirthDate == true) {
                                    CelestialCalendar.formatIsoBirthDateReadable(profile.birthDate)
                                } else {
                                    "Add birthdate for accurate horoscopes"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (profile?.hasBirthDate == true) MoonlitSilver else MutedMoonGray
                            )
                        }
                        OutlinedButton(
                            onClick = { showBirthDatePicker = true },
                            border = BorderStroke(1.dp, ChampagneHairline),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("profile_birthdate_button")
                        ) {
                            Icon(Icons.Rounded.Cake, contentDescription = null, tint = ChampagnePearl, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (profile?.hasBirthDate == true) "Change" else "Set Birthdate",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagnePearl
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val currentSign = profile?.zodiacEnum ?: ZodiacSign.LIBRA
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ZodiacSign.entries.forEach { sign ->
                            val selected = sign == currentSign
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectZodiac(sign) },
                                label = { Text("${sign.symbol} ${sign.displayName}", style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MoonlitSilver,
                                    selectedLabelColor = TwilightMidnight,
                                    containerColor = MidnightSlate,
                                    labelColor = MoonlitSilver
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = SilverHairline,
                                    selectedBorderColor = MoonlitSilver
                                )
                            )
                        }
                    }
                }
            }

            // Receipt Ledger
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = ChampagnePearl, modifier = Modifier.size(16.dp))
                    Text("PAYMENT RECEIPTS", style = MaterialTheme.typography.labelMedium, color = ChampagnePearl)
                }
            }

            if (payments.isEmpty()) {
                item {
                    CelestialCard(contentPadding = 16.dp) {
                        Text(
                            text = "No receipts yet. Individual spreads ($1.99–$6.99) and membership charges ($14.99/mo) will appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedMoonGray
                        )
                    }
                }
            } else {
                items(payments, key = { it.id }) { pay ->
                    CelestialCard(contentPadding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pay.description,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AlabasterStarlight
                                )
                                Text(
                                    text = "${CelestialCalendar.formatShortDateTime(pay.createdAt?.toDate()?.time ?: 0L)} • ${if (pay.paymentMode == PLAY_BILLING_MODE_LIVE) "Google Play" else "Test Sandbox"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedMoonGray
                                )
                            }
                            Text(
                                text = if (pay.amountCents > 0L) "$${String.format(Locale.US, "%.2f", pay.amountCents / 100.0)}" else pay.status.uppercase(Locale.US),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (pay.amountCents > 0L) ChampagnePearl else PeriwinkleMist
                            )
                        }
                    }
                }
            }

            // Subscription & Reflection Notice
            item {
                Text(
                    text = "Readings and daily horoscopes are offered for personal reflection and entertainment. Astral Membership renews monthly via Google Play until canceled in your Google Play Subscriptions settings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedMoonGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Sign Out
            item {
                Spacer(Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    border = BorderStroke(1.dp, SilverHairline),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = MoonlitSilver, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out", color = MoonlitSilver)
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showBirthDatePicker) {
        BirthDatePickerModal(
            initialIsoDate = profile?.birthDate.orEmpty(),
            onDismiss = { showBirthDatePicker = false },
            onConfirmIsoDate = { iso -> onSaveBirthDate(iso) }
        )
    }
}
