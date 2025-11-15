@file:Suppress("DEPRECATION")

package com.example.snowflakesk

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.AsyncTask
import android.view.View
import java.lang.ref.WeakReference
import kotlin.math.sin
import kotlin.random.Random

data class Snowflake(
    var x: Float,
    var y: Float,
    var originalX: Float,
    val velocity: Float,
    val radius: Float,
    val color: Int,
    val amplitude: Float,
    val frequency: Float
)

class Snowflakes(ctx: Context) : View(ctx) {
    private lateinit var snow: Array<Snowflake>
    private val paint = Paint()
    private var h: Int = 0
    private var w: Int = 0
    private lateinit var moveTask: MoveTask
    private val r = Random(System.currentTimeMillis())

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.rgb(0, 0, 50))

        if (::snow.isInitialized) {
            for (s in snow) {
                paint.color = s.color
                canvas.drawCircle(s.x, s.y, s.radius, paint)
            }
        }
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        h = bottom - top
        w = right - left

        if (!::snow.isInitialized) {
            snow = Array(200) {
                val startX = r.nextFloat() * w
                val shade = r.nextInt(200, 256)
                Snowflake(
                    x = startX,
                    y = r.nextFloat() * h,
                    originalX = startX,
                    velocity = 10 + 20 * r.nextFloat(),
                    radius = 10 + 15 * r.nextFloat(),
                    color = Color.rgb(shade, shade, 255),
                    amplitude = 20 + r.nextFloat() * 80,
                    frequency = 50 + r.nextFloat() * 50
                )
            }
            startAnimation()
        }
    }

    fun moveSnowflakes() {
        if (!::snow.isInitialized) return

        for (s in snow) {
            val speedFactor = (1.0f - s.y / h)
            s.y += s.velocity * speedFactor * 0.2f + 1
            s.x = (s.originalX + s.amplitude * sin(s.y / s.frequency)).toFloat()

            if (s.y > h) {
                s.y = 0f
                s.x = r.nextFloat() * w
                s.originalX = s.x
            }
        }
        postInvalidate()
    }

    private fun startAnimation() {
        if (!::moveTask.isInitialized || moveTask.status == AsyncTask.Status.FINISHED) {
            moveTask = MoveTask(this)
            moveTask.execute(20)
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        if (::moveTask.isInitialized && moveTask.status == AsyncTask.Status.RUNNING) {
            moveTask.cancel(true)
        }
    }

    private class MoveTask(view: Snowflakes) : AsyncTask<Int, Unit, Unit>() {

        private val viewReference: WeakReference<Snowflakes> = WeakReference(view)

        @Deprecated("Deprecated in Java")
        @SuppressLint("WrongThread")
        override fun doInBackground(vararg params: Int?) {
            val delay = params[0] ?: 50

            while (!isCancelled) {
                try {
                    Thread.sleep(delay.toLong())
                    viewReference.get()?.moveSnowflakes() ?: break
                } catch (_: InterruptedException) {
                    break
                }
            }
        }
    }
}