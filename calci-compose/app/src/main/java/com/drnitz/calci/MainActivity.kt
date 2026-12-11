package com.drnitz.calci

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigationsuite.ExperimentalMaterial3AdaptiveNavigationSuiteApi
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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

// ---------------------------------------------------------------------------
// Routes
// ---------------------------------------------------------------------------
@Serializable data object ToolsNav : NavKey
@Serializable data object CalcNav : NavKey
@Serializable data object UnitsNav : NavKey
@Serializable data object HistoryNav : NavKey
@Serializable data class ToolNav(val id: String) : NavKey

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { CalciTheme { CalciApp() } }
    }
}

// ---------------------------------------------------------------------------
// One neutral ramp and one accent.
// ---------------------------------------------------------------------------
private val Accent = Color(0xFFFFC107)
private val Bg = Color(0xFF0B0B0B)
private val Panel = Color(0xFF171717)
private val Muted = Color(0xFF9E9E9E)
private val TextColor = Color.White

// Four sizes, regular and bold only.
private val Display = TextStyle(
    fontSize = 32.sp,
    fontWeight = FontWeight.Bold,
    fontFeatureSettings = "tnum"
)
private val Title = TextStyle(
    fontSize = 20.sp,
    fontWeight = FontWeight.Bold,
    fontFeatureSettings = "tnum"
)
private val Body = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal)
private val Label = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Normal)

// Spacing scale: 4, 8, 12, 16, 24.
private val Gap = 8.dp
private val Gutter = 16.dp
private val Block = 24.dp
private val ControlRadius = 8.dp
private val SurfaceRadius = 12.dp

private val CalciColors = darkColorScheme(
    primary = Accent,
    onPrimary = Color.Black,
    primaryContainer = Accent,
    onPrimaryContainer = Color.Black,
    secondary = Muted,
    onSecondary = Color.Black,
    secondaryContainer = Panel,
    onSecondaryContainer = Accent,
    tertiary = Muted,
    onTertiary = Color.Black,
    tertiaryContainer = Panel,
    onTertiaryContainer = Accent,
    background = Bg,
    onBackground = TextColor,
    surface = Panel,
    onSurface = TextColor,
    surfaceVariant = Panel,
    onSurfaceVariant = Muted,
    surfaceContainerLowest = Bg,
    surfaceContainerLow = Bg,
    surfaceContainer = Panel,
    surfaceContainerHigh = Panel,
    surfaceContainerHighest = Panel,
    surfaceBright = Panel,
    surfaceDim = Bg,
    inverseSurface = TextColor,
    inverseOnSurface = Bg,
    outline = Muted,
    outlineVariant = Panel,
    scrim = Color.Black
)

@Composable
fun CalciTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = CalciColors, content = content)
}

// ---------------------------------------------------------------------------
// Tools
// ---------------------------------------------------------------------------
private data class Tool(val id: String, val name: String, val glyph: String)

private val tools = listOf(
    Tool("calculator", "Calculator", "∑"),
    Tool("converter", "Unit converter", "⇄"),
    Tool("history", "History", "◷"),
    Tool("percentage", "Percentage", "%"),
    Tool("ratio", "Ratio", "∶"),
    Tool("average", "Average", "∼"),
    Tool("prime", "Prime checker", "◇"),
    Tool("generator", "Number generator", "⁸")
)

private val toolById = tools.associateBy { it.id }

private fun toolDestination(id: String): NavKey = when (id) {
    "calculator" -> CalcNav
    "converter" -> UnitsNav
    "history" -> HistoryNav
    else -> ToolNav(id)
}

