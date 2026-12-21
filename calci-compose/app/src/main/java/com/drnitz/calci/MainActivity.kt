package com.drnitz.calci

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

// ---------------------------------------------------------------------------
// Routes
// ---------------------------------------------------------------------------
@Serializable data object CalcNav : NavKey
@Serializable data object UnitsNav : NavKey

private data class DrawerDestination(
    val id: String,
    val label: String,
    val glyph: String,
    val route: NavKey
)

private val primaryDestinations = listOf(
    DrawerDestination("calculator", "Calculator", "∑", CalcNav),
    DrawerDestination("converter", "Unit converter", "⇄", UnitsNav)
)

// Future tools go here, directly in the drawer. No Tools tab, no placeholder
// rows: an entry appears only when the tool it opens exists.
private val toolDestinations = emptyList<DrawerDestination>()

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

private val TabletSciRows = listOf(
    listOf("sin", "cos", "tan"),
    listOf("ln", "log", "√"),
    listOf("x²", "xʸ", "n!"),
    listOf("π", "1/x", "e")
)

private enum class KeyStyle { Number, Function, Operator, Equals, Ghost }

private fun keyStyle(label: String): KeyStyle = when (label) {
    "=" -> KeyStyle.Equals
    "+", "−", "×", "÷" -> KeyStyle.Operator
    "AC", "Del", "%", "()" -> KeyStyle.Function
    else -> KeyStyle.Number
}

// ---------------------------------------------------------------------------
// App shell: calculator first, navigation in a top drawer
//
// The bottom bar and rail are gone: the keypad is the content and needs the
// height. A modal drawer keeps navigation one tap away without permanently
// taking space from the calculator. There is no Tools tab; future tools are
// added directly to the drawer list. skills/design.md records the decision.
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalciApp(dark: Boolean, onToggleTheme: () -> Unit) {
    val backStack = rememberNavBackStack(CalcNav)
    val context = LocalContext.current
    val history = remember(context) { HistoryStore(context) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val current = backStack.lastOrNull()

    fun showTopLevel(key: NavKey) {
        // Top-level taps reset to [CalcNav] plus the destination, so a tap
        // never leaves duplicate roots or orphaned detail entries behind.
        if (backStack.size == 1 && backStack.lastOrNull() == key) return
        while (backStack.size > 1) backStack.removeLastOrNull()
        if (backStack.lastOrNull() != key) backStack.add(key)
    }

    fun openDrawer() {
        scope.launch { drawerState.open() }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(LocalCalci.current.body)) {
        val drawerWidth = (maxWidth * 0.86f).coerceAtMost(320.dp)
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = true,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.width(drawerWidth),
                    drawerContainerColor = LocalCalci.current.surface,
                    drawerContentColor = LocalCalci.current.text
                ) {
                    CalciDrawer(
                        selected = current,
                        dark = dark,
                        onToggleTheme = onToggleTheme,
                        onNavigate = { key ->
                            scope.launch {
                                drawerState.close()
                                showTopLevel(key)
                            }
                        }
                    )
                }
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
                            onOpenMenu = ::openDrawer
                        )
                    }
                    entry<UnitsNav> {
                        ConverterScreen(onOpenMenu = ::openDrawer)
                    }
                }
            )
        }
        // Composed last so it takes precedence over NavDisplay's back handler
        // while the drawer is open.
        BackHandler(enabled = drawerState.isOpen) {
            scope.launch { drawerState.close() }
        }
    }
}

