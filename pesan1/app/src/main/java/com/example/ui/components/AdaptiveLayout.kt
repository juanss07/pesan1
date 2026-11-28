package com.example.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class LayoutWidthClass {
    COMPACT,   // Phone portrait (< 600dp)
    MEDIUM,    // Foldable / small tablet / split laptop (600dp .. 839dp)
    EXPANDED,  // Tablet landscape / laptop / desktop (>= 840dp)
}

data class AdaptiveMetrics(
    val widthClass: LayoutWidthClass,
    val availableWidth: Dp,
    val availableHeight: Dp,
    val isShortViewport: Boolean,
    val isWideSplitLayout: Boolean,
)

@Composable
fun AdaptiveScreenContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxWithConstraintsScope.(AdaptiveMetrics) -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val widthClass = when {
            maxWidth >= 840.dp -> LayoutWidthClass.EXPANDED
            maxWidth >= 600.dp -> LayoutWidthClass.MEDIUM
            else -> LayoutWidthClass.COMPACT
        }
        val metrics = AdaptiveMetrics(
            widthClass = widthClass,
            availableWidth = maxWidth,
            availableHeight = maxHeight,
            isShortViewport = maxHeight < 560.dp,
            isWideSplitLayout = maxWidth >= 740.dp,
        )
        content(metrics)
    }
}
