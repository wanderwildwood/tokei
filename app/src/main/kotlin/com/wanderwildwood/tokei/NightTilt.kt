package com.wanderwildwood.tokei

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Which long edge of the phone is up while the night clock stands on its side, so that the cable
 * can come out on either side of the bed. Upright, upside down and lying flat change nothing.
 *
 * It reads the accelerometer itself, since Android's own turning goes by axes that the Kompakt's
 * sensor does not follow. That the Kompakt's are a quarter turn round, and how, was worked out
 * for CompactClock (MIT): https://github.com/dvdaltizer/compactclock-for-kompakt
 */
class NightTilt(context: Context, private val onSide: (leftUp: Boolean) -> Unit) : SensorEventListener {
    private val sensors = context.getSystemService(SensorManager::class.java)
    private val side = NightSide()

    fun start() {
        side.reset()
        // The slowest rate there is: it runs all night.
        sensors?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            ?.let { sensors.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
    }

    fun stop() {
        sensors?.unregisterListener(this)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onSensorChanged(event: SensorEvent) {
        val (across, up) = NightSide.axes(event.values[0], event.values[1], KOMPAKT)
        side.read(across, up, event.timestamp / 1_000_000)?.let(onSide)
    }

    private companion object {
        val KOMPAKT = Build.MANUFACTURER.equals("Mudita", true) && Build.MODEL.contains("Kompakt", true)
    }
}

/** The rule on its own: when a side counts as the one that is up. */
internal class NightSide {
    private var candidate: Boolean? = null
    private var since = 0L

    fun reset() {
        candidate = null
    }

    /**
     * One reading, in m/s2: [across] is gravity's pull towards the right edge, [up] towards the top.
     * Returns the side that is up (true: the left edge) once it has been so for [HOLD_MS], so that a
     * knock on the table turns nothing; null for anything else.
     */
    fun read(across: Float, up: Float, now: Long): Boolean? {
        val lying = sqrt(across * across + up * up) < FLAT
        // Clearly on its side, well past the diagonal: between the two nothing changes.
        val leftUp = if (lying || abs(across) < abs(up) * 1.5f) null else across < 0
        if (leftUp == null || leftUp != candidate) {
            candidate = leftUp
            since = now
            return null
        }
        return leftUp.takeIf { now - since >= HOLD_MS }
    }

    companion object {
        const val HOLD_MS = 700L

        /** Less pull than this across the screen is a phone lying almost flat. */
        private const val FLAT = 2.5f

        /**
         * The sensor's x and y as the pull to the right edge and to the top, in Android's terms. On the
         * Kompakt the sensor's x runs up the phone and its y to the left edge.
         */
        fun axes(x: Float, y: Float, kompakt: Boolean): Pair<Float, Float> = if (kompakt) -y to x else x to y
    }
}
