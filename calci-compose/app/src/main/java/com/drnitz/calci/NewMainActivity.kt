package com.drnitz.calci

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

// ---------------------------------------------------------------------------
// Routes
// ---------------------------------------------------------------------------
@Serializable data object HomeNav : NavKey
@Serializable data object CalcNav : NavKey
@Serializable data object UnitsNav : NavKey
@Serializable data object HistoryNav : NavKey
@Serializable data object AccountNav : NavKey
@Serializable data object SettingsNav : NavKey
@Serializable data class ToolNav(val id: String) : NavKey

class NewMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { CalciTheme { CalciApp() } }
    }
}

private val NAccent = Color(0xFFFFC107)
private val NBg = Color(0xFF000000)
private val NPanel = Color(0xFF0B0B0B)
private val NBtn = Color(0xFF0E0E0E)
private val NBorder = Color(0xFF2C2C2C)
private val NMuted = Color(0xFF9E9E9E)

private val CalciColors = darkColorScheme(
    primary = NAccent,
    onPrimary = Color.Black,
    background = NBg,
    onBackground = Color.White,
    surface = NPanel,
    onSurface = Color.White,
    surfaceVariant = NBtn,
    onSurfaceVariant = NMuted,
    outline = NBorder
)

@Composable
fun CalciTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = CalciColors, content = content)
}

// ---------------------------------------------------------------------------
// Tools catalog
// ---------------------------------------------------------------------------
private data class ToolItem(val id: String, val name: String, val category: String, val glyph: String)

private val toolCatalog = listOf(
    ToolItem("calculator", "Calculator", "Math", "∑"),
    ToolItem("converter", "Unit converter", "Unit converters", "⇄"),
    ToolItem("history", "History", "Math", "◷"),
    ToolItem("percentage", "Percentage", "Algebra", "%"),
    ToolItem("ratio", "Ratio", "Algebra", "∶"),
    ToolItem("average", "Average", "Algebra", "∼"),
    ToolItem("equations", "Equations", "Algebra", "x²"),
    ToolItem("gcf", "GCF & LCM", "Algebra", "⊓"),
    ToolItem("combinations", "Combinations", "Algebra", "⊕"),
    ToolItem("prime", "Prime checker", "Algebra", "◇"),
    ToolItem("generator", "Number generator", "Algebra", "⁸"),
    ToolItem("proportion", "Proportion", "Algebra", "∷"),
    ToolItem("shapes", "Shapes", "Geometry", "▣"),
    ToolItem("bodies", "Bodies", "Geometry", "◭"),
    ToolItem("acceleration", "Acceleration", "Unit converters", "↗"),
    ToolItem("angle", "Angle", "Unit converters", "∠"),
    ToolItem("area", "Area", "Unit converters", "▤"),
    ToolItem("cooking", "Cooking", "Unit converters", "◔"),
    ToolItem("length", "Length", "Unit converters", "↔"),
    ToolItem("weight", "Weight", "Unit converters", "◉"),
    ToolItem("volume", "Volume", "Unit converters", "◒"),
    ToolItem("temperature", "Temperature", "Unit converters", "◍"),
    ToolItem("speed", "Speed", "Unit converters", "➤")
)

private val toolById = toolCatalog.associateBy { it.id }
private val toolCategories = listOf("Algebra", "Geometry", "Unit converters")
private val defaultFavorites = listOf(
    "calculator", "converter", "history", "percentage", "length",
    "weight", "volume", "temperature", "speed"
)

private fun toolKey(id: String): NavKey = when (id) {
    "calculator" -> CalcNav
    "converter" -> UnitsNav
    "history" -> HistoryNav
    "account" -> AccountNav
    else -> ToolNav(id)
}

private fun loadFavorites(context: Context): String =
    context.getSharedPreferences("calci_prefs", Context.MODE_PRIVATE)
        .getString("favorites", defaultFavorites.joinToString(",")) ?: defaultFavorites.joinToString(",")