// ---------------------------------------------------------------------------
// App shell: adaptive navigation, list-detail scenes for the tools
// ---------------------------------------------------------------------------
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3AdaptiveApi::class,
    ExperimentalMaterial3AdaptiveNavigationSuiteApi::class
)
@Composable
fun CalciApp() {
    val backStack = rememberNavBackStack(ToolsNav)
    val context = LocalContext.current
    val history = remember(context) { HistoryStore(context) }

    // Panes sit flush: no spacer between the list and the detail.
    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val directive = remember(adaptiveInfo) {
        calculatePaneScaffoldDirective(adaptiveInfo).copy(horizontalPartitionSpacerSize = 0.dp)
    }
    val listDetail = rememberListDetailSceneStrategy<NavKey>(directive = directive)

    // Below the medium width class the detail replaces the list, so it keeps a back arrow.
    val sideBySide = LocalConfiguration.current.screenWidthDp >= 600

    // A tool detail belongs to the Tools section, so the rail keeps it highlighted.
    val current = backStack.lastOrNull()
    val selectedTopLevel: NavKey? = if (current is ToolNav) ToolsNav else current

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            fun navItem(label: String, glyph: String, key: NavKey) {
                item(
                    icon = { Text(glyph, style = Title, textAlign = TextAlign.Center) },
                    label = { Text(label, style = Label) },
                    selected = selectedTopLevel == key,
                    onClick = {
                        if (backStack.lastOrNull() != key) {
                            if (backStack.size > 1) backStack[backStack.lastIndex] = key
                            else backStack.add(key)
                        }
                    }
                )
            }
            navItem("Tools", "≡", ToolsNav)
            navItem("Calculator", "∑", CalcNav)
            navItem("Units", "⇄", UnitsNav)
            navItem("History", "◷", HistoryNav)
        }
    ) {
        NavDisplay(
            backStack = backStack,
            onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
            sceneStrategies = listOf(listDetail),
            entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
            entryProvider = entryProvider {
                entry<ToolsNav>(
                    metadata = ListDetailSceneStrategy.listPane(
                        detailPlaceholder = { EmptyPane() }
                    )
                ) {
                    ToolsScreen(onOpen = { backStack.add(toolDestination(it)) })
                }
                entry<CalcNav>(metadata = ListDetailSceneStrategy.detailPane()) {
                    CalculatorScreen(history)
                }
                entry<UnitsNav>(metadata = ListDetailSceneStrategy.detailPane()) {
                    ConverterScreen()
                }
                entry<HistoryNav>(metadata = ListDetailSceneStrategy.detailPane()) {
                    HistoryScreen(history)
                }
                entry<ToolNav>(metadata = ListDetailSceneStrategy.detailPane()) { key ->
                    ToolScreen(
                        id = key.id,
                        showBack = !sideBySide,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
            }
        )
    }
}

@Composable
private fun EmptyPane() {
    Box(Modifier.fillMaxSize().padding(Block), contentAlignment = Alignment.Center) {
        Text("Pick a tool from the list", style = Body, color = Muted)
    }
}

@Composable
private fun ScreenTitle(title: String, onBack: (() -> Unit)? = null) {
    if (onBack == null) Text(title, style = Title)
    else Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = TextColor) }
        Text(title, style = Title)
    }
}

