// ==================== KOTLIN ARCHITECTURE SETUP ====================
// Файл: build.gradle.kts (App level)

plugins {
    id("com.android.application")
    kotlin("android")
    kotlin("kapt")
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    id("dagger.hilt.android.plugin")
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
        viewBinding = true
        compose = true
    }
    
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.3"
    }
}

dependencies {
    // Kotlin
    implementation("org.jetbrains.kotlin:kotlin-stdlib:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.1")
    
    // Android Core
    implementation("androidx.core:core-ktx:1.10.1")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.9.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    
    // Jetpack Compose
    implementation("androidx.compose.ui:ui:1.5.0")
    implementation("androidx.compose.material3:material3:1.1.0")
    implementation("androidx.compose.runtime:runtime:1.5.0")
    implementation("androidx.activity:activity-compose:1.7.2")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.6.1")
    
    // Lifecycle & ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.1")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.6.1")
    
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
    implementation("com.google.firebase:firebase-storage-ktx")
    
    // Billing & Ads
    implementation("com.android.billingclient:billing-ktx:6.0.1")
    implementation("com.google.android.gms:play-services-ads:22.6.0")
    
    // Networking
    implementation("com.squareup.okhttp3:okhttp:4.10.0")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    
    // JSON
    implementation("com.google.code.gson:gson:2.10.1")
    
    // Dependency Injection (Hilt)
    implementation("com.google.dagger:hilt-android:2.46")
    kapt("com.google.dagger:hilt-compiler:2.46")
    implementation("androidx.hilt:hilt-navigation-compose:1.0.0")
    
    // Image Loading
    implementation("io.coil-kt:coil-compose:2.4.0")
    implementation("io.coil-kt:coil:2.4.0")
    
    // Navigation
    implementation("androidx.navigation:navigation-compose:2.6.0")
    implementation("androidx.navigation:navigation-fragment-ktx:2.6.0")
    implementation("androidx.navigation:navigation-ui-ktx:2.6.0")
    
    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito:mockito-core:5.2.0")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}

// ==================== DATA LAYER ====================

// File: data/local/database/PlayerEntity.kt
@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey
    val playerId: String,
    val username: String,
    val email: String,
    val level: Int = 1,
    val experience: Int = 0,
    val totalScore: Int = 0,
    val coins: Int = 1000,
    val gems: Int = 0,
    val hearts: Int = 5,
    val maxHearts: Int = 5,
    val lastHeartRestoreTime: Long = System.currentTimeMillis(),
    val avatar: String = "avatar_default",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// File: data/local/database/LevelProgressEntity.kt
@Entity(tableName = "level_progress", primaryKeys = ["playerId", "levelId"])
data class LevelProgressEntity(
    val playerId: String,
    val levelId: Int,
    val stars: Int = 0,
    val highScore: Int = 0,
    val completedAt: Long? = null,
    val attempts: Int = 0,
    val isCompleted: Boolean = false
)

// File: data/local/database/AchievementEntity.kt
@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey
    val achievementId: String,
    val title: String,
    val description: String,
    val icon: String,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null,
    val progress: Int = 0,
    val maxProgress: Int = 100
)

// File: data/local/database/BoosterEntity.kt
@Entity(tableName = "boosters")
data class BoosterEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val playerId: String,
    val type: String, // HAMMER, SHUFFLE, BOMB, EXTRA_MOVES
    val quantity: Int,
    val boughtAt: Long = System.currentTimeMillis()
)

