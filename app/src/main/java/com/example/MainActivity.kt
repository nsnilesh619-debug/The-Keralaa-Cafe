package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.CafeRepository
import com.example.ui.CafeViewModel
import com.example.ui.CafeViewModelFactory
import com.example.ui.screens.MainScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Let's initialize Room elements
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = CafeRepository(database.cafeDao())
        
        // Retrieve CafeViewModel using factory
        val viewModel = ViewModelProvider(this, CafeViewModelFactory(repository))[CafeViewModel::class.java]

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainScreen(viewModel = viewModel)
            }
        }
    }
}
