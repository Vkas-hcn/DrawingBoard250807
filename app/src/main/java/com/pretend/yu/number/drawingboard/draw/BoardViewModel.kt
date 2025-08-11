package com.pretend.yu.number.drawingboard.draw

import android.graphics.Color
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class BoardViewModel : ViewModel() {

    enum class Tool {
        BRUSH, ERASER
    }

    enum class SelectedTool {
        PALETTE, BRUSH, ERASER, NONE
    }

    enum class OrientationMode {
        PORTRAIT, LANDSCAPE
    }

    // 当前工具状态
    private val _currentTool = MutableLiveData<Tool>().apply { value = Tool.BRUSH }
    val currentTool: LiveData<Tool> = _currentTool

    private val _selectedTool = MutableLiveData<SelectedTool>().apply { value = SelectedTool.BRUSH }
    val selectedTool: LiveData<SelectedTool> = _selectedTool

    private val _currentColor = MutableLiveData<Int>().apply { value = Color.BLACK }
    val currentColor: LiveData<Int> = _currentColor

    private val _currentBrushSize = MutableLiveData<Float>().apply { value = 10f }
    val currentBrushSize: LiveData<Float> = _currentBrushSize

    private val _currentEraserSize = MutableLiveData<Float>().apply { value = 20f }
    val currentEraserSize: LiveData<Float> = _currentEraserSize

    private val _isToolsVisible = MutableLiveData<Boolean>().apply { value = false }
    val isToolsVisible: LiveData<Boolean> = _isToolsVisible

    private val _orientationMode = MutableLiveData<OrientationMode>()
    val orientationMode: LiveData<OrientationMode> = _orientationMode

    val colorPalette = listOf(
        Color.BLACK, Color.RED, Color.BLUE, Color.GREEN,
        Color.YELLOW, Color.MAGENTA, Color.CYAN, Color.GRAY,
        Color.WHITE, Color.parseColor("#4A90E2"),
        Color.parseColor("#FF5733"), Color.parseColor("#8E44AD"),
        Color.parseColor("#2ECC71"), Color.parseColor("#F1C40F"),
        Color.parseColor("#E74C3C"), Color.parseColor("#3498DB"),
        Color.parseColor("#95A5A6"), Color.parseColor("#16A085")
    )

    fun setOrientationMode(mode: OrientationMode) {
        _orientationMode.value = mode
    }

    fun selectPalette() {
        _selectedTool.value = SelectedTool.PALETTE
        _isToolsVisible.value = true
    }

    fun selectBrush() {
        _currentTool.value = Tool.BRUSH
        _selectedTool.value = SelectedTool.BRUSH
        _isToolsVisible.value = true
    }

    fun selectEraser() {
        _currentTool.value = Tool.ERASER
        _selectedTool.value = SelectedTool.ERASER
        _isToolsVisible.value = true
    }

    fun selectColor(color: Int) {
        _currentColor.value = color
        _currentTool.value = Tool.BRUSH
        _selectedTool.value = SelectedTool.BRUSH

        if (_orientationMode.value == OrientationMode.PORTRAIT) {
            hideTools()
        }
    }

    fun setBrushSize(size: Float) {
        _currentBrushSize.value = size
    }

    fun setEraserSize(size: Float) {
        _currentEraserSize.value = size
    }

    fun hideTools() {
        _selectedTool.value = SelectedTool.NONE
        _isToolsVisible.value = false
    }

    fun clearSelection() {
        _selectedTool.value = SelectedTool.NONE
    }

}