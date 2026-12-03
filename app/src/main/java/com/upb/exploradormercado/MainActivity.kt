package com.upb.exploradormercado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.upb.exploradormercado.ui.theme.ExploradorMercadoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExploradorMercadoTheme {
                Scaffold { padding ->
                    // Checkpoint 1: solo el esqueleto. Las pantallas llegan en el Checkpoint 2.
                    Column(
                        modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Explorador de productos y mercado", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                        Text("DummyJSON + Frankfurter", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
