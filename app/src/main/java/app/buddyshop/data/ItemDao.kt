package app.buddyshop.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Query("SELECT * FROM items ORDER BY name")
    fun observeAll(): Flow<List<Item>>

    @Query("SELECT * FROM items WHERE name = :name LIMIT 1")
    suspend fun findByName(name: String): Item?

    /** Returns the new row id, or -1 if an item with that name already exists. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(item: Item): Long

    /**
     * Adds an item as needed (unchecked). If an item with the same name (ignoring case)
     * already exists, it's marked as needed again instead. It keeps its current category
     * unless a [categoryId] is given.
     */
    @Transaction
    suspend fun addOrRestore(name: String, categoryId: Long?) {
        val existing = findByName(name)
        if (existing == null) {
            insert(Item(name = name, categoryId = categoryId))
        } else {
            if (categoryId != null) setCategory(existing.id, categoryId)
            setChecked(existing.id, checked = false)
        }
    }

    @Query("UPDATE items SET checked = :checked WHERE id = :id")
    suspend fun setChecked(id: Long, checked: Boolean)

    @Query("UPDATE items SET category_id = :categoryId WHERE id = :id")
    suspend fun setCategory(id: Long, categoryId: Long?)

    /** Returns false if another item already has that name. */
    suspend fun rename(id: Long, name: String): Boolean =
        renameOrIgnore(id, name) > 0

    @Query("UPDATE OR IGNORE items SET name = :name WHERE id = :id")
    suspend fun renameOrIgnore(id: Long, name: String): Int

    @Query("DELETE FROM items WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM items WHERE checked = 1")
    suspend fun deleteChecked()
}
