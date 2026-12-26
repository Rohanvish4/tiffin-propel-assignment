package com.tiffin.app.presentation.paywall

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiffin.app.analytics.Analytics
import com.tiffin.app.domain.MembershipRepository
import com.tiffin.app.domain.PaywallPolicy
import java.io.IOException
import java.time.Clock
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface Access {
    data object Loading : Access

    data object Unavailable : Access

    data object Member : Access

    data object Free : Access

    data class Offer(val source: String, val saving: Boolean = false, val failed: Boolean = false) :
        Access
}

class MembershipViewModel(
    private val repository: MembershipRepository,
    private val analytics: Analytics,
    private val saved: SavedStateHandle,
    private val clock: Clock,
) : ViewModel() {
    private val _access = MutableStateFlow<Access>(Access.Loading)
    val access = _access.asStateFlow()
    private val visitId =
        saved.get<String>("visit") ?: UUID.randomUUID().toString().also { saved["visit"] = it }

    init {
        load()
    }

    fun load() {
        _access.value = Access.Loading
        viewModelScope.launch {
            try {
                val membership = repository.beginVisit(visitId)
                val restored = saved.get<String>("offer")
                when {
                    membership.isMember -> _access.value = Access.Member
                    restored != null -> _access.value = Access.Offer(restored)
                    saved.get<Boolean>("dismissed") != true &&
                        PaywallPolicy.shouldPrompt(membership) -> showOffer("third_launch")
                    else -> _access.value = Access.Free
                }
            } catch (_: IOException) {
                _access.value = Access.Unavailable
            }
        }
    }

    fun subscribe() {
        if (_access.value == Access.Free) showOffer("subscribe")
    }

    private fun showOffer(source: String) {
        saved["offer"] = source
        _access.value = Access.Offer(source)
        analytics.paywallViewed(source)
    }

    fun dismiss() {
        val offer = _access.value as? Access.Offer ?: return
        if (offer.saving) return
        saved["dismissed"] = true
        saved.remove<String>("offer")
        _access.value = Access.Free
    }

    fun purchase() {
        val offer = _access.value as? Access.Offer ?: return
        if (offer.saving) return
        _access.value = offer.copy(saving = true, failed = false)
        viewModelScope.launch {
            try {
                repository.startTrial(clock.instant())
                saved.remove<String>("offer")
                _access.value = Access.Member
                analytics.trialStarted(offer.source)
            } catch (_: IOException) {
                _access.value = offer.copy(failed = true)
            }
        }
    }
}
