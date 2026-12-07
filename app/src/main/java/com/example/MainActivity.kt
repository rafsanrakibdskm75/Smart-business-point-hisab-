package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.HisabApp
import com.example.ui.HisabViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: HisabViewModel by viewModels {
        HisabViewModel.Factory((application as HisabApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HisabApp(viewModel = viewModel)
        }
    }
}
