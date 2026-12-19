package com.example.lostandfound

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

// One spacing value and one picture size, used by every screen.
val Spacing = 16.dp
val PictureSize = 56.dp

// The frame of every screen: theme, top bar with a back arrow, optional floating button.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Screen(
    title: String,
    onBack: (() -> Unit)?,
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(title) },
                    navigationIcon = {
                        if (onBack != null) {
                            IconButton(onClick = onBack) {
                                // AutoMirrored: the arrow flips in right-to-left languages.
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                            }
                        }
                    },
                )
            },
            floatingActionButton = floatingActionButton,
        ) { padding ->
            // Scaffold puts its body at the left edge even in Hebrew; a full-size Box starts it on the right.
            Box(Modifier.fillMaxSize()) { content(padding) }
        }
    }
}

// The one static picture every item shows (no camera or gallery yet).
@Composable
fun ItemPicture(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.item_picture),
        contentDescription = null, // decorative: the title next to it says what the item is
        modifier = modifier,
        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
    )
}

// The form of New item (item = null) and Edit item (item = the item, plus a Delete button).
@Composable
fun ItemForm(
    item: Item?,
    onSave: (Item) -> Unit,
    modifier: Modifier = Modifier,
    onDelete: (() -> Unit)? = null,
) {
    // rememberSaveable keeps what the user typed when the screen rotates.
    var title by rememberSaveable { mutableStateOf(item?.title ?: "") }
    var id by rememberSaveable { mutableStateOf(item?.id ?: "") }
    var phone by rememberSaveable { mutableStateOf(item?.phone ?: "") }
    var location by rememberSaveable { mutableStateOf(item?.location ?: "") }
    var returned by rememberSaveable { mutableStateOf(item?.returned ?: false) }

    // Read once when the form opens: after Save our own new item is in Model too, and must not count.
    val otherIds = remember { Model.otherIds(item?.id) }
    val idTaken = id.trim() in otherIds
    val canSave = title.isNotBlank() && id.isNotBlank() && !idTaken

    Column(
        modifier
            .verticalScroll(rememberScrollState())
            .padding(Spacing),
        verticalArrangement = Arrangement.spacedBy(Spacing),
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text(stringResource(R.string.title)) },
            supportingText = { Text(stringResource(R.string.required)) },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = id,
            onValueChange = { id = it },
            label = { Text(stringResource(R.string.id)) },
            isError = idTaken,
            supportingText = {
                Text(stringResource(if (idTaken) R.string.id_taken else R.string.required))
            },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text(stringResource(R.string.phone)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text(stringResource(R.string.location)) },
            modifier = Modifier.fillMaxWidth(),
        )
        // The whole row is one big touch target, so the text toggles the checkbox too.
        Row(
            Modifier
                .fillMaxWidth()
                .toggleable(returned, role = Role.Checkbox) { returned = it },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing),
        ) {
            Checkbox(checked = returned, onCheckedChange = null)
            Text(stringResource(R.string.returned))
        }
        Button(
            onClick = {
                onSave(Item(title.trim(), id.trim(), phone.trim(), location.trim(), returned))
            },
            enabled = canSave,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.save))
        }
        if (onDelete != null) {
            Button(
                onClick = onDelete,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.delete))
            }
        }
    }
}
