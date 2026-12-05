/**
 * Ported to modern Kotlin + AndroidX
 * Original Copyright (C) 2015-2018 Sebastian Kappes / Jonas Lochmann
 * GPLv3
 */
package com.redirectapps.tvkill

import android.content.Context
import android.hardware.ConsumerIrManager

class Transmitter(private val frequency: Int, private val pattern: IntArray) {
    fun transmit(context: Context) {
        val ir = context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
        ir?.transmit(frequency, pattern)
    }
}
