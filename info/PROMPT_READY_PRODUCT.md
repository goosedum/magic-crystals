# 🚀 МАГІЧНІ КРИСТАЛИ (Magical Crystals)
## Комплексний Промпт для Готового Android Продукту

**Целевая платформа:** Android 14.0 (API Level 34)  
**Язык программирования:** Kotlin  
**Структура:** Complete Production-Ready Game  
**Статус:** Full Feature Implementation

---

## ЧАСТИНА 1: ЗАГАЛЬНІ ВИМОГИ

### 1.1 Технічний стек
```
- Мова: Kotlin (100% Kotlin, БЕЗ Java)
- Android SDK: API 34 (Android 14.0)
- Build System: Gradle 8.0+
- Архітектура: MVVM + Clean Architecture
- UI Framework: Jetpack Compose або XML Layouts (на вибір)
- Графічна обробка: OpenGL ES 3.0 (через libGDX) або Canvas 2D
- Локальна БД: Room Database
- Аутентифікація: Firebase Authentication
- Cloud Sync: Firebase Realtime Database
- Аналітика: Firebase Analytics
- Монетизація: AdMob + In-App Billing
```

### 1.2 Загальна архітектура проекту
```
magical-crystals/
├── app/
│   ├── src/main/
│   │   ├── java/com/crystalgame/
│   │   │   ├── ui/
│   │   │   │   ├── screens/
│   │   │   │   │   ├── MainMenuScreen.kt
│   │   │   │   │   ├── GameScreen.kt
│   │   │   │   │   ├── LevelSelectScreen.kt
│   │   │   │   │   ├── AccountScreen.kt
│   │   │   │   │   ├── LeaderboardScreen.kt
│   │   │   │   │   ├── ShopScreen.kt
│   │   │   │   │   └── SettingsScreen.kt
│   │   │   │   ├── components/
│   │   │   │   │   ├── CrystalBoard.kt
│   │   │   │   │   ├── GameHUD.kt
│   │   │   │   │   ├── LevelCard.kt
│   │   │   │   │   ├── ShopItem.kt
│   │   │   │   │   └── ProfileCard.kt
│   │   │   │   └── dialogs/
│   │   │   │       ├── PauseDialog.kt
│   │   │   │       ├── GameOverDialog.kt
│   │   │   │       ├── BoosterDialog.kt
│   │   │   │       └── AchievementDialog.kt
│   │   │   ├── viewmodel/
│   │   │   │   ├── GameViewModel.kt
│   │   │   │   ├── AccountViewModel.kt
│   │   │   │   ├── LeaderboardViewModel.kt
│   │   │   │   ├── ShopViewModel.kt
│   │   │   │   └── MainViewModel.kt
│   │   │   ├── domain/
│   │   │   │   ├── model/
│   │   │   │   │   ├── Crystal.kt
│   │   │   │   │   ├── GameBoard.kt
│   │   │   │   │   ├── Level.kt
│   │   │   │   │   ├── Player.kt
│   │   │   │   │   ├── Achievement.kt
│   │   │   │   │   └── Booster.kt
│   │   │   │   └── usecase/
│   │   │   │       ├── GameUseCases.kt
│   │   │   │       ├── PlayerUseCases.kt
│   │   │   │       ├── LeaderboardUseCases.kt
│   │   │   │       └── ShopUseCases.kt
│   │   │   ├── data/
│   │   │   │   ├── local/
│   │   │   │   │   ├── database/
│   │   │   │   │   │   ├── AppDatabase.kt
│   │   │   │   │   │   ├── PlayerDao.kt
│   │   │   │   │   │   ├── LevelDao.kt
│   │   │   │   │   │   ├── AchievementDao.kt
│   │   │   │   │   │   └── LeaderboardDao.kt
│   │   │   │   │   ├── preferences/
│   │   │   │   │   │   └── GamePreferences.kt
│   │   │   │   │   └── gameengine/
│   │   │   │   │       ├── GameEngine.kt
│   │   │   │   │       ├── BoardManager.kt
│   │   │   │   │       ├── MatchFinder.kt
│   │   │   │   │       ├── PhysicsEngine.kt
│   │   │   │   │       └── LevelManager.kt
│   │   │   │   ├── remote/
│   │   │   │   │   ├── FirebaseService.kt
│   │   │   │   │   ├── LeaderboardService.kt
│   │   │   │   │   └── AuthService.kt
│   │   │   │   └── repository/
│   │   │   │       ├── PlayerRepository.kt
│   │   │   │       ├── LevelRepository.kt
│   │   │   │       ├── LeaderboardRepository.kt
│   │   │   │       └── ShopRepository.kt
│   │   │   ├── utils/
│   │   │   │   ├── Constants.kt
│   │   │   │   ├── Extensions.kt
│   │   │   │   ├── AnimationUtils.kt
│   │   │   │   ├── SoundManager.kt
│   │   │   │   └── ParticleEffects.kt
│   │   │   └── MainActivity.kt
│   │   ├── res/
│   │   │   ├── drawable/
│   │   │   │   ├── crystal_purple.png (1024x1024)
│   │   │   │   ├── crystal_blue.png
│   │   │   │   ├── crystal_green.png
│   │   │   │   ├── crystal_yellow.png
│   │   │   │   ├── crystal_red.png
│   │   │   │   ├── crystal_white.png
│   │   │   │   ├── booster_bomb.png
│   │   │   │   ├── booster_line.png
│   │   │   │   ├── booster_rainbow.png
│   │   │   │   ├── booster_mega.png
│   │   │   │   ├── background_main_menu.png
│   │   │   │   ├── background_game.png
│   │   │   │   ├── obstacle_ice.png
│   │   │   │   ├── obstacle_chain.png
│   │   │   │   ├── obstacle_stone.png
│   │   │   │   ├── obstacle_jelly.png
│   │   │   │   ├── icon_gems.png
│   │   │   │   ├── icon_coins.png
│   │   │   │   ├── icon_heart.png
│   │   │   │   ├── shop_chest_small.png
│   │   │   │   ├── shop_chest_medium.png
│   │   │   │   └── shop_chest_large.png
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml
│   │   │   │   ├── screen_menu.xml
│   │   │   │   ├── screen_game.xml
│   │   │   │   ├── screen_account.xml
│   │   │   │   ├── screen_leaderboard.xml
│   │   │   │   └── screen_shop.xml
│   │   │   ├── values/
│   │   │   │   ├── colors.xml
│   │   │   │   ├── strings.xml
│   │   │   │   ├── dimens.xml
│   │   │   │   └── themes.xml
│   │   │   ├── anim/
│   │   │   │   ├── crystal_match.xml
│   │   │   │   ├── booster_activate.xml
│   │   │   │   ├── screen_slide.xml
│   │   │   │   └── bounce_animation.xml
│   │   │   └── raw/
│   │   │       ├── sound_match.ogg
│   │   │       ├── sound_booster.ogg
│   │   │       ├── sound_level_complete.ogg
│   │   │       ├── music_menu.ogg
│   │   │       └── music_game.ogg
│   │   └── AndroidManifest.xml
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── build.gradle.kts
└── settings.gradle.kts
```

