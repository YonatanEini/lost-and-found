package com.example.lostandfound

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Button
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

// One type, no impossible combinations. Empty is Content with an empty list.
sealed interface ListUiState {
    data object Loading : ListUiState
    data class Error(val message: String) : ListUiState
    data class Content(val items: List<Item>) : ListUiState
}

sealed interface ListEvent {
    data object Add : ListEvent
    data object Retry : ListEvent
    data class Open(val id: String) : ListEvent
    data class SetReturned(val id: String, val returned: Boolean) : ListEvent
}

class ItemsListActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Route: Model owns the state; this turns each event into a Model change or a new screen.
        setContent {
            // shortcut: in-memory data is ready at once and cannot fail, so the route only ever sends Content;
            // Loading and Error get used when A3/A4 load from a database.
            ItemsListContent(ListUiState.Content(Model.items.toList())) { event ->
                when (event) {
                    ListEvent.Retry -> Unit // nothing to reload yet (see the shortcut above)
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

// Stateless list screen: Loading, Error, Empty or Content.
@Composable
fun ItemsListContent(state: ListUiState, onEvent: (ListEvent) -> Unit) {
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
        when (state) {
            ListUiState.Loading -> LoadingList(padding)
            is ListUiState.Error -> Column(
                Modifier.padding(padding).padding(spacing.l),
                verticalArrangement = Arrangement.spacedBy(spacing.l),
            ) {
                Text(state.message, color = MaterialTheme.colorScheme.error)
                Button(onClick = { onEvent(ListEvent.Retry) }) { Text(stringResource(R.string.try_again)) }
            }
            is ListUiState.Content -> if (state.items.isEmpty()) {
                Text(stringResource(R.string.no_items), Modifier.padding(padding).padding(spacing.l))
            } else {
                ItemList(state.items, padding, onEvent)
            }
        }
    }
}

@Composable
private fun ItemList(items: List<Item>, padding: PaddingValues, onEvent: (ListEvent) -> Unit) {
    val spacing = MaterialTheme.spacing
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

// Skeleton cards while loading: the size of a row, no text.
@Composable
private fun LoadingList(padding: PaddingValues) {
    val spacing = MaterialTheme.spacing
    val loading = stringResource(R.string.loading)
    Column(
        Modifier
            .padding(padding)
            .padding(horizontal = spacing.l, vertical = spacing.s)
            .semantics { contentDescription = loading },
        verticalArrangement = Arrangement.spacedBy(spacing.s),
    ) {
        repeat(6) {
            Card(Modifier.fillMaxWidth()) { Box(Modifier.padding(spacing.l).size(PictureSize)) }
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
private fun ItemsListPreview() = ItemsListContent(ListUiState.Content(SampleItems), onEvent = {})

@ThemePreviews
@Composable
private fun EmptyListPreview() = ItemsListContent(ListUiState.Content(emptyList()), onEvent = {})

@ThemePreviews
@Composable
private fun LoadingListPreview() = ItemsListContent(ListUiState.Loading, onEvent = {})

@ThemePreviews
@Composable
private fun ErrorListPreview() =
    ItemsListContent(ListUiState.Error(stringResource(R.string.load_error)), onEvent = {})
