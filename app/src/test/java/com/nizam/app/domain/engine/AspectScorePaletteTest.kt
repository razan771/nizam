package com.nizam.app.domain.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class AspectScorePaletteTest {
    @Test
    fun `maps score bands to the required colors`() {
        assertEquals(AspectScoreBand.LOW, AspectScorePalette.band(1))
        assertEquals(AspectScoreBand.LOW, AspectScorePalette.band(3))
        assertEquals(AspectScoreBand.NEEDS_CARE, AspectScorePalette.band(4))
        assertEquals(AspectScoreBand.NEEDS_CARE, AspectScorePalette.band(5))
        assertEquals(AspectScoreBand.IMPROVING, AspectScorePalette.band(6))
        assertEquals(AspectScoreBand.IMPROVING, AspectScorePalette.band(7))
        assertEquals(AspectScoreBand.BALANCED, AspectScorePalette.band(8))
        assertEquals(AspectScoreBand.BALANCED, AspectScorePalette.band(10))
    }
}
