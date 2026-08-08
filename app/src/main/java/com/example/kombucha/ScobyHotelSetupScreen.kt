package com.example.kombucha

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.ArrowLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.kombucha.data.ScobyHotel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScobyHotelSetupScreen(navController: NavController, viewModel: KombuchaViewModel) {
    var hotelName by remember { mutableStateOf("Neues Scoby Hotel") }
    var feedingInterval by remember { mutableFloatStateOf(45f) }
    var cleaningInterval by remember { mutableFloatStateOf(120f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scoby Hotel anlegen", fontWeight = FontWeight.Bold, fontSize = 24.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Lucide.ArrowLeft, contentDescription = "Zurück")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))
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
                    Text("Hotel Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    
                    OutlinedTextField(
                        value = hotelName,
                        onValueChange = { hotelName = it },
                        label = { Text("Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    )
                    
                    Text("Fütterungs-Intervall", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    QuantityPicker(
                        value = feedingInterval,
                        onValueChange = { feedingInterval = it },
                        valueRange = 1f..365f,
                        step = 1f,
                        unitLabel = "Tage"
                    )
                    
                    Text("Säuberungs-Intervall", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    QuantityPicker(
                        value = cleaningInterval,
                        onValueChange = { cleaningInterval = it },
                        valueRange = 1f..730f,
                        step = 1f,
                        unitLabel = "Tage"
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val finalName = if (hotelName.isNotBlank()) hotelName else "Scoby Hotel vom " + java.text.SimpleDateFormat("dd.MM.", java.util.Locale.getDefault()).format(java.util.Date())
                    val hotel = ScobyHotel(
                        name = finalName,
                        creationDate = System.currentTimeMillis(),
                        lastFedDate = System.currentTimeMillis(),
                        lastCleanedDate = System.currentTimeMillis(),
                        feedingIntervalDays = feedingInterval.toInt(),
                        cleaningIntervalDays = cleaningInterval.toInt()
                    )
                    viewModel.addScobyHotel(hotel)
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth().height(64.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Text("Scoby Hotel anlegen", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
