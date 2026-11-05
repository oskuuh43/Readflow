package com.oskuuh43.readflow

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.oskuuh43.readflow.ui.theme.ReadflowTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ReadflowTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    ReadflowApp()
                }
            }
        }
    }
}
