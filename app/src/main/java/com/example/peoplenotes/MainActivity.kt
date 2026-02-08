package com.example.peoplenotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.peoplenotes.navigation.PeopleNotesNavHost
import com.example.peoplenotes.ui.theme.PeopleNotesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PeopleNotesTheme {
                PeopleNotesNavHost()
            }
        }
    }
}
