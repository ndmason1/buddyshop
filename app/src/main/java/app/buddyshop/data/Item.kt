package app.buddyshop.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A grocery item on the list. Names are unique, ignoring case.
 *
 * [checked] means the item has already been bought; unchecked items are still needed.
 * Deleting a category moves its items to "Uncategorized" ([categoryId] becomes null).
 */
@Entity(
    tableName = "items",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["name"], unique = true),
        Index(value = ["category_id"]),
    ],
)
data class Item(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(collate = ColumnInfo.NOCASE) val name: String,
    @ColumnInfo(name = "category_id") val categoryId: Long? = null,
    val checked: Boolean = false,
)
