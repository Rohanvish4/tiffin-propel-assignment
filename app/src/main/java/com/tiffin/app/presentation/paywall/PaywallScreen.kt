package com.tiffin.app.presentation.paywall

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tiffin.app.R
import com.tiffin.app.domain.PaywallPolicy
import com.tiffin.app.presentation.components.*
import com.tiffin.app.presentation.theme.*
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFormat = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)

@Composable
fun PaywallScreen(offer: Access.Offer, now: ZonedDateTime, onClose: () -> Unit, onBuy: () -> Unit) {
    val renewal = PaywallPolicy.renewalAt(now.toInstant()).atZone(now.zone)
    Dialog(
        onDismissRequest = onClose,
        properties =
            DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier.safeDrawingPadding().padding(horizontal = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.membership_label),
                        color = Forest,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.3.sp,
                        modifier = Modifier.weight(1f),
                    )
                    RoundAction(onClose, close = true)
                }
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    MealSpread()
                    Spacer(Modifier.height(24.dp))
                    Text(
                        stringResource(R.string.offer_title),
                        color = Forest,
                        style = MaterialTheme.typography.headlineLarge,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        stringResource(R.string.offer_body),
                        textAlign = TextAlign.Center,
                        color = Muted,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                    Spacer(Modifier.height(30.dp))
                    HorizontalDivider()
                    BillingRow(
                        stringResource(R.string.today),
                        stringResource(R.string.trial_charge),
                        Forest,
                    )
                    HorizontalDivider()
                    BillingRow(
                        stringResource(R.string.renewal_date, dateFormat.format(renewal)),
                        stringResource(R.string.renewal_charge),
                        Clay,
                    )
                    HorizontalDivider()
                }
                if (offer.failed) {
                    Text(
                        stringResource(R.string.purchase_error),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                Spacer(Modifier.height(12.dp))
                PrimaryButton(
                    if (offer.saving) stringResource(R.string.saving)
                    else stringResource(R.string.trial_cta),
                    onBuy,
                    !offer.saving,
                )
                Text(
                    stringResource(R.string.demo),
                    color = Muted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun MealSpread() {
    Box(Modifier.widthIn(max = 320.dp).fillMaxWidth().aspectRatio(2f)) {
        fun Modifier.plate(fraction: Float) =
            fillMaxHeight(fraction)
                .aspectRatio(1f)
                .clip(CircleShape)
                .border(5.dp, Paper, CircleShape)
        MealPhoto("kitchen_02", Modifier.align(Alignment.CenterStart).plate(.8f))
        MealPhoto("kitchen_04", Modifier.align(Alignment.CenterEnd).plate(.8f))
        MealPhoto("kitchen_01", Modifier.align(Alignment.Center).plate(1f))
    }
}

@Composable
private fun BillingRow(title: String, copy: String, color: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
        Box(Modifier.padding(top = 6.dp).size(10.dp).background(color, CircleShape))
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, color = color, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(3.dp))
            Text(copy, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
