package com.example.kombucha

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Droplet
import com.composables.icons.lucide.FlaskConical
import com.composables.icons.lucide.Leaf
import com.composables.icons.lucide.Minus
import com.composables.icons.lucide.Plus
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.background
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.kombucha.data.Batch
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.TextRange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(navController: NavController, viewModel: KombuchaViewModel) {
    var volume by remember { mutableFloatStateOf(1000f) }
    var batchName by remember { mutableStateOf("Mein Batch") }
    var useTeaspoons by remember { mutableStateOf(false) }

    val volumeInt = volume.toInt()
    // Basierend auf 1L: 900ml Wasser, 100ml Starter, 75g Zucker, 6.5g Tee
    val water = (volumeInt * 0.9f).toInt()
    val starter = (volumeInt * 0.1f).toInt()
    val sugar = (volumeInt / 1000f) * 75f
    val teaGrams = (volumeInt / 1000f) * 6.5f

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Neuen Batch starten", fontWeight = FontWeight.Bold, fontSize = 24.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Lucide.ArrowLeft, contentDescription = "Zurück")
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
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Text("Batch Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        
                        OutlinedTextField(
                            value = batchName,
                            onValueChange = { batchName = it },
                            label = { Text("Name des Batches") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        )

                        QuantityPicker(
                            value = volume,
                            onValueChange = { volume = it },
                            valueRange = 100f..10000f,
                            step = 100f,
                            unitLabel = "ml"
                        )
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
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("Rezept", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        AnimatedRecipeRow(label = "Wasser", value = water, suffix = " ml")
                        AnimatedRecipeRow(label = "Starterflüssigkeit", value = starter, suffix = " ml")
                        AnimatedRecipeRow(label = "Zucker", value = sugar.toInt(), suffix = " g")
                        
                        val modifier = Modifier.fillMaxWidth().clickable { useTeaspoons = !useTeaspoons }.padding(vertical = 8.dp)
                        Row(
                            modifier = modifier,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Schwarztee (Tippen für TL)", style = MaterialTheme.typography.bodyLarge)
                            if (useTeaspoons) {
                                AnimatedNumberText(value = (teaGrams / 2).toInt(), suffix = " TL")
                            } else {
                                AnimatedNumberText(value = teaGrams.toInt(), suffix = " g")
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val finalName = if (batchName.isNotBlank()) batchName else "Ansatz vom " + java.text.SimpleDateFormat("dd.MM.", java.util.Locale.getDefault()).format(java.util.Date())
                        val newBatch = Batch(
                            name = finalName,
                            totalVolumeMl = volumeInt,
                            waterMl = water,
                            starterMl = starter,
                            sugarGrams = sugar.toInt(),
                            teaGrams = teaGrams.toInt(),
                            phase = "F1 (Erstfermentation)",
                            startDate = System.currentTimeMillis(),
                            estimatedEndDate = System.currentTimeMillis() + (10L * 24 * 60 * 60 * 1000)
                        )
                        viewModel.addBatch(newBatch)
                        navController.popBackStack()
                    },
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    shape = RoundedCornerShape(20.dp),
                    elevation = ButtonDefaults.buttonElevation(0.dp)
                ) {
                    Text("Batch starten", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun AnimatedRecipeRow(label: String, value: Int, suffix: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        AnimatedNumberText(value = value, suffix = suffix)
    }
}

@Composable
fun AnimatedNumberText(value: Int, suffix: String) {
    AnimatedContent(
        targetState = value,
        transitionSpec = {
            if (targetState > initialState) {
                slideInVertically { height -> height } + fadeIn() togetherWith
                        slideOutVertically { height -> -height } + fadeOut()
            } else {
                slideInVertically { height -> -height } + fadeIn() togetherWith
                        slideOutVertically { height -> height } + fadeOut()
            }.using(SizeTransform(clip = false))
        }, label = "AnimatedNumber"
    ) { targetCount ->
        Text(
            text = "$targetCount$suffix",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
