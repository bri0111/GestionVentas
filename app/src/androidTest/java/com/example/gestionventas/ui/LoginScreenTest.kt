package com.example.gestionventas.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.gestionventas.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun verificarElementosDelLogin() {
        composeTestRule.onNodeWithText("Usuario").assertIsDisplayed()
        composeTestRule.onNodeWithText("Contraseña").assertIsDisplayed()
        composeTestRule.onNodeWithText("Iniciar sesión").assertIsDisplayed()
    }

    @Test
    fun escribirCredencialesYHacerClic() {

        composeTestRule.onNodeWithText("Usuario").performTextInput("vendedor1")
        composeTestRule.onNodeWithText("Contraseña").performTextInput("123")


        composeTestRule.waitForIdle()


        composeTestRule.onNodeWithText("Iniciar sesión").performClick()


        composeTestRule.waitForIdle()
    }
}