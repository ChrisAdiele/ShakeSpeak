package com.griffith.shakespeak.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.griffith.shakespeak.R
import com.griffith.shakespeak.data.Phrase
import com.griffith.shakespeak.ui.components.ScreenTitle

@Composable
fun PhrasesScreen(
    phrase: String,
    phrases: List<Phrase>,
    onAdd: (String) -> Unit,
    onEdit: (Long, String) -> Unit,
    onDelete: (Long) -> Unit,
    onUsePhrase: (String) -> Unit
) {
    val typedText = rememberSaveable { mutableStateOf("") } //for remebering what the user is typing
    // editingId is the id of the phrase being edited, and it is null when adding, because the same button does two jobs.
    val editingId = rememberSaveable { mutableStateOf<Long?>(null) }

    val context = LocalContext.current // this is to open share and 'No apps found'
    val typeFirstMessage = stringResource(R.string.type_phrase_first)
    val tooLongMessage = stringResource(R.string.phrase_too_long)
    val shareTitle = stringResource(R.string.share_title)
    val noAppMessage = stringResource(R.string.no_app_found)
    val activeSetMessage = stringResource(R.string.active_phrase_set)


    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScreenTitle(stringResource(R.string.phrases))
            Text(stringResource(R.string.current_phrase, phrase))

            //Text box
            TextField(
                value = typedText.value,
                onValueChange = { typedText.value = it },// new text value is "it " and gets saved on typedText
                label = { Text(stringResource(R.string.type_a_phrase)) },
                modifier = Modifier.fillMaxWidth()
            )

            //Add button
            Button(onClick = {
                val text = typedText.value.trim() // Remove extra spaces at the start and end, so a phrase of only spaces counts as empty.
                // Reject an empty or too long phrase with a short message, because bad input should never be saved.
                if (text.isEmpty()) {
                    Toast.makeText(context, typeFirstMessage, Toast.LENGTH_SHORT).show()
                } else if (text.length > 100) {
                    Toast.makeText(context, tooLongMessage, Toast.LENGTH_SHORT).show()
                } else {
                    // Only a valid phrase is saved, and then the box is cleared.
                    val id = editingId.value
                    if (id == null) {
                        onAdd(text)
                    } else {
                        onEdit(id, text)
                        editingId.value = null
                    }
                    typedText.value = ""
                }
            }) {
                Text(
                    stringResource(
                        if (editingId.value == null) R.string.add_phrase else R.string.save_changes
                    )
                )
            }

            //Share Button
            Button(onClick = {
                // implicit intent says what to do , not WHICH app (send text)
                val sendIntent = Intent(Intent.ACTION_SEND)
                sendIntent.type = "text/plain"
                sendIntent.putExtra(Intent.EXTRA_TEXT, phrase)
                // chooser shows the user a selection of apps that can send text to
                val chooser = Intent.createChooser(sendIntent, shareTitle)
                try {
                    context.startActivity(chooser)
                } catch (e: ActivityNotFoundException) {
                    // exception handling show a short message instead of crashing
                    Toast.makeText(context, noAppMessage, Toast.LENGTH_SHORT).show()
                }
            }) {
                Text(stringResource(R.string.share_phrase))
            }
            //divider between sections
            HorizontalDivider()

            for (item in phrases) {
                // Make one block for every phrase, with the text on top and the buttons below it.
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("- ${item.text}")
                    val useDescription = stringResource(R.string.use_phrase_description, item.text)
                    val editDescription = stringResource(R.string.edit_description, item.text)
                    val deleteDescription = stringResource(R.string.delete_description, item.text)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // The label for screen readers includes the phrase, so each button sounds different.
                        Button(onClick = {
                            // Tapping the button saves this phrase as the active one and shows a short message.
                            onUsePhrase(item.text)
                            Toast.makeText(context, activeSetMessage, Toast.LENGTH_SHORT).show()
                        }, modifier = Modifier.semantics { contentDescription = useDescription }) {
                            Text(stringResource(R.string.use_this_phrase))
                        }
                        Button(onClick = {
                            editingId.value = item.id
                            typedText.value = item.text
                        }, modifier = Modifier.semantics { contentDescription = editDescription }) {
                            Text(stringResource(R.string.edit_phrase))
                        }
                        Button(onClick = {
                            onDelete(item.id)
                            if (editingId.value == item.id) {
                                editingId.value = null
                                typedText.value = ""
                            }
                        }, modifier = Modifier.semantics { contentDescription = deleteDescription }) {
                            Text(stringResource(R.string.delete_phrase))
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PhrasesScreenPreview() {
    PhrasesScreen("I need help", listOf(Phrase(1, "I need help")), {}, { _, _ -> }, {}, {})
}