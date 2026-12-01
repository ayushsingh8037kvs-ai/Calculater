package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AngleUnit
import com.example.domain.EvalError
import com.example.ui.CalculatorUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalculatorPalette
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun DisplayDeck(
  uiState: CalculatorUiState,
  showScientificToggle: Boolean,
  showHistoryButton: Boolean,
  onToggleAngleUnit: () -> Unit,
  onToggleScientific: () -> Unit,
  onOpenHistory: () -> Unit,
  onCopyResult: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalCalculatorPalette.current
  val scrollState = rememberScrollState()

  LaunchedEffect(uiState.displayExpression) {
    scrollState.animateScrollTo(scrollState.maxValue)
  }

  val targetFontSize = when {
    uiState.displayExpression.length <= 9 -> 54f
    uiState.displayExpression.length <= 13 -> 44f
    uiState.displayExpression.length <= 18 -> 36f
    else -> 28f
  }
  val animatedFontSize by animateFloatAsState(
    targetValue = targetFontSize,
    animationSpec = spring(),
    label = "display_font_size",
  )

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(28.dp),
    color = palette.displaySurface,
    border = BorderStroke(1.dp, palette.displayBorder),
    tonalElevation = 1.dp,
  ) {
    Box(
      modifier = Modifier
        .background(
          Brush.verticalGradient(
            colors = listOf(
              palette.displaySurface,
              palette.displaySurface.copy(alpha = 0.88f),
            )
          )
        )
        .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        // Top instrument bar
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          // Angle unit pill (DEG / RAD)
          Surface(
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .clickable(onClick = onToggleAngleUnit)
              .minimumInteractiveComponentSize()
              .testTag("angle_unit_toggle"),
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
          ) {
            Text(
              text = if (uiState.angleUnit == AngleUnit.DEG) {
                stringResource(R.string.angle_deg)
              } else {
                stringResource(R.string.angle_rad)
              },
              style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
              ),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            AnimatedVisibility(
              visible = uiState.copyableResult != null,
              enter = fadeIn(),
              exit = fadeOut(),
            ) {
              IconButton(
                onClick = { uiState.copyableResult?.let(onCopyResult) },
                modifier = Modifier.testTag("copy_result_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ContentCopy,
                  contentDescription = stringResource(R.string.cd_copy_result),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(20.dp),
                )
              }
            }

            if (showScientificToggle) {
              Surface(
                modifier = Modifier
                  .clip(CircleShape)
                  .testTag("scientific_toggle_button"),
                shape = CircleShape,
                color = if (uiState.isScientificExpanded) {
                  palette.accentBadge.copy(alpha = 0.18f)
                } else {
                  MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                },
              ) {
                IconButton(onClick = onToggleScientific) {
                  Icon(
                    imageVector = Icons.Rounded.Functions,
                    contentDescription = stringResource(R.string.cd_scientific_mode),
                    tint = if (uiState.isScientificExpanded) {
                      palette.accentBadge
                    } else {
                      MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(22.dp),
                  )
                }
              }
            }

            if (showHistoryButton) {
              Box(contentAlignment = Alignment.TopEnd) {
                IconButton(
                  onClick = onOpenHistory,
                  modifier = Modifier.testTag("history_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = stringResource(R.string.cd_history),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                  )
                }
                if (uiState.history.isNotEmpty()) {
                  Box(
                    modifier = Modifier
                      .padding(top = 10.dp, end = 10.dp)
                      .size(7.dp)
                      .clip(CircleShape)
                      .background(palette.accentBadge)
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Previous committed equation breadcrumb
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(22.dp),
          contentAlignment = Alignment.CenterEnd,
        ) {
          AnimatedContent(
            targetState = uiState.lastCommittedExpression,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "breadcrumb_transition",
          ) { committed ->
            if (committed.isNotEmpty()) {
              Text(
                text = committed,
                style = MaterialTheme.typography.bodyMedium.copy(
                  fontFamily = JetBrainsMonoFontFamily,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.testTag("last_committed_expression"),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Primary expression line
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
          contentAlignment = Alignment.CenterEnd,
        ) {
          val exprText = uiState.displayExpression.ifEmpty { "0" }
          val exprColor = if (uiState.displayExpression.isEmpty()) {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
          } else {
            MaterialTheme.colorScheme.onBackground
          }
          Text(
            text = exprText,
            style = MaterialTheme.typography.displayLarge.copy(
              fontFamily = SpaceGroteskFontFamily,
              fontSize = animatedFontSize.sp,
              lineHeight = (animatedFontSize * 1.12f).sp,
              fontWeight = FontWeight.Medium,
              fontFeatureSettings = "tnum",
            ),
            color = exprColor,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.End,
            modifier = Modifier
              .padding(vertical = 4.dp)
              .testTag("calculator_display"),
          )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Live preview or error row
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(32.dp),
          contentAlignment = Alignment.CenterEnd,
        ) {
          when {
            uiState.errorType != null -> {
              val errorText = when (uiState.errorType) {
                EvalError.DIVIDE_BY_ZERO -> stringResource(R.string.error_divide_by_zero)
                EvalError.DOMAIN_ERROR -> stringResource(R.string.error_domain)
                EvalError.SYNTAX_ERROR -> stringResource(R.string.error_invalid_expression)
              }
              Text(
                text = errorText,
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 15.sp,
                ),
                color = MaterialTheme.colorScheme.error,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("calculator_error"),
              )
            }

            uiState.livePreview.isNotEmpty() -> {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
              ) {
                Text(
                  text = "=",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 18.sp,
                  ),
                  color = palette.accentBadge.copy(alpha = 0.85f),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = uiState.livePreview,
                  style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 24.sp,
                    fontFeatureSettings = "tnum",
                  ),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.testTag("live_preview"),
                )
              }
            }
          }
        }
      }
    }
  }
}
