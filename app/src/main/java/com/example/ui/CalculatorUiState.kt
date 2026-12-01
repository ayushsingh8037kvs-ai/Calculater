package com.example.ui

import com.example.domain.AngleUnit
import com.example.domain.EvalError

data class HistoryItem(
  val id: Long,
  val expression: String,
  val displayExpression: String,
  val resultRaw: String,
  val resultDisplay: String,
)

data class CalculatorUiState(
  val expression: String = "",
  val displayExpression: String = "",
  val livePreview: String = "",
  val lastCommittedExpression: String = "",
  val errorType: EvalError? = null,
  val isScientificExpanded: Boolean = false,
  val isInverseMode: Boolean = false,
  val angleUnit: AngleUnit = AngleUnit.DEG,
  val lastAnswer: Double? = null,
  val justEvaluated: Boolean = false,
  val history: List<HistoryItem> = emptyList(),
) {
  val hasExpression: Boolean
    get() = expression.isNotEmpty()

  val copyableResult: String?
    get() = when {
      livePreview.isNotEmpty() -> livePreview.replace(",", "")
      justEvaluated && expression.isNotEmpty() -> expression
      else -> null
    }
}
