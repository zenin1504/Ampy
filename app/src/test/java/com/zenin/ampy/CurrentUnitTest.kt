package com.zenin.ampy

import com.zenin.ampy.data.util.currentFactor
import com.zenin.ampy.data.util.isMicroamps
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CurrentUnitTest {
    @Test
    fun `only impossible mA values count as microamps`() {
        assertTrue(isMicroamps(1_250_000))
        assertTrue(isMicroamps(-450_000))
        assertFalse(isMicroamps(12_000)) // 120 W charging on a phone that reports mA
        assertFalse(isMicroamps(0))
        assertFalse(isMicroamps(Int.MIN_VALUE)) // "not supported"
    }

    @Test
    fun `automatic follows the detected unit and a chosen multiplier wins`() {
        assertEquals(1250.0, 1_250_000 * currentFactor(0, multiply = true, microamps = true), 1e-6)
        assertEquals(1250.0, 1250 * currentFactor(0, multiply = false, microamps = false), 1e-6)
        assertEquals(100.0, currentFactor(2, multiply = true, microamps = true), 1e-6)
        assertEquals(0.001, currentFactor(3, multiply = false, microamps = true), 1e-9)
    }
}
