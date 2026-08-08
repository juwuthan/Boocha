package com.example.kombucha

import com.example.kombucha.data.Batch
import com.example.kombucha.data.ScobyHotel
import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Plus
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import android.content.Intent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kombucha.ui.theme.KombuchaTheme
import com.example.kombucha.ui.theme.MutedPurple
import com.example.kombucha.ui.theme.MutedSage
import com.example.kombucha.ui.theme.MutedMustard
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale
import com.composables.icons.lucide.ChevronLeft
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Wand
import com.composables.icons.lucide.Settings
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectHorizontalDragGestures

enum class DashboardTab { HOME, CALENDAR }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val prefs = getSharedPreferences("boocha_prefs", Context.MODE_PRIVATE)
        val hasSeenOnboarding = prefs.getBoolean("has_seen_onboarding", false)

        setContent {
            KombuchaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    KombuchaApp(hasSeenOnboarding)
                }
            }
        }
    }
}

@Composable
fun KombuchaApp(hasSeenOnboarding: Boolean) {
    val navController = rememberNavController()
    val viewModel: KombuchaViewModel = viewModel()
    val startDest = if (hasSeenOnboarding) "dashboard" else "onboarding"

    NavHost(navController = navController, startDestination = startDest) {
        composable("onboarding") {
            OnboardingScreen(navController = navController)
        }
        composable("onboarding_list") {
            OnboardingListScreen(navController = navController, viewModel = viewModel)
        }
        composable("dashboard") {
            DashboardScreen(navController = navController, viewModel = viewModel)
        }
        composable("calculator") {
            CalculatorScreen(navController = navController, viewModel = viewModel)
        }
        composable("batch_detail/{batchId}") { backStackEntry ->
            val batchId = backStackEntry.arguments?.getString("batchId")?.toIntOrNull()
            if (batchId != null) {
                BatchDetailScreen(navController = navController, viewModel = viewModel, batchId = batchId)
            }
        }
        composable("scoby_setup") {
            ScobyHotelSetupScreen(navController = navController, viewModel = viewModel)
        }
        composable("scoby_detail/{hotelId}") { backStackEntry ->
            val hotelId = backStackEntry.arguments?.getString("hotelId")?.toIntOrNull()
            if (hotelId != null) {
                ScobyHotelDetailScreen(navController = navController, viewModel = viewModel, hotelId = hotelId)
            }
        }
        composable("brew_wizard") {
            BrewWizardScreen(navController = navController, viewModel = viewModel)
        }
        composable("retroactive_hotel?hotelId={hotelId}") { backStackEntry ->
            val hotelId = backStackEntry.arguments?.getString("hotelId")?.toIntOrNull()
            RetroactiveHotelScreen(navController = navController, viewModel = viewModel, hotelId = hotelId)
        }
        composable("retroactive_batch?batchId={batchId}") { backStackEntry ->
            val batchId = backStackEntry.arguments?.getString("batchId")?.toIntOrNull()
            RetroactiveBatchScreen(navController = navController, viewModel = viewModel, batchId = batchId)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, viewModel: KombuchaViewModel) {
    val batches by viewModel.batches.collectAsState()
    val scobyHotels by viewModel.scobyHotels.collectAsState()
    var showFabMenu by remember { mutableStateOf(false) }
    var currentTab by remember { mutableStateOf(DashboardTab.HOME) }
    
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showClearDbConfirmDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch(Dispatchers.IO) {
                com.example.kombucha.data.KombuchaDatabase.getDatabase(context).close()
                val dbFile = context.getDatabasePath("kombucha_database")
                if (dbFile.exists()) {
                    context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                        dbFile.inputStream().use { inputStream ->
                            inputStream.copyTo(outputStream)
                        }
                    }
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch(Dispatchers.IO) {
                com.example.kombucha.data.KombuchaDatabase.getDatabase(context).close()
                val dbFile = context.getDatabasePath("kombucha_database")
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    dbFile.outputStream().use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                
                val packageManager = context.packageManager
                val intent = packageManager.getLaunchIntentForPackage(context.packageName)
                val componentName = intent?.component
                val mainIntent = Intent.makeRestartActivityTask(componentName)
                context.startActivity(mainIntent)
                Runtime.getRuntime().exit(0)
            }
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Toggle Pills
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val isHome = currentTab == DashboardTab.HOME
                    Box(
                        modifier = Modifier
                            .clickable { currentTab = DashboardTab.HOME }
                            .background(
                                color = if (isHome) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.background,
                                shape = RoundedCornerShape(24.dp)
                            )
                            .border(1.dp, if (!isHome) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f) else MaterialTheme.colorScheme.onBackground, RoundedCornerShape(24.dp))
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Text(
                            "Home",
                            fontWeight = FontWeight.Bold,
                            color = if (isHome) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clickable { currentTab = DashboardTab.CALENDAR }
                            .background(
                                color = if (!isHome) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.background,
                                shape = RoundedCornerShape(24.dp)
                            )
                            .border(1.dp, if (isHome) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f) else MaterialTheme.colorScheme.onBackground, RoundedCornerShape(24.dp))
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Text(
                            "Calendar",
                            fontWeight = FontWeight.Bold,
                            color = if (!isHome) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                
                // FAB & Settings
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
                    ) {
                        Icon(imageVector = Lucide.Settings, contentDescription = "Einstellungen", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    
                    IconButton(
                        onClick = { showFabMenu = true },
                        modifier = Modifier
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                    ) {
                        Icon(imageVector = Lucide.Plus, contentDescription = "Hinzufügen", tint = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (currentTab == DashboardTab.HOME) {
                HomeView(navController, batches, scobyHotels)
            } else {
                CalendarView(navController, batches, scobyHotels)
            }
        }
    }
    
    if (showFabMenu) {
        AlertDialog(
            onDismissRequest = { showFabMenu = false },
            title = { Text("Was möchtest du anlegen?", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = {
                        showFabMenu = false
                        navController.navigate("brew_wizard")
                    }, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = MutedPurple)) {
                        Icon(imageVector = Lucide.Wand, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Brautag", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(onClick = {
                        showFabMenu = false
                        navController.navigate("calculator")
                    }, modifier = Modifier.fillMaxWidth().height(56.dp), elevation = ButtonDefaults.buttonElevation(0.dp)) {
                        Text("Neuen Batch starten", fontSize = 16.sp)
                    }
                    OutlinedButton(onClick = {
                        showFabMenu = false
                        navController.navigate("scoby_setup")
                    }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        Text("Neues Scoby Hotel", fontSize = 16.sp)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showFabMenu = false }) { Text("Abbrechen") }
            }
        )
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Einstellungen", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Nachtragen", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    
                    OutlinedButton(onClick = {
                        showSettingsDialog = false
                        navController.navigate("retroactive_hotel")
                    }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("Bestehendes Hotel nachtragen", fontSize = 14.sp)
                    }
                    
                    OutlinedButton(onClick = {
                        showSettingsDialog = false
                        navController.navigate("retroactive_batch")
                    }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("Bestehenden Ansatz nachtragen", fontSize = 14.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Datenbank", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    
                    Button(onClick = {
                        showSettingsDialog = false
                        exportLauncher.launch("boocha_backup.db")
                    }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        Text("Backup exportieren", fontSize = 16.sp)
                    }
                    
                    OutlinedButton(onClick = {
                        showSettingsDialog = false
                        importLauncher.launch(arrayOf("*/*"))
                    }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        Text("Backup importieren", fontSize = 16.sp)
                    }
                    
                    Text(
                        "Achtung: Beim Importieren wird die aktuelle Datenbank komplett überschrieben und die App startet neu.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Button(
                        onClick = { 
                            showSettingsDialog = false
                            showClearDbConfirmDialog = true 
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Datenbank leeren (Reset)", fontSize = 16.sp)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) { Text("Schließen") }
            }
        )
    }
    
    if (showClearDbConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearDbConfirmDialog = false },
            title = { Text("Datenbank wirklich leeren?", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error) },
            text = { Text("Bist du dir sicher? Alle deine Daten werden unwiderruflich gelöscht. Die App wird danach zurückgesetzt und neu gestartet.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearDatabase()
                        
                        val prefs = context.getSharedPreferences("boocha_prefs", Context.MODE_PRIVATE)
                        prefs.edit().putBoolean("has_seen_onboarding", false).commit()
                        
                        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                        intent?.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        context.startActivity(intent)
                        Runtime.getRuntime().exit(0)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Ja, alles löschen", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDbConfirmDialog = false }) { Text("Abbrechen") }
            }
        )
    }
}@Composable
fun StatBox(modifier: Modifier = Modifier, title: String, value: String) {
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
        }
    }
}

@Composable
fun HomeView(navController: NavController, batches: List<Batch>, scobyHotels: List<ScobyHotel>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            val cal = Calendar.getInstance()
            val monthFormatter = SimpleDateFormat("MMMM yyyy", Locale.GERMAN)
            val monthYearStr = monthFormatter.format(cal.time)
            val dayOfMonthStr = cal.get(Calendar.DAY_OF_MONTH).toString()
            
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                Text(
                    text = "${dayOfMonthStr}. ${monthYearStr}",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(24.dp))
                
                // Stats Row
                val activeCount = batches.count { it.phase != "DONE" }
                val hotelCount = scobyHotels.size
                val totalCount = activeCount + hotelCount
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatBox(modifier = Modifier.weight(1f), title = "Aktive", value = activeCount.toString())
                    StatBox(modifier = Modifier.weight(1f), title = "Hotels", value = hotelCount.toString())
                    StatBox(modifier = Modifier.weight(1f), title = "Gesamt", value = totalCount.toString())
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Heute zu tun", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
        }

        // Today's Tasks
        val overdueHotels = scobyHotels.filter { 
            val elapsedFedDays = ((System.currentTimeMillis() - it.lastFedDate) / (1000 * 60 * 60 * 24)).toInt()
            (it.feedingIntervalDays - elapsedFedDays) <= 0 
        }
        val overdueBatches = batches.filter { it.phase != "DONE" }.filter {
            val isF1 = it.phase.contains("F1")
            val startTime = if (isF1) it.startDate else (it.f2StartDate ?: it.startDate)
            val targetDays = if (isF1) 10 else 3
            val elapsedDays = ((System.currentTimeMillis() - startTime) / (1000 * 60 * 60 * 24)).toInt()
            (targetDays - elapsedDays) <= 0
        }

        if (overdueHotels.isEmpty() && overdueBatches.isEmpty()) {
            item {
                Text("Keine Aufgaben für heute! Lehne dich zurück.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
            }
        }

        items(overdueHotels) { hotel ->
            PastelCard(
                backgroundColor = MutedPurple,
                leftText = "!",
                leftSubtext = "Tage",
                title = hotel.name,
                tag1 = "Scoby Hotel",
                tag2 = "Überfällig",
                onClick = { navController.navigate("scoby_detail/${hotel.id}") }
            )
        }

        items(overdueBatches) { batch ->
            val isF1 = batch.phase.contains("F1")
            val bgColor = if (isF1) MutedSage else MutedMustard
            PastelCard(
                backgroundColor = bgColor,
                leftText = "!",
                leftSubtext = "Tage",
                title = batch.name,
                tag1 = if (isF1) "F1" else "F2",
                tag2 = "Fertig!",
                onClick = { navController.navigate("batch_detail/${batch.id}") }
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Alle laufenden Ansätze", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        }

        // All active items that are not overdue
        val activeHotels = scobyHotels.filter { !overdueHotels.contains(it) }
        val activeFilteredBatches = batches.filter { it.phase != "DONE" && !overdueBatches.contains(it) }

        if (activeHotels.isEmpty() && activeFilteredBatches.isEmpty()) {
            item {
                Text("Keine weiteren aktiven Ansätze.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
            }
        }

        items(activeHotels) { hotel ->
            val elapsedFedDays = ((System.currentTimeMillis() - hotel.lastFedDate) / (1000 * 60 * 60 * 24)).toInt()
            val feedingDaysLeft = hotel.feedingIntervalDays - elapsedFedDays
            PastelCard(
                backgroundColor = MutedPurple,
                leftText = feedingDaysLeft.toString(),
                leftSubtext = "Tage",
                title = hotel.name,
                tag1 = "Scoby Hotel",
                tag2 = "Aktiv",
                onClick = { navController.navigate("scoby_detail/${hotel.id}") }
            )
        }

        items(activeFilteredBatches) { batch ->
            val isF1 = batch.phase.contains("F1")
            val bgColor = if (isF1) MutedSage else MutedMustard
            val startTime = if (isF1) batch.startDate else (batch.f2StartDate ?: batch.startDate)
            val targetDays = if (isF1) 10 else 3
            val elapsedDays = ((System.currentTimeMillis() - startTime) / (1000 * 60 * 60 * 24)).toInt()
            val daysLeft = targetDays - elapsedDays

            PastelCard(
                backgroundColor = bgColor,
                leftText = daysLeft.toString(),
                leftSubtext = "Tage",
                title = batch.name,
                tag1 = if (isF1) "F1" else "F2",
                tag2 = "Läuft",
                onClick = { navController.navigate("batch_detail/${batch.id}") }
            )
        }
        
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun CalendarView(navController: NavController, batches: List<Batch>, scobyHotels: List<ScobyHotel>) {
    var monthOffset by remember { mutableStateOf(0) }
    
    val cal = Calendar.getInstance()
    cal.add(Calendar.MONTH, monthOffset)
    
    val todayCal = Calendar.getInstance()
    val isCurrentMonth = todayCal.get(Calendar.MONTH) == cal.get(Calendar.MONTH) && todayCal.get(Calendar.YEAR) == cal.get(Calendar.YEAR)
    val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)
    
    var selectedDay by remember(monthOffset) { mutableStateOf<Int?>(if (isCurrentMonth) todayDay else 1) }
    
    val monthFormatter = SimpleDateFormat("MMMM yyyy", Locale.GERMAN)
    val monthYearStr = monthFormatter.format(cal.time).uppercase()
    
    val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    cal.set(Calendar.DAY_OF_MONTH, 1)
    
    var startDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY
    if (startDayOfWeek < 0) startDayOfWeek += 7 // Make Monday 0, Sunday 6
    
    val daysList = mutableListOf<Int?>()
    for (i in 0 until startDayOfWeek) daysList.add(null)
    for (i in 1..maxDays) daysList.add(i)
    while (daysList.size % 7 != 0) daysList.add(null)
    
    // Map dates to events
    val eventsMap = mutableMapOf<Int, androidx.compose.ui.graphics.Color>()
    val currentMonth = cal.get(Calendar.MONTH)
    val currentYear = cal.get(Calendar.YEAR)
    
    val tasksForDay = mutableListOf<@Composable () -> Unit>()
    
    scobyHotels.forEach { hotel ->
        val nextFeed = hotel.lastFedDate + (hotel.feedingIntervalDays * 24L * 60 * 60 * 1000)
        val eventCal = Calendar.getInstance().apply { timeInMillis = nextFeed }
        if (eventCal.get(Calendar.MONTH) == currentMonth && eventCal.get(Calendar.YEAR) == currentYear) {
            val eventDay = eventCal.get(Calendar.DAY_OF_MONTH)
            eventsMap[eventDay] = MutedPurple
            
            if (selectedDay == null || eventDay == selectedDay) {
                tasksForDay.add {
                    PastelCard(
                        backgroundColor = MutedPurple,
                        leftText = eventDay.toString(),
                        leftSubtext = "Tag",
                        title = hotel.name,
                        tag1 = "Geplant",
                        tag2 = "Füttern",
                        onClick = { navController.navigate("scoby_detail/${hotel.id}") }
                    )
                }
            }
        }
    }
    
    val activeBatches = batches.filter { it.phase != "DONE" }
    activeBatches.forEach { batch ->
        val isF1 = batch.phase.contains("F1")
        val bgColor = if (isF1) MutedSage else MutedMustard
        val startTime = if (isF1) batch.startDate else (batch.f2StartDate ?: batch.startDate)
        val targetDays = if (isF1) 10 else 3
        val nextAction = startTime + (targetDays * 24L * 60 * 60 * 1000)
        
        val eventCal = Calendar.getInstance().apply { timeInMillis = nextAction }
        if (eventCal.get(Calendar.MONTH) == currentMonth && eventCal.get(Calendar.YEAR) == currentYear) {
            val eventDay = eventCal.get(Calendar.DAY_OF_MONTH)
            eventsMap[eventDay] = bgColor
            
            if (selectedDay == null || eventDay == selectedDay) {
                tasksForDay.add {
                    PastelCard(
                        backgroundColor = bgColor,
                        leftText = eventDay.toString(),
                        leftSubtext = "Tag",
                        title = batch.name,
                        tag1 = "Geplant",
                        tag2 = "Ernten",
                        onClick = { navController.navigate("batch_detail/${batch.id}") }
                    )
                }
            }
        }
    }
    
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val isCollapsed = listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 50

    var dragOffset by remember { mutableStateOf(0f) }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth()
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (dragOffset > 100f) monthOffset--
                            else if (dragOffset < -100f) monthOffset++
                            dragOffset = 0f
                        }
                    ) { change, dragAmount -> 
                        change.consume()
                        dragOffset += dragAmount
                    }
                }
            ) {
                // Header with arrows
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp, top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { monthOffset-- }) {
                        Icon(imageVector = Lucide.ChevronLeft, contentDescription = "Zurück", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    Text(monthYearStr, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
                    IconButton(onClick = { monthOffset++ }) {
                        Icon(imageVector = Lucide.ChevronRight, contentDescription = "Vor", tint = MaterialTheme.colorScheme.onBackground)
                    }
                }
                
                // Weekday Headers
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    val weekdays = listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So")
                    weekdays.forEach { day ->
                        Text(day, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                
                // Calendar Grid
                val rows = daysList.size / 7
                val selectedRow = if (selectedDay != null) daysList.indexOf(selectedDay) / 7 else 0
                val startRow = if (isCollapsed && selectedDay != null) selectedRow else 0
                val endRow = if (isCollapsed && selectedDay != null) selectedRow else rows - 1
                
                for (row in startRow..endRow) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        for (col in 0 until 7) {
                            val day = daysList[row * 7 + col]
                            Box(modifier = Modifier.weight(1f).aspectRatio(1f).padding(4.dp).clickable { if (day != null) selectedDay = if (selectedDay == day) null else day }, contentAlignment = Alignment.Center) {
                                if (day != null) {
                                    val isToday = isCurrentMonth && day == todayDay
                                    val isSelected = day == selectedDay
                                    val eventColor = eventsMap[day]
                                    
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .border(if (isSelected) 3.dp else 0.dp, if (isSelected) MaterialTheme.colorScheme.onBackground else androidx.compose.ui.graphics.Color.Transparent, androidx.compose.foundation.shape.CircleShape)
                                            .background(
                                                color = eventColor ?: if (isToday) MaterialTheme.colorScheme.onBackground.copy(alpha=0.8f) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f),
                                                shape = androidx.compose.foundation.shape.CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = day.toString(),
                                            fontWeight = FontWeight.Bold,
                                            color = if (eventColor != null || isToday) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        // List tasks for this day below calendar
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (selectedDay != null) "Aufgaben am ${selectedDay}. ${monthYearStr}" else "Aufgaben", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (tasksForDay.isEmpty()) {
            item {
                Text("Keine Aufgaben für diesen Tag.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
            }
        } else {
            tasksForDay.forEach { taskComposable ->
                item {
                    taskComposable()
                }
            }
        }
        
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun PastelCard(backgroundColor: androidx.compose.ui.graphics.Color, leftText: String, leftSubtext: String, title: String, tag1: String, tag2: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left side (Big Number)
            Column(modifier = Modifier.weight(0.4f)) {
                Text(leftText, fontSize = 56.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground, lineHeight = 56.sp)
                Text(leftSubtext, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
            }
            
            // Right side (Details & Tags)
            Column(modifier = Modifier.weight(0.6f).padding(start = 16.dp)) {
                Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f), RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text(tag1, color = MaterialTheme.colorScheme.onBackground, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(modifier = Modifier.background(MaterialTheme.colorScheme.onBackground, RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text(tag2, color = MaterialTheme.colorScheme.background, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
