package com.drnitz.calci

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.adaptive.navigationsuite.ExperimentalMaterial3AdaptiveNavigationSuiteApi
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScope
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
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
import java.util.Locale

// ---------------------------------------------------------------------------
// Navigation keys (serializable so the back stack survives configuration changes)
// ---------------------------------------------------------------------------
@Serializable data object ToolsKey : NavKey
@Serializable data object CalculatorKey : NavKey
@Serializable data object ConverterKey : NavKey
@Serializable data object HistoryKey : NavKey

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3AdaptiveApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { MultiCalciTheme { MultiCalciApp() } }
    }
}

// ---------------------------------------------------------------------------
// Theme
// ---------------------------------------------------------------------------
private val Accent = Color(0xFFFF9F43)
private val Bg = Color(0xFF101018)
private val Panel = Color(0xFF1C1C29)
private val Btn = Color(0xFF2A2A3C)
private val BtnSci = Color(0xFF232333)
private val Muted = Color(0xFF9E9EB5)

private val DarkColors = darkColorScheme(
    primary = Accent,
    onPrimary = Bg,
    secondary = Accent,
    background = Bg,
    onBackground = Color.White,
    surface = Panel,
    onSurface = Color.White,
    surfaceVariant = Btn,
    onSurfaceVariant = Muted
)

@Composable
fun MultiCalciTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}

// ---------------------------------------------------------------------------
// Adaptive app shell: NavigationSuiteScaffold + Navigation 3 list-detail scenes
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalMaterial3AdaptiveNavigationSuiteApi::class)
@Composable
fun MultiCalciApp() {
    val backStack = rememberNavBackStack(ToolsKey)
    val context = LocalContext.current
    val history = remember(context) { HistoryStore(context) }

    // Zero spacer between panes so the two panes sit flush on tablets/desktops.
    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val directive = remember(adaptiveInfo) {
        calculatePaneScaffoldDirective(adaptiveInfo).copy(horizontalPartitionSpacerSize = 0.dp)
    }
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(directive = directive)

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            fun navItem(label: String, glyph: String, key: NavKey) {
                item(
                    icon = { Text(glyph, textAlign = TextAlign.Center) },
                    label = { Text(label) },
                    selected = backStack.lastOrNull() == key,
                    onClick = {
                        if (backStack.lastOrNull() != key) {
                            if (backStack.size > 1) backStack[backStack.lastIndex] = key
                            else backStack.add(key)
                        }
                    }
                )
            }
            navItem("Tools", "≡", ToolsKey)
            navItem("Calc", "∑", CalculatorKey)
            navItem("Units", "⇄", ConverterKey)
            navItem("History", "◷", HistoryKey)
        }
    ) {
        Box(Modifier.fillMaxSize()) {
            NavDisplay(
                backStack = backStack,
                onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                sceneStrategies = listOf(listDetailStrategy),
                entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
                entryProvider = entryProvider {
                    entry<ToolsKey>(
                        metadata = ListDetailSceneStrategy.listPane(
                            detailPlaceholder = { PlaceholderPane() }
                        )
                    ) {
                        ToolsListScreen(onOpen = { backStack.add(it) })
                    }
                    entry<CalculatorKey>(metadata = ListDetailSceneStrategy.detailPane()) {
                        CalculatorScreen(history)
                    }
                    entry<ConverterKey>(metadata = ListDetailSceneStrategy.detailPane()) {
                        ConverterScreen()
                    }
                    entry<HistoryKey>(metadata = ListDetailSceneStrategy.detailPane()) {
                        HistoryScreen(history)
                    }
                }
            )
        }
    }
}

