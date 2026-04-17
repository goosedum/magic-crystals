package com.crystalgame.magical.domain.model

/**
 * Goal types for different level mechanics.
 */
enum class GoalType {
    COLLECT,           // Collect specific crystal types
    SCORE,             // Reach a target score
    CLEAR_OBSTACLES,   // Clear all obstacles on the board
    TIME_MODE,         // Score as much as possible within a time limit
    INGREDIENT_DROP    // Drop ingredients to the bottom of the board
}

/**
 * Star requirements for level completion rating.
 */
data class StarRequirements(
    val oneStar: Int,
    val twoStars: Int,
    val threeStars: Int
)

/**
 * Obstacle definition within a level.
 */
data class Obstacle(
    val type: String,
    val row: Int,
    val col: Int,
    val layers: Int = 1
)

/**
 * Ingredient to drop in INGREDIENT_DROP levels.
 */
data class Ingredient(
    val id: String,
    val startRow: Int,
    val startCol: Int
)

/**
 * Reward for completing a level.
 */
data class Reward(
    val coins: Int,
    val experience: Int
)

/**
 * Level definition loaded from levels.json.
 */
data class Level(
    val id: Int,
    val chapter: Int,
    val name: String,
    val boardWidth: Int = 8,
    val boardHeight: Int = 8,
    val goalType: String,   // maps to GoalType enum
    val goalTarget: String? = null,  // e.g., "RED" for collect red crystals
    val goalValue: Int,
    val maxMoves: Int = 25,
    val timeLimit: Int? = null, // seconds, for TIME_MODE
    val difficulty: String = "EASY",
    val starRequirements: StarRequirements,
    val obstacles: List<Obstacle> = emptyList(),
    val ingredients: List<Ingredient> = emptyList(),
    val reward: Reward
) {
    fun getGoalType(): GoalType {
        return try {
            GoalType.valueOf(goalType)
        } catch (e: Exception) {
            GoalType.SCORE
        }
    }
}

/**
 * Wrapper for levels.json parsing.
 */
data class LevelsWrapper(
    val levels: List<Level>
)

/**
 * Chapter definition for level grouping.
 */
data class Chapter(
    val id: Int,
    val name: String,
    val nameUk: String,
    val levels: List<Level>
) {
    companion object {
        val ALL_CHAPTERS = listOf(
            Chapter(1, "Emerald Forest", "Ліс Смарагда", emptyList()),
            Chapter(2, "Sapphire Cave", "Печера Сапфіра", emptyList()),
            Chapter(3, "Ruby Volcano", "Вулкан Рубіна", emptyList()),
            Chapter(4, "Topaz Tower", "Башта Топаза", emptyList()),
            Chapter(5, "Amethyst Sanctuary", "Святилище Аметисту", emptyList()),
            Chapter(6, "White Crystal Gates", "Врата Білих Кристалів", emptyList()),
            Chapter(7, "Crystal Energy", "Енергія Кристалів", emptyList())
        )
    }
}
