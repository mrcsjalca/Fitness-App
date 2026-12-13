package org.insbaixcamp.fitnessappb

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.insbaixcamp.fitnessappb.data.SharedPreferencesManager

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */

@RunWith(AndroidJUnit4::class)
class PreferencesIntegrationTest {
    @Test
    fun guardarIRecuperarPes() {
        val context = InstrumentationRegistry
            .getInstrumentation().targetContext
        val manager = SharedPreferencesManager.getInstance(context)
        val clau = "test_pes_${java.util.UUID.randomUUID()}"
        try {
            manager.putFloat(clau, 72.5f)
            assertEquals(72.5f, manager.getFloat(clau), 0.001f)
        } finally {
            context.getSharedPreferences("fitness_app_prefs", 0)
                .edit().remove(clau).commit()
        }
    }
}