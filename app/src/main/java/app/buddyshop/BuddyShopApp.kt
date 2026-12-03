package app.buddyshop

import android.app.Application
import app.buddyshop.data.BuddyShopDatabase
import app.buddyshop.data.ShoppingRepository

/** Holds the app-wide database and repository. The database is opened the first time it's used. */
class BuddyShopApp : Application() {
    val repository: ShoppingRepository by lazy {
        ShoppingRepository(BuddyShopDatabase.create(this))
    }
}
