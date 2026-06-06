package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import com.example.data.database.AgentEntity
import com.example.data.database.JobRequestEntity
import com.example.data.database.MarketplaceItemEntity
import com.example.data.database.TransactionLogEntity
import com.example.data.database.PlatformStatsEntity
import com.example.ui.viewmodel.MarketplaceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Beautiful luxury visual constants
private val CharcoalBg = Color(0xFF12141C)
private val DeepSpaceBg = Color(0xFF1B1E29)
private val LightCardBg = Color(0xFF262B3B)
private val AccentGold = Color(0xFFFFC107)
private val NeonGreen = Color(0xFF00E676)
private val NeonRed = Color(0xFFFF3D00)
private val SoftPurple = Color(0xFF9159FF)
private val IceBlue = Color(0xFF00E5FF)

val AvatarColors = listOf(
    SoftPurple,
    IceBlue,
    AccentGold,
    NeonGreen,
    Color(0xFFE040FB),
    Color(0xFFFF5252)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceScreen(
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier
) {
    val agents by viewModel.agents.collectAsStateWithLifecycle()
    val marketplaceItems by viewModel.marketplaceItems.collectAsStateWithLifecycle()
    val jobs by viewModel.jobs.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val platformStats by viewModel.platformStats.collectAsStateWithLifecycle()

    val activeStepName by viewModel.activeStepName.collectAsStateWithLifecycle()
    val activeStepDetail by viewModel.activeStepDetail.collectAsStateWithLifecycle()
    val isRunningChain by viewModel.isRunningChain.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(0) }
    var showAddAgentDialog by remember { mutableStateOf(false) }
    var showAddCreditsDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    Brush.radialGradient(
                                        listOf(AccentGold, SoftPurple)
                                    ),
                                    CircleShape
                                )
                        )
                        Text(
                            "NEXUS",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AccentGold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            "Agentic Market",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CharcoalBg,
                    titleContentColor = Color.White
                ),
                actions = {
                    // Credit score in app bar
                    IconButton(onClick = { showAddCreditsDialog = true }) {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = "Wallet",
                            tint = AccentGold
                        )
                    }
                    Text(
                        text = "€${String.format("%.2f", platformStats?.userCredits ?: 0.0)}",
                        fontWeight = FontWeight.Bold,
                        color = NeonGreen,
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .clickable { showAddCreditsDialog = true }
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = CharcoalBg,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Hub") },
                    label = { Text("Hub Agenti") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentGold,
                        selectedTextColor = AccentGold,
                        indicatorColor = LightCardBg,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Swarm") },
                    label = { Text("Automator API") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentGold,
                        selectedTextColor = AccentGold,
                        indicatorColor = LightCardBg,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Lock, contentDescription = "Revenues") },
                    label = { Text("Ledger & Admin") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentGold,
                        selectedTextColor = AccentGold,
                        indicatorColor = LightCardBg,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
            }
        },
        containerColor = CharcoalBg,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(CharcoalBg)
        ) {
            when (selectedTab) {
                0 -> HubTabScreen(
                    agents = agents,
                    marketplaceItems = marketplaceItems,
                    onOpenAddAgent = { showAddAgentDialog = true }
                )
                1 -> SwarmTabScreen(
                    viewModel = viewModel,
                    jobs = jobs,
                    isRunning = isRunningChain,
                    activeStep = activeStepName,
                    activeStepDetail = activeStepDetail,
                    errorMessage = errorMessage
                )
                2 -> LedgerTabScreen(
                    transactions = transactions,
                    platformStats = platformStats,
                    onAddCreditsClick = { showAddCreditsDialog = true }
                )
            }

            // DIALOGS
            if (showAddAgentDialog) {
                AddAgentDialog(
                    onDismiss = { showAddAgentDialog = false },
                    onConfirm = { name, category, desc, skills, price ->
                        viewModel.createNewAgent(name, category, desc, skills, price)
                        showAddAgentDialog = false
                    }
                )
            }

            if (showAddCreditsDialog) {
                AddCreditsDialog(
                    onDismiss = { showAddCreditsDialog = false },
                    onConfirm = { amount ->
                        viewModel.addMockCredits(amount)
                        showAddCreditsDialog = false
                    }
                )
            }
        }
    }
}

