package com.example.actainfraccion
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
class SignaturePadView(context: Context, attrs: AttributeSet?) : View(context, attrs) {
    private var paint: Paint = Paint()
    private var path: Path = Path()
    private var bitmap: Bitmap? = null
    private var canvasBitmap: Canvas? = null
    init {
        paint.color = Color.BLACK
        paint.isAntiAlias = true
        paint.strokeWidth = 6f
        paint.style = Paint.Style.STROKE
        paint.strokeJoin = Paint.Join.ROUND
    }
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        canvasBitmap = Canvas(bitmap!!)
    }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawBitmap(bitmap!!, 0f, 0f, null)
        canvas.drawPath(path, paint)
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x
        val y = event.y
        when (event.action) {
            MotionEvent.ACTION_DOWN -> path.moveTo(x, y)
            MotionEvent.ACTION_MOVE -> path.lineTo(x, y)
            MotionEvent.ACTION_UP -> {
                canvasBitmap?.drawPath(path, paint)
                path.reset()
            }
        }
        invalidate()
        return true
    }
    fun clear() {
        bitmap?.eraseColor(Color.TRANSPARENT)
        invalidate()
    }
    fun getSignatureBitmap(): Bitmap? { return bitmap }
}
