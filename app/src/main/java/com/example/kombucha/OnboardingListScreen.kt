package com.example.kombucha

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Pencil
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Plus
import com.example.kombucha.ui.theme.MutedPurple
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun OnboardingListScreen(navController: NavController, viewModel: KombuchaViewModel) {
    val batches by viewModel.batches.collectAsState()
    val hotels by viewModel.scobyHotels.collectAsState()
    val context = LocalContext.current
    
    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    fun finishOnboarding() {
        val prefs = context.getSharedPreferences("boocha_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("has_seen_onboarding", true).apply()
        navController.navigate("dashboard") {
            popUpTo("onboarding_list") { inclusive = true }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Text(
                "Dein Inventar",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp, top = 24.dp)
            )
            
            Text(
                "Hier siehst du alles, was du bisher nachgetragen hast. Du kannst weitere hinzufügen, bestehende bearbeiten oder den Import abschließen.",
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (batches.isEmpty() && hotels.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Noch keine Einträge.",
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                    }
                }

                if (hotels.isNotEmpty()) {
                    item { Text("Scoby Hotels", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp)) }
                    items(hotels) { hotel ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { navController.navigate("retroactive_hotel?hotelId=${hotel.id}") },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(hotel.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("Erstellt am: ${dateFormat.format(Date(hotel.creationDate))}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                }
                                Icon(imageVector = Lucide.Pencil, contentDescription = "Bearbeiten", modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                if (batches.isNotEmpty()) {
                    item { Text("Ansätze", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 16.dp)) }
                    items(batches) { batch ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { navController.navigate("retroactive_batch?batchId=${batch.id}") },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(batch.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("${batch.phase} | ${batch.totalVolumeMl} ml", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                }
                                Icon(imageVector = Lucide.Pencil, contentDescription = "Bearbeiten", modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { navController.navigate("retroactive_hotel") },
                        modifier = Modifier.weight(1f).height(56.dp)
                    ) {
                        Icon(imageVector = Lucide.Plus, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Hotel", fontSize = 14.sp)
                    }
                    OutlinedButton(
                        onClick = { navController.navigate("retroactive_batch") },
                        modifier = Modifier.weight(1f).height(56.dp)
                    ) {
                        Icon(imageVector = Lucide.Plus, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ansatz", fontSize = 14.sp)
                    }
                }
                
                Button(
                    onClick = { finishOnboarding() },
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MutedPurple)
                ) {
                    Icon(imageVector = Lucide.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Fertig, ab ins Dashboard!", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
