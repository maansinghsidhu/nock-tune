package com.northfield.nocktune.ui.components

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.nocktune.R
import com.northfield.nocktune.data.billing.AppTier
import com.northfield.nocktune.data.billing.BillingUiState
import com.northfield.nocktune.data.billing.ProPlan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProPaywallSheet(
    billingState: BillingUiState,
    onSelectPlan: (Activity, ProPlan) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .testTag("sheet_pro_paywall"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.paywall_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            val features = listOf(
                R.string.paywall_feat_ai,
                R.string.paywall_feat_pdf,
                R.string.paywall_feat_sync,
                R.string.paywall_feat_cold,
            )
            features.forEach { resId ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(resId),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            if (billingState.hasPendingPurchase) {
                Text(
                    text = stringResource(R.string.pro_pending_msg),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            PlanOptionCard(
                title = stringResource(R.string.plan_yearly_title),
                price = billingState.productPrices[ProPlan.YEARLY.productId]
                    ?: ProPlan.YEARLY.fallbackPrice,
                badge = stringResource(R.string.plan_yearly_badge),
                highlighted = true,
                tag = "btn_plan_yearly",
                onClick = { activity?.let { onSelectPlan(it, ProPlan.YEARLY) } },
            )
            PlanOptionCard(
                title = stringResource(R.string.plan_monthly_title),
                price = billingState.productPrices[ProPlan.MONTHLY.productId]
                    ?: ProPlan.MONTHLY.fallbackPrice,
                badge = null,
                highlighted = false,
                tag = "btn_plan_monthly",
                onClick = { activity?.let { onSelectPlan(it, ProPlan.MONTHLY) } },
            )
            PlanOptionCard(
                title = stringResource(R.string.plan_lifetime_title),
                price = billingState.productPrices[ProPlan.LIFETIME.productId]
                    ?: ProPlan.LIFETIME.fallbackPrice,
                badge = null,
                highlighted = false,
                tag = "btn_plan_lifetime",
                onClick = { activity?.let { onSelectPlan(it, ProPlan.LIFETIME) } },
            )

            if (!billingState.statusMessage.isNullOrBlank()) {
                Text(
                    text = billingState.statusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            // Debug / Test Pro Preview switch for offline E2E verification
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.pro_preview_label),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text = if (billingState.activeTier == AppTier.PRO) {
                                stringResource(R.string.pro_status_active)
                            } else {
                                stringResource(R.string.pro_status_free)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = billingState.isProPreviewEnabled,
                        onCheckedChange = onToggleProPreview,
                        modifier = Modifier.testTag("switch_pro_preview"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                OutlinedButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_restore_purchases"),
                ) {
                    Text(text = stringResource(R.string.btn_restore_purchases))
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_close_paywall"),
                ) {
                    Text(text = stringResource(R.string.btn_close))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PlanOptionCard(
    title: String,
    price: String,
    badge: String?,
    highlighted: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (badge != null) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (highlighted) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondary
                        },
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (highlighted) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
            }
            Button(
                onClick = onClick,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(tag),
            ) {
                Text(text = price)
            }
        }
    }
}
