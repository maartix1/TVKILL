package com.redirectapps.tvkill

import org.junit.Assert.assertArrayEquals
import org.junit.Test

class PatternTest {
    @Test
    fun api21AndNewerConvertsMicrosecondsToCarrierCycles() {
        val input = intArrayOf(2, 4, 6)

        val result = Pattern.convertForPlatform(
            input.copyOf(),
            frequency = 40_000,
            sdkInt = 21,
            manufacturer = "Google",
            release = "5.0"
        )

        assertArrayEquals(intArrayOf(50, 100, 150), result)
    }

    @Test
    fun samsungBeforeMaintenanceReleaseThreeKeepsOriginalTimings() {
        val input = intArrayOf(10, 20)

        val result = Pattern.convertForPlatform(
            input.copyOf(),
            frequency = 38_000,
            sdkInt = 19,
            manufacturer = "Samsung",
            release = "4.2.2"
        )

        assertArrayEquals(input, result)
    }

    @Test
    fun samsungMaintenanceReleaseThreeUsesSamsungConversion() {
        val result = Pattern.convertForPlatform(
            intArrayOf(10, 20),
            frequency = 38_000,
            sdkInt = 19,
            manufacturer = "Samsung",
            release = "4.2.3"
        )

        assertArrayEquals(intArrayOf(263, 526), result)
    }

    @Test
    fun unknownLegacyManufacturerKeepsOriginalTimings() {
        val input = intArrayOf(12, 24)

        val result = Pattern.convertForPlatform(
            input.copyOf(),
            frequency = 38_000,
            sdkInt = 19,
            manufacturer = "Google",
            release = "4.4.4"
        )

        assertArrayEquals(input, result)
    }
}
