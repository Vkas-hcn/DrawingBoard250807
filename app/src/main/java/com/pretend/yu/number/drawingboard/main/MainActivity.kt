package com.pretend.yu.number.drawingboard.main

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import com.pretend.yu.number.drawingboard.DrawingApp
import com.pretend.yu.number.drawingboard.draw.BoardActivity
import com.pretend.yu.number.drawingboard.GalleryComposeActivity
import com.pretend.yu.number.drawingboard.PoplActivity
import com.pretend.yu.number.drawingboard.R
import com.pretend.yu.number.drawingboard.mirror.MirrorComposeActivity

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            MainScreen()
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun MainScreen() {
        var showDialog by remember { mutableStateOf(false) }
        val itimFont = FontFamily(Font(R.font.itim))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
        ) {
            // Background
            Image(
                painter = painterResource(id = R.drawable.bg_main_draw),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Top bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = getString(R.string.app_name),
                        fontFamily = itimFont,
                        fontSize = 20.sp,
                        color = Color(0xFF835811)
                    )

                    Image(
                        painter = painterResource(id = R.drawable.ic_setting_draw),
                        contentDescription = "Settings",
                        modifier = Modifier
                            .clickable {
                                startActivity(Intent(this@MainActivity, PoplActivity::class.java))
                            }
                    )
                }


                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.size(370.dp, 267.dp)
                        ) {
                            // Background for tip and start button
                            Image(
                                painter = painterResource(id = R.drawable.bg_but_draw),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .offset(y = 120.dp),
                                contentScale = ContentScale.Crop
                            )

                            Image(
                                painter = painterResource(id = R.drawable.ic_main_hua_draw),
                                contentDescription = null,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .offset(y = 16.dp)
                                    .zIndex(1f)
                            )

                            Row(
                                modifier = Modifier
                                    .offset(y = 70.dp)
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = 40.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_main_tip_draw),
                                    contentDescription = null
                                )

                                Spacer(modifier = Modifier.weight(1f))

                                // Start button
                                Button(
                                    onClick = { showDialog = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFF9AF37)
                                    ),

                                    ) {
                                    Text(
                                        text = "Start",
                                        color = Color.White,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }


                // Bottom buttons
                Row(
                    modifier = Modifier
                        .padding(top = 120.dp)
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Mirror Draw
                    Box(
                        contentAlignment = Alignment.BottomCenter,
                        modifier = Modifier
                            .size(153.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                startActivity(Intent(this@MainActivity, MirrorComposeActivity::class.java))
                            }

                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.bg_mirror_draw),
                            contentDescription = null,
                            modifier = Modifier
                                .size(153.dp)
                        )
                        Text(
                            text = "Mirror Draw",
                            color = Color(0xFF432C05),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                        )
                    }

                    // Gallery
                    Box(
                        contentAlignment = Alignment.BottomCenter,
                        modifier = Modifier
                            .size(153.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                startActivity(
                                    Intent(
                                        this@MainActivity,
                                        GalleryComposeActivity::class.java
                                    )
                                )
                            }
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.bg_gallery_draw),
                            contentDescription = null,
                            modifier = Modifier
                                .size(153.dp)
                        )
                        Text(
                            text = "Gallery",
                            color = Color(0xFF432C05),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                        )
                    }
                }
            }

            // Dialog overlay
            if (showDialog) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.7f))
                        .clickable { showDialog = false },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color.White,
                                RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                            )
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Portrait Mode",
                            color = Color(0xFF432C05),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showDialog = false
                                    DrawingApp.mirrorImage = 0
                                    val intent = Intent(this@MainActivity, BoardActivity::class.java)
                                    intent.putExtra(BoardActivity.EXTRA_ORIENTATION_MODE, BoardActivity.MODE_PORTRAIT)
                                    startActivity(intent)
                                }
                                .padding(20.dp),
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Landscape Mode",
                            color = Color(0xFF432C05),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showDialog = false
                                    DrawingApp.mirrorImage = 0
                                    val intent = Intent(this@MainActivity, BoardActivity::class.java)
                                    intent.putExtra(BoardActivity.EXTRA_ORIENTATION_MODE, BoardActivity.MODE_LANDSCAPE)
                                    startActivity(intent)
                                }
                                .padding(20.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}