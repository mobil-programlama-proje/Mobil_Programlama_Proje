package com.example.mobil_programlama_proje
import com.example.mobil_programlama_proje.ui.navigation.AppNavHost
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mobil_programlama_proje.ui.explore.ExploreRoute
import com.example.mobil_programlama_proje.ui.navigation.GolgeRehberRoot
import com.example.mobil_programlama_proje.ui.theme.Mobil_Programlama_ProjeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Mobil_Programlama_ProjeTheme {
                GolgeRehberRoot()
            }
        }
    }
}