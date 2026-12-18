package com.example

import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
import com.example.ui.NabdApp
import com.example.ui.theme.NabdTheme

class MainActivity : AppCompatActivity() {
  private var isUnlocked by mutableStateOf(true)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )

    if (isBiometricAvailable()) {
      isUnlocked = false
      showBiometricPrompt()
    }

    setContent {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        NabdTheme {
          Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF000000),
          ) {
            NabdApp()
          }
        }
      }
    }
  }

  private fun isBiometricAvailable(): Boolean {
    val manager = BiometricManager.from(this)
    val authenticators =
      BiometricManager.Authenticators.BIOMETRIC_STRONG or
        BiometricManager.Authenticators.DEVICE_CREDENTIAL
    return manager.canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
  }

  private fun showBiometricPrompt() {
    val executor = ContextCompat.getMainExecutor(this)
    val callback =
      object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
          isUnlocked = true
        }

        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
          isUnlocked = true
        }

        override fun onAuthenticationFailed() {
          // Keep prompt open for retry
        }
      }

    val prompt = BiometricPrompt(this, executor, callback)
    val info =
      BiometricPrompt.PromptInfo.Builder()
        .setTitle("قفل unir")
        .setSubtitle("أكد هويتك لفتح ملاحظاتك")
        .setAllowedAuthenticators(
          BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )
        .build()
    prompt.authenticate(info)
  }
}
