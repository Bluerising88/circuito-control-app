package py.com.monitor.circuito

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import py.com.monitor.circuito.ui.Raiz
import py.com.monitor.circuito.ui.TemaCircuito

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application.circuito
        setContent {
            TemaCircuito {
                Raiz(app = app)
            }
        }
    }
}
