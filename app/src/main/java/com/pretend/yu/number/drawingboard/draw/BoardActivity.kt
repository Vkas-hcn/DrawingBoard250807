package com.pretend.yu.number.drawingboard.draw

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.*
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.pretend.yu.number.drawingboard.DrawingApp
import com.pretend.yu.number.drawingboard.R
import com.pretend.yu.number.drawingboard.databinding.ActivityBoardBinding
import com.pretend.yu.number.drawingboard.databinding.ActivityBoardLandBinding
import com.pretend.yu.number.drawingboard.detail.DrawingHistoryManager
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class BoardActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ORIENTATION_MODE = "orientation_mode"
        const val MODE_PORTRAIT = "portrait"
        const val MODE_LANDSCAPE = "landscape"
    }
    enum class Tool {
        BRUSH, ERASER
    }
    private val viewModel: BoardViewModel by viewModels()
    private lateinit var drawingView: DrawingView

    private var portraitBinding: ActivityBoardBinding? = null
    private var landscapeBinding: ActivityBoardLandBinding? = null

    private var verticalBrushSeekBar: VerticalSeekBar? = null
    private var verticalEraserSeekBar: VerticalSeekBar? = null
    private var hideToolsRunnable: Runnable? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            saveDrawingToGallery()
        } else {
            showPermissionDeniedDialog()
        }
    }

    private val settingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val orientationMode = when (intent.getStringExtra(EXTRA_ORIENTATION_MODE)) {
            MODE_LANDSCAPE -> BoardViewModel.OrientationMode.LANDSCAPE
            else -> BoardViewModel.OrientationMode.PORTRAIT
        }

        requestedOrientation = when (orientationMode) {
            BoardViewModel.OrientationMode.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            BoardViewModel.OrientationMode.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }

        viewModel.setOrientationMode(orientationMode)
        setupUI(orientationMode)
        setupDrawingView()
        setupClickListeners()
        observeViewModel()

        this.supportActionBar?.hide()

        onBackPressedDispatcher.addCallback {
            showBackConfirmDialog()
        }
    }

    private fun setupUI(orientationMode: BoardViewModel.OrientationMode) {
        when (orientationMode) {
            BoardViewModel.OrientationMode.PORTRAIT -> {
                portraitBinding = ActivityBoardBinding.inflate(layoutInflater)
                setContentView(portraitBinding!!.root)

                ViewCompat.setOnApplyWindowInsetsListener(portraitBinding!!.board) { v, insets ->
                    val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                    insets
                }
            }

            BoardViewModel.OrientationMode.LANDSCAPE -> {
                landscapeBinding = ActivityBoardLandBinding.inflate(layoutInflater)
                setContentView(landscapeBinding!!.root)

                ViewCompat.setOnApplyWindowInsetsListener(landscapeBinding!!.board) { v, insets ->
                    val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                    insets
                }
            }
        }
    }

    private fun setupDrawingView() {
        drawingView = DrawingView(this)
        drawingView.setBrushSize(viewModel.currentBrushSize.value ?: 10f)

        when (viewModel.orientationMode.value) {
            BoardViewModel.OrientationMode.PORTRAIT -> {
                portraitBinding?.flBoard?.addView(drawingView)
                if (DrawingApp.mirrorImage != 0) {
                    portraitBinding?.carMirror?.isVisible = true
                    portraitBinding?.imgMirror?.setImageResource(DrawingApp.mirrorImage)
                } else {
                    portraitBinding?.carMirror?.isVisible = false
                }
            }

            BoardViewModel.OrientationMode.LANDSCAPE -> {
                landscapeBinding?.flBoard?.addView(drawingView)
                if (DrawingApp.mirrorImage != 0) {
                    landscapeBinding?.carMirror?.isVisible = true
                    landscapeBinding?.imgMirror?.setImageResource(DrawingApp.mirrorImage)
                } else {
                    landscapeBinding?.carMirror?.isVisible = false
                }
            }

            null -> { /* 处理null的情况 */ }
        }
    }

    private fun setupClickListeners() {
        when (viewModel.orientationMode.value) {
            BoardViewModel.OrientationMode.PORTRAIT -> setupPortraitClickListeners()
            BoardViewModel.OrientationMode.LANDSCAPE -> setupLandscapeClickListeners()
            null -> { /* 处理null的情况 */ }
        }
    }

    private fun setupPortraitClickListeners() {
        portraitBinding?.apply {
            imgPalette.setOnClickListener {
                viewModel.selectPalette()
                showColorPalette()
            }

            imgHuabi.setOnClickListener {
                viewModel.selectBrush()
                drawingView.setBrushSize(viewModel.currentBrushSize.value ?: 10f)
                post { showBrushSizeSelector() }
            }

            imgXiangpica.setOnClickListener {
                viewModel.selectEraser()
                drawingView.setEraserSize(viewModel.currentEraserSize.value ?: 20f)
                post { showEraserSizeSelector() }
            }

            imgXiazai.setOnClickListener {
                viewModel.clearSelection()
                llTool.removeAllViews()
                handleDownload()
            }

            imgWancheng.setOnClickListener {
                viewModel.clearSelection()
                llTool.removeAllViews()
                handleComplete()
            }

            imgHuitui.setOnClickListener { drawingView.undo() }
            imgQianj.setOnClickListener { drawingView.redo() }
            imgSet.setOnClickListener { showBackConfirmDialog() }
        }
    }

    private fun setupLandscapeClickListeners() {
        landscapeBinding?.apply {
            imgPalette.setOnClickListener {
                cancelHideToolsTask()
                viewModel.selectPalette()
                showColorPalette()
            }

            imgHuabi.setOnClickListener {
                cancelHideToolsTask()
                viewModel.selectBrush()
                drawingView.setBrushSize(viewModel.currentBrushSize.value ?: 10f)
                post { showBrushSizeSelector() }
            }

            imgXiangpica.setOnClickListener {
                cancelHideToolsTask()
                viewModel.selectEraser()
                drawingView.setEraserSize(viewModel.currentEraserSize.value ?: 20f)
                post { showEraserSizeSelector() }
            }

            imgXiazai.setOnClickListener {
                cancelHideToolsTask()
                viewModel.clearSelection()
                hideAllTools()
                handleDownload()
            }

            imgWancheng.setOnClickListener {
                cancelHideToolsTask()
                viewModel.clearSelection()
                hideAllTools()
                handleComplete()
            }

            imgHuitui.setOnClickListener { drawingView.undo() }
            imgQianj.setOnClickListener { drawingView.redo() }
            imgSet.setOnClickListener { showBackConfirmDialog() }
        }
    }

    private fun observeViewModel() {
        viewModel.selectedTool.observe(this) { selectedTool ->
            updateToolIcons(selectedTool)
        }

        viewModel.isToolsVisible.observe(this) { isVisible ->
            when (viewModel.orientationMode.value) {
                BoardViewModel.OrientationMode.PORTRAIT -> {
                    portraitBinding?.llTool?.isVisible = isVisible
                }
                BoardViewModel.OrientationMode.LANDSCAPE -> {
                    landscapeBinding?.llTool?.isVisible = isVisible
                }
                null -> {}
            }
        }

        viewModel.currentColor.observe(this) { color ->
            drawingView.setPaintColor(color)
        }

        viewModel.currentBrushSize.observe(this) { size ->
            if (viewModel.currentTool.value == BoardViewModel.Tool.BRUSH) {
                drawingView.setBrushSize(size)
            }
        }

        viewModel.currentEraserSize.observe(this) { size ->
            if (viewModel.currentTool.value == BoardViewModel.Tool.ERASER) {
                drawingView.setEraserSize(size)
            }
        }
    }

    private fun updateToolIcons(selectedTool: BoardViewModel.SelectedTool) {
        when (viewModel.orientationMode.value) {
            BoardViewModel.OrientationMode.PORTRAIT -> updatePortraitToolIcons(selectedTool)
            BoardViewModel.OrientationMode.LANDSCAPE -> updateLandscapeToolIcons(selectedTool)
            null -> {}
        }
    }

    private fun updatePortraitToolIcons(selectedTool: BoardViewModel.SelectedTool) {
        portraitBinding?.apply {
            imgPalette.setImageResource(R.drawable.ic_palette_2)
            imgHuabi.setImageResource(R.drawable.ic_huabi_2)
            imgXiangpica.setImageResource(R.drawable.ic_xiangpica_2)

            when (selectedTool) {
                BoardViewModel.SelectedTool.PALETTE ->
                    imgPalette.setImageResource(R.drawable.ic_palette_1)
                BoardViewModel.SelectedTool.BRUSH ->
                    imgHuabi.setImageResource(R.drawable.ic_huabi_1)
                BoardViewModel.SelectedTool.ERASER ->
                    imgXiangpica.setImageResource(R.drawable.ic_xiangpica_1)
                BoardViewModel.SelectedTool.NONE -> { /* 所有都是未选中状态 */ }
            }
        }
    }

    private fun updateLandscapeToolIcons(selectedTool: BoardViewModel.SelectedTool) {
        landscapeBinding?.apply {
            imgPalette.setImageResource(R.drawable.ic_palette_2)
            imgHuabi.setImageResource(R.drawable.ic_huabi_2)
            imgXiangpica.setImageResource(R.drawable.ic_xiangpica_2)

            when (selectedTool) {
                BoardViewModel.SelectedTool.PALETTE ->
                    imgPalette.setImageResource(R.drawable.ic_palette_1)
                BoardViewModel.SelectedTool.BRUSH ->
                    imgHuabi.setImageResource(R.drawable.ic_huabi_1)
                BoardViewModel.SelectedTool.ERASER ->
                    imgXiangpica.setImageResource(R.drawable.ic_xiangpica_1)
                BoardViewModel.SelectedTool.NONE -> { /* 所有都是未选中状态 */ }
            }
        }
    }

    private fun showColorPalette() {
        when (viewModel.orientationMode.value) {
            BoardViewModel.OrientationMode.PORTRAIT -> showPortraitColorPalette()
            BoardViewModel.OrientationMode.LANDSCAPE -> showLandscapeColorPalette()
            null -> {}
        }
    }

    private fun showPortraitColorPalette() {
        portraitBinding?.llTool?.removeAllViews()

        val mainContainer = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        val firstRow = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val secondRow = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 8.dpToPx()
            }
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        viewModel.colorPalette.forEachIndexed { index, color ->
            val colorView = View(this).apply {
                val size = 24.dpToPx()
                layoutParams = LinearLayout.LayoutParams(size, size).apply {
                    setMargins(6.dpToPx(), 6.dpToPx(), 6.dpToPx(), 6.dpToPx())
                }
                background = createCircleDrawable(color)
                setOnClickListener {
                    viewModel.selectColor(color)
                    portraitBinding?.llTool?.removeAllViews()
                }
            }

            if (index < 9) {
                firstRow.addView(colorView)
            } else {
                secondRow.addView(colorView)
            }
        }

        mainContainer.addView(firstRow)
        mainContainer.addView(secondRow)
        portraitBinding?.llTool?.addView(mainContainer)
    }

    private fun showLandscapeColorPalette() {
        hideAllTools()
        landscapeBinding?.apply {
            llTool.visibility = View.VISIBLE
            svColorPalette.visibility = View.VISIBLE
            llColorContainer.removeAllViews()

            viewModel.colorPalette.forEach { color ->
                val colorView = View(this@BoardActivity).apply {
                    val size = 22.dpToPx()
                    layoutParams = LinearLayout.LayoutParams(size, size).apply {
                        setMargins(0, 3.dpToPx(), 0, 3.dpToPx())
                        gravity = Gravity.CENTER_HORIZONTAL
                    }
                    background = createCircleDrawable(color)
                    setOnClickListener {
                        cancelHideToolsTask()
                        viewModel.selectColor(color)
                        hideAllTools()
                    }
                }
                llColorContainer.addView(colorView)
            }
        }
    }

    private fun showBrushSizeSelector() {
        when (viewModel.orientationMode.value) {
            BoardViewModel.OrientationMode.PORTRAIT -> showPortraitBrushSizeSelector()
            BoardViewModel.OrientationMode.LANDSCAPE -> showLandscapeBrushSizeSelector()
            null -> {}
        }
    }

    private fun showPortraitBrushSizeSelector() {
        portraitBinding?.llTool?.removeAllViews()

        val seekBar = SeekBar(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(32.dpToPx(), 16.dpToPx(), 32.dpToPx(), 16.dpToPx())
            }
            max = 50
            progress = (viewModel.currentBrushSize.value?.toInt() ?: 10)

            progressDrawable.setColorFilter(
                Color.parseColor("#F9AF37"),
                PorterDuff.Mode.SRC_IN
            )

            background.setColorFilter(
                Color.parseColor("#FFF3DE"),
                PorterDuff.Mode.SRC_IN
            )

            isIndeterminate = false

            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) {
                        viewModel.setBrushSize((progress + 1).toFloat())
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                    portraitBinding?.llTool?.removeAllViews()
                }
            })
        }

        portraitBinding?.llTool?.addView(seekBar)
    }

    private fun showLandscapeBrushSizeSelector() {
        hideAllTools()
        landscapeBinding?.llTool?.visibility = View.VISIBLE

        verticalBrushSeekBar = VerticalSeekBar(this).apply {
            setMin(1)
            setMax(50)
            setProgress((viewModel.currentBrushSize.value?.toInt() ?: 10))
            setOnSeekBarChangeListener(object : VerticalSeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: VerticalSeekBar, progress: Int, fromUser: Boolean) {
                    if (fromUser) {
                        viewModel.setBrushSize(progress.toFloat())
                    }
                }

                override fun onStartTrackingTouch(seekBar: VerticalSeekBar) {
                    cancelHideToolsTask()
                }

                override fun onStopTrackingTouch(seekBar: VerticalSeekBar) {
                    cancelHideToolsTask()
                    hideToolsRunnable = Runnable {
                        hideAllTools()
                        hideToolsRunnable = null
                    }
                    landscapeBinding?.root?.postDelayed(hideToolsRunnable!!, 1500)
                }
            })
        }

        landscapeBinding?.llTool?.addView(verticalBrushSeekBar, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.MATCH_PARENT
        ))
    }

    private fun showEraserSizeSelector() {
        when (viewModel.orientationMode.value) {
            BoardViewModel.OrientationMode.PORTRAIT -> showPortraitEraserSizeSelector()
            BoardViewModel.OrientationMode.LANDSCAPE -> showLandscapeEraserSizeSelector()
            null -> {}
        }
    }

    private fun showPortraitEraserSizeSelector() {

        portraitBinding?.llTool?.removeAllViews()

        val seekBar = SeekBar(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(32.dpToPx(), 16.dpToPx(), 32.dpToPx(), 16.dpToPx())
            }
            max = 50
            progress = (viewModel.currentEraserSize.value?.toInt() ?: 10)

            progressDrawable.setColorFilter(
                Color.parseColor("#F9AF37"),
                PorterDuff.Mode.SRC_IN
            )

            background.setColorFilter(
                Color.parseColor("#FFF3DE"),
                PorterDuff.Mode.SRC_IN
            )

            isIndeterminate = false

            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) {
                        viewModel.setEraserSize((progress + 1).toFloat())
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                    portraitBinding?.llTool?.removeAllViews()
                }
            })
        }



        portraitBinding?.llTool?.addView(seekBar)
    }

    private fun showLandscapeEraserSizeSelector() {
        hideAllTools()
        landscapeBinding?.llTool?.visibility = View.VISIBLE

        verticalEraserSeekBar = VerticalSeekBar(this).apply {
            setMin(5)
            setMax(100)
            setProgress((viewModel.currentEraserSize.value?.toInt() ?: 20))
            setOnSeekBarChangeListener(object : VerticalSeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: VerticalSeekBar, progress: Int, fromUser: Boolean) {
                    if (fromUser) {
                        viewModel.setEraserSize(progress.toFloat())
                    }
                }

                override fun onStartTrackingTouch(seekBar: VerticalSeekBar) {
                    cancelHideToolsTask()
                }

                override fun onStopTrackingTouch(seekBar: VerticalSeekBar) {
                    cancelHideToolsTask()
                    hideToolsRunnable = Runnable {
                        hideAllTools()
                        hideToolsRunnable = null
                    }
                    landscapeBinding?.root?.postDelayed(hideToolsRunnable!!, 1500)
                }
            })
        }

        landscapeBinding?.llTool?.addView(verticalEraserSeekBar, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.MATCH_PARENT
        ))
    }

    private fun cancelHideToolsTask() {
        hideToolsRunnable?.let {
            when (viewModel.orientationMode.value) {
                BoardViewModel.OrientationMode.LANDSCAPE -> {
                    landscapeBinding?.root?.removeCallbacks(it)
                }
                else -> {}
            }
            hideToolsRunnable = null
        }
    }

    private fun hideAllTools() {
        landscapeBinding?.apply {
            llTool.visibility = View.GONE
            svColorPalette.visibility = View.GONE
        }
        verticalBrushSeekBar = null
        verticalEraserSeekBar = null
    }

    private fun handleDownload() {
        if (drawingView.hasDrawnContent()) {
            checkPermissionAndSave()
        } else {
            Toast.makeText(this, "Please draw something before saving", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleComplete() {
        if (drawingView.hasDrawnContent()) {
            lifecycleScope.launch {
                saveDrawingPermanently()
            }
        } else {
            Toast.makeText(this, "Please draw something before saving", Toast.LENGTH_SHORT).show()
        }
    }

    private fun post(action: () -> Unit) {
        when (viewModel.orientationMode.value) {
            BoardViewModel.OrientationMode.PORTRAIT -> portraitBinding?.root?.post(action)
            BoardViewModel.OrientationMode.LANDSCAPE -> landscapeBinding?.root?.post(action)
            null -> {}
        }
    }

    private fun createCircleDrawable(color: Int): Drawable {
        return object : Drawable() {
            override fun draw(canvas: Canvas) {
                val paint = Paint().apply {
                    this.color = color
                    isAntiAlias = true
                }
                val strokePaint = Paint().apply {
                    this.color = Color.GRAY
                    isAntiAlias = true
                    style = Paint.Style.STROKE
                    strokeWidth = 2f
                }
                val bounds = getBounds()
                val radius = minOf(bounds.width(), bounds.height()) / 2f - 1f
                val centerX = bounds.centerX().toFloat()
                val centerY = bounds.centerY().toFloat()

                canvas.drawCircle(centerX, centerY, radius, paint)
                canvas.drawCircle(centerX, centerY, radius, strokePaint)
            }

            override fun setAlpha(alpha: Int) {}
            override fun setColorFilter(colorFilter: ColorFilter?) {}
            override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
        }
    }

    private fun checkPermissionAndSave() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveDrawingToGallery()
        } else {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED -> {
                    saveDrawingToGallery()
                }
                ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) -> {
                    showPermissionRationaleDialog()
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                }
            }
        }
    }

    private fun saveDrawingToGallery() {
        try {
            val bitmap = drawingView.getBitmap()
            val filename = "drawing_${
                SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            }.png"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
                }

                val uri = contentResolver.insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    contentValues
                )
                uri?.let {
                    contentResolver.openOutputStream(it)?.use { outputStream ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                    }
                    Toast.makeText(this, "The painting has been saved to the album", Toast.LENGTH_SHORT).show()
                }
            } else {
                val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                val file = File(picturesDir, filename)
                FileOutputStream(file).use { outputStream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                }

                val mediaScanIntent = Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
                mediaScanIntent.data = Uri.fromFile(file)
                sendBroadcast(mediaScanIntent)

                Toast.makeText(this, "The painting has been saved to the album", Toast.LENGTH_SHORT).show()
            }
        } catch (e: IOException) {
            Toast.makeText(this, "Save failed：${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private suspend fun saveDrawingPermanently() {
        try {
            val bitmap = drawingView.getBitmap()
            val historyManager = DrawingHistoryManager(this)
            historyManager.saveDrawingAsync(bitmap)
            finish()
        } catch (e: IOException) {
            Toast.makeText(this, "Save failed：${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showPermissionRationaleDialog() {
        AlertDialog.Builder(this)
            .setTitle("Storage permissions are required")
            .setMessage("In order to save your drawings to an album, you need to save permissions")
            .setPositiveButton("authorization") { _, _ ->
                requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showPermissionDeniedDialog() {
        AlertDialog.Builder(this)
            .setTitle("Permission denied")
            .setMessage("Unable to save a drawing to an album. You can manually enable storage permissions in the settings.")
            .setPositiveButton("Go to Settings") { _, _ ->
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                }
                settingsLauncher.launch(intent)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showBackConfirmDialog() {
        if (drawingView.hasDrawnContent()) {
            AlertDialog.Builder(this)
                .setTitle("Tip")
                .setMessage("Save your artwork before exiting?")
                .setPositiveButton("Save and Exit") { _, _ ->
                    if (drawingView.hasDrawnContent()) {
                        lifecycleScope.launch {
                            saveDrawingPermanently()
                        }
                    } else {
                        finish()
                    }
                }
                .setNegativeButton("Exit without saving") { _, _ ->
                    finish()
                }
                .setNeutralButton("Cancel", null)
                .show()
        } else {
            finish()
        }
    }

    private fun Int.dpToPx(): Int {
        return (this * resources.displayMetrics.density).toInt()
    }

    override fun onDestroy() {
        super.onDestroy()
        cancelHideToolsTask()
    }
}