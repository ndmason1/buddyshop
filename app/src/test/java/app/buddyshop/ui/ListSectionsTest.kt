package app.buddyshop.ui

import app.buddyshop.data.Category
import app.buddyshop.data.Item
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ListSectionsTest {
    private val produce = Category(id = 1, name = "Produce")
    private val dairy = Category(id = 2, name = "dairy")

    private fun names(section: ListSection) = section.items.map { it.name }

    @Test
    fun `sorts categories and items alphabetically ignoring case`() {
        val items = listOf(
            Item(id = 1, name = "bananas", categoryId = 1),
            Item(id = 2, name = "Apples", categoryId = 1),
            Item(id = 3, name = "milk", categoryId = 2),
            Item(id = 4, name = "Butter", categoryId = 2),
        )

        val sections = buildSections(items, listOf(produce, dairy))

        assertEquals(listOf("dairy", "Produce"), sections.map { it.category?.name })
        assertEquals(listOf("Butter", "milk"), names(sections[0]))
        assertEquals(listOf("Apples", "bananas"), names(sections[1]))
    }

    @Test
    fun `uncategorized items come last`() {
        val items = listOf(
            Item(id = 1, name = "Zucchini", categoryId = 1),
            Item(id = 2, name = "Paper towels"),
            Item(id = 3, name = "Batteries"),
        )

        val sections = buildSections(items, listOf(produce))

        assertEquals(2, sections.size)
        assertNull(sections.last().category)
        assertEquals(listOf("Batteries", "Paper towels"), names(sections.last()))
    }

    @Test
    fun `items with an unknown category are treated as uncategorized`() {
        val sections = buildSections(listOf(Item(id = 1, name = "Eggs", categoryId = 99)), emptyList())

        assertEquals(1, sections.size)
        assertNull(sections[0].category)
    }

    @Test
    fun `empty categories still get a section`() {
        val sections = buildSections(emptyList(), listOf(produce))

        assertEquals(1, sections.size)
        assertTrue(sections[0].items.isEmpty())
    }

    @Test
    fun `no uncategorized section when every item has a category`() {
        val sections = buildSections(listOf(Item(id = 1, name = "Kale", categoryId = 1)), listOf(produce))

        assertEquals(listOf(produce), sections.map { it.category })
    }

    @Test
    fun `checked items keep their alphabetical place`() {
        val items = listOf(
            Item(id = 1, name = "Carrots", checked = true),
            Item(id = 2, name = "Apples"),
            Item(id = 3, name = "Bread", checked = true),
        )

        val sections = buildSections(items, emptyList())

        assertEquals(listOf("Apples", "Bread", "Carrots"), names(sections[0]))
    }
}
