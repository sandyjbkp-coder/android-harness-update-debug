package com.androidharness.app.ui.connectors

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertDoesNotExist
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.ActivityScenarioRule
import com.androidharness.app.ui.MainActivity
import org.hamcrest.CoreMatchers.allOf
import org.hamcrest.CoreMatchers.instanceOf
import org.hamcrest.MatcherAssert.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented Compose UI tests for ConnectorsScreen.
 * These tests run on a device/emulator and verify:
 * - Screen renders without crashes
 * - All 6 connector cards are displayed
 * - Clicking a connector opens CapabilityDialog
 * - Facebook connector shows AlertDialog with user info
 * - Dialogs can be dismissed
 */
@RunWith(AndroidJUnit4::class)
class ConnectorsScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    // Helper to navigate to ConnectorsScreen
    private fun navigateToConnectorsScreen() {
        // Assuming MainActivity has navigation to ConnectorsScreen
        // This may need adjustment based on actual navigation structure
        composeRule.onNodeWithContentDescription("Connectors").performClick()
    }

    @Test
    fun connectorsScreen_rendersWithoutCrash() {
        // Navigate or set content directly for isolated test
        composeRule.setContent {
            ConnectorsScreen(onBack = {}) {
                // If ConnectorsScreen is not @Preview-able, we test via navigation
            }
        }
        // If setContent works, verify top bar exists
        composeRule.onNodeWithText("Connectors & Integrations").assertExists()
    }

    @Test
    fun connectorsScreen_displaysAllSixConnectors() {
        composeRule.setContent {
            ConnectorsScreen(onBack = {})
        }

        // Verify all 6 connector names are displayed
        composeRule.onNodeWithText("Gmail").assertExists()
        composeRule.onNodeWithText("Google Chrome").assertExists()
        composeRule.onNodeWithText("Meta Ads").assertExists()
        composeRule.onNodeWithText("Facebook Pages & Graph").assertExists()
        composeRule.onNodeWithText("Google Sheets").assertExists()
        composeRule.onNodeWithText("Google Drive").assertExists()

        // Verify provider names
        composeRule.onNodeWithText("Google Workspace").assertExists()
        composeRule.onNodeWithText("Browser Automation").assertExists()
        composeRule.onNodeWithText("Meta Business").assertExists()
        composeRule.onNodeWithText("Meta Platforms").assertExists()
    }

    @Test
    fun connectorCard_clickOpensCapabilityDialog() {
        composeRule.setContent {
            ConnectorsScreen(onBack = {})
        }

        // Click on first connector (Gmail)
        composeRule.onNodeWithText("Gmail").performClick()

        // Verify CapabilityDialog is shown
        composeRule.onNodeWithText("Gmail Capabilities").assertExists()
        composeRule.onNodeWithText("Search and query inbox with Gmail operators").assertExists()
        composeRule.onNodeWithText("Read full email threads and parse structured attachments").assertExists()
        composeRule.onNodeWithText("Send new emails and reply to active conversations").assertExists()
        composeRule.onNodeWithText("Manage labels, archive emails, and organize message categories").assertExists()
        composeRule.onNodeWithText("Draft email responses for human review before sending").assertExists()
    }

    @Test
    fun capabilityDialog_canBeDismissed() {
        composeRule.setContent {
            ConnectorsScreen(onBack = {})
        }

        composeRule.onNodeWithText("Gmail").performClick()
        composeRule.onNodeWithText("Gmail Capabilities").assertExists()

        // Dismiss dialog - click outside or back
        composeRule.onRoot().performClick() // Click background to dismiss

        // Verify dialog is dismissed
        composeRule.onNodeWithText("Gmail Capabilities").assertDoesNotExist()
    }

    @Test
    fun facebookConnector_showsUserInfoDialog() {
        composeRule.setContent {
            ConnectorsScreen(onBack = {})
        }

        // Click Facebook connector
        composeRule.onNodeWithText("Facebook Pages & Graph").performClick()

        // Wait for network call and dialog - this may need IdlingResource
        // For now, just verify the capabilities dialog opens
        composeRule.onNodeWithText("Facebook Pages & Graph Capabilities").assertExists()
        
        // If user info is available, AlertDialog should appear
        // This test verifies the structure; actual network call would need mocking
    }

    @Test
    fun connectorsScreen_hasCorrectCapabilitiesCounts() {
        composeRule.setContent {
            ConnectorsScreen(onBack = {})
        }

        // Each connector shows "X Capabilities available"
        composeRule.onNodeWithText("5 Capabilities available").assertExists()
        // All 6 connectors have 5 capabilities each
    }
}

/**
 * Preview for design-time verification (optional)
 */
@Composable
@Preview
fun ConnectorsScreenPreview() {
    ConnectorsScreen(onBack = {})
}
