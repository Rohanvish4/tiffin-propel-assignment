package com.tiffin.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tiffin.app.presentation.TiffinApp
import com.tiffin.app.presentation.kitchenlist.KitchenListViewModel
import com.tiffin.app.presentation.paywall.MembershipViewModel
import com.tiffin.app.presentation.theme.TiffinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(0, 0))
        val container = (application as TiffinApplication).container
        setContent {
            TiffinTheme {
                TiffinApp(
                    catalogue = viewModel { KitchenListViewModel(container.kitchens) },
                    membership =
                        viewModel {
                            MembershipViewModel(
                                container.membership,
                                container.analytics,
                                createSavedStateHandle(),
                                container.clock,
                            )
                        },
                    analytics = container.analytics,
                    clock = container.clock,
                )
            }
        }
    }
}
