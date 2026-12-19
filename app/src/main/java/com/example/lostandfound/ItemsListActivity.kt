package com.example.lostandfound

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

class ItemsListActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Screen(
                title = stringResource(R.string.app_name),
                onBack = null, // the first screen has no back arrow
                floatingActionButton = {
                    FloatingActionButton(onClick = {
                        startActivity(Intent(this, NewItemActivity::class.java))
                    }) {
                        Icon(Icons.Filled.Add, stringResource(R.string.new_item))
                    }
                },
            ) { padding ->
                if (Model.items.isEmpty()) {
                    Text(stringResource(R.string.no_items), Modifier.padding(padding).padding(Spacing))
                }
                LazyColumn(
                    // Extra space at the end (the + button is 56dp plus its margin), so it never covers the last row's checkbox.
                    contentPadding = PaddingValues(
                        top = padding.calculateTopPadding(),
                        bottom = padding.calculateBottomPadding() + 56.dp + Spacing * 2,
                    ),
                ) {
                    // key = id: ids are unique, so Compose knows which row is which.
                    items(Model.items, key = { it.id }) { item ->
                        ItemRow(
                            item = item,
                            onReturnedChange = { Model.update(item.id, item.copy(returned = it)) },
                            onClick = {
                                startActivity(
                                    Intent(this@ItemsListActivity, ItemDetailsActivity::class.java)
                                        .putExtra(EXTRA_ID, item.id)
                                )
                            },
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

// Stateless row: it only shows the item and reports clicks.
@Composable
fun ItemRow(item: Item, onReturnedChange: (Boolean) -> Unit, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(Spacing),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing),
    ) {
        ItemPicture(Modifier.size(PictureSize))
        Column(Modifier.weight(1f)) {
            Text(item.title, style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.id_label, item.id),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
