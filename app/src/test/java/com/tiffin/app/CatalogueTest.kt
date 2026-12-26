package com.tiffin.app

import com.tiffin.app.data.decodeKitchens
import com.tiffin.app.domain.KitchenRepository
import com.tiffin.app.presentation.kitchenlist.Catalogue
import com.tiffin.app.presentation.kitchenlist.KitchenListViewModel
import java.io.File
import java.io.IOException
import java.time.DayOfWeek
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogueTest {
    private val assets = File("src/main/assets")
    private val json = assets.resolve("kitchens.json").readText()

    @Test
    fun everyKitchenHasACompleteWeekAndPhoto() {
        val kitchens = decodeKitchens(json)
        assertEquals(12, kitchens.size)
        kitchens.forEach { kitchen ->
            assertTrue(assets.resolve("photos/${kitchen.id}.webp").length() > 0)
            assertEquals(7, DayOfWeek.entries.map(kitchen::mealOn).distinct().size)
        }
        assertEquals("Rajma chawal", kitchens.first().mealOn(DayOfWeek.MONDAY))
        assertEquals("Kadhi pakora", kitchens.first().mealOn(DayOfWeek.SUNDAY))
    }

    @Test
    fun invalidAssetsFailInsteadOfShowingAnEmptyCatalogue() {
        assertTrue(decodeKitchens("[]").isEmpty())
        listOf("{", json.replace("kitchen_02", "kitchen_01"), json.replace("Rajma chawal", ""))
            .forEach { invalid ->
                assertThrows(IllegalArgumentException::class.java) { decodeKitchens(invalid) }
            }
    }

    @Test
    fun retryCanRecoverFromFailureAndEmptyResults() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            var call = 0
            val vm =
                KitchenListViewModel(
                    KitchenRepository {
                        when (call++) {
                            0 -> throw IOException()
                            1 -> emptyList()
                            else -> decodeKitchens(json)
                        }
                    }
                )
            assertEquals(Catalogue.Loading, vm.state.value)
            runCurrent()
            assertEquals(Catalogue.Failed, vm.state.value)
            vm.reload()
            runCurrent()
            assertEquals(Catalogue.Empty, vm.state.value)
            vm.reload()
            runCurrent()
            assertTrue(vm.state.value is Catalogue.Ready)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
