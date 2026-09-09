package com.slidingpuzzle.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.slidingpuzzle.app.presentation.PuzzleViewModel
import com.slidingpuzzle.app.ui.PuzzleScreen
import com.slidingpuzzle.app.ui.theme.SlidingPuzzleTheme

class MainActivity : ComponentActivity() {

    private lateinit var puzzleViewModel: PuzzleViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        puzzleViewModel = ViewModelProvider(this)[PuzzleViewModel::class.java]
        enableEdgeToEdge()
        setContent {
            SlidingPuzzleTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PuzzleScreen(puzzleViewModel)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        puzzleViewModel.setForeground(true)
    }

    override fun onStop() {
        puzzleViewModel.setForeground(false)
        super.onStop()
    }
}
