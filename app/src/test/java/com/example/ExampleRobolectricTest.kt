package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
    fun `read app name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Neon Dodge", appName)
    }

    @Test
    fun `home screen renders play button and bottom navigation`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_button").assertIsDisplayed()
        composeRule.onNodeWithTag("play_arcade_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("play_daily_challenge_button").performScrollTo().assertIsDisplayed()

        // Switch to Shop tab and verify skins render
        composeRule.onNodeWithTag("nav_tab_shop").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("buy_skin_plasma_halo").assertIsDisplayed()
    }
}
