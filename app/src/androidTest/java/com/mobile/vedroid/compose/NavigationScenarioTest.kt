package com.mobile.vedroid.compose

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

// https://developer.android.com/develop/ui/compose/testing
class NavigationScenarioTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<SingleActivity>()

    @Test
    fun registrationNewAccountAndShowIt(){
        composeTestRule.apply {
            onNodeWithTag("start-register").performClick()

            onNodeWithTag("registration-name").performTextInput("Grace Hopper")
            onNodeWithTag("registration-gender-woman").performClick()

            onNodeWithTag("registration-name").assertIsDisplayed()
            onNodeWithTag("registration-gender-woman").assertIsSelected()

            onNodeWithTag("registration-submit").performClick()

            onNodeWithTag("start-greeting").assertIsDisplayed()
            onNodeWithText("Grace Hopper", substring = true).assertIsDisplayed()
        }
    }

}