package com.example.kombucha

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Calendar
import com.example.kombucha.data.Batch
import com.example.kombucha.ui.theme.MutedPurple
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RetroactiveBatchScreen(navController: NavController, viewModel: KombuchaViewModel, batchId: Int? = null) {
    val batchState by (if (batchId != null) viewModel.getBatchById(batchId) else kotlinx.coroutines.flow.flowOf(null)).collectAsState(initial = null)
    
    var initialized by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    
    // Batch Properties
    var phase by remember { mutableStateOf("F1 (Erstfermentation)") }
    var totalVolume by remember { mutableStateOf(1000f) }

    // Dates
    var f1StartDateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var f2StartDateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    
    // Estimated Duration
    var estimatedDurationDays by remember { mutableStateOf(7f) }

    // Dialog States
    var showF1DatePicker by remember { mutableStateOf(false) }
    var showF2DatePicker by remember { mutableStateOf(false) }

    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    LaunchedEffect(batchState) {
        if (!initialized && batchState != null) {
            val b = batchState!!
            name = b.name
            phase = b.phase
            totalVolume = b.totalVolumeMl.toFloat()
            f1StartDateMillis = b.startDate
            if (b.f2StartDate != null) f2StartDateMillis = b.f2StartDate
            estimatedDurationDays = ((b.estimatedEndDate - (if (b.phase == "F1 (Erstfermentation)") b.startDate else (b.f2StartDate ?: b.startDate))) / (1000f * 60 * 60 * 24)).coerceAtLeast(1f)
            initialized = true
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(imageVector = Lucide.ArrowLeft, contentDescription = "Zurück")
                }
                Text(if (batchId != null) "Ansatz bearbeiten" else "Bestehenden Ansatz nachtragen", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name des Ansatzes") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Phase Selection
            Column {
                Text("In welcher Phase befindet sich der Ansatz?", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val isF1 = phase == "F1 (Erstfermentation)"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { phase = "F1 (Erstfermentation)" }
                            .background(
                                if (isF1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("F1", color = if (isF1) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                    
                    val isF2 = phase == "F2 (Zweitfermentation)"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { phase = "F2 (Zweitfermentation)" }
                            .background(
                                if (isF2) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("F2", color = if (isF2) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Total Volume
            Column {
                QuantityPicker(
                    value = totalVolume,
                    onValueChange = { totalVolume = it },
                    valueRange = 100f..10000f,
                    step = 100f,
                    unitLabel = "ml"
                )
                Text("Gesamtmenge", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
            }

            // F1 Start Date Picker
            Column {
                Text("Startdatum der F1", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                OutlinedButton(
                    onClick = { showF1DatePicker = true },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Icon(imageVector = Lucide.Calendar, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(dateFormat.format(Date(f1StartDateMillis)))
                }
            }

            // F2 Start Date Picker (Only if Phase == F2)
            if (phase == "F2 (Zweitfermentation)") {
                Column {
                    Text("Startdatum der F2", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    OutlinedButton(
                        onClick = { showF2DatePicker = true },
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Icon(imageVector = Lucide.Calendar, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(dateFormat.format(Date(f2StartDateMillis)))
                    }
                }
            }

            // Estimated Duration
            Column {
                QuantityPicker(
                    value = estimatedDurationDays,
                    onValueChange = { estimatedDurationDays = it },
                    valueRange = 1f..30f,
                    step = 1f,
                    unitLabel = "Tage"
                )
                Text("Geschätzte Dauer (pro Phase)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val finalName = if (name.isNotBlank()) name else "Ansatz vom ${dateFormat.format(Date(f1StartDateMillis))}"
                    
                    val estimatedEnd = if (phase == "F1 (Erstfermentation)") {
                        f1StartDateMillis + (estimatedDurationDays.toLong() * 24 * 60 * 60 * 1000)
                    } else {
                        f2StartDateMillis + (estimatedDurationDays.toLong() * 24 * 60 * 60 * 1000)
                    }

                    if (batchId != null && batchState != null) {
                        val updatedBatch = batchState!!.copy(
                            name = finalName,
                            totalVolumeMl = totalVolume.toInt(),
                            phase = phase,
                            startDate = f1StartDateMillis,
                            estimatedEndDate = estimatedEnd,
                            f2StartDate = if (phase == "F2 (Zweitfermentation)") f2StartDateMillis else null
                        )
                        viewModel.updateBatch(updatedBatch)
                    } else {
                        val newBatch = Batch(
                            name = finalName,
                            totalVolumeMl = totalVolume.toInt(),
                            waterMl = 0, // Placeholder values for retroactive
                            starterMl = 0,
                            sugarGrams = 0,
                            teaGrams = 0,
                            phase = phase,
                            startDate = f1StartDateMillis,
                            estimatedEndDate = estimatedEnd,
                            f2StartDate = if (phase == "F2 (Zweitfermentation)") f2StartDateMillis else null
                        )
                        viewModel.addBatch(newBatch)
                    }
                    navController.popBackStack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = true,
                colors = ButtonDefaults.buttonColors(containerColor = MutedPurple)
            ) {
                Text(if (batchId != null) "Speichern" else "Nachtragen", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showF1DatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = f1StartDateMillis)
        DatePickerDialog(
            onDismissRequest = { showF1DatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { f1StartDateMillis = it }
                    showF1DatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showF1DatePicker = false }) { Text("Abbrechen") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showF2DatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = f2StartDateMillis)
        DatePickerDialog(
            onDismissRequest = { showF2DatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { f2StartDateMillis = it }
                    showF2DatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showF2DatePicker = false }) { Text("Abbrechen") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
