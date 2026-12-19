package com.example.lostandfound

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.res.stringResource

class NewItemActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Read once when the screen opens: after Save the new item is in Model too.
            val otherIds = remember { Model.otherIds(null) }
            Screen(stringResource(R.string.new_item), onBack = ::finish) { padding ->
                ItemForm(
                    item = null,
                    otherIds = otherIds,
                    onSave = {
                        Model.add(it)
                        finish()
                    },
                    modifier = Modifier.padding(padding),
                )
            }
        }
    }
}
