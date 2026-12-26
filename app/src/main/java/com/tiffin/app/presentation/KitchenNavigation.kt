package com.tiffin.app.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tiffin.app.R
import com.tiffin.app.analytics.Analytics
import com.tiffin.app.domain.Kitchen
import com.tiffin.app.presentation.components.StatusPanel
import com.tiffin.app.presentation.kitchendetail.KitchenDetailScreen
import com.tiffin.app.presentation.kitchenlist.KitchenListScreen
import java.time.LocalDate

@Composable
fun KitchenNavigation(
    kitchens: List<Kitchen>,
    today: LocalDate,
    member: Boolean,
    analytics: Analytics,
    onSubscribe: () -> Unit,
) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "kitchens") {
        composable("kitchens") {
            KitchenListScreen(kitchens, today, member) { id ->
                nav.navigate("kitchen/$id") { launchSingleTop = true }
                analytics.kitchenDetailViewed(id)
            }
        }
        composable("kitchen/{id}") { entry ->
            val kitchen = kitchens.find { it.id == entry.arguments?.getString("id") }
            if (kitchen == null) {
                StatusPanel(stringResource(R.string.unavailable))
            } else {
                KitchenDetailScreen(kitchen, today, member, { nav.popBackStack() }, onSubscribe)
            }
        }
    }
}
