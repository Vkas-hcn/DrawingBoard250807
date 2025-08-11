package com.pretend.yu.number.drawingboard.detail

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.pretend.yu.number.drawingboard.R
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class DrawingDetailActivity : ComponentActivity() {

    private lateinit var historyManager: DrawingHistoryManager
    private var filename: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        historyManager = DrawingHistoryManager(this)
        filename = intent.getStringExtra("filename")

        setContent {
            DrawingDetailScreen(
                filename = filename,
                historyManager = historyManager,
                onBackClick = { finish() },
                onDeleteSuccess = { finish() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawingDetailScreen(
    filename: String?,
    historyManager: DrawingHistoryManager,
    onBackClick: () -> Unit,
    onDeleteSuccess: () -> Unit
) {
    val context = LocalContext.current
    var currentBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showPermissionRationaleDialog by remember { mutableStateOf(false) }
    var showPermissionDeniedDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            downloadToGallery(context, currentBitmap)
        } else {
            showPermissionDeniedDialog = true
        }
    }

    val settingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { }

    LaunchedEffect(filename) {
        filename?.let { name ->
            currentBitmap = historyManager.loadDrawing(name)
            if (currentBitmap == null) {
                Toast.makeText(context, "Failed to load painting", Toast.LENGTH_SHORT).show()
                onBackClick()
            }
        } ?: run {
            Toast.makeText(context, "No painting files found", Toast.LENGTH_SHORT).show()
            onBackClick()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Background image
        Image(
            painter = painterResource(R.drawable.bg_gallery),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_back_2),
                    contentDescription = "Back",
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { onBackClick() }
                        .padding(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background image
                Image(
                    painter = painterResource(R.drawable.bg_gallery_2),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.FillWidth
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    currentBitmap?.let { bitmap ->
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Drawing Detail",
                            modifier = Modifier
                                .size(115.dp),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(64.dp))
                }
            }

            Spacer(modifier = Modifier.height(13.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.clickable { showDeleteDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.bg_but_delete),
                        contentDescription = null,
                        modifier = Modifier.size(width = 130.dp, height = 48.dp)
                    )
                    Image(
                        painter = painterResource(R.drawable.ic_delete),
                        contentDescription = "Delete",
                        modifier = Modifier.padding(horizontal = 43.dp, vertical = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.width(40.dp))

                Box(
                    modifier = Modifier.clickable {
                        checkPermissionAndDownload(
                            context = context,
                            bitmap = currentBitmap,
                            permissionLauncher = permissionLauncher,
                            onShowRationale = { showPermissionRationaleDialog = true }
                        )
                    },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.bg_but_dow),
                        contentDescription = null,
                        modifier = Modifier.size(width = 130.dp, height = 48.dp)
                    )
                    Image(
                        painter = painterResource(R.drawable.ic_download),
                        contentDescription = "Download",
                        modifier = Modifier.padding(horizontal = 43.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete the painting") },
            text = { Text("Are you sure you want to delete this painting? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        filename?.let { name ->
                            val success = historyManager.deleteDrawing(name)
                            if (success) {
                                Toast.makeText(context, "The painting has been deleted", Toast.LENGTH_SHORT).show()
                                onDeleteSuccess()
                            } else {
                                Toast.makeText(context, "Deletion failed", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showPermissionRationaleDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionRationaleDialog = false },
            title = { Text("Requires storage permissions") },
            text = { Text("To save the painting to the album, storage permissions are required") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionRationaleDialog = false
                        permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    }
                ) {
                    Text("Authorization")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionRationaleDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showPermissionDeniedDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDeniedDialog = false },
            title = { Text("Permission denied") },
            text = { Text("The painting cannot be saved to the album. You can manually enable storage permissions in settings.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionDeniedDialog = false
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        settingsLauncher.launch(intent)
                    }
                ) {
                    Text("Go to Settings")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDeniedDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun checkPermissionAndDownload(
    context: android.content.Context,
    bitmap: Bitmap?,
    permissionLauncher: androidx.activity.result.ActivityResultLauncher<String>,
    onShowRationale: () -> Unit
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        downloadToGallery(context, bitmap)
    } else {
        when {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED -> {
                downloadToGallery(context, bitmap)
            }
            ActivityCompat.shouldShowRequestPermissionRationale(
                context as ComponentActivity,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) -> {
                onShowRationale()
            }
            else -> {
                permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
    }
}

private fun downloadToGallery(context: android.content.Context, bitmap: Bitmap?) {
    bitmap?.let { bmp ->
        try {
            val filename = "downloaded_drawing_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.png"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
                }

                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                uri?.let {
                    context.contentResolver.openOutputStream(it)?.use { outputStream ->
                        bmp.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                    }
                    Toast.makeText(context, "The painting has been saved to the album", Toast.LENGTH_SHORT).show()
                }
            } else {
                val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                val file = File(picturesDir, filename)
                FileOutputStream(file).use { outputStream ->
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                }

                // 通知系统扫描新文件
                val mediaScanIntent = Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
                mediaScanIntent.data = Uri.fromFile(file)
                context.sendBroadcast(mediaScanIntent)

                Toast.makeText(context, "The painting has been saved to the album", Toast.LENGTH_SHORT).show()
            }
        } catch (e: IOException) {
            Toast.makeText(context, "Saving failed：${e.message}", Toast.LENGTH_SHORT).show()
        }
    } ?: run {
        Toast.makeText(context, "No paintings to save", Toast.LENGTH_SHORT).show()
    }
}