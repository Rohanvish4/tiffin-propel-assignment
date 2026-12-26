package com.tiffin.app.presentation

import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.tiffin.app.R
import com.tiffin.app.analytics.Analytics
import com.tiffin.app.presentation.components.StatusPanel
import com.tiffin.app.presentation.kitchenlist.Catalogue
import com.tiffin.app.presentation.kitchenlist.KitchenListViewModel
import com.tiffin.app.presentation.paywall.Access
import com.tiffin.app.presentation.paywall.MembershipViewModel
import com.tiffin.app.presentation.paywall.PaywallScreen
import java.time.Clock
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.delay

@Composable
fun TiffinApp(
    catalogue: KitchenListViewModel,
    membership: MembershipViewModel,
    analytics: Analytics,
    clock: Clock,
) {
    val list by catalogue.state.collectAsStateWithLifecycle()
    val access by membership.access.collectAsStateWithLifecycle()
    val now by currentTime(clock)
    Surface {
        val state = list
        when {
            access == Access.Unavailable ->
                StatusPanel(stringResource(R.string.membership_error), membership::load)
            access == Access.Loading || state == Catalogue.Loading -> StatusPanel()
            state == Catalogue.Failed ->
                StatusPanel(stringResource(R.string.catalogue_error), catalogue::reload)
            state == Catalogue.Empty ->
                StatusPanel(stringResource(R.string.no_kitchens), catalogue::reload)
            state is Catalogue.Ready -> {
                var seen by rememberSaveable { mutableStateOf(false) }
                LaunchedEffect(access) {
                    if (!seen && access !is Access.Offer) {
                        analytics.kitchenListViewed()
                        seen = true
                    }
                }
                KitchenNavigation(
                    state.kitchens,
                    now.toLocalDate(),
                    access == Access.Member,
                    analytics,
                    membership::subscribe,
                )
            }
        }
        (access as? Access.Offer)?.let {
            PaywallScreen(it, now, membership::dismiss, membership::purchase)
        }
    }
}

// Re-evaluate both the local weekday and the named billing date if the app stays open overnight.
@Composable
private fun currentTime(clock: Clock): State<ZonedDateTime> {
    val owner = LocalLifecycleOwner.current
    return produceState(ZonedDateTime.now(clock), owner, clock) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                value = clock.instant().atZone(ZoneId.systemDefault())
                delay(60_000L - Math.floorMod(clock.millis(), 60_000L))
            }
        }
    }
}
