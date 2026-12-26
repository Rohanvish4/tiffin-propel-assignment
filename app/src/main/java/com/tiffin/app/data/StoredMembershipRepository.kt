package com.tiffin.app.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.tiffin.app.domain.Membership
import com.tiffin.app.domain.MembershipRepository
import java.time.Instant

class StoredMembershipRepository(private val store: DataStore<Preferences>) : MembershipRepository {
    override suspend fun beginVisit(visitId: String): Membership =
        store
            .edit { prefs ->
                if (prefs[visit] != visitId) {
                    prefs[visit] = visitId
                    prefs[launches] = (prefs[launches] ?: 0) + 1
                }
            }
            .membership()

    override suspend fun startTrial(now: Instant): Membership =
        store
            .edit { prefs -> if (prefs[purchase] == null) prefs[purchase] = now.toEpochMilli() }
            .membership()

    private fun Preferences.membership() =
        Membership(
            launchCount = this[launches] ?: 0,
            purchasedAt = this[purchase]?.let(Instant::ofEpochMilli),
        )

    private companion object {
        val visit = stringPreferencesKey("visit")
        val launches = intPreferencesKey("launches")
        val purchase = longPreferencesKey("purchase_epoch_ms")
    }
}
