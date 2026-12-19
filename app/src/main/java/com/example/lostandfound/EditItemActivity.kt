package com.example.lostandfound

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource

class EditItemActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The id the item had when this screen opened. It is still the id in Model until Save.
        val oldId = intent.getStringExtra(EXTRA_ID)!!
        setContent {
            Screen(stringResource(R.string.edit_item), onBack = ::finish) { padding ->
                val item = Model.find(oldId)
                if (item == null) {
                    // Gone: saved or deleted, or the app was killed and the in-memory Model is empty.
                    LaunchedEffect(Unit) { finish() }
                } else {
                    ItemForm(
                        item = item,
                        onSave = {
                            Model.update(oldId, it)
                            // Tell the details screen the new id, because the id may have changed.
                            setResult(RESULT_OK, Intent().putExtra(EXTRA_ID, it.id))
                            finish()
                        },
                        modifier = Modifier.padding(padding),
                        onDelete = {
                            Model.delete(oldId)
                            setResult(RESULT_OK) // no id: the item is gone
                            finish()
                        },
                    )
                }
            }
        }
    }
}
