package de.passtinsportal.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import de.passtinsportal.app.ui.App
import de.passtinsportal.app.ui.theme.PasstInsPortalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            PasstInsPortalTheme { App() }
        }
    }
}
