package com.example.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.E
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class AngleUnit {
  DEG,
  RAD,
}

enum class EvalError {
  DIVIDE_BY_ZERO,
  DOMAIN_ERROR,
  SYNTAX_ERROR,
}

sealed interface EvalResult {
  data class Success(
    val value: Double,
    val rawString: String,
    val displayString: String,
  ) : EvalResult

  data object Incomplete : EvalResult

  data class Error(val error: EvalError) : EvalResult
}

private class EvalException(val error: EvalError) : RuntimeException()

class ExpressionEvaluator {

  private sealed interface Token {
    data class Number(val value: Double) : Token
    data class Constant(val symbol: String) : Token
    data class Function(val name: String) : Token
    data class Operator(val symbol: Char) : Token
    data object LeftParen : Token
    data object RightParen : Token
    data object Percent : Token
    data object Factorial : Token
  }

  fun evaluate(
    expression: String,
    angleUnit: AngleUnit = AngleUnit.DEG,
    lastAnswer: Double? = null,
    allowIncomplete: Boolean = false,
  ): EvalResult {
    val trimmed = expression.trim()
    if (trimmed.isEmpty()) {
      return EvalResult.Incomplete
    }

    return try {
      val tokens = tokenize(trimmed)
      if (tokens.isEmpty()) {
        return EvalResult.Incomplete
      }
      if (allowIncomplete && isTrailingIncomplete(tokens)) {
        return EvalResult.Incomplete
      }
      val normalizedTokens = insertImplicitMultiplication(autoCloseParens(tokens))
      val parser = Parser(normalizedTokens, angleUnit, lastAnswer)
      val value = parser.parse()
      if (value.isNaN() || value.isInfinite()) {
        EvalResult.Error(EvalError.DOMAIN_ERROR)
      } else {
        val raw = formatRaw(value)
        val display = formatNumberWithCommas(raw)
        EvalResult.Success(value = value, rawString = raw, displayString = display)
      }
    } catch (e: EvalException) {
      if (allowIncomplete && e.error == EvalError.SYNTAX_ERROR) {
        EvalResult.Incomplete
      } else {
        EvalResult.Error(e.error)
      }
    }
  }

  private fun isTrailingIncomplete(tokens: List<Token>): Boolean {
    return when (val last = tokens.last()) {
      is Token.Operator -> true
      is Token.Function -> true
      is Token.LeftParen -> true
      else -> false
    }
  }

  private fun autoCloseParens(tokens: List<Token>): List<Token> {
    var balance = 0
    for (token in tokens) {
      when (token) {
        Token.LeftParen -> balance++
        Token.RightParen -> if (balance > 0) balance-- else throw EvalException(EvalError.SYNTAX_ERROR)
        else -> Unit
      }
    }
    if (balance == 0) return tokens
    // Only auto-close if the last token can validly end a parenthesized group.
    val last = tokens.last()
    val canClose =
      last is Token.Number ||
        last is Token.Constant ||
        last is Token.RightParen ||
        last is Token.Percent ||
        last is Token.Factorial
    if (!canClose) return tokens
    return tokens + List(balance) { Token.RightParen }
  }

