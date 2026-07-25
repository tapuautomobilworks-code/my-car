package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.*
import com.example.ui.viewmodel.ActivityItem
import com.example.ui.viewmodel.ActivityType
import com.example.ui.viewmodel.WorkshopViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: WorkshopViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    
    val totalRevenue by viewModel.totalRevenue.collectAsStateWithLifecycle()
    val totalExpenses by viewModel.totalExpenses.collectAsStateWithLifecycle()
    val netProfit by viewModel.netProfit.collectAsStateWithLifecycle()
    val lowStockParts by viewModel.lowStockParts.collectAsStateWithLifecycle()
    val recentActivities by viewModel.recentActivities.collectAsStateWithLifecycle()
    
    val employees by viewModel.employees.collectAsStateWithLifecycle()
    val parts by viewModel.parts.collectAsStateWithLifecycle()
    val tools by viewModel.tools.collectAsStateWithLifecycle()
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val jobCards by viewModel.jobCards.collectAsStateWithLifecycle()
    val rentPayments by viewModel.rentPayments.collectAsStateWithLifecycle()
    val salaryPayments by viewModel.salaryPayments.collectAsStateWithLifecycle()

    var showAddJobCardDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = "Car Logo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AutoWorkshop",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("bottom_nav"),
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(if (selectedTab == 0) Icons.Default.Dashboard else Icons.Outlined.Dashboard, "Dashboard") },
                    label = { Text("Dashboard") },
                    modifier = Modifier.testTag("nav_dashboard")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(if (selectedTab == 1) Icons.Default.Assignment else Icons.Outlined.Assignment, "Job Cards") },
                    label = { Text("Job Cards") },
                    modifier = Modifier.testTag("nav_job_cards")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(if (selectedTab == 2) Icons.Default.Inventory else Icons.Outlined.Inventory2, "Inventory") },
                    label = { Text("Inventory") },
                    modifier = Modifier.testTag("nav_inventory")
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(if (selectedTab == 3) Icons.Default.People else Icons.Outlined.PeopleOutline, "Directory") },
                    label = { Text("Directory") },
                    modifier = Modifier.testTag("nav_directory")
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(if (selectedTab == 4) Icons.Default.Payments else Icons.Outlined.Payments, "Finances") },
                    label = { Text("Finances") },
                    modifier = Modifier.testTag("nav_finances")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> DashboardScreen(
                    totalRevenue = totalRevenue,
                    totalExpenses = totalExpenses,
                    netProfit = netProfit,
                    lowStockParts = lowStockParts,
                    recentActivities = recentActivities,
                    onNavigateToJobs = { selectedTab = 1 },
                    onNavigateToInventory = { selectedTab = 2 },
                    onCreateJobCard = { showAddJobCardDialog = true }
                )
                1 -> JobCardsScreen(
                    jobCards = jobCards,
                    employees = employees,
                    parts = parts,
                    viewModel = viewModel,
                    showCreateDialog = showAddJobCardDialog,
                    onDismissCreateDialog = { showAddJobCardDialog = false },
                    onTriggerCreateDialog = { showAddJobCardDialog = true }
                )
                2 -> InventoryScreen(
                    parts = parts,
                    tools = tools,
                    viewModel = viewModel
                )
                3 -> DirectoryScreen(
                    customers = customers,
                    employees = employees,
                    jobCards = jobCards,
                    salaryPayments = salaryPayments,
                    viewModel = viewModel
                )
                4 -> FinancesScreen(
                    rentPayments = rentPayments,
                    salaryPayments = salaryPayments,
                    employees = employees,
                    viewModel = viewModel
                )
            }
        }
    }
}

