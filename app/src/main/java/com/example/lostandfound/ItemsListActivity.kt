package com.example.lostandfound

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow

sealed interface ListEvent {
    data object Add : ListEvent
    data class Open(val id: String) : ListEvent
    data class SetReturned(val id: String, val returned: Boolean) : ListEvent
}

class ItemsListActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Route: Model owns the state; this turns each event into a Model change or a new screen.
        setContent {
            ItemsListContent(Model.items) { event ->
                when (event) {
                    ListEvent.Add -> startActivity(Intent(this, NewItemActivity::class.java))
                    is ListEvent.Open -> startActivity(
                        Intent(this, ItemDetailsActivity::class.java).putExtra(EXTRA_ID, event.id)
                    )
                    is ListEvent.SetReturned -> Model.find(event.id)?.let {
                        Model.update(it.id, it.copy(returned = event.returned))
                    }
                }
            }
        }
    }
}

// Stateless list screen. Empty and Content are its only states: in-memory data never loads or fails.
@Composable
fun ItemsListContent(items: List<Item>, onEvent: (ListEvent) -> Unit) {
    Screen(
        title = stringResource(R.string.app_name),
        onBack = null, // the first screen has no back arrow
        floatingActionButton = {
            FloatingActionButton(onClick = { onEvent(ListEvent.Add) }) {
                Icon(Icons.Filled.Add, stringResource(R.string.new_item))
            }
        },
    ) { padding ->
        val spacing = MaterialTheme.spacing
        if (items.isEmpty()) {
            Text(stringResource(R.string.no_items), Modifier.padding(padding).padding(spacing.l))
        }
        LazyColumn(
            // Extra space at the end (the + button plus its margin), so it never covers the last row's checkbox.
            contentPadding = PaddingValues(
                start = spacing.l,
                end = spacing.l,
                top = padding.calculateTopPadding() + spacing.s,
                bottom = padding.calculateBottomPadding() + FabSize + spacing.l * 2,
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.s),
        ) {
            // key = id: ids are unique, so Compose knows which row is which.
            items(items, key = { it.id }) { item ->
                ItemRow(
                    item = item,
                    onReturnedChange = { onEvent(ListEvent.SetReturned(item.id, it)) },
                    onClick = { onEvent(ListEvent.Open(item.id)) },
                )
            }
        }
    }
}

// Stateless row: the whole card is the touch target; it only shows the item and reports clicks.
@Composable
fun ItemRow(item: Item, onReturnedChange: (Boolean) -> Unit, onClick: () -> Unit) {
    val spacing = MaterialTheme.spacing
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(spacing.l),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.l),
        ) {
            ItemPicture(Modifier.size(PictureSize))
            Column(Modifier.weight(1f)) {
                Text(
                    item.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    stringResource(R.string.id_label, item.id),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val returnedLabel = stringResource(R.string.returned)
            Checkbox(
                checked = item.returned,
                onCheckedChange = onReturnedChange,
                modifier = Modifier.semantics { contentDescription = returnedLabel },
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ItemRowPreview() = LostFoundTheme { ItemRow(SampleItems[0], onReturnedChange = {}, onClick = {}) }

@ThemePreviews
@Composable
private fun ItemsListPreview() = ItemsListContent(SampleItems, onEvent = {})

@ThemePreviews
@Composable
private fun EmptyListPreview() = ItemsListContent(emptyList(), onEvent = {})
