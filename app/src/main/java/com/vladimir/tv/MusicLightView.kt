package com.vladimir.tv

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.SystemClock
import android.view.View
import androidx.media3.common.C
import androidx.media3.exoplayer.audio.TeeAudioProcessor
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.sqrt

internal object MusicLevelMath {
    fun rms(buffer: ByteBuffer, floatPcm: Boolean): Float {
        val samples = buffer.duplicate().order(ByteOrder.nativeOrder())
        val bytes = if (floatPcm) 4 else 2
        val count = samples.remaining() / bytes
        if (count == 0) return 0f
        val start = samples.position()
        val stride = (count / 512).coerceAtLeast(1)
        var sum = 0.0
        var n = 0
        for (i in 0 until count step stride) {
            val value = if (floatPcm) samples.getFloat(start + i * bytes)
                else samples.getShort(start + i * bytes) / 32768f
            if (value.isFinite()) {
                val v = value.coerceIn(-1f, 1f).toDouble()
                sum += v * v
                n++
            }
        }
        return if (n == 0) 0f else sqrt(sum / n).toFloat().coerceIn(0f, 1f)
    }
}

/** Receives a read-only copy of decoded playback samples; no microphone, storage or network output. */
internal class MusicLevelSink : TeeAudioProcessor.AudioBufferSink {
    @Volatile var enabled = false
    @Volatile private var level = 0f
    @Volatile private var updatedAt = 0L
    private var encoding = C.ENCODING_INVALID

    override fun flush(sampleRateHz: Int, channelCount: Int, encoding: Int) {
        this.encoding = encoding
        reset()
    }

    override fun handleBuffer(buffer: ByteBuffer) {
        if (!enabled) return
        if (encoding != C.ENCODING_PCM_16BIT && encoding != C.ENCODING_PCM_FLOAT) return
        val value = MusicLevelMath.rms(buffer, encoding == C.ENCODING_PCM_FLOAT)
        level = (value * 3.2f).coerceIn(0f, 1f)
        updatedAt = SystemClock.elapsedRealtime()
    }

    fun reset() { level = 0f; updatedAt = 0L }

    fun current(): Float =
        if (enabled && SystemClock.elapsedRealtime() - updatedAt < 1000L) level else 0f
}

internal class MusicLightView(
    context: Context,
    private val source: MusicLevelSink,
    private val playing: () -> Boolean
) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val palette = intArrayOf(0xff37d8ef.toInt(), 0xff4388ff.toInt(), 0xff975bfc.toInt(),
        0xffe36eb7.toInt(), 0xffffb563.toInt())
    private var backgroundGlow: RadialGradient? = null
    private var smooth = 0f
    private val start = SystemClock.elapsedRealtime()
    init {
        isClickable = false
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        if (w > 0 && h > 0) backgroundGlow = RadialGradient(w * .5f, h * .48f, w.coerceAtLeast(h) * .68f,
            intArrayOf(0xff20223f.toInt(), 0xff08101f.toInt(), 0xff03060e.toInt()),
            floatArrayOf(0f, .55f, 1f), Shader.TileMode.CLAMP)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width <= 0 || height <= 0) return
        val active = playing()
        val target = if (active) source.current() else 0f
        smooth += (target - smooth) * if (target > smooth) .32f else .10f
        val time = (SystemClock.elapsedRealtime() - start) / 1000.0
        val w = width.toFloat()
        val h = height.toFloat()
        paint.shader = backgroundGlow
        paint.alpha = 255
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
        val bars = 32
        val span = w * .82f
        val cell = span / bars
        val left = (w - span) / 2f
        val middle = h * .56f
        for (i in 0 until bars) {
            val phase = time * 1.6 + i * .47
            val wave = (.40 + .60 * abs(sin(phase) * sin(phase * .43 + i * .13))).toFloat()
            val envelope = 1f - .4f * abs(i - (bars - 1) / 2f) / (bars / 2f)
            val extent = h * (.012f + .30f * smooth * wave * envelope)
            val x = left + i * cell + cell * .17f
            val bx = x + cell * .66f
            val color = palette[i * palette.size / bars]
            paint.color = color
            paint.alpha = (22 + smooth * 35).toInt()
            canvas.drawRoundRect(x - cell * .24f, middle - extent - cell * .2f,
                bx + cell * .24f, middle + extent + cell * .2f, cell * .5f, cell * .5f, paint)
            paint.alpha = (95 + smooth * 145).toInt().coerceIn(0, 255)
            canvas.drawRoundRect(x, middle - extent, bx, middle + extent, cell * .25f, cell * .25f, paint)
            paint.alpha = (90 + smooth * 150).toInt().coerceIn(0, 255)
            canvas.drawRoundRect(x, middle - extent - cell * .12f, bx, middle - extent + cell * .12f,
                cell * .16f, cell * .16f, paint)
        }
        paint.alpha = 255
        if (isShown && (active || smooth > .005f)) postInvalidateDelayed(33L)
    }
}
