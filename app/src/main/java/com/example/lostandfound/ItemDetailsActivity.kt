package com.example.lostandfound

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource

sealed interface DetailsEvent {
    data object Back : DetailsEvent
    data object Edit : DetailsEvent
}

class ItemDetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The app was killed and the in-memory Model is empty: this item no longer exists.
        if (Model.items.isEmpty()) {
            finish()
            return
        }
        // Route: owns the shown id and turns events into actions.
        setContent {
            // Saveable, because Edit can change the id and the new id must survive rotation.
            var id by rememberSaveable { mutableStateOf(intent.getStringExtra(EXTRA_ID)!!) }
            val editLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) { result ->
                if (result.resultCode == RESULT_OK) {
                    // Edit sends the new id after Save, and no id after Delete.
                    val newId = result.data?.getStringExtra(EXTRA_ID)
                    if (newId == null) finish() else id = newId
                }
            }
            // null for a moment after Edit changes the id or deletes, until its result arrives.
            ItemDetailsContent(Model.find(id)) { event ->
                when (event) {
                    DetailsEvent.Back -> finish()
                    DetailsEvent.Edit -> editLauncher.launch(
                        Intent(this, EditItemActivity::class.java).putExtra(EXTRA_ID, id)
                    )
                }
            }
        }
    }
}

// Stateless details screen.
@Composable
fun ItemDetailsContent(item: Item?, onEvent: (DetailsEvent) -> Unit) {
    Screen(stringResource(R.string.item_details), onBack = { onEvent(DetailsEvent.Back) }) { padding ->
        if (item == null) return@Screen
        val spacing = MaterialTheme.spacing
        Column(
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(spacing.l),
            verticalArrangement = Arrangement.spacedBy(spacing.l),
        ) {
            ItemPicture(Modifier.size(PictureSize * 2))
            Text(item.title, style = MaterialTheme.typography.headlineSmall) // full title here, so no maxLines
            Field(stringResource(R.string.id), item.id)
            Field(stringResource(R.string.phone), item.phone)
            Field(stringResource(R.string.location), item.location)
            Text(
                stringResource(if (item.returned) R.string.returned else R.string.not_returned),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Button(onClick = { onEvent(DetailsEvent.Edit) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.edit))
            }
        }
    }
}

// A label above its value.
@Composable
fun Field(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@ThemePreviews
@Composable
private fun ItemDetailsPreview() = ItemDetailsContent(SampleItems[0], onEvent = {})

@ThemePreviews
@Composable
private fun FieldPreview() = LostFoundTheme { Field(stringResource(R.string.phone), SampleItems[0].phone) }
