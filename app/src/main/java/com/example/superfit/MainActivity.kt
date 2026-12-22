package com.example.superfit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.superfit.logic.SuperFitViewModel
import com.example.superfit.ui.SuperFitApp
import com.example.superfit.ui.SuperFitTheme

// Единственная Activity: переключение экранов выполняет Compose.
class MainActivity : ComponentActivity() {
    private lateinit var model: SuperFitViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        model = ViewModelProvider(this)[SuperFitViewModel::class.java]
        setContent { SuperFitTheme { SuperFitApp(model) } }
    }
    override fun onResume() {
        super.onResume()
        if (::model.isInitialized) model.refreshIfNewDay()
    }
}
