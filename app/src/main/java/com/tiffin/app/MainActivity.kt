package com.tiffin.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tiffin.app.presentation.kitchenlist.Catalogue
import com.tiffin.app.presentation.KitchenNavigation
import com.tiffin.app.presentation.components.StatusPanel
import com.tiffin.app.presentation.kitchenlist.KitchenListViewModel
import com.tiffin.app.presentation.theme.TiffinTheme
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(0, 0))
        val container = (application as TiffinApplication).container
        setContent {
            TiffinTheme {
                Surface {
                    val model = viewModel { KitchenListViewModel(container.kitchens) }
                    val state by model.state.collectAsStateWithLifecycle()
                    when (val catalogue = state) {
                        Catalogue.Loading -> StatusPanel()
                        Catalogue.Failed -> StatusPanel("We couldn’t load the kitchens.", model::reload)
                        Catalogue.Empty -> StatusPanel("No kitchens nearby today.", model::reload)
                        is Catalogue.Ready -> KitchenNavigation(catalogue.kitchens, LocalDate.now(), false, container.analytics) {}
                    }
                }
            }
        }
    }
}
