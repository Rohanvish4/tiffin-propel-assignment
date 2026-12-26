package com.tiffin.app

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import com.tiffin.app.analytics.Analytics
import com.tiffin.app.data.StoredMembershipRepository
import com.tiffin.app.domain.*
import com.tiffin.app.presentation.paywall.Access
import com.tiffin.app.presentation.paywall.MembershipViewModel
import java.io.IOException
import java.time.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class MembershipTest {
    @get:Rule val folder = TemporaryFolder()
    private val now = Instant.parse("2026-12-31T20:00:00Z")

    @Test
    fun onlyTheThirdUnpaidVisitPrompts() {
        val visits = (1..5).map { PaywallPolicy.shouldPrompt(Membership(it, null)) }
        assertEquals(listOf(false, false, true, false, false), visits)
        assertFalse(PaywallPolicy.shouldPrompt(Membership(3, now)))
    }

    @Test
    fun renewalUsesElapsedTimeAcrossDaylightSavingAndYearEnd() {
        val zone = ZoneId.of("America/New_York")
        val before = ZonedDateTime.of(2026, 3, 7, 23, 30, 0, 0, zone)
        val next = PaywallPolicy.renewalAt(before.toInstant()).atZone(zone)
        assertEquals(LocalDate.of(2026, 3, 9), next.toLocalDate())
        assertEquals(24L, Duration.between(before, next).toHours())
        assertEquals(Instant.parse("2027-01-01T20:00:00Z"), PaywallPolicy.renewalAt(now))
    }

    @Test
    fun realDataStoreReplaysAVisitAndKeepsFirstPurchase() = runTest {
        val store =
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                folder.root.resolve("test.preferences_pb")
            }
        val repository = StoredMembershipRepository(store)
        assertEquals(1, repository.beginVisit("a").launchCount)
        assertEquals(1, repository.beginVisit("a").launchCount)
        assertEquals(2, repository.beginVisit("b").launchCount)
        repository.startTrial(now)
        repository.startTrial(now.plusSeconds(10))
        val restored = StoredMembershipRepository(store).beginVisit("c")
        assertEquals(Membership(3, now), restored)
        assertFalse(PaywallPolicy.shouldPrompt(restored))
    }

    @Test
    fun dismissedOfferStaysDismissedAndRepeatedTapsDoNotDuplicatePurchase() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            var attempts = 0
            val repo =
                object : MembershipRepository {
                    override suspend fun beginVisit(visitId: String) = Membership(3, null)

                    override suspend fun startTrial(now: Instant): Membership {
                        if (++attempts == 1) throw IOException()
                        return Membership(3, now)
                    }
                }
            val events = mutableListOf<String>()
            val analytics =
                object : Analytics {
                    override fun kitchenListViewed() = Unit

                    override fun kitchenDetailViewed(kitchenId: String) = Unit

                    override fun paywallViewed(source: String) {
                        events.add(source)
                    }

                    override fun trialStarted(source: String) {
                        events.add("paid")
                    }
                }
            val saved = SavedStateHandle()
            fun model() =
                MembershipViewModel(repo, analytics, saved, Clock.fixed(now, ZoneOffset.UTC))
            val first = model()
            runCurrent()
            first.dismiss()
            val restored = model()
            runCurrent()
            assertEquals(Access.Free, restored.access.value)
            restored.subscribe()
            restored.purchase()
            restored.purchase()
            runCurrent()
            assertEquals(Access.Offer("subscribe", failed = true), restored.access.value)
            restored.purchase()
            runCurrent()
            restored.subscribe()
            assertEquals(Access.Member, restored.access.value)
            assertEquals(2, attempts)
            assertEquals(listOf("third_launch", "subscribe", "paid"), events)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
