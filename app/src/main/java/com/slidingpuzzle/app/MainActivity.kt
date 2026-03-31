package com.slidingpuzzle.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.slidingpuzzle.app.presentation.PuzzleViewModel
import com.slidingpuzzle.app.ui.PuzzleScreen
import com.slidingpuzzle.app.ui.theme.SlidingPuzzleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SlidingPuzzleTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val vm: PuzzleViewModel = viewModel()
                    PuzzleScreen(vm)
                }
            }
        }
    }
}
