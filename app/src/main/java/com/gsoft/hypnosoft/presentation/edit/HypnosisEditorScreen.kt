package com.gsoft.hypnosoft.presentation.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gsoft.hypnosoft.Phase

@Composable
fun HypnosisEditorScreen(
    phases: List<Phase>,
    onPhasesChange: (List<Phase>) -> Unit,
    onSave: () -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onPickAudio: () -> Unit
) {
    var localPhases by remember { mutableStateOf(phases.toMutableList()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Configurar fases", style = MaterialTheme.typography.headlineMedium)
        }

        itemsIndexed(localPhases) { index, phase ->
            var intervalText by remember { mutableStateOf(phase.intervalSec.toString()) }
            var durationText by remember { mutableStateOf(phase.durationSeconds?.toString() ?: "") }
            var useFlash by remember { mutableStateOf(phase.useFlash) }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = intervalText,
                        onValueChange = {
                            intervalText = it.filter { ch -> ch.isDigit() }
                            val newVal = intervalText.toLongOrNull() ?: 1
                            localPhases = localPhases.toMutableList().also { list ->
                                list[index] = list[index].copy(intervalSec = newVal)
                            }
                        },
                        label = { Text("Intervalo (s)") },
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = {
                            durationText = it.filter { ch -> ch.isDigit() }
                            val newVal = durationText.toIntOrNull()
                            localPhases = localPhases.toMutableList().also { list ->
                                list[index] = list[index].copy(durationSeconds = newVal)
                            }
                        },
                        label = { Text("Duración (s)") },
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        singleLine = true,
                        placeholder = { Text("∞") }
                    )
                    Button(onClick = {
                        localPhases = localPhases.toMutableList().also { it.removeAt(index) }
                        onPhasesChange(localPhases)
                    }) {
                        Text("X")
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = useFlash,
                        onCheckedChange = {
                            useFlash = it
                            localPhases = localPhases.toMutableList().also { list ->
                                list[index] = list[index].copy(useFlash = it)
                            }
                        }
                    )
                    Text("Usar flash")
                }
            }
        }

        item {
            Button(onClick = {
                localPhases = localPhases.toMutableList().apply { add(Phase(1, 1, true)) }
                onPhasesChange(localPhases)
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Agregar fase")
            }
        }

        item {
            Button(onClick = onPickAudio, modifier = Modifier.fillMaxWidth()) {
                Text("Seleccionar audio de fondo")
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
                    .padding(bottom = 45.dp)
            ) {
                Button(onClick = { onPhasesChange(localPhases); onSave() }, modifier = Modifier.weight(1f)) { Text("Guardar") }
                Button(onClick = onStart, modifier = Modifier.weight(1f)) { Text("Iniciar") }
                Button(onClick = onStop, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.error)) { Text("Detener") }
            }
        }
    }
}