@Composable
private fun CalciDrawer(
    selected: NavKey?,
    dark: Boolean,
    onToggleTheme: () -> Unit,
    onNavigate: (NavKey) -> Unit
) {
    val p = LocalCalci.current
    Column(Modifier.fillMaxSize()) {
        Text(
            "Multi-Calci",
            style = TitleText,
            color = p.text,
            modifier = Modifier.padding(start = Gutter, end = Gutter, top = 24.dp, bottom = Gap)
        )
        LazyColumn(
            Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = Gap),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(
                items = primaryDestinations,
                key = { it.id },
                contentType = { "destination" }
            ) { destination ->
                DrawerRow(
                    glyph = destination.glyph,
                    label = destination.label,
                    selected = selected == destination.route,
                    onClick = { onNavigate(destination.route) }
                )
            }
            if (toolDestinations.isNotEmpty()) {
                item(key = "tools-label", contentType = "section") {
                    Text(
                        "Tools",
                        style = LabelText,
                        color = p.muted,
                        modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 4.dp)
                    )
                }
                items(
                    items = toolDestinations,
                    key = { it.id },
                    contentType = { "tool" }
                ) { destination ->
                    DrawerRow(
                        glyph = destination.glyph,
                        label = destination.label,
                        selected = selected == destination.route,
                        onClick = { onNavigate(destination.route) }
                    )
                }
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .height(52.dp)
                .clip(RoundedCornerShape(ControlRadius))
                .background(p.key)
                .focusRing(ControlRadius)
                .toggleable(value = dark, role = Role.Switch) { onToggleTheme() }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (dark) "☾" else "☀",
                style = BodyText,
                color = p.muted,
                modifier = Modifier.width(32.dp).clearAndSetSemantics {}
            )
            Text(
                "Dark theme",
                style = BodyText,
                color = p.text,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = dark,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = p.onAccent,
                    checkedTrackColor = p.accent,
                    uncheckedThumbColor = p.muted,
                    uncheckedTrackColor = p.keyPressed
                )
            )
        }
        Spacer(Modifier.height(Gutter))
    }
}

@Composable
private fun DrawerRow(
    glyph: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val p = LocalCalci.current
    Row(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(ControlRadius))
            .background(if (selected) p.key else Color.Transparent)
            .focusRing(ControlRadius)
            .selectable(selected = selected, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            glyph,
            style = TitleText,
            color = if (selected) p.accentText else p.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(32.dp).clearAndSetSemantics {}
        )
        Spacer(Modifier.width(12.dp))
        Text(
            label,
            style = BodyText,
            color = if (selected) p.text else p.muted
        )
    }
}

