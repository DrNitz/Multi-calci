package com.drnitz.calci

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.navigationsuite.ExperimentalMaterial3AdaptiveNavigationSuiteApi
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import java.math.BigDecimal
import java.math.BigInteger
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
// There is no permanent list/detail pane or Navigation 3 SceneStrategy. The
// tool list holds 8 items, so a pane would spend a third of a tablet screen
// repeating what the user learns in a day, and take that width away from the
// keypad. skills/design.md records that decision. In-screen splits in the
// calculator and converter use the content constraints each screen is given.
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3AdaptiveNavigationSuiteApi::class)
@Composable
fun CalciApp(dark: Boolean, onToggleTheme: () -> Unit) {
    val backStack = rememberNavBackStack(ToolsNav)
    val context = LocalContext.current
    val history = remember(context) { HistoryStore(context) }

    val current = backStack.lastOrNull()
    val selected: NavKey? = if (current is ToolNav) ToolsNav else current

    fun showTopLevel(key: NavKey) {
        // Top-level taps reset to [ToolsNav] plus the destination, so a tap
        // never leaves duplicate roots or orphaned detail entries behind.
        if (backStack.lastOrNull() == key) return
        while (backStack.size > 1) backStack.removeLastOrNull()
        if (key != ToolsNav) backStack.add(key)
    }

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
                    onClick = { showTopLevel(key) }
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
                entry<CalcNav> { CalculatorScreen(history = history) }
                entry<UnitsNav> { ConverterScreen() }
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
            IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text(title, style = TitleText)
        }
    }
}

@Composable
private fun ActionLabel(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val p = LocalCalci.current
    TextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(
            contentColor = p.text,
            disabledContentColor = p.muted
        )
    ) {
        Text(text, style = LabelText)
    }
}

// A full control, for actions that sit in a form rather than an app bar.
@Composable
private fun CalciButton(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val p = LocalCalci.current
    Box(
        modifier
            .heightIn(min = ControlHeight)
            .controlSurface(p, ControlRadius)
            .focusRing(ControlRadius)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = Gutter, vertical = Gap),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = BodyText, color = if (enabled) p.text else p.muted)
    }
}

