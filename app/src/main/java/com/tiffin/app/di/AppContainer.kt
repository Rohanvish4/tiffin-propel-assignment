package com.tiffin.app.di

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.tiffin.app.analytics.Analytics
import com.tiffin.app.analytics.LogcatAnalytics
import com.tiffin.app.data.AssetKitchenRepository
import com.tiffin.app.data.StoredMembershipRepository
import com.tiffin.app.domain.KitchenRepository
import com.tiffin.app.domain.MembershipRepository
import java.time.Clock

private val Context.membershipStore by preferencesDataStore("membership")

class AppContainer(context: Context) {
    val kitchens: KitchenRepository = AssetKitchenRepository(context.assets)
    val membership: MembershipRepository = StoredMembershipRepository(context.membershipStore)
    val analytics: Analytics = LogcatAnalytics()
    val clock: Clock = Clock.systemDefaultZone()
}
