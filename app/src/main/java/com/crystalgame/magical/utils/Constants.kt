package com.crystalgame.magical.utils

/**
 * Game-wide constants.
 */
object Constants {
    // Board
    const val DEFAULT_BOARD_WIDTH = 8
    const val DEFAULT_BOARD_HEIGHT = 8
    const val CRYSTAL_TYPES = 6

    // Economy
    const val INITIAL_COINS = 1000
    const val INITIAL_GEMS = 0
    const val INITIAL_HEARTS = 5
    const val MAX_HEARTS = 5
    const val HEART_RESTORE_TIME_MS = 15 * 60 * 1000L // 15 minutes

    // Animation durations (ms)
    const val SWAP_ANIMATION_DURATION = 200L
    const val MATCH_ANIMATION_DURATION = 250L
    const val CASCADE_ANIMATION_DURATION = 300L
    const val FALL_ANIMATION_DURATION = 150L
    const val BOOSTER_ANIMATION_DURATION = 400L
    const val SCREEN_TRANSITION_DURATION = 300L

    // Score multipliers
    const val BASE_MATCH_SCORE = 100
    const val FOUR_MATCH_SCORE = 150
    const val FIVE_MATCH_SCORE = 250
    const val SPECIAL_COMBO_SCORE = 300
    const val CASCADE_MULTIPLIER = 1.2f

    // Crystal sizes (dp)
    const val CRYSTAL_SIZE_DP = 42
    const val CRYSTAL_PADDING_DP = 2
    const val BOARD_PADDING_DP = 8

    // Level chapters
    const val TOTAL_CHAPTERS = 7
}
