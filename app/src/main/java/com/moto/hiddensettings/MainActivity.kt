package com.moto.hiddensettings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.moto.hiddensettings.ui.MainScreen
import com.moto.hiddensettings.ui.theme.MotoHiddenSettingsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MotoHiddenSettingsTheme {
                MainScreen()
            }
        }
    }
}
