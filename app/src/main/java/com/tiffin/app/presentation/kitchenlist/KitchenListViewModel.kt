package com.tiffin.app.presentation.kitchenlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiffin.app.domain.Kitchen
import com.tiffin.app.domain.KitchenRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface Catalogue {
    data object Loading : Catalogue

    data object Empty : Catalogue

    data object Failed : Catalogue

    data class Ready(val kitchens: List<Kitchen>) : Catalogue
}

class KitchenListViewModel(private val repository: KitchenRepository) : ViewModel() {
    private val _state = MutableStateFlow<Catalogue>(Catalogue.Loading)
    val state = _state.asStateFlow()

    init {
        reload()
    }

    fun reload() {
        _state.value = Catalogue.Loading
        viewModelScope.launch {
            _state.value =
                try {
                    val kitchens = repository.kitchens()
                    if (kitchens.isEmpty()) Catalogue.Empty else Catalogue.Ready(kitchens)
                } catch (_: IOException) {
                    Catalogue.Failed
                } catch (_: IllegalArgumentException) {
                    Catalogue.Failed
                }
        }
    }
}
