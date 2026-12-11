package com.drnitz.calci

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material3.adaptive.navigationsuite.ExperimentalMaterial3AdaptiveNavigationSuiteApi
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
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
        val saved = loadDarkTheme(this)
        applyThemeToWindow(saved)
        setContent {
            var dark by rememberSaveable { mutableStateOf(saved) }
            CalciTheme(dark) {
                CalciApp(
                    dark = dark,
                    onToggleTheme = {
                        dark = !dark
                        saveDarkTheme(this@MainActivity, dark)
                        applyThemeToWindow(dark)
                    }
                )
            }
        }
    }

    // Status bar icons follow the app's theme, and the window behind the
    // composition matches it, so a cold start never flashes the other mode.
    private fun applyThemeToWindow(dark: Boolean) {
        window.setBackgroundDrawableResource(if (dark) R.color.calci_dark else R.color.calci_light)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
}

// ---------------------------------------------------------------------------
// Tools: the 8 things this app does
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
// Keypad
// ---------------------------------------------------------------------------
private val SciRows = listOf(
    listOf("sin", "cos", "tan"),
    listOf("ln", "log", "√"),
    listOf("x²", "xʸ", "π"),
    listOf("e", "n!", "1/x")
)
private val SciFirstRow = listOf("sin", "cos", "tan", "log")
private val SciExtraRows = listOf(
    listOf("ln", "e", "π", "xʸ"),
    listOf("√", "x²", "n!", "1/x")
)
private val KeypadRows = listOf(
    listOf("AC", "%", "(", ")"),
    listOf("7", "8", "9", "÷"),
    listOf("4", "5", "6", "×"),
    listOf("1", "2", "3", "−"),
    listOf("0", ".", "Del", "+")
)

// ---------------------------------------------------------------------------
// App shell: adaptive navigation, one column of content
//
// There is no permanent list pane. The tool list holds 8 items, so a pane
// would spend a third of a tablet screen repeating what the user learns in a
// day, and take that width away from the keypad.
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3AdaptiveNavigationSuiteApi::class)
@Composable
fun CalciApp(dark: Boolean, onToggleTheme: () -> Unit) {
    val backStack = rememberNavBackStack(ToolsNav)
    val context = LocalContext.current
    val history = remember(context) { HistoryStore(context) }
    val wide = LocalConfiguration.current.screenWidthDp >= WideLayoutDp

    val current = backStack.lastOrNull()
    val selected: NavKey? = if (current is ToolNav) ToolsNav else current

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            fun navItem(label: String, glyph: String, key: NavKey) {
                item(
                    icon = {
                        Text(
                            glyph,
                            style = TitleText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.clearAndSetSemantics {}
                        )
                    },
                    label = { Text(label, style = LabelText) },
                    selected = selected == key,
                    onClick = {
                        if (backStack.lastOrNull() != key) {
                            if (backStack.size > 1) backStack[backStack.lastIndex] = key
                            else backStack.add(key)
                        }
                    }
                )
            }
            navItem("Tools", "▦", ToolsNav)
            navItem("Calculator", "∑", CalcNav)
            navItem("Units", "⇄", UnitsNav)
            navItem("History", "◷", HistoryNav)
        }
    ) {
        NavDisplay(
            backStack = backStack,
            onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
            entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
            entryProvider = entryProvider {
                entry<ToolsNav> {
                    ToolsScreen(
                        dark = dark,
                        onToggleTheme = onToggleTheme,
                        onOpen = { backStack.add(toolDestination(it)) }
                    )
                }
                entry<CalcNav> { CalculatorScreen(history = history, wide = wide) }
                entry<UnitsNav> { ConverterScreen(wide = wide) }
                entry<HistoryNav> { HistoryScreen(history = history) }
                entry<ToolNav> { key ->
                    ToolScreen(id = key.id, onBack = { backStack.removeLastOrNull() })
                }
            }
        )
    }
}

// ---------------------------------------------------------------------------
// Shared pieces
// ---------------------------------------------------------------------------
@Composable
private fun ScreenTitle(title: String, onBack: (() -> Unit)? = null) {
    if (onBack == null) {
        Text(title, style = TitleText)
    } else {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // The platform's own back affordance, and the only icon in the app.
            IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Back") }
            Text(title, style = TitleText)
        }
    }
}

