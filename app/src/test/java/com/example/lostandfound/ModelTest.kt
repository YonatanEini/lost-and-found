package com.example.lostandfound

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ModelTest {
    private val wallet = Item("Wallet", "1", "050-1234567", "Library")

    @Before
    fun setUp() {
        Model.items.clear()
        Model.add(wallet)
    }

    @Test
    fun updateCanChangeTheId() {
        Model.update("1", wallet.copy(id = "2", title = "Black wallet"))
        assertNull(Model.find("1"))
        assertEquals("Black wallet", Model.find("2")?.title)
        assertEquals(1, Model.items.size)
    }

    @Test
    fun toggleReturned() {
        Model.update("1", wallet.copy(returned = true))
        assertTrue(Model.find("1")!!.returned)
    }

    @Test
    fun addIgnoresDuplicateId() {
        Model.add(wallet.copy(title = "Same id"))
        assertEquals(1, Model.items.size)
    }

    @Test
    fun updateIgnoresAnIdAnotherItemHas() {
        Model.add(Item("Keys", "2", "", ""))
        Model.update("2", Item("Keys", "1", "", ""))
        assertEquals(listOf("1", "2"), Model.items.map { it.id })
    }

    @Test
    fun delete() {
        Model.delete("1")
        assertTrue(Model.items.isEmpty())
    }

    @Test
    fun otherIdsLeavesOutTheEditedItem() {
        Model.add(Item("Keys", "2", "", ""))
        assertEquals(listOf("1", "2"), Model.otherIds(ownId = null)) // new item: every id counts
        assertEquals(listOf("2"), Model.otherIds(ownId = "1")) // editing item 1: its own id is free
    }
}
