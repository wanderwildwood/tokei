package com.wanderwildwood.tokei

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NightSideTest {
    /** The same reading five times a second for a second; the last answer. */
    private fun NightSide.hold(across: Float, up: Float, from: Long): Boolean? {
        var last: Boolean? = null
        for (t in 0..1000 step 200) last = read(across, up, from + t)
        return last
    }

    @Test fun `each long edge counts once it is held up`() {
        // A still phone's accelerometer reads +9.8 along whatever points up.
        assertEquals(false, NightSide().hold(9.6f, 0.4f, 0))
        assertEquals(true, NightSide().hold(-9.6f, 0.4f, 0))
    }

    @Test fun `a knock does not turn it`() {
        val s = NightSide()
        s.hold(9.6f, 0f, 0)
        assertNull(s.read(-9.6f, 0f, 1200))
        assertNull(s.read(9.6f, 0f, 1400))
        assertEquals(false, s.hold(9.6f, 0f, 1600))
    }

    @Test fun `upright, upside down, diagonal and flat say nothing`() {
        for ((x, y) in listOf(0f to 9.8f, 0f to -9.8f, 7f to 6.9f, -7f to -6.9f, 1.5f to 0.2f)) assertNull(NightSide().hold(x, y, 0))
    }

    @Test fun `the Kompakt's axes come out as Android's`() {
        // CompactClock's readings from a Kompakt: upright x 6.2, y 0; on its side, left edge up, x 2.3, y 9.3.
        val (a, u) = NightSide.axes(6.2f, 0f, kompakt = true)
        assertNull(NightSide().hold(a, u, 0))
        val (b, v) = NightSide.axes(2.3f, 9.3f, kompakt = true)
        assertEquals(true, NightSide().hold(b, v, 0))
        assertEquals(9.3f to 2.3f, NightSide.axes(9.3f, 2.3f, kompakt = false))
    }
}