@Composable
private fun ActionLabel(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    TextButton(onClick = onClick, enabled = enabled) {
        Text(text, style = LabelText, color = MaterialTheme.colorScheme.primary)
    }
}

// Visible keyboard focus, on every control the app draws itself.
@Composable
private fun Modifier.focusRing(radius: Dp): Modifier {
    var focused by remember { mutableStateOf(false) }
    val ring = LocalCalci.current.accentText
    return this
        .onFocusChanged { focused = it.isFocused }
        .then(
            if (focused) Modifier.border(FocusRing, ring, RoundedCornerShape(radius))
            else Modifier
        )
}

@Composable
private fun CalciField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    hint: String = "",
    numeric: Boolean = true
) {
    val p = LocalCalci.current
    Column(modifier) {
        FieldLabel(label)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = BodyText.copy(color = p.text),
            cursorBrush = SolidColor(p.accentText),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(ControlHeight)
                .controlSurface(p, ControlRadius)
                .focusRing(ControlRadius)
                .padding(horizontal = Gutter),
            decorationBox = { inner ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty() && hint.isNotEmpty()) {
                        Text(hint, style = BodyText, color = p.muted, maxLines = 1)
                    }
                    inner()
                }
            }
        )
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text,
        style = LabelText,
        color = LocalCalci.current.muted,
        modifier = Modifier.padding(start = Gutter, bottom = 4.dp)
    )
}

@Composable
private fun CalciPicker(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalCalci.current
    var open by rememberSaveable { mutableStateOf(false) }
    Column(modifier) {
        FieldLabel(label)
        Box {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(ControlHeight)
                    .controlSurface(p, ControlRadius)
                    .focusRing(ControlRadius)
                    .clickable(role = Role.DropdownList) { open = true }
                    .padding(horizontal = Gutter),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    value,
                    style = BodyText,
                    color = p.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Change",
                    style = LabelText,
                    color = p.accentText,
                    modifier = Modifier.clearAndSetSemantics {}
                )
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                options.forEachIndexed { index, option ->
                    DropdownMenuItem(
                        text = { Text(option, style = BodyText) },
                        onClick = { onSelect(index); open = false }
                    )
                }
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
    val p = LocalCalci.current
    val fill = if (accent) p.accent else p.control
    val textColor = if (accent) p.onAccent else p.text
    Box(
        modifier
            .fillMaxHeight()
            .background(fill, RoundedCornerShape(ControlRadius))
            .border(
                Hairline,
                if (accent) p.accent else p.edge,
                RoundedCornerShape(ControlRadius)
            )
            .focusRing(ControlRadius)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = KeyText, color = textColor, maxLines = 1)
    }
}

@Composable
private fun ToolTile(tool: Tool, onClick: () -> Unit) {
    val p = LocalCalci.current
    Column(
        Modifier
            .fillMaxWidth()
            .height(112.dp)
            .controlSurface(p, SurfaceRadius)
            .focusRing(SurfaceRadius)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(Gutter),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            tool.glyph,
            style = TitleText,
            color = p.accentText,
            modifier = Modifier.clearAndSetSemantics {}
        )
        Spacer(Modifier.height(Gap))
        Text(tool.name, style = BodyText, color = p.text, maxLines = 2)
    }
}

