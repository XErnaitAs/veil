package app.veil

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.veil.ui.VeilApp
import app.veil.ui.VeilTheme
import app.veil.widgets.Widgets

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent { VeilTheme { VeilApp() } }
    }

    override fun onResume() {
        super.onResume()
        // Rafraîchit les widgets à l'ouverture (ils ne se mettent à jour que toutes les 30 min sinon).
        Widgets.refreshAll(this)
    }
}
