package com.example.matematik.domain

import kotlin.math.abs
import kotlin.math.round

class ExpressionParser {

    fun evaluateWithSteps(rawExpression: String): ParseResult {
        val normalized = rawExpression
            .replace("×", "*")
            .replace("x", "*")
            .replace("÷", "/")
            .replace(",", ".")
            .replace("\\s+".toRegex(), "")

        if (normalized.isEmpty()) {
            return ParseResult.Error(rawExpression, "İfade boş olamaz.")
        }

        val allowedChars = setOf(
            '0', '1', '2', '3', '4', '5', '6', '7', '8', '9',
            '.', '+', '-', '*', '/', '(', ')'
        )
        val invalidChar = normalized.firstOrNull { it !in allowedChars }
        if (invalidChar != null) {
            return ParseResult.Error(rawExpression, "Desteklenmeyen karakter: '$invalidChar'")
        }

        if (!hasBalancedParentheses(normalized)) {
            return ParseResult.Error(rawExpression, "Parantez açma/kapatma eşleşmesi hatalı.")
        }

        if (!hasValidSyntaxStructure(normalized)) {
            return ParseResult.Error(rawExpression, "Operatör veya sayı dizilimi geçersiz.")
        }

        return try {
            val steps = mutableListOf<SolutionStep>()
            val finalValue = resolveParentheses(normalized, steps)
            if (finalValue.isNaN() || finalValue.isInfinite()) {
                ParseResult.Error(normalized, "Sonuç tanımsız veya sonsuz çıktı.")
            } else {
                ParseResult.Success(
                    expression = normalized,
                    result = finalValue,
                    formattedResult = formatNumber(finalValue),
                    steps = steps
                )
            }
        } catch (e: ArithmeticException) {
            ParseResult.Error(normalized, e.message ?: "Aritmetik işlem hatası.")
        } catch (e: IllegalArgumentException) {
            ParseResult.Error(normalized, e.message ?: "İfade çözümlenemedi.")
        }
    }

    private fun hasBalancedParentheses(expr: String): Boolean {
        var depth = 0
        for (ch in expr) {
            when (ch) {
                '(' -> depth++
                ')' -> {
                    depth--
                    if (depth < 0) return false
                }
            }
        }
        return depth == 0
    }

    private fun hasValidSyntaxStructure(expr: String): Boolean {
        if (expr.contains("()")) return false

        val operators = setOf('+', '-', '*', '/')
        if (expr.last() in operators || expr.last() == '.') return false
        if (expr.first() == '*' || expr.first() == '/') return false

        for (i in 0 until expr.length - 1) {
            val current = expr[i]
            val next = expr[i + 1]
            if (current in setOf('*', '/') && next in setOf('*', '/')) return false
            if (current in setOf('+', '-') && next in setOf('*', '/')) return false
        }
        return true
    }

    private fun resolveParentheses(expression: String, steps: MutableList<SolutionStep>): Double {
        var current = expression

        while (current.contains('(')) {
            val closeIdx = current.indexOf(')')
            val openIdx = current.lastIndexOf('(', startIndex = closeIdx)
            val innerExpr = current.substring(openIdx + 1, closeIdx)

            if (innerExpr.isBlank()) {
                throw IllegalArgumentException("Boş parantez bloğu tespit edildi.")
            }

            val innerValue = evaluateFlatExpression(innerExpr, steps)
            val formattedInner = formatNumber(innerValue)
            val before = current

            val prefix = current.substring(0, openIdx)
            val suffix = current.substring(closeIdx + 1)
            val needsImplicitMultiplyBefore = prefix.isNotEmpty() &&
                    (prefix.last().isDigit() || prefix.last() == ')')
            val needsImplicitMultiplyAfter = suffix.isNotEmpty() &&
                    (suffix.first().isDigit() || suffix.first() == '(')

            val injectedInner = buildString {
                if (needsImplicitMultiplyBefore) append("*")
                append(formattedInner)
                if (needsImplicitMultiplyAfter) append("*")
            }

            current = prefix + injectedInner + suffix

            steps.add(
                SolutionStep(
                    stepNumber = steps.size + 1,
                    title = "Parantez Sadeleştirme",
                    detail = "($innerExpr) = $formattedInner olarak hesaplandı.",
                    snapshot = "$before  ⇒  $current"
                )
            )
        }

        return evaluateFlatExpression(current, steps)
    }