// ---------------------------------------------------------------------------
// Tools
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolsScreen(dark: Boolean, onToggleTheme: () -> Unit, onOpen: (String) -> Unit) {
    val p = LocalCalci.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { ScreenTitle("Multi-Calci") },
                actions = {
                    ActionLabel(if (dark) "Light mode" else "Dark mode") { onToggleTheme() }
                }
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(168.dp),
            contentPadding = PaddingValues(Gutter),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(padding).fillMaxSize().background(p.body)
        ) {
            gridItems(tools, key = { it.id }) { tool ->
                ToolTile(tool) { onOpen(tool.id) }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Calculator
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalculatorScreen(history: HistoryStore, wide: Boolean) {
    val p = LocalCalci.current
    var expression by rememberSaveable { mutableStateOf("") }
    var preview by rememberSaveable { mutableStateOf("0") }
    var degrees by rememberSaveable { mutableStateOf(true) }
    var justEvaluated by rememberSaveable { mutableStateOf(false) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    fun refresh() {
        preview = if (expression.isBlank()) "0"
        else try {
            ExpressionParser(expression, degrees).parse().fmt()
        } catch (_: Exception) {
            ""
        }
    }

    fun evaluate() {
        try {
            val value = ExpressionParser(expression, degrees).parse()
            if (value.isNaN() || value.isInfinite()) throw ArithmeticException("Undefined")
            preview = value.fmt()
            justEvaluated = true
            history.add("$expression = ${value.fmt()}")
        } catch (_: Exception) {
            preview = "Error"
        }
    }

    fun press(token: String) {
        if (justEvaluated) { expression = ""; justEvaluated = false }
        when (token) {
            "AC" -> { expression = ""; preview = "0"; return }
            "Del" -> expression = expression.dropLast(1)
            "x²" -> expression += "^2"
            "xʸ" -> expression += "^"
            "√" -> expression += "√("
            "n!" -> expression += "!"
            "1/x" -> expression += "1/("
            else -> expression += token
        }
        refresh()
    }

    // The keypad keeps a fixed key height (clamped) so it reads as an
    // instrument on a tall tablet and still fits a short phone. Whatever is
    // left over goes to the display above it.
    val cap: Modifier =
        if (wide) Modifier.widthIn(max = KeypadWidth).fillMaxWidth() else Modifier.fillMaxWidth()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { ScreenTitle("Calculator") },
                actions = {
                    ActionLabel(
                        text = if (degrees) "DEG" else "RAD",
                        onClick = { degrees = !degrees }
                    )
                    ActionLabel(
                        text = "Copy",
                        enabled = preview.isNotBlank() && preview != "Error",
                        onClick = { context.copyText(preview) }
                    )
                }
            )
        }
    ) { padding ->
        BoxWithConstraints(Modifier.padding(padding).fillMaxSize().background(p.body)) {
            val rowCount = if (wide) 5 else if (expanded) 8 else 6
            val displayMin = if (wide) 0.dp else 104.dp
            val chrome = Gap.value * (rowCount + 1) + ControlHeight.value
            val rowHeight =
                (((maxHeight - displayMin).value - chrome) / rowCount).coerceIn(44f, 80f).dp

            if (wide) {
                // Reading side on the left, keys on the right, in one block
                // centred on the body, instead of a readout floating above a
                // tall empty field.
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Row(
                        Modifier.padding(Gutter).then(cap),
                        horizontalArrangement = Arrangement.spacedBy(Gutter),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InstrumentScale {
                            Box(
                                Modifier.weight(1f),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Display(expression, preview)
                            }
                            Column(
                                Modifier.weight(2f),
                                verticalArrangement = Arrangement.spacedBy(Gap)
                            ) {
                                WideKeys(rowHeight = rowHeight, onKey = ::press)
                                CalcKey(
                                    "=",
                                    Modifier.fillMaxWidth().height(ControlHeight),
                                    accent = true
                                ) { evaluate() }
                            }
                        }
                    }
                }
            } else {
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    InstrumentScale {
                        Box(
                            Modifier.weight(1f).then(cap).padding(Gutter),
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            Display(expression, preview)
                        }
                        Column(
                            Modifier
                                .then(cap)
                                .padding(horizontal = Gutter)
                                .padding(bottom = Gap),
                            verticalArrangement = Arrangement.spacedBy(Gap)
                        ) {
                            KeyRows(
                                rows = listOf(SciFirstRow) +
                                    (if (expanded) SciExtraRows else emptyList()),
                                rowHeight = rowHeight,
                                toggle = if (expanded) "Less" else "More",
                                onToggle = { expanded = !expanded },
                                onKey = ::press
                            )
                            KeyRows(rows = KeypadRows, rowHeight = rowHeight, onKey = ::press)
                            CalcKey(
                                "=",
                                Modifier.fillMaxWidth().height(ControlHeight),
                                accent = true
                            ) { evaluate() }
                        }
                    }
                }
            }
        }
    }
}

