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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow

// The frame of every screen: theme, top bar with a back arrow, optional floating button.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Screen(
    title: String,
    onBack: (() -> Unit)?,
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    LostFoundTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
            // The inner Box keeps content at most ContentMaxWidth wide, centred, on tablets and in landscape.
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Box(Modifier.widthIn(max = ContentMaxWidth).fillMaxSize()) { content(padding) }
            }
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

// What the form shows: the values typed so far, and what they allow.
data class FormState(val draft: Item, val idTaken: Boolean, val canDelete: Boolean) {
    val canSave get() = draft.title.isNotBlank() && draft.id.isNotBlank() && !idTaken
}

sealed interface FormEvent {
    data class Change(val draft: Item) : FormEvent
    data object Save : FormEvent
    data object Delete : FormEvent
}

// Route of the New item (item = null) and Edit item forms: it owns what the user types.
// otherIds is read once by the caller when the form opens: after Save our own item is in Model too.
@Composable
fun ItemForm(
    item: Item?,
    otherIds: List<String>,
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

    val draft = Item(title, id, phone, location, returned)
    ItemFormContent(
        state = FormState(draft, idTaken = id.trim() in otherIds, canDelete = onDelete != null),
        onEvent = { event ->
            when (event) {
                is FormEvent.Change -> event.draft.let {
                    title = it.title; id = it.id; phone = it.phone; location = it.location; returned = it.returned
                }
                FormEvent.Save -> onSave(Item(title.trim(), id.trim(), phone.trim(), location.trim(), returned))
                FormEvent.Delete -> onDelete?.invoke()
            }
        },
        modifier = modifier,
    )
}

// Stateless form: it shows the state and reports every change as an event.
@Composable
fun ItemFormContent(state: FormState, onEvent: (FormEvent) -> Unit, modifier: Modifier = Modifier) {
    val draft = state.draft
    val spacing = MaterialTheme.spacing
    Column(
        modifier
            .verticalScroll(rememberScrollState())
            .padding(spacing.l),
        verticalArrangement = Arrangement.spacedBy(spacing.l),
    ) {
        OutlinedTextField(
            value = draft.title,
            onValueChange = { onEvent(FormEvent.Change(draft.copy(title = it))) },
            label = { Text(stringResource(R.string.title)) },
            supportingText = { Text(stringResource(R.string.required)) },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = draft.id,
            onValueChange = { onEvent(FormEvent.Change(draft.copy(id = it))) },
            label = { Text(stringResource(R.string.id)) },
            isError = state.idTaken,
            supportingText = {
                Text(stringResource(if (state.idTaken) R.string.id_taken else R.string.required))
            },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = draft.phone,
            onValueChange = { onEvent(FormEvent.Change(draft.copy(phone = it))) },
            label = { Text(stringResource(R.string.phone)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = draft.location,
            onValueChange = { onEvent(FormEvent.Change(draft.copy(location = it))) },
            label = { Text(stringResource(R.string.location)) },
            modifier = Modifier.fillMaxWidth(),
        )
        // The whole row is one big touch target, so the text toggles the checkbox too.
        Row(
            Modifier
                .fillMaxWidth()
                .toggleable(draft.returned, role = Role.Checkbox) {
                    onEvent(FormEvent.Change(draft.copy(returned = it)))
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.l),
        ) {
            Checkbox(checked = draft.returned, onCheckedChange = null)
            Text(stringResource(R.string.returned))
        }
        Button(
            onClick = { onEvent(FormEvent.Save) },
            enabled = state.canSave,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.save))
        }
        if (state.canDelete) {
            Button(
                onClick = { onEvent(FormEvent.Delete) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.delete))
            }
        }
    }
}

@ThemePreviews
@Composable
private fun ItemPicturePreview() = LostFoundTheme { ItemPicture(Modifier.size(PictureSize)) }

@ThemePreviews
@Composable
private fun NewItemFormPreview() = LostFoundTheme {
    ItemFormContent(FormState(Item("", "", "", ""), idTaken = false, canDelete = false), onEvent = {})
}

@ThemePreviews
@Composable
private fun EditItemFormPreview() = LostFoundTheme {
    ItemFormContent(FormState(SampleItems[0].copy(id = "7"), idTaken = true, canDelete = true), onEvent = {})
}
