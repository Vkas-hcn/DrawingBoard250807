package com.pretend.yu.number.drawingboard.draw

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class DrawingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var drawPath = Path()
    private var drawPaint = Paint()
    private var canvasPaint = Paint(Paint.DITHER_FLAG)
    private var drawCanvas: Canvas? = null
    private var canvasBitmap: Bitmap? = null

    private val pathList = mutableListOf<PathData>()
    private val undoList = mutableListOf<PathData>()

    private var currentTool: DrawingTool = DrawingToolFactory.createBrush()
    private var isInitialized = false
    private var hasDrawnContent = false

    init {
        setupDrawing()
    }

    private fun setupDrawing() {
        drawPaint.apply {
            color = Color.BLACK
            isAntiAlias = true
            strokeWidth = 10f
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        if (isInitialized && oldw == w && oldh == h) {
            return
        }

        val oldBitmap = canvasBitmap
        canvasBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        drawCanvas = Canvas(canvasBitmap!!)
        drawCanvas?.drawColor(Color.WHITE)

        if (oldBitmap != null && isInitialized) {
            drawCanvas?.drawBitmap(oldBitmap, 0f, 0f, null)
            oldBitmap.recycle()
        } else {
            redrawCanvas()
        }

        isInitialized = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvasBitmap?.let { bitmap ->
            canvas.drawBitmap(bitmap, 0f, 0f, canvasPaint)
        }

        val displayPaint = Paint(drawPaint).apply {
            if (currentTool.getToolType() == "ERASER") {
                color = Color.WHITE
                xfermode = null
            }
        }

        canvas.drawPath(drawPath, displayPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val touchX = event.x
        val touchY = event.y

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                drawPath.moveTo(touchX, touchY)
            }
            MotionEvent.ACTION_MOVE -> {
                drawPath.lineTo(touchX, touchY)
            }
            MotionEvent.ACTION_UP -> {
                val newPaint = Paint(drawPaint)
                currentTool.configurePaint(newPaint)

                drawCanvas?.drawPath(drawPath, newPaint)
                pathList.add(PathData(Path(drawPath), newPaint, currentTool.getToolType()))
                undoList.clear()
                drawPath.reset()
                hasDrawnContent = true
            }
            else -> return false
        }

        invalidate()
        return true
    }

    fun setPaintColor(color: Int) {
        currentTool = DrawingToolFactory.createBrush(color, drawPaint.strokeWidth)
        currentTool.configurePaint(drawPaint)
    }

    fun setBrushSize(size: Float) {
        if (currentTool.getToolType() == "BRUSH") {
            val brushTool = currentTool as? BrushTool
            val color = drawPaint.color
            currentTool = DrawingToolFactory.createBrush(color, size)
        } else {
            currentTool = DrawingToolFactory.createBrush(drawPaint.color, size)
        }
        currentTool.configurePaint(drawPaint)
    }

    fun setEraserSize(size: Float) {
        currentTool = DrawingToolFactory.createEraser(size)
        currentTool.configurePaint(drawPaint)
    }

    fun undo() {
        if (pathList.isNotEmpty()) {
            undoList.add(pathList.removeAt(pathList.size - 1))
            redrawCanvas()
            updateDrawnContentStatus()
        }
    }

    fun redo() {
        if (undoList.isNotEmpty()) {
            pathList.add(undoList.removeAt(undoList.size - 1))
            redrawCanvas()
            updateDrawnContentStatus()
        }
    }

    private fun redrawCanvas() {
        canvasBitmap?.eraseColor(Color.WHITE)
        for (pathData in pathList) {
            drawCanvas?.drawPath(pathData.path, pathData.paint)
        }
        invalidate()
    }

    private fun updateDrawnContentStatus() {
        hasDrawnContent = pathList.isNotEmpty()
    }

    fun hasDrawnContent(): Boolean = hasDrawnContent

    fun clearDrawing() {
        pathList.clear()
        undoList.clear()
        hasDrawnContent = false
        redrawCanvas()
    }

    fun getBitmap(): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        draw(canvas)
        return bitmap
    }
}
