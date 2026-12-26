package com.tiffin.app.data

import android.content.res.AssetManager
import com.tiffin.app.domain.Kitchen
import com.tiffin.app.domain.KitchenRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class AssetKitchenRepository(private val assets: AssetManager) : KitchenRepository {
    override suspend fun kitchens(): List<Kitchen> =
        withContext(Dispatchers.IO) {
            decodeKitchens(assets.open("kitchens.json").bufferedReader().use { it.readText() })
        }
}

internal fun decodeKitchens(json: String): List<Kitchen> {
    val kitchens = Json.decodeFromString<List<KitchenRecord>>(json).map { it.toDomain() }
    require(kitchens.distinctBy { it.id }.size == kitchens.size) { "Duplicate kitchen ID" }
    return kitchens
}

@Serializable
private data class KitchenRecord(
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
    fun toDomain() = Kitchen(id, name, cuisine, price, vegetarian, rating, menu, sides, description)
}
