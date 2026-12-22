package com.example.pw22

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.pw22.ui.FileLevel1
import com.example.pw22.ui.FileLevel2
import com.example.pw22.ui.FileLevel3
import com.example.pw22.ui.LevelSelector

private val AnalyticsNavyPalette = lightColorScheme(
    primary = Color(0xFF1565C0),
    secondary = Color(0xFF00838F)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = AnalyticsNavyPalette) {
                var selectedLevel by remember { mutableStateOf(ComplexityLevel.BASIC) }
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column {
                        LevelSelector(selected = selectedLevel, onSelect = { selectedLevel = it })
                        when (selectedLevel) {
                            ComplexityLevel.BASIC -> FileLevel1()
                            ComplexityLevel.MEDIUM -> FileLevel2()
                            ComplexityLevel.ADVANCED -> FileLevel3()
                        }
                    }
                }
            }
        }
    }
}