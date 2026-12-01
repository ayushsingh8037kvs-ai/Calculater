package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AngleUnit
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalculatorPalette
import com.example.ui.theme.SpaceGroteskFontFamily

enum class KeyRole {
  DIGIT,
  FUNCTION,
  OPERATOR,
  EQUALS,
  CLEAR,
  SCIENTIFIC,
}

@Composable
fun CalculatorKeyButton(
  label: String,
  role: KeyRole,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  contentDescriptionText: String = label,
  isSelected: Boolean = false,
  enabled: Boolean = true,
  fontSize: TextUnit = 24.sp,
  cornerRadius: Dp = 22.dp,
) {
  val palette = LocalCalculatorPalette.current
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val scale by animateFloatAsState(
    targetValue = if (isPressed && enabled) 0.93f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessHigh,
    ),
    label = "key_press_scale",
  )

  val (containerColor, contentColor) = when (role) {
    KeyRole.DIGIT -> palette.digitKey to palette.digitKeyText
    KeyRole.FUNCTION -> palette.functionKey to palette.functionKeyText
    KeyRole.OPERATOR -> palette.operatorKey to palette.operatorKeyText
    KeyRole.EQUALS -> palette.equalsKey to palette.equalsKeyText
    KeyRole.CLEAR -> palette.clearKey to palette.clearKeyText
    KeyRole.SCIENTIFIC -> {
      if (isSelected) {
        palette.accentBadge to palette.equalsKeyText
      } else {
        palette.scientificKey to palette.scientificKeyText
      }
    }
  }

  val finalContainer = if (enabled) containerColor else containerColor.copy(alpha = 0.5f)
  val finalContent = if (enabled) contentColor else contentColor.copy(alpha = 0.38f)

  Surface(
    onClick = {
      haptics.performHapticFeedback(
        if (role == KeyRole.EQUALS || role == KeyRole.CLEAR) {
          HapticFeedbackType.LongPress
        } else {
          HapticFeedbackType.TextHandleMove
        }
      )
      onClick()
    },
    enabled = enabled,
    interactionSource = interactionSource,
    shape = RoundedCornerShape(cornerRadius),
    color = finalContainer,
    contentColor = finalContent,
    tonalElevation = if (role == KeyRole.DIGIT) 1.dp else 0.dp,
    shadowElevation = if (role == KeyRole.DIGIT || role == KeyRole.EQUALS) 1.5.dp else 0.dp,
    modifier = modifier
      .minimumInteractiveComponentSize()
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .semantics { contentDescription = contentDescriptionText }
      .testTag(testTag),
  ) {
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.Center,
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = contentDescriptionText,
          modifier = Modifier.size(24.dp),
        )
      } else {
        Text(
          text = label,
          style = MaterialTheme.typography.titleLarge.copy(
            fontFamily = if (role == KeyRole.SCIENTIFIC) {
              JetBrainsMonoFontFamily
            } else {
              SpaceGroteskFontFamily
            },
            fontWeight = if (role == KeyRole.EQUALS || role == KeyRole.OPERATOR) {
              FontWeight.SemiBold
            } else {
              FontWeight.Medium
            },
            fontSize = fontSize,
            fontFeatureSettings = "tnum",
          ),
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun ScientificKeyPanel(
  isInverse: Boolean,
  angleUnit: AngleUnit,
  hasLastAnswer: Boolean,
  onToggleInverse: () -> Unit,
  onToggleAngleUnit: () -> Unit,
  onFunction: (String) -> Unit,
  onConstant: (String) -> Unit,
  onOperator: (String) -> Unit,
  onFactorial: () -> Unit,
  onSquare: () -> Unit,
  onReciprocal: () -> Unit,
  onToggleSign: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Row 1
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      CalculatorKeyButton(
        label = "INV",
        role = KeyRole.SCIENTIFIC,
        testTag = "key_inv",
        isSelected = isInverse,
        onClick = onToggleInverse,
        fontSize = 13.sp,
        cornerRadius = 16.dp,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp),
      )
      CalculatorKeyButton(
        label = if (angleUnit == AngleUnit.DEG) "RAD" else "DEG",
        role = KeyRole.SCIENTIFIC,
        testTag = "key_angle_mode",
        contentDescriptionText = "Switch angle mode",
        onClick = onToggleAngleUnit,
        fontSize = 13.sp,
        cornerRadius = 16.dp,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp),
      )
      CalculatorKeyButton(
        label = "π",
        role = KeyRole.SCIENTIFIC,
        testTag = "key_pi",
        contentDescriptionText = "Pi",
        onClick = { onConstant("π") },
        fontSize = 16.sp,
        cornerRadius = 16.dp,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp),
      )
      CalculatorKeyButton(
        label = "e",
        role = KeyRole.SCIENTIFIC,
        testTag = "key_e",
        contentDescriptionText = "Euler's number e",
        onClick = { onConstant("e") },
        fontSize = 16.sp,
        cornerRadius = 16.dp,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp),
      )
      CalculatorKeyButton(
        label = "^",
        role = KeyRole.SCIENTIFIC,
        testTag = "key_power",
        contentDescriptionText = "Power",
        onClick = { onOperator("^") },
        fontSize = 16.sp,
        cornerRadius = 16.dp,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp),
      )
    }

    // Row 2
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      CalculatorKeyButton(
        label = if (isInverse) "sin⁻¹" else "sin",
        role = KeyRole.SCIENTIFIC,
        testTag = "key_sin",
        onClick = { onFunction(if (isInverse) "sin⁻¹(" else "sin(") },
        fontSize = if (isInverse) 12.sp else 14.sp,
        cornerRadius = 16.dp,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp),
      )
      CalculatorKeyButton(
        label = if (isInverse) "cos⁻¹" else "cos",
        role = KeyRole.SCIENTIFIC,
        testTag = "key_cos",
        onClick = { onFunction(if (isInverse) "cos⁻¹(" else "cos(") },
        fontSize = if (isInverse) 12.sp else 14.sp,
        cornerRadius = 16.dp,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp),
      )
      CalculatorKeyButton(
        label = if (isInverse) "tan⁻¹" else "tan",
        role = KeyRole.SCIENTIFIC,
        testTag = "key_tan",
        onClick = { onFunction(if (isInverse) "tan⁻¹(" else "tan(") },
        fontSize = if (isInverse) 12.sp else 14.sp,
        cornerRadius = 16.dp,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp),
      )
      CalculatorKeyButton(
        label = if (isInverse) "eˣ" else "ln",
        role = KeyRole.SCIENTIFIC,
        testTag = "key_ln",
        onClick = { onFunction(if (isInverse) "e^(" else "ln(") },
        fontSize = 14.sp,
        cornerRadius = 16.dp,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp),
      )
      CalculatorKeyButton(
        label = if (isInverse) "10ˣ" else "log",
        role = KeyRole.SCIENTIFIC,
        testTag = "key_log",
        onClick = { onFunction(if (isInverse) "10^(" else "log(") },
        fontSize = 14.sp,
        cornerRadius = 16.dp,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp),
      )
    }

    // Row 3
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      CalculatorKeyButton(
        label = if (isInverse) "x²" else "√",
        role = KeyRole.SCIENTIFIC,
        testTag = "key_sqrt",
        contentDescriptionText = if (isInverse) "Square" else "Square root",
        onClick = { if (isInverse) onSquare() else onFunction("√(") },
        fontSize = 16.sp,
        cornerRadius = 16.dp,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp),
      )
      CalculatorKeyButton(
        label = "x!",
        role = KeyRole.SCIENTIFIC,
        testTag = "key_factorial",
        contentDescriptionText = "Factorial",
        onClick = onFactorial,
        fontSize = 14.sp,
        cornerRadius = 16.dp,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp),
      )
      CalculatorKeyButton(
        label = "1/x",
        role = KeyRole.SCIENTIFIC,
        testTag = "key_reciprocal",
        contentDescriptionText = "Reciprocal",
        onClick = onReciprocal,
        fontSize = 14.sp,
        cornerRadius = 16.dp,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp),
      )
      CalculatorKeyButton(
        label = "±",
        role = KeyRole.SCIENTIFIC,
        testTag = "key_sign",
        contentDescriptionText = "Toggle positive or negative sign",
        onClick = onToggleSign,
        fontSize = 17.sp,
        cornerRadius = 16.dp,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp),
      )
      CalculatorKeyButton(
        label = "ANS",
        role = KeyRole.SCIENTIFIC,
        testTag = "key_ans",
        contentDescriptionText = "Previous answer",
        enabled = hasLastAnswer,
        onClick = { onConstant("ANS") },
        fontSize = 13.sp,
        cornerRadius = 16.dp,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp),
      )
    }
  }
}

