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
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.billing.PLAY_BILLING_MODE_SANDBOX
import com.example.data.billing.PreparedPlayCheckout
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
import com.example.viewmodel.ActiveCheckoutRequest
import com.example.viewmodel.CheckoutKind

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayBillingCheckoutSheet(
    request: ActiveCheckoutRequest,
    onDismiss: () -> Unit,
    onLaunchLivePlayBilling: (PreparedPlayCheckout.LiveProduct) -> Unit,
    onConfirmSandboxSuccess: (referenceId: String, mode: String, productId: String, purchaseToken: String?) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isSub = request.kind == CheckoutKind.MONTHLY_SUBSCRIPTION
    val displayPrice = when (val p = request.prepared) {
        is PreparedPlayCheckout.LiveProduct -> p.formattedPrice
        is PreparedPlayCheckout.SandboxReady -> p.formattedPrice
        null -> if (isSub) "$14.99/mo" else (request.spread?.formattedPrice ?: "$1.99")
    }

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
                .padding(bottom = 32.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shop,
                    contentDescription = null,
                    tint = ChampagnePearl,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isSub) "Astral Horizon Membership" else (request.spread?.title ?: "Single Tarot Reading"),
                    style = MaterialTheme.typography.titleLarge,
                    color = AlabasterStarlight
                )
            }

            Spacer(Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MidnightSlate,
                border = BorderStroke(1.dp, if (isSub) ChampagneHairline else SilverHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = displayPrice.removeSuffix("/mo"),
                            style = MaterialTheme.typography.displayMedium,
                            color = AlabasterStarlight
                        )
                        Text(
                            text = if (isSub) "per month • Google Play" else "one-time • Google Play",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagnePearl
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (isSub) {
                            "Includes 1 weekly Solar Return Snapshot (6-card) reading starting immediately, daily zodiac horoscopes calibrated to your birthdate, reading archive, and PDF/JSON exports. Managed through Google Play Subscriptions."
                        } else {
                            "Unlocks ${request.spread?.title ?: "your selected spread"} (${request.spread?.cardCount ?: 3} cards) with full upright/reversed meanings, AI spread summary, and archive export."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlitSilver
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            when {
                request.isPreparing -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MoonlitSilver,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Connecting to Google Play Billing…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedMoonGray
                        )
                    }
                }
                request.errorMessage != null -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DustyRose.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, DustyRose.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = request.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = DustyRose,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            when (val prepared = request.prepared) {
                is PreparedPlayCheckout.LiveProduct -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AuroraMint.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, AuroraMint.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = AuroraMint,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Verified Google Play product (${prepared.productId}). Pay using Google Play balance, cards, or saved payment methods.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AuroraMint
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { onLaunchLivePlayBilling(prepared) },
                        enabled = !request.isProcessing && context.findActivity() != null,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MoonlitSilver,
                            contentColor = TwilightMidnight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("play_billing_live_pay_button")
                    ) {
                        if (request.isProcessing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = TwilightMidnight,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Rounded.Shop, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Continue with Google Play — ${prepared.formattedPrice}",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                is PreparedPlayCheckout.SandboxReady -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PeriwinkleMist.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, PeriwinkleMist.copy(alpha = 0.38f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Science,
                                contentDescription = null,
                                tint = ChampagnePearl,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "Google Play Test Sandbox",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChampagnePearl
                                )
                                Text(
                                    text = "${prepared.reason} Confirming below records a test-mode Google Play receipt (${prepared.referenceId}) for product '${prepared.productId}' so you can test every paid flow.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonlitSilver
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = TwilightMidnight.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, SilverHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = prepared.productId,
                                style = MaterialTheme.typography.bodySmall,
                                color = AlabasterStarlight
                            )
                            Text(
                                text = "TEST INSTRUMENT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedMoonGray
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            onConfirmSandboxSuccess(
                                prepared.referenceId,
                                PLAY_BILLING_MODE_SANDBOX,
                                prepared.productId,
                                "sandbox_token_${prepared.referenceId}"
                            )
                        },
                        enabled = !request.isProcessing,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MoonlitSilver,
                            contentColor = TwilightMidnight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("play_billing_sandbox_confirm_button")
                    ) {
                        if (request.isProcessing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = TwilightMidnight,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isSub) "Confirm Test Membership — $14.99/mo" else "Confirm Test Reading — $displayPrice",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                null -> Unit
            }

            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onDismiss,
                enabled = !request.isProcessing,
                border = BorderStroke(1.dp, SilverHairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Cancel", color = MoonlitSilver)
            }
        }
    }
}
