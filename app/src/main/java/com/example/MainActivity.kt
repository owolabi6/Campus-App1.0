package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.CampusViewModel
import com.example.ui.CampusViewModelFactory
import com.example.ui.theme.MyApplicationTheme
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = CampusDatabase.getDatabase(applicationContext)
        val repository = CampusRepository(database.campusDao())
        
        val viewModel: CampusViewModel by viewModels {
            CampusViewModelFactory(repository)
        }

        setContent {
            MyApplicationTheme {
                MainAppScreen(viewModel = viewModel)
            }
        }
    }
}

enum class CampusTab(val title: String, val iconFilled: ImageVector, val iconOutlined: ImageVector) {
    MARKET("Market", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    CLASSES("Classes", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    NETWORKS("Signals", Icons.Filled.CellTower, Icons.Outlined.CellTower),
    VIBES("Vibes", Icons.Filled.Celebration, Icons.Outlined.Celebration),
    BULLETIN("Bulletin", Icons.Filled.Forum, Icons.Outlined.Forum)
}

@Composable
fun MainAppScreen(viewModel: CampusViewModel) {
    var selectedTab by remember { mutableStateOf(CampusTab.MARKET) }
    
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_scaffold"),
        topBar = { CampusTopBar() },
        bottomBar = {
            CampusBottomNavigation(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (selectedTab) {
                CampusTab.MARKET -> MarketTabScreen(viewModel = viewModel)
                CampusTab.CLASSES -> LectureTabScreen(viewModel = viewModel)
                CampusTab.NETWORKS -> NetworkTabScreen(viewModel = viewModel)
                CampusTab.VIBES -> VibesTabScreen(viewModel = viewModel)
                CampusTab.BULLETIN -> BulletinTabScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun CampusTopBar() {
    Surface(
        tonalElevation = 6.dp,
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Ilupeju Campus",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                    )
                )
                Text(
                    text = "STUDENT LOGISTICS HUB",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(MaterialTheme.colorScheme.primary, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = "Campus hub logo",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun CampusBottomNavigation(
    selectedTab: CampusTab,
    onTabSelected: (CampusTab) -> Unit
) {
    NavigationBar(
        tonalElevation = 8.dp,
        modifier = Modifier.testTag("bottom_nav")
    ) {
        CampusTab.entries.forEach { tab ->
            val isSelected = selectedTab == tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) tab.iconFilled else tab.iconOutlined,
                        contentDescription = tab.title,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = tab.title,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                alwaysShowLabel = true,
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
            )
        }
    }
}

// ============================================
// MARKET / TRADERS TAB
// ============================================
@Composable
fun MarketTabScreen(viewModel: CampusViewModel) {
    val traders by viewModel.traders.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchDepartment.collectAsStateWithLifecycle()
    var isShowingAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search traders by department
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setDepartmentSearch(it) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("trader_search_input"),
            placeholder = { Text("Search by department...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search search_icon") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setDepartmentSearch("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear query")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Student Traders Directory",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Button(
                onClick = { isShowingAddDialog = true },
                modifier = Modifier.testTag("add_trader_btn"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add business", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Advertise", fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (traders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = "No traders",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No traders registered in this department yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("traders_list")
            ) {
                items(traders, key = { it.id }) { trader ->
                    TraderListItem(trader = trader, onDelete = { viewModel.removeTrader(it) })
                }
            }
        }
    }

    if (isShowingAddDialog) {
        AddTraderDialog(
            onDismiss = { isShowingAddDialog = false },
            onConfirm = { name, owner, dept, loc, cat, desc, contact, promote ->
                viewModel.addTrader(name, owner, dept, loc, cat, desc, contact, promote)
                isShowingAddDialog = false
            }
        )
    }
}

@Composable
fun TraderListItem(trader: Trader, onDelete: (Int) -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trader_card_${trader.id}"),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (trader.isPromoted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) 
                             else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Category Chip
                    Box(
                        modifier = Modifier
                            .background(
                                color = getCategoryColor(trader.category),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = trader.category,
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (trader.isPromoted) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.error,
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Star, 
                                    contentDescription = "star", 
                                    tint = Color.White, 
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "SPONSOR AD",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = { onDelete(trader.id) },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete business report",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = trader.businessName,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Owner: ${trader.ownerName} (${trader.department})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = trader.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = "location",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = trader.location,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Phone,
                        contentDescription = "contact",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = trader.contact,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun getCategoryColor(category: String): Color {
    return when (category) {
        "Food" -> Color(0xFFE65100) // Orange
        "Fashion" -> Color(0xFFC2185B) // Pink
        "Tech" -> Color(0xFF0D47A1) // Blue
        "Books" -> Color(0xFF056A3E) // Green
        "Services" -> Color(0xFF7B1FA2) // Purple
        else -> Color(0xFF5D6D7E)
    }
}

@Composable
fun AddTraderDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String, String, Boolean) -> Unit
) {
    var bizName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var dept by remember { mutableStateOf("") }
    var loc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Food") }
    var desc by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var promote by remember { mutableStateOf(false) }

    val categories = listOf("Food", "Fashion", "Tech", "Books", "Services", "Other")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("add_trader_dialog"),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Systematically Advertise Trader",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Launch your business and trade inside your campus department directory.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = bizName,
                    onValueChange = { bizName = it },
                    label = { Text("Business Name") },
                    modifier = Modifier.fillMaxWidth().testTag("biz_name_field"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it },
                    label = { Text("Your Name") },
                    modifier = Modifier.fillMaxWidth().testTag("biz_owner_field"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = dept,
                    onValueChange = { dept = it },
                    label = { Text("Your Department") },
                    modifier = Modifier.fillMaxWidth().testTag("biz_dept_field"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = loc,
                    onValueChange = { loc = it },
                    label = { Text("Store/Pickup Location") },
                    modifier = Modifier.fillMaxWidth().testTag("biz_location_field"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Category", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            modifier = Modifier.testTag("chip_cat_$cat")
                        )
                    }
                }

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("What do you sell / offer?") },
                    modifier = Modifier.fillMaxWidth().height(100.dp).testTag("biz_desc_field"),
                    maxLines = 3
                )

                OutlinedTextField(
                    value = contact,
                    onValueChange = { contact = it },
                    label = { Text("Contact Info (Whatsapp/Snapchat)") },
                    modifier = Modifier.fillMaxWidth().testTag("biz_contact_field"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = promote,
                        onCheckedChange = { promote = it },
                        modifier = Modifier.testTag("biz_promote_cb")
                    )
                    Column {
                        Text(
                            text = "Promote as SPONSOR AD",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Pushes to top of directory with visual label highlight",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (bizName.isNotBlank() && ownerName.isNotBlank() && contact.isNotBlank()) {
                                onConfirm(bizName, ownerName, dept, loc, category, desc, contact, promote)
                            }
                        },
                        modifier = Modifier.testTag("biz_submit_btn")
                    ) {
                        Text("Advertise")
                    }
                }
            }
        }
    }
}


// ============================================
// LECTURES / TIMETABLE TAB
// ============================================
@Composable
fun LectureTabScreen(viewModel: CampusViewModel) {
    val lectures by viewModel.lectures.collectAsStateWithLifecycle()
    val selectedDay by viewModel.selectedDay.collectAsStateWithLifecycle()
    var isShowingAddDialog by remember { mutableStateOf(false) }

    val days = listOf("All", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Institutional Timetables",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Track lecturers, courses, student rates, and best network coverage inside halls",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Day Filters row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(days) { day ->
                FilterChip(
                    selected = selectedDay == day,
                    onClick = { viewModel.setDayFilter(day) },
                    label = { Text(if (day == "All") "All Days" else day.take(3)) },
                    modifier = Modifier.testTag("chip_day_$day")
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Create Button and Title Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (selectedDay == "All") "Weekly Classes" else "$selectedDay Lectures",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )

            Button(
                onClick = { isShowingAddDialog = true },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("add_lecture_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Lecture", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Class", fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (lectures.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.EventNote,
                        contentDescription = "No lectures",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No scheduled lectures found.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("lectures_list")
            ) {
                items(lectures, key = { it.id }) { lecture ->
                    LectureListItem(lecture = lecture, onDelete = { viewModel.removeLecture(it) })
                }
            }
        }
    }

    if (isShowingAddDialog) {
        AddLectureDialog(
            onDismiss = { isShowingAddDialog = false },
            onConfirm = { title, code, dept, prof, day, start, end, loc, studs, pct, net, notes ->
                viewModel.addLecture(title, code, dept, prof, day, start, end, loc, studs, pct, net, notes)
                isShowingAddDialog = false
            }
        )
    }
}

@Composable
fun LectureListItem(lecture: Lecture, onDelete: (Int) -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lecture_card_${lecture.id}"),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${lecture.courseCode} • ${lecture.dayOfWeek}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = lecture.courseTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = { onDelete(lecture.id) },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete course timetable",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Professor: ${lecture.professor} (${lecture.department})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Time & Location bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = "time",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${lecture.startTime} - ${lecture.endTime}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Room,
                        contentDescription = "location",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = lecture.location,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Highlights and metrics requested:
            // "Number of students in the class" / "Percentage of students in the class" / "Best network available"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Number/Rate info
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(8.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Group, contentDescription = "students count", modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("Class Count", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "${lecture.numberOfStudents} students",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "${lecture.percentageOfStudents}% Attending",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                // Network info
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(8.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Wifi, contentDescription = "network signal", modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("Best Network", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = lecture.bestNetwork,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Black),
                            color = getNetworkColor(lecture.bestNetwork)
                        )
                        Text(
                            text = "Top data speed",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (lecture.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Notes: ${lecture.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

fun getNetworkColor(network: String): Color {
    return when (network) {
        "MTN" -> Color(0xFFE5A900)
        "Airtel" -> Color(0xFFD32F2F)
        "Glo" -> Color(0xFF388E3C)
        "9mobile" -> Color(0xFF00796B)
        else -> Color.Gray
    }
}

@Composable
fun AddLectureDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        String, String, String, String, String, String, String, String, Int, Int, String, String
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var dept by remember { mutableStateOf("") }
    var prof by remember { mutableStateOf("") }
    var dayOfWeek by remember { mutableStateOf("Monday") }
    var startTime by remember { mutableStateOf("09:00") }
    var endTime by remember { mutableStateOf("11:00") }
    var location by remember { mutableStateOf("") }
    var numStudents by remember { mutableStateOf("80") }
    var attendancePct by remember { mutableStateOf("80") }
    var bestNetwork by remember { mutableStateOf("MTN") }
    var notes by remember { mutableStateOf("") }

    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    val networks = listOf("MTN", "Airtel", "Glo", "9mobile", "None")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("add_lecture_dialog"),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Add Class Timetable & Signal",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Course Title (e.g. Organic Chem)") },
                    modifier = Modifier.fillMaxWidth().testTag("lecture_title_field"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Course Code (e.g. CHM 201)") },
                    modifier = Modifier.fillMaxWidth().testTag("lecture_code_field"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = dept,
                    onValueChange = { dept = it },
                    label = { Text("Department") },
                    modifier = Modifier.fillMaxWidth().testTag("lecture_dept_field"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = prof,
                    onValueChange = { prof = it },
                    label = { Text("Course Professor") },
                    modifier = Modifier.fillMaxWidth().testTag("lecture_prof_field"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Lecture Room / Hall") },
                    modifier = Modifier.fillMaxWidth().testTag("lecture_room_field"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Select Day Dropdown simulations
                Text("Day of Week", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    items(days) { day ->
                        FilterChip(
                            selected = dayOfWeek == day,
                            onClick = { dayOfWeek = day },
                            label = { Text(day.take(3)) },
                            modifier = Modifier.testTag("chip_day_select_$day")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Start Time (e.g. 09:00)") },
                        modifier = Modifier.weight(1f).testTag("lecture_start_field"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("End Time (e.g. 11:00)") },
                        modifier = Modifier.weight(1f).testTag("lecture_end_field"),
                        singleLine = true
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = numStudents,
                        onValueChange = { numStudents = it },
                        label = { Text("No. of Students") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("lecture_count_field"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = attendancePct,
                        onValueChange = { attendancePct = it },
                        label = { Text("Attending %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("lecture_pct_field"),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text("Best network available in classroom:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    items(networks) { net ->
                        FilterChip(
                            selected = bestNetwork == net,
                            onClick = { bestNetwork = net },
                            label = { Text(net) },
                            modifier = Modifier.testTag("chip_net_select_$net")
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Special notes / task info") },
                    modifier = Modifier.fillMaxWidth().testTag("lecture_notes_field"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank() && code.isNotBlank() && location.isNotBlank()) {
                                val studentsNum = numStudents.toIntOrNull() ?: 100
                                val pctNum = attendancePct.toIntOrNull() ?: 80
                                onConfirm(title, code, dept, prof, dayOfWeek, startTime, endTime, location, studentsNum, pctNum, bestNetwork, notes)
                            }
                        },
                        modifier = Modifier.testTag("lecture_submit_btn")
                    ) {
                        Text("Save Timetable")
                    }
                }
            }
        }
    }
}


// ============================================
// SIGNALS / NETWORK ADVISOR TAB
// ============================================
@Composable
fun NetworkTabScreen(viewModel: CampusViewModel) {
    val reports by viewModel.networkReports.collectAsStateWithLifecycle()
    var isShowingAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Best Network Available",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Report data signal and pick the best SIM for campus areas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = { isShowingAddDialog = true },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("add_network_report_btn")
            ) {
                Icon(Icons.Default.CellTower, contentDescription = "Add rating", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Report Signal", fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Visual overview statement
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = "info",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "MTN and Airtel consistently yield the best connections around hostels. Use Glo for pure science laboratories research buildings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Area Specific Signal Reports",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Black
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (reports.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No signal reports available. Add the first report!")
            }
        } else {
            // Group by Area
            val areas = reports.groupBy { it.campusArea }
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .testTag("network_reports_list"),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(areas.keys.toList()) { area ->
                    val areaReports = areas[area] ?: emptyList()
                    NetworkAreaCard(areaName = area, reports = areaReports)
                }
            }
        }
    }

    if (isShowingAddDialog) {
        AddNetworkReportDialog(
            onDismiss = { isShowingAddDialog = false },
            onConfirm = { area, net, sig, speed ->
                viewModel.addNetworkReport(area, net, sig, speed)
                isShowingAddDialog = false
            }
        )
    }
}

@Composable
fun NetworkAreaCard(areaName: String, reports: List<NetworkReport>) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = "Area", tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = areaName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Spacer(modifier = Modifier.height(10.dp))

            // Sort reports so the highest rating is on top
            val sortedReports = reports.sortedByDescending { it.signalStrength + it.dataSpeedRating }
            sortedReports.forEach { report ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(getNetworkColor(report.networkName), shape = CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = report.networkName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.width(80.dp)
                        )

                        // Best badge if it's the top reported
                        if (report == sortedReports.first()) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "RECOMMENDED",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Signal Strengths
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.SignalCellularAlt, contentDescription = "Signal Strength", modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("${report.signalStrength}/5", style = MaterialTheme.typography.labelSmall)
                        }

                        // Data Speeds
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Speed, contentDescription = "Data Speed", modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("${report.dataSpeedRating}/5", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddNetworkReportDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int, Int) -> Unit
) {
    var campusArea by remember { mutableStateOf("") }
    var networkName by remember { mutableStateOf("MTN") }
    var signalStrength by remember { mutableStateOf(4) }
    var dataSpeedRating by remember { mutableStateOf(4) }

    val networkOptions = listOf("MTN", "Airtel", "Glo", "9mobile")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("add_network_dialog"),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Submit Local Network Report",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = campusArea,
                    onValueChange = { campusArea = it },
                    label = { Text("Campus Area / Hall Room (e.g. Science Lecture block)") },
                    modifier = Modifier.fillMaxWidth().testTag("net_area_field"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text("Carrier Network Provider", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    items(networkOptions) { net ->
                        FilterChip(
                            selected = networkName == net,
                            onClick = { networkName = net },
                            label = { Text(net) },
                            modifier = Modifier.testTag("chip_net_report_$net")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text("Signal Coverage: ID/Strength: $signalStrength/5", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Slider(
                    value = signalStrength.toFloat(),
                    onValueChange = { signalStrength = it.toInt() },
                    valueRange = 1f..5f,
                    steps = 3,
                    modifier = Modifier.testTag("net_signal_slider")
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text("Internet Speed (Data / 5G / 4G): $dataSpeedRating/5", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Slider(
                    value = dataSpeedRating.toFloat(),
                    onValueChange = { dataSpeedRating = it.toInt() },
                    valueRange = 1f..5f,
                    steps = 3,
                    modifier = Modifier.testTag("net_speed_slider")
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (campusArea.isNotBlank()) {
                                onConfirm(campusArea, networkName, signalStrength, dataSpeedRating)
                            }
                        },
                        modifier = Modifier.testTag("net_submit_btn")
                    ) {
                        Text("Submit Report")
                    }
                }
            }
        }
    }
}


// ============================================
// HANGOUTS / CHILL SPOTS & WEEKEND VIBES TAB
// ============================================
@Composable
fun VibesTabScreen(viewModel: CampusViewModel) {
    val hotspots by viewModel.hotspots.collectAsStateWithLifecycle()
    var isShowingAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Best Spots & Weekend Vibes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Rate hangouts, sports pavilions, food spots around Ilupeju, and find events.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = { isShowingAddDialog = true },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("add_hotspot_btn")
            ) {
                Icon(Icons.Default.AddAlarm, contentDescription = "Add spot", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Spot", fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (hotspots.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No campus hotspots found.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .testTag("hotspots_list"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(hotspots, key = { it.id }) { spot ->
                    HotspotListItem(spot = spot, onUpvote = { viewModel.upvoteHotspot(it) })
                }
            }
        }
    }

    if (isShowingAddDialog) {
        AddHotspotDialog(
            onDismiss = { isShowingAddDialog = false },
            onConfirm = { name, cat, loc, rate, desc, weekend ->
                viewModel.addHotspot(name, cat, loc, rate, desc, weekend)
                isShowingAddDialog = false
            }
        )
    }
}

@Composable
fun HotspotListItem(spot: Hotspot, onUpvote: (Int) -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hotspot_card_${spot.id}"),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = spot.category,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    if (spot.isWeekendVibe) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    color = Color(0xFFC2185B), // energizing vibe pink
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Celebration, contentDescription = "vibe", tint = Color.White, modifier = Modifier.size(10.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "WEEKEND VIBE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = "star rating", tint = Color(0xFFFFB300), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = spot.rating.toString(),
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = spot.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = "Loc", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = spot.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = spot.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${spot.upvotes} students upvoted this",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                IconButton(
                    onClick = { onUpvote(spot.id) },
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape
                        )
                        .size(36.dp)
                ) {
                    Icon(
                        Icons.Default.ThumbUp,
                        contentDescription = "Upvote spot",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddHotspotDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Float, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Chill Spot") }
    var location by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf("4.5") }
    var description by remember { mutableStateOf("") }
    var isWeekendVibe by remember { mutableStateOf(false) }

    val categories = listOf("Chill Spot", "Food & Drink", "Sports", "Study Spot", "Vibes")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("add_hotspot_dialog"),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Add Best Spot or Vibe Event",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Spot / Event Name (e.g. Suya Lounge)") },
                    modifier = Modifier.fillMaxWidth().testTag("hotspot_name_field"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Exact Location at Ilupeju") },
                    modifier = Modifier.fillMaxWidth().testTag("hotspot_location_field"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Spot Category", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            modifier = Modifier.testTag("chip_spot_select_$cat")
                        )
                    }
                }

                OutlinedTextField(
                    value = rating,
                    onValueChange = { rating = it },
                    label = { Text("Initial Rating (1.0 to 5.0)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("hotspot_rating_field"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Describe the vibe, sport, or food there...") },
                    modifier = Modifier.fillMaxWidth().height(80.dp).testTag("hotspot_desc_field"),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isWeekendVibe,
                        onCheckedChange = { isWeekendVibe = it },
                        modifier = Modifier.testTag("hotspot_weekend_cb")
                    )
                    Column {
                        Text(
                            text = "Weekend Vibe Highlight",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Flag this as vibrant during Friday-Sunday weekend events",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && location.isNotBlank()) {
                                val rateVal = rating.toFloatOrNull() ?: 4.5f
                                onConfirm(name, category, location, rateVal, description, isWeekendVibe)
                            }
                        },
                        modifier = Modifier.testTag("hotspot_submit_btn")
                    ) {
                        Text("Save Hangout")
                    }
                }
            }
        }
    }
}


// ============================================
// BULLETIN / ANONYMOUS & OPEN NEEDS BOARD TAB
// ============================================
@Composable
fun BulletinTabScreen(viewModel: CampusViewModel) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val rawCategory by viewModel.messageCategory.collectAsStateWithLifecycle()
    
    var selectedSubSection by remember { mutableStateOf("Bulletin") } // "Bulletin" or "Snap Board"
    var isShowingAddMessageDialog by remember { mutableStateOf(false) }
    var isShowingJoinSnapBoardDialog by remember { mutableStateOf(false) }

    val categories = listOf("All", "Confession", "Request", "Academic", "General")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Toggle Sub Section Top Bar Style
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selectedSubSection == "Bulletin") MaterialTheme.colorScheme.primary else Color.Transparent)
                    .clickable { selectedSubSection = "Bulletin" }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Bulletin Board",
                    fontWeight = FontWeight.Bold,
                    color = if (selectedSubSection == "Bulletin") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selectedSubSection == "Snap Board") MaterialTheme.colorScheme.primary else Color.Transparent)
                    .clickable { selectedSubSection = "Snap Board" }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Camera, 
                        contentDescription = "snap", 
                        tint = if (selectedSubSection == "Snap Board") Color.Yellow else MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Snap Scores",
                        fontWeight = FontWeight.Bold,
                        color = if (selectedSubSection == "Snap Board") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedSubSection == "Bulletin") {
            // Bulletin Board Side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Open & Anonymous Needs",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Confessions, request listings, past questions, and classmate help.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = { isShowingAddMessageDialog = true },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("add_msg_btn")
                ) {
                    Icon(Icons.Default.AddComment, contentDescription = "Add bulletin", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Post Board", fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Categories row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = rawCategory == cat,
                        onClick = { viewModel.setMessageCategoryFilter(cat) },
                        label = { Text(cat) },
                        modifier = Modifier.testTag("bullet_cat_$cat")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No messages posted. Be the first!")
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bullet_messages_list"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        StudentMessageItem(message = msg, onUpvote = { viewModel.upvoteMessage(it) })
                    }
                }
            }

        } else {
            // Snapboard Scoreboard Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Snap Game Leaderboard",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Register Snapchat handles, build your local Snap Hub Score, and socialize.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = { isShowingJoinSnapBoardDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEB3B), contentColor = Color.Black),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("add_profile_btn")
                ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = "Add self", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Join Board", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (profiles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No handles shared yet. Submit yourself in the leaderboard!")
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profiles_list"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(profiles.zip(1..profiles.size), key = { it.first.id }) { (profile, rank) ->
                        ProfileListItem(profile = profile, rank = rank, onUpvote = { viewModel.upvoteProfile(it) })
                    }
                }
            }
        }
    }

    if (isShowingAddMessageDialog) {
        AddMessageDialog(
            onDismiss = { isShowingAddMessageDialog = false },
            onConfirm = { content, anonymous, name, dept, category ->
                viewModel.addMessage(content, anonymous, name, dept, category)
                isShowingAddMessageDialog = false
            }
        )
    }

    if (isShowingJoinSnapBoardDialog) {
        JoinSnapBoardDialog(
            onDismiss = { isShowingJoinSnapBoardDialog = false },
            onConfirm = { name, dept, handle, score ->
                viewModel.addProfile(name, dept, handle, score)
                isShowingJoinSnapBoardDialog = false
            }
        )
    }
}

