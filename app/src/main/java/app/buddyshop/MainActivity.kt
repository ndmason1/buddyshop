package app.buddyshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.buddyshop.ui.ShoppingListScreen
import app.buddyshop.ui.theme.BuddyShopTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BuddyShopTheme {
                ShoppingListScreen()
            }
        }
    }
}
