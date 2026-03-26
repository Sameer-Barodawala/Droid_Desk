package com.example.drioddesk.ui.onboarding.views

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class DrawingCanvasView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var drawPath: Path = Path()
    private var drawPaint: Paint = Paint()
    private var canvasPaint: Paint = Paint(Paint.DITHER_FLAG)
    private var drawCanvas: Canvas? = null
    private var canvasBitmap: Bitmap? = null
    private val paths = mutableListOf<Pair<Path, Paint>>()

    private var brushSize: Float = 10f
    private var brushColor: Int = Color.BLACK

    init {
        setupDrawing()
    }

    private fun setupDrawing() {
        drawPaint.color = brushColor
        drawPaint.isAntiAlias = true
        drawPaint.strokeWidth = brushSize
        drawPaint.style = Paint.Style.STROKE
        drawPaint.strokeJoin = Paint.Join.ROUND
        drawPaint.strokeCap = Paint.Cap.ROUND
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        canvasBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        drawCanvas = Canvas(canvasBitmap!!)
        drawCanvas?.drawColor(Color.WHITE)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvasBitmap?.let {
            canvas.drawBitmap(it, 0f, 0f, canvasPaint)
        }

        // Draw all saved paths
        for ((path, paint) in paths) {
            canvas.drawPath(path, paint)
        }

        // Draw current path
        canvas.drawPath(drawPath, drawPaint)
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
                // Save the path and paint
                val newPath = Path(drawPath)
                val newPaint = Paint(drawPaint)
                paths.add(Pair(newPath, newPaint))

                // Draw on canvas bitmap
                drawCanvas?.drawPath(drawPath, drawPaint)

                // Reset path
                drawPath.reset()
            }
            else -> return false
        }

        invalidate()
        return true
    }

    fun clearCanvas() {
        paths.clear()
        drawPath.reset()
        canvasBitmap?.let {
            drawCanvas = Canvas(it)
            drawCanvas?.drawColor(Color.WHITE)
        }
        invalidate()
    }

    fun setBrushSize(size: Float) {
        brushSize = size
        drawPaint.strokeWidth = brushSize
    }

    fun setBrushColor(color: Int) {
        brushColor = color
        drawPaint.color = brushColor
    }

    fun getBitmap(): Bitmap? {
        return canvasBitmap?.copy(Bitmap.Config.ARGB_8888, false)
    }

    fun isEmpty(): Boolean {
        return paths.isEmpty()
    }
}