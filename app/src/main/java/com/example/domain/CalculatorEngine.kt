package com.example.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

data class CalculationHistoryItem(
    val expression: String,
    val result: String,
    val timestamp: Long = System.currentTimeMillis()
)

object CalculatorEngine {

    private val mathContext = MathContext(16, RoundingMode.HALF_UP)

    fun evaluate(rawExpression: String): Result<String> {
        val cleaned = rawExpression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(",", ".")
            .replace(" ", "")

        if (cleaned.isBlank()) {
            return Result.success("0")
        }

        return try {
            val parser = ExpressionParser(cleaned)
            val value = parser.parse()
            Result.success(formatBigDecimal(value))
        } catch (e: ArithmeticException) {
            Result.failure(IllegalArgumentException("División por cero"))
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Expresión inválida"))
        }
    }

    fun formatBigDecimal(value: BigDecimal): String {
        val normalized = if (value.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            value.stripTrailingZeros()
        }

        val plain = normalized.toPlainString()
        return if (plain.length > 14 && normalized.abs() >= BigDecimal("1000000000000")) {
            normalized.round(MathContext(8, RoundingMode.HALF_UP)).toString()
        } else {
            plain
        }
    }

    private class ExpressionParser(private val input: String) {
        private var pos = 0

        fun parse(): BigDecimal {
            val result = parseExpression()
            if (pos < input.length) {
                throw IllegalArgumentException("Unexpected char: ${input[pos]}")
            }
            return result
        }

        private fun parseExpression(): BigDecimal {
            var left = parseTerm()
            while (pos < input.length) {
                when (input[pos]) {
                    '+' -> {
                        pos++
                        left = left.add(parseTerm(), mathContext)
                    }
                    '-' -> {
                        pos++
                        left = left.subtract(parseTerm(), mathContext)
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parseTerm(): BigDecimal {
            var left = parsePostfix()
            while (pos < input.length) {
                when (input[pos]) {
                    '*' -> {
                        pos++
                        left = left.multiply(parsePostfix(), mathContext)
                    }
                    '/' -> {
                        pos++
                        val divisor = parsePostfix()
                        if (divisor.compareTo(BigDecimal.ZERO) == 0) {
                            throw ArithmeticException("Division by zero")
                        }
                        left = left.divide(divisor, 10, RoundingMode.HALF_UP)
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parsePostfix(): BigDecimal {
            var value = parseFactor()
            while (pos < input.length && input[pos] == '%') {
                pos++
                value = value.divide(BigDecimal(100), 10, RoundingMode.HALF_UP)
            }
            return value
        }

        private fun parseFactor(): BigDecimal {
            if (pos < input.length) {
                when (input[pos]) {
                    '+' -> {
                        pos++
                        return parseFactor()
                    }
                    '-' -> {
                        pos++
                        return parseFactor().negate()
                    }
                    '(' -> {
                        pos++
                        val inside = parseExpression()
                        if (pos < input.length && input[pos] == ')') {
                            pos++
                        } else {
                            throw IllegalArgumentException("Missing closing parenthesis")
                        }
                        return inside
                    }
                }
            }
            return parseNumber()
        }

        private fun parseNumber(): BigDecimal {
            val start = pos
            var hasDot = false
            while (pos < input.length) {
                val c = input[pos]
                if (c.isDigit()) {
                    pos++
                } else if (c == '.' && !hasDot) {
                    hasDot = true
                    pos++
                } else {
                    break
                }
            }
            if (start == pos) {
                throw IllegalArgumentException("Expected number at $pos")
            }
            return BigDecimal(input.substring(start, pos))
        }
    }
}
