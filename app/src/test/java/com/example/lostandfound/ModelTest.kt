package com.example.lostandfound

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    fun delete() {
        Model.delete("1")
        assertTrue(Model.items.isEmpty())
    }

    @Test
    fun idTakenOnlyByAnotherItem() {
        assertTrue(Model.isIdTaken("1", ownId = null)) // new item with an existing id
        assertFalse(Model.isIdTaken("1", ownId = "1")) // editing the item, id unchanged
        assertFalse(Model.isIdTaken("9", ownId = "1"))
    }
}
