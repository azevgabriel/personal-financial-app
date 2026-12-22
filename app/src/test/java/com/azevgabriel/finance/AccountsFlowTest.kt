package com.azevgabriel.finance

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Drives the real activity and database through what a person does with accounts. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rUS-w411dp-h891dp-420dpi")
class AccountsFlowTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun addEditAndDeleteAccounts() {
        waitFor("No accounts yet. Add your first one to see your balance here.")

        addAccount("Main bank", "2,500.00", type = "Checking")
        waitFor("Main bank")
        addAccount("Visa", "300.50", type = "Credit card", owed = true)
        waitFor("Visa")
        waitFor("-$300.50")
        waitFor("$2,199.50")
        screenshot("accounts")

        compose.onNodeWithText("Visa").performClick()
        waitFor("300.50")
        screenshot("edit-account")
        compose.onNodeWithText("300.50").performTextReplacement("100")
        compose.onNodeWithText("Save").performScrollTo().performClick()
        waitFor("$2,400.00")

        compose.onNodeWithText("Visa").performClick()
        waitFor("Edit account")
        compose.onNodeWithContentDescription("Delete account").performClick()
        compose.onNodeWithText("Delete").performClick()
        compose.waitUntilDoesNotExist(hasText("Visa"), TIMEOUT)
        waitFor("Main bank")
    }

    @Test
    fun invalidFormIsNotSaved() {
        waitFor("No accounts yet. Add your first one to see your balance here.")
        compose.onNodeWithContentDescription("Add account").performClick()
        waitFor("Balance")
        compose.onNodeWithText("Balance").performTextInput("abc")
        compose.onNodeWithText("Save").performScrollTo().performClick()
        waitFor("Enter a name")
        waitFor("Enter a valid amount")
    }

    private fun addAccount(name: String, amount: String, type: String, owed: Boolean = false) {
        compose.onNodeWithContentDescription("Add account").performClick()
        waitFor("Name")
        compose.onNodeWithText("Name").performTextInput(name)
        compose.onNodeWithText(type).performClick()
        compose.onNodeWithText("Balance").performTextInput(amount)
        if (owed) compose.onNodeWithText("I owe this amount").performClick()
        compose.onNodeWithText("Save").performScrollTo().performClick()
    }

    private fun waitFor(text: String) = compose.waitUntilAtLeastOneExists(hasText(text), TIMEOUT)

    private fun screenshot(name: String) {
        val file = File("build/screenshots/$name.png").apply { parentFile?.mkdirs() }
        file.outputStream().use {
            compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    private companion object {
        const val TIMEOUT = 10_000L
    }
}
