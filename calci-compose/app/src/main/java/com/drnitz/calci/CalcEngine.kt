package com.drnitz.calci

import java.util.Locale

// ---------------------------------------------------------------------------
// Calculator engine: number formatting and the expression parser
// ---------------------------------------------------------------------------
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
