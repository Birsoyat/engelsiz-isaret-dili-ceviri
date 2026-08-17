package com.linguscribe.app.ml

import kotlin.math.sqrt

/**
 * Normalizes 21 MediaPipe hand landmark points (63 floats):
 * 1. Shifts wrist (point 0) to origin (0, 0, 0).
 * 2. Divides all coordinates by the max Euclidean distance from wrist.
 */
object LandmarkNormalizer {
    const val NUM_LANDMARKS = 21
    const val COORDS_PER_LANDMARK = 3
    const val FEATURE_DIM = NUM_LANDMARKS * COORDS_PER_LANDMARK // 63

    fun normalize(rawLandmarks: FloatArray): FloatArray {
        require(rawLandmarks.size == FEATURE_DIM) {
            "Expected $FEATURE_DIM landmark floats, got ${rawLandmarks.size}"
        }

        val wristX = rawLandmarks[0]
        val wristY = rawLandmarks[1]
        val wristZ = rawLandmarks[2]

        val shifted = FloatArray(FEATURE_DIM)
        var maxDist = 0.0f

        for (i in 0 until NUM_LANDMARKS) {
            val idx = i * COORDS_PER_LANDMARK
            val x = rawLandmarks[idx] - wristX
            val y = rawLandmarks[idx + 1] - wristY
            val z = rawLandmarks[idx + 2] - wristZ

            shifted[idx] = x
            shifted[idx + 1] = y
            shifted[idx + 2] = z

            val dist = sqrt(x * x + y * y + z * z)
            if (dist > maxDist) {
                maxDist = dist
            }
        }

        val scale = if (maxDist > 1e-6f) maxDist else 1.0f
        val normalized = FloatArray(FEATURE_DIM)
        for (i in 0 until FEATURE_DIM) {
            normalized[i] = shifted[i] / scale
        }

        return normalized
    }
}
