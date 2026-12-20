package com.drnitz.calci

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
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
private data class Tool(val id: String, val name: String, val glyph: String, val hint: String)

private val tools = listOf(
    Tool("calculator", "Calculator", "∑", "Scientific keypad"),
    Tool("converter", "Unit converter", "⇄", "13 categories"),
    Tool("history", "History", "◷", "Recent results"),
    Tool("percentage", "Percentage", "%", "Part of a number"),
    Tool("ratio", "Ratio", "∶", "Simplify two values"),
    Tool("average", "Average", "∼", "Mean of a list"),
    Tool("prime", "Prime checker", "◇", "Test a whole number"),
    Tool("generator", "Number generator", "⁸", "Random in a range")
)

private val toolById = tools.associateBy { it.id }

// ---------------------------------------------------------------------------
// Keypad
// ---------------------------------------------------------------------------
private val KeypadRows = listOf(
    listOf("AC", "()", "%", "÷"),
    listOf("7", "8", "9", "×"),
    listOf("4", "5", "6", "−"),
    listOf("1", "2", "3", "+"),
    listOf("0", ".", "Del", "=")
)

private val SciCompactRows = listOf(
    listOf("sin", "cos", "tan", "π"),
    listOf("ln", "log", "√", "xʸ"),
    listOf("x²", "n!", "1/x", "e")
)

private val SciWideRows = listOf(
    listOf("sin", "cos", "tan", "ln", "log", "π"),
    listOf("√", "x²", "xʸ", "n!", "1/x", "e")
)

private enum class KeyStyle { Number, Function, Operator, Equals, Ghost }

private fun keyStyle(label: String): KeyStyle = when (label) {
    "=" -> KeyStyle.Equals
    "+", "−", "×", "÷" -> KeyStyle.Operator
    "AC", "Del", "%", "()" -> KeyStyle.Function
    else -> KeyStyle.Number
}

// ---------------------------------------------------------------------------
// App shell: adaptive navigation, calculator first
//
// There is no permanent list/detail pane or Navigation 3 SceneStrategy. The
// tool list holds 8 items, so a pane would spend a third of a tablet screen
// repeating what the user learns in a day, and take that width away from the
// keypad. In-screen splits in the calculator and converter use the content
// constraints each screen is given. skills/design.md records that decision.
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3AdaptiveNavigationSuiteApi::class)
@Composable
fun CalciApp(dark: Boolean, onToggleTheme: () -> Unit) {
    val backStack = rememberNavBackStack(CalcNav)
    val context = LocalContext.current
    val history = remember(context) { HistoryStore(context) }

    val current = backStack.lastOrNull()
    val selected: NavKey? = if (current is ToolNav) ToolsNav else current

    fun showTopLevel(key: NavKey) {
        // Top-level taps reset to [CalcNav] plus the destination, so a tap
        // never leaves duplicate roots or orphaned detail entries behind.
        if (backStack.size == 1 && backStack.lastOrNull() == key) return
        while (backStack.size > 1) backStack.removeLastOrNull()
        if (backStack.lastOrNull() != key) backStack.add(key)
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
            navItem("Calculator", "∑", CalcNav)
            navItem("Units", "⇄", UnitsNav)
            navItem("History", "◷", HistoryNav)
            navItem("Tools", "▦", ToolsNav)
        }
    ) {
        NavDisplay(
            backStack = backStack,
            onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
            entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
            entryProvider = entryProvider {
                entry<CalcNav> {
                    CalculatorScreen(
                        history = history,
                        onOpenUnits = { showTopLevel(UnitsNav) },
                        onOpenHistory = { showTopLevel(HistoryNav) }
                    )
                }
                entry<ToolsNav> {
                    ToolsScreen(
                        dark = dark,
                        onToggleTheme = onToggleTheme,
                        onOpen = { id ->
                            when (id) {
                                "calculator" -> showTopLevel(CalcNav)
                                "converter" -> showTopLevel(UnitsNav)
                                "history" -> showTopLevel(HistoryNav)
                                else -> backStack.add(ToolNav(id))
                            }
                        }
                    )
                }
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
            disabledContentColor = p.muted.copy(alpha = 0.45f)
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
    primary: Boolean = false,
    onClick: () -> Unit
) {
    val p = LocalCalci.current
    val fill = when {
        !enabled -> p.key.copy(alpha = 0.5f)
        primary -> p.accent
        else -> p.key
    }
    val textColor = when {
        !enabled -> p.muted.copy(alpha = 0.5f)
        primary -> p.onAccent
        else -> p.text
    }
    Box(
        modifier
            .heightIn(min = ControlHeight)
            .clip(RoundedCornerShape(ControlRadius))
            .background(fill)
            .focusRing(ControlRadius)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = Gutter, vertical = Gap),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = BodyText, color = textColor)
    }
}

