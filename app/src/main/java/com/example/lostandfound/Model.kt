package com.example.lostandfound

import androidx.compose.runtime.mutableStateListOf

const val EXTRA_ID = "id"

data class Item(
    val title: String,
    val id: String,
    val phone: String,
    val location: String,
    val returned: Boolean = false,
)

// shortcut: in-memory only, data is lost when the app closes; replace with a real database in A3/A4.
object Model {
    // A Compose state list: every screen that reads it redraws when it changes.
    val items = mutableStateListOf<Item>()

    fun find(id: String) = items.find { it.id == id }

    // Ignores a duplicate id (e.g. Save tapped twice), because ids are the list's keys.
    fun add(item: Item) {
        if (find(item.id) == null) items.add(item)
    }

    // Find by the old id, because the new item may have a different id. Ignores a new id another item has.
    fun update(oldId: String, item: Item) {
        if (item.id != oldId && find(item.id) != null) return
        val index = items.indexOfFirst { it.id == oldId }
        if (index >= 0) items[index] = item
    }

    fun delete(id: String) {
        items.removeAll { it.id == id }
    }

    // The ids of all the other items (not the one being edited).
    fun otherIds(ownId: String?) = items.filter { it.id != ownId }.map { it.id }
}