// ---------------------------------------------------------------------------
// Shared pieces
// ---------------------------------------------------------------------------
@Composable
private fun ScreenTitle(title: String) {
    Text(title, style = TitleText)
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
    onOpenMenu: () -> Unit = {}
) {
    val p = LocalCalci.current
    var expression by rememberSaveable { mutableStateOf(if (demo) "12 × 4 + 2" else "") }
    var preview by rememberSaveable { mutableStateOf(if (demo) "50" else "0") }
    var degrees by rememberSaveable { mutableStateOf(true) }
    var justEvaluated by rememberSaveable { mutableStateOf(demo) }
    var expanded by rememberSaveable { mutableStateOf(startExpanded) }
    var historyOpen by rememberSaveable { mutableStateOf(false) }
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
            val formatted = value.fmt()
            preview = formatted
            justEvaluated = true
            history.add(expression, formatted)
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

    Box(Modifier.fillMaxSize()) {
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
                            Key.Escape -> {
                                if (historyOpen) historyOpen = false else press("AC")
                                true
                            }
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
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    InstrumentScale {
                        if (wide) {
                            TabletCalculator(
                                expression = expression,
                                preview = preview,
                                evaluated = justEvaluated,
                                degrees = degrees,
                                canCopy = expression.isNotBlank() && preview != "Error",
                                history = history,
                                maxWidth = maxWidth,
                                maxHeight = maxHeight,
                                onKey = ::press,
                                onToggleDegrees = { degrees = !degrees; refresh() },
                                onCopy = { context.copyText(preview, "Copied result") },
                                onInsert = { value ->
                                    if (value.toFiniteDoubleOrNull() != null) {
                                        expression = value
                                        justEvaluated = false
                                        refresh()
                                    }
                                },
                                onOpenMenu = onOpenMenu,
                                onOpenHistory = { historyOpen = true }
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
                                onCopy = { context.copyText(preview, "Copied result") },
                                onOpenMenu = onOpenMenu,
                                onOpenHistory = { historyOpen = true }
                            )
                        }
                    }
                }
            }
        }
        if (historyOpen) {
            HistorySheet(history = history, onDismiss = { historyOpen = false })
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
    onCopy: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenHistory: () -> Unit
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
            onCopy = onCopy,
            onOpenMenu = onOpenMenu,
            onOpenHistory = onOpenHistory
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
private fun TabletCalculator(
    expression: String,
    preview: String,
    evaluated: Boolean,
    degrees: Boolean,
    canCopy: Boolean,
    history: HistoryStore,
    maxWidth: Dp,
    maxHeight: Dp,
    onKey: (String) -> Unit,
    onToggleDegrees: () -> Unit,
    onCopy: () -> Unit,
    onInsert: (String) -> Unit,
    onOpenMenu: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val historyWidth = (maxWidth * 0.27f).coerceIn(240.dp, 340.dp)
    val padGap = Gap * 2
    val contentWidth = maxWidth - historyWidth - Gutter * 2
    val padWidth = (contentWidth - padGap) * 4 / 7
    val heightForKeys = maxHeight - Gutter * 2 - HeaderHeight - MinDisplayHeight - Block - KeyGap * 4
    val keyHeight = minOf(
        ((padWidth - KeyGap * 3) / 4).coerceIn(MinKeyHeight, MaxKeyHeight),
        (heightForKeys / 5).coerceIn(MinKeyHeight, MaxKeyHeight)
    )

    Row(Modifier.fillMaxSize()) {
        HistoryPane(
            history = history,
            modifier = Modifier.width(historyWidth).fillMaxHeight(),
            onInsert = onInsert
        )
        Column(
            Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(horizontal = Gutter, vertical = Gutter)
        ) {
            CalculatorHeader(
                degrees = degrees,
                expanded = true,
                canCopy = canCopy,
                showSciToggle = false,
                modifier = Modifier.fillMaxWidth(),
                onToggleDegrees = onToggleDegrees,
                onToggleSci = {},
                onCopy = onCopy,
                onOpenMenu = onOpenMenu,
                onOpenHistory = onOpenHistory
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = Gap),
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
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(padGap)
            ) {
                SciPad(
                    rows = TabletSciRows,
                    keyHeight = keyHeight,
                    gap = KeyGap,
                    modifier = Modifier.weight(3f),
                    onKey = onKey
                )
                Keypad(
                    keyHeight = keyHeight,
                    modifier = Modifier.weight(4f),
                    onKey = onKey
                )
            }
        }
    }
}