private fun saveFavorites(context: Context, value: String) {
    context.getSharedPreferences("calci_prefs", Context.MODE_PRIVATE)
        .edit().putString("favorites", value).apply()
}

private fun loadEmail(context: Context): String? =
    context.getSharedPreferences("calci_prefs", Context.MODE_PRIVATE)
        .getString("email", null)

private fun saveEmail(context: Context, email: String?) {
    context.getSharedPreferences("calci_prefs", Context.MODE_PRIVATE)
        .edit().putString("email", email).apply()
}

// ---------------------------------------------------------------------------
// App shell: our own drawer + Navigation 3 back stack
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalciApp() {
    val backStack = rememberNavBackStack(HomeNav)
    val context = LocalContext.current
    val history = remember(context) { HistoryStore(context) }
    var email by remember { mutableStateOf(loadEmail(context)) }
    var drawerOpen by remember { mutableStateOf(false) }

    fun open(key: NavKey) {
        backStack.add(key)
        drawerOpen = false
    }

    Box(Modifier.fillMaxSize().background(NBg)) {
        NavDisplay(
            backStack = backStack,
            onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
            entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
            entryProvider = entryProvider {
                entry<HomeNav> {
                    HomeScreen(
                        email = email,
                        onOpen = { open(it) },
                        onMenu = { drawerOpen = true },
                        onAccount = { open(AccountNav) }
                    )
                }
                entry<CalcNav> {
                    CalculatorScreenNew(history, onMenu = { drawerOpen = true })
                }
                entry<UnitsNav> {
                    ConverterScreenNew(onMenu = { drawerOpen = true })
                }
                entry<HistoryNav> {
                    HistoryScreenNew(history, onMenu = { drawerOpen = true })
                }
                entry<AccountNav> {
                    AccountScreen(
                        email = email,
                        onBack = { backStack.removeLastOrNull() },
                        onSignIn = { value ->
                            email = value
                            saveEmail(context, value)
                        },
                        onSignOut = {
                            email = null
                            saveEmail(context, null)
                        }
                    )
                }
                entry<SettingsNav> {
                    SettingsScreen(onBack = { backStack.removeLastOrNull() }, onAccount = { open(AccountNav) })
                }
                entry<ToolNav> { key ->
                    SimpleToolScreen(id = key.id, onBack = { backStack.removeLastOrNull() })
                }
            }
        )

        if (drawerOpen) {
            Box(Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.7f))
                        .clickable { drawerOpen = false }
                )
                DrawerPanel(
                    email = email,
                    onOpen = { open(it) },
                    onClose = { drawerOpen = false }
                )
            }
        }
    }
}

@Composable
private fun DrawerPanel(email: String?, onOpen: (NavKey) -> Unit, onClose: () -> Unit) {
    Column(
        Modifier
            .fillMaxHeight()
            .width(280.dp)
            .background(NPanel)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AccountCircle, null, tint = NAccent)
            Spacer(Modifier.width(12.dp))
            Text(email ?: "Sign in", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))
        toolCategories.forEach { category ->
            Text(category, color = NMuted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp))
            toolCatalog.filter { it.category == category }.forEach { tool ->
                Text(
                    tool.name,
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(toolKey(tool.id)) }
                        .padding(vertical = 10.dp)
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Settings",
            color = Color.White,
            fontSize = 14.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpen(SettingsNav) }
                .padding(vertical = 10.dp)
        )
        Text("Close", color = NMuted, fontSize = 12.sp, modifier = Modifier.clickable(onClick = onClose))
    }
}