@Composable
private fun PlaceholderPane() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Choose a tool to see it here", color = Muted, fontSize = 16.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolsListScreen(onOpen: (NavKey) -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("Multi-Calci") }) }) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(tools) { tool ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(Panel, RoundedCornerShape(12.dp))
                        .clickable { onOpen(tool.key) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tool.glyph, color = Accent, fontSize = 18.sp, modifier = Modifier.width(32.dp))
                    Text(tool.title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private data class Tool(val key: NavKey, val title: String, val glyph: String)
private val tools = listOf(
    Tool(CalculatorKey, "Calculator", "∑"),
    Tool(ConverterKey, "Unit converter", "⇄"),
    Tool(HistoryKey, "History", "◷")
)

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
    val context = LocalContext.current

    fun refresh() {
        if (expression.isBlank()) {
            preview = "0"
        } else {
            preview = try {
                ExpressionParser(expression, degrees).parse().fmt()
            } catch (_: Exception) { "—" }
        }
    }

    fun evaluate() {
        try {
            val value = ExpressionParser(expression, degrees).parse()
            if (value.isNaN() || value.isInfinite()) throw ArithmeticException("Undefined")
            lastAnswer = value
            preview = value.fmt()
            justEvaluated = true
            history.add("$expression = ${value.fmt()}")
        } catch (e: Exception) {
            preview = "Error"
        }
    }

    fun appendToken(token: String) {
        if (justEvaluated) { expression = ""; justEvaluated = false }
        expression = when (token) {
            "C" -> { preview = "0"; "" }
            "⌫" -> expression.dropLast(1)
            "±" -> if (expression.endsWith("−")) expression.dropLast(1) else expression + "−"
            "1/x" -> try { (1.0 / ExpressionParser(expression, degrees).parse()).fmt() }
                     catch (_: Exception) { expression }
            "Ans" -> expression + lastAnswer.fmt()
            "x²" -> expression + "^2"
            "xʸ" -> expression + "^"
            "√" -> expression + "√("
            "n!" -> expression + "!"
            else -> expression + token
        }
        refresh()
    }

    var showFunctions by rememberSaveable { mutableStateOf(false) }

    Scaffold(topBar = { TopAppBar(title = { Text("Calculator") }) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Panel, RoundedCornerShape(12.dp))
                        .padding(20.dp)
                        .onPreviewKeyEvent { event ->
                            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                            val key = when (event.key) {
                                Key.Zero -> "0"; Key.One -> "1"; Key.Two -> "2"
                                Key.Three -> "3"; Key.Four -> "4"; Key.Five -> "5"
                                Key.Six -> "6"; Key.Seven -> "7"; Key.Eight -> "8"
                                Key.Nine -> "9"; Key.Period -> "."
                                Key.Plus -> "+"; Key.Minus -> "−"; Key.Multiply -> "×"
                                Key.Slash -> "÷"; Key.Enter -> "="; Key.Backspace -> "⌫"
                                Key.Escape -> "C"
                                else -> null
                            }
                            if (key == null) false else {
                                if (key == "=") evaluate() else appendToken(key)
                                true
                            }
                        }
                ) {
                    Text(
                        expression.ifEmpty { " " },
                        color = Muted,
                        fontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        preview,
                        color = Color.White,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { degrees = !degrees; refresh() }) {
                            Text(if (degrees) "DEG" else "RAD", color = Accent)
                        }
                        TextButton(onClick = { showFunctions = !showFunctions }) {
                            Text(if (showFunctions) "Hide functions" else "Show functions", color = Accent)
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { context.copy(preview) }) {
                            Text("Copy", color = Accent)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                if (showFunctions) {
                    functionRows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { label ->
                                CalcKey(label, true, Modifier.weight(1f)) { appendToken(label) }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }

                basicRows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { label ->
                            CalcKey(label, label in operatorLabels, Modifier.weight(1f)) {
                                if (label == "=") evaluate() else appendToken(label)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcKey(
    label: String,
    accent: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (accent) BtnSci else Btn,
            contentColor = if (accent) Accent else Color.White
        ),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(4.dp)
    ) {
        Text(label, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

private val basicRows = listOf(
    listOf("C", "⌫", "%", "÷"),
    listOf("7", "8", "9", "×"),
    listOf("4", "5", "6", "−"),
    listOf("1", "2", "3", "+"),
    listOf("±", "0", ".", "=")
)

private val functionRows = listOf(
    listOf("sin", "cos", "tan", "ln", "log"),
    listOf("√", "x²", "xʸ", "n!", "π"),
    listOf("(", ")", "1/x", "Ans", "e")
)

private val operatorLabels = setOf("C", "⌫", "%", "÷", "×", "−", "+", "=")

internal fun Double.fmt(): String {
    if (isNaN()) return "Error"
    if (isInfinite()) return if (this > 0) "∞" else "-∞"
    if (this == 0.0) return "0"
    val a = kotlin.math.abs(this)
    if (a >= 1e12 || a < 1e-6) return String.format(Locale.US, "%.6E", this)
    var s = String.format(Locale.US, "%.10f", this)
    if (s.contains('.')) {
        s = s.replace(Regex("0+$"), "")
        if (s.endsWith('.')) s = s.dropLast(1)
    }
    return s
}

// Recursive-descent expression parser (same grammar as the original app)
internal class ExpressionParser(input: String, private val degrees: Boolean) {
    private val s = input.replace("×", "*").replace("÷", "/").replace("−", "-")
        .replace("√", "sqrt").replace("π", "pi")
    private var i = 0

    fun parse(): Double {
        val v = expr()
        skip()
        if (i < s.length) throw RuntimeException("Unexpected '${s[i]}'")
        return v
    }

    private fun skip() { while (i < s.length && s[i].isWhitespace()) i++ }

    private fun eat(t: String): Boolean {
        skip()
        return if (s.startsWith(t, i)) { i += t.length; true } else false
    }

    private fun expr(): Double {
        var v = term()
        while (true) {
            if (eat("+")) v += term()
            else if (eat("-")) v -= term()
            else break
        }
        return v
    }

    private fun term(): Double {
        var v = unary()
        while (true) {
            if (eat("*")) v *= unary()
            else if (eat("/")) {
                val d = unary()
                if (d == 0.0) throw ArithmeticException("Cannot divide by 0")
                v /= d
            } else break
        }
        return v
    }

    private fun unary(): Double = when {
        eat("-") -> -unary()
        eat("+") -> unary()
        else -> power()
    }

    private fun power(): Double {
        var v = atom()
        if (eat("^")) v = Math.pow(v, unary())
        return v
    }

    private fun atom(): Double {
        skip()
        if (i >= s.length) throw RuntimeException("Incomplete expression")
        val c = s[i]
        var v: Double
        if (c == '(') {
            i++; v = expr()
            if (!eat(")")) throw RuntimeException("Missing )")
        } else if (c.isDigit() || c == '.') {
            v = number()
        } else if (c.isLetter()) {
            val st = i
            while (i < s.length && s[i].isLetter()) i++
            val id = s.substring(st, i).lowercase(Locale.US)
            if (id == "pi") v = Math.PI
            else if (id == "e") v = Math.E
            else if (id in funcs) {
                if (!eat("(")) throw RuntimeException("Expected ( after $id")
                val a = expr()
                if (!eat(")")) throw RuntimeException("Missing )")
                v = func(id, a)
            } else throw RuntimeException("Unknown name: $id")
        } else throw RuntimeException("Bad character '$c'")
        while (true) {
            if (eat("!")) v = factorial(v)
            else if (eat("%")) v /= 100.0
            else break
        }
        return v
    }

    private fun number(): Double {
        val st = i
        while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
        if (i < s.length && (s[i] == 'e' || s[i] == 'E')) {
            var j = i + 1
            if (j < s.length && (s[j] == '+' || s[j] == '-')) j++
            if (j < s.length && s[j].isDigit()) {
                i = j
                while (i < s.length && s[i].isDigit()) i++
            }
        }
        return s.substring(st, i).toDoubleOrNull() ?: throw RuntimeException("Bad number")
    }

    private fun func(id: String, a: Double): Double = when (id) {
        "sin" -> if (degrees) Math.sin(Math.toRadians(a)) else Math.sin(a)
        "cos" -> if (degrees) Math.cos(Math.toRadians(a)) else Math.cos(a)
        "tan" -> if (degrees) Math.tan(Math.toRadians(a)) else Math.tan(a)
        "asin" -> if (degrees) Math.toDegrees(Math.asin(a)) else Math.asin(a)
        "acos" -> if (degrees) Math.toDegrees(Math.acos(a)) else Math.acos(a)
        "atan" -> if (degrees) Math.toDegrees(Math.atan(a)) else Math.atan(a)
        "sqrt" -> if (a < 0) throw ArithmeticException("Negative sqrt") else Math.sqrt(a)
        "ln" -> if (a <= 0) throw ArithmeticException("ln needs > 0") else Math.log(a)
        "log" -> if (a <= 0) throw ArithmeticException("log needs > 0") else Math.log10(a)
        "abs" -> Math.abs(a)
        "exp" -> Math.exp(a)
        "floor" -> Math.floor(a)
        "ceil" -> Math.ceil(a)
        "round" -> Math.round(a).toDouble()
        else -> throw RuntimeException("Unknown function $id")
    }

    private fun factorial(v: Double): Double {
        if (v < 0 || v != Math.floor(v) || v > 170) throw ArithmeticException("Factorial needs 0..170")
        var r = 1.0
        for (k in 2..v.toInt()) r *= k
        return r
    }

    companion object {
        val funcs = setOf("sin", "cos", "tan", "asin", "acos", "atan", "ln", "log", "sqrt", "abs", "exp", "floor", "ceil", "round")
    }
}

// ---------------------------------------------------------------------------
// Converter
// ---------------------------------------------------------------------------
internal data class UnitConv(val label: String, val toBase: (Double) -> Double, val fromBase: (Double) -> Double)
internal data class Category(val name: String, val units: List<UnitConv>)

private fun lin(label: String, f: Double) = UnitConv(label, { it * f }, { it / f })
private fun inv(label: String, f: Double) = UnitConv(label, { f / it }, { f / it })

internal val categories: List<Category> = listOf(
    Category("Length", listOf(
        lin("Millimeter (mm)", 0.001), lin("Centimeter (cm)", 0.01), lin("Meter (m)", 1.0),
        lin("Kilometer (km)", 1000.0), lin("Inch (in)", 0.0254), lin("Foot (ft)", 0.3048),
        lin("Yard (yd)", 0.9144), lin("Mile (mi)", 1609.344), lin("Nautical mile", 1852.0),
        lin("Astronomical unit (AU)", 1.495978707e11), lin("Light year (ly)", 9.4607304725808e15),
        lin("Parsec (pc)", 3.0856775814913673e16))),
    Category("Weight / Mass", listOf(
        lin("Milligram (mg)", 1e-6), lin("Gram (g)", 0.001), lin("Kilogram (kg)", 1.0),
        lin("Tonne (t)", 1000.0), lin("Ounce (oz)", 0.028349523125), lin("Pound (lb)", 0.45359237),
        lin("Stone (st)", 6.35029318), lin("US ton", 907.18474), lin("Imperial ton", 1016.0469088),
        lin("Carat (ct)", 0.0002))),
    Category("Temperature", listOf(
        UnitConv("Celsius (°C)", { it }, { it }),
        UnitConv("Fahrenheit (°F)", { (it - 32) * 5.0 / 9 }, { it * 9.0 / 5 + 32 }),
        UnitConv("Kelvin (K)", { it - 273.15 }, { it + 273.15 }),
        UnitConv("Rankine (°R)", { (it - 491.67) * 5.0 / 9 }, { it * 9.0 / 5 + 459.67 }))),
    Category("Area", listOf(
        lin("Square millimeter (mm²)", 1e-6), lin("Square centimeter (cm²)", 1e-4),
        lin("Square meter (m²)", 1.0), lin("Square kilometer (km²)", 1e6),
        lin("Hectare (ha)", 10000.0), lin("Acre (ac)", 4046.8564224),
        lin("Square foot (ft²)", 0.09290304), lin("Square inch (in²)", 0.00064516),
        lin("Square yard (yd²)", 0.83612736), lin("Square mile (mi²)", 2589988.110336))),
    Category("Volume", listOf(
        lin("Milliliter (mL)", 0.001), lin("Centiliter (cL)", 0.01), lin("Liter (L)", 1.0),
        lin("Cubic meter (m³)", 1000.0), lin("Cubic inch (in³)", 0.016387064),
        lin("Cubic foot (ft³)", 28.316846592), lin("US gallon (gal)", 3.785411784),
        lin("Imperial gallon (gal)", 4.54609), lin("US quart (qt)", 0.946352946),
        lin("US pint (pt)", 0.473176473), lin("US cup", 0.2365882365),
        lin("US fluid ounce (fl oz)", 0.0295735295625), lin("US tablespoon (tbsp)", 0.01478676478125),
        lin("US teaspoon (tsp)", 0.00492892159375))),
    Category("Speed", listOf(
        lin("Meter/second (m/s)", 1.0), lin("Kilometer/hour (km/h)", 0.2777777777777778),
        lin("Mile/hour (mph)", 0.44704), lin("Foot/second (ft/s)", 0.3048),
        lin("Knot (kn)", 0.5144444444444445), lin("Mach (sea level)", 340.29),
        lin("Speed of light (c)", 299792458.0))),
    Category("Time", listOf(
        lin("Nanosecond (ns)", 1e-9), lin("Microsecond (µs)", 1e-6), lin("Millisecond (ms)", 0.001),
        lin("Second (s)", 1.0), lin("Minute (min)", 60.0), lin("Hour (h)", 3600.0),
        lin("Day (d)", 86400.0), lin("Week", 604800.0), lin("Month (avg)", 2629746.0),
        lin("Year (avg)", 31556952.0), lin("Decade", 3.1556952e8), lin("Century", 3.1556952e9))),
    Category("Data / Storage", listOf(
        lin("Bit (b)", 0.125), lin("Byte (B)", 1.0), lin("Kilobyte (KB)", 1000.0),
        lin("Kibibyte (KiB)", 1024.0), lin("Megabyte (MB)", 1e6), lin("Mebibyte (MiB)", 1048576.0),
        lin("Gigabyte (GB)", 1e9), lin("Gibibyte (GiB)", 1073741824.0), lin("Terabyte (TB)", 1e12),
        lin("Tebibyte (TiB)", 1099511627776.0), lin("Petabyte (PB)", 1e15))),
    Category("Energy", listOf(
        lin("Joule (J)", 1.0), lin("Kilojoule (kJ)", 1000.0), lin("Calorie (cal)", 4.184),
        lin("Kilocalorie (kcal)", 4184.0), lin("Watt-hour (Wh)", 3600.0),
        lin("Kilowatt-hour (kWh)", 3.6e6), lin("BTU", 1055.05585262),
        lin("Electronvolt (eV)", 1.602176634e-19), lin("Foot-pound (ft·lb)", 1.3558179483314004))),
    Category("Pressure", listOf(
        lin("Pascal (Pa)", 1.0), lin("Kilopascal (kPa)", 1000.0), lin("Megapascal (MPa)", 1e6),
        lin("Bar", 100000.0), lin("Millibar (mbar)", 100.0), lin("Atmosphere (atm)", 101325.0),
        lin("Torr", 133.32236842105263), lin("Pound/in² (psi)", 6894.757293168),
        lin("mmHg", 133.322387415))),
    Category("Angle", listOf(
        lin("Degree (°)", 1.0), lin("Radian (rad)", 180.0 / Math.PI), lin("Gradian (gon)", 0.9),
        lin("Arcminute (′)", 1.0 / 60), lin("Arcsecond (″)", 1.0 / 3600), lin("Turn (rev)", 360.0))),
    Category("Frequency", listOf(
        lin("Hertz (Hz)", 1.0), lin("Kilohertz (kHz)", 1000.0), lin("Megahertz (MHz)", 1e6),
        lin("Gigahertz (GHz)", 1e9), lin("Terahertz (THz)", 1e12), lin("RPM", 1.0 / 60))),
    Category("Fuel Economy", listOf(
        UnitConv("Kilometers/liter (km/L)", { it }, { it }),
        UnitConv("Miles/gallon US (mpg)", { it * 0.425143707 }, { it / 0.425143707 }),
        UnitConv("Miles/gallon UK (mpg)", { it * 0.35400619 }, { it / 0.35400619 }),
        inv("Liters/100km (L/100km)", 100.0)))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConverterScreen() {
    var categoryIndex by rememberSaveable { mutableIntStateOf(0) }
    var valueText by rememberSaveable { mutableStateOf("1") }
    var fromIndex by rememberSaveable { mutableIntStateOf(0) }
    var toIndex by rememberSaveable { mutableIntStateOf(1) }
    val context = LocalContext.current

    val category = categories[categoryIndex]
    val result = remember(valueText, categoryIndex, fromIndex, toIndex) {
        val v = valueText.toDoubleOrNull()
        if (v == null) "Invalid input"
        else try {
            category.units[toIndex].fromBase(category.units[fromIndex].toBase(v)).fmt()
        } catch (_: Exception) { "Undefined" }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Unit converter") }) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                Modifier.widthIn(max = 420.dp).fillMaxWidth().padding(16.dp)
                    .background(Panel, RoundedCornerShape(12.dp)).padding(20.dp)
            ) {
                Picker("Category", category.name, categories.map { it.name }) { idx ->
                    categoryIndex = idx; fromIndex = 0; toIndex = 1.coerceAtMost(categories[idx].units.lastIndex)
                }
                Spacer(Modifier.height(12.dp))
                TextField(
                    value = valueText,
                    onValueChange = { valueText = it },
                    label = { Text("From value") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Picker("From", category.units[fromIndex].label, category.units.map { it.label }) { fromIndex = it }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { val f = fromIndex; fromIndex = toIndex; toIndex = f },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("⇅  Swap units", color = Accent) }
                Spacer(Modifier.height(8.dp))
                Text(result, color = Accent, fontSize = 30.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End)
                Spacer(Modifier.height(8.dp))
                Picker("To", category.units[toIndex].label, category.units.map { it.label }) { toIndex = it }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { context.copy(result) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Copy result", color = Accent)
                }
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
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEachIndexed { idx, option ->
                DropdownMenuItem(text = { Text(option) }, onClick = {
                    onSelect(idx); expanded = false
                })
            }
        }
    }
}

// ---------------------------------------------------------------------------
// History
// ---------------------------------------------------------------------------
internal class HistoryStore(private val context: Context) {
    val items = mutableStateListOf<String>()

    init {
        val saved = context.getSharedPreferences("multicalci", Context.MODE_PRIVATE)
            .getString("history", "").orEmpty()
        saved.lines().filter { it.isNotBlank() }.forEach { items.add(it) }
    }

    fun add(line: String) {
        items.add(0, line)
        while (items.size > 100) items.removeAt(items.lastIndex)
        persist()
    }

    fun clear() {
        items.clear()
        persist()
    }

    private fun persist() {
        context.getSharedPreferences("multicalci", Context.MODE_PRIVATE)
            .edit().putString("history", items.joinToString("\n")).apply()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryScreen(history: HistoryStore) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("History") }, actions = {
                TextButton(onClick = { history.clear() }) { Text("Clear", color = Accent) }
            })
        }
    ) { padding ->
        if (history.items.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No calculations yet", color = Muted)
            }
        } else {
            LazyColumn(Modifier.padding(padding).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(history.items) { line ->
                    Card(colors = CardDefaults.cardColors(containerColor = Panel),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        Text(line, modifier = Modifier.padding(16.dp), fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

private fun Context.copy(text: String) {
    val manager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    manager.setPrimaryClip(ClipData.newPlainText("Multi-Calci", text))
}

// ---------------------------------------------------------------------------
// Form-factor previews (Step 1 of the adaptive workflow)
// ---------------------------------------------------------------------------
@Preview(name = "Phone", device = Devices.PHONE, showBackground = true)
@Preview(name = "Foldable", device = Devices.FOLDABLE, showBackground = true)
@Preview(name = "Tablet", device = Devices.TABLET, showBackground = true)
@Preview(name = "Desktop", device = Devices.DESKTOP, showBackground = true)
annotation class FormFactorPreviews

@FormFactorPreviews
@Composable
private fun CalculatorPreview() {
    MultiCalciTheme { CalculatorScreen(HistoryStore(LocalContext.current)) }
}
