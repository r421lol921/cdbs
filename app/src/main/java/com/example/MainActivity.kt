package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.NotesRepository
import com.example.ui.NotesViewModel
import com.example.ui.NotesViewModelFactory
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.MainScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "telegram-notes-db"
        ).fallbackToDestructiveMigration().build()
        val repository = NotesRepository(db.notesDao())

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val viewModel: NotesViewModel = viewModel(
                    factory = NotesViewModelFactory(repository)
                )

                // Initialize dummy data
                viewModel.initDataIfNeeded()

                NavHost(navController = navController, startDestination = "home") {
                    composable("home") {
                        MainScreen(
                            viewModel = viewModel,
                            onChatClick = { chatId ->
                                navController.navigate("chat/$chatId")
                            }
                        )
                    }
                    composable("chat/{chatId}") { backStackEntry ->
                        val chatId = backStackEntry.arguments?.getString("chatId")?.toIntOrNull()
                        if (chatId != null) {
                            ChatScreen(
                                chatId = chatId,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