// ---------------------------------------------------------------------------
// Home: account header, search, draggable favorites, categorized tools
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    email: String?,
    onOpen: (NavKey) -> Unit,
    onMenu: () -> Unit,
    onAccount: () -> Unit
) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    var favoritesRaw by rememberSaveable { mutableStateOf(loadFavorites(context)) }
    val favorites = favoritesRaw.split(",").filter { it.isNotBlank() }

    fun updateFavorites(list: List<String>) {
        favoritesRaw = list.joinToString(",")
        saveFavorites(context, favoritesRaw)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Multi-Calci") },
                navigationIcon = { IconButton(onMenu) { Icon(Icons.Default.Menu, "Menu") } },
                actions = {
                    IconButton(onClick = onAccount) { Icon(Icons.Default.AccountCircle, "Account") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize().background(NBg),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onAccount)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(56.dp).border(1.dp, NBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AccountCircle, null, tint = Color.White)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("Account", color = NMuted, fontSize = 12.sp)
                        Text(email ?: "Sign in", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = NMuted) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    singleLine = true
                )
            }
            item {
                FavoritesCard(
                    favorites = favorites,
                    onReorder = { updateFavorites(it) },
                    onOpen = onOpen
                )
            }
            val filtered = toolCatalog.filter {
                it.name.contains(query, true) || it.category.contains(query, true)
            }
            toolCategories.forEach { category ->
                val items = filtered.filter { it.category == category }
                if (items.isNotEmpty()) {
                    item { Text(category, color = NMuted, fontSize = 14.sp, modifier = Modifier.padding(16.dp, 12.dp, 16.dp, 4.dp)) }
                    items(items) { tool -> ToolRow(tool, onOpen) }
                }
            }
        }
    }
}

