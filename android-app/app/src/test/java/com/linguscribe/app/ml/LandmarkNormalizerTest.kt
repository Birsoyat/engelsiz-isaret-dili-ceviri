package com.linguscribe.app.ml

import org.junit.Assert.assertEquals
import org.junit.Test

class LandmarkNormalizerTest {

    @Test
    fun testNormalizeShiftAndScale() {
        val raw = FloatArray(63) { 10.0f }
        // Set index tip (point 8) to (15.0, 10.0, 10.0) -> distance = 5.0
        raw[24] = 15.0f
        raw[25] = 10.0f
        raw[26] = 10.0f

        val normalized = LandmarkNormalizer.normalize(raw)

        assertEquals(63, normalized.size)
        // Wrist (point 0) must be (0.0, 0.0, 0.0)
        assertEquals(0.0f, normalized[0], 0.001f)
        assertEquals(0.0f, normalized[1], 0.001f)
        assertEquals(0.0f, normalized[2], 0.001f)

        // Index tip normalized x = (15-10)/5.0 = 1.0
        assertEquals(1.0f, normalized[24], 0.001f)
    }
}