    private fun evaluateFlatExpression(flatExpr: String, steps: MutableList<SolutionStep>): Double {
        val tokens = tokenize(flatExpr).toMutableList()
        if (tokens.isEmpty()) {
            throw IllegalArgumentException("Geçersiz alt ifade: $flatExpr")
        }

        var i = 0
        while (i < tokens.size) {
            val token = tokens[i]
            if (token == "*" || token == "/") {
                if (i == 0 || i + 1 >= tokens.size) {
                    throw IllegalArgumentException("Eksik işlenen: $token")
                }
                val left = tokens[i - 1].toDoubleOrNull()
                    ?: throw IllegalArgumentException("Geçersiz sol sayı: ${tokens[i - 1]}")
                val right = tokens[i + 1].toDoubleOrNull()
                    ?: throw IllegalArgumentException("Geçersiz sağ sayı: ${tokens[i + 1]}")

                if (token == "/" && right == 0.0) {
                    throw ArithmeticException("Sıfıra bölme hatası.")
                }

                val result = if (token == "*") left * right else left / right
                val formattedRes = formatNumber(result)
                val beforeSnap = tokens.joinToString(" ")

                steps.add(
                    SolutionStep(
                        stepNumber = steps.size + 1,
                        title = if (token == "*") "Çarpma İşlemi" else "Bölme İşlemi",
                        detail = "${formatNumber(left)} $token ${formatNumber(right)} = $formattedRes",
                        snapshot = "$beforeSnap  ⇒  $formattedRes"
                    )
                )

                tokens[i - 1] = formattedRes
                tokens.removeAt(i)
                tokens.removeAt(i)
                i = 0
            } else {
                i++
            }
        }

        i = 0
        while (i < tokens.size) {
            val token = tokens[i]
            if (token == "+" || token == "-") {
                if (i == 0 || i + 1 >= tokens.size) {
                    throw IllegalArgumentException("Eksik işlenen: $token")
                }
                val left = tokens[i - 1].toDoubleOrNull()
                    ?: throw IllegalArgumentException("Geçersiz sol sayı: ${tokens[i - 1]}")
                val right = tokens[i + 1].toDoubleOrNull()
                    ?: throw IllegalArgumentException("Geçersiz sağ sayı: ${tokens[i + 1]}")

                val result = if (token == "+") left + right else left - right
                val formattedRes = formatNumber(result)
                val beforeSnap = tokens.joinToString(" ")

                steps.add(
                    SolutionStep(
                        stepNumber = steps.size + 1,
                        title = if (token == "+") "Toplama İşlemi" else "Çıkarma İşlemi",
                        detail = "${formatNumber(left)} $token ${formatNumber(right)} = $formattedRes",
                        snapshot = "$beforeSnap  ⇒  $formattedRes"
                    )
                )

                tokens[i - 1] = formattedRes
                tokens.removeAt(i)
                tokens.removeAt(i)
                i = 0
            } else {
                i++
            }
        }

        if (tokens.size != 1) {
            throw IllegalArgumentException("İfade tamamlanamadı: ${tokens.joinToString(" ")}")
        }

        return tokens.first().toDoubleOrNull()
            ?: throw IllegalArgumentException("Sayısal değer okunamadı: ${tokens.first()}")
    }

    private fun tokenize(expr: String): List<String> {
        val tokens = mutableListOf<String>()
        val buffer = StringBuilder()

        var idx = 0
        while (idx < expr.length) {
            val ch = expr[idx]
            val prevIsOperatorOrStart = idx == 0 || expr[idx - 1] in setOf('+', '-', '*', '/')

            if (ch.isDigit() || ch == '.' || (ch == '-' && prevIsOperatorOrStart)) {
                buffer.append(ch)
            } else if (ch in setOf('+', '-', '*', '/')) {
                if (buffer.isEmpty()) {
                    throw IllegalArgumentException("Beklenmeyen operatör: '$ch'")
                }
                tokens.add(buffer.toString())
                buffer.clear()
                tokens.add(ch.toString())
            } else {
                throw IllegalArgumentException("Geçersiz sembol: '$ch'")
            }
            idx++
        }

        if (buffer.isNotEmpty()) {
            tokens.add(buffer.toString())
        }
        return tokens
    }

    private fun formatNumber(value: Double): String {
        val scaled = round(value * 10000.0) / 10000.0
        val cleanZero = if (abs(scaled) < 1e-9) 0.0 else scaled
        return if (cleanZero % 1.0 == 0.0) {
            cleanZero.toLong().toString()
        } else {
            cleanZero.toString()
        }
    }
}