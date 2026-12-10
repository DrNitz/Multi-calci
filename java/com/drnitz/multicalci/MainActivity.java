package com.drnitz.multicalci;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Multi-Calci - a scientific calculator and a full unit converter in one app.
 * Plain Android framework, no external dependencies.
 */
public class MainActivity extends Activity {

    // ---------- palette ----------
    private static final int C_BG = 0xFF101018;
    private static final int C_PANEL = 0xFF1C1C29;
    private static final int C_BTN = 0xFF2A2A3C;
    private static final int C_BTN_SCI = 0xFF232333;
    private static final int C_ACCENT = 0xFFFF9F43;
    private static final int C_TEXT = 0xFFFFFFFF;
    private static final int C_MUTED = 0xFF9E9EB5;

    // ---------- calculator state ----------
    private TextView exprView, resultView, angleBtn, copyResultBtn;
    private String expression = "";
    private double lastAnswer = 0;
    private boolean degrees = true;
    private boolean justEvaluated = false;

    // ---------- converter state ----------
    private List<Category> categories;
    private Spinner catSpinner, fromSpinner, toSpinner;
    private EditText valueInput;
    private TextView convertResult;
    private ArrayAdapter<String> fromAdapter, toAdapter;

    // ---------- history ----------
    private TextView historyView;
    private final ArrayList<String> history = new ArrayList<>();
    private SharedPreferences prefs;

