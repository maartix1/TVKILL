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

        private fun convert(irData: IntArray, frequency: Int): IntArray {
            var convert = 0
            if (Build.VERSION.SDK_INT >= 21 || Build.MANUFACTURER.equals("HTC", ignoreCase = true)) {
                convert = 1
            } else if (Build.MANUFACTURER.equals("SAMSUNG", ignoreCase = true)) {
                val lastIdx = Build.VERSION.RELEASE.lastIndexOf(".")
                val versionMr = try {
                    Build.VERSION.RELEASE.substring(lastIdx + 1).toInt()
                } catch (e: Exception) { 3 }
                convert = if (versionMr < 3) 0 else 2
            }
            if (convert != 0) {
                for (i in irData.indices) {
                    when (convert) {
                        1 -> irData[i] = irData[i] * (1_000_000 / frequency)
                        2 -> irData[i] = kotlin.math.ceil(irData[i] * 26.27272727272727).toInt()
                    }
                }
            }
            return irData
        }
    }
}
