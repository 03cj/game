package com.example.game.memory

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val OliveGreen = Color(0xFF6A8E23)
private val DarkOlive = Color(0xFF4E6B1D)
private val BoardBrown = Color(0xFF7A7028)
private val CardGreen = Color(0xFF568025)
private val BgGradient = Brush.radialGradient(listOf(OliveGreen, DarkOlive))

enum class MemoryState {
    Splash, Menu, Game, Settings
}

data class MemoryCard(
    val value: String,
    val isFlipped: Boolean = false,
    val isMatched: Boolean = false
)

@Composable
fun MemoryScreen(onBack: () -> Unit) {
    var currentState by remember { mutableStateOf(MemoryState.Splash) }
    var soundEnabled by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgGradient)
    ) {
        when (currentState) {
            MemoryState.Splash -> MemorySplashScreen { currentState = MemoryState.Menu }
            MemoryState.Menu -> MemoryMenu(
                onPlay = { currentState = MemoryState.Game },
                onSettings = { currentState = MemoryState.Settings },
                onBack = onBack
            )
            MemoryState.Settings -> MemorySettings(
                soundEnabled = soundEnabled,
                onSoundToggle = { soundEnabled = it },
                onBack = { currentState = MemoryState.Menu }
            )
            MemoryState.Game -> MemoryGame(onExit = { currentState = MemoryState.Menu })
        }
    }
}

@Composable
fun MemorySplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onFinished()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("???", modifier = Modifier.align(Alignment.TopStart).padding(40.dp).alpha(0.2f), color = Color.White, fontSize = 60.sp)
        Text("💡", modifier = Modifier.align(Alignment.TopEnd).padding(60.dp).alpha(0.3f), fontSize = 80.sp)
        Text("💡", modifier = Modifier.align(Alignment.BottomStart).padding(40.dp).alpha(0.2f), fontSize = 100.sp)
        Text("???", modifier = Modifier.align(Alignment.BottomEnd).padding(80.dp).alpha(0.1f), color = Color.White, fontSize = 90.sp)

        StackedTitle("MEMORY")
    }
}

@Composable
fun StackedTitle(text: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = text, style = TextStyle(color = Color.White.copy(0.3f), fontSize = 40.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp))
        Text(text = text, style = TextStyle(color = Color.White.copy(0.6f), fontSize = 56.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp), modifier = Modifier.offset(y = (-10).dp))
        Text(text = text, style = TextStyle(color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Black, letterSpacing = 4.sp), modifier = Modifier.offset(y = (-20).dp))
    }
}

@Composable
fun MemoryMenu(onPlay: () -> Unit, onSettings: () -> Unit, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        StackedTitle("MEMORY")
        Spacer(modifier = Modifier.height(40.dp))
        MenuButton("PLAY", onPlay)
        Spacer(modifier = Modifier.height(20.dp))
        MenuButton("SETTINGS", onSettings)
        Spacer(modifier = Modifier.height(40.dp))
        TextButton(onClick = onBack) {
            Text("BACK TO HUB", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun MemorySettings(
    soundEnabled: Boolean,
    onSoundToggle: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("SETTINGS", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(48.dp))
        
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().background(Color.White.copy(0.1f), RoundedCornerShape(16.dp)).padding(16.dp)
        ) {
            Text("Sound Effects", color = Color.White, fontSize = 20.sp, modifier = Modifier.weight(1f))
            Switch(checked = soundEnabled, onCheckedChange = onSoundToggle)
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        MenuButton("BACK", onBack)
    }
}

@Composable
fun MenuButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(240.dp)
            .height(70.dp)
            .shadow(8.dp, CircleShape)
            .background(DarkOlive, CircleShape)
            .clickable { onClick() }
            .padding(bottom = 8.dp)
            .background(OliveGreen, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun MemoryGame(onExit: () -> Unit) {
    val symbols = listOf("🐱", "🐶", "🦊", "🐨", "🦁", "🐯") 
    var cards by remember { 
        mutableStateOf((symbols + symbols).shuffled().map { MemoryCard(it) }) 
    }
    var flippedIndices by remember { mutableStateOf(listOf<Int>()) }
    val scope = rememberCoroutineScope()
    
    val isGameOver = cards.all { it.isMatched }

    if (isGameOver) {
        MemoryCelebrationPopup(
            onRestart = {
                cards = (symbols + symbols).shuffled().map { MemoryCard(it) }
                flippedIndices = emptyList()
            },
            onMenu = onExit
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        Text("Memory Game", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(32.dp))
                .background(BoardBrown)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.wrapContentHeight()
            ) {
                itemsIndexed(cards) { index, card ->
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (card.isFlipped || card.isMatched) Color.White else CardGreen)
                            .clickable(enabled = !card.isFlipped && !card.isMatched && flippedIndices.size < 2) {
                                cards = cards.toMutableList().also { it[index] = it[index].copy(isFlipped = true) }
                                flippedIndices = flippedIndices + index
                                
                                if (flippedIndices.size == 2) {
                                    scope.launch {
                                        delay(800)
                                        val firstIndex = flippedIndices[0]
                                        val secondIndex = flippedIndices[1]
                                        
                                        if (cards[firstIndex].value == cards[secondIndex].value) {
                                            cards = cards.toMutableList().also {
                                                it[firstIndex] = it[firstIndex].copy(isMatched = true)
                                                it[secondIndex] = it[secondIndex].copy(isMatched = true)
                                            }
                                        } else {
                                            cards = cards.toMutableList().also {
                                                it[firstIndex] = it[firstIndex].copy(isFlipped = false)
                                                it[secondIndex] = it[secondIndex].copy(isFlipped = false)
                                            }
                                        }
                                        flippedIndices = emptyList()
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (card.isFlipped || card.isMatched) {
                            Text(card.value, fontSize = 44.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
        ) {
            GameControlButton("RESTART") {
                cards = (symbols + symbols).shuffled().map { MemoryCard(it) }
                flippedIndices = emptyList()
            }
            GameControlButton("MENU", onExit)
        }
    }
}

@Composable
fun MemoryCelebrationPopup(onRestart: () -> Unit, onMenu: () -> Unit) {
    Dialog(onDismissRequest = {}) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Well Done! 🌟",
                    style = TextStyle(color = DarkOlive, fontSize = 28.sp, fontWeight = FontWeight.Black)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "You've matched all the pairs!",
                    style = TextStyle(color = Color.Gray, fontSize = 18.sp, textAlign = TextAlign.Center)
                )
                Spacer(modifier = Modifier.height(32.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onRestart,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = OliveGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("RETRY", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onMenu,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkOlive),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("MENU", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun GameControlButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = OliveGreen),
        shape = CircleShape,
        elevation = ButtonDefaults.buttonElevation(4.dp),
        modifier = Modifier.width(130.dp).height(50.dp)
    ) {
        Text(text, fontWeight = FontWeight.Black, fontSize = 16.sp)
    }
}