---

## ЧАСТИНА 2: ЕКРАНИ ТА ФУНКЦІОНАЛЬНІСТЬ

### 2.1 ГЛАВНЕ МЕНЮ (Main Menu Screen)

**Компоненти:**
- Анімований фоновий градієнт (#2C1B4E → #4A3680)
- Логотип гри з ефектом світіння (scaling animation, 1-2 сек)
- 4 основні кнопки:
  1. **"ГРАТИ"** — перейти до вибору рівня
  2. **"МАГАЗИН"** — відкрити магазин
  3. **"МІЙ ПРОФІЛЬ"** — перейти до екрану акаунту
  4. **"ТОП ГРАВЦІВ"** — перейти до лідербордів

**Додаткові елементи:**
- Лічильник грошей (монеток) у верхньому правому кутку
- Лічильник самоцвітів (gems) 
- Лічильник сердець (hearts) у верхньому лівому
- Кнопка налаштувань (шестерня) у верхньому правому
- Хвиртки частинок магічної енергії (ParticleEffect) у фоні

**Функціональність:**
```kotlin
class MainMenuScreen : Screen {
    private val viewModel: MainViewModel
    private val soundManager: SoundManager
    
    override fun onCreate() {
        playBackgroundMusic("music_menu")
        animateLogoWithScale()
        setupButtonListeners()
    }
    
    private fun onPlayClicked() {
        navigate(LevelSelectScreen::class)
    }
    
    private fun onShopClicked() {
        navigate(ShopScreen::class)
    }
    
    private fun onProfileClicked() {
        navigate(AccountScreen::class)
    }
    
    private fun onLeaderboardClicked() {
        navigate(LeaderboardScreen::class)
    }
}
```

---

### 2.2 ВИБІР РІВНЯ (Level Select Screen)

**Компоненти:**
- Горизонтальний список глав (7 глав):
  1. Ліс Смарагда
  2. Печера Сапфіра
  3. Вулкан Рубіна
  4. Башта Топаза
  5. Святилище Аметисту
  6. Врата Білих Кристалів
  7. Енергія Кристалів (Фінал)

- Для кожної глави — вертикальний список рівнів (12-15 рівнів):
  - Карточка рівня розміром 120x140dp
  - Номер рівня
  - Іконка цілі (збір, час, перешкоди, інгредієнти)
  - Зірки (0-3) за попередній проход
  - Статус блокування (якщо не пройдена попередня)

**Функціональність:**
```kotlin
class LevelSelectScreen : Screen {
    private val levelRepository: LevelRepository
    private var selectedChapter: Int = 1
    
    override fun onLevelCardClicked(levelNumber: Int) {
        if (levelRepository.isLevelUnlocked(levelNumber)) {
            val level = levelRepository.getLevel(levelNumber)
            navigateToGame(level)
        } else {
            showToast("Пройдіть попередній рівень!")
        }
    }
    
    override fun onChapterSelected(chapterNumber: Int) {
        selectedChapter = chapterNumber
        loadLevelsForChapter(chapterNumber)
        playSound("sound_select")
    }
}
```

---

### 2.3 ОСНОВНИЙ ІГРОВИЙ ЕКРАН (Game Screen)

#### 2.3.1 Layout структура:

```
┌─────────────────────────────────────┐
│ ❤️ 5  💰 2500  💎 150  ПАУЗА       │
│ Рівень 5 | Зібери 25 червоних      │
├─────────────────────────────────────┤
│                                     │
│      ┌──────────────────────┐      │
│      │   Ігрова дошка       │      │
│      │   (8x8 кристалів)    │      │
│      │   з анімаціями       │      │
│      │                      │      │
│      └──────────────────────┘      │
│                                     │
├─────────────────────────────────────┤
│ Ходів: 20  |  Прогрес: [████░░] 60%│
│      [🔨] [🔀] [💣] [⬆️]          │
│   Молоток  Мішання Бомба Ходи     │
└─────────────────────────────────────┘
```

#### 2.3.2 HUD (Heads-Up Display):
- Верхня панель:
  - Лічильник сердець (❤️)
  - Лічильник грошей (💰)
  - Лічильник самоцвітів (💎)
  - Кнопка паузи (☷)
  
- Центр: Дошка 8x8 з кристалами
  - Тач-сенсорна взаємодія (свайп для обміну)
  - Анімовані матчі (scale + fade)
  - Анімовані вибухи (particle effects)
  - Падіння елементів з фізикою

- Нижня панель:
  - Заголовок цілі ("Зібери 25 червоних кристалів")
  - Прогрес-бар
  - Лічильник ходів
  - Бустери (Молоток, Мішання, Бомба, Додаткові ходи)

#### 2.3.3 Функціональність гри:

```kotlin
class GameScreen : Screen {
    private val gameViewModel: GameViewModel
    private val gameEngine: GameEngine
    private val soundManager: SoundManager
    private val particleEffectManager: ParticleEffectManager
    
    override fun onCrystalTapped(row: Int, col: Int) {
        if (selectedPosition == null) {
            selectedPosition = Position(row, col)
            highlightCrystal(row, col)
        } else {
            val swapped = gameEngine.trySwap(selectedPosition!!, Position(row, col))
            if (swapped) {
                soundManager.play("sound_match")
                animateSwap()
                checkMatches()
            } else {
                soundManager.play("sound_invalid")
                selectedPosition = Position(row, col)
            }
        }
    }
    
    private fun checkMatches() {
        val matches = gameEngine.findMatches()
        if (matches.isNotEmpty()) {
            animateMatches(matches)
            playMatchSound(matches.size)
            gameEngine.removeMatches(matches)
            gameEngine.applyGravity()
            updateScore()
            updateProgress()
            
            // Рекурсивно перевіряємо каскади
            delay(300) { checkMatches() }
        }
    }
    
    private fun animateMatches(matches: List<Match>) {
        matches.forEach { match ->
            match.cells.forEach { cell ->
                // Scale animation
                animateCrystal(cell, 1.0f, 0.0f, 200)
                // Particle burst
                createParticleBurst(cell, 8)
            }
        }
    }
    
    override fun onBoosterClicked(boosterType: BoosterType) {
        when (boosterType) {
            BoosterType.HAMMER -> showHammerSelection()
            BoosterType.SHUFFLE -> gameEngine.shuffleBoard()
            BoosterType.BOMB -> showBombSelection()
            BoosterType.EXTRA_MOVES -> {
                gameViewModel.addMoves(3)
                soundManager.play("sound_booster")
            }
        }
    }
    
    override fun onGameWon() {
        val stars = calculateStars()
        soundManager.play("sound_level_complete")
        showGameWonDialog(stars) {
            val newScore = gameViewModel.recordLevelCompletion(stars)
            gameViewModel.updateLeaderboard(newScore)
            navigateToNextLevel()
        }
    }
    
    override fun onGameLost() {
        soundManager.play("sound_game_over")
        showGameOverDialog() { action ->
            when (action) {
                GameOverAction.RETRY -> restart()
                GameOverAction.BUY_MOVES -> showBoosterBuyDialog()
                GameOverAction.MAIN_MENU -> navigateToMenu()
            }
        }
    }
    
    override fun onPauseClicked() {
        gameEngine.pause()
        soundManager.pause()
        showPauseDialog()
    }
}
```

---

### 2.4 ЕКРАН ПРОФІЛЯ / АКАУНТУ (Account Screen)

**Верхня частина (Профіль):**
```
┌────────────────────────────────────┐
│  🔐 Вхід / Реєстрація             │
├────────────────────────────────────┤
│                                    │
│    [👤 Avatar]                    │
│    🏆 Ім'я Гравця                │
│    ID: #12345679                  │
│                                    │
│  Рівень: 42  🌟⭐⭐⭐⭐⭐       │
│  Досвід: [████████░░] 85%        │
│                                    │
│  Вся статистика:                 │
│  • Пройдено рівнів: 120          │
│  • Загальний рахунок: 450,350     │
│  • Найвищий комбо: 15 матчів     │
│  • Середній час гри: 2м 34с      │
│  • Всього часу в грі: 156 годин  │
│                                    │
└────────────────────────────────────┘
```

**Вкладки:**

1. **Статистика (Statistics)**
   - Графік прогресу (лінійний графік з останніх 30 днів)
   - Досягнення (achievements - 25 видів):
     - "Перший крок" (пройти рівень 1)
     - "Кристальний маестро" (100 рівнів)
     - "Комбо-мастер" (25+ матч за одну гру)
     - "Скупець" (1,000,000 грошей)
     - Тощо...

2. **Налаштування (Settings)**
   - Звук вкл/вкл (toggle)
   - Музика вкл/вкл (toggle)
   - Вібрація вкл/вкл (toggle)
   - Якість графіки (Low/Medium/High)
   - Яскравість екрану (slider)
   - Мова (укр/англ)
   - Про програму (версія, ліцензія)

3. **Облік (Billing)**
   - Історія покупок
   - Активні передплати
   - Восстановление покупок
   - Запит на повернення

4. **Вихід (Logout)**
   - Кнопка "Вийти з акаунту"

**Функціональність:**

```kotlin
class AccountScreen : Screen {
    private val playerRepository: PlayerRepository
    private val authService: AuthService
    private val analyticsManager: AnalyticsManager
    
    override fun onCreate() {
        loadPlayerProfile()
        loadAchievements()
        loadStatistics()
    }
    
    private fun loadPlayerProfile() {
        val player = playerRepository.getCurrentPlayer()
        displayProfileCard(player)
        displayStats(player)
    }
    
    private fun loadAchievements() {
        val achievements = playerRepository.getAchievements()
        achievements.forEach { achievement ->
            if (achievement.isUnlocked) {
                displayAchievementBadge(achievement)
            } else {
                displayLockedAchievement(achievement)
            }
        }
    }
    
    fun onLogoutClicked() {
        showConfirmDialog("Вийти з акаунту?") {
            authService.logout()
            analyticsManager.logEvent("user_logout")
            navigateToLoginScreen()
        }
    }
    
    fun exportGameData() {
        val backupData = playerRepository.exportAllData()
        firebaseService.uploadBackup(backupData)
    }
}
```

---

### 2.5 ТОП ГРАВЦІВ (Leaderboard Screen)

**Layout:**

```
┌────────────────────────────────────┐
│ 🏆 ТОП ГРАВЦІВ                    │
├────────────────────────────────────┤
│ Період: [Усі часи ▼] [Друзі ▼]   │
├────────────────────────────────────┤
│  1 🥇 UserName123    450,350 ⭐50 │
│  2 🥈 CrystalLover   420,100 ⭐48 │
│  3 🥉 PuzzleMaster   415,050 ⭐47 │
│  4 ㄱ  TopPlayer      410,200 ⭐46 │
│  5 ㄱ  CrystalKing    405,300 ⭐45 │
│  ...                             │
│ 156 ► YOU             125,400 ⭐28 │
│       (ТИ)            +500 очок  │
│ ...                             │
├────────────────────────────────────┤
│  [Оновити] [Поділитися]           │
└────────────────────────────────────┘
```

**Функціональність:**

```kotlin
class LeaderboardScreen : Screen {
    private val leaderboardRepository: LeaderboardRepository
    private val playerRepository: PlayerRepository
    
    private var currentPeriod: LeaderboardPeriod = LeaderboardPeriod.ALL_TIME
    private var currentFilter: LeaderboardFilter = LeaderboardFilter.GLOBAL
    
    override fun onCreate() {
        loadLeaderboard()
        setupPeriodButtons()
    }
    
    private fun loadLeaderboard() {
        when (currentFilter) {
            LeaderboardFilter.GLOBAL -> {
                val entries = leaderboardRepository.getGlobalLeaderboard(currentPeriod)
                displayLeaderboard(entries)
            }
            LeaderboardFilter.FRIENDS -> {
                val entries = leaderboardRepository.getFriendsLeaderboard(currentPeriod)
                displayLeaderboard(entries)
            }
            LeaderboardFilter.LOCAL -> {
                val entries = leaderboardRepository.getLocalLeaderboard(currentPeriod)
                displayLeaderboard(entries)
            }
        }
    }
    
    private fun displayLeaderboard(entries: List<LeaderboardEntry>) {
        entries.forEachIndexed { index, entry ->
            val rank = index + 1
            val medal = when (rank) {
                1 -> "🥇"
                2 -> "🥈"
                3 -> "🥉"
                else -> rank.toString()
            }
            
            val isCurrentPlayer = entry.playerId == playerRepository.getCurrentPlayerId()
            val item = LeaderboardItem(
                rank = rank,
                medal = medal,
                playerName = entry.playerName,
                score = entry.score,
                level = entry.level,
                isCurrentPlayer = isCurrentPlayer
            )
            
            addLeaderboardItem(item)
        }
    }
    
    fun onPeriodChanged(period: LeaderboardPeriod) {
        currentPeriod = period
        loadLeaderboard()
    }
    
    fun onFilterChanged(filter: LeaderboardFilter) {
        currentFilter = filter
        loadLeaderboard()
    }
    
    fun onShareClicked() {
        val currentRank = leaderboardRepository.getCurrentPlayerRank()
        val message = "Я на $currentRank місці у топі гравців 🏆 #MagicalCrystals"
        shareToSocialMedia(message)
    }
}

enum class LeaderboardPeriod {
    TODAY, THIS_WEEK, THIS_MONTH, ALL_TIME
}

enum class LeaderboardFilter {
    GLOBAL, FRIENDS, LOCAL
}
```

---

### 2.6 МАГАЗИН (Shop Screen)

**Layout:**

```
┌────────────────────────────────────┐
│ 🛒 МАГАЗИН                        │
│   Твої: 💰 2500  💎 150          │
├────────────────────────────────────┤
│ Категорія: [Монети ▼] [Бустери]  │
├────────────────────────────────────┤
│                                    │
│  [💰 1000 монет]       [💎 4.99]  │
│   +10% бонус           (найвідновлено)
│                                    │
│  [💰 2500 монет]       [💎 9.99]  │
│   +15% бонус           ⭐⭐⭐⭐    │
│                                    │
│  [💰 5000 монет]       [💎 19.99] │
│   +25% бонус                      │
│                                    │
│  [💰 10000 монет]      [💎 39.99] │
│   +50% бонус                      │
│   Найбільш економно!  ⭐⭐⭐⭐⭐   │
│                                    │
├────────────────────────────────────┤
│ Магічні бустери:                 │
│                                    │
│  [🔨 Молоток x1]      [💎 2.99]  │
│   Знищує 1 елемент    або 20 монет
│                                    │
│  [🔀 Мішання]         [💎 3.99]  │
│   Перемішує дошку     або 30 монет
│                                    │
│  [💣 Бомба x3]        [💎 9.99]  │
│   3 випадкові бомби   або 75 монет
│                                    │
│  [⬆️ Ходи +5]         [💎 4.99]  │
│   5 додаткових ходів  або 40 монет
│                                    │
├────────────────────────────────────┤
│ [❤️ Відновити серця (+5 за 💎1)] │
└────────────────────────────────────┘
```

**Функціональність:**

```kotlin
class ShopScreen : Screen {
    private val shopRepository: ShopRepository
    private val billingManager: BillingManager
    private val playerRepository: PlayerRepository
    
    private var selectedCategory: ShopCategory = ShopCategory.COINS
    
    override fun onCreate() {
        initializeBilling()
        loadShopItems()
    }
    
    private fun loadShopItems() {
        when (selectedCategory) {
            ShopCategory.COINS -> loadCoinPackages()
            ShopCategory.GEMS -> loadGemPackages()
            ShopCategory.BOOSTERS -> loadBoosterPackages()
            ShopCategory.BATTLE_PASS -> loadBattlePass()
        }
    }
    
    private fun loadCoinPackages() {
        val packages = listOf(
            CoinPackage(1000, "💎 4.99", bonus = 0.10),
            CoinPackage(2500, "💎 9.99", bonus = 0.15),
            CoinPackage(5000, "💎 19.99", bonus = 0.25),
            CoinPackage(10000, "💎 39.99", bonus = 0.50)
        )
        displayPackages(packages)
    }
    
    fun onCoinPackageClicked(packageId: String) {
        showConfirmPurchaseDialog(packageId) {
            billingManager.purchaseProduct(packageId) { success ->
                if (success) {
                    showPurchaseSuccessDialog()
                    playerRepository.addCoins(amount)
                    analyticsManager.logEvent("coin_purchase", mapOf("amount" to amount))
                    updateDisplay()
                } else {
                    showPurchaseFailedDialog()
                }
            }
        }
    }
    
    fun onBoosterClicked(boosterType: BoosterType, cost: Int) {
        val playerCoins = playerRepository.getCurrentPlayer().coins
        if (playerCoins >= cost) {
            playerRepository.removeCoins(cost)
            playerRepository.addBooster(boosterType)
            showSuccessMessage("Бустер придбаний!")
            updateDisplay()
        } else {
            showInsufficientFundsDialog()
        }
    }
    
    fun onRestoreHearts() {
        playerRepository.restoreAllHearts()
        showSuccessMessage("Серця відновлені!")
    }
}

enum class ShopCategory {
    COINS, GEMS, BOOSTERS, BATTLE_PASS
}

data class CoinPackage(
    val coins: Int,
    val price: String,
    val bonus: Double
)
```

---

## ЧАСТИНА 3: ГРАФІКА ТА РЕСУРСИ

### 3.1 Кристали (Crystals) - PNG/WebP 1024x1024
```
crystal_purple.png
├── Base color: #A055FF
├── Gradient: #A055FF → #D4A5FF
├── Glow effect: Outer glow radius 30px
├── Shine highlight: на 30% діаметру
├── Shadow: Drop shadow 5px
└── Animation: Bounce при створенні

crystal_blue.png
├── Base color: #00A8FF
├── Gradient: #00A8FF → #66D9FF
├── Аналогічно...

crystal_green.png
crystal_yellow.png
crystal_red.png
crystal_white.png
```

### 3.2 Спеціальні бонуси (Special Boosters)
```
booster_line_horizontal.png (1024x1024)
├── Базовий кристал з горизонтальною стрілкою
├── Анімація: Обертання стрілки (360° за 1 сек)
├── Ефект: Світлячки по лініях

booster_bomb.png (1024x1024)
├── Кристал як бомба
├── На центрі: Символ вибуху 💣
├── Анімація: Пульсація (+10% розміру кожні 0.5 сек)

booster_rainbow.png (1024x1024)
├── Спектральний кристал
├── Gradient: RGB спектр (Red → Orange → Green → Blue → Purple)
├── Анімація: Плавний перебіг кольорів

booster_mega_bomb.png (1024x1024)
├── Велика бомба з корусом
├── Más блиск та деталей
```

### 3.3 Перешкоди (Obstacles)
```
obstacle_ice.png (1024x1024)
├── Льодяний блок (повністю прозорий 50%)
├── Кристал усередині видимий
├── 3 шари: 100% → 66% → 33% прозорості

obstacle_chain.png (1024x1024)
├── Золотий ланцюг біля кристала
├── Анімація: Вібрування (±2px, 2Hz)

obstacle_stone.png (1024x1024)
├── Сірий каменистий блок
├── Текстура: Грубі лінії камня
├── Рельєф: Тінь та світлення для об'єму

obstacle_jelly.png (1024x1024)
├── Прозорий жовтий шар навколо кристала
├── 2 шари видимості
```

### 3.4 Фони (Backgrounds)
```
background_main_menu.png (1920x1080)
├── Темно-фіолетовий градієнт (#2C1B4E → #4A3680)
├── Анімовані частинки магії
├── Ефект "живого" фону

background_game.png (1920x1080)
├── Світло-блакитний градієнт (#E8F4F8 → #C5E9FF)
├── Скляна сітка або дерево
├── Минімалістичний дизайн для фокусу на грі

background_level_select.png
├── Карта світу з глав
├── Проступаючі персонажі/НПЦ

background_shop.png
├── Магазин фентезі атмосфери
├── Полиці з товарами
```

### 3.5 Іконки (Icons)
```
icon_gems.png (256x256)
├── Синій самоцвіт 💎
├── Яскравий блиск

icon_coins.png (256x256)
├── Золота монета 💰
├── Деталізована текстура золота

icon_heart.png (256x256)
├── Червоне серце ❤️
├── Глянцевий ефект

icon_booster_hammer.png (256x256)
icon_booster_shuffle.png
icon_booster_bomb.png
icon_booster_extra_moves.png

icon_achievement_star.png (256x256)
icon_achievement_level.png
icon_achievement_combo.png
```

### 3.6 Аватари гравців (Avatars)
```
avatar_generic_male.png (512x512)
avatar_generic_female.png
avatar_wizard.png
avatar_knight.png
avatar_elf.png
avatar_dwarf.png
avatar_mage.png
```

### 3.7 Частинки (Particle Effects)
```
particle_spark.png (64x64)
├── Мала зірочка
├── Білий колір з альфа-градієнтом

particle_magic_dust.png
├── Мала хмара магічної пилюки
├── Фіолетовий/блакитний колір

particle_glow.png
├── Розмиття світла
├── Радіальний градієнт
```

### 3.8 Аніме спрайти (Animation Sprites)
```
Для кожного кристала:
- match_animation_frames (8 кадрів масштабування)
- burst_animation (particle burst)
- fall_animation (падіння з фізикою)
- shine_animation (блиск при виборі)
```

---

## ЧАСТИНА 4: ЗВУКОВІ ЕФЕКТИ ТА МУЗИКА

### 4.1 SFX (Sound Effects) - OGG/MP3 формат

```
sound_match.ogg (200ms)
├── Cristal дзвін "тинь-динь"
├── Частота: 4кГц
├── Громкість: -3dB

sound_booster.ogg (400ms)
├── Магічна спалах з воєм
├── Частота: 8кГц

sound_level_complete.ogg (1.5s)
├── Тріумфальна мелодія
├── Частота: 44.1кГц

sound_game_over.ogg (1s)
├── Грустна музика

sound_button_click.ogg (100ms)
├── Легкий клік

sound_swap.ogg (150ms)
├── Звук обміну елементів

sound_cascade.ogg (300ms)
├── Каскадна реакція

sound_invalid_move.ogg (100ms)
├── Непривітний звук
```

### 4.2 BGM (Background Music) - OGG/MP3 формат

```
music_menu.ogg (loop)
├── Спокійна фентезі мелодія
├── Tempo: 80 BPM
├── Громкість: -6dB
├── Лупається без перерв

music_game.ogg (loop)
├── Динамічна, енергійна мелодія
├── Tempo: 120 BPM
├── Громкість: -9dB

music_level_select.ogg (loop)
├── Дослідницька мелодія
├── Tempo: 100 BPM

music_leaderboard.ogg (loop)
├── Епічна, героїчна мелодія
├── Tempo: 110 BPM

music_shop.ogg (loop)
├── Веселка фентезі
├── Tempo: 105 BPM
```

---

## ЧАСТИНА 5: РІВНІ (УРОВНІ) - 60+ РІВНІВ

### 5.1 Структура JSON для рівнів

```json
{
  "levels": [
    {
      "id": 1,
      "chapter": 1,
      "name": "Перший крок",
      "boardWidth": 8,
      "boardHeight": 8,
      "goalType": "COLLECT",
      "goalTarget": "RED",
      "goalValue": 20,
      "maxMoves": 30,
      "difficulty": "EASY",
      "starRequirements": {
        "oneStar": 100,
        "twoStars": 150,
        "threeStars": 200
      },
      "obstacles": [],
      "reward": {
        "coins": 100,
        "experience": 50
      }
    },
    {
      "id": 2,
      "chapter": 1,
      "name": "Посилення",
      "boardWidth": 8,
      "boardHeight": 8,
      "goalType": "SCORE",
      "goalValue": 5000,
      "maxMoves": 25,
      "difficulty": "EASY",
      "starRequirements": {
        "oneStar": 3000,
        "twoStars": 4000,
        "threeStars": 5000
      },
      "obstacles": [],
      "reward": {
        "coins": 150,
        "experience": 75
      }
    },
    {
      "id": 3,
      "chapter": 1,
      "name": "Холодна земля",
      "boardWidth": 8,
      "boardHeight": 8,
      "goalType": "CLEAR_OBSTACLES",
      "goalValue": 8,
      "maxMoves": 20,
      "difficulty": "MEDIUM",
      "starRequirements": {
        "oneStar": 1000,
        "twoStars": 2000,
        "threeStars": 3000
      },
      "obstacles": [
        {"type": "ICE", "row": 2, "col": 3, "layers": 3},
        {"type": "ICE", "row": 5, "col": 5, "layers": 2}
      ],
      "reward": {
        "coins": 200,
        "experience": 100
      }
    },
    {
      "id": 4,
      "chapter": 1,
      "name": "Спуск золотих монет",
      "boardWidth": 8,
      "boardHeight": 9,
      "goalType": "INGREDIENT_DROP",
      "goalValue": 3,
      "maxMoves": 25,
      "difficulty": "HARD",
      "starRequirements": {
        "oneStar": 1500,
        "twoStars": 2500,
        "threeStars": 3500
      },
      "obstacles": [],
      "ingredients": [
        {"id": "coin", "startRow": 2, "startCol": 3},
        {"id": "coin", "startRow": 2, "startCol": 5},
        {"id": "coin", "startRow": 2, "startCol": 7}
      ],
      "reward": {
        "coins": 300,
        "experience": 150
      }
    },
    {
      "id": 5,
      "chapter": 1,
      "name": "Тайм-атака",
      "boardWidth": 8,
      "boardHeight": 8,
      "goalType": "TIME_MODE",
      "timeLimit": 120,
      "goalValue": 10000,
      "difficulty": "HARD",
      "starRequirements": {
        "oneStar": 7000,
        "twoStars": 9000,
        "threeStars": 11000
      },
      "obstacles": [],
      "reward": {
        "coins": 400,
        "experience": 200
      }
    }
  ]
}
```

### 5.2 Прогресія по главах

**Глава 1: Ліс Смарагда (12 рівнів)**
- Рівні 1-3: Базові навички (збір, оцінка)
- Рівні 4-6: Перші перешкоди (льід, ланцюги)
- Рівні 7-9: Поєднання перешкод
- Рівні 10-12: Тайм-атака та ускладнення

**Глава 2: Печера Сапфіра (13 рівнів)**
- Навички з льодяних блоків
- Більше переш...

(Слід продовжити для всіх 7 глав)

---

## ЧАСТИНА 6: БАЗА ДАНИХ (Room Database)

### 6.1 Сутності (Entities)

```kotlin
@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey
    val playerId: String,
    val username: String,
    val email: String,
    val level: Int,
    val experience: Int,
    val totalScore: Int,
    val coins: Int,
    val gems: Int,
    val hearts: Int,
    val maxHearts: Int,
    val lastHeartRestoreTime: Long,
    val avatar: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "levels")
data class LevelProgressEntity(
    @PrimaryKey
    val levelId: Int,
    val stars: Int,
    val highScore: Int,
    val completedAt: Long?,
    val attempts: Int
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey
    val achievementId: String,
    val title: String,
    val description: String,
    val icon: String,
    val isUnlocked: Boolean,
    val unlockedAt: Long?,
    val progress: Int,
    val maxProgress: Int
)

@Entity(tableName = "boosters")
data class BoosterEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    val type: String, // HAMMER, SHUFFLE, BOMB, EXTRA_MOVES
    val quantity: Int,
    val boughtAt: Long
)

@Entity(tableName = "leaderboard")
data class LeaderboardEntity(
    @PrimaryKey
    val playerId: String,
    val rank: Int,
    val score: Int,
    val lastUpdateTime: Long
)
```

### 6.2 DAO (Data Access Objects)

```kotlin
@Dao
interface PlayerDao {
    @Query("SELECT * FROM players LIMIT 1")
    suspend fun getCurrentPlayer(): PlayerEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(player: PlayerEntity)
    
    @Query("UPDATE players SET coins = coins + :amount")
    suspend fun addCoins(amount: Int)
    
    @Query("UPDATE players SET gems = gems + :amount")
    suspend fun addGems(amount: Int)
    
    @Query("UPDATE players SET experience = experience + :amount")
    suspend fun addExperience(amount: Int)
}

@Dao
interface LevelDao {
    @Query("SELECT * FROM levels WHERE levelId = :levelId")
    suspend fun getLevel(levelId: Int): LevelProgressEntity?
    
    @Query("SELECT * FROM levels ORDER BY levelId")
    suspend fun getAllLevels(): List<LevelProgressEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateLevel(level: LevelProgressEntity)
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements")
    fun getAllAchievements(): Flow<List<AchievementEntity>>
    
    @Query("SELECT * FROM achievements WHERE isUnlocked = 1")
    suspend fun getUnlockedAchievements(): List<AchievementEntity>
}

@Dao
interface BoosterDao {
    @Query("SELECT * FROM boosters WHERE type = :type")
    suspend fun getBoosterCount(type: String): Int
    
    @Insert
    suspend fun addBooster(booster: BoosterEntity)
    
    @Query("DELETE FROM boosters WHERE id = :id LIMIT 1")
    suspend fun useBooster(id: Long)
}

@Dao
interface LeaderboardDao {
    @Query("SELECT * FROM leaderboard ORDER BY rank LIMIT 100")
    fun getTopPlayers(): Flow<List<LeaderboardEntity>>
    
    @Query("SELECT * FROM leaderboard WHERE playerId = :playerId")
    suspend fun getPlayerRank(playerId: String): LeaderboardEntity?
}
```

---

## ЧАСТИНА 7: FIREBASE ІНТЕГРАЦІЯ

### 7.1 Firebase Services

```kotlin
class FirebaseService(val auth: FirebaseAuth, val database: FirebaseDatabase) {
    
    fun signUp(email: String, password: String, username: String): Flow<Result<String>> = flow {
        try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val userId = result.user?.uid ?: throw Exception("User creation failed")
            
            // Зберігаємо дані користувача
            val playerData = mapOf(
                "username" to username,
                "createdAt" to System.currentTimeMillis(),
                "level" to 1,
                "coins" to 1000,
                "gems" to 0
            )
            
            database.reference.child("players").child(userId)
                .setValue(playerData).await()
            
            emit(Result.success(userId))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    fun signIn(email: String, password: String): Flow<Result<String>> = flow {
        try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            emit(Result.success(result.user?.uid ?: throw Exception("Sign in failed")))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    fun uploadLevelScore(userId: String, levelId: Int, score: Int, stars: Int) {
        database.reference.child("players").child(userId)
            .child("levelScores").child(levelId.toString())
            .setValue(mapOf(
                "score" to score,
                "stars" to stars,
                "timestamp" to System.currentTimeMillis()
            ))
    }
    
    fun getLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        try {
            val snapshot = database.reference.child("leaderboard")
                .orderByChild("score")
                .limitToLast(100)
                .get()
                .await()
            
            val entries = snapshot.children.mapNotNull { it.getValue(LeaderboardEntry::class.java) }
            emit(entries.sortedByDescending { it.score })
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
    
    fun syncPlayerData(userId: String, playerData: PlayerEntity) {
        database.reference.child("players").child(userId)
            .setValue(playerData)
    }
}
```

---

## ЧАСТИНА 8: ANDROID MANIFEST & BUILD CONFIG

### 8.1 AndroidManifest.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="com.crystalgame.magical">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
    
    <application
        android:allowBackup="true"
        android:debuggable="false"
        android:icon="@drawable/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@drawable/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.MagicalCrystals"
        android:usesCleartextTraffic="false">

        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:screenOrientation="portrait"
            android:configChanges="orientation|screenSize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <!-- Firebase Services -->
        <service
            android:name="com.google.firebase.messaging.FirebaseMessagingService"
            android:exported="false">
            <intent-filter>
                <action android:name="com.google.firebase.MESSAGING_EVENT" />
            </intent-filter>
        </service>

    </application>

</manifest>
```

### 8.2 build.gradle.kts

```kotlin
plugins {
    id("com.android.application")
    kotlin("android")
    kotlin("kapt")
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
}

android {
    namespace = "com.crystalgame.magical"
    compileSdk = 34
    
    defaultConfig {
        applicationId = "com.crystalgame.magical"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
        
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    
    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            isMinifyEnabled = false
        }
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    
    kotlinOptions {
        jvmTarget = "17"
    }
    
    buildFeatures {
        compose = true
        viewBinding = true
    }
    
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.3"
    }
}