// ---------------------------------------------------------------------------
// Tools: search field over an adaptive tile grid
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolsScreen(onOpen: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val shown = tools.filter { it.name.contains(query, true) }

    Scaffold(topBar = { TopAppBar(title = { ScreenTitle("Multi-Calci") }) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().background(Bg)) {
            Field(
                value = query,
                onValueChange = { query = it },
                hint = "Search tools",
                numeric = false,
                modifier = Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = Gap)
            )
            if (shown.isEmpty()) {
                Text("No tools match", style = Body, color = Muted, modifier = Modifier.padding(Gutter))
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(160.dp),
                    contentPadding = PaddingValues(Gutter),
                    horizontalArrangement = Arrangement.spacedBy(Gap),
                    verticalArrangement = Arrangement.spacedBy(Gap),
                    modifier = Modifier.fillMaxSize()
                ) {
                    gridItems(shown, key = { it.id }) { tool ->
                        ToolTile(tool, onClick = { onOpen(tool.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolTile(tool: Tool, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .height(104.dp)
            .background(Panel, RoundedCornerShape(SurfaceRadius))
            .clickable(onClick = onClick)
            .padding(Gutter),
        verticalArrangement = Arrangement.Center
    ) {
        Text(tool.glyph, style = Title, color = Accent)
        Spacer(Modifier.height(Gap))
        Text(tool.name, style = Body, color = TextColor, maxLines = 2)
    }
}

// ---------------------------------------------------------------------------
// Calculator
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalculatorScreen(history: HistoryStore) {
    var expression by rememberSaveable { mutableStateOf("") }
    var preview by rememberSaveable { mutableStateOf("0") }
    var degrees by rememberSaveable { mutableStateOf(true) }
    var lastAnswer by rememberSaveable { mutableDoubleStateOf(0.0) }
    var justEvaluated by rememberSaveable { mutableStateOf(false) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    fun refresh() {
        if (expression.isBlank()) preview = "0"
        else preview = try { ExpressionParser(expression, degrees).parse().fmt() } catch (_: Exception) { "" }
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
                title = { ScreenTitle("Calculator") },
                actions = {
                    TextButton(
                        onClick = { context.copyText(preview) },
                        enabled = preview.isNotBlank() && preview != "Error"
                    ) { Text("Copy", style = Body, color = Accent) }
                    TextButton(onClick = { degrees = !degrees }) {
                        Text(if (degrees) "DEG" else "RAD", style = Body, color = Accent)
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().background(Bg)) {
            Column(
                Modifier
                    .weight(1.2f)
                    .fillMaxWidth()
                    .padding(Gutter)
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
                Text(expression, style = Body, color = Muted, maxLines = 1)
                Spacer(Modifier.height(Gap))
                Text(preview, style = Display, color = TextColor, maxLines = 1)
            }

            Column(Modifier.weight(3.5f).fillMaxWidth().padding(horizontal = Gap, vertical = Gap)) {
                val sciRow = listOf("sin", "cos", "tan", "log")
                val sciExtra = listOf(
                    listOf("ln", "e", "π", "xʸ"),
                    listOf("√", "x²", "n!", "1/x")
                )

                Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(Gap)) {
                    sciRow.forEach { label -> CalcKey(label, Modifier.weight(1f)) { press(label) } }
                    CalcKey(if (expanded) "▴" else "▾", Modifier.weight(1f)) { expanded = !expanded }
                }
                Spacer(Modifier.height(Gap))
                if (expanded) {
                    sciExtra.forEach { row ->
                        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(Gap)) {
                            row.forEach { label -> CalcKey(label, Modifier.weight(1f)) { press(label) } }
                        }
                        Spacer(Modifier.height(Gap))
                    }
                }

                val rows = listOf(
                    listOf("AC", "%", "(", ")"),
                    listOf("7", "8", "9", "÷"),
                    listOf("4", "5", "6", "×"),
                    listOf("1", "2", "3", "−"),
                    listOf("0", ".", "⌫", "+")
                )
                rows.forEach { row ->
                    Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(Gap)) {
                        row.forEach { label ->
                            if (label == "AC") CalcKey(label, Modifier.weight(1f)) { press("C") }
                            else CalcKey(label, Modifier.weight(1f)) { press(label) }
                        }
                    }
                    Spacer(Modifier.height(Gap))
                }
                CalcKey("=", Modifier.fillMaxWidth().weight(1f), accent = true) { evaluate() }
            }
        }
    }
}

@Composable
private fun CalcKey(
    label: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier
            .fillMaxHeight()
            .background(if (accent) Accent else Panel, RoundedCornerShape(ControlRadius))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = Title, color = if (accent) Color.Black else TextColor, maxLines = 1)
    }
}

private fun Context.copyText(text: String) {
    val manager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    manager.setPrimaryClip(ClipData.newPlainText("Multi-Calci", text))
}

// ---------------------------------------------------------------------------
// Unit converter
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConverterScreen() {
    var categoryIndex by rememberSaveable { mutableIntStateOf(0) }
    var valueText by rememberSaveable { mutableStateOf("1") }
    var fromIndex by rememberSaveable { mutableIntStateOf(0) }
    var toIndex by rememberSaveable { mutableIntStateOf(1) }
    val category = categories[categoryIndex]
    val result = remember(valueText, categoryIndex, fromIndex, toIndex) {
        val value = valueText.toDoubleOrNull()
        if (value == null) "Enter a number"
        else try {
            category.units[toIndex].fromBase(category.units[fromIndex].toBase(value)).fmt()
        } catch (_: Exception) { "Error" }
    }

    Scaffold(topBar = { TopAppBar(title = { ScreenTitle("Unit converter") }) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Bg)
                .verticalScroll(rememberScrollState())
                .padding(Gutter)
        ) {
            Picker("Category", category.name, categories.map { it.name }) { index ->
                categoryIndex = index
                fromIndex = 0
                toIndex = 1.coerceAtMost(categories[index].units.lastIndex)
            }
            Spacer(Modifier.height(Block))
            Field(
                value = valueText,
                onValueChange = { valueText = it },
                hint = "Value",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(Gap))
            Picker("From", category.units[fromIndex].label, category.units.map { it.label }) { fromIndex = it }
            Spacer(Modifier.height(Gap))
            TextButton(
                onClick = { val held = fromIndex; fromIndex = toIndex; toIndex = held },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Swap units", style = Body, color = Accent) }
            Spacer(Modifier.height(Gap))
            Text(
                result,
                style = Display,
                color = TextColor,
                maxLines = 1,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(Gap))
            Picker("To", category.units[toIndex].label, category.units.map { it.label }) { toIndex = it }
        }
    }
}

@Composable
private fun Picker(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (Int) -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        Row(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Panel, RoundedCornerShape(ControlRadius))
                .clickable { expanded = true }
                .padding(horizontal = Gutter),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "$label: $selected",
                style = Body,
                color = TextColor,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            Text("▾", style = Body, color = Muted)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEachIndexed { index, option ->
                DropdownMenuItem(
                    text = { Text(option, style = Body) },
                    onClick = { onSelect(index); expanded = false }
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// History
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryScreen(history: HistoryStore) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { ScreenTitle("History") },
                actions = {
                    if (history.items.isNotEmpty()) {
                        TextButton(onClick = { history.clear() }) {
                            Text("Clear", style = Body, color = Accent)
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (history.items.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize().background(Bg), contentAlignment = Alignment.Center) {
                Text("No calculations yet", style = Body, color = Muted)
            }
        } else {
            LazyColumn(Modifier.padding(padding).fillMaxSize().background(Bg)) {
                items(history.items) { line ->
                    Text(
                        line,
                        style = Body,
                        color = TextColor,
                        modifier = Modifier.fillMaxWidth().padding(Gutter, 12.dp)
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Small tools: percentage, ratio, average, prime checker, number generator
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolScreen(id: String, showBack: Boolean, onBack: () -> Unit) {
    val tool = toolById[id] ?: return
    var first by rememberSaveable(id) { mutableStateOf("") }
    var second by rememberSaveable(id) { mutableStateOf("") }
    val twoFields = id in setOf("percentage", "ratio", "generator")
    val firstLabel = when (id) {
        "percentage" -> "Number"
        "ratio" -> "First value"
        "average" -> "Numbers, comma separated"
        "generator" -> "From"
        else -> "Number"
    }
    val secondLabel = if (id == "percentage") "Percent" else "Second value"

    Scaffold(
        topBar = {
            TopAppBar(title = { ScreenTitle(tool.name, if (showBack) onBack else null) })
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().background(Bg).padding(Gutter)) {
            Field(
                value = first,
                onValueChange = { first = it },
                hint = firstLabel,
                modifier = Modifier.fillMaxWidth()
            )
            if (twoFields) {
                Spacer(Modifier.height(Gap))
                Field(
                    value = second,
                    onValueChange = { second = it },
                    hint = secondLabel,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(Block))
            Text(
                toolResult(id, first, second),
                style = Display,
                color = Accent,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun toolResult(id: String, first: String, second: String): String {
    if (id == "average") {
        val values = first.split(",").mapNotNull { it.trim().toDoubleOrNull() }
        return if (values.isEmpty()) "Enter numbers" else (values.sum() / values.size).fmt()
    }
    val a = first.toDoubleOrNull() ?: return "Enter numbers"
    return when (id) {
        "percentage" -> {
            val b = second.toDoubleOrNull() ?: return "Enter numbers"
            (a / 100 * b).fmt()
        }
        "ratio" -> {
            val b = second.toDoubleOrNull() ?: return "Enter numbers"
            val whole = b.toLong()
            if (whole == 0L) "Cannot be zero"
            else {
                val divisor = gcd(a.toLong(), whole)
                "${a.toLong() / divisor} : ${whole / divisor}"
            }
        }
        "prime" -> if (isPrime(a.toLong())) "Prime" else "Not prime"
        "generator" -> {
            val from = a.toLong()
            val to = second.toLongOrNull() ?: return "Enter numbers"
            if (to < from) "To is below From" else (from..to).random().toString()
        }
        else -> "Enter numbers"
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

// ---------------------------------------------------------------------------
// One text field style for the whole app: a filled surface, no outline.
// ---------------------------------------------------------------------------
@Composable
private fun Field(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
    numeric: Boolean = true
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = Body.copy(color = TextColor),
        cursorBrush = SolidColor(Accent),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text
        ),
        modifier = modifier
            .background(Panel, RoundedCornerShape(ControlRadius))
            .padding(horizontal = Gutter, vertical = 16.dp),
        decorationBox = { inner ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) Text(hint, style = Body, color = Muted, maxLines = 1)
                inner()
            }
        }
    )
}

// ---------------------------------------------------------------------------
// Form-factor previews
// ---------------------------------------------------------------------------
@Preview(name = "Phone", device = Devices.PHONE, showBackground = true)
@Preview(name = "Foldable", device = Devices.FOLDABLE, showBackground = true)
@Preview(name = "Tablet", device = Devices.TABLET, showBackground = true)
@Preview(name = "Desktop", device = Devices.DESKTOP, showBackground = true)
annotation class FormFactorPreviews

@FormFactorPreviews
@Composable
private fun ToolsPreview() {
    CalciTheme { ToolsScreen(onOpen = {}) }
}

@FormFactorPreviews
@Composable
private fun ToolPreview() {
    CalciTheme { ToolScreen(id = "percentage", showBack = true, onBack = {}) }
}
