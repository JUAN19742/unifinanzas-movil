package com.unifinanzas.mobile

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.unifinanzas.mobile.ui.navigation.UniFinanzasNavGraph
import com.unifinanzas.mobile.ui.theme.UniFinanzasTheme

class MainActivity : ComponentActivity() {

    /** The "code" query param from Cognito's Hosted UI redirect (unifinanzas://callback?code=...), if any. */
    private var pendingAuthCode by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIntent(intent)

        val container = (application as UniFinanzasApplication).container

        setContent {
            UniFinanzasTheme {
                UniFinanzasNavGraph(
                    container = container,
                    pendingAuthCode = pendingAuthCode,
                    onAuthCodeConsumed = { pendingAuthCode = null }
                )
            }
        }
    }

    /** launchMode="singleTask" (see AndroidManifest.xml) routes the redirect here instead of a new instance. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val uri = intent?.data
        if (uri != null && uri.scheme == "unifinanzas" && uri.host == "callback") {
            pendingAuthCode = uri.getQueryParameter("code")
        }
    }
}