    private LinearLayout calcPanel, convPanel, historyPanel;
    private Button[] modeButtons = new Button[3];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("multicalci", MODE_PRIVATE);
        degrees = prefs.getBoolean("degrees", true);
        loadHistory();
        categories = buildCategories();

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(C_BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(C_BG);
        int pad = dp(16);
        root.setPadding(pad, dp(14), pad, dp(24));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Header
        TextView title = new TextView(this);
        title.setText("Multi-Calci");
        title.setTextColor(C_TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);
        TextView sub = new TextView(this);
        sub.setText("Scientific calculator + every unit converter");
        sub.setTextColor(C_MUTED);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        root.addView(sub);

        // Mode tabs
        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams tabLp = new LinearLayout.LayoutParams(
                0, dp(48), 1f);
        tabLp.setMargins(0, dp(14), dp(8), dp(10));
        String[] modes = {"Calculator", "Converters", "History"};
        for (int i = 0; i < modes.length; i++) {
            final int idx = i;
            Button b = new Button(this);
            b.setText(modes[i]);
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            b.setAllCaps(false);
            b.setTextColor(C_TEXT);
            b.setBackground(null);
            b.setBackgroundColor(C_BTN);
            b.setPadding(4, 4, 4, 4);
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { showPanel(idx); }
            });
            modeButtons[i] = b;
            tabs.addView(b, tabLp);
        }
        root.addView(tabs);

        calcPanel = buildCalculator();
        convPanel = buildConverter();
        historyPanel = buildHistory();
        root.addView(calcPanel);
        root.addView(convPanel);
        root.addView(historyPanel);

        setContentView(scroll);
        showPanel(0);
        updatePreview();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private void showPanel(int idx) {
        calcPanel.setVisibility(idx == 0 ? View.VISIBLE : View.GONE);
        convPanel.setVisibility(idx == 1 ? View.VISIBLE : View.GONE);
        historyPanel.setVisibility(idx == 2 ? View.VISIBLE : View.GONE);
        for (int i = 0; i < modeButtons.length; i++) {
            modeButtons[i].setBackgroundColor(i == idx ? C_ACCENT : C_BTN);
            modeButtons[i].setTextColor(i == idx ? C_BG : C_TEXT);
        }
        if (idx == 2) refreshHistory();
    }

    // ==================================================================
    // CALCULATOR UI
    // ==================================================================
    private LinearLayout buildCalculator() {
        LinearLayout p = card();

        LinearLayout display = new LinearLayout(this);
        display.setOrientation(LinearLayout.VERTICAL);
        display.setBackgroundColor(C_PANEL);
        display.setPadding(dp(14), dp(12), dp(14), dp(12));

        exprView = new TextView(this);
        exprView.setText("");
        exprView.setTextColor(C_MUTED);
        exprView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        exprView.setGravity(Gravity.END);
        exprView.setSingleLine(true);
        display.addView(exprView);

        LinearLayout resultLine = new LinearLayout(this);
        resultLine.setOrientation(LinearLayout.HORIZONTAL);
        resultLine.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        resultView = new TextView(this);
        resultView.setText("0");
        resultView.setTextColor(C_TEXT);
        resultView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 38);
        resultView.setTypeface(Typeface.DEFAULT_BOLD);
        resultView.setGravity(Gravity.END);
        resultView.setSingleLine(true);
        resultView.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        resultLine.addView(resultView);

        copyResultBtn = smallButton("Copy", new View.OnClickListener() {
            @Override public void onClick(View v) {
                copy(resultView.getText().toString());
            }
        });
        resultLine.addView(copyResultBtn);
        display.addView(resultLine);
        p.addView(display);

        // angle toggle + hint
        LinearLayout opt = new LinearLayout(this);
        opt.setOrientation(LinearLayout.HORIZONTAL);
        opt.setGravity(Gravity.CENTER_VERTICAL);
        opt.setPadding(2, dp(8), 2, dp(4));
        angleBtn = new Button(this);
        angleBtn.setText(degrees ? "DEG" : "RAD");
        angleBtn.setTextColor(C_ACCENT);
        angleBtn.setBackgroundColor(C_BTN_SCI);
        angleBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        angleBtn.setAllCaps(false);
        LinearLayout.LayoutParams ab = new LinearLayout.LayoutParams(dp(84), dp(40));
        angleBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                degrees = !degrees;
                angleBtn.setText(degrees ? "DEG" : "RAD");
                prefs.edit().putBoolean("degrees", degrees).apply();
                updatePreview();
            }
        });
        opt.addView(angleBtn, ab);
        TextView hint = new TextView(this);
        hint.setText("  Trig uses " + (degrees ? "degrees" : "radians") + " • live preview on");
        hint.setTextColor(C_MUTED);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        opt.addView(hint);
        p.addView(opt);

        String[][] rows = {
                {"sin", "cos", "tan", "ln", "log"},
                {"√", "x²", "xʸ", "n!", "π"},
                {"C", "⌫", "(", ")", "%"},
                {"7", "8", "9", "÷", "±"},
                {"4", "5", "6", "×", "1/x"},
                {"1", "2", "3", "−", "Ans"},
                {"0", ".", "e", "+", "="}
        };
        for (String[] row : rows) {
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.HORIZONTAL);
            for (String label : row) {
                boolean sci = isSci(label);
                Button b = makeButton(label, sci ? C_BTN_SCI : C_BTN,
                        sci ? 17 : 21, sci ? C_ACCENT : C_TEXT,
                        new View.OnClickListener() {
                            @Override public void onClick(View v) {
                                onCalcClick(((Button) v).getText().toString());
                            }
                        });
                r.addView(b, new LinearLayout.LayoutParams(0, dp(52), 1f));
            }
            p.addView(r);
        }
        return p;
    }

    private boolean isSci(String s) {
        String[] sci = {"sin", "cos", "tan", "ln", "log", "√", "x²", "xʸ", "n!",
                "π", "C", "⌫", "(", ")", "%", "±", "1/x", "Ans", "e"};
        return Arrays.asList(sci).contains(s);
    }

    private Button makeButton(String label, int bg, float size, int fg,
                              View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(fg);
        b.setBackgroundColor(bg);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setPadding(2, 2, 2, 2);
        b.setOnClickListener(listener);
        return b;
    }

    private void onCalcClick(String key) {
        switch (key) {
            case "C":
                expression = "";
                exprView.setText("");
                resultView.setText("0");
                justEvaluated = false;
                return;
            case "⌫":
                backspace();
                return;
            case "=":
                evaluate();
                return;
            case "±":
                toggleSign();
                return;
            case "1/x":
                invert();
                return;
            case "Ans":
                appendNumber(fmt(lastAnswer));
                return;
            case "DEG":
                return;
            default:
                appendToken(key);
        }
        updatePreview();
    }

    private void appendToken(String t) {
        if (justEvaluated) {
            expression = "";
            justEvaluated = false;
        }
        String ops = "+-×÷^";
        if (t.matches("[0-9.]")) {
            expression += t;
        } else if (ops.contains(t)) {
            String e = expression.trim();
            if (e.isEmpty()) {
                if (t.equals("−") || t.equals("-")) expression += "−";
            } else {
                char last = e.charAt(e.length() - 1);
                if ("+−×÷^".indexOf(last) >= 0) {
                    expression = e.substring(0, e.length() - 1) + t + " ";
                } else if (last == '(') {
                    if (t.equals("−") || t.equals("-")) expression += "−";
                } else {
                    expression += " " + t + " ";
                }
            }
        } else if (t.equals("(")) {
            expression += "(";
        } else if (t.equals(")")) {
            int open = count(expression, '('), close = count(expression, ')');
            if (open > close) expression += ")";
        } else if (t.equals("n!")) {
            expression += "!";
        } else if (t.equals("%")) {
            expression += "%";
        } else if (t.equals("π") || t.equals("e")) {
            expression += t;
        } else if (t.equals("x²")) {
            expression += "^2";
        } else if (t.equals("xʸ")) {
            expression += "^";
        } else if (t.equals("√")) {
            expression += "√(";
        } else {
            // sin, cos, tan, ln, log
            expression += t + "(";
        }
    }

    private void appendNumber(String n) {
        if (justEvaluated) { expression = ""; justEvaluated = false; }
        expression += n;
    }

    private int count(String s, char c) {
        int n = 0;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == c) n++;
        return n;
    }

    private void backspace() {
        String e = expression;
        if (e.isEmpty()) return;
        String[] funcs = {"sin(", "cos(", "tan(", "ln(", "log(", "√("};
        for (String f : funcs) {
            if (e.endsWith(f)) {
                expression = e.substring(0, e.length() - f.length());
                return;
            }
        }
        if (e.endsWith("^2") || e.endsWith("x²")) {
            expression = e.substring(0, e.length() - 2);
            return;
        }
        expression = e.substring(0, e.length() - 1).trim();
    }

    private void toggleSign() {
        String e = expression.trim();
        if (e.isEmpty()) return;
        int start = e.length();
        while (start > 0 && (Character.isDigit(e.charAt(start - 1))
                || e.charAt(start - 1) == '.')) start--;
        if (start == e.length()) return;
        String num = e.substring(start);
        if (num.startsWith("−") || num.startsWith("-")) {
            expression = e.substring(0, start) + num.substring(1);
        } else {
            expression = e.substring(0, start) + "−" + num;
        }
    }

    private void invert() {
        try {
            double v = new Parser(expression, degrees).parse();
            if (v == 0) throw new ArithmeticException("1/0");
            expression = fmt(1.0 / v);
            justEvaluated = false;
        } catch (Exception ex) {
            Toast.makeText(this, "Enter a value first", Toast.LENGTH_SHORT).show();
        }
    }

    private void updatePreview() {
        if (expression.trim().isEmpty()) {
            resultView.setText("0");
            exprView.setText("");
            return;
        }
        exprView.setText(expression);
        try {
            double v = new Parser(expression, degrees).parse();
            resultView.setText(fmt(v));
        } catch (Exception ex) {
            resultView.setText("—");
        }
    }

    private void evaluate() {
        try {
            double v = new Parser(expression, degrees).parse();
            if (Double.isNaN(v) || Double.isInfinite(v))
                throw new ArithmeticException("Undefined result");
            lastAnswer = v;
            String line = expression + " = " + fmt(v);
            exprView.setText(expression);
            resultView.setText(fmt(v));
            justEvaluated = true;
            addHistory(line);
        } catch (Exception ex) {
            resultView.setText("Error");
            String msg = ex.getMessage();
            Toast.makeText(this, msg == null ? "Invalid expression" : msg,
                    Toast.LENGTH_SHORT).show();
        }
    }

    static String fmt(double v) {
        if (Double.isNaN(v)) return "Error";
        if (Double.isInfinite(v)) return v > 0 ? "∞" : "-∞";
        if (v == 0) return "0";
        double a = Math.abs(v);
        if (a >= 1e12 || a < 1e-6) return String.format(Locale.US, "%.6E", v);
        String s = String.format(Locale.US, "%.10f", v);
        if (s.contains(".")) {
            s = s.replaceAll("0+$", "");
            if (s.endsWith(".")) s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    // ==================================================================
    // EXPRESSION PARSER (recursive descent)
    // ==================================================================
    private static final Set<String> FUNCS = new HashSet<>(Arrays.asList(
            "sin", "cos", "tan", "asin", "acos", "atan", "ln", "log",
            "sqrt", "abs", "exp", "floor", "ceil", "round"));

    static class Parser {
        private final String s;
        private final boolean degrees;
        private int i = 0;

        Parser(String expression, boolean degrees) {
            this.s = expression.replace("×", "*").replace("÷", "/")
                    .replace("−", "-").replace("√", "sqrt")
                    .replace("π", "pi");
            this.degrees = degrees;
        }

        double parse() {
            double v = expr();
            skip();
            if (i < s.length()) throw new RuntimeException("Unexpected '" + s.charAt(i) + "'");
            return v;
        }

        private void skip() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
        }

        private boolean eat(String t) {
            skip();
            if (s.startsWith(t, i)) { i += t.length(); return true; }
            return false;
        }

        private double expr() {
            double v = term();
            while (true) {
                if (eat("+")) v += term();
                else if (eat("-")) v -= term();
                else break;
            }
            return v;
        }

        private double term() {
            double v = unary();
            while (true) {
                if (eat("*")) v *= unary();
                else if (eat("/")) {
                    double d = unary();
                    if (d == 0) throw new ArithmeticException("Cannot divide by 0");
                    v /= d;
                } else break;
            }
            return v;
        }

        private double unary() {
            if (eat("-")) return -unary();
            if (eat("+")) return unary();
            return power();
        }

        private double power() {
            double v = atom();
            if (eat("^")) v = Math.pow(v, unary());
            return v;
        }

        private double atom() {
            skip();
            if (i >= s.length()) throw new RuntimeException("Incomplete expression");
            char c = s.charAt(i);
            double v;
            if (c == '(') {
                i++;
                v = expr();
                if (!eat(")")) throw new RuntimeException("Missing )");
            } else if (Character.isDigit(c) || c == '.') {
                v = number();
            } else if (Character.isLetter(c)) {
                int st = i;
                while (i < s.length() && Character.isLetter(s.charAt(i))) i++;
                String id = s.substring(st, i).toLowerCase(Locale.US);
                if (id.equals("pi")) v = Math.PI;
                else if (id.equals("e")) v = Math.E;
                else if (FUNCS.contains(id)) {
                    if (!eat("(")) throw new RuntimeException("Expected ( after " + id);
                    double a = expr();
                    if (!eat(")")) throw new RuntimeException("Missing )");
                    v = func(id, a);
                } else throw new RuntimeException("Unknown name: " + id);
            } else {
                throw new RuntimeException("Bad character '" + c + "'");
            }
            while (true) {
                if (eat("!")) v = factorial(v);
                else if (eat("%")) v /= 100.0;
                else break;
            }
            return v;
        }

        private double number() {
            int st = i;
            while (i < s.length() && (Character.isDigit(s.charAt(i)) || s.charAt(i) == '.')) i++;
            if (i < s.length() && (s.charAt(i) == 'e' || s.charAt(i) == 'E')) {
                int j = i + 1;
                if (j < s.length() && (s.charAt(j) == '+' || s.charAt(j) == '-')) j++;
                if (j < s.length() && Character.isDigit(s.charAt(j))) {
                    i = j;
                    while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
                }
            }
            try {
                return Double.parseDouble(s.substring(st, i));
            } catch (NumberFormatException ex) {
                throw new RuntimeException("Bad number");
            }
        }

        private double func(String id, double a) {
            switch (id) {
                case "sin": return degrees ? Math.sin(Math.toRadians(a)) : Math.sin(a);
                case "cos": return degrees ? Math.cos(Math.toRadians(a)) : Math.cos(a);
                case "tan": return degrees ? Math.tan(Math.toRadians(a)) : Math.tan(a);
                case "asin": return degrees ? Math.toDegrees(Math.asin(a)) : Math.asin(a);
                case "acos": return degrees ? Math.toDegrees(Math.acos(a)) : Math.acos(a);
                case "atan": return degrees ? Math.toDegrees(Math.atan(a)) : Math.atan(a);
                case "sqrt": if (a < 0) throw new ArithmeticException("Negative sqrt"); return Math.sqrt(a);
                case "ln": if (a <= 0) throw new ArithmeticException("ln needs > 0"); return Math.log(a);
                case "log": if (a <= 0) throw new ArithmeticException("log needs > 0"); return Math.log10(a);
                case "abs": return Math.abs(a);
                case "exp": return Math.exp(a);
                case "floor": return Math.floor(a);
                case "ceil": return Math.ceil(a);
                case "round": return Math.round(a);
                default: throw new RuntimeException("Unknown function " + id);
            }
        }

        private double factorial(double v) {
            if (v < 0 || v != Math.floor(v) || v > 170)
                throw new ArithmeticException("Factorial needs 0..170 integer");
            double r = 1;
            for (int k = 2; k <= (int) v; k++) r *= k;
            return r;
        }
    }

    // ==================================================================
    // CONVERTER
    // ==================================================================
    interface ConvFn { double apply(double v); }

    static class Unit {
        final String label;
        final ConvFn toBase, fromBase;
        Unit(String label, ConvFn toBase, ConvFn fromBase) {
            this.label = label; this.toBase = toBase; this.fromBase = fromBase;
        }
    }

    static class Category {
        final String name;
        final Unit[] units;
        Category(String name, Unit[] units) { this.name = name; this.units = units; }
    }

    static Unit lin(String label, final double factor) {
        return new Unit(label, v -> v * factor, v -> v / factor);
    }

    static Unit inv(String label, final double factor) {
        return new Unit(label, v -> factor / v, v -> factor / v);
    }

    private List<Category> buildCategories() {
        List<Category> c = new ArrayList<>();
        c.add(new Category("Length", new Unit[]{
                lin("Millimeter (mm)", 0.001), lin("Centimeter (cm)", 0.01),
                lin("Meter (m)", 1), lin("Kilometer (km)", 1000),
                lin("Inch (in)", 0.0254), lin("Foot (ft)", 0.3048),
                lin("Yard (yd)", 0.9144), lin("Mile (mi)", 1609.344),
                lin("Nautical mile", 1852), lin("Astronomical unit (AU)", 1.495978707e11),
                lin("Light year (ly)", 9.4607304725808e15),
                lin("Parsec (pc)", 3.0856775814913673e16)}));
        c.add(new Category("Weight / Mass", new Unit[]{
                lin("Milligram (mg)", 1e-6), lin("Gram (g)", 0.001),
                lin("Kilogram (kg)", 1), lin("Tonne (t)", 1000),
                lin("Ounce (oz)", 0.028349523125), lin("Pound (lb)", 0.45359237),
                lin("Stone (st)", 6.35029318), lin("US ton", 907.18474),
                lin("Imperial ton", 1016.0469088), lin("Carat (ct)", 0.0002),
                lin("Atomic mass unit (u)", 1.66053906660e-27)}));
        c.add(new Category("Temperature", new Unit[]{
                new Unit("Celsius (°C)", v -> v, v -> v),
                new Unit("Fahrenheit (°F)", v -> (v - 32) * 5.0 / 9, v -> v * 9.0 / 5 + 32),
                new Unit("Kelvin (K)", v -> v - 273.15, v -> v + 273.15),
                new Unit("Rankine (°R)", v -> (v - 491.67) * 5.0 / 9, v -> v * 9.0 / 5 + 459.67)}));
        c.add(new Category("Area", new Unit[]{
                lin("Square millimeter (mm²)", 1e-6), lin("Square centimeter (cm²)", 1e-4),
                lin("Square meter (m²)", 1), lin("Square kilometer (km²)", 1e6),
                lin("Hectare (ha)", 10000), lin("Acre (ac)", 4046.8564224),
                lin("Square foot (ft²)", 0.09290304), lin("Square inch (in²)", 0.00064516),
                lin("Square yard (yd²)", 0.83612736), lin("Square mile (mi²)", 2589988.110336)}));
        c.add(new Category("Volume", new Unit[]{
                lin("Milliliter (mL)", 0.001), lin("Centiliter (cL)", 0.01),
                lin("Liter (L)", 1), lin("Cubic meter (m³)", 1000),
                lin("Cubic centimeter (cm³)", 0.001), lin("Cubic inch (in³)", 0.016387064),
                lin("Cubic foot (ft³)", 28.316846592), lin("US gallon (gal)", 3.785411784),
                lin("Imperial gallon (gal)", 4.54609), lin("US quart (qt)", 0.946352946),
                lin("US pint (pt)", 0.473176473), lin("US cup", 0.2365882365),
                lin("US fluid ounce (fl oz)", 0.0295735295625),
                lin("US tablespoon (tbsp)", 0.01478676478125),
                lin("US teaspoon (tsp)", 0.00492892159375)}));
        c.add(new Category("Speed", new Unit[]{
                lin("Meter/second (m/s)", 1), lin("Kilometer/hour (km/h)", 0.2777777777777778),
                lin("Mile/hour (mph)", 0.44704), lin("Foot/second (ft/s)", 0.3048),
                lin("Knot (kn)", 0.5144444444444445), lin("Mach (sea level)", 340.29),
                lin("Speed of light (c)", 299792458)}));
        c.add(new Category("Time", new Unit[]{
                lin("Nanosecond (ns)", 1e-9), lin("Microsecond (µs)", 1e-6),
                lin("Millisecond (ms)", 0.001), lin("Second (s)", 1),
                lin("Minute (min)", 60), lin("Hour (h)", 3600),
                lin("Day (d)", 86400), lin("Week", 604800),
                lin("Month (avg)", 2629746), lin("Year (avg)", 31556952),
                lin("Decade", 3.1556952e8), lin("Century", 3.1556952e9)}));
        c.add(new Category("Data / Storage", new Unit[]{
                lin("Bit (b)", 0.125), lin("Byte (B)", 1), lin("Kilobyte (KB)", 1000),
                lin("Kibibyte (KiB)", 1024), lin("Megabyte (MB)", 1e6),
                lin("Mebibyte (MiB)", 1048576), lin("Gigabyte (GB)", 1e9),
                lin("Gibibyte (GiB)", 1073741824), lin("Terabyte (TB)", 1e12),
                lin("Tebibyte (TiB)", 1099511627776.0), lin("Petabyte (PB)", 1e15)}));
        c.add(new Category("Energy", new Unit[]{
                lin("Joule (J)", 1), lin("Kilojoule (kJ)", 1000),
                lin("Calorie (cal)", 4.184), lin("Kilocalorie (kcal)", 4184),
                lin("Watt-hour (Wh)", 3600), lin("Kilowatt-hour (kWh)", 3.6e6),
                lin("BTU", 1055.05585262), lin("Electronvolt (eV)", 1.602176634e-19),
                lin("Foot-pound (ft·lb)", 1.3558179483314004)}));
        c.add(new Category("Pressure", new Unit[]{
                lin("Pascal (Pa)", 1), lin("Kilopascal (kPa)", 1000),
                lin("Megapascal (MPa)", 1e6), lin("Bar", 100000),
                lin("Millibar (mbar)", 100), lin("Atmosphere (atm)", 101325),
                lin("Torr", 133.32236842105263), lin("Pound/in² (psi)", 6894.757293168),
                lin("mmHg", 133.322387415)}));
        c.add(new Category("Angle", new Unit[]{
                lin("Degree (°)", 1), lin("Radian (rad)", 180.0 / Math.PI),
                lin("Gradian (gon)", 0.9), lin("Arcminute (′)", 1.0 / 60),
                lin("Arcsecond (″)", 1.0 / 3600), lin("Turn (rev)", 360)}));
        c.add(new Category("Frequency", new Unit[]{
                lin("Hertz (Hz)", 1), lin("Kilohertz (kHz)", 1000),
                lin("Megahertz (MHz)", 1e6), lin("Gigahertz (GHz)", 1e9),
                lin("Terahertz (THz)", 1e12), lin("RPM", 1.0 / 60)}));
        c.add(new Category("Fuel Economy", new Unit[]{
                new Unit("Kilometers/liter (km/L)", v -> v, v -> v),
                new Unit("Miles/gallon US (mpg)", v -> v * 0.425143707, v -> v / 0.425143707),
                new Unit("Miles/gallon UK (mpg)", v -> v * 0.35400619, v -> v / 0.35400619),
                inv("Liters/100km (L/100km)", 100)}));
        return c;
    }

    private LinearLayout buildConverter() {
        LinearLayout p = card();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(C_PANEL);
        box.setPadding(dp(14), dp(14), dp(14), dp(14));

        catSpinner = spinner(categoriesNames());
        box.addView(label("Category"));
        box.addView(catSpinner);

        box.addView(label("From"));
        valueInput = new EditText(this);
        valueInput.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
        valueInput.setText("1");
        valueInput.setTextColor(C_TEXT);
        valueInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        valueInput.setSingleLine(true);
        box.addView(valueInput);

        fromAdapter = adapter(unitsOf(0));
        fromSpinner = spinner(unitsOf(0));
        fromSpinner.setAdapter(fromAdapter);
        box.addView(fromSpinner);

        Button swap = new Button(this);
        swap.setText("⇅  Swap units");
        swap.setTextColor(C_ACCENT);
        swap.setBackgroundColor(C_BTN_SCI);
        swap.setAllCaps(false);
        swap.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                int a = fromSpinner.getSelectedItemPosition();
                int b = toSpinner.getSelectedItemPosition();
                fromSpinner.setSelection(b);
                toSpinner.setSelection(a);
            }
        });
        box.addView(swap, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));

        box.addView(label("To"));
        convertResult = new TextView(this);
        convertResult.setTextColor(C_ACCENT);
        convertResult.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
        convertResult.setTypeface(Typeface.DEFAULT_BOLD);
        convertResult.setGravity(Gravity.END);
        convertResult.setPadding(0, dp(8), 0, dp(8));
        box.addView(convertResult);

        toAdapter = adapter(unitsOf(0));
        toSpinner = spinner(unitsOf(0));
        toSpinner.setAdapter(toAdapter);
        toSpinner.setSelection(Math.min(1, unitsOf(0).length - 1));
        box.addView(toSpinner);

        Button copyBtn = smallButton("Copy result", new View.OnClickListener() {
            @Override public void onClick(View v) { copy(convertResult.getText().toString()); }
        });
        box.addView(copyBtn);

        p.addView(box);

        catSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                String[] units = unitsOf(pos);
                fromAdapter.clear(); fromAdapter.addAll(units); fromAdapter.notifyDataSetChanged();
                toAdapter.clear(); toAdapter.addAll(units); toAdapter.notifyDataSetChanged();
                fromSpinner.setSelection(0);
                toSpinner.setSelection(Math.min(1, units.length - 1));
                doConvert();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
        AdapterView.OnItemSelectedListener convListener = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                doConvert();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        };
        fromSpinner.setOnItemSelectedListener(convListener);
        toSpinner.setOnItemSelectedListener(convListener);
        valueInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { doConvert(); }
            @Override public void afterTextChanged(android.text.Editable s) { }
        });
        doConvert();
        return p;
    }

    private String[] categoriesNames() {
        String[] n = new String[categories.size()];
        for (int i = 0; i < n.length; i++) n[i] = categories.get(i).name;
        return n;
    }

    private String[] unitsOf(int cat) {
        Unit[] u = categories.get(cat).units;
        String[] n = new String[u.length];
        for (int i = 0; i < n.length; i++) n[i] = u[i].label;
        return n;
    }

    private void doConvert() {
        if (valueInput == null || convertResult == null) return;
        String s = valueInput.getText().toString().trim();
        if (s.isEmpty()) { convertResult.setText("—"); return; }
        double v;
        try { v = Double.parseDouble(s); }
        catch (Exception e) { convertResult.setText("Invalid input"); return; }
        int ci = catSpinner.getSelectedItemPosition();
        int fi = fromSpinner.getSelectedItemPosition();
        int ti = toSpinner.getSelectedItemPosition();
        if (ci < 0 || fi < 0 || ti < 0) return;
        Unit from = categories.get(ci).units[fi];
        Unit to = categories.get(ci).units[ti];
        try {
            double out = to.fromBase.apply(from.toBase.apply(v));
            convertResult.setText(fmt(out));
        } catch (Exception e) {
            convertResult.setText("Undefined");
        }
    }

    private Spinner spinner(String[] items) {
        Spinner sp = new Spinner(this);
        sp.setBackgroundColor(C_BTN);
        ArrayAdapter<String> ad = adapter(items);
        sp.setAdapter(ad);
        return sp;
    }

    private ArrayAdapter<String> adapter(String[] items) {
        // Use a mutable ArrayList - the array-backed constructor creates a fixed-size
        // list, which makes clear()/addAll() throw UnsupportedOperationException.
        return new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item,
                new ArrayList<String>(Arrays.asList(items))) {
            @Override public View getView(int pos, View cv, ViewGroup parent) {
                View v = super.getView(pos, cv, parent);
                if (v instanceof TextView) ((TextView) v).setTextColor(C_TEXT);
                return v;
            }
            @Override public View getDropDownView(int pos, View cv, ViewGroup parent) {
                View v = super.getDropDownView(pos, cv, parent);
                if (v instanceof TextView) ((TextView) v).setTextColor(Color.BLACK);
                return v;
            }
        };
    }

    private TextView label(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(C_MUTED);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        t.setPadding(2, dp(10), 0, dp(4));
        return t;
    }

    // ==================================================================
    // HISTORY
    // ==================================================================
    private LinearLayout buildHistory() {
        LinearLayout p = card();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(C_PANEL);
        box.setPadding(dp(12), dp(12), dp(12), dp(12));
        historyView = new TextView(this);
        historyView.setTextColor(C_TEXT);
        historyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        historyView.setText("No calculations yet.");
        box.addView(historyView);
        Button clear = smallButton("Clear history", new View.OnClickListener() {
            @Override public void onClick(View v) {
                history.clear();
                saveHistory();
                refreshHistory();
            }
        });
        box.addView(clear);
        p.addView(box);
        return p;
    }

    private void addHistory(String line) {
        history.add(0, line);
        if (history.size() > 100) history.remove(history.size() - 1);
        saveHistory();
    }

    private void saveHistory() {
        StringBuilder sb = new StringBuilder();
        for (String h : history) sb.append(h).append("\n");
        prefs.edit().putString("history", sb.toString()).apply();
    }

    private void loadHistory() {
        String s = prefs.getString("history", "");
        if (s.isEmpty()) return;
        String[] lines = s.split("\n");
        for (String l : lines) if (!l.trim().isEmpty()) history.add(l);
    }

    private void refreshHistory() {
        if (history.isEmpty()) {
            historyView.setText("No calculations yet.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < history.size(); i++)
                sb.append(i + 1).append(". ").append(history.get(i)).append("\n\n");
            historyView.setText(sb.toString().trim());
        }
    }

    // ==================================================================
    // HELPERS
    // ==================================================================
    private LinearLayout card() {
        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setBackgroundColor(C_PANEL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(4), 0, dp(12));
        p.setLayoutParams(lp);
        p.setPadding(dp(6), dp(6), dp(6), dp(6));
        return p;
    }

    private Button smallButton(String text, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(C_ACCENT);
        b.setBackgroundColor(C_BTN_SCI);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        b.setAllCaps(false);
        b.setOnClickListener(l);
        return b;
    }

    private void copy(String text) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("Multi-Calci", text));
        Toast.makeText(this, "Copied: " + text, Toast.LENGTH_SHORT).show();
    }
}
