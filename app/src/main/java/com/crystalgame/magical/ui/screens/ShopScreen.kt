package com.crystalgame.magical.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import com.crystalgame.magical.R
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crystalgame.magical.data.repository.*
import com.crystalgame.magical.domain.model.*
import com.crystalgame.magical.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShopViewModel @Inject constructor(
    private val shopRepository: ShopRepository,
    private val playerRepository: PlayerRepository
) : ViewModel() {
    private val _player = MutableStateFlow<Player?>(null)
    val player: StateFlow<Player?> = _player.asStateFlow()

    private val _boosters = MutableStateFlow<Map<BoosterType, Int>>(emptyMap())
    val boosters: StateFlow<Map<BoosterType, Int>> = _boosters.asStateFlow()

    private val _messageId = MutableStateFlow<Int?>(null)
    val messageId: StateFlow<Int?> = _messageId.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _player.value = playerRepository.getCurrentPlayer()
            _player.value?.let {
                _boosters.value = shopRepository.getAllBoosters(it.playerId)
            }
        }
    }

    fun buyBooster(type: BoosterType) {
        viewModelScope.launch {
            val player = _player.value ?: return@launch
            if (shopRepository.buyBoosterWithCoins(player.playerId, type)) {
                _messageId.value = R.string.shop_booster_bought
                refresh()
            } else {
                _messageId.value = R.string.shop_not_enough_coins
            }
        }
    }

    fun buyHearts() {
        viewModelScope.launch {
            val player = _player.value ?: return@launch
            if (shopRepository.buyHearts(player.playerId)) {
                _messageId.value = R.string.shop_hearts_restored
                refresh()
            } else {
                _messageId.value = R.string.shop_not_enough_gems
            }
        }
    }

    fun clearMessage() { _messageId.value = null }
}

@Composable
fun ShopScreen(
    onBack: () -> Unit,
    viewModel: ShopViewModel = hiltViewModel()
) {
    val player by viewModel.player.collectAsState()
    val boosters by viewModel.boosters.collectAsState()
    val messageId by viewModel.messageId.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(messageId) {
        messageId?.let { id ->
            snackbarHostState.showSnackbar(context.getString(id))
            viewModel.clearMessage()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(MenuBgTop, PurpleDark, Color(0xFF1A0F30))))
                .padding(padding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, stringResource(R.string.back), tint = Color.White)
                    }
                    Text(stringResource(R.string.shop_title), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White,
                        modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.width(48.dp))
                }

                // Currency display
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CurrencyBadge(icon = "💰", value = "${player?.coins ?: 0}", color = CoinGold)
                    Spacer(modifier = Modifier.width(16.dp))
                    CurrencyBadge(icon = "💎", value = "${player?.gems ?: 0}", color = GemBlue)
                }

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Boosters section
                    item {
                        Text(stringResource(R.string.shop_boosters), fontSize = 18.sp, fontWeight = FontWeight.Bold,
                            color = PinkAccent, modifier = Modifier.padding(bottom = 8.dp))
                    }

                    items(BoosterType.values().toList()) { type ->
                        ShopBoosterCard(
                            type = type,
                            owned = boosters[type] ?: 0,
                            onBuy = { viewModel.buyBooster(type) }
                        )
                    }

                    // Hearts section
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(stringResource(R.string.shop_hearts), fontSize = 18.sp, fontWeight = FontWeight.Bold,
                            color = HeartRed, modifier = Modifier.padding(bottom = 8.dp))
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = CardBackground)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(stringResource(R.string.shop_restore_hearts), fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold, color = Color.White)
                                    Text(stringResource(R.string.shop_plus_5_hearts), fontSize = 13.sp, color = TextSecondary)
                                }
                                Button(
                                    onClick = { viewModel.buyHearts() },
                                    colors = ButtonDefaults.buttonColors(containerColor = HeartRed),
                                    shape = RoundedCornerShape(10.dp)
                                ) { Text("💎 50", fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopBoosterCard(
    type: BoosterType,
    owned: Int,
    onBuy: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(Booster.getIcon(type), fontSize = 28.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(Booster.getNameUk(type), fontSize = 15.sp, // Note: Model getter
                    fontWeight = FontWeight.Bold, color = Color.White)
                Text(stringResource(R.string.shop_owned, owned), fontSize = 12.sp, color = TextSecondary)
            }
            Button(
                onClick = onBuy,
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("💰 ${Booster.getCost(type)}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