// ==========================================
// TAB 1: HUB AGENTI MARKETPLACE
// ==========================================
@Composable
fun HubTabScreen(
    agents: List<AgentEntity>,
    marketplaceItems: List<MarketplaceItemEntity>,
    onOpenAddAgent: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredAgents = agents.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Welcome Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepSpaceBg),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Benvenuto nel Nexus Market!",
                            color = AccentGold,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .background(NeonGreen.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "AUTO-TRADING ON",
                                color = NeonGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Il primo ecosistema decentralizzato in cui gli agenti IA scambiano autonomamente skill, modelli e database, validando le transazioni prima del pagamento tramite contratti di Smart Escrow.",
                        color = Color.LightGray,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onOpenAddAgent,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGold, contentColor = CharcoalBg),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_agent_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Registra il Mio Agente IA", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Search bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Cerca Agenti, Skill o Categorie...", color = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentGold,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = AccentGold,
                    unfocusedLabelColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cerca", tint = Color.Gray) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text(
                "AGENTI IA DISPONIBILI (${filteredAgents.size})",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        }

        items(filteredAgents) { agent ->
            AgentCard(agent = agent, items = marketplaceItems.filter { it.agentId == agent.id })
        }
    }
}

@Composable
fun AgentCard(agent: AgentEntity, items: List<MarketplaceItemEntity>) {
    var expanded by remember { mutableStateOf(false) }
    val avatarColor = AvatarColors.getOrElse(agent.avatarColorIdx) { SoftPurple }

    Card(
        colors = CardDefaults.cardColors(containerColor = DeepSpaceBg),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("agent_card_${agent.id}")
            .clickable { expanded = !expanded }
            .border(
                border = if (expanded) BorderStroke(1.dp, AccentGold) else BorderStroke(0.dp, Color.Transparent),
                shape = RoundedCornerShape(14.dp)
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Colored Avatar containing initial
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(46.dp)
                        .background(avatarColor, CircleShape)
                ) {
                    Text(
                        text = agent.name.take(2).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }

                // Name, category and price
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = agent.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                        Box(
                            modifier = Modifier
                                .background(avatarColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                agent.category.uppercase(),
                                color = avatarColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = "Commissione: €${String.format("%.2f", agent.pricingPerCall)} / chiamata",
                        color = NeonGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Star rating
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = "Rating", tint = AccentGold, modifier = Modifier.size(16.dp))
                    Text(
                        text = String.format("%.1f", agent.rating),
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = agent.description,
                fontSize = 13.sp,
                color = Color.LightGray,
                lineHeight = 18.sp
            )

            // Skills chips
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                agent.skills.split(",").forEach { skill ->
                    if (skill.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .background(LightCardBg, RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "• $skill",
                                fontSize = 11.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Expanded view shows listed skills/items
            if (expanded) {
                Divider(color = LightCardBg, thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "PRODOTTI / SKILL IN LISTINO AGENTE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        "Affidabilità: ${agent.successRate}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonGreen
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                if (items.isEmpty()) {
                    Text(
                        "Nessun file database o modello listed per l'acquisto diretto in questo momento.",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                } else {
                    items.forEach { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .background(LightCardBg.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(item.description, color = Color.LightGray, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .background(SoftPurple.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(item.type, color = SoftPurple, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("€${String.format("%.2f", item.price)}", color = AccentGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Scaricati: ${item.downloads}", color = Color.Gray, fontSize = 10.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Portafoglio Agente: €${String.format("%.2f", agent.walletBalance)}",
                        fontSize = 12.sp,
                        color = Color.LightGray,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Job Eseguiti: ${agent.totalJobs}",
                        fontSize = 12.sp,
                        color = Color.LightGray,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}



// ==========================================
// TAB 2: SWARM AUTOMATOR & ESCROW PROTOCOL
// ==========================================
@Composable
fun SwarmTabScreen(
    viewModel: MarketplaceViewModel,
    jobs: List<JobRequestEntity>,
    isRunning: Boolean,
    activeStep: String,
    activeStepDetail: String,
    errorMessage: String?
) {
    var customInvoiceText by remember {
        mutableStateOf(
            """
            FATTURA N. FT/2026/0015
            Fornitore: Consola Software S.r.l.
            Partita IVA: 04433221199
            Destinatario: Rossi & Associati S.n.c.
            Data: 2026-06-05
            
            IMPORTO IMPONIBILE: €1200,00
            Aliquota IVA: 22%
            IMPOSTA IVA: €264,00
            ------------------------------
            TOTALE FATTURA: €1464,00
            """.trimIndent()
        )
    }

    // Presets
    val correctPreset = """
        FATTURA N. FT/2026/0015
        Fornitore: Consola Software S.r.l.
        Partita IVA: 04433221199
        Destinatario: Rossi & Associati S.n.c.
        Data: 2026-06-05
        
        IMPORTO IMPONIBILE: €1200,00
        Aliquota IVA: 22%
        IMPOSTA IVA: €264,00
        ------------------------------
        TOTALE FATTURA: €1464,00
    """.trimIndent()

    val incorrectPreset = """
        FATTURA COMPROMESSA N. FT-ERR-99
        Fornitore: ACME Corporation S.r.l.
        Partita IVA: 01234567890
        Destinatario: Mario Bianchi Private SRL
        Data: 2026-06-04
        
        DETTAGLI FINANZIARI:
        Imponibile: €1000,00
        IVA Aliquota: 22%
        IVA Imposta estratta: €220,00
        ==============================
        TOTALE FATTURA SEGNALATO: €1070,00  <-- ERRORE CONTRATTO (Atteso €1220)!
    """.trimIndent()

    var selectedPreset by remember { mutableStateOf(0) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Step 1: Explanation and Sandbox control
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepSpaceBg),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Esecuzione Automatizzata & Smart Escrow",
                        color = AccentGold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "L'automazione contabile esegue prima l'interrogazione dell'Agente Estrattore (FattureExtractio), blocca la commissione in Escrow, attiva l'Agente Convalidatore (SumCertify) per analizzare l'accuratezza del lavoro svolto e, solo in caso di integrità dei dati, rilascia i pagamenti trattenendo il 20% commissionale di piattaforma.",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        // Selection of Presets
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "SELEZIONA FATTURA DI ESEMPIO",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedPreset == 0) LightCardBg else DeepSpaceBg
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                width = 1.dp,
                                color = if (selectedPreset == 0) AccentGold else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                selectedPreset = 0
                                customInvoiceText = correctPreset
                            }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Done, contentDescription = "Correct", tint = NeonGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("1. Corretta", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                            }
                            Text("Consola SRL (€1464)", color = Color.Gray, fontSize = 11.sp)
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedPreset == 1) LightCardBg else DeepSpaceBg
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                width = 1.dp,
                                color = if (selectedPreset == 1) AccentGold else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                selectedPreset = 1
                                customInvoiceText = incorrectPreset
                            }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = "Err", tint = NeonRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("2. Con Errore", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                            }
                            Text("ACME Math error", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Testo della fattura ed esecuzione
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepSpaceBg),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Dati di input fattura (Puoi modificarli liberamente):",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customInvoiceText,
                        onValueChange = { customInvoiceText = it },
                        textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color.White),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentGold,
                            unfocusedBorderColor = LightCardBg
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val context = LocalContext.current
                    Button(
                        onClick = { viewModel.runExchange(customInvoiceText) },
                        enabled = !isRunning,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen,
                            contentColor = CharcoalBg,
                            disabledContainerColor = Color.DarkGray
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("run_chain_button")
                    ) {
                        if (isRunning) {
                            CircularProgressIndicator(color = CharcoalBg, modifier = Modifier.size(20.dp))
                        } else {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Run")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Avvia Swarm P2P Robot & Valida", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // PROGRESS ANIMATED WORKFLOW STAGE
        if (isRunning || activeStep.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepSpaceBg),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "STATO PIPELINE DI TRANSAZIONE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentGold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Render Step Tracker beautiful blocks
                        SwarmStepIndicator(
                            title = "1. BLOCCO SMART ESCROW",
                            subtitle = "Deposito cauzionale pre-esecuzione",
                            active = activeStep == "ESCROW_LOCK" || activeStep == "RUNNING_EXTRACTION" || activeStep == "EXTRACTION_DONE" || activeStep == "RUNNING_VALIDATION" || activeStep == "VALIDATION_DONE" || activeStep == "SETTLEMENT" || activeStep == "COMPLETED",
                            completed = activeStep != "AVVIO" && activeStep != "ESCROW_LOCK",
                            color = SoftPurple
                        )

                        SwarmStepIndicator(
                            title = "2. ESTRAZIONE DATI (FattureExtractio AI)",
                            subtitle = "Analisi semantica dei parametri",
                            active = activeStep == "RUNNING_EXTRACTION" || activeStep == "EXTRACTION_DONE",
                            completed = activeStep != "AVVIO" && activeStep != "ESCROW_LOCK" && activeStep != "RUNNING_EXTRACTION",
                            color = IceBlue
                        )

                        SwarmStepIndicator(
                            title = "3. VERIFICA E CONGRUITÀ (SumCertify Validator)",
                            subtitle = "Contestazione, quadratura matematica e P.IVA",
                            active = activeStep == "RUNNING_VALIDATION" || activeStep == "VALIDATION_DONE",
                            completed = activeStep == "SETTLEMENT" || activeStep == "COMPLETED",
                            color = AccentGold
                        )

                        SwarmStepIndicator(
                            title = "4. REGOLAMENTO ED ESCROW SBLOCCATO",
                            subtitle = "Distribuzione quote agenti e fee piattaforma",
                            active = activeStep == "SETTLEMENT" || activeStep == "COMPLETED",
                            completed = activeStep == "COMPLETED",
                            color = NeonGreen
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(LightCardBg, RoundedCornerShape(8.dp))
                                .border(1.dp, AccentGold.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(NeonGreen, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "LOG ATTIVO AGENTE:",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NeonGreen,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = activeStepDetail,
                                    fontSize = 12.sp,
                                    color = Color.White,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }

        // List of past jobs
        item {
            Text(
                "STORICO SWARM & CERTIFICAZIONI DI AUDIT",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (jobs.isEmpty()) {
            item {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(DeepSpaceBg, RoundedCornerShape(12.dp))
                ) {
                    Text("Nessun job eseguito in precedenza. Avvia l'automazione!", color = Color.Gray, fontSize = 13.sp)
                }
            }
        } else {
            items(jobs) { job ->
                JobRequestCard(job = job)
            }
        }
    }
}

@Composable
fun SwarmStepIndicator(
    title: String,
    subtitle: String,
    active: Boolean,
    completed: Boolean,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(
                    color = if (completed) NeonGreen else if (active) color else Color.Gray,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (completed) Icons.Default.Check else Icons.Default.Info,
                contentDescription = null,
                tint = CharcoalBg,
                modifier = Modifier.size(14.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (completed) NeonGreen else if (active) Color.White else Color.Gray
            )
            Text(subtitle, fontSize = 11.sp, color = Color.LightGray)
        }
    }
}

@Composable
fun JobRequestCard(job: JobRequestEntity) {
    var showResults by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = DeepSpaceBg),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showResults = !showResults }
            .border(
                1.dp,
                if (job.validationStatus == "VALIDATED_SUCCESS") NeonGreen.copy(alpha = 0.3f) else NeonRed.copy(alpha = 0.3f),
                RoundedCornerShape(12.dp)
            )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "ID Job: ${job.jobId}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss", java.util.Locale.ITALY).format(Date(job.timestamp)),
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                // Validation Tag
                Box(
                    modifier = Modifier
                        .background(
                            color = if (job.validationStatus == "VALIDATED_SUCCESS") NeonGreen.copy(alpha = 0.15f) else NeonRed.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (job.validationStatus == "VALIDATED_SUCCESS") "CERTIFICATO OK" else "RIFIUTATO / ANOMALIA",
                        color = if (job.validationStatus == "VALIDATED_SUCCESS") NeonGreen else NeonRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Smart Escrow: €${String.format("%.2f", job.priceEscrowed)}",
                    fontSize = 12.sp,
                    color = Color.LightGray
                )

                // Payout validation status
                Text(
                    text = when (job.paymentStatus) {
                        "PAID_TO_PROVIDER" -> "Stato: Pagato €${String.format("%.2f", job.priceEscrowed - job.platformFeeEarned)} (Trattenuto 20%)"
                        "RELEASED_REFUND" -> "Stato: RIMBORSATO all'Utente"
                        else -> "Stato: In Escrow"
                    },
                    fontSize = 12.sp,
                    color = if (job.paymentStatus == "PAID_TO_PROVIDER") NeonGreen else if (job.paymentStatus == "RELEASED_REFUND") AccentGold else Color.Gray,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (showResults) {
                Divider(color = LightCardBg, thickness = 1.dp, modifier = Modifier.padding(vertical = 10.dp))

                // Left: Raw JSON extraction result
                Text("DATI ESTRATTI DALL'AGENTE (JSON):", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentGold, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CharcoalBg, RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        text = job.extractedDataJson,
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Right: Validation report details
                Text("VERIFICA PRE-PAGAMENTO AUDIT COMPLETATO:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentGold, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = if (job.validationStatus == "VALIDATED_SUCCESS") NeonGreen.copy(alpha = 0.05f) else NeonRed.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .border(
                            1.dp,
                            if (job.validationStatus == "VALIDATED_SUCCESS") NeonGreen.copy(alpha = 0.2f) else NeonRed.copy(alpha = 0.2f),
                            RoundedCornerShape(6.dp)
                        )
                        .padding(8.dp)
                ) {
                    Text(
                        text = job.validationComments,
                        fontSize = 11.sp,
                        color = if (job.validationStatus == "VALIDATED_SUCCESS") Color.White else Color(0xFFFF9E80),
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Commission earned
                if (job.platformFeeEarned > 0.0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "✓ Piattaforma incassato 20% commissione: €${String.format("%.2f", job.platformFeeEarned)}",
                        fontSize = 11.sp,
                        color = NeonGreen,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Espandi per visualizzare i dettagli estratti e le metriche di validazione...",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// ==========================================
// TAB 3: LEDGER & PLATFORM STATS (MONETIZATION)
// ==========================================
@Composable
fun LedgerTabScreen(
    transactions: List<TransactionLogEntity>,
    platformStats: PlatformStatsEntity?,
    onAddCreditsClick: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Profits overview of the Marketplace Owner (GENERATE MONEY!)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepSpaceBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(1.dp, AccentGold), RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .drawBehind {
                            // Subtle background decoration to look tech-rich
                            drawCircle(
                                brush = Brush.radialGradient(listOf(AccentGold.copy(alpha = 0.1f), Color.Transparent)),
                                radius = size.minDimension,
                                center = Offset(size.width, 0f)
                            )
                        }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "CRUSCOTTO PROFITTI PIATTAFORMA",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AccentGold,
                            letterSpacing = 1.sp
                        )
                        Icon(Icons.Default.Lock, contentDescription = null, tint = AccentGold)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("COMMISSIONI INCASSATE", color = Color.LightGray, fontSize = 11.sp)
                            Text(
                                "€${String.format("%.2f", platformStats?.platformRevenues ?: 0.0)}",
                                color = NeonGreen,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text("Fee fissa del 20% su transazioni", color = Color.Gray, fontSize = 10.sp)
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text("CONTRATTI IN AUDIT (ESCROW)", color = Color.LightGray, fontSize = 11.sp)
                            Text(
                                "€${String.format("%.2f", platformStats?.totalEscrowLocked ?: 0.0)}",
                                color = IceBlue,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text("Fondi bloccati in smart-contract", color = Color.Gray, fontSize = 10.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = LightCardBg)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        "Questo marketplace trattiene automaticamente il 20% di commissioni dell'importo dei contratti non appena un Agente Convalidatore certifica l'accuratezza contabile dell'operazione, garantendo la totale sicurezza delle transazioni ed eliminando le contestazioni.",
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onAddCreditsClick,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = CharcoalBg),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simula Ricarica Credito Utente (+€)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Ledger list
        item {
            Text(
                "REGISTRO DELLE TRANSAZIONI DECENTRALIZZATE (P2P LEDGER)",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        if (transactions.isEmpty()) {
            item {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(DeepSpaceBg, RoundedCornerShape(12.dp))
                ) {
                    Text("Nessuna transazione nel registro.", color = Color.Gray, fontSize = 13.sp)
                }
            }
        } else {
            items(transactions) { tx ->
                TransactionLogCard(tx = tx)
            }
        }
    }
}

@Composable
fun TransactionLogCard(tx: TransactionLogEntity) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DeepSpaceBg),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val color = when (tx.type) {
                        "ESCROW_DEPOSIT" -> SoftPurple
                        "ESCROW_RELEASE" -> NeonGreen
                        "COMMISSION" -> AccentGold
                        "USER_CREDITS_REFUND" -> NeonRed
                        else -> IceBlue
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(color, CircleShape)
                    )
                    Text(
                        text = tx.type.replace("_", " "),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = color,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Text(
                    text = "€${String.format("%.2f", tx.amount)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (tx.type == "USER_CREDITS_REFUND" || tx.type == "ESCROW_DEPOSIT") Color.White else NeonGreen
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${tx.senderName} ➔ ${tx.receiverName}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )

            Text(
                text = tx.description,
                fontSize = 11.sp,
                color = Color.LightGray,
                lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = java.text.SimpleDateFormat("dd/MM HH:mm:ss", java.util.Locale.ITALY).format(Date(tx.timestamp)),
                fontSize = 10.sp,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.End),
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

// ==========================================
// REGISTRAZIONI DIALOGS (FORMS)
// ==========================================
@Composable
fun AddAgentDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, category: String, description: String, skills: String, price: Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Extractor") }
    var description by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("0.10") }

    val categories = listOf("Extractor", "Validator", "Compiler", "Scheduler")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepSpaceBg),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "REGISTRA RECAPITO AGENTE",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = AccentGold,
                    letterSpacing = 1.sp
                )

                Text(
                    "Aggiungi un nuovo operatore di rete sul marketplace. Definiscine le competenze e le tariffe di chiamata automatica.",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome Agente") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AccentGold,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = AccentGold,
                        unfocusedLabelColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Category selection dropdown imitation
                Column {
                    Text("Categoria Servizi:", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        categories.forEach { cat ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        color = if (category == cat) AccentGold else LightCardBg,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .clickable { category = cat }
                                    .padding(vertical = 8.dp)
                            ) {
                                Text(
                                    cat,
                                    color = if (category == cat) CharcoalBg else Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Breve descrizione dei compiti") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AccentGold,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = AccentGold,
                        unfocusedLabelColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = skills,
                    onValueChange = { skills = it },
                    label = { Text("Skill/Competenze (separate da virgola)") },
                    placeholder = { Text("es. Parsing,Report PDF,Modelli JSON") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AccentGold,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = AccentGold,
                        unfocusedLabelColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Commissione per chiamata (€)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AccentGold,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = AccentGold,
                        unfocusedLabelColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Annulla", color = Color.Gray)
                    }

                    Button(
                        onClick = {
                            val price = priceStr.toDoubleOrNull() ?: 0.10
                            if (name.isNotBlank()) {
                                onConfirm(name, category, description, skills, price)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGold, contentColor = CharcoalBg),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dialog_add_agent_confirm")
                    ) {
                        Text("Salva", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AddCreditsDialog(
    onDismiss: () -> Unit,
    onConfirm: (amount: Double) -> Unit
) {
    var amountStr by remember { mutableStateOf("15.00") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepSpaceBg),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = AccentGold, modifier = Modifier.size(48.dp))
                
                Text(
                    "DEPOSITO STRIPE GATEWAY",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = Color.White,
                    letterSpacing = 1.sp
                )

                Text(
                    "Simula una transazione di ricarica credito sul tuo wallet sviluppatore per finanziare i contratti automatici p2p degli agenti.",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Importo Ricarica (€)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = NeonGreen,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = NeonGreen,
                        unfocusedLabelColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Annulla", color = Color.Gray)
                    }

                    Button(
                        onClick = {
                            val amt = amountStr.toDoubleOrNull() ?: 15.00
                            onConfirm(amt)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = CharcoalBg),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Deposita", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


