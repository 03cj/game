package com.example.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.memory.MemoryScreen
import com.example.game.tictactoe.TicTacToeScreen
import com.example.game.ui.theme.GameTheme
import kotlinx.coroutines.delay

enum class Screen {
    Splash, Menu, Memory, TicTacToe
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GameTheme {
                var currentScreen by remember { mutableStateOf(Screen.Splash) }

                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        when (currentScreen) {
                            Screen.Splash -> SplashScreen(onFinished = { currentScreen = Screen.Menu })
                            Screen.Menu -> MenuScreen(
                                onSelectMemory = { currentScreen = Screen.Memory },
                                onSelectTicTacToe = { currentScreen = Screen.TicTacToe }
                            )
                            Screen.Memory -> MemoryScreen(onBack = { currentScreen = Screen.Menu })
                            Screen.TicTacToe -> TicTacToeScreen(onBack = { currentScreen = Screen.Menu })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "rotation")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "iconRotation"
    )

    LaunchedEffect(Unit) {
        delay(3000) // Show for 3 seconds
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A2327)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_game_hub),
            contentDescription = null,
            modifier = Modifier
                .size(150.dp)
                .rotate(rotation),
            tint = Color.Unspecified
        )
    }
}

@Composable
fun MenuScreen(onSelectMemory: () -> Unit, onSelectTicTacToe: () -> Unit) {
    val hubGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF1A2327), Color(0xFF263238))
    )

    Box(modifier = Modifier.fillMaxSize().background(hubGradient)) {
        // Decorative background elements
        Text(
            text = "X",
            modifier = Modifier.align(Alignment.TopStart).padding(start = 10.dp, top = 50.dp).alpha(0.04f).rotate(-15f),
            color = Color.White,
            fontSize = 160.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = "?",
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 20.dp).offset(y = 100.dp).alpha(0.03f).rotate(10f),
            color = Color.White,
            fontSize = 200.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = "💡",
            modifier = Modifier.align(Alignment.TopEnd).padding(end = 30.dp, top = 120.dp).alpha(0.03f).rotate(20f),
            fontSize = 130.sp
        )
        Text(
            text = "O",
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 120.dp).alpha(0.04f).rotate(-10f),
            color = Color.White,
            fontSize = 180.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = "?",
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 40.dp, bottom = 40.dp).alpha(0.02f).rotate(5f),
            color = Color.White,
            fontSize = 100.sp,
            fontWeight = FontWeight.Black
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(100.dp))
            
            Text(
                text = "MINI GAMES",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
            )
            Text(
                text = "HUB",
                style = TextStyle(
                    color = Color(0xFFB8D0D1),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 10.sp
                ),
                modifier = Modifier.offset(y = (-8).dp)
            )

            Spacer(modifier = Modifier.height(60.dp))

            GameCard(
                title = "Tic Tac Toe",
                subtitle = "Strategy & Skill",
                icon = "🎮",
                color = Color(0xFF4B7B82),
                onClick = onSelectTicTacToe
            )

            Spacer(modifier = Modifier.height(20.dp))

            GameCard(
                title = "Memory Match",
                subtitle = "Test Your Brain",
                icon = "🐱",
                color = Color(0xFF6A8E23),
                onClick = onSelectMemory
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text(
                text = "v1.0.0",
                color = Color.White.copy(alpha = 0.2f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    }
}

@Composable
fun GameCard(
    title: String,
    subtitle: String,
    icon: String,
    color: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .shadow(12.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(color)
            .clickable { onClick() }
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = icon,
                    fontSize = 38.sp
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text(
                text = "▶",
                color = Color.White.copy(alpha = 0.4f),
                fontSize = 20.sp
            )
        }
    }
}
