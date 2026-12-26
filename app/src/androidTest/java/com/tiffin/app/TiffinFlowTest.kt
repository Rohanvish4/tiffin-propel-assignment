package com.tiffin.app

import android.os.ParcelFileDescriptor
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.lifecycle.SavedStateHandle
import androidx.test.platform.app.InstrumentationRegistry
import com.tiffin.app.analytics.LogcatAnalytics
import com.tiffin.app.data.AssetKitchenRepository
import com.tiffin.app.domain.Membership
import com.tiffin.app.domain.MembershipRepository
import com.tiffin.app.presentation.TiffinApp
import com.tiffin.app.presentation.kitchenlist.KitchenListViewModel
import com.tiffin.app.presentation.paywall.MembershipViewModel
import com.tiffin.app.presentation.theme.TiffinTheme
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import org.junit.After
import org.junit.Rule
import org.junit.Test

class TiffinFlowTest {
    @get:Rule val ui = createEmptyComposeRule()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private lateinit var host: ComponentActivity
    private val clock = Clock.fixed(Instant.parse("2026-12-26T06:00:00Z"), ZoneId.systemDefault())

    // Exercise the real asset and screens without modifying the installed user's membership.
    private fun render(visit: Int) {
        val analytics = LogcatAnalytics()
        val repo =
            object : MembershipRepository {
                override suspend fun beginVisit(visitId: String) = Membership(visit, null)

                override suspend fun startTrial(now: Instant) = Membership(visit, now)
            }
        val catalogue =
            KitchenListViewModel(AssetKitchenRepository(instrumentation.targetContext.assets))
        val membership = MembershipViewModel(repo, analytics, SavedStateHandle(), clock)
        // Explicit shell launch also works on MIUI devices restricting background starts.
        val type = ComponentActivity::class.java.name
        val monitor = instrumentation.addMonitor(type, null, false)
        try {
            shell("am start -W -n ${instrumentation.targetContext.packageName}/$type")
            host =
                checkNotNull(instrumentation.waitForMonitorWithTimeout(monitor, 5_000)) {
                    "Compose test host did not start"
                }
                    as ComponentActivity
        } finally {
            instrumentation.removeMonitor(monitor)
        }
        ui.runOnUiThread {
            host.setContent { TiffinTheme { TiffinApp(catalogue, membership, analytics, clock) } }
        }
    }

    @After
    fun closeHost() {
        if (::host.isInitialized) ui.runOnUiThread { host.finishAndRemoveTask() }
    }

    private fun shell(command: String) {
        val output = instrumentation.uiAutomation.executeShellCommand(command)
        ParcelFileDescriptor.AutoCloseInputStream(output).bufferedReader().use { it.readText() }
    }

    @Test
    fun browseSubscribeAndUnlockMenu() {
        render(1)
        expect("Kitchens near you")
        tap("Meera’s Rasoi", 475, 870)
        expect("Weekly menu")
        tap("Subscribe for ₹1", 547, 2310)
        expect("₹1 is charged now for your 24-hour trial.")
        expect("Start trial for ₹1")
        tap("Start trial for ₹1", 532, 2212)
        expect("Membership active")
        ui.onNodeWithText("Subscribe for ₹1").assertDoesNotExist()
        ui.onNodeWithText("Start trial for ₹1").assertDoesNotExist()
    }

    @Test
    fun automaticOfferCanBeDismissedWithoutPurchasing() {
        render(3)
        expect("Start trial for ₹1")
        ui.onNodeWithContentDescription("Close").performClick()
        expect("Kitchens near you")
        ui.onNodeWithText("Start trial for ₹1").assertDoesNotExist()
        ui.onNodeWithText("Member").assertDoesNotExist()
    }

    private fun expect(text: String) {
        ui.waitUntil(timeoutMillis = 5_000) {
            ui.onAllNodesWithText(text).fetchSemanticsNodes().any { it.layoutInfo.isPlaced }
        }
        ui.onNodeWithText(text).assertIsDisplayed()
    }

    // ARTEMIS reference viewport. Fall back only for an absent click action on the verified device.
    private fun tap(text: String, x: Int, y: Int) {
        expect(text)
        try {
            ui.onNodeWithText(text).assertHasClickAction().performClick()
        } catch (failure: AssertionError) {
            val metrics = instrumentation.targetContext.resources.displayMetrics
            if (metrics.widthPixels != 1080 || metrics.heightPixels != 2460) throw failure
            shell("input tap $x $y")
        }
    }
}
