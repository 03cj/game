package com.example.game.tictactoe

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

private val TealDark = Color(0xFF4B7B82)
private val TealLight = Color(0xFFB8D0D1)
private val TealMedium = Color(0xFF537F86)
private val BgGradient = Brush.verticalGradient(listOf(Color(0xFF5F9199), Color(0xFF3B6368)))

enum class TicTacToeState {
    Splash, Menu, Game
}

@Composable
fun TicTacToeScreen(onBack: () -> Unit) {
    var currentState by remember { mutableStateOf(TicTacToeState.Splash) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgGradient)
    ) {
        when (currentState) {
            TicTacToeState.Splash -> {
                TicTacToeSplashScreen(onFinished = { currentState = TicTacToeState.Menu })
            }
            TicTacToeState.Menu -> {
                TicTacToeMenu(
                    onPlay = { currentState = TicTacToeState.Game },
                    onBack = onBack
                )
            }
            TicTacToeState.Game -> {
                TicTacToeGame(
                    onExit = { currentState = TicTacToeState.Menu }
                )
            }
        }
    }
}

@Composable
fun TicTacToeSplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2000)
        onFinished()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // Decorative background elements
        Text(
            text = "X",
            modifier = Modifier.align(Alignment.TopStart).padding(start = 40.dp, top = 80.dp),
            style = TextStyle(color = Color.White.copy(alpha = 0.2f), fontSize = 120.sp, fontWeight = FontWeight.Black)
        )
        Text(
            text = "O",
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 40.dp, bottom = 80.dp),
            style = TextStyle(color = Color.White.copy(alpha = 0.2f), fontSize = 180.sp, fontWeight = FontWeight.Black)
        )
        Text(
            text = "X",
            modifier = Modifier.align(Alignment.TopEnd).padding(end = 20.dp, top = 150.dp),
            style = TextStyle(color = Color.White.copy(alpha = 0.1f), fontSize = 80.sp, fontWeight = FontWeight.Black)
        )

        // Main Title
        Text(
            text = "TIC\nTAC\nTOE",
            style = TextStyle(
                color = Color.White,
                fontSize = 80.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 70.sp,
                textAlign = TextAlign.Center,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.4f),
                    offset = Offset(6f, 6f),
                    blurRadius = 12f
                )
            )
        )
    }
}

@Composable
fun TicTacToeMenu(onPlay: () -> Unit, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "TIC\nTAC\nTOE",
            style = TextStyle(
                color = Color.White,
                fontSize = 64.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 56.sp,
                textAlign = TextAlign.Center,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.3f),
                    offset = Offset(4f, 4f),
                    blurRadius = 8f
                )
            )
        )
        Spacer(modifier = Modifier.height(48.dp))
        
        GameButton(text = "PLAY", onClick = onPlay)
        Spacer(modifier = Modifier.height(16.dp))
        GameButton(text = "BACK", onClick = onBack)
    }
}

@Composable
fun GameButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = TealLight),
        shape = CircleShape,
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
        modifier = Modifier
            .width(200.dp)
            .height(56.dp)
    ) {
        Text(
            text = text,
            color = TealDark,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(
                shadow = Shadow(
                    color = Color.White.copy(alpha = 0.5f),
                    offset = Offset(0f, 2f),
                    blurRadius = 2f
                )
            )
        )
    }
}

@Composable
fun TicTacToeGame(onExit: () -> Unit) {
    var board by remember { mutableStateOf(List(9) { "" }) }
    var xIsNext by remember { mutableStateOf(true) }
    val winner = calculateWinner(board)
    val isDraw = board.none { it.isEmpty() } && winner == null

    val status = when {
        winner != null -> "Winner: $winner"
        isDraw -> "Draw!"
        else -> "${if (xIsNext) "X" else "O"}'s Turn"
    }

    if (winner != null || isDraw) {
        CelebrationPopup(
            message = if (winner != null) "Player $winner Won! 🎉" else "It's a Draw! 🤝",
            onRestart = {
                board = List(9) { "" }
                xIsNext = true
            },
            onMenu = onExit
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = status,
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(
                shadow = Shadow(Color.Black.copy(alpha = 0.2f), Offset(2f, 2f), 4f)
            )
        )

        // The Board
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(TealLight)
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (i in 0 until 3) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (j in 0 until 3) {
                            val index = i * 3 + j
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(TealMedium)
                                    .clickable(enabled = board[index].isEmpty() && winner == null) {
                                        board = board.toMutableList().also {
                                            it[index] = if (xIsNext) "X" else "O"
                                        }
                                        xIsNext = !xIsNext
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = board[index],
                                    style = TextStyle(
                                        color = Color.White,
                                        fontSize = 64.sp,
                                        fontWeight = FontWeight.Black,
                                        shadow = Shadow(
                                            color = Color.Black.copy(alpha = 0.3f),
                                            offset = Offset(4f, 4f),
                                            blurRadius = 4f
                                        )
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    board = List(9) { "" }
                    xIsNext = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = TealLight),
                shape = CircleShape
            ) {
                Text("RESTART", color = TealDark, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onExit,
                colors = ButtonDefaults.buttonColors(containerColor = TealLight),
                shape = CircleShape
            ) {
                Text("MENU", color = TealDark, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CelebrationPopup(message: String, onRestart: () -> Unit, onMenu: () -> Unit) {
    Dialog(onDismissRequest = {}) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            color = TealLight,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Game Over!",
                    style = TextStyle(
                        color = TealDark,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = message,
                    style = TextStyle(
                        color = Color.Black,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                )
                Spacer(modifier = Modifier.height(32.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onRestart,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = TealDark),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("RETRY", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onMenu,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = TealMedium),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("MENU", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

fun calculateWinner(squares: List<String>): String? {
    val lines = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
        listOf(0, 4, 8), listOf(2, 4, 6)
    )
    for (line in lines) {
        val (a, b, c) = line
        if (squares[a].isNotEmpty() && squares[a] == squares[b] && squares[a] == squares[c]) {
            return squares[a]
        }
    }
    return null
}
