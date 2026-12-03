package app.buddyshop.data

import kotlinx.coroutines.flow.Flow

/**
 * The single entry point to stored data. Names are trimmed here, and blank names are ignored.
 * Methods that can hit a duplicate name return false when nothing changed.
 */
class ShoppingRepository(private val db: BuddyShopDatabase) {
    private val items = db.itemDao()
    private val categories = db.categoryDao()

    val allItems: Flow<List<Item>> = items.observeAll()
    val allCategories: Flow<List<Category>> = categories.observeAll()

    suspend fun addItem(name: String, categoryId: Long?) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) items.addOrRestore(trimmed, categoryId)
    }

    suspend fun setChecked(itemId: Long, checked: Boolean) = items.setChecked(itemId, checked)

    suspend fun setItemCategory(itemId: Long, categoryId: Long?) = items.setCategory(itemId, categoryId)

    suspend fun renameItem(itemId: Long, name: String): Boolean {
        val trimmed = name.trim()
        return trimmed.isNotEmpty() && items.rename(itemId, trimmed)
    }

    suspend fun deleteItem(itemId: Long) = items.delete(itemId)

    suspend fun deleteCheckedItems() = items.deleteChecked()

    /**
     * Returns the id of the category with this name, creating it if needed,
     * or null if the name is blank.
     */
    suspend fun addCategory(name: String): Long? {
        val trimmed = name.trim()
        return if (trimmed.isEmpty()) null else categories.getOrCreate(trimmed)
    }

    suspend fun renameCategory(categoryId: Long, name: String): Boolean {
        val trimmed = name.trim()
        return trimmed.isNotEmpty() && categories.rename(categoryId, trimmed)
    }

    suspend fun deleteCategory(categoryId: Long) = categories.delete(categoryId)
}
