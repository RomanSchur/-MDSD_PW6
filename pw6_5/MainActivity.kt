package com.example.pw6_5
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.pw6_5.composables.BasicApp
import com.example.pw6_5.ui.theme.Pw6_5Theme
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Pw6_5Theme {
                BasicApp()
            }
        }
    }
}