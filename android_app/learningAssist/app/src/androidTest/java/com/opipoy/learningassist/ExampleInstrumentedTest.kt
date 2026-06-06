package com.opipoy.learningassist

import android.content.Context
import android.util.Log
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.util.fastJoinToString
import androidx.lifecycle.AndroidViewModel
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.opipoy.learningassist.logic.ai.GeminiModel
import com.opipoy.learningassist.logic.ai.ChatGemini
import kotlinx.coroutines.runBlocking

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.opipoy.learningassist", appContext.packageName)
    }
}
@RunWith(AndroidJUnit4::class)
class test {
    @Test
    fun main() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val b = ChatGemini(context)

        runBlocking {
            b.getApiKey()
        }
        Log.d("chat", b.sendMessage("whats the most tasty fruit? scientificly?"))
        Log.d("chat", b.sendMessage("what did i say before?? and how EXSACTLY did you reply"))
    }
}
