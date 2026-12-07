package com.griffith.shakespeak.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.griffith.shakespeak.R
import com.griffith.shakespeak.data.HistoryItem
import com.griffith.shakespeak.ui.components.ScreenTitle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    phrase: String,
    savedSensitivity: Float,
    onSensitivitySaved: (Float) -> Unit,
    savedKeepHistory: Boolean,
    onKeepHistoryChange: (Boolean) -> Unit,
    history: List<HistoryItem>,
    onClearHistory: () -> Unit
) {
    val sensitivity =
        rememberSaveable { mutableStateOf(savedSensitivity) } //starts at the saved value and remembers where the slider is
    val keepHistory = remember { mutableStateOf(savedKeepHistory) } //remebers if checkbox is checked
    val sliderDescription = stringResource(R.string.shake_sensitivity_slider)
    val checkboxDescription = stringResource(R.string.keep_history_checkbox)
    val timeFormat = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScreenTitle(stringResource(R.string.settings))
            Text(stringResource(R.string.current_phrase, phrase))

            HorizontalDivider()

            Text(stringResource(R.string.shake_sensitivity))
            // slider moves in whole numbers and saved in sensitivity
            Slider(
                value = sensitivity.value,
                onValueChange = { sensitivity.value = it },
                onValueChangeFinished = { onSensitivitySaved(sensitivity.value) },
                valueRange = 1f..10f,
                steps = 8,
                modifier = Modifier.semantics { contentDescription = sliderDescription }
            )
            //shows slider number and turns decimal to whole number
            Text(stringResource(R.string.value_label, sensitivity.value.toInt()))

            HorizontalDivider()

            Row(verticalAlignment = Alignment.CenterVertically) { //box and label side by side
                Checkbox(
                    checked = keepHistory.value,
                    onCheckedChange = {
                        keepHistory.value = it
                        onKeepHistoryChange(it)
                    }, //ticked = true and saved in keepHistory
                    modifier = Modifier.semantics { contentDescription = checkboxDescription }
                )
                Text(stringResource(R.string.keep_history))
            }

            HorizontalDivider()

            Text(stringResource(R.string.history_title))
            if (history.isEmpty()) {
                Text(stringResource(R.string.no_history))
            } else {
                for (item in history) {
                    Text("${timeFormat.format(Date(item.time))}  -  ${item.phrase}")
                }
            }
            Button(onClick = onClearHistory) {
                Text(stringResource(R.string.clear_history))
            }
        }
    }
}

//In Milestone 3 'Keep a history' will use saved data
@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    SettingsScreen(
        phrase = "I need help",
        savedSensitivity = 5f,
        onSensitivitySaved = {},
        savedKeepHistory = false,
        onKeepHistoryChange = {},
        history = listOf(HistoryItem("I need help", 0L)),
        onClearHistory = {}
    )
}