package app.buddyshop.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.buddyshop.BuddyShopApp
import app.buddyshop.data.Category
import app.buddyshop.data.ShoppingRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShoppingListUiState(
    val sections: List<ListSection> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
)

class ShoppingListViewModel(private val repository: ShoppingRepository) : ViewModel() {

    val uiState: StateFlow<ShoppingListUiState> =
        combine(repository.allItems, repository.allCategories) { items, categories ->
            ShoppingListUiState(
                sections = buildSections(items, categories),
                categories = categories,
                isLoading = false,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ShoppingListUiState())

    fun addItem(name: String, categoryId: Long?) = launch { repository.addItem(name, categoryId) }

    fun setChecked(itemId: Long, checked: Boolean) = launch { repository.setChecked(itemId, checked) }

    fun setItemCategory(itemId: Long, categoryId: Long?) =
        launch { repository.setItemCategory(itemId, categoryId) }

    fun renameItem(itemId: Long, name: String) = launch { repository.renameItem(itemId, name) }

    fun deleteItem(itemId: Long) = launch { repository.deleteItem(itemId) }

    fun deleteCheckedItems() = launch { repository.deleteCheckedItems() }

    fun addCategory(name: String) = launch { repository.addCategory(name) }

    fun renameCategory(categoryId: Long, name: String) =
        launch { repository.renameCategory(categoryId, name) }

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
