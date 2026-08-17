package com.linguscribe.app.ml

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class CustomSignMatcherTest {

    private lateinit var matcher: CustomSignMatcher

    @Before
    fun setUp() {
        matcher = CustomSignMatcher()
    }

    @Test
    fun testDtwDistanceIdenticalSequenceIsZero() {
        val sampleFrames = List(30) { List(63) { 0.5f } }
        val dist = matcher.computeDtwDistance(sampleFrames, sampleFrames)
        assertEquals(0.0f, dist, 0.0001f)
    }

    @Test
    fun testMatchSuccessful() {
        val sampleFrames = List(30) { List(63) { 0.2f } }
        val customSign = CustomSignSample("Özel Selam", sampleFrames)
        matcher.addCustomSign(customSign)

        val matchResult = matcher.match(sampleFrames, maxDistanceThreshold = 1.0f)
        assertNotNull(matchResult)
        assertEquals("Özel Selam", matchResult?.first)
    }

    @Test
    fun testExportAndImportPackage() {
        val sampleFrames = List(30) { List(63) { 0.1f } }
        val customSign = CustomSignSample("Test İşaret", sampleFrames)
        matcher.addCustomSign(customSign)

        val jsonExport = matcher.exportPackageJson()
        assertTrue(jsonExport.contains("Test İşaret"))

        val newMatcher = CustomSignMatcher()
        val importedCount = newMatcher.importPackageJson(jsonExport)
        assertEquals(1, importedCount)
        assertEquals(1, newMatcher.getCustomSignsCount())
    }
}
