package com.waver.music.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ExpressiveListScrollbar(
    listState: LazyListState,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 110.dp
) {
    val layoutInfo by remember { derivedStateOf { listState.layoutInfo } }
    val totalItems = layoutInfo.totalItemsCount
    val visibleItems = layoutInfo.visibleItemsInfo.size
    val canScroll = totalItems > visibleItems && visibleItems > 0 &&
            (listState.canScrollForward || listState.canScrollBackward)

    if (!canScroll) return

    val scrollableItems = (totalItems - visibleItems).coerceAtLeast(1)
    val thumbFraction = (visibleItems.toFloat() / totalItems.toFloat()).coerceIn(0.08f, 0.75f)
    val scrollFraction by remember(totalItems, visibleItems) {
        derivedStateOf {
            (listState.firstVisibleItemIndex.toFloat() / scrollableItems.toFloat()).coerceIn(0f, 1f)
        }
    }

    val scope = rememberCoroutineScope()
    ExpressiveScrollbarTrack(
        thumbFraction = thumbFraction,
        scrollFraction = scrollFraction,
        isScrolling = listState.isScrollInProgress,
        bottomPadding = bottomPadding,
        onScrub = { targetFraction ->
            scope.launch {
                val targetIndex = (targetFraction * scrollableItems).roundToInt().coerceIn(0, totalItems - 1)
                listState.scrollToItem(targetIndex)
            }
        },
        modifier = modifier
    )
}

@Composable
fun ExpressiveGridScrollbar(
    gridState: LazyGridState,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 110.dp
) {
    val layoutInfo by remember { derivedStateOf { gridState.layoutInfo } }
    val totalItems = layoutInfo.totalItemsCount
    val visibleItems = layoutInfo.visibleItemsInfo.size
    val canScroll = totalItems > visibleItems && visibleItems > 0 &&
            (gridState.canScrollForward || gridState.canScrollBackward)

    if (!canScroll) return

    val scrollableItems = (totalItems - visibleItems).coerceAtLeast(1)
    val thumbFraction = (visibleItems.toFloat() / totalItems.toFloat()).coerceIn(0.08f, 0.75f)
    val scrollFraction by remember(totalItems, visibleItems) {
        derivedStateOf {
            (gridState.firstVisibleItemIndex.toFloat() / scrollableItems.toFloat()).coerceIn(0f, 1f)
        }
    }

    val scope = rememberCoroutineScope()
    ExpressiveScrollbarTrack(
        thumbFraction = thumbFraction,
        scrollFraction = scrollFraction,
        isScrolling = gridState.isScrollInProgress,
        bottomPadding = bottomPadding,
        onScrub = { targetFraction ->
            scope.launch {
                val targetIndex = (targetFraction * scrollableItems).roundToInt().coerceIn(0, totalItems - 1)
                gridState.scrollToItem(targetIndex)
            }
        },
        modifier = modifier
    )
}

@Composable
private fun ExpressiveScrollbarTrack(
    thumbFraction: Float,
    scrollFraction: Float,
    isScrolling: Boolean,
    bottomPadding: Dp,
    onScrub: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var isDragging by remember { mutableStateOf(false) }
    val active = isScrolling || isDragging

    val thumbWidth by animateDpAsState(
        targetValue = if (isDragging) 8.dp else 5.dp,
        label = "ThumbWidth"
    )
    val thumbAlpha by animateFloatAsState(
        targetValue = if (active) 0.95f else 0.45f,
        animationSpec = tween(durationMillis = 250),
        label = "ThumbAlpha"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "ThumbColor"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxHeight()
            .width(22.dp)
            .padding(top = 6.dp, bottom = bottomPadding, end = 4.dp)
            .pointerInput(onScrub) {
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        val height = size.height.toFloat().coerceAtLeast(1f)
                        onScrub((offset.y / height).coerceIn(0f, 1f))
                    },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false },
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        val height = size.height.toFloat().coerceAtLeast(1f)
                        onScrub((change.position.y / height).coerceIn(0f, 1f))
                    }
                )
            },
        contentAlignment = Alignment.TopEnd
    ) {
        val density = LocalDensity.current
        val trackHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val minThumbPx = with(density) { 36.dp.toPx() }
        val thumbHeightPx = (trackHeightPx * thumbFraction).coerceIn(minThumbPx, trackHeightPx)
        val thumbHeightDp = with(density) { thumbHeightPx.toDp() }
        val maxOffsetPx = (trackHeightPx - thumbHeightPx).coerceAtLeast(0f)
        val offsetYPx = (maxOffsetPx * scrollFraction).roundToInt()

        // Subtle track line
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(3.dp)
                .align(Alignment.TopEnd)
                .padding(end = 1.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
        )

        // Proportional adaptive thumb
        Box(
            modifier = Modifier
                .offset { IntOffset(x = 0, y = offsetYPx) }
                .width(thumbWidth)
                .height(thumbHeightDp)
                .alpha(thumbAlpha)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}