package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.domain.AngleUnit
import com.example.domain.EvalResult
import com.example.domain.ExpressionEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel(
  private val evaluator: ExpressionEvaluator = ExpressionEvaluator(),
) : ViewModel() {

  private val _uiState = MutableStateFlow(CalculatorUiState())
  val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

  private var nextHistoryId = 1L

  fun onDigit(digit: String) {
    _uiState.update { state ->
      val baseExpr = if (state.justEvaluated) "" else state.expression
      val updated = appendDigitOrDecimal(baseExpr, digit)
      recompute(state.copy(expression = updated, justEvaluated = false, errorType = null))
    }
  }

  fun onOperator(op: String) {
    _uiState.update { state ->
      val expr = state.expression
      val updated =
        when {
          expr.isEmpty() -> {
            if (op == "−") "−" else expr
          }

          expr == "−" -> {
            if (op == "−") expr else ""
          }

          expr.endsWith("(") -> {
            if (op == "−") "$expr−" else expr
          }

          expr.last().isBinaryOperator() -> {
            val lastChar = expr.last()
            val prevIsOperatorOrOpen =
              expr.length >= 2 && (expr[expr.length - 2].isBinaryOperator() || expr[expr.length - 2] == '(')
            if (op == "−" && (lastChar == '×' || lastChar == '÷' || lastChar == '^')) {
              "$expr−"
            } else if (prevIsOperatorOrOpen && lastChar == '−') {
              // Currently have e.g. "5×−", replace both with new operator unless op is −
              if (op == "−") expr else expr.dropLast(2) + op
            } else {
              expr.dropLast(1) + op
            }
          }

          else -> "$expr$op"
        }

      recompute(state.copy(expression = updated, justEvaluated = false, errorType = null))
    }
  }

  fun onSmartParenthesis() {
    _uiState.update { state ->
      val expr = state.expression
      val openCount = expr.count { it == '(' } - expr.count { it == ')' }
      val updated =
        if (state.justEvaluated) {
          "("
        } else if (openCount > 0 && expr.isNotEmpty() && canCloseParenAfter(expr.last(), expr)) {
          "$expr)"
        } else {
          "$expr("
        }
      recompute(state.copy(expression = updated, justEvaluated = false, errorType = null))
    }
  }

  fun onFunction(functionPrefix: String) {
    _uiState.update { state ->
      val base = if (state.justEvaluated) "" else state.expression
      recompute(
        state.copy(
          expression = "$base$functionPrefix",
          justEvaluated = false,
          errorType = null,
        )
      )
    }
  }

  fun onConstant(symbol: String) {
    _uiState.update { state ->
      if (symbol == "ANS" && state.lastAnswer == null) return@update state
      val base = if (state.justEvaluated) "" else state.expression
      recompute(
        state.copy(
          expression = "$base$symbol",
          justEvaluated = false,
          errorType = null,
        )
      )
    }
  }

  fun onPercent() {
    _uiState.update { state ->
      val expr = state.expression
      if (expr.isEmpty() || !canFollowValue(expr)) return@update state
      recompute(
        state.copy(
          expression = "$expr%",
          justEvaluated = false,
          errorType = null,
        )
      )
    }
  }

  fun onFactorial() {
    _uiState.update { state ->
      val expr = state.expression
      if (expr.isEmpty() || !canFollowValue(expr) || expr.endsWith("!")) return@update state
      recompute(
        state.copy(
          expression = "$expr!",
          justEvaluated = false,
          errorType = null,
        )
      )
    }
  }

  fun onSquare() {
    _uiState.update { state ->
      val expr = state.expression
      if (expr.isEmpty() || !canFollowValue(expr)) return@update state
      recompute(
        state.copy(
          expression = "$expr^2",
          justEvaluated = false,
          errorType = null,
        )
      )
    }
  }

  fun onReciprocal() {
    _uiState.update { state ->
      val expr = state.expression
      val updated =
        if (expr.isEmpty() || state.justEvaluated) {
          if (expr.isEmpty()) "1÷(" else "1÷($expr)"
        } else if (canFollowValue(expr)) {
          "$expr^(−1)"
        } else {
          "${expr}1÷("
        }
      recompute(
        state.copy(
          expression = updated,
          justEvaluated = false,
          errorType = null,
        )
      )
    }
  }

  fun onToggleSign() {
    _uiState.update { state ->
      val expr = state.expression
      val updated =
        when {
          expr.isEmpty() -> "−"
          expr == "−" -> ""
          expr.startsWith("−(") && expr.endsWith(")") -> expr.drop(2).dropLast(1)
          expr.startsWith("−") && expr.drop(1).all { it.isDigit() || it == '.' } -> expr.drop(1)
          expr.all { it.isDigit() || it == '.' } -> "−$expr"
          else -> {
            // Toggle sign on trailing number token if present, otherwise wrap with −(
            val lastOpIndex = expr.indexOfLast { it.isBinaryOperator() || it == '(' }
            if (lastOpIndex == -1) {
              "−($expr)"
            } else {
              val prefix = expr.substring(0, lastOpIndex + 1)
              val suffix = expr.substring(lastOpIndex + 1)
              when {
                prefix.endsWith("(−") && suffix.isNotEmpty() -> {
                  prefix.dropLast(2) + suffix
                }
                suffix.isEmpty() -> {
                  if (expr.endsWith("−")) expr.dropLast(1) else "$expr(−"
                }
                else -> "$prefix(−$suffix)"
              }
            }
          }
        }
      recompute(state.copy(expression = updated, justEvaluated = false, errorType = null))
    }
  }

  fun onBackspace() {
    _uiState.update { state ->
      val expr = state.expression
      if (expr.isEmpty()) {
        return@update state.copy(errorType = null, lastCommittedExpression = "")
      }
      val tokenToDelete = MULTI_CHAR_TOKENS.firstOrNull { expr.endsWith(it) }
      val updated =
        if (tokenToDelete != null) {
          expr.dropLast(tokenToDelete.length)
        } else {
          expr.dropLast(1)
        }
      recompute(state.copy(expression = updated, justEvaluated = false, errorType = null))
    }
  }

  fun onClear() {
    _uiState.update { state ->
      state.copy(
        expression = "",
        displayExpression = "",
        livePreview = "",
        lastCommittedExpression = "",
        errorType = null,
        justEvaluated = false,
      )
    }
  }

  fun onEquals() {
    _uiState.update { state ->
      if (state.expression.isBlank()) return@update state
      when (
        val result =
          evaluator.evaluate(
            expression = state.expression,
            angleUnit = state.angleUnit,
            lastAnswer = state.lastAnswer,
            allowIncomplete = false,
          )
      ) {
        is EvalResult.Success -> {
          val formattedExpr = ExpressionEvaluator.formatExpressionForDisplay(state.expression)
          val shouldAddHistory =
            !state.justEvaluated &&
              (state.expression != result.rawString) &&
              (state.history.firstOrNull()?.let {
                it.expression != state.expression || it.resultRaw != result.rawString
              } ?: true)

          val updatedHistory =
            if (shouldAddHistory) {
              val item =
                HistoryItem(
                  id = nextHistoryId++,
                  expression = state.expression,
                  displayExpression = formattedExpr,
                  resultRaw = result.rawString,
                  resultDisplay = result.displayString,
                )
              (listOf(item) + state.history).take(50)
            } else {
              state.history
            }

          state.copy(
            expression = result.rawString,
            displayExpression = result.displayString,
            livePreview = "",
            lastCommittedExpression = "$formattedExpr =",
            errorType = null,
            lastAnswer = result.value,
            justEvaluated = true,
            history = updatedHistory,
          )
        }

        is EvalResult.Error -> {
          state.copy(errorType = result.error, livePreview = "")
        }

        EvalResult.Incomplete -> state
      }
    }
  }

  fun onRecallHistory(item: HistoryItem, useResultOnly: Boolean) {
    _uiState.update { state ->
      val target = if (useResultOnly) item.resultRaw else item.expression
      recompute(
        state.copy(
          expression = target,
          justEvaluated = useResultOnly,
          errorType = null,
          lastCommittedExpression = if (useResultOnly) "${item.displayExpression} =" else "",
        )
      )
    }
  }

  fun onClearHistory() {
    _uiState.update { it.copy(history = emptyList()) }
  }

  fun onToggleScientific() {
    _uiState.update { it.copy(isScientificExpanded = !it.isScientificExpanded) }
  }

  fun onToggleInverse() {
    _uiState.update { it.copy(isInverseMode = !it.isInverseMode) }
  }

  fun onToggleAngleUnit() {
    _uiState.update { state ->
      val nextUnit = if (state.angleUnit == AngleUnit.DEG) AngleUnit.RAD else AngleUnit.DEG
      recompute(state.copy(angleUnit = nextUnit))
    }
  }

  private fun recompute(state: CalculatorUiState): CalculatorUiState {
    val expr = state.expression
    val formattedExpr = ExpressionEvaluator.formatExpressionForDisplay(expr)
    if (expr.isEmpty()) {
      return state.copy(
        displayExpression = "",
        livePreview = "",
        errorType = null,
      )
    }

    val preview =
      when (
        val result =
          evaluator.evaluate(
            expression = expr,
            angleUnit = state.angleUnit,
            lastAnswer = state.lastAnswer,
            allowIncomplete = true,
          )
      ) {
        is EvalResult.Success -> {
          // Don't repeat identical single number as preview
          if (result.rawString == expr || result.displayString == formattedExpr) {
            ""
          } else {
            result.displayString
          }
        }
        EvalResult.Incomplete -> ""
        is EvalResult.Error -> ""
      }

    return state.copy(
      displayExpression = formattedExpr,
      livePreview = preview,
    )
  }

  private fun appendDigitOrDecimal(expr: String, digit: String): String {
    if (digit == ".") {
      val currentNumber = trailingNumberToken(expr)
      if (currentNumber.contains('.')) return expr
      return when {
        expr.isEmpty() -> "0."
        expr.last().isDigit() -> "$expr."
        expr.endsWith(")") || expr.endsWith("%") || expr.endsWith("!") ||
          expr.endsWith("π") || expr.endsWith("e") || expr.endsWith("ANS") -> "${expr}×0."
        else -> "${expr}0."
      }
    }

    val currentNumber = trailingNumberToken(expr)
    return if (currentNumber == "0") {
      expr.dropLast(1) + digit
    } else {
      expr + digit
    }
  }

  private fun trailingNumberToken(expr: String): String {
    var i = expr.length - 1
    while (i >= 0 && (expr[i].isDigit() || expr[i] == '.')) {
      i--
    }
    return expr.substring(i + 1)
  }

  private fun canCloseParenAfter(last: Char, expr: String): Boolean {
    return last.isDigit() ||
      last == ')' ||
      last == '%' ||
      last == '!' ||
      last == 'π' ||
      last == 'e' ||
      expr.endsWith("ANS")
  }

  private fun canFollowValue(expr: String): Boolean {
    if (expr.isEmpty()) return false
    val last = expr.last()
    return last.isDigit() ||
      last == ')' ||
      last == '%' ||
      last == '!' ||
      last == 'π' ||
      last == 'e' ||
      expr.endsWith("ANS")
  }

  private fun Char.isBinaryOperator(): Boolean {
    return this == '+' || this == '−' || this == '-' || this == '×' || this == '÷' || this == '^'
  }

  private companion object {
    val MULTI_CHAR_TOKENS = listOf(
      "sin⁻¹(",
      "cos⁻¹(",
      "tan⁻¹(",
      "sin(",
      "cos(",
      "tan(",
      "log(",
      "abs(",
      "10^(",
      "ln(",
      "e^(",
      "√(",
      "ANS",
    )
  }
}
