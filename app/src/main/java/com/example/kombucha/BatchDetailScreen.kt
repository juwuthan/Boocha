package com.example.kombucha

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.kombucha.data.Batch
import com.example.kombucha.data.PhMeasurement
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchDetailScreen(navController: NavController, viewModel: KombuchaViewModel, batchId: Int) {
    val batch by viewModel.getBatchById(batchId).collectAsState(initial = null)
    val phMeasurements by viewModel.getPhMeasurementsForBatch(batchId).collectAsState(initial = emptyList())
    
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (batch == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val currentBatch = batch!!

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentBatch.name, fontWeight = FontWeight.Bold, fontSize = 24.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Lucide.ArrowLeft, contentDescription = "Zurück")
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("retroactive_batch?batchId=${currentBatch.id}") }) {
                        Icon(imageVector = Lucide.Pencil, contentDescription = "Bearbeiten", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(imageVector = Lucide.Trash2, contentDescription = "Löschen", tint = MaterialTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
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
                    Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Fermentations-Fortschritt", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Phase: ${currentBatch.phase}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                        
                        val isF1 = currentBatch.phase.contains("F1")
                        val startTime = if (isF1) currentBatch.startDate else (currentBatch.f2StartDate ?: currentBatch.startDate)
                        val targetDays = if (isF1) 10 else 3
                        
                        TimelineViewGrid(startDate = startTime, targetDays = targetDays)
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
                        Text("pH-Tagebuch", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        
                        var phInputText by remember { mutableStateOf("") }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = phInputText,
                                onValueChange = { phInputText = it },
                                label = { Text("pH-Wert") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            Button(
                                onClick = {
                                    val value = phInputText.toFloatOrNull()
                                    if (value != null) {
                                        viewModel.addPhMeasurement(
                                            PhMeasurement(
                                                batchId = currentBatch.id,
                                                phValue = value,
                                                timestamp = System.currentTimeMillis()
                                            )
                                        )
                                        phInputText = ""
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.height(56.dp),
                                elevation = ButtonDefaults.buttonElevation(0.dp)
                            ) {
                                Text("Messung eintragen")
                            }
                        }
                        
                        if (phMeasurements.isNotEmpty()) {
                            if (phMeasurements.size >= 2) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Verlauf", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                PhLineChart(
                                    measurements = phMeasurements,
                                    modifier = Modifier.fillMaxWidth().height(150.dp),
                                    lineColor = MaterialTheme.colorScheme.primary
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                phMeasurements.asReversed().forEach { measurement ->
                                    val dateStr = SimpleDateFormat("dd.MM. HH:mm", Locale.getDefault()).format(Date(measurement.timestamp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(text = "$dateStr Uhr", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), style = MaterialTheme.typography.bodyLarge)
                                        Text(text = "pH ${measurement.phValue}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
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
                    Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Flavor (Zweitfermentation)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        var flavorText by remember { mutableStateOf(currentBatch.flavorNotes ?: "") }
                        OutlinedTextField(
                            value = flavorText,
                            onValueChange = { 
                                flavorText = it
                                viewModel.updateBatch(currentBatch.copy(flavorNotes = it))
                            },
                            label = { Text("Früchte, Saft, etc.") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
            }

            item {
                if (currentBatch.phase.contains("F1")) {
                    Button(
                        onClick = {
                            val updated = currentBatch.copy(
                                phase = "F2 (Zweitfermentation)",
                                f2StartDate = System.currentTimeMillis(),
                                estimatedEndDate = System.currentTimeMillis() + (3L * 24 * 60 * 60 * 1000)
                            )
                            viewModel.updateBatch(updated)
                        },
                        modifier = Modifier.fillMaxWidth().height(64.dp),
                        shape = RoundedCornerShape(20.dp),
                        elevation = ButtonDefaults.buttonElevation(0.dp)
                    ) {
                        Text("F2 Starten", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                } else if (currentBatch.phase.contains("F2")) {
                    var showFeedbackDialog by remember { mutableStateOf(false) }
                    Button(
                        onClick = { showFeedbackDialog = true },
                        modifier = Modifier.fillMaxWidth().height(64.dp),
                        shape = RoundedCornerShape(20.dp),
                        elevation = ButtonDefaults.buttonElevation(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("Batch abschließen (Done)", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    
                    if (showFeedbackDialog) {
                        AlertDialog(
                            onDismissRequest = { showFeedbackDialog = false },
                            title = { Text("Feedback", fontWeight = FontWeight.Bold) },
                            text = { Text("War der Kombucha sprudelig genug?", style = MaterialTheme.typography.bodyLarge) },
                            confirmButton = {
                                Button(onClick = {
                                    viewModel.updateBatch(currentBatch.copy(phase = "DONE", isFizzy = true))
                                    showFeedbackDialog = false
                                    navController.popBackStack()
                                }, elevation = ButtonDefaults.buttonElevation(0.dp)) { Text("Ja, perfekt") }
                            },
                            dismissButton = {
                                TextButton(onClick = {
                                    viewModel.updateBatch(currentBatch.copy(phase = "DONE", isFizzy = false))
                                    showFeedbackDialog = false
                                    navController.popBackStack()
                                }) { Text("Nein, zu wenig") }
                            }
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
    
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Batch löschen?", fontWeight = FontWeight.Bold) },
            text = { Text("Bist du sicher, dass du diesen Batch löschen möchtest?", style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteBatch(currentBatch)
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

@Composable
fun PhLineChart(measurements: List<PhMeasurement>, modifier: Modifier = Modifier, lineColor: Color) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        
        val maxPh = measurements.maxOf { it.phValue }.coerceAtLeast(1f)
        val minPh = measurements.minOf { it.phValue }.coerceAtMost(maxPh - 0.1f)
        val phRange = maxPh - minPh
        
        val startTime = measurements.first().timestamp
        val endTime = measurements.last().timestamp
        val timeRange = (endTime - startTime).coerceAtLeast(1L).toFloat()
        
        val path = Path()
        val points = mutableListOf<Offset>()
        
        measurements.forEachIndexed { index, m ->
            val x = if (timeRange > 0) ((m.timestamp - startTime).toFloat() / timeRange) * width else width / 2f
            // Invert y so higher pH is higher up visually (or lower pH is lower down)
            val y = height - (((m.phValue - minPh) / phRange) * height)
            
            points.add(Offset(x, y))
        }
        
        if (points.isNotEmpty()) {
            path.moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) {
                // simple straight lines, could be bezier but straight is fine for pH
                val prev = points[i - 1]
                val current = points[i]
                
                // create a smooth bezier curve between points
                val controlPoint1 = Offset((prev.x + current.x) / 2f, prev.y)
                val controlPoint2 = Offset((prev.x + current.x) / 2f, current.y)
                
                path.cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, current.x, current.y)
            }
            
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )
            
            // Draw points
            points.forEach { pt ->
                drawCircle(
                    color = lineColor,
                    radius = 6.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.dp.toPx(),
                    center = pt
                )
            }
        }
    }
}
