package com.crystalgame.magical.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.crystalgame.magical.domain.model.*
import com.crystalgame.magical.ui.theme.*
import kotlin.math.abs
import kotlin.math.min

@Composable
fun CrystalBoard(
    board: Array<Array<Crystal?>>,
    boardWidth: Int,
    boardHeight: Int,
    selectedPosition: Position?,
    activeBooster: com.crystalgame.magical.domain.model.BoosterType?,
    onCrystalTapped: (Int, Int) -> Unit,
    onSwipe: (Int, Int, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current

    // Pulsating animation for selected crystal
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    // Shimmer animation for the board
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    var dragStart by remember { mutableStateOf<Offset?>(null) }
    var dragStartCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(boardWidth.toFloat() / boardHeight.toFloat())
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val cellWidth = size.width.toFloat() / boardWidth
                    val cellHeight = size.height.toFloat() / boardHeight
                    val col = (offset.x / cellWidth).toInt().coerceIn(0, boardWidth - 1)
                    val row = (offset.y / cellHeight).toInt().coerceIn(0, boardHeight - 1)
                    onCrystalTapped(row, col)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val cellWidth = size.width.toFloat() / boardWidth
                        val cellHeight = size.height.toFloat() / boardHeight
                        dragStart = offset
                        dragStartCell = Pair(
                            (offset.y / cellHeight).toInt().coerceIn(0, boardHeight - 1),
                            (offset.x / cellWidth).toInt().coerceIn(0, boardWidth - 1)
                        )
                    },
                    onDragEnd = {
                        dragStart = null
                        dragStartCell = null
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val start = dragStartCell ?: return@detectDragGestures
                        val totalDrag = change.position - (dragStart ?: change.position)
                        val cellWidth = size.width.toFloat() / boardWidth
                        val threshold = cellWidth * 0.3f

                        if (abs(totalDrag.x) > threshold || abs(totalDrag.y) > threshold) {
                            val toRow: Int
                            val toCol: Int
                            if (abs(totalDrag.x) > abs(totalDrag.y)) {
                                toRow = start.first
                                toCol = start.second + if (totalDrag.x > 0) 1 else -1
                            } else {
                                toRow = start.first + if (totalDrag.y > 0) 1 else -1
                                toCol = start.second
                            }
                            if (toRow in 0 until boardHeight && toCol in 0 until boardWidth) {
                                onSwipe(start.first, start.second, toRow, toCol)
                            }
                            dragStart = null
                            dragStartCell = null
                        }
                    }
                )
            }
    ) {
        val cellWidth = size.width / boardWidth
        val cellHeight = size.height / boardHeight
        val crystalPadding = 3.dp.toPx()
        val crystalSize = min(cellWidth, cellHeight) - crystalPadding * 2

        // Draw board background grid
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0x20FFFFFF),
                    Color(0x10FFFFFF)
                )
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx()),
            size = size
        )

        // Draw grid lines
        for (row in 0..boardHeight) {
            drawLine(
                color = Color(0x15FFFFFF),
                start = Offset(0f, row * cellHeight),
                end = Offset(size.width, row * cellHeight),
                strokeWidth = 1f
            )
        }
        for (col in 0..boardWidth) {
            drawLine(
                color = Color(0x15FFFFFF),
                start = Offset(col * cellWidth, 0f),
                end = Offset(col * cellWidth, size.height),
                strokeWidth = 1f
            )
        }

        // Draw crystals
        for (row in 0 until boardHeight) {
            for (col in 0 until boardWidth) {
                val crystal = board.getOrNull(row)?.getOrNull(col) ?: continue

                val centerX = col * cellWidth + cellWidth / 2
                val centerY = row * cellHeight + cellHeight / 2

                val isSelected = selectedPosition?.row == row && selectedPosition?.col == col
                val scale = if (isSelected) pulseScale else 1f
                val actualSize = crystalSize * scale

                // Draw selection highlight
                if (isSelected) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.4f),
                                Color.White.copy(alpha = 0f)
                            )
                        ),
                        radius = actualSize * 0.7f,
                        center = Offset(centerX, centerY)
                    )
                }

                // Draw obstacle background
                crystal.obstacle?.let { obstacle ->
                    drawObstacle(obstacle, centerX, centerY, cellWidth, cellHeight)
                }

                // Draw crystal
                if (!crystal.isStone) {
                    drawCrystal(
                        crystal = crystal,
                        centerX = centerX,
                        centerY = centerY,
                        size = actualSize,
                        shimmerOffset = shimmerOffset
                    )
                } else {
                    // Draw stone
                    drawRoundRect(
                        color = Color(0xFF666666),
                        topLeft = Offset(centerX - actualSize / 2, centerY - actualSize / 2),
                        size = Size(actualSize, actualSize),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color(0xFF888888),
                        topLeft = Offset(centerX - actualSize / 2 + 2, centerY - actualSize / 2 + 2),
                        size = Size(actualSize - 4, actualSize / 2 - 2),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx())
                    )
                }

                // Draw special type indicator
                crystal.specialType?.let { special ->
                    drawSpecialIndicator(special, centerX, centerY, actualSize * 0.3f)
                }
            }
        }

        // Draw hammer cursor if active
        if (activeBooster == com.crystalgame.magical.domain.model.BoosterType.HAMMER) {
            // Draw a subtle overlay indicating hammer mode
            drawRect(
                color = Color(0x20FF6B9D),
                size = size
            )
        }
    }
}

