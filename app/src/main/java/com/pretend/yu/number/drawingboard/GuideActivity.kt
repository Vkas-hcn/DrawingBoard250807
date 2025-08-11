package com.pretend.yu.number.drawingboard

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.pretend.yu.number.drawingboard.main.MainActivity
import kotlinx.coroutines.delay

class GuideActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            GuideScreen()
        }
    }

    @Composable
    fun GuideScreen() {
        var progress by remember { mutableStateOf(0f) }
        val itimFont = FontFamily(Font(R.font.itim))

        // Handle back press (disable it)
        BackHandler {
            // Do nothing - disable back press
        }

        // Start progress animation
        LaunchedEffect(Unit) {
            while (progress < 100f) {
                delay(20)
                progress += 1f
            }
            // Jump to main activity
            startActivity(Intent(this@GuideActivity, MainActivity::class.java))
            finish()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
        ) {
            // Background
            Image(
                painter = painterResource(id = R.drawable.bg_one),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(modifier = Modifier.weight(1f))

                // App name
                Text(
                    text = stringResource(id = R.string.app_name),
                    fontFamily = itimFont,
                    fontSize = 32.sp,
                    color = Color(0xFF46300D),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 300.dp).padding(horizontal = 24.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Icon
                Image(
                    painter = painterResource(id = R.drawable.ic_freely),
                    contentDescription = null
                )

                Spacer(modifier = Modifier.weight(1f))

                // Progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 64.dp)
                ) {
                    // Background progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(
                                Color(0xFFFFF2DE),
                                RoundedCornerShape(32.dp)
                            )
                    )

                    // Progress indicator
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress / 100f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .background(
                                Color(0xFFF9AF37),
                                RoundedCornerShape(32.dp)
                            )
                    )
                }
            }
        }
    }
}