// --- SCREEN 1: DASHBOARD ---
@Composable
fun DashboardScreen(
    totalRevenue: Double,
    totalExpenses: Double,
    netProfit: Double,
    lowStockParts: List<Part>,
    recentActivities: List<ActivityItem>,
    onNavigateToJobs: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onCreateJobCard: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Financial Header
        item {
            FinancialSummaryWidget(
                totalRevenue = totalRevenue,
                totalExpenses = totalExpenses,
                netProfit = netProfit
            )
        }

        // Low Stock Banner Alert
        if (lowStockParts.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToInventory() }
                        .testTag("low_stock_banner"),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Warning",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1.0f)) {
                            Text(
                                text = "Low Stock Alert!",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "${lowStockParts.size} parts are running low (5 or fewer units remaining). Click to restock.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }

        // Quick Actions Row
        item {
            Column {
                Text(
                    text = "Quick Operations",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onCreateJobCard,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("quick_add_job"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New Job Card", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onNavigateToJobs,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.List, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("View Job Logs", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Recent Activity History Log
        item {
            Text(
                text = "Recent Garage Activities",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
            )
        }

        if (recentActivities.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.EventNote,
                                contentDescription = "No Activities",
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No Recent Activities Yet",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "Create a job card to get started.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        } else {
            items(recentActivities) { activity ->
                ActivityRowItem(activity)
            }
        }
    }
}

@Composable
fun FinancialSummaryWidget(
    totalRevenue: Double,
    totalExpenses: Double,
    netProfit: Double
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                )
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "Garage Business Overview",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$${String.format("%,.2f", netProfit)}",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "Net Cash Balance (Profit/Savings)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = "Revenue",
                                tint = Color(0xFF81C784),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Earnings",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            )
                        }
                        Text(
                            text = "$${String.format("%,.2f", totalRevenue)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = "Expenses",
                                tint = Color(0xFFE57373),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Spent / Cost",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            )
                        }
                        Text(
                            text = "$${String.format("%,.2f", totalExpenses)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActivityRowItem(activity: ActivityItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val (icon, color) = when (activity.type) {
                ActivityType.JOB_CARD -> Pair(Icons.Default.Build, MaterialTheme.colorScheme.primary)
                ActivityType.RENT -> Pair(Icons.Default.Home, Color(0xFFE57373))
                ActivityType.SALARY -> Pair(Icons.Default.Engineering, Color(0xFF64B5F6))
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1.0f)) {
                Text(
                    text = activity.title,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = activity.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()).format(Date(activity.timestamp)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "${if (activity.isIncome) "+" else "-"}$${String.format("%.2f", activity.amount)}",
                fontWeight = FontWeight.Black,
                color = if (activity.isIncome) Color(0xFF4CAF50) else Color(0xFFF44336),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}


// --- SCREEN 2: JOB CARDS ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobCardsScreen(
    jobCards: List<JobCardWithParts>,
    employees: List<Employee>,
    parts: List<Part>,
    viewModel: WorkshopViewModel,
    showCreateDialog: Boolean,
    onDismissCreateDialog: () -> Unit,
    onTriggerCreateDialog: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedJobCardDetail by remember { mutableStateOf<JobCardWithParts?>(null) }

    val filteredJobCards = remember(jobCards, searchQuery) {
        if (searchQuery.trim().isEmpty()) {
            jobCards
        } else {
            jobCards.filter {
                it.jobCard.vehicleNumber.contains(searchQuery, ignoreCase = true) ||
                        it.jobCard.ownerName.contains(searchQuery, ignoreCase = true) ||
                        it.jobCard.vehicleModel.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // Screen Title & FAB trigger
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daily Work Logs",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black
                )
                Button(
                    onClick = onTriggerCreateDialog,
                    modifier = Modifier.testTag("create_job_card_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Entry")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_job_cards"),
                placeholder = { Text("Search by Vehicle, Owner, or Model...") },
                leadingIcon = { Icon(Icons.Default.Search, "Search") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, "Clear search")
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredJobCards.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = "Empty",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No Job Cards Found",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Text(
                            "Create a job card to begin recording services.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredJobCards) { item ->
                        JobCardRowItem(
                            jobCardWithParts = item,
                            onClick = { selectedJobCardDetail = item }
                        )
                    }
                }
            }
        }

        // Add Job Card Dialog
        if (showCreateDialog) {
            AddJobCardDialog(
                employees = employees,
                parts = parts,
                onDismiss = onDismissCreateDialog,
                onSave = { vehicleNum, model, owner, contact, address, desc, mechId, mechName, labor, partsCost, partsUsed, paid ->
                    viewModel.addJobCard(
                        vehicleNumber = vehicleNum,
                        vehicleModel = model,
                        ownerName = owner,
                        customerContact = contact,
                        address = address,
                        serviceDescription = desc,
                        assignedMechanicId = mechId,
                        assignedMechanicName = mechName,
                        laborCharges = labor,
                        partsCost = partsCost,
                        partsUsed = partsUsed,
                        isPaid = paid
                    )
                    onDismissCreateDialog()
                }
            )
        }

        // Job Card Detail Dialog
        if (selectedJobCardDetail != null) {
            JobCardDetailDialog(
                jobCardWithParts = selectedJobCardDetail!!,
                onDismiss = { selectedJobCardDetail = null },
                onDelete = {
                    viewModel.deleteJobCard(selectedJobCardDetail!!.jobCard.id)
                    selectedJobCardDetail = null
                }
            )
        }
    }
}

@Composable
fun JobCardRowItem(
    jobCardWithParts: JobCardWithParts,
    onClick: () -> Unit
) {
    val jc = jobCardWithParts.jobCard
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("job_card_item_${jc.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Vehicle Tag
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = jc.vehicleNumber,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                // Billing total
                Text(
                    text = "$${String.format("%.2f", jc.totalBillAmount)}",
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "${jc.ownerName} • ${jc.vehicleModel}",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = jc.serviceDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Engineering,
                        contentDescription = "Mechanic",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = jc.assignedMechanicName,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                }

                // Payment Status Badge
                Box(
                    modifier = Modifier
                        .background(
                            if (jc.isPaid) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                            RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (jc.isPaid) "PAID" else "DUE",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (jc.isPaid) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                }
            }
        }
    }
}