dependencies {
    // Kotlin
    implementation("org.jetbrains.kotlin:kotlin-stdlib:1.9.0")
    
    // Android Core
    implementation("androidx.core:core-ktx:1.10.1")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.9.0")
    
    // Jetpack Compose
    implementation("androidx.compose.ui:ui:1.5.0")
    implementation("androidx.compose.material3:material3:1.1.0")
    implementation("androidx.compose.runtime:runtime:1.5.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.6.1")
    
    // Lifecycle & ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.1")
    
    // Room Database
    implementation("androidx.room:room-runtime:2.5.2")
    implementation("androidx.room:room-ktx:2.5.2")
    kapt("androidx.room:room-compiler:2.5.2")
    
    // Firebase
    implementation(platform("com.google.firebase:firebase-bom:32.2.0"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-database-ktx")
    implementation("com.google.firebase:firebase-analytics-ktx")
    implementation("com.google.firebase:firebase-crashlytics-ktx")
    
    // Google Play Services (In-App Billing)
    implementation("com.android.billingclient:billing-ktx:6.0.1")
    
    // Google Mobile Ads
    implementation("com.google.android.gms:play-services-ads:22.6.0")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.1")
    
    // Networking
    implementation("com.squareup.okhttp3:okhttp:4.10.0")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    
    // JSON
    implementation("com.google.code.gson:gson:2.10.1")
    
    // Dependency Injection (Hilt)
    implementation("com.google.dagger:hilt-android:2.46")
    kapt("com.google.dagger:hilt-compiler:2.46")
    
    // Image Loading
    implementation("io.coil-kt:coil-compose:2.4.0")
    
    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
```

---

## ЧАСТИНА 9: ПЕРЕДАЧІ ТА ЛОКАЛІЗАЦІЯ

### 9.1 Мультимовна підтримка

```kotlin
// values/strings.xml (Українська - за замовчуванням)
<resources>
    <string name="app_name">Магічні Кристали</string>
    <string name="menu_play">ГРАТИ</string>
    <string name="menu_shop">МАГАЗИН</string>
    <string name="menu_profile">МІЙ ПРОФІЛЬ</string>
    <string name="menu_leaderboard">ТОП ГРАВЦІВ</string>
    <!-- ... більше рядків ... -->
</resources>

// values-en/strings.xml (Англійська)
<resources>
    <string name="app_name">Magical Crystals</string>
    <string name="menu_play">PLAY</string>
    <string name="menu_shop">SHOP</string>
    <string name="menu_profile">MY PROFILE</string>
    <string name="menu_leaderboard">LEADERBOARD</string>
</resources>

// values-ru/strings.xml (Російська)
<resources>
    <string name="app_name">Магические Кристаллы</string>
    <string name="menu_play">ИГРАТЬ</string>
    <string name="menu_shop">МАГАЗИН</string>
    <string name="menu_profile">МОЙ ПРОФИЛЬ</string>
    <string name="menu_leaderboard">ЛИДЕРБОРД</string>
</resources>
```

### 9.2 Тему та Стилізація

```xml
<!-- values/themes.xml -->
<resources>
    <style name="Theme.MagicalCrystals" parent="Theme.MaterialComponents.DayNight.DarkActionBar">
        <!-- Primary Colors -->
        <item name="colorPrimary">@color/purple_primary</item>
        <item name="colorPrimaryVariant">@color/purple_dark</item>
        <item name="colorOnPrimary">@color/white</item>
        
        <!-- Secondary Colors -->
        <item name="colorSecondary">@color/pink_accent</item>
        <item name="colorSecondaryVariant">@color/pink_dark</item>
        <item name="colorOnSecondary">@color/white</item>
        
        <!-- Status Bar -->
        <item name="android:statusBarColor">@color/purple_dark</item>
        <item name="android:navigationBarColor">@color/purple_dark</item>
        
        <!-- Text Appearance -->
        <item name="android:textColorPrimary">@color/text_primary</item>
        <item name="android:textColorSecondary">@color/text_secondary</item>
    </style>
</resources>

<!-- values/colors.xml -->
<resources>
    <!-- Primary Colors -->
    <color name="purple_primary">#6C63FF</color>
    <color name="purple_dark">#4A3680</color>
    <color name="purple_light">#8B7FFF</color>
    
    <!-- Accent Colors -->
    <color name="pink_accent">#FF6B9D</color>
    <color name="pink_dark">#FF3838</color>
    
    <!-- Crystal Colors -->
    <color name="crystal_purple">#A055FF</color>
    <color name="crystal_blue">#00A8FF</color>
    <color name="crystal_green">#2ED573</color>
    <color name="crystal_yellow">#FFD700</color>
    <color name="crystal_red">#FF3838</color>
    <color name="crystal_white">#FFFFFF</color>
    
    <!-- UI Colors -->
    <color name="background_primary">#F5F5F5</color>
    <color name="background_secondary">#FFFFFF</color>
    <color name="text_primary">#333333</color>
    <color name="text_secondary">#999999</color>
    <color name="text_hint">#CCCCCC</color>
</resources>
```

---

## ЧАСТИНА 10: ВИТЯГИ КОД - ГОТОВІ РЕАЛІЗАЦІЇ

### 10.1 GameViewModel

```kotlin
@HiltViewModel
class GameViewModel @Inject constructor(
    private val gameEngine: GameEngine,
    private val levelRepository: LevelRepository,
    private val playerRepository: PlayerRepository,
    private val analyticsManager: AnalyticsManager
) : ViewModel() {
    
    private val _gameState = MutableLiveData<GameState>()
    val gameState: LiveData<GameState> = _gameState
    
    private val _score = MutableLiveData<Int>()
    val score: LiveData<Int> = _score
    
    private val _movesLeft = MutableLiveData<Int>()
    val movesLeft: LiveData<Int> = _movesLeft
    
    private val _gameProgress = MutableLiveData<Int>()
    val gameProgress: LiveData<Int> = _gameProgress
    
    private var currentLevel: Level? = null
    
    fun initializeGame(levelId: Int) {
        viewModelScope.launch {
            try {
                currentLevel = levelRepository.getLevel(levelId)
                gameEngine.initialize(currentLevel!!)
                _gameState.value = GameState.Playing
                _score.value = 0
                _movesLeft.value = currentLevel!!.maxMoves
            } catch (e: Exception) {
                analyticsManager.logError("Game init failed", e)
                _gameState.value = GameState.Error
            }
        }
    }
    
    fun trySwapCrystals(pos1: Position, pos2: Position) {
        if (gameEngine.trySwap(pos1, pos2)) {
            _score.value = gameEngine.currentScore
            _movesLeft.value = gameEngine.movesLeft
            updateProgress()
            
            if (gameEngine.isGameWon()) {
                _gameState.value = GameState.Won
                recordWinData()
            } else if (gameEngine.movesLeft <= 0) {
                _gameState.value = GameState.Lost
            }
        }
    }
    
    fun useBoos...

(Документ дуже великий, буде продовжено у наступних файлах)
```

---

## ЗАВДАННЯ ДЛЯ РЕАЛІЗАЦІЇ

Цей промпт повностю описує гру. Для реалізації потребуватиме:

1. **UI/UX дизайнер** — створення макетів і графіки
2. **Android розробник (Kotlin)** — розробка архітектури
3. **Game designer** — балансування рівнів
4. **Sound дизайнер** — музика та звукові ефекти
5. **QA тестер** — тестування та баг-фіксинг

**Орієнтовний час розробки:** 3-4 місяці (якщо команда з 3-4 осіб)

---

**ГОТОВО! Це повний, детальний промпт для створення готового, професійного Match-3 гри на Kotlin для Android 14.0.**
