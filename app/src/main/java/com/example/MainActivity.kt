package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.ui.FitTrackRoot
import com.example.ui.theme.FitTrackTheme
import com.example.ui.viewmodel.FitTrackViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val appContainer = (application as FitTrackApp).container
        val viewModel = ViewModelProvider(
            this,
            FitTrackViewModel.Factory(appContainer.repository)
        )[FitTrackViewModel::class.java]

        setContent {
            FitTrackTheme {
                FitTrackRoot(viewModel = viewModel)
            }
        }
    }
}
