package com.pretend.yu.number.drawingboard.draw

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.max
import kotlin.math.min

class VerticalSeekBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var progress = 0
    private var maxProgress = 100
    private var minProgress = 1

    private val styleConfig = SeekBarStyleFactory.createDefaultStyle()

    private val backgroundPaint = PaintFactory.createBackgroundPaint(styleConfig)
    private val trackPaint = PaintFactory.createTrackPaint(styleConfig)
    private val progressPaint = PaintFactory.createProgressPaint(styleConfig)
    private val thumbPaint = PaintFactory.createThumbPaint(styleConfig)
    private val thumbStrokePaint = PaintFactory.createThumbStrokePaint(styleConfig)

    private var trackLength = 0f
    private var thumbY = 0f
    private val backgroundRect = RectF()

    interface OnSeekBarChangeListener {
        fun onProgressChanged(seekBar: VerticalSeekBar, progress: Int, fromUser: Boolean)
        fun onStartTrackingTouch(seekBar: VerticalSeekBar)
        fun onStopTrackingTouch(seekBar: VerticalSeekBar)
    }

    private var onSeekBarChangeListener: OnSeekBarChangeListener? = null

    fun setOnSeekBarChangeListener(listener: OnSeekBarChangeListener?) {
        onSeekBarChangeListener = listener
    }

    fun setProgress(progress: Int) {
        this.progress = max(minProgress, min(maxProgress, progress))
        updateThumbPosition()
        onSeekBarChangeListener?.onProgressChanged(this, this.progress, false)
        invalidate()
    }

    fun getProgress(): Int = progress

    fun setMax(max: Int) {
        this.maxProgress = max
        if (progress > max) {
            setProgress(max)
        } else {
            updateThumbPosition()
            invalidate()
        }
    }

    fun setMin(min: Int) {
        this.minProgress = min
        if (progress < min) {
            setProgress(min)
        } else {
            updateThumbPosition()
            invalidate()
        }
    }

    fun updateStyle(newConfig: SeekBarStyleConfig) {
        PaintFactory.createTrackPaint(newConfig).let {
            trackPaint.color = it.color
            trackPaint.strokeWidth = it.strokeWidth
        }
        PaintFactory.createProgressPaint(newConfig).let {
            progressPaint.color = it.color
            progressPaint.strokeWidth = it.strokeWidth
        }
        PaintFactory.createThumbPaint(newConfig).let {
            thumbPaint.color = it.color
        }
        PaintFactory.createThumbStrokePaint(newConfig).let {
            thumbStrokePaint.color = it.color
            thumbStrokePaint.strokeWidth = it.strokeWidth
        }
        PaintFactory.createBackgroundPaint(newConfig).let {
            backgroundPaint.color = it.color
        }
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        trackLength = h - paddingTop - paddingBottom - styleConfig.thumbRadius * 2
        updateThumbPosition()

        backgroundRect.set(
            0f, 0f,
            w.toFloat(), h.toFloat()
        )
    }

    private fun updateThumbPosition() {
        if (trackLength > 0) {
            val progressRatio = (progress - minProgress).toFloat() / (maxProgress - minProgress)
            thumbY = paddingTop + styleConfig.thumbRadius + trackLength * (1f - progressRatio)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawRoundRect(
            backgroundRect,
            styleConfig.cornerRadius,
            styleConfig.cornerRadius,
            backgroundPaint
        )

        val centerX = width / 2f
        val trackTop = paddingTop + styleConfig.thumbRadius
        val trackBottom = height - paddingBottom - styleConfig.thumbRadius

        canvas.drawLine(centerX, trackTop, centerX, trackBottom, trackPaint)

        canvas.drawLine(centerX, thumbY, centerX, trackBottom, progressPaint)

        canvas.drawCircle(centerX, thumbY, styleConfig.thumbRadius, thumbPaint)
        canvas.drawCircle(centerX, thumbY, styleConfig.thumbRadius, thumbStrokePaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                parent.requestDisallowInterceptTouchEvent(true)
                onSeekBarChangeListener?.onStartTrackingTouch(this)
                updateProgressFromTouch(event.y)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                updateProgressFromTouch(event.y)
                return true
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent.requestDisallowInterceptTouchEvent(false)
                onSeekBarChangeListener?.onStopTrackingTouch(this)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun updateProgressFromTouch(touchY: Float) {
        val trackTop = paddingTop + styleConfig.thumbRadius
        val trackBottom = height - paddingBottom - styleConfig.thumbRadius
        val constrainedY = max(trackTop, min(trackBottom, touchY))

        val progressRatio = 1f - (constrainedY - trackTop) / trackLength
        val newProgress = (minProgress + progressRatio * (maxProgress - minProgress)).toInt()

        if (newProgress != progress) {
            progress = newProgress
            thumbY = constrainedY
            onSeekBarChangeListener?.onProgressChanged(this, progress, true)
            invalidate()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredWidth = (styleConfig.thumbRadius * 2 + paddingLeft + paddingRight + 100).toInt()
        val desiredHeight = 300

        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)
        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        val width = when (widthMode) {
            MeasureSpec.EXACTLY -> widthSize
            MeasureSpec.AT_MOST -> min(desiredWidth, widthSize)
            else -> desiredWidth
        }

        val height = when (heightMode) {
            MeasureSpec.EXACTLY -> heightSize
            MeasureSpec.AT_MOST -> min(desiredHeight, heightSize)
            else -> desiredHeight
        }

        setMeasuredDimension(width, height)
    }
}