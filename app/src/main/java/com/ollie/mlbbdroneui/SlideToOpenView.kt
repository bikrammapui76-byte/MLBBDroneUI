package com.ollie.mlbbdroneui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class SlideToOpenView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#140E2A"); style = Paint.Style.FILL
    }
    private val handlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7B2FF7"); style = Paint.Style.FILL
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D8C8FF"); textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    }

    private var handleX = 0f
    private var dragging = false
    private var completed = false
    var onSlideComplete: (() -> Unit)? = null

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        handleX = paddingLeft + h / 2f
        textPaint.textSize = h * 0.22f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat(); val r = h / 2f
        canvas.drawRoundRect(RectF(4f, 4f, w - 4f, h - 4f), r, r, trackPaint)
        if (!dragging && !completed) {
            val ty = h / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText("Slide to Open Mobile Legends", w / 2f + 8f, ty, textPaint)
        }
        canvas.drawCircle(handleX, h / 2f, r - 10f, handlePaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val h = height.toFloat(); val r = h / 2f
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> if (event.x <= handleX + r) { dragging = true; invalidate(); return true }
            MotionEvent.ACTION_MOVE -> if (dragging) {
                handleX = event.x.coerceIn(paddingLeft + r, width - r - 6f)
                invalidate()
                if (handleX >= width - r - 10f) {
                    completed = true; invalidate(); onSlideComplete?.invoke(); post { reset() }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> if (dragging) { dragging = false; reset() }
        }
        return true
    }

    private fun reset() {
        handleX = paddingLeft + height / 2f; dragging = false; completed = false; invalidate()
    }
}
