package app.buddyshop.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.buddyshop.BuddyShopApp
import app.buddyshop.data.Category
import app.buddyshop.data.ShoppingRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShoppingListUiState(
    val sections: List<ListSection> = emptyList(),
    val categories: List<Category> = emptyList(),
    val hasCheckedItems: Boolean = false,
    val isLoading: Boolean = true,
)

class ShoppingListViewModel(private val repository: ShoppingRepository) : ViewModel() {

    val uiState: StateFlow<ShoppingListUiState> =
        combine(repository.allItems, repository.allCategories) { items, categories ->
            ShoppingListUiState(
                sections = buildSections(items, categories),
                categories = categories,
                hasCheckedItems = items.any { it.checked },
                isLoading = false,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ShoppingListUiState())

    private val _messages = Channel<String>(Channel.BUFFERED)

    /** One-off messages for the user, shown as snackbars. */
    val messages: Flow<String> = _messages.receiveAsFlow()

    fun addItem(name: String, categoryId: Long?) = launch { repository.addItem(name, categoryId) }

    fun setChecked(itemId: Long, checked: Boolean) = launch { repository.setChecked(itemId, checked) }

    /** Saves edits to an item's name and category. */
    fun saveItem(itemId: Long, name: String, categoryId: Long?) = launch {
        if (!repository.renameItem(itemId, name) && name.isNotBlank()) {
            _messages.send("There's already an item called \"${name.trim()}\"")
        }
        repository.setItemCategory(itemId, categoryId)
    }

    fun deleteItem(itemId: Long) = launch { repository.deleteItem(itemId) }

    fun deleteCheckedItems() = launch { repository.deleteCheckedItems() }

    /** Creates the category (or finds an existing one with that name) and passes its id to [onResult]. */
    fun addCategory(name: String, onResult: (Long) -> Unit = {}) = launch {
        repository.addCategory(name)?.let(onResult)
    }

    fun renameCategory(categoryId: Long, name: String) = launch {
        if (!repository.renameCategory(categoryId, name) && name.isNotBlank()) {
            _messages.send("There's already a category called \"${name.trim()}\"")
        }
    }

    fun deleteCategory(categoryId: Long) = launch { repository.deleteCategory(categoryId) }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as BuddyShopApp
                ShoppingListViewModel(app.repository)
            }
        }
    }
}
