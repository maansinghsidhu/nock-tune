package com.northfield.nocktune

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.nocktune.ui.NockTuneApp
import com.northfield.nocktune.ui.NockTuneViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: NockTuneViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialRoute = intent?.getStringExtra("nocktune_route")
        setContent {
            NockTuneApp(
                viewModel = viewModel,
                initialRoute = initialRoute,
            )
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }
}
