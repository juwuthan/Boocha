package com.example.kombucha

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Wand
import com.composables.icons.lucide.Check
import com.example.kombucha.data.Batch
import com.example.kombucha.data.ScobyHotel
import com.example.kombucha.ui.theme.MutedMustard
import com.example.kombucha.ui.theme.MutedPurple
import com.example.kombucha.ui.theme.MutedSage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrewWizardScreen(navController: NavController, viewModel: KombuchaViewModel) {
    var step by remember { mutableIntStateOf(1) }
    
    val batches by viewModel.batches.collectAsState()
    val scobyHotels by viewModel.scobyHotels.collectAsState()
    
    val activeF1Batches = batches.filter { it.phase.contains("F1") }
    
    // Step 1 State
    var selectedBatch by remember { mutableStateOf<Batch?>(null) }
    var selectedHotel by remember { mutableStateOf<ScobyHotel?>(null) }
    
    var createNewBatch by remember { mutableStateOf(true) }
    var moveOldToF2 by remember { mutableStateOf(true) }
    
    // Step 2 State
    var targetNewVolume by remember { mutableFloatStateOf(1000f) }
    var starterVolume by remember { mutableFloatStateOf(100f) }
    var hotelFeedVolume by remember { mutableFloatStateOf(500f) }
    var useTeaspoons by remember { mutableStateOf(false) }
    
    LaunchedEffect(selectedBatch) {
        if (selectedBatch != null) {
            targetNewVolume = selectedBatch!!.totalVolumeMl.toFloat()
            starterVolume = targetNewVolume * 0.1f // 10% Starter-Flüssigkeit ist die goldene Regel
        }
    }
    
    val remainingForF2 = if (selectedBatch != null) (selectedBatch!!.totalVolumeMl - starterVolume) else 0f
    val requiredSweetTea = (if (createNewBatch) targetNewVolume - starterVolume else 0f) + (if (selectedHotel != null) hotelFeedVolume else 0f)

    Scaffold(
        topBar = {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(imageVector = Lucide.ArrowLeft, contentDescription = "Zurück")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(imageVector = Lucide.Wand, contentDescription = "Wizard", tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Brautag", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            }
        },
        bottomBar = {
            if (step < 4) {
                Button(
                    onClick = { step++ },
                    modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = (step == 1 && (selectedBatch != null || selectedHotel != null)) || step > 1
                ) {
                    Text("Weiter zu Schritt ${step + 1}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = {
                        // Execute DB Updates
                        if (selectedBatch != null && moveOldToF2) {
                            val updatedOldBatch = selectedBatch!!.copy(phase = "F2 (Zweitfermentation)", f2StartDate = System.currentTimeMillis())
                            viewModel.updateBatch(updatedOldBatch)
                        }
                        
                        if (createNewBatch) {
                            val sugar = (requiredSweetTea / 1000f) * 75f
                            val tea = (requiredSweetTea / 1000f) * 8f
                            
                            val newBatch = Batch(
                                name = "Batch " + java.text.SimpleDateFormat("dd.MM.", java.util.Locale.getDefault()).format(java.util.Date()),
                                totalVolumeMl = targetNewVolume.toInt(),
                                waterMl = (targetNewVolume - starterVolume).toInt(),
                                starterMl = starterVolume.toInt(),
                                sugarGrams = sugar.toInt(),
                                teaGrams = tea.toInt(),
                                phase = "F1 (Erstfermentation)",
                                startDate = System.currentTimeMillis(),
                                estimatedEndDate = System.currentTimeMillis() + (10 * 24L * 60 * 60 * 1000)
                            )
                            viewModel.addBatch(newBatch)
                        }
                        
                        if (selectedHotel != null) {
                            val updatedHotel = selectedHotel!!.copy(lastFedDate = System.currentTimeMillis())
                            viewModel.updateScobyHotel(updatedHotel)
                        }
                        
                        navController.popBackStack()
                    },
                    modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MutedSage)
                ) {
                    Text("Alles erledigt!", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.background)
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    for (i in 1..4) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .background(if (i <= step) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
                        )
                        if (i < 4) Spacer(modifier = Modifier.width(4.dp))
                    }
                }
            }

            if (step == 1) {
                item {
                    Text("Schritt 1: Die Basis", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
                    Text("Was möchtest du heute tun?", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item {
                    Text("Alten Batch ernten (Optional)", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (activeF1Batches.isEmpty()) {
                        Text("Keine F1-Batches vorhanden.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    }
                }
                
                items(activeF1Batches) { batch ->
                    val isSelected = selectedBatch == batch
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSelected) MutedSage else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                            .clickable { selectedBatch = if (isSelected) null else batch }
                            .padding(16.dp)
                    ) {
                        Text(batch.name, fontWeight = FontWeight.Bold, color = if (isSelected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground)
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Scoby Hotel füttern (Optional)", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (scobyHotels.isEmpty()) {
                        Text("Keine Scoby Hotels vorhanden.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    }
                }
                
                items(scobyHotels) { hotel ->
                    val isSelected = selectedHotel == hotel
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSelected) MutedPurple else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                            .clickable { selectedHotel = if (isSelected) null else hotel }
                            .padding(16.dp)
                    ) {
                        Text(hotel.name, fontWeight = FontWeight.Bold, color = if (isSelected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground)
                    }
                }
            }

            if (step == 2) {
                item {
                    Text("Schritt 2: Volumen & Mathe", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
                    Text("Stelle die Flüssigkeitsmengen ein.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(24.dp))
                }

                if (selectedBatch != null) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MutedSage.copy(alpha = 0.2f))) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Aus ${selectedBatch!!.name} (Gesamt: ${selectedBatch!!.totalVolumeMl}ml)", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(16.dp))
                                QuantityPicker(
                                    value = starterVolume,
                                    onValueChange = { starterVolume = it },
                                    valueRange = 0f..(selectedBatch!!.totalVolumeMl.toFloat()),
                                    step = 50f,
                                    unitLabel = "ml"
                                )
                                
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Für F2 (Abfüllen):", modifier = Modifier.weight(1f))
                                    Text("${remainingForF2.toInt()} ml", fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = moveOldToF2, onCheckedChange = { moveOldToF2 = it })
                            Text("Alten Batch nach Abschluss in F2 überführen")
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }

                item {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MutedMustard.copy(alpha = 0.2f))) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = createNewBatch, onCheckedChange = { createNewBatch = it })
                                Text("Neuen Batch ansetzen", fontWeight = FontWeight.Bold)
                            }
                            if (createNewBatch) {
                                Spacer(modifier = Modifier.height(16.dp))
                                QuantityPicker(
                                    value = targetNewVolume,
                                    onValueChange = { targetNewVolume = it },
                                    valueRange = 500f..10000f,
                                    step = 100f,
                                    unitLabel = "ml"
                                )
                                Text(
                                    text = "Benötigter süßer Tee: ${(targetNewVolume - starterVolume).coerceAtLeast(0f).toInt()} ml",
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                if (selectedHotel != null) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MutedPurple.copy(alpha = 0.2f))) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Für ${selectedHotel!!.name}", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(16.dp))
                                QuantityPicker(
                                    value = hotelFeedVolume,
                                    onValueChange = { hotelFeedVolume = it },
                                    valueRange = 100f..2000f,
                                    step = 50f,
                                    unitLabel = "ml"
                                )
                            }
                        }
                    }
                }
            }

            if (step == 3) {
                item {
                    Text("Schritt 3: Das Meister-Rezept", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
                    Text("Das ist alles, was du kochen musst.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Box(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f), RoundedCornerShape(24.dp)).padding(32.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text("Süßer Tee gesamt", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                            Text("${requiredSweetTea.toInt()} ml", fontSize = 48.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                            
                            Spacer(modifier = Modifier.height(32.dp))
                            
                            val water = requiredSweetTea
                            val sugar = (requiredSweetTea / 1000f) * 75f
                            val tea = (requiredSweetTea / 1000f) * 8f
                            
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${water.toInt()} ml", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                    Text("Wasser", fontSize = 12.sp)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${sugar.toInt()} g", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                    Text("Zucker", fontSize = 12.sp)
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable { useTeaspoons = !useTeaspoons }.padding(8.dp)
                                ) {
                                    if (useTeaspoons) {
                                        Text("${(tea / 2).toInt()} TL", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                    } else {
                                        Text("${tea.toInt()} g", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                    }
                                    Text("Tee (Tippen)", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            if (step == 4) {
                item {
                    Text("Schritt 4: Action Checkliste", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
                    Text("Arbeite diese Liste ab, um nichts zu vertauschen.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    if (selectedBatch != null) {
                        ChecklistItem("Nimm ${starterVolume.toInt()}ml Starterflüssigkeit aus ${selectedBatch!!.name}.")
                        if (moveOldToF2) {
                            ChecklistItem("Fülle die restlichen ${remainingForF2.toInt()}ml von ${selectedBatch!!.name} in Flaschen ab (F2).")
                        }
                    }
                    
                    if (selectedHotel != null) {
                        ChecklistItem("Gieße ${hotelFeedVolume.toInt()}ml abgekühlten süßen Tee in ${selectedHotel!!.name}.")
                    }
                    
                    if (createNewBatch) {
                        val newTea = (targetNewVolume - starterVolume).coerceAtLeast(0f)
                        ChecklistItem("Gieße ${newTea.toInt()}ml süßen Tee und ${starterVolume.toInt()}ml Starterflüssigkeit in das neue Gefäß.")
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun ChecklistItem(text: String) {
    var checked by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().clickable { checked = !checked }.padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Lucide.Check,
            contentDescription = null,
            tint = if (checked) MutedSage else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(text, fontSize = 16.sp, fontWeight = if (checked) FontWeight.Normal else FontWeight.Bold, color = if (checked) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onBackground)
    }
}
