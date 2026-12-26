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
import com.tiffin.app.presentation.kitchenlist.KitchenListScreen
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
                    (state as? Catalogue.Ready)?.let {
                        KitchenListScreen(it.kitchens, LocalDate.now(), false) {}
                    }
                }
            }
        }
    }
}
