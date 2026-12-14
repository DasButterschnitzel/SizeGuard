package de.passtinsportal.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.content.IntentCompat
import de.passtinsportal.app.ui.App
import de.passtinsportal.app.ui.MainViewModel
import de.passtinsportal.app.ui.theme.PasstInsPortalTheme

class MainActivity : ComponentActivity() {

    private val vm: MainViewModel by viewModels { MainViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            PasstInsPortalTheme { App(vm) }
        }
        // Nur beim ersten Start mit diesem Intent übernehmen, nicht nach Drehen/Wiederherstellen.
        if (savedInstanceState == null) handleIncoming(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncoming(intent)
    }

    /**
     * Fotos oder PDFs, die eine andere App über „Teilen" schickt (Galerie, Dateien, Mail …). Die App erhält
     * dabei nur Lesezugriff auf genau diese Dateien – kein Galeriezugriff. PDFs erkennt der Import an den
     * ersten Bytes und übernimmt ihre Seiten als Bilder.
     */
    fun handleIncoming(intent: Intent?) {
        val uris = sharedImageUris(intent ?: return)
        if (uris.isNotEmpty()) vm.onPhotosShared(uris)
    }

    companion object {
        fun sharedImageUris(intent: Intent): List<Uri> {
            val fromExtras = when (intent.action) {
                Intent.ACTION_SEND ->
                    listOfNotNull(IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java))
                Intent.ACTION_SEND_MULTIPLE ->
                    IntentCompat.getParcelableArrayListExtra(intent, Intent.EXTRA_STREAM, Uri::class.java).orEmpty()
                else -> return emptyList()
            }
            val fromClip = intent.clipData?.let { clip -> (0 until clip.itemCount).mapNotNull { clip.getItemAt(it).uri } }.orEmpty()
            return (fromExtras + fromClip).distinct()
        }
    }
}
