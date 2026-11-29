package com.mobile.vedroid.compose

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import com.mobile.vedroid.compose.model.Account
import com.mobile.vedroid.compose.ui.compose.FragmentFinalScreen
import com.mobile.vedroid.compose.ui.compose.FragmentReturning
import com.mobile.vedroid.compose.ui.theme.MobileAndroidAppComposeTheme
import org.junit.Assert.assertEquals

import org.junit.Test
import org.junit.Rule

// https://developer.android.com/develop/ui/compose/testing
class ComposeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun finalScreenShowsEmptyState() {
        composeTestRule.run {
            setContent {
                MobileAndroidAppComposeTheme(dynamicColor = false) {
                    FragmentFinalScreen(jokes = mutableListOf(), isLoading = false)
                }
            }
            onNodeWithTag("jokes-empty").assertIsDisplayed()
        }
    }

    @Test
    fun finalScreenShowsLoadingState() {
        composeTestRule.run {
            setContent {
                MobileAndroidAppComposeTheme(dynamicColor = false) {
                    FragmentFinalScreen(jokes = mutableListOf(), isLoading = true)
                }
            }
            onNodeWithTag("jokes-loading-indicator").assertIsDisplayed()
        }
    }

    @Test
    fun registrationScreenRejectsInvalidValues() {
        composeTestRule.run {
            setContent {
                MobileAndroidAppComposeTheme(dynamicColor = false) {
                    FragmentReturning { }
                }
            }
            val context = InstrumentationRegistry.getInstrumentation().targetContext

            onNodeWithTag("registration-submit").performClick()
            val errorText = context.getString(R.string.text_please) +
                    context.getString(R.string.text_no_name) +
                    context.getString(R.string.text_no_gender)
            onNodeWithText(errorText).assertIsDisplayed()
        }
    }

    @Test
    fun registrationScreenRejectsInvalidGender() {
        composeTestRule.run {
            setContent {
                MobileAndroidAppComposeTheme(dynamicColor = false) {
                    FragmentReturning { }
                }
            }
            val context = InstrumentationRegistry.getInstrumentation().targetContext

            onNodeWithTag("registration-name").performTextInput("Anna")
            onNodeWithTag("registration-submit").performClick()
            val errorText = context.getString(R.string.text_please) +
                    context.getString(R.string.text_no_gender)
            onNodeWithText(errorText).assertIsDisplayed()
        }
    }

    @Test
    fun registrationScreenRejectsInvalidName() {
        composeTestRule.run {
            setContent {
                MobileAndroidAppComposeTheme(dynamicColor = false) {
                    FragmentReturning { }
                }
            }
            val context = InstrumentationRegistry.getInstrumentation().targetContext

            onNodeWithTag("registration-gender-man").performClick()
            onNodeWithTag("registration-submit").performClick()
            val errorText = context.getString(R.string.text_please) +
                    context.getString(R.string.text_no_name)
            onNodeWithText(errorText).assertIsDisplayed()
        }
    }

    @Test
    fun registrationScreenApproveMan() {
        composeTestRule.run {
            var registered: Account? = null

            setContent {
                MobileAndroidAppComposeTheme(dynamicColor = false) {
                    FragmentReturning { registered = it }
                }
            }

            onNodeWithTag("registration-name").performTextInput("\nJohn Wick\t")
            onNodeWithTag("registration-gender-man").performClick()
            onNodeWithTag("registration-submit").performClick()

            assertEquals(Account("John Wick", true), registered)
        }
    }

    @Test
    fun registrationScreenApproveWoman() {
        composeTestRule.run {
            var registered: Account? = null

            setContent {
                MobileAndroidAppComposeTheme(dynamicColor = false) {
                    FragmentReturning { registered = it }
                }
            }

            onNodeWithTag("registration-name").performTextInput("  Ada Lovelace  ")
            onNodeWithTag("registration-gender-woman").performClick()
            onNodeWithTag("registration-submit").performClick()

            assertEquals(Account("Ada Lovelace", false), registered)
        }
    }
}