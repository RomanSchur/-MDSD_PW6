package com.example.pw6_7

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.pw6_7.composables.BasicApp
import com.example.pw6_7.ui.theme.Pw6_7Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Pw6_7Theme {
                BasicApp()
            }
        }
    }
}