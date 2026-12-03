package com.upb.exploradormercado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.upb.exploradormercado.ui.navigation.AppNavigation
import com.upb.exploradormercado.ui.theme.ExploradorMercadoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExploradorMercadoTheme {
                AppNavigation()
            }
        }
    }
}