  private fun tokenize(input: String): List<Token> {
    val clean = input.replace(",", "").replace(" ", "")
    val tokens = mutableListOf<Token>()
    var i = 0

    while (i < clean.length) {
      val ch = clean[i]
      when {
        ch.isDigit() || ch == '.' -> {
          val start = i
          var hasDot = ch == '.'
          i++
          while (i < clean.length) {
            val c = clean[i]
            if (c.isDigit()) {
              i++
            } else if (c == '.' && !hasDot) {
              hasDot = true
              i++
            } else if (c == 'E') {
              // Scientific notation exponent e.g. 1.2E+5 or 1.2E-5 or 1.2E5
              i++
              if (i < clean.length && (clean[i] == '+' || clean[i] == '-' || clean[i] == '−')) {
                i++
              }
              val expStart = i
              while (i < clean.length && clean[i].isDigit()) {
                i++
              }
              if (i == expStart) {
                throw EvalException(EvalError.SYNTAX_ERROR)
              }
              break
            } else {
              break
            }
          }
          val numStr = clean.substring(start, i).replace('−', '-')
          if (numStr == ".") throw EvalException(EvalError.SYNTAX_ERROR)
          val value = numStr.toDoubleOrNull() ?: throw EvalException(EvalError.SYNTAX_ERROR)
          tokens.add(Token.Number(value))
        }

        ch == 'π' -> {
          tokens.add(Token.Constant("π"))
          i++
        }

        ch == 'e' -> {
          tokens.add(Token.Constant("e"))
          i++
        }

        ch == '√' -> {
          tokens.add(Token.Function("sqrt"))
          i++
        }

        ch == '(' -> {
          tokens.add(Token.LeftParen)
          i++
        }

        ch == ')' -> {
          tokens.add(Token.RightParen)
          i++
        }

        ch == '%' -> {
          tokens.add(Token.Percent)
          i++
        }

        ch == '!' -> {
          tokens.add(Token.Factorial)
          i++
        }

        ch == '+' -> {
          tokens.add(Token.Operator('+'))
          i++
        }

        ch == '-' || ch == '−' -> {
          tokens.add(Token.Operator('-'))
          i++
        }

        ch == '×' || ch == '*' -> {
          tokens.add(Token.Operator('*'))
          i++
        }

        ch == '÷' || ch == '/' -> {
          tokens.add(Token.Operator('/'))
          i++
        }

        ch == '^' -> {
          tokens.add(Token.Operator('^'))
          i++
        }

        clean.startsWith("ANS", i) -> {
          tokens.add(Token.Constant("ANS"))
          i += 3
        }

        clean.startsWith("sin⁻¹", i) -> {
          tokens.add(Token.Function("asin"))
          i += 5
        }

        clean.startsWith("cos⁻¹", i) -> {
          tokens.add(Token.Function("acos"))
          i += 5
        }

        clean.startsWith("tan⁻¹", i) -> {
          tokens.add(Token.Function("atan"))
          i += 5
        }

        ch.isLetter() -> {
          val start = i
          while (i < clean.length && clean[i].isLetter()) {
            i++
          }
          val word = clean.substring(start, i)
          when (word) {
            "sin", "cos", "tan", "asin", "acos", "atan", "ln", "log", "sqrt", "abs" -> {
              tokens.add(Token.Function(word))
            }
            "pi" -> tokens.add(Token.Constant("π"))
            else -> throw EvalException(EvalError.SYNTAX_ERROR)
          }
        }

        else -> throw EvalException(EvalError.SYNTAX_ERROR)
      }
    }

    return tokens
  }

