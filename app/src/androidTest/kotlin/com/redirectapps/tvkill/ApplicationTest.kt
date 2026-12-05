package com.redirectapps.tvkill

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import android.content.Context

@RunWith(AndroidJUnit4::class)
class ApplicationTest {
    @Test
    fun applicationContextUsesExpectedPackageName() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("com.redirectapps.tvkill", context.packageName)
    }
}