private fun DrawScope.drawCrystal(
    crystal: Crystal,
    centerX: Float,
    centerY: Float,
    size: Float,
    shimmerOffset: Float
) {
    val (baseColor, glowColor) = getCrystalColors(crystal.type)
    val radius = size / 2

    // Outer glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                glowColor.copy(alpha = 0.3f),
                glowColor.copy(alpha = 0f)
            ),
            center = Offset(centerX, centerY),
            radius = radius * 1.3f
        ),
        center = Offset(centerX, centerY),
        radius = radius * 1.3f
    )

    // Main crystal body
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                glowColor,
                baseColor,
                baseColor.copy(alpha = 0.8f)
            ),
            center = Offset(centerX - radius * 0.2f, centerY - radius * 0.2f),
            radius = radius
        ),
        center = Offset(centerX, centerY),
        radius = radius
    )

    // Inner highlight (top-left shine)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.6f),
                Color.White.copy(alpha = 0f)
            ),
            center = Offset(centerX - radius * 0.25f, centerY - radius * 0.25f),
            radius = radius * 0.5f
        ),
        center = Offset(centerX - radius * 0.25f, centerY - radius * 0.25f),
        radius = radius * 0.5f
    )

    // Shimmer effect
    val shimmerX = centerX - radius + (size * 2 * shimmerOffset) - size
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                Color.White.copy(alpha = 0.3f),
                Color.Transparent
            ),
            startX = shimmerX - radius * 0.3f,
            endX = shimmerX + radius * 0.3f
        ),
        start = Offset(shimmerX, centerY - radius * 0.5f),
        end = Offset(shimmerX, centerY + radius * 0.5f),
        strokeWidth = radius * 0.15f
    )
}

