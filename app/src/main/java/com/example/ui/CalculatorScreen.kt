package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.DisplayDeck
import com.example.ui.components.HistoryBottomSheet
import com.example.ui.components.HistoryPanelContent
import com.example.ui.components.ScientificKeyPanel
import com.example.ui.components.StandardKeypad
import com.example.ui.theme.LocalCalculatorPalette
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
  viewModel: CalculatorViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var showHistorySheet by rememberSaveable { mutableStateOf(false) }
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val copiedMessage = stringResource(R.string.copied_to_clipboard)
  val palette = LocalCalculatorPalette.current

  val copyToClipboard: (String) -> Unit = { value ->
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("Calculator result", value))
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(copiedMessage)
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
      val isWideLayout = maxWidth >= 600.dp
      val isTabletTriplePane = maxWidth >= 920.dp

      if (isWideLayout) {
        Row(
          modifier = Modifier.fillMaxSize(),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // Left Column: Display + Scientific Pad
          Column(
            modifier = Modifier
              .weight(if (isTabletTriplePane) 0.42f else 0.48f)
              .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            DisplayDeck(
              uiState = uiState,
              showScientificToggle = false,
              showHistoryButton = !isTabletTriplePane,
              onToggleAngleUnit = viewModel::onToggleAngleUnit,
              onToggleScientific = viewModel::onToggleScientific,
              onOpenHistory = { showHistorySheet = true },
              onCopyResult = copyToClipboard,
              modifier = Modifier.weight(1f),
            )
            ScientificKeyPanel(
              isInverse = uiState.isInverseMode,
              angleUnit = uiState.angleUnit,
              hasLastAnswer = uiState.lastAnswer != null,
              onToggleInverse = viewModel::onToggleInverse,
              onToggleAngleUnit = viewModel::onToggleAngleUnit,
              onFunction = viewModel::onFunction,
              onConstant = viewModel::onConstant,
              onOperator = viewModel::onOperator,
              onFactorial = viewModel::onFactorial,
              onSquare = viewModel::onSquare,
              onReciprocal = viewModel::onReciprocal,
              onToggleSign = viewModel::onToggleSign,
            )
          }

          // Center/Right Column: Standard Keypad
          StandardKeypad(
            hasExpression = uiState.hasExpression,
            onDigit = viewModel::onDigit,
            onOperator = viewModel::onOperator,
            onSmartParenthesis = viewModel::onSmartParenthesis,
            onPercent = viewModel::onPercent,
            onBackspace = viewModel::onBackspace,
            onClear = viewModel::onClear,
            onEquals = viewModel::onEquals,
            modifier = Modifier
              .weight(if (isTabletTriplePane) 0.36f else 0.52f)
              .fillMaxHeight(),
          )

          // Third Pane on large tablets: Persistent History Tape
          if (isTabletTriplePane) {
            Surface(
              modifier = Modifier
                .weight(0.28f)
                .fillMaxHeight(),
              shape = RoundedCornerShape(28.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, palette.displayBorder),
            ) {
              HistoryPanelContent(
                history = uiState.history,
                onSelectHistory = viewModel::onRecallHistory,
                onClearHistory = viewModel::onClearHistory,
                modifier = Modifier.fillMaxSize(),
              )
            }
          }
        }
      } else {
        // Compact Portrait Phone Layout
        Column(
          modifier = Modifier.fillMaxSize(),
        ) {
          DisplayDeck(
            uiState = uiState,
            showScientificToggle = true,
            showHistoryButton = true,
            onToggleAngleUnit = viewModel::onToggleAngleUnit,
            onToggleScientific = viewModel::onToggleScientific,
            onOpenHistory = { showHistorySheet = true },
            onCopyResult = copyToClipboard,
          )

          Spacer(modifier = Modifier.height(12.dp))

          AnimatedVisibility(
            visible = uiState.isScientificExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
          ) {
            Column {
              ScientificKeyPanel(
                isInverse = uiState.isInverseMode,
                angleUnit = uiState.angleUnit,
                hasLastAnswer = uiState.lastAnswer != null,
                onToggleInverse = viewModel::onToggleInverse,
                onToggleAngleUnit = viewModel::onToggleAngleUnit,
                onFunction = viewModel::onFunction,
                onConstant = viewModel::onConstant,
                onOperator = viewModel::onOperator,
                onFactorial = viewModel::onFactorial,
                onSquare = viewModel::onSquare,
                onReciprocal = viewModel::onReciprocal,
                onToggleSign = viewModel::onToggleSign,
              )
              Spacer(modifier = Modifier.height(10.dp))
            }
          }

          StandardKeypad(
            hasExpression = uiState.hasExpression,
            onDigit = viewModel::onDigit,
            onOperator = viewModel::onOperator,
            onSmartParenthesis = viewModel::onSmartParenthesis,
            onPercent = viewModel::onPercent,
            onBackspace = viewModel::onBackspace,
            onClear = viewModel::onClear,
            onEquals = viewModel::onEquals,
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f),
          )
        }
      }
    }
  }

  if (showHistorySheet) {
    HistoryBottomSheet(
      history = uiState.history,
      onDismiss = { showHistorySheet = false },
      onSelectHistory = viewModel::onRecallHistory,
      onClearHistory = viewModel::onClearHistory,
    )
  }
}