// The calculator readout: what was typed, and the answer under it.
@Composable
private fun Display(expression: String, result: String) {
    val p = LocalCalci.current
    Column(horizontalAlignment = Alignment.End) {
        Text(
            expression,
            style = BodyText,
            color = p.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(Gap))
        Text(
            result,
            style = readoutStyle(result.length),
            color = p.text,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// A long number steps down a size so it stays whole. A twenty two digit result
// at 36sp needs more width than a phone or the reading column has.
private fun readoutStyle(length: Int) = when {
    length > 18 -> DisplayText.copy(fontSize = 22.sp)
    length > 13 -> DisplayText.copy(fontSize = 30.sp)
    else -> DisplayText
}

// One block of key rows at a fixed height. The first row can carry the
// More/Less toggle, which is how the compact keypad reaches its extra keys.
@Composable
private fun KeyRows(
    rows: List<List<String>>,
    rowHeight: Dp,
    onKey: (String) -> Unit,
    toggle: String? = null,
    onToggle: (() -> Unit)? = null
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Gap)) {
        rows.forEachIndexed { index, row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Gap)) {
                row.forEach { label ->
                    CalcKey(label, Modifier.weight(1f).height(rowHeight)) { onKey(label) }
                }
                if (index == 0 && toggle != null && onToggle != null) {
                    CalcKey(toggle, Modifier.weight(1f).height(rowHeight)) { onToggle() }
                }
            }
        }
    }
}

