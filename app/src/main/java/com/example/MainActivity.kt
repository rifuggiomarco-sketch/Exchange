package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.database.AppDatabase
import com.example.data.repository.MarketplaceRepository
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MarketplaceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize Core Room Database and Repository
        val database = AppDatabase.getDatabase(this)
        val repository = MarketplaceRepository(database.agentDao())
        val viewModelFactory = MarketplaceViewModel.Factory(repository)

        setContent {
            MyApplicationTheme {
                // Initialize ViewModel with custom factory for room constructor injection
                val vm: MarketplaceViewModel = viewModel(factory = viewModelFactory)
                
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MarketplaceScreen(
                        viewModel = vm,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
