package dev.neo.nanokvm

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Ring of dots around the power button: a wave runs through it while the PC is on, one red dot blinks while it sleeps. */
class DotRing(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    var power: Power? = null
        set(v) { field = v; invalidate() }

    override fun onDraw(c: Canvas) {
        val n = 48
        val dot = width * 0.012f
        val r = width / 2f - dot * 2
        val t = System.currentTimeMillis() % 4800 / 4800f
        for (i in 0 until n) {
            val a = 2 * PI * i / n - PI / 2
            paint.color = context.getColor(if (power == Power.ON) R.color.fg else R.color.off)
            var size = dot
            if (power == Power.ON) {
                val wave = (1 + cos(2 * PI * (i.toDouble() / n - t) * 2)).toFloat() / 2
                paint.alpha = (70 + 185 * wave).toInt()
                size = dot * (0.8f + 0.7f * wave)
            } else if (power == Power.SLEEP && i == 0) {
                paint.color = context.getColor(R.color.red)
                paint.alpha = (255 * (1 + cos(2 * PI * t * 2)) / 2).toInt()
                size = dot * 1.7f
            }
            c.drawCircle(width / 2f + r * cos(a).toFloat(), height / 2f + r * sin(a).toFloat(), size, paint)
        }
        if (power == Power.ON || power == Power.SLEEP) postInvalidateOnAnimation()
    }
}
