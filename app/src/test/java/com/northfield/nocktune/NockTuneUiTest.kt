package com.northfield.nocktune

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.northfield.nocktune.ui.NockTuneApp
import com.northfield.nocktune.ui.NockTuneViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NockTuneUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `cold launch displays arrow lab and allows navigation across all four stations`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = NockTuneViewModel(app)

        composeRule.setContent {
            NockTuneApp(viewModel = vm)
        }

        composeRule.onNodeWithTag("canvas_arrow_balance_beam").assertIsDisplayed()
        composeRule.onNodeWithTag("txt_foc_value").assertIsDisplayed()

        // Scroll to point weight stepper inside LazyColumn and step up
        composeRule.onNodeWithTag("screen_arrow_lab").performScrollToNode(hasTestTag("btn_point_plus"))
        composeRule.onNodeWithTag("btn_point_plus").performClick()

        // Navigate to Target Plotter, scroll to Plot Center, and plot a shot
        composeRule.onNodeWithTag("nav_target_plotter").performClick()
        composeRule.onNodeWithTag("canvas_target_face").assertIsDisplayed()
        composeRule.onNodeWithTag("screen_target_plotter").performScrollToNode(hasTestTag("btn_plot_shot"))
        composeRule.onNodeWithTag("btn_plot_shot").performClick()
        composeRule.onNodeWithTag("screen_target_plotter").performScrollToNode(hasTestTag("txt_group_shots"))
        composeRule.onNodeWithTag("txt_group_shots").assertIsDisplayed()

        // Navigate to Sight Studio
        composeRule.onNodeWithTag("nav_sight_studio").performClick()
        composeRule.onNodeWithTag("canvas_sight_tape_preview").assertIsDisplayed()

        // Navigate to Garage and open Paywall Sheet
        composeRule.onNodeWithTag("nav_garage").performClick()
        composeRule.onNodeWithTag("screen_garage").performScrollToNode(hasTestTag("btn_open_paywall"))
        composeRule.onNodeWithTag("btn_open_paywall").performClick()
        composeRule.onNodeWithTag("sheet_pro_paywall").assertIsDisplayed()
    }
}