// On a wide screen the scientific keys are a column of their own instead of a
// toggle, so nothing hides. The column pads to five rows so every key keeps
// the same height and the two regions line up row for row.
@Composable
private fun WideKeys(rowHeight: Dp, onKey: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Gap)) {
        Column(Modifier.weight(3f), verticalArrangement = Arrangement.spacedBy(Gap)) {
            SciRows.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Gap)) {
                    row.forEach { label ->
                        CalcKey(label, Modifier.weight(1f).height(rowHeight)) { onKey(label) }
                    }
                }
            }
            Spacer(Modifier.height(rowHeight))
        }
        Column(Modifier.weight(4f), verticalArrangement = Arrangement.spacedBy(Gap)) {
            KeypadRows.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Gap)) {
                    row.forEach { label ->
                        CalcKey(label, Modifier.weight(1f).height(rowHeight)) { onKey(label) }
                    }
                }
            }
        }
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
private fun ConverterScreen(wide: Boolean) {
    val p = LocalCalci.current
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
        } catch (_: Exception) {
            "Error"
        }
    }

    fun swap() {
        val held = fromIndex
        fromIndex = toIndex
        toIndex = held
    }

    Scaffold(topBar = { TopAppBar(title = { ScreenTitle("Unit converter") }) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .background(p.body)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                Modifier
                    .then(if (wide) Modifier.widthIn(max = KeypadWidth).fillMaxWidth() else Modifier.fillMaxWidth())
                    .padding(Gutter)
            ) {
                CalciPicker(
                    label = "Category",
                    value = category.name,
                    options = categories.map { it.name },
                    onSelect = { index ->
                        categoryIndex = index
                        fromIndex = 0
                        toIndex = 1.coerceAtMost(categories[index].units.lastIndex)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Block))

                if (wide) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            CalciField(
                                label = "Value",
                                value = valueText,
                                onValueChange = { valueText = it },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(Gap))
                            CalciPicker(
                                label = "From",
                                value = category.units[fromIndex].label,
                                options = category.units.map { it.label },
                                onSelect = { fromIndex = it },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Column(
                            Modifier.padding(horizontal = Gap).padding(top = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ActionLabel("Swap") { swap() }
                        }
                        Column(Modifier.weight(1f)) {
                            Readout(label = "Result", value = result, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(Gap))
                            CalciPicker(
                                label = "To",
                                value = category.units[toIndex].label,
                                options = category.units.map { it.label },
                                onSelect = { toIndex = it },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else {
                    CalciField(
                        label = "Value",
                        value = valueText,
                        onValueChange = { valueText = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(Gap))
                    CalciPicker(
                        label = "From",
                        value = category.units[fromIndex].label,
                        options = category.units.map { it.label },
                        onSelect = { fromIndex = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(Gap))
                    TextButton(onClick = { swap() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Swap units", style = BodyText, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(Gap))
                    Readout(label = "Result", value = result, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(Gap))
                    CalciPicker(
                        label = "To",
                        value = category.units[toIndex].label,
                        options = category.units.map { it.label },
                        onSelect = { toIndex = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun Readout(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    note: String? = null
) {
    val p = LocalCalci.current
    Column(modifier) {
        FieldLabel(label)
        InstrumentScale {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(ControlHeight)
                    .controlSurface(p, ControlRadius)
                    .padding(horizontal = Gutter),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    value,
                    style = readoutStyle(value.length),
                    color = p.text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (note != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                note,
                style = LabelText,
                color = p.muted,
                modifier = Modifier.padding(start = Gutter)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// History
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryScreen(history: HistoryStore) {
    val p = LocalCalci.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { ScreenTitle("History") },
                actions = {
                    ActionLabel("Clear history", enabled = history.items.isNotEmpty()) {
                        history.clear()
                    }
                }
            )
        }
    ) { padding ->
        if (history.items.isEmpty()) {
            Box(
                Modifier.padding(padding).fillMaxSize().background(p.body),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    Modifier.widthIn(max = ReadingWidth).padding(Gutter),
                    verticalArrangement = Arrangement.spacedBy(Gap)
                ) {
                    Text("Nothing calculated yet", style = BodyText, color = p.text)
                    Text(
                        "Evaluate something on the Calculator screen and it lands here, newest first.",
                        style = LabelText,
                        color = p.muted
                    )
                }
            }
        } else {
            LazyColumn(
                Modifier.padding(padding).fillMaxSize().background(p.body),
                contentPadding = PaddingValues(vertical = Gap),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(history.items) { line ->
                    Row(
                        Modifier
                            .widthIn(max = ReadingWidth)
                            .fillMaxWidth()
                            .padding(horizontal = Gutter, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            line.substringBefore(" = "),
                            style = BodyText,
                            color = p.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(Gutter))
                        Text(
                            line.substringAfter(" = ", line),
                            style = KeyText,
                            color = p.text,
                            maxLines = 1
                        )
                    }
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
private fun ToolScreen(id: String, onBack: () -> Unit) {
    val p = LocalCalci.current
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
        topBar = { TopAppBar(title = { ScreenTitle(tool.name, onBack) }) }
    ) { padding ->
        Box(
            Modifier.padding(padding).fillMaxSize().background(p.body),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                Modifier.widthIn(max = ReadingWidth).fillMaxWidth().padding(Gutter),
                verticalArrangement = Arrangement.spacedBy(Gap)
            ) {
                CalciField(
                    label = firstLabel,
                    value = first,
                    onValueChange = { first = it },
                    modifier = Modifier.fillMaxWidth()
                )
                if (twoFields) {
                    CalciField(
                        label = secondLabel,
                        value = second,
                        onValueChange = { second = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(Gap))
                Readout(
                    label = "Result",
                    value = toolResult(id, first, second),
                    note = toolNote(id, first, second)
                )
            }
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

// The working, where it is short enough to be worth a line: the two parts of a
// percentage, and a ratio's decimal form. Exact values only, and nothing when
// the inputs are not numbers yet.
private fun toolNote(id: String, first: String, second: String): String? {
    if (id == "percentage") {
        val whole = first.toDoubleOrNull() ?: return null
        val percent = second.toDoubleOrNull() ?: return null
        if (percent < 0 || percent > 100) return null
        val part = whole / 100 * percent
        return "Part ${part.fmt()}, remaining ${(whole - part).fmt()}"
    }
    if (id == "ratio") {
        val a = first.toDoubleOrNull() ?: return null
        val b = second.toDoubleOrNull() ?: return null
        if (b == 0.0) return null
        return "Decimal ${(a / b).fmt()}"
    }
    return null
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
    CalciTheme(dark = true) {
        ToolsScreen(dark = true, onToggleTheme = {}, onOpen = {})
    }
}

@FormFactorPreviews
@Composable
private fun ToolPreview() {
    CalciTheme(dark = false) {
        ToolScreen(id = "percentage", onBack = {})
    }
}
