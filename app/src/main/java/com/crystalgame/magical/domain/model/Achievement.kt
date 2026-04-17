package com.crystalgame.magical.domain.model

/**
 * Achievement definition and progress tracking.
 */
data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null,
    val progress: Int = 0,
    val maxProgress: Int = 1
) {
    fun progressPercent(): Float {
        return if (maxProgress > 0) (progress.toFloat() / maxProgress).coerceIn(0f, 1f) else 0f
    }

    companion object {
        /**
         * All achievement definitions.
         */
        fun allAchievements(): List<Achievement> = listOf(
            Achievement("first_step", "Перший крок", "Пройти рівень 1", "⭐", maxProgress = 1),
            Achievement("collector_10", "Збирач", "Пройти 10 рівнів", "🏅", maxProgress = 10),
            Achievement("collector_50", "Майстер збирач", "Пройти 50 рівнів", "🏆", maxProgress = 50),
            Achievement("crystal_master", "Кристальний маестро", "Пройти 100 рівнів", "💎", maxProgress = 100),
            Achievement("combo_5", "Комбо новачок", "Зробити комбо з 5 матчів", "🔥", maxProgress = 5),
            Achievement("combo_15", "Комбо експерт", "Зробити комбо з 15 матчів", "💥", maxProgress = 15),
            Achievement("combo_25", "Комбо мастер", "Зробити комбо з 25 матчів", "⚡", maxProgress = 25),
            Achievement("score_100k", "Сто тисяч", "Набрати 100,000 очок", "📊", maxProgress = 100000),
            Achievement("score_500k", "Пів мільйона", "Набрати 500,000 очок", "📈", maxProgress = 500000),
            Achievement("score_1m", "Мільйонер", "Набрати 1,000,000 очок", "💰", maxProgress = 1000000),
            Achievement("coins_10k", "Заощадливий", "Зібрати 10,000 монет", "🪙", maxProgress = 10000),
            Achievement("coins_100k", "Скупець", "Зібрати 100,000 монет", "💵", maxProgress = 100000),
            Achievement("stars_50", "Зіркова Доріжка", "Отримати 50 зірок", "⭐", maxProgress = 50),
            Achievement("stars_150", "Зірковий шлях", "Отримати 150 зірок", "🌟", maxProgress = 150),
            Achievement("perfect_10", "Перфекціоніст", "Отримати 3 зірки на 10 рівнях", "✨", maxProgress = 10),
            Achievement("bomb_master", "Бомбер", "Використати 50 бомб", "💣", maxProgress = 50),
            Achievement("rainbow_master", "Веселка", "Створити 20 веселкових кристалів", "🌈", maxProgress = 20),
            Achievement("chapter_1", "Смарагдовий воїн", "Пройти 1 главу", "🌿", maxProgress = 1),
            Achievement("chapter_3", "Рубіновий вогонь", "Пройти 3 глави", "🔴", maxProgress = 3),
            Achievement("chapter_7", "Хранитель кристалів", "Пройти всі 7 глав", "👑", maxProgress = 7),
            Achievement("speed_demon", "Швидкість блискавки", "Пройти тайм-рівень за 30 секунд", "⚡", maxProgress = 1),
            Achievement("survivor", "Виживший", "Використати останній хід для перемоги", "🎯", maxProgress = 1),
            Achievement("no_booster", "Пурист", "Пройти 5 рівнів без бустерів", "🛡️", maxProgress = 5),
            Achievement("daily_5", "Щоденний гравець", "Грати 5 днів поспіль", "📅", maxProgress = 5),
            Achievement("daily_30", "Відданий гравець", "Грати 30 днів поспіль", "🗓️", maxProgress = 30)
        )
    }
}
