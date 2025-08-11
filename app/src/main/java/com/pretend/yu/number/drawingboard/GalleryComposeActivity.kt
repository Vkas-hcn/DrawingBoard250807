package com.pretend.yu.number.drawingboard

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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale as LayoutContentScale
import com.pretend.yu.number.drawingboard.detail.DrawingDetailActivity
import com.pretend.yu.number.drawingboard.detail.DrawingHistoryManager
import kotlinx.coroutines.launch

class GalleryComposeActivity : ComponentActivity() {
    private lateinit var historyManager: DrawingHistoryManager

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)

        historyManager = DrawingHistoryManager(this)

        setContent {
            GalleryScreen(
                historyManager = historyManager,
                onBackClick = { finish() }
            )
        }
    }
}

@Composable
fun GalleryScreen(
    historyManager: DrawingHistoryManager,
    onBackClick: () -> Unit
) {
    val historyList = remember { mutableStateListOf<String>() }
    var isLoading by remember { mutableStateOf(true) }
    val coroutineScope = rememberCoroutineScope()

    val context = androidx.compose.ui.platform.LocalContext.current

    val detailActivityLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        coroutineScope.launch {
            isLoading = true
            loadHistoryData(historyManager, historyList) {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadHistoryData(historyManager, historyList) {
            isLoading = false
        }
    }

    fun refreshData() {
        coroutineScope.launch {
            isLoading = true
            loadHistoryData(historyManager, historyList) {
                isLoading = false
            }
        }
    }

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
                        text = "Gallery",
                        color = Color(0xFF432C05),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(48.dp)) // 平衡布局
            }

            // History content area with rounded top corners
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(Color.White)
            ) {
                when {
                    isLoading -> {
                        // Loading state
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFF432C05)
                            )
                        }
                    }
                    historyList.isEmpty() -> {
                        // Empty state
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No drawings saved yet",
                                color = Color(0xFF432C05),
                                fontSize = 16.sp
                            )
                        }
                    }
                    else -> {
                        // History grid
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            contentPadding = PaddingValues(4.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(historyList) { filename ->
                                GalleryHistoryItem(
                                    filename = filename,
                                    historyManager = historyManager,
                                    onClick = {
                                        // 使用 ActivityResult launcher 启动 DrawingDetailActivity
                                        val intent = Intent(context, DrawingDetailActivity::class.java)
                                        intent.putExtra("filename", filename)
                                        detailActivityLauncher.launch(intent)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GalleryHistoryItem(
    filename: String,
    historyManager: DrawingHistoryManager,
    onClick: () -> Unit
) {
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    // Load bitmap from file
    LaunchedEffect(filename) {
        try {
            bitmap = historyManager.loadDrawing(filename)
        } catch (e: Exception) {
            e.printStackTrace()
            bitmap = null
        } finally {
            isLoading = false
        }
    }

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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(32.dp),
                            color = Color(0xFF432C05)
                        )
                    }
                    bitmap != null -> {
                        Image(
                            painter = BitmapPainter(bitmap!!.asImageBitmap()),
                            contentDescription = "Drawing thumbnail",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(176.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                    else -> {
                        // Error state - show placeholder
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Color.Gray.copy(alpha = 0.3f),
                                    RoundedCornerShape(8.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Failed to\nload image",
                                textAlign = TextAlign.Center,
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

        }
    }
}

// Helper function to load history data
private suspend fun loadHistoryData(
    historyManager: DrawingHistoryManager,
    historyList: MutableList<String>,
    onComplete: () -> Unit
) {
    try {
        val newHistoryList = historyManager.getHistoryListAsync()
        historyList.clear()
        historyList.addAll(newHistoryList)
    } catch (e: Exception) {
        e.printStackTrace()
    } finally {
        onComplete()
    }
}