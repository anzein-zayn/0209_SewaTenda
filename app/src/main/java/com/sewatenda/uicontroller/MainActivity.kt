package com.sewatenda.uicontroller

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sewatenda.ui.theme.SewaTendaTheme
import com.sewatenda.uicontroller.route.SewaTendaApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SewaTendaTheme {
                SewaTendaApp()
            }
        }
    }
}
