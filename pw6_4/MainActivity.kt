package com.example.pw6_4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.pw6_4.composables.BasicApp
import com.example.pw6_4.ui.theme.Pw6_4Theme
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Pw6_4Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BasicApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}