package com.sewatenda.uicontroller

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.sewatenda.ui.theme.SewaTendaTheme
import com.sewatenda.uicontroller.route.SewaTendaApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SewaTendaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SewaTendaApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
