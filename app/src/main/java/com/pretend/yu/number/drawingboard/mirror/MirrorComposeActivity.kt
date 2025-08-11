package com.pretend.yu.number.drawingboard.mirror

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale as LayoutContentScale
import com.pretend.yu.number.drawingboard.DrawingApp
import com.pretend.yu.number.drawingboard.R
import com.pretend.yu.number.drawingboard.draw.BoardActivity

class MirrorComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MirrorScreen(
                imageList = DrawingApp.imageList,
                onBackClick = { finish() },
                onLandscapeClick = {
                    val intent = Intent(this@MirrorComposeActivity, BoardActivity::class.java)
                    intent.putExtra(BoardActivity.EXTRA_ORIENTATION_MODE, BoardActivity.MODE_PORTRAIT)
                    startActivity(intent)
                },
                onPortraitClick = {
                    val intent = Intent(this@MirrorComposeActivity, BoardActivity::class.java)
                    intent.putExtra(BoardActivity.EXTRA_ORIENTATION_MODE, BoardActivity.MODE_LANDSCAPE)
                    startActivity(intent)
                }
            )
        }
    }
}

@Composable
fun MirrorScreen(
    imageList: List<Int>,
    onBackClick: () -> Unit,
    onLandscapeClick: () -> Unit,
    onPortraitClick: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var selectedImage by remember { mutableStateOf<Int?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .paint(
                painter = painterResource(id = R.drawable.bg_main_draw),
                contentScale = LayoutContentScale.FillBounds
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {

            // Top bar with back button and title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_back_2),
                    contentDescription = "Back",
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { onBackClick() }
                        .padding(8.dp)
                )

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Mirror Draw",
                        color = Color(0xFF432C05),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(48.dp)) // 平衡布局
            }

            // Image grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()

                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(Color.White)
                    .padding(12.dp),
                contentPadding = PaddingValues(4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(imageList) { imgRes ->
                    MirrorImageItem(
                        imageRes = imgRes,
                        onClick = {
                            DrawingApp.mirrorImage = imgRes
                            selectedImage = imgRes
                            showDialog = true
                        }
                    )
                }
            }
        }

        // Dialog overlay
        if (showDialog) {
            MirrorModeDialog(
                onDismiss = { showDialog = false },
                onLandscapeClick = {
                    showDialog = false
                    onLandscapeClick()
                },
                onPortraitClick = {
                    showDialog = false
                    onPortraitClick()
                }
            )
        }
    }
}

@Composable
fun MirrorImageItem(
    imageRes: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBC1))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun MirrorModeDialog(
    onDismiss: () -> Unit,
    onLandscapeClick: () -> Unit,
    onPortraitClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(Color.White)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Landscape Mode",
                color = Color(0xFF432C05),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLandscapeClick() }
                    .padding(20.dp),
                textAlign = TextAlign.Center
            )

            Text(
                text = "Portrait Mode",
                color = Color(0xFF432C05),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPortraitClick() }
                    .padding(20.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}