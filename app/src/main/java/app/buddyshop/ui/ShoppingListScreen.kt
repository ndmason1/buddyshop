package app.buddyshop.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.buddyshop.R
import app.buddyshop.data.Category
import app.buddyshop.data.Item
import app.buddyshop.ui.theme.BuddyShopTheme

@Composable
fun ShoppingListScreen(viewModel: ShoppingListViewModel = viewModel(factory = ShoppingListViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    var managingCategories by rememberSaveable { mutableStateOf(false) }
    var editingItemId by rememberSaveable { mutableStateOf<Long?>(null) }
    val editingItem = editingItemId?.let { id -> state.sections.flatMap { it.items }.find { it.id == id } }

    ShoppingListContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onCheckedChange = viewModel::setChecked,
        onEditItem = { editingItemId = it.id },
        onAddItem = viewModel::addItem,
        onAddCategory = viewModel::addCategory,
        onDeleteChecked = viewModel::deleteCheckedItems,
        onManageCategories = { managingCategories = true },
    )

    if (managingCategories) {
        ManageCategoriesDialog(
            categories = state.categories,
            itemCounts = state.sections
                .mapNotNull { section -> section.category?.let { it.id to section.items.size } }
                .toMap(),
            onAdd = { viewModel.addCategory(it) },
            onRename = viewModel::renameCategory,
            onDelete = viewModel::deleteCategory,
            onDismiss = { managingCategories = false },
        )
    }

    if (editingItem != null) {
        EditItemDialog(
            item = editingItem,
            categories = state.categories,
            onSave = { name, categoryId ->
                viewModel.saveItem(editingItem.id, name, categoryId)
                editingItemId = null
            },
            onDelete = {
                viewModel.deleteItem(editingItem.id)
                editingItemId = null
            },
            onAddCategory = viewModel::addCategory,
            onDismiss = { editingItemId = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListContent(
    state: ShoppingListUiState,
    onCheckedChange: (itemId: Long, checked: Boolean) -> Unit,
    onEditItem: (Item) -> Unit,
    onAddItem: (name: String, categoryId: Long?) -> Unit,
    onAddCategory: (name: String, onResult: (Long) -> Unit) -> Unit,
    onDeleteChecked: () -> Unit,
    onManageCategories: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("BuddyShop") },
                actions = { OverflowMenu(state.hasCheckedItems, onDeleteChecked, onManageCategories) },
            )
        },
        bottomBar = {
            AddItemBar(
                categories = state.categories,
                onAddItem = onAddItem,
                onAddCategory = onAddCategory,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when {
            state.isLoading -> Unit
            state.sections.isEmpty() -> EmptyList(Modifier.padding(innerPadding))
            else -> ItemList(state.sections, innerPadding, onCheckedChange, onEditItem)
        }
    }
}

@Composable
private fun OverflowMenu(
    hasCheckedItems: Boolean,
    onDeleteChecked: () -> Unit,
    onManageCategories: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(painterResource(R.drawable.ic_more_vert), contentDescription = "More options")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Manage categories") },
                onClick = {
                    expanded = false
                    onManageCategories()
                },
            )
            DropdownMenuItem(
                text = { Text("Delete checked items") },
                enabled = hasCheckedItems,
                onClick = {
                    expanded = false
                    onDeleteChecked()
                },
            )
        }
    }
}

@Composable
private fun EmptyList(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            "Your list is empty.\nAdd an item below.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ItemList(
    sections: List<ListSection>,
    contentPadding: PaddingValues,
    onCheckedChange: (itemId: Long, checked: Boolean) -> Unit,
    onEditItem: (Item) -> Unit,
) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = contentPadding) {
        sections.forEach { section ->
            stickyHeader(key = "header-${section.category?.id}") {
                SectionHeader(section.category?.name ?: "Uncategorized")
            }
            items(section.items, key = { it.id }) { item ->
                ItemRow(
                    item = item,
                    onCheckedChange = { onCheckedChange(item.id, it) },
                    onLongClick = { onEditItem(item) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}

/** Tap toggles the checkbox; long-press opens the editor. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ItemRow(
    item: Item,
    onCheckedChange: (Boolean) -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = { onCheckedChange(!item.checked) },
                    onLongClick = onLongClick,
                    onLongClickLabel = "Edit item",
                )
                .padding(horizontal = 4.dp),
        ) {
            Checkbox(checked = item.checked, onCheckedChange = onCheckedChange)
            Text(
                item.name,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (item.checked) TextDecoration.LineThrough else null,
                modifier = Modifier
                    .weight(1f)
                    .alpha(if (item.checked) 0.5f else 1f),
            )
        }
        HorizontalDivider(Modifier.padding(start = 56.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun ShoppingListPreview() {
    val produce = Category(1, "Produce")
    val items = listOf(
        Item(1, "Apples", categoryId = 1),
        Item(2, "Bananas", categoryId = 1, checked = true),
        Item(3, "Paper towels"),
    )
    BuddyShopTheme {
        ShoppingListContent(
            state = ShoppingListUiState(
                sections = buildSections(items, listOf(produce)),
                categories = listOf(produce),
                hasCheckedItems = true,
                isLoading = false,
            ),
            onCheckedChange = { _, _ -> },
            onEditItem = {},
            onAddItem = { _, _ -> },
            onAddCategory = { _, _ -> },
            onDeleteChecked = {},
            onManageCategories = {},
        )
    }
}
