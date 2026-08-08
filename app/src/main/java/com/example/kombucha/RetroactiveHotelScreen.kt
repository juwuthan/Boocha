package com.example.kombucha

import androidx.compose.foundation.background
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
import com.example.kombucha.data.ScobyHotel
import com.example.kombucha.ui.theme.MutedPurple
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RetroactiveHotelScreen(navController: NavController, viewModel: KombuchaViewModel, hotelId: Int? = null) {
    val hotelState by (if (hotelId != null) viewModel.getScobyHotelById(hotelId) else kotlinx.coroutines.flow.flowOf(null)).collectAsState(initial = null)
    var initialized by remember { mutableStateOf(false) }
    
    var name by remember { mutableStateOf("") }
    
    // Dates
    var creationDateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var lastFedDateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    
    // Intervals
    var feedingInterval by remember { mutableStateOf(14f) }
    var cleaningInterval by remember { mutableStateOf(30f) }

    // Dialog States
    var showCreationDatePicker by remember { mutableStateOf(false) }
    var showLastFedDatePicker by remember { mutableStateOf(false) }

    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    LaunchedEffect(hotelState) {
        if (!initialized && hotelState != null) {
            val h = hotelState!!
            name = h.name
            creationDateMillis = h.creationDate
            lastFedDateMillis = h.lastFedDate
            feedingInterval = h.feedingIntervalDays.toFloat()
            cleaningInterval = h.cleaningIntervalDays.toFloat()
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
                Text(if (hotelId != null) "Hotel bearbeiten" else "Bestehendes Hotel nachtragen", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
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
                label = { Text("Name des Hotels") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Creation Date Picker
            Column {
                Text("Gründungsdatum", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                OutlinedButton(
                    onClick = { showCreationDatePicker = true },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Icon(imageVector = Lucide.Calendar, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(dateFormat.format(Date(creationDateMillis)))
                }
            }

            // Last Fed Date Picker
            Column {
                Text("Zuletzt gefüttert am", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                OutlinedButton(
                    onClick = { showLastFedDatePicker = true },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Icon(imageVector = Lucide.Calendar, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(dateFormat.format(Date(lastFedDateMillis)))
                }
            }

            // Intervals
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                QuantityPicker(
                    value = feedingInterval,
                    onValueChange = { feedingInterval = it },
                    valueRange = 1f..60f,
                    step = 1f,
                    unitLabel = "Tage"
                )
                Text("Fütterungsintervall", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                
                QuantityPicker(
                    value = cleaningInterval,
                    onValueChange = { cleaningInterval = it },
                    valueRange = 1f..180f,
                    step = 1f,
                    unitLabel = "Tage"
                )
                Text("Reinigungsintervall", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val finalName = if (name.isNotBlank()) name else "Scoby Hotel vom ${dateFormat.format(Date(creationDateMillis))}"
                    if (hotelId != null && hotelState != null) {
                        val updatedHotel = hotelState!!.copy(
                            name = finalName,
                            creationDate = creationDateMillis,
                            lastFedDate = lastFedDateMillis,
                            lastCleanedDate = lastFedDateMillis,
                            feedingIntervalDays = feedingInterval.toInt(),
                            cleaningIntervalDays = cleaningInterval.toInt()
                        )
                        viewModel.updateScobyHotel(updatedHotel)
                    } else {
                        val newHotel = ScobyHotel(
                            name = finalName,
                            creationDate = creationDateMillis,
                            lastFedDate = lastFedDateMillis,
                            lastCleanedDate = lastFedDateMillis,
                            feedingIntervalDays = feedingInterval.toInt(),
                            cleaningIntervalDays = cleaningInterval.toInt()
                        )
                        viewModel.addScobyHotel(newHotel)
                    }
                    navController.popBackStack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = true,
                colors = ButtonDefaults.buttonColors(containerColor = MutedPurple)
            ) {
                Text(if (hotelId != null) "Speichern" else "Nachtragen", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showCreationDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = creationDateMillis)
        DatePickerDialog(
            onDismissRequest = { showCreationDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { creationDateMillis = it }
                    showCreationDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showCreationDatePicker = false }) { Text("Abbrechen") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showLastFedDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = lastFedDateMillis)
        DatePickerDialog(
            onDismissRequest = { showLastFedDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { lastFedDateMillis = it }
                    showLastFedDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showLastFedDatePicker = false }) { Text("Abbrechen") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
