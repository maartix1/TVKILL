/**
 * Ported to modern Kotlin + AndroidX
 * Original Copyright (C) 2015 Sebastian Kappes
 * GPLv3
 */
package com.redirectapps.tvkill

import android.content.Context
import android.os.Build
import java.util.Arrays

class Pattern(
    private val frequency: Int,
    private var pattern: IntArray,
    private var converted: Boolean = false
) {
    fun send(context: Context) {
        if (!converted) {
            pattern = convert(pattern, frequency)
            converted = true
        }
        Transmitter(frequency, pattern).transmit(context)
    }

    companion object {
        operator fun invoke(frequency: Int, pattern: IntArray) = Pattern(frequency, pattern)
        operator fun invoke(ircode: IntArray) = Pattern(ircode[0], Arrays.copyOfRange(ircode, 1, ircode.size))

        private fun convert(irData: IntArray, frequency: Int): IntArray =
            convertForPlatform(
                irData,
                frequency,
                Build.VERSION.SDK_INT,
                Build.MANUFACTURER,
                Build.VERSION.RELEASE
            )

        /**
         * Converts timing values according to the device-specific Consumer IR format.
         * Kept independent of Android Build fields so conversion rules can be unit-tested.
         */
        internal fun convertForPlatform(
            irData: IntArray,
            frequency: Int,
            sdkInt: Int,
            manufacturer: String,
            release: String
        ): IntArray {
            val conversion = when {
                sdkInt >= 21 || manufacturer.equals("HTC", ignoreCase = true) -> 1
                manufacturer.equals("SAMSUNG", ignoreCase = true) -> {
                    val maintenanceRelease = release.substringAfterLast('.', "3").toIntOrNull() ?: 3
                    if (maintenanceRelease < 3) 0 else 2
                }
                else -> 0
            }

            when (conversion) {
                1 -> {
                    val multiplier = 1_000_000 / frequency
                    for (index in irData.indices) irData[index] *= multiplier
                }
                2 -> {
                    for (index in irData.indices) {
                        irData[index] = kotlin.math.ceil(irData[index] * 26.27272727272727).toInt()
                    }
                }
            }
            return irData
        }
    }
}
