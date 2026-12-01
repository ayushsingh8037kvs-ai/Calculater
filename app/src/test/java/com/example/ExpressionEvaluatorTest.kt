package com.example

import com.example.domain.AngleUnit
import com.example.domain.EvalError
import com.example.domain.EvalResult
import com.example.domain.ExpressionEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpressionEvaluatorTest {

  private val evaluator = ExpressionEvaluator()

  @Test
  fun `operator precedence and floating point cleanup`() {
    val res1 = evaluator.evaluate("2+3×4") as EvalResult.Success
    assertEquals("14", res1.rawString)

    val res2 = evaluator.evaluate("0.1+0.2") as EvalResult.Success
    assertEquals("0.3", res2.rawString)
  }

  @Test
  fun `implicit multiplication and parentheses auto closing`() {
    val res1 = evaluator.evaluate("2(3+4)") as EvalResult.Success
    assertEquals("14", res1.rawString)

    val res2 = evaluator.evaluate("(2+3)(4+1") as EvalResult.Success
    assertEquals("25", res2.rawString)
  }

  @Test
  fun `power precedence and unary minus`() {
    val res1 = evaluator.evaluate("−2^2") as EvalResult.Success
    assertEquals("-4", res1.rawString)

    val res2 = evaluator.evaluate("(−2)^2") as EvalResult.Success
    assertEquals("4", res2.rawString)

    val res3 = evaluator.evaluate("2^3^2") as EvalResult.Success
    assertEquals("512", res3.rawString)
  }

  @Test
  fun `trigonometry in deg and rad`() {
    val sin30 = evaluator.evaluate("sin(30)", AngleUnit.DEG) as EvalResult.Success
    assertEquals("0.5", sin30.rawString)

    val cos90 = evaluator.evaluate("cos(90)", AngleUnit.DEG) as EvalResult.Success
    assertEquals("0", cos90.rawString)

    val sinPiHalf = evaluator.evaluate("sin(π÷2)", AngleUnit.RAD) as EvalResult.Success
    assertEquals("1", sinPiHalf.rawString)
  }

  @Test
  fun `factorial percent and domain errors`() {
    val fact = evaluator.evaluate("5!") as EvalResult.Success
    assertEquals("120", fact.rawString)

    val pct = evaluator.evaluate("200×15%") as EvalResult.Success
    assertEquals("30", pct.rawString)

    val divZero = evaluator.evaluate("10÷0")
    assertTrue(divZero is EvalResult.Error && divZero.error == EvalError.DIVIDE_BY_ZERO)

    val sqrtNeg = evaluator.evaluate("√(−4)")
    assertTrue(sqrtNeg is EvalResult.Error && sqrtNeg.error == EvalError.DOMAIN_ERROR)
  }
}
