package io.github.tgbox.karoleser.scanner

import org.junit.Assert.assertEquals
import org.junit.Test

class SampleSizeTest {

    @Test
    fun onlyVeryLargeImages_areScaledDown() {
        assertEquals(1, sampleSizeFor(-1))
        assertEquals(1, sampleSizeFor(4096))
        assertEquals(2, sampleSizeFor(4097))
        assertEquals(4, sampleSizeFor(16_000))
    }
}
