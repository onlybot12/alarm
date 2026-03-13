package com.example.alarm.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.alarm.viewmodel.AlarmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmEditorScreen(
    viewModel: AlarmViewModel,
    alarmId: Long,
    onBack: () -> Unit
) {
    val form by viewModel.form.collectAsState()
    val editingId = alarmId.takeIf { it > 0 }

    LaunchedEffect(alarmId) {
        if (editingId != null) {
            viewModel.loadAlarm(editingId)
        }
    }

    val timeState = remember(form.hour, form.minute) {
        TimePickerState(initialHour = form.hour, initialMinute = form.minute, is24Hour = true)
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text(if (editingId == null) "Tambah Alarm" else "Edit Alarm") })
    }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Pilih Waktu")
            TimeInput(state = timeState)

            OutlinedTextField(
                value = form.label,
                onValueChange = { value ->
                    viewModel.updateForm { it.copy(label = value) }
                },
                label = { Text("Label") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Aktifkan alarm", modifier = Modifier.weight(1f))
                Switch(
                    checked = form.isEnabled,
                    onCheckedChange = { checked ->
                        viewModel.updateForm { it.copy(isEnabled = checked) }
                    }
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Getar", modifier = Modifier.weight(1f))
                Switch(
                    checked = form.vibrate,
                    onCheckedChange = { checked ->
                        viewModel.updateForm { it.copy(vibrate = checked) }
                    }
                )
            }

            RepeatDaysSection(
                selected = form.repeatDays,
                onToggle = { day ->
                    viewModel.updateForm {
                        val next = if (day in it.repeatDays) it.repeatDays - day else it.repeatDays + day
                        it.copy(repeatDays = next)
                    }
                }
            )

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    viewModel.updateForm { it.copy(hour = timeState.hour, minute = timeState.minute) }
                    viewModel.saveAlarm(editingId = editingId, onDone = onBack)
                }
            ) {
                Text("Simpan Alarm")
            }
        }
    }
}

@Composable
private fun RepeatDaysSection(selected: Set<Int>, onToggle: (Int) -> Unit) {
    val days = listOf(
        1 to "Senin",
        2 to "Selasa",
        3 to "Rabu",
        4 to "Kamis",
        5 to "Jumat",
        6 to "Sabtu",
        7 to "Minggu"
    )

    Text("Ulangi hari")
    days.forEach { (num, label) ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = num in selected, onCheckedChange = { onToggle(num) })
            Text(label)
        }
    }
}
