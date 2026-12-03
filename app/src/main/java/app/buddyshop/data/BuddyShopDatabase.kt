package app.buddyshop.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Item::class, Category::class], version = 1)
abstract class BuddyShopDatabase : RoomDatabase() {
    abstract fun itemDao(): ItemDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        fun create(context: Context): BuddyShopDatabase =
            Room.databaseBuilder(context, BuddyShopDatabase::class.java, "buddyshop.db").build()
    }
}
