package com.example.manhattanlandmarklens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.manhattanlandmarklens.ui.theme.ManhattanLandmarkLensTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ManhattanLandmarkLensTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Greeting("Manhattan Landmark Lens")
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.foundation.layout.Column {
        Text(
            text = "Hello $name!",
            modifier = modifier
        )
        androidx.compose.material3.Button(onClick = {
            context.startActivity(android.content.Intent(context, com.example.manhattanlandmarklens.ar.ARActivity::class.java))
        }) {
            Text("Launch AR Experience")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ManhattanLandmarkLensTheme {
        Greeting("Android")
    }
}