// File: data/local/database/AppDatabase.kt
@Database(
    entities = [
        PlayerEntity::class,
        LevelProgressEntity::class,
        AchievementEntity::class,
        BoosterEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun levelDao(): LevelDao
    abstract fun achievementDao(): AchievementDao
    abstract fun boosterDao(): BoosterDao
    
    companion object {
        private var INSTANCE: AppDatabase? = null
        
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "magical_crystals.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

// File: data/local/database/PlayerDao.kt
@Dao
interface PlayerDao {
    @Query("SELECT * FROM players LIMIT 1")
    suspend fun getCurrentPlayer(): PlayerEntity?
    
    @Query("SELECT * FROM players WHERE playerId = :playerId")
    suspend fun getPlayerById(playerId: String): PlayerEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdatePlayer(player: PlayerEntity)
    
    @Query("UPDATE players SET coins = coins + :amount WHERE playerId = :playerId")
    suspend fun addCoins(playerId: String, amount: Int)
    
    @Query("UPDATE players SET gems = gems + :amount WHERE playerId = :playerId")
    suspend fun addGems(playerId: String, amount: Int)
    
    @Query("UPDATE players SET experience = experience + :amount WHERE playerId = :playerId")
    suspend fun addExperience(playerId: String, amount: Int)
    
    @Query("UPDATE players SET level = level + 1 WHERE playerId = :playerId")
    suspend fun levelUp(playerId: String)
    
    @Query("UPDATE players SET hearts = :hearts WHERE playerId = :playerId")
    suspend fun updateHearts(playerId: String, hearts: Int)
}

// File: data/local/database/LevelDao.kt
@Dao
interface LevelDao {
    @Query("SELECT * FROM level_progress WHERE playerId = :playerId AND levelId = :levelId")
    suspend fun getLevelProgress(playerId: String, levelId: Int): LevelProgressEntity?
    
    @Query("SELECT * FROM level_progress WHERE playerId = :playerId ORDER BY levelId")
    suspend fun getAllLevelProgress(playerId: String): List<LevelProgressEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateLevelProgress(progress: LevelProgressEntity)
    
    @Query("UPDATE level_progress SET stars = :stars, highScore = :score, isCompleted = 1, completedAt = :timestamp WHERE playerId = :playerId AND levelId = :levelId")
    suspend fun updateLevelCompletion(playerId: String, levelId: Int, stars: Int, score: Int, timestamp: Long)
    
    @Query("UPDATE level_progress SET attempts = attempts + 1 WHERE playerId = :playerId AND levelId = :levelId")
    suspend fun incrementAttempts(playerId: String, levelId: Int)
}

// File: data/local/database/AchievementDao.kt
@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements")
    suspend fun getAllAchievements(): List<AchievementEntity>
    
    @Query("SELECT * FROM achievements WHERE isUnlocked = 1")
    suspend fun getUnlockedAchievements(): List<AchievementEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAchievement(achievement: AchievementEntity)
    
    @Query("UPDATE achievements SET isUnlocked = 1, unlockedAt = :timestamp WHERE achievementId = :id")
    suspend fun unlockAchievement(id: String, timestamp: Long)
}

// File: data/local/database/BoosterDao.kt
@Dao
interface BoosterDao {
    @Query("SELECT COALESCE(SUM(quantity), 0) FROM boosters WHERE playerId = :playerId AND type = :type")
    suspend fun getBoosterCount(playerId: String, type: String): Int
    
    @Insert
    suspend fun addBooster(booster: BoosterEntity)
    
    @Query("UPDATE boosters SET quantity = quantity - 1 WHERE playerId = :playerId AND type = :type AND quantity > 0 LIMIT 1")
    suspend fun useBooster(playerId: String, type: String)
}

// ==================== REMOTE DATA ====================

// File: data/remote/FirebaseService.kt
class FirebaseService(
    private val auth: FirebaseAuth,
    private val database: FirebaseDatabase
) {
    fun signUp(email: String, password: String, username: String): Flow<Result<String>> = flow {
        try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val userId = result.user?.uid ?: throw Exception("User creation failed")
            
            val playerData = mapOf(
                "username" to username,
                "email" to email,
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
            emit(entries.sortedByDescending { it.score }.take(100))
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
    
    fun syncPlayerData(userId: String, playerData: Map<String, Any>) {
        database.reference.child("players").child(userId)
            .updateChildren(playerData)
    }
}

data class LeaderboardEntry(
    val playerId: String = "",
    val username: String = "",
    val score: Int = 0,
    val level: Int = 0,
    val rank: Int = 0
)

// ==================== REPOSITORY ====================

// File: data/repository/PlayerRepository.kt
@Singleton
class PlayerRepository @Inject constructor(
    private val playerDao: PlayerDao,
    private val firebaseService: FirebaseService
) {
    private val _currentPlayer = MutableLiveData<PlayerEntity>()
    val currentPlayer: LiveData<PlayerEntity> = _currentPlayer
    
    suspend fun loadCurrentPlayer(playerId: String) {
        try {
            val player = playerDao.getPlayerById(playerId)
            if (player != null) {
                _currentPlayer.postValue(player)
            }
        } catch (e: Exception) {
            Log.e("PlayerRepository", "Error loading player", e)
        }
    }
    
    suspend fun addCoins(amount: Int) {
        val playerId = _currentPlayer.value?.playerId ?: return
        playerDao.addCoins(playerId, amount)
        reloadCurrentPlayer()
    }
    
    suspend fun addGems(amount: Int) {
        val playerId = _currentPlayer.value?.playerId ?: return
        playerDao.addGems(playerId, amount)
        reloadCurrentPlayer()
    }
    
    suspend fun addExperience(amount: Int) {
        val playerId = _currentPlayer.value?.playerId ?: return
        playerDao.addExperience(playerId, amount)
        checkLevelUp()
        reloadCurrentPlayer()
    }
    
    private suspend fun checkLevelUp() {
        val player = _currentPlayer.value ?: return
        val experiencePerLevel = 1000
        if (player.experience >= experiencePerLevel) {
            playerDao.levelUp(player.playerId)
            playerDao.addExperience(player.playerId, -experiencePerLevel)
        }
    }
    
    private suspend fun reloadCurrentPlayer() {
        val playerId = _currentPlayer.value?.playerId ?: return
        loadCurrentPlayer(playerId)
    }
    
    suspend fun updateHearts(hearts: Int) {
        val playerId = _currentPlayer.value?.playerId ?: return
        playerDao.updateHearts(playerId, hearts)
        reloadCurrentPlayer()
    }
}

// File: data/repository/LevelRepository.kt
@Singleton
class LevelRepository @Inject constructor(
    private val levelDao: LevelDao,
    private val context: Context
) {
    private val _levels = MutableLiveData<List<Level>>()
    val levels: LiveData<List<Level>> = _levels
    
    init {
        loadLevelsFromAssets()
    }
    
    private fun loadLevelsFromAssets() {
        try {
            val assetsManager = context.assets
            val inputStream = assetsManager.open("levels.json")
            val json = inputStream.bufferedReader().use { it.readText() }
            
            val gson = Gson()
            val levelsWrapper = gson.fromJson(json, LevelsWrapper::class.java)
            _levels.value = levelsWrapper.levels
        } catch (e: Exception) {
            Log.e("LevelRepository", "Error loading levels", e)
        }
    }
    
    suspend fun recordLevelCompletion(playerId: String, levelId: Int, stars: Int, score: Int) {
        levelDao.updateLevelCompletion(playerId, levelId, stars, score, System.currentTimeMillis())
    }
    
    suspend fun getLevelProgress(playerId: String, levelId: Int): LevelProgressEntity? {
        return levelDao.getLevelProgress(playerId, levelId)
    }
    
    suspend fun getAllProgress(playerId: String): List<LevelProgressEntity> {
        return levelDao.getAllLevelProgress(playerId)
    }
    
    fun getLevelById(levelId: Int): Level? {
        return _levels.value?.find { it.id == levelId }
    }
    
    fun isLevelUnlocked(levelId: Int): Boolean {
        val levels = _levels.value ?: return false
        return levelId == 1 || levels[levelId - 2].id < levelId
    }
}

data class Level(
    val id: Int,
    val chapter: Int,
    val name: String,
    val boardWidth: Int,
    val boardHeight: Int,
    val goalType: String,
    val goalTarget: String? = null,
    val goalValue: Int,
    val maxMoves: Int,
    val timeLimit: Int? = null,
    val difficulty: String,
    val starRequirements: StarRequirements,
    val obstacles: List<Obstacle> = emptyList(),
    val reward: Reward
)

data class StarRequirements(
    val oneStar: Int,
    val twoStars: Int,
    val threeStars: Int
)

data class Obstacle(
    val type: String,
    val row: Int,
    val col: Int,
    val layers: Int = 1
)

data class Reward(
    val coins: Int,
    val experience: Int
)

data class LevelsWrapper(
    val levels: List<Level>
)

// ==================== VIEW MODELS ====================

// File: viewmodel/MainViewModel.kt
@HiltViewModel
class MainViewModel @Inject constructor(
    private val playerRepository: PlayerRepository
) : ViewModel() {
    
    val currentPlayer = playerRepository.currentPlayer
    
    private val _navigationEvent = MutableLiveData<NavigationEvent>()
    val navigationEvent: LiveData<NavigationEvent> = _navigationEvent
    
    fun navigateToGame(levelId: Int) {
        _navigationEvent.value = NavigationEvent.NavigateToGame(levelId)
    }
    
    fun navigateToShop() {
        _navigationEvent.value = NavigationEvent.NavigateToShop
    }
    
    fun navigateToLeaderboard() {
        _navigationEvent.value = NavigationEvent.NavigateToLeaderboard
    }
    
    fun navigateToProfile() {
        _navigationEvent.value = NavigationEvent.NavigateToProfile
    }
}

sealed class NavigationEvent {
    data class NavigateToGame(val levelId: Int) : NavigationEvent()
    object NavigateToShop : NavigationEvent()
    object NavigateToLeaderboard : NavigationEvent()
    object NavigateToProfile : NavigationEvent()
}

// File: viewmodel/GameViewModel.kt
@HiltViewModel
class GameViewModel @Inject constructor(
    private val playerRepository: PlayerRepository,
    private val levelRepository: LevelRepository,
    private val soundManager: SoundManager
) : ViewModel() {
    
    private val _gameState = MutableLiveData<GameState>()
    val gameState: LiveData<GameState> = _gameState
    
    private val _score = MutableLiveData<Int>(0)
    val score: LiveData<Int> = _score
    
    private val _movesLeft = MutableLiveData<Int>()
    val movesLeft: LiveData<Int> = _movesLeft
    
    private val _progress = MutableLiveData<Int>(0)
    val progress: LiveData<Int> = _progress
    
    private lateinit var gameEngine: GameEngine
    private var currentLevel: Level? = null
    
    fun initializeGame(levelId: Int) {
        viewModelScope.launch {
            try {
                currentLevel = levelRepository.getLevelById(levelId)
                if (currentLevel != null) {
                    gameEngine = GameEngine(
                        currentLevel!!.boardWidth,
                        currentLevel!!.boardHeight
                    )
                    gameEngine.initialize()
                    _movesLeft.value = currentLevel!!.maxMoves
                    _gameState.value = GameState.PLAYING
                    soundManager.playMusic("music_game")
                }
            } catch (e: Exception) {
                _gameState.value = GameState.ERROR
            }
        }
    }
    
    fun onCrystalTapped(row: Int, col: Int) {
        // Реалізація тапу на кристал
    }
    
    fun completeLevel(finalScore: Int) {
        viewModelScope.launch {
            val stars = calculateStars(finalScore)
            val level = currentLevel ?: return@launch
            val player = playerRepository.currentPlayer.value ?: return@launch
            
            levelRepository.recordLevelCompletion(player.playerId, level.id, stars, finalScore)
            playerRepository.addCoins(level.reward.coins)
            playerRepository.addExperience(level.reward.experience)
            
            soundManager.play("sound_level_complete")
            _gameState.value = GameState.WON
        }
    }
    
    private fun calculateStars(score: Int): Int {
        val level = currentLevel ?: return 1
        return when {
            score >= level.starRequirements.threeStars -> 3
            score >= level.starRequirements.twoStars -> 2
            score >= level.starRequirements.oneStar -> 1
            else -> 0
        }
    }
}

enum class GameState {
    PLAYING, PAUSED, WON, LOST, ERROR
}

// ==================== UTILS ====================

// File: utils/SoundManager.kt
@Singleton
class SoundManager @Inject constructor(private val context: Context) {
    
    private var mediaPlayer: MediaPlayer? = null
    private val soundPool = SoundPool(10, AudioManager.STREAM_MUSIC, 0)
    private val soundMap = mutableMapOf<String, Int>()
    
    init {
        loadSounds()
    }
    
    private fun loadSounds() {
        val soundNames = listOf(
            "sound_match",
            "sound_booster",
            "sound_level_complete",
            "sound_game_over",
            "sound_button_click",
            "sound_invalid_move"
        )
        
        soundNames.forEach { name ->
            try {
                val assetFileDescriptor = context.assets.openFd("sounds/$name.ogg")
                val soundId = soundPool.load(assetFileDescriptor, 1)
                soundMap[name] = soundId
            } catch (e: Exception) {
                Log.w("SoundManager", "Could not load sound: $name")
            }
        }
    }
    
    fun play(soundName: String, volume: Float = 1.0f) {
        val soundId = soundMap[soundName] ?: return
        soundPool.play(soundId, volume, volume, 1, 0, 1.0f)
    }
    
    fun playMusic(musicName: String) {
        mediaPlayer?.stop()
        mediaPlayer = MediaPlayer.create(context, getResourceId(musicName))
        mediaPlayer?.isLooping = true
        mediaPlayer?.start()
    }
    
    fun pauseMusic() {
        mediaPlayer?.pause()
    }
    
    fun resumeMusic() {
        mediaPlayer?.start()
    }
    
    fun stopMusic() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }
    
    private fun getResourceId(name: String): Int {
        return context.resources.getIdentifier(name, "raw", context.packageName)
    }
    
    fun release() {
        soundPool.release()
        mediaPlayer?.release()
    }
}

// File: utils/Constants.kt
object Constants {
    // Game Constants
    const val BOARD_WIDTH = 8
    const val BOARD_HEIGHT = 8
    const val CRYSTAL_TYPES = 6
    
    // Economy
    const val INITIAL_COINS = 1000
    const val INITIAL_GEMS = 0
    const val INITIAL_HEARTS = 5
    const val MAX_HEARTS = 5
    const val HEART_RESTORE_TIME_MS = 15 * 60 * 1000 // 15 minutes
    
    // Animation Durations (ms)
    const val MATCH_ANIMATION_DURATION = 200
    const val CASCADE_ANIMATION_DURATION = 300
    const val FALL_ANIMATION_DURATION = 150
    
    // Shared Preferences Keys
    const val PREF_PLAYER_ID = "player_id"
    const val PREF_SOUND_ENABLED = "sound_enabled"
    const val PREF_MUSIC_ENABLED = "music_enabled"
    const val PREF_VIBRATION_ENABLED = "vibration_enabled"
    const val PREF_LANGUAGE = "language"
}

// ==================== DEPENDENCY INJECTION ====================

// File: di/AppModule.kt
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideAppDatabase(context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }
    
    @Provides
    @Singleton
    fun providePlayerDao(database: AppDatabase): PlayerDao = database.playerDao()
    
    @Provides
    @Singleton
    fun provideLevelDao(database: AppDatabase): LevelDao = database.levelDao()
    
    @Provides
    @Singleton
    fun provideAchievementDao(database: AppDatabase): AchievementDao = database.achievementDao()
    
    @Provides
    @Singleton
    fun provideBoosterDao(database: AppDatabase): BoosterDao = database.boosterDao()
    
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
    
    @Provides
    @Singleton
    fun provideFirebaseDatabase(): FirebaseDatabase = FirebaseDatabase.getInstance()
    
    @Provides
    @Singleton
    fun provideFirebaseService(
        auth: FirebaseAuth,
        database: FirebaseDatabase
    ): FirebaseService = FirebaseService(auth, database)
    
    @Provides
    @Singleton
    fun provideSoundManager(context: Context): SoundManager = SoundManager(context)
}

// File: MainActivity.kt
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupNavigationGraph()
    }
    
    private fun setupNavigationGraph() {
        val navController = findNavController(R.id.nav_host_fragment)
        
        val appBarConfiguration = AppBarConfiguration(
            setOf(R.id.mainMenuFragment, R.id.gameFragment)
        )
        
        setupActionBarWithNavController(navController, appBarConfiguration)
    }
}