// Visible keyboard focus, on every control the app draws itself. The ring is
// the accent, which is the app's one state signal.
@Composable
private fun Modifier.focusRing(radius: Dp): Modifier {
    var focused by remember { mutableStateOf(false) }
    val ring = LocalCalci.current.accent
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
    numeric: Boolean = true,
    textStyle: TextStyle = BodyText
) {
    val p = LocalCalci.current
    Column(modifier) {
        FieldLabel(label)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = textStyle.copy(color = p.text),
            cursorBrush = SolidColor(p.accent),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ControlHeight)
                .clip(RoundedCornerShape(ControlRadius))
                .background(p.key)
                .focusRing(ControlRadius)
                .semantics { contentDescription = label }
                .padding(horizontal = Gutter, vertical = 10.dp),
            decorationBox = { inner ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty() && hint.isNotEmpty()) {
                        Text(hint, style = textStyle, color = p.muted, maxLines = 1)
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
            .padding(start = 4.dp, bottom = 6.dp)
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
                    .clip(RoundedCornerShape(ControlRadius))
                    .background(p.key)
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
                border = BorderStroke(1.dp, p.edge)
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

// ---------------------------------------------------------------------------
// Calculator
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalculatorScreen(
    history: HistoryStore,
    demo: Boolean = false,
    startExpanded: Boolean = false,
    onOpenUnits: () -> Unit = {},
    onOpenHistory: () -> Unit = {}
) {
    val p = LocalCalci.current
    var expression by rememberSaveable { mutableStateOf(if (demo) "12 × 4 + 2" else "") }
    var preview by rememberSaveable { mutableStateOf(if (demo) "50" else "0") }
    var degrees by rememberSaveable { mutableStateOf(true) }
    var justEvaluated by rememberSaveable { mutableStateOf(false) }
    var expanded by rememberSaveable { mutableStateOf(startExpanded) }
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val focusRequester = remember { FocusRequester() }

    fun refresh() {
        preview = if (expression.isBlank()) "0"
        else try {
            ExpressionParser(expression, degrees).parse().fmt()
        } catch (_: Exception) {
            // An unfinished expression keeps the last good preview instead of
            // blanking the readout between keystrokes.
            preview
        }
    }

    fun evaluate() {
        if (expression.isBlank()) return
        if (justEvaluated && preview != "Error") return
        focusRequester.requestFocus()
        try {
            val value = ExpressionParser(expression, degrees).parse()
            if (value.isNaN() || value.isInfinite()) throw ArithmeticException("Undefined")
            preview = value.fmt()
            justEvaluated = true
            history.add("$expression = ${value.fmt()}")
        } catch (_: Exception) {
            preview = "Error"
            justEvaluated = true
        }
    }

    fun type(token: String) {
        if (justEvaluated) {
            expression = ""
            justEvaluated = false
        }
        expression += token
        refresh()
    }

    fun press(token: String) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        focusRequester.requestFocus()
        if (token == "=") {
            evaluate()
            return
        }
        if (justEvaluated) {
            val prefix = when (token) {
                "sin", "cos", "tan", "ln", "log" -> "$token("
                "√" -> "√("
                "1/x" -> "1/("
                else -> null
            }
            if (prefix != null && preview != "Error" && preview.isNotBlank()) {
                expression = "$prefix$preview)"
                justEvaluated = false
                refresh()
                return
            }
            val continues = token in setOf("+", "−", "×", "÷", "%", "!", "x²", "xʸ", "n!")
            expression = if (continues && preview != "Error" && preview.isNotBlank()) preview else ""
            justEvaluated = false
        }
        when (token) {
            "AC" -> { expression = ""; preview = "0"; return }
            "Del" -> expression = expression.dropToken()
            "()" -> {
                val open = expression.count { it == '(' } - expression.count { it == ')' }
                expression += if (open > 0) ")" else "("
            }
            "x²" -> expression += "^2"
            "xʸ" -> expression += "^"
            "√" -> expression += "√("
            "sin", "cos", "tan", "ln", "log" -> expression += "$token("
            "n!" -> expression += "!"
            "1/x" -> expression += "1/("
            else -> expression += token
        }
        refresh()
    }

    Scaffold(containerColor = p.body) { padding ->
        BoxWithConstraints(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .background(p.body)
                .focusRequester(focusRequester)
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (event.key) {
                        Key.Enter -> { evaluate(); true }
                        Key.Backspace -> { press("Del"); true }
                        Key.Escape -> { press("AC"); true }
                        else -> when (val ch = event.utf16CodePoint.toChar()) {
                            in '0'..'9' -> { press(ch.toString()); true }
                            '.', ',' -> { press("."); true }
                            '+' -> { press("+"); true }
                            '-' -> { press("−"); true }
                            '*' -> { press("×"); true }
                            '/' -> { press("÷"); true }
                            '^' -> { press("xʸ"); true }
                            '%' -> { press("%"); true }
                            '(' -> { type("("); true }
                            ')' -> { type(")"); true }
                            '=' -> { evaluate(); true }
                            else -> false
                        }
                    }
                }
                .focusable()
        ) {
            LaunchedEffect(Unit) { focusRequester.requestFocus() }
            val wide = maxWidth >= WideCalcMinWidth && maxHeight >= WideCalcMinHeight
            val showRecent = wide && maxWidth >= HistoryPaneMinWidth
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                InstrumentScale {
                    if (wide) {
                        WideCalculator(
                            expression = expression,
                            preview = preview,
                            evaluated = justEvaluated,
                            degrees = degrees,
                            canCopy = expression.isNotBlank() && preview != "Error",
                            history = history,
                            showRecent = showRecent,
                            maxWidth = maxWidth,
                            maxHeight = maxHeight,
                            onKey = ::press,
                            onToggleDegrees = { degrees = !degrees; refresh() },
                            onToggleSci = { expanded = !expanded },
                            onCopy = { context.copyText(preview) },
                            onInsert = { value ->
                                if (value.toFiniteDoubleOrNull() != null) {
                                    expression = value
                                    justEvaluated = false
                                    refresh()
                                }
                            },
                            onOpenUnits = onOpenUnits,
                            onOpenHistory = onOpenHistory
                        )
                    } else {
                        CompactCalculator(
                            expression = expression,
                            preview = preview,
                            evaluated = justEvaluated,
                            degrees = degrees,
                            expanded = expanded,
                            canCopy = expression.isNotBlank() && preview != "Error",
                            maxWidth = maxWidth,
                            maxHeight = maxHeight,
                            onKey = ::press,
                            onToggleDegrees = { degrees = !degrees; refresh() },
                            onToggleSci = { expanded = !expanded },
                            onCopy = { context.copyText(preview) }
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Calculator layouts
// ---------------------------------------------------------------------------
@Composable
private fun CompactCalculator(
    expression: String,
    preview: String,
    evaluated: Boolean,
    degrees: Boolean,
    expanded: Boolean,
    canCopy: Boolean,
    maxWidth: Dp,
    maxHeight: Dp,
    onKey: (String) -> Unit,
    onToggleDegrees: () -> Unit,
    onToggleSci: () -> Unit,
    onCopy: () -> Unit
) {
    val contentWidth = (maxWidth - Gutter * 2).coerceAtMost(KeypadMaxWidth)
    val squareKey = ((contentWidth - KeyGap * 3) / 4).coerceIn(MinKeyHeight, MaxKeyHeight)
    val sciHeight = if (expanded) SciKeyHeight * 3 + SciGap * 2 + Gap else 0.dp
    val fittedKey = ((maxHeight - HeaderHeight - sciHeight - MinDisplayHeight - Gutter - KeyGap * 4) / 5)
        .coerceIn(MinKeyHeight, MaxKeyHeight)
    val keyHeight = minOf(squareKey, fittedKey)
    val keypadHeight = keyHeight * 5 + KeyGap * 4
    val displayHeight = (maxHeight - HeaderHeight - sciHeight - keypadHeight - Gutter)
        .coerceAtLeast(MinDisplayHeight)
    val total = HeaderHeight + sciHeight + keypadHeight + displayHeight + Gutter
    val scrollable = total > maxHeight
    val scrollState = rememberScrollState()

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = Gutter)
            .then(if (scrollable) Modifier.verticalScroll(scrollState) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CalculatorHeader(
            degrees = degrees,
            expanded = expanded,
            canCopy = canCopy,
            showSciToggle = true,
            modifier = Modifier.width(contentWidth),
            onToggleDegrees = onToggleDegrees,
            onToggleSci = onToggleSci,
            onCopy = onCopy
        )
        Box(
            Modifier
                .width(contentWidth)
                .height(displayHeight)
                .padding(horizontal = 4.dp, vertical = Gap),
            contentAlignment = Alignment.BottomEnd
        ) {
            Display(
                expression = expression,
                result = preview,
                evaluated = evaluated,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (expanded) {
            SciPad(
                rows = SciCompactRows,
                keyHeight = SciKeyHeight,
                modifier = Modifier.width(contentWidth).padding(bottom = Gap),
                onKey = onKey
            )
        }
        Keypad(
            keyHeight = keyHeight,
            modifier = Modifier.width(contentWidth),
            onKey = onKey
        )
        Spacer(Modifier.height(Gutter))
    }
}

@Composable
private fun WideCalculator(
    expression: String,
    preview: String,
    evaluated: Boolean,
    degrees: Boolean,
    canCopy: Boolean,
    history: HistoryStore,
    showRecent: Boolean,
    maxWidth: Dp,
    maxHeight: Dp,
    onKey: (String) -> Unit,
    onToggleDegrees: () -> Unit,
    onToggleSci: () -> Unit,
    onCopy: () -> Unit,
    onInsert: (String) -> Unit,
    onOpenUnits: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val keypadWidth = (maxWidth * 0.32f).coerceIn(300.dp, 380.dp)
    val keyHeight = minOf(
        ((keypadWidth - KeyGap * 3) / 4).coerceIn(MinKeyHeight, MaxKeyHeight),
        ((maxHeight - Gutter * 2 - KeyGap * 4) / 5).coerceIn(MinKeyHeight, MaxKeyHeight)
    )
    val displayHeight = (maxHeight * 0.36f).coerceIn(200.dp, 320.dp)

    Box(
        Modifier.fillMaxSize().padding(Gutter),
        contentAlignment = Alignment.Center
    ) {
        Row(
            Modifier
                .widthIn(max = 1248.dp)
                .fillMaxWidth()
                .fillMaxHeight(),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(Modifier.weight(1f).fillMaxHeight()) {
                CalculatorHeader(
                    degrees = degrees,
                    expanded = true,
                    canCopy = canCopy,
                    showSciToggle = false,
                    modifier = Modifier.align(Alignment.TopStart).fillMaxWidth(),
                    onToggleDegrees = onToggleDegrees,
                    onToggleSci = onToggleSci,
                    onCopy = onCopy
                )
                Column(
                    Modifier.align(Alignment.Center).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Block)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(displayHeight)
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        Display(
                            expression = expression,
                            result = preview,
                            evaluated = evaluated,
                            wide = true,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    SciPad(
                        rows = SciWideRows,
                        keyHeight = SciKeyHeight,
                        modifier = Modifier.fillMaxWidth(),
                        onKey = onKey
                    )
                }
            }
            Column(
                Modifier.width(keypadWidth).fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Keypad(keyHeight = keyHeight, modifier = Modifier.fillMaxWidth(), onKey = onKey)
            }
            if (showRecent) {
                RecentPanel(
                    history = history,
                    modifier = Modifier.width(280.dp).fillMaxHeight(),
                    onInsert = onInsert,
                    onOpenUnits = onOpenUnits,
                    onOpenHistory = onOpenHistory
                )
            }
        }
    }
}

@Composable
private fun CalculatorHeader(
    degrees: Boolean,
    expanded: Boolean,
    canCopy: Boolean,
    showSciToggle: Boolean,
    modifier: Modifier = Modifier,
    onToggleDegrees: () -> Unit,
    onToggleSci: () -> Unit,
    onCopy: () -> Unit
) {
    Row(
        modifier.height(HeaderHeight),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeaderChip(if (degrees) "DEG" else "RAD", onClick = onToggleDegrees)
        Spacer(Modifier.weight(1f))
        if (showSciToggle) {
            HeaderChip("fx", active = expanded, onClick = onToggleSci)
            Spacer(Modifier.width(4.dp))
        }
        HeaderChip("Copy", enabled = canCopy, onClick = onCopy)
    }
}

@Composable
private fun HeaderChip(
    label: String,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val p = LocalCalci.current
    Box(
        modifier
            .height(MinKeyHeight)
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) p.operator else Color.Transparent)
            .focusRing(12.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = LabelText,
            color = when {
                !enabled -> p.muted.copy(alpha = 0.45f)
                active -> p.operatorText
                else -> p.muted
            }
        )
    }
}

// The calculator readout: what was typed, and the answer under it.
@Composable
private fun Display(
    expression: String,
    result: String,
    evaluated: Boolean,
    modifier: Modifier = Modifier,
    wide: Boolean = false
) {
    val p = LocalCalci.current
    Column(
        modifier.clearAndSetSemantics {
            contentDescription = when {
                expression.isBlank() -> "Result $result"
                evaluated -> "$expression equals $result"
                else -> "Expression $expression, preview $result"
            }
        },
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            expression,
            style = ExpressionText,
            color = p.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(Gap))
        Text(
            result,
            style = ReadoutText,
            color = if (result == "Error") p.operatorText else p.text,
            maxLines = 1,
            softWrap = false,
            autoSize = if (wide) ReadoutAutoSizeWide else ReadoutAutoSize,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun Keypad(
    keyHeight: Dp,
    modifier: Modifier = Modifier,
    onKey: (String) -> Unit
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(KeyGap)) {
        KeypadRows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
                row.forEach { label ->
                    CalcKey(
                        label = label,
                        style = keyStyle(label),
                        modifier = Modifier.weight(1f).height(keyHeight),
                        onClick = { onKey(label) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SciPad(
    rows: List<List<String>>,
    keyHeight: Dp,
    modifier: Modifier = Modifier,
    onKey: (String) -> Unit
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(SciGap)) {
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(SciGap)) {
                row.forEach { label ->
                    CalcKey(
                        label = label,
                        style = KeyStyle.Ghost,
                        modifier = Modifier.weight(1f).height(keyHeight),
                        onClick = { onKey(label) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CalcKey(
    label: String,
    style: KeyStyle,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val p = LocalCalci.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val fill by animateColorAsState(
        targetValue = when {
            pressed && style == KeyStyle.Equals -> p.accent.copy(alpha = 0.86f)
            pressed && style == KeyStyle.Operator ->
                p.operatorText.copy(alpha = 0.16f).compositeOver(p.operator)
            pressed && style == KeyStyle.Ghost -> p.keyPressed.copy(alpha = 0.55f)
            pressed -> p.keyPressed
            style == KeyStyle.Equals -> p.accent
            style == KeyStyle.Operator -> p.operator
            style == KeyStyle.Ghost -> Color.Transparent
            else -> p.key
        },
        animationSpec = tween(90),
        label = "keyFill"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "keyScale"
    )
    val textColor = when (style) {
        KeyStyle.Equals -> p.onAccent
        KeyStyle.Operator -> p.operatorText
        KeyStyle.Ghost -> p.ghost
        KeyStyle.Function -> p.muted
        KeyStyle.Number -> p.text
    }
    val textStyle = when (style) {
        KeyStyle.Number -> KeyText
        KeyStyle.Operator, KeyStyle.Equals -> OperatorKeyText
        KeyStyle.Ghost -> SciKeyText
        KeyStyle.Function -> FunctionKeyText
    }
    val spoken = when (label) {
        "AC" -> "All clear"
        "Del" -> "Delete"
        "()" -> "Parenthesis"
        "÷" -> "Divide"
        "×" -> "Multiply"
        "−" -> "Subtract"
        "+" -> "Add"
        "=" -> "Equals"
        "x²" -> "Square"
        "xʸ" -> "Power"
        "√" -> "Square root"
        "n!" -> "Factorial"
        "1/x" -> "Reciprocal"
        "π" -> "Pi"
        "e" -> "Euler's number"
        else -> label
    }
    Box(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(KeyRadius))
            .background(fill)
            .focusRing(KeyRadius)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = if (style == KeyStyle.Equals) p.onAccent else p.text),
                role = Role.Button,
                onClick = onClick
            )
            .semantics { contentDescription = spoken },
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = textStyle,
            color = textColor,
            maxLines = 1,
            modifier = Modifier.clearAndSetSemantics {}
        )
    }
}

@Composable
private fun RecentPanel(
    history: HistoryStore,
    modifier: Modifier = Modifier,
    onInsert: (String) -> Unit,
    onOpenUnits: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val p = LocalCalci.current
    Column(modifier) {
        Row(
            Modifier.fillMaxWidth().height(HeaderHeight),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Recent", style = LabelText, color = p.muted)
            Spacer(Modifier.weight(1f))
            ActionLabel("All", onClick = onOpenHistory)
        }
        Spacer(Modifier.height(Gap))
        if (history.items.isEmpty()) {
            Text(
                "Results land here as you calculate.",
                style = HintText,
                color = p.muted
            )
            Spacer(Modifier.weight(1f))
        } else {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Gap)
            ) {
                items(history.items.take(5)) { line ->
                    val expression = line.substringBefore(" = ")
                    val result = line.substringAfter(" = ", "")
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(ControlRadius))
                            .clickable(
                                enabled = result.toFiniteDoubleOrNull() != null,
                                role = Role.Button
                            ) { onInsert(result) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            expression,
                            style = HintText,
                            color = p.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            result,
                            style = KeyText,
                            color = p.text,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(Gap))
        UnitConverterTile(onClick = onOpenUnits)
    }
}

@Composable
private fun UnitConverterTile(onClick: () -> Unit) {
    val p = LocalCalci.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(SurfaceRadius))
            .background(p.key)
            .focusRing(SurfaceRadius)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "⇄",
            style = TitleText,
            color = p.accentText,
            modifier = Modifier.clearAndSetSemantics {}
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Unit converter", style = BodyText, color = p.text)
            Text("13 categories", style = LabelText, color = p.muted)
        }
        Text(
            "›",
            style = TitleText,
            color = p.muted,
            modifier = Modifier.clearAndSetSemantics {}
        )
    }
}

private fun String.dropToken(): String {
    val groups = listOf("sin(", "cos(", "tan(", "ln(", "log(", "√(", "1/(")
    val hit = groups.firstOrNull { endsWith(it) }
    return if (hit != null) dropLast(hit.length) else dropLast(1)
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = p.body,
                    scrolledContainerColor = p.body
                ),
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
                        .widthIn(max = if (wide) 760.dp else 560.dp)
                        .fillMaxWidth()
                        .padding(Gutter)
                ) {
                    CategoryChips(
                        selectedIndex = categoryIndex,
                        onSelect = { index ->
                            categoryIndex = index
                            fromIndex = 0
                            toIndex = 1.coerceAtMost(categories[index].units.lastIndex)
                        }
                    )
                    Spacer(Modifier.height(Block))

                    if (wide) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                CalciField(
                                    label = "Value",
                                    value = valueText,
                                    onValueChange = { valueText = it },
                                    textStyle = KeyText,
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
                            SwapButton(
                                onClick = { swap() },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            Column(Modifier.weight(1f)) {
                                ResultCard(
                                    label = "Result",
                                    value = result,
                                    unit = category.units[toIndex].label,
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
                            textStyle = KeyText,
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
                        SwapButton(
                            onClick = { swap() },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        Spacer(Modifier.height(Gap))
                        ResultCard(
                            label = "Result",
                            value = result,
                            unit = category.units[toIndex].label,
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
private fun CategoryChips(selectedIndex: Int, onSelect: (Int) -> Unit) {
    val p = LocalCalci.current
    val state = rememberLazyListState()
    LaunchedEffect(selectedIndex) {
        state.animateScrollToItem(selectedIndex)
    }
    LazyRow(
        state = state,
        horizontalArrangement = Arrangement.spacedBy(Gap),
        modifier = Modifier.fillMaxWidth()
    ) {
        itemsIndexed(categories) { index, category ->
            val selected = index == selectedIndex
            Box(
                Modifier
                    .height(MinKeyHeight)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) p.operator else p.key)
                    .focusRing(12.dp)
                    .clickable(role = Role.Tab) { onSelect(index) }
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    category.name,
                    style = LabelText,
                    color = if (selected) p.operatorText else p.muted,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SwapButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = LocalCalci.current
    Box(
        modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(p.key)
            .focusRing(24.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Swap units" },
        contentAlignment = Alignment.Center
    ) {
        Text(
            "⇅",
            style = OperatorKeyText,
            color = p.operatorText,
            modifier = Modifier.clearAndSetSemantics {}
        )
    }
}

@Composable
private fun ResultCard(
    label: String,
    value: String,
    unit: String?,
    modifier: Modifier = Modifier
) {
    val p = LocalCalci.current
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(SurfaceRadius))
            .background(p.key)
            .clearAndSetSemantics {
                contentDescription = buildString {
                    append("$label: $value")
                    if (unit != null) append(" $unit")
                }
            }
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(label, style = LabelText, color = p.muted)
        Spacer(Modifier.height(6.dp))
        InstrumentScale {
            Text(
                value,
                style = ReadoutText,
                color = if (value == "Error") p.operatorText else p.text,
                maxLines = 1,
                softWrap = false,
                autoSize = ReadoutAutoSize,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (unit != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                unit,
                style = HintText,
                color = p.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
                    .clip(RoundedCornerShape(ControlRadius))
                    .background(p.key)
                    .clearAndSetSemantics { contentDescription = "$label: $value" }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    value,
                    style = ReadoutText,
                    color = p.text,
                    maxLines = 1,
                    softWrap = false,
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
                modifier = Modifier.padding(start = 4.dp)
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
        containerColor = p.body,
        topBar = {
            TopAppBar(
                title = { ScreenTitle("History") },
                actions = {
                    ActionLabel("Clear history", enabled = history.items.isNotEmpty()) {
                        history.clear()
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = p.body,
                    scrolledContainerColor = p.body
                ),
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
                    Modifier.widthIn(max = 480.dp).padding(Gutter),
                    verticalArrangement = Arrangement.spacedBy(Gap)
                ) {
                    Text(
                        "◷",
                        style = ReadoutText,
                        color = p.accentText,
                        modifier = Modifier.clearAndSetSemantics {}
                    )
                    Text("Nothing calculated yet", style = BodyText, color = p.text)
                    Text(
                        "Evaluate something on the Calculator screen and it lands here, newest first.",
                        style = HintText,
                        color = p.muted
                    )
                }
            }
        } else {
            LazyColumn(
                Modifier.padding(padding).fillMaxSize().background(p.body),
                contentPadding = PaddingValues(vertical = Gutter),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(history.items) { line ->
                    Column(
                        Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxWidth()
                            .padding(horizontal = Gutter, vertical = 4.dp)
                            .clip(RoundedCornerShape(ControlRadius))
                            .background(p.key)
                            .padding(16.dp)
                    ) {
                        Text(
                            line.substringBefore(" = "),
                            style = HintText,
                            color = p.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            line.substringAfter(" = ", line),
                            style = KeyText,
                            color = p.text,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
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
        containerColor = p.body,
        topBar = {
            TopAppBar(
                title = { ScreenTitle("Multi-Calci") },
                actions = {
                    ActionLabel(if (dark) "Light mode" else "Dark mode") { onToggleTheme() }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = p.body,
                    scrolledContainerColor = p.body
                ),
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        Box(
            Modifier.padding(padding).fillMaxSize().background(p.body),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(150.dp),
                contentPadding = PaddingValues(Gutter),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()
            ) {
                gridItems(tools, key = { it.id }) { tool ->
                    ToolTile(tool) { onOpen(tool.id) }
                }
            }
        }
    }
}

@Composable
private fun ToolTile(tool: Tool, onClick: () -> Unit) {
    val p = LocalCalci.current
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 124.dp)
            .clip(RoundedCornerShape(SurfaceRadius))
            .background(p.key)
            .focusRing(SurfaceRadius)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(Gutter)
    ) {
        Text(
            tool.glyph,
            style = TitleText,
            color = p.accentText,
            modifier = Modifier.clearAndSetSemantics {}
        )
        Spacer(Modifier.height(14.dp))
        Text(tool.name, style = BodyText, color = p.text, maxLines = 2)
        Spacer(Modifier.height(4.dp))
        Text(
            tool.hint,
            style = LabelText,
            color = p.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
        containerColor = p.body,
        topBar = {
            TopAppBar(
                title = { ScreenTitle(tool.name, onBack) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = p.body,
                    scrolledContainerColor = p.body
                ),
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
                Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(Gutter),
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
                        enabled = range != null,
                        primary = true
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
        if (tokens.any { it.isEmpty() }) return "Separate with commas"
        val values = tokens.map {
            it.toFiniteDoubleOrNull() ?: return "Separate with commas"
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
            if (screen == "history" || screen == "calculator" || screen == "calculator-fx") {
                add("12 × 4 = 48")
                add("sin(30) = 0.5")
                add("2 + 2 = 4")
            }
        }
    }
    CalciTheme(dark = dark) {
        when (screen) {
            "calculator" -> CalculatorScreen(history = history, demo = true)
            "calculator-fx" -> CalculatorScreen(history = history, demo = true, startExpanded = true)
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