  private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
    if (tokens.size < 2) return tokens
    val result = ArrayList<Token>(tokens.size + 4)
    for (idx in tokens.indices) {
      val current = tokens[idx]
      if (idx > 0) {
        val prev = tokens[idx - 1]
        val prevEndsValue =
          prev is Token.Number ||
            prev is Token.Constant ||
            prev is Token.RightParen ||
            prev is Token.Percent ||
            prev is Token.Factorial
        val currentStartsValue =
          current is Token.Number ||
            current is Token.Constant ||
            current is Token.LeftParen ||
            current is Token.Function
        if (prevEndsValue && currentStartsValue) {
          result.add(Token.Operator('*'))
        }
      }
      result.add(current)
    }
    return result
  }

  private class Parser(
    private val tokens: List<Token>,
    private val angleUnit: AngleUnit,
    private val lastAnswer: Double?,
  ) {
    private var pos = 0

    fun parse(): Double {
      val value = parseAddSub()
      if (pos < tokens.size) {
        throw EvalException(EvalError.SYNTAX_ERROR)
      }
      return value
    }

    private fun peek(): Token? = tokens.getOrNull(pos)

    private fun consume(): Token {
      val token = tokens.getOrNull(pos) ?: throw EvalException(EvalError.SYNTAX_ERROR)
      pos++
      return token
    }

    private fun parseAddSub(): Double {
      var left = parseMulDiv()
      while (true) {
        val op = peek() as? Token.Operator ?: break
        if (op.symbol != '+' && op.symbol != '-') break
        consume()
        val right = parseMulDiv()
        left = if (op.symbol == '+') left + right else left - right
      }
      return left
    }

    private fun parseMulDiv(): Double {
      var left = parseUnary()
      while (true) {
        val op = peek() as? Token.Operator ?: break
        if (op.symbol != '*' && op.symbol != '/') break
        consume()
        val right = parseUnary()
        if (op.symbol == '/') {
          if (right == 0.0) throw EvalException(EvalError.DIVIDE_BY_ZERO)
          left /= right
        } else {
          left *= right
        }
      }
      return left
    }

    private fun parseUnary(): Double {
      val op = peek() as? Token.Operator
      if (op != null && (op.symbol == '+' || op.symbol == '-')) {
        consume()
        val value = parseUnary()
        return if (op.symbol == '-') -value else value
      }
      return parsePower()
    }

    private fun parsePower(): Double {
      val base = parsePostfix()
      val op = peek() as? Token.Operator
      if (op != null && op.symbol == '^') {
        consume()
        // Right-associative; exponent can include unary sign like 2^-3
        val exponent = parseUnary()
        if (base == 0.0 && exponent < 0.0) {
          throw EvalException(EvalError.DIVIDE_BY_ZERO)
        }
        if (base < 0.0 && exponent != floor(exponent)) {
          throw EvalException(EvalError.DOMAIN_ERROR)
        }
        val res = base.pow(exponent)
        if (res.isNaN() || res.isInfinite()) {
          throw EvalException(EvalError.DOMAIN_ERROR)
        }
        return res
      }
      return base
    }

    private fun parsePostfix(): Double {
      var value = parsePrimary()
      while (true) {
        when (peek()) {
          Token.Percent -> {
            consume()
            value /= 100.0
          }
          Token.Factorial -> {
            consume()
            value = factorial(value)
          }
          else -> return value
        }
      }
    }

    private fun parsePrimary(): Double {
      return when (val token = peek()) {
        is Token.Number -> {
          consume()
          token.value
        }

        is Token.Constant -> {
          consume()
          when (token.symbol) {
            "π" -> PI
            "e" -> E
            "ANS" -> lastAnswer ?: throw EvalException(EvalError.SYNTAX_ERROR)
            else -> throw EvalException(EvalError.SYNTAX_ERROR)
          }
        }

        is Token.Function -> {
          consume()
          val arg =
            if (peek() == Token.LeftParen) {
              consume()
              val inner = parseAddSub()
              if (peek() != Token.RightParen) {
                throw EvalException(EvalError.SYNTAX_ERROR)
              }
              consume()
              inner
            } else if (token.name == "sqrt") {
              // Allow shorthand like √9 without explicit parentheses
              parsePower()
            } else {
              throw EvalException(EvalError.SYNTAX_ERROR)
            }
          applyFunction(token.name, arg)
        }

        Token.LeftParen -> {
          consume()
          val inner = parseAddSub()
          if (peek() != Token.RightParen) {
            throw EvalException(EvalError.SYNTAX_ERROR)
          }
          consume()
          inner
        }

        else -> throw EvalException(EvalError.SYNTAX_ERROR)
      }
    }

    private fun applyFunction(name: String, arg: Double): Double {
      return when (name) {
        "sin" -> {
          val rad = toRadiansIfNeeded(arg)
          snapTrigZero(sin(rad))
        }
        "cos" -> {
          val rad = toRadiansIfNeeded(arg)
          snapTrigZero(cos(rad))
        }
        "tan" -> {
          val rad = toRadiansIfNeeded(arg)
          val c = cos(rad)
          if (abs(c) < 1e-12) throw EvalException(EvalError.DOMAIN_ERROR)
          snapTrigZero(tan(rad))
        }
        "asin" -> {
          val clamped = clampUnitInterval(arg) ?: throw EvalException(EvalError.DOMAIN_ERROR)
          fromRadiansIfNeeded(asin(clamped))
        }
        "acos" -> {
          val clamped = clampUnitInterval(arg) ?: throw EvalException(EvalError.DOMAIN_ERROR)
          fromRadiansIfNeeded(acos(clamped))
        }
        "atan" -> fromRadiansIfNeeded(atan(arg))
        "ln" -> {
          if (arg <= 0.0) throw EvalException(EvalError.DOMAIN_ERROR)
          ln(arg)
        }
        "log" -> {
          if (arg <= 0.0) throw EvalException(EvalError.DOMAIN_ERROR)
          log10(arg)
        }
        "sqrt" -> {
          if (arg < 0.0) throw EvalException(EvalError.DOMAIN_ERROR)
          sqrt(arg)
        }
        "abs" -> abs(arg)
        else -> throw EvalException(EvalError.SYNTAX_ERROR)
      }
    }

    private fun toRadiansIfNeeded(value: Double): Double {
      return if (angleUnit == AngleUnit.DEG) value * PI / 180.0 else value
    }

    private fun fromRadiansIfNeeded(rad: Double): Double {
      return if (angleUnit == AngleUnit.DEG) rad * 180.0 / PI else rad
    }

    private fun snapTrigZero(value: Double): Double {
      return if (abs(value) < 1e-13) 0.0 else value
    }

    private fun clampUnitInterval(value: Double): Double? {
      if (value in -1.0..1.0) return value
      if (abs(value - 1.0) < 1e-12) return 1.0
      if (abs(value + 1.0) < 1e-12) return -1.0
      return null
    }

    private fun factorial(value: Double): Double {
      if (value < 0.0 || value > 170.0) throw EvalException(EvalError.DOMAIN_ERROR)
      val rounded = kotlin.math.round(value)
      if (abs(value - rounded) > 1e-12) throw EvalException(EvalError.DOMAIN_ERROR)
      val n = rounded.toInt()
      var result = 1.0
      for (k in 2..n) {
        result *= k
      }
      if (result.isInfinite()) throw EvalException(EvalError.DOMAIN_ERROR)
      return result
    }
  }

  companion object {
    private val DISPLAY_MC = MathContext(12, RoundingMode.HALF_UP)

    fun formatRaw(value: Double): String {
      if (value == 0.0) return "0"
      val absVal = abs(value)
      val bd = BigDecimal(value.toString(), DISPLAY_MC).stripTrailingZeros()
      val normalized = if (bd.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else bd
      return if (absVal >= 1e12 || (absVal > 0.0 && absVal < 1e-7)) {
        normalized.toString()
      } else {
        normalized.toPlainString()
      }
    }

    fun formatNumberWithCommas(rawNumber: String): String {
      if (rawNumber.contains('E') || rawNumber.contains('e')) return rawNumber
      val isNegative = rawNumber.startsWith("-")
      val unsigned = if (isNegative) rawNumber.substring(1) else rawNumber
      val parts = unsigned.split('.', limit = 2)
      val intPart = parts[0]
      val groupedInt = buildString {
        var count = 0
        for (idx in intPart.length - 1 downTo 0) {
          if (count > 0 && count % 3 == 0) append(',')
          append(intPart[idx])
          count++
        }
      }.reversed()
      val prefix = if (isNegative) "-" else ""
      return if (parts.size == 2) "$prefix$groupedInt.${parts[1]}" else "$prefix$groupedInt"
    }

    fun formatExpressionForDisplay(expression: String): String {
      if (expression.isEmpty()) return ""
      val out = StringBuilder(expression.length + 8)
      var i = 0
      while (i < expression.length) {
        val ch = expression[i]
        if (ch.isDigit()) {
          val start = i
          while (i < expression.length && expression[i].isDigit()) {
            i++
          }
          val prevIsDot = start > 0 && expression[start - 1] == '.'
          val prevIsExp =
            start > 0 &&
              (expression[start - 1] == 'E' ||
                ((expression[start - 1] == '+' || expression[start - 1] == '-') &&
                  start > 1 && expression[start - 2] == 'E'))
          val token = expression.substring(start, i)
          if (!prevIsDot && !prevIsExp && token.length > 3) {
            out.append(formatNumberWithCommas(token))
          } else {
            out.append(token)
          }
        } else {
          out.append(ch)
          i++
        }
      }
      return out.toString()
    }
  }
}