@Composable
private fun ToolRow(tool: ToolItem, onOpen: (NavKey) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onOpen(toolKey(tool.id)) }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ToolIcon(tool, 48.dp)
        Spacer(Modifier.width(16.dp))
        Column {
            Text(tool.name, color = Color.White, fontSize = 16.sp)
            Text(tool.category, color = NMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ToolIcon(tool: ToolItem, size: androidx.compose.ui.unit.Dp) {
    Box(
        Modifier
            .size(size)
            .border(1.dp, NBorder, RoundedCornerShape(10.dp))
            .background(NBtn),
        contentAlignment = Alignment.Center
    ) {
        Text(tool.glyph, color = NAccent, fontSize = (size.value / 2.4).sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FavoritesCard(
    favorites: List<String>,
    onReorder: (List<String>) -> Unit,
    onOpen: (NavKey) -> Unit
) {
    var gridWidth by remember { mutableIntStateOf(0) }
    val cellHeight = with(LocalDensity.current) { 96.dp.toPx() }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .border(1.dp, NBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Star, null, tint = NMuted)
            Spacer(Modifier.width(12.dp))
            Text("Favorites", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))
        Column(Modifier.fillMaxWidth().onSizeChanged { gridWidth = it.width }) {
            favorites.chunked(3).forEachIndexed { rowIndex, row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEachIndexed { colIndex, id ->
                        RowScopeFavoriteCell(
                            index = rowIndex * 3 + colIndex,
                            id = id,
                            favorites = favorites,
                            cellWidth = if (gridWidth > 0) gridWidth / 3f else 0f,
                            cellHeight = cellHeight,
                            onReorder = onReorder,
                            onOpen = onOpen
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Drag to reorder", color = NMuted, fontSize = 12.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
}

@Composable
private fun RowScope.RowScopeFavoriteCell(
    index: Int,
    id: String,
    favorites: List<String>,
    cellWidth: Float,
    cellHeight: Float,
    onReorder: (List<String>) -> Unit,
    onOpen: (NavKey) -> Unit
) {
    val tool = toolById[id] ?: return
    var offset by remember { mutableStateOf(Offset.Zero) }
    var dragging by remember { mutableStateOf(false) }
    Column(
        Modifier
            .weight(1f)
            .graphicsLayer {
                translationX = offset.x
                translationY = offset.y
            }
            .alpha(if (dragging) 0.8f else 1f)
            .pointerInput(index) {
                detectDragGestures(
                    onDragStart = { dragging = true },
                    onDrag = { change, amount ->
                        offset += amount
                        change.consume()
                    },
                    onDragEnd = {
                        if (cellWidth > 0f && favorites.isNotEmpty()) {
                            val colDelta = (offset.x / cellWidth).roundToInt().coerceIn(-2, 2)
                            val rowDelta = (offset.y / cellHeight).roundToInt().coerceIn(-2, 2)
                            val target = (index + rowDelta * 3 + colDelta).coerceIn(0, favorites.lastIndex)
                            if (target != index) {
                                val updated = favorites.toMutableList()
                                val held = updated[index]
                                updated[index] = updated[target]
                                updated[target] = held
                                onReorder(updated)
                            }
                        }
                        offset = Offset.Zero
                        dragging = false
                    },
                    onDragCancel = {
                        offset = Offset.Zero
                        dragging = false
                    }
                )
            }
            .clickable { onOpen(toolKey(tool.id)) }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ToolIcon(tool, 48.dp)
        Spacer(Modifier.height(8.dp))
        Text(tool.name, color = Color.White, fontSize = 14.sp, maxLines = 1)
        Text(tool.category, color = NMuted, fontSize = 11.sp, maxLines = 1)
    }
}

// ---------------------------------------------------------------------------
// Calculator with oval keypad
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalculatorScreenNew(history: HistoryStore, onMenu: () -> Unit) {
    var expression by rememberSaveable { mutableStateOf("") }
    var preview by rememberSaveable { mutableStateOf("0") }
    var degrees by rememberSaveable { mutableStateOf(true) }
    var lastAnswer by rememberSaveable { mutableDoubleStateOf(0.0) }
    var justEvaluated by rememberSaveable { mutableStateOf(false) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    fun refresh() {
        if (expression.isBlank()) preview = "0"
        else preview = try { ExpressionParser(expression, degrees).parse().fmt() } catch (_: Exception) { "—" }
    }

    fun evaluate() {
        try {
            val value = ExpressionParser(expression, degrees).parse()
            if (value.isNaN() || value.isInfinite()) throw ArithmeticException("Undefined")
            lastAnswer = value
            preview = value.fmt()
            justEvaluated = true
            history.add("$expression = ${value.fmt()}")
        } catch (_: Exception) {
            preview = "Error"
        }
    }

    fun press(token: String) {
        if (justEvaluated) { expression = ""; justEvaluated = false }
        if (token == "C") { expression = ""; preview = "0"; return }
        if (token == "⌫") expression = expression.dropLast(1)
        else expression += when (token) {
            "±" -> "−"
            "x²" -> "^2"
            "xʸ" -> "^"
            "√" -> "√("
            "n!" -> "!"
            "1/x" -> "1/("
            "Ans" -> lastAnswer.fmt()
            else -> token
        }
        refresh()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calculator") },
                navigationIcon = { IconButton(onMenu) { Icon(Icons.Default.Menu, "Menu") } },
                actions = {
                    IconButton(onClick = { context.copyText(preview) }) { Icon(Icons.Default.DateRange, "Copy result") }
                    IconButton(onClick = {}) { Icon(Icons.Default.MoreVert, "More") }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().background(NBg)) {
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp)
                    .onPreviewKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        val key = when (event.key) {
                            Key.Zero -> "0"; Key.One -> "1"; Key.Two -> "2"; Key.Three -> "3"
                            Key.Four -> "4"; Key.Five -> "5"; Key.Six -> "6"; Key.Seven -> "7"
                            Key.Eight -> "8"; Key.Nine -> "9"; Key.Period -> "."
                            Key.Plus -> "+"; Key.Minus -> "−"; Key.Multiply -> "×"
                            Key.Slash -> "÷"; Key.Enter -> "="; Key.Backspace -> "⌫"
                            Key.Escape -> "C"
                            else -> null
                        }
                        if (key == null) false else {
                            if (key == "=") evaluate() else press(key)
                            true
                        }
                    },
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                Text(expression, color = NMuted, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                Text(preview, color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Bold)
            }

            Column(Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                val sciRows = listOf(
                    listOf("sin", "cos", "tan", "log"),
                    listOf("ln", "e", "π", "xʸ"),
                    listOf("√", "(", ")", "n!")
                )
                if (expanded) {
                    sciRows.forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { label ->
                                OvalKey(label, Modifier.weight(1f)) { press(label) }
                            }
                            OvalKey(if (expanded) "▴" else "▾", Modifier.weight(1f)) { expanded = !expanded }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                } else {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("sin", "cos", "tan", "log").forEach { label ->
                            OvalKey(label, Modifier.weight(1f)) { press(label) }
                        }
                        OvalKey("▴", Modifier.weight(1f)) { expanded = true }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Spacer(Modifier.height(8.dp))

                val rows = listOf(
                    listOf("AC", "()", "%", "÷"),
                    listOf("7", "8", "9", "×"),
                    listOf("4", "5", "6", "−"),
                    listOf("1", "2", "3", "+"),
                    listOf("0", ".", "⌫", "=")
                )
                rows.forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { label ->
                            when (label) {
                                "AC" -> OvalKey("AC", Modifier.weight(1f)) { press("C") }
                                "()" -> OvalKey("()", Modifier.weight(1f)) { press("(") }
                                "=" -> WhiteKey("=", Modifier.weight(1f)) { evaluate() }
                                else -> OvalKey(label, Modifier.weight(1f)) {
                                    if (label == "1/x") press("1/x") else press(label)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun OvalKey(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, NBorder),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = NBtn, contentColor = Color.White)
    ) { Text(label, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun WhiteKey(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF5F5F5), contentColor = Color.Black)
    ) { Text(label, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
}

private fun Context.copyText(text: String) {
    val manager = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    manager.setPrimaryClip(android.content.ClipData.newPlainText("Multi-Calci", text))
}

// ---------------------------------------------------------------------------
// Converter, history, account, settings and simple tools
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConverterScreenNew(onMenu: () -> Unit) {
    var categoryIndex by rememberSaveable { mutableIntStateOf(0) }
    var valueText by rememberSaveable { mutableStateOf("1") }
    var fromIndex by rememberSaveable { mutableIntStateOf(0) }
    var toIndex by rememberSaveable { mutableIntStateOf(1) }
    val category = categories[categoryIndex]
    val result = remember(valueText, categoryIndex, fromIndex, toIndex) {
        val value = valueText.toDoubleOrNull()
        if (value == null) "Invalid input"
        else try {
            category.units[toIndex].fromBase(category.units[fromIndex].toBase(value)).fmt()
        } catch (_: Exception) { "Undefined" }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Unit converter") },
                navigationIcon = { IconButton(onMenu) { Icon(Icons.Default.Menu, "Menu") } }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().background(NBg).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Picker("Category", category.name, categories.map { it.name }) { idx ->
                    categoryIndex = idx; fromIndex = 0
                    toIndex = 1.coerceAtMost(categories[idx].units.lastIndex)
                }
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = valueText,
                    onValueChange = { valueText = it },
                    label = { Text("From value") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Picker("From", category.units[fromIndex].label, category.units.map { it.label }) { fromIndex = it }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = { val f = fromIndex; fromIndex = toIndex; toIndex = f }, modifier = Modifier.fillMaxWidth()) {
                    Text("⇅  Swap", color = NAccent)
                }
                Spacer(Modifier.height(16.dp))
                Text(result, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End)
                Spacer(Modifier.height(12.dp))
                Picker("To", category.units[toIndex].label, category.units.map { it.label }) { toIndex = it }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Picker(label: String, selected: String, options: List<String>, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("$label: $selected", modifier = Modifier.weight(1f), textAlign = TextAlign.Start)
        }
        androidx.compose.material3.DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEachIndexed { index, option ->
                androidx.compose.material3.DropdownMenuItem(text = { Text(option) }, onClick = {
                    onSelect(index); expanded = false
                })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryScreenNew(history: HistoryStore, onMenu: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("History") },
                navigationIcon = { IconButton(onMenu) { Icon(Icons.Default.Menu, "Menu") } },
                actions = { TextButton(onClick = { history.clear() }) { Text("Clear", color = NAccent) } }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize().background(NBg)) {
            items(history.items) { line ->
                Text(
                    line,
                    color = Color.White,
                    fontSize = 15.sp,
                    modifier = Modifier.fillMaxWidth().padding(16.dp, 10.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountScreen(
    email: String?,
    onBack: () -> Unit,
    onSignIn: (String) -> Unit,
    onSignOut: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Account") },
                navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().background(NBg).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.AccountCircle, null, tint = NAccent, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(24.dp))
            if (email == null) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it; error = "" },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                if (error.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(error, color = Color(0xFFFF6B6B), fontSize = 13.sp)
                }
                Spacer(Modifier.height(24.dp))
                Button(onClick = {
                    if (!input.contains("@")) error = "Enter a valid email"
                    else { password = ""; onSignIn(input.trim()) }
                }, modifier = Modifier.fillMaxWidth()) { Text("Sign in") }
            } else {
                Text(email, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(24.dp))
                OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) { Text("Sign out") }
            }
            Spacer(Modifier.height(24.dp))
            Text("Account is stored on this device only.", color = NMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(onBack: () -> Unit, onAccount: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().background(NBg)) {
            Row(
                Modifier.fillMaxWidth().clickable(onClick = onAccount).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.AccountCircle, null, tint = NAccent)
                Spacer(Modifier.width(16.dp))
                Text("Account", color = Color.White, fontSize = 16.sp)
            }
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Settings, null, tint = NAccent)
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("Ads", color = Color.White, fontSize = 16.sp)
                    Text("Off", color = NMuted, fontSize = 12.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleToolScreen(id: String, onBack: () -> Unit) {
    val tool = toolById[id]
    var first by rememberSaveable { mutableStateOf("") }
    var second by rememberSaveable { mutableStateOf("") }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tool?.name ?: "Tool") },
                navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().background(NBg).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(32.dp))
            ToolIcon(tool ?: toolCatalog[0], 72.dp)
            Spacer(Modifier.height(24.dp))
            if (id in setOf("percentage", "ratio", "average", "prime", "generator")) {
                OutlinedTextField(value = first, onValueChange = { first = it }, label = { Text("First value") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(value = second, onValueChange = { second = it }, label = { Text("Second value") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(20.dp))
                val out = simpleToolResult(id, first, second)
                Text(out, color = NAccent, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            } else {
                Text("This tool is coming soon.", color = NMuted, fontSize = 16.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

private fun simpleToolResult(id: String, first: String, second: String): String {
    val a = first.toDoubleOrNull() ?: return "Enter numbers"
    return when (id) {
        "percentage" -> {
            val b = second.toDoubleOrNull() ?: return "Enter numbers"
            "${(a / 100 * b).fmt()}"
        }
        "ratio" -> {
            val b = second.toDoubleOrNull() ?: return "Enter numbers"
            val g = gcd(a.toLong(), b.toLong())
            "${a.toLong() / g} : ${b.toLong() / g}"
        }
        "average" -> {
            val values = first.split(",").mapNotNull { it.trim().toDoubleOrNull() }
            if (values.isEmpty()) "Enter numbers" else (values.sum() / values.size).fmt()
        }
        "prime" -> if (isPrime(a.toLong())) "Prime" else "Not prime"
        "generator" -> (a.toLong()..(second.toLongOrNull() ?: a.toLong() + 100)).random().toString()
        else -> "Coming soon"
    }
}

private fun gcd(a: Long, b: Long): Long = if (b == 0L) kotlin.math.abs(a) else gcd(b, a % b)

private fun isPrime(n: Long): Boolean {
    if (n < 2) return false
    var i = 2L
    while (i * i <= n) {
        if (n % i == 0L) return false
        i++
    }
    return true
}

@Preview(name = "Phone", device = Devices.PHONE, showBackground = true)
@Composable
private fun CalculatorPreview() {
    CalciTheme { OvalKey("7") {} }
}
