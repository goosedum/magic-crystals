package com.crystalgame.magical.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.crystalgame.magical.R
import com.crystalgame.magical.domain.model.*
import com.crystalgame.magical.ui.theme.*
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Maps CrystalType to its base drawable resource.
 */
private fun getCrystalDrawable(type: CrystalType): Int {
    return when (type) {
        CrystalType.PURPLE -> R.drawable.crystal_purple
        CrystalType.BLUE   -> R.drawable.crystal_blue
        CrystalType.GREEN  -> R.drawable.crystal_green
        CrystalType.YELLOW -> R.drawable.crystal_yellow
        CrystalType.RED    -> R.drawable.crystal_red
        CrystalType.WHITE  -> R.drawable.crystal_white
    }
}

/**
 * Maps CrystalType to its special (polygon) drawable resource.
 */
private fun getCrystalSpecialDrawable(type: CrystalType): Int {
    return when (type) {
        CrystalType.PURPLE -> R.drawable.crystal_purple_special
        CrystalType.BLUE   -> R.drawable.crystal_blue_special
        CrystalType.GREEN  -> R.drawable.crystal_green_special
        CrystalType.YELLOW -> R.drawable.crystal_yellow_special
        CrystalType.RED    -> R.drawable.crystal_red_special
        CrystalType.WHITE  -> R.drawable.crystal_white_special
    }
}

@Composable
fun CrystalBoard(
    board: Array<Array<Crystal?>>,
    boardWidth: Int,
    boardHeight: Int,
    selectedPosition: Position?,
    activeBooster: BoosterType?,
    onCrystalTapped: (Int, Int) -> Unit,
    onSwipe: (Int, Int, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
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

    // Glow alpha animation for selected crystal
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    // Shimmer rotation for special crystals
    val shimmerRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerRotation"
    )

    var dragStart by remember { mutableStateOf<Offset?>(null) }
    var dragStartCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    // Hammer mode overlay tint
    val hammerActive = activeBooster == BoosterType.HAMMER

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(boardWidth.toFloat() / boardHeight.toFloat())
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x20FFFFFF), Color(0x10FFFFFF))
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .then(
                if (hammerActive) Modifier.background(Color(0x20FF6B9D), RoundedCornerShape(12.dp))
                else Modifier
            )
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
                    onDrag = { change, _ ->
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
        // Grid lines (subtle)
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val cellW = maxWidth / boardWidth
            val cellH = maxHeight / boardHeight

            // Draw crystals as Image composables
            for (row in 0 until boardHeight) {
                for (col in 0 until boardWidth) {
                    val crystal = board.getOrNull(row)?.getOrNull(col) ?: continue

                    val isSelected = selectedPosition?.row == row && selectedPosition?.col == col
                    val scale = if (isSelected) pulseScale else 1f

                    Box(
                        modifier = Modifier
                            .size(cellW, cellH)
                            .offset(x = cellW * col, y = cellH * row),
                        contentAlignment = Alignment.Center
                    ) {
                        // Obstacle background layer
                        crystal.obstacle?.let { obstacle ->
                            ObstacleOverlay(obstacle)
                        }

                        // Selection glow
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize(0.85f)
                                    .alpha(glowAlpha)
                                    .background(
                                        Color.White.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                            )
                            // Selector frame from Kenney
                            Image(
                                painter = painterResource(R.drawable.selector_a),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize(0.95f)
                                    .alpha(glowAlpha),
                                contentScale = ContentScale.Fit
                            )
                        }

                        if (crystal.isStone) {
                            // Stone block
                            Image(
                                painter = painterResource(R.drawable.crystal_stone),
                                contentDescription = "Stone",
                                modifier = Modifier
                                    .fillMaxSize(0.8f)
                                    .scale(scale),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            // Determine which drawable to use
                            val hasSpecial = crystal.specialType != null
                            val drawableRes = if (hasSpecial) {
                                getCrystalSpecialDrawable(crystal.type)
                            } else {
                                getCrystalDrawable(crystal.type)
                            }

                            // Crystal image
                            Image(
                                painter = painterResource(drawableRes),
                                contentDescription = crystal.type.name,
                                modifier = Modifier
                                    .fillMaxSize(0.75f)
                                    .scale(scale)
                                    .graphicsLayer {
                                        // Slow rotation for special crystals
                                        if (hasSpecial) {
                                            rotationZ = shimmerRotation * 0.1f
                                        }
                                        // Subtle shadow
                                        shadowElevation = if (isSelected) 8f else 2f
                                    },
                                contentScale = ContentScale.Fit
                            )

                            // Special type indicator overlay
                            crystal.specialType?.let { special ->
                                SpecialTypeOverlay(special, crystal.type)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Draws a small overlay icon indicating the special type of a crystal.
 */
@Composable
private fun SpecialTypeOverlay(type: SpecialType, crystalType: CrystalType) {
    when (type) {
        SpecialType.LINE_HORIZONTAL -> {
            // Horizontal arrow indicator
            Box(
                modifier = Modifier
                    .fillMaxSize(0.3f)
                    .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(50))
            )
        }
        SpecialType.LINE_VERTICAL -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.15f)
                    .fillMaxHeight(0.5f)
                    .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(50))
            )
        }
        SpecialType.BOMB -> {
            // Star particle for bomb
            Image(
                painter = painterResource(R.drawable.particle_star),
                contentDescription = "Bomb",
                modifier = Modifier.fillMaxSize(0.4f).alpha(0.85f),
                contentScale = ContentScale.Fit
            )
        }
        SpecialType.RAINBOW -> {
            // Rainbow shimmer — small star
            Image(
                painter = painterResource(R.drawable.particle_star),
                contentDescription = "Rainbow",
                modifier = Modifier.fillMaxSize(0.5f).alpha(0.9f),
                contentScale = ContentScale.Fit
            )
        }
        SpecialType.MEGA_BOMB -> {
            // Double star
            Image(
                painter = painterResource(R.drawable.particle_star),
                contentDescription = "Mega Bomb",
                modifier = Modifier.fillMaxSize(0.55f).alpha(0.95f),
                contentScale = ContentScale.Fit
            )
        }
    }
}

/**
 * Draws obstacle overlay on the cell.
 */
@Composable
private fun ObstacleOverlay(obstacle: ObstacleInfo) {
    val alpha = when (obstacle.type) {
        ObstacleType.ICE -> 0.15f + (obstacle.layers * 0.12f)
        ObstacleType.JELLY -> 0.1f + (obstacle.layers * 0.08f)
        else -> 0.3f
    }

    when (obstacle.type) {
        ObstacleType.ICE -> {
            Box(
                modifier = Modifier
                    .fillMaxSize(0.95f)
                    .alpha(alpha)
                    .background(CrystalBlue, RoundedCornerShape(4.dp))
            )
        }
        ObstacleType.CHAIN -> {
            Box(
                modifier = Modifier
                    .fillMaxSize(0.9f)
                    .alpha(0.4f)
                    .background(Color.Transparent)
            ) {
                // Use selector_b as a chain/lock visual
                Image(
                    painter = painterResource(R.drawable.selector_b),
                    contentDescription = "Chain",
                    modifier = Modifier.fillMaxSize().alpha(0.6f),
                    contentScale = ContentScale.Fit
                )
            }
        }
        ObstacleType.JELLY -> {
            Box(
                modifier = Modifier
                    .fillMaxSize(0.95f)
                    .alpha(alpha)
                    .background(CrystalYellow, RoundedCornerShape(8.dp))
            )
        }
        else -> {}
    }
}
