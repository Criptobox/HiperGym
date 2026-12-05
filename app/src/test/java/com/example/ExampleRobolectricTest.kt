package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appName_isHiperGym() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("HiperGym", appName)
    }

    @Test
    fun mainFlow_opensWithoutLoginAndNavigatesTabs() {
        composeRule.onNodeWithText("HiperGym").assertIsDisplayed()
        composeRule.onNodeWithTag("hero_quick_start_button").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_exercises").performClick()
        composeRule.onNodeWithText("Biblioteca Animada").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_progress").performClick()
        composeRule.onNodeWithText("Tu Progreso Local").assertIsDisplayed()
    }
}
