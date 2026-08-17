package com.linguscribe.app.ml

import com.google.gson.Gson
import kotlin.math.sqrt

data class CustomSignSample(
    val label: String,
    val frames: List<List<Float>> // shape: 30 x 63
)

data class CustomSignPackage(
    val version: String = "1.0",
    val author: String = "LinguScribe User",
    val signs: List<CustomSignSample>
)

class CustomSignMatcher {
    private val customSigns = mutableListOf<CustomSignSample>()
    private val gson = Gson()

    fun addCustomSign(sample: CustomSignSample) {
        customSigns.add(sample)
    }

    fun clear() {
        customSigns.clear()
    }

    fun getCustomSignsCount(): Int = customSigns.size

    /**
     * Calculates Euclidean distance between two frames (63 floats).
     */
    fun calculateFrameDistance(f1: List<Float>, f2: List<Float>): Float {
        var sum = 0.0f
        val len = minOf(f1.size, f2.size)
        for (i in 0 until len) {
            val diff = f1[i] - f2[i]
            sum += diff * diff
        }
        return sqrt(sum)
    }

    /**
     * Computes Dynamic Time Warping (DTW) distance between two sequences of frames.
     */
    fun computeDtwDistance(seq1: List<List<Float>>, seq2: List<List<Float>>): Float {
        val n = seq1.size
        val m = seq2.size
        if (n == 0 || m == 0) return Float.MAX_VALUE

        val dtw = Array(n + 1) { FloatArray(m + 1) { Float.MAX_VALUE } }
        dtw[0][0] = 0.0f

        for (i in 1..n) {
            for (j in 1..m) {
                val cost = calculateFrameDistance(seq1[i - 1], seq2[j - 1])
                val minPrev = minOf(dtw[i - 1][j], dtw[i][j - 1], dtw[i - 1][j - 1])
                dtw[i][j] = cost + minPrev
            }
        }
        return dtw[n][m] / maxOf(n, m)
    }

    /**
     * Matches input sequence against all custom signs.
     * Returns Pair(matched_label, distance) if distance <= threshold.
     */
    fun match(inputSequence: List<List<Float>>, maxDistanceThreshold: Float = 1.2f): Pair<String, Float>? {
        if (customSigns.isEmpty() || inputSequence.isEmpty()) return null

        var bestLabel: String? = null
        var minDistance = Float.MAX_VALUE

        for (sample in customSigns) {
            val dist = computeDtwDistance(inputSequence, sample.frames)
            if (dist < minDistance) {
                minDistance = dist
                bestLabel = sample.label
            }
        }

        return if (minDistance <= maxDistanceThreshold && bestLabel != null) {
            Pair(bestLabel, minDistance)
        } else {
            null
        }
    }

    /**
     * Exports stored custom signs as JSON package string for sharing.
     */
    fun exportPackageJson(): String {
        val pkg = CustomSignPackage(signs = customSigns)
        return gson.toJson(pkg)
    }

    /**
     * Imports custom sign package from JSON string.
     */
    fun importPackageJson(jsonStr: String): Int {
        return try {
            val pkg = gson.fromJson(jsonStr, CustomSignPackage::class.java)
            if (pkg?.signs != null) {
                customSigns.addAll(pkg.signs)
                pkg.signs.size
            } else {
                0
            }
        } catch (e: Exception) {
            0
        }
    }
}
