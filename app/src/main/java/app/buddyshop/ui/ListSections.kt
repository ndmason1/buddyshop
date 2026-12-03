package app.buddyshop.ui

import app.buddyshop.data.Category
import app.buddyshop.data.Item

/** One group of the shopping list. [category] is null for "Uncategorized". */
data class ListSection(
    val category: Category?,
    val items: List<Item>,
)

private val byName = compareBy<String, String>(String.CASE_INSENSITIVE_ORDER) { it }.thenBy { it }

/**
 * Groups items by category. Categories are sorted A–Z, with "Uncategorized" last.
 * Items in each section are sorted A–Z, ignoring case. Categories with no items still
 * get an (empty) section so they show up in the list.
 */
fun buildSections(items: List<Item>, categories: List<Category>): List<ListSection> {
    val sortedItems = items.sortedWith(compareBy(byName) { it.name })
    val itemsByCategory = sortedItems.groupBy { it.categoryId }
    val knownIds = categories.map { it.id }.toSet()

    val sections = categories
        .sortedWith(compareBy(byName) { it.name })
        .map { ListSection(it, itemsByCategory[it.id].orEmpty()) }

    // Items with no category, or one that no longer exists, go under "Uncategorized".
    val uncategorized = sortedItems.filter { it.categoryId == null || it.categoryId !in knownIds }

    return if (uncategorized.isEmpty()) sections else sections + ListSection(null, uncategorized)
}
