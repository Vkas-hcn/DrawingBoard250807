package com.pretend.yu.number.drawingboard

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

class PoplActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            PoplScreen()
        }
    }

    @Composable
    fun PoplScreen() {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
        ) {
            // Background
            Image(
                painter = painterResource(id = R.drawable.bg_set),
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_back_2),
                        contentDescription = "Back",
                        modifier = Modifier
                            .clickable { finish() }
                            .padding(8.dp)
                    )

                    Text(
                        text = "Settings",
                        color = Color(0xFF432C05),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .weight(1f)
                            .wrapContentWidth(Alignment.CenterHorizontally)
                    )

                    // Empty space to balance the layout
                    Spacer(modifier = Modifier.width(40.dp))
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Menu items
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Share with Friends
                    MenuItemRow(
                        iconRes = R.drawable.icon_share,
                        text = "Share with Friends",
                        endIconRes = R.drawable.icon_right,
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "https://play.google.com/store/apps/details?id=${packageName}")
                            }
                            try {
                                startActivity(Intent.createChooser(intent, "Share via"))
                            } catch (ex: Exception) {
                                // Handle error
                            }
                        }
                    )

                    // Privacy Policy
                    MenuItemRow(
                        iconRes = R.drawable.icon_prov,
                        text = "Privacy policy",
                        endIconRes = R.drawable.icon_right,
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse("https://sites.google.com/view/sketch-mastery/home")
                            }
                            startActivity(intent)
                        }
                    )
                }
            }
        }
    }

    @Composable
    fun MenuItemRow(
        iconRes: Int,
        text: String,
        endIconRes: Int,
        onClick: () -> Unit
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color.White,
                    RoundedCornerShape(16.dp)
                )
                .clickable { onClick() }
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = text,
                color = Color(0xFF373E3A),
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )

            Image(
                painter = painterResource(id = endIconRes),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}