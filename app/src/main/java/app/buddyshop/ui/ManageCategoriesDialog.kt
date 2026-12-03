package app.buddyshop.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import app.buddyshop.R
import app.buddyshop.data.Category

/**
 * Lists all categories. Tap one to rename it, or use its delete button.
 * Deleting a category asks first, and its items move to "Uncategorized".
 */
@Composable
fun ManageCategoriesDialog(
    categories: List<Category>,
    itemCounts: Map<Long, Int>,
    onAdd: (String) -> Unit,
    onRename: (categoryId: Long, name: String) -> Unit,
    onDelete: (categoryId: Long) -> Unit,
    onDismiss: () -> Unit,
) {
    var adding by rememberSaveable { mutableStateOf(false) }
    var renamingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<Long?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Categories") },
        text = {
            if (categories.isEmpty()) {
                Text("No categories yet.")
            } else {
                LazyColumn(Modifier.heightIn(max = 400.dp)) {
                    items(categories, key = { it.id }) { category ->
                        CategoryRow(
                            category = category,
                            itemCount = itemCounts[category.id] ?: 0,
                            onClick = { renamingId = category.id },
                            onDelete = { deletingId = category.id },
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
        dismissButton = {
            TextButton(onClick = { adding = true }) {
                Icon(painterResource(R.drawable.ic_add), contentDescription = null)
                Text("New category")
            }
        },
    )

    if (adding) {
        NameDialog(
            title = "New category",
            confirmLabel = "Create",
            onConfirm = {
                onAdd(it)
                adding = false
            },
            onDismiss = { adding = false },
        )
    }

    categories.find { it.id == renamingId }?.let { category ->
        NameDialog(
            title = "Rename category",
            confirmLabel = "Rename",
            initialName = category.name,
            onConfirm = {
                onRename(category.id, it)
                renamingId = null
            },
            onDismiss = { renamingId = null },
        )
    }

    categories.find { it.id == deletingId }?.let { category ->
        val count = itemCounts[category.id] ?: 0
        AlertDialog(
            onDismissRequest = { deletingId = null },
            title = { Text("Delete \"${category.name}\"?") },
            text = {
                Text(
                    when (count) {
                        0 -> "This category has no items."
                        1 -> "The item in it will move to Uncategorized."
                        else -> "The $count items in it will move to Uncategorized."
                    },
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(category.id)
                    deletingId = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deletingId = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun CategoryRow(
    category: Category,
    itemCount: Int,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "Rename", onClick = onClick)
            .padding(start = 8.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(category.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                itemLabel(itemCount),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onDelete) {
            Icon(painterResource(R.drawable.ic_delete), contentDescription = "Delete ${category.name}")
        }
    }
}

private fun itemLabel(count: Int) = if (count == 1) "1 item" else "$count items"