@Composable
private fun HistoryPane(
    history: HistoryStore,
    modifier: Modifier = Modifier,
    onInsert: (String) -> Unit
) {
    val p = LocalCalci.current
    val entries = history.items
    val groups = remember(entries) {
        entries.groupBy { historyDateLabel(it.createdAt) }
    }
    Column(modifier.background(p.surface).padding(top = Gutter)) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(HeaderHeight)
                .padding(horizontal = Gutter),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("History", style = TitleText, color = p.text)
            Spacer(Modifier.weight(1f))
            HeaderChip(
                label = "Clear",
                enabled = entries.isNotEmpty(),
                onClick = { history.clear() }
            )
        }
        if (entries.isEmpty()) {
            Box(
                Modifier.fillMaxWidth().weight(1f).padding(horizontal = Gutter),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Results land here as you calculate.",
                    style = HintText,
                    color = p.muted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(
                    start = Gutter,
                    end = Gutter,
                    top = Gap,
                    bottom = Gutter
                ),
                verticalArrangement = Arrangement.spacedBy(Gap)
            ) {
                groups.forEach { (date, dayEntries) ->
                    item(key = "date-$date", contentType = "date") {
                        Text(
                            date,
                            style = LabelText,
                            color = p.muted,
                            modifier = Modifier.padding(top = Gap, bottom = 2.dp)
                        )
                    }
                    items(
                        items = dayEntries,
                        key = { it.id },
                        contentType = { "pane-entry" }
                    ) { entry ->
                        HistoryPaneRow(entry = entry, onInsert = onInsert)
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryPaneRow(
    entry: HistoryEntry,
    onInsert: (String) -> Unit
) {
    val p = LocalCalci.current
    val canInsert = entry.result.toFiniteDoubleOrNull() != null
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ControlRadius))
            .focusRing(ControlRadius)
            .clickable(
                enabled = canInsert,
                role = Role.Button,
                onClick = { onInsert(entry.result) }
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.End
    ) {
        ScrollableLine(
            text = entry.expression,
            style = HintText,
            color = p.muted,
            scrollToEnd = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(2.dp))
        ScrollableLine(
            text = entry.result,
            style = KeyText,
            color = p.text,
            scrollToEnd = false,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private val HistoryDateFormat: DateTimeFormatter =
    DateTimeFormatter.ofPattern("MMMM d", Locale.US)

private fun historyDateLabel(createdAt: Long): String =
    if (createdAt <= 0L) "Earlier"
    else HistoryDateFormat.format(
        Instant.ofEpochMilli(createdAt).atZone(ZoneId.systemDefault()).toLocalDate()
    )

@Composable
private fun CalculatorHeader(
    degrees: Boolean,
    expanded: Boolean,
    canCopy: Boolean,
    showSciToggle: Boolean,
    modifier: Modifier = Modifier,
    onToggleDegrees: () -> Unit,
    onToggleSci: () -> Unit,
    onCopy: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenHistory: () -> Unit
) {
    Row(
        modifier.height(HeaderHeight),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeaderChip(
            label = "☰",
            contentDescription = "Open menu",
            onClick = onOpenMenu
        )
        Spacer(Modifier.width(4.dp))
        HeaderChip(if (degrees) "DEG" else "RAD", onClick = onToggleDegrees)
        Spacer(Modifier.weight(1f))
        if (showSciToggle) {
            HeaderChip("fx", active = expanded, onClick = onToggleSci)
            Spacer(Modifier.width(4.dp))
        }
        HeaderChip(
            label = "◷",
            contentDescription = "History",
            onClick = onOpenHistory
        )
        Spacer(Modifier.width(4.dp))
        HeaderChip("Copy", enabled = canCopy, onClick = onCopy)
    }
}

@Composable
private fun HeaderChip(
    label: String,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    enabled: Boolean = true,
    contentDescription: String? = null,
    onClick: () -> Unit
) {
    val p = LocalCalci.current
    Box(
        modifier
            .defaultMinSize(minWidth = MinKeyHeight)
            .height(MinKeyHeight)
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) p.operator else Color.Transparent)
            .focusRing(12.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = if (contentDescription != null) GlyphText else LabelText,
            color = when {
                !enabled -> p.muted.copy(alpha = 0.45f)
                active -> p.operatorText
                else -> p.muted
            },
            modifier = if (contentDescription != null) Modifier.clearAndSetSemantics {} else Modifier
        )
    }
}

// While typing, the expression is the main line and the live preview sits
// beneath it. After =, the answer takes over and the formula moves above in
// muted lettering. Lines auto-size down to a readable floor, then scroll
// horizontally instead of clipping when the input or answer gets longer.
@Composable
private fun Display(
    expression: String,
    result: String,
    evaluated: Boolean,
    modifier: Modifier = Modifier,
    wide: Boolean = false
) {
    val p = LocalCalci.current
    val minFontSize = if (wide) 24f else 22f
    val maxFontSize = if (wide) 80f else 72f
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
        if (evaluated) {
            ScrollableLine(
                text = expression,
                style = ExpressionText,
                color = p.muted,
                scrollToEnd = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(Gap))
            ReadoutLine(
                text = result,
                style = ReadoutText,
                color = if (result == "Error") p.operatorText else p.text,
                minFontSize = minFontSize,
                maxFontSize = maxFontSize,
                scrollToEnd = false,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            ReadoutLine(
                text = expression.ifBlank { "0" },
                style = ReadoutText,
                color = p.text,
                minFontSize = minFontSize,
                maxFontSize = maxFontSize,
                scrollToEnd = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (expression.isNotBlank()) {
                Spacer(Modifier.height(Gap))
                ScrollableLine(
                    text = "= $result",
                    style = ExpressionText,
                    color = p.muted,
                    scrollToEnd = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ReadoutLine(
    text: String,
    style: TextStyle,
    color: Color,
    minFontSize: Float,
    maxFontSize: Float,
    scrollToEnd: Boolean,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier) {
        val viewportPx = constraints.maxWidth
        val measurer = rememberTextMeasurer()
        val density = LocalDensity.current
        val chosenSize = remember(text, viewportPx, style, minFontSize, maxFontSize, density) {
            fun fits(size: Float): Boolean = measurer.measure(
                text = text,
                style = style.copy(fontSize = size.sp),
                maxLines = 1,
                softWrap = false
            ).size.width <= viewportPx
            var size = maxFontSize
            var fit: Float? = null
            while (size > minFontSize) {
                if (fits(size)) {
                    fit = size
                    break
                }
                size -= 4f
            }
            if (fit == null && fits(minFontSize)) fit = minFontSize
            fit
        }
        if (chosenSize != null) {
            Text(
                text = text,
                style = style.copy(fontSize = chosenSize.sp),
                color = color,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            ScrollableLine(
                text = text,
                style = style.copy(fontSize = minFontSize.sp),
                color = color,
                scrollToEnd = scrollToEnd,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ScrollableLine(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    scrollToEnd: Boolean = false
) {
    BoxWithConstraints(modifier) {
        val viewport = maxWidth
        val scroll = rememberScrollState()
        if (scrollToEnd) {
            LaunchedEffect(text, scroll.maxValue) {
                if (scroll.maxValue > 0) scroll.scrollTo(scroll.maxValue)
            }
        }
        Box(Modifier.fillMaxWidth().horizontalScroll(scroll)) {
            Text(
                text = text,
                style = style,
                color = color,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.End,
                modifier = Modifier.widthIn(min = viewport)
            )
        }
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
    gap: Dp = SciGap,
    onKey: (String) -> Unit
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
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

private fun String.dropToken(): String {
    val groups = listOf("sin(", "cos(", "tan(", "ln(", "log(", "√(", "1/(")
    val hit = groups.firstOrNull { endsWith(it) }
    return if (hit != null) dropLast(hit.length) else dropLast(1)
}

private fun Context.copyText(text: String, confirmation: String? = null) {
    val manager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    manager.setPrimaryClip(ClipData.newPlainText("Multi-Calci", text))
    // Android 13+ shows its own clipboard confirmation; older versions need a toast.
    if (confirmation != null && Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        Toast.makeText(this, confirmation, Toast.LENGTH_SHORT).show()
    }
}

// ---------------------------------------------------------------------------
// Unit converter
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConverterScreen(onOpenMenu: () -> Unit = {}) {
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
                navigationIcon = {
                    HeaderChip(
                        label = "☰",
                        contentDescription = "Open menu",
                        onClick = onOpenMenu,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                },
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

// ---------------------------------------------------------------------------
// History: an overlay on the calculator, with copy formula / copy answer
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistorySheet(history: HistoryStore, onDismiss: () -> Unit) {
    val p = LocalCalci.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = p.surface,
        contentColor = p.text
    ) {
        HistorySheetContent(history = history)
    }
}

@Composable
private fun HistorySheetContent(history: HistoryStore) {
    val p = LocalCalci.current
    val context = LocalContext.current
    val entries = history.items
    val listState = rememberLazyListState()
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Gutter)
            .padding(top = 4.dp, bottom = Gutter)
    ) {
        Row(
            Modifier.fillMaxWidth().height(HeaderHeight),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("History", style = TitleText, color = p.text)
            Spacer(Modifier.weight(1f))
            ActionLabel("Clear all", enabled = entries.isNotEmpty()) { history.clear() }
        }
        Spacer(Modifier.height(Gap))
        if (entries.isEmpty()) {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Gap)
            ) {
                Text(
                    "◷",
                    style = TitleText,
                    color = p.accentText,
                    modifier = Modifier.clearAndSetSemantics {}
                )
                Text("Nothing calculated yet", style = BodyText, color = p.text)
                Text(
                    "Evaluate an expression on the calculator and it lands here, newest first.",
                    style = HintText,
                    color = p.muted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                Modifier.fillMaxWidth().weight(1f, fill = false),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(Gap),
                contentPadding = PaddingValues(bottom = Gap)
            ) {
                items(
                    items = entries,
                    key = { it.id },
                    contentType = { "history" }
                ) { entry ->
                    HistoryCard(
                        entry = entry,
                        onCopyFormula = {
                            context.copyText(entry.expression, "Copied formula")
                        },
                        onCopyAnswer = {
                            context.copyText(entry.result, "Copied answer")
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HistoryCard(
    entry: HistoryEntry,
    onCopyFormula: () -> Unit,
    onCopyAnswer: () -> Unit
) {
    val p = LocalCalci.current
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(SurfaceRadius))
            .background(p.key)
            .padding(16.dp)
    ) {
        ScrollableLine(
            text = entry.expression,
            style = HintText,
            color = p.muted,
            scrollToEnd = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(2.dp))
        ScrollableLine(
            text = entry.result,
            style = KeyText,
            color = p.text,
            scrollToEnd = false,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(Gap))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Gap),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CopyAction(label = "Copy formula", onClick = onCopyFormula)
            CopyAction(label = "Copy answer", onClick = onCopyAnswer)
        }
    }
}

@Composable
private fun CopyAction(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val p = LocalCalci.current
    AssistChip(
        onClick = onClick,
        label = {
            Text(label, style = LabelText, maxLines = 1)
        },
        leadingIcon = {
            Text(
                "⧉",
                style = LabelText,
                modifier = Modifier.clearAndSetSemantics {}
            )
        },
        modifier = modifier,
        shape = CircleShape,
        border = null,
        colors = AssistChipDefaults.assistChipColors(
            containerColor = p.keyPressed,
            labelColor = p.text,
            leadingIconContentColor = p.accentText
        )
    )
}

private fun String.toFiniteDoubleOrNull(): Double? =
    trim().toDoubleOrNull()?.takeIf { it.isFinite() }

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
    val history = remember(screen) {
        HistoryStore(null).apply {
            if (screen == "history" || screen == "calculator" || screen == "calculator-fx") {
                val zone = ZoneId.systemDefault()
                val earlier = LocalDate.of(2026, 9, 24)
                    .atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
                val later = LocalDate.of(2026, 10, 2)
                    .atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
                add("2 + 2", "4", createdAt = earlier)
                add("sin(30)", "0.5", createdAt = later)
                add("12 × 4", "48", createdAt = later)
            }
        }
    }
    CalciTheme(dark = dark) {
        when (screen) {
            "calculator" -> CalculatorScreen(history = history, demo = true)
            "calculator-fx" -> CalculatorScreen(history = history, demo = true, startExpanded = true)
            "converter" -> ConverterScreen()
            "drawer" -> CalciDrawerPreview(dark = dark)
            "history" -> CalciHistorySheetPreview(history = history)
            "history-empty" -> CalciHistorySheetPreview(history = history)
            else -> CalculatorScreen(history = history, demo = true)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalciDrawerPreview(dark: Boolean) {
    val p = LocalCalci.current
    Box(Modifier.fillMaxSize().background(p.body)) {
        ModalDrawerSheet(
            modifier = Modifier.width(320.dp).fillMaxHeight(),
            drawerContainerColor = p.surface,
            drawerContentColor = p.text
        ) {
            CalciDrawer(
                selected = CalcNav,
                dark = dark,
                onToggleTheme = {},
                onNavigate = {}
            )
        }
    }
}

@Composable
private fun CalciHistorySheetPreview(history: HistoryStore) {
    val p = LocalCalci.current
    Box(
        Modifier.fillMaxSize().background(p.body),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(p.surface)
                .padding(top = 12.dp)
        ) {
            HistorySheetContent(history = history)
        }
    }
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
private fun DrawerPreview() {
    CalciScreenPreview("drawer", dark = true)
}

@FormFactorPreviews
@Composable
private fun HistoryPreview() {
    CalciScreenPreview("history", dark = true)
}

@FormFactorPreviews
@Composable
private fun HistoryEmptyPreview() {
    CalciScreenPreview("history-empty", dark = true)
}
