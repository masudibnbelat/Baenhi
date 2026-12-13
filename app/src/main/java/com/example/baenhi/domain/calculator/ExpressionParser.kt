package com.example.baenhi.domain.calculator

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Stack
import kotlin.math.*

sealed class CalcResult {
    data class Success(val value: Double, val formatted: String) : CalcResult()
    data class Error(val message: String) : CalcResult()
}

enum class AngleMode {
    DEG,
    RAD,
    GRAD
}

class ExpressionParser {

    companion object {
        fun evaluate(expression: String, angleMode: AngleMode = AngleMode.DEG): CalcResult {
            if (expression.isBlank()) return CalcResult.Error("Empty expression")

            return try {
                val cleaned = prepareExpression(expression)
                val tokens = tokenize(cleaned)
                val rpn = shuntingYard(tokens)
                val result = evaluateRpn(rpn, angleMode)

                if (result.isNaN()) {
                    CalcResult.Error("Invalid operation")
                } else if (result.isInfinite()) {
                    CalcResult.Error("Overflow / Infinite")
                } else {
                    val formatted = formatResult(result)
                    CalcResult.Success(result, formatted)
                }
            } catch (e: ArithmeticException) {
                CalcResult.Error(e.message ?: "Arithmetic error")
            } catch (e: Exception) {
                CalcResult.Error("Invalid expression")
            }
        }

        private fun prepareExpression(raw: String): String {
            return raw
                .replace("×", "*")
                .replace("÷", "/")
                .replace("−", "-")
                .replace("π", "pi")
                .map { if (it in '০'..'৯') '0' + (it - '০') else it }.joinToString("")
                .replace(" ", "")
        }

        private fun formatResult(value: Double): String {
            if (value.isInfinite() || value.isNaN()) return value.toString()
            val bd = try {
                BigDecimal(value).setScale(10, RoundingMode.HALF_UP).stripTrailingZeros()
            } catch (_: Exception) {
                BigDecimal.valueOf(value)
            }
            val plain = bd.toPlainString()
            // If very large or very small scientific notation
            return if (abs(value) >= 1e12 || (abs(value) < 1e-6 && value != 0.0)) {
                "%.6e".format(java.util.Locale.ROOT, value)
            } else {
                plain
            }
        }

        private fun tokenize(expr: String): List<String> {
            val tokens = mutableListOf<String>()
            var i = 0
            val len = expr.length

            while (i < len) {
                val c = expr[i]

                if (c.isWhitespace()) {
                    i++
                    continue
                }

                if (c.isDigit() || c == '.') {
                    val sb = StringBuilder()
                    var dotCount = 0
                    while (i < len && (expr[i].isDigit() || expr[i] == '.')) {
                        if (expr[i] == '.') {
                            dotCount++
                            if (dotCount > 1) throw IllegalArgumentException("Invalid decimal")
                        }
                        sb.append(expr[i])
                        i++
                    }
                    // Parse our own formatted results without consuming Euler's constant in 2e.
                    if (i < len && (expr[i] == 'E' || expr[i] == 'e')) {
                        var next = i + 1
                        if (next < len && (expr[next] == '+' || expr[next] == '-')) next++
                        if (next < len && expr[next].isDigit() && (expr[i] == 'E' || sb.contains('.'))) {
                            while (next < len && expr[next].isDigit()) next++
                            sb.append(expr, i, next)
                            i = next
                        }
                    }
                    tokens.add(sb.toString())
                    continue
                }

                if (c.isLetter()) {
                    val sb = StringBuilder()
                    while (i < len && expr[i].isLetter()) {
                        sb.append(expr[i])
                        i++
                    }
                    val word = sb.toString().lowercase()
                    tokens.add(word)
                    continue
                }

                // Operators & Parentheses
                when (c) {
                    '+', '-', '*', '/', '%', '^', '(', ')', '!' -> {
                        // Check for unary minus: at start or after '(', '+', '-', '*', '/', '^'
                        if (c == '-') {
                            val isUnary = tokens.isEmpty() ||
                                    tokens.last() in listOf("(", "+", "-", "*", "/", "%", "^")
                            if (isUnary) {
                                tokens.add("neg")
                                i++
                                continue
                            }
                        }
                        tokens.add(c.toString())
                        i++
                    }
                    else -> {
                        throw IllegalArgumentException("Unknown character: $c")
                    }
                }
            }

            // Insert implicit multiplication e.g., 2(3) -> 2*(3), (2)(3) -> (2)*(3), 2pi -> 2*pi
            val refined = mutableListOf<String>()
            for (idx in tokens.indices) {
                val curr = tokens[idx]
                refined.add(curr)
                if (idx < tokens.size - 1) {
                    val next = tokens[idx + 1]
                    val currIsNum = curr.toDoubleOrNull() != null || curr in listOf("pi", "e", ")", "!")
                    val nextIsStart = next.toDoubleOrNull() != null || next in listOf("(", "pi", "e") || isFunction(next)
                    if (currIsNum && nextIsStart && curr != "neg") {
                        refined.add("*")
                    }
                }
            }

            return refined
        }

        private fun isFunction(name: String): Boolean {
            return name in listOf(
                "sin", "cos", "tan", "asin", "acos", "atan",
                "sinh", "cosh", "tanh", "ln", "log", "sqrt", "abs"
            )
        }

        private fun precedence(op: String): Int {
            return when (op) {
                "neg" -> 5
                "!" -> 4
                "^" -> 4
                "*", "/", "%" -> 3
                "+", "-" -> 2
                else -> 0
            }
        }

        private fun isRightAssociative(op: String): Boolean = op == "^" || op == "neg"

        private fun shuntingYard(tokens: List<String>): List<String> {
            val output = mutableListOf<String>()
            val stack = Stack<String>()

            for (token in tokens) {
                if (token.toDoubleOrNull() != null || token == "pi" || token == "e") {
                    output.add(token)
                } else if (isFunction(token)) {
                    stack.push(token)
                } else if (token == "(") {
                    stack.push(token)
                } else if (token == ")") {
                    while (stack.isNotEmpty() && stack.peek() != "(") {
                        output.add(stack.pop())
                    }
                    if (stack.isEmpty()) throw IllegalArgumentException("Mismatched parentheses")
                    stack.pop() // Remove '('
                    if (stack.isNotEmpty() && isFunction(stack.peek())) {
                        output.add(stack.pop())
                    }
                } else { // Operator
                    while (stack.isNotEmpty() && stack.peek() != "(" &&
                        (precedence(stack.peek()) > precedence(token) ||
                                (precedence(stack.peek()) == precedence(token) && !isRightAssociative(token)))
                    ) {
                        output.add(stack.pop())
                    }
                    stack.push(token)
                }
            }

            while (stack.isNotEmpty()) {
                val top = stack.pop()
                if (top == "(" || top == ")") throw IllegalArgumentException("Mismatched parentheses")
                output.add(top)
            }

            return output
        }

        private fun evaluateRpn(rpn: List<String>, angleMode: AngleMode): Double {
            val stack = Stack<Double>()

            fun toRad(angle: Double): Double {
                return when (angleMode) {
                    AngleMode.DEG -> Math.toRadians(angle)
                    AngleMode.RAD -> angle
                    AngleMode.GRAD -> angle * Math.PI / 200.0
                }
            }

            fun fromRad(rad: Double): Double {
                return when (angleMode) {
                    AngleMode.DEG -> Math.toDegrees(rad)
                    AngleMode.RAD -> rad
                    AngleMode.GRAD -> rad * 200.0 / Math.PI
                }
            }

            for (token in rpn) {
                when {
                    token.toDoubleOrNull() != null -> stack.push(token.toDouble())
                    token == "pi" -> stack.push(Math.PI)
                    token == "e" -> stack.push(Math.E)
                    token == "neg" -> {
                        if (stack.isEmpty()) throw IllegalArgumentException("Syntax error")
                        stack.push(-stack.pop())
                    }
                    token == "!" -> {
                        if (stack.isEmpty()) throw IllegalArgumentException("Syntax error")
                        val v = stack.pop()
                        if (v < 0 || v != floor(v) || v > 170) {
                            throw ArithmeticException("Invalid factorial operand")
                        }
                        var fact = 1.0
                        for (i in 2..v.toInt()) {
                            fact *= i
                        }
                        stack.push(fact)
                    }
                    isFunction(token) -> {
                        if (stack.isEmpty()) throw IllegalArgumentException("Syntax error")
                        val a = stack.pop()
                        val res = when (token) {
                            "sin" -> sin(toRad(a))
                            "cos" -> cos(toRad(a))
                            "tan" -> {
                                val rad = toRad(a)
                                if (abs(cos(rad)) < 1e-15) throw ArithmeticException("Tangent undefined")
                                tan(rad)
                            }
                            "asin" -> {
                                if (a < -1.0 || a > 1.0) throw ArithmeticException("asin out of domain")
                                fromRad(asin(a))
                            }
                            "acos" -> {
                                if (a < -1.0 || a > 1.0) throw ArithmeticException("acos out of domain")
                                fromRad(acos(a))
                            }
                            "atan" -> fromRad(atan(a))
                            "sinh" -> sinh(a)
                            "cosh" -> cosh(a)
                            "tanh" -> tanh(a)
                            "ln" -> {
                                if (a <= 0) throw ArithmeticException("ln of non-positive")
                                ln(a)
                            }
                            "log" -> {
                                if (a <= 0) throw ArithmeticException("log of non-positive")
                                log10(a)
                            }
                            "sqrt" -> {
                                if (a < 0) throw ArithmeticException("Square root of negative number")
                                sqrt(a)
                            }
                            "abs" -> abs(a)
                            else -> throw IllegalArgumentException("Unknown function: $token")
                        }
                        stack.push(res)
                    }
                    else -> { // Binary operators
                        if (stack.size < 2) throw IllegalArgumentException("Syntax error")
                        val b = stack.pop()
                        val a = stack.pop()
                        val res = when (token) {
                            "+" -> a + b
                            "-" -> a - b
                            "*" -> a * b
                            "/" -> {
                                if (b == 0.0) throw ArithmeticException("Cannot divide by zero")
                                a / b
                            }
                            "%" -> {
                                if (b == 0.0) throw ArithmeticException("Cannot modulo by zero")
                                a % b
                            }
                            "^" -> a.pow(b)
                            else -> throw IllegalArgumentException("Unknown operator: $token")
                        }
                        stack.push(res)
                    }
                }
            }

            if (stack.size != 1) throw IllegalArgumentException("Invalid expression")
            return stack.pop()
        }
    }
}
