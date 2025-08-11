package com.pretend.yu.number.drawingboard.draw

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode

interface DrawingTool {
    fun configurePaint(paint: Paint)
    fun getToolType(): String
}

class BrushTool(private val color: Int, private val size: Float) : DrawingTool {
    override fun configurePaint(paint: Paint) {
        paint.apply {
            color = this@BrushTool.color
            strokeWidth = size
            xfermode = null
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }
    }

    override fun getToolType(): String = "BRUSH"
}

class EraserTool(private val size: Float) : DrawingTool {
    override fun configurePaint(paint: Paint) {
        paint.apply {
            strokeWidth = size
            xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }
    }

    override fun getToolType(): String = "ERASER"
}

object DrawingToolFactory {
    fun createBrush(color: Int = Color.BLACK, size: Float = 10f): DrawingTool {
        return BrushTool(color, size)
    }

    fun createEraser(size: Float = 10f): DrawingTool {
        return EraserTool(size)
    }
}

data class PathData(
    val path: Path,
    val paint: Paint,
    val toolType: String
)



data class SeekBarStyleConfig(
    val backgroundColor: Int,
    val trackColor: Int,
    val progressColor: Int,
    val thumbColor: Int,
    val thumbStrokeColor: Int,
    val cornerRadius: Float,
    val trackWidth: Float,
    val thumbRadius: Float,
    val thumbStrokeWidth: Float
)

object SeekBarStyleFactory {
    fun createDefaultStyle(): SeekBarStyleConfig {
        return SeekBarStyleConfig(
            backgroundColor = Color.WHITE,
            trackColor = Color.parseColor("#FFF3DE"),
            progressColor = Color.parseColor("#F9AF37"),
            thumbColor = Color.parseColor("#F9AF37"),
            thumbStrokeColor = Color.WHITE,
            cornerRadius = 8f,
            trackWidth = 8f,
            thumbRadius = 24f,
            thumbStrokeWidth = 3f
        )
    }

    fun createCustomStyle(
        backgroundColor: Int = Color.WHITE,
        trackColor: Int = Color.parseColor("#FFF3DE"),
        progressColor: Int = Color.parseColor("#F9AF37"),
        thumbColor: Int = Color.parseColor("#F9AF37"),
        thumbStrokeColor: Int = Color.WHITE,
        cornerRadius: Float = 8f,
        trackWidth: Float = 8f,
        thumbRadius: Float = 24f,
        thumbStrokeWidth: Float = 3f
    ): SeekBarStyleConfig {
        return SeekBarStyleConfig(
            backgroundColor, trackColor, progressColor, thumbColor,
            thumbStrokeColor, cornerRadius, trackWidth, thumbRadius, thumbStrokeWidth
        )
    }
}

object PaintFactory {
    fun createTrackPaint(config: SeekBarStyleConfig): Paint {
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = config.trackColor
            strokeWidth = config.trackWidth
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
    }

    fun createProgressPaint(config: SeekBarStyleConfig): Paint {
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = config.progressColor
            strokeWidth = config.trackWidth
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
    }

    fun createThumbPaint(config: SeekBarStyleConfig): Paint {
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = config.thumbColor
            style = Paint.Style.FILL
        }
    }

    fun createThumbStrokePaint(config: SeekBarStyleConfig): Paint {
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = config.thumbStrokeColor
            style = Paint.Style.STROKE
            strokeWidth = config.thumbStrokeWidth
        }
    }

    fun createBackgroundPaint(config: SeekBarStyleConfig): Paint {
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = config.backgroundColor
            style = Paint.Style.FILL
        }
    }
}


