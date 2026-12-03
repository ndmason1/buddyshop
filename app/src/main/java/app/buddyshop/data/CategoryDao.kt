package app.buddyshop.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY name")
    fun observeAll(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE name = :name LIMIT 1")
    suspend fun findByName(name: String): Category?

    /** Returns the new row id, or -1 if a category with that name already exists. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(category: Category): Long

    /** Returns the id of the category with this name (ignoring case), creating it if needed. */
    @Transaction
    suspend fun getOrCreate(name: String): Long =
        findByName(name)?.id ?: insert(Category(name = name))

    /** Returns false if another category already has that name. */
    suspend fun rename(id: Long, name: String): Boolean =
        renameOrIgnore(id, name) > 0

    @Query("UPDATE OR IGNORE categories SET name = :name WHERE id = :id")
    suspend fun renameOrIgnore(id: Long, name: String): Int

    /** Items in the deleted category become uncategorized. */
    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun delete(id: Long)
}