@Composable
fun StandardKeypad(
  hasExpression: Boolean,
  onDigit: (String) -> Unit,
  onOperator: (String) -> Unit,
  onSmartParenthesis: () -> Unit,
  onPercent: () -> Unit,
  onBackspace: () -> Unit,
  onClear: () -> Unit,
  onEquals: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val spacing = 10.dp
  Column(
    modifier = modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(spacing),
  ) {
    // Row 1: AC, ( ), %, ÷
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
      CalculatorKeyButton(
        label = if (hasExpression) "C" else "AC",
        role = KeyRole.CLEAR,
        testTag = "key_clear",
        contentDescriptionText = if (hasExpression) "Clear" else "All clear",
        onClick = onClear,
        fontSize = 22.sp,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "( )",
        role = KeyRole.FUNCTION,
        testTag = "key_paren",
        contentDescriptionText = "Parentheses",
        onClick = onSmartParenthesis,
        fontSize = 22.sp,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "%",
        role = KeyRole.FUNCTION,
        testTag = "key_percent",
        contentDescriptionText = "Percent",
        onClick = onPercent,
        fontSize = 24.sp,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "÷",
        role = KeyRole.OPERATOR,
        testTag = "key_divide",
        contentDescriptionText = "Divide",
        onClick = { onOperator("÷") },
        fontSize = 28.sp,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
    }

    // Row 2: 7, 8, 9, ×
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
      CalculatorKeyButton(
        label = "7",
        role = KeyRole.DIGIT,
        testTag = "key_7",
        onClick = { onDigit("7") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "8",
        role = KeyRole.DIGIT,
        testTag = "key_8",
        onClick = { onDigit("8") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "9",
        role = KeyRole.DIGIT,
        testTag = "key_9",
        onClick = { onDigit("9") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "×",
        role = KeyRole.OPERATOR,
        testTag = "key_multiply",
        contentDescriptionText = "Multiply",
        onClick = { onOperator("×") },
        fontSize = 28.sp,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
    }

    // Row 3: 4, 5, 6, −
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
      CalculatorKeyButton(
        label = "4",
        role = KeyRole.DIGIT,
        testTag = "key_4",
        onClick = { onDigit("4") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "5",
        role = KeyRole.DIGIT,
        testTag = "key_5",
        onClick = { onDigit("5") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "6",
        role = KeyRole.DIGIT,
        testTag = "key_6",
        onClick = { onDigit("6") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "−",
        role = KeyRole.OPERATOR,
        testTag = "key_subtract",
        contentDescriptionText = "Subtract",
        onClick = { onOperator("−") },
        fontSize = 28.sp,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
    }

    // Row 4: 1, 2, 3, +
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
      CalculatorKeyButton(
        label = "1",
        role = KeyRole.DIGIT,
        testTag = "key_1",
        onClick = { onDigit("1") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "2",
        role = KeyRole.DIGIT,
        testTag = "key_2",
        onClick = { onDigit("2") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "3",
        role = KeyRole.DIGIT,
        testTag = "key_3",
        onClick = { onDigit("3") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "+",
        role = KeyRole.OPERATOR,
        testTag = "key_add",
        contentDescriptionText = "Add",
        onClick = { onOperator("+") },
        fontSize = 28.sp,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
    }

    // Row 5: 0, ., ⌫, =
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
      CalculatorKeyButton(
        label = "0",
        role = KeyRole.DIGIT,
        testTag = "key_0",
        onClick = { onDigit("0") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = ".",
        role = KeyRole.DIGIT,
        testTag = "key_decimal",
        contentDescriptionText = "Decimal point",
        onClick = { onDigit(".") },
        fontSize = 28.sp,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "⌫",
        role = KeyRole.DIGIT,
        testTag = "key_backspace",
        icon = Icons.AutoMirrored.Rounded.Backspace,
        contentDescriptionText = stringResource(R.string.cd_backspace),
        onClick = onBackspace,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "=",
        role = KeyRole.EQUALS,
        testTag = "key_equals",
        contentDescriptionText = "Equals",
        onClick = onEquals,
        fontSize = 30.sp,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
    }
  }
}
