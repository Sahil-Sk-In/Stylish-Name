package com.sahil.namemaker.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStreamReader

data class CatalogSection(
    val id: String,
    val title: String,
    val items: List<String>
)

object OfflineRepository {
    private val gson = Gson()

    @Volatile
    private var cachedCatalog: List<CatalogSection>? = null
    @Volatile
    private var cachedAlphabet: Map<String, List<String>>? = null

    fun invalidateCache() {
        cachedCatalog = null
        cachedAlphabet = null
    }

    suspend fun getCatalog(context: Context): List<CatalogSection> = withContext(Dispatchers.IO) {
        cachedCatalog?.let { return@withContext it }
        val result = mutableListOf<CatalogSection>()
        try {
            context.applicationContext.assets.open("catalog.json").use { stream ->
                val root = gson.fromJson(InputStreamReader(stream), JsonObject::class.java)
                val arr = root.getAsJsonArray("sections")
                for (el in arr) {
                    val obj = el.asJsonObject
                    val id = obj.get("id")?.asString ?: ""
                    val title = obj.get("title")?.asString ?: id
                    val items = mutableListOf<String>()
                    val raw = obj.getAsJsonArray("items")
                    if (raw != null) {
                        for (itemEl in raw) {
                            val s = itemEl.asString
                            if (s.isNotEmpty()) items.add(s)
                        }
                    }
                    result.add(CatalogSection(id, title, items))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        cachedCatalog = result
        result
    }

    suspend fun getAlphabet(context: Context): Map<String, List<String>> = withContext(Dispatchers.IO) {
        cachedAlphabet?.let { return@withContext it }
        val map = linkedMapOf<String, List<String>>()
        try {
            context.applicationContext.assets.open("alphabet.json").use { stream ->
                val root = gson.fromJson(InputStreamReader(stream), JsonObject::class.java)
                for (key in root.keySet()) {
                    val arr = root.getAsJsonArray(key) ?: continue
                    val list = mutableListOf<String>()
                    for (el in arr) {
                        val s = el.asString
                        if (s.isNotEmpty()) list.add(s)
                    }
                    map[key] = list
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        cachedAlphabet = map
        map
    }
}