// Visible keyboard focus, on every control the app draws itself. The ring is
// the text colour, not the accent, so the accent stays on its three moments.
@Composable
private fun Modifier.focusRing(radius: Dp): Modifier {
    var focused by remember { mutableStateOf(false) }
    val ring = LocalCalci.current.text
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
            cursorBrush = SolidColor(p.text),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ControlHeight)
                .controlSurface(p, ControlRadius)
                .focusRing(ControlRadius)
                .semantics { contentDescription = label }
                .padding(horizontal = Gutter, vertical = Gap),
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
        modifier = Modifier
            .padding(start = Gutter, bottom = 4.dp)
            .clearAndSetSemantics {}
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
                    .heightIn(min = ControlHeight)
                    .controlSurface(p, ControlRadius)
                    .focusRing(ControlRadius)
                    .semantics { contentDescription = "$label: $value" }
                    .clickable(role = Role.DropdownList) { open = true }
                    .padding(horizontal = Gutter, vertical = Gap),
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
                    color = p.muted,
                    modifier = Modifier.clearAndSetSemantics {}
                )
            }
            DropdownMenu(
                expanded = open,
                onDismissRequest = { open = false },
                shape = RoundedCornerShape(ControlRadius),
                containerColor = p.surface,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                border = BorderStroke(Hairline, p.edge)
            ) {
                options.forEachIndexed { index, option ->
                    DropdownMenuItem(
                        text = { Text(option, style = BodyText, color = p.text) },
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
            .heightIn(min = 112.dp)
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
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { ScreenTitle("Multi-Calci") },
                actions = {
                    ActionLabel(if (dark) "Light mode" else "Dark mode") { onToggleTheme() }
                },
                scrollBehavior = scrollBehavior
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
private fun CalculatorScreen(history: HistoryStore) {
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
            val wide = maxWidth >= WideCalcMinWidth && maxHeight >= WideCalcMinHeight
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                if (wide) {
                    val rowHeight =
                        ((maxHeight - Gutter * 2f - Gap * 5f - ControlHeight).value / 5f)
                            .coerceIn(MinKeyHeight.value, MaxKeyHeight.value).dp
                    // Reading side on the left, keys on the right, in one
                    // block centred on the body, instead of a readout above
                    // a tall empty field.
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Row(
                            Modifier
                                .widthIn(max = KeypadWidth)
                                .fillMaxWidth()
                                .padding(Gutter),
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
                    val keyRows = if (expanded) 8 else 6
                    val gapHeight = Gap.value * keyRows
                    val minDisplay = 104f
                    val minTotal = minDisplay + MinKeyHeight.value * keyRows + gapHeight +
                        ControlHeight.value + Gap.value
                    val scrollable = maxHeight.value < minTotal
                    val rowHeightValue =
                        ((maxHeight.value - minDisplay - gapHeight - ControlHeight.value - Gap.value) /
                            keyRows).coerceIn(MinKeyHeight.value, MaxKeyHeight.value)
                    val rowHeight = rowHeightValue.dp
                    val keypadHeight =
                        rowHeightValue * keyRows + gapHeight + ControlHeight.value + Gap.value
                    val displayHeight =
                        (maxHeight.value - keypadHeight).coerceAtLeast(minDisplay).dp
                    val scrollState = rememberScrollState()
                    val columnModifier =
                        if (scrollable) Modifier.fillMaxSize().verticalScroll(scrollState)
                        else Modifier.fillMaxSize()
                    Column(
                        columnModifier,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        InstrumentScale {
                            Box(
                                Modifier
                                    .widthIn(max = KeypadWidth)
                                    .fillMaxWidth()
                                    .height(displayHeight)
                                    .padding(Gutter),
                                contentAlignment = Alignment.BottomEnd
                            ) {
                                Display(expression, preview)
                            }
                            Column(
                                Modifier
                                    .widthIn(max = KeypadWidth)
                                    .fillMaxWidth()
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
            style = DisplayText,
            color = p.text,
            maxLines = 1,
            autoSize = ReadoutAutoSize
        )
    }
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
private fun ConverterScreen() {
    val p = LocalCalci.current
    var categoryIndex by rememberSaveable { mutableIntStateOf(0) }
    var valueText by rememberSaveable { mutableStateOf("1") }
    var fromIndex by rememberSaveable { mutableIntStateOf(0) }
    var toIndex by rememberSaveable { mutableIntStateOf(1) }
    val category = categories[categoryIndex]
    val result = remember(valueText, categoryIndex, fromIndex, toIndex) {
        val value = valueText.toFiniteDoubleOrNull()
        if (value == null) "Enter a number"
        else try {
            category.units[toIndex].fromBase(category.units[fromIndex].toBase(value)).fmt()
        } catch (_: Exception) {
            "Error"
        }
    }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    fun swap() {
        val held = fromIndex
        fromIndex = toIndex
        toIndex = held
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { ScreenTitle("Unit converter") },
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        BoxWithConstraints(
            Modifier.padding(padding).fillMaxSize().background(p.body)
        ) {
            val wide = maxWidth >= TwoPaneMinWidth
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    Modifier
                        .widthIn(max = if (wide) KeypadWidth else ReadingWidth)
                        .fillMaxWidth()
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
                                Readout(
                                    label = "Result",
                                    value = result,
                                    modifier = Modifier.fillMaxWidth()
                                )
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
                        TextButton(
                            onClick = { swap() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.textButtonColors(contentColor = p.text)
                        ) {
                            Text("Swap units", style = BodyText)
                        }
                        Spacer(Modifier.height(Gap))
                        Readout(
                            label = "Result",
                            value = result,
                            modifier = Modifier.fillMaxWidth()
                        )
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
                    .heightIn(min = ControlHeight)
                    .controlSurface(p, ControlRadius)
                    .clearAndSetSemantics { contentDescription = "$label: $value" }
                    .padding(horizontal = Gutter, vertical = Gap),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    value,
                    style = DisplayText,
                    color = p.text,
                    maxLines = 1,
                    autoSize = ReadoutAutoSize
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
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { ScreenTitle("History") },
                actions = {
                    ActionLabel("Clear history", enabled = history.items.isNotEmpty()) {
                        history.clear()
                    }
                },
                scrollBehavior = scrollBehavior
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
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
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
    var generated by rememberSaveable(id) { mutableStateOf("") }
    val twoFields = id in setOf("percentage", "ratio", "generator")
    val firstLabel = when (id) {
        "percentage" -> "Number"
        "ratio" -> "First value"
        "average" -> "Numbers, comma separated"
        "generator" -> "From"
        else -> "Number"
    }
    val secondLabel = when (id) {
        "percentage" -> "Percent"
        "generator" -> "To"
        else -> "Second value"
    }
    val range = if (id == "generator") generatorRange(first, second) else null
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { ScreenTitle(tool.name, onBack) },
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .background(p.body)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                Modifier.widthIn(max = ReadingWidth).fillMaxWidth().padding(Gutter),
                verticalArrangement = Arrangement.spacedBy(Gap)
            ) {
                CalciField(
                    label = firstLabel,
                    value = first,
                    onValueChange = {
                        first = it
                        if (id == "generator") generated = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    numeric = id != "average"
                )
                if (twoFields) {
                    CalciField(
                        label = secondLabel,
                        value = second,
                        onValueChange = {
                            second = it
                            if (id == "generator") generated = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (id == "generator") {
                    CalciButton(
                        label = "Generate",
                        modifier = Modifier.fillMaxWidth(),
                        enabled = range != null
                    ) {
                        generated = range?.random()?.toString().orEmpty()
                    }
                }
                Spacer(Modifier.height(Gap))
                Readout(
                    label = "Result",
                    value = toolResult(id, first, second, generated.ifEmpty { null }),
                    note = toolNote(id, first, second)
                )
            }
        }
    }
}

private fun String.toFiniteDoubleOrNull(): Double? =
    trim().toDoubleOrNull()?.takeIf { it.isFinite() }

private fun generatorRange(first: String, second: String): LongRange? {
    val from = first.trim().toLongOrNull() ?: return null
    val to = second.trim().toLongOrNull() ?: return null
    return if (to < from) null else from..to
}

private fun toolResult(
    id: String,
    first: String,
    second: String,
    generated: String? = null
): String {
    if (id == "average") {
        if (first.isBlank()) return "Enter numbers"
        val tokens = first.split(",").map { it.trim() }
        if (tokens.any { it.isEmpty() }) return "Use numbers separated by commas"
        val values = tokens.map {
            it.toFiniteDoubleOrNull() ?: return "Use numbers separated by commas"
        }
        return (values.sum() / values.size).fmt()
    }
    if (id == "ratio") {
        if (first.isBlank() || second.isBlank()) return "Enter whole numbers"
        val a = first.trim().toLongOrNull() ?: return "Enter whole numbers"
        val b = second.trim().toLongOrNull() ?: return "Enter whole numbers"
        if (b == 0L) return "Cannot be zero"
        val divisor = gcd(a, b)
        return "${a / divisor} : ${b / divisor}"
    }
    if (id == "prime") {
        if (first.isBlank()) return "Enter a whole number"
        val n = first.trim().toLongOrNull() ?: return "Enter a whole number"
        return if (isPrime(n)) "Prime" else "Not prime"
    }
    if (id == "generator") {
        if (first.isBlank() || second.isBlank()) return "Enter whole numbers"
        val from = first.trim().toLongOrNull() ?: return "Enter whole numbers"
        val to = second.trim().toLongOrNull() ?: return "Enter whole numbers"
        if (to < from) return "To must be at least From"
        return generated ?: "Tap Generate"
    }
    if (first.isBlank() || second.isBlank()) return "Enter numbers"
    val a = first.toFiniteDoubleOrNull() ?: return "Enter numbers"
    val b = second.toFiniteDoubleOrNull() ?: return "Enter numbers"
    return (a / 100 * b).fmt()
}

// The working, where it is short enough to be worth a line: the two parts of a
// percentage, and a ratio's decimal form. Exact values only, and nothing when
// the inputs are not numbers yet.
private fun toolNote(id: String, first: String, second: String): String? {
    if (id == "percentage") {
        val whole = first.toFiniteDoubleOrNull() ?: return null
        val percent = second.toFiniteDoubleOrNull() ?: return null
        if (percent < 0 || percent > 100) return null
        val part = whole / 100 * percent
        return "Part ${part.fmt()}, remaining ${(whole - part).fmt()}"
    }
    if (id == "ratio") {
        val a = first.trim().toLongOrNull() ?: return null
        val b = second.trim().toLongOrNull() ?: return null
        if (b == 0L) return null
        return "Decimal ${(a.toDouble() / b).fmt()}"
    }
    return null
}

private fun gcd(a: Long, b: Long): Long = if (b == 0L) kotlin.math.abs(a) else gcd(b, a % b)

private fun isPrime(n: Long): Boolean {
    if (n < 2) return false
    for (p in longArrayOf(2L, 3L, 5L, 7L, 11L, 13L, 17L, 19L, 23L, 29L, 31L, 37L)) {
        if (n % p == 0L) return n == p
    }
    var d = n - 1
    var s = 0
    while (d and 1L == 0L) {
        d = d shr 1
        s++
    }
    // Deterministic Miller-Rabin bases for every signed 64-bit integer.
    for (base in longArrayOf(2L, 325L, 9375L, 28178L, 450775L, 9780504L, 1795265022L)) {
        val a = base % n
        if (a == 0L) continue
        var x = modPow(a, d, n)
        if (x == 1L || x == n - 1) continue
        var composite = true
        for (r in 1 until s) {
            x = mulMod(x, x, n)
            if (x == n - 1) {
                composite = false
                break
            }
        }
        if (composite) return false
    }
    return true
}

private fun mulMod(a: Long, b: Long, mod: Long): Long =
    BigInteger.valueOf(a).multiply(BigInteger.valueOf(b)).mod(BigInteger.valueOf(mod)).toLong()

private fun modPow(base: Long, exponent: Long, mod: Long): Long {
    var result = 1L
    var b = base % mod
    var e = exponent
    while (e > 0L) {
        if (e and 1L == 1L) result = mulMod(result, b, mod)
        b = mulMod(b, b, mod)
        e = e shr 1
    }
    return result
}

// ---------------------------------------------------------------------------
// Form-factor previews
// ---------------------------------------------------------------------------
@Preview(name = "Phone", device = Devices.PHONE, showBackground = true)
@Preview(name = "Foldable", device = Devices.FOLDABLE, showBackground = true)
@Preview(name = "Tablet", device = Devices.TABLET, showBackground = true)
@Preview(name = "Desktop", device = Devices.DESKTOP, showBackground = true)
annotation class FormFactorPreviews

// One entry point for previews and screenshot tests, so both render the same
// themed screen with its own saved-state holder and history store.
@Composable
fun CalciScreenPreview(screen: String, dark: Boolean = true) {
    val history = remember {
        HistoryStore(null).apply {
            if (screen == "history") {
                add("12 * 4 = 48")
                add("sin(30) = 0.5")
                add("2 + 2 = 4")
            }
        }
    }
    CalciTheme(dark = dark) {
        when (screen) {
            "calculator" -> CalculatorScreen(history = history)
            "converter" -> ConverterScreen()
            "history" -> HistoryScreen(history = history)
            "percentage" -> ToolScreen(id = "percentage", onBack = {})
            "generator" -> ToolScreen(id = "generator", onBack = {})
            else -> ToolsScreen(dark = dark, onToggleTheme = {}, onOpen = {})
        }
    }
}

@FormFactorPreviews
@Composable
private fun ToolsPreview() {
    CalciScreenPreview("tools", dark = true)
}

@FormFactorPreviews
@Composable
private fun CalculatorPreview() {
    CalciScreenPreview("calculator", dark = true)
}

@FormFactorPreviews
@Composable
private fun ConverterPreview() {
    CalciScreenPreview("converter", dark = false)
}

@FormFactorPreviews
@Composable
private fun HistoryPreview() {
    CalciScreenPreview("history", dark = true)
}

@FormFactorPreviews
@Composable
private fun ToolPreview() {
    CalciScreenPreview("percentage", dark = false)
}

@FormFactorPreviews
@Composable
private fun GeneratorPreview() {
    CalciScreenPreview("generator", dark = true)
}
