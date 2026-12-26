package com.tiffin.app.analytics

import android.util.Log

interface Analytics {
    fun kitchenListViewed()

    fun kitchenDetailViewed(kitchenId: String)

    fun paywallViewed(source: String)

    fun trialStarted(source: String)
}

class LogcatAnalytics : Analytics {
    private fun log(event: String) {
        Log.i("TiffinAnalytics", event)
    }

    override fun kitchenListViewed() = log("kitchen_list_viewed")

    override fun kitchenDetailViewed(kitchenId: String) =
        log("kitchen_detail_viewed kitchen=$kitchenId")

    override fun paywallViewed(source: String) = log("paywall_viewed source=$source")

    override fun trialStarted(source: String) = log("trial_started source=$source")
}
