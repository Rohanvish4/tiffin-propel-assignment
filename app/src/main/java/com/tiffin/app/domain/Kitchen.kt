package com.tiffin.app.domain

import java.time.DayOfWeek

data class Kitchen(
    val id: String,
    val name: String,
    val cuisine: String,
    val price: Int,
    val vegetarian: Boolean,
    val rating: Double,
    val menu: List<String>,
    val sides: String,
    val description: String,
) {
    init {
        require(id.isNotBlank() && name.isNotBlank() && cuisine.isNotBlank())
        require(price > 0 && rating in 0.0..5.0)
        require(menu.size == 7 && menu.none(String::isBlank))
    }

    fun mealOn(day: DayOfWeek): String = menu[day.value - 1]
}

fun interface KitchenRepository {
    suspend fun kitchens(): List<Kitchen>
}
