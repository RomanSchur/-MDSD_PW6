package com.example.pw6_6

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.pw6_6.composables.BasicApp
import com.example.pw6_6.ui.theme.Pw6_6Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Pw6_6Theme {
                BasicApp()
            }
        }
    }
}