// --- SCREEN 3: INVENTORY ---
@Composable
fun InventoryScreen(
    parts: List<Part>,
    tools: List<Tool>,
    viewModel: WorkshopViewModel
) {
    var tabIndex by remember { mutableStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Inventory Ledger",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black
            )
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (tabIndex == 0) "Add Part" else "Add Tool")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        TabRow(selectedTabIndex = tabIndex) {
            Tab(
                selected = tabIndex == 0,
                onClick = { tabIndex = 0 },
                text = { Text("Parts Stock") }
            )
            Tab(
                selected = tabIndex == 1,
                onClick = { tabIndex = 1 },
                text = { Text("Tools & Equipment") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (tabIndex) {
            0 -> PartsTab(parts = parts, viewModel = viewModel)
            1 -> ToolsTab(tools = tools, viewModel = viewModel)
        }
    }

    if (showAddDialog) {
        if (tabIndex == 0) {
            AddPartDialog(
                onDismiss = { showAddDialog = false },
                onSave = { name, brand, qty, cond, price, warranty, notes ->
                    val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                    viewModel.addPart(name, brand, qty, cond, price, warranty, date, notes)
                    showAddDialog = false
                }
            )
        } else {
            AddToolDialog(
                onDismiss = { showAddDialog = false },
                onSave = { name, qty, status ->
                    viewModel.addTool(name, qty, status)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun PartsTab(parts: List<Part>, viewModel: WorkshopViewModel) {
    var selectedPart by remember { mutableStateOf<Part?>(null) }
    
    if (parts.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No parts in inventory. Click Add Part to build stock.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(parts) { part ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedPart = part },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Condition badge and brand
                        Column(modifier = Modifier.weight(1.0f)) {
                            Text(part.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                            Text("${part.brand} • ${part.conditionType}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Warranty: ${part.warrantyPeriod}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }

                        // Stock count
                        Column(horizontalAlignment = Alignment.End) {
                            val isLowStock = part.stockQuantity <= 5
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isLowStock) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${part.stockQuantity} Left",
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isLowStock) Color(0xFFC62828) else Color(0xFF2E7D32)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$${String.format("%.2f", part.unitPrice)} each", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }

    if (selectedPart != null) {
        PartDetailDialog(
            part = selectedPart!!,
            onDismiss = { selectedPart = null },
            onUpdateStock = { newStock ->
                viewModel.updatePartStock(selectedPart!!.id, newStock)
                selectedPart = null
            },
            onDelete = {
                viewModel.deletePart(selectedPart!!)
                selectedPart = null
            }
        )
    }
}

@Composable
fun ToolsTab(tools: List<Tool>, viewModel: WorkshopViewModel) {
    if (tools.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No tools logged. Add tools to keep track of active equipment.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tools) { tool ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.0f)) {
                            Text(tool.name, fontWeight = FontWeight.Bold)
                            Text("Quantity: ${tool.quantity}", style = MaterialTheme.typography.bodyMedium)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        when (tool.status) {
                                            "Active" -> Color(0xFFE8F5E9)
                                            "In Repair" -> Color(0xFFFFF9C4)
                                            else -> Color(0xFFFFEBEE)
                                        },
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = tool.status,
                                    fontWeight = FontWeight.Bold,
                                    color = when (tool.status) {
                                        "Active" -> Color(0xFF2E7D32)
                                        "In Repair" -> Color(0xFFF57F17)
                                        else -> Color(0xFFC62828)
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = { viewModel.deleteTool(tool) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete tool", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- SCREEN 4: DIRECTORY ---
@Composable
fun DirectoryScreen(
    customers: List<Customer>,
    employees: List<Employee>,
    jobCards: List<JobCardWithParts>,
    salaryPayments: List<SalaryPayment>,
    viewModel: WorkshopViewModel
) {
    var tabIndex by remember { mutableStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Contact Directory",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black
            )
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (tabIndex == 0) "Add Customer" else "Add Mechanic")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        TabRow(selectedTabIndex = tabIndex) {
            Tab(
                selected = tabIndex == 0,
                onClick = { tabIndex = 0 },
                text = { Text("Customers") }
            )
            Tab(
                selected = tabIndex == 1,
                onClick = { tabIndex = 1 },
                text = { Text("Mechanics/Staff") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (tabIndex) {
            0 -> CustomerTab(customers = customers, jobCards = jobCards, viewModel = viewModel)
            1 -> EmployeeTab(employees = employees, jobCards = jobCards, salaryPayments = salaryPayments, viewModel = viewModel)
        }
    }

    if (showAddDialog) {
        if (tabIndex == 0) {
            AddCustomerDialog(
                onDismiss = { showAddDialog = false },
                onSave = { name, phone, vehicleNum, vehicleModel, address ->
                    viewModel.addCustomer(name, phone, vehicleNum, vehicleModel, address)
                    showAddDialog = false
                }
            )
        } else {
            AddEmployeeDialog(
                onDismiss = { showAddDialog = false },
                onSave = { name, phone, role ->
                    viewModel.addEmployee(name, phone, role, "avatar_${(1..5).random()}")
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun CustomerTab(
    customers: List<Customer>,
    jobCards: List<JobCardWithParts>,
    viewModel: WorkshopViewModel
) {
    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }

    if (customers.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No customer profiles found. They are added dynamically when Job Cards are saved.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), textAlign = TextAlign.Center)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(customers) { customer ->
                // Aggregate customer metrics on the fly
                val cJobs = jobCards.filter { it.jobCard.customerContact == customer.phone }
                val totalSpent = cJobs.sumOf { it.jobCard.totalBillAmount }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedCustomer = customer },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = customer.name.take(2).uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1.0f)) {
                            Text(customer.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                            Text(customer.vehicleModel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                            Text(customer.vehicleNumber, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("$${String.format("%.2f", totalSpent)}", fontWeight = FontWeight.ExtraBold)
                            Text("${cJobs.size} Jobs Done", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }

    if (selectedCustomer != null) {
        CustomerDetailDialog(
            customer = selectedCustomer!!,
            customerJobs = jobCards.filter { it.jobCard.customerContact == selectedCustomer!!.phone },
            onDismiss = { selectedCustomer = null },
            onDelete = {
                viewModel.deleteCustomer(selectedCustomer!!)
                selectedCustomer = null
            }
        )
    }
}

@Composable
fun EmployeeTab(
    employees: List<Employee>,
    jobCards: List<JobCardWithParts>,
    salaryPayments: List<SalaryPayment>,
    viewModel: WorkshopViewModel
) {
    var selectedEmployee by remember { mutableStateOf<Employee?>(null) }

    if (employees.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No employees. Click Add Mechanic to recruit personnel.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(employees) { employee ->
                val empJobs = jobCards.filter { it.jobCard.assignedMechanicId == employee.id }
                val empSalaryPaid = salaryPayments.filter { it.employeeId == employee.id }.sumOf { it.amountPaid }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedEmployee = employee },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = employee.name.take(2).uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1.0f)) {
                            Text(employee.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                            Text(employee.role, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                            Text(employee.phone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("${empJobs.size} Jobs Logged", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                            Text("Paid: $${String.format("%.0f", empSalaryPaid)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }

    if (selectedEmployee != null) {
        EmployeeDetailDialog(
            employee = selectedEmployee!!,
            employeeJobs = jobCards.filter { it.jobCard.assignedMechanicId == selectedEmployee!!.id },
            salaries = salaryPayments.filter { it.employeeId == selectedEmployee!!.id },
            onDismiss = { selectedEmployee = null },
            onDelete = {
                viewModel.deleteEmployee(selectedEmployee!!)
                selectedEmployee = null
            }
        )
    }
}


// --- SCREEN 5: FINANCES (RENT & SALARY) ---
@Composable
fun FinancesScreen(
    rentPayments: List<RentPayment>,
    salaryPayments: List<SalaryPayment>,
    employees: List<Employee>,
    viewModel: WorkshopViewModel
) {
    var tabIndex by remember { mutableStateOf(0) }
    var showRentDialog by remember { mutableStateOf(false) }
    var showSalaryDialog by remember { mutableStateOf(false) }

    val totalRent = rentPayments.sumOf { it.amountPaid }
    val totalSalary = salaryPayments.sumOf { it.amountPaid }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Finance Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Operational Cash Outflows", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Total Rent Paid", style = MaterialTheme.typography.bodySmall)
                        Text("$${String.format("%,.2f", totalRent)}", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Total Salaries Disbursed", style = MaterialTheme.typography.bodySmall)
                        Text("$${String.format("%,.2f", totalSalary)}", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TabRow(
                selectedTabIndex = tabIndex,
                modifier = Modifier.weight(1f)
            ) {
                Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Rent Tracker") })
                Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Salaries") })
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { if (tabIndex == 0) showRentDialog = true else showSalaryDialog = true },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (tabIndex) {
            0 -> RentTab(rentPayments, viewModel)
            1 -> SalaryTab(salaryPayments, viewModel)
        }
    }

    if (showRentDialog) {
        AddRentDialog(
            onDismiss = { showRentDialog = false },
            onSave = { type, amount ->
                viewModel.addRentPayment(type, amount)
                showRentDialog = false
            }
        )
    }

    if (showSalaryDialog) {
        AddSalaryDialog(
            employees = employees,
            onDismiss = { showSalaryDialog = false },
            onSave = { empId, name, amount ->
                viewModel.addSalaryPayment(empId, name, amount)
                showSalaryDialog = false
            }
        )
    }
}

@Composable
fun RentTab(rentPayments: List<RentPayment>, viewModel: WorkshopViewModel) {
    if (rentPayments.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No rent payments recorded.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(rentPayments) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.0f)) {
                            Text(item.rentType, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                            Text(SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(item.date)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                        Text(
                            text = "-$${String.format("%.2f", item.amountPaid)}",
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = { viewModel.deleteRent(item) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Rent Record", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SalaryTab(salaryPayments: List<SalaryPayment>, viewModel: WorkshopViewModel) {
    if (salaryPayments.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No salaries disbursed yet.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(salaryPayments) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.0f)) {
                            Text(item.employeeName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                            Text("Payment Date: ${SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(item.paymentDate))}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                        Text(
                            text = "-$${String.format("%.2f", item.amountPaid)}",
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = { viewModel.deleteSalary(item) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Salary Record", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}


// --- REUSABLE DIALOGS & POPUPS ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddJobCardDialog(
    employees: List<Employee>,
    parts: List<Part>,
    onDismiss: () -> Unit,
    onSave: (
        vehicleNum: String, model: String, owner: String, contact: String, address: String,
        desc: String, mechId: Int, mechName: String, labor: Double, partsCost: Double,
        partsUsed: List<JobCardPart>, isPaid: Boolean
    ) -> Unit
) {
    var vehicleNum by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var owner by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var laborString by remember { mutableStateOf("") }
    var isPaid by remember { mutableStateOf(true) }

    // Mechanic Dropdown state
    var selectedMechanic by remember { mutableStateOf<Employee?>(if (employees.isNotEmpty()) employees.first() else null) }
    var mechanicMenuExpanded by remember { mutableStateOf(false) }

    // Parts checklist selection state
    val selectedPartsQuantities = remember { mutableStateMapOf<Int, Int>() } // partId -> quantity used

    // Calculated Parts Cost on the fly
    val partsCost = remember(selectedPartsQuantities, parts) {
        selectedPartsQuantities.entries.sumOf { (partId, qty) ->
            val part = parts.find { it.id == partId }
            if (part != null) part.unitPrice * qty else 0.0
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .testTag("add_job_card_dialog"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = "New Daily Work Entry",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                LazyColumn(
                    modifier = Modifier
                        .weight(1.0f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = vehicleNum,
                            onValueChange = { vehicleNum = it.uppercase() },
                            label = { Text("Vehicle License Number") },
                            modifier = Modifier.fillMaxWidth().testTag("vehicle_input"),
                            singleLine = true
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = model,
                            onValueChange = { model = it },
                            label = { Text("Vehicle Make & Model") },
                            modifier = Modifier.fillMaxWidth().testTag("model_input"),
                            singleLine = true
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = owner,
                            onValueChange = { owner = it },
                            label = { Text("Owner's Full Name") },
                            modifier = Modifier.fillMaxWidth().testTag("owner_input"),
                            singleLine = true
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = contact,
                            onValueChange = { contact = it },
                            label = { Text("Customer Contact Phone") },
                            modifier = Modifier.fillMaxWidth().testTag("phone_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Owner Address") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = desc,
                            onValueChange = { desc = it },
                            label = { Text("Description of Service Performed") },
                            modifier = Modifier.fillMaxWidth().testTag("desc_input"),
                            minLines = 2
                        )
                    }

                    // Mechanic Dropdown Selection
                    item {
                        Text("Assign Mechanic", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { mechanicMenuExpanded = true },
                                modifier = Modifier.fillMaxWidth().testTag("mechanic_dropdown_trigger")
                            ) {
                                Text(selectedMechanic?.name ?: "No Mechanics Registered")
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                            DropdownMenu(
                                expanded = mechanicMenuExpanded,
                                onDismissRequest = { mechanicMenuExpanded = false }
                            ) {
                                employees.forEach { emp ->
                                    DropdownMenuItem(
                                        text = { Text("${emp.name} (${emp.role})") },
                                        onClick = {
                                            selectedMechanic = emp
                                            mechanicMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = laborString,
                            onValueChange = { laborString = it },
                            label = { Text("Labor Charges / Service Fee ($)") },
                            modifier = Modifier.fillMaxWidth().testTag("labor_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true
                        )
                    }

                    // Dynamic checklist of parts added to the vehicle
                    item {
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        Text(
                            text = "Parts / Products Applied",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    if (parts.isEmpty()) {
                        item {
                            Text(
                                "No inventory parts available to select.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    } else {
                        items(parts) { part ->
                            val currentQty = selectedPartsQuantities[part.id] ?: 0
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(part.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${part.brand} • $${part.unitPrice} each • Stock: ${part.stockQuantity}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            if (currentQty > 0) {
                                                selectedPartsQuantities[part.id] = currentQty - 1
                                                if (selectedPartsQuantities[part.id] == 0) {
                                                    selectedPartsQuantities.remove(part.id)
                                                }
                                            }
                                        },
                                        enabled = currentQty > 0
                                    ) {
                                        Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Decrement quantity")
                                    }

                                    Text(
                                        text = currentQty.toString(),
                                        modifier = Modifier.padding(horizontal = 8.dp),
                                        fontWeight = FontWeight.Bold
                                    )

                                    IconButton(
                                        onClick = {
                                            if (currentQty < part.stockQuantity) {
                                                selectedPartsQuantities[part.id] = currentQty + 1
                                            }
                                        },
                                        enabled = currentQty < part.stockQuantity
                                    ) {
                                        Icon(Icons.Default.AddCircleOutline, contentDescription = "Increment quantity")
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Payment Status", fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Unpaid")
                                Switch(
                                    checked = isPaid,
                                    onCheckedChange = { isPaid = it },
                                    modifier = Modifier.padding(horizontal = 8.dp).testTag("payment_status_switch")
                                )
                                Text("Paid")
                            }
                        }
                    }
                }

                // Billing breakdown footer inside dialog
                val labor = laborString.toDoubleOrNull() ?: 0.0
                val grandTotal = labor + partsCost
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Labor: $${String.format("%.2f", labor)}", style = MaterialTheme.typography.bodySmall)
                            Text("Parts Subtotal: $${String.format("%.2f", partsCost)}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            text = "Grand Total: $${String.format("%.2f", grandTotal)}",
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Dialog Buttons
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
                            if (vehicleNum.isNotBlank() && model.isNotBlank() && owner.isNotBlank() && contact.isNotBlank() && selectedMechanic != null) {
                                // Transform selections to entity CrossRef list
                                val partsList = selectedPartsQuantities.entries.map { (partId, qty) ->
                                    val part = parts.find { it.id == partId }!!
                                    JobCardPart(
                                        jobCardId = 0, // generated by insert
                                        partId = partId,
                                        partName = part.name,
                                        partBrand = part.brand,
                                        quantityUsed = qty,
                                        unitPrice = part.unitPrice
                                    )
                                }
                                onSave(
                                    vehicleNum,
                                    model,
                                    owner,
                                    contact,
                                    address,
                                    desc,
                                    selectedMechanic!!.id,
                                    selectedMechanic!!.name,
                                    labor,
                                    partsCost,
                                    partsList,
                                    isPaid
                                )
                            }
                        },
                        modifier = Modifier.testTag("submit_job_card"),
                        enabled = vehicleNum.isNotBlank() && model.isNotBlank() && owner.isNotBlank() && contact.isNotBlank() && selectedMechanic != null
                    ) {
                        Text("Save Entry")
                    }
                }
            }
        }
    }
}

@Composable
fun JobCardDetailDialog(
    jobCardWithParts: JobCardWithParts,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val jc = jobCardWithParts.jobCard
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(jc.vehicleNumber, fontWeight = FontWeight.Black)
                Text(jc.vehicleModel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Text("Owner Details", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    Text("Name: ${jc.ownerName}")
                    Text("Phone: ${jc.customerContact}")
                    if (jc.address.isNotBlank()) {
                        Text("Address: ${jc.address}")
                    }
                }
                item {
                    Divider()
                }
                item {
                    Text("Assigned Mechanic", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    Text(jc.assignedMechanicName)
                }
                item {
                    Divider()
                }
                item {
                    Text("Service Description", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    Text(jc.serviceDescription)
                }

                if (jobCardWithParts.partsUsed.isNotEmpty()) {
                    item {
                        Divider()
                        Text("Parts Replaced", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    }
                    items(jobCardWithParts.partsUsed) { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${item.partName} (${item.quantityUsed}x)", style = MaterialTheme.typography.bodySmall)
                            Text("$${String.format("%.2f", item.unitPrice * item.quantityUsed)}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                item {
                    Divider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Labor Charges:")
                        Text("$${String.format("%.2f", jc.totalLaborCharges)}")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Parts Cost:")
                        Text("$${String.format("%.2f", jc.totalPartsCost)}")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Billed:", fontWeight = FontWeight.Bold)
                        Text("$${String.format("%.2f", jc.totalBillAmount)}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            Row {
                TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                    Text("Delete Card")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onDismiss) {
                    Text("Close")
                }
            }
        }
    )
}

@Composable
fun PartDetailDialog(
    part: Part,
    onDismiss: () -> Unit,
    onUpdateStock: (newStock: Int) -> Unit,
    onDelete: () -> Unit
) {
    var stockString by remember { mutableStateOf(part.stockQuantity.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(part.name, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Brand: ${part.brand}")
                Text("Condition: ${part.conditionType}")
                Text("Warranty: ${part.warrantyPeriod}")
                Text("Unit Price: $${String.format("%.2f", part.unitPrice)}")
                if (part.notes.isNotBlank()) {
                    Text("Description: ${part.notes}", style = MaterialTheme.typography.bodySmall)
                }
                Divider(modifier = Modifier.padding(vertical = 4.dp))
                OutlinedTextField(
                    value = stockString,
                    onValueChange = { stockString = it },
                    label = { Text("Update Stock Quantity") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Row {
                TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                    Text("Delete Part")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    val nStock = stockString.toIntOrNull()
                    if (nStock != null) onUpdateStock(nStock)
                }) {
                    Text("Update Stock")
                }
            }
        }
    )
}

@Composable
fun AddPartDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, brand: String, qty: Int, cond: String, price: Double, warranty: String, notes: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var qtyString by remember { mutableStateOf("") }
    var priceString by remember { mutableStateOf("") }
    var warranty by remember { mutableStateOf("None") }
    var notes by remember { mutableStateOf("") }

    // Condition Selector
    val conditions = listOf("New", "Old", "Reconditioned", "Used")
    var selectedCondition by remember { mutableStateOf(conditions[0]) }
    var condMenuExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Inventory Part", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Part Name") }, singleLine = true)
                OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Company / Brand") }, singleLine = true)
                OutlinedTextField(value = qtyString, onValueChange = { qtyString = it }, label = { Text("Initial Stock Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(value = priceString, onValueChange = { priceString = it }, label = { Text("Unit Retail Price ($)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(value = warranty, onValueChange = { warranty = it }, label = { Text("Warranty / Guarantee") }, singleLine = true)
                
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { condMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Condition: $selectedCondition")
                    }
                    DropdownMenu(expanded = condMenuExpanded, onDismissRequest = { condMenuExpanded = false }) {
                        conditions.forEach { cond ->
                            DropdownMenuItem(text = { Text(cond) }, onClick = {
                                selectedCondition = cond
                                condMenuExpanded = false
                            })
                        }
                    }
                }

                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Internal Description/Notes") }, minLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = qtyString.toIntOrNull() ?: 0
                    val price = priceString.toDoubleOrNull() ?: 0.0
                    if (name.isNotBlank() && brand.isNotBlank()) {
                        onSave(name, brand, qty, selectedCondition, price, warranty, notes)
                    }
                },
                enabled = name.isNotBlank() && brand.isNotBlank()
            ) {
                Text("Add to Stock")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddToolDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, qty: Int, status: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var qtyString by remember { mutableStateOf("1") }
    
    val statuses = listOf("Active", "In Repair", "Damaged")
    var selectedStatus by remember { mutableStateOf(statuses[0]) }
    var statusMenuExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Tool or Equipment", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Equipment Name") }, singleLine = true)
                OutlinedTextField(value = qtyString, onValueChange = { qtyString = it }, label = { Text("Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { statusMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Status: $selectedStatus")
                    }
                    DropdownMenu(expanded = statusMenuExpanded, onDismissRequest = { statusMenuExpanded = false }) {
                        statuses.forEach { s ->
                            DropdownMenuItem(text = { Text(s) }, onClick = {
                                selectedStatus = s
                                statusMenuExpanded = false
                            })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = qtyString.toIntOrNull() ?: 1
                    if (name.isNotBlank()) {
                        onSave(name, qty, selectedStatus)
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text("Add Tool")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddCustomerDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, vehicleNum: String, vehicleModel: String, address: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var vehicleNum by remember { mutableStateOf("") }
    var vehicleModel by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Customer Profile", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Customer Name") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number (Key Contact)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true)
                OutlinedTextField(value = vehicleNum, onValueChange = { vehicleNum = it.uppercase() }, label = { Text("Primary Vehicle License No.") }, singleLine = true)
                OutlinedTextField(value = vehicleModel, onValueChange = { vehicleModel = it }, label = { Text("Vehicle Make & Model") }, singleLine = true)
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Residential Address") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.isNotBlank() && vehicleNum.isNotBlank()) {
                        onSave(name, phone, vehicleNum, vehicleModel, address)
                    }
                },
                enabled = name.isNotBlank() && phone.isNotBlank()
            ) {
                Text("Save Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddEmployeeDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, role: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Assistant mechanic") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Recruit Mechanic/Staff", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true)
                OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role / Designation") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        onSave(name, phone, role)
                    }
                },
                enabled = name.isNotBlank() && phone.isNotBlank()
            ) {
                Text("Employ Mechanic")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun CustomerDetailDialog(
    customer: Customer,
    customerJobs: List<JobCardWithParts>,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val totalBill = customerJobs.sumOf { it.jobCard.totalBillAmount }
    val paidCount = customerJobs.count { it.jobCard.isPaid }
    val unpaidCount = customerJobs.count { !it.jobCard.isPaid }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(customer.name, fontWeight = FontWeight.Bold)
                Text(customer.phone, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text("Default Vehicle Details", fontWeight = FontWeight.Bold)
                    Text("License: ${customer.vehicleNumber}")
                    Text("Model: ${customer.vehicleModel}")
                    if (customer.address.isNotBlank()) {
                        Text("Address: ${customer.address}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                item {
                    Divider()
                }
                item {
                    Text("Billing Ledger Summary", fontWeight = FontWeight.Bold)
                    Text("Total Visits: ${customerJobs.size}")
                    Text("Total Billed: $${String.format("%.2f", totalBill)}")
                    Text("Paid Jobs: $paidCount  |  Dues Pending: $unpaidCount")
                }
                item {
                    Divider()
                    Text("Service Visits History", fontWeight = FontWeight.Bold)
                }
                if (customerJobs.isEmpty()) {
                    item {
                        Text("No recorded jobs for this customer.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                } else {
                    items(customerJobs) { item ->
                        val j = item.jobCard
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(j.date)), fontWeight = FontWeight.Bold)
                                    Text("$${String.format("%.2f", j.totalBillAmount)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                                }
                                Text("Performed by: ${j.assignedMechanicName}", style = MaterialTheme.typography.bodySmall)
                                Text(j.serviceDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row {
                TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                    Text("Remove Profile")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onDismiss) {
                    Text("Close")
                }
            }
        }
    )
}

@Composable
fun EmployeeDetailDialog(
    employee: Employee,
    employeeJobs: List<JobCardWithParts>,
    salaries: List<SalaryPayment>,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val totalRevenueGenerated = employeeJobs.sumOf { it.jobCard.totalBillAmount }
    val totalLaborOnly = employeeJobs.sumOf { it.jobCard.totalLaborCharges }
    val totalSalaryPaid = salaries.sumOf { it.amountPaid }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(employee.name, fontWeight = FontWeight.Bold)
                Text(employee.role, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text("Contact: ${employee.phone}")
                }
                item {
                    Divider()
                }
                item {
                    Text("Performance Tracker", fontWeight = FontWeight.Bold)
                    Text("Jobs Completed: ${employeeJobs.size}")
                    Text("Total Billed Revenue: $${String.format("%.2f", totalRevenueGenerated)}")
                    Text("Labor Charges Billed: $${String.format("%.2f", totalLaborOnly)}")
                    Text("Total Salary Disbursed: $${String.format("%.2f", totalSalaryPaid)}")
                }
                item {
                    Divider()
                    Text("Assigned Tasks History Log", fontWeight = FontWeight.Bold)
                }
                if (employeeJobs.isEmpty()) {
                    item {
                        Text("No jobs completed by this mechanic yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                } else {
                    items(employeeJobs) { item ->
                        val j = item.jobCard
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(j.vehicleNumber, fontWeight = FontWeight.Bold)
                                    Text("$${String.format("%.2f", j.totalBillAmount)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                                Text("Vehicle: ${j.vehicleModel}", style = MaterialTheme.typography.bodySmall)
                                Text("Date: ${SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(j.date))}", style = MaterialTheme.typography.bodySmall)
                                Text(j.serviceDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row {
                TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                    Text("Terminate Employment")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onDismiss) {
                    Text("Close")
                }
            }
        }
    )
}

@Composable
fun AddRentDialog(
    onDismiss: () -> Unit,
    onSave: (type: String, amount: Double) -> Unit
) {
    var amountString by remember { mutableStateOf("") }
    val rentTypes = listOf("Garage Rent", "Shop Rent", "Electricity Bill", "Water Utilities", "Equipment Rent", "Office Rent")
    var selectedRentType by remember { mutableStateOf(rentTypes[0]) }
    var menuExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Business Rent/Expense", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { menuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Expense Category: $selectedRentType")
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        rentTypes.forEach { r ->
                            DropdownMenuItem(text = { Text(r) }, onClick = {
                                selectedRentType = r
                                menuExpanded = false
                            })
                        }
                    }
                }

                OutlinedTextField(
                    value = amountString,
                    onValueChange = { amountString = it },
                    label = { Text("Amount Paid ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountString.toDoubleOrNull() ?: 0.0
                    if (amount > 0) onSave(selectedRentType, amount)
                }
            ) {
                Text("Record Payment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddSalaryDialog(
    employees: List<Employee>,
    onDismiss: () -> Unit,
    onSave: (employeeId: Int, name: String, amount: Double) -> Unit
) {
    var amountString by remember { mutableStateOf("") }
    var selectedEmployee by remember { mutableStateOf<Employee?>(if (employees.isNotEmpty()) employees.first() else null) }
    var menuExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Disburse Employee Salary", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (employees.isEmpty()) {
                    Text("No registered employees to disburse salary to. Add employees in the Contact Directory first.", color = MaterialTheme.colorScheme.error)
                } else {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { menuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Staff: ${selectedEmployee?.name ?: "Select Staff"}")
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            employees.forEach { emp ->
                                DropdownMenuItem(text = { Text("${emp.name} (${emp.role})") }, onClick = {
                                    selectedEmployee = emp
                                    menuExpanded = false
                                })
                            }
                        }
                    }

                    OutlinedTextField(
                        value = amountString,
                        onValueChange = { amountString = it },
                        label = { Text("Disbursed Salary Amount ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountString.toDoubleOrNull() ?: 0.0
                    if (amount > 0 && selectedEmployee != null) {
                        onSave(selectedEmployee!!.id, selectedEmployee!!.name, amount)
                    }
                },
                enabled = selectedEmployee != null && amountString.isNotBlank()
            ) {
                Text("Disburse")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
