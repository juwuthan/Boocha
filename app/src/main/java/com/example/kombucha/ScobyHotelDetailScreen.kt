package com.example.kombucha

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Trash2
import com.composables.icons.lucide.Pencil
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.kombucha.data.ScobyFeedingEvent
import com.example.kombucha.data.ScobyHotel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScobyHotelDetailScreen(navController: NavController, viewModel: KombuchaViewModel, hotelId: Int) {
    val hotel by viewModel.getScobyHotelById(hotelId).collectAsState(initial = null)
    val feedingEvents by viewModel.getFeedingEventsForHotel(hotelId).collectAsState(initial = emptyList())
    
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showFeedingDialog by remember { mutableStateOf(false) }
    var showCleaningDialog by remember { mutableStateOf(false) }

    if (hotel == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val currentHotel = hotel!!

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentHotel.name, fontWeight = FontWeight.Bold, fontSize = 24.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Lucide.ArrowLeft, contentDescription = "Zurück")
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("retroactive_hotel?hotelId=${currentHotel.id}") }) {
                        Icon(imageVector = Lucide.Pencil, contentDescription = "Bearbeiten", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(imageVector = Lucide.Trash2, contentDescription = "Löschen", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(0.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        Text("Säuberung", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        
                        val elapsedCleaning = System.currentTimeMillis() - currentHotel.lastCleanedDate
                        val elapsedCleaningDays = (elapsedCleaning / (1000 * 60 * 60 * 24)).toInt()
                        val cleaningDaysLeft = currentHotel.cleaningIntervalDays - elapsedCleaningDays
                        
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (cleaningDaysLeft < 0) "Überfällig!" else cleaningDaysLeft.toString(),
                                fontSize = 80.sp,
                                lineHeight = 80.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (cleaningDaysLeft < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (cleaningDaysLeft < 0) "Zeit zum Säubern!" else "Tage verbleibend",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                        
                        Button(
                            onClick = { showCleaningDialog = true },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            elevation = ButtonDefaults.buttonElevation(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Text("Jetzt säubern", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(0.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        Text("Fütterung & Historie", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        
                        val elapsedFed = System.currentTimeMillis() - currentHotel.lastFedDate
                        val elapsedFedDays = (elapsedFed / (1000 * 60 * 60 * 24)).toInt()
                        Text("Zuletzt gefüttert vor $elapsedFedDays Tagen.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                        
                        Button(
                            onClick = { showFeedingDialog = true },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            elevation = ButtonDefaults.buttonElevation(0.dp)
                        ) {
                            Text("Jetzt füttern", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        
                        if (feedingEvents.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Statistik", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            
                            val maxVolume = feedingEvents.maxOf { it.volumeMl }.coerceAtLeast(1)
                            
                            // Simple bar chart list
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                feedingEvents.asReversed().forEach { event ->
                                    val dateStr = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(event.timestamp))
                                    val fraction = event.volumeMl.toFloat() / maxVolume.toFloat()
                                    
                                    Column {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(dateStr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                                            Text("${event.volumeMl} ml", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(fraction)
                                                .height(12.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showFeedingDialog) {
        var feedingVolume by remember { mutableStateOf("500") }
        var useTeaspoons by remember { mutableStateOf(false) }
        
        val volume = feedingVolume.toFloatOrNull() ?: 0f
        val sugar = (volume / 1000f) * 75f
        val teaGrams = (volume / 1000f) * 6.5f

        AlertDialog(
            onDismissRequest = { showFeedingDialog = false },
            title = { Text("Scoby Hotel füttern", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        "500ml ist ein guter Standard-Refresh. Füge zimmerwarmen, süßen Tee hinzu, um die Nährstoffe aufzufrischen.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = feedingVolume,
                        onValueChange = { feedingVolume = it },
                        label = { Text("Menge (ml)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    )
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Dafür brauchst du ca.:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            RecipeRow(label = "Wasser", value = "${volume.toInt()} ml")
                            RecipeRow(label = "Zucker", value = "${sugar.toInt()} g")
                            val teaDisplay = if (useTeaspoons) "${(teaGrams / 2).toInt()} TL" else "${teaGrams.toInt()} g"
                            RecipeRow(
                                label = "Schwarztee (Tippen für TL)", 
                                value = teaDisplay,
                                onClick = { useTeaspoons = !useTeaspoons }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val now = System.currentTimeMillis()
                    viewModel.updateScobyHotel(currentHotel.copy(lastFedDate = now))
                    viewModel.addScobyFeedingEvent(ScobyFeedingEvent(hotelId = currentHotel.id, timestamp = now, volumeMl = volume.toInt()))
                    showFeedingDialog = false
                }, elevation = ButtonDefaults.buttonElevation(0.dp)) { Text("Gefüttert") }
            },
            dismissButton = {
                TextButton(onClick = { showFeedingDialog = false }) { Text("Abbrechen") }
            }
        )
    }

    if (showCleaningDialog) {
        AlertDialog(
            onDismissRequest = { showCleaningDialog = false },
            title = { Text("Hotel säubern", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("1. Nimm die SCOBYs vorsichtig heraus.", style = MaterialTheme.typography.bodyLarge)
                    Text("2. Behalte ca. 20% der alten Flüssigkeit als starken Starter.", style = MaterialTheme.typography.bodyLarge)
                    Text("3. Entferne die braunen Hefe-Schlieren am Boden.", style = MaterialTheme.typography.bodyLarge)
                    Text("4. Reinige das Glas gründlich (ohne Spülmittel-Reste!).", style = MaterialTheme.typography.bodyLarge)
                    Text("5. Fülle es mit Starter, SCOBYs und frischem süßem Tee auf.", style = MaterialTheme.typography.bodyLarge)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val now = System.currentTimeMillis()
                    viewModel.updateScobyHotel(currentHotel.copy(lastCleanedDate = now, lastFedDate = now))
                    showCleaningDialog = false
                }, elevation = ButtonDefaults.buttonElevation(0.dp)) { Text("Gesäubert") }
            },
            dismissButton = {
                TextButton(onClick = { showCleaningDialog = false }) { Text("Abbrechen") }
            }
        )
    }
    
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hotel löschen?", fontWeight = FontWeight.Bold) },
            text = { Text("Bist du sicher, dass du dieses Scoby Hotel löschen möchtest?", style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteScobyHotel(currentHotel)
                    showDeleteConfirm = false
                    navController.popBackStack()
                }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { 
                    Text("Löschen") 
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Abbrechen") }
            }
        )
    }
}
