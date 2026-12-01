package com.example

import com.example.domain.AngleUnit
import com.example.domain.EvalError
import com.example.ui.CalculatorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorViewModelTest {

  @Test
  fun `digit decimal and operator input updates live preview`() {
    val vm = CalculatorViewModel()
    vm.onDigit("1")
    vm.onDigit("2")
    vm.onDigit("5")
    vm.onDigit("0")
    assertEquals("1,250", vm.uiState.value.displayExpression)

    vm.onOperator("÷")
    vm.onDigit("5")
    assertEquals("250", vm.uiState.value.livePreview)

    vm.onEquals()
    assertEquals("250", vm.uiState.value.displayExpression)
    assertEquals("1,250÷5 =", vm.uiState.value.lastCommittedExpression)
    assertEquals(1, vm.uiState.value.history.size)
  }

  @Test
  fun `chaining operations after equals works cleanly`() {
    val vm = CalculatorViewModel()
    vm.onDigit("8")
    vm.onOperator("×")
    vm.onDigit("5")
    vm.onEquals()
    assertEquals("40", vm.uiState.value.expression)

    // Operator continues from evaluated result
    vm.onOperator("+")
    vm.onDigit("2")
    vm.onEquals()
    assertEquals("42", vm.uiState.value.expression)

    // Digit right after equals starts a new expression
    vm.onDigit("9")
    assertEquals("9", vm.uiState.value.expression)
  }

  @Test
  fun `token aware backspace deletes full function names`() {
    val vm = CalculatorViewModel()
    vm.onFunction("sin(")
    vm.onDigit("3")
    vm.onDigit("0")
    assertEquals("sin(30", vm.uiState.value.expression)

    vm.onBackspace()
    vm.onBackspace()
    assertEquals("sin(", vm.uiState.value.expression)

    vm.onBackspace()
    assertEquals("", vm.uiState.value.expression)
  }

  @Test
  fun `history recall and ans constant work`() {
    val vm = CalculatorViewModel()
    vm.onDigit("6")
    vm.onOperator("×")
    vm.onDigit("7")
    vm.onEquals()
    val item = vm.uiState.value.history.first()

    vm.onClear()
    vm.onConstant("ANS")
    vm.onOperator("+")
    vm.onDigit("8")
    vm.onEquals()
    assertEquals("50", vm.uiState.value.expression)

    vm.onRecallHistory(item, useResultOnly = false)
    assertEquals("6×7", vm.uiState.value.expression)

    vm.onClearHistory()
    assertTrue(vm.uiState.value.history.isEmpty())
  }

  @Test
  fun `angle unit toggle updates trig evaluation and divide by zero shows error`() {
    val vm = CalculatorViewModel()
    vm.onFunction("sin(")
    vm.onDigit("9")
    vm.onDigit("0")
    vm.onSmartParenthesis()
    assertEquals("1", vm.uiState.value.livePreview)

    vm.onToggleAngleUnit()
    assertEquals(AngleUnit.RAD, vm.uiState.value.angleUnit)
    assertTrue(vm.uiState.value.livePreview.startsWith("0.89399"))

    vm.onClear()
    vm.onDigit("5")
    vm.onOperator("÷")
    vm.onDigit("0")
    vm.onEquals()
    assertEquals(EvalError.DIVIDE_BY_ZERO, vm.uiState.value.errorType)

    vm.onBackspace()
    assertNull(vm.uiState.value.errorType)
  }
}