@Composable
fun StudentMessageItem(message: StudentMessage, onUpvote: (Int) -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("message_card_${message.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Anonymous or Open Badge
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (message.isAnonymous) Color(0xFF455A64) else Color(0xFF03A9F4),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (message.isAnonymous) "ANONYMOUS" else "OPEN ENTRY",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Box(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = message.category,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                // Friendly date simulation
                val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
                Text(
                    text = sdf.format(Date(message.timestamp)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = message.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Posted by: ${message.posterName}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Department: ${message.department}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${message.upvotes} supportive",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 8.dp)
                    )

                    IconButton(
                        onClick = { onUpvote(message.id) },
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape
                            )
                            .size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Recommend,
                            contentDescription = "Upvote confession need",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddMessageDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Boolean, String, String, String) -> Unit
) {
    var content by remember { mutableStateOf("") }
    var isAnonymous by remember { mutableStateOf(true) }
    var posterName by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Confession") }

    val categories = listOf("Confession", "Request", "Academic", "General")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("add_msg_dialog"),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Post on Student Board",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isAnonymous) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable { isAnonymous = true }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Post Anonymously",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isAnonymous) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (!isAnonymous) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable { isAnonymous = false }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Post Openly",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!isAnonymous) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("What do classmates need to know?") },
                    modifier = Modifier.fillMaxWidth().height(100.dp).testTag("msg_content_field"),
                    maxLines = 4
                )

                if (!isAnonymous) {
                    OutlinedTextField(
                        value = posterName,
                        onValueChange = { posterName = it },
                        label = { Text("Your Digital Name / Alias") },
                        modifier = Modifier.fillMaxWidth().testTag("msg_name_field"),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text("Your Department / Section") },
                    modifier = Modifier.fillMaxWidth().testTag("msg_dept_field"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text("Feed category selection:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            modifier = Modifier.testTag("chip_msg_select_$cat")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (content.isNotBlank() && department.isNotBlank()) {
                                onConfirm(content, isAnonymous, posterName, department, category)
                            }
                        },
                        modifier = Modifier.testTag("msg_submit_btn")
                    ) {
                        Text("Post Live")
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileListItem(profile: StudentProfile, rank: Int, onUpvote: (Int) -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_card_${profile.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Rank Trophy badge
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            color = when (rank) {
                                1 -> Color(0xFFFFD700) // Gold
                                2 -> Color(0xFFC0C0C0) // Silver
                                3 -> Color(0xFFCD7F32) // Bronze
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#$rank",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = if (rank <= 3) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Dept: ${profile.department}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(Color(0xFFFFF59D), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = "snap", modifier = Modifier.size(10.dp), tint = Color.Black)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "@${profile.snapHandle}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Snap Score",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "%,d".format(profile.snapScore),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${profile.hubPoints} Hub Upvotes",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = { onUpvote(profile.id) },
                    modifier = Modifier
                        .background(Color(0xFFFFEB3B), shape = CircleShape)
                        .size(36.dp)
                ) {
                    Icon(
                        Icons.Default.ThumbUp,
                        contentDescription = "Upvote student profile",
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun JoinSnapBoardDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var snapHandle by remember { mutableStateOf("") }
    var snapScore by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("add_profile_dialog"),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Sync Snapchat with Hub Board",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Compare Snap scores inside Ilupeju higher institution, socialise, and grow your score easily.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_field"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text("Your Department") },
                    modifier = Modifier.fillMaxWidth().testTag("profile_dept_field"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = snapHandle,
                    onValueChange = { snapHandle = it },
                    label = { Text("Snapchat Username (e.g. malik_codes)") },
                    modifier = Modifier.fillMaxWidth().testTag("profile_handle_field"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = snapScore,
                    onValueChange = { snapScore = it },
                    label = { Text("Snap Score count (number only)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("profile_score_field"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && snapHandle.isNotBlank()) {
                                val scoreVal = snapScore.toIntOrNull() ?: 1000
                                onConfirm(name, department, snapHandle, scoreVal)
                            }
                        },
                        modifier = Modifier.testTag("profile_submit_btn")
                    ) {
                        Text("Publish Snapchat")
                    }
                }
            }
        }
    }
}
