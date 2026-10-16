package com.apex.gpm26

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.apex.gpm26.legal.Legal
import com.apex.gpm26.ui.screens.splash.SplashLegalScreen
import com.apex.gpm26.ui.theme.ApexTheme
import org.junit.Rule
import org.junit.Test

class UiSmokeTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun splashShowsDisclaimerAndAccept() {
        var accepted = false
        rule.setContent {
            ApexTheme {
                SplashLegalScreen(career = null, onAccept = { accepted = true }, onContinueCareer = {})
            }
        }
        rule.onNodeWithText("APEX").assertIsDisplayed()
        rule.onNodeWithText(Legal.DISCLAIMER, substring = true).assertIsDisplayed()
        rule.onNodeWithText("I understand — continue").performClick()
        assert(accepted)
    }
}