// ==================== UI SCREENS ====================

// File: ui/screens/MainMenuScreen.kt
@AndroidEntryPoint
class MainMenuFragment : Fragment() {
    
    private val viewModel: MainViewModel by viewModels()
    private var _binding: FragmentMainMenuBinding? = null
    private val binding get() = _binding!!
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMainMenuBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupUI()
        observeViewModel()
    }
    
    private fun setupUI() {
        binding.apply {
            btnPlay.setOnClickListener {
                viewModel.navigateToGame(1)
            }
            
            btnShop.setOnClickListener {
                viewModel.navigateToShop()
            }
            
            btnLeaderboard.setOnClickListener {
                viewModel.navigateToLeaderboard()
            }
            
            btnProfile.setOnClickListener {
                viewModel.navigateToProfile()
            }
        }
    }
    
    private fun observeViewModel() {
        viewModel.currentPlayer.observe(viewLifecycleOwner) { player ->
            binding.apply {
                tvCoins.text = player.coins.toString()
                tvGems.text = player.gems.toString()
                tvHearts.text = "${player.hearts}/${player.maxHearts}"
            }
        }
        
        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            when (event) {
                is NavigationEvent.NavigateToGame -> {
                    // Navigate to game screen
                }
                is NavigationEvent.NavigateToShop -> {
                    // Navigate to shop screen
                }
                is NavigationEvent.NavigateToLeaderboard -> {
                    // Navigate to leaderboard screen
                }
                is NavigationEvent.NavigateToProfile -> {
                    // Navigate to profile screen
                }
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

// ==================== GAME ENGINE ====================

// File: data/local/gameengine/GameEngine.kt
class GameEngine(val width: Int, val height: Int) {
    
    var board: GameBoard = GameBoard(width, height)
    private val matchFinder = MatchFinder(board)
    private val physicsEngine = PhysicsEngine(board)
    
    var currentScore: Int = 0
    var movesLeft: Int = 25
    var isGameWon: Boolean = false
    var isGameLost: Boolean = false
    
    fun initialize() {
        board.initialize()
    }
    
    fun trySwap(pos1: Position, pos2: Position): Boolean {
        if (!board.canSwap(pos1, pos2)) return false
        
        board.swap(pos1, pos2)
        
        val matches = matchFinder.findAllMatches()
        if (matches.isEmpty()) {
            board.swap(pos1, pos2)
            return false
        }
        
        processMatches(matches)
        movesLeft--
        
        return true
    }
    
    private fun processMatches(matches: List<Match>) {
        matches.forEach { match ->
            currentScore += 100 * match.length
            match.cells.forEach { board.setCrystal(it, null) }
        }
        
        physicsEngine.applyGravity()
        
        val cascadeMatches = matchFinder.findAllMatches()
        if (cascadeMatches.isNotEmpty()) {
            processMatches(cascadeMatches)
        }
        
        checkGameState()
    }
    
    private fun checkGameState() {
        if (currentScore >= 5000) {
            isGameWon = true
        } else if (movesLeft <= 0) {
            isGameLost = true
        }
    }
}

class GameBoard(val width: Int, val height: Int) {
    var grid: Array<Array<Crystal?>> = Array(height) { Array(width) { null } }
    
    fun initialize() {
        for (row in 0 until height) {
            for (col in 0 until width) {
                grid[row][col] = Crystal(CrystalType.values().random())
            }
        }
    }
    
    fun canSwap(pos1: Position, pos2: Position): Boolean {
        if (!pos1.isValid(this) || !pos2.isValid(this)) return false
        val distance = abs(pos1.row - pos2.row) + abs(pos1.col - pos2.col)
        return distance == 1
    }
    
    fun swap(pos1: Position, pos2: Position) {
        val temp = grid[pos1.row][pos1.col]
        grid[pos1.row][pos1.col] = grid[pos2.row][pos2.col]
        grid[pos2.row][pos2.col] = temp
    }
    
    fun setCrystal(pos: Position, crystal: Crystal?) {
        if (pos.isValid(this)) grid[pos.row][pos.col] = crystal
    }
    
    fun getCrystal(pos: Position): Crystal? {
        return if (pos.isValid(this)) grid[pos.row][pos.col] else null
    }
}

enum class CrystalType {
    PURPLE, BLUE, GREEN, YELLOW, RED, WHITE
}

data class Crystal(val type: CrystalType)
data class Position(val row: Int, val col: Int) {
    fun isValid(board: GameBoard) = row in 0 until board.height && col in 0 until board.width
}

data class Match(
    val cells: List<Position>,
    val type: CrystalType,
    val length: Int
)

// ... Продовження Kotlin класів для MatchFinder, PhysicsEngine тощо

// ==================== МОДЕЛЬ ARQUITECTURE ====================
// Проект використовує MVVM + Clean Architecture з наступною структурою:
// 
// UI Layer (Activities/Fragments)
//    ↓
// ViewModel (управління станом)
//    ↓
// Repository (абстракція даних)
//    ↓
// Data Layer (Database + Remote API)
//
// Dependency Injection: Hilt
// Database: Room
// Remote: Firebase
// Network: Retrofit + OkHttp
