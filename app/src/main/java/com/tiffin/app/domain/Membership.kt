package com.tiffin.app.domain

import java.time.Duration
import java.time.Instant

data class Membership(val launchCount: Int, val purchasedAt: Instant?) {
    val isMember
        get() = purchasedAt != null
}

interface MembershipRepository {
    /** Replaying the same restored task must not count as another launch. */
    suspend fun beginVisit(visitId: String): Membership

    suspend fun startTrial(now: Instant): Membership
}

object PaywallPolicy {
    fun shouldPrompt(membership: Membership): Boolean =
        !membership.isMember && membership.launchCount == 3

    fun renewalAt(purchase: Instant): Instant = purchase.plus(Duration.ofHours(24))
}