private fun DrawScope.drawSpecialIndicator(
    type: SpecialType,
    centerX: Float,
    centerY: Float,
    size: Float
) {
    when (type) {
        SpecialType.LINE_HORIZONTAL -> {
            drawLine(
                color = Color.White,
                start = Offset(centerX - size, centerY),
                end = Offset(centerX + size, centerY),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
            // Arrow heads
            drawLine(color = Color.White,
                start = Offset(centerX + size - 4, centerY - 4),
                end = Offset(centerX + size, centerY), strokeWidth = 2f)
            drawLine(color = Color.White,
                start = Offset(centerX + size - 4, centerY + 4),
                end = Offset(centerX + size, centerY), strokeWidth = 2f)
        }
        SpecialType.LINE_VERTICAL -> {
            drawLine(
                color = Color.White,
                start = Offset(centerX, centerY - size),
                end = Offset(centerX, centerY + size),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }
        SpecialType.BOMB -> {
            drawCircle(
                color = Color.White.copy(alpha = 0.8f),
                radius = size * 0.6f,
                center = Offset(centerX, centerY),
                style = Stroke(width = 2f)
            )
            drawCircle(
                color = Color.White,
                radius = size * 0.2f,
                center = Offset(centerX, centerY)
            )
        }
        SpecialType.RAINBOW -> {
            // Rainbow ring
            val colors = listOf(CrystalRed, CrystalYellow, CrystalGreen, CrystalBlue, CrystalPurple)
            drawCircle(
                brush = Brush.sweepGradient(colors),
                radius = size * 0.7f,
                center = Offset(centerX, centerY),
                style = Stroke(width = 3f)
            )
        }
        SpecialType.MEGA_BOMB -> {
            // Double ring
            drawCircle(
                color = Color.White.copy(alpha = 0.9f),
                radius = size * 0.7f,
                center = Offset(centerX, centerY),
                style = Stroke(width = 2f)
            )
            drawCircle(
                color = CrystalYellow.copy(alpha = 0.7f),
                radius = size * 0.5f,
                center = Offset(centerX, centerY),
                style = Stroke(width = 2f)
            )
            drawCircle(color = Color.White, radius = size * 0.15f, center = Offset(centerX, centerY))
        }
    }
}

private fun DrawScope.drawObstacle(
    obstacle: ObstacleInfo,
    centerX: Float,
    centerY: Float,
    cellWidth: Float,
    cellHeight: Float
) {
    val alpha = when (obstacle.type) {
        ObstacleType.ICE -> 0.15f + (obstacle.layers * 0.12f)
        ObstacleType.JELLY -> 0.1f + (obstacle.layers * 0.08f)
        else -> 0.3f
    }

    when (obstacle.type) {
        ObstacleType.ICE -> {
            drawRoundRect(
                color = CrystalBlue.copy(alpha = alpha),
                topLeft = Offset(centerX - cellWidth / 2 + 1, centerY - cellHeight / 2 + 1),
                size = Size(cellWidth - 2, cellHeight - 2),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f)
            )
            // Ice crack lines
            if (obstacle.layers < 3) {
                drawLine(
                    color = Color.White.copy(alpha = 0.3f),
                    start = Offset(centerX - cellWidth * 0.2f, centerY - cellHeight * 0.3f),
                    end = Offset(centerX + cellWidth * 0.1f, centerY + cellHeight * 0.2f),
                    strokeWidth = 1f
                )
            }
        }
        ObstacleType.CHAIN -> {
            // Chain links around the crystal
            drawRoundRect(
                color = GoldColor.copy(alpha = 0.4f),
                topLeft = Offset(centerX - cellWidth / 2 + 2, centerY - cellHeight / 2 + 2),
                size = Size(cellWidth - 4, cellHeight - 4),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f),
                style = Stroke(width = 3f)
            )
        }
        ObstacleType.JELLY -> {
            drawRoundRect(
                color = CrystalYellow.copy(alpha = alpha),
                topLeft = Offset(centerX - cellWidth / 2 + 1, centerY - cellHeight / 2 + 1),
                size = Size(cellWidth - 2, cellHeight - 2),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f)
            )
        }
        else -> {}
    }
}

private fun getCrystalColors(type: CrystalType): Pair<Color, Color> {
    return when (type) {
        CrystalType.PURPLE -> CrystalPurple to CrystalPurpleGlow
        CrystalType.BLUE -> CrystalBlue to CrystalBlueGlow
        CrystalType.GREEN -> CrystalGreen to CrystalGreenGlow
        CrystalType.YELLOW -> CrystalYellow to CrystalYellowGlow
        CrystalType.RED -> CrystalRed to CrystalRedGlow
        CrystalType.WHITE -> CrystalWhite to CrystalWhiteGlow
    }
}
